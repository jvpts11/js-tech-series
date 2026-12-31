/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.api.language.IProgrammingLanguage.SourceText;
import dev.jstech.computers.internet.DnsRecord;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.OwnDomain;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.edit.project.ProjectFile;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.sigma.blazar.BlazarBuild;
import dev.jstech.computers.sigma.blazar.ReadySite;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.server.level.ServerLevel;

/**
 * A ready-made website's Setup (computers/docs/design/internet.md), run on the server it goes on: the site's pages,
 * its data and its entry are written into the folder asked for, with a Virtual Studio project beside them so they
 * can be edited as Blazar, the site is built there, and it is set up as a service the server's own way and started.
 * The address it answers at is the server's name on its network, unless the network's DNS gives the server a name of
 * its own.
 */
@TextHolder
public final class ReadySiteSetup {

    static final TextKey NOT_A_SERVER = TextKey.of("jsc.site_setup.not_a_server",
            "Setup puts a site on a Linux or a Frames server, which keep services: this computer runs neither.");
    static final TextKey NO_FOLDER = TextKey.of("jsc.site_setup.no_folder",
            "Choose a folder of its own for the site: %s will not do.");
    static final TextKey WROTE = TextKey.of("jsc.site_setup.wrote", "Wrote the site's %s files to %s");
    static final TextKey NOT_BUILT = TextKey.of("jsc.site_setup.not_built", "The site did not build: %s");
    static final TextKey BUILT = TextKey.of("jsc.site_setup.built", "Built %s (%s KB)");
    static final TextKey STARTED_ONCE = TextKey.of("jsc.site_setup.started_once",
            "Started. It stops with the server: start it again from the server's services.");

    /** The memory limit a ready-made site is set up with, a modest server's share. */
    public static final int LIMIT_MB = 512;
    private static final int KB = 1024;
    /* The folder beside the site's own files that what its visitors write is kept in. */
    private static final String KEPT = "kept";

    private ReadySiteSetup() {
    }

    /**
     * The address {@code server} answers at on its network: a name of a domain of the network's DNS that points to
     * it, else its hostname; empty when it is on no network.
     */
    public static String address(final ServerLevel level, final NetworkHosts.Host server) {
        final NetworkUuid network = server.machineHost().map(IOsHost::networkUuid).orElse(null);
        final String hostname = server.hostname();
        if (network == null || hostname.isEmpty()) {
            return "";
        }
        for (final OwnDomain domain : Domains.of(level.getServer(), network)) {
            for (final DnsRecord record : domain.records()) {
                if (record.type() == DnsRecord.Type.CNAME && record.target().equalsIgnoreCase(hostname)) {
                    return "@".equals(record.name()) ? domain.name() : record.name() + "." + domain.name();
                }
            }
        }
        return hostname.toLowerCase(Locale.ROOT);
    }

    /**
     * Puts {@code request}'s site on {@code server}, any computer of the network (a machine, a server in a rack, a
     * guest), as asked; what was done, and where the site answers.
     */
    public static Done install(final ServerLevel level, final NetworkHosts.Host server, final Request request) {
        final List<Text> lines = new ArrayList<>();
        final String address = address(level, server);
        final IOsHost machine = server.osHost().orElse(null);
        final OsDef system = machine == null ? null : machine.installedOs();
        final Platform platform = system == null ? null : system.platform();
        if (platform != Platform.LINUX && platform != Platform.FRAMES) {
            lines.add(NOT_A_SERVER.text());
            return new Done(false, address, lines);
        }
        final String separator = platform == Platform.LINUX ? "/" : "\\";
        final String folder = folderOf(request.folder(), separator);
        if (folder.replaceFirst("^[A-Z]:", "").length() < 2) {
            lines.add(NO_FOLDER.with(request.folder()));
            return new Done(false, address, lines);
        }
        final boolean done = server.inShell(level, shell -> putUp(machine, platform, shell, folder, separator,
                address, request, lines)).orElse(false);
        return new Done(done, address, lines);
    }

