/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.SettingsOutline;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.ThisPcPayload;
import dev.jstech.computers.operation.payload.desktop.MachineAddressPayload;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.operation.payload.program.UpdatePayloads;
import dev.jstech.computers.os.DesktopEffects;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The computer's settings (computers/docs/design/interface.md): Frames 95's Control Panel, GNOME's Settings, Quince OS
 * X's System Preferences. What there is to set is the same on every system; the way to it is the system's own
 * ({@link SettingsFace}), and so is how a page of it is laid out ({@link SettingsLook}).
 */
public final class SettingsApp extends SettingsWindow {

    private final SearchBox search = new SearchBox("find", SettingsTexts.FIND);
    private final SettingsFace face;
    /** What is open, or null on the window's own first page. */
    @Nullable
    private SettingsOutline.Entry entry;
    /** Which of its parts, for a face that shows one at a time. */
    private int part;
    /** What was opened last, in place or in a window of its own. */
    @Nullable
    private SettingsOutline.Entry last;
    private boolean closing;

    /** The subjects a menu, a notice or a tile opens the settings on, by what the page of each was always called. */
    public static final SettingsSubject PAGE_PERSONALIZE = SettingsSubject.LOOK;
    public static final SettingsSubject PAGE_SYSTEM = SettingsSubject.SYSTEM;
    public static final SettingsSubject PAGE_NETWORK = SettingsSubject.NETWORK;
    public static final SettingsSubject PAGE_ADDRESS = SettingsSubject.ADDRESS;
    public static final SettingsSubject PAGE_STORAGE = SettingsSubject.STORAGE;
    public static final SettingsSubject PAGE_DISPLAY = SettingsSubject.DISPLAY;
    public static final SettingsSubject PAGE_PROGRAMS = SettingsSubject.PROGRAMS;
    public static final SettingsSubject PAGE_SOUND = SettingsSubject.SOUND;
    public static final SettingsSubject PAGE_USERS = SettingsSubject.USERS;
    /* The smallest its window is made, in fifths of the size it opens at: under that its pages run into each other. */
    private static final int LEAST_OF_FIVE = 4;

    public SettingsApp(final IHostAddress host, @Nullable final IHostAddress monitor,
                       final ResourceLocation desktopId) {
        super(host, monitor, desktopId);
        this.face = SettingsFace.of(this);
        this.entry = this.face.hasHome() ? null : this.start();
    }

    /** Routes a computer's settings to every window open on it. */
    public static void accept(final SettingsSnapshotPayload payload) {
        MachineSettings.accept(payload);
    }

    /** The same of the machine's parts. */
    public static void acceptMachine(final ThisPcPayload payload) {
        MachineSettings.acceptMachine(payload);
    }

    /** What the Mirror has newer for a computer's programs. */
    public static void acceptUpdates(final UpdatePayloads.Listing payload) {
        MachineSettings.acceptUpdates(payload);
    }

    /** A computer's addresses. */
    public static void acceptAddress(final MachineAddressPayload payload) {
        MachineSettings.acceptAddress(payload);
    }

    /** Who may use a computer from another. */
    public static void acceptAccess(final RemotePayload.Access payload) {
        MachineSettings.acceptAccess(payload);
    }

    /** Opens on a subject instead of the window's first page. */
    public SettingsApp showPage(final SettingsSubject subject) {
        final SettingsOutline.Entry found = this.outline().holding(subject);
        if (found != null) {
            this.entry = found;
            this.part = this.face.partOf(found, subject);
            this.seek(subject);
        }
        return this;
    }

    /**
     * Opens Rename this computer as soon as the window knows both names, as the duplicate-name notice asks of a system
     * that keeps its rename here.
     */
    public SettingsApp renameWhenReady() {
        this.askRename();
        return this;
    }

    /** For a picture, the subject it is opened on, by its name. */
    @Override
    public void showExample(final String shown) {
        final SettingsSubject subject = SettingsSubject.byName(shown);
        if (subject != null) {
            this.showPage(subject);
        }
    }

    /** Whether each thing there is to set opens in a window of its own here. */
    boolean opensSheets() {
        return this.face.opensSheets();
    }

    /** Opens an entry on one of its parts, in place or in a window of its own by the system's way. */
    void open(final SettingsOutline.Entry to, final int which) {
        this.last = to;
        if (this.face.opensSheets()) {
            DesktopScreen.requestOpen(SettingsSheetApp.keyOf(to, this.outline()));
            return;
        }
        this.entry = to;
        this.part = which;
    }

    /** Closes the window, as its File menu does. */
    void shut() {
        this.closing = true;
    }

    /** Goes back to the window's first page. */
    void home() {
        if (this.face.hasHome()) {
            this.entry = null;
            this.part = 0;
        }
    }

