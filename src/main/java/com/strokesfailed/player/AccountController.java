package com.strokesfailed.player;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

/**
 * Sign in and sign up.
 */
@Controller
class AccountController {

	private final PlayerRepository players;

	private final PasswordEncoder passwordEncoder;

	private final boolean registrationEnabled;

	AccountController(PlayerRepository players, PasswordEncoder passwordEncoder,
			@Value("${app.registration.enabled:true}") boolean registrationEnabled) {
		this.players = players;
		this.passwordEncoder = passwordEncoder;
		this.registrationEnabled = registrationEnabled;
	}

	@GetMapping("/login")
	String login() {
		return "account/login";
	}

	@GetMapping("/register")
	String registerForm(Model model) {
		checkEnabled();
		model.addAttribute("form", new RegistrationForm());
		return "account/register";
	}

	@PostMapping("/register")
	String register(@Validated @ModelAttribute("form") RegistrationForm form, BindingResult result) {
		checkEnabled();
		if (!result.hasFieldErrors("username") && players.existsByUsername(form.getUsername())) {
			result.rejectValue("username", "duplicate", "is already taken");
		}
		if (result.hasErrors()) {
			return "account/register";
		}
		Player player = new Player();
		player.setName(form.getName().trim());
		player.setUsername(form.getUsername());
		player.setPasswordHash(passwordEncoder.encode(form.getPassword()));
		player.setHandicap(form.getHandicap());
		player.setRole(Role.PLAYER);
		players.save(player);
		return "redirect:/login?registered";
	}

	private void checkEnabled() {
		if (!registrationEnabled) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND);
		}
	}

}
