/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.RenameComputerLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Rename this computer (computers/docs/design/internet.md): the two names a computer has, side by side. The name people
 * see, free, with spaces and accents, which may repeat; and the hostname the network knows, letters, digits and
 * hyphens, which says as it is typed whether another computer of the network holds it, and the full name it will
 * resolve as. Frames words it its way, the Unix desktops theirs, as GNOME's About does.
 *
 * <p>Its colours are {@code jsc:app/rename_computer}.
 */
@PaletteHolder
final class RenameComputerDialog {

    private final IHostAddress host;
    private final Runnable afterApply;
    private final Popup popup;
    private final TextField nameField;
    private final TextField hostField;
    private final Button ok;
    private final Button cancel;
    /* Which family words the dialog, and what it started from: the two names, the zone and the names taken. */
    private boolean frames = true;
    private String startName = "";
    private String startHost = "";
    private String zone = "";
    /* A set, as it is asked whether it holds what is typed on every frame the dialog is drawn. */
    private Set<String> taken = Set.of();

    private static final int NAME_MAX = 32;
    private static final float SMALL = 0.75f;
    /** A hostname free on the network in green, as R21 drew it, and one another computer holds in red. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/rename_computer",
            new Colours(0xFF2E8B3A, 0xFFC0392B));

    RenameComputerDialog(final IHostAddress host, final Runnable afterApply) {
        this.host = host;
        this.afterApply = afterApply;
        this.popup = new Popup(() -> GameText.resolve(ThisPcTexts.RENAME_TITLE), RenameComputerLayout.W,
                RenameComputerLayout.H).setLayouter(this::layout);
        this.nameField = popup.add(new TextField(NAME_MAX).setOnEnter(typed -> apply()));
        this.hostField = popup.add(new TextField(Hostnames.MOST).setOnEnter(typed -> apply()));
        this.ok = popup.add(new Button(() -> GameText.resolve(frames ? ThisPcTexts.RENAME_OK
                : ThisPcTexts.RENAME_UNIX_OK), this::apply).setPrimary(true));
        this.cancel = popup.add(new Button(GameText.resolve(ThisPcTexts.RENAME_CANCEL), popup::close));
    }

    // what the client tests read and click

    public int[] hostFieldCenter() {
        return isOpen() ? hostField.center() : new int[] {0, 0};
    }

    public int[] okCenter() {
        return isOpen() ? ok.center() : new int[] {0, 0};
    }

    /**
     * Opens the dialog on the computer's two names.
     *
     * @param framesWords whether Frames words it, rather than a Unix desktop
     * @param name        the name people see now
     * @param hostname    the hostname now
     * @param networkZone the network's zone, empty while the computer is on none
     * @param namesTaken  the hostnames the network's other computers hold
     */
    void open(final boolean framesWords, final String name, final String hostname, final String networkZone,
              final List<String> namesTaken) {
        this.frames = framesWords;
        this.startName = name;
        this.startHost = hostname;
        this.zone = networkZone;
        this.taken = Set.copyOf(namesTaken);
        nameField.set(name);
        hostField.set(hostname);
        popup.open();
        popup.focus(hostField);
        hostField.selectAll();
    }

    /** Whether the dialog is up; while it is, it takes every click and key of the window. */
    boolean isOpen() {
        return popup.isOpen();
    }

    Popup popup() {
        return popup;
    }

    /** Lets the names taken change while the dialog is up, as the network's answer comes in. */
    void takenNow(final String networkZone, final List<String> namesTaken) {
        this.zone = networkZone;
        this.taken = Set.copyOf(namesTaken);
    }

