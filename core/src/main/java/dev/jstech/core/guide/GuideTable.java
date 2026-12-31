/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.guide;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

/**
 * A table shaped to the width of a page's column, before it is placed: its columns side by side under a shaded head,
 * or, when they cannot stand side by side, each row laid out under the one before it.
 *
 * <p>Side by side, every column is at least as wide as its longest word, so no word is ever broken; the room left
 * over is shared out by how much each column holds, and a cell wraps between words only. Where a long name of code
 * would stack the table, a column of code breaks its words after a dot, a bracket or a comma instead, as a printed
 * reference does, and stands beside the others. Words are written small and a
 * column of nothing but data in the code font, a line of either eight pixels, the code standing two pixels higher so
 * both sit on one baseline. When the longest words of the columns are wider together than the column of the page, or
 * a column of words would be left too narrow to read, each row's first cell goes across the table in the heading's
 * colour, and the rest of the row under it in columns of their own; or, when not even those stand side by side, each
 * further cell under the one before, beside its column's head or, long, with the head run into its words. Of the
 * shapes it can take, a table takes the short one.
 *
 * <p>A row is a run of lines, so the layout can end a part of a table between two rows, and cut a row taller than a
 * page between two of its lines.
 */
final class GuideTable {

    private final int width;
    private final boolean stacked;
    private final int headHeight;
    private final List<Cell> head;
    private final List<Row> rows;
    /** The words wider than any room the table had for them, which had to be cut: none, in a table that reads well. */
    private final List<String> cut;

    /** The room between a column's edge and its words, on either side. */
    static final int PAD = 2;
    /** How far apart two lines of a table are: a line of small words, or of code. */
    static final int LINE = TextSize.SMALL.lineHeight();
    /**
     * How much higher a line of code stands than a line of small words: the code font has seven rows above its line
     * at its own size, small words five and a quarter, so code drawn two pixels higher shares their baseline.
     */
    static final int CODE_RISE = 2;
    /**
     * The room over the first line of a row, and under the last before the row's rule: the letters of a line stand at
     * its top, two and a half pixels of it empty under them, so words stand as far from the rule over as under them.
     */
    static final int ROW_TOP = 4;
    static final int ROW_BOTTOM = 3;
    /** The same over and under the heads on their shaded band. */
    static final int HEAD_TOP = 3;
    static final int HEAD_BOTTOM = 1;
    /** The room between a stacked row's name and the cells set in under it, and between one of those and the next. */
    static final int STACK_GAP = 2;
    /** How far a stacked row's cells are set in under its name. */
    static final int STACK_INDENT = 6;
    /** The room between a stacked row's heads and the cells beside them. */
    static final int INDENT_GAP = 6;
    /** The narrowest a column of words may be left: about nine letters of small text, two or three words a line. */
    static final int MIN_PROSE = 40;
    /**
     * The narrowest a column of words may be left beside a column of code broken to make room for it: about thirteen
     * letters, three or four words a line. Narrower, its rows read better stacked, where the words have half the table.
     */
    static final int MIN_PROSE_BESIDE_BROKEN_CODE = 60;
    /** How much taller columns side by side may stand than names over the rest before the names are the better read. */
    private static final double MUCH_SHORTER = 1.15;
    /** The same for two columns, which lose their head to the change, so it takes more to be worth it. */
    private static final double HALF_AS_TALL_AGAIN = 1.5;

    private GuideTable(final int width, final boolean stacked, final int headHeight, final List<Cell> head,
                       final List<Row> rows, final List<String> cut) {
        this.width = width;
        this.stacked = stacked;
        this.headHeight = headHeight;
        this.head = List.copyOf(head);
        this.rows = List.copyOf(rows);
        this.cut = List.copyOf(cut);
    }

    /** The table shaped to {@code width}, its words translated and measured through {@code text}. */
    static GuideTable shape(final GuideBlock.Table table, final int width, final IGuideText text) {
        return shape(table, width, text, target -> null, target -> null);
    }

