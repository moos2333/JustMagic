package com.moos2333.justmagic.core;

import com.moos2333.justmagic.JustMagic;
import com.moos2333.justmagic.content.items.ItemSpellPage;
import com.moos2333.justmagic.core.recipes.SpellBookRecipe;
import com.moos2333.justmagic.core.recipes.StaffRecipe;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistry;

@Mod.EventBusSubscriber(modid = JustMagic.MODID)
public class ModRecipes {
    public static void init() {}

    private static final Ingredient INK_SAC = Ingredient.fromStacks(new ItemStack(Items.DYE, 1, 0));
    private static final Ingredient LAPIS = Ingredient.fromStacks(new ItemStack(Items.DYE, 1, 4));

    @SubscribeEvent
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        IForgeRegistry<IRecipe> reg = event.getRegistry();

        reg.register(new ShapelessRecipes(JustMagic.MODID,
                new ItemStack(ModItems.CASTING_CORE, 1),
                NonNullList.from(Ingredient.EMPTY,
                        Ingredient.fromItem(Items.REDSTONE),
                        LAPIS,
                        Ingredient.fromItem(Items.IRON_INGOT)
                )
        ).setRegistryName(new ResourceLocation(JustMagic.MODID, "casting_core")));

        reg.register(new ShapelessRecipes(JustMagic.MODID,
                new ItemStack(ModItems.SPELL_PAGE, 2),
                NonNullList.from(Ingredient.EMPTY,
                        Ingredient.fromItem(Items.PAPER),
                        INK_SAC,
                        Ingredient.fromItem(Items.FEATHER)
                )
        ).setRegistryName(new ResourceLocation(JustMagic.MODID, "blank_spell_page")));

        reg.register(new ShapelessRecipes(JustMagic.MODID,
                new ItemStack(ModItems.SPELL_BOOK, 1),
                NonNullList.from(Ingredient.EMPTY,
                        Ingredient.fromItem(Items.BOOK),
                        LAPIS,
                        LAPIS,
                        LAPIS
                )
        ).setRegistryName(new ResourceLocation(JustMagic.MODID, "blank_spell_book")));

        registerTagRecipe(reg, "fire", Items.BLAZE_POWDER);
        registerTagRecipe(reg, "water", Items.SNOWBALL);
        registerTagRecipe(reg, "wind", Items.FEATHER);
        registerTagRecipe(reg, "earth", Item.getItemFromBlock(Blocks.DIRT));
        registerTagRecipe(reg, "light", Items.GLOWSTONE_DUST);
        registerTagRecipe(reg, "dark", Item.getItemFromBlock(Blocks.OBSIDIAN));
        registerTagRecipe(reg, "void", Items.DIAMOND);
        registerTagRecipe(reg, "sphere", Items.CLAY_BALL);
        registerTagRecipe(reg, "bolt", Items.FLINT);
        registerTagRecipe(reg, "projectile", Items.ARROW);
        registerTagRecipe(reg, "ray", Items.GLOWSTONE_DUST);
        registerTagRecipe(reg, "self", Items.GOLD_NUGGET);
        registerTagRecipe(reg, "efficient", Items.REDSTONE);
        registerTagRecipe(reg, "scatter", Items.GUNPOWDER, Items.ARROW);
        registerTagRecipe(reg, "splash", Items.GUNPOWDER, Items.IRON_INGOT);
        registerTagRecipe(reg, "bounce", Items.SLIME_BALL, Items.ARROW);
        registerTagRecipe(reg, "split", Items.ENDER_PEARL, Items.ARROW);
        registerTagRecipe(reg, "overclock", Items.REDSTONE, Items.GUNPOWDER);
        registerTagRecipe(reg, "double", Items.REDSTONE, Items.ARROW, Items.ARROW);
        registerTagRecipe(reg, "homing", Items.ENDER_PEARL, Items.FEATHER);
        registerTagRecipe(reg, "piercing", Items.IRON_INGOT, Items.ARROW);
        registerTagRecipe(reg, "siphon", Items.GOLDEN_APPLE, Items.ARROW);
        registerTagRecipe(reg, "amplify", Items.GOLDEN_APPLE, Items.BOOK);

        reg.register(new SpellBookRecipe().setRegistryName(new ResourceLocation(JustMagic.MODID, "spell_book_craft")));
        reg.register(new StaffRecipe(false).setRegistryName(new ResourceLocation(JustMagic.MODID, "staff")));
        reg.register(new StaffRecipe(true).setRegistryName(new ResourceLocation(JustMagic.MODID, "battle_staff")));
    }

    private static void registerTagRecipe(IForgeRegistry<IRecipe> reg, String tag, Object... ingredients) {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(Ingredient.fromItem(ModItems.SPELL_PAGE));
        for (Object obj : ingredients) {
            if (obj instanceof Item) {
                list.add(Ingredient.fromItem((Item) obj));
            }
        }
        ShapelessRecipes recipe = new ShapelessRecipes(JustMagic.MODID, ItemSpellPage.create(tag), list);
        recipe.setRegistryName(new ResourceLocation(JustMagic.MODID, "tag_" + tag));
        reg.register(recipe);
    }
}