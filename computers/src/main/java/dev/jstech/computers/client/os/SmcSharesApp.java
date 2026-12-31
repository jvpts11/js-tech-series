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
import dev.jstech.computers.operation.payload.desktop.NfsSharesPayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Solaris Management Console's Mounts and Shares (computers/docs/design/operating-systems.md): the navigation tree,
 * the folders this computer shares with their access, what the chosen one is and who has it mounted since when;
 * Share a Folder, Properties (read only or read and write) and Stop Sharing. Its Mounts page lists the other machines'
 * shares this one reaches at /net.
 */
@PaletteHolder
@TextHolder
public final class SmcSharesApp implements IDesktopApp {

    private final IHostAddress host;
    private NfsSharesPayload shares;
    private int chosen;
    /* The first share the list shows, for a machine with more than its rows. */
    private int first;
    private Page page = Page.SHARES_PAGE;
    /* What the last change came to, said at the window's foot until the next click. */
    private Text said = Text.EMPTY;
    private boolean dialog;
    private final TypedText dialogPath = new TypedText(MOST_PATH);
    private boolean dialogWritable = true;
    private int dialogX;
    private int dialogY;
    private final DrawnDialog shareBox = new DrawnDialog(() -> GameText.resolve(SHARE_FOLDER), () -> this.dialog,
            this::drawDialog, () -> this.dialog = false);
    private long askedAt = Long.MIN_VALUE;
    private OsSkin skin = OsSkin.fallback();
    private final AppIcons icons = new AppIcons("smc");
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;
    private final ProgramMenus menus = new ProgramMenus(this, "smc").file(CONSOLE, List::of)
            .add(ACTION, () -> List.of(ProgramMenus.item(SHARE_FOLDER, this.shares != null, this::askFolder),
                    ProgramMenus.item(PROPERTIES, this.picked() != null, this::turnAccess),
                    ProgramMenus.item(STOP_SHARING, this.picked() != null, this::stopSharing)))
            .add(VIEW, () -> List.of(ProgramMenus.refresh(this::ask)))
            .add(GO, this::pages).help(HELP);

