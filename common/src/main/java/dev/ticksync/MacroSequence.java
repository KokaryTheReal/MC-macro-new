package dev.ticksync;

import java.util.function.IntSupplier;

/** Reine Ablaufsteuerung ohne Minecraft-Abhängigkeiten (dadurch ohne Spiel testbar). */
public final class MacroSequence {
    public interface Actions {
        /** Spieler in der Welt, kein Menü offen, Makro aktiv. */
        boolean canAct();
        /** Klicken ist gerade möglich (z. B. wird kein Item benutzt). */
        boolean canClick();
        /** @return true, wenn die Taste sofort wirkt; false, wenn Minecraft sie erst im nächsten Tick verarbeitet. */
        boolean pressFirstKey();
        void click();
        void pauseBetween();
        void selectTargetSlot();
        void pressLastKey();
    }

    private enum State { IDLE, ARMED, WAIT_LAST }

    private final Actions actions;
    private final IntSupplier lastDelayTicks;
    private State state = State.IDLE;
    private int wait;

    public MacroSequence(Actions actions, IntSupplier lastDelayTicks) {
        this.actions = actions;
        this.lastDelayTicks = lastDelayTicks;
    }

    public boolean isRunning() {
        return state != State.IDLE;
    }

    /** Phase 1: sofort beim Tastendruck, nicht tickgebunden. */
    public boolean trigger() {
        if (state != State.IDLE || !actions.canAct() || !actions.canClick()) return false;
        state = State.ARMED; // vor dem Tastendruck setzen: verhindert erneutes Auslösen
        wait = 0;
        if (!actions.pressFirstKey()) wait = 1;
        return true;
    }

    /** Aus ClientTickEvents.START_CLIENT_TICK aufrufen. */
    public void onStartTick() {
        if (state == State.IDLE) return;
        if (!actions.canAct()) {
            cancel();
            return;
        }
        if (state == State.WAIT_LAST) {
            if (--wait <= 0) finish();
            return;
        }
        if (wait > 0) {
            wait--;
            return;
        }
        if (!actions.canClick()) {
            cancel();
            return;
        }
        // Phase 2: Slotwechsel und Klick im selben Methodenaufruf = selber Client-Tick.
        // Erst wechseln, dann klicken: so verarbeitet es auch Vanilla (nötig für den Lunge-Swap).
        actions.selectTargetSlot();
        actions.pauseBetween();
        actions.click();
        // Phase 3
        wait = lastDelayTicks.getAsInt();
        if (wait <= 0) finish();
        else state = State.WAIT_LAST;
    }

    public void cancel() {
        state = State.IDLE;
        wait = 0;
    }

    private void finish() {
        actions.pressLastKey();
        state = State.IDLE;
    }
}
