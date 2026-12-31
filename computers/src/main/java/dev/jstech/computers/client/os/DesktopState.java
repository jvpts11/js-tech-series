/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.audio.SoundOutput;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.ClientHosts;
import dev.jstech.computers.client.MonitorFrame;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.gui.CdeStyle;
import dev.jstech.computers.gui.DroidixStyle;
import dev.jstech.computers.gui.UnixStyle;
import dev.jstech.computers.gui.layout.CdeFrontPanelLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.DesktopFilesPayload;
import dev.jstech.computers.operation.payload.crash.MemoryAskPayload;
import dev.jstech.computers.operation.payload.crash.PartitionPayload;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.computers.operation.payload.WindowChangesPayload;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.MachinePowerPayload;
import dev.jstech.computers.operation.payload.RequestDesktopFilesPayload;
import dev.jstech.computers.operation.payload.RequestDiskFilesPayload;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.operation.payload.SetupProgressPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.desktop.SetupOfferPayload;
import dev.jstech.computers.operation.payload.program.UpdatePayloads;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.SolarixFamily;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramLoading;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.QuincePartitions;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.os.player.PlayerDesktop;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.os.work.GraphicsLoad;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.motion.MotionKinds;
import dev.jstech.core.motion.MotionScope;
import dev.jstech.core.motion.Rhythm;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * One machine's desktop, whole, apart from whatever shows it: its windows, its panel and launchers, its icons, its
 * dialogs, how it looks and what the machine last said about it. It draws itself onto a {@link DesktopSurface}, so a
 * desktop can be drawn with no screen open, which is what a monitor showing it in the world needs.
 *
 * <p>The parts of the desktop are built around this and ask it for one another, through the readings below, each
 * named for what the caller wants rather than for the field it happens to come from.
 */
final class DesktopState {

    private final DesktopSurface surface;
    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private final ResourceLocation osId;
    /** The desktop environment drawn: the OS's bundled one (Frames) or the Linux package installed. */
    private final ResourceLocation desktopId;
    /** The desktop environment's descriptor (chrome family, bundled apps, native names); null if unknown. */
    @Nullable
    private final DesktopEnvironmentDef chrome;
    /** The chrome family drawn (panel placement, launcher menu, window behaviour). */
    private final PanelStyle panel;
    /** The on-disk desktop folder (Users/Public/Desktop on the DOS family, home/player/Desktop on POSIX). */
    private final String desktopDir;
    private final DesktopTheme theme;
    /** What a Frames server wears over the desktop it shares, or null on any other system. */
    @Nullable
    private final ServerLook server;
    /** How the owner chose this desktop should look, and the skin that dresses it. */
    private final DesktopPrefs prefs;
    /** The window manager: the windows, back to front, and the workspace that is up. */
    private final DesktopWindows wm = new DesktopWindows(this);
    /** The window manager's windows, back to front, which most of what the desktop does walks through. */
    private final List<DesktopWindow> windows = wm.all();
    /** The windows the machine has open, as it remembers them, and the programs' insides kept in this client. */
    private final WindowLayouts layouts;
    /** How the desktop opens things: programs, files, and the windows the machine's own programs have. */
    private final ProgramOpener opener;
    /** Where the desktop sits on the surface and how big it draws. */
    private final DesktopViewport view = new DesktopViewport(this);
    /** What this desktop can start, the programs installed on the machine, and the wallpaper's icons. */
    private final DesktopLaunchers catalogue;
    /** What the desktop tells the player: a dialog over everything, or a balloon over the notification area. */
    private final DesktopNotices notices = new DesktopNotices(this);
    /** The dialog that shuts the machine down, restarts it or logs off. */
    private final PowerDialog power = new PowerDialog(this);
    /** The launcher the panel opens: a Start menu, Kickoff, the Mint menu or the Activities overview. */
    private final StartMenus start = new StartMenus(this);
    /** The programs on the panel, their pins, where their buttons sit, and a program's own menu. */
    private final TaskbarModel taskbar = new TaskbarModel(this);
    /** The corner every panel reports the machine in: the network, the sound, the memory and the clock. */
    private final PanelTray tray = new PanelTray(this);
    /** The volume control the speaker in that corner opens, in the form this desktop gives it. */
    private final VolumePopup volumePopup = new VolumePopup(this);
    /** What a notebook's battery on the panel opens. */
    private final BatteryPane batteryPane = new BatteryPane(this);
    /** The Wi-Fi picker its network icon, or Quince's AirPort, opens, in the form this desktop gives it. */
    private final WifiPopup wifiPopup = new WifiPopup(this);
    /*
     * A Wi-Fi shown for a manual's picture, with no machine in the world to tell it: whether there is one, and the
     * signal of the network it is on, -1 for none.
     */
    private boolean exampleWifi;
    private int exampleSignal = -1;
    /** The machine's era as it was handed in, which a desktop with no machine in the world to ask is drawn in. */
    @Nullable
    private final Era givenEra;
    /** The bars the Linux desktops put their open windows on, and the period panel drawn out of relief. */
    private final LinuxPanels linuxPanels = new LinuxPanels(this);
    /** The Frames systems' two: the classic bottom taskbar, and Frames 11's centered band of icons. */
    private final FramesPanels framesPanels = new FramesPanels(this);
    /** Frames 7's superbar and Frames 10's taskbar, each a design of its own. */
    private final AeroSuperbar aeroSuperbar = new AeroSuperbar(this);
    private final MetroTaskbar metroTaskbar = new MetroTaskbar(this);
    /** KDE 4's Plasma panel and GNOME 2's two, the faces those desktops had on Transition hardware. */
    private final TransitionPanels transitionPanels = new TransitionPanels(this);
    /** KDE 4's Kickoff, with its tabs. */
    private final Kickoff4Menu kickoff4 = new Kickoff4Menu(this);
    /** Frames 10's Action Center down the right edge, and its Task View over the desktop. */
    private final ActionCenter actionCenter = new ActionCenter(this);
    private final TaskView taskView = new TaskView(this);
    /** CDE's Front Panel, which stands where the others have a bar, and the subpanel that rises out of it. */
    private final CdePanels cdePanels = new CdePanels(this);
    private final CdeLaunchers cdeLaunchers = new CdeLaunchers(this);
    /** The icons CDE stands put-away windows as on their workspace, which is all the task list it ever had. */
    private final CdeWindowIcons cdeWindowIcons = new CdeWindowIcons(this);
    /** The menu behind the button at the left of a Motif title bar: everything CDE lets be done to a window. */
    private final CdeWindowMenu cdeWindowMenu = new CdeWindowMenu(this);
    /** The flyout that lists one program's windows over its button on the panel. */
    private final TaskPopup taskPopup = new TaskPopup(this);
    /** The icons on the wallpaper: where each one sits, what it looks like, and which ones are picked. */
    private final DesktopIcons iconGrid = new DesktopIcons(this);
    /** Making, renaming and deleting the things that live on the desktop. */
    private final DeskFiles deskFiles = new DeskFiles(this);
    /** The trash: its icon, full or empty, and what deleting a thing on this desktop means. */
    private final DeskTrash trash = new DeskTrash(this);
    /** Quince's menu bar and Dock, on the desktops of Quince's systems. */
    private final QuinceShell quinceShell = new QuinceShell(this);
    /** The panel and the menu of a desktop a player wrote. */
    private final PlayerShell playerShell = new PlayerShell(this);
    private final DroidixShell droidixShell = new DroidixShell(this);
    private final UnixShell unixShell = new UnixShell(this);
    private final ChromoShell chromoShell = new ChromoShell(this);
    private final OpenLookShell openLookShell = new OpenLookShell(this);
    private final CtwmShell ctwmShell = new CtwmShell(this);
    /** The memory blocks a classic Quince system was told to open programs in, by program id path. */
    private final Map<String, QuincePartitions.Partition> partitions = new HashMap<>();
    /** The machine's memory as the desktop weighs it, and the crash of a cooperative kernel run out of it. */
    private final DesktopMemory memory;
    /** The wallpaper's right-click menu, for whatever the cursor is on. */
    private final DeskMenu deskMenu = new DeskMenu(this);
    /** The panel's own menu, which a right click on the bar clear of its entries opens. */
    private final PanelMenu panelMenu = new PanelMenu(this);
    /** Frames 10's and 11's quick-link menu, which a right click on Start opens. */
    private final WinXMenu winX = new WinXMenu(this);
    /** A Linux machine's greeter, up over the desktop until it is logged in through. */
    private final GreeterOverlay greeter = new GreeterOverlay(this);
    /** The player's inventory, laid over the window in front when its program has an inventory zone. */
    private final InventoryBand band = new InventoryBand(this);
    /** An icon or a file being dragged across the wallpaper, and the rubber band swept over it. */
    private final DesktopDrags drags = new DesktopDrags(this);
    /** Paints the desktop, back to front, each layer at a depth of its own. */
    private final DesktopPainter painter = new DesktopPainter(this);
    /** How this desktop moves: its system's profile, less what its owner switched off. */
    private final DesktopMotion motion = new DesktopMotion(this);
    /** The pointer it draws over the glass, in its system's cursors. */
    private final DesktopPointers pointers = new DesktopPointers(this);
    /** Its machine's copies under way, as a copy window or what its system showed instead. */
    private final CopyWindows copies = new CopyWindows(this);
    /** The system's touch keyboard, on a touch monitor's glass, for the systems that have one. */
    private final TouchKeyboard touchKeyboard = new TouchKeyboard(this);
    /**
     * The boot picture's colour giving way to this desktop when it came straight up out of one, or none; a monitor
     * the player walked up to later shows its desktop at once.
     */
    private SceneHandoff.Veil veil = SceneHandoff.Veil.NONE;
    /** Files and folders living in the desktop folder ({@link SystemLayout#DESKTOP_DIR}), drawn as icons. */
    private final List<DiskFilesPayload.WireFile> desktopItems = new ArrayList<>();
    /** The media in the machine's drives, as its last listing said. */
    private final List<DiskFilesPayload.WireVolume> media = new ArrayList<>();
    /** Every volume mounted besides the system disk, which Quince's desktops show as icons. */
    private final List<DiskFilesPayload.WireVolume> volumes = new ArrayList<>();
    /** The computer's name, synced from the server. */
    private String computerName = "";
    /** The version each installed package is at, by id path, as the machine last said. */
    private Map<String, String> packageVersions = Map.of();
    /*
     * What the system goes without, for files of its own a player deleted, by role name (shell, dock, cursor,
     * wallpaper and the rest), and the programs, by id, whose executable is gone: as the machine last said.
     */
    private Set<String> missingRoles = Set.of();
    private Set<String> missingPrograms = Set.of();
    /** The parts the machine's programs were set up without. */
    private Set<String> leftOut = Set.of();
    /** The programs on the machine's disk it cannot run, by id path, and why. */
    private Map<String, Text> unfit = Map.of();
    /** How many updates the Mirror has for the machine, as it last said. */
    private int updatesWaiting;
    /** The pointer, desktop-local, as the frame being drawn has it, so a menu drawn late in it lights its row. */
    private int hoverX;
    private int hoverY;
    /* The same to a fraction of a desktop pixel, which is where the pointer is drawn, so it moves as finely as the mouse. */
    private double pointerX;
    private double pointerY;
    /**
     * When a program was last started from this desktop, on the motion clock: what CDE's busy light blinks for and
     * what the working pointer shows while it lasts.
     */
    private double startedAt = Double.NEGATIVE_INFINITY;
    /**
     * How long the last start counts as under way, in milliseconds. A window here comes up the moment it is asked
     * for, where the real systems took a while to load the program, so a start is answered for as long as the
     * program's weight takes to load on this machine: a second to five.
     */
    private double startingMs;
    /** The window key of the program started last, whose icon a dock bounces while its start is under way. */
    private String startingKey = "";
    /** How fast this machine loads a program, as it last said; the reference pace until it has. */
    private double loadMbPerSecond = ProgramLoading.REFERENCE_MB_PER_SECOND;
    /** What drawing that takes all of its era's middle card takes of the machine's own, in thousandths. */
    private int drawingCost = GraphicsLoad.WHOLE;
    /** What the machine's system asks the player to choose from to force quit, its programs paused; empty for none. */
    private List<MemoryAskPayload.Asked> memoryAsk = List.of();
    /**
     * Whether the desktop has been put away. It can still come back: a recipe looked up over it takes the glass, and
     * the same desktop is shown again when the player is done reading.
     */
    private boolean away;

