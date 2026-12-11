package com.strokesfailed.player;

import java.time.LocalDateTime;

import com.strokesfailed.model.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

/**
 * A user of the app. Players log their own rounds; admins also maintain courses.
 */
@Entity
@Table(name = "players")
public class Player extends BaseEntity {

	private String name;

	@Column(unique = true)
	private String username;

	private String passwordHash;

	private double handicap;

	@Enumerated(EnumType.STRING)
	private HcpLevel hcpLevel;

	@Enumerated(EnumType.STRING)
	private Role role = Role.PLAYER;

	@Column(insertable = false, updatable = false)
	private LocalDateTime createdAt;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public double getHandicap() {
		return handicap;
	}

	/**
	 * Sets the handicap and keeps the handicap tier in step with it.
	 */
	public void setHandicap(double handicap) {
		this.handicap = handicap;
		this.hcpLevel = HcpLevel.forHandicap(handicap);
	}

	public HcpLevel getHcpLevel() {
		return hcpLevel;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public boolean isAdmin() {
		return role == Role.ADMIN;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

}
