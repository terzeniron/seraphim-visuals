package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.BooleanSetting;
import com.example.seraphimvisuals.util.render.RenderUtil;
import java.util.Locale;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class AHHelper extends Module {
    private final BooleanSetting knockbackHighlight = new BooleanSetting("Отдача на мече", true);
    private final BooleanSetting thornsHighlight = new BooleanSetting("Шипы на броне", true);
    private final BooleanSetting calculator = new BooleanSetting("Калькулятор", true);

    // Calculator state
    private static final float CALC_W = 92.0F;
    private static final float CALC_H = 126.0F;
    private static final float BTN = 20.0F;
    private static final float GAP = 2.0F;
    private static String calcDisplay = "0";
    private static String calcAccum = "";
    private static String calcOp = "";
    private static boolean calcFresh = true;

    public AHHelper() {
        super("AH Helper", "Помощник для аукциона: подсветки и калькулятор", Category.UTILITY);
        this.addSettings(this.knockbackHighlight, this.thornsHighlight, this.calculator);
    }

    private static AHHelper getInstance() {
        return com.example.seraphimvisuals.module.ModuleManager.INSTANCE.getModule(AHHelper.class);
    }

    public static void renderSlotHighlight(DrawContext context, Slot slot) {
        AHHelper module = getInstance();
        if (module == null || !module.isEnabled()) return;
        if (!(net.minecraft.client.MinecraftClient.getInstance().currentScreen instanceof HandledScreen<?>)) return;

        ItemStack stack = slot.getStack();
        if (stack == null || stack.isEmpty()) return;

        boolean highlight = false;
        if (module.knockbackHighlight.getValue() && isSword(stack) && hasKnockback(stack)) {
            highlight = true;
        }
        if (!highlight && module.thornsHighlight.getValue() && isArmor(stack) && hasThorns(stack)) {
            highlight = true;
        }

        if (highlight) {
            // Bright orange highlight
            int color = 0xAAFF8800;
            RenderUtil.drawRoundedRect(context, slot.x, slot.y, 16.0F, 16.0F, 2.0F, color);
        }
    }

    public static void renderCalculator(DrawContext context, int mouseX, int mouseY, int screenX, int screenY, int bgW) {
        AHHelper module = getInstance();
        if (module == null || !module.isEnabled() || !module.calculator.getValue()) return;
        if (!(net.minecraft.client.MinecraftClient.getInstance().currentScreen instanceof HandledScreen<?>)) return;

        float x = screenX + bgW + 6.0F;
        float y = screenY;
        // Keep on screen
        int sw = context.getScaledWindowWidth();
        if (x + CALC_W > sw - 2) x = sw - CALC_W - 2;
        if (x < 2) x = 2;

        // Background panel
        RenderUtil.drawRoundedRect(context, x, y, CALC_W, CALC_H, 4.0F, 0xCC101010);
        RenderUtil.drawRoundedRect(context, x, y, CALC_W, 18.0F, 4.0F, 0xFF1E1E1E);
        RenderUtil.drawRoundedRect(context, x, y + 14.0F, CALC_W, 4.0F, 4.0F, 0xFF1E1E1E);

        TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
        String display = calcDisplay;
        if (display.length() > 12) display = display.substring(display.length() - 12);
        int tw = tr.getWidth(display);
        context.drawText(tr, display, (int)(x + CALC_W - 6 - tw), (int)(y + 5), 0xFFFFFFFF, false);

        String[] buttons = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "C", "0", "=", "+"
        };

        float startX = x + 3.0F;
        float startY = y + 22.0F;
        for (int i = 0; i < buttons.length; i++) {
            int col = i % 4;
            int row = i / 4;
            float bx = startX + col * (BTN + GAP);
            float by = startY + row * (BTN + GAP);
            boolean hovered = mouseX >= bx && mouseX < bx + BTN && mouseY >= by && mouseY < by + BTN;
            int bg = hovered ? 0xFF3A3A3A : 0xFF2A2A2A;
            String label = buttons[i];
            if ("=".equals(label)) bg = hovered ? 0xFFFFAA33 : 0xFFFF8800;
            else if ("C".equals(label)) bg = hovered ? 0xFFAA3333 : 0xFF882222;
            else if ("/".equals(label) || "*".equals(label) || "-".equals(label) || "+".equals(label)) bg = hovered ? 0xFF505050 : 0xFF404040;
            RenderUtil.drawRoundedRect(context, bx, by, BTN, BTN, 3.0F, bg);
            int lw = tr.getWidth(label);
            context.drawText(tr, label, (int)(bx + (BTN - lw) / 2.0F), (int)(by + 6.0F), 0xFFFFFFFF, false);
        }
    }

    public static boolean mouseClicked(double mouseX, double mouseY, int button, int screenX, int screenY, int bgW) {
        AHHelper module = getInstance();
        if (module == null || !module.isEnabled() || !module.calculator.getValue()) return false;
        if (button != 0) return false;
        if (!(net.minecraft.client.MinecraftClient.getInstance().currentScreen instanceof HandledScreen<?>)) return false;

        float x = screenX + bgW + 6.0F;
        float y = screenY;
        int sw = net.minecraft.client.MinecraftClient.getInstance().getWindow().getScaledWidth();
        if (x + CALC_W > sw - 2) x = sw - CALC_W - 2;
        if (x < 2) x = 2;

        if (mouseX < x || mouseX > x + CALC_W || mouseY < y || mouseY > y + CALC_H) return false;

        String[] buttons = {
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "C", "0", "=", "+"
        };
        float startX = x + 3.0F;
        float startY = y + 22.0F;
        for (int i = 0; i < buttons.length; i++) {
            int col = i % 4;
            int row = i / 4;
            float bx = startX + col * (BTN + GAP);
            float by = startY + row * (BTN + GAP);
            if (mouseX >= bx && mouseX < bx + BTN && mouseY >= by && mouseY < by + BTN) {
                pressButton(buttons[i]);
                return true;
            }
        }
        // Click inside panel but not on a button - consume to prevent GUI weirdness
        return true;
    }

    private static void pressButton(String btn) {
        switch (btn) {
            case "C" -> {
                calcDisplay = "0";
                calcAccum = "";
                calcOp = "";
                calcFresh = true;
            }
            case "+", "-", "*", "/" -> {
                if (!calcOp.isEmpty() && !calcFresh) {
                    compute();
                }
                calcAccum = calcDisplay;
                calcOp = btn;
                calcFresh = true;
            }
            case "=" -> {
                if (!calcOp.isEmpty()) {
                    compute();
                    calcOp = "";
                    calcAccum = "";
                    calcFresh = true;
                }
            }
            default -> {
                if (calcFresh) {
                    calcDisplay = btn;
                    calcFresh = false;
                } else if (calcDisplay.length() < 14) {
                    calcDisplay = calcDisplay.equals("0") ? btn : calcDisplay + btn;
                }
            }
        }
    }

    private static void compute() {
        try {
            double a = Double.parseDouble(calcAccum);
            double b = Double.parseDouble(calcDisplay);
            double r = switch (calcOp) {
                case "+" -> a + b;
                case "-" -> a - b;
                case "*" -> a * b;
                case "/" -> b == 0 ? Double.NaN : a / b;
                default -> b;
            };
            if (Double.isNaN(r) || Double.isInfinite(r)) {
                calcDisplay = "Error";
            } else if (r == (long) r) {
                calcDisplay = Long.toString((long) r);
            } else {
                calcDisplay = String.format(Locale.ROOT, "%.6f", r).replaceAll("0+$", "").replaceAll("\\.$", "");
            }
        } catch (Exception e) {
            calcDisplay = "Error";
        }
    }

    private static boolean isSword(ItemStack stack) {
        return stack.isIn(ItemTags.SWORDS);
    }

    private static boolean isArmor(ItemStack stack) {
        return stack.isIn(ItemTags.HEAD_ARMOR) || stack.isIn(ItemTags.CHEST_ARMOR)
            || stack.isIn(ItemTags.LEG_ARMOR) || stack.isIn(ItemTags.FOOT_ARMOR);
    }

    private static boolean hasKnockback(ItemStack stack) {
        return hasEnchantment(stack, "knockback", "отдача");
    }

    private static boolean hasThorns(ItemStack stack) {
        return hasEnchantment(stack, "thorns", "шипы");
    }

    private static boolean hasEnchantment(ItemStack stack, String path, String ruName) {
        if (containsEnchantment(stack.get(DataComponentTypes.ENCHANTMENTS), path, ruName)) return true;
        return containsEnchantment(stack.get(DataComponentTypes.STORED_ENCHANTMENTS), path, ruName);
    }

    private static boolean containsEnchantment(ItemEnchantmentsComponent component, String path, String ruName) {
        if (component == null) return false;
        for (RegistryEntry<Enchantment> entry : component.getEnchantments()) {
            if (matchesEnchantment(entry, path, ruName)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesEnchantment(RegistryEntry<Enchantment> entry, String path, String ruName) {
        if (entry.getKey().isPresent()) {
            String keyPath = entry.getKey().get().getValue().getPath();
            if (keyPath != null) {
                String lowerPath = keyPath.toLowerCase(Locale.ROOT);
                if (lowerPath.equals(path) || lowerPath.contains(path)) {
                    return true;
                }
            }
        }

        String id = entry.getIdAsString();
        if (id != null) {
            String lowerId = id.toLowerCase(Locale.ROOT);
            if (lowerId.contains(path) || lowerId.contains(ruName)) {
                return true;
            }
        }

        // Fallback: check enchantment display name (actual enchantment name, not lore)
        try {
            Text desc = entry.value().description();
            if (desc != null) {
                String name = Formatting.strip(desc.getString());
                if (name == null) name = desc.getString();
                String lower = name.toLowerCase(Locale.ROOT);
                if (lower.contains(path) || lower.contains(ruName)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
            // Some custom/server enchantment entries may not resolve description safely
        }

        return false;
    }
}

