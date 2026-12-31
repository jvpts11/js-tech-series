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
import dev.jstech.computers.gui.layout.WelcomeLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.ServerRoles;
import dev.jstech.computers.operation.payload.ServerTasksPayload;
import dev.jstech.computers.operation.payload.WelcomeStartupPayload;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The window a Frames server opens on (computers/docs/design/operating-systems.md): Server 2003's Manage Your Server,
 * the roles this machine really has with the way to each, or Server 2008's Initial Configuration Tasks, what is to be
 * set on a new server beside how it is set now. Both come up at each start until they are told not to.
 */
@PaletteHolder
public final class ServerTasksApp implements IDesktopApp {

    private final IHostAddress host;
    private final Page page;
    private final List<ShellPen.Hit> hits = new ArrayList<>();
    /** How the machine last said it stands, or null before it answered. */
    @Nullable
    private ServerTasksPayload told;
    private long askedAt;
    /** The first role listed, where there are more than the page has room for. */
    private int first;
    private int shown;

    /* It is asked again while the window is up: a role comes and goes while it is being looked at. */
    private static final long ASK_EVERY_MS = 4_000L;
    private static final int PAD = 12;
    private static final int BANNER_H = 50;
    private static final int SIDE_W = 122;
    private static final int ROLE_H = 36;
    private static final int ROLE_STEP = 39;
    private static final int ROLES_Y = 136;
    private static final int LINE = 9;
    private static final int LINK_H = 12;
    private static final int BOX = 8;
    private static final int HEAD_H = 34;
    private static final int TASK_H = 16;
    private static final int VALUE_X = 180;
    private static final int FOOT_H = 22;
    private static final long DAY = 24_000L;
    /* What finds the programs that serve others, typed at the prompt for whoever is adding a role. */
    private static final String FIND_ROLES = "pckmgr search server";

    private static final Palette<Manage> MANAGE = Palettes.declare(JsComputers.MODID, "app/manage_your_server",
            new Manage(0xFF1A4A9C, 0xFF6A9AE0, 0x14FFFFFF, 0xFFFFFFFF, 0xFFDBE6FA, 0xFFFFFFFF, 0xFFE4ECF8, 0xFF1A3A7C,
                    0xFF404040, 0xFF0A3AC8, 0xFFC0C8D8, 0xFFF6F8FC, 0xFFD0D8E8, 0xFF2A7A2A, 0xFF9AB0D8, 0xFF202020,
                    0xFF808080, 0xFFE4E2DC));
    private static final Palette<Initial> INITIAL = Palettes.declare(JsComputers.MODID, "app/initial_configuration",
            new Initial(0xFFFFFFFF, 0xFFDCECF4, 0xFF1A4A6A, 0xFF5A7A8C, 0xFFA8C4D0, 0xFFE4F0F6, 0xFF2A7A9C,
                    0xFFFFFFFF, 0xFF5AA83A, 0xFFC8CCD0, 0xFF0A4AC8, 0xFF404A52, 0xFFF0F4F6, 0xFF7A8A94, 0xFF303A40,
                    0xFFFAFCFD, 0xFFD4DEE4, 0xFF101820));

    /* Every one open, each taking its own machine's answers. */
    private static final Set<ServerTasksApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    /** Which of the two windows it is. */
    enum Page {
        MANAGE, INITIAL
    }

    ServerTasksApp(final IHostAddress host, final Page page) {
        this.host = host;
        this.page = page;
        OPEN.add(this);
        this.ask();
    }

    /** Hands a machine's answer to the windows of it that are up. */
    public static void accept(final ServerTasksPayload payload) {
        for (final ServerTasksApp app : OPEN) {
            if (app.host.equals(payload.hostPos())) {
                app.told = payload;
            }
        }
    }

    /** Whether the machine has answered. */
    public boolean ready() {
        return this.told != null;
    }

    /** What goes by {@code id} on it: a link by its name, a role's by the name and its number; or null. */
    @Nullable
    public int[] point(final String id) {
        return ShellPen.point(this.hits, id);
    }

    /** The roles listed, by the program each one is. */
    public List<String> roles() {
        return this.told == null ? List.of() : this.told.roles().stream().map(ServerRoles.Role::program).toList();
    }

    @Override
    public String title() {
        return ShellPen.say(this.page == Page.MANAGE ? ServerTasksTexts.MANAGE : ServerTasksTexts.INITIAL);
    }

    @Override
    public int defaultWidth() {
        return this.room().width();
    }

    @Override
    public int defaultHeight() {
        return this.room().height();
    }

