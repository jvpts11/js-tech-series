/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Beacon's scrape: asked by its dashboard, answered with the network's figures, each machine and the alerts firing.
 *
 * @param hostPos        the machine Beacon runs on
 * @param ask            whether this is the dashboard asking
 * @param up             the machines that answer
 * @param total          the machines on the network
 * @param itemsStored    the items the network stores
 * @param watts          what the machines draw from the line
 * @param machines       each machine
 * @param alerts         the alerts firing
 * @param storageUsedMb  the storage used
 * @param storageTotalMb the storage there is
 * @param inKbps         the traffic coming in
 * @param outKbps        the traffic going out
 */
public record BeaconPayload(IHostAddress hostPos, boolean ask, int up, int total, long itemsStored, int watts,
                            List<Machine> machines, List<Alert> alerts, long storageUsedMb, long storageTotalMb,
                            int inKbps, int outKbps) implements CustomPacketPayload {

    private static final int MAX = 96;
    private static final int TEXT = 48;

    public static final CustomPacketPayload.Type<BeaconPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "beacon"));

    public static final StreamCodec<RegistryFriendlyByteBuf, BeaconPayload> STREAM_CODEC =
            StreamCodec.of(BeaconPayload::write, BeaconPayload::read);

    public BeaconPayload {
        machines = List.copyOf(machines.subList(0, Math.min(MAX, machines.size())));
        alerts = List.copyOf(alerts.subList(0, Math.min(MAX, alerts.size())));
    }

    /** The dashboard asking. */
    public static BeaconPayload asking(final IHostAddress hostPos) {
        return new BeaconPayload(hostPos, true, 0, 0, 0L, 0, List.of(), List.of(), 0L, 0L, 0, 0);
    }

    @Override
    public CustomPacketPayload.Type<BeaconPayload> type() {
        return TYPE;
    }

    /** A machine: its name, whether it answers, whether it needs a look, its processors' load. */
    public record Machine(String name, boolean up, boolean warn, int cpuPercent) {
    }

    /** An alert: the machine, whether it stopped, and its heat when it runs hot. */
    public record Alert(String machine, boolean down, int celsius) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final BeaconPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        buf.writeVarInt(p.up());
        buf.writeVarInt(p.total());
        buf.writeVarLong(p.itemsStored());
        buf.writeVarInt(p.watts());
        buf.writeVarInt(p.machines().size());
        for (final Machine m : p.machines()) {
            buf.writeUtf(clip(m.name()), TEXT);
            buf.writeBoolean(m.up());
            buf.writeBoolean(m.warn());
            buf.writeVarInt(m.cpuPercent());
        }
        buf.writeVarInt(p.alerts().size());
        for (final Alert a : p.alerts()) {
            buf.writeUtf(clip(a.machine()), TEXT);
            buf.writeBoolean(a.down());
            buf.writeVarInt(a.celsius());
        }
        buf.writeVarLong(p.storageUsedMb());
        buf.writeVarLong(p.storageTotalMb());
        buf.writeVarInt(p.inKbps());
        buf.writeVarInt(p.outKbps());
    }

    private static BeaconPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final int up = buf.readVarInt();
        final int total = buf.readVarInt();
        final long items = buf.readVarLong();
        final int watts = buf.readVarInt();
        final int machineCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Machine> machines = new ArrayList<>(machineCount);
        for (int i = 0; i < machineCount; i++) {
            machines.add(new Machine(buf.readUtf(TEXT), buf.readBoolean(), buf.readBoolean(), buf.readVarInt()));
        }
        final int alertCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Alert> alerts = new ArrayList<>(alertCount);
        for (int i = 0; i < alertCount; i++) {
            alerts.add(new Alert(buf.readUtf(TEXT), buf.readBoolean(), buf.readVarInt()));
        }
        return new BeaconPayload(hostPos, ask, up, total, items, watts, machines, alerts, buf.readVarLong(),
                buf.readVarLong(), buf.readVarInt(), buf.readVarInt());
    }

    private static String clip(final String text) {
        return text.length() > TEXT ? text.substring(0, TEXT) : text;
    }
}
