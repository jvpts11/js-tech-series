/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.InstallerActionPayload;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.disk.DiskSizes;
import dev.jstech.computers.os.disk.LinuxDisks;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.install.DiskSpot;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.MountPicks;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Linux Mint's "Something else": the disks laid out as a table to make, change and delete partitions on, each with the
 * folder of the system that goes on it. A change to the table is written as it is made, as the installer's other
 * partition tools write theirs; Install Now puts the system on the partition mounted at {@code /}, formatted or kept,
 * and every other folder on the partition the player gave it.
 */
@PaletteHolder
public final class MintPartitionPage {

    private final Consumer<InstallerActionPayload> send;
    private final IHostAddress host;
    private final IHostAddress monitor;
    private final Runnable back;
    private final Runnable quit;
    private final Runnable confirm;
    private final List<ShellPen.Hit> hits = new ArrayList<>();
    /* The partitions made in this page, whose Format? is ticked. */
    private final Set<MountPicks.Place> made = new HashSet<>();
    private final MountPicks picks = new MountPicks();
    private InstallerFlow flow;
    /* The chosen row: a disk's slot and the start of the spot on it, or -1 for a disk row itself. */
    private int chosenSlot = -1;
    private long chosenStart = -1L;
    /* What the system's own partition is formatted with at install, and whether it is. */
    private boolean rootFormat = true;
    private String rootFs = FileSystemType.EXT4.serializedName();
    private boolean noRoot;
    /* The first row the table shows, of a list longer than it is. */
    private int firstRow;
    /* Where the glass was drawn last, for a press to be found on it. */
    private int glassX;
    private int glassY;
    @Nullable
    private MintPartitionForm form;
    @Nullable
    private DropList disks;

