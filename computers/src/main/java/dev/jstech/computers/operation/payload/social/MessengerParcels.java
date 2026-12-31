/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.social;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.machine.MachineServices;
import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.Parcel;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.fs.CopyTiming;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.souk.SoukFiles;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import org.jetbrains.annotations.Nullable;

/**
 * The files and pictures sent on the Messenger. One is read off the sender's disk, travels to the service's server as
 * fast as the slowest cable on the way carries it, and waits there on that server's own disk; to somebody of another
 * network it goes on to their server too. Taken, it is written into the taker's Downloads folder.
 */
@TextHolder
final class MessengerParcels {

    /** The shortest a file takes to come, so whoever sends it sees it go and may still give it up. */
    private static final int LEAST_TICKS = 20;

    private static final TextKey NOT_THERE = TextKey.of("jsc.messenger.sent.not_there", "%s cannot be read");
    private static final TextKey NO_ROOM = TextKey.of("jsc.messenger.sent.no_room",
            "The Messenger's server has no room for %s");
    private static final TextKey NOT_A_PICTURE = TextKey.of("jsc.messenger.sent.not_a_picture", "%s is not a picture");
    private static final TextKey NOT_TAKEN = TextKey.of("jsc.messenger.sent.not_taken",
            "%s could not be written on this computer");
    private static final TextKey TAKEN = TextKey.of("jsc.messenger.sent.taken", "%s is in Downloads");
    private static final TextKey GONE = TextKey.of("jsc.messenger.sent.gone", "%s is not on the server any more");
    private static final TextKey ON_A_COMPUTER = TextKey.of("jsc.messenger.sent.on_a_computer",
            "Take it on a computer: a telephone has nowhere to put it");

    private MessengerParcels() {
    }

    /** What is about to be sent: its name, its text and how large it is; or why it cannot be. */
    record Read(String name, String content, long bytes, Text refused) {

        static Read no(final Text why) {
            return new Read("", "", 0L, why);
        }
    }

    /** Reads the file at {@code path} on the caller's computer, a picture when one is asked for. */
    static Read read(final MessengerCaller caller, final String path, final boolean picture) {
        final FileService files = filesOf(caller.computer());
        final ICliComputer.FsResult read = files == null ? null : files.readFile(path);
        final String name = SoukFiles.nameOf(path);
        if (read == null || !read.ok() || !read.entries().isEmpty()) {
            return Read.no(NOT_THERE.with(name));
        }
        if (picture && !isPicture(name)) {
            return Read.no(NOT_A_PICTURE.with(name));
        }
        final String content = read.message().english();
        return new Read(name, content, Math.max(files.sizeOf(path), content.length()), Text.EMPTY);
    }

    /** Whether a file of that name is one the Messenger shows. */
    static boolean isPicture(final String name) {
        final FileType type = FileType.ofPath(name);
        return type == FileType.PIX || type == FileType.PNG;
    }

    /** Puts what was read on the disk of the server at {@code place}; null when there is no room for it there. */
    @Nullable
    static Parcel put(final MessengerCaller caller, final MessengerPlace place, final Read read,
                      final boolean picture) {
        final IOsHost server = place.host().machine();
        final FileService files = filesOf(server);
        if (files == null) {
            return null;
        }
        final String folder = folderOf(server);
        makeAll(files, folder);
        String path = folder + "/" + place.now() + "-" + read.name();
        for (int n = 2; files.exists(path); n++) {
            path = folder + "/" + place.now() + "-" + n + "-" + read.name();
        }
        if (!files.installFile(path, read.content()).ok()) {
            return null;
        }
        final long due = place.now() + ticks(caller, place, read);
        return new Parcel(read.name(), read.bytes(), picture, Parcel.State.COMING, place.now(), due, path);
    }

    static Text noRoom(final Read read) {
        return NO_ROOM.with(read.name());
    }

    /** What came with the line, all of it here; or null while it is not. */
    @Nullable
    static String content(final MessengerPlace place, @Nullable final Parcel parcel) {
        if (parcel == null || !parcel.state().waits() || place.now() < parcel.due()) {
            return null;
        }
        final FileService files = filesOf(place.host().machine());
        final ICliComputer.FsResult read = files == null ? null : files.read(parcel.kept());
        return read == null || !read.ok() ? null : read.message().english();
    }

