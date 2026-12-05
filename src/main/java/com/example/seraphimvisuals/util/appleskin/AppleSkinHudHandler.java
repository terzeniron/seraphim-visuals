package com.example.seraphimvisuals.util.appleskin;

import com.example.seraphimvisuals.compat.Gui;
import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.module.render.AppleSkin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.rule.GameRules;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.Random;
import java.util.Vector;

public final class AppleSkinHudHandler {
    private static final Identifier MOD_ICONS = Identifier.of("appleskin", "textures/icons.png");

    private static final Identifier FOOD_EMPTY_HUNGER = Identifier.of("minecraft", "hud/food_empty_hunger");
    private static final Identifier FOOD_HALF_HUNGER = Identifier.of("minecraft", "hud/food_half_hunger");
    private static final Identifier FOOD_FULL_HUNGER = Identifier.of("minecraft", "hud/food_full_hunger");
    private static final Identifier FOOD_EMPTY = Identifier.of("minecraft", "hud/food_empty");
    private static final Identifier FOOD_HALF = Identifier.of("minecraft", "hud/food_half");
    private static final Identifier FOOD_FULL = Identifier.of("minecraft", "hud/food_full");

    private static final Identifier HEART_CONTAINER = Identifier.of("minecraft", "hud/heart/container");
    private static final Identifier HEART_HARDCORE_CONTAINER = Identifier.of("minecraft", "hud/heart/container_hardcore");
    private static final Identifier HEART_FULL = Identifier.of("minecraft", "hud/heart/full");
    private static final Identifier HEART_HARDCORE_FULL = Identifier.of("minecraft", "hud/heart/hardcore_full");
    private static final Identifier HEART_HALF = Identifier.of("minecraft", "hud/heart/half");
    private static final Identifier HEART_HARDCORE_HALF = Identifier.of("minecraft", "hud/heart/hardcore_half");

    private static float unclampedFlashAlpha = 0f;
    private static float flashAlpha = 0f;
    private static byte alphaDir = 1;
    private static int lastGuiTick = -1;
    private static final Vector<IntPoint> foodBarOffsets = new Vector<>();
    private static final Vector<IntPoint> healthBarOffsets = new Vector<>();
    private static final Random random = new Random();
    private static QueriedFoodResult cachedFood;
    private static int cachedFoodTick = -1;
    private static int lastOffsetGuiTick = -1;
    private static Field exhaustionField;
    private static boolean exhaustionFieldSearched;

    private AppleSkinHudHandler() {
    }

    public static void onRenderFoodUnderlay(DrawContext context, PlayerEntity player, int top, int right) {
        AppleSkin mod = getModule();
        if (mod == null || !mod.isEnabled() || player == null) return;
        if (player.getVehicle() instanceof LivingEntity) return;
        if (AppleSkin.showExhaustionUnderlay.getValue()) {
            drawExhaustionOverlay(context, player, right, top);
        }
    }

    public static void onRenderFoodOverlay(DrawContext context, PlayerEntity player, int top, int right) {
        AppleSkin mod = getModule();
        if (mod == null || !mod.isEnabled() || player == null) return;
        if (player.getVehicle() instanceof LivingEntity) return;
        int guiTicks = getGuiTicks();
        tickFlash(guiTicks);

        QueriedFoodResult result = queryHeld(player, guiTicks);
        if (AppleSkin.showSaturationOverlay.getValue()) {
            drawSaturationOverlay(context, player, right, top, result, guiTicks);
        }
        if (AppleSkin.showFoodValuesOverlay.getValue() && result != null) {
            drawHungerOverlay(context, player, result.modifiedFood, right, top, guiTicks);
        }
    }

    public static void onRenderHealth(DrawContext context, PlayerEntity player, int x, int y, int lines, int regeneratingHeartIndex, float maxHealth, int lastHealth, int health, int absorption, boolean blinking) {
        AppleSkin mod = getModule();
        if (mod == null || !mod.isEnabled() || player == null) return;
        if (!AppleSkin.showHealthOverlay.getValue()) return;
        if (player.getVehicle() instanceof LivingEntity) return;
        if (!shouldShowEstimatedHealth(player)) {
            resetFlash();
            return;
        }

        int guiTicks = getGuiTicks();
        tickFlash(guiTicks);
        QueriedFoodResult result = queryHeld(player, guiTicks);
        if (result == null) {
            resetFlash();
            return;
        }

        float foodHealthIncrement = getEstimatedHealthIncrement(player, result.modifiedFood);
        float currentHealth = player.getHealth();
        float modifiedHealth = Math.min(currentHealth + foodHealthIncrement, player.getMaxHealth());
        if (currentHealth < modifiedHealth) {
            drawHealthOverlay(context, player, currentHealth, modifiedHealth, x, y, guiTicks);
        }
    }

