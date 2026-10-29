package redllamaaa.red_woods;

import java.util.HashSet;
import java.util.Set;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShelfBlock;

public final class ModWoods {
    public static final WoodFamily WILLOW = WoodFamily.create("willow");
    public static final Block DARK_OAK_PLANK_SHELF = ModBlocks.registerWooden(
            "dark_oak_plank_shelf", Blocks.OAK_SHELF, ShelfBlock::new);

    public static void init() {
        ModBlocks.registerBehaviors();
        Set<Block> shelves = new HashSet<>();
        Set<Block> signs = new HashSet<>();
        Set<Block> hangingSigns = new HashSet<>();
        shelves.add(DARK_OAK_PLANK_SHELF);
        for (WoodFamily family : WoodFamily.all()) {
            family.registerBehaviors();
            shelves.add(family.shelf);
            signs.add(family.standingSign);
            signs.add(family.wallSign);
            hangingSigns.add(family.ceilingHangingSign);
            hangingSigns.add(family.wallHangingSign);
        }

        // These vanilla blocks create vanilla block entities which validate their block types.
        addValidBlocks("shelf", shelves);
        addValidBlocks("sign", signs);
        addValidBlocks("hanging_sign", hangingSigns);
    }

    private static void addValidBlocks(String typeId, Set<Block> addedBlocks) {
        FabricBlockEntityType type = (FabricBlockEntityType) (Object)
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(typeId));
        addedBlocks.forEach(type::addValidBlock);
    }
}
