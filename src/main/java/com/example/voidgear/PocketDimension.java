package com.example.voidgear;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/** Travel to and from the sphere dimension, remembering where you were on both sides. */
public class PocketDimension {
	public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, VoidGear.id("void_pocket"));

	record Spot(ResourceKey<Level> dimension, double x, double y, double z, float yRot, float xRot) {
		static final Codec<Spot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Spot::dimension),
				Codec.DOUBLE.fieldOf("x").forGetter(Spot::x),
				Codec.DOUBLE.fieldOf("y").forGetter(Spot::y),
				Codec.DOUBLE.fieldOf("z").forGetter(Spot::z),
				Codec.FLOAT.fieldOf("y_rot").forGetter(Spot::yRot),
				Codec.FLOAT.fieldOf("x_rot").forGetter(Spot::xRot)
		).apply(instance, Spot::new));

		static Spot of(ServerPlayer player) {
			return new Spot(player.level().dimension(), player.getX(), player.getY(), player.getZ(),
					player.getYRot(), player.getXRot());
		}
	}

	/** Where the player was before entering. */
	private static final AttachmentType<Spot> OUTSIDE = spot("outside_spot");
	/** Where the player was when they last left the dimension. */
	private static final AttachmentType<Spot> INSIDE = spot("void_inside_spot");

	private static AttachmentType<Spot> spot(String name) {
		return AttachmentRegistry.create(VoidGear.id(name), builder -> builder.persistent(Spot.CODEC).copyOnDeath());
	}

	private static Spot start() {
		double y = SphereGenerator.CENTER_Y + SphereGenerator.FLOOR + 1;
		return new Spot(LEVEL, 0.5, y, 0.5, -90.0F, 0.0F); // facing the way out
	}

	public static void toggle(ServerPlayer player) {
		boolean leaving = player.level().dimension() == LEVEL;
		player.setAttached(leaving ? INSIDE : OUTSIDE, Spot.of(player));
		Spot target = player.getAttached(leaving ? OUTSIDE : INSIDE);
		travel(player, target == null && !leaving ? start() : target);
	}

	private static void travel(ServerPlayer player, Spot spot) {
		ServerLevel level = spot == null ? null : player.level().getServer().getLevel(spot.dimension());
		player.stopRiding();
		player.resetFallDistance();

		ServerPlayer moved = player.teleport(level == null
				// nowhere remembered: go to the respawn point
				? TeleportTransition.createDefault(player, TeleportTransition.DO_NOTHING)
				: new TeleportTransition(level, new Vec3(spot.x(), spot.y(), spot.z()), Vec3.ZERO,
						spot.yRot(), spot.xRot(), TeleportTransition.DO_NOTHING));

		if (moved != null) {
			moved.level().playSound(null, moved.getX(), moved.getY(), moved.getZ(),
					SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.7F);
		}
	}

	public static void initialize() {
		Registry.register(BuiltInRegistries.CHUNK_GENERATOR, VoidGear.id("spheres"), SphereGenerator.CODEC);

		// there is a lot of empty space to fall through, so falling never hurts in here
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) ->
				!(entity.level().dimension() == LEVEL && entity instanceof ServerPlayer && source.is(DamageTypeTags.IS_FALL)));

		// and dropping out of the bottom puts you back at the start
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers().toArray(ServerPlayer[]::new)) {
				if (player.level().dimension() == LEVEL && player.getY() < player.level().getMinY() - 16) {
					travel(player, start());
				}
			}
		});
	}
}
