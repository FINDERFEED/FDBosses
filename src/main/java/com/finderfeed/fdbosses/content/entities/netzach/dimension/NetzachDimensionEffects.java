package com.finderfeed.fdbosses.content.entities.netzach.dimension;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdbosses.init.BossCoreShaders;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.finderfeed.fdlib.util.rendering.FDRenderUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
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
    private static final ResourceLocation SKY_GEAR = FDBosses.location("textures/skyboxes/netzach/netzach_sky_gear.png");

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
        if (Minecraft.getInstance().level == null) return true;
        
        Matrix4f projection = this.skyProjection != null ? this.skyProjection : projectionMatrix;
        this.skyProjection = null;

        RenderSystem.depthMask(false);
        RenderSystem.defaultBlendFunc();
        
        Vec3 clockDir = new Vec3(-1,0,0);

        var mc = Minecraft.getInstance();
        float time = mc.level.getGameTime() + partialTick;
        this.renderSkybox(clockDir, time, modelViewMatrix, projection);
        this.renderClock(clockDir, time, modelViewMatrix, projection, partialTick);
        
        RenderSystem.depthMask(true);

        return true;
    }

    private void renderClock(Vec3 clockDir, float time, Matrix4f modelViewMatrix, Matrix4f projection, float pticks){
        var shader = GameRenderer.getPositionTexColorShader();

        float texSize = 300;

        FDRenderUtil.bindTexture(SKY_GEAR);
        shader.setDefaultUniforms(VertexFormat.Mode.QUADS, modelViewMatrix, projection, Minecraft.getInstance().getWindow());
        shader.apply();
        var vertex = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);


        float hour = time;
        float minute = hour * 12;

        PoseStack matrices = new PoseStack();
        matrices.pushPose();

        float clockDistance = 0.9f;

        FDRenderUtil.applyMovementMatrixRotations(matrices, clockDir.reverse());

        Matrix4f mat = matrices.last().pose();


        float circleSizeX = 80;
        float circleSizeY = 48;
        float circleSizeXP = 80 / texSize;
        float circleSizeYP = 48 / texSize;

        float circlePosX = 0;
        float circlePosY = 233;

        float circlePosXP = circlePosX / texSize;
        float circlePosYP = circlePosY / texSize;

        float circleRenderedSizeX = 0.21f;
        float circleRenderedSizeY = circleRenderedSizeX * (circleSizeY / circleSizeX);

        int count = 28;
        float angle = FDMathUtil.FPI * 2 / count;
        for (int i = 0; i < count; i++){
            matrices.pushPose();

            matrices.mulPose(Axis.ZP.rotation(i * angle));
            matrices.translate(0,-clockDistance - 0.01f, 0);

            mat = matrices.last().pose();

            vertex.addVertex(mat, -circleRenderedSizeX / 2, 0, -circleRenderedSizeY / 2).setUv(circlePosXP, circlePosYP).setColor(1f,1f,1f,1f);
            vertex.addVertex(mat, -circleRenderedSizeX / 2, 0, circleRenderedSizeY / 2).setUv(circlePosXP, circlePosYP + circleSizeYP).setColor(1f,1f,1f,1f);
            vertex.addVertex(mat, circleRenderedSizeX / 2, 0, circleRenderedSizeY / 2).setUv(circlePosXP + circleSizeXP, circlePosYP + circleSizeYP).setColor(1f,1f,1f,1f);
            vertex.addVertex(mat, circleRenderedSizeX / 2, 0, -circleRenderedSizeY / 2).setUv(circlePosXP + circleSizeXP, circlePosYP).setColor(1f,1f,1f,1f);

            matrices.popPose();
        }



        matrices.translate(0, -clockDistance, 0);
        


        float clockSize = 0.35f;

        float clockXTexSize = 232;

        mat = matrices.last().pose();

        float clockP = clockXTexSize / texSize;
        vertex.addVertex(mat, -clockSize,0,-clockSize).setUv(0, 0).setColor(1f,1f,1f,1f);
        vertex.addVertex(mat, -clockSize,0,clockSize).setUv(0, clockP).setColor(1f,1f,1f,1f);
        vertex.addVertex(mat, clockSize,0,clockSize).setUv(clockP, clockP).setColor(1f,1f,1f,1f);
        vertex.addVertex(mat, clockSize,0,-clockSize).setUv(clockP, 0).setColor(1f,1f,1f,1f);

        matrices.pushPose();

        float hourHandPosX = 232;
        float hourHandPosY = 114;
        float hourHandSizeX = 20;
        float hourHandSizeY = 80;

        float hourHandPosXP = hourHandPosX / texSize;
        float hourHandPosYP = hourHandPosY / texSize;

        float hourHandSizeXP = hourHandSizeX / texSize;
        float hourHandSizeYP = hourHandSizeY / texSize;

        float hourHandRenderedSizeX = 0.062f;
        float hourHandRenderedSizeY = hourHandRenderedSizeX * (hourHandSizeY / hourHandSizeX);

        float hourHandOriginX = 0f;
        float hourHandOriginY = -66f * 0.5f / hourHandSizeY * hourHandRenderedSizeY;

        matrices.mulPose(Axis.YP.rotationDegrees(-hour));
        matrices.translate(hourHandOriginX, 0, hourHandOriginY);

        mat = matrices.last().pose();

        vertex.addVertex(mat, -hourHandRenderedSizeX / 2, 0, -hourHandRenderedSizeY / 2).setUv(hourHandPosXP, hourHandPosYP).setColor(1f,1f,1f,1f);
        vertex.addVertex(mat, -hourHandRenderedSizeX / 2, 0, hourHandRenderedSizeY / 2).setUv(hourHandPosXP, hourHandPosYP + hourHandSizeYP).setColor(1f,1f,1f,1f);
        vertex.addVertex(mat, hourHandRenderedSizeX / 2, 0, hourHandRenderedSizeY / 2).setUv(hourHandPosXP + hourHandSizeXP, hourHandPosYP + hourHandSizeYP).setColor(1f,1f,1f,1f);
        vertex.addVertex(mat, hourHandRenderedSizeX / 2, 0, -hourHandRenderedSizeY / 2).setUv(hourHandPosXP + hourHandSizeXP, hourHandPosYP).setColor(1f,1f,1f,1f);

        matrices.popPose();


        matrices.pushPose();

        float minuteHandPosX = 232;
        float minuteHandPosY = 0;
        float minuteHandSizeX = 44;
        float minuteHandSizeY = 114;

        float minuteHandPosYP = minuteHandPosY / texSize;
        float minuteHandPosXP = minuteHandPosX / texSize;

        float minuteHandSizeXP = minuteHandSizeX / texSize;
        float minuteHandSizeYP = minuteHandSizeY / texSize;

        float minuteHandRenderedSizeX = 0.13f;
        float minuteHandRenderedSizeY = minuteHandRenderedSizeX * (minuteHandSizeY / minuteHandSizeX);

        float minuteHandOriginX = 0;
        float minuteHandOriginY = -70f * 0.5f / minuteHandSizeY * minuteHandRenderedSizeY;

        matrices.mulPose(Axis.YP.rotationDegrees(-minute));
        matrices.translate(minuteHandOriginX, 0, minuteHandOriginY);

        mat = matrices.last().pose();

        vertex.addVertex(mat, -minuteHandRenderedSizeX / 2, 0, -minuteHandRenderedSizeY / 2).setUv(minuteHandPosXP, minuteHandPosYP).setColor(1f,1f,1f,1f);
        vertex.addVertex(mat, -minuteHandRenderedSizeX / 2, 0, minuteHandRenderedSizeY / 2).setUv(minuteHandPosXP, minuteHandPosYP + minuteHandSizeYP).setColor(1f,1f,1f,1f);
        vertex.addVertex(mat, minuteHandRenderedSizeX / 2, 0, minuteHandRenderedSizeY / 2).setUv(minuteHandPosXP + minuteHandSizeXP, minuteHandPosYP + minuteHandSizeYP).setColor(1f,1f,1f,1f);
        vertex.addVertex(mat, minuteHandRenderedSizeX / 2, 0, -minuteHandRenderedSizeY / 2).setUv(minuteHandPosXP + minuteHandSizeXP, minuteHandPosYP).setColor(1f,1f,1f,1f);

        matrices.popPose();


        matrices.popPose();
        BufferUploader.draw(vertex.build());

        shader.clear();
    }
    
    


    private void renderSkybox(Vec3 clockDir, float time, Matrix4f modelViewMatrix, Matrix4f projection) {
        var vertex = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        var shader = BossCoreShaders.NETZACH_SKY;
        shader.setDefaultUniforms(VertexFormat.Mode.QUADS, modelViewMatrix, projection, Minecraft.getInstance().getWindow());
        shader.safeGetUniform("time").set(time);
        shader.apply();

        
        vertex.addVertex(-1, 1, 1).setUv(0, 0).setColor(1f,1f,1f,1f);
        vertex.addVertex(-1, -1, 1).setUv(0, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(-1, -1, -1).setUv(1, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(-1, 1, -1).setUv(1, 0).setColor(1f,1f,1f,1f);
        FDRenderUtil.bindTexture(SKY_NX);
        BufferUploader.draw(vertex.build());

        vertex = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        vertex.addVertex(1, 1, -1).setUv(0, 0).setColor(1f,1f,1f,1f);
        vertex.addVertex(1, -1, -1).setUv(0, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(1, -1, 1).setUv(1, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(1, 1, 1).setUv(1, 0).setColor(1f,1f,1f,1f);
        FDRenderUtil.bindTexture(SKY_PX);
        BufferUploader.draw(vertex.build());

        vertex = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        vertex.addVertex(-1, 1, -1).setUv(0, 0).setColor(1f,1f,1f,1f);
        vertex.addVertex(-1, -1, -1).setUv(0, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(1, -1, -1).setUv(1, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(1, 1, -1).setUv(1, 0).setColor(1f,1f,1f,1f);
        FDRenderUtil.bindTexture(SKY_NZ);
        BufferUploader.draw(vertex.build());

        vertex = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        vertex.addVertex(1, 1, 1).setUv(0, 0).setColor(1f,1f,1f,1f);
        vertex.addVertex(1, -1, 1).setUv(0, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(-1, -1, 1).setUv(1, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(-1, 1, 1).setUv(1, 0).setColor(1f,1f,1f,1f);
        FDRenderUtil.bindTexture(SKY_PZ);
        BufferUploader.draw(vertex.build());

        vertex = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        vertex.addVertex(-1, -1, -1).setUv(0, 0).setColor(1f,1f,1f,1f);
        vertex.addVertex(-1, -1, 1).setUv(0, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(1, -1, 1).setUv(1, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(1, -1, -1).setUv(1, 0).setColor(1f,1f,1f,1f);
        FDRenderUtil.bindTexture(SKY_NY);
        BufferUploader.draw(vertex.build());

        vertex = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        vertex.addVertex(-1, 1, 1).setUv(0, 0).setColor(1f,1f,1f,1f);
        vertex.addVertex(-1, 1, -1).setUv(0, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(1, 1, -1).setUv(1, 1).setColor(1f,1f,1f,1f);
        vertex.addVertex(1, 1, 1).setUv(1, 0).setColor(1f,1f,1f,1f);
        FDRenderUtil.bindTexture(SKY_PY);
        BufferUploader.draw(vertex.build());
        
        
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
