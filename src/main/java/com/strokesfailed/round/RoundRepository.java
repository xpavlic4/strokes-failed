package com.strokesfailed.round;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RoundRepository extends JpaRepository<Round, Integer> {

	List<Round> findByPlayerIdOrderByPlayedAtDesc(Integer playerId);

}
