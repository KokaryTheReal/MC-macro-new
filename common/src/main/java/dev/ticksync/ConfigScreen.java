package dev.ticksync;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Nutzt nur Widgets (kein eigenes Rendering), daher für beide Versionen identisch. */
final class ConfigScreen extends Screen {
    private enum Capture { NONE, TRIGGER, FIRST, LAST }

    private Capture capture = Capture.NONE;
    private String status = "";

    ConfigScreen() {
        super(Component.literal("TickSync Macro"));
    }

    @Override
    protected void init() {
        MacroConfig c = TickSyncMod.config;
        label(8, "TickSync Macro");

        button(0, 0, "Makro: " + (c.enabled ? "AN" : "AUS"), () -> {
            c.enabled = !c.enabled;
            if (!c.enabled) TickSyncMod.cancel();
        });
        button(1, 0, "Trigger-Key: " + keyText(Capture.TRIGGER, TickSyncMod.triggerKey.saveString()),
                () -> capture = Capture.TRIGGER);
        button(0, 1, "Erste Taste: " + keyText(Capture.FIRST, c.firstKey), () -> capture = Capture.FIRST);
        button(1, 1, "Letzte Taste: " + keyText(Capture.LAST, c.lastKey), () -> capture = Capture.LAST);
        button(0, 2, "Hotbar-Slot: " + c.slot, () -> c.slot = c.slot % 9 + 1);
        button(1, 2, "Klick: " + (c.rightClick ? "Rechtsklick" : "Linksklick"), () -> c.rightClick = !c.rightClick);
        button(0, 3, "Abstand: " + c.delayMs + " ms", () -> c.delayMs = (c.delayMs + 1) % 6);
        button(1, 3, "Letzte Taste nach: " + c.lastDelayTicks + " Tick(s)",
                () -> c.lastDelayTicks = (c.lastDelayTicks + 1) % 6);
        button(0, 4, "Testen (3 s)", () -> {
            TickSyncMod.startTest();
            onClose();
        });
        button(1, 4, "Abbrechen", () -> {
            TickSyncMod.cancel();
            status = "Laufendes Makro abgebrochen";
        });
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(width / 2 - 75, 32 + 5 * 24, 150, 20).build());
        label(32 + 6 * 24, status);
    }

    private void label(int y, String text) {
        Component component = Component.literal(text);
        StringWidget widget = new StringWidget(component, font);
        widget.setPosition((width - widget.getWidth()) / 2, y);
        addRenderableWidget(widget);
    }

    private void button(int column, int row, String text, Runnable action) {
        addRenderableWidget(Button.builder(Component.literal(text), b -> {
            status = "";
            action.run();
            if (Platform.isOpen(minecraft, this)) rebuildWidgets();
        }).bounds(width / 2 - 155 + column * 160, 32 + row * 24, 150, 20).build());
    }

    private String keyText(Capture target, String keyName) {
        return capture == target ? "> Taste? <"
                : InputConstants.getKey(keyName).getDisplayName().getString();
    }

    private void assign(InputConstants.Key key) {
        MacroConfig c = TickSyncMod.config;
        String name = key.getName();
        String trigger = TickSyncMod.triggerKey.saveString();
        boolean clash = capture == Capture.TRIGGER
                ? name.equals(c.firstKey) || name.equals(c.lastKey)
                : name.equals(trigger);
        if (clash) {
            status = "Trigger-Key muss sich von erster/letzter Taste unterscheiden";
        } else if (capture == Capture.TRIGGER) {
            TickSyncMod.triggerKey.setKey(key);
            KeyMapping.resetMapping();
            minecraft.options.save();
        } else if (capture == Capture.FIRST) {
            c.firstKey = name;
        } else {
            c.lastKey = name;
        }
        capture = Capture.NONE;
        rebuildWidgets();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (capture == Capture.NONE) return super.keyPressed(event);
        if (event.isEscape()) {
            capture = Capture.NONE;
            rebuildWidgets();
        } else {
            assign(InputConstants.getKey(event));
        }
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (capture == Capture.NONE) return super.mouseClicked(event, doubleClick);
        assign(InputConstants.Type.MOUSE.getOrCreate(event.button()));
        return true;
    }

    @Override
    public void onClose() {
        TickSyncMod.config.save();
        Platform.openScreen(minecraft, null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