    /** Linux Mint's Update Manager, by the path it is installed under, whose shield the panel carries. */
    private static final String UPDATE_MANAGER = "update_manager";

    DesktopState(final DesktopSurface surface, final IHostAddress host, final IHostAddress monitorPos,
                 final ResourceLocation osId, final ResourceLocation desktopId, final int ramTotalMb,
                 final int ramReservedMb, @Nullable final Era era) {
        this.surface = surface;
        this.host = host;
        this.monitorPos = monitorPos;
        this.osId = osId;
        this.desktopId = desktopId;
        this.memory = new DesktopMemory(this, osId, era, windows, ramTotalMb, ramReservedMb);
        this.givenEra = era;
        this.layouts = new WindowLayouts(this, host);
        this.opener = new ProgramOpener(this, host, monitorPos, desktopId);
        this.chrome = OsRegistry.getDesktop(desktopId);
        this.catalogue = new DesktopLaunchers(this, host, monitorPos, desktopId, osId, chrome);
        // A desktop nobody registered is drawn as the first Frames edition, as its look is.
        this.panel = chrome != null ? chrome.panelStyle() : PanelStyle.FRAMES_95;
        final OsDef os = OsRegistry.getOs(osId);
        this.desktopDir = SystemLayout.desktopDirFor(os, os == null ? null : OsRegistry.kernelOf(os));
        this.server = ServerLook.of(osId);
        this.theme = server == null ? DesktopTheme.forDesktop(desktopId) : server.theme();
        this.prefs = new DesktopPrefs(this, desktopId);
    }

    /**
     * Readies the desktop for its first frame from what the machine is: its system, its desktop and its era. The
     * era's skin is resolved here rather than when the machine answers: the panel's placement follows the skin (a
     * period desktop panels at the bottom), so waiting would draw one frame with the panel on the wrong edge and then
     * jump.
     */
    void prepare() {
        prefs.rebuildSkin();
        catalogue.build();
        // Taken once: a desktop laid out again for a resized window keeps the veil it already has.
        if (surface.moves() && veil == SceneHandoff.Veil.NONE) {
            veil = SceneHandoff.take(monitorPos, motion);
        }
        if (away) {
            // The same desktop again: its programs listen to the machine once more, and ask what changed meanwhile.
            away = false;
            for (final DesktopWindow w : List.copyOf(wm.all())) {
                w.app().onRestored();
            }
        }
    }

    /**
     * Asks the machine for what the desktop shows: the sound, so the speaker on the panel says whether the system is
     * muted from the first frames, and the desktop folder's listing. The windows that were open when this machine's
     * monitor was last left are the machine's: they arrive with that listing, and the layouts restore them.
     */
    void askMachine() {
        volumePopup.requestState();
        requestDesktop();
    }

    /** Draws one frame of the desktop with the pointer at a desktop-local point. */
    void paint(final GuiGraphics g, final int lmx, final int lmy, final float partialTick) {
        paint(g, lmx, lmy, lmx, lmy, partialTick);
    }

