package com.example.voidgear;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A shulker box with 54 slots that can hold other shulker boxes. */
public class VoidShulkerBoxBlock extends BaseEntityBlock {
	public VoidShulkerBoxBlock(Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new VoidShulkerBoxBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide()
				? createTickerHelper(type, VoidBlocks.VOID_SHULKER_BOX_ENTITY, VoidShulkerBoxBlockEntity::clientTick)
				: null;
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		// drawn by the block entity renderer with the real end portal effect
		return RenderShape.INVISIBLE;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide() && level.getBlockEntity(pos) instanceof VoidShulkerBoxBlockEntity box) {
			player.openMenu(box);
		}

		return InteractionResult.SUCCESS;
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		// survival drops come from the loot table; creative still keeps a filled box
		if (!level.isClientSide() && player.preventsBlockDrops()
				&& level.getBlockEntity(pos) instanceof VoidShulkerBoxBlockEntity box && !box.isEmpty()) {
			ItemStack stack = new ItemStack(this);
			stack.applyComponents(box.collectComponents());
			ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack);
			entity.setDefaultPickUpDelay();
			level.addFreshEntity(entity);
		}

		return super.playerWillDestroy(level, pos, state, player);
	}
}
