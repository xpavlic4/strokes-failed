package com.strokesfailed.course;

/**
 * Part of the hole a hazard affects (tee shot, approach, on and around the green).
 */
public enum HoleSection {

	TEE("Tee shot"),

	APPROACH("Approach"),

	GREEN("Around the green");

	private final String label;

	HoleSection(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
