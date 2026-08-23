package com.moos2333.justmagic.content.items;

import com.moos2333.justmagic.api.ISpellCaster;
import com.moos2333.justmagic.common.config.ModConfig;
import com.moos2333.justmagic.common.data.SpellData;
import com.moos2333.justmagic.common.util.NBTUtils;
import com.moos2333.justmagic.content.spells.SpellProjectile;
import com.moos2333.justmagic.content.spells.SpellSelf;
import com.moos2333.justmagic.core.CreativeTabHandler;
import com.moos2333.justmagic.core.ModEnchantments;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class ItemWoodenStaff extends Item implements ISpellCaster {
    private static final int MAX_MANA = 50;
    private static final int MANA_REGEN = 5;
    private static final float EFFICACY = 0.75f;
    private static final int MAX_DURABILITY = 100;

    public static final String KEY_MANA = "Mana";
    public static final String KEY_COMBAT = "CombatTimer";
    public static final String KEY_OVERLOAD = "OverloadCooldown";
    public static final String KEY_BOUND = "BoundSpell";

    public ItemWoodenStaff() {
        setMaxStackSize(1);
        setCreativeTab(CreativeTabHandler.TAB);
        setNoRepair();
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
        if (world.isRemote) return;
        if (!(entity instanceof EntityPlayer)) return;
        if (itemSlot >= 9) return;

        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt == null) return;

        int combatTimer = nbt.getInteger(KEY_COMBAT);
        if (combatTimer > 0) {
            nbt.setInteger(KEY_COMBAT, combatTimer - 1);
        }

        float mana = nbt.getInteger(KEY_MANA);
        float maxMana = getMaxMana(stack);
        if (mana >= maxMana) return;

        long time = world.getTotalWorldTime();
        if (time % 10 != 0) return;

        float regen = getManaRegen(stack);
        if (combatTimer > 0) regen *= 0.5f;
        nbt.setInteger(KEY_MANA, Math.min((int)(mana + regen), (int)maxMana));
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return MAX_DURABILITY;
    }

    @Override
    public int getItemEnchantability(ItemStack stack) {
        return 5;
    }

    private NBTTagCompound getOrCreateNBT(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound().setInteger(KEY_MANA, MAX_MANA);
            stack.getTagCompound().setInteger(KEY_COMBAT, 0);
            stack.getTagCompound().setInteger(KEY_OVERLOAD, 0);
        }
        return stack.getTagCompound();
    }

    @Override
    public boolean castSpell(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote || player == null) return false;
        if (stack.getItemDamage() >= stack.getMaxDamage()) return false;

        NBTTagCompound nbt = getOrCreateNBT(stack);
        SpellData spell = getBoundSpell(stack);
        if (spell == null) return false;

        float cost = spell.manaCost;
        int mana = nbt.getInteger(KEY_MANA);
        if (mana >= cost) {
            nbt.setInteger(KEY_MANA, (int)(mana - cost));
        } else {
            int cooldown = nbt.getInteger(KEY_OVERLOAD);
            if (cooldown > 0) return false;
            player.attackEntityFrom(net.minecraft.util.DamageSource.MAGIC, ModConfig.overloadHealthCost);
            nbt.setInteger(KEY_OVERLOAD, ModConfig.overloadCooldown);
            return false;
        }

        stack.damageItem(1, player);
        setCombatTimer(stack, ModConfig.combatWindowDuration);
        executeSpell(world, player, spell);

        int expAmp = NBTUtils.getEnchantmentLevel(stack, ModEnchantments.EXPERIENCE_AMPLIFIER);
        if (expAmp > 0 && player.experienceLevel >= 10) {
            player.addExperienceLevel(-10);
        }
        return true;
    }

    protected void executeSpell(World world, EntityPlayer player, SpellData spell) {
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
            if (world.isRemote) SpellSelf.INSTANCE.spawnCastingParticles(world, player, element);
        } else if (spell.tags.contains("projectile") || spell.tags.contains("ray")) {
            SpellProjectile.INSTANCE.execute(world, player, spell, element);
            if (world.isRemote) SpellProjectile.INSTANCE.spawnCastingParticles(world, player, element);
        }
    }

    @Override
    public void bindSpell(ItemStack stack, SpellData spell) {
        if (stack == null || stack.isEmpty() || spell == null) return;
        NBTTagCompound nbt = getOrCreateNBT(stack);
        nbt.setTag(KEY_BOUND, spell.toNBT());
    }

    @Override
    public SpellData getBoundSpell(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt == null || !nbt.hasKey(KEY_BOUND)) return null;
        return SpellData.fromNBT(nbt.getCompoundTag(KEY_BOUND));
    }

    @Override
    public void clearBoundSpell(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt != null) nbt.removeTag(KEY_BOUND);
    }

    @Override
    public float getMana(ItemStack stack) {
        NBTTagCompound nbt = getOrCreateNBT(stack);
        return nbt.getInteger(KEY_MANA);
    }

    @Override
    public float getMaxMana(ItemStack stack) {
        return MAX_MANA + NBTUtils.getEnchantmentLevel(stack, ModEnchantments.EXPANSION) * 25;
    }

    @Override
    public float getManaRegen(ItemStack stack) {
        float regen = MANA_REGEN + NBTUtils.getEnchantmentLevel(stack, ModEnchantments.MANA_STEAL) * 2;
        int charge = NBTUtils.getEnchantmentLevel(stack, ModEnchantments.CHARGE);
        if (charge > 0 && !isInCombat(stack)) regen *= 2;
        return regen;
    }

    @Override
    public float getEfficacy(ItemStack stack) {
        float result = EFFICACY + NBTUtils.getEnchantmentLevel(stack, ModEnchantments.POTENCY) * 0.05f;
        int expAmp = NBTUtils.getEnchantmentLevel(stack, ModEnchantments.EXPERIENCE_AMPLIFIER);
        if (expAmp > 0) result += 0.25f;
        return result;
    }

    @Override
    public int getDurability(ItemStack stack) {
        return stack.getMaxDamage() - stack.getItemDamage();
    }

    @Override
    public int getMaxDurability(ItemStack stack) {
        return MAX_DURABILITY;
    }

    @Override
    public void damageStaff(ItemStack stack, int amount) {
        stack.damageItem(amount, null);
    }

    @Override
    public boolean isInCombat(ItemStack stack) {
        NBTTagCompound nbt = getOrCreateNBT(stack);
        return nbt.getInteger(KEY_COMBAT) > 0;
    }

    @Override
    public void setCombatTimer(ItemStack stack, int ticks) {
        NBTTagCompound nbt = getOrCreateNBT(stack);
        nbt.setInteger(KEY_COMBAT, Math.max(0, ticks));
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        SpellData spell = getBoundSpell(stack);
        if (spell != null) {
            tooltip.add(TextFormatting.GRAY + NBTUtils.formatTagList(spell.tags));
            tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.cost",
                    TextFormatting.AQUA + String.format("%.1f", spell.manaCost) + TextFormatting.RESET + " MP"));
        } else {
            tooltip.add(TextFormatting.GRAY + I18n.translateToLocal("justmagic.tooltip.no_spell"));
        }

        tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.magic_damage",
                TextFormatting.RED + "0" + TextFormatting.RESET));

        tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.mana",
                TextFormatting.AQUA + String.format("%.0f", getMana(stack)) + TextFormatting.RESET,
                TextFormatting.AQUA + String.format("%.0f", getMaxMana(stack)) + TextFormatting.RESET));

        tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.regen",
                TextFormatting.GREEN + String.format("%.1f", getManaRegen(stack)) + TextFormatting.RESET + " MP/0.5s"));

        tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.efficacy",
                TextFormatting.RED + String.format("%+.0f%%", (getEfficacy(stack) - 1) * 100) + TextFormatting.RESET));
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (castSpell(stack, world, player)) {
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult<>(EnumActionResult.PASS, stack);
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) {
        return repair.getItem() == Item.getItemFromBlock(Blocks.PLANKS);
    }
}