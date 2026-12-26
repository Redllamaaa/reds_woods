package redllamaaa.red_woods.client.datagen;

import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import java.util.List;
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
            addDyedTag(variant.material(), variant.stairs());
            addDyedTag(variant.material(), variant.slab());
        }
        for (ModBlocks.Variant variant : ModBlocks.stairVariants()) {
            builder(BlockTags.STAIRS).add(key(variant.block()));
            addMiningToolTags(variant.material(), variant.block());
        }
        for (ModBlocks.Variant variant : ModBlocks.fenceVariants()) {
            builder(BlockTags.FENCES).add(key(variant.block()));
            builder(commonBlockTag("fences")).add(key(variant.block()));
            builder(commonBlockTag("fences/nether_brick")).add(key(variant.block()));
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
            addDyedTag(variant.material(), variant.block());
            if (Blocks.WOOL.asList().contains(variant.material())) {
                builder(BlockTags.SHEARS_MAJOR_BREAKING_SPEED).add(key(variant.block()));
            }
        }
        builder(BlockTags.CLIMBABLE).add(key(ModWoods.WISTERIA_VINES), key(ModWoods.WISTERIA_VINES_PLANT));
        // wisteria vines behave like vanilla vines
        builder(BlockTags.SWORD_EFFICIENT).add(key(ModWoods.WISTERIA_VINES), key(ModWoods.WISTERIA_VINES_PLANT));
        builder(BlockTags.SHEARS_MINOR_BREAKING_SPEED).add(key(ModWoods.WISTERIA_VINES), key(ModWoods.WISTERIA_VINES_PLANT));
        builder(BlockTags.CAN_GLIDE_THROUGH).add(key(ModWoods.WISTERIA_VINES), key(ModWoods.WISTERIA_VINES_PLANT));
        builder(BlockTags.SAPLINGS)
                .add(key(ModWoods.WILLOW_SAPLING), key(ModWoods.FEVER_SAPLING),
                        key(ModWoods.PINK_JACARANDA_SAPLING), key(ModWoods.BLUE_TIMBER_PINE_SAPLING), key(ModWoods.PALO_VERDE_SAPLING), key(ModWoods.WISTERIA_SAPLING));
        builder(BlockTags.MINEABLE_WITH_HOE)
                .add(key(ModBlocks.ORANGE_MOSS), key(ModBlocks.ORANGE_MOSS_CARPET));
        builder(BlockTags.WASHED_AWAY_BY_FLUIDS).add(key(ModBlocks.ORANGE_MOSS_CARPET),
                key(ModBlocks.HANGING_MOSS), key(ModBlocks.HANGING_PEAT_MOSS), key(ModBlocks.SHORT_YELLOW_GRASS),
                key(ModBlocks.TALL_YELLOW_GRASS), key(ModBlocks.YELLOW_BUSH));
        for (TagKey<Block> tag : List.of(BlockTags.REPLACEABLE, BlockTags.REPLACEABLE_BY_TREES, BlockTags.REPLACEABLE_BY_MUSHROOMS)) {
            builder(tag).add(key(ModBlocks.SHORT_YELLOW_GRASS), key(ModBlocks.TALL_YELLOW_GRASS),
                    key(ModBlocks.YELLOW_BUSH));
        }
        builder(BlockTags.EDIBLE_FOR_SHEEP).add(key(ModBlocks.SHORT_YELLOW_GRASS),
                key(ModBlocks.TALL_YELLOW_GRASS));
        builder(BlockTags.MOSS_BLOCKS).add(key(ModBlocks.ORANGE_MOSS));
        builder(BlockTags.SUPPORTS_SMALL_DRIPLEAF).add(key(ModBlocks.ORANGE_MOSS));
        builder(BlockTags.LEAVES).add(key(ModWoods.WILLOW.leaves), key(ModWoods.WILLOW_LEAVES_SPECKLED),
                key(ModWoods.FEVER.leaves), key(ModWoods.PINK_JACARANDA.leaves),
                key(ModWoods.BLUE_TIMBER_PINE.leaves), key(ModWoods.PALO_VERDE.leaves), key(ModWoods.WISTERIA.leaves));
        for (ModBlocks.PureLeaves leaves : ModBlocks.pureLeaves()) {
            builder(BlockTags.LEAVES).add(key(leaves.block()));
            if (leaves.source() == Blocks.MANGROVE_LEAVES) {
                builder(BlockTags.SUPPORTS_HANGING_MANGROVE_PROPAGULE).add(key(leaves.block()));
                builder(BlockTags.MANGROVE_LOGS_CAN_GROW_THROUGH).add(key(leaves.block()));
            }
        }
        for (ModBookshelves.Variant bookshelf : ModBookshelves.all()) {
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(bookshelf.block()));
            builder(BlockTags.ENCHANTMENT_POWER_PROVIDER).add(key(bookshelf.block()));
            builder(blockTag("wooden_bookshelves")).add(key(bookshelf.block()));
            builder(commonBlockTag("bookshelves")).add(key(bookshelf.block()));
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(bookshelf.chiseledBlock()));
        }
        for (Block chest : ModChests.blocks()) {
            builder(ModChests.CHEST_BLOCKS).add(key(chest));
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(chest));
            builder(BlockTags.GUARDED_BY_PIGLINS).add(key(chest));
            builder(commonBlockTag("chests")).add(key(chest));
            builder(commonBlockTag("wooden_chests")).add(key(chest));
            builder(commonBlockTag("chests/wooden")).add(key(chest));
        }
        for (Block barrel : ModBarrels.blocks()) {
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(barrel));
            builder(BlockTags.GUARDED_BY_PIGLINS).add(key(barrel));
            builder(commonBlockTag("barrels")).add(key(barrel));
            builder(commonBlockTag("wooden_barrels")).add(key(barrel));
            builder(commonBlockTag("barrels/wooden")).add(key(barrel));
        }
        for (Block table : ModCraftingTables.blocks()) {
            builder(ModCraftingTables.TABLE_BLOCKS).add(key(table));
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(table));
            builder(commonBlockTag("crafting_tables")).add(key(table));
            builder(commonBlockTag("player_workstations/crafting_tables")).add(key(table));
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
            builder(BlockTags.BEE_ATTRACTIVE).add(key(flower));
            builder(commonBlockTag("flowers")).add(key(flower));
            builder(commonBlockTag("flowers/small")).add(key(flower));
        }
        for (Block pot : ModHydrangeas.pottedAll()) {
            builder(BlockTags.FLOWER_POTS).add(key(pot));
        }

        for (WoodFamily family : WoodFamily.all()) {
            for (Block block : java.util.List.of(
                    family.log, family.strippedLog, family.planks,
                    family.stairs, family.slab, family.fence, family.fenceGate, family.door, family.trapdoor,
                    family.pressurePlate, family.button, family.standingSign, family.wallSign,
                    family.ceilingHangingSign, family.wallHangingSign)) {
                builder(BlockTags.MINEABLE_WITH_AXE).add(key(block));
            }
            family.logBlocks().forEach(block -> {
                builder(BlockTags.MINEABLE_WITH_AXE).add(key(block));
                builder(blockTag("logs_that_burn")).add(key(block));
            });
            if (family.leaves != null) {
                builder(BlockTags.MINEABLE_WITH_HOE).add(key(family.leaves));
            }
            builder(BlockTags.PLANKS).add(key(family.planks));
            builder(BlockTags.WOODEN_FENCES).add(key(family.fence));
            builder(commonBlockTag("fences")).add(key(family.fence));
            builder(commonBlockTag("fences/wooden")).add(key(family.fence));
            builder(BlockTags.FENCE_GATES).add(key(family.fenceGate));
            builder(commonBlockTag("fence_gates")).add(key(family.fenceGate));
            builder(commonBlockTag("fence_gates/wooden")).add(key(family.fenceGate));
            builder(commonBlockTag("stripped_logs")).add(key(family.strippedLog));
            if (family.strippedWood != null) {
                builder(commonBlockTag("stripped_woods")).add(key(family.strippedWood));
            }
            builder(BlockTags.WOODEN_STAIRS).add(key(family.stairs));
            builder(BlockTags.WOODEN_SLABS).add(key(family.slab));
            builder(BlockTags.WOODEN_DOORS).add(key(family.door));
            builder(BlockTags.WOODEN_TRAPDOORS).add(key(family.trapdoor));
            builder(BlockTags.WOODEN_PRESSURE_PLATES).add(key(family.pressurePlate));
            builder(BlockTags.WOODEN_BUTTONS).add(key(family.button));
            builder(BlockTags.STANDING_SIGNS).add(key(family.standingSign));
            builder(BlockTags.WALL_SIGNS).add(key(family.wallSign));
            builder(BlockTags.CEILING_HANGING_SIGNS).add(key(family.ceilingHangingSign));
            builder(BlockTags.WALL_HANGING_SIGNS).add(key(family.wallHangingSign));
        }
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.DARK_OAK_PLANK_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.DARK_OAK_PLANK_SHELF));
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.WILLOW_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.WILLOW_SHELF));
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.FEVER_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.FEVER_SHELF));
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.BLACK_BAMBOO_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.BLACK_BAMBOO_SHELF));
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.BLACK_BAMBOO_STALK));
        // bamboo only survives on blocks in this tag, including its own sapling and stalks
        builder(BlockTags.SWORD_INSTANTLY_MINES).add(key(ModWoods.BLACK_BAMBOO_STALK), key(ModWoods.BLACK_BAMBOO_SAPLING));
        builder(BlockTags.BAMBOO_BLOCKS).add(key(ModWoods.BLACK_BAMBOO.log), key(ModWoods.BLACK_BAMBOO.strippedLog));
        builder(BlockTags.SUPPORTS_BAMBOO).add(key(ModWoods.BLACK_BAMBOO_STALK), key(ModWoods.BLACK_BAMBOO_SAPLING));
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.BLACK_BAMBOO_MOSAIC));
        // mod blocks have no tags attached while datagen runs, so addMiningToolTags cannot see the mosaic's axe tag
        for (ModBlocks.StairSlabVariant mosaic : ModBlocks.stairSlabVariants()) {
            if (mosaic.material() == ModWoods.BLACK_BAMBOO_MOSAIC) {
                builder(BlockTags.MINEABLE_WITH_AXE).add(key(mosaic.stairs()), key(mosaic.slab()));
                builder(BlockTags.WOODEN_STAIRS).add(key(mosaic.stairs()));
                builder(BlockTags.WOODEN_SLABS).add(key(mosaic.slab()));
            }
        }
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.PINK_JACARANDA_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.PINK_JACARANDA_SHELF));
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.BLUE_TIMBER_PINE_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.BLUE_TIMBER_PINE_SHELF));
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.PALO_VERDE_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.PALO_VERDE_SHELF));
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.WISTERIA_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.WISTERIA_SHELF));
    }

    /** Colour of a dyed wool, concrete or terracotta material, or null (plain terracotta is undyed). */
    static String dyeColor(Block material) {
        String path = BuiltInRegistries.BLOCK.getKey(material).getPath();
        for (String suffix : List.of("_wool", "_concrete", "_terracotta")) {
            if (path.endsWith(suffix)) {
                return path.substring(0, path.length() - suffix.length());
            }
        }
        return null;
    }

    private void addDyedTag(Block material, Block variant) {
        String color = dyeColor(material);
        if (color != null) {
            builder(commonBlockTag("dyed/" + color)).add(key(variant));
        }
    }

    private static ResourceKey<Block> key(Block block) {
        return ResourceKey.create(Registries.BLOCK, BuiltInRegistries.BLOCK.getKey(block));
    }

    private static TagKey<Block> blockTag(String path) {
        return TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(path));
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
        // Anything that needs the right tool to drop (terracotta, concrete, basalt, stone, brick...) is a pickaxe block.
        if (materialState.requiresCorrectToolForDrops()) {
            builder(BlockTags.MINEABLE_WITH_PICKAXE).add(key(variant));
        }
        if (material == Blocks.RED_MUSHROOM_BLOCK || material == Blocks.BROWN_MUSHROOM_BLOCK
                || material == Blocks.MUSHROOM_STEM) {
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(variant));
        }
        if (Blocks.WOOL.asList().contains(material)) {
            builder(BlockTags.SWORD_EFFICIENT).add(key(variant));
        }
    }
}
