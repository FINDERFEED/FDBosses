package com.finderfeed.fdbosses.content.entities.netzach.stun_clock_o_ball;

import com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon.ClockWyvernRenderer;
import com.finderfeed.fdlib.systems.trails.FDTrailRenderer;
import com.finderfeed.fdlib.util.FDColor;
import com.finderfeed.fdlib.util.rendering.FDRenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

public class NetzachStunClockOBallRenderer extends EntityRenderer<NetzachStunClockOBall> {

    public NetzachStunClockOBallRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(NetzachStunClockOBall ball, float yaw, float pticks, PoseStack matrices, MultiBufferSource src, int light) {
        matrices.pushPose();

        matrices.translate(0, ball.getBbHeight() / 2,0);

        FDTrailRenderer.renderTrail(ball, ball.trail, src.getBuffer(RenderType.lightning()), matrices, 0.2f, 4, 20, pticks,
                new FDColor(1f, 1f, 0.55f, 1f),
                new FDColor(1f, 0.85f, 0.05f, 1f)
        );
        Vec3 movement = ball.getDeltaMovement();

        FDRenderUtil.applyMovementMatrixRotations(matrices, movement);
        float time = ball.tickCount + pticks;

        matrices.mulPose(Axis.YP.rotationDegrees(time * 15));
        ClockWyvernRenderer.renderClockOBall(matrices, src, 0.9f);

        matrices.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(NetzachStunClockOBall ball) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
