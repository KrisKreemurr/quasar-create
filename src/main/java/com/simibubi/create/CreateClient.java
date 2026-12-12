package com.simibubi.create;

import java.util.function.Supplier;

import com.simibubi.create.compat.Mods;
import com.simibubi.create.compat.jei.CreateJEIBackButton;
import com.simibubi.create.compat.jei.CreateJEIKeyBridge;
import com.simibubi.create.compat.ftb.FTBIntegration;
import com.simibubi.create.compat.pojav.PojavChecker;
import com.simibubi.create.compat.jei.category.animations.BlazeBurnerGuiRenderState;
import com.simibubi.create.compat.jei.category.animations.BlazeBurnerGuiRenderer;
import com.simibubi.create.compat.sodium.SodiumCompat;
import com.simibubi.create.content.contraptions.glue.SuperGlueSelectionHandler;
import com.simibubi.create.content.decoration.encasing.CasingConnectivity;
import com.simibubi.create.content.decoration.copycat.CopycatBlockClientExtensions;
import com.simibubi.create.content.equipment.bell.SoulPulseEffectHandler;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonRenderHandler;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonItemRenderer;
import com.simibubi.create.content.equipment.zapper.terrainzapper.WorldshaperItemRenderer;
import com.simibubi.create.content.equipment.zapper.ZapperRenderHandler;
import com.simibubi.create.content.fluids.particle.FluidParticleData;
import com.simibubi.create.content.fluids.particle.FluidStackParticle;
import com.simibubi.create.content.kinetics.base.RotationIndicatorParticle;
import com.simibubi.create.content.kinetics.simpleRelays.CogWheelBlock;
import com.simibubi.create.content.kinetics.fan.AirFlowParticle;
import com.simibubi.create.content.kinetics.steamEngine.SteamJetParticle;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelStructuralBlock;
import com.simibubi.create.content.schematics.client.ClientSchematicLoader;
import com.simibubi.create.content.schematics.client.SchematicAndQuillHandler;
import com.simibubi.create.content.schematics.client.SchematicHandler;
import com.simibubi.create.content.trains.CubeParticle;
import com.simibubi.create.content.trains.GlobalRailwayManager;
import com.simibubi.create.foundation.ClientResourceReloadListener;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsClient;
import com.simibubi.create.foundation.events.ClientEvents;
import com.simibubi.create.foundation.model.ModelSwapper;
import com.simibubi.create.foundation.model.CreateStandaloneModels;
import com.simibubi.create.foundation.particle.AirParticle;
import com.simibubi.create.foundation.ponder.CreatePonderPlugin;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import com.simibubi.create.infrastructure.assets.ExternalCreateAssets;
import com.simibubi.create.infrastructure.config.AllConfigs;
import com.simibubi.create.infrastructure.gui.OpenCreateMenuButton;

import dev.engine_room.flywheel.lib.model.baked.PartialModelEventHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.client.GraphicsPreset;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import com.simibubi.create.foundation.particle.ParticleProviderRegistrar;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;
import net.createmod.catnip.api.client.platform.ModClientHooksHelper;
import net.createmod.ponder.api.client.PonderIndex;

@Mod(value = Create.ID, dist = Dist.CLIENT)
public class CreateClient {

	static {
		Create.startupDebug("client static clinit start");
	}

	public static final ModelSwapper MODEL_SWAPPER = initClientStatic("model swapper", ModelSwapper::new);
	public static final CasingConnectivity CASING_CONNECTIVITY = initClientStatic("casing connectivity", CasingConnectivity::new);

	public static final ClientSchematicLoader SCHEMATIC_SENDER = initClientStatic("schematic sender", ClientSchematicLoader::new);
	public static final SchematicHandler SCHEMATIC_HANDLER = initClientStatic("schematic handler", SchematicHandler::new);
	public static final SchematicAndQuillHandler SCHEMATIC_AND_QUILL_HANDLER = initClientStatic("schematic and quill handler", SchematicAndQuillHandler::new);
	public static final SuperGlueSelectionHandler GLUE_HANDLER = initClientStatic("super glue handler", SuperGlueSelectionHandler::new);

