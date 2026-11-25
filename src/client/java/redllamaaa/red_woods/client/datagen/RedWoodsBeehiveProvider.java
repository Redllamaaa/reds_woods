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
import redllamaaa.red_woods.ModBeehives;
import redllamaaa.red_woods.Red_woods;

/** Generates block assets and loot tables for every registered beehive variant. */
public final class RedWoodsBeehiveProvider implements DataProvider {
    private final FabricPackOutput output;

    public RedWoodsBeehiveProvider(FabricPackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path assets = RedWoodsDataGen.modAssets(output);
        Path lootTables = RedWoodsDataGen.blockLootTables(output);
        List<CompletableFuture<?>> writes = new ArrayList<>();
        for (ModBeehives.Variant variant : ModBeehives.all()) {
            String name = variant.name();
            writes.add(DataProvider.saveStable(cache, blockstate(name), assets.resolve("blockstates/" + name + "_beehive.json")));
            writes.add(DataProvider.saveStable(cache, blockModel(name, false), assets.resolve("models/block/" + name + "_beehive_empty.json")));
            writes.add(DataProvider.saveStable(cache, blockModel(name, true), assets.resolve("models/block/" + name + "_beehive_honey.json")));
            writes.add(DataProvider.saveStable(cache, itemModel(name), assets.resolve("items/" + name + "_beehive.json")));
            writes.add(DataProvider.saveStable(cache, lootTable(name), lootTables.resolve(name + "_beehive.json")));
        }
        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    private static JsonObject blockstate(String name) {
        JsonObject variants = new JsonObject();
        for (String facing : List.of("north", "east", "south", "west")) {
            for (int honey = 0; honey <= 5; honey++) {
                JsonObject model = new JsonObject();
                model.addProperty("model", Red_woods.id("block/" + name + "_beehive_" + (honey == 5 ? "honey" : "empty")).toString());
                if (facing.equals("east")) model.addProperty("y", 90);
                if (facing.equals("south")) model.addProperty("y", 180);
                if (facing.equals("west")) model.addProperty("y", 270);
                variants.add("facing=" + facing + ",honey_level=" + honey, model);
            }
        }
        JsonObject root = new JsonObject();
        root.add("variants", variants);
        return root;
    }

    private static JsonObject blockModel(String name, boolean honey) {
        JsonObject textures = new JsonObject();
        textures.addProperty("bottom", texture(name, "end"));
        textures.addProperty("top", texture(name, "end"));
        textures.addProperty("side", texture(name, "side"));
        textures.addProperty("particle", texture(name, "side"));
        textures.addProperty("front", texture(name, honey ? "front_honey" : "front"));
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/orientable_with_bottom");
        root.add("textures", textures);
        return root;
    }

    private static String texture(String wood, String part) {
        return "red_woods:block/" + wood + "_beehive_" + part;
    }

    private static JsonObject itemModel(String name) {
        JsonObject honeyModel = new JsonObject();
        honeyModel.addProperty("type", "minecraft:model");
        honeyModel.addProperty("model", "red_woods:block/" + name + "_beehive_honey");
        JsonObject caseValue = new JsonObject();
        caseValue.add("model", honeyModel);
        caseValue.addProperty("when", "5");
        JsonArray cases = new JsonArray();
        cases.add(caseValue);
        JsonObject fallback = new JsonObject();
        fallback.addProperty("type", "minecraft:model");
        fallback.addProperty("model", "red_woods:block/" + name + "_beehive_empty");
        JsonObject select = new JsonObject();
        select.addProperty("type", "minecraft:select");
        select.addProperty("block_state_property", "honey_level");
        select.add("cases", cases);
        select.add("fallback", fallback);
        select.addProperty("property", "minecraft:block_state");
        JsonObject root = new JsonObject();
        root.add("model", select);
        return root;
    }

    private static JsonObject lootTable(String name) {
        JsonObject silkItem = new JsonObject();
        silkItem.addProperty("type", "minecraft:item");
        JsonObject silkTouchEnchant = new JsonObject();
        silkTouchEnchant.addProperty("enchantments", "minecraft:silk_touch");
        JsonObject silkTouchLevel = new JsonObject();
        silkTouchLevel.addProperty("min", 1);
        silkTouchEnchant.add("levels", silkTouchLevel);
        JsonArray enchantments = new JsonArray();
        enchantments.add(silkTouchEnchant);
        JsonObject toolPredicates = new JsonObject();
        toolPredicates.add("minecraft:enchantments", enchantments);
        JsonObject toolPredicate = new JsonObject();
        toolPredicate.add("predicates", toolPredicates);
        JsonObject silkTouchCondition = new JsonObject();
        silkTouchCondition.addProperty("type", "minecraft:match_tool");
        silkTouchCondition.add("predicate", toolPredicate);
        silkItem.add("condition", silkTouchCondition);
        silkItem.addProperty("name", "red_woods:" + name + "_beehive");
        JsonObject copyBees = new JsonObject();
        copyBees.addProperty("type", "minecraft:copy_components");
        copyBees.addProperty("source", "block_entity");
        JsonArray components = new JsonArray();
        components.add("minecraft:bees");
        copyBees.add("include", components);
        JsonObject copyHoneyState = new JsonObject();
        copyHoneyState.addProperty("type", "minecraft:copy_state");
        copyHoneyState.addProperty("block", "red_woods:" + name + "_beehive");
        JsonArray properties = new JsonArray();
        properties.add("honey_level");
        copyHoneyState.add("properties", properties);
        JsonArray modifiers = new JsonArray();
        modifiers.add(copyBees);
        modifiers.add(copyHoneyState);
        silkItem.add("modifier", modifiers);

        JsonObject normalItem = new JsonObject();
        normalItem.addProperty("type", "minecraft:item");
        normalItem.addProperty("name", "red_woods:" + name + "_beehive");
        JsonObject survivesExplosion = new JsonObject();
        survivesExplosion.addProperty("type", "minecraft:survives_explosion");
        normalItem.add("condition", survivesExplosion);
        JsonObject alternatives = new JsonObject();
        alternatives.addProperty("type", "minecraft:alternatives");
        JsonArray children = new JsonArray();
        children.add(silkItem);
        children.add(normalItem);
        alternatives.add("children", children);
        JsonArray entries = new JsonArray();
        entries.add(alternatives);
        JsonObject pool = new JsonObject();
        pool.add("entries", entries);
        pool.addProperty("rolls", 1);
        JsonArray pools = new JsonArray();
        pools.add(pool);
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:block");
        root.add("pools", pools);
        root.addProperty("random_sequence", "red_woods:blocks/" + name + "_beehive");
        return root;
    }

    @Override
    public String getName() {
        return "RedWoodsBeehiveProvider";
    }
}
