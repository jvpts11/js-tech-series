/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.RemoteTabLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * System Properties' Remote tab (computers/docs/design/programs.md): whether the computer takes remote connections,
 * who may connect, whether its screen is shared over VNC, and who is on it now. Nothing is written until OK, as in the
 * real dialog; Cancel leaves it as it was.
 */
@TextHolder
final class RemoteTabPage {

    private final IHostAddress host;
    private final Runnable close;
    private final TextField users = new TextField(RemotePayload.MOST_TEXT);
    @Nullable
    private RemotePayload.Access access;
    private boolean allow;
    private boolean vnc;
    private boolean onlyThese;
    /* Whether OK was pressed with only some users chosen and none of them named, which the page says. */
    private boolean unnamed;
    /* Once the player changes anything, an answer arriving later does not undo it. */
    private boolean edited;
    private int left;
    private int top;
    private int width;

    static final TextKey REMOTE_TITLE = TextKey.of("jsc.system_properties.remote.title", "Remote Desktop");
    static final TextKey ALLOW = TextKey.of("jsc.system_properties.remote.allow",
            "Allow remote connections to this computer");
    static final TextKey HINT = TextKey.of("jsc.system_properties.remote.hint",
            "On by itself on servers, so a rack server with no screen can always be reached; off by itself on"
                    + " desktops and notebooks.");
    static final TextKey WHO = TextKey.of("jsc.system_properties.remote.who", "Who may connect:");
    static final TextKey ANYONE = TextKey.of("jsc.system_properties.remote.anyone", "Anyone on %s");
    static final TextKey ANYONE_HERE = TextKey.of("jsc.system_properties.remote.anyone_here",
            "Anyone on its network");
    static final TextKey ANYONE_SUB = TextKey.of("jsc.system_properties.remote.anyone_sub",
            "and its federated networks, by port 3389");
    static final TextKey ONLY_SUB = TextKey.of("jsc.system_properties.remote.only_sub",
            "only these users, by name, with commas between");
    static final TextKey NO_NAMES = TextKey.of("jsc.system_properties.remote.no_names",
            "Type at least one name, or choose Anyone.");
    static final TextKey VNC_TITLE = TextKey.of("jsc.system_properties.remote.vnc_title", "Screen sharing (VNC)");
    static final TextKey VNC = TextKey.of("jsc.system_properties.remote.vnc",
            "Share this screen: both see and use the same screen");
    static final TextKey NOW_NONE = TextKey.of("jsc.system_properties.remote.now_none", "Now: no one is connected");
    static final TextKey NOW_ONE = TextKey.of("jsc.system_properties.remote.now_one",
            "Now: 1 session, %s from %s since %s");
    static final TextKey NOW_MANY = TextKey.of("jsc.system_properties.remote.now_many",
            "Now: %s sessions, the first %s from %s since %s");
    static final TextKey OK = TextKey.of("jsc.system_properties.remote.ok", "OK");
    static final TextKey CANCEL = TextKey.of("jsc.system_properties.remote.cancel", "Cancel");

    RemoteTabPage(final IHostAddress host, final Runnable close) {
        this.host = host;
        this.close = close;
        users.setOnEdit(() -> {
            edited = true;
            onlyThese = true;
            unnamed = false;
        });
    }

    /** Asks the computer how it stands. */
    void ask() {
        PacketDistributor.sendToServer(new RemotePayload.AccessAsk(host));
    }

    /** How the computer stands, as it answered. */
    void accept(final RemotePayload.Access payload) {
        if (!payload.host().equals(host)) {
            return;
        }
        this.access = payload;
        if (!edited) {
            allow = payload.allow();
            vnc = payload.vnc();
            onlyThese = !payload.users().isEmpty();
            users.sync(String.join(", ", payload.users()));
        }
    }

    /** Whether the computer's answer has come, for the client tests. */
    boolean answered() {
        return access != null;
    }

    /** Puts the tab's boxes, field and buttons on {@code page}, laid out from {@code (x, y)}. */
    void build(final Panel page, final int x, final int y, final int w, final int h) {
        page.add(new Checkbox(() -> GameText.resolve(ALLOW), () -> allow, () -> {
            allow = !allow;
            edited = true;
        })).setBoxSize(RemoteTabLayout.CHECK).setBounds(x, y + RemoteTabLayout.ALLOW_Y, w, RemoteTabLayout.CHECK);
        page.add(users).setBounds(x + RemoteTabLayout.FIELD_X + 8, y + RemoteTabLayout.ONLY_Y + 1,
                w - RemoteTabLayout.FIELD_X - 12, RemoteTabLayout.FIELD_H);
        page.add(new Checkbox(() -> GameText.resolve(VNC), () -> vnc, () -> {
            vnc = !vnc;
            edited = true;
        })).setBoxSize(RemoteTabLayout.CHECK).setBounds(x, y + RemoteTabLayout.VNC_Y, w, RemoteTabLayout.CHECK);
        page.add(new Button(GameText.resolve(OK), this::confirm).setPrimary(true)).setBounds(
                x + RemoteTabLayout.buttonX(w, 1), y + RemoteTabLayout.buttonY(h), RemoteTabLayout.BUTTON_W,
                RemoteTabLayout.BUTTON_H);
        page.add(new Button(GameText.resolve(CANCEL), close)).setBounds(x + RemoteTabLayout.buttonX(w, 0),
                y + RemoteTabLayout.buttonY(h), RemoteTabLayout.BUTTON_W, RemoteTabLayout.BUTTON_H);
    }