	public static final ZapperRenderHandler ZAPPER_RENDER_HANDLER = initClientStatic("zapper render handler", ZapperRenderHandler::new);
	public static final PotatoCannonRenderHandler POTATO_CANNON_RENDER_HANDLER = initClientStatic("potato cannon render handler", PotatoCannonRenderHandler::new);
	public static final SoulPulseEffectHandler SOUL_PULSE_EFFECT_HANDLER = initClientStatic("soul pulse effect handler", SoulPulseEffectHandler::new);
	public static final GlobalRailwayManager RAILWAYS = initClientStatic("railway manager", GlobalRailwayManager::new);
	public static final ValueSettingsClient VALUE_SETTINGS_HANDLER = initClientStatic("value settings handler", ValueSettingsClient::new);

	public static final ClientResourceReloadListener RESOURCE_RELOAD_LISTENER = initClientStatic("resource reload listener", ClientResourceReloadListener::new);

	public CreateClient(IEventBus modEventBus) {
		Create.startupDebug("client constructor start");
		try {
			onCtorClient(modEventBus);
		} catch (Throwable t) {
			Create.startupDebug("client constructor failed", t);
			throw t;
		}
	}

	private static <T> T initClientStatic(String name, Supplier<T> supplier) {
		Create.startupDebug("client static init: " + name);
		try {
			return supplier.get();
		} catch (Throwable t) {
			Create.startupDebug("client static init failed: " + name, t);
			throw t;
		}
	}

