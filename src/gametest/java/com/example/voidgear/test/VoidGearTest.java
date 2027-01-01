package com.example.voidgear.test;

import net.minecraft.client.CameraType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

@SuppressWarnings("UnstableApiUsage")
public class VoidGearTest implements FabricClientGameTest {
	private static void where(TestSingleplayerContext game, String label) {
		game.getServer().runOnServer((MinecraftServer server) -> {
			ServerPlayer p = server.getPlayerList().getPlayers().get(0);
			System.out.printf("WHERE %s %s %.2f %.2f %.2f yaw=%.1f health=%.1f%n", label,
					p.level().dimension().identifier(), p.getX(), p.getY(), p.getZ(), p.getYRot(), p.getHealth());
		});
	}

	private static void orb(ClientGameTestContext context) {
		context.waitTicks(30);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(100);
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			game.getConnection().waitForChunksRender();
			game.getServer().runCommand("time set noon");
			game.getServer().runCommand("gamemode survival @a");
			game.getServer().runCommand("execute as @a at @s run tp @s ~3 ~ ~5 35 20");
			game.getServer().runCommand("item replace entity @a hotbar.0 with voidgear:void_orb");
			context.runOnClient(client -> {
				client.options.setCameraType(CameraType.FIRST_PERSON);
				client.options.renderDistance().set(6);
			});
			context.waitTicks(40);
			where(game, "overworld-before");
			context.takeScreenshot("overworld");
			game.getServer().runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 20");
			game.getServer().runCommand("execute as @a at @s run fill ~1 ~ ~3 ~1 ~1 ~3 voidgear:void_block");
			game.getServer().runCommand("execute as @a at @s run fill ~-2 ~ ~3 ~-1 ~1 ~3 voidgear:white_void_block");
			context.waitTicks(40);
			context.takeScreenshot("blocks");
			game.getServer().runCommand("execute as @a at @s run setblock ~0 ~ ~3 voidgear:void_shulker_box");
			context.waitTicks(40);
			context.takeScreenshot("compare");
			orb(context);
			context.waitTicks(200);
			where(game, "waited");
			where(game, "first-entry");
			context.takeScreenshot("inside");
			game.getServer().runOnServer(server -> {
				var level = server.getPlayerList().getPlayers().get(0).level();
				for (int x = 12; x <= 24; x++) {
					System.out.println("BLOCK x=" + x + " hatch=" + level.getBlockState(new BlockPos(x, 56, 0)).getBlock()
							+ " equator=" + level.getBlockState(new BlockPos(x, 64, 0)).getBlock()
							+ " up=" + level.getBlockState(new BlockPos(0, x + 64, 0)).getBlock());
				}
			});
			game.getServer().runCommand("execute as @a at @s run tp @s 3 55 2 -90 0");
			context.waitTicks(20);
			context.takeScreenshot("hatch");
			where(game, "moved-inside");
			orb(context);
			context.waitTicks(200);
			where(game, "waited");
			where(game, "exit");
			context.takeScreenshot("back");
			orb(context);
			context.waitTicks(200);
			where(game, "waited");
			where(game, "second-entry");
			game.getServer().runCommand("gamemode spectator @a");
			game.getServer().runCommand("execute as @a at @s run tp @s 0 700 0 0 -15");
			context.waitTicks(60);
			context.waitTicks(200);
			where(game, "waited");
			context.takeScreenshot("outside");
		}
	}
}
