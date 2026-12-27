package com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller;

import com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.packets.PlatformControllerScreenClosedPacket;
import com.finderfeed.fdlib.systems.cutscenes.CameraPos;
import com.finderfeed.fdlib.systems.cutscenes.CurveType;
import com.finderfeed.fdlib.systems.cutscenes.CutsceneCameraHandler;
import com.finderfeed.fdlib.systems.cutscenes.CutsceneData;
import com.finderfeed.fdlib.systems.cutscenes.CutsceneExecutor;
import com.finderfeed.fdlib.util.math.EasingType;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class PlatformControllerScreen extends Screen {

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
        if (wasInitialized){

            Vec3 end = this.controllerPos.getBottomCenter().add(0, 1.5, 0).subtract(this.cutsceneDirection.scale(0.5f));
            var camera = Minecraft.getInstance().gameRenderer.getMainCamera();
            this.opening = CutsceneData.create()
                    .time(20)
                    .moveCurveType(CurveType.CATMULLROM)
                    .timeEasing(EasingType.EASE_IN_OUT)
                    .addCameraPos(new CameraPos(camera.getPosition(), FDMathUtil.vector3fToVec3(camera.getLookVector())))
                    .addCameraPos(new CameraPos(end, this.cutsceneDirection))
                    .stopMode(CutsceneData.StopMode.UNSTOPPABLE);
            CutsceneCameraHandler.startCutscene(this.opening);
            wasInitialized = true;
        }
    }

    @Override
    public void tick() {
        if (!(this.minecraft.level.getBlockEntity(this.controllerPos) instanceof PlatformControllerBlockEntity controller) || !controller.canKeepScreenOpen(this.minecraft.player) || !this.hasOpeningCutscene()){
            this.onClose();
        }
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
                    .time(20)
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
