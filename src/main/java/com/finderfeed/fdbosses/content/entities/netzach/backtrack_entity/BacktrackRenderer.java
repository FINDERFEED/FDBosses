package com.finderfeed.fdbosses.content.entities.netzach.backtrack_entity;

import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.entity.renderer.FDFreeEntityRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class BacktrackRenderer implements FDFreeEntityRenderer<BacktrackEntity> {

    private static final int LINE_SEGMENTS = 16;

    @Override
    public void render(BacktrackEntity entity, float yaw, float partialTick, PoseStack matrices, MultiBufferSource buffers, int light){
        Entity target = entity.getNextBacktrack();

        if (target == null || target.isRemoved()){
            target = entity.getOwner();
        }

        if (target == null) return;

        Vec3 from = entity.getPosition(partialTick);
        Vec3 to = target.getPosition(partialTick);

        float center = entity.getBbHeight() * 0.5f;

        float dx = (float) (to.x - from.x);
        float dy = (float) (to.y - from.y) + target.getBbHeight() * 0.5f - center;
        float dz = (float) (to.z - from.z);

        float length = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);

        if (length == 0) return;

        float nx = dx / length;
        float ny = dy / length;
        float nz = dz / length;

        float age = entity.tickCount + partialTick;
        var pose = matrices.last();
        var line = buffers.getBuffer(RenderType.lines());

        for (int i = 0; i < LINE_SEGMENTS; i++){
            float start = (float) i / LINE_SEGMENTS;
            float end = (float) (i + 1) / LINE_SEGMENTS;
            float blue = 0.5f + 0.5f * Mth.sin((float) (4 * Math.PI) * start + age * 0.4f);
            line.addVertex(pose.pose(), dx * start, center + dy * start, dz * start).setColor(1f, 1f, blue, 1f).setNormal(pose, nx, ny, nz);
            line.addVertex(pose.pose(), dx * end, center + dy * end, dz * end).setColor(1f, 1f, blue, 1f).setNormal(pose, nx, ny, nz);
        }

    }
}
