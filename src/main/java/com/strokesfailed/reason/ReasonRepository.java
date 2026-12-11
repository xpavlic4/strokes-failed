package com.strokesfailed.reason;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ReasonRepository extends JpaRepository<Reason, Integer> {

	List<Reason> findAllByOrderBySortOrderAsc();

}
