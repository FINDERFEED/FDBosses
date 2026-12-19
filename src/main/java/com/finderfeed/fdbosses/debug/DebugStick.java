package com.finderfeed.fdbosses.debug;

import com.finderfeed.fdbosses.content.entities.netzach.netzach_barrier.NetzachBarrier;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon.ClockWyvern;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.CollisionContext;

public class DebugStick extends Item {

    public DebugStick(Properties p_41383_) {
        super(p_41383_);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {

        if (!level.isClientSide){
            ClipContext clipContext = new ClipContext(player.getEyePosition(), player.getEyePosition().add(player.getLookAngle().scale(100)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty());
            var res = level.clip(clipContext);
            if (player.isShiftKeyDown()){
                ClockWyvern.summon(level, res.getLocation(), res.getLocation(), player.getLookAngle().reverse());
            }else{
                NetzachBarrier.summon(level, res.getLocation(), 200, 20f);
            }
        }

        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }


}
