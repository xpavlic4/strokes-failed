package com.strokesfailed.reason;

/**
 * Broad category of a bad-shot reason.
 */
public enum ReasonGroup {

	MENTAL("Mental"),

	STRATEGY("Strategy"),

	EXECUTION("Execution"),

	CONDITIONS("Conditions");

	private final String label;

	ReasonGroup(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}

}
