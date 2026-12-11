package com.strokesfailed.course;

import com.strokesfailed.model.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * A set of tees on a course with its rating and slope.
 */
@Entity
@Table(name = "tees")
public class Tee extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY)
	private Course course;

	private String name;

	private Double rating;

	private Integer slope;

	public Course getCourse() {
		return course;
	}

	void setCourse(Course course) {
		this.course = course;
	}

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
