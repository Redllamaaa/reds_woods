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
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import redllamaaa.red_woods.block.WillowSaplingBlock;

public final class ModWoods {
    public static final WoodFamily WILLOW = WoodFamily.create("willow");
    public static final Block WILLOW_SAPLING = ModBlocks.register(
            "willow_sapling", Blocks.OAK_SAPLING,
            WillowSaplingBlock::new);
    public static final Block WILLOW_LEAVES_SPECKLED = ModBlocks.register(
            "willow_leaves_speckled", Blocks.OAK_LEAVES,
            properties -> new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), properties));
    public static final Block DARK_OAK_PLANK_SHELF = ModBlocks.registerWooden(
            "dark_oak_plank_shelf", Blocks.OAK_SHELF, ShelfBlock::new);
    public static final Block WILLOW_SHELF = ModBlocks.registerWooden(
            "willow_shelf", Blocks.OAK_SHELF, ShelfBlock::new);
    public static void init() {
        ModBookshelves.registerVanillaVariants();
        ModLecterns.registerVanillaVariants();
        ModBeehives.registerVanillaVariants();
        ModBeehives.registerBeeHomeStates();
        ModBlocks.registerBehaviors();
        FlammableBlockRegistry.getDefaultInstance().add(WILLOW_SAPLING, 60, 100);
        FlammableBlockRegistry.getDefaultInstance().add(WILLOW_LEAVES_SPECKLED, 30, 60);
        Set<Block> shelves = new HashSet<>();
        Set<Block> signs = new HashSet<>();
        Set<Block> hangingSigns = new HashSet<>();
        shelves.add(DARK_OAK_PLANK_SHELF);
        shelves.add(WILLOW_SHELF);
        Set<Block> chiseledBookshelves = new HashSet<>();
        for (WoodFamily family : WoodFamily.all()) {
            family.registerBehaviors();
            chiseledBookshelves.add(family.chiseledBookshelf);
            signs.add(family.standingSign);
            signs.add(family.wallSign);
            hangingSigns.add(family.ceilingHangingSign);
            hangingSigns.add(family.wallHangingSign);
        }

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
    }

    private static void addValidBlocks(String typeId, Set<Block> addedBlocks) {
        FabricBlockEntityType type = (FabricBlockEntityType) (Object)
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(typeId));
        addedBlocks.forEach(type::addValidBlock);
    }
}
