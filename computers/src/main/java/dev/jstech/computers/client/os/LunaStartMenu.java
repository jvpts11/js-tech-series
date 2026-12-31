/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.CascadeLayout;
import dev.jstech.computers.gui.layout.LunaStartLayout;
import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.fs.FileOpeners;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Frames XP's Start menu: the player over it, the programs down its white column and the system's places down its blue
 * one, and the two ways out across its foot (computers/docs/design/programs.md).
 *
 * <p>The white column starts with the browser and the mail, by what they are for, and under a rule come the programs
 * the player starts the most, as this computer has learned them. Everything else is under All Programs, in the folders
 * a setup put it in, each opening beside the last; a program just installed is marked there until somebody starts it.
 */
@PaletteHolder
final class LunaStartMenu {

    private final DesktopState desktop;
    private final StartCascade cascade;
    /** Which entry opened the cascade that stands: All Programs, or one of the places by its number. */
    private int openedBy = NOTHING;

    private static final int NOTHING = -2;
    private static final int ALL_PROGRAMS = -1;
    /* The size its lesser words are written at, against the desktop's own. */
    private static final float SMALL = 0.85F;
    private static final float LEAST = 0.7F;
    /* How much wider a bold word is than a plain one, in its second pass. */
    private static final float BOLD = 0.6F;
    private static final int FOOT_ICON = 16;
    private static final ResourceLocation LOG_OFF_ICON = art("xp_log_off_small");
    private static final ResourceLocation TURN_OFF_ICON = art("xp_turn_off_small");
    /* The browsers a computer may have, the system's own first, when none was chosen for a page. */
    private static final List<String> BROWSERS = List.of("internet_expedition", "ledge", "fireferret", "netscope",
            "chromo");
    private static final ResourceLocation MAIL = id("postie");

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "launcher/frames_xp",
            new Colours(0xFF0E52C8, 0x50000000, 0xFF1A66DC, 0xFF3F8CF3, 0xFF2A6FE0, 0xFF1A57C6, 0xFFFFFFFF,
                    0xFFF0A04A, 0xFFFFD9A0, 0xFFFFFFFF, 0xFFD3E5FA, 0xFF95BDEE, 0xFF2F77E2, 0xFF2A6DDC, 0xFF1A50BC,
                    0xFF000000, 0xFF6A6A6A, 0xFF316AC5, 0xFFFFFFFF, 0xFFC8C8C8, 0xFF2FA62F, 0xFF0A246A, 0xFF7AA4DC,
                    0x33FFFFFF, 0xFFFFFFFF, 0xFFE0A020, 0xFF7F9DB9, 0xFF4A86E8, 0xFFFFE9A8));
    /* The same menu on Frames Server 2003, in the greys and the navy of its classic windows. */
    private static final Palette<Colours> SERVER = Palettes.declare(JsComputers.MODID, "launcher/frames_server_2003",
            new Colours(0xFF404040, 0x40000000, 0xFF0A246A, 0xFF3A5A9C, 0xFF1E3C82, 0xFF0A246A, 0xFFFFFFFF,
                    0xFF808080, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFE4E2DC, 0xFFA8A498, 0xFF3A5A9C, 0xFF1E3C82, 0xFF0A246A,
                    0xFF000000, 0xFF606060, 0xFF0A246A, 0xFFFFFFFF, 0xFFC8C4BC, 0xFF2FA62F, 0xFF0A246A, 0xFFB8B4A8,
                    0x33FFFFFF, 0xFFFFFFFF, 0xFFE0A020, 0xFF808080, 0xFFD4D0C8, 0xFFFFE9A8));

    LunaStartMenu(final DesktopState desktop) {
        this.desktop = desktop;
        this.cascade = new StartCascade(desktop, new Look(this::colours));
    }

    /* XP's own, or those of the server that shares its menu. */
    private Colours colours() {
        return this.desktop.serverLook() == null ? PALETTE.get() : SERVER.get();
    }

    /** How the menu stands on this desktop. */
    LunaStartLayout layout() {
        final List<List<Place>> places = this.places();
        return LunaStartLayout.over(this.desktop.view().height() - DesktopScreen.TASKBAR_H,
                places.stream().mapToInt(List::size).sum(), places.size() - 1, this.pinned().size());
    }

    int height() {
        return this.layout().height();
    }

    /** Shuts whatever stands open beside the menu, as the menu opens and closes. */
    void reset() {
        this.cascade.close();
        this.openedBy = NOTHING;
    }

    /** Whether All Programs stands open beside the menu. */
    boolean allOpen() {
        return this.cascade.isOpen() && this.openedBy == ALL_PROGRAMS;
    }

    void render(final GuiGraphics g) {
        final Colours c = this.colours();
        final LunaStartLayout at = this.layout();
        final int x = this.desktop.start().left();
        final int right = x + LunaStartLayout.W;
        final int split = x + LunaStartLayout.LEFT_W;
        g.fill(right, at.y() + 3, right + 3, at.bottom(), c.shadow());
        g.fill(x, at.y(), right, at.bottom(), c.border());
        final int lit = at.y() + 1 + LunaStartLayout.HEAD_H / 8;
        g.fillGradient(x + 1, at.y() + 1, right - 1, lit, c.headTop(), c.headLit());
        g.fillGradient(x + 1, lit, right - 1, at.y() + LunaStartLayout.HEAD_H / 2, c.headLit(), c.head());
        g.fillGradient(x + 1, at.y() + LunaStartLayout.HEAD_H / 2, right - 1, at.body() - 1, c.head(), c.headFoot());
        this.drawFace(g, x + 7, at.y() + 7, 25, c);
        Draw.textScaled(g, this.desktop.textFont(), this.cut(Minecraft.getInstance().getUser().getName(),
                LunaStartLayout.W - 48, 1.5F), x + 41, at.y() + 14, c.headInk(), 1.5F);
        across(g, x + 1, at.body() - 1, right - 1, c.orange(), c.orangeLit());
        g.fill(x + 1, at.body(), split, at.foot(), c.leftBody());
        g.fill(split, at.body(), right - 1, at.foot(), c.rightBody());
        g.fill(split, at.body(), split + 1, at.foot(), c.split());
        this.drawPrograms(g, at, x, split, c);
        this.drawPlaces(g, at, split, right, c);
        this.drawFoot(g, at, x, right, c);
        this.cascade.render(g);
    }

    boolean click(final int mx, final int my) {
        if (this.cascade.click(mx, my)) {
            return true;
        }
        final LunaStartLayout at = this.layout();
        final int x = this.desktop.start().left();
        if (mx < x || mx >= x + LunaStartLayout.W || my < at.y() || my >= at.bottom()) {
            return false;
        }
        if (my >= at.foot()) {
            if (mx >= this.turnOffX(x)) {
                this.desktop.start().close();
                this.desktop.power().open();
            } else if (mx >= this.logOffX(x)) {
                this.desktop.start().close();
                this.desktop.power().openLogOff();
            }
            return true;
        }
        if (mx >= x + LunaStartLayout.LEFT_W) {
            this.clickPlace(at, my);
            return true;
        }
        if (my >= at.all()) {
            this.toggleAll(at);
            return true;
        }
        final List<Launcher> pinned = this.pinned();
        for (int i = 0; i < pinned.size(); i++) {
            if (my >= at.pinned(i) && my < at.pinned(i) + LunaStartLayout.PINNED_H) {
                this.start(pinned.get(i));
                return true;
            }
        }
        final List<Launcher> used = this.used(at);
        for (int i = 0; i < used.size(); i++) {
            if (my >= at.used(pinned.size(), i) && my < at.used(pinned.size(), i) + LunaStartLayout.USED_H) {
                this.start(used.get(i));
                return true;
            }
        }
        return true;
    }

    /** The middle of the All Programs row. */
    int[] allPoint() {
        return new int[] {this.desktop.start().left() + LunaStartLayout.LEFT_W / 2,
                this.layout().all() + LunaStartLayout.ALL_H / 2};
    }

    /**
     * The middle of the entry that starts {@code target}: its row where the menu lists it, or its entry in All
     * Programs, opened with the folders on the way to it.
     */
    int[] reveal(final Launcher target) {
        final LunaStartLayout at = this.layout();
        final int x = this.desktop.start().left();
        final int middle = x + LunaStartLayout.LEFT_W / 2;
        final List<Launcher> pinned = this.pinned();
        if (pinned.contains(target)) {
            return new int[] {middle, at.pinned(pinned.indexOf(target)) + LunaStartLayout.PINNED_H / 2};
        }
        final List<Launcher> used = this.used(at);
        if (used.contains(target)) {
            return new int[] {middle, at.used(pinned.size(), used.indexOf(target)) + LunaStartLayout.USED_H / 2};
        }
        final List<Integer> tops = at.places(this.groups());
        final List<Place> places = this.places().stream().flatMap(List::stream).toList();
        for (int i = 0; i < places.size(); i++) {
            if (target.equals(places.get(i).launcher())) {
                return new int[] {x + LunaStartLayout.LEFT_W + 50, tops.get(i) + at.pitch() / 2};
            }
        }
        if (!this.allOpen()) {
            this.toggleAll(at);
        }
        final int[] inside = this.cascade.reveal(target);
        return inside != null ? inside : this.allPoint();
    }

    /** The programs All Programs lists, folder by folder. */
    List<Launcher> listed() {
        final List<Launcher> out = new ArrayList<>();
        collect(StartNode.programs(this.desktop), out);
        return out;
    }

    private void drawPrograms(final GuiGraphics g, final LunaStartLayout at, final int x, final int split,
                              final Colours c) {
        final Font font = this.desktop.textFont();
        final List<Launcher> pinned = this.pinned();
        for (int i = 0; i < pinned.size(); i++) {
            final Launcher l = pinned.get(i);
            final int y = at.pinned(i);
            final boolean lit = this.lit(g, x + 2, y, split - x - 4, LunaStartLayout.PINNED_H, c);
            ProgramIcons.draw(g, x + 6, y + 2, 16, 16, l.programId(), this.desktop.icons());
            this.bold(g, GameText.resolve(MAIL.equals(l.programId()) ? LunaStartTexts.EMAIL : LunaStartTexts.INTERNET),
                    x + 27, y + 2, lit ? c.litInk() : c.ink(), 1.0F);
            Draw.textScaled(g, font, this.cut(l.label(), split - x - 32, SMALL), x + 27, y + 11,
                    lit ? c.litInk() : c.dim(), SMALL);
        }
        if (!pinned.isEmpty()) {
            g.fill(x + 6, at.rule(pinned.size()), split - 5, at.rule(pinned.size()) + 1, c.rule());
        }
        final List<Launcher> used = this.used(at);
        for (int i = 0; i < used.size(); i++) {
            final Launcher l = used.get(i);
            final int y = at.used(pinned.size(), i);
            final boolean lit = this.lit(g, x + 2, y, split - x - 4, LunaStartLayout.USED_H, c);
            ProgramIcons.draw(g, x + 6, y + 1, 16, 16, l.programId(), this.desktop.icons());
            Draw.textScaled(g, font, this.cut(l.label(), split - x - 32, SMALL), x + 27, y + 6,
                    lit ? c.litInk() : c.ink(), SMALL);
        }
        final int all = at.all();
        g.fill(x + 6, all - 1, split - 5, all, c.rule());
        final boolean lit = this.lit(g, x + 2, all + 2, split - x - 4, LunaStartLayout.ALL_H - 3, c) || this.allOpen();
        if (this.allOpen()) {
            g.fill(x + 2, all + 2, split - 2, all + LunaStartLayout.ALL_H - 1, c.lit());
        }
        final String words = GameText.resolve(DesktopTexts.ALL_PROGRAMS);
        final int wordsX = x + (split - x - font.width(words) - 14) / 2;
        this.bold(g, words, wordsX, all + 7, lit ? c.litInk() : c.ink(), 1.0F);
        final int arrow = wordsX + font.width(words) + 6;
        for (int i = 0; i < 4; i++) {
            g.fill(arrow + 2 * i, all + 6 + i, arrow + 2 * i + 2, all + 14 - i, c.arrow());
        }
    }

    private void drawPlaces(final GuiGraphics g, final LunaStartLayout at, final int split, final int right,
                            final Colours c) {
        final List<Integer> tops = at.places(this.groups());
        final List<Place> places = this.places().stream().flatMap(List::stream).toList();
        for (final int rule : at.placeRules(this.groups())) {
            g.fill(split + 6, rule, right - 6, rule + 1, c.placeRule());
        }
        final int icon = Math.min(13, at.pitch());
        for (int i = 0; i < places.size(); i++) {
            final Place place = places.get(i);
            final int y = tops.get(i);
            final boolean open = this.cascade.isOpen() && this.openedBy == i;
            final boolean lit = this.lit(g, split + 2, y, right - split - 4, at.pitch(), c) || open;
            if (open) {
                g.fill(split + 2, y, right - 2, y + at.pitch(), c.lit());
            }
            place.icon().draw(g, split + 5, y + (at.pitch() - icon) / 2, icon);
            final int words = y + (at.pitch() - 6) / 2;
            final int ink = lit ? c.litInk() : c.placeInk();
            // A name longer than the column has room for is written a little smaller before it is cut.
            final int room = right - split - 23 - (place.under() == null ? 2 : 7);
            final float scale = Math.max(LEAST, Math.min(SMALL,
                    room / (float) Math.max(1, this.desktop.textFont().width(place.label()))));
            final String name = this.cut(place.label(), room + 1, scale);
            if (place.bold()) {
                this.bold(g, name, split + 21, words, ink, scale);
            } else {
                Draw.textScaled(g, this.desktop.textFont(), name, split + 21, words, ink, scale);
            }
            if (place.under() != null) {
                for (int j = 0; j < 3; j++) {
                    g.fill(right - 8 + j, words + j, right - 7 + j, words + 5 - j, ink);
                }
            }
        }
    }

    private void drawFoot(final GuiGraphics g, final LunaStartLayout at, final int x, final int right,
                          final Colours c) {
        final int top = at.foot();
        g.fillGradient(x + 1, top, right - 1, top + 4, c.footTop(), c.foot());
        g.fillGradient(x + 1, top + 4, right - 1, at.bottom() - 1, c.foot(), c.footFoot());
        final int iconY = top + (LunaStartLayout.FOOT_H - FOOT_ICON) / 2;
        final int off = this.turnOffX(x);
        final int log = this.logOffX(x);
        if (this.desktop.hoverIn(log - 2, top + 2, off - log - 4, LunaStartLayout.FOOT_H - 4)) {
            g.fill(log - 2, top + 2, off - 6, at.bottom() - 2, c.footLit());
        }
        if (this.desktop.hoverIn(off - 2, top + 2, right - off, LunaStartLayout.FOOT_H - 4)) {
            g.fill(off - 2, top + 2, right - 3, at.bottom() - 2, c.footLit());
        }
        picture(g, LOG_OFF_ICON, log, iconY, FOOT_ICON, FOOT_ICON);
        Draw.text(g, this.desktop.textFont(), GameText.resolve(DesktopTexts.XP_LOG_OFF), log + FOOT_ICON + 3,
                top + 9, c.headInk());
        picture(g, TURN_OFF_ICON, off, iconY, FOOT_ICON, FOOT_ICON);
        Draw.textScaled(g, this.desktop.textFont(), GameText.resolve(DesktopTexts.TURN_OFF_COMPUTER),
                off + FOOT_ICON + 3, top + 9, c.headInk(), SMALL);
    }

    private void clickPlace(final LunaStartLayout at, final int my) {
        final List<Integer> tops = at.places(this.groups());
        final List<Place> places = this.places().stream().flatMap(List::stream).toList();
        for (int i = 0; i < places.size(); i++) {
            if (my < tops.get(i) || my >= tops.get(i) + at.pitch()) {
                continue;
            }
            final Place place = places.get(i);
            if (place.under() == null) {
                place.run().run();
                this.desktop.start().close();
                return;
            }
            if (this.cascade.isOpen() && this.openedBy == i) {
                this.reset();
                return;
            }
            final int foot = tops.get(i) + at.pitch();
            this.openedBy = i;
            this.cascade.open(place.under(), (rules, rowW) -> {
                final CascadeLayout.Panel menu = new CascadeLayout.Panel(this.desktop.start().left(), at.y(),
                        LunaStartLayout.W, at.height(), List.of());
                return CascadeLayout.beside(menu, rules, rowW, foot - at.pitch() + CascadeLayout.PAD,
                        this.desktop.view().width(), at.bottom());
            });
            return;
        }
    }

    private void toggleAll(final LunaStartLayout at) {
        if (this.allOpen()) {
            this.reset();
            return;
        }
        this.openedBy = ALL_PROGRAMS;
        this.cascade.open(StartNode.programs(this.desktop), (rules, rowW) -> CascadeLayout.first(rules, rowW,
                this.desktop.start().left() + LunaStartLayout.LEFT_W - 9, at.foot() + 4,
                this.desktop.view().width()));
    }

    private void start(final Launcher launcher) {
        this.desktop.start().choose(launcher);
        this.desktop.start().close();
    }

    /* The browser pages open in and the mail, of those this computer has. */
    private List<Launcher> pinned() {
        final List<Launcher> out = new ArrayList<>();
        final Launcher browser = this.browser();
        if (browser != null) {
            out.add(browser);
        }
        final Launcher mail = this.desktop.catalogue().byProgram(MAIL);
        if (mail != null) {
            out.add(mail);
        }
        return out;
    }

    @Nullable
    private Launcher browser() {
        final List<String> ids = new ArrayList<>();
        ids.add(this.desktop.opener().openerOf("page.html"));
        ids.addAll(BROWSERS);
        for (final String each : ids) {
            final Launcher launcher = each.isEmpty() || FileOpeners.EDITOR.equals(each) ? null
                    : this.desktop.catalogue().byProgram(id(each));
            if (launcher != null) {
                return launcher;
            }
        }
        return null;
    }

    /* The programs started the most, as many as the menu has room for, of those that stand nowhere else on it. */
    private List<Launcher> used(final LunaStartLayout at) {
        final List<Launcher> rest = new ArrayList<>(this.desktop.launcherList());
        rest.removeAll(this.pinned());
        this.places().forEach(group -> group.forEach(place -> rest.remove(place.launcher())));
        final List<Launcher> sorted = StartHabits.at(this.desktop.host()).byUse(rest);
        return sorted.subList(0, Math.min(sorted.size(), at.used()));
    }

    private List<Integer> groups() {
        return this.places().stream().map(List::size).toList();
    }

    /* The system's places in their three groups, of those this computer has. */
    private List<List<Place>> places() {
        final FramesTree tree = StartNode.tree(this.desktop);
        final List<Place> own = new ArrayList<>();
        final StartNode.IPicture folder = StartNode.file(this.desktop, FileIcons.Kind.FOLDER);
        final Launcher files = this.desktop.catalogue().byProgram(Programs.FILES);
        if (files != null) {
            own.add(new Place(GameText.resolve(FilesTexts.MY_DOCUMENTS), folder, true, files,
                    () -> this.desktop.opener().openFolder(tree.documents()), null));
        }
        own.add(new Place(GameText.resolve(LunaStartTexts.RECENT), folder, true, null, null,
                StartNode.recent(this.desktop)));
        if (files != null) {
            own.add(new Place(GameText.resolve(LunaStartTexts.PICTURES),
                    StartNode.file(this.desktop, FileIcons.Kind.IMAGE), true, null,
                    () -> this.desktop.opener().openFolder(tree.pictures()), null));
            own.add(new Place(GameText.resolve(LunaStartTexts.MUSIC),
                    StartNode.file(this.desktop, FileIcons.Kind.AUDIO), true, null,
                    () -> this.desktop.opener().openFolder(tree.music()), null));
        }
        this.add(own, id("this_pc"), true, null);
        this.add(own, id("network"), true, GameText.resolve(LunaStartTexts.NETWORK_PLACES));
        final List<Place> system = new ArrayList<>();
        this.add(system, Programs.SETTINGS, false, GameText.resolve(LunaStartTexts.CONTROL_PANEL));
        final List<StartNode> connections = new ArrayList<>();
        for (final ResourceLocation each : List.of(id("dial_up_networking"), id("network_manager"))) {
            final Launcher launcher = this.desktop.catalogue().byProgram(each);
            if (launcher != null) {
                connections.add(StartNode.of(this.desktop, launcher));
            }
        }
        if (!connections.isEmpty()) {
            system.add(new Place(GameText.resolve(LunaStartTexts.CONNECT_TO),
                    StartNode.program(this.desktop, id("dial_up_networking")), false, null, null, connections));
        }
        this.add(system, id("printers"), false, GameText.resolve(LunaStartTexts.PRINTERS));
        final List<Place> help = new ArrayList<>();
        this.add(help, id("help_viewer"), false, null);
        if (files != null) {
            help.add(new Place(GameText.resolve(LunaStartTexts.SEARCH),
                    StartNode.program(this.desktop, id("storage_insights")), false, null,
                    () -> this.desktop.opener().openSearch(), null));
        }
        help.add(new Place(GameText.resolve(LunaStartTexts.RUN),
                StartNode.program(this.desktop, Programs.COMMAND_PROMPT), false, null,
                () -> this.desktop.opener().openOnce(RunDialogApp.KEY, RunDialogApp::new), null));
        return List.of(own, system, help);
    }

    private void add(final List<Place> to, final ResourceLocation program, final boolean bold,
                     @Nullable final String named) {
        final Launcher launcher = this.desktop.catalogue().byProgram(program);
        if (launcher != null) {
            to.add(new Place(named == null ? launcher.label() : named, StartNode.program(this.desktop, program), bold,
                    launcher, () -> this.desktop.start().choose(launcher), null));
        }
    }

    private int turnOffX(final int x) {
        return x + LunaStartLayout.W - 8 - FOOT_ICON - 3 - (int) Math.ceil(this.desktop.textFont().width(
                GameText.resolve(DesktopTexts.TURN_OFF_COMPUTER)) * SMALL);
    }

    private int logOffX(final int x) {
        return this.turnOffX(x) - 10 - FOOT_ICON - 3
                - this.desktop.textFont().width(GameText.resolve(DesktopTexts.XP_LOG_OFF));
    }

    /* Whether the cursor is on the row, with the row lit under it. */
    private boolean lit(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        if (!this.desktop.hoverIn(x, y, w, h)) {
            return false;
        }
        g.fill(x, y, x + w, y + h, c.lit());
        return true;
    }

    private void bold(final GuiGraphics g, final String words, final int x, final int y, final int ink,
                      final float scale) {
        Draw.textScaled(g, this.desktop.textFont(), words, x, y, ink, scale);
        g.pose().pushPose();
        g.pose().translate(BOLD, 0.0F, 0.0F);
        Draw.textScaled(g, this.desktop.textFont(), words, x, y, ink, scale);
        g.pose().popPose();
    }

    private String cut(final String text, final int room, final float scale) {
        return StartCascade.cut(this.desktop.textFont(), text, room, scale);
    }

    /* The player's face from their own skin, hat and all, in the white frame the account's picture stood in. */
    private void drawFace(final GuiGraphics g, final int x, final int y, final int size, final Colours c) {
        g.fill(x - 1, y - 1, x + size + 1, y + size + 1, c.faceFrame());
        final AbstractClientPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            g.fill(x, y, x + size, y + size, c.faceFallback());
            return;
        }
        final ResourceLocation skin = player.getSkin().texture();
        g.blit(skin, x, y, size, size, 8.0F, 8.0F, 8, 8, 64, 64);
        // The hat layer is clear where the player wears none, so it is laid over the face, not drawn solid.
        Draw.blended(() -> g.blit(skin, x, y, size, size, 40.0F, 8.0F, 8, 8, 64, 64));
    }

    private static void collect(final List<StartNode> nodes, final List<Launcher> out) {
        for (final StartNode node : nodes) {
            if (node.launcher() != null) {
                out.add(node.launcher());
            }
            collect(node.under(), out);
        }
    }

    /* The orange line, paler towards its middle. */
    private static void across(final GuiGraphics g, final int x, final int y, final int right, final int ends,
                               final int middle) {
        final int step = 6;
        for (int at = x; at < right; at += step) {
            final float t = 1.0F - Math.abs((at - x) * 2.0F / (right - x) - 1.0F);
            g.fill(at, y, Math.min(right, at + step), y + 1, blend(ends, middle, t));
        }
    }

    private static int blend(final int a, final int b, final float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            final int from = a >>> shift & 0xFF;
            out |= Math.round(from + ((b >>> shift & 0xFF) - from) * t) << shift;
        }
        return out;
    }

    static void picture(final GuiGraphics g, final ResourceLocation texture, final int x, final int y, final int w,
                        final int h) {
        Draw.blended(() -> g.blit(texture, x, y, 0.0F, 0.0F, w, h, w, h));
    }

    static ResourceLocation art(final String name) {
        return id("textures/gui/start/" + name + ".png");
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /**
     * One of the system's places.
     *
     * @param launcher the program it is, when it is one, so it stands nowhere else on the menu
     * @param run      what choosing it does, or null for one that opens a list beside it
     * @param under    that list, or null
     */
    private record Place(String label, StartNode.IPicture icon, boolean bold, @Nullable Launcher launcher,
                         @Nullable Runnable run, @Nullable List<StartNode> under) {
    }

    /**
     * All Programs' panels: white under a thin blue border, a strip of blue down the left, the new ones in yellow.
     *
     * @param worn the menu's colours, as it wears them
     */
    private record Look(Supplier<Colours> worn) implements IStartCascadeLook {

        @Override
        public float scale() {
            return SMALL;
        }

        @Override
        public void panel(final GuiGraphics g, final CascadeLayout.Panel panel) {
            final Colours c = this.worn.get();
            final int right = panel.x() + panel.w();
            final int foot = panel.y() + panel.h();
            g.fill(panel.x() + 2, foot, right + 2, foot + 2, c.shadow());
            g.fill(right, panel.y() + 2, right + 2, foot, c.shadow());
            g.fill(panel.x(), panel.y(), right, foot, c.panelRim());
            g.fill(panel.x() + 1, panel.y() + 1, right - 1, foot - 1, c.leftBody());
            g.fill(panel.x() + 1, panel.y() + 1, panel.x() + 3, foot - 1, c.panelStrip());
        }

        @Override
        public void row(final GuiGraphics g, final int[] cell, final boolean lit, final boolean fresh) {
            if (lit || fresh) {
                g.fill(cell[0] + 2, cell[1], cell[0] + cell[2], cell[1] + cell[3],
                        lit ? this.worn.get().lit() : this.worn.get().fresh());
            }
        }

        @Override
        public void rule(final GuiGraphics g, final int[] cell) {
            g.fill(cell[0] + 5, cell[1] + 1, cell[0] + cell[2] - 2, cell[1] + 2, this.worn.get().rule());
        }

        @Override
        public int ink(final boolean lit) {
            return lit ? this.worn.get().litInk() : this.worn.get().ink();
        }
    }

    /**
     * The menu's colours: its border and shadow, the player's band from its top to its foot and its ink, the orange
     * line at its ends and its middle, the two columns and the line between them, the band across the foot, the words
     * and the lesser words, an entry under the cursor and its words, the rules, All Programs' arrow, the places' words
     * and rules, a way out under the cursor, the frame and the stand-in of the player's face, the rim and the strip of
     * a folder's panel, and an entry just installed.
     */
    private record Colours(int border, int shadow, int headTop, int headLit, int head, int headFoot, int headInk,
                           int orange, int orangeLit, int leftBody, int rightBody, int split, int footTop, int foot,
                           int footFoot, int ink, int dim, int lit, int litInk, int rule, int arrow, int placeInk,
                           int placeRule, int footLit, int faceFrame, int faceFallback, int panelRim, int panelStrip,
                           int fresh) {
    }
}