    private static final Set<SmcSharesApp> OPEN = new HashSet<>();
    private static final int MENU_H = ProgramMenus.HEIGHT;
    private static final int STATUS_H = 11;
    private static final int ROW_H = 11;
    /* A tree node's, a share's and a host's picture: a row's height with a pixel above and below. */
    private static final int NODE_ICON = 9;
    /* How many shares the list draws, and so how many a click can choose. */
    private static final int SHOWN = 4;
    private static final int NAV_W = 134;
    /* How tall the words of a page with no tool of its own stand: four lines and the room round them. */
    private static final int TOLD_H = 44;
    private static final long ASK_EVERY_TICKS = 40L;
    private static final int DIALOG_W = 200;
    private static final int MOST_PATH = 96;
    private static final int DIALOG_H = 52;
    /** The console's colours: the information panel, the folders, the tree's computer. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/smc_shares",
            new Colours(0xFFFFFDF0, 0xFFD8B860, 0xFF3C6EA8));

    private static final TextKey TITLE = TextKey.of("jsc.smc.title", "Solaris Management Console 2.1: %s");
    private static final TextKey CONSOLE = TextKey.of("jsc.smc.console", "Console");
    private static final TextKey ACTION = TextKey.of("jsc.smc.action", "Action");
    private static final TextKey VIEW = TextKey.of("jsc.smc.view", "View");
    private static final TextKey GO = TextKey.of("jsc.smc.go", "Go");
    private static final TextKey HELP = TextKey.of("jsc.smc.help", "Help");
    private static final TextKey NAVIGATION = TextKey.of("jsc.smc.navigation", "Navigation");
    private static final TextKey MANAGEMENT_TOOLS = TextKey.of("jsc.smc.management_tools", "Management Tools");
    private static final TextKey THIS_COMPUTER = TextKey.of("jsc.smc.this_computer", "This Computer (%s)");
    private static final TextKey SYSTEM_STATUS = TextKey.of("jsc.smc.system_status", "System Status");
    private static final TextKey SYSTEM_CONFIGURATION = TextKey.of("jsc.smc.system_configuration",
            "System Configuration");
    private static final TextKey SERVICES = TextKey.of("jsc.smc.services", "Services");
    private static final TextKey STORAGE = TextKey.of("jsc.smc.storage", "Storage");
    private static final TextKey MOUNTS_AND_SHARES = TextKey.of("jsc.smc.mounts_and_shares", "Mounts and Shares");
    private static final TextKey MOUNTS = TextKey.of("jsc.smc.mounts", "Mounts");
    private static final TextKey SHARES = TextKey.of("jsc.smc.shares", "Shares");
    private static final TextKey DISKS = TextKey.of("jsc.smc.disks", "Disks");
    private static final TextKey SHARED_FOLDER = TextKey.of("jsc.smc.shared_folder", "Shared Folder");
    private static final TextKey ACCESS = TextKey.of("jsc.smc.access", "Access");
    private static final TextKey MOUNTED_AT = TextKey.of("jsc.smc.mounted_at", "Mounted at");
    private static final TextKey FROM = TextKey.of("jsc.smc.from", "From");
    private static final TextKey READ_WRITE = TextKey.of("jsc.smc.read_write", "Read and write");
    private static final TextKey READ_ONLY = TextKey.of("jsc.smc.read_only", "Read only");
    private static final TextKey INFORMATION = TextKey.of("jsc.smc.information", "Information");
    private static final TextKey INFO = TextKey.of("jsc.smc.info",
            "%s is shared over NFS to every computer that asks, %s. Computers with it mounted now: %s. A share stays"
                    + " when the server restarts.");
    private static final TextKey TO_READ_WRITE = TextKey.of("jsc.smc.to_read_write", "to read and write");
    private static final TextKey TO_READ = TextKey.of("jsc.smc.to_read", "to read only");
    private static final TextKey MOUNTED_BY = TextKey.of("jsc.smc.mounted_by", "Mounted by");
    private static final TextKey SINCE = TextKey.of("jsc.smc.since", "since %s");
    private static final TextKey SHARE_FOLDER = TextKey.of("jsc.smc.share_folder", "Share a Folder...");
    private static final TextKey PROPERTIES = TextKey.of("jsc.smc.properties", "Properties");
    private static final TextKey STOP_SHARING = TextKey.of("jsc.smc.stop_sharing", "Stop Sharing");
    private static final CountText STATUS = new CountText(
            TextKey.of("jsc.smc.status.one", "%s share   Server: %s   User: root"),
            TextKey.of("jsc.smc.status.many", "%s shares   Server: %s   User: root"));
    private static final TextKey STATUS_TOLD = TextKey.of("jsc.smc.status_told",
            "What this computer runs and holds now. At the prompt: ps -ef lists its processes, uname -a says its"
                    + " system.");
    private static final TextKey CONFIGURATION_TOLD = TextKey.of("jsc.smc.configuration_told",
            "Its name, its looks, its address and its programs. At the prompt: hostname, ifconfig -a and pkginfo.");
    private static final TextKey SERVICES_TOLD = TextKey.of("jsc.smc.services_told",
            "What runs at set times. At the prompt: crontab -l lists the jobs, crontab -e changes them.");
    private static final TextKey DISKS_TOLD = TextKey.of("jsc.smc.disks_told",
            "The disks, their partitions and their file systems. At the prompt: df -h says how full each is.");
    private static final TextKey OPEN_TOOL = TextKey.of("jsc.smc.open_tool", "Open %s");
    private static final TextKey NO_SHARES = TextKey.of("jsc.smc.no_shares", "No folder is shared.");
    private static final TextKey NO_MOUNTS = TextKey.of("jsc.smc.no_mounts",
            "No other machine of the network shares a folder.");
    private static final TextKey MORE_MOUNTS = TextKey.of("jsc.smc.more_mounts", "and %s more");
    private static final TextKey FOLDER = TextKey.of("jsc.smc.folder", "Folder");
    private static final TextKey OK = TextKey.of("jsc.smc.ok", "OK");
    private static final TextKey CANCEL = TextKey.of("jsc.smc.cancel", "Cancel");
    /* The pages, made after the words they tell. */
    private static final List<Page> PAGES = List.of(Page.values());

