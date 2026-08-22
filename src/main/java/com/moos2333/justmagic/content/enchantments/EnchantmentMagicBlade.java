package com.moos2333.justmagic.content.enchantments;

import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;

public class EnchantmentMagicBlade extends EnchantmentBase {
    public EnchantmentMagicBlade() {
        super("magic_blade", Rarity.VERY_RARE, EnumEnchantmentType.WEAPON, EntityEquipmentSlot.MAINHAND);
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }
}