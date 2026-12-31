/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.client.os.MachineLog;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.machine.MachineJournals;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.journal.MachineJournal;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** The windows that read a computer's journal ask for it here, and are sent it. */
public final class JournalPayloads {

    private JournalPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, JournalPayload.Ask.TYPE, JournalPayload.Ask.STREAM_CODEC,
                ComputerAccess.machineOrFace(JournalPayload.Ask::host), JournalPayloads::tell);
        registrar.playToClient(JournalPayload.TYPE, JournalPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> MachineLog.accept(payload)));
    }

    private static void tell(final JournalPayload.Ask payload, final ServerPlayer player, final ServerLevel level) {
        if (Hosts.at(level, payload.host()) instanceof IOsHost machine) {
            final MachineJournal journal = MachineJournals.of(machine);
            PacketDistributor.sendToPlayer(player, new JournalPayload(payload.host(), Installers.hostName(machine),
                    journal == null ? List.of() : journal.entries()));
        }
    }
}
