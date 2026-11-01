package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import redllamaaa.red_woods.block.VariantChestBlock;
import redllamaaa.red_woods.block.VariantChestBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import redllamaaa.red_woods.block.StrippableLogBlock;

/** Registers the blocks and items that make up one wood type. */
public final class WoodFamily {
    private static final List<WoodFamily> FAMILIES = new ArrayList<>();

    public final String name;
    public final BlockSetType blockSetType;
    public final WoodType woodType;
    public final Block log;
    public final Block strippedLog;
    public final Block wood;
    public final Block strippedWood;
    public final Block leaves;
    public final Block planks;
    public final Block stairs;
    public final Block slab;
    public final Block fence;
    public final Block fenceGate;
    public final Block door;
    public final Block trapdoor;
    public final Block pressurePlate;
    public final Block button;
    public final Block standingSign;
    public final Block wallSign;
    public final Item signItem;
    public final Block ceilingHangingSign;
    public final Block wallHangingSign;
    public final Item hangingSignItem;
    public final Block bookshelf;
    public final Block chiseledBookshelf;
    public final Block lectern;
    public final Block beehive;
    public final EntityType<Boat> boatType;
    public final Item boatItem;
    public final EntityType<ChestBoat> chestBoatType;
    public final Item chestBoatItem;
    public final VariantChestBlock chest;
    public final BlockEntityType<VariantChestBlockEntity> chestBlockEntityType;
    public final BarrelBlock barrel;
    public final Block craftingTable;

