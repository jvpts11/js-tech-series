/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.SettingsOutline;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiContext;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A window of the computer's settings: what it knows of the machine, the pages it draws and what is pressed, typed and
 * scrolled in them. The whole of the settings is one ({@link SettingsApp}), and a sheet of tabs on the systems that
 * open each thing apart is another ({@link SettingsSheetApp}).
 */
abstract class SettingsWindow implements IDesktopApp {

    private final IHostAddress host;
    @Nullable
    private final IHostAddress monitor;
    private final MachineSettings machine;
    private final SettingsOutline outline;
    private final SettingsLook look;
    private final SettingsContents contents;
    private final RenameComputerDialog renamer;
    private final FileDialog files;
    private final SettingsHands hands = new SettingsHands();
    private final TaskHits hits = new TaskHits();
    /** The parts of the window that scroll as they were last drawn, the last on top. */
    private final List<Scrolled> scrolls = new ArrayList<>();
    private OsSkin skin = OsSkin.fallback();
    /** The subject the page is still to be turned to, or null. */
    @Nullable
    private SettingsSubject seek;
    private boolean renameWhenReady;
    private int mouseX;
    private int mouseY;

    /** The room a page keeps along its right edge for its scroll bar. */
    private static final int BAR_ROOM = 6;

    SettingsWindow(final IHostAddress host, @Nullable final IHostAddress monitor, final ResourceLocation desktopId) {
        this.host = host;
        this.monitor = monitor;
        this.machine = new MachineSettings(host, monitor);
        final DesktopEnvironmentDef desktop = OsRegistry.getDesktop(desktopId);
        this.outline = SettingsOutline.of(desktopId.getPath(), desktop == null ? PanelStyle.PLAYER
                : desktop.panelStyle());
        this.look = SettingsLook.of(this.outline);
        this.renamer = new RenameComputerDialog(host, () -> {
            this.machine.ask();
            this.machine.forget();
        });
        this.files = new FileDialog(host, this);
        this.contents = new SettingsContents(this.machine, this.renamer, this.outline, this::choosePicture);
    }

    /** Asks for a drawing of the player's to hang on the desktop. */
    final void choosePicture() {
        this.files.openFile(SettingsTexts.YOUR_PICTURES.text(), "",
                List.of(FileDialog.Filter.of(SettingsTexts.DRAWINGS, "pix"), FileDialog.Filter.ALL),
                path -> this.machine.set(MachineSettings.WALLPAPER, PixWallpaper.choiceFor(path)));
    }

    /** Draws the window's inside. */
    abstract void draw(PagePen pen, int x, int y, int w, int h);

    MachineSettings machine() {
        return this.machine;
    }

    SettingsOutline outline() {
        return this.outline;
    }

    SettingsLook look() {
        return this.look;
    }

    SettingsContents contents() {
        return this.contents;
    }

    SettingsHands hands() {
        return this.hands;
    }

    OsSkin skin() {
        return this.skin;
    }

    IHostAddress host() {
        return this.host;
    }

    @Nullable
    IHostAddress monitor() {
        return this.monitor;
    }

    /** The search of the window, or null where it has none. */
    @Nullable
    SearchBox search() {
        return null;
    }

    /** Has the computer renamed as soon as the window knows its names. */
    final void askRename() {
        this.renameWhenReady = true;
    }

    /**
     * Draws some subjects one under the other in a box that scrolls.
     *
     * @param id    what the box is known by, for how far it is scrolled
     * @param title the page's title, or empty for none
     * @param named whether each subject is told apart by its name
     */
    final void page(final PagePen pen, final int x, final int y, final int w, final int h, final String id,
                    final String title, final List<SettingsOutline.Part> parts, final boolean named) {
        final int scrolled = this.hands.scrolled(id);
        final int[] sought = {-1};
        this.page(pen, x, y, w, h, id, page -> {
            if (!title.isEmpty()) {
                page.title(title);
            }
            boolean first = true;
            for (final SettingsOutline.Part part : parts) {
                if (!first) {
                    page.space(7);
                }
                if (part.subject() == this.seek) {
                    sought[0] = first ? 0 : page.y() + scrolled - y;
                }
                first = false;
                if (named && parts.size() > 1) {
                    page.head(PagePen.say(part.name()));
                }
                this.contents.draw(part.subject(), page);
            }
        });
        // A page asked for is turned to once the machine told what stands over it.
        if (sought[0] >= 0 && this.machine.data() != null) {
            this.hands.scrollTo(id, sought[0]);
            this.seek = null;
        }
    }

