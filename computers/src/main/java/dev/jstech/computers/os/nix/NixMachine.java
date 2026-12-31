/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.computers.machine.MirrorService;
import dev.jstech.computers.machine.PackageService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.os.disk.DiskSizes;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.install.SetupTiming;
import dev.jstech.computers.os.parts.InstalledCopy;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.tty.TtyScript;
import dev.jstech.computers.program.tty.TtyScriptProcess;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A machine that runs NixOS, as its own tools work it (computers/docs/design/nixos.md). Building it again reads the
 * whole of its configuration first, looks up everything it asks for, and only then brings what is missing; whatever is
 * wrong, the machine stays what it was.
 */
@TextHolder
public final class NixMachine implements INixTools {

    private final IOsHost host;
    private final ServerLevel level;
    private final PackageService packages;
    /* The terminal whose shell the tools were typed in. */
    private final int window;
    private final Consumer<String> statements;
    private final NixMachineShelf shelf;

    /** The machine's one account. */
    public static final String ACCOUNT = "player";
    /** What a machine nobody named is called. */
    public static final String NAMELESS = "nixos";

    private static final TextKey BUILDING =
            TextKey.of("jsc.nix.building_configuration", "building the system configuration...");
    private static final TextKey ENTRIES =
            TextKey.of("jsc.nix.entries", "updating the systemd-boot entries...");
    private static final TextKey NEXT_BOOT =
            TextKey.of("jsc.nix.next_boot", "Generation %s is what the machine starts from now on.");
    private static final TextKey ONLY_TRIED = TextKey.of("jsc.nix.only_tried",
            "It is only tried: the machine starts generation %s when it starts again.");
    private static final TextKey SAME = TextKey.of("jsc.nix.same", "Nothing is different from generation %s.");
    private static final TextKey WOULD = TextKey.of("jsc.nix.would", "would change from generation %s:");
    private static final TextKey NONE_BEFORE =
            TextKey.of("jsc.nix.none_before", "there is no generation before %s to go back to");
    private static final TextKey CANNOT_FETCH = TextKey.of("jsc.nix.cannot_fetch", "unable to download '%s': %s");
    private static final TextKey NOT_SERVED =
            TextKey.of("jsc.nix.not_served", "no Mirror this computer reaches has it");
    private static final TextKey NO_ROOM = TextKey.of("jsc.nix.no_room",
            "writing to file: No space left on device (%s to bring, %s free)");
    private static final TextKey WRITING = TextKey.of("jsc.nix.writing", "writing");
    private static final TextKey MADE_OF = TextKey.of("jsc.nix.made_of", "what this machine is made of");
    private static final TextKey WANTED = TextKey.of("jsc.nix.wanted", "what you want it to be");
    private static final TextKey KEPT_AS_IT_IS =
            TextKey.of("jsc.nix.kept_as_it_is", "warning: not overwriting existing /etc/nixos/%s");
    private static final TextKey REMOVING_ONE = TextKey.of("jsc.nix.removing_one", "removing generation %s");
    private static final TextKey REMOVING = TextKey.of("jsc.nix.removing", "removing generations %s");
    private static final TextKey GIVEN_BACK =
            TextKey.of("jsc.nix.given_back", "%s store paths deleted, %s given back");
    private static final TextKey FOR_NOW = TextKey.of("jsc.nix.for_now",
            "%s is here until you leave this shell. The machine does not keep it.");
    private static final TextKey NO_PACKAGE = TextKey.of("jsc.nix.shell_no_package", "undefined variable '%s'");
    /* What of a machine is made on it whatever it is to be: its settings, its list of programs and what starts it. */
    private static final int LEAST_TICKS = 40;

    /**
     * @param window     the number of the terminal whose shell the tools were typed in
     * @param statements runs a statement on the network's databases, for the ones an engine is to have
     */
    public NixMachine(final IOsHost host, final ServerLevel level, final PackageService packages,
                      final int window, final Consumer<String> statements) {
        this.host = host;
        this.level = level;
        this.packages = packages;
        this.window = window;
        this.statements = statements;
        this.shelf = new NixMachineShelf(packages.platformPrograms());
    }

