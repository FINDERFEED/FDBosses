package com.finderfeed.fdbosses;

import com.finderfeed.fdbosses.content.entities.debris.DebrisEntity;

import com.finderfeed.fdbosses.client.particles.smoke_particle.BigSmokeParticleOptions;
import com.finderfeed.fdbosses.client.particles.smoke_particle.PixelatedSmokeParticleOptions;
import com.finderfeed.fdbosses.content.boss_notes.BossNote;
import com.finderfeed.fdbosses.content.entities.chesed_boss.falling_block.ChesedFallingBlock;
import com.finderfeed.fdbosses.content.entities.geburah.GeburahEntity;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.MalkuthAttackType;
import com.finderfeed.fdbosses.content.entities.malkuth_boss.MalkuthEntity;
import com.finderfeed.fdbosses.content.entities.netzach.backtrack_entity.BacktrackEffectPacket;
import com.finderfeed.fdbosses.content.entities.netzach.backtrack_entity.CancelBacktrackEffectPacket;
import com.finderfeed.fdbosses.init.BossConfigs;
import com.finderfeed.fdbosses.init.BossRegistries;
import com.finderfeed.fdbosses.packets.BossNotePacket;
import com.finderfeed.fdbosses.packets.PosLevelEventPacket;
import com.finderfeed.fdlib.FDHelpers;
import com.finderfeed.fdlib.FDLibCalls;
import com.finderfeed.fdlib.systems.particle.particle_emitter.ParticleEmitterData;
import com.finderfeed.fdlib.systems.particle.particle_emitter.processors.BoundToEntityProcessor;
import com.finderfeed.fdlib.systems.shapes.FD2DShape;
import com.finderfeed.fdlib.util.FDTargetFinder;
import com.finderfeed.fdlib.util.FDUtil;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.util.AttributeUtil;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;

import java.util.*;
import java.util.function.Predicate;

public class BossUtil {


    public static final int JUST_ENOUGH_DAMAGE = 9000000;

    public static final String BOSS_NOTES_RECEIVED = "boss_notes_received";

    public static final Random random = new Random();

    public static final TargetingConditions ALL = TargetingConditions.forNonCombat().selector(p->true).ignoreLineOfSight().ignoreInvisibilityTesting();

    public static final int CHESED_GET_BLOCKS_FROM_EARTH_EVENT = 1;
    public static final int RADIAL_EARTHQUAKE_PARTICLES = 2;
    public static final int ROCKFALL_PARTICLES = 3;
    public static final int CHESED_RAY_EXPLOSION = 4;
    public static final int CHESED_RAY_ATTACK_SMOKE = 5;
    public static final int CHESED_BOOM_PARTICLES = 6;
    public static final int MALKUTH_CANNON_SHOOT = 7;
    public static final int MALKUTH_SWORD_CHARGE_PARTICLES = 8;
    public static final int MALKUTH_FLOAT_PARTICLES = 9;
    public static final int MALKUTH_FIREBALL_EXPLODE = 10;
    public static final int MALKUTH_VOLCANO_ERRUPTION = 11;
    public static final int MALKUTH_SWORD_INSERT_PARTICLES = 12;
    public static final int MALKUTH_PLAYER_FIREBALL_EXPLODE = 13;
    public static final int GEBURAH_RAY_PARTICLES = 14;
    public static final int GEBURAH_RAY_CHARGE_PARTICLES = 15;
    public static final int GEBURAH_WEAPONS_START_LASER = 16;
    public static final int JUDGEMENT_BIRD_RAY_PARTICLES = 17;
    public static final int TRIGGER_GEBURAH_SIN_PUNISHMENT_ATTACK_EFFECT = 18;
    public static final int TRIGGER_GEBURAH_SIN_PUNISHMENT_ATTACK_IMPACT = 19;
    public static final int GEBURAH_PREPARE_RAYS = 20;
    public static final int GEBURAH_PREPARE_RAYS_FRAMES = 21;
    public static final int DIVINE_GEAR_RAY_PARTICLES = 22;
    public static final int NETZACH_GEAR_SLAM = 23;
    public static final int NETZACH_PUSH_AWAY = 24;
    public static final int NETZACH_CRUSH = 25;
    public static final int NETZACH_DISAPPEAR = 26;
    public static final int CLOCK_WYVERN_SLAM = 27;
    public static final int CLOCK_O_BALL_EXPLOSION = 28;
    public static final int NETZACH_QTE_PARRY = 29;
    public static final int NETZACH_CANE_STRIKE = 30;
    public static final int NETZACH_BAZOOKA_SHOT = 31;
    public static final int GIANT_CLOCK_ARROW_IMPACT = 32;
    public static final int CLOCK_WYVERN_SMACK = 33;
    public static final int CLOCK_WYVERN_DISAPPEAR = 34;
    public static final int CLOCK_WYVERN_BREATH = 35;
    public static final int NETZACH_ETERNITY_SPIRIT_POD_CHAIN_BROKE = 36;
    public static final int NETZACH_REVOLVER_SHOT = 37;
    public static final int NETZACH_ROCKET_EXPLOSION = 38;
    public static final int BACKTRACK_TRAIL = 39;

