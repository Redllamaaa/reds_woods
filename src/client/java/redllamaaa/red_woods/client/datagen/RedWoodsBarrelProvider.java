package redllamaaa.red_woods.client.datagen;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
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
        Path assets = RedWoodsDataGen.modAssets(output);
        Path data = RedWoodsDataGen.blockLootTables(output);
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
                // The model's opening is on its top face, so tip it toward the
                // horizontal facing before applying the north/east/south/west turn.
                if (List.of("north", "east", "south", "west").contains(facing)) model.addProperty("x", 90);
                if (facing.equals("east")) model.addProperty("y", 90);
                if (facing.equals("south")) model.addProperty("y", 180);
                if (facing.equals("west")) model.addProperty("y", 270);
                if (facing.equals("down")) model.addProperty("x", 180);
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
        return RedWoodsDataGen.simpleItemModel("red_woods:block/" + name + "_barrel");
    }

    private static JsonObject lootTable(String name) {
        JsonArray modifiers = new JsonArray();
        JsonObject copyName = new JsonObject();
        copyName.addProperty("source", "block_entity");
        copyName.addProperty("type", "minecraft:copy_name");
        modifiers.add(copyName);
        return RedWoodsDataGen.simpleBlockLootTable("red_woods:" + name + "_barrel",
                "red_woods:blocks/" + name + "_barrel", modifiers);
    }

    @Override
    public String getName() {
        return "RedWoodsBarrelProvider";
    }
}
