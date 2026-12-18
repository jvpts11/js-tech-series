/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.backup.TapeLibrary;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.machine.ReadySiteSetup;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * What the Mirror Server program shows and does (computers/docs/design/internet.md): the repositories its mirror holds,
 * each as complete as its catalogue says; what one still lacks, searchable, with where to get each package (another
 * mirror it reaches, or only its system's media); what a medium or a computer of the network can upload into it; and
 * the uploads and syncs that fill it.
 */
public final class MirrorAdmin {

    /** The most missing packages a view lists at once. */
    public static final int MOST_ROWS = 500;
    /** Ticks a package takes to restore from tape, the fastest way a mirror fills. */
    public static final int TAPE_TICKS = 1;

    private MirrorAdmin() {
    }

    /** The mirror on {@code served}'s computer as its window shows it. */
    public static View view(final ServerLevel level, final MirrorServers.Served served) {
        final ServerCliComputer shell = served.shell(level);
        final List<RepoRow> rows = new ArrayList<>();
        for (final Map.Entry<MirrorRepository, Map<String, MirrorIndex.Entry>> held
                : MirrorDisk.holdings(shell).entrySet()) {
            final List<MirrorIndex.Entry> catalogue = MirrorRepositories.catalogue(held.getKey());
            rows.add(new RepoRow(held.getKey(), held.getValue().size(), Math.max(held.getValue().size(),
                    catalogue.size()), MirrorDisk.from(shell, held.getKey())));
        }
        final String address = ReadySiteSetup.address(level, served.machine());
        return new View(address.isEmpty() ? served.hostname() : address, served.hostname(), served.ipv4(), rows,
                MirrorDisk.lastChange(shell), MirrorJobs.of(served.machine()).orElse(null),
                MirrorDisk.upstream(shell), tapeIn(level, served).orElse(null));
    }

    /** What {@code repository} on {@code served}'s mirror lacks, and where each missing package can come from. */
    public static Missing missing(final ServerLevel level, final MirrorServers.Served served,
                                  final MirrorRepository repository) {
        final Map<String, MirrorIndex.Entry> held = MirrorDisk.held(served.shell(level), repository);
        final List<MirrorIndex.Entry> catalogue = MirrorRepositories.catalogue(repository);
        final List<MirrorServers.Served> others = others(level, served);
        final List<Map<String, MirrorIndex.Entry>> theirs = new ArrayList<>();
        for (final MirrorServers.Served other : others) {
            theirs.add(MirrorDisk.held(other.shell(level), repository));
        }
        final List<MissingRow> rows = new ArrayList<>();
        int missing = 0;
        int syncable = 0;
        String syncFrom = "";
        for (final MirrorIndex.Entry entry : catalogue) {
            if (held.containsKey(entry.name())) {
                continue;
            }
            missing++;
            String where = "";
            for (int i = 0; i < others.size(); i++) {
                if (theirs.get(i).containsKey(entry.name())) {
                    where = others.get(i).hostname();
                    break;
                }
            }
            if (!where.isEmpty()) {
                syncable++;
                syncFrom = syncFrom.isEmpty() ? where : syncFrom;
            }
            if (rows.size() < MOST_ROWS) {
                rows.add(new MissingRow(entry, where));
            }
        }
        return new Missing(repository, missing, catalogue.size(), syncable, syncFrom, rows);
    }

    /** What can be uploaded into {@code repository}: the medium in the mirror's drives, each computer's packages. */
    public static Offers offers(final ServerLevel level, final MirrorServers.Served served,
                                final MirrorRepository repository) {
        final Map<String, MirrorIndex.Entry> held = MirrorDisk.held(served.shell(level), repository);
        final MirrorMedia.Offer drive = MirrorMedia.inDrives(level, served.machine(), repository).orElse(null);
        final List<Counted> computers = new ArrayList<>();
        for (final MirrorMedia.Offer offer : MirrorMedia.onComputers(level, served.machine().networkUuid(),
                served.machine(), repository)) {
            computers.add(counted(offer, held));
        }
        return new Offers(repository, drive == null ? null : counted(drive, held), computers, held.size(),
                MirrorRepositories.catalogue(repository).size());
    }

    /** Uploads into {@code repository} what the medium in the mirror's drives carries and it lacks; whether any. */
    public static boolean uploadMedium(final ServerLevel level, final MirrorServers.Served served,
                                       final MirrorRepository repository) {
        final Optional<MirrorMedia.Offer> drive = MirrorMedia.inDrives(level, served.machine(), repository);
        return drive.isPresent() && MirrorJobs.start(served, repository, MirrorMedia.lacking(drive.get().entries(),
                MirrorDisk.held(served.shell(level), repository)), MirrorChange.How.UPLOADED, drive.get().label(),
                MirrorMedia.DISC_TICKS);
    }

    /** Uploads into {@code repository} what the computer {@code hostname} installed of it and it lacks; whether any. */
    public static boolean uploadComputer(final ServerLevel level, final MirrorServers.Served served,
                                         final MirrorRepository repository, final String hostname) {
        for (final MirrorMedia.Offer offer : MirrorMedia.onComputers(level, served.machine().networkUuid(),
                served.machine(), repository)) {
            if (offer.label().equalsIgnoreCase(hostname)) {
                return MirrorJobs.start(served, repository, MirrorMedia.lacking(offer.entries(),
                        MirrorDisk.held(served.shell(level), repository)), MirrorChange.How.UPLOADED, offer.label(),
                        MirrorMedia.NETWORK_TICKS);
            }
        }
        return false;
    }

    /** Syncs into {@code repository} what it lacks and another mirror it reaches holds; whether any. */
    public static boolean syncMissing(final ServerLevel level, final MirrorServers.Served served,
                                      final MirrorRepository repository) {
        final Map<String, MirrorIndex.Entry> held = MirrorDisk.held(served.shell(level), repository);
        boolean started = false;
        for (final MirrorServers.Served other : others(level, served)) {
            final List<MirrorIndex.Entry> theirs = new ArrayList<>(MirrorDisk.held(other.shell(level), repository)
                    .values());
            final List<MirrorIndex.Entry> lacking = MirrorMedia.lacking(theirs, held);
            for (final MirrorIndex.Entry entry : lacking) {
                held.put(entry.name(), entry);
            }
            started |= MirrorJobs.start(served, repository, lacking, MirrorChange.How.SYNCED, other.hostname(),
                    MirrorMedia.NETWORK_TICKS);
        }
        return started;
    }

    /**
     * Syncs from {@code address} every repository it holds what this mirror lacks of it, remembering it as the mirror
     * Sync now syncs from; whether it answered.
     */
    public static boolean syncFrom(final ServerLevel level, final MirrorServers.Served served, final String address) {
        final Optional<MirrorServers.Served> upstream = MirrorReach.resolve(level, served.machine().networkUuid(),
                address.trim());
        if (upstream.isEmpty() || upstream.get().machine() == served.machine()) {
            return false;
        }
        final ServerCliComputer shell = served.shell(level);
        MirrorDisk.setUpstream(shell, address);
        for (final Map.Entry<MirrorRepository, Map<String, MirrorIndex.Entry>> theirs
                : MirrorDisk.holdings(upstream.get().shell(level)).entrySet()) {
            MirrorJobs.start(served, theirs.getKey(), MirrorMedia.lacking(new ArrayList<>(theirs.getValue().values()),
                    MirrorDisk.held(shell, theirs.getKey())), MirrorChange.How.SYNCED, address.trim(),
                    MirrorMedia.NETWORK_TICKS);
        }
        return true;
    }

    /**
     * The tape holding a complete mirror in a tape library of {@code served}'s network, the first one found: a
     * datacenter kept its mirror on it (computers/docs/design/internet.md).
     */
    public static Optional<TapeFind> tapeIn(final ServerLevel level, final MirrorServers.Served served) {
        final NetworkUuid network = served.machine().networkUuid();
        if (network == null) {
            return Optional.empty();
        }
        for (final TapeLibrary library : TapeLibrary.of(level, network)) {
            for (int n = 0; n < library.slots(); n++) {
                final ItemStack tape = library.tape(n);
                final String id = tape.get(ComputingComponents.MIRROR_TAPE.get());
                final Optional<MirrorRepository> repository = id == null ? Optional.empty()
                        : MirrorRepositories.byId(id);
                if (repository.isPresent()) {
                    return Optional.of(new TapeFind(tape.getHoverName().getString(), n + 1, repository.get()));
                }
            }
        }
        return Optional.empty();
    }

    /** Restores from the tape {@link #tapeIn} finds every package its repository lacks, at the tape's pace. */
    public static boolean restore(final ServerLevel level, final MirrorServers.Served served) {
        final Optional<TapeFind> found = tapeIn(level, served);
        if (found.isEmpty()) {
            return false;
        }
        final MirrorRepository repository = found.get().repository();
        return MirrorJobs.start(served, repository, MirrorMedia.lacking(MirrorRepositories.catalogue(repository),
                MirrorDisk.held(served.shell(level), repository)), MirrorChange.How.RESTORED, found.get().label(),
                TAPE_TICKS);
    }

    /**
     * Makes a player's repository named {@code name} on {@code served}'s mirror, which those named in
     * {@code publishers} (anyone, when none is) may publish to, synced by others when {@code syncable}; whether it was
     * made.
     */
    public static boolean newRepository(final ServerLevel level, final MirrorServers.Served served,
                                        final String name, final String publishers, final boolean syncable) {
        final MirrorRepository repository = MirrorRepositories.player(name);
        if (repository.id().length() <= MirrorDisk.PLAYERS.length() + 1) {
            return false;
        }
        final List<String> names = new ArrayList<>();
        for (final String one : publishers.split("[,\\s]+")) {
            if (!one.isBlank()) {
                names.add(one.trim());
            }
        }
        return MirrorDisk.makePlayer(served.shell(level), repository, new MirrorDisk.Release(names, syncable));
    }

    /** Syncs again from the mirror last synced from; whether one was chosen and answered. */
    public static boolean syncNow(final ServerLevel level, final MirrorServers.Served served) {
        final String upstream = MirrorDisk.upstream(served.shell(level));
        return !upstream.isEmpty() && syncFrom(level, served, upstream);
    }

    /** The other Mirror Servers this one reaches: its own network's, then the one it syncs from. */
    public static List<MirrorServers.Served> others(final ServerLevel level, final MirrorServers.Served served) {
        final List<MirrorServers.Served> out = new ArrayList<>();
        for (final MirrorServers.Served other : MirrorServers.on(level, served.machine().networkUuid())) {
            if (other.machine() != served.machine()) {
                out.add(other);
            }
        }
        final String upstream = MirrorDisk.upstream(served.shell(level));
        if (!upstream.isEmpty()) {
            MirrorReach.resolve(level, served.machine().networkUuid(), upstream)
                    .filter(far -> far.machine() != served.machine()
                            && out.stream().noneMatch(seen -> seen.machine() == far.machine()))
                    .ifPresent(far -> out.add(new MirrorServers.Served(upstream, far.ipv4(), far.machine())));
        }
        return out;
    }

    /** The Mirror Server on {@code machine}, when it runs one. */
    public static Optional<MirrorServers.Served> servedBy(final ServerLevel level,
                                                          final AbstractComputerBlockEntity machine) {
        for (final MirrorServers.Served served : MirrorServers.on(level, machine.networkUuid())) {
            if (served.machine() == machine) {
                return Optional.of(served);
            }
        }
        return Optional.empty();
    }

    /**
     * The mirror as its window shows it.
     *
     * @param address      the address its repositories are at: its DNS name or its hostname
     * @param hostname     its computer's name
     * @param ipv4         its computer's address
     * @param repositories each repository it holds anything of
     * @param last         its last change
     * @param job          what it is filling now, if anything
     * @param upstream     the mirror it syncs from, empty when none was chosen
     * @param tape         a tape of a complete mirror in a tape library of its network, if one is
     */
    public record View(String address, String hostname, String ipv4, List<RepoRow> repositories, MirrorChange last,
                       @Nullable MirrorJobs.Progress job, String upstream, @Nullable TapeFind tape) {
    }

    /**
     * One repository of the mirror.
     *
     * @param repository the repository
     * @param held       how many packages it holds
     * @param total      how many it holds complete
     * @param from       where it last took packages from
     */
    public record RepoRow(MirrorRepository repository, int held, int total, MirrorChange from) {
    }

    /**
     * What a repository lacks.
     *
     * @param repository the repository
     * @param missing    how many packages it lacks
     * @param total      how many it holds complete
     * @param syncable   how many of the missing another mirror it reaches holds
     * @param syncFrom   the first such mirror
     * @param rows       the missing packages, at most {@link #MOST_ROWS}, each with where to get it
     */
    public record Missing(MirrorRepository repository, int missing, int total, int syncable, String syncFrom,
                          List<MissingRow> rows) {
    }

    /**
     * One missing package.
     *
     * @param entry the package
     * @param where the mirror that holds it, empty when only its system's media do
     */
    public record MissingRow(MirrorIndex.Entry entry, String where) {
    }

    /**
     * What can be uploaded into a repository.
     *
     * @param repository the repository
     * @param drive      what the medium in the mirror's drives carries of it, null when none carries any
     * @param computers  what each other computer installed of it
     * @param held       how many packages it holds now
     * @param total      how many it holds complete
     */
    public record Offers(MirrorRepository repository, @Nullable Counted drive, List<Counted> computers, int held,
                         int total) {
    }

    /**
     * A tape holding a complete mirror, in a tape library of the network.
     *
     * @param label      the tape, as its item is called
     * @param slot       its slot in the library, from 1
     * @param repository the repository it holds complete
     */
    public record TapeFind(String label, int slot, MirrorRepository repository) {
    }

    /**
     * One thing that can be uploaded, counted against what the repository holds.
     *
     * @param label   the medium, or the computer's name
     * @param carried how many packages it carries of the repository
     * @param fresh   how many of them the repository lacks
     * @param freshMb what those take
     */
    public record Counted(String label, int carried, int fresh, int freshMb) {
    }

    private static Counted counted(final MirrorMedia.Offer offer, final Map<String, MirrorIndex.Entry> held) {
        final List<MirrorIndex.Entry> fresh = MirrorMedia.lacking(offer.entries(), held);
        int megabytes = 0;
        for (final MirrorIndex.Entry entry : fresh) {
            megabytes += entry.sizeMb();
        }
        return new Counted(offer.label(), offer.entries().size(), fresh.size(), megabytes);
    }
}
