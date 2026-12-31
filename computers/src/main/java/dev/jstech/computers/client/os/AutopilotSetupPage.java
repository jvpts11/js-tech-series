/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.IOwnInstallerPage;
import dev.jstech.computers.gui.layout.InstallerLayout;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.InstallerActionPayload;
import dev.jstech.computers.os.autopilot.Autopilot;
import dev.jstech.computers.os.disk.DiskSizes;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.install.DiskChoices;
import dev.jstech.computers.os.install.DiskSpot;
import dev.jstech.computers.os.install.InstallPlan;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerPage;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.LanguageInfo;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Frames 12's installer (computers/docs/design/operating-systems.md), the first page of the system that will be: one of
 * Autopilot's panes over its wallpaper, the steps down the left side and the one in hand at the right. Each disk is a
 * card with what is on it drawn in its share, the place the system goes in the fade; a press on another part puts it
 * there, and Change opens what a partitioner does with it.
 */
@PaletteHolder
@TextHolder
public final class AutopilotSetupPage implements IOwnInstallerPage {

    private final Consumer<InstallerActionPayload> send;
    private final IHostAddress host;
    private final IHostAddress monitor;
    private final IntSupplier npuTops;
    private final List<ShellPen.Hit> hits = new ArrayList<>();
    private InstallerFlow flow;
    private final TypedText typing = new TypedText(InstallerFlow.MOST_NAME_LETTERS);
    /* The first of the disks shown, of a list longer than the pane. */
    private int first;
    /* Whether what is done with a partition is out, what is being asked before it is done, and the size being typed. */
    private boolean changing;
    private int asking;
    @Nullable
    private String sizing;
    /* The disk a partition was just made on, and from where, until the machine shows it. */
    private int madeOn = InstallerFlow.NO_DISK;
    private long madeAt;
    private int glassX;
    private int glassY;

    private static final int W = Math.round(InstallerLayout.WIDTH / LiveWindow.TIMES);
    private static final int H = Math.round(InstallerLayout.HEIGHT / LiveWindow.TIMES);
    private static final int PANE_X = 66;
    private static final int PANE_Y = 34;
    private static final int PANE_W = 380;
    private static final int PANE_H = 270;
    private static final int SIDE_W = 116;
    private static final int IN_X = PANE_X + 130;
    private static final int IN_W = PANE_W - 144;
    private static final int FOOT_Y = PANE_Y + PANE_H - 25;
    private static final int BUTTON_H = 16;
    private static final int STEP_H = 20;
    private static final int DISKS_SHOWN = 2;
    private static final int DISK_STEP = 82;
    private static final int DISK_H = 74;
    private static final int BAR_H = 24;
    private static final int LEAST_PART = 14;
    private static final float HEADING = 1.5F;
    private static final int LINE = 9;
    private static final int CARET_TICKS = 10;
    private static final int SIZE_DIGITS = 8;
    private static final long MB_PER_GB = 1_024L;
    private static final double WASH = 0.72;
    private static final String[] TICK = {"......X", ".....XX", "X...XX.", "XX.XX..", ".XXX...", "..X...."};

