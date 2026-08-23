package com.moos2333.justmagic.core.recipes;

import com.moos2333.justmagic.api.ISpellCaster;
import com.moos2333.justmagic.content.items.ItemSpellBook;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

public class BindSpellRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        return getResult(inv) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        Result result = getResult(inv);
        if (result == null) return ItemStack.EMPTY;

        ItemStack staff = result.staff.copy();
        if (staff.getItem() instanceof ISpellCaster) {
            ((ISpellCaster) staff.getItem()).bindSpell(staff, result.spell);
        }
        return staff;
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
        ItemStack foundStaff = ItemStack.EMPTY;
        ItemStack foundBook = ItemStack.EMPTY;

        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty()) continue;

            if (stack.getItem() instanceof ISpellCaster) {
                if (!foundStaff.isEmpty()) return null;
                foundStaff = stack;
            } else if (stack.getItem() instanceof ItemSpellBook && !ItemSpellBook.isBlank(stack)) {
                if (!foundBook.isEmpty()) return null;
                foundBook = stack;
            } else {
                return null;
            }
        }

        if (foundStaff.isEmpty() || foundBook.isEmpty()) return null;

        return new Result(foundStaff, ItemSpellBook.getSpellData(foundBook));
    }

    private static class Result {
        final ItemStack staff;
        final com.moos2333.justmagic.common.data.SpellData spell;

        Result(ItemStack staff, com.moos2333.justmagic.common.data.SpellData spell) {
            this.staff = staff;
            this.spell = spell;
        }
    }
}