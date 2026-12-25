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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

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
        Registry<EntityRendererProvider<?>> rendererRegistry = findEntityRendererRegistry();
        if (rendererRegistry != null) {
            EntityRenderers.register(rendererRegistry, ModEntities.SALAMANDER, SalamanderRenderer::new);
            EntityRenderers.register(rendererRegistry, ModEntities.IMP_DEMON, SalamanderRenderer::new);
        } else {
            TheSummonerMod.LOGGER.error("Não foi possível localizar o Registry<EntityRendererProvider<?>> no Minecraft 26.4.");
        }

        ClientPlayNetworking.registerGlobalReceiver(SyncSummonerProfilePayload.TYPE, (payload, context) -> {
            context.client().execute(() -> ClientSummonerCache.update(payload));
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientSummonerCache.reset());

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GRIMOIRE_KEY.consumeClick()) {
                if (client.player != null) {
                    Screen current = getCurrentScreen(client);
                    if (current instanceof SummonerGrimoireScreen) {
                        setCurrentScreen(client, null);
                    } else if (current == null) {
                        ClientPlayNetworking.send(new RequestSyncProfilePayload());
                        setCurrentScreen(client, new SummonerGrimoireScreen());
                    }
                }
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static Registry<EntityRendererProvider<?>> findEntityRendererRegistry() {
        String[] candidateClasses = {
                "net.minecraft.client.registries.ClientBuiltInRegistries",
                "net.minecraft.client.core.registries.ClientBuiltInRegistries",
                "net.minecraft.core.registries.BuiltInRegistries",
                "net.minecraft.client.renderer.entity.EntityRenderers"
        };

        for (String className : candidateClasses) {
            try {
                Class<?> clazz = Class.forName(className);
                for (Field f : clazz.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())
                            && Registry.class.isAssignableFrom(f.getType())
                            && f.getGenericType().getTypeName().contains("EntityRendererProvider")) {
                        f.setAccessible(true);
                        Object value = f.get(null);
                        if (value instanceof Registry<?> reg) {
                            TheSummonerMod.LOGGER.info("Registry de renderizadores encontrado em {}.{}", className, f.getName());
                            return (Registry<EntityRendererProvider<?>>) reg;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        for (Registry<?> reg : BuiltInRegistries.REGISTRY) {
            if (reg.key().identifier().getPath().contains("entity_renderer")) {
                return (Registry<EntityRendererProvider<?>>) reg;
            }
        }

        return null;
    }

    private static Screen getCurrentScreen(Minecraft client) {
        try {
            for (Field f : Minecraft.class.getDeclaredFields()) {
                if (f.getType() == Screen.class) {
                    f.setAccessible(true);
                    return (Screen) f.get(client);
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static void setCurrentScreen(Minecraft client, Screen screen) {
        try {
            for (Method m : Minecraft.class.getDeclaredMethods()) {
                if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == Screen.class && m.getReturnType() == void.class) {
                    m.setAccessible(true);
                    m.invoke(client, screen);
                    return;
                }
            }
        } catch (Exception e) {
            TheSummonerMod.LOGGER.error("Erro ao abrir tela do Grimório", e);
        }
    }
}
