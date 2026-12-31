/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.TeamPeekerLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.CopyFilePayload;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.RequestDiskFilesPayload;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.api.machine.FileKindDef;
import dev.jstech.computers.os.fs.BroughtFileKinds;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * TeamPeeker's File transfer (computers/docs/design/programs.md): this computer's folder on the left, the partner's on
 * the right, seen from here through the session; Send copies the chosen file across, Receive brings one back, and what
 * went across is listed at the foot. Closing the window ends the session.
 */
@TextHolder
@PaletteHolder
public final class TeamPeekerFilesApp implements IDesktopApp {

    private final RemotePayload.PeekFiles session;
    private final Pane local;
    private final Pane remote;
    private final List<Sent> log = new ArrayList<>();
    private OsSkin skin = OsSkin.fallback();
    private boolean ended;
    private int left;
    private int top;
    /** How tall the content is, which the lists follow. */
    private int tall = TeamPeekerLayout.FILES_H;
    /** Whether the pointer is over the remote folder's side, whose list the wheel then rolls. */
    private boolean overRemote;
    private long nextRefresh;

    static final TextKey TITLE = TextKey.of("jsc.teampeeker.files.title", "File transfer - %s");
    static final TextKey LOCAL = TextKey.of("jsc.teampeeker.files.local", "Local computer");
    static final TextKey REMOTE = TextKey.of("jsc.teampeeker.files.remote", "Remote computer");
    static final TextKey NAME = TextKey.of("jsc.teampeeker.files.name", "Name");
    static final TextKey SIZE = TextKey.of("jsc.teampeeker.files.size", "Size");
    static final TextKey TYPE = TextKey.of("jsc.teampeeker.files.type", "Type");
    static final TextKey FOLDER = TextKey.of("jsc.teampeeker.files.folder", "folder");
    static final TextKey UP = TextKey.of("jsc.teampeeker.files.up", "..");
    static final TextKey SEND = TextKey.of("jsc.teampeeker.files.send", "Send");
    static final TextKey RECEIVE = TextKey.of("jsc.teampeeker.files.receive", "Receive");
    static final TextKey TRANSFERS = TextKey.of("jsc.teampeeker.files.transfers", "Transfers");
    static final TextKey SENT = TextKey.of("jsc.teampeeker.files.sent", "Sent");
    static final TextKey RECEIVED = TextKey.of("jsc.teampeeker.files.received", "Received");
    static final TextKey ARROW = TextKey.of("jsc.teampeeker.files.arrow", "%s  ->  %s");
    static final TextKey KB = TextKey.of("jsc.teampeeker.files.kb", "%s KB");
    static final TextKey SEND_GLYPH = TextKey.of("jsc.teampeeker.files.send_glyph", ">");
    static final TextKey RECEIVE_GLYPH = TextKey.of("jsc.teampeeker.files.receive_glyph", "<");
    /** The key its window goes by on the desktop. */
    static final String KEY = "jsc:teampeeker_files";

