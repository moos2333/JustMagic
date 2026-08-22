package com.moos2333.justmagic.content.enchantments;

import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;

public class EnchantmentManaSteal extends EnchantmentBase {
    public EnchantmentManaSteal() {
        super("mana_steal", Rarity.UNCOMMON, EnumEnchantmentType.WEAPON, EntityEquipmentSlot.MAINHAND);
    }
}