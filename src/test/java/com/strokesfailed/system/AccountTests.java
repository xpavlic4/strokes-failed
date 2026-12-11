package com.strokesfailed.system;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import com.strokesfailed.player.HcpLevel;
import com.strokesfailed.player.Player;
import com.strokesfailed.player.PlayerRepository;
import com.strokesfailed.player.Role;

@SpringBootTest(properties = { "app.admin.username=boss", "app.admin.password=boss-secret" })
@AutoConfigureMockMvc
@DirtiesContext
class AccountTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	PlayerRepository players;

	@Test
	void homePageIsPublic() throws Exception {
		mvc.perform(get("/")).andExpect(status().isOk());
		mvc.perform(get("/login")).andExpect(status().isOk());
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
	}

	@Test
	void demoUsersCanSignIn() throws Exception {
		mvc.perform(formLogin().user("player").password("player")).andExpect(authenticated().withRoles("PLAYER"));
		mvc.perform(formLogin().user("admin").password("admin")).andExpect(authenticated().withRoles("ADMIN"));
		mvc.perform(formLogin().user("player").password("wrong")).andExpect(unauthenticated());
	}

	@Test
	void adminIsBootstrappedFromProperties() throws Exception {
		Player boss = players.findByUsername("boss").orElseThrow();
		assertThat(boss.getRole()).isEqualTo(Role.ADMIN);
		mvc.perform(formLogin().user("boss").password("boss-secret")).andExpect(authenticated().withRoles("ADMIN"));
	}

	@Test
	void playerCanRegisterAndSignIn() throws Exception {
		mvc.perform(post("/register").with(csrf())
			.param("name", "Jana Novak")
			.param("username", "jana")
			.param("password", "long-enough-pw")
			.param("handicap", "31.2")).andExpect(redirectedUrl("/login?registered"));
		Player jana = players.findByUsername("jana").orElseThrow();
		assertThat(jana.getRole()).isEqualTo(Role.PLAYER);
		assertThat(jana.getHcpLevel()).isEqualTo(HcpLevel.HIGH);
		assertThat(jana.getPasswordHash()).startsWith("{bcrypt}");
		mvc.perform(formLogin().user("jana").password("long-enough-pw")).andExpect(authenticated());
	}

	@Test
	void registrationRejectsDuplicateAndShortPassword() throws Exception {
		mvc.perform(post("/register").with(csrf())
			.param("name", "Copy")
			.param("username", "player")
			.param("password", "short")
			.param("handicap", "12")).andExpect(status().isOk()).andExpect(view().name("account/register"));
	}

}