    /** Whether that machine is one: it runs the system, and has a disk to keep generations on. */
    public static boolean is(final IOsHost host) {
        return host.installedOs() != null && NixGenerations.keepsGenerations(host.installedOs().id().toString())
                && !host.systemDisk().isEmpty() && host.console() != null;
    }

    /** What a configuration may set on this machine, for whoever ends a name half typed. */
    public NixOptions options() {
        return new NixOptions(this.shelf);
    }

    @Override
    public Answer rebuild(final String action, final boolean rollback) {
        final ItemStack disk = this.host.systemDisk();
        if (rollback) {
            return this.back(disk);
        }
        final List<CliLine> said = new ArrayList<>(List.of(CliLine.plain(BUILDING.text())));
        final NixGeneration now = NixGenerations.running(disk);
        final int stays = now == null ? 0 : now.number();
        final NixEvaluator.Result read = NixEvaluator.evaluate(this.options(), this::file, ACCOUNT);
        if (read.fault() != null) {
            said.add(CliLine.plain(""));
            said.addAll(NixVoices.wrong(read.fault(), this::file));
            said.add(NixVoices.stillIs(stays));
            return new Answer(false, said, null);
        }
        final NixConfig config = Objects.requireNonNull(read.config(), "config");
        final List<ProgramSpec> missing = this.missing(config);
        final Text refused = this.refusal(missing);
        if (refused != null) {
            return new Answer(false, List.of(said.getFirst(), CliLine.plain(""), error(refused), CliLine.plain(""),
                    NixVoices.stillIs(stays)), null);
        }
        said.addAll(NixVoices.idle(config.idle()));
        final NixGeneration next = NixGeneration.of(config, NixGenerations.nextNumber(disk), this.day(), this.minute());
        final TtyScript.Builder script = TtyScript.script().sayAll(said);
        final int ticks = this.get(script, missing, config.hostName(), next);
        switch (action) {
            case "boot" -> script.say(ENTRIES).effect(() -> this.keep(next)).say(NEXT_BOOT.with(next.number()));
            case "build" -> script.say(Text.literal("/nix/store/" + NixVoices.hash(next.text()) + "-"
                    + system(config.hostName())));
            case "dry-activate" -> this.wouldBe(script, now, next);
            case "test" -> {
                final NixGeneration tried = numbered(next, stays);
                script.sayAll(NixVoices.activating(now, tried)).effect(() -> this.make(tried, config))
                        .say(NixVoices.done(ticks)).say(ONLY_TRIED.with(stays));
            }
            default -> this.change(script, now, next, config, ticks);
        }
        return new Answer(true, List.of(), new TtyScriptProcess(script.done()));
    }

    @Override
    public Answer generations() {
        final ItemStack disk = this.host.systemDisk();
        final NixGeneration now = NixGenerations.running(disk);
        return new Answer(true, NixVoices.list(NixGenerations.on(disk), now == null ? 0 : now.number(),
                NixGenerations.RELEASE, NixGenerations.LINUX), null);
    }

    @Override
    public Answer writeConfiguration() {
        final ItemStack disk = this.host.systemDisk();
        final List<CliLine> said = new ArrayList<>();
        NixGenerations.lay(disk, NixGenerations.FOLDER + "/" + NixWriter.HARDWARE,
                NixWriter.hardware(NixHardware.of(this.host)));
        said.add(written(NixWriter.HARDWARE, MADE_OF));
        if (this.file(NixEvaluator.MAIN) == null) {
            NixGenerations.lay(disk, NixGenerations.CONFIG, startOf(this.host, this.shelf));
            said.add(written(NixEvaluator.MAIN, WANTED));
        } else {
            said.add(new CliLine(KEPT_AS_IT_IS.with(NixEvaluator.MAIN), CliStyle.WARN));
        }
        this.host.setChanged();
        return new Answer(true, said, null);
    }

