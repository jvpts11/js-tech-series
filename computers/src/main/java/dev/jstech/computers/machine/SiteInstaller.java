/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.service.ServiceFiles;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.vm.program.ProgramEntry;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Virtual Studio's Install as Service for a Blazar site (computers/docs/design/internet.md): the site built on the
 * computer the studio runs on is copied to a server of its network, set up there as a service the server's own way,
 * a systemd unit on Linux held to its memory limit, an entry of Frames' services list, and started; what was done is
 * said line by line, as the studio's output shows it.
 */
@TextHolder
public final class SiteInstaller {

    static final TextKey INSTALLING = TextKey.of("jsc.site_install.installing",
            "Installing %s on %s as the service %s...");
    static final TextKey COPIED = TextKey.of("jsc.site_install.copied", "Copied to %s (%s KB)");
    static final TextKey SERVICE = TextKey.of("jsc.site_install.service", "Service %s: %s, %s, %s MB");
    static final TextKey AUTOMATIC = TextKey.of("jsc.site_install.automatic", "Automatic");
    static final TextKey MANUAL = TextKey.of("jsc.site_install.manual", "Manual");
    static final TextKey RESTARTS = TextKey.of("jsc.site_install.restarts", "restarts when it falls");
    static final TextKey STAYS_DOWN = TextKey.of("jsc.site_install.stays_down", "stays down when it falls");
    static final TextKey STARTED = TextKey.of("jsc.site_install.started", "Started. Listening on 0.0.0.0:%s.");
    static final TextKey STARTED_SECURE = TextKey.of("jsc.site_install.started_secure",
            "Started. Listening on 0.0.0.0:%s with the network's certificate.");
    static final TextKey NOT_STARTED = TextKey.of("jsc.site_install.not_started",
            "Set up, not started: start it from the server's services.");
    static final TextKey NOT_KEPT = TextKey.of("jsc.site_install.not_kept",
            "%s is not a service yet: %s keeps as many services as it can. Remove one and install again.");
    static final TextKey NAME_TAKEN = TextKey.of("jsc.site_install.name_taken",
            "%s is not a service yet: %s has a service of its own by that name. Give the site another name.");
    static final TextKey ANSWERS = TextKey.of("jsc.site_install.answers", "%s answers.");
    static final TextKey PORT_TAKEN = TextKey.of("jsc.site_install.port_taken",
            "Port %s is taken here by %s: give the site another port, or stop what holds it.");
    static final TextKey NO_NETWORK = TextKey.of("jsc.site_install.no_network",
            "This computer is on no network, so it has no server to install on.");
    static final TextKey NO_SERVER = TextKey.of("jsc.site_install.no_server",
            "No computer of this network answers to %s.");
    static final TextKey NO_BUILD = TextKey.of("jsc.site_install.no_build", "Build the site first: %s is not there.");
    static final TextKey NO_SERVICES = TextKey.of("jsc.site_install.no_services",
            "%s runs no system that keeps services this way: install on a Linux or a Frames server.");
    static final TextKey NOT_WRITTEN = TextKey.of("jsc.site_install.not_written", "Could not write %s: %s");
    static final TextKey BAD_NAME = TextKey.of("jsc.site_install.bad_name",
            "A service's name takes letters, digits, dots, dashes and underscores: %s will not do.");

    private static final String SRV = "/srv/";
    private static final String SERVICES = "C:\\Services\\";
    private static final int KB = 1024;

    private SiteInstaller() {
    }

