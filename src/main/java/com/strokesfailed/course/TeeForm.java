package com.strokesfailed.course;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Adds a set of tees to a course.
 */
public class TeeForm {

	@NotBlank
	@Size(max = 40)
	private String name;

	@Min(50)
	@Max(90)
	private Double rating;

	@Min(55)
	@Max(155)
	private Integer slope;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Double getRating() {
		return rating;
	}

	public void setRating(Double rating) {
		this.rating = rating;
	}

	public Integer getSlope() {
		return slope;
	}

	public void setSlope(Integer slope) {
		this.slope = slope;
	}

}
