package com.finderfeed.fdbosses.content.entities.netzach.sector_attack;

import com.finderfeed.fdbosses.content.entities.netzach.INetzachBossBuddy;
import com.finderfeed.fdbosses.BossUtil;
import com.finderfeed.fdbosses.client.BossParticles;
import com.finderfeed.fdbosses.client.particles.vanilla_like.SpriteParticleOptions;
import com.finderfeed.fdbosses.content.entities.OwnableEntity;
import com.finderfeed.fdbosses.content.util.HorizontalCircleRandomDirections;
import com.finderfeed.fdbosses.init.BossEntities;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import com.finderfeed.fdlib.systems.shapes.FD2DShape;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Random;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class SectorAttack extends OwnableEntity implements AutoSerializable {

    public static final int MAX_ATTACK_DELAY_TIME = 5;
    public static final int ATTACK_TIME = 4;

    public static final EntityDataAccessor<Boolean> FOLLOWING_OWNER = SynchedEntityData.defineId(SectorAttack.class, EntityDataSerializers.BOOLEAN);

    @SerializableField
    private String attackShapeId;

    @SerializableField
    private int timeUntilAttack;

    protected int ticksAfterAttack = 0;

    protected List<Vector2f> attackVisualOffsets = null;

    private Vec3 ownerPos;


    public static void summon(LivingEntity target, String shapeId, int attackTime){
        SectorAttack sectorAttack = new SectorAttack(BossEntities.SECTOR_ATTACK.get(), target.level());
        sectorAttack.setOwner(target);
        sectorAttack.attackShapeId = shapeId;
        sectorAttack.setPos(BossUtil.targetGroundPos(target.level(), target.position(), 40));
        sectorAttack.timeUntilAttack = attackTime;
        target.level().addFreshEntity(sectorAttack);
    }

    public SectorAttack(EntityType<?> p_19870_, Level p_19871_) {
        super(p_19870_, p_19871_);
    }

    @Override
    public void tick() {
        super.tick();

        if (!level().isClientSide){
            if (tickCount % 10 == 0 && !ShapesRegistry.SHAPES.containsKey(this.getAttackShapeId())){
                this.remove(RemovalReason.DISCARDED);
            }

            if (timeUntilAttack == 0){
                this.setFollowingOwner(false);
            }

            if (ticksAfterAttack > 80){
                this.remove(RemovalReason.DISCARDED);
            }

            timeUntilAttack = Mth.clamp(timeUntilAttack - 1, 0, Integer.MAX_VALUE);

            if (ticksAfterAttack == ATTACK_TIME - 1){
                this.damageEntities();
            }

        }

        if (this.isFollowingOwner()){
            var owner = this.getOwner();
            if (owner != null){
                this.ownerPos = owner.position();
            }
        }else{
            this.smashParticles(ticksAfterAttack);
            ticksAfterAttack++;
        }

    }

    private void damageEntities(){
        var shape = this.getAttackShape();
        if (shape == null){
            return;
        }

        Vec3 center = this.getOwnerPos();
        if (center == null){
            center = this.position();
        }

        AABB box = new AABB(
                center.x + shape.getMinBoundX(), this.getY(), center.z + shape.getMinBoundZ(),
                center.x + shape.getMaxBoundX(), this.getY() + 10, center.z + shape.getMaxBoundZ()
        );

        for (var entity : this.level().getEntitiesOfClass(LivingEntity.class, box, e -> !(e instanceof INetzachBossBuddy))){
            Vector2f point = new Vector2f((float) (entity.getX() - center.x), (float) (entity.getZ() - center.z));
            for (var part : shape.getShapes()){
                if (BossUtil.isPointIn2dShape(part, point)){
                    entity.hurt(this.damageSources().magic(), 1);
                    break;
                }
            }
        }
    }

    private void smashParticles(int tick){

        tick -= ATTACK_TIME - 1;

        if (tick > MAX_ATTACK_DELAY_TIME) return;

        var attackVisualOffsets = this.getAttackVisualOffsets();

        for (int k = 0; k < attackVisualOffsets.size(); k++){

            var rand = this.generateRandomForAttackVisual(k);
            int delay = this.getAttackDelayForAttackVisual(rand);

            var pos = this.getOwnerPos();
            if (pos == null){
                pos = this.position();
            }

            if (delay == tick) {
                var offset = attackVisualOffsets.get(k);

                double x = offset.x + pos.x;
                double z = offset.y + pos.z;

                for (int i = 0; i < 2; i++) {

                    for (var dir : new HorizontalCircleRandomDirections(random, 6, 1)) {

                        Vec3 ppos = dir.scale(random.nextFloat() * 4f).add(x, this.getY(), z);
                        float vSpeed = 0.1f + random.nextFloat() * 0.9f;
                        float hSpeed = 0.1f + random.nextFloat() * 0.5f;

                        var options = SpriteParticleOptions.builder(BossParticles.YELLOW_SPARK)
                                .additiveRendering()
                                .friction(0.7f)
                                .lightenedUp()
                                .lifetime(random.nextInt(20, 25))
                                .quadSizeDecreasing()
                                .frictionAffectsRotation()
                                .xyzRotationSpeed(random.nextInt(0, 360), 0, 0)
                                .xyzRotationSpeed(BossUtil.randomPlusMinus() * 20, 0, 0)
                                .size(random.nextFloat() * 0.5f + 0.1f)
                                .build();

                        level().addParticle(options, true, ppos.x, ppos.y, ppos.z,
                                hSpeed * dir.x,
                                vSpeed,
                                hSpeed * dir.z
                        );


                    }

                }

            }
        }

    }

    protected int getAttackDelayForAttackVisual(Random generatedRandom){
        return generatedRandom.nextInt(MAX_ATTACK_DELAY_TIME);
    }

    protected Random generateRandomForAttackVisual(int i){
        return new Random((this.getId() + i * 32L) * 343L);
    }

    public List<Vector2f> getAttackVisualOffsets() {
        if (this.attackVisualOffsets == null){
            var shape = this.getAttackShape();
            if (shape == null){
                return new ArrayList<>();
            }

            this.attackVisualOffsets = new ArrayList<>();

            float minX = shape.getMinBoundX();
            float minZ = shape.getMinBoundZ();

            float maxX = shape.getMaxBoundX();
            float maxZ = shape.getMaxBoundZ();

            float minStep = 1.5f;
            float stepRandom = 2.5f;

            for (float x = minX; x <= maxX; x += minStep + random.nextFloat() * stepRandom){
                for (float z = minZ; z <= maxZ; z += minStep + random.nextFloat() * stepRandom){
                    Vector2f point = new Vector2f(x,z);

                    boolean inShape = false;

                    for (var s : shape.getShapes()){
                        if (BossUtil.isPointIn2dShape(s, point)){
                            inShape = true;
                            break;
                        }
                    }

                    if (inShape){
                        this.attackVisualOffsets.add(point);
                    }

                }
            }

        }
        return attackVisualOffsets;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (accessor == FOLLOWING_OWNER){
            var owner = this.getOwner();
            if (owner != null){
                this.ownerPos = owner.position();
            }
        }
    }

    public Vec3 getOwnerPos() {
        if (ownerPos == null){
            var owner = this.getOwner();
            if (owner != null){
                ownerPos = owner.position();
            }
        }
        return ownerPos;
    }

    public String getAttackShapeId() {
        return attackShapeId;
    }

    public SectorAttackShape getAttackShape(){
        if (attackShapeId != null){
            return ShapesRegistry.SHAPES.get(attackShapeId);
        }
        return null;
    }

    public void setFollowingOwner(boolean state){
        this.entityData.set(FOLLOWING_OWNER, state);
    }

    public boolean isFollowingOwner(){
        return this.entityData.get(FOLLOWING_OWNER);
    }

    public void sync(SectorAttackSyncPacket sectorAttackSyncPacket) {

        this.attackShapeId = sectorAttackSyncPacket.shapeId;
        this.attackVisualOffsets = null;

    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (player == this.getOwner()) {
            PacketDistributor.sendToPlayer(player, new SectorAttackSyncPacket(this));
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p_20174_) {
        super.stopSeenByPlayer(p_20174_);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.autoLoad(tag);
        if (tag.contains("followingOwner")){
            this.setFollowingOwner(tag.getBoolean("followingOwner"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.autoSave(tag);
        tag.putBoolean("followingOwner", this.isFollowingOwner());
    }

    @Override
    public boolean syncsOwner() {
        return true;
    }

    @Override
    public boolean shouldRender(double p_20296_, double p_20297_, double p_20298_) {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double p_19883_) {
        return true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(FOLLOWING_OWNER, true);
    }

    public static class ShapesRegistry {

        public static final String TRIANGLE_CORRIDOR_ID = "triangle_corridor";
        public static final String HOURGLASS_CORRIDORS_ID = "hourglass_corridors";
        public static final String RINGS_AND_CROSS_ID = "rings_and_cross";
        public static final String CROSS_CORRIDORS_ID = "cross_corridors";
        public static final String DIAGONAL_CORRIDORS_ID = "diagonal_corridors";
        public static final String DIAGONAL_CROSS_CORRIDORS_ID = "diagonal_cross_corridors";

        public static final HashMap<String, SectorAttackShape> SHAPES = new HashMap<>();

        public static String pickRandom(RandomSource random, String previousShapeId){
            List<String> ids = new ArrayList<>(SHAPES.keySet());
            ids.remove(previousShapeId);
            return ids.get(random.nextInt(ids.size()));
        }

        public static final SectorAttackShape TRIANGLE_CORRIDOR = register(TRIANGLE_CORRIDOR_ID, new SectorAttackShape()
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, 14),
                        new Vector3f(0, 0, -20),
                        new Vector3f(-20, 0, -20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(20, 0, 14),
                        new Vector3f(20, 0, -20),
                        new Vector3f(0, 0, -20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, 20),
                        new Vector3f(20, 0, 20),
                        new Vector3f(20, 0, 14),
                        new Vector3f(-20, 0, 14)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-15, 0, 12),
                        new Vector3f(15, 0, 12),
                        new Vector3f(0, 0, -15)
                )))
        , 45, 135, 225, 315);

        public static final SectorAttackShape HOURGLASS_CORRIDORS = register(HOURGLASS_CORRIDORS_ID, new SectorAttackShape()
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-5, 0, -7),
                        new Vector3f(5, 0, -7),
                        new Vector3f(20, 0, -20),
                        new Vector3f(-20, 0, -20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-5, 0, 5),
                        new Vector3f(5, 0, 5),
                        new Vector3f(5, 0, -7),
                        new Vector3f(-5, 0, -7)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, 20),
                        new Vector3f(20, 0, 20),
                        new Vector3f(5, 0, 5),
                        new Vector3f(-5, 0, 5)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, 15),
                        new Vector3f(-10, 0, 4),
                        new Vector3f(-10, 0, -6),
                        new Vector3f(-20, 0, -15)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(10, 0, -6),
                        new Vector3f(10, 0, 4),
                        new Vector3f(20, 0, 15),
                        new Vector3f(20, 0, -15)
                )))
        , 45, 90, 135);

        public static final SectorAttackShape CROSS_CORRIDORS = register(CROSS_CORRIDORS_ID, new SectorAttackShape()
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-6, 0, 20),
                        new Vector3f(6, 0, 20),
                        new Vector3f(6, 0, -20),
                        new Vector3f(-6, 0, -20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, 6),
                        new Vector3f(-6, 0, 6),
                        new Vector3f(-6, 0, -6),
                        new Vector3f(-20, 0, -6)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(6, 0, 6),
                        new Vector3f(20, 0, 6),
                        new Vector3f(20, 0, -6),
                        new Vector3f(6, 0, -6)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, -9),
                        new Vector3f(-9, 0, -9),
                        new Vector3f(-9, 0, -20),
                        new Vector3f(-20, 0, -20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(9, 0, -9),
                        new Vector3f(20, 0, -9),
                        new Vector3f(20, 0, -20),
                        new Vector3f(9, 0, -20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, 20),
                        new Vector3f(-9, 0, 20),
                        new Vector3f(-9, 0, 9),
                        new Vector3f(-20, 0, 9)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(9, 0, 20),
                        new Vector3f(20, 0, 20),
                        new Vector3f(20, 0, 9),
                        new Vector3f(9, 0, 9)
                )))
        , 45);

        public static final SectorAttackShape DIAGONAL_CORRIDORS = register(DIAGONAL_CORRIDORS_ID, new SectorAttackShape()
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, 12),
                        new Vector3f(-12, 0, 20),
                        new Vector3f(-10, 0, 20),
                        new Vector3f(20, 0, -10),
                        new Vector3f(20, 0, -12),
                        new Vector3f(12, 0, -20),
                        new Vector3f(10, 0, -20),
                        new Vector3f(-20, 0, 10)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, 4),
                        new Vector3f(4, 0, -20),
                        new Vector3f(-20, 0, -20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(20, 0, -4),
                        new Vector3f(-4, 0, 20),
                        new Vector3f(20, 0, 20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(20, 0, -16),
                        new Vector3f(20, 0, -20),
                        new Vector3f(16, 0, -20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, 20),
                        new Vector3f(-16, 0, 20),
                        new Vector3f(-20, 0, 16)
                )))
        , 45, 90, 135);

        public static final SectorAttackShape DIAGONAL_CROSS_CORRIDORS = register(DIAGONAL_CROSS_CORRIDORS_ID, new SectorAttackShape()
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, -12),
                        new Vector3f(-8, 0, 0),
                        new Vector3f(-20, 0, 12),
                        new Vector3f(-20, 0, 20),
                        new Vector3f(-12, 0, 20),
                        new Vector3f(0, 0, 8),
                        new Vector3f(12, 0, 20),
                        new Vector3f(20, 0, 20),
                        new Vector3f(20, 0, 12),
                        new Vector3f(8, 0, 0),
                        new Vector3f(20, 0, -12),
                        new Vector3f(20, 0, -20),
                        new Vector3f(12, 0, -20),
                        new Vector3f(0, 0, -8),
                        new Vector3f(-12, 0, -20),
                        new Vector3f(-20, 0, -20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(0, 0, -14),
                        new Vector3f(6, 0, -20),
                        new Vector3f(-6, 0, -20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(14, 0, 0),
                        new Vector3f(20, 0, 6),
                        new Vector3f(20, 0, -6)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(6, 0, 20),
                        new Vector3f(0, 0, 14),
                        new Vector3f(-6, 0, 20)
                )))
                .addShape(new FD2DShape(List.of(
                        new Vector3f(-20, 0, 6),
                        new Vector3f(-14, 0, 0),
                        new Vector3f(-20, 0, -6)
                )))
        , 45);

        public static final SectorAttackShape RINGS_AND_CROSS = register(RINGS_AND_CROSS_ID, createRingsAndCross(), 45);

        private static SectorAttackShape createRingsAndCross(){
            SectorAttackShape pattern = new SectorAttackShape()
                    .addShape(new FD2DShape(List.of(
                            new Vector3f(-3, 0, -20),
                            new Vector3f(-3, 0, 20),
                            new Vector3f(3, 0, 20),
                            new Vector3f(3, 0, -20)
                    )))
                    .addShape(new FD2DShape(List.of(
                            new Vector3f(-20, 0, -3),
                            new Vector3f(-20, 0, 3),
                            new Vector3f(-3, 0, 3),
                            new Vector3f(-3, 0, -3)
                    )))
                    .addShape(new FD2DShape(List.of(
                            new Vector3f(3, 0, -3),
                            new Vector3f(3, 0, 3),
                            new Vector3f(20, 0, 3),
                            new Vector3f(20, 0, -3)
                    )));

            int segments = 16;
            for (int quadrant = 0; quadrant < 4; quadrant++){
                double rotation = quadrant * Math.PI / 2;
                float cornerX = (float) (3 * Math.cos(rotation) - 3 * Math.sin(rotation));
                float cornerZ = (float) (3 * Math.sin(rotation) + 3 * Math.cos(rotation));
                double diskStartAngle = Math.asin(3.0 / 7);
                double diskSpan = Math.PI / 2 - 2 * diskStartAngle;

                List<Vector3f> diskPoints = new ArrayList<>();
                diskPoints.add(new Vector3f(cornerX, 0, cornerZ));
                for (int i = segments; i >= 0; i--){
                    double angle = rotation + diskStartAngle + diskSpan * i / segments;
                    diskPoints.add(new Vector3f((float) (7 * Math.cos(angle)), 0, (float) (7 * Math.sin(angle))));
                }
                pattern.addShape(new FD2DShape(diskPoints));

                for (int ring = 0; ring < 2; ring++){
                    double innerRadius = ring == 0 ? 11 : 18.5;
                    double outerRadius = ring == 0 ? 15 : 20;
                    double innerStart = Math.asin(3 / innerRadius);
                    double outerStart = Math.asin(3 / outerRadius);
                    double innerSpan = Math.PI / 2 - 2 * innerStart;
                    double outerSpan = Math.PI / 2 - 2 * outerStart;

                    List<Vector3f> ringPoints = new ArrayList<>();
                    for (int i = segments; i >= 0; i--){
                        double angle = rotation + outerStart + outerSpan * i / segments;
                        ringPoints.add(new Vector3f((float) (outerRadius * Math.cos(angle)), 0, (float) (outerRadius * Math.sin(angle))));
                    }
                    for (int i = 0; i <= segments; i++){
                        double angle = rotation + innerStart + innerSpan * i / segments;
                        ringPoints.add(new Vector3f((float) (innerRadius * Math.cos(angle)), 0, (float) (innerRadius * Math.sin(angle))));
                    }
                    pattern.addShape(new FD2DShape(ringPoints));
                }
            }
            return pattern;
        }

        public static SectorAttackShape register(String name, SectorAttackShape shape, int... rotations){

            SectorAttackShape scaledShape = new SectorAttackShape();
            for (var part : shape.getShapes()){
                List<Vector3f> points = new ArrayList<>();
                for (var point : part.getPoints()){
                    points.add(new Vector3f(point.x * 1.15f, point.y, point.z * 1.15f));
                }
                scaledShape.addShape(new FD2DShape(points));
            }
            SHAPES.put(name, scaledShape);

            for (int rotation : rotations){
                double angle = Math.toRadians(rotation);
                float cos = (float) Math.cos(angle);
                float sin = (float) Math.sin(angle);
                SectorAttackShape rotatedShape = new SectorAttackShape();
                for (var part : scaledShape.getShapes()){
                    List<Vector3f> points = new ArrayList<>();
                    for (var point : part.getPoints()){
                        points.add(new Vector3f(point.x * cos - point.z * sin, point.y, point.x * sin + point.z * cos));
                    }
                    rotatedShape.addShape(new FD2DShape(points));
                }
                SHAPES.put(name + "_" + rotation, rotatedShape);
            }

            return scaledShape;
        }

    }

}
