/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.social;

import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.niHost;

import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.client.os.KnotApp;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.KnotActionPayload;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.computers.operation.payload.files.FileAccess;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.program.KnotHubs;
import dev.jstech.computers.program.KnotRepository;
import dev.jstech.computers.program.KnotWorkingCopy;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.host.Hosts;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The KnotHub as a Knot window reaches it: the network's own hub, or one across a federation that lets this network
 * see it. Its repositories are top folders of what it keeps; a folder of the machine is a working copy of the one
 * named as it is. A commit reads the ticked files off the machine's disk and saves them in one go; a pull or a clone
 * writes the repository's newest files back the same way; making a repository commits a whole folder.
 */
public final class KnotPayloads {

    /**
     * The longest line of a comparison the answer carries. A source may have a longer one, and the payload's cap
     * throws when handed more: one long line would stop the whole window rather than being shown short.
     */
    private static final int MAX_DIFF_LINE = 240;

    private KnotPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, KnotActionPayload.TYPE, KnotActionPayload.STREAM_CODEC,
                ComputerAccess.machine(KnotActionPayload::hostPos), KnotPayloads::handle);
        registrar.playToClient(KnotStatePayload.TYPE, KnotStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(KnotPayloads::handleState));
    }

    private static void handle(final KnotActionPayload payload, final ServerPlayer player, final ServerLevel level) {
        final IComputerTerminalHost terminal = niHost(player, level, payload.hostPos(), payload.monitorPos());
        final KnotHubs.Reach reach = terminal == null ? null : KnotHubs.of(level, terminal.networkUuid());
        final ServerServices.Host host = reach == null || !reach.see() ? null : reach.host();
        final KnotRepository repository = host == null ? null : host.holder().knotAt(host.slot());
        if (repository == null) {
            PacketDistributor.sendToPlayer(player, KnotStatePayload.none().answering(payload.hostPos(),
                    payload.where().folder()));
            return;
        }
        final Machine machine = machineOf(payload, level);
        final String folder = payload.where().folder();
        // A folder is the working copy of the repository named as it is, unless the window named another.
        final String repo = payload.where().repo().isEmpty() ? leafOf(folder) : payload.where().repo();
        final Text note;
        if (machine.why() != null) {
            note = payload.action() == KnotActionPayload.LOOK ? Text.EMPTY : machine.why();
        } else {
            note = switch (payload.action()) {
                case KnotActionPayload.COMMIT -> reach.send()
                        ? commit(payload, player, level, host, repository, machine, repo)
                        : KnotStatePayload.MAY_NOT_SEND.text();
                case KnotActionPayload.PULL -> pull(level, repository, machine, repo, folder, false);
                case KnotActionPayload.CLONE -> pull(level, repository, machine, repo, folder, true);
                case KnotActionPayload.MAKE -> reach.send() ? make(player, level, host, repository, machine, folder)
                        : KnotStatePayload.MAY_NOT_SEND.text();
                default -> Text.EMPTY;
            };
        }
        PacketDistributor.sendToPlayer(player, stateOf(host, repository, machine, repo, folder, payload, note)
                .answering(payload.hostPos(), folder));
    }

    /* The machine the window is on, its system disk and the kind of its file system; or why there is none. */
    private static Machine machineOf(final KnotActionPayload payload, final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost computer)) {
            return new Machine(null, ItemStack.EMPTY, FilesystemKind.NONE, KnotStatePayload.NO_COMPUTER.text());
        }
        final ItemStack disk = computer.systemDisk();
        final FilesystemKind kind = FileAccess.filesystemKindOf(computer);
        return disk.isEmpty() || kind == FilesystemKind.NONE
                ? new Machine(computer, disk, kind, KnotStatePayload.NO_SYSTEM_DISK.text())
                : new Machine(computer, disk, kind, null);
    }

    /* The ticked files, as the working copy has them, saved in one commit; a file it no longer has, as gone. */
    private static Text commit(final KnotActionPayload payload, final ServerPlayer player, final ServerLevel level,
                               final ServerServices.Host host, final KnotRepository repository,
                               final Machine machine, final String repo) {
        if (payload.files().isEmpty()) {
            return KnotStatePayload.NOTHING_PICKED.text();
        }
        final Map<String, String> local = KnotWorkingCopy.read(machine.disk(), machine.kind(),
                payload.where().folder());
        final Map<String, String> changed = new LinkedHashMap<>();
        for (final String file : payload.files()) {
            // None when the folder no longer has it, which takes it out; a file with nothing in it is kept empty.
            changed.put(repo + "/" + file, local.get(file));
        }
        final int number = repository.commitAll(changed, player.getGameProfile().getName(), payload.message(),
                level.getDayTime());
        if (number == 0) {
            // A file that did change and was not taken is one more than the hub keeps.
            for (final Map.Entry<String, String> file : changed.entrySet()) {
                if (!Objects.equals(file.getValue(), repository.head(file.getKey()))) {
                    return KnotStatePayload.NO_ROOM_IN_HUB.text();
                }
            }
            return KnotStatePayload.NOTHING_CHANGED.text();
        }
        host.changed();
        // Of the files ticked only those that differ are in the commit, so it is asked how many it saved.
        return KnotStatePayload.COMMITTED.with(repository.filesOf(number).size(), number);
    }

    /*
     * The repository's newest files written into the working copy, each one that differs; a clone first refuses a
     * repository the hub does not keep, since it would make an empty folder.
     */
    private static Text pull(final ServerLevel level, final KnotRepository repository, final Machine machine,
                             final String repo, final String folder, final boolean clone) {
        final String prefix = repo + "/";
        final List<String> files = new ArrayList<>();
        for (final String kept : repository.files()) {
            if (kept.startsWith(prefix)) {
                files.add(kept);
            }
        }
        if (clone && files.isEmpty()) {
            return KnotStatePayload.NO_SUCH_REPOSITORY.with(repo);
        }
        final Map<String, String> local = KnotWorkingCopy.read(machine.disk(), machine.kind(), folder);
        // As git does, a clone goes into a new folder or an empty one, never over files already there.
        if (clone && !local.isEmpty()) {
            return KnotStatePayload.NOT_EMPTY.with(folder);
        }
        final List<String> edited = KnotWorkingCopy.uncommitted(repository, repo, local);
        if (!edited.isEmpty()) {
            // As git does: what was written here and never committed is not written over.
            return edited.size() == 1 ? KnotStatePayload.WOULD_OVERWRITE.with(edited.getFirst())
                    : KnotStatePayload.WOULD_OVERWRITE_MORE.with(edited.getFirst(), edited.size() - 1);
        }
        int written = 0;
        for (final String kept : files) {
            final String inside = kept.substring(prefix.length());
            final String head = repository.head(kept);
            if (head.equals(local.get(inside))) {
                continue;
            }
            final String path = folder + "/" + inside;
            final int slash = path.lastIndexOf('/');
            DiskFilesystem.mkdirs(machine.disk(), path.substring(0, slash), machine.kind());
            final DiskFilesystem.WriteResult result = DiskFilesystem.write(machine.disk(), path,
                    KnotWorkingCopy.typeOf(path), head, machine.computer().systemDiskFreeWeight(), machine.kind(),
                    level.getDayTime());
            if (result != DiskFilesystem.WriteResult.OK) {
                machine.computer().setChanged();
                return result == DiskFilesystem.WriteResult.DISK_FULL
                        ? KnotStatePayload.NO_ROOM.text() : KnotStatePayload.COULD_NOT_WRITE.with(path);
            }
            written++;
        }
        machine.computer().setChanged();
        return clone ? KnotStatePayload.CLONED.with(repo, folder) : KnotStatePayload.PULLED.with(written, folder);
    }

    /* A repository of a whole folder, named as the folder is, every file of it in its first commit. */
    private static Text make(final ServerPlayer player, final ServerLevel level, final ServerServices.Host host,
                             final KnotRepository repository, final Machine machine, final String folder) {
        final String repo = leafOf(folder);
        for (final KnotRepository.Hosted kept : repository.repositories()) {
            if (kept.name().equals(repo)) {
                return KnotStatePayload.ALREADY_A_REPOSITORY.with(repo);
            }
        }
        final Map<String, String> changed = new LinkedHashMap<>();
        for (final Map.Entry<String, String> file
                : KnotWorkingCopy.read(machine.disk(), machine.kind(), folder).entrySet()) {
            changed.put(repo + "/" + file.getKey(), file.getValue());
        }
        if (changed.isEmpty()) {
            return KnotStatePayload.NOTHING_CHANGED.text();
        }
        if (repository.commitAll(changed, player.getGameProfile().getName(), "Start " + repo,
                level.getDayTime()) == 0) {
            return KnotStatePayload.NO_ROOM_IN_HUB.text();
        }
        host.changed();
        return KnotStatePayload.MADE.with(repo, changed.size());
    }

    private static KnotStatePayload stateOf(final ServerServices.Host host, final KnotRepository repository,
                                            final Machine machine, final String repo, final String folder,
                                            final KnotActionPayload payload, final Text note) {
        final List<KnotStatePayload.Repo> repos = new ArrayList<>();
        for (final KnotRepository.Hosted kept : repository.repositories()) {
            if (repos.size() < KnotStatePayload.MAX_LIST) {
                repos.add(new KnotStatePayload.Repo(clip(kept.name()), kept.owner(), kept.commits(), kept.lastAt()));
            }
        }
        final List<KnotStatePayload.Change> changes = new ArrayList<>();
        final Map<String, String> local = machine.why() == null && !folder.isEmpty()
                ? KnotWorkingCopy.read(machine.disk(), machine.kind(), folder) : Map.of();
        if (!folder.isEmpty()) {
            for (final KnotRepository.Changed change : KnotWorkingCopy.changes(repository, repo, local)) {
                if (changes.size() < KnotStatePayload.MAX_LIST) {
                    changes.add(new KnotStatePayload.Change(clip(change.path()), change.kind()));
                }
            }
        }
        final List<KnotStatePayload.Commit> commits = new ArrayList<>();
        for (final KnotRepository.Commit commit : repository.commits(repo)) {
            if (commits.size() < KnotStatePayload.MAX_LIST) {
                commits.add(new KnotStatePayload.Commit(commit.number(), commit.author(), commit.message(),
                        commit.at(), commit.files()));
            }
        }
        // A commit named is the history's; none named, the window is on the working copy's changes.
        final int shown = payload.revision();
        final List<KnotStatePayload.Change> files = new ArrayList<>();
        final String prefix = repo + "/";
        for (final KnotRepository.Changed saved : repository.filesOf(shown)) {
            if (saved.path().startsWith(prefix) && files.size() < KnotStatePayload.MAX_LIST) {
                files.add(new KnotStatePayload.Change(clip(saved.path().substring(prefix.length())), saved.kind()));
            }
        }
        final String file = payload.file();
        final List<KnotStatePayload.DiffLine> lines = file.isEmpty() ? List.of()
                : shown > 0 ? diff(repository.at(prefix + file, shown - 1), repository.at(prefix + file, shown))
                : diff(repository.head(prefix + file), local.get(file));
        return new KnotStatePayload(
                new KnotStatePayload.Hub(new KnotStatePayload.Service(true,
                        TextBounds.clip(host.name(), KnotStatePayload.Service.MAX_HOST), repository.bytes(), note),
                        repos),
                new KnotStatePayload.Copy(clip(repo), clip(folder), changes),
                new KnotStatePayload.Log(commits, shown, files),
                new KnotStatePayload.Diff(clip(file), lines));
    }

    /* What changed from {@code before} to {@code after}, either of which may be no file at all. */
    private static List<KnotStatePayload.DiffLine> diff(final String before, final String after) {
        final List<KnotStatePayload.DiffLine> out = new ArrayList<>();
        for (final KnotRepository.DiffLine line : KnotRepository.diff(before == null ? "" : before,
                after == null ? "" : after)) {
            if (out.size() >= KnotStatePayload.MAX_DIFF) {
                break;
            }
            out.add(new KnotStatePayload.DiffLine(switch (line.kind()) {
                case ADDED -> KnotStatePayload.DiffLine.ADDED;
                case REMOVED -> KnotStatePayload.DiffLine.REMOVED;
                case CONTEXT -> KnotStatePayload.DiffLine.CONTEXT;
            }, TextBounds.clip(line.text(), MAX_DIFF_LINE)));
        }
        return out;
    }

    private static String leafOf(final String folder) {
        final int slash = folder.lastIndexOf('/');
        return slash >= 0 ? folder.substring(slash + 1) : folder;
    }

    private static String clip(final String path) {
        return TextBounds.clip(path, KnotStatePayload.MAX_PATH);
    }

    private static void handleState(final KnotStatePayload payload, final Player player) {
        KnotApp.accept(payload);
    }

    /* The machine a window is on, the disk and file system its working copies are on, and why it has none. */
    private record Machine(IOsHost computer, ItemStack disk, FilesystemKind kind, Text why) {
    }
}
