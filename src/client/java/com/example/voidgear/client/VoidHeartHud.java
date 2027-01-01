package com.example.voidgear.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import com.example.voidgear.VoidGear;
import com.example.voidgear.VoidHeartItem;

/** Draws the portal texture over every void heart. */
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

		int voidHearts = VoidHeartItem.hearts(player);

		if (voidHearts == 0) {
			return;
		}

		float maxHealth = (float) player.getAttributeValue(Attributes.MAX_HEALTH);
		int total = Mth.ceil(maxHealth / 2.0F);
		int rows = Mth.ceil((maxHealth + Mth.ceil(player.getAbsorptionAmount())) / 20.0F);
		int rowHeight = Math.max(10 - (rows - 2), 3);
		int bottom = graphics.guiHeight() - HudStatusBarHeightRegistry.getHeight(VanillaHudElements.HEALTH_BAR);
		int current = Mth.ceil(player.getHealth());

		// the void hearts are the last ones in the bar
		for (int index = Math.max(0, total - voidHearts); index < total; index++) {
			int x = graphics.guiWidth() / 2 - 91 + (index % 10) * 8;
			int y = bottom - (index / 10) * rowHeight;

			if (current >= index * 2 + 2) {
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FULL, x, y, 9, 9);
			} else if (current == index * 2 + 1) {
				graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HALF, x, y, 9, 9);
			}
		}
	}
}
