package com.example.seraphimvisuals.module.render;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.NumberSetting;

public class TimeChanger extends Module {
    public static final NumberSetting time = new NumberSetting("Время", 12000.0, 0.0, 24000.0, 100.0);

    public TimeChanger() {
        super("TimeChanger", "Изменяет время суток", Category.VISUALS);
        this.addSettings(time);
    }
}
