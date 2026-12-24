/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.PayloadNumbers;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.disk.DiskCommand;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.DiskTexts;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * ZFS Administration in the Sun Java Web Console on Solarix (computers/docs/design/operating-systems.md): the storage
 * pools with their layout, health and use, Scrub to read one through and repair what its mirror can; the chosen
 * pool's file system with its snapshots, Take Snapshot and Roll Back to the newest; and every snapshot on its tab.
 * It reads and changes the machine's disks as zpool and zfs do at the prompt.
 */
@TextHolder
public final class ZfsAdminApp implements IDesktopApp {

    private final DiskToolClient disks;
    private int tab;
    private int chosen;
    private String said = "";
    private OsSkin skin = OsSkin.fallback();
    private int lastX;
    private int lastY;
    private int lastW;

    private static final int ROW_H = 12;
    private static final int MB_PER_GB = 1_024;
    /* What a snapshot taken here is called, its number after it. */
    private static final String SNAP = "snap";

    private static final TextKey TITLE = TextKey.of("jsc.zfs_admin.title", "ZFS Administration - Mozilla");
    private static final TextKey NAME = TextKey.of("jsc.zfs_admin.name", "ZFS Administration");
    private static final TextKey TAB_POOLS = TextKey.of("jsc.zfs_admin.tab_pools", "Pools");
    private static final TextKey TAB_FILE_SYSTEMS = TextKey.of("jsc.zfs_admin.tab_file_systems", "File Systems");
    private static final TextKey TAB_SNAPSHOTS = TextKey.of("jsc.zfs_admin.tab_snapshots", "Snapshots");
    private static final TextKey STORAGE_POOLS = TextKey.of("jsc.zfs_admin.storage_pools", "Storage Pools");
    private static final TextKey CREATE_POOL = TextKey.of("jsc.zfs_admin.create_pool", "Create Pool...");
    private static final TextKey SCRUB = TextKey.of("jsc.zfs_admin.scrub", "Scrub");
    private static final TextKey POOL = TextKey.of("jsc.zfs_admin.pool", "Pool");
    private static final TextKey LAYOUT = TextKey.of("jsc.zfs_admin.layout", "Layout");
    private static final TextKey HEALTH = TextKey.of("jsc.zfs_admin.health", "Health");
    private static final TextKey USED = TextKey.of("jsc.zfs_admin.used", "Used");
    private static final TextKey MIRROR = TextKey.of("jsc.zfs_admin.mirror", "mirror, 2 disks");
    private static final TextKey ONE_DISK = TextKey.of("jsc.zfs_admin.one_disk", "1 disk");
    private static final TextKey USED_OF = TextKey.of("jsc.zfs_admin.used_of", "%s of %s");
    private static final TextKey FILE_SYSTEMS_IN = TextKey.of("jsc.zfs_admin.file_systems_in", "File systems in %s");
    private static final TextKey NEW_FILE_SYSTEM = TextKey.of("jsc.zfs_admin.new_file_system", "New File System...");
    private static final TextKey TAKE_SNAPSHOT = TextKey.of("jsc.zfs_admin.take_snapshot", "Take Snapshot");
    private static final TextKey ROLL_BACK = TextKey.of("jsc.zfs_admin.roll_back", "Roll Back...");
    private static final TextKey FILE_SYSTEM = TextKey.of("jsc.zfs_admin.file_system", "File System");
    private static final TextKey FREE = TextKey.of("jsc.zfs_admin.free", "Free");
    private static final TextKey COMPRESSION = TextKey.of("jsc.zfs_admin.compression", "Compression");
    private static final TextKey SNAPSHOTS = TextKey.of("jsc.zfs_admin.snapshots", "Snapshots");
    private static final TextKey SNAPSHOT = TextKey.of("jsc.zfs_admin.snapshot", "Snapshot");
    private static final TextKey REFER = TextKey.of("jsc.zfs_admin.refer", "Refers to");
    private static final TextKey ONLY = TextKey.of("jsc.zfs_admin.only", "Holds alone");
    private static final TextKey NO_POOLS = TextKey.of("jsc.zfs_admin.no_pools", "This machine has no ZFS pools.");
    private static final TextKey NO_SNAPSHOTS = TextKey.of("jsc.zfs_admin.no_snapshots", "No snapshots yet.");
    private static final TextKey MADE_BY_INSTALLER = TextKey.of("jsc.zfs_admin.made_by_installer",
            "A pool is made when a disk is formatted ZFS, by the installer or the disk tools.");
    private static final TextKey ONE_PER_POOL = TextKey.of("jsc.zfs_admin.one_per_pool",
            "Each pool here holds one file system, its own root; its folders live inside it.");
    private static final TextKey SCRUB_ASKED = TextKey.of("jsc.zfs_admin.scrub_asked", "Scrub of %s asked.");
    private static final TextKey SNAPSHOT_TAKEN = TextKey.of("jsc.zfs_admin.snapshot_taken", "Snapshot %s taken.");
    private static final TextKey ROLLED_BACK = TextKey.of("jsc.zfs_admin.rolled_back", "%s rolled back to %s.");
    private static final TextKey ON = TextKey.of("jsc.zfs_admin.on", "on");

