package com.simibubi.create.content.trains.entity;

import java.lang.ref.WeakReference;
import java.util.Locale;

import com.simibubi.create.foundation.utility.ServerSpeedProvider;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Quasar: client-side train smoothness numbers for the F3 screen (shown by Quasium through {@link #f3Line()}).
 * Follows the carriage you ride, otherwise the nearest one within 64 blocks.
 *
 * - tick steps: how far the carriage moves each game tick. Uneven = the network smoothing is stuttering.
 * - drawn: speed of the carriage as actually drawn, frame by frame. Uneven while ticks are even = frame interpolation.
 * - seat shake: how much the carriage moves relative to your camera from frame to frame (riding only).
 * - syncs: position updates from the server per second; server speed: Create's tick-rate correction (1.00 = normal).
 */
public final class TrainJitterStats {
	private TrainJitterStats() {}

	private static final long WINDOW_NANOS = 1_000_000_000L;
	private static final double RANGE_SQR = 64 * 64;

	private static WeakReference<CarriageContraptionEntity> tracked = new WeakReference<>(null);
	private static boolean riding;

	// current window
	private static long windowStart;
	private static int ticks;
	private static double stepSum, stepMin = Double.MAX_VALUE, stepMax;
	private static int syncs;
	private static int frames;
	private static double drawnMin = Double.MAX_VALUE, drawnMax;
	private static double shakeMax;
	private static double camMin = Double.MAX_VALUE, camMax;
	private static int orderSlips, otherPass;
	private static int lastTickDiff = Integer.MIN_VALUE;

	// per-frame state
	private static double lastFrameTime = Double.NaN;
	private static Vec3 lastDrawn;
	private static Vec3 lastOffset;
	private static Vec3 lastCam;
	private static long lastFrameNanos;
	private static int timingJumps;

	private static String line;

	private static boolean isPlayerOn(CarriageContraptionEntity e) {
		LocalPlayer player = Minecraft.getInstance().player;
		return player != null && player.getVehicle() == e;
	}

	private static boolean select(CarriageContraptionEntity e) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null)
			return false;
		CarriageContraptionEntity current = tracked.get();
		boolean onThis = player.getVehicle() == e;
		if (current == e) {
			riding = onThis;
			return true;
		}
		boolean switchTo;
		if (onThis)
			switchTo = true;
		else if (current == null || current.isRemoved() || current.level() != e.level())
			switchTo = player.distanceToSqr(e) < RANGE_SQR;
		else if (isPlayerOn(current))
			switchTo = false;
		else
			switchTo = player.distanceToSqr(e) < Math.min(player.distanceToSqr(current), RANGE_SQR);
		if (!switchTo)
			return false;
		tracked = new WeakReference<>(e);
		riding = onThis;
		resetWindow();
		lastFrameTime = Double.NaN;
		lastDrawn = null;
		lastOffset = null;
		lastCam = null;
		lastTickDiff = Integer.MIN_VALUE;
		return true;
	}

	/** Called from the carriage's client tick after it moved. */
	public static void onClientTick(CarriageContraptionEntity e) {
		if (!select(e))
			return;
		double step = Math.sqrt(e.distanceToSqr(e.xo, e.yo, e.zo));
		LocalPlayer player = Minecraft.getInstance().player;
		if (player != null) {
			// carriage and player each tick once per client tick; a changed difference = one of them ticked twice or skipped
			int diff = player.tickCount - e.tickCount;
			if (lastTickDiff != Integer.MIN_VALUE && diff != lastTickDiff)
				orderSlips++;
			lastTickDiff = diff;
		}
		ticks++;
		stepSum += step;
		stepMin = Math.min(stepMin, step);
		stepMax = Math.max(stepMax, step);
		rotateIfDue();
	}

	private static int outsideMoves;
	private static int outsideLogged;

	/** Called when something moves a client carriage outside its own tick. Logs the first few with a stack trace. */
	public static void onOutsideMove(CarriageContraptionEntity e, double dx, double dy, double dz) {
		if (tracked.get() == e)
			outsideMoves++;
		if (outsideLogged < 5) {
			outsideLogged++;
			com.simibubi.create.Create.LOGGER.warn("[Quasar train debug] carriage {} moved {} blocks outside its tick on thread '{}'",
				e.getId(), String.format(Locale.ROOT, "%.3f", Math.sqrt(dx * dx + dy * dy + dz * dz)),
				Thread.currentThread().getName(), new Throwable("who moved the carriage"));
		}
	}

	/** Called when the server's carriage position update arrives. */
	public static void onSync(CarriageContraptionEntity e) {
		if (tracked.get() == e)
			syncs++;
	}

	/** Called once per drawn frame (render-state extraction). */
	public static void onFrame(CarriageContraptionEntity e, float partialTicks) {
		if (tracked.get() != e)
			return;
		Minecraft mc = Minecraft.getInstance();
		float main = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		float mainNoFreeze = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
		if (partialTicks != main && partialTicks != mainNoFreeze) {
			otherPass++; // drawn by another pass (portal view, shadows) with its own timing
			return;
		}
		double time = e.tickCount + partialTicks;
		if (time == lastFrameTime)
			return; // same frame drawn again
		Vec3 drawn = new Vec3(Mth.lerp(partialTicks, e.xOld, e.getX()), Mth.lerp(partialTicks, e.yOld, e.getY()),
			Mth.lerp(partialTicks, e.zOld, e.getZ()));
		Vec3 cam = mc.gameRenderer.mainCamera().position();
		Vec3 offset = riding ? drawn.subtract(cam) : null;
		if (lastDrawn != null && !Double.isNaN(lastFrameTime)) {
			double dt = time - lastFrameTime;
			long nowNanos = System.nanoTime();
			// game time (ticks + partial) should advance like the wall clock at 20 ticks/s
			double expected = (nowNanos - lastFrameNanos) / 50_000_000.0;
			if (lastFrameNanos != 0 && Math.abs(dt - expected) > 0.25)
				timingJumps++;
			if (dt > 1e-4 && dt < 2) {
				frames++;
				double speed = drawn.distanceTo(lastDrawn) / dt;
				drawnMin = Math.min(drawnMin, speed);
				drawnMax = Math.max(drawnMax, speed);
				if (riding && lastCam != null) {
					double camSpeed = cam.distanceTo(lastCam) / dt;
					camMin = Math.min(camMin, camSpeed);
					camMax = Math.max(camMax, camSpeed);
				}
				if (offset != null && lastOffset != null)
					shakeMax = Math.max(shakeMax, offset.distanceTo(lastOffset));
			}
		}
		lastFrameTime = time;
		lastDrawn = drawn;
		lastOffset = offset;
		lastCam = cam;
		lastFrameNanos = System.nanoTime();
		rotateIfDue();
	}

	private static void rotateIfDue() {
		long now = System.nanoTime();
		if (windowStart == 0) {
			windowStart = now;
			return;
		}
		long elapsed = now - windowStart;
		if (elapsed < WINDOW_NANOS)
			return;
		double seconds = elapsed / 1e9;
		StringBuilder sb = new StringBuilder("Create train: ");
		sb.append(riding ? "riding" : "watching");
		if (ticks > 0) {
			double avg = stepSum / ticks;
			sb.append(String.format(Locale.ROOT, ", %.2f b/t, tick steps %.2f-%.2f", avg, stepMin, stepMax));
			if (avg > 0.01)
				sb.append(String.format(Locale.ROOT, " (±%.0f%%)", 50 * (stepMax - stepMin) / avg));
		}
		sb.append(String.format(Locale.ROOT, ", tick slips %d, moved outside tick %d, timing jumps %d", orderSlips,
			outsideMoves, timingJumps));
		if (frames > 0)
			sb.append(String.format(Locale.ROOT, " | frames: train %.2f-%.2f b/t", drawnMin, drawnMax));
		if (riding && frames > 0 && camMax > 0)
			sb.append(String.format(Locale.ROOT, ", camera %.2f-%.2f b/t, seat shake %.0f mm", camMin, camMax,
				shakeMax * 1000));
		sb.append(String.format(Locale.ROOT, ", other passes %.0f/s |", otherPass / seconds));
		sb.append(String.format(Locale.ROOT, " syncs %.1f/s, server speed %.2f", syncs / seconds,
			ServerSpeedProvider.get()));
		line = sb.toString();
		resetWindow();
		windowStart = now;
	}

	private static void resetWindow() {
		windowStart = 0;
		ticks = 0;
		stepSum = 0;
		stepMin = Double.MAX_VALUE;
		stepMax = 0;
		syncs = 0;
		frames = 0;
		drawnMin = Double.MAX_VALUE;
		drawnMax = 0;
		shakeMax = 0;
		camMin = Double.MAX_VALUE;
		camMax = 0;
		orderSlips = 0;
		otherPass = 0;
		outsideMoves = 0;
		timingJumps = 0;
	}

	/** F3 line, or null when no carriage is near. */
	public static String f3Line() {
		CarriageContraptionEntity e = tracked.get();
		if (e == null || e.isRemoved()) {
			line = null;
			return null;
		}
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null || (player.getVehicle() != e && player.distanceToSqr(e) > RANGE_SQR * 1.5))
			return null;
		return line;
	}
}
