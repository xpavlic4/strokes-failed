package com.strokesfailed.round;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.strokesfailed.course.Course;
import com.strokesfailed.course.CourseService;
import com.strokesfailed.player.CurrentPlayer;
import com.strokesfailed.player.HcpLevel;
import com.strokesfailed.player.Player;
import com.strokesfailed.reason.Reason;
import com.strokesfailed.reason.ReasonService;
import com.strokesfailed.sg.StrokesGained;

/**
 * The post-round review: start a round, step through it hole by hole and log the shots
 * that went badly.
 */
@Controller
class RoundController {

	private final RoundService rounds;

	private final CourseService courses;

	private final ReasonService reasons;

	private final CurrentPlayer currentPlayer;

	private final ZoneId timeZone;

	RoundController(RoundService rounds, CourseService courses, ReasonService reasons, CurrentPlayer currentPlayer,
			@Value("${app.time-zone:Europe/Vienna}") ZoneId timeZone) {
		this.rounds = rounds;
		this.courses = courses;
		this.reasons = reasons;
		this.currentPlayer = currentPlayer;
		this.timeZone = timeZone;
	}

	@ModelAttribute
	void options(Model model) {
		model.addAttribute("roundTypes", RoundType.values());
		model.addAttribute("windStrengths", WindStrength.values());
		model.addAttribute("windDirections", WindDirection.values());
		model.addAttribute("rains", Rain.values());
		model.addAttribute("shotTypes", ShotType.values());
		model.addAttribute("lies", Lie.values());
		model.addAttribute("clubs", Club.values());
		model.addAttribute("elevations", Elevation.values());
		model.addAttribute("slopes", Slope.values());
		model.addAttribute("pinPositions", PinPosition.values());
	}

	@GetMapping("/rounds")
	String list(Model model) {
		model.addAttribute("rounds", rounds.roundsOf(currentPlayer.require()));
		return "rounds/list";
	}

	@GetMapping("/rounds/new")
	String newRound(Model model) {
		StartRoundForm form = new StartRoundForm();
		form.setPlayedAt(LocalDateTime.now(timeZone).truncatedTo(ChronoUnit.HOURS));
		form.setHandicap(currentPlayer.require().getHandicap());
		List<Course> all = courses.list();
		if (all.size() == 1) {
			form.setCourseId(all.get(0).getId());
		}
		return startForm(form, model);
	}

	@GetMapping("/rounds/tees")
	String tees(@RequestParam(required = false) Integer courseId, Model model) {
		model.addAttribute("tees", courseId == null ? List.of() : courses.get(courseId).getTees());
		model.addAttribute("teeId", null);
		return "rounds/new :: teeOptions";
	}

	@PostMapping("/rounds")
	String start(@Validated @ModelAttribute("form") StartRoundForm form, BindingResult result, Model model) {
		if (result.hasErrors()) {
			return startForm(form, model);
		}
		Round round = rounds.start(currentPlayer.require(), form);
		return "redirect:/rounds/" + round.getId() + "/holes/1";
	}

	@GetMapping("/rounds/{id}")
	String summary(@PathVariable int id, Model model) {
		model.addAttribute("round", rounds.get(id, currentPlayer.require()));
		return "rounds/summary";
	}

	@PostMapping("/rounds/{id}/delete")
	String delete(@PathVariable int id, RedirectAttributes redirect) {
		rounds.delete(id, currentPlayer.require());
		redirect.addFlashAttribute("message", "Round deleted");
		return "redirect:/rounds";
	}

	@GetMapping("/rounds/{id}/holes/{number}")
	String hole(@PathVariable int id, @PathVariable int number, @RequestParam(defaultValue = "false") boolean bad,
			Model model) {
		Round round = holeModel(id, number, model);
		if (bad) {
			RoundHole hole = (RoundHole) model.getAttribute("hole");
			ShotType type = nextShotType(hole);
			shotFormModel(ShotForm.defaultsFor(type, hole.getHole()), round.getHcpLevel(), false, model);
		}
		return "rounds/hole";
	}

