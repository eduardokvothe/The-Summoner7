package com.thesummoner.item;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.SalamanderEntity;
import com.thesummoner.network.ModNetworking;
import com.thesummoner.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class SummoningLeatherItem extends Item {

    public SummoningLeatherItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        SummonerProfile profile = SummonerDataManager.getProfile(serverPlayer.getUUID());
        if (!profile.hasDemon()) {
            serverPlayer.sendSystemMessage(Component.literal(
                    "§eVocê ainda não possui um demônio vinculado. Use um §6Pergaminho de Invocação Orc §epara obter o primeiro."
            ));
            return InteractionResult.FAIL;
        }

        if (profile.isInfused()) {
            if (!profile.consumeMana(5)) {
                serverPlayer.sendSystemMessage(Component.literal("§cMana insuficiente para abrir o pentáculo (necessário: 5 Mana)."));
                return InteractionResult.FAIL;
            }

            SalamanderEntity demon = new SalamanderEntity(ModEntities.SALAMANDER, serverLevel);
            demon.setPos(serverPlayer.getX() + 1.0D, serverPlayer.getY(), serverPlayer.getZ() + 1.0D);
            demon.setOwner(serverPlayer);
            var maxHpAttr = demon.getAttribute(Attributes.MAX_HEALTH);
            if (maxHpAttr != null) {
                maxHpAttr.setBaseValue(profile.getDemonMaxHealth());
            }
            demon.setHealth(Math.min(profile.getDemonMaxHealth(), profile.getDemonHealth()));
            demon.setCustomName(Component.literal("§6" + profile.getDemonName()));
            demon.setCustomNameVisible(true);
            serverLevel.addFreshEntity(demon);

            profile.setInfused(false);
            profile.setActiveDemonEntityUuid(demon.getUUID());
            profile.addSpellExperience(5);
            SummonerDataManager.saveProfile(serverPlayer.getUUID());
            ModNetworking.syncProfile(serverPlayer, profile);

            serverLevel.sendParticles(ParticleTypes.WITCH, demon.getX(), demon.getY() + 0.4D, demon.getZ(), 30, 0.3D, 0.3D, 0.3D, 0.1D);
            serverLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.PLAYERS, 0.9F, 1.15F);
            serverPlayer.sendSystemMessage(Component.literal("§dO pentáculo brilha em violeta e §6" + profile.getDemonName() + " §dse materializa ao seu lado!"));
            return InteractionResult.SUCCESS;
        }

        SalamanderEntity activeDemon = null;
        if (profile.getActiveDemonEntityUuid() != null) {
            Entity found = TheSummonerMod.findEntityAcrossLevels(serverLevel.getServer(), profile.getActiveDemonEntityUuid());
            if (found instanceof SalamanderEntity s && s.isAlive()) {
                activeDemon = s;
            }
        }

        if (serverPlayer.isShiftKeyDown() && activeDemon != null) {
            boolean newState = !activeDemon.isStaying();
            activeDemon.setStaying(newState);
            activeDemon.getNavigation().stop();
            serverPlayer.sendSystemMessage(Component.literal(
                    newState
                            ? "§e" + profile.getDemonName() + " agora está aguardando posição."
                            : "§a" + profile.getDemonName() + " voltou a seguir e proteger você."
            ));
            return InteractionResult.SUCCESS;
        }

        if (activeDemon != null) {
            profile.setDemonHealth(activeDemon.getHealth());
            if (activeDemon.level() instanceof ServerLevel demonLevel) {
                demonLevel.sendParticles(ParticleTypes.END_ROD, activeDemon.getX(), activeDemon.getY() + 0.4D, activeDemon.getZ(), 25, 0.25D, 0.25D, 0.25D, 0.08D);
            }
            activeDemon.discard();
        }

        profile.setInfused(true);
        profile.setActiveDemonEntityUuid(null);
        profile.addSpellExperience(5);
        SummonerDataManager.saveProfile(serverPlayer.getUUID());
        ModNetworking.syncProfile(serverPlayer, profile);

        serverLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.85F, 1.3F);
        serverPlayer.sendSystemMessage(Component.literal(
                "§bInfusão concluída: §6" + profile.getDemonName() + " §bmergulhou em sua consciência para descansar e se curar."
        ));
        return InteractionResult.SUCCESS;
    }
}
