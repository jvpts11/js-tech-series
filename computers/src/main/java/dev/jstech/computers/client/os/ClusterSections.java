/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_NAME_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.STATUS_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.STATUS_TEXT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.STRIP_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TAB_GAP;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TAB_PAD;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TAB_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.groupRow;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.len;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.statusTop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SupercomputerAppPayload;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.supercomputer.ClusterAnswers;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Cluster Manager's tabs (computers/docs/design/servers-and-racks.md): Inventory, Jobs, Images, Monitoring, Alerts
 * and, once the network has a research group of J's Industrial, Research; the strip across the top, the status line
 * along the bottom, a dialog over them when one is open, and the answers of the window's computer handed to the tab
 * they are for.
 */
final class ClusterSections implements SupercomputerApps.IWindow {

    private final IHostAddress host;
    private final int window;
    private final Panel root = new Panel();
    private final ClusterKit kit = new ClusterKit();
    private final ClusterKit asked = new ClusterKit();
    private final List<IClusterTab> tabs = new ArrayList<>();
    private final ClusterInventoryTab inventory;
    /* On the strip only while there is a group to show in it; null without J's Industrial. */
    @Nullable
    private final ClusterResearchTab research;
    /* Whether the window asked for the groups yet; it asks again as each tab is opened. */
    private boolean researchAsked;
    private final List<int[]> tabSpans = new ArrayList<>();
    private final Every refresh = new Every(REFRESH_MS);
    private IClusterTab shown;
    @Nullable
    private ClusterDialog dialog;
    private final DrawnDialog box = new DrawnDialog(() -> dialog == null ? " " : dialog.title(), () -> dialog != null,
            this::drawDialog, this::closeDialog);
    private OsSkin skin = OsSkin.fallback();
    private int lastX;
    private int lastY;
    private int lastH;
    private int cursorX;

    private static final long REFRESH_MS = 1000L;
    /* The status line's words: off its ends, and the least between the left ones and the right ones. */
    private static final int STATUS_PAD = len(4);
    private static final int STATUS_GAP = len(18);

    ClusterSections(final IHostAddress host, final IClusterViews views) {
        this.host = host;
        this.window = SupercomputerApps.open(this);
        this.inventory = new ClusterInventoryTab(this, views);
        tabs.add(inventory);
        tabs.add(new ClusterJobsTab(this));
        tabs.add(new ClusterImagesTab(this, inventory, views));
        tabs.add(new ClusterMonitoringTab(this));
        tabs.add(new ClusterAlertsTab(this));
        this.research = ModList.get().isLoaded(ClusterAnswers.INDUSTRIAL) ? new ClusterResearchTab(this) : null;
        this.shown = inventory;
    }

    @Override
    public int window() {
        return window;
    }

    @Override
    public int app() {
        return SupercomputerAppPayload.CLUSTER;
    }

    @Override
    public void accept(final SupercomputerAppReplyPayload reply) {
        if (research != null && research.takes(reply.action())) {
            research.accept(reply);
            // A tab with nothing to show is no tab: it comes with the network's first group and goes with its last.
            if (!research.hasGroups() && shown != research) {
                tabs.remove(research);
            } else if (!tabs.contains(research)) {
                tabs.add(research);
            }
            return;
        }
        for (final IClusterTab tab : tabs) {
            if (tab.takes(reply.action())) {
                tab.accept(reply);
            }
        }
    }

    void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    void onClosed() {
        SupercomputerApps.close(this);
    }

    /** Whether the Inventory shows, with a cluster's views to its right: the window draws those. */
    boolean showsClusterViews() {
        return shown == inventory && !inventory.drawsWholeBody();
    }

    /** Asks the window's computer, for the tab that asks. */
    void ask(final int action, final String arg) {
        SupercomputerApps.ask(host, window, SupercomputerAppPayload.CLUSTER, action, arg);
    }

    /** A text field for a tab, kept with the window's others so the keyboard reaches it. */
    TextField field(final int maxLength) {
        final TextField field = new TextField(maxLength);
        root.add(field);
        return field;
    }

    /** The same for a name, which takes no bar: names travel to the computer with a bar between one and the next. */
    TextField nameField(final int maxLength) {
        final TextField field = new TextField(maxLength) {
            @Override
            protected boolean accepts(final char c) {
                return c != '|' && super.accepts(c);
            }
        };
        root.add(field);
        return field;
    }

