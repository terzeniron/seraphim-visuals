package com.example.seraphimvisuals.module.render;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.setting.ModeSetting;

public final class Cosmetics extends Module {
    public final ModeSetting petPosition = new ModeSetting("Позиция питомца", "Пол", "Пол", "Плечо");

    public Cosmetics() {
        super("Cosmetics", "Настройки косметики (позиция питомца)", Category.VISUALS);
        this.addSettings(this.petPosition);
    }

    public static boolean petOnShoulder() {
        Cosmetics module = ModuleManager.INSTANCE == null ? null : ModuleManager.INSTANCE.getModule(Cosmetics.class);
        return module != null && module.petPosition.is("Плечо");
    }
}
