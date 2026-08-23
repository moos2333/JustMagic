package com.moos2333.justmagic.content.items;

import com.moos2333.justmagic.api.IModularStaff;
import com.moos2333.justmagic.api.ISpellCaster;
import com.moos2333.justmagic.common.config.ModConfig;
import com.moos2333.justmagic.common.data.SpellData;
import com.moos2333.justmagic.common.data.StaffPartRegistry;
import com.moos2333.justmagic.common.util.NBTUtils;
import com.moos2333.justmagic.common.util.StaffHelper;
import com.moos2333.justmagic.core.CreativeTabHandler;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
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

public abstract class ItemStaff extends Item implements ISpellCaster, IModularStaff {
    protected final boolean isBattleStaff;

    public static final String KEY_HEAD = "Head";
    public static final String KEY_ROD = "Rod";
    public static final String KEY_CORE = "Core";
    public static final String KEY_BLADE = "Blade";
    public static final String KEY_MAX_MANA = "MaxMana";
    public static final String KEY_REGEN = "Regen";
    public static final String KEY_EFFICACY = "Efficacy";
    public static final String KEY_MAX_DUR = "MaxDurability";
    public static final String KEY_IS_BATTLE = "IsBattle";

    public ItemStaff(boolean isBattle) {
        this.isBattleStaff = isBattle;
        setMaxStackSize(1);
        setCreativeTab(CreativeTabHandler.TAB);
        setNoRepair();
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
        float baseRegen = NBTUtils.getFloat(stack, KEY_REGEN, isBattleStaff ? ModConfig.baseBattleManaRegen : ModConfig.baseManaRegen);
        StaffHelper.updateMana(stack, world, entity, itemSlot, baseRegen);
    }

    @Override
    public int getItemEnchantability(ItemStack stack) {
        String partName = isBattleStaff ? getBladeMaterial(stack) : getHeadMaterial(stack);
        if (partName == null) return 5;
        return StaffPartRegistry.getEnchantability(partName);
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return NBTUtils.getInt(stack, KEY_MAX_DUR, 1);
    }

    private String getPart(ItemStack stack, String key) {
        return NBTUtils.getString(stack, key, null);
    }

    @Override
    public String getHeadMaterial(ItemStack stack) {
        return getPart(stack, KEY_HEAD);
    }

    @Override
    public String getRodMaterial(ItemStack stack) {
        return getPart(stack, KEY_ROD);
    }

    @Override
    public String getCoreMaterial(ItemStack stack) {
        return getPart(stack, KEY_CORE);
    }

    @Override
    public String getBladeMaterial(ItemStack stack) {
        return getPart(stack, KEY_BLADE);
    }

    @Override
    public void setParts(ItemStack stack, String head, String rod, String core, String blade) {
        if (stack == null || stack.isEmpty()) return;
        NBTTagCompound nbt = NBTUtils.getOrCreateNBT(stack);
        if (head != null) nbt.setString(KEY_HEAD, head);
        if (rod != null) nbt.setString(KEY_ROD, rod);
        if (core != null) nbt.setString(KEY_CORE, core);
        if (blade != null) nbt.setString(KEY_BLADE, blade);
        recalcStats(stack);
    }

    private void recalcStats(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        String head = getHeadMaterial(stack);
        String rod = getRodMaterial(stack);
        String blade = getBladeMaterial(stack);

        float maxMana = isBattleStaff ? ModConfig.baseBattleMaxMana : ModConfig.baseMaxMana;
        float regen = isBattleStaff ? ModConfig.baseBattleManaRegen : ModConfig.baseManaRegen;
        float efficacy = 1.0f;
        int dur = 1;

        if (head != null) {
            maxMana += StaffPartRegistry.getManaBonus(head);
            efficacy += StaffPartRegistry.getEfficacyBonus(head);
            dur = StaffPartRegistry.getDurability(head);
        }
        if (rod != null) {
            maxMana += StaffPartRegistry.getManaBonus(rod);
            regen += StaffPartRegistry.getRegenBonus(rod);
        }
        if (isBattleStaff && blade != null) {
            int bladeDur = StaffPartRegistry.getDurability(blade);
            dur = Math.max(1, (dur + bladeDur) / 2);
        }

        NBTTagCompound nbt = NBTUtils.getOrCreateNBT(stack);
        nbt.setFloat(KEY_MAX_MANA, Math.max(1, maxMana));
        nbt.setFloat(StaffHelper.KEY_MANA, Math.max(1, maxMana));
        nbt.setFloat(KEY_REGEN, Math.max(0, regen));
        nbt.setFloat(KEY_EFFICACY, Math.max(0.1f, efficacy));
        nbt.setInteger(KEY_MAX_DUR, Math.max(1, dur));
        nbt.setBoolean(KEY_IS_BATTLE, isBattleStaff);
        if (isBattleStaff && blade != null) {
            nbt.setFloat("ManaOnHit", StaffPartRegistry.getManaOnHit(blade));
        }

        stack.setItemDamage(0);
    }

