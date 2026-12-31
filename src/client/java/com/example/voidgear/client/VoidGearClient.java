package com.example.voidgear.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.ArmorModelSet;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;

import com.example.voidgear.VoidBlocks;
import com.example.voidgear.VoidGear;
import com.example.voidgear.VoidItems;

public class VoidGearClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		VoidHeartHud.initialize();
		BlockEntityRenderers.register(VoidBlocks.VOID_SHULKER_BOX_ENTITY, VoidShulkerBoxRenderer::new);

		ArmorModelSet<ModelLayerLocation> layers = new ArmorModelSet<>("helmet", "chestplate", "leggings", "boots")
				.map(name -> new ModelLayerLocation(VoidGear.id("void_armor"), name));

		ModelLayerRegistry.registerArmorModelLayers(layers, () -> HumanoidModel
				.createArmorMeshSet(new CubeDeformation(0.5F), new CubeDeformation(1.0F))
				.map(mesh -> LayerDefinition.create(mesh, 64, 32)));

		ArmorRenderer.register(context -> new VoidArmorRenderer(context, layers),
				VoidItems.HELMET, VoidItems.CHESTPLATE, VoidItems.LEGGINGS, VoidItems.BOOTS);
	}
}
