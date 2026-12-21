# Better Burning VFX

A client-side visual mod that makes fire cling to mobs and players. Flames follow the model as it moves. Once the fire goes out, smoke trails off and the char slowly fades. Fire damage and duration stay vanilla.

This branch targets **Minecraft Java 26.3** on **Fabric** and **NeoForge**. Install the JAR for your loader in your client’s `mods` folder.

## Building

Use Java 25 for Minecraft and Gradle. Install JDK 21 for the NeoForge build tools. Run `./gradlew build` or `gradlew.bat build` on Windows. The installable JARs are in `fabric/build/libs` and `neoforge/build/libs`.

Start a development client with `./gradlew :fabric:runClient` or `./gradlew :neoforge:runClient`.

## License

All rights reserved. Modpacks may reference the mod only if each user downloads it directly from a platform where the author published that release. No bundled JARs, reuploads, or mirrors. See the [license](LICENSE) for details.