    /**
     * The table shaped to {@code width}, a link in a cell written as a printed manual's table writes one: its words and
     * the number of the page it leads to, or the book that holds it.
     */
    static GuideTable shape(final GuideBlock.Table table, final int width, final IGuideText text,
                            final Function<String, String> numbers, final Function<String, String> elsewhere) {
        final List<String> heads = new ArrayList<>();
        if (table.headKeys().isEmpty()) {
            heads.add(text.text(GuideTexts.PROPERTY.key()));
            heads.add(text.text(GuideTexts.VALUE.key()));
        } else {
            for (final String key : table.headKeys()) {
                heads.add(text.text(key));
            }
        }
        final List<List<String>> cells = new ArrayList<>();
        for (final GuideBlock.TableRow row : table.rows()) {
            final List<String> written = new ArrayList<>();
            for (final GuideBlock.GuideValue cell : row.cells()) {
                written.add(cell instanceof GuideBlock.GuideValue.Words
                        ? GuideLinks.plain(text.valueText(cell), numbers, elsewhere,
                                target -> text.titleOf(target).isEmpty() ? null : text.titleOf(target))
                        : text.valueText(cell));
            }
            cells.add(written);
        }
        final TextSize[] sizes = new TextSize[heads.size()];
        for (int column = 0; column < sizes.length; column++) {
            final int at = column;
            final boolean data = !table.rows().isEmpty()
                    && table.rows().stream().allMatch(row -> row.cells().get(at).data());
            sizes[column] = data ? TextSize.CODE : TextSize.SMALL;
        }
        // A long name of code alone would stack the table: broken where code breaks, as a printed reference breaks it,
        // it keeps the columns side by side.
        int[] widths = widths(heads, cells, sizes, width, text, false);
        if (widths == null) {
            widths = widths(heads, cells, sizes, width, text, true);
        }
        GuideTable under = stacked(heads, cells, sizes, width, text);
        for (final GuideTable other : Arrays.asList(named(heads, cells, sizes, width, text),
                runIn(heads, cells, sizes, width, text))) {
            under = other != null && other.tall() < under.tall() ? other : under;
        }
        if (widths == null) {
            return under;
        }
        // Columns side by side read best, unless one is so narrow that names over the rest make it much shorter.
        final GuideTable beside = sideBySide(heads, cells, sizes, widths, width, text);
        final double shorter = heads.size() > 2 ? MUCH_SHORTER : HALF_AS_TALL_AGAIN;
        return under.height() * shorter < beside.height() ? under : beside;
    }

    /** Whether its rows are stacked under their names rather than all its columns side by side. */
    boolean stacked() {
        return this.stacked;
    }

    /** The words it had to cut, too wide for the room it had for them. */
    List<String> cut() {
        return this.cut;
    }

    /** How tall its head is; a stacked table has none, each row saying its heads. */
    int headHeight() {
        return this.headHeight;
    }

    int rows() {
        return this.rows.size();
    }

    /** How many lines a row runs to. */
    int lines(final int row) {
        return this.rows.get(row).lines().size();
    }

    /** How tall all its rows are together, its head left out. */
    int height() {
        int height = 0;
        for (int row = 0; row < this.rows.size(); row++) {
            height += this.height(row, 0, this.lines(row));
        }
        return height;
    }

    /* How tall it is whole, its head with it: the measure its shapes are told apart by. */
    private int tall() {
        return this.headHeight + this.height();
    }

    /** How tall the lines {@code from} to {@code to} of a row are, with the room over and under them. */
    int height(final int row, final int from, final int to) {
        final Row laid = this.rows.get(row);
        int height = ROW_TOP + ROW_BOTTOM;
        for (int line = from; line < to; line++) {
            height += laid.lines().get(line).pitch();
        }
        return height;
    }

    /** How many of a row's lines from {@code from} on fit in {@code room}; none when not even one does. */
    int fitting(final int row, final int from, final int room) {
        int to = from;
        while (to < this.lines(row) && this.height(row, from, to + 1) <= room) {
            to++;
        }
        return to - from;
    }

