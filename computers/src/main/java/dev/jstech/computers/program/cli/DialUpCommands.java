/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.dialup.DialerFiles;
import dev.jstech.computers.dialup.ModemReading;
import dev.jstech.computers.dialup.TelephoneNumbers;
import dev.jstech.computers.os.Platform;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

/**
 * The dialers of the Unix systems (computers/docs/design/internet.md): on Linux wvdial dials what /etc/wvdial.conf
 * says, poff hangs up and pppd answers; on the BSDs ppp dials a label of /etc/ppp/ppp.conf and pppctl hangs up. Each
 * prints what the real one prints; the call shakes hands in the background, as a dialer sent to the background does.
 */
@TextHolder
final class DialUpCommands {

    static final TextKey CARRIER_WAIT = TextKey.of("jsc.cli.dialup.carrier_wait",
            "--> The call goes on in the background while the modems agree; %s hangs up.");

    private DialUpCommands() {
    }

    static List<ICliCommand> all() {
        return List.of(new Wvdial(), new Poff(), new Pppd(), new Ppp(), new Pppctl());
    }

    /* The file at {@code path}, or empty when it cannot be read. */
    private static Optional<String> read(final ICliComputer computer, final String path) {
        final ICliComputer.FsResult file = computer.readFile(PosixPath.typed(computer, path));
        return file.ok() ? Optional.of(file.message().english()) : Optional.empty();
    }

    /*
     * The entry a dialer dials, checked as the real one checks before it touches the line: its file, the entry in it,
     * a modem, and a number to dial; empty, once it has said which was missing.
     */
    private static Optional<DialerFiles.Dialer> ready(final CliContext ctx, final String path,
                                                      final Function<String, Optional<DialerFiles.Dialer>> entry,
                                                      final Refusals said) {
        final Optional<String> conf = read(ctx.computer(), path);
        final Optional<DialerFiles.Dialer> dialer = conf.flatMap(entry);
        final Text missing = conf.isEmpty() ? said.noFile() : dialer.isEmpty() ? said.noEntry()
                : !ctx.computer().modemReading().present() ? said.noModem()
                : !TelephoneNumbers.valid(dialer.get().phone()) ? said.noNumber() : null;
        if (missing != null) {
            ctx.out().error(missing);
            return Optional.empty();
        }
        return dialer;
    }

    /* What a dialer says when it cannot dial: no file, no such entry in it, no modem, no number in the entry. */
    private record Refusals(Text noFile, Text noEntry, Text noModem, Text noNumber) {
    }

