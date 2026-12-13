package net.createmod.ponder.impl.client.tooltip;

import net.createmod.ponder.api.client.HoveredItemProvider;
import net.createmod.catnip.impl.client.mixin.MinecraftAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

enum ContainerScreenHoveredItemProvider implements HoveredItemProvider {
	INSTANCE;

	@Override
	public Item determineHoveredItem() {
		if (!(((MinecraftAccessor) Minecraft.getInstance()).catnip$getGui().screen() instanceof AbstractContainerScreen<?> screen))
			return Items.AIR;

		// Quasar MC (26.4): the hoveredSlot field is gone; vanilla exposes the slot under the mouse publicly
		Slot slot = screen.getRawHoveredSlot();
		return slot == null ? Items.AIR : slot.getItem().getItem();
	}

	public static void init() {
	    HoveredItemProvider.register(INSTANCE);
	}
}
