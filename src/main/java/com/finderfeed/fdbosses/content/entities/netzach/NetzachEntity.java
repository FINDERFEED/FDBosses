package com.finderfeed.fdbosses.content.entities.netzach;

import com.finderfeed.fdbosses.BossClientPackets;
import com.finderfeed.fdbosses.BossUtil;
import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdbosses.client.BossParticles;
import com.finderfeed.fdbosses.client.netzach_charging_up.NetzachChargingUpEffectHandler;
import com.finderfeed.fdbosses.client.particles.entity_ghost.EntityGhostParticleOptions;
import com.finderfeed.fdbosses.client.particles.square_preparation_particle.RectanglePreparationParticleOptions;
import com.finderfeed.fdbosses.client.particles.vanilla_like.SpriteParticleOptions;
import com.finderfeed.fdbosses.content.entities.base.BossSpawnerContextAssignable;
import com.finderfeed.fdbosses.content.entities.base.BossSpawnerEntity;
import com.finderfeed.fdbosses.content.entities.netzach.backtrack_entity.BacktrackEntity;
import com.finderfeed.fdbosses.content.entities.netzach.clock_attack.ClockAttack;
import com.finderfeed.fdbosses.content.entities.netzach.eternity_spirit_pod.NetzachEternitySpiritPod;
import com.finderfeed.fdbosses.content.entities.netzach.giant_clock_arrow_attack.GiantClockArrowAttack;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_barrier.NetzachBarrier;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_cane_attack.NetzachCaneAttack;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_cane_attack.NetzachCaneVisualStrike;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_clock_pendulum.NetzachClockPendulum;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon.ClockWyvern;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_gear_crush.NetzachGearCrushAttack;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_ghost_crush.NetzachGhostCrush;
import com.finderfeed.fdbosses.content.entities.netzach.qte.NetzachQteAttack;
import com.finderfeed.fdbosses.content.entities.netzach.periodic_sector_attack.PeriodicSectorAttack;
import com.finderfeed.fdbosses.content.entities.netzach.sector_attack.SectorAttack;
import com.finderfeed.fdbosses.content.entities.netzach.time_stabilizer.TimeStabilizer;
import com.finderfeed.fdbosses.content.entities.netzach.train_attack.TrainAttack;
import com.finderfeed.fdbosses.content.entities.netzach.train_attack.FullTrainAttackPatterns;
import com.finderfeed.fdbosses.content.util.AttackDecider;
import com.finderfeed.fdbosses.content.util.top_down_camera.TopDownCameraPacket;
import com.finderfeed.fdbosses.init.BossAnims;
import com.finderfeed.fdbosses.init.BossEffects;
import com.finderfeed.fdbosses.init.BossEntities;
import com.finderfeed.fdbosses.init.BossItems;
import com.finderfeed.fdbosses.init.BossModels;
import com.finderfeed.fdbosses.init.BossSounds;
import com.finderfeed.fdbosses.packets.SlamParticlesPacket;
import com.finderfeed.fdlib.FDHelpers;
import com.finderfeed.fdlib.FDLibCalls;
import com.finderfeed.fdlib.FDClientHelpers;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.AnimationTicker;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.entity.FDMob;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.model_system.attachments.BaseModelAttachmentData;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.model_system.attachments.instances.item_stack.ItemStackAttachmentData;
import com.finderfeed.fdlib.systems.bedrock.models.FDModel;
import com.finderfeed.fdlib.systems.entity.action_chain.AttackAction;
import com.finderfeed.fdlib.systems.entity.action_chain.AttackChain;
import com.finderfeed.fdlib.systems.entity.action_chain.AttackInstance;
import com.finderfeed.fdlib.systems.entity.action_chain.AttackOptions;
import com.finderfeed.fdlib.systems.shake.FDShakeData;
import com.finderfeed.fdlib.systems.shake.PositionedScreenShakePacket;
import com.finderfeed.fdlib.util.FDTargetFinder;
import com.finderfeed.fdlib.util.ProjectileMovementPath;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.finderfeed.fdlib.util.rendering.FDEasings;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import com.finderfeed.fdbosses.content.entities.netzach.revolver_bullet.NetzachRevolverBullet;
import com.finderfeed.fdbosses.content.entities.netzach.stun_clock_o_ball.NetzachStunClockOBall;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.UUID;
import java.util.List;

public class NetzachEntity extends FDMob implements BossSpawnerContextAssignable, AutoSerializable, INetzachBossBuddy {

    public static final int VISIBILITY_TIME = 3;

    public static final int ARENA_HEIGHT = 40;
    public static final int ARENA_RADIUS = 20;

    public static final EntityDataAccessor<Boolean> SPAWN_GHOSTS = SynchedEntityData.defineId(NetzachEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> VISIBLE = SynchedEntityData.defineId(NetzachEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Float> GRAVITY = SynchedEntityData.defineId(NetzachEntity.class, EntityDataSerializers.FLOAT);

    private static final UUID BAZOOKA_ATTACHMENT = UUID.fromString("1e6688bb-4824-4f37-9c44-c8f185d92874");
    private static final UUID REVOLVER_ATTACHMENT = UUID.fromString("ae6c92fb-14e5-4bab-9ba7-8cb4794e5e9f");
    public static final String MAIN_LAYER = "main";

    public static final String RANDOM_BASIC_ATTACK = "random_basic_attack";
    public static final String ATTACK_SERIES_1 = "attack_series_1";
    public static final String THROW_GEAR = "throw_gear";
    public static final String ROLLING_GEAR = "rolling_gear";
    public static final String BAZOOKA_ATTACK = "bazooka_attack";
    public static final String REVOLVER_ATTACK = "revolver_attack";
    public static final String BASIC_ATTACK = "basic_attack";
    public static final String PUSH_AWAY_ATTACK = "push_away_attack";
    public static final String JUMP_CRUSH = "jump_crush";
    public static final String GEAR_CRUSH = "gear_crush";
    public static final String SIMPLE_PENDULUMS_STRIKE = "simple_pendulums_strike";
    public static final String HARD_PENDULUMS_STRIKE = "hard_pendulums_strike";
    public static final String CLOCK_ATTACK = "clock_attack";
    public static final String CLOCK_ARROW_ATTACKS = "clock_arrow_attacks";
    public static final String CALL_CLOCK_WYVERN = "call_clock_wyvern";
    public static final String SECTOR_ATTACK = "sector_attack";
    public static final String PERIODIC_SECTOR_ATTACK = "periodic_sector_attack";

    public static final String TRAIN_DIRECT_ROWS_A = "train_direct_rows_a";
    public static final String TRAIN_DIRECT_ROWS_B = "train_direct_rows_b";
    public static final String TRAIN_TRACK_MANIA_1 = "train_track_mania_1";
    public static final String TRAIN_TRACK_MANIA_2 = "train_track_mania_2";
    public static final String TRAIN_TRACK_MANIA_3 = "train_track_mania_3";
    public static final String TRAIN_TRACK_MANIA_1_ROTATED_90 = "train_track_mania_1_rotated_90";
    public static final String TRAIN_TRACK_MANIA_2_ROTATED_90 = "train_track_mania_2_rotated_90";
    public static final String TRAIN_TRACK_MANIA_3_ROTATED_90 = "train_track_mania_3_rotated_90";

    public static final String TRAIN_DIRECT_ROWS_A_CLOCK_ARROW = "train_direct_rows_a_clock_arrow";
    public static final String TRAIN_DIRECT_ROWS_B_CLOCK_ARROW = "train_direct_rows_b_clock_arrow";
    public static final String TRAIN_TRACK_MANIA_1_CLOCK_ARROW = "train_track_mania_1_clock_arrow";
    public static final String TRAIN_TRACK_MANIA_2_CLOCK_ARROW = "train_track_mania_2_clock_arrow";
    public static final String TRAIN_TRACK_MANIA_3_CLOCK_ARROW = "train_track_mania_3_clock_arrow";
    public static final String TRAIN_TRACK_MANIA_1_ROTATED_90_CLOCK_ARROW = "train_track_mania_1_rotated_90_clock_arrow";
    public static final String TRAIN_TRACK_MANIA_2_ROTATED_90_CLOCK_ARROW = "train_track_mania_2_rotated_90_clock_arrow";
    public static final String TRAIN_TRACK_MANIA_3_ROTATED_90_CLOCK_ARROW = "train_track_mania_3_rotated_90_clock_arrow";

    public static final String NETZACH_ULTIMATE = "netzach_ultimate";
    public static final String STUN_FIREBALLS = "stun_clock_o_ball_attack";
    public static final String SUPER_STUN_RUSH = "super_stun_rush";
    public static final String DISAPPEAR = "disappear";
    public static final String APPEAR = "appear";

    private Vec3 previousRightLegPosition;
    private Vec3 previousLeftLegPosition;
    private float legSparkRemainder;

    private int visibilityTicks = 10;

    private static FDModel clientModel;
    private static FDModel serverModel;

    public AttackChain attackChain;

    public static FDModel getClientModel() {
        if (clientModel == null) {
            clientModel = new FDModel(BossModels.NETZACH.get());
        }
        return clientModel;
    }

    public static FDModel getServerModel() {
        if (serverModel == null) {
            serverModel = new FDModel(BossModels.NETZACH.get());
        }
        return serverModel;
    }

    @SerializableField
    private Vec3 spawnPos;

    public NetzachEntity(EntityType<? extends Mob> type, Level level) {
        super(type, level);

        AttackOptions<?> aLotOfAttacks = AttackOptions.chainOptionsBuilder()
                .addAttack(RANDOM_BASIC_ATTACK)
                .addAttack(RANDOM_BASIC_ATTACK)
                .addAttack(RANDOM_BASIC_ATTACK)
                .addAttack(RANDOM_BASIC_ATTACK)
                .addAttack(RANDOM_BASIC_ATTACK)
                .addAttack(RANDOM_BASIC_ATTACK)
                .addAttack(RANDOM_BASIC_ATTACK)
                .addAttack(RANDOM_BASIC_ATTACK)
                .addAttack(RANDOM_BASIC_ATTACK)
                .addAttack(SUPER_STUN_RUSH)
                .build();

        AttackOptions<?> randomTrainAndPendulums = AttackOptions.builder()
                .addAttack(TRAIN_DIRECT_ROWS_A)
                .addAttack(TRAIN_DIRECT_ROWS_B)
                .addAttack(TRAIN_TRACK_MANIA_1)
                .addAttack(TRAIN_TRACK_MANIA_2)
                .addAttack(TRAIN_TRACK_MANIA_3)
                .addAttack(TRAIN_TRACK_MANIA_1_ROTATED_90)
                .addAttack(TRAIN_TRACK_MANIA_2_ROTATED_90)
                .addAttack(TRAIN_TRACK_MANIA_3_ROTATED_90)
                .build();

        AttackOptions<?> firstRandom = AttackOptions.builder()
                .addAttack(randomTrainAndPendulums)
                .addAttack(SECTOR_ATTACK)
                .addAttack(PERIODIC_SECTOR_ATTACK)
                .addAttack(HARD_PENDULUMS_STRIKE)
                .build();

        AttackOptions<?> randomTrainAndClockArrows = AttackOptions.builder()
                .addAttack(TRAIN_DIRECT_ROWS_A_CLOCK_ARROW)
                .addAttack(TRAIN_DIRECT_ROWS_B_CLOCK_ARROW)
                .addAttack(TRAIN_TRACK_MANIA_1_CLOCK_ARROW)
                .addAttack(TRAIN_TRACK_MANIA_2_CLOCK_ARROW)
                .addAttack(TRAIN_TRACK_MANIA_3_CLOCK_ARROW)
                .addAttack(TRAIN_TRACK_MANIA_1_ROTATED_90_CLOCK_ARROW)
                .addAttack(TRAIN_TRACK_MANIA_2_ROTATED_90_CLOCK_ARROW)
                .addAttack(TRAIN_TRACK_MANIA_3_ROTATED_90_CLOCK_ARROW)
                .build();

        AttackOptions<?> secondRandom = AttackOptions.builder()
                .addAttack(randomTrainAndClockArrows)
                .addAttack(SECTOR_ATTACK)
                .addAttack(PERIODIC_SECTOR_ATTACK)
                .addAttack(HARD_PENDULUMS_STRIKE)
                .addAttack(CLOCK_ARROW_ATTACKS)
                .build();

        attackChain = new AttackChain(level.random)
                .registerAttack(RANDOM_BASIC_ATTACK, this::randomBasicAttack)
                .registerAttack(ATTACK_SERIES_1, this::attackSeriesOne)
                .registerAttack(THROW_GEAR, this::throwGear)
                .registerAttack(ROLLING_GEAR, this::throwRollingGear)
                .registerAttack(BASIC_ATTACK, this::basicAttack)
                .registerAttack(PUSH_AWAY_ATTACK, this::pushAway)
                .registerAttack(JUMP_CRUSH, this::jumpAndCrush)
                .registerAttack(GEAR_CRUSH, this::gearCrush)
                .registerAttack(SIMPLE_PENDULUMS_STRIKE, this::simplePendulumsStrike)
                .registerAttack(HARD_PENDULUMS_STRIKE, this::hardPendulumsStrike)

                .registerAttack(CLOCK_ATTACK, this::clockAttack)
                .registerAttack(CLOCK_ARROW_ATTACKS, this::netzachClockArrowAttacks)
                .registerAttack(CALL_CLOCK_WYVERN, this::callClockWyvern)
                .registerAttack(SECTOR_ATTACK, this::sectorAttack)
                .registerAttack(PERIODIC_SECTOR_ATTACK, this::periodicSectorAttack)
                .registerAttack(TRAIN_DIRECT_ROWS_A, this::trainDirectRowsAPendulum)
                .registerAttack(TRAIN_DIRECT_ROWS_B, this::trainDirectRowsBPendulum)
                .registerAttack(TRAIN_TRACK_MANIA_1, this::trainTrackMania1Pendulum)
                .registerAttack(TRAIN_TRACK_MANIA_2, this::trainTrackMania2Pendulum)
                .registerAttack(TRAIN_TRACK_MANIA_3, this::trainTrackMania3Pendulum)
                .registerAttack(TRAIN_TRACK_MANIA_1_ROTATED_90, this::trainTrackMania1Rotated90Pendulum)
                .registerAttack(TRAIN_TRACK_MANIA_2_ROTATED_90, this::trainTrackMania2Rotated90Pendulum)
                .registerAttack(TRAIN_TRACK_MANIA_3_ROTATED_90, this::trainTrackMania3Rotated90Pendulum)

                .registerAttack(TRAIN_DIRECT_ROWS_A_CLOCK_ARROW, this::trainDirectRowsAClockArrow)
                .registerAttack(TRAIN_DIRECT_ROWS_B_CLOCK_ARROW, this::trainDirectRowsBClockArrow)
                .registerAttack(TRAIN_TRACK_MANIA_1_CLOCK_ARROW, this::trainTrackMania1ClockArrow)
                .registerAttack(TRAIN_TRACK_MANIA_2_CLOCK_ARROW, this::trainTrackMania2ClockArrow)
                .registerAttack(TRAIN_TRACK_MANIA_3_CLOCK_ARROW, this::trainTrackMania3ClockArrow)
                .registerAttack(TRAIN_TRACK_MANIA_1_ROTATED_90_CLOCK_ARROW, this::trainTrackMania1Rotated90ClockArrow)
                .registerAttack(TRAIN_TRACK_MANIA_2_ROTATED_90_CLOCK_ARROW, this::trainTrackMania2Rotated90ClockArrow)
                .registerAttack(TRAIN_TRACK_MANIA_3_ROTATED_90_CLOCK_ARROW, this::trainTrackMania3Rotated90ClockArrow)

                .registerAttack(BAZOOKA_ATTACK, this::bazookaAttack)
                .registerAttack(REVOLVER_ATTACK, this::revolverAttack)
                .registerAttack(STUN_FIREBALLS, this::stunClockOBallAttack)
                .registerAttack(SUPER_STUN_RUSH, this::superStunRush)
                .registerAttack(NETZACH_ULTIMATE, this::netzachUltimate)
                .registerAttack(DISAPPEAR, this::disappear)
                .registerAttack(APPEAR, this::appear)
                .attackListener(this::attackListener)
                .addAttack(0, AttackOptions.chainOptionsBuilder()

                        .addAttack(aLotOfAttacks)
                        .addAttack(DISAPPEAR)
                        .addAttack(firstRandom)
                        .addAttack(firstRandom)
                        .addAttack(firstRandom)
                        .addAttack(APPEAR)

                        .addAttack(aLotOfAttacks)

                        .addAttack(DISAPPEAR)
                        .addAttack(secondRandom)
                        .addAttack(secondRandom)
                        .addAttack(secondRandom)
                        .addAttack(APPEAR)

                        .addAttack(aLotOfAttacks)

                        .addAttack(CALL_CLOCK_WYVERN)

                        .addAttack(aLotOfAttacks)
                        .addAttack(DISAPPEAR)
                        .addAttack(APPEAR)
                        .addAttack(NETZACH_ULTIMATE)

                        .build())

        ;

        this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_IDLE).build());

    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide){

            if (spawnPos == null){
                this.spawnPos = this.position();
            }

            this.restoreArenaEntities();

            var combatants = this.getCombatants(true);
            this.tickTargeting(combatants);
            this.applyUnstableTime(combatants);

            this.attackChain.tick();
            this.hidePodsInSight();
            
        }else{
            this.trackSitting();
            this.checkChargingUpEffect();
            this.spawnChargeUpLegSparks();
            this.handleVisibility();
            this.handleGhostSpawning();
        }

