/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.internet.DnsResolver;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.Ipv4;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What one computer's package manager reaches (computers/docs/design/internet.md): the mirrors its sources list names,
 * in order, each resolved as any address is (a hostname of its network, a name of a domain its network's DNS or a
 * reached network's holds), and what each holds of the repository it asks for. A computer whose list names no mirror
 * asks every Mirror Server of its own network, as a freshly installed system finds the one its network has.
 */
public final class MirrorReach {

    private MirrorReach() {
    }

    /** What {@code shell}'s computer, running {@code system} on {@code network}, reaches. */
    public static Reach of(final ServerLevel level, @Nullable final NetworkUuid network, final ServerCliComputer shell,
                           @Nullable final OsDef system) {
        final MirrorRepository own = MirrorRepositories.forSystem(system);
        if (own == null || system == null) {
            return Reach.NOTHING;
        }
        final ICliComputer.FsResult read = shell.readFile(SourcesLists.fileOf(system.packageManager(),
                system.platform()));
        final List<SourcesLists.Source> listed = read.ok() ? SourcesLists.read(read.message().english()) : List.of();
        if (listed.isEmpty()) {
            return ofNetwork(level, network, system);
        }
        final List<Answered> answered = new ArrayList<>();
        for (final SourcesLists.Source source : listed) {
            final MirrorRepository asked = MirrorRepositories.byId(source.repository()).orElse(own);
            final Optional<MirrorServers.Served> served = resolve(level, network, source.host());
            answered.add(served.map(found -> answer(level, found, source.host(), asked))
                    .orElseGet(() -> new Answered(source.host(), asked, false, new LinkedHashMap<>(), null)));
        }
        return gathered(own, answered);
    }

    /**
     * What a computer of {@code network} running {@code system} reaches with a list that names no mirror, or no list
     * at all, as one whose system is still being installed: the network's own Mirror Servers, with every player's
     * repository they keep.
     */
    public static Reach ofNetwork(final ServerLevel level, @Nullable final NetworkUuid network,
                                  @Nullable final OsDef system) {
        final MirrorRepository own = MirrorRepositories.forSystem(system);
        if (own == null) {
            return Reach.NOTHING;
        }
        final List<Answered> answered = new ArrayList<>();
        for (final MirrorServers.Served served : MirrorServers.on(level, network)) {
            answered.add(answer(level, served, served.hostname(), own));
            for (final MirrorRepository player : served.onIt(level, MirrorDisk::players)) {
                answered.add(answer(level, served, served.hostname(), player));
            }
        }
        return gathered(own, answered);
    }

    /** The Mirror Server {@code name} is, asked from {@code network}: by hostname, then as DNS answers it. */
    public static Optional<MirrorServers.Served> resolve(final ServerLevel level, @Nullable final NetworkUuid network,
                                                         final String name) {
        if (network == null) {
            return Optional.empty();
        }
        final Optional<MirrorServers.Served> own = MirrorServers.named(level, network, name);
        if (own.isPresent()) {
            return own;
        }
        final Optional<DnsResolver.Answer> answer = NetworkDns.resolve(level, network, name);
        if (answer.isEmpty()) {
            return Optional.empty();
        }
        final NetworkUuid holder = new NetworkUuid(answer.get().network());
        final Optional<NetworkHosts.Host> host = Ipv4.parse(answer.get().host().ipv4())
                .flatMap(address -> HostIndex.ipv4Of(level, holder, address));
        if (host.isEmpty() || host.get().osHost().filter(MirrorServers::serves).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new MirrorServers.Served(host.get().hostname(), answer.get().host().ipv4(), host.get(),
                holder));
    }

    /* What the sources that answered hold between them, each package from the first that holds it. */
    private static Reach gathered(final MirrorRepository own, final List<Answered> answered) {
        final Map<String, MirrorIndex.Entry> held = new LinkedHashMap<>();
        final Map<String, String> from = new LinkedHashMap<>();
        for (final Answered one : answered) {
            for (final MirrorIndex.Entry entry : one.held().values()) {
                if (held.putIfAbsent(entry.name(), entry) == null) {
                    from.put(entry.name(), one.host());
                }
            }
        }
        return new Reach(own, answered, held, from);
    }

    private static Answered answer(final ServerLevel level, final MirrorServers.Served served, final String host,
                                   final MirrorRepository repository) {
        return new Answered(host, repository, true, served.held(level, repository), served);
    }

    /**
     * What a computer reaches: its system's repository, each source as it answered, and the packages it can install,
     * each from the first source that holds it.
     *
     * @param repository the repository its system installs from, null for a system that has none
     * @param sources    each source in its list's order
     * @param held       the packages it can install, by name
     * @param from       the source each comes from, by package name
     */
    public record Reach(@Nullable MirrorRepository repository, List<Answered> sources,
                        Map<String, MirrorIndex.Entry> held, Map<String, String> from) {

        /** A computer that reaches nothing. */
        public static final Reach NOTHING = new Reach(null, List.of(), Map.of(), Map.of());

        /** Whether any source answered. */
        public boolean answers() {
            for (final Answered source : sources) {
                if (source.up()) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * One source as it answered.
     *
     * @param host       the name its list gives it
     * @param repository the repository asked of it
     * @param up         whether a running Mirror Server answered to the name
     * @param held       what it holds of the repository
     * @param served     the Mirror Server that answered, null when none did
     */
    public record Answered(String host, MirrorRepository repository, boolean up,
                           Map<String, MirrorIndex.Entry> held, @Nullable MirrorServers.Served served) {
    }
}
