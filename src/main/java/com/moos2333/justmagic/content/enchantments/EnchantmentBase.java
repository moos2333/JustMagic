package com.moos2333.justmagic.content.enchantments;

import com.moos2333.justmagic.content.items.ItemStaff;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public abstract class EnchantmentBase extends Enchantment {
    public EnchantmentBase(String name, Rarity rarity, EnumEnchantmentType type, EntityEquipmentSlot... slots) {
        super(rarity, type, slots);
        setRegistryName(new ResourceLocation("justmagic", name));
        setName("justmagic." + name);
    }

    @Override
    public int getMinEnchantability(int lvl) {
        return 10 + lvl * 10;
    }

    @Override
    public int getMaxEnchantability(int lvl) {
        return getMinEnchantability(lvl) + 30;
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public boolean isAllowedOnBooks() {
        return true;
    }

    @Override
    public boolean canApply(ItemStack stack) {
        return stack.getItem() instanceof ItemStaff;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return stack.getItem() instanceof ItemStaff;
    }
}