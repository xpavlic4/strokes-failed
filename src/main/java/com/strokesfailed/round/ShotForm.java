package com.strokesfailed.round;

import java.util.ArrayList;
import java.util.List;

import com.strokesfailed.course.Hole;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * One bad shot with its context. Start and end position are what strokes gained needs.
 */
public class ShotForm {

	@NotNull
	private ShotType shotType = ShotType.TEE;

	@Min(1)
	@Max(15)
	private Integer strokeNumber;

	@NotNull
	private Lie startLie = Lie.TEE;

	@NotNull
	@DecimalMin(value = "0.1", message = "must be more than 0")
	@DecimalMax("700")
	private Double startDistM;

	@NotNull
	private Lie endLie;

	@DecimalMin("0")
	@DecimalMax("700")
	private Double endDistM;

	@Min(0)
	@Max(2)
	private int penaltyStrokes;

	private Club club;

	private Elevation elevation;

	private Slope slope;

	private PinPosition pinPosition;

	private List<Integer> reasonIds = new ArrayList<>();

	@Size(max = 1000)
	private String notes;

	/**
	 * A sensible starting point for a shot type on a hole: tee shots start on the tee at
	 * the hole's length, putts on the green, and so on.
	 */
	public static ShotForm defaultsFor(ShotType type, Hole hole) {
		ShotForm form = new ShotForm();
		form.setShotType(type);
		switch (type) {
			case TEE -> {
				form.setStartLie(Lie.TEE);
				form.setStrokeNumber(1);
				form.setClub(hole.getPar() == 3 ? null : Club.DRIVER);
				if (hole.getLengthM() != null) {
					form.setStartDistM(hole.getLengthM().doubleValue());
				}
			}
			case APPROACH -> form.setStartLie(Lie.FAIRWAY);
			case AROUND_GREEN -> form.setStartLie(Lie.ROUGH);
			case PUTT -> {
				form.setStartLie(Lie.GREEN);
				form.setClub(Club.PUTTER);
				form.setEndLie(Lie.GREEN);
			}
		}
		return form;
	}

	@AssertTrue(message = "a shot cannot start in the hole")
	public boolean isStartNotHoled() {
		return startLie != Lie.HOLED;
	}

	@AssertTrue(message = "enter how far from the hole the ball ended")
	public boolean isEndDistanceGiven() {
		return endLie == null || endLie == Lie.HOLED || (endDistM != null && endDistM > 0);
	}

	public ShotType getShotType() {
		return shotType;
	}

	public void setShotType(ShotType shotType) {
		this.shotType = shotType;
	}

	public Integer getStrokeNumber() {
		return strokeNumber;
	}

	public void setStrokeNumber(Integer strokeNumber) {
		this.strokeNumber = strokeNumber;
	}

	public Lie getStartLie() {
		return startLie;
	}

	public void setStartLie(Lie startLie) {
		this.startLie = startLie;
	}

	public Double getStartDistM() {
		return startDistM;
	}

	public void setStartDistM(Double startDistM) {
		this.startDistM = startDistM;
	}

	public Lie getEndLie() {
		return endLie;
	}

	public void setEndLie(Lie endLie) {
		this.endLie = endLie;
	}

	public Double getEndDistM() {
		return endDistM;
	}

	public void setEndDistM(Double endDistM) {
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

	public List<Integer> getReasonIds() {
		return reasonIds;
	}

	public void setReasonIds(List<Integer> reasonIds) {
		this.reasonIds = reasonIds;
	}

	public String getNotes() {
		return notes;
	}

	public void setNotes(String notes) {
		this.notes = notes;
	}

}
