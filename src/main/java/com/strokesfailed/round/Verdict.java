package com.strokesfailed.round;

/**
 * Strokes-gained verdict on a shot relative to the player's handicap tier.
 */
public enum Verdict {

	GOOD("Good"),

	AVERAGE("Average"),

	BAD("Bad");

	private final String label;

	Verdict(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