    /** What is on a disk by its colour, and the haze over the wallpaper: {@code jsc:installer/frames_12}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "installer/frames_12",
            new Colours(0x800A1226, 0xFFE08A3A, 0xFF8A6AD8, 0xFF8A96B0, 0xFF3FA88A));

    private static final TextKey STEP_LANGUAGE = TextKey.of("jsc.installer.frames_12.step_language", "Language");
    private static final TextKey STEP_WHERE = TextKey.of("jsc.installer.frames_12.step_where", "Where it goes");
    private static final TextKey STEP_COPY = TextKey.of("jsc.installer.frames_12.step_copy", "Putting it there");
    private static final TextKey STEP_NAME = TextKey.of("jsc.installer.frames_12.step_name", "Your name");
    private static final TextKey NPU = TextKey.of("jsc.installer.frames_12.npu",
            "This PC has an NPU: Autopilot will be ready.");
    private static final TextKey NO_NPU = TextKey.of("jsc.installer.frames_12.no_npu",
            "Autopilot needs an NPU of %s TOPS. Frames runs without it here.");
    private static final TextKey SPEAKS = TextKey.of("jsc.installer.frames_12.speaks",
            "Frames speaks the language of your game.");
    private static final TextKey LANGUAGE = TextKey.of("jsc.installer.frames_12.language", "%s, %s");
    private static final TextKey NEEDS = TextKey.of("jsc.installer.frames_12.needs", "It takes %s of a disk.");
    private static final TextKey STAYS = TextKey.of("jsc.installer.frames_12.stays",
            "What is on the disk already stays as it is.");
    private static final TextKey DISK = TextKey.of("jsc.installer.frames_12.disk", "Disk %s");
    private static final TextKey KIND_AND_SIZE = TextKey.of("jsc.installer.frames_12.kind_and_size", "%s, %s");
    private static final TextKey FREE = TextKey.of("jsc.installer.frames_12.free", "Free");
    private static final TextKey START_UP = TextKey.of("jsc.installer.frames_12.start_up", "Start-up");
    private static final TextKey FILES = TextKey.of("jsc.installer.frames_12.files", "Files");
    private static final TextKey FOR_FRAMES = TextKey.of("jsc.installer.frames_12.for_frames", "%s for Frames");
    private static final TextKey BESIDE = TextKey.of("jsc.installer.frames_12.beside", "%s for Frames, beside %s");
    private static final TextKey WHOLE = TextKey.of("jsc.installer.frames_12.whole", "The whole disk for Frames, %s");
    private static final TextKey WITH_FILES = TextKey.of("jsc.installer.frames_12.with_files",
            "Frames goes in with what is there");
    private static final TextKey FORMATTED = TextKey.of("jsc.installer.frames_12.formatted",
            "Formatted for Frames: what is in it goes");
    private static final TextKey HAS_FREE = TextKey.of("jsc.installer.frames_12.has_free", "%s free");
    private static final TextKey NO_FREE = TextKey.of("jsc.installer.frames_12.no_free", "No free space");
    private static final TextKey NO_DISK = TextKey.of("jsc.installer.frames_12.no_disk",
            "This PC has no disk to put it on.");
    private static final TextKey CHANGE = TextKey.of("jsc.installer.frames_12.change", "Change");
    private static final TextKey DELETE = TextKey.of("jsc.installer.frames_12.delete", "Delete");
    private static final TextKey FORMAT = TextKey.of("jsc.installer.frames_12.format", "Format");
    private static final TextKey NEW = TextKey.of("jsc.installer.frames_12.new", "New");
    private static final TextKey EXTEND = TextKey.of("jsc.installer.frames_12.extend", "Extend");
    private static final TextKey CLOSE = TextKey.of("jsc.installer.frames_12.close", "Close");
    private static final TextKey SIZE = TextKey.of("jsc.installer.frames_12.size", "Size");
    private static final TextKey MAKE = TextKey.of("jsc.installer.frames_12.make", "Make it");
    private static final TextKey ALL_GOES = TextKey.of("jsc.installer.frames_12.all_goes",
            "Everything in it goes for good.");
    private static final TextKey KEEP = TextKey.of("jsc.installer.frames_12.keep", "Keep it");
    private static final TextKey PERCENT = TextKey.of("jsc.installer.frames_12.percent", "%s%%");
    private static final TextKey LEAVE_IT = TextKey.of("jsc.installer.frames_12.leave_it",
            "You can leave it to work. It asks one thing more when it is done.");
    private static final TextKey CALLED = TextKey.of("jsc.installer.frames_12.called",
            "The other computers of your network see this name.");
    private static final TextKey RESTART_LINE = TextKey.of("jsc.installer.frames_12.restart_line",
            "Restart to start it. This computer is now called %s.");
    private static final TextKey LEAVE = TextKey.of("jsc.installer.frames_12.leave", "Leave");
    private static final TextKey BACK = TextKey.of("jsc.installer.frames_12.back", "Back");
    private static final TextKey NEXT = TextKey.of("jsc.installer.frames_12.next", "Next");
    private static final TextKey INSTALL = TextKey.of("jsc.installer.frames_12.install", "Install");
    private static final TextKey RESTART = TextKey.of("jsc.installer.frames_12.restart", "Restart now");
    private static final TextKey[] STEPS = {STEP_LANGUAGE, STEP_WHERE, STEP_COPY, STEP_NAME};

    public AutopilotSetupPage(final InstallerFlow flow, final IHostAddress host, final IHostAddress monitor,
                              final Consumer<InstallerActionPayload> send, final IntSupplier npuTops) {
        this.send = send;
        this.host = host;
        this.monitor = monitor;
        this.npuTops = npuTops;
        this.accept(flow, false);
    }

    @Override
    public void accept(final InstallerFlow given, final boolean samePage) {
        this.flow = given;
        this.asking = 0;
        if (samePage) {
            this.chooseMade();
            return;
        }
        this.changing = false;
        this.sizing = null;
        this.typing.set(given.computerName());
    }

    @Override
    public void paint(final GuiGraphics g, final Font font, final int x, final int y, final int ticksDone,
                      final int blink, final int mouseX, final int mouseY) {
        this.hits.clear();
        this.glassX = x;
        this.glassY = y;
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(LiveWindow.TIMES, LiveWindow.TIMES, 1.0F);
        WallpaperStyle.EXA.paint(g, W, H, true);
        g.fill(0, 0, W, H, PALETTE.get().haze());
        final AutopilotPen pen = new AutopilotPen(g, font, false, this.hits,
                Math.round((mouseX - x) / LiveWindow.TIMES), Math.round((mouseY - y) / LiveWindow.TIMES));
        pen.pane(PANE_X, PANE_Y, PANE_W, PANE_H);
        pen.rect(PANE_X + SIDE_W, PANE_Y + ShellPen.EDGE, ShellPen.THIN, PANE_H - 2, pen.colours().line());
        final InstallerPage page = this.flow.page();
        this.side(pen, page);
        pen.text(ShellPen.say(this.flow.style().heading(page, this.flow.systemName())), IN_X, PANE_Y + 16, pen.ink(),
                HEADING);
        switch (page) {
            case WELCOME -> this.welcome(pen);
            case DISK -> this.disks(pen, blink);
            case COPY -> this.copy(pen, ticksDone);
            case NAME -> this.name(pen, blink);
            default -> {
                this.said(pen, RESTART_LINE.with(this.flow.computerName()), PANE_Y + 34);
                this.main(pen, "restart", RESTART, true, () -> this.act(InstallerActionPayload.ACTION_REBOOT, 0));
            }
        }
        g.pose().popPose();
    }

    @Override
    public boolean key(final int key, final int modifiers) {
        final InstallerPage page = this.flow.page();
        final boolean enter = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if (page == InstallerPage.NAME) {
            if (enter) {
                this.named();
            } else {
                this.typing.press(key, modifiers);
            }
            // The page has a name to type, so no key of it is ever the game's: the inventory's is a letter.
            return true;
        }
        if (page == InstallerPage.DISK) {
            return this.diskKey(key, enter);
        }
        if (enter && page != InstallerPage.COPY) {
            this.act(page == InstallerPage.WELCOME ? InstallerActionPayload.ACTION_NEXT
                    : InstallerActionPayload.ACTION_REBOOT, 0);
            return true;
        }
        return false;
    }

    @Override
    public boolean typed(final char letter) {
        if (this.flow.page() == InstallerPage.DISK && this.sizing != null) {
            if (letter >= '0' && letter <= '9' && this.sizing.length() < SIZE_DIGITS) {
                this.sizing = (this.sizing.equals("0") ? "" : this.sizing) + letter;
            }
            return true;
        }
        return this.flow.page() == InstallerPage.NAME && this.typing.type(letter);
    }

    @Override
    public void shares(final String page, final SharedFields fields) {
        fields.text(page + "name", this.typing::text, this.typing::follow)
                .number(page + "row", () -> this.first, to -> this.first = Math.max(0, to))
                .on(page + "changing", () -> this.changing, to -> this.changing = to)
                .number(page + "asking", () -> this.asking, to -> this.asking = to)
                .words(page + "sizing", () -> this.sizing == null ? List.of() : List.of(this.sizing, "."),
                        to -> this.sizing = to.isEmpty() ? null : to.getFirst());
    }

    @Override
    public boolean click(final double mouseX, final double mouseY) {
        return ShellPen.press(this.hits, (mouseX - this.glassX) / LiveWindow.TIMES,
                (mouseY - this.glassY) / LiveWindow.TIMES);
    }

    /** Escape takes back a question, then the size being typed, then what is done with a partition. */
    @Override
    public boolean escape() {
        final boolean was = this.asking != 0 || this.sizing != null || this.changing;
        if (this.asking != 0) {
            this.asking = 0;
        } else if (this.sizing != null) {
            this.sizing = null;
        } else {
            this.changing = false;
        }
        return was;
    }

