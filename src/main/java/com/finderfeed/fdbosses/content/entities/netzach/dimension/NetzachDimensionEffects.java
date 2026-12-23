package com.finderfeed.fdbosses.content.entities.netzach.dimension;

import com.finderfeed.fdbosses.FDBosses;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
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

    private static final ResourceLocation SKY_NX = FDBosses.location("textures/skyboxes/netzach/netzach_sky_nx.png");
    private static final ResourceLocation SKY_PX = FDBosses.location("textures/skyboxes/netzach/netzach_sky_px.png");
    private static final ResourceLocation SKY_NZ = FDBosses.location("textures/skyboxes/netzach/netzach_sky_nz.png");
    private static final ResourceLocation SKY_PZ = FDBosses.location("textures/skyboxes/netzach/netzach_sky_pz.png");
    private static final ResourceLocation SKY_NY = FDBosses.location("textures/skyboxes/netzach/netzach_sky_ny.png");
    private static final ResourceLocation SKY_PY = FDBosses.location("textures/skyboxes/netzach/netzach_sky_py.png");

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

        Matrix4f projection = this.skyProjection != null ? this.skyProjection : projectionMatrix;
        this.skyProjection = null;

        RenderSystem.depthMask(false);

        this.renderCube(modelViewMatrix, projection);

        RenderSystem.depthMask(true);

        return true;
    }

    private void renderCube(Matrix4f modelViewMatrix, Matrix4f projection) {
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.addVertex(-1, 1, 1).setUv(0, 0);
        builder.addVertex(-1, -1, 1).setUv(0, 1);
        builder.addVertex(-1, -1, -1).setUv(1, 1);
        builder.addVertex(-1, 1, -1).setUv(1, 0);
        this.drawFace(builder, SKY_NX, modelViewMatrix, projection);

        builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.addVertex(1, 1, -1).setUv(0, 0);
        builder.addVertex(1, -1, -1).setUv(0, 1);
        builder.addVertex(1, -1, 1).setUv(1, 1);
        builder.addVertex(1, 1, 1).setUv(1, 0);
        this.drawFace(builder, SKY_PX, modelViewMatrix, projection);

        builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.addVertex(-1, 1, -1).setUv(0, 0);
        builder.addVertex(-1, -1, -1).setUv(0, 1);
        builder.addVertex(1, -1, -1).setUv(1, 1);
        builder.addVertex(1, 1, -1).setUv(1, 0);
        this.drawFace(builder, SKY_NZ, modelViewMatrix, projection);

        builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.addVertex(1, 1, 1).setUv(0, 0);
        builder.addVertex(1, -1, 1).setUv(0, 1);
        builder.addVertex(-1, -1, 1).setUv(1, 1);
        builder.addVertex(-1, 1, 1).setUv(1, 0);
        this.drawFace(builder, SKY_PZ, modelViewMatrix, projection);

        builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.addVertex(-1, -1, -1).setUv(0, 0);
        builder.addVertex(-1, -1, 1).setUv(0, 1);
        builder.addVertex(1, -1, 1).setUv(1, 1);
        builder.addVertex(1, -1, -1).setUv(1, 0);
        this.drawFace(builder, SKY_NY, modelViewMatrix, projection);

        builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.addVertex(-1, 1, 1).setUv(0, 0);
        builder.addVertex(-1, 1, -1).setUv(0, 1);
        builder.addVertex(1, 1, -1).setUv(1, 1);
        builder.addVertex(1, 1, 1).setUv(1, 0);
        this.drawFace(builder, SKY_PY, modelViewMatrix, projection);
    }

    private void drawFace(BufferBuilder builder, ResourceLocation texture, Matrix4f modelViewMatrix, Matrix4f projection) {
        RenderSystem.setShaderTexture(0, texture);
        var shader = GameRenderer.getPositionTexShader();
        shader.setDefaultUniforms(VertexFormat.Mode.QUADS, modelViewMatrix, projection, Minecraft.getInstance().getWindow());
        shader.apply();
        BufferUploader.draw(builder.buildOrThrow());
        shader.clear();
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
