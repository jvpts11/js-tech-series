/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.web.BrowserApp;
import dev.jstech.computers.client.os.web.BrowserKind;
import dev.jstech.computers.gui.layout.SiteSetupLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.ReadySiteSetup;
import dev.jstech.computers.operation.payload.network.SiteSetupPayload;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.sigma.blazar.ReadySite;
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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A ready-made website's Setup (computers/docs/design/internet.md), run on the server the site goes on: a wizard page
 * that says where the site will answer, its port and its folder, and asks whether it runs as a service and comes with
 * its sample content; Install sends it to the server, which writes, builds and starts it; the last page gives the
 * address the site answers at, what was set up, and opens it in the computer's browser.
 */
@TextHolder
@PaletteHolder
public final class SiteSetupApp implements IDesktopApp {

    private final IHostAddress host;
    private final ReadySite site;
    private final Panel root = new Panel();
    private final TextField port = new TextField(5);
    private final TextField folder = new TextField(96);
    private final Checkbox serviceBox;
    private final Checkbox sampleBox;
    private final Checkbox openBox;
    private final Button back;
    private final Button install;
    private final Button cancel;
    private final Button finish;
    private OsSkin skin = OsSkin.fallback();
    private Page page = Page.FORM;
    private String address = "";
    private boolean service = true;
    private boolean sample = true;
    private boolean open = true;
    /* Where the last page's address was drawn: a click on it opens the browser there. */
    private int[] linkAt;
    @Nullable
    private SiteSetupPayload.Result result;
    @Nullable
    private BrowserKind browser;

