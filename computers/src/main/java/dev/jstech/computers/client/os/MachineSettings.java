/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.ClientHosts;
import dev.jstech.computers.gui.UnixStyle;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestFirmwarePayload;
import dev.jstech.computers.operation.payload.RequestSettingsPayload;
import dev.jstech.computers.operation.payload.RequestThisPcPayload;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.TestSoundPayload;
import dev.jstech.computers.operation.payload.ThisPcPayload;
import dev.jstech.computers.operation.payload.UninstallProgramPayload;
import dev.jstech.computers.operation.payload.desktop.MachineAddressPayload;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.operation.payload.program.UpdatePayloads;
import dev.jstech.computers.os.DesktopEffects;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ComputerSettings;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a Settings window knows of its computer and how it changes it. Everything goes through the server: the window
 * asks for the machine's settings, and each change is a {@link SetSettingPayload} the server answers with the settings
 * anew.
 *
 * <p>On a system whose windows have an OK and an Apply a change waits, shown as made in that window alone, until one
 * of them is pressed; on the others it is made at once.
 */
final class MachineSettings {

    private final IHostAddress host;
    /** The monitor the window is on, which the firmware comes up on; null when unknown. */
    @Nullable
    private final IHostAddress monitor;
    @Nullable
    private SettingsSnapshotPayload data;
    /** What the Mirror has newer for the machine, by the id of each package. */
    private Map<String, UpdatePayloads.Update> updates = Map.of();
    private ThisPcPayload.WireMachine machine = ThisPcPayload.WireMachine.EMPTY;
    @Nullable
    private MachineAddressPayload address;
    private boolean addressAsked;
    @Nullable
    private RemotePayload.Access access;
    private final Every accessAsk = Every.startingNow(ACCESS_MS);
    /** Showing a manual's example machine, which is asked nothing. */
    private boolean example;
    /** When the window last asked from a monitor's face in the world. */
    private long faceAskedAt;
    /** Goes up with everything heard and everything changed, for whoever draws from it. */
    private int version;
    /** Whether a change waits for {@link #apply}, and what does, by the setting's key. */
    private boolean waits;
    private final Map<String, String> waiting = new LinkedHashMap<>();
    /** The effects switched and waiting, by name, true for on. */
    private final Map<String, Boolean> effectsWaiting = new LinkedHashMap<>();

    /* How often the page of who is on the computer asks again while it is shown. */
    private static final long ACCESS_MS = 1_500L;
    static final String WALLPAPER = "wallpaper";
    static final String ACCENT = "accent";
    static final String THEME = "theme";
    static final String CLOCK = "clock";
    static final String TASKBAR = "taskbar";
    static final String DARK = "darkmode";
    static final String NAME = "name";
    static final String BRIGHTNESS = "brightness";
    static final String POWER_MODE = "powermode";
    static final String SCALE = "guiscale";
    static final String VOLUME = "volume";
    static final String MUTE = "mute";
    static final String OUTPUT = "output";
    static final String NET_SHARE = "netshare";
    static final String SHARE = "share";
    static final String UNSHARE = "unshare";
    static final String REMOTE = "remote";
    static final String UNIX_STYLE = "unixstyle";
    static final String EFFECT = "effect";
    static final String EFFECT_SPEED = "effectspeed";
    static final String ON = "on";
    static final String OFF = "off";
    static final String HALF_DAY = "12h";
    static final String WHOLE_DAY = "24h";
    static final String CENTER = "center";
    static final String LEFT = "left";

    /** Every window open, each answered for its own computer: a second one never starves the first. */
    private static final Set<MachineSettings> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    MachineSettings(final IHostAddress host, @Nullable final IHostAddress monitor) {
        this.host = host;
        this.monitor = monitor;
        this.open();
    }