    public static void backtrackTrail(Level level, Vec3 from, int entityId){
        FDBossesServerScheduler.addDelayedAction(2, server -> posEvent((ServerLevel) level, from, BACKTRACK_TRAIL, entityId, 60));
    }

    public static void netzachRocketExplosion(Level level, Vec3 pos){
        posEvent((ServerLevel) level, pos, NETZACH_ROCKET_EXPLOSION, 0, 60);
    }

    public static void netzachRevolverShot(Level level, Vec3 pos, int entityId){
        posEvent((ServerLevel) level, pos, NETZACH_REVOLVER_SHOT, entityId, 60);
    }

    public static void netzachEterntitySpiritPodChainBroke(Level level, Vec3 pos){
        posEvent((ServerLevel) level, pos, NETZACH_ETERNITY_SPIRIT_POD_CHAIN_BROKE, 0, 60);
    }

    public static void clockWyvernBreath(Level level, Vec3 pos, int entityId){
        posEvent((ServerLevel) level, pos, CLOCK_WYVERN_BREATH, entityId, 60);
    }

    public static void clockWyvernDisappear(Level level, Vec3 pos, int entityId){
        posEvent((ServerLevel) level, pos, CLOCK_WYVERN_DISAPPEAR, entityId, 60);
    }

    public static void clockWyvernSmack(Level level, Vec3 pos, Vec3 forward){
        posEvent((ServerLevel) level, pos, CLOCK_WYVERN_SMACK, FDUtil.encodeDirection(forward), 60);
    }

    public static void giantClockArrowImpact(Level level, Vec3 pos, float radius){
        posEvent((ServerLevel) level, pos, GIANT_CLOCK_ARROW_IMPACT, Float.floatToIntBits(radius), 256);
    }

    public static void netzachBazookaShot(Level level, Vec3 pos, int entityId) {
        posEvent((ServerLevel) level, pos, NETZACH_BAZOOKA_SHOT, entityId, 120);
    }


    public static void netzachCaneStrike(Level level, Vec3 pos, float radius){
        posEvent((ServerLevel) level, pos, NETZACH_CANE_STRIKE, Float.floatToIntBits(radius), 120);
    }

    public static void netzachQteParry(Level level, Vec3 pos){
        posEvent((ServerLevel) level, pos, NETZACH_QTE_PARRY, 0, 60);
    }

    public static void sendBossNote(ServerPlayer player, BossNote bossNote, BossNote.Boss boss){
        var persistentData = player.getPersistentData();
        var receivedNotes = persistentData.getCompound(BOSS_NOTES_RECEIVED);
        String noteId = BossRegistries.BOSS_NOTES.getKey(bossNote).toString();
        if (!receivedNotes.getBoolean(noteId)){
            receivedNotes.putBoolean(noteId, true);
            persistentData.put(BOSS_NOTES_RECEIVED, receivedNotes);
            PacketDistributor.sendToPlayer(player, new BossNotePacket(bossNote, boss));
        }
    }

    public static void sendBossNoteToPlayers(Level level, AABB area, float radius, BossNote bossNote, BossNote.Boss boss){
        for (ServerPlayer player : FDTargetFinder.getEntitiesInCylinder(ServerPlayer.class, level, area.getBottomCenter(), (float) (area.maxX - area.minX), radius, player -> !player.isSpectator())){
            if (area.contains(player.position())){
                sendBossNote(player, bossNote, boss);
            }
        }
    }

    public static void clockOBallExplosion(Level level, Vec3 hitPos){
        posEvent((ServerLevel) level, hitPos, CLOCK_O_BALL_EXPLOSION, 0, 60);
    }

    private static final DebrisEntity.Type[] GEAR_DEBRIS_TYPES = {
            DebrisEntity.Type.GEAR_DEBRIS_1,
            DebrisEntity.Type.GEAR_DEBRIS_2,
            DebrisEntity.Type.GEAR_DEBRIS_3
    };

