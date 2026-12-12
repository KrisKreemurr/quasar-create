package net.createmod.catnip.impl.neoforge.service;

import java.util.ArrayList;
import java.util.List;

import net.createmod.catnip.api.client.gui.HudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.HudLayer;

public final class NeoforgeHudElements implements HudElements {
	private static final List<Registration> registrations = new ArrayList<>();

	@Override
	public synchronized void register(Identifier id, Element element) {
		// 26.4: HUD layers get no DeltaTracker; hand elements the game's own.
		registrations.add(new Registration(id, graphics -> element.render(graphics, Minecraft.getInstance().getDeltaTracker())));
	}

	public static void registerEvent(RegisterHudLayersEvent event) {
		registrations.forEach(registration -> event.registerAboveAll(registration.id, registration.layer));
	}

	private record Registration(Identifier id, HudLayer layer) {}
}