    @Override
    public int getPartColor(ItemStack stack, int tintIndex) {
        if (stack == null || stack.isEmpty()) return 0xFFFFFF;
        switch (tintIndex) {
            case 0: return StaffPartRegistry.getColor(getHeadMaterial(stack));
            case 1: return StaffPartRegistry.getColor(getRodMaterial(stack));
            default: return 0xFFFFFF;
        }
    }

    @Override
    public float getPartManaBonus(ItemStack stack, int partIndex) {
        String id = partIndex == 0 ? getHeadMaterial(stack) : partIndex == 1 ? getRodMaterial(stack) : null;
        return id != null ? StaffPartRegistry.getManaBonus(id) : 0;
    }

    @Override
    public float getPartRegenBonus(ItemStack stack, int partIndex) {
        String id = partIndex == 1 ? getRodMaterial(stack) : null;
        return id != null ? StaffPartRegistry.getRegenBonus(id) : 0;
    }

    @Override
    public float getPartEfficacyBonus(ItemStack stack, int partIndex) {
        String id = partIndex == 0 ? getHeadMaterial(stack) : null;
        return id != null ? StaffPartRegistry.getEfficacyBonus(id) : 0;
    }

    @Override
    public int getPartDurability(ItemStack stack, int partIndex) {
        String id = partIndex == 0 ? getHeadMaterial(stack) : partIndex == 3 ? getBladeMaterial(stack) : null;
        return id != null ? StaffPartRegistry.getDurability(id) : 0;
    }

    @Override
    public float getPartMeleeDamage(ItemStack stack) {
        return isBattleStaff ? NBTUtils.getFloat(stack, "MeleeDamage", 0) : 0;
    }

    @Override
    public float getPartManaOnHit(ItemStack stack) {
        return isBattleStaff ? NBTUtils.getFloat(stack, "ManaOnHit", 0) : 0;
    }

    public float getStaffBaseDamage(ItemStack stack) {
        String head = getHeadMaterial(stack);
        return head != null ? StaffPartRegistry.getBaseDamage(head) : 0;
    }

    @Override
    public float getMana(ItemStack stack) {
        return StaffHelper.getMana(stack);
    }

    public void setMana(ItemStack stack, float mana) {
        StaffHelper.setMana(stack, mana);
    }

    @Override
    public float getMaxMana(ItemStack stack) {
        return StaffHelper.getMaxMana(stack);
    }

    @Override
    public float getManaRegen(ItemStack stack) {
        float base = NBTUtils.getFloat(stack, KEY_REGEN, isBattleStaff ? ModConfig.baseBattleManaRegen : ModConfig.baseManaRegen);
        return StaffHelper.getManaRegen(stack, base);
    }

    @Override
    public float getEfficacy(ItemStack stack) {
        float base = NBTUtils.getFloat(stack, KEY_EFFICACY, 1.0f);
        return StaffHelper.getEfficacy(stack, base);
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
        float baseEfficacy = NBTUtils.getFloat(stack, KEY_EFFICACY, 1.0f);
        float staffDamage = getStaffBaseDamage(stack);
        return StaffHelper.castSpell(stack, world, player, baseEfficacy, staffDamage);
    }

    @Override
    public int getDurability(ItemStack stack) {
        return stack.getMaxDamage() - stack.getItemDamage();
    }

    @Override
    public int getMaxDurability(ItemStack stack) {
        return getMaxDamage(stack);
    }

    @Override
    public void damageStaff(ItemStack stack, int amount) {
        stack.damageItem(amount, null);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        String head = getHeadMaterial(stack);
        if (head != null) {
            String matName = I18n.translateToLocal("justmagic.material." + head);
            if (!matName.isEmpty()) {
                return matName + I18n.translateToLocal(this.getTranslationKey() + ".name");
            }
        }
        return super.getItemStackDisplayName(stack);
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
                TextFormatting.RED + String.format("%.0f", getStaffBaseDamage(stack)) + TextFormatting.RESET));

        tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.mana",
                TextFormatting.AQUA + String.format("%.0f", getMana(stack)) + TextFormatting.RESET,
                TextFormatting.AQUA + String.format("%.0f", getMaxMana(stack)) + TextFormatting.RESET));

        tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.regen",
                TextFormatting.GREEN + String.format("%.1f", getManaRegen(stack)) + TextFormatting.RESET + " MP/0.5s"));

        tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.efficacy",
                TextFormatting.RED + String.format("%+.0f%%", (getEfficacy(stack) - 1) * 100) + TextFormatting.RESET));

        if (this.isBattleStaff) {
            tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.mana_on_hit",
                    TextFormatting.LIGHT_PURPLE + String.format("%.0f", getPartManaOnHit(stack)) + TextFormatting.RESET));
        }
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
        return repair.getItem() == net.minecraft.init.Items.DIAMOND ||
                repair.getItem() == net.minecraft.init.Items.EMERALD ||
                repair.getItem() == net.minecraft.init.Items.GOLD_INGOT ||
                repair.getItem() == net.minecraft.init.Items.IRON_INGOT;
    }
}