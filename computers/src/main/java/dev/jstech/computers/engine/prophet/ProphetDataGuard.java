/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

/**
 * Data Guard (computers/docs/design/databases.md): the Mainframe standing by in failover on the network is kept up to
 * date with everything the engine knows, its states, catalogues, queues and saved objects, once a second; when it
 * takes over, as the failover Mainframe does, it holds the network to the same states. A switchover changes the two
 * over on purpose once the Operations in flight have settled; a failover does it at once, what was in flight lost.
 */
final class ProphetDataGuard {

    /** How often the standby is brought up to date, in ticks. */
    static final long APPLY_TICKS = 20L;
    private static final List<String> COLUMNS = List.of("role", "mainframe", "engine", "applied", "switchover");
    private static final long TICKS_PER_SECOND = 20L;

    private ProphetDataGuard() {
    }

    /**
     * Brings the standby up to date once a second; whether it did. The network is walked for a standby only then, so
     * a network with none pays nothing on the other ticks.
     */
    static boolean applyDue(final ProphetContext ctx, final long now) {
        if (now % APPLY_TICKS != 0L) {
            return false;
        }
        final MainframeBlockEntity standby = standby(ctx);
        if (standby == null) {
            return false;
        }
        apply(ctx, standby, now);
        return true;
    }

    static IqlEngine.Outcome run(final ProphetContext ctx, final IProphetCommand.DataGuard command) {
        return switch (command.kind()) {
            case SHOW -> show(ctx);
            case VALIDATE -> validate(ctx);
            case SWITCHOVER, FAILOVER -> change(ctx, command.kind() == IProphetCommand.DataGuard.Kind.FAILOVER);
        };
    }

    private static IqlEngine.Outcome change(final ProphetContext ctx, final boolean failover) {
        final List<MainframeBlockEntity> standbys = ctx.core().standbys();
        if (standbys.isEmpty()) {
            return ProphetContext.fail(ProphetDbTexts.NO_STANDBY.text());
        }
        final MainframeBlockEntity standby = standby(ctx);
        if (standby == null) {
            return ProphetContext.fail(ProphetDbTexts.STANDBY_NO_ENGINE.with(nameOf(standbys.getFirst())));
        }
        final int inFlight = ctx.core().liveOperations().size();
        if (!failover && inFlight > 0) {
            return ProphetContext.fail(ProphetDbTexts.SWITCH_BUSY.with(inFlight));
        }
        final long now = ctx.level().getGameTime();
        ctx.estate().switchedOver(now);
        ctx.save();
        apply(ctx, standby, now);
        ctx.core().switchWith(standby);
        return ProphetContext.ok(failover ? ProphetDbTexts.FAILED_OVER.with(nameOf(standby), inFlight)
                : ProphetDbTexts.SWITCHED.with(nameOf(standby), nameOf(ctx.core())));
    }

    private static IqlEngine.Outcome validate(final ProphetContext ctx) {
        final List<MainframeBlockEntity> standbys = ctx.core().standbys();
        if (standbys.isEmpty()) {
            return ProphetContext.fail(ProphetDbTexts.NO_STANDBY.text());
        }
        final MainframeBlockEntity standby = standby(ctx);
        if (standby == null) {
            return ProphetContext.fail(ProphetDbTexts.STANDBY_NO_ENGINE.with(nameOf(standbys.getFirst())));
        }
        final long applied = ctx.estate().applied();
        if (applied < 0) {
            return ProphetContext.fail(ProphetDbTexts.VALID_STALE.with(nameOf(standby)));
        }
        return ProphetContext.ok(ProphetDbTexts.VALID.with(nameOf(standby), versionOf(standby),
                (ctx.level().getGameTime() - applied) / TICKS_PER_SECOND));
    }

    private static IqlEngine.Outcome show(final ProphetContext ctx) {
        final List<List<Text>> rows = new ArrayList<>();
        final long applied = ctx.estate().applied();
        final long switched = ctx.estate().switchedOver();
        final long now = ctx.level().getGameTime();
        rows.add(List.of(ProphetDbTexts.ROLE_PRIMARY.text(), Text.literal(nameOf(ctx.core())),
                Text.literal(versionOf(ctx.core())), Text.EMPTY, switched < 0 ? ProphetDbTexts.NEVER.text()
                        : ProphetDbTexts.SECONDS.with((now - switched) / TICKS_PER_SECOND)));
        for (final MainframeBlockEntity standby : ctx.core().standbys()) {
            rows.add(List.of(ProphetDbTexts.ROLE_STANDBY.text(), Text.literal(nameOf(standby)),
                    Text.literal(versionOf(standby)), applied < 0 ? ProphetDbTexts.NEVER.text()
                            : ProphetDbTexts.SECONDS.with((now - applied) / TICKS_PER_SECOND), Text.EMPTY));
        }
        final boolean synced = applied >= 0 && now - applied <= 2 * APPLY_TICKS && standby(ctx) != null;
        return new IqlEngine.Outcome(true, ProphetDbTexts.DG_SHOWN.with((synced ? ProphetDbTexts.SYNCHRONIZED
                : ProphetDbTexts.NOT_SYNCHRONIZED).text(), ProphetDbTexts.PROTECTION.text()), List.of(),
                new IqlTable(COLUMNS, rows));
    }

    /*
     * Copies what the engine knows here onto {@code standby}: its save under the engine, and the Mainframe's views,
     * procedures and jobs, as the standby takes over with them.
     */
    private static void apply(final ProphetContext ctx, final MainframeBlockEntity standby, final long now) {
        // The engine's save is written on every change already, so what is copied is current without writing it again.
        ctx.estate().applied(now);
        final CompoundTag there = standby.engineData(Programs.PROPHET_DATABASE);
        for (final String old : List.copyOf(there.getAllKeys())) {
            there.remove(old);
        }
        there.merge(ctx.core().engineData(Programs.PROPHET_DATABASE).copy());
        standby.iqlCatalog().clear();
        for (final IqlSavedObject object : ctx.core().iqlCatalog().all()) {
            standby.iqlCatalog().put(object);
        }
        standby.markEngineDataChanged();
        ctx.engine().forget(standby);
    }

    /* The first standby on the network with the engine installed, or null. */
    @Nullable
    private static MainframeBlockEntity standby(final ProphetContext ctx) {
        for (final MainframeBlockEntity standby : ctx.core().standbys()) {
            if (standby.installedEngines().containsKey(Programs.PROPHET_DATABASE)) {
                return standby;
            }
        }
        return null;
    }

    private static String nameOf(final MainframeBlockEntity mainframe) {
        return mainframe.nodeUuid() == null ? mainframe.customName()
                : NetworkEvents.machineName(mainframe.customName(), HostScope.MAINFRAME, mainframe.nodeUuid());
    }

    private static String versionOf(final MainframeBlockEntity mainframe) {
        return mainframe.installedEngines().getOrDefault(Programs.PROPHET_DATABASE, "");
    }
}
