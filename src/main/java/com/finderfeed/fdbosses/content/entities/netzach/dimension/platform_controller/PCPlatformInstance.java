package com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller;

import com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.TimedMovingPlatform;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PCPlatformInstance {

    private PlatformControllerBlockEntity controller;
    private PCPlatformType type;
    private List<BlockPos> points;
    private List<Vec3> worldPoints;
    private UUID platformUUID;

    public PCPlatformInstance(PlatformControllerBlockEntity controller, PCPlatformType type, List<BlockPos> points) {
        this.controller = controller;
        this.type = type;
        this.points = points.stream().map(BlockPos::immutable).toList();
        BlockPos origin = controller.getBlockPos();
        this.worldPoints = this.points.stream()
                .map(point -> origin.offset(point).getBottomCenter())
                .toList();
    }

    public void tick(float p) {
        if (this.controller.getLevel() instanceof ServerLevel level){

            var existing = this.platformUUID == null ? null : level.getEntity(this.platformUUID);

            Vec3 position = this.worldPoints.size() == 1 ? this.worldPoints.getFirst() : FDMathUtil.linear(this.worldPoints, p);

            if (existing instanceof TimedMovingPlatform platform && platform.getType() == this.type.getEntityType()){
                platform.platformFloatTo(position);

            }else{
                var platform = this.type.getEntityType().create(level);
                platform.setPos(position);

                level.addFreshEntity(platform);
                this.platformUUID = platform.getUUID();
                this.controller.setChanged();

            }
        }
    }

    public PCPlatformType getType() {
        return this.type;
    }

    public UUID getPlatformUUID() {
        return this.platformUUID;
    }

    public List<BlockPos> getPoints() {
        return this.points;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", this.type.name());

        if (this.platformUUID != null){
            tag.putUUID("platform_uuid", this.platformUUID);
        }

        ListTag list = new ListTag();
        for (BlockPos point : this.points){
            list.add(NbtUtils.writeBlockPos(point));
        }

        tag.put("points", list);
        return tag;
    }

    public static PCPlatformInstance load(PlatformControllerBlockEntity controller, CompoundTag tag) {
        ListTag list = tag.getList("points", Tag.TAG_INT_ARRAY);

        List<BlockPos> points = new ArrayList<>();
        for (int i = 0; i < list.size(); i++){
            int[] pos = list.getIntArray(i);
            if (pos.length == 3){
                points.add(new BlockPos(pos[0], pos[1], pos[2]));
            }
        }

        if (points.isEmpty()){
            return null;
        }

        var instance = new PCPlatformInstance(controller, PCPlatformType.load(tag.getString("type")), points);
        if (tag.hasUUID("platform_uuid")){
            instance.platformUUID = tag.getUUID("platform_uuid");
        }

        return instance;
    }
}
