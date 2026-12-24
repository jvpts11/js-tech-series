/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.GROUP_NAME_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.LEFT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.STATUS_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.STATUS_TEXT;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.STRIP_H;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TAB_GAP;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TAB_PAD;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TAB_TEXT_Y;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.TAB_X;
import static dev.jstech.computers.gui.layout.ClusterSectionsLayout.groupRow;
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
    private OsSkin skin = OsSkin.fallback();
    private int lastX;
    private int lastY;
    private int lastH;

    private static final long REFRESH_MS = 1000L;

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

    void open(final ClusterDialog next) {
        this.dialog = next;
    }

    void closeDialog() {
        this.dialog = null;
    }

    /** The tab strip across the top of the window's content. */
    void renderStrip(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        kit.begin(g, font, x, y);
        final ClusterKit.Colours c = kit.c();
        kit.fill(0, 0, width, STRIP_H, c.white());
        tabSpans.clear();
        int at = TAB_X;
        for (final IClusterTab tab : tabs) {
            final String label = GameText.resolve(tab.name());
            final int w = font.width(label) + 2 * TAB_PAD;
            if (tab == shown) {
                kit.fill(at, 0, w, STRIP_H, c.tab());
                kit.outline(at, 0, w, STRIP_H + 1, c.line());
            }
            kit.text(label, at + TAB_PAD, TAB_TEXT_Y, tab == shown ? c.ink() : c.dim());
            tabSpans.add(new int[] {x + at, x + at + w});
            at += w + TAB_GAP;
        }
        kit.hline(0, width, STRIP_H, c.line());
    }

    /** The shown tab under the strip, the status line, and a dialog over them; {@code y} is the strip's bottom. */
    void render(final GuiGraphics g, final Font font, final int x, final int y, final int width, final int height,
                final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y - STRIP_H;
        lastH = height + STRIP_H;
        if (!OffscreenDesktop.drawingFace() && refresh.due()) {
            shown.ask();
            if (!researchAsked) {
                researchAsked = true;
                askResearch();
            }
        }
        kit.begin(g, font, x, lastY);
        final ClusterKit.Colours c = kit.c();
        root.children().forEach(child -> child.setVisible(false));
        if (shown.drawsWholeBody()) {
            kit.fill(0, STRIP_H + 1, width, lastH - STRIP_H - 1, c.white());
        }
        shown.render(kit, width, lastH);
        final int status = statusTop(lastH);
        kit.fill(0, status, width, STATUS_H, c.tab());
        kit.hline(0, width, status, c.line());
        final String right = shown.statusRight();
        final int rightW = font.width(right);
        kit.text(kit.clip(shown.statusLeft(), width - 2 * LEFT - rightW - LEFT), LEFT, status + STATUS_TEXT, c.dim());
        kit.textRight(right, width - LEFT, status + STATUS_TEXT, c.dim());
        if (dialog != null) {
            // A dialog takes every click and the keyboard: the tab's own fields hide under it.
            kit.clearHits();
            root.children().forEach(child -> child.setVisible(false));
            dialog.render(kit, width, lastH);
        }
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
        kit.fieldFrames();
    }

    /** A click: a tab on the strip, or something of the tab or the dialog; whether this took it. */
    boolean mouseClicked(final double mouseX, final double mouseY) {
        if (mouseY >= lastY && mouseY < lastY + STRIP_H) {
            for (int i = 0; i < tabSpans.size() && i < tabs.size(); i++) {
                if (mouseX >= tabSpans.get(i)[0] && mouseX < tabSpans.get(i)[1]) {
                    select(tabs.get(i));
                    return true;
                }
            }
            return true;
        }
        if (dialog != null) {
            if (!kit.click(mouseX, mouseY)) {
                root.mouseClicked(mouseX, mouseY, 0);
            }
            return true;
        }
        if (kit.click(mouseX, mouseY) || root.mouseClicked(mouseX, mouseY, 0)) {
            return true;
        }
        // Past the tab's own parts, the cluster views take what lies over them.
        return !showsClusterViews() || mouseY >= lastY + statusTop(lastH);
    }

    boolean mouseScrolled(final double delta) {
        return dialog == null && shown.scroll(delta);
    }

    boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return root.keyPressed(key, scanCode, modifiers);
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
        return kit.centerNear(x, y);
    }

    /** The middle of the Inventory's group row {@code index} as it was last drawn, for a test. */
    int[] groupPoint(final int index) {
        return kit.centerNear(GROUP_NAME_X, groupRow(index));
    }

    /** The tab shown, by its place on the strip. */
    int section() {
        return tabs.indexOf(shown);
    }

    private void select(final IClusterTab tab) {
        if (tab != shown) {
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
