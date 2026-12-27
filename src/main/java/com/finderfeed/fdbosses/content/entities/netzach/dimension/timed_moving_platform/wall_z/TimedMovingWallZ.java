package com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.wall_z;

import com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.TimedMovingPlatform;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class TimedMovingWallZ extends TimedMovingPlatform {

    public TimedMovingWallZ(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected AABB makeBoundingBox() {
        double x = this.getX();
        double y = this.getY();
        double z = this.getZ();
        return new AABB(x - 0.5, y, z - 1.5, x + 0.5, y + 4, z + 1.5);
    }
}
