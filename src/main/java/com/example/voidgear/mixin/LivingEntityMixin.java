package com.example.voidgear.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

import com.example.voidgear.VoidHeartItem;

/** Void hearts are twice as tough: damage that would eat into them counts half. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"), cancellable = true)
	private void voidgear$toughHearts(DamageSource source, float damage, CallbackInfoReturnable<Float> info) {
		LivingEntity self = (LivingEntity) (Object) this;
		int hearts = VoidHeartItem.hearts(self);

		if (hearts == 0 || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			return;
		}

		float amount = info.getReturnValueF();
		float absorption = self.getAbsorptionAmount();
		float past = amount - absorption;
		float normalHealth = (float) self.getAttributeValue(Attributes.MAX_HEALTH) - hearts * 2;
		float voidHealth = Math.max(0, self.getHealth() - normalHealth);

		if (past <= 0 || voidHealth <= 0) {
			return;
		}

		float fromVoid = Math.min(voidHealth, past * 0.5F);
		info.setReturnValue(absorption + fromVoid + Math.max(0, past - fromVoid * 2));
	}
}
