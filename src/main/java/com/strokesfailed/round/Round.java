package com.strokesfailed.round;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.strokesfailed.course.Course;
import com.strokesfailed.course.Tee;
import com.strokesfailed.model.BaseEntity;
import com.strokesfailed.player.HcpLevel;
import com.strokesfailed.player.Player;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * A round played by a player, with manually entered conditions.
 */
@Entity
@Table(name = "rounds")
public class Round extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Player player;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Course course;

	@ManyToOne(fetch = FetchType.LAZY)
	private Tee tee;

	private LocalDateTime playedAt;

	@Enumerated(EnumType.STRING)
	private RoundType roundType = RoundType.CASUAL;

	/** Handicap when the round was played; strokes gained is judged against it. */
	private double hcpAtRound;

	@Enumerated(EnumType.STRING)
	private WindStrength windStrength;

	@Enumerated(EnumType.STRING)
	private WindDirection windDir;

	private Integer temperature;

	@Enumerated(EnumType.STRING)
	private Rain rain;

	private String notes;

	@OneToMany(mappedBy = "round", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<RoundHole> holes = new ArrayList<>();

	public Player getPlayer() {
		return player;
	}

	public void setPlayer(Player player) {
		this.player = player;
	}

	public Course getCourse() {
		return course;
	}

	public void setCourse(Course course) {
		this.course = course;
	}

	public Tee getTee() {
		return tee;
	}

	public void setTee(Tee tee) {
		this.tee = tee;
	}

	public LocalDateTime getPlayedAt() {
		return playedAt;
	}

	public void setPlayedAt(LocalDateTime playedAt) {
		this.playedAt = playedAt;
	}

	public RoundType getRoundType() {
		return roundType;
	}

	public void setRoundType(RoundType roundType) {
		this.roundType = roundType;
	}

	public double getHcpAtRound() {
		return hcpAtRound;
	}

	public void setHcpAtRound(double hcpAtRound) {
		this.hcpAtRound = hcpAtRound;
	}

	public HcpLevel getHcpLevel() {
		return HcpLevel.forHandicap(hcpAtRound);
	}

	public WindStrength getWindStrength() {
		return windStrength;
	}

	public void setWindStrength(WindStrength windStrength) {
		this.windStrength = windStrength;
	}

	public WindDirection getWindDir() {
		return windDir;
	}

	public void setWindDir(WindDirection windDir) {
		this.windDir = windDir;
	}

	public Integer getTemperature() {
		return temperature;
	}

	public void setTemperature(Integer temperature) {
		this.temperature = temperature;
	}

	public Rain getRain() {
		return rain;
	}

	public void setRain(Rain rain) {
		this.rain = rain;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public List<RoundHole> getHoles() {
		return holes;
	}

	public void addHole(RoundHole hole) {
		hole.setRound(this);
		holes.add(hole);
	}

}
