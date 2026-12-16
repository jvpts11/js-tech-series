/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.FilesLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.RequestDiskFilesPayload;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The second view of Dolphin's Split: a folder of its own beside the first, with its own trail of folders over it and
 * its own list, so files are dragged from one to the other. A double-click opens a folder in it or a file the way the
 * desktop opens that kind; a crumb goes back up. The same list, with no trail, is a column of Quince OS X's column
 * view, whose folders open in the window.
 */
final class SplitPane {

    private final IHostAddress host;
    private final List<DiskFilesPayload.WireFile> files = new ArrayList<>();
    private final List<int[]> crumbSpans = new ArrayList<>();
    private final List<String> crumbTargets = new ArrayList<>();
    /* As a column of Quince OS X's column view: no trail over it, and a folder clicked opens in the window. */
    private final int crumbH;
    @Nullable
    private final Consumer<String> opener;
    /** The folder in this column the window has open, drawn lit; empty for none. */
    private String marked = "";
    private String dir;
    private int scroll;
    private int selected = -1;
    private long lastClickAt;
    private int left;
    private int top;
    private int width;
    private int height;

    private static final int CRUMB_H = 12;
    private static final long DOUBLE_CLICK_MS = 300L;

    SplitPane(final IHostAddress host, final String dir) {
        this(host, dir, null);
    }

    /**
     * A column of Quince OS X's column view: no trail over it, and a folder clicked in it opens in the window by
     * {@code opener} rather than in the column.
     */
    SplitPane(final IHostAddress host, final String dir, @Nullable final Consumer<String> opener) {
        this.host = host;
        this.dir = dir;
        this.opener = opener;
        this.crumbH = opener == null ? CRUMB_H : 0;
        request();
    }

    /** Lights the folder in this column the window has open. */
    void mark(final String path) {
        this.marked = path;
    }

    /** The folder this view has asked the disk for. */
    String askedDir() {
        return dir;
    }

    /** Takes the listing of its folder: the folders first, each kind by name. */
    void accept(final DiskFilesPayload payload) {
        files.clear();
        files.addAll(payload.files());
        files.sort(Comparator.comparing((DiskFilesPayload.WireFile f) -> !f.directory())
                .thenComparing(f -> FsPaths.fileName(f.path()).toLowerCase(Locale.ROOT)));
        selected = -1;
    }

    /** Asks for its folder again, the disk having changed. */
    void request() {
        PacketDistributor.sendToServer(new RequestDiskFilesPayload(host, dir));
    }

    /** Draws the view at {@code (x, y)}: its trail, then its rows, the chosen one lit, an edge on the active view. */
    void draw(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y, final int w,
              final int h, final String iconSet) {
        left = x;
        top = y;
        width = w;
        height = h;
        g.fill(x, y, x + w, y + h, skin.panelBg());
        crumbSpans.clear();
        crumbTargets.clear();
        if (crumbH > 0) {
            drawCrumbs(g, font, skin, x, y, w);
        }
        Draw.pushScissor(g, x, y + crumbH, x + w, y + h);
        final int rowsShown = visibleRows();
        for (int i = scroll; i < files.size() && i < scroll + rowsShown; i++) {
            final DiskFilesPayload.WireFile f = files.get(i);
            final int ry = y + crumbH + (i - scroll) * FilesLayout.ROW_H;
            final boolean lit = i == selected || f.path().equals(marked);
            if (lit) {
                g.fill(x + 1, ry, x + w - 1, ry + FilesLayout.ROW_H, skin.listSelect());
            }
            FileIcons.draw(g, x + 2, ry, f.directory() ? FileIcons.Kind.FOLDER : FileIcons.kindOf(f.ext()), iconSet);
            final int room = w - FilesLayout.ICON_W - (opener != null && f.directory() ? 14 : 8);
            Draw.text(g, font, Texts.clip(font, FsPaths.fileName(f.path()), room), x + FilesLayout.ICON_W + 5,
                    ry + FilesLayout.TEXT_DY, skin.listRowText(lit));
            if (opener != null && f.directory()) {
                // A column's folder points on to the column it opens, as Quince OS X's did.
                final int tx = x + w - 6;
                final int ty = ry + (FilesLayout.ROW_H - 5) / 2;
                for (int t = 0; t < 3; t++) {
                    g.fill(tx + t, ty + t, tx + t + 1, ty + 5 - t, skin.listRowText(lit));
                }
            }
        }
        Draw.popScissor(g);
        Draw.outline(g, x, y, w, h, skin.edge());
    }

