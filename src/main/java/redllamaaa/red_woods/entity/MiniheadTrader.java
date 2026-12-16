package redllamaaa.red_woods.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.level.Level;
import redllamaaa.red_woods.Red_woods;

/** A second wandering trader that spawns with the vanilla one and sells only mini-block heads (data/red_woods/trade_set/miniheads.json). */
public class MiniheadTrader extends WanderingTrader {
	private static final ResourceKey<TradeSet> TRADES = ResourceKey.create(Registries.TRADE_SET, Red_woods.id("miniheads"));

	public MiniheadTrader(EntityType<? extends WanderingTrader> type, Level level) {
		super(type, level);
	}

	@Override
	protected void updateTrades(ServerLevel level) {
		addOffersFromTradeSet(level, getOffers(), TRADES);
	}
}
