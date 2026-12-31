/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.jstech.computers.client.ClientHosts;
import dev.jstech.computers.client.MachineKeyboard;
import dev.jstech.computers.client.MonitorFrame;
import dev.jstech.computers.client.glasses.GlassesWindow;
import dev.jstech.computers.client.monitor.ITouchGlass;
import dev.jstech.computers.client.monitor.MonitorTubes;
import dev.jstech.computers.client.monitor.PanelWidths;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.config.ComputersClientConfig;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.DesktopFilesPayload;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.client.developer.ScreenGestures;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.screen.CoreContainerScreen;
import dev.jstech.core.client.live.TubeFilter;
import dev.jstech.core.client.recipeview.IKeepsViewersClear;
import dev.jstech.core.client.recipeview.RecipeViewers;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The screen a player opens at a monitor to use a graphical system's desktop (Frames 95 / XP / 11, the Linux
 * desktops, CDE). It is drawn inside a centred window, the monitor's glass, over the dimmed game, never full-screen.
 *
 * <p>The desktop itself, its windows, panel, menus and what the machine said about it, is a {@link DesktopState},
 * which draws onto this screen and would draw the same onto any other surface. What is left here is what only an
 * open screen has: the pointer and the keyboard handed on to the desktop, the container that carries the player's
 * inventory, and which desktop is up, the one the rest of the client reaches through {@link ActiveDesktop}.
 */
