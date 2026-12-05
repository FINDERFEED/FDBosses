package com.finderfeed.fdbosses.content.entities.netzach.eternity_spirit_pod;

import com.finderfeed.fdbosses.init.BossAnims;
import com.finderfeed.fdbosses.init.BossEntities;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import com.finderfeed.fdlib.systems.bedrock.animations.Animation;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.AnimationTicker;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.entity.FDEntity;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public class NetzachEternitySpiritPodButton extends FDEntity implements AutoSerializable {

    @SerializableField
    private UUID podUuid;

    @SerializableField
    private boolean closing;

    public NetzachEternitySpiritPodButton(EntityType<?> type, Level level){
        super(type, level);
    }

    public static NetzachEternitySpiritPodButton summon(Level level, Vec3 pos, NetzachEternitySpiritPod pod){
        var button = new NetzachEternitySpiritPodButton(BossEntities.NETZACH_ETERNITY_SPIRIT_POD_BUTTON.get(), level);
        button.podUuid = pod.getUUID();
        button.setPos(pos);
        button.lookAt(EntityAnchorArgument.Anchor.FEET, pos.add(pod.getLookAngle()));
        level.addFreshEntity(button);
        button.open();
        return button;
    }

    @Override
    public void tick(){
        super.tick();
        if (!this.level().isClientSide){
            this.updateAnimation();
            if (this.tickCount % 10 == 0){
                var pod = this.getPod();

                if (pod == null || !pod.isAlive()){
                    this.discard();
                    return;
                }

                if (!pod.isOpened()){
                    this.close();
                }
            }

            var ticker = this.getAnimationSystem().getTicker("main");
            if (this.closing && ticker != null && ticker.timeEnded()){
                this.discard();
            }
        }
    }

    private NetzachEternitySpiritPod getPod(){
        if (this.podUuid != null && ((ServerLevel) this.level()).getEntity(this.podUuid) instanceof NetzachEternitySpiritPod pod){
            return pod;
        }
        return null;
    }

    private void updateAnimation(){
        this.getAnimationSystem().startAnimation("main", AnimationTicker.builder(this.closing ? BossAnims.NETZACH_ETERNITY_SPIRIT_BUTTON_HIDE : BossAnims.NETZACH_ETERNITY_SPIRIT_BUTTON_SHOW)
                .setLoopMode(Animation.LoopMode.HOLD_ON_LAST_FRAME)
                .setTransitionTime(5)
                .build());
    }

    public void open(){
        if (!this.level().isClientSide){
            this.closing = false;
            this.updateAnimation();
        }
    }

    public void close(){
        if (!this.level().isClientSide){
            this.closing = true;
            this.updateAnimation();
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand){
        if (!this.level().isClientSide){
            if (!this.closing){
                var pod = this.getPod();
                if (pod != null && pod.isAlive()){
                    pod.close();
                }
                this.close();
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public boolean isPickable(){
        return this.isAlive();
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
        this.podUuid = null;
        this.closing = false;
        this.autoLoad(tag);
    }
}