    /**
     * Where a row reads best parted, at line {@code line} or before it: a stacked row between two of its cells, never
     * right under its name, any other row anywhere; 0 when it has no such place there.
     */
    int partsAt(final int row, final int line) {
        final List<Line> laid = this.rows.get(row).lines();
        int at = Math.min(line, laid.size() - 1);
        while (this.stacked && at > 0 && !laid.get(at).parts()) {
            at--;
        }
        return at;
    }

    /** The head, its top left corner at {@code x}, {@code y}: a shaded band with the heads of the columns on it. */
    List<GuidePiece> head(final int x, final int y) {
        final List<GuidePiece> pieces = new ArrayList<>();
        if (this.headHeight == 0) {
            return pieces;
        }
        pieces.add(new GuidePiece.Box(x, y, this.width, this.headHeight, GuideStyle.SHADE, GuideStyle.SHADE));
        for (final Cell cell : this.head) {
            pieces.add(cell.at(x, y + HEAD_TOP));
        }
        return pieces;
    }

    /**
     * The lines {@code from} to {@code to} of a row, their top at {@code y}: under the last line of a row, its rule; a
     * row cut between two lines has none until it ends.
     */
    List<GuidePiece> slice(final int x, final int y, final int row, final int from, final int to) {
        final Row laid = this.rows.get(row);
        final List<GuidePiece> pieces = new ArrayList<>();
        int lineY = y + ROW_TOP;
        for (int line = from; line < to; line++) {
            final Line placed = laid.lines().get(line);
            for (final Cell cell : placed.cells()) {
                pieces.add(cell.at(x, lineY));
            }
            lineY += placed.pitch();
        }
        if (to == laid.lines().size()) {
            pieces.add(new GuidePiece.Rule(x, y + this.height(row, from, to) - 1, this.width, GuideStyle.RULE));
        }
        return pieces;
    }

    /**
     * How wide each column is when they stand side by side, or null when they cannot: when their longest words are
     * wider together than the room, or a column of words would be left too narrow to read. With {@code breakCode}, a
     * word of a column of code needs only the room of its widest piece between two marks code breaks after.
     */
    private static int[] widths(final List<String> heads, final List<List<String>> cells, final TextSize[] sizes,
                                final int width, final IGuideText text, final boolean breakCode) {
        final int columns = heads.size();
        final int[] least = new int[columns];
        final int[] most = new int[columns];
        int leastSum = 0;
        int mostSum = 0;
        final int narrowest = breakCode ? MIN_PROSE_BESIDE_BROKEN_CODE : MIN_PROSE;
        for (int column = 0; column < columns; column++) {
            final boolean code = sizes[column] == TextSize.CODE;
            int word = widestWord(heads.get(column), TextSize.SMALL_BOLD, text);
            int longest = 0;
            for (final List<String> row : cells) {
                word = Math.max(word, breakCode && code ? widestPiece(row.get(column), sizes[column], text)
                        : widestWord(row.get(column), sizes[column], text));
                longest = Math.max(longest, text.width(row.get(column), sizes[column]));
            }
            // A column of words gives up no more than its longest cell leaves it, its head running on under itself if
            // need be: a short one keeps its line, and a long one the room to be read in.
            least[column] = code ? word + 2 * PAD : Math.max(word + 2 * PAD, Math.min(longest + 2 * PAD, narrowest));
            most[column] = Math.max(longest, text.width(heads.get(column), TextSize.SMALL_BOLD)) + 2 * PAD;
            leastSum += least[column];
            mostSum += most[column];
        }
        if (leastSum > width) {
            return null;
        }
        final int[] widths = new int[columns];
        int given = 0;
        for (int column = 0; column < columns; column++) {
            if (mostSum <= width) {
                // Every cell fits on one line: the room left over is shared out by how much each column holds.
                widths[column] = most[column] + (int) ((long) (width - mostSum) * most[column] / mostSum);
            } else {
                widths[column] = least[column] + (int) ((long) (most[column] - least[column]) * (width - leastSum)
                        / (mostSum - leastSum));
            }
            given += widths[column];
        }
        widths[columns - 1] += width - given;
        if (mostSum > width) {
            GuideColumns.of(heads, cells, sizes, 2 * PAD, text).balance(widths, least);
        }
        return widths;
    }