    /** Opens {@code next} over the tab, its first field ready to be typed into. */
    void open(final ClusterDialog next) {
        this.dialog = next;
        root.focus(next.fields().isEmpty() ? null : next.fields().getFirst());
    }

    /** Whether {@code tab} is the one in front, for an answer that opens a dialog over it. */
    boolean shows(final IClusterTab tab) {
        return shown == tab;
    }

    /** Closes the dialog, its fields' keyboard let go: one of them out of sight would go on taking every key. */
    void closeDialog() {
        this.dialog = null;
        root.focus(null);
    }

    /** The tab strip across the top of the window's content. */
    void renderStrip(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        kit.begin(g, font, skin, x, y, lastX, lastY);
        kit.fill(0, 0, width, STRIP_H, kit.c().tab());
        // The line the tabs stand on is the strip's own last one, so nothing a tab shows under it covers it.
        kit.hline(0, width, STRIP_H - 1, kit.c().line());
        tabSpans.clear();
        int at = TAB_X;
        for (final IClusterTab tab : tabs) {
            final String label = GameText.resolve(tab.name());
            final int w = font.width(label) + 2 * TAB_PAD;
            kit.tab(at, w, tab == shown ? STRIP_H : STRIP_H - 1, label, tab == shown);
            tabSpans.add(new int[] {x + at, x + at + w});
            at += w + TAB_GAP;
        }
    }

    /** The shown tab under the strip and the status line; {@code y} is the strip's bottom. */
    void render(final GuiGraphics g, final Font font, final int x, final int y, final int width, final int height,
                final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y - STRIP_H;
        lastH = height + STRIP_H;
        cursorX = mouseX - x;
        if (!OffscreenDesktop.drawingFace() && refresh.due()) {
            shown.ask();
            if (!researchAsked) {
                researchAsked = true;
                askResearch();
            }
        }
        kit.begin(g, font, skin, x, lastY, mouseX, mouseY);
        final ClusterKit.Colours c = kit.c();
        root.children().forEach(child -> child.setVisible(false));
        if (shown.drawsWholeBody()) {
            kit.fill(0, STRIP_H, width, lastH - STRIP_H, c.white());
        }
        shown.render(kit, width, lastH);
        final int status = statusTop(lastH);
        kit.fill(0, status, width, STATUS_H, c.tab());
        kit.hline(0, width, status, c.line());
        final String right = kit.clip(shown.statusRight(), width / 2);
        final int rightW = font.width(right);
        kit.words(shown.statusLeft(), STATUS_PAD, status + STATUS_TEXT,
                width - 2 * STATUS_PAD - (rightW == 0 ? 0 : rightW + STATUS_GAP), c.dim());
        kit.textRight(right, width - STATUS_PAD, status + STATUS_TEXT, c.dim());
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
    }

    /** The dialog open over the tab, if there is one, in the window it has over that rectangle. */
    void renderDialog(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width,
                      final int height) {
        if (dialog != null) {
            asked.begin(g, ctx.font(), skin, x, y, ctx.mouseX(), ctx.mouseY());
            box.show(g, ctx, ClusterDialog.WIDTH, dialog.height(asked, height), x, y, width, height);
        }
    }

    /** A click: a tab on the strip, or something of the tab or the dialog; whether this took it. */
    boolean mouseClicked(final double mouseX, final double mouseY) {
        if (dialog != null) {
            if (!press(mouseX, mouseY)) {
                root.mouseClicked(mouseX, mouseY, 0);
            }
            return true;
        }
        if (mouseY >= lastY && mouseY < lastY + STRIP_H) {
            for (int i = 0; i < tabSpans.size() && i < tabs.size(); i++) {
                if (mouseX >= tabSpans.get(i)[0] && mouseX < tabSpans.get(i)[1]) {
                    select(tabs.get(i));
                    return true;
                }
            }
            return true;
        }
        if (press(mouseX, mouseY) || root.mouseClicked(mouseX, mouseY, 0)) {
            return true;
        }
        // Past the tab's own parts, the cluster views take what lies over them.
        return !showsClusterViews() || mouseY >= lastY + statusTop(lastH);
    }