    /** The same box, filled by hand. */
    final void page(final PagePen pen, final int x, final int y, final int w, final int h, final String id,
                    final Consumer<SettingsPage> filled) {
        final int scrolled = this.hands.scrolled(id);
        this.cut(pen, x, y, w, h);
        final SettingsPage page = new SettingsPage(pen, this.look(), this.hands, x + 2, y - scrolled + 3,
                w - BAR_ROOM - 3);
        filled.accept(page);
        final int tall = page.end() + scrolled - y + 6;
        this.hands.end();
        this.hands.render(pen.graphics(), new UiContext(this.skin, pen.font(), this.mouseX, this.mouseY, 0F));
        this.uncut(pen);
        this.scrolls(pen, id, x, y, w, h, tall);
    }

    /** Has the page turn to a subject as it is next drawn. */
    final void seek(final SettingsSubject subject) {
        this.seek = subject;
    }

    /** What is drawn from here on is seen, and answers, inside that box alone. */
    final void cut(final PagePen pen, final int x, final int y, final int w, final int h) {
        this.hits.cutTo(x, y, w, h);
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
    }

    final void uncut(final PagePen pen) {
        Draw.popScissor(pen.graphics());
        this.hits.uncut();
    }

    /** A box that scrolls ends: how tall it came out, for its bar and for the wheel. */
    final void scrolls(final PagePen pen, final String id, final int x, final int y, final int w, final int h,
                       final int tall) {
        this.hands.measured(id, tall, h);
        pen.scrolled(x + w - 3, y, h, this.hands.scrolled(id), tall, h, to -> this.hands.scrollTo(id, to));
        this.scrolls.add(new Scrolled(id, x, y, w, h));
    }

    /** The parts of an entry this desktop has. */
    static List<SettingsOutline.Part> parts(final SettingsOutline.Entry entry) {
        return entry.parts().stream().filter(part -> SettingsContents.has(part.subject())).toList();
    }

    // what the client tests read and press

    /** The middle of what goes by {@code id}, or null while the window draws none. */
    @Nullable
    public int[] point(final String id) {
        return this.hits.centre(id);
    }

    /** The middle of a field, or null while the window draws none of that name. */
    @Nullable
    public int[] fieldPoint(final String id) {
        final TextField field = this.hands.field(id);
        return field == null || !field.visible() ? null : field.center();
    }

    /** What goes by {@code id}, or {0, 0}. */
    public int[] at(final String id) {
        final int[] found = this.point(id);
        return found == null ? new int[] {0, 0} : found;
    }

    /** Where what goes by {@code id} stands, as x, y, width and height, or null. */
    @Nullable
    public int[] boxOf(final String id) {
        return this.hits.box(id);
    }

    /** The line of the list that is down that says {@code words}, or null while none does. */
    @Nullable
    public int[] listPoint(final String words) {
        for (int i = 0; i < this.hands.list().items().size(); i++) {
            if (this.hands.list().items().get(i).label().strip().endsWith(words)) {
                return this.hands.list().itemCenter(i);
            }
        }
        return null;
    }

    /** What the server last told of the machine's settings, or null before it did. */
    @Nullable
    public SettingsSnapshotPayload known() {
        return this.machine.data();
    }

    /** Turns the page that goes by {@code id} to its foot. */
    public void toFoot(final String id) {
        this.hands.scrollTo(id, Integer.MAX_VALUE);
    }

    /** Whether Rename this computer is up. */
    public boolean renaming() {
        return this.renamer.isOpen();
    }

    public int[] renameHostFieldCenter() {
        return this.renamer.hostFieldCenter();
    }

    public int[] renameOkCenter() {
        return this.renamer.okCenter();
    }

    // the window

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void shares(final SharedFields fields) {
        this.machine.shares(fields);
        this.hands.shares(fields);
    }

