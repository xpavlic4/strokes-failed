package com.strokesfailed.player;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Creates the admin account from {@code app.admin.*} (ADMIN_USERNAME / ADMIN_PASSWORD) on
 * startup, if no player with that username exists yet.
 */
@Component
class AdminBootstrap implements ApplicationRunner {

	private static final Log log = LogFactory.getLog(AdminBootstrap.class);

	private final PlayerRepository players;

	private final PasswordEncoder passwordEncoder;

	private final String username;

	private final String password;

	private final String name;

	AdminBootstrap(PlayerRepository players, PasswordEncoder passwordEncoder,
			@Value("${app.admin.username:}") String username, @Value("${app.admin.password:}") String password,
			@Value("${app.admin.name:Admin}") String name) {
		this.players = players;
		this.passwordEncoder = passwordEncoder;
		this.username = username;
		this.password = password;
		this.name = name;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (!StringUtils.hasText(username) || !StringUtils.hasText(password) || players.existsByUsername(username)) {
			return;
		}
		Player admin = new Player();
		admin.setName(name);
		admin.setUsername(username);
		admin.setPasswordHash(passwordEncoder.encode(password));
		admin.setHandicap(54);
		admin.setRole(Role.ADMIN);
		players.save(admin);
		log.info("Created admin account '" + username + "'");
	}

}
