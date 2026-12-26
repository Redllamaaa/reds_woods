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
import net.minecraft.world.level.block.Block;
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
                for (ModBlocks.PureLeaves leaves : ModBlocks.pureLeaves()) {
                    leavesConversion(leaves.source(), leaves.block());
                    leavesConversion(leaves.block(), leaves.source());
                }
                shaped(RecipeCategory.DECORATIONS, ModWoods.BLACK_BAMBOO_STALK, 8)
                        .pattern("BBB").pattern("BDB").pattern("BBB")
                        .define('B', Items.BAMBOO).define('D', Items.DYE.pick(DyeColor.BLACK))
                        .unlockedBy("has_bamboo", has(Items.BAMBOO)).save(output);
                shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.HEALING_SULFUR)
                        .requires(Items.SULFUR, 8)
                        .requires(Items.GLISTERING_MELON_SLICE)
                        .unlockedBy("has_sulfur", has(Items.SULFUR))
                        .save(output);
                var raw = Ingredient.of(ModFoods.RAW_BIRD);
                var unlock = has(ModFoods.RAW_BIRD);
                SimpleCookingRecipeBuilder.smelting(raw, RecipeCategory.FOOD, CookingBookCategory.FOOD, ModFoods.COOKED_BIRD, 0.35F, 200)
                        .unlockedBy("has_raw_bird", unlock).save(output, "cooked_bird");
                SimpleCookingRecipeBuilder.smoking(raw, RecipeCategory.FOOD, ModFoods.COOKED_BIRD, 0.35F, 100)
                        .unlockedBy("has_raw_bird", unlock).save(output, "cooked_bird_from_smoking");
                SimpleCookingRecipeBuilder.campfireCooking(raw, RecipeCategory.FOOD, ModFoods.COOKED_BIRD, 0.35F, 600)
                        .unlockedBy("has_raw_bird", unlock).save(output, "cooked_bird_from_campfire_cooking");
                addChestVariantVanillaRecipes();
                // crow feathers stand in for feathers in the vanilla recipes that take one
                var crowUnlock = has(ModEntities.CROW_FEATHER);
                shaped(RecipeCategory.COMBAT, Items.ARROW, 4)
                        .pattern("X").pattern("#").pattern("Y")
                        .define('X', Items.FLINT).define('#', Items.STICK).define('Y', ModEntities.CROW_FEATHER)
                        .unlockedBy("has_crow_feather", crowUnlock).save(output, "arrow_from_crow_feather");
                shaped(RecipeCategory.TOOLS, Items.BRUSH)
                        .pattern("X").pattern("#").pattern("I")
                        .define('X', ModEntities.CROW_FEATHER).define('#', Items.COPPER_INGOT).define('I', Items.STICK)
                        .unlockedBy("has_crow_feather", crowUnlock).save(output, "brush_from_crow_feather");
                shapeless(RecipeCategory.MISC, Items.WRITABLE_BOOK)
                        .requires(Items.BOOK).requires(Items.INK_SAC).requires(ModEntities.CROW_FEATHER)
                        .unlockedBy("has_crow_feather", crowUnlock).save(output, "writable_book_from_crow_feather");
                for (WoodFamily f : WoodFamily.all()) {
                    shapeless(RecipeCategory.BUILDING_BLOCKS, f.planks, f.bamboo ? 2 : 4)
                            .requires(Ingredient.of(f.log, f.strippedLog))
                            .unlockedBy("has_" + f.name + "_log", has(f.log))
                            .unlockedBy("has_stripped_" + f.name + "_log", has(f.strippedLog))
                            .save(output);

                    if (!f.bamboo) {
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
                    }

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
                            .unlockedBy("has_" + f.name + (f.bamboo ? "_raft" : "_boat"), has(f.boatItem))
                            .save(output);

                }
                shaped(RecipeCategory.BUILDING_BLOCKS, ModWoods.BLACK_BAMBOO.log)
                        .pattern("###").pattern("###").pattern("###")
                        .define('#', ModWoods.BLACK_BAMBOO_STALK)
                        .unlockedBy("has_black_bamboo", has(ModWoods.BLACK_BAMBOO_STALK))
                        .save(output);
                shaped(RecipeCategory.MISC, Items.STICK)
                        .pattern("#").pattern("#")
                        .define('#', ModWoods.BLACK_BAMBOO_STALK)
                        .unlockedBy("has_black_bamboo", has(ModWoods.BLACK_BAMBOO_STALK))
                        .save(output, "stick_from_black_bamboo");
                shaped(RecipeCategory.BUILDING_BLOCKS, ModWoods.BLACK_BAMBOO_MOSAIC)
                        .pattern("#").pattern("#")
                        .define('#', ModWoods.BLACK_BAMBOO.slab)
                        .unlockedBy("has_black_bamboo_slab", has(ModWoods.BLACK_BAMBOO.slab))
                        .save(output);
                shaped(RecipeCategory.DECORATIONS, ModWoods.BLACK_BAMBOO_SHELF, 6)
                        .pattern("###").pattern("   ").pattern("###")
                        .define('#', ModWoods.BLACK_BAMBOO.strippedLog)
                        .unlockedBy("has_stripped_black_bamboo_block", has(ModWoods.BLACK_BAMBOO.strippedLog))
                        .save(output);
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
                for (ModChests.ChestVariant chest : ModChests.all()) {
                    shaped(RecipeCategory.MISC, chest.block())
                            .pattern("###")
                            .pattern("# #")
                            .pattern("###")
                            .define('#', chest.material())
                            .unlockedBy("has_" + chest.name() + "_planks", has(chest.material()))
                            .save(output);
                }
                for (ModBarrels.BarrelVariant barrel : ModBarrels.all()) {
                    shaped(RecipeCategory.MISC, barrel.block())
                            .pattern("#S#")
                            .pattern("# #")
                            .pattern("#S#")
                            .define('#', barrel.material())
                            .define('S', barrel.slab())
                            .unlockedBy("has_" + barrel.name() + "_planks", has(barrel.material()))
                            .save(output);
                }
                shapeless(RecipeCategory.MISC, Items.BARREL)
                        .requires(ModBarrels.BARREL_VARIANTS)
                        .unlockedBy("has_barrel_variant", has(ModBarrels.BARREL_VARIANTS))
                        .save(output, ResourceKey.create(Registries.RECIPE, Red_woods.id("barrel_variant_to_barrel")));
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
                shaped(RecipeCategory.DECORATIONS, ModWoods.PINK_JACARANDA_SHELF, 6)
                        .pattern("###")
                        .pattern("   ")
                        .pattern("###")
                        .define('#', ModWoods.PINK_JACARANDA.strippedLog)
                        .unlockedBy("has_stripped_pink_jacaranda_log", has(ModWoods.PINK_JACARANDA.strippedLog))
                        .save(output);
                shaped(RecipeCategory.DECORATIONS, ModWoods.BLUE_TIMBER_PINE_SHELF, 6)
                        .pattern("###")
                        .pattern("   ")
                        .pattern("###")
                        .define('#', ModWoods.BLUE_TIMBER_PINE.strippedLog)
                        .unlockedBy("has_stripped_blue_timber_pine_log", has(ModWoods.BLUE_TIMBER_PINE.strippedLog))
                        .save(output);
                shaped(RecipeCategory.DECORATIONS, ModWoods.PALO_VERDE_SHELF, 6)
                        .pattern("###")
                        .pattern("   ")
                        .pattern("###")
                        .define('#', ModWoods.PALO_VERDE.strippedLog)
                        .unlockedBy("has_stripped_palo_verde_log", has(ModWoods.PALO_VERDE.strippedLog))
                        .save(output);
                shaped(RecipeCategory.DECORATIONS, ModWoods.WISTERIA_SHELF, 6)
                        .pattern("###")
                        .pattern("   ")
                        .pattern("###")
                        .define('#', ModWoods.WISTERIA.strippedLog)
                        .unlockedBy("has_stripped_wisteria_log", has(ModWoods.WISTERIA.strippedLog))
                        .save(output);

                for (int i = 0; i < ModFlowers.NAMES.size(); i++) {
                    String name = ModFlowers.NAMES.get(i);
                    Item single = ModFlowers.SINGLES.get(i);
                    ItemLike bundle = ModFlowers.BUNDLES.get(i);
                    shapeless(RecipeCategory.DECORATIONS, bundle)
                            .requires(single, 2)
                            .unlockedBy("has_" + name, has(single))
                            .save(output, ResourceKey.create(Registries.RECIPE, Red_woods.id("bundle_" + name)));
                    shapeless(RecipeCategory.DECORATIONS, single, 2)
                            .requires(bundle)
                            .unlockedBy("has_bundled_" + name, has(bundle))
                            .save(output, ResourceKey.create(Registries.RECIPE, Red_woods.id("unbundle_" + name)));
                }

                Item greenDye = Items.DYE.pick(DyeColor.GREEN);
                shapeless(RecipeCategory.MISC, ModWoods.WILLOW_SAPLING)
                        .requires(ItemTags.SAPLINGS)
                        .requires(greenDye)
                        .requires(Items.GLOW_BERRIES)
                        .unlockedBy("has_sapling", has(ItemTags.SAPLINGS))
                        .unlockedBy("has_green_dye", has(greenDye))
                        .unlockedBy("has_glow_berries", has(Items.GLOW_BERRIES))
                        .save(output);
                Item yellowDye = Items.DYE.pick(DyeColor.YELLOW);
                Item lightblueDye = Items.DYE.pick(DyeColor.LIGHT_BLUE);
                shapeless(RecipeCategory.MISC, ModWoods.FEVER_SAPLING)
                        .requires(ItemTags.SAPLINGS)
                        .requires(yellowDye)
                        .requires(lightblueDye)
                        .unlockedBy("has_sapling", has(ItemTags.SAPLINGS))
                        .unlockedBy("has_yellow_dye", has(yellowDye))
                        .unlockedBy("has_lightblue_dye", has(lightblueDye))
                        .save(output);
                Item pinkDye = Items.DYE.pick(DyeColor.PINK);
                shapeless(RecipeCategory.MISC, ModWoods.PINK_JACARANDA_SAPLING)
                        .requires(ItemTags.SAPLINGS)
                        .requires(pinkDye)
                        .unlockedBy("has_sapling", has(ItemTags.SAPLINGS))
                        .unlockedBy("has_pink_dye", has(pinkDye))
                        .save(output);
                Item blueDye = Items.DYE.pick(DyeColor.BLUE);
                shapeless(RecipeCategory.MISC, ModWoods.BLUE_TIMBER_PINE_SAPLING)
                        .requires(ItemTags.SAPLINGS)
                        .requires(blueDye)
                        .unlockedBy("has_sapling", has(ItemTags.SAPLINGS))
                        .unlockedBy("has_blue_dye", has(blueDye))
                        .save(output);
                shapeless(RecipeCategory.MISC, ModWoods.PALO_VERDE_SAPLING)
                        .requires(ItemTags.SAPLINGS)
                        .requires(yellowDye)
                        .unlockedBy("has_sapling", has(ItemTags.SAPLINGS))
                        .unlockedBy("has_yellow_dye", has(yellowDye))
                        .save(output);
                Item purpleDye = Items.DYE.pick(DyeColor.PURPLE);
                shapeless(RecipeCategory.MISC, ModWoods.WISTERIA_SAPLING)
                        .requires(ItemTags.SAPLINGS)
                        .requires(purpleDye)
                        .unlockedBy("has_sapling", has(ItemTags.SAPLINGS))
                        .unlockedBy("has_purple_dye", has(purpleDye))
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
                hydrangeaDyeRecipe("blue", ModHydrangeas.BLUE, DyeColor.BLUE);
                hydrangeaDyeRecipe("green", ModHydrangeas.GREEN, DyeColor.GREEN);
                hydrangeaDyeRecipe("pink", ModHydrangeas.PINK, DyeColor.PINK);
                hydrangeaDyeRecipe("red", ModHydrangeas.RED, DyeColor.RED);
                hydrangeaDyeRecipe("violet", ModHydrangeas.VIOLET, DyeColor.PURPLE);
                hydrangeaDyeRecipe("white", ModHydrangeas.WHITE, DyeColor.WHITE);
            }

            private void leavesConversion(Block from, Block to) {
                String fromId = BuiltInRegistries.BLOCK.getKey(from).getPath();
                shapeless(RecipeCategory.BUILDING_BLOCKS, to)
                        .requires(from)
                        .unlockedBy("has_" + fromId, has(from))
                        .save(output, ResourceKey.create(Registries.RECIPE,
                                Red_woods.id(BuiltInRegistries.BLOCK.getKey(to).getPath() + "_from_" + fromId)));
            }

            private void addOrangeMossRecipes() {
                Item orangeDye = Items.DYE.pick(DyeColor.ORANGE);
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

            private void hydrangeaDyeRecipe(String color, ItemLike flower, DyeColor dyeColor) {
                Item dye = Items.DYE.pick(dyeColor);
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
                java.util.Map<String, ModBlocks.StairSlabVariant> stairSlabs = new java.util.HashMap<>();
                ModBlocks.stairSlabVariants().forEach(variant -> stairSlabs.put(variant.name(), variant));
                java.util.Map<String, ModBlocks.Variant> walls = new java.util.HashMap<>();
                ModBlocks.wallVariants().forEach(variant -> walls.put(variant.name(), variant));
                ItemLike whiteWoolWall = walls.get("white_wool").block();

                for (DyeColor color : DyeColor.values()) {
                    Item dye = Items.DYE.pick(color);
                    String hasDye = "has_" + color.getName() + "_dye";
                    ModBlocks.StairSlabVariant terracotta = stairSlabs.get(color.getName() + "_terracotta");
                    shapeless(RecipeCategory.BUILDING_BLOCKS, terracotta.stairs())
                            .requires(ModBlocks.TERRACOTTA_STAIRS)
                            .requires(dye)
                            .unlockedBy("has_terracotta_stairs", has(ModBlocks.TERRACOTTA_STAIRS))
                            .unlockedBy(hasDye, has(dye))
                            .save(output, dyeingRecipeKey(terracotta.name() + "_stairs"));
                    shapeless(RecipeCategory.BUILDING_BLOCKS, terracotta.slab())
                            .requires(ModBlocks.TERRACOTTA_SLABS)
                            .requires(dye)
                            .unlockedBy("has_terracotta_slab", has(ModBlocks.TERRACOTTA_SLABS))
                            .unlockedBy(hasDye, has(dye))
                            .save(output, dyeingRecipeKey(terracotta.name() + "_slab"));
                    shapeless(RecipeCategory.DECORATIONS, walls.get(color.getName() + "_terracotta").block())
                            .requires(ModBlocks.TERRACOTTA_WALLS)
                            .requires(dye)
                            .unlockedBy("has_terracotta_wall", has(ModBlocks.TERRACOTTA_WALLS))
                            .unlockedBy(hasDye, has(dye))
                            .save(output, dyeingRecipeKey(color.getName() + "_terracotta_wall"));
                    shapeless(RecipeCategory.DECORATIONS, walls.get(color.getName() + "_wool").block())
                            .requires(whiteWoolWall)
                            .requires(dye)
                            .unlockedBy("has_white_wool_wall", has(whiteWoolWall))
                            .unlockedBy(hasDye, has(dye))
                            .save(output, woolWallDyeingRecipeKey(color.getName() + "_wool_wall"));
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
