package com.simibubi.create.foundation.particle;

import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Quasar MC (Minecraft 26.4): particle providers are entries of a client registry keyed by the
 * particle type's id, filled through {@link RegisterEvent}. This stands in for NeoForge's removed
 * {@code RegisterParticleProvidersEvent} so Create's registration code keeps its shape.
 */
public final class ParticleProviderRegistrar {
	private final RegisterEvent event;

	public ParticleProviderRegistrar(RegisterEvent event) {
		this.event = event;
	}

	public boolean isParticleProviderRegistry() {
		return event.getRegistryKey().equals(ClientRegistries.PARTICLE_PROVIDER);
	}

	public <T extends ParticleOptions> void registerSpecial(ParticleType<T> type, ParticleProvider<T> provider) {
		event.register(ClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(type), () -> provider);
	}

	public <T extends ParticleOptions> void registerSpriteSet(ParticleType<T> type, ParticleResources.SpriteParticleRegistration<T> registration) {
		event.register(ClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(type),
			() -> ParticleResources.instantiateSpriteParticleRegistration(type, registration));
	}
}
