/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.vm.program.SettledOperation;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The machines whose programs wait on their network: for an Operation to settle ({@code Operations.OnSettled}), for
 * an entry of the network's event log ({@code Network.OnEvent}), or for a value sent on a channel they hear
 * ({@code Channel.Listen}), which arrives some ticks after it was sent, a tick for every hop on its way.
 *
 * <p>A machine is put here when a program of it starts waiting, or comes back from a save waiting, and is let go when
 * no program of it waits any more. What happens on a network goes to the machines here that are on that network now:
 * the network a machine is on is read when it happens, so a machine moved to another network hears that one. Nothing
 * is walked but the machines that wait, and only when something happens, which is not every tick.
 *
 * <p>A machine is known by the programs it runs and not by the block it is: a rack holds many servers and a computer
 * its virtual machines, each running programs of its own, and which of them the block's monitor shows says nothing
 * of which of them waits.
 */
public final class NetworkListening {

    /**
     * The programs of each machine that waits, with the block the machine is or stands in. One read from a save is
     * here before its block stands in a world, and hears nothing until it does.
     */
    private static final Map<MachinePrograms, BlockEntity> LISTENING = new LinkedHashMap<>();
    /** Values sent on channels on their way, each until the server's tick it arrives in. */
    private static final List<Post> POSTS = new ArrayList<>();

    private NetworkListening() {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> arrive(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> {
            LISTENING.clear();
            POSTS.clear();
        });
    }

    /** Told that one of {@code programs}, a machine's that is {@code block} or stands in it, waits on its network. */
    public static void wants(final BlockEntity block, final MachinePrograms programs) {
        if (block.getLevel() == null || block.getLevel() instanceof ServerLevel) {
            LISTENING.put(programs, block);
        }
    }

    /** Tells the programs waiting on {@code network} that one of its Operations settled. */
    public static void settled(final ServerLevel level, final NetworkUuid network, final OperationRecord record) {
        if (LISTENING.isEmpty() || network == null) {
            return;
        }
        final SettledOperation settled = new SettledOperation(record.hasId() ? ShortId.of(record.id().toString()) : "",
                OperationRecord.typeName(record.type()).toLowerCase(Locale.ROOT), record.name().getString(),
                record.moved(), record.requested(), OperationRecord.statusName(record.status()),
                record.priority().label().toLowerCase(Locale.ROOT),
                record.failureText().map(Component::getString).orElse(""), record.waitedTicks(), record.ranTicks(),
                record.settledAt(), record.by());
        each(network, null, programs -> programs.deliverSettled(settled));
    }

    /** Tells the programs waiting on {@code network} that an entry was written to its event log. */
    public static void logged(final ServerLevel level, final NetworkUuid network, final NetworkEvent event) {
        if (LISTENING.isEmpty() || network == null) {
            return;
        }
        final String said = event.message().english();
        final String grade = event.level().name().toLowerCase(Locale.ROOT);
        each(network, null, programs -> programs.deliverNetworkEvent(grade, event.machineName(), said,
                event.time()));
    }

    /**
     * Sends a value on {@code channel} from the machine that runs {@code from}: it reaches the programs hearing that
     * channel on {@code network} after {@code ticks} of the server, every machine but the one that sent it. A value on
     * its way when the server stops is lost, as a message on a line that goes down is.
     *
     * @param from  the programs of the machine it is sent from, or null when nothing tells which one that is
     * @param value the value as it travels, a run of letters
     */
    public static void send(final ServerLevel level, @Nullable final MachinePrograms from, final NetworkUuid network,
                            final String channel, final String sender, final String value, final int ticks) {
        POSTS.add(new Post(from, network, channel, sender, value,
                level.getServer().getTickCount() + Math.max(1, ticks)));
    }

    /* Hands each value sent on a channel that arrives this tick to the programs hearing it. */
    private static void arrive(final MinecraftServer server) {
        if (POSTS.isEmpty()) {
            return;
        }
        final int now = server.getTickCount();
        final List<Post> due = new ArrayList<>();
        POSTS.removeIf(post -> post.due() <= now && due.add(post));
        for (final Post post : due) {
            final long tick = server.overworld().getGameTime();
            each(post.network(), post.from(), programs -> programs.deliverChannel(post.channel(),
                    post.sender(), post.value(), tick));
        }
    }

    /*
     * Hands what happened to every waiting machine's programs on the network now but {@code skip}, letting go of those
     * whose block is gone and those that no longer wait. A block unloaded with its chunk is gone too: it runs nothing,
     * and its programs ask to be here again as they are read back.
     */
    private static void each(final NetworkUuid network, @Nullable final MachinePrograms skip,
                             final Consumer<MachinePrograms> deliver) {
        for (final Map.Entry<MachinePrograms, BlockEntity> one : new ArrayList<>(LISTENING.entrySet())) {
            final MachinePrograms programs = one.getKey();
            final BlockEntity block = one.getValue();
            if (block.isRemoved() || !programs.listensToNetwork()) {
                LISTENING.remove(programs);
                continue;
            }
            if (programs != skip && block.getLevel() instanceof ServerLevel && isOn(block, network)) {
                deliver.accept(programs);
            }
        }
    }

    /*
     * Whether {@code block} is on {@code network} now. A rack is on it with any of its servers, which all share its
     * cable: asked as itself it answers for the one its monitor shows, and for none where it can show none.
     */
    private static boolean isOn(final BlockEntity block, final NetworkUuid network) {
        if (block instanceof AbstractServerHostBlockEntity rack) {
            return rack.computerSlots().stream()
                    .anyMatch(row -> network.equals(rack.unitHost(row).networkUuid()));
        }
        return block instanceof IOsHost host && network.equals(host.networkUuid());
    }

    /** A value sent on a channel to the machines of a network, and the server's tick it arrives in. */
    private record Post(@Nullable MachinePrograms from, NetworkUuid network, String channel, String sender,
                        String value, int due) {
    }
}