    static final TextKey TITLE = TextKey.of("jsc.site_setup.title", "%s Setup");
    static final TextKey WHERE = TextKey.of("jsc.site_setup.where", "Where the %s answers");
    static final TextKey PUTS = TextKey.of("jsc.site_setup.puts",
            "Setup puts the site on this server and starts it at once.");
    static final TextKey ADDRESS = TextKey.of("jsc.site_setup.address", "Address");
    static final TextKey PORT = TextKey.of("jsc.site_setup.port", "Port");
    static final TextKey FOLDER = TextKey.of("jsc.site_setup.folder", "Folder");
    static final TextKey SERVICE = TextKey.of("jsc.site_setup.service",
            "Run it as a service (starts with the server)");
    static final TextKey SAMPLE = TextKey.of("jsc.site_setup.sample", "Put in the sample content (%s) to edit");
    static final TextKey NOTE = TextKey.of("jsc.site_setup.note",
            "The address is the server's name on the network unless the network's DNS gives the site a name of its"
                    + " own (Network Manager, Addressing, DNS).");
    static final TextKey NO_ADDRESS = TextKey.of("jsc.site_setup.no_address", "(this server is on no network)");
    static final TextKey WORKING = TextKey.of("jsc.site_setup.working", "Putting the %s on this server...");
    static final TextKey UP = TextKey.of("jsc.site_setup.up", "The %s is up");
    static final TextKey FINISHED = TextKey.of("jsc.site_setup.finished", "Setup finished. The site answers now:");
    static final TextKey NOT_UP = TextKey.of("jsc.site_setup.not_up", "The %s is not up");
    static final TextKey STOPPED = TextKey.of("jsc.site_setup.stopped", "Setup stopped. What it did:");
    static final TextKey SERVICE_KEY = TextKey.of("jsc.site_setup.service_key", "Service");
    static final TextKey CONTENT_KEY = TextKey.of("jsc.site_setup.content_key", "Content");
    static final TextKey EDIT_KEY = TextKey.of("jsc.site_setup.edit_key", "Edit it");
    static final TextKey AS_SERVICE = TextKey.of("jsc.site_setup.as_service",
            "%s (%s), running, starts with the server");
    static final TextKey ONCE = TextKey.of("jsc.site_setup.once", "%s (%s), running, stops with the server");
    static final TextKey NO_SAMPLE = TextKey.of("jsc.site_setup.no_sample", "None: its pages start empty, to fill");
    static final TextKey EDIT_FRAMES = TextKey.of("jsc.site_setup.edit_frames",
            "in Notepad, or as a Blazar project in Virtual Studio");
    static final TextKey EDIT_LINUX = TextKey.of("jsc.site_setup.edit_linux",
            "in a text editor, or as a Blazar project in Virtual Studio");
    static final TextKey OPEN = TextKey.of("jsc.site_setup.open", "Open the %s in %s");
    static final TextKey BACK = TextKey.of("jsc.site_setup.back", "< Back");
    static final TextKey INSTALL = TextKey.of("jsc.site_setup.install", "Install");
    static final TextKey CANCEL = TextKey.of("jsc.site_setup.cancel", "Cancel");
    static final TextKey FINISH = TextKey.of("jsc.site_setup.finish", "Finish");
    /* What each site is called in a sentence. */
    static final TextKey NOUN_HOMEPAGE = TextKey.of("jsc.site_setup.noun.homepage", "home page");
    static final TextKey NOUN_PORTAL = TextKey.of("jsc.site_setup.noun.portal", "portal");
    static final TextKey NOUN_BOARD = TextKey.of("jsc.site_setup.noun.board", "board");
    static final TextKey NOUN_BLOG = TextKey.of("jsc.site_setup.noun.blog", "blog");
    static final TextKey NOUN_WIKI = TextKey.of("jsc.site_setup.noun.wiki", "wiki");
    static final TextKey NOUN_SUPPLY = TextKey.of("jsc.site_setup.noun.supply", "shop");
    static final TextKey NOUN_STATUS = TextKey.of("jsc.site_setup.noun.status", "dashboard");
    static final TextKey NOUN_MIRROR_PAGE = TextKey.of("jsc.site_setup.noun.mirror_page", "front page");
    static final TextKey NOUN_TOP500 = TextKey.of("jsc.site_setup.noun.top500", "list");
    /* What each site's sample content is, for its choice; the shop and the dashboard read the network live. */
    static final TextKey SAMPLE_HOMEPAGE = TextKey.of("jsc.site_setup.sample.homepage", "a guestbook's first entries");
    static final TextKey SAMPLE_PORTAL = TextKey.of("jsc.site_setup.sample.portal", "news, links, the weather");
    static final TextKey SAMPLE_BOARD = TextKey.of("jsc.site_setup.sample.board", "forums, members, two threads");
    static final TextKey SAMPLE_BLOG = TextKey.of("jsc.site_setup.sample.blog", "three posts");
    static final TextKey SAMPLE_WIKI = TextKey.of("jsc.site_setup.sample.wiki", "four pages");
    static final TextKey SAMPLE_SUPPLY = TextKey.of("jsc.site_setup.sample.supply",
            "none, it reads the network's stock");
    static final TextKey SAMPLE_STATUS = TextKey.of("jsc.site_setup.sample.status", "none, it reads the network live");
    static final TextKey SAMPLE_MIRROR_PAGE = TextKey.of("jsc.site_setup.sample.mirror_page",
            "none, it reads the mirror live");
    static final TextKey SAMPLE_TOP500 = TextKey.of("jsc.site_setup.sample.top500",
            "none, it reads the server's supercomputers live");
    /* What each site came with, as the last page says it, its counts in order. */
    static final TextKey CONTENT_HOMEPAGE = TextKey.of("jsc.site_setup.content.homepage",
            "%s guestbook entries and a hit counter, to edit");
    static final TextKey CONTENT_PORTAL = TextKey.of("jsc.site_setup.content.portal",
            "%s news items, %s links and the weather, to edit");
    static final TextKey CONTENT_BOARD = TextKey.of("jsc.site_setup.content.board",
            "%s forums and %s members, to edit");
    static final TextKey CONTENT_BLOG = TextKey.of("jsc.site_setup.content.blog",
            "%s posts with their comments, to edit");
    static final TextKey CONTENT_WIKI = TextKey.of("jsc.site_setup.content.wiki",
            "%s pages with their history, to edit");
    static final TextKey CONTENT_SUPPLY = TextKey.of("jsc.site_setup.content.supply",
            "The network's stock, live, and the orders made");
    static final TextKey CONTENT_STATUS = TextKey.of("jsc.site_setup.content.status",
            "The network's machines and Operations, live");
    static final TextKey CONTENT_MIRROR_PAGE = TextKey.of("jsc.site_setup.content.mirror_page",
            "What this server's mirror holds, live");
    static final TextKey CONTENT_TOP500 = TextKey.of("jsc.site_setup.content.top500",
            "The server's supercomputers ranked by LINPACK, live");

