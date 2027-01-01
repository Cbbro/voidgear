package com.example.voidgear;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

public class VoidGear implements ModInitializer {
	public static final String MOD_ID = "voidgear";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		VoidBlocks.initialize();
		VoidItems.initialize();
		VoidEvents.initialize();
		PocketDimension.initialize();
	}
}
