/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import dev.jstech.computers.client.AbstractComputerScreen;
import dev.jstech.computers.client.BootMenuScreen;
import dev.jstech.computers.client.BootSequenceScreen;
import dev.jstech.computers.client.FirmwareScreen;
import dev.jstech.computers.client.InstallerScreen;
import dev.jstech.computers.client.OsInstallScreen;
import dev.jstech.computers.client.CrashScreen;
import dev.jstech.computers.client.RescueScreen;
import dev.jstech.computers.operation.payload.firmware.RescuePayloads;
import dev.jstech.computers.client.SystemBootScreen;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.monitor.IMonitorPicture;
import dev.jstech.computers.operation.payload.OpenBootMenuPayload;
import dev.jstech.computers.operation.payload.OpenComputerUiPayload;
import dev.jstech.computers.operation.payload.OpenInstallDonePayload;
import dev.jstech.computers.operation.payload.OpenInstallerPayload;
import dev.jstech.computers.operation.payload.OpenPostPayload;
import dev.jstech.computers.operation.payload.OpenSystemBootPayload;
import dev.jstech.computers.operation.payload.crash.OpenCrashPayload;
import dev.jstech.computers.operation.payload.OsInstallProgressPayload;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.core.client.live.LiveGraphics;
import dev.jstech.core.text.GameText;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;

/**
 * The screens drawing monitors' faces in the world while their machines are in a session (testing themselves, at the
 * boot manager, coming up or going down, installing, in the firmware setup): for each monitor, the very screen that
 * session opens for a player at it, built from the same opening, moved on tick by tick as an open one is, and drawn
 * onto the face. So the face and the open screen are one picture, not a picture and its summary.
 */
public final class SessionFaces {

