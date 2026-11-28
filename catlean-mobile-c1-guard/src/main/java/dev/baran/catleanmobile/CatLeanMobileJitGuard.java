package dev.baran.catleanmobile;

import net.fabricmc.api.ClientModInitializer;

import javax.management.MBeanServer;
import javax.management.ObjectName;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Runtime workaround for an ARM64 HotSpot C1 assembler failure.
 * It excludes CatLean package methods from C1 compilation only; C2 remains enabled.
 * This does not replace the required patched Android JRE for a permanent fix.
 */
public final class CatLeanMobileJitGuard implements ClientModInitializer {
    private static final AtomicBoolean APPLIED = new AtomicBoolean(false);
    private static final String DIRECTIVE =
            "[{\"match\":\"funny/catlean/*.*\",\"c1\":{\"Exclude\":true}}]";

    @Override
    public void onInitializeClient() {
        if (!APPLIED.compareAndSet(false, true)) return;

        try {
            Path directives = Files.createTempFile("catlean-mobile-c1-guard-", ".json");
            Files.writeString(directives, DIRECTIVE, StandardCharsets.UTF_8);

            MBeanServer server = ManagementFactory.getPlatformMBeanServer();
            ObjectName diagnostic = new ObjectName("com.sun.management:type=DiagnosticCommand");
            Object result = server.invoke(
                    diagnostic,
                    "compilerDirectivesAdd",
                    new Object[]{new String[]{directives.toAbsolutePath().toString()}},
                    new String[]{"[Ljava.lang.String;"}
            );

            System.out.println("[CatLean Mobile JIT Guard] C1 exclusion applied to funny/catlean/*.*; C2 remains enabled. " + result);
        } catch (Throwable error) {
            System.err.println("[CatLean Mobile JIT Guard] Could not apply the C1 workaround. A patched Android Java 21 runtime is still required.");
            error.printStackTrace();
        }
    }
}
