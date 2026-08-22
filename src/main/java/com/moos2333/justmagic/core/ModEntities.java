package com.moos2333.justmagic.core;

import com.moos2333.justmagic.JustMagic;
import com.moos2333.justmagic.content.entities.EntitySpellProjectile;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.registry.EntityRegistry;

@Mod.EventBusSubscriber(modid = JustMagic.MODID)
public class ModEntities {
    public static void init() {
        EntityRegistry.registerModEntity(new ResourceLocation(JustMagic.MODID, "spell_projectile"),
                EntitySpellProjectile.class, "spell_projectile", 1, JustMagic.instance, 64, 1, true);
    }
}