package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Registers one-off blocks and their matching items without creating a wood family. */
public final class ModBlocks {
    private static final List<Block> BLOCKS = new ArrayList<>();
    private static final List<Block> FLAMMABLE_BLOCKS = new ArrayList<>();

    private ModBlocks() {}

    /** Registers a block and BlockItem, copying physical properties from an existing block. */
    public static <T extends Block> T register(String path, Block copyPropertiesFrom,
                                                Function<BlockBehaviour.Properties, T> factory) {
        Identifier id = Red_woods.id(path);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        T block = factory.apply(BlockBehaviour.Properties.ofFullCopy(copyPropertiesFrom).setId(blockKey));
        Registry.register(BuiltInRegistries.BLOCK, id, block);

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        Registry.register(BuiltInRegistries.ITEM, id,
                new BlockItem(block, new Item.Properties().setId(itemKey)));
        BLOCKS.add(block);
        return block;
    }

    /** Registers a wooden one-off block with standard wood flammability. */
    public static <T extends Block> T registerWooden(String path, Block copyPropertiesFrom,
                                                      Function<BlockBehaviour.Properties, T> factory) {
        T block = register(path, copyPropertiesFrom, factory);
        FLAMMABLE_BLOCKS.add(block);
        return block;
    }

    public static List<Block> all() {
        return List.copyOf(BLOCKS);
    }

    static void registerBehaviors() {
        FlammableBlockRegistry flammables = FlammableBlockRegistry.getDefaultInstance();
        for (Block block : FLAMMABLE_BLOCKS) {
            flammables.add(block, 5, 20);
        }
    }
}
