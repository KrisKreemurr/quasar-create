package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;

/** Quasar: never snap a contraption we ride to a server "vehicle position" (see ContraptionVehicleMoveMixin). */
@Mixin(ClientPacketListener.class)
public abstract class ContraptionVehicleSnapMixin {
	@Inject(method = "handleMoveVehicle", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread", shift = At.Shift.AFTER),
		cancellable = true)
	private void create$ignoreContraptionSnap(ClientboundMoveVehiclePacket packet, CallbackInfo ci) {
		var player = Minecraft.getInstance().player;
		if (player != null && player.getRootVehicle() instanceof AbstractContraptionEntity)
			ci.cancel();
	}
}
