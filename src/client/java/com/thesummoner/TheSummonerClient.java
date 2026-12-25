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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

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
        registerEntityRendererSafe(ModEntities.SALAMANDER, SalamanderRenderer::new);
        registerEntityRendererSafe(ModEntities.IMP_DEMON, SalamanderRenderer::new);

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

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T extends Entity> void registerEntityRendererSafe(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        try {
            for (Method m : EntityRenderers.class.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers()) && m.getParameterCount() == 3
                        && Registry.class.isAssignableFrom(m.getParameterTypes()[0])) {
                    m.setAccessible(true);
                    Object registry = findRendererRegistry();
                    if (registry != null) {
                        m.invoke(null, registry, type, provider);
                        return;
                    }
                }
            }
            for (Method m : EntityRenderers.class.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers()) && m.getParameterCount() == 2) {
                    m.setAccessible(true);
                    m.invoke(null, type, provider);
                    return;
                }
            }
        } catch (Exception e) {
            TheSummonerMod.LOGGER.error("Erro ao registrar renderizador da entidade", e);
        }
    }

    private static Object findRendererRegistry() {
        String[] candidateClasses = {
                "net.minecraft.client.registries.ClientRegistries",
                "net.minecraft.client.renderer.entity.EntityRenderers",
                "net.minecraft.core.registries.BuiltInRegistries"
        };
        for (String className : candidateClasses) {
            try {
                Class<?> cls = Class.forName(className);
                for (Field f : cls.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) && Registry.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        Object val = f.get(null);
                        if (val != null && (f.getName().toLowerCase().contains("renderer") || cls.getSimpleName().contains("Client"))) {
                            return val;
                        }
                    }
                }
            } catch (Throwable ignored) {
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
