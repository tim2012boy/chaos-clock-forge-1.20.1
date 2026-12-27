# Chaos Clock

A random-events survival mod for **Minecraft 1.20.1 / Forge 47.4.x**.

## Start the chaos
The world timer does not run when a new world is created. Craft **Начало веселья** from 2 paper and 1 stick in the vertical pattern (paper / stick / paper), then use it once to start the shared world timer.

## Features
- A shared world timer (10 seconds by default).
- Four difficulty modes: Easy, Normal, Hard and Endless.
- Timer progress is saved in world data; the first use of Начало веселья activates it.
- Press **O** to open the difficulty and settings menu.
- HUD timer, event counter, last event and Luck Catalyst status.
- Operator command: `/skip events to 500`.
- Secret Luck Catalyst recipe: 3 dirt + 6 sticks in any arrangement.
- Secret upgraded catalyst recipe: one Luck Catalyst in the center surrounded by 8 stone blocks.
- The Infinity Blade drops once when the event counter reaches 500. It has extreme damage and does not lose durability.
- Ordinary iron swords can appear in the positive event pool.

## Build
Use Java 17 and Gradle 8.8:
```bash
gradle build
```
The JAR is written to `build/libs/`.

## GitHub Actions
Every push to `main` and every manual workflow dispatch builds the mod and uploads the JAR as an artifact.
