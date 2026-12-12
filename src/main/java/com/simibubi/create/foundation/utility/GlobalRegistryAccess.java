package com.simibubi.create.foundation.utility;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;

import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class GlobalRegistryAccess {
	private static Supplier<@Nullable RegistryAccess> supplier;

	static {
		CatnipServices.PLATFORM.executeOnClientOnly(() -> () -> supplier = () -> {
			ClientPacketListener packetListener = Minecraft.getInstance().getConnection();
			if (packetListener == null) {
				return null;
			}
			return packetListener.registryAccess();
		});

		if (supplier == null) {
			supplier = () -> {
				MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
				if (server == null) {
					return null;
				}
				return server.registryAccess();
			};
		}
	}

	@Nullable
	public static RegistryAccess get() {
		return supplier.get();
	}

	public static RegistryAccess getOrThrow() {
		RegistryAccess registryAccess = get();
		if (registryAccess == null) {
			throw new IllegalStateException("Could not get RegistryAccess");
		}
		return registryAccess;
	}

	/**
	 * 26.4: buffers and value inputs carry a {@code HolderGetter.Provider}; Create's NBT readers and
	 * writers take a full {@code HolderLookup.Provider}. Use the given one when it is full, else the
	 * global access.
	 */
	public static net.minecraft.core.HolderLookup.Provider lookup(net.minecraft.core.HolderGetter.Provider registries) {
		return registries instanceof net.minecraft.core.HolderLookup.Provider full ? full : get();
	}
}
