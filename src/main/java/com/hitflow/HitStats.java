package com.hitflow;

/**
 * Tracks, per session:
 *  - attempts:  attack clicks that were aimed at an entity (doAttack called with an entity under the crosshair)
 *  - sent:      attack packets actually handed to the network (attackEntity called)
 *  - latency:   time from sending the attack packet to the server's damage reply for that same target
 * attempts - sent = clicks that were swallowed before a packet was sent (e.g. attack lockout).
 * sent - confirmed = hits the server never answered with a damage event (blocked, i-frames, miss, out of reach...).
 */
public final class HitStats {
	private static final int WINDOW = 10;

	private static int attempts, sent, confirmed;
	private static int pendingTarget = -1;
	private static long pendingSentNanos;
	private static double lastMs = -1;
	private static final double[] ring = new double[WINDOW];
	private static int ringCount, ringPos;
	private static long lastActivityMillis;

	private HitStats() {
	}

	public record Snapshot(int attempts, int sent, int confirmed, double lastMs, double avgMs, long lastActivityMillis) {
	}

	public static synchronized void onAttempt() {
		attempts++;
		lastActivityMillis = System.currentTimeMillis();
	}

	public static synchronized void onSent(int targetId) {
		sent++;
		pendingTarget = targetId;
		pendingSentNanos = System.nanoTime();
		lastActivityMillis = System.currentTimeMillis();
	}

	/** Called for every damage packet; only the first one for the pending target (within 1.5 s) counts. */
	public static synchronized void onReply(int entityId) {
		if (pendingTarget != entityId) return;
		double ms = (System.nanoTime() - pendingSentNanos) / 1_000_000.0;
		pendingTarget = -1;
		if (ms > 1500) return;
		confirmed++;
		lastMs = ms;
		ring[ringPos] = ms;
		ringPos = (ringPos + 1) % WINDOW;
		if (ringCount < WINDOW) ringCount++;
		lastActivityMillis = System.currentTimeMillis();
	}

	public static synchronized void reset() {
		attempts = sent = confirmed = 0;
		pendingTarget = -1;
		lastMs = -1;
		ringCount = ringPos = 0;
	}

	public static synchronized Snapshot snapshot() {
		double avg = -1;
		if (ringCount > 0) {
			double sum = 0;
			for (int i = 0; i < ringCount; i++) sum += ring[i];
			avg = sum / ringCount;
		}
		return new Snapshot(attempts, sent, confirmed, lastMs, avg, lastActivityMillis);
	}
}
