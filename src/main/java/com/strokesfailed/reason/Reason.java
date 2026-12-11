package com.strokesfailed.reason;

import com.strokesfailed.model.BaseEntity;
import com.strokesfailed.player.HcpLevel;
import com.strokesfailed.round.ShotType;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/**
 * One entry of the fixed "why was this shot bad" lists. A reason without a shot type is
 * offered for every shot.
 */
@Entity
@Table(name = "reasons")
public class Reason extends BaseEntity {

	private String code;

	private String label;

	@Enumerated(EnumType.STRING)
	private ShotType shotType;

	@Enumerated(EnumType.STRING)
	private HcpLevel minHcpLevel;

	@Enumerated(EnumType.STRING)
	private ReasonGroup reasonGroup;

	private int sortOrder;

	public String getCode() {
		return code;
	}

	public String getLabel() {
		return label;
	}

	public ShotType getShotType() {
		return shotType;
	}

	public HcpLevel getMinHcpLevel() {
		return minHcpLevel;
	}

	public ReasonGroup getReasonGroup() {
		return reasonGroup;
	}

	public int getSortOrder() {
		return sortOrder;
	}

	public boolean appliesTo(ShotType type) {
		return shotType == null || shotType == type;
	}

	/**
	 * Whether this reason is shown by default to a player of the given tier.
	 */
	public boolean isShownFor(HcpLevel level) {
		return level.isAtLeast(minHcpLevel);
	}

}
