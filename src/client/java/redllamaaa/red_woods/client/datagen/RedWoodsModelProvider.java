package redllamaaa.red_woods.client.datagen;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.BlockModelGenerators.BlockFamilyProvider;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.core.Direction;
import net.minecraft.data.BlockFamily;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.Blocks;
import redllamaaa.red_woods.Red_woods;
import redllamaaa.red_woods.ModBlocks;
import redllamaaa.red_woods.ModChests;
import redllamaaa.red_woods.ModFlowers;
import redllamaaa.red_woods.ModCraftingTables;
import redllamaaa.red_woods.ModWoods;
import redllamaaa.red_woods.ModBeehives;
import redllamaaa.red_woods.ModBookshelves;
import redllamaaa.red_woods.ModEntities;
import redllamaaa.red_woods.ModFoods;
import redllamaaa.red_woods.ModPotteryPatterns;
import redllamaaa.red_woods.WoodFamily;

public class RedWoodsModelProvider extends FabricModelProvider {
    private static final TextureSlot CHEST = TextureSlot.create("chest");
    private static final ModelTemplate CHEST_ITEM = new ModelTemplate(
            Optional.of(Red_woods.id("block/variant_chest_item")), Optional.of("_item"), CHEST);
    private static final ModelTemplate CHISELED_BOOKSHELF = new ModelTemplate(
            Optional.of(Identifier.withDefaultNamespace("block/chiseled_bookshelf")), Optional.empty(),
            TextureSlot.TOP, TextureSlot.SIDE);
    private static final ModelTemplate CHISELED_BOOKSHELF_INVENTORY = new ModelTemplate(
            Optional.of(Identifier.withDefaultNamespace("block/chiseled_bookshelf_inventory")), Optional.of("_inventory"),
            TextureSlot.TOP, TextureSlot.SIDE, TextureSlot.FRONT);
    /** Book slot templates in {@link ChiseledBookShelfBlock#SLOT_OCCUPIED_PROPERTIES} order. */
    private static final List<ModelTemplate> BOOK_SLOTS = List.of(
            ModelTemplates.CHISELED_BOOKSHELF_SLOT_TOP_LEFT, ModelTemplates.CHISELED_BOOKSHELF_SLOT_TOP_MID,
            ModelTemplates.CHISELED_BOOKSHELF_SLOT_TOP_RIGHT, ModelTemplates.CHISELED_BOOKSHELF_SLOT_BOTTOM_LEFT,
            ModelTemplates.CHISELED_BOOKSHELF_SLOT_BOTTOM_MID, ModelTemplates.CHISELED_BOOKSHELF_SLOT_BOTTOM_RIGHT);
    private static final List<String> BOOK_SLOT_NAMES =
            List.of("top_left", "top_mid", "top_right", "bottom_left", "bottom_mid", "bottom_right");

