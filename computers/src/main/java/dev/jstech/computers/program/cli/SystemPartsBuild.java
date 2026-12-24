/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.machine.PlayerSystemBoot;
import dev.jstech.computers.os.edit.project.OsProject;
import dev.jstech.computers.sigma.DiagnosticBag;
import dev.jstech.computers.sigma.KernelPrelude;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SigmaError;
import dev.jstech.computers.sigma.SigmaFrontEnd;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.sigma.SystemFacts;
import dev.jstech.computers.sigma.ast.IDecl;
import dev.jstech.computers.vm.listing.AsmMethod;
import dev.jstech.computers.vm.listing.AsmProgram;
import dev.jstech.computers.vm.listing.AsmReader;
import dev.jstech.computers.vm.listing.AsmType;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * {@code sigma build --os} for a system built of parts (computers/docs/design/player-systems.md): a folder with its
 * {@code .osproj} and a folder for each part. The boot sector and the kernel's parts are written in Σ; the shell and
 * the setup in either language; the library its programs are built with in Σ.
 *
 * <p>Each part is built and said in a line of its own. The kernel is held to what a machine needs of one before it
 * boots it: a {@code kmain}, a memory manager, a scheduler, handlers for the timer's and the keyboard's interrupts,
 * and {@code syscall}; a system call its table leaves out is a warning, since a program that makes it gets ENOSYS.
 * What it writes is the boot sector, the kernel image, and a listing for its shell and its setup, then the system's
 * image and install files as any system's build does.
 */
@TextHolder
final class SystemPartsBuild {

    /** The parts a system is built of, each a folder beside its .osproj, in the order they are built. */
    static final List<String> PARTS = List.of("boot", "kernel", "drivers", "fs", "init", "shell", "libstd", "setup");

    /* The parts that make the kernel, built together as one program. */
    private static final List<String> KERNEL_PARTS = List.of("kernel", "drivers", "fs", "init");
    /* The parts written in Σ alone. */
    private static final List<String> SIGMA_PARTS = List.of("boot", "kernel", "drivers", "fs", "init", "libstd");
    /** What a boot sector holds, and what one instruction of its code takes. */
    private static final int BOOT_SECTOR_BYTES = 512;
    private static final int INSTRUCTION_BYTES = 4;
    private static final int KILOBYTE = 1024;
    /* The listings the build writes for the shell and the setup, with the boot sector and kernel, in its obj folder. */
    private static final String LISTING = ".asm";
    private static final String OBJ = "obj";
    /* What a driver's file is called, by the class of device it drives. */
    private static final Map<String, String> DRIVERS = Map.of(
            "screen", "text", "vga", "graphics", "graphics", "graphics", "disk", "disks", "net", "network",
            "sound", "sound", "cd", "optical", "usb", "usb", "printer", "printer");
    /* An interrupt installed by its name or its number, and an entry of the system call table. */
    private static final Pattern TIMER = Pattern.compile("irq_install\\s*\\(\\s*(IRQ_TIMER|0)\\s*,");
    private static final Pattern KEYBOARD = Pattern.compile("irq_install\\s*\\(\\s*(IRQ_KEYBOARD|1)\\s*,");
    private static final Pattern TABLE_ENTRY = Pattern.compile("\\[\\s*(SYS_[A-Z_]+)\\s*]\\s*=\\s*[A-Za-z_]");

    private static final TextKey BOOT_LINE = TextKey.of("jsc.cli.system_parts.boot",
            "boot     %s -> boot.bin   %s of %s B   ok");
    private static final TextKey KERNEL_LINE = TextKey.of("jsc.cli.system_parts.kernel",
            "kernel   %s sources -> kernel.img   %s KB   ok");
    private static final TextKey DRIVERS_LINE = TextKey.of("jsc.cli.system_parts.drivers",
            "drivers  %s   %s drivers   ok");
    private static final TextKey NO_DRIVERS_LINE = TextKey.of("jsc.cli.system_parts.no_drivers",
            "         no driver for %s: those devices will not exist");
    private static final TextKey FS_LIBRARY_LINE = TextKey.of("jsc.cli.system_parts.fs_library",
            "fs       fs_fat (the mod's library)   ok");
    private static final TextKey FS_OWN_LINE = TextKey.of("jsc.cli.system_parts.fs_own", "fs       %s (its own)   ok");
    private static final TextKey PART_LINE = TextKey.of("jsc.cli.system_parts.part", "%s %s   ok");
    private static final TextKey LIBSTD_LINE = TextKey.of("jsc.cli.system_parts.libstd",
            "libstd   %s   for its programs   ok");
    private static final TextKey CHECKS_LINE = TextKey.of("jsc.cli.system_parts.checks",
            "checks   boot entry, memory manager, scheduler, timer and keyboard");
    private static final TextKey CALLS_LINE = TextKey.of("jsc.cli.system_parts.calls",
            "         interrupts, %s of %s system calls");
    private static final TextKey WARNING_LINE = TextKey.of("jsc.cli.system_parts.warning", "         %s warning: %s");
    private static final TextKey ERROR_LINE = TextKey.of("jsc.cli.system_parts.error", "%s error: %s");

