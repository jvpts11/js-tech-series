/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.StartFolder;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * One entry of a Start menu's programs: a program, a folder with its own entries, or the rule between two groups of
 * them.
 *
 * @param label    what it is called
 * @param icon     what draws its picture
 * @param launcher the program it starts, or null for a folder, a rule or an entry that does something else
 * @param run      what choosing it does, or null for a folder or a rule
 * @param under    what a folder holds
 * @param fresh    whether it is a program just installed and never started, or a folder that holds one
 */
record StartNode(String label, IPicture icon, @Nullable Launcher launcher, @Nullable Runnable run,
                 List<StartNode> under, boolean fresh) {

    /* The system's places, which the menus list on their own and not among the programs. */
    private static final List<ResourceLocation> PLACES = List.of(id("this_pc"), id("network"), id("printers"),
            Programs.SETTINGS, id("help_viewer"));
    private static final StartNode RULE = new StartNode("", (g, x, y, size) -> { }, null, null, List.of(), false);

    StartNode {
        under = List.copyOf(under);
    }

    /** What draws a picture in a square {@code size} wide. */
    interface IPicture {
        void draw(GuiGraphics g, int x, int y, int size);
    }

    /** Whether it is the rule between two groups. */
    boolean rule() {
        return this.launcher == null && this.run == null && this.under.isEmpty() && this.label.isEmpty();
    }

    boolean folder() {
        return this.run == null && !rule();
    }

    /** The programs it starts: its own, or every one inside a folder and its folders, by name. */
    List<StartNode> programsInside() {
        if (this.launcher != null) {
            return List.of(this);
        }
        return sorted(this.under.stream().flatMap(node -> node.programsInside().stream()).toList());
    }

    /** Whether it starts {@code target}, or is a folder with it somewhere inside. */
    boolean holds(final Launcher target) {
        return this.launcher != null && this.launcher.key().equals(target.key())
                || this.under.stream().anyMatch(node -> node.holds(target));
    }

    /** A program's entry, which starts it. */
    static StartNode of(final DesktopState desktop, final Launcher launcher) {
        return new StartNode(launcher.label(), program(desktop, launcher.programId()), launcher,
                () -> desktop.start().choose(launcher), List.of(),
                StartHabits.at(desktop.host()).isNew(launcher));
    }

    /** An entry that does something other than start one of the menu's programs. */
    static StartNode doing(final String label, final IPicture icon, final Runnable run) {
        return new StartNode(label, icon, null, run, List.of(), false);
    }

    /** A folder holding {@code under}, new while anything in it is. */
    static StartNode folder(final DesktopState desktop, final String label, final List<StartNode> under) {
        final IPicture folder = file(desktop, FileIcons.Kind.FOLDER);
        // Over the folder, small, the picture of the first program in it, as the menus told one from another.
        final StartNode first = under.stream().filter(node -> node.launcher() != null).findFirst().orElse(null);
        final IPicture picture = first == null ? folder : (g, x, y, size) -> {
            folder.draw(g, x, y, size);
            final int small = size * 6 / 10;
            first.icon().draw(g, x + size - small + 1, y + size - small + 1, small);
        };
        return new StartNode(label, picture, null, null, under, under.stream().anyMatch(StartNode::fresh));
    }

    /** A program's own picture, as this desktop draws it. */
    static IPicture program(final DesktopState desktop, final ResourceLocation program) {
        return (g, x, y, size) -> ProgramIcons.draw(g, x, y, size, size, program, desktop.icons());
    }

    /** A file's picture, as this desktop draws it. */
    static IPicture file(final DesktopState desktop, final FileIcons.Kind kind) {
        return (g, x, y, size) -> SkinSprites.draw(g, SkinSprites.find("file", kind.picture(), "doc",
                desktop.icons()), x, y, size, size, FileIcons.SIZE);
    }

    /**
     * Every program of this computer as All Programs lists it: the system's folders and the ones the setups made, and
     * under a rule the programs that stand outside them. The system's places are not among them.
     */
    static List<StartNode> programs(final DesktopState desktop) {
        return programs(desktop, PLACES);
    }

    /** The same, without the programs in {@code aside}, which the menu lists elsewhere. */
    static List<StartNode> programs(final DesktopState desktop, final List<ResourceLocation> aside) {
        final Map<StartFolder, List<StartNode>> in = new LinkedHashMap<>();
        for (final Launcher launcher : desktop.launcherList()) {
            if (!aside.contains(launcher.programId())) {
                put(in, desktop, launcher);
            }
        }
        final Launcher taskManager = desktop.catalogue().taskManager();
        if (taskManager != null) {
            put(in, desktop, taskManager);
        }
        final List<StartNode> outside = sorted(in.getOrDefault(StartFolder.NONE, List.of()));
        final List<StartNode> out = new ArrayList<>(folders(desktop, in, null));
        if (!out.isEmpty() && !outside.isEmpty()) {
            out.add(RULE);
        }
        out.addAll(outside);
        return out;
    }

    /** The files opened last on this computer by the player here, the latest first; one entry saying so for none. */
    static List<StartNode> recent(final DesktopState desktop) {
        final List<StartNode> out = new ArrayList<>();
        for (final String path : StartHabits.at(desktop.host()).recent()) {
            out.add(doing(FsPaths.fileName(path), file(desktop, FileIcons.kindOfPath(path, false)),
                    () -> desktop.opener().openFile(path)));
        }
        return out.isEmpty() ? List.of(empty()) : out;
    }

    /** What an empty folder holds: the word for it, which does nothing. */
    static StartNode empty() {
        return doing(GameText.resolve(ClassicStartTexts.EMPTY), (g, x, y, size) -> { }, () -> { });
    }

    /** Where this computer's edition keeps a person's things. */
    static FramesTree tree(final DesktopState desktop) {
        return FramesTree.of(OsRegistry.getOs(desktop.osId()));
    }

    /* The folders standing in {@code within}, each with its own folders first, then a rule, then its programs. */
    private static List<StartNode> folders(final DesktopState desktop, final Map<StartFolder, List<StartNode>> in,
                                           @Nullable final StartFolder within) {
        final Map<String, StartFolder> here = new LinkedHashMap<>();
        for (final StartFolder each : List.of(StartFolder.ACCESSORIES, StartFolder.ADMINISTRATIVE_TOOLS,
                StartFolder.GAMES, StartFolder.COMMUNICATIONS, StartFolder.ENTERTAINMENT,
                StartFolder.SYSTEM_TOOLS)) {
            here.put(each.id(), each);
        }
        final List<StartFolder> made = new ArrayList<>(in.keySet());
        made.removeIf(folder -> folder.equals(StartFolder.NONE) || here.containsKey(folder.id()));
        made.sort(Comparator.comparing(folder -> GameText.resolve(folder.name()), String.CASE_INSENSITIVE_ORDER));
        final List<StartFolder> all = new ArrayList<>(here.values());
        all.addAll(made);
        final List<StartNode> out = new ArrayList<>();
        for (final StartFolder folder : all) {
            if (folder.within() == null ? within != null : !folder.within().equals(within)) {
                continue;
            }
            final List<StartNode> under = new ArrayList<>(folders(desktop, in, folder));
            final List<StartNode> programs = sorted(in.getOrDefault(folder, List.of()));
            if (!under.isEmpty() && !programs.isEmpty()) {
                under.add(RULE);
            }
            under.addAll(programs);
            if (!under.isEmpty()) {
                out.add(folder(desktop, GameText.resolve(folder.name()), under));
            }
        }
        return out;
    }

    private static void put(final Map<StartFolder, List<StartNode>> in, final DesktopState desktop,
                            final Launcher launcher) {
        final ProgramSpec spec = launcher.programId() == null ? null : Programs.get(launcher.programId());
        in.computeIfAbsent(StartFolder.of(spec), folder -> new ArrayList<>()).add(of(desktop, launcher));
    }

    private static List<StartNode> sorted(final List<StartNode> nodes) {
        return nodes.stream().sorted(Comparator.comparing(StartNode::label, String.CASE_INSENSITIVE_ORDER)).toList();
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
