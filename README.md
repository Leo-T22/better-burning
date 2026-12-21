# Better Burning

A client-side Minecraft mod that makes fire cling to mobs and players. Flames follow the model as it moves. Once the fire goes out, smoke trails off and the char slowly fades.

| Minecraft | Branch | Java | Loaders |
| --- | --- | --- | --- |
| 26.2 | [main](https://github.com/Leo-T22/better-burning/tree/main) | 25 | Fabric, NeoForge |
| 1.21.1 | [1.21.1](https://github.com/Leo-T22/better-burning/tree/1.21.1) | 21 | Fabric, NeoForge |

## Building

Check out the branch for your Minecraft version and use the Java version above. Run `./gradlew build` (Windows: `gradlew.bat build`). The client jars are in `fabric/build/libs` and `neoforge/build/libs`. Install only the jar for your loader in the client mods folder.

Run a development client with `./gradlew :fabric:runClient` or `./gradlew :neoforge:runClient`.

## License

[MIT](LICENSE)
