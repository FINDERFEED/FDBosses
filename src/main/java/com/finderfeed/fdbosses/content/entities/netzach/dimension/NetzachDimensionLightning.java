package com.finderfeed.fdbosses.content.entities.netzach.dimension;

import com.finderfeed.fdbosses.BossClientPackets;
import com.finderfeed.fdlib.util.FDColor;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.finderfeed.fdlib.util.rendering.FDEasings;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import oshi.util.tuples.Pair;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class NetzachDimensionLightning {

    private final RandomSource random = RandomSource.create();
    private final List<Point> points = new ArrayList<>();
    private List<Point> newPoints = new ArrayList<>();

    private final Vec3 pos;
    private final Vec3 direction;

    private final float angle;
    private final int fadeOutTime;

    private final FDColor color;

    private int fadeTicks = -1;

    private List<Point> lightningPoints;

    private float minX;
    private float maxX;
    private float minZ;
    private float maxZ;

    public NetzachDimensionLightning(Vec3 pos, int weight, Vec3 direction, float angle, int fadeOutTime, FDColor color) {
        this.direction = direction.multiply(1,0,1).normalize();
        this.angle = angle;
        this.fadeOutTime = fadeOutTime;
        this.color = color;
        this.newPoints.add(new Point(null, 0, 0, weight));
        this.pos = pos;
        this.step();
    }

    public void tick(int stepsPerTick) {
        if (this.fadeTicks < 0) {
            for (int i = 0; i < stepsPerTick; i++){
                this.step();
            }
        } else {
            this.fadeTicks++;
        }
    }

    public Vec3 getPos() {
        return pos;
    }

    public boolean ended(){
        return this.fadeTicks >= fadeOutTime;
    }

    private void generateFullLightning(Point origin, float xDir, float zDir, float baseLength, int maxDepth){

        List<Pair<Integer, List<Point>>> branches = new ArrayList<>();
        List<Point> firstBranch = generatePointsFor(origin, xDir, zDir, baseLength);
        branches.add(new Pair<>(0, firstBranch));

        while (!branches.isEmpty()){
            var branch = branches.getFirst();
            this.lightningPoints.addAll(branch.getB());
            branches.remove(branch);

            int branchDepth = branch.getA();

            if ((random.nextInt(maxDepth) + 1) > branchDepth){
                continue;
            }

            int randomPointsAmount = 1 + random.nextInt((int) Math.ceil(branch.getB().size() / 4f));

            List<Integer> indices = new ArrayList<>();

            int retries = 0;

            while (indices.size() < randomPointsAmount && retries < 3){

                float rnd = FDEasings.easeInOut(random.nextFloat());
                int index = (int) Math.floor(branch.getB().size() * rnd);

                if (indices.contains((Integer) index)){
                    retries++;
                    continue;
                }

                indices.add(index);
                retries = 0;
            }

            for (var index : indices){

                Point point = branch.getB().get(index);
                float xnDir;
                float znDir;

                Point next = point.next;
                Point prev = point.parent;

                if (next != null && prev != null){
                    float xDiffNext = next.x - point.x;
                    float zDiffNext = next.z - point.z;

                    float xDiffPrev = prev.x - point.x;
                    float zDiffPrev = prev.z - point.z;

                    Vec3 dir = new Vec3(xDiffNext + xDiffPrev, 0, zDiffNext + zDiffPrev).normalize();

                    xnDir = (float) dir.x;
                    znDir = (float) dir.z;

                }else if (next != null){
                    float xDiffNext = point.x - next.x;
                    float zDiffNext = point.z - next.z;

                    Vec3 dir = new Vec3(xDiffNext, 0, zDiffNext).normalize().yRot(FDEasings.easeOut(random.nextFloat()) * FDMathUtil.FPI / 2 * BossClientPackets.randomPlusMinus());

                    xnDir = (float) dir.x;
                    znDir = (float) dir.z;

                }else if (prev != null){
                    float xDiffPrev = point.x - prev.x;
                    float zDiffPrev = point.z - prev.z;

                    Vec3 dir = new Vec3(xDiffPrev, 0, zDiffPrev).normalize().yRot(FDEasings.easeOut(random.nextFloat()) * FDMathUtil.FPI / 2 * BossClientPackets.randomPlusMinus());

                    xnDir = (float) dir.x;
                    znDir = (float) dir.z;

                }else{
                    continue;
                }

                int newDepth = branchDepth + 1;
                float length = FDMathUtil.lerp(baseLength, baseLength / 2, (float) newDepth / maxDepth);

                var points = generatePointsFor(point, xnDir, znDir, length);

                branches.add(new Pair<>(newDepth, points));

            }

        }


    }

    private List<Point> generatePointsFor(Point origin, float xDir, float zDir, float length){

        Point point1 = new Point(
                null,
                origin,
                origin.x + xDir * length,
                origin.z + zDir * length,
                0
        );

        origin.parent = point1;

        Point point2 = new Point(
                origin,
                null,
                origin.x - xDir * length,
                origin.z - zDir * length,
                0
        );

        origin.next = point2;

        List<Point> points = this.splitAndRandomize(List.of(point1, origin, point2));

        return points;
    }

    private List<Point> splitAndRandomize(List<Point> points){

        while (true){
            List<Point> newPoints = new ArrayList<>();

            Point first = points.get(0);
            Point second = points.get(1);
            if (first.distToSqr(second) < 0.25 * 0.25){
                return points;
            }

            for (int i = 0; i < points.size() - 1; i++){
                Point p1 = points.get(i);
                Point p2 = points.get(i + 1);

                float xc = (p2.x - p1.x) / 2;
                float zc = (p2.z - p1.z) / 2;

                Vec3 b = new Vec3(p2.x - p1.x, 0, p2.z - p1.z);
                Vec3 normal = b.cross(new Vec3(0,1,0));

                float len = (float) Math.sqrt(xc * xc + zc * zc);

                float length = len * (0.5f + random.nextFloat() * 0.5f) * BossClientPackets.randomPlusMinus();

                Point point = new Point(
                        p1,
                        second,
                        xc + (float) normal.x * length,
                        zc + (float) normal.z * length,
                        (p1.weight + p2.weight) / 2
                );

                newPoints.add(p1);
                newPoints.add(point);

                p2.parent = point;
                p1.next = point;

            }

            newPoints.add(points.getLast());
            points = newPoints;

        }
    }



    private void step() {

    }

    private void addPoint(Point parent, double dx, double dz, float rotation, int weight) {
        double cos = Math.cos(rotation);
        double sin = Math.sin(rotation);

        float x = parent.x + (float) (dx * cos + dz * sin);
        float z = parent.z + (float) (dz * cos - dx * sin);

        this.newPoints.add(new Point(parent, x, z, weight));

        this.minX = Math.min(this.minX, x);
        this.maxX = Math.max(this.maxX, x);
        this.minZ = Math.min(this.minZ, z);
        this.maxZ = Math.max(this.maxZ, z);
    }

    public Vec3 getCenter() {
        return new Vec3((this.minX + this.maxX) * 0.5, 0, (this.minZ + this.maxZ) * 0.5);
    }

    public float getMinX() {
        return minX;
    }

    public float getMinZ() {
        return minZ;
    }

    public float getMaxX() {
        return maxX;
    }

    public float getMaxZ() {
        return maxZ;
    }

    public float getXSpan(){
        return maxX - minX;
    }

    public float getZSpan(){
        return maxZ - minZ;
    }

    public float getAlpha(float partialTicks) {
        if (this.fadeTicks < 0) return this.color.a;
        if (this.fadeTicks >= this.fadeOutTime) return 0;

        return this.color.a * (1 - (this.fadeTicks + partialTicks) / this.fadeOutTime);
    }

    public void render(Matrix4f matrix, VertexConsumer vertex, float pticks) {
        float alpha = this.getAlpha(pticks);
        if (alpha <= 0) return;

        float halfWidth = 0.025f;
        float coreScale = 0.5f;

        this.renderLayer(matrix, vertex, this.points, halfWidth, this.color.r, this.color.g, this.color.b, alpha);
        this.renderLayer(matrix, vertex, this.points, halfWidth * coreScale, 1, 1, 1, alpha);
    }

    private void renderLayer(Matrix4f matrix, VertexConsumer vertex, List<Point> points, float halfWidth, float r, float g, float b, float alpha) {
        for (Point point : points) {
            Point start = point.parent;
            if (start == null) continue;

            float dx = point.x - start.x;
            float dz = point.z - start.z;

            float scale = halfWidth / (float) Math.sqrt(dx * dx + dz * dz);

            float offsetX = -dz * scale;
            float offsetZ = dx * scale;

            vertex.addVertex(matrix, start.x - offsetX, 0, start.z - offsetZ).setColor(r, g, b, alpha);
            vertex.addVertex(matrix, start.x + offsetX, 0, start.z + offsetZ).setColor(r, g, b, alpha);
            vertex.addVertex(matrix, point.x + offsetX, 0, point.z + offsetZ).setColor(r, g, b, alpha);
            vertex.addVertex(matrix, point.x - offsetX, 0, point.z - offsetZ).setColor(r, g, b, alpha);
        }

    }

    private class Point {

        private Point next;
        private Point parent;
        private float x;
        private float z;
        private float weight;

        public Point(Point parent, Point next, float x, float z, float weight) {
            this.parent = parent;
            this.x = x;
            this.z = z;
            this.weight = weight;
        }

        public float distToSqr(Point point){
            return (float) Math.pow(x - point.x, 2) + (float) Math.pow(z - point.z, 2);
        }

    }

}
