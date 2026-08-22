package com.moos2333.justmagic.common.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import java.util.*;

public class ElementalHelper {
    private static final Map<Class<?>, Set<String>> ENTITY_ELEMENTS = new HashMap<>();

    static {
        for (Class<?> cls : new Class<?>[]{
                EntityZombie.class, EntitySkeleton.class, EntityWitherSkeleton.class,
                EntityStray.class, EntityHusk.class,
                EntityZombieVillager.class,
                EntityWither.class, EntityPigZombie.class
        }) ENTITY_ELEMENTS.put(cls, new HashSet<>(Collections.singleton("dark")));
        for (Class<?> cls : new Class<?>[]{
                EntityBlaze.class, EntityMagmaCube.class, EntityGhast.class, EntityDragon.class
        }) ENTITY_ELEMENTS.put(cls, new HashSet<>(Collections.singleton("fire")));
        for (Class<?> cls : new Class<?>[]{
                EntitySquid.class, EntityWaterMob.class, EntityGuardian.class, EntityElderGuardian.class
        }) ENTITY_ELEMENTS.put(cls, new HashSet<>(Collections.singleton("water")));
        for (Class<?> cls : new Class<?>[]{
                EntityEnderman.class, EntityEndermite.class, EntityShulker.class
        }) ENTITY_ELEMENTS.put(cls, new HashSet<>(Collections.singleton("void")));
    }

    public static Set<String> getEntityElements(Entity entity) {
        if (entity == null) return Collections.emptySet();
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            Set<String> result = new HashSet<>();
            if (player.isPotionActive(MobEffects.FIRE_RESISTANCE)) result.add("fire");
            if (player.isPotionActive(MobEffects.WATER_BREATHING)) result.add("water");
            return result;
        }
        Set<String> result = new HashSet<>();
        for (Map.Entry<Class<?>, Set<String>> entry : ENTITY_ELEMENTS.entrySet()) {
            if (entry.getKey().isAssignableFrom(entity.getClass())) {
                result.addAll(entry.getValue());
            }
        }
        return result;
    }

    public static float getElementalBonus(String attacker, Set<String> targetElements) {
        if (attacker == null || targetElements == null || targetElements.isEmpty()) return 1.0f;
        if (attacker.equals("void") || targetElements.contains("void")) return 1.0f;
        List<Float> bonuses = new ArrayList<>();
        for (String target : targetElements) {
            float bonus = getSingleBonus(attacker, target);
            if (bonus > 1.0f) bonuses.add(bonus);
        }
        if (bonuses.isEmpty()) return 1.0f;
        float total = 0;
        for (float b : bonuses) total += b;
        float avg = total / bonuses.size();
        float result = 1.0f + (avg - 1.0f) * (1.0f / bonuses.size());
        return Math.min(Math.max(result, 1.10f), 1.50f);
    }

    private static float getSingleBonus(String attacker, String target) {
        if (attacker.equals("earth") && target.equals("water")) return 1.30f;
        if (attacker.equals("water") && target.equals("fire")) return 1.30f;
        if (attacker.equals("fire") && target.equals("wind")) return 1.30f;
        if (attacker.equals("wind") && target.equals("earth")) return 1.30f;
        if (attacker.equals("light") && target.equals("dark")) return 1.30f;
        if (attacker.equals("dark") && target.equals("light")) return 1.30f;
        return 1.0f;
    }

    public static boolean isDebuffImmune(String attacker, Set<String> targetElements) {
        if (attacker == null || targetElements == null) return false;
        for (String target : targetElements) {
            if (attacker.equals("earth") && target.equals("water")) return true;
            if (attacker.equals("water") && target.equals("fire")) return true;
            if (attacker.equals("fire") && target.equals("wind")) return true;
            if (attacker.equals("wind") && target.equals("earth")) return true;
            if (attacker.equals("light") && target.equals("dark")) return true;
            if (attacker.equals("dark") && target.equals("light")) return true;
        }
        return false;
    }

    public static String getPrimaryElement(Entity entity) {
        Set<String> elements = getEntityElements(entity);
        if (elements.isEmpty()) return null;
        for (String e : elements) if (!e.equals("void")) return e;
        return elements.iterator().next();
    }
}