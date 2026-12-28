# SolitariansLaunchPads

Custom destination launch pads for the SOLITARIANS Minecraft server.

## Requirements
- Paper or a compatible Bukkit server
- Java 21 or newer

## Build
Run `mvn package`. The plugin JAR will be created in `target/solitarians-launchpads-1.0.0.jar`.

## Install
1. Copy the JAR into the server's `plugins` folder.
2. Restart the server.
3. Stand on the block that should act as the launch pad and run `/launchpad set`.
4. Stand at the destination and run `/launchpad destination`.

## Commands
- `/launchpad` — Show help.
- `/launchpad set` — Register the block directly below you.
- `/launchpad destination` — Save your current location as the destination.
- `/launchpad power <number>` — Set launch strength (greater than 0, maximum 5).
- `/launchpad remove` — Remove the registered pad below you.
- `/launchpad reload` — Reload the config.

All management commands require `solitarianslaunchpads.admin` (default: operators).

There is no cooldown. The plugin uses violet and pink dust particles and does not play a launch sound.
