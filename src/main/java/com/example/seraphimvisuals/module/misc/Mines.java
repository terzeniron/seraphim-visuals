package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.client.gui.FunTimeEventsScreen;
import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import net.minecraft.client.MinecraftClient;

public class Mines extends Module {
    public Mines() {
        super("Mines", "Шахты FunTime", Category.MINES);
    }

    @Override
    public void onEnable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null) {
            mc.execute(() -> mc.setScreen(new FunTimeEventsScreen(mc.currentScreen)));
        }

        this.setEnabledSilently(false);
    }
}
