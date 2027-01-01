# Void Gear (Fabric, Minecraft 26.3)

Void armor, sword, pickaxe, axe, shovel, mace and Totem of Void with an animated end portal look.

## Build
You need JDK 25 and an internet connection.

    ./gradlew build          (Windows: gradlew.bat build)

The mod is `build/libs/voidgear-1.5.0.jar` (not the `-sources` one). Put it in your `mods` folder
together with Fabric API for 26.3. Requires Fabric Loader 0.20.1 or newer.

No JDK? Push this folder to a GitHub repository; the included workflow builds it and
the jar appears under Actions > the run > Artifacts.

## Get the items
Creative: the "Void Gear" tab (modded tabs can be on the second page; use the arrows).
Survival (smithing table): Eye of Ender (template slot) + the netherite item, mace,
Totem of Undying or golden apple (for the Void Heart) + Echo Shard.

## Stats
Everything is unbreakable. Tooltip attack damage: sword 80, pickaxe 60, axe 100, shovel 65, mace 60.
Full armor set: Resistance IV and Regeneration I while worn.
Void Hearts: up to 20, lost on death. Damage to them counts half.
Totem of Void: never used up. Does not stop /kill or falling out of the world.
Void Shulker Box: 54 slots, holds normal shulker boxes.

## The portal effect
Gear, armor and the box are drawn with the game's own end portal effect. No shaders are replaced.