    @Override
    public boolean scrolled(final double delta) {
        if (this.flow.page() != InstallerPage.DISK || this.flow.disks().size() <= DISKS_SHOWN) {
            return false;
        }
        this.first += delta > 0 ? -1 : 1;
        return true;
    }

    @Override
    @Nullable
    public int[] point(final String named) {
        final int[] at = ShellPen.point(this.hits, named);
        return at == null ? null : new int[] {Math.round(this.glassX + at[0] * LiveWindow.TIMES),
            Math.round(this.glassY + at[1] * LiveWindow.TIMES)};
    }

    /* The mark and the name, the four steps with those behind ticked, and whether Autopilot will be there. */
    private void side(final AutopilotPen pen, final InstallerPage page) {
        final int left = PANE_X + 14;
        pen.mark(left, PANE_Y + 16, 10.67F, ShellPen.EDGE);
        pen.text(this.flow.systemName(), left, PANE_Y + 46, pen.ink(), HEADING);
        final int now = switch (page) {
            case WELCOME -> 0;
            case DISK -> 1;
            case COPY -> 2;
            case NAME -> 3;
            default -> STEPS.length;
        };
        for (int i = 0; i < STEPS.length; i++) {
            final float y = PANE_Y + 74 + i * STEP_H;
            if (i == now) {
                pen.rect(PANE_X + 6, y - 5, 104, 17, pen.pale());
                pen.line(PANE_X + 6, y + 10.67F, 104, ShellPen.EDGE);
            }
            final int ink = i < now ? pen.colours().done() : i == now ? pen.ink() : pen.dim();
            if (i < now) {
                pen.glyph(TICK, left, y, ink, 0.9F);
            } else {
                pen.text(Integer.toString(i + 1), left + 2, y, ink, ShellPen.SMALL);
            }
            pen.text(pen.cut(ShellPen.say(STEPS[i]), 80, ShellPen.SMALL), left + 14, y, ink, ShellPen.SMALL);
        }
        final boolean strong = this.npuTops.getAsInt() >= Autopilot.LEAST_TOPS;
        final List<String> words = AutopilotFiles.lines(pen, ShellPen.say(strong ? NPU.text()
                : NO_NPU.with(Autopilot.LEAST_TOPS)), 94);
        final float top = PANE_Y + PANE_H - 6 - words.size() * LINE;
        pen.plane(left, top - 13);
        for (int i = 0; i < words.size(); i++) {
            pen.text(words.get(i), left, top + i * LINE, pen.dim(), ShellPen.SMALL);
        }
    }

