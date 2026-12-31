/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.studio;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.VirtualStudioCompile;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.sigma.BuildTime;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The builds of the studios, on the computer they are done on (computers/docs/design/sigma.md): what a studio compiles
 * takes the time this computer's processors give it, and while it does the compiler is one of the computer's processes
 * and holds its memory, as a real build is seen in a task manager.
 */
public final class StudioBuilds {

    /** The compiler as a process of the computer. */
    public static final String PROCESS = "sgsc";

    private StudioBuilds() {
    }

    /** Registers the payloads. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, StudioBuildPayload.TYPE, StudioBuildPayload.STREAM_CODEC,
                ComputerAccess.machineOrSession(StudioBuildPayload::hostPos), StudioBuilds::handle);
        registrar.playToClient(StudioBuildTimePayload.TYPE, StudioBuildTimePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(StudioBuilds::handleTime));
    }

    /** Runs the compiler on the computer for as long as the build takes there, or ends it, and says how long it is. */
    public static void handle(final StudioBuildPayload payload, final ServerPlayer player, final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost computer)) {
            return;
        }
        final long now = level.getGameTime();
        final int ticks = BuildTime.ticks(payload.chars(), capacityOf(computer), payload.release());
        if (computer instanceof AbstractComputerBlockEntity machine) {
            // One compiler a player: a second build of theirs takes the first one's place, as the studio does.
            machine.host(PROCESS, player.getUUID().getLeastSignificantBits(), BuildTime.memoryMb(payload.chars(),
                    computer.ramTotalMb()), payload.going() ? now + ticks : now - 1L);
        }
        if (payload.going()) {
            PacketDistributor.sendToPlayer(player, new StudioBuildTimePayload(payload.build(), ticks));
        }
    }

    /** What the computer's processors orchestrate, which is what a build goes by; 1 for one with none in it. */
    public static long capacityOf(final IOsHost computer) {
        if (computer instanceof IComputerTerminalHost terminal) {
            return Math.max(1L, terminal.orchestrationCapacity());
        }
        final ComputerBuild build = computer.currentBuild();
        return build == null ? 1L : Math.max(1L, build.totalCapacity());
    }

    private static void handleTime(final StudioBuildTimePayload payload, final Player player) {
        VirtualStudioCompile.timed(payload);
    }
}
