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
import dev.jstech.computers.operation.payload.network.RemotePayload;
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
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * TeamPeeker (computers/docs/design/programs.md): on the left, let someone peek, this computer as partners pick it and
 * its one-time code; on the right, peek at a partner by its name, to control it or to move files. The status bar says
 * the network and the licence. A free licence's session is cut after some minutes, with a warning; a licence file,
 * loaded once from Licence, stops that for good.
 */
@TextHolder
@PaletteHolder
public final class TeamPeekerApp implements IMenuedApp, IRemoteViewer {

    private final IHostAddress host;
    private final Panel root = new Panel();
    private final TextField partner = new TextField(RemotePayload.MOST_TEXT);
    private final TextField code = new TextField(16);
    private final TextField licenceFile = new TextField(RemotePayload.MOST_TEXT);
    /*
     * The dialogs' fields in a panel of their own, never drawn: a field takes what is typed only while its panel has
     * handed it the keyboard, and one standing in no panel could never be given it.
     */
    private final Panel dialogFields = new Panel();
    private final Checkbox control;
    private final Checkbox transfer;
    private final Button peek;
    private final FileDialog dialog;
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private RemotePayload.PeekCode mine;
    @Nullable
    private RemoteView view;
    private boolean files;
    private Dialog open = Dialog.NONE;
    @Nullable
    private RemotePayload.Nag nag;
    private long nagUntil;
    @Nullable
    private RemotePayload.LicenceLoaded licence;
    private String refusal = "";
    private int dialogX;
    private int dialogY;
    private final DrawnDialog asking = new DrawnDialog(this::title, () -> open != Dialog.NONE, this::drawDialog,
            () -> show(Dialog.NONE));
    private final ProgramMenus menus = new ProgramMenus(this, "teampeeker").file(CONNECTION,
            () -> List.of(ProgramMenus.item(PEEK, !this.partner.edit().isBlank(), this::askCode))).add(LICENCE,
            () -> List.of(ProgramMenus.item(LOAD_LICENCE, true, () -> this.show(Dialog.LICENCE)))).help(HELP);

