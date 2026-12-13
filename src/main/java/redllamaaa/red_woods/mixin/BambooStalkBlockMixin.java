package redllamaaa.red_woods.mixin;

import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import redllamaaa.red_woods.ModWoods;

/** Vanilla hardcodes {@code Blocks.BAMBOO}/{@code BAMBOO_SAPLING} for placement and growth; black bamboo uses its own. */
@Mixin(BambooStalkBlock.class)
abstract class BambooStalkBlockMixin {
    @Redirect(method = {"getStateForPlacement", "updateShape", "growBamboo", "getHeightAboveUpToMax", "getHeightBelowUpToMax"},
            at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
                    target = "Lnet/minecraft/world/level/block/Blocks;BAMBOO:Lnet/minecraft/world/level/block/Block;"))
    private Block red_woods$stalk() {
        return (Object) this == ModWoods.BLACK_BAMBOO_STALK ? ModWoods.BLACK_BAMBOO_STALK : Blocks.BAMBOO;
    }

    @Redirect(method = "getStateForPlacement",
            at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
                    target = "Lnet/minecraft/world/level/block/Blocks;BAMBOO_SAPLING:Lnet/minecraft/world/level/block/Block;"))
    private Block red_woods$sapling() {
        return (Object) this == ModWoods.BLACK_BAMBOO_STALK ? ModWoods.BLACK_BAMBOO_SAPLING : Blocks.BAMBOO_SAPLING;
    }
}
