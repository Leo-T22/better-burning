# Better Burning VFX

A client-side visual mod that makes fire cling to mobs and players. Flames follow the model as it moves. Once the fire goes out, smoke trails off and the char slowly fades. Fire damage and duration stay vanilla.

This branch targets **Minecraft Java 1.20.1** on **Fabric** and **Forge**. Install the JAR for your loader in your client’s `mods` folder.

## Building

Use Java 17 for Minecraft. Run Gradle with JDK 25 and install JDK 21 for the Forge build tools. Run `./gradlew build` or `gradlew.bat build` on Windows. The installable JARs are in `fabric/build/libs` and `forge/build/libs`.

Start a development client with `./gradlew :fabric:runClient` or `./gradlew :forge:runClient`.

## License

All rights reserved. Modpacks may reference the mod only if each user downloads it directly from a platform where the author published that release. No bundled JARs, reuploads, or mirrors. See the [license](LICENSE) for details.
