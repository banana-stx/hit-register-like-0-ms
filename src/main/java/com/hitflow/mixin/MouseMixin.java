package com.hitflow.mixin;

import com.hitflow.HitFlowClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class MouseMixin {
	@Shadow @Final private MinecraftClient client;

	/**
	 * Runs right after vanilla has registered a mouse click (this happens per frame, not per tick).
	 * Vanilla would only act on the stored click at the next client tick (up to 50 ms later).
	 * Here we consume that one stored attack press and run the normal vanilla attack right away.
	 * One click = one attack. Cooldown, reach and target checks are all vanilla's own.
	 */
	@Inject(method = "onMouseButton", at = @At("TAIL"))
	private void hitflow$attackNow(CallbackInfo ci) {
		if (!HitFlowClient.config.instantAttack) return;

		MinecraftClient mc = this.client;
		ClientPlayerEntity player = mc.player;
		if (player == null || mc.world == null || mc.currentScreen != null) return;
		// Same guard vanilla uses: no attacking while using an item (eating, blocking, drawing a bow).
		if (player.isUsingItem()) return;

		// wasPressed() consumes one stored press, so vanilla's tick will not attack a second time.
		if (!mc.options.attackKey.wasPressed()) return;

		HitResult target = mc.crosshairTarget;
		Entity entity = (target instanceof EntityHitResult ehr) ? ehr.getEntity() : null;

		boolean attacked = ((MinecraftClientInvoker) mc).hitflow$doAttack();

		if (attacked && HitFlowClient.config.predictedHurtFlash
				&& entity instanceof LivingEntity living
				&& living.hurtTime == 0
				&& !living.isInvulnerable()) {
			// Cosmetic only: red flash now. The server's own confirmation (or lack of one) still decides the real hit.
			living.maxHurtTime = 10;
			living.hurtTime = living.maxHurtTime;
		}
	}
}
