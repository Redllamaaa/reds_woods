package redllamaaa.red_woods.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import redllamaaa.red_woods.ModBlocks;
import redllamaaa.red_woods.ModChests;
import redllamaaa.red_woods.ModBarrels;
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
            builder(BlockTags.STAIRS).add(key(variant.stairs()));
            builder(BlockTags.SLABS).add(key(variant.slab()));
            addMiningToolTags(variant.material(), variant.stairs());
            addMiningToolTags(variant.material(), variant.slab());
        }
        for (ModBlocks.WallVariant variant : ModBlocks.wallVariants()) {
            builder(BlockTags.WALLS).add(key(variant.wall()));
            addMiningToolTags(variant.material(), variant.wall());
        }
        builder(TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace("saplings")))
                .add(key(ModWoods.WILLOW_SAPLING));
        for (Block chest : ModChests.blocks()) {
            builder(ModChests.CHEST_BLOCKS).add(key(chest));
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(chest));
            builder(BlockTags.GUARDED_BY_PIGLINS).add(key(chest));
            builder(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "chests"))).add(key(chest));
            builder(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "wooden_chests"))).add(key(chest));
        }
        for (Block barrel : ModBarrels.blocks()) {
            builder(BlockTags.MINEABLE_WITH_AXE).add(key(barrel));
            builder(BlockTags.GUARDED_BY_PIGLINS).add(key(barrel));
            builder(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "barrels"))).add(key(barrel));
            builder(TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("c", "wooden_barrels"))).add(key(barrel));
        }

        for (WoodFamily family : WoodFamily.all()) {
            for (Block block : java.util.List.of(
                    family.log, family.strippedLog, family.wood, family.strippedWood, family.planks,
                    family.stairs, family.slab, family.fence, family.fenceGate, family.door, family.trapdoor,
                    family.pressurePlate, family.button, family.standingSign, family.wallSign,
                    family.ceilingHangingSign, family.wallHangingSign, family.shelf)) {
                builder(BlockTags.MINEABLE_WITH_AXE).add(key(block));
            }
            builder(BlockTags.WOODEN_SHELVES).add(key(family.shelf));
        }
        builder(BlockTags.MINEABLE_WITH_AXE).add(key(ModWoods.DARK_OAK_PLANK_SHELF));
        builder(BlockTags.WOODEN_SHELVES).add(key(ModWoods.DARK_OAK_PLANK_SHELF));
    }

    private static ResourceKey<Block> key(Block block) {
        return ResourceKey.create(Registries.BLOCK, BuiltInRegistries.BLOCK.getKey(block));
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
        // Terracotta stairs, slabs, and walls must be pickaxe-mineable for normal speed and drops.
        String materialPath = BuiltInRegistries.BLOCK.getKey(material).getPath();
        if (material == Blocks.TERRACOTTA || materialPath.endsWith("_terracotta")) {
            builder(BlockTags.MINEABLE_WITH_PICKAXE).add(key(variant));
        }
    }
}
