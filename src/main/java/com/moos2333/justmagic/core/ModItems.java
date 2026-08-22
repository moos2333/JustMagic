package com.moos2333.justmagic.core;

import com.moos2333.justmagic.JustMagic;
import com.moos2333.justmagic.content.items.*;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.registries.IForgeRegistry;

@GameRegistry.ObjectHolder(JustMagic.MODID)
public class ModItems {
    public static final ItemSpellPage SPELL_PAGE = null;
    public static final ItemSpellBook SPELL_BOOK = null;
    public static final ItemStandardStaff STAFF = null;
    public static final ItemBattleStaff BATTLE_STAFF = null;
    public static final ItemCastingCore CASTING_CORE = null;
    public static final ItemWoodenStaff WOODEN_STAFF = null;

    public static final ItemSpellPage SPELL_PAGE_INSTANCE =
            (ItemSpellPage) Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(JustMagic.MODID, "spell_page"));
    public static final ItemSpellBook SPELL_BOOK_INSTANCE =
            (ItemSpellBook) Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(JustMagic.MODID, "spell_book"));
    public static final ItemStandardStaff STAFF_INSTANCE =
            (ItemStandardStaff) Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(JustMagic.MODID, "staff"));
    public static final ItemBattleStaff BATTLE_STAFF_INSTANCE =
            (ItemBattleStaff) Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(JustMagic.MODID, "battle_staff"));
    public static final ItemCastingCore CASTING_CORE_INSTANCE =
            (ItemCastingCore) Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(JustMagic.MODID, "casting_core"));
    public static final ItemWoodenStaff WOODEN_STAFF_INSTANCE =
            (ItemWoodenStaff) Item.REGISTRY.getObject(new net.minecraft.util.ResourceLocation(JustMagic.MODID, "wooden_staff"));

    public static void init() {}

    @Mod.EventBusSubscriber(modid = JustMagic.MODID)
    public static class Registration {
        @SubscribeEvent
        public static void registerItems(RegistryEvent.Register<Item> event) {
            IForgeRegistry<Item> reg = event.getRegistry();
            reg.register(new ItemSpellPage().setRegistryName("spell_page").setTranslationKey(JustMagic.MODID + ".spell_page"));
            reg.register(new ItemSpellBook().setRegistryName("spell_book").setTranslationKey(JustMagic.MODID + ".spell_book"));
            reg.register(new ItemStandardStaff().setRegistryName("staff").setTranslationKey(JustMagic.MODID + ".staff"));
            reg.register(new ItemBattleStaff().setRegistryName("battle_staff").setTranslationKey(JustMagic.MODID + ".battle_staff"));
            reg.register(new ItemCastingCore().setRegistryName("casting_core").setTranslationKey(JustMagic.MODID + ".casting_core"));
            reg.register(new ItemWoodenStaff().setRegistryName("wooden_staff").setTranslationKey(JustMagic.MODID + ".wooden_staff"));
        }

        @SubscribeEvent
        public static void registerModels(ModelRegistryEvent event) {
            model("spell_page");
            model("spell_book");
            model("staff");
            model("battle_staff");
            model("casting_core");
            model("wooden_staff");
        }

        private static void model(String name) {
            ModelLoader.setCustomModelResourceLocation(Item.REGISTRY.getObject(
                            new net.minecraft.util.ResourceLocation(JustMagic.MODID, name)), 0,
                    new ModelResourceLocation(JustMagic.MODID + ":" + name, "inventory"));
        }
    }
}