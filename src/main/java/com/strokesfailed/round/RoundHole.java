package com.strokesfailed.round;

import java.util.ArrayList;
import java.util.List;

import com.strokesfailed.course.Hole;
import com.strokesfailed.model.BaseEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * A hole as played in a round. Only bad shots are logged in detail.
 */
@Entity
@Table(name = "round_holes")
public class RoundHole extends BaseEntity {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Round round;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Hole hole;

	private Integer score;

	private boolean hadBadShot;

	@OneToMany(mappedBy = "roundHole", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("shotNumber")
	private List<Shot> shots = new ArrayList<>();

	public Round getRound() {
		return round;
	}

	void setRound(Round round) {
		this.round = round;
	}

	public Hole getHole() {
		return hole;
	}

	public void setHole(Hole hole) {
		this.hole = hole;
	}

	public Integer getScore() {
		return score;
	}

	public void setScore(Integer score) {
		this.score = score;
	}

	public boolean isHadBadShot() {
		return hadBadShot;
	}

	public void setHadBadShot(boolean hadBadShot) {
		this.hadBadShot = hadBadShot;
	}

	public int getNumber() {
		return hole.getNumber();
	}

	public List<Shot> getShots() {
		return shots;
	}

	public void addShot(Shot shot) {
		shot.setRoundHole(this);
		shots.add(shot);
	}

}
