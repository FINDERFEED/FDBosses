package com.finderfeed.fdbosses.content.entities.netzach;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_minigame.TimeStabilizerScreen;
import com.finderfeed.fdbosses.init.BossEffects;
import com.finderfeed.fdlib.util.rendering.FDRenderUtil;
import com.mojang.math.Axis;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid = FDBosses.MOD_ID, value = Dist.CLIENT)
public class UnstableTimeOverlay implements LayeredDraw.Layer {

    private static final int SIZE = 64;

    private static int previousTime;
    private static int currentTime;
    private static boolean active;

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event){
        var minecraft = Minecraft.getInstance();
        if (minecraft.isPaused()) return;

        var player = minecraft.player;
        if (player == null || !player.hasEffect(BossEffects.UNSTABLE_TIME)){
            active = false;
            return;
        }

        int time = PlayerUnstableTime.get(player);
        previousTime = active ? currentTime : time;
        currentTime = time;
        active = true;
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker tracker){
        if (!active || Minecraft.getInstance().options.hideGui || true) return;

        float partialTick = tracker.getGameTimeDeltaPartialTick(false);
        float time = Mth.lerp(partialTick, (float) previousTime, currentTime);
        float hourRotation = time / PlayerUnstableTime.MAX_UNSTABLE_TIME * 360f;

        var matrices = graphics.pose();
        matrices.pushPose();
        matrices.translate(graphics.guiWidth() / 2f - 124 - SIZE / 2f, graphics.guiHeight() - SIZE / 2f - 2, 0);
        matrices.scale(SIZE / 232f, SIZE / 232f, 1);

        FDRenderUtil.bindTexture(TimeStabilizerScreen.GUI);

        FDRenderUtil.blitWithBlendCentered(matrices, 0, 0, 232, 232, 0, 0, 232, 232, 512, 512, 0, 1);

        matrices.pushPose();
        matrices.mulPose(Axis.ZP.rotationDegrees(hourRotation));
        FDRenderUtil.blitWithBlendCentered(matrices, 0, -33, 20, 80, 232, 114, 20, 80, 512, 512, 0, 1);
        matrices.popPose();

        matrices.mulPose(Axis.ZP.rotationDegrees(hourRotation * 12));
        FDRenderUtil.blitWithBlendCentered(matrices, 0, -35, 44, 114, 232, 0, 44, 114, 512, 512, 0, 1);
        matrices.popPose();
    }

}
