package com.moos2333.justmagic.common.data;

import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import java.util.HashMap;
import java.util.Map;

public class StaffMaterialRegistry {
    private static final Map<String, String> ITEM_TO_MATERIAL = new HashMap<>();
    private static final Map<String, String> ORE_TO_MATERIAL = new HashMap<>();

    static {
        ITEM_TO_MATERIAL.put("minecraft:stick", "wood");
        ITEM_TO_MATERIAL.put("minecraft:bone", "bone");
        ITEM_TO_MATERIAL.put("minecraft:blaze_rod", "blaze");
        ITEM_TO_MATERIAL.put("minecraft:chorus_fruit_popped", "ender");
        ITEM_TO_MATERIAL.put("minecraft:iron_ingot", "iron");
        ITEM_TO_MATERIAL.put("minecraft:emerald", "emerald");
        ITEM_TO_MATERIAL.put("minecraft:gold_ingot", "gold");
        ITEM_TO_MATERIAL.put("minecraft:diamond", "diamond");

        ORE_TO_MATERIAL.put("ingotIron", "iron");
        ORE_TO_MATERIAL.put("gemEmerald", "emerald");
        ORE_TO_MATERIAL.put("ingotGold", "gold");
        ORE_TO_MATERIAL.put("gemDiamond", "diamond");
        ORE_TO_MATERIAL.put("stickWood", "wood");
        ORE_TO_MATERIAL.put("bone", "bone");
        ORE_TO_MATERIAL.put("blazeRod", "blaze");
    }

    public static String getMaterial(ItemStack stack) {
        if (stack.isEmpty()) return null;
        String regName = stack.getItem().getRegistryName().toString();
        String mat = ITEM_TO_MATERIAL.get(regName);
        if (mat != null) return mat;
        int[] ids = OreDictionary.getOreIDs(stack);
        for (int id : ids) {
            String ore = OreDictionary.getOreName(id);
            String mapped = ORE_TO_MATERIAL.get(ore);
            if (mapped != null) return mapped;
        }
        return null;
    }
}