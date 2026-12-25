package com.thesummoner.command;

import com.mojang.brigadier.CommandDispatcher;
import com.thesummoner.TheSummonerMod;
import com.thesummoner.data.DemonSpeciesRegistry;
import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.entity.SalamanderEntity;
import com.thesummoner.network.ModNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public class SummonerCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("summoner")
                .then(Commands.literal("status")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                            player.sendSystemMessage(Component.literal("§6=== Grimório do Invocador ==="));
                            player.sendSystemMessage(Component.literal(
                                    "§dNível de Plenitude (Fulfilment): §f" + profile.getUsedFulfilment() + " / " + profile.getFulfilmentLevel()
                            ));
                            if (!profile.hasDemon()) {
                                player.sendSystemMessage(Component.literal("§7Demônio Vinculado: §cNenhum"));
                            } else {
                                player.sendSystemMessage(Component.literal(
                                        "§6Demônio: §f" + profile.getDemonName() + " §7(Nível " + profile.getDemonLevel() + " - Classe " + profile.getDemonClass() + ")"
                                ));
                                player.sendSystemMessage(Component.literal(
                                        "§bMana: §f" + profile.getMana() + "/" + profile.getMaxMana()
                                                + " §8| §aSaúde: §f" + String.format("%.1f/%.1f", profile.getDemonHealth(), profile.getDemonMaxHealth())
                                                + " §8| §eEstado: §f" + (profile.isInfused() ? "Infuso" : "Invocado")
                                ));
                            }
                            return 1;
                        }))
                .then(Commands.literal("release")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                            if (!profile.hasDemon()) {
                                player.sendSystemMessage(Component.literal("§cVocê não possui nenhum demônio vinculado."));
                                return 0;
                            }
                            if (profile.getActiveDemonEntityUuid() != null) {
                                Entity e = TheSummonerMod.findEntityAcrossLevels(ctx.getSource().getServer(), profile.getActiveDemonEntityUuid());
                                if (e instanceof SalamanderEntity demon) {
                                    demon.discard();
                                }
                            }
                            String oldName = profile.getDemonName();
                            profile.releaseDemon();
                            SummonerDataManager.saveProfile(player.getUUID());
                            ModNetworking.syncProfile(player, profile);
                            player.sendSystemMessage(Component.literal("§eVocê dissolveu seu vínculo e libertou §6" + oldName + " §ede volta ao Éter."));
                            return 1;
                        }))
                .then(Commands.literal("discover_all")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            SummonerProfile profile = SummonerDataManager.getProfile(player.getUUID());
                            for (var entry : DemonSpeciesRegistry.getAll()) {
                                profile.discoverSpecies(entry.id());
                            }
                            SummonerDataManager.saveProfile(player.getUUID());
                            ModNetworking.syncProfile(player, profile);
                            player.sendSystemMessage(Component.literal("§dTodas as espécies do Demonólogo foram catalogadas!"));
                            return 1;
                        }))
        );
    }
}