    /** The columns side by side: the heads on the shaded band, each row's cells wrapped to their columns. */
    private static GuideTable sideBySide(final List<String> heads, final List<List<String>> cells,
                                         final TextSize[] sizes, final int[] widths, final int width,
                                         final IGuideText text) {
        final List<Cell> head = new ArrayList<>();
        final int headLines = headsAcross(head, heads, widths, 0, 0, text);
        final List<Row> rows = new ArrayList<>();
        for (final List<String> row : cells) {
            rows.add(new Row(cellsAcross(row, sizes, widths, 0, text)));
        }
        // Every column is as wide as its longest word, so side by side no word is ever cut.
        return new GuideTable(width, false, HEAD_TOP + headLines * LINE + HEAD_BOTTOM, head, rows, List.of());
    }

    /**
     * Each row's first cell across the table on lines of its own, in the heading's colour, and the rest of the row
     * under it in columns, set in a little: how a printed list of parts writes a long name over its short figures. The
     * head says both, the first head over the others. Null when the rest cannot stand side by side either, or when
     * there is no rest to speak of.
     */
    @Nullable
    private static GuideTable named(final List<String> heads, final List<List<String>> cells, final TextSize[] sizes,
                                    final int width, final IGuideText text) {
        if (heads.size() <= 2) {
            return null;
        }
        final List<String> under = heads.subList(1, heads.size());
        final List<List<String>> rest = cells.stream().map(row -> row.subList(1, row.size())).toList();
        final TextSize[] restSizes = Arrays.copyOfRange(sizes, 1, sizes.length);
        int[] widths = widths(under, rest, restSizes, width - STACK_INDENT, text, false);
        if (widths == null) {
            widths = widths(under, rest, restSizes, width - STACK_INDENT, text, true);
        }
        if (widths == null) {
            return null;
        }
        final int nameRoom = width - 2 * PAD;
        final List<Cell> head = new ArrayList<>();
        final int over = headsAcross(head, heads.subList(0, 1), new int[] {width}, 0, 0, text);
        final int headLines = over + headsAcross(head, under, widths, STACK_INDENT, over, text);
        final List<String> cut = new ArrayList<>();
        final List<Row> rows = new ArrayList<>();
        for (int at = 0; at < cells.size(); at++) {
            final String name = cells.get(at).getFirst();
            cut.addAll(tooWide(name, nameRoom, sizes[0], text));
            final List<Line> lines = nameLines(name, nameRoom, sizes[0], text);
            lines.addAll(cellsAcross(rest.get(at), restSizes, widths, STACK_INDENT, text));
            rows.add(new Row(lines));
        }
        return new GuideTable(width, true, HEAD_TOP + headLines * LINE + HEAD_BOTTOM, head, rows, cut);
    }

    /** Adds the heads of columns that wide to {@code head}, from {@code left} and line {@code top}; says how many lines. */
    private static int headsAcross(final List<Cell> head, final List<String> heads, final int[] widths,
                                   final int left, final int top, final IGuideText text) {
        int most = 1;
        int x = left;
        for (int column = 0; column < heads.size(); column++) {
            final List<String> lines = GuideLayout.wrap(heads.get(column), widths[column] - 2 * PAD,
                    TextSize.SMALL_BOLD, text);
            for (int line = 0; line < lines.size(); line++) {
                head.add(new Cell(x + PAD, (top + line) * LINE, lines.get(line), TextSize.SMALL_BOLD,
                        GuideStyle.INK));
            }
            most = Math.max(most, lines.size());
            x += widths[column];
        }
        return most;
    }

