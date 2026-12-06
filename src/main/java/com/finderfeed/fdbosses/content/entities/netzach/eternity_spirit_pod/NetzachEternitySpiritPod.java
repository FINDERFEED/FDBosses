package com.finderfeed.fdbosses.content.entities.netzach.eternity_spirit_pod;

import com.finderfeed.fdbosses.init.BossAnims;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import com.finderfeed.fdlib.systems.bedrock.animations.Animation;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.AnimationTicker;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.entity.FDEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class NetzachEternitySpiritPod extends FDEntity implements AutoSerializable {

    @SerializableField
    private boolean open;

    @SerializableField
    private UUID buttonUuid;

    public NetzachEternitySpiritPod(EntityType<?> type, Level level){
        super(type, level);
    }

    @Override
    public void tick(){
        super.tick();
        if (!this.level().isClientSide){

            if (open){
                if (this.getAnimationSystem().getTickerAnimation("main") != BossAnims.NETZACH_ETERNITY_SPIRIT_OPEN.get()){
                    this.getAnimationSystem().startAnimation("main", AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_IDLE)
                            .setLoopMode(Animation.LoopMode.LOOP)
                            .setTransitionTime(5)
                            .build());
                }

                if (this.tickCount % 10 == 0){
                    var button = this.getButton();
                    if (button == null || !button.isAlive()){
                        this.spawnButton();
                    }
                }
            }else{
                this.getAnimationSystem().startAnimation("main", AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_CLOSE)
                        .setLoopMode(Animation.LoopMode.HOLD_ON_LAST_FRAME)
                        .setTransitionTime(5)
                        .build());
            }

        }
    }

    private NetzachEternitySpiritPodButton getButton(){
        if (this.buttonUuid != null && ((ServerLevel) this.level()).getEntity(this.buttonUuid) instanceof NetzachEternitySpiritPodButton button){
            return button;
        }
        return null;
    }

    private void spawnButton(){
        double angle = Math.toRadians(this.getYRot() + 45 + this.random.nextInt(4) * 90);
        Vec3 pos = this.position().add(-Math.sin(angle) * 3, 1.25, Math.cos(angle) * 3);
        this.buttonUuid = NetzachEternitySpiritPodButton.summon(this.level(), pos, this).getUUID();
    }

    public void open(){
        if (!this.level().isClientSide){
            if (!this.open){
                this.open = true;
                this.getAnimationSystem().startAnimation("main", AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_OPEN)
                        .setLoopMode(Animation.LoopMode.ONCE)
                        .setTransitionTime(5)
                        .nextAnimation(AnimationTicker.builder(BossAnims.NETZACH_ETERNITY_SPIRIT_IDLE)
                                .setLoopMode(Animation.LoopMode.LOOP)
                                .setTransitionTime(5)
                                .build())
                        .build());
                this.spawnButton();
            }
        }
    }

    public void close(){
        if (!this.level().isClientSide){
            this.open = false;
            var button = this.getButton();
            if (button != null){
                button.close();
            }
            this.buttonUuid = null;
        }
    }

    public boolean isOpened(){
        return this.open;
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
