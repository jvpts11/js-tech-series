/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.InstallerActionPayload;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.install.DiskSpot;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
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
 * Linux Mint's "Something else": the disks laid out as a table to make, change and delete partitions on, the one the
 * system goes on marked with the mount point {@code /}. Each change is written as it is made, as the installer's other
 * partition tools write theirs; Install Now puts the system on the partition mounted at {@code /}, formatted or kept.
 */
@PaletteHolder
@TextHolder
final class InstallerMintPartitioner {

    private final Consumer<InstallerActionPayload> send;
    private final IHostAddress host;
    private final IHostAddress monitor;
    private final Runnable back;
    private final Runnable quit;
    /* Where each clickable thing was drawn last, {x, y, w, h}, with what clicking it does. */
    private final List<Hit> hits = new ArrayList<>();
    /* The partitions made in this partitioner, by disk slot and start, whose Format? is ticked. */
    private final Set<String> made = new HashSet<>();
    private InstallerFlow flow;
    /* The chosen row: a disk's slot and the start of the spot on it, or -1 for a disk row itself. */
    private int chosenSlot = -1;
    private long chosenStart = -1L;
    /* The partition mounted at /, by slot and start, and whether it is formatted at install. */
    private int rootSlot = -1;
    private long rootStart = -1L;
    private boolean rootFormat = true;
    private String rootFs = FileSystemType.EXT4.serializedName();
    private boolean noRoot;
    /* The first row the table shows, of a list longer than it is. */
    private int firstRow;
    @Nullable
    private Form form;

