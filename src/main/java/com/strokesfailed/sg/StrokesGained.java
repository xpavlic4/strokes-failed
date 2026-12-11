package com.strokesfailed.sg;

import com.strokesfailed.round.Verdict;

/**
 * Result of evaluating one shot.
 *
 * @param expectedBefore expected strokes to hole out before the shot
 * @param expectedAfter expected strokes to hole out after the shot
 * @param value strokes gained by the shot (negative is worse than the tier average)
 * @param verdict good, average or bad for the player's tier
 */
public record StrokesGained(double expectedBefore, double expectedAfter, double value, Verdict verdict) {

}
