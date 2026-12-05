package com.example.seraphimvisuals;

import com.example.seraphimvisuals.util.ClientProfile;
import com.example.seraphimvisuals.util.chat.ChatHubClient;
import com.example.seraphimvisuals.util.sound.CustomSoundUtil;
import com.example.seraphimvisuals.util.sound.SoundUtil;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SeraphimVisuals implements ModInitializer {
    public static final String MOD_ID = "seraphimvisuals";
    public static final Logger LOGGER = LoggerFactory.getLogger("seraphimvisuals");

    public void onInitialize() {
        SoundUtil.init();
        CustomSoundUtil.init();
        LOGGER.info("Seraphim initialized!");
        this.prefetchAvatar();
    }

    private void prefetchAvatar() {
        Thread thread = new Thread(() -> {
            for (int i = 0; i < 20; i++) {
                try {
                    Thread.sleep(3000L);
                } catch (InterruptedException var2) {
                    return;
                }

                String url = ClientProfile.getAvatarUrl();
                if (url != null && !url.isBlank()) {
                    ChatHubClient.INSTANCE.loadAvatar(url);
                    return;
                }
            }
        }, "seraphim-avatar-prefetch");
        thread.setDaemon(true);
        thread.start();
    }
}
