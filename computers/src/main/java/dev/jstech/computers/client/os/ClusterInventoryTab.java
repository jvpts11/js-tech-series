/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.BUTTON_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.FORM_FIELD_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_BAND_RIGHT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_BAND_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUPS_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_COUNT_RIGHT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_HINT_DY;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_HINT_PITCH;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_NAME_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.HINT_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.LEFT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.NOTE_PITCH;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.ROW_PITCH;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_BAND_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_COLUMNS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_HEADER;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_HINT_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_ROW0;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.STRIP_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.bottomButtons;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.columns;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.formField;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.groupRow;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.groupsShown;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.len;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.newGroupButton;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.notesFit;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.notesY;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.right;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.row;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.serversRows;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.statusTop;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.under;

import dev.jstech.computers.cluster.ManagedServers;
import dev.jstech.computers.operation.payload.ClusterManagerStatePayload;
import dev.jstech.computers.operation.payload.ClusterManagerStatePayload.WireCluster;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.supercomputer.AnswerText;
import dev.jstech.computers.operation.payload.supercomputer.ClusterAnswers;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The Inventory tab: on the left every group of machines, the supercomputers and the datacenter sections (one with AI
 * Racks marked as the AI cluster it is) among the groups of servers the player makes; on the right a chosen group's
 * servers and the form that adds one, or a chosen cluster's own views.
 */
final class ClusterInventoryTab implements IClusterTab {

    private final ClusterSections window;
    private final IClusterViews views;
    private final TextField server;
    private final TextField password;
    private final TextField group;
    private final TextField groupName;
    @Nullable
    private SupercomputerAppReplyPayload reply;
    private String picked = ALL;
    private String chosenServer = "";
    private int scroll;
    private int groupScroll;
    /* Why the last server typed was not added; empty when nothing was refused. */
    private String refusal = "";
    /* The group asked for and not yet made; empty when none is. */
    private String making = "";

    private static final String ALL = "all";
    private static final String CLUSTER = "c:";
    private static final String GROUP = "g:";
    private static final List<TextKey> HEADERS = List.of(ClusterSectionTexts.MACHINE, ClusterSectionTexts.ADDRESS,
            ClusterSectionTexts.SYSTEM, ClusterSectionTexts.MANAGED, ClusterSectionTexts.STATE);
    /* The server row's words, as the computer writes them. */
    private static final int S_GROUP = 1;
    private static final int S_NAME = 2;
    private static final int S_ADDRESS = 3;
    private static final int S_SYSTEM = 4;
    private static final int S_MANAGED = 5;
    private static final int S_RUNNING = 6;
    private static final int S_FEDERATED = 7;
    private static final int S_NETWORK = 9;
    private static final int S_UPDATING = 10;

    ClusterInventoryTab(final ClusterSections window, final IClusterViews views) {
        this.window = window;
        this.views = views;
        this.server = window.nameField(64);
        this.password = window.field(32);
        this.group = window.nameField(32);
        this.groupName = window.nameField(32);
        password.setMasked(() -> true);
        // A form being filled in again is another try, which nobody has refused yet; Enter in it is its Add.
        for (final TextField field : List.of(server, password, group)) {
            field.setOnEdit(() -> refusal = "");
            field.setOnEnter(typed -> add());
        }
    }

    @Override
    public TextKey name() {
        return ClusterSectionTexts.INVENTORY;
    }

    @Override
    public void opened() {
        refusal = "";
    }

    @Override
    public void ask() {
        window.ask(ClusterAnswers.INVENTORY, "");
    }

    @Override
    public boolean takes(final int action) {
        return action >= ClusterAnswers.INVENTORY && action <= ClusterAnswers.REMOVE;
    }

    @Override
    public void accept(final SupercomputerAppReplyPayload answer) {
        this.reply = answer;
        if (answer.action() == ClusterAnswers.ADD) {
            final String[] why = ClusterRows.first(answer, "N");
            refusal = answer.ok() ? "" : GameText.resolve(why == null ? ClusterSectionTexts.REFUSED.text()
                    : AnswerText.read(ClusterRows.word(why, 1)));
            if (answer.ok()) {
                server.set("");
                password.set("");
            }
        } else if (answer.action() == ClusterAnswers.NEW_GROUP) {
            // The group is only there to go to once the computer lists it, made now or there already.
            for (final String[] g : ClusterRows.of(answer, "G")) {
                if (!making.isEmpty() && ClusterRows.word(g, 1).equals(making)) {
                    picked = GROUP + making;
                    group.set(making);
                }
            }
            making = "";
        }
    }

    /** The last answer, which the Images tab reads its groups from. */
    @Nullable
    SupercomputerAppReplyPayload reply() {
        return reply;
    }

