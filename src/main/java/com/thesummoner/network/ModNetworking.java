package com.thesummoner.network;

import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public class ModNetworking {

    public static void registerPayloads() {
        PayloadTypeRegistry.clientboundPlay().register(SyncSummonerProfilePayload.TYPE, SyncSummonerProfilePayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(RequestSyncProfilePayload.TYPE, RequestSyncProfilePayload.CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(RequestSyncProfilePayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> {
                SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                syncProfile(player, profile);
            });
        });
    }

    public static void syncProfile(ServerPlayer player, SummonerProfile profile) {
        if (ServerPlayNetworking.canSend(player, SyncSummonerProfilePayload.TYPE)) {
            ServerPlayNetworking.send(player, SyncSummonerProfilePayload.fromProfile(profile));
        }
    }
}
