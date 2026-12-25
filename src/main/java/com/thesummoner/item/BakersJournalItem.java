package com.thesummoner.item;

import com.thesummoner.data.SummonerDataManager;
import com.thesummoner.data.SummonerProfile;
import com.thesummoner.network.ModNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class BakersJournalItem extends Item {

    public BakersJournalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        SummonerProfile profile = SummonerDataManager.getProfile(serverPlayer.getUUID());
        if (!profile.hasDemon()) {
            serverPlayer.sendSystemMessage(Component.literal("§cVocê não possui um demônio vinculado para canalizar Mana!"));
            return InteractionResult.FAIL;
        }

        if (serverPlayer.isShiftKeyDown()) {
            if (!profile.consumeMana(15)) {
                serverPlayer.sendSystemMessage(Component.literal("§cMana insuficiente para traçar a runa do Escudo (necessário: 15 Mana)."));
                return InteractionResult.FAIL;
            }

            serverPlayer.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 1));
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 240, 1));
            profile.addSpellExperience(12);
            SummonerDataManager.saveProfile(serverPlayer.getUUID());
            ModNetworking.syncProfile(serverPlayer, profile);

            Vec3 look = serverPlayer.getLookAngle();
            serverLevel.sendParticles(
                    ParticleTypes.SOUL_FIRE_FLAME,
                    serverPlayer.getX() + look.x * 1.1D,
                    serverPlayer.getEyeY() - 0.2D,
                    serverPlayer.getZ() + look.z * 1.1D,
                    30,
                    0.35D,
                    0.35D,
                    0.35D,
                    0.02D
            );
            serverLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.1F);
            serverPlayer.sendSystemMessage(Component.literal("§bVocê traça a runa triangular no ar: um §3Escudo de Mana §btranslúcido envolve você!"));
        } else {
            if (!profile.consumeMana(5)) {
                serverPlayer.sendSystemMessage(Component.literal("§cMana insuficiente para conjurar Wyrdlight (necessário: 5 Mana)."));
                return InteractionResult.FAIL;
            }

            serverPlayer.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
            profile.addSpellExperience(6);
            SummonerDataManager.saveProfile(serverPlayer.getUUID());
            ModNetworking.syncProfile(serverPlayer, profile);

            Vec3 look = serverPlayer.getLookAngle();
            serverLevel.sendParticles(
                    ParticleTypes.GLOW,
                    serverPlayer.getX() + look.x * 0.9D,
                    serverPlayer.getEyeY(),
                    serverPlayer.getZ() + look.z * 0.9D,
                    25,
                    0.25D,
                    0.25D,
                    0.25D,
                    0.03D
            );
            serverLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.7F, 1.6F);
            serverPlayer.sendSystemMessage(Component.literal("§bUma esfera azul-turquesa de §3Wyrdlight §bflutua da ponta do seu dedo indicador."));
        }

        return InteractionResult.SUCCESS;
    }
}
