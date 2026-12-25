package com.thesummoner.data;

import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public class SummonerProfile {

    private int fulfilmentLevel = 5;
    private int xpPoints = 0;
    private int mana = 0;

    private boolean hasDemon = false;
    private String demonSpecies = "the_summoner:salamander";
    private String demonName = "Ignatius";
    private int demonClass = 2;
    private int demonLevel = 1;
    private int demonXp = 0;
    private float demonHealth = 24.0F;
    private float demonMaxHealth = 24.0F;
    private boolean infused = true;

    private Set<String> discoveredSpecies = new LinkedHashSet<>();

    @Nullable
    private transient UUID activeDemonEntityUuid;

    public void sanitizeAfterLoad() {
        if (this.fulfilmentLevel < 2) {
            this.fulfilmentLevel = 5;
        }
        if (this.demonLevel < 1) {
            this.demonLevel = 1;
        }
        if (this.discoveredSpecies == null) {
            this.discoveredSpecies = new LinkedHashSet<>();
        }
        if (this.hasDemon && this.demonSpecies != null) {
            this.discoveredSpecies.add(this.demonSpecies);
            this.demonMaxHealth = calculateMaxHealthForLevel(this.demonLevel);
            if (this.demonHealth <= 0.0F || this.demonHealth > this.demonMaxHealth) {
                this.demonHealth = this.demonMaxHealth;
            }
        }
    }

    public static float calculateMaxHealthForLevel(int level) {
        return 24.0F + Math.max(0, level - 1) * 4.0F;
    }

    public int getFulfilmentLevel() {
        return fulfilmentLevel;
    }

    public int getXpPoints() {
        return xpPoints;
    }

    public int getUsedFulfilment() {
        return hasDemon ? demonClass : 0;
    }

    public int getMaxMana() {
        if (!hasDemon) return 0;
        return demonClass * 20 + (fulfilmentLevel * 2) + ((demonLevel - 1) * 5);
    }

    public int getMana() {
        return mana;
    }

    public void setMana(int mana) {
        this.mana = Math.max(0, Math.min(getMaxMana(), mana));
    }

    public boolean consumeMana(int amount) {
        if (this.mana < amount) return false;
        this.mana -= amount;
        return true;
    }

    public void addSpellExperience(int amount) {
        this.xpPoints += amount;
        while (this.xpPoints >= 100 && this.fulfilmentLevel < 100) {
            this.xpPoints -= 100;
            this.fulfilmentLevel++;
        }
    }

    public void addDemonExperience(int amount) {
        if (!hasDemon) return;
        this.demonXp += amount;
        while (this.demonXp >= 100 && this.demonLevel < 50) {
            this.demonXp -= 100;
            this.demonLevel++;
            this.demonMaxHealth = calculateMaxHealthForLevel(this.demonLevel);
            this.demonHealth = this.demonMaxHealth;
        }
    }

    public boolean hasDemon() {
        return hasDemon;
    }

    public void bindDemon(String species, String name, int demonClass, float currentHp, float maxHp, boolean startsInfused) {
        this.hasDemon = true;
        this.demonSpecies = species;
        this.demonName = name;
        this.demonClass = demonClass;
        this.demonLevel = 1;
        this.demonXp = 0;
        this.demonMaxHealth = maxHp;
        this.demonHealth = currentHp;
        this.infused = startsInfused;
        this.mana = getMaxMana();
        discoverSpecies(species);
    }

    public void releaseDemon() {
        this.hasDemon = false;
        this.infused = true;
        this.mana = 0;
        this.activeDemonEntityUuid = null;
    }

    public boolean discoverSpecies(String speciesId) {
        if (this.discoveredSpecies == null) {
            this.discoveredSpecies = new LinkedHashSet<>();
        }
        return this.discoveredSpecies.add(speciesId);
    }

    public Set<String> getDiscoveredSpecies() {
        if (this.discoveredSpecies == null) {
            this.discoveredSpecies = new LinkedHashSet<>();
        }
        return discoveredSpecies;
    }

    public String getDemonSpecies() {
        return demonSpecies;
    }

    public String getDemonName() {
        return demonName;
    }

    public void setDemonName(String demonName) {
        this.demonName = demonName;
    }

    public int getDemonClass() {
        return demonClass;
    }

    public int getDemonLevel() {
        return Math.max(1, demonLevel);
    }

    public int getDemonXp() {
        return demonXp;
    }

    public float getDemonHealth() {
        return demonHealth;
    }

    public void setDemonHealth(float demonHealth) {
        this.demonHealth = Math.max(1.0F, Math.min(demonMaxHealth, demonHealth));
    }

    public float getDemonMaxHealth() {
        return demonMaxHealth;
    }

    public boolean isInfused() {
        return infused;
    }

    public void setInfused(boolean infused) {
        this.infused = infused;
    }

    @Nullable
    public UUID getActiveDemonEntityUuid() {
        return activeDemonEntityUuid;
    }

    public void setActiveDemonEntityUuid(@Nullable UUID activeDemonEntityUuid) {
        this.activeDemonEntityUuid = activeDemonEntityUuid;
    }
}
