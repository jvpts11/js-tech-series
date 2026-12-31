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
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.disk.DiskCommand;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.disk.DiskTexts;
import dev.jstech.computers.os.disk.ZfsPool;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.CountText;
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
import org.lwjgl.glfw.GLFW;

/**
 * ZFS Administration in the Sun Java Web Console on Solarix (computers/docs/design/operating-systems.md): the storage
 * pools with their layout, health and use, the disks the chosen one is made of and what its last scrub found; every
 * pool's file system, with Take Snapshot and Roll Back to the newest; and every snapshot on its tab. Create Pool makes
 * one of a disk nothing uses, or a mirror of two. It reads and changes the machine's disks as zpool and zfs do at the
 * prompt, and names its pools and disks as they do.
 */
@TextHolder
public final class ZfsAdminApp implements IDesktopApp {

    private final IHostAddress host;
    private final DiskToolClient disks;
    /* The disks picked in the Create Pool dialog, in the order they were. */
    private final List<Integer> picked = new ArrayList<>();
    private int tab;
    private int chosen;
    private String said = "";
    private boolean creating;
    private final TypedText newName = new TypedText(MOST_NAME,
            letter -> Character.isLetterOrDigit(letter) || "_-.".indexOf(letter) >= 0);
    private final DrawnDialog poolBox = new DrawnDialog(() -> GameText.resolve(CREATE_TITLE), () -> this.creating,
            this::drawCreate, () -> this.creating = false);
    private final SunWebBrowser browser;
    private OsSkin skin = OsSkin.fallback();
    private int dialogX;
    private int dialogY;
    private int lastX;
    private int lastY;
    private int lastW;

