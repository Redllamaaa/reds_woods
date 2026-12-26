package redllamaaa.red_woods.client.datagen;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import redllamaaa.red_woods.ModBanners;
import redllamaaa.red_woods.ModBlocks;
import redllamaaa.red_woods.ModBookshelves;
import redllamaaa.red_woods.ModHydrangeas;
import redllamaaa.red_woods.ModWoods;
import redllamaaa.red_woods.Red_woods;
import redllamaaa.red_woods.WoodFamily;

/** Generates drop tables for blocks whose properties explicitly override their loot table. */
public final class RedWoodsBlockLootProvider extends FabricBlockLootSubProvider {
    public RedWoodsBlockLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        Set<Block> generatedLeaves = new HashSet<>();
        for (Block block : ModBlocks.lootTableBlocks()) {
            // Family leaves are generated below; willow, fever and speckled willow leaves, moss and yellow plants
            // keep hand-authored tables in src/main/resources.
            if (block == ModWoods.WISTERIA_VINES) {
                continue;
            }
            if (block instanceof LeavesBlock || block instanceof HangingMossBlock || block instanceof AbstractBannerBlock
                    || block == ModBlocks.SHORT_YELLOW_GRASS || block == ModBlocks.TALL_YELLOW_GRASS
                    || block == ModBlocks.YELLOW_BUSH) {
                continue;
            }
            if (block instanceof SlabBlock) {
                add(block, createSlabItemTable(block));
            } else if (block instanceof ChestBlock || block instanceof BarrelBlock) {
                add(block, createNameableBlockEntityTable(block));
            } else if (block instanceof BeehiveBlock) {
                add(block, createBeeHiveDrop(block));
            } else {
                dropSelf(block);
            }
        }
        for (WoodFamily f : WoodFamily.all()) {
            // Willow and fever leaves are hand-authored in src/main/resources; other leaves drop <name>_sapling.
            for (Block block : List.of(f.planks, f.stairs, f.fence, f.fenceGate, f.trapdoor, f.pressurePlate, f.button)) {
                dropSelf(block);
            }
            f.logBlocks().forEach(this::dropSelf);
            add(f.slab, createSlabItemTable(f.slab));
            add(f.door, createDoorTable(f.door));
            add(f.standingSign, createSingleItemTable(f.signItem));
            add(f.wallSign, createSingleItemTable(f.signItem));
            add(f.ceilingHangingSign, createSingleItemTable(f.hangingSignItem));
            add(f.wallHangingSign, createSingleItemTable(f.hangingSignItem));
            if (f.leaves != null && f != ModWoods.WILLOW && f != ModWoods.FEVER) {
                Block sapling = BuiltInRegistries.BLOCK.getOptional(Red_woods.id(f.name + "_sapling"))
                        .orElseThrow(() -> new IllegalStateException("No red_woods:" + f.name + "_sapling for " + f.name + " leaves"));
                add(f.leaves, createLeavesDrops(f.leaves, sapling, 0.025F, 0.03125F, 0.041666668F, 0.05F));
                generatedLeaves.add(f.leaves);
            }
        }
        // Pure leaves drop themselves to shears or silk touch, and otherwise what their vanilla leaves drop.
        for (ModBlocks.PureLeaves leaves : ModBlocks.pureLeaves()) {
            Block source = leaves.source();
            Block block = leaves.block();
            if (source == Blocks.OAK_LEAVES) {
                add(block, createOakLeavesDrops(block, Blocks.OAK_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
            } else if (source == Blocks.DARK_OAK_LEAVES) {
                add(block, createOakLeavesDrops(block, Blocks.DARK_OAK_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
            } else if (source == Blocks.ACACIA_LEAVES) {
                add(block, createLeavesDrops(block, Blocks.ACACIA_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
            } else if (source == Blocks.JUNGLE_LEAVES) {
                add(block, createLeavesDrops(block, Blocks.JUNGLE_SAPLING, 0.025F, 0.027777778F, 0.03125F, 0.041666668F, 0.1F));
            } else if (source == Blocks.MANGROVE_LEAVES) {
                add(block, createMangroveLeavesDrops(block));
            } else {
                throw new IllegalStateException("No drops defined for the pure copy of " + source);
            }
            generatedLeaves.add(block);
        }
        // Leaves skipped above drop nothing unless src/main/resources has their table: fail datagen instead.
        for (Block block : ModBlocks.lootTableBlocks()) {
            if (block instanceof LeavesBlock && !generatedLeaves.contains(block)) {
                String table = "/data/red_woods/loot_table/blocks/" + BuiltInRegistries.BLOCK.getKey(block).getPath() + ".json";
                if (RedWoodsBlockLootProvider.class.getResource(table) == null) {
                    throw new IllegalStateException("Leaves have no loot table: add src/main/resources" + table);
                }
            }
        }
        addNetherVinesDropTable(ModWoods.WISTERIA_VINES, ModWoods.WISTERIA_VINES_PLANT);
        // The sapling has no item of its own: it drops the black bamboo.
        add(ModWoods.BLACK_BAMBOO_SAPLING, createSingleItemTable(ModWoods.BLACK_BAMBOO_STALK));
        for (ModBookshelves.Variant bookshelf : ModBookshelves.all()) {
            add(bookshelf.chiseledBlock(), createSilkTouchOnlyTable(bookshelf.chiseledBlock()));
        }
        for (Block potted : ModHydrangeas.pottedAll()) {
            add(potted, createPotFlowerItemTable(((FlowerPotBlock) potted).getPotted()));
        }
        for (ModBanners.Banner banner : ModBanners.all()) {
            add(banner.standing(), createBannerDrop(banner.standing()));
            add(banner.wall(), createBannerDrop(banner.standing()));
        }
    }
}
