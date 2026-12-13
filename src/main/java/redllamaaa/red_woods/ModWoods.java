package redllamaaa.red_woods;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.ShelfBlock;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import redllamaaa.red_woods.block.StructureSaplingBlock;
import redllamaaa.red_woods.block.WisteriaVinesBlock;
import redllamaaa.red_woods.block.WisteriaVinesPlantBlock;

public final class ModWoods {
    public static WoodFamily WILLOW;
    public static Block WILLOW_SAPLING;
    public static Block WILLOW_LEAVES_SPECKLED;

    public static Block DARK_OAK_PLANK_SHELF;
    public static Block WILLOW_SHELF;

    public static WoodFamily FEVER;
    public static Block FEVER_SAPLING;
    public static Block FEVER_SHELF;

    public static WoodFamily BLACK_BAMBOO;
    public static Block BLACK_BAMBOO_SHELF;
    /** The growing plant; its item is the black bamboo that is placed and dropped. */
    public static Block BLACK_BAMBOO_STALK;
    public static Block BLACK_BAMBOO_SAPLING;
    public static Block BLACK_BAMBOO_MOSAIC;
    public static WoodFamily PINK_JACARANDA;
    public static Block PINK_JACARANDA_SAPLING;
    public static Block PINK_JACARANDA_SHELF;
    public static WoodFamily BLUE_TIMBER_PINE;
    public static Block BLUE_TIMBER_PINE_SAPLING;
    public static Block BLUE_TIMBER_PINE_SHELF;
    public static WoodFamily PALO_VERDE;
    public static Block PALO_VERDE_SAPLING;
    public static Block PALO_VERDE_SHELF;
    public static WoodFamily WISTERIA;
    public static Block WISTERIA_SAPLING;
    public static Block WISTERIA_SHELF;
    /** Hanging vine tip (has the item) and its stem. */
    public static Block WISTERIA_VINES;
    public static Block WISTERIA_VINES_PLANT;

