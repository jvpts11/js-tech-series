/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.KubikiApp;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraNetwork;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import org.lwjgl.glfw.GLFW;

/**
 * Kubiki played through a monitor and left there, as a player does: the game goes on on the monitor's face once the
 * screen is left, and its tune with it; turned away from, the game waits and the tune stops; seen again, the game
 * goes on and so does the tune, from where the game had got to rather than from the top.
 */
public final class KubikiMusicClientTests {

    /** How long a step may take to show on the screen. */
    private static final int WAIT = 80;
    /** Longer than one asking keeps the music on, so a tune still playing after it is still being asked for. */
    private static final int PAST_AN_ASKING = 120;
    /** How long the game must have been played for its tune to be told from one started over. */
    private static final long PLAYED_ENOUGH_MS = 3_000L;
    /** How far apart where the machine has the tune and where the game is may be, in ticks. */
    private static final long SLACK_TICKS = 40L;
    private static final String LABEL = "Kubiki";

    private KubikiMusicClientTests() {
    }

    @ClientTest(timeoutTicks = 4000)
    public static void kubiki_playsOnTheMonitorsFaceAndComesBackWhereTheGameIs(final ClientTestContext ctx) {
        final EraKit kit = EraKit.STANDARD;
        final KubikiApp[] app = new KubikiApp[1];
        final long[] played = new long[1];
        // Installed before the player sits down, so the desktop opens with it on its Start menu.
        EraJourney.lay(ctx, kit)
                .thenServer(0, level -> computer(ctx, level).console().install("jsc:kubiki"));
        EraJourney.sit(ctx, kit);
        EraJourney.launch(ctx, kit, LABEL)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).windowFor(LABEL) != null, WAIT,
                        "the Kubiki window to open from Start")
                .then(EraJourney.SETTLE, () -> {
                    app[0] = app(ctx);
                    ctx.key(GLFW.GLFW_KEY_LEFT);
                })
                .thenWaitUntilServer(level -> computer(ctx, level).playsGameMusic(), WAIT,
                        "the tune to play while the game is played at the screen", level -> "not playing")
                // The screen left, the game goes on on the monitor's face in front of the player, and asks from there.
                .thenWaitUntil(EraJourney.away(ctx), WAIT, "the screen to be left")
                .thenServer(PAST_AN_ASKING, level -> {
                    if (!computer(ctx, level).playsGameMusic()) {
                        throw new ClientTestFailure("the tune stopped once the screen was left, though the game goes "
                                + "on on the monitor's face in sight; asking " + app[0].askingForMusic());
                    }
                })
                // Turned away from, the face is not drawn: the game waits where it is, and the tune stops.
                .thenTeleport(0, EraNetwork.AT_THE_DESK, Direction.EAST)
                .thenWaitUntilServer(level -> !computer(ctx, level).playsGameMusic(), PAST_AN_ASKING * 2,
                        "the tune to stop once the game is out of sight", level -> "still playing")
                .then(0, () -> {
                    played[0] = app[0].playedMs();
                    if (played[0] < PLAYED_ENOUGH_MS) {
                        throw new ClientTestFailure("the game was played only " + played[0] + " ms before it was "
                                + "left, too little to tell its tune from one started over");
                    }
                })
                // Seen again, the game goes on, and its tune with it from where the game is.
                .thenTeleport(0, EraNetwork.AT_THE_DESK, Direction.WEST)
                .thenWaitUntilServer(level -> computer(ctx, level).playsGameMusic(), WAIT,
                        "the tune to come back once the game is seen again", level -> "not playing")
                .thenServer(0, level -> {
                    final PersonalComputerBlockEntity pc = computer(ctx, level);
                    final long into = level.getGameTime() - pc.gameMusicBegan();
                    final long expected = app[0].playedMs() / 50L;
                    if (Math.abs(into - expected) > SLACK_TICKS) {
                        throw new ClientTestFailure("the tune came back " + into + " ticks in, where the game is "
                                + expected + " ticks in (played " + played[0] + " ms before it was left)");
                    }
                });
    }

    private static KubikiApp app(final ClientTestContext ctx) {
        final DesktopWindow window = ctx.screen(DesktopScreen.class).windowFor(LABEL);
        if (window == null || !(window.app() instanceof KubikiApp kubiki)) {
            throw new ClientTestFailure("no Kubiki window");
        }
        return kubiki;
    }

    private static PersonalComputerBlockEntity computer(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(EraNetwork.COMPUTER,
                PersonalComputerBlockEntity.class);
    }
}
