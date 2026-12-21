package dev.ticksync;

import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Alle API-Unterschiede für Minecraft 26.3. */
final class Platform {
    static KeyMapping register(KeyMapping mapping) {
        return KeyMappingHelper.registerKeyMapping(mapping);
    }

    static boolean hasScreen(Minecraft mc) {
        return mc.gui.screen() != null;
    }

    static boolean isOpen(Minecraft mc, Screen screen) {
        return mc.gui.screen() == screen;
    }

    static void openScreen(Minecraft mc, Screen screen) {
        mc.gui.setScreen(screen);
    }

    static void overlay(Minecraft mc, Component text) {
        mc.player.sendOverlayMessage(text);
    }
}
