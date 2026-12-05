package com.example.seraphimvisuals.module.player;

import com.example.seraphimvisuals.mixin.accessor.KeyBindingAccessor;
import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.BindSetting;
import com.example.seraphimvisuals.setting.BooleanSetting;
import com.example.seraphimvisuals.setting.ModeSetting;
import com.example.seraphimvisuals.setting.NumberSetting;
import java.util.Random;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

public class ElytraSwap extends Module {
    private enum Phase {
        IDLE,     // 0 - ожидание бинда
        OPEN,     // 1 - сброс ввода и открытие инвентаря
        REACTION, // 2-3 - пауза "реакции"
        TAKE,     // 4 - берём предмет из инвентаря
        EQUIP,    // 5 - кладём в слот нагрудника (6)
        RETURN,   // 6 - кладём снятый предмет обратно
        CONFIRM   // пауза перед закрытием
    }

    private final BindSetting swapKey = new BindSetting("Кнопка свапа", -1);
    private final ModeSetting method = new ModeSetting("Способ", "PICKUP", "PICKUP", "SWAP");
    private final BooleanSetting releaseMovement = new BooleanSetting("Сброс движения", true);
    private final NumberSetting reactionDelay = new NumberSetting("Задержка реакции", 2.0, 1.0, 3.0, 1.0);

    private final Random random = new Random();
    private Phase phase = Phase.IDLE;
    private int ticksInPhase;
    private int reactionTicks;
    private int targetSlot = -1;
    private int targetHandlerSlot = -1;
    private boolean openedByUs;
    private boolean movementReleased;
    private boolean wasSprinting;
    private boolean swapKeyWasDown;

    public ElytraSwap() {
        super("ElytraSwap", "Быстрый свап элитры и нагрудника", Category.PLAYER);
        this.addSettings(this.swapKey, this.method, this.releaseMovement, this.reactionDelay);
    }

    @Override
    public void onTick() {
        if (this.mc.player == null || this.mc.world == null || this.mc.interactionManager == null) {
            this.abort();
            return;
        }

        int key = this.swapKey.getValue();
        long window = this.mc.getWindow() == null ? 0L : this.mc.getWindow().getHandle();
        boolean keyDown = key != -1 && window != 0L && BindSetting.isPressed(window, key);
        boolean pressedNow = keyDown && !this.swapKeyWasDown;
        this.swapKeyWasDown = keyDown;

        if (this.phase == Phase.IDLE) {
            // Фаза 0: триггер только при закрытом интерфейсе.
            if (pressedNow && this.mc.currentScreen == null) {
                this.beginSwap();
            }

            return;
        }

        this.tickSequence();
    }

    // ----------------------------------------------------------------------
    // Фаза 0: поиск предмета.Если его нет - инвентарь даже не открывается.
    // ----------------------------------------------------------------------
    private void beginSwap() {
        ItemStack chest = this.mc.player.getInventory().getStack(38); // слот брони 38 = нагрудник
        boolean wearingElytra = chest.isOf(Items.ELYTRA);
        int slot = wearingElytra ? this.findBestChestplate() : this.findElytraSlot();
        if (slot < 0) {
            return;
        }

        int handlerSlot = this.toHandlerSlot(slot);
        if (handlerSlot < 0) {
            return;
        }

        this.targetSlot = slot;
        this.targetHandlerSlot = handlerSlot;
        this.reactionTicks = this.rollReactionTicks();
        this.enterPhase(Phase.OPEN);
    }

    private int rollReactionTicks() {
        int base = this.reactionDelay.getIntValue();
        int jitter = this.random.nextInt(3) - 1; // небольшой разброс +-1 тик
        return Math.max(1, Math.min(3, base + jitter));
    }

