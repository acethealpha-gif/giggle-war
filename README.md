# GIGGLE WAR

Turn-based PvP hero game - 2 players, 1 computer. Plain Java Swing, no libraries.

## Run it
**VS Code:** open this folder (`giggle-war`), open `src/Main.java`, press the Run button (or F5).
**Terminal:** `run.bat` (Windows) or `./run.sh`, or:
```
javac -d out src/*.java
java -cp out Main
```
Needs JDK 17 or newer (you have 25).

## Folders
- `src/`    the game (Defs.java has ALL the numbers: damage, items, cooldowns...)
- `assets/` your PNGs - see `assets/README.txt` for the exact file names
- `test/`   `EngineTest.java` checks the rules headless: `javac -d out src/Defs.java src/Fighter.java src/Engine.java test/EngineTest.java && java -cp out EngineTest`

## Flow of a turn
STORE (5 seconds: buy / sell, press READY to skip) -> ACTION (2 actions) -> END TURN (+10 diamonds, level up every 2 turns).
