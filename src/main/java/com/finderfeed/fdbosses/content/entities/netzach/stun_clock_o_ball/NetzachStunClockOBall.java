package com.finderfeed.fdbosses.content.entities.netzach.stun_clock_o_ball;

import com.finderfeed.fdbosses.content.entities.netzach.INetzachBossBuddy;
import com.finderfeed.fdbosses.BossUtil;
import com.finderfeed.fdbosses.content.entities.FDOwnableEntity;
import com.finderfeed.fdbosses.content.entities.netzach.NetzachEntity;
import com.finderfeed.fdbosses.init.BossEntities;
import com.finderfeed.fdbosses.init.BossSounds;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import com.finderfeed.fdlib.systems.shake.DefaultShakePacket;
import com.finderfeed.fdlib.systems.shake.FDShakeData;
import com.finderfeed.fdlib.systems.trails.FDTrailDataGenerator;
import com.finderfeed.fdlib.util.rendering.FDEasings;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class NetzachStunClockOBall extends FDOwnableEntity implements AutoSerializable {

    private static final float IMPACT_DAMAGE = 1f;

    @SerializableField
    private UUID targetId;

    @SerializableField
    private boolean reflected;

    @SerializableField
    private int flightTicks;

    final FDTrailDataGenerator<NetzachStunClockOBall> trail;

    public NetzachStunClockOBall(EntityType<?> type, Level level) {
        super(type, level);
        this.trail = level.isClientSide ? new FDTrailDataGenerator<>(Entity::getPosition, 4, 0.01f) : null;
    }

    public static NetzachStunClockOBall summon(LivingEntity owner, LivingEntity target, Vec3 pos, Vec3 initialDirection){
        var ball = new NetzachStunClockOBall(BossEntities.NETZACH_STUN_CLOCK_O_BALL.get(), owner.level());
        ball.setOwner(owner);
        ball.targetId = target.getUUID();
        ball.setPos(pos);
        ball.setDeltaMovement(initialDirection.normalize());
        owner.level().addFreshEntity(ball);
        return ball;
    }

    @Override
    public void tick(){
        super.tick();
        if (!this.level().isClientSide){
            Entity target = this.reflected ? this.getOwner() : this.getOriginalTarget();
            if (target == null || !target.isAlive()){
                this.discard();
                return;
            }

            Vec3 targetPos = target.getBoundingBox().getCenter();
            Vec3 toTarget = targetPos.subtract(this.position());
            if (toTarget.lengthSqr() < 0.75f){
                if (this.reflected && target instanceof NetzachEntity netzach){
                    netzach.netzachReflectedClockOBall();
                }else if (!(target instanceof INetzachBossBuddy)){
                    Entity attacker = this.reflected ? this.getOriginalTarget() : this.getOwner();
                    target.hurt(this.damageSources().indirectMagic(this, attacker), IMPACT_DAMAGE);
                }
                BossUtil.clockOBallExplosion(this.level(), targetPos);
                this.discard();
                return;
            }

            this.flightTicks++;
            this.steerTowards(toTarget.normalize());
        }

        this.setPos(this.position().add(this.getDeltaMovement()));
        if (this.level().isClientSide){
            this.trail.tick(this);
        }
    }

    private Entity getOriginalTarget(){
        return this.targetId == null ? null : ((ServerLevel)this.level()).getEntity(this.targetId);
    }

    private void steerTowards(Vec3 direction){
        Vec3 forward = this.getDeltaMovement().normalize();
        double alignment = Math.clamp(forward.dot(direction), -1, 1);
        if (forward.lengthSqr() == 0 || alignment >= 1){
            this.setDeltaMovement(direction);
            return;
        }

        Vec3 tangent = direction.subtract(forward.scale(alignment)).normalize();
        if (tangent.lengthSqr() == 0){
            Vec3 reference = Math.abs(forward.y) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
            tangent = forward.cross(reference).normalize();
        }
        float turn = FDEasings.easeOut(Math.clamp(this.flightTicks / 100f, 0f, 1f));
        double angle = Math.acos(alignment) * turn;
        this.setDeltaMovement(forward.scale(Math.cos(angle)).add(tangent.scale(Math.sin(angle))));
    }

    @Override
    public boolean isPickable(){
        return true;
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker){
        if (!this.level().isClientSide){
            if (!this.reflected && attacker instanceof Player player && player.getUUID().equals(this.targetId)){
                if (player.getMainHandItem().getItem() instanceof TieredItem && player.getAttackStrengthScale(0f) > 0.2f){
                    this.reflect();
                }
                player.resetAttackStrengthTicker();
            }
        }
        return true;
    }

    private void reflect(){
        this.reflected = true;
        this.flightTicks = 0;
        this.setDeltaMovement(this.getDeltaMovement().scale(-1));
        this.hurtMarked = true;
        Vec3 pos = this.getBoundingBox().getCenter();
        BossUtil.netzachQteParry(this.level(), pos);
        this.level().playSound(null, pos.x, pos.y, pos.z, BossSounds.ATTACK_DING.get(), SoundSource.PLAYERS, 1f, 1f);
        this.level().playSound(null, pos.x, pos.y, pos.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1f, 1f);
        DefaultShakePacket.send((ServerLevel) this.level(), this.position(), 5, FDShakeData.builder()
                .frequency(20f)
                .amplitude(0.5f)
                .inTime(0)
                .stayTime(0)
                .outTime(6)
                .build());
    }

    public boolean isReflected(){
        return this.reflected;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);
        this.autoLoad(tag);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);
        this.autoSave(tag);
    }
}
