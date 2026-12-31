/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.FramesFirewallLayout;
import dev.jstech.computers.gui.layout.MmcLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.operation.payload.desktop.FirewallPayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Frames Firewall with Advanced Security (computers/docs/design/internet.md): the computer's firewall as Frames shows
 * it. A tree on the left picks the inbound rules, the outbound rules or the firewall's state; the table lists the rules
 * with their profile, whether each is on, what it does and its port; the Actions pane on the right makes a rule,
 * filters the table by profile or state, and turns the rule picked off or on, deletes it or opens its properties. It
 * sets the same firewall netsh does.
 */
public final class FramesFirewallApp implements IMenuedApp {

    private final IHostAddress host;
    private final Panel root = new Panel();
    private final ListView<FirewallPayload.Rule> table;
    private final Popup dialog;
    private final TextField nameField;
    private final TextField portField;
    private final Button protocolButton;
    private final Button actionButton;
    private final Button profileButton;
    private final Checkbox enabledBox;
    private final Button okButton;
    private final List<Label> labels = new ArrayList<>();
    private final ProgramMenus menus = MmcPanes.menus(this, "frames_firewall", this::links, this::follow,
            this::request);
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private FirewallPayload data;
    private int page = PAGE_INBOUND;
    private int selected = -1;
    /* The profile the table is filtered to, or null for every rule; the same for the rules' state. */
    @Nullable
    private Firewall.Profile profileFilter;
    @Nullable
    private Boolean stateFilter;
    /* The rule the dialog changes, or -1 while it makes a new one. */
    private int editing = -1;
    private int dialogProtocol;
    private boolean dialogAllows = true;
    private int dialogProfile;
    private boolean dialogEnabled = true;
    private final RowClicks clicks = new RowClicks();
    private final Every refresh = new Every(REFRESH_MS);
    /* The rules the table shows, filtered again only when the rules, the page or a filter change. */
    private List<FirewallPayload.Rule> shown = List.of();
    /* The Actions pane's links as last drawn, which a click falls on. */
    private List<String> drawnLinks = List.of();
    private final AppIcons icons = new AppIcons("frames_firewall");
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    /* Where the rule dialog's parts stand, from its pure layout. */
    private static final GuiLayout DIALOG_PLACES = FramesFirewallLayout.dialog();
    private static final int PAGE_INBOUND = 0;
    private static final int PAGE_OUTBOUND = 1;
    private static final int PAGE_MONITORING = 2;
    /* How often the rules are asked for again while the window is open, for changes netsh makes meanwhile. */
    private static final long REFRESH_MS = 2000L;
    private static final List<TextKey> PAGES = List.of(FramesFirewallTexts.INBOUND, FramesFirewallTexts.OUTBOUND,
            FramesFirewallTexts.MONITORING);
    /** The protocols the dialog turns through: both, then each. */
    private static final List<String> PROTOCOLS = List.of("", "tcp", "udp");
    /** The dialog's labels, one to a row, in its rows' order. */
    private static final List<TextKey> DIALOG_LABELS = List.of(FramesFirewallTexts.RULE_NAME,
            FramesFirewallTexts.RULE_PORT, FramesFirewallTexts.RULE_PROTOCOL, FramesFirewallTexts.RULE_ACTION,
            FramesFirewallTexts.RULE_PROFILE);
    private static final List<Firewall.Profile> PROFILES = List.of(Firewall.Profile.ALL, Firewall.Profile.PRIVATE,
            Firewall.Profile.PUBLIC);
    /** What Frames calls each profile. */
    private static final Map<Firewall.Profile, TextKey> PROFILE_WORDS = Map.of(Firewall.Profile.ALL,
            FramesFirewallTexts.ALL, Firewall.Profile.PRIVATE, FramesFirewallTexts.PRIVATE, Firewall.Profile.PUBLIC,
            FramesFirewallTexts.PUBLIC);

