/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.FramesServicesLayout;
import dev.jstech.computers.gui.layout.MmcLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.FramesServices;
import dev.jstech.computers.operation.payload.desktop.ForecastPayload;
import dev.jstech.computers.operation.payload.desktop.ServicesPayload;
import dev.jstech.computers.operation.payload.desktop.ServicesPayloads;
import dev.jstech.computers.os.service.ServiceUnit;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Frames' Services window (computers/docs/design/internet.md): every service the computer has, the system's own, those
 * a package installed and the programs installed with {@code sc}, with whether each runs and how it starts. The Actions
 * pane starts, stops and restarts the one picked and opens its properties, where its startup type and whether it is
 * started again when it falls are set. The system's own keep their startup as the system sets it.
 */
public final class FramesServicesApp implements IMenuedApp {

    private final IHostAddress host;
    private final Panel root = new Panel();
    private final ListView<ServicesPayload.Service> table;
    private final Popup dialog;
    private final List<Label> labels = new ArrayList<>();
    private final List<Label> values = new ArrayList<>();
    private final Label statusValue;
    private final Button startupButton;
    private final Button startButton;
    private final Button stopButton;
    private final Checkbox recoveryBox;
    private final Button okButton;
    private final RowClicks clicks = new RowClicks();
    private final Every refresh = new Every(REFRESH_MS);
    private final ProgramMenus menus = MmcPanes.menus(this, "frames_services", this::lines, this::follow,
            this::request);
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private ServicesPayload data;
    @Nullable
    private String picked;
    /* The service picked, found again only when the list or the pick changes, not on every frame that asks. */
    @Nullable
    private ServicesPayload.Service pickedOne;
    /* What the dialog has set, applied when it is closed with OK. */
    private int dialogStartup;
    private boolean dialogRecovery;
    /* The Predictive Cache's forecast model chosen in the dialog: 0 for none, else one past its place in the list. */
    private int dialogForecast;
    /* The forecasting models the computer's cache can load, and the one it has (computers/docs/design/ai.md). */
    @Nullable
    private ForecastPayload forecast;
    private final List<Label> forecastLabels = new ArrayList<>();
    private final List<Label> forecastValues = new ArrayList<>();
    private final Button forecastButton;
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;
    private final AppIcons icons = new AppIcons("frames_services");

    /* How often the list is asked for again while the window is open: a service starting, or changed elsewhere. */
    private static final long REFRESH_MS = 2000L;
    /* Where the properties dialog's parts stand, from its pure layout. */
    private static final GuiLayout DIALOG_PLACES = FramesServicesLayout.dialog();
    /* The same for the Predictive Cache's taller dialog. */
    private static final GuiLayout FORECAST_PLACES = FramesServicesLayout.dialog(true);
    /* The Predictive Cache's name, as sc takes it. */
    private static final String PREDICTIVE_CACHE = "predcache";
    /** The startup types the dialog turns through. */
    private static final List<ServiceUnit.Startup> STARTUPS = List.of(ServiceUnit.Startup.AUTOMATIC,
            ServiceUnit.Startup.MANUAL, ServiceUnit.Startup.DISABLED);
    /** What Frames calls each startup type. */
    private static final Map<String, TextKey> STARTUP_WORDS = Map.of(ServiceUnit.Startup.AUTOMATIC.id(),
            FramesServicesTexts.AUTOMATIC, ServiceUnit.Startup.MANUAL.id(), FramesServicesTexts.MANUAL,
            ServiceUnit.Startup.DISABLED.id(), FramesServicesTexts.DISABLED);
    /** What Frames calls each state. */
    private static final Map<String, TextKey> STATE_WORDS = Map.of(ServicesPayload.Service.RUNNING,
            FramesServicesTexts.RUNNING, ServicesPayload.Service.STARTING, FramesServicesTexts.STARTING,
            ServicesPayload.Service.STOPPED, FramesServicesTexts.STOPPED);
    /** The dialog's labels, one to a row. */
    private static final List<TextKey> DIALOG_LABELS = List.of(FramesServicesTexts.SERVICE_NAME,
            FramesServicesTexts.DISPLAY_NAME, FramesServicesTexts.DESCRIPTION, FramesServicesTexts.PATH,
            FramesServicesTexts.STARTUP_TYPE, FramesServicesTexts.SERVICE_STATUS);

