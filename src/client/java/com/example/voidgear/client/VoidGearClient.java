package com.example.voidgear.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.special.SpecialModelRenderers;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;

import com.example.voidgear.VoidBlocks;
import com.example.voidgear.VoidGear;
import com.example.voidgear.VoidItems;

public class VoidGearClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		SpecialModelRenderers.ID_MAPPER.put(VoidGear.id("portal"), PortalItemRenderer.Unbaked.MAP_CODEC);
		SpecialModelRenderers.ID_MAPPER.put(VoidGear.id("portal_box"), PortalBoxItemRenderer.Unbaked.MAP_CODEC);
		VoidHeartHud.initialize();
		BlockEntityRenderers.register(VoidBlocks.VOID_SHULKER_BOX_ENTITY, VoidShulkerBoxRenderer::new);
		ArmorRenderer.register(context -> new VoidArmorRenderer(),
				VoidItems.HELMET, VoidItems.CHESTPLATE, VoidItems.LEGGINGS, VoidItems.BOOTS);
	}
}
