package com.finderfeed.fdbosses.content.entities.netzach;

import com.finderfeed.fdbosses.client.BossParticles;
import com.finderfeed.fdbosses.client.particles.smoke_particle.PixelatedSmokeParticleOptions;
import com.finderfeed.fdbosses.client.particles.vanilla_like.SpriteParticleOptions;
import com.finderfeed.fdbosses.content.entities.BossSimpleProjectile;
import com.finderfeed.fdlib.util.rendering.FDRenderUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class NetzachRocket extends BossSimpleProjectile {

    private static final EntityDataAccessor<Float> GRAVITY = SynchedEntityData.defineId(NetzachRocket.class, EntityDataSerializers.FLOAT);

    public NetzachRocket(EntityType<?> type, Level level) {
        super(type, level);
    }

    public void setRocketGravity(float gravity) {
        this.entityData.set(GRAVITY, gravity);
    }

    @Override
    public void tick() {
        Vec3 start = this.position();
        super.tick();
        if (this.level().isClientSide) {

            Vec3 trail = start.subtract(this.position());
            Vec3 backward = trail.normalize();

            double length = trail.length();
            float smokeSize = 0.4f;
            Matrix4f sparkRotation = new Matrix4f();
            FDRenderUtil.applyMovementMatrixRotations(sparkRotation, backward);

            float c = random.nextFloat() * 0.1f + 0.1f;
            var smoke = PixelatedSmokeParticleOptions.builder().size(smokeSize)
                    .size(random.nextFloat() * 0.25f + 0.25f)
                    .color(c, c, c, 0.4f)
                    .lifetime(0, 0, 6)
                    .build();

            for (double offset = 0; offset <= length; offset += smokeSize) {
                Vec3 pos = this.position().add(backward.scale(offset));
                this.level().addParticle(smoke, pos.x, pos.y, pos.z, 0, 0.015, 0);
                if (length > 0) {
                    this.spawnTrailSpark(pos, sparkRotation);
                }
            }

        }
        this.setDeltaMovement(this.getDeltaMovement().add(0, -this.entityData.get(GRAVITY), 0));
    }

    private void spawnTrailSpark(Vec3 pos, Matrix4f rotation) {
        double tilt = this.random.nextDouble() * Math.PI / 6;
        double angle = this.random.nextDouble() * 2 * Math.PI;
        double radial = Math.sin(tilt);
        Vector3f velocity = new Vector3f((float) (radial * Math.cos(angle)), (float) Math.cos(tilt),
                (float) (radial * Math.sin(angle)));
        rotation.transformDirection(velocity).mul(0.15f);

        var spark = SpriteParticleOptions.builder(BossParticles.YELLOW_SPARK)
                .additiveRendering()
                .size(0.1f + this.random.nextFloat() * 0.12f)
                .lifetime(8 + this.random.nextInt(6))
                .friction(0.82f + this.random.nextFloat() * 0.08f)
                .xyzRotation(this.random.nextFloat() * 360, 0, 0)
                .xyzRotationSpeed(this.random.nextBoolean() ? 20 : -20, 0, 0)
                .frictionAffectsRotation()
                .lightenedUp().alphaDecreasing().build();
        this.level().addParticle(spark, pos.x, pos.y, pos.z, velocity.x, velocity.y, velocity.z);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GRAVITY, 0.06f);
    }

    @Override
    public void onEntityHit(Entity entity, Vec3 hitPos) {
    }

    @Override
    public void onBlockHit(BlockHitResult hit) {
        Vec3 pos = hit.getLocation();
        float size = 2f;
        var explosion = SpriteParticleOptions.builder(BossParticles.NETZACH_ROCKET_EXPLOSION)
                .size(size)
                .lifetime(4)
                .lookAtCameraY()
                .lightenedUp()
                .build();
        ((ServerLevel) this.level()).sendParticles(explosion, pos.x, pos.y + size / 2, pos.z, 1, 0, 0, 0, 0);


        ((ServerLevel) this.level()).sendParticles(SpriteParticleOptions.builder(BossParticles.RADIAL_EARTH_CRACK_POINTED)
                .size(size * 2)
                .lifetime(5)
                .particleLookDirection(0,1,0)
                .alphaDecreasing()
                .lightenedUp()
                .build(), pos.x, pos.y + 0.01f, pos.z, 1, 0, 0, 0, 0);
        this.level().playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1f, 1f);
        this.discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("gravity", this.entityData.get(GRAVITY));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setRocketGravity(tag.getFloat("gravity"));
    }
}
