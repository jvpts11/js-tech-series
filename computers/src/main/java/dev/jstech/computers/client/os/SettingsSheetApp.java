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
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * One thing to set in a window of its own, its parts in tabs, as Frames 95 and XP opened each icon of their Control
 * Panel and Quince OS 9 each of its control panels. On the Frames what is changed waits for the OK or the Apply at the
 * foot; Quince's panels changed things as they were pressed.
 */
public final class SettingsSheetApp extends SettingsWindow {

    private final SettingsOutline.Entry entry;
    private int tab;
    private boolean closing;

    /** What the windows of the settings' sheets are known by, before the name of each. */
    static final String KEY = "jsc:settings/";
    /** The Frames' own window about the machine, which their System icon opens. */
    private static final String SYSTEM_PROPERTIES = "jsc:system_properties";
    private static final ResourceLocation ICON = ResourceLocation.parse("jsc:settings");

    SettingsSheetApp(final IHostAddress host, @Nullable final IHostAddress monitor, final ResourceLocation desktopId,
                     final String entry) {
        super(host, monitor, desktopId);
        this.entry = this.outline().entries().stream().filter(one -> one.id().equals(entry)).findFirst()
                .orElse(this.outline().entries().getFirst());
        if (this.waits()) {
            this.machine().holdChanges();
        }
    }

    /** The window an entry of a folder of icons opens in. */
    static String keyOf(final SettingsOutline.Entry entry, final SettingsOutline outline) {
        return outline != SettingsOutline.QUINCE_9 && entry.indexOf(SettingsSubject.SYSTEM) == 0 ? SYSTEM_PROPERTIES
                : KEY + entry.id();
    }

    /** Turns to the tab of a subject. */
    SettingsSheetApp showTab(final SettingsSubject subject) {
        final int at = parts(this.entry).stream().map(SettingsOutline.Part::subject).toList().indexOf(subject);
        this.tab = Math.max(0, at);
        return this;
    }

    /** For a picture, the tab it is turned to, by the name of its subject. */
    @Override
    public void showExample(final String shown) {
        final SettingsSubject subject = SettingsSubject.byName(shown);
        if (subject != null) {
            this.showTab(subject);
        }
    }

    @Override
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.number("tab", () -> this.tab, told -> this.tab = Math.clamp(told, 0, parts(this.entry).size() - 1));
    }

    /** The subject of the tab that is up. */
    public SettingsSubject showing() {
        final List<SettingsOutline.Part> parts = parts(this.entry);
        return parts.get(Math.min(this.tab, parts.size() - 1)).subject();
    }

    @Override
    public String title() {
        final String name = PagePen.say(this.entry.name());
        return this.outline() == SettingsOutline.QUINCE_9 ? name
                : PagePen.say(SettingsTexts.PROPERTIES_OF.with(name));
    }

    @Override
    public ResourceLocation iconId() {
        return ICON;
    }

    @Override
    public int defaultWidth() {
        return this.outline() == SettingsOutline.QUINCE_9 ? 308 : 250;
    }

    @Override
    public int defaultHeight() {
        return this.outline() == SettingsOutline.QUINCE_9 ? 200 : 246;
    }

    @Override
    public int minWidth() {
        return 210;
    }

    @Override
    public int minHeight() {
        return 150;
    }

    @Override
    public boolean wantsToClose() {
        return this.closing;
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        final List<SettingsOutline.Part> parts = parts(this.entry);
        final int chosen = Math.min(this.tab, parts.size() - 1);
        final int foot = this.waits() ? SheetFrame.FOOT_H : SheetFrame.EDGE;
        final int top = SheetFrame.tabs(pen, x, y, w, h - foot, parts.stream().map(part -> new SheetFrame.Tab(
                part.subject().serializedName(), PagePen.say(part.name()))).toList(), chosen, to -> this.tab = to);
        final int tall = y + h - foot - top;
        final SettingsSubject subject = parts.get(chosen).subject();
        if (subject == SettingsSubject.BACKGROUND) {
            SettingsWalls.draw(pen, this, x + 10, top + 8, w - 20, tall - 14);
        } else {
            this.page(pen, x + 10, top + 6, w - 18, tall - 10, this.entry.id() + "." + chosen, "",
                    List.of(parts.get(chosen)), false);
        }
        if (this.waits()) {
            SheetFrame.keys(pen, x, y + h, w, () -> {
                this.machine().apply();
                this.closing = true;
            }, () -> {
                this.machine().letGo();
                this.closing = true;
            }, this.machine().pending() ? this.machine()::apply : null);
        }
    }

    private boolean waits() {
        return this.outline() == SettingsOutline.FRAMES_95 || this.outline() == SettingsOutline.FRAMES_XP;
    }
}
