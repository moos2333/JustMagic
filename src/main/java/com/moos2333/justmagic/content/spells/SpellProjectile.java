package com.moos2333.justmagic.content.spells;

import com.moos2333.justmagic.api.ISpellEffect;
import com.moos2333.justmagic.common.data.SpellData;
import com.moos2333.justmagic.common.util.ParticleHelper;
import com.moos2333.justmagic.content.entities.EntitySpellProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SpellProjectile implements ISpellEffect {
    public static final SpellProjectile INSTANCE = new SpellProjectile();

    @Override
    public void execute(World world, EntityPlayer caster, SpellData spell, String element) {
        if (world.isRemote) return;
        float speed = 1.5f;
        float inaccuracy = 1.0f;

        if (spell.tags.contains("scatter")) {
            for (int i = -1; i <= 1; i++) {
                EntitySpellProjectile p = new EntitySpellProjectile(world, caster, spell, element);
                p.shoot(caster, caster.rotationPitch, caster.rotationYaw + i * 8, 0, speed, inaccuracy);
                world.spawnEntity(p);
            }
            return;
        }

        if (spell.tags.contains("double")) {
            for (int i = -1; i <= 1; i += 2) {
                EntitySpellProjectile p = new EntitySpellProjectile(world, caster, spell, element);
                p.shoot(caster, caster.rotationPitch, caster.rotationYaw + i * 2, 0, speed, inaccuracy);
                world.spawnEntity(p);
            }
            return;
        }

        EntitySpellProjectile p = new EntitySpellProjectile(world, caster, spell, element);
        p.shoot(caster, caster.rotationPitch, caster.rotationYaw, 0, speed, inaccuracy);
        world.spawnEntity(p);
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