    /**
     * Installs the site built at {@code built} on {@code dev} on the server {@code server} of its network, as asked;
     * what was done, and whether it all was. The studio runs on a server in a rack as on a computer that is its own
     * block, so {@code dev} is either.
     */
    public static Installed install(final ServerLevel level, final IOsHost dev, final Request request) {
        final List<Text> lines = new ArrayList<>();
        if (!ServiceUnit.validName(request.name())) {
            lines.add(BAD_NAME.with(request.name()));
            return new Installed(lines, false);
        }
        final NetworkUuid network = dev.networkUuid();
        if (network == null) {
            lines.add(NO_NETWORK.text());
            return new Installed(lines, false);
        }
        // Any computer of the network may serve: a machine, a server in a rack, or a guest of one.
        final Optional<NetworkHosts.Host> target = HostIndex.hostnameOf(level, network, request.server())
                .filter(host -> host.osHost().isPresent());
        if (target.isEmpty()) {
            lines.add(NO_SERVER.with(request.server()));
            return new Installed(lines, false);
        }
        final IOsHost server = target.get().osHost().orElseThrow();
        final OsDef system = server.installedOs();
        final Platform platform = system == null ? null : system.platform();
        if (platform != Platform.LINUX && platform != Platform.FRAMES
                || !(dev instanceof IComputerTerminalHost devTerminal)) {
            lines.add(NO_SERVICES.with(request.server()));
            return new Installed(lines, false);
        }
        final ServerCliComputer from = new ServerCliComputer(devTerminal, level);
        final ICliComputer.FsResult read = from.readFile(shellPath(from, request.built()));
        if (!read.ok()) {
            lines.add(NO_BUILD.with(request.built()));
            return new Installed(lines, false);
        }
        final String listing = read.message().english();
        final String file = MachineListing.builtSite(request.name());
        lines.add(INSTALLING.with(file, request.server(), request.name()));
        return new Installed(lines, target.get().inShell(level, to -> copyAndServe(server, platform, to, listing,
                file, request, lines)).orElse(false));
    }

    /* Copies the built site onto the server through its own shell, then sets it up as a service there. */
    private static boolean copyAndServe(final IOsHost server, final Platform platform, final ServerCliComputer to,
                                        final String listing, final String file, final Request request,
                                        final List<Text> lines) {
        final String folder = platform == Platform.LINUX ? SRV + request.name() : SERVICES + request.name();
        final String separator = platform == Platform.LINUX ? "/" : "\\";
        final String path = folder + separator + file;
        to.makeDir(platform == Platform.LINUX ? "/srv" : "C:\\Services");
        to.makeDir(folder);
        final ICliComputer.FsResult written = to.writeMade(path, listing);
        if (!written.ok()) {
            lines.add(NOT_WRITTEN.with(path, written.message()));
            return false;
        }
        lines.add(COPIED.with(path, Math.max(1, listing.length() / KB)));
        return serve(server, platform, to, path, request, request.start(), lines);
    }

