package redllamaaa.red_woods.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import redllamaaa.red_woods.ModBanners;
import redllamaaa.red_woods.ModBlocks;

/** Generates drop tables for blocks whose properties explicitly override their loot table. */
public final class RedWoodsBlockLootProvider extends FabricBlockLootSubProvider {
    public RedWoodsBlockLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        for (Block block : ModBlocks.lootTableBlocks()) {
            // Leaves, moss and yellow plants keep hand-authored shears, Silk Touch, Fortune and sapling drops.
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
        for (ModBanners.Banner banner : ModBanners.all()) {
            add(banner.standing(), createBannerDrop(banner.standing()));
            add(banner.wall(), createBannerDrop(banner.standing()));
        }
    }
}
