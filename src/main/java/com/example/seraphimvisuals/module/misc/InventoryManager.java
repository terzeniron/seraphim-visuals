package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.client.gui.InventoryManagerScreen;
import com.example.seraphimvisuals.client.gui.font.FontManager;
import com.example.seraphimvisuals.inventory.InventoryPresetManager;
import com.example.seraphimvisuals.inventory.ItemSignature;
import com.example.seraphimvisuals.inventory.InventoryPresetManager$MissingEntry;
import com.example.seraphimvisuals.inventory.InventoryPresetManager$Preset;
import com.example.seraphimvisuals.inventory.InventoryPresetManager$SavedStack;
import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.module.render.ClickGui;
import com.example.seraphimvisuals.setting.ActionSetting;
import com.example.seraphimvisuals.util.render.RenderUtil;
import java.awt.Color;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.item.ItemStack;

public class InventoryManager extends Module {
    private static String activePresetName;
    private static InventoryPresetManager$Preset cachedPreset;
    private static String cachedPresetName;
    private static long presetCacheTick = Long.MIN_VALUE;
    private static float missingScroll;
    private static long lastMissingCacheTick = Long.MIN_VALUE;
    private static java.util.Set<String> missingItemIds = java.util.Collections.emptySet();
    private static List<InventoryPresetManager$MissingEntry> cachedMissingEntries = java.util.Collections.emptyList();
    private static InventoryPresetManager$SavedStack hoveredDesired;
    private static int hoveredMouseX;
    private static int hoveredMouseY;
    private final ActionSetting openPresets = new ActionSetting("Открыть пресеты", this::openPresetScreen);

    public InventoryManager() {
        super("Inventory Manager", "Менеджер инвентарей: пресеты и подсветка слотов", Category.MISC);
        this.addSettings(this.openPresets);
    }

    private void openPresetScreen() {
        if (this.mc != null) {
            this.mc.setScreen(new InventoryManagerScreen(this.mc.currentScreen));
        }
    }

    @Override
    public void onEnable() {
        if (this.mc != null && this.mc.player != null) {
            this.mc.execute(() -> {
                if (!(this.mc.currentScreen instanceof InventoryScreen)) {
                    this.mc.setScreen(new InventoryScreen(this.mc.player));
                }
            });
        }
    }

    public static void setActivePreset(String presetName) {
        if (presetName == null || presetName.isBlank()) {
            activePresetName = null;
            cachedPreset = null;
            cachedPresetName = null;
            cachedMissingEntries = java.util.Collections.emptyList();
            missingItemIds = java.util.Collections.emptySet();
            lastMissingCacheTick = Long.MIN_VALUE;
            return;
        }
        if (presetName.equals(activePresetName)) {
            activePresetName = null; // toggle off - only one active preset
            cachedPreset = null;
            cachedPresetName = null;
            cachedMissingEntries = java.util.Collections.emptyList();
            missingItemIds = java.util.Collections.emptySet();
            lastMissingCacheTick = Long.MIN_VALUE;
            return;
        }
        activePresetName = presetName;
        cachedPreset = null;
        cachedPresetName = null;
        cachedMissingEntries = java.util.Collections.emptyList();
        lastMissingCacheTick = Long.MIN_VALUE;
    }

    public static void invalidatePresetCache() {
        cachedPreset = null;
        cachedPresetName = null;
        cachedMissingEntries = java.util.Collections.emptyList();
        missingItemIds = java.util.Collections.emptySet();
        lastMissingCacheTick = Long.MIN_VALUE;
        presetCacheTick = Long.MIN_VALUE;
    }

    public static String getActivePresetName() {
        return activePresetName;
    }

