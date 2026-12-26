package com.finderfeed.fdbosses.content.entities.netzach.dimension;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdbosses.init.BossCoreShaders;
import com.finderfeed.fdlib.util.FDColor;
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
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber(modid = FDBosses.MOD_ID, value = Dist.CLIENT)
public class NetzachDimensionEffects extends DimensionSpecialEffects {

    private static final ResourceLocation SKY_NX = FDBosses.location("textures/skyboxes/netzach/netzach_sky_nx.png");
    private static final ResourceLocation SKY_PX = FDBosses.location("textures/skyboxes/netzach/netzach_sky_px.png");
    private static final ResourceLocation SKY_NZ = FDBosses.location("textures/skyboxes/netzach/netzach_sky_nz.png");
    private static final ResourceLocation SKY_PZ = FDBosses.location("textures/skyboxes/netzach/netzach_sky_pz.png");
    private static final ResourceLocation SKY_NY = FDBosses.location("textures/skyboxes/netzach/netzach_sky_ny.png");
    private static final ResourceLocation SKY_PY = FDBosses.location("textures/skyboxes/netzach/netzach_sky_py.png");
    private static final ResourceLocation SKY_GEAR = FDBosses.location("textures/skyboxes/netzach/netzach_sky_gear.png");

    private static List<NetzachDimensionLightning> lightnings = new ArrayList<>();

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

    @SubscribeEvent
    public static void tick(ClientTickEvent.Pre event){
        if (Minecraft.getInstance().isPaused()) return;

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !(level.effects() instanceof NetzachDimensionEffects)) {
            lightnings.clear();
            return;
        }

        Iterator<NetzachDimensionLightning> l = lightnings.iterator();
        while (l.hasNext()){
            var lightning = l.next();
            lightning.tick();
            if (lightning.ended()){
                l.remove();
            }
        }

        if (level.random.nextFloat() > 0.5f){
            NetzachDimensionEffects.addLightning(level.random);
        }

    }

    private static void addLightning(RandomSource randomSource){
        float r = randomSource.nextFloat() * FDMathUtil.FPI;
        float ry = randomSource.nextFloat() * 2 - 1;

        float rad = (float) Math.sqrt(1 - ry * ry);

        int weight = 11;
        float baseLength = 7f;
        int maxDepth = 3;
        float baseWidth = 0.255f;
        int fadeInTime = 1;
        int stayTime = 1;
        int fadeOutTime = 5;
        NetzachDimensionLightning lightning = new NetzachDimensionLightning(
                new Vec3(
                        Math.sin(r) * rad,
                        ry,
                        Math.cos(r) * rad
                ),
                weight,
                new Vec3(1,0,0).yRot(FDMathUtil.FPI * 2 * randomSource.nextFloat()),
                baseLength, maxDepth, baseWidth, fadeInTime, stayTime, fadeOutTime,
                new FDColor(1f,0.6f,0.05f,0.75f)
        );

        lightnings.add(lightning);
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

        float lightningScale = 0.01f;
        float lightningDistance = 0.5f;

        this.renderSkybox(lightningScale, lightningDistance, time, modelViewMatrix, projection, partialTick);
        this.renderLightnings(lightningScale, lightningDistance, modelViewMatrix, projection, partialTick);
        this.renderClock(clockDir, time, modelViewMatrix, projection, partialTick);
        
        RenderSystem.depthMask(true);

        return true;
    }

    private void renderLightnings(float lightningScale, float lightningDistance, Matrix4f modelViewMatrix, Matrix4f projection, float pticks){

        PoseStack matrices = new PoseStack();
        matrices.pushPose();

        RenderSystem.enableBlend();

        var builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        var shader = GameRenderer.getRendertypeLightningShader();
        shader.setDefaultUniforms(VertexFormat.Mode.QUADS, modelViewMatrix, projection, Minecraft.getInstance().getWindow());
        shader.apply();

        for (var lightning : lightnings){
            matrices.pushPose();

            FDRenderUtil.applyMovementMatrixRotations(matrices, lightning.getPos().reverse());
            matrices.translate(0, -lightningDistance, 0);
            matrices.scale(lightningScale, lightningScale, lightningScale);
            Vec3 center = lightning.getCenter();
            matrices.translate(-center.x, 0, -center.z);

            Matrix4f mat = matrices.last().pose();
            lightning.render(mat, builder, pticks);

            matrices.popPose();
        }

        var mesh = builder.build();
        if (mesh != null) {
            BufferUploader.draw(mesh);
        }
        shader.clear();

        RenderSystem.disableBlend();

        matrices.popPose();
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
    
    
    private void lightningsUniforms(ShaderInstance shaderInstance, float lightningScale, float lightningDistance, float pticks){
        int maxLightnings = 5;
        float[] lightningData = new float[maxLightnings * 5];
        int index = 0;

        Frustum frustum = Minecraft.getInstance().levelRenderer.getFrustum();

        for (var lightning : lightnings) {
            Vec3 pos = lightning.getPos();

            float size = Math.max(lightning.getXSpan(), lightning.getZSpan()) * lightningScale;
            Vec3 center = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().add(pos.scale(lightningDistance));

            AABB box = AABB.ofSize(center, size, size, size);
            if (!frustum.isVisible(box)) continue;

            lightningData[index++] = (float) pos.x;
            lightningData[index++] = (float) pos.y;
            lightningData[index++] = (float) pos.z;
            lightningData[index++] = size * 0.5f / lightningDistance;
            lightningData[index++] = lightning.getAlpha(pticks);

            if (index == lightningData.length) break;
        }

        shaderInstance.safeGetUniform("lightningsData").set(lightningData);
    }

    private void renderSkybox(float lightningScale, float lightningDistance, float time, Matrix4f modelViewMatrix, Matrix4f projection, float pticks) {
        var vertex = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

        var shader = BossCoreShaders.NETZACH_SKY;
        shader.setDefaultUniforms(VertexFormat.Mode.QUADS, modelViewMatrix, projection, Minecraft.getInstance().getWindow());
        shader.safeGetUniform("time").set(time);

        this.lightningsUniforms(shader, lightningScale, lightningDistance, pticks);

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