    private void welcome(final AutopilotPen pen) {
        this.said(pen, SPEAKS.text(), PANE_Y + 34);
        final Minecraft game = Minecraft.getInstance();
        final LanguageInfo spoken = game.getLanguageManager().getLanguage(game.getLanguageManager().getSelected());
        pen.card(IN_X, PANE_Y + 50, IN_W, 30, true);
        pen.text(spoken == null ? game.getLanguageManager().getSelected()
                : ShellPen.say(LANGUAGE.with(spoken.name(), spoken.region())), IN_X + 9, PANE_Y + 61, pen.ink(),
                ShellPen.WORDS);
        this.said(pen, NEEDS.with(DiskSizes.said(this.flow.footprintMb())), PANE_Y + 92);
        this.other(pen, "leave", LEAVE, () -> this.act(InstallerActionPayload.ACTION_QUIT, 0));
        this.main(pen, "next", NEXT, true, () -> this.act(InstallerActionPayload.ACTION_NEXT, 0));
    }

    private void disks(final AutopilotPen pen, final int blink) {
        this.said(pen, STAYS.text(), PANE_Y + 34);
        final List<InstallerFlow.Disk> disks = this.flow.disks();
        this.first = Math.max(0, Math.min(this.first, disks.size() - DISKS_SHOWN));
        final List<DiskChoices.Pick> picks = DiskChoices.picks(this.flow);
        final DiskChoices.Pick chosen = picks.isEmpty() ? null : picks.get(DiskChoices.indexOfChosen(this.flow, picks));
        for (int i = 0; i < DISKS_SHOWN && this.first + i < disks.size(); i++) {
            this.disk(pen, disks.get(this.first + i), this.first + i, PANE_Y + 50 + i * DISK_STEP, chosen, blink);
        }
        if (disks.isEmpty()) {
            pen.text(ShellPen.say(NO_DISK), IN_X, PANE_Y + 54, pen.ink(), ShellPen.SMALL);
        }
        if (disks.size() > DISKS_SHOWN) {
            final float tall = DISKS_SHOWN * DISK_STEP - 8;
            final float thumb = tall * DISKS_SHOWN / disks.size();
            final float at = PANE_Y + 50 + (tall - thumb) * this.first / (disks.size() - DISKS_SHOWN);
            pen.rect(IN_X + IN_W + 4, at, 2, thumb, pen.chosen());
            ScrollGrips.upright(pen.graphics(), IN_X + IN_W + 4, PANE_Y + 50, 2, tall, at, thumb,
                    disks.size() - DISKS_SHOWN, to -> this.first = to);
        }
        // Install stands grey where the system cannot go: what has to be done first is said whole, over the button.
        if (chosen != null && !this.flow.plan().ok()) {
            this.said(pen, this.comesOf(chosen), PANE_Y + 50 + DISKS_SHOWN * DISK_STEP - 4);
        }
        this.other(pen, "back", BACK, () -> this.act(InstallerActionPayload.ACTION_BACK, 0));
        this.main(pen, "install", INSTALL, this.flow.canContinue() && this.flow.plan().ok() && this.sizing == null,
                () -> this.act(InstallerActionPayload.ACTION_NEXT, 0));
    }

