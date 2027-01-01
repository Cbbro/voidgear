package com.example.voidgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;

import com.example.voidgear.VoidShulkerBoxBlockEntity;

/** Base plus a lid that lifts and turns like a shulker box, drawn with the end portal effect. */
public class VoidShulkerBoxRenderer implements BlockEntityRenderer<VoidShulkerBoxBlockEntity, VoidShulkerBoxRenderState> {
	public VoidShulkerBoxRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public VoidShulkerBoxRenderState createRenderState() {
		return new VoidShulkerBoxRenderState();
	}

	@Override
	public void extractRenderState(VoidShulkerBoxBlockEntity box, VoidShulkerBoxRenderState state, float partialTick,
			Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay crumbling) {
		BlockEntityRenderer.super.extractRenderState(box, state, partialTick, cameraPos, crumbling);
		state.openness = box.openness(partialTick);
	}

	@Override
	public void submit(VoidShulkerBoxRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		collector.submitCustomGeometry(poseStack, RenderTypes.endPortal(),
				(pose, buffer) -> Portal.box(buffer, pose, 0, 0, 0, 1, 0.5F, 1));

		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F + state.openness * 0.5F, 0.5F);
		poseStack.rotate(Axis.YP, (float) Math.toRadians(270 * state.openness));
		// a hair above the base so the two never flicker against each other
		collector.submitCustomGeometry(poseStack, RenderTypes.endPortal(),
				(pose, buffer) -> Portal.box(buffer, pose, -0.5F, 0.001F, -0.5F, 0.5F, 0.5F, 0.5F));
		poseStack.popPose();
	}
}
