package com.strokesfailed.player;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HcpLevelTests {

	@Test
	void tiersFollowPlayingHandicap() {
		assertThat(HcpLevel.forHandicap(-1.2)).isEqualTo(HcpLevel.LOW);
		assertThat(HcpLevel.forHandicap(10.4)).isEqualTo(HcpLevel.LOW);
		assertThat(HcpLevel.forHandicap(10.5)).isEqualTo(HcpLevel.MID);
		assertThat(HcpLevel.forHandicap(27.4)).isEqualTo(HcpLevel.MID);
		assertThat(HcpLevel.forHandicap(27.5)).isEqualTo(HcpLevel.HIGH);
		assertThat(HcpLevel.forHandicap(54)).isEqualTo(HcpLevel.HIGH);
	}

	@Test
	void skillOrdering() {
		assertThat(HcpLevel.LOW.isAtLeast(HcpLevel.MID)).isTrue();
		assertThat(HcpLevel.MID.isAtLeast(HcpLevel.MID)).isTrue();
		assertThat(HcpLevel.HIGH.isAtLeast(HcpLevel.MID)).isFalse();
	}

	@Test
	void settingHandicapUpdatesTier() {
		Player player = new Player();
		player.setHandicap(30);
		assertThat(player.getHcpLevel()).isEqualTo(HcpLevel.HIGH);
		player.setHandicap(9.8);
		assertThat(player.getHcpLevel()).isEqualTo(HcpLevel.LOW);
	}

}
