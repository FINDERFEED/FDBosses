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
import java.util.List;

public class NetzachDimensionLightning {

    private final RandomSource random = RandomSource.create();
    private final List<Point> lightningPoints = new ArrayList<>();

    private final Vec3 pos;
    private final float baseWidth;
    private final float maxWeight;
    private final FDColor color;
    private final int fadeInTime;
    private final int stayTime;
    private final int fadeOutTime;
    private int age;

    private float minX;
    private float maxX;
    private float minZ;
    private float maxZ;

    public NetzachDimensionLightning(Vec3 pos, int weight, Vec3 direction, float baseLength, int maxDepth, float baseWidth, int fadeInTime, int stayTime, int fadeOutTime, FDColor color) {
        this.pos = pos;
        this.baseWidth = baseWidth;
        this.maxWeight = weight;
        this.color = color;
        this.fadeInTime = fadeInTime;
        this.stayTime = stayTime;
        this.fadeOutTime = fadeOutTime;

        Vec3 axis = direction.multiply(1, 0, 1).normalize();
        Point origin = new Point(null, null, 0, 0, weight);
        this.generateFullLightning(origin, (float) axis.x, (float) axis.z, baseLength, maxDepth);

        for (Point point : this.lightningPoints) {
            this.minX = Math.min(this.minX, point.x);
            this.maxX = Math.max(this.maxX, point.x);
            this.minZ = Math.min(this.minZ, point.z);
            this.maxZ = Math.max(this.maxZ, point.z);
        }
    }

    public void tick() {
        this.age++;
    }

    public Vec3 getPos() {
        return this.pos;
    }

    public boolean ended() {
        return this.age >= this.fadeInTime + this.stayTime + this.fadeOutTime;
    }

    private void generateFullLightning(Point origin, float xDir, float zDir, float baseLength, int maxDepth){

        List<Pair<Integer, List<Point>>> branches = new ArrayList<>();
        List<Point> firstBranch = generatePointsFor(origin, xDir, zDir, baseLength, true);
        branches.add(new Pair<>(0, firstBranch));

        while (!branches.isEmpty()){
            var branch = branches.getFirst();
            this.lightningPoints.addAll(branch.getB());
            branches.remove(branch);

            int branchDepth = branch.getA();

            if (branchDepth >= maxDepth || random.nextInt(maxDepth) < branchDepth) {
                continue;
            }


            int maxBranches;

            if (branchDepth == 0){
                maxBranches = 5;
            }else if (branchDepth == 1){
                maxBranches = 3;
            }else{
                maxBranches = 2;
            }

            int randomPointsAmount = 1 + random.nextInt(maxBranches);

            List<Integer> indices = new ArrayList<>();

            int retries = 0;

            while (indices.size() < randomPointsAmount && retries < 3){

                float rnd = FDEasings.easeInOutInverse(this.random.nextFloat());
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

                    Vec3 nextDir = new Vec3(xDiffNext, 0, zDiffNext).normalize();
                    Vec3 prevDir = new Vec3(xDiffPrev, 0, zDiffPrev).normalize();

                    Vec3 dir = nextDir.add(prevDir).normalize().reverse();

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
                float length = baseLength * (float) Math.pow(0.6, newDepth);

                Point newOrigin = new Point(null, null, point.x, point.z, point.weight * 0.75f);

                var points = generatePointsFor(newOrigin, xnDir, znDir, length, false);

                branches.add(new Pair<>(newDepth, points));

            }

        }


    }

    private List<Point> generatePointsFor(Point origin, float xDir, float zDir, float length, boolean inBothDirections){

        if (inBothDirections){
            Point point1 = new Point(
                    null,
                    origin,
                    origin.x - xDir * length,
                    origin.z - zDir * length,
                    0
            );

            origin.parent = point1;

            Point point2 = new Point(
                    origin,
                    null,
                    origin.x + xDir * length,
                    origin.z + zDir * length,
                    0
            );

            origin.next = point2;

            List<Point> points = this.splitAndRandomize(List.of(point1, origin, point2));

            return points;
        }else{

            Point point1 = new Point(
                    origin,
                    null,
                    origin.x + xDir * length,
                    origin.z + zDir * length,
                    0
            );

            origin.next = point1;

            List<Point> points = this.splitAndRandomize(List.of(origin, point1));
            return points;

        }

    }

