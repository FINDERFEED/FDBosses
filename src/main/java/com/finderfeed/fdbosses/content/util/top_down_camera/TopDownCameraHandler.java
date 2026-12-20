package com.finderfeed.fdbosses.content.util.top_down_camera;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdlib.util.math.ComplexEasingFunction;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.finderfeed.fdlib.util.rendering.FDEasings;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

@EventBusSubscriber(modid = FDBosses.MOD_ID, value = Dist.CLIENT)
public class TopDownCameraHandler {

    public static ComplexEasingFunction cameraEasing;

    public static int currentTime;

    public static int maxTime;
    public static int inTime;
    public static int stayTime;
    public static int outTime;

    public static float roll;

    public static Vec3 offset;
    public static Vec3 lookDirection;

    @SubscribeEvent
    public static void handleCamera(ClientTickEvent.Post event){
        if (Minecraft.getInstance().isPaused()) return;

        if (isActive()){
            currentTime++;

            if (currentTime >= maxTime){
                cameraEasing = null;
            }

        }
    }

    @SubscribeEvent
    public static void movementInput(MovementInputUpdateEvent event){

        if (!isActive()) return;

        if (currentTime < inTime || currentTime > inTime + stayTime) return;

        var player = event.getEntity();
        var input = event.getInput();

        float forward = input.forwardImpulse;
        float left = input.leftImpulse;

        if (forward == 0 && left == 0) return;

        float cameraYaw = FDMathUtil.yRotFromVector(lookDirection) + roll;

        float yaw = cameraYaw - (float) Math.toDegrees(
                Math.atan2(left, forward)
        );

        player.setYRot(yaw);
        player.setXRot(0);

        player.setYHeadRot(yaw);
        player.setYBodyRot(yaw);

        input.forwardImpulse = Math.max(
                Math.abs(forward),
                Math.abs(left)
        );

        input.leftImpulse = 0;
    }

    @SubscribeEvent
    public static void cancelHand(RenderHandEvent event){
        if (isActive()){
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void cancelHand(ClientPlayerNetworkEvent.LoggingOut event){
        cameraEasing = null;
    }

    public static void launch(int inTime, int stayTime, int outTime, float roll, Vec3 offset, Vec3 lookDirection){
        cameraEasing = ComplexEasingFunction.builder()
                .addArea(inTime, FDEasings::easeOut)
                .addArea(stayTime, FDEasings::one)
                .addArea(outTime, FDEasings::reversedEaseOut)
                .build();
        currentTime = 0;
        maxTime = inTime + stayTime + outTime;

        TopDownCameraHandler.roll = roll;
        TopDownCameraHandler.offset = offset;
        TopDownCameraHandler.lookDirection = lookDirection;
        TopDownCameraHandler.inTime = inTime;
        TopDownCameraHandler.stayTime = stayTime;
        TopDownCameraHandler.outTime = outTime;

    }

    public static float getCurrentPercent(float pticks){
        if (cameraEasing == null){
            return 0;
        }
        float t = Mth.clamp(currentTime + pticks, 0, maxTime);
        return cameraEasing.apply(t);
    }

    public static boolean isActive(){
        return cameraEasing != null;
    }

}
