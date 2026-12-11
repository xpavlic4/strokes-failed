package com.strokesfailed.player;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Makes the signed-in player ({@code currentPlayer}) and whether sign-up is open
 * ({@code registrationEnabled}) available to every page.
 */
@ControllerAdvice
class CurrentPlayerAdvice {

	private final CurrentPlayer currentPlayer;

	private final boolean registrationEnabled;

	CurrentPlayerAdvice(CurrentPlayer currentPlayer,
			@Value("${app.registration.enabled:true}") boolean registrationEnabled) {
		this.currentPlayer = currentPlayer;
		this.registrationEnabled = registrationEnabled;
	}

	@ModelAttribute("registrationEnabled")
	boolean registrationEnabled() {
		return registrationEnabled;
	}

	@ModelAttribute("currentPlayer")
	Player currentPlayer() {
		return currentPlayer.get().orElse(null);
	}

}
