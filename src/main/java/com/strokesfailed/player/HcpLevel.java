package com.strokesfailed.player;

/**
 * Handicap tier. Drives which bad-shot reasons are shown by default and how strict the
 * strokes-gained verdict is. Ordered from least to most skilled.
 */
public enum HcpLevel {

	/** Handicap 28 and above. */
	HIGH("28+", -0.5),

	/** Handicap 11 to 27. */
	MID("11-27", -0.4),

	/** Handicap 10 and below. */
	LOW("10 and below", -0.3);

	/** Strokes gained above this is a good shot, for every tier. */
	public static final double GOOD_THRESHOLD = 0.2;

	private final String label;

	private final double badThreshold;

	HcpLevel(String label, double badThreshold) {
		this.label = label;
		this.badThreshold = badThreshold;
	}

	public String getLabel() {
		return label;
	}

	/**
	 * A shot that gains this many strokes or fewer is bad for a player of this tier.
	 */
	public double getBadThreshold() {
		return badThreshold;
	}

	/**
	 * Whether this tier is at least as skilled as {@code other}.
	 */
	public boolean isAtLeast(HcpLevel other) {
		return ordinal() >= other.ordinal();
	}

	public static HcpLevel forHandicap(double handicap) {
		long playing = Math.round(handicap);
		if (playing <= 10) {
			return LOW;
		}
		if (playing <= 27) {
			return MID;
		}
		return HIGH;
	}

}