    /**
     * Sets the site written at {@code path} on {@code server} up as a service the server's own way, a systemd unit on
     * Linux, a script of OpenRC's on Gentoo, an entry of Frames' services list, and starts it now when
     * {@code startNow}, saying so in {@code lines}; whether all of it was done.
     */
    static boolean serve(final IOsHost server, final Platform platform,
                         final ServerCliComputer to, final String path, final Request request, final boolean startNow,
                         final List<Text> lines) {
        // Another program answering at that port would go on answering, and the new site never be seen.
        final String holder = portHolder(server, request);
        if (holder != null) {
            lines.add(PORT_TAKEN.with(request.port(), holder));
            return false;
        }
        final List<String> args = new ArrayList<>(List.of("--port", String.valueOf(request.port())));
        if (request.https()) {
            args.add("--https");
        }
        final ServiceUnit.Startup startup = request.start() ? ServiceUnit.Startup.AUTOMATIC
                : ServiceUnit.Startup.MANUAL;
        final ServiceUnit.Restart restart = request.restart() ? ServiceUnit.Restart.ALWAYS : ServiceUnit.Restart.NO;
        final ServiceReport.Outcome kept;
        final ServiceUnit asked = new ServiceUnit(request.name(), request.shownAs(), path, args, restart, 0, startup,
                request.limitMb());
        if (platform == Platform.LINUX) {
            final boolean openRc = SystemProcesses.openRc(platform, to.packageManager());
            final String unitPath = openRc ? ServiceFiles.INIT_DIR + request.name()
                    : ServiceFiles.SYSTEMD_DIR + request.name() + ServiceFiles.UNIT_SUFFIX;
            final ICliComputer.FsResult unit = to.writeFile(unitPath,
                    openRc ? ServiceFiles.openRcScript(asked) : unitText(request, path, args));
            if (!unit.ok()) {
                lines.add(NOT_WRITTEN.with(unitPath, unit.message()));
                return false;
            }
            ServiceRunner.reload(server);
            kept = ServiceRunner.setStartup(server, request.name(), startup);
        } else {
            kept = ServiceRunner.define(server, asked);
        }
        // A server keeps so many services: past them the site is on its disk and is no service of it.
        if (kept != ServiceReport.Outcome.DONE) {
            lines.add((kept == ServiceReport.Outcome.TAKEN ? NAME_TAKEN : NOT_KEPT)
                    .with(request.name(), request.server()));
            return false;
        }
        lines.add(SERVICE.with(request.name(), (request.start() ? AUTOMATIC : MANUAL).text(),
                (request.restart() ? RESTARTS : STAYS_DOWN).text(), request.limitMb()));
        if (!startNow) {
            lines.add(NOT_STARTED.text());
            return true;
        }
        // Restarted rather than started: one already up goes on with the program it was started with, not this build.
        final boolean started = ServiceRunner.restart(server, request.name()) == ServiceReport.Outcome.DONE;
        if (!started) {
            lines.add(NOT_STARTED.text());
            return false;
        }
        lines.add(request.https() ? STARTED_SECURE.with(request.port()) : STARTED.with(request.port()));
        lines.add(ANSWERS.with((request.https() ? "https://" : "http://") + request.server().toLowerCase(Locale.ROOT)
                + "/"));
        return true;
    }

    /**
     * What Install as Service asks: the site built, by its path on the studio's computer, the server by its hostname,
     * the service's name and the name it is shown as, the port it listens on and whether over HTTPS, its memory limit,
     * whether it starts with the server and is started again when it falls.
     */
    public record Request(String built, String server, String name, String shownAs, int port, boolean https,
                          int limitMb, boolean start, boolean restart) {
    }

    /** What was done, line by line, and whether all of it was. */
    public record Installed(List<Text> lines, boolean ok) {
    }

    /* The program on {@code server} that has the port asked for open, by its file's name; null when none but itself. */
    @Nullable
    private static String portHolder(final IOsHost server, final Request request) {
        final MachinePrograms programs = server.programs();
        if (programs == null) {
            return null;
        }
        final String own = MachineListing.builtSite(request.name());
        for (final MachinePrograms.OpenPort open : programs.openPorts()) {
            final ProgramEntry<IMachineRuntime> holder = open.datagrams() || open.port() != request.port() ? null
                    : programs.byId(open.program());
            // Set up again over itself, the site there now is stopped and started anew.
            if (holder != null && !holder.file().equals(own)) {
                return holder.file();
            }
        }
        return null;
    }

    /* The site's systemd unit: its line in the lists, the program with its port, its restart, its memory limit. */
    private static String unitText(final Request request, final String path, final List<String> args) {
        return "[Unit]\nDescription=" + request.shownAs() + "\n\n[Service]\nExecStart=" + path + " "
                + String.join(" ", args) + "\nRestart=" + (request.restart() ? "always" : "no") + "\nMemoryMax="
                + request.limitMb() + "M\n\n[Install]\nWantedBy=multi-user.target\n";
    }

    /* A path as the studio names it, inside the folder its drive starts at, written as the shell writes one. */
    private static String shellPath(final ServerCliComputer shell, final String path) {
        final String separator = shell.shellFamily() == ShellFamily.DOS ? "\\" : "/";
        final StringBuilder out = new StringBuilder();
        for (final String part : path.replace('\\', '/').split("/")) {
            if (!part.isEmpty()) {
                out.append(separator).append(part);
            }
        }
        return out.toString();
    }
}
