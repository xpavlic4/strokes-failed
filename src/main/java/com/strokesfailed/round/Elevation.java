package com.strokesfailed.round;

/**
 * Height of the target relative to the ball.
 */
public enum Elevation {

	LEVEL("Level"),

	UPHILL("Uphill"),

	STEEP_UPHILL("Steep uphill"),

	DOWNHILL("Downhill"),

	STEEP_DOWNHILL("Steep downhill");

	private final String label;

	Elevation(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
