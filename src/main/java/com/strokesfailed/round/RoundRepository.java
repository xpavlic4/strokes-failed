package com.strokesfailed.round;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RoundRepository extends JpaRepository<Round, Integer> {

	@Query("select r from Round r join fetch r.course left join fetch r.tee where r.player.id = ?1 order by r.playedAt desc")
	List<Round> findByPlayerIdOrderByPlayedAtDesc(Integer playerId);

}