    /* One disk: what it is, what is on it in its share, and what comes of putting the system there. */
    private void disk(final AutopilotPen pen, final InstallerFlow.Disk disk, final int index, final int y,
                      @Nullable final DiskChoices.Pick chosen, final int blink) {
        final boolean on = chosen != null && chosen.disk().slot() == disk.slot();
        pen.card(IN_X, y, IN_W, DISK_H, on);
        pen.bold(ShellPen.say(DISK.with(disk.slot())), IN_X + 8, y + 7, pen.ink(), ShellPen.SMALL);
        pen.textTo(ShellPen.say(KIND_AND_SIZE.with(kind(disk), DiskSizes.said(disk.sizeMb()))), IN_X + IN_W - 8, y + 7,
                pen.dim(), ShellPen.SMALL);
        final List<DiskSpot> spots = this.flow.spotsOn(disk);
        final float room = IN_W - 16 - spots.size() * LEAST_PART;
        float x = IN_X + 8;
        for (int i = 0; i < spots.size(); i++) {
            final DiskSpot spot = spots.get(i);
            final float wide = LEAST_PART + (float) (Math.max(0, room) * spot.sizeMb() / Math.max(1.0, disk.sizeMb()));
            this.part(pen, disk, spot, x, y + 20, Math.min(wide, IN_X + IN_W - 8 - x) - 2,
                    on && chosen.spot().startMb() == spot.startMb(), index + "." + i);
            x += wide;
        }
        if (on && this.changing) {
            this.tools(pen, chosen, y + 56, blink);
            return;
        }
        final DiskSpot free = DiskChoices.largestFree(disk);
        final Text line = on ? this.comesOf(chosen) : free == null ? NO_FREE.text()
                : HAS_FREE.with(DiskSizes.said(free.sizeMb()));
        final float change = on ? pen.wide(ShellPen.say(CHANGE), ShellPen.SMALL) + 8 : 0;
        pen.text(pen.cut(ShellPen.say(line), IN_W - 16 - change, ShellPen.SMALL), IN_X + 8, y + 56, on ? pen.ink()
                : pen.dim(), ShellPen.SMALL);
        if (on) {
            this.link(pen, "change", CHANGE, IN_X + IN_W - change, y + 56, true, () -> this.changing = true);
        }
    }

    private void part(final AutopilotPen pen, final InstallerFlow.Disk disk, final DiskSpot spot, final float x,
                      final float y, final float w, final boolean chosen, final String id) {
        final AutopilotArt.Colours c = pen.colours();
        final Colours own = PALETTE.get();
        if (chosen) {
            pen.buttonFace(x, y, w, BAR_H, true, false, false);
            pen.bold(pen.cutBold(this.flow.systemName(), w - 8, ShellPen.SMALL), x + 6, y + 9, c.mineText(),
                    ShellPen.SMALL);
        } else {
            final int hue = spot.hasSystem() ? own.system() : spot.role() != PartitionRole.DATA ? own.startUp()
                    : spot.label().isEmpty() ? own.files() : own.named();
            pen.rect(x, y, w, BAR_H, spot.isFree() ? c.paneLow() : PagePen.mix(hue, c.card(), WASH));
            if (!spot.isFree()) {
                pen.rect(x, y, w, 2, hue);
            }
            if (pen.over(x, y, w, BAR_H)) {
                pen.frame(x, y, w, BAR_H, pen.link(), ShellPen.THIN);
            }
            pen.text(pen.cut(ShellPen.say(called(spot)), w - 8, ShellPen.SMALL), x + 5, y + 9, spot.isFree() ? pen.dim()
                    : pen.ink(), ShellPen.SMALL);
        }
        pen.hit("part." + id, x, y, w, BAR_H, () -> {
            this.asking = 0;
            this.sizing = null;
            this.send.accept(InstallerActionPayload.of(this.host, this.monitor, InstallerActionPayload.ACTION_PLACE,
                    disk.slot(), spot.startMb()));
        });
    }