    static final TextKey TITLE = TextKey.of("jsc.teampeeker.title", "TeamPeeker");
    static final TextKey CONNECTION = TextKey.of("jsc.teampeeker.menu.connection", "Connection");
    static final TextKey HELP = TextKey.of("jsc.teampeeker.menu.help", "Help");
    static final TextKey LICENCE = TextKey.of("jsc.teampeeker.menu.licence", "Licence");
    static final TextKey LET_PEEK = TextKey.of("jsc.teampeeker.let_peek", "Let someone peek");
    static final TextKey YOURS = TextKey.of("jsc.teampeeker.yours", "Your computer, as partners pick it:");
    static final TextKey CODE_LABEL = TextKey.of("jsc.teampeeker.code_label", "One-time code");
    static final TextKey NOTE = TextKey.of("jsc.teampeeker.note",
            "A partner on any system and any federated network types your name and this code.");
    static final TextKey PEEK_AT = TextKey.of("jsc.teampeeker.peek_at", "Peek at a partner");
    static final TextKey PARTNER = TextKey.of("jsc.teampeeker.partner", "Partner:");
    static final TextKey CONTROL = TextKey.of("jsc.teampeeker.control", "Remote control");
    static final TextKey TRANSFER = TextKey.of("jsc.teampeeker.transfer", "File transfer");
    static final TextKey PEEK = TextKey.of("jsc.teampeeker.peek", "Peek at partner");
    static final TextKey READY = TextKey.of("jsc.teampeeker.ready", "Ready to connect (%s)");
    static final TextKey FREE = TextKey.of("jsc.teampeeker.free", "Free licence, personal use only");
    static final TextKey LICENSED = TextKey.of("jsc.teampeeker.licensed", "Licensed: %s");
    static final TextKey CODE_PROMPT = TextKey.of("jsc.teampeeker.code_prompt", "%s's code");
    static final TextKey CODE_HINT = TextKey.of("jsc.teampeeker.code_hint",
            "The code its TeamPeeker shows now, as the partner reads it to you.");
    static final TextKey OK = TextKey.of("jsc.teampeeker.ok", "OK");
    static final TextKey CANCEL = TextKey.of("jsc.teampeeker.cancel", "Cancel");
    static final TextKey SUSPECTED = TextKey.of("jsc.teampeeker.suspected", "Commercial use suspected!");
    static final TextKey SUSPECTED_SERVER = TextKey.of("jsc.teampeeker.suspected_server",
            "This free licence is for personal use. Peeking at a server farm looks like work to us. Your session"
                    + " with %s ends in %s seconds.");
    static final TextKey SUSPECTED_ANY = TextKey.of("jsc.teampeeker.suspected_any",
            "This free licence is for personal use. Peeking this long looks like work to us. Your session with %s"
                    + " ends in %s seconds.");
    static final TextKey STOPS_IT = TextKey.of("jsc.teampeeker.stops_it",
            "A commercial licence file stops this for good.");
    static final TextKey LOAD_LICENCE = TextKey.of("jsc.teampeeker.load_licence", "Load licence...");
    static final TextKey LICENCE_TITLE = TextKey.of("jsc.teampeeker.licence_title", "Load licence");
    static final TextKey LICENCE_FILE = TextKey.of("jsc.teampeeker.licence_file", "Licence file:");
    static final TextKey BROWSE = TextKey.of("jsc.teampeeker.browse", "Browse...");
    static final TextKey LICENCE_HINT = TextKey.of("jsc.teampeeker.licence_hint",
            "A licence is a .lic file, as on the sticks left in abandoned datacenters and offices.");
    static final TextKey LICENSED_TO = TextKey.of("jsc.teampeeker.licensed_to", "Licensed to");
    static final TextKey KIND = TextKey.of("jsc.teampeeker.kind", "Kind");
    static final TextKey VALID = TextKey.of("jsc.teampeeker.valid", "Valid");
    static final TextKey HERE = TextKey.of("jsc.teampeeker.here", "On this computer");
    static final TextKey LOADED = TextKey.of("jsc.teampeeker.loaded", "loaded, no more warnings");
    static final TextKey NOT_LOADED = TextKey.of("jsc.teampeeker.not_loaded", "no licence loaded");
    static final TextKey CLOSE = TextKey.of("jsc.teampeeker.close", "Close");
    static final TextKey LICENCES = TextKey.of("jsc.teampeeker.licences", "Licences");
    static final TextKey BANG = TextKey.of("jsc.teampeeker.bang", "!");

