package com.example.seraphimvisuals.mixin.world;

import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.module.render.Gamma;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;"), require = 0)
    private Object seraphimvisuals$forceGamma(SimpleOption<?> option, Operation<Object> original) {
        Object value = original.call(option);
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.options != null && option == mc.options.getGamma() && this.isGammaEnabled() ? 1000.0 : value;
    }

    private boolean isGammaEnabled() {
        if (ModuleManager.INSTANCE == null) {
            return false;
        }

        Gamma gamma = ModuleManager.INSTANCE.getModule(Gamma.class);
        return gamma != null && gamma.isEnabled();
    }
}
