package com.moos2333.justmagic.core.recipes;

import com.moos2333.justmagic.JustMagic;
import com.moos2333.justmagic.api.IModularStaff;
import com.moos2333.justmagic.common.data.StaffMaterialRegistry;
import com.moos2333.justmagic.common.data.StaffPartRegistry;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.registries.IForgeRegistryEntry;

public class StaffRecipe extends IForgeRegistryEntry.Impl<IRecipe> implements IRecipe {
    private final boolean battle;

    private static Item getStaff() {
        return Item.REGISTRY.getObject(new ResourceLocation(JustMagic.MODID, "staff"));
    }

    private static Item getBattleStaff() {
        return Item.REGISTRY.getObject(new ResourceLocation(JustMagic.MODID, "battle_staff"));
    }

    private static Item getCastingCore() {
        return Item.REGISTRY.getObject(new ResourceLocation(JustMagic.MODID, "casting_core"));
    }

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

        Item outputItem = battle ? getBattleStaff() : getStaff();
        ItemStack output = new ItemStack(outputItem);
        if (output.getItem() instanceof IModularStaff) {
            IModularStaff modular = (IModularStaff) output.getItem();
            modular.setParts(output, result.head, result.rod, "core", result.blade);
        }
        return output;
    }

    @Override
    public boolean canFit(int width, int height) {
        return width == 3 && height == 3;
    }

    @Override
    public ItemStack getRecipeOutput() {
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(InventoryCrafting inv) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(inv.getSizeInventory(), ItemStack.EMPTY);
        Item castingCoreItem = getCastingCore();
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!stack.isEmpty() && stack.getItem() == castingCoreItem) {
                remaining.set(i, stack.copy());
            }
        }
        return remaining;
    }

    private Result getResult(InventoryCrafting inv) {
        if (inv.getWidth() != 3 || inv.getHeight() != 3) return null;

        ItemStack core = inv.getStackInSlot(6);
        if (core.isEmpty() || core.getItem() != getCastingCore()) return null;

        ItemStack rodStack = inv.getStackInSlot(4);
        if (rodStack.isEmpty()) return null;
        String rod = StaffMaterialRegistry.getMaterial(rodStack);
        if (rod == null) return null;

        ItemStack headStack = inv.getStackInSlot(2);
        if (headStack.isEmpty()) return null;
        String head = StaffMaterialRegistry.getMaterial(headStack);
        if (head == null) return null;

        if (StaffPartRegistry.getDurability(head) <= 0 && StaffPartRegistry.getEfficacyBonus(head) == 0) {
            return null;
        }

        ItemStack blade1 = inv.getStackInSlot(1);
        ItemStack blade2 = inv.getStackInSlot(3);

        if (battle) {
            if (blade1.isEmpty() || blade2.isEmpty()) return null;
            String b1 = StaffMaterialRegistry.getMaterial(blade1);
            String b2 = StaffMaterialRegistry.getMaterial(blade2);
            if (b1 == null || b2 == null || !b1.equals(b2)) return null;
            if (StaffPartRegistry.getMeleeDamage(b1) == 0 && StaffPartRegistry.getManaOnHit(b1) == 0) return null;
            for (int i = 0; i < 9; i++) {
                if (i == 1 || i == 2 || i == 3 || i == 4 || i == 6) continue;
                if (!inv.getStackInSlot(i).isEmpty()) return null;
            }
            return new Result(head, rod, b1);
        } else {
            if (!blade1.isEmpty() || !blade2.isEmpty()) return null;
            for (int i = 0; i < 9; i++) {
                if (i == 1 || i == 2 || i == 3 || i == 4 || i == 6) continue;
                if (!inv.getStackInSlot(i).isEmpty()) return null;
            }
            return new Result(head, rod, null);
        }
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