    /* What a partitioner does with the part chosen, or the question before it is done, or the size of a new one. */
    private void tools(final AutopilotPen pen, final DiskChoices.Pick pick, final int y, final int blink) {
        final int slot = pick.disk().slot();
        final int number = pick.spot().number();
        float x = IN_X + 8;
        if (this.asking != 0) {
            pen.text(ShellPen.say(ALL_GOES), x, y, pen.ink(), ShellPen.SMALL);
            x = IN_X + IN_W - 8 - pen.wide(ShellPen.say(KEEP), ShellPen.SMALL);
            this.link(pen, "keep", KEEP, x, y, true, () -> this.asking = 0);
            final int action = this.asking;
            final TextKey does = action == InstallerActionPayload.ACTION_DELETE_PARTITION ? DELETE : FORMAT;
            this.link(pen, "yes", does, x - 12 - pen.wide(ShellPen.say(does), ShellPen.SMALL), y, true, () -> {
                this.asking = 0;
                this.send.accept(InstallerActionPayload.of(this.host, this.monitor, action, slot, number));
            });
            return;
        }
        if (this.sizing != null) {
            final float at = x + pen.text(ShellPen.say(SIZE), x, y, pen.dim(), ShellPen.SMALL) + 6;
            pen.frame(at, y - 3, 60, 12, pen.link(), ShellPen.THIN);
            final float wide = pen.text(this.sizing, at + 4, y, pen.ink(), ShellPen.SMALL);
            if (blink / CARET_TICKS % 2 == 0) {
                pen.rect(at + 5 + wide, y - 1, ShellPen.THIN, 8, pen.link());
            }
            pen.text(unit(pick.spot()), at + 65, y, pen.dim(), ShellPen.SMALL);
            this.link(pen, "make", MAKE, at + 84, y, true, this::make);
            this.link(pen, "keep", CLOSE, IN_X + IN_W - 8 - pen.wide(ShellPen.say(CLOSE), ShellPen.SMALL), y, true,
                    () -> this.sizing = null);
            return;
        }
        final boolean free = pick.spot().isFree();
        x = this.link(pen, "delete", DELETE, x, y, !free, () -> this.asking =
                InstallerActionPayload.ACTION_DELETE_PARTITION);
        x = this.link(pen, "format", FORMAT, x, y, !free, () -> this.asking =
                InstallerActionPayload.ACTION_FORMAT_PARTITION);
        x = this.link(pen, "new", NEW, x, y, free && !pick.disk().layout().full(), () -> this.sizing =
                Long.toString(Math.max(1, pick.spot().sizeMb() / scale(pick.spot()) / 2)));
        this.link(pen, "extend", EXTEND, x, y, !free && pick.spot().fileSystem() != null
                && pick.spot().fileSystem().resizes(true, false), () -> this.send.accept(InstallerActionPayload.of(
                        this.host, this.monitor, InstallerActionPayload.ACTION_EXTEND_PARTITION, slot, number)));
        this.link(pen, "close", CLOSE, IN_X + IN_W - 8 - pen.wide(ShellPen.say(CLOSE), ShellPen.SMALL), y, true,
                () -> this.changing = false);
    }

    /* How far it is, in the line's colours, with what it is doing now lit among what it does. */
    private void copy(final AutopilotPen pen, final int ticksDone) {
        this.said(pen, LEAVE_IT.text(), PANE_Y + 34);
        final int through = this.flow.permille(ticksDone);
        pen.text(ShellPen.say(PERCENT.with(through / 10)), IN_X, PANE_Y + 62, pen.ink(), HEADING);
        pen.rect(IN_X, PANE_Y + 80, IN_W, 6, pen.colours().card());
        pen.line(IN_X, PANE_Y + 80, IN_W * through / 1_000.0F, 6);
        pen.frame(IN_X, PANE_Y + 80, IN_W, 6, pen.colours().paneEdge(), ShellPen.THIN);
        final List<InstallerFlow.Step> steps = this.flow.steps();
        final int now = this.flow.stepAt(ticksDone);
        for (int i = 0; i < steps.size(); i++) {
            final int y = PANE_Y + 104 + i * STEP_H;
            if (i < now) {
                pen.glyph(TICK, IN_X + 2, y, pen.colours().done(), 0.9F);
            } else if (i == now) {
                pen.plane(IN_X, y - 1.5F);
            }
            pen.text(ShellPen.say(steps.get(i).label()), IN_X + 16, y, i == now ? pen.ink() : pen.dim(),
                    ShellPen.SMALL);
        }
    }

