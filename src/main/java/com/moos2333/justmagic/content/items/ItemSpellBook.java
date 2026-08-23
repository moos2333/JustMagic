package com.moos2333.justmagic.content.items;

import com.moos2333.justmagic.JustMagic;
import com.moos2333.justmagic.common.data.SpellData;
import com.moos2333.justmagic.common.util.NBTUtils;
import com.moos2333.justmagic.common.util.SpellValidator;
import com.moos2333.justmagic.core.CreativeTabHandler;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ItemSpellBook extends Item {
    public static final String KEY_TAGS = "SpellTags";
    public static final String KEY_MANA_COST = "ManaCost";
    public static final String KEY_DAMAGE = "Damage";
    public static final String KEY_DURATION = "Duration";

    public ItemSpellBook() {
        setMaxStackSize(1);
        setCreativeTab(CreativeTabHandler.TAB);
    }

    private static Item getSpellBookItem() {
        return Item.REGISTRY.getObject(new ResourceLocation(JustMagic.MODID, "spell_book"));
    }

    public static ItemStack createEmpty() {
        Item item = getSpellBookItem();
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    public static ItemStack createSpellBook(List<String> tags) {
        SpellData data = SpellValidator.calculate(tags);
        if (data == null) return ItemStack.EMPTY;
        Item item = getSpellBookItem();
        if (item == null) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(item);
        NBTTagCompound nbt = new NBTTagCompound();
        NBTTagList tagList = new NBTTagList();
        for (String tag : tags) tagList.appendTag(new NBTTagString(tag));
        nbt.setTag(KEY_TAGS, tagList);
        nbt.setFloat(KEY_MANA_COST, data.manaCost);
        nbt.setFloat(KEY_DAMAGE, data.damage);
        nbt.setInteger(KEY_DURATION, data.duration);
        stack.setTagCompound(nbt);
        return stack;
    }

    public static boolean isBlank(ItemStack stack) {
        return stack.isEmpty() || !(stack.getItem() instanceof ItemSpellBook) || !stack.hasTagCompound();
    }

    public static SpellData getSpellData(ItemStack stack) {
        if (isBlank(stack)) return null;
        NBTTagCompound nbt = stack.getTagCompound();
        if (nbt == null || !nbt.hasKey(KEY_TAGS)) return null;
        NBTTagList tagList = (NBTTagList) nbt.getTag(KEY_TAGS);
        List<String> tags = new ArrayList<>();
        for (int i = 0; i < tagList.tagCount(); i++) tags.add(tagList.getStringTagAt(i));
        return new SpellData(tags, nbt.getFloat(KEY_MANA_COST), nbt.getFloat(KEY_DAMAGE),
                nbt.getInteger(KEY_DURATION));
    }

    public static List<String> getTags(ItemStack stack) {
        if (isBlank(stack)) return new ArrayList<>();
        NBTTagList tagList = (NBTTagList) stack.getTagCompound().getTag(KEY_TAGS);
        List<String> tags = new ArrayList<>();
        for (int i = 0; i < tagList.tagCount(); i++) tags.add(tagList.getStringTagAt(i));
        return tags;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        if (isBlank(stack)) {
            tooltip.add(TextFormatting.GRAY + I18n.translateToLocal("justmagic.tooltip.empty_book"));
            return;
        }
        SpellData data = getSpellData(stack);
        if (data != null) {
            tooltip.add(TextFormatting.GRAY + NBTUtils.formatTagList(data.tags));
            tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.cost",
                    TextFormatting.AQUA + String.format("%.1f", data.manaCost) + TextFormatting.RESET + " MP"));
            tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.magic_damage",
                    TextFormatting.RED + String.format("%.1f", data.damage) + TextFormatting.RESET));
            if (data.duration > 0) {
                tooltip.add(TextFormatting.GRAY + I18n.translateToLocalFormatted("justmagic.tooltip.duration",
                        TextFormatting.GREEN + String.valueOf(data.duration) + TextFormatting.RESET + "s"));
            }
        }
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote && !isBlank(stack)) {
            SpellData data = getSpellData(stack);
            if (data != null) {
                player.sendMessage(new net.minecraft.util.text.TextComponentString(
                        TextFormatting.AQUA + I18n.translateToLocal("justmagic.message.spell") + " " +
                                TextFormatting.RESET + NBTUtils.formatTagList(data.tags) +
                                TextFormatting.GRAY + " (" + I18n.translateToLocal("justmagic.tooltip.cost") +
                                " " + String.format("%.1f", data.manaCost) + " MP)"));
            }
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}