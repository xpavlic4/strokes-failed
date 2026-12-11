package com.strokesfailed.round;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.strokesfailed.course.Course;
import com.strokesfailed.course.CourseRepository;
import com.strokesfailed.course.Hole;
import com.strokesfailed.course.Tee;
import com.strokesfailed.player.Player;
import com.strokesfailed.reason.ReasonRepository;
import com.strokesfailed.sg.StrokesGained;
import com.strokesfailed.sg.StrokesGainedService;

/**
 * Starting rounds and logging bad shots. Every method checks that the round belongs to
 * the player; other players' rounds answer 404.
 */
@Service
@Transactional
public class RoundService {

	private final RoundRepository rounds;

	private final CourseRepository courses;

	private final ReasonRepository reasons;

	private final StrokesGainedService strokesGained;

	public RoundService(RoundRepository rounds, CourseRepository courses, ReasonRepository reasons,
			StrokesGainedService strokesGained) {
		this.rounds = rounds;
		this.courses = courses;
		this.reasons = reasons;
		this.strokesGained = strokesGained;
	}

	@Transactional(readOnly = true)
	public List<Round> roundsOf(Player player) {
		List<Round> list = rounds.findByPlayerIdOrderByPlayedAtDesc(player.getId());
		list.forEach(r -> r.getHoles().forEach(h -> h.getShots().size()));
		return list;
	}

	public Round start(Player player, StartRoundForm form) {
		Course course = courses.findById(form.getCourseId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown course"));
		Tee tee = null;
		if (form.getTeeId() != null) {
			tee = course.getTees()
				.stream()
				.filter(t -> t.getId().equals(form.getTeeId()))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tee is not on this course"));
		}
		Round round = new Round();
		round.setPlayer(player);
		round.setCourse(course);
		round.setTee(tee);
		round.setPlayedAt(form.getPlayedAt());
		round.setRoundType(form.getRoundType());
		round.setHcpAtRound(form.getHandicap());
		round.setWindStrength(form.getWindStrength());
		round.setWindDir(form.getWindDir());
		round.setTemperature(form.getTemperature());
		round.setRain(form.getRain());
		round.setNotes(form.getNotes());
		for (Hole hole : course.getHoles()) {
			RoundHole played = new RoundHole();
			played.setHole(hole);
			round.addHole(played);
		}
		return rounds.save(round);
	}

	/**
	 * Loads one of the player's rounds with holes, hazards, shots and reasons.
	 */
	@Transactional(readOnly = true)
	public Round get(int roundId, Player player) {
		Round round = owned(roundId, player);
		round.getCourse().getName();
		if (round.getTee() != null) {
			round.getTee().getName();
		}
		round.getHoles().forEach(h -> {
			h.getHole().getHazards().size();
			h.getShots().forEach(s -> s.getReasons().size());
		});
		return round;
	}

	public void saveScore(int roundId, int number, Integer score, Player player) {
		RoundHole hole = hole(owned(roundId, player), number);
		hole.setScore(score);
	}

	/**
	 * Logs a bad shot and judges it with strokes gained for the handicap the round was
	 * played off.
	 */
	public StrokesGained addShot(int roundId, int number, ShotForm form, Player player) {
		Round round = owned(roundId, player);
		RoundHole hole = hole(round, number);
		Shot shot = new Shot();
		shot.setShotNumber(hole.getShots()
			.stream()
			.map(Shot::getShotNumber)
			.filter(Objects::nonNull)
			.max(Integer::compare)
			.orElse(0) + 1);
		shot.setStrokeNumber(form.getStrokeNumber());
		shot.setShotType(form.getShotType());
		shot.setStartLie(form.getStartLie());
		shot.setStartDistM(form.getStartDistM());
		shot.setEndLie(form.getEndLie());
		shot.setEndDistM(form.getEndLie() == Lie.HOLED ? 0 : Objects.requireNonNullElse(form.getEndDistM(), 0.0));
		shot.setPenaltyStrokes(form.getPenaltyStrokes());
		shot.setClub(form.getClub());
		shot.setElevation(form.getElevation());
		shot.setSlope(form.getSlope());
		shot.setPinPosition(form.getPinPosition());
		shot.setNotes(form.getNotes());
		if (!form.getReasonIds().isEmpty()) {
			reasons.findAllById(form.getReasonIds())
				.stream()
				.filter(r -> r.appliesTo(form.getShotType()))
				.forEach(shot.getReasons()::add);
		}
		StrokesGained sg = strokesGained.apply(shot, round.getHcpLevel());
		hole.addShot(shot);
		hole.setHadBadShot(true);
		return sg;
	}

	public void deleteShot(int roundId, int number, int shotId, Player player) {
		RoundHole hole = hole(owned(roundId, player), number);
		hole.getShots().removeIf(s -> s.getId() == shotId);
		hole.setHadBadShot(!hole.getShots().isEmpty());
	}

	public void delete(int roundId, Player player) {
		rounds.delete(owned(roundId, player));
	}

	private Round owned(int roundId, Player player) {
		return rounds.findById(roundId)
			.filter(r -> r.getPlayer().getId().equals(player.getId()))
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	private static RoundHole hole(Round round, int number) {
		return round.hole(number).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

}
