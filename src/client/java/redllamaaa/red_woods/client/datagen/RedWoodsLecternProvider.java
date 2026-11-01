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
import net.minecraft.data.PackOutput;
import redllamaaa.red_woods.ModLecterns;
import redllamaaa.red_woods.Red_woods;

/** Generates block assets and loot tables for every registered lectern variant. */
public final class RedWoodsLecternProvider implements DataProvider {
    private final FabricPackOutput output;

    public RedWoodsLecternProvider(FabricPackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path assets = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve("red_woods");
        Path lootTables = output.getOutputFolder(PackOutput.Target.DATA_PACK).resolve("red_woods/loot_table/blocks");
        List<CompletableFuture<?>> writes = new ArrayList<>();
        for (ModLecterns.Variant variant : ModLecterns.all()) {
            String name = variant.name();
            writes.add(DataProvider.saveStable(cache, blockstate(name), assets.resolve("blockstates/" + name + "_lectern.json")));
            writes.add(DataProvider.saveStable(cache, model(variant), assets.resolve("models/block/" + name + "_lectern.json")));
            writes.add(DataProvider.saveStable(cache, itemModel(name), assets.resolve("items/" + name + "_lectern.json")));
            writes.add(DataProvider.saveStable(cache, lootTable(name), lootTables.resolve(name + "_lectern.json")));
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private static JsonObject blockstate(String name) {
        JsonObject variants = new JsonObject();
        for (String facing : List.of("north", "east", "south", "west")) {
            JsonObject model = new JsonObject();
            model.addProperty("model", Red_woods.id("block/" + name + "_lectern").toString());
            if (facing.equals("east")) model.addProperty("y", 90);
            if (facing.equals("south")) model.addProperty("y", 180);
            if (facing.equals("west")) model.addProperty("y", 270);
            variants.add("facing=" + facing, model);
        }
        JsonObject root = new JsonObject();
        root.add("variants", variants);
        return root;
    }

    private static JsonObject model(ModLecterns.Variant variant) {
        var planksKey = BuiltInRegistries.BLOCK.getKey(variant.planks());
        String planks = planksKey.getNamespace() + ":block/" + planksKey.getPath();
        String lectern = "red_woods:block/" + variant.name() + "_lectern_";
        JsonObject textures = new JsonObject();
        textures.addProperty("particle", lectern + "sides");
        textures.addProperty("bottom", planks);
        textures.addProperty("base", lectern + "base");
        textures.addProperty("front", lectern + "front");
        textures.addProperty("sides", lectern + "sides");
        textures.addProperty("top", lectern + "top");
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/lectern");
        root.add("textures", textures);
        return root;
    }

    private static JsonObject itemModel(String name) {
        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", "red_woods:block/" + name + "_lectern");
        JsonObject root = new JsonObject();
        root.add("model", model);
        return root;
    }

    private static JsonObject lootTable(String name) {
        JsonObject item = new JsonObject();
        item.addProperty("type", "minecraft:item");
        item.addProperty("name", "red_woods:" + name + "_lectern");
        JsonArray entries = new JsonArray();
        entries.add(item);
        JsonObject survivesExplosion = new JsonObject();
        survivesExplosion.addProperty("type", "minecraft:survives_explosion");
        JsonObject pool = new JsonObject();
        pool.add("condition", survivesExplosion);
        pool.add("entries", entries);
        pool.addProperty("rolls", 1);
        JsonArray pools = new JsonArray();
        pools.add(pool);
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:block");
        root.add("pools", pools);
        root.addProperty("random_sequence", "red_woods:blocks/" + name + "_lectern");
        return root;
    }

    @Override
    public String getName() {
        return "RedWoodsLecternProvider";
    }
}
