package com.finderfeed.fdbosses.content.entities.netzach.eternity_spirit_pod;

import com.finderfeed.fdbosses.BossUtil;
import com.finderfeed.fdbosses.content.entities.hit_target.HitTargetEntity;
import com.finderfeed.fdbosses.content.entities.hit_target.IHitTargetEntityListener;
import com.finderfeed.fdbosses.init.BossAnims;
import com.finderfeed.fdbosses.init.BossModels;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import com.finderfeed.fdlib.systems.bedrock.animations.Animation;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.AnimationTicker;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.entity.FDEntity;
import com.finderfeed.fdlib.systems.bedrock.models.FDModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class NetzachEternitySpiritPod extends FDEntity implements AutoSerializable, IHitTargetEntityListener {

    public static final float CHAIN_JOINT_HEIGHT = 11f;
    public static final float CHAIN_TOP = 40;

    public static final String MAIN = "main";

    private static FDModel animatedModel;

    @SerializableField
    private int stage = 1;

    @SerializableField
    private int localStage;

    @SerializableField
    private UUID hitTargetUuid;

    @SerializableField
    private boolean open;

    @SerializableField
    private UUID buttonUuid;

    @SerializableField
    private int openTicker = 0;

    @SerializableField
    private int openTickerMax = 1000;

    @SerializableField
    private int watchdog;

    @SerializableField
    private Vec3 savedButtonPos;

    @SerializableField
    private boolean paused;

    public static FDModel getAnimatedModel(){
        if (animatedModel == null){
            animatedModel = new FDModel(BossModels.NETZACH_ETERNITY_SPIRIT.get());
        }
        return animatedModel;
    }

    public NetzachEternitySpiritPod(EntityType<?> type, Level level){
        super(type, level);
    }

    @Override
    public void tick(){
        super.tick();

        if (!this.level().isClientSide){
            if (this.watchdog > 0){
                this.watchdog--;
                if (this.watchdog == 0){
                    this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_OPEN)
                            .setLoopMode(Animation.LoopMode.ONCE)
                            .setTransitionTime(5)
                            .important()
                            .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_IDLE)
                                    .setLoopMode(Animation.LoopMode.LOOP)
                                    .setTransitionTime(5)
                                    .build())
                            .build());
                    this.spawnButton(this.savedButtonPos);
                    this.savedButtonPos = null;
                }else{
                    this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_CLOSE.get()).build());
                }
            }else{
                this.updateStage();

                if (!paused){
                    openTicker = Mth.clamp(openTicker - 1, 0, openTickerMax);
                    if (openTicker == 0 && !this.isOpened()){
                        this.open();
                    }
                }
            }
        }
    }

    public void feedWatchdog(){
        if (!this.level().isClientSide){
            if (this.watchdog == 0){
                if (!this.isIdle()) return;

                var button = this.getButton();
                if (button != null){
                    this.savedButtonPos = button.position();
                    button.close();
                }
                this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_CLOSE)
                        .setLoopMode(Animation.LoopMode.HOLD_ON_LAST_FRAME)
                        .setTransitionTime(5)
                        .build());
            }
            this.watchdog = 10;
        }
    }

    private void updateStage(){
        var system = this.getAnimationSystem();

        int transitionTime = 5;

        if (!this.open){
            this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_CLOSE)
                    .setLoopMode(Animation.LoopMode.HOLD_ON_LAST_FRAME)
                    .setTransitionTime(5)
                    .build());
            return;
        }

        if (this.stage == 1){
            if (this.localStage == -1){
                this.localStage = 0;

                this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_OPEN)
                        .setLoopMode(Animation.LoopMode.ONCE)
                        .setTransitionTime(5)
                        .important()
                        .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_IDLE)
                                .setLoopMode(Animation.LoopMode.LOOP)
                                .setTransitionTime(5)
                                .build())
                        .build());
                this.spawnButton(null);

            }else if (system.getTickerAnimation(MAIN) != BossAnims.NETZACH_ETERNITY_SPIRIT_OPEN.get()){
                system.startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_IDLE)
                        .setLoopMode(Animation.LoopMode.LOOP)
                        .setTransitionTime(transitionTime)
                        .build());

            }
        }else if (this.stage == 2){
            var ticker = system.getTicker(MAIN);

            if (this.localStage == -1){
                this.localStage = 1;

                system.startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_OPEN_CHAINED)
                        .setLoopMode(Animation.LoopMode.HOLD_ON_LAST_FRAME)
                        .setTransitionTime(transitionTime)
                        .important()
                        .build());

            }else if (this.localStage == 1){

                if (ticker == null){
                    system.startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_OPEN_CHAINED)
                            .setLoopMode(Animation.LoopMode.HOLD_ON_LAST_FRAME)
                            .setTransitionTime(transitionTime)
                            .important()
                            .build());
                }else{
                    if (ticker.timeEnded()){
                        this.localStage++;
                        system.startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_IDLE_CHAINED)
                                .setLoopMode(Animation.LoopMode.LOOP)
                                .setTransitionTime(transitionTime)
                                .build());
                        this.spawnHitTarget();
                    }
                }

            }else if (this.localStage == 2){

                if (system.getTickerAnimation(MAIN) == BossAnims.NETZACH_ETERNITY_SPIRIT_FALL_CHAINED.get()){
                    this.localStage++;
                }else{
                    if (ticker == null){
                        system.startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_IDLE_CHAINED)
                                .setLoopMode(Animation.LoopMode.LOOP)
                                .setTransitionTime(transitionTime)
                                .build());
                    }

                    if (this.tickCount % 10 == 0){
                        var target = this.getHitTarget();
                        if (target == null || !target.isAlive()){
                            this.spawnHitTarget();
                        }
                    }
                }

            }else if (this.localStage == 3){

                if (ticker == null){

                    system.startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_FALL_CHAINED)
                            .setLoopMode(Animation.LoopMode.HOLD_ON_LAST_FRAME)
                            .setTransitionTime(transitionTime)
                            .build());

                }else if (ticker.timeEnded()){

                    this.localStage = 0;
                    system.startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_IDLE)
                            .setLoopMode(Animation.LoopMode.LOOP)
                            .setTransitionTime(transitionTime)
                            .build());
                    this.spawnButton(null);

                }
            }else if (this.localStage == 0){
                if (system.getTickerAnimation(MAIN) != BossAnims.NETZACH_ETERNITY_SPIRIT_OPEN.get()){
                    system.startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_IDLE)
                            .setLoopMode(Animation.LoopMode.LOOP)
                            .setTransitionTime(transitionTime)
                            .build());
                }


            }

            if (this.localStage != 0){
                return;
            }
        }

        if (this.tickCount % 10 == 0){
            var button = this.getButton();
            if (button == null || !button.isAlive()){
                this.spawnButton(null);
            }
        }
    }

    private HitTargetEntity getHitTarget(){
        if (this.hitTargetUuid != null && ((ServerLevel) this.level()).getEntity(this.hitTargetUuid) instanceof HitTargetEntity target){
            return target;
        }
        return null;
    }

    private void spawnHitTarget(){
        Vec3 center = this.position().add(0, CHAIN_JOINT_HEIGHT, 0);
        this.hitTargetUuid = HitTargetEntity.summon(this.level(), center, this).getUUID();
    }

    @Override
    public void hitTargetWasHit(HitTargetEntity hitTarget){
        if (hitTarget.getUUID().equals(this.hitTargetUuid)){
            this.hitTargetUuid = null;
            this.getAnimationSystem().startAnimation(MAIN, AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_FALL_CHAINED)
                    .setLoopMode(Animation.LoopMode.HOLD_ON_LAST_FRAME)
                    .setTransitionTime(5)
                    .build());
            this.updateStage();
            BossUtil.netzachEterntitySpiritPodChainBroke(this.level(), hitTarget.getBoundingBox().getCenter());
        }
    }

    private void removeHitTarget(){
        var target = this.getHitTarget();
        if (target != null){
            target.discard();
        }
        this.hitTargetUuid = null;
    }

    public void setStage(int stage){
        if (!this.level().isClientSide){
            this.stage = stage;
            this.open();
        }
    }

    @Override
    public boolean canBeCollidedWith(){
        return this.isIdle();
    }

    public boolean isIdle(){
        return this.getAnimationSystem().getTickerAnimation(MAIN) == BossAnims.NETZACH_ETERNITY_SPIRIT_IDLE.get();
    }

    @Override
    public AABB getBoundingBoxForCulling(){
        return this.getBoundingBox().expandTowards(0, CHAIN_TOP, 0);
    }

    private NetzachEternitySpiritPodButton getButton(){
        if (this.buttonUuid != null && ((ServerLevel) this.level()).getEntity(this.buttonUuid) instanceof NetzachEternitySpiritPodButton button){
            return button;
        }
        return null;
    }

    private void spawnButton(Vec3 pos){
        var button = this.getButton();
        if (button != null){
            button.discard();
        }
        if (pos == null){
            double angle = Math.toRadians(this.getYRot() + 45 + this.random.nextInt(4) * 90);
            pos = this.position().add(-Math.sin(angle) * 3, 1.25, Math.cos(angle) * 3);
        }
        this.buttonUuid = NetzachEternitySpiritPodButton.summon(this.level(), pos, this).getUUID();
    }

    public void open(){
        if (!this.level().isClientSide){
            this.watchdog = 0;
            this.savedButtonPos = null;
            this.removeHitTarget();
            var button = this.getButton();
            if (button != null){
                button.discard();
            }
            this.buttonUuid = null;
            this.open = true;
            this.localStage = -1;
            this.openTicker = 0;
            this.updateStage();
        }
    }

    public void close(boolean updateTicker){
        if (!this.level().isClientSide){
            this.removeHitTarget();
            var button = this.getButton();
            if (button != null){
                button.close();
            }
            this.open = false;
            this.localStage = 0;
            if (updateTicker){
                this.openTicker = openTickerMax;
            }
            this.updateStage();
        }
    }

    public boolean isOpened(){
        return this.open;
    }

    public void setOpenTickerMax(int openTickerMax) {
        this.openTickerMax = openTickerMax;
    }

    public int getOpenTickerMax() {
        return openTickerMax;
    }

    public boolean isPaused() {
        return paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder){
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag){
        super.addAdditionalSaveData(tag);
        this.autoSave(tag);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag){
        super.readAdditionalSaveData(tag);
        this.autoLoad(tag);
    }

}
