# TickSync Macro (Fabric) – Minecraft 1.21.11 und 26.3

Ablauf: `Taste 4 → nächster Client-Tick → Linksklick → Slot 6 → Taste 4`

## Stand
- Quellcode und Gradle-Projekt sind vollständig.
- **Es liegen keine JARs bei, und keine der beiden Versionen wurde kompiliert oder im Spiel getestet.**
  Beim Erstellen waren Fabric-Maven und die Mojang-Server nicht erreichbar.
- Getestet ist nur die Ablauflogik (`bash tests/run-tests.sh`, 5 Fälle, ohne Minecraft).
- Die wichtigsten Minecraft-Methodennamen wurden gegen den Fabric-API-Quellcode geprüft, nicht alle.

## JARs bauen

**A) Ohne Installation über GitHub:** Ordner als neues Repository pushen (z. B. mit GitHub Desktop,
der versteckte Ordner `.github` muss dabei sein). Unter *Actions* läuft `build`; danach die Artefakte
`ticksync-macro-1.21.11` und `ticksync-macro-26.3` herunterladen.

**B) Lokal (Windows):** JDK 25 installieren, `JAVA_HOME` darauf setzen, dann im Projektordner:

    gradlew.bat -p versions\1.21.11 build
    gradlew.bat -p versions\26.3 build

(Linux/macOS: `./gradlew -p versions/26.3 build`.) Die JAR liegt in `versions/<version>/build/libs/`.

## Installation
1. Fabric Loader (ab 0.20.1) für die gewünschte Version installieren: https://fabricmc.net/use/
2. Die passende Fabric API in den `mods`-Ordner legen: `0.141.7+1.21.11` bzw. `0.170.0+26.3`.
3. Die passende TickSync-JAR dazulegen (`%appdata%\.minecraft\mods`).

Java: 1.21.11 braucht Java 21, 26.3 braucht Java 25 (der offizielle Launcher bringt es mit).

## Bedienung
| Taste | Funktion |
|---|---|
| R | Makro auslösen (änderbar) |
| K | Konfiguration öffnen |
| nicht belegt | Abbrechen (in *Steuerung* belegbar) |

Im Menü: An/Aus, Trigger, erste/letzte Taste, Hotbar-Slot, Links-/Rechtsklick, Abstand 0–5 ms,
Ticks bis zur letzten Taste (0–5), Testen (startet nach 3 s), Abbrechen. Ein offenes Menü bricht
das Makro immer ab. Als Trigger eine sonst unbenutzte Taste wählen.

## Timing
| Zeitpunkt | Aktion |
|---|---|
| Tastendruck (sofort) | Slot 4 wählen |
| nächster `START_CLIENT_TICK` | Klick, ca. 1 ms warten, Slot 6 – ein einziger Methodenaufruf |
| 1 Tick später (Standard) | Slot 4 wählen |

- **Warum nicht einfach Tasten simulieren?** Vanilla verarbeitet in `handleKeybinds()` zuerst die
  Hotbar-Tasten und dann den Angriff. Der Slot würde also *vor* dem Klick wechseln. Die Mod ruft
  deshalb `startAttack()` direkt auf.
- Folge: **Der Treffer zählt mit dem Item aus Slot 4**, nicht mit dem aus Slot 6.
- Garantiert ist derselbe *Client*-Tick. Der Server bekommt die Pakete in dieser Reihenfolge,
  kann sie bei Netzwerkschwankungen aber in verschiedenen Server-Ticks verarbeiten.
- Der 1-ms-Abstand hat serverseitig praktisch keine Wirkung; `0` ist ebenso gültig.
- Ist die erste Taste keine Hotbar-Taste, wartet die Mod einen Tick länger, damit Vanilla sie
  vor dem Klick verarbeitet.

## SteelSeries GG: Trigger-Button
1. SteelSeries GG öffnen → **Engine** → Maus auswählen.
2. Den gewünschten Button anklicken und als **einzelne Tastaturtaste `R`** belegen
   (kein aufgezeichnetes Makro mit mehreren Tasten oder Pausen).
3. **Save** klicken.
4. In Minecraft testen. Bei anderer Taste: `K` → *Trigger-Key* → Maustaste drücken.

Ohne GG geht es auch: `K` → *Trigger-Key* → Seitentaste direkt drücken (Maus 4/5).

## Im Spiel prüfen
1. Einzelspielerwelt, Items in Slot 4 und 6, auf einen Mob zielen, `R` drücken.
2. In `logs/latest.log` erscheint je Auslösung: `Tick N: Klick + Slot 6 (Abstand … µs)`.
3. Prüfen: genau ein Schlag (mit Slot 4), danach kurz Slot 6, dann wieder Slot 4.

## Serverregeln
Viele Server (z. B. Hypixel) verbieten Makros, die mit einem Druck mehrere Aktionen ausführen;
das kann zum Bann führen. Nur im Einzelspieler oder dort nutzen, wo es ausdrücklich erlaubt ist.