    @Override
    public boolean drawsWholeBody() {
        return views.shown() == null;
    }

    @Override
    public void render(final ClusterKit kit, final int width, final int height) {
        groups(kit, height);
        if (views.shown() == null) {
            servers(kit, width, height);
        }
    }

    @Override
    public String statusLeft() {
        if (reply == null) {
            return GameText.resolve(ClusterManagerTexts.REACHING);
        }
        final List<String[]> servers = ClusterRows.of(reply, "S");
        final Set<String> networks = new HashSet<>();
        for (final String[] s : servers) {
            networks.add(ClusterRows.word(s, S_NETWORK));
        }
        return GameText.resolve(ClusterSectionTexts.MACHINES_IN.with(servers.size(), entries().size() - 1,
                networks.size()));
    }

    @Override
    public String statusRight() {
        final String[] h = ClusterRows.first(reply, "H");
        if (h == null) {
            return "";
        }
        final String card = ClusterRows.word(h, 2);
        final ResourceLocation id = card.isEmpty() ? null : ResourceLocation.tryParse(card);
        if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
            return GameText.resolve(ClusterSectionTexts.MANAGING_BARE.with(ClusterRows.word(h, 1)));
        }
        return GameText.resolve(ClusterSectionTexts.MANAGING_FROM.with(ClusterRows.word(h, 1),
                BuiltInRegistries.ITEM.get(id).getDescription().getString()));
    }

    @Override
    public boolean scroll(final double delta) {
        final int step = delta > 0 ? -1 : 1;
        // The groups on the left and the servers on the right are two lists, each moved with the cursor over it.
        if (window.cursorX() < GROUPS_W) {
            groupScroll = Math.max(0, groupScroll + step);
        } else {
            scroll = Math.max(0, scroll + step);
        }
        return true;
    }

    /* The groups down the left, the one chosen marked, "New group..." and its hint under them. */
    private void groups(final ClusterKit kit, final int height) {
        final ClusterKit.Colours c = kit.c();
        kit.fill(0, STRIP_H, GROUPS_W, statusTop(height) - STRIP_H, c.side());
        kit.fill(GROUPS_W, STRIP_H, 1, statusTop(height) - STRIP_H, c.line());
        kit.text(ClusterSectionTexts.GROUPS, LEFT, TITLE_Y, c.dim());
        final List<Entry> entries = entries();
        final int fits = groupsShown(height);
        groupScroll = Math.max(0, Math.min(groupScroll, entries.size() - fits));
        final int shown = Math.min(fits, entries.size() - groupScroll);
        final String ai = GameText.resolve(ClusterManagerTexts.AI_TAB);
        for (int i = 0; i < shown; i++) {
            final Entry entry = entries.get(groupScroll + i);
            final int y = groupRow(i);
            if (entry.key().equals(picked)) {
                kit.chosen(GROUP_BAND_X, GROUP_BAND_RIGHT, y);
            }
            kit.row(GROUP_BAND_X, GROUP_BAND_RIGHT, y, () -> pick(entry));
            final String count = Integer.toString(entry.count());
            kit.textRight(count, GROUP_COUNT_RIGHT, y, c.dim());
            // The name has what the count, and a section's AI mark, leave it.
            int nameRight = GROUP_COUNT_RIGHT - kit.width(count) - len(6);
            if (entry.ai()) {
                kit.textRight(ai, nameRight, y, c.blue());
                nameRight -= kit.width(ai) + len(6);
            }
            kit.words(entry.label(), GROUP_NAME_X, y, nameRight - GROUP_NAME_X, c.ink());
        }
        final int button = newGroupButton(shown);
        kit.button(LEFT, button, GameText.resolve(ClusterSectionTexts.NEW_GROUP), false, true, this::openNewGroup);
        kit.paragraph(GameText.resolve(ClusterSectionTexts.GROUPS_HINT), LEFT, button + GROUP_HINT_DY,
                GROUPS_W - LEFT - len(6), GROUP_HINT_PITCH, c.dim());
    }

    /* The chosen group's servers, then "Add a server" and its form. */
    private void servers(final ClusterKit kit, final int width, final int height) {
        final ClusterKit.Colours c = kit.c();
        final int r = right(width);
        final String title = titleOf();
        kit.title(title, SERVERS_X, TITLE_Y);
        final int hintX = Math.max(SERVERS_HINT_X, SERVERS_X + kit.titleWidth(title) + len(12));
        kit.words(hintOf(), hintX, HINT_Y, r - hintX, c.dim());
        final int[] col = columns(SERVERS_COLUMNS, SERVERS_BAND_X, width);
        kit.header(SERVERS_BAND_X, r, SERVERS_HEADER, col, HEADERS);
        // Under the form, why a server was not added or, with nothing refused, what adding one takes.
        final String note = !refusal.isEmpty() ? refusal : GameText.resolve(ClusterSectionTexts.AGREES) + " "
                + GameText.resolve(ClusterSectionTexts.CALL_RIGHT);
        final int noteLines = kit.lines(note, r - SERVERS_X);
        final boolean noted = notesFit(height, noteLines);
        final int fits = serversRows(height, noted ? noteLines : 0);
        final List<String[]> rows = serversShown();
        scroll = Math.max(0, Math.min(scroll, rows.size() - fits));
        final int shown = Math.min(fits, rows.size() - scroll);
        kit.grip(r, row(SERVERS_ROW0, ROW_PITCH, 0) - 4, fits * ROW_PITCH, scroll, shown, rows.size(),
                to -> scroll = to);
        String[] chosen = null;
        for (int i = 0; i < shown; i++) {
            final String[] s = rows.get(scroll + i);
            final int y = row(SERVERS_ROW0, ROW_PITCH, i);
            final String fqdn = ClusterRows.word(s, S_NAME);
            if (fqdn.equals(chosenServer)) {
                kit.chosen(SERVERS_BAND_X, r, y);
                chosen = s;
            }
            kit.row(SERVERS_BAND_X, r, y, () -> chosenServer = fqdn);
            kit.words(ManagedServers.shortName(fqdn), col[0], y, col[1] - col[0] - len(6), c.ink());
            kit.words(ClusterRows.word(s, S_ADDRESS), col[1], y, col[2] - col[1] - len(6), c.ink());
            kit.words(ClusterRows.word(s, S_SYSTEM), col[2], y, col[3] - col[2] - len(6), c.ink());
            final boolean managed = ClusterRows.yes(s, S_MANAGED);
            final boolean federated = ClusterRows.yes(s, S_FEDERATED);
            kit.text(GameText.resolve(!managed ? ClusterSectionTexts.NO : federated ? ClusterSectionTexts.BY_CALL
                    : ClusterSectionTexts.YES), col[3], y, !managed ? c.dim() : federated ? c.blue() : c.green());
            final boolean updating = ClusterRows.yes(s, S_UPDATING);
            final boolean running = ClusterRows.yes(s, S_RUNNING);
            kit.text(GameText.resolve(updating ? ClusterSectionTexts.UPDATING : running ? ClusterSectionTexts.RUNNING
                    : ClusterSectionTexts.OFF), col[4], y, updating ? c.amber() : running ? c.green() : c.dim());
        }
        kit.hline(SERVERS_BAND_X, r, under(SERVERS_ROW0, ROW_PITCH, shown, 4), c.line());
        kit.title(GameText.resolve(ClusterSectionTexts.ADD_SERVER), SERVERS_X,
                under(SERVERS_ROW0, ROW_PITCH, shown, 16));
        final TextKey[] labels = {ClusterSectionTexts.NAME_OR_ADDRESS, ClusterSectionTexts.PASSWORD,
            ClusterSectionTexts.GROUP};
        final TextField[] fields = {server, password, group};
        for (int i = 0; i < fields.length; i++) {
            final int y = formField(shown, i);
            kit.words(GameText.resolve(labels[i]), SERVERS_X, y + len(4), FORM_FIELD_X - SERVERS_X - len(6), c.dim());
            kit.field(fields[i], FORM_FIELD_X, y, r - FORM_FIELD_X);
        }
        final int by = bottomButtons(height);
        // By what is typed so far: the field keeps it only once the keyboard leaves it, as the press itself makes it.
        int left = kit.buttonTo(r, by, GameText.resolve(ClusterSectionTexts.ADD), true, !server.edit().isBlank(),
                this::add);
        if (chosen != null && ClusterRows.yes(chosen, S_MANAGED)) {
            final String[] out = chosen;
            left = kit.buttonTo(left, by, GameText.resolve(ClusterSectionTexts.TAKE_OUT), false, true,
                    () -> window.ask(ClusterAnswers.REMOVE, ClusterRows.word(out, S_GROUP) + "|"
                            + ClusterRows.word(out, S_NAME)));
        }
        final int ink = refusal.isEmpty() ? c.dim() : c.red();
        if (noted) {
            kit.paragraph(note, SERVERS_X, notesY(shown), r - SERVERS_X, NOTE_PITCH, ink);
        } else {
            // With no room of its own it stands beside the buttons, whole under the cursor.
            kit.words(note, SERVERS_X, by + (BUTTON_H - 7) / 2, left - SERVERS_X, ink);
        }
    }

    private void add() {
        if (server.value().isBlank()) {
            return;
        }
        final String named = group.value().trim();
        final String into = named.equalsIgnoreCase(GameText.resolve(ClusterSectionTexts.STANDALONE_TITLE))
                ? "" : named;
        window.ask(ClusterAnswers.ADD, String.join("|", into, server.value().trim(), password.value()));
    }

    private void openNewGroup() {
        groupName.set("");
        window.open(new ClusterDialog(GameText.resolve(ClusterSectionTexts.NEW_GROUP_TITLE), window::closeDialog)
                .field(GameText.resolve(ClusterSectionTexts.NAME), groupName)
                .ok(GameText.resolve(ClusterSectionTexts.OK), () -> {
                    final String name = groupName.value().trim();
                    if (!name.isEmpty()) {
                        making = name;
                        window.ask(ClusterAnswers.NEW_GROUP, name);
                    }
                }));
    }

    /* A group chosen on the left: a cluster shows its views; a group of servers its servers and the form. */
    private void pick(final Entry entry) {
        picked = entry.key();
        scroll = 0;
        chosenServer = "";
        refusal = "";
        views.show(entry.cluster());
        if (entry.cluster() == null) {
            group.set(entry.key().startsWith(GROUP) ? entry.key().substring(GROUP.length()) : "");
            group.setPlaceholder(GameText.resolve(ClusterSectionTexts.STANDALONE_TITLE));
        }
    }

    /*
     * Every entry of the left list: all machines; the supercomputers and the datacenter sections, one with AI Racks
     * marked, since its AI cluster is the section itself and not another; the standalone servers; then the groups the
     * player made.
     */
    private List<Entry> entries() {
        final List<Entry> out = new ArrayList<>();
        out.add(new Entry(ALL, GameText.resolve(ClusterSectionTexts.ALL_MACHINES), ClusterRows.of(reply, "S").size(),
                null, false));
        final List<WireCluster> clusters = views.clusters();
        final Set<Integer> ai = new HashSet<>();
        for (final WireCluster cluster : clusters) {
            if (cluster.kind() == ClusterManagerStatePayload.KIND_AI) {
                ai.add(cluster.index());
            }
        }
        for (final WireCluster cluster : clusters) {
            if (cluster.kind() != ClusterManagerStatePayload.KIND_AI) {
                out.add(new Entry(CLUSTER + cluster.kind() + ":" + cluster.index(), cluster.name(), cluster.nodes(),
                        cluster, cluster.kind() == ClusterManagerStatePayload.KIND_DATACENTER
                                && ai.contains(cluster.index())));
            }
        }
        final List<String[]> groups = ClusterRows.of(reply, "G");
        for (final String[] g : groups) {
            if (ClusterRows.word(g, 1).isEmpty()) {
                out.add(new Entry(GROUP, GameText.resolve(ClusterSectionTexts.STANDALONE), ClusterRows.number(g, 2),
                        null, false));
            }
        }
        for (final String[] g : groups) {
            final String name = ClusterRows.word(g, 1);
            if (!name.isEmpty()) {
                out.add(new Entry(GROUP + name, name, ClusterRows.number(g, 2), null, false));
            }
        }
        return out;
    }

    /* The servers the chosen group lists: every one for all machines. */
    private List<String[]> serversShown() {
        final List<String[]> all = ClusterRows.of(reply, "S");
        if (picked.equals(ALL)) {
            return all;
        }
        final String name = picked.startsWith(GROUP) ? picked.substring(GROUP.length()) : null;
        final List<String[]> out = new ArrayList<>();
        for (final String[] s : all) {
            if (ClusterRows.yes(s, S_MANAGED) && ClusterRows.word(s, S_GROUP).equals(name)) {
                out.add(s);
            }
        }
        return out;
    }

    private String titleOf() {
        if (picked.equals(ALL)) {
            return GameText.resolve(ClusterSectionTexts.ALL_MACHINES);
        }
        return picked.equals(GROUP) ? GameText.resolve(ClusterSectionTexts.STANDALONE_TITLE)
                : picked.substring(GROUP.length());
    }

    private String hintOf() {
        return GameText.resolve(picked.equals(ALL) ? ClusterSectionTexts.ALL_HINT : picked.equals(GROUP)
                ? ClusterSectionTexts.STANDALONE_HINT : ClusterSectionTexts.GROUP_HINT);
    }

    /*
     * An entry of the left list: its key, its words, how many machines, the cluster it is, if one, and whether that
     * is an AI cluster.
     */
    private record Entry(String key, String label, int count, @Nullable WireCluster cluster, boolean ai) {
    }
}
