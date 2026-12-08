package com.finderfeed.fdbosses.content.entities.netzach.giant_clock_arrow_attack;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.finderfeed.fdlib.util.rendering.FDEasings;
import com.finderfeed.fdlib.util.rendering.FDRenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class GiantClockArrowAttackRenderer extends EntityRenderer<GiantClockArrowAttack> {

    private static final ResourceLocation TEXTURE = FDBosses.location("textures/entities/netzach/clock_arrow.png");

    private static final float MODEL_LENGTH = 360 / 16f;
    private static final float TIP_OFFSET = 320 / 16f;

    public GiantClockArrowAttackRenderer(EntityRendererProvider.Context context){
        super(context);
    }

    @Override
    public void render(GiantClockArrowAttack entity, float yaw, float partialTick, PoseStack matrices, MultiBufferSource buffers, int light){
        float attackAge = entity.tickCount + partialTick - entity.getPreparationTicks();
        if (attackAge <= 0) return;

        float groundDepth = 3f;

        float fall = Mth.clamp(attackAge / GiantClockArrowAttack.FALL_TICKS, 0, 1);
        float fadeOut = Mth.clamp((attackAge - GiantClockArrowAttack.FALL_TICKS - GiantClockArrowAttack.STAY_TICKS) / GiantClockArrowAttack.FADE_OUT_TICKS, 0, 1);
        float offset = FDMathUtil.lerp(MODEL_LENGTH, -groundDepth, FDEasings.easeIn(fall));

        matrices.pushPose();
        FDRenderUtil.applyMovementMatrixRotations(matrices, entity.getAttackDirection());
        matrices.translate(0, TIP_OFFSET + offset, 0);
        matrices.mulPose(Axis.YP.rotationDegrees(entity.getRoll()));
        matrices.mulPose(Axis.XP.rotationDegrees(-90));

        var model = GiantClockArrowAttack.getArrowModel();
        model.resetTransformations();
        model.render(matrices, buffers.getBuffer(RenderType.entityTranslucent(TEXTURE)), light,
                OverlayTexture.NO_OVERLAY, 1, 1, 1, fall * (1 - fadeOut));
        matrices.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(GiantClockArrowAttack entity){
        return TEXTURE;
    }
}
