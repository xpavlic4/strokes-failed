package com.strokesfailed.course;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.strokesfailed.player.Player;

/**
 * Reads and maintains the shared course database.
 */
@Service
@Transactional
public class CourseService {

	private final CourseRepository courses;

	public CourseService(CourseRepository courses) {
		this.courses = courses;
	}

	@Transactional(readOnly = true)
	public List<Course> list() {
		List<Course> all = courses.findAllByOrderByNameAsc();
		all.forEach(c -> c.getHoles().size());
		return all;
	}

	/**
	 * Loads a course with tees, holes and hazards, ready for rendering.
	 */
	@Transactional(readOnly = true)
	public Course get(int id) {
		Course course = find(id);
		course.getTees().size();
		course.getHoles().forEach(h -> h.getHazards().size());
		return course;
	}

	public Course create(NewCourseForm form, Player createdBy) {
		Course course = new Course();
		course.setName(form.getName().trim());
		course.setLocation(form.getLocation());
		course.setCreatedBy(createdBy);
		int count = form.getHoleCount() == 9 ? 9 : 18;
		for (int n = 1; n <= count; n++) {
			Hole hole = new Hole();
			hole.setNumber(n);
			hole.setPar(4);
			course.addHole(hole);
		}
		return courses.save(course);
	}

	public void update(int id, CourseForm form) {
		Course course = find(id);
		course.setName(form.getName().trim());
		course.setLocation(form.getLocation());
		Map<Integer, Hole> holes = course.getHoles()
			.stream()
			.collect(Collectors.toMap(Hole::getId, Function.identity()));
		for (CourseForm.HoleRow row : form.getHoles()) {
			Hole hole = holes.get(row.getId());
			if (hole == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown hole " + row.getId());
			}
			hole.setPar(row.getPar());
			hole.setLengthM(row.getLengthM());
			hole.setStrokeIndex(row.getStrokeIndex());
		}
	}

	public Course addTee(int courseId, TeeForm form) {
		Course course = get(courseId);
		Tee tee = new Tee();
		tee.setName(form.getName().trim());
		tee.setRating(form.getRating());
		tee.setSlope(form.getSlope());
		course.addTee(tee);
		courses.flush();
		return course;
	}

	/**
	 * Removes a tee unless a round was played from it.
	 * @return {@code false} when the tee is in use and was kept
	 */
	public boolean removeTee(int courseId, int teeId) {
		if (courses.isTeeUsed(teeId)) {
			return false;
		}
		Course course = get(courseId);
		course.getTees().removeIf(t -> t.getId() == teeId);
		return true;
	}

	public Hole addHazard(int courseId, int holeId, HoleSection section, HazardType type, HazardSide side) {
		Hole hole = hole(courseId, holeId);
		hole.addHazard(new HoleHazard(section, type, side));
		courses.flush();
		return hole;
	}

	public Hole removeHazard(int courseId, int holeId, int hazardId) {
		Hole hole = hole(courseId, holeId);
		hole.getHazards().removeIf(h -> h.getId() == hazardId);
		return hole;
	}

	private Hole hole(int courseId, int holeId) {
		Hole hole = find(courseId).getHoles()
			.stream()
			.filter(h -> h.getId() == holeId)
			.findFirst()
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		hole.getHazards().size();
		return hole;
	}

	private Course find(int id) {
		return courses.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

}
