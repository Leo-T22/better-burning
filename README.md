# Better Burning

A client-side Minecraft mod that makes fire cling to mobs and players. Flames follow the model as it moves. Once the fire goes out, smoke trails off and the char slowly fades.

| Minecraft | Branch | Java | Loaders |
| --- | --- | --- | --- |
| 26.2 | [main](https://github.com/Leo-T22/better-burning/tree/main) | 25 | Fabric, NeoForge |
| 1.21.1 | [1.21.1](https://github.com/Leo-T22/better-burning/tree/1.21.1) | 21 | Fabric, NeoForge |

## Building

Check out the branch for your Minecraft version. Run Gradle with JDK 25. For 1.21.1, install JDK 21 as well so Gradle can compile and run the game with it. Run `./gradlew build` (Windows: `gradlew.bat build`). The client jars are in `fabric/build/libs` and `neoforge/build/libs`. Install only the jar for your loader in the client mods folder.

Run a development client with `./gradlew :fabric:runClient` or `./gradlew :neoforge:runClient`.

## License

All rights reserved. Modpacks may reference the mod only if each user downloads it directly from a platform where the author published that release. No bundled JARs, reuploads, or mirrors. See the [license](LICENSE) for details.
