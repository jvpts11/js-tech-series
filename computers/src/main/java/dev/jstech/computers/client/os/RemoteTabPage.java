/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * System Properties' Remote tab (computers/docs/design/programs.md): whether the computer takes remote connections,
 * who may connect, whether its screen is shared over VNC, and who is on it now. Nothing is written until OK or Apply,
 * as in the real dialog; Cancel leaves it as it was.
 */
@TextHolder
final class RemoteTabPage {

    private final MachineSettings machine;
    /** How the computer stood when the tab was last filled from it. */
    @Nullable
    private RemotePayload.Access access;
    /** The field the names are typed in, once it was drawn. */
    @Nullable
    private TextField users;
    /** The names as the computer told them, or as they were last typed. */
    private String names = "";
    private boolean allow;
    private boolean vnc;
    private boolean onlyThese;
    /** Whether OK was pressed with only some users chosen and none of them named, which the page says. */
    private boolean unnamed;
    /** Once the player changes anything, an answer arriving later does not undo it. */
    private boolean edited;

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
            "The networks federated with it count too, by port 3389.");
    static final TextKey ONLY = TextKey.of("jsc.system_properties.remote.only", "Only these users:");
    static final TextKey ONLY_SUB = TextKey.of("jsc.system_properties.remote.only_sub",
            "names, with commas between");
    static final TextKey NO_NAMES = TextKey.of("jsc.system_properties.remote.no_names",
            "Type at least one name, or choose Anyone.");
    static final TextKey VNC_TITLE = TextKey.of("jsc.system_properties.remote.vnc_title", "Screen sharing (VNC)");
    static final TextKey VNC = TextKey.of("jsc.system_properties.remote.vnc", "Share this screen");
    static final TextKey VNC_TOLD = TextKey.of("jsc.system_properties.remote.vnc_told",
            "Both see and use the same screen.");
    static final TextKey NOW_NONE = TextKey.of("jsc.system_properties.remote.now_none", "Now: no one is connected");
    static final TextKey NOW_ONE = TextKey.of("jsc.system_properties.remote.now_one",
            "Now: 1 session, %s from %s since %s");
    static final TextKey NOW_MANY = TextKey.of("jsc.system_properties.remote.now_many",
            "Now: %s sessions, the first %s from %s since %s");

    RemoteTabPage(final MachineSettings machine) {
        this.machine = machine;
    }

    /** Whether something was changed that OK or Apply would write. */
    boolean edited() {
        return this.edited || this.users != null && !this.users.edit().equals(this.names);
    }

    /** Fills the tab's page. */
    void draw(final SettingsPage page) {
        this.machine.askAccess();
        this.take(this.machine.access());
        page.head(PagePen.say(REMOTE_TITLE));
        page.flip("remote.allow", PagePen.say(ALLOW), PagePen.say(HINT), this.allow, on -> {
            this.allow = on;
            this.edited = true;
        });
        page.space(4);
        final String network = this.access == null || this.access.network().isEmpty() ? PagePen.say(ANYONE_HERE)
                : PagePen.say(ANYONE.with(this.access.network()));
        page.pick("remote.who", PagePen.say(WHO), null, List.of(network, PagePen.say(ONLY)), this.onlyThese ? 1 : 0,
                to -> {
                    this.onlyThese = to == 1;
                    this.unnamed = false;
                    this.edited = true;
                });
        this.users = page.field("remote.users", "", this.names, PagePen.say(ONLY_SUB), RemotePayload.MOST_TEXT,
                this.onlyThese, typed -> {
                    this.names = typed;
                    this.unnamed = false;
                    this.edited = true;
                });
        if (this.unnamed) {
            page.say(PagePen.say(NO_NAMES));
        } else if (!this.onlyThese) {
            page.note(PagePen.say(ANYONE_SUB));
        }
        page.space(5);
        page.head(PagePen.say(VNC_TITLE));
        page.flip("remote.vnc", PagePen.say(VNC), PagePen.say(VNC_TOLD), this.vnc, on -> {
            this.vnc = on;
            this.edited = true;
        });
        page.space(4);
        page.say(this.now());
    }

    /**
     * Writes what was chosen to the computer; whether it could. With only some users chosen and none named it says so
     * and writes nothing: a computer told of no names lets in anyone, which is the other choice.
     */
    boolean write() {
        final List<String> named = this.named();
        if (this.onlyThese && named.isEmpty()) {
            this.unnamed = true;
            return false;
        }
        PacketDistributor.sendToServer(new RemotePayload.SetAccess(this.machine.host(), this.allow,
                this.onlyThese ? named : List.of(), this.vnc));
        this.names = String.join(", ", named);
        this.unnamed = false;
        this.edited = false;
        return true;
    }

    /** What the computer answered, kept back while the player is in the middle of changing it. */
    private void take(@Nullable final RemotePayload.Access told) {
        if (told == null || told.equals(this.access)) {
            return;
        }
        this.access = told;
        if (!this.edited()) {
            this.allow = told.allow();
            this.vnc = told.vnc();
            this.onlyThese = !told.users().isEmpty();
            this.names = String.join(", ", told.users());
        }
    }

    /** The names typed, without blanks. */
    private List<String> named() {
        final List<String> out = new ArrayList<>();
        for (final String name : (this.users == null ? this.names : this.users.edit()).split(",")) {
            final String trimmed = name.strip();
            if (!trimmed.isEmpty() && out.size() < RemotePayload.MOST_USERS) {
                out.add(trimmed);
            }
        }
        return out;
    }

    /** Who is on the computer now, as the tab's last line says it. */
    private String now() {
        if (this.access == null || this.access.sessions().isEmpty()) {
            return PagePen.say(NOW_NONE);
        }
        final RemotePayload.SessionLine first = this.access.sessions().getFirst();
        final String since = String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(first.since()),
                GameCalendar.minuteOf(first.since()));
        return this.access.sessions().size() == 1
                ? PagePen.say(NOW_ONE.with(first.who(), first.from(), since))
                : PagePen.say(NOW_MANY.with(this.access.sessions().size(), first.who(), first.from(), since));
    }
}
