package com.example.seraphimvisuals.mixin.render;

import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.module.render.ItemHelper;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin {
    @Unique
    private final Map<ItemEntityRenderState, Item> seraphimvisuals$itemsByRenderState = new WeakHashMap<>();
    @Unique
    private boolean scalePushed = false;

    @Inject(method = "updateRenderState", at = @At("TAIL"), require = 0)
    private void onUpdateRenderState(ItemEntity entity, ItemEntityRenderState state, float tickDelta, CallbackInfo ci) {
        this.seraphimvisuals$itemsByRenderState.put(state, entity.getStack().getItem());
    }

    @Inject(method = "render", at = @At("HEAD"), require = 0)
    private void onRenderHead(ItemEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        this.scalePushed = false;
        Item renderItem = this.seraphimvisuals$itemsByRenderState.get(state);
        float scale;
        ItemHelper helper;
        if (renderItem != null
            && (helper = ModuleManager.INSTANCE.getModule(ItemHelper.class)) != null
            && helper.isEnabled()
            && (scale = helper.getScale(renderItem)) != 1.0F) {
            matrices.push();
            matrices.scale(scale, scale, scale);
            this.scalePushed = true;
        }
    }

    @Inject(method = "render", at = @At("TAIL"), require = 0)
    private void onRenderTail(ItemEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        if (this.scalePushed) {
            matrices.pop();
            this.scalePushed = false;
        }
    }
}
