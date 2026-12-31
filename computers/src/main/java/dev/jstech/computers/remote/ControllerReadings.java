/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/**
 * What a server's management controller reads of its parts (computers/docs/design/programs.md): the processor by its
 * model, what the server takes from the line, the heat of the cabinet it stands in, the disk its firmware starts and
 * the last things its network logged of it.
 *
 * @param processor the processor by its model, with how many there are where there are several; empty for none
 * @param watts     what the server takes from the line now
 * @param celsius   how hot its cabinet is, in whole degrees
 * @param ambient   the room round the cabinet, in whole degrees
 * @param heat      the heat the cabinet's machines make, in watts
 * @param budget    what the cabinet takes away, in watts
 * @param clock     the share of their clock the heat leaves its machines, in percent
 * @param bootDisk  the disk its firmware starts, by its model; empty while it starts none
 * @param log       the last lines the network's event log has of it, the newest first
 */
@TextHolder
public record ControllerReadings(Text processor, int watts, int celsius, int ambient, int heat, int budget, int clock,
                                 Text bootDisk, List<Text> log) {

    /** The most lines of its log a controller shows. */
    public static final int MOST_LOG = 24;
    /** What is read of no server. */
    public static final ControllerReadings NONE =
            new ControllerReadings(Text.EMPTY, 0, 0, 0, 0, 0, 100, Text.EMPTY, List.of());
    private static final TextKey LOGGED = TextKey.of("jsc.controller.logged", "Day %s %s  %s");
    private static final StreamCodec<ByteBuf, List<Text>> LOG =
            TextCodecs.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_LOG));
    public static final StreamCodec<RegistryFriendlyByteBuf, ControllerReadings> STREAM_CODEC = StreamCodec.of(
            (buf, r) -> {
                TextCodecs.STREAM_CODEC.encode(buf, r.processor());
                buf.writeVarInt(r.watts());
                buf.writeVarInt(r.celsius());
                buf.writeVarInt(r.ambient());
                buf.writeVarInt(r.heat());
                buf.writeVarInt(r.budget());
                buf.writeVarInt(r.clock());
                TextCodecs.STREAM_CODEC.encode(buf, r.bootDisk());
                LOG.encode(buf, r.log());
            },
            buf -> new ControllerReadings(TextCodecs.STREAM_CODEC.decode(buf), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    TextCodecs.STREAM_CODEC.decode(buf), LOG.decode(buf)));
    private static final long TICKS_PER_DAY = 24_000L;
    private static final long TICKS_PER_HOUR = 1_000L;
    /* The hour the world's clock starts at. */
    private static final long FIRST_HOUR = 6L;
    private static final long MINUTES_PER_HOUR = 60L;

    public ControllerReadings {
        log = List.copyOf(log.size() > MOST_LOG ? log.subList(0, MOST_LOG) : log);
    }

    /** What the controller behind {@code found} reads of {@code unit}, its server. */
    static ControllerReadings of(final ServerLevel level, final ServerControllers.Found found, final IOsHost unit) {
        final AbstractServerHostBlockEntity cabinet = found.cabinet();
        final ThermalState heat = cabinet.thermal();
        final double watts = AbstractServerHostBlockEntity.bayWatts(unit.currentBuild(),
                cabinet.bayPowerOn(found.slot()));
        final ItemStack boots = unit.systemDisk();
        return new ControllerReadings(processorOf(unit), (int) Math.round(watts), heat.celsius(), heat.ambient(),
                heat.heatWatts(), heat.budgetWatts(), heat.clockPercent(),
                boots.isEmpty() ? Text.EMPTY : GameText.of(boots.getHoverName()), logOf(level, found));
    }

    private static Text processorOf(final IOsHost unit) {
        for (final ItemStack part : unit.hardwareStacks()) {
            if (!part.isEmpty() && HardwareRegistry.cpu(part) != null) {
                return FirmwareStatePayload.Machine.several(unit.installedCpus(), GameText.of(part.getHoverName()));
            }
        }
        return Text.EMPTY;
    }

    /* The last lines of the network's event log that are of this server, each with the world's clock at the time. */
    private static List<Text> logOf(final ServerLevel level, final ServerControllers.Found found) {
        final String hostname = found.host().hostname();
        return NetworkEventLog.of(level).newest(found.network(), level.getGameTime(),
                event -> found.host().node() != null && found.host().node().equals(event.machine())
                        || hostname.equalsIgnoreCase(event.machineName()), MOST_LOG).stream()
                .map(ControllerReadings::logged).toList();
    }

    private static Text logged(final NetworkEvent event) {
        final long clock = event.dayTime() % TICKS_PER_DAY;
        final long hour = (clock / TICKS_PER_HOUR + FIRST_HOUR) % 24L;
        final long minute = clock % TICKS_PER_HOUR * MINUTES_PER_HOUR / TICKS_PER_HOUR;
        return LOGGED.with(event.dayTime() / TICKS_PER_DAY, String.format(Locale.ROOT, "%02d:%02d", hour, minute),
                event.message());
    }
}
