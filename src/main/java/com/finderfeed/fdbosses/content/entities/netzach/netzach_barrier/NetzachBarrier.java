package com.finderfeed.fdbosses.content.entities.netzach.netzach_barrier;

import com.finderfeed.fdbosses.content.entities.netzach.INetzachBossBuddy;
import com.finderfeed.fdbosses.init.BossEntities;
import com.finderfeed.fdlib.FDLibCalls;
import com.finderfeed.fdlib.util.FDTargetFinder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class NetzachBarrier extends Entity {

    private static final EntityDataAccessor<Integer> LIFETIME = SynchedEntityData.defineId(NetzachBarrier.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(NetzachBarrier.class, EntityDataSerializers.FLOAT);

    private static final float HEIGHT = 4f;
    private static final double PULL = 0.35;

    private final List<LivingEntity> trapped = new ArrayList<>();

    public NetzachBarrier(EntityType<?> type, Level level){
        super(type, level);
        this.noCulling = true;
    }

    public static NetzachBarrier summon(Level level, Vec3 pos, int lifetime, float radius){
        var barrier = new NetzachBarrier(BossEntities.NETZACH_BARRIER.get(), level);
        barrier.setPos(pos);
        barrier.entityData.set(LIFETIME, lifetime);
        barrier.entityData.set(RADIUS, radius);
        level.addFreshEntity(barrier);
        return barrier;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder){
        builder.define(LIFETIME, 200);
        builder.define(RADIUS, 10f);
    }

    public float getRadius(){
        return this.entityData.get(RADIUS);
    }

    public int getLifetime(){
        return this.entityData.get(LIFETIME);
    }

    @Override
    public void tick(){
        super.tick();
        if (this.tickCount >= this.getLifetime()){
            this.discard();
            return;
        }

        if (!this.level().isClientSide){
            float radius = this.getRadius();

            this.trapped.removeIf(entity -> !entity.isAlive() || entity.level() != this.level());

            this.trapped.addAll(level().getEntitiesOfClass(LivingEntity.class, new AABB(-radius,-1,-radius,radius,HEIGHT,radius).move(this.position()), entity -> {
                return entity.isAlive() && !(entity instanceof INetzachBossBuddy) && !this.trapped.contains(entity);
            }));

            for (LivingEntity entity : this.trapped){
                double dx = this.getX() - entity.getX();
                double dz = this.getZ() - entity.getZ();

                double distanceSquared = dx * dx + dz * dz;
                if (distanceSquared <= radius * radius){
                    continue;
                }

                double scale = PULL / Math.sqrt(distanceSquared);
                Vec3 velocity = entity.getDeltaMovement().add(dx * scale, 0, dz * scale);

                entity.hasImpulse = true;
                if (entity instanceof ServerPlayer player){
                    FDLibCalls.setServerPlayerSpeed(player, velocity);
                }else{
                    entity.setDeltaMovement(velocity);
                }
            }

        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag){
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag){
    }
}
