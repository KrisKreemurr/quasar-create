package com.simibubi.create.content.fluids.potion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.simibubi.create.Create;
import com.simibubi.create.content.fluids.potion.PotionFluid.BottleType;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe.Builder;

import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class PotionMixingRecipes {

	public static final List<Item> SUPPORTED_CONTAINERS =
		List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);

	private static List<RecipeHolder<MixingRecipe>> RECIPES;
	private static Map<Item, List<MixingRecipe>> SORTED;

	private static boolean alreadyGenerated = false;
	private static boolean alreadySorted = false;

	public static List<RecipeHolder<MixingRecipe>> createRecipes(Level level) {
		if (!alreadyGenerated) {
			RECIPES = createRecipesImpl(level);
			alreadyGenerated = true;
		}

		return RECIPES;
	}

	public static Map<Item, List<MixingRecipe>> sortRecipesByItem(Level level) {
		if (!alreadySorted) {
			SORTED = sortRecipesByItem(createRecipes(level));
			alreadySorted = true;
		}

		return SORTED;
	}

	private static List<RecipeHolder<MixingRecipe>> createRecipesImpl(Level level) {
		// Quasar MC TODO: 26.3 made brewing data-driven (BrewingRecipe in the recipe manager; PotionBrewing,
		// Level#potionBrewing and NeoForge's brewing API are gone). Potion mixing in the mechanical mixer is
		// disabled until it's rebuilt on top of the new BrewingRecipe/PotionIngredient types.
		return new ArrayList<>();
	}

	private static RecipeHolder<MixingRecipe> createRecipe(String id, Ingredient ingredient, FluidStack fromFluid,
		FluidStack toFluid) {
		Identifier recipeId = Create.asResource(id);
		MixingRecipe recipe = new Builder<>(MixingRecipe::new, recipeId)
			.require(ingredient)
			.require(new SizedFluidIngredient(DataComponentFluidIngredient.of(false, fromFluid), fromFluid.getAmount()))
			.output(toFluid)
			.requiresHeat(HeatCondition.HEATED)
			.build();

		return new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, recipeId), recipe);
	}

	private static Map<Item, List<MixingRecipe>> sortRecipesByItem(List<RecipeHolder<MixingRecipe>> all) {
		Map<Item, List<MixingRecipe>> byItem = new HashMap<>();
		Set<Item> processedItems = new HashSet<>();
		for (RecipeHolder<MixingRecipe> recipe : all) {
			for (Ingredient ingredient : recipe.value()
				.getIngredients()) {
				ingredient.items()
					.forEach(holder -> {
						Item item = holder.value();
						if (processedItems.add(item))
							byItem.computeIfAbsent(item, $ -> new ArrayList<>())
								.add(recipe.value());
					});
			}
			processedItems.clear();
		}
		return byItem;
	}

}
