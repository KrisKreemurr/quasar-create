package com.simibubi.create.foundation.mixin.accessor;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.mojang.renderpearl.api.buffers.GpuBufferSlice;

import net.minecraft.client.renderer.rendertype.RenderType;

@Mixin(RenderType.class)
public interface RenderTypeAccessor {
	@Invoker("writeDynamicTransforms")
	GpuBufferSlice create$writeDynamicTransforms(Matrix4f modelView);
}
