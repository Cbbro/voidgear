package com.example.voidgear.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;

import com.example.voidgear.VoidShulkerBoxBlockEntity;

/** Draws the placed box with the same effect as a real end portal. */
public class VoidShulkerBoxRenderer implements BlockEntityRenderer<VoidShulkerBoxBlockEntity, BlockEntityRenderState> {
	// six faces, corners listed counter-clockwise as seen from outside
	private static final float[][][] FACES = {
			{{0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}}, // down
			{{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}}, // up
			{{0, 0, 0}, {0, 1, 0}, {1, 1, 0}, {1, 0, 0}}, // north
			{{0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}}, // south
			{{0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0}}, // west
			{{1, 0, 0}, {1, 1, 0}, {1, 1, 1}, {1, 0, 1}}, // east
	};

	public VoidShulkerBoxRenderer(BlockEntityRendererProvider.Context context) {
	}

	@Override
	public BlockEntityRenderState createRenderState() {
		return new BlockEntityRenderState();
	}

	@Override
	public void submit(BlockEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
		collector.submitCustomGeometry(poseStack, RenderTypes.endPortal(), (pose, buffer) -> {
			for (float[][] face : FACES) {
				for (float[] corner : face) {
					buffer.addVertex(pose, corner[0], corner[1], corner[2]);
				}
			}
		});
	}
}
