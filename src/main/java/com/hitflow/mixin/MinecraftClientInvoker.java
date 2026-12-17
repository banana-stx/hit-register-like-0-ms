package com.hitflow.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Gives us access to the private vanilla attack routine so we reuse all of its normal checks. */
@Mixin(MinecraftClient.class)
public interface MinecraftClientInvoker {
	@Invoker("doAttack")
	boolean hitflow$doAttack();
}
