# CatLean Mobile Crash Diagnosis — Android ARM64

## Environment from the supplied log

- Device architecture: Android ARM64
- Launcher: Zalith Launcher 2.4.10
- Runtime: `Internal-21`, OpenJDK `21.0.1-internal`
- Minecraft: `1.21.4`
- Fabric Loader: `0.20.1`
- CatLean: `0.0.4`

## Fatal error

The log ends with a native HotSpot VM failure:

```text
Internal Error (assembler_aarch64.hpp:264)
guarantee(chk == -1 || chk == 0) failed: Field too big for insn

Problematic frame:
libjvm.so
Address::encode_pair
```

This signature matches the OpenJDK AArch64 C1 compiler issue **JDK-8320682**. The crash is inside the Java runtime's ARM64 machine-code generator, not a normal exception thrown by CatLean's menu code.

The earlier Mojang `401` and Realms JWT errors are separate authentication failures. They do not explain this native VM abort.

A January 2025 Azul Zulu Java 21 release note lists `JDK-8320682` among the Java 21 fixes. This confirms that Java 21 builds with this fix exist; it does not prove that every Android runtime includes it. The reported `21.0.1-internal` runtime is much older than those patched distributions.

## What this means for a mod build

Changing or repacking CatLean's classes cannot repair an assertion inside `libjvm.so`. The current `improved-potato` repository has no source or Gradle project, so there is no mobile-recode source to compile yet.

The supplied CatLean JAR declares `All-Rights-Reserved`; this repository therefore does not mirror or redistribute that binary.

## Temporary diagnostic test

In the Zalith profile's **Custom Java Arguments**, add:

```text
-Xint
```

This disables JIT compilation and is only a diagnostic workaround. It can make Minecraft substantially slower. Launch the same world and open the menu again:

- If the native crash disappears, that supports the JIT/compiler diagnosis.
- If it still crashes, remove the argument and inspect the new fatal error report.

For a lasting fix, use a Zalith-compatible Android ARM64 Java 21 runtime that includes the fix for JDK-8320682. Do not assume that changing CatLean's JAR alone is sufficient.

## Additional evidence needed

The supplied log points to:

```text
hs_err_pid25396.log
```

That full HotSpot fatal-error report is needed to identify the exact Java method being compiled when the VM aborted. The uploaded `latest_game.log` does not contain that method-level compiler trace.

## References

- OpenJDK issue: https://bugs.openjdk.org/browse/JDK-8320682
- OpenJDK AArch64 assembler source: https://github.com/openjdk/jdk/blob/master/src/hotspot/cpu/aarch64/assembler_aarch64.hpp
- PojavLauncher documents Android ARM64 OpenJDK mobile runtimes: https://github.com/PojavLauncherTeam/PojavLauncher
