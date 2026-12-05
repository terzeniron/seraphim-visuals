package com.example.seraphimvisuals.mixin.accessor;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(HandledScreen.class)
public interface HandledScreenAccessor {
    @Accessor("x")
    int seraphimvisuals$getGuiLeft();

    @Accessor("y")
    int seraphimvisuals$getGuiTop();
}
