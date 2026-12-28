package com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller;

import com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.packets.PlatformControllerScreenClosedPacket;
import com.finderfeed.fdlib.systems.cutscenes.CameraPos;
import com.finderfeed.fdlib.systems.cutscenes.CurveType;
import com.finderfeed.fdlib.systems.cutscenes.CutsceneCameraHandler;
import com.finderfeed.fdlib.systems.cutscenes.CutsceneData;
import com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.packets.RotatePlatformControllerPacket;
import com.finderfeed.fdlib.util.math.EasingType;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashSet;
import java.util.Set;

public class PlatformControllerScreen extends Screen {

    private Set<Integer> pressedKeys = new HashSet<>();
    private boolean wasInitialized = false;

    private BlockPos controllerPos;
    private Vec3 cutsceneDirection;
    private CutsceneData opening;

    public PlatformControllerScreen(BlockPos controllerPos, Vec3 cutsceneDirection) {
        super(Component.translatable("block.fdbosses.platform_controller"));
        this.controllerPos = controllerPos;
        this.cutsceneDirection = cutsceneDirection;
    }

    @Override
    protected void init() {
        super.init();
        if (!this.wasInitialized){

            Vec3 end = this.controllerPos.getBottomCenter().add(0, 1.5, 0).subtract(this.cutsceneDirection.scale(1.5f));
            var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
            this.opening = CutsceneData.create()
                    .time(10)
                    .moveCurveType(CurveType.CATMULLROM)
                    .timeEasing(EasingType.EASE_IN_OUT)
                    .addCameraPos(new CameraPos(camera.getPosition(), FDMathUtil.vector3fToVec3(camera.getLookVector())))
                    .addCameraPos(new CameraPos(end, this.cutsceneDirection))
                    .stopMode(CutsceneData.StopMode.UNSTOPPABLE);
            CutsceneCameraHandler.startCutscene(this.opening);
            this.wasInitialized = true;
        }
    }

    @Override
    public void tick() {
        if (!(this.minecraft.level.getBlockEntity(this.controllerPos) instanceof PlatformControllerBlockEntity controller) || !controller.canKeepScreenOpen(this.minecraft.player) || !this.hasOpeningCutscene()){
            this.onClose();
            return;
        }

        float rotStep = 0.05f;

        float rotation = controller.getRotation(1);


        if (this.minecraft.options.keyLeft.isDown() || this.pressedKeys.contains(GLFW.GLFW_KEY_LEFT) || this.pressedKeys.contains(GLFW.GLFW_KEY_A)){
            if (rotation > 0){
                controller.setRotation(rotation - rotStep);
                PacketDistributor.sendToServer(new RotatePlatformControllerPacket(this.controllerPos, controller.getRotation(1)));
            }
        }else if (this.minecraft.options.keyRight.isDown() || this.pressedKeys.contains(GLFW.GLFW_KEY_RIGHT) || this.pressedKeys.contains(GLFW.GLFW_KEY_D)){
            if (rotation < 1){
                controller.setRotation(rotation + rotStep);
                PacketDistributor.sendToServer(new RotatePlatformControllerPacket(this.controllerPos, controller.getRotation(1)));
            }
        }

    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        this.pressedKeys.add(keyCode);
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        this.pressedKeys.remove(keyCode);
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    private boolean hasOpeningCutscene() {
        var executor = CutsceneCameraHandler.getCutsceneExecutor();
        return executor != null && executor.getData() == this.opening;
    }

    @Override
    public void onClose() {
        super.onClose();

        PacketDistributor.sendToServer(new PlatformControllerScreenClosedPacket(this.controllerPos));

        var player = Minecraft.getInstance().player;

        if (player != null){
            CutsceneCameraHandler.moveCamera(CutsceneData.create()
                    .time(10)
                    .moveCurveType(CurveType.CATMULLROM)
                    .timeEasing(EasingType.EASE_IN_OUT)
                    .addCameraPos(new CameraPos(player.getEyePosition(), player.getYRot(), player.getXRot(), 0))
                    .stopMode(CutsceneData.StopMode.AUTOMATIC));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

}
