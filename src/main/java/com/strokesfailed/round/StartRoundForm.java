package com.strokesfailed.round;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Where, when and in what conditions the round was played.
 */
public class StartRoundForm {

	@NotNull
	private Integer courseId;

	private Integer teeId;

	@NotNull
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime playedAt;

	@NotNull
	private RoundType roundType = RoundType.CASUAL;

	@NotNull
	@DecimalMin("-10")
	@DecimalMax("54")
	private Double handicap;

	private WindStrength windStrength;

	private WindDirection windDir;

	@Min(-20)
	@Max(50)
	private Integer temperature;

	private Rain rain;

	@Size(max = 2000)
	private String notes;

	public Integer getCourseId() {
		return courseId;
	}

	public void setCourseId(Integer courseId) {
		this.courseId = courseId;
	}

	public Integer getTeeId() {
		return teeId;
	}

	public void setTeeId(Integer teeId) {
		this.teeId = teeId;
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

	public Double getHandicap() {
		return handicap;
	}

	public void setHandicap(Double handicap) {
		this.handicap = handicap;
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

}
