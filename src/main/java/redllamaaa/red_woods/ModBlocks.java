package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.BonemealableFeaturePlacerBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.PressurePlateBlock;

/** Registers standalone blocks and their matching items.*/
public final class ModBlocks {
    public static final TagKey<Item> TERRACOTTA_STAIRS = TagKey.create(Registries.ITEM, Red_woods.id("terracotta_stairs"));
    public static final TagKey<Item> TERRACOTTA_SLABS = TagKey.create(Registries.ITEM, Red_woods.id("terracotta_slabs"));
    public static final TagKey<Item> TERRACOTTA_WALLS = TagKey.create(Registries.ITEM, Red_woods.id("terracotta_walls"));
    public static final TagKey<Item> CONCRETE_WALLS = TagKey.create(Registries.ITEM, Red_woods.id("concrete_walls"));
    private static final List<Block> BLOCKS = new ArrayList<>();
    private static final List<Block> LOOT_TABLE_BLOCKS = new ArrayList<>();
    private static final List<FlammableBlock> FLAMMABLE_BLOCKS = new ArrayList<>();
    private static final List<StairSlabVariant> STAIR_SLAB_VARIANTS = new ArrayList<>();
    private static final List<StairVariant> STAIR_VARIANTS = new ArrayList<>();
    private static final List<FenceVariant> FENCE_VARIANTS = new ArrayList<>();
    private static final List<WallVariant> WALL_VARIANTS = new ArrayList<>();
    private static final List<ButtonVariant> BUTTON_VARIANTS = new ArrayList<>();
    private static final List<PressurePlateVariant> PRESSURE_PLATE_VARIANTS = new ArrayList<>();

    public static final Block ORANGE_MOSS = register("orange_moss", Blocks.MOSS_BLOCK,
            properties -> new BonemealableFeaturePlacerBlock(
                    ResourceKey.create(Registries.FEATURE, Red_woods.id("orange_moss_patch_bonemeal")), properties),
            itemProperties -> itemProperties.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
    public static final Block ORANGE_MOSS_CARPET = register("orange_moss_carpet", Blocks.MOSS_CARPET,
            CarpetBlock::new,
            itemProperties -> itemProperties.compostable(ContextIntProviders.COMPOSTABLE_LOW));
    public static final Block HANGING_MOSS = register("hanging_moss", Blocks.PALE_HANGING_MOSS,
            HangingMossBlock::new);
    public static final Block HANGING_PEAT_MOSS = register("hanging_peat_moss", Blocks.PALE_HANGING_MOSS,
            HangingMossBlock::new);

    private static List<BlockMaterial> defaultTerracottaMaterials() {
        List<BlockMaterial> materials = new ArrayList<>();
        materials.add(new BlockMaterial("terracotta", Blocks.TERRACOTTA));
        for (Block material : Blocks.DYED_TERRACOTTA.asList()) {
            materials.add(new BlockMaterial(BuiltInRegistries.BLOCK.getKey(material).getPath(), material));
        }
        return materials;
    }

    private static List<BlockMaterial> defaultConcreteMaterials() {
        List<BlockMaterial> materials = new ArrayList<>();
        for (DyeColor color : DyeColor.values()) {
            String name = color.getName() + "_concrete";
            Block block = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(name));
            materials.add(new BlockMaterial(name, block));
        }
        return materials;
    }

    public record BlockMaterial(String name, Block material) {}
    private record FlammableBlock(Block block, int flammability, int spreadChance) {}
    public record StairSlabVariant(String name, String unlockName, Block material, Block stairs, Block slab) {}
    public record StairVariant(String name, String unlockName, Block material, Block stairs) {}
    public record FenceVariant(String name, String unlockName, Block material, Block fence) {}
    public record WallVariant(String name, String unlockName, Block material, Block wall) {}
    public record ButtonVariant(String name, String unlockName, Block material, Block button) {}
    public record PressurePlateVariant(String name, String unlockName, Block material, Block pressurePlate) {}