    public static void gearDebrisBurst(Level level, Vec3 pos, int count){
        double startAngle = level.random.nextDouble() * 2 * Math.PI;
        for (int i = 0; i < count; i++){
            double angle = startAngle + 2 * Math.PI * i / count;
            double speed = 0.35 + level.random.nextDouble() * 0.6;
            Vec3 velocity = new Vec3(Math.cos(angle) * speed, 0.3 + level.random.nextDouble() * 1.5, Math.sin(angle) * speed);
            var type = GEAR_DEBRIS_TYPES[level.random.nextInt(GEAR_DEBRIS_TYPES.length)];
            DebrisEntity.summon(level, pos, velocity, type, (float) Player.DEFAULT_BASE_GRAVITY);
        }
    }

    public static void netzachBacktrackEffectFor(ServerPlayer player, int effectTime, int flashTime){
        PacketDistributor.sendToPlayer(player, new BacktrackEffectPacket(effectTime, flashTime));
    }

    public static void cancelNetzachBacktrackEffectFor(ServerPlayer player){
        PacketDistributor.sendToPlayer(player, new CancelBacktrackEffectPacket());
    }

    public static void clockWyvernSlam(Level serverLevel, Vec3 pos, float radius){
        posEvent((ServerLevel) serverLevel, pos, CLOCK_WYVERN_SLAM, Float.floatToIntBits(radius), 60);
    }

    public static void netzachDisappearEffect(Level serverLevel, Vec3 pos){
        posEvent((ServerLevel) serverLevel, pos, NETZACH_DISAPPEAR, 0, 60);
    }

    public static int calculateNeededStepCountOnCircle(float circleRadius, float circleSectorAngle, float desiredStepLength){
        float circleLength = FDMathUtil.FPI * 2 * circleRadius;
        float p = circleSectorAngle / FDMathUtil.FPI / 2;
        circleLength *= p;
        float steps = circleLength / desiredStepLength;
        return (int) Math.ceil(steps);
    }

    public static Vec3 targetGroundPos(Level level, Vec3 pos, float verticalLimit){
        Vec3 end = pos.add(0, -verticalLimit, 0);
        ClipContext clipContext = new ClipContext(pos.add(0,0.1f,0), end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty());
        BlockHitResult result = level.clip(clipContext);
        return result.getLocation();
    }

    //accepts xz plane only
    //basically a raycast into infinite x
    public static boolean isPointIn2dShape(FD2DShape shape, Vector2f point){
        List<Vector2f> points = new ArrayList<>(shape.getPoints().stream().map(vec -> {
            return new Vector2f(vec.x, vec.z);
        }).toList());

        int intersections = 0;

        for (int i = 0; i < points.size(); i++){
            var p1 = BossUtil.getListValueCircular(points, i);
            var p2 = BossUtil.getListValueCircular(points, i + 1);

            if (p1.y > point.y && p2.y <= point.y || p1.y <= point.y && p2.y > point.y){

                if (p1.x >= point.x && p2.x >= point.x){
                    intersections++;
                } else if (p1.x > point.x && p2.x < point.x || p1.x < point.x && p2.x > point.x){
                    Vector2f nrm = getNormalPoint(p1, p2, point);
                    Vector2f normal = nrm.sub(point, new Vector2f());
                    var dot = normal.dot(new Vector2f(1,0));
                    if (dot >= 0){
                        intersections++;
                    }
                }

            }
        }

        return intersections % 2 != 0;
    }

    //pp - plane point
    public static Vector2f getNormalPoint(Vector2f pp1, Vector2f pp2, Vector2f p){
        float x1 = pp1.x;
        float y1 = pp1.y;

        float x2 = pp2.x;
        float y2 = pp2.y;

        float x3 = p.x;
        float y3 = p.y;

        float b = (y2 - y1) / (x2 - x1 + 0.000001f);

        float x = (x3 / b - y1 + y3 + b * x1) / (b + 1 / b);
        float y = b * (x - x1) + y1;

        return new Vector2f(x, y);
    }



