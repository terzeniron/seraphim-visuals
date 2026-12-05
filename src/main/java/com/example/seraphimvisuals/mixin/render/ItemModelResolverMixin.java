package com.example.seraphimvisuals.mixin.render;

import com.example.seraphimvisuals.module.misc.CustomSword;
import com.example.seraphimvisuals.module.misc.HWHelper;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ItemModelManager.class)
public abstract class ItemModelResolverMixin {
    @ModifyVariable(method = "updateForLivingEntity", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private ItemStack seraphimvisuals$customSwordLiving(ItemStack stack) {
        return applyVisuals(stack);
    }

    @ModifyVariable(method = "updateForNonLivingEntity", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private ItemStack seraphimvisuals$customSwordNonLiving(ItemStack stack) {
        return applyVisuals(stack);
    }

    @ModifyVariable(method = "clearAndUpdate", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private ItemStack seraphimvisuals$customSwordClearAndUpdate(ItemStack stack) {
        return applyVisuals(stack);
    }

    @ModifyVariable(method = "update", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private ItemStack seraphimvisuals$customSwordUpdate(ItemStack stack) {
        return applyVisuals(stack);
    }

    private static ItemStack applyVisuals(ItemStack stack) {
        ItemStack result = CustomSword.INSTANCE == null ? stack : CustomSword.INSTANCE.getRenderStack(stack);
        return HWHelper.INSTANCE == null ? result : HWHelper.INSTANCE.applyTalismanVisual(result);
    }
}