    /** Draws the tab's words and its two rows of who may connect. */
    void draw(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y, final int w) {
        this.left = x;
        this.top = y;
        this.width = w;
        title(g, font, skin, GameText.resolve(REMOTE_TITLE), x, y, w);
        final List<FormattedCharSequence> hint = font.split(GameText.component(HINT), w - 14);
        for (int line = 0; line < hint.size() && line < RemoteTabLayout.HINT_LINES; line++) {
            Draw.text(g, font, hint.get(line), x + 14, y + RemoteTabLayout.HINT_Y + line * RemoteTabLayout.LINE,
                    skin.dim());
        }
        Draw.text(g, font, GameText.resolve(WHO), x, y + RemoteTabLayout.WHO_Y, skin.text());
        final String network = access == null || access.network().isEmpty() ? GameText.resolve(ANYONE_HERE)
                : GameText.resolve(ANYONE.with(access.network()));
        row(g, skin, x, y + RemoteTabLayout.ROW_Y, w, RemoteTabLayout.ROW_H, !onlyThese);
        Draw.text(g, font, Texts.clip(font, network, w - 8), x + 4, y + RemoteTabLayout.ROW_Y + 2, skin.text());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(ANYONE_SUB), w - 8), x + 4,
                y + RemoteTabLayout.ROW_Y + 11, skin.dim());
        row(g, skin, x, y + RemoteTabLayout.ONLY_Y, w, RemoteTabLayout.ONLY_H, onlyThese);
        Draw.text(g, font, Texts.clip(font, GameText.resolve(unnamed ? NO_NAMES : ONLY_SUB), w - 12),
                x + RemoteTabLayout.FIELD_X + 8, y + RemoteTabLayout.ONLY_Y + 2 + RemoteTabLayout.FIELD_H,
                unnamed ? skin.text() : skin.dim());
        title(g, font, skin, GameText.resolve(VNC_TITLE), x, y + RemoteTabLayout.VNC_TITLE_Y, w);
        Draw.text(g, font, Texts.clip(font, now(), w), x, y + RemoteTabLayout.NOW_Y, skin.accent());
    }

    /** A click on the page: on a row of who may connect, that row is chosen. */
    void click(final double mouseX, final double mouseY) {
        if (mouseX < left || mouseX >= left + width) {
            return;
        }
        if (mouseY >= top + RemoteTabLayout.ROW_Y && mouseY < top + RemoteTabLayout.ROW_Y + RemoteTabLayout.ROW_H) {
            onlyThese = false;
            unnamed = false;
            edited = true;
        } else if (mouseY >= top + RemoteTabLayout.ONLY_Y
                && mouseY < top + RemoteTabLayout.ONLY_Y + RemoteTabLayout.ONLY_H) {
            onlyThese = true;
            edited = true;
        }
    }

    /** Ticks Allow and OKs, for the client tests. */
    void allowAndConfirm() {
        allow = true;
        edited = true;
        confirm();
    }

    /*
     * OK: written to the computer, then the window closes. With only some users chosen and none named the window stays
     * and says so: a computer told of no names lets in anyone, which is the other choice.
     */
    private void confirm() {
        if (onlyThese && names().isEmpty()) {
            unnamed = true;
            return;
        }
        PacketDistributor.sendToServer(new RemotePayload.SetAccess(host, allow, onlyThese ? names() : List.of(), vnc));
        close.run();
    }

    /* The names typed in the field, without blanks. */
    private List<String> names() {
        final List<String> out = new ArrayList<>();
        for (final String name : users.edit().split(",")) {
            final String trimmed = name.strip();
            if (!trimmed.isEmpty() && out.size() < RemotePayload.MOST_USERS) {
                out.add(trimmed);
            }
        }
        return out;
    }

    /* Who is on the computer now, as the tab's last line says it. */
    private String now() {
        if (access == null || access.sessions().isEmpty()) {
            return GameText.resolve(NOW_NONE);
        }
        final RemotePayload.SessionLine first = access.sessions().getFirst();
        final String since = String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(first.since()),
                GameCalendar.minuteOf(first.since()));
        return access.sessions().size() == 1 ? GameText.resolve(NOW_ONE.with(first.who(), first.from(), since))
                : GameText.resolve(NOW_MANY.with(access.sessions().size(), first.who(), first.from(), since));
    }

    /* A section's title with a rule running after it, as the dialog groups its boxes. */
    private static void title(final GuiGraphics g, final Font font, final OsSkin skin, final String words,
                              final int x, final int y, final int w) {
        Draw.text(g, font, words, x, y, skin.text());
        final int after = x + font.width(words) + 4;
        if (after < x + w) {
            g.fill(after, y + 4, x + w, y + 5, skin.edge());
        }
    }

    /* A row of who may connect, filled when it is the one chosen. */
    private static void row(final GuiGraphics g, final OsSkin skin, final int x, final int y, final int w,
                            final int h, final boolean chosen) {
        if (chosen) {
            g.fill(x, y, x + w, y + h, skin.listSelect());
        }
        Draw.outline(g, x, y, w, h, skin.edge());
    }
}