    private static final int ROW_H = 12;
    private static final int BUTTON_H = 12;
    private static final int MB_PER_GB = 1_024;
    private static final long TICKS_PER_DAY = 24_000L;
    private static final int DIALOG_W = 250;
    private static final int DIALOG_ROWS = 5;
    private static final int DIALOG_H = 31 + DIALOG_ROWS * ROW_H + 34;
    private static final int LIST_TOP = 27;
    private static final int MOST_NAME = 24;
    private static final int POOLS = 0;
    private static final int FILE_SYSTEMS = 1;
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
    private static final TextKey DISKS_IN = TextKey.of("jsc.zfs_admin.disks_in", "Disks in %s");
    private static final TextKey DEVICE = TextKey.of("jsc.zfs_admin.device", "Device");
    private static final TextKey MODEL = TextKey.of("jsc.zfs_admin.model", "Model");
    private static final TextKey STATE = TextKey.of("jsc.zfs_admin.state", "State");
    private static final TextKey REPAIRS = TextKey.of("jsc.zfs_admin.repairs", "Repairs");
    private static final TextKey REMOVED = TextKey.of("jsc.zfs_admin.removed", "removed from the computer");
    private static final TextKey NEVER_SCRUBBED = TextKey.of("jsc.zfs_admin.never_scrubbed",
            "Never scrubbed: Scrub reads all of the pool and finds what is damaged.");
    private static final CountText SCRUBBED = new CountText(
            TextKey.of("jsc.zfs_admin.scrubbed.one", "Last scrub on day %s: %s repaired, %s error left"),
            TextKey.of("jsc.zfs_admin.scrubbed.many", "Last scrub on day %s: %s repaired, %s errors left"));
    private static final TextKey TAKE_SNAPSHOT = TextKey.of("jsc.zfs_admin.take_snapshot", "Take Snapshot");
    private static final TextKey ROLL_BACK = TextKey.of("jsc.zfs_admin.roll_back", "Roll Back...");
    private static final TextKey FILE_SYSTEM = TextKey.of("jsc.zfs_admin.file_system", "File System");
    private static final TextKey MOUNT_POINT = TextKey.of("jsc.zfs_admin.mount_point", "Mount Point");
    private static final TextKey FREE = TextKey.of("jsc.zfs_admin.free", "Free");
    private static final TextKey COMPRESSION = TextKey.of("jsc.zfs_admin.compression", "Compression");
    private static final TextKey SNAPSHOTS = TextKey.of("jsc.zfs_admin.snapshots", "Snapshots");
    private static final TextKey SNAPSHOT = TextKey.of("jsc.zfs_admin.snapshot", "Snapshot");
    private static final TextKey TAKEN = TextKey.of("jsc.zfs_admin.taken", "Taken");
    private static final TextKey ON_DAY = TextKey.of("jsc.zfs_admin.on_day", "day %s");
    private static final TextKey REFER = TextKey.of("jsc.zfs_admin.refer", "Refers to");
    private static final TextKey ONLY = TextKey.of("jsc.zfs_admin.only", "Holds alone");
    private static final TextKey NO_POOLS = TextKey.of("jsc.zfs_admin.no_pools", "This machine has no ZFS pools.");
    private static final TextKey NO_SNAPSHOTS = TextKey.of("jsc.zfs_admin.no_snapshots", "No snapshots yet.");
    private static final TextKey SCRUB_DONE = TextKey.of("jsc.zfs_admin.scrub_done", "%s scrubbed.");
    private static final TextKey SNAPSHOT_TAKEN = TextKey.of("jsc.zfs_admin.snapshot_taken", "Snapshot %s taken.");
    private static final TextKey ROLLED_BACK = TextKey.of("jsc.zfs_admin.rolled_back", "%s rolled back to %s.");
    private static final TextKey NOTHING_TO_ROLL_BACK = TextKey.of("jsc.zfs_admin.nothing_to_roll_back",
            "%s has no snapshot to roll back to.");
    private static final TextKey ROLL_BACK_ASKED = TextKey.of("jsc.zfs_admin.roll_back_asked",
            "Roll %s back to %s? Every item and file changed or added since it was taken is lost.");
    private static final TextKey ON = TextKey.of("jsc.zfs_admin.on", "on");
    private static final TextKey CREATE_TITLE = TextKey.of("jsc.zfs_admin.create_title", "Create Storage Pool");
    private static final TextKey POOL_NAME = TextKey.of("jsc.zfs_admin.pool_name", "Name");
    private static final TextKey PICK_DISKS = TextKey.of("jsc.zfs_admin.pick_disks",
            "Pick a disk, or two for a mirror. What they hold is erased.");
    private static final TextKey NO_FREE_DISK = TextKey.of("jsc.zfs_admin.no_free_disk",
            "No disk is free: the system uses every one there is.");
    private static final TextKey HOLDS = TextKey.of("jsc.zfs_admin.holds", "%s, holds %s");
    private static final TextKey EMPTY = TextKey.of("jsc.zfs_admin.empty", "%s, empty");
    private static final TextKey CREATE = TextKey.of("jsc.zfs_admin.create", "Create");
    private static final TextKey CANCEL = TextKey.of("jsc.zfs_admin.cancel", "Cancel");
    private static final TextKey CREATED = TextKey.of("jsc.zfs_admin.created", "Pool %s created.");
    private static final TextKey BAD_NAME = TextKey.of("jsc.zfs_admin.bad_name",
            "A pool's name begins with a letter, and is none another pool has.");
    private static final TextKey PICK_ONE = TextKey.of("jsc.zfs_admin.pick_one", "Pick a disk first.");
    private static final TextKey ERASE_ASKED = TextKey.of("jsc.zfs_admin.erase_asked",
            "Create the pool %s? All that %s holds is erased.");

