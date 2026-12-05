package com.example.seraphimvisuals.module.render;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.BooleanSetting;
import com.example.seraphimvisuals.setting.ModeSetting;
import com.example.seraphimvisuals.setting.NumberSetting;
import net.minecraft.entity.player.PlayerEntity;

public class FriendChecks extends Module {
    private static FriendChecks INSTANCE;
    private final BooleanSetting opacityFriends = new BooleanSetting("Прозрачность друзей", true);
    private final ModeSetting opacityMode = new ModeSetting("Режим прозрачности", "Статик", () -> this.opacityFriends.getValue(), "Статик", "Дистанция");
    private final NumberSetting opacity = new NumberSetting("Прозрачность", 0.4, 0.01, 1.0, 0.05, () -> this.opacityFriends.getValue());
    private final NumberSetting opacityRange = new NumberSetting("Дистанция прозрачности", 8.0, 1.0, 64.0, 1.0, () -> this.opacityFriends.getValue() && this.opacityMode.is("Дистанция"));

    public FriendChecks() {
        super("FriendChecks", "Настройка прозрачности друзей", Category.VISUALS);
        this.addSettings(this.opacityFriends, this.opacityMode, this.opacity, this.opacityRange);
        INSTANCE = this;
    }

    public static FriendChecks getInstance() {
        return INSTANCE;
    }

    public boolean isFriendTransparent(PlayerEntity player) {
        if (!this.isEnabled() || !this.opacityFriends.getValue() || player == null || this.mc == null || this.mc.player == null) {
            return false;
        }
        return player != this.mc.player;
    }

    public float getFriendAlpha(PlayerEntity player) {
        float alpha = this.opacity.getFloatValue();
        if (!this.opacityMode.is("Дистанция")) {
            return alpha;
        }
        if (player == null || this.mc == null || this.mc.player == null) {
            return alpha;
        }
        double range = this.opacityRange.getValue();
        if (range <= 0.0) {
            return alpha;
        }
        double dist = Math.sqrt(this.mc.player.squaredDistanceTo(player));
        double t = Math.min(1.0, dist / range);
        return (float) (1.0 - t * (1.0 - alpha));
    }

    public double getOpacityRange() {
        return this.opacityRange.getValue();
    }

    public boolean isOpacityEnabled() {
        return this.opacityFriends.getValue();
    }
}