    // accepts shape in xz plane
    // Ear clipping algorithm
    public static List<FD2DShape> splitShapeToTriangles(FD2DShape shape){

        if (shape.getPoints().size() < 3){
            return new ArrayList<>();
        }

        List<Vector2f> points = new ArrayList<>(shape.getPoints().stream().map(vec -> {
            return new Vector2f(vec.x, vec.z);
        }).toList());

        List<FD2DShape> triangles = new ArrayList<>();

        int index = 0;
        while (points.size() > 3){

            var p1 = getListValueCircular(points, index - 1);
            var p2 = getListValueCircular(points, index);
            var p3 = getListValueCircular(points, index + 1);

            if (isAngleConvex(p1,p2,p3)){

                boolean triangleValid = true;
                for (var point : points){
                    if (point.equals(p1) || point.equals(p2) || point.equals(p3)){
                        continue;
                    }
                    if (BossUtil.isPointInTriangle(p1, p2, p3, point)) {
                        triangleValid = false;
                        break;
                    }
                }

                if (triangleValid){
                    triangles.add(new FD2DShape(List.of(
                            new Vector3f(p1.x,0,p1.y),
                            new Vector3f(p2.x,0,p2.y),
                            new Vector3f(p3.x,0,p3.y)
                    )));
                    points.remove(index);
                    index = 0;
                    continue;
                }

            }

            index++;
        }

        Vector2f p1 = points.get(0);
        Vector2f p2 = points.get(1);
        Vector2f p3 = points.get(2);

        triangles.add(new FD2DShape(
                List.of(
                        new Vector3f(p1.x, 0, p1.y),
                        new Vector3f(p2.x, 0, p2.y),
                        new Vector3f(p3.x, 0, p3.y)
                )
        ));

        return triangles;
    }


    // p2 is a point where angle is checked
    public static boolean isAngleConvex(Vector2f p1, Vector2f p2, Vector2f p3){

        Vector2f v1 = p1.sub(p2, new Vector2f());
        Vector2f v2 = p3.sub(p2, new Vector2f());

        Matrix3f mat = new Matrix3f(
                1, v1.x, v2.x,
                1, v1.y, v2.y,
                1, 0,0
        );

        var det = mat.determinant();

        return det > 0;
    }

    public static <T> T getListValueCircular(List<T> list, int index){

        if (list.isEmpty()){
            return null;
        }

        index = index % list.size();

        if (index < 0){
            return list.get(list.size() + index);
        }else{
            return list.get(index);
        }

    }

    public static boolean isPointInTriangle(Vector2f p1, Vector2f p2, Vector2f p3, Vector2f point){
        Vector2f a = p2.sub(p1, new Vector2f());
        Vector2f b = p3.sub(p1, new Vector2f());
        Vector2f p = point.sub(p1, new Vector2f());

        float w1 = (p.x - a.x * p.y / (a.y + 0.00001f)) / (b.x - a.x * b.y / (a.y + 0.00001f));
        float w2 = (p.y - b.y * w1) / (a.y + 0.00001f);

        return w1 <= 1 && w2 <= 1 && w1 >= 0 && w2 >= 0
                && (w1 + w2 <= 1);
    }

    public static Vec3 matTransformDirectionVec3(Matrix4f mat, Vec3 v){
        Vector3f v1 = mat.transformDirection(
                (float)v.x,
                (float)v.y,
                (float)v.z,
                new Vector3f()
        );

        return new Vec3(v1.x,v1.y,v1.z);
    }

    public static boolean isPlayerInSurvival(Player player){
        return !player.isCreative() && !player.isSpectator();
    }

    public static int randomPlusMinus(){
        return random.nextBoolean() ? -1 : 1;
    }

    public static void createOnEarthBlockExplosionEffect(Level level, Vec3 position, Vec3 attackDirection, int intensity, BlockState fallback){
        createOnEarthBlockExplosionEffect(level, position, attackDirection, intensity, 1, fallback);
    }


    public static void createOnEarthBlockExplosionEffect(Level level, Vec3 position, Vec3 attackDirection, int intensity,float speedModifier, BlockState fallback){
        createOnEarthBlockExplosionEffect(level, position, attackDirection, intensity, speedModifier, fallback, false);
    }

    public static void createOnEarthBlockExplosionEffect(Level level, Vec3 position, Vec3 attackDirection, int intensity,float speedModifier, BlockState fallback, boolean lessParticles){
        createOnEarthBlockExplosionEffect(level, position, attackDirection, intensity, speedModifier, fallback, lessParticles, false);
    }

