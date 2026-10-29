package redllamaaa.red_woods.client.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import redllamaaa.red_woods.ModChests;

public final class RedWoodsItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
    public RedWoodsItemTagProvider(FabricPackOutput output,
                                   CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        var variants = builder(ModChests.CHEST_VARIANTS);
        for (ModChests.ChestVariant variant : ModChests.all()) {
            variants.add(key(variant.block().asItem()));
        }
        builder(ModChests.CHEST_ITEMS).add(key(Items.CHEST)).addTag(ModChests.CHEST_VARIANTS);
        builder(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "chests")))
                .addTag(ModChests.CHEST_ITEMS);
        builder(TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "wooden_chests")))
                .addTag(ModChests.CHEST_ITEMS);
    }

    private static ResourceKey<Item> key(Item item) {
        return ResourceKey.create(Registries.ITEM, BuiltInRegistries.ITEM.getKey(item));
    }
}
