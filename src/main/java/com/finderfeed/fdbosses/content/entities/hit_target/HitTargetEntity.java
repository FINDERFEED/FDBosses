package com.finderfeed.fdbosses.content.entities.hit_target;

import com.finderfeed.fdbosses.content.entities.FDOwnableEntity;
import com.finderfeed.fdbosses.init.BossEntities;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class HitTargetEntity extends FDOwnableEntity {

    public HitTargetEntity(EntityType<?> type, Level level){
        super(type, level);
    }

    public static HitTargetEntity summon(Level level, Vec3 center, Entity owner){
        var target = new HitTargetEntity(BossEntities.HIT_TARGET.get(), level);
        target.setOwner(owner);
        target.setPos(center.add(0, -target.getBbHeight() / 2, 0));
        level.addFreshEntity(target);
        return target;
    }

    @Override
    public void tick(){
        super.tick();
        if (!this.level().isClientSide){
            if (this.tickCount % 10 == 0 && this.getOwner() == null){
                this.discard();
            }
        }
    }

    @Override
    public boolean isPickable(){
        return this.isAlive();
    }

    @Override
    public boolean hurt(DamageSource source, float damage){
        if (source.getEntity() instanceof Player && this.isAlive()){
            if (!this.level().isClientSide){
                if (this.getOwner() instanceof IHitTargetEntityListener listener){
                    listener.hitTargetWasHit(this);
                }
                this.discard();
            }
            return true;
        }
        return false;
    }

}