public final class DesktopScreen extends CoreContainerScreen<DesktopMenu>
        implements MachineKeyboard.ITakesKeysFirst, DesktopInspection, DesktopSurface, IKeepsViewersClear, ITouchGlass,
        ScrollGrips.IHost {

    private final DesktopState state;
    /* A remote session over the whole screen: the far desktop at the rate its line carries, the last frame between. */
    private final RemotePicture remotePicture = new RemotePicture();
    /** Where the pointer and the keyboard go, layer by layer. */
    private final DesktopInput input;
    /** Whether the player's game holds this desktop on a touch monitor's glass rather than open over the game. */
    private boolean touched;
    /*
     * Ctrl+B is the game's narrator switch, and the game flips it before any screen sees the key unless the screen's
     * focused control is a text box taking input. Every key on the desktop is the desktop's (C-b in Emacs above all),
     * so the desktop always reports one: an invisible box that draws nothing, keeps nothing and answers no key, there
     * only to say that typing is spoken for.
     */
    @Nullable
    private KeySink keySink;
    /** Whether the game's own pointer is hidden over the glass, where the desktop draws its own. */
    private boolean osPointerHidden;
    /*
     * Where an agent's gesture last moved the pointer, until the mouse itself moves: the desktop is drawn with the
     * pointer there, so its programs read it where the agent's wheel and clicks are, as they read the hand's.
     */
    @Nullable
    private double[] agentPointer;
    /* Where the pointer was drawn last frame, at the screen's own coordinates, for a key pressed over a thing. */
    private double pointerX = OFF_GLASS;
    private double pointerY = OFF_GLASS;

    static final int TASKBAR_H = 24;
    // Frames 11 taskbar: each centered item (Start + one per program) occupies this slot.
    static final int WIN11_SLOT = 22;
    static final int WIN11_ICON = 16;
    /** The width of the Frames XP Start pill, which the task buttons and its own hit-test both clear. */
    static final int XP_START_W = 58;
    /* A desktop point no hit test takes, for a pointer that is over the monitor's frame rather than its glass. */
    private static final int OFF_GLASS = Integer.MIN_VALUE / 2;

    /** The desktop that is up, the one the machine's answers and the programs' calls reach; null while none is. */
    @Nullable
    private static DesktopState active;

    public DesktopScreen(final DesktopMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.state = new DesktopState(this, menu.hostAddress(), menu.screenAddress(), menu.osId(), menu.desktopId(),
                menu.ramTotalMb(), menu.ramReservedMb(), menu.era());
        // Known before the windows are laid out, or they are pulled into the smaller area of the default scale.
        this.state.view().setScalePercent(menu.openingScale());
        this.input = new DesktopInput(this, state);
    }

    /** Lets a running app request another program be opened on the desktop, by its key or its name. */
    public static void requestOpen(final String key) {
        DesktopRequests.open(new OpenRequest.Program(key));
    }

    /** Lets a running app open the explorer already navigated to {@code dir} (a drive, a folder). */
    public static void requestOpenFiles(final String dir) {
        DesktopRequests.open(new OpenRequest.FilesAt(dir));
    }

    /**
     * Lets a running app open a file in whatever program opens that kind by default.
     *
     * <p>Which program that is has one answer for the whole desktop, so the explorer asks here rather than deciding
     * for itself and disagreeing with a double-click on the desktop.
     */
    public static void requestOpenFile(final String path) {
        DesktopRequests.open(new OpenRequest.OpenFile("", path));
    }

    /** The Open with chooser the open desktop is showing, or null when none is up. */
    @Nullable
    public static OpenWithPopup openWithChooser() {
        return active != null ? active.notices().chooser() : null;
    }

    /**
     * What this desktop calls its terminal (Command Prompt, Megashell, Konsole...), for a program offering to open
     * one; empty when no desktop is up or it has none.
     */
    public static String terminalName() {
        return active == null ? "" : active.opener().terminalLabel();
    }

    /**
     * Opens the program that answers to {@code name}, by any of the names a player knows it by, and gives what this
     * desktop calls it; empty when it has none, or when no desktop is up.
     */
    static String openNamed(final String name) {
        final Launcher named = active == null ? null : active.catalogue().named(name);
        if (named == null) {
            return "";
        }
        requestOpen(named.key());
        return named.label();
    }

    /** The launcher labels the active desktop can open (built-in apps plus installed programs). */
    public static List<String> openableLabels() {
        return active != null ? active.launcherLabels() : List.of();
    }

    /** Routes a desktop-folder listing reply to the active desktop. */
    public static void acceptDesktop(final DesktopFilesPayload payload) {
        if (active != null) {
            active.takeDesktop(payload);
        }
    }

    /** Whether anything is in the trash, which is the picture its icon and its Front Panel control wear. */
    public boolean trashFull() {
        return state.trashFull();
    }

    /** A rectangle an app drew, as it lands on the screen, for anything outside the desktop that lines up with it. */
    public Rect2i onScreen(final int x, final int y, final int w, final int h) {
        return state.onScreen(x, y, w, h);
    }

    public List<String> launcherLabels() {
        return state.launcherLabels();
    }

    /** The middle of the Quince bar's title at {@code index}, the fruit's first, or null off Quince or past them. */
    @Nullable
    public int[] quinceTitlePoint(final int index) {
        return state.quince() ? state.quinceShell().titlePoint(index) : null;
    }

    /** The middle of the item of that name in the Quince menu that is down, or null when none is or it has none. */
    @Nullable
    public int[] quinceItemPoint(final String label) {
        return state.quince() ? state.quinceShell().itemPoint(label) : null;
    }

    /** The middle of what Droidix's desk last drew that goes by {@code id}, or null off Droidix or when none is. */
    @Nullable
    public int[] droidixPoint(final String id) {
        return state.panelStyle() == PanelStyle.DROIDIX ? state.droidixShell().point(id) : null;
    }

    /**
     * The middle of what GNOME's, Plasma's or Cinnamon's panel, menu or pane last drew that goes by {@code id}, or null
     * on another desktop or when it is not up.
     */
    @Nullable
    public int[] unixPoint(final String id) {
        return state.unixShell().active() ? state.unixShell().point(id) : null;
    }

    /** The middle of what Frames 11's or 12's Start last drew that goes by {@code id}, or null while it is not up. */
    @Nullable
    public int[] startPoint(final String id) {
        return state.start().isOpen() ? state.start().pane().point(id) : null;
    }

    /** The middle of the picture of the file named {@code name} on the desk, or null when none there is. */
    @Nullable
    public int[] filePoint(final String name) {
        for (int i = 0; i < state.deskFiles().size(); i++) {
            if (DesktopIcons.baseName(state.deskFiles().get(i).path()).equals(name)) {
                return state.iconGrid().centreOf(state.deskIcons().size() + i);
            }
        }
        return null;
    }

    /** Whether somebody has still to sign in before the desktop is theirs. */
    public boolean greeting() {
        return state.greeter().active();
    }

    /** Whether {@code app} runs in the front (focused) window; what a recipe viewer's drop or transfer targets. */
    public boolean isFront(final IDesktopApp app) {
        return state.isFront(app);
    }

    /**
     * The stored thing the front window's program shows under the cursor, at the screen's own coordinates: what a
     * recipe viewer looks up when asked over the desktop, as over a slot. Null off the glass or over anything else.
     */
    @Nullable
    public StorageKey keyUnderMouse(final double mouseX, final double mouseY) {
        final DesktopViewport view = state.view();
        final DesktopWindow front = state.wm().front();
        if (front == null || !view.onGlass(mouseX, mouseY)) {
            return null;
        }
        return front.keyAt((int) Math.floor(view.localX(mouseX)), (int) Math.floor(view.localY(mouseY)));
    }

    /** Every window of a program (its dialogs aside), front-most last, named by its window key or its label. */
    public List<DesktopWindow> windowsFor(final String label) {
        return state.windowsFor(label);
    }

    /** The oldest window of a program, named by its window key or by the label it reads as here; or null. */
    @Nullable
    public DesktopWindow windowFor(final String label) {
        return state.windowFor(label);
    }

    /** Whether a window shown stands over the desktop's point ({@code x}, {@code y}): no icon there lights under it. */
    public boolean windowOverDesktopAt(final int x, final int y) {
        return DesktopPainter.windowOver(state.wm(), x, y);
    }

    /** Outer bounds of the framed monitor window (the bezel plus its chin), for a side panel placed beside it. */
    public MonitorFrameStyle.Geometry frameBounds() {
        return state.frameBounds();
    }

    /*
     * The monitor body, so the recipe viewers' lists sit beside the monitor instead of over its bezel. The glass is
     * the container's own rectangle, which the viewers already keep clear.
     */
    @Override
    public List<Rect2i> areasKeptClear() {
        // Held in the air by a pair of glasses it has the world round it, and nothing else.
        if (inTheAir()) {
            return List.of(new Rect2i(0, 0, width, height));
        }
        final MonitorFrameStyle.Geometry body = frameBounds();
        return List.of(new Rect2i(body.x(), body.y(), body.w(), body.h()));
    }

    @Override
    public int surfaceWidth() {
        return width;
    }

    @Override
    public int surfaceHeight() {
        return height;
    }

    @Override
    public DesktopMenu container() {
        return menu;
    }

    @Override
    public boolean inTheAir() {
        return GlassesWindow.shows(menu.hostAddress());
    }

    @Override
    public void leave() {
        onClose();
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        /*
         * renderBackground already draws the vanilla blur + dim gradient once; a second identical fill would darken
         * the world behind the desktop to near-black (the double-dim bug). One pass only. A desktop in the air has the
         * world round it as it is.
         */
        if (!inTheAir()) {
            renderBackground(g, mouseX, mouseY, partialTick);
        }
        /*
         * The desktop paints everything itself instead of running the container's render pass, so it posts the two
         * container render events that pass would post: a recipe viewer draws its ingredient list beside the monitor
         * from them (its plain screen-render hook skips container screens on purpose).
         */
        NeoForge.EVENT_BUS.post(new ContainerScreenEvent.Render.Background(this, g, mouseX, mouseY));
        // What programs asked of "the desktop" is carried out by the one in front of the player.
        DesktopRequests.drain(state);
        DesktopRequests.dropAllBut(EmbeddedDesktops.shownWith(state.host()));
        final DesktopViewport view = state.view();
        /*
         * The game hands render the mouse in whole pixels of its interface, which at a large interface scale are
         * several pixels of the window apiece: the pointer drawn from them moved in steps and looked slower than the
         * mouse. It is drawn from the mouse to a fraction of a pixel, read this frame.
         */
        final Window window = minecraft.getWindow();
        final double[] agent = agentPointer;
        final double mx = agent != null ? agent[0] : finer(mouseX, minecraft.mouseHandler.xpos(),
                window.getGuiScaledWidth(), window.getScreenWidth());
        final double my = agent != null ? agent[1] : finer(mouseY, minecraft.mouseHandler.ypos(),
                window.getGuiScaledHeight(), window.getScreenHeight());
        pointerX = mx;
        pointerY = my;
        // Off the glass the pointer is over the monitor's frame, so nothing on the desktop lights under it.
        final boolean onGlass = view.onGlass(mx, my);
        final double lx = view.localX(mx);
        final double ly = view.localY(my);
        final int lmx = onGlass ? (int) Math.floor(lx) : OFF_GLASS;
        final int lmy = onGlass ? (int) Math.floor(ly) : OFF_GLASS;
        final RemotePayload.Started remote = RemoteBar.sessionOn(menu.hostAddress());
        if (remote == null) {
            state.paint(g, lmx, lmy, lx, ly, partialTick);
        } else {
            paintMonitor(g, view, remote.via());
            remotePicture.paint(g, view.left(), view.top(), view.glassWidth(), view.glassHeight(),
                    remote.line().framesPerSecond(), remote.line().fewerColours(),
                    () -> state.paint(g, lmx, lmy, lx, ly, partialTick));
        }
        hoveredSlot = state.hoveredSlot();
        // Over the glass the desktop draws the pointer itself, so the game's own is hidden there and only there.
        showOsPointer(!(ownPointer() && onGlass));
        // The desktop reaches the player through the monitor's tube, over the whole glass once it is drawn.
        TubeFilter.filterScreen(g, view.left(), view.top(), view.glassWidth(), view.glassHeight(),
                MonitorTubes.tubeAt(menu.screenAddress().blockPos()));
        // A remote session shows the far desktop under its connection bar (computers/docs/design/programs.md).
        RemoteSessionBar.paint(g, font, menu.hostAddress(), view.left(), view.top(), view.glassWidth(),
                view.glassHeight());
        /*
         * The container pass posts its foreground event with the pose at the gui origin and the depth test off, so a
         * listener draws over the finished screen without fighting the desktop's layered depth.
         */
        RenderSystem.disableDepthTest();
        g.pose().pushPose();
        g.pose().translate(leftPos, topPos, 0);
        NeoForge.EVENT_BUS.post(new ContainerScreenEvent.Render.Foreground(this, g, mouseX, mouseY));
        g.pose().popPose();
        RenderSystem.enableDepthTest();
    }

    /** The window whose scroll bar was taken hold of comes to the front, as one pressed anywhere else does. */
    @Override
    public void barTaken(final double mouseX, final double mouseY) {
        state.wm().raiseAt(state.view().localX(mouseX), state.view().localY(mouseY));
    }

    @Override
    public void barMoved() {
        state.touched();
    }

    /** A click goes down the desktop one layer at a time; only what nothing on it claimed reaches the container. */
    @Override
    public boolean mouseClicked(final double mouseXAbs, final double mouseYAbs, final int button) {
        state.touched();
        final DesktopViewport view = state.view();
        if (RemoteSessionBar.click(menu.hostAddress(), view.left(), view.top(), view.glassWidth(), mouseXAbs,
                mouseYAbs)) {
            return true;
        }
        return input.click(mouseXAbs, mouseYAbs, button) != DesktopInput.Click.CONTAINER
                || super.mouseClicked(view.slotX(mouseXAbs), view.slotY(mouseYAbs), button);
    }

    @Override
    public boolean mouseDragged(final double mouseXAbs, final double mouseYAbs, final int button,
                                final double dx, final double dy) {
        state.touched();
        final DesktopViewport view = state.view();
        return input.drag(mouseXAbs, mouseYAbs, button) != DesktopInput.Click.CONTAINER
                || super.mouseDragged(view.slotX(mouseXAbs), view.slotY(mouseYAbs), button, dx, dy);
    }

    /*
     * The container finds the slot a stack is let go over the way it finds the one clicked, so the release is moved
     * into the slots' own space too: handed over as it came, it was measured off the scaled desktop, and a stack
     * carried from one cell landed in another one, or in none on the hotbar's row.
     */
    @Override
    public boolean mouseReleased(final double mouseX, final double mouseY, final int button) {
        state.touched();
        final DesktopViewport view = state.view();
        return input.release(mouseX, mouseY, button) != DesktopInput.Click.CONTAINER
                || super.mouseReleased(view.slotX(mouseX), view.slotY(mouseY), button);
    }

    @Override
    public boolean charTyped(final char c, final int modifiers) {
        // While a recipe viewer's search box has the keyboard, what is typed is the viewer's.
        if (RecipeViewers.typing()) {
            return false;
        }
        state.touched();
        return input.typed(c) || super.charTyped(c, modifiers);
    }

    /**
     * A key is the desktop's ahead of the rest of the game only while something on it is being typed at. Over a thing
     * a recipe viewer can look up it goes to the game first, so the viewer's keys for its recipes and its uses work
     * there as over a slot, though a search box has the keyboard; a key the viewer has no use for comes back to the
     * desktop the ordinary way. A field being typed in keeps its letters wherever the pointer rests.
     */
    @Override
    public boolean keyFirst(final int key, final int scanCode, final int modifiers) {
        if (RecipeViewers.any() && !state.takesTyping() && keyUnderMouse(pointerX, pointerY) != null) {
            return false;
        }
        state.touched();
        return input.keyFirst(key, scanCode, modifiers);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (RecipeViewers.typing()) {
            return false;
        }
        // A remote session over the whole screen whose clipboard does not cross keeps paste, copy and cut from it.
        if (RemoteBar.sessionOn(menu.hostAddress()) != null && !RemoteBar.clipboardShared()
                && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && (key == GLFW.GLFW_KEY_V || key == GLFW.GLFW_KEY_C
                || key == GLFW.GLFW_KEY_X)) {
            return true;
        }
        final DesktopInput.Click taken = input.key(key, scanCode, modifiers);
        return taken == DesktopInput.Click.CONTAINER ? super.keyPressed(key, scanCode, modifiers)
                : taken == DesktopInput.Click.TAKEN;
    }

    /** Files the player let go over the game go to the window in front, for a program that takes them. */
    @Override
    public void onFilesDrop(final List<Path> files) {
        input.filesDropped(files);
    }

    /** A key let go goes to the window in front, for a program that tells a press from a release. */
    @Override
    public boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        return input.keyReleased(key, scanCode, modifiers) || super.keyReleased(key, scanCode, modifiers);
    }

    @Override
    public void mouseMoved(final double mouseX, final double mouseY) {
        agentPointer = ScreenGestures.making() ? new double[] {mouseX, mouseY} : null;
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double dx, final double dy) {
        state.touched();
        return input.scrolled(mouseX, mouseY, dy) || super.mouseScrolled(mouseX, mouseY, dx, dy);
    }

    @Override
    public void removed() {
        showOsPointer(true);
        remotePicture.close();
        GlassesWindow.closed(menu.hostAddress());
        state.putAway();
        if (active == state) {
            active = null;
        }
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /**
     * The desktop draws the player's pointer over the glass unless the player switched that off; on a touch monitor's
     * glass there is no pointer, only the finger.
     */
    @Override
    public boolean ownPointer() {
        return !touched && ComputersClientConfig.desktopCursors();
    }

    @Override
    public boolean touched() {
        return touched;
    }

    /** Open at a monitor this screen fills the game's window; held on a touch monitor's glass it fills an area. */
    @Override
    public boolean fillsGameWindow() {
        return !touched;
    }

    @Override
    public void holdOnGlass() {
        touched = true;
    }

    /**
     * Draws the desktop held on a touch monitor's glass, the finger where the pointer would be: the desktop alone,
     * without the game's dimming, the game's pointer or what the rest of the game draws over an open screen.
     */
    @Override
    public void paintTouched(final GuiGraphics g, final int fingerX, final int fingerY, final float partialTick) {
        DesktopRequests.drain(state);
        final DesktopViewport view = state.view();
        final boolean onGlass = view.onGlass(fingerX, fingerY);
        final double lx = view.localX(fingerX);
        final double ly = view.localY(fingerY);
        state.paint(g, onGlass ? (int) Math.floor(lx) : OFF_GLASS, onGlass ? (int) Math.floor(ly) : OFF_GLASS, lx, ly,
                partialTick);
        hoveredSlot = state.hoveredSlot();
    }

    @Override
    public boolean takesTyping() {
        return state.takesTyping();
    }

    /** Whether the game's own pointer is hidden over the glass right now, which a test reads. */
    public boolean osPointerHidden() {
        return osPointerHidden;
    }

    /** What the desktop's pointer shows right now: arrow, busy, working or launch. */
    public String pointerState() {
        return state.pointers().state().name().toLowerCase(Locale.ROOT);
    }

    /*
     * The mouse in interface pixels to a fraction of one, from its position on the window: the whole pixel the game
     * gave, unless the two disagree (a screen drawn for a test at a point of its own), when the given one stands.
     */
    private static double finer(final int given, final double onWindow, final int interfaceSize,
                                final int windowSize) {
        final double fine = windowSize <= 0 ? given : onWindow * interfaceSize / windowSize;
        return Math.abs(fine - given) < 1.0 ? fine : given;
    }

    /*
     * Draws the monitor round the glass of a session over the whole screen: the one the player sits at, as the computer
     * at {@code via} has it, whatever computer the glass shows. The far desktop's picture is the glass and nothing
     * outside it, so the monitor is drawn here every frame and does not come and go with the line's frames.
     */
    private void paintMonitor(final GuiGraphics g, final DesktopViewport view, final IHostAddress via) {
        if (inTheAir()) {
            GlassesWindow.frame(g, state.textFont(), view.left(), view.top(), view.glassWidth(), view.glassHeight());
            return;
        }
        MonitorFrame.renderBody(g, view.left(), view.top(), view.glassWidth(), view.glassHeight(),
                ClientHosts.at(via) instanceof IOsHost near ? near.displayEra() : null, state.textFont(),
                menu.screenAddress());
    }

    /* Shows or hides the game's own pointer, telling the window only when that changes. */
    private void showOsPointer(final boolean shown) {
        if (shown == !osPointerHidden) {
            return;
        }
        osPointerHidden = !shown;
        GLFW.glfwSetInputMode(Minecraft.getInstance().getWindow().getWindow(), GLFW.GLFW_CURSOR,
                shown ? GLFW.GLFW_CURSOR_NORMAL : GLFW.GLFW_CURSOR_HIDDEN);
    }

    @Override
    @Nullable
    public GuiEventListener getFocused() {
        if (this.font == null) {
            return super.getFocused();
        }
        if (this.keySink == null) {
            this.keySink = new KeySink(this.font);
        }
        return this.keySink;
    }

    /** The desktop this screen shows. */
    DesktopState state() {
        return state;
    }

    /** The desktop that is up, for a window that outlived the screen it was opened on; null while none is. */
    @Nullable
    static DesktopState current() {
        return active;
    }

    /**
     * Runs {@code work} with {@code state} as the desktop that is up, then puts back the one that was: a remote
     * session's desktop drawn in a window (computers/docs/design/programs.md) is up while it paints and is used, so
     * what its programs ask of "the desktop" is asked of it.
     */
    static void withActive(final DesktopState state, final Runnable work) {
        final DesktopState was = active;
        active = state;
        try {
            work.run();
        } finally {
            active = was;
        }
    }

    @Override
    protected void init() {
        /*
         * Size the container's image rect to the on-screen monitor glass, so leftPos/topPos centre exactly where the
         * desktop is placed. The inventory/title labels the base would draw are pushed off-screen, since the desktop
         * draws its own chrome.
         */
        final DesktopViewport view = state.view();
        this.imageWidth = view.glassWidth();
        this.imageHeight = view.glassHeight();
        super.init();
        this.leftPos = view.left();
        this.topPos = view.top();
        this.titleLabelX = -10000;
        this.inventoryLabelY = -10000;
        // Become the desktop that is up, since the machine's answers go to that one, then ready it and ask.
        active = state;
        state.prepare();
        // The windows came with the opening: laid out now, the first frame shows them, not the bare wallpaper.
        if (menu.openingWindows() != null) {
            state.takeWindows(menu.openingWindows());
        }
        state.askMachine();
    }

    /*
     * The desktop paints its whole surface in the render() override above and does not call super.render(), so the
     * container's background pass is unused, and the inventory items and cursor are drawn by render() instead.
     */
    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
    }

    /** Lays the inventory's slots over the window in front once a tick, ahead of the next frame. */
    @Override
    protected void containerTick() {
        super.containerTick();
        state.band().sync();
        // Another monitor joined to the screen, or one of them broken, gives the desktop another width while open.
        final DesktopViewport view = state.view();
        if (imageWidth != view.glassWidth()) {
            imageWidth = view.glassWidth();
            leftPos = view.left();
            state.refit();
        }
    }

    @Override
    public int glassAsks() {
        return PanelWidths.desktopAt(menu.screenAddress());
    }

    private static final class KeySink extends EditBox {

        KeySink(final Font font) {
            super(font, 0, 0, 1, 1, Component.empty());
            this.setVisible(true);
            this.setEditable(true);
            this.setFocused(true);
        }

        @Override
        public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
            return false;
        }

        @Override
        public boolean charTyped(final char c, final int modifiers) {
            return false;
        }
    }
}
