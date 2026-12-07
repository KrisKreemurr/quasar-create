package com.simibubi.create.content.trains.observer;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class TrackObserverBlock extends Block implements IBE<TrackObserverBlockEntity>, IWrenchable {

	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

	public TrackObserverBlock(Properties p_49795_) {
		super(p_49795_);
		registerDefaultState(defaultBlockState().setValue(POWERED, false));
	}

	@Override
	protected void createBlockStateDefinition(Builder<Block, BlockState> pBuilder) {
		super.createBlockStateDefinition(pBuilder.add(POWERED));
	}

	@Override
	public boolean isSignalSource(BlockState state) {
		return true;
	}

	@Override
	public int getSignal(BlockState blockState, BlockGetter blockAccess, BlockPos pos, Direction side) {
		return blockState.getValue(POWERED) ? 15 : 0;
	}

	@Override
	public net.minecraft.util.TriState canBeConnectedTo(BlockState state, Direction side, net.minecraft.world.level.block.Block quasarOther) {
		// Quasar MC: NeoForge 26.3 replaced canConnectRedstone with canBeConnectedTo
		if (!(quasarOther instanceof net.minecraft.world.level.block.RedstoneWireBlock))
			return net.minecraft.util.TriState.DEFAULT;
		return quasar$canConnectRedstone(state, side) ? net.minecraft.util.TriState.TRUE : net.minecraft.util.TriState.FALSE;
	}

	protected boolean quasar$canConnectRedstone(BlockState state, @org.jetbrains.annotations.Nullable Direction side) {
		return true;
	}

	@Override
	public Class<TrackObserverBlockEntity> getBlockEntityClass() {
		return TrackObserverBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends TrackObserverBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.TRACK_OBSERVER.get();
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean isMoving) {
		IBE.onRemove(state, level, pos, level.getBlockState(pos));
		super.affectNeighborsAfterRemoval(state, level, pos, isMoving);
	}

}
