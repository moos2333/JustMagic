package com.moos2333.justmagic.content.enchantments;

import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;

public class EnchantmentPotency extends EnchantmentBase {
    public EnchantmentPotency() {
        super("potency", Rarity.UNCOMMON, EnumEnchantmentType.WEAPON, EntityEquipmentSlot.MAINHAND);
    }
}