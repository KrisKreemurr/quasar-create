package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Quasar: seated passengers are drawn exactly on their seat of the contraption as drawn this frame. */
@Mixin(EntityRenderer.class)
public abstract class ContraptionPassengerRenderMixin {
	@ModifyReturnValue(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
		at = @At("RETURN"))
	private EntityRenderState create$seatPassenger(EntityRenderState state, Entity entity, float partialTicks) {
		if (entity.getVehicle() instanceof AbstractContraptionEntity contraption) {
			Vec3 feet = contraption.getRenderPassengerFeet(entity, partialTicks);
			if (feet != null) {
				state.x = feet.x;
				state.y = feet.y;
				state.z = feet.z;
			}
		}
		return state;
	}
}
