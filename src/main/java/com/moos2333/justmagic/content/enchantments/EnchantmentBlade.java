package com.moos2333.justmagic.content.enchantments;

import com.moos2333.justmagic.content.items.ItemBattleStaff;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;

public class EnchantmentBlade extends EnchantmentBase {
    public EnchantmentBlade() {
        super("blade", Rarity.RARE, EnumEnchantmentType.WEAPON, EntityEquipmentSlot.MAINHAND);
    }

    @Override
    public boolean canApply(ItemStack stack) {
        return stack.getItem() instanceof ItemBattleStaff;
    }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack) {
        return stack.getItem() instanceof ItemBattleStaff;
    }
}