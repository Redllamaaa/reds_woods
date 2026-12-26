package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.HangingMossBlock;
import net.minecraft.world.level.block.MangroveLeavesBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.BonemealableFeaturePlacerBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.ButtonBlock;
import redllamaaa.red_woods.block.AxisSlabBlock;
import redllamaaa.red_woods.block.HealingSulfurBlock;
import redllamaaa.red_woods.block.YellowBushBlock;
import redllamaaa.red_woods.block.YellowGrassBlock;
import redllamaaa.red_woods.block.YellowTallGrassBlock;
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
    private static final List<StairSlabVariant> STAIR_SLAB_VARIANTS = new ArrayList<>();
    private static final List<Variant> STAIR_VARIANTS = new ArrayList<>();
    private static final List<Variant> FENCE_VARIANTS = new ArrayList<>();
    private static final List<Variant> WALL_VARIANTS = new ArrayList<>();
    private static final List<Variant> BUTTON_VARIANTS = new ArrayList<>();
    private static final List<Variant> PRESSURE_PLATE_VARIANTS = new ArrayList<>();
    private static final List<PureLeaves> PURE_LEAVES = new ArrayList<>();

    public static final Block ORANGE_MOSS = register("orange_moss", Blocks.MOSS_BLOCK,
            properties -> new BonemealableFeaturePlacerBlock(
                    ResourceKey.create(Registries.FEATURE, Red_woods.id("orange_moss_patch_bonemeal")), properties),
            itemProperties -> itemProperties.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM), true);
    public static final Block ORANGE_MOSS_CARPET = register("orange_moss_carpet", Blocks.MOSS_CARPET,
            CarpetBlock::new,
            itemProperties -> itemProperties.compostable(ContextIntProviders.COMPOSTABLE_LOW), true);
    public static final Block HANGING_MOSS = register("hanging_moss", Blocks.PALE_HANGING_MOSS,
            HangingMossBlock::new);
    public static final Block HANGING_PEAT_MOSS = register("hanging_peat_moss", Blocks.PALE_HANGING_MOSS,
            HangingMossBlock::new);

    public static final Block SHORT_YELLOW_GRASS = register("short_yellow_grass", Blocks.SHORT_DRY_GRASS,
            YellowGrassBlock::new, itemProperties -> itemProperties.compostable(ContextIntProviders.COMPOSTABLE_LOW), true);
    public static final Block TALL_YELLOW_GRASS = register("tall_yellow_grass", Blocks.TALL_DRY_GRASS,
            YellowTallGrassBlock::new, itemProperties -> itemProperties.compostable(ContextIntProviders.COMPOSTABLE_LOW), true);
    public static final Block YELLOW_BUSH = register("yellow_bush", Blocks.BUSH,
            YellowBushBlock::new, itemProperties -> itemProperties.compostable(ContextIntProviders.COMPOSTABLE_LOW), true);

    public static final Block HEALING_SULFUR = register("healing_sulfur", Blocks.POTENT_SULFUR,
            HealingSulfurBlock::new);

    public record Variant(String name, String unlockName, Block material, Block block) {}
    public record StairSlabVariant(String name, String unlockName, Block material, Block stairs, Block slab) {}

    /** Leaves that look like the biome-tinted {@code source} but always keep the one {@code color}. */
    public record PureLeaves(Block source, Block block, int color) {}

    private ModBlocks() {}

    /** Registers a creative-tab block and BlockItem, copying physical properties from an existing block. */
    public static <T extends Block> T register(String path, Block copyPropertiesFrom,
                                               Function<BlockBehaviour.Properties, T> factory) {
        return register(path, copyPropertiesFrom, factory, properties -> {}, true);
    }

    /**
     * Registers a block with copied properties, its own loot table and a BlockItem. {@code standalone} blocks are
     * listed in the creative tab through {@link #all()}; wood-family blocks are listed by their family instead.
     */
    public static <T extends Block> T register(String path, Block copyPropertiesFrom,
                                               Function<BlockBehaviour.Properties, T> factory,
                                               Consumer<Item.Properties> configureItem, boolean standalone) {
        T block = registerWithoutItem(path, copyPropertiesFrom, factory);
        if (standalone) {
            BLOCKS.add(block);
        }
        LOOT_TABLE_BLOCKS.add(block);
        registerBlockItem(path, block, configureItem);
        return block;
    }

    /** Registers a block with copied properties and its own loot table, but no BlockItem (the caller writes the loot table). */
    static <T extends Block> T registerWithoutItem(String path, Block copyPropertiesFrom,
                                                   Function<BlockBehaviour.Properties, T> factory) {
        return registerBlock(path, BlockBehaviour.Properties.ofFullCopy(copyPropertiesFrom)
                .overrideLootTable(Optional.of(ResourceKey.create(Registries.LOOT_TABLE, Red_woods.id("blocks/" + path)))),
                factory);
    }

    /** {@link #register(String, Block, Function, Consumer, boolean)} plus standard wood flammability. */
    static <T extends Block> T registerWooden(String path, Block copyPropertiesFrom,
                                              Function<BlockBehaviour.Properties, T> factory,
                                              Consumer<Item.Properties> configureItem, boolean standalone) {
        T block = register(path, copyPropertiesFrom, factory, configureItem, standalone);
        registerFlammable(block, 5, 20);
        return block;
    }

    /** Registers a wood-family block with standard wood properties and a matching BlockItem. */
    static <T extends Block> T registerFamilyBlock(String path,
                                                   Function<BlockBehaviour.Properties, T> factory) {
        T block = registerFamilyBlockOnly(path, factory);
        registerBlockItem(path, block, properties -> {});
        return block;
    }

    static void trackLootTableBlock(Block block) {
        LOOT_TABLE_BLOCKS.add(block);
    }

    /** Registers a wood-family block without a BlockItem, using standard wood properties. */
    static <T extends Block> T registerFamilyBlockOnly(String path,
                                                       Function<BlockBehaviour.Properties, T> factory) {
        return registerBlock(path, BlockBehaviour.Properties.of().strength(2.0F).sound(BlockSoundSets.WOOD), factory);
    }

    /** Registers an item with an ID in this mod's namespace. */
    static <T extends Item> T registerItem(String path, Function<Item.Properties, T> factory) {
        Identifier id = Red_woods.id(path);
        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);
        T item = factory.apply(new Item.Properties().setId(itemKey));
        return Registry.register(BuiltInRegistries.ITEM, id, item);
    }

    private static <T extends Block> T registerBlock(String path, BlockBehaviour.Properties properties,
                                                     Function<BlockBehaviour.Properties, T> blockFactory) {
        Identifier id = Red_woods.id(path);
        T block = blockFactory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, id)));
        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    private static void registerBlockItem(String path, Block block, Consumer<Item.Properties> configureItem) {
        registerItem(path, properties -> {
            configureItem.accept(properties);
            return new BlockItem(block, properties);
        });
    }

    static void registerFlammable(Block block, int flammability, int spreadChance) {
        FlammableBlockRegistry.getDefaultInstance().add(block, flammability, spreadChance);
    }

    /** Registers stair and slab pairs for material blocks, naming each pair after its block ID. */
    public static void registerStairSlabVariants(Collection<? extends Block> materials) {
        materials.forEach(material -> registerStairSlabVariant(path(material), material));
    }

    /** Registers walls for material blocks, naming each wall after its block ID. */
    public static void registerWallVariants(Collection<? extends Block> materials) {
        materials.forEach(material -> registerWallVariant(path(material), material));
    }

    /** Registers one wall using an existing block as its material. */
    public static void registerWallVariant(String name, Block material) {
        WALL_VARIANTS.add(variant(name, material, register(name + "_wall", material, WallBlock::new)));
    }

    /** Registers one stair block using an existing block as its material. */
    public static void registerStairVariant(String name, Block material) {
        STAIR_VARIANTS.add(variant(name, material, register(name + "_stairs", material,
                properties -> new StairBlock(material.defaultBlockState(), properties))));
    }

    /** Registers one fence block using an existing block as its material. */
    public static void registerFenceVariant(String name, Block material) {
        FENCE_VARIANTS.add(variant(name, material, register(name + "_fence", material, FenceBlock::new)));
    }

    /** Registers one stone-style button using an existing block as its material. */
    public static void registerButtonVariant(String name, Block material) {
        BUTTON_VARIANTS.add(variant(name, material, register(name + "_button", Blocks.STONE_BUTTON, properties ->
                new ButtonBlock(BlockSetType.STONE, 20,
                        material.defaultBlockState().getSounds().map(properties::sound).orElse(properties)))));
    }

    /** Registers one stone-style pressure plate using an existing block as its material. */
    public static void registerPressurePlateVariant(String name, Block material) {
        PRESSURE_PLATE_VARIANTS.add(variant(name, material, register(name + "_pressure_plate", Blocks.STONE_PRESSURE_PLATE,
                properties -> new PressurePlateBlock(BlockSetType.STONE,
                        material.defaultBlockState().getSounds().map(properties::sound).orElse(properties)))));
    }

    /** Registers a "pure" copy of each vanilla leaves block that is tinted by biome, fixed to its inventory color. */
    public static void registerPureLeaves() {
        for (Block source : List.of(Blocks.OAK_LEAVES, Blocks.JUNGLE_LEAVES, Blocks.ACACIA_LEAVES,
                Blocks.DARK_OAK_LEAVES, Blocks.MANGROVE_LEAVES)) {
            boolean mangrove = source == Blocks.MANGROVE_LEAVES;
            Block block = register("pure_" + path(source), source,
                    properties -> mangrove ? new MangroveLeavesBlock(0.01F, properties) : new TintedParticleLeavesBlock(0.01F, properties),
                    itemProperties -> itemProperties.compostable(ContextIntProviders.COMPOSTABLE_LOW), true);
            registerFlammable(block, 30, 60);
            PURE_LEAVES.add(new PureLeaves(source, block,
                    mangrove ? FoliageColor.FOLIAGE_MANGROVE : FoliageColor.FOLIAGE_DEFAULT));
        }
    }

    /** Registers a standalone stair and slab pair using an existing block as their material. */
    public static void registerStairSlabVariant(String name, Block material) {
        Block stairs = register(name + "_stairs", material,
                properties -> new StairBlock(material.defaultBlockState(), properties));
        Block slab = register(name + "_slab", material, SlabBlock::new);
        trackStairSlabVariant(name, material, stairs, slab);
    }

    /** Like {@link #registerStairSlabVariant} but the slab rotates its texture grain like a log; its models are hand-written. */
    public static void registerAxisStairSlabVariant(String name, Block material) {
        Block stairs = register(name + "_stairs", material,
                properties -> new StairBlock(material.defaultBlockState(), properties));
        Block slab = register(name + "_slab", material, AxisSlabBlock::new);
        trackStairSlabVariant(name, material, stairs, slab);
    }

    /** Adds existing registered stairs and slabs to shared model and recipe generation. */
    public static void trackStairSlabVariant(String name, Block material, Block stairs, Block slab) {
        STAIR_SLAB_VARIANTS.add(new StairSlabVariant(name, path(material), material, stairs, slab));
    }

    private static Variant variant(String name, Block material, Block block) {
        return new Variant(name, path(material), material, block);
    }

    private static String path(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    public static List<StairSlabVariant> stairSlabVariants() {
        return List.copyOf(STAIR_SLAB_VARIANTS);
    }

    public static List<Variant> stairVariants() {
        return List.copyOf(STAIR_VARIANTS);
    }

    public static List<Variant> fenceVariants() {
        return List.copyOf(FENCE_VARIANTS);
    }

    public static List<Variant> wallVariants() {
        return List.copyOf(WALL_VARIANTS);
    }

    public static List<Variant> buttonVariants() {
        return List.copyOf(BUTTON_VARIANTS);
    }

    public static List<Variant> pressurePlateVariants() {
        return List.copyOf(PRESSURE_PLATE_VARIANTS);
    }

    public static List<PureLeaves> pureLeaves() {
        return List.copyOf(PURE_LEAVES);
    }

    public static List<Block> all() {
        return List.copyOf(BLOCKS);
    }

    public static List<Block> lootTableBlocks() {
        return List.copyOf(LOOT_TABLE_BLOCKS);
    }
}
