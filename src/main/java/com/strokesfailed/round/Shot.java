package com.strokesfailed.round;

import java.util.LinkedHashSet;
import java.util.Set;

import com.strokesfailed.model.BaseEntity;
import com.strokesfailed.reason.Reason;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * A logged shot with its context. Start and end lie and distance let the app compute
 * strokes gained against the player's handicap tier.
 */
@Entity
@Table(name = "shots")
public class Shot extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private RoundHole roundHole;

	/** Order in which the bad shots of the hole were logged. */
	private Integer shotNumber;

	/** The player's stroke number on the hole, if entered. */
	private Integer strokeNumber;

	@Enumerated(EnumType.STRING)
	private ShotType shotType;

	@Enumerated(EnumType.STRING)
	private Lie startLie;

	@Column(name = "start_dist_m")
	private double startDistM;

	@Enumerated(EnumType.STRING)
	private Lie endLie;

	@Column(name = "end_dist_m")
	private double endDistM;

	private int penaltyStrokes;

	@Enumerated(EnumType.STRING)
	private Club club;

	@Enumerated(EnumType.STRING)
	private Elevation elevation;

	@Enumerated(EnumType.STRING)
	private Slope slope;

	@Enumerated(EnumType.STRING)
	private PinPosition pinPosition;

	private Double sgValue;

	@Enumerated(EnumType.STRING)
	private Verdict verdict;

	private String notes;

	@ManyToMany
	@JoinTable(name = "shot_reasons", joinColumns = @JoinColumn(name = "shot_id"),
			inverseJoinColumns = @JoinColumn(name = "reason_id"))
	private Set<Reason> reasons = new LinkedHashSet<>();

	public RoundHole getRoundHole() {
		return roundHole;
	}

	void setRoundHole(RoundHole roundHole) {
		this.roundHole = roundHole;
	}

	public Integer getShotNumber() {
		return shotNumber;
	}

	public void setShotNumber(Integer shotNumber) {
		this.shotNumber = shotNumber;
	}

	public Integer getStrokeNumber() {
		return strokeNumber;
	}

	public void setStrokeNumber(Integer strokeNumber) {
		this.strokeNumber = strokeNumber;
	}

	public ShotType getShotType() {
		return shotType;
	}

	public void setShotType(ShotType shotType) {
		this.shotType = shotType;
	}

	public Lie getStartLie() {
		return startLie;
	}

	public void setStartLie(Lie startLie) {
		this.startLie = startLie;
	}

	public double getStartDistM() {
		return startDistM;
	}

	public void setStartDistM(double startDistM) {
		this.startDistM = startDistM;
	}

	public Lie getEndLie() {
		return endLie;
	}

	public void setEndLie(Lie endLie) {
		this.endLie = endLie;
	}

	public double getEndDistM() {
		return endDistM;
	}

	public void setEndDistM(double endDistM) {
		this.endDistM = endDistM;
	}

	public int getPenaltyStrokes() {
		return penaltyStrokes;
	}

	public void setPenaltyStrokes(int penaltyStrokes) {
		this.penaltyStrokes = penaltyStrokes;
	}

	public Club getClub() {
		return club;
	}

	public void setClub(Club club) {
		this.club = club;
	}

	public Elevation getElevation() {
		return elevation;
	}

	public void setElevation(Elevation elevation) {
		this.elevation = elevation;
	}

	public Slope getSlope() {
		return slope;
	}

	public void setSlope(Slope slope) {
		this.slope = slope;
	}

	public PinPosition getPinPosition() {
		return pinPosition;
	}

	public void setPinPosition(PinPosition pinPosition) {
		this.pinPosition = pinPosition;
	}

	public Double getSgValue() {
		return sgValue;
	}

	public void setSgValue(Double sgValue) {
		this.sgValue = sgValue;
	}

	public Verdict getVerdict() {
		return verdict;
	}

	public void setVerdict(Verdict verdict) {
		this.verdict = verdict;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

	public Set<Reason> getReasons() {
		return reasons;
	}

}
