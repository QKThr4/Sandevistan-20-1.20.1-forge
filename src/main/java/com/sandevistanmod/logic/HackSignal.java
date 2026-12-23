package com.sandevistanmod.logic;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

/** Forca o sinal de redstone de um bloco (0 = desligado, 15 = ligado) enquanto o quickhack de Interacao esta ativo. Lido pelos mixins. */
public final class HackSignal {
    private static final Map<ResourceKey<Level>, Map<Long, Integer>> FORCED = new ConcurrentHashMap<>();

    private HackSignal() {}

    public static void put(Level level, BlockPos pos, int power) {
        FORCED.computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>()).put(pos.asLong(), power);
    }

    public static void remove(Level level, BlockPos pos) {
        Map<Long, Integer> m = FORCED.get(level.dimension());
        if (m != null) m.remove(pos.asLong());
    }

    /** Sinal forcado em pos, ou -1 se nao ha. */
    public static int forced(BlockGetter getter, BlockPos pos) {
        if (FORCED.isEmpty() || !(getter instanceof Level level)) return -1;
        Map<Long, Integer> m = FORCED.get(level.dimension());
        if (m == null || m.isEmpty()) return -1;
        Integer v = m.get(pos.asLong());
        return v == null ? -1 : v;
    }

    /**
     * Avisa so os VIZINHOS (e os vizinhos dos vizinhos, para a forca passar por blocos solidos), sem avisar o proprio bloco:
     * assim tochas/fios/repetidores nao se recalculam sozinhos e nao desfazem o estado forcado (1.20.1, sem mixin).
     */
    public static void notify(Level level, BlockPos pos) {
        var block = level.getBlockState(pos).getBlock();
        for (Direction d : Direction.values()) {
            BlockPos n = pos.relative(d);
            level.neighborChanged(n, block, pos);
            for (Direction d2 : Direction.values()) {
                BlockPos m = n.relative(d2);
                if (!m.equals(pos)) level.neighborChanged(m, block, n);
            }
        }
    }
}
