package com.example.seraphimvisuals.module.render;

import com.example.seraphimvisuals.setting.ItemScaleSetting;
import com.example.seraphimvisuals.setting.NumberSetting;
import net.minecraft.item.Item;

public class ItemHelper$ScaleEntry {
    public final Item item;
    public final ItemScaleSetting enabled;
    public final NumberSetting scale;

    public ItemHelper$ScaleEntry(Item item, ItemScaleSetting enabled, NumberSetting scale) {
        this.item = item;
        this.enabled = enabled;
        this.scale = scale;
    }
}
