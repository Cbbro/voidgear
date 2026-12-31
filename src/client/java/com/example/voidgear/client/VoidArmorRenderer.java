package com.example.voidgear.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;

import com.example.voidgear.VoidGear;

/** Draws worn void armor, swapping the texture over time to animate the portal. */
public class VoidArmorRenderer implements ArmorRenderer {
	private static final int FRAMES = 128;
	private static final int MILLIS_PER_FRAME = 50;
	private static final int FULL_BRIGHT = 0xF000F0;

	private static final Identifier[] OUTER = frames("humanoid");
	private static final Identifier[] LEGS = frames("humanoid_leggings");

	private final HumanoidModel<HumanoidRenderState> helmet;
	private final HumanoidModel<HumanoidRenderState> chestplate;
	private final HumanoidModel<HumanoidRenderState> leggings;
	private final HumanoidModel<HumanoidRenderState> boots;

	public VoidArmorRenderer(EntityRendererProvider.Context context, ArmorModelSet<ModelLayerLocation> layers) {
		this.helmet = new HumanoidModel<>(context.bakeLayer(layers.head()));
		this.chestplate = new HumanoidModel<>(context.bakeLayer(layers.chest()));
		this.leggings = new HumanoidModel<>(context.bakeLayer(layers.legs()));
		this.boots = new HumanoidModel<>(context.bakeLayer(layers.feet()));
	}

	private static Identifier[] frames(String folder) {
		Identifier[] ids = new Identifier[FRAMES];
		for (int i = 0; i < FRAMES; i++) {
			ids[i] = VoidGear.id("textures/entity/void_armor/" + folder + "/" + i + ".png");
		}
		return ids;
	}

	@Override
	public void render(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, ItemStack stack,
			HumanoidRenderState state, EquipmentSlot slot, int light, HumanoidModel<HumanoidRenderState> contextModel) {
		HumanoidModel<HumanoidRenderState> model = switch (slot) {
			case HEAD -> helmet;
			case CHEST -> chestplate;
			case LEGS -> leggings;
			case FEET -> boots;
			default -> null;
		};

		if (model == null) {
			return;
		}

		int frame = (int) (System.currentTimeMillis() / MILLIS_PER_FRAME % FRAMES);
		Identifier texture = (slot == EquipmentSlot.LEGS ? LEGS : OUTER)[frame];
		OrderedSubmitNodeCollector collector = submitNodeCollector.order(0);

		ArmorRenderer.submitTransformCopyingModel(contextModel, state, model, state, false, collector,
				poseStack, RenderTypes.armorCutoutNoCull(texture), FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);

		if (stack.hasFoil()) {
			ArmorRenderer.submitTransformCopyingModel(contextModel, state, model, state, false, collector,
					poseStack, RenderTypes.armorCutoutNoCullGlint(texture), FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
		}
	}
}
