package com.example.seraphimvisuals.mixin.entity;

import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.module.misc.FakePlayer;
import com.example.seraphimvisuals.module.render.GlowOptimization;
import com.example.seraphimvisuals.module.render.NoRender;
import com.example.seraphimvisuals.module.render.Particles;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    private static Entity seraphimvisuals$getActiveFakePlayerEntity() {
        FakePlayer mod = ModuleManager.INSTANCE.getModule(FakePlayer.class);
        return mod != null && mod.isEnabled() ? mod.getFakePlayer() : null;
    }

    @Inject(method = "collidesWith", at = @At("HEAD"), cancellable = true, require = 0)
    private void seraphimvisuals$fakePlayerNoCollideBox(Entity other, CallbackInfoReturnable<Boolean> cir) {
        if (other != null) {
            Entity fake = seraphimvisuals$getActiveFakePlayerEntity();
            if (fake != null) {
                Entity self = (Entity)(Object)this;
                if (self == fake || other == fake) {
                    cir.setReturnValue(false);
                }
            }
        }
    }

    @Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true, require = 0)
    private void seraphimvisuals$fakePlayerNoPush(Entity other, CallbackInfo ci) {
        if (other != null) {
            Entity fake = seraphimvisuals$getActiveFakePlayerEntity();
            if (fake != null) {
                Entity self = (Entity)(Object)this;
                if (self == fake || other == fake) {
                    ci.cancel();
                }
            }
        }
    }

    @Inject(method = "handleStatus", at = @At("HEAD"), require = 0)
    private void onHandleStatus(byte status, CallbackInfo ci) {
        if (status == 35) {
            Particles particles = ModuleManager.INSTANCE.getModule(Particles.class);
            if (particles != null && particles.isEnabled()) {
                particles.spawnTotemParticles((Entity)(Object)this);
            }

            if (NoRender.isActive(NoRender.totemAnimation)) {
                return;
            }
        }
    }

    @Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true, require = 0)
    private void seraphimvisuals$glowOptimizationColor(CallbackInfoReturnable<Integer> cir) {
        GlowOptimization glowOptimization = ModuleManager.INSTANCE.getModule(GlowOptimization.class);
        if (glowOptimization != null && glowOptimization.isEnabled()) {
            Entity self = (Entity) (Object) this;
            if (self.isGlowing()) {
                cir.setReturnValue(0xFFFFFF);
            }
        }
    }
}