    /** The page's colours, as the approved picture draws them. */
    static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "installer/mint_partitioner",
            new Colours(0xFFFAFAFA, 0xFF2F2F2F, 0xFF6E6E6E, 0xFFB0B0B0, 0xFF6AB04A, 0xFFEBEBEB, 0xFFFFFFFF, 0xFFC4C4C4,
                    0xFFECECEC, 0xFF9A9A9A, 0xFFDFF0D5, 0xFF2F5A1A, 0xFF3A7BD5, 0xFF2E6FBF, 0xFF6AB04A, 0xFF9AD07A,
                    0xFFC07A2A, 0xFFDCDCDC, 0xFFB03A3A, 0x50000000, 0x30000000));
    /** A tick in a box, and the arrow of a list that opens. */
    static final String[] TICK = {"....X", "...X.", "X.X..", ".X..."};
    static final float BIG = 1.5F;
    static final float SMALL = ShellPen.SMALL;
    static final float THIN = ShellPen.THIN;
    static final int BUTTON_H = 13;
    /** The window on the live desktop, in its pixels, and how far its page's things stand from its edges. */
    public static final int WIN_X = 24;
    public static final int WIN_Y = 10;
    public static final int WIN_W = 464;
    public static final int WIN_H = 298;
    private static final int PAD = 16;
    private static final int WIDE = WIN_W - 2 * PAD - 2;
    private static final int ROW = 14;
    private static final int HEAD_H = 14;
    private static final int TABLE_ROWS = 8;
    private static final int LEGEND = 72;
    private static final int SCROLL_W = 4;
    private static final int[] COLUMNS = {92, 46, 66, 42, 56, 50, 78};
    private static final TextKey[] HEADS = {MintPartitionTexts.DEVICE, MintPartitionTexts.TYPE,
        MintPartitionTexts.MOUNT, MintPartitionTexts.FORMAT, MintPartitionTexts.SIZE, MintPartitionTexts.USED,
        MintPartitionTexts.SYSTEM};
    private static final int TICKED = 3;
    private static final int SIZED = 4;
    private static final int FILLED = 5;
    /* The row of squares that says how far the installer is: this page is its fourth of seven. */
    private static final int STEPS = 7;
    private static final int STEP = 4;
    private static final int FORM_X = 116;
    private static final int FORM_Y = 52;

    public MintPartitionPage(final Consumer<InstallerActionPayload> send, final IHostAddress host,
                             final IHostAddress monitor, final Runnable back, final Runnable quit,
                             final Runnable confirm) {
        this.send = send;
        this.host = host;
        this.monitor = monitor;
        this.back = back;
        this.quit = quit;
        this.confirm = confirm;
    }

    /** The colours it is drawn in, as the palette names them. */
    record Colours(int window, int ink, int dim, int off, int accent, int header, int field, int edge, int line,
                   int box, int chosen, int chosenInk, int firmware, int other, int linux, int linuxToo, int swap,
                   int free, int warn, int veil, int shade) {
    }

    /* A row of the table: a disk, or one of its partitions or free spaces; a disk's own row starts nowhere on it. */
    private record Row(InstallerFlow.Disk disk, @Nullable DiskSpot spot) {

        long start() {
            return this.spot == null ? -1L : this.spot.startMb();
        }
    }

    /** The installer as the machine last told it. */
    public void accept(final InstallerFlow given) {
        this.flow = given;
    }

    /** Draws the page in its window on the glass whose corner is at {@code (x, y)}. */
    public void paint(final GuiGraphics g, final Font font, final int x, final int y, final int mouseX,
                      final int mouseY, final int blink) {
        this.hits.clear();
        this.glassX = x;
        this.glassY = y;
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(LiveWindow.TIMES, LiveWindow.TIMES, 1.0F);
        final Colours c = PALETTE.get();
        final ShellPen pen = new ShellPen(g, font, this.hits, this.across(mouseX), this.down(mouseY));
        this.page(pen, c, WIN_X, WIN_Y + LiveWindow.BAR);
        if (this.disks != null) {
            this.disks.draw(pen, c);
        }
        if (this.form != null) {
            // What stands behind the form waits for it: nothing of the page can be pressed.
            this.hits.clear();
            pen.rect(WIN_X, WIN_Y + LiveWindow.BAR, WIN_W, WIN_H - LiveWindow.BAR, c.veil());
            this.form.draw(pen, c, FORM_X, FORM_Y, blink);
        }
        g.pose().popPose();
    }

    public boolean click(final double mx, final double my) {
        final DropList open = this.disks;
        final boolean pressed = ShellPen.press(this.hits, (mx - this.glassX) / LiveWindow.TIMES,
                (my - this.glassY) / LiveWindow.TIMES);
        if (open != null && open == this.disks) {
            this.disks = null;
        }
        return pressed || this.form != null;
    }

    /** The middle of the thing that goes by {@code id} as the page was last drawn, on the glass; null when none does. */
    @Nullable
    public int[] point(final String id) {
        final int[] at = ShellPen.point(this.hits, id);
        return at == null ? null : new int[] {Math.round(this.glassX + at[0] * LiveWindow.TIMES),
            Math.round(this.glassY + at[1] * LiveWindow.TIMES)};
    }

    public boolean key(final int key) {
        if (this.form != null) {
            this.form.key(key);
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            this.installNow();
            return true;
        }
        if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) {
            this.step(key == GLFW.GLFW_KEY_DOWN ? 1 : -1);
            return true;
        }
        return false;
    }

    /** Escape drops what is open, a list before the form it belongs to, nothing of it done; false when nothing is. */
    public boolean escape() {
        if (this.disks != null) {
            this.disks = null;
            return true;
        }
        if (this.form == null) {
            return false;
        }
        if (!this.form.escape()) {
            this.form = null;
        }
        return true;
    }

    /** The wheel moves the table, when it has more rows than it shows; false when it does not. */
    public boolean scrolled(final double delta) {
        if (this.form != null || this.flow == null || this.rows().size() <= TABLE_ROWS) {
            return false;
        }
        this.scrollBy(delta > 0 ? -1 : 1);
        return true;
    }

    public boolean typed(final char letter) {
        return this.form != null && this.form.typed(letter);
    }

    /**
     * Declares what is chosen on it and what its form holds, each thing's name after {@code page}: everybody at the
     * installer lays the disks out on one table.
     */
    public void shares(final String page, final SharedFields fields) {
        fields.number(page + "chosen", () -> this.chosenSlot, to -> this.chosenSlot = to)
                .whole(page + "start", () -> this.chosenStart, to -> this.chosenStart = to)
                .on(page + "root_format", () -> this.rootFormat, to -> this.rootFormat = to)
                .text(page + "root_fs", () -> this.rootFs, to -> this.rootFs = to)
                .on(page + "no_root", () -> this.noRoot, to -> this.noRoot = to)
                .number(page + "row", () -> this.firstRow, to -> this.firstRow = Math.max(0, to))
                .words(page + "picks", this.picks::written, this.picks::read)
                .words(page + "made", this::madeWritten, this::madeRead)
                .words(page + "form", () -> this.form == null ? List.of() : this.form.written(), this::formRead);
    }

    /** The partitions of {@code disk} made or formatted in the table, which its own changes have written already. */
    public List<DiskSpot> writtenAnew(final InstallerFlow.Disk disk) {
        return this.made.stream().filter(place -> place.slot() == disk.slot())
                .map(place -> this.spotAt(disk, place.startMb()))
                .filter(spot -> spot != null && spot.number() != DiskSpot.FREE).toList();
    }

    /* ---- what the form asks and tells ---- */

    MountPicks picks() {
        return this.picks;
    }

    void closeForm() {
        this.form = null;
    }

    /** The partition starting there, by the short name the table has for it. */
    String shortName(final MountPicks.Place place) {
        for (final InstallerFlow.Disk disk : this.flow.disks()) {
            final DiskSpot spot = disk.slot() == place.slot() ? this.spotAt(disk, place.startMb()) : null;
            if (spot != null) {
                return shortName(this.deviceOf(disk), spot.number());
            }
        }
        return "";
    }

    /** A partition made of free space, with that file system; it holds nothing, so it counts as formatted. */
    void make(final MountPicks.Place place, final long sizeMb, final String fs) {
        this.send.accept(InstallerActionPayload.newPartition(this.host, this.monitor, place.slot(), place.startMb(),
                sizeMb, fs));
        this.made.add(place);
    }

    void format(final MountPicks.Place place, final int number, final String fs) {
        this.send.accept(InstallerActionPayload.formatPartition(this.host, this.monitor, place.slot(), number, fs));
        this.made.add(place);
    }

    /** The folder {@code folder} goes on that partition, or none when it is null; the system's is formatted so. */
    void mount(final MountPicks.Place place, @Nullable final String folder, final String fs, final boolean format) {
        this.picks.leave(place);
        if (folder == null) {
            return;
        }
        this.picks.put(folder, place);
        this.noRoot = false;
        if (folder.equals(MountPicks.ROOT)) {
            this.rootFs = fs;
            this.rootFormat = format;
        }
    }

    boolean rootIsFormatted() {
        return this.rootFormat;
    }

    /* ---- the page ---- */

    private void page(final ShellPen pen, final Colours c, final int x, final int y) {
        pen.rect(x, y, WIN_W, WIN_H - LiveWindow.BAR, c.window());
        if (this.flow == null) {
            return;
        }
        pen.text(ShellPen.say(MintPartitionTexts.HEADING), x + 14, y + 8, c.ink(), BIG);
        final int left = x + PAD;
        final InstallerFlow.Disk disk = this.chosenDisk();
        if (disk != null) {
            this.bar(pen, c, disk, left, y + 28);
        }
        final float end = this.table(pen, c, left, y + 68);
        this.tools(pen, c, left, end + 5);
        this.bootLoader(pen, c, left, end + 23);
        if (this.noRoot) {
            pen.text(pen.cut(ShellPen.say(MintPartitionTexts.NO_ROOT), WIDE, SMALL), left, end + 52, c.warn(), SMALL);
        }
        final int foot = y + WIN_H - LiveWindow.BAR;
        for (int i = 0; i < STEPS; i++) {
            pen.rect(x + WIN_W / 2.0F - 27 + i * 8, foot - 13, 4, 4, i < STEP ? c.accent() : c.free());
        }
        float right = x + WIN_W - 14;
        right = buttonTo(pen, c, "install", right, foot - 19, word(MintPartitionTexts.INSTALL_NOW), true,
                this::installNow) - 3;
        right = buttonTo(pen, c, "back", right, foot - 19, word(MintPartitionTexts.BACK), false, this.back) - 3;
        buttonTo(pen, c, "quit", right, foot - 19, word(MintPartitionTexts.QUIT), false, this.quit);
    }

    private void tools(final ShellPen pen, final Colours c, final float left, final float y) {
        float at = left;
        at = button(pen, c, "add", at, y, "+", false, this::create) + 3;
        at = button(pen, c, "remove", at, y, "-", false, this::delete) + 3;
        button(pen, c, "change", at, y, word(MintPartitionTexts.CHANGE), false, this::change);
        final float revert = buttonTo(pen, c, "revert", left + WIDE, y, word(MintPartitionTexts.REVERT), false,
                this::revert);
        buttonTo(pen, c, "table", revert - 3, y, word(MintPartitionTexts.NEW_TABLE), false, this::newTable);
    }

    /* The disk that starts the machine: the one the system is on, or the one chosen while it is on none. */
    private void bootLoader(final ShellPen pen, final Colours c, final float left, final float y) {
        pen.text(word(MintPartitionTexts.BOOT_LOADER), left, y + 1, c.dim(), SMALL);
        final InstallerFlow.Disk root = this.rootDisk();
        final InstallerFlow.Disk boot = root != null ? root : this.chosenDisk();
        final float top = y + 10;
        field(pen, c, left, top, WIDE, boot == null ? "" : this.named(boot), this.disks != null);
        pen.glyph(UnixMarks.DOWN, left + WIDE - 11, top + 5, c.dim());
        pen.hit("disk", left, top, WIDE, BUTTON_H, () -> {
            final List<DropList.Choice> choices = new ArrayList<>();
            for (final InstallerFlow.Disk disk : this.flow.disks()) {
                final boolean open = root == null || root.slot() == disk.slot();
                choices.add(new DropList.Choice(this.named(disk), open ? "" : word(MintPartitionTexts.WHERE_ROOT_IS),
                        open, () -> {
                            this.choose(disk.slot(), -1L);
                            this.disks = null;
                        }));
            }
            this.disks = this.disks != null ? null : new DropList(left, top - DropList.tall(choices.size()) - 1, WIDE,
                    WIDE - 150, choices, -1);
        });
    }

    /* The chosen disk drawn as a bar of its partitions, each in its file system's colour, with the legend under. */
    private void bar(final ShellPen pen, final Colours c, final InstallerFlow.Disk disk, final float x,
                     final float y) {
        final List<DiskSpot> spots = this.flow.spotsOn(disk);
        long total = 0L;
        for (final DiskSpot spot : spots) {
            total += spot.sizeMb();
        }
        float at = x;
        int linux = 0;
        for (int i = 0; i < spots.size(); i++) {
            final DiskSpot spot = spots.get(i);
            // The smallest still shows, and the last ends with the bar whatever the others took to show.
            final float wide = i == spots.size() - 1 ? x + WIDE - at
                    : Math.max(3, Math.min(WIDE * (float) spot.sizeMb() / Math.max(1L, total), x + WIDE - at - 3));
            final int colour = colourOf(c, spot, linux);
            linux += isLinux(spot) ? 1 : 0;
            pen.rect(at, y, Math.max(1, wide - THIN), BUTTON_H, colour);
            at += wide;
            if ((i + 1) * LEGEND > WIDE + LEGEND) {
                continue;
            }
            final float lx = x + i * LEGEND;
            final String name = spot.isFree() ? word(MintPartitionTexts.FREE)
                    : shortName(this.deviceOf(disk), spot.number()) + (spot.fs().isEmpty() ? ""
                            : " (" + fileSystem(spot) + ")");
            pen.rect(lx, y + 18.5F, 5, 5, colour);
            pen.text(pen.cut(name, LEGEND - 10, SMALL), lx + 8, y + 17.6F, c.ink(), SMALL);
            pen.text(size(spot.sizeMb()), lx + 8, y + 26.6F, c.dim(), SMALL);
        }
    }

    /* The table: each heading a button of its own, a line between the columns all the way down; answers its foot. */
    private float table(final ShellPen pen, final Colours c, final float x, final float y) {
        final float body = y + HEAD_H;
        final float tall = TABLE_ROWS * ROW;
        pen.rect(x, y, WIDE, HEAD_H - THIN, c.header());
        pen.rect(x, body - THIN, WIDE, THIN, c.edge());
        pen.rect(x, body, WIDE, tall, c.field());
        final List<Row> rows = this.rows();
        this.firstRow = Math.max(0, Math.min(this.firstRow, rows.size() - TABLE_ROWS));
        for (int i = 0; i < TABLE_ROWS && this.firstRow + i < rows.size(); i++) {
            final Row row = rows.get(this.firstRow + i);
            if (this.isChosen(row)) {
                pen.rect(x, body + i * ROW, WIDE, ROW, c.chosen());
            }
        }
        float at = x;
        for (int i = 0; i < COLUMNS.length; i++) {
            final String head = pen.cut(word(HEADS[i]), COLUMNS[i] - 7, SMALL);
            final float ty = y + 3.6F;
            if (i == SIZED || i == FILLED) {
                pen.textTo(head, at + COLUMNS[i] - 5, ty, c.dim(), SMALL);
            } else if (i == TICKED) {
                pen.textMid(head, at + COLUMNS[i] / 2.0F, ty, c.dim(), SMALL);
            } else {
                pen.text(head, at + 5, ty, c.dim(), SMALL);
            }
            if (i > 0) {
                pen.rect(at, y + 1.5F, THIN, 10.5F, c.edge());
                pen.rect(at, body, THIN, tall, c.line());
            }
            at += COLUMNS[i];
        }
        for (int i = 0; i < TABLE_ROWS && this.firstRow + i < rows.size(); i++) {
            this.row(pen, c, rows.get(this.firstRow + i), x, body + i * ROW);
        }
        pen.frame(x - THIN, y - THIN, WIDE + 2 * THIN, HEAD_H + tall + 2 * THIN, c.edge(), THIN);
        if (rows.size() > TABLE_ROWS) {
            final float thumb = Math.max(ROW, tall * TABLE_ROWS / rows.size());
            final float down = (tall - thumb) * this.firstRow / (rows.size() - TABLE_ROWS);
            final float bx = x + WIDE - SCROLL_W;
            pen.rect(bx, body, SCROLL_W, tall, c.header());
            pen.rect(bx, body + down, SCROLL_W, thumb, c.box());
            pen.hit("up", bx - 2, body, SCROLL_W + 2, tall / 2, () -> this.scrollBy(-1));
            pen.hit("down", bx - 2, body + tall / 2, SCROLL_W + 2, tall / 2, () -> this.scrollBy(1));
            ScrollGrips.upright(pen.graphics(), bx, body, SCROLL_W, tall, body + down, thumb,
                    rows.size() - TABLE_ROWS, to -> this.firstRow = to);
        }
        return body + tall;
    }

    private void row(final ShellPen pen, final Colours c, final Row row, final float x, final float y) {
        final InstallerFlow.Disk disk = row.disk();
        final DiskSpot spot = row.spot();
        final int ink = this.isChosen(row) ? c.chosenInk() : c.ink();
        final String device = this.deviceOf(disk);
        final String[] words = new String[COLUMNS.length];
        words[0] = spot == null ? device : spot.isFree() ? word(MintPartitionTexts.FREE)
                : LinuxDisks.partition(device, spot.number());
        words[SIZED] = size(spot == null ? disk.sizeMb() : spot.sizeMb());
        if (spot != null && !spot.isFree()) {
            final MountPicks.Place place = new MountPicks.Place(disk.slot(), spot.startMb());
            final String folder = this.picks.on(place);
            words[1] = spot.role() == PartitionRole.EFI ? "efi" : fileSystem(spot);
            words[2] = folder != null ? MountPicks.shown(folder)
                    : spot.role() == PartitionRole.EFI ? "/boot/efi" : "";
            final boolean clean = this.made.contains(place);
            words[FILLED] = clean || spot.fs().isEmpty() || spot.swap() ? "" : size(spot.usedMb());
            words[COLUMNS.length - 1] = spot.holds();
            box(pen, c, x + COLUMNS[0] + COLUMNS[1] + COLUMNS[2] + COLUMNS[TICKED] / 2.0F - 3.5F, y + 3.5F,
                    MountPicks.ROOT.equals(folder) ? this.rootFormat : clean);
        }
        float at = x;
        for (int i = 0; i < COLUMNS.length; i++) {
            if (words[i] != null && !words[i].isEmpty()) {
                final float in = 5 + (i == 0 && spot != null ? 7 : 0);
                final String shown = pen.cut(words[i], COLUMNS[i] - in - 4, SMALL);
                if (i == SIZED || i == FILLED) {
                    pen.textTo(shown, at + COLUMNS[i] - 5, y + 4, ink, SMALL);
                } else {
                    pen.text(shown, at + in, y + 4, ink, SMALL);
                }
            }
            at += COLUMNS[i];
        }
        pen.hit("row." + (spot == null ? device : words[0].contains(" ") ? device + ".free" : words[0]), x, y,
                WIDE - SCROLL_W, ROW, () -> this.choose(disk.slot(), row.start()));
    }

    /* Every row of the table: each disk, then its partitions and free spaces in order. */
    private List<Row> rows() {
        final List<Row> out = new ArrayList<>();
        for (final InstallerFlow.Disk disk : this.flow.disks()) {
            out.add(new Row(disk, null));
            for (final DiskSpot spot : this.flow.spotsOn(disk)) {
                out.add(new Row(disk, spot));
            }
        }
        return out;
    }

    private boolean isChosen(final Row row) {
        return row.disk().slot() == this.chosenSlot && row.start() == this.chosenStart;
    }

    /* Moves the table by {@code by} rows; drawn, it is held to the rows there are. */
    private void scrollBy(final int by) {
        this.firstRow = Math.max(0, this.firstRow + by);
    }

    /* Picks the row {@code by} rows on from the one picked, the first when none is, and brings it into view. */
    private void step(final int by) {
        final List<Row> rows = this.flow == null ? List.of() : this.rows();
        if (rows.isEmpty()) {
            return;
        }
        int at = -1;
        for (int i = 0; i < rows.size(); i++) {
            if (this.isChosen(rows.get(i))) {
                at = i;
                break;
            }
        }
        final int to = at < 0 ? 0 : Math.max(0, Math.min(rows.size() - 1, at + by));
        this.choose(rows.get(to).disk().slot(), rows.get(to).start());
        this.firstRow = Math.max(to - TABLE_ROWS + 1, Math.min(this.firstRow, to));
    }

    private void choose(final int slot, final long start) {
        this.chosenSlot = slot;
        this.chosenStart = start;
        this.noRoot = false;
    }

    private List<String> madeWritten() {
        return this.made.stream().map(place -> place.slot() + " " + place.startMb()).sorted().toList();
    }

    private void madeRead(final List<String> written) {
        this.made.clear();
        for (final String line : written) {
            final int space = line.indexOf(' ');
            if (space > 0) {
                this.made.add(new MountPicks.Place(Integer.parseInt(line.substring(0, space)),
                        Long.parseLong(line.substring(space + 1))));
            }
        }
    }

    /* The form somebody at the installer has open, on this screen too; a partition gone meanwhile opens none. */
    private void formRead(final List<String> written) {
        if (written.isEmpty() || this.flow == null) {
            this.form = null;
            return;
        }
        final MountPicks.Place place = MintPartitionForm.placeOf(written);
        if (this.form == null || !this.form.isAt(place)) {
            this.form = null;
            for (final InstallerFlow.Disk disk : this.flow.disks()) {
                final DiskSpot spot = disk.slot() == place.slot() ? this.spotAt(disk, place.startMb()) : null;
                if (spot != null) {
                    this.form = new MintPartitionForm(this, place, spot);
                }
            }
        }
        if (this.form != null) {
            this.form.read(written);
        }
    }

    /* +: a partition in the chosen free space. */
    private void create() {
        final DiskSpot spot = this.chosenSpot();
        if (spot != null && spot.isFree()) {
            this.form = new MintPartitionForm(this, new MountPicks.Place(this.chosenSlot, spot.startMb()), spot);
        }
    }

    /* Change...: what the chosen partition is used as, whether it is formatted, and where it is mounted. */
    private void change() {
        final DiskSpot spot = this.chosenSpot();
        if (spot != null && !spot.isFree()) {
            this.form = new MintPartitionForm(this, new MountPicks.Place(this.chosenSlot, spot.startMb()), spot);
        }
    }

    /* -: the chosen partition deleted. */
    private void delete() {
        final DiskSpot spot = this.chosenSpot();
        if (spot == null || spot.isFree()) {
            return;
        }
        this.picks.leave(new MountPicks.Place(this.chosenSlot, spot.startMb()));
        this.act(InstallerActionPayload.ACTION_DELETE_PARTITION, this.chosenSlot, spot.number());
    }

    /* New Partition Table...: every partition of the chosen disk deleted, the disk left empty. */
    private void newTable() {
        final InstallerFlow.Disk disk = this.chosenDisk();
        if (disk == null) {
            return;
        }
        final List<DiskSpot> spots = new ArrayList<>(this.flow.spotsOn(disk));
        for (int i = spots.size() - 1; i >= 0; i--) {
            if (!spots.get(i).isFree()) {
                this.act(InstallerActionPayload.ACTION_DELETE_PARTITION, disk.slot(), spots.get(i).number());
            }
        }
        this.picks.leaveDisk(disk.slot());
    }

    /*
     * Revert: the choices not yet acted on are dropped, the mount points and the ticks. Each change to a table was
     * written when it was made, as the installer's other partition tools write them.
     */
    private void revert() {
        this.picks.clear();
        this.made.clear();
        this.rootFormat = true;
        this.choose(-1, -1L);
    }

    /* Install Now: the system on the partition mounted at /, and each folder on the partition it was given. */
    private void installNow() {
        final MountPicks.Place root = this.picks.of(MountPicks.ROOT);
        if (root == null) {
            this.noRoot = true;
            return;
        }
        this.act(InstallerActionPayload.ACTION_SELECT_DISK, root.slot(), 0L);
        this.act(InstallerActionPayload.ACTION_CANCEL_ERASE, 0, 0L);
        this.act(InstallerActionPayload.ACTION_PLACE, root.slot(), root.startMb());
        this.send.accept(InstallerActionPayload.formattedAs(this.host, this.monitor,
                this.rootFormat ? this.rootFs : "keep"));
        this.send.accept(InstallerActionPayload.mounted(this.host, this.monitor, "", 0L));
        this.picks.folders().forEach((folder, startMb) -> this.send.accept(
                InstallerActionPayload.mounted(this.host, this.monitor, folder, startMb)));
        // What is about to be written is asked about before anything is, over this same page.
        this.confirm.run();
    }

    private void act(final int action, final int value, final long amount) {
        this.send.accept(InstallerActionPayload.of(this.host, this.monitor, action, value, amount));
    }

    @Nullable
    private InstallerFlow.Disk chosenDisk() {
        for (final InstallerFlow.Disk disk : this.flow.disks()) {
            if (disk.slot() == this.chosenSlot) {
                return disk;
            }
        }
        return this.flow.disks().isEmpty() ? null : this.flow.disks().getFirst();
    }

    @Nullable
    private InstallerFlow.Disk rootDisk() {
        final MountPicks.Place root = this.picks.of(MountPicks.ROOT);
        for (final InstallerFlow.Disk disk : this.flow.disks()) {
            if (root != null && disk.slot() == root.slot()) {
                return disk;
            }
        }
        return null;
    }

    @Nullable
    private DiskSpot chosenSpot() {
        final InstallerFlow.Disk disk = this.flow == null ? null : this.chosenDisk();
        return disk == null || this.chosenStart < 0L ? null : this.spotAt(disk, this.chosenStart);
    }

    @Nullable
    private DiskSpot spotAt(final InstallerFlow.Disk disk, final long startMb) {
        for (final DiskSpot spot : this.flow.spotsOn(disk)) {
            if (spot.startMb() == startMb) {
                return spot;
            }
        }
        return null;
    }

    private String deviceOf(final InstallerFlow.Disk disk) {
        return this.flow.linuxDisks().name(Math.max(0, this.flow.disks().indexOf(disk)));
    }

    private String named(final InstallerFlow.Disk disk) {
        return "/dev/" + this.deviceOf(disk) + "   " + disk.label() + " (" + size(disk.sizeMb()) + ")";
    }

    private int across(final int mouseX) {
        return Math.round((mouseX - this.glassX) / LiveWindow.TIMES);
    }

    private int down(final int mouseY) {
        return Math.round((mouseY - this.glassY) / LiveWindow.TIMES);
    }

    /* ---- what the page and its form are drawn with ---- */

    static String word(final TextKey key) {
        return ShellPen.say(key);
    }

    static float button(final ShellPen pen, final Colours c, final String id, final float x, final float y,
                        final String label, final boolean primary, final Runnable pressed) {
        final float w = Math.max(19, pen.wide(label, SMALL) + 12);
        pen.rect(x, y, w, BUTTON_H, primary ? c.accent() : c.field());
        if (!primary) {
            pen.frame(x, y, w, BUTTON_H, c.edge(), THIN);
        }
        if (pen.over(x, y, w, BUTTON_H)) {
            pen.rect(x, y, w, BUTTON_H, c.shade());
        }
        pen.textMid(label, x + w / 2, y + 3.4F, primary ? c.field() : c.ink(), SMALL);
        pen.hit(id, x, y, w, BUTTON_H, pressed);
        return x + w;
    }

    /** A button whose right edge is at {@code right}; answers its left one. */
    static float buttonTo(final ShellPen pen, final Colours c, final String id, final float right, final float y,
                          final String label, final boolean primary, final Runnable pressed) {
        final float x = right - Math.max(19, pen.wide(label, SMALL) + 12);
        button(pen, c, id, x, y, label, primary, pressed);
        return x;
    }

    static void field(final ShellPen pen, final Colours c, final float x, final float y, final float w,
                      final String words, final boolean lit) {
        pen.rect(x, y, w, BUTTON_H, c.field());
        pen.frame(x, y, w, BUTTON_H, lit ? c.accent() : c.edge(), THIN);
        pen.text(pen.cut(words, w - 18, SMALL), x + 4, y + 3.4F, c.ink(), SMALL);
    }

    static void box(final ShellPen pen, final Colours c, final float x, final float y, final boolean ticked) {
        pen.rect(x, y, 7, 7, ticked ? c.accent() : c.field());
        pen.frame(x, y, 7, 7, ticked ? c.accent() : c.box(), THIN);
        if (ticked) {
            pen.glyph(TICK, x + 1, y + 1.5F, c.field());
        }
    }

    /* p3 on an NVMe disk, whose own name is on the row above, and sda3 on one with a cable. */
    private static String shortName(final String device, final int number) {
        final String whole = LinuxDisks.partition(device, number);
        return device.startsWith("nvme") ? whole.substring(device.length()) : whole;
    }

    private static String fileSystem(final DiskSpot spot) {
        final FileSystemType fs = spot.fileSystem();
        return fs == null ? "" : fs.displayName().toLowerCase(Locale.ROOT);
    }

    private static boolean isLinux(final DiskSpot spot) {
        final FileSystemType fs = spot.fileSystem();
        return fs == FileSystemType.EXT4 || fs == FileSystemType.BTRFS || fs == FileSystemType.XFS;
    }

    /* Two partitions of Linux side by side are told apart by their greens. */
    private static int colourOf(final Colours c, final DiskSpot spot, final int linuxBefore) {
        if (spot.isFree()) {
            return c.free();
        }
        if (spot.swap()) {
            return c.swap();
        }
        if (isLinux(spot)) {
            return linuxBefore % 2 == 0 ? c.linux() : c.linuxToo();
        }
        return spot.fileSystem() == FileSystemType.FAT32 ? c.firmware() : c.other();
    }

    private static String size(final long mb) {
        return DiskSizes.even(mb);
    }
}