    @Override
    public void onClosed() {
        this.machine.close();
    }

    @Override
    public void onRestored() {
        this.machine.open();
    }

    @Override
    public void showMachine(final SettingsSnapshotPayload snapshot) {
        this.machine.show(snapshot);
    }

    @Override
    public final void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                                    final int height, final int mx, final int my, final float partialTick) {
        this.mouseX = mx;
        this.mouseY = my;
        this.machine.look();
        this.hits.clear();
        this.scrolls.clear();
        this.hands.begin();
        final PagePen pen = new PagePen(g, font, this.skin, this.hits, mx, my);
        g.fill(x, y, x + width, y + height, this.skin.windowBg());
        this.draw(pen, x, y, width, height);
        this.hands.end();
        if (this.renameWhenReady && this.machine.data() != null && this.machine.address() != null) {
            this.renameWhenReady = false;
            this.contents.rename();
        } else if (this.renameWhenReady) {
            this.machine.askAddress();
        }
    }

    /** A pen for the window's bar, whose presses are the window's. */
    final PagePen pen(final GuiGraphics g, final Font font, final int mx, final int my) {
        return new PagePen(g, font, this.skin, this.hits, mx, my);
    }

    @Override
    public boolean modalActive() {
        return this.renamer.isOpen() || this.hands.list().isOpen();
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mx, final int my) {
        final UiContext ctx = new UiContext(this.skin, font, mx, my, 0F);
        if (this.renamer.isOpen()) {
            this.renamer.popup().renderIn(g, ctx, x, y, width, height);
            this.renamer.renderWords(g, font, this.skin.text(), this.skin.dim());
        } else {
            this.hands.list().render(g, ctx);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.renamer.isOpen()) {
            this.renamer.popup().mouseClicked(mx, my, button);
            return;
        }
        if (this.hands.list().isOpen()) {
            this.hands.list().mouseClicked(mx, my, button);
            return;
        }
        final SearchBox search = this.search();
        if (search != null) {
            search.leave();
        }
        if (!this.hands.fields().mouseClicked(mx, my, button)) {
            this.hands.fields().focus(null);
            this.hands.pressed(mx);
            this.hits.press(mx, my, button);
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.renamer.isOpen()) {
            this.renamer.popup().mouseDragged(mx, my, button);
        } else {
            this.hands.fields().mouseDragged(mx, my, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.renamer.isOpen()) {
            this.renamer.popup().mouseReleased(mx, my, button);
            return;
        }
        this.hands.fields().mouseReleased(mx, my, button);
        this.hands.released();
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (this.renamer.isOpen()) {
            return true;
        }
        if (this.hands.list().isOpen()) {
            return this.hands.list().mouseScrolled(this.mouseX, this.mouseY, delta);
        }
        for (int i = this.scrolls.size() - 1; i >= 0; i--) {
            final Scrolled box = this.scrolls.get(i);
            if (this.mouseX >= box.x() && this.mouseX < box.x() + box.w() && this.mouseY >= box.y()
                    && this.mouseY < box.y() + box.h()) {
                return this.hands.scroll(box.id(), delta);
            }
        }
        return false;
    }

    @Override
    public boolean takesTyping() {
        final SearchBox search = this.search();
        return IDesktopApp.typingIn(this.renamer.isOpen() ? this.renamer.popup() : this.hands.fields())
                || search != null && search.typing();
    }

    @Override
    public boolean charTyped(final char c) {
        final SearchBox search = this.search();
        return this.renamer.isOpen() ? this.renamer.popup().charTyped(c)
                : search != null && search.charTyped(c) || this.hands.fields().charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (this.renamer.isOpen()) {
            return this.renamer.popup().keyPressed(key, scanCode, modifiers);
        }
        if (this.hands.list().isOpen()) {
            return this.hands.list().keyPressed(key, scanCode, modifiers);
        }
        final SearchBox search = this.search();
        return search != null && search.keyPressed(key, modifiers)
                || this.hands.fields().keyPressed(key, scanCode, modifiers);
    }

    /** A part of the window that scrolls. */
    private record Scrolled(String id, int x, int y, int w, int h) {
    }
}
