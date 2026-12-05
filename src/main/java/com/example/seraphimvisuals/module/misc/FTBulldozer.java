package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.compat.SeraphimRender;
import com.example.seraphimvisuals.compat.WorldRenderContext;
import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.BooleanSetting;
import com.example.seraphimvisuals.setting.NumberSetting;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * FTBulldozer - визуализирует область добычи для чар FunTime "Бульдозер I/II".
 * При наведении на блок с инструментом, имеющим зачарование Бульдозер, показывает
 * 3D-область 3x3x(depth), которая будет выкопана.
 */
public final class FTBulldozer extends Module {
    // Outline settings
    private final BooleanSetting outline = new BooleanSetting("Контур", true);
    private final NumberSetting outlineAlpha = new NumberSetting("Прозрачность линий", 220.0, 0.0, 255.0, 1.0, this.outline::getValue);
    private final NumberSetting lineWidth = new NumberSetting("Толщина линий", 1.5, 0.5, 5.0, 0.1, this.outline::getValue);

    // Fill settings
    private final BooleanSetting fill = new BooleanSetting("Заливка", true);
    private final NumberSetting fillAlpha = new NumberSetting("Прозрачность заливки", 35.0, 0.0, 255.0, 1.0, this.fill::getValue);

    // Misc settings
    private final BooleanSetting centerBlock = new BooleanSetting("Центральный блок", true);
    private final BooleanSetting throughWalls = new BooleanSetting("Через стены", true);

    public FTBulldozer() {
        super("FTBulldozer", "Подсветка области добычи чара Бульдозер (FunTime)", Category.UTILITY);
        this.addSettings(
            this.outline,
            this.outlineAlpha,
            this.lineWidth,
            this.fill,
            this.fillAlpha,
            this.centerBlock,
            this.throughWalls
        );
    }