    /* Writes the site's files through the server's own shell, builds it there and serves it. */
    private static boolean putUp(final IOsHost server, final Platform platform, final ServerCliComputer shell,
                                 final String folder, final String separator, final String address,
                                 final Request request, final List<Text> lines) {
        final ReadySite site = request.site();
        // Set up again over itself, the site is written anew and what its visitors wrote stays where it was kept.
        final Map<String, String> files = site.files(request.sample(), folder + separator + KEPT);
        makeFolders(shell, folder, separator);
        final List<SourceText> sources = new ArrayList<>();
        for (final Map.Entry<String, String> file : files.entrySet()) {
            if (!write(shell, folder + separator + file.getKey().replace("/", separator), file.getValue(), lines)) {
                return false;
            }
            sources.add(new SourceText(file.getKey(), file.getValue()));
        }
        final ProjectFile project = new ProjectFile(site.pack(), ProjectFile.Kind.WEB_APP, BlazarBuild.LANGUAGE,
                List.copyOf(files.keySet()), List.of(), ProjectFile.defaultEntry(site.pack()));
        if (!write(shell, folder + separator + project.fileName(), project.write(), lines)) {
            return false;
        }
        lines.add(WROTE.with(files.size() + 1, shown(folder, platform)));
        final IProgrammingLanguage.CompileResult built = BlazarLanguage.INSTANCE.compile(sources);
        if (!built.ok()) {
            lines.add(NOT_BUILT.with(built.complaints().isEmpty() ? Text.EMPTY
                    : built.complaints().getFirst().message()));
            return false;
        }
        final String listing = folder + separator + MachineListing.builtSite(site.pack());
        final ICliComputer.FsResult written = shell.writeMade(listing, built.binary());
        if (!written.ok()) {
            lines.add(SiteInstaller.NOT_WRITTEN.with(shown(listing, platform), written.message()));
            return false;
        }
        lines.add(BUILT.with(shown(listing, platform), Math.max(1, built.binary().length() / KB)));
        final SiteInstaller.Request serving = new SiteInstaller.Request(listing, address, site.pack(),
                request.shownAs(), request.port(), false, LIMIT_MB, request.service(), request.service());
        if (!SiteInstaller.serve(server, platform, shell, listing, serving, true, lines)) {
            return false;
        }
        if (!request.service()) {
            lines.add(STARTED_ONCE.text());
        }
        return true;
    }

    /** The folder a site goes in on {@code platform} when nobody says otherwise. */
    public static String defaultFolder(final ReadySite site, final boolean linux) {
        return linux ? "/srv/" + site.pack() : "C:\\Sites\\" + site.pack();
    }

    /**
     * What Setup asks: the site, the name it is shown as in the server's lists, the port it answers on, the folder it
     * goes in, whether it runs as a service (starts with the server, comes back when it falls) and whether it comes
     * with its sample content.
     */
    public record Request(ReadySite site, String shownAs, int port, String folder, boolean service, boolean sample) {
    }

    /** What Setup did, line by line, whether all of it was, and the address the site answers at. */
    public record Done(boolean ok, String address, List<Text> lines) {

        public Done {
            lines = List.copyOf(lines);
        }
    }

    /*
     * A folder as typed, written as its system writes one from the top of its drive, no last slash: on the Frames
     * with its drive, C: when none was typed.
     */
    private static String folderOf(final String typed, final String separator) {
        String path = typed.trim().replace("/", separator).replace("\\", separator);
        String drive = "";
        if (path.length() >= 2 && path.charAt(1) == ':') {
            drive = path.substring(0, 2).toUpperCase(Locale.ROOT);
            path = path.substring(2);
        }
        while (path.endsWith(separator)) {
            path = path.substring(0, path.length() - 1);
        }
        final String rooted = path.startsWith(separator) ? path : separator + path;
        if ("\\".equals(separator)) {
            return (drive.isEmpty() ? "C:" : drive) + rooted;
        }
        return rooted;
    }

    /*
     * Makes the site's folder, each folder on the way to it, and its Pages folder; one already there is kept, and a
     * folder that cannot be made shows when the first file is written into it.
     */
    private static void makeFolders(final ServerCliComputer shell, final String folder, final String separator) {
        final StringBuilder at = new StringBuilder();
        for (final String part : folder.split(Pattern.quote(separator))) {
            if (part.isEmpty()) {
                continue;
            }
            // A drive is where the path starts, not a folder to make.
            if (at.isEmpty() && part.length() == 2 && part.charAt(1) == ':') {
                at.append(part);
                continue;
            }
            at.append(separator).append(part);
            shell.makeDir(at.toString());
        }
        shell.makeDir(folder + separator + "Pages");
    }

    private static boolean write(final ServerCliComputer shell, final String path, final String content,
                                 final List<Text> lines) {
        // The files are the site's own, brought by its Setup: its pictures go down as they are too.
        final ICliComputer.FsResult written = shell.writeMade(path, content);
        if (!written.ok()) {
            lines.add(SiteInstaller.NOT_WRITTEN.with(path, written.message()));
        }
        return written.ok();
    }

    /* A path as its system shows one: on the Frames it carries its drive already. */
    private static String shown(final String path, final Platform platform) {
        return path;
    }
}
