/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.raid.MdArray;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * mdadm on Linux (computers/docs/design/storage.md): {@code --create} makes a RAID 1 array of two disks,
 * {@code --detail} shows how it stands, {@code --add} puts a disk in place of one gone and rebuilds its copy,
 * {@code --stop} frees its disks.
 */
@TextHolder
final class MdadmCommands {

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.mdadm.summary", "make and look after RAID 1 arrays");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.mdadm.about",
            "mdadm --create /dev/md0 --level=1 --raid-devices=2 /dev/sda /dev/sdb keeps the same copy on both disks;"
                    + " --detail /dev/md0 shows it; --add /dev/md0 /dev/sdc puts a disk in place of one gone and"
                    + " rebuilds the copy; --stop /dev/md0 frees the disks. When a disk fails the array keeps running"
                    + " on the other.");
    private static final TextKey USAGE = TextKey.of("jsc.cli.mdadm.usage",
            "Usage: mdadm --create|--detail|--add|--stop /dev/mdN [devices]");
    private static final TextKey NO_ARRAYS = TextKey.of("jsc.cli.mdadm.no_arrays", "mdadm: no arrays on this machine");
    private static final TextKey NO_SUCH = TextKey.of("jsc.cli.mdadm.no_such",
            "mdadm: cannot open %s: No such file or directory");
    /* The states as mdadm writes them. */
    private static final Map<MdArray.State, String> STATES = Map.of(
            MdArray.State.CLEAN, "clean", MdArray.State.DEGRADED, "clean, degraded",
            MdArray.State.REBUILDING, "clean, degraded, recovering", MdArray.State.FAILED, "inactive");
    private static final Map<String, String> VERBS = Map.of(
            "--create", "create", "-C", "create", "--add", "add", "-a", "add", "--stop", "stop", "-S", "stop");

    private MdadmCommands() {
    }

    /** The commands. */
    static List<ICliCommand> all() {
        return List.of(new Mdadm());
    }

    private static void detail(final CliContext ctx, final String name) {
        final List<MdArrays.View> views = ctx.computer().mdArrays();
        if (views.isEmpty()) {
            ctx.out().error(NO_ARRAYS);
            return;
        }
        boolean found = false;
        for (final MdArrays.View view : views) {
            if (!name.isEmpty() && !name.endsWith(view.name())) {
                continue;
            }
            found = true;
            ctx.out().line("/dev/" + view.name() + ":");
            ctx.out().line("        Raid Level : raid1");
            ctx.out().line(String.format(Locale.ROOT, "        Array Size : %d MB", view.sizeMb()));
            ctx.out().line("      Raid Devices : 2");
            final String state = "             State : " + STATES.get(view.state());
            if (view.state() == MdArray.State.CLEAN) {
                ctx.out().ok(state);
            } else {
                ctx.out().warn(state);
            }
            if (view.state() == MdArray.State.REBUILDING) {
                ctx.out().warn(String.format(Locale.ROOT, "    Rebuild Status : %d%% complete, %d min left",
                        view.progress(), view.minutesLeft()));
            }
            ctx.out().line("    Number   State           Device");
            for (int i = 0; i < view.members().size(); i++) {
                final MdArrays.MemberView m = view.members().get(i);
                final String row = String.format(Locale.ROOT, "       %d     %-15s /dev/%s", i,
                        m.status().equals("in_sync") ? "active sync" : m.status().equals("rebuilding")
                                ? "spare rebuilding" : "removed", m.device());
                if (m.status().equals("gone")) {
                    ctx.out().error(row);
                } else {
                    ctx.out().line(row);
                }
            }
        }
        // An array named that is not there says so, as mdadm does, rather than printing nothing.
        if (!found) {
            ctx.out().error(NO_SUCH.with(name));
        }
    }

    /** mdadm: its first option the verb, then the array, then the disks. */
    static final class Mdadm implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public String name() {
            return "mdadm";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public Offered next(final WordAt at) {
            return at.following("--create /dev/md0 --level=1 --raid-devices=2 <disk> <disk> | --detail <array>"
                    + " | --add <array> <disk> | --stop <array>", Map.of("disk", DiskNames::disks, "array",
                    there -> Offered.words(there.computer().mdArrays().stream().map(view -> "/dev/" + view.name())
                            .toList())));
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = ctx.args();
            String verb = "";
            String array = "";
            final List<String> devices = new ArrayList<>();
            boolean details = false;
            for (final String a : args) {
                if (VERBS.containsKey(a)) {
                    verb = VERBS.get(a);
                } else if (a.equals("--detail") || a.equals("-D")) {
                    details = true;
                } else if (a.startsWith("-")) {
                    continue;
                } else if (array.isEmpty() && a.replace("/dev/", "").startsWith("md")) {
                    array = a;
                } else {
                    devices.add(a);
                }
            }
            if (details) {
                detail(ctx, array);
                return;
            }
            if (verb.isEmpty() || array.isEmpty()) {
                ctx.out().line(USAGE);
                return;
            }
            final ICliComputer.OpResult result = ctx.computer().md(verb, array, devices);
            if (result.ok()) {
                ctx.out().line(result.message());
            } else {
                ctx.out().error(result.message());
            }
        }
    }
}
