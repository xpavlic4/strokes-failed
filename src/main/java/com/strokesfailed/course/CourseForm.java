package com.strokesfailed.course;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Edits a course's name, place and hole card.
 */
public class CourseForm {

	@NotBlank
	@Size(max = 120)
	private String name;

	@Size(max = 120)
	private String location;

	@Valid
	private List<HoleRow> holes = new ArrayList<>();

	public static CourseForm of(Course course) {
		CourseForm form = new CourseForm();
		form.setName(course.getName());
		form.setLocation(course.getLocation());
		for (Hole hole : course.getHoles()) {
			HoleRow row = new HoleRow();
			row.setId(hole.getId());
			row.setNumber(hole.getNumber());
			row.setPar(hole.getPar());
			row.setLengthM(hole.getLengthM());
			row.setStrokeIndex(hole.getStrokeIndex());
			form.getHoles().add(row);
		}
		return form;
	}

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

	public List<HoleRow> getHoles() {
		return holes;
	}

	public void setHoles(List<HoleRow> holes) {
		this.holes = holes;
	}

	/**
	 * One row of the hole card.
	 */
	public static class HoleRow {

		private Integer id;

		private Integer number;

		@NotNull
		@Min(3)
		@Max(6)
		private Integer par;

		@Min(1)
		@Max(1000)
		private Integer lengthM;

		@Min(1)
		@Max(18)
		private Integer strokeIndex;

		public Integer getId() {
			return id;
		}

		public void setId(Integer id) {
			this.id = id;
		}

		public Integer getNumber() {
			return number;
		}

		public void setNumber(Integer number) {
			this.number = number;
		}

		public Integer getPar() {
			return par;
		}

		public void setPar(Integer par) {
			this.par = par;
		}

		public Integer getLengthM() {
			return lengthM;
		}

		public void setLengthM(Integer lengthM) {
			this.lengthM = lengthM;
		}

		public Integer getStrokeIndex() {
			return strokeIndex;
		}

		public void setStrokeIndex(Integer strokeIndex) {
			this.strokeIndex = strokeIndex;
		}

	}

}
