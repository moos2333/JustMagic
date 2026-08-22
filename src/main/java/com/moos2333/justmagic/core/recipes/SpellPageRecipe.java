package com.moos2333.justmagic.core.recipes;

import com.moos2333.justmagic.content.items.ItemSpellPage;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

import java.util.HashMap;
import java.util.Map;

public class SpellPageRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {

    private static final Map<Item, String> MATERIAL_TO_TAG = new HashMap<>();

    static {
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:blaze_powder"), "fire");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:snowball"), "water");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:feather"), "wind");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:dirt"), "earth");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:glowstone_dust"), "light");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:obsidian"), "dark");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:diamond"), "void");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:clay_ball"), "sphere");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:flint"), "bolt");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:arrow"), "bolt");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:gold_nugget"), "self");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:redstone"), "efficient");
        MATERIAL_TO_TAG.put(Item.getByNameOrId("minecraft:gunpowder"), "scatter");
    }

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        return getResult(inv) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        Result result = getResult(inv);
        if (result == null) return ItemStack.EMPTY;
        return ItemSpellPage.create(result.tag);
    }

    @Override
    public boolean canFit(int width, int height) {
        return width >= 1 && height >= 1 && width <= 3 && height <= 3;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return ItemSpellPage.create("earth");
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv) {
        return NonNullList.withSize(inv.getSizeInventory(), ItemStack.EMPTY);
    }

    private Result getResult(InventoryCrafting inv) {
        ItemStack foundBook = ItemStack.EMPTY;
        ItemStack foundMaterial = ItemStack.EMPTY;
        int width = inv.getWidth();
        int height = inv.getHeight();

        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty()) continue;

            if (stack.getItem() instanceof ItemSpellPage && !ItemSpellPage.hasTag(stack)) {
                if (!foundBook.isEmpty()) return null;
                foundBook = stack;
            } else {
                String tag = MATERIAL_TO_TAG.get(stack.getItem());
                if (tag == null) return null;
                if (!foundMaterial.isEmpty()) return null;
                foundMaterial = stack;
            }
        }

        if (foundBook.isEmpty() || foundMaterial.isEmpty()) return null;
        return new Result(MATERIAL_TO_TAG.get(foundMaterial.getItem()));
    }

    private static class Result {
        final String tag;
        Result(String tag) { this.tag = tag; }
    }
}