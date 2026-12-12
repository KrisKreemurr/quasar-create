package com.simibubi.create.foundation.render;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Quasar MC (Minecraft 26.4): block entity renderers are entries of a client registry keyed by
 * the block entity type's id, filled through {@link RegisterEvent}; this replaces NeoForge's
 * removed {@code EntityRenderersEvent.RegisterRenderers} for Create's registration list.
 */
public final class BlockEntityRendererRegistrar {
	private final RegisterEvent event;

	public BlockEntityRendererRegistrar(RegisterEvent event) {
		this.event = event;
	}

	public boolean isBlockEntityRendererRegistry() {
		return event.getRegistryKey().equals(ClientRegistries.BLOCK_ENTITY_RENDERER);
	}

	public <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(
		BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
		event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), () -> provider);
	}
}
