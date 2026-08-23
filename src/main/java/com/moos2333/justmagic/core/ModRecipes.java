package com.moos2333.justmagic.core;

import com.moos2333.justmagic.JustMagic;
import com.moos2333.justmagic.core.recipes.BindSpellRecipe;
import com.moos2333.justmagic.core.recipes.SpellBookRecipe;
import com.moos2333.justmagic.core.recipes.SpellPageRecipe;
import com.moos2333.justmagic.core.recipes.StaffRecipe;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistry;

@Mod.EventBusSubscriber(modid = JustMagic.MODID)
public class ModRecipes {
    public static void init() {}

    @SubscribeEvent
    public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
        IForgeRegistry<IRecipe> reg = event.getRegistry();
        reg.register(new SpellPageRecipe().setRegistryName(new ResourceLocation(JustMagic.MODID, "spell_page_tag")));
        reg.register(new SpellBookRecipe().setRegistryName(new ResourceLocation(JustMagic.MODID, "spell_book_craft")));
        reg.register(new StaffRecipe(false).setRegistryName(new ResourceLocation(JustMagic.MODID, "staff")));
        reg.register(new StaffRecipe(true).setRegistryName(new ResourceLocation(JustMagic.MODID, "battle_staff")));
        reg.register(new BindSpellRecipe().setRegistryName(new ResourceLocation(JustMagic.MODID, "bind_spell")));
    }
}