    public ZfsAdminApp(final IHostAddress host) {
        this.disks = new DiskToolClient(host);
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 420;
    }

    @Override
    public int defaultHeight() {
        return 260;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        disks.keepUp();
        final SunWebConsole.Colours c = SunWebConsole.colours();
        g.fill(x, y, x + width, y + height, skin.windowBg());
        SunWebConsole.head(g, font, skin, x, y, width, "localhost", "zfs", GameText.resolve(NAME), tabs(), tab);
        final int top = y + SunWebConsole.HEAD_H + 2;
        g.fill(x + 2, top, x + width - 2, y + height - 2, c.page());
        final List<Pool> pools = pools();
        if (pools.isEmpty()) {
            Draw.text(g, font, GameText.resolve(NO_POOLS), x + 8, top + 6, skin.dim());
            return;
        }
        chosen = Math.min(chosen, pools.size() - 1);
        if (tab == 2) {
            renderSnapshots(g, font, c, x, top, width, pools);
        } else {
            renderPools(g, font, c, x, top, width, pools);
        }
        if (!said.isEmpty()) {
            Texts.small(g, font, Texts.clip(font, said, width - 12), x + 6, y + height - 10, skin.dim());
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final Font font = Minecraft.getInstance().font;
        final int tabY = SunWebConsole.tabRowY(lastY);
        if (mouseY >= tabY && mouseY < tabY + 13) {
            final int at = SunWebConsole.tabAt(font, lastX, tabs(), mouseX);
            if (at >= 0) {
                tab = at;
            }
            return;
        }
        final List<Pool> pools = pools();
        if (pools.isEmpty() || tab == 2) {
            return;
        }
        final int top = lastY + SunWebConsole.HEAD_H + 2;
        // The pools' buttons, then the pools' rows, then the file systems' buttons.
        final int buttonsY = top + 4;
        if (hit(mouseY, buttonsY)) {
            final int scrubX = lastX + lastW - 8 - SunWebConsole.buttonWidth(font, GameText.resolve(SCRUB));
            final int createX = scrubX - 4 - SunWebConsole.buttonWidth(font, GameText.resolve(CREATE_POOL));
            if (mouseX >= scrubX) {
                final Pool pool = pools.get(chosen);
                change(DiskCommand.scrub(pool.disk().index(), pool.part().number()), SCRUB_ASKED.with(pool.name()));
            } else if (mouseX >= createX) {
                said = GameText.resolve(MADE_BY_INSTALLER);
            }
            return;
        }
        final int rowsTop = buttonsY + 16 + ROW_H;
        final int index = (int) ((mouseY - rowsTop) / ROW_H);
        if (mouseY >= rowsTop && index >= 0 && index < pools.size()) {
            chosen = index;
            return;
        }
        final int fsButtonsY = rowsTop + pools.size() * ROW_H + 8;
        if (hit(mouseY, fsButtonsY)) {
            clickFileSystemButton(font, mouseX, pools.get(chosen));
        }
    }

    @Override
    public void onClosed() {
        disks.close();
    }

    private List<String> tabs() {
        return List.of(GameText.resolve(TAB_POOLS), GameText.resolve(TAB_FILE_SYSTEMS),
                GameText.resolve(TAB_SNAPSHOTS));
    }

    /* The machine's pools, each once by its first member, named as zpool names them. */
    private List<Pool> pools() {
        final List<Pool> out = new ArrayList<>();
        for (final DiskReport.Disk disk : disks.report().disks()) {
            for (final DiskReport.Part part : disk.parts()) {
                if (!FileSystemType.ZFS.serializedName().equals(part.fs())
                        || part.pool() != null && !part.pool().primary()) {
                    continue;
                }
                final String name = !part.label().isEmpty() ? part.label() : part.mounted() ? "rpool"
                        : "pool" + disk.index() + part.number();
                out.add(new Pool(disk, part, name));
            }
        }
        return out;
    }

    private void renderPools(final GuiGraphics g, final Font font, final SunWebConsole.Colours c, final int x,
                             final int top, final int width, final List<Pool> pools) {
        final int buttonsY = top + 4;
        Draw.text(g, font, GameText.resolve(STORAGE_POOLS), x + 8, buttonsY + 2, skin.text());
        final String scrub = GameText.resolve(SCRUB);
        final String create = GameText.resolve(CREATE_POOL);
        final int scrubX = x + width - 8 - SunWebConsole.buttonWidth(font, scrub);
        SunWebConsole.button(g, font, scrubX, buttonsY, scrub, false);
        SunWebConsole.button(g, font, scrubX - 4 - SunWebConsole.buttonWidth(font, create), buttonsY, create, true);
        final int tableY = buttonsY + 16;
        final int[] cols = {x + 10, x + width * 26 / 100, x + width * 46 / 100, x + width * 60 / 100,
            x + width * 80 / 100};
        header(g, font, c, x, tableY, width, cols, new TextKey[] {POOL, LAYOUT, HEALTH, USED});
        for (int i = 0; i < pools.size(); i++) {
            final Pool pool = pools.get(i);
            final int ry = tableY + ROW_H * (i + 1);
            if (i == chosen) {
                g.fill(x + 6, ry, x + width - 6, ry + ROW_H, c.chosenTab());
            }
            final DiskReport.Pool state = pool.part().pool();
            final boolean degraded = state != null && state.degraded();
            Draw.text(g, font, pool.name(), cols[0], ry + 2, skin.text());
            Draw.text(g, font, GameText.resolve(state != null && state.mirrored() ? MIRROR : ONE_DISK), cols[1],
                    ry + 2, skin.text());
            g.fill(cols[2], ry + 3, cols[2] + 6, ry + 9, degraded ? c.warn() : c.good());
            Draw.text(g, font, degraded ? "DEGRADED" : "ONLINE", cols[2] + 9, ry + 2, skin.text());
            final double frac = Math.min(1.0, pool.part().usedMb() / (double) Math.max(1L, pool.part().sizeMb()));
            final int barW = cols[4] - cols[3] - 8;
            g.fill(cols[3], ry + 3, cols[3] + barW, ry + 9, c.rowAlt());
            Draw.outline(g, cols[3], ry + 3, barW, 6, c.edge());
            g.fill(cols[3] + 1, ry + 4, cols[3] + 1 + (int) ((barW - 2) * frac), ry + 8, c.banner());
            Draw.text(g, font, GameText.resolve(USED_OF.with(size(pool.part().usedMb()), size(pool.part().sizeMb()))),
                    cols[4], ry + 2, skin.text());
        }
        final Pool pool = pools.get(chosen);
        final int fsY = tableY + ROW_H * (pools.size() + 1) + 8;
        Draw.text(g, font, GameText.resolve(FILE_SYSTEMS_IN.with(pool.name())), x + 8, fsY + 2, skin.text());
        int bx = x + width - 8;
        for (final TextKey label : List.of(ROLL_BACK, TAKE_SNAPSHOT, NEW_FILE_SYSTEM)) {
            final String words = GameText.resolve(label);
            bx -= SunWebConsole.buttonWidth(font, words);
            SunWebConsole.button(g, font, bx, fsY, words, label == TAKE_SNAPSHOT);
            bx -= 4;
        }
        final int fsTable = fsY + 16;
        final int[] fsCols = {x + 10, x + width * 34 / 100, x + width * 50 / 100, x + width * 66 / 100,
            x + width * 84 / 100};
        header(g, font, c, x, fsTable, width, fsCols, new TextKey[] {FILE_SYSTEM, USED, FREE, COMPRESSION,
            SNAPSHOTS});
        final int ry = fsTable + ROW_H;
        final DiskReport.Part part = pool.part();
        Draw.text(g, font, pool.name(), fsCols[0], ry + 2, skin.text());
        Draw.text(g, font, size(part.usedMb()), fsCols[1], ry + 2, skin.text());
        Draw.text(g, font, size(Math.max(0L, part.sizeMb() - part.usedMb())), fsCols[2], ry + 2, skin.text());
        Draw.text(g, font, GameText.resolve(ON), fsCols[3], ry + 2, skin.text());
        Draw.text(g, font, String.valueOf(part.snapshots().size()), fsCols[4], ry + 2, skin.text());
    }

    private void renderSnapshots(final GuiGraphics g, final Font font, final SunWebConsole.Colours c, final int x,
                                 final int top, final int width, final List<Pool> pools) {
        final int[] cols = {x + 10, x + width * 50 / 100, x + width * 72 / 100};
        header(g, font, c, x, top + 4, width, cols, new TextKey[] {SNAPSHOT, REFER, ONLY});
        int ry = top + 4 + ROW_H;
        boolean any = false;
        for (final Pool pool : pools) {
            for (final DiskReport.Snap snap : pool.part().snapshots()) {
                Draw.text(g, font, pool.name() + snap.name(), cols[0], ry + 2, skin.text());
                Draw.text(g, font, size(snap.referMb()), cols[1], ry + 2, skin.text());
                Draw.text(g, font, size(snap.onlyMb()), cols[2], ry + 2, skin.text());
                ry += ROW_H;
                any = true;
            }
        }
        if (!any) {
            Draw.text(g, font, GameText.resolve(NO_SNAPSHOTS), cols[0], ry + 2, skin.dim());
        }
    }

    private void header(final GuiGraphics g, final Font font, final SunWebConsole.Colours c, final int x,
                        final int y, final int width, final int[] cols, final TextKey[] heads) {
        g.fill(x + 6, y, x + width - 6, y + ROW_H, c.rowAlt());
        Draw.outline(g, x + 6, y, width - 12, ROW_H, c.edge());
        for (int i = 0; i < heads.length; i++) {
            Draw.text(g, font, GameText.resolve(heads[i]), cols[i], y + 2, skin.text());
        }
    }

    private void clickFileSystemButton(final Font font, final double mouseX, final Pool pool) {
        int bx = lastX + lastW - 8;
        for (final TextKey label : List.of(ROLL_BACK, TAKE_SNAPSHOT, NEW_FILE_SYSTEM)) {
            final int bw = SunWebConsole.buttonWidth(font, GameText.resolve(label));
            bx -= bw;
            if (mouseX >= bx && mouseX < bx + bw) {
                act(label, pool);
                return;
            }
            bx -= 4;
        }
    }

    private void act(final TextKey label, final Pool pool) {
        final List<DiskReport.Snap> snaps = pool.part().snapshots();
        if (label == TAKE_SNAPSHOT) {
            final String name = "@" + SNAP + (newestNumber(snaps) + 1);
            change(DiskCommand.snapshot(pool.disk().index(), pool.part().number(), name),
                    SNAPSHOT_TAKEN.with(pool.name() + name));
        } else if (label == ROLL_BACK && !snaps.isEmpty()) {
            final DiskReport.Snap newest = snaps.getLast();
            change(DiskCommand.rollBack(pool.disk().index(), pool.part().number(), newest.name(), false),
                    ROLLED_BACK.with(pool.name(), newest.name()));
        } else if (label == NEW_FILE_SYSTEM) {
            said = GameText.resolve(ONE_PER_POOL);
        }
    }

    /* Asks for a change, and says {@code done} once the machine has done it, or why it would not. */
    private void change(final String path, final Text done) {
        said = "";
        disks.change(path, refusal -> said = GameText.resolve(refusal == null ? done : DiskTexts.reason(refusal)));
    }

    /*
     * The highest number a snapshot taken here has, 0 for none. Counted from the names and not from how many there
     * are: one destroyed at the prompt leaves fewer of them than the last one's number.
     */
    private static int newestNumber(final List<DiskReport.Snap> snaps) {
        int newest = 0;
        for (final DiskReport.Snap snap : snaps) {
            final int at = snap.name().lastIndexOf('@') + 1;
            if (snap.name().startsWith(SNAP, at)) {
                newest = Math.max(newest, PayloadNumbers.of(snap.name().substring(at + SNAP.length()), 0));
            }
        }
        return newest;
    }

    private static boolean hit(final double mouseY, final int y) {
        return mouseY >= y && mouseY < y + 12;
    }

    /* A size as the console shows it: gigabytes with a decimal past ten, terabytes past a thousand. */
    private static String size(final long mb) {
        if (mb >= MB_PER_GB * 1_000L) {
            return String.format(Locale.ROOT, "%.1f TB", mb / (MB_PER_GB * 1_024.0));
        }
        return mb >= MB_PER_GB ? String.format(Locale.ROOT, "%.1f GB", mb / (double) MB_PER_GB) : mb + " MB";
    }

    /* A pool by the disk and partition it is read from, with its name. */
    private record Pool(DiskReport.Disk disk, DiskReport.Part part, String name) {
    }
}
