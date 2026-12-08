package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;

import net.minecraft.network.protocol.game.ServerboundMoveVehiclePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

/**
 * Quasar: contraptions (trains) move themselves on both sides; the client marks them as its own so vanilla's
 * position packets don't fight Create's movement. That also makes the client send "I moved my vehicle" packets,
 * which the server answered with "expected to be controlling vehicle ... Resetting vehicle position" and a
 * position snap back to the client 20 times a second — the shake while seated. Ignore them for contraptions.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ContraptionVehicleMoveMixin {
	@Shadow
	public ServerPlayer player;

	@Inject(method = "handleMoveVehicle", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread", shift = At.Shift.AFTER),
		cancellable = true)
	private void create$ignoreContraptionVehicleMoves(ServerboundMoveVehiclePacket packet, CallbackInfo ci) {
		if (player.getRootVehicle() instanceof AbstractContraptionEntity)
			ci.cancel();
	}
}
