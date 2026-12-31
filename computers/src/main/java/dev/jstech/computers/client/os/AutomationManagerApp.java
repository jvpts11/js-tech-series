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
import dev.jstech.computers.operation.payload.AutomationPayload;
import dev.jstech.computers.operation.payload.CreateAutomationJobPayload;
import dev.jstech.computers.operation.payload.JobActionPayload;
import dev.jstech.computers.operation.payload.RequestAutomationPayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ColumnHeader;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.component.WaitBar;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Automation Manager: the front-end for the network's standing jobs. It shows whether the Automation Engine is
 * online on the Mainframe, lists the saved jobs with pause/resume/delete, and creates new ones from a form
 * (Restock below / Batch Craft / Periodic Move / IQL script) that the server compiles into jobs; no IQL is
 * typed here. Jobs are the Automation Engine's alone: "at this time, or when this happens, do that", whichever
 * engine plans the network's work.
 */
@PaletteHolder
public final class AutomationManagerApp implements IDesktopApp {

    /** The window's title in English, which is how a desktop is asked to open it. */
    public static final String TITLE = AutomationManagerTexts.TITLE.english();

    /** Milliseconds between state requests, so the request rate does not follow the frame rate. */
    private static final long REFRESH_MILLIS = 2000L;
    /** How wide the bar for the wait for the Mainframe runs at most. */
    private static final int WAIT_W = 100;
    /**
     * The manager's own colours, {@code jsc:app/automation_manager}: what is running, what wants the eye, the
     * delete action, and the engine's band when it is on and when it is off.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/automation_manager",
            new Colours(0xFF2EA043, 0xFFE0A020, 0xFFC0504A, 0x162EA043, 0x22E0A020));
    private static final int JOB_ROW_H = 13;
    private static final int FORM_H = 88;
    /** The level the tip shows before one is typed. */
    private static final String DEFAULT_LEVEL = "256";
    private static final int FIELD_MAX = 48;

    private static final TextKey[] TYPE_LABELS = {AutomationTexts.RESTOCK_BELOW, AutomationTexts.BATCH_CRAFT,
        AutomationTexts.MOVE, AutomationTexts.IQL, AutomationTexts.FORECAST};

    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private AutomationPayload data;
    private int newType;
    private long lastRequestMillis;
    private int lastMouseX;
    private int lastMouseY;
    /** The .iql files the script buttons were built for; a different list rebuilds them. */
    private List<String> scriptsBuiltFor = List.of();
    private String script = "";

    private static final ProgramWindows<AutomationManagerApp> WINDOWS = new ProgramWindows<>();

    /** A form field that takes one token: item ids and names carry no spaces. */
    private static class TokenField extends TextField {

        TokenField() {
            super(FIELD_MAX);
        }

        @Override
        protected boolean accepts(final char c) {
            return super.accepts(c) && c != ' ';
        }
    }

    /** A form field that takes a number. */
    private static final class DigitField extends TokenField {

        @Override
        protected boolean accepts(final char c) {
            return c >= '0' && c <= '9';
        }
    }

    // components
    private final Panel root = new Panel();
    private final Label loadingLabel;
    /** The bar for the wait until the Mainframe answers, under the line that says it is being asked. */
    private final WaitBar waiting;
    private final Label engineLabel;
    private final Label jobsLabel;
    private final ColumnHeader jobColumns;
    private final ListView<AutomationPayload.JobRow> jobList;
    private final Label noJobsLabel;
    private final Label newJobLabel;
    private final Button[] typeButtons = new Button[TYPE_LABELS.length];
    private final Label nameCaption;
    private final TextField nameField;
    private final Label itemCaption;
    private final TextField itemField;
    private final Label amountCaption;
    private final TextField amountField;
    private final Label restockNote;
    private final Label prophetTip;
    private final Label intervalCaption;
    private final TextField intervalField;
    private final Label fromCaption;
    private final TextField fromField;
    private final Label toCaption;
    private final TextField toField;
    private final Label scriptCaption;
    private final Label noScriptsLabel;
    private final Panel scripts = new Panel();
    private final Button create;

