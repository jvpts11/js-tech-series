/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.StudioInstallLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.SiteInstallPayload;
import dev.jstech.computers.sigma.blazar.SiteWeight;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Virtual Studio's Install as Service, under its Project menu for a Blazar Web App (computers/docs/design/internet.md):
 * the server of the network to put the site on, the service's name and the name it is shown as, what it listens on,
 * its memory limit and how many sessions that holds, whether it starts with the server and is started again when it
 * falls. Install sends it all to the machine, and what the machine did comes back into the studio's output.
 */
@TextHolder
public final class VirtualStudioInstall {

    private final IHostAddress host;
    private final VirtualStudioBuild build;
    private final Popup popup = new Popup(() -> GameText.resolve(TITLE), StudioInstallLayout.WIDTH,
            StudioInstallLayout.HEIGHT).setLayouter(this::layout);
    private final Label[] labels = new Label[StudioInstallLayout.ROWS];
    private final Button server;
    private final TextField name = new TextField(32);
    private final TextField shown = new TextField(64);
    private final Button listen;
    private final Button limit;
    private final Label note;
    private final Button start;
    private final Button restart;
    private final Button install;
    private final Button cancel;
    private List<String> servers = List.of();
    private int serverAt;
    private int listenAt;
    private int limitAt = DEFAULT_LIMIT;
    private boolean startWith = true;
    private boolean restartIt = true;
    private String built = "";
    private int siteBytes;

    static final TextKey TITLE = TextKey.of("jsc.virtual_studio.install.title", "Install as Service");
    static final TextKey MENU = TextKey.of("jsc.virtual_studio.install.menu", "Install as Service...");
    static final TextKey SERVER = TextKey.of("jsc.virtual_studio.install.server", "Server");
    static final TextKey NAME = TextKey.of("jsc.virtual_studio.install.name", "Service name");
    static final TextKey SHOWN = TextKey.of("jsc.virtual_studio.install.shown", "Shown as");
    static final TextKey LISTEN = TextKey.of("jsc.virtual_studio.install.listen", "Listen on");
    static final TextKey LIMIT = TextKey.of("jsc.virtual_studio.install.limit", "Memory limit");
    static final TextKey NO_SERVERS = TextKey.of("jsc.virtual_studio.install.no_servers",
            "No Linux or Frames computer on the network");
    static final TextKey HTTP = TextKey.of("jsc.virtual_studio.install.http", "%s, http");
    static final TextKey HTTPS = TextKey.of("jsc.virtual_studio.install.https", "%s, https, the network's certificate");
    static final TextKey MB = TextKey.of("jsc.virtual_studio.install.mb", "%s MB");
    static final TextKey HOLDS = TextKey.of("jsc.virtual_studio.install.holds",
            "%s sessions of %s MB; the next gets 503");
    static final TextKey NOT_BUILT = TextKey.of("jsc.virtual_studio.install.not_built",
            "Build the site first, to weigh its sessions.");
    static final TextKey START = TextKey.of("jsc.virtual_studio.install.start", "Start with the server");
    static final TextKey RESTART = TextKey.of("jsc.virtual_studio.install.restart", "Restart it when it falls");
    static final TextKey ON = TextKey.of("jsc.virtual_studio.install.on", "[x] %s");
    static final TextKey OFF = TextKey.of("jsc.virtual_studio.install.off", "[ ] %s");
    static final TextKey INSTALL = TextKey.of("jsc.virtual_studio.install.install", "Install");
    static final TextKey CANCEL = TextKey.of("jsc.virtual_studio.install.cancel", "Cancel");

    /* The ports a site is offered on, and whether each is HTTPS. */
    private static final int[] PORTS = {80, 443, 8080};
    private static final boolean[] SECURE = {false, true, false};
    private static final int[] LIMITS = {128, 256, 512, 1024, 2048};
    private static final int DEFAULT_LIMIT = 2;
    private static final TextKey[] LABELS = {SERVER, NAME, SHOWN, LISTEN, LIMIT};
    /* The dialog that asked last, which the machine's answers come back to. */
    @Nullable
    private static VirtualStudioInstall asking;

    VirtualStudioInstall(final IHostAddress host, final VirtualStudioBuild build) {
        this.host = host;
        this.build = build;
        for (int row = 0; row < labels.length; row++) {
            final TextKey key = LABELS[row];
            labels[row] = popup.add(new Label(() -> GameText.resolve(key), Label.Tone.DIM));
        }
        this.server = popup.add(new Button(this::serverText, this::nextServer));
        popup.add(name);
        popup.add(shown);
        this.listen = popup.add(new Button(this::listenText, () -> listenAt = (listenAt + 1) % PORTS.length));
        this.limit = popup.add(new Button(this::limitText, () -> limitAt = (limitAt + 1) % LIMITS.length));
        this.note = popup.add(new Label(this::noteText, Label.Tone.DIM));
        this.start = popup.add(new Button(() -> choice(START, startWith), () -> startWith = !startWith));
        this.restart = popup.add(new Button(() -> choice(RESTART, restartIt), () -> restartIt = !restartIt));
        this.install = popup.add(new Button(() -> GameText.resolve(INSTALL), this::install));
        this.cancel = popup.add(new Button(() -> GameText.resolve(CANCEL), popup::close));
    }

