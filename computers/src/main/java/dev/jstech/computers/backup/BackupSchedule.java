/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.backup;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.program.IqlJobAgent;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * A timed backup is an Automation Engine job: the service keeps the job and the Engine keeps the time, firing
 * {@code BACKUP <job>} at its hour, so the network has one place that runs things on time and the player sees the
 * backup among its other jobs (computers/docs/design/programs.md).
 */
public final class BackupSchedule {

    private static final Codec<Change> CHANGE = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("job").forGetter(Change::job),
            Codec.STRING.optionalFieldOf("when", "").forGetter(Change::when)
    ).apply(i, Change::new));
    /**
     * What each network's Automation Engine is still to be told: the changes made to its timed backups while its
     * Mainframe was out of reach, which it takes as soon as it is loaded.
     */
    public static final ServerState<Map<NetworkUuid, List<Change>>> OWED = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "backup_schedules"),
                    Codec.unboundedMap(UUIDUtil.STRING_CODEC.xmap(NetworkUuid::new, NetworkUuid::value),
                            CHANGE.listOf()), Map.<NetworkUuid, List<Change>>of())
            .fileName("jsc_backup_schedules")
            .server();
    /* How often, in ticks, the Mainframes that are owed a change are looked for. */
    private static final int LOOK_EVERY = 100;

    private BackupSchedule() {
    }

    /**
     * A change an Automation Engine job is to take.
     *
     * @param job  the backup job it runs
     * @param when when it runs it, as the Engine job's WHEN; empty for a job that goes
     */
    public record Change(String job, String when) {
    }

    /** Hears the server's ticks, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> {
            if (event.getServer().getTickCount() % LOOK_EVERY == 0) {
                settleOwed(event.getServer());
            }
        });
    }

    /** Tells every Mainframe loaded now that is owed changes to its timed backups what they are. */
    public static void settleOwed(final MinecraftServer server) {
        for (final NetworkUuid network : List.copyOf(OWED.get(server).keySet())) {
            final MainframeBlockEntity mainframe = DataWires.mainframeOf(server.overworld(), network);
            if (mainframe != null) {
                settle(server, network, mainframe);
            }
        }
    }

    /** Lets go of what the Engine of {@code network}, which is gone, was still to be told. */
    public static void forget(final MinecraftServer server, final NetworkUuid network) {
        if (OWED.get(server).containsKey(network)) {
            OWED.update(server, all -> {
                final Map<NetworkUuid, List<Change>> out = new LinkedHashMap<>(all);
                out.remove(network);
                return Map.copyOf(out);
            });
        }
    }

    /** The name of the Automation Engine job that runs {@code job} on time. */
    public static String engineJob(final String job) {
        return "backup_" + job;
    }

    /** The WHEN of that Engine job: the hour of the world's clock, and the day of the week for a weekly one. */
    public static String trigger(final BackupJob.Schedule when) {
        final String clock = String.format(Locale.ROOT, "%s = '%02d:00'", IqlJobAgent.CLOCK, when.hour());
        return when.kind() == BackupJob.Schedule.Kind.WEEKLY
                ? clock + " AND " + IqlJobAgent.WEEKDAY + " = '" + IqlJobAgent.WEEKDAYS[when.weekday()] + "'"
                : clock;
    }

    /**
     * Brings the network's Automation Engine jobs in line with a backup job that changed from {@code before} to
     * {@code after}, either null for one made or deleted: the old one's Engine job goes, and a timed new one gets its
     * own. A Mainframe out of reach now is told once it is loaded. Answers whether an Automation Engine runs to fire
     * it, so the console can say when none does.
     */
    public static boolean sync(final ServerLevel level, @Nullable final NetworkUuid network,
                               @Nullable final BackupJob before, @Nullable final BackupJob after) {
        if (network == null) {
            return false;
        }
        final List<Change> changes = new ArrayList<>();
        if (before != null && before.when().timed()) {
            changes.add(new Change(before.name(), ""));
        }
        if (after != null && after.when().timed()) {
            changes.add(new Change(after.name(), trigger(after.when())));
        }
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        if (mainframe == null) {
            owe(level.getServer(), network, changes);
            return false;
        }
        // What it was still owed first, which these may change again.
        settle(level.getServer(), network, mainframe);
        apply(mainframe, changes);
        return mainframe.isAutomationEngineActive();
    }

    /** Whether an Automation Engine runs on {@code network} to fire its timed backups. */
    public static boolean engineRuns(final ServerLevel level, @Nullable final NetworkUuid network) {
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        return mainframe != null && mainframe.isAutomationEngineActive();
    }

    /* Tells {@code mainframe} the changes {@code network}'s Engine was owed, which are owed no more. */
    private static void settle(final MinecraftServer server, final NetworkUuid network,
                               final MainframeBlockEntity mainframe) {
        final List<Change> owed = OWED.get(server).getOrDefault(network, List.of());
        if (!owed.isEmpty()) {
            forget(server, network);
            apply(mainframe, owed);
        }
    }

    /* Keeps {@code changes} for {@code network}'s Mainframe, the last word on each job alone. */
    private static void owe(final MinecraftServer server, final NetworkUuid network, final List<Change> changes) {
        if (changes.isEmpty()) {
            return;
        }
        OWED.update(server, all -> {
            final List<Change> owed = new ArrayList<>(all.getOrDefault(network, List.of()));
            for (final Change change : changes) {
                owed.removeIf(earlier -> earlier.job().equalsIgnoreCase(change.job()));
                owed.add(change);
            }
            final Map<NetworkUuid, List<Change>> out = new LinkedHashMap<>(all);
            out.put(network, List.copyOf(owed));
            return Map.copyOf(out);
        });
    }

    /* Takes each change's Engine job off {@code mainframe}, and puts the one that takes its place, if any. */
    private static void apply(final MainframeBlockEntity mainframe, final List<Change> changes) {
        for (final Change change : changes) {
            final String job = engineJob(change.job());
            mainframe.deleteJob(job);
            if (!change.when().isEmpty()) {
                mainframe.iqlCatalog().put(new IqlSavedObject(IqlDefinition.ObjectType.JOB, job,
                        "BACKUP " + change.job(), IqlDefinition.TriggerKind.WHEN, change.when()));
                mainframe.restartJob(job);
            }
        }
        mainframe.markIqlCatalogChanged();
    }
}
