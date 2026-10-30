package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import redllamaaa.red_woods.block.VariantChestBlock;
import redllamaaa.red_woods.block.VariantChestBlockEntity;

/** Registers vanilla-behaving chest variants and their shared metadata. */
public final class ModChests {
    public static final TagKey<Block> CHEST_BLOCKS = TagKey.create(Registries.BLOCK, Red_woods.id("chests"));
    public static final TagKey<Item> CHEST_ITEMS = TagKey.create(Registries.ITEM, Red_woods.id("chests"));
    public static final TagKey<Item> CHEST_VARIANTS = TagKey.create(Registries.ITEM, Red_woods.id("chest_variants"));
    private static final Map<String, ChestVariant> CHESTS = new LinkedHashMap<>();
    private static final List<ChestVariant> STANDALONE_CHESTS = new ArrayList<>();

    public record ChestVariant(String name, Block material, VariantChestBlock block,
                               BlockEntityType<VariantChestBlockEntity> blockEntityType) {}

    private ModChests() {}

    /** Registers the previous mod's vanilla wood variants. */
    public static void registerVanillaVariants() {
        registerStandalone("oak", Blocks.OAK_PLANKS);
        registerStandalone("spruce", Blocks.SPRUCE_PLANKS);
        registerStandalone("birch", Blocks.BIRCH_PLANKS);
        registerStandalone("jungle", Blocks.JUNGLE_PLANKS);
        registerStandalone("acacia", Blocks.ACACIA_PLANKS);
        registerStandalone("dark_oak", Blocks.DARK_OAK_PLANKS);
        registerStandalone("pale_oak", Blocks.PALE_OAK_PLANKS);
        registerStandalone("poplar", Blocks.POPLAR_PLANKS);
        registerStandalone("mangrove", Blocks.MANGROVE_PLANKS);
        registerStandalone("cherry", Blocks.CHERRY_PLANKS);
        registerStandalone("bamboo", Blocks.BAMBOO_PLANKS);
        registerStandalone("crimson", Blocks.CRIMSON_PLANKS);
        registerStandalone("warped", Blocks.WARPED_PLANKS);
    }

    /** Registers a chest as part of a custom wood family. */
    static ChestVariant registerFamilyChest(String name, Block material) {
        return register(name, material, true);
    }

    private static void registerStandalone(String name, Block material) {
        STANDALONE_CHESTS.add(register(name, material, false));
    }

    private static ChestVariant register(String name, Block material, boolean familyBlock) {
        if (CHESTS.containsKey(name)) {
            throw new IllegalArgumentException("Chest variant already registered: " + name);
        }

        AtomicReference<BlockEntityType<VariantChestBlockEntity>> typeReference = new AtomicReference<>();
        Supplier<BlockEntityType<? extends ChestBlockEntity>> typeSupplier = typeReference::get;
        VariantChestBlock block = familyBlock
                ? ModBlocks.registerFamilyBlock(name + "_chest", Blocks.CHEST,
                        properties -> new VariantChestBlock(properties, typeSupplier))
                : ModBlocks.registerWooden(name + "_chest", Blocks.CHEST,
                        properties -> new VariantChestBlock(properties, typeSupplier));

        Identifier id = Red_woods.id(name + "_chest");
        BlockEntityType<VariantChestBlockEntity> type = FabricBlockEntityTypeBuilder
                .create((pos, state) -> new VariantChestBlockEntity(typeReference.get(), pos, state), block)
                .build();
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, type);
        typeReference.set(type);

        ChestVariant variant = new ChestVariant(name, material, block, type);
        CHESTS.put(name, variant);
        return variant;
    }

    public static List<ChestVariant> all() {
        return List.copyOf(CHESTS.values());
    }

    public static List<ChestVariant> standalone() {
        return List.copyOf(STANDALONE_CHESTS);
    }

    public static List<Block> blocks() {
        return CHESTS.values().stream().map(variant -> (Block) variant.block()).toList();
    }
}