    /* Every Firewall window open, each answered for its own computer: a second window never starves the first. */
    private static final Set<FramesFirewallApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    public FramesFirewallApp(final IHostAddress host) {
        this.host = host;
        table = root.add(new ListView<FirewallPayload.Rule>(this::shownRules, MmcLayout.ROW_H,
                this::renderRow).setOnClick((index, button, mx, my) -> pickRow(index)));
        dialog = new Popup(this::dialogTitle, FramesFirewallLayout.DIALOG_W, FramesFirewallLayout.DIALOG_H);
        for (final TextKey label : DIALOG_LABELS) {
            labels.add(dialog.add(new Label(() -> GameText.resolve(label))));
        }
        nameField = dialog.add(new TextField(Firewall.MOST_NAME));
        portField = dialog.add(new TextField(5).setPlaceholder(GameText.resolve(FramesFirewallTexts.ANY_PORT)));
        protocolButton = dialog.add(new Button(() -> protocolWord(PROTOCOLS.get(dialogProtocol)),
                () -> dialogProtocol = (dialogProtocol + 1) % PROTOCOLS.size()));
        actionButton = dialog.add(new Button(() -> GameText.resolve(dialogAllows ? FramesFirewallTexts.ALLOW
                : FramesFirewallTexts.BLOCK), () -> dialogAllows = !dialogAllows));
        profileButton = dialog.add(new Button(() -> GameText.resolve(profileWord(PROFILES.get(dialogProfile))),
                () -> dialogProfile = (dialogProfile + 1) % PROFILES.size()));
        enabledBox = dialog.add(new Checkbox(() -> GameText.resolve(FramesFirewallTexts.ENABLED),
                () -> dialogEnabled, () -> dialogEnabled = !dialogEnabled));
        okButton = dialog.add(new Button(GameText.resolve(FramesFirewallTexts.OK), this::finishDialog)
                .setPrimary(true));
        final Button cancel = dialog.add(new Button(GameText.resolve(FramesFirewallTexts.CANCEL), dialog::close));
        dialog.setLayouter(p -> layoutDialog(p, okButton, cancel));
        OPEN.add(this);
        request();
    }

