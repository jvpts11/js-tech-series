/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.PortableItems;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableAlert;
import dev.jstech.computers.portable.PortableBattery;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.portable.PortablePicture;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What a portable answers the app running on it (computers/docs/design/wireless.md): only what its player let the app
 * do, a permission wanted for the first time going to its screen and no answer coming until somebody touches one.
 */
final class PhoneHandset implements IHandset {

    private final ServerLevel level;
    private final UUID device;
    private final String app;
    private BlockPos at = BlockPos.ZERO;
    private int percent;
    private boolean shown;
    private boolean background;
    private boolean closing;
    @Nullable
    private AppPermission asking;
    /* The newest picture when the app opened the camera, and whether that camera is open. */
    private int before;
    private boolean camera;

    /* The longest a notification's two lines run. */
    private static final int MOST_LINE = 64;

    PhoneHandset(final ServerLevel level, final UUID device, final String app) {
        this.level = level;
        this.device = device;
        this.app = app;
    }

    /** The device is at {@code where} now, its battery {@code battery} hundredths full, the app on screen or not. */
    void now(final BlockPos where, final int battery, final boolean onScreen) {
        at = where.immutable();
        percent = battery;
        shown = onScreen;
    }

    /** What the app waits for its player to say to, or null for nothing. */
    @Nullable
    AppPermission asking() {
        return asking;
    }

    void answered() {
        asking = null;
    }

    /** The camera the app opened was closed. */
    void cameraClosed() {
        camera = false;
    }

    /** Whether the app has something to do while it is not on the screen. */
    boolean worksBehind() {
        return background;
    }

    /** Whether the app closed itself. */
    boolean closing() {
        return closing;
    }

    @Override
    public int ask(final String what) {
        final AppPermission permission = AppPermission.byName(what);
        final OwnApp own = own();
        if (permission == null || own == null) {
            return NO;
        }
        // With Location Services off, no app learns where the device is, whatever it was let do.
        if (permission == AppPermission.LOCATION && !state().settings().on(MobileSetting.LOCATION)
                || permission == AppPermission.CAMERA && state().model().cameraWidth() <= 0) {
            return NO;
        }
        final Boolean said = own.said(permission);
        if (said != null) {
            return said ? YES : NO;
        }
        asking = permission;
        return UNSAID;
    }

    @Override
    public int x() {
        return allowed(AppPermission.LOCATION) ? at.getX() : 0;
    }

    @Override
    public int y() {
        return allowed(AppPermission.LOCATION) ? at.getY() : 0;
    }

    @Override
    public int z() {
        return allowed(AppPermission.LOCATION) ? at.getZ() : 0;
    }

    @Override
    public String dimension() {
        return allowed(AppPermission.LOCATION) ? level.dimension().location().toString() : "";
    }

    @Override
    public String biome() {
        return allowed(AppPermission.LOCATION) ? level.getBiome(at).unwrapKey()
                .map(key -> key.location().toString()).orElse("") : "";
    }

    @Override
    public int battery() {
        return percent;
    }

    @Override
    public int width() {
        return state().model().screenWidth();
    }

    @Override
    public int height() {
        return state().model().screenHeight();
    }

    @Override
    public String model() {
        return PortableItems.item(state().model()).getDescription().getString();
    }

    @Override
    public String system() {
        return state().model().system().family().word().english() + " " + state().model().system().version();
    }

    @Override
    public String owner() {
        return state().ownerName();
    }

    @Override
    public boolean dark() {
        return state().settings().on(MobileSetting.DARK_MODE);
    }

    @Override
    public boolean online() {
        return PortableLinks.of(level, device) != null;
    }

    @Override
    public boolean shown() {
        return shown;
    }

    @Override
    public List<Vein> veins(final int range) {
        return allowed(AppPermission.LOCATION) ? NearVeins.around(level, at, range) : List.of();
    }

    @Override
    public boolean openCamera() {
        if (!shown || !allowed(AppPermission.CAMERA)) {
            return false;
        }
        before = newest(state());
        camera = true;
        return true;
    }

    @Override
    public boolean cameraOpen() {
        return camera;
    }

    @Override
    @Nullable
    public Taken photo() {
        final PortablePicture taken = allowed(AppPermission.CAMERA) ? state().pictures().stream()
                .filter(picture -> picture.number() > before && !picture.take().video()).reduce((one, next) -> next)
                .orElse(null) : null;
        return taken == null ? null : new Taken(taken.number(), taken.take().width(), taken.take().height());
    }

    @Override
    public boolean notify(final String title, final String text) {
        final OwnApp own = own();
        return own != null && allowed(AppPermission.NOTIFICATIONS) && devices().deliver(device, PortableAlert.ofApp(app,
                Text.literal(TextBounds.clip(title, MOST_LINE)), Text.literal(TextBounds.clip(text, MOST_LINE)),
                level.getGameTime()));
    }

    @Override
    public boolean keep(final String key, final String value) {
        return devices().own(device, own -> own.keep(app, key, value), false);
    }

    @Override
    @Nullable
    public String kept(final String key) {
        final OwnApp own = own();
        return own == null ? null : own.kept(key);
    }

    @Override
    public boolean forget(final String key) {
        return devices().own(device, own -> own.forget(app, key), false);
    }

    @Override
    public List<String> keys() {
        final OwnApp own = own();
        return own == null ? List.of() : own.keys();
    }

    @Override
    public void background(final boolean wanted) {
        background = wanted;
    }

    @Override
    public void close() {
        closing = true;
    }

    /** How full a battery holding {@code stored} millijoules is, in hundredths. */
    static int percent(final PortableState state, final int stored) {
        return PortableBattery.percent(stored, PortableBattery.capacity(state.model()));
    }

    private boolean allowed(final AppPermission permission) {
        final OwnApp own = own();
        return own != null && Boolean.TRUE.equals(own.said(permission))
                && (permission != AppPermission.LOCATION || state().settings().on(MobileSetting.LOCATION));
    }

    private static int newest(final PortableState state) {
        return state.pictures().isEmpty() ? 0 : state.pictures().getLast().number();
    }

    @Nullable
    private OwnApp own() {
        final PortableState state = devices().find(device);
        return state == null ? null : state.own().find(app);
    }

    /* The device's state; a device erased while its app ran is gone from under it, which ends the app first. */
    private PortableState state() {
        final PortableState state = devices().find(device);
        if (state == null) {
            throw new IllegalStateException("the device of a running app is no longer kept");
        }
        return state;
    }

    private PortableDevices devices() {
        return PortableDevices.get(level.getServer());
    }
}
