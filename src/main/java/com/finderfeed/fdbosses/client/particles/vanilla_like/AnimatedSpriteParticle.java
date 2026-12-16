package com.finderfeed.fdbosses.client.particles.vanilla_like;

import com.finderfeed.fdlib.systems.particle.FDParticleRenderType;
import com.finderfeed.fdlib.util.client.particles.ball_particle.BallParticle;
import com.finderfeed.fdlib.util.client.particles.ball_particle.BallParticleOptions;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.finderfeed.fdlib.util.rendering.FDEasings;
import com.finderfeed.fdlib.util.rendering.FDRenderUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

public class AnimatedSpriteParticle extends TextureSheetParticle {

    private SpriteParticleOptions options;
    private SpriteSet spriteSet;

    private float xr;
    private float yr;
    private float zr;

    private Vector3f particleLookDirection;

    private float xro;
    private float yro;
    private float zro;


    private float xrd;
    private float yrd;
    private float zrd;

    private float quadSizeMax;

    public AnimatedSpriteParticle(SpriteParticleOptions options, SpriteSet spriteSet, ClientLevel clientLevel, double x, double y, double z, double xd, double yd, double zd) {
        super(clientLevel, x, y, z, xd, yd, zd);
        this.particleLookDirection = options.getParticleLookDirection();
        this.options = options;
        this.spriteSet = spriteSet;
        this.lifetime = options.getLifetime();
        this.quadSize = options.getSize();
        this.quadSizeMax = options.getSize();
        this.setSpriteFromAge(spriteSet);
        this.xrd = options.getXYZRotationSpeed().x;
        this.yrd = options.getXYZRotationSpeed().y;
        this.zrd = options.getXYZRotationSpeed().z;
        this.friction = options.getFriction();
        this.xo = x;
        this.yo = y;
        this.zo = z;
        this.x = x;
        this.y = y;
        this.z = z;
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
    }

