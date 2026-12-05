/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.edit.project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.sigma.DiagnosticBag;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.vm.listing.AsmProgram;
import dev.jstech.computers.vm.listing.AsmReader;
import dev.jstech.computers.vm.program.IHost;
import dev.jstech.computers.vm.program.IWorldFunction;
import dev.jstech.computers.vm.program.Process;
import dev.jstech.computers.vm.program.ProgramImage;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * The system a new Σ operating system project starts as: each part in a folder of its own, and every part built the
 * way the build builds it, so a player's first build of it succeeds.
 */
class SystemPartsTemplateTest {

    private static final Map<String, String> FILES = SystemPartsTemplate.files("Sample");

    @Test
    void files_startWithTheProjectFileAndKeepEachPartInItsFolder() {
        assertEquals("Sample." + OsProject.EXTENSION, FILES.keySet().iterator().next());
        for (final String path : FILES.keySet()) {
            assertTrue(path.endsWith(OsProject.EXTENSION) || path.indexOf('/') > 0, path);
        }
        assertTrue(FILES.containsKey(SystemPartsTemplate.FIRST));
    }

    @Test
    void bootSector_buildsByItself() {
        assertBuilt("boot", SigmaCompiler.compile(part("boot"), AsmProgram.DEFAULT_ISA, LanguageLevel.SIGMA));
    }

    /** The kernel is one listing: its own files with the drivers, the file system and init linked in. */
    @Test
    void kernel_buildsWithTheDriversAndInitLinkedIn() {
        final List<SourceFile> kernel = new ArrayList<>();
        for (final String part : List.of("kernel", "drivers", "fs", "init")) {
            kernel.addAll(part(part));
        }
        final SigmaCompiler.Result built = SigmaCompiler.compile(kernel, AsmProgram.DEFAULT_ISA, LanguageLevel.SIGMA);
        assertBuilt("kernel", built);
        for (final String hook : List.of("OnBoot", "OnSlice", "OnKey", "OnSyscall")) {
            assertTrue(built.assembly().contains(hook), hook);
        }
        // Booted on a plain machine, it comes up: kmain runs to its end, writing its lines on the screen's port.
        final Machine machine = new Machine();
        final ProgramImage image = ProgramImage.of(new AsmReader(built.assembly()).read());
        final Process process = new Process(image, 1L << 20, machine);
        final Values.Obj booted = process.create(image.entryPoint());
        process.begin(booted, "OnBoot");
        process.step(1_000_000);
        assertEquals(Process.State.FINISHED, process.state(), () -> process.message() + "\n" + machine.screen);
        assertTrue(machine.screen.toString().contains("Sample kernel 1.0"), machine.screen::toString);
        assertTrue(machine.bootDone, "it says it is up once kmain returns");
        assertEquals(100, machine.progress, "the coming-up bar fills as kmain takes its steps");
        /*
         * On a machine of many gigabytes the machine ends each slice with the timer's interrupt while kmain still
         * runs, the first even before it took a step: the kernel comes up all the same, and soon, since it never
         * walks the pages one by one.
         */
        final Machine big = new Machine();
        big.memoryKb = 8L * 1024 * 1024;
        final Process slow = new Process(image, 1L << 30, big);
        final Values.Obj slowKernel = slow.create(image.entryPoint());
        slow.begin(slowKernel, "OnBoot");
        for (int slice = 0; slice < 100 && slow.state() != Process.State.FINISHED
                && slow.state() != Process.State.HALTED; slice++) {
            // The machine may end a slice before kmain took its first step.
            slow.answer(slowKernel, "OnSlice", List.of(1), 10_000);
            slow.step(2_000);
        }
        assertEquals(Process.State.FINISHED, slow.state(), () -> slow.message() + "\n" + big.screen);
        // And it answers what the machine asks of it after: the end of a slice, a key, a system call.
        for (final String hook : List.of("OnSlice", "OnKey", "OnSyscall")) {
            final List<Object> arguments = switch (hook) {
                case "OnSlice" -> List.of(1);
                case "OnSyscall" -> List.of(17, 0, 0, 0);
                default -> List.of();
            };
            process.answer(booted, hook, arguments, 100_000);
            assertFalse(process.state() == Process.State.HALTED, () -> hook + ": " + process.message());
        }
    }

    /* A machine of the Standard era for a kernel, with nothing on it: what is written to its screen's port is kept. */
    private static final class Machine implements IHost {

        private final StringBuilder screen = new StringBuilder();
        private boolean bootDone;
        private int progress;
        private long memoryKb = 65_536L;

        @Override
        public long tick() {
            return 0;
        }

        @Override
        public long dayTime() {
            return 0;
        }

        @Override
        public long day() {
            return 0;
        }

        @Override
        public IWorldFunction bind(final MemberId id) {
            if (!"Hardware".equals(id.owner())) {
                return null;
            }
            return (call, target, arguments, line) -> switch (id.name()) {
                case "Out" -> {
                    this.screen.append((char) ((Number) arguments[1]).intValue());
                    yield null;
                }
                case "BootDone" -> {
                    this.bootDone = true;
                    yield null;
                }
                case "BootProgress" -> {
                    this.progress = ((Number) arguments[0]).intValue();
                    yield null;
                }
                case "MemoryKb" -> this.memoryKb;
                case "DiskMb" -> 1_024L;
                case "DiskLabel" -> "SYSTEM";
                case "NetName" -> "";
                case "In", "TaskCount", "TaskPid", "Syscall" -> 0;
                case "Spawn" -> 2;
                default -> null;
            };
        }
    }

    /** The shell and the setup are programs the system runs, each in the language its files are written in. */
    @Test
    void shellAndSetup_buildAsProgramsInTheirOwnLanguage() {
        for (final String program : List.of("shell", "setup")) {
            final List<SourceFile> sources = part(program);
            assertBuilt(program, SigmaCompiler.compile(sources, AsmProgram.DEFAULT_ISA,
                    SigmaCompiler.writtenIn(sources)));
        }
    }

    @Test
    void libstd_isALibraryWithNoMistakeInIt() {
        final SigmaCompiler.Result checked = SigmaCompiler.checked(part("libstd"));
        assertTrue(DiagnosticBag.noErrors(checked.diagnostics()), () -> String.join("\n", checked.lines()));
    }

    private static List<SourceFile> part(final String folder) {
        final List<SourceFile> sources = new ArrayList<>();
        for (final Map.Entry<String, String> file : FILES.entrySet()) {
            if (file.getKey().startsWith(folder + "/")) {
                sources.add(new SourceFile(file.getKey(), file.getValue()));
            }
        }
        return sources;
    }

    private static void assertBuilt(final String part, final SigmaCompiler.Result built) {
        assertTrue(built.ok(), () -> part + ":\n" + String.join("\n", built.lines()));
    }
}