    /** The lines a row's cells run to beside one another, each wrapped to its column, the first at {@code left}. */
    private static List<Line> cellsAcross(final List<String> row, final TextSize[] sizes, final int[] widths,
                                          final int left, final IGuideText text) {
        final List<List<String>> wrapped = new ArrayList<>();
        int count = 1;
        for (int column = 0; column < row.size(); column++) {
            final List<String> lines = GuideLayout.wrap(row.get(column), widths[column] - 2 * PAD, sizes[column],
                    text);
            wrapped.add(lines);
            count = Math.max(count, lines.size());
        }
        final List<Line> lines = new ArrayList<>();
        for (int line = 0; line < count; line++) {
            final List<Cell> placed = new ArrayList<>();
            int cellX = left;
            for (int column = 0; column < row.size(); column++) {
                if (line < wrapped.get(column).size()) {
                    placed.add(new Cell(cellX + PAD, rise(sizes[column]), wrapped.get(column).get(line),
                            sizes[column], GuideStyle.INK));
                }
                cellX += widths[column];
            }
            // A row stacked under its name is never parted right under it, and anywhere else between two lines.
            lines.add(new Line(LINE, placed, line > 0));
        }
        return lines;
    }

    /**
     * The rows stacked: each row's first cell on lines of its own across the table, in the heading's colour, then each
     * further cell set in under it beside its column's head, small and faint, as a reference lists a code, what it
     * says, what it means and how to fix it. With one cell more than the name there is nothing to tell apart, so it
     * stands under the name alone, across the room it is set in to.
     */
    private static GuideTable stacked(final List<String> heads, final List<List<String>> cells,
                                      final TextSize[] sizes, final int width, final IGuideText text) {
        final boolean labelled = heads.size() > 2;
        int widest = 0;
        for (int column = 1; labelled && column < heads.size(); column++) {
            widest = Math.max(widest, text.width(heads.get(column), TextSize.SMALL_BOLD));
        }
        final int headRoom = headRoom(widest, heads, cells, sizes, width, text);
        final int cellX = PAD + STACK_INDENT + (labelled ? headRoom + INDENT_GAP : 0);
        final int nameRoom = width - 2 * PAD;
        final int cellRoom = width - PAD - cellX;
        final List<String> cut = new ArrayList<>();
        for (int column = 1; labelled && column < heads.size(); column++) {
            cut.addAll(tooWide(heads.get(column), headRoom, TextSize.SMALL_BOLD, text));
        }
        final List<Row> rows = new ArrayList<>();
        for (final List<String> row : cells) {
            cut.addAll(tooWide(row.getFirst(), nameRoom, sizes[0], text));
            final List<Line> lines = nameLines(row.getFirst(), nameRoom, sizes[0], text);
            for (int column = 1; column < heads.size(); column++) {
                cut.addAll(tooWide(row.get(column), cellRoom, sizes[column], text));
                lines.add(lines.removeLast().apart(STACK_GAP));
                final List<String> labels = labelled
                        ? GuideLayout.wrap(heads.get(column), headRoom, TextSize.SMALL_BOLD, text) : List.of();
                final List<String> words = GuideLayout.wrap(row.get(column), cellRoom, sizes[column], text);
                for (int line = 0; line < Math.max(labels.size(), words.size()); line++) {
                    final List<Cell> placed = new ArrayList<>();
                    if (line < labels.size()) {
                        placed.add(new Cell(PAD + STACK_INDENT, 0, labels.get(line), TextSize.SMALL_BOLD,
                                GuideStyle.FAINT));
                    }
                    if (line < words.size()) {
                        placed.add(new Cell(cellX, rise(sizes[column]), words.get(line), sizes[column],
                                GuideStyle.INK));
                    }
                    lines.add(new Line(LINE, placed, line == 0 && column > 1));
                }
            }
            rows.add(new Row(lines));
        }
        return new GuideTable(width, true, 0, List.of(), rows, cut);
    }

