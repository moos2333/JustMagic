package com.moos2333.justmagic.content.items;

import com.moos2333.justmagic.api.IModularStaff;
import com.moos2333.justmagic.api.ISpellCaster;
import com.moos2333.justmagic.common.config.ModConfig;
import com.moos2333.justmagic.common.data.SpellData;
import com.moos2333.justmagic.common.data.StaffPartRegistry;
import com.moos2333.justmagic.common.util.NBTUtils;
import com.moos2333.justmagic.content.spells.SpellProjectile;
import com.moos2333.justmagic.content.spells.SpellSelf;
import com.moos2333.justmagic.core.CreativeTabHandler;
import com.moos2333.justmagic.core.ModEnchantments;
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
    public static final String KEY_MANA = "Mana";
    public static final String KEY_REGEN = "Regen";
    public static final String KEY_EFFICACY = "Efficacy";
    public static final String KEY_MAX_DUR = "MaxDurability";
    public static final String KEY_COMBAT = "CombatTimer";
    public static final String KEY_BOUND = "BoundSpell";
    public static final String KEY_OVERLOAD = "OverloadCooldown";
    public static final String KEY_IS_BATTLE = "IsBattle";

    public ItemStaff(boolean isBattle) {
        this.isBattleStaff = isBattle;
        setMaxStackSize(1);
        setCreativeTab(CreativeTabHandler.TAB);
        setNoRepair();
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
        if (world.isRemote) return;
        if (!(entity instanceof EntityPlayer)) return;
        if (itemSlot >= 9) return; // 非快捷栏不恢复

        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt == null) return;

        int combatTimer = nbt.getInteger(KEY_COMBAT);
        if (combatTimer > 0) {
            nbt.setInteger(KEY_COMBAT, combatTimer - 1);
        }

        float mana = getMana(stack);
        float maxMana = getMaxMana(stack);
        if (mana >= maxMana) return;

        long time = world.getTotalWorldTime();
        if (time % 10 != 0) return;

        float regen = getManaRegen(stack);
        if (combatTimer > 0) regen *= 0.5f;
        setMana(stack, Math.min(mana + regen, maxMana));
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
        nbt.setFloat(KEY_MANA, Math.max(1, maxMana));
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
    public boolean castSpell(ItemStack stack, World world, EntityPlayer player) {
        if (world == null || world.isRemote || player == null) return false;
        if (stack == null || stack.isEmpty()) return false;
        if (stack.getItemDamage() >= stack.getMaxDamage()) return false;
        SpellData spell = getBoundSpell(stack);
        if (spell == null) return false;

        float cost = spell.manaCost;
        if (getMana(stack) >= cost) {
            setMana(stack, getMana(stack) - cost);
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
        NBTUtils.getOrCreateNBT(stack).setTag(KEY_BOUND, spell.toNBT());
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
        return NBTUtils.getFloat(stack, KEY_MANA, ModConfig.baseMaxMana);
    }

    public void setMana(ItemStack stack, float mana) {
        float max = getMaxMana(stack);
        NBTUtils.setFloat(stack, KEY_MANA, Math.max(0, Math.min(mana, max)));
    }

    @Override
    public float getMaxMana(ItemStack stack) {
        float base = NBTUtils.getFloat(stack, KEY_MAX_MANA, ModConfig.baseMaxMana);
        int expansion = NBTUtils.getEnchantmentLevel(stack, ModEnchantments.EXPANSION);
        return base + expansion * 25;
    }

    @Override
    public float getManaRegen(ItemStack stack) {
        float base = NBTUtils.getFloat(stack, KEY_REGEN, ModConfig.baseManaRegen);
        int manaSteal = NBTUtils.getEnchantmentLevel(stack, ModEnchantments.MANA_STEAL);
        int charge = NBTUtils.getEnchantmentLevel(stack, ModEnchantments.CHARGE);
        float regen = base + manaSteal * 2;
        if (charge > 0 && !isInCombat(stack)) regen *= 2;
        return regen;
    }

    @Override
    public float getEfficacy(ItemStack stack) {
        float base = NBTUtils.getFloat(stack, KEY_EFFICACY, 1.0f);
        int potency = NBTUtils.getEnchantmentLevel(stack, ModEnchantments.POTENCY);
        int expAmp = NBTUtils.getEnchantmentLevel(stack, ModEnchantments.EXPERIENCE_AMPLIFIER);
        float result = base + potency * 0.05f;
        if (expAmp > 0) result += 0.25f;
        return result;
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
    public boolean isInCombat(ItemStack stack) {
        return NBTUtils.getInt(stack, KEY_COMBAT, 0) > 0;
    }

    @Override
    public void setCombatTimer(ItemStack stack, int ticks) {
        NBTUtils.setInt(stack, KEY_COMBAT, Math.max(0, ticks));
    }

    public boolean isBattleStaff(ItemStack stack) {
        return NBTUtils.getBoolean(stack, KEY_IS_BATTLE, false);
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

        if (isBattleStaff(stack)) {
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