    private SystemPartsBuild() {
    }

    /** Builds the system the .osproj called {@code projectName} in {@code folder} says, part by part. */
    static void build(final CliContext ctx, final String verb, final String folder, final String projectName,
                      final OsProject project) {
        boolean failed = false;
        for (final OsProject.Problem problem : project.problems()) {
            failed |= refuse(ctx, SigmaError.OS_PROJECT_VALUE, projectName, problem.key(), problem.value(),
                    problem.choices());
        }
        final Map<String, List<SourceFile>> parts = new LinkedHashMap<>();
        for (final String part : PARTS) {
            parts.put(part, sourcesIn(ctx, folder, part));
        }
        for (final String needed : List.of("boot", "kernel")) {
            if (parts.get(needed).isEmpty()) {
                failed |= refuse(ctx, SigmaError.NO_PART, needed);
            }
        }
        for (final String part : SIGMA_PARTS) {
            for (final SourceFile source : parts.get(part)) {
                if (LanguageLevel.ofSource(source.name()) != LanguageLevel.SIGMA) {
                    failed |= refuse(ctx, SigmaError.NOT_A_SIGMA_PART, source.name());
                }
            }
        }
        if (failed) {
            return;
        }
        final String isa = isaOf(project);
        final SigmaCompiler.Result boot = SigmaCompiler.compile(parts.get("boot"), isa, LanguageLevel.SIGMA);
        if (!SystemBuild.reported(ctx, verb, boot)) {
            return;
        }
        final int bootBytes = codeBytes(boot.assembly());
        if (bootBytes > BOOT_SECTOR_BYTES) {
            refuse(ctx, SigmaError.BOOT_TOO_BIG, "boot.bin", bootBytes, BOOT_SECTOR_BYTES);
            return;
        }
        final List<SourceFile> kernelSources = new ArrayList<>();
        for (final String part : KERNEL_PARTS) {
            kernelSources.addAll(parts.get(part));
        }
        if (!contract(ctx, kernelSources)) {
            return;
        }
        final SigmaCompiler.Result kernel = SigmaCompiler.compile(kernelSources, isa, LanguageLevel.SIGMA);
        if (!SystemBuild.reported(ctx, verb, kernel)) {
            return;
        }
        final Map<String, String> written = new LinkedHashMap<>();
        written.put(PlayerSystemBoot.BOOT_SECTOR, boot.assembly());
        written.put(PlayerSystemBoot.KERNEL_IMAGE, kernel.assembly());
        for (final String program : List.of("shell", "setup")) {
            final List<SourceFile> sources = parts.get(program);
            if (sources.isEmpty()) {
                continue;
            }
            final SigmaCompiler.Result built = SigmaCompiler.compile(sources, isa, SigmaCompiler.writtenIn(sources));
            if (!SystemBuild.reported(ctx, verb, built)) {
                return;
            }
            written.put(program + LISTING, built.assembly());
        }
        // The library is checked, not built: what it gives the system's programs is compiled into each of them.
        final SigmaCompiler.Result libstd = SigmaCompiler.checked(parts.get("libstd"));
        if (!DiagnosticBag.noErrors(libstd.diagnostics())) {
            SystemBuild.reported(ctx, verb, libstd);
            return;
        }
        // What the build makes on the way to the image goes in obj, as a real build keeps it apart from the sources.
        final String obj = SystemBuild.join(folder, OBJ);
        ctx.computer().makeDir(SigmaCommands.at(ctx.computer(), obj));
        for (final Map.Entry<String, String> file : written.entrySet()) {
            final ICliComputer.FsResult wrote = ctx.computer().writeMade(SigmaCommands.at(ctx.computer(),
                    SystemBuild.join(obj, file.getKey())), file.getValue());
            if (!wrote.ok()) {
                ctx.out().error(CliTexts.SAID_BY.with(verb, wrote.message()));
                return;
            }
        }
        final List<String> drivers = say(ctx, parts, bootBytes, kernel.assembly(), kernelSources);
        // A system nobody signed is signed by the computer it was built on, as sgpack signs a package.
        final String author = !project.author().isBlank() ? project.author()
                : ctx.computer().name().isEmpty() ? "unsigned" : ctx.computer().name();
        final SystemFacts facts = factsOf(project, author, drivers, !parts.get("fs").isEmpty());
        final ICliSystems.Kept kept = ctx.computer().keepSystem(facts, SigmaCommands.at(ctx.computer(), folder),
                installedTree(ctx, folder));
        if (!kept.kept()) {
            ctx.out().error(CliTexts.SAID_BY.with(verb, kept.failure()));
            return;
        }
        SystemBuild.sayMedium(ctx, kept);
        SystemBuild.writeOut(ctx, verb, folder, facts, kept.sizeMb());
    }