    /** Hands a computer's settings to every window open on it. */
    static void accept(final SettingsSnapshotPayload payload) {
        for (final MachineSettings open : List.copyOf(OPEN)) {
            if (open.host.equals(payload.hostPos())) {
                open.data = payload;
                open.version++;
            }
        }
        /*
         * The rest of the look reaches the desktop by itself; the effects are switched in these windows, and one that
         * closed with its OK is gone by the time the computer answers.
         */
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null && desktop.host().equals(payload.hostPos())) {
            ActiveDesktop.applyLiveEffects(payload.effects());
        }
    }

    static void acceptMachine(final ThisPcPayload payload) {
        for (final MachineSettings open : List.copyOf(OPEN)) {
            if (open.host.equals(payload.host()) && !open.machine.equals(payload.machine())) {
                open.machine = payload.machine();
                open.version++;
            }
        }
    }

    /**
     * What the Mirror has newer. Only a listing that changes something counts as heard, so one the desktop asked for
     * leaves a field being typed in alone.
     */
    static void acceptUpdates(final UpdatePayloads.Listing payload) {
        final Map<String, UpdatePayloads.Update> byId = new HashMap<>();
        for (final UpdatePayloads.Update update : payload.rows()) {
            byId.put(update.program(), update);
        }
        for (final MachineSettings open : List.copyOf(OPEN)) {
            if (open.host.equals(payload.host()) && !byId.equals(open.updates)) {
                open.updates = Map.copyOf(byId);
                open.version++;
            }
        }
    }

    static void acceptAddress(final MachineAddressPayload payload) {
        for (final MachineSettings open : List.copyOf(OPEN)) {
            if (open.host.equals(payload.hostPos()) && !payload.equals(open.address)) {
                open.address = payload;
                open.version++;
            }
        }
    }

    static void acceptAccess(final RemotePayload.Access payload) {
        for (final MachineSettings open : List.copyOf(OPEN)) {
            if (open.host.equals(payload.host()) && !payload.equals(open.access)) {
                open.access = payload;
                open.version++;
            }
        }
    }

    /** The window came up, or came back: it is answered from now on. */
    void open() {
        OPEN.add(this);
        this.ask();
    }

    void close() {
        OPEN.remove(this);
    }

    /** Shows a machine that is nobody's, for a picture: no answer reaches it, and nothing it does goes anywhere. */
    void show(final SettingsSnapshotPayload snapshot) {
        this.example = true;
        OPEN.remove(this);
        this.data = snapshot;
        this.version++;
    }

    /** Asks for the settings, what the Mirror has newer, and the machine's parts. */
    void ask() {
        PacketDistributor.sendToServer(new RequestSettingsPayload(this.host));
        PacketDistributor.sendToServer(new UpdatePayloads.Ask(this.host));
        PacketDistributor.sendToServer(new RequestThisPcPayload(this.host));
    }

    /** On a face in the world the window asks its machine now and then, from near enough, for what it shows. */
    void look() {
        if (!this.example && OffscreenDesktop.drawingFace()
                && FaceReach.due(this.host, this.faceAskedAt, System.currentTimeMillis(), 0L)) {
            this.faceAskedAt = System.currentTimeMillis();
            this.ask();
        }
    }

    /** Asks for the addresses, once until {@link #forget} says the page that shows them was left. */
    void askAddress() {
        if (!this.addressAsked) {
            this.addressAsked = true;
            PacketDistributor.sendToServer(new MachineAddressPayload.Request(this.host));
        }
    }

    /**
     * Asks who may use the computer from another and who is on it now, again and again while a page shows it: somebody
     * sits down or leaves with the page open. A picture's and a face's are only looked at.
     */
    void askAccess() {
        if (!this.example && !OffscreenDesktop.drawingFace() && this.accessAsk.due()) {
            PacketDistributor.sendToServer(new RemotePayload.AccessAsk(this.host));
        }
    }

    /** The next visit to that page asks again. */
    void forget() {
        this.addressAsked = false;
    }

    IHostAddress host() {
        return this.host;
    }

    @Nullable
    IHostAddress monitor() {
        return this.monitor;
    }

    /** The settings as the server last told them, or null before it did. */
    @Nullable
    SettingsSnapshotPayload data() {
        return this.data;
    }

    ThisPcPayload.WireMachine machine() {
        return this.machine;
    }

    Map<String, UpdatePayloads.Update> updates() {
        return this.updates;
    }

    @Nullable
    MachineAddressPayload address() {
        return this.address;
    }

    @Nullable
    RemotePayload.Access access() {
        return this.access;
    }

    int version() {
        return this.version;
    }

    /** Whatever is drawn from it is to be drawn again. */
    void changed() {
        this.version++;
    }

    /** Has every change wait for an {@link #apply}, as a window with an OK and an Apply does. */
    void holdChanges() {
        this.waits = true;
    }

    /** Whether something was changed and waits. */
    boolean pending() {
        return !this.waiting.isEmpty() || !this.effectsWaiting.isEmpty();
    }

    /** Makes everything that waits, which goes on being shown as made until the server's answer has it too. */
    void apply() {
        this.waiting.forEach(this::send);
        this.effectsWaiting.forEach((name, on) -> this.send(EFFECT, name + (on ? " on" : " off")));
        this.waiting.clear();
        this.effectsWaiting.clear();
    }

    /** Lets go of everything that waits. */
    void letGo() {
        this.waiting.clear();
        this.effectsWaiting.clear();
        this.version++;
    }

    /** What was changed and waits, which whoever else has the window in front of them sees changed too. */
    void shares(final SharedFields fields) {
        fields.map("waiting", this.waiting)
                .words("effects", () -> this.effectsWaiting.entrySet().stream()
                        .map(one -> (one.getValue() ? '+' : '-') + one.getKey()).toList(), told -> {
                    this.effectsWaiting.clear();
                    for (final String each : told) {
                        if (!each.isEmpty()) {
                            this.effectsWaiting.put(each.substring(1), each.charAt(0) == '+');
                        }
                    }
                    this.version++;
                });
    }

    /** Changes a setting, at once or when it is applied. */
    void set(final String key, final String value) {
        if (this.waits) {
            this.waiting.put(key, value);
            this.version++;
        } else {
            this.send(key, value);
        }
    }

    /** Does something that is no setting of the window's to hold back: a folder shared, a program let in. */
    void act(final String key, final String value) {
        this.send(key, value);
    }

    String computerName() {
        return this.value(NAME, this.data == null ? "" : this.data.computerName());
    }

    String wallpaper() {
        return this.value(WALLPAPER, this.data == null ? "" : this.data.wallpaper());
    }

    int accent() {
        final String held = this.waiting.get(ACCENT);
        return held == null ? this.data == null ? 0 : this.data.accent() & 0xFFFFFF : Integer.parseInt(held, 16);
    }

    void setAccent(final int argb) {
        this.set(ACCENT, String.format(Locale.ROOT, "%06X", argb & 0xFFFFFF));
    }

    String theme() {
        return this.value(THEME, this.data == null ? "" : this.data.themePreset());
    }

    boolean halfDay() {
        return this.value(CLOCK, this.data != null && this.data.clock12h() ? HALF_DAY : WHOLE_DAY).equals(HALF_DAY);
    }

    boolean centred() {
        return this.value(TASKBAR, this.data == null || this.data.taskbarCentered() ? CENTER : LEFT).equals(CENTER);
    }

    boolean dark() {
        return this.flag(DARK, this.data != null && this.data.darkMode());
    }

    int brightness() {
        return this.number(BRIGHTNESS, this.data == null ? 100 : this.data.brightness());
    }

    /** How large the desktop is drawn, as a percentage: as set, or as large as this monitor's comes. */
    int scale() {
        final DesktopState shown = DesktopScreen.current();
        final int own = shown == null ? ComputerSettings.DEFAULT_SCALE : shown.view().defaultScale();
        final int set = this.number(SCALE, this.data == null ? 0 : this.data.guiScale());
        return set <= 0 ? own : set;
    }

    int volume() {
        return this.number(VOLUME, this.data == null ? 0 : this.data.sound().volume());
    }

    boolean muted() {
        return this.flag(MUTE, this.data != null && this.data.sound().muted());
    }

    String output() {
        return this.value(OUTPUT, this.data == null ? "" : this.data.sound().output());
    }

    /** How much of the system disk the network may use, in thousandths. */
    int netShare() {
        return this.number(NET_SHARE, this.data == null ? 0 : this.data.netshare());
    }

    boolean remoteAllowed() {
        return this.flag(REMOTE, this.data == null || this.data.remoteAllowed());
    }

    /** The effects as they are set, those switched and waiting among them. */
    DesktopEffects effects() {
        final DesktopEffects told = this.data == null ? DesktopEffects.ALL_ON : this.data.effects();
        if (this.effectsWaiting.isEmpty() && !this.waiting.containsKey(EFFECT_SPEED)) {
            return told;
        }
        final Set<String> off = new LinkedHashSet<>(told.off());
        this.effectsWaiting.forEach((name, on) -> {
            if (on) {
                off.remove(name);
            } else {
                off.add(name);
            }
        });
        return new DesktopEffects(List.copyOf(off), this.number(EFFECT_SPEED, told.speed()), told.basic());
    }

    /** Switches one effect, or all of a list. */
    void setEffects(final Collection<String> names, final boolean on) {
        for (final String name : names) {
            if (this.waits) {
                this.effectsWaiting.put(name, on);
            } else {
                this.send(EFFECT, name + (on ? " on" : " off"));
            }
        }
        this.version++;
    }

    /** What a Unix desktop wears: what waits, or what the desktop the window is on wears now. */
    UnixStyle unixStyle() {
        final String held = this.waiting.get(UNIX_STYLE);
        if (held != null) {
            return UnixStyle.parse(held);
        }
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null ? UnixStyle.DEFAULT : desktop.prefs().unixStyle();
    }

    /** Wears it, at once on the desktop the window is on, or when it is applied. */
    void setUnixStyle(final UnixStyle style) {
        final DesktopState desktop = DesktopScreen.current();
        if (this.waits || desktop == null || this.example) {
            this.set(UNIX_STYLE, style.encoded());
        } else {
            desktop.prefs().keepUnixStyle(style);
            this.version++;
        }
    }

    /** Whether the machine's processor is one of 64 bits. */
    boolean wideProcessor() {
        return ClientHosts.at(this.host) instanceof IOsHost here && here.processorBits() >= 64;
    }

    /** Takes a program off the machine and asks how things stand after it: the answers come in that order. */
    void uninstall(final String program) {
        if (this.example) {
            return;
        }
        PacketDistributor.sendToServer(new UninstallProgramPayload(this.host, program));
        PacketDistributor.sendToServer(new RequestSettingsPayload(this.host));
        PacketDistributor.sendToServer(new UpdatePayloads.Ask(this.host));
        ActiveDesktop.refreshActive();
    }

    /** Has the Mirror's newer version of some programs installed; it answers with what is left to update. */
    void update(final List<String> programs) {
        if (!this.example) {
            PacketDistributor.sendToServer(new UpdatePayloads.Apply(this.host, programs));
            ActiveDesktop.refreshActive();
        }
    }

    void setAddress(final boolean fixed, final List<String> typed) {
        if (!this.example) {
            PacketDistributor.sendToServer(new MachineAddressPayload.Set(this.host, fixed, typed.get(0), typed.get(1),
                    typed.get(2), typed.get(3)));
        }
    }

    void testSound() {
        if (!this.example) {
            PacketDistributor.sendToServer(new TestSoundPayload(this.host));
        }
    }

    /** Restarts into the firmware's setup, on the monitor the window is on. */
    void restartToFirmware() {
        if (this.monitor != null && !this.example) {
            PacketDistributor.sendToServer(new RequestFirmwarePayload(this.host, this.monitor));
        }
    }

    private String value(final String key, final String told) {
        return this.waiting.getOrDefault(key, told);
    }

    private boolean flag(final String key, final boolean told) {
        final String held = this.waiting.get(key);
        return held == null ? told : held.equals(ON);
    }

    private int number(final String key, final int told) {
        final String held = this.waiting.get(key);
        return held == null ? told : Integer.parseInt(held);
    }

    private void send(final String key, final String value) {
        if (!this.example) {
            PacketDistributor.sendToServer(new SetSettingPayload(this.host, key, value));
        }
    }
}