    @Override
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.text("entry", () -> this.entry == null ? "" : this.entry.id(), told -> this.entry = this.outline()
                .entries().stream().filter(one -> one.id().equals(told)).findFirst()
                .orElse(this.face.hasHome() ? null : this.start()))
                .number("part", () -> this.part, told -> this.part = Math.max(0, told));
    }

    @Nullable
    SettingsOutline.Entry entry() {
        return this.entry;
    }

    int part() {
        return this.part;
    }

    @Nullable
    SettingsOutline.Entry last() {
        return this.last;
    }

    @Override
    SearchBox search() {
        return this.search;
    }

    /** What the window is on: the first subject of the entry that is open, or null on its first page. */
    @Nullable
    public SettingsSubject page() {
        return this.entry == null ? null : this.entry.parts().get(Math.min(this.part, this.entry.parts().size() - 1))
                .subject();
    }

    // what the client tests read and press; a point is {0, 0} while the window draws nothing of that name

    /** Where the way to a subject is: its entry in the list, its icon or its category. */
    public int[] navCenter(final SettingsSubject subject) {
        final SettingsOutline.Entry found = this.outline().holding(subject);
        return found == null ? new int[] {0, 0} : this.at("entry." + found.id());
    }

    /** Whether the window is on its own first page. */
    public boolean onHome() {
        return this.entry == null;
    }

    public int[] shareFieldCenter() {
        final int[] field = this.fieldPoint("share.path");
        return field == null ? new int[] {0, 0} : field;
    }

    public int[] shareForWritingCenter() {
        return this.at("share.to_write");
    }

    public int[] shareRowReadCenter(final int row) {
        return this.at("share." + row + ".read");
    }

    public int[] shareRowRemoveCenter(final int row) {
        return this.at("share." + row + ".remove");
    }

    /** The switch that lets the network's other computers run programs here. */
    public int[] remoteCenter() {
        return this.at("remote");
    }

    /** Where the box {@code index} is: 0 the address, 1 the prefix, 2 the gateway, 3 the DNS server. */
    public int[] addressFieldCenter(final int index) {
        final int[] field = this.fieldPoint("address." + index);
        return field == null ? new int[] {0, 0} : field;
    }

    public int[] addressApplyCenter() {
        return this.at("address.apply");
    }

    public int[] renameButtonCenter() {
        return this.at("rename");
    }

    public int[] testSoundCenter() {
        return this.at("test");
    }

    /** The computer's addresses as the window last heard them, or null before it did. */
    @Nullable
    public MachineAddressPayload addressShown() {
        return this.machine().address();
    }

    /** Whether the window heard who may use the screen from another computer. */
    public boolean accessKnown() {
        return this.machine().access() != null;
    }

    public boolean remoteAllowedShown() {
        return this.machine().remoteAllowed();
    }

    /** The folders shared, each as its path and mode. */
    public List<String> sharesShown() {
        final SettingsSnapshotPayload data = this.known();
        return data == null ? List.of() : data.shares().stream()
                .map(one -> one.path() + " " + (one.writable() ? "write" : "read")).toList();
    }

    /** How many updates the Mirror has for this computer's programs. */
    public int updatesShown() {
        return this.machine().updates().size();
    }

    /** The visual effects as they are set, or null before the machine told them. */
    @Nullable
    public DesktopEffects effectsShown() {
        return this.known() == null ? null : this.machine().effects();
    }

    @Override
    public String title() {
        if (this.outline() == SettingsOutline.FRAMES_95 || this.outline() == SettingsOutline.FRAMES_XP
                || this.outline() == SettingsOutline.FRAMES_7) {
            return PagePen.say(SettingsTexts.CONTROL_PANEL_TITLE);
        }
        if (this.outline() == SettingsOutline.QUINCE_9) {
            return PagePen.say(SettingsTexts.CONTROL_PANELS);
        }
        final String name = ProgramClient.nameOf("settings");
        return this.outline() == SettingsOutline.KDE && this.entry != null
                ? PagePen.say(this.entry.name()) + " - " + name : name;
    }

    @Override
    public boolean wantsToClose() {
        return this.closing;
    }

    @Override
    public int defaultWidth() {
        return this.face.size()[0];
    }

    @Override
    public int defaultHeight() {
        return this.face.size()[1];
    }

    @Override
    public int minWidth() {
        return this.face.size()[0] * LEAST_OF_FIVE / 5;
    }

    @Override
    public int minHeight() {
        return this.face.size()[1] * LEAST_OF_FIVE / 5;
    }

    @Override
    public boolean fillsWindow() {
        return this.outline() == SettingsOutline.GNOME || this.outline() == SettingsOutline.KDE
                || this.outline() == SettingsOutline.QUINCE_OS;
    }

    @Override
    public boolean renderTitleBar(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                                  final int end, final int mx, final int my) {
        return this.face.title(this.pen(g, font, mx, my), x, y, width, end);
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        this.face.draw(pen, x, y, w, h);
    }

    /** What the window opens on where it has no page of its own to open on: how the desktop looks. */
    private SettingsOutline.Entry start() {
        final SettingsOutline.Entry look = this.outline().holding(SettingsSubject.LOOK);
        final SettingsOutline.Entry walls = this.outline().holding(SettingsSubject.BACKGROUND);
        return look != null ? look : walls != null ? walls : this.outline().entries().getFirst();
    }
}