    public static void createOnEarthBlockExplosionEffect(Level level, Vec3 position, Vec3 attackDirection, int intensity, float speedModifier, BlockState fallback, boolean lessParticles, boolean pixelatedSmoke){

        attackDirection = attackDirection.normalize();

        Vec3 explosionVec = new Vec3(attackDirection.x,attackDirection.y,attackDirection.z);

        var states = collectStates(level, position, 1);
        if (states.isEmpty() && fallback != null){
            states.add(fallback);
        }

        if (states.isEmpty()) return;

        for (int i = 0; i < intensity; i++){

            Vec3 direction = new Vec3(0.05f + level.random.nextFloat() * 0.6f,0,0).yRot(FDMathUtil.FPI * 2 * level.random.nextFloat());

            float randomYSpeed = 0.25f + level.random.nextFloat() * 0.6f;

            Vec3 speed = new Vec3(direction.x,randomYSpeed,direction.z);

            float explosionVecContribution = 0.7f;

            speed = speed.add(
                    explosionVec.x * explosionVecContribution,
                    0,
                    explosionVec.z * explosionVecContribution
            );

            float rndOffs = level.random.nextFloat();
            Vec3 spawnOffset = position.add(direction.normalize().multiply(rndOffs,rndOffs,rndOffs));

            ChesedFallingBlock fallingBlock = ChesedFallingBlock.summon(level, states.get(level.random.nextInt(states.size())), spawnOffset, speed.scale(speedModifier), 0, 0.05f);

            fallingBlock.lessParticles = lessParticles;

            float color = 0.35f - level.random.nextFloat() * 0.05f;
            var smoke = pixelatedSmoke
                    ? PixelatedSmokeParticleOptions.builder().color(color, color, color, 0.3f).lifetime(0, 0, 25).size(0.75f).build()
                    : BigSmokeParticleOptions.builder().color(color, color, color).lifetime(0, 0, 25).size(1.5f).build();
            FDLibCalls.addParticleEmitter(level, 120, ParticleEmitterData.builder(smoke)
                    .lifetime(200)
                    .processor(new BoundToEntityProcessor(fallingBlock.getId(), Vec3.ZERO))
                    .position(spawnOffset)
                    .build());

        }

    }

    private static List<BlockState> collectStates(Level level, Vec3 pos, int radius){

        BlockPos blockPos = new BlockPos(
                (int) Math.floor(pos.x),
                (int) Math.floor(pos.y),
                (int) Math.floor(pos.z)
        );

        List<BlockState> blockStates = new ArrayList<>();


        for (int x = -radius; x <= radius; x++){
            for (int y = -radius; y <= radius; y++){
                for (int z = -radius; z <= radius; z++){

                    BlockPos offset = blockPos.offset(x,y,z);

                    BlockState blockState = level.getBlockState(offset);

                    if (!blockState.isAir() && blockState.isCollisionShapeFullBlock(level, offset)){
                        blockStates.add(blockState);
                    }

                }
            }
        }

        return blockStates;
    }


    /**
     * Air Friction? What?
     * We don't do that here
     * *Insert Black Panther meme*
     */
    public static Vec3 calculateMortarProjectileVelocity(Vec3 startPos, Vec3 endPos, double gravity, int tickTravelTime){

        Vec3 between = endPos.subtract(startPos);

        double horizontalDistance = Math.sqrt(between.x * between.x + between.z * between.z);

        double d = between.y;


        double horizontalSpeed = horizontalDistance / tickTravelTime;

        //d = vt + at^2 * 1/2
        //v = ((at^2 * 1/2) - d) / (-t)

        double verticalSpeed = ((gravity * tickTravelTime * tickTravelTime / 2) - d) / (-tickTravelTime);


        Vec3 result = between.multiply(1,0,1).normalize().multiply(horizontalSpeed,0,horizontalSpeed).add(0,verticalSpeed,0);

        return result;
    }

    public static float transformDamage(Level level, float damage){
        Difficulty difficulty = level.getDifficulty();
        switch (difficulty){
            case EASY -> {
                return BossConfigs.BOSS_CONFIG.get().easyDifficultyBossDamageMultiplier * damage;
            }
            case NORMAL -> {
                return BossConfigs.BOSS_CONFIG.get().normalDifficultyBossDamageMultiplier * damage;
            }
            case HARD -> {
                return BossConfigs.BOSS_CONFIG.get().hardDifficultyBossDamageMultiplier * damage;
            }
            case PEACEFUL -> {
                return BossConfigs.BOSS_CONFIG.get().peacefulDifficultyBossDamageMuliplier * damage;
            }
            default -> {
                return BossConfigs.BOSS_CONFIG.get().hardDifficultyBossDamageMultiplier * damage;
            }
        }
    }