    public static InventoryPresetManager$Preset getActivePreset() {
        if (activePresetName == null || activePresetName.isBlank()) {
            return null;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        long tick = client.world != null ? client.world.getTime() : 0L;
        if (cachedPreset != null && activePresetName.equals(cachedPresetName) && (tick - presetCacheTick) < 20L) {
            return cachedPreset;
        }
        if (!activePresetName.equals(cachedPresetName) || (tick - presetCacheTick) >= 20L || presetCacheTick == Long.MIN_VALUE) {
            cachedPreset = InventoryPresetManager.INSTANCE.findPreset(activePresetName);
            cachedPresetName = activePresetName;
            presetCacheTick = tick;
            lastMissingCacheTick = Long.MIN_VALUE; // preset may have changed on disk/refresh
        }
        return cachedPreset;
    }

    public static void renderInventoryOverlay(DrawContext context, int mouseX, int mouseY, int guiX, int guiY, int backgroundWidth) {
        MinecraftClient client = MinecraftClient.getInstance();
        InventoryManager module = ModuleManager.INSTANCE.getModule(InventoryManager.class);
        if (module != null && module.isEnabled() && client.player != null) {
            InventoryPresetManager$Preset preset = getActivePreset();
            if (preset != null) {
                List<InventoryPresetManager$MissingEntry> entries = getCachedMissingEntries(preset);
                int panelX = guiX + backgroundWidth + 8;
                int panelY = guiY + 8;
                int panelW = 78;
                int panelH = Math.max(46, Math.min(142, entries.size() * 21 + 25));
                RenderUtil.drawRoundedRect(context, panelX, panelY, panelW, panelH, 4.0F, ClickGui.applyBackgroundOpacity(new Color(15, 15, 23, 214).getRGB()));
                int titleColor = entries.isEmpty() ? new Color(94, 230, 132).getRGB() : new Color(238, 74, 92).getRGB();
                FontManager.drawCustomTextScaled(context, entries.isEmpty() ? "Ready" : "Не хватает:", panelX + 7, panelY + 7, titleColor, false, 0.31F);
                if (!entries.isEmpty()) {
                    int listY = panelY + 22;
                    int listH = panelH - 26;
                    int maxScroll = Math.max(0, entries.size() * 21 - listH);
                    missingScroll = Math.max(0.0F, Math.min(missingScroll, maxScroll));
                    context.enableScissor(panelX, listY, panelX + panelW, panelY + panelH - 3);
                    float y = listY - missingScroll;

                    for (InventoryPresetManager$MissingEntry entry : entries) {
                        boolean hover = mouseX >= panelX + 4 && mouseX <= panelX + panelW - 4 && mouseY >= y - 1.0F && mouseY <= y + 19.0F;
                        if (hover) {
                            RenderUtil.drawRoundedRect(context, panelX + 4, y - 1.0F, panelW - 8, 20.0F, 3.0F, new Color(255, 255, 255, 24).getRGB());
                        }

                        drawTinyStack(context, entry.stack(), panelX + 7, Math.round(y + 1.0F));
                        FontManager.drawCustomTextScaled(context, "x" + entry.missingCount(), panelX + 29, y + 6.0F, -1, false, 0.32F);
                        y += 21.0F;
                    }

                    context.disableScissor();
                }
            }
        }
    }

    public static boolean mouseClickedInventoryOverlay(double mouseX, double mouseY, int button, int guiX, int guiY, int backgroundWidth) {
        MinecraftClient client = MinecraftClient.getInstance();
        InventoryManager module = ModuleManager.INSTANCE.getModule(InventoryManager.class);
        if (button == 0 && module != null && module.isEnabled() && client.player != null) {
            InventoryPresetManager$Preset preset = getActivePreset();
            if (preset == null) {
                return false;
            }
            List<InventoryPresetManager$MissingEntry> entries = getCachedMissingEntries(preset);
            int panelX = guiX + backgroundWidth + 8;
            int panelY = guiY + 8;
            int panelW = 78;
            int panelH = Math.max(46, Math.min(142, entries.size() * 21 + 25));
            if (!(mouseX < panelX) && !(mouseX > panelX + panelW) && !(mouseY < panelY) && !(mouseY > panelY + panelH)) {
                float y = panelY + 22 - missingScroll;

                for (InventoryPresetManager$MissingEntry entry : entries) {
                    if (mouseX >= panelX + 4 && mouseX <= panelX + panelW - 4 && mouseY >= y - 1.0F && mouseY <= y + 19.0F) {
                        AucSearch.searchSavedStack(client, entry.stack());
                        client.player.closeHandledScreen();
                        return true;
                    }

                    y += 21.0F;
                }

                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public static boolean mouseClickedMissingSlot(net.minecraft.screen.slot.Slot slot, int button) {
        MinecraftClient client = MinecraftClient.getInstance();
        InventoryManager module = ModuleManager.INSTANCE.getModule(InventoryManager.class);
        if (button != 0 || module == null || !module.isEnabled() || client.player == null || slot == null) {
            return false;
        }
        // Don't hijack normal item placement/swap - only search when cursor is empty
        if (!client.player.currentScreenHandler.getCursorStack().isEmpty()) {
            return false;
        }
        if (!(slot.inventory instanceof net.minecraft.entity.player.PlayerInventory)) {
            return false;
        }
        int invIndex = slot.getIndex();
        if (invIndex < 0 || invIndex > 40) {
            return false;
        }
        InventoryPresetManager$Preset preset = getActivePreset();
        if (preset == null) {
            return false;
        }
        InventoryPresetManager$SavedStack desired = getDesired(preset, invIndex);
        if (desired == null || desired.isEmpty()) {
            return false;
        }
        ItemStack current = slot.getStack();
        // Only intercept empty highlighted slots so user can move wrong/extra items normally
        if (current != null && !current.isEmpty()) {
            return false;
        }
        if (getSlotStatus(current, desired) == 0) {
            return false;
        }
        if (AucSearch.searchSavedStack(client, desired)) {
            client.player.closeHandledScreen();
            return true;
        }
        return false;
    }

    public static boolean mouseScrolledInventoryOverlay(double mouseX, double mouseY, double amount, int guiX, int guiY, int backgroundWidth) {
        InventoryManager module = ModuleManager.INSTANCE.getModule(InventoryManager.class);
        if (module != null && module.isEnabled()) {
            InventoryPresetManager$Preset preset = getActivePreset();
            if (preset == null) {
                return false;
            }
            List<InventoryPresetManager$MissingEntry> entries = getCachedMissingEntries(preset);
            int panelX = guiX + backgroundWidth + 8;
            int panelY = guiY + 8;
            int panelW = 78;
            int panelH = Math.max(46, Math.min(142, entries.size() * 21 + 25));
            if (!(mouseX < panelX) && !(mouseX > panelX + panelW) && !(mouseY < panelY) && !(mouseY > panelY + panelH)) {
                int maxScroll = Math.max(0, entries.size() * 21 - (panelH - 26));
                missingScroll = Math.max(0.0F, Math.min(maxScroll, missingScroll - (float)amount * 18.0F));
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public static void beginFrame() {
        hoveredDesired = null;
    }

    public static void renderSlotOverlay(DrawContext context, net.minecraft.screen.slot.Slot slot) {
        MinecraftClient client = MinecraftClient.getInstance();
        InventoryManager module = ModuleManager.INSTANCE.getModule(InventoryManager.class);
        if (module == null || !module.isEnabled() || client.player == null) {
            return;
        }
        if (!(slot.inventory instanceof net.minecraft.entity.player.PlayerInventory)) {
            return;
        }
        int invIndex = slot.getIndex();
        if (invIndex < 0 || invIndex > 40) {
            return;
        }
        InventoryPresetManager$Preset preset = getActivePreset();
        if (preset == null) {
            return;
        }
        InventoryPresetManager$SavedStack desired = getDesired(preset, invIndex);
        if (desired == null || desired.isEmpty()) {
            return;
        }

        ItemStack current = slot.getStack();
        int status = getSlotStatus(current, desired); // 0 ok, 1 yellow, 2 red
        if (status == 0) {
            return;
        }

        int color = status == 2 ? new Color(255, 72, 96, 150).getRGB() : new Color(255, 210, 74, 140).getRGB();
        RenderUtil.drawRoundedRect(context, slot.x, slot.y, 16.0F, 16.0F, 2.5F, color);
    }

    public static void renderGhostItem(DrawContext context, net.minecraft.screen.slot.Slot slot) {
        MinecraftClient client = MinecraftClient.getInstance();
        InventoryManager module = ModuleManager.INSTANCE.getModule(InventoryManager.class);
        if (module == null || !module.isEnabled() || client.player == null) {
            return;
        }
        if (!(slot.inventory instanceof net.minecraft.entity.player.PlayerInventory)) {
            return;
        }
        int invIndex = slot.getIndex();
        if (invIndex < 0 || invIndex > 40) {
            return;
        }
        InventoryPresetManager$Preset preset = getActivePreset();
        if (preset == null) {
            return;
        }
        InventoryPresetManager$SavedStack desired = getDesired(preset, invIndex);
        if (desired == null || desired.isEmpty()) {
            return;
        }
        ItemStack current = slot.getStack();
        int status = getSlotStatus(current, desired);
        if (status == 0) {
            return;
        }
        // For same item but insufficient count, keep real item visible but show required count
        if (sameIdentity(current, desired)) {
            String countText = String.valueOf(desired.count());
            int tw = client.textRenderer.getWidth(countText);
            context.drawText(client.textRenderer, countText, slot.x + 19 - 2 - tw, slot.y + 6 + 3, 0xFFFFFFFF, true);
            return;
        }

        ItemStack ghost = desired.toItemStack();
        if (ghost.isEmpty()) {
            ItemSignature sig = desired.signature();
            if (sig != null && sig.getBaseItem() != null) {
                ghost = new ItemStack(sig.getBaseItem());
            }
        }
        if (ghost.isEmpty()) {
            return;
        }
        context.drawItem(ghost, slot.x, slot.y);
        String countText = String.valueOf(desired.count());
        int tw = client.textRenderer.getWidth(countText);
        context.drawText(client.textRenderer, countText, slot.x + 19 - 2 - tw, slot.y + 6 + 3, 0xFFFFFFFF, true);
        RenderUtil.drawRoundedRect(context, slot.x, slot.y, 16.0F, 16.0F, 2.5F, new Color(255, 255, 255, 35).getRGB());
    }

    public static void trackHoveredSlot(net.minecraft.screen.slot.Slot slot, int mouseX, int mouseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        InventoryManager module = ModuleManager.INSTANCE.getModule(InventoryManager.class);
        if (module == null || !module.isEnabled() || client.player == null) {
            return;
        }
        if (slot == null || !(slot.inventory instanceof net.minecraft.entity.player.PlayerInventory)) {
            return;
        }
        int invIndex = slot.getIndex();
        if (invIndex < 0 || invIndex > 40) {
            return;
        }
        if (mouseX < slot.x || mouseX >= slot.x + 16 || mouseY < slot.y || mouseY >= slot.y + 16) {
            return;
        }
        InventoryPresetManager$Preset preset = getActivePreset();
        if (preset == null) {
            return;
        }
        InventoryPresetManager$SavedStack desired = getDesired(preset, invIndex);
        if (desired == null || desired.isEmpty()) {
            return;
        }
        ItemStack current = slot.getStack();
        if (getSlotStatus(current, desired) == 0) {
            return;
        }
        hoveredDesired = desired;
        hoveredMouseX = mouseX;
        hoveredMouseY = mouseY;
    }

    public static void renderFocusedSlotTooltip(DrawContext context, net.minecraft.screen.slot.Slot focusedSlot, int mouseX, int mouseY) {
        MinecraftClient client = MinecraftClient.getInstance();
        InventoryManager module = ModuleManager.INSTANCE.getModule(InventoryManager.class);
        if (module == null || !module.isEnabled() || client.player == null || focusedSlot == null) {
            return;
        }
        if (!(focusedSlot.inventory instanceof net.minecraft.entity.player.PlayerInventory)) {
            return;
        }
        int invIndex = focusedSlot.getIndex();
        if (invIndex < 0 || invIndex > 40) {
            return;
        }
        InventoryPresetManager$Preset preset = getActivePreset();
        if (preset == null) {
            return;
        }
        InventoryPresetManager$SavedStack desired = getDesired(preset, invIndex);
        if (desired == null || desired.isEmpty()) {
            return;
        }
        ItemStack current = focusedSlot.getStack();
        if (getSlotStatus(current, desired) == 0) {
            return;
        }

        ItemStack ghost = desired.toItemStack();
        if (ghost.isEmpty()) {
            return;
        }
        String name = ghost.getName().getString();
        int count = Math.max(1, desired.count());
        java.util.List<net.minecraft.text.Text> lines = java.util.List.of(
            net.minecraft.text.Text.literal("Нужно: " + name),
            net.minecraft.text.Text.literal("Количество: " + count).formatted(net.minecraft.util.Formatting.GRAY)
        );
        context.drawTooltip(client.textRenderer, lines, mouseX, mouseY);
    }

    static int getSlotStatus(ItemStack current, InventoryPresetManager$SavedStack desired) {
        if (desired == null || desired.isEmpty()) {
            return 0;
        }
        if (current == null || current.isEmpty()) {
            return 2; // red - empty/missing required item
        }
        if (!sameIdentity(current, desired)) {
            return 1; // yellow - wrong place / wrong custom item
        }
        if (current.getCount() < desired.count()) {
            return 1; // yellow - not enough
        }
        return 0;
    }

    static InventoryPresetManager$SavedStack getDesired(InventoryPresetManager$Preset preset, int invIndex) {
        if (invIndex >= 0 && invIndex < 36) {
            return preset.main()[invIndex];
        }
        if (invIndex >= 36 && invIndex < 40) {
            return preset.armor()[invIndex - 36];
        }
        if (invIndex == 40) {
            return preset.offhand();
        }
        return null;
    }

    static boolean sameIdentity(ItemStack stack, InventoryPresetManager$SavedStack desired) {
        return com.example.seraphimvisuals.inventory.ItemMatcher.sameIdentity(stack, desired);
    }

    static boolean sameItemId(ItemStack stack, InventoryPresetManager$SavedStack desired) {
        return sameIdentity(stack, desired);
    }

    static List<InventoryPresetManager$MissingEntry> getCachedMissingEntries(InventoryPresetManager$Preset preset) {
        MinecraftClient client = MinecraftClient.getInstance();
        long tick = client.world != null ? client.world.getTime() : -1L;
        if (tick == lastMissingCacheTick) {
            return cachedMissingEntries;
        }
        lastMissingCacheTick = tick;
        if (preset == null) {
            cachedMissingEntries = java.util.Collections.emptyList();
            missingItemIds = java.util.Collections.emptySet();
            return cachedMissingEntries;
        }
        cachedMissingEntries = InventoryPresetManager.INSTANCE.getMissingEntries(preset);
        java.util.HashSet<String> ids = new java.util.HashSet<>();
        for (InventoryPresetManager$MissingEntry entry : cachedMissingEntries) {
            if (entry.missingCount() > 0) {
                ids.add(entry.stack().itemId());
            }
        }
        missingItemIds = ids;
        return cachedMissingEntries;
    }

    static void ensureMissingCache(InventoryPresetManager$Preset preset) {
        getCachedMissingEntries(preset);
    }

    private static void drawTinyStack(DrawContext context, InventoryPresetManager$SavedStack saved, int x, int y) {
        RenderUtil.drawRoundedRect(context, x - 1, y - 1, 18.0F, 18.0F, 3.0F, new Color(255, 255, 255, 18).getRGB());
        if (saved == null || saved.isEmpty()) {
            return;
        }
        ItemStack stack = saved.toItemStack();
        if (stack.isEmpty()) {
            ItemSignature sig = saved.signature();
            if (sig != null && sig.getBaseItem() != null) {
                stack = new ItemStack(sig.getBaseItem());
            }
        }
        if (!stack.isEmpty()) {
            context.drawItem(stack, x, y);
        }
    }
}
