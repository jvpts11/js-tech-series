/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.SeismicViewerLayout.BAR_H;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.BUTTON_H;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.BUTTON_W;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.FACTS_ROW0;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.FACT_VALUE_X;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.FOUND_PITCH;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.FOUND_ROW0;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.FOUND_TEXT_X;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.HEADER_H;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.HEADER_TEXT;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.IMAGING_BAR_W;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.LEFT;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.NOTE_PITCH;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.OPEN_BUTTON_W;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.OPEN_CANCEL_X;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.OPEN_COLUMNS;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.OPEN_HEADER;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.OPEN_OK_X;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.OPEN_ROW0;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.OPEN_TITLE_H;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.OPEN_W;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.OPEN_X;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.OPEN_Y;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ORES_COLUMNS;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ORES_HEADER;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ORES_NAME_DX;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ORES_ROW0;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ORES_SURE_W;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ORE_BUTTON_DY;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ORE_BUTTON_STEP;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ORE_BUTTON_W;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.PANEL_TITLE_Y;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.ROW_PITCH;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.STATUS_H;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.SWATCH;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.VIEWS_COLUMNS;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.VIEW_Y;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.buttonX;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.buttonsY;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.columns;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.factPitch;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.foundNotesY;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.foundRows;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.len;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.openButtonsY;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.openH;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.openNoteY;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.openRows;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.oresRows;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.panelX;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.right;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.row;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.surveyLine;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.viewH;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.viewNotes;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.viewRow;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.viewRows;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.viewW;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.viewsHeaderY;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.viewsTitleY;
import static dev.jstech.computers.gui.layout.SeismicViewerLayout.y;

import dev.jstech.computers.gui.layout.SeismicViewerLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.SaveFilePayload;
import dev.jstech.computers.operation.payload.SupercomputerAppPayload;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.supercomputer.AnswerText;
import dev.jstech.computers.operation.payload.supercomputer.SeismicAnswers;
import dev.jstech.computers.seismic.SeismicViewFile;
import dev.jstech.computers.seismic.SurveyView;
import dev.jstech.computers.supercomputer.SupercomputerTexts;
import dev.jstech.computers.weather.WeatherDays;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Seismic Viewer (computers/docs/design/servers-and-racks.md): it opens a survey station of the network by the
 * name it goes by and shows its last survey: the volume in 3D, the slices of the ground, the ore bodies, and the
 * survey's facts with the views saved of it; a view saves to a {@code .svw} file and opens again, and the slice's
 * map is printed on a map item.
 */
public final class SeismicViewerApp implements IDesktopApp, SupercomputerApps.IWindow, CodeFileReplies.IReader {

    private final IHostAddress host;
    private final int window;
    private final Panel root = new Panel();
    private final TabStrip tabs;
    private final FileDialog files;
    private final SeismicVolume volume = new SeismicVolume();
    private final SeismicSlices slices = new SeismicSlices();
    private final Set<String> hidden = new LinkedHashSet<>();
    private final List<String[]> views = new ArrayList<>();
    private final List<Hit> hits = new ArrayList<>();
    private final Every refresh = new Every(REFRESH_MS);
    private final CutWords cut = new CutWords();
    private final DrawnDialog stationBox = new DrawnDialog(() -> GameText.resolve(SeismicViewerTexts.OPEN_TITLE),
            () -> this.opening, this::openDialog, () -> this.opening = false);
    @Nullable
    private SupercomputerAppReplyPayload stations;
    @Nullable
    private SupercomputerAppReplyPayload shell;
    @Nullable
    private SurveyView survey;
    private boolean opening = true;
    private int pickedStation;
    private int stationScroll;
    /* Why the station picked did not open; empty until Open is pressed on one with nothing to open. */
    private Text openNote = Text.EMPTY;
    /* The survey its ores were last counted of, and how many blocks of each kind. */
    @Nullable
    private SurveyView countedOf;
    private int[] counted = new int[0];
    private String station = "";
    private int surveyId;
    private String network = "";
    private int tab;
    private int depth = Integer.MIN_VALUE;
    private int sideAt = Integer.MIN_VALUE;
    private int chosenBody;
    private int scroll;
    private String viewFile = "";
    private String note = "";
    private long noteUntil;
    private int lastX;
    private int lastY;
    private int contentW = SeismicViewerLayout.WIDTH;
    private int contentH = SeismicViewerLayout.HEIGHT;
    private int lastMouseX;
    private int lastMouseY;
    private OsSkin skin = OsSkin.fallback();

    private static final long REFRESH_MS = 3000L;
    /* The widest line of a tooltip before it breaks. */
    private static final int TIP_W = 240;
    private static final long NOTE_MS = 5000L;
    private static final int VOLUME = 0;
    private static final int SLICES = 1;
    private static final int ORES = 2;
    private static final int SURVEY = 3;
    /* A slice's band for its map: four blocks over and under its height. */
    private static final int BAND = 4;
    private static final int MOST_VIEWS = 12;
    private static final int TICKS_PER_SECOND = 20;
    private static final String CELL = "|";

    public SeismicViewerApp(final IHostAddress host) {
        this.host = host;
        this.window = SupercomputerApps.open(this);
        this.files = new FileDialog(host, this);
        tabs = root.add(new TabStrip(List.of(GameText.resolve(SeismicViewerTexts.VOLUME),
                GameText.resolve(SeismicViewerTexts.SLICES), GameText.resolve(SeismicViewerTexts.ORES),
                GameText.resolve(SeismicViewerTexts.SURVEY))).fitToLabels(16).setOnSelect(index -> {
                    tab = index;
                    scroll = 0;
                }));
        root.add(volume.view());
        ask(SeismicAnswers.STATIONS, "");
    }

    @Override
    public String title() {
        return station.isEmpty() ? GameText.resolve(SeismicViewerTexts.TITLE)
                : GameText.resolve(SeismicViewerTexts.TITLE_OF.with(station));
    }

    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(SeismicViewerLayout.WIDTH);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(SeismicViewerLayout.HEIGHT);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public int window() {
        return window;
    }

    @Override
    public int app() {
        return SupercomputerAppPayload.SEISMIC;
    }

