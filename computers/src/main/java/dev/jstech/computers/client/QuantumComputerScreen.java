/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.client.assembly.AssemblyPainter;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.computers.gui.layout.QuantumComputerLayout;
import dev.jstech.computers.hardware.QpuSpec;
import dev.jstech.computers.menu.QuantumComputerMenu;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.QuantumComputerPayload;
import dev.jstech.computers.program.OperationPalette;
import dev.jstech.computers.quantum.Cryostat;
import dev.jstech.computers.quantum.QuantumJob;
import dev.jstech.computers.quantum.QuantumProblem;
import dev.jstech.computers.quantum.QuantumStatus;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Inventory;

/**
 * The quantum computer's console (computers/docs/design/quantum.md), in the Exa's skin: its header with its name and
 * state; its cryostat with every plate's temperature and, while it is not ready, what it is doing or lacks; on the
 * right its power button over its qubits, its gates, its mixing chamber and its draw; under them the problems its
 * network handed it, the CALIBRATE and HELIUM LINE switches and the lamps.
 */
public class QuantumComputerScreen extends AbstractComputerScreen<QuantumComputerMenu> {

    /* What each kind of problem in the queue reads as. */
    private static final Map<QuantumProblem.Kind, TextKey> PROBLEMS = Map.of(
            QuantumProblem.Kind.CRAFT_PLAN, QuantumComputerTexts.CRAFT_PLAN,
            QuantumProblem.Kind.ROUTES, QuantumComputerTexts.ROUTES,
            QuantumProblem.Kind.SCHEDULE, QuantumComputerTexts.SCHEDULE,
            QuantumProblem.Kind.WALLET_KEY, QuantumComputerTexts.WALLET_KEY);
    private static final Box POWER = new Box(QuantumComputerLayout.RIGHT_X, QuantumComputerLayout.POWER_Y,
            QuantumComputerLayout.RIGHT_W, QuantumComputerLayout.POWER_H);
    private static final Box CALIBRATE = new Box(QuantumComputerLayout.SERVICE_X, QuantumComputerLayout.CALIBRATE_Y,
            QuantumComputerLayout.SERVICE_W, QuantumComputerLayout.SWITCH_H);
    private static final Box HELIUM_LINE = new Box(QuantumComputerLayout.SERVICE_X, QuantumComputerLayout.HELIUM_Y,
            QuantumComputerLayout.SERVICE_W, QuantumComputerLayout.SWITCH_H);
    private static final Box CRYOSTAT = new Box(QuantumComputerLayout.CRYOSTAT_X, QuantumComputerLayout.CRYOSTAT_Y,
            QuantumComputerLayout.CRYOSTAT_W, QuantumComputerLayout.CRYOSTAT_H);
    private static final Box LAMPS = new Box(QuantumComputerLayout.SERVICE_X, QuantumComputerLayout.LAMPS_Y,
            QuantumComputerLayout.SERVICE_W, QuantumComputerLayout.LAMPS_H);
    private static final int TIP_WIDTH = 200;
    private static final long MILLION = 1_000_000L;
    private static final long BILLION = 1_000_000_000L;
    private static final String NO_FIGURE = "--";
    private static final int FADED = 150;
    private static final float ROW_MIX = 0.5F;
    /* Where the draw's gauge is marked, and where it turns from green. */
    private static final double DRAW_MARK = 0.7;
    private static final double DRAW_FULL = 0.9;

    public QuantumComputerScreen(final QuantumComputerMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.imageWidth = QuantumComputerLayout.WIDTH;
        this.imageHeight = QuantumComputerLayout.HEIGHT;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
    }

