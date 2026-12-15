package com.moos2333.justmagic.common.util;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.text.translation.I18n;

import java.util.List;

public class NBTUtils {

    public static NBTTagCompound getOrCreateNBT(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return new NBTTagCompound();
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        return stack.getTagCompound();
    }

    public static boolean hasKey(ItemStack stack, String key) {
        return stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey(key);
    }

    public static void setString(ItemStack stack, String key, String value) {
        if (stack == null || stack.isEmpty()) return;
        getOrCreateNBT(stack).setString(key, value);
    }

    public static String getString(ItemStack stack, String key, String def) {
        return hasKey(stack, key) ? stack.getTagCompound().getString(key) : def;
    }

    public static void setInt(ItemStack stack, String key, int value) {
        if (stack == null || stack.isEmpty()) return;
        getOrCreateNBT(stack).setInteger(key, value);
    }

    public static int getInt(ItemStack stack, String key, int def) {
        return hasKey(stack, key) ? stack.getTagCompound().getInteger(key) : def;
    }

    public static void setFloat(ItemStack stack, String key, float value) {
        if (stack == null || stack.isEmpty()) return;
        getOrCreateNBT(stack).setFloat(key, value);
    }

    public static float getFloat(ItemStack stack, String key, float def) {
        return hasKey(stack, key) ? stack.getTagCompound().getFloat(key) : def;
    }

    public static void setBoolean(ItemStack stack, String key, boolean value) {
        if (stack == null || stack.isEmpty()) return;
        getOrCreateNBT(stack).setBoolean(key, value);
    }

    public static boolean getBoolean(ItemStack stack, String key, boolean def) {
        return hasKey(stack, key) ? stack.getTagCompound().getBoolean(key) : def;
    }

    public static void setLong(ItemStack stack, String key, long value) {
        if (stack == null || stack.isEmpty()) return;
        getOrCreateNBT(stack).setLong(key, value);
    }

    public static long getLong(ItemStack stack, String key, long def) {
        return hasKey(stack, key) ? stack.getTagCompound().getLong(key) : def;
    }

    public static int getEnchantmentLevel(ItemStack stack, net.minecraft.enchantment.Enchantment ench) {
        if (stack == null || !stack.hasTagCompound() || ench == null) return 0;
        NBTTagList enchList = stack.getTagCompound().getTagList("ench", 10);
        short id = (short) net.minecraft.enchantment.Enchantment.getEnchantmentID(ench);
        for (int i = 0; i < enchList.tagCount(); i++) {
            NBTTagCompound nbt = enchList.getCompoundTagAt(i);
            if (nbt.getShort("id") == id) {
                return nbt.getShort("lvl");
            }
        }
        return 0;
    }

    public static String getTagDisplay(String tag) {
        String key = "tag." + tag;
        String translation = I18n.translateToLocal(key);
        if (translation.equals(key)) return tag;
        return translation;
    }

    public static String formatTagList(List<String> tags) {
        if (tags == null || tags.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tags.size(); i++) {
            if (i > 0) sb.append(" + ");
            sb.append(getTagDisplay(tags.get(i)));
        }
        return sb.toString();
    }
}