    private void name(final AutopilotPen pen, final int blink) {
        this.said(pen, CALLED.text(), PANE_Y + 34);
        pen.card(IN_X, PANE_Y + 52, IN_W, 20, false);
        pen.line(IN_X, PANE_Y + 70.67F, IN_W, ShellPen.EDGE);
        this.typing.draw(pen.graphics(), pen.font(), IN_X + 7, PANE_Y + 58, IN_W - 18, ShellPen.WORDS, pen.ink(),
                blink / CARET_TICKS % 2 == 0);
        this.main(pen, "next", NEXT, !this.typing.text().isBlank(), this::named);
    }

    private void said(final AutopilotPen pen, final Text words, final int y) {
        final List<String> lines = AutopilotFiles.lines(pen, ShellPen.say(words), IN_W);
        for (int i = 0; i < lines.size(); i++) {
            pen.text(lines.get(i), IN_X, y + i * LINE, pen.dim(), ShellPen.SMALL);
        }
    }

    /* The button at the right of the foot, in the fade; pale and taking no press while it cannot be. */
    private void main(final AutopilotPen pen, final String id, final TextKey said, final boolean ready,
                      final Runnable pressed) {
        final String label = ShellPen.say(said);
        final float wide = Math.max(62, pen.buttonWide(label));
        final float x = IN_X + IN_W - wide;
        if (ready) {
            pen.button(id, label, x, FOOT_Y, wide, BUTTON_H, true, pressed);
            return;
        }
        pen.rect(x, FOOT_Y, wide, BUTTON_H, pen.colours().line());
        pen.textMid(label, x + wide / 2, FOOT_Y + 5, pen.dim(), ShellPen.SMALL);
    }

    /* The one beside it, which goes back or out. */
    private void other(final AutopilotPen pen, final String id, final TextKey said, final Runnable pressed) {
        final String label = ShellPen.say(said);
        final float wide = Math.max(42, pen.buttonWide(label));
        pen.button(id, label, IN_X + IN_W - 66 - wide, FOOT_Y, wide, BUTTON_H, false, pressed);
    }

    /* A word that does something, grey while it cannot; answers where the next one begins. */
    private float link(final AutopilotPen pen, final String id, final TextKey said, final float x, final float y,
                       final boolean can, final Runnable pressed) {
        final String word = ShellPen.say(said);
        final float wide = pen.wide(word, ShellPen.SMALL);
        pen.text(word, x, y, can ? pen.link() : pen.colours().paneEdge(), ShellPen.SMALL);
        if (can) {
            if (pen.over(x - 2, y - 3, wide + 4, 12)) {
                pen.rect(x, y + 7.33F, wide, ShellPen.THIN, pen.link());
            }
            pen.hit(id, x - 2, y - 3, wide + 4, 12, pressed);
        }
        return x + wide + 14;
    }

    private boolean diskKey(final int key, final boolean enter) {
        if (this.sizing != null) {
            if (enter) {
                this.make();
            } else if (key == GLFW.GLFW_KEY_BACKSPACE && !this.sizing.isEmpty()) {
                this.sizing = this.sizing.substring(0, this.sizing.length() - 1);
            }
            return true;
        }
        final int by = key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_DOWN ? 1
                : key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_UP ? -1 : 0;
        final List<DiskChoices.Pick> picks = DiskChoices.picks(this.flow);
        if (by != 0 && !picks.isEmpty()) {
            final int at = Math.max(0, Math.min(picks.size() - 1, DiskChoices.indexOfChosen(this.flow, picks) + by));
            final DiskChoices.Pick pick = picks.get(at);
            this.asking = 0;
            this.first = Math.max(pick.diskIndex() - DISKS_SHOWN + 1, Math.min(this.first, pick.diskIndex()));
            this.send.accept(InstallerActionPayload.of(this.host, this.monitor, InstallerActionPayload.ACTION_PLACE,
                    pick.disk().slot(), pick.spot().startMb()));
            return true;
        }
        if (enter && this.asking == 0 && this.flow.canContinue() && this.flow.plan().ok()) {
            this.act(InstallerActionPayload.ACTION_NEXT, 0);
        }
        return enter;
    }