    /*
     * The files the system is installed with: the project's, and what the build left in obj at the system's own root,
     * where an installed system keeps its boot sector and kernel and its kernel starts the shell from. A piece left
     * loose by an older build gives way to the one just built.
     */
    private static Map<String, String> installedTree(final CliContext ctx, final String folder) {
        final Map<String, String> files = SystemBuild.filesOf(ctx, folder);
        final String prefix = OBJ + "/";
        final Map<String, String> tree = new LinkedHashMap<>();
        files.forEach((path, text) -> {
            if (!path.startsWith(prefix)) {
                tree.put(path, text);
            }
        });
        files.forEach((path, text) -> {
            if (path.startsWith(prefix)) {
                tree.put(path.substring(prefix.length()), text);
            }
        });
        return tree;
    }

    /*
     * What a machine needs of a kernel before it boots it, each missing one said; and each system call its table
     * leaves out, which is a warning. Answers whether the kernel has all it needs.
     */
    private static boolean contract(final CliContext ctx, final List<SourceFile> kernel) {
        final Set<String> functions = functionsOf(kernel);
        final String text = textOf(kernel);
        final List<SigmaError> lacking = new ArrayList<>();
        if (!functions.contains("kmain")) {
            lacking.add(SigmaError.NO_KMAIN);
        }
        if (!functions.contains("mm_init")) {
            lacking.add(SigmaError.NO_MEMORY_MANAGER);
        }
        if (!functions.contains("schedule")) {
            lacking.add(SigmaError.NO_SCHEDULER);
        }
        if (!TIMER.matcher(text).find()) {
            lacking.add(SigmaError.NO_TIMER_HANDLER);
        }
        if (!KEYBOARD.matcher(text).find()) {
            lacking.add(SigmaError.NO_KEYBOARD_HANDLER);
        }
        if (!functions.contains("syscall")) {
            lacking.add(SigmaError.NO_SYSCALL);
        }
        for (final SigmaError missing : lacking) {
            refuse(ctx, missing);
        }
        return lacking.isEmpty();
    }

    /* The lines the build says of each part, as it built them; the classes of device the system drives. */
    private static List<String> say(final CliContext ctx, final Map<String, List<SourceFile>> parts,
                                    final int bootBytes, final String kernel, final List<SourceFile> kernelSources) {
        ctx.out().ok(BOOT_LINE.with(namesOf(parts.get("boot")), bootBytes, BOOT_SECTOR_BYTES));
        ctx.out().ok(KERNEL_LINE.with(kernelSources.size(), Math.max(1, kernel.length() / KILOBYTE)));
        final List<String> names = new ArrayList<>();
        final List<String> drives = new ArrayList<>();
        for (final SourceFile driver : parts.get("drivers")) {
            final String name = stemOf(driver.name());
            names.add(name);
            final String driven = DRIVERS.get(name);
            if (driven != null && !drives.contains(driven)) {
                drives.add(driven);
            }
        }
        if (!names.isEmpty()) {
            ctx.out().ok(DRIVERS_LINE.with(String.join("  ", names), names.size()));
        }
        final List<String> missing = new ArrayList<>();
        for (final String deviceClass : SystemFacts.DRIVER_CLASSES) {
            if (!drives.contains(deviceClass)) {
                missing.add(deviceClass);
            }
        }
        if (!missing.isEmpty()) {
            ctx.out().dim(NO_DRIVERS_LINE.with(String.join(", ", missing)));
        }
        ctx.out().ok(parts.get("fs").isEmpty() ? FS_LIBRARY_LINE.text()
                : FS_OWN_LINE.with(namesOf(parts.get("fs"))));
        for (final String part : List.of("init", "shell")) {
            if (!parts.get(part).isEmpty()) {
                ctx.out().ok(PART_LINE.with(padded(part), namesOf(parts.get(part))));
            }
        }
        if (!parts.get("libstd").isEmpty()) {
            ctx.out().ok(LIBSTD_LINE.with(namesOf(parts.get("libstd"))));
        }
        if (!parts.get("setup").isEmpty()) {
            ctx.out().ok(PART_LINE.with(padded("setup"), namesOf(parts.get("setup"))));
        }
        final Set<String> covered = new HashSet<>();
        final Matcher entry = TABLE_ENTRY.matcher(textOf(kernelSources));
        while (entry.find()) {
            covered.add(entry.group(1));
        }
        final List<String> unanswered = new ArrayList<>();
        for (final String call : KernelPrelude.SYSTEM_CALLS) {
            if (!covered.contains(call)) {
                unanswered.add(call);
            }
        }
        ctx.out().ok(CHECKS_LINE.text());
        ctx.out().ok(CALLS_LINE.with(KernelPrelude.SYSTEM_CALLS.size() - unanswered.size(),
                KernelPrelude.SYSTEM_CALLS.size()));
        if (!unanswered.isEmpty()) {
            ctx.out().warn(WARNING_LINE.with(SigmaError.NO_SYSCALL_HANDLER.code(),
                    SigmaError.NO_SYSCALL_HANDLER.message(String.join(", ", unanswered))));
        }
        return drives;
    }

