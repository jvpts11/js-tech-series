/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.devices.DeviceMap;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.text.TextLists;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * PK-UX's own tools for looking at the machine under it, the ones its System Administration Manager sends its reader
 * to: what it is built of, its disks' use, its devices, its kernel's tunables, what it starts from and its partitions.
 */
final class PkuxCommands {

    private PkuxCommands() {
    }

    /** The commands, in the order help lists them. */
    static List<ICliCommand> all() {
        return List.of(new Machinfo(), new Bdf(), new Ioscan(), new Kctune(), new Setboot(), new Parstatus());
    }

    /* Pieces of a line one after the other: the tool's own words and the machine's names. */
    private static Text join(final Text... parts) {
        return TextLists.join("", List.of(parts));
    }

    /** What every one of them is: a tool of PK-UX that reads the machine. */
    private interface ITool extends ICliCommand {

        @Override
        default CommandScope scope() {
            return CommandScope.on(Platform.PK_UX);
        }

        @Override
        default CommandGroup group() {
            return CommandGroup.MACHINE;
        }
    }

    /** machinfo: the processors, the memory, the model and the system, as the Itanic machines print them. */
    @TextHolder
    static final class Machinfo implements ITool {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.pkux.machinfo.summary",
                "what this machine is built of");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.pkux.machinfo.about", "Prints the processors, the"
                + " memory, the board the machine is built on, and the system it runs with its release.");

        @Override public String name() {
            return "machinfo";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<String> seeAlso() {
            return List.of("ioscan", "uname");
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            final DeviceMap map = computer.devices();
            final int mb = computer.memory().totalMb();
            ctx.out().line("CPU info:");
            if (map != null) {
                final Map<Text, Integer> kinds = new LinkedHashMap<>();
                map.processors().forEach(each -> kinds.merge(each, 1, Integer::sum));
                kinds.forEach((processor, count) -> ctx.out().line(join(Text.literal("  " + count + " "), processor)));
            }
            ctx.out().line("  " + computer.cores() + (computer.cores() == 1 ? " core" : " cores"));
            ctx.out().line("");
            ctx.out().line(String.format(Locale.ROOT, "Memory: %d MB (%.2f GB)", mb, mb / 1_024.0));
            ctx.out().line("");
            if (map != null && !map.board().isEmpty()) {
                ctx.out().line("Platform info:");
                ctx.out().line(join(Text.literal("  Model:    \""), map.board(), Text.literal("\"")));
                ctx.out().line("");
            }
            ctx.out().line("OS info:");
            ctx.out().line("  Nodename: " + computer.hostname());
            ctx.out().line("  Release:  " + computer.systemInfo().kernel());
        }
    }

    /** bdf: how much of each file system is used, in kilobytes, as df says it elsewhere. */
    @TextHolder
    static final class Bdf implements ITool {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.pkux.bdf.summary",
                "how much of each file system is used");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.pkux.bdf.about", "Prints each file system with its"
                + " size, what is used and what is free, in kilobytes, and where it is mounted. df says the same in"
                + " larger units.");
        private static final long KB_PER_MB = 1_024L;
        /* The least room a file system's name has. */
        private static final int LEAST_NAME = 18;

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.PK_UX).needing(CommandScope.Need.FILES);
        }

        @Override public String name() {
            return "bdf";
        }

        @Override public CommandGroup group() {
            return CommandGroup.FILES;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<String> seeAlso() {
            return List.of("df", "du");
        }

        @Override public void run(final CliContext ctx) {
            final List<ICliComputer.MountInfo> mounts = ctx.computer().mounts().stream()
                    .filter(ICliComputer.MountInfo::ready).toList();
            int width = LEAST_NAME;
            for (final ICliComputer.MountInfo mount : mounts) {
                width = Math.max(width, mount.device().length() + "/dev/ ".length());
            }
            final String row = "%-" + width + "s %11s %11s %11s %5s %s";
            ctx.out().line(String.format(Locale.ROOT, row, "Filesystem", "kbytes", "used", "avail", "%used",
                    "Mounted on"));
            for (final ICliComputer.MountInfo mount : mounts) {
                final long size = mount.capacityMb() * KB_PER_MB;
                final long free = Math.min(size, mount.freeMb() * KB_PER_MB);
                final long used = size - free;
                ctx.out().line(String.format(Locale.ROOT, row, "/dev/" + mount.device(), size, used, free,
                        (size == 0L ? 0 : used * 100L / size) + "%",
                        PosixPath.render(ctx.computer().tree(), DosPath.Location.root(mount.drive()))));
            }
        }
    }

    /** ioscan: the devices on the machine's buses, all of them or those of one class. */
    @TextHolder
    static final class Ioscan implements ITool {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.pkux.ioscan.summary",
                "list the devices this machine has");
        private static final TextKey USAGE = TextKey.of("jsc.cli.pkux.ioscan.usage", "[-fnk] [-C class]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.pkux.ioscan.about", "Lists each device with its class,"
                + " where it is on the machine's buses, the driver that has it and what it is. The classes are"
                + " processor, memory, disk, lan, graphics, audio and tty.");
        private static final TextKey OF_CLASS = TextKey.of("jsc.cli.pkux.ioscan.option.class",
                "only the devices of that class");
        private static final TextKey FULL = TextKey.of("jsc.cli.pkux.ioscan.option.full",
                "the whole line of each, as it is printed here always");
        private static final String ROW = "%-10s %2d  %-13s %-8s %-9s %-10s ";

        @Override public String name() {
            return "ioscan";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<Option> options() {
            return List.of(new Option("-C", OF_CLASS), new Option("-f", FULL));
        }

        @Override public List<String> seeAlso() {
            return List.of("machinfo", "bdf");
        }

        @Override public void run(final CliContext ctx) {
            final DeviceMap map = ctx.computer().devices();
            if (map == null) {
                ctx.out().error(CliTexts.SAID_BY.with(name(), DeviceCommands.Texts.NO_MACHINE.text()));
                return;
            }
            String only = "";
            for (int i = 0; i < ctx.argCount(); i++) {
                // The class comes after a cluster of switches that ends in C: -C disk, and -fnC disk just the same.
                if (ctx.arg(i).startsWith("-") && ctx.arg(i).endsWith("C") && i + 1 < ctx.argCount()) {
                    only = ctx.arg(++i).toLowerCase(Locale.ROOT);
                } else if (!ctx.arg(i).matches("-[fnk]+")) {
                    ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                    return;
                }
            }
            ctx.out().line(String.format(Locale.ROOT, "%-10s %2s  %-13s %-8s %-9s %-10s %s", "Class", "I", "H/W Path",
                    "Driver", "S/W State", "H/W Type", "Description"));
            ctx.out().line("=".repeat(Math.min(ctx.out().width(), 76)));
            for (final Found one : found(map)) {
                if (only.isEmpty() || one.kind().equals(only)) {
                    ctx.out().line(join(Text.literal(String.format(Locale.ROOT, ROW, one.kind(), one.number(),
                            one.path(), one.driver(), "CLAIMED", one.type())), one.what()));
                }
            }
        }

        private static List<Found> found(final DeviceMap map) {
            final List<Found> out = new ArrayList<>();
            add(out, map.processors(), "processor", "1/%d", "processor", "PROCESSOR");
            add(out, map.memory(), "memory", "2/%d", "memory", "MEMORY");
            add(out, map.disks(), "disk", "0/1/1/0.%d", "sdisk", "DEVICE");
            add(out, map.network(), "lan", "0/2/%d/0", "iether", "INTERFACE");
            add(out, map.video().stream().map(DeviceMap.VideoCard::name).toList(), "graphics", "0/3/%d/0", "gvid",
                    "INTERFACE");
            add(out, map.audio().stream().map(DeviceMap.AudioSource::name).toList(), "audio", "0/4/%d/0", "audio",
                    "INTERFACE");
            add(out, map.cards(), "unknown", "0/5/%d/0", "?", "INTERFACE");
            return out;
        }

        private static void add(final List<Found> out, final List<Text> named, final String kind, final String path,
                                final String driver, final String type) {
            for (int i = 0; i < named.size(); i++) {
                out.add(new Found(kind, i, String.format(Locale.ROOT, path, i), driver, type, named.get(i)));
            }
        }

        /** A device as ioscan has it: its class and place in it, where it hangs, its driver, its kind and its name. */
        private record Found(String kind, int number, String path, String driver, String type, Text what) {
        }
    }

    /** kctune: the kernel's tunables and what each is set to. */
    @TextHolder
    static final class Kctune implements ITool {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.pkux.kctune.summary", "the kernel's tunables");
        private static final TextKey USAGE = TextKey.of("jsc.cli.pkux.kctune.usage", "[tunable...]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.pkux.kctune.about", "Lists what the kernel can be"
                + " tuned by and the value of each, or only the tunables named. They follow the machine: more memory,"
                + " more of each.");
        private static final TextKey NO_SUCH = TextKey.of("jsc.cli.pkux.kctune.no_such",
                "ERROR: There is no tunable named '%s'.");
        private static final TextKey FIXED = TextKey.of("jsc.cli.pkux.kctune.fixed",
                "ERROR: '%s' follows the machine's memory and is not set by hand here.");
        private static final long BYTES_PER_MB = 1_048_576L;

        @Override public String name() {
            return "kctune";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<String> seeAlso() {
            return List.of("machinfo", "uname");
        }

        @Override public void run(final CliContext ctx) {
            final Map<String, Long> all = tunables(ctx.computer().memory().totalMb());
            final Map<String, Long> asked = ctx.hasArgs() ? new LinkedHashMap<>() : all;
            for (final String word : ctx.args()) {
                final String tunable = word.split("=", 2)[0];
                if (!all.containsKey(tunable)) {
                    ctx.out().error(NO_SUCH.with(tunable));
                } else if (word.contains("=")) {
                    ctx.out().error(FIXED.with(tunable));
                } else {
                    asked.put(tunable, all.get(tunable));
                }
            }
            if (asked.isEmpty()) {
                return;
            }
            ctx.out().line(String.format(Locale.ROOT, "%-16s %14s  %s", "Tunable", "Value", "Expression"));
            asked.forEach((tunable, value) -> ctx.out().line(String.format(Locale.ROOT, "%-16s %14d  %s", tunable,
                    value, "Default")));
        }

        /* What the kernel sizes by the memory it has, in the order kctune prints them. */
        private static Map<String, Long> tunables(final int memoryMb) {
            final long mb = Math.max(1, memoryMb);
            final Map<String, Long> out = new LinkedHashMap<>();
            out.put("filecache_max", mb * BYTES_PER_MB / 2L);
            out.put("filecache_min", mb * BYTES_PER_MB / 20L);
            out.put("maxfiles", 2_048L);
            out.put("maxuprc", 256L);
            out.put("nproc", 4_200L);
            out.put("shmmax", mb * BYTES_PER_MB / 4L);
            out.put("swchunk", 2_048L);
            return out;
        }
    }

    /** setboot: the disk the machine starts from, and whether it starts by itself. */
    @TextHolder
    static final class Setboot implements ITool {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.pkux.setboot.summary",
                "what the machine starts from");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.pkux.setboot.about", "Prints the disk the machine"
                + " starts from, the one it tries when that fails, and whether it starts by itself. The order itself is"
                + " chosen in the firmware's setup.");
        private static final TextKey IN_THE_FIRMWARE = TextKey.of("jsc.cli.pkux.setboot.in_the_firmware",
                "setboot: the boot order is kept by the firmware; change it in the machine's setup");

        @Override public String name() {
            return "setboot";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<String> seeAlso() {
            return List.of("ioscan");
        }

        @Override public void run(final CliContext ctx) {
            if (ctx.hasArgs()) {
                ctx.out().error(IN_THE_FIRMWARE.text());
                return;
            }
            final DeviceMap map = ctx.computer().devices();
            final int disks = map == null ? 0 : map.disks().size();
            ctx.out().line("Primary bootpath : " + (disks > 0 ? "0/1/1/0.0" : "<none>"));
            ctx.out().line("HA Alternate bootpath : " + (disks > 1 ? "0/1/1/0.1" : "<none>"));
            ctx.out().line("Alternate bootpath : <none>");
            ctx.out().line("");
            ctx.out().line("Autoboot is ON (enabled)");
        }
    }

    /** parstatus: the hard partitions the machine is cut into, which here is the one it is whole. */
    @TextHolder
    static final class Parstatus implements ITool {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.pkux.parstatus.summary",
                "the hard partitions of this machine");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.pkux.parstatus.about", "Prints the partitions the"
                + " machine is cut into, with the processors and the memory of each. A machine of one board is one"
                + " partition; Integrity virtual machines, hpvmstatus, cut it finer.");

        @Override public String name() {
            return "parstatus";
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public List<String> seeAlso() {
            return List.of("machinfo");
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            ctx.out().line("[Partition]");
            ctx.out().line("Par                # of   Memory");
            ctx.out().line("Num Status         Cores  (GB)      Partition Name");
            ctx.out().line("=== ============== =====  ========  ==============================");
            ctx.out().line(String.format(Locale.ROOT, "%3d %-14s %5d  %8.1f  %s", 0, "Active", computer.cores(),
                    computer.memory().totalMb() / 1_024.0, computer.hostname()));
        }
    }
}
