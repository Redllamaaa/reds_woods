package redllamaaa.red_woods.client.datagen;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.HangingMossBlock;
import redllamaaa.red_woods.ModBlocks;

/** Generates drop tables for blocks whose properties explicitly override their loot table. */
public final class RedWoodsBlockLootProvider implements DataProvider {
    private final FabricPackOutput output;

    public RedWoodsBlockLootProvider(FabricPackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path lootTables = RedWoodsDataGen.blockLootTables(output);
        List<CompletableFuture<?>> writes = new ArrayList<>();
        for (Block block : ModBlocks.lootTableBlocks()) {
            String path = BuiltInRegistries.BLOCK.getKey(block).getPath();
            // These providers also generate the block's special inventory or component-preserving table.
            // Leaves have hand-authored Silk Touch, Fortune, sapling, and stick drops.
            if (block instanceof LeavesBlock || block instanceof HangingMossBlock
                    || path.endsWith("_barrel") || path.endsWith("_beehive")
                    || path.endsWith("_lectern") || path.endsWith("yellow_grass") || path.equals("yellow_bush")) {
                continue;
            }
            String itemPath = path.startsWith("wall_") ? path.substring("wall_".length()) : path;
            JsonArray modifiers = new JsonArray();
            if (block instanceof ChestBlock) {
                JsonObject copyName = new JsonObject();
                copyName.addProperty("type", "minecraft:copy_name");
                copyName.addProperty("source", "block_entity");
                modifiers.add(copyName);
            }
            writes.add(DataProvider.saveStable(cache,
                    RedWoodsDataGen.simpleBlockLootTable("red_woods:" + itemPath,
                            "red_woods:blocks/" + path, modifiers),
                    lootTables.resolve(path + ".json")));
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "RedWoodsBlockLootProvider";
    }
}
