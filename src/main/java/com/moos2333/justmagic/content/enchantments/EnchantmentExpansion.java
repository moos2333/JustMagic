package com.moos2333.justmagic.content.enchantments;

import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;

public class EnchantmentExpansion extends EnchantmentBase {
    public EnchantmentExpansion() {
        super("expansion", Rarity.COMMON, EnumEnchantmentType.WEAPON, EntityEquipmentSlot.MAINHAND);
    }
}