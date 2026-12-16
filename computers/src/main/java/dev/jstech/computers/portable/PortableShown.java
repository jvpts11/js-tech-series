/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * What a portable's screen shows, kept on its item by the server (computers/docs/design/wireless.md), so its glass
 * shows the same in its player's hand, in the hand of any player who sees it, and in its dock: the page and the app
 * last open, which closing its screen keeps; whether it is locked, by its Lock button, by switching off, or by its
 * auto-lock time running out while its screen was closed; when its screen was closed, by the server's clock; and the
 * auto-lock time its settings are set to.
 *
 * @param page     the page last shown, by its name: a page of the system, its home or an app's
 * @param app      the app last open, if any
 * @param locked   whether it shows its lock
 * @param closedAt the game time its screen was closed at, or {@link #HELD_UP} while it is held up
 * @param autoLock the seconds unused it locks after, {@link MobileSystem#NEVER} for never, or {@link #AS_SYSTEM} for
 *                 its system's own time
 */
public record PortableShown(String page, Optional<MobileApp> app, boolean locked, long closedAt, int autoLock) {

    /** The closing time of a screen held up now. */
    public static final long HELD_UP = -1L;
    /** The auto-lock time of a device its settings never changed: its system's own. */
    public static final int AS_SYSTEM = Integer.MIN_VALUE;
    /** A device as it comes: locked, its screen closed, at its home, its system's auto-lock time. */
    public static final PortableShown NEW = new PortableShown("HOME", Optional.empty(), true, 0L, AS_SYSTEM);
    /* The game's ticks a second. */
    private static final long TICKS = 20L;

    private static final Codec<MobileApp> APP = Codec.STRING.xmap(MobileApp::byName, MobileApp::serializedName);
    public static final Codec<PortableShown> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("page").forGetter(PortableShown::page),
            APP.optionalFieldOf("app").forGetter(PortableShown::app),
            Codec.BOOL.fieldOf("locked").forGetter(PortableShown::locked),
            Codec.LONG.fieldOf("closed_at").forGetter(PortableShown::closedAt),
            Codec.INT.fieldOf("auto_lock").forGetter(PortableShown::autoLock)
    ).apply(i, PortableShown::new));
    public static final StreamCodec<ByteBuf, PortableShown> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(32), PortableShown::page,
            ByteBufCodecs.optional(ByteBufCodecs.stringUtf8(32).map(MobileApp::byName, MobileApp::serializedName)),
            PortableShown::app,
            ByteBufCodecs.BOOL, PortableShown::locked,
            ByteBufCodecs.VAR_LONG, PortableShown::closedAt,
            ByteBufCodecs.INT, PortableShown::autoLock,
            PortableShown::new);

    public PortableShown {
        Objects.requireNonNull(page, "page");
        app = app.filter(Objects::nonNull);
    }

    /** Shown at {@code shown}, with {@code open} open, unlocked: its user is on it. */
    public PortableShown on(final String shown, final Optional<MobileApp> open) {
        return new PortableShown(shown, open, false, closedAt, autoLock);
    }

    /** Locked, keeping the page and the app it will open on again. */
    public PortableShown lock() {
        return new PortableShown(page, app, true, closedAt, autoLock);
    }

    /** Held up now. */
    public PortableShown heldUp() {
        return new PortableShown(page, app, locked, HELD_UP, autoLock);
    }

    /** Its screen closed at the game time {@code now}. */
    public PortableShown putDown(final long now) {
        return new PortableShown(page, app, locked, now, autoLock);
    }

    /** Set to lock after {@code seconds} unused, or {@link MobileSystem#NEVER}. */
    public PortableShown autoLockAfter(final int seconds) {
        return new PortableShown(page, app, locked, closedAt, seconds);
    }

    /** The seconds a device of {@code model} locks after, unused: its own setting, or its system's. */
    public int lockAfter(final PortableModel model) {
        return autoLock == AS_SYSTEM ? model.system().lockDefault() : autoLock;
    }

    /** Whether a device of {@code model} closed so long ago that, at the game time {@code now}, it locks. */
    public boolean locksAt(final PortableModel model, final long now) {
        final int after = lockAfter(model);
        return !locked && closedAt != HELD_UP && after != MobileSystem.NEVER && now - closedAt >= after * TICKS;
    }
}
