package com.simibubi.create.foundation.fluid;

import java.util.Optional;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/**
 * One of Create's fluids, with its block and bucket when it has them.
 *
 * <p>Quasar MC (Minecraft 26.4): replaces Registrate's {@code FluidEntry}. A fluid is a single
 * {@link Fluid} with source and flowing states, so {@link #getSource()} is the fluid itself.
 */
public final class CreateFluidEntry<F extends Fluid> implements Supplier<F> {
	private final Supplier<F> fluid;
	private final @Nullable Supplier<? extends LiquidBlock> block;
	private final @Nullable Supplier<? extends Item> bucket;

	public CreateFluidEntry(Supplier<F> fluid, @Nullable Supplier<? extends LiquidBlock> block,
							@Nullable Supplier<? extends Item> bucket) {
		this.fluid = fluid;
		this.block = block;
		this.bucket = bucket;
	}

	@Override
	public F get() {
		return fluid.get();
	}

	/** The fluid (26.4 has no separate source fluid). */
	public F getSource() {
		return fluid.get();
	}

	public boolean is(@Nullable Fluid other) {
		return other == fluid.get();
	}

	public boolean is(FluidState state) {
		return state.getType() == fluid.get();
	}

	public Optional<LiquidBlock> getBlock() {
		return block == null ? Optional.empty() : Optional.of(block.get());
	}

	public Optional<Item> getBucket() {
		return bucket == null ? Optional.empty() : Optional.of(bucket.get());
	}
}
