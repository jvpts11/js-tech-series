/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableSettingsPayload;
import dev.jstech.computers.portable.app.AppRuns;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The part of a portable that is its system's own (computers/docs/design/wireless.md), on the server: its settings, the
 * lock it asks a secret of, erasing it, taking an app off it, and its Clock, whose alarms ring by the world's clock on
 * a device that is on, carried or in its dock.
 */
@TextHolder
public final class PortableSystem {

    static final TextKey ALARM = TextKey.of("jsc.portable.clock.alarm", "Alarm");
    static final TextKey TIMER_DONE = TextKey.of("jsc.portable.clock.timer_done", "Timer finished");
    /* How long the timer was set for: hours, minutes and seconds. */
    static final TextKey TIMER_LENGTH = TextKey.of("jsc.portable.clock.timer_length", "%s h %s min %s s");

    private static final long TICKS_A_SECOND = 20L;
    private static final long SECONDS_A_MINUTE = 60L;
    private static final long SECONDS_AN_HOUR = 3_600L;

    private PortableSystem() {
    }

    /** Whether {@code action} is done on a locked device that asks for a secret: only what a lock itself does. */
    public static boolean allowedLocked(final PortableActionPayload.Action action) {
        return switch (action) {
            // Of its gallery, only the picture behind its lock is told.
            case OPEN_LOCK, FORGOT_LOCK, LOCK, RAISED, PUT_DOWN, SETTINGS, GALLERY -> true;
            default -> false;
        };
    }

    /**
     * What {@code player} did on the system of the device in {@code held}: its settings, its lock, its Clock, or
     * erasing it. The device's state after it, a new one for a device just erased.
     */
    public static PortableState act(final ServerPlayer player, final ServerLevel level, final ItemStack held,
                                    final PortableModel model, final PortableActionPayload payload) {
        final PortableDevices devices = PortableDevices.get(level.getServer());
        final UUID device = payload.device();
        final PortableState state = devices.of(device, model);
        final long now = level.getGameTime();
        final int number = (int) Math.max(-1L, Math.min(Integer.MAX_VALUE, payload.amount()));
        switch (payload.action()) {
            case SET -> {
                final MobileSetting setting = MobileSetting.byName(payload.named());
                if (setting != null) {
                    devices.set(device, setting, payload.amount());
                }
            }
            case NOTIFY -> devices.notify(device, payload.named(), payload.amount() > 0L);
            case SET_LOCK -> setLock(devices, device, state, payload, now);
            case OPEN_LOCK -> {
                if (devices.openLock(device, payload.text(), now)) {
                    unlock(held);
                }
            }
            case FORGOT_LOCK -> {
                // Only whose it is, and only after the tries a lock gives, as signing in to one's account did.
                if (state.belongsTo(player.getUUID()) && state.lock().wrong() >= PortableLock.TRIES) {
                    devices.setLock(device, MobileLock.NONE, "");
                    unlock(held);
                }
            }
            case ERASE -> {
                if (whyNotErased(level, state) == null) {
                    PortableMusic.stop(level, device);
                    AppRuns.endAll(device);
                    devices.wipe(device);
                    // The Wi-Fi networks it knew go with the rest: it joins none until its new user picks one.
                    held.remove(ComputingComponents.KNOWN_WIFI.get());
                    held.remove(ComputingComponents.PORTABLE_LINK.get());
                    PortableLinks.left(level, device);
                    held.set(ComputingComponents.PORTABLE_SHOWN.get(), PortableShown.NEW.heldUp());
                    // It starts again, as a device just erased does.
                    held.set(ComputingComponents.PORTABLE_ON_SINCE.get(), now);
                }
            }
            case UNINSTALL -> {
                final MobileApp app = MobileApp.byName(payload.named());
                if (app != null) {
                    devices.uninstall(device, app);
                } else {
                    AppRuns.end(device, payload.named());
                    devices.uninstallOwn(device, payload.named());
                }
            }
            case ARRANGE -> devices.arrange(device, List.of(payload.text().split(",")));
            case ALARM_SET -> setAlarm(devices, device, number, payload);
            case ALARM_TURN -> devices.clock(device, times -> times.turn(number, "on".equals(payload.named())));
            case ALARM_DELETE -> devices.clock(device, times -> times.delete(number));
            case TIMER_START -> devices.clock(device, times -> {
                times.startTimer(payload.amount(), now);
                return true;
            });
            case TIMER_PAUSE -> devices.clock(device, times -> times.pauseTimer(now));
            case TIMER_CANCEL -> devices.clock(device, PortableTimes::cancelTimer);
            case STOPWATCH -> devices.clock(device, times -> {
                times.toggleStopwatch(now);
                return true;
            });
            case LAP -> devices.clock(device, times -> {
                times.lap(now);
                return true;
            });
            default -> {
            }
        }
        return devices.of(device, model);
    }

