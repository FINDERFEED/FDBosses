package com.finderfeed.fdbosses.content.entities.netzach.dimension;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdbosses.init.BossCoreShaders;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;

import javax.annotation.Nullable;

@EventBusSubscriber(modid = FDBosses.MOD_ID, value = Dist.CLIENT)
public class NetzachDimensionEffects extends DimensionSpecialEffects {

    @Nullable
    private Matrix4f skyProjection;

    public NetzachDimensionEffects() {
        super(Float.NaN, false, SkyType.NONE, true, false);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void computeFov(ViewportEvent.ComputeFov event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (event.usedConfiguredFov() && level != null && level.effects() instanceof NetzachDimensionEffects effects) {
            effects.skyProjection = event.getRenderer().getProjectionMatrix(event.getFOV());
        }
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f modelViewMatrix, Camera camera, Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog) {

        Matrix4f previousProjection = RenderSystem.getProjectionMatrix();
        VertexSorting previousSorting = RenderSystem.getVertexSorting();



        Matrix4f projection = this.skyProjection != null ? this.skyProjection : projectionMatrix;
        this.skyProjection = null;

        RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
        RenderSystem.depthMask(false);

        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);

        this.renderCube(builder, 1.0F);

        var shader = BossCoreShaders.NETZACH_SKY;
        shader.setDefaultUniforms(VertexFormat.Mode.QUADS, modelViewMatrix, projection, Minecraft.getInstance().getWindow());
        shader.apply();
        BufferUploader.draw(builder.buildOrThrow());
        shader.clear();

        RenderSystem.depthMask(true);
        RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
        return true;
    }

    private void renderCube(VertexConsumer vertex, float half) {
        vertex.addVertex(-half, -half, half);
        vertex.addVertex(-half, -half, -half);
        vertex.addVertex(-half, half, -half);
        vertex.addVertex(-half, half, half);

        vertex.addVertex(half, -half, -half);
        vertex.addVertex(half, -half, half);
        vertex.addVertex(half, half, half);
        vertex.addVertex(half, half, -half);

        vertex.addVertex(-half, half, -half);
        vertex.addVertex(-half, -half, -half);
        vertex.addVertex(half, -half, -half);
        vertex.addVertex(half, half, -half);

        vertex.addVertex(-half, -half, half);
        vertex.addVertex(-half, half, half);
        vertex.addVertex(half, half, half);
        vertex.addVertex(half, -half, half);

        vertex.addVertex(half, -half, -half);
        vertex.addVertex(-half, -half, -half);
        vertex.addVertex(-half, -half, half);
        vertex.addVertex(half, -half, half);

        vertex.addVertex(-half, half, -half);
        vertex.addVertex(half, half, -half);
        vertex.addVertex(half, half, half);
        vertex.addVertex(-half, half, half);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 p_108894_, float p_108895_) {
        return p_108894_.scale(0.15F);
    }

    @Override
    public boolean isFoggyAt(int p_108891_, int p_108892_) {
        return false;
    }

    @Nullable
    @Override
    public float[] getSunriseColor(float p_108888_, float p_108889_) {
        return null;
    }
}
