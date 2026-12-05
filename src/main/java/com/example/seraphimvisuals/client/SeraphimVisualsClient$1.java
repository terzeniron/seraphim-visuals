package com.example.seraphimvisuals.client;

import com.example.seraphimvisuals.client.gui.render.IconRender;
import com.example.seraphimvisuals.client.gui.render.TextRender;
import com.example.seraphimvisuals.cosmetics.CosmeticsManager;
import com.example.seraphimvisuals.util.render.RenderUtil;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

public class SeraphimVisualsClient$1 implements SimpleSynchronousResourceReloadListener {
    SeraphimVisualsClient$1(SeraphimVisualsClient this$0) {
    }

    public Identifier getFabricId() {
        return Identifier.of("seraphimvisuals", "reload_gui_icons");
    }

    public void reload(ResourceManager manager) {
        RenderUtil.onResourcesReloaded();
        IconRender.reload();
        TextRender.reload();
        CosmeticsManager.INSTANCE.load();
    }
}
