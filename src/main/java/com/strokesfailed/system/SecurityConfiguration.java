package com.strokesfailed.system;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.strokesfailed.player.PlayerRepository;

/**
 * Form login against the players table. Everyone signed in can browse courses; only
 * admins can create or change them.
 */
@Configuration(proxyBeanMethods = false)
class SecurityConfiguration {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http.authorizeHttpRequests(auth -> auth
			.requestMatchers("/", "/login", "/register", "/error", "/resources/**", "/webjars/**", "/actuator/health",
					"/actuator/info")
			.permitAll()
			.requestMatchers(HttpMethod.GET, "/courses/new")
			.hasRole("ADMIN")
			.requestMatchers(HttpMethod.GET, "/courses", "/courses/{id}")
			.authenticated()
			.requestMatchers("/courses/**", "/admin/**")
			.hasRole("ADMIN")
			.anyRequest()
			.authenticated())
			.formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/", false).permitAll())
			.logout(logout -> logout.logoutSuccessUrl("/?logout"));
		return http.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	UserDetailsService userDetailsService(PlayerRepository players) {
		return username -> players.findByUsername(username)
			.map(p -> User.withUsername(p.getUsername())
				.password(p.getPasswordHash())
				.roles(p.getRole().name())
				.build())
			.orElseThrow(() -> new UsernameNotFoundException(username));
	}

}
