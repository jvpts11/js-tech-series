/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.HINT_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.IMAGES_COLUMNS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.IMAGES_HINT_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.IMAGES_PITCH;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.LEFT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.MACHINES;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.MACHINE_BAR_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.MACHINE_BAR_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_HEADER;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_ROW0;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_SCALE;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.columns;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.imagesRows;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.len;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.machine;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.right;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.row;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.under;

import dev.jstech.computers.cluster.GroupInstalls;
import dev.jstech.computers.cluster.ManagedServers;
import dev.jstech.computers.operation.payload.ClusterManagerStatePayload;
import dev.jstech.computers.operation.payload.ClusterManagerStatePayload.WireCluster;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.supercomputer.ClusterAnswers;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The Images tab: the systems and programs of the Mirrors the network reaches, each put on, updated on or taken off a
 * group of servers or a cluster, a few machines at a time, and the run under way with its machines.
 */
final class ClusterImagesTab implements IClusterTab {

    private final ClusterSections window;
    private final ClusterInventoryTab inventory;
    private final IClusterViews views;
    @Nullable
    private SupercomputerAppReplyPayload reply;
    private String chosen = "";
    private int scroll;
    private int target;

    private static final List<TextKey> HEADERS = List.of(ClusterSectionTexts.WHAT, ClusterSectionTexts.KIND,
            ClusterSectionTexts.VERSION, ClusterSectionTexts.FROM, ClusterSectionTexts.SIZE);
    private static final String SYSTEM = "system";
    /* The package row's words, as the computer writes them. */
    private static final int I_NAME = 1;
    private static final int I_KIND = 2;
    private static final int I_VERSION = 3;
    private static final int I_FROM = 4;
    private static final int I_SIZE = 5;
    private static final int I_REPOSITORY = 6;
    private static final int I_ENTRY = 7;

    ClusterImagesTab(final ClusterSections window, final ClusterInventoryTab inventory, final IClusterViews views) {
        this.window = window;
        this.inventory = inventory;
        this.views = views;
    }

    @Override
    public TextKey name() {
        return ClusterSectionTexts.IMAGES;
    }

    @Override
    public void ask() {
        window.ask(ClusterAnswers.IMAGES, "");
        if (inventory.reply() == null) {
            window.ask(ClusterAnswers.INVENTORY, "");
        }
    }

    @Override
    public boolean takes(final int action) {
        return action == ClusterAnswers.IMAGES || action == ClusterAnswers.INSTALL;
    }

    @Override
    public void accept(final SupercomputerAppReplyPayload answer) {
        this.reply = answer;
    }

