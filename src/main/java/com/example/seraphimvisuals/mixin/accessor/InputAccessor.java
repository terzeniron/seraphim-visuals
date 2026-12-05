package com.example.seraphimvisuals.mixin.accessor;

import net.minecraft.client.input.Input;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Input.class)
public interface InputAccessor {
    @Accessor("playerInput")
    void seraphimvisuals$setPlayerInput(PlayerInput var1);

    @Accessor("movementVector")
    void seraphimvisuals$setMovementVector(Vec2f var1);
}
