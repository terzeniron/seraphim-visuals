package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.compat.SeraphimRender;
import com.example.seraphimvisuals.compat.WorldRenderContext;
import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.BooleanSetting;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class FTRegion extends Module {
    private static final Map<Block, RegionDef> REGION_DEFS = new HashMap<>();

    static {
        REGION_DEFS.put(Blocks.IRON_BLOCK, new RegionDef(1));
        REGION_DEFS.put(Blocks.GOLD_BLOCK, new RegionDef(2));
        REGION_DEFS.put(Blocks.DIAMOND_BLOCK, new RegionDef(3));
        REGION_DEFS.put(Blocks.DIAMOND_ORE, new RegionDef(4));
        REGION_DEFS.put(Blocks.DEEPSLATE_DIAMOND_ORE, new RegionDef(4));
        REGION_DEFS.put(Blocks.EMERALD_BLOCK, new RegionDef(7));
        REGION_DEFS.put(Blocks.EMERALD_ORE, new RegionDef(12));
        REGION_DEFS.put(Blocks.DEEPSLATE_EMERALD_ORE, new RegionDef(12));
    }

    private final BooleanSetting handPreview = new BooleanSetting("Предпросмотр в руке", true);
    private final BooleanSetting throughWalls = new BooleanSetting("Через стены", true);

    public FTRegion() {
        super("FTregion", "Визуализация границ приватов FunTime", Category.UTILITY);
        this.addSettings(this.handPreview, this.throughWalls);
    }

    @Override
    public void onWorldRender(WorldRenderContext context) {
        if (this.mc.player == null || this.mc.world == null) {
            return;
        }
        if (!this.handPreview.getValue()) {
            return;
        }

        RegionDef heldDef = this.getHeldRegionDef();
        if (heldDef == null) {
            return;
        }
        if (!(this.mc.crosshairTarget instanceof BlockHitResult hitResult) || hitResult.getType() != HitResult.Type.BLOCK) {
            return;
        }

        BlockPos hitPos = hitResult.getBlockPos();
        // Если игрок нажимает/наводится на приватный блок - границы не показываем
        if (this.isPrivateBlock(hitPos)) {
            return;
        }

        BlockPos placePos = hitResult.getBlockPos().offset(hitResult.getSide());
        // Не показывать превью, если на позиции установки уже есть приват
        if (this.isPrivateBlock(placePos)) {
            return;
        }

        Vec3d cameraPos = context.camera().getCameraPos();
        MatrixStack matrices = context.matrixStack();
        boolean through = this.throughWalls.getValue();
        this.renderRegion(matrices, context, cameraPos, placePos, heldDef, through);
    }

    private RegionDef getHeldRegionDef() {
        RegionDef def = regionDefFromStack(this.mc.player.getMainHandStack());
        if (def != null) {
            return def;
        }
        return regionDefFromStack(this.mc.player.getOffHandStack());
    }

    private static RegionDef regionDefFromStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        if (stack.getItem() instanceof BlockItem blockItem) {
            return REGION_DEFS.get(blockItem.getBlock());
        }
        return null;
    }

    private boolean isPrivateBlock(BlockPos pos) {
        if (this.mc.world == null) return false;
        return REGION_DEFS.containsKey(this.mc.world.getBlockState(pos).getBlock());
    }

    private void renderRegion(MatrixStack matrices, WorldRenderContext context, Vec3d cameraPos, BlockPos pos, RegionDef def, boolean through) {
        double x = pos.getX() - cameraPos.x;
        double y = pos.getY() - cameraPos.y;
        double z = pos.getZ() - cameraPos.z;

        // Радиус считается в блоках ПОСЛЕ центрального блока привата (+1 блок к радиусу)
        int r = def.radius + 1;
        Box regionBox = new Box(
            x - r, y - r, z - r,
            x + r + 1, y + r + 1, z + r + 1
        );
        Box coreBox = new Box(x, y, z, x + 1, y + 1, z + 1);

        float regionFillAlpha = 0.10f;
        float regionLineAlpha = 0.95f;
        float coreFillAlpha = 0.28f;
        float coreLineAlpha = 1.0f;

        // Region: soft fill + white edges
        this.drawFilledBox(matrices, regionBox, 0.75f, 0.90f, 1.0f, regionFillAlpha, through);
        this.drawOutlinedBox(matrices, regionBox, 1.0f, 1.0f, 1.0f, regionLineAlpha, through, 1.5f);

        // Core block: denser fill + white outline
        this.drawFilledBox(matrices, coreBox, 0.35f, 0.65f, 1.0f, coreFillAlpha, through);
        this.drawOutlinedBox(matrices, coreBox, 1.0f, 1.0f, 1.0f, coreLineAlpha, through, 1.5f);
    }

    private void drawFilledBox(MatrixStack matrices, Box box, float r, float g, float b, float a, boolean through) {
        matrices.push();
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.QUADS, VertexFormats.POSITION_COLOR);
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        // bottom
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        // top
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        // north
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        // south
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        // west
        buffer.vertex(matrix, minX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, minY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, minX, maxY, minZ).color(r, g, b, a);
        // east
        buffer.vertex(matrix, maxX, minY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, minZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, maxY, maxZ).color(r, g, b, a);
        buffer.vertex(matrix, maxX, minY, maxZ).color(r, g, b, a);

        SeraphimRender.drawColor(buffer, through ? SeraphimRender.POS_COLOR_QUADS_NODEPTH : SeraphimRender.POS_COLOR_QUADS);
        matrices.pop();
    }

    private void drawOutlinedBox(MatrixStack matrices, Box box, float r, float g, float b, float a, boolean through, float lineWidth) {
        matrices.push();
        Matrix4f matrix = matrices.peek().getPositionMatrix();
        BufferBuilder buffer = Tessellator.getInstance().begin(DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        float minX = (float) box.minX;
        float minY = (float) box.minY;
        float minZ = (float) box.minZ;
        float maxX = (float) box.maxX;
        float maxY = (float) box.maxY;
        float maxZ = (float) box.maxZ;

        // bottom rectangle
        line(buffer, matrix, minX, minY, minZ, maxX, minY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, minZ, maxX, minY, maxZ, r, g, b, a);
        line(buffer, matrix, maxX, minY, maxZ, minX, minY, maxZ, r, g, b, a);
        line(buffer, matrix, minX, minY, maxZ, minX, minY, minZ, r, g, b, a);
        // top rectangle
        line(buffer, matrix, minX, maxY, minZ, maxX, maxY, minZ, r, g, b, a);
        line(buffer, matrix, maxX, maxY, minZ, maxX, maxY, maxZ, r, g, b, a);
        line(buffer, matrix, maxX, maxY, maxZ, minX, maxY, maxZ, r, g, b, a);
        line(buffer, matrix, minX, maxY, maxZ, minX, maxY, minZ, r, g, b, a);
        // vertical edges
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

    private static void line(BufferBuilder buffer, Matrix4f matrix, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        buffer.vertex(matrix, x1, y1, z1).color(r, g, b, a);
        buffer.vertex(matrix, x2, y2, z2).color(r, g, b, a);
    }

    private static final class RegionDef {
        final int radius;

        RegionDef(int radius) {
            this.radius = radius;
        }
    }
}