	@PostMapping("/rounds/{id}/holes/{number}/next")
	String next(@PathVariable int id, @PathVariable int number, @RequestParam(required = false) Integer score,
			@RequestParam(defaultValue = "next") String go) {
		Player player = currentPlayer.require();
		rounds.saveScore(id, number, score, player);
		Round round = rounds.get(id, player);
		if ("bad".equals(go)) {
			return "redirect:/rounds/" + id + "/holes/" + number + "?bad=true";
		}
		if ("prev".equals(go)) {
			return "redirect:/rounds/" + id + "/holes/" + Math.max(1, number - 1);
		}
		if (number >= round.getHoleCount()) {
			return "redirect:/rounds/" + id;
		}
		return "redirect:/rounds/" + id + "/holes/" + (number + 1);
	}

	@GetMapping("/rounds/{id}/holes/{number}/shot-form")
	String shotForm(@PathVariable int id, @PathVariable int number, @RequestParam ShotType shotType, Model model) {
		Round round = holeModel(id, number, model);
		RoundHole hole = (RoundHole) model.getAttribute("hole");
		shotFormModel(ShotForm.defaultsFor(shotType, hole.getHole()), round.getHcpLevel(), false, model);
		return "rounds/hole :: shotForm";
	}

	@GetMapping("/rounds/{id}/reasons")
	String reasonList(@PathVariable int id, @RequestParam ShotType shotType,
			@RequestParam(defaultValue = "false") boolean showAll,
			@RequestParam(required = false) List<Integer> reasonIds, Model model) {
		Round round = rounds.get(id, currentPlayer.require());
		ShotForm form = new ShotForm();
		form.setShotType(shotType);
		if (reasonIds != null) {
			form.setReasonIds(reasonIds);
		}
		model.addAttribute("round", round);
		shotFormModel(form, round.getHcpLevel(), showAll, model);
		return "rounds/hole :: reasonList";
	}

	@PostMapping("/rounds/{id}/holes/{number}/shots")
	String addShot(@PathVariable int id, @PathVariable int number, @Validated @ModelAttribute("shot") ShotForm form,
			BindingResult result, @RequestParam(defaultValue = "false") boolean showAll, Model model,
			RedirectAttributes redirect) {
		if (result.hasErrors()) {
			Round round = holeModel(id, number, model);
			shotFormModel(form, round.getHcpLevel(), showAll, model);
			return "rounds/hole";
		}
		StrokesGained sg = rounds.addShot(id, number, form, currentPlayer.require());
		redirect.addFlashAttribute("verdict", sg);
		return "redirect:/rounds/" + id + "/holes/" + number;
	}

	@PostMapping("/rounds/{id}/holes/{number}/shots/{shotId}/delete")
	String deleteShot(@PathVariable int id, @PathVariable int number, @PathVariable int shotId) {
		rounds.deleteShot(id, number, shotId, currentPlayer.require());
		return "redirect:/rounds/" + id + "/holes/" + number;
	}

	private String startForm(StartRoundForm form, Model model) {
		model.addAttribute("form", form);
		model.addAttribute("courses", courses.list());
		model.addAttribute("tees", form.getCourseId() == null ? List.of() : courses.get(form.getCourseId()).getTees());
		model.addAttribute("teeId", form.getTeeId());
		return "rounds/new";
	}

	private Round holeModel(int id, int number, Model model) {
		Round round = rounds.get(id, currentPlayer.require());
		RoundHole hole = round.hole(number).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		model.addAttribute("round", round);
		model.addAttribute("hole", hole);
		return round;
	}

	private void shotFormModel(ShotForm form, HcpLevel level, boolean showAll, Model model) {
		if (!model.containsAttribute("shot")) {
			model.addAttribute("shot", form);
		}
		List<Reason> list = reasons.reasonsFor(form.getShotType(), level, showAll);
		model.addAttribute("reasons", list);
		model.addAttribute("showAll", showAll);
		model.addAttribute("logging", true);
	}

	/**
	 * Guess the kind of the next bad shot from what was logged on the hole so far.
	 */
	private static ShotType nextShotType(RoundHole hole) {
		if (hole.getShots().isEmpty()) {
			return ShotType.TEE;
		}
		Shot last = hole.getShots().get(hole.getShots().size() - 1);
		return switch (last.getEndLie()) {
			case TEE -> ShotType.TEE;
			case GREEN, HOLED -> ShotType.PUTT;
			default -> last.getEndDistM() <= 30 ? ShotType.AROUND_GREEN : ShotType.APPROACH;
		};
	}

}
