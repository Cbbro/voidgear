# Void Gear (Fabric, Minecraft 26.3)

Void armor, sword, pickaxe, axe, shovel, mace and Totem of Void with an animated end portal look.

## Build
You need JDK 25 and an internet connection.

    ./gradlew build          (Windows: gradlew.bat build)

The mod is `build/libs/voidgear-1.2.0.jar` (not the `-sources` one). Put it in your `mods` folder
together with Fabric API for 26.3. Requires Fabric Loader 0.20.1 or newer.

No JDK? Push this folder to a GitHub repository; the included workflow builds it and
the jar appears under Actions > the run > Artifacts.

## Get the items
Creative: the "Void Gear" tab (modded tabs can be on the second page; use the arrows).
Survival (smithing table): Eye of Ender (template slot) + the netherite item, mace,
Totem of Undying or golden apple (for the Void Heart) + Echo Shard.

## Stats
Everything is unbreakable.
Tooltip attack damage: sword 80, pickaxe 60, axe 100, shovel 65, mace 60. Mining speed 90.
Mace smash bonus is 10x vanilla.
Armor: maxes out armor (30) and toughness (20), full knockback resistance, +2.5 hearts per
piece, Resistance IV with the full set.
Totem of Void: never used up. Does not stop /kill or falling out of the world.
Void Heart: right click for one extra heart until you die. One at a time.

## Void Shulker Box
54 slots, holds normal shulker boxes, keeps its contents when broken. Cannot hold another void box.
Smithing table: Eye of Ender + any shulker box (contents are kept) + Echo Shard.

## The portal effect
Two vanilla core shaders (item.fsh, entity.fsh) are overridden to draw the portal by screen
position. Iris shader packs, or resource packs that replace the same shaders, will break the effect.
