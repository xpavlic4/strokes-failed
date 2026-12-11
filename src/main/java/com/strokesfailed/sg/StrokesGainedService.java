package com.strokesfailed.sg;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.strokesfailed.player.HcpLevel;
import com.strokesfailed.round.Lie;
import com.strokesfailed.round.Shot;
import com.strokesfailed.round.Verdict;

/**
 * Strokes gained against the baseline of the player's handicap tier.
 * <p>
 * {@code SG = E(start) - E(end) - 1 - penalty strokes}, where E is the expected number of
 * strokes to hole out, interpolated linearly from {@code sg_baseline} and clamped at the
 * ends of the table. A holed ball has E = 0.
 */
@Service
public class StrokesGainedService {

	private final SgBaselineRepository repository;

	private volatile Map<HcpLevel, Map<Lie, double[][]>> table;

	public StrokesGainedService(SgBaselineRepository repository) {
		this.repository = repository;
	}

	public double expectedStrokes(HcpLevel level, Lie lie, double distanceM) {
		if (lie == Lie.HOLED) {
			return 0;
		}
		double[][] points = table().getOrDefault(level, Map.of()).get(lie);
		if (points == null || points.length == 0) {
			throw new IllegalStateException("No strokes-gained baseline for " + level + " / " + lie);
		}
		if (distanceM <= points[0][0]) {
			return points[0][1];
		}
		for (int i = 1; i < points.length; i++) {
			if (distanceM <= points[i][0]) {
				double[] a = points[i - 1];
				double[] b = points[i];
				return a[1] + (b[1] - a[1]) * (distanceM - a[0]) / (b[0] - a[0]);
			}
		}
		return points[points.length - 1][1];
	}

	public StrokesGained evaluate(HcpLevel level, Lie startLie, double startDistM, Lie endLie, double endDistM,
			int penaltyStrokes) {
		if (startLie == Lie.HOLED) {
			throw new IllegalArgumentException("A shot cannot start from the hole");
		}
		double before = expectedStrokes(level, startLie, startDistM);
		double after = expectedStrokes(level, endLie, endDistM);
		double value = before - after - 1 - penaltyStrokes;
		return new StrokesGained(before, after, value, verdict(level, value));
	}

	/**
	 * Computes strokes gained for a shot and stores value and verdict on it.
	 */
	public StrokesGained apply(Shot shot, HcpLevel level) {
		StrokesGained sg = evaluate(level, shot.getStartLie(), shot.getStartDistM(), shot.getEndLie(),
				shot.getEndDistM(), shot.getPenaltyStrokes());
		shot.setSgValue(Math.round(sg.value() * 100) / 100.0);
		shot.setVerdict(sg.verdict());
		return sg;
	}

	public static Verdict verdict(HcpLevel level, double value) {
		if (value <= level.getBadThreshold()) {
			return Verdict.BAD;
		}
		if (value > HcpLevel.GOOD_THRESHOLD) {
			return Verdict.GOOD;
		}
		return Verdict.AVERAGE;
	}

	private Map<HcpLevel, Map<Lie, double[][]>> table() {
		Map<HcpLevel, Map<Lie, double[][]>> result = this.table;
		if (result == null) {
			result = load();
			this.table = result;
		}
		return result;
	}

	private Map<HcpLevel, Map<Lie, double[][]>> load() {
		List<SgBaseline> rows = repository.findAll();
		Map<HcpLevel, Map<Lie, double[][]>> result = new EnumMap<>(HcpLevel.class);
		rows.stream()
			.collect(Collectors.groupingBy(SgBaseline::getHcpLevel,
					Collectors.groupingBy(SgBaseline::getLie, Collectors.toList())))
			.forEach((level, byLie) -> {
				Map<Lie, double[][]> lies = new EnumMap<>(Lie.class);
				byLie.forEach((lie, points) -> lies.put(lie,
						points.stream()
							.sorted(Comparator.comparingDouble(SgBaseline::getDistanceM))
							.map(p -> new double[] { p.getDistanceM(), p.getExpectedStrokes() })
							.toArray(double[][]::new)));
				result.put(level, lies);
			});
		return result;
	}

}
