/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.install;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Solaris JumpStart (computers/docs/design/operating-systems.md): a Solarix server set up with setup_install_server
 * installs its own system over the network on every machine it names with add_install_client, with nobody at the
 * machine's keyboard. A machine of the network finds the server that names it, and its firmware's network boot offers
 * that install beside the Mirror's.
 */
@TextHolder
public final class JumpStart {

    /** The start of a network boot offer's id that names a JumpStart install rather than a Mirror's system. */
    public static final String OFFER_PREFIX = "jumpstart:";
    /* The systems that serve installs over the network, and what their install server is called. */
    private static final Map<Platform, String> INSTALL_SERVERS = Map.of(Platform.SOLARIX, "JumpStart",
            Platform.PK_UX, "Ignis-UX");

    private static final TextKey NO_SERVER = TextKey.of("jsc.jumpstart.no_server",
            "Timeout waiting for ARP/RARP packet: no JumpStart server names this machine.");
    private static final TextKey CANNOT_RUN = TextKey.of("jsc.jumpstart.cannot_run",
            "%s, which the JumpStart server installs, does not run on this machine.");

    private JumpStart() {
    }

    /**
     * An install server's install for a machine: the server's name, the system it installs, and what the install
     * server is called on its system (JumpStart on Solarix, Ignis-UX on PK-UX).
     *
     * @param server the server, by its host name
     * @param system the system it installs
     * @param tool   the install server's own name
     */
    public record Served(String server, OsDef system, String tool) {
    }

    /**
     * Whether {@code machine}'s own firmware boots from the network whatever its age: Sun's did from the first, while
     * no other board of the Vintage does.
     */
    public static boolean bootsNet(final IOsHost machine) {
        final ComputerBuild build = machine.currentBuild();
        return build != null && !build.cpus().isEmpty() && build.cpus().getFirst().isa().runs(Isas.SPARC_V7);
    }

    /** The JumpStart server of the machine's network that names {@code machine} as its client, if any. */
    public static Optional<Served> serverFor(final ServerLevel level, final IOsHost machine) {
        if (!(machine instanceof IComputerTerminalHost terminal)) {
            return Optional.empty();
        }
        final String client = terminal.hostname();
        for (final Map.Entry<String, NetworkHosts.Host> entry : new RemoteComputerService(terminal, level).computers()
                .entrySet()) {
            final IOsHost server = entry.getValue().osHost().orElse(null);
            if (server == null || !server.isRunning()) {
                continue;
            }
            final ComputerConsoleState console = server.console();
            final OsDef serverSystem = server.installedOs();
            if (console == null || serverSystem == null || !INSTALL_SERVERS.containsKey(serverSystem.platform())
                    || console.settings().jumpStartSystem().isEmpty()
                    || !names(console.settings().jumpStartClients(), client)
                    && !names(console.settings().jumpStartClients(), called(machine))) {
                continue;
            }
            final OsDef system = OsRegistry.getOs(ResourceLocation.tryParse(console.settings().jumpStartSystem()));
            if (system != null) {
                return Optional.of(new Served(entry.getKey(), system, INSTALL_SERVERS.get(serverSystem.platform())));
            }
        }
        return Optional.empty();
    }

    /**
     * Whether {@code clients}, as an install server's admin wrote them, name the machine whose hostname is
     * {@code hostname}: each is read as the hostname a machine called that has, so SunBox is sunbox.
     */
    public static boolean names(final List<String> clients, final String hostname) {
        return !hostname.isEmpty()
                && clients.stream().anyMatch(client -> Hostnames.normalize(client).equals(hostname));
    }

    /**
     * The machine an install server's client {@code name} is, among the {@code computers} of its network by hostname:
     * the one of that hostname, else the one a player called so that has no hostname of its own yet.
     */
    public static Optional<NetworkHosts.Host> clientNamed(final Map<String, NetworkHosts.Host> computers,
                                                          final String name) {
        final String wanted = Hostnames.normalize(name);
        final NetworkHosts.Host host = computers.get(wanted);
        return host != null || wanted.isEmpty() ? Optional.ofNullable(host) : computers.values().stream()
                .filter(each -> each.osHost().filter(machine -> called(machine).equals(wanted)).isPresent())
                .findFirst();
    }

    /*
     * The hostname the name a player gave {@code machine} makes, empty once a hostname is set in its system. A machine
     * with no system goes by an automatic one no player sees, and its name is the only one there is to type.
     */
    private static String called(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        return console != null && !console.chosenHostname().isEmpty() ? "" : Hostnames.normalize(machine.customName());
    }

    /**
     * Installs the system the JumpStart server names this machine for, onto its install disk, as a hands-off install
     * does: answers why it could not, or null once the copy has begun.
     */
    @Nullable
    public static Text install(final ServerLevel level, final IOsHost machine) {
        final Served served = serverFor(level, machine).orElse(null);
        if (served == null) {
            return NO_SERVER.text();
        }
        if (!machine.runsSystem(served.system())) {
            return CANNOT_RUN.with(served.system().displayName());
        }
        final Text refused = FirmwarePayloads.refusal(machine, served.system(), machine.installedEra() != null
                ? machine.installedEra() : HardwareEra.STANDARD);
        if (refused != null) {
            return refused;
        }
        final int target = machine.defaultInstallSlot();
        final Text failure = FirmwarePayloads.copy(level, machine, served.system(),
                SetupTiming.networkInstallRate(machine.cpuCores(), machine.maxCpuMhz()), OsInstallJob.NO_READER, 0,
                target);
        if (failure == null && !machine.keepsInstalls()) {
            machine.setBootDiskSlot(target);
        }
        // Nobody answers a JumpStart install: the server's profile does, and the machine goes on by itself.
        if (failure == null && machine.installer() != null) {
            machine.installer().startHandsOff();
        }
        return failure;
    }
}
