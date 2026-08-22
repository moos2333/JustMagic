package com.moos2333.justmagic.content.items;

import com.moos2333.justmagic.common.util.NBTUtils;
import com.moos2333.justmagic.core.CreativeTabHandler;
import com.moos2333.justmagic.core.ModItems;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class ItemSpellPage extends Item {
    public static final String TAG_KEY = "Tag";

    public ItemSpellPage() {
        setMaxStackSize(16);
        setCreativeTab(CreativeTabHandler.TAB);
    }

    public static ItemStack create(String tag) {
        ItemStack stack = new ItemStack(ModItems.SPELL_PAGE_INSTANCE);
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setString(TAG_KEY, tag);
        stack.setTagCompound(nbt);
        return stack;
    }

    public static String getTag(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ItemSpellPage)) return null;
        return stack.hasTagCompound() ? stack.getTagCompound().getString(TAG_KEY) : null;
    }

    public static boolean hasTag(ItemStack stack) {
        return getTag(stack) != null;
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        String tag = getTag(stack);
        if (tag != null) {
            tooltip.add(TextFormatting.GRAY + "✦ " + TextFormatting.RESET + NBTUtils.getTagDisplay(tag));
        } else {
            tooltip.add(TextFormatting.DARK_GRAY + "Empty");
        }
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        String tag = getTag(stack);
        if (tag != null) {
            return net.minecraft.util.text.translation.I18n.translateToLocal("item.justmagic.spell_page.named")
                    .replace("%s", NBTUtils.getTagDisplay(tag));
        }
        return super.getItemStackDisplayName(stack);
    }
}