    /**
     * The same, with the pointer drawn at ({@code px}, {@code py}), the point to a fraction of a desktop pixel that
     * ({@code lmx}, {@code lmy}) rounds down, so the drawn pointer moves as finely as the mouse.
     */
    void paint(final GuiGraphics g, final int lmx, final int lmy, final double px, final double py,
               final float partialTick) {
        this.pointerX = px;
        this.pointerY = py;
        layouts.pushIfChanged();
        /*
         * Keep the inventory slots glued to the window in front this frame (per frame, so a dragged window does not
         * leave its slots a tick behind).
         */
        band.sync();
        copies.sync();
        this.hoverX = lmx;
        this.hoverY = lmy;
        // Everything inside the windows (a progress bar, a terminal's cursor) moves the way this system moves.
        MotionScope.within(motion::ongoing, () -> painter.paint(g, lmx, lmy, partialTick));
    }

    /** The inventory slot under the pointer as the last frame found it, or null. */
    @Nullable
    Slot hoveredSlot() {
        return painter.hovered();
    }

    /** The system's touch keyboard, up on a touch monitor's glass while something takes typing. */
    TouchKeyboard touchKeyboard() {
        return touchKeyboard;
    }

    /**
     * Whether something on the desktop takes typing now: an icon being renamed, or the program of the window in front
     * with a field, a document or a prompt of its own taking it.
     */
    boolean takesTyping() {
        if (deskFiles.isRenaming()) {
            return true;
        }
        final DesktopWindow front = wm.focused();
        return front != null && front.app().takesTyping();
    }

    /** Where the pointer is drawn this frame, desktop-local, to a fraction of a pixel. */
    double pointerX() {
        return pointerX;
    }

    double pointerY() {
        return pointerY;
    }

    /**
     * The desktop is put away. Its explorers stop listening and the picture on its wall is let go, since nobody looks
     * at them; they come back when this desktop is restored. Only its own are told: a desktop drawn in a remote
     * session's window is put away while the one round it stays up. The layout goes back to the machine, and the
     * programs' insides stay in this client.
     */
    void putAway() {
        // A window still shrinking away is gone for good the moment nobody is looking.
        wm.settleClosing(Double.MAX_VALUE);
        for (final DesktopWindow w : wm.all()) {
            stopListening(w.app());
        }
        PixWallpaper.clear();
        layouts.keep();
        // Closed with the desktop, a question and a remote session are not found again if it is shown once more.
        wm.all().removeIf(w -> w.dialog() || w.app() instanceof RemoteSessionApp);
        // A desktop that is gone is told nothing more about what it asked the machine for.
        CodeFileReplies.forget(deskFiles);
        away = true;
    }

    /** What the desktop is drawn on. */
    DesktopSurface surface() {
        return surface;
    }

    /** How this desktop moves: its system's motion profile, less what its owner switched off. */
    DesktopMotion motion() {
        return motion;
    }

    /** The pointer this desktop draws over the glass. */
    DesktopPointers pointers() {
        return pointers;
    }

    /** Its machine's copies under way, as this desktop shows them. */
    CopyWindows copies() {
        return copies;
    }

    /** Whether a copy is under way on this desktop's machine. */
    boolean copying() {
        return DesktopCopies.copying(host);
    }

    /** Whether the program in front waits on the machine, which the pointer shows as busy. */
    boolean frontWaiting() {
        final DesktopWindow front = wm.front();
        return front != null && front.app().waiting();
    }

    /**
     * The program opened under {@code key} is being started from this desktop: its start is under way for as long as
     * its weight takes to load on this machine.
     */
    void programStarting(final String key) {
        this.startedAt = MotionClock.now();
        this.startingMs = ProgramLoading.startMillis(memory.windowRamMb(key), loadMbPerSecond);
        this.startingKey = key;
    }

    /** Whether a program's start is still under way. */
    boolean starting() {
        return MotionClock.now() - startedAt < startingMs;
    }

    /** The window key of the program whose start is under way; empty when none is. */
    String startingKey() {
        return starting() ? startingKey : "";
    }

    /** Whether CDE's busy light is lit this frame: blinking while a start is under way, dark the rest of the time. */
    boolean busyLit() {
        final double since = MotionClock.now() - startedAt;
        // A copy keeps it blinking for as long as it runs, CDE having no copy window to say so.
        final boolean busy = since < startingMs || copying();
        if (!busy) {
            return false;
        }
        // Held lit rather than blinking while motion is reduced.
        return MotionClock.reduced() || Rhythm.on(motion.ongoing(MotionKinds.BUSY), copying() ? MotionClock.now()
                : since);
    }

    /** The boot picture's colour still giving way to this desktop, or none. */
    SceneHandoff.Veil veil() {
        return veil;
    }

    /** The container that carries the player's inventory into a window, or null when the surface has none. */
    @Nullable
    DesktopMenu container() {
        return surface.container();
    }

    /** The stack on the player's cursor, or the empty stack when there is none or no container to carry it. */
    ItemStack carried() {
        final DesktopMenu menu = surface.container();
        return menu == null ? ItemStack.EMPTY : menu.getCarried();
    }

    /**
     * Whether this desktop wears its period chrome. Derived from the skin's form, which the era already decided, so
     * the panel and the windows can never disagree about which decade they are in.
     */
    boolean periodPanel() {
        return prefs.skin().form() == OsSkin.Form.KDE2 || prefs.skin().form() == OsSkin.Form.GNOME1;
    }

    /**
     * Whether this desktop wears the face KDE and GNOME had on Transition hardware, KDE 4's or GNOME 2's, which the
     * era decided through the skin as it does the period one.
     */
    boolean transitionPanel() {
        return prefs.skin().transitionForm();
    }

    /** Whether this is GNOME as the Transition had it: GNOME 2 with its two panels, or Sun's Java Desktop with one. */
    boolean clearlooks() {
        return prefs.skin().form() == OsSkin.Form.CLEARLOOKS;
    }

    /** Whether this is GNOME 2, whose two panels put its menus along the top and its windows along the foot. */
    boolean gnome2() {
        return clearlooks() && !javaDesktop();
    }

    /** Whether this is Sun's Java Desktop, the GNOME 2 Solarix shipped with everything on one panel along the foot. */
    boolean javaDesktop() {
        final OsDef system = OsRegistry.getOs(osId);
        return clearlooks() && system != null && system.platform() == Platform.SOLARIX
                && SolarixFamily.javaDesktop(system.familyRank());
    }

    /** Whether this is KDE 4, with its Plasma panel, its Kickoff and its Folder View. */
    boolean kde4() {
        return prefs.skin().form() == OsSkin.Form.OXYGEN;
    }

    /**
     * The icon set to draw programs with. A period desktop asks for its own artwork first and falls back to that
     * desktop's modern icons, so a Legacy KDE still looks like KDE even before period icons are drawn for it; a
     * Transition one draws the glossy set of its time, and Quince's Server and quinceOS draw Quince OS X's, as their
     * look says.
     */
    String icons() {
        if (transitionPanel() || quince() || is(PanelStyle.DROIDIX) || prefs.skin().unixInk() != null) {
            return prefs.skin().iconSet();
        }
        return periodPanel() ? desktopId.getPath() + ProgramIcons.PERIOD_SUFFIX : desktopId.getPath();
    }

    Font textFont() {
        return Minecraft.getInstance().font;
    }

    DesktopTheme themeColours() {
        return prefs.skin().unixInk() == null ? theme : prefs.unixTheme();
    }

    /** How the owner chose this desktop should look, the skin that dresses it, its clock and its era. */
    DesktopPrefs prefs() {
        return prefs;
    }

    /** Everything this desktop can start, in the order its menus list it. */
    List<Launcher> launcherList() {
        return catalogue.all();
    }

    /**
     * What the wallpaper wears as icons, before the files of the desktop folder: the trash first of all, on every
     * desktop but CDE, and then the programs. The menus list the programs alone, as the desktops' menus did.
     */
    List<Launcher> deskIcons() {
        return catalogue.icons();
    }

    /** The style this desktop is drawn in, which decides the look and the words of what opens on it. */
    PanelStyle panelStyle() {
        return panel;
    }

    /** Whether anything is in the trash, which is the picture its icon and its Front Panel control wear. */
    boolean trashFull() {
        return trash.full();
    }

