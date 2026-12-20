package com.finderfeed.fdbosses.debug;

import com.finderfeed.fdbosses.content.entities.netzach.NetzachEffectOverlay;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_barrier.NetzachBarrier;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon.ClockWyvern;
import com.finderfeed.fdbosses.content.entities.netzach.periodic_sector_attack.PeriodicSectorAttack;
import com.finderfeed.fdbosses.content.util.top_down_camera.TopDownCameraHandler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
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

            PeriodicSectorAttack.summon(level, res.getLocation(), 20f, 8, 35);

        }else{
            TopDownCameraHandler.launch(20, 100, 20, 0, new Vec3(0,5,0), new Vec3(0,-1,0));
            NetzachEffectOverlay.flash(140,10);
        }

        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
