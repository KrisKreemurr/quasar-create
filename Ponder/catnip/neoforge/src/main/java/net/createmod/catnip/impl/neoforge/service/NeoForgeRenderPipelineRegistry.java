package net.createmod.catnip.impl.neoforge.service;

import com.mojang.blaze3d.pipeline.RenderPipeline;

import net.createmod.catnip.api.client.render.RenderPipelineRegistry;

import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/// 26.4: registration only asks for precompilation (and needs the render pass layouts a
/// pipeline will be used in); an unregistered pipeline compiles the first time it is used,
/// against the subpass it is drawn in. Catnip's pipelines are drawn in GUI, world and
/// ghost-block passes, so they are left to compile on first use.
public final class NeoForgeRenderPipelineRegistry implements RenderPipelineRegistry {
	@Override
	public void register(RenderPipeline pipeline) {
	}

	public static void registerEvent(RegisterRenderPipelinesEvent event) {
	}
}