    /** Whether the icon in that slot of the wallpaper is the trash's. */
    boolean isTrashIcon(final int slot) {
        final List<Launcher> icons = catalogue.icons();
        return slot >= 0 && slot < icons.size() && trash.is(icons.get(slot));
    }

    /** Opens the trash, or brings its window forward. */
    void openTrash() {
        trash.open();
    }

    /** Where this desktop sits on the surface, how big it draws, and the work area its panel leaves. */
    DesktopViewport view() {
        return view;
    }

    /** The launcher the panel opens, and whether it is open. */
    StartMenus start() {
        return start;
    }

    AeroSuperbar aeroSuperbar() {
        return aeroSuperbar;
    }

    MetroTaskbar metroTaskbar() {
        return metroTaskbar;
    }

    ActionCenter actionCenter() {
        return actionCenter;
    }

    TaskView taskView() {
        return taskView;
    }

    /** The wallpaper's right-click menu, which a program listed in a launcher also answers the right button with. */
    DeskMenu deskMenu() {
        return deskMenu;
    }

    /** Where the pointer is, on the desktop. */
    int hoverX() {
        return hoverX;
    }

    int hoverY() {
        return hoverY;
    }

    /** Whether the pointer is inside that rectangle, which is what decides a highlight. */
    boolean hoverIn(final int x, final int y, final int w, final int h) {
        return hoverX >= x && hoverX < x + w && hoverY >= y && hoverY < y + h;
    }

    /** Whether the pointer is below a line and between two columns, for a footer that has no fixed height. */
    boolean hoverBelowRight(final int top, final int left, final int right) {
        return hoverY >= top && hoverX >= left && hoverX < right;
    }

    /** Whether the pointer is past both edges, for a corner that runs to the end of the screen. */
    boolean hoverBeyond(final int minX, final int minY) {
        return hoverX >= minX && hoverY >= minY;
    }

    /**
     * Whether a light tone reads on a panel whose text is this colour.
     *
     * <p>A panel that writes in a pale colour is a dark band, so what sits on it has to be pale too. This is the
     * quick integer brightness rather than the proper contrast measure: it is deciding between two fixed palettes,
     * not checking whether text is readable.
     */
    boolean lightOn(final int textColor) {
        return luminance(textColor) > 140;
    }

    /** The window manager: the windows, back to front, and the workspace that is up. */
    DesktopWindows wm() {
        return wm;
    }

    /** Which of the desktop's workspaces is up, counted from nought. */
    int workspace() {
        return wm.workspace();
    }

    /**
     * Puts another workspace up. Only what belongs there is drawn and answers the pointer from then on; the rest
     * stay exactly as they were left, and the machine is told, so the next person to look finds the same workspace
     * up with the same windows on it.
     */
    void switchWorkspace(final int workspace) {
        if (!hasWorkspaces()) {
            return;
        }
        wm.setWorkspace(WorkspaceSet.clampIndex(workspace));
        cdeWindowMenu.close();
        start.close();
    }

    /**
     * Whether this desktop has workspaces at all; one that does not keeps everything on the first. CDE has its four
     * in the Front Panel, KDE 4 its pager and GNOME 2 its switcher on the foot panel, as Plasma and GNOME after them
     * have theirs on the panel and in the Overview, and Droidix its desks over every window at once.
     */
    boolean hasWorkspaces() {
        return is(PanelStyle.CDE) || is(PanelStyle.CTWM) || is(PanelStyle.DROIDIX) || transitionPanel()
                || unixShell.active() && !is(PanelStyle.CINNAMON);
    }

    /** The arrow at the head of a Front Panel control was pressed: its subpanel comes up, or goes back down. */
    void toggleSubpanel(final CdeFrontPanelLayout.Control control) {
        cdeLaunchers.toggle(control);
    }

    boolean subpanelOpen(final CdeFrontPanelLayout.Control control) {
        return cdeLaunchers.isOpen(control);
    }

    /** Where this system keeps what is on the desktop, and the home that folder stands in. */
    String desktopDirectory() {
        return desktopDir;
    }

    String homeDir() {
        final int slash = desktopDir.lastIndexOf('/');
        return slash <= 0 ? desktopDir : desktopDir.substring(0, slash);
    }

    /** Takes the removable media a listing names, which are the machine's whichever folder was listed. */
    void takeVolumes(final DiskFilesPayload payload) {
        media.clear();
        final List<DiskFilesPayload.WireVolume> mounted = new ArrayList<>();
        for (final DiskFilesPayload.WireVolume volume : payload.volumes()) {
            // A drive with nothing in it is no medium of the desktop's: only a Frames My Computer shows it.
            if (volume.noMedium()) {
                continue;
            }
            if (volume.removable()) {
                media.add(volume);
            }
            if (!volume.key().isEmpty() && !volume.key().startsWith("net:")) {
                mounted.add(volume);
            }
        }
        // Quince's desktops show every mounted volume beside the startup disk, so a change of them redraws the icons.
        if (quince() && !mounted.equals(volumes)) {
            volumes.clear();
            volumes.addAll(mounted);
            catalogue.rebuildIcons();
        }
    }

    /** Every volume mounted besides the system disk and the network, as the machine last said. */
    List<DiskFilesPayload.WireVolume> volumes() {
        return volumes;
    }

    /** Asks the machine which media are in its drives, which a listing of its root says. */
    void askForMedia() {
        PacketDistributor.sendToServer(new RequestDiskFilesPayload(host, ""));
    }

    /** The media in the machine's drives as it last said, each opened in a file manager at its root. */
    List<DiskFilesPayload.WireVolume> media() {
        return media;
    }

    /** How the desktop opens things: programs, files, and the windows the machine's own programs have. */
    ProgramOpener opener() {
        return opener;
    }

    /** Whether the host computer is on a data network right now, as its block entity tells the client. */
    boolean onNetwork() {
        return hostNetworked(host);
    }

    /** Whether the host has a Wi-Fi card, which makes its network icon the Wi-Fi's and opens its picker. */
    boolean hasWifiCard() {
        if (exampleWifi) {
            return true;
        }
        final AbstractComputerBlockEntity computer = hostComputer();
        return computer != null && computer.clientWifiCard();
    }

    /** How strong the host's Wi-Fi is, in whole percent, as its block entity tells the client; -1 off Wi-Fi. */
    int wifiSignal() {
        if (exampleWifi) {
            return exampleSignal;
        }
        final AbstractComputerBlockEntity computer = hostComputer();
        return computer == null ? -1 : computer.clientWifiSignal();
    }

    /** Whether the host's Wi-Fi radio is on. */
    boolean wifiRadio() {
        if (exampleWifi) {
            return true;
        }
        final AbstractComputerBlockEntity computer = hostComputer();
        return computer != null && computer.clientWifiRadio();
    }

    /**
     * Shows the Wi-Fi picker open on {@code networks}, as a manual pictures it: the machine has a card with its radio
     * on, it is on the network among them marked connected, and the picker stands at {@code stage} with
     * {@code picked} opened and {@code typed} in its password, asking the machine nothing.
     */
    void showWifiExample(final List<WifiInReach> networks, final String picked, final WifiPopup.Stage stage,
                         final String typed) {
        exampleWifi = true;
        exampleSignal = networks.stream().filter(WifiInReach::connected).mapToInt(WifiInReach::signal).findFirst()
                .orElse(-1);
        wifiPopup.showExample(networks, picked, stage, typed);
    }

    /** The era the machine was handed in with, for a desktop with no machine in the world to ask; null for none. */
    @Nullable
    Era givenEra() {
        return givenEra;
    }

    /** The machine's memory as the desktop weighs it, for the meter and its tooltip. */
    DesktopMemory memory() {
        return memory;
    }

    /** What the desktop tells the player: its dialogs and its balloons. */
    DesktopNotices notices() {
        return notices;
    }

