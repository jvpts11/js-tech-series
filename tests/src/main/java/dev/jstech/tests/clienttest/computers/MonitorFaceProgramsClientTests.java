/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.network.payload.ClientPayloads;
import dev.jstech.core.text.GameText;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraNetwork;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentSkipListMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/**
 * The programs a computer has open, seen on its monitor from where a player stands in the room: each goes on showing
 * its machine there, and asks it only what a glass in sight may be asked, so the server refuses none of it.
 */
public final class MonitorFaceProgramsClientTests {

    /* How many programs are opened at a time, and the times it takes to go through every one of them. */
    private static final int AT_ONCE = 8;
    private static final int ROUNDS = 18;
    /* Longer than a window on a face waits between two questions. */
    private static final int WATCHED = 130;
    /* In the room, in front of the monitor and out of its reach. */
    private static final BlockPos IN_THE_ROOM = new BlockPos(16, 2, 2);

    private MonitorFaceProgramsClientTests() {
    }

    @ClientTest(timeoutTicks = 9000)
    public static void face_asksNothingItIsRefused(final ClientTestContext ctx) {
        final List<String> programs = new ArrayList<>();
        final Map<String, String> refused = new ConcurrentSkipListMap<>();
        EraJourney.lay(ctx, EraKit.ADVANCED)
                .thenServer(EraJourney.SETTLE, level -> {
                    if (level.getBlockEntity(ctx.abs(EraNetwork.COMPUTER)) instanceof PersonalComputerBlockEntity pc) {
                        OsRegistry.programs().forEach(program -> pc.console().install(program.id().toString()));
                    }
                });
        EraJourney.sit(ctx, EraKit.ADVANCED)
                .then(EraJourney.SETTLE, () -> {
                    final List<String> shown = ctx.screen(DesktopScreen.class).launcherLabels();
                    for (final ProgramSpec program : OsRegistry.programs()) {
                        if (shown.contains(GameText.resolve(program.name()))) {
                            programs.add(program.id().toString());
                        }
                    }
                });
        for (int round = 0; round < ROUNDS; round++) {
            final int from = round * AT_ONCE;
            ctx.then(EraJourney.SETTLE, () -> {
                        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
                        for (final String label : List.copyOf(desktop.openWindowLabels())) {
                            final DesktopWindow window = desktop.windowFor(label);
                            if (window != null) {
                                ActiveDesktop.closeWindowFor(window.app());
                            }
                        }
                    })
                    .then(EraJourney.SETTLE, () -> slice(programs, from).forEach(DesktopScreen::requestOpen))
                    // Watched from before the face takes the windows over, since each asks for what it shows as it is
                    // made there.
                    .then(EraJourney.SETTLE * 4, () -> {
                        ClientPayloads.watchRefusals(type -> refused.merge(type.id().toString(),
                                String.join(" ", slice(programs, from)), (was, now) -> was));
                        ctx.screen(DesktopScreen.class).leave();
                    })
                    .thenAwaitNoScreen(EraJourney.SCREEN_WAIT)
                    .thenTeleport(EraJourney.SETTLE, IN_THE_ROOM, Direction.WEST)
                    .thenScreenshot(WATCHED, "face-programs-" + round)
                    .then(0, () -> ClientPayloads.watchRefusals(null))
                    .thenTeleport(EraJourney.SETTLE, EraNetwork.AT_THE_DESK, Direction.WEST)
                    .thenRightClick(EraJourney.SETTLE, EraNetwork.MONITOR)
                    .thenAwaitScreen(DesktopScreen.class, EraJourney.BOOT_WAIT);
        }
        ctx.then(0, () -> {
            ctx.assertTrue(programs.size() > AT_ONCE, "the computer has its programs: " + programs);
            ctx.assertTrue(programs.size() <= AT_ONCE * ROUNDS, "every program had its turn: " + programs.size());
            ctx.assertTrue(refused.isEmpty(), "a window on a face was refused " + new TreeSet<>(refused.keySet())
                    + ", with these open: " + refused);
        });
    }

    private static List<String> slice(final List<String> programs, final int from) {
        return from >= programs.size() ? List.of()
                : List.copyOf(programs.subList(from, Math.min(programs.size(), from + AT_ONCE)));
    }
}