    public ZfsAdminApp(final IHostAddress host) {
        this.host = host;
        this.disks = new DiskToolClient(host);
        this.browser = new SunWebBrowser(this, "zfs_admin", this::tabs, () -> this.tab, at -> {
            this.tab = at;
            this.said = "";
        }, this.disks::refresh);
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
        final SunWebConsole.Colours c = SunWebConsole.colours(skin);
        g.fill(x, y, x + width, y + height, skin.windowBg());
        browser.head(g, font, skin, x, y, width, SunWebConsole.hostOf(host), "zfs", GameText.resolve(NAME));
        final int top = y + SunWebConsole.HEAD_H + 2;
        g.fill(x + 2, top, x + width - 2, y + height - 2, c.page());
        final List<ZfsPool> pools = pools();
        chosen = Math.max(0, Math.min(chosen, pools.size() - 1));
        if (tab == POOLS) {
            renderPools(g, font, c, x, top, width, pools);
        } else if (tab == FILE_SYSTEMS) {
            renderFileSystems(g, font, c, x, top, width, pools);
        } else {
            renderSnapshots(g, font, c, x, top, width, pools);
        }
        if (!said.isEmpty()) {
            Texts.small(g, font, Texts.clip(font, said, Texts.smallFits(width - 12)), x + 6, y + height - 10,
                    skin.dim());
        }
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        browser.menus(g, ctx, x, y, width, height);
        if (creating) {
            poolBox.show(g, ctx, DIALOG_W, DIALOG_H, x, y, width, height);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final Font font = Minecraft.getInstance().font;
        if (creating) {
            clickCreate(font, mouseX, mouseY);
            return;
        }
        if (browser.clicked(mouseX, mouseY, button) || tab > FILE_SYSTEMS) {
            return;
        }
        final List<ZfsPool> pools = pools();
        final int buttonsY = lastY + SunWebConsole.HEAD_H + 2 + 4;
        if (mouseY >= buttonsY && mouseY < buttonsY + BUTTON_H) {
            final TextKey pressed = buttonAt(font, mouseX);
            if (pressed != null) {
                act(pressed, pools.isEmpty() ? null : pools.get(chosen));
            }
            return;
        }
        final int rowsTop = buttonsY + 16 + ROW_H;
        final int index = (int) ((mouseY - rowsTop) / ROW_H);
        if (mouseY >= rowsTop && index >= 0 && index < pools.size()) {
            chosen = index;
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (!creating) {
            return browser.keyPressed(key, scanCode, modifiers);
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            creating = false;
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            create();
        } else {
            newName.press(key, modifiers);
        }
        return true;
    }

    @Override
    public boolean charTyped(final char typed) {
        if (creating) {
            newName.type(typed);
        }
        return creating;
    }

    @Override
    public boolean takesTyping() {
        return creating;
    }

    @Override
    public boolean wantsEscape() {
        return creating || browser.menuOpen();
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("tab", () -> this.tab, told -> this.tab = told)
                .number("chosen", () -> this.chosen, told -> this.chosen = Math.max(0, told))
                .on("creating", () -> this.creating, told -> this.creating = told)
                .text("name", this.newName::text, this.newName::follow);
    }

    @Override
    public void onClosed() {
        disks.close();
    }

    private List<String> tabs() {
        return List.of(GameText.resolve(TAB_POOLS), GameText.resolve(TAB_FILE_SYSTEMS),
                GameText.resolve(TAB_SNAPSHOTS));
    }

    private List<ZfsPool> pools() {
        return ZfsPool.of(disks.report(), Platform.SOLARIX);
    }

    /* The page's own buttons, from its right edge in. */
    private List<TextKey> buttons() {
        return tab == POOLS ? List.of(SCRUB, CREATE_POOL) : List.of(ROLL_BACK, TAKE_SNAPSHOT);
    }

    private void renderButtons(final GuiGraphics g, final Font font, final int right, final int y) {
        int bx = right;
        for (final TextKey label : buttons()) {
            final String words = GameText.resolve(label);
            bx -= SunWebConsole.buttonWidth(font, words);
            SunWebConsole.button(g, font, bx, y, words, label == CREATE_POOL || label == TAKE_SNAPSHOT);
            bx -= 4;
        }
    }

    private TextKey buttonAt(final Font font, final double mouseX) {
        int bx = lastX + lastW - 8;
        for (final TextKey label : buttons()) {
            final int bw = SunWebConsole.buttonWidth(font, GameText.resolve(label));
            bx -= bw;
            if (mouseX >= bx && mouseX < bx + bw) {
                return label;
            }
            bx -= 4;
        }
        return null;
    }

    /* The pools, then the disks the chosen one is made of and what its last scrub found. */
    private void renderPools(final GuiGraphics g, final Font font, final SunWebConsole.Colours c, final int x,
                             final int top, final int width, final List<ZfsPool> pools) {
        final int buttonsY = top + 4;
        Draw.text(g, font, GameText.resolve(STORAGE_POOLS), x + 8, buttonsY + 2, skin.text());
        renderButtons(g, font, x + width - 8, buttonsY);
        final int tableY = buttonsY + 16;
        final int[] cols = {x + 10, x + width * 26 / 100, x + width * 46 / 100, x + width * 60 / 100,
            x + width * 80 / 100};
        header(g, font, c, x, tableY, width, cols, new TextKey[] {POOL, LAYOUT, HEALTH, USED});
        if (pools.isEmpty()) {
            Draw.text(g, font, GameText.resolve(NO_POOLS), cols[0], tableY + ROW_H + 2, skin.dim());
            return;
        }
        for (int i = 0; i < pools.size(); i++) {
            final ZfsPool pool = pools.get(i);
            final int ry = tableY + ROW_H * (i + 1);
            chosenRow(g, c, x, ry, width, i);
            final DiskReport.Pool state = pool.part().pool();
            final boolean degraded = state != null && state.degraded();
            Draw.text(g, font, Texts.clip(font, pool.name(), cols[1] - cols[0] - 4), cols[0], ry + 2, skin.text());
            Draw.text(g, font, GameText.resolve(state != null && state.mirrored() ? MIRROR : ONE_DISK), cols[1],
                    ry + 2, skin.text());
            state(g, font, c, cols[2], ry, !degraded, degraded ? "DEGRADED" : "ONLINE");
            final double frac = Math.min(1.0, pool.part().usedMb() / (double) Math.max(1L, pool.part().sizeMb()));
            final int barW = cols[4] - cols[3] - 8;
            g.fill(cols[3], ry + 3, cols[3] + barW, ry + 9, c.rowAlt());
            Draw.outline(g, cols[3], ry + 3, barW, 6, c.edge());
            g.fill(cols[3] + 1, ry + 4, cols[3] + 1 + (int) ((barW - 2) * frac), ry + 8, c.banner());
            Draw.text(g, font, GameText.resolve(USED_OF.with(size(pool.part().usedMb()), size(pool.part().sizeMb()))),
                    cols[4], ry + 2, skin.text());
        }
        renderMembers(g, font, c, x, tableY + ROW_H * (pools.size() + 1) + 8, width, pools.get(chosen));
    }

    private void renderMembers(final GuiGraphics g, final Font font, final SunWebConsole.Colours c, final int x,
                               final int y, final int width, final ZfsPool pool) {
        Draw.text(g, font, GameText.resolve(DISKS_IN.with(pool.name())), x + 8, y + 2, skin.text());
        final int[] cols = {x + 10, x + width * 26 / 100, x + width * 60 / 100, x + width * 80 / 100};
        header(g, font, c, x, y + 14, width, cols, new TextKey[] {DEVICE, MODEL, STATE, REPAIRS});
        final DiskReport.Pool state = pool.part().pool();
        int ry = y + 14 + ROW_H;
        member(g, font, c, cols, ry, pool.disk(), pool.part().number(), state == null ? 0 : state.repairs());
        if (state != null && state.mirrored()) {
            ry += ROW_H;
            final DiskReport.Disk other = disks.report().disk(state.partnerDisk());
            if (other == null) {
                Draw.text(g, font, "-", cols[0], ry + 2, skin.text());
                Draw.text(g, font, Texts.clip(font, GameText.resolve(REMOVED), cols[2] - cols[1] - 4), cols[1],
                        ry + 2, skin.dim());
                state(g, font, c, cols[2], ry, false, "REMOVED");
            } else {
                member(g, font, c, cols, ry, other, state.partnerNumber(), 0);
            }
        }
        final Text scrub = state == null || state.scrubbedAt() < 0L ? NEVER_SCRUBBED.text() : SCRUBBED.of(
                state.errors(), state.scrubbedAt() / TICKS_PER_DAY, size(state.scrubRepairedMb()), state.errors());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(scrub), width - 20), x + 10, ry + ROW_H + 5,
                state != null && state.errors() > 0 ? skin.text() : skin.dim());
    }

