package com.thesummoner.network;

import com.thesummoner.TheSummonerMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RequestSyncProfilePayload() implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RequestSyncProfilePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "request_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestSyncProfilePayload> CODEC =
            StreamCodec.of((buf, val) -> {}, buf -> new RequestSyncProfilePayload());

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
