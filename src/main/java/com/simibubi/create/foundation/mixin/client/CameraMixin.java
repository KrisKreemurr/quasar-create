package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.trains.CameraDistanceModifier;

import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	private Entity entity;
	@Shadow
	private float eyeHeight;
	@Shadow
	private float eyeHeightOld;

	@Shadow
	protected abstract void setPosition(Vec3 position);

	@ModifyArg(
			method = "alignWithEntity(F)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(F)F"),
			index = 0
	)
	private float create$modifyCameraOffset(float originalValue) {
		return originalValue * CameraDistanceModifier.getMultiplier();
	}

	// Quasar: riding a train/contraption, the camera sits on the seat as the contraption is drawn this frame
	// (vanilla does the same for its new minecarts). Runs before the third-person offset is applied.
	@Inject(method = "alignWithEntity(F)V", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/Camera;setPosition(DDD)V", shift = At.Shift.AFTER), require = 0)
	private void create$seatCameraXYZ(float partialTicks, CallbackInfo ci) {
		create$seatCamera(partialTicks);
	}

	@Inject(method = "alignWithEntity(F)V", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/Camera;setPosition(Lnet/minecraft/world/phys/Vec3;)V", shift = At.Shift.AFTER),
		require = 0)
	private void create$seatCameraVec(float partialTicks, CallbackInfo ci) {
		create$seatCamera(partialTicks);
	}

	private void create$seatCamera(float partialTicks) {
		if (entity == null || !(entity.getVehicle() instanceof AbstractContraptionEntity contraption))
			return;
		Vec3 feet = contraption.getRenderPassengerFeet(entity, partialTicks);
		if (feet != null)
			setPosition(feet.add(0, Mth.lerp(partialTicks, eyeHeightOld, eyeHeight), 0));
	}
}
