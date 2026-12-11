package com.strokesfailed.course;

import java.util.ArrayList;
import java.util.List;

import com.strokesfailed.model.BaseEntity;
import com.strokesfailed.player.Player;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * A golf course, shared by all players. Only admins create and edit courses.
 */
@Entity
@Table(name = "courses")
public class Course extends BaseEntity {

	private String name;

	private String location;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "created_by")
	private Player createdBy;

	@OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("name")
	private List<Tee> tees = new ArrayList<>();

	@OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("number")
	private List<Hole> holes = new ArrayList<>();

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

	public Player getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(Player createdBy) {
		this.createdBy = createdBy;
	}

	public List<Tee> getTees() {
		return tees;
	}

	public List<Hole> getHoles() {
		return holes;
	}

	public void addTee(Tee tee) {
		tee.setCourse(this);
		tees.add(tee);
	}

	public void addHole(Hole hole) {
		hole.setCourse(this);
		holes.add(hole);
	}

	public int getPar() {
		return holes.stream().mapToInt(Hole::getPar).sum();
	}

}
