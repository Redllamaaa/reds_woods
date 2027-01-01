package redllamaaa.red_woods.client.datagen;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.BredAnimalsTrigger;
import net.minecraft.advancements.triggers.ConsumeItemTrigger;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.ImpossibleTrigger;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.triggers.TameAnimalTrigger;
import net.minecraft.advancements.triggers.TradeTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import redllamaaa.red_woods.ModBarrels;
import redllamaaa.red_woods.ModBeehives;
import redllamaaa.red_woods.ModBookshelves;
import redllamaaa.red_woods.ModChests;
import redllamaaa.red_woods.ModCraftingTables;
import redllamaaa.red_woods.ModEntities;
import redllamaaa.red_woods.ModFoods;
import redllamaaa.red_woods.ModHydrangeas;
import redllamaaa.red_woods.ModLecterns;
import redllamaaa.red_woods.ModWoods;
import redllamaaa.red_woods.Red_woods;

/** The Red Woods advancement tab: saplings, birds, the Minihead Trader, hydrangeas and wood-variant collections. */
public final class RedWoodsAdvancementProvider extends FabricAdvancementProvider {
    public RedWoodsAdvancementProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generateAdvancement(HolderLookup.Provider registries, Consumer<AdvancementHolder> output) {
        HolderGetter<Block> blocks = registries.lookupOrThrow(Registries.BLOCK);
        HolderGetter<Item> items = registries.lookupOrThrow(Registries.ITEM);
        HolderGetter<EntityType<?>> entities = registries.lookupOrThrow(Registries.ENTITY_TYPE);
        List<Block> saplings = List.of(ModWoods.WILLOW_SAPLING, ModWoods.FEVER_SAPLING, ModWoods.PINK_JACARANDA_SAPLING,
                ModWoods.BLUE_TIMBER_PINE_SAPLING, ModWoods.PALO_VERDE_SAPLING, ModWoods.WISTERIA_SAPLING);

        Advancement.Builder rootBuilder = Advancement.Builder.advancement()
                .rootDisplay(ModWoods.WILLOW_SAPLING.asItem(), title("root"), description("root"),
                        Identifier.withDefaultNamespace("gui/advancements/backgrounds/husbandry"),
                        AdvancementType.TASK, true, true, false)
                .requirements(AdvancementRequirements.Strategy.OR);
        for (Block sapling : saplings) {
            rootBuilder.addCriterion(name(sapling), InventoryChangeTrigger.TriggerInstance.hasItems(sapling));
        }
        AdvancementHolder root = rootBuilder.build(Red_woods.id("trees/root"));
        output.accept(root);

        Advancement.Builder plantAnyBuilder = child(root, ModWoods.FEVER_SAPLING, "put_down_roots", AdvancementType.TASK)
                .requirements(AdvancementRequirements.Strategy.OR);
        for (Block sapling : saplings) {
            plantAnyBuilder.addCriterion(name(sapling), ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(blocks, sapling));
        }
        AdvancementHolder plantAny = plantAnyBuilder.build(Red_woods.id("trees/put_down_roots"));
        output.accept(plantAny);

        for (Block sapling : saplings) {
            String name = name(sapling);
            output.accept(child(plantAny, sapling, name, AdvancementType.TASK)
                    .addCriterion("planted", ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(blocks, sapling))
                    .build(Red_woods.id("trees/" + name)));
        }
        collectAll(output, plantAny, ModWoods.WISTERIA_SAPLING, "trees/arborist", AdvancementType.CHALLENGE, saplings);

        AdvancementHolder watcher = single(output, root, item("crow_feather"), "birds/watcher",
                CriteriaTriggers.IMPOSSIBLE.createCriterion(new ImpossibleTrigger.TriggerInstance()), "watched");
        single(output, watcher, item("crow_spawn_egg"), "birds/tame_crow",
                TameAnimalTrigger.TriggerInstance.tamedAnimal(EntityPredicate.Builder.entity().of(entities, ModEntities.CROW)),
                "tamed");
        single(output, watcher, item("duck_spawn_egg"), "birds/breed_ducks",
                BredAnimalsTrigger.TriggerInstance.bredAnimals(EntityPredicate.Builder.entity().of(entities, ModEntities.DUCK)),
                "bred");
        single(output, watcher, ModFoods.COOKED_BIRD, "birds/eat_bird",
                ConsumeItemTrigger.TriggerInstance.usedItem(items, ModFoods.COOKED_BIRD), "eaten");

        single(output, root, item("minihead_trader_spawn_egg"), "trade_minihead_trader",
                TradeTrigger.TriggerInstance.tradedWithVillager(
                        EntityPredicate.Builder.entity().of(entities, ModEntities.MINIHEAD_TRADER)),
                "traded");
        collectAll(output, root, ModHydrangeas.BLUE, "in_bloom", AdvancementType.TASK, ModHydrangeas.all());

        collection(output, root, "chests", ModChests.blocks());
        collection(output, root, "barrels", ModBarrels.blocks());
        collection(output, root, "crafting_tables", ModCraftingTables.blocks());
        collection(output, root, "bookshelves", ModBookshelves.all().stream().map(ModBookshelves.Variant::block).toList());
        collection(output, root, "chiseled_bookshelves", ModBookshelves.all().stream().map(ModBookshelves.Variant::chiseledBlock).toList());
        collection(output, root, "lecterns", ModLecterns.all().stream().<Block>map(ModLecterns.Variant::block).toList());
        collection(output, root, "beehives", ModBeehives.all().stream().<Block>map(ModBeehives.Variant::block).toList());
    }

    /** {@code path} is the ID under red_woods; its last part names the translation keys. */
    private static Advancement.Builder child(AdvancementHolder parent, ItemLike icon, String path, AdvancementType type) {
        String key = path.substring(path.lastIndexOf('/') + 1);
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon.asItem(), title(key), description(key), type, true, true, false);
    }

    private static AdvancementHolder single(Consumer<AdvancementHolder> output, AdvancementHolder parent, ItemLike icon,
            String path, Criterion<?> criterion, String criterionName) {
        AdvancementHolder holder = child(parent, icon, path, AdvancementType.TASK)
                .addCriterion(criterionName, criterion)
                .build(Red_woods.id(path));
        output.accept(holder);
        return holder;
    }

    private static void collection(Consumer<AdvancementHolder> output, AdvancementHolder parent, String id, List<Block> blocks) {
        collectAll(output, parent, blocks.getFirst(), "collection/" + id, AdvancementType.CHALLENGE, blocks);
    }

    /** One criterion per block, all required; each counts once picked up, so they need not be held together. */
    private static void collectAll(Consumer<AdvancementHolder> output, AdvancementHolder parent, ItemLike icon,
            String path, AdvancementType type, List<Block> blocks) {
        Advancement.Builder builder = child(parent, icon, path, type);
        for (Block block : blocks) {
            builder.addCriterion(name(block), InventoryChangeTrigger.TriggerInstance.hasItems(block));
        }
        output.accept(builder.build(Red_woods.id(path)));
    }

    private static Item item(String name) {
        return BuiltInRegistries.ITEM.getValue(Red_woods.id(name));
    }

    private static String name(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    private static Component title(String name) {
        return Component.translatable("advancements.red_woods." + name + ".title");
    }

    private static Component description(String name) {
        return Component.translatable("advancements.red_woods." + name + ".description");
    }
}