    private static final int DEFAULT_PORT = 80;
    private static final int RESULT_LINES = 9;
    private static final float TITLE_SCALE = 1.5f;
    private static final ResourceLocation SETUP_ICON = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "setup");
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/site_setup",
            new Colours(0xFFFFFFFF, 0xFFACA899, 0xFF000000, 0xFF404040, 0xFF0000EE, 0xFFC42B1C));
    /* The Setups open now, which the server's answers come back to. */
    private static final List<SiteSetupApp> OPEN_SETUPS = new ArrayList<>();

    public SiteSetupApp(final IHostAddress host, final ReadySite site) {
        this.host = host;
        this.site = site;
        this.port.set(String.valueOf(DEFAULT_PORT));
        this.folder.set(ReadySiteSetup.defaultFolder(site, ActiveDesktop.platform() == Platform.LINUX));
        root.add(port);
        root.add(folder);
        this.serviceBox = root.add(new Checkbox(() -> GameText.resolve(SERVICE), () -> service,
                () -> service = !service));
        this.sampleBox = root.add(new Checkbox(this::sampleText, () -> sample, () -> sample = !sample));
        this.openBox = root.add(new Checkbox(this::openText, () -> open, () -> open = !open));
        this.back = root.add(new Button(() -> GameText.resolve(BACK), this::back));
        this.install = root.add(new Button(() -> GameText.resolve(INSTALL), this::install).setPrimary(true));
        this.cancel = root.add(new Button(() -> GameText.resolve(CANCEL), () -> ActiveDesktop.closeWindowFor(this)));
        this.finish = root.add(new Button(() -> GameText.resolve(FINISH), this::finish).setPrimary(true));
        for (final BrowserKind kind : BrowserKind.values()) {
            if (browser == null && ActiveDesktop.launches(keyOf(kind))) {
                browser = kind;
            }
        }
        OPEN_SETUPS.add(this);
        PacketDistributor.sendToServer(new SiteSetupPayload.AddressRequest(host));
    }

    /** The address the server answers at came: the first page shows it. */
    public static void acceptAddress(final SiteSetupPayload.Address payload) {
        for (final SiteSetupApp setup : OPEN_SETUPS) {
            if (setup.host.equals(payload.hostPos())) {
                setup.address = payload.name();
            }
        }
    }

    /** What the server did with the site: the last page, or what stopped it. */
    public static void acceptResult(final SiteSetupPayload.Result payload) {
        for (final SiteSetupApp setup : OPEN_SETUPS) {
            if (setup.host.equals(payload.hostPos()) && setup.page == Page.WORKING) {
                setup.result = payload;
                if (!payload.address().isEmpty()) {
                    setup.address = payload.address();
                }
                setup.page = payload.ok() ? Page.DONE : Page.STOPPED;
            }
        }
    }

    /** The page the wizard shows, for the client tests. */
    public Page page() {
        return page;
    }

    /** Presses Install, for the client tests. */
    public void pressInstall() {
        install();
    }

    /** The address the site answers at, as the last page writes it. */
    public String link() {
        final int typed = portNumber();
        return "http://" + address + (typed == DEFAULT_PORT ? "" : ":" + typed) + "/";
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE.with(siteName()));
    }

    @Override
    public ResourceLocation iconId() {
        return SETUP_ICON;
    }

    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(SiteSetupLayout.WIDTH);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(SiteSetupLayout.HEIGHT);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.on("service", () -> this.service, told -> this.service = told)
                .on("sample", () -> this.sample, told -> this.sample = told)
                .on("open", () -> this.open, told -> this.open = told)
                .panel("form", this.root);
    }

    @Override
    public void onClosed() {
        OPEN_SETUPS.remove(this);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        final Colours colours = PALETTE.get();
        skin.panel(g, x, y, width, height);
        g.fill(x, y, x + width, y + SiteSetupLayout.BAND_H, colours.band());
        g.fill(x, y + SiteSetupLayout.BAND_H, x + width, y + SiteSetupLayout.BAND_H + 1, colours.rule());
        ProgramIcons.draw(g, x + SiteSetupLayout.LOGO_X, y + SiteSetupLayout.LOGO_Y, SiteSetupLayout.LOGO,
                SiteSetupLayout.LOGO, browser == null ? SETUP_ICON
                        : ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, browser.program()),
                skin.iconSet());
        final String noun = GameText.resolve(nounOf(site));
        final String headline = GameText.resolve(switch (page) {
            case FORM, WORKING -> WHERE.with(noun);
            case DONE -> UP.with(noun);
            case STOPPED -> NOT_UP.with(noun);
        });
        final String line = GameText.resolve(switch (page) {
            case FORM -> PUTS.text();
            case WORKING -> WORKING.with(noun);
            case DONE -> FINISHED.text();
            case STOPPED -> STOPPED.text();
        });
        Draw.text(g, font, headline, x + SiteSetupLayout.PAD, y + SiteSetupLayout.TITLE_Y, colours.ink(),
                colours.band(), TITLE_SCALE);
        Draw.text(g, font, font.plainSubstrByWidth(line, SiteSetupLayout.LOGO_X - SiteSetupLayout.LINE_X - 4),
                x + SiteSetupLayout.LINE_X, y + SiteSetupLayout.LINE_Y, colours.ink(), colours.band());
        final boolean form = page == Page.FORM || page == Page.WORKING;
        port.setVisible(form);
        folder.setVisible(form);
        serviceBox.setVisible(form);
        sampleBox.setVisible(form && !site.sampleCounts().isEmpty());
        openBox.setVisible(page == Page.DONE && browser != null);
        back.setVisible(page != Page.DONE);
        install.setVisible(form);
        cancel.setVisible(page != Page.DONE);
        finish.setVisible(page == Page.DONE);
        back.setEnabled(page == Page.STOPPED);
        install.setEnabled(page == Page.FORM && portNumber() > 0 && !folder.edit().isBlank());
        cancel.setEnabled(page != Page.WORKING);
        if (form) {
            drawForm(g, font, x, y);
        } else if (page == Page.DONE) {
            drawDone(g, font, x, y);
        } else {
            drawStopped(g, font, x, y);
        }
        final int foot = y + SiteSetupLayout.footY(height);
        g.fill(x + SiteSetupLayout.PAD, foot, x + width - SiteSetupLayout.PAD, foot + 1, colours.rule());
        placeButtons(x, y + SiteSetupLayout.buttonY(height));
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final int[] at = linkAt;
        if (page == Page.DONE && at != null && mouseX >= at[0] && mouseX < at[0] + at[2] && mouseY >= at[1]
                && mouseY < at[1] + at[3]) {
            visit();
            return;
        }
        root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean takesTyping() {
        return page == Page.FORM && IDesktopApp.typingIn(root);
    }

    @Override
    public boolean charTyped(final char c) {
        return page == Page.FORM && root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return page == Page.FORM && root.keyPressed(key, scanCode, modifiers);
    }

    /** The pages of the wizard: the form, the wait while the server works, the site up, or what stopped it. */
    public enum Page {
        FORM,
        WORKING,
        DONE,
        STOPPED
    }

    private void drawForm(final GuiGraphics g, final Font font, final int x, final int y) {
        final TextKey[] labels = {ADDRESS, PORT, FOLDER};
        for (int row = 0; row < SiteSetupLayout.ROWS; row++) {
            Draw.text(g, font, GameText.resolve(labels[row]), x + SiteSetupLayout.LABEL_X,
                    y + SiteSetupLayout.rowY(row) + 3, skin.text());
        }
        final int fx = x + SiteSetupLayout.FIELD_X;
        final int ay = y + SiteSetupLayout.rowY(SiteSetupLayout.ADDRESS);
        skin.field(g, fx, ay, SiteSetupLayout.FIELD_W, SiteSetupLayout.FIELD_H, false);
        final String shown = address.isEmpty() ? GameText.resolve(NO_ADDRESS) : link();
        Draw.text(g, font, font.plainSubstrByWidth(shown, SiteSetupLayout.FIELD_W - 6), fx + 3, ay + 3, skin.text());
        port.setBounds(fx, y + SiteSetupLayout.rowY(SiteSetupLayout.PORT), SiteSetupLayout.PORT_W,
                SiteSetupLayout.FIELD_H);
        folder.setBounds(fx, y + SiteSetupLayout.rowY(SiteSetupLayout.FOLDER), SiteSetupLayout.FIELD_W,
                SiteSetupLayout.FIELD_H);
        final int choiceW = SiteSetupLayout.WIDTH - 2 * SiteSetupLayout.LABEL_X;
        serviceBox.setBounds(x + SiteSetupLayout.LABEL_X, y + SiteSetupLayout.choiceY(0), choiceW,
                SiteSetupLayout.BOX + 2);
        sampleBox.setBounds(x + SiteSetupLayout.LABEL_X, y + SiteSetupLayout.choiceY(1), choiceW,
                SiteSetupLayout.BOX + 2);
        final List<FormattedCharSequence> note = font.split(GameText.component(NOTE), SiteSetupLayout.NOTE_W);
        for (int line = 0; line < note.size() && line < SiteSetupLayout.NOTE_LINES; line++) {
            Draw.text(g, font, note.get(line), x + SiteSetupLayout.LABEL_X,
                    y + SiteSetupLayout.NOTE_Y + line * SiteSetupLayout.NOTE_LINE, PALETTE.get().dim());
        }
    }

    private void drawDone(final GuiGraphics g, final Font font, final int x, final int y) {
        final Colours colours = PALETTE.get();
        final String link = link();
        final int lx = x + SiteSetupLayout.FACT_KEY_X;
        final int ly = y + SiteSetupLayout.LINK_Y;
        Draw.text(g, font, link, lx, ly, colours.link(), skin.panelBg(), TITLE_SCALE);
        final int linkW = (int) (font.width(link) * TITLE_SCALE);
        g.fill(lx, ly + 13, lx + linkW, ly + 14, colours.link());
        linkAt = new int[] {lx, ly, linkW, 14};
        final String name = siteName();
        final String[][] facts = {
            {GameText.resolve(SERVICE_KEY), GameText.resolve((service ? AS_SERVICE : ONCE).with(name, site.pack()))},
            {GameText.resolve(CONTENT_KEY), contentText()},
            {GameText.resolve(EDIT_KEY), GameText.resolve(ActiveDesktop.platform() == Platform.LINUX ? EDIT_LINUX
                    : EDIT_FRAMES)}};
        final int valueW = SiteSetupLayout.WIDTH - SiteSetupLayout.FACT_VALUE_X - SiteSetupLayout.PAD;
        for (int row = 0; row < facts.length; row++) {
            final int fy = y + SiteSetupLayout.FACTS_Y + row * SiteSetupLayout.FACT;
            Draw.text(g, font, facts[row][0], lx, fy, colours.dim());
            // One too long for the row is written smaller rather than cut.
            if (font.width(facts[row][1]) > valueW) {
                Texts.small(g, font, Texts.clip(font, facts[row][1], Texts.smallFits(valueW)),
                        x + SiteSetupLayout.FACT_VALUE_X, fy + 1, skin.text());
            } else {
                Draw.text(g, font, facts[row][1], x + SiteSetupLayout.FACT_VALUE_X, fy, skin.text());
            }
        }
        openBox.setBounds(lx, y + SiteSetupLayout.OPEN_Y, SiteSetupLayout.WIDTH - 2 * SiteSetupLayout.FACT_KEY_X,
                SiteSetupLayout.BOX + 2);
    }

    private void drawStopped(final GuiGraphics g, final Font font, final int x, final int y) {
        if (result == null) {
            return;
        }
        final List<Text> lines = result.lines();
        final int w = SiteSetupLayout.WIDTH - 2 * SiteSetupLayout.LABEL_X;
        for (int i = 0; i < lines.size() && i < RESULT_LINES; i++) {
            final boolean last = i == lines.size() - 1;
            Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(lines.get(i)), w),
                    x + SiteSetupLayout.LABEL_X, y + SiteSetupLayout.ROWS_Y + i * SiteSetupLayout.NOTE_LINE,
                    last ? PALETTE.get().failed() : skin.text());
        }
    }

    private void placeButtons(final int x, final int by) {
        final int w = SiteSetupLayout.BUTTON_W;
        final int h = SiteSetupLayout.BUTTON_H;
        finish.setBounds(x + SiteSetupLayout.buttonX(0), by, w, h);
        cancel.setBounds(x + SiteSetupLayout.buttonX(0), by, w, h);
        install.setBounds(x + SiteSetupLayout.buttonX(1), by, w, h);
        back.setBounds(x + SiteSetupLayout.buttonX(page == Page.STOPPED ? 1 : 2), by, w, h);
    }

    private void install() {
        final int typed = portNumber();
        if (page != Page.FORM || typed <= 0 || folder.edit().isBlank()) {
            return;
        }
        page = Page.WORKING;
        PacketDistributor.sendToServer(new SiteSetupPayload(host, site.pack(), siteName(), typed,
                folder.edit().strip(), service, sample && !site.sampleCounts().isEmpty()));
    }

    private void back() {
        if (page == Page.STOPPED) {
            page = Page.FORM;
            result = null;
        }
    }

    private void finish() {
        if (open) {
            visit();
        }
        ActiveDesktop.closeWindowFor(this);
    }

    /* Opens this desktop's browser on the site, as the last page's address does on a click and Finish once asked. */
    private void visit() {
        if (browser != null) {
            final BrowserApp app = new BrowserApp(host, browser);
            app.engine().go(link());
            ActiveDesktop.openApp(keyOf(browser), app);
        }
    }

    /* The key a browser's launcher and its windows go by. */
    private static String keyOf(final BrowserKind kind) {
        return JsComputers.MODID + ":" + kind.program();
    }

    /* The port typed, or 0 while what is typed is no port. */
    private int portNumber() {
        try {
            final int typed = Integer.parseInt(port.edit().strip());
            return typed >= 1 && typed <= 65_535 ? typed : 0;
        } catch (final NumberFormatException notANumber) {
            return 0;
        }
    }

    /* The site's name as this desktop's menu gives it, else as its program is called. */
    private String siteName() {
        final String label = ActiveDesktop.programLabel(site.program());
        if (!label.isEmpty()) {
            return label;
        }
        final ProgramSpec spec = OsRegistry.getProgram(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                site.program()));
        return spec == null ? site.pack() : spec.displayName();
    }

    private String sampleText() {
        return GameText.resolve(SAMPLE.with(GameText.resolve(sampleOf(site))));
    }

    private String openText() {
        return browser == null ? "" : GameText.resolve(OPEN.with(GameText.resolve(nounOf(site)),
                ActiveDesktop.programLabel(browser.program())));
    }

    private String contentText() {
        if (!sample && !site.sampleCounts().isEmpty()) {
            return GameText.resolve(NO_SAMPLE);
        }
        return GameText.resolve(contentOf(site).with(site.sampleCounts().toArray()));
    }

    /* What {@code site} is called in a sentence. */
    private static TextKey nounOf(final ReadySite site) {
        return switch (site) {
            case HOMEPAGE -> NOUN_HOMEPAGE;
            case PORTAL -> NOUN_PORTAL;
            case BOARD -> NOUN_BOARD;
            case BLOG -> NOUN_BLOG;
            case WIKI -> NOUN_WIKI;
            case SUPPLY -> NOUN_SUPPLY;
            case STATUS -> NOUN_STATUS;
            case MIRROR_PAGE -> NOUN_MIRROR_PAGE;
            case TOP500 -> NOUN_TOP500;
        };
    }

    /* What {@code site}'s sample content is, for its choice. */
    private static TextKey sampleOf(final ReadySite site) {
        return switch (site) {
            case HOMEPAGE -> SAMPLE_HOMEPAGE;
            case PORTAL -> SAMPLE_PORTAL;
            case BOARD -> SAMPLE_BOARD;
            case BLOG -> SAMPLE_BLOG;
            case WIKI -> SAMPLE_WIKI;
            case SUPPLY -> SAMPLE_SUPPLY;
            case STATUS -> SAMPLE_STATUS;
            case MIRROR_PAGE -> SAMPLE_MIRROR_PAGE;
            case TOP500 -> SAMPLE_TOP500;
        };
    }

    /* What {@code site} came with, as the last page says it, its counts in order. */
    private static TextKey contentOf(final ReadySite site) {
        return switch (site) {
            case HOMEPAGE -> CONTENT_HOMEPAGE;
            case PORTAL -> CONTENT_PORTAL;
            case BOARD -> CONTENT_BOARD;
            case BLOG -> CONTENT_BLOG;
            case WIKI -> CONTENT_WIKI;
            case SUPPLY -> CONTENT_SUPPLY;
            case STATUS -> CONTENT_STATUS;
            case MIRROR_PAGE -> CONTENT_MIRROR_PAGE;
            case TOP500 -> CONTENT_TOP500;
        };
    }

    /**
     * The wizard's colours: the white band of its page and the rule under it, its ink there, its dim lines, the
     * address the site answers at, and the line that says what stopped it.
     */
    private record Colours(int band, int rule, int ink, int dim, int link, int failed) {
    }
}
