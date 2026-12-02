package redllamaaa.red_woods.client.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

import redllamaaa.red_woods.*;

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
                addVariantRecipes();
                addHydrangeaDyeRecipes();
                addOrangeMossRecipes();
                var raw = Ingredient.of(ModFoods.RAW_BIRD);
                var unlock = has(ModFoods.RAW_BIRD);
                SimpleCookingRecipeBuilder.smelting(raw, RecipeCategory.FOOD, CookingBookCategory.FOOD, ModFoods.COOKED_BIRD, 0.35F, 200)
                        .unlockedBy("has_raw_bird", unlock).save(output, "cooked_bird");
                SimpleCookingRecipeBuilder.smoking(raw, RecipeCategory.FOOD, ModFoods.COOKED_BIRD, 0.35F, 100)
                        .unlockedBy("has_raw_bird", unlock).save(output, "cooked_bird_from_smoking");
                SimpleCookingRecipeBuilder.campfireCooking(raw, RecipeCategory.FOOD, ModFoods.COOKED_BIRD, 0.35F, 600)
                        .unlockedBy("has_raw_bird", unlock).save(output, "cooked_bird_from_campfire_cooking");
                addChestVariantVanillaRecipes();
                for (WoodFamily f : WoodFamily.all()) {
                    shaped(RecipeCategory.MISC, f.chest)
                            .pattern("###")
                            .pattern("# #")
                            .pattern("###")
                            .define('#', f.planks)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shaped(RecipeCategory.MISC, f.barrel)
                            .pattern("#S#")
                            .pattern("# #")
                            .pattern("#S#")
                            .define('#', f.planks)
                            .define('S', f.slab)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shapeless(RecipeCategory.BUILDING_BLOCKS, f.planks, 4)
                            .requires(Ingredient.of(f.log, f.strippedLog))
                            .unlockedBy("has_" + f.name + "_log", has(f.log))
                            .unlockedBy("has_stripped_" + f.name + "_log", has(f.strippedLog))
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

                    shaped(RecipeCategory.MISC, f.boatItem)
                            .pattern("# #")
                            .pattern("###")
                            .define('#', f.planks)
                            .unlockedBy("has_" + f.name + "_planks", has(f.planks))
                            .save(output);

                    shapeless(RecipeCategory.MISC, f.chestBoatItem)
                            .requires(ModChests.CHEST_VARIANTS)
                            .requires(f.boatItem)
                            .unlockedBy("has_chest_variant", has(ModChests.CHEST_VARIANTS))
                            .unlockedBy("has_" + f.name + "_boat", has(f.boatItem))
                            .save(output);

                }
                for (ModBookshelves.Variant bookshelf : ModBookshelves.all()) {
                    shaped(RecipeCategory.DECORATIONS, bookshelf.block(), 1)
                            .pattern("###").pattern("BBB").pattern("###")
                            .define('#', bookshelf.planks())
                            .define('B', Items.BOOK)
                            .unlockedBy("has_book", has(Items.BOOK))
                            .unlockedBy("has_" + bookshelf.name() + "_planks", has(bookshelf.planks()))
                            .save(output);
                    shaped(RecipeCategory.DECORATIONS, bookshelf.chiseledBlock(), 1)
                            .pattern("###").pattern("SSS").pattern("###")
                            .define('#', bookshelf.planks())
                            .define('S', bookshelf.slab())
                            .unlockedBy("has_" + bookshelf.name() + "_planks", has(bookshelf.planks()))
                            .unlockedBy("has_" + bookshelf.name() + "_slab", has(bookshelf.slab()))
                            .save(output);
                }
                for (ModLecterns.Variant lectern : ModLecterns.all()) {
                    shaped(RecipeCategory.REDSTONE, lectern.block())
                            .pattern("SSS").pattern(" B ").pattern(" S ")
                            .define('S', lectern.slab())
                            .define('B', lectern.bookshelf())
                            .unlockedBy("has_" + lectern.name() + "_bookshelf", has(lectern.bookshelf()))
                            .unlockedBy("has_" + lectern.name() + "_slab", has(lectern.slab()))
                            .save(output);
                }
                for (ModBeehives.Variant beehive : ModBeehives.all()) {
                    shaped(RecipeCategory.BUILDING_BLOCKS, beehive.block())
                            .pattern("PPP").pattern("HHH").pattern("PPP")
                            .define('P', beehive.planks())
                            .define('H', Items.HONEYCOMB)
                            .unlockedBy("has_" + beehive.name() + "_planks", has(beehive.planks()))
                            .unlockedBy("has_honeycomb", has(Items.HONEYCOMB))
                            .save(output);
                }
                shaped(RecipeCategory.DECORATIONS, ModWoods.WILLOW_SHELF, 6)
                        .pattern("###").pattern("   ").pattern("###")
                        .define('#', ModWoods.WILLOW.strippedLog)
                        .unlockedBy("has_stripped_willow_log", has(ModWoods.WILLOW.strippedLog))
                        .save(output);
                for (ModChests.ChestVariant chest : ModChests.standalone()) {
                    shaped(RecipeCategory.MISC, chest.block())
                            .pattern("###")
                            .pattern("# #")
                            .pattern("###")
                            .define('#', chest.material())
                            .unlockedBy("has_" + chest.name() + "_planks", has(chest.material()))
                            .save(output);
                }
                for (ModBarrels.BarrelVariant barrel : ModBarrels.standalone()) {
                    shaped(RecipeCategory.MISC, barrel.block())
                            .pattern("#S#")
                            .pattern("# #")
                            .pattern("#S#")
                            .define('#', barrel.material())
                            .define('S', BuiltInRegistries.BLOCK.getValue(
                                    Identifier.withDefaultNamespace(barrel.name() + "_slab")))
                            .unlockedBy("has_" + barrel.name() + "_planks", has(barrel.material()))
                            .save(output);
                }
                shapeless(RecipeCategory.MISC, Items.BARREL)
                        .requires(ModBarrels.BARREL_VARIANTS)
                        .unlockedBy("has_barrel_variant", has(ModBarrels.BARREL_VARIANTS))
                        .save(output, ResourceKey.create(Registries.RECIPE, Red_woods.id("barrel_variant_to_barrel")));
                shapeless(RecipeCategory.MISC, Items.CHEST)
                        .requires(ModChests.CHEST_VARIANTS)
                        .unlockedBy("has_chest_variant", has(ModChests.CHEST_VARIANTS))
                        .save(output, ResourceKey.create(Registries.RECIPE, Red_woods.id("chest_variant_to_chest")));
                shapeless(RecipeCategory.DECORATIONS, Items.BOOKSHELF)
                        .requires(ModBookshelves.BOOKSHELF_VARIANTS)
                        .unlockedBy("has_bookshelf_variant", has(ModBookshelves.BOOKSHELF_VARIANTS))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Red_woods.id("bookshelf_variant_to_bookshelf")));
                shapeless(RecipeCategory.DECORATIONS, Items.CHISELED_BOOKSHELF)
                        .requires(ModBookshelves.CHISELED_BOOKSHELF_VARIANTS)
                        .unlockedBy("has_chiseled_bookshelf_variant", has(ModBookshelves.CHISELED_BOOKSHELF_VARIANTS))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Red_woods.id("chiseled_bookshelf_variant_to_chiseled_bookshelf")));
                shapeless(RecipeCategory.REDSTONE, Items.LECTERN)
                        .requires(ModLecterns.LECTERN_VARIANTS)
                        .unlockedBy("has_lectern_variant", has(ModLecterns.LECTERN_VARIANTS))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Red_woods.id("lectern_variant_to_lectern")));
                shapeless(RecipeCategory.BUILDING_BLOCKS, Items.BEEHIVE)
                        .requires(ModBeehives.BEEHIVE_VARIANTS)
                        .unlockedBy("has_beehive_variant", has(ModBeehives.BEEHIVE_VARIANTS))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Red_woods.id("beehive_variant_to_beehive")));
                for (ModBlocks.Variant variant : ModBlocks.buttonVariants()) {
                    shapeless(RecipeCategory.REDSTONE, variant.block(), 1)
                            .requires(variant.material())
                            .unlockedBy("has_" + variant.unlockName(), has(variant.material()))
                            .save(output);
                    stonecut(RecipeCategory.REDSTONE, variant.block(), variant.material(), 1);
                }
                for (ModBlocks.Variant variant : ModBlocks.pressurePlateVariants()) {
                    shaped(RecipeCategory.REDSTONE, variant.block(), 1)
                            .pattern("##")
                            .define('#', variant.material())
                            .unlockedBy("has_" + variant.unlockName(), has(variant.material()))
                            .save(output);
                }
                for (ModCraftingTables.CraftingTableVariant table : ModCraftingTables.all()) {
                    shaped(RecipeCategory.BUILDING_BLOCKS, table.block())
                            .pattern("##").pattern("##")
                            .define('#', table.material())
                            .unlockedBy("has_" + table.name() + "_planks", has(table.material()))
                            .save(output);
                }
                shapeless(RecipeCategory.MISC, Items.CRAFTING_TABLE)
                        .requires(ModCraftingTables.TABLE_ITEMS)
                        .unlockedBy("has_crafting_table_variant", has(ModCraftingTables.TABLE_ITEMS))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Red_woods.id("crafting_table_variant_to_crafting_table")));
                shaped(RecipeCategory.DECORATIONS, ModWoods.DARK_OAK_PLANK_SHELF, 1)
                        .define('#', Items.DARK_OAK_PLANKS)
                        .pattern("###")
                        .pattern("   ")
                        .pattern("###")
                        .unlockedBy("has_dark_oak_planks", has(Items.DARK_OAK_PLANKS))
                        .save(output);
                shaped(RecipeCategory.DECORATIONS, ModWoods.FEVER_SHELF, 6)
                        .pattern("###")
                        .pattern("   ")
                        .pattern("###")
                        .define('#', ModWoods.FEVER.strippedLog)
                        .unlockedBy("has_stripped_fever_log", has(ModWoods.FEVER.strippedLog))
                        .save(output);

                Item greenDye = BuiltInRegistries.ITEM.getValue(
                        Identifier.withDefaultNamespace("green_dye"));
                shapeless(RecipeCategory.MISC, ModWoods.WILLOW_SAPLING)
                        .requires(ItemTags.SAPLINGS)
                        .requires(greenDye)
                        .requires(Items.GLOW_BERRIES)
                        .unlockedBy("has_sapling", has(ItemTags.SAPLINGS))
                        .unlockedBy("has_green_dye", has(greenDye))
                        .unlockedBy("has_glow_berries", has(Items.GLOW_BERRIES))
                        .save(output);
                Item yellowDye = BuiltInRegistries.ITEM.getValue(
                        Identifier.withDefaultNamespace("yellow_dye"));
                Item lightblueDye = BuiltInRegistries.ITEM.getValue(
                        Identifier.withDefaultNamespace("light_blue_dye"));
                shapeless(RecipeCategory.MISC, ModWoods.FEVER_SAPLING)
                        .requires(ItemTags.SAPLINGS)
                        .requires(yellowDye)
                        .requires(lightblueDye)
                        .unlockedBy("has_sapling", has(ItemTags.SAPLINGS))
                        .unlockedBy("has_yellow_dye", has(yellowDye))
                        .unlockedBy("has_lightblue_dye", has(lightblueDye))
                        .save(output);


                for (ModBlocks.StairSlabVariant variant : ModBlocks.stairSlabVariants()) {
                    shaped(RecipeCategory.BUILDING_BLOCKS, variant.stairs(), 4)
                            .pattern("#  ")
                            .pattern("## ")
                            .pattern("###")
                            .define('#', variant.material())
                            .unlockedBy("has_" + variant.unlockName(), has(variant.material()))
                            .save(output);

                    shaped(RecipeCategory.BUILDING_BLOCKS, variant.slab(), 6)
                            .pattern("###")
                            .define('#', variant.material())
                            .unlockedBy("has_" + variant.unlockName(), has(variant.material()))
                            .save(output);

                    if (isStonecuttable(variant.name())) {
                        stonecut(RecipeCategory.BUILDING_BLOCKS, variant.stairs(), variant.material(), 1);
                        stonecut(RecipeCategory.BUILDING_BLOCKS, variant.slab(), variant.material(), 2);
                    }
                }
                for (ModBlocks.Variant variant : ModBlocks.stairVariants()) {
                    shaped(RecipeCategory.BUILDING_BLOCKS, variant.block(), 4)
                            .pattern("#  ").pattern("## ").pattern("###")
                            .define('#', variant.material())
                            .unlockedBy("has_" + variant.unlockName(), has(variant.material()))
                            .save(output);
                    if (isStonecuttable(variant.name())) {
                        stonecut(RecipeCategory.BUILDING_BLOCKS, variant.block(), variant.material(), 1);
                    }
                }
                for (ModBlocks.Variant variant : ModBlocks.fenceVariants()) {
                    shaped(RecipeCategory.DECORATIONS, variant.block(), 3)
                            .pattern("#S#").pattern("#S#")
                            .define('#', variant.material())
                            .define('S', Items.STICK)
                            .unlockedBy("has_" + variant.unlockName(), has(variant.material()))
                            .save(output);
                }
                for (ModBlocks.Variant variant : ModBlocks.wallVariants()) {
                    shaped(RecipeCategory.DECORATIONS, variant.block(), 6)
                            .pattern("###")
                            .pattern("###")
                            .define('#', variant.material())
                            .unlockedBy("has_" + variant.unlockName(), has(variant.material()))
                            .save(output);

                    if (isStonecuttable(variant.name())) {
                        stonecut(RecipeCategory.DECORATIONS, variant.block(), variant.material(), 1);
                    }
                }

                addTerracottaDyeRecipes();
            }

            private void addChestVariantVanillaRecipes() {
                shapeless(RecipeCategory.MISC, Items.CHEST)
                        .requires(ModChests.CHEST_VARIANTS)
                        .unlockedBy("has_chest_variant", has(ModChests.CHEST_VARIANTS))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Identifier.withDefaultNamespace("chest")));
                shapeless(RecipeCategory.MISC, Items.SHULKER_BOX)
                        .requires(Items.SHULKER_SHELL).requires(ModChests.CHEST_VARIANTS)
                        .requires(Items.SHULKER_SHELL)
                        .unlockedBy("has_chest_variant", has(ModChests.CHEST_VARIANTS))
                        .unlockedBy("has_shulker_shell", has(Items.SHULKER_SHELL))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Identifier.withDefaultNamespace("shulker_box")));
                shaped(RecipeCategory.REDSTONE, Items.HOPPER)
                        .pattern("I I").pattern("ICI").pattern(" I ")
                        .define('I', Items.IRON_INGOT).define('C', ModChests.CHEST_VARIANTS)
                        .unlockedBy("has_chest_variant", has(ModChests.CHEST_VARIANTS))
                        .unlockedBy("has_iron_ingot", has(Items.IRON_INGOT))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Identifier.withDefaultNamespace("hopper")));
                shaped(RecipeCategory.DECORATIONS, BuiltInRegistries.ITEM.getValue(
                                Identifier.withDefaultNamespace("copper_chest")))
                        .pattern("III").pattern("ICI").pattern("III")
                        .define('I', Items.COPPER_INGOT).define('C', ModChests.CHEST_VARIANTS)
                        .unlockedBy("has_chest_variant", has(ModChests.CHEST_VARIANTS))
                        .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Identifier.withDefaultNamespace("copper_chest")));
            }

            private void addHydrangeaDyeRecipes() {
                hydrangeaDyeRecipe("blue", ModHydrangeas.BLUE, "blue_dye");
                hydrangeaDyeRecipe("green", ModHydrangeas.GREEN, "green_dye");
                hydrangeaDyeRecipe("pink", ModHydrangeas.PINK, "pink_dye");
                hydrangeaDyeRecipe("red", ModHydrangeas.RED, "red_dye");
                hydrangeaDyeRecipe("violet", ModHydrangeas.VIOLET, "purple_dye");
                hydrangeaDyeRecipe("white", ModHydrangeas.WHITE, "white_dye");
            }

            private void addOrangeMossRecipes() {
                Item orangeDye = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace("orange_dye"));
                shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.ORANGE_MOSS, 8)
                        .pattern("###").pattern("#D#").pattern("###")
                        .define('#', Blocks.MOSS_BLOCK)
                        .define('D', orangeDye)
                        .unlockedBy("has_moss_block", has(Blocks.MOSS_BLOCK))
                        .unlockedBy("has_orange_dye", has(orangeDye))
                        .save(output);

                shaped(RecipeCategory.DECORATIONS, ModBlocks.ORANGE_MOSS_CARPET, 3)
                        .pattern("##")
                        .define('#', ModBlocks.ORANGE_MOSS)
                        .unlockedBy("has_orange_moss", has(ModBlocks.ORANGE_MOSS))
                        .save(output);
            }

            private void hydrangeaDyeRecipe(String color, ItemLike flower, String dyePath) {
                Item dye = BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(dyePath));
                shapeless(RecipeCategory.MISC, dye, 2)
                        .requires(flower)
                        .unlockedBy("has_" + color + "_hydrangea", has(flower))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Red_woods.id(color + "_hydrangea_to_dye")));
            }

            /** Non-stone variants that should never appear in the stonecutter. Terracotta is allowed. */
            private boolean isStonecuttable(String variantName) {
                return !variantName.contains("mushroom") && !variantName.contains("wool");
            }

            private void stonecut(RecipeCategory category, ItemLike result, ItemLike material, int count) {
                String resultPath = BuiltInRegistries.ITEM.getKey(result.asItem()).getPath();
                String materialPath = BuiltInRegistries.ITEM.getKey(material.asItem()).getPath();

                SingleItemRecipeBuilder.stonecutting(Ingredient.of(material), category, result, count)
                        .unlockedBy("has_" + materialPath, has(material))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Red_woods.id(resultPath + "_from_" + materialPath + "_stonecutting")));
            }

            private void addTerracottaDyeRecipes() {
                java.util.Map<String, ModBlocks.StairSlabVariant> byName = new java.util.HashMap<>();
                for (ModBlocks.StairSlabVariant variant : ModBlocks.stairSlabVariants()) {
                    byName.put(variant.name(), variant);
                }

                for (DyeColor color : DyeColor.values()) {
                    ModBlocks.StairSlabVariant dyed = byName.get(color.getName() + "_terracotta");
                    if (dyed == null) continue;

                    Item dye = BuiltInRegistries.ITEM.getValue(
                            Identifier.withDefaultNamespace(color.getName() + "_dye"));
                    shapeless(RecipeCategory.BUILDING_BLOCKS, dyed.stairs())
                            .requires(ModBlocks.TERRACOTTA_STAIRS)
                            .requires(dye)
                            .unlockedBy("has_terracotta_stairs", has(ModBlocks.TERRACOTTA_STAIRS))
                            .unlockedBy("has_" + color.getName() + "_dye", has(dye))
                            .save(output, dyeingRecipeKey(dyed.name() + "_stairs"));

                    shapeless(RecipeCategory.BUILDING_BLOCKS, dyed.slab())
                            .requires(ModBlocks.TERRACOTTA_SLABS)
                            .requires(dye)
                            .unlockedBy("has_terracotta_slab", has(ModBlocks.TERRACOTTA_SLABS))
                            .unlockedBy("has_" + color.getName() + "_dye", has(dye))
                            .save(output, dyeingRecipeKey(dyed.name() + "_slab"));

                }

                java.util.Map<String, ModBlocks.Variant> wallsByName = new java.util.HashMap<>();
                for (ModBlocks.Variant variant : ModBlocks.wallVariants()) {
                    wallsByName.put(variant.name(), variant);
                }
                for (DyeColor color : DyeColor.values()) {
                    ModBlocks.Variant dyedWall = wallsByName.get(color.getName() + "_terracotta");
                    if (dyedWall == null) continue;
                    Item dye = BuiltInRegistries.ITEM.getValue(
                            Identifier.withDefaultNamespace(color.getName() + "_dye"));
                    shapeless(RecipeCategory.DECORATIONS, dyedWall.block())
                            .requires(ModBlocks.TERRACOTTA_WALLS)
                            .requires(dye)
                            .unlockedBy("has_terracotta_wall", has(ModBlocks.TERRACOTTA_WALLS))
                            .unlockedBy("has_" + color.getName() + "_dye", has(dye))
                            .save(output, dyeingRecipeKey(dyedWall.name() + "_wall"));
                }

                ModBlocks.Variant whiteWoolWall = wallsByName.get("white_wool");
                for (DyeColor color : DyeColor.values()) {
                    ModBlocks.Variant dyedWoolWall = wallsByName.get(color.getName() + "_wool");
                    if (dyedWoolWall == null) continue;
                    Item dye = BuiltInRegistries.ITEM.getValue(
                            Identifier.withDefaultNamespace(color.getName() + "_dye"));
                    shapeless(RecipeCategory.DECORATIONS, dyedWoolWall.block())
                            .requires(whiteWoolWall.block())
                            .requires(dye)
                            .unlockedBy("has_white_wool_wall", has(whiteWoolWall.block()))
                            .unlockedBy("has_" + color.getName() + "_dye", has(dye))
                            .save(output, woolWallDyeingRecipeKey(dyedWoolWall.name() + "_wall"));
                }
            }

            private void addVariantRecipes() {
                for (ModChests.ChestVariant v : ModChests.all())
                    variantRecipe(Items.CHEST, v.block(), v.material());
                for (ModBarrels.BarrelVariant v : ModBarrels.all())
                    variantRecipe(Items.BARREL, v.block(), v.material());
                for (ModBookshelves.Variant v : ModBookshelves.all()) {
                    variantRecipe(Items.BOOKSHELF, v.block(), v.planks());
                    variantRecipe(Items.CHISELED_BOOKSHELF, v.chiseledBlock(), v.planks());
                }
                for (ModLecterns.Variant v : ModLecterns.all())
                    variantRecipe(Items.LECTERN, v.block(), v.planks());
                for (ModBeehives.Variant v : ModBeehives.all())
                    variantRecipe(Items.BEEHIVE, v.block(), v.planks());
                for (ModCraftingTables.CraftingTableVariant v : ModCraftingTables.all())
                    variantRecipe(Items.CRAFTING_TABLE, v.block(), v.material());
            }

            private void variantRecipe(ItemLike defaultBlock, ItemLike variantBlock, ItemLike planks) {
                String variantId = BuiltInRegistries.ITEM.getKey(variantBlock.asItem()).getPath();
                shapeless(RecipeCategory.BUILDING_BLOCKS, variantBlock)
                        .requires(defaultBlock)
                        .requires(planks)
                        .unlockedBy("has_" + variantId, has(variantBlock))
                        .unlockedBy("has_variant_planks", has(planks))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Red_woods.id("convert_" + variantId + "_from_default")));
            }
        };
    }

    @Override
    public String getName() {
        return "RedWoodsRecipeProvider";
    }

    private static ResourceKey<Recipe<?>> dyeingRecipeKey(String path) {
        return ResourceKey.create(Registries.RECIPE, Red_woods.id("terracotta_dyeing/" + path));
    }

    private static ResourceKey<Recipe<?>> woolWallDyeingRecipeKey(String path) {
        return ResourceKey.create(Registries.RECIPE, Red_woods.id("wool_wall_dyeing/" + path));
    }
}
