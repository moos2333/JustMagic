package com.moos2333.justmagic.content.items;

import com.moos2333.justmagic.core.CreativeTabHandler;
import net.minecraft.item.Item;

public class ItemCastingCore extends Item {
    public ItemCastingCore() {
        setMaxStackSize(64);
        setCreativeTab(CreativeTabHandler.TAB);
    }
}