    public RedWoodsModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators gen) {
        Map<Block, BlockModelGenerators.BlockFamilyProvider> families = new HashMap<>();
        for (WoodFamily f : WoodFamily.all()) {
            // Planks + everything that reuses the planks texture
            BlockModelGenerators.BlockFamilyProvider family = gen.family(f.planks)
                    .generateFor(new BlockFamily.Builder(f.planks).sign(f.standingSign, f.wallSign).getFamily());
            families.put(f.planks, family);
            // Hanging signs take their particle from the stripped log, so they get a family of their own.
            family.generateFor(new BlockFamily.Builder(f.strippedLog)
                    .customHangingSign(f.ceilingHangingSign, f.wallHangingSign).getFamily());
            family
                    .fence(f.fence)
                    .fenceGate(f.fenceGate)
                    .button(f.button)
                    .pressurePlate(f.pressurePlate);

            // Logs: vertical + horizontal variants, and the all-bark "wood" block
            if (f.bamboo) {
                gen.woodProvider(f.log).logWithHorizontal(f.log);
                gen.woodProvider(f.strippedLog).logWithHorizontal(f.strippedLog);
            } else {
                gen.woodProvider(f.log).logWithHorizontal(f.log).wood(f.wood);
                gen.woodProvider(f.strippedLog).logWithHorizontal(f.strippedLog).wood(f.strippedWood);
                gen.createTrivialBlock(f.leaves, TexturedModel.LEAVES);
            }

            gen.createDoor(f.door);
            gen.createTrapdoor(f.trapdoor);
        }
        for (ModBookshelves.Variant bookshelf : ModBookshelves.all()) {
            var bookshelfModel = TexturedModel.createDefault(ignored -> TextureMapping.column(
                    TextureMapping.getBlockTexture(bookshelf.block()),
                    TextureMapping.getBlockTexture(bookshelf.planks())), ModelTemplates.CUBE_COLUMN);
            gen.createTrivialBlock(bookshelf.block(), bookshelfModel);
            createChiseledBookshelf(gen, bookshelf.chiseledBlock());
        }
        gen.createTrivialBlock(ModWoods.WILLOW_LEAVES_SPECKLED, TexturedModel.LEAVES);
        for (ModBlocks.PureLeaves leaves : ModBlocks.pureLeaves()) {
            // Own model on the vanilla texture: leaf resource packs may replace or break the vanilla block model.
            Identifier model = ModelTemplates.LEAVES.create(leaves.block(), TextureMapping.cube(leaves.source()), gen.modelOutput);
            gen.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(leaves.block(), BlockModelGenerators.plainVariant(model)));
            gen.registerSimpleTintedItemModel(leaves.block(), model, ItemModelUtils.constantTint(leaves.color()));
        }
        for (Block plant : List.of(ModWoods.WILLOW_SAPLING, ModWoods.FEVER_SAPLING, ModWoods.PINK_JACARANDA_SAPLING, ModWoods.BLUE_TIMBER_PINE_SAPLING, ModWoods.PALO_VERDE_SAPLING, ModWoods.WISTERIA_SAPLING, ModBlocks.SHORT_YELLOW_GRASS,
                ModBlocks.TALL_YELLOW_GRASS, ModBlocks.YELLOW_BUSH)) {
            gen.createCrossBlockWithDefaultItem(plant, BlockModelGenerators.PlantType.NOT_TINTED);
        }
        for (Block bundle : ModFlowers.BUNDLES) {
            gen.createCrossBlockWithDefaultItem(bundle, BlockModelGenerators.PlantType.NOT_TINTED);
        }
        gen.createTrivialCube(ModBlocks.HEALING_SULFUR);
        gen.createGrowingPlant(ModWoods.WISTERIA_VINES, ModWoods.WISTERIA_VINES_PLANT, BlockModelGenerators.PlantType.NOT_TINTED);
        gen.createHangingMoss(ModBlocks.HANGING_MOSS);
        gen.createHangingMoss(ModBlocks.HANGING_PEAT_MOSS);
        gen.createFullAndCarpetBlocks(ModBlocks.ORANGE_MOSS, ModBlocks.ORANGE_MOSS_CARPET);
        gen.createShelf(ModWoods.WILLOW_SHELF, ModWoods.WILLOW.strippedLog);
        gen.createShelf(ModWoods.FEVER_SHELF, ModWoods.FEVER.strippedLog);
        gen.createShelf(ModWoods.BLACK_BAMBOO_SHELF, ModWoods.BLACK_BAMBOO.strippedLog);
        gen.createShelf(ModWoods.PINK_JACARANDA_SHELF, ModWoods.PINK_JACARANDA.strippedLog);
        gen.createShelf(ModWoods.BLUE_TIMBER_PINE_SHELF, ModWoods.BLUE_TIMBER_PINE.strippedLog);
        gen.createShelf(ModWoods.PALO_VERDE_SHELF, ModWoods.PALO_VERDE.strippedLog);
        gen.createShelf(ModWoods.WISTERIA_SHELF, ModWoods.WISTERIA.strippedLog);
        gen.createShelf(ModWoods.DARK_OAK_PLANK_SHELF, Blocks.DARK_OAK_PLANKS);
        // Basalt blocks have no plain texture: basalt -> top, polished basalt -> side (smooth_basalt exists).
        for (var e : Map.of(Blocks.BASALT, "_top", Blocks.POLISHED_BASALT, "_side").entrySet()) {
            var tex = TextureMapping.getBlockTexture(e.getKey(), e.getValue());
            var mapping = new TextureMapping().put(TextureSlot.ALL, tex).put(TextureSlot.TOP, tex)
                    .put(TextureSlot.BOTTOM, tex).put(TextureSlot.SIDE, tex).put(TextureSlot.WALL, tex);
            families.put(e.getKey(), gen.new BlockFamilyProvider(mapping).fullBlock(e.getKey(), ModelTemplates.CUBE_ALL));
        }
        for (ModBlocks.StairSlabVariant variant : ModBlocks.stairSlabVariants()) {
            BlockModelGenerators.BlockFamilyProvider family = families.computeIfAbsent(variant.material(), gen::family);
            family.stairs(variant.stairs());
            if (!(variant.slab() instanceof redllamaaa.red_woods.block.AxisSlabBlock)) {
                family.slab(variant.slab()); // axis slabs have hand-written models (tools/gen_basalt_axis.py)
            }
        }
        for (ModBlocks.Variant variant : ModBlocks.wallVariants()) {
            var texture = TextureMapping.getBlockTexture(variant.material());
            if (variant.material() == Blocks.SMOOTH_SANDSTONE) {
                texture = TextureMapping.getBlockTexture(Blocks.SANDSTONE, "_top");
            } else if (variant.material() == Blocks.SMOOTH_RED_SANDSTONE) {
                texture = TextureMapping.getBlockTexture(Blocks.RED_SANDSTONE, "_top");
            } else if (variant.material() == Blocks.BASALT) {
                texture = TextureMapping.getBlockTexture(Blocks.BASALT, "_top");
            } else if (variant.material() == Blocks.POLISHED_BASALT) {
                texture = TextureMapping.getBlockTexture(Blocks.POLISHED_BASALT, "_side");
            }
            gen.new BlockFamilyProvider(new TextureMapping()
                    .put(TextureSlot.WALL, texture))
                    .wall(variant.block());
        }
        for (ModBlocks.Variant variant : ModBlocks.stairVariants()) {
            families.computeIfAbsent(variant.material(), gen::family).stairs(variant.block());
        }
        for (ModBlocks.Variant variant : ModBlocks.fenceVariants()) {
            families.computeIfAbsent(variant.material(), gen::family).fence(variant.block());
        }
        for (ModBlocks.Variant variant : ModBlocks.buttonVariants()) {
            families.computeIfAbsent(variant.material(), gen::family).button(variant.block());
        }
        for (ModBlocks.Variant variant : ModBlocks.pressurePlateVariants()) {
            families.computeIfAbsent(variant.material(), gen::family).pressurePlate(variant.block());
        }
        for (ModChests.ChestVariant chest : ModChests.all()) {
            gen.createParticleOnlyBlock(chest.block(), chest.material());
            gen.registerSimpleItemModel(chest.block(), CHEST_ITEM.create(chest.block(),
                    new TextureMapping().put(CHEST, TextureMapping.getBlockTexture(chest.block())), gen.modelOutput));
        }
        for (ModBeehives.Variant beehive : ModBeehives.all()) {
            gen.createBeeNest(beehive.block(), block -> new TextureMapping()
                    .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_end"))
                    .put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(block, "_end"))
                    .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side"))
                    .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_front")));
        }
        for (ModCraftingTables.CraftingTableVariant table : ModCraftingTables.all()) {
            gen.createCraftingTableLike(table.block(), table.material(), TextureMapping::craftingTable);
            gen.registerSimpleItemModel(table.block(), ModelLocationUtils.getModelLocation(table.block()));
        }
    }

    @Override
    public void generateItemModels(ItemModelGenerators gen) {
        // Block items are handled by the block helpers above.
        for (var item : List.of(ModFoods.RAW_BIRD, ModFoods.COOKED_BIRD, ModEntities.CROW_FEATHER, ModEntities.CROW_EGG, ModEntities.DUCK_SPAWN_EGG, ModEntities.CROW_SPAWN_EGG, ModEntities.PIGEON_SPAWN_EGG, ModEntities.MINIHEAD_TRADER_SPAWN_EGG)) {
            gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
        }
        for (var pattern : ModPotteryPatterns.all()) {
            gen.generateFlatItem(pattern.sherd(), ModelTemplates.FLAT_ITEM);
        }
        gen.generateFlatItem(ModWoods.WISTERIA_VINES.asItem(), Red_woods.id("block/wisteria_vines"), ModelTemplates.FLAT_ITEM);
        for (WoodFamily f : WoodFamily.all()) {
            String vessel = f.bamboo ? "_raft" : "_boat";
            gen.generateFlatItem(f.boatItem,
                    Red_woods.id("item/" + f.name + vessel), ModelTemplates.FLAT_ITEM);
            gen.generateFlatItem(f.chestBoatItem,
                    Red_woods.id("item/" + f.name + "_chest" + vessel), ModelTemplates.FLAT_ITEM);
        }
    }

    /** Vanilla's chiseled bookshelf layout, retextured with this block's own {@code _top/_side/_occupied/_empty}. */
    private static void createChiseledBookshelf(BlockModelGenerators gen, Block block) {
        TextureMapping textures = new TextureMapping()
                .put(TextureSlot.TOP, TextureMapping.getBlockTexture(block, "_top"))
                .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(block, "_side"))
                .put(TextureSlot.FRONT, TextureMapping.getBlockTexture(block, "_empty"));
        var body = BlockModelGenerators.plainVariant(CHISELED_BOOKSHELF.create(block, textures, gen.modelOutput));
        gen.registerSimpleItemModel(block, CHISELED_BOOKSHELF_INVENTORY.create(block, textures, gen.modelOutput));
        Map<String, Identifier> slotModels = new HashMap<>();
        for (int i = 0; i < BOOK_SLOTS.size(); i++) {
            for (String state : List.of("_occupied", "_empty")) {
                String suffix = state + "_slot_" + BOOK_SLOT_NAMES.get(i);
                slotModels.put(suffix, BOOK_SLOTS.get(i).create(ModelLocationUtils.getModelLocation(block, suffix),
                        new TextureMapping().put(TextureSlot.TEXTURE, TextureMapping.getBlockTexture(block, state)),
                        gen.modelOutput));
            }
        }
        MultiPartGenerator multipart = MultiPartGenerator.multiPart(block);
        Map<Direction, VariantMutator> rotations = Map.of(Direction.NORTH, v -> v, Direction.EAST, BlockModelGenerators.Y_ROT_90,
                Direction.SOUTH, BlockModelGenerators.Y_ROT_180, Direction.WEST, BlockModelGenerators.Y_ROT_270);
        for (Direction facing : List.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST)) {
            VariantMutator rotation = rotations.get(facing);
            multipart.with(BlockModelGenerators.condition().term(ChiseledBookShelfBlock.FACING, facing),
                    body.with(BlockModelGenerators.UV_LOCK).with(rotation));
            for (int i = 0; i < BOOK_SLOTS.size(); i++) {
                for (boolean occupied : List.of(true, false)) {
                    Identifier model = slotModels.get((occupied ? "_occupied" : "_empty") + "_slot_" + BOOK_SLOT_NAMES.get(i));
                    multipart.with(BlockModelGenerators.and(
                                    BlockModelGenerators.condition().term(ChiseledBookShelfBlock.FACING, facing),
                                    BlockModelGenerators.condition().term(ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.get(i), occupied)),
                            BlockModelGenerators.plainVariant(model).with(rotation));
                }
            }
        }
        gen.blockStateOutput.accept(multipart);
    }
}
