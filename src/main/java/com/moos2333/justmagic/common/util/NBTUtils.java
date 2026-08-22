package com.moos2333.justmagic.common.util;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

public class NBTUtils {
    private static final Map<ItemStack, NBTTagCompound> NBT_CACHE = new WeakHashMap<>();

    public static NBTTagCompound getOrCreateNBT(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return new NBTTagCompound();
        NBTTagCompound cached = NBT_CACHE.get(stack);
        if (cached != null) return cached;
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        NBT_CACHE.put(stack, stack.getTagCompound());
        return stack.getTagCompound();
    }

    public static boolean hasKey(ItemStack stack, String key) {
        return stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey(key);
    }

    public static void setString(ItemStack stack, String key, String value) {
        if (stack == null || stack.isEmpty()) return;
        getOrCreateNBT(stack).setString(key, value);
        NBT_CACHE.remove(stack);
    }

    public static String getString(ItemStack stack, String key, String def) {
        return hasKey(stack, key) ? stack.getTagCompound().getString(key) : def;
    }

    public static void setInt(ItemStack stack, String key, int value) {
        if (stack == null || stack.isEmpty()) return;
        getOrCreateNBT(stack).setInteger(key, value);
        NBT_CACHE.remove(stack);
    }

    public static int getInt(ItemStack stack, String key, int def) {
        return hasKey(stack, key) ? stack.getTagCompound().getInteger(key) : def;
    }

    public static void setFloat(ItemStack stack, String key, float value) {
        if (stack == null || stack.isEmpty()) return;
        getOrCreateNBT(stack).setFloat(key, value);
        NBT_CACHE.remove(stack);
    }

    public static float getFloat(ItemStack stack, String key, float def) {
        return hasKey(stack, key) ? stack.getTagCompound().getFloat(key) : def;
    }

    public static void setBoolean(ItemStack stack, String key, boolean value) {
        if (stack == null || stack.isEmpty()) return;
        getOrCreateNBT(stack).setBoolean(key, value);
        NBT_CACHE.remove(stack);
    }

    public static boolean getBoolean(ItemStack stack, String key, boolean def) {
        return hasKey(stack, key) ? stack.getTagCompound().getBoolean(key) : def;
    }

    private static final Map<Integer, Integer> ENCHANT_CACHE = new WeakHashMap<>();

    public static int getEnchantmentLevel(ItemStack stack, net.minecraft.enchantment.Enchantment ench) {
        if (stack == null || !stack.hasTagCompound() || ench == null) return 0;
        int hash = stack.hashCode() * 31 + ench.hashCode();
        Integer cached = ENCHANT_CACHE.get(hash);
        if (cached != null) return cached;
        NBTTagList enchList = stack.getTagCompound().getTagList("ench", 10);
        short id = (short) net.minecraft.enchantment.Enchantment.getEnchantmentID(ench);
        for (int i = 0; i < enchList.tagCount(); i++) {
            NBTTagCompound nbt = enchList.getCompoundTagAt(i);
            if (nbt.getShort("id") == id) {
                int level = nbt.getShort("lvl");
                ENCHANT_CACHE.put(hash, level);
                return level;
            }
        }
        ENCHANT_CACHE.put(hash, 0);
        return 0;
    }

    private static final Map<String, String> TAG_DISPLAY = new HashMap<>();
    static {
        TAG_DISPLAY.put("earth", "Earth"); TAG_DISPLAY.put("fire", "Fire");
        TAG_DISPLAY.put("water", "Water"); TAG_DISPLAY.put("wind", "Wind");
        TAG_DISPLAY.put("light", "Light"); TAG_DISPLAY.put("dark", "Dark");
        TAG_DISPLAY.put("void", "Void");
        TAG_DISPLAY.put("sphere", "Sphere"); TAG_DISPLAY.put("bolt", "Bolt");
        TAG_DISPLAY.put("projectile", "Projectile"); TAG_DISPLAY.put("ray", "Ray");
        TAG_DISPLAY.put("self", "Self");
        TAG_DISPLAY.put("efficient", "Efficient"); TAG_DISPLAY.put("scatter", "Scatter");
        TAG_DISPLAY.put("splash", "Splash"); TAG_DISPLAY.put("bounce", "Bounce");
        TAG_DISPLAY.put("split", "Split"); TAG_DISPLAY.put("overclock", "Overclock");
        TAG_DISPLAY.put("double", "Double"); TAG_DISPLAY.put("homing", "Homing");
        TAG_DISPLAY.put("piercing", "Piercing"); TAG_DISPLAY.put("siphon", "Siphon");
        TAG_DISPLAY.put("amplify", "Amplify");
    }

    public static String getTagDisplay(String tag) { return TAG_DISPLAY.getOrDefault(tag, tag); }

    public static String formatTagList(java.util.List<String> tags) {
        if (tags == null || tags.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tags.size(); i++) {
            if (i > 0) sb.append(" + ");
            sb.append(getTagDisplay(tags.get(i)));
        }
        return sb.toString();
    }
}