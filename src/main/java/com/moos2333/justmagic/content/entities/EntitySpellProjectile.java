package com.moos2333.justmagic.content.entities;

import com.moos2333.justmagic.common.data.SpellData;
import com.moos2333.justmagic.common.util.ElementalHelper;
import com.moos2333.justmagic.common.util.ParticleHelper;
import com.moos2333.justmagic.content.items.ItemBattleStaff;
import com.moos2333.justmagic.content.items.ItemStaff;
import com.moos2333.justmagic.content.items.ItemWoodenStaff;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.item.ItemStack;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

import java.util.Set;

public class EntitySpellProjectile extends EntityThrowable {
    private static final DataParameter<String> ELEMENT =
            EntityDataManager.createKey(EntitySpellProjectile.class, DataSerializers.STRING);

    private SpellData spellData;
    private String element;
    private int pierceCount = 0;
    private boolean hasSplit = false;

    public EntitySpellProjectile(World world) {
        super(world);
    }

    public EntitySpellProjectile(World world, EntityLivingBase thrower, SpellData spell, String element) {
        super(world, thrower);
        this.spellData = spell;
        this.element = element;
        // 同步元素到客户端，供客户端拖尾粒子使用（原代码注册了 ELEMENT 却从未赋值）
        this.dataManager.set(ELEMENT, element == null ? "void" : element);
        setSize(0.3f, 0.3f);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        dataManager.register(ELEMENT, "void");
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        // 先做纯整数的 tick 窗口判断：split 只在 21~24 tick 生效，
        // 把廉价的比较前置可避免其余 tick 里对 tags 列表的线性扫描（均为无副作用读取，结果不变）
        if (!hasSplit && ticksExisted > 20 && ticksExisted < 25 &&
                spellData != null && spellData.tags.contains("split")) {
            splitProjectile();
        }
        if (world.isRemote && ticksExisted % 2 == 0) {
            String clientElement = dataManager.get(ELEMENT);
            if (clientElement != null && !clientElement.isEmpty()) {
                ParticleHelper.spawnCastingParticles(world, getPositionVector(), clientElement);
            }
        }
    }

    private void splitProjectile() {
        if (world.isRemote) return;
        hasSplit = true;
        EntityLivingBase thrower = getThrower();
        for (int i = 0; i < 2; i++) {
            EntitySpellProjectile child = new EntitySpellProjectile(world, thrower, spellData, element);
            child.setPosition(posX, posY, posZ);
            child.shoot(motionX * 0.8 + (i == 0 ? 0.2 : -0.2),
                    motionY * 0.8 + 0.1, motionZ * 0.8 + (i == 0 ? 0.2 : -0.2), 1.0f, 0.5f);
            child.pierceCount = this.pierceCount;
            world.spawnEntity(child);
        }
        setDead();
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        if (world.isRemote) return;
        Entity target = result.entityHit;
        if (target == null) {
            if (spellData != null && spellData.tags.contains("bounce")) {
                motionX *= -0.5;
                motionY *= -0.5;
                motionZ *= -0.5;
                return;
            }
            ParticleHelper.spawnHitFlash(world, getPositionVector(), element);
            setDead();
            return;
        }
        applyDamage(target);
    }

    private void applyDamage(Entity target) {
        if (spellData == null) return;

        float baseDamage = spellData.damage;
        float staffDamage = 0;
        float efficacy = 1.0f;

        EntityLivingBase thrower = getThrower();
        if (thrower != null) {
            ItemStack mainHand = thrower.getHeldItemMainhand();
            if (!mainHand.isEmpty()) {
                if (mainHand.getItem() instanceof ItemStaff) {
                    staffDamage = ((ItemStaff) mainHand.getItem()).getStaffBaseDamage(mainHand);
                    efficacy = ((ItemStaff) mainHand.getItem()).getEfficacy(mainHand);
                } else if (mainHand.getItem() instanceof ItemBattleStaff) {
                    staffDamage = ((ItemBattleStaff) mainHand.getItem()).getStaffBaseDamage(mainHand);
                    efficacy = ((ItemBattleStaff) mainHand.getItem()).getEfficacy(mainHand);
                } else if (mainHand.getItem() instanceof ItemWoodenStaff) {
                    staffDamage = 0;
                    efficacy = ((ItemWoodenStaff) mainHand.getItem()).getEfficacy(mainHand);
                }
            }
        }

        float damage = (baseDamage + staffDamage) * efficacy;

        if (spellData.tags.contains("projectile")) {
            damage *= 1.1f;
        }

        Set<String> targetElements = ElementalHelper.getEntityElements(target);
        float elementalBonus = ElementalHelper.getElementalBonus(element, targetElements);
        damage *= elementalBonus;

        if (spellData.tags.contains("splash")) {
            splashDamage(target, damage * 0.5f);
        }

        if (spellData.tags.contains("piercing")) {
            if (pierceCount < 2) {
                pierceCount++;
                return;
            }
        }

        if (target instanceof EntityLivingBase) {
            ((EntityLivingBase) target).attackEntityFrom(
                    DamageSource.causeIndirectMagicDamage(this, getThrower()), damage);
        }

        ParticleHelper.spawnHitFlash(world, target.getPositionVector(), element);
        setDead();
    }

    private void splashDamage(Entity target, float splashDamage) {
        for (Entity e : world.getEntitiesWithinAABB(EntityLivingBase.class,
                target.getEntityBoundingBox().grow(1.5))) {
            if (e == target || e == getThrower()) continue;
            if (e instanceof EntityLivingBase) {
                ((EntityLivingBase) e).attackEntityFrom(
                        DamageSource.causeIndirectMagicDamage(this, getThrower()), splashDamage);
            }
        }
    }
}