/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.PortNat;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.PortRoutes;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.text.Text;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * A machine's programs talking through ports (computers/docs/design/internet.md): connecting to a port of another
 * computer, or of this one, by its name or its address, and sending single messages, each carried by
 * {@link PortTraffic} the way {@link PortRoutes} finds.
 */
public final class PortService {

    private final IOsHost machine;
    private final BlockEntity block;
    private final ServerLevel level;

    PortService(final IOsHost machine, final BlockEntity block, final ServerLevel level) {
        this.machine = machine;
        this.block = block;
        this.level = level;
    }

    /** What came of sending a single message: sent, refused for a reason the program is told, or off a network. */
    public record Sent(boolean onNetwork, @Nullable Text refusal) {
    }

    /**
     * Asks for a connection from the program numbered {@code program} to {@code port} of {@code target}; the program
     * is told in a later tick whether it opened. Empty when the machine is on no network.
     */
    public Optional<Long> connect(final int program, final String target, final int port) {
        final NetworkStanding here = NetworkStanding.of(this.machine, this.block, this.level);
        if (here == null) {
            return Optional.empty();
        }
        final PortRoutes.Found found = here.route(this.level, target, port, PortProtocol.TCP);
        final PortRoutes.Route route = found.route();
        final MachinePrograms there = route == null ? null : programsOf(route.host());
        return Optional.of(PortTraffic.connect(this.level.getServer(), here.programs(), program, there,
                found.portOr(port), found.ticks(), found.from(), route == null ? target : route.to(),
                found.refusalText()));
    }

    /**
     * Sends {@code value}, as it travels, to {@code port} of {@code target}, from {@code fromPort} of this machine, or
     * a port picked for it when that is 0. A message a gateway sends nowhere is lost without a word, as a datagram is.
     */
    public Sent sendTo(final String target, final int port, final int fromPort, final String value) {
        final NetworkStanding here = NetworkStanding.of(this.machine, this.block, this.level);
        if (here == null) {
            return new Sent(false, null);
        }
        final PortRoutes.Found found = here.route(this.level, target, port, PortProtocol.UDP);
        final PortRoutes.Route route = found.route();
        if (route == null) {
            return new Sent(true, found.lost() ? null : found.refusal());
        }
        final int from = fromPort > 0 ? fromPort : PortTraffic.picked();
        // The answer to it is let back in past this computer's own firewall, wherever it went.
        PortNat.said(here.self().node(), from, route.host().node(), this.level.getGameTime());
        if (!route.network().equals(here.network())) {
            // Out through the gateway: an answer to that port comes back in for a while, with no rule.
            PortNat.sent(here.network(), PortProtocol.UDP, from, here.self().node(), this.level.getGameTime());
        }
        final MachinePrograms there = programsOf(route.host());
        if (there != null) {
            PortTraffic.datagram(this.level.getServer(), there, route.port(), route.from(), from, value,
                    route.ticks());
        }
        return new Sent(true, null);
    }

    /** Sends {@code value} on the connection {@code id} from program {@code program}; false when it is closed. */
    public boolean send(final long id, final int program, final String value) {
        final MachinePrograms programs = this.machine.programs();
        return programs != null && PortTraffic.send(this.level.getServer(), id, programs, program, value);
    }

    /** Closes the connection {@code id} from the program numbered {@code program}'s end. */
    public void close(final long id, final int program) {
        final MachinePrograms programs = this.machine.programs();
        if (programs != null) {
            PortTraffic.close(this.level.getServer(), id, programs, program);
        }
    }

    /**
     * The programs of a computer of a network, its own and no other's: a machine's, one server's in its cabinet, or a
     * guest's or zone's, which answers at its own address with what runs in it.
     */
    @Nullable
    public static MachinePrograms programsOf(final NetworkHosts.Host host) {
        return host.osHost().map(IOsHost::programs).orElse(null);
    }
}
