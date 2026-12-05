package com.example.seraphimvisuals.util.appleskin;

import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.module.render.AppleSkin;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public final class AppleSkinTooltipHandler {
    private static boolean registered;

    private AppleSkinTooltipHandler() {
    }

    public static void init() {
        if (registered) return;
        registered = true;
        ItemTooltipCallback.EVENT.register(AppleSkinTooltipHandler::onTooltip);
    }

    private static void onTooltip(ItemStack stack, Item.TooltipContext context, TooltipType type, List<Text> lines) {
        try {
            AppleSkin mod = ModuleManager.INSTANCE != null ? ModuleManager.INSTANCE.getModule(AppleSkin.class) : null;
            if (mod == null || !mod.isEnabled() || !AppleSkin.showFoodValuesTooltip.getValue()) return;
            if (stack == null || stack.isEmpty() || !stack.contains(DataComponentTypes.FOOD)) return;

            MinecraftClient mc = MinecraftClient.getInstance();
            boolean shift = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);
            if (!AppleSkin.alwaysShowTooltip.getValue() && !shift) return;

            FoodComponent food = stack.get(DataComponentTypes.FOOD);
            if (food == null) return;

            int nutrition = food.nutrition();
            float saturation = food.saturation();
            lines.add(Text.literal("Голод: +" + nutrition).formatted(Formatting.GOLD));
            lines.add(Text.literal(String.format("Насыщение: +%.1f", saturation)).formatted(Formatting.YELLOW));
        } catch (Throwable ignored) {
        }
    }
}