    @Override
    public void render(final ClusterKit kit, final int width, final int height) {
        final ClusterKit.Colours c = kit.c();
        final int r = right(width);
        final String title = GameText.resolve(ClusterSectionTexts.IMAGES_TITLE);
        kit.title(title, LEFT, TITLE_Y);
        final int hintX = Math.max(IMAGES_HINT_X, LEFT + kit.titleWidth(title) + len(12));
        kit.words(GameText.resolve(ClusterSectionTexts.IMAGES_HINT), hintX, HINT_Y, r - hintX, c.dim());
        final int[] col = columns(IMAGES_COLUMNS, LEFT, width);
        kit.header(LEFT, r, SERVERS_HEADER, col, HEADERS);
        final List<String[]> packages = ClusterRows.of(reply, "I");
        if (chosen.isEmpty() && !packages.isEmpty()) {
            chosen = key(packages.getFirst());
        }
        final int fits = imagesRows(height, ClusterRows.first(reply, "L") != null);
        scroll = Math.max(0, Math.min(scroll, packages.size() - fits));
        final int shown = Math.min(fits, packages.size() - scroll);
        kit.grip(r, row(SERVERS_ROW0, IMAGES_PITCH, 0) - 4, fits * IMAGES_PITCH, scroll, shown, packages.size(),
                to -> scroll = to);
        String[] picked = null;
        for (int i = 0; i < shown; i++) {
            final String[] p = packages.get(scroll + i);
            final int y = row(SERVERS_ROW0, IMAGES_PITCH, i);
            final String key = key(p);
            if (key.equals(chosen)) {
                kit.chosen(LEFT, r, y);
                picked = p;
            }
            kit.row(LEFT, r, y, () -> chosen = key);
            kit.words(ClusterRows.word(p, I_NAME), col[0], y, col[1] - col[0] - len(6), c.ink());
            kit.words(GameText.resolve(SYSTEM.equals(ClusterRows.word(p, I_KIND)) ? ClusterSectionTexts.KIND_SYSTEM
                    : ClusterSectionTexts.KIND_PROGRAM), col[1], y, col[2] - col[1] - len(6), c.ink());
            kit.words(ClusterRows.word(p, I_VERSION), col[2], y, col[3] - col[2] - len(6), c.ink());
            kit.words(ClusterRows.word(p, I_FROM), col[3], y, col[4] - col[3] - len(6), c.ink());
            kit.text(ClusterKit.size(ClusterRows.number(p, I_SIZE)), col[4], y, c.ink());
        }
        final int buttons = under(SERVERS_ROW0, IMAGES_PITCH, shown, 6);
        final String[] p = picked;
        final boolean program = p != null && !SYSTEM.equals(ClusterRows.word(p, I_KIND));
        int next = kit.button(LEFT, buttons, GameText.resolve(ClusterSectionTexts.INSTALL), true, p != null,
                () -> openTargets(p, GroupInstalls.Mode.INSTALL));
        next = kit.button(next, buttons, GameText.resolve(ClusterSectionTexts.UPDATE), false, p != null,
                () -> openTargets(p, GroupInstalls.Mode.UPDATE));
        kit.button(next, buttons, GameText.resolve(ClusterSectionTexts.REMOVE), false, program,
                () -> openTargets(p, GroupInstalls.Mode.REMOVE));
        final int line = under(SERVERS_ROW0, IMAGES_PITCH, shown, 44);
        kit.hline(LEFT, r, line, c.line());
        run(kit, shown, line, width);
    }

    @Override
    public String statusLeft() {
        if (reply == null) {
            return GameText.resolve(ClusterManagerTexts.REACHING);
        }
        final List<String[]> mirrors = ClusterRows.of(reply, "R");
        if (mirrors.isEmpty()) {
            return GameText.resolve(ClusterSectionTexts.NO_MIRROR);
        }
        final List<String> names = new ArrayList<>();
        for (final String[] m : mirrors) {
            names.add(ClusterRows.yes(m, 2) ? GameText.resolve(ClusterSectionTexts.FEDERATED.with(
                    ClusterRows.word(m, 1))) : ClusterRows.word(m, 1));
        }
        final String list = ClusterKit.list(names, ClusterSectionTexts.AND);
        return GameText.resolve(names.size() == 1 ? ClusterSectionTexts.MIRROR_REACHED.with(list)
                : ClusterSectionTexts.MIRRORS_REACHED.with(names.size(), list));
    }

    @Override
    public String statusRight() {
        final String[] run = ClusterRows.first(reply, "L");
        if (run == null) {
            return "";
        }
        final TextKey said = switch (GroupInstalls.Mode.valueOf(ClusterRows.word(run, 1))) {
            case INSTALL -> ClusterSectionTexts.RUN_STATUS;
            case UPDATE -> ClusterSectionTexts.RUN_UPDATE_STATUS;
            case REMOVE -> ClusterSectionTexts.RUN_REMOVE_STATUS;
        };
        return GameText.resolve(said.with(ClusterRows.word(run, 2), ClusterRows.word(run, 6),
                ClusterRows.word(run, 7)));
    }

    @Override
    public boolean scroll(final double delta) {
        scroll = Math.max(0, scroll + (delta > 0 ? -1 : 1));
        return true;
    }

