package com.simibubi.create.content.logistics.depot;

import net.createmod.catnip.platform.CatnipServices;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class EjectorItem extends BlockItem {

	public EjectorItem(Block p_i48527_1_, Properties p_i48527_2_) {
		super(p_i48527_1_, p_i48527_2_);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Player player = ctx.getPlayer();
		if (player != null && player.isShiftKeyDown())
			return InteractionResult.SUCCESS;
		return super.useOn(ctx);
	}

	@Override
	protected BlockState getPlacementState(BlockPlaceContext p_195945_1_) {
		BlockState stateForPlacement = super.getPlacementState(p_195945_1_);
		return stateForPlacement;
	}

	@Override
	protected boolean placeBlock(BlockPlaceContext quasarCtx, BlockState quasarState) {
		// Quasar MC: 26.3 removed BlockItem#updateCustomBlockEntityTag(pos, level, player, stack, state);
		// run Create's block-entity-tag logic right after the block is placed instead.
		if (!super.placeBlock(quasarCtx, quasarState))
			return false;
		quasar$updateCustomBlockEntityTag(quasarCtx.getClickedPos(), quasarCtx.getLevel(), quasarCtx.getPlayer(), quasarCtx.getItemInHand(), quasarState);
		return true;
	}

	protected boolean quasar$updateCustomBlockEntityTag(BlockPos pos, Level world, Player player, ItemStack p_195943_4_, BlockState p_195943_5_) {
		if (!world.isClientSide() && player instanceof ServerPlayer sp)
			CatnipServices.NETWORK.sendToClient(sp, new EjectorPlacementPacket.ClientBoundRequest(pos));
		return BlockItem.updateCustomBlockEntityTag(world, player, pos, p_195943_4_);
	}

	public boolean canAttackBlock(BlockState state, Level world, BlockPos pos,
		Player p_195938_4_) {
		return !p_195938_4_.isShiftKeyDown();
	}

}
