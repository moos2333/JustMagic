package com.moos2333.justmagic.common.util;

import com.moos2333.justmagic.common.config.ModConfig;
import com.moos2333.justmagic.common.data.SpellData;
import java.util.*;

public class SpellValidator {
    private static final Set<String> ELEMENTS = new HashSet<>(Arrays.asList(
            "earth", "fire", "water", "wind", "light", "dark", "void"));
    private static final Set<String> SHAPES = new HashSet<>(Arrays.asList("sphere", "bolt"));
    private static final Set<String> BEHAVIORS = new HashSet<>(Arrays.asList("projectile", "ray", "self"));
    private static final Set<String> EXTRAS = new HashSet<>(Arrays.asList(
            "efficient", "scatter", "splash", "bounce", "split", "overclock",
            "double", "homing", "piercing", "siphon", "amplify"));

    private static final Map<String, Integer> EXTRA_COST = new HashMap<>();
    static {
        EXTRA_COST.put("efficient", -5); EXTRA_COST.put("scatter", 10);
        EXTRA_COST.put("splash", 10); EXTRA_COST.put("bounce", 5);
        EXTRA_COST.put("split", 5); EXTRA_COST.put("overclock", 5);
        EXTRA_COST.put("double", 10); EXTRA_COST.put("homing", 5);
        EXTRA_COST.put("piercing", 5); EXTRA_COST.put("siphon", 5);
        EXTRA_COST.put("amplify", 10);
    }

    private static final Map<String, Float> DAMAGE_MOD = new HashMap<>();
    static {
        DAMAGE_MOD.put("sphere", 1.15f);
        DAMAGE_MOD.put("bolt", 1.0f);
    }

    public static ValidationResult validate(List<String> tags) {
        if (tags == null || tags.size() < 3) return ValidationResult.fail("Need 3+ tags");
        List<String> elements = new ArrayList<>(), shapes = new ArrayList<>();
        List<String> behaviors = new ArrayList<>(), extras = new ArrayList<>();
        for (String tag : tags) {
            if (ELEMENTS.contains(tag)) elements.add(tag);
            else if (SHAPES.contains(tag)) shapes.add(tag);
            else if (BEHAVIORS.contains(tag)) behaviors.add(tag);
            else if (EXTRAS.contains(tag)) extras.add(tag);
            else return ValidationResult.fail("Unknown: " + tag);
        }
        if (elements.size() != 1) return ValidationResult.fail("Need 1 Element");
        if (shapes.size() != 1) return ValidationResult.fail("Need 1 Shape");
        if (behaviors.size() != 1) return ValidationResult.fail("Need 1 Behavior");
        if (extras.size() > 3) return ValidationResult.fail("Max 3 Extras");
        if (elements.get(0).equals("void") && behaviors.get(0).equals("self"))
            return ValidationResult.fail("Void + Self not allowed");
        Set<String> unique = new HashSet<>(extras);
        if (unique.size() != extras.size()) return ValidationResult.fail("Duplicate extras");
        return ValidationResult.success(elements.get(0), shapes.get(0), behaviors.get(0), extras);
    }

    public static SpellData calculate(List<String> tags) {
        ValidationResult r = validate(tags);
        if (!r.valid) return null;

        float baseMana = r.behavior.equals("self") ?
                ModConfig.selfManaCostMultiplier * ModConfig.baseManaCost : ModConfig.baseManaCost;

        float spellBase = r.element.equals("void") ? 4.0f : 3.0f;
        float damage = spellBase * DAMAGE_MOD.getOrDefault(r.shape, 1.0f);
        if (r.behavior.equals("self")) damage = 0;

        int extraCost = 0;
        boolean hasEfficient = false;
        for (String e : r.extras) {
            if (e.equals("efficient")) { hasEfficient = true; continue; }
            extraCost += EXTRA_COST.getOrDefault(e, 0);
        }
        float manaCost = baseMana + extraCost;
        if (hasEfficient && manaCost > ModConfig.baseManaCost)
            manaCost = Math.max(ModConfig.baseManaCost, manaCost - ModConfig.efficientReduction);

        int duration = 0;
        if (r.behavior.equals("self")) {
            duration = ModConfig.selfBaseDuration;
            if (r.element.equals("light")) duration *= 2;
            if (r.extras.contains("amplify")) duration += ModConfig.amplifyDurationBonus;
        }

        return new SpellData(tags, manaCost, damage, duration);
    }

    public static class ValidationResult {
        public final boolean valid;
        public final String message;
        public final String element;
        public final String shape;
        public final String behavior;
        public final List<String> extras;

        private ValidationResult(boolean v, String m, String e, String s, String b, List<String> ex) {
            valid = v; message = m; element = e; shape = s; behavior = b; extras = ex;
        }

        public static ValidationResult success(String e, String s, String b, List<String> ex) {
            return new ValidationResult(true, null, e, s, b, ex);
        }

        public static ValidationResult fail(String msg) {
            return new ValidationResult(false, msg, null, null, null, null);
        }
    }
}