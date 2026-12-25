package com.thesummoner.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.thesummoner.TheSummonerMod;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SummonerDataManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<UUID, SummonerProfile> PROFILES = new ConcurrentHashMap<>();
    private static Path storageDir;

    public static void loadServer(MinecraftServer server) {
        PROFILES.clear();
        storageDir = server.getWorldPath(LevelResource.ROOT).resolve("the_summoner");
        try {
            Files.createDirectories(storageDir);
        } catch (IOException e) {
            TheSummonerMod.LOGGER.error("Falha ao criar pasta de dados de The Summoner", e);
        }
    }

    public static SummonerProfile getProfile(UUID playerUuid) {
        return PROFILES.computeIfAbsent(playerUuid, SummonerDataManager::loadFromDisk);
    }

    private static SummonerProfile loadFromDisk(UUID playerUuid) {
        if (storageDir == null) {
            SummonerProfile fresh = new SummonerProfile();
            fresh.sanitizeAfterLoad();
            return fresh;
        }
        Path file = storageDir.resolve(playerUuid.toString() + ".json");
        if (Files.exists(file)) {
            try {
                String json = Files.readString(file);
                SummonerProfile loaded = GSON.fromJson(json, SummonerProfile.class);
                if (loaded != null) {
                    loaded.sanitizeAfterLoad();
                    return loaded;
                }
            } catch (Exception e) {
                TheSummonerMod.LOGGER.error("Erro ao ler perfil de Invocador para " + playerUuid, e);
            }
        }
        SummonerProfile fresh = new SummonerProfile();
        fresh.sanitizeAfterLoad();
        return fresh;
    }

    public static void saveProfile(UUID playerUuid) {
        if (storageDir == null) return;
        SummonerProfile profile = PROFILES.get(playerUuid);
        if (profile == null) return;

        Path file = storageDir.resolve(playerUuid.toString() + ".json");
        try {
            Files.writeString(file, GSON.toJson(profile));
        } catch (IOException e) {
            TheSummonerMod.LOGGER.error("Erro ao salvar perfil de Invocador para " + playerUuid, e);
        }
    }

    public static void saveAll() {
        for (UUID uuid : PROFILES.keySet()) {
            saveProfile(uuid);
        }
    }
}
