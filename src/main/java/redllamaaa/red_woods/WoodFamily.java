package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.sounds.AmbientLeavesBlockSoundPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.core.Registry;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import redllamaaa.red_woods.block.StrippableLogBlock;
import java.util.function.Function;

/** Registers the blocks and items that make up one wood type. */
public final class WoodFamily {
    public static final List<WoodFamily> ALL = new ArrayList<>();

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
    public final Block shelf;
    public final EntityType<Boat> boatType;
    public final Item boatItem;
    public final EntityType<ChestBoat> chestBoatType;
    public final Item chestBoatItem;

    private WoodFamily(String name) {
        this.name = name;
        this.blockSetType = BlockSetTypeBuilder.copyOf(BlockSetType.OAK)
                .register(Red_woods.id(name));
        this.woodType = WoodTypeBuilder.copyOf(WoodType.OAK)
                .register(Red_woods.id(name), blockSetType);
        this.strippedLog = registerBlock("stripped_" + name + "_log", RotatedPillarBlock::new);
        this.log = registerBlock(name + "_log", properties ->
                new StrippableLogBlock((RotatedPillarBlock) strippedLog, properties));
        this.strippedWood = registerBlock("stripped_" + name + "_wood", RotatedPillarBlock::new);
        this.wood = registerBlock(name + "_wood", properties ->
                new StrippableLogBlock((RotatedPillarBlock) strippedWood, properties));
        this.leaves = registerBlock(name + "_leaves", Blocks.OAK_LEAVES, properties ->
                new LeavesBlock(AmbientLeavesBlockSoundPlayer.noAmbientSound(), properties));
        this.planks = registerBlock(name + "_planks", properties -> new Block(properties));
        this.stairs = registerBlock(name + "_stairs", properties -> new StairBlock(planks.defaultBlockState(), properties));
        this.slab = registerBlock(name + "_slab", SlabBlock::new);
        this.fence = registerBlock(name + "_fence", FenceBlock::new);
        this.fenceGate = registerBlock(name + "_fence_gate", properties -> new FenceGateBlock(woodType, properties));
        this.door = registerBlock(name + "_door", properties -> new DoorBlock(blockSetType, properties));
        this.trapdoor = registerBlock(name + "_trapdoor", properties ->
                new TrapDoorBlock(blockSetType, properties.noOcclusion()));
        this.pressurePlate = registerBlock(name + "_pressure_plate", properties ->
                new PressurePlateBlock(blockSetType, properties));
        this.button = registerBlock(name + "_button", properties -> new ButtonBlock(blockSetType, 30, properties));
        this.standingSign = registerBlockOnly(name + "_sign",
                properties -> new StandingSignBlock(woodType, properties.noCollision()));
        this.wallSign = registerBlockOnly(name + "_wall_sign",
                properties -> new WallSignBlock(woodType, properties.noCollision()));
        this.signItem = registerItem(name + "_sign", properties ->
                new StandingAndWallBlockItem(standingSign, wallSign, net.minecraft.core.Direction.DOWN, properties));
        this.ceilingHangingSign = registerBlockOnly(name + "_hanging_sign",
                properties -> new CeilingHangingSignBlock(woodType, properties.noCollision()));
        this.wallHangingSign = registerBlockOnly(name + "_wall_hanging_sign",
                properties -> new WallHangingSignBlock(woodType, properties.noCollision()));
        this.hangingSignItem = registerItem(name + "_hanging_sign",
                properties -> new HangingSignItem(ceilingHangingSign, wallHangingSign, properties));
        this.shelf = registerBlock(name + "_shelf", ShelfBlock::new);
        this.boatType = registerBoatType(name + "_boat",
                (type, level) -> new Boat(type, level,
                        () -> BuiltInRegistries.ITEM.getValue(Red_woods.id(name + "_boat"))));
        this.boatItem = registerItem(name + "_boat", properties -> new BoatItem(boatType, properties));
        this.chestBoatType = registerChestBoatType(name + "_chest_boat",
                (type, level) -> new ChestBoat(type, level,
                        () -> BuiltInRegistries.ITEM.getValue(Red_woods.id(name + "_chest_boat"))));
        this.chestBoatItem = registerItem(name + "_chest_boat",
                properties -> new BoatItem(chestBoatType, properties));
        ALL.add(this);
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
        registry.add(shelf, 5, 20);
    }

    private static Block registerBlock(String path, Function<BlockBehaviour.Properties, Block> factory) {
        Block block = registerBlockOnly(path, factory);
        registerItem(path, properties -> new BlockItem(block, properties));
        return block;
    }

    private static Block registerBlock(String path, BlockBehaviour copyPropertiesFrom,
                                       Function<BlockBehaviour.Properties, Block> factory) {
        Identifier id = Red_woods.id(path);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.ofFullCopy(copyPropertiesFrom)
                .setId(blockKey);
        Block block = factory.apply(properties);
        Registry.register(BuiltInRegistries.BLOCK, id, block);
        registerItem(path, itemProperties -> new BlockItem(block, itemProperties));
        return block;
    }

    private static Block registerBlockOnly(String path, Function<BlockBehaviour.Properties, Block> factory) {
        Identifier id = Red_woods.id(path);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().strength(2.0F).sound(SoundType.WOOD).setId(blockKey);
        Block block = factory.apply(properties);
        Registry.register(BuiltInRegistries.BLOCK, id, block);
        return block;
    }

    private static Item registerItem(String path, Function<Item.Properties, Item> factory) {
        Identifier itemId = Red_woods.id(path);
        Item item = factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, itemId)));
        Registry.register(BuiltInRegistries.ITEM, itemId, item);
        return item;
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
