package dev.ticksync;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class TickSyncMod implements ClientModInitializer {
    private static final int TEST_TICKS = 60; // 3 Sekunden zum Zielen

    static MacroConfig config;
    static KeyMapping triggerKey;
    private static MacroSequence sequence;
    private static int testCountdown = -1;

    @Override
    public void onInitializeClient() {
        config = MacroConfig.load();
        MinecraftActions actions = new MinecraftActions(config);
        sequence = new MacroSequence(actions, () -> config.lastDelayTicks);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("ticksync", "main"));
        triggerKey = Platform.register(new TriggerKeyMapping(category, TickSyncMod::onTrigger));
        KeyMapping configKey = Platform.register(
                new KeyMapping("key.ticksync.config", InputConstants.KEY_K, category));
        KeyMapping cancelKey = Platform.register(
                new KeyMapping("key.ticksync.cancel", InputConstants.UNKNOWN.getValue(), category));

        ClientTickEvents.START_CLIENT_TICK.register(mc -> {
            actions.tick++;
            while (cancelKey.consumeClick()) cancel();
            sequence.onStartTick();
            tickTest(mc); // nach onStartTick: Phase 2 folgt frühestens im nächsten Tick
            while (configKey.consumeClick()) {
                if (!Platform.hasScreen(mc)) Platform.openScreen(mc, new ConfigScreen());
            }
        });
    }

    private static void onTrigger() {
        testCountdown = -1;
        sequence.trigger();
    }

    static void startTest() {
        sequence.cancel();
        testCountdown = TEST_TICKS;
    }

    static void cancel() {
        testCountdown = -1;
        sequence.cancel();
    }

    private static void tickTest(Minecraft mc) {
        if (testCountdown < 0) return;
        if (mc.player == null || Platform.hasScreen(mc)) {
            testCountdown = -1;
            return;
        }
        if (testCountdown % 20 == 0 && testCountdown > 0) {
            Platform.overlay(mc, Component.literal("TickSync-Test in " + testCountdown / 20 + " …"));
        }
        if (testCountdown-- == 0) sequence.trigger();
    }
}
