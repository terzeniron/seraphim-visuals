package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.BindSetting;

public class PlsSpec extends Module {
    private static final String MESSAGE = "!спек!";

    private final BindSetting sendBind = new BindSetting("Бинд отправки", -1);
    private boolean sendBindPressed;

    public PlsSpec() {
        super("Pls Spec!", "Отправляет !спек! в чат по бинду", Category.MISC);
        this.addSettings(this.sendBind);
        this.setEnabledSilently(true);
    }

    @Override
    public void onDisable() {
        this.sendBindPressed = false;
    }

    @Override
    public void onTick() {
        if (this.mc.player == null || this.mc.getNetworkHandler() == null
            || this.mc.world == null || BindSetting.shouldBlockKeyInput()) {
            this.sendBindPressed = false;
            return;
        }

        Integer key = this.sendBind.getValue();
        if (key == null || key == -1 || key == 0 || key == this.getKey()) {
            this.sendBindPressed = false;
            return;
        }

        boolean pressed = BindSetting.isPressed(this.mc.getWindow().getHandle(), key);
        if (pressed && !this.sendBindPressed) {
            this.sendSpec();
        }
        this.sendBindPressed = pressed;
    }

    public void sendSpec() {
        if (this.mc.player == null || this.mc.getNetworkHandler() == null || this.mc.world == null) return;
        this.mc.player.networkHandler.sendChatMessage(MESSAGE);
    }
}
