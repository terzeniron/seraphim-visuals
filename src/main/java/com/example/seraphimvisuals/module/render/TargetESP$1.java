package com.example.seraphimvisuals.module.render;

import com.example.seraphimvisuals.setting.ColorSetting;
import java.awt.Color;
import java.util.function.Supplier;

public class TargetESP$1 extends ColorSetting {
    TargetESP$1(String name, Color defaultColor) {
        super(name, defaultColor);
    }

    TargetESP$1(String name, Color defaultColor, Supplier<Boolean> visibility) {
        super(name, defaultColor, visibility);
    }

    @Override
    public String getDisplayName() {
        return TargetESP.usesTwoColors() ? "Цвет 1" : "Цвет";
    }
}