    /**
     * The rows stacked with each cell's head run into its own words, which go on under it across the whole room: how a
     * dictionary writes its labels, for cells of long words, which a column kept for the heads would leave half a page
     * to. A head as wide as most of the room stands on a line of its own. Null for a table with no heads to run in.
     */
    @Nullable
    private static GuideTable runIn(final List<String> heads, final List<List<String>> cells, final TextSize[] sizes,
                                    final int width, final IGuideText text) {
        if (heads.size() <= 2) {
            return null;
        }
        final int nameRoom = width - 2 * PAD;
        final int left = PAD + STACK_INDENT;
        final int room = width - PAD - left;
        final List<String> cut = new ArrayList<>();
        final List<Row> rows = new ArrayList<>();
        for (final List<String> row : cells) {
            cut.addAll(tooWide(row.getFirst(), nameRoom, sizes[0], text));
            final List<Line> lines = nameLines(row.getFirst(), nameRoom, sizes[0], text);
            for (int column = 1; column < heads.size(); column++) {
                cut.addAll(tooWide(row.get(column), room, sizes[column], text));
                lines.add(lines.removeLast().apart(STACK_GAP));
                final int label = text.width(heads.get(column), TextSize.SMALL_BOLD) + INDENT_GAP;
                final Cell head = new Cell(left, 0, heads.get(column), TextSize.SMALL_BOLD, GuideStyle.FAINT);
                final String beside = label > room * 3 / 5 ? ""
                        : GuideLayout.wrap(row.get(column), room - label, sizes[column], text).getFirst();
                // A first word too wide for the room beside the head begins under it, whole.
                final boolean fits = !beside.isEmpty() && widestWord(beside, sizes[column], text) <= room - label
                        && (beside.length() == row.get(column).length() || row.get(column).charAt(beside.length()) == ' ');
                lines.add(new Line(LINE, fits ? List.of(head, new Cell(left + label, rise(sizes[column]), beside,
                        sizes[column], GuideStyle.INK)) : List.of(head), column > 1));
                final String rest = row.get(column).substring(fits ? beside.length() : 0).strip();
                if (!rest.isEmpty()) {
                    for (final String line : GuideLayout.wrap(rest, room, sizes[column], text)) {
                        lines.add(new Line(LINE, List.of(new Cell(left, rise(sizes[column]), line, sizes[column],
                                GuideStyle.INK))));
                    }
                }
            }
            rows.add(new Row(lines));
        }
        return new GuideTable(width, true, 0, List.of(), rows, cut);
    }

    /** The lines a stacked row's name runs to across the table, in the heading's colour. */
    private static List<Line> nameLines(final String name, final int room, final TextSize size,
                                        final IGuideText text) {
        final List<Line> lines = new ArrayList<>();
        for (final String line : GuideLayout.wrap(name, room, size, text)) {
            lines.add(new Line(LINE, List.of(new Cell(PAD, rise(size), line, size, GuideStyle.HEADING))));
        }
        return lines;
    }

    /**
     * How wide a stacked table's heads stand: what the longest needs when that is two fifths of the table or less; past
     * that two fifths, a half or all it needs, whichever leaves the table shortest, so a long head beside short amounts
     * stands on one line and one beside long words runs on under itself.
     */
    private static int headRoom(final int widest, final List<String> heads, final List<List<String>> cells,
                                final TextSize[] sizes, final int width, final IGuideText text) {
        final int share = width * 2 / 5 - STACK_INDENT;
        if (widest <= share) {
            return widest;
        }
        // Wider, the heads never take the room a cell's longest word needs to stand whole.
        int word = 0;
        int headWord = 0;
        for (int column = 1; column < heads.size(); column++) {
            headWord = Math.max(headWord, widestWord(heads.get(column), TextSize.SMALL_BOLD, text));
            for (final List<String> row : cells) {
                word = Math.max(word, widestPiece(row.get(column), sizes[column], text));
            }
        }
        final int most = width - 2 * PAD - STACK_INDENT - INDENT_GAP - word;
        // Nor is a head's own longest word cut while the cells leave it room.
        final int least = Math.max(share, Math.min(headWord, most));
        int best = least;
        int shortest = linesWith(least, heads, cells, sizes, width, text);
        for (final int room : new int[] {Math.min(widest, width / 2 - STACK_INDENT),
                Math.min(widest, width * 3 / 5 - STACK_INDENT)}) {
            final int lines = room > most ? Integer.MAX_VALUE
                    : linesWith(room, heads, cells, sizes, width, text);
            if (lines < shortest) {
                shortest = lines;
                best = room;
            }
        }
        return best;
    }

