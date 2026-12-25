package com.thesummoner.network;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.SummonerProfile;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public record SyncSummonerProfilePayload(
        int fulfilmentLevel,
        int xpPoints,
        int mana,
        int maxMana,
        boolean hasDemon,
        String demonSpecies,
        String demonName,
        int demonClass,
        int demonLevel,
        int demonXp,
        float demonHealth,
        float demonMaxHealth,
        boolean infused,
        List<String> discoveredSpecies
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SyncSummonerProfilePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "sync_profile"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSummonerProfilePayload> CODEC =
            StreamCodec.of(SyncSummonerProfilePayload::write, SyncSummonerProfilePayload::read);

    public static SyncSummonerProfilePayload fromProfile(SummonerProfile profile) {
        return new SyncSummonerProfilePayload(
                profile.getFulfilmentLevel(),
                profile.getXpPoints(),
                profile.getMana(),
                profile.getMaxMana(),
                profile.hasDemon(),
                profile.getDemonSpecies(),
                profile.getDemonName(),
                profile.getDemonClass(),
                profile.getDemonLevel(),
                profile.getDemonXp(),
                profile.getDemonHealth(),
                profile.getDemonMaxHealth(),
                profile.isInfused(),
                new ArrayList<>(profile.getDiscoveredSpecies())
        );
    }

    private static void write(RegistryFriendlyByteBuf buf, SyncSummonerProfilePayload payload) {
        buf.writeInt(payload.fulfilmentLevel);
        buf.writeInt(payload.xpPoints);
        buf.writeInt(payload.mana);
        buf.writeInt(payload.maxMana);
        buf.writeBoolean(payload.hasDemon);
        buf.writeUtf(payload.demonSpecies);
        buf.writeUtf(payload.demonName);
        buf.writeInt(payload.demonClass);
        buf.writeInt(payload.demonLevel);
        buf.writeInt(payload.demonXp);
        buf.writeFloat(payload.demonHealth);
        buf.writeFloat(payload.demonMaxHealth);
        buf.writeBoolean(payload.infused);
        buf.writeInt(payload.discoveredSpecies.size());
        for (String species : payload.discoveredSpecies) {
            buf.writeUtf(species);
        }
    }

    private static SyncSummonerProfilePayload read(RegistryFriendlyByteBuf buf) {
        int fulfilmentLevel = buf.readInt();
        int xpPoints = buf.readInt();
        int mana = buf.readInt();
        int maxMana = buf.readInt();
        boolean hasDemon = buf.readBoolean();
        String demonSpecies = buf.readUtf();
        String demonName = buf.readUtf();
        int demonClass = buf.readInt();
        int demonLevel = buf.readInt();
        int demonXp = buf.readInt();
        float demonHealth = buf.readFloat();
        float demonMaxHealth = buf.readFloat();
        boolean infused = buf.readBoolean();
        int count = buf.readInt();
        List<String> discovered = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            discovered.add(buf.readUtf());
        }
        return new SyncSummonerProfilePayload(
                fulfilmentLevel,
                xpPoints,
                mana,
                maxMana,
                hasDemon,
                demonSpecies,
                demonName,
                demonClass,
                demonLevel,
                demonXp,
                demonHealth,
                demonMaxHealth,
                infused,
                discovered
        );
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