    /** Opens the window for the site {@code project}, built at {@code builtPath} to {@code builtBytes} bytes. */
    void show(final String project, final String builtPath, final int builtBytes) {
        name.set(project.toLowerCase(Locale.ROOT).replace(' ', '-'));
        shown.set(project);
        built = builtPath;
        siteBytes = builtBytes;
        servers = List.of();
        serverAt = 0;
        asking = this;
        PacketDistributor.sendToServer(new SiteInstallPayload.ServersRequest(host));
        popup.open();
    }

    Popup popup() {
        return popup;
    }

    boolean isOpen() {
        return popup.isOpen();
    }

    /** The network's servers came: the first is chosen. */
    public static void acceptServers(final SiteInstallPayload.Servers payload) {
        final VirtualStudioInstall dialog = asking;
        if (dialog != null && dialog.host.equals(payload.hostPos())) {
            dialog.servers = payload.names();
            dialog.serverAt = 0;
        }
    }

    /** What the machine did with the install, into the studio's output. */
    public static void acceptResult(final SiteInstallPayload.Result payload) {
        final VirtualStudioInstall dialog = asking;
        if (dialog == null || !dialog.host.equals(payload.hostPos())) {
            return;
        }
        final List<Text> lines = payload.lines();
        for (int i = 0; i < lines.size(); i++) {
            final boolean last = i == lines.size() - 1;
            dialog.build.print(lines.get(i), !last ? VirtualStudioBuild.Tone.PLAIN
                    : payload.ok() ? VirtualStudioBuild.Tone.SUCCEEDED : VirtualStudioBuild.Tone.FAILED);
        }
    }

    private void install() {
        if (servers.isEmpty() || name.edit().isBlank()) {
            return;
        }
        PacketDistributor.sendToServer(new SiteInstallPayload(host, built, servers.get(serverAt), name.edit().strip(),
                shown.edit().isBlank() ? name.edit().strip() : shown.edit().strip(), PORTS[listenAt],
                SECURE[listenAt], LIMITS[limitAt], startWith, restartIt));
        popup.close();
    }

    private void nextServer() {
        if (!servers.isEmpty()) {
            serverAt = (serverAt + 1) % servers.size();
        }
    }

    private String serverText() {
        return servers.isEmpty() ? GameText.resolve(NO_SERVERS) : servers.get(serverAt);
    }

    private String listenText() {
        final String port = String.valueOf(PORTS[listenAt]);
        return GameText.resolve(SECURE[listenAt] ? HTTPS.with(port) : HTTP.with(port));
    }

    private String limitText() {
        return GameText.resolve(MB.with(LIMITS[limitAt]));
    }

    /* How many sessions the limit holds, by what a session of the site weighs. */
    private String noteText() {
        if (siteBytes <= 0) {
            return GameText.resolve(NOT_BUILT);
        }
        final SiteWeight weight = SiteWeight.of(siteBytes);
        return GameText.resolve(HOLDS.with(weight.capacity(LIMITS[limitAt]), weight.sessionMb()));
    }

    private static String choice(final TextKey label, final boolean on) {
        return GameText.resolve((on ? ON : OFF).with(GameText.resolve(label)));
    }

    /* The window's pieces where its layout puts them. */
    private void layout(final Popup p) {
        final int x = p.x();
        final int y = p.y();
        for (int row = 0; row < labels.length; row++) {
            labels[row].setBounds(x + StudioInstallLayout.PAD, y + StudioInstallLayout.rowY(row) + 2,
                    StudioInstallLayout.LABEL_W, StudioInstallLayout.BOX_H);
        }
        final int fx = x + StudioInstallLayout.FIELD_X;
        final int fw = StudioInstallLayout.FIELD_W;
        final int h = StudioInstallLayout.BOX_H;
        server.setBounds(fx, y + StudioInstallLayout.rowY(StudioInstallLayout.SERVER), fw, h);
        name.setBounds(fx, y + StudioInstallLayout.rowY(StudioInstallLayout.NAME), fw, h);
        shown.setBounds(fx, y + StudioInstallLayout.rowY(StudioInstallLayout.SHOWN), fw, h);
        listen.setBounds(fx, y + StudioInstallLayout.rowY(StudioInstallLayout.LISTEN), fw, h);
        limit.setBounds(fx, y + StudioInstallLayout.rowY(StudioInstallLayout.LIMIT), fw, h);
        note.setBounds(x + StudioInstallLayout.NOTE_X, y + StudioInstallLayout.NOTE_Y, StudioInstallLayout.NOTE_W, h);
        start.setBounds(fx, y + StudioInstallLayout.START_Y, StudioInstallLayout.CHOICE_W, h);
        restart.setBounds(fx, y + StudioInstallLayout.RESTART_Y, StudioInstallLayout.CHOICE_W, h);
        install.setBounds(x + StudioInstallLayout.installX(), y + StudioInstallLayout.BUTTON_Y,
                StudioInstallLayout.BUTTON_W, h);
        install.setEnabled(!servers.isEmpty());
        cancel.setBounds(x + StudioInstallLayout.cancelX(), y + StudioInstallLayout.BUTTON_Y,
                StudioInstallLayout.BUTTON_W, h);
    }
}
