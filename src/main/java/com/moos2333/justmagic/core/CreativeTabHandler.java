package com.moos2333.justmagic.core;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

public class CreativeTabHandler {
    public static final CreativeTabs TAB = new CreativeTabs("justmagic") {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(ModItems.STAFF_INSTANCE);
        }
    };
}