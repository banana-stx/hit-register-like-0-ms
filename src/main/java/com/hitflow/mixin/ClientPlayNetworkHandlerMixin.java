package com.hitflow.mixin;

import com.hitflow.HitStats;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
	/**
	 * The server's damage reply. Vanilla handlers run once on the network thread and again on the main thread;
	 * HitStats only accepts the first one per attack, so the earliest (real arrival) timestamp wins.
	 */
	@Inject(method = "onEntityDamage", at = @At("HEAD"))
	private void hitflow$damageReply(EntityDamageS2CPacket packet, CallbackInfo ci) {
		HitStats.onReply(packet.entityId());
	}
}
