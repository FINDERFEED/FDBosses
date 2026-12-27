package com.finderfeed.fdbosses.init;

import com.finderfeed.fdbosses.content.entities.hit_target.HitTargetEntity;
import com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.square_platform.SquareMovingPlatform;
import com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.wall_x.TimedMovingWallX;
import com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.wall_z.TimedMovingWallZ;
import com.finderfeed.fdbosses.content.entities.netzach.eternity_spirit_pod.NetzachEternitySpiritPod;
import com.finderfeed.fdbosses.content.entities.netzach.eternity_spirit_pod.NetzachEternitySpiritPodButton;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdbosses.content.entities.EyeOfChesedEntity;
import com.finderfeed.fdbosses.content.entities.EyeOfMalkuthEntity;
import com.finderfeed.fdbosses.content.entities.chesed_boss.ChesedBossSpawner;
import com.finderfeed.fdbosses.content.entities.chesed_boss.chesed_mini_ray.ChesedMiniRay;
import com.finderfeed.fdbosses.content.entities.chesed_boss.kinetic_field.ChesedKineticFieldEntity;
import com.finderfeed.fdbosses.content.entities.chesed_boss.ChesedEntity;
import com.finderfeed.fdbosses.content.entities.chesed_boss.ChesedFireTrailEntity;
import com.finderfeed.fdbosses.content.entities.chesed_boss.chesed_crystal.ChesedCrystalEntity;
import com.finderfeed.fdbosses.content.entities.chesed_boss.chesed_monolith.ChesedMonolith;
import com.finderfeed.fdbosses.content.entities.chesed_boss.chesed_one_shot_vertical_ray.ChesedOneShotVerticalRayEntity;
import com.finderfeed.fdbosses.content.entities.chesed_boss.chesed_vertical_ray.ChesedMovingVerticalRay;
import com.finderfeed.fdbosses.content.entities.chesed_boss.earthshatter_entity.EarthShatterEntity;
import com.finderfeed.fdbosses.content.entities.chesed_boss.electric_sphere.ChesedElectricSphereEntity;
import com.finderfeed.fdbosses.content.entities.chesed_boss.falling_block.ChesedFallingBlock;
import com.finderfeed.fdbosses.content.entities.chesed_boss.flying_block_entity.FlyingBlockEntity;
import com.finderfeed.fdbosses.content.entities.debris.DebrisEntity;
import com.finderfeed.fdbosses.content.entities.chesed_boss.radial_earthquake.RadialEarthquakeEntity;
import com.finderfeed.fdbosses.content.entities.chesed_boss.ray_reflector.ChesedRayReflector;
import com.finderfeed.fdbosses.content.entities.chesed_sword_buff.FlyingSwordEntity;
import com.finderfeed.fdbosses.content.entities.geburah.EyeOfGeburah;
import com.finderfeed.fdbosses.content.entities.geburah.GeburahBossSpawner;
import com.finderfeed.fdbosses.content.entities.geburah.GeburahEntity;
import com.finderfeed.fdbosses.content.entities.geburah.casts.GeburahCastingCircleJudgementBird;
import com.finderfeed.fdbosses.content.entities.geburah.casts.GeburahChainTrapCastCircle;
import com.finderfeed.fdbosses.content.entities.geburah.casts.GeburahRayCastingCircle;
import com.finderfeed.fdbosses.content.entities.geburah.casts.GeburahSinCrystalCastCircle;
import com.finderfeed.fdbosses.content.entities.geburah.chain_trap.ChainTrapSummonProjectile;
import com.finderfeed.fdbosses.content.entities.geburah.chain_trap.GeburahChainTrapEntity;
import com.finderfeed.fdbosses.content.entities.geburah.geburah_bell.GeburahBell;
import com.finderfeed.fdbosses.content.entities.geburah.geburah_earthquake.GeburahEarthquake;
import com.finderfeed.fdbosses.content.entities.geburah.geburah_explosive_crystal.GeburahSinCrystal;
import com.finderfeed.fdbosses.content.entities.geburah.geburah_opening_floor.GeburahOpeningFloor;
import com.finderfeed.fdbosses.content.entities.geburah.judgement_ball_projectile.JudgementBallProjectile;
import com.finderfeed.fdbosses.content.entities.geburah.judgement_bird.JudgementBirdEntity;
import com.finderfeed.fdbosses.content.entities.geburah.justice_hammer.JusticeHammerAttack;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.MalkuthAttackType;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.MalkuthEntity;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_boss_spawner.MalkuthBossSpawner;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_boulder.MalkuthBoulderEntity;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_cannon.MalkuthCannonEntity;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_cannon.MalkuthCannonProjectile;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_chain.MalkuthChainEntity;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_crush.MalkuthCrushAttack;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_earthquake.MalkuthEarthquake;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_fireball.MalkuthFireball;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_floor.MalkuthFloorEntity;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_giant_sword.MalkuthGiantSwordSlash;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_platform.MalkuthPlatform;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_repair_crystal.MalkuthRepairCrystal;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_repair_crystal.MalkuthRepairEntity;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_slash.MalkuthSlashProjectile;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.malkuth_warrior.MalkuthWarriorEntity;
import com.finderfeed.fdbosses.content.entities.netzach.NetzachRocket;
import com.finderfeed.fdbosses.content.entities.netzach.revolver_bullet.NetzachRevolverBullet;
import com.finderfeed.fdbosses.content.entities.netzach.NetzachAerialGearAttack;
import com.finderfeed.fdbosses.content.entities.netzach.NetzachEntity;
import com.finderfeed.fdbosses.content.entities.netzach.NetzachRollingGearAttack;
import com.finderfeed.fdbosses.content.entities.netzach.backtrack_entity.BacktrackEntity;
import com.finderfeed.fdbosses.content.entities.netzach.clock_attack.ClockAttack;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_clock_pendulum.NetzachClockPendulum;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon.ClockWyvern;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon.ClockWyvernChargingSpot;
import com.finderfeed.fdbosses.content.entities.netzach.stun_clock_o_ball.NetzachStunClockOBall;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon.clock_o_ball.ClockWyvernClockOBall;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_gear_crush.NetzachGearCrushAttack;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_barrier.NetzachBarrier;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_cane_attack.NetzachCaneAttack;
import com.finderfeed.fdbosses.content.entities.netzach.giant_clock_arrow_attack.GiantClockArrowAttack;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_cane_attack.NetzachCaneVisualStrike;
import com.finderfeed.fdbosses.content.entities.netzach.netzach_ghost_crush.NetzachGhostCrush;
import com.finderfeed.fdbosses.content.entities.netzach.qte.NetzachQteAttack;
import com.finderfeed.fdbosses.content.entities.netzach.periodic_sector_attack.PeriodicSectorAttack;
import com.finderfeed.fdbosses.content.entities.netzach.sector_attack.SectorAttack;
import com.finderfeed.fdbosses.content.entities.netzach.train_attack.TrainAttack;
import com.finderfeed.fdbosses.content.entities.netzach.train_attack.DoomTrain;
import com.finderfeed.fdbosses.content.entities.netzach.time_stabilizer.TimeStabilizer;
import com.finderfeed.fdbosses.content.items.geburah.DivineGear;
import com.finderfeed.fdbosses.content.items.malkuth.MalkuthFistChain;
import com.finderfeed.fdbosses.content.projectiles.ChesedBlockProjectile;
import com.finderfeed.fdbosses.content.projectiles.MalkuthPlayerFireIceBall;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;


