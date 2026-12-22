/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.RdcLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * Remote Desktop Connection, the Frames' way to another computer's desktop over RDP
 * (computers/docs/design/programs.md): the computer by the name its owner gave it, its full name or its address, picked
 * from the network's computers with the last connected to first; who connects; Connect, and a dialog with the reason
 * when the far computer turns the connection away. Show Options puts its tabs where the band was: General is the same
 * page, Display whether the session comes in a window, Local Resources what of this computer the session reaches with
 * what the line gives under it, Experience that alone.
 */
@TextHolder
@PaletteHolder
public final class RdcApp implements IDesktopApp {

    private final IHostAddress host;
    private final Panel root = new Panel();
    private final TextField computer = new TextField(RemotePayload.MOST_TEXT);
    private final Button options;
    private final Button connect;
    private final Button help;
    private final Checkbox inWindow;
    private final Checkbox clipboardBox;
    private final Checkbox drivesBox;
    private final Checkbox printersBox;
    private final Checkbox soundBox;
    private OsSkin skin = OsSkin.fallback();
    private boolean showingOptions;
    private Tab tab = Tab.LOCAL_RESOURCES;
    private boolean windowed;
    private boolean clipboard = true;
    private boolean drives = true;
    private String refusal = "";
    private String refusedTarget = "";
    private boolean dialogUp;
    private int left;
    private int top;
    /* How wide the window is drawn this frame, which a small screen makes narrower than its layout. */
    private int wide = RdcLayout.WIDTH;
    private int dialogLeft;
    private int dialogTop;

    static final TextKey TITLE = TextKey.of("jsc.rdc.title", "Remote Desktop Connection");
    static final TextKey BAND = TextKey.of("jsc.rdc.band", "Remote Desktop");
    static final TextKey BAND_SUB = TextKey.of("jsc.rdc.band_sub", "Connection");
    static final TextKey COMPUTER = TextKey.of("jsc.rdc.computer", "Computer:");
    static final TextKey USER = TextKey.of("jsc.rdc.user", "User name:");
    static final TextKey RECENT = TextKey.of("jsc.rdc.recent", "%s  %s  · recent");
    static final TextKey FEDERATED = TextKey.of("jsc.rdc.federated", "%s  · federated");
    static final TextKey ON_NETWORK = TextKey.of("jsc.rdc.on_network", "%s  %s");
    static final TextKey NOTE = TextKey.of("jsc.rdc.note",
            "Type the given name, the computer name, the full name or the address. A computer on a federated"
                    + " network is reached through its gateway on port 3389.");
    static final TextKey SHOW_OPTIONS = TextKey.of("jsc.rdc.show_options", "Show Options");
    static final TextKey HIDE_OPTIONS = TextKey.of("jsc.rdc.hide_options", "Hide Options");
    static final TextKey CONNECT = TextKey.of("jsc.rdc.connect", "Connect");
    static final TextKey HELP = TextKey.of("jsc.rdc.help", "Help");
    static final TextKey TAB_GENERAL = TextKey.of("jsc.rdc.tab.general", "General");
    static final TextKey TAB_DISPLAY = TextKey.of("jsc.rdc.tab.display", "Display");
    static final TextKey TAB_RESOURCES = TextKey.of("jsc.rdc.tab.resources", "Local Resources");
    static final TextKey TAB_EXPERIENCE = TextKey.of("jsc.rdc.tab.experience", "Experience");
    static final TextKey TAB_ADVANCED = TextKey.of("jsc.rdc.tab.advanced", "Advanced");
    static final TextKey DISPLAY = TextKey.of("jsc.rdc.display", "Display configuration");
    static final TextKey IN_WINDOW = TextKey.of("jsc.rdc.in_window",
            "Show the remote desktop in a window, not over the whole screen");
    static final TextKey RESOURCES = TextKey.of("jsc.rdc.resources", "Local devices and resources");
    static final TextKey CLIPBOARD = TextKey.of("jsc.rdc.clipboard", "Clipboard: copy here, paste there, both ways");
    static final TextKey DRIVES = TextKey.of("jsc.rdc.drives", "Drives: Disk C, seen there as \"C on %s\"");
    static final TextKey PRINTERS = TextKey.of("jsc.rdc.printers", "Printers");
    static final TextKey SOUND = TextKey.of("jsc.rdc.sound", "Sound: play it on this computer");
    static final TextKey EXPERIENCE = TextKey.of("jsc.rdc.experience", "Experience: the connection");
    static final TextKey SPEED = TextKey.of("jsc.rdc.speed", "Speed:");
    static final TextKey DETECT = TextKey.of("jsc.rdc.detect", "Detect it from the cable (recommended)");
    static final TextKey SPEED_BEST = TextKey.of("jsc.rdc.speed_best", "Fibre or HBW, same network");
    static final TextKey SPEED_GOOD = TextKey.of("jsc.rdc.speed_good", "Ethernet, same network");
    static final TextKey SPEED_FAIR = TextKey.of("jsc.rdc.speed_fair", "Federated, through the WAN");
    static final TextKey SPEED_POOR = TextKey.of("jsc.rdc.speed_poor", "A telephone line, or many networks away");
    static final TextKey PICTURE_BEST = TextKey.of("jsc.rdc.picture_best", "full picture, 60 frames a second");
    static final TextKey PICTURE_GOOD = TextKey.of("jsc.rdc.picture_good", "full picture, 30 frames a second");
    static final TextKey PICTURE_FAIR = TextKey.of("jsc.rdc.picture_fair", "fewer colours, 15 frames a second");
    static final TextKey PICTURE_POOR = TextKey.of("jsc.rdc.picture_poor", "grey picture, 2 frames a second");
    static final TextKey HOST_COST = TextKey.of("jsc.rdc.host_cost", "A session takes about 4% of a core on the host.");
    static final TextKey NOW = TextKey.of("jsc.rdc.now", "Now to %s: %s, %s ms; about 4%% of a core on the host.");
    static final TextKey CANT_REACH = TextKey.of("jsc.rdc.cant_reach", "Remote Desktop can't reach %s");
    static final TextKey OK = TextKey.of("jsc.rdc.ok", "OK");