    /** The plain panel: the console is a machine's own, not a monitor. */
    @Override
    public MonitorFrameStyle.Geometry frameBounds() {
        return new MonitorFrameStyle.Geometry(leftPos, topPos, imageWidth, imageHeight, topPos + imageHeight);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (button == 0 && over(mouseX, mouseY, POWER)) {
            return press(QuantumComputerPayload.POWER);
        }
        if (button == 0 && over(mouseX, mouseY, CALIBRATE)) {
            return press(QuantumComputerPayload.CALIBRATE);
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** The machine is the Exa's, so its console wears the Exa's skin. */
    @Override
    protected Era screenEra() {
        return HardwareEra.EXA;
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final QuantumComputerBlockEntity computer = menu.computer();
        final QuantumStatus status = computer.shown();
        final int x = leftPos;
        final int y = topPos;
        JsTechTheme.window(g, x, y, imageWidth, imageHeight);
        header(g, computer, status, x, y);
        cryostat(g, computer, status, x, y);
        readouts(g, computer, status, x, y, mouseX, mouseY);
        jobs(g, computer, x, y);
        service(g, computer, status, x, y);
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
        // Every word is drawn with the panel in renderBg; the game's own title and inventory caption are not shown.
    }

    @Override
    protected void renderTooltip(final GuiGraphics g, final int mouseX, final int mouseY) {
        final TextKey tip = over(mouseX, mouseY, CALIBRATE) ? QuantumComputerTexts.CALIBRATE_TIP
                : over(mouseX, mouseY, HELIUM_LINE) ? QuantumComputerTexts.HELIUM_LINE_TIP : null;
        final QuantumComputerBlockEntity computer = menu.computer();
        if (computer.shown() == QuantumStatus.NOT_BUILT && !computer.note().isEmpty()
                && over(mouseX, mouseY, CRYOSTAT)) {
            // The first block its structure is short of, as every built machine says it.
            g.renderTooltip(font, font.split(GameText.component(computer.note()), TIP_WIDTH), mouseX, mouseY);
            return;
        }
        if (tip != null) {
            g.renderTooltip(font, font.split(GameText.component(tip), TIP_WIDTH), mouseX, mouseY);
            return;
        }
        super.renderTooltip(g, mouseX, mouseY);
    }

    /* The header: the title, the machine's name in its well, its state with its lamp. */
    private void header(final GuiGraphics g, final QuantumComputerBlockEntity computer, final QuantumStatus status,
                        final int x, final int y) {
        JsTechTheme.headerBar(g, x + QuantumComputerLayout.HEADER_X, y + QuantumComputerLayout.HEADER_Y,
                QuantumComputerLayout.HEADER_W);
        final String title = GameText.resolve(QuantumComputerTexts.TITLE);
        JsTechTheme.text(g, font, title, x + AssemblyGeometry.TITLE_X, y + AssemblyGeometry.TITLE_Y,
                JsTechTheme.accent());
        final int wellLeft = x + AssemblyGeometry.TITLE_X + font.width(title) + 6;
        final int wellRight = x + QuantumComputerLayout.WELL_RIGHT;
        g.fill(wellLeft, y + AssemblyGeometry.WELL_TOP, wellRight, y + AssemblyGeometry.WELL_BOTTOM,
                JsTechTheme.track());
        AssemblyPainter.frame(g, wellLeft, y + AssemblyGeometry.WELL_TOP, wellRight, y + AssemblyGeometry.WELL_BOTTOM,
                JsTechTheme.line());
        JsTechTheme.text(g, font, font.plainSubstrByWidth(computer.hostname(), wellRight - wellLeft - 6),
                wellLeft + 3, y + AssemblyGeometry.TITLE_Y, JsTechTheme.text());
        final String word = GameText.resolve(status.word());
        final int colour = stateColour(status);
        final int stateX = x + imageWidth - AssemblyGeometry.TITLE_X - font.width(word);
        JsTechTheme.text(g, font, word, stateX, y + AssemblyGeometry.TITLE_Y, colour);
        AssemblyPainter.drawLamp(g, stateX - 7, y + AssemblyGeometry.TITLE_Y + 3, colour, true);
    }

    /* The cryostat, and at its foot what it is doing while it is not ready, or what it lacks. */
    private void cryostat(final GuiGraphics g, final QuantumComputerBlockEntity computer, final QuantumStatus status,
                          final int x, final int y) {
        JsTechTheme.panel(g, x + QuantumComputerLayout.PANEL_X, y + QuantumComputerLayout.PANEL_Y,
                QuantumComputerLayout.PANEL_W, QuantumComputerLayout.PANEL_H);
        JsTechTheme.textS(g, font, GameText.resolve(QuantumComputerTexts.CRYOSTAT),
                x + QuantumComputerLayout.CAPTION_X, y + QuantumComputerLayout.CAPTION_Y, JsTechTheme.dim());
        // The maker's stripes, as its mark is drawn.
        for (int row = 0; row < QuantumComputerLayout.STRIPES_H; row += 2) {
            final int sy = y + QuantumComputerLayout.CAPTION_Y + row;
            g.fill(x + QuantumComputerLayout.STRIPES_X, sy,
                    x + QuantumComputerLayout.STRIPES_X + QuantumComputerLayout.STRIPES_W, sy + 1,
                    JsTechTheme.accent());
        }
        final boolean cold = computer.coldShown() >= QuantumComputerBlockEntity.WHOLE;
        CryostatPicture.draw(g, font, x, y, computer.coldShown() / (double) QuantumComputerBlockEntity.WHOLE, !cold,
                !computer.moduleStack().isEmpty(), computer.solving());
        final int share = status == QuantumStatus.CALIBRATING ? computer.calibratedShown() : computer.coldShown();
        final Text doing = doing(computer, status, share / 10);
        if (doing.isEmpty()) {
            return;
        }
        // Beside the chandelier, from the foot up: what it is doing, and over it what cost it its calibration.
        final List<String> lines = lines(GameText.resolve(doing));
        int row = lines.size();
        for (final String line : lines) {
            row--;
            JsTechTheme.textS(g, font, line, x + QuantumComputerLayout.DOING_X, y + QuantumComputerLayout.DOING_Y
                    - row * QuantumComputerLayout.DOING_PITCH, JsTechTheme.amber());
        }
        final QuantumStatus lost = computer.lostTo();
        if (lost != QuantumStatus.OFF && !status.lacking()) {
            final List<String> why = lines(GameText.resolve(QuantumComputerTexts.LOST_TO.with(lost.word())));
            row = lines.size() + why.size();
            for (final String line : why) {
                row--;
                JsTechTheme.textS(g, font, line, x + QuantumComputerLayout.DOING_X, y + QuantumComputerLayout.DOING_Y
                        - row * QuantumComputerLayout.DOING_PITCH, JsTechTheme.dim());
            }
        }
        if (status == QuantumStatus.COOLING || status == QuantumStatus.CALIBRATING) {
            final int bx = x + QuantumComputerLayout.DOING_X;
            final int by = y + QuantumComputerLayout.BAR_Y;
            g.fill(bx, by, bx + QuantumComputerLayout.BAR_W, by + QuantumComputerLayout.BAR_H, JsTechTheme.track());
            g.fill(bx, by, bx + QuantumComputerLayout.BAR_W * share / QuantumComputerBlockEntity.WHOLE,
                    by + QuantumComputerLayout.BAR_H, JsTechTheme.amber());
        }
    }

    /* The right column: the power button, the processor's qubits and gates, its mixing chamber and the draw. */
    private void readouts(final GuiGraphics g, final QuantumComputerBlockEntity computer, final QuantumStatus status,
                          final int x, final int y, final int mouseX, final int mouseY) {
        AssemblyPainter.drawPower(g, font, x, y, POWER, GameText.resolve(QuantumComputerTexts.POWER),
                over(mouseX, mouseY, POWER), true, computer.switchedOn() ? JsTechTheme.green() : JsTechTheme.dim());
        final QpuSpec spec = computer.spec();
        final boolean ready = status == QuantumStatus.ONLINE && spec != null;
        AssemblyPainter.drawReadout(g, font, x, y, readout(0), GameText.resolve(QuantumComputerTexts.QUBITS),
                GameText.resolve(ready ? QuantumComputerTexts.LOGICAL.with(spec.logicalQubits())
                        : QuantumComputerTexts.NONE_YET.text()), ready ? JsTechTheme.accent() : JsTechTheme.dim());
        AssemblyPainter.drawReadout(g, font, x, y, readout(1), GameText.resolve(QuantumComputerTexts.GATES),
                ready ? GameText.resolve(gates(spec.gateBudget())) : NO_FIGURE,
                ready ? JsTechTheme.text() : JsTechTheme.dim());
        final double cold = computer.coldShown() / (double) QuantumComputerBlockEntity.WHOLE;
        AssemblyPainter.drawReadout(g, font, x, y, readout(2), GameText.resolve(QuantumComputerTexts.MIXING),
                Cryostat.written(Cryostat.Stage.MIXING.kelvin(cold)),
                cold >= 1.0 ? JsTechTheme.green() : JsTechTheme.amber());
        final int most = spec == null ? 0 : spec.watts();
        final double share = most <= 0 ? 0.0 : computer.wattsShown() / (double) most;
        final String label = GameText.resolve(QuantumComputerTexts.DRAW);
        AssemblyPainter.drawReadout(g, font, x, y, readout(3), label, GameText.resolve(
                QuantumComputerTexts.DRAW_VALUE.with(kilowatts(computer.wattsShown()), kilowatts(most))),
                JsTechTheme.text());
        AssemblyPainter.drawGauge(g, font, x, y, readout(3), label, share, JsTechTheme.green(), DRAW_MARK, DRAW_FULL);
    }

    /* The problems its network handed it, where a computer keeps its inventory: it holds no items. */
    private void jobs(final GuiGraphics g, final QuantumComputerBlockEntity computer, final int x, final int y) {
        JsTechTheme.panel(g, x + QuantumComputerLayout.JOBS_X, y + QuantumComputerLayout.JOBS_Y,
                QuantumComputerLayout.JOBS_W, QuantumComputerLayout.JOBS_H);
        JsTechTheme.textS(g, font, GameText.resolve(QuantumComputerTexts.OPERATIONS),
                x + QuantumComputerLayout.JOBS_X + 4, y + QuantumComputerLayout.JOBS_Y + 3, JsTechTheme.dim());
        final List<QuantumJob> jobs = computer.jobs();
        final int ground = AssemblyPainter.mix(JsTechTheme.panel(), JsTechTheme.screen(), ROW_MIX);
        for (int n = 0; n < Math.min(QuantumComputerLayout.JOBS, jobs.size()); n++) {
            final QuantumJob job = jobs.get(n);
            final int rx = x + QuantumComputerLayout.JOB_X;
            final int ry = y + QuantumComputerLayout.jobY(n);
            g.fill(rx, ry, rx + QuantumComputerLayout.JOB_W, ry + QuantumComputerLayout.JOB_H, ground);
            JsTechTheme.text(g, font, OperationPalette.labelFor(job.problem().kind() == QuantumProblem.Kind.WALLET_KEY
                    ? OperationRecord.TYPE_CRACK : OperationRecord.TYPE_OPTIMIZE), rx + 3, ry + 2,
                    JsTechTheme.accent());
            final String state = GameText.resolve(stateOf(job));
            JsTechTheme.textS(g, font, state, rx + QuantumComputerLayout.JOB_W - 2 - JsTechTheme.widthS(font, state),
                    ry + 2, job.state() == QuantumJob.State.RUNNING ? JsTechTheme.green()
                            : job.state() == QuantumJob.State.HELD ? JsTechTheme.amber() : JsTechTheme.dim());
            JsTechTheme.textS(g, font, GameText.resolve(PROBLEMS.get(job.problem().kind())
                    .with(job.problem().choices(), job.problem().qubits())), rx + 3, ry + 11, JsTechTheme.dim());
        }
    }

    /* The CALIBRATE switch, the HELIUM LINE switch faded, and the lamps: cold, control and network. */
    private void service(final GuiGraphics g, final QuantumComputerBlockEntity computer, final QuantumStatus status,
                         final int x, final int y) {
        AssemblyPainter.drawSwitch(g, font, x, y, CALIBRATE, GameText.resolve(QuantumComputerTexts.CALIBRATE),
                status == QuantumStatus.CALIBRATING);
        AssemblyPainter.drawSwitch(g, font, x, y, HELIUM_LINE, GameText.resolve(QuantumComputerTexts.HELIUM_LINE),
                false);
        // Liquid helium is J's Industrial's to give: the switch is there but cannot be thrown, drawn faded.
        final int hx = x + HELIUM_LINE.x();
        final int hy = y + HELIUM_LINE.y();
        g.fill(hx, hy, hx + HELIUM_LINE.w(), hy + HELIUM_LINE.h(),
                AssemblyPainter.withAlpha(JsTechTheme.screen(), FADED));
        final String[] captions = {GameText.resolve(QuantumComputerTexts.LAMP_COLD),
            GameText.resolve(QuantumComputerTexts.LAMP_CONTROL), GameText.resolve(QuantumComputerTexts.LAMP_NET)};
        final boolean[] lit = {computer.coldShown() >= QuantumComputerBlockEntity.WHOLE,
            computer.wattsShown() > 0, computer.linked()};
        final int[] colours = {JsTechTheme.green(), JsTechTheme.accent(), JsTechTheme.accent()};
        AssemblyPainter.drawLamps(g, font, x, y, LAMPS, captions, lit, colours);
    }

    /* {@code words} in lines that keep clear of the chandelier. */
    private List<String> lines(final String words) {
        return font.getSplitter().splitLines(words, QuantumComputerLayout.DOING_W * 4 / 3, Style.EMPTY).stream()
                .limit(QuantumComputerLayout.DOING_LINES).map(FormattedText::getString).map(String::strip).toList();
    }

    private boolean press(final int action) {
        send(new QuantumComputerPayload(menu.computerPos(), action));
        return true;
    }

    private boolean over(final double mouseX, final double mouseY, final Box box) {
        return hover((int) Math.floor(mouseX), (int) Math.floor(mouseY), box.x(), box.y(), box.w(), box.h());
    }

    /* What it is doing at {@code percent}, or what it lacks; nothing to say once ready or switched off. */
    private static Text doing(final QuantumComputerBlockEntity computer, final QuantumStatus status,
                              final int percent) {
        return switch (status) {
            case COOLING -> QuantumComputerTexts.COOLING_DOWN.with(percent);
            case CALIBRATING -> QuantumComputerTexts.CALIBRATING_NOW.with(percent);
            case NO_MODULE -> QuantumComputerTexts.SET_A_MODULE.text();
            case NO_POWER -> QuantumComputerTexts.WANTS_POWER.text();
            case NO_WATER -> QuantumComputerTexts.WANTS_WATER.text();
            case NO_HELIUM -> QuantumComputerTexts.WANTS_HELIUM.with(computer.mixtureShown(),
                    QuantumComputerBlockEntity.MIXTURE);
            case NOT_BUILT -> QuantumComputerTexts.STRUCTURE_SHORT.text();
            case DAMAGED -> QuantumComputerTexts.WANTS_REPAIR.text();
            case BAD_VOLTAGE -> QuantumComputerTexts.WANTS_ITS_VOLTAGE.text();
            case BLOWN_FUSE -> QuantumComputerTexts.WANTS_A_FUSE.text();
            case HELD_BY_REDSTONE -> QuantumComputerTexts.HELD_STILL.text();
            case OFF, ONLINE -> Text.EMPTY;
        };
    }

    private static Text stateOf(final QuantumJob job) {
        return switch (job.state()) {
            case RUNNING -> QuantumComputerTexts.RUNNING.with(job.percent());
            case QUEUED -> QuantumComputerTexts.QUEUED.text();
            case HELD -> QuantumComputerTexts.HELD.text();
        };
    }

    private static int stateColour(final QuantumStatus status) {
        return switch (status) {
            case ONLINE -> JsTechTheme.green();
            case COOLING, CALIBRATING, NO_MODULE -> JsTechTheme.amber();
            case NO_POWER, NO_WATER, NO_HELIUM, NOT_BUILT, DAMAGED, BAD_VOLTAGE, BLOWN_FUSE, HELD_BY_REDSTONE ->
                    JsTechTheme.red();
            case OFF -> JsTechTheme.dim();
        };
    }

    private static Text gates(final long budget) {
        return budget >= BILLION ? QuantumComputerTexts.BILLIONS_A_JOB.with(budget / BILLION)
                : QuantumComputerTexts.MILLIONS_A_JOB.with(budget / MILLION);
    }

    private static int kilowatts(final int watts) {
        return (int) Math.round(watts / 1000.0);
    }

    private static Box readout(final int index) {
        return new Box(QuantumComputerLayout.RIGHT_X, QuantumComputerLayout.readoutY(index),
                QuantumComputerLayout.RIGHT_W, QuantumComputerLayout.READOUT_H);
    }
}
