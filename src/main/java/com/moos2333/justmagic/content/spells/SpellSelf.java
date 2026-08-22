package com.moos2333.justmagic.content.spells;

import com.moos2333.justmagic.api.ISpellEffect;
import com.moos2333.justmagic.common.data.SpellData;
import com.moos2333.justmagic.common.util.ParticleHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SpellSelf implements ISpellEffect {
    public static final SpellSelf INSTANCE = new SpellSelf();

    @Override
    public void execute(World world, EntityPlayer caster, SpellData spell, String element) {
        if (world.isRemote || element == null) return;
        int duration = spell.duration * 20;
        switch (element) {
            case "earth":
                caster.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, duration, 0));
                break;
            case "fire":
                caster.addPotionEffect(new PotionEffect(MobEffects.STRENGTH, duration, 0));
                break;
            case "water":
                caster.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, duration, 0));
                break;
            case "wind":
                caster.addPotionEffect(new PotionEffect(MobEffects.SPEED, duration, 0));
                break;
            case "light":
                caster.addPotionEffect(new PotionEffect(MobEffects.NIGHT_VISION, duration, 0));
                break;
            case "dark":
                caster.addPotionEffect(new PotionEffect(MobEffects.INVISIBILITY, duration, 0));
                break;
            default:
                break;
        }
    }

    @Override
    public void spawnCastingParticles(World world, EntityPlayer caster, String element) {
        ParticleHelper.spawnCastingParticles(world, caster.getPositionVector().add(0, 1.6, 0), element);
    }

    @Override
    public void spawnHitParticles(World world, Vec3d pos, String element) {
        ParticleHelper.spawnHitFlash(world, pos, element);
    }
}