    /* Every Services window open, each answered for its own computer: a second window never starves the first. */
    private static final Set<FramesServicesApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    public FramesServicesApp(final IHostAddress host) {
        this.host = host;
        table = root.add(new ListView<ServicesPayload.Service>(this::services, MmcLayout.ROW_H, this::renderRow)
                .setOnClick((index, button, mx, my) -> pickRow(index)));
        dialog = new Popup(this::dialogTitle, FramesServicesLayout.DIALOG_W, FramesServicesLayout.DIALOG_H);
        for (final TextKey label : DIALOG_LABELS) {
            labels.add(dialog.add(new Label(() -> GameText.resolve(label))));
        }
        values.add(dialog.add(new Label(() -> pickedService() == null ? "" : pickedService().name())));
        values.add(dialog.add(new Label(() -> pickedService() == null ? ""
                : GameText.resolve(pickedService().shown()))));
        values.add(dialog.add(new Label(() -> pickedService() == null ? ""
                : GameText.resolve(pickedService().description()))));
        values.add(dialog.add(new Label(() -> pickedService() == null ? "" : pickedService().path().isEmpty()
                ? GameText.resolve(FramesServicesTexts.SYSTEM_PATH) : pickedService().path())));
        startupButton = dialog.add(new Button(() -> GameText.resolve(STARTUP_WORDS.get(STARTUPS.get(dialogStartup)
                .id())), this::nextStartup));
        statusValue = dialog.add(new Label(() -> pickedService() == null ? ""
                : GameText.resolve(stateWord(pickedService().state()))));
        startButton = dialog.add(new Button(GameText.resolve(FramesServicesTexts.START), () -> act("start", "")));
        stopButton = dialog.add(new Button(GameText.resolve(FramesServicesTexts.STOP), () -> act("stop", "")));
        for (final TextKey label : List.of(FramesServicesTexts.FORECAST_MODEL, FramesServicesTexts.STAGES,
                FramesServicesTexts.HITS, FramesServicesTexts.READS)) {
            forecastLabels.add(dialog.add(new Label(() -> GameText.resolve(label))));
        }
        forecastButton = dialog.add(new Button(this::forecastChoice, this::nextForecast));
        forecastValues.add(dialog.add(new Label(() -> GameText.resolve(FramesServicesTexts.STAGES_VALUE))));
        forecastValues.add(dialog.add(new Label(() -> GameText.resolve(dialogForecast == 0
                ? FramesServicesTexts.HITS_NONE : FramesServicesTexts.HITS_MODEL))));
        forecastValues.add(dialog.add(new Label(() -> GameText.resolve(dialogForecast == 0
                ? FramesServicesTexts.READS_NONE : FramesServicesTexts.READS_MODEL))));
        recoveryBox = dialog.add(new Checkbox(() -> GameText.resolve(FramesServicesTexts.RECOVERY),
                () -> dialogRecovery, () -> dialogRecovery = !dialogRecovery));
        okButton = dialog.add(new Button(GameText.resolve(FramesServicesTexts.OK), this::finishDialog)
                .setPrimary(true));
        final Button cancel = dialog.add(new Button(GameText.resolve(FramesServicesTexts.CANCEL), dialog::close));
        dialog.setLayouter(p -> layoutDialog(p, cancel));
        OPEN.add(this);
        request();
    }

