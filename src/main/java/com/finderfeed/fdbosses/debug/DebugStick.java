package com.finderfeed.fdbosses.debug;

import com.finderfeed.fdbosses.content.entities.netzach.eternity_spirit_pod.NetzachEternitySpiritPod;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class DebugStick extends Item {

    public DebugStick(Properties p_41383_) {
        super(p_41383_);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {

        if (!level.isClientSide){
            for (var pod : level.getEntitiesOfClass(NetzachEternitySpiritPod.class, player.getBoundingBox().inflate(64))){
                pod.setStage(2);
            }
        }

        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }


}
