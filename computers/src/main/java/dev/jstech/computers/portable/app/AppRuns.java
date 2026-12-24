/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.ServerTickDeadline;
import dev.jstech.computers.operation.payload.UiEventPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.portable.PortableAppPayload;
import dev.jstech.computers.operation.payload.portable.PortableAppPayload.Stands;
import dev.jstech.computers.operation.payload.portable.PortableTouchPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableDocking;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableShown;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.text.Text;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The apps made by players running on the portables now (computers/docs/design/wireless.md), by device: the one on a
 * device's screen, and a few behind it where they were left. One is started as it is opened and ends when it closes,
 * when its device is switched off, erased or put away for good, or when the server stops: what it wants kept it keeps
 * on the device itself.
 */
public final class AppRuns {

    private static final Map<UUID, Running> DEVICES = new HashMap<>();
    /* The most apps a device keeps running, the ones longest behind ending first. */
    private static final int MOST_RUNNING = 3;
    /* How long a device is not heard of before its apps end, in ticks. */
    private static final long GONE_AFTER = 40L;
    /* How seldom what an app shows goes over, in ticks, and how many bytes of it each tick more is worth. */
    private static final int SENT_EVERY = 2;
    private static final int BYTES_A_TICK = 8_192;
    /* How often a running app's work is told again, in ticks. */
    private static final int WORK_EVERY = 10;
    private static final int HUNDRED = 100;

    private AppRuns() {
    }

    /** Listens for the server's ticks and its end, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> {
            final Iterator<Running> all = DEVICES.values().iterator();
            while (all.hasNext()) {
                final Running one = all.next();
                if (one.level.getGameTime() - one.seenAt > GONE_AFTER) {
                    all.remove();
                }
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> DEVICES.clear());
    }

    /** {@code player} opened the app {@code id} on the device {@code device}: it goes on where it was, or starts. */
    public static void open(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state, final String id) {
        final OwnApp own = state.own().find(id);
        // Another mod's app is drawn by its mod on the player's game: there is no program of it to run here.
        if (own == null || own.installed().brought().isPresent()) {
            return;
        }
        final Running on = DEVICES.computeIfAbsent(device, any -> new Running(level));
        on.level = level;
        on.seenAt = level.getGameTime();
        final AppRun before = on.apps.remove(id);
        final AppRun run = before == null || !before.failure().isEmpty() || before.over()
                ? AppRun.start(level, device, state, own) : before;
        run.cameraClosed();
        // The one opened is the last one that would end for another.
        on.apps.put(id, run);
        while (on.apps.size() > MOST_RUNNING) {
            on.apps.remove(on.apps.keySet().iterator().next());
        }
        on.told = -1L;
        tell(player, device, on, run, true);
    }

    /**
     * Opens the app {@code id} on the device {@code device} {@code player} has with them, as Virtual Studio does with
     * what it just sent there: anew, on the device's screen, behind its lock when it is locked. False when the device
     * is not among their things, nor in the dock they use, and for another mod's app, which has no program to run.
     */
    public static boolean launch(final ServerPlayer player, final ServerLevel level, final UUID device,
                                 final PortableState state, final String id) {
        ItemStack stack = Portables.held(player, device);
        for (int slot = 0; stack.isEmpty() && slot < player.getInventory().getContainerSize(); slot++) {
            final ItemStack kept = player.getInventory().getItem(slot);
            if (kept.getItem() instanceof PortableItem && device.equals(Portables.id(kept))) {
                stack = kept;
            }
        }
        final OwnApp own = state.own().find(id);
        if (stack.isEmpty() || !Portables.isOn(stack) || own == null || own.installed().brought().isPresent()) {
            return false;
        }
        final PortableShown was = Portables.shown(stack);
        final PortableShown now = was.on(PortableShown.AN_APP, Optional.of(MobileApp.PLAYER), id);
        stack.set(ComputingComponents.PORTABLE_SHOWN.get(), was.locked() ? now.lock() : now);
        PortableDocking.changed(player, level, device);
        end(device, id);
        open(player, level, device, state, id);
        return true;
    }

    /** The app {@code id} of the device {@code device}, running, or null when it is not. */
    @Nullable
    public static AppRun find(final UUID device, final String id) {
        final Running on = DEVICES.get(device);
        return on == null ? null : on.apps.get(id);
    }

    /** What a player did in an app, from a device they hold; nothing while its lock asks for its secret. */
    public static void touch(final PortableTouchPayload payload, final ServerPlayer player, final ServerLevel level) {
        final AppRun run = find(payload.device(), payload.app());
        final UiEventPayload event = payload.event();
        final ItemStack held = Portables.held(player, payload.device());
        final PortableState state = PortableDevices.get(level.getServer()).find(payload.device());
        if (run != null && state != null && Portables.isOn(held) && !Portables.shut(held, state)
                && UiEventPayload.KINDS.contains(event.kind())) {
            run.touched(event.widget(), event.kind(), event.values());
        }
    }

