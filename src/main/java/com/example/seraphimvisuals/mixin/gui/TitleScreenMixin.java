package com.example.seraphimvisuals.mixin.gui;

import com.example.seraphimvisuals.client.gui.SeraphimMainMenuScreen;
import com.example.seraphimvisuals.module.render.MainMenu;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Inject(method = "init", at = @At("RETURN"), require = 0)
    private void seraphim$openCustomMainMenu(CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        TitleScreenMixin self = this;
        client.execute(() -> {
            if (client.currentScreen == (Object)self && MainMenu.shouldUseSeraphimMenu()) {
                client.setScreen(new SeraphimMainMenuScreen());
            }
        });
    }
}
