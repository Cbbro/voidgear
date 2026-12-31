package com.example.voidgear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class VoidShulkerBoxBlockEntity extends BaseContainerBlockEntity {
	public static final int SIZE = 54; // a shulker box has 27

	private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);

	public VoidShulkerBoxBlockEntity(BlockPos pos, BlockState state) {
		super(VoidBlocks.VOID_SHULKER_BOX_ENTITY, pos, state);
	}

	@Override
	public int getContainerSize() {
		return SIZE;
	}

	@Override
	protected NonNullList<ItemStack> getItems() {
		return items;
	}

	@Override
	protected void setItems(NonNullList<ItemStack> items) {
		this.items = items;
	}

	@Override
	protected Component getDefaultName() {
		return Component.translatable("block.voidgear.void_shulker_box");
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new VoidShulkerMenu(containerId, inventory, this);
	}

	/** A void box inside a void box could nest forever and corrupt the save. */
	public static boolean allows(ItemStack stack) {
		return !stack.is(VoidBlocks.VOID_SHULKER_BOX.asItem());
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack stack) {
		return allows(stack); // hoppers
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		// keep the contents in the dropped box instead of spilling them
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
		ContainerHelper.loadAllItems(input, items);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
	}
}
