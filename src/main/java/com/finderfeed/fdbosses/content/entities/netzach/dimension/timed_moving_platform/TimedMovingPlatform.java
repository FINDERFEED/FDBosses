package com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform;

import com.finderfeed.fdlib.init.FDEDataSerializers;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class TimedMovingPlatform extends Entity implements AutoSerializable {

    public static final EntityDataAccessor<Vec3> FLOAT_TARGET = SynchedEntityData.defineId(TimedMovingPlatform.class, FDEDataSerializers.VEC3.get());

    @SerializableField
    private Vec3 floatTarget;

    protected TimedMovingPlatform(EntityType<?> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    @Override
    protected abstract AABB makeBoundingBox();

    public void setControllerPosition(Vec3 position) {
        this.floatTarget = null;
        this.entityData.set(FLOAT_TARGET, Vec3.ZERO);
        this.setDeltaMovement(Vec3.ZERO);
        this.setPos(position);
    }

    public void platformFloatTo(Vec3 target) {
        this.entityData.set(FLOAT_TARGET, target);
        this.floatTarget = target;
    }

    @Override
    public void tick() {
        super.tick();
        var target = this.getFloatTarget();

        if (target != null) {
            Vec3 b = target.subtract(this.position());
            double length = b.length();
            double sp = Mth.clamp(length, 0, 1);
            b = b.normalize().scale(sp);
            this.setDeltaMovement(b);
            this.setPos(this.position().add(b));
        }else{
            this.setDeltaMovement(Vec3.ZERO);
        }

    }

    private Vec3 getFloatTarget(){
        if (!this.level().isClientSide){
            return this.floatTarget;
        }else{
            Vec3 target = this.getEntityData().get(FLOAT_TARGET);
            if (target.equals(Vec3.ZERO)){
                target = null;
            }
            return target;
        }
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(double x, double y, double z) {
    }

    @Override
    public void push(Vec3 movement) {
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(FLOAT_TARGET, Vec3.ZERO);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        this.autoLoad(tag);
        if (this.floatTarget != null){
            this.entityData.set(FLOAT_TARGET, this.floatTarget);
        }else{
            this.entityData.set(FLOAT_TARGET, Vec3.ZERO);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        this.autoSave(tag);
    }
}
