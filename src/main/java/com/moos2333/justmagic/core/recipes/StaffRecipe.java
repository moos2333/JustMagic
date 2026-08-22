package com.moos2333.justmagic.core.recipes;

import com.moos2333.justmagic.common.data.StaffPartRegistry;
import com.moos2333.justmagic.content.items.ItemStaff;
import com.moos2333.justmagic.core.ModItems;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.registries.IForgeRegistryEntry;

public class StaffRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
    private final boolean battle;

    public StaffRecipe(boolean battle) {
        this.battle = battle;
    }

    @Override
    public boolean matches(InventoryCrafting inv, World world) {
        return getResult(inv) != null;
    }

    @Override
    public ItemStack getCraftingResult(InventoryCrafting inv) {
        Result result = getResult(inv);
        if (result == null) return ItemStack.EMPTY;

        ItemStack output = new ItemStack(battle ? ModItems.BATTLE_STAFF_INSTANCE : ModItems.STAFF_INSTANCE);
        if (output.getItem() instanceof ItemStaff) {
            ItemStaff staff = (ItemStaff) output.getItem();
            staff.setParts(output, result.head, result.rod, "core", result.blade);
        }
        return output;
    }

    @Override
    public boolean canFit(int width, int height) {
        return width >= 3 && height >= 3;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(inv.getSizeInventory(), ItemStack.EMPTY);
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() == ModItems.CASTING_CORE_INSTANCE) {
                remaining.set(i, stack.copy());
            }
        }
        return remaining;
    }

    private Result getResult(InventoryCrafting inv) {
        if (inv.getWidth() < 3 || inv.getHeight() < 3) return null;

        ItemStack core = inv.getStackInSlot(6);
        if (core.isEmpty() || core.getItem() != ModItems.CASTING_CORE_INSTANCE) return null;

        ItemStack rodStack = inv.getStackInSlot(4);
        if (rodStack.isEmpty()) return null;
        String rod = getMaterialName(rodStack);
        if (rod == null) return null;

        ItemStack headStack = inv.getStackInSlot(2);
        if (headStack.isEmpty()) return null;
        String head = getMaterialName(headStack);
        if (head == null) return null;

        if (StaffPartRegistry.getDurability(head) <= 0 && StaffPartRegistry.getEfficacyBonus(head) == 0) {
            return null;
        }

        String blade = null;
        if (battle) {
            ItemStack blade1 = inv.getStackInSlot(1);
            if (blade1.isEmpty()) return null;
            String b1 = getMaterialName(blade1);
            if (b1 == null) return null;

            ItemStack blade2 = inv.getStackInSlot(3);
            if (blade2.isEmpty()) return null;
            String b2 = getMaterialName(blade2);
            if (b2 == null) return null;

            if (!b1.equals(b2)) return null;
            blade = b1;

            if (StaffPartRegistry.getMeleeDamage(blade) == 0 && StaffPartRegistry.getManaOnHit(blade) == 0) {
                return null;
            }
        }

        for (int i = 0; i < 9; i++) {
            if (i == 1 || i == 2 || i == 3 || i == 4 || i == 6) continue;
            if (!inv.getStackInSlot(i).isEmpty()) return null;
        }

        return new Result(head, rod, blade);
    }

    private String getMaterialName(ItemStack stack) {
        String regName = stack.getItem().getRegistryName().toString();
        if (regName.equals("minecraft:stick")) return "wood";
        if (regName.equals("minecraft:bone")) return "bone";
        if (regName.equals("minecraft:blaze_rod")) return "blaze";
        if (regName.equals("minecraft:chorus_fruit_popped")) return "ender";
        if (regName.equals("minecraft:iron_ingot")) return "iron";
        if (regName.equals("minecraft:emerald")) return "emerald";
        if (regName.equals("minecraft:gold_ingot")) return "gold";
        if (regName.equals("minecraft:diamond")) return "diamond";

        int[] ids = OreDictionary.getOreIDs(stack);
        for (int id : ids) {
            String ore = OreDictionary.getOreName(id);
            if (ore.equals("ingotIron") || ore.equals("oreIron")) return "iron";
            if (ore.equals("gemEmerald") || ore.equals("oreEmerald")) return "emerald";
            if (ore.equals("ingotGold") || ore.equals("oreGold")) return "gold";
            if (ore.equals("gemDiamond") || ore.equals("oreDiamond")) return "diamond";
            if (ore.equals("stickWood")) return "wood";
            if (ore.equals("bone")) return "bone";
            if (ore.equals("blazeRod")) return "blaze";
        }
        return null;
    }

    private static class Result {
        final String head;
        final String rod;
        final String blade;

        Result(String head, String rod, String blade) {
            this.head = head;
            this.rod = rod;
            this.blade = blade;
        }
    }
}