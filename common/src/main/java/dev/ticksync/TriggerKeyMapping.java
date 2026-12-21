package dev.ticksync;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

/** Reagiert direkt beim Tastendruck (nicht erst im Tick) und ignoriert Tastenwiederholung. */
final class TriggerKeyMapping extends KeyMapping {
    private final Runnable onPress;

    TriggerKeyMapping(KeyMapping.Category category, Runnable onPress) {
        super("key.ticksync.trigger", InputConstants.KEY_R, category);
        this.onPress = onPress;
    }

    @Override
    public void setDown(boolean down) {
        boolean wasDown = isDown();
        super.setDown(down);
        if (down && !wasDown) onPress.run();
    }
}