	public static void onCtorClient(IEventBus modEventBus) {
		if (ExternalCreateAssets.isExternalEdition()) {
			ExternalCreateAssets.initialize();
			modEventBus.addListener(ExternalCreateAssets::addPackFinders);
		}
		ModClientHooksHelper.INSTANCE.registerPictureInPictureRenderer(BlazeBurnerGuiRenderState.class,
			BlazeBurnerGuiRenderer::new);
		IEventBus neoEventBus = NeoForge.EVENT_BUS;

		modEventBus.addListener(CreateClient::clientInit);
		modEventBus.addListener(CreateClient::registerBlockClientExtensions);
		modEventBus.addListener(CreateClient::registerFluidModels);
		// 26.4: particle providers are a client registry filled through RegisterEvent.
		modEventBus.addListener((net.neoforged.neoforge.registries.RegisterEvent event) -> {
			ParticleProviderRegistrar registrar = new ParticleProviderRegistrar(event);
			if (registrar.isParticleProviderRegistry())
				registerParticleFactories(registrar);
		});
		modEventBus.addListener(CreateClient::registerItemDecorations);
		// 26.4: block entity renderers are a client registry filled through RegisterEvent.
		modEventBus.addListener((net.neoforged.neoforge.registries.RegisterEvent event) -> {
			var registrar = new com.simibubi.create.foundation.render.BlockEntityRendererRegistrar(event);
			if (registrar.isBlockEntityRendererRegistry())
				AllBlockEntityRenderers.register(registrar);
			// 26.4: entity renderers likewise (see AllEntityTypes.RENDERERS).
			if (event.getRegistryKey().equals(net.minecraft.client.core.registries.ClientRegistries.ENTITY_RENDERER))
				registerEntityRenderers(event);
			AllMenuTypes.registerScreens(event); // 26.4: menu screens are a client registry
			// 26.4: map decoration renderers are a NeoForge client registry keyed by decoration type.
			event.register(net.neoforged.neoforge.client.registries.NeoForgeClientRegistries.Keys.MAP_DECORATION_RENDERER,
				AllMapDecorationTypes.STATION_MAP_DECORATION.unwrapKey().orElseThrow().identifier(),
				com.simibubi.create.foundation.map.StationMapDecorationRenderer::new);
		});
		// RegisterFeatureRenderersEvent is a game-bus event in 26.3 (not a mod-bus event)
		net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.simibubi.create.content.contraptions.render.mesh.ContraptionMeshes::register);
		net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.simibubi.create.content.trains.track.TrackCurveMeshes::onAddSectionGeometry);
		modEventBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers event) ->
			com.simibubi.create.content.equipment.armor.BacktankArmorLayer.register(event));
		modEventBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers event) ->
			com.simibubi.create.content.equipment.hats.CreateHatArmorLayer.register(event));
		modEventBus.addListener(ClientEvents::registerGuiOverlays);
		modEventBus.addListener(CreateStandaloneModels::register);
		// Flywheel's own mod bus cannot see partials created by Create in time on NeoForge 26.2.
		modEventBus.addListener(PartialModelEventHandler::onRegisterStandalone);

		AllInstanceTypes.init();
		// Partial models must exist before ModelEvent.RegisterStandalone is fired.
		AllPartialModels.init();
		AllPacketsClient.registerHandlers();

		MODEL_SWAPPER.registerListeners(modEventBus);

		ZAPPER_RENDER_HANDLER.registerListeners(neoEventBus);
		POTATO_CANNON_RENDER_HANDLER.registerListeners(neoEventBus);
		neoEventBus.addListener(OpenCreateMenuButton.OpenConfigButtonHandler::onGuiInit);

		Mods.FTBLIBRARY.executeIfInstalled(() -> () -> FTBIntegration.init(modEventBus, neoEventBus));
		Mods.SODIUM.executeIfInstalled(() -> () -> SodiumCompat.init(modEventBus, neoEventBus));
		Mods.JEI.executeIfInstalled(() -> () -> {
			CreateJEIKeyBridge.register(neoEventBus);
			CreateJEIBackButton.register(neoEventBus);
		});
		PojavChecker.init();
	}

	public static void clientInit(final FMLClientSetupEvent event) {
		//BUFFER_CACHE.registerCompartment(CachedBufferer.GENERIC_BLOCK);
		//BUFFER_CACHE.registerCompartment(CachedPartialBuffers.partial);
		//BUFFER_CACHE.registerCompartment(CachedBufferer.DIRECTIONAL_PARTIAL);
		//BUFFER_CACHE.registerCompartment(KineticBlockEntityRenderer.KINETIC_BLOCK);
		//BUFFER_CACHE.registerCompartment(WaterWheelRenderer.WATER_WHEEL);
		//BUFFER_CACHE.registerCompartment(ContraptionRenderInfo.CONTRAPTION, 20);
		//BUFFER_CACHE.registerCompartment(WorldSectionElement.DOC_WORLD_SECTION, 20);

		PonderIndex.addPlugin(new CreatePonderPlugin());

	}

	private static void registerBlockClientExtensions(
		net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
		CopycatBlockClientExtensions copycatExtensions = new CopycatBlockClientExtensions();
		event.registerBlock(copycatExtensions, AllBlocks.COPYCAT_PANEL.get(), AllBlocks.COPYCAT_STEP.get());
		// Invisible wheel parts have an air model and must not emit terrain fragments.
		event.registerBlock(new WaterWheelStructuralBlock.RenderProperties(), AllBlocks.WATER_WHEEL_STRUCTURAL.get());
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private static void registerEntityRenderers(net.neoforged.neoforge.registries.RegisterEvent event) {
		for (var entry : AllEntityTypes.RENDERERS.entrySet()) {
			com.tterrag.registrate.util.nullness.NonNullSupplier supplier = entry.getValue();
			net.minecraft.client.renderer.entity.EntityRendererProvider provider =
				context -> (net.minecraft.client.renderer.entity.EntityRenderer) ((com.tterrag.registrate.util.nullness.NonNullFunction) supplier.get()).apply(context);
			event.register((net.minecraft.resources.ResourceKey) net.minecraft.client.core.registries.ClientRegistries.ENTITY_RENDERER,
				net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entry.getKey()), () -> provider);
		}
	}

	private static void registerItemDecorations(RegisterItemDecorationsEvent event) {
		event.register(AllItems.POTATO_CANNON, PotatoCannonItemRenderer.DECORATOR);
		event.register(AllItems.WORLDSHAPER, WorldshaperItemRenderer.DECORATOR);
	}

	private static void registerFluidModels(RegisterFluidModelsEvent event) {
		registerFluidModel(event, "potion", AllFluids.POTION.getSource(), new FluidTintSource() {
			@Override
			public int color(FluidState state) {
				return 0xffffffff;
			}

			@Override
			public int colorAsStack(FluidStack stack) {
				return com.simibubi.create.content.fluids.potion.PotionFluid.tintColor(stack);
			}
		});
		registerFluidModel(event, "tea", AllFluids.TEA.getSource());
		registerFluidModel(event, "honey", AllFluids.HONEY.getSource());
		registerFluidModel(event, "chocolate", AllFluids.CHOCOLATE.getSource());
	}

	private static void registerFluidModel(RegisterFluidModelsEvent event, String name, Fluid source) {
		registerFluidModel(event, name, source, state -> 0xffffffff);
	}

	private static void registerFluidModel(RegisterFluidModelsEvent event, String name, Fluid source,
		FluidTintSource tintSource) {
		FluidModel.Unbaked model = new FluidModel.Unbaked(
			new Material(Create.asResource("fluid/" + name + "_still")),
			new Material(Create.asResource("fluid/" + name + "_flow")),
			null,
			tintSource
		);
		event.register(source, model); // 26.4: one fluid for source and flowing
	}

	private static void registerParticleFactories(ParticleProviderRegistrar event) {
		AllParticleTypes.registerFactories(event);
		registerBuiltInParticleFactories(event);
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private static void registerBuiltInParticleFactories(ParticleProviderRegistrar event) {
		event.registerSpriteSet((ParticleType) AllParticleTypes.ROTATION_INDICATOR.get(),
			RotationIndicatorParticle.Factory::new);
		event.registerSpriteSet((ParticleType) AllParticleTypes.AIR_FLOW.get(), AirFlowParticle.Factory::new);
		event.registerSpriteSet((ParticleType) AllParticleTypes.AIR.get(), AirParticle.Factory::new);
		event.registerSpriteSet((ParticleType) AllParticleTypes.STEAM_JET.get(), SteamJetParticle.Factory::new);
		event.registerSpriteSet((ParticleType) AllParticleTypes.CUBE.get(), CubeParticle.Factory::new);
		event.registerSpecial((ParticleType<FluidParticleData>) AllParticleTypes.FLUID_PARTICLE.get(),
			CreateClient::createFluidParticle);
		event.registerSpecial((ParticleType<FluidParticleData>) AllParticleTypes.BASIN_FLUID.get(),
			CreateClient::createFluidParticle);
		event.registerSpecial((ParticleType<FluidParticleData>) AllParticleTypes.FLUID_DRIP.get(),
			CreateClient::createFluidParticle);
	}

	private static FluidStackParticle createFluidParticle(FluidParticleData data,
		net.minecraft.client.multiplayer.ClientLevel world, double x, double y, double z, double vx, double vy,
		double vz, net.minecraft.util.RandomSource random) {
		return FluidStackParticle.create(data.getParticleType(), world, data.getFluid(), x, y, z, vx, vy, vz);
	}

	public static void invalidateRenderers() {
		SCHEMATIC_HANDLER.updateRenderers();
	}

	public static void checkGraphicsFanciness() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null)
			return;

		if (mc.options.graphicsPreset().get() != GraphicsPreset.FABULOUS)
			return;

		if (AllConfigs.client().ignoreFabulousWarning.get())
			return;

		mc.player.sendSystemMessage(Component.literal(
			"Some of Create's visual features will not be available while Fabulous graphics are enabled!")
			.withStyle(ChatFormatting.GOLD));
	}

}
