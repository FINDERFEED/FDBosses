package com.finderfeed.fdbosses.content.entities.netzach.giant_clock_arrow_attack;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.finderfeed.fdlib.util.rendering.FDEasings;
import com.finderfeed.fdlib.util.rendering.FDRenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

public class GiantClockArrowAttackRenderer extends EntityRenderer<GiantClockArrowAttack> {

    private static final ResourceLocation TEXTURE = FDBosses.location("textures/entities/netzach/clock_arrow.png");
    private static final ResourceLocation PREPARATION_TEXTURE = FDBosses.location("textures/entities/netzach/giant_clock_arrow_preparation.png");
    private static final float ATLAS_SIZE = 300;
    private static final int CLOCK_FADE_TICKS = 10;

    private static final float MODEL_TIP_Y = 2 / 16f;
    private static final float MODEL_TIP_Z = -320 / 16f;

    public GiantClockArrowAttackRenderer(EntityRendererProvider.Context context){
        super(context);
    }

    @Override
    public void render(GiantClockArrowAttack entity, float yaw, float partialTick, PoseStack matrices, MultiBufferSource buffers, int light){
        float attackAge = entity.tickCount + partialTick - entity.getPreparationTicks();
        float modelScale = entity.getRadius() / 3.5f;
        float launchDistance = entity.getLaunchDistance();
        float ticksSinceMidnight = attackAge + GiantClockArrowAttack.LAUNCH_EFFECT_LEAD_TICKS;

        if (entity.getPreparationTicks() > 0 && ticksSinceMidnight < CLOCK_FADE_TICKS){
            float progress = Math.min(1, (entity.tickCount + partialTick) / (entity.getPreparationTicks() - GiantClockArrowAttack.LAUNCH_EFFECT_LEAD_TICKS));
            float brightness = Math.min(1, (entity.tickCount + partialTick) / CLOCK_FADE_TICKS) *  (1 - Math.max(0, ticksSinceMidnight) / CLOCK_FADE_TICKS);
            this.renderPreparationClock(entity, matrices, buffers, launchDistance, FDEasings.easeOut(progress), brightness);
        }
        if (attackAge <= 0) return;

        float groundDepth = 3f;

        float fall = Mth.clamp(attackAge / GiantClockArrowAttack.FALL_TICKS, 0, 1);
        float fadeOut = Mth.clamp((attackAge - GiantClockArrowAttack.FALL_TICKS - GiantClockArrowAttack.STAY_TICKS) / GiantClockArrowAttack.FADE_OUT_TICKS, 0, 1);
        float offset = FDMathUtil.lerp(launchDistance, -groundDepth * modelScale, FDEasings.easeIn(fall));

        matrices.pushPose();
        FDRenderUtil.applyMovementMatrixRotations(matrices, entity.getAttackDirection());
        matrices.translate(0, offset, 0);
        matrices.mulPose(Axis.YP.rotationDegrees(entity.getRoll()));
        matrices.mulPose(Axis.XP.rotationDegrees(-90));

        matrices.scale(modelScale, modelScale, modelScale);
        matrices.translate(0, -MODEL_TIP_Y, -MODEL_TIP_Z);

        var model = GiantClockArrowAttack.getArrowModel();
        model.resetTransformations();
        model.render(matrices, buffers.getBuffer(RenderType.entityTranslucent(TEXTURE)), light,
                OverlayTexture.NO_OVERLAY, 1, 1, 1, fall * (1 - fadeOut));
        matrices.popPose();
    }

    private void renderPreparationClock(GiantClockArrowAttack entity, PoseStack matrices, MultiBufferSource buffers, float launchDistance, float progress, float brightness){
        VertexConsumer vertex = buffers.getBuffer(RenderType.eyes(PREPARATION_TEXTURE));
        float radius = entity.getRadius();
        float scale = radius / 116f;
        matrices.pushPose();
        var direction = entity.getAttackDirection();
        matrices.translate(direction.x * launchDistance, direction.y * launchDistance, direction.z * launchDistance);
        matrices.mulPose(this.entityRenderDispatcher.cameraOrientation());
        matrices.scale(scale, scale, scale);
        this.drawClockPart(matrices, vertex, 0, 0, 232, 232, 116, brightness);

        matrices.pushPose();
        matrices.mulPose(Axis.ZP.rotationDegrees(90 * (1 - progress)));
        this.drawClockPart(matrices, vertex, 232, 113, 20, 80, 72, brightness);
        matrices.popPose();

        matrices.mulPose(Axis.ZP.rotationDegrees(-1080 * progress));
        this.drawClockPart(matrices, vertex, 232, 0, 44, 114, 91, brightness);
        matrices.popPose();
    }

    private void drawClockPart(PoseStack matrices, VertexConsumer vertex, int u, int v, int width, int height, int pivotY, float brightness){
        var pose = matrices.last().pose();
        float right = width / 2f;
        float bottom = pivotY - height;
        float u0 = u / ATLAS_SIZE;
        float u1 = (u + width) / ATLAS_SIZE;
        float v0 = v / ATLAS_SIZE;
        float v1 = (v + height) / ATLAS_SIZE;
        vertex.addVertex(pose, -right, bottom, -0.1f).setColor(brightness, brightness * 0.72f, brightness * 0.28f, 1f).setUv(u0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);
        vertex.addVertex(pose, right, bottom, -0.1f).setColor(brightness, brightness * 0.72f, brightness * 0.28f, 1f).setUv(u1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);
        vertex.addVertex(pose, right, pivotY, -0.1f).setColor(brightness, brightness * 0.72f, brightness * 0.28f, 1f).setUv(u1, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);
        vertex.addVertex(pose, -right, pivotY, -0.1f).setColor(brightness, brightness * 0.72f, brightness * 0.28f, 1f).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);
    }

    @Override
    public ResourceLocation getTextureLocation(GiantClockArrowAttack entity){
        return TEXTURE;
    }
}