    private WoodFamily(String name) {
        this.name = name;
        this.blockSetType = BlockSetTypeBuilder.copyOf(BlockSetType.OAK)
                .register(Red_woods.id(name));
        this.woodType = WoodTypeBuilder.copyOf(WoodType.OAK)
                .register(Red_woods.id(name), blockSetType);
        this.strippedLog = ModBlocks.registerFamilyBlock("stripped_" + name + "_log", RotatedPillarBlock::new);
        this.log = ModBlocks.registerFamilyBlock(name + "_log", properties ->
                new StrippableLogBlock((RotatedPillarBlock) strippedLog, properties));
        this.strippedWood = ModBlocks.registerFamilyBlock("stripped_" + name + "_wood", RotatedPillarBlock::new);
        this.wood = ModBlocks.registerFamilyBlock(name + "_wood", properties ->
                new StrippableLogBlock((RotatedPillarBlock) strippedWood, properties));
        this.leaves = ModBlocks.registerFamilyBlock(name + "_leaves", Blocks.OAK_LEAVES, properties ->
                new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), properties));
        this.planks = ModBlocks.registerFamilyBlock(name + "_planks", properties -> new Block(properties));
        this.stairs = ModBlocks.registerFamilyBlock(name + "_stairs", properties -> new StairBlock(planks.defaultBlockState(), properties));
        this.slab = ModBlocks.registerFamilyBlock(name + "_slab", SlabBlock::new);
        ModBlocks.trackStairSlabVariant(name, planks, stairs, slab);
        this.fence = ModBlocks.registerFamilyBlock(name + "_fence", FenceBlock::new);
        this.fenceGate = ModBlocks.registerFamilyBlock(name + "_fence_gate", properties -> new FenceGateBlock(woodType, properties));
        this.door = ModBlocks.registerFamilyBlock(name + "_door", properties -> new DoorBlock(blockSetType, properties));
        this.trapdoor = ModBlocks.registerFamilyBlock(name + "_trapdoor", properties ->
                new TrapDoorBlock(blockSetType, properties.noOcclusion()));
        this.pressurePlate = ModBlocks.registerFamilyBlock(name + "_pressure_plate", properties ->
                new PressurePlateBlock(blockSetType, properties));
        this.button = ModBlocks.registerFamilyBlock(name + "_button", properties -> new ButtonBlock(blockSetType, 30, properties));
        this.standingSign = ModBlocks.registerFamilyBlockOnly(name + "_sign",
                properties -> new StandingSignBlock(woodType, properties.noCollision()));
        this.wallSign = ModBlocks.registerFamilyBlockOnly(name + "_wall_sign",
                properties -> new WallSignBlock(woodType, properties.noCollision()));
        this.signItem = ModBlocks.registerItem(name + "_sign", properties ->
                new StandingAndWallBlockItem(standingSign, wallSign, net.minecraft.core.Direction.DOWN, properties));
        this.ceilingHangingSign = ModBlocks.registerFamilyBlockOnly(name + "_hanging_sign",
                properties -> new CeilingHangingSignBlock(woodType, properties.noCollision()));
        this.wallHangingSign = ModBlocks.registerFamilyBlockOnly(name + "_wall_hanging_sign",
                properties -> new WallHangingSignBlock(woodType, properties.noCollision()));
        this.hangingSignItem = ModBlocks.registerItem(name + "_hanging_sign",
                properties -> new HangingSignItem(ceilingHangingSign, wallHangingSign, properties));
        ModBookshelves.Variant bookshelfVariant = ModBookshelves.registerWoodFamily(name, planks, slab);
        this.bookshelf = bookshelfVariant.block();
        this.chiseledBookshelf = bookshelfVariant.chiseledBlock();
        this.lectern = ModLecterns.registerWoodFamily(name, planks, slab, bookshelf).block();
        this.beehive = ModBeehives.registerWoodFamily(name, planks).block();
        this.boatType = registerBoatType(name + "_boat",
                (type, level) -> new Boat(type, level,
                        () -> BuiltInRegistries.ITEM.getValue(Red_woods.id(name + "_boat"))));
        this.boatItem = ModBlocks.registerItem(name + "_boat", properties -> new BoatItem(boatType, properties));
        this.chestBoatType = registerChestBoatType(name + "_chest_boat",
                (type, level) -> new ChestBoat(type, level,
                        () -> BuiltInRegistries.ITEM.getValue(Red_woods.id(name + "_chest_boat"))));
        this.chestBoatItem = ModBlocks.registerItem(name + "_chest_boat",
                properties -> new BoatItem(chestBoatType, properties));
        ModChests.ChestVariant chestVariant = ModChests.registerFamilyChest(name, planks);
        this.chest = chestVariant.block();
        this.chestBlockEntityType = chestVariant.blockEntityType();
        ModBarrels.BarrelVariant barrelVariant = ModBarrels.registerFamilyBarrel(name, planks);
        this.barrel = barrelVariant.block();
        this.craftingTable = ModCraftingTables.registerFamilyVariant(name, planks).block();
        FAMILIES.add(this);
    }

    public static List<WoodFamily> all() {
        return List.copyOf(FAMILIES);
    }

    public List<ItemLike> creativeTabItems() {
        return List.of(
                log, strippedLog, wood, strippedWood, leaves, planks,
                stairs, slab, fence, fenceGate, door, trapdoor, pressurePlate, button,
                signItem, hangingSignItem, boatItem, chestBoatItem, chest, barrel, lectern, beehive, craftingTable);
    }

    public static WoodFamily create(String name) {
        return new WoodFamily(name);
    }

    public void registerBehaviors() {
        FlammableBlockRegistry registry = FlammableBlockRegistry.getDefaultInstance();
        registry.add(log, 5, 5);
        registry.add(strippedLog, 5, 5);
        registry.add(wood, 5, 5);
        registry.add(strippedWood, 5, 5);
        registry.add(leaves, 30, 60);
        registry.add(planks, 5, 20);
        registry.add(stairs, 5, 20);
        registry.add(slab, 5, 20);
        registry.add(fence, 5, 20);
        registry.add(fenceGate, 5, 20);
        registry.add(door, 5, 20);
        registry.add(trapdoor, 5, 20);
        registry.add(pressurePlate, 5, 20);
        registry.add(button, 5, 20);
        registry.add(standingSign, 5, 20);
        registry.add(wallSign, 5, 20);
        registry.add(ceilingHangingSign, 5, 20);
        registry.add(wallHangingSign, 5, 20);
        registry.add(bookshelf, 5, 20);
        registry.add(chiseledBookshelf, 5, 20);
        registry.add(lectern, 5, 20);
        registry.add(beehive, 5, 20);
        registry.add(chest, 5, 20);
        registry.add(barrel, 5, 20);
        registry.add(craftingTable, 5, 20);
    }

    private static EntityType<Boat> registerBoatType(String path, EntityType.EntityFactory<Boat> factory) {
        Identifier id = Red_woods.id(path);
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
        EntityType<Boat> type = EntityType.Builder.of(factory, MobCategory.MISC)
                .sized(1.375F, 0.5625F)
                .clientTrackingRange(10)
                .build(key);
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, type);
    }

    private static EntityType<ChestBoat> registerChestBoatType(String path, EntityType.EntityFactory<ChestBoat> factory) {
        Identifier id = Red_woods.id(path);
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
        EntityType<ChestBoat> type = EntityType.Builder.of(factory, MobCategory.MISC)
                .sized(1.375F, 0.5625F)
                .clientTrackingRange(10)
                .build(key);
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, type);
    }
}