    private ModBlocks() {}

    /** Registers the built-in terracotta stairs and slabs during mod initialization. */
    public static void registerDefaultStairSlabVariants() {
        registerStairSlabVariants(defaultTerracottaMaterials());
    }

    /** Registers the built-in terracotta walls during mod initialization. */
    public static void registerDefaultWallVariants() {
        registerWallVariantsFromMaterials(defaultTerracottaMaterials());
        registerWallVariantsFromMaterials(defaultConcreteMaterials());
    }

    /** Registers a block and BlockItem, copying physical properties from an existing block. */
    public static <T extends Block> T register(String path, Block copyPropertiesFrom,
                                               Function<BlockBehaviour.Properties, T> factory) {
        return register(path, copyPropertiesFrom, factory, properties -> {});
    }

    /** Registers a block and configures additional defaults for its matching BlockItem. */
    public static <T extends Block> T register(String path, Block copyPropertiesFrom,
                                               Function<BlockBehaviour.Properties, T> factory,
                                               Consumer<Item.Properties> configureItem) {
        T block = registerBlock(path,
                key -> copiedPropertiesWithLootTable(path, copyPropertiesFrom, key), factory, true);
        LOOT_TABLE_BLOCKS.add(block);
        registerBlockItem(path, block, configureItem);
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
        return registerFamilyBlock(path, copyPropertiesFrom, factory, properties -> {});
    }

    /** Registers a wood-family block and configures additional defaults for its matching BlockItem. */
    static <T extends Block> T registerFamilyBlock(String path, Block copyPropertiesFrom,
                                                   Function<BlockBehaviour.Properties, T> factory,
                                                   Consumer<Item.Properties> configureItem) {
        T block = registerBlock(path,
                key -> copiedPropertiesWithLootTable(path, copyPropertiesFrom, key), factory, false);
        LOOT_TABLE_BLOCKS.add(block);
        registerBlockItem(path, block, configureItem);
        return block;
    }

    private static BlockBehaviour.Properties copiedPropertiesWithLootTable(String path, Block copyPropertiesFrom,
                                                                           ResourceKey<Block> blockKey) {
        return BlockBehaviour.Properties.ofFullCopy(copyPropertiesFrom)
                .setId(blockKey)
                .overrideLootTable(Optional.of(ResourceKey.create(Registries.LOOT_TABLE, Red_woods.id("blocks/" + path))));
    }

    static void trackLootTableBlock(Block block) {
        LOOT_TABLE_BLOCKS.add(block);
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
        registerBlockItem(path, block, properties -> {});
    }

    private static void registerBlockItem(String path, Block block, Consumer<Item.Properties> configureItem) {
        registerItem(path, properties -> {
            configureItem.accept(properties);
            return new BlockItem(block, properties);
        });
    }

    /** Registers a wooden one-off block with standard wood flammability. */
    public static <T extends Block> T registerWooden(String path, Block copyPropertiesFrom,
                                                     Function<BlockBehaviour.Properties, T> factory) {
        T block = register(path, copyPropertiesFrom, factory);
        registerFlammable(block, 5, 20);
        return block;
    }

    /** Registers a wooden block with custom defaults on its matching BlockItem. */
    public static <T extends Block> T registerWooden(String path, Block copyPropertiesFrom,
                                                     Function<BlockBehaviour.Properties, T> factory,
                                                     Consumer<Item.Properties> configureItem) {
        T block = register(path, copyPropertiesFrom, factory, configureItem);
        registerFlammable(block, 5, 20);
        return block;
    }

    static void registerFlammable(Block block, int flammability, int spreadChance) {
        FLAMMABLE_BLOCKS.add(new FlammableBlock(block, flammability, spreadChance));
    }

