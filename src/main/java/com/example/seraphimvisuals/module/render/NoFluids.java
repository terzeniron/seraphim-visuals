package com.example.seraphimvisuals.module.render;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.setting.BooleanSetting;

public class NoFluids extends Module {
    public static final BooleanSetting lava = new BooleanSetting("Лава", true);
    public static final BooleanSetting water = new BooleanSetting("Вода", true);

    public NoFluids() {
        super("NoFluids", "Убирает жидкости", Category.VISUALS);
        this.addSettings(lava, water);
    }

    public static boolean isActive(BooleanSetting setting) {
        NoFluids module = ModuleManager.INSTANCE != null ? ModuleManager.INSTANCE.getModule(NoFluids.class) : null;
        return module != null && module.isEnabled() && setting.getValue();
    }
}
