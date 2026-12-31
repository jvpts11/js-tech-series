/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.computers.blockentity.WindowKills;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.parts.InstalledCopy;
import dev.jstech.computers.program.ComputerConsoleState;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Makes a machine one of its generations (computers/docs/design/nixos.md): the programs it was built with are put on
 * and those no other part of it asks for are taken off, its name, its services, its firewall and its containers are as
 * it says. A program somebody installed outside every generation, as {@code nix-env -iA} does, is the player's own and
 * is left alone; so are their files, in every one of them.
 */
public final class NixActivation {

    /** Where the programs a nix-shell brought are written down, so that a machine that falls does not keep them. */
    static final String FOR_A_MOMENT = "nix-shell";
    /** The group whose members may do what the administrator does. */
    static final String WHEEL = "wheel";
    private static final int SSH_PORT = 22;

    private NixActivation() {
    }

    /**
     * Has the machine start as that generation, or as the one it starts by itself for 0 or one it no longer has.
     *
     * @return whether anything of the machine is not as it was
     */
    public static boolean start(final IOsHost host, final ServerLevel level, final int number) {
        final ItemStack disk = host.systemDisk();
        final ComputerConsoleState console = host.console();
        if (disk.isEmpty() || console == null) {
            return false;
        }
        final boolean left = endShells(host, console);
        final List<NixGeneration> all = NixGenerations.on(disk);
        final NixGeneration asked = NixGenerations.find(all, number);
        final NixGeneration now = asked != null ? asked : NixGenerations.find(all, NixGenerations.startsBy(disk));
        final NixGeneration before = NixGenerations.running(disk);
        if (now == null || before != null && before.text().equals(now.text())) {
            return left;
        }
        become(host, level, before, now);
        return true;
    }

    /** Makes the machine that generation, from the one it is: what is needed of it is there already, or in the store. */
    public static void become(final IOsHost host, final ServerLevel level, @Nullable final NixGeneration before,
                              final NixGeneration now) {
        final ItemStack disk = host.systemDisk();
        final ComputerConsoleState console = Objects.requireNonNull(host.console(), "console");
        programs(host, level, console, before, now);
        if (now.whole()) {
            if (!now.hostName().isEmpty()) {
                console.setChosenHostname(Hostnames.normalize(now.hostName()));
            }
            console.settings().setRemoteAllowed(now.ssh());
            console.settings().setCronEnabled(now.cron());
            firewall(console, now);
            containers(host, level, before, now);
        }
        NixGenerations.run(disk, now);
        PartSetup.weigh(host);
        host.setChanged();
    }

    /** What the programs weigh that no program of the machine is, and one of its generations still needs. */
    public static int storeMb(final IOsHost host) {
        final ComputerConsoleState console = host.console();
        if (console == null) {
            return 0;
        }
        int mb = 0;
        for (final String id : stored(host.systemDisk())) {
            final ProgramSpec spec = console.isInstalled(id) ? null : NixMachineShelf.specOf(id);
            mb += spec == null ? 0 : spec.minDiskMb();
        }
        return mb;
    }

    /** Every program some generation on that disk has, by id: what is in its store. */
    static Set<String> stored(final ItemStack disk) {
        final Set<String> out = new LinkedHashSet<>();
        NixGenerations.on(disk).forEach(one -> out.addAll(one.ids()));
        return out;
    }

    /* The programs of the last generation go, and of any other, unless this one has them; what it has comes. */
    private static void programs(final IOsHost host, final ServerLevel level, final ComputerConsoleState console,
                                 @Nullable final NixGeneration before, final NixGeneration now) {
        final Set<String> theirs = new HashSet<>(stored(host.systemDisk()));
        if (before != null) {
            theirs.addAll(before.ids());
        }
        final Set<String> wanted = Set.copyOf(now.ids());
        for (final String id : theirs) {
            if (!wanted.contains(id) && console.isInstalled(id)) {
                SetupRunner.take(host, console, ResourceLocation.parse(id));
                WindowKills.endProgram(host, level, ResourceLocation.parse(id));
            }
        }
        for (final String id : now.ids()) {
            final ProgramSpec spec = NixMachineShelf.specOf(id);
            if (spec != null && !console.isInstalled(id)) {
                SetupRunner.put(host, console, spec);
                console.keepCopy(id, new InstalledCopy(Set.of(), "", spec.minDiskMb()));
            }
            if (spec != null && now.services().contains(spec.commandName())) {
                host.startService(spec.id());
            }
        }
    }

    /* Nothing said of the firewall leaves it as the player has it; one that is on lets in what it names alone. */
    private static void firewall(final ComputerConsoleState console, final NixGeneration now) {
        if (now.firewall() == null) {
            return;
        }
        if (!now.firewall()) {
            console.setFirewall(Firewall.OPEN.turned(false));
            return;
        }
        final List<Firewall.Rule> rules = new ArrayList<>();
        final Set<Integer> tcp = new LinkedHashSet<>(now.tcp());
        if (now.ssh()) {
            // Whoever may sign in has to get in: the service opens its own port, as it does.
            tcp.add(SSH_PORT);
        }
        tcp.forEach(port -> rules.add(open(port, PortProtocol.TCP)));
        now.udp().forEach(port -> rules.add(open(port, PortProtocol.UDP)));
        console.setFirewall(new Firewall(true, Firewall.Action.BLOCK, Firewall.Action.ALLOW,
                rules.subList(0, Math.min(rules.size(), Firewall.MOST_RULES))));
    }

    private static Firewall.Rule open(final int port, final PortProtocol by) {
        return new Firewall.Rule("nixos-fw " + port, Firewall.Direction.IN, by, port, Firewall.Action.ALLOW,
                Firewall.Profile.ALL, true);
    }

    /* The containers of the last generation go, unless this one has them as they are; those it has are run. */
    private static void containers(final IOsHost host, final ServerLevel level, @Nullable final NixGeneration before,
                                   final NixGeneration now) {
        final long tick = level.getGameTime();
        if (before != null) {
            for (final NixConfig.Container one : before.containers()) {
                if (!now.containers().contains(one)) {
                    Harbor.remove(host, one.name(), tick);
                }
            }
        }
        final List<Container> there = Harbor.containers(host);
        for (final NixConfig.Container one : now.containers()) {
            if (Harbor.find(there, one.name()) == null) {
                Harbor.run(host, one.name(), one.image(), 0, one.ports().isEmpty() ? "" : one.ports().getFirst(), tick);
            }
        }
    }

    /** Takes off what every nix-shell of the machine had, as leaving them does. */
    static boolean endShells(final IOsHost host, final ComputerConsoleState console) {
        final List<String> had = console.settings().lines(FOR_A_MOMENT);
        if (had.isEmpty()) {
            return false;
        }
        had.forEach(id -> SetupRunner.take(host, console, ResourceLocation.parse(id)));
        console.settings().setLines(FOR_A_MOMENT, List.of());
        PartSetup.weigh(host);
        return true;
    }
}
