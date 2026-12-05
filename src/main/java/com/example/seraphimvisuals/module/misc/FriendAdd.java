package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.command.CommandManager;
import com.example.seraphimvisuals.friend.FriendManager;
import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.setting.BindSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class FriendAdd extends Module {
    private final BindSetting addKey = new BindSetting("Кнопка добавления", -1);
    private boolean wasPressed = false;

    public FriendAdd() {
        super("FriendAdd", "Добавляет игрока в друзья по кнопке", Category.MISC);
        this.addSettings(this.addKey);
    }

    @Override
    public void onDisable() {
        this.wasPressed = false;
    }

    @Override
    public void onTick() {
        if (this.mc == null || this.mc.player == null || this.mc.world == null) {
            return;
        }

        int key = this.addKey.getValue();
        if (key == -1 || this.mc.getWindow() == null) {
            this.wasPressed = false;
            return;
        }

        boolean pressed = BindSetting.isPressed(this.mc.getWindow().getHandle(), key);
        if (pressed && !this.wasPressed && !BindSetting.shouldBlockKeyInput()) {
            this.tryAddFriend();
        }
        this.wasPressed = pressed;
    }

    private void tryAddFriend() {
        HitResult hit = this.mc.crosshairTarget;
        if (!(hit instanceof EntityHitResult entityHit)) {
            CommandManager.addChatMessage("§cВы не наводитесь на игрока.");
            return;
        }

        Entity entity = entityHit.getEntity();
        if (!(entity instanceof PlayerEntity player) || player == this.mc.player) {
            CommandManager.addChatMessage("§cВы не наводитесь на игрока.");
            return;
        }

        String name = player.getName().getString();
        if (name == null || name.isBlank()) {
            return;
        }

        if (FriendManager.INSTANCE.isFriend(name)) {
            CommandManager.addChatMessage("§e" + name + " §fуже в друзьях.");
            return;
        }

        FriendManager.INSTANCE.addFriend(name);
        CommandManager.addChatMessage("§a" + name + " §fдобавлен в друзья.");
    }
}
