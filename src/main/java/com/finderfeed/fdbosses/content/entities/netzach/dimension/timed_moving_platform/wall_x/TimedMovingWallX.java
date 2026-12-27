package com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.wall_x;

import com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.TimedMovingPlatform;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class TimedMovingWallX extends TimedMovingPlatform {

    public TimedMovingWallX(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected AABB makeBoundingBox() {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        return new AABB(x - 1.5, y, z - 0.5, x + 1.5, y + 4, z + 0.5);
    }
}
