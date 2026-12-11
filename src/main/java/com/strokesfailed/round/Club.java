package com.strokesfailed.round;

/**
 * Club used for the shot.
 */
public enum Club {

	DRIVER("Driver"),

	WOOD_3("3 wood"),

	WOOD_5("5 wood"),

	HYBRID("Hybrid"),

	IRON_3("3 iron"),

	IRON_4("4 iron"),

	IRON_5("5 iron"),

	IRON_6("6 iron"),

	IRON_7("7 iron"),

	IRON_8("8 iron"),

	IRON_9("9 iron"),

	PW("Pitching wedge"),

	GW("Gap wedge"),

	SW("Sand wedge"),

	LW("Lob wedge"),

	PUTTER("Putter");

	private final String label;

	Club(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
