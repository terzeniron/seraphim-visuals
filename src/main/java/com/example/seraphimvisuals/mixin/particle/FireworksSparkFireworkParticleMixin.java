package com.example.seraphimvisuals.mixin.particle;

import net.minecraft.client.particle.FireworksSparkParticle.Explosion;
import net.minecraft.client.particle.FireworksSparkParticle.FireworkParticle;
import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FireworkParticle.class)
public class FireworksSparkFireworkParticleMixin {
    @WrapOperation(method = "addExplosionParticle", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/FireworksSparkParticle$Explosion;setTrail(Z)V"))
    private void seraphimvisuals$nullSafeSetTrail(Explosion explosion, boolean trail, Operation<Void> original) {
        if (explosion != null) {
            original.call(explosion, trail);
        }
    }

    @WrapOperation(method = "addExplosionParticle", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/FireworksSparkParticle$Explosion;setFlicker(Z)V"))
    private void seraphimvisuals$nullSafeSetFlicker(Explosion explosion, boolean flicker, Operation<Void> original) {
        if (explosion != null) {
            original.call(explosion, flicker);
        }
    }
}
