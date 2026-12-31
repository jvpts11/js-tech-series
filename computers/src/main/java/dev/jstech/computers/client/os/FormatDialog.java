/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.disk.DiskCommand;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FastColor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Frames' Format dialog, which a drive's own menu in This PC opens: its capacity, the file system it is to have,
 * the allocation unit, its label and Quick Format, then Start. It formats through the machine's disk tools, so it
 * offers the file systems the Frames' Disk Management does, and the volume the running system is on is refused as the
 * real one refuses it.
 */
@PaletteHolder
@TextHolder
final class FormatDialog {

    private final IHostAddress host;
    @Nullable
    private DiskToolClient disks;
    private boolean open;
    private boolean xp;
    private String letter = "";
    private String volumeName = "";
    private final TypedText label = new TypedText(LABEL_MAX);
    private int fileSystem;
    private int unit = DEFAULT_UNIT;
    private boolean quick = true;
    /* When Start was pressed, 0 before; and whether the running system's volume refused it. */
    private long startedAt;
    private boolean refused;
    /* Where the dialog stood when last drawn, so a click lands where it was drawn. */
    private int dx;
    private int dy;
    /* Where the pointer was as it was drawn. */
    private int pointerX;
    private int pointerY;

    private static final int W = 150;
    private static final int H = 206;
    private static final int PAD = 7;
    private static final int TITLE_H = 13;
    private static final int FIELD_H = 11;
    private static final int BUTTON_W = 40;
    private static final float HOVER = 0.14F;
    private static final int LABEL_MAX = 32;
    private static final long QUICK_MS = 1_200L;
    private static final long FULL_MS = 4_000L;
    private static final int DEFAULT_UNIT = 0;

    /** The dialog's colours, as the approved picture draws them. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/frames_format",
            new Colours(0xFFF0F0F0, 0xFF1883D7, 0xFFFFFFFF, 0xFF000000, 0xFF7A7A7A, 0xFF404040, 0xFFE1E1E1,
                    0xFFADADAD, 0xFF0078D7, 0xFFDCDCDC, 0xFF333333, 0xFFE6E6E6, 0xFFBCBCBC, 0xFF06B025,
                    0x30000000));

    private static final TextKey TITLE = TextKey.of("jsc.files.format.title", "Format %s (%s:)");
    private static final TextKey CAPACITY = TextKey.of("jsc.files.format.capacity", "Capacity:");
    private static final TextKey FILE_SYSTEM = TextKey.of("jsc.files.format.file_system", "File system:");
    private static final TextKey DEFAULT = TextKey.of("jsc.files.format.default", "%s (Default)");
    private static final TextKey UNIT = TextKey.of("jsc.files.format.unit", "Allocation unit size:");
    private static final TextKey BYTES = TextKey.of("jsc.files.format.bytes", "%s bytes");
    private static final TextKey KILOBYTES = TextKey.of("jsc.files.format.kilobytes", "%s kilobytes");
    private static final TextKey RESTORE = TextKey.of("jsc.files.format.restore", "Restore device defaults");
    private static final TextKey VOLUME_LABEL = TextKey.of("jsc.files.format.volume_label", "Volume label");
    private static final TextKey OPTIONS = TextKey.of("jsc.files.format.options", "Format options");
    private static final TextKey QUICK = TextKey.of("jsc.files.format.quick", "Quick Format");
    private static final TextKey START = TextKey.of("jsc.files.format.start", "Start");
    private static final TextKey CLOSE = TextKey.of("jsc.files.format.close", "Close");
    private static final TextKey CANNOT = TextKey.of("jsc.files.format.cannot", "You can't format this volume.");
    private static final TextKey CANNOT_WHY = TextKey.of("jsc.files.format.cannot_why",
            "It contains the version of Frames that you are using.");
    private static final TextKey DONE = TextKey.of("jsc.files.format.done", "Format complete.");
    /* The allocation units offered, the first the device's own. */
    private static final List<Unit> UNITS = List.of(new Unit(BYTES, "4096"), new Unit(BYTES, "8192"),
            new Unit(KILOBYTES, "16"), new Unit(KILOBYTES, "32"), new Unit(KILOBYTES, "64"));

    FormatDialog(final IHostAddress host) {
        this.host = host;
    }

    boolean isOpen() {
        return open;
    }

    /** Opens on the volume lettered {@code letter}, named {@code name}, as Frames XP's or a later one's. */
    void open(final String letter, final String name, final boolean xp) {
        close();
        this.open = true;
        this.xp = xp;
        this.letter = letter;
        this.volumeName = name;
        this.label.set(name.substring(0, Math.min(name.length(), LABEL_MAX)));
        this.fileSystem = 0;
        this.unit = DEFAULT_UNIT;
        this.quick = true;
        this.startedAt = 0L;
        this.refused = false;
        this.disks = new DiskToolClient(host);
    }

    void close() {
        if (disks != null) {
            disks.close();
            disks = null;
        }
        open = false;
    }