    /**
     * Whether the system goes without {@code role}, a file of its own having been deleted: its shell takes the
     * taskbar and the icons with it, its wallpaper the background, its pointers the pointer set.
     */
    boolean lacks(final SystemTree.Role role) {
        return missingRoles.contains(role.name().toLowerCase(Locale.ROOT));
    }

    /** What drawing that takes all of its era's middle card takes of the machine's own, in thousandths. */
    int drawingCost() {
        return drawingCost;
    }

    /** Whether the executable of the program {@code id} was deleted, so the program no longer opens. */
    boolean programGone(final ResourceLocation id) {
        return missingPrograms.contains(id.toString());
    }

    /** Why the machine cannot run the program a window of {@code key} is of, or null when it can. */
    @Nullable
    Text unfit(final String key) {
        final ProgramSpec spec = WindowKeys.program(key);
        return spec == null ? null : unfit.get(spec.id().getPath());
    }

    /** Whether the machine's copy of {@code program} was set up with that part. */
    boolean hasPart(final String program, final String part) {
        return !leftOut.contains(DesktopFilesPayload.part(program, part));
    }

    /** What the family of the system the desktop runs on is called: Frames, Linux, Quince. */
    String systemFamilyName() {
        final OsDef os = OsRegistry.getOs(osId);
        return os == null ? "" : os.platform().label();
    }

    /** The dialog that shuts the machine down, restarts it or logs off. */
    PowerDialog power() {
        return power;
    }

    /** The notification corner, which every panel draws at its right end. */
    PanelTray tray() {
        return tray;
    }

    /** The machine this desktop runs on. */
    IHostAddress host() {
        return host;
    }

    /** Whether the system's sound is muted, which the speaker on the panel shows. */
    boolean soundMuted() {
        return volumePopup.muted();
    }

    /** What the panel's tip says on the speaker: the volume, or that the sound is muted. */
    String volumeTip() {
        return volumePopup.tip();
    }

    /** Where the system's sound goes, as the machine last said or the player last set. */
    SoundOutput soundOutput() {
        return volumePopup.output();
    }

    /** Sets the system's sound all at once, the way a dialog with an OK button does. */
    void applySound(final int volume, final boolean muted, final SoundOutput output) {
        volumePopup.apply(volume, muted, output);
    }

    /** What a Frames server wears over the desktop it shares with another edition, or null on any other system. */
    @Nullable
    ServerLook serverLook() {
        return server;
    }

    /** Whether its panel is Frames XP's blue one: XP's own desktop does, and the server that shares it does not. */
    boolean lunaPanel() {
        return is(PanelStyle.FRAMES_XP) && server == null;
    }

    /** Whether this desktop is drawn in that style, which decides what its panel and launcher look like. */
    boolean isPanel(final PanelStyle style) {
        return is(style);
    }

    /** The programs on the panel, their pins, where their buttons sit, and a program's own menu. */
    TaskbarModel taskbar() {
        return taskbar;
    }

    /** What this desktop can start, and the lookups the desktop makes of it. */
    DesktopLaunchers catalogue() {
        return catalogue;
    }

    /** The flyout that lists one program's windows over its button on the panel. */
    TaskPopup taskPopup() {
        return taskPopup;
    }

    /** The files and folders of the desktop folder, which are drawn as icons after the launchers. */
    List<DiskFilesPayload.WireFile> deskFiles() {
        return desktopItems;
    }

    /** Making, renaming and deleting the things that live on the desktop. */
    DeskFiles fileActions() {
        return deskFiles;
    }

    /** The trash as the desktop has it, whose icon has a menu of its own. */
    DeskTrash trash() {
        return trash;
    }

    /** The programs this machine has installed, by id path. */
    List<String> installedPrograms() {
        return catalogue.installed();
    }

    /** An icon or a file being dragged across the wallpaper, and the rubber band swept over it. */
    DesktopDrags drags() {
        return drags;
    }

    /** The player's inventory, laid over the window in front when its program has an inventory zone. */
    InventoryBand band() {
        return band;
    }

    /** The volume control the speaker on the panel opens. */
    VolumePopup volume() {
        return volumePopup;
    }

    /** What a notebook's battery on the panel opens. */
    BatteryPane battery() {
        return batteryPane;
    }

    /** The Wi-Fi picker the network icon on the panel opens. */
    WifiPopup wifi() {
        return wifiPopup;
    }

    /** The panel's own menu. */
    PanelMenu panelMenu() {
        return panelMenu;
    }

    WinXMenu winX() {
        return winX;
    }

    /** The greeter over the desktop, put up when the machine sent one for this desktop. */
    GreeterOverlay greeter() {
        if (!greeter.active()) {
            final var waiting = Greeters.take(hostPos());
            if (waiting != null) {
                greeter.open(waiting);
            }
        }
        return greeter;
    }

    /** CDE's Front Panel, the subpanels that rise out of it, a window's menu and the icons of windows put away. */
    CdePanels cdePanels() {
        return cdePanels;
    }

    CdeLaunchers cdeLaunchers() {
        return cdeLaunchers;
    }

    CdeWindowMenu cdeWindowMenu() {
        return cdeWindowMenu;
    }

    CdeWindowIcons cdeWindowIcons() {
        return cdeWindowIcons;
    }

    /** The monitor this desktop is shown on. */
    IHostAddress monitorPos() {
        return monitorPos;
    }

    /** The desktop environment drawn: the system's own (Frames) or the Linux one installed. */
    ResourceLocation desktopId() {
        return desktopId;
    }

    /** The bars the Frames systems and the Linux desktops put their programs on. */
    FramesPanels framesPanels() {
        return framesPanels;
    }

    LinuxPanels linuxPanels() {
        return linuxPanels;
    }

    TransitionPanels transitionPanels() {
        return transitionPanels;
    }

    Kickoff4Menu kickoff4() {
        return kickoff4;
    }

    /** The icons on the wallpaper: where each one sits, what it looks like, and which ones are picked. */
    DesktopIcons iconGrid() {
        return iconGrid;
    }

    /** The desktop file being renamed in place and what has been typed so far, or -1 and empty. */
    int renamingIcon() {
        return deskFiles.renaming();
    }

    String renameText() {
        return deskFiles.typedName();
    }

    /** The computer this desktop belongs to, and the folder its icons come from. */
    IHostAddress hostPos() {
        return host;
    }

    String deskDir() {
        return desktopDir;
    }

    /**
     * Whether what is kept on the desktop is laid out from the right edge. CDE did that, and here it also leaves the
     * top left to the icons of the windows that were put away.
     */
    boolean objectsStandRight() {
        return is(PanelStyle.CDE) || is(PanelStyle.DROIDIX) || quince();
    }

    /** Whether this is one of Quince's desktops, with the menu bar along the top and, from Quince OS X, the Dock. */
    boolean quince() {
        return is(PanelStyle.QUINCE_CLASSIC) || is(PanelStyle.QUINCE_X);
    }

    QuinceShell quinceShell() {
        return quinceShell;
    }

    /** The desktop a player wrote that this is, or null when it is one of the mod's. */
    @Nullable
    PlayerDesktop player() {
        return is(PanelStyle.PLAYER) ? PlayerSystems.knownDesktop(desktopId) : null;
    }

    DroidixShell droidixShell() {
        return droidixShell;
    }

    /** Shows a part of the panel out, for a picture of the desktop: see {@link OffscreenDesktop#showShell}. */
    void showShellExample(final String part, final String typed) {
        if (!unixShell.show(part)) {
            start.toggle();
        }
        for (int i = 0; i < typed.length(); i++) {
            start.type(typed.charAt(i));
        }
    }

    /** The shell of GNOME, KDE Plasma and Cinnamon from the Standard on, active only on those. */
    UnixShell unixShell() {
        return unixShell;
    }

    ChromoShell chromoShell() {
        return chromoShell;
    }

    OpenLookShell openLookShell() {
        return openLookShell;
    }

    CtwmShell ctwmShell() {
        return ctwmShell;
    }

