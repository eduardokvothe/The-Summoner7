package com.thesummoner;

import com.mojang.blaze3d.platform.InputConstants;
import com.thesummoner.client.ClientSummonerCache;
import com.thesummoner.client.gui.SummonerGrimoireScreen;
import com.thesummoner.client.renderer.SalamanderRenderer;
import com.thesummoner.network.RequestSyncProfilePayload;
import com.thesummoner.network.SyncSummonerProfilePayload;
import com.thesummoner.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class TheSummonerClient implements ClientModInitializer {

    public static final KeyMapping OPEN_GRIMOIRE_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.the_summoner.open_grimoire",
                    InputConstants.KEY_F,
                    KeyMapping.Category.MISC
            )
    );

    @Override
    public void onInitializeClient() {
        registerRenderer(ModEntities.SALAMANDER, SalamanderRenderer::new);
        registerRenderer(ModEntities.IMP_DEMON, SalamanderRenderer::new);

        ClientPlayNetworking.registerGlobalReceiver(SyncSummonerProfilePayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientSummonerCache.update(payload)));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientSummonerCache.reset());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GRIMOIRE_KEY.consumeClick()) {
                if (client.player == null) {
                    continue;
                }
                if (client.gui.screen() instanceof SummonerGrimoireScreen) {
                    client.gui.setScreen(null);
                } else if (client.gui.screen() == null) {
                    ClientPlayNetworking.send(new RequestSyncProfilePayload());
                    client.gui.setScreen(new SummonerGrimoireScreen());
                }
            }
        });
    }

    // Registro de renderizador no Minecraft 26.4, sem reflection
    private static <T extends Entity> void registerRenderer(EntityType<? extends T> type,
                                                            EntityRendererProvider<T> provider) {
        ResourceKey<EntityRendererProvider<?>> key = ResourceKey.create(
                ClientRegistries.ENTITY_RENDERER,
                BuiltInRegistries.ENTITY_TYPE.getKey(type));
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, key, provider);
    }
}
