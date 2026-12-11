package com.strokesfailed.round;

/**
 * Whether the round counted.
 */
public enum RoundType {

	CASUAL("Casual"),

	TOURNAMENT("Tournament");

	private final String label;

	RoundType(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