    private static AppleSkin getModule() {
        return ModuleManager.INSTANCE != null ? ModuleManager.INSTANCE.getModule(AppleSkin.class) : null;
    }

    private static int getGuiTicks() {
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.inGameHud != null ? mc.inGameHud.getTicks() : 0;
    }

    private static void tickFlash(int guiTicks) {
        if (guiTicks == lastGuiTick) return;
        lastGuiTick = guiTicks;
        unclampedFlashAlpha += alphaDir * 0.125f;
        if (unclampedFlashAlpha >= 1.5f) alphaDir = -1;
        else if (unclampedFlashAlpha <= -0.5f) alphaDir = 1;
        float max = AppleSkin.flashAlpha.getFloatValue();
        flashAlpha = Math.max(0F, Math.min(1F, unclampedFlashAlpha)) * Math.max(0F, Math.min(1F, max));
    }

    public static void resetFlash() {
        unclampedFlashAlpha = flashAlpha = 0f;
        alphaDir = 1;
    }

    private static QueriedFoodResult queryHeld(PlayerEntity player, int guiTicks) {
        if (guiTicks == cachedFoodTick) return cachedFood;
        cachedFoodTick = guiTicks;
        ItemStack held = player.getMainHandStack();
        QueriedFoodResult res = query(held, player);
        boolean canConsume = res != null && canConsume(player, res.modifiedFood);
        if (AppleSkin.showOffhand.getValue() && !canConsume) {
            held = player.getOffHandStack();
            res = query(held, player);
            canConsume = res != null && canConsume(player, res.modifiedFood);
        }
        cachedFood = canConsume ? res : null;
        return cachedFood;
    }

    private static boolean isFood(ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.contains(DataComponentTypes.FOOD);
    }

    private static boolean canConsume(PlayerEntity player, FoodComponent food) {
        if (food == null) return false;
        return player.canConsume(food.canAlwaysEat());
    }

    private static QueriedFoodResult query(ItemStack stack, PlayerEntity player) {
        if (!isFood(stack)) return null;
        FoodComponent food = stack.get(DataComponentTypes.FOOD);
        if (food == null) return null;
        return new QueriedFoodResult(stack, food, food);
    }

