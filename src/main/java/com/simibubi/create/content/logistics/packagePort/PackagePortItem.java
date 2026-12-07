package com.simibubi.create.content.logistics.packagePort;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class PackagePortItem extends BlockItem {

	public PackagePortItem(Block pBlock, Properties pProperties) {
		super(pBlock, pProperties);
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
			CatnipServices.NETWORK.sendToClient(sp, new PackagePortPlacementPacket.ClientBoundRequest(pos));
		return BlockItem.updateCustomBlockEntityTag(world, player, pos, p_195943_4_);
	}

}
