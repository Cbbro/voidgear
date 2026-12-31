package com.example.voidgear;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The vanilla double chest screen, minus void boxes going into void boxes. */
public class VoidShulkerMenu extends ChestMenu {
	public VoidShulkerMenu(int containerId, Inventory inventory, Container container) {
		super(MenuType.GENERIC_9x6, containerId, inventory, container, 6);
	}

	@Override
	protected Slot addSlot(Slot slot) {
		if (slot.container instanceof VoidShulkerBoxBlockEntity) {
			return super.addSlot(new Slot(slot.container, slot.getContainerSlot(), slot.x, slot.y) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return VoidShulkerBoxBlockEntity.allows(stack);
				}
			});
		}

		return super.addSlot(slot);
	}
}