    /** How many lines the cells of a stacked table run to with its heads that wide. */
    private static int linesWith(final int headRoom, final List<String> heads, final List<List<String>> cells,
                                 final TextSize[] sizes, final int width, final IGuideText text) {
        final int cellRoom = width - 2 * PAD - STACK_INDENT - headRoom - INDENT_GAP;
        final int[] labels = new int[heads.size()];
        for (int column = 1; column < heads.size(); column++) {
            labels[column] = GuideLayout.wrap(heads.get(column), headRoom, TextSize.SMALL_BOLD, text).size();
        }
        int lines = 0;
        for (final List<String> row : cells) {
            for (int column = 1; column < heads.size(); column++) {
                lines += Math.max(labels[column],
                        GuideLayout.wrap(row.get(column), cellRoom, sizes[column], text).size());
            }
        }
        return lines;
    }

    /**
     * The words wider than the room that wrapping them there cuts between two letters: a path or a piece of code
     * broken where it breaks (after a slash, a dot, a bracket...) is not cut.
     */
    private static List<String> tooWide(final String words, final int room, final TextSize size,
                                        final IGuideText text) {
        final List<String> wide = new ArrayList<>();
        for (final String word : words.split(" ")) {
            if (!word.isEmpty() && text.width(word, size) > room && cutBetweenLetters(word, room, size, text)) {
                wide.add(word);
            }
        }
        return wide;
    }

    /** Whether breaking the word into lines of that room needs a cut where nothing breaks. */
    private static boolean cutBetweenLetters(final String word, final int room, final TextSize size,
                                             final IGuideText text) {
        int at = 0;
        final List<String> pieces = GuideLayout.pieces(word, room, size, text);
        for (int i = 0; i < pieces.size() - 1; i++) {
            at += pieces.get(i).length();
            if (!GuideLayout.breaksBefore(word, at)) {
                return true;
            }
        }
        return false;
    }

    /** How far a line of text at that size is raised above a line of small words, so the two share a baseline. */
    private static int rise(final TextSize size) {
        return size == TextSize.CODE ? -CODE_RISE : 0;
    }

    /** How wide the widest of the words is, the room a column needs to break none of them. */
    private static int widestWord(final String words, final TextSize size, final IGuideText text) {
        int widest = 0;
        for (final String word : words.split(" ")) {
            widest = Math.max(widest, text.width(word, size));
        }
        return widest;
    }

    /*
     * How wide the widest piece of the words is, each word of code broken after the marks code breaks after (a dot, a
     * bracket, a comma, a slash...): the least room a column of code needs, its words broken where they read on.
     */
    private static int widestPiece(final String words, final TextSize size, final IGuideText text) {
        int widest = 0;
        for (final String word : words.split(" ")) {
            int from = 0;
            for (int at = 1; at < word.length(); at++) {
                if (GuideLayout.breaksAfterMark(word, at)) {
                    widest = Math.max(widest, text.width(word.substring(from, at), size));
                    from = at;
                }
            }
            widest = Math.max(widest, text.width(word.substring(from), size));
        }
        return widest;
    }

    /**
     * A piece of text of a table, placed from the table's left edge and the top of its line.
     *
     * @param x      how far in from the table's left edge
     * @param y      how far down from the top of its line, less when it is raised
     * @param text   the words
     * @param size   their size
     * @param colour their colour
     */
    private record Cell(int x, int y, String text, TextSize size, String colour) {

        GuidePiece.Text at(final int left, final int top) {
            return new GuidePiece.Text(left + this.x, top + this.y, this.text, this.size, this.colour, "");
        }
    }

    /**
     * A line of a row: how far it is to the next, what stands on it, and whether the row reads well parted before it,
     * as between two cells of a stacked one.
     */
    private record Line(int pitch, List<Cell> cells, boolean parts) {

        Line(final int pitch, final List<Cell> cells) {
            this(pitch, cells, false);
        }

        /** The same line, the next that much farther from it. */
        Line apart(final int more) {
            return new Line(this.pitch + more, this.cells, this.parts);
        }
    }

    /** A row: its lines. */
    private record Row(List<Line> lines) {
    }
}