    /** Takes the firewall the server sent, into every window open on that computer. */
    public static void accept(final FirewallPayload payload) {
        for (final FramesFirewallApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.data = payload;
                app.refilter();
                if (app.selected >= app.shown.size()) {
                    app.selected = -1;
                }
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(FramesFirewallTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return FramesFirewallLayout.DEFAULT_W;
    }

    @Override
    public int defaultHeight() {
        return FramesFirewallLayout.DEFAULT_H;
    }

    @Override
    public int minWidth() {
        return FramesFirewallLayout.MIN_W;
    }

    @Override
    public int minHeight() {
        return FramesFirewallLayout.MIN_H;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        if (!OffscreenDesktop.drawingFace() && !dialog.isOpen() && refresh.due()) {
            request();
        }
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        g.fill(x, y, x + width, y + height, skin.fieldBg());
        MmcPanes.rule(g, skin, x, y, width);
        renderTree(g, font, x, y, height);
        final int tableX = x + FramesFirewallLayout.tableX();
        final int tableW = FramesFirewallLayout.tableW(width);
        final boolean rulesPage = page != PAGE_MONITORING;
        if (rulesPage) {
            renderHeadings(g, font, tableX, y + MmcLayout.BODY_Y, tableW);
            if (shown.isEmpty()) {
                Draw.text(g, font, Texts.clip(font, GameText.resolve(FramesFirewallTexts.NO_RULES), tableW - 8),
                        tableX + MmcLayout.PAD, y + FramesFirewallLayout.rowsY() + 2, skin.dim());
            }
        } else {
            renderMonitoring(g, font, tableX, y + MmcLayout.BODY_Y, tableW);
        }
        table.setVisible(rulesPage);
        table.setBounds(tableX, y + FramesFirewallLayout.rowsY(), tableW,
                height - FramesFirewallLayout.rowsY() - MmcLayout.PAD);
        renderActions(g, font, x + FramesFirewallLayout.actionsX(width), y);
        root.render(g, ctx);
        menus.render(g, ctx, x, y, width, height);
    }

    @Override
    public boolean modalActive() {
        return dialog.isOpen();
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mouseX, final int mouseY) {
        dialog.renderIn(g, new UiContext(skin, font, mouseX, mouseY, 0f), x, y, width, height);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (dialog.isOpen()) {
            dialog.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (menus.clicked(mouseX, mouseY, button)) {
            return;
        }
        final int localX = (int) Math.floor(mouseX) - lastX;
        final int localY = (int) Math.floor(mouseY) - lastY;
        if (button == 0 && localX < FramesFirewallLayout.TREE_W && localY >= MmcLayout.BODY_Y) {
            clickTree(localY);
            return;
        }
        if (button == 0 && localX >= FramesFirewallLayout.actionsX(lastW)) {
            final int link = MmcPanes.lineAt(localY, drawnLinks.size(), FramesFirewallLayout.PAGE_LINKS);
            if (link >= 0) {
                follow(link);
            }
            return;
        }
        root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(final char c) {
        return dialog.isOpen() && dialog.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return dialog.isOpen() ? dialog.keyPressed(key, scanCode, modifiers)
                : menus.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public ProgramMenus menus() {
        return menus;
    }

    @Override
    public boolean takesTyping() {
        return dialog.isOpen();
    }

    /** The page and its filters, the rule picked, and the rule being written. */
    @Override
    public void shares(final SharedFields fields) {
        fields.number("page", () -> this.page, told -> this.page = told)
                .number("selected", () -> this.selected, told -> this.selected = told)
                .one("profile", () -> this.profileFilter, told -> this.profileFilter = told,
                        Firewall.Profile.values())
                .text("state", () -> this.stateFilter == null ? "" : this.stateFilter.toString(),
                        told -> this.stateFilter = told.isEmpty() ? null : Boolean.valueOf(told))
                .number("editing", () -> this.editing, told -> this.editing = told)
                .number("protocol", () -> this.dialogProtocol,
                        told -> this.dialogProtocol = Math.floorMod(told, PROTOCOLS.size()))
                .on("allows", () -> this.dialogAllows, told -> this.dialogAllows = told)
                .number("for", () -> this.dialogProfile,
                        told -> this.dialogProfile = Math.floorMod(told, PROFILES.size()))
                .on("enabled", () -> this.dialogEnabled, told -> this.dialogEnabled = told)
                .dialog("rule", this.dialog)
                .panel("parts", this.root);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    // what the client tests read and click

    /** The names of the rules the table shows, as it is filtered now. */
    public List<String> rowNames() {
        final List<String> out = new ArrayList<>();
        for (final FirewallPayload.Rule rule : shown) {
            out.add(rule.name());
        }
        return out;
    }

    /** Whether the server has answered yet. */
    public boolean ready() {
        return data != null;
    }

    /** The desktop point on the tree's page {@code index}: 0 inbound, 1 outbound, 2 monitoring. */
    public int[] pagePoint(final int index) {
        return new int[] {lastX + FramesFirewallLayout.TREE_W / 2,
                lastY + FramesFirewallLayout.treeRowY(index + 1) + MmcLayout.ROW_H / 2};
    }

    /** The desktop point on the Actions pane's link {@code link}, counting the page's name as 0. */
    public int[] linkPoint(final int link) {
        return new int[] {lastX + FramesFirewallLayout.actionsX(lastW) + FramesFirewallLayout.ACTIONS_W / 2,
                lastY + FramesFirewallLayout.linkY(link) + MmcLayout.LINK_H / 2};
    }

    /** The desktop point on the table's row {@code index}. */
    public int[] rowPoint(final int index) {
        return table.rowCenter(index);
    }

    /** Whether the dialog that makes or changes a rule is open. */
    public boolean dialogOpen() {
        return dialog.isOpen();
    }

    /** The centre of one of the dialog's parts: name, port, protocol, action, profile, enabled. */
    @Nullable
    public int[] dialogPoint(final String part) {
        final UiComponent found = switch (part) {
            case "name" -> nameField;
            case "port" -> portField;
            case "protocol" -> protocolButton;
            case "action" -> actionButton;
            case "profile" -> profileButton;
            case "enabled" -> enabledBox;
            default -> null;
        };
        return found == null ? null : found.center();
    }

    /** The centre of the dialog's OK button. */
    public int[] dialogOkPoint() {
        return okButton.center();
    }

    // drawing

    private void renderTree(final GuiGraphics g, final Font font, final int x, final int y, final int height) {
        final List<String> rows = new ArrayList<>();
        rows.add(GameText.resolve(FramesFirewallTexts.LOCAL));
        for (final TextKey one : PAGES) {
            rows.add(GameText.resolve(one));
        }
        final String look = skin.iconSet();
        MmcPanes.tree(g, font, skin, x, y, height, FramesFirewallLayout.TREE_W, rows, Arrays.asList(null,
                icons.get("inbound", look), icons.get("outbound", look), icons.get("monitoring", look)), page + 1);
    }

    private void renderHeadings(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        g.fill(x, y, x + w, y + MmcLayout.HEADER_H, skin.panelBg());
        final TextKey[] headings = {FramesFirewallTexts.NAME, FramesFirewallTexts.PROFILE, FramesFirewallTexts.ON,
            FramesFirewallTexts.ACTION_COLUMN, FramesFirewallTexts.PORT};
        for (int c = 0; c < headings.length; c++) {
            cell(g, font, x, w, c, y + 2, GameText.resolve(headings[c]), skin.dim());
        }
    }

    private void renderRow(final GuiGraphics g, final UiContext ctx, final FirewallPayload.Rule rule,
                           final int index, final int x, final int y, final int w, final int h,
                           final boolean hovered, final boolean selectedRow) {
        final Font font = ctx.font();
        if (index == selected) {
            g.fill(x, y, x + w, y + h, skin.listSelect());
        } else if (hovered) {
            g.fill(x, y, x + w, y + h, skin.listHover());
        }
        // The table's own x is where the ListView starts; its cells line up with the headings drawn above it. The
        // rule's state goes before its name, as the console marks one that allows, one that blocks and one turned off.
        final int next = FramesFirewallLayout.columns() > 1 ? FramesFirewallLayout.columnX(w, 1) : w;
        final String state = !rule.on() ? "rule_off" : rule.allows() ? "rule_allow" : "rule_block";
        MmcPanes.cell(g, font, x, FramesFirewallLayout.columnX(w, 0), next, y + 1, icons.get(state, skin.iconSet()),
                rule.name(), skin.text());
        cell(g, font, x, w, 1, y + 1, GameText.resolve(profileWord(Firewall.Profile.byId(rule.profile())
                .orElse(Firewall.Profile.ALL))), skin.text());
        cell(g, font, x, w, 2, y + 1, GameText.resolve(rule.on() ? FramesFirewallTexts.YES : FramesFirewallTexts.NO),
                rule.on() ? skin.text() : skin.dim());
        cell(g, font, x, w, 3, y + 1, GameText.resolve(rule.allows() ? FramesFirewallTexts.ALLOW
                : FramesFirewallTexts.BLOCK), rule.allows() ? skin.text() : MmcPanes.PALETTE.get().block());
        cell(g, font, x, w, 4, y + 1, rule.port() == 0 ? GameText.resolve(FramesFirewallTexts.ANY)
                : String.valueOf(rule.port()), skin.text());
    }

    private void renderMonitoring(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        g.fill(x, y, x + w, y + MmcLayout.HEADER_H, skin.panelBg());
        Draw.text(g, font, GameText.resolve(FramesFirewallTexts.MONITORING), x + MmcLayout.PAD, y + 2,
                skin.text());
        if (data == null) {
            return;
        }
        int inbound = 0;
        int outbound = 0;
        for (final FirewallPayload.Rule rule : data.rules()) {
            if (rule.on() && rule.inbound()) {
                inbound++;
            } else if (rule.on()) {
                outbound++;
            }
        }
        final List<String> lines = List.of(
                GameText.resolve(FramesFirewallTexts.STATE.with(data.on() ? FramesFirewallTexts.STATE_ON.text()
                        : FramesFirewallTexts.STATE_OFF.text())),
                GameText.resolve(FramesFirewallTexts.IN_POLICY.with(data.blocksIn() ? FramesFirewallTexts.BLOCKED
                        .text() : FramesFirewallTexts.ALLOWED.text())),
                GameText.resolve(FramesFirewallTexts.OUT_POLICY.with(data.blocksOut() ? FramesFirewallTexts.BLOCKED
                        .text() : FramesFirewallTexts.ALLOWED.text())),
                GameText.resolve(FramesFirewallTexts.ACTIVE.with(inbound, outbound)));
        int ly = y + MmcLayout.HEADER_H + MmcLayout.PAD;
        final int wrapW = w - 2 * MmcLayout.PAD;
        for (final String line : lines) {
            // A long sentence goes on under itself, as the console's overview wraps it.
            for (final FormattedText part : font.getSplitter().splitLines(line, wrapW, Style.EMPTY)) {
                Draw.text(g, font, part.getString(), x + MmcLayout.PAD, ly, skin.text());
                ly += MmcLayout.ROW_H;
            }
            ly += 2;
        }
    }

    private void renderActions(final GuiGraphics g, final Font font, final int x, final int y) {
        drawnLinks = links();
        final FirewallPayload.Rule picked = pickedRule();
        MmcPanes.actions(g, font, skin, x, y, lastH, FramesFirewallLayout.ACTIONS_W, drawnLinks,
                FramesFirewallLayout.PAGE_LINKS, picked == null ? "" : picked.name());
    }

    /* What the Actions pane lists: the page's name and its links, then the picked rule's when one is picked. */
    private List<String> links() {
        final List<String> out = new ArrayList<>();
        out.add(GameText.resolve(PAGES.get(page)));
        if (page == PAGE_MONITORING) {
            final boolean on = data == null || data.on();
            out.add(GameText.resolve(on ? FramesFirewallTexts.TURN_OFF : FramesFirewallTexts.TURN_ON));
            final boolean blocks = data != null && data.blocksIn();
            out.add(GameText.resolve(blocks ? FramesFirewallTexts.ALLOW_INBOUND : FramesFirewallTexts.BLOCK_INBOUND));
            out.add(GameText.resolve(FramesFirewallTexts.REFRESH));
            out.add(GameText.resolve(FramesFirewallTexts.HELP_LINK));
            return out;
        }
        out.add(GameText.resolve(FramesFirewallTexts.NEW_RULE));
        out.add(profileFilter == null ? GameText.resolve(FramesFirewallTexts.FILTER_PROFILE)
                : GameText.resolve(FramesFirewallTexts.FILTER_PROFILE_ON.with(profileWord(profileFilter))));
        out.add(stateFilter == null ? GameText.resolve(FramesFirewallTexts.FILTER_STATE)
                : GameText.resolve(FramesFirewallTexts.FILTER_STATE_ON.with(stateFilter
                ? FramesFirewallTexts.ENABLED_ONLY : FramesFirewallTexts.DISABLED_ONLY)));
        out.add(GameText.resolve(FramesFirewallTexts.REFRESH));
        out.add(GameText.resolve(FramesFirewallTexts.HELP_LINK));
        final FirewallPayload.Rule picked = pickedRule();
        if (picked != null) {
            out.add(GameText.resolve(picked.on() ? FramesFirewallTexts.DISABLE : FramesFirewallTexts.ENABLE));
            out.add(GameText.resolve(FramesFirewallTexts.DELETE));
            out.add(GameText.resolve(FramesFirewallTexts.PROPERTIES));
        }
        return out;
    }

    private void cell(final GuiGraphics g, final Font font, final int x, final int w, final int column, final int y,
                      final String text, final int colour) {
        final int next = column + 1 < FramesFirewallLayout.columns()
                ? FramesFirewallLayout.columnX(w, column + 1) : w - MmcLayout.PAD + 3;
        MmcPanes.cell(g, font, x, FramesFirewallLayout.columnX(w, column), next, y, text, colour);
    }

    // what is done

    private void request() {
        PacketDistributor.sendToServer(new FirewallPayload.Request(host));
    }

    private void act(final String verb, final String... args) {
        PacketDistributor.sendToServer(new FirewallPayload.Act(host, verb, List.of(args)));
    }

    private List<FirewallPayload.Rule> shownRules() {
        return shown;
    }

    /* Filters the rules of the page shown again, as the Actions pane says; after the rules, the page or a filter. */
    private void refilter() {
        if (data == null || page == PAGE_MONITORING) {
            shown = List.of();
            return;
        }
        final List<FirewallPayload.Rule> out = new ArrayList<>();
        for (final FirewallPayload.Rule rule : data.rules()) {
            if (rule.inbound() == (page == PAGE_INBOUND) && passesFilters(rule)) {
                out.add(rule);
            }
        }
        shown = List.copyOf(out);
    }

    /* Turns to the tree's page under {@code localY}, if one is. */
    private void clickTree(final int localY) {
        final int row = (localY - FramesFirewallLayout.treeRowY(1)) / MmcLayout.ROW_H;
        if (localY >= FramesFirewallLayout.treeRowY(1) && row < PAGES.size()) {
            page = row;
            selected = -1;
            refilter();
        }
    }

    private boolean passesFilters(final FirewallPayload.Rule rule) {
        final Firewall.Profile profile = Firewall.Profile.byId(rule.profile()).orElse(Firewall.Profile.ALL);
        final boolean profileOk = profileFilter == null || profile == Firewall.Profile.ALL || profile == profileFilter;
        return profileOk && (stateFilter == null || rule.on() == stateFilter);
    }

    /* The rule picked in the table, null when none is, or the one picked went with a refresh. */
    @Nullable
    private FirewallPayload.Rule pickedRule() {
        return selected >= 0 && selected < shown.size() ? shown.get(selected) : null;
    }

    /* The rule's place among all the firewall's rules, which the server knows it by. */
    private int indexOf(final FirewallPayload.Rule rule) {
        return data == null ? -1 : data.rules().indexOf(rule);
    }

    private void pickRow(final int index) {
        if (index < 0 || index >= shown.size()) {
            return;
        }
        selected = index;
        if (clicks.twice(index)) {
            openDialog(indexOf(shown.get(index)));
        }
    }

    /* Follows the Actions pane's link {@code link}: the page's own first, then the picked rule's. */
    private void follow(final int link) {
        if (page == PAGE_MONITORING) {
            switch (link) {
                case 1 -> act("state", data != null && data.on() ? "off" : "on");
                case 2 -> act("policy", "in", data != null && data.blocksIn() ? "allow" : "block");
                case 3 -> request();
                case 4 -> ActiveDesktop.openProgramById("help_viewer");
                default -> {
                }
            }
            return;
        }
        switch (link) {
            case 1 -> openDialog(-1);
            case 2 -> {
                profileFilter = profileFilter == null ? Firewall.Profile.PRIVATE
                        : profileFilter == Firewall.Profile.PRIVATE ? Firewall.Profile.PUBLIC : null;
                selected = -1;
                refilter();
            }
            case 3 -> {
                stateFilter = stateFilter == null ? Boolean.TRUE : stateFilter ? Boolean.FALSE : null;
                selected = -1;
                refilter();
            }
            case 4 -> request();
            case 5 -> ActiveDesktop.openProgramById("help_viewer");
            default -> ruleLink(link - FramesFirewallLayout.PAGE_LINKS);
        }
    }

    private void ruleLink(final int which) {
        final FirewallPayload.Rule rule = pickedRule();
        if (rule == null) {
            return;
        }
        final int index = indexOf(rule);
        switch (which) {
            case 0 -> act("turn", String.valueOf(index), rule.on() ? "off" : "on");
            case 1 -> {
                act("remove", String.valueOf(index));
                selected = -1;
            }
            case 2 -> openDialog(index);
            default -> {
            }
        }
    }

    private void openDialog(final int index) {
        editing = index;
        final FirewallPayload.Rule rule = data != null && index >= 0 && index < data.rules().size()
                ? data.rules().get(index) : null;
        nameField.sync(rule == null ? "" : rule.name());
        portField.sync(rule == null || rule.port() == 0 ? "" : String.valueOf(rule.port()));
        dialogProtocol = rule == null ? 1 : Math.max(0, PROTOCOLS.indexOf(rule.protocol()));
        dialogAllows = rule == null || rule.allows();
        dialogProfile = rule == null ? 0 : Math.max(0, PROFILES.indexOf(Firewall.Profile.byId(rule.profile())
                .orElse(Firewall.Profile.ALL)));
        dialogEnabled = rule == null || rule.on();
        dialog.open();
        dialog.placeIn(lastX, lastY, lastW, lastH);
    }

    private void finishDialog() {
        final String port = portField.edit().strip();
        // The rule edited keeps its way; one a refresh took away meanwhile is made again on the page shown.
        final boolean editsOne = editing >= 0 && data != null && editing < data.rules().size();
        final boolean inbound = editsOne ? data.rules().get(editing).inbound() : page != PAGE_OUTBOUND;
        act("put", String.valueOf(editsOne ? editing : -1), nameField.edit().strip(), inbound ? "in" : "out",
                PROTOCOLS.get(dialogProtocol).isEmpty() ? "any" : PROTOCOLS.get(dialogProtocol),
                port.isEmpty() ? "0" : port, dialogAllows ? "allow" : "block", PROFILES.get(dialogProfile).id(),
                dialogEnabled ? "on" : "off");
        dialog.close();
    }

    private String dialogTitle() {
        if (editing >= 0 && data != null && editing < data.rules().size()) {
            return GameText.resolve(FramesFirewallTexts.RULE_PROPERTIES.with(data.rules().get(editing).name()));
        }
        return GameText.resolve(page == PAGE_OUTBOUND ? FramesFirewallTexts.NEW_OUTBOUND
                : FramesFirewallTexts.NEW_INBOUND);
    }

    /* The dialog's parts where its layout puts them, the same places its test checks. */
    private void layoutDialog(final Popup p, final Button ok, final Button cancel) {
        final UiComponent[] fields = {nameField, portField, protocolButton, actionButton, profileButton};
        for (int row = 0; row < fields.length; row++) {
            final String name = FramesFirewallLayout.DIALOG_FIELDS.get(row);
            DialogPlaces.place(labels.get(row), DIALOG_PLACES, name + "Label", p);
            DialogPlaces.place(fields[row], DIALOG_PLACES, name, p);
        }
        DialogPlaces.place(enabledBox, DIALOG_PLACES, "enabled", p);
        DialogPlaces.place(ok, DIALOG_PLACES, "ok", p);
        DialogPlaces.place(cancel, DIALOG_PLACES, "cancel", p);
    }

    private static String protocolWord(final String id) {
        return id.isEmpty() ? GameText.resolve(FramesFirewallTexts.ANY) : id.toUpperCase(Locale.ROOT);
    }

    private static TextKey profileWord(final Firewall.Profile profile) {
        return PROFILE_WORDS.get(profile);
    }
}