    PlayerShell playerShell() {
        return playerShell;
    }

    /** The memory blocks a classic Quince system opens programs in, by program id path, as the machine keeps them. */
    Map<String, QuincePartitions.Partition> partitions() {
        return partitions;
    }

    /** A program's Get Info set its block: kept here at once, and told to the machine, which keeps it. */
    void setPartition(final String program, final QuincePartitions.Partition partition) {
        partitions.put(program, partition);
        PacketDistributor.sendToServer(new PartitionPayload(host, program, partition.minimumMb(),
                partition.preferredMb()));
    }

    /** Puts away the launcher and the window menu, as switching workspaces or opening a bar's menu does. */
    void closeMenus() {
        cdeWindowMenu.close();
        start.close();
    }

    /**
     * Whether a launcher, a menu or a dialog is up. The popup gives way to all of them: it is the one thing on the
     * panel that opens by itself, so it must never sit over something the player asked for.
     */
    boolean menuOrDialogOpen() {
        return start.isOpen() || panelMenu.isOpen() || winX.isOpen() || taskbar.menu().isOpen()
                || cdeWindowMenu.isOpen() || actionCenter.isOpen() || taskView.isOpen() || notices.popupUp()
                || power.isOpen() || quinceShell.menuOpen() || wifiPopup.isOpen() || chromoShell.open()
                || unixShell.pane() != UnixShell.Pane.NOTHING;
    }

    /** The program whose windows the panel's popup is showing, or null while none is up. */
    @Nullable
    String openTaskPopup() {
        return taskPopup.key();
    }

    /**
     * The version this machine has a package installed at, by its id or its id's path, or empty when it keeps no
     * record of one.
     */
    String packageVersion(final String programId) {
        final int colon = programId.indexOf(':');
        return packageVersions.getOrDefault(colon < 0 ? programId : programId.substring(colon + 1), "");
    }

    /**
     * How many updates the Mirror has for the machine, which Linux Mint's Update Manager shows its shield on the panel
     * for: the same count {@code apt upgrade} would bring up, the packages players published among them.
     */
    int updatesWaiting() {
        return updatesWaiting;
    }

    /** Takes what the Mirror has newer for the machine, which the shield on the panel is shown for. */
    void takeUpdates(final UpdatePayloads.Listing listing) {
        updatesWaiting = listing.reachable() ? listing.rows().size() : 0;
    }

    /**
     * Whether the panel carries the Update Manager's shield: where Linux Mint's Update Manager is installed, while
     * there are updates to install.
     */
    boolean showsUpdateShield() {
        return installedPrograms().contains(UPDATE_MANAGER) && updatesWaiting() > 0;
    }

    /** The name people gave this computer, whole; empty when nobody named it. */
    String computerName() {
        return computerName == null ? "" : computerName;
    }

    /** The name this machine shows for whoever is at it: the computer's name, or a generic label. */
    String accountLabel() {
        return computerName == null || computerName.isBlank() ? GameText.resolve(DesktopTexts.LOCAL_ACCOUNT)
                : shorten(computerName, 22);
    }

