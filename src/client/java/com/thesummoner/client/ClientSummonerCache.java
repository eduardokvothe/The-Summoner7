package com.thesummoner.client;

import com.thesummoner.network.SyncSummonerProfilePayload;

import java.util.LinkedHashSet;
import java.util.Set;

public class ClientSummonerCache {

    private static int fulfilmentLevel = 5;
    private static int xpPoints = 0;
    private static int mana = 0;
    private static int maxMana = 0;

    private static boolean hasDemon = false;
    private static String demonSpecies = "the_summoner:salamander";
    private static String demonName = "Ignatius";
    private static int demonClass = 2;
    private static int demonLevel = 1;
    private static int demonXp = 0;
    private static float demonHealth = 24.0F;
    private static float demonMaxHealth = 24.0F;
    private static boolean infused = true;

    private static final Set<String> DISCOVERED_SPECIES = new LinkedHashSet<>();

    public static void reset() {
        fulfilmentLevel = 5;
        xpPoints = 0;
        mana = 0;
        maxMana = 0;
        hasDemon = false;
        demonSpecies = "the_summoner:salamander";
        demonName = "Ignatius";
        demonClass = 2;
        demonLevel = 1;
        demonXp = 0;
        demonHealth = 24.0F;
        demonMaxHealth = 24.0F;
        infused = true;
        DISCOVERED_SPECIES.clear();
    }

    public static void update(SyncSummonerProfilePayload payload) {
        fulfilmentLevel = payload.fulfilmentLevel();
        xpPoints = payload.xpPoints();
        mana = payload.mana();
        maxMana = payload.maxMana();
        hasDemon = payload.hasDemon();
        demonSpecies = payload.demonSpecies();
        demonName = payload.demonName();
        demonClass = payload.demonClass();
        demonLevel = Math.max(1, payload.demonLevel());
        demonXp = payload.demonXp();
        demonHealth = payload.demonHealth();
        demonMaxHealth = payload.demonMaxHealth();
        infused = payload.infused();
        DISCOVERED_SPECIES.clear();
        DISCOVERED_SPECIES.addAll(payload.discoveredSpecies());
        if (hasDemon && demonSpecies != null) {
            DISCOVERED_SPECIES.add(demonSpecies);
        }
    }

    public static int getFulfilmentLevel() { return fulfilmentLevel; }
    public static int getXpPoints() { return xpPoints; }
    public static int getMana() { return mana; }
    public static int getMaxMana() { return maxMana; }
    public static boolean hasDemon() { return hasDemon; }
    public static String getDemonSpecies() { return demonSpecies; }
    public static String getDemonName() { return demonName; }
    public static int getDemonClass() { return demonClass; }
    public static int getDemonLevel() { return demonLevel; }
    public static int getDemonXp() { return demonXp; }
    public static float getDemonHealth() { return demonHealth; }
    public static float getDemonMaxHealth() { return demonMaxHealth; }
    public static boolean isInfused() { return infused; }

    public static boolean isDiscovered(String speciesId) {
        return DISCOVERED_SPECIES.contains(speciesId);
    }

    public static int getDiscoveredCount() {
        return DISCOVERED_SPECIES.size();
    }
}