    private static final int PAD = 7;
    private static final int ROW = 9;
    private static final int BUTTON_H = 11;
    private static final int TABLE_ROWS = 7;
    /* How wide the bar is that says where a longer table stands. */
    private static final int BAR_W = 3;
    /* The columns of the table, from the left edge of the page. */
    private static final int[] COLUMNS = {PAD + 2, 58, 88, 126, 150, 186, 220};
    private static final int FORM_W = 180;
    private static final int FORM_H = 112;
    private static final TextKey USE_EXT4 = TextKey.of("jsc.installer.mint.use.ext4", "Ext4 journaling file system");
    private static final TextKey USE_BTRFS = TextKey.of("jsc.installer.mint.use.btrfs",
            "Btrfs journaling file system");
    private static final TextKey USE_XFS = TextKey.of("jsc.installer.mint.use.xfs", "XFS journaling file system");
    private static final TextKey USE_FAT32 = TextKey.of("jsc.installer.mint.use.fat32", "FAT32 file system");
    private static final TextKey USE_SWAP = TextKey.of("jsc.installer.mint.use.swap", "swap area");
    private static final TextKey USE_EFI = TextKey.of("jsc.installer.mint.use.efi", "EFI System Partition");
    /* What a partition can be used as, by the file system it is given: the last is the EFI system partition. */
    private static final List<Use> USES = List.of(new Use(FileSystemType.EXT4, false, USE_EXT4),
            new Use(FileSystemType.BTRFS, false, USE_BTRFS), new Use(FileSystemType.XFS, false, USE_XFS),
            new Use(FileSystemType.FAT32, false, USE_FAT32), new Use(FileSystemType.SWAP, false, USE_SWAP),
            new Use(FileSystemType.FAT32, true, USE_EFI));
    /** The partitioner's colours, as the approved picture draws them. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "installer/mint_partitioner",
            new Colours(0xFFF7F7F7, 0xFF2B2B2B, 0xFF6E6E6E, 0xFF69B03B, 0xFFE8E8E8, 0xFFFFFFFF, 0xFFC8C8C8,
                    0xFFE0EFD4, 0xFF3A7BD5, 0xFF69B03B, 0xFFC87A2A, 0xFFD8D8D8, 0xFFB03A3A));

    private static final TextKey HEADING = TextKey.of("jsc.installer.mint.partitioner.heading", "Installation type");
    private static final TextKey DEVICE = TextKey.of("jsc.installer.mint.partitioner.device", "Device");
    private static final TextKey TYPE = TextKey.of("jsc.installer.mint.partitioner.type", "Type");
    private static final TextKey MOUNT = TextKey.of("jsc.installer.mint.partitioner.mount", "Mount point");
    private static final TextKey FORMAT = TextKey.of("jsc.installer.mint.partitioner.format", "Format?");
    private static final TextKey SIZE = TextKey.of("jsc.installer.mint.partitioner.size", "Size");
    private static final TextKey USED = TextKey.of("jsc.installer.mint.partitioner.used", "Used");
    private static final TextKey SYSTEM = TextKey.of("jsc.installer.mint.partitioner.system", "System");
    private static final TextKey FREE = TextKey.of("jsc.installer.mint.partitioner.free", "free space");
    private static final TextKey UNKNOWN = TextKey.of("jsc.installer.mint.partitioner.unknown", "unknown");
    private static final TextKey CHANGE = TextKey.of("jsc.installer.mint.partitioner.change", "Change...");
    private static final TextKey NEW_TABLE = TextKey.of("jsc.installer.mint.partitioner.new_table",
            "New Partition Table...");
    private static final TextKey REVERT = TextKey.of("jsc.installer.mint.partitioner.revert", "Revert");
    private static final TextKey BOOT_LOADER = TextKey.of("jsc.installer.mint.partitioner.boot_loader",
            "Device for boot loader installation:");
    private static final TextKey NO_ROOT = TextKey.of("jsc.installer.mint.partitioner.no_root",
            "No root file system is defined. Please correct this from the partitioning menu.");
    private static final TextKey CREATE = TextKey.of("jsc.installer.mint.partitioner.create", "Create partition");
    private static final TextKey EDIT = TextKey.of("jsc.installer.mint.partitioner.edit", "Edit partition");
    private static final TextKey SIZE_FIELD = TextKey.of("jsc.installer.mint.partitioner.size_field", "Size:");
    private static final TextKey MB = TextKey.of("jsc.installer.mint.partitioner.mb", "MB");
    private static final TextKey TYPE_FIELD = TextKey.of("jsc.installer.mint.partitioner.type_field", "Type:");
    private static final TextKey PRIMARY = TextKey.of("jsc.installer.mint.partitioner.primary", "Primary");
    private static final TextKey LOGICAL = TextKey.of("jsc.installer.mint.partitioner.logical", "Logical");
    private static final TextKey LOCATION = TextKey.of("jsc.installer.mint.partitioner.location", "Location:");
    private static final TextKey BEGINNING = TextKey.of("jsc.installer.mint.partitioner.beginning",
            "Beginning of this space");
    private static final TextKey END = TextKey.of("jsc.installer.mint.partitioner.end", "End of this space");
    private static final TextKey USE_AS = TextKey.of("jsc.installer.mint.partitioner.use_as", "Use as:");
    private static final TextKey FORMAT_FIELD = TextKey.of("jsc.installer.mint.partitioner.format_field",
            "Format the partition");
    private static final TextKey MOUNT_FIELD = TextKey.of("jsc.installer.mint.partitioner.mount_field",
            "Mount point:");
    private static final TextKey CANCEL = TextKey.of("jsc.installer.mint.partitioner.cancel", "Cancel");
    private static final TextKey OK = TextKey.of("jsc.installer.mint.partitioner.ok", "OK");

    InstallerMintPartitioner(final Consumer<InstallerActionPayload> send, final IHostAddress host,
                             final IHostAddress monitor, final Runnable back, final Runnable quit) {
        this.send = send;
        this.host = host;
        this.monitor = monitor;
        this.back = back;
        this.quit = quit;
    }

    /** The installer as the machine last told it. */
    void accept(final InstallerFlow given) {
        this.flow = given;
    }

