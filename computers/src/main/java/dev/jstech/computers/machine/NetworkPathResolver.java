/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.NetPath;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Where a path on another machine of the network leads: {@code \\host\share\rest}.
 *
 * <p>The other machine answers for its own disks, so a path below a share is followed on that machine, exactly as it
 * would be at that machine's own prompt. A host that is not on the network, one that is switched off, and a share
 * nobody opened under that name each say so; a share opened for reading only refuses a write the way its owner's
 * prompt would.
 */
@TextHolder
public final class NetworkPathResolver {

    /** Where a network path leads: the other computer, the share, and the path on that computer. */
    public record Reached(NetworkHosts.Host host, ICliComputer.ShareInfo share, String path,
                          ICliComputer.FsResult error, ServerLevel level) {

        static Reached failed(final Text message) {
            return new Reached(null, null, "", ICliComputer.FsResult.fail(message), null);
        }

        /** Whether the path led anywhere; when it did not, {@link #error()} says why. */
        public boolean ok() {
            return this.error == null;
        }

        /**
         * Does {@code work} at the other computer's own shell with the path there, run as that computer: a server in
         * a rack reads and writes its own disks, whichever server the rack's monitor shows.
         */
        public ICliComputer.FsResult there(final BiFunction<ServerCliComputer, String, ICliComputer.FsResult> work) {
            if (!ok()) {
                return this.error;
            }
            return this.host.inShell(this.level, remote -> work.apply(remote, this.path))
                    .orElseGet(() -> ICliComputer.FsResult.fail(HOST_OFF.with(this.host.hostname())));
        }
    }

    private final ServerLevel level;
    /** The computers of the network a name picks out, by host name, as the asking machine finds them. */
    private final Function<String, Map<String, NetworkHosts.Host>> computersNamed;
    /** Every folder the other running machines of the network share. */
    private final Supplier<List<ICliComputer.NetworkShare>> networkShares;
    /** Whether the firewalls between let the asking machine at what a computer shares. */
    private final Predicate<NetworkHosts.Host> sharesReach;
    /** The asking machine's name, which the sharing machine keeps as who mounted its share; empty for none. */
    private final String askingHost;

    private static final TextKey SHARE_UNNAMED =
            TextKey.of("jsc.service.share.unnamed", "%s: a share has to be named (\\\\host\\share)");
    /*
     * Said of the whole path, as it stands on the drives: a Unix shell puts back the path as it was typed, so its
     * player reads /net/host/share and not the form another family writes it in.
     */
    private static final TextKey HOST_NOT_FOUND =
            TextKey.of("jsc.service.share.no_such_host", "%s: host not found on this network");
    private static final TextKey HOST_AMBIGUOUS = TextKey.of("jsc.service.share.host_ambiguous",
            "\\\\%s matches %s machines (%s) - use the host name or node id");
    private static final TextKey HOST_OFF = TextKey.of("jsc.service.share.host_off", "\\\\%s: machine is powered off");
    private static final TextKey TIMED_OUT =
            TextKey.of("jsc.service.share.timed_out", "\\\\%s: connection timed out");
    private static final TextKey NO_SUCH_SHARE =
            TextKey.of("jsc.service.share.no_such_share", "\\\\%1$s\\%2$s: no such share on %1$s");

    /** For an asking machine named {@code askingHost}, whose reaching a share the share's machine keeps. */
    public NetworkPathResolver(final ServerLevel level,
                               final Function<String, Map<String, NetworkHosts.Host>> computersNamed,
                               final Supplier<List<ICliComputer.NetworkShare>> networkShares,
                               final Predicate<NetworkHosts.Host> sharesReach, final String askingHost) {
        this.level = level;
        this.computersNamed = computersNamed;
        this.networkShares = networkShares;
        this.sharesReach = sharesReach;
        this.askingHost = askingHost == null ? "" : askingHost;
    }

