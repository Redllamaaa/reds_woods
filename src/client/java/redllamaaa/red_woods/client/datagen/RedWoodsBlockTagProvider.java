package redllamaaa.red_woods.client.datagen;

import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import redllamaaa.red_woods.ModBlocks;
import redllamaaa.red_woods.ModChests;
import redllamaaa.red_woods.ModBarrels;
import redllamaaa.red_woods.ModCraftingTables;
import redllamaaa.red_woods.ModWoods;
import redllamaaa.red_woods.ModBookshelves;
import redllamaaa.red_woods.ModLecterns;
import redllamaaa.red_woods.ModBeehives;
import redllamaaa.red_woods.ModHydrangeas;
import redllamaaa.red_woods.WoodFamily;

public class RedWoodsBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
    public RedWoodsBlockTagProvider(FabricPackOutput output,
                                    CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for (ModBlocks.StairSlabVariant variant : ModBlocks.stairSlabVariants()) {
            builder(BlockTags.STAIRS).add(key(variant.stairs()));
            builder(BlockTags.SLABS).add(key(variant.slab()));
            addMiningToolTags(variant.material(), variant.stairs());
            addMiningToolTags(variant.material(), variant.slab());
        }
        for (ModBlocks.Variant variant : ModBlocks.stairVariants()) {
            builder(BlockTags.STAIRS).add(key(variant.block()));
            addMiningToolTags(variant.material(), variant.block());
        }
        for (ModBlocks.Variant variant : ModBlocks.fenceVariants()) {
            builder(BlockTags.FENCES).add(key(variant.block()));
            addMiningToolTags(variant.material(), variant.block());
        }
        for (ModBlocks.Variant variant : ModBlocks.buttonVariants()) {
            builder(BlockTags.BUTTONS).add(key(variant.block()));
            builder(BlockTags.STONE_BUTTONS).add(key(variant.block()));
            builder(BlockTags.MINEABLE_WITH_PICKAXE).add(key(variant.block()));
        }
        for (ModBlocks.Variant variant : ModBlocks.pressurePlateVariants()) {
            builder(BlockTags.PRESSURE_PLATES).add(key(variant.block()));
            builder(BlockTags.STONE_PRESSURE_PLATES).add(key(variant.block()));
            builder(BlockTags.MINEABLE_WITH_PICKAXE).add(key(variant.block()));
        }
        for (ModBlocks.Variant variant : ModBlocks.wallVariants()) {
            builder(BlockTags.WALLS).add(key(variant.block()));
            addMiningToolTags(variant.material(), variant.block());
        }
        builder(RedWoodsDataGen.blockTag("saplings"))
                .add(key(ModWoods.WILLOW_SAPLING), key(ModWoods.FEVER_SAPLING));
        builder(BlockTags.MINEABLE_WITH_HOE)
                .add(key(ModBlocks.ORANGE_MOSS), key(ModBlocks.ORANGE_MOSS_CARPET));
        builder(blockTag("washed_away_by_fluids")).add(key(ModBlocks.ORANGE_MOSS_CARPET),
                key(ModBlocks.HANGING_MOSS), key(ModBlocks.HANGING_PEAT_MOSS), key(ModBlocks.SHORT_YELLOW_GRASS),
                key(ModBlocks.TALL_YELLOW_GRASS), key(ModBlocks.YELLOW_BUSH));
        for (String tag : new String[] {"replaceable", "replaceable_by_trees", "replaceable_by_mushrooms"}) {
            builder(blockTag(tag)).add(key(ModBlocks.SHORT_YELLOW_GRASS), key(ModBlocks.TALL_YELLOW_GRASS),
                    key(ModBlocks.YELLOW_BUSH));
        }
        builder(blockTag("edible_for_sheep")).add(key(ModBlocks.SHORT_YELLOW_GRASS),
                key(ModBlocks.TALL_YELLOW_GRASS));
        builder(blockTag("moss_blocks")).add(key(ModBlocks.ORANGE_MOSS));
        builder(blockTag("supports_small_dripleaf")).add(key(ModBlocks.ORANGE_MOSS));
        builder(blockTag("leaves")).add(key(ModWoods.WILLOW.leaves), key(ModWoods.WILLOW_LEAVES_SPECKLED),
                key(ModWoods.FEVER.leaves));
        for (ModBookshelves.Variant bookshelf : ModBookshelves.all()) {
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(bookshelf.block()));
            builder(BlockTags.ENCHANTMENT_POWER_PROVIDER).add(key(bookshelf.block()));
            builder(blockTag("wooden_bookshelves")).add(key(bookshelf.block()));
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(bookshelf.chiseledBlock()));
        }
        for (Block chest : ModChests.blocks()) {
            builder(ModChests.CHEST_BLOCKS).add(key(chest));
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(chest));
            builder(BlockTags.GUARDED_BY_PIGLINS).add(key(chest));
            builder(commonBlockTag("chests")).add(key(chest));
            builder(commonBlockTag("wooden_chests")).add(key(chest));
        }
        for (Block barrel : ModBarrels.blocks()) {
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(barrel));
            builder(BlockTags.GUARDED_BY_PIGLINS).add(key(barrel));
            builder(commonBlockTag("barrels")).add(key(barrel));
            builder(commonBlockTag("wooden_barrels")).add(key(barrel));
        }
        for (Block table : ModCraftingTables.blocks()) {
            builder(ModCraftingTables.TABLE_BLOCKS).add(key(table));
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(table));
            builder(commonBlockTag("crafting_tables")).add(key(table));
        }
        for (ModLecterns.Variant lectern : ModLecterns.all()) {
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(lectern.block()));
            builder(BlockTags.BLOCKS_MOTION_NO_LEAVES).add(key(lectern.block()));
        }
        for (ModBeehives.Variant beehive : ModBeehives.all()) {
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(beehive.block()));
            builder(BlockTags.BEEHIVES).add(key(beehive.block()));
            builder(BlockTags.BLOCKS_MOTION_NO_LEAVES).add(key(beehive.block()));
            builder(BlockTags.DOES_NOT_BLOCK_HOPPERS).add(key(beehive.block()));
        }
        for (Block flower : ModHydrangeas.all()) {
            builder(BlockTags.FLOWERS).add(key(flower));
            builder(BlockTags.SMALL_FLOWERS).add(key(flower));
        }

        for (WoodFamily family : WoodFamily.all()) {
            for (Block block : java.util.List.of(
                    family.log, family.strippedLog, family.wood, family.strippedWood, family.planks,
                    family.stairs, family.slab, family.fence, family.fenceGate, family.door, family.trapdoor,
                    family.pressurePlate, family.button, family.standingSign, family.wallSign,
                    family.ceilingHangingSign, family.wallHangingSign)) {
                builder(BlockTags.MINEABLE_WITH_AXE).add(key(block));
            }
            builder(BlockTags.MINEABLE_WITH_HOE).add(key(family.leaves));
            builder(blockTag("logs")).add(key(family.log), key(family.strippedLog), key(family.wood), key(family.strippedWood));
            builder(blockTag("logs_that_burn")).add(key(family.log), key(family.strippedLog), key(family.wood), key(family.strippedWood));
            builder(blockTag("planks")).add(key(family.planks));
            builder(blockTag("stairs")).add(key(family.stairs));
            builder(blockTag("slabs")).add(key(family.slab));
            builder(blockTag("fences")).add(key(family.fence));
            builder(blockTag("wooden_fences")).add(key(family.fence));
            builder(blockTag("fence_gates")).add(key(family.fenceGate));
            builder(blockTag("doors")).add(key(family.door));
            builder(blockTag("trapdoors")).add(key(family.trapdoor));
            builder(blockTag("pressure_plates")).add(key(family.pressurePlate));
            builder(blockTag("buttons")).add(key(family.button));
            builder(blockTag("wooden_stairs")).add(key(family.stairs));
            builder(blockTag("wooden_slabs")).add(key(family.slab));
            builder(blockTag("wooden_doors")).add(key(family.door));
            builder(blockTag("wooden_trapdoors")).add(key(family.trapdoor));
            builder(blockTag("wooden_pressure_plates")).add(key(family.pressurePlate));
            builder(blockTag("wooden_buttons")).add(key(family.button));
            builder(blockTag("standing_signs")).add(key(family.standingSign));
            builder(blockTag("wall_signs")).add(key(family.wallSign));
            builder(blockTag("signs")).add(key(family.standingSign), key(family.wallSign));
            builder(blockTag("all_signs")).add(key(family.standingSign), key(family.wallSign));
            builder(blockTag("ceiling_hanging_signs")).add(key(family.ceilingHangingSign));
            builder(blockTag("wall_hanging_signs")).add(key(family.wallHangingSign));
            builder(blockTag("all_hanging_signs")).add(key(family.ceilingHangingSign), key(family.wallHangingSign));
        }
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.DARK_OAK_PLANK_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.DARK_OAK_PLANK_SHELF));
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.WILLOW_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.WILLOW_SHELF));
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.FEVER_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.FEVER_SHELF));
    }

    private static ResourceKey<Block> key(Block block) {
        return ResourceKey.create(Registries.BLOCK, BuiltInRegistries.BLOCK.getKey(block));
    }

    private static TagKey<Block> blockTag(String path) {
        return RedWoodsDataGen.blockTag(path);
    }

    private static TagKey<Block> commonBlockTag(String path) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", path));
    }

    private void addMiningToolTags(Block material, Block variant) {
        var materialState = material.defaultBlockState();
        if (materialState.is(BlockTags.MINEABLE_WITH_AXE)) {
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(variant));
        }
        if (materialState.is(BlockTags.MINEABLE_WITH_HOE)) {
            builder(BlockTags.MINEABLE_WITH_HOE).add(key(variant));
        }
        if (materialState.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            builder(BlockTags.MINEABLE_WITH_PICKAXE).add(key(variant));
        }
        if (materialState.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            builder(BlockTags.MINEABLE_WITH_SHOVEL).add(key(variant));
        }

        // Vanilla tags are not attached to blocks while datagen providers are being evaluated,
        // so testing the material state above does not reliably identify terracotta here.
        // Terracotta and concrete variants must be pickaxe-mineable for normal speed and drops.
        String materialPath = BuiltInRegistries.BLOCK.getKey(material).getPath();
        if (material == Blocks.TERRACOTTA || materialPath.endsWith("_terracotta")
                || Blocks.CONCRETE.asList().contains(material)) {
            builder(BlockTags.MINEABLE_WITH_PICKAXE).add(key(variant));
        }
        if (material == Blocks.RED_MUSHROOM_BLOCK || material == Blocks.BROWN_MUSHROOM_BLOCK
                || material == Blocks.MUSHROOM_STEM) {
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(variant));
        }
        if (Blocks.WOOL.asList().contains(material)) {
            builder(blockTag("sword_efficient")).add(key(variant));
        }
    }
}
