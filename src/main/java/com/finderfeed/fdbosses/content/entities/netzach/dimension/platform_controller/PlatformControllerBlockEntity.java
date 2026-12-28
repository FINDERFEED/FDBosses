package com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller;

import com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.packets.OpenPlatformControllerScreenPacket;
import com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.packets.RotatePlatformControllerPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import com.finderfeed.fdbosses.init.BossTileEntities;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import com.finderfeed.fdlib.nbt.SerializableField;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.tile.FDBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

public class PlatformControllerBlockEntity extends FDBlockEntity implements AutoSerializable {

    @SerializableField
    private Vec3 cutsceneDirection = new Vec3(0,0,1);

    @SerializableField
    private float clockRotation;

    private float clockRotationOld;
    private boolean rotatedThisTick;
    private ServerPlayer interactingPlayer;
    private List<PCPlatformInstance> platforms = new ArrayList<>();

    public PlatformControllerBlockEntity(BlockPos pos, BlockState state) {
        super(BossTileEntities.PLATFORM_CONTROLLER.get(), pos, state);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level.isClientSide){
            if (!this.rotatedThisTick){
                this.clockRotationOld = this.clockRotation;
            }
            this.rotatedThisTick = false;
        }else{
            if (this.interactingPlayer != null && !this.canKeepScreenOpen(this.interactingPlayer)){
                this.interactingPlayer = null;
            }
        }

        for (var platform : this.platforms){
            platform.tick(this.getRotation(1));
        }

    }

    public float getRotation(float pticks) {
        return Mth.lerp(pticks, this.clockRotationOld, this.clockRotation);
    }

    public void setRotation(float rotation) {
        if (this.level.isClientSide){
            if (!this.rotatedThisTick){
                this.clockRotationOld = this.clockRotation;
            }
            this.rotatedThisTick = true;
        }
        this.clockRotation = Mth.clamp(rotation, 0, 1);
    }

    public void setRotation(ServerPlayer player, float rotation) {
        if (this.interactingPlayer != player || !this.canKeepScreenOpen(player)) return;

        this.setRotation(rotation);

        var packet = new RotatePlatformControllerPacket(this.getBlockPos(), this.clockRotation);
        for (var observer : player.serverLevel().getChunkSource().chunkMap.getPlayers(new ChunkPos(this.getBlockPos()), false)){
            if (observer != player){
                PacketDistributor.sendToPlayer(observer, packet);
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    public Vec3 getCutsceneDirection() {
        return this.cutsceneDirection;
    }

    public void setCutsceneDirection(Vec3 cutsceneDirection) {
        this.cutsceneDirection = cutsceneDirection.normalize();
        this.setChanged();
    }

    public void openScreen(ServerPlayer player) {
        if (this.interactingPlayer != null){
            player.sendSystemMessage(Component.translatable("block.fdbosses.platform_controller.busy"));
            return;
        }
        this.interactingPlayer = player;
        PacketDistributor.sendToPlayer(player, new OpenPlatformControllerScreenPacket(this.getBlockPos(), this.cutsceneDirection));
    }

    public void screenWasClosed(Player player) {
        if (this.interactingPlayer == player){
            this.interactingPlayer = null;
        }
    }

    public boolean canKeepScreenOpen(Player player) {
        return player.isAlive() && player.level() == this.level && player.canInteractWithBlock(this.getBlockPos(), 1);
    }

    public PCPlatformInstance addPlatform(PCPlatformType type, List<BlockPos> points) {
        var instance = new PCPlatformInstance(this, type, points);
        this.platforms.add(instance);
        this.setChanged();
        return instance;
    }

    public List<PCPlatformInstance> getPlatforms() {
        return this.platforms;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.autoSave(tag);
        ListTag list = new ListTag();
        for (var platform : this.platforms){
            list.add(platform.save());
        }
        tag.put("platforms", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.autoLoad(tag);
        this.clockRotationOld = this.clockRotation;

        this.cutsceneDirection = this.cutsceneDirection.normalize();

        ListTag list = tag.getList("platforms", Tag.TAG_COMPOUND);
        this.platforms.clear();

        for (int i = 0; i < list.size(); i++){
            var platform = PCPlatformInstance.load(this, list.getCompound(i));
            if (platform != null){
                this.platforms.add(platform);
            }
        }
    }

}
