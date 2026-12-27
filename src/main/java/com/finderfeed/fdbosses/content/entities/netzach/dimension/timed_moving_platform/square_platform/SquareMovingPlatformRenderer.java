package com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.square_platform;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

public class SquareMovingPlatformRenderer extends EntityRenderer<SquareMovingPlatform> {

    private final BlockRenderDispatcher renderer;

    public SquareMovingPlatformRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.renderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(SquareMovingPlatform entity, float yaw, float partialTicks, PoseStack matrices, MultiBufferSource src, int light) {
        BlockState state = Blocks.DIRT.defaultBlockState();
        for (int x = 0; x < 3; x++){
            for (int z = 0; z < 3; z++){
                matrices.pushPose();
                matrices.translate(x - 1.5, 0, z - 1.5);
                this.renderer.renderSingleBlock(state, matrices, src, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
                matrices.popPose();
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(SquareMovingPlatform entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
