# CatLean Mobile C1 Guard

A companion Fabric mod for CatLean 0.0.4 on Minecraft 1.21.4.

## What it changes

The supplied Android log ends in a HotSpot ARM64 native failure:

```text
Internal Error (assembler_aarch64.hpp:264)
guarantee(chk == -1 || chk == 0) failed: Field too big for insn
Problematic frame: libjvm.so / Address::encode_pair
```

The runtime reports OpenJDK 21.0.1-internal. This failure signature matches the AArch64 C1 compiler issue JDK-8320682. A mod cannot patch the native `libjvm.so` implementation, so this companion mod installs a HotSpot compiler directive at client initialization. The directive excludes `funny.catlean/*.*` methods from C1 compilation while leaving C2 enabled.

## Install

1. Keep the existing CatLean JAR in the Fabric `mods` folder.
2. Put `CatLean-Mobile-C1-Guard-v001.jar` in the same `mods` folder.
3. Launch Minecraft 1.21.4 with Java 21.
4. Check the log for:
   `[CatLean Mobile JIT Guard] C1 exclusion applied...`

Do not replace CatLean with this JAR; it is a companion mod.

## Verification and limitations

- JAR archive integrity checked.
- The runtime directive was registered and verified using a local Java 21 HotSpot test harness.
- It has **not** yet been tested inside Zalith's Android Internal-21 runtime.
- If the log says the directive could not be applied, the runtime may not expose HotSpot's DiagnosticCommand MBean.
- This is a targeted workaround, not a replacement for an Android ARM64 Java 21 runtime containing the upstream JDK-8320682 fix.
- If the fatal error persists, provide the matching `hs_err_pid*.log`; its `Current CompileTask` section is needed to identify the actual compiled class and method.

## Build

Requires JDK 21 and Gradle:

```sh
gradle build
```

Output: `build/libs/CatLean-Mobile-C1-Guard-0.0.1.jar`.

## Upstream references

- [JDK-8320682 release-note entry (JDK 21 backport list)](https://storage.shipilev.net/backports-monitor/parity-21.html)
- [OpenJDK AArch64 assembler source](https://github.com/openjdk/jdk/blob/master/src/hotspot/cpu/aarch64/assembler_aarch64.hpp)
