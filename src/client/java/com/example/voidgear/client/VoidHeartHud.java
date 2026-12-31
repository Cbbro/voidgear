package com.example.voidgear.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import com.example.voidgear.VoidGear;
import com.example.voidgear.VoidHeartItem;

/** Draws the portal texture over the last heart while the void heart is active. */
public class VoidHeartHud {
	private static final Identifier FULL = VoidGear.id("hud/void_heart_full");
	private static final Identifier HALF = VoidGear.id("hud/void_heart_half");

	public static void initialize() {
		HudElementRegistry.attachElementAfter(VanillaHudElements.HEALTH_BAR, VoidGear.id("void_heart"),
				(graphics, deltaTracker) -> draw(graphics));
	}

	private static void draw(GuiGraphicsExtractor graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		Player player = minecraft.player;

		if (player == null || !minecraft.gameMode.canHurtPlayer()) {
			return;
		}

		AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);

		if (health == null || !health.hasModifier(VoidHeartItem.MODIFIER_ID)) {
			return;
		}

		float maxHealth = (float) player.getAttributeValue(Attributes.MAX_HEALTH);
		int index = Mth.ceil(maxHealth / 2.0F) - 1;
		int rows = Mth.ceil((maxHealth + Mth.ceil(player.getAbsorptionAmount())) / 20.0F);
		int rowHeight = Math.max(10 - (rows - 2), 3);

		int x = graphics.guiWidth() / 2 - 91 + (index % 10) * 8;
		int y = graphics.guiHeight() - HudStatusBarHeightRegistry.getHeight(VanillaHudElements.HEALTH_BAR)
				- (index / 10) * rowHeight;
		int current = Mth.ceil(player.getHealth());

		if (current >= index * 2 + 2) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FULL, x, y, 9, 9);
		} else if (current == index * 2 + 1) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HALF, x, y, 9, 9);
		}
	}
}
