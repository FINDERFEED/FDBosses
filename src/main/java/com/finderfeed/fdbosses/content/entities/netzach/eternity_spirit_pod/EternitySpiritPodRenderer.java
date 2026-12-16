package com.finderfeed.fdbosses.content.entities.netzach.eternity_spirit_pod;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdbosses.init.BossAnims;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.entity.renderer.FDFreeEntityRenderer;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class EternitySpiritPodRenderer implements FDFreeEntityRenderer<NetzachEternitySpiritPod> {

    private static final ResourceLocation CHAIN = FDBosses.location("textures/particle/netzach/netzach_eternity_spirit_chain.png");
    private static final float GRAB_TICKS = 5;
    private static final float LINK_HEIGHT = 7 / 16f;

    @Override
    public void render(NetzachEternitySpiritPod pod, float yaw, float partialTicks, PoseStack matrices, MultiBufferSource buffers, int light){
        var ticker = pod.getAnimationSystem().getTicker(NetzachEternitySpiritPod.MAIN);
        var animation = ticker == null ? null : ticker.getAnimation();

        float joint = NetzachEternitySpiritPod.CHAIN_JOINT_HEIGHT;
        float bottom = joint;

        float offsetX = 0;
        float offsetZ = 0;

        if (animation == BossAnims.NETZACH_ETERNITY_SPIRIT_OPEN_CHAINED.get() || animation == BossAnims.NETZACH_ETERNITY_SPIRIT_IDLE_CHAINED.get()){
            Matrix4f podTransform = pod.getModelPartTransformation(pod, "pod", NetzachEternitySpiritPod.getAnimatedModel(), partialTicks);
            Vector3f pivot = podTransform.transformPosition(new Vector3f(0, 0, 0));

            float grab = 1;
            if (animation == BossAnims.NETZACH_ETERNITY_SPIRIT_OPEN_CHAINED.get()){
                grab = Math.min(1, ticker.getTime(partialTicks) / GRAB_TICKS);
                joint = FDMathUtil.lerp(joint, Math.min(joint, pivot.y + 3), grab);
            }

            bottom = FDMathUtil.lerp(joint, pivot.y, grab);
            offsetX = pivot.x * grab;
            offsetZ = pivot.z * grab;

        }

        VertexConsumer vertex = buffers.getBuffer(RenderType.entityCutoutNoCull(CHAIN));
        Matrix4f pose = matrices.last().pose();

        this.renderChain(vertex, pose, 0, joint, 0, NetzachEternitySpiritPod.CHAIN_TOP, joint, light);

        if (bottom < joint){
            this.renderChain(vertex, pose, offsetX, bottom, offsetZ, joint, joint, light);
        }

    }

    private void renderChain(VertexConsumer vertex, Matrix4f pose, float x, float bottom, float z, float top, float joint, int light){
        float v1 = (joint - bottom) / LINK_HEIGHT;
        float v2 = (joint - top) / LINK_HEIGHT;

        vertex.addVertex(pose, x - 0.125f, bottom, z).setColor(1f, 1f, 1f, 1f).setUv(0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
        vertex.addVertex(pose, x + 0.125f, bottom, z).setColor(1f, 1f, 1f, 1f).setUv(1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
        vertex.addVertex(pose, 0.125f, top, 0).setColor(1f, 1f, 1f, 1f).setUv(1, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);
        vertex.addVertex(pose, -0.125f, top, 0).setColor(1f, 1f, 1f, 1f).setUv(0, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(0, 0, 1);

        vertex.addVertex(pose, x, bottom, z - 0.125f).setColor(1f, 1f, 1f, 1f).setUv(0, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(-1, 0, 0);
        vertex.addVertex(pose, x, bottom, z + 0.125f).setColor(1f, 1f, 1f, 1f).setUv(1, v1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(-1, 0, 0);
        vertex.addVertex(pose, 0, top, 0.125f).setColor(1f, 1f, 1f, 1f).setUv(1, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(-1, 0, 0);
        vertex.addVertex(pose, 0, top, -0.125f).setColor(1f, 1f, 1f, 1f).setUv(0, v2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(-1, 0, 0);

    }

}
