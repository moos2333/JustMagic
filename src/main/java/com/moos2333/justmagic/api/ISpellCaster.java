package com.moos2333.justmagic.api;

import com.moos2333.justmagic.common.data.SpellData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface ISpellCaster {
    boolean castSpell(ItemStack stack, World world, EntityPlayer player);
    void bindSpell(ItemStack stack, SpellData spell);
    SpellData getBoundSpell(ItemStack stack);
    void clearBoundSpell(ItemStack stack);
    float getMana(ItemStack stack);
    float getMaxMana(ItemStack stack);
    float getManaRegen(ItemStack stack);
    float getEfficacy(ItemStack stack);
    int getDurability(ItemStack stack);
    int getMaxDurability(ItemStack stack);
    void damageStaff(ItemStack stack, int amount);
    boolean isInCombat(ItemStack stack);
    void setCombatTimer(ItemStack stack, int ticks);
}