    /** Draws the dialog centred over the window's content {@code (x, y, w, h)}. */
    void render(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                final int mouseX, final int mouseY) {
        if (!open) {
            return;
        }
        if (disks != null) {
            disks.keepUp();
        }
        final Colours c = PALETTE.get();
        pointerX = mouseX;
        pointerY = mouseY;
        dx = x + Math.max(0, (w - W) / 2);
        dy = y + Math.max(0, (h - H) / 2);
        g.fill(dx + 3, dy + 3, dx + W + 3, dy + H + 3, c.shadow());
        g.fill(dx, dy, dx + W, dy + H, c.face());
        Draw.outline(g, dx, dy, W, H, c.edge());
        g.fill(dx + 1, dy + 1, dx + W - 1, dy + TITLE_H, c.title());
        Draw.text(g, font, GameText.resolve(TITLE.with(volumeName, letter)), dx + 5, dy + 3, c.ink());
        Draw.text(g, font, "x", dx + W - 9, dy + 3, c.ink());
        final DiskReport.Part part = part();
        final int fw = W - 2 * PAD;
        int ly = dy + TITLE_H + 4;
        Draw.text(g, font, GameText.resolve(CAPACITY), dx + PAD, ly, c.ink());
        combo(g, font, c, ly + 9, part == null ? "" : DiskSpec.sizeLabel(part.sizeMb()));
        ly += 23;
        Draw.text(g, font, GameText.resolve(FILE_SYSTEM), dx + PAD, ly, c.ink());
        final String fs = types().get(fileSystem).displayName();
        combo(g, font, c, ly + 9, fileSystem == 0 ? GameText.resolve(DEFAULT.with(fs)) : fs);
        ly += 23;
        Draw.text(g, font, GameText.resolve(UNIT), dx + PAD, ly, c.ink());
        final Unit chosen = UNITS.get(unit);
        combo(g, font, c, ly + 9, GameText.resolve(chosen.words().with(chosen.amount())));
        ly += 23;
        final String restore = GameText.resolve(RESTORE);
        button(g, font, c, dx + PAD, ly, font.width(restore) + 12, restore, false);
        ly += 16;
        Draw.text(g, font, GameText.resolve(VOLUME_LABEL), dx + PAD, ly, c.ink());
        g.fill(dx + PAD, ly + 9, dx + PAD + fw, ly + 9 + FIELD_H, c.field());
        Draw.outline(g, dx + PAD, ly + 9, fw, FIELD_H, c.fieldEdge());
        label.draw(g, font, dx + PAD + 3, ly + 11, fw - 6, c.ink(), startedAt == 0L && TypedText.blinks());
        ly += 23;
        final String options = GameText.resolve(OPTIONS);
        Draw.text(g, font, options, dx + PAD, ly, c.ink());
        g.fill(dx + PAD + font.width(options) + 4, ly + 4, dx + PAD + fw, ly + 5, c.rule());
        g.fill(dx + PAD + 4, ly + 10, dx + PAD + 11, ly + 17, c.field());
        Draw.outline(g, dx + PAD + 4, ly + 10, 7, 7, c.check());
        if (quick) {
            g.fill(dx + PAD + 6, ly + 12, dx + PAD + 9, ly + 15, c.ink());
        }
        Draw.text(g, font, GameText.resolve(QUICK), dx + PAD + 15, ly + 10, c.ink());
        ly += 22;
        g.fill(dx + PAD, ly, dx + PAD + fw, ly + 8, c.well());
        Draw.outline(g, dx + PAD, ly, fw, 8, c.wellEdge());
        final float done = progress();
        if (done > 0F && !refused) {
            g.fill(dx + PAD + 1, ly + 1, dx + PAD + 1 + (int) ((fw - 2) * done), ly + 7, c.bar());
        }
        if (refused) {
            Draw.text(g, font, GameText.resolve(CANNOT), dx + PAD, ly + 11, c.ink());
            Draw.text(g, font, GameText.resolve(CANNOT_WHY), dx + PAD, ly + 20, c.ink());
        } else if (done >= 1F) {
            Draw.text(g, font, GameText.resolve(DONE), dx + PAD, ly + 11, c.ink());
        }
        button(g, font, c, dx + W - 2 * BUTTON_W - 2 * PAD + 3, dy + H - 17, BUTTON_W, GameText.resolve(START),
                true);
        button(g, font, c, dx + W - BUTTON_W - PAD, dy + H - 17, BUTTON_W, GameText.resolve(CLOSE), false);
    }

