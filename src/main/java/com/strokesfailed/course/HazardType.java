package com.strokesfailed.course;

/**
 * Kind of trouble a hole has for a given shot.
 */
public enum HazardType {

	OOB("Out of bounds"),

	WATER("Water / penalty area"),

	BUNKER("Bunker"),

	TREES("Trees"),

	DEEP_ROUGH("Deep rough"),

	STEEP_SLOPE("Steep slope"),

	FALSE_FRONT("False front");

	private final String label;

	HazardType(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
