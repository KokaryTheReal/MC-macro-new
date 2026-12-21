package dev.ticksync;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ticksync.mixin.GameModeInvoker;
import dev.ticksync.mixin.MinecraftInvoker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Eingabesimulation. Wird ausschließlich auf dem Client-Thread aufgerufen. */
final class MinecraftActions implements MacroSequence.Actions {
    private final MacroConfig config;
    private long swapNanos;
    long tick;

    MinecraftActions(MacroConfig config) {
        this.config = config;
    }

    @Override
    public boolean canAct() {
        Minecraft mc = Minecraft.getInstance();
        return config.enabled && mc.player != null && mc.gameMode != null
                && !Platform.hasScreen(mc) && !mc.player.isSpectator();
    }

    @Override
    public boolean canClick() {
        return !Minecraft.getInstance().player.isUsingItem();
    }

    @Override
    public boolean pressFirstKey() {
        return press(config.firstKey);
    }

    @Override
    public void pressLastKey() {
        press(config.lastKey);
    }

    /** Direkt aufgerufen, also sicher nach dem Slotwechsel und im selben Tick. */
    @Override
    public void click() {
        long gap = (System.nanoTime() - swapNanos) / 1000;
        MinecraftInvoker mc = (MinecraftInvoker) Minecraft.getInstance();
        if (config.rightClick) mc.ticksync$startUseItem();
        else mc.ticksync$startAttack();
        MacroConfig.LOG.info("Tick {}: Slot {} + Klick (Abstand {} µs)", tick, config.slot, gap);
    }

    /** Kurzes aktives Warten (max. 5 ms); Thread.sleep wäre unter Windows zu ungenau. */
    @Override
    public void pauseBetween() {
        long end = swapNanos + config.delayMs * 1_000_000L;
        while (System.nanoTime() < end) Thread.onSpinWait();
    }

    @Override
    public void selectTargetSlot() {
        swapNanos = System.nanoTime();
        selectSlot(config.slot - 1);
    }

    private boolean press(String keyName) {
        KeyMapping[] hotbar = Minecraft.getInstance().options.keyHotbarSlots;
        for (int i = 0; i < hotbar.length; i++) {
            if (hotbar[i].saveString().equals(keyName)) {
                selectSlot(i); // Hotbar-Taste: wirkt sofort
                return true;
            }
        }
        // Andere Taste: Vanilla verarbeitet sie beim nächsten handleKeybinds().
        InputConstants.Key key = InputConstants.getKey(keyName);
        KeyMapping.set(key, true);
        KeyMapping.click(key);
        KeyMapping.set(key, false);
        return false;
    }

    private static void selectSlot(int index) {
        Minecraft mc = Minecraft.getInstance();
        mc.player.getInventory().setSelectedSlot(index);
        // Paket sofort senden, damit die Reihenfolge beim Server feststeht.
        ((GameModeInvoker) mc.gameMode).ticksync$ensureHasSentCarriedItem();
    }
}
