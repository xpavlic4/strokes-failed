package com.strokesfailed.round;

/**
 * Where the ball lies at the start or end of a shot. HOLED is only valid as an end lie.
 */
public enum Lie {

	TEE("Tee"),

	FAIRWAY("Fairway"),

	ROUGH("Rough"),

	SAND("Sand"),

	RECOVERY("Recovery (trees, blocked)"),

	GREEN("Green"),

	HOLED("Holed");

	private final String label;

	Lie(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