    /** Linux's wvdial: dials the number /etc/wvdial.conf gives, its Defaults section or the one named. */
    @TextHolder
    static final class Wvdial implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dialup.wvdial.summary",
                "dial another network's modem with what /etc/wvdial.conf says");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.dialup.wvdial.about", "Reads /etc/wvdial.conf:"
                + " the [Dialer Defaults] section, or the [Dialer name] section named, read over the defaults, with"
                + " Phone = the number to dial, Username = and Password = what to sign in with. It initialises the"
                + " modem, dials, and leaves the call to come up in the background; while it lasts, the two networks"
                + " are federated at the modem's speed. poff hangs up.");
        private static final TextKey VERSION = TextKey.of("jsc.cli.dialup.wvdial.version",
                "--> WvDial: Internet dialer version 1.61");
        private static final TextKey NO_CONF = TextKey.of("jsc.cli.dialup.wvdial.no_conf",
                "--> Cannot open config file /etc/wvdial.conf: No such file or directory");
        private static final TextKey NO_SECTION = TextKey.of("jsc.cli.dialup.wvdial.no_section",
                "--> Cannot get information for section [Dialer %s]: no such section in /etc/wvdial.conf");
        private static final TextKey NO_MODEM = TextKey.of("jsc.cli.dialup.wvdial.no_modem",
                "--> Cannot open /dev/modem: No such file or directory");
        private static final TextKey NO_PHONE = TextKey.of("jsc.cli.dialup.wvdial.no_phone",
                "--> Configuration does not specify a valid phone number.");
        private static final TextKey INITIALIZING = TextKey.of("jsc.cli.dialup.wvdial.initializing",
                "--> Initializing modem.");
        private static final TextKey SENDING = TextKey.of("jsc.cli.dialup.wvdial.sending", "--> Sending: %s");
        private static final TextKey INITIALIZED = TextKey.of("jsc.cli.dialup.wvdial.initialized",
                "--> Modem initialized.");
        private static final TextKey WAITING = TextKey.of("jsc.cli.dialup.wvdial.waiting",
                "--> Waiting for carrier.");

        @Override public String name() {
            return "wvdial";
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("[section]");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            final String section = ctx.argCount() > 0 ? ctx.arg(0) : DialerFiles.DEFAULTS;
            ctx.out().line(VERSION);
            final Optional<DialerFiles.Dialer> dialer = ready(ctx, DialerFiles.WVDIAL_CONF,
                    conf -> DialerFiles.wvdial(conf, section),
                    new Refusals(NO_CONF.text(), NO_SECTION.with(section), NO_MODEM.text(), NO_PHONE.text()));
            if (dialer.isEmpty()) {
                return;
            }
            ctx.out().line(INITIALIZING);
            ctx.out().line(SENDING.with("ATZ"));
            ctx.out().line("ATZ");
            ctx.out().line("OK");
            ctx.out().line(SENDING.with("ATQ0 V1 E1 S0=0 &C1 &D2 +FCLASS=0"));
            ctx.out().line("OK");
            ctx.out().line(INITIALIZED);
            ctx.out().line(SENDING.with("ATDT" + dialer.get().phone()));
            ctx.out().line(WAITING);
            final Optional<Text> refused = c.dialOut(dialer.get().phone(), dialer.get().password());
            if (refused.isPresent()) {
                ctx.out().error(refused.get());
                return;
            }
            ctx.out().line(CARRIER_WAIT.with("poff"));
        }
    }

    /** Linux's poff: hangs up the call; with -a, the modem stops answering too. */
    @TextHolder
    static final class Poff implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dialup.poff.summary",
                "hang up the modem's call; -a stops it answering too");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.dialup.poff.about", "Ends the call the modem is in,"
                + " dialled with wvdial or answered by pppd, and with it the federation it made. With -a the modem"
                + " also stops answering, as stopping every pppd does.");
        private static final TextKey NONE = TextKey.of("jsc.cli.dialup.poff.none",
                "No pppd is running.  None stopped.");

        @Override public String name() {
            return "poff";
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("[-a]");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            final boolean all = ctx.argCount() > 0 && ctx.arg(0).equals("-a");
            final boolean answering = all && c.modemReading().answering();
            if (answering) {
                c.setAnswering(false, null);
            }
            if (!c.hangUpCall() && !answering) {
                ctx.out().line(NONE);
            }
        }
    }

    /** Linux's pppd, answering: {@code pppd passive} waits for calls, with {@code password} the one callers give. */
    @TextHolder
    static final class Pppd implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dialup.pppd.summary",
                "answer the modem's calls: pppd passive [password word]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.dialup.pppd.about", "pppd passive leaves the modem"
                + " waiting for calls: a caller's network that gives the password (with password word; any caller"
                + " without one) is federated with this one while the call lasts, and may see this network's items,"
                + " take and send them and call its servers. poff -a stops answering.");
        private static final TextKey STARTED = TextKey.of("jsc.cli.dialup.pppd.started",
                "pppd 2.4.9 started by root, uid 0");
        private static final TextKey WAITING = TextKey.of("jsc.cli.dialup.pppd.waiting",
                "Waiting for a call on %s, which answers at %s");
        private static final TextKey NO_MODEM = TextKey.of("jsc.cli.dialup.pppd.no_modem",
                "pppd: Failed to open /dev/ttyS1: No such file or directory");
        private static final TextKey BAD_OPTION = TextKey.of("jsc.cli.dialup.pppd.bad_option",
                "pppd: unrecognized option '%s'");

        @Override public String name() {
            return "pppd";
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("passive [password word]");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            String password = "";
            boolean passive = false;
            for (int i = 0; i < ctx.argCount(); i++) {
                final String word = ctx.arg(i);
                if (word.equals("passive")) {
                    passive = true;
                } else if (word.equals("password") && i + 1 < ctx.argCount()) {
                    password = ctx.arg(++i);
                } else {
                    ctx.out().error(BAD_OPTION.with(word));
                    return;
                }
            }
            if (!passive) {
                ctx.out().error(Text.literal("usage: pppd " + usage().english()));
                return;
            }
            final ModemReading modem = c.modemReading();
            if (!modem.present()) {
                ctx.out().error(NO_MODEM);
                return;
            }
            c.setAnswering(true, password);
            ctx.out().line(STARTED);
            ctx.out().line(WAITING.with("/dev/tty" + port(modem), modem.number()));
        }

        /* The device Linux names the modem's serial port by: COM2 is ttyS1. */
        private static String port(final ModemReading modem) {
            final String digits = modem.port().replaceAll("[^0-9]", "");
            return digits.isEmpty() ? "S0" : "S" + (Integer.parseInt(digits) - 1);
        }
    }

    /** The BSDs' ppp: {@code ppp -background label} dials the label of /etc/ppp/ppp.conf. */
    @TextHolder
    static final class Ppp implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dialup.ppp.summary",
                "dial another network's modem with a label of /etc/ppp/ppp.conf");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.dialup.ppp.about", "ppp -background label reads"
                + " that label of /etc/ppp/ppp.conf, read over the default label: set phone the number, set authname"
                + " and set authkey what to sign in with. It dials and leaves the call to come up in the background;"
                + " while it lasts, the two networks are federated at the modem's speed. pppctl /var/run/ppp quit"
                + " hangs up.");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dialup.ppp.usage", "usage: ppp [-auto | -foreground"
                + " | -background | -direct | -dedicated | -ddial | -interactive] [-nat] [-quiet] [-unit N] [system"
                + " ...]");
        private static final TextKey BACKGROUND = TextKey.of("jsc.cli.dialup.ppp.background",
                "Working in background mode");
        private static final TextKey INTERFACE = TextKey.of("jsc.cli.dialup.ppp.interface", "Using interface: tun0");
        private static final TextKey NO_CONF = TextKey.of("jsc.cli.dialup.ppp.no_conf",
                "Warning: /etc/ppp/ppp.conf: No such file or directory");
        private static final TextKey NO_LABEL = TextKey.of("jsc.cli.dialup.ppp.no_label",
                "Warning: %s: label not found.");
        private static final TextKey NO_MODEM = TextKey.of("jsc.cli.dialup.ppp.no_modem",
                "Warning: Cannot open /dev/cuau0: No such file or directory");
        private static final TextKey NO_PHONE = TextKey.of("jsc.cli.dialup.ppp.no_phone",
                "Warning: %s: no phone number set.");
        private static final TextKey FAILED = TextKey.of("jsc.cli.dialup.ppp.failed", "Child failed (errdead)");

        @Override public String name() {
            return "ppp";
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FREEBSD, Platform.NETBSD, Platform.OPENBSD);
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("-background label");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            if (ctx.argCount() < 2 || !ctx.arg(0).toLowerCase(Locale.ROOT).equals("-background")) {
                ctx.out().error(USAGE);
                return;
            }
            final String label = ctx.arg(1);
            final Optional<DialerFiles.Dialer> dialer = ready(ctx, DialerFiles.PPP_CONF,
                    conf -> DialerFiles.ppp(conf, label),
                    new Refusals(NO_CONF.text(), NO_LABEL.with(label), NO_MODEM.text(), NO_PHONE.with(label)));
            if (dialer.isEmpty()) {
                return;
            }
            ctx.out().line(BACKGROUND);
            ctx.out().line(INTERFACE);
            final Optional<Text> refused = c.dialOut(dialer.get().phone(), dialer.get().password());
            if (refused.isPresent()) {
                ctx.out().error(refused.get());
                ctx.out().error(FAILED);
                return;
            }
            ctx.out().line(CARRIER_WAIT.with("pppctl /var/run/ppp quit"));
        }
    }

    /** The BSDs' pppctl: talks to the running ppp; {@code quit} or {@code close} hangs up, {@code show} tells. */
    @TextHolder
    static final class Pppctl implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dialup.pppctl.summary",
                "hang up or ask about the call ppp dialled");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.dialup.pppctl.about", "pppctl /var/run/ppp quit"
                + " (or close) hangs up the call ppp dialled, and with it the federation; pppctl /var/run/ppp show"
                + " says whom the modem is talking to and at what speed.");
        private static final TextKey NOT_RUNNING = TextKey.of("jsc.cli.dialup.pppctl.not_running",
                "Failed to connect to %s: No such file or directory");
        private static final TextKey SHOW = TextKey.of("jsc.cli.dialup.pppctl.show", "%s: %s at %s bps to %s");
        private static final TextKey OPENING = TextKey.of("jsc.cli.dialup.pppctl.opening", "opening");
        private static final TextKey OPENED = TextKey.of("jsc.cli.dialup.pppctl.opened", "opened");

        @Override public String name() {
            return "pppctl";
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FREEBSD, Platform.NETBSD, Platform.OPENBSD);
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("socket quit|close|show");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            if (ctx.argCount() < 2) {
                ctx.out().error(Text.literal("usage: pppctl " + usage().english()));
                return;
            }
            final ModemReading modem = c.modemReading();
            if (!modem.inCall()) {
                ctx.out().error(NOT_RUNNING.with(ctx.arg(0)));
                return;
            }
            switch (ctx.arg(1).toLowerCase(Locale.ROOT)) {
                case "quit", "close" -> c.hangUpCall();
                case "show" -> ctx.out().line(SHOW.with(modem.modem(), (modem.up() ? OPENED : OPENING).text(),
                        String.format(Locale.ROOT, "%,d", modem.bps()), modem.farName()));
                default -> ctx.out().error(Text.literal("usage: pppctl " + usage().english()));
            }
        }
    }
}
