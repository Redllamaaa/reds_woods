package redllamaaa.red_woods.mixin.client;

import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import redllamaaa.red_woods.Red_woods;

@Mixin(HangingSignEditScreen.class)
public abstract class HangingSignEditScreenMixin {
    @Shadow @Final @Mutable private Identifier texture;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void red_woods$useModHangingSignTexture(SignBlockEntity sign, SignTextSlot slot, boolean filter,
                                                    CallbackInfo ci) {
        WoodType woodType = SignBlock.getWoodType(sign.getBlockState().getBlock());
        String name = woodType.name();
        if (name.startsWith(Red_woods.MOD_ID + ":")) {
            String woodName = name.substring(name.indexOf(':') + 1);
            this.texture = Red_woods.id("textures/gui/hanging_signs/" + woodName + ".png");
        }
    }
}