    // ----------------------------------------------------------------------
    // Последовательность: по одному действию за тик.
    // ----------------------------------------------------------------------
    private void tickSequence() {
        switch (this.phase) {
            case OPEN -> {
                // Фаза 1: сброс зажатия движения/спринта и легитимное открытие инвентаря.
                if (this.releaseMovement.isValue()) {
                    this.releaseMovementKeys();
                }

                this.mc.setScreen(new InventoryScreen(this.mc.player));
                this.openedByUs = true;
                this.enterPhase(Phase.REACTION);
            }
            case REACTION -> {
                // Фаза 2: выдерживаем паузу перед первым кликом.
                if (this.ticksInPhase < this.reactionTicks) {
                    this.ticksInPhase++;
                    return;
                }

                if (!this.isOurInventory() || this.mc.player.getInventory().getStack(this.targetSlot).isEmpty()) {
                    this.abort();
                    return;
                }

                if (this.method.is("SWAP")) {
                    this.clickSwap();
                    this.enterPhase(Phase.CONFIRM);
                } else {
                    // Фаза 3, PICKUP: предмет берётся на курсор.
                    this.click(this.targetHandlerSlot, 0, SlotActionType.PICKUP);
                    this.enterPhase(Phase.TAKE);
                }
            }
            case TAKE -> {
                if (!this.isOurInventory()) {
                    this.abort();
                    return;
                }

                // +1 тик: элитра/нагрудник надевается, прежний предмет остаётся на курсоре.
                this.click(6, 0, SlotActionType.PICKUP);
                this.enterPhase(Phase.EQUIP);
            }
            case EQUIP -> {
                if (!this.isOurInventory()) {
                    this.abort();
                    return;
                }

                // +1 тик: снятый предмет кладётся на место целевого слота.
                this.click(this.targetHandlerSlot, 0, SlotActionType.PICKUP);
                this.enterPhase(Phase.RETURN);
            }
            case RETURN -> {
                // Ждём подтверждения и закрываем инвентарь после завершения свапа.
                if (this.ticksInPhase < 1) {
                    this.ticksInPhase++;
                    return;
                }

                this.abort();
            }
            case CONFIRM -> {
                // Фаза 4: ждём подтверждения транзакции сервером, затем закрываем экран.
                if (this.ticksInPhase < 1) {
                    this.ticksInPhase++;
                    return;
                }

                this.abort();
            }
            case IDLE -> {
            }
        }
    }

    private void enterPhase(Phase phase) {
        this.phase = phase;
        this.ticksInPhase = 0;
    }

    private boolean isOurInventory() {
        return this.mc.currentScreen instanceof InventoryScreen;
    }

    private void click(int slot, int button, SlotActionType action) {
        this.mc.interactionManager.clickSlot(this.mc.player.playerScreenHandler.syncId, slot, button, action, this.mc.player);
    }

    private void clickSwap() {
        if (this.targetSlot >= 0 && this.targetSlot < 9) {
            // Хотбар: SWAP по слоту нагрудника с номером хотбар-слота.
            this.click(6, this.targetSlot, SlotActionType.SWAP);
        } else {
            // Основной инвентарь: Shift+ЛКМ по предмету, он сам уйдёт в броню.
            this.click(this.targetHandlerSlot, 0, SlotActionType.QUICK_MOVE);
        }
    }

    // ----------------------------------------------------------------------
    // Сброс и восстановление ввода.
    // ----------------------------------------------------------------------
    private void releaseMovementKeys() {
        this.wasSprinting = this.mc.player.isSprinting();
        for (KeyBinding binding : this.movementBindings()) {
            binding.setPressed(false);
        }

        this.mc.player.setSprinting(false);
        this.movementReleased = true;
    }

    private void restoreMovementKeys() {
        long window = this.mc.getWindow() == null ? 0L : this.mc.getWindow().getHandle();
        for (KeyBinding binding : this.movementBindings()) {
            int code = ((KeyBindingAccessor) binding).seraphimvisuals$getBoundKey().getCode();
            binding.setPressed(window != 0L && GLFW.glfwGetKey(window, code) == GLFW.GLFW_PRESS);
        }

        // Возвращаем бег: физически зажатая клавиша или прежнее состояние (режим toggle).
        if (this.mc.player != null) {
            this.mc.player.setSprinting(this.wasSprinting);
        }

        this.movementReleased = false;
    }

    private KeyBinding[] movementBindings() {
        return new KeyBinding[]{
            this.mc.options.forwardKey,
            this.mc.options.backKey,
            this.mc.options.leftKey,
            this.mc.options.rightKey,
            this.mc.options.sprintKey
        };
    }

