package redllamaaa.red_woods.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.RenderPipeline;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import redllamaaa.red_woods.ModCraftingTables;

@Mixin(CraftingScreen.class)
public abstract class CraftingTableScreenMixin {
    @Shadow @Final protected Component title;

    @ModifyArg(
            method = "extractBackground",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/renderer/RenderPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"),
            index = 1)
    private Identifier redWoods$selectVariantTexture(Identifier original) {
        if (!(title.getContents() instanceof TranslatableContents translated)
                || !translated.getKey().startsWith(ModCraftingTables.TITLE_PREFIX)) {
            return original;
        }

        String name = translated.getKey().substring(ModCraftingTables.TITLE_PREFIX.length());
        Identifier variantTexture = ModCraftingTables.guiTexture(name);
        return Minecraft.getInstance().getResourceManager().getResource(variantTexture).isPresent()
                ? variantTexture
                : original;
    }
}
