package redllamaaa.red_woods.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds one extra trade (a random pottery sherd for 6 emeralds), outside vanilla's trade sets so their odds are unchanged. */
@Mixin(WanderingTrader.class)
public abstract class WanderingTraderMixin {
    @Inject(method = "updateTrades", at = @At("RETURN"))
    private void red_woods$addSherdTrade(ServerLevel level, CallbackInfo ci) {
        WanderingTrader self = (WanderingTrader) (Object) this;
        BuiltInRegistries.ITEM.get(ItemTags.DECORATED_POT_SHERDS)
                .flatMap(sherds -> sherds.getRandomElement(self.getRandom()))
                .ifPresent(sherd -> self.getOffers().add(
                        new MerchantOffer(new ItemCost(Items.EMERALD, 4), new ItemStack(sherd), 4, 1, 0.05f)));
    }
}
