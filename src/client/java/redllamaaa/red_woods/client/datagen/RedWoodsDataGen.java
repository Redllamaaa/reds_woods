package redllamaaa.red_woods.client.datagen;

import java.util.List;
import java.nio.file.Path;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.data.PackOutput;
import redllamaaa.red_woods.Red_woods;

/** Shared paths and JSON helpers for generated Red Woods assets. */
final class RedWoodsDataGen {
    private RedWoodsDataGen() {}

    static Path modAssets(FabricPackOutput output) {
        return output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(Red_woods.MOD_ID);
    }

    static JsonObject simpleItemModel(String blockModel) {
        JsonObject model = new JsonObject();
        model.addProperty("type", "minecraft:model");
        model.addProperty("model", blockModel);
        JsonObject root = new JsonObject();
        root.add("model", model);
        return root;
    }

    /** Turns a horizontal blockstate model to face {@code facing}; north is the unrotated default. */
    static void yRot(JsonObject model, String facing) {
        int y = List.of("north", "east", "south", "west").indexOf(facing) * 90;
        if (y > 0) model.addProperty("y", y);
    }
}
