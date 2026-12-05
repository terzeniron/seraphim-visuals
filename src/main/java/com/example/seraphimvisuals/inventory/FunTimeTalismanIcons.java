package com.example.seraphimvisuals.inventory;

import com.example.seraphimvisuals.util.render.RenderUtil;
import java.util.Locale;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class FunTimeTalismanIcons {
    private static final Entry[] ENTRIES = new Entry[] {
        new Entry(Identifier.of("seraphimvisuals", "textures/talismans/crusher.png"), "crusher", "крушител"),
        new Entry(Identifier.of("seraphimvisuals", "textures/talismans/echidna.png"), "echidna", "ехидн", "эхидн", "ярост"),
        new Entry(Identifier.of("seraphimvisuals", "textures/talismans/edge.png"), "edge", "грань", "грани", "клинок"),
        new Entry(Identifier.of("seraphimvisuals", "textures/talismans/harmony.png"), "harmony", "гармон"),
        new Entry(Identifier.of("seraphimvisuals", "textures/talismans/punisher.png"), "punisher", "карател"),
        new Entry(Identifier.of("seraphimvisuals", "textures/talismans/triton.png"), "triton", "тритон"),
        new Entry(Identifier.of("seraphimvisuals", "textures/talismans/tyrant.png"), "tyrant", "тиран"),
        new Entry(Identifier.of("seraphimvisuals", "textures/talismans/discord.png"), "discord", "раздор"),
        new Entry(Identifier.of("seraphimvisuals", "textures/spheres/athena.png"), "афин", "athena"),
        new Entry(Identifier.of("seraphimvisuals", "textures/spheres/titan.png"), "титан", "titan"),
        new Entry(Identifier.of("seraphimvisuals", "textures/spheres/chaos.png"), "хаос", "chaos"),
        new Entry(Identifier.of("seraphimvisuals", "textures/spheres/satir.png"), "сатир", "satyr"),
        new Entry(Identifier.of("seraphimvisuals", "textures/spheres/bestia.png"), "бести", "bestia", "beast"),
        new Entry(Identifier.of("seraphimvisuals", "textures/spheres/ares.png"), "арес", "ares"),
        new Entry(Identifier.of("seraphimvisuals", "textures/spheres/gidra.png"), "гидр", "hydra"),
        new Entry(Identifier.of("seraphimvisuals", "textures/spheres/ikar.png"), "икар", "icarus", "ikar"),
        new Entry(Identifier.of("seraphimvisuals", "textures/spheres/erida.png"), "эрид", "eris", "erida")
    };

    private FunTimeTalismanIcons() {
    }

    public static Identifier getTexture(InventoryPresetManager$SavedStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return getTexture(stack.customName());
    }

    public static Identifier getTexture(String customName) {
        if (customName == null || customName.isBlank()) {
            return null;
        }
        String name = customName.toLowerCase(Locale.ROOT);
        for (Entry entry : ENTRIES) {
            for (String key : entry.keys) {
                if (name.contains(key)) {
                    return entry.texture;
                }
            }
        }
        return null;
    }

    public static boolean draw(DrawContext context, InventoryPresetManager$SavedStack stack, int x, int y, int size) {
        Identifier texture = getTexture(stack);
        if (texture == null) {
            return false;
        }
        RenderUtil.drawTexture(context, texture, x, y, size, size, 0.0F, 0.0F, 1024.0F, 1024.0F, 1024.0F, 1024.0F);
        return true;
    }

    private record Entry(Identifier texture, String... keys) {
    }
}
