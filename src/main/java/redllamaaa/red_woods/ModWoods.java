package redllamaaa.red_woods;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShelfBlock;
import redllamaaa.red_woods.mixin.BlockEntityTypeAccessor;

public final class ModWoods {
    public static final WoodFamily WILLOW = WoodFamily.create("willow");

    public static void init() {
        ModBlocks.registerBehaviors();
        Set<Block> shelves = new HashSet<>();
        Set<Block> signs = new HashSet<>();
        Set<Block> hangingSigns = new HashSet<>();
        for (WoodFamily family : WoodFamily.ALL) {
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
        BlockEntityTypeAccessor type = (BlockEntityTypeAccessor) (Object)
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(Identifier.withDefaultNamespace(typeId));
        Set<Block> validBlocks = new HashSet<>(type.red_woods$getValidBlocks());
        validBlocks.addAll(addedBlocks);
        type.red_woods$setValidBlocks(Set.copyOf(validBlocks));
    }
}