    /** Vanilla woods that get Red Woods chest, barrel, bookshelf, lectern, beehive and crafting-table variants. */
    static final List<String> VANILLA_WOODS = List.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak",
            "mangrove", "cherry", "bamboo", "crimson", "warped", "pale_oak", "poplar");

    static Block vanillaBlock(String path) {
        return BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(path));
    }

    public static void init() {
        WILLOW = new WoodFamily("willow");
        WILLOW_SAPLING = ModBlocks.register(
                "willow_sapling", Blocks.OAK_SAPLING,
                properties -> new StructureSaplingBlock(properties, Red_woods.id("willow_tree_one"),
                        new Vec3i(9, 10, 9), new Vec3i(4, 0, 4)));
        WILLOW_LEAVES_SPECKLED = ModBlocks.register(
                "willow_leaves_speckled", Blocks.OAK_LEAVES,
                properties -> new LeavesBlock(Optional.empty(), properties));
        DARK_OAK_PLANK_SHELF = ModBlocks.registerWooden(
                "dark_oak_plank_shelf", Blocks.OAK_SHELF, ShelfBlock::new, properties -> {}, true);
        WILLOW_SHELF = ModBlocks.registerWooden(
                "willow_shelf", Blocks.OAK_SHELF, ShelfBlock::new, properties -> {}, true);

        FEVER = new WoodFamily("fever");
        FEVER_SAPLING = ModBlocks.register(
                "fever_sapling", Blocks.OAK_SAPLING,
                properties -> new StructureSaplingBlock(properties, Red_woods.id("yellow_fever_tree_one"),
                        new Vec3i(12, 10, 12), new Vec3i(5, 0, 4)));
        FEVER_SHELF = ModBlocks.registerWooden(
                "fever_shelf", Blocks.OAK_SHELF, ShelfBlock::new, properties -> {}, true);

        PINK_JACARANDA = new WoodFamily("pink_jacaranda");
        PINK_JACARANDA_SAPLING = ModBlocks.register(
                "pink_jacaranda_sapling", Blocks.OAK_SAPLING,
                properties -> new StructureSaplingBlock(properties, Red_woods.id("pink_jacaranda_tree_one"),
                        new Vec3i(9, 11, 11), new Vec3i(4, 0, 5)));
        PINK_JACARANDA_SHELF = ModBlocks.registerWooden(
                "pink_jacaranda_shelf", Blocks.OAK_SHELF, ShelfBlock::new, properties -> {}, true);
        BLUE_TIMBER_PINE = new WoodFamily("blue_timber_pine");
        BLUE_TIMBER_PINE_SAPLING = ModBlocks.register(
                "blue_timber_pine_sapling", Blocks.OAK_SAPLING,
                properties -> new StructureSaplingBlock(properties, Red_woods.id("yellow_fever_tree_one"), // TODO: own tree structure
                        new Vec3i(12, 10, 12), new Vec3i(5, 0, 4)));
        BLUE_TIMBER_PINE_SHELF = ModBlocks.registerWooden(
                "blue_timber_pine_shelf", Blocks.OAK_SHELF, ShelfBlock::new, properties -> {}, true);
        PALO_VERDE = new WoodFamily("palo_verde");
        PALO_VERDE_SAPLING = ModBlocks.register(
                "palo_verde_sapling", Blocks.OAK_SAPLING,
                properties -> new StructureSaplingBlock(properties, Red_woods.id("yellow_fever_tree_one"), // TODO: own tree structure
                        new Vec3i(12, 10, 12), new Vec3i(5, 0, 4)));
        PALO_VERDE_SHELF = ModBlocks.registerWooden(
                "palo_verde_shelf", Blocks.OAK_SHELF, ShelfBlock::new, properties -> {}, true);
        WISTERIA = new WoodFamily("wisteria");
        WISTERIA_SAPLING = ModBlocks.register(
                "wisteria_sapling", Blocks.OAK_SAPLING,
                properties -> new StructureSaplingBlock(properties, Red_woods.id("yellow_fever_tree_one"), // TODO: own tree structure
                        new Vec3i(12, 10, 12), new Vec3i(5, 0, 4)));
        WISTERIA_SHELF = ModBlocks.registerWooden(
                "wisteria_shelf", Blocks.OAK_SHELF, ShelfBlock::new, properties -> {}, true);
        WISTERIA_VINES = ModBlocks.register("wisteria_vines", Blocks.WEEPING_VINES, WisteriaVinesBlock::new);
        WISTERIA_VINES_PLANT = ModBlocks.registerWithoutItem("wisteria_vines_plant", Blocks.WEEPING_VINES_PLANT,
                WisteriaVinesPlantBlock::new);
        BLACK_BAMBOO = new WoodFamily("black_bamboo", true);
        BLACK_BAMBOO_SHELF = ModBlocks.registerWooden(
                "black_bamboo_shelf", Blocks.OAK_SHELF, ShelfBlock::new, properties -> {}, true);
        BLACK_BAMBOO_STALK = ModBlocks.register("black_bamboo", Blocks.BAMBOO, BambooStalkBlock::new);
        BLACK_BAMBOO_SAPLING = ModBlocks.registerWithoutItem("black_bamboo_sapling", Blocks.BAMBOO_SAPLING,
                BambooSaplingBlock::new);
        BLACK_BAMBOO_MOSAIC = ModBlocks.registerWooden("black_bamboo_mosaic", Blocks.BAMBOO_MOSAIC, Block::new,
                properties -> {}, true);
        ModBlocks.registerStairSlabVariant("black_bamboo_mosaic", BLACK_BAMBOO_MOSAIC);

        ModBookshelves.registerVanillaVariants();
        ModLecterns.registerVanillaVariants();
        ModBeehives.registerVanillaVariants();
        ModBeehives.registerBeeHomeStates();
        ModBlocks.registerFlammable(WILLOW_SAPLING, 60, 100);
        ModBlocks.registerFlammable(FEVER_SAPLING, 60, 100);
        ModBlocks.registerFlammable(PINK_JACARANDA_SAPLING, 60, 100);
        ModBlocks.registerFlammable(BLUE_TIMBER_PINE_SAPLING, 60, 100);
        ModBlocks.registerFlammable(PALO_VERDE_SAPLING, 60, 100);
        ModBlocks.registerFlammable(WISTERIA_SAPLING, 60, 100);
        ModBlocks.registerFlammable(WISTERIA_VINES, 15, 100);
        ModBlocks.registerFlammable(WISTERIA_VINES_PLANT, 15, 100);
        ModBlocks.registerFlammable(WILLOW_LEAVES_SPECKLED, 30, 60);
        Set<Block> signs = new HashSet<>();
        Set<Block> hangingSigns = new HashSet<>();
        Set<Block> chiseledBookshelves = new HashSet<>();
        for (WoodFamily family : WoodFamily.all()) {
            family.registerBehaviors();
            signs.add(family.standingSign);
            signs.add(family.wallSign);
            hangingSigns.add(family.ceilingHangingSign);
            hangingSigns.add(family.wallHangingSign);
        }

        // These vanilla blocks create vanilla block entities which validate their block types.
        addValidBlocks("shelf", Set.of(DARK_OAK_PLANK_SHELF, WILLOW_SHELF, FEVER_SHELF, BLACK_BAMBOO_SHELF, PINK_JACARANDA_SHELF, BLUE_TIMBER_PINE_SHELF, PALO_VERDE_SHELF, WISTERIA_SHELF));
        addValidBlocks("lectern", ModLecterns.all().stream().map(ModLecterns.Variant::block).toList());
        addValidBlocks("beehive", ModBeehives.all().stream().map(ModBeehives.Variant::block).toList());
        for (ModBookshelves.Variant variant : ModBookshelves.all()) {
            chiseledBookshelves.add(variant.chiseledBlock());
        }
        addValidBlocks("chiseled_bookshelf", chiseledBookshelves);
        addValidBlocks("sign", signs);
        addValidBlocks("hanging_sign", hangingSigns);
        addValidBlocks("barrel", ModBarrels.blocks());
        addValidBlocks("banner", ModBanners.all().stream().flatMap(b -> java.util.stream.Stream.of(b.standing(), b.wall())).toList());
    }

    private static void addValidBlocks(String typeId, Collection<? extends Block> addedBlocks) {
        FabricBlockEntityType type = (FabricBlockEntityType) (Object)
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(typeId));
        addedBlocks.forEach(type::addValidBlock);
    }
}
