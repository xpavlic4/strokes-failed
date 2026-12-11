package com.strokesfailed.course;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CourseRepository extends JpaRepository<Course, Integer> {

	List<Course> findAllByOrderByNameAsc();

	/**
	 * Whether any round was played from this tee. Such tees cannot be removed.
	 */
	@Query("select count(r) > 0 from Round r where r.tee.id = ?1")
	boolean isTeeUsed(int teeId);

}
