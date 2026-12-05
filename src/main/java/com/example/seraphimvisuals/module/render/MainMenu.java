package com.example.seraphimvisuals.module.render;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.module.ModuleManager;

public class MainMenu extends Module {
    public MainMenu() {
        super("MainMenu", "Кастомное главное меню", Category.VISUALS);
        this.setEnabledSilently(true);
    }

    public static boolean shouldUseSeraphimMenu() {
        MainMenu module = ModuleManager.INSTANCE != null ? ModuleManager.INSTANCE.getModule(MainMenu.class) : null;
        return module == null || module.isEnabled();
    }
}
