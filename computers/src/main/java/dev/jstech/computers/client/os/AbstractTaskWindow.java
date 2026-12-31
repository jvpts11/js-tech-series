/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.desktop.ProcessTablePayload;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.computers.os.proc.ProcessRosters;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The window round what a system lists its processes with (computers/docs/design/operating-systems.md): each system
 * draws its own in a {@link TaskFace}, and they read one machine the same way ({@link TaskMachine}). This one ends a
 * process, asks before it ends one the system cannot go without, and opens the menu of a process.
 */
abstract class AbstractTaskWindow implements IDesktopApp, ITaskManager {

    private final TaskMachine machine;
    private final ContextMenu menu = new ContextMenu(110, 11);
    private final TaskHits question = new TaskHits();
    private OsSkin skin = OsSkin.fallback();
    private boolean abandonTicked;
    private int x;
    private int y;
    private int w;
    private int h;

    /* How tall a table's headings are at most, over which a press may take hold of a column's border. */
    private static final int HEAD_ROOM = 25;
    /* Where the numbers of an example's processes start, and the programs its machine has open. */
    private static final int EXAMPLE_PID = 4_800;
    private static final List<String> EXAMPLES = List.of("command_prompt", "files", "editor", "task_manager");
    /* Those open, each told what its machine holds: two on one machine both stay up to date. */
    private static final List<AbstractTaskWindow> OPEN = new ArrayList<>();

    AbstractTaskWindow(final IHostAddress host) {
        this.machine = new TaskMachine(host);
        OPEN.add(this);
    }

    /** Routes what a machine says of itself to those open on it. */
    public static void accept(final SettingsSnapshotPayload payload) {
        for (final AbstractTaskWindow each : OPEN) {
            if (each.machine.host().equals(payload.hostPos())) {
                each.machine.take(payload);
            }
        }
    }

    /** Routes a page of a machine's processes to those open. */
    public static void acceptProcesses(final ProcessTablePayload payload) {
        OPEN.forEach(each -> each.machine.feed().accept(payload));
    }

    /** The system's own, which draws what is in the window. */
    abstract TaskFace face();