    /** What keeps the device whose state is {@code state} from being erased, or null when nothing does. */
    @Nullable
    public static Keeps whyNotErased(final ServerLevel level, final PortableState state) {
        if (!state.stored().isEmpty()) {
            return Keeps.ITEMS;
        }
        if (state.walletAddress().isEmpty()) {
            return null;
        }
        final TeracoinChain chain = TeracoinState.of(level.getServer()).chain();
        return chain.balance(state.walletAddress()) + chain.pendingIn(state.walletAddress()) > 0L ? Keeps.COINS : null;
    }

    /** Tells {@code player}'s game how the device {@code device} is set up. */
    public static void tell(final ServerPlayer player, final UUID device, final PortableState state) {
        PacketDistributor.sendToPlayer(player, new PortableSettingsPayload(device, state.settings().written(),
                state.times().written(), new PortableSettingsPayload.Guard(state.lock().kind(), state.lock().wrong(),
                state.lock().waitsUntil(), state.lock().answered()), state.ownerName(),
                state.belongsTo(player.getUUID()),
                state.use().shares(), Optional.ofNullable(whyNotErased(player.serverLevel(), state))));
    }

    /**
     * What the device {@code device} draws over {@code ticks}, in millijoules, counted for the app on its screen: by
     * its brightness while its screen is held up, no more than half of it once it is closed, and by whether it saves
     * power.
     */
    public static int draw(final PortableDevices devices, final UUID device, final PortableState state,
                           final PortableShown shown, final int ticks) {
        final boolean up = shown.closedAt() == PortableShown.HELD_UP;
        final PortableSettings settings = state.settings();
        final int bright = settings.value(MobileSetting.BRIGHTNESS);
        // The apps made by players spend what their work takes of its processor on top.
        final int drawn = (int) Math.round(PortableBattery.drawnATick(up ? bright
                : Math.min(bright, PortableBattery.EASY_BRIGHTNESS), AppRuns.work(device),
                settings.on(MobileSetting.LOW_POWER)) * ticks);
        devices.spend(device, up ? shown.appShown().orElse(PortableUse.SYSTEM) : PortableUse.SYSTEM, drawn);
        return drawn;
    }

    /**
     * Rings what is due on the Clock of the device {@code device}, on now in {@code level}: the alarms whose time came
     * and a timer that ran out, each as a notification of its Clock.
     */
    public static void ring(final ServerLevel level, final PortableDevices devices, final UUID device,
                            final PortableState state) {
        final long now = level.getGameTime();
        final PortableTimes times = state.times();
        final String clock = MobileApp.CLOCK.serializedName();
        final List<PortableTimes.Alarm> ringing = times.ringing(level.getDayTime());
        for (final PortableTimes.Alarm alarm : ringing) {
            devices.deliver(device, PortableAlert.ofApp(clock, alarm.label().isBlank() ? ALARM.text()
                    : Text.literal(alarm.label()), Text.literal(PortableClock.ofMinute(alarm.minute())), now));
        }
        final long length = times.timerSet() / TICKS_A_SECOND;
        if (times.timerRanOut(now)) {
            devices.deliver(device, PortableAlert.ofApp(clock, TIMER_DONE.text(), TIMER_LENGTH.with(
                    length / SECONDS_AN_HOUR, length % SECONDS_AN_HOUR / SECONDS_A_MINUTE, length % SECONDS_A_MINUTE),
                    now));
        }
    }

    /* A lock that asks for something is changed only by who knows what it asks for now. */
    private static void setLock(final PortableDevices devices, final UUID device, final PortableState state,
                                final PortableActionPayload payload, final long now) {
        final int line = payload.text().indexOf('\n');
        final String known = line < 0 ? payload.text() : payload.text().substring(0, line);
        final String fresh = line < 0 ? "" : payload.text().substring(line + 1);
        if (!state.lock().asks() || devices.openLock(device, known, now)) {
            devices.setLock(device, MobileLock.byName(payload.named()), fresh);
        }
    }

    /* The alarm {@code payload} writes: its minute of the day, then a one for one that rings every day. */
    private static void setAlarm(final PortableDevices devices, final UUID device, final int number,
                                 final PortableActionPayload payload) {
        final String[] parts = payload.text().split(" ");
        try {
            final int minute = Integer.parseInt(parts[0]);
            devices.clock(device, times -> times.set(number, minute, payload.named(),
                    parts.length > 1 && "1".equals(parts[1])));
        } catch (final NumberFormatException malformed) {
            // Not a minute of the day: a game that says so sets no alarm.
        }
    }

    /* Its lock lets go: it shows the page and the app it had open. */
    private static void unlock(final ItemStack held) {
        held.set(ComputingComponents.PORTABLE_SHOWN.get(), Portables.shown(held).unlock());
    }

    /** What keeps a device from being erased. */
    public enum Keeps implements IStableName {
        /** Items in its own storage, which would be gone with it. */
        ITEMS("items"),
        /** Coins in its wallet, whose key is on it and nowhere else. */
        COINS("coins");

        private final String serializedName;

        private static final StableNames<Keeps> NAMES = StableNames.of(Keeps.class);

        Keeps(final String serializedName) {
            this.serializedName = serializedName;
        }

        /** What keeps it by that serialized name; its items for an unknown one. */
        public static Keeps byName(final String name) {
            return NAMES.byName(name, ITEMS);
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }
}
