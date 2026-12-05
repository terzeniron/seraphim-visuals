package com.example.seraphimvisuals.module.render;

import com.example.seraphimvisuals.setting.ColorSetting;
import java.awt.Color;
import java.util.function.Supplier;

public class JumpCircleColorSetting extends ColorSetting {
    JumpCircleColorSetting(String name, Color defaultColor, Supplier visibility) {
        super(name, defaultColor, visibility);
    }

    @Override
    public String getDisplayName() {
        return JumpCircle.mode.is("Пятиугольник") ? "Цвет 1" : super.getDisplayName();
    }
}
