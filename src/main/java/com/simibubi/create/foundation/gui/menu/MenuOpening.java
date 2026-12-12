package com.simibubi.create.foundation.gui.menu;

import java.util.OptionalInt;
import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Quasar MC (Minecraft 26.4): NeoForge dropped {@code Player.openMenu(provider, extraDataWriter)};
 * a provider now writes the client-side data itself ({@code writeClientSideData}). This keeps
 * Create's call sites as they were by wrapping the provider.
 */
public final class MenuOpening {
	private MenuOpening() {}

	public static OptionalInt open(Player player, MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extraData) {
		return player.openMenu(new WithData(provider, extraData));
	}

	public static OptionalInt open(Player player, MenuProvider provider, BlockPos pos) {
		return open(player, provider, buf -> buf.writeBlockPos(pos));
	}

	private record WithData(MenuProvider provider, Consumer<RegistryFriendlyByteBuf> extraData) implements MenuProvider {
		@Override
		public Component getDisplayName() {
			return provider.getDisplayName();
		}

		@Override
		public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
			return provider.createMenu(containerId, inventory, player);
		}

		@Override
		public boolean shouldTriggerClientSideContainerClosingOnOpen() {
			return provider.shouldTriggerClientSideContainerClosingOnOpen();
		}

		@Override
		public void writeClientSideData(ServerPlayer player, AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
			provider.writeClientSideData(player, menu, buffer);
			extraData.accept(buffer);
		}
	}
}
