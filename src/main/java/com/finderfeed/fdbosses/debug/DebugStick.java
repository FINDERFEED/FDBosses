package com.finderfeed.fdbosses.debug;

import com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.TimedMovingPlatform;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class DebugStick extends Item {

    public DebugStick(Properties p_41383_) {
        super(p_41383_);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {

        if (!level.isClientSide){
            Vec3 target = player.getEyePosition().add(player.getLookAngle().scale(10));
            for (TimedMovingPlatform platform : level.getEntitiesOfClass(TimedMovingPlatform.class, player.getBoundingBox().inflate(10))){
                platform.platformFloatTo(target);
            }
        }

        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
