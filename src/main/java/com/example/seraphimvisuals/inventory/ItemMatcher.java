package com.example.seraphimvisuals.inventory;

import net.minecraft.item.ItemStack;

public final class ItemMatcher {
    private ItemMatcher() {}

    public static ItemSignature signatureOf(ItemStack stack) {
        return ItemSignature.fromStack(stack);
    }

    public static boolean matches(ItemStack stack, ItemSignature sig) {
        if (sig == null || sig.isEmpty() || stack == null || stack.isEmpty()) return false;
        if (stack.getItem() != sig.getBaseItem()) return false;
        return sig.equals(ItemSignature.fromStack(stack));
    }

    public static boolean matches(ItemSignature a, ItemSignature b) {
        if (a == null || b == null) return false;
        if (a.isEmpty() || b.isEmpty()) return false;
        return a.equals(b);
    }

    public static boolean sameIdentity(ItemStack stack, InventoryPresetManager$SavedStack desired) {
        if (stack == null || stack.isEmpty() || desired == null || desired.isEmpty()) return false;
        ItemSignature desiredSig = desired.signature();
        if (desiredSig != null && !desiredSig.isEmpty()) {
            return matches(stack, desiredSig);
        }
        // legacy fallback
        InventoryPresetManager$SavedStack current = InventoryPresetManager$SavedStack.from(stack);
        if (!current.itemId().equals(desired.itemId())) return false;
        String want = desired.customName() == null ? "" : desired.customName().trim();
        String has = current.customName() == null ? "" : current.customName().trim();
        return want.equals(has);
    }
}