@EventBusSubscriber(modid = FDBosses.MOD_ID)
public class BossEntities {


    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, FDBosses.MOD_ID);

    public static final Supplier<EntityType<DebrisEntity>> DEBRIS = ENTITIES.register("debris", () -> EntityType.Builder.<DebrisEntity>of(
            DebrisEntity::new, MobCategory.MISC
    )
            .sized(0.25f, 0.25f)
            .build("debris"));

    public static final Supplier<EntityType<ChesedEntity>> CHESED = ENTITIES.register("chesed",()->EntityType.Builder.<ChesedEntity>of(
            ChesedEntity::new, MobCategory.CREATURE
    )
            .sized(5f,3f)
            .build("chesed"));

    public static final Supplier<EntityType<ChesedMonolith>> CHESED_MONOLITH = ENTITIES.register("chesed_monolith",()->EntityType.Builder.<ChesedMonolith>of(
            ChesedMonolith::new, MobCategory.CREATURE
    )
            .sized(1f,3f)
            .build("chesed_monolith"));

    public static final Supplier<EntityType<EarthShatterEntity>> EARTH_SHATTER = ENTITIES.register("earth_shatter",()->EntityType.Builder.<EarthShatterEntity>of(
            EarthShatterEntity::new, MobCategory.MISC
    )
            .sized(1f,1f)
            .build("earth_shatter"));

    public static final Supplier<EntityType<ChesedBlockProjectile>> BLOCK_PROJECTILE = ENTITIES.register("block_projectile",()->EntityType.Builder.<ChesedBlockProjectile>of(
            ChesedBlockProjectile::new, MobCategory.MISC
    )
            .sized(1f,1f)
            .updateInterval(1)
            .build("block_projectile"));

    public static final Supplier<EntityType<ChesedFallingBlock>> CHESED_FALLING_BLOCK = ENTITIES.register("chesed_falling_block",()->EntityType.Builder.<ChesedFallingBlock>of(
            ChesedFallingBlock::new, MobCategory.MISC
    )
            .sized(0.2f,0.2f)
            .build("chesed_falling_block"));

    public static final Supplier<EntityType<FlyingBlockEntity>> FLYING_BLOCK = ENTITIES.register("flying_block",()->EntityType.Builder.of(
            FlyingBlockEntity::new, MobCategory.MISC
    )
            .sized(1f,1f)
            .build("flying_block"));

    public static final Supplier<EntityType<ChesedElectricSphereEntity>> CHESED_ELECTRIC_SPHERE = ENTITIES.register("chesed_electric_sphere",()->EntityType.Builder.of(
            ChesedElectricSphereEntity::new, MobCategory.MISC
    )
            .sized(1f,1f)
            .build("electric_sphere"));

    public static final Supplier<EntityType<RadialEarthquakeEntity>> RADIAL_EARTHQUAKE = ENTITIES.register("radial_earthquake",()->EntityType.Builder.of(
            RadialEarthquakeEntity::new, MobCategory.MISC
    )
            .sized(0.2f,0.2f)
            .build("radial_earthquake"));

    public static final Supplier<EntityType<EyeOfChesedEntity>> EYE_OF_CHESED = ENTITIES.register("eye_of_chesed",()->EntityType.Builder.<EyeOfChesedEntity>of(
            EyeOfChesedEntity::new, MobCategory.MISC
    )
            .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(4).build("eye_of_chesed"));

    public static final Supplier<EntityType<EyeOfMalkuthEntity>> EYE_OF_MALKUTH = ENTITIES.register("eye_of_malkuth",()->EntityType.Builder.<EyeOfMalkuthEntity>of(
            EyeOfMalkuthEntity::new, MobCategory.MISC
    )
            .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(4).build("eye_of_chesed"));

    public static final Supplier<EntityType<EyeOfGeburah>> EYE_OF_GEBURAH = ENTITIES.register("eye_of_geburah",()->EntityType.Builder.<EyeOfGeburah>of(
            EyeOfGeburah::new, MobCategory.MISC
    )
            .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(4).build("eye_of_geburah"));

    public static final Supplier<EntityType<ChesedCrystalEntity>> CHESED_CRYSTAL = ENTITIES.register("chesed_crystal",()->EntityType.Builder.of(
            ChesedCrystalEntity::new, MobCategory.MISC
    )
            .sized(3.5f,4f)
            .build("chesed_crystal"));

    public static final Supplier<EntityType<ChesedMovingVerticalRay>> CHESED_VERTICAL_RAY_ATTACK = ENTITIES.register("chesed_vertical_ray_attack",()->EntityType.Builder.of(
            ChesedMovingVerticalRay::new, MobCategory.MISC
    )
            .sized(0.25f,0.25f)
            .updateInterval(1)
            .build("chesed_vertical_ray_attack"));

    public static final Supplier<EntityType<ChesedFireTrailEntity>> CHESED_FIRE_TRAIL = ENTITIES.register("chesed_fire_trail",()->EntityType.Builder.of(
            ChesedFireTrailEntity::new, MobCategory.MISC
    )
            .sized(0.25f,0.25f)
            .build("chesed_fire_trail"));

    public static final Supplier<EntityType<ChesedKineticFieldEntity>> CHESED_KINETIC_FIELD = ENTITIES.register("chesed_kinetic_field",()->EntityType.Builder.of(
            ChesedKineticFieldEntity::new, MobCategory.MISC
    )
            .sized(0.25f,0.25f)
            .build("chesed_kinetic_field"));

    public static final Supplier<EntityType<ChesedOneShotVerticalRayEntity>> CHESED_ONE_SHOT_VERTICAL_RAY_ATTACK = ENTITIES.register("chesed_one_shot_vertical_ray_attack",()->EntityType.Builder.of(
            ChesedOneShotVerticalRayEntity::new, MobCategory.MISC
    )
            .sized(0.25f,0.25f)
            .build("chesed_one_shot_vertical_ray_attack"));

    public static final Supplier<EntityType<ChesedBossSpawner>> CHESED_BOSS_SPAWNER = ENTITIES.register("chesed_boss_spawner",()->EntityType.Builder.of(
            ChesedBossSpawner::new, MobCategory.MISC
    )
            .sized(2f,2f)
            .build("chesed_boss_spawner"));

    public static final Supplier<EntityType<ChesedRayReflector>> CHESED_RAY_REFLECTOR = ENTITIES.register("chesed_ray_reflector",()->EntityType.Builder.of(
            ChesedRayReflector::new, MobCategory.MISC
    )
            .sized(1f,2f)
            .build("chesed_ray_reflector"));


    public static final Supplier<EntityType<FlyingSwordEntity>> FLYING_SWORD = ENTITIES.register("flying_sword",()->EntityType.Builder.of(
            FlyingSwordEntity::new, MobCategory.MISC
    )
            .updateInterval(1)
            .sized(0.2f,0.2f)
            .build("flying_sword"));


    public static final Supplier<EntityType<ChesedMiniRay>> CHESED_MINI_RAY = ENTITIES.register("chesed_mini_ray",()->EntityType.Builder.of(
            ChesedMiniRay::new, MobCategory.MISC
    )
            .updateInterval(1)
            .sized(0.2f,0.2f)
            .build("chesed_mini_ray"));



    //MALKUTH

    public static final Supplier<EntityType<MalkuthEntity>> MALKUTH = ENTITIES.register("malkuth",()->EntityType.Builder.of(
            MalkuthEntity::new, MobCategory.CREATURE
    )
            .sized(1.5f,3f)
            .build("malkuth"));

    public static final Supplier<EntityType<MalkuthSlashProjectile>> MALKUTH_SLASH = ENTITIES.register("malkuth_slash",()->EntityType.Builder.of(
            MalkuthSlashProjectile::new, MobCategory.MISC
    )
            .updateInterval(1)
            .sized(0.2f,0.2f)
            .build("malkuth_slash"));

    public static final Supplier<EntityType<MalkuthCrushAttack>> MALKUTH_CRUSH = ENTITIES.register("malkuth_crush",()->EntityType.Builder.of(
            MalkuthCrushAttack::new, MobCategory.MISC
    )
            .sized(0.2f,0.2f)
            .build("malkuth_crush"));

    public static final Supplier<EntityType<MalkuthChainEntity>> MALKUTH_CHAIN = ENTITIES.register("malkuth_chain",()->EntityType.Builder.of(
            MalkuthChainEntity::new, MobCategory.MISC
    )
            .sized(0.2f,0.2f)
            .build("malkuth_chain"));

    public static final Supplier<EntityType<MalkuthEarthquake>> MALKUTH_EARTHQUAKE = ENTITIES.register("malkuth_earthquake",()->EntityType.Builder.of(
            MalkuthEarthquake::new, MobCategory.MISC
    )
            .sized(0.2f,0.2f)
            .build("malkuth_earthquake"));


    public static final Supplier<EntityType<MalkuthRepairEntity>> MALKUTH_REPAIR_ENTITY = ENTITIES.register("malkuth_repair_entity",()->EntityType.Builder.of(
            MalkuthRepairEntity::new, MobCategory.MISC
    )
            .sized(0.2f,0.2f)
            .clientTrackingRange(40)
            .setShouldReceiveVelocityUpdates(true)
            .updateInterval(1)
            .build("malkuth_repair_entity"));

    public static final Supplier<EntityType<MalkuthCannonProjectile>> MALKUTH_CANNON_PROJECTILE = ENTITIES.register("malkuth_cannon_projectile",()->EntityType.Builder.of(
            MalkuthCannonProjectile::new, MobCategory.MISC
    )
            .updateInterval(1)
            .sized(0.5f,0.5f)
            .build("malkuth_cannon_projectile"));

    public static final Supplier<EntityType<MalkuthCannonEntity>> MALKUTH_CANNON = ENTITIES.register("malkuth_cannon",()->EntityType.Builder.of(
            MalkuthCannonEntity::new, MobCategory.MISC
    )
            .sized(2f,2f)
            .build("malkuth_cannon"));

    public static final Supplier<EntityType<MalkuthBossSpawner>> MALKUTH_BOSS_SPAWNER = ENTITIES.register("malkuth_boss_spawner",()->EntityType.Builder.of(
                    MalkuthBossSpawner::new, MobCategory.MISC
            )
            .sized(1f,2f)
            .build("malkuth_boss_spawner"));

    public static final Supplier<EntityType<MalkuthGiantSwordSlash>> MALKUTH_GIANT_SWORD = ENTITIES.register("malkuth_giant_sword_slash",()->EntityType.Builder.of(
                    MalkuthGiantSwordSlash::new, MobCategory.MISC
            )
            .sized(2f,2f)
            .build("malkuth_giant_sword_slash"));

    public static final Supplier<EntityType<MalkuthRepairCrystal>> MALKUTH_REPAIR_CRYSTAL = ENTITIES.register("malkuth_repair_crystal",()->EntityType.Builder.of(
                    MalkuthRepairCrystal::new, MobCategory.MISC
            )
            .sized(2f,2f)
            .build("malkuth_repair_crystal"));

    public static final Supplier<EntityType<MalkuthBoulderEntity>> MALKUTH_BOULDER = ENTITIES.register("malkuth_boulder",()->EntityType.Builder.of(
                    MalkuthBoulderEntity::new, MobCategory.MISC
            )
            .clientTrackingRange(30)
            .sized(3f,3f)
            .build("malkuth_boulder"));

    public static final Supplier<EntityType<MalkuthPlatform>> MALKUTH_PLATFORM = ENTITIES.register("malkuth_platform",()->EntityType.Builder.of(
                    MalkuthPlatform::new, MobCategory.MISC
            )
            .clientTrackingRange(30)
            .sized(5f,1f)
            .build("malkuth_platform"));

    public static final Supplier<EntityType<MalkuthFloorEntity>> MALKUTH_FLOOR = ENTITIES.register("malkuth_floor",()->EntityType.Builder.of(
                    MalkuthFloorEntity::new, MobCategory.MISC
            )
            .sized(0.3f,0.3f)
            .build("malkuth_floor"));

    public static final Supplier<EntityType<MalkuthFireball>> MALKUTH_FIREBALL = ENTITIES.register("malkuth_fireball",()->EntityType.Builder.of(
                    MalkuthFireball::new, MobCategory.MISC
            )
            .sized(0.25f,0.25f)
            .build("malkuth_fireball"));

    public static final Supplier<EntityType<MalkuthPlayerFireIceBall>> MALKUTH_PLAYER_FIREBALL = ENTITIES.register("malkuth_player_fireball",()->EntityType.Builder.of(
                    MalkuthPlayerFireIceBall::new, MobCategory.MISC
            )
            .sized(0.25f,0.25f)
            .build("malkuth_player_fireball"));

    public static final Supplier<EntityType<MalkuthWarriorEntity>> FIRE_MALKUTH_WARRIOR = ENTITIES.register("fire_malkuth_warrior",()->EntityType.Builder.<MalkuthWarriorEntity>of(
                    (type,lvl)->new MalkuthWarriorEntity(type,lvl, MalkuthAttackType.FIRE), MobCategory.MONSTER
            )
            .sized(0.6F, 1.8F)
            .build("fire_malkuth_warrior"));

    public static final Supplier<EntityType<MalkuthWarriorEntity>> ICE_MALKUTH_WARRIOR = ENTITIES.register("ice_malkuth_warrior",()->EntityType.Builder.<MalkuthWarriorEntity>of(
                    (type,lvl)->new MalkuthWarriorEntity(type,lvl, MalkuthAttackType.ICE), MobCategory.MONSTER
            )
            .sized(0.6F, 1.8F)
            .build("ice_malkuth_warrior"));

    //GEBURAH

    public static final Supplier<EntityType<GeburahEntity>> GEBURAH = ENTITIES.register("geburah",()->EntityType.Builder.of(
                    GeburahEntity::new, MobCategory.MISC
            )
            .sized(2f,2f)
            .build("geburah"));

    public static final Supplier<EntityType<GeburahChainTrapEntity>> GEBURAH_CHAIN_TRAP = ENTITIES.register("geburah_chain_trap",()->EntityType.Builder.of(
                    GeburahChainTrapEntity::new, MobCategory.MISC
            )
            .sized(0.5f,0.5f)
            .build("geburah_chain_trap"));

    public static final Supplier<EntityType<GeburahEarthquake>> GEBURAH_EARTHQUAKE = ENTITIES.register("geburah_earthquake",()->EntityType.Builder.of(
                    GeburahEarthquake::new, MobCategory.MISC
            )
            .sized(0.2f,0.2f)
            .build("geburah_earthquake"));

    public static final Supplier<EntityType<JudgementBallProjectile>> GEBURAH_JUDGEMENT_BALL = ENTITIES.register("geburah_judgement_ball",()->EntityType.Builder.of(
                    JudgementBallProjectile::new, MobCategory.MISC
            )
            .sized(0.5f,0.5f)
            .build("geburah_judgement_ball"));

    public static final Supplier<EntityType<JusticeHammerAttack>> JUSTICE_HAMMER = ENTITIES.register("justice_hammer",()->EntityType.Builder.of(
                    JusticeHammerAttack::new, MobCategory.MISC
            )
            .sized(0.2f,0.2f)
            .build("justice_hammer"));

    public static final Supplier<EntityType<GeburahSinCrystal>> GEBURAH_SIN_CRYSTAL = ENTITIES.register("geburah_sin_crystal",()->EntityType.Builder.of(
                    GeburahSinCrystal::new, MobCategory.MISC
            )
            .updateInterval(1)
            .sized(0.2f,0.2f)
            .build("geburah_sin_crystal"));

    public static final Supplier<EntityType<GeburahSinCrystalCastCircle>> GEBURAH_CASTING_CIRCLE_SIN_CRYSTAL = ENTITIES.register("geburah_casting_circle_sin_crystal",()->EntityType.Builder.of(
                    GeburahSinCrystalCastCircle::new, MobCategory.MISC
            )
            .sized(0.2f,0.2f)
            .build("geburah_casting_circle_sin_crystal"));

    public static final Supplier<EntityType<GeburahChainTrapCastCircle>> GEBURAH_CASTING_CIRCLE_CHAIN_TRAP = ENTITIES.register("geburah_casting_circle_chain_trap",()->EntityType.Builder.of(
                    GeburahChainTrapCastCircle::new, MobCategory.MISC
            )
            .sized(0.2f,0.2f)
            .build("geburah_casting_circle_chain_trap"));

    public static final Supplier<EntityType<GeburahRayCastingCircle>> GEBURAH_CASTING_CIRCLE_RAY = ENTITIES.register("geburah_casting_circle_ray",()->EntityType.Builder.of(
                    GeburahRayCastingCircle::new, MobCategory.MISC
            )
            .sized(0.2f,0.2f)
            .build("geburah_casting_circle_ray"));

    public static final Supplier<EntityType<GeburahCastingCircleJudgementBird>> GEBURAH_CASTING_CIRCLE_JUDGEMENT_BIRD = ENTITIES.register("geburah_casting_circle_judgement_bird",()->EntityType.Builder.of(
                    GeburahCastingCircleJudgementBird::new, MobCategory.MISC
            )
            .sized(0.2f,0.2f)
            .build("geburah_casting_circle_judgement_bird"));

    public static final Supplier<EntityType<ChainTrapSummonProjectile>> GEBURAH_CHAIN_TRAP_SUMMON_PROJECTILE = ENTITIES.register("geburah_chain_trap_summon_projectile",()->EntityType.Builder.of(
                    ChainTrapSummonProjectile::new, MobCategory.MISC
            )
            .sized(0.2f,0.2f)
            .build("geburah_chain_trap_summon_projectile"));

    public static final Supplier<EntityType<JudgementBirdEntity>> JUDGEMENT_BIRD = ENTITIES.register("judgement_bird",()->EntityType.Builder.of(
                    JudgementBirdEntity::new, MobCategory.CREATURE
            )
            .sized(0.5f,1f)
            .build("judgement_bird"));

    public static final Supplier<EntityType<GeburahBell>> GEBURAH_BELL = ENTITIES.register("geburah_bell",()->EntityType.Builder.of(
                    GeburahBell::new, MobCategory.CREATURE
            )
            .sized(1f,1f)
            .build("geburah_bell"));

    public static final Supplier<EntityType<GeburahOpeningFloor>> GEBURAH_OPENING_FLOOR = ENTITIES.register("geburah_opening_floor",()->EntityType.Builder.of(
                    GeburahOpeningFloor::new, MobCategory.MISC
            )
            .sized(1f,1f)
            .build("geburah_opening_floor"));

    public static final Supplier<EntityType<GeburahBossSpawner>> GEBURAH_BOSS_SPAWNER = ENTITIES.register("geburah_boss_spawner",()->EntityType.Builder.of(
                    GeburahBossSpawner::new, MobCategory.MISC
            )
            .sized(1f,2f)
            .build("geburah_boss_spawner"));


    //NETZACH
    public static final Supplier<EntityType<HitTargetEntity>> HIT_TARGET = ENTITIES.register("hit_target", () -> EntityType.Builder.of(
                    HitTargetEntity::new, MobCategory.MISC)
            .sized(0.4f, 0.4f)
            .clientTrackingRange(10)
            .build("hit_target"));

    public static final Supplier<EntityType<SquareMovingPlatform>> TIMED_MOVING_PLATFORM = ENTITIES.register("timed_moving_platform", () -> EntityType.Builder.of(
                    SquareMovingPlatform::new, MobCategory.MISC)
            .sized(3f, 1f)
            .updateInterval(1)
            .build("timed_moving_platform"));

    public static final Supplier<EntityType<TimedMovingWallX>> TIMED_MOVING_WALL_X = ENTITIES.register("timed_moving_wall_x", () -> EntityType.Builder.of(
                    TimedMovingWallX::new, MobCategory.MISC)
            .sized(3f, 4f)
            .updateInterval(1)
            .build("timed_moving_wall_x"));

    public static final Supplier<EntityType<TimedMovingWallZ>> TIMED_MOVING_WALL_Z = ENTITIES.register("timed_moving_wall_z", () -> EntityType.Builder.of(
                    TimedMovingWallZ::new, MobCategory.MISC)
            .sized(3f, 4f)
            .updateInterval(1)
            .build("timed_moving_wall_z"));

    public static final Supplier<EntityType<NetzachEternitySpiritPod>> NETZACH_ETERNITY_SPIRIT_POD = ENTITIES.register("netzach_eternity_spirit_pod", () -> EntityType.Builder.of(
                    NetzachEternitySpiritPod::new, MobCategory.MISC)
            .sized(2.75f, 4f)
            .build("netzach_eternity_spirit_pod"));

    public static final Supplier<EntityType<NetzachEternitySpiritPodButton>> NETZACH_ETERNITY_SPIRIT_POD_BUTTON = ENTITIES.register("netzach_eternity_spirit_pod_button", () -> EntityType.Builder.of(
                    NetzachEternitySpiritPodButton::new, MobCategory.MISC)
            .sized(0.4f, 0.2f)
            .build("netzach_eternity_spirit_pod_button"));


    public static final Supplier<EntityType<NetzachQteAttack>> NETZACH_QTE = ENTITIES.register("netzach_qte", () -> EntityType.Builder.of(
                    NetzachQteAttack::new, MobCategory.MISC
            )
            .sized(0.8f, 0.8f)
            .noSave()
            .build("netzach_qte"));

    public static final Supplier<EntityType<NetzachAerialGearAttack>> NETZACH_AERIAL_GEAR = ENTITIES.register("netzach_aerial_gear",()->EntityType.Builder.of(
                    NetzachAerialGearAttack::new, MobCategory.MISC
            )
            .sized(0.25f,0.25f)
            .build("netzach_aerial_gear"));

    public static final Supplier<EntityType<NetzachEntity>> NETZACH = ENTITIES.register("netzach",()->EntityType.Builder.of(
                    NetzachEntity::new, MobCategory.MISC
            )
            .updateInterval(1)
            .sized(0.6F, 1.95F)
            .build("netzach"));

    public static final Supplier<EntityType<NetzachRollingGearAttack>> NETZACH_ROLLING_GEAR = ENTITIES.register("netzach_rolling_gear",()->EntityType.Builder.of(
                    NetzachRollingGearAttack::new, MobCategory.MISC
            )
            .sized(0.25F, 2F)
            .build("netzach_rolling_gear"));

    public static final Supplier<EntityType<NetzachRevolverBullet>> NETZACH_REVOLVER_BULLET = ENTITIES.register("netzach_revolver_bullet",
            () -> EntityType.Builder.of(NetzachRevolverBullet::new, MobCategory.MISC)
                    .sized(0.15f, 0.15f)
                    .updateInterval(1)
                    .build("netzach_revolver_bullet"));

    public static final Supplier<EntityType<PeriodicSectorAttack>> PERIODIC_SECTOR_ATTACK = ENTITIES.register("periodic_sector_attack",
            () -> EntityType.Builder.of(PeriodicSectorAttack::new, MobCategory.MISC)
                    .sized(0.2f, 0.2f)
                    .clientTrackingRange(16)
                    .build("periodic_sector_attack"));

    public static final Supplier<EntityType<NetzachBarrier>> NETZACH_BARRIER = ENTITIES.register("netzach_barrier",
            () -> EntityType.Builder.of(NetzachBarrier::new, MobCategory.MISC)
                    .sized(1, 1)
                    .clientTrackingRange(16)
                    .build("netzach_barrier"));

    public static final Supplier<EntityType<NetzachRocket>> NETZACH_ROCKET = ENTITIES.register("netzach_rocket",
            () -> EntityType.Builder.of(NetzachRocket::new, MobCategory.MISC)
                    .sized(0.35f, 0.35f)
                    .updateInterval(1)
                    .build("netzach_rocket"));

    public static final Supplier<EntityType<GiantClockArrowAttack>> GIANT_CLOCK_ARROW_ATTACK = ENTITIES.register("giant_clock_arrow_attack",
            () -> EntityType.Builder.of(GiantClockArrowAttack::new, MobCategory.MISC)
                    .sized(1, 1)
                    .clientTrackingRange(16)
                    .build("giant_clock_arrow_attack"));

    public static final Supplier<EntityType<NetzachCaneAttack>> NETZACH_CANE_ATTACK = ENTITIES.register("netzach_cane_attack",()->EntityType.Builder.of(
                    NetzachCaneAttack::new, MobCategory.MISC
            )
            .sized(1.25F, 12F)
            .build("netzach_cane_attack"));

    public static final Supplier<EntityType<NetzachCaneVisualStrike>> NETZACH_CANE_VISUAL_STRIKE = ENTITIES.register("netzach_cane_visual_strike",()->EntityType.Builder.of(
                    NetzachCaneVisualStrike::new, MobCategory.MISC
            )
            .sized(0.25F, 0.25F)
            .updateInterval(1)
            .noSave()
            .build("netzach_cane_visual_strike"));

    public static final Supplier<EntityType<NetzachGhostCrush>> NETZACH_GHOST_CRUSH = ENTITIES.register("netzach_ghost_crush",()->EntityType.Builder.of(
                    NetzachGhostCrush::new, MobCategory.MISC
            )
            .sized(0.25F, 0.25F)
            .build("netzach_ghost_crush"));

    public static final Supplier<EntityType<NetzachGearCrushAttack>> NETZACH_GEAR_CRUSH = ENTITIES.register("netzach_gear_crush",()->EntityType.Builder.of(
                    NetzachGearCrushAttack::new, MobCategory.MISC
            )
            .sized(1.5F, 1.5F)
            .build("netzach_gear_crush"));


    public static final Supplier<EntityType<BacktrackEntity>> BACKTRACK_ENTITY = ENTITIES.register("backtrack_entity",()->EntityType.Builder.of(
                    BacktrackEntity::new, MobCategory.MISC
            )
            .sized(0.6F, 1.8F)
            .clientTrackingRange(16)
            .build("backtrack_entity"));


    public static final Supplier<EntityType<SectorAttack>> SECTOR_ATTACK = ENTITIES.register("sector_attack",()->EntityType.Builder.of(
                    SectorAttack::new, MobCategory.MISC
            )
            .sized(2F, 2F)
            .build("sector_attack"));


    public static final Supplier<EntityType<NetzachClockPendulum>> NETZACH_CLOCK_PENDULUM = ENTITIES.register("netzach_clock_pendulum",()->EntityType.Builder.of(
                    NetzachClockPendulum::new, MobCategory.MISC
            )
            .sized(2F, 2F)
            .build("netzach_clock_pendulum"));


    public static final Supplier<EntityType<ClockAttack>> CLOCK_ATTACK = ENTITIES.register("clock_attack",()->EntityType.Builder.of(
                    ClockAttack::new, MobCategory.MISC
            )
            .sized(2F, 2F)
            .build("clock_attack"));

    public static final Supplier<EntityType<TimeStabilizer>> TIME_STABILIZER = ENTITIES.register("time_stabilizer",()->EntityType.Builder.of(
                    TimeStabilizer::new, MobCategory.MISC
            )
            .sized(2F, 2F)
            .build("time_stabilizer"));

    public static final Supplier<EntityType<TrainAttack>> TRAIN_ATTACK = ENTITIES.register("train_attack",()->EntityType.Builder.of(
                    TrainAttack::new, MobCategory.MISC
            )
            .clientTrackingRange(16)
            .sized(1f,1f)
            .build("train_attack"));

    public static final Supplier<EntityType<DoomTrain>> DOOM_TRAIN = ENTITIES.register("doom_train",()->EntityType.Builder.of(
                    DoomTrain::new, MobCategory.MISC
            )
            .clientTrackingRange(16)
            .updateInterval(1)
            .sized(2f,3f)
            .build("doom_train"));

    public static final Supplier<EntityType<DoomTrain>> DOOM_TRAIN_WAGON = ENTITIES.register("doom_train_wagon",()->EntityType.Builder.of(
                    DoomTrain::new, MobCategory.MISC
            )
            .clientTrackingRange(16)
            .updateInterval(1)
            .sized(2f,3f)
            .build("doom_train_wagon"));

    //ITEMS
    public static final Supplier<EntityType<MalkuthFistChain>> MALKUTH_FIST_CHAIN = ENTITIES.register("malkuth_fist_chain",()->EntityType.Builder.of(
                    MalkuthFistChain::new, MobCategory.MISC
            )
            .sized(0.25f,0.25f)
            .build("malkuth_fist_chain"));

    public static final Supplier<EntityType<DivineGear>> DIVINE_GEAR = ENTITIES.register("divine_gear",()->EntityType.Builder.of(
                    DivineGear::new, MobCategory.MISC
            )
            .sized(2f,3f)
            .build("divine_gear"));

    public static final Supplier<EntityType<ClockWyvern>> CLOCK_WYVERN = ENTITIES.register("clock_wyvern",()->EntityType.Builder.of(
                    ClockWyvern::new, MobCategory.MONSTER
            )
            .sized(2f,2f)
            .build("clock_wyvern"));

    public static final Supplier<EntityType<ClockWyvernChargingSpot>> CLOCK_WYVERN_CHARGING_SPOT = ENTITIES.register("clock_wyvern_charging_spot",()->EntityType.Builder.of(
                    ClockWyvernChargingSpot::new, MobCategory.MISC
            )
            .sized(1.5f,1.5f)
            .build("clock_wyvern_charging_spot"));

    public static final Supplier<EntityType<NetzachStunClockOBall>> NETZACH_STUN_CLOCK_O_BALL = ENTITIES.register("netzach_stun_clock_o_ball", () -> EntityType.Builder.of(
                    NetzachStunClockOBall::new, MobCategory.MISC
            )
            .sized(0.75f, 0.75f)
            .updateInterval(1)
            .build("netzach_stun_clock_o_ball"));

    public static final Supplier<EntityType<ClockWyvernClockOBall>> CLOCK_WYVERN_CLOCK_O_BALL = ENTITIES.register("clock_wyvern_clock_o_ball",()->EntityType.Builder.of(
                    ClockWyvernClockOBall::new, MobCategory.MISC
            )
            .sized(0.75f,0.75f)
            .build("clock_wyvern_clock_o_ball"));

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event){

        event.put(NETZACH.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH,20).build());
        event.put(CLOCK_WYVERN.get(), Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 100)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1)
                .build());

        event.put(GEBURAH_BELL.get(), LivingEntity.createLivingAttributes()
                        .add(Attributes.MAX_HEALTH, 2)
                .build());

        event.put(CHESED.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH,10).build());
        event.put(CHESED_ELECTRIC_SPHERE.get(), LivingEntity.createLivingAttributes().build());
        event.put(CHESED_VERTICAL_RAY_ATTACK.get(), LivingEntity.createLivingAttributes().build());
        event.put(CHESED_MONOLITH.get(), LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH,50).build());
        event.put(CHESED_CRYSTAL.get(), LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH,20).build());

        event.put(MALKUTH_CHAIN.get(), LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH,20).build());
        event.put(MALKUTH.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH,20).build());
        event.put(MALKUTH_CANNON.get(), LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH,20).build());


        event.put(GEBURAH.get(), LivingEntity.createLivingAttributes().add(Attributes.MAX_HEALTH,20).build());

        event.put(JUDGEMENT_BIRD.get(), Mob.createMobAttributes()
                        .add(Attributes.FOLLOW_RANGE, 32)
                        .add(Attributes.MOVEMENT_SPEED, 0.35f)
                .build());

        event.put(FIRE_MALKUTH_WARRIOR.get(), Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH,60)
                        .add(Attributes.MOVEMENT_SPEED, 0.23f)
                        .add(Attributes.KNOCKBACK_RESISTANCE, 1f)
                .build());

        event.put(ICE_MALKUTH_WARRIOR.get(), Mob.createMobAttributes()
                        .add(Attributes.MAX_HEALTH,60)
                        .add(Attributes.MOVEMENT_SPEED, 0.23f)
                        .add(Attributes.KNOCKBACK_RESISTANCE, 1f)
                .build());
    }

}
