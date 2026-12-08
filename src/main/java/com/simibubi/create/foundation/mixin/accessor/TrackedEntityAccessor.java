package com.simibubi.create.foundation.mixin.accessor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.server.level.ServerPlayer;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public interface TrackedEntityAccessor {
	@Invoker("removePlayer")
	void create$removePlayer(ServerPlayer player);

	@Invoker("updatePlayer")
	void create$updatePlayer(ServerPlayer player);
}
