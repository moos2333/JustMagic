package com.moos2333.justmagic.common.util;

import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ParticleHelper {
    private static final double HALF = 0.5;
    private static final double TENTH = 0.1;
    private static final ThreadLocal<double[]> RANDOM_BUFFER = ThreadLocal.withInitial(() -> new double[3]);

    private static double rand() {
        double[] buf = RANDOM_BUFFER.get();
        buf[0] = Math.random();
        buf[1] = Math.random();
        buf[2] = Math.random();
        return buf[0];
    }

    public static void spawnCastingParticles(World world, Vec3d pos, String element) {
        if (!world.isRemote || element == null || pos == null) return;
        switch (element) {
            case "fire": spawn(world, pos, EnumParticleTypes.FLAME, 8); break;
            case "water": spawn(world, pos, EnumParticleTypes.WATER_SPLASH, 6); break;
            case "wind": spawn(world, pos, EnumParticleTypes.SMOKE_LARGE, 8); break;
            case "earth": spawnBlock(world, pos, 6); break;
            case "light": spawn(world, pos, EnumParticleTypes.END_ROD, 10); break;
            case "dark": spawn(world, pos, EnumParticleTypes.SMOKE_NORMAL, 8); break;
            default: break;
        }
    }

    private static void spawn(World world, Vec3d pos, EnumParticleTypes type, int count) {
        double r1, r2, r3;
        for (int i = 0; i < count; i++) {
            r1 = rand(); r2 = rand(); r3 = rand();
            world.spawnParticle(type,
                    pos.x + (r1 - HALF) * 0.5,
                    pos.y + (r2 - HALF) * 0.5,
                    pos.z + (r3 - HALF) * 0.5,
                    (r1 - HALF) * TENTH,
                    (r2 - HALF) * TENTH,
                    (r3 - HALF) * TENTH);
        }
    }

    private static void spawnBlock(World world, Vec3d pos, int count) {
        int stateId = net.minecraft.block.Block.getStateId(net.minecraft.init.Blocks.STONE.getDefaultState());
        double r1, r2, r3;
        for (int i = 0; i < count; i++) {
            r1 = rand(); r2 = rand(); r3 = rand();
            world.spawnParticle(EnumParticleTypes.BLOCK_CRACK,
                    pos.x + (r1 - HALF) * 0.5,
                    pos.y + (r2 - HALF) * 0.5,
                    pos.z + (r3 - HALF) * 0.5,
                    (r1 - HALF) * TENTH,
                    (r2 - HALF) * TENTH,
                    (r3 - HALF) * TENTH,
                    stateId);
        }
    }

    public static void spawnHitFlash(World world, Vec3d pos, String element) {
        if (!world.isRemote || pos == null) return;
        if (element == null || element.equals("void")) {
            spawnFirework(world, pos, 255, 255, 255);
        } else {
            int[] rgb = getElementColor(element);
            spawnFirework(world, pos, rgb[0], rgb[1], rgb[2]);
        }
    }

    private static int[] getElementColor(String element) {
        switch (element) {
            case "fire": return new int[]{255, 128, 0};
            case "water": return new int[]{64, 164, 223};
            case "wind": return new int[]{46, 204, 113};
            case "earth": return new int[]{184, 134, 11};
            case "light": return new int[]{255, 215, 0};
            case "dark": return new int[]{128, 0, 128};
            default: return new int[]{255, 255, 255};
        }
    }

    private static void spawnFirework(World world, Vec3d pos, int r, int g, int b) {
        double r1, r2, r3;
        world.spawnParticle(EnumParticleTypes.FIREWORKS_SPARK,
                pos.x, pos.y + 0.5, pos.z,
                (rand() - HALF) * 0.5, 0.2, (rand() - HALF) * 0.5);
        for (int i = 0; i < 20; i++) {
            r1 = rand(); r2 = rand(); r3 = rand();
            world.spawnParticle(EnumParticleTypes.REDSTONE,
                    pos.x + (r1 - HALF) * 1.5,
                    pos.y + 0.5 + (r2 - HALF) * 1.5,
                    pos.z + (r3 - HALF) * 1.5,
                    r / 255.0 * (r1 * 0.5 + 0.5),
                    g / 255.0 * (r2 * 0.5 + 0.5),
                    b / 255.0 * (r3 * 0.5 + 0.5));
        }
    }
}