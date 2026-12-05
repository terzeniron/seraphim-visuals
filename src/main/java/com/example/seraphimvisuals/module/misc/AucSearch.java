package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.inventory.AuctionQueryBuilder;
import com.example.seraphimvisuals.inventory.InventoryPresetManager$SavedStack;
import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.BindSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Formatting;

public class AucSearch extends Module {
    private final BindSetting searchBind = new BindSetting("Кнопка поиска", -1);
    private boolean searchBindPressed;

    public AucSearch() {
        super("AucSearch", "Поиск предмета на аукционе", Category.MISC);
        this.addSettings(this.searchBind);
    }

    @Override
    public void onDisable() {
        this.searchBindPressed = false;
    }

    @Override
    public void onTick() {
        if (this.mc.player != null && this.mc.world != null && this.mc.getNetworkHandler() != null) {
            int key = this.searchBind.getValue();
            if (key != -1 && this.mc.currentScreen == null) {
                boolean pressed = BindSetting.isPressed(this.mc.getWindow().getHandle(), key);
                if (pressed && !this.searchBindPressed) {
                    this.searchHeldItem();
                }

                this.searchBindPressed = pressed;
            } else {
                this.searchBindPressed = false;
            }
        } else {
            this.searchBindPressed = false;
        }
    }

    private void searchHeldItem() {
        ItemStack stack = this.mc.player.getMainHandStack();
        if (!stack.isEmpty()) {
            String query = getSearchQuery(stack);
            if (!query.isEmpty()) {
                this.mc.player.networkHandler.sendChatCommand("ah search " + query);
            }
        }
    }

    public static boolean searchStack(MinecraftClient client, ItemStack stack) {
        if (client == null || client.player == null || client.player.networkHandler == null || stack == null || stack.isEmpty()) {
            return false;
        }
        String query = getSearchQuery(stack);
        if (query.isEmpty()) {
            return false;
        }
        client.player.networkHandler.sendChatCommand("ah search " + query);
        return true;
    }

    public static boolean searchSavedStack(MinecraftClient client, InventoryPresetManager$SavedStack saved) {
        if (client == null || client.player == null || client.player.networkHandler == null || saved == null || saved.isEmpty()) {
            return false;
        }
        String query = getSavedStackQuery(saved);
        if (query.isEmpty()) {
            return false;
        }
        client.player.networkHandler.sendChatCommand("ah search " + query);
        return true;
    }

    public static String getSearchQuery(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";
        AuctionQueryBuilder.Result result = AuctionQueryBuilder.build(stack);
        return sanitizeQuery(result.query());
    }

    public static String getSavedStackQuery(InventoryPresetManager$SavedStack saved) {
        if (saved == null || saved.isEmpty()) return "";
        String q = saved.ahSearchQuery();
        if (q != null && !q.isBlank()) {
            q = stripEdgeDecorTokens(q);
            String sanitized = sanitizeQuery(q);
            if (!sanitized.isBlank()) return sanitized;
        }
        return getSearchQuery(saved.toItemStack());
    }

    static String stripEdgeDecorTokens(String raw) {
        if (raw == null) return "";
        String s = raw.replace('\u00A0', ' ').trim();
        // Remove edge "words" made of 2+ identical chars (xxx, |||, iii, ххх, etc.)
        s = s.replaceAll("^(?:(.)\\1+\\s+)+", "").replaceAll("(?:\\s+(.)\\1+)+$", "").trim();
        s = s.replaceAll("\\s+", " ").trim();
        return s;
    }

    public static String sanitizeQuery(String raw) {
        String stripped = Formatting.strip(raw);
        if (stripped == null) {
            stripped = raw == null ? "" : raw;
        }

        StringBuilder builder = new StringBuilder(stripped.length());
        boolean pendingSpace = false;
        int i = 0;

        while (i < stripped.length()) {
            int codePoint = stripped.codePointAt(i);
            i += Character.charCount(codePoint);
            if (Character.isLetterOrDigit(codePoint)) {
                if (pendingSpace && !builder.isEmpty()) {
                    builder.append(' ');
                }

                builder.appendCodePoint(codePoint);
                pendingSpace = false;
            } else if (Character.isWhitespace(codePoint)) {
                pendingSpace = builder.length() > 0;
            }
        }

        return AuctionQueryBuilder.stripPotionLevels(builder.toString().trim());
    }
}
