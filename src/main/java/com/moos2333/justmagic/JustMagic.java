package com.moos2333.justmagic;

import com.moos2333.justmagic.client.ClientHandler;
import com.moos2333.justmagic.common.config.ModConfig;
import com.moos2333.justmagic.core.ModEnchantments;
import com.moos2333.justmagic.core.ModEntities;
import com.moos2333.justmagic.core.ModItems;
import com.moos2333.justmagic.core.ModRecipes;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION)
public class JustMagic {
    public static final String MODID = Tags.MOD_ID;
    public static final String NAME = Tags.MOD_NAME;
    public static final String VERSION = Tags.VERSION;

    @Mod.Instance
    public static JustMagic instance;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModConfig.init(event.getSuggestedConfigurationFile());
        ModItems.init();
        ModEntities.init();
        ModEnchantments.init();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        ModRecipes.init();
        if (event.getSide().isClient()) {
            ClientHandler.registerEntityRenderers();
        }
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
    }
}