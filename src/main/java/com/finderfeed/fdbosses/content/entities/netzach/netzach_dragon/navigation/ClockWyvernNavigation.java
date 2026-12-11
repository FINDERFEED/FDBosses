package com.finderfeed.fdbosses.content.entities.netzach.netzach_dragon.navigation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.*;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class ClockWyvernNavigation extends GroundPathNavigation {

    public ClockWyvernNavigation(Mob p_26448_, Level p_26449_) {
        super(p_26448_, p_26449_);
    }

    @Override
    protected PathFinder createPathFinder(int p_26453_) {
        this.nodeEvaluator = new ClockWyvernWalkNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, p_26453_);
    }

    @Nullable
    protected Path createPath(Set<BlockPos> p_148223_, int p_148224_, boolean p_148225_, int p_148226_, float p_148227_) {

        //Bristleback ult?
        var path = super.createPath(p_148223_, p_148224_, p_148225_, p_148226_, p_148227_);

        if (path == null){
            return null;
        }else if (path == this.path){
            return this.path;
        }

        return new ClockWyvernPath(path);
    }

    @Override
    protected void followThePath() {
        Vec3 vec3 = this.getTempMobPos();
        this.maxDistanceToWaypoint = this.mob.getBbWidth() > 0.75F ? this.mob.getBbWidth() / 2.0F : 0.75F - this.mob.getBbWidth() / 2.0F;
        Vec3i vec3i = this.path.getNextNodePos();
        double d0 = Math.abs(this.mob.getX() - ((double)vec3i.getX() + 0.5));
        double d1 = Math.abs(this.mob.getY() - (double)vec3i.getY());
        double d2 = Math.abs(this.mob.getZ() - ((double)vec3i.getZ() + 0.5));
        boolean flag = d0 <= (double)this.maxDistanceToWaypoint && d2 <= (double)this.maxDistanceToWaypoint && d1 < 1.0D;
        if (flag || this.canCutCorner(this.path.getNextNode().type) && this.shouldTargetNextNodeInDirection(vec3)) {
            this.path.advance();
        }

        this.doStuckDetection(vec3);
    }

    private boolean shouldTargetNextNodeInDirection(Vec3 p_26560_) {
        if (this.path.getNextNodeIndex() + 1 >= this.path.getNodeCount()) {
            return false;
        } else {
            Vec3 vec3 = Vec3.atBottomCenterOf(this.path.getNextNodePos());
            if (!p_26560_.closerThan(vec3, 2.0)) {
                return false;
            } else if (this.canMoveDirectly(p_26560_, this.path.getNextEntityPos(this.mob))) {
                return true;
            } else {
                Vec3 vec31 = Vec3.atBottomCenterOf(this.path.getNodePos(this.path.getNextNodeIndex() + 1));
                Vec3 vec32 = vec3.subtract(p_26560_);
                Vec3 vec33 = vec31.subtract(p_26560_);
                double d0 = vec32.lengthSqr();
                double d1 = vec33.lengthSqr();
                boolean flag = d1 < d0;
                boolean flag1 = d0 < 0.5;
                if (!flag && !flag1) {
                    return false;
                } else {
                    Vec3 vec34 = vec32.normalize();
                    Vec3 vec35 = vec33.normalize();
                    return vec35.dot(vec34) < 0.0;
                }
            }
        }
    }

    protected double getGroundY(Vec3 p_186132_) {
        BlockPos blockpos = BlockPos.containing(p_186132_);
        return this.level.getBlockState(blockpos.below()).getCollisionShape(level, blockpos).isEmpty() ? p_186132_.y : WalkNodeEvaluator.getFloorLevel(this.level, blockpos);
    }

    public static class ClockWyvernWalkNodeEvaluator extends WalkNodeEvaluator {

        @Override
        public Set<PathType> getPathTypeWithinMobBB(PathfindingContext p_331617_, int x, int y, int z) {
            EnumSet<PathType> enumset = EnumSet.noneOf(PathType.class);

            int entityOutXZCheck = (int) Math.max(0, Math.ceil(this.mob.getBbWidth() - 1));

            for (int i = -entityOutXZCheck; i <= entityOutXZCheck; i++) {
                for (int j = 0; j < this.entityHeight; j++) {
                    for (int k = -entityOutXZCheck; k <= entityOutXZCheck; k++) {
                        int l = i + x;
                        int i1 = j + y;
                        int j1 = k + z;
                        PathType pathtype = this.getPathType(p_331617_, l, i1, j1);
                        BlockPos blockpos = this.mob.blockPosition();
                        boolean flag = this.canPassDoors();
                        if (pathtype == PathType.DOOR_WOOD_CLOSED && this.canOpenDoors() && flag) {
                            pathtype = PathType.WALKABLE_DOOR;
                        }

                        if (pathtype == PathType.DOOR_OPEN && !flag) {
                            pathtype = PathType.BLOCKED;
                        }

                        if (pathtype == PathType.RAIL
                                && this.getPathType(p_331617_, blockpos.getX(), blockpos.getY(), blockpos.getZ()) != PathType.RAIL
                                && this.getPathType(p_331617_, blockpos.getX(), blockpos.getY() - 1, blockpos.getZ()) != PathType.RAIL) {
                            pathtype = PathType.UNPASSABLE_RAIL;
                        }

                        enumset.add(pathtype);
                    }
                }
            }

            return enumset;
        }
    }



    public static class ClockWyvernPath extends Path {

        public ClockWyvernPath(Path other) {
            super(getPathNodes(other), other.getTarget(), other.canReach());
            this.setNextNodeIndex(other.getNextNodeIndex());
        }

        @Override
        public Vec3 getEntityPosAtNode(Entity p_77383_, int p_77384_) {
            Node node = this.getNode(p_77384_);
            double d0 = (double)node.x + 0.5;
            double d1 = (double)node.y;
            double d2 = (double)node.z + 0.5;
            return new Vec3(d0, d1, d2);
        }

        private static List<Node> getPathNodes(Path path){
            List<Node> nodes = new ArrayList<>();
            for (int i = 0; i < path.getNodeCount(); i++){
                nodes.add(path.getNode(i));
            }
            return nodes;
        }

    }

}
