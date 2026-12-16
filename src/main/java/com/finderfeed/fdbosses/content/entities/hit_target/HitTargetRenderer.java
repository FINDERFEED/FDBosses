package com.finderfeed.fdbosses.content.entities.hit_target;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.entity.renderer.FDFreeEntityRenderer;
import com.finderfeed.fdlib.util.rendering.renderers.QuadRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class HitTargetRenderer implements FDFreeEntityRenderer<HitTargetEntity> {

    private static final ResourceLocation HIT_MARK = FDBosses.location("textures/misc/hit_mark.png");

    @Override
    public void render(HitTargetEntity entity, float yaw, float partialTicks, PoseStack matrices, MultiBufferSource buffers, int light){
        float time = entity.tickCount + partialTicks;

        matrices.pushPose();

        matrices.translate(0, entity.getBbHeight() / 2, 0);

        matrices.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        matrices.mulPose(Axis.YP.rotationDegrees(180));

        matrices.mulPose(Axis.ZP.rotationDegrees(time * 4));

        float scale = 1 + 0.1f * Mth.sin(time * 0.3f);


        QuadRenderer.start(buffers.getBuffer(RenderType.eyes(HIT_MARK)))
                .pose(matrices)
                .verticalRendering()
                .color(1, 0.2f, 0.2f, 1)
                .size(0.65f * scale)
                .render();

        QuadRenderer.start(buffers.getBuffer(RenderType.entityTranslucent(HIT_MARK)))
                .pose(matrices)
                .verticalRendering()
                .color(1, 0.2f, 0.2f, 1)
                .size(0.6f * scale)
                .render();

        matrices.popPose();
    }
}
