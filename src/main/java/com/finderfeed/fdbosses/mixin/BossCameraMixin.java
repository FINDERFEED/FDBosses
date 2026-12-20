package com.finderfeed.fdbosses.mixin;

import com.finderfeed.fdbosses.content.util.top_down_camera.TopDownCameraHandler;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class BossCameraMixin {

    @Shadow
    public abstract Vec3 getPosition();

    @Shadow
    private float eyeHeight;

    @Shadow
    private float eyeHeightOld;

    @Shadow
    private boolean detached;

    @Shadow
    protected abstract void setPosition(Vec3 p_90582_);

    @Shadow
    private float roll;

    @Shadow
    protected abstract void setRotation(float p_90573_, float p_90574_, float roll);

    @Shadow
    private float yRot;

    @Shadow
    private float xRot;

    @Inject(method = "setup", at = @At("TAIL"))
    public void setup(BlockGetter level, Entity entity, boolean detached, boolean p_90579_, float pticks, CallbackInfo ci){

        float topDownPercent = TopDownCameraHandler.getCurrentPercent(pticks);
        if (topDownPercent == 0) return;

        Vec3 cameraPos = this.getPosition();
        Vec3 pos = entity.getPosition(pticks).add(0, FDMathUtil.lerp(this.eyeHeightOld, this.eyeHeight, pticks), 0);

        Vec3 targetPos = pos.add(TopDownCameraHandler.offset);
        Vec3 camPos = FDMathUtil.interpolateVectors(cameraPos, targetPos, topDownPercent);

        float yRot = FDMathUtil.yRotFromVector(TopDownCameraHandler.lookDirection);
        float xRot = FDMathUtil.xRotFromVector(TopDownCameraHandler.lookDirection);
        float roll = FDMathUtil.lerp(this.roll, TopDownCameraHandler.roll, topDownPercent);

        float delta = (yRot - this.yRot) % 360;
        if (delta > 180) delta -= 360;
        if (delta < -180) delta += 360;

        yRot = this.yRot + delta * topDownPercent;
        xRot = FDMathUtil.lerp(this.xRot, xRot, topDownPercent);

        this.setRotation(yRot, xRot, roll);

        this.setPosition(camPos);

        this.detached = true;

    }

}
