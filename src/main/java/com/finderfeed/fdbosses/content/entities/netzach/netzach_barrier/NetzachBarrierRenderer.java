package com.finderfeed.fdbosses.content.entities.netzach.netzach_barrier;

import com.finderfeed.fdbosses.client.util.BossRenderTypes;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.finderfeed.fdlib.util.rendering.FDEasings;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.ImprovedNoise;
import org.joml.Matrix4f;

public class NetzachBarrierRenderer extends EntityRenderer<NetzachBarrier> {

    private static final ImprovedNoise NOISE = new ImprovedNoise(RandomSource.create(12345L));

    public NetzachBarrierRenderer(EntityRendererProvider.Context context){
        super(context);
    }

    @Override
    public void render(NetzachBarrier barrier, float yaw, float pticks, PoseStack matrices, MultiBufferSource buffers, int light){
        float time = barrier.tickCount + pticks;

        float growth = FDEasings.easeOut(Mth.clamp(time / 20f, 0f, 1f));

        float fade = Math.min(growth, Mth.clamp((barrier.getLifetime() - time) / 20f, 0f, 1f));
        float maxRadius = barrier.getRadius();

        float radialLength = FDMathUtil.FPI * 2 * maxRadius;
        float pieces = radialLength / 0.3f;
        float angleStep = FDMathUtil.FPI * 2 / pieces;

        VertexConsumer vertex = buffers.getBuffer(BossRenderTypes.LIGHTNING_NO_DEPTH_WRITE);

        matrices.pushPose();

        matrices.scale(growth, 1f, growth);

        Matrix4f pose = matrices.last().pose();

        this.renderWall(vertex, pose, maxRadius, angleStep, time, fade, 1f, 0.8f, 0.2f, 1f, 0.75f);
        this.renderWall(vertex, pose, maxRadius, angleStep, time, fade, 1f, 0.8f, 0.4f, 1f, 0.35f);
        this.renderFloor(vertex, pose, maxRadius, angleStep, time, fade, 1f, 0.8f, 0.2f, 1f, 0.75f);
        this.renderFloor(vertex, pose, maxRadius, angleStep, time, fade, 1f, 0.8f, 0.4f, 1f, 0.35f);

        matrices.popPose();
    }

    private void renderWall(VertexConsumer vertex, Matrix4f pose, float radius, float angleStep, float time, float fade, float r, float g, float b, float alphaModifier, float heightMod){

        double noiseTime = time * 0.06;
        float alpha = 0.5f * fade * alphaModifier;
        float x = radius;
        float z = 0;

        float coordinateScale = 1;

        float y = (4f + 3f * (float) NOISE.noise(x * coordinateScale, noiseTime, z * coordinateScale)) * fade * heightMod;

        for (float i = 0; i < FDMathUtil.FPI * 2; i += angleStep){

            float next = Math.min(FDMathUtil.FPI * 2, i + angleStep);
            float x1 = (float) Math.cos(next) * radius;
            float z1 = (float) Math.sin(next) * radius;
            float h1 = (4f + 3f * (float) NOISE.noise(x1 * coordinateScale, noiseTime, z1 * coordinateScale)) * fade * heightMod;

            vertex.addVertex(pose, x, 0, z).setColor(r, g, b, alpha);
            vertex.addVertex(pose, x1, 0, z1).setColor(r, g, b, alpha);
            vertex.addVertex(pose, x1, h1, z1).setColor(r, g, b, 0f);
            vertex.addVertex(pose, x, y, z).setColor(r, g, b, 0f);

            x = x1;
            z = z1;
            y = h1;

        }
    }

    private void renderFloor(VertexConsumer vertex, Matrix4f pose, float radius, float angleStep, float time, float fade, float r, float g, float b, float alphaModifier, float lengthMod){
        double noiseTime = time * 0.06;

        float alpha = 0.5f * fade * alphaModifier;

        float y = 0.01f;
        float x = radius;
        float z = 0;

        float inner = 1f - (0.4f + 0.3f * (float) NOISE.noise(x, noiseTime, z)) * lengthMod;

        for (float i = 0; i < FDMathUtil.FPI * 2; i += angleStep){
            float next = Math.min(FDMathUtil.FPI * 2, i + angleStep);
            float x1 = (float) Math.cos(next) * radius;
            float z1 = (float) Math.sin(next) * radius;
            float inner1 = 1f - (0.4f + 0.3f * (float) NOISE.noise(x1, noiseTime, z1)) * lengthMod;

            vertex.addVertex(pose, x, y, z).setColor(r, g, b, alpha);
            vertex.addVertex(pose, x1, y, z1).setColor(r, g, b, alpha);
            vertex.addVertex(pose, x1 * inner1, y, z1 * inner1).setColor(r, g, b, 0f);
            vertex.addVertex(pose, x * inner, y, z * inner).setColor(r, g, b, 0f);

            x = x1;
            z = z1;
            inner = inner1;
        }
    }

    @Override
    public ResourceLocation getTextureLocation(NetzachBarrier barrier){
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
