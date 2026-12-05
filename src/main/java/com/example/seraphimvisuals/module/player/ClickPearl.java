package com.example.seraphimvisuals.module.player;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.BindSetting;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;

public class ClickPearl extends Module {
    private final BindSetting pearlKey = new BindSetting("Кнопка жемчуга", -1);

    private boolean wasPressed;
    private int stage; // 0=idle, 1=waiting before throw, 2=waiting before restore
    private int ticksLeft;
    private int prevSlot = -1;
    private int pearlSlot = -1;

    public ClickPearl() {
        super("ClickPearl", "Легитный бросок эндер-жемчуга", Category.PLAYER);
        this.addSettings(this.pearlKey);
    }

    @Override
    public void onTick() {
        if (this.mc.player == null || this.mc.interactionManager == null || this.mc.world == null) {
            this.reset();
            return;
        }

        if (this.stage != 0) {
            this.handleSequence();
            return;
        }

        int key = this.pearlKey.getValue();
        boolean pressed = key != -1
            && BindSetting.isPressed(this.mc.getWindow().getHandle(), key)
            && !BindSetting.shouldBlockKeyInput();

        if (pressed && !this.wasPressed && this.canStart()) {
            this.start();
        }

        this.wasPressed = pressed;
    }

    private boolean canStart() {
        if (this.mc.currentScreen != null) {
            return false;
        }

        int slot = this.findPearlHotbarSlot();
        if (slot == -1) {
            return false;
        }

        return !this.mc.player.getItemCooldownManager().isCoolingDown(this.mc.player.getInventory().getStack(slot));
    }

    private void start() {
        this.pearlSlot = this.findPearlHotbarSlot();
        if (this.pearlSlot == -1) {
            return;
        }

        this.prevSlot = this.mc.player.getInventory().getSelectedSlot();
        this.mc.player.getInventory().setSelectedSlot(this.pearlSlot);
        this.stage = 1;
        this.ticksLeft = ThreadLocalRandom.current().nextInt(1, 4); // 1-3 ticks
    }

    private void handleSequence() {
        if (this.mc.currentScreen != null) {
            this.restoreAndReset();
            return;
        }

        if (this.ticksLeft > 0) {
            this.ticksLeft--;
            return;
        }

        if (this.stage == 1) {
            if (!this.isPearlReady()) {
                this.restoreAndReset();
                return;
            }

            this.mc.player.getInventory().setSelectedSlot(this.pearlSlot);
            this.mc.interactionManager.interactItem(this.mc.player, Hand.MAIN_HAND);
            this.mc.player.swingHand(Hand.MAIN_HAND);
            this.stage = 2;
            this.ticksLeft = ThreadLocalRandom.current().nextInt(1, 3); // 1-2 ticks
            return;
        }

        if (this.stage == 2) {
            this.restoreAndReset();
        }
    }

    private boolean isPearlReady() {
        if (this.pearlSlot < 0 || this.pearlSlot > 8) {
            return false;
        }
        if (!this.mc.player.getInventory().getStack(this.pearlSlot).isOf(Items.ENDER_PEARL)) {
            this.pearlSlot = this.findPearlHotbarSlot();
        }
        if (this.pearlSlot == -1) {
            return false;
        }
        return !this.mc.player.getItemCooldownManager().isCoolingDown(this.mc.player.getInventory().getStack(this.pearlSlot));
    }

    private int findPearlHotbarSlot() {
        for (int i = 0; i < 9; i++) {
            if (this.mc.player.getInventory().getStack(i).isOf(Items.ENDER_PEARL)) {
                return i;
            }
        }
        return -1;
    }

    private void restoreAndReset() {
        if (this.mc.player != null && this.prevSlot >= 0 && this.prevSlot <= 8) {
            this.mc.player.getInventory().setSelectedSlot(this.prevSlot);
        }
        this.reset();
    }

    private void reset() {
        this.stage = 0;
        this.ticksLeft = 0;
        this.prevSlot = -1;
        this.pearlSlot = -1;
    }

    @Override
    public void onDisable() {
        this.wasPressed = false;
        if (this.stage != 0) {
            this.restoreAndReset();
        } else {
            this.reset();
        }
    }
}
