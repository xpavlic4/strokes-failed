package com.strokesfailed.round;

/**
 * Manually picked wind strength.
 */
public enum WindStrength {

	CALM("Calm"),

	LIGHT("Light"),

	MODERATE("Moderate"),

	STRONG("Strong");

	private final String label;

	WindStrength(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