    @Override
    public void accept(final SupercomputerAppReplyPayload reply) {
        switch (reply.action()) {
            case SeismicAnswers.STATIONS -> stations = reply;
            case SeismicAnswers.SURVEY -> SurveyView.read(reply.rows(), reply.numbers()).ifPresent(this::took);
            case SeismicAnswers.SLICE -> slices.accept(reply);
            case SeismicAnswers.SHELL -> shell = reply.ok() ? reply : null;
            // A refusal is the printer's own: none joined to this computer, or one whose queue is full.
            case SeismicAnswers.MAP -> say(reply.ok() || reply.rows().isEmpty()
                    ? GameText.resolve(reply.ok() ? SeismicViewerTexts.EXPORTED.with(mapTitle())
                            : SeismicViewerTexts.NO_PRINTER.text())
                    : GameText.resolve(AnswerText.read(reply.rows().getFirst())));
            case SeismicAnswers.MARK -> say(GameText.resolve(SeismicViewerTexts.MARKED.with(
                    reply.rows().isEmpty() ? "" : reply.rows().getFirst())));
            default -> {
            }
        }
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        contentW = width;
        contentH = height;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        askAgain();
        hits.clear();
        cut.clear();
        g.fill(x, y, x + width, y + height, skin.windowBg());
        TabbedWindowLook.tabRow(g, skin, x, y, width);
        TabbedWindowLook.placeTabs(tabs, x, y, width);
        tabs.setSelected(tab);
        volume.view().setVisible(false);
        final SurveyView s = survey;
        if (s == null) {
            g.fill(x + LEFT, y + VIEW_Y, x + right(width), y + buttonsY(height) + BUTTON_H, Tones.of(skin).ground());
            nothingOpen(g, font, x, y);
        } else {
            switch (tab) {
                case SLICES -> slices.render(g, font, x, y, width, height, s, depth, sideAt, hidden, skin, cut);
                case ORES -> ores(g, font, x, y, s);
                case SURVEY -> facts(g, font, x, y, s);
                default -> volumeTab(g, font, x, y, s);
            }
            bottomButtons(g, font, x, y);
        }
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        root.render(g, ctx);
        if (opening) {
            // What the window under it has is not under the cursor now.
            cut.clear();
            hits.clear();
            stationBox.show(g, ctx, OPEN_W, openH(contentH) - OPEN_TITLE_H, x, y, width, height);
        }
        TabbedWindowLook.statusBar(g, font, skin, x, y + height - STATUS_H, width, statusLeft(), statusRight());
    }

