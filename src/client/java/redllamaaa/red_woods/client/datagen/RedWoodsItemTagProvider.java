package redllamaaa.red_woods.client.datagen;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import redllamaaa.red_woods.ModChests;
import redllamaaa.red_woods.ModBarrels;
import redllamaaa.red_woods.ModCraftingTables;
import redllamaaa.red_woods.ModBookshelves;
import redllamaaa.red_woods.ModLecterns;
import redllamaaa.red_woods.ModBeehives;
import redllamaaa.red_woods.ModBlocks;
import redllamaaa.red_woods.ModFoods;
import redllamaaa.red_woods.ModHydrangeas;
import redllamaaa.red_woods.ModPotteryPatterns;
import redllamaaa.red_woods.WoodFamily;

public final class RedWoodsItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public RedWoodsItemTagProvider(FabricPackOutput output,
                                   CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for (ModBlocks.PureLeaves leaves : ModBlocks.pureLeaves()) {
            builder(ItemTags.LEAVES).add(key(leaves.block().asItem()));
        }
        builder(ItemTags.MOSS_BLOCKS).add(key(ModBlocks.ORANGE_MOSS.asItem()));
        for (var pattern : ModPotteryPatterns.all()) {
            builder(ItemTags.DECORATED_POT_SHERDS).add(key(pattern.sherd()));
        }
        builder(ItemTags.MEAT).add(key(ModFoods.RAW_BIRD), key(ModFoods.COOKED_BIRD));
        builder(commonItemTag("foods/raw_meat")).add(key(ModFoods.RAW_BIRD));
        builder(commonItemTag("foods/cooked_meat")).add(key(ModFoods.COOKED_BIRD));
        var variants = builder(ModChests.CHEST_VARIANTS);
        for (ModChests.ChestVariant variant : ModChests.all()) {
            variants.add(key(variant.block().asItem()));
        }
        builder(ModChests.CHEST_ITEMS).add(key(Items.CHEST)).addTag(ModChests.CHEST_VARIANTS);
        builder(commonItemTag("chests"))
                .addTag(ModChests.CHEST_ITEMS);
        builder(commonItemTag("wooden_chests"))
                .addTag(ModChests.CHEST_ITEMS);
        builder(commonItemTag("chests/wooden"))
                .addTag(ModChests.CHEST_ITEMS);
        var barrelVariants = builder(ModBarrels.BARREL_VARIANTS);
        for (ModBarrels.BarrelVariant variant : ModBarrels.all()) {
            barrelVariants.add(key(variant.block().asItem()));
        }
        builder(ModBarrels.BARRELS).add(key(Items.BARREL)).addTag(ModBarrels.BARREL_VARIANTS);
        builder(commonItemTag("barrels"))
                .addTag(ModBarrels.BARRELS);
        builder(commonItemTag("wooden_barrels"))
                .addTag(ModBarrels.BARRELS);
        builder(commonItemTag("barrels/wooden"))
                .addTag(ModBarrels.BARRELS);
        var craftingTables = builder(ModCraftingTables.TABLE_ITEMS);
        for (var table : ModCraftingTables.all()) {
            craftingTables.add(key(table.block().asItem()));
        }
        builder(commonItemTag("crafting_tables"))
                .add(key(Items.CRAFTING_TABLE)).addTag(ModCraftingTables.TABLE_ITEMS);
        builder(commonItemTag("player_workstations/crafting_tables"))
                .add(key(Items.CRAFTING_TABLE)).addTag(ModCraftingTables.TABLE_ITEMS);

        var bookshelfVariants = builder(ModBookshelves.BOOKSHELF_VARIANTS);
        var chiseledBookshelfVariants = builder(ModBookshelves.CHISELED_BOOKSHELF_VARIANTS);
        for (ModBookshelves.Variant variant : ModBookshelves.all()) {
            bookshelfVariants.add(key(variant.block().asItem()));
            builder(commonItemTag("bookshelves")).add(key(variant.block().asItem()));
            chiseledBookshelfVariants.add(key(variant.chiseledBlock().asItem()));
        }
        var lecternVariants = builder(ModLecterns.LECTERN_VARIANTS);
        for (ModLecterns.Variant variant : ModLecterns.all()) {
            lecternVariants.add(key(variant.block().asItem()));
        }
        var beehiveVariants = builder(ModBeehives.BEEHIVE_VARIANTS);
        for (ModBeehives.Variant variant : ModBeehives.all()) {
            beehiveVariants.add(key(variant.block().asItem()));
        }

        var terracottaStairs = builder(ModBlocks.TERRACOTTA_STAIRS);
        var terracottaSlabs = builder(ModBlocks.TERRACOTTA_SLABS);
        var terracottaWalls = builder(ModBlocks.TERRACOTTA_WALLS);
        var concreteWalls = builder(ModBlocks.CONCRETE_WALLS);
        for (ModBlocks.StairSlabVariant variant : ModBlocks.stairSlabVariants()) {
            if (isTerracotta(variant.material())) {
                terracottaStairs.add(key(variant.stairs().asItem()));
                terracottaSlabs.add(key(variant.slab().asItem()));
            }
            addDyedTag(variant.material(), variant.stairs());
            addDyedTag(variant.material(), variant.slab());
        }
        for (ModBlocks.Variant variant : ModBlocks.wallVariants()) {
            if (isTerracotta(variant.material())) {
                terracottaWalls.add(key(variant.block().asItem()));
            }
            if (isConcrete(variant.material())) {
                concreteWalls.add(key(variant.block().asItem()));
            }
            addDyedTag(variant.material(), variant.block());
        }
        for (ModBlocks.Variant variant : ModBlocks.fenceVariants()) {
            builder(commonItemTag("fences")).add(key(variant.block().asItem()));
            builder(commonItemTag("fences/nether_brick")).add(key(variant.block().asItem()));
        }
        for (var flower : ModHydrangeas.all()) {
            builder(commonItemTag("flowers")).add(key(flower.asItem()));
            builder(commonItemTag("flowers/small")).add(key(flower.asItem()));
        }
        for (ModBlocks.Variant variant : ModBlocks.buttonVariants()) {
            builder(itemTag("stone_buttons")).add(key(variant.block().asItem()));
        }

        for (WoodFamily family : WoodFamily.all()) {
            family.logBlocks().forEach(block -> builder(ItemTags.LOGS_THAT_BURN).add(key(block.asItem())));
            builder(ItemTags.PLANKS).add(key(family.planks.asItem()));
            builder(ItemTags.WOODEN_STAIRS).add(key(family.stairs.asItem()));
            builder(ItemTags.WOODEN_SLABS).add(key(family.slab.asItem()));
            builder(ItemTags.WOODEN_FENCES).add(key(family.fence.asItem()));
            builder(commonItemTag("fences")).add(key(family.fence.asItem()));
            builder(commonItemTag("fences/wooden")).add(key(family.fence.asItem()));
            builder(ItemTags.FENCE_GATES).add(key(family.fenceGate.asItem()));
            builder(commonItemTag("fence_gates")).add(key(family.fenceGate.asItem()));
            builder(commonItemTag("fence_gates/wooden")).add(key(family.fenceGate.asItem()));
            builder(commonItemTag("stripped_logs")).add(key(family.strippedLog.asItem()));
            if (family.strippedWood != null) {
                builder(commonItemTag("stripped_woods")).add(key(family.strippedWood.asItem()));
            }
            builder(ItemTags.WOODEN_DOORS).add(key(family.door.asItem()));
            builder(ItemTags.WOODEN_TRAPDOORS).add(key(family.trapdoor.asItem()));
            builder(ItemTags.WOODEN_PRESSURE_PLATES).add(key(family.pressurePlate.asItem()));
            builder(ItemTags.WOODEN_BUTTONS).add(key(family.button.asItem()));
            builder(ItemTags.SIGNS).add(key(family.signItem));
            builder(ItemTags.HANGING_SIGNS).add(key(family.hangingSignItem));
        }
    }

    private void addDyedTag(net.minecraft.world.level.block.Block material, net.minecraft.world.level.block.Block variant) {
        String color = RedWoodsBlockTagProvider.dyeColor(material);
        if (color != null) {
            builder(commonItemTag("dyed/" + color)).add(key(variant.asItem()));
        }
    }

    private static boolean isTerracotta(net.minecraft.world.level.block.Block material) {
        return material == Blocks.TERRACOTTA || Blocks.DYED_TERRACOTTA.asList().contains(material);
    }

    private static boolean isConcrete(net.minecraft.world.level.block.Block material) {
        return Blocks.CONCRETE.asList().contains(material);
    }

    private static ResourceKey<Item> key(Item item) {
        return ResourceKey.create(Registries.ITEM, BuiltInRegistries.ITEM.getKey(item));
    }

    private static TagKey<Item> itemTag(String path) {
        return TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace(path));
    }

    private static TagKey<Item> commonItemTag(String path) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", path));
    }
}