    public AutomationManagerApp(final IHostAddress host, final IHostAddress monitorPos) {
        this.host = host;
        this.monitorPos = monitorPos;

        loadingLabel = root.add(new Label(GameText.resolve(AutomationTexts.CONTACTING), Label.Tone.DIM));
        waiting = root.add(new WaitBar());
        engineLabel = root.add(new Label(this::engineText)
                .setColor(() -> data != null && data.engineOnline() ? 0 : PALETTE.get().warn()));
        jobsLabel = root.add(new Label(() -> data == null ? ""
                : GameText.resolve(AutomationTexts.JOBS.with(data.jobs().size())), Label.Tone.DIM)
                .setAlign(Label.Align.RIGHT));
        jobColumns = root.add(new ColumnHeader(List.of(GameText.resolve(AutomationTexts.JOB_COLUMN),
                GameText.resolve(AutomationTexts.TYPE_COLUMN), GameText.resolve(AutomationTexts.TRIGGER_COLUMN),
                GameText.resolve(AutomationTexts.ACT_COLUMN))).setSortable(false));
        jobList = root.add(new ListView<AutomationPayload.JobRow>(() -> data == null ? List.of() : data.jobs(),
                JOB_ROW_H, this::renderJobRow).setOnClick(this::jobClicked));
        noJobsLabel = root.add(new Label(GameText.resolve(AutomationTexts.NO_JOBS), Label.Tone.DIM));
        newJobLabel = root.add(new Label(GameText.resolve(AutomationTexts.NEW_JOB), Label.Tone.DIM));
        for (int i = 0; i < TYPE_LABELS.length; i++) {
            final int type = i;
            typeButtons[i] = root.add(new Button(GameText.resolve(TYPE_LABELS[i]), () -> {
                newType = type;
                root.focus(null);
            }));
        }
        nameCaption = root.add(new Label(GameText.resolve(AutomationTexts.NAME), Label.Tone.DIM));
        nameField = root.add(new TokenField());
        itemCaption = root.add(new Label(() -> GameText.resolve(newType == CreateAutomationJobPayload.TYPE_PERIODIC_MOVE
                ? AutomationTexts.ITEM_OR_ALL : AutomationTexts.ITEM_ID), Label.Tone.DIM));
        itemField = root.add(new TokenField());
        amountCaption = root.add(new Label(() -> GameText.resolve(
                newType == CreateAutomationJobPayload.TYPE_RESTOCK_BELOW
                        || newType == CreateAutomationJobPayload.TYPE_FORECAST ? AutomationTexts.WHEN_BELOW
                        : AutomationTexts.AMOUNT), Label.Tone.DIM));
        amountField = root.add(new DigitField());
        restockNote = root.add(new Label(GameText.resolve(AutomationTexts.RESTOCK_NOTE), Label.Tone.DIM));
        // Who wants a level held, counting what is on its way, is pointed at the engine whose word "keep" is.
        prophetTip = root.add(new Label(this::tipText, Label.Tone.DIM));
        intervalCaption = root.add(new Label(() -> GameText.resolve(newType == CreateAutomationJobPayload.TYPE_FORECAST
                ? AutomationTexts.DAYS_AHEAD : AutomationTexts.EVERY), Label.Tone.DIM));
        intervalField = root.add(new TokenField());
        fromCaption = root.add(new Label(GameText.resolve(AutomationTexts.FROM), Label.Tone.DIM));
        fromField = root.add(new TokenField());
        toCaption = root.add(new Label(GameText.resolve(AutomationTexts.TO), Label.Tone.DIM));
        toField = root.add(new TokenField());
        scriptCaption = root.add(new Label(GameText.resolve(AutomationTexts.SCRIPT), Label.Tone.DIM));
        noScriptsLabel = root.add(new Label(GameText.resolve(AutomationTexts.NO_SCRIPTS), Label.Tone.DIM));
        root.add(scripts);
        create = root.add(new Button(GameText.resolve(AutomationTexts.CREATE), this::create).setPrimary(true));

        request();
    }

    /** Hands the engine's jobs to every window of the computer they are about. */
    public static void accept(final AutomationPayload payload) {
        WINDOWS.each(payload.host(), window -> window.data = payload);
    }

