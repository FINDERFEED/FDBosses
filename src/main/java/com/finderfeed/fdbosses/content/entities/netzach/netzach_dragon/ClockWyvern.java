package com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon;

import com.finderfeed.fdbosses.content.entities.netzach.INetzachBossBuddy;
import com.finderfeed.fdbosses.BossUtil;
import com.finderfeed.fdbosses.client.BossParticles;
import com.finderfeed.fdbosses.client.particles.arc_preparation_particle.ArcAttackPreparationParticleOptions;
import com.finderfeed.fdbosses.client.particles.smoke_particle.PixelatedSmokeParticleOptions;
import com.finderfeed.fdbosses.client.particles.vanilla_like.SpriteParticleOptions;
import com.finderfeed.fdbosses.content.entities.netzach.backtrack_entity.BacktrackEntity;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon.clock_o_ball.ClockWyvernClockOBall;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon.navigation.ClockWyvernNavigation;
import com.finderfeed.fdbosses.content.util.HorizontalCircleRandomDirections;
import com.finderfeed.fdbosses.init.BossAnims;
import com.finderfeed.fdbosses.init.BossEntities;
import com.finderfeed.fdbosses.init.BossModels;
import com.finderfeed.fdlib.FDLibCalls;
import com.finderfeed.fdlib.init.FDEDataSerializers;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import com.finderfeed.fdlib.systems.bedrock.animations.Animation;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.AnimationTicker;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.entity.FDMob;
import com.finderfeed.fdlib.systems.bedrock.models.FDModel;
import com.finderfeed.fdlib.systems.entity.action_chain.AttackAction;
import com.finderfeed.fdlib.systems.entity.action_chain.AttackChain;
import com.finderfeed.fdlib.systems.entity.action_chain.AttackInstance;
import com.finderfeed.fdlib.systems.entity.action_chain.AttackOptions;
import com.finderfeed.fdlib.systems.shake.FDShakeData;
import com.finderfeed.fdlib.systems.shake.PositionedScreenShakePacket;
import com.finderfeed.fdlib.util.FDTargetFinder;
import com.finderfeed.fdlib.util.ProjectileMovementPath;
import com.finderfeed.fdlib.util.client.particles.FDBlockParticleOptions;
import com.finderfeed.fdlib.util.client.particles.ball_particle.BallParticleOptions;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.finderfeed.fdlib.util.rendering.FDEasings;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.UUID;

public class ClockWyvern extends FDMob implements AutoSerializable, INetzachBossBuddy {

    public static final EntityDataAccessor<Vec3> WYVERN_RAY_TARGET = SynchedEntityData.defineId(ClockWyvern.class, FDEDataSerializers.VEC3.get());

    public static final String MAIN = "main";
    public static final String TURNING = "turning";

    public static final float SLAM_RADIUS = 7.5f;
    public static final float SMACK_ATTACK_RADIUS = 3f;

    public static final String DO_NOTHING = "do_nothing";
    public static final String FLY_UP_AND_SLAM = "fly_up_and_slam";
    public static final String FLY_UP_AND_SLAM_SPAWN = "fly_up_and_slam_spawn";
    public static final String SMACK_EARTH = "smack_earth";
    public static final String TIMED_RAY_ATTACK = "delayed_ray_attack";
    public static final String CLOCK_O_BALLS = "clock_o_balls";

    public static FDModel serverAnimatedModel;
    public static FDModel animatedModel;
    public static FDModel model;

    public static FDModel getAnimatedModel(){
        if (animatedModel == null){
            animatedModel = new FDModel(BossModels.CLOCK_WYVERN.get());
        }
        return animatedModel;
    }

    public static FDModel getServerAnimatedModel(){
        if (serverAnimatedModel == null){
            serverAnimatedModel = new FDModel(BossModels.CLOCK_WYVERN.get());
        }
        return serverAnimatedModel;
    }

    public static FDModel getModel(){
        if (model == null){
            model = new FDModel(BossModels.CLOCK_WYVERN.get());
        }
        return model;
    }

    private AttackChain attackChain;

    @SerializableField
    private UUID chargingSpotAlive = null;

    @SerializableField
    private int stunnedTime = -1;

    @SerializableField
    private Vec3 spawnPos;

    @SerializableField
    private int spawningTicker = 30;

    @SerializableField
    private boolean smackEarthLeft = false;

