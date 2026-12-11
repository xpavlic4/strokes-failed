package com.strokesfailed.reason;

import java.util.List;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.strokesfailed.player.HcpLevel;
import com.strokesfailed.round.ShotType;

/**
 * Picks the reason list to offer for a bad shot.
 */
@Service
public class ReasonService {

	private final ReasonRepository reasons;

	public ReasonService(ReasonRepository reasons) {
		this.reasons = reasons;
	}

	/**
	 * Reasons for a shot type: shot-specific ones first, then the general ones. Unless
	 * {@code showAll} is set, only reasons suited to the player's handicap tier are
	 * returned.
	 */
	@Transactional(readOnly = true)
	public List<Reason> reasonsFor(ShotType shotType, HcpLevel level, boolean showAll) {
		List<Reason> matching = reasons.findAllByOrderBySortOrderAsc()
			.stream()
			.filter(r -> r.appliesTo(shotType))
			.filter(r -> showAll || r.isShownFor(level))
			.toList();
		return Stream
			.concat(matching.stream().filter(r -> r.getShotType() != null),
					matching.stream().filter(r -> r.getShotType() == null))
			.toList();
	}

}