    @Override
    public int minWidth() {
        return 300;
    }

    @Override
    public int minHeight() {
        return 190;
    }

    @Override
    public void onRestored() {
        OPEN.add(this);
        this.ask();
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("first", () -> this.first, told -> this.first = Math.max(0, told));
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public boolean waiting() {
        return this.told == null;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        if (Util.getMillis() - this.askedAt > ASK_EVERY_MS) {
            this.ask();
        }
        this.hits.clear();
        final ShellPen pen = new ShellPen(g, font, this.hits, mouseX, mouseY);
        if (this.page == Page.MANAGE) {
            this.manage(pen, x, y, width, height);
        } else {
            this.initial(pen, x, y, width, height);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY,
                             final int button) {
        ShellPen.press(this.hits, mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        final int most = Math.max(0, this.roles().size() - this.shown);
        this.first = Math.max(0, Math.min(most, this.first - (int) Math.signum(delta)));
        return this.page == Page.MANAGE;
    }

    private WelcomeLayout room() {
        return this.page == Page.MANAGE ? WelcomeLayout.SERVER_2003 : WelcomeLayout.SERVER_2008;
    }

    private void ask() {
        this.askedAt = Util.getMillis();
        PacketDistributor.sendToServer(new ServerTasksPayload.Request(this.host));
    }

    // Manage Your Server

    private void manage(final ShellPen pen, final int x, final int y, final int w, final int h) {
        final Manage c = MANAGE.get();
        pen.run(x, y, w, BANNER_H, c.from(), c.to());
        for (int i = 0; i < BANNER_H; i += 4) {
            pen.rect(x + w - 150 + i * 1.6F, y + i, 150 - i * 1.6F, 2, c.stripe());
        }
        pen.graphics().pose().pushPose();
        pen.graphics().pose().translate(x + 14, y + 12, 0);
        pen.graphics().pose().scale(2.4F, 2.4F, 1);
        FramesEmblem.draw(pen.graphics(), 0, 0, PanelStyle.FRAMES_XP);
        pen.graphics().pose().popPose();
        pen.text(this.title(), x + 48, y + 11, c.onBanner(), 2.0F);
        pen.text(this.told == null ? "" : ShellPen.say(ServerTasksTexts.SERVER.with(this.told.name())), x + 49, y + 33,
                c.dimOnBanner(), ShellPen.SMALL);
        final int under = y + BANNER_H;
        final int page = w - SIDE_W;
        pen.rect(x, under, page, h - BANNER_H, c.page());
        pen.rect(x + page, under, SIDE_W, h - BANNER_H, c.side());
        final int top = under + 10;
        pen.bold(ShellPen.say(ServerTasksTexts.ROLES), x + PAD, top, c.head(), ShellPen.WORDS);
        float at = top + 13;
        for (final String line : AutopilotFiles.lines(pen, ShellPen.say(ServerTasksTexts.ROLES_ABOUT), page - 30)) {
            pen.text(line, x + PAD, at, c.ink(), ShellPen.SMALL);
            at += LINE;
        }
        this.icon(pen, "software_manager", x + PAD, top + 34, 1.0F);
        this.link(pen, "add", ServerTasksTexts.ADD_ROLE, x + 34, top + 39, c.link(),
                () -> ActiveDesktop.requestTypeAtTerminal(List.of(FIND_ROLES)));
        pen.rect(x + PAD, top + 55, page - 24, ShellPen.THIN, c.rule());
        this.listRoles(pen, x, y, page, h, c);
        this.aside(pen, x + page + 10, top, c);
        this.tick(pen, x + PAD, y + h - 14, ServerTasksTexts.NOT_AGAIN, c.page(), c.box(), c.boxLight(), c.boxInk());
    }

    private void listRoles(final ShellPen pen, final int x, final int y, final int page, final int h, final Manage c) {
        final int top = y + BANNER_H + 10;
        if (this.told == null) {
            pen.text(ShellPen.say(ServerTasksTexts.WAITING), x + PAD, top + 62, c.ink(), ShellPen.SMALL);
            return;
        }
        final List<ServerRoles.Role> roles = this.told.roles();
        if (roles.isEmpty()) {
            float at = top + 62;
            for (final String line : AutopilotFiles.lines(pen, ShellPen.say(ServerTasksTexts.NO_ROLES), page - 30)) {
                pen.text(line, x + PAD, at, c.ink(), ShellPen.SMALL);
                at += LINE;
            }
            return;
        }
        pen.text(ShellPen.say(ServerTasksTexts.HAS_ROLES), x + PAD, top + 62, c.ink(), ShellPen.SMALL);
        this.shown = Math.max(1, (h - ROLES_Y - 16 + ROLE_STEP - ROLE_H) / ROLE_STEP);
        this.first = Math.max(0, Math.min(this.first, roles.size() - this.shown));
        for (int i = this.first; i < Math.min(roles.size(), this.first + this.shown); i++) {
            final ServerRoles.Role role = roles.get(i);
            final int at = y + ROLES_Y + (i - this.first) * ROLE_STEP;
            pen.rect(x + PAD, at, page - 24, ROLE_H, c.row());
            pen.frame(x + PAD, at, page - 24, ROLE_H, c.rowEdge(), ShellPen.THIN);
            this.icon(pen, role.program(), x + 18, at + 6, 1.5F);
            pen.bold(pen.cutBold(ShellPen.say(role.title()), page - 80, ShellPen.SMALL), x + 50, at + 4.67F, c.head(),
                    ShellPen.SMALL);
            pen.text(pen.cut(ShellPen.say(role.fact()), page - 80, ShellPen.SMALL), x + 50, at + 14.67F, c.ink(),
                    ShellPen.SMALL);
            final float next = this.way(pen, "manage." + i, wordsOf(role), x + 50, at + 25, c,
                    () -> open(role.keeper()));
            this.way(pen, "next." + i, ServerTasksTexts.NEXT_STEPS, next + 14, at + 25, c, () -> open("help_viewer"));
        }
        if (roles.size() > this.shown) {
            final float track = this.shown * ROLE_STEP - 3;
            final float each = track / roles.size();
            pen.rect(x + page - 8, y + ROLES_Y + each * this.first, 2, each * this.shown, c.rowEdge());
        }
    }

    private void aside(final ShellPen pen, final int x, final int top, final Manage c) {
        final Way[][] ways = {{
            new Way("administrative", ServerTasksTexts.ADMINISTRATIVE, () -> open("frames_services")),
            new Way("more", ServerTasksTexts.MORE_TOOLS, () -> open("settings")),
            new Way("update", ServerTasksTexts.FRAMES_UPDATE, () -> open("settings")),
            new Way("name", ServerTasksTexts.NAME_AND_DOMAIN, () -> open("system_properties")),
            new Way("security", ServerTasksTexts.SECURITY, () -> open("frames_firewall"))}, {
            new Way("help", ServerTasksTexts.HELP, () -> open("help_viewer")),
            new Way("deployment", ServerTasksTexts.DEPLOYMENT, () -> open("help_viewer")),
            new Way("common", ServerTasksTexts.COMMON, () -> open("task_manager"))}};
        final TextKey[] heads = {ServerTasksTexts.TOOLS, ServerTasksTexts.SEE_ALSO};
        for (int i = 0; i < ways.length; i++) {
            final int at = top + i * 88;
            pen.bold(ShellPen.say(heads[i]), x, at, c.head(), ShellPen.SMALL);
            pen.rect(x, at + 10, SIDE_W - 20, ShellPen.THIN, c.sideRule());
            for (int j = 0; j < ways[i].length; j++) {
                final Way way = ways[i][j];
                this.link(pen, way.id(), way.words(), x, at + 16 + j * LINK_H, c.link(), way.pressed());
            }
        }
    }

    // Initial Configuration Tasks

    private void initial(final ShellPen pen, final int x, final int y, final int w, final int h) {
        final Initial c = INITIAL.get();
        pen.rect(x, y, w, h, c.page());
        pen.fall(x, y, w, HEAD_H, c.page(), c.headFoot());
        pen.text(ShellPen.say(ServerTasksTexts.GET_READY), x + PAD, y + 8, c.title(), 1.5F);
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            pen.textTo(desktop.systemName(), x + w - 10, y + 14, c.sub(), ShellPen.SMALL);
        }
        pen.rect(x, y + HEAD_H, w, ShellPen.THIN, c.rule());
        if (this.told == null) {
            pen.text(ShellPen.say(ServerTasksTexts.WAITING), x + PAD, y + 44, c.value(), ShellPen.SMALL);
        } else {
            this.tasks(pen, x, y + 42, w, c);
        }
        final int foot = y + h - FOOT_H;
        pen.rect(x, foot, w, FOOT_H, c.foot());
        this.tick(pen, x + 10, foot + 7, ServerTasksTexts.NOT_AT_LOGON, c.page(), c.box(), c.box(), c.footInk());
        final int close = x + w - 60;
        pen.fall(close, foot + 4, 50, 14, pen.over(close, foot + 4, 50, 14) ? c.page() : c.buttonTop(),
                c.buttonFoot());
        pen.frame(close, foot + 4, 50, 14, c.box(), ShellPen.THIN);
        pen.textMid(ShellPen.say(ServerTasksTexts.CLOSE), close + 25, foot + 8.6F, c.buttonInk(), ShellPen.SMALL);
        pen.hit("close", close, foot + 4, 50, 14, () -> ActiveDesktop.requestClose(
                WindowKeys.INITIAL_CONFIGURATION));
    }

    private void tasks(final ShellPen pen, final int x, final int top, final int w, final Initial c) {
        final ServerTasksPayload.Facts facts = this.told.facts();
        final boolean networked = !facts.address().isEmpty();
        final Task[][] tasks = {{
            new Task("time", ServerTasksTexts.SET_TIME, clock(), true, () -> open("settings")),
            new Task("network", ServerTasksTexts.SET_NETWORK, networked ? (facts.fixed() ? ServerTasksTexts.FIXED
                    : ServerTasksTexts.GIVEN).with(facts.address()) : ServerTasksTexts.NO_NETWORK.text(), networked,
                    () -> open("settings")),
            new Task("name", ServerTasksTexts.SET_NAME, facts.domain().isEmpty() ? Text.literal(this.told.name())
                    : ServerTasksTexts.IN_DOMAIN.with(this.told.name(), facts.domain()), true,
                    () -> open("system_properties"))}, {
            new Task("updates", ServerTasksTexts.SET_UPDATES, this.told.mirror().isEmpty()
                    ? ServerTasksTexts.NO_MIRROR.text() : ServerTasksTexts.FROM.with(this.told.mirror()),
                    !this.told.mirror().isEmpty(), () -> open("settings"))}, {
            new Task("roles", ServerTasksTexts.SET_ROLES, this.rolesSaid(), !this.told.roles().isEmpty(),
                    () -> ActiveDesktop.requestTypeAtTerminal(List.of(FIND_ROLES))),
            new Task("remote", ServerTasksTexts.SET_REMOTE, (facts.remote() ? ServerTasksTexts.ON
                    : ServerTasksTexts.OFF).text(), facts.remote(), SystemPropertiesApp::openOnRemote),
            new Task("firewall", ServerTasksTexts.SET_FIREWALL, facts.firewall() ? facts.rules() == 0
                    ? ServerTasksTexts.ON.text() : ServerTasksTexts.ON_WITH_RULES.of(facts.rules())
                    : ServerTasksTexts.OFF.text(), facts.firewall(), () -> open("frames_firewall"))}};
        final TextKey[] heads = {ServerTasksTexts.WHAT_IT_IS, ServerTasksTexts.UP_TO_DATE,
            ServerTasksTexts.DO_SOMETHING};
        int at = top;
        for (int i = 0; i < tasks.length; i++) {
            pen.rect(x + 8, at, w - 16, 14, c.band());
            pen.rect(x + 8, at, 14, 14, c.number());
            pen.boldMid(Integer.toString(i + 1), x + 15, at + 4, c.onNumber(), ShellPen.SMALL);
            pen.bold(ShellPen.say(heads[i]), x + 28, at + 4, c.title(), ShellPen.SMALL);
            for (int j = 0; j < tasks[i].length; j++) {
                final Task task = tasks[i][j];
                final int row = at + 19 + j * TASK_H;
                pen.rect(x + 30, row + 1, 5, 5, task.done() ? c.done() : c.undone());
                this.link(pen, task.id(), task.words(), x + 42, row, c.link(), task.pressed());
                pen.text(pen.cut(ShellPen.say(task.now()), w - VALUE_X - 10, ShellPen.SMALL), x + VALUE_X, row,
                        c.value(), ShellPen.SMALL);
            }
            at += 24 + tasks[i].length * TASK_H;
        }
    }

    /* The roles by name, one after another, or that there are none. */
    private Text rolesSaid() {
        final List<ServerRoles.Role> roles = this.told.roles();
        return roles.isEmpty() ? ServerTasksTexts.NONE.text() : Text.literal(String.join(", ", roles.stream()
                .map(role -> ShellPen.say(role.title())).distinct().toList()));
    }

    private static Text clock() {
        final Minecraft game = Minecraft.getInstance();
        final long now = game.level == null ? 0L : game.level.getDayTime();
        return ServerTasksTexts.TIME.with(PanelTexts.DAY.with(now / DAY), DroidixDesk.clock(now));
    }

    // what both are made of

    private static TextKey wordsOf(final ServerRoles.Role role) {
        return switch (role.program()) {
            case "mirror_server" -> ServerTasksTexts.MANAGE_MIRROR;
            case "internet_expedition" -> ServerTasksTexts.MANAGE_SITE;
            default -> ServerTasksTexts.MANAGE_SERVER;
        };
    }

    /* A link after its arrow; answers where the next one may start. */
    private float way(final ShellPen pen, final String id, final TextKey words, final float x, final float y,
                      final Manage c, final Runnable pressed) {
        pen.glyph(UnixMarks.RIGHT, x, y + 1, c.arrow());
        return this.link(pen, id, words, x + 8, y, c.link(), pressed);
    }

    /* Words that open something, underlined under the pointer; answers where they end. */
    private float link(final ShellPen pen, final String id, final TextKey words, final float x, final float y,
                       final int ink, final Runnable pressed) {
        final String said = ShellPen.say(words);
        final float wide = pen.wide(said, ShellPen.SMALL);
        pen.text(said, x, y, ink, ShellPen.SMALL);
        if (pen.over(x - 1, y - 2, wide + 2, 11)) {
            pen.rect(x, y + 7.33F, wide, ShellPen.THIN, ink);
        }
        pen.hit(id, x - 1, y - 2, wide + 2, 11, pressed);
        return x + wide;
    }

    /* The box that keeps the window from coming up at the next start, and what it says. */
    private void tick(final ShellPen pen, final int x, final int y, final TextKey words, final int ground,
                      final int dark, final int light, final int ink) {
        final boolean off = this.told != null && !this.told.showNext();
        pen.rect(x, y, BOX, BOX, ground);
        pen.frame(x, y, BOX, BOX, light, ShellPen.THIN);
        pen.rect(x, y, BOX, ShellPen.THIN, dark);
        pen.rect(x, y, ShellPen.THIN, BOX, dark);
        if (off) {
            pen.glyphMid(DroidixMarks.TICK, x + BOX / 2F, y + BOX / 2F, ink);
        }
        final String said = ShellPen.say(words);
        pen.text(said, x + 13, y + 1, ink, ShellPen.SMALL);
        pen.hit("startup", x, y - 1, 14 + pen.wide(said, ShellPen.SMALL), BOX + 2, () -> this.showNext(off));
    }

    private void showNext(final boolean show) {
        if (this.told != null) {
            this.told = new ServerTasksPayload(this.told.hostPos(), this.told.name(), this.told.roles(),
                    this.told.facts(), this.told.mirror(), show);
            PacketDistributor.sendToServer(new WelcomeStartupPayload(this.host, show));
        }
    }

    private void icon(final ShellPen pen, final String program, final float x, final float y, final float times) {
        final GuiGraphics g = pen.graphics();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(times, times, 1);
        ProgramIcons.draw(g, 0, 0, ProgramIcons.SIZE, ProgramIcons.SIZE, ResourceLocation.fromNamespaceAndPath(
                JsComputers.MODID, program), this.page == Page.MANAGE ? "frames_xp" : "frames_7");
        g.pose().popPose();
    }

    private static void open(final String program) {
        DesktopScreen.requestOpen(JsComputers.MODID + ":" + program);
    }

    /** A link down the side. */
    private record Way(String id, TextKey words, Runnable pressed) {
    }

    /** Something to be set: the link that opens where, how it is set now, and whether that needs nothing more. */
    private record Task(String id, TextKey words, Text now, boolean done, Runnable pressed) {
    }

    /**
     * Manage Your Server's colours: its banner from left to right with the light over it and what is written there, the
     * page and its side, the headings, the words, the links, the rules, a role's ground and its line, the arrow before a
     * link, the rule down the side, and the box at its foot with its words, its shade and its light.
     */
    private record Manage(int from, int to, int stripe, int onBanner, int dimOnBanner, int page, int side, int head,
                          int ink, int link, int rule, int row, int rowEdge, int arrow, int sideRule, int boxInk,
                          int box, int boxLight) {
    }

    /**
     * Initial Configuration Tasks' colours: its page, the foot of its head, the title and the quieter words, the rule,
     * a heading's band with its number and what is written on that, what is set and what is not, the links, how each
     * thing is set, the foot with its boxes' line and its words, and its button.
     */
    private record Initial(int page, int headFoot, int title, int sub, int rule, int band, int number, int onNumber,
                           int done, int undone, int link, int value, int foot, int box, int footInk, int buttonTop,
                           int buttonFoot, int buttonInk) {
    }
}
