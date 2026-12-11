package com.strokesfailed.player;

import java.util.Optional;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Looks up the signed-in player.
 */
@Component
public class CurrentPlayer {

	private final PlayerRepository players;

	public CurrentPlayer(PlayerRepository players) {
		this.players = players;
	}

	public Optional<Player> get() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
			return Optional.empty();
		}
		return players.findByUsername(auth.getName());
	}

	public Player require() {
		return get().orElseThrow(() -> new IllegalStateException("No signed-in player"));
	}

}
