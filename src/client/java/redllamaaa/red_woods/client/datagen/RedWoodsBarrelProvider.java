package redllamaaa.red_woods.client.datagen;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import redllamaaa.red_woods.ModBarrels;
import redllamaaa.red_woods.Red_woods;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;

/** Generates barrel blockstates, models, item models, and loot tables for every registered variant. */
public final class RedWoodsBarrelProvider implements DataProvider {
    private final FabricPackOutput output;

    public RedWoodsBarrelProvider(FabricPackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path assets = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve("red_woods");
        Path data = output.getOutputFolder(PackOutput.Target.DATA_PACK).resolve("red_woods/loot_table/blocks");
        List<CompletableFuture<?>> writes = new ArrayList<>();
        for (ModBarrels.BarrelVariant variant : ModBarrels.all()) {
            String name = variant.name();
            writes.add(DataProvider.saveStable(cache, blockstate(name), assets.resolve("blockstates/" + name + "_barrel.json")));
            writes.add(DataProvider.saveStable(cache, barrelModel(name, false), assets.resolve("models/block/" + name + "_barrel.json")));
            writes.add(DataProvider.saveStable(cache, barrelModel(name, true), assets.resolve("models/block/" + name + "_barrel_open.json")));
            writes.add(DataProvider.saveStable(cache, itemModel(name), assets.resolve("items/" + name + "_barrel.json")));
            writes.add(DataProvider.saveStable(cache, lootTable(name), data.resolve(name + "_barrel.json")));
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private static JsonObject blockstate(String name) {
        JsonObject root = new JsonObject();
        JsonObject variants = new JsonObject();
        for (String facing : List.of("north", "east", "south", "west", "up", "down")) {
            for (boolean open : List.of(false, true)) {
                JsonObject model = new JsonObject();
                model.addProperty("model", Red_woods.id("block/" + name + "_barrel" + (open ? "_open" : "" )).toString());
                if (facing.equals("east")) model.addProperty("y", 90);
                if (facing.equals("south")) model.addProperty("y", 180);
                if (facing.equals("west")) model.addProperty("y", 270);
                if (facing.equals("up")) model.addProperty("x", 90);
                if (facing.equals("down")) model.addProperty("x", 270);
                variants.add("facing=" + facing + ",open=" + open, model);
            }
        }
        root.add("variants", variants);
        return root;
    }

    private static JsonObject barrelModel(String name, boolean open) {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/cube_bottom_top");
        JsonObject textures = new JsonObject();
        String base = "red_woods:block/" + name + "_barrel_";
        textures.addProperty("bottom", base + "bottom");
        textures.addProperty("side", base + "side");
        textures.addProperty("top", base + (open ? "top_open" : "top"));
        root.add("textures", textures);
        return root;
    }

    private static JsonObject itemModel(String name) {
        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", "red_woods:block/" + name + "_barrel");
        JsonObject root = new JsonObject();
        root.add("model", model);
        return root;
    }

    private static JsonObject lootTable(String name) {
        JsonObject item = new JsonObject();
        item.addProperty("type", "minecraft:item");
        item.addProperty("name", "red_woods:" + name + "_barrel");
        JsonArray modifiers = new JsonArray();
        JsonObject copyName = new JsonObject();
        copyName.addProperty("source", "block_entity");
        copyName.addProperty("type", "minecraft:copy_name");
        modifiers.add(copyName);
        item.add("modifier", modifiers);

        JsonArray entries = new JsonArray();
        entries.add(item);
        JsonObject pool = new JsonObject();
        JsonObject survivesExplosion = new JsonObject();
        survivesExplosion.addProperty("type", "minecraft:survives_explosion");
        pool.add("condition", survivesExplosion);
        pool.add("entries", entries);
        pool.addProperty("rolls", 1);

        JsonArray pools = new JsonArray();
        pools.add(pool);
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:block");
        root.add("pools", pools);
        root.addProperty("random_sequence", "red_woods:blocks/" + name + "_barrel");
        return root;
    }

    @Override
    public String getName() {
        return "RedWoodsBarrelProvider";
    }
}
