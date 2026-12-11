package com.strokesfailed;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.RestClient;

import com.strokesfailed.course.Course;
import com.strokesfailed.course.CourseRepository;
import com.strokesfailed.player.Player;
import com.strokesfailed.player.PlayerRepository;
import com.strokesfailed.reason.ReasonRepository;
import com.strokesfailed.round.Lie;
import com.strokesfailed.round.Round;
import com.strokesfailed.round.RoundHole;
import com.strokesfailed.round.RoundRepository;
import com.strokesfailed.round.RoundType;
import com.strokesfailed.round.Shot;
import com.strokesfailed.round.ShotType;
import com.strokesfailed.round.Verdict;
import com.strokesfailed.sg.StrokesGainedService;

/**
 * Boots the whole app on H2 with the Flyway migrations and Hibernate schema validation.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class StrokesFailedIntegrationTests {

	@LocalServerPort
	int port;

	@Autowired
	PlayerRepository players;

	@Autowired
	CourseRepository courses;

	@Autowired
	RoundRepository rounds;

	@Autowired
	ReasonRepository reasons;

	@Autowired
	StrokesGainedService sg;

	@Autowired
	TransactionTemplate tx;

	@Test
	void homePageRenders() {
		RestClient client = RestClient.builder().baseUrl("http://localhost:" + port).build();
		ResponseEntity<String> result = client.get().uri("/").retrieve().toEntity(String.class);
		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(result.getBody()).contains("strokes", "htmx.min.js");
	}

	@Test
	void roundWithBadShotRoundTrips() {
		Integer roundId = tx.execute(status -> {
			Player player = players.findByUsername("player").orElseThrow();
			Course course = courses.findById(1).orElseThrow();
			Round round = new Round();
			round.setPlayer(player);
			round.setCourse(course);
			round.setTee(course.getTees().get(0));
			round.setPlayedAt(LocalDateTime.of(2026, 6, 1, 9, 30));
			round.setRoundType(RoundType.TOURNAMENT);
			round.setHcpAtRound(player.getHandicap());
			RoundHole hole = new RoundHole();
			hole.setHole(course.getHoles().get(0));
			hole.setScore(7);
			hole.setHadBadShot(true);
			Shot shot = new Shot();
			shot.setShotNumber(1);
			shot.setShotType(ShotType.TEE);
			shot.setStartLie(Lie.TEE);
			shot.setStartDistM(365);
			shot.setEndLie(Lie.TEE);
			shot.setEndDistM(365);
			shot.setPenaltyStrokes(1);
			shot.getReasons()
				.add(reasons.findAll()
					.stream()
					.filter(r -> r.getCode().equals("tee_ignored_hazard"))
					.findFirst()
					.orElseThrow());
			sg.apply(shot, round.getHcpLevel());
			hole.addShot(shot);
			round.addHole(hole);
			return rounds.save(round).getId();
		});
		tx.executeWithoutResult(status -> {
			Round saved = rounds.findById(roundId).orElseThrow();
			Shot shot = saved.getHoles().get(0).getShots().get(0);
			assertThat(shot.getVerdict()).isEqualTo(Verdict.BAD);
			assertThat(shot.getSgValue()).isEqualTo(-2.0);
			assertThat(shot.getReasons()).extracting("code").containsExactly("tee_ignored_hazard");
			assertThat(rounds.findByPlayerIdOrderByPlayedAtDesc(saved.getPlayer().getId())).isNotEmpty();
		});
	}

	public static void main(String[] args) {
		SpringApplication.run(StrokesFailedApplication.class, "--spring.docker.compose.lifecycle-management=NONE");
	}

}
