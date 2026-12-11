package com.strokesfailed.player;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Sign-up form for a new player.
 */
public class RegistrationForm {

	@NotBlank
	@Size(max = 100)
	private String name;

	@NotBlank
	@Pattern(regexp = "[A-Za-z0-9._-]{3,50}", message = "3-50 letters, digits, dots, dashes or underscores")
	private String username;

	@NotBlank
	@Size(min = 8, max = 72, message = "at least 8 characters")
	private String password;

	@NotNull
	@DecimalMin("-10")
	@DecimalMax("54")
	private Double handicap;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Double getHandicap() {
		return handicap;
	}

	public void setHandicap(Double handicap) {
		this.handicap = handicap;
	}

}