    /**
     * The caller takes what came with the line numbered {@code id}: a file sent to them alone is off the service's
     * disk after it, and a picture, or what a whole room was sent, stays for the others.
     */
    static Text take(final MessengerCaller caller, final MessengerPlace.Where where, final long id) {
        final MessengerLog log = where.place().book().log();
        final MessengerLine line = log.find(where.room(), id);
        final Parcel parcel = line == null ? null : line.parcel();
        if (parcel == null || !line.shownTo(where.who())) {
            return Text.EMPTY;
        }
        final String content = content(where.place(), parcel);
        if (content == null) {
            if (where.place().now() >= parcel.due() && parcel.state().waits()) {
                end(where, line, Parcel.State.LOST);
                return GONE.with(parcel.name());
            }
            return Text.EMPTY;
        }
        final FileService files = filesOf(caller.computer());
        if (files == null) {
            return caller.computer() == null ? ON_A_COMPUTER.text() : NOT_TAKEN.with(parcel.name());
        }
        final String saved = SoukFiles.save(caller.computer(), files, parcel.name(), content);
        if (saved.isEmpty()) {
            return NOT_TAKEN.with(parcel.name());
        }
        if (MessengerLog.isPrivate(where.room()) && !parcel.picture() && !line.from().equals(where.who())) {
            end(where, line, Parcel.State.TAKEN);
        }
        return TAKEN.with(SoukFiles.nameOf(saved));
    }

    /** The caller turns the file down, or, being who sent it, gives it up. */
    static void drop(final MessengerPlace.Where where, final long id) {
        final MessengerLine line = where.place().book().log().find(where.room(), id);
        final Parcel parcel = line == null ? null : line.parcel();
        if (parcel == null || !parcel.state().waits()) {
            return;
        }
        final boolean own = line.from().equals(where.who());
        // Of a room nobody turns a file down for the others; whoever sent it may still take it back.
        if (own || MessengerLog.isPrivate(where.room()) && !parcel.picture()) {
            end(where, line, own ? Parcel.State.CANCELLED : Parcel.State.REFUSED);
        }
    }

    /** Takes off the disk what no line of the service at {@code place} waits on any more. */
    static void sweep(final MessengerPlace place) {
        final FileService files = filesOf(place.host().machine());
        for (final Parcel gone : place.book().log().dropped()) {
            if (files != null) {
                files.deleteFile(gone.kept());
            }
        }
    }

    /* The file is taken, turned down or gone: here, and on the other's own service when they are of another network. */
    private static void end(final MessengerPlace.Where where, final MessengerLine line, final Parcel.State how) {
        final MessengerPlace place = where.place();
        place.book().log().change(where.room(), line.id(), was -> was.with(was.parcel().now(how)));
        final String other = MessengerLog.otherIn(where.room(), where.who());
        final MessengerPlace theirs = MessengerAddress.far(other) ? place.placeOf(other) : null;
        if (theirs == null) {
            return;
        }
        final String room = MessengerLog.privateRoom(MessengerAddress.bare(other), theirs.seen(place, where.who()));
        final String from = theirs.seen(place, line.from());
        for (final MessengerLine twin : theirs.book().log().room(room, from, MessengerLog.MOST_IN_A_ROOM)) {
            if (twin.at() == line.at() && twin.from().equals(from) && twin.parcel() != null
                    && twin.parcel().name().equals(line.parcel().name())) {
                theirs.book().log().change(room, twin.id(), was -> was.with(was.parcel().now(how)));
                theirs.changed();
                return;
            }
        }
    }

    /* How long it takes from the caller's machine to the server: the slowest of the cables, the Wi-Fi and the disks. */
    private static int ticks(final MessengerCaller caller, final MessengerPlace place, final Read read) {
        double rate = CopyTiming.diskRate(1);
        if (caller.device() != null) {
            final PortableLinks.Joined joined = PortableLinks.of(caller.level(), caller.device());
            rate = joined == null ? rate : CopyTiming.cableRate(joined.link().itemsPerTick());
        } else if (caller.computer() instanceof AbstractComputerBlockEntity here
                && place.host().holder() instanceof AbstractComputerBlockEntity there && here != there) {
            final long cable = here.slowestCableTo(caller.level(), there).map(DataLink::throughput)
                    .orElse(Long.MAX_VALUE);
            final long air = Math.min(here.ownLinkItemsPerTick(caller.level()),
                    there.ownLinkItemsPerTick(place.level()));
            rate = CopyTiming.slowest(rate, CopyTiming.cableRate(Math.min(cable, air)));
        }
        final long size = FsPaths.sizeMbEq(read.bytes(), DiskFilesystem.eraOf(place.host().machine().systemDisk()));
        return Math.max(LEAST_TICKS, CopyTiming.ticks(size, rate));
    }

    private static String folderOf(final IOsHost server) {
        final OsDef os = server.installedOs();
        return os != null && os.platform().unixLike() ? "C:/var/lib/messenger" : "C:/ProgramData/Messenger";
    }

    private static void makeAll(final FileService files, final String folder) {
        for (int at = folder.indexOf('/', 3); at > 0; at = folder.indexOf('/', at + 1)) {
            files.makeFolder(folder.substring(0, at));
        }
        files.makeFolder(folder);
    }

    @Nullable
    private static FileService filesOf(@Nullable final IOsHost machine) {
        final MachineServices services = machine == null ? null : machine.services();
        return services == null ? null : services.files();
    }
}