        if (this.getVehicle() instanceof ClockWyvern clockWyvern){
            this.lookAt(EntityAnchorArgument.Anchor.FEET, clockWyvern.position().add(clockWyvern.getForward().multiply(1,0,1).normalize().scale(100)));
        }

    }



    private void hidePodsInSight(){

        if (stunTicks > 0){
            return;
        }

        Vec3 start = this.getEyePosition();
        Vec3 end = start.add(this.getLookAngle().scale(2 * Math.sqrt(2) * ARENA_RADIUS));

        var podsInSight = FDHelpers.traceEntities(this.level(), start, end, 2, entity -> entity instanceof NetzachEternitySpiritPod);

        for (var entity : podsInSight){
            if (entity instanceof NetzachEternitySpiritPod pod){
                pod.feedWatchdog();
            }
        }
    }

    //----------------------------------------ATTACKS START----------------------------------------

    private static final int ATTACK_RANGED = 0;
    private static final int ATTACK_PUSH_AWAY = 1;
    private static final int ATTACK_BAZOOKA_ATTACK = 2;
    private static final int ATTACK_REVOLVER_ATTACK = 3;
    private static final int ATTACK_SERIES = 4;
    private static final int ATTACK_GEAR_CRUSH = 5;
    private static final int ATTACK_JUMP_CRUSH = 6;

    @SerializableField
    private int currentRandomAttack = 0;

    private boolean randomBasicAttack(AttackInstance attackInstance){

        int stage = attackInstance.stage;

        if (stage == 0){


            var target = this.getTarget();
            if (target != null){

                if (this.spawnPos != null && (Math.abs(this.getX() - this.spawnPos.x) >= ARENA_RADIUS - 2 || Math.abs(this.getZ() - this.spawnPos.z) >= ARENA_RADIUS - 2)){
                    this.currentRandomAttack = ATTACK_JUMP_CRUSH;
                    attackInstance.nextStage();
                    return false;
                }

                if (target.distanceTo(this) > 7){
                    this.decideNextAttack();
                    attackInstance.nextStage();
                    return false;
                }
            }

            currentRandomAttack = ATTACK_PUSH_AWAY;
            attackInstance.nextStage();

        }else if (stage > 0){

            attackInstance.stage -= 1;

            boolean result = switch (currentRandomAttack){
                case ATTACK_RANGED -> this.basicAttack(attackInstance);
                case ATTACK_REVOLVER_ATTACK -> this.revolverAttack(attackInstance);
                case ATTACK_BAZOOKA_ATTACK -> this.bazookaAttack(attackInstance);
                case ATTACK_SERIES -> this.attackSeriesOne(attackInstance);
                case ATTACK_PUSH_AWAY -> this.pushAway(attackInstance);
                case ATTACK_JUMP_CRUSH -> this.jumpAndCrush(attackInstance);
                case ATTACK_GEAR_CRUSH -> this.gearCrush(attackInstance);
                default -> false;
            };

            attackInstance.stage += 1;

            return result;
        }

        return false;
    }

    @SerializableField
    private AttackDecider randomAttackDecider = AttackDecider.builder(random)
            .addAttack(ATTACK_RANGED, 10, 0)
            .addAttack(ATTACK_BAZOOKA_ATTACK, 3, 2)
            .addAttack(ATTACK_REVOLVER_ATTACK, 3, 2)
            .addAttack(ATTACK_GEAR_CRUSH, 3, 2)
            .addAttack(ATTACK_JUMP_CRUSH, 6, 2)
            .build();

    @SerializableField
    private boolean wasAttackSeriesRandomed = false;

    private void decideNextAttack(){

        if (!wasAttackSeriesRandomed && random.nextFloat() < 0.25f){
            currentRandomAttack = ATTACK_SERIES;
            wasAttackSeriesRandomed = true;
        }else{
            currentRandomAttack = randomAttackDecider.getRandomAttack();
        }

    }

    private AttackAction attackListener(String s) {

        if (!s.equals(RANDOM_BASIC_ATTACK)){
            wasAttackSeriesRandomed = false;
            this.randomAttackDecider.removeCooldowns();
        }

        if (this.getTarget() == null){
            return AttackAction.WAIT;
        }

        return AttackAction.PROCEED;
    }

    @SerializableField
    private UUID clockWyvernId;

    private boolean callClockWyvern(AttackInstance instance){

        int stage = instance.stage;
        int tick = instance.tick;

        if (stage == 0){
            this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_RIDE_DRAGON)
                    .build());
            instance.nextStage();
        }else if (stage == 1){
            if (tick >= 14){
                Vec3 fwd = this.getForward()
                        .multiply(1,0,1)
                        .normalize()
                        .scale(0.3f)
                        .reverse();
                this.setDeltaMovement(fwd.x,1.05,fwd.z);
                instance.nextStage();
            }
        }else if (stage == 2){
            this.clockWyvernId = ClockWyvern.summon(this.level(), this.position(), spawnPos, this.getForward()).getUUID();
            instance.nextStage();
        }else if (stage == 3){
            if (tick >= 17){
                var wyvern = this.getClockWyvern();
                if (wyvern == null){
                    wyvern = ClockWyvern.summon(level(), this.position(), spawnPos, this.getForward());
                    this.clockWyvernId = wyvern.getUUID();
                }
                this.startRiding(wyvern, true);
                instance.nextStage();
            }
        }else if (stage == 4){
            var wyvern = this.getClockWyvern();
            if (wyvern == null){

                Entity mount = this.getVehicle();

                Vec3 forward;
                if (mount instanceof ClockWyvern clockWyvern){
                    forward = clockWyvern.getForward();
                }else{
                    forward = this.getForward();
                }

                this.stopRiding();

                if (mount instanceof ClockWyvern clockWyvern && clockWyvern.isDeadOrDying()){
                    this.noPhysics = false;
                    this.lookAt(EntityAnchorArgument.Anchor.FEET, this.position().add(forward.multiply(1,0,1).scale(100)));
                    this.setDeltaMovement(forward.multiply(1,0,1).normalize().scale(-2).add(0,0.5,0));
                    this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_STUN_FLY_AWAY)
                            .important().build());
                }

                instance.nextStage();
                return false;
            }

            if (this.getVehicle() != wyvern){
                this.startRiding(wyvern, true);
            }

            var system = this.getAnimationSystem();
            if (wyvern.isStunned()){
                if (system.getTickerAnimation(MAIN_LAYER) != BossAnims.NETZACH_RIDE_DRAGON_STUNNED.get()){
                    system.startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_RIDE_DRAGON_STUNNED)
                            .build());
                }
                this.stunnedTimeDefence();
            }else{
                if (system.getTickerAnimation(MAIN_LAYER) != BossAnims.NETZACH_RIDE_DRAGON.get()){
                    system.startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_RIDE_DRAGON)
                            .startTime(BossAnims.NETZACH_RIDE_DRAGON.get().getAnimTime())
                            .build());
                }
                this.stunDefenceTicks = 0;
            }

        }else if (stage == 5){
            if (this.onGround()){
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_STUN_TRANSITION)
                        .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_STUNNED)
                                .build())
                        .build());
                instance.nextStage();
            }
        }else if (stage == 6){
            if (tick >= 99){
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_IDLE).build());
                return true;
            }else{
                if (this.getAnimationSystem().getTickerAnimation(MAIN_LAYER) != BossAnims.NETZACH_STUN_TRANSITION.get()){
                    this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_STUNNED)
                            .build());
                }
            }
        }

        return false;
    }

    private ClockWyvern getClockWyvern(){
        if (clockWyvernId == null){
            return null;
        }

        var wyvern = (ClockWyvern) ((ServerLevel)level()).getEntity(clockWyvernId);

        if (wyvern == null || !wyvern.isAlive() || wyvern.distanceTo(this) > 100){
            this.clockWyvernId = null;
            return null;
        }

        return wyvern;
    }

    @SerializableField
    private int nextUltimateQteTick;

    private boolean netzachUltimate(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        int stage = attackInstance.stage;

        if (stage == 0){

            int chargeTicks = BossAnims.NETZACH_ULTIMATE_CHARGE_UP.get().getAnimTime();
            if (tick == 0){
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_ULTIMATE_CHARGE_UP)
                                .setTransitionTime(5)
                        .important().build());
            }else if (tick == chargeTicks - VISIBILITY_TIME - 3){
                this.setVisible(false);
            }else if (tick >= chargeTicks - 1){
                this.nextUltimateQteTick = 0;
                attackInstance.nextStage();
            }

        }else if (stage == 1){
            this.setVisible(false);
            this.getAnimationSystem().stopAnimation(MAIN_LAYER);
            int qteDuration = 160;
            int initialInterval = 40;
            int finalInterval = 15;
            if (tick < qteDuration){
                if (tick >= this.nextUltimateQteTick){
                    for (var player : this.getCombatants(true)){
                        double yaw = Math.toRadians(player.getYRot());
                        NetzachQteAttack.summon(player, new Vec3(2 * Math.sin(yaw), player.getEyeHeight() - 0.45, -2 * Math.cos(yaw)));
                    }
                    float progress = (float) tick / (qteDuration - 1);
                    this.nextUltimateQteTick = tick + Math.round(Mth.lerp(progress, (float) initialInterval, finalInterval));
                }
            }
            if (tick >= qteDuration + 20){
                attackInstance.nextStage();
            }
        }else if (stage == 2){
            this.setVisible(false);
            int ghostDuration = 160;
            int waveInterval = 40;
            int attackPreparation = Math.round(waveInterval * 0.9f);
            int waveTick = tick % waveInterval;
            if (waveTick <= 10){

                if (waveTick % 5 == 0){
                    for (var player : this.getCombatants(true)){

                        Vec3 look = player.getLookAngle()
                                .multiply(1,0,1)
                                .normalize()
                                .yRot(BossUtil.randomPlusMinus() * random.nextFloat() * FDMathUtil.FPI / 3)
                                .scale(waveTick);

                        this.summonUltimateGhost(
                                player.position().add(look),
                                attackPreparation
                        );
                    }
                }

                if (waveTick % 2 == 0){
                    double x = (this.random.nextDouble() * 2 - 1) * ARENA_RADIUS;
                    double z = (this.random.nextDouble() * 2 - 1) * ARENA_RADIUS;
                    this.summonUltimateGhost(this.spawnPos.add(x, 1, z), attackPreparation);
                }

            }
            if (tick >= ghostDuration - 1){
                attackInstance.nextStage();
                this.setVisible(true);
            }
        }else if (stage == 3){
            this.setVisible(true);
            int throwTick = 20;
            if (tick == 0){
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_ULTIMATE_END)
                        .important()
                                .setInFadeTime(0)
                                .setOutFadeTime(5)
                        .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE).build())
                        .build());
            }else if (tick == throwTick) {
                NetzachCaneVisualStrike.summon(this.level(), this.position().add(0, 100 / 16.0, 0), new Vec3(0, -2, 0), 0, 5, 10);
            }else if (tick == throwTick + 2) {
                this.pushAllEntitiesAway(16);
            }else if (tick == throwTick + 5){
                NetzachBarrier.summon(this.level(), this.spawnPos, 55, ARENA_RADIUS - 0.1f);

                var combatants = this.getCombatants(true);
                Vec3 between = new Vec3(1,0,0);

                if (!combatants.isEmpty()){
                    Player player = combatants.get(random.nextInt(combatants.size()));
                    Vec3 targetPos = player.position();

                    float offset = 12;
                    between = targetPos.subtract(this.position())
                            .add(0.001,0,0)
                            .multiply(1,0,1)
                            .normalize()
                            .scale(offset);
                }

                int count = 4;
                float angleC = FDMathUtil.FPI * 2 / count;

                float angleOffsMax = FDMathUtil.FPI / 8;
                float angleOffset = random.nextFloat() * angleOffsMax * 2 - angleOffsMax;

                for (int i = 0; i < count; i++){

                    float angle = angleC * i;
                    Vec3 canePos = BossUtil.targetGroundPos(level(), this.position().add(between.yRot(angle + angleOffset)), 6);

                    NetzachCaneAttack.summon(level(), canePos, new Vec3(1,0,0).yRot(FDMathUtil.FPI * 2 * random.nextFloat()), 1, 11, 50);

                }

            }
            return tick >= BossAnims.NETZACH_ULTIMATE_END.get().getAnimTime() - 1 + 100;
        }
        return false;
    }

    private void summonUltimateGhost(Vec3 position, int duration){
        Vec3 ground = BossUtil.targetGroundPos(this.level(), position, ARENA_HEIGHT);
        double angle = this.random.nextDouble() * 2 * Math.PI;
        NetzachGhostCrush.summon(this.level(), ground, new Vec3(Math.cos(angle), 0, Math.sin(angle)), duration, 4, 10);
    }

    private static final int CLOCK_ARROW_RINGS = 1;
    private static final float CLOCK_ARROW_SPACING = (float) ARENA_RADIUS / (CLOCK_ARROW_RINGS + 1);

    private static final List<Vec3> clockAttackArrowPositionsOffsets;
    static {
        List<Vec3> offsets = new ArrayList<>();
        for (int x = -CLOCK_ARROW_RINGS; x <= CLOCK_ARROW_RINGS; x++){
            for (int z = -CLOCK_ARROW_RINGS; z <= CLOCK_ARROW_RINGS; z++){
                offsets.add(new Vec3(x * CLOCK_ARROW_SPACING, 0, z * CLOCK_ARROW_SPACING));
            }
        }
        clockAttackArrowPositionsOffsets = List.copyOf(offsets);
    }

    private final List<Vec3> clockAttackArrowPositionsOffsetsTemp = new ArrayList<>();

    private boolean netzachClockArrowAttacks(AttackInstance instance){
        if (instance.stage == 0){
            this.clockAttackArrowPositionsOffsetsTemp.clear();
            this.clockAttackArrowPositionsOffsetsTemp.addAll(clockAttackArrowPositionsOffsets);
            for (var player : this.getCombatants(true)){
                this.summonClockArrow(player.position(), 5);
            }
            instance.nextStage();
            return false;
        }else if (instance.stage == 1){
            if (instance.tick % 3 == 0 && !this.clockAttackArrowPositionsOffsetsTemp.isEmpty()){
                int index = this.random.nextInt(this.clockAttackArrowPositionsOffsetsTemp.size());
                Vec3 offset = this.clockAttackArrowPositionsOffsetsTemp.remove(index);
                double x = (this.random.nextDouble() - 0.5) * CLOCK_ARROW_SPACING / 2;
                double z = (this.random.nextDouble() - 0.5) * CLOCK_ARROW_SPACING / 2;
                this.summonClockArrow(this.spawnPos.add(offset).add(x, 1, z), Mth.lerp(this.random.nextFloat(), CLOCK_ARROW_SPACING / 4, CLOCK_ARROW_SPACING / 2));
            }
            if (this.clockAttackArrowPositionsOffsetsTemp.isEmpty()){
                instance.nextStage();
            }
        }else if (instance.stage == 2){
            return instance.tick > 40;
        }
        return false;
    }

    private void summonClockArrow(Vec3 position, float radius){
        this.summonClockArrow(position, radius, 30);
    }

    private void summonClockArrow(Vec3 position, float radius, int preparationTicks){
        Vec3 ground = BossUtil.targetGroundPos(this.level(), position, ARENA_HEIGHT);
        double azimuth = this.random.nextDouble() * 2 * Math.PI;
        double tilt = Math.toRadians(5 + this.random.nextDouble() * 7.5);
        double horizontal = Math.sin(tilt);
        Vec3 direction = new Vec3(horizontal * Math.cos(azimuth), Math.cos(tilt), horizontal * Math.sin(azimuth));
        GiantClockArrowAttack.summon(this.level(), ground, direction, radius, preparationTicks, 10);
    }

    @SerializableField
    private int stunTicks;

    private int stunDefenceTicks;
    private int nextStunDefenceAttack;

    @SerializableField
    private ProjectileMovementPath stunRushPath;

    private Vec3 stunRushOffset;
    private boolean canStun;

    private boolean superStunRush(AttackInstance attack){
        int tick = attack.tick;
        int stage = attack.stage;

        var target = this.getTarget();

        int lastRushStage = 6;

        if (stage == 0){
            if (target == null || !target.isAlive()){
                return this.cancelStunRush();
            }
            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
            if (tick == 0){
                this.stunTicks = 0;
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_START_STUNRUSH)
                        .important().build());
            }
            if (tick >= 14){
                attack.nextStage();
            }
        }else if (stage >= 1 && stage <= lastRushStage){
            if (target == null || !target.isAlive()){
                return this.cancelStunRush();
            }
            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
            this.setSpawnGhosts(true);

            if (this.stunRushOffset == null){
                BossUtil.clockOBallExplosion(level(), this.position().add(0,this.getBbHeight() / 2, 0));
                float angle = (this.random.nextFloat() * FDMathUtil.FPI - FDMathUtil.FPI / 2);

                float baseHeight = 5;

                Vec3 baseBetween = target.position().subtract(this.position());
                if (stage == lastRushStage){
                    baseBetween = target.getForward().multiply(1,0,1).normalize();
                    angle = (this.random.nextFloat() * FDMathUtil.FPI / 3 - FDMathUtil.FPI / 6);
                    baseHeight = 7;
                }

                this.stunRushOffset = baseBetween.multiply(1,0,1).add(0.01,0,0)
                        .normalize().yRot(angle).scale(8).add(0,baseHeight + this.random.nextFloat() * 2,0);
            }

            if (this.dashingStage(target.position().add(this.stunRushOffset), tick + 1, 0, 8, 0)){
                this.stunRushOffset = null;
                attack.nextStage();
            }
        }else if (stage == lastRushStage + 1){
            if (this.stunTicks > 0){
                attack.nextStage();
                return false;
            }
            if (tick == 0){
                if (target == null || !target.isAlive()){
                    return this.cancelStunRush();
                }

                BossUtil.clockOBallExplosion(level(), this.position().add(0,this.getBbHeight() / 2, 0));

                this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
                this.setSpawnGhosts(false);
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_ULTRAMEGASMACK)
                                .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE).build())
                        .important().build());
                Vec3 start = this.position();

                Vec3 b = start.subtract(target.position()).multiply(1,0,1).add(0.001,0,0).normalize();

                Vec3 end = BossUtil.targetGroundPos(level(), target.position().add(b.scale(0.5f)), 40);

                this.stunRushPath = new ProjectileMovementPath(start, 14, false);

                for (int i = 1; i < 18; i++){
                    float p = i / 18f;
                    this.stunRushPath.addPos(FDMathUtil.interpolateVectors(start, end, p).add(0,3 * FDEasings.squareHill(p),0));
                }


                this.stunRushPath.addPos(end);
            }
            if (this.stunRushPath == null || this.stunRushPath.getPositions().isEmpty()){
                return this.cancelStunRush();
            }
            this.noPhysics = true;
            this.canStun = tick >= 14;

            this.stunRushPath.tick(this);

            if (this.stunRushPath.isFinished()){
                attack.nextStage();
            }

        }else if (stage == lastRushStage + 2){
            int stunGracePeriod = 4;

            if (tick < stunGracePeriod){

                this.canStun = true;

                if (tick == 0){
                    Vec3 landing = this.stunRushPath.getPositions().getLast();
                    this.teleportTo(landing.x, landing.y, landing.z);
                    this.setDeltaMovement(Vec3.ZERO);
                }

            }else{

                this.canStun = false;
                this.noPhysics = false;

                if (this.stunTicks == 0){
                    if (this.stunRushPath == null || this.stunRushPath.getPositions().isEmpty()){
                        return this.cancelStunRush();
                    }
                    Vec3 landing = this.stunRushPath.getPositions().getLast();
                    this.stunRushPath = null;
                    this.teleportTo(landing.x, landing.y, landing.z);
                    this.setDeltaMovement(Vec3.ZERO);
                    for (var entity : FDTargetFinder.getEntitiesInSphere(LivingEntity.class, this.level(), landing, 3, e -> !(e instanceof INetzachBossBuddy))){
                        entity.hurt(this.level().damageSources().magic(), 10f);
                    }
                    BossUtil.netzachCrush((ServerLevel) this.level(), landing, 60);
                    attack.nextStage();

                    return false;
                }else{
                    if (tick == stunGracePeriod){
                        this.stunRushPath = null;
                        this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_STUN_FLY_AWAY)
                                .important().build());
                    }

                    if (this.onGround()){
                        if (this.getAnimationSystem().getTickerAnimation(MAIN_LAYER) != BossAnims.NETZACH_STUNNED.get()){
                            this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_STUN_TRANSITION)
                                    .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_STUNNED)
                                            .build())
                                    .build());
                        }
                    }

                    this.stunnedTimeDefence();

                    if (this.stunTicks == 1){
                        this.stunDefenceTicks = 0;
                        this.stunTicks = 0;
                        return true;
                    }

                    this.stunTicks--;
                }


            }

        }else if (stage == lastRushStage + 3){
            return tick > 20;
        }
        return false;
    }

    private boolean cancelStunRush(){
        this.stunRushOffset = null;
        this.stunRushPath = null;
        this.canStun = false;
        this.setSpawnGhosts(false);
        this.noPhysics = false;
        this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_IDLE).build());
        return true;
    }

    private boolean stunClockOBallAttack(AttackInstance attack){
        int tick = attack.tick;
        int stage = attack.stage;
        int firstShotTick = 11;

        if (stage == 0){
            this.stunTicks = 0;
            if (!(this.getTarget() instanceof Player target) || !target.isAlive()) return true;
            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
            if (tick == 0){
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_CLOCK_O_BALLS_SHOOT)
                        .setTransitionTime(5)
                        .important()
                        .build());
            }
            if (tick >= firstShotTick - 1){
                attack.nextStage();
            }
        }else if (stage == 1){
            int secondShotTick = 25 - firstShotTick;
            int thirdShotTick = 38 - firstShotTick;
            this.stunTicks = 0;
            if (!(this.getTarget() instanceof Player target) || !target.isAlive()) return true;

            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
            if (tick == 0 || tick == secondShotTick || tick == thirdShotTick){
                Vec3 direction = new Vec3(1, 0, 0).yRot(-this.getYRot() * FDMathUtil.FPI / 180 + FDMathUtil.FPI);

                if (tick == 0){
                    direction = direction.add(0,1,0);
                }else if (tick == secondShotTick){
                    direction = direction.scale(-1).add(0,1,0);
                }else{
                    direction = new Vec3(0,1,0);
                }

                Vec3 pos = this.getEyePosition().add(direction.scale(0.5f));
                NetzachStunClockOBall.summon(this, target, pos, direction);
                if (tick == thirdShotTick){
                    attack.nextStage();
                }
            }
        }else if (stage == 2){
            int waitTicks = 100;
            if (this.stunTicks > 0){
                this.stunDefenceTicks = 0;
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_STUN_TRANSITION)
                        .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_STUNNED)
                                .setTransitionTime(5).build())
                        .build());
                attack.nextStage();
            }else if (tick >= waitTicks || this.noClockOBallsAround()){
                return true;
            }
        }else{
            this.stunnedTimeDefence();
            stunTicks = Mth.clamp(stunTicks - 1, 0, Integer.MAX_VALUE);
            if (stunTicks > 10){
                if (this.getAnimationSystem().getTickerAnimation(MAIN_LAYER) != BossAnims.NETZACH_STUN_TRANSITION.get()){
                    this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_STUNNED)
                            .setTransitionTime(3).build());
                }
                return false;
            }else if (stunTicks == 0){
                return true;
            }else{
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_IDLE)
                        .setTransitionTime(5).build());
            }
        }
        return false;
    }

    private boolean noClockOBallsAround(){
        var balls = FDTargetFinder.getEntitiesInSphere(NetzachStunClockOBall.class, level(), this.position(), ARENA_RADIUS * 2, (ball) -> {
            return ball.getOwner() == this;
        });
        return balls.isEmpty();
    }

    public void netzachReflectedClockOBall(){
        this.stunTicks += 120;
    }

    private void stunnedTimeDefence(){
        if (this.stunDefenceTicks++ % 120 != 0) return;

        int attack = this.nextStunDefenceAttack;
        this.nextStunDefenceAttack = (attack + 1) % 3;

        if (attack == 0) {
            for (var stabilizer : this.getArenaStabilizers()){
                Vec3 forward = stabilizer.getLookAngle().multiply(1, 0, 1).normalize();
                float angle = this.random.nextBoolean() ? FDMathUtil.FPI / 3 : -FDMathUtil.FPI / 3;
                Vec3 pos = stabilizer.position().add(forward.yRot(angle).scale(5));
                this.summonClockArrow(pos, 4f + this.random.nextFloat() * 2f);
            }

            for (var offset : SPIRIT_POD_OFFSETS){
                double angle = this.random.nextDouble() * 2 * Math.PI;
                Vec3 pos = this.spawnPos.add(offset).add(4 * Math.cos(angle), 1, 4 * Math.sin(angle));
                this.summonClockArrow(pos, 3f + this.random.nextFloat() * 1f);
            }

        }else if (attack == 1){
            float halfWidth = 2f;
            double edge = ARENA_RADIUS - halfWidth;
            double podClearance = halfWidth + 1.5;
            double inner = POD_OFFSET + (this.random.nextBoolean() ? podClearance : -podClearance);

            for (int side = -1; side <= 1; side += 2){
                this.immediateClockPendulum(this.spawnPos.add(side * edge, 0, 0), new Vec3(0, 0, side), halfWidth);
                this.immediateClockPendulum(this.spawnPos.add(0, 0, side * edge), new Vec3(-side, 0, 0), halfWidth);

                this.immediateClockPendulum(this.spawnPos.add(side * inner, 0, 0), new Vec3(0, 0, -side), halfWidth);
                this.immediateClockPendulum(this.spawnPos.add(0, 0, side * inner), new Vec3(-side, 0, 0), halfWidth);
            }
        }else{
            String patternId = this.random.nextBoolean() ? FullTrainAttackPatterns.STUN_DEFENCE : FullTrainAttackPatterns.STUN_DEFENCE_ROTATED_90;
            TrainAttack.summonFullPattern(this.level(), this.spawnPos, patternId, 1f, 20, 10, 3);
        }

    }

    private void immediateClockPendulum(Vec3 center, Vec3 direction, float halfWidth){
        NetzachClockPendulum.summon(this.level(), center, direction, ARENA_RADIUS, halfWidth, 30);
        Vec3 start = center.subtract(direction.scale(ARENA_RADIUS)).add(0, 0.01, 0);
        var options = new RectanglePreparationParticleOptions(direction, ARENA_RADIUS * 2, halfWidth,
                NetzachClockPendulum.APPEAR_TICKS, PENDULUM_CHARGE_TIME, PENDULUM_CHARGE_TIME, 1f, 0.5f, 0.2f, 0.25f);
        FDLibCalls.sendParticles((ServerLevel) this.level(), options, start, 120);
    }

    private boolean revolverAttack(AttackInstance attack){
        int tick = attack.tick;
        int preparationTicks = 20;
        var target = this.getTarget();
        if (target != null){
            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
        }

        if (attack.stage == 0){
            if (tick == 0){
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_REVOLVER_SHOOT)
                        .setTransitionTime(5)
                        .important()
                        .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE).build()).build());
                this.getModelSystem().attachToLayer(1, "weapon", REVOLVER_ATTACHMENT,
                        new ItemStackAttachmentData(new BaseModelAttachmentData(), BossItems.NETZACH_REVOLVER.get().getDefaultInstance()));
            }
            if (tick >= preparationTicks - 1){
                attack.nextStage();
            }
        }else if (attack.stage == 1){
            if (target != null){

                if (tick == 0){
                    this.shootRevolverFan(target, 5);
                }else if (tick == 9){
                    this.shootRevolverFan(target, 6);
                }else if (tick == 18){
                    this.shootRevolverFan(target, 7);
                }

            }
            if (preparationTicks + tick >= BossAnims.NETZACH_REVOLVER_SHOOT.get().getAnimTime() - 5){
                this.getModelSystem().removeAttachment(REVOLVER_ATTACHMENT);
                return true;
            }
        }
        return false;
    }

    private void shootRevolverFan(LivingEntity target, int bulletCount){
        Vec3 muzzle = this.position().add(FDMathUtil.vector3fToVec3(this.getModelPartPosition(this, "weapon", getServerModel())));
        Vec3 forward = target.getBoundingBox().getCenter().subtract(muzzle).normalize();
        for (int i = 0; i < bulletCount; i++){
            float angle = (float) Math.toRadians((i - (bulletCount - 1) / 2.0) * 15);
            NetzachRevolverBullet.summon(this, muzzle, forward.yRot(angle));
        }
        BossUtil.netzachRevolverShot(this.level(), this.position(), this.getId());
    }

    private boolean bazookaAttack(AttackInstance attack) {
        var target = this.getTarget();
        if (target != null) {
            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
        }
        if (attack.tick == 0) {
            this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_BAZOOKA_SHOOT)
                            .setTransitionTime(5)
                    .important().nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE).build()).build());

            this.getModelSystem().attachToLayer(1, "weapon", BAZOOKA_ATTACHMENT,
                    new ItemStackAttachmentData(new BaseModelAttachmentData(), BossItems.NETZACH_BAZOOKA.get().getDefaultInstance()));
        }
        if (attack.tick == 18 && target != null) {
            Vec3 muzzle = this.position().add(FDMathUtil.vector3fToVec3(this.getModelPartPosition(this, "weapon", getServerModel())));
            Vec3 center = target.position();
            for (int i = 0; i < 16; i++) {
                Vec3 destination = center;

                if (i > 0) {
                    double angle = this.random.nextDouble() * 2 * Math.PI;
                    double radius = Math.sqrt(this.random.nextDouble()) * 12;
                    destination = center.add(radius * Math.cos(angle), 0, radius * Math.sin(angle));
                }
                int travelTicks = 30 + this.random.nextInt(9);
                float gravity = 0.06f;

                Vec3 velocity = BossUtil.calculateMortarProjectileVelocity(muzzle, destination, -gravity, travelTicks);
                var rocket = new NetzachRocket(BossEntities.NETZACH_ROCKET.get(), this.level());
                rocket.setPos(muzzle);

                rocket.setDeltaMovement(velocity.add(0, -gravity * 0.5, 0));
                this.level().addFreshEntity(rocket);
            }
            BossUtil.netzachBazookaShot(this.level(), muzzle, this.getId());

            this.level().playSound(null, muzzle.x, muzzle.y, muzzle.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2f, 1f);
        }
        if (attack.tick >= BossAnims.NETZACH_BAZOOKA_SHOOT.get().getAnimTime() - 1) {
            this.getModelSystem().removeAttachment(BAZOOKA_ATTACHMENT);
            return true;
        }
        return false;
    }

    private boolean periodicSectorAttack(AttackInstance attackInstance){
        if (attackInstance.stage == 0){
            PeriodicSectorAttack.summon(this.level(), this.spawnPos, ARENA_RADIUS, 8, 35);

            var camera = new TopDownCameraPacket(20, 100, 20, 0, new Vec3(0,6,0), new Vec3(0,-1,0));
            for (var player : this.getCombatants(true)){
                if (player instanceof ServerPlayer serverPlayer){
                    BossUtil.netzachBacktrackEffectFor(serverPlayer, 140, 10);
                    PacketDistributor.sendToPlayer(serverPlayer, camera);
                }
            }

            attackInstance.nextStage();
        }else if (attackInstance.stage == 1){
            return this.level().getEntitiesOfClass(PeriodicSectorAttack.class, this.constructArenaBox()).isEmpty();
        }
        return false;
    }

    @SerializableField
    private String sectorPatternId = SectorAttack.ShapesRegistry.TRIANGLE_CORRIDOR_ID;

    private String previousSectorPatternId;

    private boolean sectorAttack(AttackInstance attackInstance){
        if (attackInstance.stage == 0){
            this.sectorPatternId = SectorAttack.ShapesRegistry.pickRandom(this.random, this.previousSectorPatternId);
            this.previousSectorPatternId = this.sectorPatternId;
            attackInstance.nextStage();
        }else if (attackInstance.stage == 1){
            int sectorAttackDuration = 80;

            if (attackInstance.tick == 0){

                int backtrackTime = sectorAttackDuration - 2;
                for (var player : this.getCombatants(true)){
                    SectorAttack.summon(player, this.sectorPatternId, backtrackTime);
                    BacktrackEntity.summon(player, backtrackTime, BossUtil.targetGroundPos(level(), player.position(), 40));
                    BossUtil.netzachBacktrackEffectFor((ServerPlayer) player, sectorAttackDuration - 2, 40);
                }
            }
            return attackInstance.tick >= sectorAttackDuration + 2 + SectorAttack.MAX_ATTACK_DELAY_TIME;
        }
        return false;
    }

    // ---------------------------------------- TRAIN PENDULUM ATTACKS ----------------------------------------

    @SerializableField
    private boolean alternateTrainPendulums;

    private boolean trainDirectRowsAPendulum(AttackInstance attackInstance){
        if (attackInstance.stage == 0){
            if (this.alternateTrainPendulums){
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -20, -14.5f, 20, -14.5f, 2.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -20, 0, 20, 0, 3.25f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -20, 14.5f, 20, 14.5f, 2.75f);
            }else{
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -20, -7.5f, 20, -7.5f, 2.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -20, 7.5f, 20, 7.5f, 2.75f);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.DIRECT_ROWS_A);
    }

    private boolean trainDirectRowsBPendulum(AttackInstance attackInstance){
        if (attackInstance.stage == 0){
            if (this.alternateTrainPendulums){
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -20, -14.5f, 20, -14.5f, 2.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -20, 0, 20, 0, 3.25f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -20, 14.5f, 20, 14.5f, 2.75f);
            }else{
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -20, -7.5f, 20, -7.5f, 2.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -20, 7.5f, 20, 7.5f, 2.75f);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.DIRECT_ROWS_B);
    }

    private boolean trainTrackMania1Pendulum(AttackInstance attackInstance){
        if (attackInstance.stage == 0){
            if (this.alternateTrainPendulums){
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -6, -10.5f, -6, 9.5f, 5.25f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, 1.5f, -1, 20, -1, 5.25f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -3.5f, -16, 17.5f, -16, 4);
            }else{
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -20, 15.5f, 4.5f, 15.5f, 4.5f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -3.5f, -16, 17.5f, -16, 4);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -16, -20, -16, 4.5f, 4);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_1);
    }

    private boolean trainTrackMania2Pendulum(AttackInstance attackInstance){
        if (attackInstance.stage == 0){
            if (this.alternateTrainPendulums){
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -16.5f, -4.5f, 7.5f, -4.5f, 3.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -20, -13.5f, 1.5f, -13.5f, 3.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, 13, 7.5f, 13, -20, 3.25f);
            }else{
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -16.5f, 4.5f, 15.5f, 4.5f, 3.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, 13, 7.5f, 13, -20, 3.25f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, 0.5f, 1.5f, 0.5f, 16.5f, 3.75f);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_2);
    }

    private boolean trainTrackMania3Pendulum(AttackInstance attackInstance){
        if (attackInstance.stage == 0){
            if (this.alternateTrainPendulums){
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -20, -15, 4.5f, -15, 3.25f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -4.5f, 12.5f, 20, 12.5f, 4.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -10.5f, -4.5f, -10.5f, 20, 3.75f);
            }else{
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -10.5f, -4.5f, -10.5f, 20, 3.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, 3, -17.5f, 3, 5.5f, 2.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 0, -4.5f, 12.5f, 20, 12.5f, 4.75f);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_3);
    }

    private boolean trainTrackMania1Rotated90Pendulum(AttackInstance attackInstance){
        if (attackInstance.stage == 0){
            if (this.alternateTrainPendulums){
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -6, -10.5f, -6, 9.5f, 4.25f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, 1.5f, -1, 20, -1, 4.25f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -3.5f, -16, 17.5f, -16, 4);
            }else{
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -20, 15.5f, 4.5f, 15.5f, 4.5f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -3.5f, -16, 17.5f, -16, 4);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -16, -20, -16, 4.5f, 4);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_1_ROTATED_90);
    }

    private boolean trainTrackMania2Rotated90Pendulum(AttackInstance attackInstance){
        if (attackInstance.stage == 0){
            if (this.alternateTrainPendulums){
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -16.5f, -4.5f, 7.5f, -4.5f, 3.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -20, -13.5f, 1.5f, -13.5f, 3.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, 13, 7.5f, 13, -20, 3.25f);
            }else{
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -16.5f, 4.5f, 15.5f, 4.5f, 3.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, 13, 7.5f, 13, -20, 3.25f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, 0.5f, 1.5f, 0.5f, 16.5f, 3.75f);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_2_ROTATED_90);
    }

    private boolean trainTrackMania3Rotated90Pendulum(AttackInstance attackInstance){
        if (attackInstance.stage == 0){
            if (this.alternateTrainPendulums){
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -20, -15, 4.5f, -15, 3.25f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -4.5f, 12.5f, 20, 12.5f, 4.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -10.5f, -4.5f, -10.5f, 20, 3.75f);
            }else{
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -10.5f, -4.5f, -10.5f, 20, 3.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, 3, -17.5f, 3, 5.5f, 2.75f);
                this.pendulumStrike(this.spawnPos, attackInstance.tick, 0, 90, -4.5f, 12.5f, 20, 12.5f, 4.75f);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_3_ROTATED_90);
    }

    // ---------------------------------------- TRAIN PENDULUM ATTACKS END ----------------------------------------

    // ---------------------------------------- TRAIN CLOCK ARROW ATTACKS ----------------------------------------

    private boolean trainDirectRowsAClockArrow(AttackInstance attackInstance){
        if (attackInstance.stage == 0 && attackInstance.tick == 20){
            this.summonTrainArrowsAtCombatants();
            if (this.random.nextBoolean()){
                this.trainClockArrow(-16f, -14.5f, 2.875f, 30);
                this.trainClockArrow(-4f, -7.5f, 2.875f, 33);
                this.trainClockArrow(14f, -14.5f, 2.875f, 36);
                this.trainClockArrow(11f, 0f, 3.375f, 39);
                this.trainClockArrow(16f, 14.5f, 2.875f, 41);
                this.trainClockArrow(4f, 7.5f, 2.875f, 44);
                this.trainClockArrow(-14f, 14.5f, 2.875f, 47);
                this.trainClockArrow(-11f, 0f, 3.375f, 50);
            }else{
                this.trainClockArrow(14f, 14.5f, 2.875f, 30);
                this.trainClockArrow(9f, 7.5f, 2.875f, 33);
                this.trainClockArrow(-16f, 14.5f, 2.875f, 36);
                this.trainClockArrow(-5f, 7.5f, 2.875f, 39);
                this.trainClockArrow(-14f, -14.5f, 2.875f, 41);
                this.trainClockArrow(-9f, -7.5f, 2.875f, 44);
                this.trainClockArrow(16f, -14.5f, 2.875f, 47);
                this.trainClockArrow(5f, -7.5f, 2.875f, 50);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.DIRECT_ROWS_A);
    }

    private boolean trainDirectRowsBClockArrow(AttackInstance attackInstance){
        if (attackInstance.stage == 0 && attackInstance.tick == 20){
            this.summonTrainArrowsAtCombatants();
            if (this.random.nextBoolean()){
                this.trainClockArrow(14.5f, -16f, 2.875f, 30);
                this.trainClockArrow(7.5f, -4f, 2.875f, 33);
                this.trainClockArrow(14.5f, 14f, 2.875f, 36);
                this.trainClockArrow(0f, 11f, 3.375f, 39);
                this.trainClockArrow(-14.5f, 16f, 2.875f, 41);
                this.trainClockArrow(-7.5f, 4f, 2.875f, 44);
                this.trainClockArrow(-14.5f, -14f, 2.875f, 47);
                this.trainClockArrow(0f, -11f, 3.375f, 50);
            }else{
                this.trainClockArrow(-14.5f, 14f, 2.875f, 30);
                this.trainClockArrow(-7.5f, 9f, 2.875f, 33);
                this.trainClockArrow(-14.5f, -16f, 2.875f, 36);
                this.trainClockArrow(-7.5f, -5f, 2.875f, 39);
                this.trainClockArrow(14.5f, -14f, 2.875f, 41);
                this.trainClockArrow(7.5f, -9f, 2.875f, 44);
                this.trainClockArrow(14.5f, 16f, 2.875f, 47);
                this.trainClockArrow(7.5f, 5f, 2.875f, 50);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.DIRECT_ROWS_B);
    }

    private boolean trainTrackMania1ClockArrow(AttackInstance attackInstance){
        if (attackInstance.stage == 0 && attackInstance.tick == 20){
            this.summonTrainArrowsAtCombatants();
            if (this.random.nextBoolean()){
                this.trainClockArrow(-16f, -15f, 3.375f, 30);
                this.trainClockArrow(-6f, -6f, 5.375f, 33);
                this.trainClockArrow(15f, -16f, 3.375f, 36);
                this.trainClockArrow(12f, -1f, 5.375f, 39);
                this.trainClockArrow(13f, 12f, 5.875f, 41);
                this.trainClockArrow(3f, 10f, 2.375f, 44);
                this.trainClockArrow(-16f, 15.5f, 3.875f, 47);
                this.trainClockArrow(-6f, 6f, 4.375f, 50);
            }else{
                this.trainClockArrow(15f, 13f, 5.875f, 30);
                this.trainClockArrow(2.5f, 11f, 1.875f, 33);
                this.trainClockArrow(-13f, 15.5f, 3.875f, 36);
                this.trainClockArrow(10f, -1f, 5.375f, 39);
                this.trainClockArrow(-16f, -12f, 3.375f, 41);
                this.trainClockArrow(-8.5f, -12f, 2.875f, 44);
                this.trainClockArrow(12f, -16f, 3.375f, 47);
                this.trainClockArrow(-6f, 3f, 5.375f, 50);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_1);
    }

    private boolean trainTrackMania2ClockArrow(AttackInstance attackInstance){
        if (attackInstance.stage == 0 && attackInstance.tick == 20){
            this.summonTrainArrowsAtCombatants();
            if (this.random.nextBoolean()){
                this.trainClockArrow(-15f, -13.5f, 3.875f, 30);
                this.trainClockArrow(-7f, -4.5f, 3.875f, 33);
                this.trainClockArrow(13f, -16f, 3.375f, 36);
                this.trainClockArrow(3f, -4.5f, 3.875f, 39);
                this.trainClockArrow(15f, 12f, 2.375f, 41);
                this.trainClockArrow(8f, 4.5f, 3.875f, 44);
                this.trainClockArrow(-15.5f, 16f, 1.875f, 47);
                this.trainClockArrow(-3f, 4.5f, 3.875f, 50);
            }else{
                this.trainClockArrow(15.5f, 17.5f, 1.875f, 30);
                this.trainClockArrow(0.5f, 10f, 3.875f, 33);
                this.trainClockArrow(-15.5f, 13f, 1.875f, 36);
                this.trainClockArrow(12f, 4.5f, 3.875f, 39);
                this.trainClockArrow(-14f, -13.5f, 3.875f, 41);
                this.trainClockArrow(-13f, -4.5f, 3.875f, 44);
                this.trainClockArrow(13f, -13f, 3.375f, 47);
                this.trainClockArrow(0f, -4.5f, 3.875f, 50);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_2);
    }

    private boolean trainTrackMania3ClockArrow(AttackInstance attackInstance){
        if (attackInstance.stage == 0 && attackInstance.tick == 20){
            this.summonTrainArrowsAtCombatants();
            if (this.random.nextBoolean()){
                this.trainClockArrow(-16f, -15f, 3.375f, 30);
                this.trainClockArrow(-10.5f, 0f, 3.875f, 33);
                this.trainClockArrow(14f, -13.5f, 5.875f, 36);
                this.trainClockArrow(3f, -6f, 2.375f, 39);
                this.trainClockArrow(16f, 12.5f, 4.875f, 41);
                this.trainClockArrow(16f, 0f, 3.375f, 44);
                this.trainClockArrow(-13f, 14f, 5.875f, 47);
                this.trainClockArrow(-1f, 13f, 4.375f, 50);
            }else{
                this.trainClockArrow(13f, 12.5f, 4.875f, 30);
                this.trainClockArrow(3f, 3f, 2.375f, 33);
                this.trainClockArrow(-15f, 12f, 5.375f, 36);
                this.trainClockArrow(9f, -6f, 2.375f, 39);
                this.trainClockArrow(-13f, -15f, 3.375f, 41);
                this.trainClockArrow(-10.5f, 4f, 3.875f, 44);
                this.trainClockArrow(16f, -13.5f, 5.875f, 47);
                this.trainClockArrow(-3f, -4f, 2.375f, 50);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_3);
    }

    private boolean trainTrackMania1Rotated90ClockArrow(AttackInstance attackInstance){
        if (attackInstance.stage == 0 && attackInstance.tick == 20){
            this.summonTrainArrowsAtCombatants();
            if (this.random.nextBoolean()){
                this.trainClockArrow(15f, -16f, 3.375f, 30);
                this.trainClockArrow(6f, -6f, 5.375f, 33);
                this.trainClockArrow(16f, 15f, 3.375f, 36);
                this.trainClockArrow(1f, 12f, 5.375f, 39);
                this.trainClockArrow(-12f, 13f, 5.875f, 41);
                this.trainClockArrow(-10f, 3f, 2.375f, 44);
                this.trainClockArrow(-15.5f, -16f, 3.875f, 47);
                this.trainClockArrow(-6f, -6f, 4.375f, 50);
            }else{
                this.trainClockArrow(-13f, 15f, 5.875f, 30);
                this.trainClockArrow(-11f, 2.5f, 1.875f, 33);
                this.trainClockArrow(-15.5f, -13f, 3.875f, 36);
                this.trainClockArrow(1f, 10f, 5.375f, 39);
                this.trainClockArrow(12f, -16f, 3.375f, 41);
                this.trainClockArrow(12f, -8.5f, 2.875f, 44);
                this.trainClockArrow(16f, 12f, 3.375f, 47);
                this.trainClockArrow(-3f, -6f, 5.375f, 50);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_1_ROTATED_90);
    }

    private boolean trainTrackMania2Rotated90ClockArrow(AttackInstance attackInstance){
        if (attackInstance.stage == 0 && attackInstance.tick == 20){
            this.summonTrainArrowsAtCombatants();
            if (this.random.nextBoolean()){
                this.trainClockArrow(13.5f, -15f, 3.875f, 30);
                this.trainClockArrow(4.5f, -7f, 3.875f, 33);
                this.trainClockArrow(16f, 13f, 3.375f, 36);
                this.trainClockArrow(4.5f, 3f, 3.875f, 39);
                this.trainClockArrow(-12f, 15f, 2.375f, 41);
                this.trainClockArrow(-4.5f, 8f, 3.875f, 44);
                this.trainClockArrow(-16f, -15.5f, 1.875f, 47);
                this.trainClockArrow(-4.5f, -3f, 3.875f, 50);
            }else{
                this.trainClockArrow(-17.5f, 15.5f, 1.875f, 30);
                this.trainClockArrow(-10f, 0.5f, 3.875f, 33);
                this.trainClockArrow(-13f, -15.5f, 1.875f, 36);
                this.trainClockArrow(-4.5f, 12f, 3.875f, 39);
                this.trainClockArrow(13.5f, -14f, 3.875f, 41);
                this.trainClockArrow(4.5f, -13f, 3.875f, 44);
                this.trainClockArrow(13f, 13f, 3.375f, 47);
                this.trainClockArrow(4.5f, 0f, 3.875f, 50);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_2_ROTATED_90);
    }

    private boolean trainTrackMania3Rotated90ClockArrow(AttackInstance attackInstance){
        if (attackInstance.stage == 0 && attackInstance.tick == 20){
            this.summonTrainArrowsAtCombatants();
            if (this.random.nextBoolean()){
                this.trainClockArrow(15f, -16f, 3.375f, 30);
                this.trainClockArrow(0f, -10.5f, 3.875f, 33);
                this.trainClockArrow(13.5f, 14f, 5.875f, 36);
                this.trainClockArrow(6f, 3f, 2.375f, 39);
                this.trainClockArrow(-12.5f, 16f, 4.875f, 41);
                this.trainClockArrow(0f, 16f, 3.375f, 44);
                this.trainClockArrow(-14f, -13f, 5.875f, 47);
                this.trainClockArrow(-13f, -1f, 4.375f, 50);
            }else{
                this.trainClockArrow(-12.5f, 13f, 4.875f, 30);
                this.trainClockArrow(-3f, 3f, 2.375f, 33);
                this.trainClockArrow(-12f, -15f, 5.375f, 36);
                this.trainClockArrow(6f, 9f, 2.375f, 39);
                this.trainClockArrow(15f, -13f, 3.375f, 41);
                this.trainClockArrow(-4f, -10.5f, 3.875f, 44);
                this.trainClockArrow(13.5f, 16f, 5.875f, 47);
                this.trainClockArrow(4f, -3f, 2.375f, 50);
            }
        }
        return this.fullTrainAttack(attackInstance, FullTrainAttackPatterns.TRACK_MANIA_3_ROTATED_90);
    }

    private void summonTrainArrowsAtCombatants(){
        for (var player : this.getCombatants(true)){
            this.summonClockArrow(player.position(), 4f, 40);
        }
    }

    private void trainClockArrow(float x, float z, float radius, int preparationTicks){
        this.summonClockArrow(this.spawnPos.add(x, 1, z), radius, preparationTicks);
    }

    // ---------------------------------------- TRAIN CLOCK ARROW ATTACKS END ----------------------------------------

    private boolean fullTrainAttack(AttackInstance attackInstance, String patternId){
        if (attackInstance.stage == 0){
            if (attackInstance.tick == 0){
                TrainAttack.summonFullPattern(this.level(), this.spawnPos, patternId, 1f, 20, 10, 3);
            }
            if (attackInstance.tick >= PENDULUM_CHARGE_TIME){
                attackInstance.nextStage();
            }
        }else if (attackInstance.stage == 1){
            AABB arenaBox = new AABB(-ARENA_RADIUS, -10, -ARENA_RADIUS,
                    ARENA_RADIUS, ARENA_HEIGHT, ARENA_RADIUS).move(this.spawnPos);
            if (this.level().getEntitiesOfClass(TrainAttack.class, arenaBox).isEmpty()){
                this.alternateTrainPendulums = random.nextBoolean();
                return true;
            }
        }
        return false;
    }

    private boolean clockAttack(AttackInstance attackInstance) {

        var tick = attackInstance.tick;

        if (tick == 0){
            NetzachBarrier.summon(this.level(), this.spawnPos, 130, ARENA_RADIUS - 0.1f);
            ClockAttack.summon(this.level(), this.spawnPos, 20, 100, this.getTarget());
        }

        return tick >= 120;
    }

    private boolean appear(AttackInstance attackInstance) {

        var anims = this.getAnimationSystem();

        int tick = attackInstance.tick;
        int stage = attackInstance.stage;

        if (stage == 0) {
            Vec3 effectPos = this.position();
            if (spawnPos != null){
                effectPos = spawnPos;
                this.teleportTo(spawnPos.x, spawnPos.y, spawnPos.z);
            }
            anims.startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_PUSH_AWAY)
                    .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE).build())
                    .startTime(30)
                    .important()
                    .build());
            this.setVisible(true);
            BossUtil.netzachDisappearEffect(level(), effectPos);
            attackInstance.nextStage();
        }else{
            return tick >= 20;
        }

        return false;
    }

    private boolean disappear(AttackInstance attackInstance) {
        var anims = this.getAnimationSystem();

        int tick = attackInstance.tick;
        int stage = attackInstance.stage;

        if (stage == 0) {
            anims.startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_PUSH_AWAY)
                            .important()
                    .build());

            attackInstance.nextStage();
        }else if (stage == 1){

            if (tick == 18){
                this.setVisible(false);
                BossUtil.netzachDisappearEffect(level(), this.position());
            }else if (tick >= 18 + VISIBILITY_TIME + 1){
                this.teleportTo(spawnPos.x, spawnPos.y, spawnPos.z);
                return true;
            }

        }

        return false;
    }



    // ---------------------------------------- PENDULUMS ----------------------------------------

    private static final int PENDULUM_SPAWN_DELAY = 4;
    private static final int PENDULUM_CHARGE_TIME = 20;
    private static final int PENDULUM_ATTACK_DURATION = 40;
    private static final int PENDULUM_TOTAL_TIME = PENDULUM_CHARGE_TIME + 60 + PENDULUM_ATTACK_DURATION + 10 + 30;

    @SerializableField
    private int currentSimplePendulumPattern;

    @SerializableField
    private int currentHardPendulumPattern;

    @SerializableField
    private int simplePendulumRotation;

    @SerializableField
    private int hardPendulumRotation;

    private boolean simplePendulumsStrike(AttackInstance attackInstance){
        boolean ended = switch (this.currentSimplePendulumPattern){
            case 0 -> this.simpleNPendulumPattern(attackInstance);
            case 1 -> this.simpleSnakePendulumPattern(attackInstance);
            case 2 -> this.simpleCrossedPendulumPattern(attackInstance);
            case 3 -> this.simpleDiamondPendulumPattern(attackInstance);
            case 4 -> this.simplePincerPendulumPattern(attackInstance);
            case 5 -> this.simpleDiagonalGridPendulumPattern(attackInstance);
            default -> {
                this.currentSimplePendulumPattern = 0;
                yield this.simpleNPendulumPattern(attackInstance);
            }
        };

        if (ended){
            this.currentSimplePendulumPattern = (this.currentSimplePendulumPattern + 1) % 6;
            return true;
        }
        return false;
    }

    private boolean hardPendulumsStrike(AttackInstance attackInstance){
        if (attackInstance.tick == 0){
            NetzachBarrier.summon(this.level(), this.spawnPos, 130, ARENA_RADIUS - 0.1f);
            ClockAttack.summon(this.level(), this.spawnPos, 20, 100, this.getTarget());
        }

        boolean ended = switch (this.currentHardPendulumPattern){
            case 0 -> this.hardStarPendulumPattern(attackInstance);
            case 1 -> this.hardDiagonalPendulumPattern(attackInstance);
            case 2 -> this.hardLatticePendulumPattern(attackInstance);
            case 3 -> this.hardParallelPendulumPattern(attackInstance);
            case 4 -> this.hardGridPendulumPattern(attackInstance);
            default -> {
                this.currentHardPendulumPattern = 0;
                yield this.hardStarPendulumPattern(attackInstance);
            }
        };

        if (ended){
            this.currentHardPendulumPattern = (this.currentHardPendulumPattern + 1) % 5;
            return true;
        }
        return false;
    }

    private boolean simpleNPendulumPattern(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        if (tick == 0){
            this.simplePendulumRotation = this.random.nextInt(4) * 90;
        }

        this.pendulumStrike(tick, 0 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, -20, -20, -20, 20, 2.5f);
        this.pendulumStrike(tick, 1 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, -20, -20, 20, 20, 2.5f);
        this.pendulumStrike(tick, 2 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 20, 20, 20, -20, 2.5f);
        return tick >= 2 * PENDULUM_SPAWN_DELAY + PENDULUM_TOTAL_TIME;
    }

    private boolean simpleSnakePendulumPattern(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        if (tick == 0){
            this.simplePendulumRotation = this.random.nextInt(4) * 90;
        }

        this.pendulumStrike(tick, 0 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 20, -20, -20, -20, 2.5f);
        this.pendulumStrike(tick, 1 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, -20, -20, -20, 0, 2.5f);
        this.pendulumStrike(tick, 2 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, -20, 0, 20, 0, 2.5f);
        this.pendulumStrike(tick, 3 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 20, 0, 20, 20, 2.5f);
        this.pendulumStrike(tick, 4 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 20, 20, -20, 20, 2.5f);
        return tick >= 4 * PENDULUM_SPAWN_DELAY + PENDULUM_TOTAL_TIME;
    }

    private boolean simpleCrossedPendulumPattern(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        if (tick == 0){
            this.simplePendulumRotation = this.random.nextInt(4) * 90;
        }

        this.pendulumStrike(tick, 0 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, -20, -20, 0, 20, 2.5f);
        this.pendulumStrike(tick, 1 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 0, -20, -20, 20, 2.5f);
        this.pendulumStrike(tick, 2 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 20, 20, 0, -20, 2.5f);
        this.pendulumStrike(tick, 3 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 0, 20, 20, -20, 2.5f);
        return tick >= 3 * PENDULUM_SPAWN_DELAY + PENDULUM_TOTAL_TIME;
    }

    private boolean simpleDiamondPendulumPattern(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        if (tick == 0){
            this.simplePendulumRotation = this.random.nextInt(4) * 90;
        }

        this.pendulumStrike(tick, 0 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, -20, 0, 0, -20, 2.5f);
        this.pendulumStrike(tick, 1 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 0, -20, 20, 0, 2.5f);
        this.pendulumStrike(tick, 2 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 20, 0, 0, 20, 2.5f);
        this.pendulumStrike(tick, 3 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 0, 20, -20, 0, 2.5f);
        return tick >= 3 * PENDULUM_SPAWN_DELAY + PENDULUM_TOTAL_TIME;
    }

    private boolean simplePincerPendulumPattern(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        if (tick == 0){
            this.simplePendulumRotation = this.random.nextInt(4) * 90;
        }

        this.pendulumStrike(tick, 0 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, -20, -10, 20, -10, 2.5f);
        this.pendulumStrike(tick, 1 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 20, 10, -20, 10, 2.5f);
        this.pendulumStrike(tick, 2 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, -10, 20, -10, -20, 2.5f);
        this.pendulumStrike(tick, 3 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 10, -20, 10, 20, 2.5f);
        return tick >= 3 * PENDULUM_SPAWN_DELAY + PENDULUM_TOTAL_TIME;
    }

    private boolean simpleDiagonalGridPendulumPattern(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        if (tick == 0){
            this.simplePendulumRotation = this.random.nextInt(4) * 90;
        }

        this.pendulumStrike(tick, 0 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 10, -20, -20, 10, 2.5f);
        this.pendulumStrike(tick, 1 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, 20, 10, -10, -20, 2.5f);
        this.pendulumStrike(tick, 2 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, -20, -10, 10, 20, 2.5f);
        this.pendulumStrike(tick, 3 * PENDULUM_SPAWN_DELAY, this.simplePendulumRotation, -10, 20, 20, -10, 2.5f);
        return tick >= 3 * PENDULUM_SPAWN_DELAY + PENDULUM_TOTAL_TIME;
    }

    private boolean hardStarPendulumPattern(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        if (tick == 0){
            this.hardPendulumRotation = this.random.nextInt(4) * 90;
        }

        this.pendulumStrike(tick, 0 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, -20, -20, 20, 20, 2.5f);
        this.pendulumStrike(tick, 1 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 0, -20, 0, 20, 2.5f);
        this.pendulumStrike(tick, 2 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 20, 0, -20, 0, 2.5f);
        this.pendulumStrike(tick, 3 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, -20, 20, 20, -20, 2.5f);
        return tick >= 3 * PENDULUM_SPAWN_DELAY + PENDULUM_TOTAL_TIME;
    }

    private boolean hardDiagonalPendulumPattern(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        if (tick == 0){
            this.hardPendulumRotation = this.random.nextInt(4) * 90;
        }

        this.pendulumStrike(tick, 0 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, -20, 5, -5, 20, 2.5f);
        this.pendulumStrike(tick, 1 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 5, 20, -20, -5, 2.5f);
        this.pendulumStrike(tick, 2 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, -20, -20, 20, 20, 2.5f);
        this.pendulumStrike(tick, 3 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 20, 5, -5, -20, 2.5f);
        this.pendulumStrike(tick, 4 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 5, -20, 20, -5, 2.5f);
        return tick >= 4 * PENDULUM_SPAWN_DELAY + PENDULUM_TOTAL_TIME;
    }

    private boolean hardLatticePendulumPattern(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        if (tick == 0){
            this.hardPendulumRotation = this.random.nextInt(4) * 90;
        }

        this.pendulumStrike(tick, 0 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, -20, -20, 20, 20, 2.5f);
        this.pendulumStrike(tick, 1 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 0, -20, -20, 0, 2.5f);
        this.pendulumStrike(tick, 2 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 20, 0, 0, -20, 2.5f);
        this.pendulumStrike(tick, 3 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 20, -20, -20, 20, 2.5f);
        this.pendulumStrike(tick, 4 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, -20, 0, 0, 20, 2.5f);
        this.pendulumStrike(tick, 5 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 0, 20, 20, 0, 2.5f);
        return tick >= 5 * PENDULUM_SPAWN_DELAY + PENDULUM_TOTAL_TIME;
    }

    private boolean hardParallelPendulumPattern(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        if (tick == 0){
            this.hardPendulumRotation = this.random.nextInt(4) * 90;
        }

        this.pendulumStrike(tick, 0 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, -18, -20, -18, 20, 2.5f);
        this.pendulumStrike(tick, 1 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, -12, 20, -12, -20, 2.5f);
        this.pendulumStrike(tick, 2 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, -6, -20, -6, 20, 2.5f);
        this.pendulumStrike(tick, 3 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 0, 20, 0, -20, 2.5f);
        this.pendulumStrike(tick, 4 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 6, -20, 6, 20, 2.5f);
        this.pendulumStrike(tick, 5 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 12, 20, 12, -20, 2.5f);
        this.pendulumStrike(tick, 6 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 18, -20, 18, 20, 2.5f);
        return tick >= 6 * PENDULUM_SPAWN_DELAY + PENDULUM_TOTAL_TIME;
    }

    private boolean hardGridPendulumPattern(AttackInstance attackInstance){
        int tick = attackInstance.tick;
        if (tick == 0){
            this.hardPendulumRotation = this.random.nextInt(4) * 90;
        }

        this.pendulumStrike(tick, 0 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, -20, -8, 20, -8, 2.5f);
        this.pendulumStrike(tick, 1 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, -8, -20, -8, 20, 2.5f);
        this.pendulumStrike(tick, 2 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 20, 8, -20, 8, 2.5f);
        this.pendulumStrike(tick, 3 * PENDULUM_SPAWN_DELAY, this.hardPendulumRotation, 8, -20, 8, 20, 2.5f);
        return tick >= 3 * PENDULUM_SPAWN_DELAY + PENDULUM_TOTAL_TIME;
    }

    private void pendulumStrike(int tick, int tickDelay, int rotation, float startX, float startZ, float endX, float endZ, float width){
        this.pendulumStrike(this.position(), tick, tickDelay, rotation, startX, startZ, endX, endZ, width);
    }

    private void pendulumStrike(Vec3 origin, int tick, int tickDelay, int rotation, float startX, float startZ, float endX, float endZ, float width){
        if (tick != tickDelay && tick != tickDelay + PENDULUM_CHARGE_TIME){
            return;
        }

        double angle = Math.toRadians(rotation);
        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        float rotatedStartX = startX * cos - startZ * sin;
        float rotatedStartZ = startX * sin + startZ * cos;
        float rotatedEndX = endX * cos - endZ * sin;
        float rotatedEndZ = endX * sin + endZ * cos;
        float directionX = rotatedEndX - rotatedStartX;
        float directionZ = rotatedEndZ - rotatedStartZ;
        float length = (float) Math.sqrt(directionX * directionX + directionZ * directionZ);

        this.pendulumStrike(origin, tick, tickDelay, PENDULUM_CHARGE_TIME, PENDULUM_ATTACK_DURATION,
                rotatedStartX, rotatedStartZ, directionX / length, directionZ / length, length, width);
    }

    private void pendulumStrike(Vec3 origin, int tick, int tickDelay, int chargeTime, int attackDuration, float xOffset, float zOffset, float xDirection, float zDirection, float length, float width){
        tick -= tickDelay;
        if (tick == 0){
            RectanglePreparationParticleOptions options = new RectanglePreparationParticleOptions(new Vec3(xDirection,0,zDirection), length, width * 0.9f, chargeTime * 2, chargeTime, chargeTime, 1f, 0.5f, 0.2f, 0.25f);
            FDLibCalls.sendParticles((ServerLevel) this.level(), options, origin.add(xOffset, 0.01f, zOffset), 120);
        }else if (tick == chargeTime){
            Vec3 dir = new Vec3(xDirection, 0, zDirection);
            Vec3 pos = origin.add(xOffset, 0, zOffset)
                    .add(dir.normalize().scale(length / 2));
            NetzachClockPendulum.summon(this.level(), pos, dir, length / 2, width, attackDuration);
        }
    }

    // ---------------------------------------- PENDULUMS END ----------------------------------------

    private boolean gearCrush(AttackInstance attackInstance) {

        int tick = attackInstance.tick;
        int stage = attackInstance.stage;

        if (this.getTarget() == null){
            this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_IDLE)
                    .build());
            return true;
        }

        var target = this.getTarget();
        this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());

        if (stage == 0){
            this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_CAST_SOMETHING)
                            .important()
                            .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE).build())
                    .build());
            attackInstance.nextStage();
        }else if (stage == 1){

            if (tick == 6){

                var entities = this.getCombatants(true);

                for (var entity : entities){
                    NetzachGearCrushAttack.summon(this, entity, entity.getForward().multiply(1,0,1).normalize()
                            .yRot(FDMathUtil.FPI / 4 * random.nextFloat() * BossUtil.randomPlusMinus())
                    );
                }

            }else if (tick > 25){
                return true;
            }

        }

        return false;
    }

    private AABB constructArenaBox(){
        return new AABB(
                -ARENA_RADIUS,
                -10,
                -ARENA_RADIUS,
                ARENA_RADIUS,
                ARENA_HEIGHT,
                ARENA_RADIUS
        ).move(this.spawnPos != null ? this.spawnPos : this.position());
    }

    @SerializableField
    private ProjectileMovementPath jumpAndCrushPath;

    @SerializableField
    private Vec3 jumpFlyTo;

    @SerializableField
    private Vec3 crushTargetPos = null;

    private boolean jumpAndCrush(AttackInstance instance){

        int tick = instance.tick;
        int stage = instance.stage;

        if (stage == 0){
            this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_CRUSH)
                            .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE.get()).build())
                            .important()
                    .build());
            instance.nextStage();
            this.jumpFlyTo = this.position().add(0,7,0);
        } else if (stage == 1){
            if (this.getTarget() != null) {
                this.lookAt(EntityAnchorArgument.Anchor.FEET, this.getTarget().position());
            }

            this.noPhysics = true;


            if (tick < 18) {
                if (this.jumpFlyTo == null) {
                    this.jumpFlyTo = this.position().add(0, 10, 0);
                }

                this.setGravity((float) (Mob.DEFAULT_BASE_GRAVITY / 3));

                Vec3 deltaMovement = this.jumpFlyTo.subtract(this.position()).scale(0.25f);
                this.setDeltaMovement(deltaMovement);
                if (tick > 10){
                    this.setSpawnGhosts(false);
                }else{
                    this.setSpawnGhosts(true);
                }

                if (tick == 12){
                    if (this.getTarget() != null){
                        crushTargetPos = BossUtil.targetGroundPos(level(), this.getTarget().position(), 60);
                    }
                }

            }else{
                level().playSound(null, this.getX(), this.getY(), this.getZ(), BossSounds.ATTACK_DING.get(), SoundSource.HOSTILE, 3f, 1f);

                if (this.getTarget() == null || !this.getTarget().isAlive() || this.getTarget().distanceTo(this) > 80){
                    this.noPhysics = false;
                    return true;
                }else{

                    Vec3 p = crushTargetPos;
                    if (p == null){
                        p = BossUtil.targetGroundPos(level(), this.getTarget().position(), 60);
                    }

                    this.jumpAndCrushPath = new ProjectileMovementPath(2, false)
                            .addPos(this.position())
                            .addPos(p);
                }

                instance.nextStage();
            }

        }else if (stage == 2){

            if (this.getTarget() == null){
                this.noPhysics = false;
                return true;
            }

            if (this.jumpAndCrushPath == null){
                this.jumpAndCrushPath = new ProjectileMovementPath(2, false)
                        .addPos(this.position())
                        .addPos(this.getTarget().position());
            }

            if (tick > 10){

                this.setSpawnGhosts(true);
                if (this.jumpAndCrushPath.isFinished()){
                    var lastPos = this.jumpAndCrushPath.getPositions().getLast();
                    this.teleportTo(lastPos.x, lastPos.y, lastPos.z);


                    this.setGravity((float) Mob.DEFAULT_BASE_GRAVITY);
                    this.setDeltaMovement(Vec3.ZERO);
                    instance.nextStage();
                    return false;
                }
                this.jumpAndCrushPath.tick(this);
            }

        }else if (stage == 3){


            this.setGravity((float) Mob.DEFAULT_BASE_GRAVITY);

            this.setSpawnGhosts(false);
            this.noPhysics = false;
            if (tick == 0){
                this.setSpawnGhosts(true);

                level().playSound(null, this.getX(), this.getY(), this.getZ(), BossSounds.GEBURAH_RAY_SHOT.get(), SoundSource.HOSTILE, 2f, 1f);
                level().playSound(null, this.getX(), this.getY(), this.getZ(), BossSounds.MALKUTH_SWORD_EARTH_IMPACT.get(), SoundSource.HOSTILE, 2f, 1f);
                level().playSound(null, this.getX(), this.getY(), this.getZ(), BossSounds.ROCK_IMPACT.get(), SoundSource.HOSTILE, 2f, 1f);
                this.setDeltaMovement(Vec3.ZERO);
            }else if (tick == 2){

                var targets = FDTargetFinder.getEntitiesInSphere(LivingEntity.class, level(), this.position(), 3.5f, e -> !(e instanceof INetzachBossBuddy));
                for (var target : targets){
                    target.hurt(level().damageSources().magic(), 10f);
                }

                this.setSpawnGhosts(false);
                BossUtil.netzachCrush((ServerLevel) level(), this.position(), 60);

                Vec3 targetPos = this.position().add(1,0,0);
                if (this.getTarget() != null){
                    targetPos = this.getTarget().position();
                }
                Vec3 between = targetPos.subtract(this.position());

                this.spawnRollingGearsAround(between, 8, 1.5f);

                PositionedScreenShakePacket.send((ServerLevel) level(), FDShakeData.builder()
                        .frequency(10)
                        .amplitude(2.5f)
                        .inTime(0)
                        .stayTime(0)
                        .outTime(10)
                        .build(),this.position(),30);
            }
            if (tick > 25){

                return true;
            }

        }

        return false;
    }

    private void spawnRollingGearsAround(Vec3 initialDirection, int count, float speed){
        initialDirection = initialDirection.multiply(1,0,1).add(0.001,0,0).normalize();
        float angle = FDMathUtil.FPI * 2 / count;
        for (int i = 0; i < count; i++){
            Vec3 direction = initialDirection.yRot(angle * i);
            NetzachRollingGearAttack netzachRollingGearAttack = NetzachRollingGearAttack.summon(this, this.position(), direction.scale(speed));
        }
    }



    public static final int RANGED_ATTACK_THROW_GEAR = 0;

    public static final int RANGED_ATTACK_ROLLING_GEAR = 1;
    private int rangedAttackType = RANGED_ATTACK_THROW_GEAR;

    private boolean basicAttack(AttackInstance attackInstance){

        int tick = attackInstance.tick;
        int stage = attackInstance.stage;

        var target = this.getTarget();

        if (target == null){
            return false;
        }

        if (stage == 0){

            ClipContext clipContext = new ClipContext(target.position(), target.position().add(0, -2.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty());
            var result = level().clip(clipContext);
            if (result.getType() == HitResult.Type.MISS) {
                rangedAttackType = RANGED_ATTACK_THROW_GEAR;
            } else {
                if (rangedAttackType == RANGED_ATTACK_THROW_GEAR) {
                    rangedAttackType = RANGED_ATTACK_ROLLING_GEAR;
                } else {
                    rangedAttackType = RANGED_ATTACK_THROW_GEAR;
                }
            }

        }

        if (rangedAttackType == RANGED_ATTACK_ROLLING_GEAR){
            return this.throwRollingGear(attackInstance);
        }else if (rangedAttackType == RANGED_ATTACK_THROW_GEAR){
            return this.throwGear(attackInstance);
        }else{
            return true;
        }
    }

    private boolean pushAway(AttackInstance attackInstance){

        int tick = attackInstance.tick;
        int stage = attackInstance.stage;

        if (this.getTarget() == null){
            return true;
        }

        if (stage == 0) {
            this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_PUSH_AWAY)
                    .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE).build())
                            .important()
                            .setSpeed(1.25f)
                    .build());
            attackInstance.nextStage();
        } else if (stage == 1){
            if (tick == 14){

                float radius = 9;

                BossUtil.netzachPushAway((ServerLevel) level(), this.position(), 60, (int) radius * 2);

                var targets = FDTargetFinder.getEntitiesInSphere(LivingEntity.class, level(), this.position(), radius, entity -> {
                    return !(entity instanceof INetzachBossBuddy);
                });

                for (var target : targets){

                    target.hurt(level().damageSources().magic(), 1);

                    Vec3 pos = this.position();
                    Vec3 tpos = target.position();
                    Vec3 b = tpos.subtract(pos);
                    Vec3 speed = b.multiply(1,0,1).normalize().scale(3f);

                    if (target.onGround()){
                        speed = speed.add(0,0.5f,0);
                    }else{
                        speed = speed.add(0,0.5f,0);
                    }

                    if (target instanceof ServerPlayer serverPlayer){
                        serverPlayer.hasImpulse = true;
                        FDLibCalls.setServerPlayerSpeed(serverPlayer, speed);
                    }else{
                        target.setDeltaMovement(speed);
                    }

                }

            }else if (tick > 30){
                return true;
            }
        }

        return false;
    }

    private void pushAllEntitiesAway(float radius){
        BossUtil.netzachPushAway((ServerLevel) level(), this.position(), 60, (int) Math.ceil(radius * 2));

        var targets = FDTargetFinder.getEntitiesInSphere(LivingEntity.class, level(), this.position(), radius, entity -> {
            return !(entity instanceof INetzachBossBuddy);
        });

        for (var target : targets){

            Vec3 between = target.position().subtract(this.position());
            float len = (float) between.length();

            Vec3 speed = between.normalize().scale(Math.max(1, radius - len) / 6f);

            if (target.onGround()){
                speed = speed.add(0,0.5,0);
            }

            if (target instanceof ServerPlayer serverPlayer){
                serverPlayer.hasImpulse = true;
                FDLibCalls.setServerPlayerSpeed(serverPlayer, speed);
            }else{
                target.setDeltaMovement(speed);
            }

        }
    }

    private boolean isRollingGearLeftAttack;

    private boolean throwRollingGear(AttackInstance attackInstance) {

        int tick = attackInstance.tick;
        int stage = attackInstance.stage;

        if (this.getTarget() != null) {
            this.lookAt(EntityAnchorArgument.Anchor.FEET, this.getTarget().position());
        }else{
            return true;
        }


        if (stage == 0) {
            isRollingGearLeftAttack = !isRollingGearLeftAttack;
            if (isRollingGearLeftAttack) {
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_ROLLING_GEAR_LEFT)
                        .important()
                        .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE).build())
                        .build());
            }else{
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_ROLLING_GEAR_RIGHT)
                        .important()
                        .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE).build())
                        .build());
            }
            attackInstance.nextStage();
        }else if (stage == 1){

            if (tick == 9){
                Vec3 fwd = this.getLookAngle().multiply(1,0,1).normalize();
                Vec3 left = fwd.yRot(FDMathUtil.FPI / 2);

                if (isRollingGearLeftAttack){
                    Vec3 ppos = this.position().add(0,1,0).add(left.scale(-0.25f));
                    SpriteParticleOptions spriteParticleOptions = SpriteParticleOptions.builder(BossParticles.NETZACH_SLASH)
                            .xyzRotation(30,-40,0)
                            .particleLookDirection(fwd)
                            .verticalRendering()
                            .size(4f)
                            .lightenedUp()
                            .lifetime(4)
                            .build();
                    FDLibCalls.sendParticles((ServerLevel) level(), spriteParticleOptions, ppos, 60);

                }else{
                    Vec3 ppos = this.position().add(0,1,0).add(left.scale(-0.25f));
                    SpriteParticleOptions spriteParticleOptions = SpriteParticleOptions.builder(BossParticles.NETZACH_SLASH)
                            .xyzRotation(-30,40,0)
                            .particleLookDirection(fwd)
                            .verticalRendering()
                            .size(4f)
                            .lightenedUp()
                            .flipSprite()
                            .lifetime(4)
                            .build();
                    FDLibCalls.sendParticles((ServerLevel) level(), spriteParticleOptions, ppos, 60);
                }



            } else if (tick == 10){
                Vec3 fwd = this.getLookAngle().multiply(1,0,1).normalize();
                Vec3 startPos = this.position();


                level().playSound(null, this.getX(), this.getY(), this.getZ(), BossSounds.MALKUTH_SWORD_EARTH_IMPACT.get(), SoundSource.HOSTILE, 2f, 1f);

                PositionedScreenShakePacket.send((ServerLevel) level(), FDShakeData.builder()
                        .frequency(5)
                        .amplitude(2.5f)
                        .inTime(0)
                        .stayTime(0)
                        .outTime(5)
                        .build(),this.position(),60);


                SlamParticlesPacket packet = new SlamParticlesPacket(
                        new SlamParticlesPacket.SlamData(this.getOnPos(),this.position().add(0,0.5f,0),fwd)
                                .maxAngle(FDMathUtil.FPI)
                                .maxSpeed(0.5f)
                                .collectRadius(2)
                                .maxParticleLifetime(30)
                                .count(5)
                                .particleSizeMultiplier(0.75f)
                                .maxVerticalSpeedEdges(0.15f)
                                .maxVerticalSpeedCenter(0.4f)
                );
                PacketDistributor.sendToPlayersTrackingEntity(this,packet);

                for (int i = -1; i <= 1; i++) {
                    Vec3 speed = fwd.yRot(FDMathUtil.FPI / 16 * i);
                    NetzachRollingGearAttack.summon(this, startPos, speed.scale(2));
                }

            } else if (tick > 25){
                return true;
            }
        }

        return false;


    }

    private boolean isThrowGearLeftAttack = false;

    private boolean throwGear(AttackInstance attackInstance){

        int tick = attackInstance.tick;
        int stage = attackInstance.stage;

        if (this.getTarget() != null) {
            this.lookAt(EntityAnchorArgument.Anchor.FEET, this.getTarget().position());
        }else{
            return true;
        }

        if (stage == 0) {
            isThrowGearLeftAttack = !isThrowGearLeftAttack;
            if (isThrowGearLeftAttack) {
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_THROW_GEAR_LEFT)
                                .important()
                                .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE).build())
                        .build());
            }else{
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_THROW_GEAR_RIGHT)
                                .important()
                                .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_IDLE).build())
                        .build());
            }
            attackInstance.nextStage();
        }else if (stage == 1){

            if (tick == 5){
                Vec3 fwd = this.getLookAngle().multiply(1,0,1).normalize();
                Vec3 left = fwd.yRot(FDMathUtil.FPI / 2);
                Vec3 startPos = this.position().add(0,1.5,0);
                Vec3 nextPos;

                if (isThrowGearLeftAttack){
                    nextPos = startPos.add(left.scale(3)).add(0,2,0);
                }else{
                    nextPos = startPos.add(left.scale(-3)).add(0,2,0);
                }
                NetzachAerialGearAttack.summon(this, startPos, Vec3.ZERO, nextPos);
            } else if (tick == 12){
                Vec3 targetPos = this.getTarget().position();
                for (var gear : FDTargetFinder.getEntitiesInSphere(NetzachAerialGearAttack.class, level(), this.position().add(0,2,0), 20)) {
                    if (gear.getFlyTo() != null) {
                        gear.setFlyTo(null);
                        Vec3 b = targetPos.subtract(gear.position());
                        Vec3 hb = b.multiply(1,0,1);
                        Vec3 nhb = hb.normalize();

                        Vec3 aTargetPos;
                        ClipContext clipContext = new ClipContext(targetPos, targetPos.add(0,-2.5,0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty());
                        var result = level().clip(clipContext);

                        if (result.getType() == HitResult.Type.MISS){
                            aTargetPos = this.getTarget().position().add(0,this.getTarget().getBbHeight() / 2,0);
                        }else{
                            aTargetPos = result.getLocation().add(nhb.reverse().scale(3));
                        }

                        b = aTargetPos.subtract(gear.position());

                        Vec3 speed = b.normalize().scale(2.5);
                        gear.setDeltaMovement(speed);
                    }
                }
            } else if (tick > 25){
                return true;
            }
        }

        return false;
    }

    @SerializableField
    private Vec3 dashEndPos;

    @SerializableField
    private Vec3 dashStartPos;

    private boolean attackSeriesOne(AttackInstance attackInstance) {
        var system = this.getAnimationSystem();

        LivingEntity target = this.getTarget();
        if (target == null || target.distanceTo(this) > 70 || target.getY() - this.getY() > 6){
            this.noPhysics = false;
            system.startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_IDLE)
                    .build());
            dashEndPos = null;
            dashStartPos = null;
            return true;
        }

        int tick = attackInstance.tick;
        int stage = attackInstance.stage;


        if (stage == 0){
            dashStartPos = null;
            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
            this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_ATTACK_SERIES_1)
                            .important()
                    .build());
            attackInstance.nextStage();
        }else if (stage == 1){
            dashStartPos = null;
            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
            this.setSpawnGhosts(true);
            if (this.dashingStage(BossUtil.targetGroundPos(level(), target.position(), 40), tick, 10, 2, 0.25f)){
                attackInstance.nextStage();
            }
        }else if (stage == 2){
            dashStartPos = null;
            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());

            Vec3 slashDirection = this.getTarget().position().subtract(this.position()).multiply(1,0,1).normalize();

            if (tick == 5){
                Vec3 slashPos = this.position().add(slashDirection.scale(-0.4)).add(0,1.25,0);
                SpriteParticleOptions options = SpriteParticleOptions.builder(BossParticles.NETZACH_SLASH)
                        .size(3.5f)
                        .lifetime(4)
                        .xyzRotation(15,0,0)
                        .lightenedUp()
                        .particleLookDirection(slashDirection)
                        .verticalRendering()
                        .build();
                ((ServerLevel)level()).sendParticles(options, slashPos.x, slashPos.y, slashPos.z, 1, 0,0,0,0);

            }else if (tick > 14){
                attackInstance.nextStage();
            }else if (tick == 6){
                Vec2 direction = new Vec2(
                        (float) slashDirection.x,
                        (float) slashDirection.z
                );
                var targets = FDTargetFinder.getEntitiesInArc(LivingEntity.class, level(), this.position().add(0,-0.5,0), direction, FDMathUtil.FPI / 2,
                        this.getBbHeight() + 0.5f, 1.3f, e -> !(e instanceof INetzachBossBuddy));
                for (var t : targets){
                    t.hurt(level().damageSources().magic(), 2);
                }
            }else if (tick == 10) {
                Vec3 theTarget = BossUtil.targetGroundPos(level(), target.position(), 40);
                Vec3 b = theTarget.subtract(this.position()).multiply(1,0,1).normalize().scale(6);
                dashEndPos = BossUtil.targetGroundPos(level(), theTarget.add(b), 40);
            }else if (tick >= 3){
                this.setSpawnGhosts(false);
            }
        }else if (stage == 3){

            Vec3 pos = dashEndPos;
            if (pos == null){
                pos = BossUtil.targetGroundPos(level(), target.position(), 40);
                dashEndPos = pos;
            }

            if (dashStartPos == null){
                dashStartPos = this.position();
            }

            this.setSpawnGhosts(true);
            if (this.dashingStage(pos, tick, 5, 2, 0.5f)){
                Vec3 fwd = this.getLookAngle().multiply(1,0,1).normalize();
                Vec3 left = fwd.yRot(FDMathUtil.FPI / 2);
                Vec3 slashPos = this.position().add(fwd.scale(0.5f)).add(0,1.1,0).add(left.scale(-0.25));
                Vec3 circlePos1 = this.position().add(fwd.scale(0.25f)).add(0,1.1,0).add(left.scale(-0.25));
                SpriteParticleOptions options = SpriteParticleOptions.builder(BossParticles.NETZACH_POKE)
                        .size(2f)
                        .lifetime(4)
                        .lightenedUp()
                        .particleLookDirection(fwd)
                        .verticalRendering()
                        .build();
                SpriteParticleOptions options3 = SpriteParticleOptions.builder(BossParticles.NETZACH_POKE_CIRCLE)
                        .size(1.5f)
                        .lifetime(3)
                        .lightenedUp()
                        .particleLookDirection(fwd)
                        .build();
                ((ServerLevel)level()).sendParticles(options, slashPos.x, slashPos.y, slashPos.z, 1, 0,0,0,0);
                ((ServerLevel)level()).sendParticles(options3, circlePos1.x, circlePos1.y, circlePos1.z, 1, 0,0,0,0);

                var targets = FDHelpers.traceEntities(level(), dashStartPos.add(0, this.getBbHeight() / 2,0), pos.add(0, this.getBbHeight() / 2,0), 0.2f, (entity) -> {
                    return entity instanceof LivingEntity && !(entity instanceof INetzachBossBuddy);
                });
                for (var t : targets){
                    t.hurt(level().damageSources().magic(), 10);
                }

                attackInstance.nextStage();
            }


        }else if (stage == 4){


            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());

            if (tick > 3){
                Vec3 between = target.position().subtract(this.position());
                Vec3 horizontal = between.multiply(-1,0,-1);
                double len = horizontal.length();
                Vec3 pushVector = horizontal.add(0,len / 1.5f,0).normalize();
                this.setDeltaMovement(pushVector.scale(1.5));
                attackInstance.nextStage();
            }else if (tick > 1){
                this.setSpawnGhosts(false);
            }

        }else if (stage == 5){
            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
            if (tick == 11) {
                Vec3 gearPos = this.position().add(0,this.getBbHeight() / 2 + 0.5, 0).add(this.getLookAngle());

                Vec3 between = target.position().subtract(gearPos);
                Vec3 hb = between.multiply(1,0,1);

                Vec3 targetPos = target.position().add(hb.normalize().reverse().scale(1));

                Vec3 speed = targetPos.subtract(gearPos).normalize().scale(2.5f);

                NetzachAerialGearAttack.summon(this, gearPos, speed);

            }else if (tick > 20){
                attackInstance.nextStage();
            }
        }else if (stage == 6){
            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
            if (!this.onGround()){
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_FALL).build());
            }else{
                this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_FALL_END).build());
                attackInstance.nextStage();
            }
        }else if (stage == 7){
            this.lookAt(EntityAnchorArgument.Anchor.FEET, target.position());
            this.getAnimationSystem().startAnimation(MAIN_LAYER, AnimationTicker.builder(BossAnims.NETZACH_FALL_END).build());
            if (tick > 10){
                return true;
            }
        }


        return false;
    }

    private boolean dashingStage(Vec3 targetPos, int tick, int moveStartTime, int dashTime, float distanceFromTarget){
        if (tick >= moveStartTime && tick <= moveStartTime + dashTime){
            this.dashToTarget(targetPos,tick,moveStartTime,dashTime, distanceFromTarget);
            if (tick == moveStartTime + dashTime){
                return true;
            }
        } else if (tick > moveStartTime + dashTime){
            return true;
        }
        return false;
    }


    private void dashToTarget(Vec3 targetPos, int tick, int moveStartTime, int dashTime, float distanceFromTarget){
        Vec3 thisPos = this.position();
        Vec3 between = targetPos.subtract(thisPos);
        Vec3 hb = between.multiply(-1,0,-1);
        Vec3 moveToPos = targetPos.add(hb.normalize().scale(distanceFromTarget));

        int time = tick - moveStartTime;
        float p = Mth.clamp((float) time / dashTime,0, 1);
        float movePercent = FDMathUtil.lerp(0.9f,1,p);

        between = moveToPos.subtract(thisPos);

        this.setDeltaMovement(between.scale(movePercent));
    }

    //-----------------------------------------ATTACKS END-----------------------------------------

    public Vec3 getBodyPosition(float partialTick){
        var transform = this.getModelPartTransformation(this, "body", this.level().isClientSide ? getClientModel() : getServerModel(), partialTick);
        Vector3f pos = transform.transformPosition(new Vector3f(0,1,0));
        return this.getPosition(partialTick).add(pos.x, pos.y, pos.z);
    }

    private void spawnChargeUpLegSparks(){
        var ticker = this.getAnimationSystem().getTicker(MAIN_LAYER);

        if (ticker == null || ticker.getAnimation() != BossAnims.NETZACH_ULTIMATE_CHARGE_UP.get()){
            this.previousRightLegPosition = null;
            this.previousLeftLegPosition = null;
            this.legSparkRemainder = 0;
            return;
        }
        float animTime = BossAnims.NETZACH_ULTIMATE_CHARGE_UP.get().getAnimTime();
        float time = ticker.getElapsedTime();

        if (time == animTime - 10 || time == animTime - 3){
            BossClientPackets.clockOBallExplosion(this.getBodyPosition(1), 0);
        }

        if (time > 10 && time < animTime - 40 || time > animTime - 1){
            return;
        }

        var model = getClientModel();

        Matrix4f tr = this.getModelPartTransformation(this, "right_leg_1", model);
        Matrix4f tl = this.getModelPartTransformation(this, "left_leg_1", model);


        Vec3 rightLeg = this.position().add(FDMathUtil.vector3fToVec3(tr.transformPosition(new Vector3f(0,-0.25f,0))));
        Vec3 leftLeg = this.position().add(FDMathUtil.vector3fToVec3(tl.transformPosition(new Vector3f(0,-0.25f,0))));

        float progress = Mth.clamp(ticker.getElapsedTime() / (animTime - 1), 0f, 1f);
        this.legSparkRemainder += Mth.lerp(progress, 0.5f, 1f);
        int count = (int) this.legSparkRemainder;
        this.legSparkRemainder -= count;
        if (count > 0){
            this.spawnLegSparkTrail(this.previousRightLegPosition, rightLeg, count, progress);
            this.spawnLegSparkTrail(this.previousLeftLegPosition, leftLeg, count, progress);
        }
        this.previousRightLegPosition = rightLeg;
        this.previousLeftLegPosition = leftLeg;
    }

    private void spawnLegSparkTrail(Vec3 previous, Vec3 current, int count, float progress){

        float legSparkSize = 0.25f;
        double maxSpeed = Mth.lerp(progress, 0.06f, 0.2f);
        float friction = Mth.lerp(progress, 0.9f, 0.8f);

        Vec3 trail = previous == null ? Vec3.ZERO : previous.subtract(current);
        double length = trail.length();
        Vec3 direction = trail.normalize();

        for (float distance = 0; distance <= length; distance += legSparkSize){

            Vec3 position = current.add(direction.scale(distance));

            for (int j = 0; j < count; j++){
                double y = this.random.nextDouble() * 2 - 1;
                double angle = this.random.nextDouble() * 2 * Math.PI;
                double horizontal = Math.sqrt(1 - y * y);
                double speed = maxSpeed * (1 + 2 * this.random.nextDouble()) / 3;

                var spark = SpriteParticleOptions.builder(BossParticles.YELLOW_SPARK)
                        .additiveRendering()
                        .size(legSparkSize)
                        .lifetime(12 + this.random.nextInt(8))
                        .xyzRotation(this.random.nextFloat() * 360, 0, 0)
                        .xyzRotationSpeed(20 * BossUtil.randomPlusMinus(), 0, 0)
                        .friction(friction)
                        .frictionAffectsRotation()
                        .alphaDecreasing()
                        .lightenedUp()
                        .build();

                this.level().addParticle(spark, true, position.x, position.y, position.z,
                        speed * horizontal * Math.cos(angle), speed * y, speed * horizontal * Math.sin(angle));
            }
        }
    }

    private void checkChargingUpEffect(){
        if (this.tickCount % NetzachChargingUpEffectHandler.WATCHDOG_TIMEOUT != 0) return;

        var animation = this.getAnimationSystem().getTicker(MAIN_LAYER);
        if (animation == null || animation.getAnimation() != BossAnims.NETZACH_ULTIMATE_CHARGE_UP.get()) return;
        float time = animation.getElapsedTime();

        if (time < 10 || time > 150) return;

        Player player = FDClientHelpers.getClientPlayer();

        if (player == null) return;

        var hit = this.level().clip(new ClipContext(player.getEyePosition(), this.getBodyPosition(0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.MISS){
            NetzachChargingUpEffectHandler.kickWatchdog(this);
        }

    }

    private static Vec3[] TIME_STABILIZER_OFFSETS = {
            new Vec3(ARENA_RADIUS, 0,0),
            new Vec3(0, 0,ARENA_RADIUS),
            new Vec3(0, 0,-ARENA_RADIUS),
            new Vec3(-ARENA_RADIUS, 0,0)
    };

    private int ticksWithoutTarget;

    private List<TimeStabilizer> getArenaStabilizers(){
        var center = this.spawnPos != null ? this.spawnPos : this.position();
        var box = new AABB(-ARENA_RADIUS, -1, -ARENA_RADIUS, ARENA_RADIUS, ARENA_HEIGHT, ARENA_RADIUS).move(center);
        return this.level().getEntitiesOfClass(TimeStabilizer.class, box);
    }

    private void tickTargeting(List<Player> combatants){
        if (this.getTarget() != null && !combatants.contains(this.getTarget())){
            this.setTarget(null);
        }

        if (this.getTarget() == null && !combatants.isEmpty()){
            this.setTarget(combatants.get(random.nextInt(combatants.size())));
        }

        this.ticksWithoutTarget = this.getTarget() == null ? this.ticksWithoutTarget + 1 : 0;
        if (this.tickCount % 10 == 0){
            for (var stabilizer : this.getArenaStabilizers()){
                stabilizer.setPaused(this.ticksWithoutTarget > 10);
            }
        }
    }

    public void forceStabilize(){
        if (!this.getCombatants(true).isEmpty()) return;

        for (var stabilizer : this.getArenaStabilizers()){
            stabilizer.setRechargeTime(TimeStabilizer.MAX_RECHARGE_TIME);
        }
    }

    private void applyUnstableTime(List<Player> combatants){
        if (this.isDeadOrDying()) return;

        for (var player : combatants){
            if (!player.hasEffect(BossEffects.UNSTABLE_TIME)){
                player.addEffect(new MobEffectInstance(BossEffects.UNSTABLE_TIME, -1, 0, true, false));
            }
        }
    }

    private static final double POD_OFFSET = ARENA_RADIUS / (2 * Math.sqrt(2));
    private static final Vec3[] SPIRIT_POD_OFFSETS = {
            new Vec3(POD_OFFSET, 0, POD_OFFSET),
            new Vec3(-POD_OFFSET, 0, POD_OFFSET),
            new Vec3(-POD_OFFSET, 0, -POD_OFFSET),
            new Vec3(POD_OFFSET, 0, -POD_OFFSET)
    };

    private void restoreArenaEntities(){

        if (this.isDeadOrDying()) return;

        if (this.tickCount == 10){

            var origin = BlockPos.containing(this.spawnPos);
            var planks = Blocks.DARK_OAK_PLANKS.defaultBlockState();

            int radius = ARENA_RADIUS + 2;

            for (int y = 0; y < ARENA_HEIGHT; y++){
                for (int i = -radius; i < radius; i++){
                    this.level().setBlockAndUpdate(origin.offset(i, y, -radius), planks);
                    this.level().setBlockAndUpdate(origin.offset(radius, y, i), planks);
                    this.level().setBlockAndUpdate(origin.offset(-i, y, radius), planks);
                    this.level().setBlockAndUpdate(origin.offset(-radius, y, -i), planks);
                }
            }

        }

        if (this.tickCount >= 100 && this.tickCount % 20 == 0){
            for (var offset : TIME_STABILIZER_OFFSETS){
                Vec3 pos = this.spawnPos.add(offset);

                var stabilizers = level().getEntitiesOfClass(TimeStabilizer.class, new AABB(pos,pos).inflate(5));
                if (stabilizers.isEmpty()){
                    TimeStabilizer timeStabilizer = new TimeStabilizer(BossEntities.TIME_STABILIZER.get(), level());
                    timeStabilizer.setPos(pos);
                    timeStabilizer.lookAt(EntityAnchorArgument.Anchor.FEET, this.spawnPos);
                    level().addFreshEntity(timeStabilizer);
                }

            }

            for (var offset : SPIRIT_POD_OFFSETS){
                Vec3 pos = this.spawnPos.add(offset);
                if (this.level().getEntitiesOfClass(NetzachEternitySpiritPod.class, new AABB(pos, pos).inflate(1)).isEmpty()){
                    var pod = new NetzachEternitySpiritPod(BossEntities.NETZACH_ETERNITY_SPIRIT_POD.get(), this.level());
                    pod.setPos(pos);
                    pod.lookAt(EntityAnchorArgument.Anchor.FEET, this.spawnPos);
                    this.level().addFreshEntity(pod);
                }
            }
        }
    }


    private void handleVisibility(){
        if (this.isVisible()){
            this.visibilityTicks = Mth.clamp(visibilityTicks + 1, 0, VISIBILITY_TIME);
        }else{
            this.visibilityTicks = Mth.clamp(visibilityTicks - 1, 0, VISIBILITY_TIME);
        }
    }

    public float getVisibilityPercent(float pticks){
        if (!this.isVisible()){
            pticks = -pticks;
        }
        float p = Mth.clamp(visibilityTicks + pticks,0, VISIBILITY_TIME) / VISIBILITY_TIME;

        if (this.isVisible()) {
            return FDEasings.easeIn(p);
        }else{
            return FDEasings.easeOut(p);
        }
    }

    private void handleGhostSpawning(){
        if (!this.isSpawningGhosts()) return;

        Vec3 oldPos = new Vec3(xo, yo, zo);
        Vec3 currentPos = this.position();
        Vec3 b = oldPos.subtract(currentPos);
        Vec3 nb = b.normalize();
        float len = (float) b.length();
        for (float i = 0; i < len; i+=2){
            Vec3 ppos = currentPos.add(nb.scale(i));
            level().addParticle(new EntityGhostParticleOptions(this, 3), true, ppos.x, ppos.y, ppos.z,0,0,0);
        }

    }

    private double currentY;
    private double oldY;

    private Vector3f oldDirection;
    private Vector3f newDirection;

    private double externalForce;

    public float currentDisplacement = 0;
    public float oldDisplacement = 0;

    public float oldAddedForce = 0;

    private void trackSitting(){
        var ticker = this.getAnimationSystem().getTicker(MAIN_LAYER);

        this.oldY = currentY;
        this.currentY = this.getY();

        this.oldDisplacement = this.currentDisplacement;

        var vehicle = this.getVehicle();

        if (!(vehicle instanceof ClockWyvern wyvern) || ticker.getAnimation() != BossAnims.NETZACH_RIDE_DRAGON.get() || !ticker.timeEnded()){
            currentDisplacement = 0;
            oldDirection = null;
            newDirection = null;
            return;
        }

        Matrix4f transform = wyvern.getModelPartTransformation("saddle", ClockWyvern.getAnimatedModel());

        float angleForce = 0;

        if (oldDirection == null || newDirection == null){
            oldDirection = transform.transformDirection(new Vector3f(0,0,1));
            newDirection = new Vector3f(oldDirection);
        }else{
            oldDirection = newDirection;
            newDirection = transform.transformDirection(new Vector3f(0, 0, 1));

            double dot = newDirection.dot(oldDirection);
            angleForce = 5 * (1 - (float) dot);

            if (newDirection.y < oldDirection.y){
                angleForce *= -1;
            }
        }

        double yDelta = (currentY - oldY) * 5;

        float maxReturningForce = 0.22f;
        float currentReturningForce = Mth.clamp(-currentDisplacement, -maxReturningForce, maxReturningForce);

        float addedExternalForce = (float) (angleForce + yDelta);

        float addedForce = addedExternalForce + currentReturningForce;

        externalForce += addedForce;

        if (Math.abs(oldAddedForce) - Math.abs(addedExternalForce) > 0.1){
            this.externalForce -= externalForce * 1.5;
        }

        float stiffness = 0.75f;
        externalForce = Mth.clamp(externalForce, -1, 1) * stiffness;

        this.currentDisplacement += (float) externalForce;
        this.currentDisplacement = Mth.clamp(currentDisplacement, -1, 1);

        this.oldAddedForce = addedExternalForce;

    }

    @Override
    protected void tickDeath() {
        if (deathTime == 0){
            if (!this.level().isClientSide){
                for (var player : this.getCombatants(true)){
                    player.removeEffect(BossEffects.UNSTABLE_TIME);
                }
            }

            if (false){
                var box = this.constructArenaBox().inflate(10);
                for (var timeStabilizer : level().getEntitiesOfClass(TimeStabilizer.class, box)){
                    timeStabilizer.remove(RemovalReason.DISCARDED);
                }
                for (var pod : this.level().getEntitiesOfClass(NetzachEternitySpiritPod.class, box)){
                    pod.discard();
                }
            }

        }
        super.tickDeath();
    }

    @Override
    public boolean hurt(DamageSource src, float damage) {
        if (!this.level().isClientSide){

            if (this.canStun && src.getDirectEntity() instanceof Player player && player.distanceTo(this) < 4 && player.getMainHandItem().getItem() instanceof TieredItem && player.getAttackStrengthScale(0f) > 0.75f){
                this.canStun = false;
                this.stunTicks = 300;
                this.noPhysics = false;

                BossUtil.netzachQteParry(level(), player.position().add(player.getLookAngle().scale(0.9f)).add(0,player.getBbHeight() / 2,0));

                this.level().playSound(null, this.position().x, this.position().y, this.position().z, BossSounds.ATTACK_DING.get(), SoundSource.PLAYERS, 1f, 1f);
                this.level().playSound(null, this.position().x, this.position().y, this.position().z, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.PLAYERS, 1f, 1f);
                Vec3 away = player.getForward().multiply(1,0,1).normalize();
                this.setDeltaMovement(away.scale(2).add(0,0.5,0));
            }

        }
        return src.is(DamageTypes.GENERIC_KILL) && super.hurt(src, damage);
    }

    @Override
    protected double getDefaultGravity() {
        return this.entityData.get(GRAVITY);
    }

    public void setGravity(float gravity){
        this.entityData.set(GRAVITY, gravity);
    }

    public void setSpawnGhosts(boolean state){
        this.entityData.set(SPAWN_GHOSTS, state);
    }

    public boolean isSpawningGhosts(){
        return this.entityData.get(SPAWN_GHOSTS);
    }

    public boolean isVisible(){
        return this.entityData.get(VISIBLE);
    }

    public void setVisible(boolean visible){
        this.entityData.set(VISIBLE, visible);
    }


    public List<Player> getCombatants(boolean includeCreativeAndSpectator){
        return this.getCombatants(includeCreativeAndSpectator, 0);
    }

    public List<Player> getCombatants(boolean includeCreativeAndSpectator,float additionalRadius){
        float radius = ARENA_RADIUS + additionalRadius;
        return this.level().getEntitiesOfClass(Player.class,new AABB(-radius,-1,-radius,radius,ARENA_HEIGHT,radius).move(this.spawnPos != null ? this.spawnPos : this.position()),(player)->{
            return player.isAlive() && (includeCreativeAndSpectator || !(player.isCreative() || player.isSpectator()));
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GRAVITY, (float) Mob.DEFAULT_BASE_GRAVITY);
        builder.define(SPAWN_GHOSTS, false);
        builder.define(VISIBLE, true);
    }

    @Override
    public void setSpawnedBy(BossSpawnerEntity bossSpawnerEntity) {

    }

    @Override
    public void setSpawnPosition(Vec3 spawnPosition) {

    }

    @Override
    public BossSpawnerEntity getSpawner() {
        return null;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        var attackChain = tag.getCompound("attackChain");
        this.attackChain.load(attackChain);

        this.autoLoad(tag);
        this.setVisible(!tag.contains("visible") || tag.getBoolean("visible"));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.autoSave(tag);
        tag.putBoolean("visible", this.isVisible());

        var t = new CompoundTag();
        this.attackChain.save(t);
        tag.put("attackChain", t);
    }

    @EventBusSubscriber(modid = FDBosses.MOD_ID)
    public static class Events {

        @SubscribeEvent
        public static void onPlayerDeath(LivingDeathEvent event){
            if (!(event.getEntity() instanceof Player player)) return;

            var level = player.level();
            if (!level.isClientSide){
                var pos = player.position();
                var box = new AABB(pos, pos).inflate(ARENA_RADIUS * 4, ARENA_HEIGHT / 2.0, ARENA_RADIUS * 4);
                for (var netzach : level.getEntitiesOfClass(NetzachEntity.class, box)){
                    netzach.forceStabilize();
                }
            }
        }

        @SubscribeEvent
        public static void onPlayerTick(PlayerTickEvent.Post event){
            var player = event.getEntity();
            var level = player.level();
            if (!level.isClientSide){
                if (player.isAlive() && player.hasEffect(BossEffects.UNSTABLE_TIME)){
                    var pos = player.position();
                    var box = new AABB(pos, pos).inflate(ARENA_RADIUS * 2, ARENA_HEIGHT / 2.0, ARENA_RADIUS * 2);
                    int stable = level.getEntitiesOfClass(TimeStabilizer.class, box, stabilizer -> !stabilizer.isDestabilized()).size();
                    int reduction = stable >= 4 ? 6 : stable;
                    int time = PlayerUnstableTime.add(player, 4 - reduction);
                    if (time == PlayerUnstableTime.MAX_UNSTABLE_TIME){
                        player.hurt(player.damageSources().fellOutOfWorld(), BossUtil.JUST_ENOUGH_DAMAGE);
                    }
                }
            }
        }
    }
}
