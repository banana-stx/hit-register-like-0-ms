package com.hitflow;

import net.fabricmc.api.ClientModInitializer;

public class HitFlowClient implements ClientModInitializer {
	public static HitFlowConfig config = new HitFlowConfig();

	@Override
	public void onInitializeClient() {
		config = HitFlowConfig.load();
		HitHud.register();
	}
}
