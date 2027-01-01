package com.example.voidgear;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.DeathProtection;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

public class VoidItems {
	public static final TagKey<Item> REPAIRS_VOID = TagKey.create(Registries.ITEM, VoidGear.id("repairs_void"));

	// Roughly ten times netherite. Change these numbers to rebalance.
	public static final ToolMaterial VOID_TOOL = new ToolMaterial(
			BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
			20310, // durability (unused, everything is unbreakable)
			90.0F, // mining speed (netherite: 9)
			40.0F, // attack damage bonus (netherite: 4)
			18,    // enchantability
			REPAIRS_VOID
	);

	private static final int ARMOR_DURABILITY = 45;

	public static final ResourceKey<EquipmentAsset> VOID_ASSET =
			ResourceKey.create(EquipmentAssets.ROOT_ID, VoidGear.id("void"));

	public static final ArmorMaterial VOID_ARMOR = new ArmorMaterial(
			ARMOR_DURABILITY,
			Map.of(
					ArmorType.HELMET, 3,
					ArmorType.CHESTPLATE, 8,
					ArmorType.LEGGINGS, 6,
					ArmorType.BOOTS, 3
			),
			18,
			SoundEvents.ARMOR_EQUIP_NETHERITE,
			4.0F, // toughness
			0.15F, // knockback resistance
			REPAIRS_VOID,
			VOID_ASSET
	);

	public static final Item HELMET = armor("void_helmet", ArmorType.HELMET);
	public static final Item CHESTPLATE = armor("void_chestplate", ArmorType.CHESTPLATE);
	public static final Item LEGGINGS = armor("void_leggings", ArmorType.LEGGINGS);
	public static final Item BOOTS = armor("void_boots", ArmorType.BOOTS);

	public static final Item SWORD = register("void_sword", Item::new,
			base().sword(VOID_TOOL, 39.0F, -2.4F));
	public static final Item PICKAXE = register("void_pickaxe", Item::new,
			base().pickaxe(VOID_TOOL, 19.0F, -2.8F));
	public static final Item AXE = register("void_axe", Item::new,
			base().axe(VOID_TOOL, 59.0F, -3.0F));
	public static final Item SHOVEL = register("void_shovel", Item::new,
			base().shovel(VOID_TOOL, 24.0F, -3.0F));