    /* The partition just made becomes the one chosen, and not what is put before it to start the machine from. */
    private void chooseMade() {
        if (this.madeOn < 0) {
            return;
        }
        for (final DiskChoices.Pick pick : DiskChoices.picks(this.flow)) {
            final DiskSpot spot = pick.spot();
            if (pick.disk().slot() == this.madeOn && !spot.isFree() && spot.role() != PartitionRole.EFI
                    && spot.startMb() >= this.madeAt) {
                this.madeOn = InstallerFlow.NO_DISK;
                this.send.accept(InstallerActionPayload.of(this.host, this.monitor, InstallerActionPayload.ACTION_PLACE,
                        pick.disk().slot(), spot.startMb()));
                return;
            }
        }
    }

    /* Makes the partition of the size typed in the free space chosen. */
    private void make() {
        final List<DiskChoices.Pick> picks = DiskChoices.picks(this.flow);
        final String typed = this.sizing;
        this.sizing = null;
        if (typed == null || typed.isEmpty() || picks.isEmpty()) {
            return;
        }
        final DiskChoices.Pick pick = picks.get(DiskChoices.indexOfChosen(this.flow, picks));
        final long mb = Math.min(pick.spot().sizeMb(), Long.parseLong(typed) * scale(pick.spot()));
        if (mb > 0 && pick.spot().isFree()) {
            this.madeOn = pick.disk().slot();
            this.madeAt = pick.spot().startMb();
            this.send.accept(InstallerActionPayload.newPartition(this.host, this.monitor, pick.disk().slot(),
                    pick.spot().startMb(), mb));
        }
    }

    private void named() {
        if (!this.typing.text().isBlank()) {
            this.send.accept(InstallerActionPayload.named(this.host, this.monitor, this.typing.text()));
            this.act(InstallerActionPayload.ACTION_NEXT, 0);
        }
    }

    private void act(final int action, final int value) {
        this.send.accept(InstallerActionPayload.of(this.host, this.monitor, action, value));
    }

    /* What Install does with the part chosen, or why the system cannot go there. */
    private Text comesOf(final DiskChoices.Pick chosen) {
        final InstallPlan.Plan plan = this.flow.plan();
        if (!plan.ok() || plan.system() == null) {
            return InstallPlan.reason(plan.problem() == null ? InstallPlan.Problem.NO_ROOM : plan.problem(),
                    this.flow.systemName());
        }
        final String room = DiskSizes.said(plan.system().sizeMb());
        if (plan.wholeDisk()) {
            return WHOLE.with(room);
        }
        if (!plan.made().contains(plan.systemPartition())) {
            return WITH_FILES.text();
        }
        if (!chosen.spot().isFree()) {
            return FORMATTED.text();
        }
        for (final DiskSpot spot : this.flow.spotsOn(chosen.disk())) {
            if (spot.hasSystem()) {
                return BESIDE.with(room, spot.holds());
            }
        }
        return FOR_FRAMES.with(room);
    }

    /* What a part of a disk is called: by the system on it, its label, or what it is for. */
    private static Text called(final DiskSpot spot) {
        return spot.isFree() ? FREE.text() : spot.hasSystem() ? Text.literal(spot.holds())
                : !spot.label().isEmpty() ? Text.literal(spot.label())
                : spot.role() != PartitionRole.DATA ? START_UP.text() : FILES.text();
    }

    private static String kind(final InstallerFlow.Disk disk) {
        return disk.speed() >= StorageTier.NVME.speedMultiplier() ? "NVMe"
                : disk.speed() > StorageTier.HDD.speedMultiplier() ? "SSD" : "HDD";
    }

    /* How many megabytes one of what is typed is: a gigabyte, but in a free space of less than a few. */
    private static long scale(final DiskSpot free) {
        return free.sizeMb() >= 4 * MB_PER_GB ? MB_PER_GB : 1;
    }

    private static String unit(final DiskSpot free) {
        return scale(free) == 1 ? "MB" : "GB";
    }

    /**
     * What is on a disk by its colour.
     *
     * @param haze    over the wallpaper
     * @param system  another system
     * @param named   files under a name of their own
     * @param files   any other files
     * @param startUp what a machine starts from
     */
    private record Colours(int haze, int system, int named, int files, int startUp) {
    }
}
