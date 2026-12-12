package com.simibubi.create;

import java.util.List;
import java.util.function.Function;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.decoration.palettes.AllPaletteStoneTypes;
import com.simibubi.create.content.fluids.CreateFlowingFluid;
import com.simibubi.create.content.fluids.VirtualFluid;
import com.simibubi.create.content.fluids.potion.PotionFluid;
import com.simibubi.create.foundation.fluid.CreateFluidEntry;

import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Create's fluids.
 *
 * <p>Quasar MC (Minecraft 26.4): registered directly instead of through Registrate's fluid
 * builders, which are built on NeoForge's FluidType (gone in 26.4). Each fluid is one
 * {@link Fluid} with source and flowing states; ids stay {@code create:<name>} (fluid and block)
 * and {@code create:<name>_bucket}. Textures and tints are registered on the client by
 * {@code AllFluidsClient}; models, lang and tags come from the same ids as before.
 */
public class AllFluids {
	private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, Create.ID);
	private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Create.ID);
	private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Create.ID);

	public static final CreateFluidEntry<PotionFluid> POTION = virtual("potion", PotionFluid::new);
	public static final CreateFluidEntry<VirtualFluid> TEA = virtual("tea", VirtualFluid::new);
	public static final CreateFluidEntry<CreateFlowingFluid> HONEY = placeable("honey", MapColor.TERRACOTTA_YELLOW);
	public static final CreateFluidEntry<CreateFlowingFluid> CHOCOLATE = placeable("chocolate", MapColor.TERRACOTTA_BROWN);

	private static <F extends Fluid> CreateFluidEntry<F> virtual(String name, Function<Fluid.Properties, F> factory) {
		DeferredHolder<Fluid, F> fluid = FLUIDS.register(name, () -> factory.apply(Fluid.Properties.of()));
		return new CreateFluidEntry<>(fluid, null, null);
	}

	@SuppressWarnings("unchecked")
	private static CreateFluidEntry<CreateFlowingFluid> placeable(String name, MapColor mapColor) {
		ResourceKey<Item> bucketKey = ResourceKey.create(Registries.ITEM, Create.asResource(name + "_bucket"));
		DeferredBlock<LiquidBlock>[] block = new DeferredBlock[1];
		DeferredHolder<Fluid, CreateFlowingFluid> fluid = FLUIDS.register(name, () -> new CreateFlowingFluid(
			Fluid.Properties.of()
				.bucketItem(bucketKey)
				.explosionResistance(100f),
			block[0], 2, 25, 3));
		block[0] = BLOCKS.registerBlock(name, p -> new LiquidBlock(fluid.get(), p), () -> BlockBehaviour.Properties.of()
			.mapColor(mapColor)
			.replaceable()
			.noCollision()
			.strength(100.0F)
			.pushReaction(PushReaction.DESTROY)
			.noLootTable()
			.liquid()
			.noSound());
		DeferredItem<BucketItem> bucket = ITEMS.registerItem(name + "_bucket", p -> new BucketItem(fluid.get(), p), () -> new Item.Properties()
			.craftRemainder(Items.BUCKET)
			.stacksTo(1)
			.dispensed(DispenseBehaviorIds.FILLED_BUCKET));
		return new CreateFluidEntry<>(fluid, block[0], bucket);
	}

	/** Bucket items for the creative tab (they are no Registrate entries any more). */
	public static List<Item> bucketItems() {
		return List.of(HONEY.getBucket().orElseThrow(), CHOCOLATE.getBucket().orElseThrow());
	}

	public static void register(IEventBus modEventBus) {
		FLUIDS.register(modEventBus);
		BLOCKS.register(modEventBus);
		ITEMS.register(modEventBus);
	}

	public static void registerFluidInteractions() {
		FluidInteractionRegistry.addInteraction(Fluids.LAVA, new InteractionInformation(
			HONEY.get(),
			fluidState -> fluidState.isSource() ? Blocks.OBSIDIAN.defaultBlockState()
				: AllPaletteStoneTypes.LIMESTONE.getBaseBlock().get().defaultBlockState()
		));
		FluidInteractionRegistry.addInteraction(Fluids.LAVA, new InteractionInformation(
			CHOCOLATE.get(),
			fluidState -> fluidState.isSource() ? Blocks.OBSIDIAN.defaultBlockState()
				: AllPaletteStoneTypes.SCORIA.getBaseBlock().get().defaultBlockState()
		));
	}

	@Nullable
	public static BlockState getLavaInteraction(FluidState fluidState) {
		Fluid fluid = fluidState.getType();
		if (fluid == HONEY.get())
			return AllPaletteStoneTypes.LIMESTONE.getBaseBlock()
				.get()
				.defaultBlockState();
		if (fluid == CHOCOLATE.get())
			return AllPaletteStoneTypes.SCORIA.getBaseBlock()
				.get()
				.defaultBlockState();
		return null;
	}
}
