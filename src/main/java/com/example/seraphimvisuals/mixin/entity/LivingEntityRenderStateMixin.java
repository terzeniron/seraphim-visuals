package com.example.seraphimvisuals.mixin.entity;

import com.example.seraphimvisuals.util.render.RenderStateExtension;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements RenderStateExtension {
    @Unique
    private boolean isLocalPlayer;
    @Unique
    private boolean hiddenByKillEffect;
    @Unique
    private float friendAlpha = 1.0F;

    @Override
    public void SeraphimVisuals$setIsLocalPlayer(boolean isLocalPlayer) {
        this.isLocalPlayer = isLocalPlayer;
    }

    @Override
    public boolean SeraphimVisuals$isLocalPlayer() {
        return this.isLocalPlayer;
    }

    @Override
    public void SeraphimVisuals$setHiddenByKillEffect(boolean hidden) {
        this.hiddenByKillEffect = hidden;
    }

    @Override
    public boolean SeraphimVisuals$isHiddenByKillEffect() {
        return this.hiddenByKillEffect;
    }

    @Override
    public void SeraphimVisuals$setFriendAlpha(float alpha) {
        this.friendAlpha = alpha;
    }

    @Override
    public float SeraphimVisuals$getFriendAlpha() {
        return this.friendAlpha;
    }
}
