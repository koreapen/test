package com.deemo.fantasyclass;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ClassData extends PersistentState {
    private final Map<UUID, String> selected = new HashMap<>();

    public static ClassData get(MinecraftServer server) {
        ServerWorld world = server.getOverworld();
        return world.getPersistentStateManager().getOrCreate(
                ClassData::fromNbt, ClassData::new, "fantasyclass_players");
    }

    public void set(UUID uuid, ClassType type) {
        selected.put(uuid, type.name());
        markDirty();
    }

    public ClassType get(UUID uuid) {
        return ClassType.fromId(selected.getOrDefault(uuid, ""));
    }

    public static ClassData fromNbt(NbtCompound nbt) {
        ClassData data = new ClassData();
        NbtCompound players = nbt.getCompound("players");
        for (String key : players.getKeys()) {
            try {
                data.selected.put(UUID.fromString(key), players.getString(key));
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed UUID entries in old/corrupt data.
            }
        }
        return data;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound players = new NbtCompound();
        selected.forEach((uuid, type) -> players.putString(uuid.toString(), type));
        nbt.put("players", players);
        return nbt;
    }
}