    /** Registers stair and slab pairs for any named material blocks. */
    public static List<StairSlabVariant> registerStairSlabVariants(BlockMaterial... materials) {
        return registerStairSlabVariants(java.util.Arrays.asList(materials));
    }

    /** Registers stair and slab pairs for a collection of named material blocks. */
    public static List<StairSlabVariant> registerStairSlabVariants(Collection<BlockMaterial> materials) {
        Set<String> names = new HashSet<>();
        for (BlockMaterial material : materials) {
            if (material == null || material.material() == null) {
                throw new IllegalArgumentException("Materials and blocks must not be null");
            }
            validateStairSlabName(material.name());
            if (!names.add(material.name())) {
                throw new IllegalArgumentException("Duplicate stair/slab variant name in batch: " + material.name());
            }
        }

        List<StairSlabVariant> registered = new ArrayList<>();
        for (BlockMaterial material : materials) {
            registered.add(registerStairSlabVariant(material.name(), material.material()));
        }
        return List.copyOf(registered);
    }

    /** Registers walls for a collection of material blocks, deriving each wall name from its block ID. */
    public static List<WallVariant> registerWallVariants(Collection<? extends Block> materials) {
        List<BlockMaterial> namedMaterials = new ArrayList<>();
        for (Block material : materials) {
            if (material == null) {
                throw new IllegalArgumentException("Wall material blocks must not be null");
            }
            namedMaterials.add(new BlockMaterial(BuiltInRegistries.BLOCK.getKey(material).getPath(), material));
        }
        return registerWallVariantsFromMaterials(namedMaterials);
    }

    /** Registers walls for explicitly named material blocks. */
    public static List<WallVariant> registerWallVariants(BlockMaterial... materials) {
        return registerWallVariantsFromMaterials(java.util.Arrays.asList(materials));
    }

    /** Registers walls for a collection of explicitly named material blocks. */
    public static List<WallVariant> registerWallVariantsFromMaterials(Collection<BlockMaterial> materials) {
        Set<String> names = new HashSet<>();
        for (BlockMaterial material : materials) {
            if (material == null || material.material() == null) {
                throw new IllegalArgumentException("Materials and blocks must not be null");
            }
            validateWallName(material.name());
            if (!names.add(material.name())) {
                throw new IllegalArgumentException("Duplicate wall variant name in batch: " + material.name());
            }
        }

        List<WallVariant> registered = new ArrayList<>();
        for (BlockMaterial material : materials) {
            registered.add(registerWallVariant(material.name(), material.material()));
        }
        return List.copyOf(registered);
    }

    /** Registers one wall using an existing block as its material. */
    public static WallVariant registerWallVariant(String name, Block material) {
        if (material == null) {
            throw new IllegalArgumentException("Wall material block must not be null");
        }
        validateWallName(name);
        Block wall = register(name + "_wall", material, WallBlock::new);
        WallVariant variant = new WallVariant(name,
                BuiltInRegistries.BLOCK.getKey(material).getPath(), material, wall);
        WALL_VARIANTS.add(variant);
        return variant;
    }

    /** Registers one stair block using an existing block as its material. */
    public static StairVariant registerStairVariant(String name, Block material) {
        if (material == null) {
            throw new IllegalArgumentException("Stair material block must not be null");
        }
        validateStairName(name);
        Block stairs = register(name + "_stairs", material,
                properties -> new StairBlock(material.defaultBlockState(), properties));
        StairVariant variant = new StairVariant(name,
                BuiltInRegistries.BLOCK.getKey(material).getPath(), material, stairs);
        STAIR_VARIANTS.add(variant);
        return variant;
    }

    /** Registers one fence block using an existing block as its material. */
    public static FenceVariant registerFenceVariant(String name, Block material) {
        if (material == null) {
            throw new IllegalArgumentException("Fence material block must not be null");
        }
        validateFenceName(name);
        Block fence = register(name + "_fence", material, FenceBlock::new);
        FenceVariant variant = new FenceVariant(name,
                BuiltInRegistries.BLOCK.getKey(material).getPath(), material, fence);
        FENCE_VARIANTS.add(variant);
        return variant;
    }

