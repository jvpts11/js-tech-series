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
import dev.jstech.computers.operation.payload.desktop.FramerPayload;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.framer.FramerPrograms;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Framer's configuration (computers/docs/design/operating-systems.md): the Frames programs this Linux machine runs and
 * the Frames each is told it runs on, the default for the rest. A program opened twice in the list runs, drawn as its
 * Frames; Add program lists the Frames programs the machine has for Framer to run, Remove takes one off; OK and Apply
 * keep the changes on the machine, Cancel forgets them.
 */
@PaletteHolder
@TextHolder
public final class FramerConfigApp implements IDesktopApp {

    private final IHostAddress host;
    private final IHostAddress monitor;
    private final ResourceLocation desktop;
    private Map<String, FramerPrograms.Version> programs = FramerPrograms.read(List.of());
    /* The programs the machine has for Framer to run, by id; one it no longer has stays on the list, dim. */
    private Set<String> runs = Set.of();
    private int chosen;
    private boolean adding;
    private Tab tab = Tab.APPLICATIONS;
    private long lastClickAt;
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;
    /* Where the last frame drew the buttons and the version box, sized to their words, for the clicks. */
    private int addW = 80;
    private int removeW = 80;
    private int versionX = 84;
    private OsSkin skin = OsSkin.fallback();