    private static final TextKey[] SPEEDS = {SPEED_BEST, SPEED_GOOD, SPEED_FAIR, SPEED_POOR};
    private static final TextKey[] PICTURES = {PICTURE_BEST, PICTURE_GOOD, PICTURE_FAIR, PICTURE_POOR};
    private static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "remote_desktop_connection");
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/rdc",
            new Colours(0xFF1F4F8F, 0xFF9CC6F0, 0xFFFFFFFF, 0xFFCFE2F7, 0xFFFFFFFF, 0xFFCCE8FF, 0xFF7A7A7A,
                    0xFFC42B1C, 0xFF2E9E44, 0xFFC27C0E, 0x80000000));

    public RdcApp(final IHostAddress host) {
        this.host = host;
        root.add(computer);
        this.options = root.add(new Button(() -> GameText.resolve(showingOptions ? HIDE_OPTIONS : SHOW_OPTIONS),
                () -> showingOptions = !showingOptions));
        this.connect = root.add(new Button(() -> GameText.resolve(CONNECT), this::connectNow).setPrimary(true));
        this.help = root.add(new Button(() -> GameText.resolve(HELP),
                () -> ActiveDesktop.openProgramById("help_viewer")));
        this.inWindow = root.add(new Checkbox(() -> GameText.resolve(IN_WINDOW), () -> windowed,
                () -> windowed = !windowed)).setBoxSize(RdcLayout.CHECK_H);
        this.clipboardBox = root.add(new Checkbox(() -> GameText.resolve(CLIPBOARD), () -> clipboard,
                () -> clipboard = !clipboard)).setBoxSize(RdcLayout.CHECK_H);
        this.drivesBox = root.add(new Checkbox(() -> GameText.resolve(DRIVES.with(RemoteBar.selfName(host))),
                () -> drives, () -> drives = !drives)).setBoxSize(RdcLayout.CHECK_H);
        this.printersBox = root.add(new Checkbox(() -> GameText.resolve(PRINTERS), () -> false, () -> {
        })).setBoxSize(RdcLayout.CHECK_H);
        this.soundBox = root.add(new Checkbox(() -> GameText.resolve(SOUND), () -> true, () -> {
        })).setBoxSize(RdcLayout.CHECK_H);
        // This computer's printer used there, and its sound played here, are not had yet: shown as the dialog has them.
        printersBox.setEnabled(false);
        soundBox.setEnabled(false);
        PacketDistributor.sendToServer(new RemotePayload.TargetsAsk(host));
    }

    /** Whether the session it starts shows the far desktop in a window of this one, for the client tests. */
    public void showInWindow(final boolean value) {
        this.windowed = value;
    }

    /** Whether the session it starts shares this computer's disk with the far one, for the client tests. */
    public void shareDrives(final boolean value) {
        this.drives = value;
    }

    /** Types {@code target} into the computer's field and connects, for the client tests. */
    public void connectTo(final String target) {
        computer.set(target);
        connectNow();
    }

    /** Opens Show Options on a tab, for the client tests: 0 General, 1 Display, 2 Local Resources, 3 Experience. */
    public void showOptions(final int on) {
        showingOptions = true;
        tab = Tab.STRIP.get(Math.clamp(on, 0, Tab.ADVANCED.place - 1));
    }

    /** Why the last connection did not start, as the window says it; empty when none was turned away. */
    public String refusal() {
        return refusal;
    }

    /** Whether the dialog saying why a connection did not start is up, for the client tests. */
    public boolean refusalDialogUp() {
        return dialogUp;
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public ResourceLocation iconId() {
        return PROGRAM;
    }

    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(RdcLayout.WIDTH);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(RdcLayout.HEIGHT);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.left = x;
        this.top = y;
        this.wide = width;
        final Text refused = RemoteBar.takeRefusal(host);
        if (refused != null) {
            refusal = GameText.resolve(refused);
            refusedTarget = computer.edit().strip();
            dialogUp = true;
        }
        final Colours c = PALETTE.get();
        skin.panel(g, x, y, width, height);
        final boolean general = !showingOptions || tab == Tab.GENERAL;
        if (showingOptions) {
            drawTabs(g, font, x, y);
        } else {
            drawBand(g, font, c, x, y);
        }
        computer.setVisible(general);
        inWindow.setVisible(showingOptions && tab == Tab.DISPLAY);
        final boolean resources = showingOptions && tab == Tab.LOCAL_RESOURCES;
        clipboardBox.setVisible(resources);
        drivesBox.setVisible(resources);
        printersBox.setVisible(resources);
        soundBox.setVisible(resources);
        if (general) {
            drawGeneral(g, font, c, x, y);
        } else if (tab == Tab.DISPLAY) {
            section(g, font, GameText.resolve(DISPLAY), x + RdcLayout.LABEL_X, y + RdcLayout.PAGE_Y);
            inWindow.setBounds(x + RdcLayout.LABEL_X, y + RdcLayout.PAGE_Y + RdcLayout.SECTION_H,
                    RdcLayout.WIDTH - 2 * RdcLayout.PAD, RdcLayout.CHECK_H);
        } else if (resources) {
            section(g, font, GameText.resolve(RESOURCES), x + RdcLayout.LABEL_X, y + RdcLayout.PAGE_Y);
            final Checkbox[] boxes = {clipboardBox, drivesBox, printersBox, soundBox};
            for (int n = 0; n < boxes.length; n++) {
                boxes[n].setBounds(x + RdcLayout.LABEL_X, y + RdcLayout.PAGE_Y + RdcLayout.SECTION_H
                        + n * RdcLayout.CHECK_ROW, RdcLayout.WIDTH - 2 * RdcLayout.PAD, RdcLayout.CHECK_H);
            }
            drawExperience(g, font, c, x, y + RdcLayout.RESOURCES_EXPERIENCE_Y);
        } else {
            drawExperience(g, font, c, x, y + RdcLayout.PAGE_Y);
        }
        final int foot = y + RdcLayout.buttonY(height);
        options.setBounds(x + RdcLayout.PAD, foot, RdcLayout.OPTIONS_W, RdcLayout.BUTTON_H);
        connect.setBounds(x + RdcLayout.buttonX(1), foot, RdcLayout.BUTTON_W, RdcLayout.BUTTON_H);
        help.setBounds(x + RdcLayout.buttonX(0), foot, RdcLayout.BUTTON_W, RdcLayout.BUTTON_H);
        connect.setEnabled(!computer.edit().isBlank());
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
    }

    /** While it says why a connection did not start, the dialog is all that answers. */
    @Override
    public boolean modalActive() {
        return dialogUp;
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mouseX, final int mouseY) {
        if (!dialogUp) {
            return;
        }
        final Colours c = PALETTE.get();
        g.fill(x, y, x + width, y + height, c.dim());
        final int dx = x + (width - RdcLayout.DIALOG_W) / 2;
        final int dy = y + (height - RdcLayout.DIALOG_H) / 2;
        dialogLeft = dx;
        dialogTop = dy;
        skin.panel(g, dx, dy, RdcLayout.DIALOG_W, RdcLayout.DIALOG_H);
        Draw.outline(g, dx, dy, RdcLayout.DIALOG_W, RdcLayout.DIALOG_H, c.frame());
        final int mx = dx + RdcLayout.MARK_X;
        final int my = dy + RdcLayout.MARK_Y;
        g.fill(mx, my, mx + RdcLayout.MARK, my + RdcLayout.MARK, c.refused());
        Draw.text(g, font, "!", mx + (RdcLayout.MARK - font.width("!")) / 2, my + 3, c.bandInk());
        final int room = RdcLayout.DIALOG_W - RdcLayout.DIALOG_TEXT_X - RdcLayout.PAD;
        Draw.text(g, font, Texts.clip(font, GameText.resolve(CANT_REACH.with(refusedTarget)), room),
                dx + RdcLayout.DIALOG_TEXT_X, dy + RdcLayout.HEAD_Y, skin.text());
        final List<FormattedCharSequence> body = font.split(Component.literal(refusal), room);
        for (int line = 0; line < body.size() && line < RdcLayout.BODY_LINES; line++) {
            Draw.text(g, font, body.get(line), dx + RdcLayout.DIALOG_TEXT_X,
                    dy + RdcLayout.BODY_Y + line * RdcLayout.BODY_LINE, skin.dim());
        }
        final int ox = dx + RdcLayout.OK_X;
        final int oy = dy + RdcLayout.OK_Y;
        g.fill(ox, oy, ox + RdcLayout.BUTTON_W, oy + RdcLayout.BUTTON_H, c.selected());
        Draw.outline(g, ox, oy, RdcLayout.BUTTON_W, RdcLayout.BUTTON_H, c.band());
        final String ok = GameText.resolve(OK);
        Draw.text(g, font, ok, ox + (RdcLayout.BUTTON_W - font.width(ok)) / 2, oy + 3, skin.text());
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (dialogUp) {
            final int ox = dialogLeft + RdcLayout.OK_X;
            final int oy = dialogTop + RdcLayout.OK_Y;
            if (mouseX >= ox && mouseX < ox + RdcLayout.BUTTON_W && mouseY >= oy
                    && mouseY < oy + RdcLayout.BUTTON_H) {
                dialogUp = false;
            }
            return;
        }
        if (root.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        if (showingOptions && mouseY >= top + RdcLayout.TABS_Y && mouseY < top + RdcLayout.TABS_Y + RdcLayout.TAB_H) {
            for (final Tab each : Tab.STRIP) {
                final int tx = left + RdcLayout.tabX(each.place);
                // Advanced is shown as the dialog has it, with nothing behind it yet.
                if (each != Tab.ADVANCED && mouseX >= tx && mouseX < tx + RdcLayout.tabW(each.place)) {
                    tab = each;
                    return;
                }
            }
            return;
        }
        if (showingOptions && tab != Tab.GENERAL) {
            return;
        }
        final List<RemotePayload.Target> targets = RemoteBar.targetsOf(host);
        final int row = (int) ((mouseY - top - RdcLayout.LIST_Y - 1) / RdcLayout.ROW);
        if (mouseX >= left + RdcLayout.FIELD_X && mouseY >= top + RdcLayout.LIST_Y && row >= 0
                && row < Math.min(RdcLayout.ROWS, targets.size())) {
            computer.set(targets.get(row).name());
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(root);
    }

    @Override
    public boolean charTyped(final char c) {
        return root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        // Enter or Escape is the dialog's OK, as in any message box.
        if (dialogUp) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_ESCAPE) {
                dialogUp = false;
            }
            return true;
        }
        return root.keyPressed(key, scanCode, modifiers);
    }

    /* The blue band with the program's name, over the page when the options are hidden. */
    private void drawBand(final GuiGraphics g, final Font font, final Colours c, final int x, final int y) {
        g.fill(x, y, x + RdcLayout.WIDTH, y + RdcLayout.BAND_H, c.band());
        g.fill(x + RdcLayout.ICON_X, y + RdcLayout.ICON_Y, x + RdcLayout.ICON_X + RdcLayout.ICON,
                y + RdcLayout.ICON_Y + RdcLayout.ICON, c.icon());
        g.fill(x + RdcLayout.ICON_X + 3, y + RdcLayout.ICON_Y + 3, x + RdcLayout.ICON_X + RdcLayout.ICON - 3,
                y + RdcLayout.ICON_Y + RdcLayout.ICON - 5, c.band());
        Draw.text(g, font, GameText.resolve(BAND), x + RdcLayout.TITLE_X, y + RdcLayout.ICON_Y - 2, c.bandInk());
        Draw.text(g, font, GameText.resolve(BAND_SUB), x + RdcLayout.TITLE_X, y + RdcLayout.ICON_Y + 8, c.bandDim());
    }

    /* Show Options' tabs, the open one joined to the page, Advanced greyed. */
    private void drawTabs(final GuiGraphics g, final Font font, final int x, final int y) {
        final int ty = y + RdcLayout.TABS_Y;
        for (final Tab each : Tab.STRIP) {
            final int tx = x + RdcLayout.tabX(each.place);
            final int w = RdcLayout.tabW(each.place);
            final boolean open = each == tab;
            g.fill(tx, ty + (open ? 0 : 1), tx + w, ty + RdcLayout.TAB_H, open ? skin.panelBg() : skin.windowBg());
            Draw.outline(g, tx, ty + (open ? 0 : 1), w, RdcLayout.TAB_H - (open ? 0 : 1), skin.edge());
            Draw.text(g, font, GameText.resolve(each.label), tx + 3, ty + 2,
                    each == Tab.ADVANCED ? skin.dim() : skin.text());
        }
        g.fill(x + RdcLayout.PAD, ty + RdcLayout.TAB_H, x + RdcLayout.WIDTH - RdcLayout.PAD,
                ty + RdcLayout.TAB_H + 1, skin.edge());
    }

    /* The computer, the list to pick it from, who connects and the note. */
    private void drawGeneral(final GuiGraphics g, final Font font, final Colours c, final int x, final int y) {
        Draw.text(g, font, GameText.resolve(COMPUTER), x + RdcLayout.LABEL_X, y + RdcLayout.COMPUTER_Y + 3,
                skin.text());
        computer.setBounds(x + RdcLayout.FIELD_X, y + RdcLayout.COMPUTER_Y, RdcLayout.FIELD_W, RdcLayout.FIELD_H);
        drawPicker(g, font, c, x, y);
        Draw.text(g, font, GameText.resolve(USER), x + RdcLayout.LABEL_X, y + RdcLayout.USER_Y + 3, skin.text());
        skin.field(g, x + RdcLayout.FIELD_X, y + RdcLayout.USER_Y, RdcLayout.FIELD_W, RdcLayout.FIELD_H, false);
        final String player = Minecraft.getInstance().player == null ? ""
                : Minecraft.getInstance().player.getGameProfile().getName();
        Draw.text(g, font, player, x + RdcLayout.FIELD_X + 3, y + RdcLayout.USER_Y + 3, skin.dim());
        final List<FormattedCharSequence> note = font.split(GameText.component(NOTE),
                RdcLayout.WIDTH - 2 * RdcLayout.PAD);
        for (int line = 0; line < note.size() && line < RdcLayout.NOTE_LINES; line++) {
            Draw.text(g, font, note.get(line), x + RdcLayout.LABEL_X, y + RdcLayout.NOTE_Y + line * RdcLayout.NOTE_LINE,
                    skin.dim());
        }
    }

    private void drawPicker(final GuiGraphics g, final Font font, final Colours c, final int x, final int y) {
        final int lx = x + RdcLayout.FIELD_X;
        final int ly = y + RdcLayout.LIST_Y;
        g.fill(lx, ly, lx + RdcLayout.FIELD_W, ly + RdcLayout.LIST_H, c.list());
        Draw.outline(g, lx, ly, RdcLayout.FIELD_W, RdcLayout.LIST_H, c.frame());
        final List<RemotePayload.Target> targets = RemoteBar.targetsOf(host);
        final int room = RdcLayout.FIELD_W - 8;
        for (int i = 0; i < targets.size() && i < RdcLayout.ROWS; i++) {
            final RemotePayload.Target target = targets.get(i);
            final int ry = ly + 1 + i * RdcLayout.ROW;
            if (target.name().equalsIgnoreCase(computer.edit().strip())
                    || target.fullName().equalsIgnoreCase(computer.edit().strip())) {
                g.fill(lx + 1, ry, lx + RdcLayout.FIELD_W - 1, ry + RdcLayout.ROW - 1, c.selected());
            }
            Draw.text(g, font, font.plainSubstrByWidth(target.name(), room), lx + 4, ry + 1, skin.text());
            final TextKey sub = target.federated() ? FEDERATED : target.recent() ? RECENT : ON_NETWORK;
            final String line = target.federated() ? GameText.resolve(sub.with(target.fullName()))
                    : GameText.resolve(sub.with(target.fullName(), target.address()));
            Draw.text(g, font, font.plainSubstrByWidth(line, room), lx + 4, ry + 10, skin.dim());
        }
    }

    /* Experience: the speed, detected from the cable, each kind of line and its picture, and what the line gives. */
    private void drawExperience(final GuiGraphics g, final Font font, final Colours c, final int x, final int base) {
        final int lx = x + RdcLayout.LABEL_X;
        final int top0 = base - top;
        section(g, font, GameText.resolve(EXPERIENCE), lx, base);
        final int sy = top + RdcLayout.speedY(top0);
        Draw.text(g, font, GameText.resolve(SPEED), lx, sy + 3, skin.text());
        final int fx = lx + RdcLayout.SPEED_LABEL_W;
        final int fw = RdcLayout.WIDTH - 2 * RdcLayout.PAD - RdcLayout.SPEED_LABEL_W;
        skin.field(g, fx, sy, fw, RdcLayout.FIELD_H, false);
        Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(DETECT), fw - 6), fx + 3, sy + 3, skin.text());
        final int[] lamps = {c.good(), c.good(), c.fair(), c.refused()};
        // What is left of the window as drawn, past the column's start and its lamp.
        final int across = Math.min(RdcLayout.WIDTH, wide) - RdcLayout.LABEL_X - RdcLayout.PAD;
        final int room = across - 11;
        for (int n = 0; n < SPEEDS.length; n++) {
            final int ly = top + RdcLayout.lineY(top0, n);
            g.fill(lx + 2, ly + 2, lx + 7, ly + 7, lamps[n]);
            Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(SPEEDS[n]), room), lx + 11, ly, skin.text());
            Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(PICTURES[n]), room), lx + 11,
                    ly + RdcLayout.LINE_SECOND, skin.dim());
        }
        final RemotePayload.Started now = RemoteBar.sessionFrom(host);
        final String status = now == null ? GameText.resolve(HOST_COST)
                : GameText.resolve(NOW.with(now.name(), GameText.resolve(RemoteSessionBar.lineOf(now.quality())),
                        RemoteSessionBar.pingOf(now.quality())));
        Draw.text(g, font, Texts.clip(font, status, across), lx, top + RdcLayout.statusY(top0), skin.text());
    }

    private void connectNow() {
        if (computer.edit().isBlank()) {
            return;
        }
        refusal = "";
        RemoteBar.shareClipboard(clipboard);
        PacketDistributor.sendToServer(new RemotePayload.Connect(host, computer.edit().strip(),
                RemoteProtocol.RDP.id(), windowed, drives));
    }

    /* A section's title with a rule running after it, as the dialog groups its boxes. */
    private void section(final GuiGraphics g, final Font font, final String words, final int x, final int y) {
        Draw.text(g, font, words, x, y, skin.text());
        final int after = x + font.width(words) + 4;
        final int end = left + RdcLayout.WIDTH - RdcLayout.PAD;
        if (after < end) {
            g.fill(after, y + 4, end, y + 5, skin.edge());
        }
    }

    /** Show Options' tabs, each with its place in the strip, from the left. */
    private enum Tab {
        GENERAL(0, TAB_GENERAL),
        DISPLAY(1, TAB_DISPLAY),
        LOCAL_RESOURCES(2, TAB_RESOURCES),
        EXPERIENCE(3, TAB_EXPERIENCE),
        ADVANCED(4, TAB_ADVANCED);

        private final int place;
        private final TextKey label;

        /** The tabs in the strip's order. */
        private static final List<Tab> STRIP = List.of(GENERAL, DISPLAY, LOCAL_RESOURCES, EXPERIENCE, ADVANCED);

        Tab(final int place, final TextKey label) {
            this.place = place;
            this.label = label;
        }
    }

    /**
     * The window's colours: its band and the picture in it, the band's name and line, the picker's ground, its chosen
     * row and its frame, the mark of a connection turned away, the lamps of a good and a fair line, and the veil over
     * the window while its dialog is up.
     */
    private record Colours(int band, int icon, int bandInk, int bandDim, int list, int selected, int frame,
                           int refused, int good, int fair, int dim) {
    }
}
