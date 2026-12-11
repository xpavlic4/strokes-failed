package com.strokesfailed.round;

/**
 * Compass wind direction (where the wind comes from).
 */
public enum WindDirection {

	N("N"),

	NE("NE"),

	E("E"),

	SE("SE"),

	S("S"),

	SW("SW"),

	W("W"),

	NW("NW");

	private final String label;

	WindDirection(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
