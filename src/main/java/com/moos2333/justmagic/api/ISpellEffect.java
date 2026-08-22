package com.moos2333.justmagic.api;

import com.moos2333.justmagic.common.data.SpellData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public interface ISpellEffect {
    void execute(World world, EntityPlayer caster, SpellData spell, String element);
    void spawnCastingParticles(World world, EntityPlayer caster, String element);
    void spawnHitParticles(World world, Vec3d pos, String element);
}