    /** Draws the page in the window's content {@code (x, y, w, h)}. */
    void paint(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
               final int blink) {
        hits.clear();
        if (flow == null) {
            return;
        }
        final Colours c = PALETTE.get();
        Draw.textScaled(g, font, GameText.resolve(HEADING), x + PAD, y + 4, c.ink(), 1.0F);
        final InstallerFlow.Disk disk = chosenDisk();
        if (disk != null) {
            bar(g, font, c, disk, x + PAD, y + 16, w - 2 * PAD);
        }
        table(g, font, c, x, y + 42, w);
        final int by = y + 52 + TABLE_ROWS * ROW + 4;
        int bx = x + PAD;
        bx = button(g, font, c, bx, by, "+", false, this::create) + 3;
        bx = button(g, font, c, bx, by, "-", false, this::delete) + 3;
        button(g, font, c, bx, by, GameText.resolve(CHANGE), false, this::change);
        final String revert = GameText.resolve(REVERT);
        final int revertX = x + w - PAD - TextWall.width(font, revert) - 12;
        button(g, font, c, revertX, by, revert, false, this::revert);
        final String table = GameText.resolve(NEW_TABLE);
        button(g, font, c, revertX - TextWall.width(font, table) - 16, by, table, false, this::newTable);
        TextWall.draw(g, font, GameText.resolve(BOOT_LOADER), x + PAD, by + 15, c.ink());
        final InstallerFlow.Disk boot = rootDisk() != null ? rootDisk() : disk;
        g.fill(x + PAD, by + 23, x + w - PAD, by + 33, c.edge());
        g.fill(x + PAD + 1, by + 24, x + w - PAD - 1, by + 32, c.field());
        TextWall.draw(g, font, boot == null ? "" : "/dev/" + deviceOf(boot) + "   " + boot.label() + " ("
                + gigabytes(boot.sizeMb()) + ")", x + PAD + 3, by + 26, c.ink());
        if (noRoot) {
            TextWall.draw(g, font, GameText.resolve(NO_ROOT), x + PAD, y + h - 26, c.warn());
        }
        final int fy = y + h - BUTTON_H - 5;
        int fx = x + w - PAD;
        fx = buttonLeft(g, font, c, fx, fy, GameText.resolve(InstallerMint.INSTALL_NOW), true, this::installNow) - 4;
        fx = buttonLeft(g, font, c, fx, fy, GameText.resolve(InstallerMint.BACK), false, back) - 4;
        buttonLeft(g, font, c, fx, fy, GameText.resolve(InstallerMint.QUIT), false, quit);
        if (form != null) {
            hits.clear();
            form.paint(g, font, c, x + (w - FORM_W) / 2, y + (h - FORM_H) / 2, blink);
        }
    }

    boolean click(final double mx, final double my) {
        for (final Hit hit : List.copyOf(hits)) {
            if (mx >= hit.x() && mx < hit.x() + hit.w() && my >= hit.y() && my < hit.y() + hit.h()) {
                hit.action().run();
                return true;
            }
        }
        return form != null;
    }

