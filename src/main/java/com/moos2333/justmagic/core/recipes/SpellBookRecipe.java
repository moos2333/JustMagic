package com.moos2333.justmagic.core.recipes;

import com.moos2333.justmagic.JustMagic;
import com.moos2333.justmagic.common.data.SpellData;
import com.moos2333.justmagic.common.util.SpellValidator;
import com.moos2333.justmagic.content.items.ItemSpellBook;
import com.moos2333.justmagic.content.items.ItemSpellPage;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.ArrayList;
import java.util.List;

public class SpellBookRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {

    private static Item getSpellBook() {
        return Item.REGISTRY.getObject(new ResourceLocation(JustMagic.MODID, "spell_book"));
    }

    private static Item getSpellPage() {
        return Item.REGISTRY.getObject(new ResourceLocation(JustMagic.MODID, "spell_page"));
    }

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        return getResult(inv) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        Result r = getResult(inv);
        if (r == null) return ItemStack.EMPTY;
        return ItemSpellBook.createSpellBook(r.tags);
    }

    @Override
    public boolean canFit(int width, int height) {
        return width * height >= 2 && width <= 3 && height <= 3;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv) {
        return NonNullList.withSize(inv.getSizeInventory(), ItemStack.EMPTY);
    }

    private Result getResult(InventoryCrafting inv) {
        ItemStack book = ItemStack.EMPTY;
        List<ItemStack> pages = new ArrayList<>();

        Item spellBookItem = getSpellBook();
        Item spellPageItem = getSpellPage();

        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() == spellBookItem && ItemSpellBook.isBlank(stack)) {
                if (!book.isEmpty()) return null;
                book = stack;
            } else if (stack.getItem() == spellPageItem && ItemSpellPage.hasTag(stack)) {
                pages.add(stack);
            } else {
                return null;
            }
        }

        if (book.isEmpty() || pages.isEmpty() || pages.size() > 4) return null;

        List<String> tags = new ArrayList<>();
        for (ItemStack page : pages) {
            String tag = ItemSpellPage.getTag(page);
            if (tag != null) tags.add(tag);
        }

        SpellData data = SpellValidator.calculate(tags);
        if (data == null) return null;

        return new Result(tags);
    }

    private static class Result {
        final List<String> tags;
        Result(List<String> tags) { this.tags = tags; }
    }
}