    /** Registers one stone-style button using an existing block as its material. */
    public static ButtonVariant registerButtonVariant(String name, Block material) {
        if (material == null) {
            throw new IllegalArgumentException("Button material block must not be null");
        }
        validateButtonName(name);
        Block button = register(name + "_button", Blocks.STONE_BUTTON, properties ->
                new ButtonBlock(BlockSetType.STONE, 20,
                        properties.sound(material.defaultBlockState().getSoundType())));
        ButtonVariant variant = new ButtonVariant(name,
                BuiltInRegistries.BLOCK.getKey(material).getPath(), material, button);
        BUTTON_VARIANTS.add(variant);
        return variant;
    }

    /** Registers one stone-style pressure plate using an existing block as its material. */
    public static PressurePlateVariant registerPressurePlateVariant(String name, Block material) {
        if (material == null) {
            throw new IllegalArgumentException("Pressure plate material block must not be null");
        }
        validatePressurePlateName(name);
        Block plate = register(name + "_pressure_plate", Blocks.STONE_PRESSURE_PLATE, properties ->
                new PressurePlateBlock(BlockSetType.STONE,
                        properties.sound(material.defaultBlockState().getSoundType())));
        PressurePlateVariant variant = new PressurePlateVariant(name,
                BuiltInRegistries.BLOCK.getKey(material).getPath(), material, plate);
        PRESSURE_PLATE_VARIANTS.add(variant);
        return variant;
    }

    /** Registers a standalone stair and slab pair using an existing block as their material. */
    public static StairSlabVariant registerStairSlabVariant(String name, Block material) {
        if (material == null) {
            throw new IllegalArgumentException("Stair/slab material block must not be null");
        }
        validateStairSlabName(name);

        Block stairs = register(name + "_stairs", material,
                properties -> new StairBlock(material.defaultBlockState(), properties));
        Block slab = register(name + "_slab", material, SlabBlock::new);
        StairSlabVariant variant = new StairSlabVariant(name,
                BuiltInRegistries.BLOCK.getKey(material).getPath(), material, stairs, slab);
        STAIR_SLAB_VARIANTS.add(variant);
        return variant;
    }

    /** Adds existing registered stairs and slabs to shared model and recipe generation. */
    public static void trackStairSlabVariant(String name, Block material, Block stairs, Block slab) {
        ensureVariantNameAvailable(name);
        STAIR_SLAB_VARIANTS.add(new StairSlabVariant(name,
                BuiltInRegistries.BLOCK.getKey(material).getPath(), material, stairs, slab));
    }

    private static void validateStairName(String name) {
        ensureVariantNameAvailable(name);
        if (name.isBlank()) {
            throw new IllegalArgumentException("Stair variant name must not be blank");
        }
        Identifier id = Red_woods.id(name + "_stairs");
        if (BuiltInRegistries.BLOCK.containsKey(id) || BuiltInRegistries.ITEM.containsKey(id)) {
            throw new IllegalArgumentException("Cannot register stair variant '" + name
                    + "': block or item ID already exists: " + id);
        }
    }

    private static void validateStairSlabName(String name) {
        ensureVariantNameAvailable(name);
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Stair/slab variant name must not be blank");
        }

