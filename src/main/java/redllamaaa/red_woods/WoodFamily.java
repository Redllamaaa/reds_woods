package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.*;
import java.util.Optional;
import redllamaaa.red_woods.block.VariantChestBlock;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.entity.vehicle.boat.ChestRaft;
import net.minecraft.world.entity.vehicle.boat.Raft;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import redllamaaa.red_woods.block.StrippableLogBlock;

/** Registers the blocks and items that make up one wood type. */
public final class WoodFamily {
    private static final List<WoodFamily> FAMILIES = new ArrayList<>();

    public final String name;
    public final BlockSetType blockSetType;
    public final WoodType woodType;
    /** Bamboo-style family: {@code _block} logs, no wood/leaves blocks, rafts instead of boats. */
    public final boolean bamboo;
    public final Block log;
    public final Block strippedLog;
    /** Null for bamboo families. */
    public final Block wood;
    /** Null for bamboo families. */
    public final Block strippedWood;
    /** Null for bamboo families. */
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
    public final Block lectern;
    public final Block beehive;
    public final EntityType<? extends AbstractBoat> boatType;
    public final Item boatItem;
    public final EntityType<? extends AbstractBoat> chestBoatType;
    public final Item chestBoatItem;
    public final VariantChestBlock chest;
    public final BarrelBlock barrel;
    public final Block craftingTable;

    public WoodFamily(String name) {
        this(name, false);
    }

    public WoodFamily(String name, boolean bamboo) {
        this.name = name;
        this.bamboo = bamboo;
        String logSuffix = bamboo ? "_block" : "_log";
        String vessel = bamboo ? "raft" : "boat";
        this.blockSetType = BlockSetTypeBuilder.copyOf(bamboo ? BlockSetType.BAMBOO : BlockSetType.DEFAULT_WOOD).build();
        this.woodType = WoodTypeBuilder.copyOf(bamboo ? WoodType.BAMBOO : WoodType.OAK)
                .build(Red_woods.id(name), blockSetType);
        this.strippedLog = ModBlocks.registerFamilyBlock("stripped_" + name + logSuffix, RotatedPillarBlock::new);
        this.log = ModBlocks.registerFamilyBlock(name + logSuffix, properties ->
                new StrippableLogBlock((RotatedPillarBlock) strippedLog, properties));
        if (bamboo) {
            this.strippedWood = null;
            this.wood = null;
            this.leaves = null;
        } else {
            this.strippedWood = ModBlocks.registerFamilyBlock("stripped_" + name + "_wood", RotatedPillarBlock::new);
            this.wood = ModBlocks.registerFamilyBlock(name + "_wood", properties ->
                    new StrippableLogBlock((RotatedPillarBlock) strippedWood, properties));
            this.leaves = ModBlocks.register(name + "_leaves", Blocks.OAK_LEAVES, properties ->
                    new LeavesBlock(Optional.empty(), properties), properties -> {}, false);
        }
        this.planks = ModBlocks.registerFamilyBlock(name + "_planks", Block::new);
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
        Block bookshelf = ModBookshelves.register(name, planks, slab).block();
        this.lectern = ModLecterns.register(name, planks, slab, bookshelf, false).block();
        this.beehive = ModBeehives.register(name, planks, false).block();
        this.boatType = bamboo
                ? ModEntities.<Raft>register(name + "_raft", WoodFamily.<Raft>boat((type, level) -> new Raft(type, level,
                        () -> BuiltInRegistries.ITEM.getValue(Red_woods.id(name + "_raft")))))
                : ModEntities.<Boat>register(name + "_boat", WoodFamily.<Boat>boat((type, level) -> new Boat(type, level,
                        () -> BuiltInRegistries.ITEM.getValue(Red_woods.id(name + "_boat")))));
        this.boatItem = ModBlocks.registerItem(name + "_" + vessel, properties -> new BoatItem(properties.stacksTo(1).spawns(boatType)));
        this.chestBoatType = bamboo
                ? ModEntities.<ChestRaft>register(name + "_chest_raft", WoodFamily.<ChestRaft>boat((type, level) -> new ChestRaft(type, level,
                        () -> BuiltInRegistries.ITEM.getValue(Red_woods.id(name + "_chest_raft")))))
                : ModEntities.<ChestBoat>register(name + "_chest_boat", WoodFamily.<ChestBoat>boat((type, level) -> new ChestBoat(type, level,
                        () -> BuiltInRegistries.ITEM.getValue(Red_woods.id(name + "_chest_boat")))));
        this.chestBoatItem = ModBlocks.registerItem(name + "_chest_" + vessel,
                properties -> new BoatItem(properties.stacksTo(1).spawns(chestBoatType)));
        this.chest = ModChests.register(name, planks, false).block();
        this.barrel = ModBarrels.register(name, planks, slab, false).block();
        this.craftingTable = ModCraftingTables.register(name, planks, false).block();
        FAMILIES.add(this);
    }

    public static List<WoodFamily> all() {
        return List.copyOf(FAMILIES);
    }

    public List<ItemLike> creativeTabItems() {
        List<ItemLike> items = new ArrayList<>(logBlocks());
        items.addAll(List.of(planks,
                stairs, slab, fence, fenceGate, door, trapdoor, pressurePlate, button,
                signItem, hangingSignItem, boatItem, chestBoatItem, chest, barrel, lectern, beehive, craftingTable));
        if (leaves != null) {
            items.add(4, leaves);
        }
        return items;
    }

    /** Log, stripped log and, unless bamboo, wood and stripped wood. */
    public List<Block> logBlocks() {
        return bamboo ? List.of(log, strippedLog) : List.of(log, strippedLog, wood, strippedWood);
    }

    public void registerBehaviors() {
        logBlocks().forEach(block -> ModBlocks.registerFlammable(block, 5, 5));
        if (leaves != null) {
            ModBlocks.registerFlammable(leaves, 30, 60);
        }
        for (Block block : List.of(planks, stairs, slab, fence, fenceGate, door, trapdoor,
                pressurePlate, button, standingSign, wallSign, ceilingHangingSign, wallHangingSign)) {
            ModBlocks.registerFlammable(block, 5, 20);
        }
    }

    private static <T extends AbstractBoat> EntityType.Builder<T> boat(EntityType.EntityFactory<T> factory) {
        return EntityType.Builder.of(factory, MobCategory.MISC).sized(1.375F, 0.5625F).clientTrackingRange(10);
    }
}
