/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Sizes;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * Many files packed into one, and taken back out again.
 *
 * <p>The archive really weighs less than what went into it, which is the whole reason it exists: a disk in
 * this mod counts the bytes of what is on it, so packing a folder of logs away is how a small disk is made to
 * stretch. Text that repeats itself packs hardest, so a log collapses much further than a config does, and
 * the player learns that by watching the numbers rather than by being told.
 *
 * <p>The listing at the top is left as plain text on purpose. Opening an archive to see what is inside it
 * then costs nothing, because the names, the types and the original sizes are readable without unpacking
 * anything at all.
 *
 * <p>This class is pure and carries no Minecraft dependency.
 */
@TextHolder
public final class Archive {

    /** What every archive starts with, so a file that is not one is recognised before it is read. */
    public static final String MAGIC = "JSARK1";

    /** The extension an archive is written under. */
    public static final String EXTENSION = "ark";

    /** How many files one archive may hold, so a bad read cannot ask for an unbounded list. */
    public static final int MAX_ENTRIES = 512;

    private static final String SEPARATOR = "\t";
    private static final char NEWLINE = '\n';
    /* The bytes a flushed deflate stream ends a stretch with, which a stream packed in one go has none of. */
    private static final int FLUSH_MARK = 4;

    /* Why a set of files could not be packed, in the words the player is told. */
    private static final TextKey AT_LEAST_ONE =
            TextKey.of("jsc.archive.at_least_one", "An archive must hold at least one file");
    private static final TextKey AT_MOST = TextKey.of("jsc.archive.at_most", "An archive holds at most %s files");
    private static final TextKey NO_TAB_OR_NEWLINE =
            TextKey.of("jsc.archive.no_tab_or_newline", "A file name may not hold a tab or a newline: %s");
    private static final TextKey SAME_NAME =
            TextKey.of("jsc.archive.same_name", "Two files would be archived under the name %s");
    private static final TextKey BLANK_NAME =
            TextKey.of("jsc.archive.blank_name", "A file named only with spaces cannot go in an archive");

    /**
     * Files that cannot be packed together, and why, in words for the player. Still an illegal argument, so a
     * caller that only asks whether packing worked needs to know nothing more.
     */
    public static final class Refused extends IllegalArgumentException {

        private final transient Text text;

        Refused(final Text text) {
            super(text.english());
            this.text = text;
        }

        public Text text() {
            return this.text;
        }
    }

    /**
     * One file inside an archive, as the listing at the top of it says.
     *
     * @param originalBytes  how many bytes of the packed text are this file's
     * @param recordingBytes for a recording, what the recording it names weighs, which packing does not shrink;
     *                       0 for any other file
     */
    public record Entry(String name, FileType type, int originalBytes, long recordingBytes) {

        public Entry {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("an archived file must have a name");
            }
            if (type == null) {
                throw new IllegalArgumentException("an archived file must have a type");
            }
            if (originalBytes < 0 || recordingBytes < 0) {
                throw new IllegalArgumentException("an archived file cannot have negative size");
            }
        }

        /** A file that is not a recording. */
        public Entry(final String name, final FileType type, final int originalBytes) {
            this(name, type, originalBytes, 0L);
        }

