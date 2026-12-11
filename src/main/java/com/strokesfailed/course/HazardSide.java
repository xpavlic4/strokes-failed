package com.strokesfailed.course;

/**
 * Where the hazard sits relative to the target line.
 */
public enum HazardSide {

	LEFT("Left"),

	RIGHT("Right"),

	SHORT("Short"),

	LONG("Long");

	private final String label;

	HazardSide(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
