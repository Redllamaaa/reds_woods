package redllamaaa.red_woods.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import redllamaaa.red_woods.ModBlocks;
import redllamaaa.red_woods.ModWoods;
import redllamaaa.red_woods.WoodFamily;

public class RedWoodsBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
    public RedWoodsBlockTagProvider(FabricPackOutput output,
                                    CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        for (ModBlocks.StairSlabVariant variant : ModBlocks.stairSlabVariants()) {
            builder(BlockTags.STAIRS).add(variant.stairs());
            builder(BlockTags.SLABS).add(variant.slab());
        }

        for (WoodFamily family : WoodFamily.all()) {
            builder(BlockTags.WOODEN_SHELVES).add(family.shelf);
        }
        builder(BlockTags.WOODEN_SHELVES).add(ModWoods.DARK_OAK_PLANK_SHELF);
    }
}