        for (String suffix : List.of("_stairs", "_slab")) {
            Identifier id = Red_woods.id(name + suffix);
            if (BuiltInRegistries.BLOCK.containsKey(id) || BuiltInRegistries.ITEM.containsKey(id)) {
                throw new IllegalArgumentException("Cannot register stair/slab variant '" + name
                        + "': block or item ID already exists: " + id);
            }
        }
    }

    private static void ensureVariantNameAvailable(String name) {
        if (name == null || STAIR_SLAB_VARIANTS.stream().anyMatch(variant -> variant.name().equals(name))
                || STAIR_VARIANTS.stream().anyMatch(variant -> variant.name().equals(name))) {
            throw new IllegalArgumentException("Stair/slab variant name is null or already registered: " + name);
        }
    }

    private static void validateFenceName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Fence variant name must not be blank");
        }
        if (FENCE_VARIANTS.stream().anyMatch(variant -> variant.name().equals(name))) {
            throw new IllegalArgumentException("Fence variant name is already registered: " + name);
        }
        Identifier id = Red_woods.id(name + "_fence");
        if (BuiltInRegistries.BLOCK.containsKey(id) || BuiltInRegistries.ITEM.containsKey(id)) {
            throw new IllegalArgumentException("Cannot register fence variant '" + name
                    + "': block or item ID already exists: " + id);
        }
    }

    private static void validateWallName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Wall variant name must not be blank");
        }
        if (WALL_VARIANTS.stream().anyMatch(variant -> variant.name().equals(name))) {
            throw new IllegalArgumentException("Wall variant name is already registered: " + name);
        }
        Identifier id = Red_woods.id(name + "_wall");
        if (BuiltInRegistries.BLOCK.containsKey(id) || BuiltInRegistries.ITEM.containsKey(id)) {
            throw new IllegalArgumentException("Cannot register wall variant '" + name
                    + "': block or item ID already exists: " + id);
        }
    }

    private static void validateButtonName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Button variant name must not be blank");
        }
        if (BUTTON_VARIANTS.stream().anyMatch(variant -> variant.name().equals(name))) {
            throw new IllegalArgumentException("Button variant name is already registered: " + name);
        }
        Identifier id = Red_woods.id(name + "_button");
        if (BuiltInRegistries.BLOCK.containsKey(id) || BuiltInRegistries.ITEM.containsKey(id)) {
            throw new IllegalArgumentException("Cannot register button variant '" + name
                    + "': block or item ID already exists: " + id);
        }
    }

    private static void validatePressurePlateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Pressure plate variant name must not be blank");
        }
        if (PRESSURE_PLATE_VARIANTS.stream().anyMatch(variant -> variant.name().equals(name))) {
            throw new IllegalArgumentException("Pressure plate variant name is already registered: " + name);
        }
        Identifier id = Red_woods.id(name + "_pressure_plate");
        if (BuiltInRegistries.BLOCK.containsKey(id) || BuiltInRegistries.ITEM.containsKey(id)) {
            throw new IllegalArgumentException("Cannot register pressure plate variant '" + name
                    + "': block or item ID already exists: " + id);
        }
    }

    public static List<StairSlabVariant> stairSlabVariants() {
        return List.copyOf(STAIR_SLAB_VARIANTS);
    }

    public static List<StairVariant> stairVariants() {
        return List.copyOf(STAIR_VARIANTS);
    }

    public static List<FenceVariant> fenceVariants() {
        return List.copyOf(FENCE_VARIANTS);
    }

    public static List<WallVariant> wallVariants() {
        return List.copyOf(WALL_VARIANTS);
    }

    public static List<ButtonVariant> buttonVariants() { return List.copyOf(BUTTON_VARIANTS);}

    public static List<PressurePlateVariant> pressurePlateVariants() { return List.copyOf(PRESSURE_PLATE_VARIANTS);}

    public static List<Block> all() {
        return List.copyOf(BLOCKS);
    }

    public static List<Block> lootTableBlocks() {
        return List.copyOf(LOOT_TABLE_BLOCKS);
    }

    static void registerBehaviors() {
        FlammableBlockRegistry flammables = FlammableBlockRegistry.getDefaultInstance();
        for (FlammableBlock entry : FLAMMABLE_BLOCKS) {
            flammables.add(entry.block(), entry.flammability(), entry.spreadChance());
        }
    }
}