    /** The whole of a name a list had no room to say, under the cursor. */
    @Override
    public void renderTooltip(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY) {
        final String whole = cut.at(mouseX, mouseY);
        if (!whole.isEmpty()) {
            g.renderTooltip(font, font.split(FormattedText.of(whole), TIP_W), mouseX, mouseY);
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (opening && key == GLFW.GLFW_KEY_ESCAPE) {
            opening = false;
            return true;
        }
        if (opening && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            openPicked();
            return true;
        }
        return false;
    }

    @Override
    public boolean wantsEscape() {
        return opening;
    }

    @Override
    public void mouseClicked(final DesktopWindow desktopWindow, final double mouseX, final double mouseY,
                             final int button) {
        if (button != 0) {
            root.mouseClicked(mouseX, mouseY, button);
            return;
        }
        for (int i = hits.size() - 1; i >= 0; i--) {
            final Hit hit = hits.get(i);
            if (mouseX >= hit.x() && mouseX < hit.x() + hit.w() && mouseY >= hit.y() && mouseY < hit.y() + hit.h()) {
                hit.action().run();
                return;
            }
        }
        if (opening) {
            return;
        }
        final SurveyView s = survey;
        if (tab == SLICES && s != null && slices.click(mouseX, mouseY, lastX, lastY, s, this::cutAt, this::sideCut,
                this::toggleKind)) {
            return;
        }
        root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseDragged(final DesktopWindow desktopWindow, final double mouseX, final double mouseY,
                             final int button) {
        if (survey != null && tab == SLICES) {
            slices.drag(mouseY, lastY, survey);
        }
        root.mouseDragged(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow desktopWindow, final double mouseX, final double mouseY,
                              final int button) {
        final Integer ended = slices.release();
        if (ended != null) {
            cutAt(ended);
        }
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        final int step = delta > 0 ? -1 : 1;
        if (opening) {
            stationScroll = Math.max(0, stationScroll + step);
            return true;
        }
        if (tab == VOLUME && volume.view().mouseScrolled(lastMouseX, lastMouseY, delta)) {
            return true;
        }
        if (tab == SLICES && slices.overFilters(lastMouseX, lastMouseY, lastX, lastY)) {
            slices.scrollFilters(step);
            return true;
        }
        scroll = Math.max(0, scroll + step);
        return true;
    }

    @Override
    public void openFile(final String target) {
        if (target == null || target.isEmpty()) {
            return;
        }
        CodeFileReplies.expectContent(this, target);
        PacketDistributor.sendToServer(new RequestFileContentPayload(host, target));
    }

    @Override
    public void onContent(final String target, final String content, final boolean exists) {
        final Optional<SeismicViewFile> read = exists ? SeismicViewFile.read(content) : Optional.empty();
        if (read.isEmpty()) {
            say(GameText.resolve(SeismicViewerTexts.VIEW_UNREAD));
            return;
        }
        final SeismicViewFile view = read.get();
        viewFile = baseName(target);
        hidden.clear();
        hidden.addAll(view.hidden());
        tab = view.tab();
        open(view.station(), view.survey(), view.network(), view.depth(), view.sideAt());
        volume.restoreLater(view.camera());
        remember(target, view.what());
    }

    /** The survey open and how it is looked at: its page, its cuts, what is left out of it, the camera. */
    @Override
    public void shares(final SharedFields fields) {
        fields.words("survey", () -> station.isEmpty() ? List.of()
                : List.of(station, Integer.toString(surveyId), network), told -> {
            if (told.size() == 3) {
                open(told.get(0), ClusterRows.number(told.toArray(String[]::new), 1), told.get(2), depth, sideAt);
            }
        })
                // The tab goes before its list: picking one starts the list from the top.
                .component("tab", tabs)
                .number("depth", () -> depth, told -> depth = told)
                .number("side", () -> sideAt, told -> sideAt = told)
                .words("hidden", () -> hidden.stream().sorted().toList(), told -> {
                    hidden.clear();
                    hidden.addAll(told);
                })
                .words("views", () -> views.stream().map(view -> String.join(CELL, view)).toList(), told -> {
                    views.clear();
                    told.stream().map(view -> view.split("\\|", -1)).filter(view -> view.length == 3)
                            .forEach(views::add);
                })
                .on("opening", () -> opening, told -> {
                    if (told) {
                        openStations();
                    } else {
                        opening = false;
                    }
                })
                .number("station", () -> pickedStation, told -> pickedStation = told)
                .number("stations_from", () -> stationScroll, told -> stationScroll = Math.max(0, told))
                .number("body", () -> chosenBody, told -> chosenBody = Math.max(0, told))
                .number("scroll", () -> scroll, told -> scroll = Math.max(0, told))
                .text("camera", volume::camera, volume::look);
    }

    @Override
    public void onClosed() {
        SupercomputerApps.close(this);
        volume.dispose();
        slices.close();
    }

    /** The tab shown: 0 the volume, 1 the slices, 2 the ores, 3 the survey. */
    public int tab() {
        return tab;
    }

    /** Whether the dialog that opens a station shows. */
    public boolean opening() {
        return opening;
    }

    /** The survey shown, or null before one is open. */
    @Nullable
    public SurveyView survey() {
        return survey;
    }

    /** The middle of tab {@code index}, for a test. */
    public int[] tabPoint(final int index) {
        return tabs.tabCenter(index);
    }

    /** Opens the survey of the station {@code name}, as a test or a view does. */
    public void open(final String name, final int id, final String keptOn, final int cutDepth, final int cutSide) {
        this.station = name;
        this.surveyId = id;
        this.network = keptOn;
        this.depth = cutDepth;
        this.sideAt = cutSide;
        this.opening = false;
        this.survey = null;
        this.shell = null;
        this.chosenBody = 0;
        this.scroll = 0;
        slices.clear();
        // Another survey's camera looks at another box of ground; a view file puts its own back after this.
        volume.restoreLater("");
        askSurvey();
    }

    /** Opens the dialog that picks a station, its list asked for again. */
    private void openStations() {
        opening = true;
        openNote = Text.EMPTY;
        ask(SeismicAnswers.STATIONS, "");
    }

    /* Opens the last survey of the station picked, or says why there is none to open. */
    private void openPicked() {
        final List<String[]> rows = ClusterRows.all(stations);
        if (pickedStation >= rows.size()) {
            openNote = SeismicViewerTexts.NO_STATIONS.text();
            return;
        }
        final String[] picked = rows.get(pickedStation);
        if (ClusterRows.number(picked, 2) <= 0) {
            openNote = (ClusterRows.yes(picked, 11) ? SeismicViewerTexts.STILL_RECORDING
                    : SeismicViewerTexts.NO_SURVEY).with(picked[0]);
            return;
        }
        open(picked[0], ClusterRows.number(picked, 2), ClusterRows.yes(picked, 6) ? ClusterRows.word(picked, 7) : "",
                Integer.MIN_VALUE, Integer.MIN_VALUE);
    }

    /*
     * What may have changed asked for again: the stations while one is being picked, a survey being imaged, and one
     * that did not come, as a view's of a station out of reach when the window was opened.
     */
    private void askAgain() {
        if (OffscreenDesktop.drawingFace() || !refresh.due()) {
            return;
        }
        if (opening) {
            ask(SeismicAnswers.STATIONS, "");
        } else if (survey == null ? !station.isEmpty() : !survey.whole()) {
            askSurvey();
        }
    }

    private void ask(final int action, final String arg) {
        SupercomputerApps.ask(host, window, SupercomputerAppPayload.SEISMIC, action, arg);
    }

    private void askSurvey() {
        ask(SeismicAnswers.SURVEY, surveyId + CELL + network);
    }

    /* A survey answered: the cuts put inside it, the slices asked for, the ground's outside while it is imaged. */
    private void took(final SurveyView taken) {
        final boolean imagedMore = survey == null || survey.reached() != taken.reached();
        survey = taken;
        if (depth == Integer.MIN_VALUE || depth > taken.top() || depth < SurveyView.BOTTOM) {
            depth = deepestBody(taken);
        }
        if (sideAt < taken.z0() || sideAt >= taken.z0() + taken.side()) {
            sideAt = taken.z0() + taken.side() / 2;
        }
        if (imagedMore) {
            askSlices();
            if (!taken.whole()) {
                ask(SeismicAnswers.SHELL, surveyId + CELL + network);
            }
        }
        volume.update(taken, taken.whole() ? null : shell, hidden, skin.isDark());
    }

    private void askSlices() {
        ask(SeismicAnswers.SLICE, String.join(CELL, Integer.toString(surveyId), SeismicAnswers.SIDE,
                Integer.toString(sideAt), network));
        ask(SeismicAnswers.SLICE, String.join(CELL, Integer.toString(surveyId), SeismicAnswers.ABOVE,
                Integer.toString(depth), network));
    }

    private void cutAt(final int height) {
        final SurveyView s = survey;
        if (s == null) {
            return;
        }
        depth = Math.max(SurveyView.BOTTOM, Math.min(s.top(), height));
        ask(SeismicAnswers.SLICE, String.join(CELL, Integer.toString(surveyId), SeismicAnswers.ABOVE,
                Integer.toString(depth), network));
    }

    private void sideCut(final int z) {
        final SurveyView s = survey;
        if (s == null) {
            return;
        }
        sideAt = Math.max(s.z0(), Math.min(s.z0() + s.side() - 1, z));
        ask(SeismicAnswers.SLICE, String.join(CELL, Integer.toString(surveyId), SeismicAnswers.SIDE,
                Integer.toString(sideAt), network));
    }

    private void toggleKind(final int index) {
        final SurveyView s = survey;
        if (s == null || index >= s.kinds().size()) {
            return;
        }
        final String kind = s.kinds().get(index);
        if (!hidden.remove(kind)) {
            hidden.add(kind);
        }
    }

    /* The volume in 3D and the list beside it: what was found, or how the imaging goes. */
    private void volumeTab(final GuiGraphics g, final Font font, final int x, final int y, final SurveyView s) {
        final Tones c = Tones.of(skin);
        volume.update(s, s.whole() ? null : shell, hidden, skin.isDark());
        volume.view().setVisible(true);
        volume.place(x + LEFT, y + VIEW_Y, viewW(contentW), viewH(contentH));
        final int px = x + panelX(contentW);
        final int edge = x + right(contentW);
        if (!s.whole()) {
            imagingPanel(g, font, px, y, s);
            return;
        }
        TabbedWindowLook.heading(g, font, GameText.resolve(SeismicViewerTexts.FOUND), px, y + PANEL_TITLE_Y,
                skin.text());
        if (s.kinds().isEmpty()) {
            cut.draw(g, font, GameText.resolve(SeismicViewerTexts.NOTHING_FOUND), px,
                    y + row(FOUND_ROW0, FOUND_PITCH, 0), edge - px, skin.dim());
        }
        final int kinds = s.kinds().size();
        final int fits = foundRows(contentH);
        scroll = Math.max(0, Math.min(scroll, kinds - fits));
        final int shown = Math.min(fits, kinds - scroll);
        final int listTop = y + row(FOUND_ROW0, FOUND_PITCH, 0);
        SeismicListBar.draw(g, edge, listTop, row(FOUND_ROW0, FOUND_PITCH, fits) - row(FOUND_ROW0, FOUND_PITCH, 0) - 4,
                kinds, fits, scroll, c.track(), c.accent());
        final int countEnd = edge - (kinds > fits ? SeismicListBar.ROOM : 0);
        for (int i = 0; i < shown; i++) {
            final String kind = s.kinds().get(scroll + i);
            final int rowY = y + row(FOUND_ROW0, FOUND_PITCH, i);
            g.fill(px, rowY + 1, px + SWATCH, rowY + 1 + SWATCH, SeismicOres.colour(kind));
            final String count = GameText.resolve(SeismicViewerTexts.ABOUT.with(grouped(blocksOf(s, scroll + i))));
            final int countX = countEnd - font.width(count);
            Draw.text(g, font, count, countX, rowY, skin.text());
            cut.draw(g, font, SeismicOres.name(kind), px + FOUND_TEXT_X, rowY, countX - 5 - px - FOUND_TEXT_X,
                    skin.text());
        }
        final int notes = y + foundNotesY(shown);
        final SurveyView.Body deepest = deepest(s);
        if (deepest != null) {
            cut.draw(g, font, GameText.resolve(SeismicViewerTexts.DEEPEST.with(SeismicOres.name(s.kindId(
                    deepest.kind())), deepest.lowY(), deepest.highY())), px, notes, edge - px, skin.dim());
            cut.draw(g, font, GameText.resolve(SeismicViewerTexts.UNDER_HALF.with(GameText.resolve(half(s,
                    deepest)))), px, notes + NOTE_PITCH, edge - px, skin.dim());
        }
        cut.draw(g, font, GameText.resolve(SeismicViewerTexts.FINER), px, notes + NOTE_PITCH * 5 / 2, edge - px,
                skin.dim());
    }

    /* How many blocks of each kind the survey found, counted once for each survey answered and not each frame. */
    private int blocksOf(final SurveyView s, final int kind) {
        if (countedOf != s) {
            countedOf = s;
            counted = new int[s.kinds().size()];
            for (final SurveyView.Cell cell : s.cells()) {
                if (cell.kind() < counted.length) {
                    counted[cell.kind()]++;
                }
            }
        }
        return counted[kind];
    }

    /* How the imaging goes: its share, the layer it has reached of how many, the nodes at it, and the hatching. */
    private void imagingPanel(final GuiGraphics g, final Font font, final int px, final int y, final SurveyView s) {
        final Tones c = Tones.of(skin);
        TabbedWindowLook.heading(g, font, GameText.resolve(SeismicViewerTexts.IMAGING), px, y + PANEL_TITLE_Y,
                skin.text());
        final int width = right(contentW) - panelX(contentW);
        int at = y + y(142);
        at += TabbedWindowLook.paragraph(g, font, GameText.resolve(SeismicViewerTexts.TOP_DOWN), px, at, width, 11,
                skin.dim()) + 4;
        g.fill(px, at, px + IMAGING_BAR_W, at + BAR_H, c.track());
        g.renderOutline(px, at, IMAGING_BAR_W, BAR_H, c.line());
        g.fill(px + 1, at + 1, px + 1 + (IMAGING_BAR_W - 2) * Math.min(1000, s.imaged()) / 1000, at + BAR_H - 1,
                c.good());
        at += BAR_H + 4;
        Draw.text(g, font, GameText.resolve(SeismicViewerTexts.PERCENT.with(s.imaged() / 10)), px, at, skin.text());
        Draw.text(g, font, GameText.resolve(SeismicViewerTexts.LAYER.with(s.reached())), px, at + 12, skin.text());
        Draw.text(g, font, GameText.resolve(SeismicViewerTexts.OF_LAYERS.with(s.layers(), SurveyView.BOTTOM)), px,
                at + 24, skin.dim());
        if (s.nodes() > 0) {
            Draw.text(g, font, GameText.resolve(SeismicViewerTexts.NODES_BUSY.with(s.nodes())), px, at + 40,
                    skin.dim());
        }
        final String hatched = GameText.resolve(SeismicViewerTexts.HATCHED);
        final int lines = font.split(FormattedText.of(hatched), width).size();
        // In a window too short for it, it is the one thing left out: the picture's hatching shows it.
        if (at + 56 + lines * 11 <= y + buttonsY(contentH)) {
            TabbedWindowLook.paragraph(g, font, hatched, px, at + 56, width, 11, skin.dim());
        }
    }

    /* The ore bodies, the chosen one's buttons under them. */
    private void ores(final GuiGraphics g, final Font font, final int x, final int y, final SurveyView s) {
        final Tones c = Tones.of(skin);
        TabbedWindowLook.heading(g, font, GameText.resolve(SeismicViewerTexts.ORE_BODIES), x + LEFT, y + TITLE_Y,
                skin.text());
        final TextKey[] heads = {SeismicViewerTexts.ORE, SeismicViewerTexts.CENTRE, SeismicViewerTexts.DEPTH_COLUMN,
            SeismicViewerTexts.SPANS, SeismicViewerTexts.BLOCKS, SeismicViewerTexts.SURE};
        final int[] col = columns(ORES_COLUMNS, contentW);
        final int edge = right(contentW);
        header(g, font, x, y, ORES_HEADER, col, heads);
        final List<SurveyView.Body> bodies = byHeight(s);
        final int fits = oresRows(contentH);
        scroll = Math.max(0, Math.min(scroll, bodies.size() - fits));
        final int shown = Math.min(fits, bodies.size() - scroll);
        SeismicListBar.draw(g, x + edge, y + row(ORES_ROW0, ROW_PITCH, 0) - 2,
                row(ORES_ROW0, ROW_PITCH, fits) - row(ORES_ROW0, ROW_PITCH, 0), bodies.size(), fits, scroll, c.track(),
                c.accent());
        for (int i = 0; i < shown; i++) {
            final int index = scroll + i;
            final SurveyView.Body b = bodies.get(index);
            final int rowY = y + row(ORES_ROW0, ROW_PITCH, i);
            if (index == chosenBody) {
                g.fill(x + LEFT, rowY - 2, x + edge, rowY + len(17), c.chosen());
            }
            hits.add(new Hit(x + LEFT, rowY - 2, edge - LEFT, len(20), () -> chosenBody = index));
            final String kind = s.kindId(b.kind());
            g.fill(x + col[0], rowY + 1, x + col[0] + SWATCH, rowY + 1 + SWATCH, SeismicOres.colour(kind));
            cell(g, font, SeismicOres.name(kind), x + col[0] + ORES_NAME_DX, rowY, x + col[1]);
            // Each number as the game's own coordinates write it, for one to be typed or compared with them.
            cell(g, font, b.x() + ", " + b.y() + ", " + b.z(), x + col[1], rowY, x + col[2]);
            cell(g, font, GameText.resolve(SeismicViewerTexts.DEPTH_RANGE.with(b.lowY(), b.highY())), x + col[2], rowY,
                    x + col[3]);
            cell(g, font, GameText.resolve(SeismicViewerTexts.SPAN.with(b.spanX(), b.spanZ())), x + col[3], rowY,
                    x + col[4]);
            cell(g, font, GameText.resolve(SeismicViewerTexts.ABOUT.with(b.blocks())), x + col[4], rowY, x + col[5]);
            final int bx = x + col[5];
            g.fill(bx, rowY + 1, bx + ORES_SURE_W, rowY + 1 + BAR_H, c.track());
            g.renderOutline(bx, rowY + 1, ORES_SURE_W, BAR_H, c.line());
            g.fill(bx + 1, rowY + 2, bx + 1 + (ORES_SURE_W - 2) * b.sure() / 1000, rowY + BAR_H, c.good());
            Draw.text(g, font, GameText.resolve(SeismicViewerTexts.PERCENT.with(b.sure() / 10)), x + col[6], rowY,
                    skin.dim());
        }
        final int end = row(ORES_ROW0, ROW_PITCH, Math.max(shown, 1));
        cut.draw(g, font, GameText.resolve(SeismicViewerTexts.ESTIMATE), x + LEFT, y + end + len(12), edge - LEFT,
                skin.dim());
        final SurveyView.Body chosen = chosenBody < bodies.size() ? bodies.get(chosenBody) : null;
        final TextKey[] labels = {SeismicViewerTexts.SHOW_IN_VOLUME, SeismicViewerTexts.MARK_ON_MAP,
            SeismicViewerTexts.COPY};
        final List<Runnable> actions = List.of(() -> {
            tab = VOLUME;
            if (chosen != null) {
                volume.showBody(s, chosen);
            }
        }, () -> {
            if (chosen != null) {
                ask(SeismicAnswers.MARK, String.join(CELL, Integer.toString(chosen.x()), Integer.toString(chosen.y()),
                        Integer.toString(chosen.z()), SeismicOres.name(s.kindId(chosen.kind())) + " (" + station
                                + ")"));
            }
        }, () -> {
            if (chosen != null) {
                final String where = chosen.x() + " " + chosen.y() + " " + chosen.z();
                Minecraft.getInstance().keyboardHandler.setClipboard(where);
                say(GameText.resolve(SeismicViewerTexts.COPIED.with(where)));
            }
        });
        for (int i = 0; i < labels.length; i++) {
            button(g, font, x + LEFT + i * ORE_BUTTON_STEP, y + end + ORE_BUTTON_DY, ORE_BUTTON_W,
                    GameText.resolve(labels[i]), false, chosen != null, actions.get(i));
        }
    }

    /* A table's cell, held to the room before the next column. */
    private void cell(final GuiGraphics g, final Font font, final String words, final int cx, final int cy,
                      final int next) {
        cut.draw(g, font, words, cx, cy, next - cx - 4, skin.text());
    }

    /* The survey's facts, and the views saved of it. */
    private void facts(final GuiGraphics g, final Font font, final int x, final int y, final SurveyView s) {
        final Tones c = Tones.of(skin);
        TabbedWindowLook.heading(g, font, GameText.resolve(SeismicViewerTexts.THE_SURVEY), x + LEFT, y + TITLE_Y,
                skin.text());
        final int x1 = s.x0() + s.side() - 1;
        final int z1 = s.z0() + s.side() - 1;
        final String stationWords = s.station().map(at -> GameText.resolve(SeismicViewerTexts.STATION_AT.with(
                s.stationName(), grouped(at[0]), at[1], at[2]))).orElse(s.stationName());
        final String imaged = s.job() == 0 ? GameText.resolve(SeismicViewerTexts.NOT_IMAGED)
                : GameText.resolve(SeismicViewerTexts.IMAGED_FACT.with(s.job(), s.machine(),
                        s.imagingSecs() < 0 ? "" : GameText.resolve(SupercomputerTexts.duration(s.imagingSecs()))));
        final long day = Math.floorDiv(s.recordedAt(), WeatherDays.DAY) + 1;
        final int minutes = WeatherDays.clockMinutes(s.recordedAt());
        final String[][] facts = {
            {GameText.resolve(SeismicViewerTexts.FACT_STATION), stationWords},
            {GameText.resolve(SeismicViewerTexts.FACT_AREA), GameText.resolve(SeismicViewerTexts.AREA.with(
                grouped(s.x0()), grouped(x1), s.z0(), z1, s.side(), s.side()))},
            {GameText.resolve(SeismicViewerTexts.FACT_DEPTH), GameText.resolve(SeismicViewerTexts.DEPTH_FROM.with(
                s.top(), SurveyView.BOTTOM))},
            {GameText.resolve(SeismicViewerTexts.FACT_RECORDED), GameText.resolve(SeismicViewerTexts.RECORDED.with(
                day, String.format(Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60), s.strikes()))},
            {GameText.resolve(SeismicViewerTexts.FACT_GRID), GameText.resolve(SeismicViewerTexts.GRID.with(
                Math.max(1, s.nodes())))},
            {GameText.resolve(SeismicViewerTexts.FACT_IMAGED), imaged}};
        final int edge = right(contentW);
        for (int i = 0; i < facts.length; i++) {
            final int rowY = y + row(FACTS_ROW0, factPitch(contentH), i);
            Draw.text(g, font, facts[i][0], x + LEFT, rowY, skin.dim());
            cut.draw(g, font, facts[i][1], x + FACT_VALUE_X, rowY, edge - FACT_VALUE_X, skin.text());
        }
        g.fill(x + LEFT, y + surveyLine(contentH), x + edge, y + surveyLine(contentH) + 1, c.line());
        TabbedWindowLook.heading(g, font, GameText.resolve(SeismicViewerTexts.SAVED_VIEWS), x + LEFT,
                y + viewsTitleY(contentH), skin.text());
        final int[] col = columns(VIEWS_COLUMNS, contentW);
        band(g, font, x, y + viewsHeaderY(contentH), col, new TextKey[] {SeismicViewerTexts.VIEW_FILE_COLUMN,
            SeismicViewerTexts.WHAT_IT_SHOWS, SeismicViewerTexts.SAVED}, LEFT, edge);
        if (views.isEmpty()) {
            Draw.text(g, font, GameText.resolve(SeismicViewerTexts.NO_VIEWS), x + col[0], y + viewRow(contentH, 0),
                    skin.dim());
        }
        final int fits = viewRows(contentH);
        scroll = Math.max(0, Math.min(scroll, views.size() - fits));
        final int shown = Math.min(fits, views.size() - scroll);
        SeismicListBar.draw(g, x + edge, y + viewRow(contentH, 0), viewRow(contentH, fits) - viewRow(contentH, 0) - 3,
                views.size(), fits, scroll, c.track(), c.accent());
        for (int i = 0; i < shown; i++) {
            final String[] view = views.get(views.size() - 1 - scroll - i);
            final int rowY = y + viewRow(contentH, i);
            cell(g, font, baseName(view[0]), x + col[0], rowY, x + col[1]);
            cell(g, font, view[1], x + col[1], rowY, x + col[2]);
            cell(g, font, GameText.resolve(SeismicViewerTexts.DAY.with(view[2])), x + col[2], rowY,
                    x + edge - SeismicListBar.ROOM);
            hits.add(new Hit(x + LEFT, rowY - 2, edge - LEFT, len(16), () -> openFile(view[0])));
        }
        if (viewNotes(contentH)) {
            final int notes = y + viewRow(contentH, Math.max(shown, 1)) + len(10);
            cut.draw(g, font, GameText.resolve(SeismicViewerTexts.VIEW_NOTE), x + LEFT, notes, edge - LEFT,
                    skin.dim());
            cut.draw(g, font, GameText.resolve(SeismicViewerTexts.VIEW_NOTE_2), x + LEFT, notes + NOTE_PITCH,
                    edge - LEFT, skin.dim());
        }
    }

    /* The window with no station open: what to do, and the button that does it. */
    private void nothingOpen(final GuiGraphics g, final Font font, final int x, final int y) {
        final String words = GameText.resolve(station.isEmpty() ? SeismicViewerTexts.PICK.text()
                : SeismicViewerTexts.ASKING.with(station));
        final int middle = x + (LEFT + right(contentW)) / 2;
        final int at = y + (VIEW_Y + buttonsY(contentH)) / 2;
        Draw.text(g, font, words, middle - font.width(words) / 2, at - 12, skin.dim());
        button(g, font, middle - BUTTON_W / 2, at + 4, BUTTON_W, GameText.resolve(SeismicViewerTexts.OPEN_STATION),
                true, true, this::openStations);
    }

    /*
     * The dialog that opens a station, a window of the viewer's own: each station by its name, its address and its last
     * survey. The layout places it on the viewer's page with its title over it, so what is in it is placed from there.
     */
    private void openDialog(final GuiGraphics g, final UiContext ctx, final int left, final int top, final int width,
                            final int height) {
        final Tones c = Tones.of(skin);
        final Font font = ctx.font();
        final int x = left - OPEN_X;
        final int y = top - OPEN_TITLE_H - OPEN_Y;
        final int dx = left;
        header(g, font, x, y, OPEN_HEADER, OPEN_COLUMNS, new TextKey[] {SeismicViewerTexts.STATION,
            SeismicViewerTexts.ADDRESS, SeismicViewerTexts.SURVEY_COLUMN}, OPEN_X + len(18),
                OPEN_X + OPEN_W - len(18));
        final List<String[]> rows = ClusterRows.all(stations);
        if (rows.isEmpty()) {
            Draw.text(g, font, GameText.resolve(SeismicViewerTexts.NO_STATIONS), x + OPEN_COLUMNS[0],
                    y + row(OPEN_ROW0, ROW_PITCH, 0), skin.dim());
        }
        final int fits = openRows(contentH);
        stationScroll = Math.max(0, Math.min(stationScroll, rows.size() - fits));
        final int listTop = y + row(OPEN_ROW0, ROW_PITCH, 0) - 3;
        SeismicListBar.draw(g, dx + OPEN_W - len(18), listTop, y + row(OPEN_ROW0, ROW_PITCH, fits) - 3 - listTop,
                rows.size(), fits, stationScroll, c.track(), c.accent());
        for (int i = 0; i < Math.min(fits, rows.size() - stationScroll); i++) {
            final int index = stationScroll + i;
            final String[] r = rows.get(index);
            final int rowY = y + row(OPEN_ROW0, ROW_PITCH, i);
            if (index == pickedStation) {
                g.fill(dx + len(18), rowY - 3, dx + OPEN_W - len(18), rowY + len(17), c.chosen());
            }
            hits.add(new Hit(dx + len(18), rowY - 3, OPEN_W - len(36), len(22), () -> {
                pickedStation = index;
                openNote = Text.EMPTY;
            }));
            cell(g, font, r[0], x + OPEN_COLUMNS[0], rowY, x + OPEN_COLUMNS[1]);
            cut.draw(g, font, ClusterRows.word(r, 1), x + OPEN_COLUMNS[1], rowY, OPEN_COLUMNS[2] - OPEN_COLUMNS[1] - 6,
                    skin.dim());
            cut.draw(g, font, GameText.resolve(summary(r)), x + OPEN_COLUMNS[2], rowY,
                    OPEN_X + OPEN_W - OPEN_COLUMNS[2] - len(18) - SeismicListBar.ROOM, summaryColour(r));
        }
        // How the stations are named or, once Open was pressed on one with nothing to open, why it did not.
        final boolean refused = !openNote.isEmpty();
        cut.draw(g, font, GameText.resolve(refused ? openNote : SeismicViewerTexts.OPEN_NOTE.text()),
                x + OPEN_COLUMNS[0], y + openNoteY(contentH), OPEN_X + OPEN_W - len(18) - OPEN_COLUMNS[0],
                refused ? c.warn() : skin.dim());
        final int by = y + openButtonsY(contentH);
        button(g, font, x + OPEN_OK_X, by, OPEN_BUTTON_W, GameText.resolve(SeismicViewerTexts.OPEN), true,
                !rows.isEmpty(), this::openPicked);
        button(g, font, x + OPEN_CANCEL_X, by, OPEN_BUTTON_W, GameText.resolve(SeismicViewerTexts.CANCEL), false,
                true, () -> opening = false);
    }

    /* Save view..., Open view..., Export map... and Open station... along the bottom. */
    private void bottomButtons(final GuiGraphics g, final Font font, final int x, final int y) {
        final int by = y + buttonsY(contentH);
        button(g, font, x + buttonX(0), by, BUTTON_W, GameText.resolve(SeismicViewerTexts.SAVE_VIEW), false, true,
                this::saveView);
        button(g, font, x + buttonX(1), by, BUTTON_W, GameText.resolve(SeismicViewerTexts.OPEN_VIEW), false,
                true, () -> files.openFile(SeismicViewerTexts.TITLE.text(), homeFolder(), List.of(FileDialog.Filter.of(
                        SeismicViewerTexts.VIEWS, SeismicViewFile.EXTENSION), FileDialog.Filter.ALL), this::openFile));
        button(g, font, x + buttonX(2), by, BUTTON_W, GameText.resolve(SeismicViewerTexts.EXPORT_MAP), true,
                survey != null, () -> ask(SeismicAnswers.MAP, String.join(CELL, Integer.toString(surveyId),
                        Integer.toString(depth - BAND), Integer.toString(depth + BAND), network)));
        button(g, font, x + buttonX(3), by, BUTTON_W, GameText.resolve(SeismicViewerTexts.OPEN_STATION), false, true,
                this::openStations);
    }

    /* The folder this system keeps the user's own files in, where a view is saved and looked for first. */
    private String homeFolder() {
        return DrivePaths.parentOf(FilesApp.desktopDirAt(host, !ActiveDesktop.platform().unixLike()));
    }

    private void saveView() {
        final String name = station.replace(' ', '_') + "_" + surveyId + "." + SeismicViewFile.EXTENSION;
        files.saveAs(SeismicViewerTexts.TITLE.text(), homeFolder(), name, List.of(FileDialog.Filter.of(
                SeismicViewerTexts.VIEWS,
                SeismicViewFile.EXTENSION)), target -> {
                    if (target == null || target.isEmpty()) {
                        return;
                    }
                    final String what = describe();
                    final SeismicViewFile view = new SeismicViewFile(station, surveyId, network, tab,
                            volume.view().state().write(), depth, sideAt, List.copyOf(hidden), what);
                    CodeFileReplies.expectSaved(this);
                    PacketDistributor.sendToServer(new SaveFilePayload(host, target, view.write()));
                    FilesApps.diskChanged();
                    viewFile = baseName(target);
                    remember(target, what);
                    say(GameText.resolve(SeismicViewerTexts.VIEW_SAVED.with(viewFile)));
                });
    }

    /* What a view of the tab shown shows, in words, for the list of saved views. */
    private String describe() {
        final List<String> shown = new ArrayList<>();
        final SurveyView s = survey;
        if (s != null) {
            for (final String kind : s.kinds()) {
                if (!hidden.contains(kind)) {
                    shown.add(SeismicOres.name(kind).toLowerCase(Locale.ROOT));
                }
            }
        }
        final String ores = hidden.isEmpty() || shown.isEmpty() ? GameText.resolve(SeismicViewerTexts.EVERY_ORE)
                : GameText.resolve(SeismicViewerTexts.ONLY.with(ClusterKit.list(shown, ClusterSectionTexts.AND)));
        return GameText.resolve(switch (tab) {
            case SLICES -> SeismicViewerTexts.SHOWS_SLICE.with(depth, ores);
            case ORES -> SeismicViewerTexts.SHOWS_ORES.with(ores);
            case SURVEY -> SeismicViewerTexts.SHOWS_SURVEY.text();
            default -> SeismicViewerTexts.SHOWS_VOLUME.with(ores);
        });
    }

    private void remember(final String path, final String what) {
        views.removeIf(view -> view[0].equals(path));
        final long day = Minecraft.getInstance().level == null ? 1
                : Math.floorDiv(Minecraft.getInstance().level.getDayTime(), WeatherDays.DAY) + 1;
        views.add(new String[] {path, what.replace(CELL, "/"), Long.toString(day)});
        while (views.size() > MOST_VIEWS) {
            views.removeFirst();
        }
    }

    private String statusLeft() {
        if (Util.getMillis() < noteUntil) {
            return note;
        }
        final SurveyView s = survey;
        if (opening || s == null) {
            return GameText.resolve(SeismicViewerTexts.PICK);
        }
        if (!s.whole()) {
            return s.job() == 0 ? GameText.resolve(SeismicViewerTexts.WAITING)
                    : GameText.resolve(SeismicViewerTexts.IMAGING_STATUS.with(s.machine(), s.job(), s.reached(),
                            s.imaged() / 10));
        }
        return switch (tab) {
            case SLICES -> {
                final String under = slices.under(lastMouseX, lastMouseY, lastX, lastY, s, depth, sideAt);
                yield under != null ? under : GameText.resolve(SeismicViewerTexts.SLICES_STATUS.with(grouped(s.x0()),
                        grouped(s.x0() + s.side() - 1), s.z0(), s.z0() + s.side() - 1, s.top(), SurveyView.BOTTOM));
            }
            case ORES -> GameText.resolve(SeismicViewerTexts.BODIES_FOUND.with(s.bodies().size(), s.stationName()));
            case SURVEY -> GameText.resolve(SeismicViewerTexts.FILE_KEPT.with(s.file(), s.sizeMb()));
            default -> GameText.resolve(SeismicViewerTexts.FILE_STATUS.with(s.file(), s.side(), s.side(),
                    SurveyView.BOTTOM));
        };
    }

    private String statusRight() {
        final SurveyView s = survey;
        if (opening || s == null) {
            return "";
        }
        if (!s.whole()) {
            return s.leftSecs() < 0 ? "" : GameText.resolve(SeismicViewerTexts.LEFT.with(
                    GameText.resolve(SupercomputerTexts.duration(s.leftSecs()))));
        }
        return switch (tab) {
            case SLICES -> viewFile.isEmpty() ? GameText.resolve(SeismicViewerTexts.AS_FOUND)
                    : GameText.resolve(SeismicViewerTexts.VIEW_FILE.with(viewFile));
            case ORES -> GameText.resolve(SeismicViewerTexts.WORLD_COORDINATES);
            default -> s.job() == 0 ? "" : GameText.resolve(SeismicViewerTexts.IMAGED_ON.with(s.machine(), s.job()));
        };
    }

    private void say(final String words) {
        note = words;
        noteUntil = Util.getMillis() + NOTE_MS;
    }

    private String mapTitle() {
        return station + ", y " + (depth - BAND) + " to " + (depth + BAND);
    }

    /* A table's header band from screen y {@code screenY}, its labels dim at their columns. */
    private void header(final GuiGraphics g, final Font font, final int x, final int y, final int screenY,
                        final int[] columns, final TextKey[] labels) {
        header(g, font, x, y, screenY, columns, labels, LEFT, right(contentW));
    }

    private void header(final GuiGraphics g, final Font font, final int x, final int y, final int screenY,
                        final int[] columns, final TextKey[] labels, final int from, final int to) {
        band(g, font, x, y + SeismicViewerLayout.y(screenY), columns, labels, from, to);
    }

    /* The header band with its top at {@code top}, each label held to the room before the next column. */
    private void band(final GuiGraphics g, final Font font, final int x, final int top, final int[] columns,
                      final TextKey[] labels, final int from, final int to) {
        g.fill(x + from, top, x + to, top + HEADER_H, Tones.of(skin).band());
        for (int i = 0; i < columns.length && i < labels.length; i++) {
            final int end = i + 1 < columns.length && i + 1 < labels.length ? columns[i + 1] : to;
            cut.draw(g, font, GameText.resolve(labels[i]), x + columns[i], top + HEADER_TEXT, end - columns[i] - 4,
                    skin.dim());
        }
    }

    /* A button in the window's look; one that cannot be pressed now is dim and takes no press. */
    private void button(final GuiGraphics g, final Font font, final int bx, final int by, final int w,
                        final String label, final boolean primary, final boolean enabled, final Runnable action) {
        final boolean over = lastMouseX >= bx && lastMouseX < bx + w && lastMouseY >= by && lastMouseY < by + BUTTON_H;
        skin.button(g, font, bx, by, w, BUTTON_H, label, over, false, primary, enabled);
        if (enabled) {
            hits.add(new Hit(bx, by, w, BUTTON_H, action));
        }
    }

    /* A station's last survey, as the open dialog says it. */
    private static Text summary(final String[] r) {
        final int side = ClusterRows.number(r, 3);
        if (ClusterRows.yes(r, 11)) {
            return SeismicViewerTexts.SURVEY_RECORDING.text();
        }
        if (ClusterRows.number(r, 2) == 0) {
            return SeismicViewerTexts.NONE_YET.text();
        }
        if (ClusterRows.yes(r, 6)) {
            return SeismicViewerTexts.SURVEY_BY_CALL.with(side, side);
        }
        if (ClusterRows.number(r, 5) < 1000) {
            return SeismicViewerTexts.SURVEY_IMAGING.with(side, side);
        }
        return SeismicViewerTexts.SURVEY_DONE.with(side, side, Math.floorDiv(ClusterRows.longNumber(r, 4),
                WeatherDays.DAY) + 1);
    }

    private int summaryColour(final String[] r) {
        final Tones c = Tones.of(skin);
        if (ClusterRows.number(r, 2) == 0 || ClusterRows.yes(r, 6)) {
            return skin.dim();
        }
        return ClusterRows.number(r, 5) < 1000 ? c.warn() : c.good();
    }

    /* The bodies, highest first, as the table lists them. */
    private static List<SurveyView.Body> byHeight(final SurveyView s) {
        final List<SurveyView.Body> out = new ArrayList<>(s.bodies());
        out.sort((a, b) -> Integer.compare(b.y(), a.y()));
        return out;
    }

    @Nullable
    private static SurveyView.Body deepest(final SurveyView s) {
        SurveyView.Body best = null;
        for (final SurveyView.Body body : s.bodies()) {
            if (best == null || body.y() < best.y()) {
                best = body;
            }
        }
        return best;
    }

    private static int deepestBody(final SurveyView s) {
        final SurveyView.Body body = deepest(s);
        return body == null ? Math.max(SurveyView.BOTTOM, Math.min(s.top(), 0)) : body.y();
    }

    /* The half of the square a body lies under: east or west, north or south, whichever it leans to more. */
    private static TextKey half(final SurveyView s, final SurveyView.Body body) {
        final double dx = body.x() - (s.x0() + s.side() / 2.0);
        final double dz = body.z() - (s.z0() + s.side() / 2.0);
        if (Math.abs(dx) >= Math.abs(dz)) {
            return dx >= 0 ? SeismicViewerTexts.EAST_HALF : SeismicViewerTexts.WEST_HALF;
        }
        return dz >= 0 ? SeismicViewerTexts.SOUTH_HALF : SeismicViewerTexts.NORTH_HALF;
    }

    private static String baseName(final String path) {
        final int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return slash >= 0 ? path.substring(slash + 1) : path;
    }

    private static String grouped(final long n) {
        return String.format(Locale.ROOT, "%,d", n);
    }

    /* A place a press lands on. */
    private record Hit(int x, int y, int w, int h, Runnable action) {
    }
}
