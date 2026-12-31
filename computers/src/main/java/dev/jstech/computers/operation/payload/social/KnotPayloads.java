/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.social;

import dev.jstech.computers.client.os.KnotApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.knot.IKnotStore;
import dev.jstech.computers.knot.KnotCommit;
import dev.jstech.computers.knot.KnotDiff;
import dev.jstech.computers.knot.KnotFolder;
import dev.jstech.computers.knot.KnotGraph;
import dev.jstech.computers.knot.KnotHistory;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.KnotActionPayload;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.computers.operation.payload.KnotStatePayload.Change;
import dev.jstech.computers.operation.payload.KnotStatePayload.Label;
import dev.jstech.computers.operation.payload.files.FileAccess;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.KnotAtMachine;
import dev.jstech.computers.program.cli.KnotTrips;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * Knot's window: what it asks is done to the repository in the folder it is on, on the machine's own disk, as the
 * prompt would do it, and the answer is how the repository stands after.
 */
@TextHolder
public final class KnotPayloads {

    public static final TextKey NO_SYSTEM_DISK = TextKey.of("jsc.knot.note.no_system_disk", "No system disk");
    public static final TextKey COMMITTED = TextKey.of("jsc.knot.note.committed", "Committed as %s");
    public static final TextKey ON_BRANCH = TextKey.of("jsc.knot.note.on_branch", "On branch %s");
    public static final TextKey MERGED = TextKey.of("jsc.knot.note.merged", "%s is in");
    public static final TextKey FETCHED = TextKey.of("jsc.knot.note.fetched", "Fetched from %s");
    public static final TextKey PUSHED = TextKey.of("jsc.knot.note.pushed", "Pushed %s to %s");
    public static final TextKey CLONED = TextKey.of("jsc.knot.note.cloned", "Cloned into %s");
    public static final TextKey BEGUN = TextKey.of("jsc.knot.note.begun", "A new repository in %s");
    public static final TextKey NOTHING_PICKED = TextKey.of("jsc.knot.note.nothing_picked", "No file is ticked");
    public static final TextKey LEFT = TextKey.of("jsc.knot.note.left", "The merge is left");
    public static final TextKey SETTLED = TextKey.of("jsc.knot.note.settled", "%s is settled");
    /** The most commits the window lists. */
    private static final int MOST_LOG = 500;
    /** The most lines of one comparison. */
    private static final int MOST_LINES = 4_000;

