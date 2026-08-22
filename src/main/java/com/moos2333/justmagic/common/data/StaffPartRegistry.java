package com.moos2333.justmagic.common.data;

import java.util.HashMap;
import java.util.Map;

public class StaffPartRegistry {
    private static final Map<String, StaffPart> PARTS = new HashMap<>();

    public static void register(String id, StaffPart part) { PARTS.put(id, part); }
    public static StaffPart get(String id) { return PARTS.get(id); }
    public static int getColor(String id) { StaffPart p = get(id); return p != null ? p.color : 0xFFFFFF; }
    public static float getManaBonus(String id) { StaffPart p = get(id); return p != null ? p.manaBonus : 0; }
    public static float getRegenBonus(String id) { StaffPart p = get(id); return p != null ? p.regenBonus : 0; }
    public static float getEfficacyBonus(String id) { StaffPart p = get(id); return p != null ? p.efficacyBonus : 0; }
    public static int getDurability(String id) { StaffPart p = get(id); return p != null ? p.durability : 0; }
    public static float getMeleeDamage(String id) { StaffPart p = get(id); return p != null ? p.meleeDamage : 0; }
    public static float getManaOnHit(String id) { StaffPart p = get(id); return p != null ? p.manaOnHit : 0; }
    public static float getBaseDamage(String id) { StaffPart p = get(id); return p != null ? p.baseDamage : 0; }
    public static int getEnchantability(String id) { StaffPart p = get(id); return p != null ? p.enchantability : 5; }

    public static class StaffPart {
        public final String id;
        public final int color;
        public final float manaBonus;
        public final float regenBonus;
        public final float efficacyBonus;
        public final int durability;
        public final float meleeDamage;
        public final float manaOnHit;
        public final float baseDamage;
        public final int enchantability;

        public StaffPart(String id, int color, float manaBonus, float regenBonus, float efficacyBonus,
                         int durability, float meleeDamage, float manaOnHit, float baseDamage, int enchantability) {
            this.id = id; this.color = color; this.manaBonus = manaBonus; this.regenBonus = regenBonus;
            this.efficacyBonus = efficacyBonus; this.durability = durability;
            this.meleeDamage = meleeDamage; this.manaOnHit = manaOnHit; this.baseDamage = baseDamage;
            this.enchantability = enchantability;
        }

        public StaffPart(String id, int color, float manaBonus, float regenBonus, float efficacyBonus,
                         int durability, float meleeDamage, float manaOnHit) {
            this(id, color, manaBonus, regenBonus, efficacyBonus, durability, meleeDamage, manaOnHit, 0, 5);
        }
    }

    static {
        register("iron", new StaffPart("iron", 0xC0C0C0, 0, 0, 0, 250, 3, 10, 2, 14));
        register("emerald", new StaffPart("emerald", 0x50C878, 0, 0, 0, 131, 0, 0, 1, 5));
        register("gold", new StaffPart("gold", 0xFFD700, 100, 0, 0.10f, 32, 2, 30, 3, 22));
        register("diamond", new StaffPart("diamond", 0x33E0FF, 50, 0, 0.25f, 1561, 4, 20, 4, 10));
        register("wood", new StaffPart("wood", 0x8B6914, 0, 0, 0, 0, 0, 0, 0, 15));
        register("bone", new StaffPart("bone", 0xE8DCC4, 50, 0, 0, 0, 0, 0, 0, 12));
        register("blaze", new StaffPart("blaze", 0xFF6600, 0, 5, 0, 0, 0, 0, 0, 15));
        register("ender", new StaffPart("ender", 0x9B59B6, 40, 4, 0, 0, 0, 0, 0, 15));
        register("core", new StaffPart("core", 0x9933CC, 0, 0, 0, 0, 0, 0, 0, 0));
    }
}