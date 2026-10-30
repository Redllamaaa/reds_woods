package redllamaaa.red_woods.mixin;

import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.LoomMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import redllamaaa.red_woods.Red_woods;

@Mixin(LoomMenu.class)
public abstract class LoomMenuMixin {
    private static final ResourceKey<BannerPattern> GAY_PRIDE_PATTERN = ResourceKey.create(
            Registries.BANNER_PATTERN, Red_woods.id("gay_pride_banner"));
    private static final ResourceKey<BannerPattern> PAN_PRIDE_PATTERN = ResourceKey.create(
            Registries.BANNER_PATTERN, Red_woods.id("pan_pride_banner"));

    @Shadow @Final private Slot dyeSlot;

    @Inject(method = "getSelectablePatterns(Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;",
            at = @At("RETURN"), cancellable = true)
    private void redWoods$requireWhiteDye(ItemStack patternStack,
            CallbackInfoReturnable<List<Holder<BannerPattern>>> cir) {
        if (this.dyeSlot.getItem().get(DataComponents.DYE) == DyeColor.WHITE) {
            return;
        }

        cir.setReturnValue(cir.getReturnValue().stream()
                .filter(pattern -> !pattern.is(GAY_PRIDE_PATTERN) && !pattern.is(PAN_PRIDE_PATTERN))
                .toList());
    }
}
