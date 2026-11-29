package com.pingvini200.fissionworks.radiation;

import com.pingvini200.fissionworks.config.FissionworksConfig;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Persistent per-chunk ambient radiation (in RAD/s) with natural diffusion and slow decay.
 */
public class ChunkRadiationData extends SavedData {
    private static final String DATA_NAME = "fissionworks_chunk_radiation";
    private static final float MAX_CHUNK_RAD = 2500.0f;
    private static final float MIN_TRACKED_RAD = 0.02f;

    private final Map<Long, Float> chunkRad = new HashMap<>();

    public static ChunkRadiationData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new Factory<>(ChunkRadiationData::new, ChunkRadiationData::load),
                DATA_NAME
        );
    }

    public float getRadiation(ChunkPos pos) {
        return chunkRad.getOrDefault(pos.toLong(), 0.0f);
    }

    public void addRadiation(ChunkPos pos, float amount) {
        if (amount <= 0.0f) return;
        long key = pos.toLong();
        float next = Math.min(MAX_CHUNK_RAD, chunkRad.getOrDefault(key, 0.0f) + amount);
        chunkRad.put(key, next);
        setDirty();
    }

    public float scrubRadiation(ChunkPos pos, float maxRemove) {
        long key = pos.toLong();
        float current = chunkRad.getOrDefault(key, 0.0f);
        if (current <= 0.0f) return 0.0f;
        float removed = Math.min(current, maxRemove);
        float next = current - removed;
        if (next < MIN_TRACKED_RAD) {
            chunkRad.remove(key);
        } else {
            chunkRad.put(key, next);
        }
        setDirty();
        return removed;
    }

    /** Called once per second per ServerLevel to decay and diffuse high radiation pockets. */
    public void tickSecond() {
        if (chunkRad.isEmpty()) return;
        float decay = FissionworksConfig.RADIATION_DECAY_RATE.get().floatValue();
        Map<Long, Float> delta = new HashMap<>();

        Iterator<Map.Entry<Long, Float>> it = chunkRad.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Long, Float> entry = it.next();
            long key = entry.getKey();
            float rad = entry.getValue();

            // Natural decay
            rad = rad * (1.0f - decay) - 0.005f;
            if (rad < MIN_TRACKED_RAD) {
                it.remove();
                continue;
            }

            // Gentle diffusion to 4 neighboring chunks when contamination is high (>10 RAD/s)
            if (rad > 10.0f) {
                float share = rad * 0.012f;
                rad -= share;
                float perNeighbor = share * 0.25f;
                int cx = ChunkPos.getX(key);
                int cz = ChunkPos.getZ(key);
                delta.merge(ChunkPos.asLong(cx + 1, cz), perNeighbor, Float::sum);
                delta.merge(ChunkPos.asLong(cx - 1, cz), perNeighbor, Float::sum);
                delta.merge(ChunkPos.asLong(cx, cz + 1), perNeighbor, Float::sum);
                delta.merge(ChunkPos.asLong(cx, cz - 1), perNeighbor, Float::sum);
            }

            entry.setValue(rad);
        }

        if (!delta.isEmpty()) {
            for (Map.Entry<Long, Float> d : delta.entrySet()) {
                float next = Math.min(MAX_CHUNK_RAD, chunkRad.getOrDefault(d.getKey(), 0.0f) + d.getValue());
                if (next >= MIN_TRACKED_RAD) {
                    chunkRad.put(d.getKey(), next);
                }
            }
        }
        setDirty();
    }

    public static ChunkRadiationData load(CompoundTag tag, HolderLookup.Provider registries) {
        ChunkRadiationData data = new ChunkRadiationData();
        ListTag list = tag.getList("chunks", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            long pos = entry.getLong("p");
            float rad = entry.getFloat("r");
            if (rad >= MIN_TRACKED_RAD) {
                data.chunkRad.put(pos, rad);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<Long, Float> e : chunkRad.entrySet()) {
            if (e.getValue() < MIN_TRACKED_RAD) continue;
            CompoundTag entry = new CompoundTag();
            entry.putLong("p", e.getKey());
            entry.putFloat("r", e.getValue());
            list.add(entry);
        }
        tag.put("chunks", list);
        return tag;
    }
}