    /** {@code player} said to what the app {@code id} asked for. */
    public static void answer(final ServerPlayer player, final ServerLevel level, final UUID device, final String id,
                              final AppPermission permission, final boolean yes) {
        PortableDevices.get(level.getServer()).own(device, own -> own.say(id, permission, yes), true);
        final Running on = DEVICES.get(device);
        final AppRun run = on == null ? null : on.apps.get(id);
        if (run != null) {
            run.answered();
            tell(player, device, on, run, false);
        }
    }

    /** The app {@code id} ends, as throwing its card away or taking it off the device does. */
    public static void end(final UUID device, final String id) {
        final Running on = DEVICES.get(device);
        if (on != null) {
            on.apps.remove(id);
        }
    }

    /** Every app of the device ends: it was switched off or erased. */
    public static void endAll(final UUID device) {
        DEVICES.remove(device);
    }

    /** How much of the processor of the device {@code device} its apps use, from 0 to 1. */
    public static double work(final UUID device) {
        final Running on = DEVICES.get(device);
        double work = 0.0;
        for (final AppRun run : on == null ? new LinkedHashMap<String, AppRun>().values() : on.apps.values()) {
            work += run.work();
        }
        return Math.min(1.0, work);
    }

    /**
     * A tick of the device in {@code stack}, on, at {@code at} in the world, {@code player} being who carries it or
     * uses it in its dock, or null for nobody: its apps run, and what the one on its screen shows goes over.
     */
    public static void present(@Nullable final ServerPlayer player, final ServerLevel level, final BlockPos at,
                               final ItemStack stack, final PortableItem item) {
        final UUID device = Portables.id(stack);
        final Running on = device == null ? null : DEVICES.get(device);
        if (on == null || on.apps.isEmpty()) {
            return;
        }
        if (!Portables.isOn(stack)) {
            endAll(device);
            return;
        }
        final PortableState state = PortableDevices.get(level.getServer()).of(device, item.model());
        on.level = level;
        on.seenAt = level.getGameTime();
        final PortableShown glass = Portables.shown(stack);
        final String shown = glass.appShown().orElse("");
        // The system's camera, which an app opened waits behind; under the device's lock it is still the one open.
        final boolean camera = PortableShown.AN_APP.equals(glass.page())
                && glass.app().orElse(null) == MobileApp.CAMERA;
        final int percent = PhoneHandset.percent(state, Portables.battery(stack, item.model()));
        final long deadline = ServerTickDeadline.shared().claim(level, at);
        final boolean saving = state.settings().on(MobileSetting.LOW_POWER);
        final Iterator<AppRun> all = on.apps.values().iterator();
        while (all.hasNext()) {
            final AppRun run = all.next();
            final boolean its = run.app().equals(shown);
            // Back on the app, or gone from the camera to anything else, the camera it opened is closed.
            if (run.inCamera() && (its ? on.wasElsewhere : !camera)) {
                run.cameraClosed();
            }
            // While the camera it opened is on the glass, it goes on waiting for the picture as if it were itself.
            run.tick(at, percent, its || camera && !glass.locked() && run.inCamera(), saving, deadline);
            if (its && player != null) {
                tell(player, device, on, run, false);
            }
            if (run.over()) {
                all.remove();
            }
        }
        on.wasElsewhere = !on.apps.containsKey(shown);
    }

    /* Tells {@code player}'s game what the app shows, when it changed since it was last told, or {@code all} of it. */
    private static void tell(final ServerPlayer player, final UUID device, final Running on, final AppRun run,
                             final boolean all) {
        final long now = on.level.getGameTime();
        final Stands stands = run.over() ? Stands.CLOSED : !run.failure().isEmpty() ? Stands.FAILED
                : run.inCamera() ? Stands.IN_CAMERA : Stands.RUNNING;
        final long revision = run.revision();
        final boolean changed = all || revision != on.told;
        final Brief brief = new Brief(run.app(), stands, run.asking());
        final boolean due = changed && now >= on.nextAt;
        if (!due && brief.equals(on.brief) && now % WORK_EVERY != 0) {
            return;
        }
        final UiWindowPayload window = due && run.window() != null
                ? UiWindowPayload.of(IHostAddress.NOWHERE, 0, run.window()) : null;
        PacketDistributor.sendToPlayer(player, new PortableAppPayload(device, run.app(), stands,
                Optional.ofNullable(window), Optional.ofNullable(run.asking()),
                stands == Stands.FAILED ? run.failure() : Text.literal(run.reason()),
                (int) Math.round(run.work() * HUNDRED)));
        on.brief = brief;
        if (window != null) {
            on.told = revision;
            on.nextAt = now + SENT_EVERY + window.weight() / BYTES_A_TICK;
        }
    }

    /* The apps of one device, the one last opened last, and what its player's game was last told of the one shown. */
    private static final class Running {

        private final Map<String, AppRun> apps = new LinkedHashMap<>();
        private ServerLevel level;
        private long seenAt;
        private long told = -1L;
        private long nextAt;
        private boolean wasElsewhere;
        @Nullable
        private Brief brief;

        Running(final ServerLevel level) {
            this.level = level;
        }
    }

    /* What is told of an app besides its window. */
    private record Brief(String app, Stands stands, @Nullable AppPermission asking) {
    }
}
