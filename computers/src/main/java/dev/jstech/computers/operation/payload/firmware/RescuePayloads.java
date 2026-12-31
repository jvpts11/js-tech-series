/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.firmware;

import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.client.RescueScreen;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.rescue.RescueStick;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The Rescue Stick's session on a monitor (computers/docs/design/storage-devices.md): what the machine is, sent as the
 * stick's boot menu opens, the player's choices there and in the tools, and what each tool did.
 */
public final class RescuePayloads {

    /** The most disks and partitions the panel carries, more than any machine has. */
    public static final int MOST_DISKS = 12;
    public static final int MOST_PARTS = 16;
    private static final int MOST_TEXT = 32;
    /** The boot menu's choices and the tools' run, as an action says them. */
    public static final int START = 0;
    public static final int START_IN_MEMORY = 1;
    public static final int START_SAFE = 2;
    public static final int FIRST_DISK = 3;
    public static final int TURN_OFF = 4;
    public static final int RUN_TOOL = 5;

    /* One partition on the wire. */
    private static final StreamCodec<RegistryFriendlyByteBuf, RescueStick.Part> PART = StreamCodec.of(
            (buf, part) -> {
                buf.writeUtf(TextBounds.clip(part.name(), MOST_TEXT), MOST_TEXT);
                buf.writeUtf(TextBounds.clip(part.type(), MOST_TEXT), MOST_TEXT);
                buf.writeVarLong(part.sizeMb());
                buf.writeBoolean(part.clean());
            },
            buf -> new RescueStick.Part(buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT), buf.readVarLong(),
                    buf.readBoolean()));
    /* One disk on the wire, with its partitions. */
    private static final StreamCodec<RegistryFriendlyByteBuf, RescueStick.Found> DISK = StreamCodec.of(
            (buf, disk) -> {
                buf.writeVarInt(disk.slot());
                buf.writeUtf(TextBounds.clip(disk.device(), MOST_TEXT), MOST_TEXT);
                buf.writeVarLong(disk.sizeMb());
                buf.writeBoolean(disk.startupMissing());
                final List<RescueStick.Part> parts = disk.parts().subList(0, Math.min(MOST_PARTS,
                        disk.parts().size()));
                buf.writeVarInt(parts.size());
                for (final RescueStick.Part part : parts) {
                    PART.encode(buf, part);
                }
            },
            buf -> {
                final int slot = buf.readVarInt();
                final String device = buf.readUtf(MOST_TEXT);
                final long sizeMb = buf.readVarLong();
                final boolean missing = buf.readBoolean();
                final int count = Math.min(MOST_PARTS, buf.readVarInt());
                final List<RescueStick.Part> parts = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    parts.add(PART.decode(buf));
                }
                return new RescueStick.Found(slot, device, sizeMb, parts, missing);
            });

    private RescuePayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, Act.TYPE, Act.STREAM_CODEC,
                ComputerAccess.screenAt(Act::host, Act::monitor, MonitorSessionMenu.Phase.RESCUE),
                RescuePayloads::handleAct);
        registrar.playToClient(State.TYPE, State.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> RescueScreen.accept(payload)));
    }

    /** How the machine stands for the stick's session, with nothing yet said. */
    public static State stateOf(final IHostAddress host, final IOsHost machine) {
        return new State(host, RescueStick.NAME, machine.ramTotalMb(),
                machine.console() != null && machine.console().rescueInMemory(), RescueStick.found(machine),
                Text.EMPTY);
    }

    /*
     * A choice at the stick's boot menu, or a tool run: the session begins, or the machine starts from its disk or
     * turns off, or the tool does what it does to the disk chosen.
     */
    private static void handleAct(final Act payload, final ServerPlayer player, final ServerLevel level) {
        if (!(Hosts.at(level, payload.host()) instanceof IOsHost machine) || machine.console() == null
                || !machine.console().rescue()) {
            return;
        }
        switch (payload.action()) {
            case START_IN_MEMORY -> machine.console().rescueToMemory();
            case FIRST_DISK -> {
                machine.console().endRescue();
                machine.restart();
                MonitorBlock.openSession(player, level, payload.monitor(), payload.host());
                return;
            }
            case TURN_OFF -> {
                machine.console().endRescue();
                machine.setPowered(false);
                player.closeContainer();
                return;
            }
            case RUN_TOOL -> {
                final Text said = RescueStick.run(machine, level, RescueStick.Tool.byId(payload.tool()),
                        payload.slot());
                machine.setChanged();
                final State now = stateOf(payload.host(), machine);
                tell(level, new State(now.host(), now.name(), now.memoryMb(), now.inMemory(), now.found(), said));
                return;
            }
            default -> {
            }
        }
        machine.setChanged();
        tell(level, stateOf(payload.host(), machine));
    }

    /* The session is on the machine's screen, so everybody in front of it reads what came of a tool. */
    private static void tell(final ServerLevel level, final State state) {
        ScreenSessions.eachWatcher(level, state.host(),
                (watcher, monitor) -> PacketDistributor.sendToPlayer(watcher, state));
    }

    /**
     * Client to server: a choice at the stick's boot menu ({@code START} and the others) or a tool run on the disk in
     * {@code slot} ({@code RUN_TOOL}, {@code tool} its place in the list).
     */
    public record Act(IHostAddress host, IHostAddress monitor, int action, int tool, int slot)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Act> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "rescue_act"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Act> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    IHostAddress.STREAM_CODEC.encode(buf, p.monitor());
                    buf.writeVarInt(p.action());
                    buf.writeVarInt(p.tool());
                    buf.writeVarInt(p.slot());
                },
                buf -> new Act(IHostAddress.STREAM_CODEC.decode(buf), IHostAddress.STREAM_CODEC.decode(buf),
                        buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

        @Override
        public CustomPacketPayload.Type<Act> type() {
            return TYPE;
        }
    }

    /**
     * Server to client: the machine as the stick's session shows it.
     *
     * @param name     what the stick calls itself
     * @param memoryMb the machine's memory
     * @param inMemory whether the stick's system was copied into memory
     * @param found    the machine's disks and their partitions
     * @param said     what the last tool run did, empty before one
     */
    public record State(IHostAddress host, String name, int memoryMb, boolean inMemory,
                        List<RescueStick.Found> found, Text said) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<State> TYPE =
                new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "rescue_state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, State> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, p.host());
                    buf.writeUtf(TextBounds.clip(p.name(), MOST_TEXT), MOST_TEXT);
                    buf.writeVarInt(p.memoryMb());
                    buf.writeBoolean(p.inMemory());
                    final List<RescueStick.Found> disks = p.found().subList(0, Math.min(MOST_DISKS,
                            p.found().size()));
                    buf.writeVarInt(disks.size());
                    for (final RescueStick.Found disk : disks) {
                        DISK.encode(buf, disk);
                    }
                    TextCodecs.STREAM_CODEC.encode(buf, p.said());
                },
                buf -> {
                    final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
                    final String name = buf.readUtf(MOST_TEXT);
                    final int memoryMb = buf.readVarInt();
                    final boolean inMemory = buf.readBoolean();
                    final int count = Math.min(MOST_DISKS, buf.readVarInt());
                    final List<RescueStick.Found> disks = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        disks.add(DISK.decode(buf));
                    }
                    return new State(host, name, memoryMb, inMemory, disks, TextCodecs.STREAM_CODEC.decode(buf));
                });

        public State {
            found = List.copyOf(found);
        }

        @Override
        public CustomPacketPayload.Type<State> type() {
            return TYPE;
        }
    }
}