    /* The run under way: what it puts where, how, and its last machines with how far each is. */
    private void run(final ClusterKit kit, final int shown, final int line, final int width) {
        final ClusterKit.Colours c = kit.c();
        final int wide = right(width) - LEFT;
        final String[] run = ClusterRows.first(reply, "L");
        if (run == null) {
            return;
        }
        final GroupInstalls.Mode mode = GroupInstalls.Mode.valueOf(ClusterRows.word(run, 1));
        final boolean system = ClusterRows.yes(run, 5);
        final String what = ClusterRows.word(run, 3);
        final String where = ClusterRows.word(run, 2);
        final TextKey title = switch (mode) {
            case INSTALL -> system ? ClusterSectionTexts.INSTALLING_BOOT : ClusterSectionTexts.INSTALLING_PACKAGE;
            case UPDATE -> ClusterSectionTexts.UPDATING_ON;
            case REMOVE -> ClusterSectionTexts.REMOVING_FROM;
        };
        kit.title(kit.clip(GameText.resolve(title.with(what, where)), Math.round(wide / TITLE_SCALE)), LEFT,
                line + len(10));
        final String card = GameText.resolve(ClusterSectionTexts.THE_CARD);
        final String from = ClusterRows.word(run, 4);
        final String lanes = ClusterRows.word(run, 8);
        kit.words(GameText.resolve((system ? ClusterSectionTexts.BOOT_HOW_1
                : ClusterSectionTexts.PACKAGE_HOW_1).with(from)), LEFT, line + len(38), wide, c.dim());
        kit.words(GameText.resolve((system ? ClusterSectionTexts.BOOT_HOW_2
                : ClusterSectionTexts.PACKAGE_HOW_2).with(lanes, card)), LEFT, line + len(54), wide, c.dim());
        final List<String[]> machines = machinesOfFirstRun();
        final int first = Math.max(0, machines.size() - MACHINES);
        for (int i = first; i < machines.size(); i++) {
            final String[] m = machines.get(i);
            final int[] at = machine(shown, i - first, width);
            final int permille = ClusterRows.number(m, 2);
            kit.words(ManagedServers.shortName(ClusterRows.word(m, 1)), at[0], at[1], MACHINE_BAR_X - len(4), c.ink());
            kit.bar(at[0] + MACHINE_BAR_X, at[1] + len(2), MACHINE_BAR_W, permille,
                    permille >= 1000 ? c.green() : c.blue());
        }
    }

    /* The machine rows that follow the first run's row. */
    private List<String[]> machinesOfFirstRun() {
        final List<String[]> out = new ArrayList<>();
        if (reply == null) {
            return out;
        }
        boolean in = false;
        for (int i = 0; i < reply.rows().size(); i++) {
            final String[] cells = reply.cells(i);
            if (cells.length == 0) {
                continue;
            }
            if ("L".equals(cells[0])) {
                if (in) {
                    break;
                }
                in = true;
            } else if (in && "N".equals(cells[0])) {
                out.add(cells);
            }
        }
        return out;
    }

    /* The groups and clusters a run can go to, to choose one; then the run asked for. */
    private void openTargets(final String[] pkg, final GroupInstalls.Mode mode) {
        final List<String> labels = new ArrayList<>();
        final List<String> keys = new ArrayList<>();
        for (final String[] g : ClusterRows.of(inventory.reply(), "G")) {
            final String name = ClusterRows.word(g, 1);
            labels.add(name.isEmpty() ? GameText.resolve(ClusterSectionTexts.STANDALONE_TITLE) : name);
            keys.add(name);
        }
        for (final WireCluster cluster : views.clusters()) {
            if (cluster.kind() != ClusterManagerStatePayload.KIND_AI) {
                labels.add(cluster.name());
                keys.add(ClusterAnswers.CLUSTER_MARK + cluster.kind() + ":" + cluster.index());
            }
        }
        target = 0;
        final String name = ClusterRows.word(pkg, I_NAME);
        final TextKey title = switch (mode) {
            case INSTALL -> ClusterSectionTexts.INSTALL_TITLE;
            case UPDATE -> ClusterSectionTexts.UPDATE_TITLE;
            case REMOVE -> ClusterSectionTexts.REMOVE_TITLE;
        };
        final ClusterDialog dialog = new ClusterDialog(GameText.resolve(title.with(name)), window::closeDialog);
        if (keys.isEmpty()) {
            window.open(dialog.choices(List.of(GameText.resolve(ClusterSectionTexts.NO_TARGET)), i -> false, i -> {
            }));
            return;
        }
        window.open(dialog.choices(labels, i -> i == target, i -> target = i)
                .ok(GameText.resolve(ClusterSectionTexts.OK), () -> window.ask(ClusterAnswers.INSTALL,
                        String.join("|", keys.get(target), ClusterRows.word(pkg, I_REPOSITORY),
                                ClusterRows.word(pkg, I_ENTRY), mode.name(), labels.get(target)))));
    }

    private static String key(final String[] p) {
        return ClusterRows.word(p, I_REPOSITORY) + ":" + ClusterRows.word(p, I_ENTRY);
    }
}
