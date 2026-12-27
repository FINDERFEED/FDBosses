package com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.wall_z;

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

public class TimedMovingWallZRenderer extends EntityRenderer<TimedMovingWallZ> {

    private final BlockRenderDispatcher renderer;

    public TimedMovingWallZRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.renderer = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(TimedMovingWallZ entity, float yaw, float partialTicks, PoseStack matrices, MultiBufferSource src, int light) {
        BlockState state = Blocks.DIRT.defaultBlockState();
        for (int z = 0; z < 3; z++){
            for (int y = 0; y < 4; y++){
                matrices.pushPose();
                matrices.translate(-0.5, y, z - 1.5);
                this.renderer.renderSingleBlock(state, matrices, src, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
                matrices.popPose();
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(TimedMovingWallZ entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
