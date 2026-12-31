/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.FramesEmblem;
import dev.jstech.computers.gui.layout.InstallerLayout;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.ServerEditions;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerPage;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * The graphical half of Frames Server 2003's Setup (computers/docs/design/operating-systems.md): Frames XP's ground and
 * steps under the server's own name, and while it copies, what the computer will be good for in place of XP's mark. Its
 * colours are {@code jsc:installer/frames_server_2003}.
 */
@PaletteHolder
@TextHolder
public final class ServerSetupFrame {

    /* A system's own name, which no language changes. */
    private static final Text SYSTEM = Text.literal("Frames Server 2003");
    private static final TextKey COLLECTING = TextKey.of("jsc.installer.server.collecting", "Collecting information");
    private static final TextKey UPDATE = TextKey.of("jsc.installer.server.update", "Dynamic Update");
    private static final TextKey PREPARING = TextKey.of("jsc.installer.server.preparing", "Preparing installation");
    private static final TextKey INSTALLING = TextKey.of("jsc.installer.server.installing", "Installing Frames");
    private static final TextKey FINALIZING = TextKey.of("jsc.installer.server.finalizing",
            "Finalizing installation");
    private static final TextKey[] STEPS = {COLLECTING, UPDATE, PREPARING, INSTALLING, FINALIZING};
    private static final TextKey COMPLETE_IN = TextKey.of("jsc.installer.server.complete_in",
            "Setup will complete in");
    private static final TextKey APPROXIMATELY = TextKey.of("jsc.installer.server.approximately", "approximately:");
    private static final TextKey SECONDS = TextKey.of("jsc.installer.server.seconds", "%s seconds");
    private static final TextKey DEVICES = TextKey.of("jsc.installer.server.devices", "Installing Devices");
    private static final TextKey SETTINGS = TextKey.of("jsc.installer.server.settings", "Saving Settings");
    private static final TextKey ONE_PLACE = TextKey.of("jsc.installer.server.one_place",
            "One place to look after the whole network");
    private static final TextKey ABOUT = TextKey.of("jsc.installer.server.about",
            "%s keeps this computer working without anybody at it. Give it roles once it has started, and Manage Your"
                    + " Server shows them together.");
    private static final TextKey DATABASES = TextKey.of("jsc.installer.server.databases", "Databases");
    private static final TextKey DATABASES_ABOUT = TextKey.of("jsc.installer.server.databases_about",
            "IQL for every program on the network");
    private static final TextKey MIRRORS = TextKey.of("jsc.installer.server.mirrors", "Mirrors");
    private static final TextKey MIRRORS_ABOUT = TextKey.of("jsc.installer.server.mirrors_about",
            "what your computers install from");
    private static final TextKey SITES = TextKey.of("jsc.installer.server.sites", "Sites");
    private static final TextKey SITES_ABOUT = TextKey.of("jsc.installer.server.sites_about",
            "pages any browser opens");
    private static final TextKey SERVICES = TextKey.of("jsc.installer.server.services", "Services");
    private static final TextKey SERVICES_ABOUT = TextKey.of("jsc.installer.server.services_about",
            "they start with the server and come back if they fall");
    private static final Card[] CARDS = {new Card("iqlengine", DATABASES, DATABASES_ABOUT),
        new Card("mirror_server", MIRRORS, MIRRORS_ABOUT), new Card("internet_expedition", SITES, SITES_ABOUT),
        new Card("frames_services", SERVICES, SERVICES_ABOUT)};

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID,
            "installer/frames_server_2003", new Colours(0xFF5A7EDC, 0xFF00309C, 0xFF1A4AB8, 0xFFE8A040, 0xFFFFFFFF,
                    0xFFC8D8F8, 0xFFFFD060, 0xFFA8E08A, 0xFFE8EEFC, 0x1CFFFFFF, 0xFFDBE4FA, 0xFFFFFFFF, 0xFF808080,
                    0xFF3A9A3A));

    private static final int W = Math.round(InstallerLayout.WIDTH / LiveWindow.TIMES);
    private static final int H = Math.round(InstallerLayout.HEIGHT / LiveWindow.TIMES);
    /* How tall the four panes stand beside its name. */
    private static final int MARK = 30;
    /* How large the system's name is written beside its panes. */
    private static final float NAME_SCALE = 1.6F;
    private static final int BAND = 40;
    private static final int STEP_Y = 62;
    private static final int STEP_H = 19;
    /** How many of the steps are over before it starts to copy. */
    private static final int BEFORE_COPY = 3;
    private static final int RIGHT_X = 160;
    private static final int RIGHT_W = 330;
    private static final int CARD_Y = 128;
    private static final int CARD_STEP = 38;
    private static final int CARD_H = 32;
    private static final int BAR_W = 118;
    private static final int BLOCKS = 23;
    private static final int PERMILLE = 1_000;
    private static final int TICKS = 20;

    private ServerSetupFrame() {
    }

    /** Whether that is the Setup of the server this draws. */
    public static boolean draws(final InstallerFlow flow) {
        return ServerEditions.SERVER_2003.equals(flow.systemId());
    }

    /** Draws the ground, the name, the steps and what is left at the glass's corner; and, while it copies, the cards. */
    public static void paint(final GuiGraphics g, final Font font, final InstallerFlow flow, final int ticksDone,
                             final int x, final int y) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(LiveWindow.TIMES, LiveWindow.TIMES, 1);
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        final Colours c = PALETTE.get();
        pen.rect(0, 0, W, H, c.ground());
        pen.fall(0, 0, W, BAND, c.bandDark(), c.bandLight());
        pen.rect(0, BAND, W, ShellPen.EDGE, c.rule());
        pen.fall(0, H - BAND, W, BAND, c.bandLight(), c.bandDark());
        pen.rect(0, H - BAND - ShellPen.EDGE, W, ShellPen.EDGE, c.rule());
        g.pose().pushPose();
        g.pose().translate(16, 9, 0);
        g.pose().scale(2.2F, 2.2F, 1);
        FramesEmblem.draw(g, 0, 0, PanelStyle.FRAMES_XP);
        g.pose().popPose();
        pen.text(flow.systemName(), 46, 11, c.ink(), 1.6F);
        final TextKey edition = ServerEditions.of(flow.systemId());
        pen.text(edition == null ? "" : ShellPen.say(edition), 47, 27, c.dim(), ShellPen.SMALL);
        steps(pen, flow, ticksDone, c);
        if (flow.page() == InstallerPage.COPY) {
            cards(pen, flow, c);
        }
        g.pose().popPose();
    }

    /**
     * Draws the server's lockup with its middle at ({@code cx}, {@code cy}): the four panes, its name large and its
     * edition under it, where Frames XP has the picture of its own name.
     */
    public static void mark(final GuiGraphics g, final Font font, final int cx, final int cy) {
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        final Colours c = PALETTE.get();
        final String name = ShellPen.say(SYSTEM);
        final float times = NAME_SCALE;
        final float wide = pen.wide(name, times);
        final float left = cx - (wide + MARK + 8) / 2;
        g.pose().pushPose();
        g.pose().translate(left, cy - MARK / 2F, 0);
        g.pose().scale(MARK / (float) FramesEmblem.SIZE, MARK / (float) FramesEmblem.SIZE, 1);
        FramesEmblem.draw(g, 0, 0, PanelStyle.FRAMES_XP);
        g.pose().popPose();
        pen.text(name, left + MARK + 8, cy - 11, c.ink(), times);
        final TextKey edition = ServerEditions.of(ServerEditions.SERVER_2003);
        pen.text(edition == null ? "" : ShellPen.say(edition), left + MARK + 9, cy + 5, c.dim(), ShellPen.WORDS);
    }

    /**
     * The same lockup made to fit between {@code left} and {@code right}, in the middle of them, where the screen has
     * only a part of its width for it.
     */
    public static void markBetween(final GuiGraphics g, final Font font, final int left, final int right,
                                   final int cy) {
        final ShellPen pen = new ShellPen(g, font, null, -1, -1);
        final float wide = pen.wide(ShellPen.say(SYSTEM), NAME_SCALE) + MARK + 8;
        final float times = Math.min(1, (right - left) / wide);
        g.pose().pushPose();
        g.pose().translate((left + right) / 2F, cy, 0);
        g.pose().scale(times, times, 1);
        mark(g, font, 0, 0);
        g.pose().popPose();
    }

    private static void steps(final ShellPen pen, final InstallerFlow flow, final int ticksDone, final Colours c) {
        final int now = switch (flow.page()) {
            case COPY -> BEFORE_COPY + Math.min(1, flow.stepAt(ticksDone));
            case DONE -> STEPS.length;
            default -> 0;
        };
        for (int i = 0; i < STEPS.length; i++) {
            final int y = STEP_Y + i * STEP_H;
            final int ink = i == now ? c.now() : c.ink();
            if (i < now) {
                pen.glyph(DroidixMarks.TICK, 14, y, c.tick());
            } else {
                pen.rect(15, y + 1, 5, 5, ink);
            }
            pen.text(pen.cut(ShellPen.say(STEPS[i]), RIGHT_X - 34, ShellPen.SMALL), 28, y, ink, ShellPen.SMALL);
        }
        if (flow.page() == InstallerPage.DONE) {
            return;
        }
        pen.text(ShellPen.say(COMPLETE_IN), 14, 176, c.ink(), ShellPen.SMALL);
        pen.text(ShellPen.say(APPROXIMATELY), 14, 186, c.ink(), ShellPen.SMALL);
        pen.bold(ShellPen.say(SECONDS.with(Math.max(0, (flow.ticksTotal() - ticksDone) / TICKS))), 14, 198, c.now(),
                ShellPen.WORDS);
        pen.text(ShellPen.say(now <= BEFORE_COPY ? DEVICES : SETTINGS), 14, 226, c.ink(), ShellPen.SMALL);
        pen.rect(14, 237, BAR_W, 9, c.bar());
        pen.rect(14, 237, BAR_W, ShellPen.THIN, c.barShade());
        pen.rect(14, 237, ShellPen.THIN, 9, c.barShade());
        final int blocks = flow.permille(ticksDone) * BLOCKS / PERMILLE;
        for (int i = 0; i < blocks; i++) {
            pen.rect(16 + i * 5, 239, 4, 5, c.block());
        }
    }

    private static void cards(final ShellPen pen, final InstallerFlow flow, final Colours c) {
        pen.text(pen.cut(ShellPen.say(ONE_PLACE), RIGHT_W, 1.5F), RIGHT_X, 62, c.ink(), 1.5F);
        float at = 84;
        for (final String line : AutopilotFiles.lines(pen, ShellPen.say(ABOUT.with(flow.systemName())), RIGHT_W)) {
            pen.text(line, RIGHT_X, at, c.words(), ShellPen.SMALL);
            at += 11;
        }
        for (int i = 0; i < CARDS.length; i++) {
            final int y = CARD_Y + i * CARD_STEP;
            pen.rect(RIGHT_X, y, RIGHT_W, CARD_H, c.card());
            final GuiGraphics g = pen.graphics();
            g.pose().pushPose();
            g.pose().translate(RIGHT_X + 6, y + 4, 0);
            g.pose().scale(1.5F, 1.5F, 1);
            ProgramIcons.draw(g, 0, 0, ProgramIcons.SIZE, ProgramIcons.SIZE, ResourceLocation.fromNamespaceAndPath(
                    JsComputers.MODID, CARDS[i].program()), "frames_xp");
            g.pose().popPose();
            pen.bold(ShellPen.say(CARDS[i].title()), RIGHT_X + 38, y + 7, c.ink(), ShellPen.SMALL);
            pen.text(pen.cut(ShellPen.say(CARDS[i].about()), RIGHT_W - 44, ShellPen.SMALL), RIGHT_X + 38, y + 18,
                    c.cardWords(), ShellPen.SMALL);
        }
    }

    /** One of the things a server is good for: the program its picture is of, its name and what it does. */
    private record Card(String program, TextKey title, TextKey about) {
    }

    /**
     * Its colours: the ground, the bands at the head and the foot from dark to light and the line along them, what is
     * written, the edition, the step it is at, the tick of one that is over, the words on the right, a card and its
     * words, and the bar with its shade and its blocks.
     */
    private record Colours(int ground, int bandDark, int bandLight, int rule, int ink, int dim, int now, int tick,
                           int words, int card, int cardWords, int bar, int barShade, int block) {
    }
}
