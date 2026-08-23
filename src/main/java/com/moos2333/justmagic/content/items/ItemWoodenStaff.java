package com.moos2333.justmagic.content.items;

import com.moos2333.justmagic.api.ISpellCaster;
import com.moos2333.justmagic.common.config.ModConfig;
import com.moos2333.justmagic.common.data.SpellData;
import com.moos2333.justmagic.common.util.NBTUtils;
import com.moos2333.justmagic.common.util.StaffHelper;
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

    public ItemWoodenStaff() {
        setMaxStackSize(1);
        setCreativeTab(CreativeTabHandler.TAB);
        setNoRepair();
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
        StaffHelper.updateMana(stack, world, entity, itemSlot, MANA_REGEN);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return MAX_DURABILITY;
    }

    @Override
    public int getItemEnchantability(ItemStack stack) {
        return 5;
    }

    @Override
    public float getMana(ItemStack stack) {
        return StaffHelper.getMana(stack);
    }

    @Override
    public float getMaxMana(ItemStack stack) {
        return MAX_MANA + NBTUtils.getEnchantmentLevel(stack, ModEnchantments.EXPANSION) * 25;
    }

    @Override
    public float getManaRegen(ItemStack stack) {
        return StaffHelper.getManaRegen(stack, MANA_REGEN);
    }

    @Override
    public float getEfficacy(ItemStack stack) {
        return StaffHelper.getEfficacy(stack, EFFICACY);
    }

    @Override
    public boolean isInCombat(ItemStack stack) {
        return StaffHelper.isInCombat(stack);
    }

    @Override
    public void setCombatTimer(ItemStack stack, int ticks) {
        StaffHelper.setCombatTimer(stack, ticks);
    }

    @Override
    public void bindSpell(ItemStack stack, SpellData spell) {
        StaffHelper.bindSpell(stack, spell);
    }

    @Override
    public SpellData getBoundSpell(ItemStack stack) {
        return StaffHelper.getBoundSpell(stack);
    }

    @Override
    public void clearBoundSpell(ItemStack stack) {
        StaffHelper.clearBoundSpell(stack);
    }

    @Override
    public boolean castSpell(ItemStack stack, World world, EntityPlayer player) {
        return StaffHelper.castSpell(stack, world, player, EFFICACY, 0);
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