    @Override
    public void onWorldRender(WorldRenderContext context) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }

        // Must be looking at a block
        HitResult hitResult = this.mc.crosshairTarget;
        if (!(hitResult instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        // Определяем глубину бульдозера по зачарованию на предмете в основной руке
        ItemStack mainHand = this.mc.player.getMainHandStack();
        int depth = getBulldozerDepth(mainHand);
        if (depth <= 0) {
            return;
        }

        Vec3d cameraPos = context.camera().getCameraPos();
        MatrixStack matrices = context.matrixStack();
        boolean through = this.throughWalls.getValue();

        int x = blockHit.getBlockPos().getX();
        int y = blockHit.getBlockPos().getY();
        int z = blockHit.getBlockPos().getZ();
        Direction side = blockHit.getSide();

        Box areaBox = buildAreaBox(x, y, z, side, depth).offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        Box targetBox = new Box(x, y, z, x + 1, y + 1, z + 1).offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        // Fill area
        if (this.fill.getValue()) {
            float a = this.fillAlpha.getValue().floatValue() / 255.0f;
            drawFilledBox(matrices, areaBox, 1.0f, 1.0f, 1.0f, a, through);
        }

        // Outline area
        if (this.outline.getValue()) {
            float a = this.outlineAlpha.getValue().floatValue() / 255.0f;
            float lw = this.lineWidth.getValue().floatValue();
            drawOutlinedBox(matrices, areaBox, 1.0f, 1.0f, 1.0f, a, through, lw);
        }

        // Optional center block highlight
        if (this.centerBlock.getValue()) {
            drawFilledBox(matrices, targetBox, 0.55f, 0.85f, 1.0f, 0.20f, through);
            drawOutlinedBox(matrices, targetBox, 1.0f, 1.0f, 1.0f, 0.90f, through, 1.5f);
        }
    }

    /**
     * Определяет уровень зачарования "Бульдозер" по компонентам зачарований предмета.
     * Возвращает 2 для Бульдозер II/2, 1 для Бульдозер I/1, либо 0 если не найдено.
     */
    private static int getBulldozerDepth(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }

        int depth = findBulldozerDepth(stack.get(DataComponentTypes.ENCHANTMENTS));
        if (depth > 0) return depth;
        return findBulldozerDepth(stack.get(DataComponentTypes.STORED_ENCHANTMENTS));
    }

    private static int findBulldozerDepth(ItemEnchantmentsComponent component) {
        if (component == null) return 0;
        for (RegistryEntry<Enchantment> entry : component.getEnchantments()) {
            int depth = getBulldozerDepth(entry, component);
            if (depth > 0) return depth;
        }
        return 0;
    }

    private static int getBulldozerDepth(RegistryEntry<Enchantment> entry, ItemEnchantmentsComponent component) {
        String name = "";
        try {
            net.minecraft.text.Text desc = entry.value().description();
            if (desc != null) {
                String raw = desc.getString();
                String stripped = Formatting.strip(raw);
                name = (stripped == null ? raw : stripped).toLowerCase(java.util.Locale.ROOT);
            }
        } catch (Throwable ignored) {
        }

        String id = "";
        try {
            String rawId = entry.getIdAsString();
            if (rawId != null) id = rawId.toLowerCase(java.util.Locale.ROOT);
        } catch (Throwable ignored) {
        }

        boolean isBulldozer = name.contains("бульдозер") || name.contains("bulldozer")
            || id.contains("бульдозер") || id.contains("bulldozer");
        if (!isBulldozer) return 0;

        // Сначала пробуем реальный уровень зачарования из компонента
        int level = 0;
        try {
            level = component.getLevel(entry);
        } catch (Throwable ignored) {
        }
        if (level >= 2) return 2;
        if (level == 1) {
            // Уровень 1, но имя может явно указывать II (кастомные случаи)
            if (name.contains(" ii") || name.endsWith("ii") || name.contains("2")) return 2;
            return 1;
        }

        // Фоллбек: парсим уровень из имени/ID
        if (name.contains(" ii") || name.endsWith("ii") || name.contains("2") || id.contains("2")) return 2;
        if (name.contains(" i") || name.endsWith("i") || name.contains("1") || id.contains("1")) return 1;
        return 1;
    }

    /**
     * Builds the excavation Box (3x3 x depth) based on targeted block, hit side, and bulldozer depth.
     * The area extends "into" the block, away from the player (opposite to the hit face normal).
     */
    private static Box buildAreaBox(int x, int y, int z, Direction side, int depth) {
        int extra = depth - 1; // 0 for I, 1 for II
        return switch (side) {
            case DOWN -> new Box(x - 1, y, z - 1, x + 2, y + 1 + extra, z + 2);
            case UP -> new Box(x - 1, y - extra, z - 1, x + 2, y + 1, z + 2);
            case NORTH -> new Box(x - 1, y - 1, z, x + 2, y + 2, z + 1 + extra);
            case SOUTH -> new Box(x - 1, y - 1, z - extra, x + 2, y + 2, z + 1);
            case WEST -> new Box(x, y - 1, z - 1, x + 1 + extra, y + 2, z + 2);
            case EAST -> new Box(x - extra, y - 1, z - 1, x + 1, y + 2, z + 2);
        };
    }

    private static void drawFilledBox(MatrixStack matrices, Box box, float r, float g, float b, float a, boolean through) {
        matrices.push();
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        // Bottom
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        // Top
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        // North
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        // South
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        // West
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        // East
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);

        SeraphimRender.drawColor(buffer, through ? SeraphimRender.POS_COLOR_QUADS_NODEPTH : SeraphimRender.POS_COLOR_QUADS);
        matrices.pop();
    }

    private static void drawOutlinedBox(MatrixStack matrices, Box box, float r, float g, float b, float a, boolean through, float lineWidth) {
        matrices.push();
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        // Bottom rectangle
        line(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        line(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);
        // Top rectangle
        line(buffer, matrix, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        line(buffer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        line(buffer, matrix, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);
        // Vertical edges
        line(buffer, matrix, minX, minY, minZ, minX, maxY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, maxZ, maxX, maxY, maxZ, r, g, b, a);
        line(buffer, matrix, minX, minY, maxZ, minX, maxY, maxZ, r, g, b, a);

        float prevWidth = GL11.glGetFloat(GL11.GL_LINE_WIDTH);
        GL11.glLineWidth(lineWidth);
        SeraphimRender.drawColor(buffer, through ? SeraphimRender.POS_COLOR_LINES_NODEPTH : SeraphimRender.POS_COLOR_LINES);
        GL11.glLineWidth(prevWidth);
        matrices.pop();
    }

    private static void line(BufferBuilder buffer, Matrix4f matrix,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float r, float g, float b, float a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
    }
}

