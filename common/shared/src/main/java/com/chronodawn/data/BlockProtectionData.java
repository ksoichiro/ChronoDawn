package com.chronodawn.data;

import com.chronodawn.compat.CompatSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Persists temporary boss-room protection for a dimension. */
public final class BlockProtectionData extends CompatSavedData {
    private static final String DATA_NAME = "chronodawn_block_protection";
    private static final Set<BlockProtectionData> ACTIVE_INSTANCES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final Map<String, Bounds> protectedAreas = new ConcurrentHashMap<>();
    private final Set<String> defeatedBosses = ConcurrentHashMap.newKeySet();

    public static BlockProtectionData get(ServerLevel level) {
        BlockProtectionData data = CompatSavedData.computeIfAbsent(
            level.getDataStorage(), BlockProtectionData::new, BlockProtectionData::load, DATA_NAME
        );
        ACTIVE_INSTANCES.add(data);
        return data;
    }

    public static BlockProtectionData load(CompoundTag tag, net.minecraft.core.HolderLookup.Provider provider) {
        BlockProtectionData data = new BlockProtectionData();
        data.loadData(tag);
        return data;
    }

    @Override
    public void loadData(CompoundTag tag) {
        ListTag areas = tag.getList("Areas", Tag.TAG_COMPOUND);
        for (int i = 0; i < areas.size(); i++) {
            CompoundTag area = areas.getCompound(i);
            protectedAreas.put(area.getString("Key"), Bounds.load(area));
        }
        ListTag defeated = tag.getList("Defeated", Tag.TAG_COMPOUND);
        for (int i = 0; i < defeated.size(); i++) {
            defeatedBosses.add(defeated.getCompound(i).getString("Key"));
        }
    }

    @Override
    public CompoundTag saveData(CompoundTag tag) {
        ListTag areas = new ListTag();
        protectedAreas.forEach((key, bounds) -> areas.add(bounds.save(key)));
        tag.put("Areas", areas);
        ListTag defeated = new ListTag();
        defeatedBosses.forEach(key -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("Key", key);
            defeated.add(entry);
        });
        tag.put("Defeated", defeated);
        return tag;
    }

    public void register(String key, BoundingBox area) {
        Bounds bounds = Bounds.from(area);
        if (!bounds.equals(protectedAreas.put(key, bounds))) {
            setDirty();
        }
    }

    public void markDefeated(String key) {
        if (defeatedBosses.add(key)) {
            setDirty();
        }
    }

    public boolean isProtected(BlockPos pos) {
        return protectedAreas.entrySet().stream()
            .anyMatch(entry -> !defeatedBosses.contains(entry.getKey()) && entry.getValue().isInside(pos));
    }

    /**
     * Prefers an area that is still protected, so a boss defeat never marks an older, already defeated
     * area that overlaps it and leaves the boss's own room protected.
     */
    public String findAreaAt(BlockPos pos) {
        String defeated = null;
        for (Map.Entry<String, Bounds> entry : protectedAreas.entrySet()) {
            if (!entry.getValue().isInside(pos)) {
                continue;
            }
            if (!defeatedBosses.contains(entry.getKey())) {
                return entry.getKey();
            }
            if (defeated == null) {
                defeated = entry.getKey();
            }
        }
        return defeated;
    }

    /** Clears loaded data for GameTests and explicit world-reset tooling. */
    public static void resetLoadedData() {
        ACTIVE_INSTANCES.forEach(data -> {
            data.protectedAreas.clear();
            data.defeatedBosses.clear();
            data.setDirty();
        });
    }

    private record Bounds(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        static Bounds from(BoundingBox box) {
            return new Bounds(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
        }

        static Bounds load(CompoundTag tag) {
            return new Bounds(tag.getInt("MinX"), tag.getInt("MinY"), tag.getInt("MinZ"),
                tag.getInt("MaxX"), tag.getInt("MaxY"), tag.getInt("MaxZ"));
        }

        boolean isInside(BlockPos pos) {
            return pos.getX() >= minX && pos.getX() <= maxX && pos.getY() >= minY && pos.getY() <= maxY
                && pos.getZ() >= minZ && pos.getZ() <= maxZ;
        }

        CompoundTag save(String key) {
            CompoundTag tag = new CompoundTag();
            tag.putString("Key", key);
            tag.putInt("MinX", minX); tag.putInt("MinY", minY); tag.putInt("MinZ", minZ);
            tag.putInt("MaxX", maxX); tag.putInt("MaxY", maxY); tag.putInt("MaxZ", maxZ);
            return tag;
        }
    }
}