    @Override
    public Answer collect(final int olderThan) {
        final ItemStack disk = this.host.systemDisk();
        final NixGeneration now = NixGenerations.running(disk);
        final int starts = NixGenerations.startsBy(disk);
        final List<Integer> old = new ArrayList<>();
        for (final NixGeneration one : NixGenerations.on(disk)) {
            final boolean needed = one.number() == starts || now != null && one.number() == now.number();
            if (olderThan >= 0 && !needed && this.day() - one.day() >= olderThan) {
                old.addFirst(one.number());
            }
        }
        final int before = NixActivation.storeMb(this.host);
        final Set<String> stored = NixActivation.stored(disk);
        NixGenerations.forget(disk, old);
        stored.removeAll(NixActivation.stored(disk));
        stored.removeIf(this.console()::isInstalled);
        PartSetup.weigh(this.host);
        this.host.setChanged();
        final List<CliLine> said = new ArrayList<>();
        if (!old.isEmpty()) {
            said.add(CliLine.plain(old.size() == 1 ? REMOVING_ONE.with(old.getFirst()) : REMOVING.with(String.join(" ",
                    old.stream().map(String::valueOf).toList()))));
        }
        final int freed = before - NixActivation.storeMb(this.host);
        said.add(CliLine.plain(GIVEN_BACK.with(stored.size() + old.size(),
                DiskSizes.even(freed))));
        return new Answer(true, said, null);
    }

    @Override
    public Answer shell(final List<String> programs) {
        final List<ProgramSpec> asked = new ArrayList<>();
        for (final String name : programs) {
            final INixShelf.Entry entry = this.shelf.program(name);
            final ProgramSpec spec = entry == null ? null : NixMachineShelf.specOf(entry.id());
            if (spec == null) {
                return new Answer(false, List.of(error(NO_PACKAGE.with(name))), null);
            }
            asked.add(spec);
        }
        final List<ProgramSpec> missing = asked.stream()
                .filter(spec -> !this.console().isInstalled(spec.id().toString())).toList();
        final Text refused = this.refusal(missing);
        if (refused != null) {
            return new Answer(false, List.of(error(refused)), null);
        }
        final TtyScript.Builder script = TtyScript.script();
        this.fetch(script, missing, "nix-shell");
        final List<String> ids = missing.stream().map(spec -> spec.id().toString()).toList();
        script.effect(() -> {
            missing.forEach(this::putForNow);
            final List<String> had = new ArrayList<>(this.console().settings().lines(NixActivation.FOR_A_MOMENT));
            had.addAll(ids);
            this.console().settings().setLines(NixActivation.FOR_A_MOMENT, had);
            this.console().locations().enterNixShell(this.window, ids);
            PartSetup.weigh(this.host);
            this.host.setChanged();
        });
        for (final INixShelf.Entry entry : asked.stream().map(spec -> this.shelf.byId(spec.id().toString())).toList()) {
            script.say(FOR_NOW.with(entry.name() + "-" + entry.version()));
        }
        return new Answer(true, List.of(), new TtyScriptProcess(script.done()));
    }

    @Override
    public boolean leaveShell() {
        final List<String> had = this.console().locations().leaveNixShell(this.window);
        if (had == null) {
            return false;
        }
        final List<String> kept = new ArrayList<>(this.console().settings().lines(NixActivation.FOR_A_MOMENT));
        for (final String id : had) {
            // Another shell of the machine that asked for it too goes on having it.
            kept.remove(id);
            if (!kept.contains(id)) {
                SetupRunner.take(this.host, this.console(), ResourceLocation.parse(id));
            }
        }
        this.console().settings().setLines(NixActivation.FOR_A_MOMENT, kept);
        PartSetup.weigh(this.host);
        this.host.setChanged();
        return true;
    }

    @Override
    public boolean inShell() {
        return this.console().locations().nixShell(this.window);
    }

    @Override
    public boolean administers() {
        final NixGeneration now = NixGenerations.running(this.host.systemDisk());
        return now == null || now.groups() == null || now.groups().contains(NixActivation.WHEEL);
    }

    /** The configuration a machine is first written with, of what it has as it stands. */
    public static String startOf(final IOsHost host, final PackageService packages) {
        return startOf(host, new NixMachineShelf(packages.platformPrograms()));
    }

