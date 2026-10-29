package redllamaaa.red_woods.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Locale;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.object.chest.ChestModel;
import net.minecraft.client.renderer.MultiblockChestResources;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer.CrumblingOverlay;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner.NeighborCombineResult;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import redllamaaa.red_woods.Red_woods;
import redllamaaa.red_woods.block.VariantChestBlockEntity;

@Environment(EnvType.CLIENT)
public final class VariantChestRenderer
        implements BlockEntityRenderer<VariantChestBlockEntity, VariantChestRenderState> {
    private final SpriteGetter sprites;
    private final MultiblockChestResources<ChestModel> models;

    public VariantChestRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
        this.models = ChestRenderer.LAYERS.map(layer -> new ChestModel(context.bakeLayer(layer)));
    }

    @Override
    public VariantChestRenderState createRenderState() {
        return new VariantChestRenderState();
    }

    @Override
    public void extractRenderState(VariantChestBlockEntity blockEntity, VariantChestRenderState state,
                                  float partialTicks, Vec3 cameraPosition, CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        boolean hasLevel = blockEntity.getLevel() != null;
        BlockState blockState = hasLevel
                ? blockEntity.getBlockState()
                : Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);
        state.type = blockState.hasProperty(ChestBlock.TYPE)
                ? blockState.getValue(ChestBlock.TYPE) : ChestType.SINGLE;
        state.facing = blockState.getValue(ChestBlock.FACING);
        state.textureName = blockEntity.variantName();

        if (hasLevel && blockState.getBlock() instanceof ChestBlock chestBlock) {
            NeighborCombineResult<? extends ChestBlockEntity> combined = chestBlock.combine(
                    blockState, blockEntity.getLevel(), blockEntity.getBlockPos(), true);
            state.open = combined.apply(ChestBlock.opennessCombiner(blockEntity)).get(partialTicks);
            if (state.type != ChestType.SINGLE) {
                state.lightCoords = combined.apply(new net.minecraft.client.renderer.blockentity.BrightnessCombiner<>())
                        .applyAsInt(state.lightCoords);
            }
        }
    }

    @Override
    public void submit(VariantChestRenderState state, PoseStack poseStack,
                       SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.mulPose(ChestRenderer.modelTransformation(state.facing));
        float open = 1.0F - state.open;
        open = 1.0F - open * open * open;
        SpriteId texture = chestTexture(state.textureName, state.type);
        ChestModel model = models.select(state.type);
        collector.submitModel(model, open, poseStack, state.lightCoords,
                OverlayTexture.NO_OVERLAY, -1, texture, sprites, 0);
        if (state.breakProgress != null) {
            collector.order(1).submitCrumblingOverlay(model, open, poseStack,
                    texture.renderType(model.renderType()), state.lightCoords,
                    OverlayTexture.NO_OVERLAY, -1, state.breakProgress);
        }
        poseStack.popPose();
    }

    private static SpriteId chestTexture(String name, ChestType type) {
        String suffix = switch (type) {
            case LEFT -> "_chest_left";
            case RIGHT -> "_chest_right";
            default -> "_chest";
        };
        return new SpriteId(Sheets.CHEST_SHEET,
                Red_woods.id("entity/chest/" + name.toLowerCase(Locale.ROOT) + suffix));
    }
}