    @Override
    public String title() {
        return GameText.resolve(this.face().title());
    }

    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(this.face().defaultWidth());
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(this.face().defaultHeight());
    }

    @Override
    public int minWidth() {
        return this.face().minWidth();
    }

    @Override
    public int minHeight() {
        return this.face().minHeight();
    }

    @Override
    public boolean fillsWindow() {
        return true;
    }

    @Override
    public void applySkin(final OsSkin wearing) {
        this.skin = wearing;
        // A window brought back with the machine's layout is told again what its machine holds.
        if (!OPEN.contains(this)) {
            OPEN.add(this);
        }
    }

    @Override
    public void shares(final SharedFields fields) {
        this.face().shares(fields);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int left, final int top, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.x = left;
        this.y = top;
        this.w = width;
        this.h = height;
        this.machine.tick();
        this.question.clear();
        final boolean asked = this.machine.feed().askedAbout() != null;
        final boolean covered = asked || this.menu.isOpen();
        g.fill(left, top, left + width, top + height, this.skin.windowBg());
        this.face().render(g, font, this.skin, left, top, width, height, covered ? -1 : mouseX,
                covered ? -1 : mouseY);
        this.drawn();
        if (this.menu.isOpen()) {
            this.menu.render(g, new UiContext(this.skin, font, mouseX, mouseY, 0F));
        }
        if (asked) {
            this.abandonTicked = TaskQuestion.render(g, font, this.skin, this.question, this.machine.feed(),
                    this.abandonTicked, ticked -> this.abandonTicked = ticked, left, top, width, height);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY,
                             final int button) {
        if (this.machine.feed().askedAbout() != null) {
            this.question.press(mouseX, mouseY, button);
            return;
        }
        if (this.menu.isOpen()) {
            this.menu.mouseClicked(mouseX, mouseY, button);
            return;
        }
        final TaskTable table = this.face().table();
        if (button == 0 && table != null && table.grab(mouseX, mouseY, HEAD_ROOM)) {
            return;
        }
        this.face().pressed();
        this.face().hits().press(mouseX, mouseY, button);
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY,
                             final int button) {
        if (this.face().table() != null) {
            this.face().table().drag(mouseX);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY,
                              final int button) {
        if (this.face().table() != null) {
            this.face().table().letGo();
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        this.face().scrollBy(delta > 0 ? -3 : 3);
        return true;
    }

    @Override
    public boolean charTyped(final char letter) {
        return this.face().typed(letter);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        // Delete is the button that ends what is picked, wherever the system puts it and whatever it asks first.
        return this.face().key(key, modifiers) || key == GLFW.GLFW_KEY_DELETE && !this.menu.isOpen()
                && this.machine.feed().askedAbout() == null && this.face().hits().run("end");
    }

    @Override
    public boolean takesTyping() {
        return this.face().seeking();
    }

    @Override
    public int @Nullable [] pageCentre(final int index) {
        return this.face().hits().centre("page:" + index);
    }

    @Override
    public int page() {
        return this.face().page();
    }

    @Override
    public List<String> rowLabels() {
        return this.face().listed();
    }

    @Override
    public int @Nullable [] rowPoint(final String label) {
        return this.face().hits().centre("row:" + label);
    }

    @Override
    public int @Nullable [] endPoint() {
        return this.face().hits().centre("end");
    }

    @Override
    public boolean showsGraphics() {
        return this.machine.graphics().present();
    }

    /** The middle of anything else a page draws, by its own name, for a test to press it; null when it is not there. */
    public int @Nullable [] pointOf(final String id) {
        return this.face().hits().centre(id);
    }

    final TaskMachine machine() {
        return this.machine;
    }

    final OsSkin skin() {
        return this.skin;
    }

    /** Called once a frame is drawn, for a window that takes the size of what it shows. */
    void drawn() {
    }

    /** Opens a menu where the cursor is, inside the window. */
    final void open(final List<ContextMenu.Item> items, final int mx, final int my) {
        this.menu.open(items, mx, my, this.x, this.y, this.w, this.h);
    }

    /** A window the player opened is the desktop's, and closes there as its own close box closes it. */
    final void end(final int pid) {
        if (this.machine.feed().process(pid) == null) {
            return;
        }
        final String window = this.machine.feed().windowKey(pid);
        if (!window.isEmpty()) {
            ActiveDesktop.requestClose(window);
        } else {
            this.machine.feed().end(pid);
        }
    }

    /**
     * A manual's example machine: the processes a system of {@code platform} at {@code rank} runs, and a few programs
     * open over them.
     */
    final void showExample(final SettingsSnapshotPayload snapshot, final Platform platform, final int rank,
                           final String system) {
        OPEN.remove(this);
        final List<LiveProcess> rows = new ArrayList<>();
        int pid = EXAMPLE_PID;
        for (final String program : EXAMPLES) {
            final ResourceLocation id = ResourceLocation.fromNamespaceAndPath("jsc", program);
            final String name = GameText.resolve(OsRegistry.getProgram(id).name());
            rows.add(new LiveProcess(pid, 0, name, id.toString(), ProcessDef.PLAYER, name, ProcessDef.Group.APPS,
                    3 + pid % 11, 9_000L + 700L * (pid % 37), 0, 0, 0, "", 0, ProcessDef.Role.NONE));
            pid += 4;
        }
        for (final ProcessDef def : ProcessRosters.of(platform, rank, system, true)) {
            rows.add(new LiveProcess(pid, 0, def.name(), def.image(), def.user(), def.description(), def.group(),
                    def.cpuPermille(), def.memMb() * 1_024L, 0, 0, 0, "", def.nice(), def.role()));
            pid += 4;
        }
        this.machine.showExample(snapshot, rows);
    }

    /** What the window does for the face drawn in it; the process menu is the system's own. */
    abstract class Window implements TaskFace.IWindow {

        @Override
        public void end(final int pid) {
            AbstractTaskWindow.this.end(pid);
        }

        @Override
        public void newTask() {
            final DesktopState desktop = DesktopScreen.current();
            if (desktop != null) {
                desktop.opener().openOnce(RunDialogApp.KEY, RunDialogApp::new);
            }
        }

        @Override
        public void open(final String program) {
            ActiveDesktop.openProgramById(program);
        }

        @Override
        public void close() {
            ActiveDesktop.closeWindowFor(AbstractTaskWindow.this);
        }

        @Override
        public void unfold(final List<ContextMenu.Item> items, final int mx, final int my) {
            AbstractTaskWindow.this.open(items, mx, my);
        }
    }
}