    /* The view's own trail of folders over its rows, each a step back up. */
    private void drawCrumbs(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y,
                            final int w) {
        g.fill(x, y, x + w, y + crumbH, skin.windowBg());
        int cx = x + 4;
        String acc = "";
        final List<String> crumbs = new ArrayList<>();
        crumbs.add("/");
        crumbTargets.add("");
        for (final String seg : dir.split("/")) {
            if (!seg.isEmpty()) {
                acc = acc.isEmpty() ? seg : acc + "/" + seg;
                crumbs.add(seg);
                crumbTargets.add(acc);
            }
        }
        for (int i = 0; i < crumbs.size(); i++) {
            final String crumb = Texts.clip(font, crumbs.get(i), w / 3);
            Draw.text(g, font, crumb, cx, y + 2, i == crumbs.size() - 1 ? skin.text() : skin.dim());
            crumbSpans.add(new int[] {cx, cx + font.width(crumb)});
            cx += font.width(crumb) + 3;
            if (i < crumbs.size() - 1) {
                Draw.text(g, font, ">", cx, y + 2, skin.dim());
                cx += font.width(">") + 3;
            }
        }
        g.fill(x, y + crumbH - 1, x + w, y + crumbH, skin.edge());
    }

    /** Whether the point is on this view. */
    boolean contains(final double mx, final double my) {
        return mx >= left && mx < left + width && my >= top && my < top + height;
    }

    /** A click on the view: a crumb goes there, a row is chosen, and a second click soon after opens it. */
    void click(final double mx, final double my) {
        if (my < top + crumbH) {
            for (int i = 0; i < crumbSpans.size(); i++) {
                if (mx >= crumbSpans.get(i)[0] && mx < crumbSpans.get(i)[1]) {
                    go(crumbTargets.get(i));
                    return;
                }
            }
            return;
        }
        final int index = rowAt(my);
        if (index < 0) {
            selected = -1;
            return;
        }
        // In a column, one click on a folder opens it in the window, its contents in the next column.
        if (opener != null && files.get(index).directory()) {
            opener.accept(files.get(index).path());
            return;
        }
        final long now = System.currentTimeMillis();
        final boolean again = index == selected && now - lastClickAt < DOUBLE_CLICK_MS;
        selected = index;
        lastClickAt = now;
        if (again) {
            final DiskFilesPayload.WireFile f = files.get(index);
            if (f.directory()) {
                go(f.path());
            } else {
                DesktopScreen.requestOpenFile(f.path());
            }
        }
    }

    /** Where something dropped on the view goes: the folder row under it, else the folder the view is on. */
    String dropDir(final double my) {
        final int index = rowAt(my);
        return index >= 0 && files.get(index).directory() ? files.get(index).path() : dir;
    }

    /** Moves the rows by a wheel's turn. */
    void scrolled(final double delta) {
        scroll = Math.max(0, Math.min(Math.max(0, files.size() - visibleRows()), scroll - (int) Math.signum(delta)));
    }

    private void go(final String target) {
        dir = target;
        scroll = 0;
        selected = -1;
        files.clear();
        request();
    }

    private int visibleRows() {
        return Math.max(1, (height - crumbH) / FilesLayout.ROW_H);
    }

    /* The row under that height, or -1 past the last. */
    private int rowAt(final double my) {
        final int index = scroll + (int) ((my - top - crumbH) / FilesLayout.ROW_H);
        return my < top + crumbH || index < 0 || index >= files.size() ? -1 : index;
    }
}
