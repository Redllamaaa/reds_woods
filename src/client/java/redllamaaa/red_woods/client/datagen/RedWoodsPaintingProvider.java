package redllamaaa.red_woods.client.datagen;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import redllamaaa.red_woods.ModPaintings;
import redllamaaa.red_woods.Red_woods;

/**
 * Writes {@code data/red_woods/painting_variant/<name>.json} for every custom painting and adds them to
 * {@code minecraft:painting_variant/placeable}. Title and author are translate keys; the lang entries live in the hand-written en_us.json.
 */
public final class RedWoodsPaintingProvider implements DataProvider {
    private final FabricPackOutput output;

    public RedWoodsPaintingProvider(FabricPackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        if (ModPaintings.all().isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        Path data = output.getOutputFolder(PackOutput.Target.DATA_PACK);
        List<CompletableFuture<?>> writes = new ArrayList<>();
        JsonArray placeable = new JsonArray();
        for (ModPaintings.Painting painting : ModPaintings.all()) {
            String id = Red_woods.MOD_ID + ":" + painting.name();
            JsonObject json = new JsonObject();
            json.addProperty("asset_id", id);
            json.addProperty("width", painting.width());
            json.addProperty("height", painting.height());
            json.add("title", translatable("painting." + Red_woods.MOD_ID + "." + painting.name() + ".title", "yellow"));
            json.add("author", translatable("painting." + Red_woods.MOD_ID + "." + painting.name() + ".author", "gray"));
            writes.add(DataProvider.saveStable(cache, json,
                    data.resolve(Red_woods.MOD_ID + "/painting_variant/" + painting.name() + ".json")));
            placeable.add(id);
        }
        JsonObject tag = new JsonObject();
        tag.addProperty("replace", false);
        tag.add("values", placeable);
        writes.add(DataProvider.saveStable(cache, tag, data.resolve("minecraft/tags/painting_variant/placeable.json")));
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private static JsonObject translatable(String key, String color) {
        JsonObject component = new JsonObject();
        component.addProperty("color", color);
        component.addProperty("translate", key);
        return component;
    }

    @Override
    public String getName() {
        return "Red Woods paintings";
    }
}
