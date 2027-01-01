package com.example.voidgear.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Vector3f;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;

/** Worn armor, built pixel by pixel so it keeps its shape while using the real end portal. */
public class VoidArmorRenderer implements ArmorRenderer {
	@Override
	public void render(PoseStack poseStack, SubmitNodeCollector collector, ItemStack stack,
			HumanoidRenderState state, EquipmentSlot slot, int light, HumanoidModel<HumanoidRenderState> model) {
		model.setupAnim(state);

		switch (slot) {
			case HEAD -> {
				part(poseStack, collector, model.head, ArmorMasks.OUTER, -4, -8, -4, 8, 8, 8, 0, 0, 1.0F, false);
				part(poseStack, collector, model.head, ArmorMasks.OUTER, -4, -8, -4, 8, 8, 8, 32, 0, 1.5F, false);
			}
			case CHEST -> {
				part(poseStack, collector, model.body, ArmorMasks.OUTER, -4, 0, -2, 8, 12, 4, 16, 16, 1.01F, false);
				part(poseStack, collector, model.rightArm, ArmorMasks.OUTER, -3, -2, -2, 4, 12, 4, 40, 16, 1.0F, false);
				part(poseStack, collector, model.leftArm, ArmorMasks.OUTER, -1, -2, -2, 4, 12, 4, 40, 16, 1.0F, true);
			}
			case LEGS -> {
				part(poseStack, collector, model.body, ArmorMasks.LEGS, -4, 0, -2, 8, 12, 4, 16, 16, 0.51F, false);
				part(poseStack, collector, model.rightLeg, ArmorMasks.LEGS, -2, 0, -2, 4, 12, 4, 0, 16, 0.4F, false);
				part(poseStack, collector, model.leftLeg, ArmorMasks.LEGS, -2, 0, -2, 4, 12, 4, 0, 16, 0.4F, true);
			}
			case FEET -> {
				part(poseStack, collector, model.rightLeg, ArmorMasks.OUTER, -2, 0, -2, 4, 12, 4, 0, 16, 0.9F, false);
				part(poseStack, collector, model.leftLeg, ArmorMasks.OUTER, -2, 0, -2, 4, 12, 4, 0, 16, 0.9F, true);
			}
			default -> {
			}
		}
	}

	private static void part(PoseStack poseStack, SubmitNodeCollector collector, ModelPart part, String[] mask,
			float x, float y, float z, int w, int h, int d, int u, int v, float grow, boolean mirror) {
		poseStack.pushPose();
		part.translateAndRotate(poseStack);
		collector.order(0).submitCustomGeometry(poseStack, RenderTypes.endPortal(), (pose, buffer) -> {
			float x0 = x - grow, y0 = y - grow, z0 = z - grow;
			float x1 = x + w + grow, y1 = y + h + grow, z1 = z + d + grow;
			float sx = x1 - x0, sy = y1 - y0, sz = z1 - z0;
			// top, bottom, right side, front, left side, back: origin, across, down, normal
			face(buffer, pose, mask, u + d, v, w, d, mirror, x0, y0, z1, sx, 0, 0, 0, 0, -sz, 0, -1, 0);
			face(buffer, pose, mask, u + d + w, v, w, d, mirror, x0, y1, z1, sx, 0, 0, 0, 0, -sz, 0, 1, 0);
			face(buffer, pose, mask, mirror ? u + d + w : u, v + d, d, h, mirror, x0, y0, z1, 0, 0, -sz, 0, sy, 0, -1, 0, 0);
			face(buffer, pose, mask, u + d, v + d, w, h, mirror, x0, y0, z0, sx, 0, 0, 0, sy, 0, 0, 0, -1);
			face(buffer, pose, mask, mirror ? u : u + d + w, v + d, d, h, mirror, x1, y0, z0, 0, 0, sz, 0, sy, 0, 1, 0, 0);
			face(buffer, pose, mask, u + d + w + d, v + d, w, h, mirror, x1, y0, z1, -sx, 0, 0, 0, sy, 0, 0, 0, 1);
		});
		poseStack.popPose();
	}

	private static void face(VertexConsumer buffer, PoseStack.Pose pose, String[] mask, int u, int v, int nu, int nv, boolean mirror,
			float ox, float oy, float oz, float ax, float ay, float az, float bx, float by, float bz, int nx, int ny, int nz) {
		Vector3f normal = new Vector3f(nx, ny, nz);

		for (int j = 0; j < nv; j++) {
			for (int i = 0; i < nu; i++) {
				if (mask[v + j].charAt(u + (mirror ? nu - 1 - i : i)) != '#') {
					continue;
				}

				float i0 = (float) i / nu, i1 = (float) (i + 1) / nu, j0 = (float) j / nv, j1 = (float) (j + 1) / nv;
				Portal.quad(buffer, pose,
						point(ox, oy, oz, ax, ay, az, bx, by, bz, i0, j0), point(ox, oy, oz, ax, ay, az, bx, by, bz, i1, j0),
						point(ox, oy, oz, ax, ay, az, bx, by, bz, i1, j1), point(ox, oy, oz, ax, ay, az, bx, by, bz, i0, j1), normal);
			}
		}
	}

	private static Vector3f point(float ox, float oy, float oz, float ax, float ay, float az, float bx, float by, float bz, float i, float j) {
		// model units are pixels, 16 to a block
		return new Vector3f((ox + ax * i + bx * j) / 16, (oy + ay * i + by * j) / 16, (oz + az * i + bz * j) / 16);
	}
}
