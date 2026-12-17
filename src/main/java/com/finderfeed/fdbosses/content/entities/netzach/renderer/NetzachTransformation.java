package com.finderfeed.fdbosses.content.entities.netzach.renderer;

import com.finderfeed.fdbosses.content.entities.netzach.NetzachEntity;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon.ClockWyvern;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.entity.renderer.FDEntityTransformation;
import com.mojang.blaze3d.vertex.PoseStack;

public class NetzachTransformation implements FDEntityTransformation<NetzachEntity> {

    @Override
    public void apply(NetzachEntity netzachEntity, PoseStack poseStack, float partialTick) {
        if (netzachEntity.getVehicle() instanceof ClockWyvern wyvern){
            var saddle = wyvern.getModelPartTransformation(wyvern, "saddle", ClockWyvern.getAnimatedModel(), partialTick);
            saddle.setTranslation(0, 0, 0);
            poseStack.mulPose(saddle);
        }
    }

}