    public static void geburahSinPunishmentAttackServerEffect(Level level, Vec3 pos, float radius, BlockState state){

        float length = FDMathUtil.FPI * 2 * radius;
        float step = 500 / length;
        float stonesDirStep = FDMathUtil.FPI / 8;

        for (float i = 0; i < length; i+=step){

            float p = i / length;

            Vec3 direction = new Vec3(1,0,0).yRot(FDMathUtil.FPI * 2 * p + random.nextFloat() * FDMathUtil.FPI / 16);
            Vec3 between = direction.scale(radius);
            Vec3 reversedDir = direction.reverse();
            Vec3 ppos = pos.add(between);


            int stonesCount = 2;
            for (int c = 0; c < stonesCount; c++) {
                float stonesP = c / (stonesCount - 1f);
                for (int dirswitch = -1; dirswitch <= 1; dirswitch += 2) {
                    for (int k = -1; k < 1; k++) {
                        Vec3 stoneDir = direction.scale(dirswitch).yRot(k * stonesDirStep);

                        Vec3 speed = stoneDir.scale(1.5 * (0.1f + random.nextFloat() * 0.5f) ).add(0,(0.25f + random.nextFloat() * 0.3f) * 1.25, 0);

                        float speedScale = random.nextFloat() * 0.8f + 0.1f;
                        speed = speed.multiply(speedScale,1,speedScale);

                        ChesedFallingBlock block = ChesedFallingBlock.summon(level, state, ppos.add(
                                random.nextFloat() * 2 - 1,
                                0,
                                random.nextFloat() * 2 - 1
                        ), speed,0);

                        block.softerSound = true;

                        float rnd = random.nextFloat() * 0.05f;
                        FDLibCalls.addParticleEmitter(level, 120, ParticleEmitterData.builder(BigSmokeParticleOptions.builder()
                                        .color(0.35f - rnd, 0.35f - rnd, 0.35f - rnd)
                                        .lifetime(0, 0, 10)
                                        .size(1.5f)
                                        .build())
                                .lifetime(200)
                                .processor(new BoundToEntityProcessor(block.getId(), Vec3.ZERO))
                                .position(pos)
                                .build());

                    }
                }
            }

        }

    }

    public static double getToolDamage(LivingEntity owner, Entity target, ItemStack itemStack){
        var attribute = owner.getAttribute(Attributes.ATTACK_DAMAGE);

        double base = attribute.getBaseValue();
        double damage;

        var map = AttributeUtil.getSortedModifiers(itemStack, EquipmentSlotGroup.MAINHAND);
        if (map.containsKey(Attributes.ATTACK_DAMAGE)){
            var attributes = map.get(Attributes.ATTACK_DAMAGE);

            var operationAttributes = modifierCollectionToOperationMap(attributes);

            for (var mod : operationAttributes.get(AttributeModifier.Operation.ADD_VALUE)){
                base += mod.amount();
            }

            damage = base;

            for (var mod : operationAttributes.get(AttributeModifier.Operation.ADD_MULTIPLIED_BASE)){
                damage += base * mod.amount();
            }

            for (var mod : operationAttributes.get(AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)){
                damage *= 1 + mod.amount();
            }

            DamageSource damageSource = owner.level().damageSources().mobAttack(owner);

            damage = EnchantmentHelper.modifyDamage((ServerLevel) owner.level(), itemStack, target, damageSource, (float) damage);

            return damage;
        }

        return 0;
    }

    private static Map<AttributeModifier.Operation, List<AttributeModifier>> modifierCollectionToOperationMap(Collection<AttributeModifier> collection){

        Map<AttributeModifier.Operation, List<AttributeModifier>> operationListMap = new LinkedHashMap<>();
        operationListMap.put(AttributeModifier.Operation.ADD_VALUE,new ArrayList<>());
        operationListMap.put(AttributeModifier.Operation.ADD_MULTIPLIED_BASE,new ArrayList<>());
        operationListMap.put(AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,new ArrayList<>());

        for (var mod : collection){
            operationListMap.get(mod.operation()).add(mod);
        }

        return operationListMap;
    }

    public static Predicate<Entity> entityInVerticalRadiusPredicate(Vec3 pos,float radius){
        return (entity)->{
            double x = pos.x - entity.getX();
            double z = pos.z - entity.getZ();
            return x * x + z * z <= radius * radius;
        };
    }

    public static void geburahPrepareRoundAndRoundLasers(ServerLevel serverLevel, Vec3 pos, double radius, GeburahEntity geburah){
        posEvent(serverLevel, pos, GEBURAH_PREPARE_RAYS_FRAMES, geburah.getId(), radius);
    }

