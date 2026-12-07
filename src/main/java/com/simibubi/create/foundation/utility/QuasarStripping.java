package com.simibubi.create.foundation.utility;

import java.util.HashMap;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.DataMapHooks;

/**
 * Quasar MC: Minecraft 26.3 moved axe stripping/scraping/wax-off into data-driven "block transformers"
 * (no more AxeItem.getAxeStrippingState / ItemAbilities.AXE_*). Create needs the mappings without a
 * world position (saw item processing, JEI), so:
 * - stripping: every block "&lt;ns&gt;:X" with a "&lt;ns&gt;:stripped_X" twin (logs, wood, stems, hyphae, bamboo block)
 * - scraping/wax-off: NeoForge's oxidizable/waxable data maps (DataMapHooks)
 */
public final class QuasarStripping {
	private static Map<Block, Block> strippables;

	private QuasarStripping() {}

	private static Map<Block, Block> strippables() {
		if (strippables == null) {
			Map<Block, Block> map = new HashMap<>();
			for (Block block : BuiltInRegistries.BLOCK) {
				Identifier id = BuiltInRegistries.BLOCK.getKey(block);
				if (id.getPath().startsWith("stripped_"))
					continue;
				Identifier stripped = Identifier.fromNamespaceAndPath(id.getNamespace(), "stripped_" + id.getPath());
				BuiltInRegistries.BLOCK.getOptional(stripped).ifPresent(s -> map.put(block, s));
			}
			strippables = map;
		}
		return strippables;
	}

	@Nullable
	public static BlockState getStrippedState(BlockState state) {
		Block stripped = strippables().get(state.getBlock());
		return stripped == null ? null : stripped.withPropertiesOf(state);
	}

	/** Previous oxidation stage (what an axe "scrape" did), or null. */
	@Nullable
	public static BlockState getScrapedState(BlockState state) {
		Block previous = DataMapHooks.getPreviousOxidizedStage(state.getBlock());
		return previous == null ? null : previous.withPropertiesOf(state);
	}

	/** Unwaxed variant (what an axe "wax off" did), or null. */
	@Nullable
	public static BlockState getUnwaxedState(BlockState state) {
		Block unwaxed = DataMapHooks.getBlockUnwaxed(state.getBlock());
		return unwaxed == null ? null : unwaxed.withPropertiesOf(state);
	}
}
