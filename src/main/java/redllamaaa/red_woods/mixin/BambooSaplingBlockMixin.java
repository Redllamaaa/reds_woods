package redllamaaa.red_woods.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import redllamaaa.red_woods.ModWoods;

/** Black bamboo saplings grow, and pick-block, as black bamboo. See {@link BambooStalkBlockMixin}. */
@Mixin(BambooSaplingBlock.class)
abstract class BambooSaplingBlockMixin {
    @Redirect(method = {"updateShape", "growBamboo"},
            at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
                    target = "Lnet/minecraft/world/level/block/Blocks;BAMBOO:Lnet/minecraft/world/level/block/Block;"))
    private Block red_woods$stalk() {
        return (Object) this == ModWoods.BLACK_BAMBOO_SAPLING ? ModWoods.BLACK_BAMBOO_STALK : Blocks.BAMBOO;
    }

    @Redirect(method = "getCloneItemStack",
            at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
                    target = "Lnet/minecraft/world/item/Items;BAMBOO:Lnet/minecraft/world/item/Item;"))
    private Item red_woods$item() {
        return (Object) this == ModWoods.BLACK_BAMBOO_SAPLING ? ModWoods.BLACK_BAMBOO_STALK.asItem() : Items.BAMBOO;
    }
}