    /** Takes the services the server sent, into every window open on that computer. */
    public static void accept(final ServicesPayload payload) {
        for (final FramesServicesApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.data = payload;
                app.pickedOne = app.find(app.picked);
            }
        }
    }

    /** Takes the forecasting models a computer's Predictive Cache can load, into every window open on it. */
    public static void acceptForecast(final ForecastPayload payload) {
        for (final FramesServicesApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.forecast = payload;
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(FramesServicesTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return FramesServicesLayout.DEFAULT_W;
    }

    @Override
    public int defaultHeight() {
        return FramesServicesLayout.DEFAULT_H;
    }

    @Override
    public int minWidth() {
        return FramesServicesLayout.MIN_W;
    }

    @Override
    public int minHeight() {
        return FramesServicesLayout.MIN_H;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        if (!OffscreenDesktop.drawingFace() && !dialog.isOpen() && refresh.due()) {
            request();
        }
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        g.fill(x, y, x + width, y + height, skin.fieldBg());
        MmcPanes.rule(g, skin, x, y, width);
        final int treeW = FramesServicesLayout.treeW(width);
        final int actionsW = FramesServicesLayout.actionsW(width);
        MmcPanes.tree(g, font, skin, x, y, height, treeW,
                List.of(GameText.resolve(FramesServicesTexts.LOCAL)), List.of(gear()), 0);
        final int tableX = x + MmcLayout.tableX(treeW);
        final int tableW = MmcLayout.tableW(width, treeW, actionsW);
        renderHeadings(g, font, tableX, y + MmcLayout.BODY_Y, tableW);
        if (data != null && services().isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(FramesServicesTexts.NONE), tableW - 8),
                    tableX + MmcLayout.PAD, y + MmcLayout.rowsY() + 2, skin.dim());
        }
        table.setBounds(tableX, y + MmcLayout.rowsY(), tableW, height - MmcLayout.rowsY() - MmcLayout.PAD);
        final List<String> lines = lines();
        MmcPanes.actions(g, font, skin, x + MmcLayout.actionsX(width, actionsW), y, height, actionsW, lines,
                lines.size(), "");
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        root.render(g, ctx);
        menus.render(g, ctx, x, y, width, height);
    }

    @Override
    public boolean modalActive() {
        return dialog.isOpen();
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mouseX, final int mouseY) {
        final ServicesPayload.Service one = pickedService();
        final boolean fixed = one == null || one.fixed();
        startupButton.setEnabled(!fixed);
        recoveryBox.setEnabled(!fixed);
        startButton.setEnabled(one != null && !one.running());
        stopButton.setEnabled(one != null && one.running() && FramesServices.stoppable(one));
        dialog.renderIn(g, new UiContext(skin, font, mouseX, mouseY, 0f), x, y, width, height);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (dialog.isOpen()) {
            dialog.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (menus.clicked(mouseX, mouseY, button)) {
            return;
        }
        final int localX = (int) Math.floor(mouseX) - lastX;
        final int localY = (int) Math.floor(mouseY) - lastY;
        if (button == 0 && localX >= MmcLayout.actionsX(lastW, FramesServicesLayout.actionsW(lastW))) {
            final List<String> lines = lines();
            final int line = MmcPanes.lineAt(localY, lines.size(), lines.size());
            if (line > 0) {
                follow(line);
            }
            return;
        }
        root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return dialog.isOpen() ? dialog.keyPressed(key, scanCode, modifiers)
                : menus.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public ProgramMenus menus() {
        return menus;
    }

    @Override
    public boolean takesTyping() {
        return dialog.isOpen();
    }

    /** The service picked and what is being set of it. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("service", () -> this.picked, told -> {
            this.picked = told.isEmpty() ? null : told;
            this.pickedOne = this.find(this.picked);
        })
                .number("startup", () -> this.dialogStartup,
                        told -> this.dialogStartup = Math.floorMod(told, STARTUPS.size()))
                .on("recovery", () -> this.dialogRecovery, told -> this.dialogRecovery = told)
                .number("forecast", () -> this.dialogForecast, told -> this.dialogForecast = Math.max(0, told))
                .dialog("properties", this.dialog, () -> {
                    if (this.pickedService() != null) {
                        final int startup = this.dialogStartup;
                        final boolean recovery = this.dialogRecovery;
                        final int model = this.dialogForecast;
                        this.openDialog();
                        // Opened as the other left it, and not as the service stands.
                        this.dialogStartup = startup;
                        this.dialogRecovery = recovery;
                        this.dialogForecast = model;
                    }
                })
                .panel("parts", this.root);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    // what the client tests read and click

    /** Whether the server has answered yet. */
    public boolean ready() {
        return data != null;
    }

    /** The services listed, by the names sc takes. */
    public List<String> rowNames() {
        final List<String> out = new ArrayList<>();
        for (final ServicesPayload.Service one : services()) {
            out.add(one.name());
        }
        return out;
    }

    /** Where that service stands, as the table says it: running, starting or stopped; empty when it is not listed. */
    public String stateOf(final String name) {
        for (final ServicesPayload.Service one : services()) {
            if (one.name().equals(name)) {
                return one.state();
            }
        }
        return "";
    }

    /** The desktop point on the table's row {@code index}. */
    public int[] rowPoint(final int index) {
        return table.rowCenter(index);
    }

    /** The desktop point on the Actions pane's line {@code line}, the first naming what is picked. */
    public int[] linkPoint(final int line) {
        final int actionsW = FramesServicesLayout.actionsW(lastW);
        return new int[] {lastX + MmcLayout.actionsX(lastW, actionsW) + actionsW / 2,
            lastY + MmcLayout.linkY(line, Integer.MAX_VALUE) + MmcLayout.LINK_H / 2};
    }

    /** Whether the properties dialog is open. */
    public boolean dialogOpen() {
        return dialog.isOpen();
    }

    /** The centre of one of the dialog's parts: startup, start, stop, recovery, ok. */
    @Nullable
    public int[] dialogPoint(final String part) {
        final UiComponent found = switch (part) {
            case "startup" -> startupButton;
            case "start" -> startButton;
            case "stop" -> stopButton;
            case "recovery" -> recoveryBox;
            case "ok" -> okButton;
            default -> null;
        };
        return found == null ? null : found.center();
    }

    // drawing

    private void renderHeadings(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        g.fill(x, y, x + w, y + MmcLayout.HEADER_H, skin.panelBg());
        final TextKey[] headings = {FramesServicesTexts.NAME, FramesServicesTexts.STATUS, FramesServicesTexts.STARTUP};
        for (int c = 0; c < headings.length; c++) {
            cell(g, font, x, w, c, y + 2, GameText.resolve(headings[c]), skin.dim());
        }
    }

    private void renderRow(final GuiGraphics g, final UiContext ctx, final ServicesPayload.Service one,
                           final int index, final int x, final int y, final int w, final int h,
                           final boolean hovered, final boolean selectedRow) {
        final Font font = ctx.font();
        if (one.name().equals(picked)) {
            g.fill(x, y, x + w, y + h, skin.listSelect());
        } else if (hovered) {
            g.fill(x, y, x + w, y + h, skin.listHover());
        }
        // Each service carries the console's gear before its name.
        MmcPanes.cell(g, font, x, FramesServicesLayout.columnX(w, 0), FramesServicesLayout.columnX(w, 1), y + 1,
                gear(), GameText.resolve(one.shown()), skin.text());
        // A running service in green, a stopped one dim, as the mock of the window has them.
        cell(g, font, x, w, 1, y + 1, GameText.resolve(stateWord(one.state())), one.running()
                ? MmcPanes.PALETTE.get().running() : skin.dim());
        cell(g, font, x, w, 2, y + 1, GameText.resolve(STARTUP_WORDS.getOrDefault(one.startup(),
                FramesServicesTexts.MANUAL)), skin.text());
    }

    private void cell(final GuiGraphics g, final Font font, final int x, final int w, final int column, final int y,
                      final String text, final int colour) {
        final int next = column + 1 < FramesServicesLayout.columns()
                ? FramesServicesLayout.columnX(w, column + 1) : w - MmcLayout.PAD + 3;
        MmcPanes.cell(g, font, x, FramesServicesLayout.columnX(w, column), next, y, text, colour);
    }

    /* The Actions pane's lines: the service picked and what can be done to it, or the page and its two links. */
    private List<String> lines() {
        final ServicesPayload.Service one = pickedService();
        if (one == null) {
            return List.of(GameText.resolve(FramesServicesTexts.LOCAL), GameText.resolve(FramesServicesTexts.REFRESH),
                    GameText.resolve(FramesServicesTexts.HELP));
        }
        // The Actions pane names the service by the name sc takes, as the console heads its section with it.
        if (!FramesServices.stoppable(one)) {
            return List.of(one.name(), GameText.resolve(FramesServicesTexts.PROPERTIES),
                    GameText.resolve(FramesServicesTexts.HELP));
        }
        return List.of(one.name(), GameText.resolve(one.running() ? FramesServicesTexts.STOP
                : FramesServicesTexts.START), GameText.resolve(FramesServicesTexts.RESTART),
                GameText.resolve(FramesServicesTexts.PROPERTIES), GameText.resolve(FramesServicesTexts.HELP));
    }

    // what is done

    private void request() {
        PacketDistributor.sendToServer(new ServicesPayload.Request(host));
    }

    private void act(final String verb, final String arg) {
        if (picked != null) {
            PacketDistributor.sendToServer(new ServicesPayload.Act(host, verb, picked, arg));
        }
    }

    private List<ServicesPayload.Service> services() {
        return data == null ? List.of() : data.services();
    }

    @Nullable
    private ServicesPayload.Service pickedService() {
        return pickedOne;
    }

    @Nullable
    private ServicesPayload.Service find(@Nullable final String name) {
        for (final ServicesPayload.Service one : services()) {
            if (one.name().equals(name)) {
                return one;
            }
        }
        return null;
    }

    private void pickRow(final int index) {
        if (index < 0 || index >= services().size()) {
            return;
        }
        pickedOne = services().get(index);
        picked = pickedOne.name();
        if (clicks.twice(index)) {
            openDialog();
        }
    }

    /* The service gear, in the desktop's look. */
    private ResourceLocation gear() {
        return icons.get("service", skin.iconSet());
    }

    /* What Frames calls {@code state}; a state it does not know reads as stopped, as a service that does not run. */
    private static TextKey stateWord(final String state) {
        return STATE_WORDS.getOrDefault(state, FramesServicesTexts.STOPPED);
    }

    /* Follows the Actions pane's line {@code line}, counted from the line naming what is picked. */
    private void follow(final int line) {
        final ServicesPayload.Service one = pickedService();
        if (one == null) {
            if (line == 1) {
                request();
            } else {
                ActiveDesktop.openProgramById("help_viewer");
            }
            return;
        }
        // One the system keeps running has no Stop and no Restart above its Properties.
        switch (FramesServices.stoppable(one) ? line : line + 2) {
            case 1 -> act(one.running() ? "stop" : "start", "");
            case 2 -> act("restart", "");
            case 3 -> openDialog();
            default -> ActiveDesktop.openProgramById("help_viewer");
        }
    }

    private void openDialog() {
        final ServicesPayload.Service one = pickedService();
        if (one == null) {
            return;
        }
        dialogStartup = Math.max(0, STARTUPS.indexOf(ServiceUnit.Startup.byId(one.startup())
                .orElse(ServiceUnit.Startup.MANUAL)));
        dialogRecovery = one.restarts();
        // The Predictive Cache's dialog is taller: its forecast model and what it gives the cache.
        final boolean caching = caching();
        dialogForecast = forecast == null ? 0 : forecast.models().indexOf(forecast.current()) + 1;
        dialog.setPreferredSize(FramesServicesLayout.DIALOG_W, caching ? FramesServicesLayout.FORECAST_H
                : FramesServicesLayout.DIALOG_H);
        dialog.open();
        dialog.placeIn(lastX, lastY, lastW, lastH);
    }

    /* Whether the service picked is the Predictive Cache, whose dialog chooses a forecast model. */
    private boolean caching() {
        final ServicesPayload.Service one = pickedService();
        return one != null && PREDICTIVE_CACHE.equals(one.name());
    }

    private void nextForecast() {
        final int choices = forecast == null ? 1 : forecast.models().size() + 1;
        dialogForecast = (dialogForecast + 1) % choices;
    }

    private String forecastChoice() {
        return forecast == null || dialogForecast == 0 || dialogForecast > forecast.models().size()
                ? GameText.resolve(FramesServicesTexts.NO_FORECAST) : forecast.models().get(dialogForecast - 1);
    }

    private void nextStartup() {
        dialogStartup = (dialogStartup + 1) % STARTUPS.size();
    }

    private void finishDialog() {
        final ServicesPayload.Service one = pickedService();
        if (one != null && !one.fixed()) {
            act("startup", STARTUPS.get(dialogStartup).id());
            act("recovery", dialogRecovery ? "on" : "off");
        }
        if (caching() && forecast != null) {
            final String chosen = dialogForecast == 0 || dialogForecast > forecast.models().size() ? ""
                    : forecast.models().get(dialogForecast - 1);
            if (!chosen.equals(forecast.current())) {
                act(ServicesPayloads.FORECAST, chosen);
            }
        }
        dialog.close();
    }

    private String dialogTitle() {
        final ServicesPayload.Service one = pickedService();
        return GameText.resolve(FramesServicesTexts.PROPERTIES_TITLE.with(one == null ? ""
                : GameText.resolve(one.shown())));
    }

    /* The dialog's parts where its layout puts them, the same places its test checks. */
    private void layoutDialog(final Popup p, final Button cancel) {
        final boolean caching = caching();
        final GuiLayout places = caching ? FORECAST_PLACES : DIALOG_PLACES;
        for (int row = 0; row < labels.size(); row++) {
            DialogPlaces.place(labels.get(row), places, "label" + row, p);
        }
        for (int row = 0; row < values.size(); row++) {
            DialogPlaces.place(values.get(row), places, "value" + row, p);
        }
        DialogPlaces.place(startupButton, places, "startup", p);
        DialogPlaces.place(statusValue, places, "status", p);
        DialogPlaces.place(startButton, places, "start", p);
        DialogPlaces.place(stopButton, places, "stop", p);
        for (int row = 0; row < forecastLabels.size(); row++) {
            forecastLabels.get(row).setVisible(caching);
            if (caching) {
                DialogPlaces.place(forecastLabels.get(row), places, "forecastLabel" + row, p);
            }
        }
        forecastButton.setVisible(caching);
        if (caching) {
            DialogPlaces.place(forecastButton, places, "forecast", p);
        }
        for (int row = 0; row < forecastValues.size(); row++) {
            forecastValues.get(row).setVisible(caching);
            if (caching) {
                DialogPlaces.place(forecastValues.get(row), places, "forecastValue" + (row + 1), p);
            }
        }
        DialogPlaces.place(recoveryBox, places, "recovery", p);
        DialogPlaces.place(okButton, places, "ok", p);
        DialogPlaces.place(cancel, places, "cancel", p);
    }
}
