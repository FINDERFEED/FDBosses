package com.finderfeed.fdbosses.content.entities.netzach.revolver_bullet;

import com.finderfeed.fdbosses.client.BossParticles;
import com.finderfeed.fdbosses.client.particles.vanilla_like.SpriteParticleOptions;
import com.finderfeed.fdbosses.content.entities.BossSimpleProjectile;
import com.finderfeed.fdbosses.init.BossEntities;
import com.finderfeed.fdlib.systems.trails.FDTrailDataGenerator;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class NetzachRevolverBullet extends BossSimpleProjectile {

    public final FDTrailDataGenerator<NetzachRevolverBullet> trail;

    public NetzachRevolverBullet(EntityType<?> type, Level level){
        super(type, level);
        this.trail = new FDTrailDataGenerator<>(Entity::getPosition, 1, 0.01f);
    }

    public static NetzachRevolverBullet summon(Entity owner, Vec3 pos, Vec3 movement){
        var bullet = new NetzachRevolverBullet(BossEntities.NETZACH_REVOLVER_BULLET.get(), owner.level());
        bullet.setOwner(owner);
        bullet.setPos(pos);
        bullet.setDeltaMovement(movement);
        owner.level().addFreshEntity(bullet);
        return bullet;
    }

    @Override
    public void tick(){
        Vec3 previous = this.position();
        super.tick();
        if (this.level().isClientSide){
            this.trail.tick(this);
            if (tickCount % 2 == 0){
                this.spawnTrailParticles(previous);
            }
        }
    }

    private void spawnTrailParticles(Vec3 previous){
        Vec3 movement = this.position().subtract(previous);
        Vec3 direction = movement.normalize();

        var particle = SpriteParticleOptions.builder(BossParticles.NETZACH_REVOLVER_BULLET_TRAIL)
                .particleLookDirection(direction)
                .size(0.75f)
                .lifetime(4)
                .quadSizeIncreasing()
                .alphaDecreasing()
                .lightenedUp()
                .build();

        this.level().addParticle(particle, previous.x, previous.y + this.getBbHeight() / 2, previous.z, 0, 0, 0);
    }

    @Override
    protected boolean canHitEntity(Entity entity){
        return entity instanceof LivingEntity;
    }

    @Override
    public void onEntityHit(Entity entity, Vec3 hitPos){
        entity.hurt(this.damageSources().thrown(this, this.getOwner()), 1f);
        this.discard();
    }

    @Override
    public void onBlockHit(BlockHitResult hit){
        this.discard();
    }

    @Override
    protected float targetBoxInflate() {
        return 0.25f;
    }
}
