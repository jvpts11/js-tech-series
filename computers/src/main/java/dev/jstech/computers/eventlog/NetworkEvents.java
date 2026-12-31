/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.eventlog;

import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.portable.AlertKind;
import dev.jstech.computers.machine.NetworkListening;
import dev.jstech.computers.portable.PortableAlerts;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.text.TextLists;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What writes into a network's event log, and the words it writes: a machine switched on or off, a conflict over the
 * network starting and ending. Each is written where the change itself happens, never found by looking for it.
 */
@TextHolder
public final class NetworkEvents {

    public static final TextKey TURNED_ON = TextKey.of("jsc.event_log.turned_on", "Turned on");
    public static final TextKey TURNED_OFF = TextKey.of("jsc.event_log.turned_off", "Turned off");
    public static final TextKey POWER_LOST = TextKey.of("jsc.event_log.power_lost", "Power lost: no energy reached it");
    public static final TextKey UNSTABLE_POWER = TextKey.of("jsc.event_log.unstable_power",
            "Power lost: the line gave less than it draws (unstable power)");
    public static final TextKey CXL_MEMORY_LOST = TextKey.of("jsc.event_log.cxl_memory_lost",
            "A CXL pool went down: %s of its pooled memory is gone, and what no longer fits was closed");
    public static final TextKey STORAGE_DARK = TextKey.of("jsc.event_log.storage_dark",
            "Its storage left the network with it: orders needing what it held wait until it is back");
    public static final TextKey THERMAL_TRIP = TextKey.of("jsc.event_log.thermal_trip",
            "Thermal trip at %s °C: shut down until it cools below %s °C");
    public static final TextKey ITEMS_LOST = TextKey.of("jsc.event_log.items_lost",
            "Lost in transit when it went dark: %s");
    public static final TextKey PUT_BACK = TextKey.of("jsc.event_log.put_back",
            "%s items on their way when the world closed are in storage now");
    // The Mirror a Mainframe ran by itself, before mirrors were servers of their own.
    public static final TextKey MIRROR_MOVED = TextKey.of("jsc.event_log.mirror_moved",
            "%s packages players had published on the old Mirror are on a Mirror Server now");
    public static final TextKey MIRROR_WAITS = TextKey.of("jsc.event_log.mirror_waits",
            "%s packages players published wait here for a Mirror Server: install one on a computer of the network");
    public static final TextKey CONFLICT = TextKey.of("jsc.event_log.conflict",
            "Network conflict: a second Mainframe on the network, near %s");
    public static final TextKey CONFLICT_RESOLVED = TextKey.of("jsc.event_log.conflict_resolved",
            "Network conflict resolved");
    public static final TextKey ITEMS_LOST_CONFLICT = TextKey.of("jsc.event_log.items_lost_conflict",
            "Lost in transit in the network conflict: %s");
    public static final TextKey ITEMS_LOST_SPLIT = TextKey.of("jsc.event_log.items_lost_split",
            "Lost in transit when the network split: %s");
    public static final TextKey STORAGE_CORRUPTED = TextKey.of("jsc.event_log.storage_corrupted",
            "The network conflict corrupted the storage of %s machines: the Defrag can try to give it back");
    public static final TextKey DISKS_CORRUPTED = TextKey.of("jsc.event_log.disks_corrupted",
            "The thermal trip corrupted %s of its disks: the Defrag can try to give it back");
    public static final TextKey DEFRAG_DONE = TextKey.of("jsc.event_log.defrag_done",
            "Defrag of %s: %s corrupted, %s recovered, %s lost; bad sectors %s, now %s");
    // A Subframe taking a fallen orchestrator's place: who stopped, who took over, the engine, what was lost.
    public static final TextKey STOPPED_ANSWERING = TextKey.of("jsc.event_log.stopped_answering",
            "Stopped answering (%s ticks)");
    public static final TextKey TOOK_OVER = TextKey.of("jsc.event_log.took_over", "Took the network over");
    public static final TextKey BACK_AS_SUBFRAME = TextKey.of("jsc.event_log.back_as_subframe",
            "Back, its place taken: goes on as a Subframe");
    /** A Subframe that ran the network while its Mainframe was gone gives it to the one that is here. */
    public static final TextKey HANDED_BACK = TextKey.of("jsc.event_log.handed_back",
            "Gave the network back to its Mainframe and lends again");
    public static final TextKey ENGINE_STAYS = TextKey.of("jsc.event_log.engine_stays", "Engine stays %s");
    public static final TextKey ENGINE_NOW = TextKey.of("jsc.event_log.engine_now", "Engine is now %s");
    public static final TextKey NO_ENGINE = TextKey.of("jsc.event_log.no_engine", "The network has no engine now");
    public static final CountText OPERATIONS_DISCARDED = new CountText(
            TextKey.of("jsc.event_log.operations_discarded.one", "%s of its Operations was DISCARDED"),
            TextKey.of("jsc.event_log.operations_discarded", "%s of its Operations were DISCARDED"));
    public static final TextKey NO_OPERATION_LOST = TextKey.of("jsc.event_log.no_operation_lost",
            "None of its Operations was lost");
    public static final TextKey ON_UPS = TextKey.of("jsc.event_log.on_ups",
            "On its UPS's battery: the power went");
    public static final TextKey ANCHOR_SHORT = TextKey.of("jsc.event_log.anchor_short",
            "The Network Anchor Card keeps %s of its %s chunks loaded: the owner's quota or the server's is full");
    public static final TextKey FABRIC_SHARED = TextKey.of("jsc.event_log.fabric_shared",
            "Another HBW Interface on the same racks runs their nodes: this one adds nothing");
    /** What the machine column shows for something of the whole network. */
    public static final TextKey WHOLE_NETWORK = TextKey.of("jsc.event_log.network", "network");
    /* One kind lost: so many of an item, so many millibuckets of a fluid or a chemical; and the kinds not named. */
    private static final TextKey LOST_ITEMS = TextKey.of("jsc.event_log.lost_items", "%s %s");
    private static final TextKey LOST_DATA = TextKey.of("jsc.event_log.lost_data", "%s mB of %s");
    private static final TextKey LOST_AND_MORE = TextKey.of("jsc.event_log.lost_and_more", "%s and %s more");

