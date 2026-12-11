package com.strokesfailed;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;
import org.testcontainers.DockerClientFactory;

import com.strokesfailed.player.HcpLevel;
import com.strokesfailed.reason.ReasonRepository;
import com.strokesfailed.round.Lie;
import com.strokesfailed.sg.StrokesGainedService;

/**
 * Runs the Flyway migrations and Hibernate validation against a real Postgres from docker
 * compose. Skipped when Docker is not available.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = { "spring.docker.compose.skip.in-tests=false", //
		"spring.docker.compose.start.arguments=--force-recreate,--renew-anon-volumes,postgres",
		"POSTGRES_PASS=strokes" })
@ActiveProfiles("postgres")
@DisabledInNativeImage
class PostgresIntegrationTests {

	@LocalServerPort
	int port;

	@Autowired
	ReasonRepository reasons;

	@Autowired
	StrokesGainedService sg;

	@BeforeAll
	static void available() {
		assumeTrue(DockerClientFactory.instance().isDockerAvailable(), "Docker not available");
	}

	public static void main(String[] args) {
		new SpringApplicationBuilder(StrokesFailedApplication.class) //
			.profiles("postgres") //
			.properties("spring.docker.compose.start.arguments=postgres", "POSTGRES_PASS=strokes") //
			.run(args);
	}

	@Test
	void seedDataIsMigrated() {
		assertThat(reasons.count()).isGreaterThan(30);
		assertThat(sg.expectedStrokes(HcpLevel.MID, Lie.GREEN, 3)).isGreaterThan(1);
	}

	@Test
	void homePageRenders() {
		RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
		ResponseEntity<String> result = restClient.get().uri("/").retrieve().toEntity(String.class);
		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
	}

}
