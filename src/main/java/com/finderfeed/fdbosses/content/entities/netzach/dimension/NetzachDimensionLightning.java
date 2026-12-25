package com.finderfeed.fdbosses.content.entities.netzach.dimension;

import com.finderfeed.fdlib.util.FDColor;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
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

    private void step() {
        List<Point> thePoints = this.newPoints;
        this.points.addAll(thePoints);
        this.newPoints = new ArrayList<>();

        for (Point point : thePoints) {
            if (point.weight == 0) continue;

            double dx = this.direction.x;
            double dz = this.direction.z;
            if (point.parent != null) {
                double courseCorrection = 0.15;
                double previousDx = point.x - point.parent.x;
                double previousDz = point.z - point.parent.z;

                dx = previousDx * (1 - courseCorrection) + this.direction.x * courseCorrection;
                dz = previousDz * (1 - courseCorrection) + this.direction.z * courseCorrection;

                double length = Math.sqrt(dx * dx + dz * dz);
                dx /= length;
                dz /= length;

                float l = random.nextFloat() * 0.5f + 0.5f;
                dx *= l;
                dz *= l;
            }

            if (point.weight >= 2 && this.random.nextBoolean()) {
                int remaining = point.weight - 2;
                int secondary = Math.round(remaining * (0.1f + this.random.nextFloat() * 0.25f));

                this.addPoint(point, dx, dz, this.angle / 2 + this.random.nextFloat() * this.angle - this.angle / 2, remaining - secondary);
                this.addPoint(point, dx, dz, -this.angle / 2 + this.random.nextFloat() * this.angle - this.angle / 2, secondary);
            } else {
                this.addPoint(point, dx, dz, (this.random.nextFloat() - 0.5f) * this.angle, point.weight - 1);
            }
        }

        if (this.newPoints.isEmpty()) {
            this.fadeTicks = 0;
        }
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

    private record Point(Point parent, float x, float z, int weight) {}

}
