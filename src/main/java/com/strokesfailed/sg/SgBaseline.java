package com.strokesfailed.sg;

import com.strokesfailed.model.BaseEntity;
import com.strokesfailed.player.HcpLevel;
import com.strokesfailed.round.Lie;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/**
 * Expected strokes to hole out from a lie and distance for a handicap tier.
 */
@Entity
@Table(name = "sg_baseline")
public class SgBaseline extends BaseEntity {

	@Enumerated(EnumType.STRING)
	private HcpLevel hcpLevel;

	@Enumerated(EnumType.STRING)
	private Lie lie;

	@Column(name = "distance_m")
	private double distanceM;

	private double expectedStrokes;

	public HcpLevel getHcpLevel() {
		return hcpLevel;
	}

	public Lie getLie() {
		return lie;
	}

	public double getDistanceM() {
		return distanceM;
	}

	public double getExpectedStrokes() {
		return expectedStrokes;
	}

}
