package com.example.voidgear;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.MaceItem;

public class VoidMaceItem extends MaceItem {
	public VoidMaceItem(Properties properties) {
		super(properties);
	}

	/** The falling smash bonus, ten times over. */
	@Override
	public float getAttackDamageBonus(Entity target, float damage, DamageSource source) {
		return super.getAttackDamageBonus(target, damage, source) * 10.0F;
	}
}
