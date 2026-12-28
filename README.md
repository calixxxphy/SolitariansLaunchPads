# SolitariansLaunchPads

Free-movement vertical launch pads for the SOLITARIANS Minecraft server.

## Requirements
- Paper or a compatible Bukkit server
- Java 21 or newer

## Build
Run `mvn package`. The plugin JAR will be created in `target/solitarians-launchpads-1.0.0.jar`.

## Install
1. Copy the JAR into the server's `plugins` folder.
2. Restart the server.
3. Stand on the block that should act as a launch pad and run `/launchpad set`.

## Commands
- `/launchpad` — Show help.
- `/launchpad set` — Register the block directly below you.
- `/launchpad power <number>` — Set upward launch strength (greater than 0, maximum 5).
- `/launchpad remove` — Remove the registered pad below you.
- `/launchpad reload` — Reload the config.

All management commands require `solitarianslaunchpads.admin` (default: operators).

There is no cooldown, no fixed destination, no automatic steering, and no teleporting. Players can freely move in every direction while airborne. The pad gives only an upward velocity boost, with violet and pink dust particles and no launch sound.
