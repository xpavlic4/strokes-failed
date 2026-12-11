package com.strokesfailed.sg;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.context.annotation.Import;

import com.strokesfailed.player.HcpLevel;
import com.strokesfailed.round.Lie;
import com.strokesfailed.round.Shot;
import com.strokesfailed.round.Verdict;

/**
 * Runs against the seeded baseline from the Flyway migrations.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@Import(StrokesGainedService.class)
class StrokesGainedServiceTests {

	@Autowired
	StrokesGainedService sg;

	@Test
	void baselineIsSeededForEveryTierAndLie() {
		for (HcpLevel level : HcpLevel.values()) {
			for (Lie lie : Lie.values()) {
				if (lie != Lie.HOLED) {
					assertThat(sg.expectedStrokes(level, lie, 100)).as(level + " " + lie).isGreaterThan(1);
				}
			}
		}
	}

	@Test
	void holedBallNeedsNoMoreStrokes() {
		assertThat(sg.expectedStrokes(HcpLevel.MID, Lie.HOLED, 0)).isZero();
	}

	@Test
	void interpolatesBetweenRowsAndClampsAtTheEnds() {
		double at10 = sg.expectedStrokes(HcpLevel.MID, Lie.FAIRWAY, 10);
		double at20 = sg.expectedStrokes(HcpLevel.MID, Lie.FAIRWAY, 20);
		assertThat(sg.expectedStrokes(HcpLevel.MID, Lie.FAIRWAY, 15)).isCloseTo((at10 + at20) / 2, within(1e-9));
		assertThat(sg.expectedStrokes(HcpLevel.MID, Lie.TEE, 2000))
			.isEqualTo(sg.expectedStrokes(HcpLevel.MID, Lie.TEE, 540));
	}

	@Test
	void longPuttsAndLongFairwayShotsAreNotClampedEarly() {
		for (HcpLevel level : HcpLevel.values()) {
			assertThat(sg.expectedStrokes(level, Lie.GREEN, 40)).as(level + " putt")
				.isGreaterThan(sg.expectedStrokes(level, Lie.GREEN, 25));
			assertThat(sg.expectedStrokes(level, Lie.FAIRWAY, 320)).as(level + " fairway")
				.isGreaterThan(sg.expectedStrokes(level, Lie.FAIRWAY, 270));
		}
		// A 35 m lag putt to 3 m is a good putt for a mid handicapper
		assertThat(sg.evaluate(HcpLevel.MID, Lie.GREEN, 35, Lie.GREEN, 3, 0).verdict()).isEqualTo(Verdict.GOOD);
	}

	@Test
	void higherHandicapsExpectMoreStrokes() {
		assertThat(sg.expectedStrokes(HcpLevel.HIGH, Lie.TEE, 380))
			.isGreaterThan(sg.expectedStrokes(HcpLevel.MID, Lie.TEE, 380))
			.isGreaterThan(sg.expectedStrokes(HcpLevel.LOW, Lie.TEE, 380));
	}

	@Test
	void drivingIntoWaterIsBad() {
		StrokesGained result = sg.evaluate(HcpLevel.MID, Lie.TEE, 380, Lie.ROUGH, 200, 1);
		assertThat(result.value()).isLessThan(-1);
		assertThat(result.verdict()).isEqualTo(Verdict.BAD);
	}

	@Test
	void goodDriveIntoFairwayIsGood() {
		StrokesGained result = sg.evaluate(HcpLevel.MID, Lie.TEE, 380, Lie.FAIRWAY, 140, 0);
		assertThat(result.verdict()).isEqualTo(Verdict.GOOD);
	}

	@Test
	void threePuttFromCloseIsBad() {
		// 6 m putt left 2.5 m: the next putt is likely missed too
		StrokesGained result = sg.evaluate(HcpLevel.LOW, Lie.GREEN, 6, Lie.GREEN, 2.5, 0);
		assertThat(result.verdict()).isEqualTo(Verdict.BAD);
	}

	@Test
	void applyStoresRoundedValueAndVerdictOnShot() {
		Shot shot = new Shot();
		shot.setStartLie(Lie.FAIRWAY);
		shot.setStartDistM(120);
		shot.setEndLie(Lie.SAND);
		shot.setEndDistM(15);
		sg.apply(shot, HcpLevel.HIGH);
		assertThat(shot.getSgValue()).isNotNull();
		assertThat(shot.getSgValue() * 100).isCloseTo(Math.round(shot.getSgValue() * 100), within(1e-6));
		assertThat(shot.getVerdict()).isNotNull();
	}

	@Test
	void verdictThresholdsScaleWithTier() {
		assertThat(StrokesGainedService.verdict(HcpLevel.HIGH, -0.45)).isEqualTo(Verdict.AVERAGE);
		assertThat(StrokesGainedService.verdict(HcpLevel.HIGH, -0.5)).isEqualTo(Verdict.BAD);
		assertThat(StrokesGainedService.verdict(HcpLevel.MID, -0.4)).isEqualTo(Verdict.BAD);
		assertThat(StrokesGainedService.verdict(HcpLevel.LOW, -0.35)).isEqualTo(Verdict.BAD);
		assertThat(StrokesGainedService.verdict(HcpLevel.LOW, -0.25)).isEqualTo(Verdict.AVERAGE);
		assertThat(StrokesGainedService.verdict(HcpLevel.LOW, 0.2)).isEqualTo(Verdict.AVERAGE);
		assertThat(StrokesGainedService.verdict(HcpLevel.LOW, 0.21)).isEqualTo(Verdict.GOOD);
	}

}