    private List<Point> splitAndRandomize(List<Point> points){

        while (true){
            List<Point> newPoints = new ArrayList<>();

            int displacementsDone = 0;

            for (int i = 0; i < points.size() - 1; i++){
                Point p1 = points.get(i);
                Point p2 = points.get(i + 1);

                float xl = (p2.x - p1.x) / 2;
                float zl = (p2.z - p1.z) / 2;
                float len = (float) Math.sqrt(xl * xl + zl * zl);

                if (len <= 0.345){
                    newPoints.add(p1);
                    continue;
                }

                float xc = (p2.x + p1.x) / 2;
                float zc = (p2.z + p1.z) / 2;

                Vec3 b = new Vec3(p2.x - p1.x, 0, p2.z - p1.z);
                Vec3 normal = b.cross(new Vec3(0,1,0)).normalize();


                float length = len * (0.18f + random.nextFloat() * 0.3f) * BossClientPackets.randomPlusMinus();

                Point point = new Point(
                        p1,
                        p2,
                        xc + (float) normal.x * length,
                        zc + (float) normal.z * length,
                        (p1.weight + p2.weight) / 2
                );

                newPoints.add(p1);
                newPoints.add(point);

                p2.parent = point;
                p1.next = point;

                displacementsDone++;
            }

            if (displacementsDone == 0){
                break;
            }

            newPoints.add(points.getLast());
            points = newPoints;

        }

        return points;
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
        int fadeOutAge = this.age - this.fadeInTime - this.stayTime;
        if (fadeOutAge < 0) return this.color.a;
        if (this.ended()) return 0;

        return this.color.a * (1 - (fadeOutAge + partialTicks) / this.fadeOutTime);
    }

    public void render(Matrix4f matrix, VertexConsumer vertex, float pticks) {
        float alpha = this.getAlpha(pticks);
        if (alpha <= 0) return;

        float progress = this.age < this.fadeInTime ? (this.age + pticks) / this.fadeInTime : 1;
        float minWeight = (1 - progress) * this.maxWeight;

        float coreScale = 0.3f;
        this.renderLayer(matrix, vertex, minWeight, 1, this.color.r, this.color.g, this.color.b, alpha);
        this.renderLayer(matrix, vertex, minWeight, coreScale, 1, 1, 1, alpha);
    }

    private void renderLayer(Matrix4f matrix, VertexConsumer vertex, float minWeight, float widthScale, float r, float g, float b, float alpha) {
        float halfWidthPerWeight = this.baseWidth * widthScale * 0.5f / this.maxWeight;

        Vec3 up = new Vec3(0, 1, 0);
        Vec3 startOffset = Vec3.ZERO;

        for (Point point : this.lightningPoints) {
            Point start = point.parent;
            Point next = point.next;

            float halfWidth = point.weight * halfWidthPerWeight;
            Vec3 endOffset = Vec3.ZERO;

            if (next != null && halfWidth != 0) {
                Vec3 center = new Vec3(point.x, 0, point.z);
                Vec3 toNext = new Vec3(next.x, 0, next.z).subtract(center).normalize();
                Vec3 normal = toNext.cross(up);
                endOffset = normal.scale(halfWidth);

                if (start != null && !toNext.equals(Vec3.ZERO)) {
                    Vec3 toStart = new Vec3(start.x, 0, start.z).subtract(center).normalize();
                    Vec3 bisector = toStart.add(toNext);

                    if (!toStart.equals(Vec3.ZERO) && bisector.length() >= 0.001) {
                        bisector = bisector.normalize();
                        if (bisector.dot(normal) < 0) {
                            bisector = bisector.reverse();
                        }

                        double angle = Math.acos(Math.clamp(toStart.dot(toNext), -1.0, 1.0));
                        double sin = angle != 0 ? Math.sin(angle / 2) : 1;
                        endOffset = bisector.scale(halfWidth / sin);
                    }
                }
            }

            if (start != null && start.weight >= minWeight && point.weight >= minWeight && (start.weight != 0 || point.weight != 0) && (start.x != point.x || start.z != point.z)) {
                vertex.addVertex(matrix, start.x - (float) startOffset.x, 0, start.z - (float) startOffset.z).setColor(r, g, b, alpha);
                vertex.addVertex(matrix, start.x + (float) startOffset.x, 0, start.z + (float) startOffset.z).setColor(r, g, b, alpha);
                vertex.addVertex(matrix, point.x + (float) endOffset.x, 0, point.z + (float) endOffset.z).setColor(r, g, b, alpha);
                vertex.addVertex(matrix, point.x - (float) endOffset.x, 0, point.z - (float) endOffset.z).setColor(r, g, b, alpha);
            }

            startOffset = endOffset;
        }
    }

    private static class Point {

        private Point next;
        private Point parent;
        private float x;
        private float z;
        private float weight;

        public Point(Point parent, Point next, float x, float z, float weight) {
            this.parent = parent;
            this.next = next;
            this.x = x;
            this.z = z;
            this.weight = weight;
        }

    }

}
