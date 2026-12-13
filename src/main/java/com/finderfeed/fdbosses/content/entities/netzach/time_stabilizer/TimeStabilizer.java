package com.finderfeed.fdbosses.content.entities.netzach.time_stabilizer;

import com.finderfeed.fdbosses.BossUtil;
import com.finderfeed.fdbosses.client.particles.colored_jumping_particles.ColoredJumpingParticleOptions;
import com.finderfeed.fdbosses.init.BossAnims;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.AnimationTicker;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.entity.FDEntity;
import com.finderfeed.fdlib.util.FDColor;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public class TimeStabilizer extends FDEntity implements AutoSerializable {

    public static final EntityDataAccessor<Boolean> DESTABILIZED = SynchedEntityData.defineId(TimeStabilizer.class, EntityDataSerializers.BOOLEAN);

    public static final int MAX_RECHARGE_TIME = 1200;

    public static final int TERMINAL_DISTANCE = 5;

    private Player interactingPlayer = null;

    @SerializableField
    private int rechargeTime = MAX_RECHARGE_TIME;

    @SerializableField
    private boolean paused = false;

    @SerializableField
    private float currentDisplacement = 0;

    @SerializableField
    private float targetDisplacement = 0;

    public TimeStabilizer(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!this.level().isClientSide){
            if (hand == InteractionHand.MAIN_HAND){
                if (this.interactingPlayer == null) {
                    if (!this.isDestabilized()){
                        this.setTargetDisplacement();
                    }
                    PacketDistributor.sendToPlayer((ServerPlayer) player, new OpenTimeStabilizerScreenPacket(this, this.currentDisplacement, this.targetDisplacement));
                    this.interactingPlayer = player;
                    return InteractionResult.CONSUME;
                }else{
                    player.sendSystemMessage(Component.translatable("fdbosses.word.already_being_interacted_with"));
                }
            }
        }
        return super.interact(player, hand);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide()){
            if (this.interactingPlayer != null){
                if (this.interactingPlayer.isRemoved() || this.interactingPlayer.isDeadOrDying() || this.interactingPlayer.distanceTo(this) > TERMINAL_DISTANCE){
                    this.interactingPlayer = null;
                }
            }

            if (!this.paused && this.rechargeTime > 0){
                this.setRechargeTime(this.rechargeTime - 1);
            }

        }else{

            var animSystem = this.getAnimationSystem();

            if (this.isDestabilized()){

                if (tickCount % 10 == 0) {
                    for (int i = 0; i < 4; i++) {
                        Vec3 lookAngle = this.getLookAngle();

                        ColoredJumpingParticleOptions options = new ColoredJumpingParticleOptions.Builder()
                                .colorStart(new FDColor(1f, 1f, 1f, 1f))
                                .colorEnd(new FDColor(1f, 0.8f, 0.3f, 1f))
                                .maxPointsInTrail(2)
                                .reflectionStrength(0.33f)
                                .gravity(1.5f)
                                .lifetime(4 + random.nextInt(4))
                                .maxJumpAmount(0)
                                .size(0.005f)
                                .build();

                        Vec3 rotated = lookAngle.yRot(-FDMathUtil.FPI / 2);
                        Vec3 ppos = this.position()
                                .add(rotated.scale(0.5f))
                                .add(0, 0.75f, 0);

                        float hmod = random.nextFloat() * 0.2f + 0.2f;
                        level().addParticle(options, true, ppos.x, ppos.y, ppos.z,
                                rotated.x * hmod + random.nextFloat() * 0.1f - 0.05f,
                                0.1f + random.nextFloat() * 0.4f,
                                rotated.z * hmod + random.nextFloat() * 0.1f - 0.05f
                        );
                    }



                }

                if (tickCount % 15 == 0) {
                    for (int i = 0; i < 4; i++) {
                        Vec3 lookAngle = this.getLookAngle();

                        ColoredJumpingParticleOptions options = new ColoredJumpingParticleOptions.Builder()
                                .colorStart(new FDColor(1f, 1f, 1f, 1f))
                                .colorEnd(new FDColor(1f, 0.8f, 0.3f, 1f))
                                .maxPointsInTrail(2)
                                .reflectionStrength(0.33f)
                                .gravity(1.5f)
                                .lifetime(4 + random.nextInt(4))
                                .maxJumpAmount(0)
                                .size(0.005f)
                                .build();

                        Vec3 rotated = lookAngle.yRot(FDMathUtil.FPI / 2);
                        Vec3 ppos = this.position()
                                .add(rotated.scale(0.4f))
                                .add(0, 1.25f, 0);

                        float hmod = random.nextFloat() * 0.1f + 0.1f;
                        level().addParticle(options, true, ppos.x, ppos.y, ppos.z,
                                rotated.x * hmod + random.nextFloat() * 0.1f - 0.05f,
                                0.2f + random.nextFloat() * 0.2f,
                                rotated.z * hmod + random.nextFloat() * 0.1f - 0.05f
                        );
                    }



                }

                animSystem.stopAnimation("gears");
                animSystem.stopAnimation("clock");

                animSystem.startAnimation("gears_broken", AnimationTicker.builder(BossAnims.TIME_STABILIZER_GEARS_BROKEN)
                        .setTransitionTime(0)
                        .build());

                animSystem.startAnimation("clock_broken", AnimationTicker.builder(BossAnims.TIME_STABILIZER_CLOCK_BROKEN)
                        .setTransitionTime(0)
                        .build());


            }else{


                animSystem.stopAnimation("gears_broken");
                animSystem.stopAnimation("clock_broken");


                animSystem.startAnimation("gears", AnimationTicker.builder(BossAnims.TIME_STABILIZER_GEARS)
                        .setTransitionTime(0)
                        .build());

                animSystem.startAnimation("clock", AnimationTicker.builder(BossAnims.TIME_STABILIZER_CLOCK)
                        .setTransitionTime(0)
                        .build());

            }

        }
    }

    public void setPaused(boolean paused){
        this.paused = paused;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setRechargeTime(int rechargeTime) {
        boolean wasCharged = this.rechargeTime > 0;
        this.rechargeTime = Mth.clamp(rechargeTime, 0, Integer.MAX_VALUE);
        if (wasCharged && this.rechargeTime == 0 && this.interactingPlayer == null){
            this.setTargetDisplacement();
        }
        this.getEntityData().set(DESTABILIZED, this.isDestabilized());
    }

    private void setTargetDisplacement(){
        float strength = 1f - (float) this.rechargeTime / MAX_RECHARGE_TIME;
        float displacement = BossUtil.randomPlusMinus() * 1080 + BossUtil.randomPlusMinus() * this.random.nextFloat() * 1080f;
        this.targetDisplacement = this.currentDisplacement + displacement * strength;
    }

    public boolean isDestabilized(){
        if (this.level().isClientSide){
            return this.getEntityData().get(DESTABILIZED);
        }
        return rechargeTime == 0;
    }

    public void screenWasClosed(boolean solved, float currentDisplacement){
        this.interactingPlayer = null;
        this.currentDisplacement = currentDisplacement;
        if (solved){
            this.setRechargeTime(MAX_RECHARGE_TIME);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder p_326003_) {
        p_326003_.define(DESTABILIZED, false);

    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.autoLoad("addData", tag);
        this.getEntityData().set(DESTABILIZED, this.isDestabilized());
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.autoSave("addData", tag);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

}