    /* What the system declares, from its .osproj and its parts: a kernel of its own, with the drivers it has. */
    private static SystemFacts factsOf(final OsProject project, final String author, final List<String> drivers,
                                       final boolean ownFs) {
        final SystemFacts.Kernel kernel = new SystemFacts.Kernel("", "preemptive", SystemFacts.DEFAULT_SLICE,
                ownFs ? "posix" : "dos", drivers, "end", "own");
        return new SystemFacts(project.name(), project.version(), author, project.era(), project.isa(),
                project.memoryMb(), kernel, List.of());
    }

    /* The instruction set the system is for, by the id a build takes. */
    private static String isaOf(final OsProject project) {
        return new SystemFacts(project.name(), project.version(), project.author(), project.era(), project.isa(),
                project.memoryMb(), SystemFacts.Kernel.OWN, List.of()).isaId();
    }

    /* Says an error of the system's build; true, for the build to know it failed. */
    private static boolean refuse(final CliContext ctx, final SigmaError error, final Object... arguments) {
        ctx.out().error(ERROR_LINE.with(error.code(), error.message(arguments)));
        return true;
    }

    /* The sources in a part's folder, of either language, each named by its part and its file. */
    private static List<SourceFile> sourcesIn(final CliContext ctx, final String folder, final String part) {
        final List<SourceFile> out = new ArrayList<>();
        final String inside = SystemBuild.join(folder, part);
        for (final String entry : ctx.computer().fileNames(SigmaCommands.at(ctx.computer(), inside))) {
            if (LanguageLevel.ofSource(entry) == null) {
                continue;
            }
            final ICliComputer.FsResult read = SystemBuild.read(ctx, SystemBuild.join(inside, entry));
            if (read.ok()) {
                out.add(new SourceFile(part + "/" + entry, read.message().english()));
            }
        }
        return out;
    }

    /* The functions the sources define, by name, as their files declare them. */
    private static Set<String> functionsOf(final List<SourceFile> sources) {
        final Set<String> names = new HashSet<>();
        for (final SourceFile source : sources) {
            for (final IDecl.ITypeDecl type : SigmaFrontEnd.parse(source, new DiagnosticBag(source.name())).types()) {
                if (type instanceof IDecl.ClassDecl declared) {
                    for (final IDecl.IMemberDecl member : declared.members()) {
                        if (member instanceof IDecl.MethodDecl method) {
                            names.add(method.name());
                        }
                    }
                }
            }
        }
        return names;
    }

    /* How many bytes the code of a listing takes, as a boot sector holds it: so many bytes an instruction. */
    private static int codeBytes(final String listing) {
        final AsmProgram program = new AsmReader(listing).read();
        int instructions = 0;
        for (final AsmType type : program.types()) {
            for (final AsmMethod method : type.methods()) {
                instructions += method.body() == null ? 0 : method.body().size();
            }
        }
        return instructions * INSTRUCTION_BYTES;
    }

    private static String textOf(final List<SourceFile> sources) {
        final StringBuilder all = new StringBuilder();
        for (final SourceFile source : sources) {
            all.append(source.text()).append('\n');
        }
        return all.toString();
    }

    private static String namesOf(final List<SourceFile> sources) {
        final List<String> names = new ArrayList<>();
        for (final SourceFile source : sources) {
            names.add(source.name().substring(source.name().indexOf('/') + 1));
        }
        return String.join("  ", names);
    }

    private static String stemOf(final String path) {
        final String leaf = path.substring(path.lastIndexOf('/') + 1);
        final int dot = leaf.lastIndexOf('.');
        return (dot < 0 ? leaf : leaf.substring(0, dot)).toLowerCase(Locale.ROOT);
    }

    /* A part's word, padded to the column the build's lines are written in. */
    private static String padded(final String part) {
        return String.format(Locale.ROOT, "%-8s", part);
    }
}
