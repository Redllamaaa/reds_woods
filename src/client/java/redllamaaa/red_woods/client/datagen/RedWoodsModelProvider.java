package redllamaaa.red_woods.client.datagen;

import java.util.HashMap;
import java.util.Map;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.BlockModelGenerators.BlockFamilyProvider;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import redllamaaa.red_woods.Red_woods;
import redllamaaa.red_woods.ModBlocks;
import redllamaaa.red_woods.ModChests;
import redllamaaa.red_woods.ModCraftingTables;
import redllamaaa.red_woods.ModWoods;
import redllamaaa.red_woods.ModBookshelves;
import redllamaaa.red_woods.WoodFamily;

public class RedWoodsModelProvider extends FabricModelProvider {
    public RedWoodsModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators gen) {
        Map<Block, BlockModelGenerators.BlockFamilyProvider> families = new HashMap<>();
        for (WoodFamily f : WoodFamily.all()) {
            // Planks + everything that reuses the planks texture
            BlockModelGenerators.BlockFamilyProvider family = gen.family(f.planks);
            families.put(f.planks, family);
            family
                    .fence(f.fence)
                    .fenceGate(f.fenceGate)
                    .button(f.button)
                    .pressurePlate(f.pressurePlate);

            // Logs: vertical + horizontal variants, and the all-bark "wood" block
            gen.woodProvider(f.log).logWithHorizontal(f.log).wood(f.wood);
            gen.woodProvider(f.strippedLog).logWithHorizontal(f.strippedLog).wood(f.strippedWood);
            gen.createTrivialBlock(f.leaves, TexturedModel.LEAVES);

            gen.createDoor(f.door);
            gen.createTrapdoor(f.trapdoor);
        }
        for (ModBookshelves.Variant bookshelf : ModBookshelves.all()) {
            var bookshelfModel = TexturedModel.createDefault(ignored -> TextureMapping.column(
                    TextureMapping.getBlockTexture(bookshelf.block()),
                    TextureMapping.getBlockTexture(bookshelf.planks())), ModelTemplates.CUBE_COLUMN);
            gen.createTrivialBlock(bookshelf.block(), bookshelfModel);
            gen.registerSimpleItemModel(bookshelf.chiseledBlock(),
                    Red_woods.id("block/" + bookshelf.name() + "_chiseled_bookshelf_inventory"));
        }
        gen.createTrivialBlock(ModWoods.WILLOW_LEAVES_SPECKLED, TexturedModel.LEAVES);
        gen.createShelf(ModWoods.WILLOW_SHELF, ModWoods.WILLOW.strippedLog);
        gen.createShelf(ModWoods.FEVER_SHELF, ModWoods.FEVER.strippedLog);
        gen.createShelf(ModWoods.DARK_OAK_PLANK_SHELF, Blocks.DARK_OAK_PLANKS);
        for (ModBlocks.StairSlabVariant variant : ModBlocks.stairSlabVariants()) {
            BlockModelGenerators.BlockFamilyProvider family = families.computeIfAbsent(variant.material(), gen::family);
            family
                    .stairs(variant.stairs())
                    .slab(variant.slab());
        }
        for (ModBlocks.WallVariant variant : ModBlocks.wallVariants()) {
            var texture = TextureMapping.getBlockTexture(variant.material());
            if (variant.material() == Blocks.SMOOTH_SANDSTONE) {
                texture = TextureMapping.getBlockTexture(Blocks.SANDSTONE, "_top");
            } else if (variant.material() == Blocks.SMOOTH_RED_SANDSTONE) {
                texture = TextureMapping.getBlockTexture(Blocks.RED_SANDSTONE, "_top");
            }
            gen.new BlockFamilyProvider(new TextureMapping()
                    .put(TextureSlot.WALL, texture))
                    .wall(variant.wall());
        }
        for (ModBlocks.StairVariant variant : ModBlocks.stairVariants()) {
            families.computeIfAbsent(variant.material(), gen::family).stairs(variant.stairs());
        }
        for (ModBlocks.FenceVariant variant : ModBlocks.fenceVariants()) {
            families.computeIfAbsent(variant.material(), gen::family).fence(variant.fence());
        }
        for (ModBlocks.ButtonVariant variant : ModBlocks.buttonVariants()) {
            families.computeIfAbsent(variant.material(), gen::family).button(variant.button());
        }
        for (ModBlocks.PressurePlateVariant variant : ModBlocks.pressurePlateVariants()) {
            families.computeIfAbsent(variant.material(), gen::family).pressurePlate(variant.pressurePlate());
        }
        for (ModChests.ChestVariant chest : ModChests.all()) {
            gen.createParticleOnlyBlock(chest.block(), chest.material());
            gen.registerSimpleItemModel(chest.block(),
                    Red_woods.id("block/" + chest.name() + "_chest_item"));
        }
        for (ModCraftingTables.CraftingTableVariant table : ModCraftingTables.all()) {
            gen.createCraftingTableLike(table.block(), table.material(), TextureMapping::craftingTable);
            gen.registerSimpleItemModel(table.block(), ModelLocationUtils.getModelLocation(table.block()));
        }
    }

    @Override
    public void generateItemModels(ItemModelGenerators gen) {
        // Block items are handled by the block helpers above.
        for (WoodFamily f : WoodFamily.all()) {
            gen.generateFlatItem(f.signItem, Red_woods.id("item/" + f.name + "_sign"), ModelTemplates.FLAT_ITEM);
            gen.generateFlatItem(f.hangingSignItem,
                    Red_woods.id("item/" + f.name + "_hanging_sign"), ModelTemplates.FLAT_ITEM);
            gen.generateFlatItem(f.boatItem,
                    Red_woods.id("item/" + f.name + "_boat"), ModelTemplates.FLAT_ITEM);
            gen.generateFlatItem(f.chestBoatItem,
                    Red_woods.id("item/" + f.name + "_chest_boat"), ModelTemplates.FLAT_ITEM);
        }
    }
}
