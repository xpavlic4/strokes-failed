package com.strokesfailed.round;

/**
 * Stance / lie slope.
 */
public enum Slope {

	FLAT("Flat"),

	UPHILL("Uphill lie"),

	DOWNHILL("Downhill lie"),

	ABOVE("Ball above feet"),

	BELOW("Ball below feet");

	private final String label;

	Slope(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
