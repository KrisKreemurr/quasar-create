package com.simibubi.create.foundation.utility;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;

/**
 * Quasar MC: Minecraft 26.3 removed Level#fuelValues(). Furnace fuel is now the COOKING_FUEL item
 * component, whose burn time is a number provider resolved against a loot context.
 */
public final class QuasarFuel {
	private QuasarFuel() {}

	/** Burn time in ticks, like the old FuelValues#burnDuration. On the client only "is fuel" is known (returns 1). */
	public static int burnDuration(@Nullable Level level, ItemStack stack) {
		if (stack.isEmpty() || !stack.has(DataComponents.COOKING_FUEL))
			return 0;
		if (!(level instanceof ServerLevel serverLevel))
			return 1;
		LootContext context = new LootContext.Builder(new LootParams.Builder(serverLevel).create(LootContextParamSets.EMPTY))
			.create(Optional.empty());
		return ResolvableInt.getFromItem(stack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
	}

	/** A COOKING_FUEL component burning for a fixed number of ticks at normal speed (replaces Registrate's burnTime). */
	public static CookingFuel fuel(int ticks) {
		return new CookingFuel(new ResolvableInt.Constant(ticks), new ResolvableFloat.Constant(1f));
	}

	public static boolean isFuel(ItemStack stack) {
		return !stack.isEmpty() && stack.has(DataComponents.COOKING_FUEL);
	}
}