    @Override
    public void render(VertexConsumer vertex, Camera camera, float pticks) {
        PoseStack matrices = new PoseStack();

        Vec3 camPos = camera.getPosition();

        double px = FDMathUtil.lerp(xo, x, pticks) - camPos.x;
        double py = FDMathUtil.lerp(yo, y, pticks) - camPos.y;
        double pz = FDMathUtil.lerp(zo, z, pticks) - camPos.z;

        matrices.translate(px,py,pz);

        boolean lookingAtCamera = particleLookDirection.x == 0 && particleLookDirection.y == 0 && particleLookDirection.z == 0;

        if (lookingAtCamera){
            if (options.cameraLookY()){
                var rotation = camera.rotation();
                matrices.mulPose(new Quaternionf(0,rotation.y,0,rotation.w));
            }else {
                matrices.mulPose(camera.rotation());
            }
        }else{
            FDRenderUtil.applyMovementMatrixRotations(matrices, new Vec3(particleLookDirection));
        }

        float rx = (float) Math.toRadians(FDMathUtil.lerp(xro, this.xr, pticks) + options.getXYZRotation().x);
        float ry = (float) Math.toRadians(FDMathUtil.lerp(yro, this.yr, pticks) + options.getXYZRotation().y);
        float rz = (float) Math.toRadians(FDMathUtil.lerp(zro, this.zr, pticks) + options.getXYZRotation().z);

        if (rx != 0 || ry != 0 || rz != 0) {
            matrices.mulPose(new Quaternionf().rotationZYX(rx, ry, rz));
        }

        float u0 = this.getU0();
        float u1 = this.getU1();
        float v0 = this.getV0();
        float v1 = this.getV1();

        if (options.isFlipped()) {
            u0 = this.getU1();
            u1 = this.getU0();
        }

        Matrix4f mat = matrices.last().pose();



        float w = this.getQuadSize(pticks)/ 2;

        int light = this.getLightColor(pticks);

        float alpha = 1f;
        if (this.options.isAlphaDecreasing()){
            alpha = Mth.clamp(1 - (this.age + pticks) / this.lifetime,0, 1);
        }

        if (lookingAtCamera){
            vertex.addVertex(mat, (float)- w, (float)- w, (float)0).setUv(u0,v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
            vertex.addVertex(mat, (float)+ w, (float)- w, (float)0).setUv(u1,v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
            vertex.addVertex(mat, (float)+ w, (float)+ w, (float)0).setUv(u1,v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
            vertex.addVertex(mat, (float)- w, (float)+ w, (float)0).setUv(u0,v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);

            vertex.addVertex(mat, (float)- w, (float)+ w, (float)0).setUv(u0,v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
            vertex.addVertex(mat, (float)+ w, (float)+ w, (float)0).setUv(u1,v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
            vertex.addVertex(mat, (float)+ w, (float)- w, (float)0).setUv(u1,v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
            vertex.addVertex(mat, (float)- w, (float)- w, (float)0).setUv(u0,v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);

        }else {
            if (!this.options.isRenderedVertically()) {
                vertex.addVertex(mat, (float) -w, (float) 0, (float) -w).setUv(u0, v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) +w, (float) 0, (float) -w).setUv(u1, v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) +w, (float) 0, (float) +w).setUv(u1, v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) -w, (float) 0, (float) +w).setUv(u0, v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);

                vertex.addVertex(mat, (float) -w, (float) 0, (float) +w).setUv(u0, v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) +w, (float) 0, (float) +w).setUv(u1, v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) +w, (float) 0, (float) -w).setUv(u1, v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) -w, (float) 0, (float) -w).setUv(u0, v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
            }else{
                vertex.addVertex(mat, (float) -w, (float) -w, (float) 0).setUv(u0, v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) +w, (float) -w, (float) 0).setUv(u1, v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) +w, (float) +w, (float) 0).setUv(u1, v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) -w, (float) +w, (float) 0).setUv(u0, v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);

                vertex.addVertex(mat, (float) -w, (float) +w, (float) 0).setUv(u0, v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) +w, (float) +w, (float) 0).setUv(u1, v1).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) +w, (float) -w, (float) 0).setUv(u1, v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
                vertex.addVertex(mat, (float) -w, (float) -w, (float) 0).setUv(u0, v0).setColor(this.rCol, gCol, bCol, alpha).setLight(light);
            }
        }



    }

    @Override
    public float getQuadSize(float pticks) {

        float p = 1f;

        if (this.options.quadSizeIncreasing()){
            p = Mth.clamp((age + pticks) / lifetime,0,1);
            if (this.options.quadSizeEaseIn()){
                p = FDEasings.easeIn(p);
            }else if (this.options.quadSizeEaseInOut()){
                p = FDEasings.easeInOut(p);
            }else if (this.options.quadSizeEaseOut()){
                p = FDEasings.easeOut(p);
            }
        }else if (this.options.quadSizeDecreasing()){
            p = Mth.clamp((age + pticks) / lifetime,0,1);
            if (this.options.quadSizeEaseIn()){
                p = 1 - FDEasings.easeIn(p);
            }else if (this.options.quadSizeEaseInOut()){
                p = 1 - FDEasings.easeInOut(p);
            }else if (this.options.quadSizeEaseOut()){
                p = 1 - FDEasings.easeOut(p);
            }else{
                p = 1 - p;
            }
        }


        return FDMathUtil.lerp(0, quadSizeMax, p);
    }

    @Override
    public void tick() {
        this.setSpriteFromAge(spriteSet);

        xro = xr;
        yro = yr;
        zro = zr;

        xr += xrd;
        yr += yrd;
        zr += zrd;

        if (this.options.frictionAffectsXYZRotation()){
            xrd = xrd * options.getFriction();
            yrd = yrd * options.getFriction();
            zrd = zrd * options.getFriction();
        }

        super.tick();


    }

    @Override
    public ParticleRenderType getRenderType() {
        return this.options.isAdditive() ? RENDER_TYPE : ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static final ParticleRenderType RENDER_TYPE = new FDParticleRenderType() {

        public @Nullable BufferBuilder begin(Tesselator bufferBuilder, TextureManager textureManager) {

            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);

            return bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }

        public void end() {

        }

        public boolean isTranslucent() {
            return true;
        }

        public String toString() {
            return "fdbosses:additive_particle";
        }
    };

    @Override
    protected int getLightColor(float pticks) {
        return options.isLightenedUp() ? LightTexture.FULL_BRIGHT : super.getLightColor(pticks);
    }

    public static class Factory implements ParticleProvider<SpriteParticleOptions> {

        private SpriteSet spriteSet;

        public Factory(SpriteSet spriteSet){
            this.spriteSet = spriteSet;
        }

        @Nullable
        @Override
        public Particle createParticle(SpriteParticleOptions p_107421_, ClientLevel p_107422_, double x, double y, double z, double xd, double yd, double zd) {
            return new AnimatedSpriteParticle(p_107421_, spriteSet, p_107422_, x, y, z, xd, yd, zd);
        }

    }


}