    /**
     * Follows a network path to the computer and the share it names.
     *
     * <p>What comes back is worked at the other computer's shell, so a path below the share resolves there exactly as
     * it would at that computer's own prompt.
     */
    public Reached reach(final NetPath net) {
        if (net.isNetwork() || net.isHost()) {
            return Reached.failed(SHARE_UNNAMED.with(net.display()));
        }
        final Map<String, NetworkHosts.Host> matches = this.computersNamed.apply(net.host());
        if (matches.isEmpty()) {
            return Reached.failed(HOST_NOT_FOUND.with(net.display()));
        }
        if (matches.size() > 1) {
            return Reached.failed(HOST_AMBIGUOUS.with(net.host(), String.valueOf(matches.size()),
                    String.join(", ", matches.keySet())));
        }
        final NetworkHosts.Host target = matches.values().iterator().next();
        /*
         * What is the asking computer's to say is asked before and after going to the other one: two servers of one
         * rack are the same block, which answers for the one gone to for as long as that takes.
         */
        final boolean reaches = this.sharesReach.test(target);
        final Optional<Reached> shared = target.inShell(this.level, remote ->
                this.shareOf(net, target, remote, reaches));
        if (shared.isPresent()) {
            return shared.get();
        }
        // A share only the asking machine sees, such as a remote session's drives, is among the network's for it.
        for (final ICliComputer.NetworkShare offered : this.networkShares.get()) {
            if (net.onHost(offered.hostname()) && offered.share().name().equalsIgnoreCase(net.share())) {
                return new Reached(target, offered.share(), net.remotePath(offered.share().path()), null, this.level);
            }
        }
        return Reached.failed(NO_SUCH_SHARE.with(net.host(), net.share()));
    }

    /** Lists what a network path holds: the hosts sharing something, a host's shares, or a shared folder. */
    public ICliComputer.FsResult list(final NetPath net) {
        final List<ICliComputer.FsEntry> entries = new ArrayList<>();
        if (net.isNetwork()) {
            final Set<String> hosts = new LinkedHashSet<>();
            for (final ICliComputer.NetworkShare share : this.networkShares.get()) {
                hosts.add(share.hostname());
            }
            for (final String hostname : hosts) {
                entries.add(new ICliComputer.FsEntry(hostname, "", 0L, true, true, 0L));
            }
            return ICliComputer.FsResult.listing(entries);
        }
        if (net.isHost()) {
            boolean found = false;
            for (final ICliComputer.NetworkShare share : this.networkShares.get()) {
                if (net.onHost(share.hostname())) {
                    found = true;
                    entries.add(new ICliComputer.FsEntry(share.share().name(), "", 0L,
                            !share.share().writable(), true, 0L));
                }
            }
            if (!found && this.computersNamed.apply(net.host()).isEmpty()) {
                return ICliComputer.FsResult.fail(HOST_NOT_FOUND.with(net.display()));
            }
            return ICliComputer.FsResult.listing(entries);
        }
        final Reached reached = this.reach(net);
        if (!reached.ok()) {
            return reached.error();
        }
        final ICliComputer.FsResult listing = reached.there(ServerCliComputer::listDisk);
        if (!listing.ok() || reached.share().writable() || listing.entries() == null) {
            return listing;
        }
        // Everything under a read-only share reads as read-only, whatever the other machine says of it.
        final List<ICliComputer.FsEntry> kept = new ArrayList<>();
        for (final ICliComputer.FsEntry entry : listing.entries()) {
            kept.add(new ICliComputer.FsEntry(entry.name(), entry.ext(), entry.weightMbEq(), true, entry.isDir(),
                    entry.modified()));
        }
        return ICliComputer.FsResult.listing(kept);
    }

    /** Whether a network path names a folder that exists, for a copy that lands "into" it. */
    public boolean dirExists(final NetPath net) {
        if (net.isNetwork() || net.isHost()) {
            return false;
        }
        if (net.rest().isEmpty()) {
            return this.reach(net).ok();
        }
        // A listing of a path that is not there comes back empty rather than failed, so ask the parent.
        final Reached above = this.reach(net.parent());
        if (!above.ok()) {
            return false;
        }
        final ICliComputer.FsResult listing = above.there(ServerCliComputer::listDisk);
        return listing.ok() && listing.entries() != null && listing.entries().stream()
                .anyMatch(entry -> entry.isDir() && entry.name().equalsIgnoreCase(net.name()));
    }

    /*
     * The share a path names on {@code target}, asked at its own shell {@code remote} while it answers as itself;
     * null when it shares nothing under that name.
     */
    @Nullable
    private Reached shareOf(final NetPath net, final NetworkHosts.Host target, final ServerCliComputer remote,
                            final boolean reaches) {
        if (!remote.running()) {
            return Reached.failed(HOST_OFF.with(net.host()));
        }
        for (final ICliComputer.ShareInfo share : remote.shares()) {
            if (share.name().equalsIgnoreCase(net.share())) {
                if (!reaches) {
                    return Reached.failed(TIMED_OUT.with(net.host()));
                }
                // The sharing machine keeps who has its share mounted, as an NFS server's mount table does.
                final ComputerConsoleState sharing = ((IComputerTerminalHost) target.block()).console();
                if (!this.askingHost.isEmpty() && sharing != null) {
                    sharing.noteMount(share.path(), this.askingHost, this.level.getGameTime());
                }
                return new Reached(target, share, net.remotePath(share.path()), null, this.level);
            }
        }
        return null;
    }
}