    /*
     * A face goes once it has not been drawn for this many ticks: out of sight, not merely waiting its turn, since a
     * face let go while still in sight would be built anew at every picture, its moving parts back at their start.
     */
    private static final int UNSEEN_TICKS = 100;
    /* The faces drawn by screens at once, past which the first built go: far past what a room of screens shows. */
    private static final int MOST_KEPT = 512;
    /* What a monitor's glass keeps clear round itself, which a screen drawing a face is laid out with. */
    private static final int AROUND_X = MonitorGlass.BESIDE;
    private static final int AROUND_Y = MonitorGlass.ABOVE_AND_BELOW;
    private static final Map<BlockPos, Shown> SHOWN = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(final Map.Entry<BlockPos, Shown> eldest) {
            return size() > MOST_KEPT;
        }
    };

    /* The game's ticks counted while it runs, which the faces' last drawing is told by. */
    private static long ticks;

    private SessionFaces() {
    }

    /** Hands the game's bus what this answers, once, from the mod's client constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, SessionFaces::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, SessionFaces::onLeave);
    }

    /**
     * Draws the face of the monitor at {@code monitor}, whose machine is in the session {@code picture} says, into a
     * picture that wide: these screens are of one width, and stand in the middle of a wider one.
     */
    public static void paint(final GuiGraphics g, final int width, final IMonitorPicture.Session picture,
                             final BlockPos monitor, final float partialTick) {
        Shown shown = SHOWN.get(monitor);
        if (shown == null || !shown.picture.sameAs(picture)) {
            final AbstractComputerScreen<?> screen = build(picture, monitor);
            if (screen == null) {
                return;
            }
            screen.showShared(picture.shown());
            shown = new Shown(picture, screen);
            SHOWN.put(monitor.immutable(), shown);
        } else if (!shown.picture.shown().equals(picture.shown())) {
            // The same screen, with something typed or chosen on it since: it goes on from where it is.
            shown.picture = picture;
            shown.screen().showShared(picture.shown());
        }
        shown.paintedAt = ticks;
        // The screen lays itself out round the glass, as on a game window; the glass falls on the picture.
        if (g instanceof LiveGraphics live) {
            live.shift((width - shown.screen().glassWidth()) / 2 - AROUND_X / 2, -AROUND_Y / 2);
        }
        shown.screen().paintFace(g, partialTick);
    }

    /** Lets go of a monitor's face once it shows anything but a session. */
    public static void forget(final BlockPos monitor) {
        SHOWN.remove(monitor);
    }

    /** The screen drawing the face of the monitor at {@code monitor}, or null while it draws no session. */
    @Nullable
    public static AbstractComputerScreen<?> screenOf(final BlockPos monitor) {
        final Shown shown = SHOWN.get(monitor);
        return shown == null ? null : shown.screen();
    }

    public static void onClientTick(final ClientTickEvent.Post event) {
        if (SHOWN.isEmpty() || Minecraft.getInstance().isPaused()) {
            return;
        }
        ticks++;
        SHOWN.values().removeIf(shown -> ticks - shown.paintedAt > UNSEEN_TICKS);
        for (final Shown shown : SHOWN.values()) {
            shown.screen().tickFace();
        }
    }

    public static void onLeave(final ClientPlayerNetworkEvent.LoggingOut event) {
        SHOWN.clear();
    }

    /* The screen the session opens, handed the opening the picture carries, its clock read off the game's. */
    @Nullable
    private static AbstractComputerScreen<?> build(final IMonitorPicture.Session picture, final BlockPos monitor) {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return null;
        }
        final long now = mc.level.getGameTime();
        final int left = picture.remaining(now);
        final Inventory inventory = mc.player.getInventory();
        return switch (picture.opening()) {
            case OpenPostPayload post -> {
                BootSequenceScreen.faceWith(FirmwareKind.byId(post.firmwareKind()), post.name(), left, post.halted(),
                        GameText.resolve(post.complaint()), post.quince(), post.damaged(), picture.state());
                yield AbstractComputerScreen.face(() -> new BootSequenceScreen(
                        menu(inventory, monitor, post.host(), picture, MonitorSessionMenu.Phase.POST), inventory,
                        Component.empty()), AROUND_X, AROUND_Y);
            }
            case OpenBootMenuPayload menu -> {
                BootMenuScreen.faceWith(menu.menu(), left);
                yield AbstractComputerScreen.face(() -> new BootMenuScreen(
                        menu(inventory, monitor, menu.hostPos(), picture, MonitorSessionMenu.Phase.BOOT_MENU),
                        inventory, Component.empty()), AROUND_X, AROUND_Y);
            }
            case OpenSystemBootPayload boot -> {
                SystemBootScreen.faceWith(boot.sequence(), left, boot.totalTicks(), boot.endsDark(), boot.splash(),
                        boot.who(), boot.check());
                yield AbstractComputerScreen.face(() -> new SystemBootScreen(
                        menu(inventory, monitor, boot.hostPos(), picture, MonitorSessionMenu.Phase.SYSTEM_BOOT),
                        inventory, Component.empty()), AROUND_X, AROUND_Y);
            }
            case OpenCrashPayload crash -> {
                CrashScreen.faceWith(crash, left);
                yield AbstractComputerScreen.face(() -> new CrashScreen(
                        menu(inventory, monitor, crash.hostPos(), picture, MonitorSessionMenu.Phase.SYSTEM_CRASH),
                        inventory, Component.empty()), AROUND_X, AROUND_Y);
            }
            case OpenInstallerPayload installer -> {
                InstallerScreen.faceWith(installer, picture.state());
                yield AbstractComputerScreen.face(() -> new InstallerScreen(
                        menu(inventory, monitor, installer.hostPos(), picture, MonitorSessionMenu.Phase.INSTALLER),
                        inventory, Component.empty()), AROUND_X, AROUND_Y);
            }
            case OsInstallProgressPayload copy -> {
                OsInstallScreen.faceWorking(FirmwareKind.byId(copy.firmwareKind()), copy.osName(),
                        GameText.resolve(copy.targetLabel()), left, copy.ticksTotal());
                yield AbstractComputerScreen.face(() -> new OsInstallScreen(
                        menu(inventory, monitor, copy.hostPos(), picture, MonitorSessionMenu.Phase.INSTALL_PROGRESS),
                        inventory, Component.empty()), AROUND_X, AROUND_Y);
            }
            case OpenInstallDonePayload done -> {
                OsInstallScreen.faceDone(FirmwareKind.byId(done.firmwareKind()), done.osName(),
                        GameText.resolve(done.targetLabel()), done.targetSlot());
                yield AbstractComputerScreen.face(() -> new OsInstallScreen(
                        menu(inventory, monitor, done.host(), picture, MonitorSessionMenu.Phase.INSTALL_PROGRESS),
                        inventory, Component.empty()), AROUND_X, AROUND_Y);
            }
            case RescuePayloads.State rescue -> {
                RescueScreen.accept(rescue);
                yield AbstractComputerScreen.face(() -> new RescueScreen(
                        menu(inventory, monitor, rescue.host(), picture, MonitorSessionMenu.Phase.RESCUE),
                        inventory, Component.empty()), AROUND_X, AROUND_Y);
            }
            case OpenComputerUiPayload firmware -> {
                FirmwareScreen.faceWith(FirmwareKind.byId(firmware.firmwareKind()), picture.state());
                yield AbstractComputerScreen.face(() -> new FirmwareScreen(
                        menu(inventory, monitor, firmware.host(), picture, MonitorSessionMenu.Phase.FIRMWARE),
                        inventory, Component.empty()), AROUND_X, AROUND_Y);
            }
            default -> null;
        };
    }

    /* The session's menu as this client would be given it, which holds nothing but who is looked at where. */
    private static MonitorSessionMenu menu(final Inventory inventory, final BlockPos monitor, final IHostAddress host,
                                           final IMonitorPicture.Session picture,
                                           final MonitorSessionMenu.Phase phase) {
        return new MonitorSessionMenu(0, inventory, IHostAddress.of(monitor), host, picture.era(), phase);
    }

    /** One face drawn by a screen: the session it was built for, the screen, and the tick it was last drawn at. */
    private static final class Shown {

        private final AbstractComputerScreen<?> screen;
        private IMonitorPicture.Session picture;
        private long paintedAt;

        Shown(final IMonitorPicture.Session picture, final AbstractComputerScreen<?> screen) {
            this.picture = picture;
            this.screen = screen;
        }

        AbstractComputerScreen<?> screen() {
            return screen;
        }
    }
}
