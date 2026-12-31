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
import dev.jstech.computers.operation.payload.AskSetupPayload;
import dev.jstech.computers.operation.payload.CancelSetupPayload;
import dev.jstech.computers.operation.payload.SetupProgressPayload;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.ProgressBar;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The window a program's setup shows while the machine copies it.
 *
 * <p>It owns nothing: the job lives on the machine and this only draws what the machine last said,
 * which is why closing it changes nothing and why Cancel is a request rather than an act. It wears the
 * desktop it opens on, the way a setup did in each decade: a blue strip beside the text on Frames 95, a
 * white wizard page on XP, a flat card on Frames 11 and the Linux desktops.
 */
@PaletteHolder
public final class SetupApp implements IDesktopApp {

    /** The window key, one per desktop: a machine sets one thing up at a time. */
    public static final String KEY = WindowKeys.SETUP;

    /** Setup's own colours, {@code jsc:app/setup}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/setup",
            new Colours(0xFF000080, 0xFF1084D0, 0xFFFFFFFF, 0xFFA9B4CC, 0xFF4E5C78, 0xFF8891A2));

    /** The box with a disc coming out of it that every setup window wears, whatever it installs. */
    private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "setup");

    private static final int STRIP_W = 42;
    private static final int HEADER_H = 24;
    private static final int BUTTON_W = 44;
    private static final int BUTTON_H = 12;
    private static final int BAR_H = 9;
    /* Where the publisher's line and the body start on a window with neither a strip nor a header band. */
    private static final int PUBLISHER_Y = 18;
    private static final int BODY_TOP = 30;
    /* Where the headline starts beside the icon, the room kept at the edges, and the height of a line of a refusal. */
    private static final int HEADLINE_X = 26;
    private static final int EDGE = 6;
    private static final int LINE_H = 10;
    /* The window's least size, and the widest a line may make it before the line is cut short instead. */
    private static final int LEAST_W = 160;
    /* From the top of the body: its two lines, the bar and the figure under it, and the room kept below that. */
    private static final int LEAST_H = DesktopWindow.windowHeightFor(BODY_TOP + 11 + 12 + BAR_H + 3 + LINE_H + EDGE);
    private static final int MOST_LINE_W = 240;
    /** How long a finished setup keeps its window up before going on its own, in milliseconds. */
    private static final long LINGER_MS = 2500;

    private final IHostAddress host;
    private final String os;
    private OsSkin skin = OsSkin.fallback();

    @Nullable
    private SetupProgressPayload state;
    private long overSince;
    /* What the words asked of the window as they were last drawn, and a refusal's reason as it was folded then. */
    private int leastW = LEAST_W;
    private int leastH = LEAST_H;
    private List<String> reason = List.of();

    private final Panel root = new Panel();
    private final Label headline;
    private final Label line;
    private final Label detail;
    private final ProgressBar bar;
    private final Label percent;
    private final Button cancel;
    private final Button close;

    public SetupApp(final IHostAddress host, final String os) {
        this.host = host;
        this.os = os;
        this.headline = this.root.add(new Label(this::headlineText));
        this.line = this.root.add(new Label(this::lineText));
        this.detail = this.root.add(new Label(this::detailText, Label.Tone.DIM));
        this.bar = this.root.add(new ProgressBar(() -> this.state == null ? 0 : this.state.permille() / 10));
        this.percent = this.root.add(new Label(this::percentText, Label.Tone.DIM));
        this.cancel = this.root.add(new Button(GameText.resolve(SetupTexts.CANCEL), () ->
                PacketDistributor.sendToServer(new CancelSetupPayload(this.host))));
        this.close = this.root.add(new Button(GameText.resolve(SetupTexts.CLOSE), () -> ActiveDesktop.requestClose(KEY))
                .setPrimary(true));
        this.close.setVisible(false);
    }

    /** Takes the machine's latest word on the job. */
    public void accept(final SetupProgressPayload payload) {
        final boolean wasOver = this.state != null && this.state.over();
        this.state = payload;
        if (payload.over() && !wasOver) {
            this.overSince = System.currentTimeMillis();
        }
        this.cancel.setVisible(!payload.over());
        this.close.setVisible(payload.over());
        // A refusal's reason and what is left to do are a sentence or two, folded over as many lines as they take
        // instead of the one line, and over where the bar was.
        this.line.setVisible(!told());
        this.bar.setVisible(!payload.over() || payload.state() == SetupProgressPayload.STATE_DONE && !advised());
        this.percent.setVisible(this.bar.visible());
    }

    /** The setup went on while nobody was at the screen, so how it stands now is asked. */
    @Override
    public void onRestored() {
        if (this.state != null && !this.state.over()) {
            PacketDistributor.sendToServer(new AskSetupPayload(this.host, this.state.programId()));
        }
    }

    /**
     * What the window ends on, line by line as it shows it: a refused setup's reason, or what a finished one leaves to
     * do; empty while there is neither, or none drawn yet.
     */
    public List<String> reasonShown() {
        return this.reason;
    }

    /* Whether the window ends on a sentence or two to be read: a refusal's reason, or what is left to do. */
    private boolean told() {
        return advised() || this.state != null && this.state.state() == SetupProgressPayload.STATE_REFUSED;
    }

    /* Whether the setup is done and leaves the player something to do, which the machine worded. */
    private boolean advised() {
        return this.state != null && this.state.state() == SetupProgressPayload.STATE_DONE
                && !this.state.message().isEmpty();
    }

    /* Whether what was set up has no window of its own to look for in the Start menu. */
    private boolean background() {
        final ResourceLocation id = this.state == null ? null : ResourceLocation.tryParse(this.state.programId());
        final ProgramSpec program = id == null ? null : OsRegistry.getProgram(id);
        return program != null && program.kind().runsInBackground();
    }

    /* What the labels say */

    private String headlineText() {
        if (this.state == null) {
            return GameText.resolve(SetupTexts.SETUP);
        }
        final boolean removing = this.state.removing();
        final String name = this.state.name();
        return switch (this.state.state()) {
            case SetupProgressPayload.STATE_DONE ->
                    GameText.resolve((removing ? SetupTexts.WAS_REMOVED : SetupTexts.IS_INSTALLED).with(name));
            case SetupProgressPayload.STATE_REFUSED ->
                    GameText.resolve((removing ? SetupTexts.CANNOT_REMOVE : SetupTexts.CANNOT_INSTALL).with(name));
            case SetupProgressPayload.STATE_CANCELLED -> GameText.resolve(SetupTexts.CANCELLED);
            default -> this.skin.glossForm()
                    ? GameText.resolve((removing ? SetupTexts.REMOVING : SetupTexts.INSTALLING).with(name)) : name;
        };
    }

    private String lineText() {
        if (this.state == null) {
            return "";
        }
        final boolean removing = this.state.removing();
        return switch (this.state.state()) {
            case SetupProgressPayload.STATE_DONE -> GameText.resolve(advised() ? this.state.message()
                    : (removing ? SetupTexts.FILES_GONE : background() ? SetupTexts.IN_BACKGROUND
                            : SetupTexts.IN_START_MENU).text());
            case SetupProgressPayload.STATE_REFUSED -> GameText.resolve(this.state.message());
            case SetupProgressPayload.STATE_CANCELLED ->
                    GameText.resolve(removing ? SetupTexts.NOTHING_REMOVED : SetupTexts.NOTHING_INSTALLED);
            default -> GameText.resolve(removing ? SetupTexts.REMOVING_FROM.with(this.state.name())
                    : SetupTexts.COPYING.text());
        };
    }

    private String detailText() {
        if (this.state == null || this.state.over()) {
            return "";
        }
        return GameText.resolve(SetupTexts.PHASE.with(this.state.phase()));
    }

    private String percentText() {
        return this.state == null ? "" : GameText.resolve(SetupTexts.PERCENT.with(this.state.permille() / 10));
    }

    private String subtitle() {
        if (this.state == null) {
            return "";
        }
        final String size = this.state.sizeMb() > 0 ? GameText.resolve(SetupTexts.SIZE.with(this.state.sizeMb())) : "";
        final String from = this.state.source().isEmpty() ? ""
                : GameText.resolve(SetupTexts.FROM.with(this.state.source()));
        final StringBuilder out = new StringBuilder(this.state.house());
        for (final String part : new String[] {size, from}) {
            if (!part.isEmpty()) {
                out.append(out.isEmpty() ? "" : "  ").append(part);
            }
        }
        return out.toString();
    }

    /* IDesktopApp */

    @Override
    public String title() {
        return GameText.resolve(this.state == null ? SetupTexts.SETUP.text()
                : SetupTexts.SETUP_OF.with(this.state.name()));
    }

    @Override
    public ResourceLocation iconId() {
        return ICON;
    }

    @Override
    public int defaultWidth() {
        return 198;
    }

    @Override
    public int defaultHeight() {
        return LEAST_H;
    }

    /* The window is never smaller than its words: it grows as a longer line, or a refusal's reason, comes. */
    @Override
    public int minWidth() {
        return this.leastW;
    }

    @Override
    public int minHeight() {
        return this.leastH;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        // One that leaves the player something to do stays up until they have read it.
        if (this.state != null && this.state.state() == SetupProgressPayload.STATE_DONE && !advised()
                && System.currentTimeMillis() - this.overSince > LINGER_MS) {
            ActiveDesktop.requestClose(KEY);
        }
        this.skin.panel(g, x, y, width, height);
        final int textX;
        int rowY;
        final ResourceLocation icon = this.state == null ? null
                : ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, this.state.programId().contains(":")
                        ? this.state.programId().substring(this.state.programId().indexOf(':') + 1)
                        : this.state.programId());
        switch (this.skin.form()) {
            case BEVEL, GNOME1 -> {
                // The blue strip a setup of the nineties kept beside its text, darker at the top.
                g.fillGradient(x, y, x + STRIP_W, y + height, PALETTE.get().stripTop(), PALETTE.get().stripBottom());
                if (icon != null) {
                    ProgramIcons.draw(g, x + (STRIP_W - 16) / 2, y + 8, 16, 16, icon, this.os);
                }
                textX = x + STRIP_W + 6;
                rowY = y + 6;
            }
            case LUNA, AERO -> {
                // The white header band of a wizard page, the icon at its left and the name beside it.
                g.fill(x, y, x + width, y + HEADER_H, PALETTE.get().header());
                g.fill(x, y + HEADER_H, x + width, y + HEADER_H + 1, PALETTE.get().headerRule());
                if (icon != null) {
                    ProgramIcons.draw(g, x + 5, y + 4, 16, 16, icon, this.os);
                }
                textX = x + 6;
                rowY = y + HEADER_H + 6;
            }
            default -> {
                if (icon != null) {
                    ProgramIcons.draw(g, x + 6, y + 6, 16, 16, icon, this.os);
                }
                textX = x + 6;
                rowY = y + BODY_TOP;
            }
        }
        final int right = x + width - EDGE;
        final int textW = right - textX;
        final boolean strip = this.skin.form() == OsSkin.Form.BEVEL || this.skin.form() == OsSkin.Form.GNOME1;
        this.leastW = Math.max(LEAST_W, DesktopWindow.windowWidthFor(
                roomFor(font, strip ? textX - x : HEADLINE_X, textX - x, strip ? "" : subtitle())));
        if (this.skin.glossForm()) {
            // The header carries the headline and the publisher; the body starts below it.
            this.headline.setBounds(x + HEADLINE_X, y + 4, width - HEADLINE_X - EDGE, 10);
            Draw.text(g, font, font.plainSubstrByWidth(subtitle(), width - HEADLINE_X - EDGE), x + HEADLINE_X, y + 14,
                    PALETTE.get().publisher());
        } else if (strip) {
            this.headline.setBounds(textX, rowY, textW, 10);
            rowY += 12;
        } else {
            // The publisher's line a whole line under the headline, which it overlapped by a row of pixels.
            this.headline.setBounds(x + HEADLINE_X, y + 6, width - HEADLINE_X - EDGE, 10);
            Draw.text(g, font, font.plainSubstrByWidth(subtitle(), width - HEADLINE_X - EDGE), x + HEADLINE_X,
                    y + PUBLISHER_Y,
                    this.skin.isDark() ? PALETTE.get().publisherOnDark() : PALETTE.get().publisher());
        }
        reason(g, font, textX, rowY, textW);
        this.leastH = this.reason.isEmpty() ? LEAST_H : Math.max(LEAST_H, DesktopWindow.windowHeightFor(
                rowY - y + this.reason.size() * LINE_H + EDGE + BUTTON_H + EDGE));
        this.line.setBounds(textX, rowY, textW, 10);
        rowY += 11;
        this.detail.setBounds(textX, rowY, textW, 10);
        rowY += 12;
        // The bar stops short of the button's column, so the two never sit on top of each other.
        this.bar.setBounds(textX, rowY, textW - BUTTON_W - 6, BAR_H);
        rowY += BAR_H + 3;
        this.percent.setBounds(textX, rowY, 40, 10);
        final int buttonY = y + height - BUTTON_H - 5;
        this.cancel.setBounds(right - BUTTON_W, buttonY, BUTTON_W, BUTTON_H);
        this.close.setBounds(right - BUTTON_W, buttonY, BUTTON_W, BUTTON_H);
        this.root.render(g, new UiContext(this.skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.root.mouseClicked(mouseX, mouseY, button);
    }

    /*
     * How wide the content must be for the headline, the publisher's line where one is drawn, and the line under
     * them, the sentence it ends on aside, which folds.
     */
    private int roomFor(final Font font, final int headlineX, final int lineX, final String publisher) {
        final int headlineW = headlineX
                + Math.min(MOST_LINE_W, Math.max(font.width(headlineText()), font.width(publisher)));
        final int lineW = told() ? 0 : lineX + Math.min(MOST_LINE_W, font.width(lineText()));
        return Math.max(headlineW, lineW) + EDGE;
    }

    /* What the window ends on, folded to the room there is; nothing while it ends on no sentence of its own. */
    private void reason(final GuiGraphics g, final Font font, final int x, final int y, final int room) {
        this.reason = !told() ? List.of() : font.getSplitter().splitLines(lineText(), Math.max(1, room), Style.EMPTY)
                .stream().map(FormattedText::getString).map(String::strip).toList();
        int rowY = y;
        for (final String words : this.reason) {
            this.skin.drawText(g, font, words, x, rowY, this.skin.text());
            rowY += LINE_H;
        }
    }

    /**
     * Setup's own colours: the blue strip of the oldest setups from top to bottom, the white header band of a
     * wizard page and the rule under it, and the publisher's line on a light window and on a dark one.
     */
    private record Colours(int stripTop, int stripBottom, int header, int headerRule, int publisher,
                           int publisherOnDark) {
    }
}
