package com.example.voidgear.client;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;

/** The shulker box item. */
public class PortalBoxItemRenderer implements NoDataSpecialModelRenderer {
	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
		collector.order(0).submitCustomGeometry(poseStack, RenderTypes.endPortal(),
				(pose, buffer) -> Portal.box(buffer, pose, 0, 0, 0, 1, 1, 1));
	}

	@Override
	public void getExtents(Consumer<Vector3fc> output) {
		for (float x : new float[] {0, 1}) {
			for (float y : new float[] {0, 1}) {
				output.accept(new Vector3f(x, y, 0));
				output.accept(new Vector3f(x, y, 1));
			}
		}
	}

	public record Unbaked() implements NoDataSpecialModelRenderer.Unbaked {
		public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public PortalBoxItemRenderer bake(SpecialModelRenderer.BakingContext context) {
			return new PortalBoxItemRenderer();
		}
	}
}
