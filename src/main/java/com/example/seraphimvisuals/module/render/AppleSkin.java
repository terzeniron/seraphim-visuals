package com.example.seraphimvisuals.module.render;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.BooleanSetting;
import com.example.seraphimvisuals.setting.NumberSetting;

public class AppleSkin extends Module {
    public static final BooleanSetting showFoodValuesOverlay = new BooleanSetting("Оверлей еды", true);
    public static final BooleanSetting showSaturationOverlay = new BooleanSetting("Насыщение", true);
    public static final BooleanSetting showHealthOverlay = new BooleanSetting("Восст. HP", true);
    public static final BooleanSetting showExhaustionUnderlay = new BooleanSetting("Истощение", true);
    public static final BooleanSetting showFoodValuesTooltip = new BooleanSetting("Тултип еды", true);
    public static final BooleanSetting alwaysShowTooltip = new BooleanSetting("Тултип всегда", false, showFoodValuesTooltip::getValue);
    public static final BooleanSetting showOffhand = new BooleanSetting("Оффхенд", true);
    public static final BooleanSetting vanillaAnimations = new BooleanSetting("Ванильная анимация", true);
    public static final NumberSetting flashAlpha = new NumberSetting("Альфа мигания", 0.65, 0.0, 1.0, 0.05);

    public AppleSkin() {
        super("AppleSkin", "Показывает насыщение, истощение и восстановление еды/HP", Category.VISUALS);
        this.addSettings(
            showFoodValuesOverlay,
            showSaturationOverlay,
            showHealthOverlay,
            showExhaustionUnderlay,
            showFoodValuesTooltip,
            alwaysShowTooltip,
            showOffhand,
            vanillaAnimations,
            flashAlpha
        );
    }
}
