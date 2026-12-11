package com.strokesfailed.round;

import com.strokesfailed.course.HoleSection;

/**
 * What the shot was meant to do.
 */
public enum ShotType {

	TEE("Tee shot", HoleSection.TEE),

	APPROACH("Approach", HoleSection.APPROACH),

	AROUND_GREEN("Around the green", HoleSection.GREEN),

	PUTT("Putt", HoleSection.GREEN);

	private final String label;

	private final HoleSection section;

	ShotType(String label, HoleSection section) {
		this.label = label;
		this.section = section;
	}

	public String getLabel() {
		return label;
	}

	/**
	 * The part of the hole whose hazards apply to this shot.
	 */
	public HoleSection getSection() {
		return section;
	}

}
