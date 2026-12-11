package com.strokesfailed.round;

/**
 * Manually picked rain.
 */
public enum Rain {

	NONE("Dry"),

	LIGHT("Light rain"),

	HEAVY("Heavy rain");

	private final String label;

	Rain(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
