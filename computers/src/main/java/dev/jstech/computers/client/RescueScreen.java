/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.gui.layout.RescueLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.firmware.RescuePayloads;
import dev.jstech.computers.os.rescue.RescueStick;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Rescue Stick on the monitor (computers/docs/design/storage-devices.md): its boot menu, counting down to its first
 * choice, and once started its tools, a dialog of what needs doing beside what it found on the machine's disks, with
 * the answer of the last one run under it. Up and down choose, Enter runs, Tab moves between the tools and the disks.
 */
@PaletteHolder
public final class RescueScreen extends AbstractComputerScreen<MonitorSessionMenu> {

    private final IHostAddress host;
    private final IHostAddress monitor;
    private Stage stage = Stage.BOOT;
    private int choice;
    /* The tool picked, by its place in the list. */
    private int tool = RescueStick.Tool.LISTED.indexOf(RescueStick.Tool.MEND_STARTUP);
    private int disk;
    private boolean onDisks;
    private long countFrom = System.currentTimeMillis();
    private long stageFrom = System.currentTimeMillis();

    /* What each machine's session showed last, as the server told it. */
    private static final Map<IHostAddress, RescuePayloads.State> SHOWN = HostMemory.ofAll();
    private static final long COUNT_MS = 10_000L;
    private static final long STARTING_MS = 1_500L;
    private static final long MEMTEST_PASS_MS = 8_000L;
    private static final double MB_A_GB = 1_024.0;
    private static final TextKey[][] CHOICES = {{RescueTexts.START, RescueTexts.START_NOTE},
        {RescueTexts.TO_MEMORY, RescueTexts.TO_MEMORY_NOTE}, {RescueTexts.SAFE, RescueTexts.SAFE_NOTE},
        {RescueTexts.MEMTEST, RescueTexts.MEMTEST_NOTE}, {RescueTexts.FIRST_DISK, RescueTexts.FIRST_DISK_NOTE},
        {RescueTexts.TURN_OFF, null}};
    /* The lifebuoy, a ring of red and white quarters: 1 white, 2 red, as its rows read. */
    private static final String[] BUOY = {
        "....1111....", "..11222211..", ".1122222211.", ".2221111222.", "1221....1221", "122......221",
        "122......221", "1221....1221", ".2221111222.", ".1122222211.", "..11222211..", "....1111...."};
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "os/rescue",
            new Colours(0xFF0C1B2A, 0xFF1D4250, 0xFF0A1620, 0xFF3A6A88, 0xFF2F7CB0, 0xFFE8EEF6, 0xFF9FB4C8,
                    0xFF4AA8E0, 0xFF18344A, 0xFFE03C28, 0xFFF0F0F0, 0xFF0000A8, 0xFF00A8A8, 0xFFC0C0C0, 0xFF000000,
                    0xFFA80000, 0xFF54FCFC, 0xFFFFFFFF, 0xFF54FC54, 0xFFFCFC54, 0xFFFC5454, 0xFF545454));

    private enum Stage {
        BOOT,
        MEMTEST,
        STARTING,
        TOOLS
    }

    public RescueScreen(final MonitorSessionMenu session, final Inventory inventory, final Component title) {
        super(session, inventory, title);
        this.imageWidth = RescueLayout.WIDTH;
        this.imageHeight = RescueLayout.HEIGHT;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
        this.host = session.hostAddress();
        this.monitor = session.screenAddress();
        final RescuePayloads.State shown = SHOWN.get(host);
        // A session already started, come back to, is at its tools rather than its menu.
        if (shown != null && !shown.said().isEmpty()) {
            this.stage = Stage.TOOLS;
        }
        share(this.host, MonitorSessionMenu.Phase.RESCUE, this::shares);
    }

    /** How a machine's session stands, as the server said it. */
    public static void accept(final RescuePayloads.State state) {
        SHOWN.put(state.host(), state);
    }

    /** The stage on the glass, for client tests: {@code boot}, {@code memtest}, {@code starting} or {@code tools}. */
    public String stageShown() {
        return stage.name().toLowerCase(Locale.ROOT);
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final Era era = screenEra();
        MonitorFrame.renderBody(g, leftPos, topPos, RescueLayout.WIDTH, RescueLayout.HEIGHT, era, font,
                screenAddress());
        final Colours c = PALETTE.get();
        final RescuePayloads.State state = SHOWN.get(host);
        advance();
        switch (stage) {
            case BOOT -> drawBoot(g, c, state);
            case MEMTEST -> drawMemtest(g, c, state);
            case STARTING -> drawStarting(g, c);
            case TOOLS -> drawTools(g, c, state);
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scan, final int mods) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        touched();
        switch (stage) {
            case BOOT -> bootKey(key);
            case MEMTEST -> {
                stage = Stage.BOOT;
                countFrom = 0L;
            }
            case TOOLS -> toolKey(key);
            default -> {
            }
        }
        return true;
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        touched();
        final int x = (int) mouseX - leftPos;
        final int y = (int) mouseY - topPos;
        if (stage == Stage.BOOT && x >= RescueLayout.MENU_X && x < RescueLayout.MENU_X + RescueLayout.MENU_W) {
            for (int i = 0; i < RescueLayout.MENU_ROWS; i++) {
                if (y >= RescueLayout.menuRowY(i) && y < RescueLayout.menuRowY(i) + RescueLayout.MENU_ROW) {
                    choice = i;
                    choose();
                    return true;
                }
            }
        }
        if (stage == Stage.TOOLS) {
            for (int i = 0; i < RescueLayout.TOOLS; i++) {
                if (x >= RescueLayout.DIALOG_X && x < RescueLayout.DIALOG_X + RescueLayout.DIALOG_W
                        && y >= RescueLayout.toolY(i) && y < RescueLayout.toolY(i) + RescueLayout.TOOL_ROW) {
                    tool = i;
                    onDisks = false;
                    return true;
                }
            }
            if (y >= RescueLayout.BUTTON_Y && y < RescueLayout.BUTTON_Y + RescueLayout.BUTTON_H) {
                if (x >= RescueLayout.OK_X && x < RescueLayout.OK_X + RescueLayout.BUTTON_W) {
                    runTool();
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    @Nullable
    protected Era screenEra() {
        return getMenu().hardwareEra();
    }

    /* The boot menu's count running out starts the first choice; the start's moment ends at the tools. */
    private void advance() {
        final long now = System.currentTimeMillis();
        if (stage == Stage.BOOT && countFrom > 0L && now - countFrom >= COUNT_MS) {
            choice = 0;
            choose();
            touched();
        } else if (stage == Stage.STARTING && now - stageFrom >= STARTING_MS) {
            stage = Stage.TOOLS;
            touched();
        }
    }

    /* The stage it is at and what is chosen on it, the same for everybody at the machine. */
    private void shares(final SharedFields fields) {
        fields.one("stage", () -> stage, to -> {
            stage = to == null ? Stage.BOOT : to;
            stageFrom = System.currentTimeMillis();
        }, Stage.values())
                .on("counting", () -> countFrom > 0L, to -> countFrom = to ? System.currentTimeMillis() : 0L)
                .number("choice", () -> choice, to -> choice = Math.clamp(to, 0, RescueLayout.MENU_ROWS - 1))
                .number("tool", () -> tool, to -> tool = Math.clamp(to, 0, RescueLayout.TOOLS - 1))
                .number("disk", () -> disk, to -> disk = Math.max(0, to))
                .on("on_disks", () -> onDisks, to -> onDisks = to);
    }

    private void bootKey(final int key) {
        countFrom = 0L;
        if (key == GLFW.GLFW_KEY_UP) {
            choice = (choice + RescueLayout.MENU_ROWS - 1) % RescueLayout.MENU_ROWS;
        } else if (key == GLFW.GLFW_KEY_DOWN) {
            choice = (choice + 1) % RescueLayout.MENU_ROWS;
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            choose();
        }
    }

    /* What the boot menu's choice does: start the tools (from the stick or from memory), test memory, or leave. */
    private void choose() {
        countFrom = 0L;
        switch (choice) {
            case 0, 2 -> starting(RescuePayloads.START);
            case 1 -> starting(RescuePayloads.START_IN_MEMORY);
            case 3 -> {
                stage = Stage.MEMTEST;
                stageFrom = System.currentTimeMillis();
            }
            case 4 -> act(RescuePayloads.FIRST_DISK);
            default -> act(RescuePayloads.TURN_OFF);
        }
    }

    private void starting(final int action) {
        act(action);
        stage = Stage.STARTING;
        stageFrom = System.currentTimeMillis();
    }

    private void toolKey(final int key) {
        final RescuePayloads.State state = SHOWN.get(host);
        final int disks = state == null ? 0 : state.found().size();
        switch (key) {
            case GLFW.GLFW_KEY_TAB -> onDisks = !onDisks && disks > 0;
            case GLFW.GLFW_KEY_UP -> {
                if (onDisks) {
                    disk = (disk + disks - 1) % Math.max(1, disks);
                } else {
                    tool = (tool + RescueLayout.TOOLS - 1) % RescueLayout.TOOLS;
                }
            }
            case GLFW.GLFW_KEY_DOWN -> {
                if (onDisks) {
                    disk = (disk + 1) % Math.max(1, disks);
                } else {
                    tool = (tool + 1) % RescueLayout.TOOLS;
                }
            }
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> runTool();
            case GLFW.GLFW_KEY_F10 -> act(RescuePayloads.TURN_OFF);
            default -> {
                if (key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_9) {
                    tool = key - GLFW.GLFW_KEY_1;
                    onDisks = false;
                }
            }
        }
    }

    /* The tool chosen run on the disk chosen; one this version cannot run does nothing. */
    private void runTool() {
        final RescuePayloads.State state = SHOWN.get(host);
        final RescueStick.Tool picked = RescueStick.Tool.LISTED.get(tool);
        if (state == null || state.found().isEmpty() || !picked.runs()) {
            return;
        }
        final RescueStick.Found chosen = state.found().get(Math.min(disk, state.found().size() - 1));
        send(new RescuePayloads.Act(host, monitor, RescuePayloads.RUN_TOOL, picked.id(), chosen.slot()));
    }

    private void act(final int action) {
        send(new RescuePayloads.Act(host, monitor, action, 0, -1));
    }

    private void drawBoot(final GuiGraphics g, final Colours c, @Nullable final RescuePayloads.State state) {
        final int x = leftPos;
        final int y = topPos;
        g.fillGradient(x, y, x + RescueLayout.WIDTH, y + RescueLayout.HEIGHT, c.bootTop(), c.bootBottom());
        drawBuoy(g, c, x + RescueLayout.LOGO_X, y + RescueLayout.LOGO_Y);
        Draw.textScaled(g, font, GameText.resolve(RescueTexts.TITLE), x + RescueLayout.TITLE_X,
                y + RescueLayout.TITLE_Y, c.bootText(), RescueLayout.TITLE_SCALE);
        Draw.textScaled(g, font, GameText.resolve(RescueTexts.VERSION), x + RescueLayout.TITLE_X,
                y + RescueLayout.SUBTITLE_Y, c.bootDim(), 0.75f);
        final int mx = x + RescueLayout.MENU_X;
        final int my = y + RescueLayout.MENU_Y;
        g.fill(mx, my, mx + RescueLayout.MENU_W, my + RescueLayout.MENU_H, c.menu());
        Draw.outline(g, mx, my, RescueLayout.MENU_W, RescueLayout.MENU_H, c.menuEdge());
        for (int i = 0; i < CHOICES.length; i++) {
            final int ry = y + RescueLayout.menuRowY(i);
            if (i == choice) {
                g.fill(mx + 3, ry - 2, mx + RescueLayout.MENU_W - 3, ry + RescueLayout.MENU_ROW - 3, c.picked());
            }
            Draw.text(g, font, GameText.resolve(CHOICES[i][0]), mx + 10, ry, c.bootText());
            if (CHOICES[i][1] != null) {
                final String note = GameText.resolve(CHOICES[i][1]);
                Draw.textScaled(g, font, note, mx + RescueLayout.MENU_W - 10 - (int) (font.width(note) * 0.75f),
                        ry + 1, i == choice ? c.bootText() : c.bootDim(), 0.75f);
            }
        }
        final long left = countFrom == 0L ? -1L : COUNT_MS - (System.currentTimeMillis() - countFrom);
        Draw.textScaled(g, font, GameText.resolve(left < 0L ? RescueTexts.COUNT_STOPPED.text()
                : RescueTexts.COUNT.with((left + 999L) / 1000L)), mx, y + RescueLayout.COUNT_Y, c.bootText(), 0.75f);
        final int by = y + RescueLayout.BAR_Y;
        g.fill(mx, by, mx + RescueLayout.MENU_W, by + RescueLayout.BAR_H, c.track());
        if (left >= 0L) {
            g.fill(mx, by, mx + (int) (RescueLayout.MENU_W * (COUNT_MS - left) / COUNT_MS), by + RescueLayout.BAR_H,
                    c.bar());
        }
        Draw.textScaled(g, font, GameText.resolve(RescueTexts.BOOT_KEYS), mx, y + RescueLayout.KEYS_Y, c.bootDim(),
                0.75f);
        if (state != null) {
            Draw.textScaled(g, font, GameText.resolve(RescueTexts.MACHINE.with(String.format(Locale.ROOT, "%.0f",
                    state.memoryMb() / MB_A_GB), state.found().size())), mx, y + RescueLayout.MACHINE_Y, c.bootDim(),
                    0.75f);
        }
    }

    private void drawMemtest(final GuiGraphics g, final Colours c, @Nullable final RescuePayloads.State state) {
        final int x = leftPos;
        final int y = topPos;
        g.fill(x, y, x + RescueLayout.WIDTH, y + RescueLayout.HEIGHT, c.blue());
        final long ran = System.currentTimeMillis() - stageFrom;
        final int pass = (int) (ran / MEMTEST_PASS_MS) + 1;
        final int percent = (int) (ran % MEMTEST_PASS_MS * 100L / MEMTEST_PASS_MS);
        Draw.text(g, font, GameText.resolve(RescueTexts.MEMTEST_TITLE.with(state == null ? 0 : state.memoryMb())),
                x + 12, y + 12, c.white());
        Draw.text(g, font, GameText.resolve(RescueTexts.MEMTEST_PASS.with(pass, percent)), x + 12, y + 28, c.ok());
        g.fill(x + 12, y + 42, x + RescueLayout.WIDTH - 12, y + 46, c.shade());
        g.fill(x + 12, y + 42, x + 12 + (RescueLayout.WIDTH - 24) * percent / 100, y + 46, c.cyan());
        Draw.text(g, font, GameText.resolve(RescueTexts.MEMTEST_KEY), x + 12, y + 56, c.white());
    }

    private void drawStarting(final GuiGraphics g, final Colours c) {
        g.fill(leftPos, topPos, leftPos + RescueLayout.WIDTH, topPos + RescueLayout.HEIGHT, c.black());
        Draw.text(g, font, GameText.resolve(RescueTexts.STARTING), leftPos + 12, topPos + 12, c.grey());
    }

    private void drawTools(final GuiGraphics g, final Colours c, @Nullable final RescuePayloads.State state) {
        final int x = leftPos;
        final int y = topPos;
        g.fill(x, y, x + RescueLayout.WIDTH, y + RescueLayout.HEIGHT, c.blue());
        g.fill(x, y, x + RescueLayout.WIDTH, y + RescueLayout.TOP_H, c.cyan());
        if (state != null) {
            Draw.textScaled(g, font, GameText.resolve(RescueTexts.RUNNING.with(state.name(), state.inMemory()
                    ? RescueTexts.FROM_MEMORY : RescueTexts.FROM_STICK, String.format(Locale.ROOT, "%.0f",
                    state.memoryMb() / MB_A_GB))), x + 3, y + 1, c.black(), 0.75f);
        }
        drawDialog(g, c, x + RescueLayout.DIALOG_X, y + RescueLayout.DIALOG_Y);
        drawPanel(g, c, state, x + RescueLayout.PANEL_X, y + RescueLayout.PANEL_Y);
        if (state != null && !state.said().isEmpty()) {
            Draw.textScaled(g, font, Texts.clip(font, GameText.resolve(state.said()),
                    (int) ((RescueLayout.WIDTH - 2 * RescueLayout.DIALOG_X) / 0.75f)), x + RescueLayout.DIALOG_X,
                    y + RescueLayout.SAID_Y, c.warn(), 0.75f);
        }
        g.fill(x, y + RescueLayout.KEYBAR_Y, x + RescueLayout.WIDTH, y + RescueLayout.HEIGHT, c.grey());
        Draw.textScaled(g, font, GameText.resolve(RescueTexts.TOOL_KEYS), x + 4, y + RescueLayout.KEYBAR_Y + 2,
                c.black(), 0.75f);
    }

    private void drawDialog(final GuiGraphics g, final Colours c, final int dx, final int dy) {
        g.fill(dx + 4, dy + 4, dx + RescueLayout.DIALOG_W + 4, dy + RescueLayout.DIALOG_H + 4, c.black());
        g.fill(dx, dy, dx + RescueLayout.DIALOG_W, dy + RescueLayout.DIALOG_H, c.grey());
        Draw.outline(g, dx + 2, dy + 2, RescueLayout.DIALOG_W - 4, RescueLayout.DIALOG_H - 4, c.white());
        final String title = GameText.resolve(RescueTexts.TOOLS_TITLE);
        final int tw = font.width(title);
        g.fill(dx + (RescueLayout.DIALOG_W - tw) / 2 - 3, dy, dx + (RescueLayout.DIALOG_W + tw) / 2 + 3, dy + 6,
                c.grey());
        Draw.text(g, font, title, dx + (RescueLayout.DIALOG_W - tw) / 2, dy - 1, c.black());
        Draw.text(g, font, GameText.resolve(RescueTexts.QUESTION), dx + 8, topPos + RescueLayout.QUESTION_Y,
                c.black());
        for (int i = 0; i < RescueLayout.TOOLS; i++) {
            final int ty = topPos + RescueLayout.toolY(i);
            final boolean picked = i == tool && !onDisks;
            final boolean runs = RescueStick.Tool.LISTED.get(i).runs();
            if (i == tool) {
                g.fill(dx + 4, ty - 2, dx + RescueLayout.DIALOG_W - 4, ty + RescueLayout.TOOL_ROW - 3,
                        picked ? c.blue() : c.shade());
            }
            Draw.text(g, font, String.valueOf(i + 1), dx + 8, ty, i == tool ? c.warn() : c.red());
            Draw.text(g, font, Texts.clip(font, GameText.resolve(RescueTexts.TOOL_NAMES[i]),
                    RescueLayout.DIALOG_W - 30),
                    dx + 20, ty, i == tool ? c.white() : runs ? c.black() : c.shade());
        }
        final int by = topPos + RescueLayout.BUTTON_Y;
        final int okX = leftPos + RescueLayout.OK_X;
        g.fill(okX, by, okX + RescueLayout.BUTTON_W, by + RescueLayout.BUTTON_H, c.blue());
        final String ok = "<  " + GameText.resolve(RescueTexts.OK) + "  >";
        Draw.text(g, font, ok, okX + (RescueLayout.BUTTON_W - font.width(ok)) / 2, by + 1, c.white());
        final String cancel = "<" + GameText.resolve(RescueTexts.CANCEL) + ">";
        Draw.text(g, font, cancel, leftPos + RescueLayout.CANCEL_X + (RescueLayout.BUTTON_W - font.width(cancel)) / 2,
                by + 1, c.black());
    }

    private void drawPanel(final GuiGraphics g, final Colours c, @Nullable final RescuePayloads.State state,
                           final int px, final int py) {
        Draw.outline(g, px, py, RescueLayout.PANEL_W, RescueLayout.PANEL_H, c.brightCyan());
        final String title = GameText.resolve(RescueTexts.FOUND);
        g.fill(px + 6, py, px + 10 + font.width(title), py + 1, c.blue());
        Draw.text(g, font, title, px + 8, py - 4, c.warn());
        int ry = py + 8;
        final int room = (int) ((RescueLayout.PANEL_W - 10) / 0.75f);
        final List<RescueStick.Found> found = state == null ? List.of() : state.found();
        if (found.isEmpty()) {
            Draw.textScaled(g, font, GameText.resolve(RescueTexts.NO_DISKS), px + 5, ry, c.white(), 0.75f);
        }
        for (int d = 0; d < found.size(); d++) {
            final RescueStick.Found disk = found.get(d);
            if (d == this.disk && onDisks) {
                g.fill(px + 2, ry - 1, px + RescueLayout.PANEL_W - 2, ry + RescueLayout.PANEL_ROW - 2, c.cyan());
            }
            line(g, Texts.clip(font, disk.device() + "   " + size(disk.sizeMb()), room), px + 5, ry,
                    d == this.disk && onDisks ? c.black() : d == this.disk ? c.warn() : c.white());
            ry += RescueLayout.PANEL_ROW;
            for (final RescueStick.Part part : disk.parts()) {
                if (ry > py + RescueLayout.PANEL_H - 40) {
                    break;
                }
                line(g, Texts.clip(font, part.name() + "  " + part.type() + "  " + size(part.sizeMb()) + "  "
                        + GameText.resolve(part.clean() ? RescueTexts.CLEAN : RescueTexts.UNCLEAN), room), px + 11, ry,
                        part.clean() ? c.ok() : c.warn());
                ry += RescueLayout.PANEL_ROW;
            }
            if (disk.startupMissing()) {
                line(g, GameText.resolve(RescueTexts.STARTUP_MISSING), px + 11, ry, c.brightRed());
                ry += RescueLayout.PANEL_ROW;
            }
            ry += 3;
        }
        final String about = GameText.resolve(RescueTexts.TOOL_NAMES[tool]) + ": "
                + GameText.resolve(RescueTexts.TOOL_ABOUT[tool]);
        final List<FormattedCharSequence> lines = font.split(Component.literal(about), room);
        int ay = py + RescueLayout.PANEL_H - 6 - Math.min(4, lines.size()) * RescueLayout.PANEL_ROW;
        for (int i = 0; i < lines.size() && i < 4; i++) {
            g.pose().pushPose();
            g.pose().translate(px + 5, ay, 0);
            g.pose().scale(0.75f, 0.75f, 1f);
            Draw.text(g, font, lines.get(i), 0, 0, c.white());
            g.pose().popPose();
            ay += RescueLayout.PANEL_ROW;
        }
    }

    private void line(final GuiGraphics g, final String text, final int x, final int y, final int colour) {
        Draw.textScaled(g, font, text, x, y, colour, 0.75f);
    }

    /* A size as the panel writes it: megabytes under a gigabyte, else gigabytes. */
    private static String size(final long mb) {
        return mb < 1_024L ? mb + " MB" : String.format(Locale.ROOT, "%.0f GB", mb / MB_A_GB);
    }

    private void drawBuoy(final GuiGraphics g, final Colours c, final int x, final int y) {
        final int px = RescueLayout.LOGO_SIZE / BUOY.length;
        for (int row = 0; row < BUOY.length; row++) {
            for (int col = 0; col < BUOY[row].length(); col++) {
                final char ch = BUOY[row].charAt(col);
                if (ch != '.') {
                    g.fill(x + col * px, y + row * px, x + (col + 1) * px, y + (row + 1) * px,
                            ch == '1' ? c.buoyWhite() : c.buoyRed());
                }
            }
        }
    }

    /**
     * The stick's colours: its boot menu's ground, top to bottom, the menu and its edge, the choice picked, its words
     * and its dim words, the count's bar and its track, the lifebuoy's red and white; then the tools' text-mode
     * colours: blue, cyan, grey, black, red, bright cyan, white, green, yellow, bright red and a shadow's dark grey.
     */
    private record Colours(int bootTop, int bootBottom, int menu, int menuEdge, int picked, int bootText, int bootDim,
                           int bar, int track, int buoyRed, int buoyWhite, int blue, int cyan, int grey, int black,
                           int red, int brightCyan, int white, int ok, int warn, int brightRed, int shade) {
    }
}
