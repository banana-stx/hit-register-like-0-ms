package com.hitflow.mixin;

import com.hitflow.HitFlowClient;
import com.hitflow.HitStats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
	@Shadow protected int attackCooldown;
	@Shadow public HitResult crosshairTarget;

	/** Counts every attack click aimed at an entity (compared against packets actually sent). */
	@Inject(method = "doAttack", at = @At("HEAD"))
	private void hitflow$countAttempt(CallbackInfoReturnable<Boolean> cir) {
		if (this.crosshairTarget instanceof EntityHitResult) {
			HitStats.onAttempt();
		}
	}

	/**
	 * Optional: vanilla sets attackCooldown = 10 ticks after you swing at air in survival.
	 * Clear it again, but only for misses (block-breaking cooldown is left alone).
	 */
	@Inject(method = "doAttack", at = @At("RETURN"))
	private void hitflow$clearMissLockout(CallbackInfoReturnable<Boolean> cir) {
		if (HitFlowClient.config.removeMissLockout
				&& this.crosshairTarget != null
				&& this.crosshairTarget.getType() == HitResult.Type.MISS) {
			this.attackCooldown = 0;
		}
	}
}
