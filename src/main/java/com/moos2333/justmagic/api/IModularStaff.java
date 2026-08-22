package com.moos2333.justmagic.api;

import net.minecraft.item.ItemStack;

public interface IModularStaff {
    String getHeadMaterial(ItemStack stack);
    String getRodMaterial(ItemStack stack);
    String getCoreMaterial(ItemStack stack);
    String getBladeMaterial(ItemStack stack);
    void setParts(ItemStack stack, String head, String rod, String core, String blade);
    int getPartColor(ItemStack stack, int tintIndex);
    float getPartManaBonus(ItemStack stack, int partIndex);
    float getPartRegenBonus(ItemStack stack, int partIndex);
    float getPartEfficacyBonus(ItemStack stack, int partIndex);
    int getPartDurability(ItemStack stack, int partIndex);
    float getPartMeleeDamage(ItemStack stack);
    float getPartManaOnHit(ItemStack stack);
}