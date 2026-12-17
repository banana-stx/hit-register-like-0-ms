package com.hitflow;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;

/**
 * Small panel centred above the hotbar, in the gap between hearts (left) and hunger (right):
 *   HIT 62 ms   AVG 58   PING 41   SENT 12/12
 * HIT  = time from your attack packet leaving to the server's damage reply (rolling last hit)
 * AVG  = average of the last 10 confirmed hits
 * PING = your connection latency from the tab list
 * SENT = attack packets sent / clicks aimed at an entity. Red if a click never produced a packet.
 */
public final class HitHud {
	private static final int GRAY = 0xFFA8B0B8;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GREEN = 0xFF55E07A;
	private static final int YELLOW = 0xFFFFD84A;
	private static final int RED = 0xFFFF5C5C;

	private HitHud() {
	}

	public static void register() {
		HudRenderCallback.EVENT.register(HitHud::render);
	}

	private static int msColor(double ms) {
		if (ms < 0) return GRAY;
		if (ms < 60) return GREEN;
		if (ms < 120) return YELLOW;
		return RED;
	}

	private static void render(DrawContext ctx, RenderTickCounter tick) {
		HitFlowConfig cfg = HitFlowClient.config;
		if (!cfg.showHud) return;
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.options.hudHidden) return;

		HitStats.Snapshot s = HitStats.snapshot();
		if (s.attempts() == 0) return;
		if (cfg.hudHideAfterSeconds > 0
				&& System.currentTimeMillis() - s.lastActivityMillis() > cfg.hudHideAfterSeconds * 1000L) return;

		int ping = -1;
		ClientPlayNetworkHandler handler = mc.getNetworkHandler();
		if (handler != null) {
			PlayerListEntry entry = handler.getPlayerListEntry(mc.player.getUuid());
			if (entry != null) ping = entry.getLatency();
		}

		String hit = s.lastMs() < 0 ? "--" : String.format("%.0f", s.lastMs());
		String avg = s.avgMs() < 0 ? "--" : String.format("%.0f", s.avgMs());
		String pingText = ping < 0 ? "--" : String.valueOf(ping);
		String sentText = s.sent() + "/" + s.attempts();
		boolean dropped = s.sent() < s.attempts();

		String[] parts = {"HIT ", hit + " ms", "   AVG ", avg, "   PING ", pingText, "   SENT ", sentText};
		int[] colors = {GRAY, msColor(s.lastMs()), GRAY, msColor(s.avgMs()), GRAY, ping < 0 ? GRAY : msColor(ping),
				GRAY, dropped ? RED : GREEN};

		TextRenderer font = mc.textRenderer;
		int textWidth = 0;
		for (String p : parts) textWidth += font.getWidth(p);

		int padX = 6, padY = 3;
		int w = textWidth + padX * 2;
		int h = font.fontHeight + padY * 2;
		int x = (ctx.getScaledWindowWidth() - w) / 2;
		int y = ctx.getScaledWindowHeight() - cfg.hudYOffset;

		ctx.fill(x, y, x + w, y + h, 0xB0101418);          // panel
		ctx.fill(x, y, x + w, y + 1, msColor(s.lastMs())); // accent line coloured by latency

		int cx = x + padX;
		int cy = y + padY + 1;
		for (int i = 0; i < parts.length; i++) {
			ctx.drawTextWithShadow(font, parts[i], cx, cy, colors[i]);
			cx += font.getWidth(parts[i]);
		}
	}
}
