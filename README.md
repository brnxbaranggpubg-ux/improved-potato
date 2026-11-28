# improved-potato

Mobile compatibility work for CatLean on Minecraft Java 1.21.4 / Fabric.

## Current workaround

The supplied Zalith log showed an Android ARM64 HotSpot C1 compiler abort in `libjvm.so`. The companion workaround project is here:

[`catlean-mobile-c1-guard/`](catlean-mobile-c1-guard/)

It installs a runtime compiler directive that excludes CatLean classes from C1 compilation while leaving C2 enabled. It is a workaround, not a replacement for a patched Android Java 21 runtime.

## Build and verification

- JDK 21 target
- Fabric Loader client entrypoint
- Source and Gradle build files are in `catlean-mobile-c1-guard/`
- The locally built JAR passed archive integrity checks and a Java 21 HotSpot directive-registration harness
- Android Zalith runtime validation remains pending

See [MOBILE_ARM64_JVM_CRASH.md](MOBILE_ARM64_JVM_CRASH.md) for the original crash diagnosis.
