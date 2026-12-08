package com.finderfeed.fdbosses.debug;

import com.finderfeed.fdbosses.content.entities.netzach.giant_clock_arrow_attack.GiantClockArrowAttack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class DebugStick extends Item {

    public DebugStick(Properties p_41383_) {
        super(p_41383_);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {

        if (!level.isClientSide){
            var hit = player.pick(200, 1, false);
            if (hit.getType() == HitResult.Type.BLOCK){
                GiantClockArrowAttack.summon(level, hit.getLocation(), new Vec3(-0.4, 1, 0.2), 6, 40, 10);
            }
        }

        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }


}
