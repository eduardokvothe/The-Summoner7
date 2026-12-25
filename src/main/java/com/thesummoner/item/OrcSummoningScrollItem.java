package com.thesummoner.item;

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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class OrcSummoningScrollItem extends Item {

    public OrcSummoningScrollItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        SummonerProfile profile = SummonerDataManager.getProfile(serverPlayer.getUUID());
        if (profile.hasDemon()) {
            serverPlayer.sendSystemMessage(Component.literal(
                    "§cVocê já possui um vínculo com §6" + profile.getDemonName() + "§c! Use o §5Couro de Invocação §cpara chamá-lo ou infundi-lo."
            ));
            return InteractionResult.FAIL;
        }

        if (profile.getFulfilmentLevel() < 2) {
            serverPlayer.sendSystemMessage(Component.literal("§cSeu Nível de Plenitude é insuficiente para vincular uma Salamandra (Classe 2)."));
            return InteractionResult.FAIL;
        }

        SalamanderEntity salamander = new SalamanderEntity(ModEntities.SALAMANDER, serverLevel);
        salamander.setPos(serverPlayer.getX() + 1.2D, serverPlayer.getY(), serverPlayer.getZ() + 1.2D);
        salamander.setOwner(serverPlayer);
        salamander.setCustomName(Component.literal("§6Ignatius"));
        salamander.setCustomNameVisible(true);
        serverLevel.addFreshEntity(salamander);

        profile.bindDemon("the_summoner:salamander", "Ignatius", 2, salamander.getHealth(), salamander.getMaxHealth(), false);
        profile.setActiveDemonEntityUuid(salamander.getUUID());
        profile.addSpellExperience(25);
        SummonerDataManager.saveProfile(serverPlayer.getUUID());
        ModNetworking.syncProfile(serverPlayer, profile);

        serverLevel.sendParticles(ParticleTypes.PORTAL, salamander.getX(), salamander.getY() + 0.5D, salamander.getZ(), 45, 0.4D, 0.4D, 0.4D, 0.15D);
        serverLevel.sendParticles(ParticleTypes.FLAME, salamander.getX(), salamander.getY() + 0.4D, salamander.getZ(), 20, 0.3D, 0.3D, 0.3D, 0.05D);
        serverLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 0.85F);

        serverPlayer.sendSystemMessage(Component.literal(
                "§5'Di rah go mai lo fa lo go rah lo...' §aUm orbe azul irrompe e uma §6Salamandra (Classe 2) §avincula-se à sua alma!"
        ));

        if (!serverPlayer.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player.level().isClientSide() || !(player instanceof ServerPlayer serverPlayer) || !(player.level() instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        if (!(target instanceof SalamanderEntity wildSalamander)) {
            return InteractionResult.PASS;
        }

        if (wildSalamander.isTamed()) {
            serverPlayer.sendSystemMessage(Component.literal("§eEste demônio já está vinculado a um Invocador."));
            return InteractionResult.FAIL;
        }

        SummonerProfile profile = SummonerDataManager.getProfile(serverPlayer.getUUID());
        if (profile.hasDemon()) {
            serverPlayer.sendSystemMessage(Component.literal("§cVocê já controla §6" + profile.getDemonName() + "§c. Liberte-o antes com /summoner release."));
            return InteractionResult.FAIL;
        }

        float healthRatio = wildSalamander.getHealth() / wildSalamander.getMaxHealth();
        double captureChance = Math.min(0.95D, Math.max(0.35D, 1.15D - healthRatio));

        if (serverLevel.getRandom().nextDouble() <= captureChance) {
            wildSalamander.setOwner(serverPlayer);
            wildSalamander.setCustomName(Component.literal("§6Ignatius"));
            wildSalamander.setCustomNameVisible(true);

            profile.bindDemon("the_summoner:salamander", "Ignatius", 2, wildSalamander.getHealth(), wildSalamander.getMaxHealth(), false);
            profile.setActiveDemonEntityUuid(wildSalamander.getUUID());
            profile.addSpellExperience(35);
            SummonerDataManager.saveProfile(serverPlayer.getUUID());
            ModNetworking.syncProfile(serverPlayer, profile);

            serverLevel.sendParticles(ParticleTypes.WITCH, wildSalamander.getX(), wildSalamander.getY() + 0.5D, wildSalamander.getZ(), 35, 0.3D, 0.3D, 0.3D, 0.1D);
            serverLevel.playSound(null, wildSalamander.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9F, 1.2F);
            serverPlayer.sendSystemMessage(Component.literal("§aHarnessing concluído! A §6Salamandra §afoi vinculada ao seu pentáculo."));

            if (!serverPlayer.getAbilities().instabuild) {
                stack.shrink(1);
            }
        } else {
            serverLevel.sendParticles(ParticleTypes.SMOKE, wildSalamander.getX(), wildSalamander.getY() + 0.5D, wildSalamander.getZ(), 20, 0.3D, 0.3D, 0.3D, 0.05D);
            serverLevel.playSound(null, wildSalamander.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8F, 0.9F);
            serverPlayer.sendSystemMessage(Component.literal(
                    String.format("§cO demônio resistiu ao vínculo! (Chance atual: %.0f%% — enfraqueça-o primeiro!)", captureChance * 100)
            ));
        }
        return InteractionResult.SUCCESS;
    }
}
