package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Registers the two pre-designed, full-color banners. */
public final class ModBanners {
    public record Banner(String id, Block standing, Block wall, Item item) {}

    private static final List<Banner> BANNERS = new ArrayList<>();

    private ModBanners() {}

    public static void register() {
        register("gay_pride_banner");
        register("pan_pride_banner");
    }

    private static void register(String path) {
        ResourceKey<Block> standingKey = ResourceKey.create(Registries.BLOCK, Red_woods.id(path));
        ResourceKey<Block> wallKey = ResourceKey.create(Registries.BLOCK, Red_woods.id("wall_" + path));
        Block standing = Registry.register(BuiltInRegistries.BLOCK, Red_woods.id(path),
                new BannerBlock(DyeColor.WHITE, BlockBehaviour.Properties.of().noCollision()
                        .setId(standingKey)
                        .overrideLootTable(java.util.Optional.of(ResourceKey.create(Registries.LOOT_TABLE,
                                Red_woods.id("blocks/" + path))))));
        ModBlocks.trackLootTableBlock(standing);
        Block wall = Registry.register(BuiltInRegistries.BLOCK, Red_woods.id("wall_" + path),
                new WallBannerBlock(DyeColor.WHITE, BlockBehaviour.Properties.of().noCollision()
                        .setId(wallKey)
                        .overrideLootTable(java.util.Optional.of(ResourceKey.create(Registries.LOOT_TABLE,
                                Red_woods.id("blocks/wall_" + path))))));
        ModBlocks.trackLootTableBlock(wall);

        ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Red_woods.id(path));
        BannerPattern pattern = new BannerPattern(Red_woods.id(path), "block.red_woods." + path);
        BannerPatternLayers layers = new BannerPatternLayers.Builder()
                .add(Holder.direct(pattern), DyeColor.WHITE)
                .build();
        Item item = Registry.register(BuiltInRegistries.ITEM, Red_woods.id(path),
                new BannerItem(standing, wall, new Item.Properties().setId(itemKey)
                        .component(DataComponents.BANNER_PATTERNS, layers)));
        BANNERS.add(new Banner(path, standing, wall, item));
    }

    public static List<Banner> all() {
        return List.copyOf(BANNERS);
    }

    public static ItemStack bannerStack(Banner banner) {
        return new ItemStack(banner.item());
    }
}