    private static String startOf(final IOsHost host, final NixMachineShelf shelf) {
        final ComputerConsoleState console = Objects.requireNonNull(host.console(), "console");
        String desktop = "";
        final List<String> services = new ArrayList<>();
        final List<String> programs = new ArrayList<>();
        for (final String id : console.installed()) {
            final INixShelf.Entry entry = shelf.byId(id);
            if (entry == null) {
                continue;
            }
            if (shelf.desktops().contains(entry)) {
                desktop = desktop.isEmpty() ? entry.name() : desktop;
            } else if (shelf.services().contains(entry)) {
                services.add(entry.name());
            } else {
                programs.add(entry.name());
            }
        }
        final String named = console.chosenHostname();
        return NixWriter.configuration(new NixWriter.Start(named.isEmpty() ? NAMELESS : named, desktop,
                console.settings().remoteAllowed(), console.settings().cronEnabled(), services, ACCOUNT, programs),
                shelf.usualDesktops(), NixGenerations.RELEASE);
    }

    /* A new generation is kept, started by itself from now on, and made the machine; one like the last is neither. */
    private void change(final TtyScript.Builder script, @Nullable final NixGeneration now, final NixGeneration next,
                        final NixConfig config, final int ticks) {
        if (now != null && NixChange.between(now, next).isEmpty() && now.whole()) {
            script.say(SAME.with(now.number())).effect(() -> this.make(now, config));
            return;
        }
        script.sayAll(NixVoices.activating(now, next)).effect(() -> {
            this.keep(next);
            this.make(next, config);
        }).say(NixVoices.done(ticks));
    }

    private void wouldBe(final TtyScript.Builder script, @Nullable final NixGeneration now, final NixGeneration next) {
        final List<NixChange> changes = now == null ? List.of() : NixChange.between(now, next);
        if (changes.isEmpty()) {
            script.say(SAME.with(now == null ? 0 : now.number()));
        } else {
            script.say(WOULD.with(now.number())).sayAll(NixVoices.changes(changes));
        }
    }

    private Answer back(final ItemStack disk) {
        final int starts = NixGenerations.startsBy(disk);
        final NixGeneration before = NixGenerations.on(disk).stream().filter(one -> one.number() < starts)
                .findFirst().orElse(null);
        if (before == null) {
            return new Answer(false, List.of(error(NONE_BEFORE.with(starts))), null);
        }
        return new Answer(true, List.of(), new TtyScriptProcess(TtyScript.script().pause(LEAST_TICKS / 2).effect(() -> {
            NixGenerations.startBy(this.host.systemDisk(), before.number());
            NixActivation.become(this.host, this.level, NixGenerations.running(this.host.systemDisk()), before);
        }).say(NixVoices.back(before)).done()));
    }

    private void keep(final NixGeneration generation) {
        NixGenerations.keep(this.host.systemDisk(), generation);
        NixGenerations.startBy(this.host.systemDisk(), generation.number());
        this.host.setChanged();
    }

    private void make(final NixGeneration generation, final NixConfig config) {
        NixActivation.become(this.host, this.level, NixGenerations.running(this.host.systemDisk()), generation);
        for (final NixConfig.Service service : config.services()) {
            // One there already is left as it is, whatever the engine says of being asked for it again.
            service.databases().forEach(name -> this.statements.accept("CREATE DATABASE " + name));
        }
    }

    /* The programs the configuration asks for that are neither on the machine nor in the store. */
    private List<ProgramSpec> missing(final NixConfig config) {
        final Set<String> there = NixActivation.stored(this.host.systemDisk());
        final Set<ProgramSpec> out = new LinkedHashSet<>();
        for (final NixGeneration.Held one : NixGeneration.of(config, 0, 0L, 0).packages()) {
            final ProgramSpec spec = NixMachineShelf.specOf(one.id());
            if (spec != null && !this.console().isInstalled(one.id()) && !there.contains(one.id())) {
                out.add(spec);
            }
        }
        return List.copyOf(out);
    }

