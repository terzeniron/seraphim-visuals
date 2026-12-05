package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.module.Category;
import com.example.seraphimvisuals.module.Module;
import com.example.seraphimvisuals.util.integration.DiscordRPC;

public class DiscordRCP extends Module {
    public DiscordRCP() {
        super("DiscordRPC", "Показывает статус игры в Discord (версия, сервер, кнопки)", Category.MISC);
    }

    @Override
    public void onEnable() {
        DiscordRPC.start();
    }

    @Override
    public void onDisable() {
        DiscordRPC.shutdown();
    }
}