	public static final Item MACE = register("void_mace", VoidMaceItem::new,
			base()
					.durability(5000)
					.enchantable(18)
					.component(DataComponents.TOOL, MaceItem.createToolProperties())
					.component(DataComponents.WEAPON, new Weapon(1))
					.attributes(ItemAttributeModifiers.builder()
							// 59 + the player's 1 = 60 (vanilla mace: 6)
							.add(Attributes.ATTACK_DAMAGE,
									new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 59.0, AttributeModifier.Operation.ADD_VALUE),
									EquipmentSlotGroup.MAINHAND)
							.add(Attributes.ATTACK_SPEED,
									new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -3.4, AttributeModifier.Operation.ADD_VALUE),
									EquipmentSlotGroup.MAINHAND)
							.build()));

	public static final Item TOTEM = register("totem_of_void", Item::new,
			base()
					.stacksTo(1)
					.component(DataComponents.DEATH_PROTECTION, DeathProtection.TOTEM_OF_UNDYING));

	public static final Item HEART = register("void_heart", VoidHeartItem::new,
			new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(64));

	public static final Item ORB = register("void_orb", VoidOrbItem::new, base().stacksTo(1));

	private static final List<Item> ALL = List.of(
			HELMET, CHESTPLATE, LEGGINGS, BOOTS, SWORD, PICKAXE, AXE, SHOVEL, MACE, TOTEM, HEART, ORB);

	private static Item.Properties base() {
		return new Item.Properties().rarity(Rarity.EPIC).fireResistant()
				.component(DataComponents.UNBREAKABLE, Unit.INSTANCE);
	}

	private static Item armor(String name, ArmorType type) {
		return register(name, Item::new, base()
				.humanoidArmor(VOID_ARMOR, type)
				.durability(type.getDurability(ARMOR_DURABILITY))
				// must come after humanoidArmor, which sets the default modifiers
				.attributes(armorAttributes(name, type)));
	}

	private static ItemAttributeModifiers armorAttributes(String name, ArmorType type) {
		EquipmentSlotGroup slot = switch (type) {
			case HELMET -> EquipmentSlotGroup.HEAD;
			case CHESTPLATE -> EquipmentSlotGroup.CHEST;
			case LEGGINGS -> EquipmentSlotGroup.LEGS;
			default -> EquipmentSlotGroup.FEET;
		};
		double armor = switch (type) {
			case CHESTPLATE -> 80.0;
			case LEGGINGS -> 60.0;
			default -> 30.0;
		};
		AttributeModifier.Operation add = AttributeModifier.Operation.ADD_VALUE;

		// The game caps armor at 30 and toughness at 20
		return ItemAttributeModifiers.builder()
				.add(Attributes.ARMOR, new AttributeModifier(VoidGear.id(name), armor, add), slot)
				.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(VoidGear.id(name), 30.0, add), slot)
				.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(VoidGear.id(name), 1.0, add), slot)
				.add(Attributes.MAX_HEALTH, new AttributeModifier(VoidGear.id(name), 5.0, add), slot)
				.build();
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, VoidGear.id(name));
		Item item = factory.apply(properties.setId(key));
		Registry.register(BuiltInRegistries.ITEM, key, item);
		return item;
	}

	/** The creative tab hands out gear with the best vanilla enchantments already on it. */
	private static ItemStack enchanted(Item item, HolderLookup.Provider holders) {
		ItemStack stack = new ItemStack(item);
		HolderLookup.RegistryLookup<Enchantment> lookup = holders.lookupOrThrow(Registries.ENCHANTMENT);
		String name = BuiltInRegistries.ITEM.getKey(item).getPath();
		Map<ResourceKey<Enchantment>, Integer> wanted = switch (name) {
			case "void_sword" -> Map.of(Enchantments.SHARPNESS, 5, Enchantments.LOOTING, 3,
					Enchantments.SWEEPING_EDGE, 3, Enchantments.FIRE_ASPECT, 2);
			case "void_pickaxe", "void_shovel" -> Map.of(Enchantments.EFFICIENCY, 5, Enchantments.FORTUNE, 3);
			case "void_axe" -> Map.of(Enchantments.EFFICIENCY, 5, Enchantments.FORTUNE, 3, Enchantments.SHARPNESS, 5);
			case "void_mace" -> Map.of(Enchantments.DENSITY, 5, Enchantments.WIND_BURST, 3, Enchantments.FIRE_ASPECT, 2);
			case "void_helmet" -> Map.of(Enchantments.PROTECTION, 4, Enchantments.RESPIRATION, 3,
					Enchantments.AQUA_AFFINITY, 1, Enchantments.THORNS, 3);
			case "void_chestplate" -> Map.of(Enchantments.PROTECTION, 4, Enchantments.THORNS, 3);
			case "void_leggings" -> Map.of(Enchantments.PROTECTION, 4, Enchantments.SWIFT_SNEAK, 3, Enchantments.THORNS, 3);
			case "void_boots" -> Map.of(Enchantments.PROTECTION, 4, Enchantments.FEATHER_FALLING, 4,
					Enchantments.DEPTH_STRIDER, 3, Enchantments.SOUL_SPEED, 3, Enchantments.THORNS, 3);
			// no vanilla enchantment does anything on these; this is for the shimmer
			default -> Map.of(Enchantments.UNBREAKING, 3);
		};
		wanted.forEach((key, level) -> stack.enchant(lookup.getOrThrow(key), level));
		return stack;
	}

	public static void initialize() {
		CreativeModeTab tab = FabricCreativeModeTab.builder()
				.icon(() -> new ItemStack(SWORD))
				.title(Component.translatable("itemGroup.voidgear"))
				.displayItems((params, output) -> {
					List<Item> everything = new ArrayList<>(ALL);
					everything.add(VoidBlocks.VOID_SHULKER_BOX_ITEM);
					everything.forEach(item -> output.accept(enchanted(item, params.holders())));
					everything.forEach(output::accept);
					output.accept(VoidBlocks.VOID_BLOCK);
					output.accept(VoidBlocks.WHITE_VOID_BLOCK);
				})
				.build();
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
				ResourceKey.create(Registries.CREATIVE_MODE_TAB, VoidGear.id("void_gear")), tab);
	}
}
