package com.simibubi.create.foundation.mixin.accessor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

@Mixin(DispenserBlock.class)
public interface DispenserBlockAccessor {
	@Invoker("getDispenseMethods")
	java.util.List<net.minecraft.core.dispenser.DispenseBehavior> create$callGetDispenseMethods(net.minecraft.server.level.ServerLevel level, ItemStack stack);
}