    public static ClockWyvern summon(Level level, Vec3 summonPos, Vec3 spawnPos, Vec3 look){
        ClockWyvern wyvern = new ClockWyvern(BossEntities.CLOCK_WYVERN.get(), level);
        look = look.multiply(1,0,1).add(0.001,0,0).normalize();
        wyvern.spawnPos = spawnPos;
        wyvern.setPos(summonPos);
        wyvern.lookAt(EntityAnchorArgument.Anchor.FEET, summonPos.add(look.scale(100)));

        wyvern.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_FLY_IN.get())
                .nextAnimation(AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE.get()).build())
                .build());

        level.addFreshEntity(wyvern);
        return wyvern;
    }

    public ClockWyvern(EntityType<? extends FDMob> type, Level level) {
        super(type, level);
        if (animatedModel == null){
            animatedModel = new FDModel(BossModels.CLOCK_WYVERN.get());
            serverAnimatedModel = new FDModel(BossModels.CLOCK_WYVERN.get());
            model = new FDModel(BossModels.CLOCK_WYVERN.get());
        }

        this.moveControl = new ClockWyvernMoveControl(this);
        this.navigation = new ClockWyvernNavigation(this, level);
        this.navigation.setCanFloat(true);

        attackChain = new AttackChain(level.random);
        attackChain.registerAttack(DO_NOTHING, (e) -> this.doNothing(e, 60));
        attackChain.registerAttack(FLY_UP_AND_SLAM, (inst) -> this.flyUpAndSlamAttack(inst, null));
        attackChain.registerAttack(FLY_UP_AND_SLAM_SPAWN, (inst) -> this.flyUpAndSlamAttack(inst, spawnPos));
        attackChain.registerAttack(TIMED_RAY_ATTACK, this::timedRayAttack);
        attackChain.registerAttack(SMACK_EARTH, this::smackEarthAttack);
        attackChain.registerAttack(CLOCK_O_BALLS, this::clockOBalls);
        
        attackChain
                .attackListener(attack -> this.isStunned() ? AttackAction.WAIT : AttackAction.PROCEED)
                .addAttack(1, SMACK_EARTH)
                .addAttack(2, FLY_UP_AND_SLAM)
                .addAttack(3, CLOCK_O_BALLS)
                .addAttack(4, FLY_UP_AND_SLAM_SPAWN)
                .addAttack(5, TIMED_RAY_ATTACK)

                .addAttack(6, FLY_UP_AND_SLAM)
                .addAttack(7, AttackOptions.builder()
                        .addAttack(CLOCK_O_BALLS)
                        .addAttack(SMACK_EARTH)
                        .build())
                .addAttack(8, FLY_UP_AND_SLAM_SPAWN)
                .addAttack(9, TIMED_RAY_ATTACK);

        this.getAnimationSystem().setAnimationsApplyListener(this::onAnimationsApply);
        this.lookControl = new ClockWyvernLookControl(this);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isDeadOrDying()) return;

        if (!this.level().isClientSide){

            this.getAnimationSystem().startAnimation("GEARS", AnimationTicker.builder(BossAnims.CLOCK_WYVERN_SPINNING_GEARS.get())
                    .setTransitionTime(5)
                    .build());
            var target = this.getTarget();
            if (target == null || target instanceof ServerPlayer || !target.isAlive() || this.distanceTo(target) > 100){
                this.setTarget(this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), 100, false));
            }
            if (this.spawningTicker > 0){
                this.wyvernFlyIn();
                this.spawningTicker--;
            }else if (this.stunnedTime == -1){
                this.attackChain.tick();
            }else{
                this.tickStunned();
            }
            this.setYRot(this.yBodyRot);
        }else{
            this.rotationAnimations();
            this.chargeTimedRayAttackBallParticles();
        }

    }

    @Override
    public boolean hurt(DamageSource source, float damage){
        damage = this.stunnedTime == -1 ? damage * 0.1f : damage;


        boolean result = super.hurt(source, damage);

        if (!level().isClientSide && result){
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 2f ,0.8f);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.MACE_SMASH_AIR, SoundSource.HOSTILE, 2f ,0.8f);
        }

        return result;
    }

    private void playStunAnimation(int startTime){
        var stun = BossAnims.CLOCK_WYVERN_STUNNED.get();

        if (this.getAnimationSystem().getTickerAnimation(MAIN) != stun){
            this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(stun)
                    .setInFadeTime(5)
                    .startTime(startTime)
                    .build());
        }
    }

    private void tickStunned(){
        this.playStunAnimation(this.stunnedTime);
        this.stunnedTime++;
        if (this.stunnedTime >= 300){
            this.stunnedTime = -1;
            this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE)
                    .setTransitionTime(5)
                    .build());
        }
    }

    @Override
    protected void tickDeath(){
        this.deathTime++;
        if (!this.level().isClientSide){
            if (this.deathTime == 1){
                this.stunExplosion();
                if (this.isChargingSpotAlive()){
                    this.destroyChargingSpot();
                    this.cancelBacktrack();
                }
            }
            this.playStunAnimation(this.deathTime - 1);
            if (this.deathTime >= BossAnims.CLOCK_WYVERN_STUNNED.get().getAnimTime()){
                BossUtil.clockWyvernDisappear(this.level(), this.position(), this.getId());
                this.remove(RemovalReason.KILLED);
            }
        }
    }

    private int chaseTicker;

    private boolean smackEarthAttack(AttackInstance inst){
        int attackCount = 3;
        var target = this.getTarget();
        int localStage = inst.stage % 2;
        int tick = inst.tick;

        if (localStage == 0){
            this.chaseTicker++;
            if (target == null || this.chaseTicker > 200){
                this.chaseTicker = 0;
                this.getNavigation().stop();
                this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE.get())
                        .setTransitionTime(5)
                        .build());
                return true;
            }

            Vec3 between = target.position().subtract(this.position()).multiply(1,0,1);
            double distance = between.length();
            this.getLookControl().setLookAt(target);

            if (distance > 3.3 || Math.abs(target.getY() - this.getY()) > 2){

                if (this.getDeltaMovement().length() > 0.2f){
                    this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_WALK.get())
                            .setLoopMode(Animation.LoopMode.LOOP)
                            .setSpeed(6f)
                            .build());
                }else{
                    this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE.get())
                            .build());
                }


                this.getNavigation().moveTo(target, 0.7f);
            }else{
                this.getNavigation().stop();
                this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
                this.smackEarthLeft = !this.smackEarthLeft;
                this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(this.smackEarthLeft ? BossAnims.CLOCK_WYVERN_SMACK_EARTH_LEFT.get() : BossAnims.CLOCK_WYVERN_SMACK_EARTH_RIGHT.get())
                        .important()
                        .build());
                inst.nextStage();
            }
        }else{
            this.chaseTicker = 0;
            this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
            if (target != null){
                int stopLookingAtTime = 5;
                if (tick < stopLookingAtTime){
                    this.getLookControl().setLookAt(target);
                }else if (tick == stopLookingAtTime){
                    this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
                    this.yBodyRot = this.getYRot();
                }
            }

            if (tick == 15){
                Vec3 impactPos = this.position().add(new Vec3(this.smackEarthLeft ? -0.4 : 0.4, 0.14, 3.27).yRot(-(float) Math.toRadians(this.getYRot())));

                Vec3 base = impactPos.add(0, -3, 0);
                Vec3 forward = new Vec3(0, 0, 1).yRot(-(float) Math.toRadians(this.getYRot()));
                var targets = new HashSet<>(FDTargetFinder.getEntitiesInCylinder(LivingEntity.class, this.level(),
                        base, 6f, SMACK_ATTACK_RADIUS, entity -> !(entity instanceof INetzachBossBuddy)));

                targets.addAll(FDTargetFinder.getEntitiesInArc(LivingEntity.class, this.level(), base,
                        new Vec2((float) forward.x, (float) forward.z), FDMathUtil.FPI / 2, 6f, 6f, entity -> !(entity instanceof INetzachBossBuddy)));

                float damage = BossUtil.transformDamage(this.level(), 10f);

                for (var entity : targets){
                    entity.hurt(this.damageSources().mobAttack(this), damage);
                    Vec3 between = entity.position().subtract(impactPos).multiply(1,0,1);

                    double strength = 1.2 + Math.max(0, 1 - between.length() / SMACK_ATTACK_RADIUS) * 1.8;
                    Vec3 speed = between.add(0.01,0,0).normalize().scale(strength).add(0,0.35,0);

                    entity.hasImpulse = true;

                    if (entity instanceof ServerPlayer serverPlayer){
                        FDLibCalls.setServerPlayerSpeed(serverPlayer, speed);
                    }else{
                        entity.setDeltaMovement(speed);
                    }
                }

                BossUtil.clockWyvernSmack(this.level(), impactPos, forward);
                PositionedScreenShakePacket.send((ServerLevel) this.level(), FDShakeData.builder()
                                .frequency(5f)
                                .amplitude(5)
                                .inTime(0)
                                .stayTime(0)
                                .outTime(7).build(), impactPos,
                        60);

                this.level().playSound(null, impactPos.x, impactPos.y, impactPos.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 3f, 1f);
            }
            if (tick >= 30){
                this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE.get())
                        .build());
                inst.nextStage();
                return inst.stage >= attackCount * 2;
            }
        }
        return false;
    }

    private int currentClockOBallAttack;

    private boolean clockOBalls(AttackInstance inst){
        int attackCount = 6;
        float slamRadius = 7.5f;
        int slamImpactTick = 18;
        float clockOBallAnimationSpeed = 1.5f;

        int localStage = inst.stage % 2;
        int tick = inst.tick;
        var target = this.getTarget();

        boolean lostTarget = false;
        if (localStage == 0){

            if (inst.stage == 0 && tick == 0){
                this.currentClockOBallAttack = 0;
            }

            if (target == null){
                lostTarget = true;
            }else if (this.distanceTo(target) <= slamRadius || this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), slamRadius, false) != null){
                this.currentClockOBallAttack = -1;
                this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_SLAM_EARTH)
                        .important()
                        .build());
                this.showSlamPreparation(this.position(), slamRadius, slamImpactTick);
                inst.nextStage();
            }else{
                this.getLookControl().setLookAt(target);
                if (this.looksAtTarget(target, 0.9f)){
                    this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_CLOCK_O_BALL)
                            .important()
                            .setSpeed(clockOBallAnimationSpeed)
                            .setTransitionTime(5)
                            .build());
                    inst.nextStage();
                }
            }

        }else if (localStage == 1){
            if (this.currentClockOBallAttack == -1){
                if (tick + 1 == slamImpactTick){
                    this.slam(slamRadius);
                    this.pushAwayAndDamage(true, slamRadius);
                }
                if (tick >= BossAnims.CLOCK_WYVERN_SLAM_EARTH.get().getAnimTime()){
                    this.currentClockOBallAttack = 0;
                    this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE)
                            .setTransitionTime(5)
                            .build());
                    inst.nextStage();
                }
            }else if (target == null){
                lostTarget = true;
            }else{
                this.getLookControl().setLookAt(target);
                if (tick + 1 == Math.ceil(16 / clockOBallAnimationSpeed)){
                    this.spawnClockOBalls(target, this.currentClockOBallAttack);
                    this.currentClockOBallAttack++;
                    this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE)
                            .setTransitionTime(5)
                            .build());
                }
                if (tick * clockOBallAnimationSpeed >= BossAnims.CLOCK_WYVERN_CLOCK_O_BALL.get().getAnimTime()){
                    inst.nextStage();
                }
            }
        }

        if (lostTarget){
            this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE)
                    .setTransitionTime(5)
                    .build());
        }

        return lostTarget || currentClockOBallAttack >= attackCount;
    }

    private void spawnClockOBalls(Entity target, int type) {
        if (this.level().isClientSide) return;

        Matrix4f transform = this.getModelPartTransformation(
                this, "head", getServerAnimatedModel(), 1
        );

        Vector3f pos = transform.transformPosition(new Vector3f());
        Vec3 worldPos = new Vec3(pos.x, pos.y, pos.z).add(this.position());

        int ballCount = 3 + Math.max(0, type);

        double angleStep = Math.toRadians(15.0);
        double speed = 1;

        Vec3 forward = target.position().add(0, target.getBbHeight() / 2, 0).subtract(worldPos);

        for (int i = 0; i < ballCount; i++) {
            double angle = (i - (ballCount - 1) / 2.0) * angleStep;

            double cos = Math.cos(angle);
            double sin = Math.sin(angle);

            Vec3 direction = new Vec3(
                    forward.x * cos - forward.z * sin,
                    forward.y,
                    forward.x * sin + forward.z * cos
            ).normalize();

            ClockWyvernClockOBall.summon(
                    this,
                    worldPos,
                    direction.scale(speed)
            );
        }
        BossUtil.clockWyvernBreath(this.level(), this.position(), this.getId());
    }

    private boolean looksAtTarget(Entity target, float dot){
        Vec3 between = target.getEyePosition().subtract(this.getEyePosition());
        return between.normalize().dot(this.getLookAngle().normalize()) > dot;
    }

    public void removeBacktrackEntitiesForTarget(){
        var target = this.getTarget();
        if (target == null) return;

        var area = this.getBoundingBox().inflate(40);
        this.level().getEntitiesOfClass(BacktrackEntity.class, area, backtrack -> backtrack.getOwner() == target)
                .forEach(Entity::discard);
    }

    private void stunExplosion(){
        ServerLevel level = (ServerLevel) this.level();
        Vec3 center = this.getBoundingBox().getCenter();
        BossUtil.gearDebrisBurst(level, center, 30);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        PositionedScreenShakePacket.send(level, FDShakeData.builder()
                .frequency(10)
                .amplitude(4f)
                .inTime(0)
                .stayTime(0)
                .outTime(10)
                .build(), center, 40);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2f, 0.75f);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 2f, 0.75f);
    }

    private void cancelBacktrack(){
        if (this.getTarget() instanceof ServerPlayer serverPlayer){
            BossUtil.cancelNetzachBacktrackEffectFor(serverPlayer);
        }
        this.removeBacktrackEntitiesForTarget();
    }

    private boolean timedRayAttack(AttackInstance inst){
        int stage = inst.stage;
        int tick = inst.tick;

        if (this.getTarget() == null){
            this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE.get())
                    .setTransitionTime(5)
                    .build());
            return true;
        }

        if (chargingSpotAlive == null && stage == 1){
            this.stunExplosion();
            this.stunnedTime = 0;
            this.cancelBacktrack();
            return true;
        }

        var chargingSpot = this.getClockWyvernChargingSpot();
        if (chargingSpot != null){
            chargingSpot.feedWatchdog();
        }

        int backtrackTime = 117;

        if (stage == 0) {
            chargingSpotAlive = ClockWyvernChargingSpot.summon(this).getUUID();

            var target = this.getTarget();

            Vec3 groundPos = BossUtil.targetGroundPos(level(), target.position(), 60);
            BacktrackEntity.summon(target, backtrackTime, groundPos);
            this.setWyvernRayTarget(groundPos);

            if (target instanceof ServerPlayer player) {
                BossUtil.netzachBacktrackEffectFor(player, backtrackTime, 40);
            }

            this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_TIMED_RAY_ATTACK)
                    .setTransitionTime(5)
                    .nextAnimation(AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE)
                            .setTransitionTime(5)
                            .build())
                    .build());
            inst.nextStage();
        }else if (stage == 1) {
            this.getLookControl().setLookAt(this.getWyvernRayTarget());
            float p = (float) tick / backtrackTime;
            PositionedScreenShakePacket.send((ServerLevel) level(),FDShakeData.builder()
                    .frequency(4)
                    .amplitude(0.5f * p)
                    .inTime(0)
                    .stayTime(0)
                    .outTime(4)
                    .build(),this.position(),10);
            if (tick > backtrackTime){
                inst.nextStage();
            }
        }else if (stage == 2){

            if (chargingSpot != null){
                chargingSpot.kill();
            }
            chargingSpotAlive = null;

            if (tick < 15){
                PositionedScreenShakePacket.send((ServerLevel) level(),FDShakeData.builder()
                        .frequency(4)
                        .amplitude(2f)
                        .inTime(0)
                        .stayTime(0)
                        .outTime(4)
                        .build(),this.getWyvernRayTarget(),60);
            }
            if (tick > 40){
                return true;
            }
        }

        return false;
    }

    private void chargingSmoke(float p){
        p = FDEasings.easeOut(p);
        for (var direction : new HorizontalCircleRandomDirections(level().random, Math.round(p * 24), 1f)){
            float color = 0.2f + random.nextFloat() * 0.2f;
            float size = 0.5f + random.nextFloat() * 0.5f;
            PixelatedSmokeParticleOptions smoke = PixelatedSmokeParticleOptions.builder()
                    .size(size * p)
                    .color(color, color, color, 0.3f)
                    .lifetime(2,0,13)
                    .minSpeed(0.05f)
                    .friction(0.8f)
                    .build();
            float speed = 0.5f + random.nextFloat();
            level().addParticle(smoke, true, this.getX(), this.getY() + size / 4, this.getZ(),
                    direction.x * speed, direction.y * speed, direction.z * speed
            );
        }
    }

    private void chargeTimedRayAttackBallParticles(){
        var ticker = this.getAnimationSystem().getTicker(ClockWyvern.MAIN);
        if (ticker == null) return;
        var anim = ticker.getAnimation();

        if (anim != BossAnims.CLOCK_WYVERN_TIMED_RAY_ATTACK.get()) return;

        var time = ticker.getTime(0);

        float startTime1 = 25;
        float endTime1 = 100;
        if (time > startTime1 && time < endTime1){

            float p = (time - startTime1) / (endTime1 - startTime1);
            this.chargingSmoke(p);

            Matrix4f t = this.getModelPartTransformation(this, "head", animatedModel, 0);
            Vector3f pos = t.transformPosition(new Vector3f(ClockWyvernRenderer.BALL_OFFSET));
            Vec3 ballCenter = this.position().add(pos.x, pos.y, pos.z);

            SpriteParticleOptions spriteParticleOptions = SpriteParticleOptions.builder(BossParticles.YELLOW_SPARK)
                    .additiveRendering()
                    .lifetime(9)
                    .lightenedUp()
                    .friction(1.18f)
                    .size(0.2f + random.nextFloat() * 0.1f)
                    .xyzRotationSpeed(20 * BossUtil.randomPlusMinus(),0,0)
                    .quadSizeIncreasing()
                    .build();

            for (int i = 0; i < 2; i++){

                Vec3 offs = new Vec3(
                        random.nextFloat() * 2 - 1,
                        random.nextFloat() * 2 - 1,
                        random.nextFloat() * 2 - 1
                ).normalize().scale(2);
                float speed = 0.05f;
                level().addParticle(spriteParticleOptions,
                        true,
                        ballCenter.x + offs.x,
                        ballCenter.y + offs.y,
                        ballCenter.z + offs.z,
                        -offs.x * speed,
                        -offs.y * speed,
                        -offs.z * speed
                );

            }



        }else if (time >= 120 && time <= 135){
            this.chargingSmoke(1);

            Vec3 explosionPos = this.getWyvernRayTarget();

            if (time == 120){
                BallParticleOptions flash = BallParticleOptions.builder()
                        .color(1f,0.8f,0.4f)
                        .scalingOptions(1,0,1)
                        .brightness(2)
                        .size(10f)
                        .build();
                level().addParticle(flash,true,explosionPos.x,explosionPos.y,explosionPos.z,0,0,0);
            }

            BallParticleOptions flash = BallParticleOptions.builder()
                    .color(1f,0.8f,0.4f)
                    .scalingOptions(1,0,1)
                    .brightness(2)
                    .size(3f)
                    .build();
            level().addParticle(flash,true,explosionPos.x,explosionPos.y,explosionPos.z,0,0,0);

            int smokesCount = 20;
            float smokesFriction = 0.8f;

            float maxSize = 2f;
            float minSize = 0.5f;

            for (int i = 0; i < smokesCount; i++){

                float smokeColor = 0.2f - random.nextFloat() * 0.1f;
                float size = minSize + FDEasings.easeIn(random.nextFloat()) * (maxSize - minSize);
                PixelatedSmokeParticleOptions options = PixelatedSmokeParticleOptions.builder()
                        .color(smokeColor, smokeColor, smokeColor, 0.3f)
                        .friction(smokesFriction)
                        .size(size)
                        .minSpeed(0.02f)
                        .lifetime(2, 0,10)
                        .build();

                Vec3 randomDir = new Vec3(1,0,0).yRot(FDMathUtil.FPI * 2 * random.nextFloat());

                float speed = (1 - size / (maxSize - minSize)) * 2;
                level().addParticle(options, true,
                        explosionPos.x,
                        explosionPos.y + size / 4,
                        explosionPos.z,
                        randomDir.x * speed,
                        randomDir.y,
                        randomDir.z * speed
                );

            }

            Vec3 dir = explosionPos.subtract(this.position()).multiply(1,0,1).normalize();

            for (int i = 0; i < 10; i++){
                SpriteParticleOptions spark = SpriteParticleOptions.builder(BossParticles.YELLOW_SPARK)
                        .additiveRendering()
                        .quadSizeDecreasing()
                        .xyzRotation(10 * BossUtil.randomPlusMinus(),0,0)
                        .lifetime(10 + random.nextInt(5))
                        .friction(0.8f)
                        .size(0.3f + random.nextFloat() * 0.5f)
                        .build();

                Vec3 randomDir = new Vec3(1,0,0).yRot(FDMathUtil.FPI * 2 * random.nextFloat());

                float speed = 1f;
                float verticalSpeed = level().random.nextFloat() * 0.7f + 0.2f;
                float circleOffset = 0.5f;
                level().addParticle(spark, true,
                        explosionPos.x,
                        explosionPos.y,
                        explosionPos.z,
                        (randomDir.x + dir.x * circleOffset) * speed,
                        (randomDir.y + dir.y * circleOffset) * speed + verticalSpeed,
                        (randomDir.z + dir.z * circleOffset) * speed
                );

            }

            BlockPos pos = new BlockPos(
                    (int) Math.floor(explosionPos.x),
                    (int) Math.floor(explosionPos.y - 0.5f),
                    (int) Math.floor(explosionPos.z)
            );
            BlockState state = level().getBlockState(pos);

            if (!state.isAir()){
                for (int i = 0; i < 3; i++){
                    FDBlockParticleOptions blockParticleOptions = FDBlockParticleOptions.builder()
                            .quadSizeMultiplier(0.5f + random.nextFloat())
                            .state(state)
                            .lifetime(40)
                            .build();

                    Vec3 randomDir = new Vec3(1,0,0).yRot(FDMathUtil.FPI * 2 * random.nextFloat());

                    float speed = 0.25f + random.nextFloat() * 0.25f;
                    float verticalSpeed = level().random.nextFloat() * 0.25f + 0.2f;
                    float circleOffset = 0.5f;
                    level().addParticle(blockParticleOptions, true,
                            explosionPos.x,
                            explosionPos.y,
                            explosionPos.z,
                            (randomDir.x + dir.x * circleOffset) * speed,
                            (randomDir.y + dir.y * circleOffset) * speed + verticalSpeed,
                            (randomDir.z + dir.z * circleOffset) * speed
                    );

                }
            }
        }
    }

    @SerializableField
    private ProjectileMovementPath flyUpAndSlamPath;

    @SerializableField
    private Vec3 flyUpAndSlamTarget;

    private boolean flyUpAndSlamAttack(AttackInstance attackInstance, Vec3 targetPosOverride){
        if (this.getTarget() == null){
            this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE.get())
                    .setTransitionTime(5)
                    .build());
            this.noPhysics = false;
            return true;
        }

        int stage = attackInstance.stage;
        int tick = attackInstance.tick;

        if (stage == 0){
            flyUpAndSlamTarget = null;
            this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_FLY_AND_SLAM.get())
                    .setTransitionTime(5)
                    .nextAnimation(AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE.get())
                            .setTransitionTime(5)
                            .build())
                    .build());
            if (targetPosOverride == null){
                this.getLookControl().setLookAt(this.getTarget());
            }else{
                this.getLookControl().setLookAt(targetPosOverride);
            }
            if (tick > 13){
                this.noPhysics = true;
                flyUpAndSlamPath = new ProjectileMovementPath(20, false)
                        .addPos(this.position())
                        .addPos(this.position().add(0,20,0))
                ;
                flyUpAndSlamPath.tick(this);
                attackInstance.nextStage();
            }
        }else if (stage == 1){
            if (targetPosOverride == null){
                this.getLookControl().setLookAt(this.getTarget());
            }else{
                this.getLookControl().setLookAt(targetPosOverride);
            }
            this.noPhysics = true;
            if (!flyUpAndSlamPath.isFinished()){
                if (tick == 10 && this.getTarget() != null){
                    Vec3 groundPos = BossUtil.targetGroundPos(level(), this.getTarget().position(), 40);

                    ClipContext clipContext = new ClipContext(this.position(), groundPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty());
                    BlockHitResult result = level().clip(clipContext);

                    flyUpAndSlamTarget = result.getLocation();

                    if (targetPosOverride != null){
                        this.showSlamPreparation(targetPosOverride, SLAM_RADIUS, 20);
                    }else{
                        this.showSlamPreparation(flyUpAndSlamTarget, SLAM_RADIUS, 20);
                    }
                }
                flyUpAndSlamPath.tick(this);
            }else{
                attackInstance.nextStage();
            }
        }else if (stage == 2){
            if (tick >= 7){
                attackInstance.nextStage();
            }
        }else if (stage == 3){
            var target = this.getTarget();
            if (this.distanceTo(target) < 100){

                Vec3 location;

                if (flyUpAndSlamTarget != null){
                    if (targetPosOverride != null){
                        location = targetPosOverride;
                    }else{
                        location = flyUpAndSlamTarget;
                    }
                }else{
                    Vec3 groundPos = BossUtil.targetGroundPos(level(), target.position(), 40);

                    ClipContext clipContext = new ClipContext(this.position(), groundPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty());
                    BlockHitResult result = level().clip(clipContext);

                    location = result.getLocation();
                    if (targetPosOverride != null){
                        location = targetPosOverride;
                    }
                }

                flyUpAndSlamPath = new ProjectileMovementPath(8, false)
                        .addPos(this.position())
                        .addPos(location);
                attackInstance.nextStage();
            }else{
                this.noPhysics = false;
                return true;
            }
        }else if (stage == 4){
            Vec3 pos = this.flyUpAndSlamPath.getPositions().getLast();
            if (targetPosOverride == null){
                this.getLookControl().setLookAt(this.getTarget());
            }else{
                this.getLookControl().setLookAt(targetPosOverride);
            }
            this.noPhysics = true;
            if (!flyUpAndSlamPath.isFinished()){
                flyUpAndSlamPath.tick(this);
            }else{
                this.noPhysics = false;
                this.setDeltaMovement(0, 0, 0);
                this.teleportTo(pos.x, pos.y, pos.z);
                attackInstance.nextStage();
            }
        }else{
            this.noPhysics = false;
            if (tick > 20){
                return true;
            }else if (tick == 1){
                this.slam(SLAM_RADIUS);
                this.pushAwayAndDamage(true, SLAM_RADIUS);
            }
        }
        return false;
    }

    private void wyvernFlyIn(){
        int tick = 30 - this.spawningTicker;
        if (this.spawnPos == null){
            this.spawnPos = this.position();
        }

        if (tick == 0){
            this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_FLY_IN.get())
                    .nextAnimation(AnimationTicker.builder(BossAnims.CLOCK_WYVERN_IDLE.get()).build())
                    .build());

        }else if (tick == 20){
            this.setDeltaMovement(Vec3.ZERO);
            this.slam(SLAM_RADIUS);
            this.pushAwayAndDamage(false, SLAM_RADIUS);

        }
    }

    private void showSlamPreparation(Vec3 location, float radius, int preparationTime){
        for (var direction : new HorizontalCircleRandomDirections(this.random, 4, 0)){
            ArcAttackPreparationParticleOptions options = new ArcAttackPreparationParticleOptions(
                    direction, radius, FDMathUtil.FPI / 4, preparationTime, Math.round(preparationTime * 0.25f), 10,
                    1f, 0.8f, 0.2f, 0.2f);
            FDLibCalls.sendParticles((ServerLevel) this.level(), options, location.add(0,0.05,0), 120);
        }
    }

    private void pushAwayAndDamage(boolean doDamage, float radius){
        float damage = BossUtil.transformDamage(this.level(), 10f);

        for (var target : FDTargetFinder.getEntitiesInSphere(LivingEntity.class, this.level(), this.position(), radius, entity -> !(entity instanceof INetzachBossBuddy))){
            if (doDamage){
                target.hurt(this.damageSources().mobAttack(this), damage);
            }
            Vec3 between = target.position().subtract(this.position());
            double strength = 1.4 + (1 - between.length() / radius) * 2.6;
            Vec3 speed = between.add(0.01,0,0).multiply(1,0,1).normalize().scale(strength).add(0,0.5,0);
            target.hasImpulse = true;
            if (target instanceof ServerPlayer serverPlayer){
                FDLibCalls.setServerPlayerSpeed(serverPlayer, speed);
            }else{
                target.setDeltaMovement(speed);
            }
        }
    }

    private void rotationAnimations(){
        var mainAnimation = this.getAnimationSystem().getTickerAnimation(MAIN);
        if (mainAnimation == BossAnims.CLOCK_WYVERN_IDLE.get() || mainAnimation == BossAnims.CLOCK_WYVERN_CLOCK_O_BALL.get()){
            float rot = yRotO - this.getYRot();
            float terminalRotation = 0.2f;
            if (rot > terminalRotation){
                this.getAnimationSystem().startAnimation(TURNING, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_TURN_LEFT)
                        .setLoopMode(Animation.LoopMode.ONCE)
                        .setTransitionTime(5)
                        .build());
            }else if (rot < -terminalRotation){
                this.getAnimationSystem().startAnimation(TURNING, AnimationTicker.builder(BossAnims.CLOCK_WYVERN_TURN_RIGHT)
                        .setTransitionTime(5)
                        .setLoopMode(Animation.LoopMode.ONCE)
                        .build());
            }
        }
    }

    public float getAlpha(float partialTick){

        if (tickCount == 0){
            return 0;
        }

        float spawnAlpha = Mth.clamp((this.tickCount + partialTick) / 5f, 0, 1);
        if (this.deathTime == 0) return spawnAlpha;

        float progress = Mth.clamp((this.deathTime + partialTick) / BossAnims.CLOCK_WYVERN_STUNNED.get().getAnimTime(), 0, 1);
        return Math.min(spawnAlpha, Mth.lerp(progress, 1f, 0.4f));
    }

    private void onAnimationsApply(FDModel fdModel, Float pticks) {
        var ticker = this.getAnimationSystem().getTicker(MAIN);
        if (ticker != null && ticker.getAnimation() == BossAnims.CLOCK_WYVERN_FLY_AND_SLAM.get()){
            float time = ticker.getTime(pticks);
            float startTime = 2.0f * 20;
            float endTime = 3f * 20;
            float p = Mth.clamp((time - startTime) / (endTime - startTime), 0, 1);
            if (p >= 0){
                float sqHill = FDEasings.squareHill(p);
                float xrot = this.getViewXRot(pticks);
                this.getAnimationSystem().setVariable("variable.body_rotation", sqHill * xrot);
            }
        }else{
            this.getAnimationSystem().setVariable("variable.body_rotation", 0);
        }
    }

    private boolean doNothing(AttackInstance inst, int time){
        return inst.tick > time;
    }

    private void slam(float radius){
        BossUtil.clockWyvernSlam(this.level(), this.position(), radius);
        level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 4f, 1f);
        PositionedScreenShakePacket.send((ServerLevel) level(), FDShakeData.builder()
                .frequency(10)
                .amplitude(10f)
                .inTime(0)
                .stayTime(0)
                .outTime(10)
                .build(),this.position(),40);

    }

    public void setWyvernRayTarget(Vec3 pos){
        this.entityData.set(WYVERN_RAY_TARGET, pos);
    }

    public Vec3 getWyvernRayTarget(){
        return this.entityData.get(WYVERN_RAY_TARGET);
    }

    public ClockWyvernChargingSpot getClockWyvernChargingSpot(){
        if (((ServerLevel)level()).getEntity(chargingSpotAlive) instanceof ClockWyvernChargingSpot chargingSpot){
            return chargingSpot;
        }
        return null;
    }

    public void destroyChargingSpot(){
        var spot = this.getClockWyvernChargingSpot();
        if (spot != null){
            spot.kill();
        }
        chargingSpotAlive = null;
    }

    public boolean isChargingSpotAlive() {
        return chargingSpotAlive != null;
    }

    public boolean isStunned(){
        return stunnedTime >= 0;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float scale) {
        return this.getPassengerOffset();
    }

    public Vec3 getPassengerOffset(){
        var model = this.level().isClientSide ? ClockWyvern.getAnimatedModel() : ClockWyvern.getServerAnimatedModel();

        return FDMathUtil.vector3fToVec3(
                this.getModelPartPosition(this, "saddle", model)
        );
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(WYVERN_RAY_TARGET, Vec3.ZERO);
    }

    @Override
    protected BodyRotationControl createBodyControl() {
        return new ClockWyvernBodyRotationControl(this);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.autoSave(tag);
        Vec3 rayTarget = this.getWyvernRayTarget();
        tag.putDouble("ray_target_x", rayTarget.x);
        tag.putDouble("ray_target_y", rayTarget.y);
        tag.putDouble("ray_target_z", rayTarget.z);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.autoLoad(tag);
        this.spawningTicker = Mth.clamp(this.spawningTicker, 0, 40);
        if (this.spawnPos == null){
            this.spawnPos = this.position();
        }
        this.setWyvernRayTarget(new Vec3(
                tag.getDouble("ray_target_x"),
                tag.getDouble("ray_target_y"),
                tag.getDouble("ray_target_z")
        ));
    }

    @Override
    public int getHeadRotSpeed() {
        return 10;
    }

}
