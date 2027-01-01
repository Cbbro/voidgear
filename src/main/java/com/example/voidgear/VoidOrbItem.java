package com.example.voidgear;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Right click to go to the sphere dimension, right click again to come back. */
public class VoidOrbItem extends Item {
	public VoidOrbItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player user, InteractionHand hand) {
		if (user instanceof ServerPlayer player) {
			player.getCooldowns().addCooldown(player.getItemInHand(hand), 20);
			PocketDimension.toggle(player);
		}

		return InteractionResult.SUCCESS;
	}
}
