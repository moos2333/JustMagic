package com.moos2333.justmagic.common.util;

import com.moos2333.justmagic.api.ISpellCaster;
import com.moos2333.justmagic.common.config.ModConfig;
import com.moos2333.justmagic.common.data.SpellData;
import com.moos2333.justmagic.content.items.ItemBattleStaff;
import com.moos2333.justmagic.content.items.ItemStaff;
import com.moos2333.justmagic.content.items.ItemWoodenStaff;
import com.moos2333.justmagic.content.spells.SpellProjectile;
import com.moos2333.justmagic.content.spells.SpellSelf;
import com.moos2333.justmagic.core.ModEnchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class StaffHelper {

    public static final String KEY_MANA = "Mana";
    public static final String KEY_COMBAT = "CombatTimer";
    public static final String KEY_COMBAT_END = "CombatEndAt";
    public static final String KEY_OVERLOAD = "OverloadCooldown";
    public static final String KEY_BOUND = "BoundSpell";

    private static final long MILLIS_PER_TICK = 50L;

    public static NBTTagCompound getOrCreateNBT(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        return stack.getTagCompound();
    }

    public static float getMana(ItemStack stack) {
        return NBTUtils.getFloat(stack, KEY_MANA, ModConfig.baseMaxMana);
    }

    public static void setMana(ItemStack stack, float mana) {
        float max = getMaxMana(stack);
        NBTUtils.setFloat(stack, KEY_MANA, Math.max(0, Math.min(mana, max)));
    }

    public static float getMaxMana(ItemStack stack) {
        float base = NBTUtils.getFloat(stack, "MaxMana", ModConfig.baseMaxMana);
        int expansion = NBTUtils.getEnchantmentLevel(stack, ModEnchantments.EXPANSION);
        return base + expansion * 25;
    }

    public static float getManaRegen(ItemStack stack, float baseRegen) {
        float regen = baseRegen + NBTUtils.getEnchantmentLevel(stack, ModEnchantments.MANA_STEAL) * 2;
        return regen;
    }

    public static float getEfficacy(ItemStack stack, float baseEfficacy) {
        float result = baseEfficacy + NBTUtils.getEnchantmentLevel(stack, ModEnchantments.POTENCY) * 0.05f;
        return result;
    }

    public static int getCombatTimer(ItemStack stack) {
        if (NBTUtils.hasKey(stack, KEY_COMBAT_END)) {
            long remaining = NBTUtils.getLong(stack, KEY_COMBAT_END, 0L) - System.currentTimeMillis();
            return remaining <= 0 ? 0 : (int) Math.ceil(remaining / (double) MILLIS_PER_TICK);
        }
        return NBTUtils.getInt(stack, KEY_COMBAT, 0);
    }

    public static void setCombatTimer(ItemStack stack, int ticks) {
        int clamped = Math.max(0, ticks);
        NBTUtils.getOrCreateNBT(stack).removeTag(KEY_COMBAT);
        NBTUtils.setLong(stack, KEY_COMBAT_END, System.currentTimeMillis() + clamped * MILLIS_PER_TICK);
    }

    public static boolean isInCombat(ItemStack stack) {
        return getCombatTimer(stack) > 0;
    }

    public static void bindSpell(ItemStack stack, SpellData spell) {
        if (spell == null) return;
        NBTUtils.getOrCreateNBT(stack).setTag(KEY_BOUND, spell.toNBT());
    }

    public static SpellData getBoundSpell(ItemStack stack) {
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt == null || !nbt.hasKey(KEY_BOUND)) return null;
        return SpellData.fromNBT(nbt.getCompoundTag(KEY_BOUND));
    }

    public static void clearBoundSpell(ItemStack stack) {
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt != null) nbt.removeTag(KEY_BOUND);
    }

    public static void updateMana(ItemStack stack, World world, Entity entity, int itemSlot, float baseRegen) {
        if (world.isRemote) return;
        if (!(entity instanceof EntityPlayer)) return;
        if (itemSlot >= 9) return;

        if (stack.getTagCompound() == null) return;

        if (world.getTotalWorldTime() % 10 != 0) return;

        float mana = getMana(stack);
        float maxMana = getMaxMana(stack);
        if (mana >= maxMana) return;

        float regen = getManaRegen(stack, baseRegen);
        if (isInCombat(stack)) regen *= 0.5f;
        setMana(stack, Math.min(mana + regen, maxMana));
    }

    public static boolean castSpell(ItemStack stack, World world, EntityPlayer player, float baseEfficacy, float staffBaseDamage) {
        if (world == null || world.isRemote || player == null) return false;
        if (stack == null || stack.isEmpty()) return false;
        if (stack.getItemDamage() >= stack.getMaxDamage()) return false;
        SpellData spell = getBoundSpell(stack);
        if (spell == null) return false;

        float cost = spell.manaCost;
        float mana = getMana(stack);
        if (mana >= cost) {
            setMana(stack, mana - cost);
        } else {
            int cooldown = NBTUtils.getInt(stack, KEY_OVERLOAD, 0);
            if (cooldown > 0) return false;
            player.attackEntityFrom(net.minecraft.util.DamageSource.MAGIC, ModConfig.overloadHealthCost);
            NBTUtils.setInt(stack, KEY_OVERLOAD, ModConfig.overloadCooldown);
            return false;
        }

        stack.damageItem(1, player);
        setCombatTimer(stack, ModConfig.combatWindowDuration);
        executeSpell(world, player, spell);
        return true;
    }

    private static void executeSpell(World world, EntityPlayer player, SpellData spell) {
        String element = null;
        for (String tag : spell.tags) {
            if (tag.equals("earth") || tag.equals("fire") || tag.equals("water") ||
                    tag.equals("wind") || tag.equals("light") || tag.equals("dark") || tag.equals("void")) {
                element = tag;
                break;
            }
        }

        if (spell.tags.contains("self")) {
            SpellSelf.INSTANCE.execute(world, player, spell, element);
            SpellSelf.INSTANCE.spawnCastingParticles(world, player, element);
        } else if (spell.tags.contains("projectile") || spell.tags.contains("ray")) {
            SpellProjectile.INSTANCE.execute(world, player, spell, element);
            SpellProjectile.INSTANCE.spawnCastingParticles(world, player, element);
        }
    }
}