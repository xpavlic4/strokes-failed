package com.strokesfailed.reason;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.context.annotation.Import;

import com.strokesfailed.player.HcpLevel;
import com.strokesfailed.round.ShotType;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@Import(ReasonService.class)
class ReasonServiceTests {

	@Autowired
	ReasonService reasons;

	@Test
	void puttingListHasLagAndBreakReasons() {
		assertThat(codes(ShotType.PUTT, HcpLevel.HIGH, false)).contains("putt_lag_short", "putt_lag_long",
				"putt_misread_break", "commitment");
	}

	@Test
	void listsAreSeparatePerShotType() {
		assertThat(codes(ShotType.TEE, HcpLevel.LOW, true)).noneMatch(c -> c.startsWith("putt_"))
			.noneMatch(c -> c.startsWith("approach_"));
		assertThat(codes(ShotType.APPROACH, HcpLevel.LOW, true)).contains("approach_underclub", "approach_ball_above");
	}

	@Test
	void listAdaptsToHandicapTier() {
		List<String> high = codes(ShotType.APPROACH, HcpLevel.HIGH, false);
		List<String> low = codes(ShotType.APPROACH, HcpLevel.LOW, false);
		assertThat(high).doesNotContain("approach_trajectory", "approach_slope_uphill");
		assertThat(low).contains("approach_trajectory", "approach_slope_uphill");
		assertThat(low).containsAll(high);
	}

	@Test
	void showAllIgnoresTier() {
		assertThat(codes(ShotType.APPROACH, HcpLevel.HIGH, true)).contains("approach_trajectory");
	}

	@Test
	void shotSpecificReasonsComeFirst() {
		List<Reason> list = reasons.reasonsFor(ShotType.TEE, HcpLevel.MID, false);
		assertThat(list.get(0).getShotType()).isEqualTo(ShotType.TEE);
		assertThat(list.get(list.size() - 1).getShotType()).isNull();
	}

	private List<String> codes(ShotType type, HcpLevel level, boolean showAll) {
		return reasons.reasonsFor(type, level, showAll).stream().map(Reason::getCode).toList();
	}

}