    private static final Set<FramerConfigApp> OPEN = new HashSet<>();
    private static final int TABS_H = 16;
    private static final int ROW_H = 11;
    /* The room under the program list: the buttons, the version box and the hint, inside the group's frame. */
    private static final int LIST_FOOT = 74;
    private static final long DOUBLE_CLICK = 300L;
    /** Framer's colours: its mark and the selection. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/framer",
            new Colours(0xFF8A1C24, 0xFF0A246A, 0xFFFFFFFF));

    private static final TextKey TITLE = TextKey.of("jsc.framer.title", "Framer configuration");
    private static final TextKey HEAD = TextKey.of("jsc.framer.head", "Framer 9.0");
    private static final TextKey SUB = TextKey.of("jsc.framer.sub", "Runs Frames programs on Linux, without Frames.");
    private static final TextKey GROUP = TextKey.of("jsc.framer.group", "Application settings");
    private static final TextKey EACH = TextKey.of("jsc.framer.each", "Each program can see a different Frames.");
    private static final TextKey PROGRAM = TextKey.of("jsc.framer.program", "Program");
    private static final TextKey PRETENDS = TextKey.of("jsc.framer.pretends", "Pretends to be");
    private static final TextKey DEFAULT = TextKey.of("jsc.framer.default", "Default Settings");
    private static final TextKey ADD = TextKey.of("jsc.framer.add", "Add program...");
    private static final TextKey REMOVE = TextKey.of("jsc.framer.remove", "Remove program");
    private static final TextKey VERSION = TextKey.of("jsc.framer.version", "Frames version:");
    private static final TextKey OK = TextKey.of("jsc.framer.ok", "OK");
    private static final TextKey CANCEL = TextKey.of("jsc.framer.cancel", "Cancel");
    private static final TextKey APPLY = TextKey.of("jsc.framer.apply", "Apply");
    private static final TextKey RUN_HINT = TextKey.of("jsc.framer.run_hint",
            "Open a program twice to run it as the Frames it sees.");
    private static final TextKey NOT_INSTALLED = TextKey.of("jsc.framer.not_installed",
            "%s is not installed here: run its setup first.");
    private static final TextKey PICK = TextKey.of("jsc.framer.pick", "Choose the Frames program to add:");
    private static final TextKey TAB_APPLICATIONS = TextKey.of("jsc.framer.tab.applications", "Applications");
    private static final TextKey TAB_LIBRARIES = TextKey.of("jsc.framer.tab.libraries", "Libraries");
    private static final TextKey TAB_GRAPHICS = TextKey.of("jsc.framer.tab.graphics", "Graphics");
    private static final TextKey TAB_DRIVES = TextKey.of("jsc.framer.tab.drives", "Drives");
    private static final TextKey TAB_AUDIO = TextKey.of("jsc.framer.tab.audio", "Audio");
    private static final TextKey TAB_ABOUT = TextKey.of("jsc.framer.tab.about", "About");
    private static final TextKey LIBRARIES = TextKey.of("jsc.framer.libraries",
            "Framer answers a program's calls to Frames with its own: no part of Frames is needed.");
    private static final TextKey GRAPHICS = TextKey.of("jsc.framer.graphics",
            "A program's windows are drawn as the Frames it sees, on this machine's own graphics.");
    private static final TextKey DRIVES = TextKey.of("jsc.framer.drives",
            "Drive C: is the folder .framer/drive_c in your home; your home is drive Z:.");
    private static final TextKey AUDIO = TextKey.of("jsc.framer.audio",
            "A program's sounds play through this machine's own sound.");
    private static final TextKey ABOUT = TextKey.of("jsc.framer.about",
            "Framer 9.0, free software: it runs Frames programs on Linux and pretends to be the Frames each asks.");

    public FramerConfigApp(final IHostAddress host, final IHostAddress monitor, final ResourceLocation desktop) {
        this.host = host;
        this.monitor = monitor;
        this.desktop = desktop;
        OPEN.add(this);
        PacketDistributor.sendToServer(new FramerPayload(host, true, false, List.of(), List.of()));
    }

    /** What the machine keeps: each open configuration of that machine takes it. */
    public static void accept(final FramerPayload payload) {
        for (final FramerConfigApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.programs = FramerPrograms.read(payload.lines());
                app.runs = Set.copyOf(payload.runs());
                app.chosen = Math.min(app.chosen, app.programs.size() - 1);
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 310;
    }

    @Override
    public int defaultHeight() {
        return 230;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        final Colours c = PALETTE.get();
        g.fill(x, y, x + width, y + height, skin.windowBg());
        int tx = x + 4;
        for (final Tab one : Tab.values()) {
            final String label = GameText.resolve(one.label);
            final int tw = font.width(label) + 8;
            skin.tab(g, font, tx, y + 3, tw, 12, label, one == tab);
            tx += tw + 1;
        }
        final int top = y + TABS_H + 4;
        for (int i = 0; i < 3; i++) {
            Draw.outline(g, x + 8 + i * 3, top + i * 3, 18 - i * 6, 18 - i * 6, c.mark());
        }
        Draw.text(g, font, GameText.resolve(HEAD), x + 32, top + 1, skin.text());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(SUB), width - 40), x + 32, top + 11, skin.dim());
        final int paneY = top + 26;
        final int paneBottom = y + height - 22;
        if (tab == Tab.APPLICATIONS) {
            renderApplications(g, font, c, x + 8, paneY, width - 16, paneBottom - paneY);
        } else {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(tab.about), width - 20), x + 10, paneY + 6,
                    skin.text());
        }
        final int by = y + height - 18;
        skin.button(g, font, x + width - 168, by, 50, 14, GameText.resolve(OK), false, false, true);
        skin.button(g, font, x + width - 114, by, 50, 14, GameText.resolve(CANCEL), false, false, false);
        skin.button(g, font, x + width - 60, by, 50, 14, GameText.resolve(APPLY), false, false, false);
        if (adding) {
            renderPicker(g, font, c, x + 30, y + 30, width - 60, height - 60);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (adding) {
            clickPicker(mouseX, mouseY);
            return;
        }
        if (mouseY < lastY + TABS_H) {
            final Font font = Minecraft.getInstance().font;
            int tx = lastX + 4;
            for (final Tab one : Tab.values()) {
                final int tw = font.width(GameText.resolve(one.label)) + 8;
                if (mouseX >= tx && mouseX < tx + tw) {
                    tab = one;
                }
                tx += tw + 1;
            }
            return;
        }
        final int by = lastY + lastH - 18;
        if (mouseY >= by && mouseY < by + 14) {
            final double rx = mouseX - lastX;
            if (rx >= lastW - 168 && rx < lastW - 118) {
                save();
                ActiveDesktop.closeWindowFor(this);
            } else if (rx >= lastW - 114 && rx < lastW - 64) {
                ActiveDesktop.closeWindowFor(this);
            } else if (rx >= lastW - 60 && rx < lastW - 10) {
                save();
            }
            return;
        }
        if (tab == Tab.APPLICATIONS) {
            clickApplications(mouseX, mouseY);
        }
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.one("tab", () -> this.tab, told -> this.tab = told, Tab.values())
                .number("chosen", () -> this.chosen, told -> this.chosen = told)
                .on("adding", () -> this.adding, told -> this.adding = told);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    private void renderApplications(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                    final int w, final int h) {
        skin.panel(g, x, y, w, h);
        Draw.text(g, font, GameText.resolve(GROUP), x + 6, y + 3, skin.text());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(EACH), w - 12), x + 6, y + 14, skin.text());
        final int listY = y + 26;
        final int listH = h - LIST_FOOT;
        skin.field(g, x + 6, listY, w - 12, listH, false);
        Draw.text(g, font, GameText.resolve(PROGRAM), x + 10, listY + 2, skin.text());
        Draw.text(g, font, GameText.resolve(PRETENDS), x + w / 2 + 4, listY + 2, skin.text());
        g.fill(x + 7, listY + 11, x + w - 7, listY + 12, skin.dim());
        final List<String> keys = new ArrayList<>(programs.keySet());
        for (int i = 0; i < keys.size() && rowFits(i, 13, listH); i++) {
            final int ry = listY + 13 + i * ROW_H;
            final boolean on = i == chosen;
            if (on) {
                g.fill(x + 7, ry - 1, x + w - 7, ry + ROW_H - 1, c.select());
            }
            final int ink = on ? c.selectInk() : here(keys.get(i)) ? skin.text() : skin.dim();
            Draw.text(g, font, Texts.clip(font, nameOf(keys.get(i)), w / 2 - 12), x + 10, ry, ink);
            Draw.text(g, font, programs.get(keys.get(i)).shown(), x + w / 2 + 4, ry, ink);
        }
        final int by = listY + listH + 4;
        final String add = GameText.resolve(ADD);
        final String remove = GameText.resolve(REMOVE);
        final String version = GameText.resolve(VERSION);
        addW = Math.max(80, font.width(add) + 12);
        removeW = Math.max(80, font.width(remove) + 12);
        versionX = font.width(version) + 12;
        skin.button(g, font, x + 6, by, addW, 13, add, false, false, false);
        skin.button(g, font, x + 6 + addW + 4, by, removeW, 13, remove, false, false, false);
        Draw.text(g, font, version, x + 6, by + 20, skin.text());
        skin.field(g, x + versionX, by + 18, w - versionX - 12, 12, false);
        Draw.text(g, font, current().shown(), x + versionX + 4, by + 20, skin.text());
        skin.button(g, font, x + w - 21, by + 19, 9, 10, "v", false, false, false);
        final String key = keys.get(Math.max(0, Math.min(chosen, keys.size() - 1)));
        final String hint = GameText.resolve(here(key) ? RUN_HINT.text() : NOT_INSTALLED.with(nameOf(key)));
        Draw.text(g, font, Texts.clip(font, hint, w - 12), x + 6, by + 33, skin.dim());
    }

    private void clickApplications(final double mouseX, final double mouseY) {
        final int x = lastX + 8;
        final int w = lastW - 16;
        final int y = lastY + TABS_H + 4 + 26;
        final int h = lastY + lastH - 22 - y;
        final int listY = y + 26;
        final int listH = h - LIST_FOOT;
        final int by = listY + listH + 4;
        final List<String> keys = new ArrayList<>(programs.keySet());
        if (mouseY >= listY + 13 && mouseY < listY + listH) {
            final int index = (int) ((mouseY - listY - 13) / ROW_H);
            if (index >= 0 && index < keys.size() && rowFits(index, 13, listH)) {
                final long now = Util.getMillis();
                if (index == chosen && now - lastClickAt < DOUBLE_CLICK) {
                    run(keys.get(index));
                }
                chosen = index;
                lastClickAt = now;
            }
            return;
        }
        if (mouseY >= by && mouseY < by + 13) {
            final int removeX = x + 6 + addW + 4;
            if (mouseX >= x + 6 && mouseX < x + 6 + addW) {
                adding = true;
            } else if (mouseX >= removeX && mouseX < removeX + removeW && chosen > 0) {
                final Map<String, FramerPrograms.Version> next = new LinkedHashMap<>(programs);
                next.remove(keys.get(chosen));
                programs = next;
                chosen = Math.min(chosen, programs.size() - 1);
            }
            return;
        }
        if (mouseY >= by + 18 && mouseY < by + 30 && mouseX >= x + versionX) {
            final Map<String, FramerPrograms.Version> next = new LinkedHashMap<>(programs);
            next.put(keys.get(chosen), current().next());
            programs = next;
        }
    }

    /* Whether the line {@code key} is of a program the machine has; the default is of none and always there. */
    private boolean here(final String key) {
        return FramerPrograms.DEFAULT.equals(key) || runs.contains(key);
    }

    /* The list of Frames programs Framer runs that are not in the list yet. */
    private void renderPicker(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                              final int w, final int h) {
        skin.panel(g, x, y, w, h);
        Draw.text(g, font, GameText.resolve(PICK), x + 6, y + 4, skin.text());
        final List<ProgramSpec> offered = offered();
        for (int i = 0; i < offered.size() && rowFits(i, 18, h); i++) {
            Draw.text(g, font, Texts.clip(font, offered.get(i).commandName() + ".exe  " + offered.get(i).displayName(),
                    w - 12), x + 8, y + 18 + i * ROW_H, skin.text());
        }
    }

    private void clickPicker(final double mouseX, final double mouseY) {
        final int y = lastY + 30;
        final int index = (int) ((mouseY - y - 18) / ROW_H);
        final List<ProgramSpec> offered = offered();
        if (mouseY >= y + 18 && index >= 0 && index < offered.size() && rowFits(index, 18, lastH - 60)) {
            final Map<String, FramerPrograms.Version> next = new LinkedHashMap<>(programs);
            next.put(offered.get(index).id().toString(), FramerPrograms.versionOf(programs, ""));
            programs = next;
            chosen = programs.size() - 1;
        }
        adding = false;
    }

    /*
     * Whether row {@code index} of a list whose rows start {@code head} below its top is drawn in a box {@code height}
     * tall: a row that does not fit whole is left out, and is no row to click either.
     */
    private static boolean rowFits(final int index, final int head, final int height) {
        return head + (index + 1) * ROW_H < height;
    }

    /* The Frames programs the machine has that open a window, not yet in the list. */
    private List<ProgramSpec> offered() {
        final List<ProgramSpec> out = new ArrayList<>();
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (runs.contains(spec.id().toString()) && ProgramClient.factory(spec.id()) != null
                    && !programs.containsKey(spec.id().toString())) {
                out.add(spec);
            }
        }
        out.sort((a, b) -> a.commandName().compareTo(b.commandName()));
        return out;
    }

    /* Runs {@code key}'s program, when the machine has it, in a window of its own, drawn as the Frames it sees. */
    private void run(final String key) {
        final ResourceLocation id = runs.contains(key) ? ResourceLocation.tryParse(key) : null;
        final ProgramClient.IDesktopAppFactory factory = id == null ? null : ProgramClient.factory(id);
        if (factory == null) {
            return;
        }
        ActiveDesktop.openApp(WindowKeys.of(id), new FramedApp(factory.create(host, monitor, desktop),
                FramerPrograms.versionOf(programs, key)));
    }

    private void save() {
        PacketDistributor.sendToServer(new FramerPayload(host, true, true, FramerPrograms.write(programs), List.of()));
    }

    private FramerPrograms.Version current() {
        final List<String> keys = new ArrayList<>(programs.keySet());
        return programs.get(keys.get(Math.max(0, Math.min(chosen, keys.size() - 1))));
    }

    /* A program's line: the default by its name, a program as the file Frames ran it from. */
    private static String nameOf(final String key) {
        if (FramerPrograms.DEFAULT.equals(key)) {
            return GameText.resolve(DEFAULT);
        }
        final ResourceLocation id = ResourceLocation.tryParse(key);
        final ProgramSpec spec = id == null ? null : OsRegistry.getProgram(id);
        return spec == null ? key : spec.commandName() + ".exe";
    }

    /* The tabs, each the words it shows; Applications is drawn on its own. */
    private enum Tab {
        APPLICATIONS(TAB_APPLICATIONS, ABOUT), LIBRARIES(TAB_LIBRARIES, FramerConfigApp.LIBRARIES),
        GRAPHICS(TAB_GRAPHICS, FramerConfigApp.GRAPHICS), DRIVES(TAB_DRIVES, FramerConfigApp.DRIVES),
        AUDIO(TAB_AUDIO, FramerConfigApp.AUDIO), ABOUT_TAB(TAB_ABOUT, ABOUT);

        private final TextKey label;
        private final TextKey about;

        Tab(final TextKey label, final TextKey about) {
            this.label = label;
            this.about = about;
        }
    }

    /** Framer's colours. */
    public record Colours(int mark, int select, int selectInk) {
    }
}
