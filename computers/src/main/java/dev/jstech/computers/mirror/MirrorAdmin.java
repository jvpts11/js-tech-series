/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.backup.TapeLibrary;
import dev.jstech.computers.machine.ReadySiteSetup;
import dev.jstech.computers.os.IOsHost;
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
        final String address = ReadySiteSetup.address(level, served.host());
        final MirrorJobs.Progress job = MirrorJobs.of(served.node()).orElse(null);
        final TapeFind tape = tapeIn(level, served).orElse(null);
        return served.onIt(level, shell -> {
            final List<RepoRow> rows = new ArrayList<>();
            for (final Map.Entry<MirrorRepository, Map<String, MirrorIndex.Entry>> held
                    : MirrorDisk.holdings(shell).entrySet()) {
                final List<MirrorIndex.Entry> catalogue = MirrorRepositories.catalogue(held.getKey());
                rows.add(new RepoRow(held.getKey(), held.getValue().size(), Math.max(held.getValue().size(),
                        catalogue.size()), MirrorDisk.from(shell, held.getKey())));
            }
            return new View(address.isEmpty() ? served.hostname() : address, served.hostname(), served.ipv4(), rows,
                    MirrorDisk.lastChange(shell), job, MirrorDisk.upstream(shell), tape);
        });
    }

    /** What {@code repository} on {@code served}'s mirror lacks, and where each missing package can come from. */
    public static Missing missing(final ServerLevel level, final MirrorServers.Served served,
                                  final MirrorRepository repository) {
        final Map<String, MirrorIndex.Entry> held = served.held(level, repository);
        final List<MirrorIndex.Entry> catalogue = MirrorRepositories.catalogue(repository);
        final List<MirrorServers.Served> others = others(level, served);
        final List<Map<String, MirrorIndex.Entry>> theirs = new ArrayList<>();
        for (final MirrorServers.Served other : others) {
            theirs.add(other.held(level, repository));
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
        final Map<String, MirrorIndex.Entry> held = served.held(level, repository);
        final MirrorMedia.Offer drive = MirrorMedia.inDrives(level, served.os(), repository).orElse(null);
        final List<Counted> computers = new ArrayList<>();
        for (final MirrorMedia.Offer offer : MirrorMedia.onComputers(level, served.network(), served.node(),
                repository)) {
            computers.add(counted(offer, held));
        }
        return new Offers(repository, drive == null ? null : counted(drive, held), computers, held.size(),
                MirrorRepositories.catalogue(repository).size());
    }

    /** Uploads into {@code repository} what the medium in the mirror's drives carries and it lacks; whether any. */
    public static boolean uploadMedium(final ServerLevel level, final MirrorServers.Served served,
                                       final MirrorRepository repository) {
        final Optional<MirrorMedia.Offer> drive = MirrorMedia.inDrives(level, served.os(), repository);
        return drive.isPresent() && MirrorJobs.start(served, repository, MirrorMedia.lacking(drive.get().entries(),
                served.held(level, repository)), MirrorChange.How.UPLOADED, drive.get().label(),
                MirrorMedia.DISC_TICKS);
    }

    /** Uploads into {@code repository} what the computer {@code hostname} installed of it and it lacks; whether any. */
    public static boolean uploadComputer(final ServerLevel level, final MirrorServers.Served served,
                                         final MirrorRepository repository, final String hostname) {
        for (final MirrorMedia.Offer offer : MirrorMedia.onComputers(level, served.network(), served.node(),
                repository)) {
            if (offer.label().equalsIgnoreCase(hostname)) {
                return MirrorJobs.start(served, repository, MirrorMedia.lacking(offer.entries(),
                        served.held(level, repository)), MirrorChange.How.UPLOADED, offer.label(),
                        MirrorMedia.NETWORK_TICKS);
            }
        }
        return false;
    }

    /** Syncs into {@code repository} what it lacks and another mirror it reaches holds; whether any. */
    public static boolean syncMissing(final ServerLevel level, final MirrorServers.Served served,
                                      final MirrorRepository repository) {
        final Map<String, MirrorIndex.Entry> held = served.held(level, repository);
        boolean started = false;
        for (final MirrorServers.Served other : others(level, served)) {
            if (!lends(level, other, repository)) {
                continue;
            }
            final List<MirrorIndex.Entry> lacking = lacking(repository, other.held(level, repository), held);
            for (final MirrorIndex.Entry entry : lacking) {
                held.put(entry.name(), entry);
            }
            started |= MirrorJobs.sync(served, other, repository, lacking, other.hostname());
        }
        return started;
    }

    /**
     * Syncs from {@code address} every repository it holds what this mirror lacks of it, remembering it as the mirror
     * Sync now syncs from; whether it answered. A player's repository that others may not sync stays where it is.
     */
    public static boolean syncFrom(final ServerLevel level, final MirrorServers.Served served, final String address) {
        final Optional<MirrorServers.Served> upstream = MirrorReach.resolve(level, served.network(), address.trim());
        if (upstream.isEmpty() || upstream.get().sameComputer(served)) {
            return false;
        }
        served.onIt(level, shell -> {
            MirrorDisk.setUpstream(shell, address);
            return true;
        });
        for (final Map.Entry<MirrorRepository, Map<String, MirrorIndex.Entry>> theirs
                : upstream.get().holdings(level).entrySet()) {
            if (lends(level, upstream.get(), theirs.getKey())) {
                MirrorJobs.sync(served, upstream.get(), theirs.getKey(), lacking(theirs.getKey(), theirs.getValue(),
                        served.held(level, theirs.getKey())), address.trim());
            }
        }
        return true;
    }

    /**
     * The tape holding a complete mirror in a tape library of {@code served}'s network: the first whose repository the
     * mirror lacks packages of, or the first there is when it lacks none. A datacenter kept its mirror on it
     * (computers/docs/design/internet.md).
     */
    public static Optional<TapeFind> tapeIn(final ServerLevel level, final MirrorServers.Served served) {
        final NetworkUuid network = served.network();
        if (network == null) {
            return Optional.empty();
        }
        TapeFind first = null;
        for (final TapeLibrary library : TapeLibrary.of(level, network)) {
            for (int n = 0; n < library.slots(); n++) {
                final ItemStack tape = library.tape(n);
                final String mark = tape.get(ComputingComponents.MIRROR_TAPE.get());
                final List<MirrorRepository> repositories = MirrorRepositories.onTape(mark);
                if (repositories.isEmpty()) {
                    continue;
                }
                final TapeFind found = new TapeFind(tape.getHoverName().getString(), n + 1, mark, repositories);
                if (repositories.stream().anyMatch(repository -> !lacked(level, served, repository).isEmpty())) {
                    return Optional.of(found);
                }
                first = first == null ? found : first;
            }
        }
        return Optional.ofNullable(first);
    }

    /** Restores from the tape {@link #tapeIn} finds every package its repositories lack, at the tape's pace. */
    public static boolean restore(final ServerLevel level, final MirrorServers.Served served) {
        final Optional<TapeFind> found = tapeIn(level, served);
        if (found.isEmpty()) {
            return false;
        }
        boolean started = false;
        for (final MirrorRepository repository : found.get().repositories()) {
            started |= MirrorJobs.start(served, repository, lacked(level, served, repository),
                    MirrorChange.How.RESTORED, found.get().label(), TAPE_TICKS);
        }
        return started;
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
        return served.onIt(level, shell -> MirrorDisk.makePlayer(shell, repository,
                new MirrorDisk.Release(names, syncable)));
    }

    /** Syncs again from the mirror last synced from; whether one was chosen and answered. */
    public static boolean syncNow(final ServerLevel level, final MirrorServers.Served served) {
        final String upstream = served.upstream(level);
        return !upstream.isEmpty() && syncFrom(level, served, upstream);
    }

    /** The other Mirror Servers this one reaches: its own network's, then the one it syncs from. */
    public static List<MirrorServers.Served> others(final ServerLevel level, final MirrorServers.Served served) {
        final List<MirrorServers.Served> out = new ArrayList<>();
        for (final MirrorServers.Served other : MirrorServers.on(level, served.network())) {
            if (!other.sameComputer(served)) {
                out.add(other);
            }
        }
        final String upstream = served.upstream(level);
        if (!upstream.isEmpty()) {
            MirrorReach.resolve(level, served.network(), upstream)
                    .filter(far -> !far.sameComputer(served) && out.stream().noneMatch(far::sameComputer))
                    .ifPresent(far -> out.add(new MirrorServers.Served(upstream, far.ipv4(), far.host(),
                            far.network())));
        }
        return out;
    }

    /** The Mirror Server on {@code machine}, when it runs one: a machine, a server in a rack, or a guest. */
    public static Optional<MirrorServers.Served> servedBy(final ServerLevel level, final IOsHost machine) {
        for (final MirrorServers.Served served : MirrorServers.on(level, machine.networkUuid())) {
            if (served.node().equals(machine.nodeUuid())) {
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
     * @param label        the tape, as its item is called
     * @param slot         its slot in the library, from 1
     * @param mark         what it is marked with: the id of its one repository, or that it holds every one
     * @param repositories the repositories it holds complete, one or every one there is
     */
    public record TapeFind(String label, int slot, String mark, List<MirrorRepository> repositories) {

        /** The repository it holds, or the first of them. */
        public MirrorRepository repository() {
            return this.repositories.getFirst();
        }

        /** Whether it holds every repository there is. */
        public boolean everything() {
            return MirrorRepositories.EVERYTHING.equals(this.mark);
        }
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

    /* Whether others may sync {@code repository} from {@code other}: any but a player's that says they may not. */
    private static boolean lends(final ServerLevel level, final MirrorServers.Served other,
                                 final MirrorRepository repository) {
        return repository.kind() != MirrorRepository.Kind.PLAYER
                || other.onIt(level, shell -> MirrorDisk.release(shell, repository)).syncable();
    }

    /* What {@code served}'s mirror lacks of {@code repository} to hold it complete. */
    private static List<MirrorIndex.Entry> lacked(final ServerLevel level, final MirrorServers.Served served,
                                                  final MirrorRepository repository) {
        return MirrorMedia.lacking(MirrorRepositories.catalogue(repository), served.held(level, repository));
    }

    /*
     * What {@code held} lacks of {@code theirs}: the packages it has not, and, of a player's repository, those it has
     * at another version, as the player published them again.
     */
    private static List<MirrorIndex.Entry> lacking(final MirrorRepository repository,
                                                   final Map<String, MirrorIndex.Entry> theirs,
                                                   final Map<String, MirrorIndex.Entry> held) {
        final List<MirrorIndex.Entry> out = new ArrayList<>();
        for (final MirrorIndex.Entry entry : theirs.values()) {
            final MirrorIndex.Entry ours = held.get(entry.name());
            if (ours == null || repository.kind() == MirrorRepository.Kind.PLAYER
                    && !ours.version().equals(entry.version())) {
                out.add(entry);
            }
        }
        return out;
    }
}
