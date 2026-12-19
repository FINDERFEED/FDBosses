package com.finderfeed.fdbosses.content.entities.netzach.backtrack_entity;

import com.finderfeed.fdbosses.BossUtil;
import com.finderfeed.fdbosses.content.entities.FDOwnableEntity;
import com.finderfeed.fdbosses.init.BossEntities;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import com.finderfeed.fdlib.util.FDTargetFinder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;

public class BacktrackEntity extends FDOwnableEntity implements AutoSerializable {

    private static final EntityDataAccessor<Integer> BACKTRACK_TIME = SynchedEntityData.defineId(BacktrackEntity.class, EntityDataSerializers.INT);

    @SerializableField
    private int backtrackTime;

    private BacktrackEntity nextBacktrack;

    public static void summon(LivingEntity entityToBacktrack, int backtrackTime, Vec3 posOverride){
        BacktrackEntity backtrackEntity = new BacktrackEntity(BossEntities.BACKTRACK_ENTITY.get(), entityToBacktrack.level());
        if (posOverride != null) {
            backtrackEntity.setPos(posOverride);
        }else{
            backtrackEntity.setPos(entityToBacktrack.position());
        }
        backtrackEntity.backtrackTime = backtrackTime;
        backtrackEntity.entityData.set(BACKTRACK_TIME, backtrackTime);
        backtrackEntity.setOwner(entityToBacktrack);
        backtrackEntity.setYRot(entityToBacktrack.getYRot());
        entityToBacktrack.level().addFreshEntity(backtrackEntity);
    }

    public BacktrackEntity(EntityType<?> p_19870_, Level p_19871_) {
        super(p_19870_, p_19871_);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide){
            this.updateNextBacktrack();
        }else{

            var owner = this.getOwner();
            if (owner == null){
                this.setRemoved(RemovalReason.DISCARDED);
                return;
            }
            if (owner instanceof LivingEntity livingEntity) {
                if (livingEntity.isDeadOrDying()){
                    this.setRemoved(RemovalReason.DISCARDED);
                    return;
                }

                backtrackTime--;
                this.entityData.set(BACKTRACK_TIME, this.backtrackTime);

                if (backtrackTime < 0) {
                    Vec3 from = livingEntity.position();
                    livingEntity.teleportTo((ServerLevel) this.level(), this.getX(), this.getY(), this.getZ(), new HashSet<>(), livingEntity.getYRot(),livingEntity.getXRot());

                    Vec3 to = livingEntity.position();

                    double dist = from.distanceTo(to);

                    if (dist < 60){
                        BossUtil.backtrackTrail(this.level(), from, livingEntity.getId());
                    }

                    this.remove(RemovalReason.DISCARDED);
                }
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder){
        super.defineSynchedData(builder);
        builder.define(BACKTRACK_TIME, 0);
    }

    public int getBacktrackTime(){
        return this.entityData.get(BACKTRACK_TIME);
    }

    public BacktrackEntity getNextBacktrack(){
        return this.nextBacktrack;
    }

    private void updateNextBacktrack(){
        this.nextBacktrack = null;
        Entity owner = this.getOwner();
        if (owner == null) return;

        int time = this.getBacktrackTime();
        for (var candidate : FDTargetFinder.getEntitiesInSphere(BacktrackEntity.class, this.level(), this.position(), 100, other -> {
            return other.getOwner() == owner && other.getBacktrackTime() > time;
        })){
            if (this.nextBacktrack == null || candidate.getBacktrackTime() < this.nextBacktrack.getBacktrackTime()){
                this.nextBacktrack = candidate;
            }
        }
    }

    @Override
    public boolean isCurrentlyGlowing() {
        return true;
    }

    @Override
    public boolean syncsOwner() {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.autoLoad(tag);
        this.entityData.set(BACKTRACK_TIME, this.backtrackTime);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.autoSave(tag);
    }

}