    private void abort() {
        if (this.openedByUs && this.mc.player != null && this.mc.currentScreen instanceof InventoryScreen) {
            this.mc.player.closeHandledScreen(); // отправляет CloseHandledScreenC2SPacket
        }

        if (this.movementReleased) {
            this.restoreMovementKeys();
        }

        this.openedByUs = false;
        this.phase = Phase.IDLE;
        this.ticksInPhase = 0;
        this.targetSlot = -1;
        this.targetHandlerSlot = -1;
    }

    // ----------------------------------------------------------------------
    // Поиск предметов.
    // ----------------------------------------------------------------------
    private int findElytraSlot() {
        return this.findItemSlot(Items.ELYTRA);
    }

    private int findItemSlot(Item item) {
        for (int i = 0; i < 36; i++) {
            if (this.mc.player.getInventory().getStack(i).isOf(item)) {
                return i;
            }
        }

        return -1;
    }

    private int findBestChestplate() {
        int bestSlot = -1;
        int bestScore = Integer.MIN_VALUE;

        for (int i = 0; i < 36; i++) {
            ItemStack stack = this.mc.player.getInventory().getStack(i);
            if (stack.isEmpty() || !this.isChestplate(stack)) {
                continue;
            }

            int score = this.chestplateScore(stack);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = i;
            }
        }

        return bestSlot;
    }

    private boolean isChestplate(ItemStack stack) {
        EquippableComponent equippable = stack.get(DataComponentTypes.EQUIPPABLE);
        if (equippable != null && equippable.slot() == EquipmentSlot.CHEST) {
            return true;
        }

        return stack.isOf(Items.NETHERITE_CHESTPLATE)
            || stack.isOf(Items.DIAMOND_CHESTPLATE)
            || stack.isOf(Items.IRON_CHESTPLATE)
            || stack.isOf(Items.GOLDEN_CHESTPLATE)
            || stack.isOf(Items.CHAINMAIL_CHESTPLATE)
            || stack.isOf(Items.LEATHER_CHESTPLATE);
    }

    // Приоритет: защитные чары > материал > остаточная прочность.
    private int chestplateScore(ItemStack stack) {
        int protection = 0;
        ItemEnchantmentsComponent enchantments = stack.getEnchantments();
        if (enchantments != null) {
            for (RegistryEntry<Enchantment> enchantment : enchantments.getEnchantments()) {
                int level = enchantments.getLevel(enchantment);
                if (enchantment.matchesKey(Enchantments.PROTECTION)) {
                    protection += level * 4;
                } else if (enchantment.matchesKey(Enchantments.BLAST_PROTECTION)
                    || enchantment.matchesKey(Enchantments.PROJECTILE_PROTECTION)) {
                    protection += level * 3;
                } else if (enchantment.matchesKey(Enchantments.FIRE_PROTECTION)) {
                    protection += level * 2;
                }
            }
        }

        int material;
        if (stack.isOf(Items.NETHERITE_CHESTPLATE)) {
            material = 5;
        } else if (stack.isOf(Items.DIAMOND_CHESTPLATE)) {
            material = 4;
        } else if (stack.isOf(Items.IRON_CHESTPLATE)) {
            material = 3;
        } else if (stack.isOf(Items.CHAINMAIL_CHESTPLATE)) {
            material = 2;
        } else if (stack.isOf(Items.GOLDEN_CHESTPLATE)) {
            material = 1;
        } else {
            material = 0;
        }

        int durability = 100;
        if (stack.isDamageable() && stack.getMaxDamage() > 0) {
            durability = (int)Math.round(100.0 * (stack.getMaxDamage() - stack.getDamage()) / stack.getMaxDamage());
        }

        return protection * 1000 + material * 100 + durability;
    }

    private int toHandlerSlot(int inventorySlot) {
        if (inventorySlot >= 0 && inventorySlot < 9) {
            return inventorySlot + 36; // хотбар
        }

        if (inventorySlot >= 9 && inventorySlot < 36) {
            return inventorySlot; // основной инвентарь
        }

        return -1;
    }

    @Override
    public void onDisable() {
        this.abort();
        this.swapKeyWasDown = false;
    }
}