    public static void geburahChargeConstantLaserParticles(ServerLevel serverLevel, Vec3 pos, double radius, GeburahEntity geburah){
        posEvent(serverLevel, pos, GEBURAH_PREPARE_RAYS, geburah.getId(), radius);
    }

    public static void geburahTriggerSinPunishmentAttackImpactEffect(ServerLevel serverLevel, Vec3 pos, double radius, int attackRadius){
        posEvent(serverLevel, pos, TRIGGER_GEBURAH_SIN_PUNISHMENT_ATTACK_IMPACT, attackRadius, radius);
    }


    public static void geburahTriggerSinPunishmentAttack(ServerLevel serverLevel, Vec3 pos, double radius, GeburahEntity geburah){
        posEvent(serverLevel, pos, TRIGGER_GEBURAH_SIN_PUNISHMENT_ATTACK_EFFECT, geburah.getId(), radius);
    }

    public static void geburahWeaponsStartLaser(ServerLevel serverLevel, Vec3 pos, double radius, GeburahEntity geburah){
        posEvent(serverLevel, pos, GEBURAH_WEAPONS_START_LASER, geburah.getId(), radius);
    }

    public static void judgementBirdRayParticles(ServerLevel serverLevel, Vec3 pos, double radius, Vec3 direction){
        posEvent(serverLevel, pos, JUDGEMENT_BIRD_RAY_PARTICLES, FDUtil.encodeDirection(direction), radius);
    }

    public static void geburahRayChargeParticles(ServerLevel serverLevel, Vec3 pos, double radius, GeburahEntity geburah){
        posEvent(serverLevel, pos, GEBURAH_RAY_CHARGE_PARTICLES, geburah.getId(), radius);
    }

    public static void geburahRayParticles(ServerLevel serverLevel, Vec3 pos, double radius, Vec3 direction){
        posEvent(serverLevel, pos, GEBURAH_RAY_PARTICLES, FDUtil.encodeDirection(direction), radius);
    }

    public static void divineGearRayParticles(ServerLevel serverLevel, Vec3 pos, double radius, Vec3 direction){
        posEvent(serverLevel, pos, DIVINE_GEAR_RAY_PARTICLES, FDUtil.encodeDirection(direction), radius);
    }

    public static void netzachGearSlam(ServerLevel serverLevel, Vec3 pos, double radius, Vec3 direction){
        posEvent(serverLevel, pos, NETZACH_GEAR_SLAM, FDUtil.encodeDirection(direction), radius);
    }

    public static void netzachPushAway(ServerLevel serverLevel, Vec3 pos, double radius, int effectSize){
        posEvent(serverLevel, pos, NETZACH_PUSH_AWAY, effectSize, radius);
    }

    public static void netzachCrush(ServerLevel serverLevel, Vec3 pos, double radius){
        posEvent(serverLevel, pos, NETZACH_CRUSH, 0, radius);
    }

    public static void malkuthSwordsInsertParticles(ServerLevel serverLevel, Vec3 pos, double radius, int malkuthEntityId){
        posEvent(serverLevel, pos, MALKUTH_SWORD_INSERT_PARTICLES, malkuthEntityId, radius);
    }

    public static void volcanoErruptionParticles(ServerLevel serverLevel, Vec3 pos, int radius16, double sendRadius){
        posEvent(serverLevel,pos,MALKUTH_VOLCANO_ERRUPTION,radius16, sendRadius);
    }

    public static void malkuthFireballExplosionParticles(ServerLevel serverLevel, Vec3 pos, MalkuthAttackType type){
        posEvent(serverLevel, pos, MALKUTH_FIREBALL_EXPLODE, type.isFire() ? 0 : 1, 60);
    }

    public static void malkuthPlayerFireballExplosionParticles(ServerLevel serverLevel, Vec3 pos, MalkuthAttackType type){
        posEvent(serverLevel, pos, MALKUTH_PLAYER_FIREBALL_EXPLODE, type.isFire() ? 0 : 1, 60);
    }

    public static void malkuthFloatParticles(ServerLevel serverLevel, MalkuthEntity malkuthEntity){
        posEvent(serverLevel, malkuthEntity.position(), MALKUTH_FLOAT_PARTICLES, malkuthEntity.getId(), 60);
    }

    public static void malkuthCannonShoot(ServerLevel serverLevel, MalkuthAttackType malkuthAttackType, Vec3 pos, Vec3 direction, double radius){
        int data = FDUtil.encodeDirection(direction);
        data <<= 1;
        if (malkuthAttackType.isFire()){
            data += 0b1;
        }
        posEvent(serverLevel,pos,MALKUTH_CANNON_SHOOT, data, radius);
    }