    /** A click while the dialog is up: it takes every one, and closes on Close or the cross. */
    boolean click(final double mx, final double my) {
        if (!open) {
            return false;
        }
        final int fx = dx + PAD;
        final int fw = W - 2 * PAD;
        final int top = dy + TITLE_H + 4;
        if (in(mx, my, dx + W - 12, dy, 12, TITLE_H) || in(mx, my, dx + W - BUTTON_W - PAD, dy + H - 17, BUTTON_W,
                13)) {
            close();
        } else if (in(mx, my, dx + W - 2 * BUTTON_W - 2 * PAD + 3, dy + H - 17, BUTTON_W, 13)) {
            start();
        } else if (startedAt == 0L && in(mx, my, fx, top + 23 + 9, fw, FIELD_H)) {
            fileSystem = (fileSystem + 1) % types().size();
        } else if (startedAt == 0L && in(mx, my, fx, top + 46 + 9, fw, FIELD_H)) {
            unit = (unit + 1) % UNITS.size();
        } else if (startedAt == 0L && in(mx, my, fx, top + 69, fw, 13)) {
            fileSystem = 0;
            unit = DEFAULT_UNIT;
        } else if (startedAt == 0L && in(mx, my, fx, top + 85 + 23 + 10, 60, 9)) {
            quick = !quick;
        }
        return true;
    }

    /** Typing goes to the volume label; Escape closes and Enter starts. */
    boolean keyPressed(final int key, final int modifiers) {
        if (!open) {
            return false;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            close();
        } else if (key == GLFW.GLFW_KEY_ENTER) {
            start();
        } else if (startedAt == 0L) {
            label.press(key, modifiers);
        }
        return true;
    }

    boolean charTyped(final char c) {
        if (!open) {
            return false;
        }
        if (startedAt == 0L) {
            label.type(c);
        }
        return true;
    }

    /* Start: the running system's volume is refused; any other is formatted and named. */
    private void start() {
        final DiskReport.Part part = part();
        final DiskReport.Disk disk = diskOf(part);
        if (startedAt != 0L && progress() < 1F || part == null || disk == null || disks == null) {
            return;
        }
        startedAt = Util.getMillis();
        refused = part.mounted();
        if (refused) {
            return;
        }
        disks.change(DiskCommand.format(disk.index(), part.number(), types().get(fileSystem).serializedName()));
        disks.change(DiskCommand.label(disk.index(), part.number(), label.text()));
    }

    private float progress() {
        if (startedAt == 0L) {
            return 0F;
        }
        return Math.min(1F, (Util.getMillis() - startedAt) / (float) (quick ? QUICK_MS : FULL_MS));
    }

    /* The file systems offered, as the Frames' Disk Management offers them: XP's had no exFAT. */
    private List<FileSystemType> types() {
        return xp ? List.of(FileSystemType.NTFS, FileSystemType.FAT32)
                : List.of(FileSystemType.NTFS, FileSystemType.FAT32, FileSystemType.EXFAT);
    }

    /* The partition lettered as this volume, once the machine has told its disks. */
    @Nullable
    private DiskReport.Part part() {
        if (disks == null) {
            return null;
        }
        for (final DiskReport.Disk disk : disks.report().disks()) {
            for (final DiskReport.Part part : disk.parts()) {
                if (part.letter().equalsIgnoreCase(letter)) {
                    return part;
                }
            }
        }
        return null;
    }

    @Nullable
    private DiskReport.Disk diskOf(@Nullable final DiskReport.Part wanted) {
        if (disks == null || wanted == null) {
            return null;
        }
        for (final DiskReport.Disk disk : disks.report().disks()) {
            if (disk.parts().contains(wanted)) {
                return disk;
            }
        }
        return null;
    }

    private void combo(final GuiGraphics g, final Font font, final Colours c, final int y, final String value) {
        final int fw = W - 2 * PAD;
        g.fill(dx + PAD, y, dx + PAD + fw, y + FIELD_H, c.field());
        Draw.outline(g, dx + PAD, y, fw, FIELD_H, c.fieldEdge());
        Draw.text(g, font, value, dx + PAD + 3, y + 2, c.ink());
        final int ax = dx + PAD + fw - 8;
        for (int i = 0; i < 3; i++) {
            g.fill(ax + i, y + 4 + i, ax + 5 - i, y + 5 + i, c.arrow());
        }
    }

    /* The one under the pointer takes a breath of the system's colour, as these editions' buttons do. */
    private void button(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                        final int w, final String words, final boolean primary) {
        final boolean over = in(pointerX, pointerY, x, y, w, 13);
        g.fill(x, y, x + w, y + 13, over ? FastColor.ARGB32.lerp(HOVER, c.button(), c.primary()) : c.button());
        Draw.outline(g, x, y, w, 13, primary || over ? c.primary() : c.buttonEdge());
        if (primary) {
            Draw.outline(g, x + 1, y + 1, w - 2, 11, c.primary());
        }
        Draw.text(g, font, words, x + (w - font.width(words)) / 2, y + 3, c.ink());
    }

    private static boolean in(final double mx, final double my, final int x, final int y, final int w, final int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** An allocation unit as the list words it: the amount, in bytes or kilobytes. */
    private record Unit(TextKey words, String amount) {
    }

    /** The dialog's colours, as the palette names them. */
    private record Colours(int face, int edge, int title, int ink, int fieldEdge, int arrow, int button,
                           int buttonEdge, int primary, int rule, int check, int well, int wellEdge, int bar,
                           int shadow) {

        int field() {
            return title;
        }
    }
}
