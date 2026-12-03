package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;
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
    private static final List<ChestVariant> CHESTS = new ArrayList<>();

    public record ChestVariant(String name, Block material, VariantChestBlock block,
                               BlockEntityType<VariantChestBlockEntity> blockEntityType) {}

    private ModChests() {}

    /** Registers the previous mod's vanilla wood variants. */
    public static void registerVanillaVariants() {
        for (String wood : ModWoods.VANILLA_WOODS) {
            register(wood, ModWoods.vanillaBlock(wood + "_planks"), true);
        }
    }

    static ChestVariant register(String name, Block material, boolean standalone) {
        AtomicReference<BlockEntityType<VariantChestBlockEntity>> typeReference = new AtomicReference<>();
        Supplier<BlockEntityType<? extends ChestBlockEntity>> typeSupplier = typeReference::get;
        VariantChestBlock block = ModBlocks.registerWooden(name + "_chest", Blocks.CHEST,
                properties -> new VariantChestBlock(properties, typeSupplier), properties -> {}, standalone);

        Identifier id = Red_woods.id(name + "_chest");
        BlockEntityType<VariantChestBlockEntity> type = FabricBlockEntityTypeBuilder
                .create((pos, state) -> new VariantChestBlockEntity(typeReference.get(), pos, state), block)
                .build();
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, type);
        typeReference.set(type);

        ChestVariant variant = new ChestVariant(name, material, block, type);
        CHESTS.add(variant);
        return variant;
    }

    public static List<ChestVariant> all() {
        return List.copyOf(CHESTS);
    }

    public static List<Block> blocks() {
        return CHESTS.stream().<Block>map(ChestVariant::block).toList();
    }
}
