package redllamaaa.red_woods.client.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;

import redllamaaa.red_woods.WoodFamily;
import java.util.concurrent.CompletableFuture;

public class RedWoodsRecipeProvider extends FabricRecipeProvider {
    public RedWoodsRecipeProvider(FabricPackOutput output,
                                  CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected RecipeProvider createRecipeProvider(
            HolderLookup.Provider registries,
            BootstrapContext<Recipe<?>> recipeOutput,
            BootstrapContext<Advancement> advancementOutput) {
        return new RecipeProvider(recipeOutput, advancementOutput) {
            @Override
            public void buildRecipes() {
                for (WoodFamily f : WoodFamily.all()) {
                    shapeless(RecipeCategory.BUILDING_BLOCKS, f.planks, 4)
                            .requires(f.log)
                            .unlockedBy("has_" + f.name + "_log", has(f.log))
                            .save(output);

                    shaped(RecipeCategory.BUILDING_BLOCKS, f.stairs, 4)
                            .pattern("#  ")
                            .pattern("## ")
                            .pattern("###")
                            .define('#', f.planks)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shaped(RecipeCategory.BUILDING_BLOCKS, f.slab, 6)
                            .pattern("###")
                            .define('#', f.planks)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shaped(RecipeCategory.BUILDING_BLOCKS, f.wood, 3)
                            .pattern("##").pattern("##")
                            .define('#', f.log)
                            .unlockedBy("has_" + f.name + "_log", has(f.log))
                            .save(output);

                    shaped(RecipeCategory.BUILDING_BLOCKS, f.strippedWood, 3)
                            .pattern("##").pattern("##")
                            .define('#', f.strippedLog)
                            .unlockedBy("has_stripped_" + f.name + "_log", has(f.strippedLog))
                            .save(output);

                    shaped(RecipeCategory.BUILDING_BLOCKS, f.fence, 3)
                            .pattern("#S#").pattern("#S#")
                            .define('#', f.planks).define('S', Items.STICK)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shaped(RecipeCategory.REDSTONE, f.fenceGate, 1)
                            .pattern("S#S").pattern("S#S")
                            .define('#', f.planks).define('S', Items.STICK)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shaped(RecipeCategory.REDSTONE, f.door, 3)
                            .pattern("##").pattern("##").pattern("##")
                            .define('#', f.planks)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shaped(RecipeCategory.REDSTONE, f.trapdoor, 2)
                            .pattern("###").pattern("###")
                            .define('#', f.planks)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shaped(RecipeCategory.REDSTONE, f.pressurePlate, 1)
                            .pattern("##")
                            .define('#', f.planks)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shapeless(RecipeCategory.REDSTONE, f.button, 1)
                            .requires(f.planks)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shaped(RecipeCategory.DECORATIONS, f.signItem, 3)
                            .pattern("###")
                            .pattern("###")
                            .pattern(" S ")
                            .define('#', f.planks)
                            .define('S', Items.STICK)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shaped(RecipeCategory.DECORATIONS, f.hangingSignItem, 6)
                            .pattern("C C")
                            .pattern("###")
                            .pattern("###")
                            .define('C', Items.IRON_CHAIN)
                            .define('#', f.strippedLog)
                            .unlockedBy("has_stripped_" + f.name + "_log", has(f.strippedLog))
                            .save(output);

                    shaped(RecipeCategory.DECORATIONS, f.shelf, 6)
                            .pattern("###")
                            .pattern("   ")
                            .pattern("###")
                            .define('#', f.strippedLog)
                            .unlockedBy("has_stripped_" + f.name + "_log", has(f.strippedLog))
                            .save(output);

                    shaped(RecipeCategory.MISC, f.boatItem)
                            .pattern("# #")
                            .pattern("###")
                            .define('#', f.planks)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shapeless(RecipeCategory.MISC, f.chestBoatItem)
                            .requires(Items.CHEST)
                            .requires(f.boatItem)
                            .unlockedBy("has_" + f.name + "_boat", has(f.boatItem))
                            .save(output);

                }
            }
        };
    }

    @Override
    public String getName() {
        return "RedWoodsRecipeProvider";
    }
}
