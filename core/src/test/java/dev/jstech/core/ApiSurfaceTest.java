/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.testkit.check.ApiSurface;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/**
 * What the series promises a mod built on it, and nothing more, checked with the test of the API's surface the Core's
 * test kit offers every mod ({@link ApiSurface}), over the sources of every mod of the series.
 *
 * <p>The promise is what sits in an {@code api} package, in a package its mod's API class lists as promised, or in
 * one of the few promised types that live where they belong; everything else in the series is its own business and
 * changes without a word. Every name a promised face says is followed to where it comes from, and it may only be the
 * promise's own, the language's or the game's; a promised package has to be its mod's own and explain itself in its
 * {@code package-info}. The promise is kept as a photo, one file per mod in {@code src/test/resources/api}, and a
 * failing run writes what the photo would have to say to {@code build/api-photo}, to be read and copied over.
 *
 * <p>The list below is the same one {@code docs/API.md} names, and the two are meant to be read together.
 */
class ApiSurfaceTest {

    /**
     * Ours that are part of the promise though they do not live in an api package.
     *
     * <p>Each is something an addon has to hold to do what the API is for: a registry it adds to, or a description of
     * a thing it is adding.
     */
    private static final Set<String> PROMISED = Set.of(
            // the registries an addon adds to
            "LanguageRegistry", "OperationTypeRegistry",
            // what it adds to them
            "IProgrammingLanguage", "OperationType", "IOperationArgs",
            // the computers: what a machine is, and what can be installed on one
            "IsaSpec", "IsaTranslator", "KernelDef", "OsDef", "SystemIsas", "ProgramSpec", "DesktopEnvironmentDef",
            "OperatingSpaceDef",
            // the engines a Mainframe can run to plan its network's work, and what they may offer
            "EngineDef", "EngineCapability",
            // the hardware: the sheet of each kind of part, and the kinds parts are made of
            "CpuSpec", "GpuSpec", "RamSpec", "DiskSpec", "MotherboardSpec", "PsuSpec", "IExpansionCardSpec",
            "PlainCardSpec", "RamGeneration", "PcieGeneration", "FormFactor", "ExpansionCardKind", "EraMedia",
            "CpuSocketId", "CpuDesign", "Microarchitecture", "IntegratedGraphics", "StorageTier", "ExpansionBus",
            "MediaFormat", "CoolerSpec", "CaseFanSpec", "ExpansionSlotGroup", "SlotWidth", "GpuLink", "QpuSpec",
            "RamForm",
            // the computers: what one is, the machine it is, how its case cools, and the chassis of a server
            "ComputerDef", "CaseParts", "CaseCooling", "HostScope", "RackChassis",
            "CaseStyle",
            // where a machine is found: the block it stands in, or the notebook it is, wherever that is carried
            "IHostAddress", "NotebookId",
            // what the definitions of systems, kernels, desktops and programs are made of
            "Platform", "MemoryShortfall", "OsCapability", "ShellKind", "ShellFamily", "PackageManagerKind",
            "InstallMode", "SchedulerKind", "FilesystemKind", "ProgramKind", "ProgramRequirement", "SoftwareHouse",
            "PanelStyle", "InstallerStyle", "InstallerPage", "InstallerChrome",
            // what a command of the prompt says, and where it exists
            "CommandScope", "CommandGroup", "CliOutput", "CliLine", "CliSpan", "CliStyle", "CliRun", "ITtyProcess",
            "ITtySink", "TtyQuestion",
            // what a network stores and writes down
            "StorageKey", "EventLevel",
            // what another mod's devices are made of, and the Mainframe a module of its own docks on
            "PrinterModel", "MonitorKind", "MainframeStyle",
            // what a model is built on
            "Architecture",
            // the Core's: a text-mode screen a terminal's program draws on, and the tube of a monitor
            "TextScreen", "Tube");

    /**
     * What the promise reached before it was followed to its end, each line a promised type and a type of the series
     * it names without promising: the debts of the promise as it stood, written down so no new one joins them.
     *
     * <p>None is left. A line would go when its type is promised or leaves the signature, and the test fails while a
     * line outlives its leak.
     */
    private static final Set<String> KNOWN_LEAKS = Set.of();

    /* Every mod of the series, its photos beside the Core's tests; run from the Core's folder. */
    private static final ApiSurface SURFACE = ApiSurface.builder()
            .modsUnder(Path.of("").toAbsolutePath().getParent())
            .apiClass("Js\\w+Api\\.java")
            .promised(PROMISED)
            .knownLeaks(KNOWN_LEAKS)
            .photos(Path.of("src", "test", "resources", "api"))
            .proposals(Path.of("build", "api-photo"))
            .build();

    @Test
    void api_reachesNothingThatIsNotPromised() {
        final List<String> wrong = SURFACE.leaks();

        assertEquals(List.of(), wrong, () -> String.join("\n", wrong));
    }

    @Test
    void api_isWhereItIsSaidToBe() {
        final List<Path> found = SURFACE.apiSources();

        assertTrue(found.stream().anyMatch(path -> path.endsWith("JsCoreApi.java")), () -> "found " + found);
        assertTrue(found.stream().anyMatch(path -> path.endsWith("JsComputersApi.java")));
        assertTrue(found.stream().anyMatch(path -> path.endsWith("ComputersRegisterEvent.java")));
        assertTrue(found.stream().anyMatch(path -> path.endsWith("JsIndustrialApi.java")));
    }

    @Test
    void api_promisedPackagesAreTheModsOwnAndExplained() {
        final List<String> wrong = SURFACE.packageProblems();

        assertEquals(List.of(), wrong, () -> String.join("\n", wrong));
    }

    @Test
    void api_isWhatItsPhotoSays() {
        final List<String> wrong = SURFACE.photoProblems();

        assertEquals(List.of(), wrong, () -> String.join("\n", wrong));
    }

    @Test
    void api_versionIsTheNewestNumberInItsPhoto() {
        final List<String> wrong = SURFACE.versionProblems();

        assertEquals(List.of(), wrong, () -> String.join("\n", wrong));
    }

    /** A plain number would be copied into the add-on that reads it, which then checks what it was built with. */
    @Test
    void api_versionIsNoConstantTheCompilerCopies() throws IOException {
        final Pattern copied = Pattern.compile("\\bint\\s+VERSION\\s*=\\s*\\d+\\s*;");
        for (final Path source : SURFACE.apiSources()) {
            if (source.getFileName().toString().matches("Js\\w+Api\\.java")) {
                assertFalse(copied.matcher(Files.readString(source)).find(), () -> source + " says a constant");
            }
        }
    }

    @Test
    void api_marksExperimentalExactlyWhatIsNewerThanTheStableVersion() {
        final List<String> wrong = SURFACE.experimentalProblems();

        assertEquals(List.of(), wrong, () -> String.join("\n", wrong));
    }
}
