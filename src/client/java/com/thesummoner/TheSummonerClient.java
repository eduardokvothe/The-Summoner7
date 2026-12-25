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
import net.minecraft.client.renderer.entity.EntityRenderers;
import org.lwjgl.glfw.GLFW;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class TheSummonerClient implements ClientModInitializer {

    public static final KeyMapping OPEN_GRIMOIRE_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.the_summoner.open_grimoire",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_F,
                    KeyMapping.Category.MISC
            )
    );

    @Override
    public void onInitializeClient() {
        EntityRenderers.register(ModEntities.SALAMANDER, SalamanderRenderer::new);
        EntityRenderers.register(ModEntities.IMP_DEMON, SalamanderRenderer::new);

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