    public static void malkuthSwordChargeParticles(ServerLevel serverLevel, MalkuthAttackType malkuthAttackType, MalkuthEntity malkuthEntity, double radius){
        Vec3 yesIEncodeEnumIntoVec3DontJudgeMe = malkuthAttackType.isFire() ? new Vec3(1,0,0) : new Vec3(-1,0,0);
        yesIEncodeEnumIntoVec3DontJudgeMe = yesIEncodeEnumIntoVec3DontJudgeMe.add(malkuthEntity.position());
        posEvent(serverLevel, yesIEncodeEnumIntoVec3DontJudgeMe, MALKUTH_SWORD_CHARGE_PARTICLES, malkuthEntity.getId(), radius);
    }

    public static void chesedRaySmoke(ServerLevel level,Vec3 pos,Vec3 direction,double radius){
        posEvent(level,pos,CHESED_RAY_ATTACK_SMOKE, FDUtil.encodeDirection(direction),radius);
    }

    public static void chesedBoomParticles(ServerLevel level,Vec3 pos,int radiusFromCenter,double packetRadius){
        posEvent(level,pos,CHESED_BOOM_PARTICLES, radiusFromCenter,packetRadius);
    }

    public static void chesedRayExplosion(ServerLevel level,Vec3 pos,Vec3 direction,double radius,int particlesCount,float sizeModifier){
        if (particlesCount > 0xf) throw new RuntimeException("Cannot encode more than 16 particles count");
        if (sizeModifier > 1) throw new RuntimeException("Cannot encode size modifier > 1");

        direction = direction.normalize();
        int dx = (int)Math.round((direction.x + 1) / 2 * 0xff);
        int dy = (int)Math.round((direction.y + 1) / 2 * 0xff);
        int dz = (int)Math.round((direction.z + 1) / 2 * 0xff);

        int size = Math.round(sizeModifier * 0xf);


        int data = 0x00000000;
        data |= size << 28;
        data |= particlesCount << 24;
        data |= dx << 16;
        data |= dy << 8;
        data |= dz;

        posEvent(level,pos,CHESED_RAY_EXPLOSION,data,radius);

    }

    public static void posEvent(ServerLevel level, Vec3 pos, int event,int data,double radius){
        PacketDistributor.sendToPlayersNear(level,null,pos.x,pos.y,pos.z,radius,new PosLevelEventPacket(pos,event,data));
    }

    //easings.net
    public static float easeInBack(float x){
        float c1 = 1.70158f;
        float c3 = c1 + 1;
        return c3 * x * x * x - c1 * x * x;
    }

    public static boolean itemContainsModifierForAttribute(ItemStack itemStack, Holder<Attribute> attributeHolder){
        ItemAttributeModifiers modifiers = itemStack.getAttributeModifiers();
        for (var modifier : modifiers.modifiers()){
            if (modifier.attribute().value().equals(attributeHolder.value())){
                return true;
            }
        }
        return false;
    }

    public static List<Item> getItemsFromLootTable(MinecraftServer server, ResourceKey<LootTable> lootTable){
        var loot = server.reloadableRegistries().getLootTable(lootTable);
        return getItemsFromLootTable(server, loot);
    }

    public static List<Item> getItemsFromLootTable(MinecraftServer server, LootTable lootTable){

        List<Item> items = new ArrayList<>();

        for (var pool : lootTable.pools){

            for (var entry : pool.entries){

                if (entry instanceof LootItem lootItem){
                    items.add(lootItem.item.value());
                }else if (entry instanceof NestedLootTable nestedLootTable){

                    var contents = nestedLootTable.contents;
                    var left = contents.left();
                    var right = contents.right();
                    if (right.isPresent()){
                        var loot = right.get();
                        items.addAll(getItemsFromLootTable(server, loot));
                    }else if (left.isPresent()){
                        var loot = left.get();
                        items.addAll(getItemsFromLootTable(server, loot));
                    }
                }

            }


        }

        return items;
    }

    public static class StructureTags {

        public static final TagKey<Structure> EYE_OF_CHESED_LOCATED = create("eye_of_chesed_located");
        public static final TagKey<Structure> EYE_OF_MALKUTH_LOCATED = create("eye_of_malkuth_located");
        public static final TagKey<Structure> EYE_OF_GEBURAH_LOCATED = create("eye_of_geburah_located");

        private static TagKey<Structure> create(String id) {
            return TagKey.create(Registries.STRUCTURE, FDBosses.location(id));
        }
    }

}
