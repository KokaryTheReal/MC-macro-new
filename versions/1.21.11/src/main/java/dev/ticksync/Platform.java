package dev.ticksync;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Alle API-Unterschiede für Minecraft 1.21.11. */
final class Platform {
    static KeyMapping register(KeyMapping mapping) {
        return KeyBindingHelper.registerKeyBinding(mapping);
    }

    static boolean hasScreen(Minecraft mc) {
        return mc.screen != null;
    }

    static boolean isOpen(Minecraft mc, Screen screen) {
        return mc.screen == screen;
    }

    static void openScreen(Minecraft mc, Screen screen) {
        mc.setScreen(screen);
    }

    static void overlay(Minecraft mc, Component text) {
        mc.player.displayClientMessage(text, true);
    }
}
