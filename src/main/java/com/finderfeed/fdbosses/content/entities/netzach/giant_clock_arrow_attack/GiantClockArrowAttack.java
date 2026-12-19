package com.finderfeed.fdbosses.content.entities.netzach.giant_clock_arrow_attack;

import com.finderfeed.fdbosses.content.entities.netzach.INetzachBossBuddy;
import com.finderfeed.fdbosses.BossUtil;
import com.finderfeed.fdbosses.client.BossParticles;
import com.finderfeed.fdbosses.client.particles.vanilla_like.SpriteParticleOptions;
import com.finderfeed.fdbosses.client.particles.arc_preparation_particle.ArcAttackPreparationParticleOptions;
import com.finderfeed.fdbosses.content.util.HorizontalCircleRandomDirections;
import com.finderfeed.fdbosses.init.BossEntities;
import com.finderfeed.fdbosses.init.BossModels;
import com.finderfeed.fdlib.systems.bedrock.models.FDModel;
import com.finderfeed.fdlib.systems.shake.FDShakeData;
import com.finderfeed.fdlib.systems.shake.PositionedScreenShakePacket;
import com.finderfeed.fdlib.util.FDTargetFinder;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class GiantClockArrowAttack extends Entity {

    private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(GiantClockArrowAttack.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> PREPARATION_TICKS = SynchedEntityData.defineId(GiantClockArrowAttack.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> DIRECTION = SynchedEntityData.defineId(GiantClockArrowAttack.class, EntityDataSerializers.VECTOR3);

    public static final int FALL_TICKS = 5;
    public static final int STAY_TICKS = 20;
    public static final int FADE_OUT_TICKS = 10;
    public static final int LAUNCH_EFFECT_LEAD_TICKS = 5;
    private static final float MODEL_LENGTH = 360 / 16f;

    private static FDModel arrowModel;

    private boolean squareSector;
    private float damage = 10;
    
    private final float roll;

    public GiantClockArrowAttack(EntityType<?> type, Level level){
        super(type, level);
        this.noCulling = true;
        this.roll = level.isClientSide ? this.random.nextFloat() * 360 : 0;
    }

    public static FDModel getArrowModel(){
        if (arrowModel == null){
            arrowModel = new FDModel(BossModels.CLOCK_ATTACK_ARROW.get());
        }
        return arrowModel;
    }

    public static GiantClockArrowAttack summon(Level level, Vec3 position, Vec3 direction, float radius, int preparationTicks, float damage){
        return summon(level, position, direction, radius, preparationTicks, damage, false);
    }

    public static GiantClockArrowAttack summon(Level level, Vec3 position, Vec3 direction, float radius, int preparationTicks, float damage, boolean squareSector){
        var attack = new GiantClockArrowAttack(BossEntities.GIANT_CLOCK_ARROW_ATTACK.get(), level);
        attack.squareSector = squareSector;
        attack.setPos(position);
        attack.entityData.set(RADIUS, radius);
        attack.entityData.set(PREPARATION_TICKS, preparationTicks);
        attack.entityData.set(DIRECTION, direction.normalize().toVector3f());
        attack.damage = damage;
        level.addFreshEntity(attack);
        return attack;
    }

    @Override
    public void tick(){
        super.tick();
        if (this.level().isClientSide){
            if (this.tickCount == 1 && this.getPreparationTicks() > 0){
                this.showPreparation();
            }else if (this.tickCount == this.getPreparationTicks() - LAUNCH_EFFECT_LEAD_TICKS){
                this.showLaunchEffect();
            }else if (this.tickCount == this.getImpactTick() - 1){
                var crack = SpriteParticleOptions.builder(BossParticles.RADIAL_EARTH_CRACK_POINTED)
                        .particleLookDirection(0, 1, 0)
                        .size(this.getRadius() * 3)
                        .xyzRotation(0, random.nextFloat() * 360, 0)
                        .alphaDecreasing()
                        .lifetime(STAY_TICKS + FADE_OUT_TICKS)
                        .build();
                this.level().addParticle(crack, true, this.getX(), this.getY() + 0.01, this.getZ(), 0, 0, 0);
            }
        }else{
            if (this.tickCount == this.getImpactTick()){
                this.impact();
            }else if (this.tickCount >= this.getImpactTick() + STAY_TICKS + FADE_OUT_TICKS){
                this.discard();
            }
        }
    }

    private void showPreparation(){
        int ticks = this.getPreparationTicks();
        Vec3 pos = this.position().add(0, 0.05, 0);
        for (var direction : new HorizontalCircleRandomDirections(this.random, 4, 0)){
            var options = new ArcAttackPreparationParticleOptions(direction, this.getRadius(), FDMathUtil.FPI / 4,
                    ticks, Math.round(ticks * 0.25f), 10, 1f, 0.8f, 0.2f, 0.2f);
            this.level().addParticle(options, true, pos.x, pos.y, pos.z, 0, 0, 0);
        }
    }

    private void showLaunchEffect(){
        Vec3 pos = this.position().add(this.getAttackDirection().scale(this.getLaunchDistance()));
        var options = SpriteParticleOptions.builder(BossParticles.ELECTRIC_STRIKE)
                .lifetime(8)
                .size(16)
                .lightenedUp()
                .build();
        this.level().addParticle(options, true, pos.x, pos.y, pos.z, 0, 0, 0);
    }

    public float getLaunchDistance(){
        return MODEL_LENGTH * (this.getRadius() / 3.5f);
    }

    private void impact(){
        this.dealDamage();
        BossUtil.giantClockArrowImpact(this.level(), this.position(), this.getRadius());
        PositionedScreenShakePacket.send((ServerLevel) this.level(), FDShakeData.builder()
                .frequency(5f)
                .amplitude(2)
                .inTime(0)
                .stayTime(0)
                .outTime(7).build(), this.position(),
                60);
        level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 4f, random.nextFloat() * 0.2f + 0.8f);
    }

    private void dealDamage(){
        float radius = this.getRadius();

        List<LivingEntity> targets;

        if (this.squareSector){
            var area = new AABB(-radius, 0, -radius, radius, 5, radius).move(this.position());
            targets = this.level().getEntitiesOfClass(LivingEntity.class, area, e -> !(e instanceof INetzachBossBuddy) && area.contains(e.position()));
        }else{
            targets = FDTargetFinder.getEntitiesInCylinder(LivingEntity.class, this.level(), this.position(), 5, radius, e -> !(e instanceof INetzachBossBuddy));
        }

        for (var target : targets){
            target.hurt(this.damageSources().magic(), this.damage);
        }
    }

    public float getRadius(){
        return this.entityData.get(RADIUS);
    }

    public int getPreparationTicks(){
        return this.entityData.get(PREPARATION_TICKS);
    }

    public int getImpactTick(){
        return this.getPreparationTicks() + FALL_TICKS;
    }

    public Vec3 getAttackDirection(){
        return FDMathUtil.vector3fToVec3(this.entityData.get(DIRECTION));
    }

    public float getRoll(){
        return this.roll;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance){
        return distance < 256 * 256;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder){
        builder.define(RADIUS, 6f);
        builder.define(PREPARATION_TICKS, 40);
        builder.define(DIRECTION, new Vector3f(0, 1, 0));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag){
        this.squareSector = tag.getBoolean("square_sector");
        this.entityData.set(RADIUS, tag.getFloat("radius"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag){
        tag.putBoolean("square_sector", this.squareSector);
        tag.putFloat("radius", this.getRadius());
    }
}
