# Better Burning VFX

A simple client-side mod that makes fire cling to mobs and players.

![Vanilla and Better Burning VFX compared on a player](docs/comparison.gif)

Flames follow moving limbs, armor, and wool. Once the fire goes out, smoke trails off and scorch marks slowly fade. Fire damage and burn time stay vanilla.

## Installation

Pick the JAR for your Minecraft version and loader and drop it into your client’s `mods` folder. No server installation is needed.

| Minecraft Java | Loaders | Java | Source |
| --- | --- | --- | --- |
| 26.3 | Fabric, NeoForge | 25 | [26.3](https://github.com/Leo-T22/better-burning/tree/26.3) |
| 26.2 | Fabric, NeoForge | 25 | [main](https://github.com/Leo-T22/better-burning/tree/main) |
| 1.21.1 | Fabric, NeoForge | 21 | [1.21.1](https://github.com/Leo-T22/better-burning/tree/1.21.1) |
| 1.20.1 | Fabric, Forge | 17 | [1.20.1](https://github.com/Leo-T22/better-burning/tree/1.20.1) |

## Compatibility

Better Burning VFX supports **Entity Model Features (EMF)**, **GeckoLib**, and **Citadel**, including the version bundled with Alex’s Mobs Continued. These are optional. Support varies by renderer and Minecraft version.

If the fire misses part of a model, please include the mob’s name, your Minecraft version, loader, and any model or animation packs in your report. A screenshot helps.

## Development

Check out the branch for your Minecraft version. Run Gradle with JDK 25 and make JDK 21 available for the build tools. For 1.20.1, also install JDK 17.

```sh
./gradlew build
./gradlew :fabric:runClient
./gradlew :neoforge:runClient
```

On Windows, use `gradlew.bat`. On 1.20.1, use `:forge:runClient` for Forge. Each loader writes its JAR to its own `build/libs` directory. The shared rendering code lives in [common](common/src/main/java/dev/betterburning).

## License

All rights reserved. Modpacks may link to an official release or use a manifest that downloads it directly from the official platform. No bundled JARs, mirrors, or reuploads. See the [license](LICENSE) for details.
