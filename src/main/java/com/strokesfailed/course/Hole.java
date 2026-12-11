package com.strokesfailed.course;

import java.util.ArrayList;
import java.util.List;

import com.strokesfailed.model.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * One hole of a course, with the hazards that matter for each shot.
 */
@Entity
@Table(name = "holes")
public class Hole extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY)
	private Course course;

	private int number;

	private int par;

	@Column(name = "length_m")
	private Integer lengthM;

	private Integer strokeIndex;

	@OneToMany(mappedBy = "hole", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("shotType, side")
	private List<HoleHazard> hazards = new ArrayList<>();

	public Course getCourse() {
		return course;
	}

	void setCourse(Course course) {
		this.course = course;
	}

	public int getNumber() {
		return number;
	}

	public void setNumber(int number) {
		this.number = number;
	}

	public int getPar() {
		return par;
	}

	public void setPar(int par) {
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

	public List<HoleHazard> getHazards() {
		return hazards;
	}

	public void addHazard(HoleHazard hazard) {
		hazard.setHole(this);
		hazards.add(hazard);
	}

	/**
	 * Hazards that matter for a given part of the hole, e.g. "OOB left" on the tee shot.
	 */
	public List<HoleHazard> hazardsFor(HoleSection section) {
		return hazards.stream().filter(h -> h.getShotType() == section).toList();
	}

}