    boolean mouseScrolled(final double delta) {
        if (dialog != null) {
            dialog.scroll(delta > 0 ? -1 : 1);
            return true;
        }
        return shown.scroll(delta);
    }

    /** How far into the window the cursor was when it was last drawn, for a tab with two lists side by side. */
    int cursorX() {
        return cursorX;
    }

    /** The whole of the words cut under the cursor, or empty. */
    String tipAt(final int mouseX, final int mouseY) {
        return front().tipAt(mouseX, mouseY);
    }

    /** A key: a dialog takes Enter for its OK, Escape for its Cancel and Tab for its next field. */
    boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (dialog != null) {
            switch (key) {
                case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                    root.focus(null);
                    dialog.accept();
                    return true;
                }
                case GLFW.GLFW_KEY_ESCAPE -> {
                    closeDialog();
                    return true;
                }
                case GLFW.GLFW_KEY_TAB -> {
                    focusNext(dialog.fields());
                    return true;
                }
                default -> {
                }
            }
        }
        return root.keyPressed(key, scanCode, modifiers);
    }

    /** Whether Escape is for something of its own: a dialog, or a field being typed in. */
    boolean wantsEscape() {
        return dialog != null || typing();
    }

    boolean charTyped(final char c) {
        return root.charTyped(c);
    }

    boolean typing() {
        return IDesktopApp.typingIn(root);
    }

    /** The middle of tab {@code index} on the strip, for a test. */
    int[] tabPoint(final int index) {
        final int[] span = index < tabSpans.size() ? tabSpans.get(index) : new int[] {lastX, lastX};
        return new int[] {(span[0] + span[1]) / 2, lastY + STRIP_H / 2};
    }

    /** The middle of the place to click nearest {@code x, y} of the content, a button or a row, for a test. */
    int[] pointNear(final int x, final int y) {
        return front().centerNear(x, y);
    }

    /** The middle of the Inventory's group row {@code index} as it was last drawn, for a test. */
    int[] groupPoint(final int index) {
        return kit.centerNear(GROUP_NAME_X, groupRow(index));
    }

    /** The tab shown, by its place on the strip. */
    int section() {
        return tabs.indexOf(shown);
    }

    /** Whether a dialog is open over the tab, for a test. */
    boolean asking() {
        return dialog != null;
    }

    /** The middle of the open dialog's field {@code index}, for a test. */
    int[] fieldPoint(final int index) {
        final List<TextField> fields = dialog == null ? List.of() : dialog.fields();
        if (index >= fields.size()) {
            return new int[] {lastX, lastY};
        }
        final TextField field = fields.get(index);
        return new int[] {field.x() + field.width() / 2, field.y() + field.height() / 2};
    }

    /*
     * Presses what the kit drew under the cursor. A button, a choice and a row are no parts of the panel, so it is
     * told the keyboard has left the field being typed in: that is when a field keeps its text, and a button that
     * read it before would send what stood there before.
     */
    private boolean press(final double mouseX, final double mouseY) {
        if (!front().over(mouseX, mouseY)) {
            return false;
        }
        root.focus(null);
        return front().click(mouseX, mouseY);
    }

    /* What a click is read against: the dialog's parts while one is open, the tab's otherwise. */
    private ClusterKit front() {
        return dialog == null ? kit : asked;
    }

    /* The dialog's parts in its window, its fields shown there and the tab's hidden from the keyboard. */
    private void drawDialog(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width,
                            final int height) {
        asked.begin(g, ctx.font(), skin, x, y, ctx.mouseX(), ctx.mouseY());
        root.children().forEach(child -> child.setVisible(false));
        dialog.render(asked, height);
        root.render(g, ctx);
    }

    private void focusNext(final List<TextField> fields) {
        if (!fields.isEmpty()) {
            int at = -1;
            for (int i = 0; i < fields.size(); i++) {
                if (fields.get(i).isFocused()) {
                    at = i;
                }
            }
            root.focus(fields.get((at + 1) % fields.size()));
        }
    }

    private void select(final IClusterTab tab) {
        if (tab != shown) {
            root.focus(null);
            shown = tab;
            dialog = null;
            tab.opened();
            tab.ask();
            askResearch();
        }
    }

    /* Whether the network has a research group by now, which is when the Research tab is there. */
    private void askResearch() {
        if (research != null && shown != research) {
            research.ask();
        }
    }
}
