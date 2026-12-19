package com.finderfeed.fdbosses.content.entities.netzach.netzach_clock_pendulum;

import com.finderfeed.fdbosses.content.entities.netzach.INetzachBossBuddy;
import com.finderfeed.fdbosses.BossClientPackets;
import com.finderfeed.fdbosses.BossUtil;
import com.finderfeed.fdbosses.client.particles.colored_jumping_particles.ColoredJumpingParticle;
import com.finderfeed.fdbosses.client.particles.colored_jumping_particles.ColoredJumpingParticleOptions;
import com.finderfeed.fdbosses.content.util.AttackTimings;
import com.finderfeed.fdbosses.content.util.HorizontalCircleRandomDirections;
import com.finderfeed.fdbosses.init.BossEntities;
import com.finderfeed.fdbosses.init.BossEntityDataSerializers;
import com.finderfeed.fdlib.ClientMixinHandler;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.entity.FDEntity;
import com.finderfeed.fdlib.systems.shake.FDShakeData;
import com.finderfeed.fdlib.systems.shake.PositionedScreenShake;
import com.finderfeed.fdlib.systems.shake.PositionedScreenShakePacket;
import com.finderfeed.fdlib.util.FDColor;
import com.finderfeed.fdlib.util.FDTargetFinder;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.finderfeed.fdlib.util.rendering.FDEasings;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class NetzachClockPendulum extends FDEntity implements AutoSerializable {

    public static final EntityDataAccessor<Float> PENDULUM_ATTACK_LENGTH = SynchedEntityData.defineId(NetzachClockPendulum.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<AttackTimings> PENDULUM_ATTACK_TIMINGS = SynchedEntityData.defineId(NetzachClockPendulum.class, BossEntityDataSerializers.ATTACK_TIMINGS.get());

    public static final int APPEAR_TICKS = 60;
    public static final int PENDULUM_APPEAR = 0;
    public static final int PENDULUM_WAIT_1 = 1;
    public static final int PENDULUM_ATTACK = 2;
    public static final int PENDULUM_WAIT_2 = 3;
    public static final int PENDULUM_DISAPPEAR = 4;

    @SerializableField
    private float attackWidth;

    public static void summon(Level level, Vec3 startPos, Vec3 direction, float attackLength, float attackWidth, int attackDuration){
        NetzachClockPendulum pendulum = new NetzachClockPendulum(BossEntities.NETZACH_CLOCK_PENDULUM.get(), level);
        pendulum.setAttackLength(attackLength);
        pendulum.setPos(startPos);
        pendulum.lookAt(EntityAnchorArgument.Anchor.FEET, startPos.add(direction));

        pendulum.attackWidth = attackWidth;

        AttackTimings attackTimings = new AttackTimings(APPEAR_TICKS)
                .addAttackTiming(0)
                .addAttackTiming(attackDuration)
                .addAttackTiming(10)
                .addAttackTiming(30);

        pendulum.getEntityData().set(PENDULUM_ATTACK_TIMINGS, attackTimings);

        level.addFreshEntity(pendulum);
    }

    public NetzachClockPendulum(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        var timings = this.getEntityData().get(PENDULUM_ATTACK_TIMINGS);

        if (!level().isClientSide){
            if (tickCount > timings.getFullTiming()){
                this.remove(RemovalReason.DISCARDED);
            }

            this.tickDamage();

            this.impactBlocks(timings);
            this.attackBlocks(timings);
        }else{
            this.attackParticles(timings);
            this.impactParticles(timings);
        }
    }

    protected float getSwingPercent(float time){
        return FDEasings.easeInOut(this.getEntityData().get(PENDULUM_ATTACK_TIMINGS).getAttackTimingPercent(PENDULUM_ATTACK, time));
    }

    private void attackParticles(AttackTimings attackTimings){

        if (attackTimings.isTimeForAttack(PENDULUM_ATTACK, tickCount)){


            Vec3 pos = this.getCurrentPendulumWorldPos();

            ClientMixinHandler.addShake(new PositionedScreenShake(FDShakeData.builder()
                    .amplitude(0.5f)
                    .frequency(5)
                    .outTime(5)
                    .build(), pos, 50));


            Vec3 dir = this.getLookAngle().multiply(-1,0,-1).normalize();
            Vec3 left = dir.yRot(FDMathUtil.FPI / 2);

            ColoredJumpingParticleOptions options = new ColoredJumpingParticleOptions.Builder()
                    .colorStart(new FDColor(1f, 1f, 1f, 1f))
                    .colorEnd(new FDColor(1f, 0.8f, 0.3f, 1f))
                    .maxPointsInTrail(2)
                    .reflectionStrength(0.33f)
                    .gravity(1f)
                    .lifetime(-1)
                    .maxJumpAmount(0)
                    .size(0.02f)
                    .build();

            if (tickCount % 2 == 0){
                for (int i = 0; i < 2; i++){

                    Vec3 r = left.scale(BossUtil.randomPlusMinus()).scale(0.5f + random.nextFloat() * 0.2f);

                    Vec3 offset = dir.scale(random.nextFloat())
                            .add(r);

                    Vec3 ppos = pos.add(offset);

                    Vec3 pspeed = dir
                            .scale(1 + random.nextFloat())
                            .add(r)
                            .add(0,1,0)
                            .normalize()
                            .scale(random.nextFloat() * 0.25 + 0.25f);

                    level().addParticle(options, true, ppos.x, ppos.y, ppos.z, pspeed.x, pspeed.y, pspeed.z);

                }
            }

        }

    }

    private void attackBlocks(AttackTimings attackTimings){

        if (attackTimings.isTimeForAttack(PENDULUM_ATTACK, tickCount)){
            Vec3 pos = this.getCurrentPendulumWorldPos();

            if (tickCount % 2 == 0) {
                Vec3 dir = this.getLookAngle().multiply(-1, 0, -1).normalize();
                BossUtil.createOnEarthBlockExplosionEffect(level(), pos, dir, 1, 0.8f, Blocks.STONE.defaultBlockState(), true, true);
            }

            level().playSound(null, pos.x, pos.y, pos.z, SoundEvents.BASALT_BREAK, SoundSource.HOSTILE, 4f, 0.65f);

        }

    }

    private void impactParticles(AttackTimings timings){
        int tick = timings.getAttackTimingTick(PENDULUM_WAIT_1, tickCount);
        if (tick == 0){

            Vec3 startPos = this.getCurrentPendulumWorldPos();

            ColoredJumpingParticleOptions options = new ColoredJumpingParticleOptions.Builder()
                    .colorStart(new FDColor(1f, 1f, 1f, 1f))
                    .colorEnd(new FDColor(1f, 0.8f, 0.3f, 1f))
                    .maxPointsInTrail(2)
                    .reflectionStrength(0.33f)
                    .gravity(1f)
                    .lifetime(-1)
                    .maxJumpAmount(0)
                    .size(0.02f)
                    .build();

            for (var dir : new HorizontalCircleRandomDirections(level().random, 20, 1f)){



                float horizontalSpeed = random.nextFloat() * 0.5f + 0.05f;

                float verticalSpeed = random.nextFloat() * 0.3f + 0.2f;


                Vec3 ppos = startPos.add(
                        dir.scale(0.5f)
                );

                level().addParticle(options,ppos.x,ppos.y,ppos.z,dir.x * horizontalSpeed, verticalSpeed,dir.z * horizontalSpeed);
            }

        }
    }

    private void impactBlocks(AttackTimings timings){

        int tick = timings.getAttackTimingTick(PENDULUM_WAIT_1, tickCount);
        if (tick == 0){
            int c = 4;
            float angle = FDMathUtil.FPI * 2 / c;

            Vec3 startPos = this.getCurrentPendulumWorldPos();

            level().playSound(null, startPos.x, startPos.y, startPos.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 4f, 0.75f);

            PositionedScreenShakePacket.send((ServerLevel) level(), FDShakeData.builder()
                    .amplitude(1.25f)
                    .frequency(15)
                    .outTime(10)
                    .build(), startPos, 50);


            for (int i = 0; i < c; i++ ){
                Vec3 d = new Vec3(1,0,0).yRot(angle * i);
                BossUtil.createOnEarthBlockExplosionEffect(level(), startPos, d, 2, 0.6f, Blocks.STONE.defaultBlockState(), false, true);
            }
        }
    }

    private Vec3 getCurrentPendulumWorldPos(){
        float p1 = this.getSwingPercent(tickCount);

        Vec3 dir = this.getLookAngle().multiply(1,0,1).normalize();
        var length = this.getAttackLength();
        float l1 = FDMathUtil.lerp(-length,length,p1);
        Vec3 startPos = dir.scale(l1).add(this.position());
        return startPos;
    }

    private void tickDamage(){
        var timings = this.getEntityData().get(PENDULUM_ATTACK_TIMINGS);
        if (timings.isTimeForAttack(PENDULUM_ATTACK, tickCount)){

            float p1 = FDEasings.easeInOut(timings.getAttackTimingPercent(PENDULUM_ATTACK, tickCount));
            float p2 = FDEasings.easeInOut(timings.getAttackTimingPercent(PENDULUM_ATTACK, tickCount + 1));

            Vec3 dir = this.getLookAngle().multiply(1,0,1).normalize();

            var length = this.getAttackLength();

            float l1 = FDMathUtil.lerp(-length,length,p1);
            float l2 = FDMathUtil.lerp(-length,length,p2);

            float width = attackWidth * 2;
            Vec3 startPos = dir.scale(l1 - width / 2).add(this.position().add(0,-1,0));


            var entities = FDTargetFinder.getEntitiesInHorizontalBox(LivingEntity.class, level(), startPos, new Vec2((float)dir.x, (float) dir.z), l2 - l1 + width, width, 5f, e -> !(e instanceof INetzachBossBuddy));

            for (var entity : entities){
                entity.hurt(level().damageSources().magic(), 1);
            }

        }
    }

    private AttackTimings defaultTimings(){
        return new AttackTimings(20)
                .addAttackTiming(10)
                .addAttackTiming(100)
                .addAttackTiming(10)
                .addAttackTiming(20);
    }

    @Override
    public void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PENDULUM_ATTACK_LENGTH, 10f);
        builder.define(PENDULUM_ATTACK_TIMINGS,
                this.defaultTimings()
        );
    }

    public void setAttackLength(float attackLength){
        this.getEntityData().set(PENDULUM_ATTACK_LENGTH, attackLength);
    }

    public float getAttackLength(){
        return this.getEntityData().get(PENDULUM_ATTACK_LENGTH);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("attackLength", this.getAttackLength());

        AttackTimings attackTimings = this.getEntityData().get(PENDULUM_ATTACK_TIMINGS);
        CompoundTag compoundTag = new CompoundTag();
        attackTimings.autoSave(compoundTag);
        tag.put("attackTimings", compoundTag);

        this.autoSave("autoSaved",tag);

    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setAttackLength(tag.getFloat("attackLength"));

        if (tag.contains("attackTimings")) {
            AttackTimings attackTimings = new AttackTimings();
            attackTimings.autoLoad(tag.getCompound("attackTimings"));
            this.getEntityData().set(PENDULUM_ATTACK_TIMINGS, attackTimings);
        }else{
            this.getEntityData().set(PENDULUM_ATTACK_TIMINGS, this.defaultTimings());
        }

        this.autoLoad("autoSaved", tag);
    }

    @Override
    public boolean shouldRender(double p_20296_, double p_20297_, double p_20298_) {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double p_19883_) {
        return true;
    }

}