    /* Every TeamPeeker open, each told what its own computer's server says. */
    private static final Set<TeamPeekerApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    /* The lines a refusal has in the code's dialog, between the field and the buttons. */
    private static final int REFUSAL_LINES = 4;
    private static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "teampeeker");
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/teampeeker",
            new Colours(0xFF0E6FD8, 0xFF0A3F7A, 0xFFEAF3FD, 0xFFF3F3F3, 0xFF1C1C1C, 0xFF6E6E6E, 0xFF2E9E44,
                    0xFFF0B23A, 0xFFF0F8F0, 0xFFA8D5A8, 0xFFC42B1C, 0xFFFFFFFF));
    /* The same on a system gone dark, whose own boxes and buttons stand on this page with light words. */
    private static final Palette<Colours> DARK = Palettes.declare(JsComputers.MODID, "program/teampeeker_dark",
            new Colours(0xFF3E93EC, 0xFFA9CDF5, 0xFF1D2733, 0xFF2B2B2B, 0xFFECECEC, 0xFFA6A6A6, 0xFF6CCB7F,
                    0xFFF0B23A, 0xFF1E2E20, 0xFF3E6A44, 0xFFFF8A80, 0xFF202020));

    public TeamPeekerApp(final IHostAddress host) {
        this.host = host;
        this.dialog = new FileDialog(host, this);
        // The one thing to type is the partner's name: the keyboard is in it, and Enter peeks as the button does.
        root.focus(root.add(partner.setOnEnter(typed -> askCode())));
        this.control = root.add(new Checkbox(() -> GameText.resolve(CONTROL), () -> !files, () -> files = false))
                .setBoxSize(TeamPeekerLayout.CHECK);
        this.transfer = root.add(new Checkbox(() -> GameText.resolve(TRANSFER), () -> files, () -> files = true))
                .setBoxSize(TeamPeekerLayout.CHECK);
        this.peek = root.add(new Button(() -> GameText.resolve(PEEK), this::askCode).setPrimary(true));
        dialogFields.add(code);
        dialogFields.add(licenceFile);
        OPEN.add(this);
        /*
         * A new code, as the program opens. A window made for a monitor's face in the world is the one already open
         * drawn there: asking too, it changed the code each time the face was made, under whoever had been told it.
         */
        if (!OffscreenDesktop.drawingFace()) {
            PacketDistributor.sendToServer(new RemotePayload.PeekCodeAsk(host, true));
        }
    }

    /** What the server says of this computer's TeamPeeker, for every window open on it. */
    public static void acceptCode(final RemotePayload.PeekCode payload) {
        for (final TeamPeekerApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.host())) {
                app.mine = payload;
            }
        }
    }

    /** A File transfer started from a computer: its window opens there. */
    public static void filesStarted(final RemotePayload.PeekFiles payload) {
        DesktopRequests.openOn(payload.via(), new OpenRequest.Window(TeamPeekerFilesApp.KEY,
                () -> new TeamPeekerFilesApp(payload)));
    }

    /** TeamPeeker suspects commercial use of a session from a computer: its window says so. */
    public static void nag(final RemotePayload.Nag payload) {
        for (final TeamPeekerApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.via())) {
                app.nag = payload;
                app.nagUntil = System.currentTimeMillis() + payload.seconds() * 1000L;
                app.show(Dialog.NAG);
            }
        }
    }

    /** How loading a licence went, for the windows on that computer. */
    public static void licenceLoaded(final RemotePayload.LicenceLoaded payload) {
        for (final TeamPeekerApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.host())) {
                app.licence = payload;
                if (payload.loaded()) {
                    PacketDistributor.sendToServer(new RemotePayload.PeekCodeAsk(app.host, false));
                }
            }
        }
    }

    /** Peeks at {@code name} with {@code typed} as its code, for the client tests. */
    public void peekAt(final String name, final String typed, final boolean forFiles) {
        partner.set(name);
        files = forFiles;
        code.set(typed);
        sendPeek();
    }

    /** Asks for the code of the partner {@code name}, as Peek at partner does, for the client tests. */
    public void askCodeOf(final String name) {
        partner.set(name);
        askCode();
    }

    /** What the code's dialog holds as typed so far, for the client tests. */
    public String codeTyped() {
        return code.edit();
    }

    /** Whether the code's dialog is up saying why the last try was refused, for the client tests. */
    public boolean refusalShown() {
        return open == Dialog.CODE && !refusal.isEmpty();
    }

    /** The code this computer's TeamPeeker shows, empty before the server said, for the client tests. */
    public String codeShown() {
        return mine == null ? "" : mine.code();
    }

    /** Whether the warning of commercial use is up, for the client tests. */
    public boolean nagShown() {
        return open == Dialog.NAG;
    }

    /** Loads the licence file at {@code path}, for the client tests. */
    public void loadLicence(final String path) {
        licenceFile.set(path);
        PacketDistributor.sendToServer(new RemotePayload.LoadLicence(host, path));
    }

    @Override
    public IHostAddress via() {
        return host;
    }

    @Override
    @Nullable
    public RemoteView view() {
        return view;
    }

    /** Its remote control started: the partner's screen comes in a window of its own. */
    @Override
    public void started(final RemotePayload.Started session, final EmbeddedDesktop far) {
        final RemoteView peeking = new RemoteView(session, far);
        this.view = peeking;
        DesktopRequests.openOn(host, new OpenRequest.Window(RemoteSessionApp.PEEK_KEY,
                () -> RemoteSessionApp.peeking(peeking)));
    }

    @Override
    public void endedThere() {
        if (view != null) {
            view.endedThere();
            view = null;
            DesktopRequests.closeOn(host, RemoteSessionApp.PEEK_KEY);
        }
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
        return DesktopWindow.windowWidthFor(TeamPeekerLayout.WIDTH);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(TeamPeekerLayout.HEIGHT);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.one("dialog", () -> this.open, told -> this.open = told, Dialog.values())
                .panel("typed", this.dialogFields)
                .panel("page", this.root);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
        RemoteBar.waitNoMore(this);
        dialog.close();
    }

    @Override
    public void onRestored() {
        OPEN.add(this);
        /*
         * The code it had: the program went on running while nobody was at the screen, and a new code each time
         * somebody sat down was not the one a partner had been told.
         */
        PacketDistributor.sendToServer(new RemotePayload.PeekCodeAsk(host, false));
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        final Text refused = RemoteBar.takeRefusal(host);
        if (refused != null) {
            refusal = GameText.resolve(refused);
            if (open == Dialog.NONE) {
                // Said where the code was typed, whole and with the code still there to type again.
                show(Dialog.CODE);
            }
        }
        final Colours c = colours();
        g.fill(x, y, x + w, y + h, c.ground());
        g.fill(x, y, x + w, y + TeamPeekerLayout.MENU_H, c.bar());
        final int mid = x + TeamPeekerLayout.MID;
        final int paneBottom = y + h - TeamPeekerLayout.STATUS_H;
        g.fill(x, y + TeamPeekerLayout.PANE_Y, mid, paneBottom, c.light());
        drawLeft(g, font, c, x, y);
        drawRight(g, font, c, x, y, w);
        g.fill(x, paneBottom, x + w, y + h, c.bar());
        final int sy = paneBottom + 6;
        final boolean licensed = mine != null && !mine.licensee().isEmpty();
        final String lic = licensed ? GameText.resolve(LICENSED.with(mine.licensee())) : GameText.resolve(FREE);
        // The licence keeps the bar's right end; what is said at the left stops short of it.
        final int room = w - 2 * TeamPeekerLayout.PAD - font.width(lic) - TeamPeekerLayout.PAD;
        if (refusal.isEmpty()) {
            g.fill(x + TeamPeekerLayout.PAD, sy + 1, x + TeamPeekerLayout.PAD + 5, sy + 6, c.green());
            Draw.text(g, font, Texts.clip(font, GameText.resolve(READY.with(mine == null ? "" : mine.network())),
                    room - 8), x + TeamPeekerLayout.PAD + 8, sy, c.ink());
        } else {
            Draw.text(g, font, Texts.clip(font, refusal, room), x + TeamPeekerLayout.PAD, sy, c.red());
        }
        Draw.text(g, font, lic, x + w - TeamPeekerLayout.PAD - font.width(lic), sy, licensed ? c.green() : c.dim());
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        root.render(g, ctx);
        menus.render(g, ctx, x, y, w, h);
    }

    @Override
    public boolean modalActive() {
        return open != Dialog.NONE;
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mouseX, final int mouseY) {
        if (open == Dialog.NONE) {
            return;
        }
        asking.show(g, new UiContext(skin, font, mouseX, mouseY, 0F), TeamPeekerLayout.DIALOG_W,
                open == Dialog.LICENCE ? TeamPeekerLayout.LICENCE_H : TeamPeekerLayout.DIALOG_H, x, y, width, height);
    }

    private void drawDialog(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width,
                            final int height) {
        final Colours c = colours();
        final Font font = ctx.font();
        dialogX = x;
        dialogY = y;
        switch (open) {
            case CODE -> drawCode(g, font, c);
            case NAG -> drawNag(g, font, c);
            case LICENCE -> drawLicence(g, font, c);
            default -> {
            }
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (open != Dialog.NONE) {
            dialogClicked(mouseX, mouseY, button);
            return;
        }
        if (!menus.clicked(mouseX, mouseY, button) && root.mouseClicked(mouseX, mouseY, button)) {
            refusal = "";
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public ProgramMenus menus() {
        return menus;
    }

    @Override
    public boolean takesTyping() {
        return open == Dialog.CODE || open == Dialog.LICENCE || IDesktopApp.typingIn(root);
    }

    @Override
    public boolean charTyped(final char c) {
        return switch (open) {
            case CODE -> code.charTyped(c);
            case LICENCE -> licenceFile.charTyped(c);
            case NAG -> true;
            case NONE -> root.charTyped(c);
        };
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (open == Dialog.NONE) {
            return menus.keyPressed(key, scanCode, modifiers) || root.keyPressed(key, scanCode, modifiers);
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            show(Dialog.NONE);
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            switch (open) {
                case CODE -> sendPeek();
                case LICENCE -> loadLicence(licenceFile.edit().strip());
                default -> show(Dialog.NONE);
            }
            return true;
        }
        return switch (open) {
            case CODE -> code.keyPressed(key, scanCode, modifiers);
            case LICENCE -> licenceFile.keyPressed(key, scanCode, modifiers);
            default -> true;
        };
    }

    /* Left: this computer as partners pick it, and its code. */
    private void drawLeft(final GuiGraphics g, final Font font, final Colours c, final int x, final int y) {
        final int lx = x + TeamPeekerLayout.PAD;
        final int room = TeamPeekerLayout.MID - 2 * TeamPeekerLayout.PAD;
        big(g, font, GameText.resolve(LET_PEEK), lx, y + TeamPeekerLayout.HEADING_Y, c.dark());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(YOURS), room), lx, y + TeamPeekerLayout.YOURS_Y, c.dim());
        if (mine != null) {
            big(g, font, mine.given().isBlank() ? mine.full() : mine.given(), lx, y + TeamPeekerLayout.NAME_Y,
                    c.ink());
            Draw.text(g, font, Texts.clip(font, mine.full(), room), lx, y + TeamPeekerLayout.FULL_Y, c.dim());
            big(g, font, mine.code(), lx, y + TeamPeekerLayout.CODE_Y, c.ink());
        }
        Draw.text(g, font, GameText.resolve(CODE_LABEL), lx, y + TeamPeekerLayout.CODE_LABEL_Y, c.dim());
        final List<FormattedCharSequence> note = font.split(GameText.component(NOTE), room);
        for (int line = 0; line < note.size() && line < TeamPeekerLayout.NOTE_LINES; line++) {
            Draw.text(g, font, note.get(line), lx, y + TeamPeekerLayout.NOTE_Y + line * TeamPeekerLayout.LINE,
                    c.dim());
        }
    }

    /* Right: the partner, the two ways, and the button. */
    private void drawRight(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                           final int w) {
        final int rx = x + TeamPeekerLayout.MID + TeamPeekerLayout.PAD;
        big(g, font, GameText.resolve(PEEK_AT), rx, y + TeamPeekerLayout.HEADING_Y, c.dark());
        Draw.text(g, font, GameText.resolve(PARTNER), rx, y + TeamPeekerLayout.PARTNER_Y + 2, c.ink());
        // Quince's desktop is narrower than the window would like, and the field ends where the window does.
        partner.setBounds(x + TeamPeekerLayout.FIELD_X, y + TeamPeekerLayout.PARTNER_Y,
                Math.min(TeamPeekerLayout.FIELD_W, w - TeamPeekerLayout.FIELD_X - TeamPeekerLayout.PAD),
                TeamPeekerLayout.FIELD_H);
        final int wayW = w - TeamPeekerLayout.MID - 2 * TeamPeekerLayout.PAD;
        control.setBounds(rx, y + TeamPeekerLayout.WAY_Y, wayW, TeamPeekerLayout.CHECK + 1);
        transfer.setBounds(rx, y + TeamPeekerLayout.WAY_Y + TeamPeekerLayout.WAY_ROW, wayW,
                TeamPeekerLayout.CHECK + 1);
        peek.setBounds(rx, y + TeamPeekerLayout.PEEK_Y, wayW, TeamPeekerLayout.PEEK_H);
        peek.setEnabled(!partner.edit().isBlank());
    }

    /* The partner's code, asked before peeking. */
    private void drawCode(final GuiGraphics g, final Font font, final Colours c) {
        final int tx = dialogX + TeamPeekerLayout.DIALOG_PAD;
        big(g, font, GameText.resolve(CODE_PROMPT.with(partner.edit().strip())), tx,
                dialogY + TeamPeekerLayout.DIALOG_PAD, c.dark());
        code.setBounds(tx, dialogY + 32, TeamPeekerLayout.DIALOG_W - 2 * TeamPeekerLayout.DIALOG_PAD,
                TeamPeekerLayout.FIELD_H);
        code.render(g, new UiContext(skin, font, 0, 0, 0f));
        final int room = TeamPeekerLayout.DIALOG_W - 2 * TeamPeekerLayout.DIALOG_PAD;
        if (refusal.isEmpty()) {
            wrap(g, font, GameText.component(CODE_HINT), tx, dialogY + 50, room, c.dim(), 2);
        } else {
            // Why the last try was refused, whole: the bar at the window's foot has room for half of it.
            wrap(g, font, Component.literal(refusal), tx, dialogY + 50, room, c.red(), REFUSAL_LINES);
        }
        buttons(g, font, c, GameText.resolve(OK), GameText.resolve(CANCEL));
    }

    /* TeamPeeker's suspicion of commercial use, and how long the session has. */
    private void drawNag(final GuiGraphics g, final Font font, final Colours c) {
        final RemotePayload.Nag now = nag;
        if (now == null) {
            return;
        }
        final int mx = dialogX + TeamPeekerLayout.DIALOG_PAD;
        final int my = dialogY + TeamPeekerLayout.DIALOG_PAD;
        g.fill(mx, my, mx + TeamPeekerLayout.MARK, my + TeamPeekerLayout.MARK, c.amber());
        big(g, font, GameText.resolve(BANG), mx + 7, my + 4, c.ink());
        final int tx = dialogX + TeamPeekerLayout.DIALOG_TEXT_X;
        final int room = TeamPeekerLayout.DIALOG_W - TeamPeekerLayout.DIALOG_TEXT_X - TeamPeekerLayout.DIALOG_PAD;
        big(g, font, GameText.resolve(SUSPECTED), tx, my, c.ink());
        final long left = Math.max(0L, (nagUntil - System.currentTimeMillis() + 999L) / 1000L);
        final String with = view == null ? "" : RemoteSessionApp.named(view.session());
        wrap(g, font, Component.literal(GameText.resolve((now.server() ? SUSPECTED_SERVER : SUSPECTED_ANY)
                .with(with, left))), tx, my + 16, room, c.ink(), 4);
        Draw.text(g, font, Texts.clip(font, GameText.resolve(STOPS_IT), room), tx, my + 60, c.dim());
        buttons(g, font, c, GameText.resolve(OK), GameText.resolve(LOAD_LICENCE));
    }

    /* The licence: its file, Browse..., and what the loaded one says. */
    private void drawLicence(final GuiGraphics g, final Font font, final Colours c) {
        final int tx = dialogX + TeamPeekerLayout.DIALOG_PAD;
        final int fieldW = TeamPeekerLayout.DIALOG_W - 2 * TeamPeekerLayout.DIALOG_PAD - 62;
        Draw.text(g, font, GameText.resolve(LICENCE_FILE), tx, dialogY + TeamPeekerLayout.DIALOG_PAD + 2, c.ink());
        licenceFile.setBounds(tx, dialogY + TeamPeekerLayout.LICENCE_FIELD_Y, fieldW, TeamPeekerLayout.FIELD_H);
        licenceFile.render(g, new UiContext(skin, font, 0, 0, 0f));
        final int bx = dialogX + TeamPeekerLayout.DIALOG_W - TeamPeekerLayout.DIALOG_PAD - 58;
        skin.button(g, font, bx, dialogY + TeamPeekerLayout.LICENCE_FIELD_Y, 58, TeamPeekerLayout.FIELD_H,
                GameText.resolve(BROWSE), false, false, false);
        Draw.text(g, font, Texts.clip(font, GameText.resolve(LICENCE_HINT),
                TeamPeekerLayout.DIALOG_W - 2 * TeamPeekerLayout.DIALOG_PAD), tx,
                dialogY + TeamPeekerLayout.LICENCE_FIELD_Y + TeamPeekerLayout.FIELD_H + 4, c.dim());
        final int boxY = dialogY + TeamPeekerLayout.LICENCE_BOX_Y;
        final RemotePayload.LicenceLoaded loaded = licence;
        final boolean ok = loaded != null && loaded.loaded();
        g.fill(tx, boxY - 2, tx + TeamPeekerLayout.DIALOG_W - 2 * TeamPeekerLayout.DIALOG_PAD,
                boxY + TeamPeekerLayout.LICENCE_ROWS * TeamPeekerLayout.LICENCE_ROW + 2, ok ? c.okGround() : c.bar());
        Draw.outline(g, tx, boxY - 2, TeamPeekerLayout.DIALOG_W - 2 * TeamPeekerLayout.DIALOG_PAD,
                TeamPeekerLayout.LICENCE_ROWS * TeamPeekerLayout.LICENCE_ROW + 4, ok ? c.okEdge() : c.dim());
        if (loaded != null && !ok) {
            wrap(g, font, Component.literal(GameText.resolve(loaded.refusal())), tx + 4, boxY,
                    TeamPeekerLayout.DIALOG_W - 2 * TeamPeekerLayout.DIALOG_PAD - 8, c.red(), 4);
        } else {
            final String[][] rows = {
                {GameText.resolve(LICENSED_TO), ok ? loaded.licensee() : ""},
                {GameText.resolve(KIND), ok ? loaded.kind() : ""},
                {GameText.resolve(VALID), ok ? loaded.valid() : ""},
                {GameText.resolve(HERE), GameText.resolve(ok ? LOADED : NOT_LOADED)}};
            for (int n = 0; n < rows.length; n++) {
                final int ry = boxY + n * TeamPeekerLayout.LICENCE_ROW;
                Draw.text(g, font, rows[n][0], tx + 4, ry, c.dim());
                Draw.text(g, font, Texts.clip(font, rows[n][1],
                        TeamPeekerLayout.DIALOG_W - TeamPeekerLayout.LICENCE_KEY_W - 2 * TeamPeekerLayout.DIALOG_PAD
                        - 8), tx + TeamPeekerLayout.LICENCE_KEY_W, ry,
                        n == 3 && ok ? c.green() : c.ink());
            }
        }
        final int cx = dialogX + TeamPeekerLayout.DIALOG_W - TeamPeekerLayout.DIALOG_PAD
                - TeamPeekerLayout.DIALOG_BUTTON_W;
        final int cy = dialogY + TeamPeekerLayout.LICENCE_H - TeamPeekerLayout.DIALOG_PAD
                - TeamPeekerLayout.DIALOG_BUTTON_H + 2;
        skin.button(g, font, cx, cy, TeamPeekerLayout.DIALOG_BUTTON_W, TeamPeekerLayout.DIALOG_BUTTON_H - 2,
                GameText.resolve(CLOSE), false, false, true);
    }

    /* A click while a dialog is up: its buttons, its fields, else nothing behind it. */
    private void dialogClicked(final double mouseX, final double mouseY, final int button) {
        if (open == Dialog.LICENCE) {
            final int bx = dialogX + TeamPeekerLayout.DIALOG_W - TeamPeekerLayout.DIALOG_PAD - 58;
            final int by = dialogY + TeamPeekerLayout.LICENCE_FIELD_Y;
            if (inside(mouseX, mouseY, bx, by, 58, TeamPeekerLayout.FIELD_H)) {
                dialog.openFile(LICENCE_TITLE.text(), "", List.of(FileDialog.Filter.of(LICENCES, "lic"),
                        FileDialog.Filter.ALL), path -> loadLicence(path));
                return;
            }
            final int cx = dialogX + TeamPeekerLayout.DIALOG_W - TeamPeekerLayout.DIALOG_PAD
                    - TeamPeekerLayout.DIALOG_BUTTON_W;
            final int cy = dialogY + TeamPeekerLayout.LICENCE_H - TeamPeekerLayout.DIALOG_PAD
                    - TeamPeekerLayout.DIALOG_BUTTON_H + 2;
            if (inside(mouseX, mouseY, cx, cy, TeamPeekerLayout.DIALOG_BUTTON_W, TeamPeekerLayout.DIALOG_BUTTON_H)) {
                show(Dialog.NONE);
                return;
            }
            dialogFields.focus(licenceFile);
            licenceFile.mouseClicked(mouseX, mouseY, button);
            return;
        }
        final int first = dialogX + TeamPeekerLayout.DIALOG_W - TeamPeekerLayout.DIALOG_PAD
                - TeamPeekerLayout.DIALOG_BUTTON_W;
        final int second = first - TeamPeekerLayout.DIALOG_BUTTON_W - 6;
        final int by = dialogY + TeamPeekerLayout.DIALOG_BUTTON_Y;
        if (inside(mouseX, mouseY, first, by, TeamPeekerLayout.DIALOG_BUTTON_W, TeamPeekerLayout.DIALOG_BUTTON_H)) {
            if (open == Dialog.CODE) {
                sendPeek();
            } else {
                show(Dialog.NONE);
            }
        } else if (inside(mouseX, mouseY, second, by, TeamPeekerLayout.DIALOG_BUTTON_W,
                TeamPeekerLayout.DIALOG_BUTTON_H)) {
            show(open == Dialog.NAG ? Dialog.LICENCE : Dialog.NONE);
        } else if (open == Dialog.CODE) {
            dialogFields.focus(code);
            code.mouseClicked(mouseX, mouseY, button);
        }
    }

    /* TeamPeeker's colours, light or dark as the system is. */
    private Colours colours() {
        return (skin.isDark() ? DARK : PALETTE).get();
    }

    /* Peek at partner: the partner's code is asked first. */
    private void askCode() {
        if (partner.edit().isBlank()) {
            return;
        }
        code.set("");
        refusal = "";
        show(Dialog.CODE);
    }

    /* Puts a dialog up, or none: the one with a field to fill opens with the keyboard in it. */
    private void show(final Dialog next) {
        open = next;
        dialogFields.focus(next == Dialog.CODE ? code : next == Dialog.LICENCE ? licenceFile : null);
    }

    private void sendPeek() {
        // A code is six digits: with none typed there is nothing to ask the partner, and the dialog stays.
        if (open == Dialog.CODE && code.edit().isBlank()) {
            return;
        }
        show(Dialog.NONE);
        refusal = "";
        if (!files) {
            RemoteBar.awaitIn(this);
        }
        PacketDistributor.sendToServer(new RemotePayload.Peek(host, partner.edit().strip(), code.edit().strip(),
                files));
    }

    /* Two buttons at the dialog's foot, the first on the right. */
    private void buttons(final GuiGraphics g, final Font font, final Colours c, final String first,
                         final String second) {
        final int fx = dialogX + TeamPeekerLayout.DIALOG_W - TeamPeekerLayout.DIALOG_PAD
                - TeamPeekerLayout.DIALOG_BUTTON_W;
        final int by = dialogY + TeamPeekerLayout.DIALOG_BUTTON_Y;
        skin.button(g, font, fx, by, TeamPeekerLayout.DIALOG_BUTTON_W, TeamPeekerLayout.DIALOG_BUTTON_H, first, false,
                false, true);
        skin.button(g, font, fx - TeamPeekerLayout.DIALOG_BUTTON_W - 6, by, TeamPeekerLayout.DIALOG_BUTTON_W,
                TeamPeekerLayout.DIALOG_BUTTON_H, second, false, false, false);
    }

    private static boolean inside(final double mx, final double my, final int x, final int y, final int w,
                                  final int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /* Words a third bigger, as TeamPeeker's headings, the computer's name and its code. */
    private static void big(final GuiGraphics g, final Font font, final String words, final int x, final int y,
                            final int colour) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(TeamPeekerLayout.BIG, TeamPeekerLayout.BIG, 1);
        Draw.text(g, font, words, 0, 0, colour);
        g.pose().popPose();
    }

    private static void wrap(final GuiGraphics g, final Font font, final Component words, final int x, final int y,
                             final int width, final int colour, final int lines) {
        final List<FormattedCharSequence> split = font.split(words, width);
        for (int line = 0; line < split.size() && line < lines; line++) {
            Draw.text(g, font, split.get(line), x, y + line * TeamPeekerLayout.LINE, colour);
        }
    }

    /** The dialog up over the window, if any. */
    private enum Dialog {
        NONE,
        CODE,
        NAG,
        LICENCE
    }

    /**
     * TeamPeeker's colours: its blue and its dark blue, the left pane's light, the bars, the ink and the dim ink,
     * the green of a good state, the amber of the warning, the licence box's ground and edge, the red of a
     * refusal, and the window's ground.
     */
    private record Colours(int blue, int dark, int light, int bar, int ink, int dim, int green, int amber,
                           int okGround, int okEdge, int red, int ground) {
    }
}
