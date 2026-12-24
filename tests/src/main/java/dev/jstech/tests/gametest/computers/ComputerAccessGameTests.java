/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.core.network.payload.IPayloadGate;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A payload that acts on a computer is taken only from a player the server put in front of that computer:
 * through its desktop, through a plain screen the server opened on its monitor, or from a desktop that has
 * just closed. A position the client names is never enough on its own.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ComputerAccessGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos AT_MONITOR = new BlockPos(8, 2, 2);
    private static final BlockPos FAR_AWAY = new BlockPos(6, 2, 20);
    /* Past the reach a machine's face in the world is seen from. */
    private static final BlockPos OUT_OF_SIGHT = new BlockPos(6, 2, 2 + (int) ComputerAccess.FACE_REACH + 10);

    /** Longer than a closed desktop's last word is still taken. */
    private static final int AFTER_CLOSING = 45;

    private ComputerAccessGameTests() {
    }

    private record Desk(IHostAddress computer, IHostAddress monitor, ServerPlayer player) {

        /** Another machine's address, as a modified client could put in any payload. */
        IHostAddress elsewhere() {
            return IHostAddress.of(computer.blockPos().north(3));
        }

        /** The monitor beside this one, which shows nothing of this machine. */
        IHostAddress otherMonitor() {
            return IHostAddress.of(monitor.blockPos().north());
        }
    }

    /** A payload that names both the machine and the monitor it means. */
    private record Shown(IHostAddress host, IHostAddress monitor) {
    }

    @GameTest(template = ARENA)
    public static void machine_admitsOnlyADesktopOfThatMachineWithinReach(final GameTestHelper helper) {
        final Desk desk = desk(helper);
        final IPayloadGate<IHostAddress> gate = ComputerAccess.machine(address -> address);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(linked(helper, desk), "the monitor links to the computer"))
                .thenExecute(() -> {
                    final ServerPlayer player = desk.player();
                    helper.assertFalse(gate.admits(player, desk.computer()), "no screen open: refused");
                    player.containerMenu = desktopOf(desk);
                    helper.assertTrue(gate.admits(player, desk.computer()), "the desktop of that machine: admitted");
                    helper.assertFalse(gate.admits(player, desk.elsewhere()), "a payload naming another machine: refused");
                    standAt(helper, player, FAR_AWAY);
                    helper.assertFalse(gate.admits(player, desk.computer()), "walked away from the monitor: refused");
                    player.containerMenu = player.inventoryMenu;
                })
                .thenSucceed();
    }

    /**
     * The sessions a monitor shows that are not a system are menus, so having one open on that machine is
     * what the gate asks. It used to be a note the server kept per player, which is the thing that could
     * fall out of step with what the player actually had on screen.
     */
    @GameTest(template = ARENA)
    public static void screen_admitsOnlyThePlayerHoldingThatMachinesSession(final GameTestHelper helper) {
        final Desk desk = desk(helper);
        final IPayloadGate<IHostAddress> gate = ComputerAccess.screen(address -> address,
                MonitorSessionMenu.Phase.FIRMWARE);
        final IPayloadGate<IHostAddress> selfTestOnly = ComputerAccess.screen(address -> address,
                MonitorSessionMenu.Phase.POST);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(linked(helper, desk), "the monitor links to the computer"))
                .thenExecute(() -> {
                    final ServerPlayer player = desk.player();
                    helper.assertFalse(gate.admits(player, desk.computer()), "holding no session: refused");
                    player.containerMenu = sessionOf(desk, desk.computer());
                    helper.assertTrue(gate.admits(player, desk.computer()),
                            "the machine's own session: admitted");
                    helper.assertFalse(selfTestOnly.admits(player, desk.computer()),
                            "the machine's session in a phase that does not send this payload: refused");
                    helper.assertFalse(gate.admits(player, desk.elsewhere()),
                            "a payload naming another machine: refused");
                    player.containerMenu = sessionOf(desk, desk.elsewhere());
                    helper.assertFalse(gate.admits(player, desk.computer()),
                            "a session on another machine: refused");
                    player.containerMenu = desktopOf(desk);
                    helper.assertFalse(gate.admits(player, desk.computer()),
                            "a menu that is not one of those sessions: refused");
                })
                .thenSucceed();
    }

    /**
     * And the session closes itself when the player leaves the glass, which is what used to be asked of the
     * note: reach belongs to the menu, so walking away ends it wherever the session came from.
     */
    @GameTest(template = ARENA)
    public static void session_staysOpenOnlyWhileThePlayerIsAtTheMonitor(final GameTestHelper helper) {
        final Desk desk = desk(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(linked(helper, desk), "the monitor links to the computer"))
                .thenExecute(() -> {
                    final ServerPlayer player = desk.player();
                    final MonitorSessionMenu session = sessionOf(desk, desk.computer());
                    helper.assertTrue(session.stillValid(player), "at the monitor: the session holds");
                    standAt(helper, player, FAR_AWAY);
                    helper.assertFalse(session.stillValid(player), "walked away: the session closes");
                    standAt(helper, player, AT_MONITOR);
                    helper.assertTrue(session.stillValid(player), "back at the monitor: it holds again");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void closingDesktop_admitsItsLastLayoutForAMomentOnly(final GameTestHelper helper) {
        final Desk desk = desk(helper);
        final IPayloadGate<IHostAddress> machine = ComputerAccess.machine(address -> address);
        final IPayloadGate<IHostAddress> gate = ComputerAccess.machineOrClosingDesktop(address -> address);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(linked(helper, desk), "the monitor links to the computer"))
                .thenExecute(() -> {
                    final ServerPlayer player = desk.player();
                    player.containerMenu = desktopOf(desk);
                    player.closeContainer();
                    helper.assertFalse(machine.admits(player, desk.computer()), "the desktop is closed");
                    helper.assertTrue(gate.admits(player, desk.computer()), "its last layout, right after closing: admitted");
                    helper.assertFalse(gate.admits(player, desk.elsewhere()), "for another machine: refused");
                })
                .thenExecuteAfter(AFTER_CLOSING, () -> helper.assertFalse(gate.admits(desk.player(), desk.computer()),
                        "long after closing: refused"))
                .thenSucceed();
    }

    /** What only reads a machine is taken from a player in sight of its picture on a lit screen, or at its desk. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void machineOrFace_admitsADesktopOrAPlayerInSightOfTheMachine(final GameTestHelper helper) {
        final Desk desk = desk(helper);
        final IPayloadGate<IHostAddress> gate = ComputerAccess.machineOrFace(address -> address);
        helper.startSequence()
                .thenExecute(() -> helper.assertFalse(gate.admits(desk.player(), desk.computer()),
                        "in sight of the machine with no screen lit yet: refused"))
                .thenWaitUntil(() -> helper.assertTrue(linked(helper, desk) && lit(helper, desk),
                        "the monitor links to the computer and lights"))
                .thenExecute(() -> {
                    final ServerPlayer player = desk.player();
                    helper.assertTrue(gate.admits(player, desk.computer()), "in sight, with no screen: admitted");
                    standAt(helper, player, OUT_OF_SIGHT);
                    helper.assertFalse(gate.admits(player, desk.computer()), "out of sight: refused");
                    standAt(helper, player, AT_MONITOR);
                    player.containerMenu = desktopOf(desk);
                    helper.assertTrue(gate.admits(player, desk.computer()), "at its desktop: admitted");
                    player.containerMenu = player.inventoryMenu;
                })
                .thenSucceed();
    }

    /** A payload naming the monitor it acts on is taken only from that machine's screen shown on that monitor. */
    @GameTest(template = ARENA)
    public static void machineAt_admitsOnlyTheMachineShownOnTheMonitorItNames(final GameTestHelper helper) {
        final Desk desk = desk(helper);
        final IPayloadGate<Shown> gate = ComputerAccess.machineAt(Shown::host, Shown::monitor);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(linked(helper, desk), "the monitor links to the computer"))
                .thenExecute(() -> {
                    final ServerPlayer player = desk.player();
                    final Shown there = new Shown(desk.computer(), desk.monitor());
                    helper.assertFalse(gate.admits(player, there), "no screen open: refused");
                    player.containerMenu = desktopOf(desk);
                    helper.assertTrue(gate.admits(player, there), "its machine on its monitor: admitted");
                    helper.assertFalse(gate.admits(player, new Shown(desk.computer(), desk.otherMonitor())),
                            "naming another monitor: refused");
                    helper.assertFalse(gate.admits(player, new Shown(desk.elsewhere(), desk.monitor())),
                            "naming another machine: refused");
                    player.containerMenu = player.inventoryMenu;
                })
                .thenSucceed();
    }

    /** The power buttons beside the glass are taken from any screen of that machine, whatever its phase. */
    @GameTest(template = ARENA)
    public static void machineOrSession_admitsAnyScreenOfThatMachineWhileAtIt(final GameTestHelper helper) {
        final Desk desk = desk(helper);
        final IPayloadGate<IHostAddress> gate = ComputerAccess.machineOrSession(address -> address);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(linked(helper, desk), "the monitor links to the computer"))
                .thenExecute(() -> {
                    final ServerPlayer player = desk.player();
                    helper.assertFalse(gate.admits(player, desk.computer()), "no screen open: refused");
                    player.containerMenu = new MonitorSessionMenu(1, player.getInventory(), desk.monitor(),
                            desk.computer(), HardwareEra.STANDARD, MonitorSessionMenu.Phase.POST);
                    helper.assertTrue(gate.admits(player, desk.computer()), "its self-test on the glass: admitted");
                    helper.assertFalse(gate.admits(player, desk.elsewhere()), "naming another machine: refused");
                    player.containerMenu = desktopOf(desk);
                    helper.assertTrue(gate.admits(player, desk.computer()), "its desktop: admitted");
                    player.containerMenu = sessionOf(desk, desk.computer());
                    standAt(helper, player, FAR_AWAY);
                    helper.assertFalse(gate.admits(player, desk.computer()), "walked away from the glass: refused");
                    player.containerMenu = player.inventoryMenu;
                })
                .thenSucceed();
    }

    /** A payload that names the monitor of a plain screen is taken only from that screen on that very monitor. */
    @GameTest(template = ARENA)
    public static void screenAt_admitsTheSessionOnlyOnTheMonitorItNames(final GameTestHelper helper) {
        final Desk desk = desk(helper);
        final IPayloadGate<Shown> gate = ComputerAccess.screenAt(Shown::host, Shown::monitor,
                MonitorSessionMenu.Phase.FIRMWARE);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(linked(helper, desk), "the monitor links to the computer"))
                .thenExecute(() -> {
                    final ServerPlayer player = desk.player();
                    player.containerMenu = sessionOf(desk, desk.computer());
                    helper.assertTrue(gate.admits(player, new Shown(desk.computer(), desk.monitor())),
                            "its session on its monitor: admitted");
                    helper.assertFalse(gate.admits(player, new Shown(desk.computer(), desk.otherMonitor())),
                            "naming another monitor: refused");
                    helper.assertFalse(gate.admits(player, new Shown(desk.elsewhere(), desk.monitor())),
                            "naming another machine: refused");
                    player.containerMenu = player.inventoryMenu;
                })
                .thenSucceed();
    }

    /** A running desk computer, its monitor, and a player of its own standing at the monitor. */
    private static Desk desk(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningPersonalComputer(COMPUTER);
        world.placeMonitor(MONITOR, Direction.EAST);
        // A player per test: the gates remember players by id, and the tests run side by side.
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "access-gate"));
        standAt(helper, player, AT_MONITOR);
        return new Desk(IHostAddress.of(helper.absolutePos(COMPUTER)), IHostAddress.of(helper.absolutePos(MONITOR)),
                player);
    }

    /** One of the monitor's sessions, open on that machine, as the server would have opened it. */
    private static MonitorSessionMenu sessionOf(final Desk desk, final IHostAddress host) {
        return new MonitorSessionMenu(1, desk.player().getInventory(), desk.monitor(), host,
                HardwareEra.STANDARD, MonitorSessionMenu.Phase.FIRMWARE);
    }

    private static DesktopMenu desktopOf(final Desk desk) {
        return new DesktopMenu(1, desk.player().getInventory(), desk.monitor(), desk.computer(),
                ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp"), "Desk", 8192, 0);
    }

    private static boolean linked(final GameTestHelper helper, final Desk desk) {
        return helper.getLevel().getBlockEntity(desk.monitor().blockPos()) instanceof MonitorBlockEntity monitor
                && monitor.shows(desk.computer());
    }

    private static boolean lit(final GameTestHelper helper, final Desk desk) {
        return helper.getLevel().getBlockEntity(desk.monitor().blockPos()) instanceof MonitorBlockEntity monitor
                && monitor.lit();
    }

    private static void standAt(final GameTestHelper helper, final ServerPlayer player, final BlockPos relative) {
        final Vec3 at = helper.absoluteVec(Vec3.atBottomCenterOf(relative));
        player.setPos(at.x, at.y, at.z);
    }
}
