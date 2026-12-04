# BlockSwap 1.4.0 — Minecraft 26.3 porting scaffold

## Updated build target

- Minecraft 26.3
- Fabric Loader 0.20.1
- Fabric API 0.166.0+26.3
- Fabric Loom 1.19-SNAPSHOT
- Gradle 9.6.0
- Java 25
- Unobfuscated Minecraft classes (no Yarn mappings)

## Important: source migration is not complete

The original source was written for Minecraft 1.21.11 with Yarn names. Minecraft 26.1+ is unobfuscated and Fabric no longer maintains Yarn mappings. The Java sources and mixins in this archive still contain 1.21.11 imports, method names and injection targets. They must be migrated to Mojang's 26.3 names and APIs, then all mixin targets must be checked against 26.3 bytecode. In particular, rendering, item model, block particle/sound and GUI hooks need a manual review.

This archive is therefore a **build-configuration porting scaffold**, not a finished playable 26.3 mod and not a tested JAR. Do not install it as though it were complete. The Mod Menu artifact version is retained from the source project and must also be verified for 26.3.

## Build environment

Use JDK 25 and Gradle 9.6.0 or the included wrapper configuration. Once the source and mixins have been migrated, run:

```bash
./gradlew build
```

On Windows:

```bat
gradlew.bat build
```

## Migration reference

Fabric's official 26.3 guidance explains the new Loom plugin, Java/toolchain requirements and code migration process:
https://docs.fabricmc.net/develop/porting/index

Fabric's mapping migration guide explains why Yarn must be replaced and why mixins need manual review:
https://docs.fabricmc.net/develop/porting/mappings/
