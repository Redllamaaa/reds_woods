package redllamaaa.red_woods;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.core.Registry;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import java.util.function.Function;

/** Registers the blocks and items that make up one wood type. */
public final class WoodFamily {
    public static final List<WoodFamily> ALL = new ArrayList<>();

    public final String name;
    public final Block log;
    public final Block strippedLog;
    public final Block wood;
    public final Block strippedWood;
    public final Block planks;
    public final Block stairs;
    public final Block slab;
    public final Block fence;
    public final Block fenceGate;
    public final Block door;
    public final Block trapdoor;
    public final Block pressurePlate;
    public final Block button;

    private WoodFamily(String name) {
        this.name = name;
        this.log = registerBlock(name + "_log", RotatedPillarBlock::new);
        this.strippedLog = registerBlock("stripped_" + name + "_log", RotatedPillarBlock::new);
        this.wood = registerBlock(name + "_wood", RotatedPillarBlock::new);
        this.strippedWood = registerBlock("stripped_" + name + "_wood", RotatedPillarBlock::new);
        this.planks = registerBlock(name + "_planks", properties -> new Block(properties));
        this.stairs = registerBlock(name + "_stairs", properties -> new StairBlock(planks.defaultBlockState(), properties));
        this.slab = registerBlock(name + "_slab", SlabBlock::new);
        this.fence = registerBlock(name + "_fence", FenceBlock::new);
        this.fenceGate = registerBlock(name + "_fence_gate", properties -> new FenceGateBlock(WoodType.OAK, properties));
        this.door = registerBlock(name + "_door", properties -> new DoorBlock(BlockSetType.OAK, properties));
        this.trapdoor = registerBlock(name + "_trapdoor", properties -> new TrapDoorBlock(BlockSetType.OAK, properties));
        this.pressurePlate = registerBlock(name + "_pressure_plate", properties ->
                new PressurePlateBlock(BlockSetType.OAK, properties));
        this.button = registerBlock(name + "_button", properties -> new ButtonBlock(BlockSetType.OAK, 30, properties));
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
        registry.add(planks, 5, 20);
        registry.add(stairs, 5, 20);
        registry.add(slab, 5, 20);
        registry.add(fence, 5, 20);
        registry.add(fenceGate, 5, 20);
        registry.add(door, 5, 20);
        registry.add(trapdoor, 5, 20);
        registry.add(pressurePlate, 5, 20);
        registry.add(button, 5, 20);
    }

    private static Block registerBlock(String path, Function<BlockBehaviour.Properties, Block> factory) {
        Identifier id = Red_woods.id(path);
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
        BlockBehaviour.Properties properties = BlockBehaviour.Properties.of().strength(2.0F).setId(blockKey);
        Block block = factory.apply(properties);
        Registry.register(BuiltInRegistries.BLOCK, id, block);

        Identifier itemId = Red_woods.id(path);
        Item item = new BlockItem(block, new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, itemId)));
        Registry.register(BuiltInRegistries.ITEM, itemId, item);
        return block;
    }
}
