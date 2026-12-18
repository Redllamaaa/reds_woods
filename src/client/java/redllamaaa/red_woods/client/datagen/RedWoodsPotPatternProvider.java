package redllamaaa.red_woods.client.datagen;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import redllamaaa.red_woods.ModPotteryPatterns;
import redllamaaa.red_woods.Red_woods;

/** Writes {@code data/red_woods/decorated_pot_pattern/<name>.json} for every custom pottery pattern. */
public final class RedWoodsPotPatternProvider implements DataProvider {
    private final FabricPackOutput output;

    public RedWoodsPotPatternProvider(FabricPackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path data = output.getOutputFolder(PackOutput.Target.DATA_PACK).resolve(Red_woods.MOD_ID);
        List<CompletableFuture<?>> writes = new ArrayList<>();
        for (ModPotteryPatterns.Pattern pattern : ModPotteryPatterns.all()) {
            JsonObject json = new JsonObject();
            json.addProperty("asset_id", Red_woods.MOD_ID + ":" + pattern.name() + "_pottery_pattern");
            writes.add(DataProvider.saveStable(cache, json, data.resolve("decorated_pot_pattern/" + pattern.name() + ".json")));
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Red Woods pot patterns";
    }
}