    private void member(final GuiGraphics g, final Font font, final SunWebConsole.Colours c, final int[] cols,
                        final int ry, final DiskReport.Disk disk, final int number, final int repairs) {
        Draw.text(g, font, ZfsPool.device(Platform.SOLARIX, disk.index(), number), cols[0], ry + 2, skin.text());
        Draw.text(g, font, Texts.clip(font, disk.model(), cols[2] - cols[1] - 4), cols[1], ry + 2, skin.text());
        state(g, font, c, cols[2], ry, true, "ONLINE");
        Draw.text(g, font, String.valueOf(repairs), cols[3], ry + 2, skin.text());
    }

    /* Each pool's file system: its own root, where it is mounted, what it holds and what it has left. */
    private void renderFileSystems(final GuiGraphics g, final Font font, final SunWebConsole.Colours c, final int x,
                                   final int top, final int width, final List<ZfsPool> pools) {
        final int buttonsY = top + 4;
        Draw.text(g, font, GameText.resolve(TAB_FILE_SYSTEMS), x + 8, buttonsY + 2, skin.text());
        renderButtons(g, font, x + width - 8, buttonsY);
        final int tableY = buttonsY + 16;
        final int[] cols = {x + 10, x + width * 24 / 100, x + width * 42 / 100, x + width * 55 / 100,
            x + width * 68 / 100, x + width * 86 / 100};
        header(g, font, c, x, tableY, width, cols, new TextKey[] {FILE_SYSTEM, MOUNT_POINT, USED, FREE, COMPRESSION,
            SNAPSHOTS});
        if (pools.isEmpty()) {
            Draw.text(g, font, GameText.resolve(NO_POOLS), cols[0], tableY + ROW_H + 2, skin.dim());
            return;
        }
        for (int i = 0; i < pools.size(); i++) {
            final ZfsPool pool = pools.get(i);
            final DiskReport.Part part = pool.part();
            final int ry = tableY + ROW_H * (i + 1);
            chosenRow(g, c, x, ry, width, i);
            Draw.text(g, font, Texts.clip(font, pool.name(), cols[1] - cols[0] - 4), cols[0], ry + 2, skin.text());
            Draw.text(g, font, Texts.clip(font, part.mounted() ? "/" : "/" + pool.name(), cols[2] - cols[1] - 4),
                    cols[1], ry + 2, skin.text());
            Draw.text(g, font, size(part.usedMb()), cols[2], ry + 2, skin.text());
            Draw.text(g, font, size(part.freeMb()), cols[3], ry + 2, skin.text());
            Draw.text(g, font, GameText.resolve(ON), cols[4], ry + 2, skin.text());
            Draw.text(g, font, String.valueOf(part.snapshots().size()), cols[5], ry + 2, skin.text());
        }
    }

