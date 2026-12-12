package com.simibubi.create.content.fluids;

import java.util.function.Supplier;

import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/**
 * Honey and chocolate: placeable fluids that spread slower and shorter than water.
 * (Quasar MC, Minecraft 26.4: replaces Registrate's FluidBuilder fluid properties.)
 */
public class CreateFlowingFluid extends BaseFlowingFluid {
	private final int dropOff;
	private final int tickDelay;
	private final int slopeFindDistance;

	public CreateFlowingFluid(Fluid.Properties properties, Supplier<? extends LiquidBlock> block, int dropOff, int tickDelay,
							  int slopeFindDistance) {
		super(properties, block);
		this.dropOff = dropOff;
		this.tickDelay = tickDelay;
		this.slopeFindDistance = slopeFindDistance;
	}

	@Override
	protected int getDropOff(LevelReader level) {
		return dropOff;
	}

	@Override
	public int getTickDelay(LevelReader level) {
		return tickDelay;
	}

	@Override
	protected int getSlopeFindDistance(LevelReader level) {
		return slopeFindDistance;
	}
}
