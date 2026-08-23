package com.moos2333.justmagic.core.recipes;

import com.moos2333.justmagic.JustMagic;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SpellPageRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {

    private static final Map<String, List<ItemStack>> MATERIALS_TO_TAG = new HashMap<>();

    static {
        MATERIALS_TO_TAG.put("fire", toStacks("minecraft:blaze_powder"));
        MATERIALS_TO_TAG.put("water", toStacks("minecraft:snowball"));
        MATERIALS_TO_TAG.put("wind", toStacks("minecraft:feather"));
        MATERIALS_TO_TAG.put("earth", toStacks("minecraft:dirt"));
        MATERIALS_TO_TAG.put("light", toStacks("minecraft:glowstone_dust"));
        MATERIALS_TO_TAG.put("dark", toStacks("minecraft:obsidian"));
        MATERIALS_TO_TAG.put("void", toStacks("minecraft:diamond"));
        MATERIALS_TO_TAG.put("sphere", toStacks("minecraft:clay_ball"));
        MATERIALS_TO_TAG.put("bolt", toStacks("minecraft:flint", "minecraft:arrow"));
        MATERIALS_TO_TAG.put("projectile", toStacks("minecraft:arrow"));
        MATERIALS_TO_TAG.put("ray", toStacks("minecraft:glowstone_dust"));
        MATERIALS_TO_TAG.put("self", toStacks("minecraft:gold_nugget"));
        MATERIALS_TO_TAG.put("efficient", toStacks("minecraft:redstone"));
        MATERIALS_TO_TAG.put("scatter", toStacks("minecraft:gunpowder", "minecraft:arrow"));
        MATERIALS_TO_TAG.put("splash", toStacks("minecraft:gunpowder", "minecraft:iron_ingot"));
        MATERIALS_TO_TAG.put("bounce", toStacks("minecraft:slime_ball", "minecraft:arrow"));
        MATERIALS_TO_TAG.put("split", toStacks("minecraft:ender_pearl", "minecraft:arrow"));
        MATERIALS_TO_TAG.put("overclock", toStacks("minecraft:redstone", "minecraft:gunpowder"));
        MATERIALS_TO_TAG.put("double", toStacks("minecraft:redstone", "minecraft:arrow", "minecraft:arrow"));
        MATERIALS_TO_TAG.put("homing", toStacks("minecraft:ender_pearl", "minecraft:feather"));
        MATERIALS_TO_TAG.put("piercing", toStacks("minecraft:iron_ingot", "minecraft:arrow"));
        MATERIALS_TO_TAG.put("siphon", toStacks("minecraft:golden_apple", "minecraft:arrow"));
        MATERIALS_TO_TAG.put("amplify", toStacks("minecraft:golden_apple", "minecraft:book"));
    }

    private static List<ItemStack> toStacks(String... registryNames) {
        List<ItemStack> stacks = new ArrayList<>();
        for (String name : registryNames) {
            Item item = Item.REGISTRY.getObject(new ResourceLocation(name));
            if (item != null) stacks.add(new ItemStack(item, 1));
        }
        return stacks;
    }

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        return getResult(inv) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        Result result = getResult(inv);
        return result == null ? ItemStack.EMPTY : ItemSpellPage.create(result.tag);
    }

    @Override
    public boolean canFit(int width, int height) {
        return true;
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
        List<ItemStack> foundMaterials = null;

        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof ItemSpellPage && !ItemSpellPage.hasTag(stack)) {
                if (!foundBook.isEmpty()) return null;
                foundBook = stack;
            } else {
                if (foundMaterials == null) foundMaterials = new ArrayList<>(1);
                foundMaterials.add(stack);
            }
        }

        if (foundBook.isEmpty() || foundMaterials == null || foundMaterials.isEmpty()) return null;

        int size = foundMaterials.size();
        for (Map.Entry<String, List<ItemStack>> entry : MATERIALS_TO_TAG.entrySet()) {
            List<ItemStack> required = entry.getValue();
            if (required.size() != size) continue;

            boolean match = true;
            for (ItemStack req : required) {
                boolean found = false;
                for (ItemStack actual : foundMaterials) {
                    if (ItemStack.areItemsEqual(req, actual)) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    match = false;
                    break;
                }
            }
            if (match) return new Result(entry.getKey());
        }
        return null;
    }

    private static class Result {
        final String tag;
        Result(String tag) { this.tag = tag; }
    }
}