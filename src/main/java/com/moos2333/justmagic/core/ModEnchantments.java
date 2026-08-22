package com.moos2333.justmagic.core;

import com.moos2333.justmagic.JustMagic;
import com.moos2333.justmagic.content.enchantments.*;
import net.minecraft.enchantment.Enchantment;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = JustMagic.MODID)
public class ModEnchantments {
    public static Enchantment EXPANSION;
    public static Enchantment POTENCY;
    public static Enchantment MANA_STEAL;
    public static Enchantment BLADE;
    public static Enchantment CHARGE;
    public static Enchantment MAGIC_BLADE;
    public static Enchantment EXPERIENCE_AMPLIFIER;

    public static void init() {}

    @SubscribeEvent
    public static void register(RegistryEvent.Register<Enchantment> event) {
        EXPANSION = new EnchantmentExpansion();
        POTENCY = new EnchantmentPotency();
        MANA_STEAL = new EnchantmentManaSteal();
        BLADE = new EnchantmentBlade();
        CHARGE = new EnchantmentCharge();
        MAGIC_BLADE = new EnchantmentMagicBlade();
        EXPERIENCE_AMPLIFIER = new EnchantmentExperienceAmplifier();
        event.getRegistry().registerAll(EXPANSION, POTENCY, MANA_STEAL, BLADE, CHARGE, MAGIC_BLADE, EXPERIENCE_AMPLIFIER);
    }
}