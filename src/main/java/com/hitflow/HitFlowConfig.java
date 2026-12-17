package com.hitflow;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Tiny JSON config at config/hitflow.json (no extra libraries needed). */
public final class HitFlowConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("hitflow.json");

	/** Process the attack click immediately instead of waiting for the next client tick (saves up to 50 ms). */
	public boolean instantAttack = true;

	/** Show the target's red hurt-flash instantly on your click, before the server confirms. Cosmetic only. */
	public boolean predictedHurtFlash = true;

	/**
	 * Vanilla locks out attack clicks for 10 ticks (0.5 s) after you swing at air in survival.
	 * Turning this on removes that lockout. Off by default because it is a small gameplay change.
	 */
	public boolean removeMissLockout = false;

	/** Show the latency / packet panel above hearts and hunger. */
	public boolean showHud = true;

	/** Panel height above the bottom of the screen. Raise it if it overlaps the item-name tooltip. */
	public int hudYOffset = 74;

	/** Hide the panel after this many seconds without a hit (0 = always show once you have hit something). */
	public int hudHideAfterSeconds = 8;

	public static HitFlowConfig load() {
		if (Files.exists(PATH)) {
			try (Reader r = Files.newBufferedReader(PATH)) {
				HitFlowConfig c = GSON.fromJson(r, HitFlowConfig.class);
				if (c != null) return c;
			} catch (Exception ignored) {
			}
		}
		HitFlowConfig c = new HitFlowConfig();
		c.save();
		return c;
	}

	public void save() {
		try (Writer w = Files.newBufferedWriter(PATH)) {
			GSON.toJson(this, w);
		} catch (IOException ignored) {
		}
	}
}
