package com.simibubi.create.content.fluids;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;

/**
 * A fluid that only exists in tanks, pipes and items: no block, no bucket.
 *
 * <p>Quasar MC (Minecraft 26.4): a fluid is one {@link Fluid} with source and flowing states
 * (no separate source/flowing instances), and NeoForge's FluidType folded into {@link Fluid} and
 * {@link Fluid.Properties}. With no block, {@link BaseFlowingFluid} places nothing.
 */
public class VirtualFluid extends BaseFlowingFluid {
	public VirtualFluid(Fluid.Properties properties) {
		super(properties, null);
	}
}
