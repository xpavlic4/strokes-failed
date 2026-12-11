package com.strokesfailed.round;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.strokesfailed.player.Player;
import com.strokesfailed.player.PlayerRepository;
import com.strokesfailed.reason.ReasonRepository;

/**
 * Walks the review flow as the demo player on the demo course.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
class RoundControllerTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	RoundService rounds;

	@Autowired
	PlayerRepository players;

	@Autowired
	ReasonRepository reasons;

	private int startRound() throws Exception {
		MvcResult result = mvc
			.perform(post("/rounds").with(csrf())
				.param("courseId", "1")
				.param("teeId", "1")
				.param("playedAt", "2026-06-01T09:30")
				.param("roundType", "TOURNAMENT")
				.param("handicap", "18.4")
				.param("windStrength", "MODERATE")
				.param("windDir", "NW")
				.param("rain", "NONE")
				.param("temperature", "17"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrlPattern("/rounds/*/holes/1"))
			.andReturn();
		String url = result.getResponse().getRedirectedUrl();
		return Integer.parseInt(url.split("/")[2]);
	}

	private Player player() {
		return players.findByUsername("player").orElseThrow();
	}

	@Test
	@WithUserDetails("player")
	void startFormPrefillsHandicapAndLoadsTees() throws Exception {
		String viennaHour = java.time.LocalDateTime.now(java.time.ZoneId.of("Europe/Vienna"))
			.truncatedTo(java.time.temporal.ChronoUnit.HOURS)
			.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
		mvc.perform(get("/rounds/new"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("18.4")))
			.andExpect(content().string(containsString(viennaHour)));
		mvc.perform(get("/rounds/tees").param("courseId", "1"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Yellow")))
			.andExpect(content().string(not(containsString("<html"))));
	}

	@Test
	@WithUserDetails("player")
	void startRequiresCourseAndDate() throws Exception {
		mvc.perform(post("/rounds").with(csrf()).param("handicap", "18.4"))
			.andExpect(status().isOk())
			.andExpect(view().name("rounds/new"));
	}

	@Test
	@WithUserDetails("player")
	void noBadShotMovesToNextHoleAndLastHoleFinishes() throws Exception {
		int id = startRound();
		mvc.perform(get("/rounds/" + id + "/holes/1"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Any really bad shot")))
			.andExpect(content().string(containsString("Out of bounds left")));
		mvc.perform(post("/rounds/" + id + "/holes/1/next").with(csrf()).param("score", "4").param("go", "next"))
			.andExpect(redirectedUrl("/rounds/" + id + "/holes/2"));
		mvc.perform(post("/rounds/" + id + "/holes/18/next").with(csrf()).param("score", "5").param("go", "next"))
			.andExpect(redirectedUrl("/rounds/" + id));
		Round round = rounds.get(id, player());
		assertThat(round.getTotalScore()).isEqualTo(9);
		assertThat(round.getWindStrength()).isEqualTo(WindStrength.MODERATE);
		assertThat(round.getHoleCount()).isEqualTo(18);
		assertThat(round.getTee().getName()).isEqualTo("Yellow");
		assertThat(round.getRoundType()).isEqualTo(RoundType.TOURNAMENT);
	}

	@Test
	@WithUserDetails("player")
	void previousStaysOnFirstHole() throws Exception {
		int id = startRound();
		mvc.perform(post("/rounds/" + id + "/holes/1/next").with(csrf()).param("go", "prev"))
			.andExpect(redirectedUrl("/rounds/" + id + "/holes/1"));
		mvc.perform(post("/rounds/" + id + "/holes/5/next").with(csrf()).param("go", "prev"))
			.andExpect(redirectedUrl("/rounds/" + id + "/holes/4"));
	}

	@Test
	@WithUserDetails("player")
	void shotsKeepStrokeNumberAndUniqueOrderAfterDelete() throws Exception {
		int id = startRound();
		for (String stroke : new String[] { "1", "3" }) {
			mvc.perform(post("/rounds/" + id + "/holes/2/shots").with(csrf())
				.param("strokeNumber", stroke)
				.param("shotType", "APPROACH")
				.param("startLie", "FAIRWAY")
				.param("startDistM", "150")
				.param("endLie", "ROUGH")
				.param("endDistM", "40")).andExpect(status().is3xxRedirection());
		}
		RoundHole hole = rounds.get(id, player()).hole(2).orElseThrow();
		assertThat(hole.getShots()).extracting(Shot::getStrokeNumber).containsExactly(1, 3);
		mvc.perform(
				post("/rounds/" + id + "/holes/2/shots/" + hole.getShots().get(0).getId() + "/delete").with(csrf()));
		mvc.perform(post("/rounds/" + id + "/holes/2/shots").with(csrf())
			.param("shotType", "PUTT")
			.param("startLie", "GREEN")
			.param("startDistM", "8")
			.param("endLie", "GREEN")
			.param("endDistM", "3")).andExpect(status().is3xxRedirection());
		hole = rounds.get(id, player()).hole(2).orElseThrow();
		assertThat(hole.getShots()).extracting(Shot::getShotNumber).containsExactly(2, 3);
		assertThat(hole.getShots()).extracting(Shot::getStrokeNumber).containsExactly(3, null);
		mvc.perform(get("/rounds/" + id + "/holes/2")).andExpect(content().string(containsString("Stroke 3")));
	}

	@Test
	@WithUserDetails("player")
	void reasonsOfAnotherShotTypeAreNotSaved() throws Exception {
		int id = startRound();
		int teeReason = reasons.findAll()
			.stream()
			.filter(r -> r.getCode().equals("tee_ignored_hazard"))
			.findFirst()
			.orElseThrow()
			.getId();
		mvc.perform(post("/rounds/" + id + "/holes/3/shots").with(csrf())
			.param("shotType", "PUTT")
			.param("startLie", "GREEN")
			.param("startDistM", "8")
			.param("endLie", "GREEN")
			.param("endDistM", "3")
			.param("reasonIds", String.valueOf(teeReason))).andExpect(status().is3xxRedirection());
		assertThat(rounds.get(id, player()).hole(3).orElseThrow().getShots().get(0).getReasons()).isEmpty();
	}

	@Test
	@WithUserDetails("player")
	void logBadTeeShotShowsVerdictAndTierReasons() throws Exception {
		int id = startRound();
		mvc.perform(post("/rounds/" + id + "/holes/1/next").with(csrf()).param("score", "7").param("go", "bad"))
			.andExpect(redirectedUrl("/rounds/" + id + "/holes/1?bad=true"));
		mvc.perform(get("/rounds/" + id + "/holes/1").param("bad", "true"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Played towards the trouble on the hole")))
			// LOW-tier-only reason is hidden for an 18 handicap until "show all"
			.andExpect(content().string(not(containsString("Wrong shot shape for the hole"))));
		mvc.perform(get("/rounds/" + id + "/reasons").param("shotType", "TEE").param("showAll", "true"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Wrong shot shape for the hole")));

		int reasonId = reasons.findAll()
			.stream()
			.filter(r -> r.getCode().equals("tee_ignored_hazard"))
			.findFirst()
			.orElseThrow()
			.getId();
		mvc.perform(post("/rounds/" + id + "/holes/1/shots").with(csrf())
			.param("shotType", "TEE")
			.param("startLie", "TEE")
			.param("startDistM", "365")
			.param("club", "DRIVER")
			.param("endLie", "TEE")
			.param("endDistM", "365")
			.param("penaltyStrokes", "1")
			.param("reasonIds", String.valueOf(reasonId)))
			.andExpect(redirectedUrl("/rounds/" + id + "/holes/1"))
			.andExpect(flash().attributeExists("verdict"));

		Shot shot = rounds.get(id, player()).hole(1).orElseThrow().getShots().get(0);
		assertThat(shot.getVerdict()).isEqualTo(Verdict.BAD);
		assertThat(shot.getSgValue()).isEqualTo(-2.0);
		assertThat(shot.getReasons()).extracting("code").containsExactly("tee_ignored_hazard");
		assertThat(rounds.get(id, player()).hole(1).orElseThrow().isHadBadShot()).isTrue();

		mvc.perform(get("/rounds/" + id + "/holes/1"))
			.andExpect(content().string(containsString("Log another bad shot")));
		mvc.perform(get("/rounds/" + id))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("-2.00")));

		mvc.perform(post("/rounds/" + id + "/holes/1/shots/" + shot.getId() + "/delete").with(csrf()))
			.andExpect(redirectedUrl("/rounds/" + id + "/holes/1"));
		assertThat(rounds.get(id, player()).hole(1).orElseThrow().getShots()).isEmpty();
	}

	@Test
	@WithUserDetails("player")
	void shotFormSwitchesDefaultsByShotType() throws Exception {
		int id = startRound();
		mvc.perform(get("/rounds/" + id + "/holes/1/shot-form").param("shotType", "PUTT"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Lag putt too short")))
			.andExpect(content().string(not(containsString("<html"))));
	}

	@Test
	@WithUserDetails("player")
	void invalidShotRedisplaysForm() throws Exception {
		int id = startRound();
		mvc.perform(post("/rounds/" + id + "/holes/2/shots").with(csrf())
			.param("shotType", "APPROACH")
			.param("startLie", "FAIRWAY")
			.param("endLie", "ROUGH"))
			.andExpect(status().isOk())
			.andExpect(view().name("rounds/hole"))
			.andExpect(content().string(containsString("enter how far from the hole the ball ended")));
	}

	@Test
	@WithUserDetails("player")
	void roundsArePrivateToTheirPlayer() throws Exception {
		int id = startRound();
		mvc.perform(get("/rounds")).andExpect(content().string(containsString("Demo Golf Club")));
		mvc.perform(get("/rounds/" + id).with(user("admin").roles("ADMIN"))).andExpect(status().isNotFound());
		mvc.perform(post("/rounds/" + id + "/holes/1/next").with(user("admin").roles("ADMIN")).with(csrf()))
			.andExpect(status().isNotFound());
	}

	@Test
	@WithUserDetails("player")
	void deleteRound() throws Exception {
		int id = startRound();
		mvc.perform(post("/rounds/" + id + "/delete").with(csrf())).andExpect(redirectedUrl("/rounds"));
		mvc.perform(get("/rounds/" + id)).andExpect(status().isNotFound());
	}

}
