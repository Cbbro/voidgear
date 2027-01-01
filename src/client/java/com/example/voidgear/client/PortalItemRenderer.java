package com.example.voidgear.client;

import java.util.List;
import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;

/** A flat item with thickness, in the shape of the mask, filled with the real end portal. */
public class PortalItemRenderer implements NoDataSpecialModelRenderer {
	private static final float BACK = 7.5F / 16;
	private static final float FRONT = 8.5F / 16;
	private final List<String> mask;

	public PortalItemRenderer(List<String> mask) {
		this.mask = mask;
	}

	private boolean filled(int x, int y) {
		return y >= 0 && y < mask.size() && x >= 0 && x < mask.get(y).length() && mask.get(y).charAt(x) == '#';
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
		collector.order(0).submitCustomGeometry(poseStack, RenderTypes.endPortal(), this::draw);
	}

	private void draw(PoseStack.Pose pose, VertexConsumer buffer) {
		for (int y = 0; y < 16; y++) {
			for (int x = 0; x < 16; x++) {
				if (!filled(x, y)) {
					continue;
				}

				float x0 = x / 16F, x1 = (x + 1) / 16F, y0 = 1 - (y + 1) / 16F, y1 = 1 - y / 16F;
				face(buffer, pose, x0, y0, x1, y1, FRONT, 1);
				face(buffer, pose, x0, y0, x1, y1, BACK, -1);

				if (!filled(x - 1, y)) side(buffer, pose, x0, y0, x0, y1, -1, 0);
				if (!filled(x + 1, y)) side(buffer, pose, x1, y0, x1, y1, 1, 0);
				if (!filled(x, y - 1)) side(buffer, pose, x0, y1, x1, y1, 0, 1);
				if (!filled(x, y + 1)) side(buffer, pose, x0, y0, x1, y0, 0, -1);
			}
		}
	}

	private static void face(VertexConsumer buffer, PoseStack.Pose pose, float x0, float y0, float x1, float y1, float z, int direction) {
		Portal.quad(buffer, pose, new Vector3f(x0, y0, z), new Vector3f(x1, y0, z), new Vector3f(x1, y1, z),
				new Vector3f(x0, y1, z), new Vector3f(0, 0, direction));
	}

	private static void side(VertexConsumer buffer, PoseStack.Pose pose, float x0, float y0, float x1, float y1, int nx, int ny) {
		Portal.quad(buffer, pose, new Vector3f(x0, y0, BACK), new Vector3f(x1, y1, BACK), new Vector3f(x1, y1, FRONT),
				new Vector3f(x0, y0, FRONT), new Vector3f(nx, ny, 0));
	}

	@Override
	public void getExtents(Consumer<Vector3fc> output) {
		for (float x : new float[] {0, 1}) {
			for (float y : new float[] {0, 1}) {
				output.accept(new Vector3f(x, y, BACK));
				output.accept(new Vector3f(x, y, FRONT));
			}
		}
	}

	public record Unbaked(List<String> mask) implements NoDataSpecialModelRenderer.Unbaked {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance
				.group(Codec.STRING.listOf().fieldOf("mask").forGetter(Unbaked::mask))
				.apply(instance, Unbaked::new));

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public PortalItemRenderer bake(SpecialModelRenderer.BakingContext context) {
			return new PortalItemRenderer(mask);
		}
	}
}