    private static boolean shouldShowEstimatedHealth(PlayerEntity player) {
        World world = MinecraftClient.getInstance().world;
        if (world == null) return false;
        if (world.getDifficulty() == Difficulty.PEACEFUL) return false;
        HungerManager stats = player.getHungerManager();
        if (stats.getFoodLevel() >= 18) return false;
        if (player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.POISON)) return false;
        if (player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.WITHER)) return false;
        if (player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.REGENERATION)) return false;
        return true;
    }

    private static void drawHungerOverlay(DrawContext context, PlayerEntity player, FoodComponent food, int right, int top, int guiTicks) {
        if (food == null) return;
        int hungerRestored = food.nutrition();
        if (hungerRestored <= 0) return;
        float alpha = flashAlpha;
        if (alpha <= 0.001F) return;
        HungerManager stats = player.getHungerManager();
        int foodLevel = stats.getFoodLevel();
        int modifiedFood = Math.max(0, Math.min(20, foodLevel + hungerRestored));
        int startFoodBars = Math.max(0, foodLevel / 2);
        int endFoodBars = (int) Math.ceil(modifiedFood / 2.0F);
        int iconSize = 9;
        boolean rotten = player.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.HUNGER);
        Vector<IntPoint> offsets = foodBarOffsets(guiTicks, player);
        for (int i = startFoodBars; i < endFoodBars; ++i) {
            IntPoint offset = i < offsets.size() ? offsets.get(i) : new IntPoint();
            if (offset == null) continue;
            int x = right + offset.x;
            int y = top + offset.y;
            Identifier background = getFoodTexture(rotten, FoodType.EMPTY);
            drawSprite(context, background, x, y, iconSize, alpha * 0.25F);
            boolean half = i * 2 + 1 == modifiedFood;
            Identifier icon = getFoodTexture(rotten, half ? FoodType.HALF : FoodType.FULL);
            drawSprite(context, icon, x, y, iconSize, alpha);
        }
    }

    private static void drawSprite(DrawContext context, Identifier sprite, int x, int y, int size, float alpha) {
        context.drawGuiTexture(RenderPipelines.GUI_TEXTURED, sprite, x, y, size, size, Math.max(0F, Math.min(1F, alpha)));
    }

    private static void drawSaturationOverlay(DrawContext context, PlayerEntity player, int right, int top, QueriedFoodResult result, int guiTicks) {
        HungerManager stats = player.getHungerManager();
        float saturationLevel = stats.getSaturationLevel();
        drawSaturationOverlay(context, player, 0f, saturationLevel, right, top, guiTicks);
        if (result == null) return;
        FoodComponent food = result.modifiedFood;
        int foodHunger = food.nutrition();
        float foodSaturationIncrement = food.saturation();
        int newFoodValue = stats.getFoodLevel() + foodHunger;
        float newSaturationValue = saturationLevel + foodSaturationIncrement;
        float saturationGained = newSaturationValue > newFoodValue ? newFoodValue - saturationLevel : foodSaturationIncrement;
        if (saturationGained > 0.01f) {
            drawSaturationOverlay(context, player, saturationGained, saturationLevel, right, top, guiTicks);
        }
    }

    private static void drawSaturationOverlay(DrawContext context, PlayerEntity player, float saturationGained, float saturationLevel, int right, int top, int guiTicks) {
        if (saturationLevel + saturationGained < 0) return;
        float modifiedSaturation = Math.max(0, Math.min(saturationLevel + saturationGained, 20));
        int startBar = saturationGained != 0 ? (int) Math.max(saturationLevel / 2.0F, 0) : 0;
        int endBar = (int) Math.ceil(modifiedSaturation / 2.0F);
        int iconSize = 9;
        Vector<IntPoint> offsets = foodBarOffsets(guiTicks, player);
        for (int i = startBar; i < endBar; ++i) {
            IntPoint offset = i < offsets.size() ? offsets.get(i) : new IntPoint();
            if (offset == null) continue;
            int x = right + offset.x;
            int y = top + offset.y;
            float effective = (modifiedSaturation / 2.0F) - i;
            int u;
            if (effective >= 1) u = 3 * iconSize;
            else if (effective > .5) u = 2 * iconSize;
            else if (effective > .25) u = 1 * iconSize;
            else u = 0;
            drawModIcon(context, x, y, u, 0, iconSize, iconSize, flashAlpha);
        }
    }

    private static void drawHealthOverlay(DrawContext context, PlayerEntity player, float health, float modifiedHealth, int right, int top, int guiTicks) {
        if (modifiedHealth <= health) return;
        float alpha = flashAlpha;
        if (alpha <= 0.001F) return;
        int fixedModifiedHealth = (int) Math.ceil(modifiedHealth);
        boolean hardcore = isHardcore();
        int startHealthBars = (int) Math.max(0, (Math.ceil(health) / 2.0F));
        int endHealthBars = (int) Math.max(0, Math.ceil(modifiedHealth / 2.0F));
        int iconSize = 9;
        Vector<IntPoint> offsets = healthBarOffsets(guiTicks, player);
        for (int i = startHealthBars; i < endHealthBars; ++i) {
            IntPoint offset = i < offsets.size() ? offsets.get(i) : new IntPoint();
            if (offset == null) continue;
            int x = right + offset.x;
            int y = top + offset.y;
            Identifier background = getHeartTexture(hardcore, HeartType.CONTAINER);
            drawSprite(context, background, x, y, iconSize, alpha * 0.25F);
            boolean half = i * 2 + 1 == fixedModifiedHealth;
            Identifier icon = getHeartTexture(hardcore, half ? HeartType.HALF : HeartType.FULL);
            drawSprite(context, icon, x, y, iconSize, alpha);
        }
    }

    private static boolean isHardcore() {
        World world = MinecraftClient.getInstance().world;
        return world != null && world.getLevelProperties().isHardcore();
    }

    private static void drawExhaustionOverlay(DrawContext context, PlayerEntity player, int right, int top) {
        HungerManager stats = player.getHungerManager();
        float exhaustion = getExhaustion(stats);
        float maxExhaustion = 4.0f;
        float ratio = Math.min(1, Math.max(0, exhaustion / maxExhaustion));
        int width = (int) (ratio * 81);
        int height = 9;
        if (width <= 0) return;
        drawModIcon(context, right - width, top, 81 - width, 18, width, height, 0.75F);
    }

    private static final List<String> EXHAUSTION_FIELD_NAMES = List.of(
        "exhaustion", "e", "field_7752", "comp_1244"
    );

    private static float getExhaustion(HungerManager stats) {
        try {
            if (!exhaustionFieldSearched) {
                exhaustionFieldSearched = true;
                Field fallback = null;
                for (Field f : HungerManager.class.getDeclaredFields()) {
                    if (f.getType() != float.class || Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    String name = f.getName();
                    String lower = name.toLowerCase(java.util.Locale.ROOT);
                    if (lower.contains("exhaust") || EXHAUSTION_FIELD_NAMES.contains(name)) {
                        exhaustionField = f;
                        break;
                    }
                    if (!lower.contains("saturation") && !"d".equals(name) && !"field_7753".equals(name)) {
                        fallback = f;
                    }
                }
                if (exhaustionField == null) exhaustionField = fallback;
            }
            if (exhaustionField != null) {
                return exhaustionField.getFloat(stats);
            }
        } catch (Throwable ignored) {
        }
        return 0f;
    }

    private static void drawModIcon(DrawContext context, int x, int y, int u, int v, int w, int h, float alpha) {
        int color = Gui.argb(1F, 1F, 1F, alpha);
        Gui.texNearest(context, MOD_ICONS)
            .vertex(x, y + h, (float) u / 256f, (float) (v + h) / 256f, color)
            .vertex(x + w, y + h, (float) (u + w) / 256f, (float) (v + h) / 256f, color)
            .vertex(x + w, y, (float) (u + w) / 256f, (float) v / 256f, color)
            .vertex(x, y, (float) u / 256f, (float) v / 256f, color)
            .submit(context);
    }

    private static Vector<IntPoint> healthBarOffsets(int guiTick, PlayerEntity player) {
        generateOffsets(guiTick, player);
        return healthBarOffsets;
    }

    private static Vector<IntPoint> foodBarOffsets(int guiTick, PlayerEntity player) {
        generateOffsets(guiTick, player);
        return foodBarOffsets;
    }

    private static void generateOffsets(int guiTicks, PlayerEntity player) {
        if (guiTicks == lastOffsetGuiTick) return;
        lastOffsetGuiTick = guiTicks;
        final int preferHealthBars = 10;
        final int preferFoodBars = 10;
        final float maxHealth = player.getMaxHealth();
        final float absorptionHealth = (float) Math.ceil(player.getAbsorptionAmount());
        int healthBars = (int) Math.ceil((maxHealth + absorptionHealth) / 2.0F);
        if (healthBars < 0 || healthBars > 1000) healthBars = 0;
        int healthRows = (int) Math.ceil((float) healthBars / 10.0F);
        int healthRowHeight = Math.max(10 - (healthRows - 2), 3);

        boolean shouldAnimatedFood = false;
        boolean shouldAnimatedHealth = false;
        if (AppleSkin.vanillaAnimations.getValue()) {
            HungerManager stats = player.getHungerManager();
            float saturationLevel = stats.getSaturationLevel();
            int foodLevel = stats.getFoodLevel();
            shouldAnimatedFood = saturationLevel <= 0.0F && guiTicks % (foodLevel * 3 + 1) == 0;
            shouldAnimatedHealth = Math.ceil(player.getHealth()) <= 4;
        }

        random.setSeed((long) (guiTicks * 312871L));
        foodBarOffsets.setSize(preferFoodBars);
        healthBarOffsets.setSize(healthBars);

        for (int i = healthBars - 1; i >= 0; --i) {
            int row = (int) Math.ceil((float) (i + 1) / (float) preferHealthBars) - 1;
            int x = i % preferHealthBars * 8;
            int y = -(row * healthRowHeight);
            if (shouldAnimatedHealth) y += random.nextInt(2);
            IntPoint point = healthBarOffsets.get(i);
            if (point == null) { point = new IntPoint(); healthBarOffsets.set(i, point); }
            point.x = x;
            point.y = y;
        }

        for (int i = 0; i < preferFoodBars; ++i) {
            int x = -(i * 8) - 9;
            int y = 0;
            if (shouldAnimatedFood) y += random.nextInt(3) - 1;
            IntPoint point = foodBarOffsets.get(i);
            if (point == null) { point = new IntPoint(); foodBarOffsets.set(i, point); }
            point.x = x;
            point.y = y;
        }
    }

    private static float getEstimatedHealthIncrement(PlayerEntity player, FoodComponent food) {
        if (!(player.getHealth() < player.getMaxHealth())) return 0;
        HungerManager stats = player.getHungerManager();
        int foodLevel = Math.min(stats.getFoodLevel() + food.nutrition(), 20);
        float healthIncrement = 0;
        if (foodLevel >= 18.0F) {
            float saturationLevel = Math.min(stats.getSaturationLevel() + food.saturation(), (float) foodLevel);
            float exhaustionLevel = getExhaustion(stats);
            healthIncrement = getEstimatedHealthIncrement(foodLevel, saturationLevel, exhaustionLevel);
        }
        return healthIncrement;
    }

    private static final float REGEN_EXHAUSTION_INCREMENT = 6.0F;
    private static final float MAX_EXHAUSTION = 4.0F;

    private static float getEstimatedHealthIncrement(int foodLevel, float saturationLevel, float exhaustionLevel) {
        float health = 0;
        if (!Float.isFinite(exhaustionLevel) || !Float.isFinite(saturationLevel)) return 0;
        while (foodLevel >= 18) {
            while (exhaustionLevel > MAX_EXHAUSTION) {
                exhaustionLevel -= MAX_EXHAUSTION;
                if (saturationLevel > 0) saturationLevel = Math.max(saturationLevel - 1, 0);
                else foodLevel -= 1;
            }
            if (foodLevel >= 20 && Float.compare(saturationLevel, Float.MIN_NORMAL) > 0) {
                float limitedSaturationLevel = Math.min(saturationLevel, REGEN_EXHAUSTION_INCREMENT);
                float exhaustionUntilAboveMax = Math.nextUp(MAX_EXHAUSTION) - exhaustionLevel;
                int numIterationsUntilAboveMax = Math.max(1, (int) Math.ceil(exhaustionUntilAboveMax / limitedSaturationLevel));
                health += (limitedSaturationLevel / REGEN_EXHAUSTION_INCREMENT) * numIterationsUntilAboveMax;
                exhaustionLevel += limitedSaturationLevel * numIterationsUntilAboveMax;
            } else if (foodLevel >= 18) {
                health += 1;
                exhaustionLevel += REGEN_EXHAUSTION_INCREMENT;
            }
        }
        return health;
    }

    private enum FoodType { EMPTY, HALF, FULL }
    private enum HeartType { CONTAINER, FULL, HALF }

    private static Identifier getFoodTexture(boolean rotten, FoodType type) {
        return switch (type) {
            case EMPTY -> rotten ? FOOD_EMPTY_HUNGER : FOOD_EMPTY;
            case HALF -> rotten ? FOOD_HALF_HUNGER : FOOD_HALF;
            case FULL -> rotten ? FOOD_FULL_HUNGER : FOOD_FULL;
        };
    }

    private static Identifier getHeartTexture(boolean hardcore, HeartType type) {
        return switch (type) {
            case CONTAINER -> hardcore ? HEART_HARDCORE_CONTAINER : HEART_CONTAINER;
            case FULL -> hardcore ? HEART_HARDCORE_FULL : HEART_FULL;
            case HALF -> hardcore ? HEART_HARDCORE_HALF : HEART_HALF;
        };
    }

    private static final class IntPoint {
        int x;
        int y;
    }

    private record QueriedFoodResult(ItemStack stack, FoodComponent defaultFood, FoodComponent modifiedFood) {}
}
