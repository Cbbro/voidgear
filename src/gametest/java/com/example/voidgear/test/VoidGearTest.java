package com.example.voidgear.test;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

@SuppressWarnings("UnstableApiUsage")
public class VoidGearTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			game.getConnection().waitForChunksRender();
			String[] setup = {
					"time set noon", "gamemode survival @a", "execute as @a at @s run tp @s ~ ~ ~ 0 25",
					"item replace entity @a armor.head with voidgear:void_helmet",
					"item replace entity @a armor.chest with voidgear:void_chestplate",
					"item replace entity @a armor.legs with voidgear:void_leggings",
					"item replace entity @a armor.feet with voidgear:void_boots",
					"item replace entity @a hotbar.0 with voidgear:void_sword",
					"item replace entity @a hotbar.1 with voidgear:void_pickaxe",
					"item replace entity @a hotbar.2 with voidgear:void_axe",
					"item replace entity @a hotbar.3 with voidgear:void_shovel",
					"item replace entity @a hotbar.4 with voidgear:void_mace",
					"item replace entity @a hotbar.5 with voidgear:totem_of_void",
					"item replace entity @a hotbar.6 with voidgear:void_heart 5",
					"item replace entity @a hotbar.7 with voidgear:void_shulker_box",
					"execute as @a at @s run setblock ~1 ~ ~3 voidgear:void_shulker_box",
					"attribute @p minecraft:max_health modifier add voidgear:void_heart 6 add_value"
			};

			for (String command : setup) {
				game.getServer().runCommand(command);
			}

			context.waitTicks(100);
			context.runOnClient(client -> {
				CreativeModeTabs.tryRebuildTabContents(client.player.connection.enabledFeatures(), true, client.level.registryAccess());
				CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Identifier.parse("voidgear:void_gear"));
				for (ItemStack stack : tab.getDisplayItems()) {
					System.out.println("TABITEM " + stack.getItem() + " " + EnchantmentHelper.getEnchantmentsForCrafting(stack));
				}
			});
			context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
			game.getServer().runCommand("effect give @a minecraft:instant_health 1 5");
			game.getServer().runCommand("execute as @a at @s run tp @s ~ ~ ~ facing ~1 ~-1.2 ~3");
			context.waitTicks(20);
			context.takeScreenshot("hearts");
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(30);
			context.takeScreenshot("lidopen");
			context.runOnClient(client -> client.player.closeContainer());
			context.waitTicks(4);
			context.takeScreenshot("lidmid");
			context.waitTicks(30);
			context.takeScreenshot("lidshut");
			context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
			context.waitTicks(20);
			context.takeScreenshot("inva");
			context.waitTicks(27);
			context.takeScreenshot("invb");
		}
	}
}
