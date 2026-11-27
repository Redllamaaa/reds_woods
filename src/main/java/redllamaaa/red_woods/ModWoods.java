package redllamaaa.red_woods;

import java.util.HashSet;
import java.util.Set;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.core.Vec3i;
import redllamaaa.red_woods.block.StructureSaplingBlock;

public final class ModWoods {
    public static WoodFamily WILLOW;
    public static Block WILLOW_SAPLING;
    public static Block WILLOW_LEAVES_SPECKLED;
    public static Block DARK_OAK_PLANK_SHELF;
    public static Block WILLOW_SHELF;

    public static WoodFamily FEVER;
    public static Block FEVER_SAPLING;
    public static Block FEVER_SHELF;

    private static boolean initialized;

    public static void init() {
        if (initialized) {
            return;
        }

        // Register the custom wood and one-off blocks explicitly before their dependent
        // variants, behaviors, and block entity compatibility are configured below.
        WILLOW = WoodFamily.create("willow");
        WILLOW_SAPLING = ModBlocks.register(
                "willow_sapling", Blocks.OAK_SAPLING,
                properties -> new StructureSaplingBlock(properties, Red_woods.id("willow_tree_one"),
                        new Vec3i(9, 10, 9), new Vec3i(4, 0, 4)));
        WILLOW_LEAVES_SPECKLED = ModBlocks.register(
                "willow_leaves_speckled", Blocks.OAK_LEAVES,
                properties -> new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), properties));
        DARK_OAK_PLANK_SHELF = ModBlocks.registerWooden(
                "dark_oak_plank_shelf", Blocks.OAK_SHELF, ShelfBlock::new);
        WILLOW_SHELF = ModBlocks.registerWooden(
                "willow_shelf", Blocks.OAK_SHELF, ShelfBlock::new);

        FEVER = WoodFamily.create("fever");
        FEVER_SAPLING = ModBlocks.register(
                "fever_sapling", Blocks.OAK_SAPLING,
                properties -> new StructureSaplingBlock(properties, Red_woods.id("yellow_fever_tree_one"),
                        new Vec3i(12, 10, 12), new Vec3i(5, 0, 4)));
        FEVER_SHELF = ModBlocks.registerWooden(
                "fever_shelf", Blocks.OAK_SHELF, ShelfBlock::new);


        ModBookshelves.registerVanillaVariants();
        ModLecterns.registerVanillaVariants();
        ModBeehives.registerVanillaVariants();
        ModBeehives.registerBeeHomeStates();
        ModBlocks.registerFlammable(WILLOW_SAPLING, 60, 100);
        ModBlocks.registerFlammable(FEVER_SAPLING, 60, 100);
        ModBlocks.registerFlammable(WILLOW_LEAVES_SPECKLED, 30, 60);
        Set<Block> shelves = new HashSet<>();
        Set<Block> signs = new HashSet<>();
        Set<Block> hangingSigns = new HashSet<>();
        shelves.add(DARK_OAK_PLANK_SHELF);
        shelves.add(WILLOW_SHELF);
        shelves.add(FEVER_SHELF);
        Set<Block> chiseledBookshelves = new HashSet<>();
        for (WoodFamily family : WoodFamily.all()) {
            family.registerBehaviors();
            chiseledBookshelves.add(family.chiseledBookshelf);
            signs.add(family.standingSign);
            signs.add(family.wallSign);
            hangingSigns.add(family.ceilingHangingSign);
            hangingSigns.add(family.wallHangingSign);
        }
        ModBlocks.registerBehaviors();

        // These vanilla blocks create vanilla block entities which validate their block types.
        addValidBlocks("shelf", shelves);
        addValidBlocks("lectern", ModLecterns.all().stream().map(variant -> (Block) variant.block())
                .collect(java.util.stream.Collectors.toUnmodifiableSet()));
        addValidBlocks("beehive", ModBeehives.all().stream().map(variant -> (Block) variant.block())
                .collect(java.util.stream.Collectors.toUnmodifiableSet()));
        for (ModBookshelves.Variant variant : ModBookshelves.all()) {
            chiseledBookshelves.add(variant.chiseledBlock());
        }
        addValidBlocks("chiseled_bookshelf", chiseledBookshelves);
        addValidBlocks("sign", signs);
        addValidBlocks("hanging_sign", hangingSigns);
        addValidBlocks("barrel", Set.copyOf(ModBarrels.blocks()));
        addValidBlocks("banner", ModBanners.all().stream().flatMap(b -> java.util.stream.Stream.of(b.standing(), b.wall()))
                .collect(java.util.stream.Collectors.toUnmodifiableSet()));
        initialized = true;
    }

    private static void addValidBlocks(String typeId, Set<Block> addedBlocks) {
        FabricBlockEntityType type = (FabricBlockEntityType) (Object)
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(typeId));
        addedBlocks.forEach(type::addValidBlock);
    }
}
