package com.strokesfailed.course;

import com.strokesfailed.model.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Trouble on a hole for one kind of shot, e.g. out of bounds left on the tee shot.
 */
@Entity
@Table(name = "hole_hazards")
public class HoleHazard extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY)
	private Hole hole;

	@Enumerated(EnumType.STRING)
	private HoleSection shotType;

	@Enumerated(EnumType.STRING)
	private HazardType hazard;

	@Enumerated(EnumType.STRING)
	private HazardSide side;

	public HoleHazard() {
	}

	public HoleHazard(HoleSection shotType, HazardType hazard, HazardSide side) {
		this.shotType = shotType;
		this.hazard = hazard;
		this.side = side;
	}

	public Hole getHole() {
		return hole;
	}

	void setHole(Hole hole) {
		this.hole = hole;
	}

	public HoleSection getShotType() {
		return shotType;
	}

	public HazardType getHazard() {
		return hazard;
	}

	public HazardSide getSide() {
		return side;
	}

	public String getLabel() {
		return hazard.getLabel() + " " + side.getLabel().toLowerCase();
	}

}
