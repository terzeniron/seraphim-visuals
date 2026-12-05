package com.example.seraphimvisuals.client.gui.hud;

import com.example.seraphimvisuals.client.gui.render.TextRender;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class TotemCounter implements HudElement {
    public static final TotemCounter INSTANCE = new TotemCounter();
    private static final Map<UUID, Integer> POPS = new HashMap<>();
    private static final float X = 40.0F;
    private static final float Y = 170.0F;
    private static final float WIDTH = 120.0F;
    private static final float HEIGHT = 39.0F;
    private static final float RADIUS = 10.0F;
    private static final float ICON_SIZE = 18.0F;

    private TotemCounter() {
    }

    public static void onTotemPop(Entity entity) {
        if (entity == null) {
            return;
        }
        UUID uuid = entity.getUuid();
        POPS.merge(uuid, 1, Integer::sum);
    }

    public static int getPops(UUID uuid) {
        return uuid == null ? 0 : POPS.getOrDefault(uuid, 0);
    }

    public static void resetPops() {
        POPS.clear();
    }

    public static void clearPops(UUID uuid) {
        if (uuid != null) {
            POPS.remove(uuid);
        }
    }

    @Override
    public String id() {
        return "totemCounter";
    }

    @Override
    public float x() {
        return X;
    }

    @Override
    public float y() {
        return Y;
    }

    @Override
    public float width() {
        return WIDTH;
    }

    @Override
    public float height() {
        return HEIGHT;
    }

    @Override
    public boolean hasContent() {
        return true;
    }

    @Override
    public void render(DrawContext context, Hud hud) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player == null) {
            return;
        }

        if (!player.isAlive()) {
            clearPops(player.getUuid());
        }

        int totems = countTotems(player);
        int pops = getPops(player.getUuid());
        String countText = String.valueOf(totems);
        String popsText = pops > 0 ? " -" + pops : "";

        hud.panel(context, X, Y, WIDTH, HEIGHT, RADIUS);
        Hud.item(context, new ItemStack(Items.TOTEM_OF_UNDYING), X + 10.0F, Y + 10.5F, ICON_SIZE);

        float textX = X + 34.0F;
        TextRender.draw(context, countText, textX, Y + 24.5F, 14.241F, Hud.animatedColor(-2434342));
        float countWidth = TextRender.width(countText, 14.241F);
        if (pops > 0) {
            int popColor = popColor(pops);
            TextRender.draw(context, popsText, textX + countWidth + 2.0F, Y + 24.5F, 13.224F, Hud.animatedColor(popColor));
        }

        String label = "totems";
        float labelX = X + WIDTH - 10.0F - TextRender.width(label, 11.0F);
        TextRender.draw(context, label, labelX, Y + 24.5F, 11.0F, Hud.animatedColor(-1076176166));
    }

    private static int countTotems(ClientPlayerEntity player) {
        int count = 0;
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (stack.isOf(Items.TOTEM_OF_UNDYING)) {
                count += stack.getCount();
            }
        }
        ItemStack offhand = player.getOffHandStack();
        if (offhand.isOf(Items.TOTEM_OF_UNDYING)) {
            // offhand is already included in inventory in modern versions? check: inventory.size() includes main+armor+offhand in 1.21? 
            // In 1.21.11 PlayerInventory.size() returns 41 (36 main + 4 armor + 1 offhand). So offhand is included. Avoid double count.
        }
        return count;
    }

    private static int popColor(int pops) {
        if (pops == 1) return 0xFF55FF55;
        if (pops == 2) return 0xFFFFFF55;
        if (pops == 3) return 0xFFFFAA00;
        if (pops == 4) return 0xFFFF5555;
        return 0xFFAA0000;
    }
}

