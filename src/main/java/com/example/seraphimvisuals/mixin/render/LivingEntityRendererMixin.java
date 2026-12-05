package com.example.seraphimvisuals.mixin.render;

import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.module.misc.Globals;
import com.example.seraphimvisuals.module.render.CustomModels;
import com.example.seraphimvisuals.module.render.FrameESP;
import com.example.seraphimvisuals.module.render.FriendChecks;
import com.example.seraphimvisuals.module.render.HitColor;
import com.example.seraphimvisuals.module.render.KillEffect;
import com.example.seraphimvisuals.module.render.NameTag;
import com.example.seraphimvisuals.module.render.NoRender;
import com.example.seraphimvisuals.util.registry.GlobalsIconText;
import com.example.seraphimvisuals.friend.FriendManager;
import com.example.seraphimvisuals.util.registry.GlobalsRegistry;
import com.example.seraphimvisuals.util.render.HitColorRenderLayers;
import com.example.seraphimvisuals.util.render.RenderStateExtension;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Shadow
    public abstract Identifier getTexture(LivingEntityRenderState var1);

    @Inject(method = "getOverlay", at = @At("HEAD"), cancellable = true, require = 0)
    private static void onGetOverlay(LivingEntityRenderState state, float whiteOverlayProgress, CallbackInfoReturnable<Integer> cir) {
        if (ModuleManager.INSTANCE != null) {
            HitColor hitColor = ModuleManager.INSTANCE.getModule(HitColor.class);
            if (hitColor != null && hitColor.isEnabled() && state.hurt) {
                cir.setReturnValue(OverlayTexture.DEFAULT_UV);
            }
        }
    }

    @Inject(method = "getMixColor", at = @At("HEAD"), cancellable = true, require = 0)
    private void onGetMixColor(LivingEntityRenderState state, CallbackInfoReturnable<Integer> cir) {
        if (ModuleManager.INSTANCE != null) {
            HitColor hitColor = ModuleManager.INSTANCE.getModule(HitColor.class);
            if (hitColor != null && hitColor.isEnabled() && state.hurt) {
                cir.setReturnValue(hitColor.getColorValue());
                return;
            }
        }
        if (state instanceof RenderStateExtension extension) {
            float alpha = extension.SeraphimVisuals$getFriendAlpha();
            if (alpha < 1.0F) {
                int a = Math.max(0, Math.min(255, (int) (alpha * 255.0F)));
                cir.setReturnValue((a << 24) | 0xFFFFFF);
            }
        }
    }

    @Inject(method = "getRenderLayer", at = @At("HEAD"), cancellable = true, require = 0)
    private void onGetRenderLayer(
        LivingEntityRenderState state, boolean showBody, boolean translucent, boolean showOutline, CallbackInfoReturnable<RenderLayer> cir
    ) {
        RenderStateExtension extension;
        if (state instanceof RenderStateExtension && (extension = (RenderStateExtension)state).SeraphimVisuals$isHiddenByKillEffect()) {
            cir.setReturnValue(null);
        } else if (CustomModels.shouldReplaceState(state)) {
            cir.setReturnValue(null);
        } else {
            HitColor hitColor;
            if (ModuleManager.INSTANCE != null
                && state.hurt
                && showBody
                && (hitColor = ModuleManager.INSTANCE.getModule(HitColor.class)) != null
                && hitColor.isEnabled()) {
                Identifier texture = this.getTexture(state);
                cir.setReturnValue(HitColor.isFullPaintMode() ? HitColorRenderLayers.full(texture) : HitColorRenderLayers.tint(texture));
                return;
            }

            if (showBody && state instanceof RenderStateExtension friendExtension) {
                float alpha = friendExtension.SeraphimVisuals$getFriendAlpha();
                if (alpha < 1.0F) {
                    cir.setReturnValue(RenderLayers.entityTranslucent(this.getTexture(state)));
                }
            }
        }
    }

    @Inject(method = "shouldRenderFeatures", at = @At("HEAD"), cancellable = true, require = 0)
    private void seraphimvisuals$hideKillEffectFeatures(LivingEntityRenderState state, CallbackInfoReturnable<Boolean> cir) {
        RenderStateExtension extension;
        if (state instanceof RenderStateExtension && (extension = (RenderStateExtension)state).SeraphimVisuals$isHiddenByKillEffect()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;D)Z", at = @At("HEAD"), cancellable = true, require = 0)
    private void onHasLabel(LivingEntity entity, double squaredDistanceToCamera, CallbackInfoReturnable<Boolean> cir) {
        if (ModuleManager.INSTANCE != null) {
            NoRender noRender = ModuleManager.INSTANCE.getModule(NoRender.class);
            if (noRender != null && noRender.isEnabled() && NoRender.nameTags.getValue()) {
                cir.setReturnValue(false);
            } else {
                MinecraftClient mc = MinecraftClient.getInstance();
                NameTag nameTag;
                if (entity == mc.player
                    && (nameTag = ModuleManager.INSTANCE.getModule(NameTag.class)) != null
                    && nameTag.isEnabled()
                    && !mc.options.getPerspective().isFirstPerson()) {
                    cir.setReturnValue(true);
                }
            }
        }
    }

    @Inject(method = "updateRenderState", at = @At("RETURN"), require = 0)
    private void onUpdateRenderState(LivingEntity entity, LivingEntityRenderState state, float tickDelta, CallbackInfo ci) {
        if (FrameESP.shouldOutline(entity)) {
            state.outlineColor = FrameESP.outlineColor(entity);
        } else if (FrameESP.manages(entity)) {
            state.outlineColor = 0;
        }

        if (entity instanceof PlayerEntity playerx
            && Globals.shouldShowIcon()
            && state.displayName != null
            && (
                playerx.getGameProfile() != null && GlobalsRegistry.isGlobalsPlayer(playerx.getGameProfile().name())
                    || playerx.getName() != null && GlobalsRegistry.isGlobalsPlayer(playerx.getName().getString())
            )) {
            state.displayName = GlobalsIconText.prefix(state.displayName);
        }

        if (state instanceof RenderStateExtension) {
            boolean isLocal = entity == MinecraftClient.getInstance().player;
            RenderStateExtension extension = (RenderStateExtension)state;
            extension.SeraphimVisuals$setIsLocalPlayer(isLocal);
            boolean hiddenByKillEffect = KillEffect.shouldHideBody(entity);
            extension.SeraphimVisuals$setHiddenByKillEffect(hiddenByKillEffect);
            if (hiddenByKillEffect) {
                state.invisible = true;
                state.invisibleToPlayer = true;
                state.outlineColor = 0;
                state.shadowRadius = 0.0F;
            }

            float friendAlpha = 1.0F;
            if (entity instanceof PlayerEntity playerEntity) {
                FriendChecks friendChecks = FriendChecks.getInstance();
                if (friendChecks != null && friendChecks.isEnabled() && friendChecks.isOpacityEnabled()
                        && FriendManager.INSTANCE.isFriend(playerEntity)) {
                    friendAlpha = friendChecks.getFriendAlpha(playerEntity);
                }
            }
            extension.SeraphimVisuals$setFriendAlpha(friendAlpha);
        }
    }
}
