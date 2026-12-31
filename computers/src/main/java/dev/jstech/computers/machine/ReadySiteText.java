/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.tty.TtyScript;
import dev.jstech.computers.sigma.blazar.ReadySite;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;

/**
 * A ready-made website's Setup asked in text, for a server with no desktop to show its window on: the port, the folder,
 * whether it runs as a service and whether it comes with its sample content, one question after the other with what an
 * empty answer means in brackets, then what the window's Install does (computers/docs/design/internet.md).
 */
@TextHolder
public final class ReadySiteText {

    private static final TextKey HEAD = TextKey.of("jsc.site_setup.text.head", "%s Setup");
    private static final TextKey PORT = TextKey.of("jsc.site_setup.text.port", "Port [80]: ");
    private static final TextKey FOLDER = TextKey.of("jsc.site_setup.text.folder", "Folder [%s]: ");
    private static final TextKey SERVICE = TextKey.of("jsc.site_setup.text.service",
            "Start it with the server, and again when it falls [Y/n]: ");
    private static final TextKey SAMPLE = TextKey.of("jsc.site_setup.text.sample",
            "Put its sample content in it [Y/n]: ");
    private static final TextKey NOT_A_PORT = TextKey.of("jsc.site_setup.text.not_a_port",
            "%s is not a port: a number from 1 to 65535");
    private static final int DEFAULT_PORT = 80;
    private static final int MOST_PORT = 65_535;
    private static final String NO = "n";

    private ReadySiteText() {
    }

    /** The questions for {@code site}, called {@code name}, on {@code server}, and what their answers come to. */
    public static TtyScript of(final ServerLevel level, final NetworkHosts.Host server, final ReadySite site,
                               final String name) {
        return TtyScript.script().say(new CliLine(HEAD.with(name), CliStyle.ACCENT))
                .then(port(level, server, site, name)).done();
    }

    private static TtyScript port(final ServerLevel level, final NetworkHosts.Host server, final ReadySite site,
                                  final String name) {
        return TtyScript.script().ask(CliLine.plain(PORT.text()), typed -> {
            final int port = portOf(typed.strip());
            if (port <= 0) {
                return TtyScript.script().say(new CliLine(NOT_A_PORT.with(typed.strip()), CliStyle.ERROR))
                        .then(port(level, server, site, name)).done();
            }
            return folder(level, server, site, name, port);
        }).done();
    }

    private static TtyScript folder(final ServerLevel level, final NetworkHosts.Host server, final ReadySite site,
                                    final String name, final int port) {
        // Only a Unix has no desktop to show the window on, so the folder it goes in is a Unix one.
        final String usual = ReadySiteSetup.defaultFolder(site, true);
        return TtyScript.script().ask(CliLine.plain(FOLDER.with(usual)), typed -> {
            final String folder = typed.isBlank() ? usual : typed.strip();
            return yesOrNo(SERVICE, service -> site.sampleCounts().isEmpty()
                    ? put(level, server, new ReadySiteSetup.Request(site, name, port, folder, service, false))
                    : yesOrNo(SAMPLE, sample -> put(level, server,
                            new ReadySiteSetup.Request(site, name, port, folder, service, sample))));
        }).done();
    }

    /* A question answered yes by anything but a no, and what comes after its answer. */
    private static TtyScript yesOrNo(final TextKey question, final Function<Boolean, TtyScript> then) {
        return TtyScript.script().ask(CliLine.plain(question.text()),
                typed -> then.apply(!typed.strip().toLowerCase(Locale.ROOT).startsWith(NO))).done();
    }

    /* Puts the site up, and what was done line by line, the last in red when it stopped there. */
    private static TtyScript put(final ServerLevel level, final NetworkHosts.Host server,
                                 final ReadySiteSetup.Request request) {
        final ReadySiteSetup.Done done = ReadySiteSetup.install(level, server, request);
        final List<CliLine> lines = new ArrayList<>();
        for (int i = 0; i < done.lines().size(); i++) {
            final Text line = done.lines().get(i);
            final boolean last = i == done.lines().size() - 1;
            lines.add(new CliLine(line, !last ? CliStyle.DIM : done.ok() ? CliStyle.OK : CliStyle.ERROR));
        }
        return TtyScript.script().sayAll(lines).done();
    }

    /* The port typed, the usual one for nothing typed, or 0 for what is no port. */
    private static int portOf(final String typed) {
        if (typed.isEmpty()) {
            return DEFAULT_PORT;
        }
        if (typed.length() > 5 || !typed.chars().allMatch(Character::isDigit)) {
            return 0;
        }
        final int port = Integer.parseInt(typed);
        return port > MOST_PORT ? 0 : port;
    }
}
