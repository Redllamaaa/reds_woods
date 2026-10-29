package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Registers standalone blocks and their matching items.*/
public final class ModBlocks {
    private static final List<Block> BLOCKS = new ArrayList<>();
    private static final List<Block> FLAMMABLE_BLOCKS = new ArrayList<>();
    private static final List<StairSlabVariant> STAIR_SLAB_VARIANTS = new ArrayList<>();

    private static StairSlabMaterial[] defaultStairSlabMaterials() {
        List<StairSlabMaterial> materials = new ArrayList<>();
        materials.add(new StairSlabMaterial("terracotta", Blocks.TERRACOTTA));
        for (Block material : Blocks.DYED_TERRACOTTA.asList()) {
            materials.add(new StairSlabMaterial(BuiltInRegistries.BLOCK.getKey(material).getPath(), material));
        }
        return materials.toArray(StairSlabMaterial[]::new);
    }

    public record StairSlabMaterial(String name, Block material) {}
    public record StairSlabVariant(String name, String unlockName, Block material, Block stairs, Block slab, Block wall) {}

    private ModBlocks() {}

    /** Registers the built-in terracotta stairs, slabs, and walls during mod initialization. */
    public static void registerDefaultStairSlabVariants() {
        registerStairSlabVariants(defaultStairSlabMaterials());
    }

    /** Registers a block and BlockItem, copying physical properties from an existing block. */
    public static <T extends Block> T register(String path, Block copyPropertiesFrom,
                                                Function<BlockBehaviour.Properties, T> factory) {
        T block = registerBlock(path,
                key -> BlockBehaviour.Properties.ofFullCopy(copyPropertiesFrom).setId(key), factory, true);
        registerBlockItem(path, block);
        return block;
    }

    /** Registers a wood-family block with standard wood properties and a matching BlockItem. */
    static <T extends Block> T registerFamilyBlock(String path,
                                                    Function<BlockBehaviour.Properties, T> factory) {
        T block = registerBlock(path,
                key -> BlockBehaviour.Properties.of().strength(2.0F).sound(net.minecraft.world.level.block.SoundType.WOOD)
                        .setId(key), factory, false);
        registerBlockItem(path, block);
        return block;
    }

    /** Registers a wood-family block using copied properties and a matching BlockItem. */
    static <T extends Block> T registerFamilyBlock(String path, Block copyPropertiesFrom,
                                                    Function<BlockBehaviour.Properties, T> factory) {
        T block = registerBlock(path,
                key -> BlockBehaviour.Properties.ofFullCopy(copyPropertiesFrom).setId(key), factory, false);
        registerBlockItem(path, block);
        return block;
    }

    /** Registers a wood-family block without a BlockItem, using standard wood properties. */
    static <T extends Block> T registerFamilyBlockOnly(String path,
                                                        Function<BlockBehaviour.Properties, T> factory) {
        return registerBlock(path,
                key -> BlockBehaviour.Properties.of().strength(2.0F).sound(net.minecraft.world.level.block.SoundType.WOOD)
                        .setId(key), factory, false);
    }

    /** Registers an item with an ID in this mod's namespace. */
    static <T extends Item> T registerItem(String path, Function<Item.Properties, T> factory) {
        Identifier id = Red_woods.id(path);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        T item = factory.apply(new Item.Properties().setId(itemKey));
        return Registry.register(BuiltInRegistries.ITEM, id, item);
    }

    private static <T extends Block> T registerBlock(String path,
            Function<ResourceKey<Block>, BlockBehaviour.Properties> propertiesFactory,
            Function<BlockBehaviour.Properties, T> blockFactory, boolean standalone) {
        Identifier id = Red_woods.id(path);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        T block = blockFactory.apply(propertiesFactory.apply(blockKey));
        Registry.register(BuiltInRegistries.BLOCK, id, block);
        if (standalone) {
            BLOCKS.add(block);
        }
        return block;
    }

    private static void registerBlockItem(String path, Block block) {
        registerItem(path, properties -> new BlockItem(block, properties));
    }

    /** Registers a wooden one-off block with standard wood flammability. */
    public static <T extends Block> T registerWooden(String path, Block copyPropertiesFrom,
                                                      Function<BlockBehaviour.Properties, T> factory) {
        T block = register(path, copyPropertiesFrom, factory);
        FLAMMABLE_BLOCKS.add(block);
        return block;
    }

    /** Registers stairs, slabs, and walls for any named material blocks. */
    public static List<StairSlabVariant> registerStairSlabVariants(StairSlabMaterial... materials) {
        Set<String> names = new HashSet<>();
        for (StairSlabMaterial material : materials) {
            if (material == null || material.material() == null) {
                throw new IllegalArgumentException("Stair/slab materials and blocks must not be null");
            }
            validateStairSlabName(material.name());
            if (!names.add(material.name())) {
                throw new IllegalArgumentException("Duplicate stair/slab variant name in batch: " + material.name());
            }
        }

        List<StairSlabVariant> registered = new ArrayList<>();
        for (StairSlabMaterial material : materials) {
            registered.add(registerStairSlabVariant(material.name(), material.material()));
        }
        return List.copyOf(registered);
    }

    /** Registers a standalone stair, slab, and wall using an existing block as their material. */
    public static StairSlabVariant registerStairSlabVariant(String name, Block material) {
        if (material == null) {
            throw new IllegalArgumentException("Stair/slab material block must not be null");
        }
        validateStairSlabName(name);

        Block stairs = register(name + "_stairs", material,
                properties -> new StairBlock(material.defaultBlockState(), properties));
        Block slab = register(name + "_slab", material, SlabBlock::new);
        Block wall = register(name + "_wall", material, WallBlock::new);
        StairSlabVariant variant = new StairSlabVariant(name,
                BuiltInRegistries.BLOCK.getKey(material).getPath(), material, stairs, slab, wall);
        STAIR_SLAB_VARIANTS.add(variant);
        return variant;
    }

    /** Adds existing registered stairs and slabs to shared model and recipe generation. */
    public static void trackStairSlabVariant(String name, Block material, Block stairs, Block slab) {
        ensureVariantNameAvailable(name);
        STAIR_SLAB_VARIANTS.add(new StairSlabVariant(name,
                BuiltInRegistries.BLOCK.getKey(material).getPath(), material, stairs, slab, null));
    }

    private static void validateStairSlabName(String name) {
        ensureVariantNameAvailable(name);
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Stair/slab variant name must not be blank");
        }

        for (String suffix : List.of("_stairs", "_slab", "_wall")) {
            Identifier id = Red_woods.id(name + suffix);
            if (BuiltInRegistries.BLOCK.containsKey(id) || BuiltInRegistries.ITEM.containsKey(id)) {
                throw new IllegalArgumentException("Cannot register stair/slab variant '" + name
                        + "': block or item ID already exists: " + id);
            }
        }
    }

    private static void ensureVariantNameAvailable(String name) {
        if (name == null || STAIR_SLAB_VARIANTS.stream().anyMatch(variant -> variant.name().equals(name))) {
            throw new IllegalArgumentException("Stair/slab variant name is null or already registered: " + name);
        }
    }

    public static List<StairSlabVariant> stairSlabVariants() {
        return List.copyOf(STAIR_SLAB_VARIANTS);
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
