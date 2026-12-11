package com.strokesfailed.course;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.strokesfailed.player.CurrentPlayer;

/**
 * Course pages. Browsing is open to every signed-in player; everything that changes a
 * course is restricted to admins in {@code SecurityConfiguration}.
 */
@Controller
class CourseController {

	private final CourseService courses;

	private final CurrentPlayer currentPlayer;

	CourseController(CourseService courses, CurrentPlayer currentPlayer) {
		this.courses = courses;
		this.currentPlayer = currentPlayer;
	}

	@ModelAttribute
	void options(Model model) {
		model.addAttribute("sections", HoleSection.values());
		model.addAttribute("hazardTypes", HazardType.values());
		model.addAttribute("hazardSides", HazardSide.values());
	}

	@GetMapping("/courses")
	String list(Model model) {
		model.addAttribute("courses", courses.list());
		return "courses/list";
	}

	@GetMapping("/courses/{id}")
	String show(@PathVariable int id, Model model) {
		model.addAttribute("course", courses.get(id));
		return "courses/detail";
	}

	// --- admin ---

	@GetMapping("/courses/new")
	String newForm(Model model) {
		model.addAttribute("form", new NewCourseForm());
		return "courses/new";
	}

	@PostMapping("/courses/new")
	String create(@Validated @ModelAttribute("form") NewCourseForm form, BindingResult result) {
		if (result.hasErrors()) {
			return "courses/new";
		}
		Course course = courses.create(form, currentPlayer.require());
		return "redirect:/courses/" + course.getId() + "/edit";
	}

	@GetMapping("/courses/{id}/edit")
	String edit(@PathVariable int id, Model model) {
		Course course = courses.get(id);
		model.addAttribute("course", course);
		model.addAttribute("form", CourseForm.of(course));
		model.addAttribute("teeForm", new TeeForm());
		return "courses/edit";
	}

	@PostMapping("/courses/{id}/edit")
	String update(@PathVariable int id, @Validated @ModelAttribute("form") CourseForm form, BindingResult result,
			Model model, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			model.addAttribute("course", courses.get(id));
			model.addAttribute("teeForm", new TeeForm());
			return "courses/edit";
		}
		courses.update(id, form);
		redirect.addFlashAttribute("message", "Course saved");
		return "redirect:/courses/" + id + "/edit";
	}

	@PostMapping("/courses/{id}/tees")
	String addTee(@PathVariable int id, @Validated @ModelAttribute("teeForm") TeeForm form, BindingResult result,
			Model model) {
		if (result.hasErrors()) {
			model.addAttribute("course", courses.get(id));
			return "courses/edit :: tees";
		}
		model.addAttribute("course", courses.addTee(id, form));
		model.addAttribute("teeForm", new TeeForm());
		return "courses/edit :: tees";
	}

	@PostMapping("/courses/{id}/tees/{teeId}/delete")
	String removeTee(@PathVariable int id, @PathVariable int teeId, Model model) {
		if (!courses.removeTee(id, teeId)) {
			model.addAttribute("teeError", "This tee was used in rounds, so it cannot be removed.");
		}
		model.addAttribute("course", courses.get(id));
		model.addAttribute("teeForm", new TeeForm());
		return "courses/edit :: tees";
	}

	@PostMapping("/courses/{id}/holes/{holeId}/hazards")
	String addHazard(@PathVariable int id, @PathVariable int holeId, @RequestParam HoleSection shotType,
			@RequestParam HazardType hazard, @RequestParam HazardSide side, Model model) {
		model.addAttribute("courseId", id);
		model.addAttribute("hole", courses.addHazard(id, holeId, shotType, hazard, side));
		return "courses/edit :: hazards";
	}

	@PostMapping("/courses/{id}/holes/{holeId}/hazards/{hazardId}/delete")
	String removeHazard(@PathVariable int id, @PathVariable int holeId, @PathVariable int hazardId, Model model) {
		model.addAttribute("courseId", id);
		model.addAttribute("hole", courses.removeHazard(id, holeId, hazardId));
		return "courses/edit :: hazards";
	}

}
