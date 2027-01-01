package com.example.voidgear;

import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Right click for an extra heart that lasts until death. Stacks up to 20. */
public class VoidHeartItem extends Item {
	public static final Identifier MODIFIER_ID = VoidGear.id("void_heart");

	public static final int MAX_HEARTS = 20;

	/** How many void hearts this entity has. */
	public static int hearts(LivingEntity entity) {
		AttributeInstance health = entity.getAttribute(Attributes.MAX_HEALTH);
		AttributeModifier modifier = health == null ? null : health.getModifier(MODIFIER_ID);
		return modifier == null ? 0 : (int) (modifier.amount() / 2);
	}

	public VoidHeartItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player user, InteractionHand hand) {
		AttributeInstance health = user.getAttribute(Attributes.MAX_HEALTH);
		int hearts = hearts(user);

		if (health == null || hearts >= MAX_HEARTS) {
			return InteractionResult.FAIL;
		}

		if (!level.isClientSide()) {
			ItemStack stack = user.getItemInHand(hand);
			health.removeModifier(MODIFIER_ID);
			health.addPermanentModifier(new AttributeModifier(MODIFIER_ID, (hearts + 1) * 2.0, AttributeModifier.Operation.ADD_VALUE));
			user.heal(2.0F);
			level.playSound(null, user.getX(), user.getY(), user.getZ(),
					SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.7F, 0.6F);
			stack.consume(1, user);
		}

		return InteractionResult.SUCCESS;
	}
}
