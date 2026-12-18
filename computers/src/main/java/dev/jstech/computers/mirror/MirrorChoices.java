/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The mirrors a system's sources can be pointed at (computers/docs/design/internet.md), as Linux Mint's Software
 * Sources lists them: its own network's Mirror Servers first, then those of the networks it reaches by federation by
 * their full names, each with how complete it holds a repository and how far it is, fastest first. Choosing one
 * writes it into the system's sources list.
 */
public final class MirrorChoices {

    /** How long a mirror of the computer's own network takes to answer, in milliseconds. */
    public static final int OWN_PING_MS = 2;
    /** How long one a federation away takes. */
    public static final int FAR_PING_MS = 41;
    /** The two lines of Mint's sources: its own repository, then the base it is built on. */
    public static final int MAIN = 0;
    public static final int BASE = 1;
    /* How apt's lines begin: a repository's packages, its source code; and the component of debug symbols. */
    private static final String BINARY = "deb ";
    private static final String SOURCE_CODE = "deb-src ";
    private static final String DEBUG = "debug";

    private MirrorChoices() {
    }

    /** The mirrors {@code network} reaches, each with how complete it holds {@code repository}. */
    public static List<Choice> of(final ServerLevel level, @Nullable final NetworkUuid network,
                                  final MirrorRepository repository) {
        final List<Choice> out = new ArrayList<>();
        if (network == null) {
            return out;
        }
        final int total = Math.max(1, MirrorRepositories.catalogue(repository).size());
        for (final MirrorServers.Served served : MirrorServers.on(level, network)) {
            out.add(new Choice(served.hostname(), "", percent(level, served, repository, total), OWN_PING_MS));
        }
        for (final NetworkUuid far : NetworkDns.reached(level, network)) {
            final String zone = NetworkDns.zone(level.getServer(), far);
            final String name = NetworkNames.of(level.getServer(), far).orElse(zone);
            for (final NetworkHosts.Host host : HostIndex.hostsOf(level, far)) {
                if (host.running() && host.machine().isPresent() && MirrorServers.serves(host.machine().get())) {
                    final MirrorServers.Served served = new MirrorServers.Served(host.hostname(), "",
                            host.machine().get());
                    out.add(new Choice(host.hostname().toLowerCase(Locale.ROOT) + "." + zone, name,
                            percent(level, served, repository, total), FAR_PING_MS));
                }
            }
        }
        return out;
    }

    /** How Mint's sources list stands now: the mirror of each line, and the optional components. */
    public static State current(final ServerCliComputer shell, final String file) {
        final ICliComputer.FsResult read = shell.readFile(file);
        final List<String> mirrors = new ArrayList<>();
        boolean sourceCode = false;
        boolean debug = false;
        for (final String line : read.ok() ? read.message().english().split("\n") : new String[0]) {
            final String trimmed = line.trim();
            if (trimmed.startsWith(SOURCE_CODE)) {
                sourceCode = true;
            } else if (trimmed.startsWith(BINARY)) {
                final List<SourcesLists.Source> source = SourcesLists.read(trimmed);
                if (!source.isEmpty()) {
                    mirrors.add(source.getFirst().host());
                }
                debug |= trimmed.endsWith(" " + DEBUG);
            }
        }
        return new State(mirrors.isEmpty() ? "" : mirrors.getFirst(), mirrors.size() > 1 ? mirrors.get(1) : "",
                sourceCode, debug);
    }

    /** Writes Mint's sources list as {@code state} has it: a line for each mirror, its source code and debug too. */
    public static boolean write(final ServerCliComputer shell, final String file, final State state) {
        final StringBuilder text = new StringBuilder();
        final String[] mirrors = {state.main(), state.base()};
        final String[] repositories = {MirrorRepositories.MINT.id(), MirrorRepositories.DEBIAN.id()};
        for (int i = MAIN; i <= BASE; i++) {
            if (mirrors[i].isEmpty()) {
                continue;
            }
            final String address = "http://" + mirrors[i].toLowerCase(Locale.ROOT) + "/" + repositories[i];
            text.append(BINARY).append(address).append(" stable main").append(state.debug() ? " " + DEBUG : "")
                    .append('\n');
            if (state.sourceCode()) {
                text.append(SOURCE_CODE).append(address).append(" stable main\n");
            }
        }
        return shell.writeFile(file, text.toString()).ok();
    }

    /**
     * Mint's sources list as its Software Sources shows it.
     *
     * @param main       the mirror of Mint's own repository
     * @param base       the mirror of the base it is built on
     * @param sourceCode whether the source code repositories are listed
     * @param debug      whether the debug symbols are
     */
    public record State(String main, String base, boolean sourceCode, boolean debug) {

        /** The same with line {@code line} pointing at {@code address}. */
        public State with(final int line, final String address) {
            return line == MAIN ? new State(address.trim(), base, sourceCode, debug)
                    : new State(main, address.trim(), sourceCode, debug);
        }
    }

    private static int percent(final ServerLevel level, final MirrorServers.Served served,
                               final MirrorRepository repository, final int total) {
        return (int) Math.round(100.0 * MirrorDisk.held(served.shell(level), repository).size() / total);
    }

    /**
     * One mirror to choose.
     *
     * @param address the name its sources line writes
     * @param where   the network it is on, empty for the computer's own
     * @param percent how complete it holds the repository
     * @param pingMs  how long it takes to answer
     */
    public record Choice(String address, String where, int percent, int pingMs) {
    }
}