    private void request() {
        lastRequestMillis = Util.getMillis();
        WINDOWS.ask(host, this, new RequestAutomationPayload(host, monitorPos));
    }

    @Override
    public void onRestored() {
        request();
    }

    @Override
    public String title() {
        return GameText.resolve(AutomationManagerTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return 320;
    }

    @Override
    public int defaultHeight() {
        return 216;
    }

    @Override
    public int minWidth() {
        return 280;
    }

    @Override
    public int minHeight() {
        return 190;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("type", () -> this.newType, told -> this.newType = told)
                .text("script", () -> this.script, told -> this.script = told)
                .panel("page", this.root);
    }

    private String engineText() {
        if (data == null) {
            return "";
        }
        return GameText.resolve(data.engineOnline() ? AutomationTexts.ONLINE.with(data.engineLabel())
                : AutomationTexts.NO_ENGINE.text());
    }

    // rendering

    /** Until the Mainframe answers, the program can do nothing, which the pointer shows. */
    @Override
    public boolean waiting() {
        return data == null;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        if (FaceReach.due(host, lastRequestMillis, Util.getMillis(), REFRESH_MILLIS)) {
            request();
        }
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final int px = x + 6;
        final int pw = width - 12;
        layout(font, px, y, pw, height);
        if (data != null) {
            // The engine status band and its lamp, and the rule over the form.
            final boolean on = data.engineOnline();
            g.fill(px, y + 6, px + pw, y + 20, on ? PALETTE.get().engineOn() : PALETTE.get().engineOff());
            g.fill(px + 4, y + 11, px + 8, y + 15, on ? PALETTE.get().good() : PALETTE.get().warn());
            g.fill(px, newJobLabel.y() - 5, px + pw, newJobLabel.y() - 4, skin.edge());
        }
        root.render(g, ctx);
    }

    private void layout(final Font font, final int x, final int y, final int w, final int height) {
        final boolean ready = data != null;
        loadingLabel.setVisible(!ready);
        loadingLabel.setBounds(x, y + 8, w, 8);
        waiting.setVisible(!ready);
        waiting.setBounds(x, y + 19, Math.min(w, WAIT_W), 7);
        engineLabel.setVisible(ready);
        engineLabel.setBounds(x + 12, y + 9, w - 60, 8);
        jobsLabel.setVisible(ready);
        jobsLabel.setBounds(x + w - 48, y + 9, 48, 8);

        // Split: job list (top) and the new-job form (bottom).
        final int listTop = y + 24;
        final int listH = y + height - FORM_H - listTop - 4;
        final boolean noJobs = ready && data.jobs().isEmpty();
        jobColumns.setVisible(ready);
        jobColumns.setBounds(x, listTop - 1, w, 11);
        jobColumns.setColumnX(x + 2, x + (int) (w * 0.40), x + (int) (w * 0.62), x + w - 22);
        jobList.setVisible(ready && !noJobs);
        jobList.setBounds(x, listTop + 11, w, Math.max(JOB_ROW_H, listH - 11));
        noJobsLabel.setVisible(noJobs);
        noJobsLabel.setBounds(x + 2, listTop + 13, w - 4, 8);

        final int fy = listTop + listH + 4;
        newJobLabel.setVisible(ready);
        newJobLabel.setBounds(x + 2, fy, 40, 8);
        int sx = x + 44;
        for (int i = 0; i < TYPE_LABELS.length; i++) {
            final int sw = font.width(GameText.resolve(TYPE_LABELS[i])) + 10;
            typeButtons[i].setVisible(ready);
            typeButtons[i].setBounds(sx, fy - 2, sw, 12);
            typeButtons[i].setPrimary(i == newType);
            sx += sw + 2;
        }
        // Fields for the chosen type, laid out in two columns.
        final int rowY = fy + 14;
        final int colW = (w - 6) / 2;
        final int right = x + colW + 6;
        for (final var c : List.of(nameCaption, nameField, itemCaption, itemField, amountCaption, amountField,
                restockNote, prophetTip, intervalCaption, intervalField, fromCaption, fromField, toCaption, toField,
                scriptCaption, noScriptsLabel, scripts)) {
            c.setVisible(false);
        }
        final int cw = font.width(create.label()) + 14;
        if (ready) {
            field(nameCaption, nameField, x, rowY, colW);
            switch (newType) {
                case CreateAutomationJobPayload.TYPE_RESTOCK_BELOW -> {
                    field(itemCaption, itemField, right, rowY, colW);
                    field(amountCaption, amountField, x, rowY + 24, colW);
                    // Under the fields and clear of the Create button: a restock does not count what is coming.
                    restockNote.setVisible(true);
                    restockNote.setBounds(x, rowY + 48, w - cw - 6, 8);
                    prophetTip.setVisible(true);
                    prophetTip.setBounds(x, rowY + 58, w - cw - 6, 8);
                }
                case CreateAutomationJobPayload.TYPE_BATCH_CRAFT -> {
                    field(itemCaption, itemField, right, rowY, colW);
                    field(amountCaption, amountField, x, rowY + 24, colW);
                    field(intervalCaption, intervalField, right, rowY + 24, colW);
                }
                case CreateAutomationJobPayload.TYPE_PERIODIC_MOVE -> {
                    field(itemCaption, itemField, right, rowY, colW);
                    field(fromCaption, fromField, x, rowY + 24, colW / 2 - 2);
                    field(toCaption, toField, x + colW / 2 + 2, rowY + 24, colW / 2 - 2);
                    field(intervalCaption, intervalField, right, rowY + 24, colW);
                }
                case CreateAutomationJobPayload.TYPE_IQL_SCRIPT -> {
                    field(intervalCaption, intervalField, right, rowY, colW);
                    scriptCaption.setVisible(true);
                    scriptCaption.setBounds(x, rowY + 22, w, 8);
                    layoutScripts(font, x, rowY + 31, w, rowY + 44);
                }
                // What a forecasting model predicts the stock will be, some days ahead, under the amount.
                case CreateAutomationJobPayload.TYPE_FORECAST -> {
                    field(itemCaption, itemField, right, rowY, colW);
                    field(amountCaption, amountField, x, rowY + 24, colW);
                    field(intervalCaption, intervalField, right, rowY + 24, colW);
                }
                default -> { }
            }
        }
        create.setVisible(ready);
        create.setBounds(x + w - cw, fy + FORM_H - 12, cw, 12);
    }

    /** Whether the server has answered, so the window shows the network rather than waiting for it. */
    public boolean hasState() {
        return data != null;
    }

    /** Whether the window shows the Automation Engine online. */
    public boolean engineOnline() {
        return data != null && data.engineOnline();
    }

    /** Whether the form is showing the line that says a restock does not count what is on its way. */
    public boolean restockNoteShown() {
        return restockNote.visible();
    }

    /** The tip under it pointing at the Prophet Database's KEEP, as it reads now, or empty when it is not shown. */
    public String prophetTipText() {
        return prophetTip.visible() ? tipText() : "";
    }

    /* The KEEP that would hold the level the form is about, with what the form says so far. */
    private String tipText() {
        return GameText.resolve(AutomationTexts.PROPHET_TIP.with(
                itemField.edit().isBlank() ? AutomationTexts.AN_ITEM.text() : Text.literal(itemField.edit().strip()),
                amountField.edit().isBlank() ? DEFAULT_LEVEL : amountField.edit().strip()));
    }

    private static void field(final Label caption, final TextField field, final int x, final int y, final int w) {
        caption.setVisible(true);
        caption.setBounds(x, y, w, 8);
        field.setVisible(true);
        field.setBounds(x, y + 9, w, 12);
    }

    /** One button per script on the Mainframe's disk, flowing across the form; rebuilt when the files change. */
    private void layoutScripts(final Font font, final int x, final int top, final int w, final int maxY) {
        final List<String> files = data == null ? List.of() : data.iqlFiles();
        if (files.isEmpty()) {
            noScriptsLabel.setVisible(true);
            noScriptsLabel.setBounds(x, top + 1, w, 8);
            return;
        }
        if (!files.equals(scriptsBuiltFor)) {
            scripts.clear();
            for (final String f : files) {
                scripts.add(new Button(f, () -> script = f));
            }
            scriptsBuiltFor = List.copyOf(files);
        }
        scripts.setVisible(true);
        scripts.setBounds(x, top, w, maxY - top + 11);
        int cx = x;
        int cy = top;
        for (final var c : scripts.children()) {
            final Button b = (Button) c;
            final int cw = font.width(b.label()) + 8;
            if (cx + cw > x + w) {
                cx = x;
                cy += 12;
            }
            b.setVisible(cy <= maxY);
            b.setBounds(cx, cy, cw, 11);
            b.setPrimary(b.label().equals(script));
            cx += cw + 3;
        }
    }

    private void renderJobRow(final GuiGraphics g, final UiContext ctx, final AutomationPayload.JobRow j, final int index,
                              final int x, final int y, final int w, final int h, final boolean hovered, final boolean selected) {
        final Font font = ctx.font();
        ctx.skin().listRow(g, x, y, w, h, false, false);
        final int typeX = jobColumns.columnX(1);
        final int triggerX = jobColumns.columnX(2);
        Draw.text(g, font, Texts.clip(font, j.name(), typeX - x - 6), x + 2, y + 3, j.paused() ? ctx.skin().dim() : ctx.skin().text());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(j.type()), triggerX - typeX - 4), typeX, y + 3,
                ctx.skin().dim());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(j.trigger()), (x + w - 22) - triggerX - 4), triggerX,
                y + 3, j.paused() ? PALETTE.get().warn() : PALETTE.get().good());
        // Pause/resume + delete glyphs.
        Draw.text(g, font, j.paused() ? ">" : "=", x + w - 22, y + 3, ctx.skin().text());
        Draw.text(g, font, GameText.resolve(AutomationManagerTexts.DELETE_MARK), x + w - 10, y + 3,
                PALETTE.get().delete());
    }

    private void jobClicked(final int index, final int button, final double mx, final double my) {
        if (data == null || button != 0 || index < 0 || index >= data.jobs().size()) {
            return;
        }
        final AutomationPayload.JobRow j = data.jobs().get(index);
        final int ppX = jobList.right() - 22;
        final int delX = jobList.right() - 10;
        if (mx >= delX - 2) {
            action(j.name(), JobActionPayload.ACTION_DELETE);
        } else if (mx >= ppX - 2) {
            action(j.name(), j.paused() ? JobActionPayload.ACTION_RESUME : JobActionPayload.ACTION_PAUSE);
        }
    }

    private void action(final String name, final int act) {
        PacketDistributor.sendToServer(new JobActionPayload(host, monitorPos, name, act));
    }

    private void create() {
        final String item = newType == CreateAutomationJobPayload.TYPE_IQL_SCRIPT ? script : itemField.edit();
        PacketDistributor.sendToServer(new CreateAutomationJobPayload(host, monitorPos, newType,
                nameField.edit(), item, parseLong(amountField.edit()), fromField.edit(), toField.edit(), intervalField.edit()));
        for (final TextField f : List.of(nameField, itemField, amountField, intervalField, fromField, toField)) {
            f.set("");
        }
        script = "";
        root.focus(null);
    }

    private static long parseLong(final String s) {
        final String digits = s.trim();
        if (digits.isEmpty()) {
            return 1;
        }
        try {
            return Math.max(1, Long.parseLong(digits));
        } catch (final NumberFormatException e) {
            // Digits beyond the range of a long saturate instead of silently turning into 1.
            return digits.chars().allMatch(Character::isDigit) ? Long.MAX_VALUE : 1;
        }
    }

    // input

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (root.mouseScrolled(lastMouseX, lastMouseY, delta)) {
            return true;
        }
        jobList.setScroll(jobList.scroll() + (delta > 0 ? -1 : 1));
        return true;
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
        return root.keyPressed(key, scanCode, modifiers);
    }

    /** The manager's colours, as the palette above names them. */
    private record Colours(int good, int warn, int delete, int engineOn, int engineOff) {
    }
}