    private KnotPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, KnotActionPayload.TYPE, KnotActionPayload.STREAM_CODEC,
                ComputerAccess.machine(KnotActionPayload::hostPos), KnotPayloads::handle);
        registrar.playToClient(KnotStatePayload.TYPE, KnotStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(KnotPayloads::handleState));
    }

    private static void handle(final KnotActionPayload asked, final ServerPlayer player, final ServerLevel level) {
        PacketDistributor.sendToPlayer(player, answer(asked, player, level));
    }

    /** Does what a window asks, and says how the repository stands after. */
    public static KnotStatePayload answer(final KnotActionPayload asked, final ServerPlayer player,
                                          final ServerLevel level) {
        if (!(Hosts.at(level, asked.hostPos()) instanceof IOsHost machine) || machine.systemDisk().isEmpty()
                || FileAccess.filesystemKindOf(machine) == FilesystemKind.NONE) {
            return KnotStatePayload.none(asked.hostPos(), asked.folder(), NO_SYSTEM_DISK.text());
        }
        final KnotAtMachine knot = new KnotAtMachine(machine, level, player.getGameProfile().getName());
        if (asked.folder().isEmpty()) {
            return KnotStatePayload.none(asked.hostPos(), "", Text.EMPTY);
        }
        final Text note = act(asked, knot);
        final KnotFolder folder = KnotFolder.in(knot.files(asked.folder()));
        return folder == null ? KnotStatePayload.none(asked.hostPos(), asked.folder(), note)
                : state(asked, folder, note);
    }

    private static Text act(final KnotActionPayload asked, final KnotAtMachine knot) {
        if (asked.action() == KnotActionPayload.LOOK) {
            return Text.EMPTY;
        }
        final String first = asked.words().isEmpty() ? "" : asked.words().getFirst();
        final String second = asked.words().size() < 2 ? "" : asked.words().get(1);
        if (asked.action() == KnotActionPayload.INIT) {
            return KnotFolder.make(knot.files(asked.folder())) == null ? NO_SYSTEM_DISK.text()
                    : BEGUN.with(asked.folder());
        }
        if (asked.action() == KnotActionPayload.CLONE) {
            final KnotTrips.Trip trip = KnotTrips.clone(knot, first, asked.folder());
            return trip.why() != null ? trip.why() : CLONED.with(asked.folder());
        }
        final KnotFolder folder = KnotFolder.in(knot.files(asked.folder()));
        if (folder == null) {
            return Text.EMPTY;
        }
        return switch (asked.action()) {
            case KnotActionPayload.COMMIT -> commit(folder, knot, first,
                    asked.words().subList(Math.min(1, asked.words().size()), asked.words().size()));
            case KnotActionPayload.SWITCH -> done(folder.switchTo(first, false), first, ON_BRANCH.with(first));
            case KnotActionPayload.BRANCH -> KnotFolder.name(first)
                    ? done(folder.switchTo(first, true), first, ON_BRANCH.with(first))
                    : KnotTrips.badName(first);
            case KnotActionPayload.MERGE -> merge(folder, knot, first);
            case KnotActionPayload.FETCH -> {
                final KnotTrips.Trip trip = KnotTrips.fetch(knot, folder, first);
                yield trip.why() != null ? trip.why() : FETCHED.with(first);
            }
            case KnotActionPayload.PULL -> {
                final KnotTrips.Trip trip = KnotTrips.fetch(knot, folder, first);
                yield trip.why() != null ? trip.why() : merge(folder, knot, first + "/" + folder.branch());
            }
            case KnotActionPayload.PUSH -> {
                final KnotTrips.Trip trip = KnotTrips.push(knot, folder, first, folder.branch());
                yield trip.why() != null ? trip.why() : PUSHED.with(folder.branch(), first);
            }
            case KnotActionPayload.REMOTE -> {
                if (KnotFolder.name(first)) {
                    folder.remote(first, second.isBlank() ? null : second.strip());
                }
                yield Text.EMPTY;
            }
            case KnotActionPayload.SETTLE -> {
                knot.files(asked.folder()).write(first, second);
                yield folder.settle(first) ? SETTLED.with(first) : Text.EMPTY;
            }
            case KnotActionPayload.LEAVE -> folder.leaveMerge() ? LEFT.text() : Text.EMPTY;
            case KnotActionPayload.RESTORE -> {
                folder.restore(asked.words());
                yield Text.EMPTY;
            }
            default -> Text.EMPTY;
        };
    }

    /* The files ticked, and only those: what was added at a prompt and is not ticked here waits for the next. */
    private static Text commit(final KnotFolder folder, final KnotAtMachine knot, final String message,
                               final List<String> files) {
        final KnotFolder.Merging merging = folder.merging();
        if (files.isEmpty() && merging == null) {
            return NOTHING_PICKED.text();
        }
        if (merging == null) {
            folder.leaveOut(folder.staged().keySet());
        }
        folder.add(files);
        final KnotFolder.Done done = folder.commit(knot.author(), knot.now(),
                message.isBlank() && merging != null ? "Merge " + merging.name() : message);
        return done.ok() ? COMMITTED.with(KnotCommit.shortOf(done.commit())) : KnotTrips.refusal(done, "");
    }

    private static Text merge(final KnotFolder folder, final KnotAtMachine knot, final String name) {
        final String other = folder.named(name);
        return other == null ? KnotTrips.noSuch(name)
                : done(folder.merge(other, name, knot.author(), knot.now()), name, MERGED.with(name));
    }

    private static Text done(final KnotFolder.Done done, final String name, final Text well) {
        return done.ok() ? well : KnotTrips.refusal(done, name);
    }

    private static KnotStatePayload state(final KnotActionPayload asked, final KnotFolder folder, final Text note) {
        final KnotHistory history = folder.history();
        final Map<String, String> remotes = folder.remotes();
        final String remote = remotes.containsKey(KnotTrips.ORIGIN) || remotes.isEmpty() ? KnotTrips.ORIGIN
                : remotes.keySet().iterator().next();
        final String head = folder.head();
        final String seen = folder.seen(remote);
        final KnotFolder.Merging merging = folder.merging();
        final KnotStatePayload.Place place = new KnotStatePayload.Place(folder.branch(),
                List.copyOf(folder.branches().keySet()), remotes.containsKey(remote) ? remote : "",
                remotes.getOrDefault(remote, ""), history.ahead(head, seen),
                seen == null ? 0 : history.ahead(seen, head), folder.fetched(), merging == null ? "" : merging.name());
        final List<Change> changes = changes(folder, merging);
        final KnotCommit shown = asked.commit().isEmpty() ? null : history.commit(asked.commit());
        final List<Change> files = shown == null ? List.of()
                : history.changed(shown).stream().map(one -> Change.of(one, false)).toList();
        return new KnotStatePayload(asked.hostPos(), asked.folder(), true, note, place, changes,
                new KnotStatePayload.Log(rows(folder), shown == null ? "" : shown.id(),
                        shown == null ? "" : TextBounds.clip(shown.message(), 2_000), files),
                lines(asked, folder, shown, merging));
    }

    /* Everything different from the last commit, whether it was added at a prompt or not. */
    private static List<Change> changes(final KnotFolder folder, @Nullable final KnotFolder.Merging merging) {
        final Map<String, String> last = folder.history().files(folder.head());
        final Map<String, String> now = folder.now();
        final Set<String> paths = new TreeSet<>(last.keySet());
        paths.addAll(now.keySet());
        final List<Change> out = new ArrayList<>();
        for (final String path : paths) {
            final boolean unsettled = merging != null && merging.unsettled().contains(path);
            final String was = last.containsKey(path) ? folder.object(last.get(path)) : null;
            final String is = now.get(path);
            if (!unsettled && Objects.equals(was, is)) {
                continue;
            }
            final List<KnotDiff.Line> lines = KnotDiff.of(was, is);
            out.add(new Change(path, was == null ? KnotHistory.Kind.ADDED : is == null ? KnotHistory.Kind.DELETED
                    : KnotHistory.Kind.MODIFIED, KnotDiff.count(lines, KnotDiff.Kind.ADDED),
                    KnotDiff.count(lines, KnotDiff.Kind.REMOVED), unsettled));
        }
        return out;
    }

    private static List<KnotStatePayload.Row> rows(final KnotFolder folder) {
        final Map<String, String> refs = folder.refs();
        final List<KnotStatePayload.Row> out = new ArrayList<>();
        for (final KnotGraph.Row one : KnotGraph.of(folder.history().log(refs.values(), MOST_LOG),
                folder.branches().get(KnotFolder.MAIN))) {
            final List<Label> labels = new ArrayList<>();
            refs.forEach((ref, commit) -> {
                if (commit.equals(one.commit().id())) {
                    labels.add(ref.startsWith(IKnotStore.HEADS)
                            ? new Label(ref.substring(IKnotStore.HEADS.length()), Label.BRANCH)
                            : ref.startsWith(IKnotStore.TAGS)
                            ? new Label(ref.substring(IKnotStore.TAGS.length()), Label.TAG)
                            : new Label(ref.substring(IKnotStore.REMOTES.length()), Label.REMOTE));
                }
            });
            out.add(new KnotStatePayload.Row(one.commit().id(), one.commit().title(), one.commit().author(),
                    one.commit().at(), one.column(), one.lines(), labels));
        }
        return out;
    }

    private static KnotStatePayload.Lines lines(final KnotActionPayload asked, final KnotFolder folder,
                                                @Nullable final KnotCommit shown,
                                                @Nullable final KnotFolder.Merging merging) {
        final String file = asked.file();
        if (file.isEmpty()) {
            return KnotStatePayload.Lines.NONE;
        }
        final KnotHistory history = folder.history();
        if (shown == null && merging != null && merging.unsettled().contains(file)) {
            final KnotCommit ours = history.commit(folder.head());
            final KnotCommit theirs = history.commit(merging.other());
            return new KnotStatePayload.Lines(file, List.of(), folder.sides(file), List.of(
                    new KnotStatePayload.Side(folder.branch(), ours == null ? "" : ours.author(),
                            ours == null ? 0L : ours.at()),
                    new KnotStatePayload.Side(merging.name(), theirs == null ? "" : theirs.author(),
                            theirs == null ? 0L : theirs.at())));
        }
        final List<KnotDiff.Line> all = shown == null
                ? KnotDiff.of(history.text(folder.head(), file), folder.now().get(file))
                : KnotDiff.of(shown.parents().isEmpty() ? null : history.text(shown.parents().getFirst(), file),
                history.text(shown.id(), file));
        return new KnotStatePayload.Lines(file, KnotDiff.shown(all).stream().limit(MOST_LINES).map(line ->
                new KnotDiff.Line(line.kind(), line.before(), line.after(),
                        TextBounds.clip(line.text(), KnotStatePayload.MOST_LINE))).toList(), List.of(), List.of());
    }

    private static void handleState(final KnotStatePayload payload, final Player player) {
        KnotApp.accept(payload);
    }
}
