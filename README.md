# Chaos Clock

A random-events survival mod for **Minecraft 1.20.1 / Forge 47.4.x**.

## Features
- A shared world timer that triggers a random event every 10 seconds by default.
- Four difficulty modes: Easy, Normal, Hard and Endless.
- Event progress is stored in the Overworld saved data and resets when a player dies.
- Press **O** to open the difficulty menu.
- HUD timer, event counter, last event and Luck Catalyst status.
- Secret shapeless crafting recipe: exactly 3 dirt + 6 sticks in any arrangement.
- The Luck Catalyst improves the next 5 event rolls: +25 percentage points to good outcomes and 2x rare-reward chance.
- GitHub Actions builds the mod JAR automatically.

## Build
Use Java 17 and Gradle 8.8:
```bash
gradle build
```
The JAR is written to `build/libs/`.

## GitHub Actions
Every push to `main` and every manual workflow dispatch builds the mod and uploads the JAR as an artifact.
