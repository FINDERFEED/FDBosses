package com.finderfeed.fdbosses.client;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdlib.systems.shapes.FD2DShape;
import com.finderfeed.fdlib.util.FDColor;
import com.finderfeed.fdlib.util.math.FDMathUtil;
import com.finderfeed.fdlib.util.rendering.FDRenderUtil;
import com.finderfeed.fdlib.util.rendering.renderers.QuadRenderer;
import com.finderfeed.fdlib.util.rendering.renderers.ShapeOnCurveRenderer;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.StringDecomposer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class BossRenderUtil {

    public static final ResourceLocation BOSS_TOOLTIP = FDBosses.location("textures/gui/boss_screen_tooltip.png");
    private static final ResourceLocation STUN_STAR_TEXTURE = FDBosses.location("textures/item/stun_star.png");

    public static void renderStunHalo(PoseStack matrices, MultiBufferSource buffers, float time, float alpha, float radius, int starCount){
        Minecraft mc = Minecraft.getInstance();

        float rotationStep = 2 * FDMathUtil.FPI / starCount;
        float trailAngle = rotationStep / 2;

        int segments = 4;

        List<Vector3f> points = new ArrayList<>(segments + 1);

        for (int i = 0; i <= segments; i++){
            float angle = trailAngle * (i - segments) / segments;
            points.add(new Vector3f(radius * (float) Math.sin(angle), 0, radius * (float) Math.cos(angle)));
        }

        var trail = ShapeOnCurveRenderer.start(buffers.getBuffer(RenderType.lightning()))
                .shape(FD2DShape.createSimpleCircleNVertexShape(0.055f,3))
                .trailScalingFunction()
                .startColor(new FDColor(1f,1f,1f,0.5f))
                .endColor(new FDColor(1f,0.9f,0.2f,alpha))
                .curvePositions(points)
                .pose(matrices);

        for (int i = 0; i < starCount; i++){
            matrices.pushPose();
            matrices.mulPose(Axis.YP.rotation(time + i * rotationStep));
            trail.render();
            matrices.popPose();
        }

        var camera = mc.getEntityRenderDispatcher().cameraOrientation();
        var star = QuadRenderer.start(buffers.getBuffer(RenderType.eyes(STUN_STAR_TEXTURE)))
                .pose(matrices)
                .direction(new Vec3(0,0,1))
                .size(0.2f)
                .color(1f,1f,1f,alpha);

        for (int i = 0; i < starCount; i++){

            float angle = time + i * rotationStep;
            float p = i / (starCount - 1f);

            matrices.pushPose();

            matrices.translate(radius * Math.sin(angle), 0, radius * Math.cos(angle));
            matrices.mulPose(camera);
            matrices.mulPose(Axis.ZP.rotationDegrees((float)Math.sin(time * 2 + p * FDMathUtil.FPI * 120) * 20));

            float scale = (((float) Math.sin(time * 2) + 1) * 0.5f);
            scale = FDMathUtil.lerp(0.75f, 1f, scale);

            matrices.scale(scale, scale, scale);

            star.render();
            matrices.popPose();
        }

    }

    public static FDColor lerpColor(FDColor from, FDColor to, float p){
        return new FDColor(
                FDMathUtil.lerp(from.r, to.r, p),
                FDMathUtil.lerp(from.g, to.g, p),
                FDMathUtil.lerp(from.b, to.b, p),
                FDMathUtil.lerp(from.a, to.a, p)
        );
    }

    public static MutableComponent textColorWave(Component component, float time, float frequency, int fromColor, int toColor){
        MutableComponent result = Component.empty();
        FDColor from = FDColor.decode(fromColor | 0xff000000);
        FDColor to = FDColor.decode(toColor | 0xff000000);
        AtomicInteger index = new AtomicInteger(0);

        StringDecomposer.iterateFormatted(component, Style.EMPTY, (position, style, codePoint) -> {
            float p = (float) (Math.sin(time - index.getAndIncrement() * frequency) * 0.5 + 0.5);
            int color = lerpColor(from, to, p).encode() & 0xffffff;
            result.append(Component.literal(Character.toString(codePoint)).setStyle(style.withColor(color)));
            return true;
        });

        return result;
    }

    public static void renderCenteredShadowedBox(GuiGraphics graphics, float x, float y, float w, float h, float shadowSize, int shadowDetail){
        renderShadowedBox(graphics, x - w / 2, y - h / 2, w, h, shadowSize, shadowDetail);
    }

    public static void renderShadowedBox(GuiGraphics graphics, float x, float y, float w, float h, float shadowSize, int shadowDetail){
        PoseStack matrices = graphics.pose();

        FDRenderUtil.fill(matrices, x, y, w, h, 0,0,0,1);

        float shadowStart = 0.75f;

        float oneEdgeDimension = shadowSize / shadowDetail;

        for (int i = 0; i < shadowDetail; i++){
            float p = i / (float) shadowDetail;
            float alpha = (1 - p)  * shadowStart;
            float edgeSize = oneEdgeDimension * (i + 1);

            FDRenderUtil.fill(matrices, x - edgeSize, y - edgeSize, w + edgeSize * 2, oneEdgeDimension, 0, 0, 0, alpha);
            FDRenderUtil.fill(matrices, x - edgeSize, y + edgeSize + h - oneEdgeDimension, w + edgeSize * 2, oneEdgeDimension, 0, 0, 0, alpha);

            FDRenderUtil.fill(matrices, x - edgeSize, y - edgeSize + oneEdgeDimension, oneEdgeDimension, edgeSize * 2 + h - oneEdgeDimension * 2, 0, 0, 0, alpha);
            FDRenderUtil.fill(matrices, x + edgeSize + w - oneEdgeDimension, y - edgeSize + oneEdgeDimension, oneEdgeDimension, edgeSize * 2 + h - oneEdgeDimension * 2, 0, 0, 0, alpha);
        }

    }

    public static void rotateRay(PoseStack matrices, Vec3 camera, Vec3 dir){
        FDRenderUtil.applyMovementMatrixRotations(matrices,dir);

        Vec3 n = FDMathUtil.getNormalVectorFromLineToPoint(Vec3.ZERO,dir,camera);

        Matrix4f mt2 = new Matrix4f();
        FDRenderUtil.applyMovementMatrixRotations(mt2,dir);
        Vector4f up = new Vector4f(0,0,1,1); mt2.transform(up);
        Vector4f left = new Vector4f(1,0,0,1); mt2.transform(left);
        Vec3 vup = new Vec3(up.x / up.w,up.y / up.w,up.z / up.w);
        Vec3 vleft = new Vec3(left.x,left.y,left.z);


        float betweenVectors = (float) FDMathUtil.angleBetweenVectors(n,vup);

        if (vleft.dot(n) > 0) {
            matrices.mulPose(Axis.YP.rotation(betweenVectors));
        }else{
            matrices.mulPose(Axis.YP.rotation(-betweenVectors));
        }
    }

    public static void renderLine(GuiGraphics graphics, float x1, float y1, float x2, float y2, float width, float r, float g, float b, float a){

        PoseStack matrices = graphics.pose();
        matrices.pushPose();

        matrices.translate(x1,y1,0);

        float v1 = x2 - x1;
        float v2 = y2 - y1;

        float angle = (float) Math.atan2(v1,v2 + 0.00001);

        matrices.mulPose(Axis.ZN.rotation(angle));

        float len = new Vector2f(v1,v2).length();

        FDRenderUtil.fill(matrices, -width/2,0,width,len,r,g,b,a);

        matrices.popPose();

    }
    public static void renderLine(GuiGraphics graphics, float x1, float y1, float x2, float y2, float width, float r, float g, float b, float a, float re, float ge, float be, float ae){

        PoseStack matrices = graphics.pose();
        matrices.pushPose();

        matrices.translate(x1,y1,0);

        float v1 = x2 - x1;
        float v2 = y2 - y1;

        float angle = (float) Math.atan2(v1,v2 + 0.00001);

        matrices.mulPose(Axis.ZN.rotation(angle));

        float len = new Vector2f(v1,v2).length();

        FDRenderUtil.fill(matrices, -width/2,0,width,len,r,g,b,a, r,g,b,a, re,ge,be,ae, re,ge,be,ae);

        matrices.popPose();

    }

    public static Vector3f planeNormal(Vector3f a, Vector3f b, Vector3f c) {
        Vector3f ab = new Vector3f(b).sub(a);
        Vector3f ac = new Vector3f(c).sub(a);

        return ab.cross(ac).normalize();
    }

    public static Vector2f renderBossScreenTooltip(GuiGraphics graphics, Component component,float x,float y, float desiredTextWidth,int textColor, float textScale) {
        Window window = Minecraft.getInstance().getWindow();

        return renderBossScreenTooltip(graphics,component,x,y,desiredTextWidth,textColor,textScale,0,0, window.getGuiScaledWidth(), window.getGuiScaledHeight());
    }

    public static Vector2f renderBossScreenTooltip(GuiGraphics graphics, Component component,float x,float y, float desiredTextWidth, int textColor, float textScale,float borderXStart, float borderYStart, float borderXEnd, float borderYEnd) {
        Font font = Minecraft.getInstance().font;

        float lineHeight = font.lineHeight * textScale;

        List<FormattedText> charSequences = font.getSplitter().splitLines(component, Math.round(desiredTextWidth / textScale), Style.EMPTY);

        float height = charSequences.size() * lineHeight;

        float width = 0;

        for (FormattedText sequence : charSequences) {
            width = Math.max(font.width(sequence),width);
        }

        Vector2f v = renderBossScreenTooltip(graphics.pose(), x, y, width + lineHeight, height + lineHeight, borderXStart, borderYStart, borderXEnd, borderYEnd);

        int index = 0;
        for (FormattedText sequence : charSequences) {

            FDRenderUtil.renderScaledText(graphics, Language.getInstance().getVisualOrder(sequence), v.x + lineHeight / 2, v.y + index * lineHeight + lineHeight / 2, textScale, false, textColor);

            index++;
        }
        return v;
    }

    /**
     * Returns where the content should be rendered
     */
    public static Vector2f renderBossScreenTooltip(PoseStack matrices, float x, float y, float inWidth, float inHeight){
        Window window = Minecraft.getInstance().getWindow();
        return renderBossScreenTooltip(matrices,x,y,inWidth,inHeight,0,0,window.getGuiScaledWidth(),window.getGuiScaledHeight());
    }

    public static final int EDGE_SIZE = 7;


    public static Vector2f renderBossScreenTooltip(PoseStack matrices, float x, float y, float inWidth, float inHeight, float borderXStart, float borderYStart, float borderXEnd, float borderYEnd){
        FDRenderUtil.bindTexture(BOSS_TOOLTIP);

        float edgeWidth = EDGE_SIZE;
        float edgeHeight = EDGE_SIZE;
        float texWidth = 16;
        float texHeight = 16;

        float xRenderStart = Mth.clamp(x,borderXStart,borderXEnd - inWidth - edgeWidth * 2);
        float yRenderStart = Mth.clamp(y,borderYStart,borderYEnd - inHeight - edgeHeight * 2);


        //corners
        FDRenderUtil.blitWithBlend(matrices, xRenderStart, yRenderStart, edgeWidth,edgeHeight, 0,0,edgeWidth,edgeHeight,texWidth,texHeight,0,1f);

        FDRenderUtil.blitWithBlend(matrices, xRenderStart + inWidth + edgeWidth, yRenderStart, edgeWidth,edgeHeight, edgeWidth,0,edgeWidth,edgeHeight,texWidth,texHeight,0,1f);

        FDRenderUtil.blitWithBlend(matrices, xRenderStart, yRenderStart + inHeight + edgeHeight, edgeWidth,edgeHeight, 0,edgeHeight,edgeWidth,edgeHeight,texWidth,texHeight,0,1f);

        FDRenderUtil.blitWithBlend(matrices, xRenderStart + inWidth + edgeWidth, yRenderStart + inHeight + edgeHeight, edgeWidth,edgeHeight, edgeWidth,edgeHeight,edgeWidth,edgeHeight,texWidth,texHeight,0,1f);


        //borders
        FDRenderUtil.blitWithBlend(matrices,xRenderStart + edgeWidth, yRenderStart, inWidth, 7, 14,0,1,7,texWidth,texHeight,0,1f);

        FDRenderUtil.blitWithBlend(matrices,xRenderStart + edgeWidth, yRenderStart + inHeight + edgeHeight, inWidth, 7, 15,0,1,7,texWidth,texHeight,0,1f);

        FDRenderUtil.blitWithBlend(matrices, xRenderStart, yRenderStart + edgeHeight,7, inHeight, 0,14,7,1,texWidth,texHeight,0,1f);

        FDRenderUtil.blitWithBlend(matrices, xRenderStart + edgeWidth + inWidth, yRenderStart + edgeHeight,7, inHeight, 0,15,7,1,texWidth,texHeight,0,1f);


        //innards
        FDRenderUtil.blitWithBlend(matrices,xRenderStart + edgeWidth,yRenderStart + edgeHeight, inWidth,inHeight,15,0,1,1,texWidth,texHeight,0,1f);


        Vector2f toReturn = new Vector2f(xRenderStart + edgeWidth, yRenderStart + edgeHeight);

        return toReturn;
    }

}
