package com.example.voidgear.test;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

@SuppressWarnings("UnstableApiUsage")
public class VoidGearTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext game = context.worldBuilder().create()) {
			game.getConnection().waitForChunksRender();
			String e = "[enchantments={\"minecraft:unbreaking\":3}]";
			String[] setup = {
					"time set noon", "gamemode survival @a", "execute as @a at @s run tp @s ~ ~ ~ 0 25",
					"item replace entity @a armor.head with voidgear:void_helmet" + e,
					"item replace entity @a armor.chest with voidgear:void_chestplate" + e,
					"item replace entity @a armor.legs with voidgear:void_leggings" + e,
					"item replace entity @a armor.feet with voidgear:void_boots" + e,
					"item replace entity @a hotbar.0 with voidgear:void_sword" + e,
					"item replace entity @a hotbar.1 with voidgear:void_pickaxe",
					"item replace entity @a hotbar.5 with voidgear:totem_of_void" + e,
					"item replace entity @a hotbar.7 with voidgear:void_shulker_box" + e,
					// enchanted box on one side, plain box on the other
					"execute as @a at @s run setblock ~1 ~ ~3 voidgear:void_shulker_box{components:{\"minecraft:enchantments\":{\"minecraft:unbreaking\":3}}}",
					"execute as @a at @s run setblock ~-1 ~ ~3 voidgear:void_shulker_box"
			};

			for (String command : setup) {
				game.getServer().runCommand(command);
			}

			context.waitTicks(100);
			context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
			game.getServer().runCommand("execute as @a at @s run tp @s ~ ~ ~ facing ~ ~-1.2 ~3");
			context.waitTicks(20);
			context.takeScreenshot("first");
			context.waitTicks(23);
			context.takeScreenshot("firstlater");
			context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
			context.waitTicks(20);
			context.takeScreenshot("armor");
			context.waitTicks(23);
			context.takeScreenshot("armorlater");
			context.runOnClient(client -> {
				client.options.setCameraType(CameraType.FIRST_PERSON);
				CreativeModeTabs.tryRebuildTabContents(client.player.connection.enabledFeatures(), true, client.level.registryAccess());
				CreativeModeTab tab = BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Identifier.parse("voidgear:void_gear"));
				for (ItemStack stack : tab.getDisplayItems()) {
					System.out.println("TABITEM " + stack.getItem() + " foil=" + stack.hasFoil());
				}
			});
			context.setScreen(() -> new InventoryScreen(Minecraft.getInstance().player));
			context.waitTicks(20);
			context.takeScreenshot("inv");
			context.setScreen(() -> null);
			// does breaking an enchanted box in survival give back an enchanted box?
			game.getServer().runCommand("execute as @a at @s run setblock ~1 ~ ~3 minecraft:air destroy");
			context.waitTicks(3);
			game.getServer().runOnServer(server -> server.overworld().getEntities(net.minecraft.world.entity.EntityTypes.ITEM, x -> true)
					.forEach(item -> System.out.println("DROP " + item.getItem().getItem() + " foil=" + item.getItem().hasFoil())));
		}
	}
}
