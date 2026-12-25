package com.thesummoner;

import com.thesummoner.command.SummonerCommand;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.SalamanderEntity;
import com.thesummoner.network.ModNetworking;
import com.thesummoner.registry.ModEntities;
import com.thesummoner.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

public class TheSummonerMod implements ModInitializer {

    public static final String MOD_ID = "the_summoner";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static int tickCounter = 0;

    @Override
    public void onInitialize() {
        ModEntities.registerEntities();
        ModItems.registerItems();
        ModNetworking.registerPayloads();
        ModNetworking.registerServerReceivers();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                SummonerCommand.register(dispatcher));

        ServerLifecycleEvents.SERVER_STARTED.register(SummonerDataManager::loadServer);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> SummonerDataManager.saveAll());

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.getPlayer();
            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
            ModNetworking.syncProfile(player, profile);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayer player = handler.getPlayer();
            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
            if (profile.hasDemon() && !profile.isInfused()) {
                Entity entity = findEntityAcrossLevels(server, profile.getActiveDemonEntityUuid());
                if (entity instanceof SalamanderEntity demon) {
                    profile.setDemonHealth(demon.getHealth());
                    demon.discard();
                }
                profile.setInfused(true);
                profile.setActiveDemonEntityUuid(null);
            }
            SummonerDataManager.saveProfile(player.getUUID());
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof SalamanderEntity defeatedDemon && defeatedDemon.getOwnerUUID() != null) {
                UUID ownerId = defeatedDemon.getOwnerUUID();
                SummonerProfile profile = SummonerDataManager.getProfile(ownerId);
                if (profile.hasDemon() && defeatedDemon.getUUID().equals(profile.getActiveDemonEntityUuid())) {
                    profile.setInfused(true);
                    profile.setActiveDemonEntityUuid(null);
                    profile.setDemonHealth(1.0F);
                    SummonerDataManager.saveProfile(ownerId);
                    ServerPlayer owner = defeatedDemon.getServerOwner();
                    if (owner != null) {
                        owner.sendSystemMessage(Component.literal(
                                "§c✦ " + profile.getDemonName() + " foi derrotado em batalha e retornou à sua consciência enfraquecido (1 HP)!"
                        ));
                        ModNetworking.syncProfile(owner, profile);
                    }
                }
            }

            if (damageSource.getEntity() instanceof SalamanderEntity salamander && salamander.getOwnerUUID() != null) {
                ServerPlayer owner = salamander.getServerOwner();
                SummonerProfile profile = SummonerDataManager.getProfile(salamander.getOwnerUUID());
                if (profile.hasDemon()) {
                    int prevLevel = profile.getDemonLevel();
                    profile.addDemonExperience(25);
                    profile.addSpellExperience(10);
                    if (profile.getDemonLevel() > prevLevel) {
                        var maxHpAttr = salamander.getAttribute(Attributes.MAX_HEALTH);
                        if (maxHpAttr != null) {
                            maxHpAttr.setBaseValue(profile.getDemonMaxHealth());
                        }
                        salamander.setHealth(profile.getDemonMaxHealth());
                        if (owner != null) {
                            owner.sendSystemMessage(Component.literal(
                                    "§6✦ " + profile.getDemonName() + " subiu para o Nível " + profile.getDemonLevel() + "!"
                            ));
                        }
                    }
                    SummonerDataManager.saveProfile(salamander.getOwnerUUID());
                    if (owner != null) {
                        ModNetworking.syncProfile(owner, profile);
                    }
                }
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCounter++;
            if (tickCounter % 20 != 0) {
                return;
            }

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                boolean dirty = false;

                if (player.level() instanceof ServerLevel serverLevel) {
                    AABB scanBox = player.getBoundingBox().inflate(8.0D);
                    List<SalamanderEntity> nearby = serverLevel.getEntitiesOfClass(SalamanderEntity.class, scanBox);
                    if (!nearby.isEmpty() && profile.discoverSpecies("the_summoner:salamander")) {
                        player.sendSystemMessage(Component.literal(
                                "§d[Demonólogo] §fNova espécie catalogada: §6Salamandra §7(Abra o Grimório com F)!"
                        ));
                        dirty = true;
                    }
                }

                if (profile.hasDemon()) {
                    int maxMana = profile.getMaxMana();
                    if (profile.getMana() < maxMana) {
                        int regen = profile.isInfused() ? 3 : 2;
                        profile.setMana(Math.min(maxMana, profile.getMana() + regen));
                        dirty = true;
                    }

                    if (profile.isInfused() && profile.getDemonHealth() < profile.getDemonMaxHealth()) {
                        profile.setDemonHealth(Math.min(profile.getDemonMaxHealth(), profile.getDemonHealth() + 1.5F));
                        dirty = true;
                    }

                    if (!profile.isInfused() && profile.getActiveDemonEntityUuid() != null) {
                        Entity active = findEntityAcrossLevels(server, profile.getActiveDemonEntityUuid());
                        if (active instanceof SalamanderEntity demon && demon.isAlive()) {
                            if (Math.abs(profile.getDemonHealth() - demon.getHealth()) > 0.1F) {
                                profile.setDemonHealth(demon.getHealth());
                                dirty = true;
                            }
                        }
                    }

                    if (ModItems.isSummonerItem(player.getMainHandItem()) || ModItems.isSummonerItem(player.getOffhandItem())) {
                        String status = profile.isInfused() ? "Infuso (Descansando)" : "Invocado";
                        String hud = String.format(
                                "§bMana: %d/%d §8| §dPlenitude: %d/%d §8| §6%s (Nv.%d): §f%.0f/%.0f HP §7[%s]",
                                profile.getMana(),
                                profile.getMaxMana(),
                                profile.getUsedFulfilment(),
                                profile.getFulfilmentLevel(),
                                profile.getDemonName(),
                                profile.getDemonLevel(),
                                profile.getDemonHealth(),
                                profile.getDemonMaxHealth(),
                                status
                        );
                        player.sendSystemMessage(Component.literal(hud), true);
                    }
                }

                if (dirty) {
                    ModNetworking.syncProfile(player, profile);
                }
            }
        });

        LOGGER.info("The Summoner v0.3.2 (Grimório & Demonólogo) inicializado com sucesso!");
    }

    @Nullable
    public static Entity findEntityAcrossLevels(@Nullable MinecraftServer server, @Nullable UUID uuid) {
        if (server == null || uuid == null) return null;
        for (ServerLevel level : server.getAllLevels()) {
            Entity entity = level.getEntity(uuid);
            if (entity != null) {
                return entity;
            }
        }
        return null;
    }
}
