package com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller;

import com.finderfeed.fdbosses.content.entities.netzach.dimension.timed_moving_platform.TimedMovingPlatform;
import com.finderfeed.fdbosses.init.BossEntities;
import net.minecraft.world.entity.EntityType;

import java.util.function.Supplier;

public enum PCPlatformType {
    PLATFORM(BossEntities.TIMED_MOVING_PLATFORM),
    WALL_X(BossEntities.TIMED_MOVING_WALL_X),
    WALL_Z(BossEntities.TIMED_MOVING_WALL_Z);

    private Supplier<? extends EntityType<? extends TimedMovingPlatform>> entityType;

    PCPlatformType(Supplier<? extends EntityType<? extends TimedMovingPlatform>> entityType) {
        this.entityType = entityType;
    }

    public EntityType<? extends TimedMovingPlatform> getEntityType() {
        return this.entityType.get();
    }

    static PCPlatformType load(String name) {
        for (var type : values()){
            if (type.name().equals(name)){
                return type;
            }
        }
        return PLATFORM;
    }

}
