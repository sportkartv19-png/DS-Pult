package ru.dspult.util;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Серверный реестр активных передатчиков: измерение -> частота -> позиции передатчиков.
 * Все обращения идут из основного серверного потока.
 */
public final class FrequencyManager {
    public static final int MIN_FREQ = 1;
    public static final int MAX_FREQ = 999;

    private static final Map<Integer, Map<Integer, Set<Long>>> ACTIVE = new HashMap<>();

    private FrequencyManager() {
    }

    public static int clamp(int f) {
        return Math.max(MIN_FREQ, Math.min(MAX_FREQ, f));
    }

    public static void add(World world, int freq, BlockPos pos) {
        ACTIVE.computeIfAbsent(world.provider.getDimension(), d -> new HashMap<>())
                .computeIfAbsent(freq, f -> new HashSet<>())
                .add(pos.toLong());
    }

    public static void remove(World world, int freq, BlockPos pos) {
        Map<Integer, Set<Long>> dim = ACTIVE.get(world.provider.getDimension());
        if (dim == null) return;
        Set<Long> set = dim.get(freq);
        if (set == null) return;
        set.remove(pos.toLong());
        if (set.isEmpty()) dim.remove(freq);
    }

    public static boolean isActive(World world, int freq) {
        Map<Integer, Set<Long>> dim = ACTIVE.get(world.provider.getDimension());
        if (dim == null) return false;
        Set<Long> set = dim.get(freq);
        return set != null && !set.isEmpty();
    }

    public static void clear() {
        ACTIVE.clear();
    }
}