    /** The text cut to {@code max} characters, with dots where it was cut; nothing where there is room for none. */
    String shorten(final String text, final int max) {
        if (max <= 0) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max - 1) + "...";
    }

    /** A thin one-pixel rectangle outline, as the Frames 11 Start panel draws its boxes. */
    void drawOutline(final GuiGraphics g, final int x, final int y, final int w, final int h, final int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    /** The name of the system the desktop is on, which more than one may share. */
    String systemName() {
        final OsDef os = OsRegistry.getOs(osId);
        return os != null ? os.displayName() : deskName();
    }

    /** The desktop's own name, which a launcher carries up its side band. */
    String deskName() {
        return chrome != null ? chrome.displayName() : desktopId.getPath();
    }

    /** The icon a window key or a launcher key is drawn with, for a panel entry or a row; the generic one if none. */
    ResourceLocation programIdFor(final String key) {
        final Launcher launcher = catalogue.byKey(key);
        if (launcher != null) {
            return launcher.programId();
        }
        if (WindowKeys.TRASH.equals(key)) {
            return trash.icon();
        }
        // A window whose program has no launcher (the Task Manager) still shows its own icon on the panel.
        final ProgramSpec spec = WindowKeys.program(key);
        if (spec != null) {
            return spec.id();
        }
        // A window no program answers to (a setup, the welcome, a player's own program) wears the one it asks for.
        for (final DesktopWindow w : windows) {
            if (w.appKey().equals(key) && w.app().iconId() != null) {
                return w.app().iconId();
            }
        }
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "generic");
    }

    /** Leaves the desktop without touching the machine, which is what logging off is. */
    void leaveDesktop() {
        surface.leave();
    }

    /** A Linux desktop environment (bottom-panel KDE/Cinnamon or top-bar GNOME), as opposed to a Frames edition. */
    boolean linuxDesktop() {
        return is(PanelStyle.KDE) || is(PanelStyle.GNOME) || is(PanelStyle.CINNAMON);
    }

    /**
     * A rectangle an app drew, as it lands on the screen.
     *
     * <p>The desktop is drawn at a scale of its own, so a rectangle in an app's coordinates is not where it appears:
     * it moves with the glass and shrinks with it. Anything outside the desktop that has to line up with something
     * inside it asks here, rather than adding the corner and forgetting the scale, which lands the shape low, right
     * and too big.
     */
    Rect2i onScreen(final int x, final int y, final int w, final int h) {
        return new Rect2i(view.screenX(x), view.screenY(y),
                (int) Math.round(w * view.scale()), (int) Math.round(h * view.scale()));
    }

    /** What a window is called on this desktop, on its title bar and wherever the panel lists it. */
    String titleOf(final DesktopWindow w) {
        return w.titleOn(chrome);
    }

    List<String> launcherLabels() {
        return catalogue.labels();
    }

    /** Whether {@code app} runs in the front (focused) window; what a recipe viewer's drop or transfer targets. */
    boolean isFront(final IDesktopApp app) {
        final DesktopWindow front = wm.front();
        return front != null && front.app() == app;
    }

    /**
     * Every window of a program (its dialogs aside), front-most last, since a program may be open more than once.
     * The program is named by its window key or by the label it reads as here.
     */
    List<DesktopWindow> windowsFor(final String label) {
        final List<DesktopWindow> out = new ArrayList<>();
        final String key = keyFor(label);
        for (final DesktopWindow w : windows) {
            if (!w.dialog() && w.appKey().equals(key)) {
                out.add(w);
            }
        }
        return out;
    }

    /** The oldest window of a program, named by its window key or by the label it reads as here; or null. */
    @Nullable
    DesktopWindow windowFor(final String label) {
        final String key = keyFor(label);
        for (final DesktopWindow w : windows) {
            if (!w.dialog() && w.appKey().equals(key)) {
                return w;
            }
        }
        return null;
    }

    /** Whether a window of that key is up on this desktop, its dialogs aside. */
    boolean windowOpen(final String key) {
        for (final DesktopWindow w : windows) {
            if (!w.dialog() && w.appKey().equals(key)) {
                return true;
            }
        }
        return false;
    }

    /**
     * The window key a request or a test names: a key as it is, or else the label a launcher or an open window reads
     * as on this desktop, or else the name the program's file goes by on the disk. A player who types a program's name
     * at a shell asks this way, and so does a program's bundle opened in the file manager; so do the tests, which
     * name what they click by what it says.
     */
    String keyFor(final String asked) {
        if (catalogue.byKey(asked) != null) {
            return asked;
        }
        for (final DesktopWindow w : windows) {
            if (w.appKey().equals(asked)) {
                return asked;
            }
        }
        final Launcher labelled = catalogue.byLabel(asked);
        if (labelled != null) {
            return labelled.key();
        }
        for (final DesktopWindow w : windows) {
            if (nameOf(w.appKey()).equals(asked)) {
                return w.appKey();
            }
        }
        final Launcher onDisk = catalogue.byDiskName(asked);
        return onDisk != null ? onDisk.key() : asked;
    }

    /**
     * What a window key reads as on this desktop: the label of the launcher that opens it, else the name this desktop
     * gives its program, else what its window calls itself, else the key.
     */
    String nameOf(final String key) {
        final Launcher launcher = catalogue.byKey(key);
        if (launcher != null) {
            return launcher.label();
        }
        if (WindowKeys.TRASH.equals(key)) {
            return trash.title();
        }
        final ProgramSpec spec = WindowKeys.program(key);
        if (spec != null) {
            return catalogue.labelOf(spec);
        }
        for (final DesktopWindow w : windows) {
            if (w.appKey().equals(key)) {
                return w.app().title();
            }
        }
        return key;
    }

    /**
     * Outer bounds of the framed monitor window (the bezel plus its chin), in screen coordinates. Integrations that
     * place a side panel next to the desktop (the JEI ingredient list) read this so the panel sits beside the monitor
     * rather than over it.
     */
    MonitorFrameStyle.Geometry frameBounds() {
        return frameAt(view.top());
    }

    /** The frame round the glass were its top edge at {@code glassTop}, the screen's y. */
    MonitorFrameStyle.Geometry frameAt(final int glassTop) {
        // The frame wraps the glass as it is on the screen, whatever the desktop inside it is scaled to.
        return MonitorFrame.boundsOf(view.left(), glassTop, view.glassWidth(), view.glassHeight(), prefs.era(),
                monitorPos);
    }

    /** The platform the installed system stands on, Frames as the safe default for a machine with no system. */
    Platform platform() {
        final OsDef os = OsRegistry.getOs(osId);
        return os != null ? os.platform() : Platform.FRAMES;
    }

    /**
     * The id of the wallpaper actually hanging on the desktop: the player's own choice when they made one, else
     * whatever the desktop ships with on the platform it runs on (FreeBSD's own picture there, the usual one
     * everywhere else).
     */
    String wallpaperId() {
        return WallpaperPainter.of(this, prefs.wallpaper()).id();
    }

    /** The system the desktop is up on, which may hang a picture of its own on it. */
    ResourceLocation osId() {
        return osId;
    }

    /**
     * Hangs a picture on this desktop's wall. The choice goes to the machine like any other setting, so it is
     * remembered with the computer rather than with the client looking at it, and every screen of that machine shows
     * it.
     */
    void hangPicture(final String path) {
        final String choice = PixWallpaper.choiceFor(path);
        prefs.setWallpaper(choice);
        PacketDistributor.sendToServer(new SetSettingPayload(host, "wallpaper", choice));
    }

    /** Applies a change made in the Settings program at once, without waiting for the next desktop listing. */
    void applyLivePrefs(final int accent, final int brightness, final boolean clock12h, final String wallpaper,
                        final boolean taskbarCentered, final boolean darkMode, final int scale) {
        view.setScalePercent(scale);
        prefs.apply(accent, brightness, clock12h, wallpaper, taskbarCentered, darkMode);
        refit();
    }

    /** The desktop has another size, of its scale or of the monitors it is on: no window is left past its edges. */
    void refit() {
        layouts.refit();
    }

    /** Requests the desktop folder's files so they can be drawn as background icons. */
    void requestDesktop() {
        PacketDistributor.sendToServer(new RequestDesktopFilesPayload(host));
    }

    /**
     * Restores the windows the machine has open, once, when the server hands them over. Later refreshes of the
     * desktop listing send the same payload again and must not open everything a second time.
     */
    void takeWindows(final DesktopWindowsPayload payload) {
        layouts.apply(payload);
    }

    /** Takes what somebody at the machine did in one of its windows. */
    void takeChanges(final WindowChangesPayload payload) {
        layouts.take(payload);
    }

    /** That the player just did something at the desktop: a key, a click, a turn of the wheel. */
    void touched() {
        layouts.touched();
    }

    /**
     * The machine's system ran out of memory and asks what to force quit, its programs paused; an empty list takes the
     * question down (computers/docs/design/quince.md).
     */
    void memoryAsked(final List<MemoryAskPayload.Asked> programs) {
        this.memoryAsk = List.copyOf(programs);
        // The question is a window of its own while it stands, and goes once the machine has room again.
        final DesktopWindow asking = windowFor(QuinceMemoryApp.KEY);
        if (programs.isEmpty()) {
            if (asking != null) {
                wm.close(asking);
            }
        } else if (asking == null) {
            wm.open(QuinceMemoryApp.KEY, new QuinceMemoryApp(this));
        }
    }

    /** What the machine's system asks the player to choose from to force quit; empty when it asks nothing. */
    List<MemoryAskPayload.Asked> memoryAsk() {
        return this.memoryAsk;
    }

    /**
     * Closes the windows the machine ended, the latest of each key once for each time it is named; when its kernel
     * ended them for their memory, says so in a balloon naming the programs that went. A window already closed here is
     * passed over.
     */
    void memoryKilled(final List<String> keys, final boolean outOfMemory) {
        final List<String> names = new ArrayList<>();
        for (final String key : keys) {
            final List<DesktopWindow> all = wm.all();
            for (int i = all.size() - 1; i >= 0; i--) {
                final DesktopWindow w = all.get(i);
                if (!w.dialog() && w.appKey().equals(key)) {
                    wm.close(w);
                    if (!names.contains(nameOf(key))) {
                        names.add(nameOf(key));
                    }
                    break;
                }
            }
        }
        if (outOfMemory && !names.isEmpty()) {
            notices.showBalloon(GameText.resolve(DesktopTexts.OUT_OF_MEMORY), GameText.resolve(
                    (names.size() == 1 ? DesktopTexts.OUT_OF_MEMORY_CLOSED : DesktopTexts.OUT_OF_MEMORY_CLOSED_MANY)
                            .with(String.join(", ", names))));
        }
    }

    /**
     * Shows the windows the machine has open, and over them those the players' own programs have, as a monitor's face
     * does, telling the machine nothing back.
     */
    void mirrorWindows(final List<OpenWindow> windows, final int workspace, final List<UiWindowPayload> programs) {
        layouts.mirror(windows, workspace);
        for (final UiWindowPayload program : programs) {
            final SigmaWindowApp app = new SigmaWindowApp(host, program);
            app.applySkin(prefs.skin());
            wm.stand(app.key(), app);
        }
    }

    /** A disc's setup that asks before it copies: its window opens in place of one left asking. */
    void takeSetupOffer(final SetupOfferPayload payload) {
        final DesktopWindow asked = windowFor(SetupWizardApp.KEY);
        if (asked != null) {
            wm.close(asked);
        }
        final SetupWizardApp wizard = new SetupWizardApp(payload, desktopId);
        wizard.applySkin(prefs.skin());
        wm.open(SetupWizardApp.KEY, wizard);
    }

    /**
     * A machine saying how the program it is setting up is going. The desktop opens its Setup window on the first
     * word and hands it every one after, so the window is a view of the machine's job: two players at two monitors
     * of one machine see the same bar, and a desktop opened halfway through picks it up where it is.
     */
    void takeSetup(final SetupProgressPayload payload) {
        final DesktopWindow asked = windowFor(SetupWizardApp.KEY);
        // The setup the player chose the parts in shows its own copy.
        if (asked != null && asked.app() instanceof SetupWizardApp wizard && wizard.accept(payload)) {
            if (payload.state() == SetupProgressPayload.STATE_DONE) {
                requestDesktop();
                FilesApps.refreshAll();
            }
            return;
        }
        final DesktopWindow open = windowFor(SetupApp.KEY);
        final SetupApp app;
        if (open != null && open.app() instanceof SetupApp existing) {
            app = existing;
        } else {
            app = new SetupApp(host, desktopId.getPath());
            wm.open(SetupApp.KEY, app);
        }
        app.accept(payload);
        if (payload.state() == SetupProgressPayload.STATE_DONE) {
            // The launcher appears, or goes, the moment the job is done.
            requestDesktop();
            FilesApps.refreshAll();
        }
    }

    /** Takes a listing of the desktop folder, and with it how the machine says the desktop should look. */
    void takeDesktop(final DesktopFilesPayload payload) {
        desktopItems.clear();
        desktopItems.addAll(payload.files());
        computerName = payload.computerName();
        packageVersions = payload.versions();
        missingRoles = Set.copyOf(payload.missingRoles());
        missingPrograms = Set.copyOf(payload.missingPrograms());
        leftOut = Set.copyOf(payload.leftOut());
        final Map<String, Text> cannot = new HashMap<>();
        payload.unfit().forEach(one -> cannot.put(one.program(), one.why()));
        unfit = Map.copyOf(cannot);
        loadMbPerSecond = payload.loadMbPerSecond();
        drawingCost = payload.drawingCost();
        partitions.clear();
        for (final DesktopFilesPayload.WirePartition one : payload.partitions()) {
            partitions.put(one.program(), new QuincePartitions.Partition(one.minimumMb(), one.preferredMb()));
        }
        view.setScalePercent(payload.prefs().scale());
        // The look the machine keeps goes in first, so the skin the choices rebuild is drawn from it.
        if (is(PanelStyle.DROIDIX)) {
            prefs.takeDroidixStyle(DroidixStyle.parse(payload.look()));
        } else if (is(PanelStyle.GNOME) || is(PanelStyle.KDE) || is(PanelStyle.CINNAMON)) {
            prefs.takeUnixStyle(UnixStyle.parse(payload.look()));
        } else {
            prefs.takeCdeStyle(CdeStyle.parse(payload.look()));
        }
        prefs.apply(payload.prefs().accent(), payload.prefs().brightness(), payload.prefs().clock12h(),
                payload.wallpaper(), payload.prefs().taskbarCentered(), payload.prefs().darkMode());
        prefs.takeEffects(payload.prefs().effects());
        taskbar.takePinned(payload.pinned());
        start.takeTiles(payload.startTiles());
        opener.takeDefaults(payload.defaultApps());
        iconGrid.pinnedCells().clear();
        for (final DesktopFilesPayload.WireIconCell cell : payload.iconCells()) {
            iconGrid.pinnedCells().put(cell.key(), cell.cell());
        }
        // A program installed or removed while the desktop is up gets or loses its launcher at once.
        final boolean programsChanged = catalogue.take(payload.programs(), payload.community());
        // Where Linux Mint's Update Manager is installed, the panel shows its shield while the Mirror has updates.
        if (installedPrograms().contains(UPDATE_MANAGER)) {
            PacketDistributor.sendToServer(new UpdatePayloads.Ask(host));
        } else {
            updatesWaiting = 0;
        }
        memory.takeSourceBuilt(payload.sourceBuilt());
        // The trash's picture changes with what is in it, and the icons are made again when it does.
        final boolean trashChanged = trash.setFull(payload.trashFull());
        if (programsChanged) {
            catalogue.build();
        } else if (trashChanged) {
            catalogue.rebuildIcons();
        }
        // What the player is naming or dragging stays that file, wherever the new listing has it.
        deskFiles.followListing();
        drags.followListing();
        // Enter rename on a freshly created item once it appears in the listing.
        deskFiles.takePendingRename();
    }

    /** Opens an icon slot: a launcher starts its program; a desktop file/folder opens or navigates. */
    void openSlot(final int slot) {
        if (slot < catalogue.icons().size()) {
            final Launcher launcher = catalogue.icons().get(slot);
            if (trash.is(launcher)) {
                trash.open();
            } else {
                opener.run(launcher);
            }
            return;
        }
        final int di = slot - catalogue.icons().size();
        if (di < 0 || di >= desktopItems.size()) {
            return;
        }
        final DiskFilesPayload.WireFile f = desktopItems.get(di);
        if (f.directory()) {
            opener.openFolder(f.path());
            return;
        }
        opener.openFile(f.path());
    }

    /** Whether a desktop-local point is on the bottom panel's Start button. */
    boolean startButtonHit(final double mx, final double my, final int tbY) {
        // KDE 4's launcher is its round orb; GNOME 2 opens its menus from the top panel and has none at the foot.
        if (transitionPanel()) {
            return transitionPanels.startHit(mx, my, tbY);
        }
        return switch (panel) {
            case FRAMES_7 -> aeroSuperbar.startHit(mx, my, tbY);
            case FRAMES_10 -> metroTaskbar.startHit(mx, my, tbY);
            default -> framesPanels.startButtonHit(mx, my, tbY);
        };
    }

    /**
     * Tells the machine what the power dialog chose. One going down, restarting or logged off ends its session, and
     * the desktop closing after this must not hand its windows back to it; one that stands by, or is left to another
     * person, keeps them.
     */
    void cyclePower(final int action) {
        if (action != MachinePowerPayload.ACTION_STAND_BY && action != MachinePowerPayload.ACTION_SWITCH_USER) {
            layouts.powerCycling();
        }
        PacketDistributor.sendToServer(new MachinePowerPayload(host, monitorPos, action));
    }

    /** The telephone call the computer is in, up, which the tray's modem lights show; null for none. */
    @Nullable
    AbstractComputerBlockEntity.ClientDialUp dialUp() {
        final AbstractComputerBlockEntity computer = hostComputer();
        return computer == null ? null : computer.clientDialUp();
    }

    /* The host's block entity on the client, or null when it is not a computer or not loaded. */
    @Nullable
    private AbstractComputerBlockEntity hostComputer() {
        return ClientHosts.at(host) instanceof AbstractComputerBlockEntity computer ? computer : null;
    }

    /** Whether the computer at {@code pos} is on a data network, as its block entity tells the client. */
    static boolean hostNetworked(final IHostAddress pos) {
        return ClientHosts.at(pos) instanceof IOsHost computer && computer.networkAttached();
    }

    /** The notebook this is the desktop of, as the client knows it; null on any other machine. */
    @Nullable
    NotebookBlockEntity notebook() {
        return ClientHosts.at(host) instanceof NotebookBlockEntity notebook ? notebook : null;
    }

    /**
     * What carries the machine when its line fails, which the tray shows: a notebook's own battery, or its UPS, as its
     * block tells the client; none without either.
     */
    UpsReading ups() {
        final BlockEntity at = ClientHosts.at(host);
        if (at instanceof NotebookBlockEntity notebook && notebook.batteryReading().present()) {
            return notebook.batteryReading();
        }
        if (at instanceof IOsHost computer) {
            return computer.upsReading();
        }
        return at instanceof ServerRackBlockEntity rack ? rack.upsReading() : UpsReading.NONE;
    }

    /** Whether this machine's Furnace Card is smelting, which the tray shows while it works. */
    boolean furnaceSmelting() {
        return ClientHosts.at(host) instanceof PersonalComputerBlockEntity computer && computer.furnaceSmelting();
    }

    /** The set of icons the desktop's look draws its pictures from. */
    String iconSet() {
        return prefs.skin().iconSet();
    }

    private boolean is(final PanelStyle style) {
        return panel == style;
    }

    /*
     * Has a program that hears of every change to the disk hear of none while its desktop is away: an explorer, the
     * trash or This PC. Each takes its place among the listeners again when it is told it is back.
     */
    private static void stopListening(final IDesktopApp app) {
        if (app instanceof FilesApp files) {
            FilesApps.forget(files);
        } else if (app instanceof TrashApp || app instanceof ThisPcApp || app instanceof YourPhoneApp) {
            // The last holds the player's phone up while it shows it, which nobody does from a desktop that is left.
            app.onClosed();
        }
    }

    /** How bright an opaque colour reads, 0 to 255, for deciding what tone sits well on it. */
    private static int luminance(final int color) {
        return (((color >> 16) & 0xFF) * 30 + ((color >> 8) & 0xFF) * 59 + (color & 0xFF) * 11) / 100;
    }
}
