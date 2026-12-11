package com.strokesfailed.player;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerRepository extends JpaRepository<Player, Integer> {

	Optional<Player> findByUsername(String username);

	boolean existsByUsername(String username);

}
