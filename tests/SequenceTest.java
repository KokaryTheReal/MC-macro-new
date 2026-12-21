import dev.ticksync.MacroSequence;
import java.util.ArrayList;
import java.util.List;

/** Testet die Ablauflogik mit einer Attrappe statt Minecraft. */
public class SequenceTest {
    static final class Fake implements MacroSequence.Actions {
        final List<String> log = new ArrayList<>();
        int tick = 0;
        boolean act = true, click = true, instant = true;
        private void add(String s) { log.add(tick + ":" + s); }
        public boolean canAct() { return act; }
        public boolean canClick() { return click; }
        public boolean pressFirstKey() { add("first"); return instant; }
        public void click() { add("click"); }
        public void pauseBetween() { }
        public void selectTargetSlot() { add("slot"); }
        public void pressLastKey() { add("last"); }
    }

    static void run(Fake f, MacroSequence s, int ticks) {
        for (int i = 0; i < ticks; i++) { f.tick++; s.onStartTick(); }
    }

    static void expect(String name, Fake f, String... want) {
        if (!f.log.equals(List.of(want))) throw new AssertionError(name + ": " + f.log);
        System.out.println("OK  " + name + " " + f.log);
    }

    public static void main(String[] args) {
        Fake f = new Fake();
        MacroSequence s = new MacroSequence(f, () -> 1);
        s.trigger();
        s.trigger(); // zweiter Druck wird ignoriert
        run(f, s, 5);
        expect("Standardablauf", f, "0:first", "1:click", "1:slot", "2:last");

        f = new Fake();
        s = new MacroSequence(f, () -> 0);
        s.trigger();
        run(f, s, 3);
        expect("Letzte Taste im selben Tick", f, "0:first", "1:click", "1:slot", "1:last");

        f = new Fake();
        f.instant = false;
        s = new MacroSequence(f, () -> 1);
        s.trigger();
        run(f, s, 5);
        expect("Erste Taste ist keine Hotbar-Taste", f, "0:first", "2:click", "2:slot", "3:last");

        f = new Fake();
        s = new MacroSequence(f, () -> 1);
        s.trigger();
        f.act = false;
        run(f, s, 1);
        f.act = true;
        run(f, s, 3);
        expect("Menue offen bricht ab", f, "0:first");
        if (s.isRunning()) throw new AssertionError("laeuft noch");

        f = new Fake();
        f.click = false;
        s = new MacroSequence(f, () -> 1);
        s.trigger();
        run(f, s, 2);
        expect("Item in Benutzung: kein Start", f);
    }
}