    /* Every File transfer open, each told the listings of its two folders. */
    private static final Set<TeamPeekerFilesApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final long REFRESH_MS = 2000L;
    private static final long DOUBLE_CLICK_MS = 300L;
    private static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "teampeeker");
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/teampeeker_files",
            new Colours(0xFF0E6FD8, 0xFF0A3F7A, 0xFFEAF3FD, 0xFFFFFFFF, 0xFFF0F0F0, 0xFFD9D9D9, 0xFFCCE8FF,
                    0xFF1C1C1C, 0xFF6E6E6E, 0xFF2E9E44, 0xFFD8A530));

    TeamPeekerFilesApp(final RemotePayload.PeekFiles session) {
        this.session = session;
        this.local = new Pane("");
        this.remote = new Pane("net:" + session.farHost() + "/" + session.share());
        OPEN.add(this);
        ask();
    }

    /** A folder's listing, for the File transfer windows showing it. */
    public static void accept(final DiskFilesPayload payload) {
        for (final TeamPeekerFilesApp app : List.copyOf(OPEN)) {
            if (app.session.via().equals(payload.host())) {
                app.local.accept(payload);
                app.remote.accept(payload);
            }
        }
    }

    /** The session to the computer at {@code far} was ended there: its File transfer window goes. */
    public static void endedThere(final IHostAddress far) {
        for (final TeamPeekerFilesApp app : List.copyOf(OPEN)) {
            if (app.session.far().equals(far)) {
                app.ended = true;
                DesktopRequests.closeOn(app.session.via(), KEY);
            }
        }
    }

    /** Sends the local file called {@code name} across, for the client tests. */
    public void send(final String name) {
        if (local.pick(name)) {
            transfer(local, remote, true);
        }
    }

    /** The names in the remote folder, for the client tests. */
    public List<String> remoteNames() {
        final List<String> out = new ArrayList<>();
        for (final DiskFilesPayload.WireFile file : remote.files) {
            out.add(FsPaths.fileName(file.path()));
        }
        return out;
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE.with(session.named()));
    }

    @Override
    public ResourceLocation iconId() {
        return PROGRAM;
    }

    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(TeamPeekerLayout.FILES_W);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(TeamPeekerLayout.FILES_H);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
        if (!ended) {
            ended = true;
            PacketDistributor.sendToServer(new RemotePayload.Disconnect(session.far()));
        }
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        this.left = x;
        this.top = y;
        this.tall = h;
        this.overRemote = mouseX >= x + TeamPeekerLayout.remoteX();
        if (System.currentTimeMillis() >= nextRefresh) {
            ask();
        }
        final Colours c = PALETTE.get();
        g.fill(x, y, x + w, y + h, c.ground());
        drawPane(g, font, c, local, GameText.resolve(LOCAL), x + TeamPeekerLayout.FILES_PAD, y, h);
        drawPane(g, font, c, remote, GameText.resolve(REMOTE), x + TeamPeekerLayout.remoteX(), y, h);
        final int bx = x + (TeamPeekerLayout.FILES_W - TeamPeekerLayout.FILES_BUTTON_W) / 2;
        final TextKey[][] buttons = {{SEND, SEND_GLYPH}, {RECEIVE, RECEIVE_GLYPH}};
        for (int n = 0; n < buttons.length; n++) {
            final int by = y + TeamPeekerLayout.transferButtonY(n);
            g.fill(bx, by, bx + TeamPeekerLayout.FILES_BUTTON_W, by + TeamPeekerLayout.FILES_BUTTON_H,
                    ButtonPointer.over(bx, by, TeamPeekerLayout.FILES_BUTTON_W, TeamPeekerLayout.FILES_BUTTON_H)
                            ? c.pick() : c.light());
            Draw.outline(g, bx, by, TeamPeekerLayout.FILES_BUTTON_W, TeamPeekerLayout.FILES_BUTTON_H, c.blue());
            final String glyph = GameText.resolve(buttons[n][1]);
            Draw.text(g, font, glyph, bx + (TeamPeekerLayout.FILES_BUTTON_W - font.width(glyph)) / 2, by + 3,
                    c.blue());
            final String label = GameText.resolve(buttons[n][0]);
            Draw.text(g, font, label, bx + (TeamPeekerLayout.FILES_BUTTON_W - font.width(label)) / 2, by + 15,
                    c.ink());
        }
        final int ly = y + TeamPeekerLayout.logY(h);
        g.fill(x + TeamPeekerLayout.FILES_PAD, ly, x + w - TeamPeekerLayout.FILES_PAD, ly + 11, c.light());
        Draw.text(g, font, GameText.resolve(TRANSFERS), x + TeamPeekerLayout.FILES_PAD + 3, ly + 2, c.ink());
        final int shown = Math.min(log.size(), TeamPeekerLayout.FILES_LOG_LINES);
        for (int i = 0; i < shown; i++) {
            final Sent line = log.get(log.size() - shown + i);
            final int ry = ly + 13 + i * TeamPeekerLayout.FILES_LOG_ROW;
            Draw.text(g, font, GameText.resolve(line.sent() ? SENT : RECEIVED), x + TeamPeekerLayout.FILES_PAD + 3,
                    ry, c.green());
            Draw.text(g, font, Texts.clip(font, GameText.resolve(ARROW.with(line.name(), line.to())), w - 140),
                    x + TeamPeekerLayout.FILES_PAD + 58, ry, c.ink());
            Draw.text(g, font, line.size(), x + w - TeamPeekerLayout.FILES_PAD - 4 - font.width(line.size()), ry,
                    c.dim());
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final int bx = left + (TeamPeekerLayout.FILES_W - TeamPeekerLayout.FILES_BUTTON_W) / 2;
        for (int n = 0; n < 2; n++) {
            final int by = top + TeamPeekerLayout.transferButtonY(n);
            if (mouseX >= bx && mouseX < bx + TeamPeekerLayout.FILES_BUTTON_W && mouseY >= by
                    && mouseY < by + TeamPeekerLayout.FILES_BUTTON_H) {
                if (n == 0) {
                    transfer(local, remote, true);
                } else {
                    transfer(remote, local, false);
                }
                return;
            }
        }
        local.click(mouseX, mouseY, left + TeamPeekerLayout.FILES_PAD, top);
        remote.click(mouseX, mouseY, left + TeamPeekerLayout.remoteX(), top);
    }

    /** The wheel rolls the list the pointer is over. */
    @Override
    public boolean mouseScrolled(final double delta) {
        final Pane pane = overRemote ? remote : local;
        final int last = Math.max(0, pane.rows().size() - TeamPeekerLayout.listRows(tall));
        pane.scroll = Math.max(0, Math.min(last, pane.scroll - (int) Math.signum(delta)));
        return true;
    }

    /* Asks both folders' listings again, and when to next. */
    private void ask() {
        nextRefresh = System.currentTimeMillis() + REFRESH_MS;
        PacketDistributor.sendToServer(new RequestDiskFilesPayload(session.via(), local.dir));
        PacketDistributor.sendToServer(new RequestDiskFilesPayload(session.via(), remote.dir));
    }

    /* Copies the file chosen in {@code from} into {@code to}'s folder, and lists it as gone across. */
    private void transfer(final Pane from, final Pane to, final boolean sent) {
        final DiskFilesPayload.WireFile file = from.picked();
        if (file == null || file.directory()) {
            return;
        }
        PacketDistributor.sendToServer(new CopyFilePayload(session.via(), file.path(), to.dir));
        log.add(new Sent(sent, FsPaths.fileName(file.path()), to.shown(), sizeOf(file)));
        nextRefresh = System.currentTimeMillis() + REFRESH_MS / 2;
    }

    private void drawPane(final GuiGraphics g, final Font font, final Colours c, final Pane pane, final String head,
                          final int x, final int y, final int height) {
        final int w = TeamPeekerLayout.paneW();
        final int listH = TeamPeekerLayout.listH(height);
        Draw.text(g, font, head, x, y + TeamPeekerLayout.FILES_HEAD_Y, c.dark());
        skin.field(g, x, y + TeamPeekerLayout.FILES_PATH_Y, w, TeamPeekerLayout.FIELD_H, false);
        Draw.text(g, font, Texts.clip(font, pane.shown(), w - 6), x + 3, y + TeamPeekerLayout.FILES_PATH_Y + 2,
                c.ink());
        final int ly = y + TeamPeekerLayout.FILES_LIST_Y;
        g.fill(x, ly, x + w, ly + listH, c.list());
        g.fill(x, ly, x + w, ly + TeamPeekerLayout.FILES_ROW, c.header());
        Draw.outline(g, x, ly, w, listH, c.frame());
        final int sizeX = x + w * 58 / 100;
        final int typeX = x + w * 78 / 100;
        Draw.text(g, font, GameText.resolve(NAME), x + 3, ly + 2, c.dim());
        Draw.text(g, font, GameText.resolve(SIZE), sizeX, ly + 2, c.dim());
        Draw.text(g, font, GameText.resolve(TYPE), typeX, ly + 2, c.dim());
        final List<Row> rows = pane.rows();
        final int fit = TeamPeekerLayout.listRows(height);
        for (int i = pane.scroll; i < rows.size() && i - pane.scroll < fit; i++) {
            final Row row = rows.get(i);
            final int ry = ly + TeamPeekerLayout.FILES_ROW + 1 + (i - pane.scroll) * TeamPeekerLayout.FILES_ROW;
            if (pane.isPicked(row)) {
                g.fill(x + 1, ry - 1, x + w - 1, ry + TeamPeekerLayout.FILES_ROW - 1, c.pick());
            }
            if (row.folder()) {
                g.fill(x + 3, ry + 2, x + 9, ry + 7, c.folder());
            }
            Draw.text(g, font, Texts.clip(font, row.name(), sizeX - x - 14), x + 12, ry, c.ink());
            Draw.text(g, font, row.size(), sizeX, ry, c.dim());
            Draw.text(g, font, Texts.clip(font, row.type(), x + w - typeX - 3), typeX, ry, c.dim());
        }
    }

    private static String sizeOf(final DiskFilesPayload.WireFile file) {
        return file.directory() ? "" : GameText.resolve(KB.with(Math.max(1L, file.weight())));
    }

    /* A file's kind, as the column names it: its file type's name, or a folder. */
    private static String typeOf(final DiskFilesPayload.WireFile file) {
        if (file.directory()) {
            return GameText.resolve(FOLDER);
        }
        final TextKey name = FileType.of(file.ext()).typeName();
        final FileKindDef brought = BroughtFileKinds.of(file.ext());
        return name != null ? GameText.resolve(name) : brought != null ? GameText.resolve(brought.name())
                : file.ext().toUpperCase(Locale.ROOT);
    }

    /** One of the two folders: where it is, what it holds, and the row chosen. */
    private final class Pane {

        private String dir;
        private List<DiskFilesPayload.WireFile> files = List.of();
        /*
         * The row picked, by what it leads to, null for none: the folder is listed again and again, and a row's place
         * in it moves as files come and go.
         */
        @Nullable
        private String picked;
        private int scroll;
        private long lastClick;

        Pane(final String dir) {
            this.dir = dir;
        }

        void accept(final DiskFilesPayload payload) {
            if (payload.dir().equals(dir)) {
                final List<DiskFilesPayload.WireFile> sorted = new ArrayList<>(payload.files());
                sorted.sort((a, b) -> a.directory() == b.directory()
                        ? FsPaths.fileName(a.path()).compareToIgnoreCase(FsPaths.fileName(b.path()))
                        : a.directory() ? -1 : 1);
                files = sorted;
            }
        }

        /* The rows: the way up, when there is one, then the folders and the files. */
        List<Row> rows() {
            final List<Row> rows = new ArrayList<>();
            if (!atRoot()) {
                rows.add(new Row(GameText.resolve(UP), "", "", true, null));
            }
            for (final DiskFilesPayload.WireFile file : files) {
                rows.add(new Row(FsPaths.fileName(file.path()), sizeOf(file), typeOf(file), file.directory(), file));
            }
            return rows;
        }

        @Nullable
        DiskFilesPayload.WireFile picked() {
            for (final DiskFilesPayload.WireFile file : files) {
                if (file.path().equals(picked)) {
                    return file;
                }
            }
            return null;
        }

        boolean pick(final String name) {
            for (final Row row : rows()) {
                if (row.name().equalsIgnoreCase(name)) {
                    picked = row.leadsTo();
                    return true;
                }
            }
            return false;
        }

        boolean isPicked(final Row row) {
            return row.leadsTo().equals(picked);
        }

        /* A click on the pane's list: a row is chosen, and a double click opens a folder or goes up. */
        void click(final double mouseX, final double mouseY, final int x, final int y) {
            final int ly = y + TeamPeekerLayout.FILES_LIST_Y + TeamPeekerLayout.FILES_ROW + 1;
            if (mouseX < x || mouseX >= x + TeamPeekerLayout.paneW() || mouseY < ly) {
                return;
            }
            final int at = (int) ((mouseY - ly) / TeamPeekerLayout.FILES_ROW);
            final int index = scroll + at;
            final List<Row> rows = rows();
            if (index >= rows.size() || at >= TeamPeekerLayout.listRows(tall)) {
                return;
            }
            final long now = System.currentTimeMillis();
            final boolean twice = isPicked(rows.get(index)) && now - lastClick <= DOUBLE_CLICK_MS;
            picked = rows.get(index).leadsTo();
            lastClick = now;
            if (twice && rows.get(index).folder()) {
                final DiskFilesPayload.WireFile file = rows.get(index).file();
                dir = file == null ? up() : file.path();
                files = List.of();
                picked = null;
                scroll = 0;
                ask();
            }
        }

        private boolean atRoot() {
            return dir.isEmpty() || dir.equals(remoteRoot());
        }

        private String remoteRoot() {
            return "net:" + session.farHost() + "/" + session.share();
        }

        private String up() {
            final int slash = dir.lastIndexOf('/');
            final String parent = slash < 0 ? "" : dir.substring(0, slash);
            return dir.startsWith("net:") && parent.length() < remoteRoot().length() ? remoteRoot() : parent;
        }

        /* The folder as its own computer writes it: a Frames' drive and backslashes, a Unix's slashes. */
        String shown() {
            if (dir.startsWith("net:")) {
                final String rest = dir.length() > remoteRoot().length() ? dir.substring(remoteRoot().length() + 1)
                        : "";
                return session.share().equals("C") ? "C:\\" + rest.replace('/', '\\') : "/home/" + rest;
            }
            final DesktopState desktop = DesktopScreen.current();
            final boolean unix = desktop != null && desktop.panelStyle().unixLike();
            return unix ? "/" + dir : "C:\\" + dir.replace('/', '\\');
        }
    }

    /** A row of a pane: its name, size and kind, whether it is a folder, and the file, none for the way up. */
    private record Row(String name, String size, String type, boolean folder,
                       @Nullable DiskFilesPayload.WireFile file) {

        /* What the row leads to, which tells it from every other: a file's path, or nothing for the way up. */
        private String leadsTo() {
            return file == null ? "" : file.path();
        }
    }

    /** A file gone across: which way, its name, where to, and its size. */
    private record Sent(boolean sent, String name, String to, String size) {
    }

    /**
     * The window's colours: TeamPeeker's blue and dark blue, its light, a list's ground, a list's header, the frames,
     * the chosen row, the ink and the dim ink, the green of a file gone across, and a folder's yellow.
     */
    private record Colours(int blue, int dark, int light, int list, int header, int frame, int pick, int ink, int dim,
                           int green, int folder) {

        int ground() {
            return list;
        }
    }
}
