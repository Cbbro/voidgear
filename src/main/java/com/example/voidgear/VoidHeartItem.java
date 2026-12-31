package com.example.voidgear;

import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Right click for one extra heart that lasts until death. */
public class VoidHeartItem extends Item {
	public static final Identifier MODIFIER_ID = VoidGear.id("void_heart");

	public VoidHeartItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player user, InteractionHand hand) {
		AttributeInstance health = user.getAttribute(Attributes.MAX_HEALTH);

		// one void heart at a time, so don't waste a second one
		if (health == null || health.hasModifier(MODIFIER_ID)) {
			return InteractionResult.FAIL;
		}

		if (!level.isClientSide()) {
			ItemStack stack = user.getItemInHand(hand);
			health.addPermanentModifier(new AttributeModifier(MODIFIER_ID, 2.0, AttributeModifier.Operation.ADD_VALUE));
			user.heal(2.0F);
			level.playSound(null, user.getX(), user.getY(), user.getZ(),
					SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 0.6F);
			stack.consume(1, user);
		}

		return InteractionResult.SUCCESS;
	}
}