    private void renderSnapshots(final GuiGraphics g, final Font font, final SunWebConsole.Colours c, final int x,
                                 final int top, final int width, final List<ZfsPool> pools) {
        final int[] cols = {x + 10, x + width * 44 / 100, x + width * 62 / 100, x + width * 80 / 100};
        header(g, font, c, x, top + 4, width, cols, new TextKey[] {SNAPSHOT, TAKEN, REFER, ONLY});
        int ry = top + 4 + ROW_H;
        boolean any = false;
        for (final ZfsPool pool : pools) {
            for (final DiskReport.Snap snap : pool.part().snapshots()) {
                Draw.text(g, font, Texts.clip(font, pool.name() + snap.name(), cols[1] - cols[0] - 4), cols[0], ry + 2,
                        skin.text());
                Draw.text(g, font, GameText.resolve(ON_DAY.with(snap.takenAt() / TICKS_PER_DAY)), cols[1], ry + 2,
                        skin.text());
                Draw.text(g, font, size(snap.referMb()), cols[2], ry + 2, skin.text());
                Draw.text(g, font, size(snap.onlyMb()), cols[3], ry + 2, skin.text());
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

    private void chosenRow(final GuiGraphics g, final SunWebConsole.Colours c, final int x, final int ry,
                           final int width, final int index) {
        if (index == chosen) {
            g.fill(x + 6, ry, x + width - 6, ry + ROW_H, c.chosenTab());
        }
    }

    /* A health word with its light before it, the word as zpool says it. */
    private void state(final GuiGraphics g, final Font font, final SunWebConsole.Colours c, final int x, final int ry,
                       final boolean well, final String word) {
        g.fill(x, ry + 3, x + 6, ry + 9, well ? c.good() : c.warn());
        Draw.text(g, font, word, x + 9, ry + 2, skin.text());
    }

    private void act(final TextKey label, final ZfsPool pool) {
        if (label == CREATE_POOL) {
            creating = true;
            newName.clear();
            picked.clear();
            said = "";
        } else if (pool == null) {
            said = GameText.resolve(NO_POOLS);
        } else if (label == SCRUB) {
            change(DiskCommand.scrub(pool.disk().index(), pool.part().number()), SCRUB_DONE.with(pool.name()));
        } else if (label == TAKE_SNAPSHOT) {
            final String name = "@" + SNAP + (newestNumber(pool.part().snapshots()) + 1);
            change(DiskCommand.snapshot(pool.disk().index(), pool.part().number(), name),
                    SNAPSHOT_TAKEN.with(pool.name() + name));
        } else if (label == ROLL_BACK) {
            rollBack(pool);
        }
    }

    /* Asked first, since what changed after the snapshot goes and nothing brings it back. */
    private void rollBack(final ZfsPool pool) {
        final List<DiskReport.Snap> snaps = pool.part().snapshots();
        if (snaps.isEmpty()) {
            said = GameText.resolve(NOTHING_TO_ROLL_BACK.with(pool.name()));
            return;
        }
        final String newest = snaps.getLast().name();
        ActiveDesktop.ask(GameText.resolve(NAME), GameText.resolve(ROLL_BACK_ASKED.with(pool.name(),
                pool.name() + newest)), () -> change(DiskCommand.rollBack(pool.disk().index(), pool.part().number(),
                newest, false), ROLLED_BACK.with(pool.name(), newest)));
    }

    /* Asks for a change, and says {@code done} once the machine has done it, or why it would not. */
    private void change(final String path, final Text done) {
        said = "";
        disks.change(path, refusal -> said = GameText.resolve(refusal == null ? done : DiskTexts.reason(refusal)));
    }

    /* The disks a new pool may be made of: those no partition of which the system uses. */
    private List<DiskReport.Disk> freeDisks() {
        return disks.report().disks().stream().filter(disk -> !disk.inUse()).limit(DIALOG_ROWS).toList();
    }

    /* What the Create Storage Pool window holds, drawn where the window stands now; its clicks look there too. */
    private void drawCreate(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width,
                            final int height) {
        final Font font = ctx.font();
        final SunWebConsole.Colours c = SunWebConsole.colours(skin);
        dialogX = x;
        dialogY = y;
        Draw.text(g, font, GameText.resolve(POOL_NAME), x + 6, y + 6, skin.text());
        skin.field(g, x + 60, y + 3, DIALOG_W - 68, 13, true);
        newName.draw(g, font, x + 63, y + 6, DIALOG_W - 74, skin.text(), TypedText.blinks());
        final List<DiskReport.Disk> free = freeDisks();
        if (free.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(NO_FREE_DISK), DIALOG_W - 12), x + 6, y + LIST_TOP,
                    skin.dim());
        }
        for (int i = 0; i < free.size(); i++) {
            final DiskReport.Disk disk = free.get(i);
            final int ry = y + LIST_TOP - 4 + i * ROW_H;
            Draw.outline(g, x + 8, ry + 2, 8, 8, c.edge());
            if (picked.contains(disk.index())) {
                g.fill(x + 10, ry + 4, x + 14, ry + 8, c.banner());
            }
            final long held = held(disk);
            final Text about = held <= 0L ? EMPTY.with(size(disk.sizeMb())) : HOLDS.with(size(disk.sizeMb()),
                    size(held));
            Draw.text(g, font, Texts.clip(font, ZfsPool.wholeDevice(Platform.SOLARIX, disk.index()) + "  "
                    + GameText.resolve(about), DIALOG_W - 28), x + 20, ry + 2, skin.text());
        }
        final int foot = y + DIALOG_H - 28;
        Texts.small(g, font, Texts.clip(font, GameText.resolve(PICK_DISKS), Texts.smallFits(DIALOG_W - 12)), x + 6,
                foot, skin.dim());
        final String create = GameText.resolve(CREATE);
        final String cancel = GameText.resolve(CANCEL);
        final int cancelX = x + DIALOG_W - 6 - SunWebConsole.buttonWidth(font, cancel);
        SunWebConsole.button(g, font, cancelX, foot + 12, cancel, false);
        SunWebConsole.button(g, font, cancelX - 4 - SunWebConsole.buttonWidth(font, create), foot + 12, create, true);
    }

    private void clickCreate(final Font font, final double mouseX, final double mouseY) {
        final int x = dialogX;
        final int y = dialogY;
        final int buttonsY = y + DIALOG_H - 16;
        if (mouseY >= buttonsY && mouseY < buttonsY + BUTTON_H) {
            final int cancelX = x + DIALOG_W - 6 - SunWebConsole.buttonWidth(font, GameText.resolve(CANCEL));
            final int createX = cancelX - 4 - SunWebConsole.buttonWidth(font, GameText.resolve(CREATE));
            if (mouseX >= cancelX && mouseX < x + DIALOG_W - 6) {
                creating = false;
            } else if (mouseX >= createX && mouseX < cancelX - 4) {
                create();
            }
            return;
        }
        final int row = (int) Math.floor((mouseY - (y + LIST_TOP - 4)) / ROW_H);
        final List<DiskReport.Disk> free = freeDisks();
        if (mouseX < x || mouseX >= x + DIALOG_W || row < 0 || row >= free.size()) {
            return;
        }
        final Integer disk = free.get(row).index();
        if (!picked.remove(disk)) {
            // A third takes the place of the first picked: a pool here is on one disk or mirrored on two.
            if (picked.size() == 2) {
                picked.removeFirst();
            }
            picked.add(disk);
        }
    }

    /* Makes the pool asked for, once whatever is on its disks has been agreed to go. */
    private void create() {
        final String name = newName.text();
        if (!ZfsPool.nameable(name) || pools().stream().anyMatch(pool -> pool.name().equals(name))) {
            said = GameText.resolve(BAD_NAME);
            return;
        }
        if (picked.isEmpty()) {
            said = GameText.resolve(PICK_ONE);
            return;
        }
        final ZfsPool.Member first = new ZfsPool.Member(picked.getFirst(), ZfsPool.Member.WHOLE);
        final ZfsPool.Member second = picked.size() < 2 ? null
                : new ZfsPool.Member(picked.getLast(), ZfsPool.Member.WHOLE);
        final List<String> holding = new ArrayList<>();
        for (final int index : picked) {
            final DiskReport.Disk disk = disks.report().disk(index);
            if (disk != null && held(disk) > 0L) {
                holding.add(ZfsPool.wholeDevice(Platform.SOLARIX, index));
            }
        }
        creating = false;
        final Runnable make = () -> change(DiskCommand.pool(name, first, second), CREATED.with(name));
        if (holding.isEmpty()) {
            make.run();
        } else {
            ActiveDesktop.ask(GameText.resolve(CREATE_TITLE), GameText.resolve(ERASE_ASKED.with(name,
                    String.join(", ", holding))), make);
        }
    }

    /* What all of a disk's partitions hold between them, in megabytes. */
    private static long held(final DiskReport.Disk disk) {
        return disk.parts().stream().mapToLong(DiskReport.Part::usedMb).sum();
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

    /* A size as the console shows it: gigabytes with a decimal past ten, terabytes past a thousand. */
    private static String size(final long mb) {
        if (mb >= MB_PER_GB * 1_000L) {
            return String.format(Locale.ROOT, "%.1f TB", mb / (MB_PER_GB * 1_024.0));
        }
        return mb >= MB_PER_GB ? String.format(Locale.ROOT, "%.1f GB", mb / (double) MB_PER_GB) : mb + " MB";
    }
}
