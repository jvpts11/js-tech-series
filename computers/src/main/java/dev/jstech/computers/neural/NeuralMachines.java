/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.ai.TokenShares;
import dev.jstech.computers.ai.TokensPerTick;
import dev.jstech.computers.ai.WorkRing;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.RackUnitHost;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The machines of a network that do AI work (computers/docs/design/ai.md): every running computer and server with an
 * AI framework or an inference service, read as {@link AiMachine}s, with what their memory has room for.
 */
public final class NeuralMachines {

    /**
     * What works on each machine's accelerators now, the INFERs and the TRAINs alike, sharing its tokens by the weight
     * of their priority.
     */
    static final TokenShares<NodeUuid> SHARES = new TokenShares<>();

    /** The longest a duration is said in, in whole minutes, before it is said in hours. */
    private static final long MINUTES_SAID = 120L;

    private NeuralMachines() {
    }

    /** Every machine of {@code network} that trains, generates or serves, running or not. */
    public static List<Found> on(final ServerLevel level, final NetworkUuid network) {
        final List<Found> out = new ArrayList<>();
        for (final NetworkHosts.Host host : NetworkHosts.on(level, network)) {
            final Optional<IOsHost> os = host.osHost();
            final AiMachine machine = os.map(AiMachine::of).orElse(null);
            if (machine != null && (machine.framework() || machine.serves())) {
                out.add(new Found(host, os.get(), machine));
            }
        }
        return out;
    }

    /** The machine of {@code network} called {@code name}, or with node id {@code name}. */
    public static Optional<Found> named(final ServerLevel level, final NetworkUuid network, final String name) {
        for (final Found found : on(level, network)) {
            if (found.host().hostname().equalsIgnoreCase(name)
                    || found.machine().node().value().toString().equalsIgnoreCase(name)) {
                return Optional.of(found);
            }
        }
        return Optional.empty();
    }

    /** The machine of {@code network} that is node {@code node}. */
    public static Optional<Found> at(final ServerLevel level, final NetworkUuid network, final NodeUuid node) {
        for (final Found found : on(level, network)) {
            if (found.machine().node().equals(node)) {
                return Optional.of(found);
            }
        }
        return Optional.empty();
    }

    /**
     * Where a model of {@code bytes} (its weights and its window) would go on {@code found}, after what is loaded
     * there already: video memory first, the rest in system memory; null when it fits in neither.
     */
    @Nullable
    public static Offload placing(final NeuralState state, final ServerLevel level, final NetworkUuid network,
                                  final Found found, final long bytes) {
        final Offload free = free(state, level, network, found);
        return Offload.place(bytes, free.vramBytes(), free.memoryBytes());
    }

    /** The video memory and the system memory {@code found} has left for a model, after what is loaded there. */
    public static Offload free(final NeuralState state, final ServerLevel level, final NetworkUuid network,
                               final Found found) {
        return freeFor(state, level, network, found, null);
    }

    /**
     * What {@link #free} answers, for a LOAD of the model with id {@code loading}: a copy of it already on
     * {@code found} gives its place up to the new one, so what that copy takes counts as free. What the monitors and
     * the windows of the machine hold does not, and the conversations there make way.
     */
    public static Offload freeFor(final NeuralState state, final ServerLevel level, final NetworkUuid network,
                                  final Found found, @Nullable final UUID loading) {
        return CardAccount.freeFor(state, level, found, loading);
    }

    /**
     * Says {@code found} made {@code tokens} this tick out of the {@code most} it can, 0 for all it can do: its
     * accelerators draw their watts, heat it and show on every screen by how hard that works them.
     */
    public static void worked(final Found found, final long now, final long tokens, final long most) {
        final int busy = most <= 0L ? WorkRing.WHOLE : TokensPerTick.busyMilli(tokens, most);
        MachineWork.mark(found.machine().node(), now, tokens, busy);
        final double share = (double) busy / WorkRing.WHOLE;
        if (found.os() instanceof RackUnitHost unit) {
            unit.rack().reportLoad(unit.row(), share);
            if (found.machine().drivesWafer()) {
                unit.rack().reportWaferWork();
            }
        } else if (found.host().block() instanceof AbstractComputerBlockEntity computer) {
            computer.reportLoad(share);
        }
    }

    /** A duration of {@code ticks}, as a person says it: seconds, minutes, or hours. */
    public static String duration(final long ticks) {
        final long seconds = Math.max(1L, ticks / 20L);
        if (seconds < 60L) {
            return seconds + " s";
        }
        final long minutes = seconds / 60L;
        return minutes <= MINUTES_SAID ? minutes + " min" : minutes / 60L + " h";
    }

    /**
     * The machines whose video memory {@code found} shares, itself among them: the AI Servers of a rack a GPU
     * Interconnect Switch joins; itself alone for any other.
     */
    public static List<Found> pooledWith(final ServerLevel level, final Found found) {
        final NetworkUuid network = found.os().networkUuid();
        if (!(found.os() instanceof RackUnitHost unit) || !found.machine().aiServer() || network == null
                || !unit.rack().holdsUnit(RackUnitItem.Kind.GPU_SWITCH)) {
            return List.of(found);
        }
        final List<Found> out = new ArrayList<>();
        for (final Found other : on(level, network)) {
            if (other.os() instanceof RackUnitHost peer && peer.rack() == unit.rack() && other.machine().aiServer()) {
                out.add(other);
            }
        }
        return out.isEmpty() ? List.of(found) : out;
    }

    /**
     * One machine that does AI work.
     *
     * @param host    how the network knows it
     * @param os      the machine itself
     * @param machine what it brings to AI work now
     */
    public record Found(NetworkHosts.Host host, IOsHost os, AiMachine machine) {

        /** The name the network knows it by. */
        public String name() {
            return host.hostname();
        }
    }
}
