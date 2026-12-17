package com.finderfeed.fdbosses.content.entities.netzach.renderer;

import com.finderfeed.fdbosses.content.entities.netzach.NetzachEntity;
import com.finderfeed.fdbosses.init.BossAnims;
import com.finderfeed.fdlib.systems.bedrock.animations.Animation;
import com.finderfeed.fdlib.systems.bedrock.animations.AnimationContext;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.BoneTransformationController;
import com.finderfeed.fdlib.systems.bedrock.models.FDModel;
import com.finderfeed.fdlib.systems.bedrock.models.FDModelPart;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;

public class NetzachBoneTransformations implements BoneTransformationController<NetzachEntity> {

    @Override
    public void transformBone(NetzachEntity netzachEntity, FDModel fdModel, FDModelPart fdModelPart, PoseStack poseStack, MultiBufferSource multiBufferSource, String s, int i, int i1, float partialTicks) {
        float displacement = FDMathUtil.lerp(netzachEntity.oldDisplacement, netzachEntity.currentDisplacement, partialTicks);
        if (displacement == 0) return;

        var animation = displacement > 0 ? BossAnims.NETZACH_RIDE_DRAGON_OFFSET_DOWN.get() : BossAnims.NETZACH_RIDE_DRAGON_OFFSET_UP.get();
        var context = new AnimationContext(animation, Animation.LoopMode.HOLD_ON_LAST_FRAME);

        animation.applyAnimation(context, fdModel, Math.abs(displacement) * animation.getAnimTime(), 1);
    }

}
