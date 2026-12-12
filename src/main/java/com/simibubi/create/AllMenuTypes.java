package com.simibubi.create;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

import com.simibubi.create.content.equipment.blueprint.BlueprintMenu;
import com.simibubi.create.content.equipment.blueprint.BlueprintScreen;
import com.simibubi.create.content.equipment.toolbox.ToolboxMenu;
import com.simibubi.create.content.equipment.toolbox.ToolboxScreen;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSetItemMenu;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSetItemScreen;
import com.simibubi.create.content.logistics.filter.AttributeFilterMenu;
import com.simibubi.create.content.logistics.filter.AttributeFilterScreen;
import com.simibubi.create.content.logistics.filter.FilterMenu;
import com.simibubi.create.content.logistics.filter.FilterScreen;
import com.simibubi.create.content.logistics.filter.PackageFilterMenu;
import com.simibubi.create.content.logistics.filter.PackageFilterScreen;
import com.simibubi.create.content.logistics.packagePort.PackagePortMenu;
import com.simibubi.create.content.logistics.packagePort.PackagePortScreen;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterMenu;
import com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterScreen;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperCategoryMenu;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperCategoryScreen;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestMenu;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerMenu;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerScreen;
import com.simibubi.create.content.schematics.cannon.SchematicannonMenu;
import com.simibubi.create.content.schematics.cannon.SchematicannonScreen;
import com.simibubi.create.content.schematics.table.SchematicTableMenu;
import com.simibubi.create.content.schematics.table.SchematicTableScreen;
import com.simibubi.create.content.trains.schedule.ScheduleMenu;
import com.simibubi.create.content.trains.schedule.ScheduleScreen;
import com.tterrag.registrate.builders.MenuBuilder.ForgeMenuFactory;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class AllMenuTypes {

	private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Create.ID);
	private static final Map<DeferredHolder<MenuType<?>, ? extends MenuType<?>>, String> SCREENS = new LinkedHashMap<>();


	public static final DeferredHolder<MenuType<?>, MenuType<SchematicTableMenu>> SCHEMATIC_TABLE =
		register("schematic_table", SchematicTableMenu::new, "com.simibubi.create.content.schematics.table.SchematicTableScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<SchematicannonMenu>> SCHEMATICANNON =
		register("schematicannon", SchematicannonMenu::new, "com.simibubi.create.content.schematics.cannon.SchematicannonScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<FilterMenu>> FILTER =
		register("filter", FilterMenu::new, "com.simibubi.create.content.logistics.filter.FilterScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<AttributeFilterMenu>> ATTRIBUTE_FILTER =
		register("attribute_filter", AttributeFilterMenu::new, "com.simibubi.create.content.logistics.filter.AttributeFilterScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<PackageFilterMenu>> PACKAGE_FILTER =
		register("package_filter", PackageFilterMenu::new, "com.simibubi.create.content.logistics.filter.PackageFilterScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<BlueprintMenu>> CRAFTING_BLUEPRINT =
		register("crafting_blueprint", BlueprintMenu::new, "com.simibubi.create.content.equipment.blueprint.BlueprintScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<LinkedControllerMenu>> LINKED_CONTROLLER =
		register("linked_controller", LinkedControllerMenu::new, "com.simibubi.create.content.redstone.link.controller.LinkedControllerScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<ToolboxMenu>> TOOLBOX =
		register("toolbox", ToolboxMenu::new, "com.simibubi.create.content.equipment.toolbox.ToolboxScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<ScheduleMenu>> SCHEDULE =
		register("schedule", ScheduleMenu::new, "com.simibubi.create.content.trains.schedule.ScheduleScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<StockKeeperCategoryMenu>> STOCK_KEEPER_CATEGORY =
		register("stock_keeper_category", StockKeeperCategoryMenu::new, "com.simibubi.create.content.logistics.stockTicker.StockKeeperCategoryScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<StockKeeperRequestMenu>> STOCK_KEEPER_REQUEST =
		register("stock_keeper_request", StockKeeperRequestMenu::new, "com.simibubi.create.content.logistics.stockTicker.StockKeeperRequestScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<PackagePortMenu>> PACKAGE_PORT =
		register("package_port", PackagePortMenu::new, "com.simibubi.create.content.logistics.packagePort.PackagePortScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<RedstoneRequesterMenu>> REDSTONE_REQUESTER =
		register("redstone_requester", RedstoneRequesterMenu::new, "com.simibubi.create.content.logistics.redstoneRequester.RedstoneRequesterScreen");

	public static final DeferredHolder<MenuType<?>, MenuType<FactoryPanelSetItemMenu>> FACTORY_PANEL_SET_ITEM =
		register("factory_panel_set_item", FactoryPanelSetItemMenu::new, "com.simibubi.create.content.logistics.factoryBoard.FactoryPanelSetItemScreen");

	/**
	 * Quasar MC (26.4): registered directly instead of through Registrate, whose MenuBuilder registers
	 * screens with NeoForge's removed RegisterMenuScreensEvent. Screens are entries of the client
	 * {@code MENU_SCREEN} registry, registered from {@link #registerScreens} (client only).
	 */

	@SuppressWarnings("unchecked")
	private static <C extends AbstractContainerMenu> DeferredHolder<MenuType<?>, MenuType<C>> register(
		String name, ForgeMenuFactory<C> factory, String screenClassName) {
		MenuType<C>[] self = new MenuType[1];
		DeferredHolder<MenuType<?>, MenuType<C>> holder = MENUS.register(name, () -> {
			MenuType<C> type = IMenuTypeExtension.create((windowId, inventory, buffer) -> factory.create(self[0], windowId, inventory, buffer));
			self[0] = type;
			return type;
		});
		SCREENS.put(holder, screenClassName);
		return holder;
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static void registerScreens(RegisterEvent event) {
		if (!event.getRegistryKey().equals(ClientRegistries.MENU_SCREEN))
			return;
		SCREENS.forEach((holder, screenClassName) -> {
			MenuScreens.ScreenConstructor constructor = (menu, inventory, title) -> {
				try {
					Class<?> screenClass = Class.forName(screenClassName);
					return (Screen & MenuAccess) screenClass.getConstructor(menu.getClass(), Inventory.class, Component.class)
						.newInstance(menu, inventory, title);
				} catch (ReflectiveOperationException e) {
					throw new IllegalStateException("Could not open Create menu screen " + screenClassName, e);
				}
			};
			event.register((ResourceKey) ClientRegistries.MENU_SCREEN, holder.getId(), () -> constructor);
		});
	}

	public static void register(IEventBus modEventBus) {
		MENUS.register(modEventBus);
	}

}