    /* Why those cannot be brought here, or null when they can: said before anything is touched. */
    @Nullable
    private Text refusal(final List<ProgramSpec> missing) {
        long size = 0L;
        for (final ProgramSpec spec : missing) {
            final Text not = this.packages.refuses(spec);
            if (not != null) {
                return not;
            }
            if (!this.packages.mirror().reachable()) {
                return CANNOT_FETCH.with(spec.commandName(), MirrorService.NO_MIRROR_SERVICE.text());
            }
            if (!this.packages.served(spec)) {
                return CANNOT_FETCH.with(spec.commandName(), NOT_SERVED.text());
            }
            size += spec.minDiskMb();
        }
        final long free = this.host.systemDiskFreeMb();
        return size > free ? NO_ROOM.with(NixVoices.size(size), NixVoices.size(free)) : null;
    }

    /* Brings what is missing and makes the machine's own files, and answers how long all of it takes. */
    private int get(final TtyScript.Builder script, final List<ProgramSpec> missing, final String hostName,
                    final NixGeneration next) {
        final List<NixWork.Thing> things = new ArrayList<>(fetched(missing));
        if (missing.isEmpty()) {
            script.pause(LEAST_TICKS);
            return LEAST_TICKS;
        }
        for (final String made : List.of("system-path", "etc", "system-units", "boot.json")) {
            things.add(new NixWork.Thing(made, 1.0, NixWork.Source.HERE));
        }
        return this.show(script, new NixWork(things), system(next.hostName().isEmpty() ? hostName : next.hostName()));
    }

    private void fetch(final TtyScript.Builder script, final List<ProgramSpec> missing, final String what) {
        if (!missing.isEmpty()) {
            this.show(script, new NixWork(fetched(missing)), what);
        }
    }

    private int show(final TtyScript.Builder script, final NixWork work, final String system) {
        final Era era = this.host.installedEra() == null ? HardwareEra.STANDARD : this.host.installedEra();
        final int ticks = LEAST_TICKS + SetupTiming.networkTicks((int) Math.ceil(work.sizeMb(NixWork.Source.MIRROR)),
                false, SetupTiming.eraFactor(era));
        script.say("").say(NixVoices.toGet(work)).say("")
                .board(ticks, progress -> NixVoices.getting(work, system, ticks, progress)).say("");
        return ticks;
    }

    private static List<NixWork.Thing> fetched(final List<ProgramSpec> missing) {
        return missing.stream().map(spec -> new NixWork.Thing(spec.commandName() + "-"
                + ProgramVersions.of(spec.id()), spec.minDiskMb(),
                NixWork.Source.MIRROR)).toList();
    }

    private void putForNow(final ProgramSpec spec) {
        SetupRunner.put(this.host, this.console(), spec);
        this.console().keepCopy(spec.id().toString(), new InstalledCopy(Set.of(), "", spec.minDiskMb()));
    }

    @Nullable
    private String file(final String name) {
        return DiskFilesystem.read(this.host.systemDisk(), NixGenerations.FOLDER + "/" + name).orElse(null);
    }

    private ComputerConsoleState console() {
        return Objects.requireNonNull(this.host.console(), "console");
    }

    private long day() {
        return NixInstall.dayOf(this.level);
    }

    private int minute() {
        return NixInstall.minuteOf(this.level);
    }

    private static NixGeneration numbered(final NixGeneration of, final int number) {
        return new NixGeneration(number, of.day(), of.minute(), of.hostName(), of.packages(), of.services(),
                of.desktops(), of.ssh(), of.cron(), of.firewall(), of.tcp(), of.udp(), of.groups(), of.containers(),
                of.whole());
    }

    private static String system(final String hostName) {
        return "nixos-system-" + (hostName.isEmpty() ? NAMELESS : hostName) + "-" + NixGenerations.RELEASE;
    }

    private static CliLine error(final Text says) {
        return CliLine.build().add("error: ", CliStyle.ERROR).plain(says).done();
    }

    private static CliLine written(final String file, final TextKey what) {
        return CliLine.build().add(WRITING, CliStyle.DIM).add(" /etc/nixos/" + file, CliStyle.CYAN).plain("  ")
                .add(what, CliStyle.DIM).done();
    }
}