    /** The longest machine name a log keeps. */
    public static final int MOST_NAME = 48;
    /* The kinds a loss names, the largest first; the rest are counted. */
    private static final int LOST_NAMED = 3;

    private NetworkEvents() {
    }

    /**
     * Writes into {@code network}'s log that {@code message} happened to {@code machine}, called {@code machineName},
     * or to the whole network when {@code machine} is null; nothing for a machine on no network.
     */
    public static void record(final ServerLevel level, @Nullable final NetworkUuid network, final EventLevel what,
                              @Nullable final NodeUuid machine, final String machineName, final Text message) {
        if (network == null) {
            return;
        }
        final NetworkEvent event = new NetworkEvent(level.getGameTime(), level.getDayTime(), what, machine,
                machine == null ? "" : TextBounds.clip(machineName, MOST_NAME), message);
        NetworkEventLog.of(level).add(network, event);
        // A program that waits on the network's log hears each entry as it is written (Network.OnEvent).
        NetworkListening.logged(level, network, event);
    }

    /**
     * Writes into {@code network}'s log, as {@link #record} does, something its players' portables are told of too
     * when they take alerts of {@code kind} (computers/docs/design/wireless.md).
     */
    public static void alert(final ServerLevel level, @Nullable final NetworkUuid network, final EventLevel what,
                             final AlertKind kind, @Nullable final NodeUuid machine, final String machineName,
                             final Text message) {
        record(level, network, what, machine, machineName, message);
        PortableAlerts.fromLog(level, network, kind, machine == null ? "" : TextBounds.clip(machineName, MOST_NAME),
                message);
    }

    /** Writes that a machine was switched on or off. */
    public static void switched(final ServerLevel level, @Nullable final NetworkUuid network,
                                @Nullable final NodeUuid machine, final String machineName, final boolean on) {
        if (machine != null) {
            record(level, network, EventLevel.INFO, machine, machineName, (on ? TURNED_ON : TURNED_OFF).text());
        }
    }

    /**
     * Writes what a machine's Operations were carrying when it went dark suddenly, {@code lost} by kind: how much of
     * the largest few, and how many kinds more.
     */
    public static void itemsLost(final ServerLevel level, @Nullable final NetworkUuid network,
                                 @Nullable final NodeUuid machine, final String machineName,
                                 final Map<StorageKey, Long> lost) {
        itemsLost(level, network, machine, machineName, lost, ITEMS_LOST);
    }

    /** The same, in the words of how they were lost: {@code wording} takes the list of what. */
    public static void itemsLost(final ServerLevel level, @Nullable final NetworkUuid network,
                                 @Nullable final NodeUuid machine, final String machineName,
                                 final Map<StorageKey, Long> lost, final TextKey wording) {
        if (machine == null || lost.isEmpty()) {
            return;
        }
        final List<Map.Entry<StorageKey, Long>> kinds = new ArrayList<>(lost.entrySet());
        kinds.sort(Map.Entry.<StorageKey, Long>comparingByValue().reversed());
        final List<Text> named = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> kind : kinds.subList(0, Math.min(LOST_NAMED, kinds.size()))) {
            final String amount = String.format(Locale.ROOT, "%,d", kind.getValue());
            final String name = kind.getKey().displayName().getString();
            named.add((kind.getKey().isItem() ? LOST_ITEMS : LOST_DATA).with(amount, name));
        }
        final Text list = TextLists.join(", ", named);
        final int more = kinds.size() - named.size();
        record(level, network, EventLevel.ERROR, machine, machineName,
                wording.with(more > 0 ? LOST_AND_MORE.with(list, more) : list));
    }

    /**
     * What the log calls a machine: the name a player gave it, else the hostname it is born with ({@code srv-3fa2c1}),
     * as every other list of the network does.
     */
    public static String machineName(final String customName, final HostScope machine, final NodeUuid node) {
        return customName.isEmpty() ? Hostnames.auto(machine.id(), node.value()) : customName;
    }

    /**
     * A machine's id, which tells it apart from machines of the same name: its kind's short mark and its short id
     * ({@code CC-4a91e2}).
     */
    public static String machineId(final HostScope machine, final NodeUuid node) {
        final String mark;
        if (machine == HostScope.MAINFRAME) {
            mark = "MF";
        } else if (machine == HostScope.SERVER) {
            mark = "SRV";
        } else if (machine == HostScope.CRAFTING_COMPUTER) {
            mark = "CC";
        } else if (machine == HostScope.CLUSTER_MANAGEMENT_COMPUTER) {
            mark = "CMC";
        } else if (machine == HostScope.WAN_GATEWAY_COMPUTER) {
            mark = "WAN";
        } else {
            mark = "PC";
        }
        return mark + "-" + ShortId.of(node.asString());
    }
}