        /** What the file weighed before it was packed: its text, or the recording it names. */
        public long weighs() {
            return type.recording() && recordingBytes > 0 ? recordingBytes : originalBytes;
        }
    }

    private Archive() {
    }

    /** Whether this content is an archive, judged by what it starts with. */
    public static boolean isArchive(final String content) {
        return content != null && content.startsWith(MAGIC);
    }

    /**
     * Packs files into one archive.
     *
     * <p>The contents are joined and compressed together rather than one at a time, which is what lets two
     * similar files cost barely more than one of them.
     */
    public static String pack(final List<StoredFile> files) {
        if (files == null || files.isEmpty()) {
            throw new Refused(AT_LEAST_ONE.text());
        }
        if (files.size() > MAX_ENTRIES) {
            throw new Refused(AT_MOST.with(MAX_ENTRIES));
        }
        final StringBuilder header = new StringBuilder(MAGIC).append(NEWLINE);
        final StringBuilder joined = new StringBuilder();
        final Set<String> names = new HashSet<>();
        for (final StoredFile file : files) {
            final String name = leaf(file.path());
            if (name.indexOf(SEPARATOR.charAt(0)) >= 0 || name.indexOf(NEWLINE) >= 0) {
                throw new Refused(NO_TAB_OR_NEWLINE.with(name));
            }
            // The listing reads no file back by a blank name, so every file after it would come out shifted.
            if (name.isBlank()) {
                throw new Refused(BLANK_NAME.text());
            }
            /*
             * A file keeps only its own name inside, so two files of the same name from different folders
             * would become one on the way out. Refused rather than silently swallowed.
             */
            if (!names.add(name)) {
                throw new Refused(SAME_NAME.with(name));
            }
            final int bytes = file.content().getBytes(StandardCharsets.UTF_8).length;
            header.append(name).append(SEPARATOR)
                    .append(file.type().extension()).append(SEPARATOR)
                    .append(bytes);
            /*
             * A recording packs down to the few lines naming it, but the song itself is already as small as it
             * gets, so the listing says what it weighs and the archive keeps weighing that.
             */
            if (file.type().recording()) {
                header.append(SEPARATOR).append(file.byteSize());
            }
            header.append(NEWLINE);
            joined.append(file.content());
        }
        header.append(NEWLINE);
        header.append(encode(joined.toString()));
        return MachineSeal.sealed(FileType.ARK, header.toString());
    }

    /**
     * What an archive says it holds, read from its listing alone.
     *
     * <p>Nothing is decompressed here, so opening a large archive to look at it is as cheap as opening a
     * short text file. A listing that does not parse gives an empty list rather than throwing, because a
     * damaged file on a disk is a thing a player can produce and should not be a crash.
     */
    public static List<Entry> entries(final String content) {
        final List<Entry> out = new ArrayList<>();
        if (!isArchive(content)) {
            return out;
        }
        final String[] lines = content.split("\n", -1);
        for (int i = 1; i < lines.length && out.size() < MAX_ENTRIES; i++) {
            if (lines[i].isEmpty()) {
                break; // the blank line ends the listing and the payload follows it
            }
            final String[] parts = lines[i].split(SEPARATOR, -1);
            if (parts.length != 3 && parts.length != 4) {
                continue;
            }
            try {
                out.add(new Entry(parts[0], FileType.of(parts[1].toLowerCase(Locale.ROOT)),
                        Integer.parseInt(parts[2]), parts.length == 4 ? Long.parseLong(parts[3]) : 0L));
            } catch (final IllegalArgumentException malformed) {
                // One unreadable line does not make the rest of the listing unreadable.
            }
        }
        return out;
    }

    /**
     * Takes every file back out of an archive.
     *
     * <p>Gives an empty list when the archive is not one, or when its payload does not match its listing,
     * which is the only honest answer for a file that has been damaged.
     */
    public static List<StoredFile> unpack(final String content) {
        final List<Entry> entries = entries(content);
        final byte[] bytes = payloadBytes(content, entries);
        if (bytes == null) {
            return List.of();
        }
        // What an archive this world packed holds is what it was as it went in, a model from before the seals too.
        final boolean packedHere = MachineSeal.holds(FileType.ARK, content);
        final List<StoredFile> out = new ArrayList<>(entries.size());
        int at = 0;
        for (final Entry entry : entries) {
            /*
             * Compared the other way round on purpose. A listing edited by hand can name a size near the
             * largest a number holds, and adding it to the position would wrap round to a negative one,
             * which passes a test written as a sum and then reads off the end of the payload.
             */
            if (entry.originalBytes() > bytes.length - at) {
                return List.of(); // the listing promises more than the payload holds
            }
            final int end = at + entry.originalBytes();
            final String held = new String(bytes, at, entry.originalBytes(), StandardCharsets.UTF_8);
            out.add(new StoredFile(entry.name(), entry.type(), packedHere ? MachineSeal.sealed(entry.type(), held)
                    : held));
            at = end;
        }
        // A listing that leaves part of the payload unread has lost a line, and the files after it would be wrong.
        return at == bytes.length ? out : List.of();
    }

    /** One file back out of an archive by name, or null when it is not in there. */
    public static StoredFile unpackOne(final String content, final String name) {
        for (final StoredFile file : unpack(content)) {
            if (file.path().equals(name)) {
                return file;
            }
        }
        return null;
    }

    /**
     * What packing saved of each file inside, in whole percent of what it weighed, in the listing's order. The files
     * are packed together, so each counts for what it adds to the ones before it: a second log like the first adds
     * next to nothing. A recording saves nothing, its song being as small as it gets. Empty for an archive that does
     * not unpack.
     */
    public static List<Integer> savings(final String content) {
        final List<Entry> entries = entries(content);
        final byte[] bytes = payloadBytes(content, entries);
        if (bytes == null) {
            return List.of();
        }
        final List<Integer> out = new ArrayList<>(entries.size());
        final Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        try {
            int at = 0;
            for (final Entry entry : entries) {
                if (entry.originalBytes() > bytes.length - at) {
                    return List.of(); // the listing promises more than the payload holds
                }
                final long added = packedBytes(deflater, bytes, at, entry.originalBytes());
                out.add(entry.type().recording() || entry.originalBytes() == 0 ? 0
                        : (int) Math.max(0L, 100L - added * 100L / entry.originalBytes()));
                at += entry.originalBytes();
            }
        } finally {
            deflater.end();
        }
        return out;
    }

    /** What the files inside weighed before they were packed, in raw bytes. */
    public static long originalBytes(final String content) {
        long total = 0L;
        for (final Entry entry : entries(content)) {
            total = Sizes.plus(total, entry.weighs());
        }
        return total;
    }

    /** What the recordings inside weigh, which the archive weighs on top of its own text. */
    public static long recordingBytes(final String content) {
        if (!isArchive(content)) {
            return 0L;
        }
        long total = 0L;
        for (final Entry entry : entries(content)) {
            if (entry.type().recording()) {
                // Held at the largest a size can say: a listing written by hand must not add up past it to nothing.
                total = Sizes.plus(total, entry.recordingBytes());
            }
        }
        return total;
    }

    /** The name a file keeps inside an archive, which is its own and not the folder it came from. */
    public static String leaf(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    /**
     * The files of {@code entries} one after another, unpacked, or null when there is none or the payload is damaged.
     * Taken out no further than the listing says there is: a few letters can be packed text of tens of megabytes.
     */
    private static byte[] payloadBytes(final String content, final List<Entry> entries) {
        final String payload = entries.isEmpty() ? null : payloadOf(content);
        if (payload == null) {
            return null;
        }
        long promised = 0L;
        for (final Entry entry : entries) {
            promised += entry.originalBytes();
        }
        return decode(payload, promised);
    }

    /**
     * What the next {@code length} bytes add to what {@code deflater} packed so far, as the archive writes it: its
     * four letters for every three bytes, without the mark that parts one file from the next here and not there.
     */
    private static long packedBytes(final Deflater deflater, final byte[] bytes, final int from, final int length) {
        final byte[] buffer = new byte[4096];
        deflater.setInput(bytes, from, length);
        long added = -FLUSH_MARK;
        int made;
        do {
            made = deflater.deflate(buffer, 0, buffer.length, Deflater.SYNC_FLUSH);
            added += made;
        } while (made == buffer.length);
        return Math.max(0L, added) * 4L / 3L;
    }

    /** Everything after the blank line that ends the listing, or null when there is no such line. */
    private static String payloadOf(final String content) {
        final String packed = ScanFile.body(content);
        final int split = packed.indexOf("\n\n");
        return split < 0 ? null : packed.substring(split + 2);
    }

    /** Compresses text and writes it as characters that cost one byte each on a disk. */
    private static String encode(final String text) {
        final byte[] raw = text.getBytes(StandardCharsets.UTF_8);
        final Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION);
        try {
            deflater.setInput(raw);
            deflater.finish();
            /*
             * Sized for the worst case deflate has, which is a little larger than the input, so a file of
             * random-looking text never silently loses its tail to a buffer that was too small.
             */
            final byte[] buffer = new byte[raw.length + raw.length / 8 + 64];
            final int size = deflater.deflate(buffer);
            final byte[] packed = new byte[size];
            System.arraycopy(buffer, 0, packed, 0, size);
            return Base64.getEncoder().encodeToString(packed);
        } finally {
            deflater.end();
        }
    }

    /**
     * Takes the compressed text back as its bytes, or null when it is not what it claims to be: damaged, or longer
     * than the {@code most} bytes its listing says, where it stops.
     */
    private static byte[] decode(final String encoded, final long most) {
        final byte[] packed;
        try {
            packed = Base64.getDecoder().decode(encoded.strip());
        } catch (final IllegalArgumentException notBase64) {
            return null;
        }
        final Inflater inflater = new Inflater();
        try {
            inflater.setInput(packed);
            final byte[] buffer = new byte[4096];
            final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            while (!inflater.finished()) {
                final int read = inflater.inflate(buffer);
                if (read == 0 && (inflater.needsInput() || inflater.needsDictionary())) {
                    return null; // truncated payload
                }
                if (bytes.size() + (long) read > most) {
                    return null; // more than the listing holds, so a line of it is lost or was never there
                }
                bytes.write(buffer, 0, read);
            }
            return bytes.toByteArray();
        } catch (final DataFormatException damaged) {
            return null;
        } finally {
            inflater.end();
        }
    }
}
