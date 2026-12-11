package com.strokesfailed.round;

/**
 * Flag position on the green.
 */
public enum PinPosition {

	FRONT_LEFT("Front left"),

	FRONT_CENTER("Front centre"),

	FRONT_RIGHT("Front right"),

	MIDDLE_LEFT("Middle left"),

	MIDDLE_CENTER("Middle centre"),

	MIDDLE_RIGHT("Middle right"),

	BACK_LEFT("Back left"),

	BACK_CENTER("Back centre"),

	BACK_RIGHT("Back right");

	private final String label;

	PinPosition(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