    boolean key(final int key) {
        if (form != null) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                form.ok();
            } else if (key == GLFW.GLFW_KEY_BACKSPACE && !form.size.isEmpty()) {
                form.size.setLength(form.size.length() - 1);
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            installNow();
            return true;
        }
        if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) {
            step(key == GLFW.GLFW_KEY_DOWN ? 1 : -1);
            return true;
        }
        return false;
    }

    /** Escape drops the form that is open, nothing of it done; false when none is. */
    boolean escape() {
        final boolean open = form != null;
        form = null;
        return open;
    }

    /** The wheel moves the table, when it has more rows than it shows; false when it does not. */
    boolean scrolled(final double delta) {
        if (form != null || flow == null || rows().size() <= TABLE_ROWS) {
            return false;
        }
        scrollBy(delta > 0 ? -1 : 1);
        return true;
    }

    boolean typed(final char letter) {
        if (form != null && form.creating && Character.isDigit(letter) && form.size.length() < 9) {
            form.size.append(letter);
            return true;
        }
        return form != null;
    }

    /* The table: each disk, then its partitions and free spaces in order, the chosen row lit. */
    private void table(final GuiGraphics g, final Font font, final Colours c, final int x, final int y, final int w) {
        g.fill(x + PAD, y, x + w - PAD, y + 9, c.header());
        final TextKey[] heads = {DEVICE, TYPE, MOUNT, FORMAT, SIZE, USED, SYSTEM};
        for (int i = 0; i < heads.length; i++) {
            TextWall.draw(g, font, GameText.resolve(heads[i]), x + COLUMNS[i], y + 1, c.dim());
        }
        final int top = y + 10;
        g.fill(x + PAD, top, x + w - PAD, top + TABLE_ROWS * ROW, c.edge());
        g.fill(x + PAD + 1, top + 1, x + w - PAD - 1, top + TABLE_ROWS * ROW - 1, c.field());
        final List<Row> rows = rows();
        final boolean longer = rows.size() > TABLE_ROWS;
        firstRow = Math.max(0, Math.min(firstRow, rows.size() - TABLE_ROWS));
        if (longer) {
            // Marked before the rows, which run under it: its upper half goes a row up, its lower half a row down.
            final int half = TABLE_ROWS * ROW / 2;
            hits.add(new Hit(x + w - PAD - BAR_W - 2, top, BAR_W + 2, half, () -> scrollBy(-1)));
            hits.add(new Hit(x + w - PAD - BAR_W - 2, top + half, BAR_W + 2, half, () -> scrollBy(1)));
        }
        for (int i = 0; i < TABLE_ROWS && firstRow + i < rows.size(); i++) {
            final Row row = rows.get(firstRow + i);
            final int ry = top + 1 + i * ROW;
            if (row.spot() == null) {
                diskRow(g, font, c, row.disk(), x, ry, w);
            } else {
                spotRow(g, font, c, row.disk(), row.spot(), x, ry, w);
            }
        }
        if (longer) {
            final int track = TABLE_ROWS * ROW - 2;
            final int thumb = Math.max(ROW / 2, track * TABLE_ROWS / rows.size());
            final int down = (track - thumb) * firstRow / (rows.size() - TABLE_ROWS);
            final int bx = x + w - PAD - 1 - BAR_W;
            g.fill(bx, top + 1, bx + BAR_W, top + 1 + track, c.header());
            g.fill(bx, top + 1 + down, bx + BAR_W, top + 1 + down + thumb, c.dim());
        }
    }

    /* Every row of the table: each disk, then its partitions and free spaces in order. */
    private List<Row> rows() {
        final List<Row> out = new ArrayList<>();
        for (final InstallerFlow.Disk disk : flow.disks()) {
            out.add(new Row(disk, null));
            for (final DiskSpot spot : flow.spotsOn(disk)) {
                out.add(new Row(disk, spot));
            }
        }
        return out;
    }

    /* Moves the table by {@code by} rows; drawn, it is held to the rows there are. */
    private void scrollBy(final int by) {
        firstRow = Math.max(0, firstRow + by);
    }

    /* Picks the row {@code by} rows on from the one picked, the first when none is, and brings it into view. */
    private void step(final int by) {
        final List<Row> rows = flow == null ? List.of() : rows();
        if (rows.isEmpty()) {
            return;
        }
        int at = -1;
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).disk().slot() == chosenSlot && rows.get(i).start() == chosenStart) {
                at = i;
                break;
            }
        }
        final int to = at < 0 ? 0 : Math.max(0, Math.min(rows.size() - 1, at + by));
        choose(rows.get(to).disk().slot(), rows.get(to).start());
        firstRow = Math.max(to - TABLE_ROWS + 1, Math.min(firstRow, to));
    }

    private void diskRow(final GuiGraphics g, final Font font, final Colours c, final InstallerFlow.Disk disk,
                         final int x, final int ry, final int w) {
        if (chosenSlot == disk.slot() && chosenStart < 0L) {
            g.fill(x + PAD + 1, ry, x + w - PAD - 1, ry + ROW, c.chosen());
        }
        TextWall.draw(g, font, "/dev/" + deviceOf(disk), x + COLUMNS[0], ry + 1, c.ink());
        hits.add(new Hit(x + PAD, ry, w - 2 * PAD, ROW, () -> choose(disk.slot(), -1L)));
    }

    private void spotRow(final GuiGraphics g, final Font font, final Colours c, final InstallerFlow.Disk disk,
                         final DiskSpot spot, final int x, final int ry, final int w) {
        final boolean lit = chosenSlot == disk.slot() && chosenStart == spot.startMb();
        if (lit) {
            g.fill(x + PAD + 1, ry, x + w - PAD - 1, ry + ROW, c.chosen());
        }
        final int ink = lit ? c.accent() : c.ink();
        final boolean root = isRoot(disk, spot);
        if (spot.isFree()) {
            TextWall.draw(g, font, "  " + GameText.resolve(FREE), x + COLUMNS[0], ry + 1, ink);
        } else {
            TextWall.draw(g, font, "  /dev/" + deviceOf(disk) + spot.number(), x + COLUMNS[0], ry + 1, ink);
            TextWall.draw(g, font, typeOf(spot), x + COLUMNS[1], ry + 1, ink);
            final String mount = root ? "/" : spot.role() == PartitionRole.EFI ? "/boot/efi" : "";
            TextWall.draw(g, font, mount, x + COLUMNS[2], ry + 1, ink);
            final boolean ticked = root ? rootFormat : made.contains(key(disk.slot(), spot.startMb()));
            g.fill(x + COLUMNS[3] + 6, ry + 1, x + COLUMNS[3] + 13, ry + 8, c.edge());
            g.fill(x + COLUMNS[3] + 7, ry + 2, x + COLUMNS[3] + 12, ry + 7, ticked ? c.accent() : c.field());
            final boolean known = !spot.fs().isEmpty() && !isSwap(spot) && !made.contains(key(disk.slot(),
                    spot.startMb()));
            TextWall.draw(g, font, known ? megabytes(spot.usedMb()) : GameText.resolve(UNKNOWN), x + COLUMNS[5],
                    ry + 1, ink);
            TextWall.draw(g, font, spot.holds(), x + COLUMNS[6], ry + 1, ink);
        }
        TextWall.draw(g, font, megabytes(spot.sizeMb()), x + COLUMNS[4], ry + 1, ink);
        hits.add(new Hit(x + PAD, ry, w - 2 * PAD, ROW, () -> choose(disk.slot(), spot.startMb())));
    }

    /* The chosen disk drawn as a bar of its partitions, each in its file system's colour, with the legend under. */
    private void bar(final GuiGraphics g, final Font font, final Colours c, final InstallerFlow.Disk disk,
                     final int x, final int y, final int w) {
        long total = 0L;
        for (final DiskSpot spot : flow.spotsOn(disk)) {
            total += spot.sizeMb();
        }
        int bx = x;
        int lx = x;
        for (final DiskSpot spot : flow.spotsOn(disk)) {
            final int sw = (int) Math.max(1L, w * spot.sizeMb() / Math.max(1L, total));
            g.fill(bx, y, Math.min(x + w, bx + sw) - 1, y + 6, colourOf(c, spot));
            bx += sw;
            if (!spot.isFree() && lx < x + w - 30) {
                g.fill(lx, y + 10, lx + 4, y + 14, colourOf(c, spot));
                final String name = deviceOf(disk) + spot.number() + " (" + typeOf(spot) + ")";
                TextWall.draw(g, font, name, lx + 6, y + 9, c.ink());
                TextWall.draw(g, font, megabytes(spot.sizeMb()), lx + 6, y + 17, c.dim());
                lx += Math.max(TextWall.width(font, name), 30) + 12;
            }
        }
    }

    private void choose(final int slot, final long start) {
        chosenSlot = slot;
        chosenStart = start;
        noRoot = false;
    }

    /* +: a partition in the chosen free space. */
    private void create() {
        final DiskSpot spot = chosenSpot();
        if (spot != null && spot.isFree()) {
            form = new Form(true, chosenSlot, spot);
        }
    }

    /* -: the chosen partition deleted. */
    private void delete() {
        final DiskSpot spot = chosenSpot();
        if (spot == null || spot.isFree()) {
            return;
        }
        if (chosenSlot == rootSlot && spot.startMb() == rootStart) {
            rootSlot = -1;
            rootStart = -1L;
        }
        send.accept(InstallerActionPayload.of(host, monitor, InstallerActionPayload.ACTION_DELETE_PARTITION,
                chosenSlot, spot.number()));
    }

    /* Change...: what the chosen partition is used as, whether it is formatted, and where it is mounted. */
    private void change() {
        final DiskSpot spot = chosenSpot();
        if (spot != null && !spot.isFree()) {
            form = new Form(false, chosenSlot, spot);
        }
    }

    /* New Partition Table...: every partition of the chosen disk deleted, the disk left empty. */
    private void newTable() {
        final InstallerFlow.Disk disk = chosenDisk();
        if (disk == null) {
            return;
        }
        final List<DiskSpot> spots = new ArrayList<>(flow.spotsOn(disk));
        for (int i = spots.size() - 1; i >= 0; i--) {
            if (!spots.get(i).isFree()) {
                send.accept(InstallerActionPayload.of(host, monitor, InstallerActionPayload.ACTION_DELETE_PARTITION,
                        disk.slot(), spots.get(i).number()));
            }
        }
        if (rootSlot == disk.slot()) {
            rootSlot = -1;
            rootStart = -1L;
        }
    }

    /*
     * Revert: the choices not yet acted on are dropped, the mount point / and the ticks. Each change to a table was
     * written when it was made, as the installer's other partition tools write them.
     */
    private void revert() {
        rootSlot = -1;
        rootStart = -1L;
        rootFormat = true;
        made.clear();
        chosenSlot = -1;
        chosenStart = -1L;
        noRoot = false;
    }

    /* Install Now: the system on the partition mounted at /, formatted with its file system or kept as it is. */
    private void installNow() {
        if (rootSlot < 0) {
            noRoot = true;
            return;
        }
        act(InstallerActionPayload.ACTION_SELECT_DISK, rootSlot, 0L);
        act(InstallerActionPayload.ACTION_CANCEL_ERASE, 0, 0L);
        act(InstallerActionPayload.ACTION_PLACE, rootSlot, rootStart);
        send.accept(InstallerActionPayload.formattedAs(host, monitor, rootFormat ? rootFs : "keep"));
        act(InstallerActionPayload.ACTION_NEXT, 0, 0L);
    }

    private void act(final int action, final int value, final long amount) {
        send.accept(InstallerActionPayload.of(host, monitor, action, value, amount));
    }

    @Nullable
    private InstallerFlow.Disk chosenDisk() {
        for (final InstallerFlow.Disk disk : flow.disks()) {
            if (disk.slot() == chosenSlot) {
                return disk;
            }
        }
        return flow.disks().isEmpty() ? null : flow.disks().getFirst();
    }

    @Nullable
    private InstallerFlow.Disk rootDisk() {
        for (final InstallerFlow.Disk disk : flow.disks()) {
            if (disk.slot() == rootSlot) {
                return disk;
            }
        }
        return null;
    }

    @Nullable
    private DiskSpot chosenSpot() {
        final InstallerFlow.Disk disk = chosenDisk();
        if (disk == null || chosenStart < 0L) {
            return null;
        }
        for (final DiskSpot spot : flow.spotsOn(disk)) {
            if (spot.startMb() == chosenStart) {
                return spot;
            }
        }
        return null;
    }

    private boolean isRoot(final InstallerFlow.Disk disk, final DiskSpot spot) {
        return disk.slot() == rootSlot && spot.startMb() == rootStart;
    }

    private String deviceOf(final InstallerFlow.Disk disk) {
        return "sd" + (char) ('a' + Math.max(0, flow.disks().indexOf(disk)));
    }

    private int button(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                       final String label, final boolean primary, final Runnable action) {
        final int w = Math.max(16, TextWall.width(font, label) + 12);
        if (primary) {
            g.fill(x, y, x + w, y + BUTTON_H, c.accent());
            TextWall.centered(g, font, label, x + w / 2, y + 2, c.field());
        } else {
            g.fill(x, y, x + w, y + BUTTON_H, c.edge());
            g.fill(x + 1, y + 1, x + w - 1, y + BUTTON_H - 1, c.face());
            TextWall.centered(g, font, label, x + w / 2, y + 2, c.ink());
        }
        hits.add(new Hit(x, y, w, BUTTON_H, action));
        return x + w;
    }

    /* A button whose right edge is at {@code right}; answers its left edge. */
    private int buttonLeft(final GuiGraphics g, final Font font, final Colours c, final int right, final int y,
                           final String label, final boolean primary, final Runnable action) {
        final int w = Math.max(16, TextWall.width(font, label) + 12);
        button(g, font, c, right - w, y, label, primary, action);
        return right - w;
    }

    private static String typeOf(final DiskSpot spot) {
        if (spot.role() == PartitionRole.EFI) {
            return "efi";
        }
        final FileSystemType fs = spot.fs().isEmpty() ? null : FileSystemType.byName(spot.fs());
        return fs == null ? "" : fs.displayName().toLowerCase(Locale.ROOT);
    }

    private static boolean isSwap(final DiskSpot spot) {
        return !spot.fs().isEmpty() && FileSystemType.byName(spot.fs()) == FileSystemType.SWAP;
    }

    private static int colourOf(final Colours c, final DiskSpot spot) {
        if (spot.isFree()) {
            return c.free();
        }
        final FileSystemType fs = FileSystemType.byName(spot.fs());
        if (fs == FileSystemType.SWAP) {
            return c.swap();
        }
        return fs == FileSystemType.EXT4 || fs == FileSystemType.BTRFS || fs == FileSystemType.XFS ? c.linux()
                : c.other();
    }

    private static String key(final int slot, final long start) {
        return slot + ":" + start;
    }

    private static String megabytes(final long mb) {
        return mb >= 1_048_576L ? String.format(Locale.ROOT, "%.1f TB", mb / 1_048_576.0)
                : mb >= 1_024L ? String.format(Locale.ROOT, "%.1f GB", mb / 1_024.0) : mb + " MB";
    }

    private static String gigabytes(final long mb) {
        return String.format(Locale.ROOT, "%.1f GB", mb / 1_024.0);
    }

    private static long parse(final String text, final long fallback) {
        try {
            return Long.parseLong(text.strip());
        } catch (final NumberFormatException e) {
            return fallback;
        }
    }

    /** The dialog that makes a partition in free space, or changes one: size and place, use, format and mount. */
    private final class Form {

        private final boolean creating;
        private final int slot;
        private final DiskSpot spot;
        private final StringBuilder size = new StringBuilder();
        private int use;
        private boolean atEnd;
        private boolean format;
        private boolean mounted;

        Form(final boolean creating, final int slot, final DiskSpot spot) {
            this.creating = creating;
            this.slot = slot;
            this.spot = spot;
            this.size.append(spot.sizeMb());
            this.format = creating;
            this.mounted = creating && rootSlot < 0;
            for (int i = 0; i < USES.size(); i++) {
                final Use each = USES.get(i);
                if (!creating && each.fs().serializedName().equals(spot.fs())
                        && each.efi() == (spot.role() == PartitionRole.EFI)) {
                    this.use = i;
                }
            }
            this.mounted = this.mounted || !creating && isRoot(diskOfSlot(), spot);
        }

        void paint(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                   final int blink) {
            g.fill(x - 1, y - 1, x + FORM_W + 1, y + FORM_H + 1, c.accent());
            g.fill(x, y, x + FORM_W, y + FORM_H, c.window());
            TextWall.draw(g, font, GameText.resolve(creating ? CREATE : EDIT), x + 6, y + 4, c.ink());
            TextWall.draw(g, font, "x", x + FORM_W - 8, y + 4, c.ink());
            hits.add(new Hit(x + FORM_W - 10, y, 10, 10, () -> form = null));
            g.fill(x, y + 12, x + FORM_W, y + 13, c.edge());
            int ry = y + 18;
            final int fx = x + 62;
            if (creating) {
                TextWall.draw(g, font, GameText.resolve(SIZE_FIELD), x + 8, ry + 2, c.ink());
                g.fill(fx, ry, fx + 52, ry + 10, c.edge());
                g.fill(fx + 1, ry + 1, fx + 51, ry + 9, c.field());
                TextWall.draw(g, font, size + ((blink / 10) % 2 == 0 ? "_" : ""), fx + 3, ry + 2, c.ink());
                TextWall.draw(g, font, GameText.resolve(MB), fx + 56, ry + 2, c.dim());
                ry += 13;
                TextWall.draw(g, font, GameText.resolve(TYPE_FIELD), x + 8, ry, c.ink());
                radio(g, font, c, fx, ry, true, GameText.resolve(PRIMARY), null);
                radio(g, font, c, fx + 54, ry, false, GameText.resolve(LOGICAL), null);
                ry += 10;
                TextWall.draw(g, font, GameText.resolve(LOCATION), x + 8, ry, c.ink());
                radio(g, font, c, fx, ry, !atEnd, GameText.resolve(BEGINNING), () -> atEnd = false);
                radio(g, font, c, fx, ry + 9, atEnd, GameText.resolve(END), () -> atEnd = true);
                ry += 21;
            } else {
                radio(g, font, c, fx, ry, format, GameText.resolve(FORMAT_FIELD), () -> format = !format);
                ry += 12;
            }
            TextWall.draw(g, font, GameText.resolve(USE_AS), x + 8, ry + 2, c.ink());
            combo(g, font, c, fx, ry, GameText.resolve(USES.get(use).words()), () -> use = (use + 1) % USES.size());
            ry += 14;
            TextWall.draw(g, font, GameText.resolve(MOUNT_FIELD), x + 8, ry + 2, c.ink());
            final boolean mountable = mountable();
            combo(g, font, c, fx, ry, mountable && mounted ? "/" : "", () -> mounted = mountable && !mounted);
            final int by = y + FORM_H - BUTTON_H - 6;
            final String ok = GameText.resolve(OK);
            final int okX = x + FORM_W - 8 - TextWall.width(font, ok) - 12;
            button(g, font, c, okX, by, ok, true, this::ok);
            final String cancel = GameText.resolve(CANCEL);
            button(g, font, c, okX - TextWall.width(font, cancel) - 16, by, cancel, false, () -> form = null);
        }

        /* OK: the partition made or changed on the disk, and the mount point / kept for Install Now. */
        void ok() {
            final Use chosen = USES.get(use);
            final String fs = chosen.fs().serializedName() + (chosen.efi() ? Installers.EFI_MARK : "");
            long start = spot.startMb();
            if (creating) {
                long want = parse(size.toString(), spot.sizeMb());
                want = Math.max(1L, Math.min(spot.sizeMb(), want));
                start = atEnd ? spot.startMb() + spot.sizeMb() - want : spot.startMb();
                send.accept(InstallerActionPayload.newPartition(host, monitor, slot, start, want, fs));
                made.add(key(slot, start));
            } else if (format && !(mountable() && mounted)) {
                send.accept(InstallerActionPayload.formatPartition(host, monitor, slot, spot.number(), fs));
            }
            if (mountable() && mounted) {
                rootSlot = slot;
                rootStart = start;
                rootFs = chosen.fs().serializedName();
                rootFormat = creating || format;
            } else if (rootSlot == slot && rootStart == start) {
                rootSlot = -1;
                rootStart = -1L;
            }
            form = null;
        }

        /* Only a file system the system can live on is mounted at /: not swap, not the EFI system partition. */
        private boolean mountable() {
            final Use chosen = USES.get(use);
            return !chosen.efi() && chosen.fs() != FileSystemType.SWAP && chosen.fs() != FileSystemType.FAT32;
        }

        @Nullable
        private InstallerFlow.Disk diskOfSlot() {
            for (final InstallerFlow.Disk disk : flow.disks()) {
                if (disk.slot() == slot) {
                    return disk;
                }
            }
            return null;
        }

        private void radio(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                           final boolean on, final String label, @Nullable final Runnable action) {
            Draw.outline(g, x, y, 7, 7, action == null && !on ? c.edge() : c.accent());
            if (on) {
                g.fill(x + 2, y + 2, x + 5, y + 5, c.accent());
            }
            TextWall.draw(g, font, label, x + 10, y, action == null && !on ? c.dim() : c.ink());
            if (action != null) {
                hits.add(new Hit(x, y - 1, TextWall.width(font, label) + 12, 9, action));
            }
        }

        private void combo(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                           final String value, final Runnable action) {
            g.fill(x, y, x + 110, y + 11, c.edge());
            g.fill(x + 1, y + 1, x + 109, y + 10, c.field());
            TextWall.draw(g, font, value, x + 3, y + 3, c.ink());
            for (int i = 0; i < 3; i++) {
                g.fill(x + 101 + i, y + 4 + i, x + 106 - i, y + 5 + i, c.dim());
            }
            hits.add(new Hit(x, y, 110, 11, action));
        }
    }

    /** Something drawn that a click lands on, and what it does. */
    private record Hit(int x, int y, int w, int h, Runnable action) {
    }

    /* A row of the table: a disk, or one of its partitions or free spaces; a disk's own row starts nowhere on it. */
    private record Row(InstallerFlow.Disk disk, @Nullable DiskSpot spot) {

        long start() {
            return spot == null ? -1L : spot.startMb();
        }
    }

    /** What a partition is used as: its file system, whether it is the EFI system partition, and its words. */
    private record Use(FileSystemType fs, boolean efi, TextKey words) {
    }

    /** The partitioner's colours, as the palette names them. */
    private record Colours(int window, int ink, int dim, int accent, int header, int field, int edge, int chosen,
                           int other, int linux, int swap, int free, int warn) {

        int face() {
            return field;
        }
    }
}
