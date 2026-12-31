/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.core.text.Glob;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * The DOS family's {@code dir}: what a folder holds, a line each with when it was last written and how big it is, and
 * the switches it has always taken, before or after the folder's name.
 */
@TextHolder
final class DosDirCommand implements ICliCommand {

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.dir.summary", "list the contents of a directory");
    private static final TextKey USAGE =
            TextKey.of("jsc.cli.dos.dir.usage", "[directory] [/S] [/B] [/W] [/P] [/A:D|-D] [/O:N|S|D|E|G]");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.dos.dir.about", "Lists what a directory holds, or only"
            + " the files a name with a * or a ? in it matches: when each was last written, how big it is, and its"
            + " name. Switches go before the directory or after it.");
    private static final TextKey DEEP =
            TextKey.of("jsc.cli.dos.dir.option.deep", "the directories inside it too, one after the other");
    private static final TextKey BARE = TextKey.of("jsc.cli.dos.dir.option.bare", "only the names");
    private static final TextKey WIDE = TextKey.of("jsc.cli.dos.dir.option.wide", "only the names, across the glass");
    private static final TextKey KIND = TextKey.of("jsc.cli.dos.dir.option.kind",
            "only directories, or with a dash only files");
    private static final TextKey ORDER = TextKey.of("jsc.cli.dos.dir.option.order",
            "by name, size, date, extension or directories first; with a dash the other way round");
    private static final TextKey DIRECTORY_OF = TextKey.of("jsc.cli.dos.dir.directory_of", " Directory of %s");
    private static final TextKey NOT_FOUND = TextKey.of("jsc.cli.dos.dir.not_found", "File Not Found");
    private static final TextKey TOTALS = TextKey.of("jsc.cli.dos.dir.totals", "%s File(s), %s Dir(s), %s mB");
    private static final TextKey LISTED = TextKey.of("jsc.cli.dos.dir.listed", "Total Files Listed:");
    private static final TextKey INVALID_SWITCH =
            TextKey.of("jsc.cli.dos.dir.invalid_switch", "Invalid switch - \"%s\".");
    /*
     * How wide the column saying when a file was last written is, as narrow as the longest stamp and no narrower: every
     * column it takes is one the name does not have, and the name is what has to be read and typed back.
     */
    private static final int STAMP_W = 14;
    /* The least the one saying how big it is takes, which <DIR> stands in for. */
    private static final int SIZE_W = 10;
    private static final int GAP = 2;
    /* How deep /S goes, and how many directories it lists. */
    private static final int DEEPEST = 24;
    private static final int MOST_FOLDERS = 256;

    @Override
    public CommandScope scope() {
        return CommandScope.on(CommandScope.DOS_SYSTEMS).needing(CommandScope.Need.FILES);
    }

    @Override
    public String name() {
        return "dir";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.FILES;
    }

    @Override
    public Text summary() {
        return SUMMARY.text();
    }

    @Override
    public Text usage() {
        return USAGE.text();
    }

    @Override
    public List<Text> description() {
        return List.of(ABOUT.text());
    }

    @Override
    public List<Option> options() {
        return List.of(new Option("/S", DEEP), new Option("/B", BARE), new Option("/W", WIDE),
                new Option("/A:D", KIND), new Option("/O:N", ORDER));
    }

    @Override
    public void run(final CliContext ctx) {
        final Asked asked = Asked.of(ctx.args());
        if (!asked.wrong().isEmpty()) {
            ctx.out().error(INVALID_SWITCH.with(asked.wrong()));
            return;
        }
        /*
         * What follows the last backslash may be a wildcard (dir *.txt) or the name of one file (dir C:\b.ark):
         * either way the listing is of the folder it is in, of what matches it alone, as DIR has always done.
         */
        final String place = asked.place();
        final int cut = Math.max(place.lastIndexOf('\\'), place.lastIndexOf('/'));
        final String last = place.substring(cut + 1);
        String dir = place;
        String pattern = "";
        if (last.contains("*") || last.contains("?")) {
            dir = place.substring(0, cut + 1);
            pattern = last;
        }
        ICliComputer.FsResult result = ctx.computer().listDisk(dir);
        if (pattern.isEmpty() && !last.isEmpty() && (!result.ok() || result.entries().isEmpty())
                && ctx.computer().readFile(place).ok()) {
            dir = place.substring(0, cut + 1);
            pattern = last;
            result = ctx.computer().listDisk(dir);
        }
        if (!result.ok()) {
            ctx.out().error(result.message());
            return;
        }
        final Listing listing = new Listing(ctx, asked, pattern);
        listing.folder(dir, result.entries(), 0);
        listing.end();
    }

    /**
     * What a line asked for.
     *
     * @param place  the folder, or the files of one, as it was typed
     * @param deep   {@code /S}
     * @param bare   {@code /B}
     * @param wide   {@code /W}
     * @param kind   {@code d} for only the directories, {@code f} for only the files, a blank for both
     * @param order  what they are put in order by, a blank for as they are kept
     * @param turned whether that order is the other way round
     * @param wrong  the first switch there is not, as it was typed, or empty
     */
    private record Asked(String place, boolean deep, boolean bare, boolean wide, char kind, char order,
                         boolean turned, String wrong) {

        static Asked of(final List<String> args) {
            final List<String> place = new ArrayList<>();
            boolean deep = false;
            boolean bare = false;
            boolean wide = false;
            char kind = ' ';
            char order = ' ';
            boolean turned = false;
            String wrong = "";
            for (final String arg : args) {
                // A switch may be written against the one before it: dir /s/b.
                if (!arg.startsWith("/") || arg.length() < 2) {
                    place.add(arg);
                    continue;
                }
                for (final String one : arg.substring(1).toLowerCase(Locale.ROOT).split("/")) {
                    final String rest = one.isEmpty() ? "" : one.substring(1).replace(":", "");
                    final boolean not = rest.startsWith("-");
                    final char what = rest.length() > (not ? 1 : 0) ? rest.charAt(not ? 1 : 0) : ' ';
                    switch (one.isEmpty() ? ' ' : one.charAt(0)) {
                        case 's' -> deep = true;
                        case 'b' -> bare = true;
                        case 'w', 'd' -> wide = true;
                        // The glass scrolls back here, so there is no page to stop at the end of.
                        case 'p', 'q', 'l', 'n' -> { }
                        case 'a' -> kind = what == 'd' ? not ? 'f' : 'd' : ' ';
                        case 'o' -> {
                            order = what == ' ' ? 'n' : what;
                            turned = not;
                        }
                        default -> wrong = wrong.isEmpty() ? one : wrong;
                    }
                }
            }
            return new Asked(String.join(" ", place), deep, bare, wide, kind, order, turned, wrong);
        }
    }

    /** One listing being printed, folder after folder, and what it comes to. */
    private static final class Listing {

        private final CliContext ctx;
        private final Asked asked;
        private final String pattern;
        private int files;
        private int dirs;
        private long weight;
        private int folders;

        Listing(final CliContext ctx, final Asked asked, final String pattern) {
            this.ctx = ctx;
            this.asked = asked;
            this.pattern = pattern;
        }

        /* Prints what the folder {@code dir} holds, and what is in the ones inside it when all are asked for. */
        void folder(final String dir, final List<ICliComputer.FsEntry> held, final int depth) {
            this.folders++;
            final String whole = DosPath.resolve(this.ctx.computer().currentLocation(), dir).dosPath();
            final List<ICliComputer.FsEntry> entries = ordered(held.stream().filter(this::wanted).toList());
            // With /S a folder with nothing to show in it is passed by, and only a search that found none says so.
            if (!entries.isEmpty() || !this.asked.deep()) {
                print(whole, entries);
            }
            if (!this.asked.deep() || depth >= DEEPEST) {
                return;
            }
            for (final ICliComputer.FsEntry entry : held) {
                if (entry.isDir() && this.folders < MOST_FOLDERS) {
                    final String inside = DosCarrying.inside(whole, entry.name());
                    folder(inside, this.ctx.computer().listDisk(inside).entries(), depth + 1);
                }
            }
        }

        /* What it all came to, which only a listing of several folders says at its end. */
        void end() {
            if (this.asked.deep() && this.files + this.dirs == 0) {
                this.ctx.out().dim(NOT_FOUND);
            } else if (this.asked.deep() && !this.asked.bare()) {
                this.ctx.out().blank();
                this.ctx.out().dim(LISTED);
                this.ctx.out().dim(totals(this.files, this.dirs, this.weight));
            }
        }

        private boolean wanted(final ICliComputer.FsEntry entry) {
            return (this.asked.kind() == ' ' || this.asked.kind() == 'd' == entry.isDir())
                    && (this.pattern.isEmpty() || Glob.matches(this.pattern, entry.name(), true));
        }

        private List<ICliComputer.FsEntry> ordered(final List<ICliComputer.FsEntry> entries) {
            final Comparator<ICliComputer.FsEntry> by = switch (this.asked.order()) {
                case 'n' -> Comparator.comparing(entry -> entry.name().toLowerCase(Locale.ROOT));
                case 's' -> Comparator.comparingLong(ICliComputer.FsEntry::weightMbEq);
                case 'd' -> Comparator.comparingLong(ICliComputer.FsEntry::modified);
                case 'e' -> Comparator.comparing(entry -> entry.ext().toLowerCase(Locale.ROOT));
                case 'g' -> Comparator.comparing(ICliComputer.FsEntry::isDir, Comparator.reverseOrder());
                default -> null;
            };
            return by == null ? entries : entries.stream().sorted(this.asked.turned() ? by.reversed() : by).toList();
        }

        private void print(final String whole, final List<ICliComputer.FsEntry> entries) {
            int foundFiles = 0;
            int foundDirs = 0;
            long found = 0L;
            for (final ICliComputer.FsEntry entry : entries) {
                foundDirs += entry.isDir() ? 1 : 0;
                foundFiles += entry.isDir() ? 0 : 1;
                found += entry.isDir() ? 0L : entry.weightMbEq();
            }
            this.files += foundFiles;
            this.dirs += foundDirs;
            this.weight += found;
            if (this.asked.bare()) {
                if (entries.isEmpty()) {
                    this.ctx.out().dim(NOT_FOUND);
                }
                // With /S a name alone would not say which folder it is in, so each is printed whole.
                entries.forEach(entry -> this.ctx.out().line(this.asked.deep()
                        ? DosCarrying.inside(whole, entry.name()) : entry.name()));
                return;
            }
            if (this.folders > 1) {
                this.ctx.out().blank();
            }
            this.ctx.out().accent(DIRECTORY_OF.with(whole));
            this.ctx.out().blank();
            if (entries.isEmpty()) {
                this.ctx.out().dim(NOT_FOUND);
                return;
            }
            if (this.asked.wide()) {
                across(entries);
            } else {
                lines(entries);
            }
            this.ctx.out().blank();
            this.ctx.out().dim(totals(foundFiles, foundDirs, found));
        }

        /*
         * Columns, the way DIR has always printed them: when it was last written, how big it is, and then the name. The
         * name goes last on purpose, because it is the one thing that has no width anybody can plan for, and a listing
         * whose last column runs long is still a listing that lines up. Every column is data, the marks included:
         * <DIR>, a unit and [RO] are what the listing has always printed, in every language DOS was sold in.
         */
        private void lines(final List<ICliComputer.FsEntry> entries) {
            // The size column is as wide as the largest size in it, so a large file's is read whole and lined up.
            int sizeW = SIZE_W;
            for (final ICliComputer.FsEntry entry : entries) {
                sizeW = Math.max(sizeW, entry.isDir() ? 0 : size(entry).length() + GAP);
            }
            for (final ICliComputer.FsEntry entry : entries) {
                final String stamp = CliText.pad(Stamps.of(entry.modified()), STAMP_W);
                this.ctx.out().line(Text.literal(stamp + (entry.isDir() ? CliText.pad("<DIR>", sizeW) + entry.name()
                        : CliText.padLeft(size(entry), sizeW - GAP) + "  " + entry.name()
                                + (entry.readOnly() ? "  [RO]" : ""))));
            }
        }

        /* The names alone, as many to a line as the glass takes, a directory's in square brackets. */
        private void across(final List<ICliComputer.FsEntry> entries) {
            final List<String> names =
                    entries.stream().map(entry -> entry.isDir() ? "[" + entry.name() + "]" : entry.name()).toList();
            final int column = names.stream().mapToInt(String::length).max().orElse(0) + GAP;
            final int columns = Math.max(1, this.ctx.out().width() / column);
            for (int from = 0; from < names.size(); from += columns) {
                final StringBuilder line = new StringBuilder();
                for (final String name : names.subList(from, Math.min(names.size(), from + columns))) {
                    line.append(CliText.pad(name, column));
                }
                this.ctx.out().line(line.toString().stripTrailing());
            }
        }

        private static Text totals(final int files, final int dirs, final long weight) {
            return TOTALS.with(CliText.group(files), CliText.group(dirs), CliText.group(weight));
        }

        private static String size(final ICliComputer.FsEntry entry) {
            return CliText.group(entry.weightMbEq()) + " mB";
        }
    }
}
