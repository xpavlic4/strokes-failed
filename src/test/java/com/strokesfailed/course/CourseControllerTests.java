package com.strokesfailed.course;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Runs against the dev demo data: user "admin" (ADMIN) and "player" (PLAYER), course 1.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
class CourseControllerTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	CourseService courses;

	@Test
	void anonymousIsSentToLogin() throws Exception {
		mvc.perform(get("/courses")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
	}

	@Test
	@WithUserDetails("player")
	void playerCanBrowseCourses() throws Exception {
		mvc.perform(get("/courses"))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("Demo Golf Club")));
		mvc.perform(get("/courses/1"))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("Out of bounds left")));
	}

	@Test
	@WithUserDetails("player")
	void playerCannotChangeCourses() throws Exception {
		mvc.perform(get("/courses/new")).andExpect(status().isForbidden());
		mvc.perform(get("/courses/1/edit")).andExpect(status().isForbidden());
		mvc.perform(post("/courses/new").with(csrf()).param("name", "Sneaky").param("holeCount", "9"))
			.andExpect(status().isForbidden());
		mvc.perform(post("/courses/1/tees").with(csrf()).param("name", "Black")).andExpect(status().isForbidden());
	}

	@Test
	@WithUserDetails("admin")
	void adminCreatesCourseWithHoles() throws Exception {
		mvc.perform(get("/courses/new")).andExpect(status().isOk());
		mvc.perform(post("/courses/new").with(csrf()).param("name", "Nine Hole GC").param("holeCount", "9"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrlPattern("/courses/*/edit"));
		Course created = courses.list()
			.stream()
			.filter(c -> c.getName().equals("Nine Hole GC"))
			.findFirst()
			.orElseThrow();
		assertThat(courses.get(created.getId()).getHoles()).hasSize(9);
	}

	@Test
	@WithUserDetails("admin")
	void postWithoutCsrfIsRejected() throws Exception {
		mvc.perform(post("/courses/new").param("name", "No token").param("holeCount", "9"))
			.andExpect(status().isForbidden());
	}

	@Test
	@WithUserDetails("admin")
	void adminEditsHoleCard() throws Exception {
		Course course = courses.get(1);
		Hole first = course.getHoles().get(0);
		var request = post("/courses/1/edit").with(csrf()).param("name", "Demo Golf Club").param("location", "Vienna");
		for (int i = 0; i < course.getHoles().size(); i++) {
			Hole h = course.getHoles().get(i);
			request.param("holes[" + i + "].id", String.valueOf(h.getId()))
				.param("holes[" + i + "].number", String.valueOf(h.getNumber()))
				.param("holes[" + i + "].par", String.valueOf(h == first ? 5 : h.getPar()))
				.param("holes[" + i + "].lengthM", "300")
				.param("holes[" + i + "].strokeIndex", String.valueOf(h.getStrokeIndex()));
		}
		mvc.perform(request).andExpect(status().is3xxRedirection());
		Hole saved = courses.get(1).getHoles().get(0);
		assertThat(saved.getPar()).isEqualTo(5);
		assertThat(saved.getLengthM()).isEqualTo(300);
	}

	@Test
	@WithUserDetails("admin")
	void invalidHoleCardShowsForm() throws Exception {
		Hole first = courses.get(1).getHoles().get(0);
		mvc.perform(post("/courses/1/edit").with(csrf())
			.param("name", "Demo Golf Club")
			.param("holes[0].id", String.valueOf(first.getId()))
			.param("holes[0].number", "1")
			.param("holes[0].par", "9")).andExpect(status().isOk()).andExpect(view().name("courses/edit"));
	}

	@Test
	@WithUserDetails("admin")
	void adminAddsAndRemovesTeeWithHtmxFragment() throws Exception {
		mvc.perform(post("/courses/1/tees").with(csrf())
			.header("HX-Request", "true")
			.param("name", "White")
			.param("rating", "73.4")
			.param("slope", "133"))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("White")))
			.andExpect(content().string(Matchers.not(Matchers.containsString("<html"))));
		Tee white = courses.get(1)
			.getTees()
			.stream()
			.filter(t -> t.getName().equals("White"))
			.findFirst()
			.orElseThrow();
		mvc.perform(post("/courses/1/tees/" + white.getId() + "/delete").with(csrf())).andExpect(status().isOk());
		assertThat(courses.get(1).getTees()).noneMatch(t -> t.getName().equals("White"));
	}

	@Test
	@WithUserDetails("admin")
	void teeUsedInARoundIsKept() throws Exception {
		mvc.perform(post("/courses/1/tees").with(csrf()).param("name", "Blue"));
		Tee blue = courses.get(1).getTees().stream().filter(t -> t.getName().equals("Blue")).findFirst().orElseThrow();
		mvc.perform(post("/rounds").with(csrf())
			.param("courseId", "1")
			.param("teeId", String.valueOf(blue.getId()))
			.param("playedAt", "2026-06-01T09:30")
			.param("roundType", "CASUAL")
			.param("handicap", "18.4")).andExpect(status().is3xxRedirection());
		mvc.perform(post("/courses/1/tees/" + blue.getId() + "/delete").with(csrf()))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("cannot be removed")));
		assertThat(courses.get(1).getTees()).anyMatch(t -> t.getName().equals("Blue"));
	}

	@Test
	@WithUserDetails("admin")
	void adminAddsAndRemovesHazard() throws Exception {
		Hole hole = courses.get(1).getHoles().get(4);
		mvc.perform(post("/courses/1/holes/" + hole.getId() + "/hazards").with(csrf())
			.param("shotType", "TEE")
			.param("hazard", "TREES")
			.param("side", "RIGHT"))
			.andExpect(status().isOk())
			.andExpect(content().string(Matchers.containsString("Trees right")));
		HoleHazard added = courses.get(1).getHoles().get(4).getHazards().get(0);
		assertThat(courses.get(1).getHoles().get(4).hazardsFor(HoleSection.TEE)).hasSize(1);
		mvc.perform(post("/courses/1/holes/" + hole.getId() + "/hazards/" + added.getId() + "/delete").with(csrf()))
			.andExpect(status().isOk());
		assertThat(courses.get(1).getHoles().get(4).getHazards()).isEmpty();
	}

}