    /**
     * The dialog's words over its popup, drawn after it: each field's caption and rule, whether the hostname is free,
     * and the full name.
     */
    void renderWords(final GuiGraphics g, final Font font, final int text, final int dim) {
        final int good = PALETTE.get().free();
        final int bad = PALETTE.get().taken();
        final int x = popup.x() + RenameComputerLayout.PAD;
        final int top = popup.contentTop();
        final int w = popup.width() - 2 * RenameComputerLayout.PAD;
        Draw.text(g, font, GameText.resolve(frames ? ThisPcTexts.RENAME_NAME : ThisPcTexts.DEVICE_NAME), x,
                top + RenameComputerLayout.NAME_CAPTION_Y, dim);
        small(g, font, frames ? ThisPcTexts.RENAME_NAME_RULE : ThisPcTexts.RENAME_UNIX_NAME_RULE, x,
                top + RenameComputerLayout.NAME_RULE_Y, w, dim);
        Draw.text(g, font, GameText.resolve(frames ? ThisPcTexts.RENAME_HOST : ThisPcTexts.HOSTNAME_ROW), x,
                top + RenameComputerLayout.HOST_CAPTION_Y, dim);
        small(g, font, frames ? ThisPcTexts.RENAME_HOST_RULE : ThisPcTexts.RENAME_UNIX_HOST_RULE, x,
                top + RenameComputerLayout.HOST_RULE_Y, w, dim);
        final String typed = typedHost();
        final int statusY = top + RenameComputerLayout.STATUS_Y;
        switch (HostState.of(typed, startHost, taken)) {
            case AUTOMATIC -> small(g, font, ThisPcTexts.HOST_AUTOMATIC.text(), x, statusY, w, dim);
            case BAD -> small(g, font, ThisPcTexts.HOST_BAD.with(typed), x, statusY, w, bad);
            case TAKEN -> small(g, font, ThisPcTexts.HOST_TAKEN.with(typed), x, statusY, w, bad);
            case FREE -> small(g, font, ThisPcTexts.HOST_FREE.with(typed), x, statusY, w, good);
        }
        final String full = typed.isEmpty() || zone.isEmpty() ? typed : typed + "." + zone;
        if (!full.isEmpty()) {
            final String line = GameText.resolve((frames ? ThisPcTexts.RENAME_FULL : ThisPcTexts.RENAME_UNIX_FULL)
                    .with(full));
            Draw.text(g, font, font.plainSubstrByWidth(line, w), x, top + RenameComputerLayout.FULL_NAME_Y, text);
        }
        if (frames) {
            small(g, font, ThisPcTexts.RENAME_DNS.text(), x, top + RenameComputerLayout.DNS_NOTE_Y, w, dim);
        }
    }

    /* The hostname as typed, as the network takes it: in lower case, its ends trimmed. */
    private String typedHost() {
        return hostField.edit().strip().toLowerCase(Locale.ROOT);
    }

    /* Both names, each only when it changed; a hostname that is none keeps the dialog up to be corrected. */
    private void apply() {
        final String typed = typedHost();
        if (!typed.isEmpty() && !Hostnames.valid(typed)) {
            return;
        }
        final String name = nameField.edit().strip();
        if (!name.equals(startName)) {
            PacketDistributor.sendToServer(new SetSettingPayload(host, "name", name));
        }
        if (!typed.equals(startHost)) {
            PacketDistributor.sendToServer(new SetSettingPayload(host, "hostname", typed));
        }
        popup.close();
        afterApply.run();
    }

    /* Frames puts OK before Cancel; GNOME puts Cancel before its Rename. */
    private void layout(final Popup p) {
        final int x = p.x() + RenameComputerLayout.PAD;
        final int top = p.contentTop();
        final int w = p.width() - 2 * RenameComputerLayout.PAD;
        nameField.setBounds(x, top + RenameComputerLayout.NAME_FIELD_Y, w, RenameComputerLayout.FIELD_H);
        hostField.setBounds(x, top + RenameComputerLayout.HOST_FIELD_Y, w, RenameComputerLayout.FIELD_H);
        final int by = p.bottom() - RenameComputerLayout.BUTTON_H - RenameComputerLayout.PAD;
        final int right = p.right() - RenameComputerLayout.PAD - RenameComputerLayout.BUTTON_W;
        final int left = right - 4 - RenameComputerLayout.BUTTON_W;
        (frames ? ok : cancel).setBounds(left, by, RenameComputerLayout.BUTTON_W, RenameComputerLayout.BUTTON_H);
        (frames ? cancel : ok).setBounds(right, by, RenameComputerLayout.BUTTON_W, RenameComputerLayout.BUTTON_H);
    }

    private static void small(final GuiGraphics g, final Font font, final TextKey key, final int x, final int y,
                              final int w, final int colour) {
        small(g, font, key.text(), x, y, w, colour);
    }

    private static void small(final GuiGraphics g, final Font font, final Text text, final int x, final int y,
                              final int w, final int colour) {
        final String line = font.plainSubstrByWidth(GameText.resolve(text), Math.round(w / SMALL));
        Texts.scaled(g, font, line, x, y + 1, SMALL, colour);
    }

    /* What the hostname typed is: none (the system's own), not a hostname, another computer's, or free. */
    private enum HostState {
        AUTOMATIC,
        BAD,
        TAKEN,
        FREE;

        static HostState of(final String typed, final String started, final Set<String> taken) {
            if (typed.isEmpty()) {
                return AUTOMATIC;
            }
            if (!Hostnames.valid(typed)) {
                return BAD;
            }
            return !typed.equals(started) && taken.contains(typed) ? TAKEN : FREE;
        }
    }

    /** The dialog's own colours: the hostname free, and taken. */
    private record Colours(int free, int taken) {
    }
}
