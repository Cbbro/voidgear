package com.example.voidgear;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class VoidEvents {
	public static void initialize() {
		// Runs before vanilla's totem check, so the Totem of Void is never used up
		ServerLivingEntityEvents.ALLOW_DEATH.register(VoidEvents::allowDeath);

		// Dying removes the void heart
		ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
			AttributeInstance health = newPlayer.getAttribute(Attributes.MAX_HEALTH);

			if (!alive && health != null) {
				health.removeModifier(VoidHeartItem.MODIFIER_ID);
			}
		});

		// Full set bonus: Resistance IV and permanent Regeneration I
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			if (server.getTickCount() % 10 != 0) {
				return;
			}

			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				boolean fullSet = player.getItemBySlot(EquipmentSlot.HEAD).is(VoidItems.HELMET)
						&& player.getItemBySlot(EquipmentSlot.CHEST).is(VoidItems.CHESTPLATE)
						&& player.getItemBySlot(EquipmentSlot.LEGS).is(VoidItems.LEGGINGS)
						&& player.getItemBySlot(EquipmentSlot.FEET).is(VoidItems.BOOTS);
				MobEffectInstance regeneration = player.getEffect(MobEffects.REGENERATION);

				if (fullSet) {
					player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 3, true, false, true));

					// never expires; re-adding a short effect would keep it from ever healing
					if (regeneration == null) {
						player.addEffect(new MobEffectInstance(MobEffects.REGENERATION,
								MobEffectInstance.INFINITE_DURATION, 0, true, false, true));
					}
				} else if (regeneration != null && regeneration.isInfiniteDuration() && regeneration.isAmbient()) {
					player.removeEffect(MobEffects.REGENERATION);
				}
			}
		});
	}

	private static boolean allowDeath(LivingEntity entity, DamageSource source, float amount) {
		boolean holding = entity.getMainHandItem().is(VoidItems.TOTEM) || entity.getOffhandItem().is(VoidItems.TOTEM);

		// Like vanilla totems, no protection from /kill or falling out of the world
		if (!holding || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return true;
		}

		entity.setHealth(1.0F);
		entity.removeAllEffects();
		entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
		entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
		entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
		entity.level().broadcastEntityEvent(entity, (byte) 35); // totem animation
		return false;
	}
}
