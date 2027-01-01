package com.example.voidgear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class VoidShulkerBoxBlockEntity extends BaseContainerBlockEntity {
	public static final int SIZE = 54; // a shulker box has 27

	private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);

	private int viewers; // server
	private boolean open; // client
	private float progress;
	private float lastProgress;
	private boolean syncedEnchanted; // client

	public VoidShulkerBoxBlockEntity(BlockPos pos, BlockState state) {
		super(VoidBlocks.VOID_SHULKER_BOX_ENTITY, pos, state);
	}

	@Override
	public void startOpen(ContainerUser user) {
		changeViewers(1, SoundEvents.SHULKER_BOX_OPEN);
	}

	@Override
	public void stopOpen(ContainerUser user) {
		changeViewers(-1, SoundEvents.SHULKER_BOX_CLOSE);
	}

	private void changeViewers(int change, SoundEvent sound) {
		if (level == null || isRemoved()) {
			return;
		}

		int before = viewers;
		viewers = Math.max(0, viewers + change);
		level.blockEvent(worldPosition, getBlockState().getBlock(), 1, viewers);

		if ((before == 0) != (viewers == 0)) {
			level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.5F, 1.0F);
		}
	}

	@Override
	public boolean triggerEvent(int id, int value) {
		if (id == 1) {
			open = value > 0;
			return true;
		}

		return super.triggerEvent(id, value);
	}

	public static void clientTick(Level level, BlockPos pos, BlockState state, VoidShulkerBoxBlockEntity box) {
		box.lastProgress = box.progress;
		box.progress = Mth.clamp(box.progress + (box.open ? 0.1F : -0.1F), 0.0F, 1.0F);
	}

	public float openness(float partialTick) {
		return Mth.lerp(partialTick, lastProgress, progress);
	}

	public boolean isEnchanted() {
		return syncedEnchanted
				|| !components().getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		CompoundTag tag = new CompoundTag();
		tag.putBoolean("enchanted", isEnchanted());
		return tag;
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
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
		syncedEnchanted = input.getBooleanOr("enchanted", false);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		ContainerHelper.saveAllItems(output, items);
	}
}
