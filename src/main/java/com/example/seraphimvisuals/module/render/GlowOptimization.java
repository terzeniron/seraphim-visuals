package com.example.seraphimvisuals.module.render;

import com.example.seraphimvisuals.compat.SeraphimRender;
import com.example.seraphimvisuals.compat.WorldRenderContext;
import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.NumberSetting;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.awt.Color;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class GlowOptimization extends Module {
    private final NumberSetting alpha = new NumberSetting("Прозрачность свечения", 255.0, 0.0, 255.0, 1.0);

    public GlowOptimization() {
        super("Glow Optimization", "Заменяет свечение на хитбокс для оптимизации", Category.VISUALS);
        this.addSettings(this.alpha);
    }

    public int getAlpha() {
        return this.alpha.getIntValue();
    }

    @Override
    public void onWorldRender(WorldRenderContext context) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) {
            return;
        }

        int a = this.getAlpha();
        if (a <= 0) {
            return;
        }

        Color color = new Color(255, 255, 255, a);
        Vec3d cameraPos = context.camera().getCameraPos();
        MatrixStack matrices = context.matrixStack();
        float tickDelta = context.tickCounter().getTickProgress(false);

        for (Entity entity : mc.world.getEntities()) {
            if (entity == null || entity == mc.player || !entity.isGlowing() || entity.isRemoved()) {
                continue;
            }

            Box box = entity.getBoundingBox();
            if (box == null) {
                continue;
            }

            Vec3d lerped = entity.getLerpedPos(tickDelta);
            Box interpolated = box.offset(lerped.subtract(entity.getEntityPos())).expand(0.002);
            renderOutline(matrices, interpolated, cameraPos, color, 1.5F);
        }
    }

    private static void renderOutline(MatrixStack matrices, Box box, Vec3d cameraPos, Color color, float lineWidth) {
        Box shifted = box.offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        float minX = (float) shifted.minX;
        float minY = (float) shifted.minY;
        float minZ = (float) shifted.minZ;
        float maxX = (float) shifted.maxX;
        float maxY = (float) shifted.maxY;
        float maxZ = (float) shifted.maxZ;
        float r = color.getRed() / 255.0F;
        float g = color.getGreen() / 255.0F;
        float b = color.getBlue() / 255.0F;
        float al = color.getAlpha() / 255.0F;

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, al);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, al);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, al);
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, al);

        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, al);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, al);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, al);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, al);

        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, al);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, al);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, al);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, al);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, al);

        SeraphimRender.drawColorLines(buffer, SeraphimRender.POS_COLOR_LINES, lineWidth);
    }
}
