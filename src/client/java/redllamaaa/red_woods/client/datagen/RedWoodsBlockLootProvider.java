package redllamaaa.red_woods.client.datagen;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.AbstractBannerBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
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
import redllamaaa.red_woods.WoodFamily;

/** Generates drop tables for blocks whose properties explicitly override their loot table. */
public final class RedWoodsBlockLootProvider extends FabricBlockLootSubProvider {
    public RedWoodsBlockLootProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        for (Block block : ModBlocks.lootTableBlocks()) {
            // Leaves, moss and yellow plants keep hand-authored shears, Silk Touch, Fortune and sapling drops.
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
            // Leaves keep their hand-authored drop tables; everything else in a family is a plain drop.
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
        }
        // Willow and fever leaves are hand-authored in src/main/resources; the rest use the same sapling chances.
        Map<WoodFamily, Block> leafSaplings = Map.of(
                ModWoods.PINK_JACARANDA, ModWoods.PINK_JACARANDA_SAPLING,
                ModWoods.BLUE_TIMBER_PINE, ModWoods.BLUE_TIMBER_PINE_SAPLING,
                ModWoods.PALO_VERDE, ModWoods.PALO_VERDE_SAPLING,
                ModWoods.WISTERIA, ModWoods.WISTERIA_SAPLING);
        leafSaplings.forEach((f, sapling) ->
                add(f.leaves, createLeavesDrops(f.leaves, sapling, 0.025F, 0.03125F, 0.041666668F, 0.05F)));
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
