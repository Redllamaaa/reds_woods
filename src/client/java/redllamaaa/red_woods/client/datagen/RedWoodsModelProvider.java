package redllamaaa.red_woods.client.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import redllamaaa.red_woods.WoodFamily;

public class RedWoodsModelProvider extends FabricModelProvider {
    public RedWoodsModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators gen) {
        for (WoodFamily f : WoodFamily.ALL) {
            // Planks + everything that reuses the planks texture
            gen.family(f.planks)
                    .stairs(f.stairs)
                    .slab(f.slab)
                    .fence(f.fence)
                    .fenceGate(f.fenceGate)
                    .button(f.button)
                    .pressurePlate(f.pressurePlate);

            // Logs: vertical + horizontal variants, and the all-bark "wood" block
            gen.woodProvider(f.log).logWithHorizontal(f.log).wood(f.wood);
            gen.woodProvider(f.strippedLog).logWithHorizontal(f.strippedLog).wood(f.strippedWood);

            gen.createDoor(f.door);
            gen.createTrapdoor(f.trapdoor);
        }
    }

    @Override
    public void generateItemModels(ItemModelGenerators gen) {
        // Block items are handled by the block helpers above.
        // If your door item shows a missing model in game, add a flat item model here
        // (look for generateFlatItem on ItemModelGenerators).
    }
}