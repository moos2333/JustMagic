package com.moos2333.justmagic.content.items;

import com.moos2333.justmagic.common.config.ModConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ItemBattleStaff extends ItemStaff {
    public ItemBattleStaff() {
        super(true);
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        if (attacker instanceof EntityPlayer && !target.world.isRemote) {
            EntityPlayer player = (EntityPlayer) attacker;
            float onHit = getPartManaOnHit(stack);
            if (onHit > 0) {
                float cur = getMana(stack);
                setMana(stack, Math.min(cur + onHit, getMaxMana(stack)));
            }
            damageStaff(stack, 1);
            setCombatTimer(stack, ModConfig.combatWindowDuration);
            return true;
        }
        return false;
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
        if (!player.world.isRemote) {
            damageStaff(stack, 1);
            setCombatTimer(stack, ModConfig.combatWindowDuration);
        }
        return false;
    }
}