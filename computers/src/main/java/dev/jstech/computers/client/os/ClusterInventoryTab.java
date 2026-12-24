/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.ADD_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.FORM_FIELD_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_BAND_RIGHT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_BAND_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUPS_SHOWN;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUPS_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_BUTTON_W;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_COUNT_RIGHT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_NAME_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.HINT_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.LEFT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.ROW_PITCH;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_BAND_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_COLUMNS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_HEADER;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_HINT_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_ROW0;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_ROWS;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.SERVERS_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.STRIP_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.bottomButtons;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.formField;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.groupRow;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.len;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.newGroupButton;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.right;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.row;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.statusTop;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.under;

import dev.jstech.computers.operation.payload.ClusterManagerStatePayload;
import dev.jstech.computers.operation.payload.ClusterManagerStatePayload.WireCluster;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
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
 * The Inventory tab: on the left every group of machines, the supercomputers, the datacenter sections and the AI
 * clusters among the groups of servers the player makes; on the right a chosen group's servers and the form that adds
 * one, or a chosen cluster's own views.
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
    private boolean refused;
    /* The group asked for and not yet made; empty when none is. */
    private String making = "";

    private static final String ALL = "all";
    private static final String CLUSTER = "c:";
    private static final String GROUP = "g:";
    private static final List<TextKey> HEADERS = List.of(ClusterSectionTexts.MACHINE, ClusterSectionTexts.ADDRESS,
            ClusterSectionTexts.SYSTEM, ClusterSectionTexts.MANAGED, ClusterSectionTexts.STATE);
    private static final int GROUP_HINT_W = len(130);
    private static final int GROUP_HINT_PITCH = len(16);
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
        // A form being filled in again is another try, which nobody has refused yet.
        for (final TextField field : List.of(server, password, group)) {
            field.setOnEdit(() -> refused = false);
        }
    }

    @Override
    public TextKey name() {
        return ClusterSectionTexts.INVENTORY;
    }

    @Override
    public void opened() {
        refused = false;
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
            refused = !answer.ok();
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
        scroll = Math.max(0, scroll + (delta > 0 ? -1 : 1));
        return true;
    }

    /* The groups down the left, the one chosen marked, "New group..." and its hint under them. */
    private void groups(final ClusterKit kit, final int height) {
        final ClusterKit.Colours c = kit.c();
        kit.fill(0, STRIP_H, GROUPS_W, statusTop(height) - STRIP_H, c.side());
        kit.fill(GROUPS_W, STRIP_H, 1, statusTop(height) - STRIP_H, c.line());
        kit.text(ClusterSectionTexts.GROUPS, LEFT, TITLE_Y, c.dim());
        final List<Entry> entries = entries();
        groupScroll = Math.max(0, Math.min(groupScroll, entries.size() - GROUPS_SHOWN));
        final int shown = Math.min(GROUPS_SHOWN, entries.size() - groupScroll);
        for (int i = 0; i < shown; i++) {
            final Entry entry = entries.get(groupScroll + i);
            final int y = groupRow(i);
            if (entry.key().equals(picked)) {
                kit.chosen(GROUP_BAND_X, GROUP_BAND_RIGHT, y);
            }
            kit.row(GROUP_BAND_X, GROUP_BAND_RIGHT, y, () -> pick(entry));
            kit.text(kit.clip(entry.label(), GROUP_COUNT_RIGHT - GROUP_NAME_X - len(30)), GROUP_NAME_X, y, c.ink());
            kit.textRight(Integer.toString(entry.count()), GROUP_COUNT_RIGHT, y, c.dim());
        }
        final int button = newGroupButton(shown);
        kit.button(LEFT, button, GROUP_BUTTON_W, GameText.resolve(ClusterSectionTexts.NEW_GROUP), false, true,
                this::openNewGroup);
        kit.paragraph(GameText.resolve(ClusterSectionTexts.GROUPS_HINT), LEFT, button + len(32), GROUP_HINT_W,
                GROUP_HINT_PITCH, c.dim());
    }

    /* The chosen group's servers, then "Add a server" and its form. */
    private void servers(final ClusterKit kit, final int width, final int height) {
        final ClusterKit.Colours c = kit.c();
        final int r = right(width);
        final String title = titleOf();
        kit.title(title, SERVERS_X, TITLE_Y);
        kit.text(hintOf(), Math.max(SERVERS_HINT_X, SERVERS_X + kit.titleWidth(title) + len(12)), HINT_Y, c.dim());
        kit.header(SERVERS_BAND_X, r, SERVERS_HEADER, SERVERS_COLUMNS, HEADERS);
        final List<String[]> rows = serversShown();
        scroll = Math.max(0, Math.min(scroll, rows.size() - SERVERS_ROWS));
        final int shown = Math.min(SERVERS_ROWS, rows.size() - scroll);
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
            final int[] col = SERVERS_COLUMNS;
            kit.text(kit.clip(shortName(fqdn), col[1] - col[0] - len(6)), col[0], y, c.ink());
            kit.text(ClusterRows.word(s, S_ADDRESS), col[1], y, c.ink());
            kit.text(kit.clip(ClusterRows.word(s, S_SYSTEM), col[3] - col[2] - len(6)), col[2], y, c.ink());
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
            kit.text(labels[i], SERVERS_X, y + len(4), c.dim());
            kit.field(fields[i], FORM_FIELD_X, y, r - FORM_FIELD_X);
        }
        kit.text(ClusterSectionTexts.AGREES, SERVERS_X, under(SERVERS_ROW0, ROW_PITCH, shown, 134), c.dim());
        kit.text(ClusterSectionTexts.CALL_RIGHT, SERVERS_X, under(SERVERS_ROW0, ROW_PITCH, shown, 152), c.dim());
        final int by = bottomButtons(height);
        kit.button(r - ADD_W, by, ADD_W, GameText.resolve(ClusterSectionTexts.ADD), true,
                !server.value().isBlank(), this::add);
        if (chosen != null && ClusterRows.yes(chosen, S_MANAGED)) {
            final String[] out = chosen;
            kit.button(r - 2 * ADD_W - len(8), by, ADD_W, GameText.resolve(ClusterSectionTexts.TAKE_OUT), false,
                    true, () -> window.ask(ClusterAnswers.REMOVE, ClusterRows.word(out, S_GROUP) + "|"
                            + ClusterRows.word(out, S_NAME)));
        }
        if (refused) {
            kit.text(kit.clip(GameText.resolve(ClusterSectionTexts.REFUSED), r - SERVERS_X - ADD_W - len(16)),
                    SERVERS_X, by + len(5), c.red());
        }
    }

    private void add() {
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
        refused = false;
        views.show(entry.cluster());
        if (entry.cluster() == null) {
            group.set(entry.key().startsWith(GROUP) ? entry.key().substring(GROUP.length()) : "");
            group.setPlaceholder(GameText.resolve(ClusterSectionTexts.STANDALONE_TITLE));
        }
    }

    /*
     * Every entry of the left list: all machines; the supercomputers and the datacenter sections; the standalone
     * servers; the AI clusters; then the groups the player made.
     */
    private List<Entry> entries() {
        final List<Entry> out = new ArrayList<>();
        out.add(new Entry(ALL, GameText.resolve(ClusterSectionTexts.ALL_MACHINES), ClusterRows.of(reply, "S").size(),
                null));
        final List<WireCluster> clusters = views.clusters();
        for (final WireCluster cluster : clusters) {
            if (cluster.kind() != ClusterManagerStatePayload.KIND_AI) {
                out.add(clusterEntry(cluster));
            }
        }
        final List<String[]> groups = ClusterRows.of(reply, "G");
        for (final String[] g : groups) {
            if (ClusterRows.word(g, 1).isEmpty()) {
                out.add(new Entry(GROUP, GameText.resolve(ClusterSectionTexts.STANDALONE), ClusterRows.number(g, 2),
                        null));
            }
        }
        for (final WireCluster cluster : clusters) {
            if (cluster.kind() == ClusterManagerStatePayload.KIND_AI) {
                out.add(clusterEntry(cluster));
            }
        }
        for (final String[] g : groups) {
            final String name = ClusterRows.word(g, 1);
            if (!name.isEmpty()) {
                out.add(new Entry(GROUP + name, name, ClusterRows.number(g, 2), null));
            }
        }
        return out;
    }

    private static Entry clusterEntry(final WireCluster cluster) {
        return new Entry(CLUSTER + cluster.kind() + ":" + cluster.index(), cluster.name(), cluster.nodes(), cluster);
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

    /* A server's own name, its network's domain left off. */
    private static String shortName(final String fqdn) {
        final int dot = fqdn.indexOf('.');
        return dot > 0 ? fqdn.substring(0, dot) : fqdn;
    }

    /* An entry of the left list: its key, its words, how many machines, and the cluster it is, if one. */
    private record Entry(String key, String label, int count, @Nullable WireCluster cluster) {
    }
}
