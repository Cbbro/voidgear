package com.example.voidgear;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;

public class VoidBlocks {
	private static final ResourceKey<Block> BOX_BLOCK_KEY =
			ResourceKey.create(Registries.BLOCK, VoidGear.id("void_shulker_box"));
	private static final ResourceKey<Item> BOX_ITEM_KEY =
			ResourceKey.create(Registries.ITEM, VoidGear.id("void_shulker_box"));

	public static final Block VOID_SHULKER_BOX = Registry.register(BuiltInRegistries.BLOCK, BOX_BLOCK_KEY,
			new VoidShulkerBoxBlock(BlockBehaviour.Properties.of()
					.setId(BOX_BLOCK_KEY)
					.strength(2.0F, 1200.0F)
					.sound(SoundType.STONE)
					.noOcclusion()));

	public static final Item VOID_SHULKER_BOX_ITEM = Registry.register(BuiltInRegistries.ITEM, BOX_ITEM_KEY,
			new BlockItem(VOID_SHULKER_BOX, new Item.Properties()
					.setId(BOX_ITEM_KEY)
					.useBlockDescriptionPrefix()
					.rarity(Rarity.EPIC)
					.fireResistant()
					.stacksTo(1)
					.component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)) {
				@Override
				public boolean canFitInsideContainerItems() {
					return false; // not into shulker boxes or bundles
				}
			});

	public static final BlockEntityType<VoidShulkerBoxBlockEntity> VOID_SHULKER_BOX_ENTITY = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, VoidGear.id("void_shulker_box"),
			FabricBlockEntityTypeBuilder.<VoidShulkerBoxBlockEntity>create(VoidShulkerBoxBlockEntity::new, VOID_SHULKER_BOX).build());

	// unbreakable walls of the spheres
	public static final Block BLACK_SHELL = shell("black_shell");
	public static final Block WHITE_SHELL = shell("white_shell");

	private static Block shell(String name) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, VoidGear.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, new Block(BlockBehaviour.Properties.of()
				.setId(key)
				.strength(-1.0F, 3600000.0F)
				.sound(SoundType.STONE)
				.noLootTable()));
	}

	// the same blocks for players to build with; these ones break
	public static final Block VOID_BLOCK = buildingBlock("void_block");
	public static final Block WHITE_VOID_BLOCK = buildingBlock("white_void_block");

	private static Block buildingBlock(String name) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, VoidGear.id(name));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, VoidGear.id(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, key, new Block(BlockBehaviour.Properties.of()
				.setId(key)
				.strength(1.5F, 1200.0F)
				.sound(SoundType.STONE)));
		Registry.register(BuiltInRegistries.ITEM, itemKey,
				new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix()));
		return block;
	}

	public static void initialize() {
	}
}