    public SmcSharesApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
        ask();
    }

    /** A machine's shares came back: each open console on that machine takes them. */
    public static void accept(final NfsSharesPayload payload) {
        for (final SmcSharesApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.shares = payload;
                if (!GameText.resolve(payload.said()).isEmpty()) {
                    app.said = payload.said();
                }
                app.first = Math.max(0, Math.min(app.first, payload.shares().size() - SHOWN));
                app.chosen = Math.min(app.chosen, Math.max(0, payload.shares().size() - 1));
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE.with(shares == null ? "" : shares.host()));
    }

    @Override
    public int defaultWidth() {
        return 420;
    }

    @Override
    public int defaultHeight() {
        return 250;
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
        lastH = height;
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getGameTime() - askedAt >= ASK_EVERY_TICKS) {
            ask();
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final int top = y + MENU_H + 2;
        final int bottom = y + height - STATUS_H;
        renderTree(g, font, x + 2, top, bottom);
        final int px = x + NAV_W + 6;
        final int pw = width - NAV_W - 9;
        switch (page) {
            case MOUNTS_PAGE -> renderMounts(g, font, px, top, pw, bottom);
            case SHARES_PAGE -> renderShares(g, font, px, top, pw, bottom);
            default -> renderTool(g, font, px, top, pw);
        }
        skin.statusBar(g, x, bottom, width, STATUS_H);
        final int count = shares == null ? 0 : shares.shares().size();
        final String told = GameText.resolve(said);
        final String foot = told.isEmpty()
                ? GameText.resolve(STATUS.of(count, count, shares == null ? "" : shares.host())) : told;
        Draw.text(g, font, Texts.clip(font, foot, width - 8), x + 4, bottom + 2, skin.text());
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        menus.render(g, ctx, x, y, width, height);
        if (dialog) {
            shareBox.show(g, ctx, DIALOG_W, DIALOG_H, x, y, width, height);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (dialog) {
            clickDialog(mouseX, mouseY);
            return;
        }
        if (menus.clicked(mouseX, mouseY, button)) {
            return;
        }
        said = Text.EMPTY;
        final int top = lastY + MENU_H + 2;
        if (mouseX < lastX + NAV_W + 2) {
            final int row = (int) Math.floor((mouseY - top - 12) / ROW_H);
            for (final Page each : PAGES) {
                if (each.row == row) {
                    page = each;
                }
            }
            return;
        }
        if (!page.program.isEmpty()) {
            final Font font = Minecraft.getInstance().font;
            final int bx = lastX + NAV_W + 6;
            final int by = toolButtonY(top);
            if (offersTool() && mouseY >= by && mouseY < by + 13 && mouseX >= bx
                    && mouseX < bx + font.width(toolLabel()) + 12) {
                ActiveDesktop.openProgramById(page.program);
            }
            return;
        }
        if (page != Page.SHARES_PAGE || shares == null) {
            return;
        }
        final int buttonsY = lastY + lastH - STATUS_H - 15;
        if (mouseY >= buttonsY && mouseY < buttonsY + 13) {
            clickButton(Minecraft.getInstance().font, mouseX);
            return;
        }
        // Where the rows are drawn, and only the rows drawn: a share below them cannot be picked unseen.
        final int rowsTop = top + 10 + ROW_H;
        final int index = (int) Math.floor((mouseY - rowsTop) / ROW_H);
        if (mouseY >= rowsTop && index >= 0 && index < SHOWN && first + index < shares.shares().size()) {
            chosen = first + index;
        }
    }

    /** The wheel goes through the shares past the list's last row. */
    @Override
    public boolean mouseScrolled(final double delta) {
        if (dialog || page != Page.SHARES_PAGE || shares == null || shares.shares().size() <= SHOWN) {
            return false;
        }
        first = Math.max(0, Math.min(first - (int) Math.signum(delta), shares.shares().size() - SHOWN));
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (!dialog) {
            return menus.keyPressed(key, scanCode, modifiers);
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            dialog = false;
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            share(dialogPath.text(), dialogWritable);
            dialog = false;
        } else {
            dialogPath.press(key, modifiers);
        }
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        return dialog && dialogPath.type(c);
    }

    @Override
    public boolean takesTyping() {
        return dialog;
    }

    @Override
    public boolean wantsEscape() {
        return dialog || menus.isOpen();
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.one("page", () -> this.page, told -> this.page = told, Page.values())
                .number("chosen", () -> this.chosen, told -> this.chosen = told)
                .number("first", () -> this.first, told -> this.first = Math.max(0, told))
                .on("sharing", () -> this.dialog, told -> this.dialog = told)
                .text("path", this.dialogPath::text, this.dialogPath::follow)
                .on("writable", () -> this.dialogWritable, told -> this.dialogWritable = told);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    private void ask() {
        final Minecraft mc = Minecraft.getInstance();
        askedAt = mc.level == null ? 0L : mc.level.getGameTime();
        PacketDistributor.sendToServer(NfsSharesPayload.asking(host));
    }

    private void share(final String path, final boolean writable) {
        if (!path.isBlank()) {
            change("share " + path.trim() + (writable ? " write" : " read"));
        }
    }

    /* Asks for a change of the shares; its answer comes back with them, and is said at the foot. */
    private void change(final String words) {
        said = Text.EMPTY;
        PacketDistributor.sendToServer(NfsSharesPayload.changing(host, words));
    }

    /* The page of a node this console has no tool of its own for: what it is about, and the program that does it. */
    private void renderTool(final GuiGraphics g, final Font font, final int x, final int top, final int w) {
        Draw.text(g, font, GameText.resolve(page.name), x, top, skin.text());
        g.fill(x, top + 10, x + w, top + 10 + TOLD_H, PALETTE.get().info());
        Draw.outline(g, x, top + 10, w, TOLD_H, skin.edge());
        int ly = top + 14;
        for (final FormattedCharSequence line : font.split(GameText.component(page.told.text()), w - 8)) {
            Draw.text(g, font, line, x + 4, ly, skin.text());
            ly += 9;
        }
        if (offersTool()) {
            final String words = toolLabel();
            skin.button(g, font, x, toolButtonY(top), font.width(words) + 12, 13, words, false, false, false);
        }
    }

    private static int toolButtonY(final int top) {
        return top + 10 + TOLD_H + 5;
    }

    private boolean offersTool() {
        return ActiveDesktop.launches(JsComputers.MODID + ":" + page.program);
    }

    private String toolLabel() {
        return GameText.resolve(OPEN_TOOL.with(ActiveDesktop.windowName(JsComputers.MODID + ":" + page.program)));
    }

    /* The navigation tree, Mounts and Shares open, the page in front chosen. */
    private void renderTree(final GuiGraphics g, final Font font, final int x, final int top, final int bottom) {
        Draw.text(g, font, GameText.resolve(NAVIGATION), x + 2, top, skin.text());
        skin.field(g, x, top + 10, NAV_W, bottom - top - 12, false);
        final String hostName = shares == null ? "" : shares.host();
        final Object[][] rows = {{0, GameText.resolve(MANAGEMENT_TOOLS), true}, {1,
            GameText.resolve(THIS_COMPUTER.with(hostName)), true}, {2, GameText.resolve(SYSTEM_STATUS), false},
            {2, GameText.resolve(SYSTEM_CONFIGURATION), false}, {2, GameText.resolve(SERVICES), false},
            {2, GameText.resolve(STORAGE), true}, {3, GameText.resolve(MOUNTS_AND_SHARES), true},
            {4, GameText.resolve(MOUNTS), false}, {4, GameText.resolve(SHARES), false},
            {3, GameText.resolve(DISKS), false}};
        for (int i = 0; i < rows.length; i++) {
            final int depth = (int) rows[i][0];
            final int ry = top + 12 + i * ROW_H;
            final int rx = x + 3 + depth * 7;
            // A branch stands open with its box; a node with a page has none, and is lit while its page is in front.
            final boolean branch = (boolean) rows[i][2];
            final boolean pictured = branch || depth < 4;
            if (branch) {
                Draw.outline(g, rx, ry + 1, 6, 6, skin.edge());
                g.fill(rx + 1, ry + 3, rx + 5, ry + 4, skin.text());
            }
            if (pictured) {
                icons.draw(g, depth == 1 ? "computer" : "folder", skin.iconSet(), rx + 8, ry - 1, NODE_ICON);
            }
            final int wx = rx + (pictured ? 19 : 8);
            final String words = Texts.clip(font, (String) rows[i][1], x + NAV_W - 3 - wx);
            final boolean here = i == page.row;
            if (here) {
                g.fill(wx - 2, ry - 1, wx + 1 + font.width(words), ry + 8, skin.listSelect());
            }
            Draw.text(g, font, words, wx, ry, here ? skin.listRowText(true) : skin.text());
        }
    }

    private void renderShares(final GuiGraphics g, final Font font, final int x, final int top, final int w,
                              final int bottom) {
        Draw.text(g, font, GameText.resolve(SHARES), x, top, skin.text());
        final int listH = ROW_H * 5;
        skin.field(g, x, top + 10, w, listH, false);
        final int[] cols = {x + 4, x + w * 42 / 100, x + w * 72 / 100};
        g.fill(x + 1, top + 11, x + w - 1, top + 10 + ROW_H, skin.panelBg());
        Draw.text(g, font, GameText.resolve(SHARED_FOLDER), cols[0], top + 12, skin.text());
        Draw.text(g, font, GameText.resolve(ACCESS), cols[1], top + 12, skin.text());
        final List<NfsSharesPayload.Row> rows = shares == null ? List.of() : shares.shares();
        if (rows.isEmpty()) {
            Draw.text(g, font, GameText.resolve(NO_SHARES), cols[0], top + 12 + ROW_H, skin.dim());
        }
        if (rows.size() > SHOWN) {
            // The bar at the list's right says there are more, which the wheel goes through.
            final int track = ROW_H * SHOWN - 2;
            final int thumb = Math.max(6, track * SHOWN / rows.size());
            final int at = top + 11 + ROW_H + (track - thumb) * first / (rows.size() - SHOWN);
            g.fill(x + w - 4, at, x + w - 1, at + thumb, skin.edge());
            ScrollGrips.upright(g, x + w - 4, top + 11 + ROW_H, 3, track, at, thumb, rows.size() - SHOWN,
                    to -> first = to);
        }
        for (int i = 0; i < SHOWN && first + i < rows.size(); i++) {
            final NfsSharesPayload.Row row = rows.get(first + i);
            final int ry = top + 10 + ROW_H * (i + 1);
            final boolean picked = first + i == chosen;
            skin.listRow(g, x + 1, ry, w - (rows.size() > SHOWN ? 6 : 2), ROW_H, false, picked);
            final int ink = skin.listRowText(picked);
            icons.draw(g, "share", skin.iconSet(), cols[0], ry + 1, NODE_ICON);
            Draw.text(g, font, Texts.clip(font, row.path(), cols[1] - cols[0] - 15), cols[0] + 11, ry + 2, ink);
            Draw.text(g, font, GameText.resolve(row.writable() ? READ_WRITE : READ_ONLY), cols[1], ry + 2, ink);
        }
        final int infoY = top + 14 + listH;
        Draw.text(g, font, GameText.resolve(INFORMATION), x, infoY, skin.text());
        final int buttonsY = bottom - 15;
        g.fill(x, infoY + 10, x + w, buttonsY - 3, PALETTE.get().info());
        Draw.outline(g, x, infoY + 10, w, buttonsY - 3 - infoY - 10, skin.edge());
        if (!rows.isEmpty()) {
            final NfsSharesPayload.Row row = rows.get(Math.min(chosen, rows.size() - 1));
            final String info = GameText.resolve(INFO.with(row.path(), GameText.resolve(row.writable()
                    ? TO_READ_WRITE : TO_READ), row.mounts().size()));
            int ly = infoY + 13;
            for (final FormattedCharSequence line : font.split(Component.literal(info), w - 8)) {
                Draw.text(g, font, line, x + 4, ly, skin.text());
                ly += 9;
            }
            Draw.text(g, font, GameText.resolve(MOUNTED_BY), x + 4, ly + 2, skin.text());
            ly += 12;
            for (final NfsSharesPayload.Mount mount : row.mounts()) {
                if (ly > buttonsY - 12) {
                    break;
                }
                icons.draw(g, "computer", skin.iconSet(), x + 5, ly, NODE_ICON);
                Draw.text(g, font, mount.host(), x + 16, ly, skin.text());
                Draw.text(g, font, GameText.resolve(SINCE.with(clock(mount.since()))), x + w * 40 / 100, ly,
                        skin.text());
                Draw.text(g, font, GameText.resolve(row.writable() ? READ_WRITE : READ_ONLY)
                        .toLowerCase(Locale.ROOT), x + w * 66 / 100, ly, skin.text());
                ly += 10;
            }
        }
        int bx = x;
        for (final TextKey label : List.of(SHARE_FOLDER, PROPERTIES, STOP_SHARING)) {
            final String words = GameText.resolve(label);
            final int bw = font.width(words) + 12;
            skin.button(g, font, bx, buttonsY, bw, 13, words, false, false, false);
            bx += bw + 4;
        }
    }

    private void renderMounts(final GuiGraphics g, final Font font, final int x, final int top, final int w,
                              final int bottom) {
        Draw.text(g, font, GameText.resolve(MOUNTS), x, top, skin.text());
        skin.field(g, x, top + 10, w, bottom - top - 14, false);
        Draw.text(g, font, GameText.resolve(MOUNTED_AT), x + 4, top + 12, skin.text());
        Draw.text(g, font, GameText.resolve(FROM), x + w / 2, top + 12, skin.text());
        final List<String> reachable = shares == null ? List.of() : shares.reachable();
        if (reachable.isEmpty()) {
            Draw.text(g, font, GameText.resolve(NO_MOUNTS), x + 4, top + 12 + ROW_H, skin.dim());
        }
        // Past what the page holds, its last line says how many shares are not listed.
        final int fits = Math.max(1, (bottom - top - 24) / ROW_H);
        final int listed = reachable.size() <= fits ? reachable.size() : fits - 1;
        if (listed < reachable.size()) {
            Draw.text(g, font, GameText.resolve(MORE_MOUNTS.with(reachable.size() - listed)), x + 4,
                    top + 12 + ROW_H * (listed + 1), skin.dim());
        }
        for (int i = 0; i < listed; i++) {
            final int ry = top + 12 + ROW_H * (i + 1);
            final String one = reachable.get(i);
            final int colon = one.indexOf(':');
            final String share = one.substring(one.lastIndexOf('/') + 1);
            final String at = "/net/" + (colon < 0 ? one : one.substring(0, colon)) + "/" + share;
            Draw.text(g, font, Texts.clip(font, at, w / 2 - 8), x + 4, ry, skin.text());
            Draw.text(g, font, Texts.clip(font, one, w / 2 - 6), x + w / 2, ry, skin.text());
        }
    }

    private void clickButton(final Font font, final double mouseX) {
        int bx = lastX + NAV_W + 6;
        for (final TextKey label : List.of(SHARE_FOLDER, PROPERTIES, STOP_SHARING)) {
            final int bw = font.width(GameText.resolve(label)) + 12;
            if (mouseX >= bx && mouseX < bx + bw) {
                if (label == SHARE_FOLDER) {
                    askFolder();
                } else if (label == PROPERTIES) {
                    turnAccess();
                } else {
                    stopSharing();
                }
                return;
            }
            bx += bw + 4;
        }
    }

    /* The share chosen in the list, or null where none is shared. */
    @Nullable
    private NfsSharesPayload.Row picked() {
        return shares == null || shares.shares().isEmpty() ? null
                : shares.shares().get(Math.min(chosen, shares.shares().size() - 1));
    }

    /* Asks which folder to share, on the page of the shares, where it will be listed. */
    private void askFolder() {
        page = Page.SHARES_PAGE;
        dialog = true;
        dialogPath.set("/export/");
        dialogWritable = true;
    }

    /* Shares the chosen folder the other way: to read only, or to read and write. */
    private void turnAccess() {
        final NfsSharesPayload.Row row = picked();
        if (row != null) {
            share(row.path(), !row.writable());
        }
    }

    private void stopSharing() {
        final NfsSharesPayload.Row row = picked();
        if (row != null) {
            change("unshare " + row.path());
        }
    }

    /* The Go menu: the tree's pages, the one shown dim. */
    private List<ContextMenu.Item> pages() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final Page each : PAGES) {
            out.add(ProgramMenus.item(each.name, each != page, () -> page = each));
        }
        return out;
    }

    /* What the Share a Folder window holds, drawn where the window stands now; its clicks look there too. */
    private void drawDialog(final GuiGraphics g, final UiContext ctx, final int dx, final int dy, final int width,
                            final int height) {
        final Font font = ctx.font();
        dialogX = dx;
        dialogY = dy;
        Draw.text(g, font, GameText.resolve(FOLDER), dx + 6, dy + 6, skin.text());
        skin.field(g, dx + 50, dy + 4, DIALOG_W - 56, 11, true);
        dialogPath.draw(g, font, dx + 53, dy + 6, DIALOG_W - 62, skin.text(), TypedText.blinks());
        Draw.text(g, font, GameText.resolve(ACCESS), dx + 6, dy + 20, skin.text());
        skin.button(g, font, dx + 50, dy + 18, DIALOG_W - 56, 11,
                GameText.resolve(dialogWritable ? READ_WRITE : READ_ONLY), false, false, false);
        skin.button(g, font, dx + DIALOG_W - 108, dy + DIALOG_H - 16, 48, 12, GameText.resolve(OK), false, false,
                true);
        skin.button(g, font, dx + DIALOG_W - 56, dy + DIALOG_H - 16, 48, 12, GameText.resolve(CANCEL), false, false,
                false);
    }

    private void clickDialog(final double mouseX, final double mouseY) {
        final int dx = dialogX;
        final int dy = dialogY;
        if (mouseY >= dy + 18 && mouseY < dy + 29 && mouseX >= dx + 50) {
            dialogWritable = !dialogWritable;
        } else if (mouseY >= dy + DIALOG_H - 16 && mouseY < dy + DIALOG_H - 4) {
            if (mouseX >= dx + DIALOG_W - 108 && mouseX < dx + DIALOG_W - 60) {
                share(dialogPath.text(), dialogWritable);
                dialog = false;
            } else if (mouseX >= dx + DIALOG_W - 56) {
                dialog = false;
            }
        }
    }

    /* A game tick as the clock on the wall reads it then, hours and minutes. */
    private static String clock(final long tick) {
        final long day = (tick + 6_000L) % 24_000L;
        return String.format(Locale.ROOT, "%02d:%02d", day / 1_000L, day % 1_000L * 60L / 1_000L);
    }

    /* The tree's nodes with a page: the row each stands on, its name, and for one done elsewhere what tells of it. */
    private enum Page {
        STATUS_PAGE(2, SYSTEM_STATUS, STATUS_TOLD, "system_monitor"),
        CONFIGURATION_PAGE(3, SYSTEM_CONFIGURATION, CONFIGURATION_TOLD, "settings"),
        SERVICES_PAGE(4, SERVICES, SERVICES_TOLD, "command_prompt"),
        MOUNTS_PAGE(7, MOUNTS, null, ""),
        SHARES_PAGE(8, SHARES, null, ""),
        DISKS_PAGE(9, DISKS, DISKS_TOLD, "zfs_admin");

        private final int row;
        private final TextKey name;
        private final TextKey told;
        private final String program;

        Page(final int row, final TextKey name, @Nullable final TextKey told, final String program) {
            this.row = row;
            this.name = name;
            this.told = told;
            this.program = program;
        }
    }

    /** The console's colours. */
    public record Colours(int info, int folder, int computer) {
    }
}
