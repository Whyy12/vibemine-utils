# VibeMine Utils

VibeMine Utils is a client-side Fabric mod that helps track VibeMine pickaxe upgrade requirements and the ore available in your inventory and opened vaults.

## Features

- Displays the currently tracked pickaxe and its upgrade requirements in the HUD.
- Shows progress bars for each required ore.
- Combines ore found in the player inventory with ore recorded from opened Vault containers.
- Displays current and required ore counts, including stack and remainder-block totals.
- Stores vault totals and upgrade requirements locally between sessions.

## Requirements

- Minecraft `26.3`
- Fabric Loader `0.20.1` or newer
- Fabric API
- Java `25` or newer

The mod is client-side and is intended for use with VibeMine (play.vibemine.io).

## Building

Clone the repository and run the Gradle build:

```powershell
.\gradlew.bat build
```

The built mod jar is created in:

```text
build/libs/
```

To launch a development client:

```powershell
.\gradlew.bat runClient
```

## Installation

1. Install a compatible Fabric Loader and Fabric API for Minecraft `26.3`.
2. Download or build the VibeMine Utils jar.
3. Place the jar in your Minecraft `mods` directory.
4. Launch the Fabric client.

## Configuration and saved data

The mod saves client data under:

```text
.minecraft/config/vibemine_utils/
```

The directory may contain:

- `requirements.json` - detected pickaxe upgrade requirements.*
- `vaults.json` - ore totals recorded from opened Vault containers.*

Note: These configuration files are machine-formatted, do not edit manually.

## Development

Source code is split into common and client source sets:

```text
src/main/
src/client/
```

Useful commands:

```powershell
.\gradlew.bat build
.\gradlew.bat test
.\gradlew.bat runClient
```

## License

All rights reserved.
