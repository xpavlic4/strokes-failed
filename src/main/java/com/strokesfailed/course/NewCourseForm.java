package com.strokesfailed.course;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * First step of adding a course: name, place and number of holes.
 */
public class NewCourseForm {

	@NotBlank
	@Size(max = 120)
	private String name;

	@Size(max = 120)
	private String location;

	@NotNull
	private Integer holeCount = 18;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public Integer getHoleCount() {
		return holeCount;
	}

	public void setHoleCount(Integer holeCount) {
		this.holeCount = holeCount;
	}

}
