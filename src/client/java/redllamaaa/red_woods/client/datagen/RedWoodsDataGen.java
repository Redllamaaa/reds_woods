package redllamaaa.red_woods.client.datagen;

import java.nio.file.Path;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import redllamaaa.red_woods.Red_woods;

/** Shared paths and registry-key helpers for generated Red Woods data. */
final class RedWoodsDataGen {
    private RedWoodsDataGen() {}

    static Path modAssets(FabricPackOutput output) {
        return output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(Red_woods.MOD_ID);
    }

    static Path blockLootTables(FabricPackOutput output) {
        return output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve(Red_woods.MOD_ID + "/loot_table/blocks");
    }

    static ResourceKey<Block> blockKey(Block block) {
        return ResourceKey.create(Registries.BLOCK, BuiltInRegistries.BLOCK.getKey(block));
    }

    static ResourceKey<Item> itemKey(Item item) {
        return ResourceKey.create(Registries.ITEM, BuiltInRegistries.ITEM.getKey(item));
    }

    static TagKey<Block> blockTag(String path) {
        return TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(path));
    }

    static TagKey<Block> blockTag(String namespace, String path) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(namespace, path));
    }

    static TagKey<Item> itemTag(String path) {
        return TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace(path));
    }

    static TagKey<Item> itemTag(String namespace, String path) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(namespace, path));
    }

    static JsonObject simpleItemModel(String blockModel) {
        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", blockModel);
        JsonObject root = new JsonObject();
        root.add("model", model);
        return root;
    }

    /** Creates the common one-item block loot table, optionally applying item modifiers. */
    static JsonObject simpleBlockLootTable(String itemId, String sequenceId, JsonArray modifiers) {
        JsonObject item = new JsonObject();
        item.addProperty("type", "minecraft:item");
        item.addProperty("name", itemId);
        if (modifiers != null && !modifiers.isEmpty()) {
            item.add("modifier", modifiers);
        }

        JsonArray entries = new JsonArray();
        entries.add(item);
        JsonObject pool = new JsonObject();
        JsonObject condition = new JsonObject();
        condition.addProperty("type", "minecraft:survives_explosion");
        pool.add("condition", condition);
        pool.add("entries", entries);
        pool.addProperty("rolls", 1);

        JsonArray pools = new JsonArray();
        pools.add(pool);
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:block");
        root.add("pools", pools);
        root.addProperty("random_sequence", sequenceId);
        return root;
    }
}
