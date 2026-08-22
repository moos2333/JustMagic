package com.moos2333.justmagic.common.util;

import com.moos2333.justmagic.common.config.ModConfig;

public class SpellMath {
    public static float calculateDamage(float base, float shapeMod, float behaviorMod, float elementMod) {
        return base * shapeMod * behaviorMod * elementMod;
    }

    public static float calculateManaCost(float base, float behaviorMultiplier, int extraCost) {
        float cost = base * behaviorMultiplier + extraCost;
        return Math.max(ModConfig.baseManaCost, cost);
    }

    public static int calculateDuration(int base, boolean isLight, boolean hasAmplify) {
        int duration = base;
        if (isLight) duration *= 2;
        if (hasAmplify) duration += ModConfig.amplifyDurationBonus;
        return duration;
    }

    public static int calculateDurability(int headDur, int bladeDur, boolean isBattle) {
        if (!isBattle) return Math.max(1, headDur);
        return Math.max(1, (headDur + bladeDur) / 2);
    }

    public static float calculateManaRegen(float base, int manaStealLevel, boolean hasCharge, boolean inCombat) {
        float regen = base + manaStealLevel * 2;
        if (hasCharge && !inCombat) regen *= 2;
        return regen;
    }

    public static float calculateMaxMana(float base, float headBonus, int expansionLevel) {
        return base + headBonus + expansionLevel * 25;
    }

    public static float calculateEfficacy(float base, int potencyLevel, int expAmpLevel) {
        float result = base + potencyLevel * 0.05f;
        if (expAmpLevel > 0) result += 0.25f;
        return result;
    }

    public static float calculateFinalDamage(float spellBase, float staffBase, float shapeMod,
                                             float behaviorMod, float elementBonus, float efficacy) {
        return (spellBase + staffBase) * shapeMod * behaviorMod * elementBonus * efficacy;
    }
}