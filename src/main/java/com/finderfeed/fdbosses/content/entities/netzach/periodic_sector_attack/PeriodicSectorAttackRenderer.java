package com.finderfeed.fdbosses.content.entities.netzach.periodic_sector_attack;

import com.finderfeed.fdbosses.FDBosses;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public class PeriodicSectorAttackRenderer extends EntityRenderer<PeriodicSectorAttack> {

    private static final ResourceLocation TEXTURE = FDBosses.location("textures/entities/netzach/periodic_sector_attack.png");

    public PeriodicSectorAttackRenderer(EntityRendererProvider.Context context){
        super(context);
    }

    @Override
    public void render(PeriodicSectorAttack attack, float yaw, float pticks, PoseStack matrices, MultiBufferSource buffers, int light){
        int endTick = 7 * attack.interval;
        float alpha = Mth.clamp((endTick - attack.tickCount - pticks) / attack.interval, 0f, 1f);

        if (alpha <= 0) return;

        float radius = attack.getRadius();
        int repeats = attack.getSectorsPerSide();
        VertexConsumer vertex = buffers.getBuffer(RenderType.text(TEXTURE));
        Matrix4f pose = matrices.last().pose();

        vertex.addVertex(pose, -radius, 0.025f, -radius).setColor(1f,1f,1f,alpha).setUv(0, 0).setLight(LightTexture.FULL_BRIGHT);
        vertex.addVertex(pose, -radius, 0.025f, radius).setColor(1f,1f,1f,alpha).setUv(0, repeats).setLight(LightTexture.FULL_BRIGHT);
        vertex.addVertex(pose, radius, 0.025f, radius).setColor(1f,1f,1f,alpha).setUv(repeats, repeats).setLight(LightTexture.FULL_BRIGHT);
        vertex.addVertex(pose, radius, 0.025f, -radius).setColor(1f,1f,1f,alpha).setUv(repeats, 0).setLight(LightTexture.FULL_BRIGHT);

        int textAlpha = Math.round(alpha * 255);

        if (textAlpha < 4) return;
        int textColor = (textAlpha << 24) | 0xffa348;

        Font font = this.getFont();
        float scale = Math.min(1.6f, attack.getSectorSize() * 0.32f) / font.lineHeight;

        matrices.pushPose();

        matrices.translate(0, 0.04f, 0);
        matrices.mulPose(Axis.XP.rotationDegrees(-90));
        matrices.scale(scale, -scale, scale);


        for (int i = 0; i < attack.getSectorCount(); i++){
            String label = Integer.toString(attack.getSectorId(i));

            float x = attack.getSectorX(i) / scale;
            float z = attack.getSectorZ(i) / scale;

            if (i == attack.getWarningSector()){
                float time = attack.tickCount + pticks;
                x += (float) Math.sin(time * 2.7f) * 0.85f;
                z += (float) Math.sin(time * 3.9f) * 0.55f;
            }

            matrices.pushPose();
            matrices.translate(x, z, 0);
            matrices.mulPose(Axis.ZP.rotationDegrees(180));
            font.drawInBatch(label, -font.width(label) * 0.5f, -font.lineHeight * 0.5f, textColor, true, matrices.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            matrices.popPose();
        }

        matrices.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(PeriodicSectorAttack attack){
        return TEXTURE;
    }
}
