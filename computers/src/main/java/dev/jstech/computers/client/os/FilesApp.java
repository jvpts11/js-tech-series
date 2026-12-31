/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.api.machine.FileKindDef;
import dev.jstech.computers.client.ClientHosts;
import dev.jstech.computers.client.os.ExplorerMarks.FolderMark;
import dev.jstech.computers.gui.layout.FilesLayout;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.gui.layout.SeekerLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.operation.payload.ArchiveFilesPayload;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.EjectMediaPayload;
import dev.jstech.computers.operation.payload.CopyFilePayload;
import dev.jstech.computers.operation.payload.ExtractArchivePayload;
import dev.jstech.computers.operation.payload.InstallFromMediaPayload;
import dev.jstech.computers.operation.payload.MediumTransferPayload;
import dev.jstech.computers.operation.payload.MkdirPayload;
import dev.jstech.computers.operation.payload.MoveFilePayload;
import dev.jstech.computers.operation.payload.RenameFilePayload;
import dev.jstech.computers.operation.payload.RenameVolumePayload;
import dev.jstech.computers.operation.payload.RequestDiskFilesPayload;
import dev.jstech.computers.operation.payload.RequestThisPcPayload;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.operation.payload.ThisPcPayload;
import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.UnixTree;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.autopilot.FileWords;
import dev.jstech.computers.os.fs.Archive;
import dev.jstech.computers.os.fs.BroughtFileKinds;
import dev.jstech.computers.os.fs.FileOpeners;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.InstallerLayout;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.os.media.MediaSizes;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.client.gui.component.Breadcrumbs;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.CellGrid;
import dev.jstech.core.client.gui.component.ColumnHeader;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.ScrollBar;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.SearchField;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.motion.MotionKinds;
import dev.jstech.core.motion.MotionScope;
import dev.jstech.core.motion.MotionSpec;
import dev.jstech.core.motion.Rhythm;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The file explorer, shown as a desktop window in the Windows-Explorer mould: a toolbar with back,
 * forward and up, a clickable address trail and a search box; a drive tree with quick-access shortcuts,
 * every volume with its letter and an eject control on removable media; a sortable list with name,
 * type and size columns and an icon per file type; and a status bar. A stored item's {@code .dat}
 * shows the item itself with its count. Double-click opens a folder, runs an installer's setup, or
 * opens a text file in the Editor. Right-click opens a context menu with cut, copy, paste, rename,
 * delete, new file, new folder and properties, greyed where the volume forbids them.
 *
 * <p>The toolbar, the trail, the search, the tree, the column header, the list, the icon view, the
 * inline rename fields, the status texts, the context menu and the properties dialog are components;
 * the drag ghost, the drop targets and the rubber band are the explorer's own, since they read the
 * lists' layout rather than draw in it. The geometry lives in {@link FilesLayout}, where a test proves
 * nothing overlaps.
 */
@PaletteHolder
public final class FilesApp implements IDesktopApp, CodeFileReplies.IReader {

    /** The archiver, by the id the desktop knows it under; nothing is offered without it installed. */
    private static final String ARCHIVER = "ark";
    /* What a program's bundle in Quince's Applications ends in; opening one starts its program. */
    private static final String APP_BUNDLE = ".app";
    /* How a folder is shown, as whoever else has the window is told it. */
    private static final String VIEW_LIST = "list";
    private static final String VIEW_ICONS = "icons";
    private static final String VIEW_COMPACT = "compact";
    private static final String VIEW_COLUMNS = "columns";

    private static final long DOUBLE_CLICK_MS = 300L;
    /* One of the status bar's two view keys, its gap included. */
    private static final int VIEW_KEY_W = 11;
    /* The corner of a classic Seeker's window that goes to the folder holding this one. */
    private static final int ENCLOSING = 9;
    /* Where each group of Frames 95's Explorer toolbar starts among its buttons: Cut's, Delete's and the views'. */
    private static final Set<Integer> NINETY_FIVE_GROUPS = Set.of(1, 5, 7);
    /* This PC's own program, whose icon the window wears while it shows This PC. */
    private static final ResourceLocation THIS_PC = ResourceLocation.fromNamespaceAndPath("jsc", "this_pc");
    private static final int HISTORY_MAX = 32;
    /* The desktops whose explorer asks for a disk when an empty drive is opened: the Frames. */
    private static final Set<PanelStyle> FRAMES_STYLES = Set.of(PanelStyle.FRAMES_95, PanelStyle.FRAMES_XP,
            PanelStyle.FRAMES_7, PanelStyle.FRAMES_10, PanelStyle.FRAMES_11);
    /* How many places the recent places' list shows, as File Explorer's caret does. */
    private static final int HISTORY_SHOWN = 9;
    private static final int ICON_CELL_W = 52;
    /* One of Frames XP's Tiles: two to a row in a window of the usual size. */
    private static final int TILE_CELL_W = 104;
    private static final int TILE_CELL_H = 24;
    /** Frames 10's details pane, beside the list of a window wide enough to keep the list readable. */
    private static final int DETAILS_W = 72;
    /* The room of the lens in a search that stands on the bars. */
    private static final int LENS_ROOM = 10;
    /* The files shown by the picture that is in them, on a system that shows it. */
    private static final Set<String> PICTURES = Set.of("pix", "png");
    /** Frames 7's details pane, along the window's foot: room for a picture at twice its size. */
    private static final int BOTTOM_PANE_H = 34;
    /** Dolphin's free-space bar at the status bar's right end. */
    private static final int FREE_BAR_W = 64;
    /** A folder on CDE's iconic path, at the size the toolbar's row holds. */
    private static final int ICONIC_ICON = 10;
    /** The room a folder's triangle takes before it in the Seeker's list, and each step in under an open folder. */
    private static final int TRIANGLE_W = 7;
    /** The Seeker's scroll bar, and the grow box at its foot. */
    private static final int SCROLL_W = 7;
    /** How many columns Quince OS X's column view shows: the folder open and the two above it. */
    private static final int COLUMNS = 3;

    /** GNOME Files' Connect to Server row at the foot of Other Locations, and the longest address it takes. */
    private static final int CONNECT_ROW_H = 15;
    /** The strip a later file manager's search comes out in, over the files. */
    private static final int FACE_STRIP_H = 16;
    /** The folder a picture of the program shows, and the disk it is on. */
    private static final String EXAMPLE = "quarry";
    private static final long EXAMPLE_MB = 64_000L;
    private static final long EXAMPLE_FREE_MB = 31_744L;
    /** How far a turn of the wheel moves a place the explorer draws itself, and how wide its scroll bar is. */
    private static final int HOME_STEP = 11;
    private static final int HOME_BAR_W = 4;
    private static final int SERVER_MAX = 120;
    private static final int ICON_CELL_H = 30;
    private static final int BIG_ICON_CELL_H = 46;
    /* Nemo's compact view: a row of a small picture and a name, and how small the picture is drawn. */
    private static final int COMPACT_CELL_W = 96;
    private static final int COMPACT_CELL_H = 11;
    private static final float COMPACT_ICON = 0.625F;
    private static final int NAME_MAX = 64;
    private static final int VOLUME_LABEL_MAX = 32;
    private static final int SEARCH_MAX = 40;
    /* How long after a letter the next one still belongs to the same name. */
    private static final long TYPED_TOGETHER_MS = 1_000L;
    private static final int PROPERTY_ROWS = 5;
    /** How long a place may take to answer before the throbber starts turning, in milliseconds. */
    private static final double SLOW_ANSWER_MS = 250.0;
    /**
     * The explorer's own colours, {@code jsc:app/files}: the folder a drop would land in, the band a drag selects
     * with, what dims the window behind Properties, the label that follows a dragged row with its words, and the
     * pale band of Frames 7's command bar, top to foot.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/files",
            new Colours(0xFF2E8B2E, 0x334C84F0, 0xCC4C84F0, 0x40000000, 0xD0303848, 0xFFFFFFFF, 0xFFF5F9FD,
                    0xFFDDE7F3));
    /*
     * What Quince's Seeker keeps out of sight at the disk's root, as the real one did: the Unix tree under Quince OS X,
     * the folder other disks are mounted in, and the classic systems' Desktop Folder, whose files are on the desktop.
     */
    private static final Set<String> SEEKER_HIDDEN = Set.of("bin", "etc", "tmp", "usr", UnixTree.QUINCE_X.mounts(),
            UnixTree.QUINCE_SYSTEM.desktopPath());
    private static final long KB_PER_MB = 1024L;
    private static final long BYTES_PER_MB = 1024L * 1024L;
    /* Where a row of the Seeker's sidebar puts a heading, a picture and a name, in from its left. */
    private static final int SIDEBAR_HEADING_X = 4;
    private static final int SIDEBAR_ICON_X = 5;
    private static final int SIDEBAR_TEXT_X = 16;
    private static final int SEEKER_ICON_DY = 8;

    private OsSkin skin = OsSkin.fallback();
    /**
     * Quince's look when this explorer is a Quince system's Seeker, which draws its window as those systems did, or
     * null on every other desktop.
     */
    @Nullable
    private final QuinceLook seeker;
    /** The desktop's panel style, which says which system's file manager this one draws; null for none known. */
    @Nullable
    private final PanelStyle style;
    /* The desktop this explorer belongs to, which names each program as its file on the disk is named. */
    @Nullable
    private final DesktopEnvironmentDef chrome;
    /** The bars and the places round the files on a later desktop, or null in an older one's window. */
    @Nullable
    private FilesFace face;
    /** Whether Dolphin's Information is out beside the files. */
    private boolean information;
    /** Whether Frames 12's pane beside the files was put away. */
    private boolean asideAway;
    /** What is in the files looked at, for the systems that show it without opening them. */
    private final FilePeeks peeks;
    /** What Autopilot says of the folder, and the listing it was said of, so that it is said once. */
    private String told = "";
    @Nullable
    private List<Row> toldOf;
    private int toldCount;
    /* Where the files start under the content's top, past the strip a face's search stands in. */
    private int faceTop;
    /* Frames 11's command bar: what was drawn where, so a click finds its command, and where the last click was. */
    private final List<CommandSpan> commandSpans = new ArrayList<>();
    private int lastCommandLeft;
    /** Whether Frames 11's details pane is open: its command bar's Details toggles it. */
    private boolean detailsOpen;
    /** What the list keeps: everything, only the folders, or only the files, as Frames 11's Filter chooses. */
    private int kindFilter;
    /** The menu bar of Frames XP's and 95's windows; null on the systems whose explorers have none. */
    @Nullable
    private final MenuStrip menuStrip;
    /** Frames XP's task pane down the left, where the folder tree is while Folders is off. */
    private final TaskPane taskPane = new TaskPane();
    /** Whether Frames XP shows the folder tree rather than its task pane, as its toolbar's Folders chooses. */
    private boolean foldersShown;
    /** Whether Frames XP's search box is out, as its toolbar's Search chooses. */
    private boolean searching;
    /** Dolphin's second view while Split is on; null otherwise. */
    @Nullable
    private SplitPane split;
    /* CDE's iconic path: where each step was drawn, and the folder it goes to. */
    private final List<int[]> iconicSpans = new ArrayList<>();
    private final List<String> iconicTargets = new ArrayList<>();
    /** Whether CDE's File Manager shows the files whose names start with a dot, as its View menu chooses. */
    private boolean showHidden;
    /** How many dot files CDE's File Manager kept out of sight in the folder, which its message line says. */
    private int hidden;
    /* Where the Seeker's scroll bar was laid out, {x, y, w, h}, its grow box at the foot of it. */
    private int[] seekerBar = {0, 0, 0, 0};
    /* Quince OS X's column view: whether it is the view, its columns, the folder they were made for, and where. */
    private boolean columnView;
    private final List<SplitPane> columnPanes = new ArrayList<>();
    private String columnsFor = "";
    private int[] columnArea = {0, 0, 0, 0};
    /* The folders the Seeker's list has open under their triangles, and what each holds as last listed. */
    private final Set<String> opened = new HashSet<>();
    private final Map<String, List<DiskFilesPayload.WireFile>> openedFiles = new HashMap<>();
    /** Whether CDE's File menu's Close asked for the window to close. */
    private boolean closeAsked;
    /** How big the system disk is and how much of it is free, in megabytes, as the last listing said. */
    private long diskMb;
    private long freeMb;

    private final IHostAddress host;
    /* Its windows are made while the face is being drawn, which is when a face's are told from a screen's. */
    private final boolean onFace = OffscreenDesktop.drawingFace();
    /* When this one, on a monitor's face, last asked its machine because a disk changed. */
    private long faceAskedAt = Long.MIN_VALUE / 2;
    /*
     * The monitor the desktop is shown on, needed to authenticate the sanctioned .dat-to-medium item
     * transfer (the server validates the player is within reach of this monitor). May be null when the
     * explorer is opened outside a desktop context.
     */
    @Nullable
    private final IHostAddress monitorPos;
    private String dir = "";
    private List<Row> allRows = new ArrayList<>();
    private List<Row> rows = new ArrayList<>();
    private int selected = -1;
    /* The letters typed over the list one after the other, which pick the file they begin, and when the last was. */
    private String typedName = "";
    private long typedAt;
    private List<DiskFilesPayload.WireVolume> volumes = new ArrayList<>();
    /** Where the status bar's two view keys were drawn, {x, y, w, h}, or null where the explorer has none. */
    @Nullable
    private int[] viewToggles;
    /* Where a classic Seeker's corner that goes to the folder holding this one stands, null where it has none. */
    @Nullable
    private int[] enclosing;
    /* The programs the listed files are, by the files' names, each looked for once a listing. */
    private final Map<String, Optional<ResourceLocation>> programsHere = new HashMap<>();
    /** When the place being waited for was asked for, on the motion clock, or NaN while nothing is awaited. */
    private double awaitingSince = Double.NaN;
    /* What This PC or Quick access drew where, for a click; the place or file chosen on it, and when it was. */
    private List<ExplorerHome.Hit> homeHits = List.of();
    /* Where the place was last drawn, {x, y, w, h}: the list's well, or Frames 95's whole window of icons. */
    private int[] homeWell = {0, 0, 0, 0};
    private String homeChosen = "";
    private long homeClickAt;
    /* How far the place is scrolled, in steps, how many there are to go, and the bar that shows it. */
    private int homeScroll;
    private int homeMost;
    private final ScrollBar homeBar;
    /** The machine's network by its name, which This PC calls its storage by; empty off any network. */
    private String network = "";
    /** The machine's name and parts, which Frames 7's details pane shows under Computer. */
    private ThisPcPayload.WireMachine machine = ThisPcPayload.WireMachine.EMPTY;

    private int lastClickRow = -1;
    private long lastClickAt;

    // Navigation history for back and forward.
    private final List<String> back = new ArrayList<>();
    private final List<String> forward = new ArrayList<>();

    private boolean iconView;
    /* Whether Nemo's compact view is the one shown, on the icon grid with short cells. */
    private boolean compactView;
    /* The icon grid's own cell size, which the compact view gives back when it is left. */
    private int iconCellW;
    private int iconCellH;

    /*
     * An inline rename edits the row named by its path, so a listing that arrives meanwhile cannot make
     * the field commit onto a different row.
     */
    private int renaming = -1;
    @Nullable
    private String renamePath;
    private int volRenaming = -1;

    /*
     * Drag-and-drop state: the row picked up on press, whether a drag is in progress, and the
     * current cursor position for the drag ghost.
     */
    private int dragRow = -1;
    private boolean dragging;
    private double dragMx;
    private double dragMy;
    // The folder row a drag hovers, outlined in the list; computed once per frame.
    private int dropTarget = -1;

    /*
     * Rubber-band selection over the file list. Pressing on empty space below the last row starts a
     * sweep; every row it crosses joins the selection. It never starts on a row, so the existing
     * click-and-drag of a file into a folder keeps working untouched.
     */
    private boolean bandActive;
    private double bandStartX;
    private double bandStartY;
    private double bandX;
    private double bandY;
    private final Set<Integer> bandRows = new LinkedHashSet<>();
    /* What somebody else at the machine picked, until the folder it is in is listed here. */
    @Nullable
    private List<String> awaitedPick;

    // After creating a New File/New Folder, the next listing enters rename on the matching row.
    @Nullable
    private String pendingRename;

    /** What has been cut or copied, waiting to be pasted. */
    private final FileClipboard clipboard = new FileClipboard();

    // The row the context menu was opened on, for the actions that apply to a sweep.
    private int ctxRow = -1;
    // The lines the properties dialog shows for the row it was opened on.
    private List<String[]> propertyLines = List.of();

    // components
    private final Panel root = new Panel();
    private final Button backButton;
    private final Button forwardButton;
    private final Button upButton;
    private final Button viewButton;
    /** The Seeker's views on Quince OS X's toolbar: the icons, then the list, the one in use lit. */
    private final Button iconsButton;
    private final Button listButton;
    /** Nemo's third view: small pictures with their names beside them, in columns. */
    private final Button compactButton;
    private final Breadcrumbs address;
    private final SearchField search;
    private final ListView<TreeItem> treeList;
    private final ColumnHeader columns;
    /* How wide the type and size columns are; the name column takes what is left. Dragged by the headings' edges. */
    private int typeColW = FilesLayout.TYPE_COL_W;
    private int sizeColW = FilesLayout.SIZE_COL_W;

    /** A column's left edge dragged to {@code edgeX}: the type column's, or the size column's. */
    private void resizeColumn(final int column, final int edgeX) {
        final int rel = edgeX - lastX;
        if (column == 1) {
            final int least = FilesLayout.listX() + 4 + FilesLayout.ICON_W + 3 + FilesLayout.MIN_COL_W;
            typeColW = Math.max(FilesLayout.MIN_COL_W, listWidth - sizeColW - Math.max(least, rel));
        } else if (column == 2) {
            final int most = listWidth - FilesLayout.MIN_COL_W;
            sizeColW = Math.max(FilesLayout.MIN_COL_W, listWidth - Math.min(most, rel));
            typeColW = Math.max(FilesLayout.MIN_COL_W, Math.min(typeColW,
                    listWidth - sizeColW - FilesLayout.MIN_COL_W));
        }
    }
    private final ListView<Row> fileList;
    private final CellGrid iconGrid;
    private final TextField renameField;
    private final TextField volumeField;
    private final Label statusLeft;
    private final Label statusRight;
    private final ContextMenu context = new ContextMenu(FilesLayout.CTX_W, FilesLayout.CTX_ITEM_H);
    private final Popup properties;
    /** The Frames' Format dialog, which a drive's menu in This PC opens. */
    private final FormatDialog format;
    /** What the Frames say when a drive with nothing in it is opened. */
    private final EmptyDriveDialog emptyDrive = new EmptyDriveDialog();
    private final Label[] propertyKeys = new Label[PROPERTY_ROWS];
    private final Label[] propertyValues = new Label[PROPERTY_ROWS];
    private final Button propertiesClose;
    /** Frames 7's command bar under the address row: Organize, then what the selection or the folder can do. */
    private final Button organizeButton;
    private final Button openButton;
    private final Button newFolderButton;
    /* Frames 7's command bar changes with the place: Computer's commands, a folder's Share with, >> for the rest. */
    private final Button systemPropertiesButton;
    private final Button uninstallButton;
    private final Button mapDriveButton;
    private final Button shareWithButton;
    private final Button overflowButton;
    private final List<Button> overflowed = new ArrayList<>();
    /* Frames XP's and 95's toolbar: Search, Folders and Views, and the address row's Go. */
    private final Button searchToggleButton;
    private final Button foldersButton;
    private final Button viewsButton;
    private final Button goButton;
    /** Frames XP's address caret: the places the address can be set to, as the tree lists them. */
    private final Button placesButton;
    /** Frames 95's Explorer toolbar: its place box, and its buttons of a picture each, in their order. */
    private final Button placeBox;
    private final List<Button> ninetyFiveButtons;
    /** GNOME's and Dolphin's menu button, at the bar's right end. */
    private final Button menuButton;
    /* Frames 10's history caret, its address's caret and refresh, and the ribbon's help. */
    private final Button historyButton;
    private final Button addressCaret;
    private final Button refreshButton;
    private final Button helpButton;
    /** Dolphin's Split, which opens a second view beside the first. */
    private final Button splitButton;
    /* Quince OS X's third view, the columns, and its action menu. */
    private final Button columnsButton;
    private final Button actionButton;
    /* GNOME Files' Connect to Server, at the foot of Other Locations: a network place's address, and Connect. */
    private final TextField connectField;
    private final Button connectButton;
    /** Frames 10's ribbon: the tab dropped down over the window, or null, and the commands it holds. */
    @Nullable
    private TextKey ribbonTab;
    private final Panel ribbonBody = new Panel();
    private List<RibbonGroup> ribbonGroups = List.of();
    private final List<Button> ribbonButtons = new ArrayList<>();
    /** The ribbon's tabs as last drawn, which a click is read against. */
    private final List<RibbonTabSpan> ribbonTabs = new ArrayList<>();

    /*
     * The content rectangle and cursor of the last render: the components are laid out in it, and the
     * click that follows arrives in the same coordinates.
     */
    private int lastX;
    private int lastY;
    private int contentW = FilesLayout.DEFAULT_W;
    /** How wide the list's well is: the content, less the details pane while Frames 10 shows one. */
    private int listWidth = FilesLayout.DEFAULT_W;
    private int contentH = FilesLayout.DEFAULT_H;
    private int lastMouseX;
    private int lastMouseY;
    // Where the click being handled landed, for a cell click that reports no position of its own.
    private double clickX;
    private double clickY;

    private enum Kind { UP, STORAGE, DIR, FILE }

    private enum SortBy { NAME, TYPE, SIZE }


    private record Row(Kind kind, String name, String type, String size, FileIcons.Kind icon,
                       @Nullable DiskFilesPayload.WireFile file, @Nullable ItemStack item, int depth) {

        /** A row of the folder shown itself, not of a folder opened under its triangle. */
        Row(final Kind kind, final String name, final String type, final String size, final FileIcons.Kind icon,
            @Nullable final DiskFilesPayload.WireFile file, @Nullable final ItemStack item) {
            this(kind, name, type, size, icon, file, item, 0);
        }
    }

    /** One entry of the drive tree: a section title, a quick-access shortcut, or a volume. */
    private record TreeItem(String label, String target, boolean section, boolean removable, int volumeIndex) {
    }

    /** A command on the ribbon: what it says, whether it can run now, whether it is the state now, what it does. */
    private record RibbonCommand(TextKey label, boolean enabled, boolean on, Runnable action) {
    }

    /** A group of the ribbon's commands with the caption under it. */
    private record RibbonGroup(TextKey caption, List<RibbonCommand> commands) {
    }

    /** A ribbon tab as drawn: its name and its left and right edges, in the window's coordinates. */
    private record RibbonTabSpan(TextKey label, int left, int right) {
    }

    /** A command drawn on Frames 11's command bar: where it is, whether it can run now, and what it does. */
    private record CommandSpan(int left, int right, boolean enabled, Runnable action) {
    }

    /** A text field for a file or volume name: a path separator cannot be typed into it. */
    private static final class NameField extends TextField {

        NameField(final int maxLength) {
            super(maxLength);
        }

        @Override
        protected boolean accepts(final char c) {
            return super.accepts(c) && c != '/' && c != '\\';
        }
    }

    public FilesApp(final IHostAddress host) {
        this(host, "frames_95", "", null);
    }

    /** Opens the explorer skinned for {@code os} (frames_95 / frames_xp / frames_11). */
    public FilesApp(final IHostAddress host, final String os) {
        this(host, os, "", null);
    }

    /** Opens the explorer skinned for {@code os}, already navigated to {@code initialDir}. */
    public FilesApp(final IHostAddress host, final String os, final String initialDir) {
        this(host, os, initialDir, null);
    }

    /**
     * Opens the explorer skinned for {@code os} at {@code initialDir}, aware of the {@code monitorPos} the
     * desktop is shown on so it can authenticate the sanctioned {@code .dat}-to-medium item transfer.
     */
    public FilesApp(final IHostAddress host, final String os, final String initialDir,
            @Nullable final IHostAddress monitorPos) {
        this.host = host;
        this.monitorPos = monitorPos;
        this.skin = OsSkin.forDesktop(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, os));
        this.seeker = QuinceLook.ofMachine(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, os), host);
        final DesktopEnvironmentDef desktop = OsRegistry.getDesktop(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, os));
        this.style = desktop == null ? null : desktop.panelStyle();
        this.chrome = desktop;
        this.menuStrip = style == PanelStyle.FRAMES_XP || style == PanelStyle.FRAMES_95
                ? new MenuStrip(classicMenus()) : style == PanelStyle.CINNAMON ? new MenuStrip(nemoMenus())
                : style == PanelStyle.CDE && seeker == null ? new MenuStrip(cdeMenus(), true) : null;
        // Frames XP opens a folder in Tiles, its task pane where the tree is; Frames 95's Explorer shows its tree, its
        // My Computer is a window of one pane.
        this.foldersShown = style == PanelStyle.FRAMES_95 && !initialDir.equals(ExplorerHome.COMPUTER);
        /*
         * The Seeker opens on its icons, as Quince's systems always did; Frames XP on its Tiles, GNOME, Nemo,
         * Dolphin and Droidix's on their grids, and CDE on its icons.
         */
        this.iconView = this.seeker != null || style == PanelStyle.FRAMES_XP || style == PanelStyle.GNOME
                || style == PanelStyle.CDE || style == PanelStyle.CINNAMON || style == PanelStyle.KDE
                || style == PanelStyle.DROIDIX || twelve();
        this.peeks = new FilePeeks(host);

        backButton = root.add(new Button("<", this::goBack));
        forwardButton = root.add(new Button(">", this::goForward));
        upButton = root.add(new Button("^", this::goUp));
        address = root.add(new Breadcrumbs(this::crumbs, this::go).setOnEmptyClick(this::startAddressEdit));
        if (pathBarStyle() && style != PanelStyle.KDE) {
            // GNOME's Files and Nemo: the path as a row of buttons, Home wearing the house on its folder; Dolphin keeps
            // its breadcrumb in a field.
            address.setButtons(true, (g, ix, iy) -> SkinSprites.draw(g, SkinSprites.find("file", "home", "folder",
                    iconSet()), ix, iy, XpToolbar.ICON, XpToolbar.ICON, FileIcons.SIZE));
        }
        /*
         * The same field as text: a click past the last crumb turns the trail into a path that can be
         * typed over, copied and pasted, the way an address bar behaves everywhere.
         */
        addressEdit = root.add(new TextField(200).setOnEnter(this::goTyped).setRevertOnEscape(true)
                .setOnBlur(this::stopAddressEdit));
        addressEdit.setVisible(false);
        search = root.add(new SearchField(SEARCH_MAX));
        search.setOnEdit(this::applyFilterAndSort);
        search.setOnEscape(() -> {
            search.reset();
            applyFilterAndSort();
        });
        viewButton = root.add(new Button(() -> iconView ? "=" : "#", this::toggleView));
        iconsButton = root.add(new Button("#", () -> showIcons(true)));
        listButton = root.add(new Button("=", () -> showIcons(false)));
        compactButton = root.add(new Button(":", this::showCompact));
        compactButton.setVisible(false);
        organizeButton = root.add(new Button(GameText.resolve(FilesTexts.ORGANIZE), this::openOrganize));
        openButton = root.add(new Button(this::openLabel, this::openSelected));
        newFolderButton = root.add(new Button(GameText.resolve(FilesTexts.NEW_FOLDER_COMMAND), this::newFolder));
        systemPropertiesButton = root.add(new Button(GameText.resolve(FilesTexts.SYSTEM_PROPERTIES),
                () -> ActiveDesktop.openSettingsPage(SettingsApp.PAGE_SYSTEM)));
        uninstallButton = root.add(new Button(GameText.resolve(FilesTexts.UNINSTALL),
                () -> ActiveDesktop.openSettingsPage(SettingsApp.PAGE_PROGRAMS)));
        mapDriveButton = root.add(new Button(GameText.resolve(FilesTexts.MAP_DRIVE), () -> go(NET_ROOT)));
        shareWithButton = root.add(new Button(GameText.resolve(FilesTexts.SHARE_WITH) + " v", this::openShareWith));
        overflowButton = root.add(new Button(">>", this::openOverflow));
        searchToggleButton = root.add(new Button(GameText.resolve(FilesTexts.SEARCH_BUTTON), this::toggleSearch));
        foldersButton = root.add(new Button(GameText.resolve(FilesTexts.FOLDERS_BUTTON),
                () -> foldersShown = !foldersShown));
        viewsButton = root.add(new Button(GameText.resolve(FilesTexts.VIEWS_BUTTON) + " v", this::openViews));
        goButton = root.add(new Button(GameText.resolve(FilesTexts.GO), () -> goTyped(addressEdit.edit())));
        placesButton = root.add(new Button("v", this::openPlaces));
        placesButton.setVisible(false);
        placeBox = root.add(new Button("", this::openPlaces).setFace(Frames95Toolbar.place(this::placeName,
                this::iconSet)));
        placeBox.setVisible(false);
        // Up; Cut, Copy, Paste and Undo; Delete and Properties; the four views: the groups NINETY_FIVE_GROUPS starts.
        ninetyFiveButtons = List.of(
                root.add(new Button("", this::goUp).setFace(Frames95Toolbar.picture(Frames95Toolbar.UP, false))),
                root.add(new Button("", () -> onSelected(this::cut))
                        .setFace(Frames95Toolbar.picture(Frames95Toolbar.CUT, false))),
                root.add(new Button("", () -> onSelected(this::copy))
                        .setFace(Frames95Toolbar.picture(Frames95Toolbar.COPY, false))),
                root.add(new Button("", this::paste).setFace(Frames95Toolbar.picture(Frames95Toolbar.PASTE, false))),
                root.add(new Button("", () -> { }).setFace(Frames95Toolbar.picture(Frames95Toolbar.UNDO, false))),
                root.add(new Button("", this::deleteSelected)
                        .setFace(Frames95Toolbar.picture(Frames95Toolbar.DELETE, false))),
                root.add(new Button("", () -> onSelected(this::openProperties))
                        .setFace(Frames95Toolbar.picture(Frames95Toolbar.PROPERTIES, false))),
                root.add(new Button("", () -> showIcons(true))
                        .setFace(Frames95Toolbar.picture(Frames95Toolbar.LARGE, true))),
                root.add(new Button("", () -> showIcons(true))
                        .setFace(Frames95Toolbar.picture(Frames95Toolbar.SMALL, true))),
                root.add(new Button("", () -> showIcons(false))
                        .setFace(Frames95Toolbar.picture(Frames95Toolbar.LIST, true))),
                root.add(new Button("", () -> showIcons(false))
                        .setFace(Frames95Toolbar.picture(Frames95Toolbar.DETAILS, true))));
        for (final Button button : ninetyFiveButtons) {
            button.setVisible(false);
        }
        menuButton = root.add(new Button("", this::openPathBarMenu));
        menuButton.setVisible(false);
        historyButton = root.add(new Button("", this::openHistory).setFace(PathBarFaces.flat(PathBarFaces.CARET)));
        addressCaret = root.add(new Button("", this::openHistory).setFace(PathBarFaces.flat(PathBarFaces.CARET)));
        refreshButton = root.add(new Button("", this::refresh).setFace(PathBarFaces.flat(PathBarFaces.REFRESH)));
        helpButton = root.add(new Button("?", () -> DesktopScreen.requestOpen("jsc:help_viewer")));
        for (final Button button : List.of(historyButton, addressCaret, refreshButton, helpButton)) {
            button.setVisible(false);
        }
        if (style == PanelStyle.FRAMES_10) {
            // File Explorer's flat arrows, and its address with the place's picture first.
            backButton.setFace(PathBarFaces.flat(PathBarFaces.BACK));
            forwardButton.setFace(PathBarFaces.flat(PathBarFaces.FORWARD));
            upButton.setFace(PathBarFaces.flat(PathBarFaces.UP));
            address.setButtons(false, this::drawAddressIcon);
        }
        if (pathBarStyle()) {
            // Buttons of a picture each, as the bars of GNOME's Files, Nemo and Dolphin are.
            backButton.setFace(PathBarFaces.picture(PathBarFaces.BACK, () -> false));
            forwardButton.setFace(PathBarFaces.picture(PathBarFaces.FORWARD, () -> false));
            upButton.setFace(PathBarFaces.picture(PathBarFaces.UP, () -> false));
            searchToggleButton.setFace(PathBarFaces.picture(PathBarFaces.LENS, () -> searching));
            viewButton.setFace(PathBarFaces.view(() -> iconView));
            iconsButton.setFace(PathBarFaces.picture(PathBarFaces.GRID, () -> iconView && !compactView));
            listButton.setFace(PathBarFaces.picture(PathBarFaces.LIST, () -> !iconView));
            compactButton.setFace(PathBarFaces.picture(PathBarFaces.COMPACT, () -> compactView));
            menuButton.setFace(PathBarFaces.picture(PathBarFaces.MENU, () -> false));
        }
        if (style == PanelStyle.FRAMES_XP) {
            // Frames XP's standard buttons: flat until the pointer is on them, a picture beside each name.
            backButton.setFace(XpToolbar.back(() -> GameText.resolve(FilesTexts.BACK_BUTTON), () -> !back.isEmpty()));
            forwardButton.setFace(XpToolbar.forward(() -> !forward.isEmpty()));
            upButton.setFace(XpToolbar.up(this::iconSet));
            searchToggleButton.setFace(XpToolbar.search(searchToggleButton::label, () -> searching));
            foldersButton.setFace(XpToolbar.folders(foldersButton::label, () -> foldersShown, this::iconSet));
            viewsButton.setFace(XpToolbar.views());
            placesButton.setFace(XpToolbar.places());
            goButton.setFace(XpToolbar.go(goButton::label));
        }
        splitButton = root.add(new Button(GameText.resolve(FilesTexts.SPLIT), this::toggleSplit));
        connectField = root.add(new TextField(SERVER_MAX).setPlaceholder(GameText.resolve(
                ExplorerHome.SERVER_HINT)).setOnEnter(this::connectTo));
        connectButton = root.add(new Button(GameText.resolve(ExplorerHome.CONNECT),
                () -> connectTo(connectField.edit())));
        connectField.setVisible(false);
        connectButton.setVisible(false);
        columnsButton = root.add(new Button("|||", () -> columnView = true));
        actionButton = root.add(new Button("* v", this::openActions));
        // Quince OS X's Seeker alone has the columns and the action menu.
        columnsButton.setVisible(seeker != null && seekerForm() == SeekerLayout.Form.X);
        actionButton.setVisible(seeker != null && seekerForm() == SeekerLayout.Form.X);
        // Shown by the bars' layout: Frames 7's place commands, Frames XP's and 95's toolbar, Dolphin's Split.
        for (final Button placeCommand : List.of(systemPropertiesButton, uninstallButton, mapDriveButton,
                shareWithButton, overflowButton, searchToggleButton, foldersButton, viewsButton, goButton,
                splitButton)) {
            placeCommand.setVisible(false);
        }

        treeList = root.add(new ListView<TreeItem>(this::tree,
                seeker == null ? FilesLayout.ROW_H : SeekerLayout.SIDEBAR_ROW_H, this::renderTreeRow)
                .setPadding(1, 2)
                .setOnClick(this::treeClicked));
        columns = root.add(new ColumnHeader(List.of(GameText.resolve(FileDialogTexts.NAME_COLUMN),
                GameText.resolve(FileDialogTexts.TYPE_COLUMN), GameText.resolve(FileDialogTexts.SIZE_COLUMN)))
                .setOnSort(column -> applyFilterAndSort())
                .setOnResize(this::resizeColumn));
        fileList = root.add(new ListView<Row>(() -> rows, FilesLayout.ROW_H, this::renderFileRow)
                .setPadding(1, 1)
                .setOnClick(this::rowClicked));
        // GNOME's Files, Nemo and Dolphin draw their grids' pictures at twice the size, in taller cells.
        iconGrid = root.add(new CellGrid(1, 1, 1, seeker == null ? (tiles() ? TILE_CELL_W : ICON_CELL_W)
                : seekerForm().cellW(), seeker == null ? (tiles() ? TILE_CELL_H : pathBarStyle() ? BIG_ICON_CELL_H
                : ICON_CELL_H) : seekerForm().cellH())
                .setWells(false)
                .setInset(2)
                .setSelected(this::isSelected)
                .setRenderer(this::renderIconCell)
                .setOnClick((index, button, shift) -> rowClicked(index, button, clickX, clickY)));
        iconCellW = iconGrid.cellWidth();
        iconCellH = iconGrid.cellHeight();

        renameField = root.add(new NameField(NAME_MAX));
        renameField.setOnCommit(this::commitRename).setOnBlur(this::endRename);
        renameField.setVisible(false);
        volumeField = root.add(new NameField(VOLUME_LABEL_MAX));
        volumeField.setOnCommit(this::commitVolumeRename).setOnBlur(this::endVolumeRename);
        volumeField.setVisible(false);

        homeBar = root.add(new ScrollBar(() -> homeMost, () -> homeScroll, v -> homeScroll = v));
        homeBar.setVisible(false);

        statusLeft = root.add(new Label(this::statusLeftText));
        statusRight = root.add(new Label(this::statusRightText, Label.Tone.DIM).setAlign(Label.Align.RIGHT));

        properties = new Popup(GameText.resolve(FilesTexts.PROPERTIES), FilesLayout.PROPS_W, FilesLayout.PROPS_H)
                .setDim(PALETTE.get().propertiesDim())
                .setLayouter(this::layoutProperties);
        format = new FormatDialog(host);
        for (int i = 0; i < PROPERTY_ROWS; i++) {
            final int line = i;
            propertyKeys[i] = properties.add(new Label(() -> propertyText(line, 0), Label.Tone.DIM));
            propertyValues[i] = properties.add(new Label(() -> propertyText(line, 1)));
        }
        propertiesClose = properties.add(new Button(GameText.resolve(FilesTexts.CLOSE), properties::close)
                .setPrimary(true));
        if (seeker == null) {
            iconsButton.setVisible(false);
            listButton.setVisible(false);
        } else {
            // The Seeker has no up button, no address and no search; the classic systems' had no toolbar nor sidebar.
            for (final UiComponent piece : List.of(upButton, address, search, viewButton, statusLeft, statusRight,
                    organizeButton, openButton, newFolderButton)) {
                piece.setVisible(false);
            }
            if (seeker.classic()) {
                for (final UiComponent piece : List.of(backButton, forwardButton, iconsButton, listButton, treeList)) {
                    piece.setVisible(false);
                }
            }
        }

        FilesApps.register(this);
        // Dolphin, GNOME's Files, Nemo and CDE's File Manager open on the home, as the real ones do.
        final boolean homeFirst = style == PanelStyle.KDE || style == PanelStyle.GNOME
                || style == PanelStyle.CINNAMON || style == PanelStyle.CDE;
        request(initialDir.isEmpty() && homeFirst && seeker == null ? unixTree().homePath() : initialDir);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
        final boolean droidix = style == PanelStyle.DROIDIX;
        if (seeker != null || face != null && face.suits(osSkin, droidix)) {
            if (face != null) {
                face.wear(osSkin);
            }
            return;
        }
        final FilesFace now = FilesFace.of(new Bars(), osSkin, droidix);
        if (now == null && face == null) {
            return;
        }
        // Another desktop's file manager, whose lists have another measure.
        face = now;
        iconCellW = now == null ? ICON_CELL_W : now.cellW();
        iconCellH = now == null ? pathBarStyle() ? BIG_ICON_CELL_H : ICON_CELL_H : now.cellH();
        if (!compactView) {
            iconGrid.setCellSize(iconCellW, iconCellH);
        }
        iconGrid.setGrounds(now == null);
        final boolean lens = now != null && now.searchField(0) != null;
        search.setWords(lens ? LENS_ROOM : 0, lens ? ShellPen.SMALL : 1.0F);
        treeList.setRowHeight(now == null ? FilesLayout.ROW_H : now.sideRowH());
        treeList.setPadding(now == null ? 1 : 0, now == null ? 2 : 1);
        if (menuStrip != null) {
            menuStrip.setSmall(now != null);
        }
    }

    @Override
    public boolean fillsWindow() {
        return face != null;
    }

    /** On glass the whole window is one plate, its page the plate seen through what the face lays over it. */
    @Override
    public boolean onGlass() {
        return face != null && skin.unixInk() != null && skin.unixInk().glass();
    }

    /** On Frames 12 the folders on the way to this one, which the window writes under its name. */
    @Override
    public String titleAbout() {
        return twelve() ? String.join(AutopilotFiles.BETWEEN, crumbs().stream().map(Breadcrumbs.Crumb::label)
                .toList()) : "";
    }

    @Override
    public boolean renderTitleBar(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                                  final int end, final int mouseX, final int mouseY) {
        return face != null && face.renderTitle(g, font, x, y, width, end, mouseX, mouseY);
    }

    @Override
    public boolean onTitleBar(final double mouseX, final double mouseY) {
        return face != null && face.onTitle(mouseX, mouseY);
    }

    /** Takes a listing of the folder this explorer is on. */
    void accept(final DiskFilesPayload payload) {
        this.awaitingSince = Double.NaN;
        /*
         * A drive with nothing in it is shown by the Frames explorers, as My Computer and This PC show an empty CD
         * drive; the Linux file managers and the Seeker list what is mounted, and leave it out.
         */
        this.volumes = explorer() ? payload.volumes()
                : payload.volumes().stream().filter(v -> !v.noMedium()).toList();
        this.diskMb = payload.diskMb();
        this.freeMb = payload.freeMb();
        this.network = payload.network();
        // This PC and Quick access list no files of their own: they are drawn from the drives and the folders.
        rebuild(atHome() ? List.of() : payload.files());
        if (explorer()) {
            search.setPlaceholder(GameText.resolve(FilesTexts.SEARCH_IN.with(placeName())));
        }
    }

    /** For a picture of the program, {@code quarry}: a folder somebody works in, one of the things in it chosen. */
    @Override
    public void showExample(final String shown) {
        if (!EXAMPLE.equals(shown)) {
            return;
        }
        final String home = linux() ? unixTree().homePath() : framesTree().documents();
        back.add(home);
        dir = home + "/Quarry";
        final List<DiskFilesPayload.WireFile> files = new ArrayList<>();
        for (final String folder : List.of("North shaft", "Rails", "Photos")) {
            files.add(new DiskFilesPayload.WireFile(dir + "/" + folder, "", 0L, false, true));
        }
        for (final String file : List.of("plan.txt", "to buy.txt", "map.pix", "vein.pix", "ores.iql")) {
            files.add(new DiskFilesPayload.WireFile(dir + "/" + file, file.substring(file.indexOf('.') + 1), 2L, false,
                    false));
        }
        accept(new DiskFilesPayload(host, dir, files, List.of(
                new DiskFilesPayload.WireVolume("", DiskFilesPayload.LOCAL_DISK.text(), "C", EXAMPLE_MB,
                        EXAMPLE_FREE_MB, DiskFilesPayload.WireVolume.SYSTEM)), EXAMPLE_MB, EXAMPLE_FREE_MB, ""));
        selected = 1;
    }

    /**
     * Whether the throbber turns: a place asked for has been slow to answer. A folder the machine lists at once never
     * sets it going, as a local folder never set the real ones going.
     */
    public boolean throbbing() {
        return !Double.isNaN(awaitingSince) && MotionClock.now() - awaitingSince >= SLOW_ANSWER_MS;
    }

    /** A place slow to answer keeps the explorer waiting, which the pointer shows. */
    @Override
    public boolean waiting() {
        return throbbing();
    }

    @Override
    public void onClosed() {
        FilesApps.forget(this);
        CodeFileReplies.forget(this);
        peeks.release();
        format.close();
    }

    /** The names of the volumes the explorer shows as drives: the system disk, the media and the docked disks. */
    public List<String> volumeNames() {
        return volumes.stream().map(v -> GameText.resolve(v.label())).toList();
    }

    /** Opens the drive whose name holds {@code part}, as a double click on it does; false when none is shown. */
    public boolean openDrive(final String part) {
        for (final DiskFilesPayload.WireVolume v : volumes) {
            if (GameText.resolve(v.label()).contains(part)) {
                go(v.key());
                return true;
            }
        }
        return false;
    }

    /** The names listed right now, top to bottom, which is what a player sees in the window. */
    public List<String> names() {
        final List<String> out = new ArrayList<>(rows.size());
        for (final Row row : rows) {
            if (row.file() != null) {
                out.add(row.name());
            }
        }
        return out;
    }

    /**
     * How many things the window's figures say it shows, as a real one counts every icon in it, the stored items'
     * folder among them; only the way back up is left out.
     */
    public int counted() {
        int items = 0;
        for (final Row r : rows) {
            if (r.kind() != Kind.UP) {
                items++;
            }
        }
        return items;
    }

    /** Re-requests this explorer's current listing, so a file moved in from outside shows up at once. */
    public void refresh() {
        request(dir);
        if (split != null) {
            split.request();
        }
    }

    /** Hands a listing to Dolphin's second view when it is on that folder. */
    void acceptSplit(final DiskFilesPayload payload) {
        if (split != null && split.askedDir().equals(payload.dir())) {
            split.accept(payload);
        }
        for (final SplitPane pane : columnPanes) {
            if (pane.askedDir().equals(payload.dir())) {
                pane.accept(payload);
            }
        }
    }

    /** Whether a file or folder is currently being dragged out of this explorer. */
    public boolean isDragging() {
        return dragging && dragRow >= 0 && dragRow < rows.size() && rows.get(dragRow).file() != null;
    }

    /** The file or folder currently being dragged out of this explorer, or {@code null} when none. */
    @Nullable
    public DiskFilesPayload.WireFile draggedFile() {
        return isDragging() ? rows.get(dragRow).file() : null;
    }

    /** Ends an in-progress drag without acting on it (the host handled the cross-window drop instead). */
    public void cancelDrag() {
        dragging = false;
        dragRow = -1;
    }

    /** The directory this explorer is currently showing (the system-disk root is {@code ""}). */
    public String currentDir() {
        return dir;
    }

    /** The explorer's name, or on Quince the folder its Seeker is on, which is what Quince's systems titled it. */
    @Override
    public String title() {
        // Frames 95's Explorer says it is exploring the place; its My Computer is titled by itself.
        if (style == PanelStyle.FRAMES_95 && seeker == null && !onePane()) {
            return GameText.resolve(FilesTexts.EXPLORING.with(placeName()));
        }
        // File Explorer is titled by the place it is on; on Frames 10's Quick access by its own name.
        if (explorer() && !(dir.equals(ExplorerHome.QUICK) && homeForm() == ExplorerHome.Form.TEN)) {
            return placeName();
        }
        // Dolphin by the folder it is on, then its own name.
        if (style == PanelStyle.KDE && seeker == null) {
            return GameText.resolve(FilesTexts.DOLPHIN_TITLE.with(placeName()));
        }
        // GNOME Files and Nemo by the folder they are on alone; CDE's File Manager by its name, then the folder.
        if ((style == PanelStyle.GNOME || style == PanelStyle.CINNAMON) && seeker == null) {
            return placeName();
        }
        if (style == PanelStyle.CDE && seeker == null) {
            return GameText.resolve(FilesTexts.CDE_TITLE.with(dir.isEmpty() ? "/" : baseName(dir)));
        }
        return seeker == null ? GameText.resolve(FilesAppTexts.TITLE) : placeName();
    }

    /* What one of the explorer's own places is called. */
    private String placeNameOf(final String place) {
        if (place.equals(ExplorerHome.QUICK)) {
            return homeName();
        }
        return place.equals(ExplorerHome.COMPUTER) ? computerPlace()
                : GameText.resolve(ExplorerHome.LIBRARIES_PLACE);
    }

    /** What the folder being shown is called: the disk's own name at a volume's root, else the folder's. */
    private String placeName() {
        if (dir.equals(ExplorerHome.QUICK)) {
            return homeName();
        }
        if (dir.equals(ExplorerHome.COMPUTER)) {
            return style == PanelStyle.CINNAMON ? GameText.resolve(ExplorerHome.COMPUTER_PLACE) : computerPlace();
        }
        if (dir.equals(ExplorerHome.LIBRARIES_KEY)) {
            return GameText.resolve(ExplorerHome.LIBRARIES_PLACE);
        }
        if (dir.equals(RECENT_KEY)) {
            return GameText.resolve(style == PanelStyle.GNOME ? FilesTexts.RECENT : FilesTexts.RECENT_FILES);
        }
        if (dir.equals(STARRED_KEY)) {
            return GameText.resolve(FilesTexts.STARRED);
        }
        if (dir.equals(ExplorerHome.OTHER_KEY)) {
            return GameText.resolve(ExplorerHome.OTHER_LOCATIONS);
        }
        // The home folder goes by "Home" in Dolphin, GNOME Files and Nemo, as their windows and path bars name it.
        if ((style == PanelStyle.KDE || style == PanelStyle.GNOME || style == PanelStyle.CINNAMON)
                && dir.equals(unixTree().homePath())) {
            return GameText.resolve(FileDialogTexts.HOME);
        }
        if (dir.equals(STORAGE_PLACE)) {
            return GameText.resolve(FilesTexts.STORAGE);
        }
        final ExplorerHome.Folder folder = personFolderHolding(dir);
        if (folder != null && folder.path().equals(dir)) {
            return folder.name();
        }
        if (dir.isEmpty()) {
            return explorer() ? onDrive(systemDiskName(), letterOf("")) : systemDiskName();
        }
        if (dir.equals(NET_ROOT)) {
            return GameText.resolve(FilesTexts.NETWORK);
        }
        if (onMedia() && dir.equals(mediaRoot())) {
            return volumeLabel(dir);
        }
        return onNetwork() ? netName(dir) : baseName(dir);
    }

    /* The system disk's name as the listing gives it, and Quince's own before the first listing has come. */
    private String systemDiskName() {
        for (final DiskFilesPayload.WireVolume v : volumes) {
            if (v.key().isEmpty()) {
                return GameText.resolve(v.label());
            }
        }
        return GameText.resolve(DiskFilesPayload.QUINCE_DISK);
    }

    @Override
    public int defaultWidth() {
        return twelve() ? AutopilotFiles.WINDOW_W : FilesLayout.DEFAULT_W;
    }

    @Override
    public int defaultHeight() {
        return twelve() ? AutopilotFiles.WINDOW_H : FilesLayout.DEFAULT_H;
    }

    @Override
    public int minWidth() {
        return FilesLayout.MIN_W;
    }

    @Override
    public int minHeight() {
        return FilesLayout.MIN_H;
    }

    /* Every dialog over the window counts: one that takes the clicks is one the desktop draws. */
    @Override
    public boolean modalActive() {
        return properties.isOpen() || format.isOpen() || emptyDrive.isOpen();
    }

    // navigation

    @Override
    public void onRestored() {
        FilesApps.register(this);
        request(dir); // the folder may have gained or lost files while the window was away
    }

    /** The folder, how it is shown and sorted, what is open in place in it and what is picked, by its path. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("folder", () -> dir, this::request)
                .text("view", this::viewShown, this::showView)
                .number("filter", () -> kindFilter, told -> {
                    kindFilter = told;
                    applyFilterAndSort();
                })
                .on("folders", () -> foldersShown, told -> foldersShown = told)
                .on("details", () -> detailsOpen, told -> detailsOpen = told)
                .on("aside", () -> asideAway, told -> asideAway = told)
                .on("information", () -> information, told -> information = told)
                .on("searching", () -> searching, told -> searching = told)
                .words("opened", () -> opened.stream().sorted().toList(), this::openAll)
                .words("picked", this::pickedPaths, told -> {
                    awaitedPick = told;
                    pickAwaited();
                })
                .text("tile", () -> homeChosen, told -> homeChosen = told)
                .number("home_scroll", () -> homeScroll, told -> homeScroll = Math.max(0, told))
                .panel("page", root);
    }

    /** Only the folder was kept before the machine kept the rest by name. */
    @Override
    public void restoreWords(final String state) {
        request(state);
    }

    /* How the folder is shown, in a word. */
    private String viewShown() {
        return columnView ? VIEW_COLUMNS : compactView ? VIEW_COMPACT : iconView ? VIEW_ICONS : VIEW_LIST;
    }

    private void showView(final String told) {
        switch (told) {
            case VIEW_COLUMNS -> columnView = true;
            case VIEW_COMPACT -> showCompact();
            case VIEW_ICONS -> showIcons(true);
            case VIEW_LIST -> showIcons(false);
            default -> { }
        }
    }

    /* Has the folders {@code told} open in place, and no other. */
    private void openAll(final List<String> told) {
        opened.retainAll(told);
        for (final String path : told) {
            if (opened.add(path)) {
                PacketDistributor.sendToServer(new RequestDiskFilesPayload(host, path));
            }
        }
        applyFilterAndSort();
    }

    /* What the rows picked are known by. */
    private List<String> pickedPaths() {
        final List<String> out = new ArrayList<>();
        for (final int row : bandRows.isEmpty() && selected >= 0 ? Set.of(selected) : bandRows) {
            if (row < rows.size()) {
                out.add(placeKey(rows.get(row)));
            }
        }
        return out;
    }

    /* Picks what somebody else at the machine picked, once the folder it is in is listed here. */
    private void pickAwaited() {
        if (awaitedPick == null || rows.isEmpty() && !awaitedPick.isEmpty()) {
            return;
        }
        bandRows.clear();
        selected = -1;
        for (int i = 0; i < rows.size(); i++) {
            if (awaitedPick.contains(placeKey(rows.get(i)))) {
                selected = i;
                bandRows.add(i);
            }
        }
        if (bandRows.size() == 1) {
            bandRows.clear();
        }
        awaitedPick = null;
    }

    private void request(final String target) {
        final boolean moved = !target.equals(dir);
        this.dir = target;
        this.selected = -1;
        this.homeChosen = "";
        this.homeScroll = 0;
        if (moved) {
            // The ribbon's commands were read from the place it dropped down on; the folders opened in place close.
            closeRibbon();
            opened.clear();
            openedFiles.clear();
            // What was looked for was looked for there: the folder gone to is shown whole.
            if (!search.query().isEmpty()) {
                search.reset();
            }
            searching = false;
            ExplorerHome.visited(host, target);
            // Opening a drive from Frames 95's My Computer explores it: the folder tree comes out beside it.
            if (homeForm() == ExplorerHome.Form.NINETY_FIVE && !target.equals(ExplorerHome.COMPUTER)) {
                foldersShown = true;
            }
        }
        fileList.setScroll(0);
        iconGrid.setScroll(0);
        properties.close();
        context.close();
        // Row indices are about to mean something else, so a sweep selection cannot survive.
        this.bandActive = false;
        this.bandRows.clear();
        if (Double.isNaN(awaitingSince)) {
            this.awaitingSince = MotionClock.now();
        }
        // This PC and Quick access are no folder: the disk's root is asked for, which brings every drive with it.
        PacketDistributor.sendToServer(new RequestDiskFilesPayload(host, askedDir()));
        if (bottomPaneH() > 0 && target.equals(ExplorerHome.COMPUTER)) {
            PacketDistributor.sendToServer(new RequestThisPcPayload(host));
        }
    }

    /** Takes the machine's name and parts, for Frames 7's details pane under Computer. */
    void acceptMachine(final ThisPcPayload payload) {
        if (payload.host().equals(host)) {
            this.machine = payload.machine();
        }
    }

    /** The folder this explorer has asked the disk for: the disk's root while it shows one of its own places. */
    public String askedDir() {
        return atHome() ? "" : dir;
    }

    /** The machine whose disk this explorer shows. */
    public IHostAddress host() {
        return host;
    }

    /** Whether this explorer is one a monitor in the world shows, and not the one of a screen the player is at. */
    boolean onFace() {
        return onFace;
    }

    /** Whether this one, on a monitor's face, asks its machine now: near enough, and not again so soon. */
    boolean faceAsksNow() {
        final long now = Util.getMillis();
        if (now - faceAskedAt < FaceReach.ASK_EVERY_MS || !FaceReach.near(host)) {
            return false;
        }
        faceAskedAt = now;
        return true;
    }

    /* At This PC, File Explorer's window wears This PC's icon, as the real one does. */
    @Override
    @Nullable
    public ResourceLocation placeIconId() {
        return explorer() && dir.equals(ExplorerHome.COMPUTER) ? THIS_PC : null;
    }

    /* The Linux file managers that go up by their path bar and list no ".." row: GNOME Files, Nemo and Dolphin. */
    private boolean pathBarStyle() {
        return seeker == null && (style == PanelStyle.GNOME || style == PanelStyle.CINNAMON
                || style == PanelStyle.KDE);
    }

    /* Whether it shows This PC, Quick access or the Libraries, which the explorer draws itself, not a folder's list. */
    private boolean atHome() {
        return dir.equals(ExplorerHome.COMPUTER) || dir.equals(ExplorerHome.QUICK)
                || dir.equals(ExplorerHome.LIBRARIES_KEY) || dir.equals(RECENT_KEY) || dir.equals(STARRED_KEY)
                || dir.equals(ExplorerHome.OTHER_KEY);
    }

    /*
     * Whether this explorer is the Frames' File Explorer, with This PC and Quick access of its own, its tree of folders
     * and drives, and its details pane.
     */
    private boolean explorer() {
        return seeker == null && !linux();
    }

    /** Navigates somewhere new: the current folder joins the back history and forward is cleared. */
    private void go(final String target) {
        // A drive with nothing in it is not entered on the Frames: they ask for a disk, or say it is not ready.
        if (emptyDriveAsked(target)) {
            return;
        }
        if (target.equals(dir)) {
            request(target);
            return;
        }
        back.add(dir);
        if (back.size() > HISTORY_MAX) {
            back.remove(0);
        }
        forward.clear();
        request(target);
    }

    /* On the Frames, an empty drive opened puts up the edition's dialog instead; true when it did. */
    private boolean emptyDriveAsked(final String target) {
        final int volume = volumeIndexOf(target);
        if (volume < 0 || !volumes.get(volume).noMedium() || !FRAMES_STYLES.contains(style)) {
            return false;
        }
        final DiskFilesPayload.WireVolume v = volumes.get(volume);
        emptyDrive.open(GameText.resolve(v.label()), v.letter(), v.key(), style == PanelStyle.FRAMES_95);
        return true;
    }

    /* Retry or OK: the drive is opened if something is in it now, else the machine is asked again. */
    private void emptyDriveAgain() {
        final int volume = volumeIndexOf(emptyDrive.key());
        if (volume >= 0 && !volumes.get(volume).noMedium()) {
            final String key = emptyDrive.key();
            emptyDrive.close();
            go(key);
        } else {
            request(dir);
        }
    }

    private void goBack() {
        if (back.isEmpty()) {
            return;
        }
        forward.add(dir);
        request(back.remove(back.size() - 1));
    }

    private void goForward() {
        if (forward.isEmpty()) {
            return;
        }
        back.add(dir);
        request(forward.remove(forward.size() - 1));
    }

    private void goUp() {
        if (atHome()) {
            return;
        }
        // On the Frames a drive's root is in This PC, so up from any drive, or from the network, lands there.
        final String computer = explorer() ? ExplorerHome.COMPUTER : "";
        if (dir.isEmpty()) {
            if (explorer()) {
                go(computer);
            }
            return;
        }
        // Up from a medium's root lands on This PC, i.e. the system-disk root with the drives listed.
        if (dir.startsWith("media:") && dir.indexOf('/') < 0) {
            go(computer);
            return;
        }
        // Up from the network lands on This PC too; up from a host lands on the network.
        if (dir.equals(NET_ROOT)) {
            go(computer);
            return;
        }
        if (onNetwork() && dir.indexOf('/') < 0) {
            go(NET_ROOT);
            return;
        }
        go(parentOf(dir));
    }

    /** The explorer's key for the other machines' shared folders. */
    private static final String NET_ROOT = "net:";

    /** The tree's key for the trash, which is no folder the explorer lists but a window the desktop opens. */
    private static final String TRASH_PLACE = "trash:";

    /** Dolphin's Recent Files, which the explorer lists from what was opened last. */
    private static final String RECENT_KEY = "recent:";
    /* GNOME Files' Starred, listed in its sidebar under Recent. */
    private static final String STARRED_KEY = "starred:";

    /* The navigation pane's chevron column, and how far a place's own rows sit in from it. */
    private static final int TREE_CHEVRON_W = 7;
    private static final int TREE_STEP = 4;

    /** The folder the machine keeps the network's stored items in, which the tree names in the player's language. */
    static final String STORAGE_KEY = "Storage";
    private static final String STORAGE_PLACE = STORAGE_KEY;

    private boolean onNetwork() {
        return dir.startsWith(NET_ROOT);
    }

    /** How deep a network path is: 0 for a host, 1 for a share, more below it; -1 for anything else. */
    private static int netDepth(final String path) {
        if (!path.startsWith(NET_ROOT)) {
            return -1;
        }
        int depth = 0;
        for (int i = NET_ROOT.length(); i < path.length(); i++) {
            if (path.charAt(i) == '/') {
                depth++;
            }
        }
        return depth;
    }

    /** The last name in a network path: the host, the share, or the entry below. */
    private static String netName(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 ? path.substring(slash + 1) : path.substring(NET_ROOT.length());
    }

    /** Opens the row of that name as a double-click would; false when nothing listed has it. */
    public boolean openNamed(final String name) {
        for (final Row r : rows) {
            if (r.name().equals(name) && (r.kind() == Kind.DIR || r.kind() == Kind.FILE)) {
                open(r);
                return true;
            }
        }
        return false;
    }

    private void toggleView() {
        iconView = !iconView;
        fileList.setScroll(0);
        iconGrid.setScroll(0);
    }

    private boolean onMedia() {
        return dir.startsWith("media:");
    }

    /** The key of the removable volume being browsed: a drive's medium or a docked disk; empty on the system disk. */
    private String mediaRoot() {
        final MediaVolume volume = MediaVolume.parse(dir);
        return volume == null ? "" : volume.key();
    }

    /** Whether the volume being browsed refuses writes: an installer's projection, or a pressed disc. */
    private boolean readOnlyVolume() {
        if (!onMedia()) {
            return false;
        }
        boolean anyFile = false;
        for (final Row r : allRows) {
            if (r.kind() == Kind.FILE && r.file() != null) {
                anyFile = true;
                if (!r.file().readOnly()) {
                    return false;
                }
            }
        }
        return anyFile;
    }

    // listing

    private void rebuild(final List<DiskFilesPayload.WireFile> files) {
        final List<Row> built = new ArrayList<>();
        programsHere.clear();
        // File Explorer lists no way up and keeps the Storage among its places, not in the system disk's root.
        if (dir.isEmpty() && !explorer()) {
            built.add(new Row(Kind.STORAGE, GameText.resolve(FilesTexts.STORAGE),
                    GameText.resolve(FilesTexts.STORED_ITEMS), "", FileIcons.Kind.FOLDER, null, null));
        } else if (!dir.isEmpty() && !explorer() && seeker == null && !pathBarStyle()
                && style != PanelStyle.DROIDIX) {
            /*
             * The way up, which no Quince lists: the classic systems' windows go up by their corner, and Quince OS
             * X's Seeker by its back button and its sidebar. GNOME Files, Nemo and Dolphin list none either: their
             * path bar and their up key go up.
             */
            built.add(new Row(Kind.UP, "..", GameText.resolve(FileDialogTexts.UP_ONE_LEVEL), "", FileIcons.Kind.UP,
                    null, null));
        }
        if (dir.isEmpty() && style == PanelStyle.CDE && seeker == null) {
            // CDE mounts each disk as a folder under /, by its name: /cdrom, /floppy, /data.
            for (final DiskFilesPayload.WireVolume v : volumes) {
                if (!v.key().isEmpty() && !v.key().equals(NET_ROOT)) {
                    final String mount = GameText.resolve(v.label()).toLowerCase(Locale.ROOT).replace(' ', '_');
                    built.add(new Row(Kind.DIR, mount, GameText.resolve(FilesTexts.MOUNTED_DISK), "",
                            FileIcons.Kind.FOLDER, new DiskFilesPayload.WireFile(v.key(), "", 0L, false, true),
                            null));
                }
            }
        }
        for (final DiskFilesPayload.WireFile f : files) {
            if (seeker != null && dir.isEmpty() && f.directory() && SEEKER_HIDDEN.contains(f.path())) {
                continue;
            }
            built.add(rowOf(f, 0));
        }
        this.allRows = built;
        applyFilterAndSort();
        // Enter rename on a freshly created item, once it shows up in the listing.
        if (pendingRename != null) {
            for (int i = 0; i < rows.size(); i++) {
                final Row r = rows.get(i);
                if ((r.kind() == Kind.FILE || r.kind() == Kind.DIR) && r.name().equals(pendingRename)) {
                    selected = i;
                    startRenameAt(i);
                    break;
                }
            }
            pendingRename = null;
        }
    }

    /*
     * Under a folder the Seeker's list has opened by its triangle, what it holds, a step in, its folders first and
     * each of them opened in turn when it is open too.
     */
    private void addOpened(final List<Row> out, final Row folder, final Comparator<Row> sorted) {
        if (folder.file() == null || !opened.contains(folder.file().path())) {
            return;
        }
        final List<Row> dirs = new ArrayList<>();
        final List<Row> files = new ArrayList<>();
        for (final DiskFilesPayload.WireFile f : openedFiles.getOrDefault(folder.file().path(), List.of())) {
            (f.directory() ? dirs : files).add(rowOf(f, folder.depth() + 1));
        }
        dirs.sort(sorted);
        files.sort(sorted);
        for (final Row inner : dirs) {
            out.add(inner);
            addOpened(out, inner, sorted);
        }
        out.addAll(files);
    }

    /* Opens a folder of the Seeker's list under its triangle, asking for what it holds, or closes it again. */
    private void toggleOpened(final Row folder) {
        if (folder.file() == null) {
            return;
        }
        final String path = folder.file().path();
        if (!opened.remove(path)) {
            opened.add(path);
            PacketDistributor.sendToServer(new RequestDiskFilesPayload(host, path));
        }
        applyFilterAndSort();
    }

    /** Takes the listing of a folder the Seeker's list has open under its triangle. */
    void acceptOpened(final DiskFilesPayload payload) {
        if (opened.contains(payload.dir())) {
            openedFiles.put(payload.dir(), List.copyOf(payload.files()));
            applyFilterAndSort();
        }
    }

    /* A folder's triangle in the Seeker's list: pointing right while it is shut, down while it is open. */
    private static void drawTriangle(final GuiGraphics g, final int x, final int y, final boolean open,
                                     final int ink) {
        for (int i = 0; i < 3; i++) {
            if (open) {
                g.fill(x + i, y + i, x + 5 - i, y + i + 1, ink);
            } else {
                g.fill(x + i, y + i, x + i + 1, y + 5 - i, ink);
            }
        }
    }

    /* Whether the list draws its folders with triangles that open them in place: the Seeker's list view. */
    private boolean triangles() {
        return seeker != null && !iconView;
    }

    /* A listed file or folder as a row, {@code depth} folders in under the one shown. */
    private Row rowOf(final DiskFilesPayload.WireFile f, final int depth) {
        if (f.directory()) {
            final boolean drive = f.path().startsWith("media:") && f.path().indexOf('/') < 0;
            final int net = netDepth(f.path());
            final String label = drive ? volumeLabel(f.path()) : net >= 0 ? netName(f.path()) : baseName(f.path());
            final TextKey kind = drive ? FilesTexts.REMOVABLE_DRIVE
                    : net == 0 ? FilesTexts.COMPUTER : net == 1 ? FilesTexts.SHARED_FOLDER : FileDialogTexts.FOLDER;
            return new Row(Kind.DIR, label, GameText.resolve(kind), "", FileIcons.Kind.FOLDER, f, null, depth);
        }
        if (f.projectsItem()) {
            final ItemStack stack = stackOf(f.itemId());
            return new Row(Kind.FILE, stack.isEmpty() ? baseName(f.path()) : stack.getHoverName().getString(),
                    GameText.resolve(FilesTexts.STORED_ITEM), GameText.resolve(FilesTexts.COUNT.with(f.count())),
                    FileIcons.Kind.DAT, f, stack.isEmpty() ? null : stack, depth);
        }
        return new Row(Kind.FILE, baseName(f.path()), typeLabel(f), sizeLabel(f), FileIcons.kindOf(f.ext()), f, null,
                depth);
    }

    /** Rebuilds the visible rows from the full listing: the search filter, then the sort, navigation rows first. */
    private void applyFilterAndSort() {
        final String needle = search.query();
        final List<Row> nav = new ArrayList<>();
        final List<Row> dirs = new ArrayList<>();
        final List<Row> files = new ArrayList<>();
        hidden = 0;
        for (final Row r : allRows) {
            if (r.kind() == Kind.UP || r.kind() == Kind.STORAGE) {
                if (needle.isEmpty()) {
                    nav.add(r);
                }
            } else if (style == PanelStyle.CDE && !showHidden && r.name().startsWith(".")) {
                // CDE's File Manager keeps the dot files out of sight unless its View shows them.
                hidden++;
            } else if (needle.isEmpty() || r.name().toLowerCase(Locale.ROOT).contains(needle)) {
                // Frames 11's Filter keeps the folders alone (1) or the files alone (2).
                if (r.kind() == Kind.DIR ? kindFilter != 2 : kindFilter != 1) {
                    (r.kind() == Kind.DIR ? dirs : files).add(r);
                }
            }
        }
        final Comparator<Row> order = switch (sortBy()) {
            case TYPE -> Comparator.comparing((Row r) -> r.type().toLowerCase(Locale.ROOT))
                    .thenComparing(r -> r.name().toLowerCase(Locale.ROOT));
            case SIZE -> Comparator.comparingLong((Row r) -> r.file() == null ? 0L
                    : (r.file().projectsItem() ? r.file().count() : r.file().weight()))
                    .thenComparing(r -> r.name().toLowerCase(Locale.ROOT));
            default -> Comparator.comparing((Row r) -> r.name().toLowerCase(Locale.ROOT));
        };
        final Comparator<Row> sorted = columns.ascending() ? order : order.reversed();
        dirs.sort(sorted);
        files.sort(sorted);
        final List<Row> out = new ArrayList<>(nav.size() + dirs.size() + files.size());
        out.addAll(nav);
        for (final Row folder : dirs) {
            out.add(folder);
            addOpened(out, folder, sorted);
        }
        out.addAll(files);
        final List<Row> before = this.rows;
        this.rows = out;
        followRows(before);
        pickAwaited();
        // The row being renamed follows its path through the rebuild.
        renaming = renamePath == null ? -1 : indexOfPath(renamePath);
    }

    /*
     * What the player picked, swept, opened a menu on or is dragging stays that file through a rebuild: a listing that
     * comes while a menu is open puts other files at the same rows, and Delete on it must not reach one of those.
     */
    private void followRows(final List<Row> before) {
        if (selected < 0 && ctxRow < 0 && dragRow < 0 && bandRows.isEmpty()) {
            return;
        }
        final Map<String, Integer> places = new HashMap<>();
        for (int i = 0; i < rows.size(); i++) {
            places.putIfAbsent(placeKey(rows.get(i)), i);
        }
        selected = placeNow(before, selected, places);
        ctxRow = placeNow(before, ctxRow, places);
        dragRow = placeNow(before, dragRow, places);
        final List<Integer> swept = List.copyOf(bandRows);
        bandRows.clear();
        for (final int row : swept) {
            final int now = placeNow(before, row, places);
            if (now >= 0) {
                bandRows.add(now);
            }
        }
    }

    /* Where the row that was at {@code index} is among the rows now, or -1 when it is not there any more. */
    private static int placeNow(final List<Row> before, final int index, final Map<String, Integer> places) {
        return index < 0 || index >= before.size() ? -1 : places.getOrDefault(placeKey(before.get(index)), -1);
    }

    /* What a row is known by from one listing to the next: its path, or for the way up and the Storage which it is. */
    private static String placeKey(final Row r) {
        return r.file() == null ? "\n" + r.kind().name() : r.file().path();
    }

    private SortBy sortBy() {
        // The header's columns are Name, Type and Size, in that order.
        return switch (columns.sortColumn()) {
            case 1 -> SortBy.TYPE;
            case 2 -> SortBy.SIZE;
            default -> SortBy.NAME;
        };
    }

    private int indexOfPath(final String path) {
        for (int i = 0; i < rows.size(); i++) {
            final Row r = rows.get(i);
            if (r.file() != null && r.file().path().equals(path)) {
                return i;
            }
        }
        return -1;
    }

    private static ItemStack stackOf(final String itemId) {
        final ResourceLocation id = ResourceLocation.tryParse(itemId);
        if (id == null) {
            return ItemStack.EMPTY;
        }
        return BuiltInRegistries.ITEM.getOptional(id).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    /** What a kind of file is called in the Type column and in a New menu: "Text" for a .txt. */
    public static String typeLabel(final FileType type) {
        return typeLabel(new DiskFilesPayload.WireFile("new." + type.extension(), type.extension(), 0, false, false,
                "", 0));
    }

    /** What a file is called in the Type column, by its extension, for any window that lists files the same way. */
    public static String typeLabel(final DiskFilesPayload.WireFile f) {
        final TextKey name = FileType.of(f.ext()).typeName();
        /*
         * A language names its own files. Whatever is registered gets this for nothing, and the
         * explorer stops needing to know which language the machines happen to speak.
         */
        if (name != null) {
            return GameText.resolve(name.text());
        }
        final FileKindDef brought = BroughtFileKinds.of(f.ext());
        return brought != null ? GameText.resolve(brought.name().text()) : languageLabel(f.ext());
    }

    private static String sizeLabel(final DiskFilesPayload.WireFile f) {
        if (f.readOnly() && f.weight() == 0L) {
            return "-";
        }
        return GameText.resolve(FileDialogTexts.SIZE.with(f.weight()));
    }

    private String volumeLabel(final String key) {
        for (final DiskFilesPayload.WireVolume v : volumes) {
            if (v.key().equals(key)) {
                return GameText.resolve(v.label());
            }
        }
        return GameText.resolve(DiskFilesPayload.REMOVABLE_DRIVE);
    }

    /* A volume's name with its drive letter after it, or on its own where the desktop has no letters. */
    private static String onDrive(final String label, final String letter) {
        return DrivePaths.onDrive(label, letter);
    }

    /** The drive letter of a volume: the system disk is C:, then the media in the order the tree lists them. */
    private String letterOf(final String key) {
        return key.equals(NET_ROOT) ? "" : DrivePaths.letterOf(linux(), volumes, key);
    }

    private boolean linux() {
        return skin.unixLike();
    }

    private boolean isSelected(final int index) {
        return index == selected || bandRows.contains(index);
    }

    // the drive tree

    private List<TreeItem> tree() {
        if (seeker != null) {
            return seekerSidebar();
        }
        if (explorer()) {
            return explorerTree();
        }
        if (style == PanelStyle.KDE) {
            return dolphinPlaces();
        }
        if (style == PanelStyle.GNOME) {
            return gnomeSidebar();
        }
        if (style == PanelStyle.CINNAMON) {
            return nemoSidebar();
        }
        if (style == PanelStyle.DROIDIX) {
            return droidixRail();
        }
        final List<TreeItem> out = new ArrayList<>();
        out.add(new TreeItem(GameText.resolve(FilesTexts.QUICK_ACCESS), "", true, false, -1));
        out.add(new TreeItem(GameText.resolve(FileDialogTexts.DESKTOP), desktopDirAt(host, !linux()), false, false,
                -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.STORAGE), STORAGE_PLACE, false, false, -1));
        // The trash is a place of the desktop, opened in a window of its own; a file dropped on it is deleted.
        out.add(new TreeItem(trashName(), TRASH_PLACE, false, false, -1));
        out.add(new TreeItem(computerPlace(), "", true, false, -1));
        for (int i = 0; i < volumes.size(); i++) {
            final DiskFilesPayload.WireVolume v = volumes.get(i);
            // The network is the section below, with its shared folders; it is not a drive of this machine.
            if (!v.key().equals(NET_ROOT)) {
                out.add(new TreeItem(onDrive(GameText.resolve(v.label()), letterOf(v.key())), v.key(),
                        false, v.removable(), i));
            }
        }
        out.add(new TreeItem(GameText.resolve(FilesTexts.NETWORK), "", true, false, -1));
        out.add(new TreeItem(GameText.resolve(linux() ? FilesTexts.SHARES : FilesTexts.SHARED_FOLDERS), NET_ROOT,
                false, false, -1));
        return out;
    }

    /**
     * Quince OS X's sidebar, as its Seeker had it: the disks and the network under DEVICES, then under PLACES the
     * folders a person keeps going back to, in the tree Quince OS X and quinceOS lay down.
     */
    private List<TreeItem> seekerSidebar() {
        final List<TreeItem> out = new ArrayList<>();
        out.add(new TreeItem(GameText.resolve(FileDialogTexts.DEVICES_HEADING), "", true, false, -1));
        for (int i = 0; i < volumes.size(); i++) {
            final DiskFilesPayload.WireVolume v = volumes.get(i);
            // The network the listing names among the volumes is the one row below, always there.
            if (!v.key().equals(NET_ROOT)) {
                out.add(new TreeItem(GameText.resolve(v.label()), v.key(), false, v.removable(), i));
            }
        }
        out.add(new TreeItem(GameText.resolve(FilesTexts.NETWORK), NET_ROOT, false, false, -1));
        out.add(new TreeItem(GameText.resolve(FileDialogTexts.PLACES), "", true, false, -1));
        final UnixTree tree = UnixTree.QUINCE_X;
        out.add(new TreeItem(GameText.resolve(FileDialogTexts.DESKTOP), tree.desktopPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FileDialogTexts.HOME), tree.homePath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(QuinceShell.APPLICATIONS), QuinceShell.APPLICATIONS_DIR, false, false,
                -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.DOCUMENTS), tree.documentsPath(), false, false, -1));
        return out;
    }

    /**
     * The Frames' navigation pane: Quick access over the folders pinned to it, This PC over a person's six folders and
     * every drive, then the Network, each place a row of its own the way File Explorer lists them.
     */
    private List<TreeItem> explorerTree() {
        if (homeForm() == ExplorerHome.Form.SEVEN) {
            return sevenTree();
        }
        if (homeForm() == ExplorerHome.Form.XP || homeForm() == ExplorerHome.Form.NINETY_FIVE) {
            return classicTree();
        }
        if (twelve()) {
            return twelvePlaces();
        }
        final boolean eleven = homeForm() == ExplorerHome.Form.ELEVEN;
        final List<TreeItem> out = new ArrayList<>();
        out.add(new TreeItem(homeName(), ExplorerHome.QUICK, false, false, -1));
        if (eleven) {
            // Frames 11's Gallery is the pictures, shown by themselves.
            out.add(new TreeItem(GameText.resolve(ExplorerHome.GALLERY), framesTree().pictures(), false, false,
                    -1));
        }
        for (final ExplorerHome.Folder pinned : pinnedFolders()) {
            out.add(new TreeItem(pinned.name(), pinned.path(), false, false, -1));
        }
        out.add(new TreeItem(computerPlace(), ExplorerHome.COMPUTER, false, false, -1));
        // Frames 11 keeps a person's folders pinned above and lists only the drives under This PC.
        for (final ExplorerHome.Folder folder : eleven ? List.<ExplorerHome.Folder>of() : personFolders()) {
            out.add(new TreeItem(folder.name(), folder.path(), false, false, -1));
        }
        for (int i = 0; i < volumes.size(); i++) {
            final DiskFilesPayload.WireVolume v = volumes.get(i);
            // The network the listing names among the volumes is the one row below: listed here too, it showed twice.
            if (!v.key().equals(NET_ROOT)) {
                out.add(new TreeItem(onDrive(GameText.resolve(v.label()), letterOf(v.key())), v.key(),
                        false, v.removable(), i));
            }
        }
        out.add(new TreeItem(GameText.resolve(FilesTexts.NETWORK), NET_ROOT, false, false, -1));
        return out;
    }

    /* Whether it is Frames 12's, whose bars and places its face draws. */
    private boolean twelve() {
        return this.skin != null && this.skin.twelve();
    }

    /*
     * Frames 12's places: its Home and the folders a person goes to, then the computer, the drives put into it beside
     * its own disk, and the network. The disk itself is a press away, in This PC.
     */
    private List<TreeItem> twelvePlaces() {
        final List<ExplorerHome.Folder> person = personFolders();
        final List<TreeItem> out = new ArrayList<>();
        out.add(new TreeItem(homeName(), ExplorerHome.QUICK, false, false, -1));
        for (final int which : new int[] {4, 2, 1, 3}) {
            out.add(new TreeItem(person.get(which).name(), person.get(which).path(), false, false, -1));
        }
        out.add(new TreeItem("", "", true, false, -1));
        out.add(new TreeItem(computerPlace(), ExplorerHome.COMPUTER, false, false, -1));
        for (int i = 0; i < volumes.size(); i++) {
            final DiskFilesPayload.WireVolume v = volumes.get(i);
            if (!v.key().isEmpty() && !v.key().equals(NET_ROOT)) {
                out.add(new TreeItem(onDrive(GameText.resolve(v.label()), letterOf(v.key())), v.key(), false,
                        v.removable(), i));
            }
        }
        out.add(new TreeItem(GameText.resolve(FilesTexts.NETWORK), NET_ROOT, false, false, -1));
        return out;
    }

    /* What one of those places is, and whether the folder shown is in it. */
    private FilesFace.Place twelvePlace(final TreeItem item) {
        if (item.section()) {
            return new FilesFace.Place(FilesFace.Kind.GAP, "", false, false, -1);
        }
        final List<ExplorerHome.Folder> person = personFolders();
        final String target = item.target();
        final ExplorerHome.Folder holding = personFolderHolding(dir);
        final boolean listed = holding != null && !holding.equals(person.get(0)) && !holding.equals(person.get(5));
        final boolean volume = isVolumeItem(item);
        final boolean here = target.equals(dir) || listed && target.equals(holding.path())
                || volume && isCurrentVolume(target) || target.equals(NET_ROOT) && onNetwork()
                || target.equals(ExplorerHome.COMPUTER) && onSystemDisk() && !atHome() && !listed;
        final FilesFace.Kind kind = volume ? FilesFace.Kind.DRIVE
                : target.equals(ExplorerHome.QUICK) ? FilesFace.Kind.HOME
                : target.equals(ExplorerHome.COMPUTER) ? FilesFace.Kind.COMPUTER
                : target.equals(NET_ROOT) ? FilesFace.Kind.NETWORK
                : target.equals(person.get(4).path()) ? FilesFace.Kind.PICTURES
                : target.equals(person.get(2).path()) ? FilesFace.Kind.DOWNLOADS
                : target.equals(person.get(1).path()) ? FilesFace.Kind.DOCUMENTS : FilesFace.Kind.MUSIC;
        return new FilesFace.Place(kind, item.label(), here, item.removable(), -1);
    }

    /* Which system's explorer this is, for the places it draws itself. */
    private ExplorerHome.Form homeForm() {
        if (style == null) {
            return ExplorerHome.Form.TEN;
        }
        return switch (style) {
            case FRAMES_11 -> ExplorerHome.Form.ELEVEN;
            case FRAMES_7 -> ExplorerHome.Form.SEVEN;
            case FRAMES_XP -> ExplorerHome.Form.XP;
            case FRAMES_95 -> ExplorerHome.Form.NINETY_FIVE;
            case CINNAMON -> ExplorerHome.Form.NEMO;
            default -> ExplorerHome.Form.TEN;
        };
    }

    /* What the explorer's own home is called: Quick access, on Frames 11 Home, on Frames 7 its Favorites. */
    private String homeName() {
        return GameText.resolve(switch (homeForm()) {
            case ELEVEN -> ExplorerHome.HOME;
            case SEVEN -> ExplorerHome.FAVORITES_PLACE;
            default -> FilesTexts.QUICK_ACCESS;
        });
    }

    /* Whether a row of the navigation pane is one of the places the others sit under. */
    private static boolean placeRow(final TreeItem item) {
        return item.target().equals(ExplorerHome.QUICK) || item.target().equals(ExplorerHome.COMPUTER)
                || item.target().equals(NET_ROOT) || item.target().equals(ExplorerHome.LIBRARIES_KEY);
    }

    /*
     * Frames XP's and 95's All Folders: the desktop's own things, My Documents on Frames XP, My Computer over its
     * drives and the network's storage, then the network places.
     */
    private List<TreeItem> classicTree() {
        final List<TreeItem> out = new ArrayList<>();
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DESKTOP), framesTree().desktop(), false, false,
                -1));
        if (homeForm() == ExplorerHome.Form.XP) {
            out.add(new TreeItem(GameText.resolve(FilesTexts.MY_DOCUMENTS), framesTree().documents(), false,
                    false, -1));
        }
        out.add(new TreeItem(computerPlace(), ExplorerHome.COMPUTER, false, false, -1));
        for (int i = 0; i < volumes.size(); i++) {
            final DiskFilesPayload.WireVolume v = volumes.get(i);
            if (!v.key().equals(NET_ROOT)) {
                out.add(new TreeItem(onDrive(GameText.resolve(v.label()), letterOf(v.key())), v.key(), false,
                        v.removable(), i));
            }
        }
        if (!network.isEmpty()) {
            out.add(new TreeItem(GameText.resolve(ExplorerHome.NETWORK_DRIVE_NAME.with(network)), STORAGE_PLACE,
                    false, false, -1));
        }
        out.add(new TreeItem(GameText.resolve(homeForm() == ExplorerHome.Form.XP ? FilesTexts.NETWORK_PLACES
                : FilesTexts.NETWORK_NEIGHBORHOOD), NET_ROOT, false, false, -1));
        return out;
    }

    /*
     * Dolphin's Places panel, in its sections: Places (the home and its folders, the trash), Remote (the network and
     * its storage), Recent, and Devices (each drive, a bar of how full it is under its name).
     */
    private List<TreeItem> dolphinPlaces() {
        final UnixTree tree = unixTree();
        final List<TreeItem> out = new ArrayList<>();
        out.add(new TreeItem(GameText.resolve(FilesTexts.PLACES), "", true, false, -1));
        out.add(new TreeItem(GameText.resolve(FileDialogTexts.HOME), tree.homePath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DESKTOP), tree.desktopPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DOCUMENTS), tree.documentsPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DOWNLOADS), tree.homePath() + "/Downloads", false,
                false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_MUSIC), tree.musicPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_PICTURES), tree.picturesPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_VIDEOS), tree.homePath() + "/Videos", false, false,
                -1));
        out.add(new TreeItem(trashName(), TRASH_PLACE, false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.REMOTE), "", true, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.NETWORK), NET_ROOT, false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.STORAGE), STORAGE_PLACE, false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.RECENT), "", true, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.RECENT_FILES), RECENT_KEY, false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.DEVICES), "", true, false, -1));
        for (int i = 0; i < volumes.size(); i++) {
            final DiskFilesPayload.WireVolume v = volumes.get(i);
            if (!v.key().equals(NET_ROOT)) {
                out.add(new TreeItem(GameText.resolve(v.label()), v.key(), false, v.removable(), i));
            }
        }
        return out;
    }

    /*
     * GNOME Files' sidebar: Recent, the home and its folders, the trash; then every drive, an eject on what can be
     * taken out; then Other Locations, a gap between the three.
     */
    private List<TreeItem> gnomeSidebar() {
        final UnixTree tree = unixTree();
        final List<TreeItem> out = new ArrayList<>();
        out.add(new TreeItem(GameText.resolve(FilesTexts.RECENT), RECENT_KEY, false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.STARRED), STARRED_KEY, false, false, -1));
        out.add(new TreeItem(GameText.resolve(FileDialogTexts.HOME), tree.homePath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DESKTOP), tree.desktopPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DOCUMENTS), tree.documentsPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DOWNLOADS), tree.homePath() + "/Downloads", false,
                false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_MUSIC), tree.musicPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_PICTURES), tree.picturesPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_VIDEOS), tree.homePath() + "/Videos", false, false,
                -1));
        out.add(new TreeItem(trashName(), TRASH_PLACE, false, false, -1));
        out.add(new TreeItem("", "", true, false, -1));
        for (int i = 0; i < volumes.size(); i++) {
            final DiskFilesPayload.WireVolume v = volumes.get(i);
            if (!v.key().equals(NET_ROOT) && !v.key().isEmpty()) {
                out.add(new TreeItem(GameText.resolve(v.label()), v.key(), false, v.removable(), i));
            }
        }
        // One gap and not two where no drive stands between them.
        if (!out.getLast().section()) {
            out.add(new TreeItem("", "", true, false, -1));
        }
        out.add(new TreeItem(GameText.resolve(ExplorerHome.OTHER_LOCATIONS), ExplorerHome.OTHER_KEY, false, false,
                -1));
        return out;
    }

    /* The Unix tree of the system installed on the machine, which says where its home and its folders are. */
    private UnixTree unixTree() {
        if (ClientHosts.at(host) instanceof IOsHost machine && machine.installedOs() != null) {
            return UnixTree.of(machine.installedOs().platform(), machine.installedOs().familyRank());
        }
        return UnixTree.HOME_AND_MEDIA;
    }

    /* Frames 7's libraries: the documents, the music, the pictures and the videos. */
    private List<ExplorerHome.Folder> libraries() {
        final List<ExplorerHome.Folder> person = personFolders();
        return List.of(person.get(1), person.get(3), person.get(4), person.get(5));
    }

    /*
     * Frames 7's navigation pane: the Favorites over the desktop and the downloads, the Libraries over their four,
     * the Computer over its drives and the network's storage, then the Network.
     */
    private List<TreeItem> sevenTree() {
        final List<ExplorerHome.Folder> person = personFolders();
        final List<TreeItem> out = new ArrayList<>();
        out.add(new TreeItem(homeName(), ExplorerHome.QUICK, false, false, -1));
        out.add(new TreeItem(person.get(0).name(), person.get(0).path(), false, false, -1));
        out.add(new TreeItem(person.get(2).name(), person.get(2).path(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(ExplorerHome.LIBRARIES_PLACE), ExplorerHome.LIBRARIES_KEY, false,
                false, -1));
        for (final ExplorerHome.Folder library : libraries()) {
            out.add(new TreeItem(library.name(), library.path(), false, false, -1));
        }
        out.add(new TreeItem(computerPlace(), ExplorerHome.COMPUTER, false, false, -1));
        for (int i = 0; i < volumes.size(); i++) {
            final DiskFilesPayload.WireVolume v = volumes.get(i);
            if (!v.key().equals(NET_ROOT)) {
                out.add(new TreeItem(onDrive(GameText.resolve(v.label()), letterOf(v.key())), v.key(),
                        false, v.removable(), i));
            }
        }
        if (!network.isEmpty()) {
            out.add(new TreeItem(GameText.resolve(ExplorerHome.STORAGE_SHARE.with(network)), STORAGE_PLACE, false,
                    false, -1));
        }
        out.add(new TreeItem(GameText.resolve(FilesTexts.NETWORK), NET_ROOT, false, false, -1));
        return out;
    }

    /** A person's six folders, as This PC shows them and lists them in the navigation pane. */
    private List<ExplorerHome.Folder> personFolders() {
        final String pc = computerPlace();
        return List.of(
                new ExplorerHome.Folder(GameText.resolve(FilesTexts.FOLDER_DESKTOP), framesTree().desktop(),
                        FolderMark.DESKTOP, pc),
                new ExplorerHome.Folder(GameText.resolve(FilesTexts.FOLDER_DOCUMENTS), framesTree().documents(),
                        FolderMark.DOCUMENTS, pc),
                new ExplorerHome.Folder(GameText.resolve(FilesTexts.FOLDER_DOWNLOADS), framesTree().downloads(),
                        FolderMark.DOWNLOADS, pc),
                new ExplorerHome.Folder(GameText.resolve(FilesTexts.FOLDER_MUSIC), framesTree().music(),
                        FolderMark.MUSIC, pc),
                new ExplorerHome.Folder(GameText.resolve(FilesTexts.FOLDER_PICTURES), framesTree().pictures(),
                        FolderMark.PICTURES, pc),
                new ExplorerHome.Folder(GameText.resolve(FilesTexts.FOLDER_VIDEOS), framesTree().videos(),
                        FolderMark.VIDEOS, pc));
    }

    /**
     * What Quick access keeps pinned: the desktop, the downloads, the documents and the pictures, on Frames 11 the
     * music and the videos too, then the Storage.
     */
    private List<ExplorerHome.Folder> pinnedFolders() {
        final List<ExplorerHome.Folder> person = personFolders();
        final List<ExplorerHome.Folder> out = new ArrayList<>(List.of(person.get(0), person.get(2), person.get(1),
                person.get(4)));
        if (homeForm() == ExplorerHome.Form.ELEVEN) {
            out.add(person.get(3));
            out.add(person.get(5));
        }
        out.add(new ExplorerHome.Folder(GameText.resolve(FilesTexts.STORAGE), STORAGE_PLACE, FolderMark.STORAGE,
                network.isEmpty() ? GameText.resolve(FilesTexts.NETWORK) : network));
        return out;
    }

    /**
     * Quick access's folders: those pinned, then those gone to most, each with the place it lives under. Frames 11's
     * Home shows a person's six folders under its Quick access.
     */
    private List<ExplorerHome.Folder> quickFolders() {
        if (homeForm() == ExplorerHome.Form.ELEVEN) {
            final List<ExplorerHome.Folder> person = personFolders();
            return List.of(person.get(0), person.get(2), person.get(1), person.get(4), person.get(3), person.get(5));
        }
        final List<ExplorerHome.Folder> out = new ArrayList<>(pinnedFolders());
        final List<String> pinnedPaths = new ArrayList<>();
        for (final ExplorerHome.Folder pinned : out) {
            pinnedPaths.add(pinned.path());
        }
        for (final String path : ExplorerHome.frequentFolders(host, pinnedPaths)) {
            out.add(new ExplorerHome.Folder(baseName(path), path, FolderMark.PLAIN, whereOf(path)));
        }
        return out;
    }

    /** The files opened last on this machine, each with the place it lives under. */
    private List<ExplorerHome.Folder> recentFiles() {
        final List<ExplorerHome.Folder> out = new ArrayList<>();
        for (final String path : ExplorerHome.recentFiles(host)) {
            out.add(new ExplorerHome.Folder(FsPaths.fileName(path), path, FolderMark.PLAIN, whereOf(path)));
        }
        return out;
    }

    /* The files and folders starred on this machine, as GNOME Files' Starred lists them. */
    private List<ExplorerHome.Folder> starredFiles() {
        final List<ExplorerHome.Folder> out = new ArrayList<>();
        for (final String path : ExplorerHome.starred(host)) {
            out.add(new ExplorerHome.Folder(FsPaths.fileName(path), path, FolderMark.PLAIN, whereOf(path)));
        }
        return out;
    }

    /*
     * Where a folder or a file lives, as Quick access writes it: under one of a person's folders as This PC names it
     * (This PC\Documents\Scans), else by its path on its drive.
     */
    private String whereOf(final String path) {
        final String parent = parentOf(path);
        final ExplorerHome.Folder folder = personFolderHolding(parent);
        return folder == null ? displayPath(parent)
                : (folder.where() + "\\" + folder.name() + parent.substring(folder.path().length())).replace('/', '\\');
    }

    /* What the machine's own drives are listed under: This PC, or on a Unix desktop its devices. */
    private String computerPlace() {
        if (linux()) {
            return GameText.resolve(FileDialogTexts.DEVICES);
        }
        return GameText.resolve(switch (homeForm()) {
            case SEVEN -> ExplorerHome.COMPUTER_PLACE;
            case XP, NINETY_FIVE -> ExplorerHome.MY_COMPUTER;
            default -> FileDialogTexts.THIS_PC;
        });
    }

    private static boolean isVolumeItem(final TreeItem item) {
        return !item.section() && item.volumeIndex() >= 0;
    }

    /** The index in the tree of the volume with {@code volumeIndex}, or -1. */
    private int treeRowOfVolume(final int volumeIndex) {
        final List<TreeItem> items = tree();
        for (int i = 0; i < items.size(); i++) {
            if (isVolumeItem(items.get(i)) && items.get(i).volumeIndex() == volumeIndex) {
                return i;
            }
        }
        return -1;
    }

    /** The crumbs of the current path, from the root to here. */
    private List<Breadcrumbs.Crumb> crumbs() {
        if (explorer()) {
            return explorerCrumbs();
        }
        final List<Breadcrumbs.Crumb> out = new ArrayList<>();
        if (atHome()) {
            out.add(new Breadcrumbs.Crumb(placeName(), dir));
            return out;
        }
        if (onNetwork()) {
            out.add(new Breadcrumbs.Crumb(computerPlace(), ""));
            out.add(new Breadcrumbs.Crumb(GameText.resolve(FilesTexts.NETWORK), NET_ROOT));
            String acc = NET_ROOT;
            for (final String seg : dir.substring(NET_ROOT.length()).split("/")) {
                if (seg.isEmpty()) {
                    continue;
                }
                acc = acc.equals(NET_ROOT) ? NET_ROOT + seg : acc + "/" + seg;
                out.add(new Breadcrumbs.Crumb(seg, acc));
            }
            return out;
        }
        if (onMedia()) {
            final String rootKey = mediaRoot();
            out.add(new Breadcrumbs.Crumb(computerPlace(), ""));
            out.add(new Breadcrumbs.Crumb(onDrive(volumeLabel(rootKey), letterOf(rootKey)), rootKey));
            final int slash = dir.indexOf('/');
            if (slash >= 0) {
                String acc = rootKey;
                for (final String seg : dir.substring(slash + 1).split("/")) {
                    if (seg.isEmpty()) {
                        continue;
                    }
                    acc = acc + "/" + seg;
                    out.add(new Breadcrumbs.Crumb(seg, acc));
                }
            }
            return out;
        }
        /*
         * GNOME's Files, Nemo and Dolphin start a place in the home at Home, the folders under it after it, as their
         * path bars do; a place elsewhere starts at the root.
         */
        final String home = unixTree().homePath();
        if (pathBarStyle() && (dir.equals(home) || dir.startsWith(home + "/"))) {
            out.add(new Breadcrumbs.Crumb(GameText.resolve(FileDialogTexts.HOME), home));
            String acc = home;
            for (final String seg : dir.substring(home.length()).split("/")) {
                if (!seg.isEmpty()) {
                    acc = acc + "/" + seg;
                    out.add(new Breadcrumbs.Crumb(seg, acc));
                }
            }
            return out;
        }
        out.add(new Breadcrumbs.Crumb(linux() ? "/" : GameText.resolve(FileDialogTexts.LOCAL_DISK), ""));
        if (!dir.isEmpty()) {
            String acc = "";
            for (final String seg : dir.split("/")) {
                if (seg.isEmpty()) {
                    continue;
                }
                acc = acc.isEmpty() ? seg : acc + "/" + seg;
                out.add(new Breadcrumbs.Crumb(seg, acc));
            }
        }
        return out;
    }

    /*
     * File Explorer's trail: Quick access on its own; everything else from This PC, through one of a person's folders
     * when the place is in one (This PC > Documents > Scans), else through its drive (This PC > Local Disk (C:) >
     * Program Files), or through the Network.
     */
    private List<Breadcrumbs.Crumb> explorerCrumbs() {
        final List<Breadcrumbs.Crumb> out = new ArrayList<>();
        if (dir.equals(ExplorerHome.QUICK)) {
            out.add(new Breadcrumbs.Crumb(homeName(), ExplorerHome.QUICK));
            return out;
        }
        // Frames 7 reaches a person's documents, music, pictures and videos through their libraries.
        final ExplorerHome.Folder library = homeForm() == ExplorerHome.Form.SEVEN ? personFolderHolding(dir) : null;
        if (dir.equals(ExplorerHome.LIBRARIES_KEY) || library != null && libraries().contains(library)) {
            out.add(new Breadcrumbs.Crumb(GameText.resolve(ExplorerHome.LIBRARIES_PLACE), ExplorerHome.LIBRARIES_KEY));
            if (library != null) {
                out.add(new Breadcrumbs.Crumb(library.name(), library.path()));
                String acc = library.path();
                for (final String seg : dir.substring(library.path().length()).split("/")) {
                    if (!seg.isEmpty()) {
                        acc = acc + "/" + seg;
                        out.add(new Breadcrumbs.Crumb(seg, acc));
                    }
                }
            }
            return out;
        }
        out.add(new Breadcrumbs.Crumb(computerPlace(), ExplorerHome.COMPUTER));
        if (dir.equals(ExplorerHome.COMPUTER) || dir.equals(STORAGE_PLACE)) {
            if (dir.equals(STORAGE_PLACE)) {
                out.add(new Breadcrumbs.Crumb(GameText.resolve(FilesTexts.STORAGE), STORAGE_PLACE));
            }
            return out;
        }
        String root = "";
        String rest = dir;
        if (onNetwork()) {
            out.set(0, new Breadcrumbs.Crumb(GameText.resolve(FilesTexts.NETWORK), NET_ROOT));
            root = NET_ROOT;
            rest = dir.substring(NET_ROOT.length());
        } else if (onMedia()) {
            root = mediaRoot();
            out.add(new Breadcrumbs.Crumb(onDrive(volumeLabel(root), letterOf(root)), root));
            final int slash = dir.indexOf('/');
            rest = slash < 0 ? "" : dir.substring(slash + 1);
        } else {
            final ExplorerHome.Folder folder = personFolderHolding(dir);
            if (folder != null) {
                // Frames 11 starts a person's folder's trail at the folder itself.
                if (homeForm() == ExplorerHome.Form.ELEVEN && !twelve()) {
                    out.clear();
                }
                out.add(new Breadcrumbs.Crumb(folder.name(), folder.path()));
                root = folder.path();
                rest = dir.substring(folder.path().length());
            } else {
                out.add(new Breadcrumbs.Crumb(onDrive(systemDiskName(), letterOf("")), ""));
            }
        }
        String acc = root;
        for (final String seg : rest.split("/")) {
            if (!seg.isEmpty()) {
                acc = acc.isEmpty() || acc.equals(NET_ROOT) ? acc + seg : acc + "/" + seg;
                out.add(new Breadcrumbs.Crumb(seg, acc));
            }
        }
        return out;
    }

    /* The one of a person's folders the place is, or is inside; null for anywhere else. */
    @Nullable
    private ExplorerHome.Folder personFolderHolding(final String path) {
        for (final ExplorerHome.Folder folder : personFolders()) {
            if (path.equals(folder.path()) || path.startsWith(folder.path() + "/")) {
                return folder;
            }
        }
        return null;
    }

    // rendering

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        openPendingProperties();
        lastX = x;
        lastY = y;
        contentW = width;
        // Dolphin's Split gives the list half of what the tree leaves, the second view the other half.
        final int treeW = face == null ? FilesLayout.listX() : face.sideW() + 1;
        listWidth = split != null ? treeW + (width - treeW) / 2 - 1
                : width - detailsPaneW(width);
        contentH = height;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        if (face != null) {
            layoutFace(face, x, y, width, height, font);
        } else {
            layout(x, y, width, height, font);
        }
        if (seeker != null) {
            drawSeeker(g, font, x, y, width, height);
        } else if (face != null) {
            drawFace(face, g, font, x, y, width, height, mouseX, mouseY);
        } else {
            drawSurfaces(g, font, x, y, width, height, mouseX, mouseY);
        }

        dropTarget = dragging && !iconView ? folderRowAt(dragMx, dragMy) : -1;
        root.render(g, ctx);
        if (seeker != null) {
            drawSeekerBar(g);
            drawColumns(g, font);
        }
        drawThrobber(g, x, y, width);
        drawNothingFound(g, font);

        // The rubber band, over the rows it is selecting.
        if (bandActive) {
            final int[] b = bandRect();
            g.fill(b[0], b[1], b[0] + b[2], b[1] + b[3], PALETTE.get().bandFill());
            Draw.outline(g, b[0], b[1], b[2], b[3], PALETTE.get().bandEdge());
        }
        if (dragging && dragRow >= 0 && dragRow < rows.size()) {
            final String label = rows.get(dragRow).name();
            final int gw = font.width(label) + 6;
            final int gx = (int) dragMx + 6;
            final int gy = (int) dragMy + 2;
            g.fill(gx, gy, gx + gw, gy + 11, PALETTE.get().ghost());
            Draw.text(g, font, label, gx + 3, gy + 2, PALETTE.get().ghostInk());
        }
        if (ribbonTab != null) {
            drawRibbonBody(g, ctx, x, y, width);
        }
        if (face != null) {
            face.drawOver(face.pen(g, font, null, mouseX, mouseY), x, y, listWidth, height);
        } else if (style == PanelStyle.GNOME && seeker == null) {
            drawFloatingStatus(g, font);
        }
    }

    /* The right-click menu and the command bar's menus, past the window's edge when they open near it. */
    @Override
    public void renderPopups(final GuiGraphics g, final Font font, final int mouseX, final int mouseY,
                             final float partialTick) {
        context.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
    }

    /*
     * GNOME Files' floating status, in the corner of the view rather than on a bar: what is chosen, while something
     * is.
     */
    private void drawFloatingStatus(final GuiGraphics g, final Font font) {
        final int count = bandRows.size() > 1 ? bandRows.size() : selected >= 0 && selected < rows.size() ? 1 : 0;
        if (count == 0) {
            return;
        }
        final String words = GameText.resolve(count == 1 ? FilesTexts.SELECTED_ONE.with(rows.get(selected).name())
                : FilesTexts.SELECTED_MANY.with(count));
        final String shown = Texts.clip(font, words, fileList.right() - fileList.x() - 12);
        final int w = font.width(shown) + 8;
        final int fx = fileList.right() - w - 4;
        final int fy = fileList.bottom() - 14;
        g.fill(fx, fy, fx + w, fy + 12, skin.fieldBg());
        Draw.outline(g, fx, fy, w, 12, skin.edge());
        Draw.text(g, font, shown, fx + 4, fy + 2, skin.text());
    }

    /** What the components sit on: the toolbar's rule, the bar under it, the tree, the list's well, the status bar. */
    private void drawSurfaces(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY) {
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final FilesLayout.Bar bar = bar();
        final int toolBottom = y + FilesLayout.toolY(bar) + FilesLayout.TOOL_H;
        if (bar.toolbar()) {
            g.fill(x, toolBottom, x + width, toolBottom + 1, skin.edge());
        }
        if (bar == FilesLayout.Bar.RIBBON) {
            drawRibbonTabs(g, font, x, y, width, mouseX, mouseY);
        } else if (style == PanelStyle.FRAMES_11) {
            drawElevenCommands(g, font, x, toolBottom + 1, width, mouseX, mouseY);
        } else if (bar == FilesLayout.Bar.COMMAND) {
            // Frames 7's command bar: a pale band under the address row, its own rule under it.
            final int cb = toolBottom + FilesLayout.COMMAND_H;
            g.fillGradient(x, toolBottom + 1, x + width, cb - 1, PALETTE.get().commandTop(),
                    PALETTE.get().commandBottom());
            g.fill(x, cb - 1, x + width, cb, skin.edge());
        }
        g.fill(treeList.x(), treeList.y(), treeList.right(), treeList.bottom(), skin.listHover());
        g.fill(treeList.right() - 1, treeList.y(), treeList.right(), treeList.bottom(), skin.edge());
        if (menuStrip != null) {
            menuStrip.draw(g, font, skin, x, y, width, FilesLayout.MENU_H, mouseX, mouseY);
            g.fill(x, y + FilesLayout.MENU_H - 1, x + width, y + FilesLayout.MENU_H, skin.edge());
        }
        if (bar == FilesLayout.Bar.MENU_PANES) {
            // Frames 95's Explorer heads each pane: All Folders over the tree, what it shows over the contents.
            final int hy = y + FilesLayout.treeY(bar) - FilesLayout.PANE_HEAD_H;
            final int split = treeList.right();
            final int h = FilesLayout.PANE_HEAD_H - 1;
            skin.button(g, font, x, hy, split - x, h, "", false, false, false, true);
            Draw.text(g, font, Texts.clip(font, GameText.resolve(FilesTexts.ALL_FOLDERS), split - x - 8), x + 4,
                    hy + (h - 8) / 2, skin.text());
            skin.button(g, font, split, hy, x + width - split, h, "", false, false, false, true);
            Draw.text(g, font, Texts.clip(font, GameText.resolve(FilesTexts.CONTENTS_OF.with(typedPath())),
                    x + width - split - 8), split + 4, hy + (h - 8) / 2, skin.text());
        }
        if (bar == FilesLayout.Bar.MENU) {
            final int ay = y + FilesLayout.addressRowY(bar);
            final boolean cde = style == PanelStyle.CDE;
            if (cde) {
                drawIconicPath(g, font, x, y + FilesLayout.toolY(bar), width);
            }
            Draw.text(g, font, GameText.resolve(cde ? FilesTexts.CURRENT_FOLDER : FilesTexts.ADDRESS), x + 3,
                    ay + (FilesLayout.ADDRESS_ROW_H - 8) / 2, skin.dim());
            g.fill(x, ay + FilesLayout.ADDRESS_ROW_H - 1, x + width, ay + FilesLayout.ADDRESS_ROW_H, skin.edge());
            if (!foldersShown && style == PanelStyle.FRAMES_XP) {
                taskPane.draw(g, font, treeList.x(), treeList.y(), treeList.right() - treeList.x(),
                        treeList.bottom() - treeList.y(), taskBoxes(), mouseX, mouseY);
            }
        }
        // A place the explorer draws itself has no column headings: its well starts where they would.
        final int listY = y + (atHome() ? FilesLayout.colsY(bar) : FilesLayout.listY(bar));
        final int listH = y + FilesLayout.listY(bar) + FilesLayout.listH(height, bar) - bottomPaneH() - listY;
        // Frames 95's My Computer and CDE's File Manager are windows of one pane: the list takes the tree's room too.
        final int wellX = onePane() ? x : x + FilesLayout.listX();
        final int wellW = onePane() ? listWidth : FilesLayout.listW(listWidth);
        // Frames 95's wells are white, a field's ground, under its grey face.
        g.fill(wellX, listY, wellX + wellW, listY + listH,
                homeForm() == ExplorerHome.Form.NINETY_FIVE ? skin.fieldBg() : skin.panelBg());
        Draw.outline(g, wellX, listY, wellW, listH, skin.edge());
        drawPlace(g, font, wellX, listY, wellW, listH);
        drawPanes(g, font, x, y, width, height, bar);
    }

    /* What a place the explorer draws itself shows, in the well at that rectangle; nothing on a folder. */
    private void drawPlace(final GuiGraphics g, final Font font, final int wellX, final int listY, final int wellW,
                           final int listH) {
        homeWell = new int[] {wellX, listY, wellW, listH};
        if (atHome()) {
            final ExplorerHome.IconSet icons = new ExplorerHome.IconSet(iconSet());
            final List<DiskFilesPayload.WireVolume> drives = new ArrayList<>();
            for (final DiskFilesPayload.WireVolume v : volumes) {
                if (!v.key().equals(NET_ROOT)) {
                    drives.add(v);
                }
            }
            /*
             * A place taller than its well is drawn as far up as it is scrolled, narrower by its scroll bar, and cut
             * to the well.
             */
            final int homeX = wellX + 1;
            final int homeY = listY + 1 - homeScroll * HOME_STEP;
            final int homeW = wellW - 2 - (homeMost > 0 ? HOME_BAR_W : 0);
            final int homeH = listY + listH - 1 - homeY;
            ExplorerHome.Page page = null;
            Draw.pushScissor(g, wellX + 1, listY + 1, wellX + wellW - 1, listY + listH - 1);
            if (dir.equals(ExplorerHome.COMPUTER)) {
                page = ExplorerHome.drawComputer(g, font, skin, homeX, homeY, homeW, homeH, computerFolders(), drives,
                        network, homeChosen, icons, homeForm());
            } else if (dir.equals(ExplorerHome.LIBRARIES_KEY)) {
                page = ExplorerHome.drawLibraries(g, font, skin, homeX, homeY, homeW, homeH, libraries(), homeChosen,
                        icons);
            } else if (dir.equals(ExplorerHome.OTHER_KEY)) {
                final List<DiskFilesPayload.WireVolume> others = new ArrayList<>();
                for (final DiskFilesPayload.WireVolume v : drives) {
                    if (!v.key().isEmpty()) {
                        others.add(v);
                    }
                }
                homeHits = ExplorerHome.drawOtherLocations(g, font, skin, wellX + 1, listY + 1, wellW - 2,
                        listH - 2 - CONNECT_ROW_H, computerPlace(), diskMb, freeMb, others, network, homeChosen);
                final int cy = listY + listH - CONNECT_ROW_H;
                g.fill(wellX + 1, cy, wellX + wellW - 1, cy + 1, skin.edge());
                Draw.text(g, font, GameText.resolve(ExplorerHome.CONNECT_TO_SERVER), wellX + 4,
                        cy + (CONNECT_ROW_H - 8) / 2, skin.text());
            } else if (dir.equals(RECENT_KEY)) {
                page = ExplorerHome.drawQuick(g, font, skin, homeX, homeY, homeW, homeH, List.of(), recentFiles(),
                        homeChosen, icons, ExplorerHome.Form.RECENT);
            } else if (dir.equals(STARRED_KEY)) {
                page = ExplorerHome.drawStarred(g, font, skin, homeX, homeY, homeW, homeH, starredFiles(),
                        ExplorerHome.starredFolders(host), homeChosen, icons);
            } else {
                page = ExplorerHome.drawQuick(g, font, skin, homeX, homeY, homeW, homeH, quickFolders(),
                        recentFiles(), homeChosen, icons, homeForm());
            }
            Draw.popScissor(g);
            if (page != null) {
                homeHits = page.hits();
            }
            homeMost = page == null ? 0 : Math.max(0, (page.tall() - (listH - 2) + HOME_STEP - 1) / HOME_STEP);
            homeScroll = Math.min(homeScroll, homeMost);
            homeBar.setBounds(wellX + wellW - 1 - HOME_BAR_W, listY + 1, HOME_BAR_W, listH - 2);
        }
        homeBar.setVisible(atHome() && homeMost > 0);
    }

    /* What stands beside the list and under it: the details, the second view, and the status bar. */
    private void drawPanes(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                           final int height, final FilesLayout.Bar bar) {
        if (listWidth < width) {
            drawDetailsPane(g, font, x + listWidth, y + FilesLayout.colsY(bar), width - listWidth,
                    FilesLayout.listY(bar) + FilesLayout.listH(height, bar) - FilesLayout.colsY(bar));
        }
        if (bottomPaneH() > 0) {
            drawBottomPane(g, font, x, y + FilesLayout.statusY(height) - bottomPaneH(), width, bottomPaneH());
        }
        if (split != null) {
            split.draw(g, font, skin, x + listWidth + 1, y + FilesLayout.colsY(bar), width - listWidth - 1,
                    FilesLayout.listY(bar) + FilesLayout.listH(height, bar) - FilesLayout.colsY(bar), iconSet());
        }
        if (style != PanelStyle.GNOME) {
            skin.statusBar(g, x, y + FilesLayout.statusY(height), width, FilesLayout.STATUS_H);
        }
        // File Explorer's two view keys at the status bar's right end: the details list and the large icons.
        viewToggles = null;
        if (viewKeysOnBar()) {
            viewToggles = new int[] {x + width - VIEW_KEY_W * 2 - 4, y + FilesLayout.statusY(height) + 1,
                    VIEW_KEY_W * 2, FilesLayout.STATUS_H - 2};
            drawViewKeys(g, viewToggles[0], viewToggles[1]);
        }
        if (style == PanelStyle.KDE && seeker == null) {
            drawFreeBar(g, font, x + width - FREE_BAR_W - 3, y + FilesLayout.statusY(height) + 1);
        }
    }

    /* The two view keys: the details list's lines and the large icons' squares, the one in use lit. */
    private void drawViewKeys(final GuiGraphics g, final int x, final int y) {
        final int h = FilesLayout.STATUS_H - 2;
        for (int key = 0; key < 2; key++) {
            final int kx = x + key * VIEW_KEY_W;
            final boolean on = (key == 1) == iconView;
            if (on) {
                g.fill(kx, y, kx + VIEW_KEY_W - 1, y + h, skin.listSelect());
            }
            final int ink = skin.text();
            final int gx = kx + (VIEW_KEY_W - 1 - 7) / 2;
            final int gy = y + (h - 6) / 2;
            if (key == 0) {
                for (int line = 0; line < 3; line++) {
                    g.fill(gx, gy + line * 2, gx + 7, gy + line * 2 + 1, ink);
                }
            } else {
                g.fill(gx, gy, gx + 3, gy + 3, ink);
                g.fill(gx + 4, gy, gx + 7, gy + 3, ink);
                g.fill(gx, gy + 4, gx + 3, gy + 6, ink);
                g.fill(gx + 4, gy + 4, gx + 7, gy + 6, ink);
            }
        }
    }

    /*
     * Dolphin's status bar's free-space bar: how full the device the folder is on is, with how much is free written
     * across it.
     */
    private void drawFreeBar(final GuiGraphics g, final Font font, final int x, final int y) {
        long total = 0L;
        long free = 0L;
        if (onMedia()) {
            for (final DiskFilesPayload.WireVolume v : volumes) {
                if (v.key().equals(mediaRoot())) {
                    total = v.totalMb();
                    free = v.freeMb();
                }
            }
        } else if (!onNetwork()) {
            total = diskMb;
            free = freeMb;
        }
        if (total <= 0L) {
            return;
        }
        final int h = FilesLayout.STATUS_H - 2;
        g.fill(x, y, x + FREE_BAR_W, y + h, skin.edge());
        g.fill(x + 1, y + 1, x + FREE_BAR_W - 1, y + h - 1, skin.panelBg());
        g.fill(x + 1, y + 1, x + 1 + (int) ((FREE_BAR_W - 2) * (total - free) / total), y + h - 1, skin.listSelect());
        // Measured in the small letters it is drawn in; the size alone where "free" leaves no room.
        final String full = GameText.resolve(FilesTexts.FREE.with(DiskSpec.sizeLabel(free)));
        final String label = Texts.smallWidth(font, full) <= FREE_BAR_W - 4 ? full : DiskSpec.sizeLabel(free);
        Texts.small(g, font, label, x + (FREE_BAR_W - Texts.smallWidth(font, label)) / 2, y + 2, skin.text());
    }

    /*
     * Whether the window is of one pane, with no tree beside its list: Frames 95's My Computer, and CDE's File
     * Manager, which shows one folder's contents under its iconic path.
     */
    private boolean onePane() {
        return seeker == null && (style == PanelStyle.CDE
                || homeForm() == ExplorerHome.Form.NINETY_FIVE && !foldersShown && dir.equals(ExplorerHome.COMPUTER));
    }

    /*
     * The folders the computer's own place shows: a person's six on Frames 10, and on Frames XP the shared documents
     * and the person's own, under Files Stored on This Computer.
     */
    private List<ExplorerHome.Folder> computerFolders() {
        if (homeForm() == ExplorerHome.Form.XP) {
            return List.of(
                    new ExplorerHome.Folder(GameText.resolve(FilesTexts.SHARED_DOCUMENTS), framesTree().shared(),
                            FolderMark.PLAIN, ""),
                    new ExplorerHome.Folder(GameText.resolve(FilesTexts.MY_DOCUMENTS), framesTree().documents(),
                            FolderMark.DOCUMENTS, ""));
        }
        return personFolders();
    }

    /* How tall Frames 7's details pane is, along the window's foot under the tree and the list; none elsewhere. */
    private int bottomPaneH() {
        return seeker == null && homeForm() == ExplorerHome.Form.SEVEN ? BOTTOM_PANE_H : 0;
    }

    /*
     * Frames 7's details pane along the foot: under Computer the machine's name, memory and processor; with a file or
     * a folder chosen its picture at twice its size, its name and type, then its properties in a column beside them;
     * otherwise how many items the folder holds.
     */
    private void drawBottomPane(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                                final int h) {
        g.fillGradient(x, y, x + w, y + h, PALETTE.get().commandTop(), PALETTE.get().commandBottom());
        g.fill(x, y, x + w, y + 1, skin.edge());
        final int textX = x + 8 + FileIcons.SIZE * 2;
        if (dir.equals(ExplorerHome.COMPUTER)) {
            g.pose().pushPose();
            g.pose().translate(x + 4, y + (h - FileIcons.SIZE * 2) / 2F, 0);
            g.pose().scale(2F, 2F, 1F);
            ExplorerMarks.drawDrive(g, 0, 0, DiskFilesPayload.WireVolume.SYSTEM);
            g.pose().popPose();
            final String name = machine.name().isEmpty() ? GameText.resolve(machine.kind()) : machine.name();
            Draw.text(g, font, Texts.clip(font, name, w / 3), textX, y + 5, skin.text());
            final int factsX = textX + w / 3;
            Draw.text(g, font, GameText.resolve(FilesTexts.MEMORY_LINE.with(DiskSpec.sizeLabel(machine.ramMb()))),
                    factsX, y + 5, skin.dim());
            Draw.text(g, font, Texts.clip(font, GameText.resolve(FilesTexts.PROCESSOR_LINE.with(machine.cpuLabel())),
                    x + w - factsX - 4), factsX, y + 16, skin.dim());
            return;
        }
        final Row r = selectedFileRow();
        if (r == null) {
            Draw.text(g, font, GameText.resolve(itemsText()), textX, y + (h - 8) / 2, skin.text());
            return;
        }
        g.pose().pushPose();
        g.pose().translate(x + 4, y + (h - FileIcons.SIZE * 2) / 2F, 0);
        g.pose().scale(2F, 2F, 1F);
        if (r.item() != null) {
            DesktopItems.item(g, r.item(), 0, 0);
        } else {
            FileIcons.draw(g, 0, 0, r.icon(), iconSet());
        }
        g.pose().popPose();
        Draw.text(g, font, Texts.clip(font, r.name(), w / 3), textX, y + 5, skin.text());
        Draw.text(g, font, Texts.clip(font, r.type(), w / 3), textX, y + 16, skin.dim());
        final DiskFilesPayload.WireFile file = r.file();
        if (file != null) {
            final int factsX = textX + w / 3;
            if (!file.directory()) {
                Draw.text(g, font, GameText.resolve(FileDialogTexts.SIZE_COLUMN) + ": " + GameText.resolve(
                        file.projectsItem() ? FileDialogTexts.ITEMS.with(file.count())
                                : FileDialogTexts.SIZE.with(file.weight())), factsX, y + 5, skin.dim());
            }
            Draw.text(g, font, Texts.clip(font, GameText.resolve(FilesTexts.WHERE) + ": "
                    + displayPath(parentOf(file.path())), x + w - factsX - 4), factsX, y + 16, skin.dim());
        }
    }

    /*
     * How wide the details pane is beside the list: Frames 10's while a file or a folder is chosen, Frames 11's while
     * its Details is on, both only where the window has room for it.
     */
    private int detailsPaneW(final int width) {
        // Out only when it was asked for, where the window has a face of its own, or always on one with its own pane.
        if (face != null && face.asideW() > 0) {
            return !asideAway && !atHome() && width - face.asideW() >= FilesLayout.MIN_W ? face.asideW() : 0;
        }
        if (face != null) {
            return information && !atHome() && width - DETAILS_W >= FilesLayout.MIN_W ? DETAILS_W : 0;
        }
        // Frames 10's details pane, Frames 11's when its Details is on, Dolphin's Information panel.
        final boolean wanted = bar() == FilesLayout.Bar.RIBBON || style == PanelStyle.FRAMES_11 && detailsOpen
                || style == PanelStyle.KDE;
        // Dolphin's Information panel stays, telling of the folder while nothing in it is chosen.
        final boolean something = selectedFileRow() != null || style == PanelStyle.KDE;
        return seeker == null && wanted && !atHome() && something
                && width - DETAILS_W >= FilesLayout.MIN_W ? DETAILS_W : 0;
    }

    /*
     * Frames 10's details pane: the chosen file's picture at twice its size, its name and its type, then each of its
     * properties' names over its value, as the Properties window lists them.
     */
    private void drawDetailsPane(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                                 final int h) {
        final Row r = selectedFileRow();
        if (r == null && style != PanelStyle.KDE) {
            return;
        }
        g.fill(x, y, x + w, y + h, skin.panelBg());
        g.fill(x, y, x + 1, y + h, skin.edge());
        if (r == null) {
            // Dolphin's Information with nothing chosen: the folder it is in, its picture, its name and what it is.
            Draw.text(g, font, GameText.resolve(FilesTexts.INFORMATION), x + 5, y + 3, skin.dim());
            g.pose().pushPose();
            g.pose().translate(x + (w - FileIcons.SIZE * 2) / 2F, y + 14, 0);
            g.pose().scale(2F, 2F, 1F);
            FileIcons.draw(g, 0, 0, FileIcons.Kind.FOLDER, iconSet());
            g.pose().popPose();
            final String name = placeName();
            Draw.text(g, font, Texts.clip(font, name, w - 8), x + (w - Math.min(w - 8, font.width(name))) / 2,
                    y + 20 + FileIcons.SIZE * 2, skin.text());
            detailsLine(g, font, x, y + 34 + FileIcons.SIZE * 2, w, FileDialogTexts.TYPE_COLUMN,
                    GameText.resolve(FileDialogTexts.FOLDER));
            return;
        }
        g.pose().pushPose();
        g.pose().translate(x + (w - FileIcons.SIZE * 2) / 2F, y + 6, 0);
        g.pose().scale(2F, 2F, 1F);
        if (r.item() != null) {
            DesktopItems.item(g, r.item(), 0, 0);
        } else {
            FileIcons.draw(g, 0, 0, r.icon(), iconSet());
        }
        g.pose().popPose();
        int ty = y + 12 + FileIcons.SIZE * 2;
        Draw.text(g, font, Texts.clip(font, r.name(), w - 8), x + 5, ty, skin.text());
        ty += 10;
        Draw.text(g, font, Texts.clip(font, r.type(), w - 8), x + 5, ty, skin.dim());
        ty += 14;
        final DiskFilesPayload.WireFile file = r.file();
        if (file != null && !file.directory()) {
            ty = detailsLine(g, font, x, ty, w, FileDialogTexts.SIZE_COLUMN, GameText.resolve(file.projectsItem()
                    ? FileDialogTexts.ITEMS.with(file.count()) : FileDialogTexts.SIZE.with(file.weight())));
        }
        if (file != null) {
            ty = detailsLine(g, font, x, ty, w, FilesTexts.WHERE, displayPath(parentOf(file.path())));
            detailsLine(g, font, x, ty, w, FilesTexts.ACCESS,
                    GameText.resolve(file.readOnly() ? FilesTexts.READ_ONLY : FilesTexts.READ_WRITE));
        }
    }

    /* One property in the details pane, its name dim over its value; gives where the next one goes. */
    private int detailsLine(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                            final TextKey name, final String value) {
        Draw.text(g, font, GameText.resolve(name) + ":", x + 5, y, skin.dim());
        Draw.text(g, font, Texts.clip(font, value, w - 12), x + 9, y + 10, skin.text());
        return y + 24;
    }

    /**
     * The Seeker's own surfaces, as Quince's systems drew them: the Quince System's figures over two rules, Quince OS
     * 9's centred over a sunken list, or Quince OS X's sidebar and white list with the figures along the foot.
     */
    private void drawSeeker(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height) {
        final QuinceLook.Colours c = seeker.colours();
        final SeekerLayout.Form form = seekerForm();
        g.fill(x, y, x + width, y + height, c.face());
        final int lx = x + SeekerLayout.listX(form);
        final int ly = y + SeekerLayout.listY(form);
        final int lw = SeekerLayout.listW(form, width);
        final int lh = SeekerLayout.listH(form, height);
        final String items = GameText.resolve(itemsText());
        final int ty = y + SeekerLayout.FIGURES_DY;
        // The classic systems' windows say at their corner which folder holds this one, and go to it on a click.
        final boolean holder = seeker.classic() && !dir.isEmpty();
        enclosing = holder ? new int[] {x + 2, y + 1, ENCLOSING, ENCLOSING} : null;
        if (holder) {
            g.pose().pushPose();
            g.pose().translate(x + 2, y + 1, 0);
            g.pose().scale(ENCLOSING / (float) FileIcons.SIZE, ENCLOSING / (float) FileIcons.SIZE, 1F);
            FileIcons.draw(g, 0, 0, FileIcons.Kind.UP, iconSet());
            g.pose().popPose();
        }
        switch (form) {
            case CLASSIC -> {
                Draw.text(g, font, items, x + SeekerLayout.FIGURES_IN + (holder ? ENCLOSING : 0), ty, c.ink());
                if (onSystemDisk()) {
                    final String inDisk = GameText.resolve(FilesTexts.IN_DISK.with(
                            MediaSizes.grouped((diskMb - freeMb) * KB_PER_MB)));
                    Draw.textCentered(g, font, inDisk, x + width / 2, ty, c.ink());
                    final String free = GameText.resolve(FilesTexts.K_FREE.with(
                            MediaSizes.grouped(freeMb * KB_PER_MB)));
                    Draw.text(g, font, free, x + width - SeekerLayout.FIGURES_IN - font.width(free), ty, c.ink());
                }
                g.fill(x, y + SeekerLayout.FIRST_RULE_Y, x + width, y + SeekerLayout.FIRST_RULE_Y + 1, c.frame());
                g.fill(x, y + SeekerLayout.SECOND_RULE_Y, x + width, y + SeekerLayout.SECOND_RULE_Y + 1, c.frame());
            }
            case PLATINUM -> {
                Draw.textCentered(g, font, available(items), x + width / 2, y + 1, c.ink());
                g.fill(lx, ly, lx + lw, ly + lh, c.light());
                Draw.outline(g, lx, ly, lw, lh, c.shade());
            }
            case X -> {
                g.fill(x, ly, x + form.sidebar(), ly + lh, c.sidebar());
                g.fill(x + form.sidebar(), ly, x + form.sidebar() + 1, ly + lh, c.shade());
                g.fill(lx, ly, lx + lw, ly + lh, c.light());
                g.fill(x, ly + lh, x + width, ly + lh + 1, c.shade());
                Draw.textCentered(g, font, available(items), lx + lw / 2,
                        y + SeekerLayout.footY(form, height) + SeekerLayout.FIGURES_DY, c.ink());
            }
        }
    }

    /*
     * The Seeker's scroll bar: its track down the list's edge, the thumb as long as the share of the folder in view and
     * where that share is, and the grow box at its foot with its three ridges, as Quince's windows had.
     */
    private void drawSeekerBar(final GuiGraphics g) {
        final int bx = seekerBar[0];
        final int by = seekerBar[1];
        final int bw = seekerBar[2];
        final int trackH = seekerBar[3] - bw;
        if (trackH <= 0) {
            return;
        }
        final QuinceLook.Colours c = seeker.colours();
        g.fill(bx, by, bx + bw, by + trackH, c.shade());
        g.fill(bx + 1, by + 1, bx + bw - 1, by + trackH - 1, c.track());
        final int[] view = scrollView();
        if (view[2] > view[1]) {
            final int thumbH = Math.max(6, (trackH - 2) * view[1] / view[2]);
            final int thumbY = by + 1 + (trackH - 2 - thumbH) * view[0] / Math.max(1, view[2] - view[1]);
            g.fill(bx + 1, thumbY, bx + bw - 1, thumbY + thumbH, c.thumb());
            Draw.outline(g, bx + 1, thumbY, bw - 2, thumbH, c.shade());
            ScrollGrips.upright(g, bx + 1, by + 1, bw - 2, trackH - 2, thumbY, thumbH, view[2] - view[1],
                    this::scrollListTo);
        }
        final int gy = by + trackH;
        g.fill(bx, gy, bx + bw, gy + bw, c.face());
        Draw.outline(g, bx, gy, bw, bw, c.shade());
        for (int i = 0; i < 3; i++) {
            g.fill(bx + 2 + i * 2 - 1, gy + bw - 2 - i * 2, bx + bw - 1, gy + bw - 1 - i * 2, c.shade());
        }
    }

    /* How far the list is scrolled, how many rows are in view, and how many there are, in the list's or the grid's. */
    private int[] scrollView() {
        return iconView ? new int[] {iconGrid.scroll(), iconGrid.visibleRows(), iconGrid.totalRows()}
                : new int[] {fileList.scroll(), fileList.visibleRows(), rows.size()};
    }

    private void scrollListTo(final int row) {
        if (iconView) {
            iconGrid.scrollBy(row - iconGrid.scroll());
        } else {
            fileList.setScroll(row);
        }
    }

    /* A click on the Seeker's scroll bar is no click on the files under it, however little there is to scroll. */
    private boolean seekerBarClicked(final double mx, final double my) {
        return seeker != null && mx >= seekerBar[0] && mx < seekerBar[0] + seekerBar[2] && my >= seekerBar[1]
                && my < seekerBar[1] + seekerBar[3];
    }

    /** The items and, on the system disk, how much of it is free: "6 items, 742 MB available". */
    private String available(final String items) {
        return onSystemDisk() ? GameText.resolve(FilesTexts.AVAILABLE.with(items,
                MediaSizes.label(freeMb * BYTES_PER_MB))) : items;
    }

    /** Whether the folder shown is on the system disk, whose figures the listing carries. */
    private boolean onSystemDisk() {
        return !onMedia() && !onNetwork() && !dir.equals(STORAGE_PLACE);
    }

    /** The bar this file manager wears besides its toolbar: Frames 7's command bar, Frames 10's ribbon, or none. */
    private FilesLayout.Bar bar() {
        if (style == PanelStyle.FRAMES_11) {
            return FilesLayout.Bar.COMMAND;
        }
        if (menuStrip != null) {
            // Frames 95's My Computer is a window of big icons under its menu bar, with no toolbar or address.
            if (style == PanelStyle.FRAMES_95 && onePane()) {
                return FilesLayout.Bar.MENU_BARE;
            }
            // Its Explorer: the toolbar with the place box, and a heading over each of its two panes.
            if (style == PanelStyle.FRAMES_95) {
                return FilesLayout.Bar.MENU_PANES;
            }
            return style == PanelStyle.CINNAMON ? FilesLayout.Bar.MENU_ONLY : FilesLayout.Bar.MENU;
        }
        return switch (skin.form()) {
            case AERO -> FilesLayout.Bar.COMMAND;
            case METRO -> FilesLayout.Bar.RIBBON;
            default -> FilesLayout.Bar.NONE;
        };
    }

    /**
     * Frames 11's command bar under the address row: New with its menu, the six commands on what is chosen as
     * pictures (cut, copy, paste, rename, share, delete), Sort, View and Filter with theirs, See more, and the details
     * pane's toggle at the right end. A command that cannot run now is drawn faded.
     */
    private void drawElevenCommands(final GuiGraphics g, final Font font, final int x, final int top, final int width,
                                    final int mouseX, final int mouseY) {
        commandSpans.clear();
        final int h = FilesLayout.COMMAND_H - 1;
        final Row sel = selectedFileRow();
        final boolean ro = readOnlyVolume() || atHome() || onNetwork();
        final boolean locked = sel != null && sel.file() != null && sel.file().readOnly();
        final boolean system = sel != null && sel.file() != null && sel.file().system();
        final boolean editable = sel != null && !ro && !locked;
        /*
         * A narrow window keeps every command and runs none into another, as Frames 11 does: Sort, View and Filter
         * give up their words first, keeping their pictures and their menus, and then the details toggle its word.
         */
        final String sortWord = GameText.resolve(FilesTexts.SORT);
        final String viewWord = GameText.resolve(FilesTexts.VIEW_TAB);
        final String filterWord = GameText.resolve(FilesTexts.FILTER);
        final String detailsWord = GameText.resolve(FilesTexts.DETAILS);
        // Each command takes a pixel after it, and each rule six.
        int fixed = commandWidth(font, CommandGlyphs.PLUS, GameText.resolve(FilesTexts.NEW), true) + 1 + 6 * 3 + 3;
        for (final CommandGlyphs glyph : List.of(CommandGlyphs.CUT, CommandGlyphs.COPY, CommandGlyphs.PASTE,
                CommandGlyphs.RENAME, CommandGlyphs.SHARE, CommandGlyphs.DELETE, CommandGlyphs.MORE)) {
            fixed += commandWidth(font, glyph, "", false) + 1;
        }
        fixed += 3;
        final int worded = commandWidth(font, CommandGlyphs.SORT, sortWord, true)
                + commandWidth(font, CommandGlyphs.VIEW, viewWord, true)
                + commandWidth(font, CommandGlyphs.FILTER, filterWord, true) + 3;
        final int bare = commandWidth(font, CommandGlyphs.SORT, "", true)
                + commandWidth(font, CommandGlyphs.VIEW, "", true)
                + commandWidth(font, CommandGlyphs.FILTER, "", true) + 3;
        final int detailsWide = commandWidth(font, CommandGlyphs.PANE, detailsWord, false) + 3;
        final boolean menusWorded = fixed + worded + detailsWide + 4 <= width;
        final boolean detailsWorded = fixed + (menusWorded ? worded : bare) + detailsWide + 4 <= width;
        int cx = x + 3;
        cx = elevenCommand(g, font, cx, top, h, CommandGlyphs.PLUS, GameText.resolve(FilesTexts.NEW), true, true,
                mouseX, mouseY, () -> openContext(newItems(ro), lastCommandLeft, top + h));
        cx = elevenRule(g, cx, top, h);
        cx = elevenCommand(g, font, cx, top, h, CommandGlyphs.CUT, "", false, editable && !system, mouseX, mouseY,
                () -> cut(sel));
        cx = elevenCommand(g, font, cx, top, h, CommandGlyphs.COPY, "", false, sel != null && !locked && !system,
                mouseX, mouseY, () -> copy(sel));
        cx = elevenCommand(g, font, cx, top, h, CommandGlyphs.PASTE, "", false, !clipboard.isEmpty() && !ro, mouseX,
                mouseY, this::paste);
        cx = elevenCommand(g, font, cx, top, h, CommandGlyphs.RENAME, "", false, editable && !system, mouseX, mouseY,
                () -> startRenameAt(selected));
        final boolean folderChosen = sel != null && sel.kind() == Kind.DIR && onSystemDisk() && !atHome();
        cx = elevenCommand(g, font, cx, top, h, CommandGlyphs.SHARE, "", false, folderChosen, mouseX, mouseY,
                () -> share(sel.file().path(), "read"));
        cx = elevenCommand(g, font, cx, top, h, CommandGlyphs.DELETE, "", false, editable, mouseX, mouseY,
                this::deleteSelected);
        cx = elevenRule(g, cx, top, h);
        cx = elevenCommand(g, font, cx, top, h, CommandGlyphs.SORT, menusWorded ? sortWord : "", true,
                !atHome(), mouseX, mouseY, () -> openContext(sortItems(), lastCommandLeft, top + h));
        cx = elevenCommand(g, font, cx, top, h, CommandGlyphs.VIEW, menusWorded ? viewWord : "", true,
                !atHome(), mouseX, mouseY, () -> openContext(viewItems(), lastCommandLeft, top + h));
        cx = elevenCommand(g, font, cx, top, h, CommandGlyphs.FILTER, menusWorded ? filterWord : "", true,
                !atHome(), mouseX, mouseY, () -> openContext(filterItems(), lastCommandLeft, top + h));
        cx = elevenRule(g, cx, top, h);
        elevenCommand(g, font, cx, top, h, CommandGlyphs.MORE, "", false, true, mouseX, mouseY,
                () -> openContext(moreItems(sel), lastCommandLeft, top + h));
        // The details pane's toggle, at the bar's right end, lit while the pane is open.
        final String details = detailsWorded ? detailsWord : "";
        final int dw = commandWidth(font, CommandGlyphs.PANE, details, false);
        final int dx = x + width - dw - 3;
        if (detailsOpen) {
            g.fill(dx, top + 1, dx + dw, top + h - 1, skin.listSelect());
        }
        elevenCommand(g, font, dx, top, h, CommandGlyphs.PANE, details, false, true, mouseX, mouseY,
                () -> detailsOpen = !detailsOpen);
        g.fill(x, top + h, x + width, top + h + 1, skin.edge());
    }

    /*
     * One command on Frames 11's bar: its picture, its words if it has any and the chevron of a menu; lit under the
     * pointer, faded when it cannot run. Gives where the next one starts.
     */
    private int elevenCommand(final GuiGraphics g, final Font font, final int cx, final int top, final int h,
                              final CommandGlyphs glyph, final String label, final boolean menu, final boolean enabled,
                              final int mouseX, final int mouseY, final Runnable action) {
        int w = glyph.width() + 6;
        if (!label.isEmpty()) {
            w += font.width(label) + 3;
        }
        if (menu) {
            w += CommandGlyphs.DOWN.width() + 3;
        }
        final boolean over = enabled && mouseX >= cx && mouseX < cx + w && mouseY >= top && mouseY < top + h;
        if (over) {
            g.fill(cx, top + 1, cx + w, top + h - 1, skin.listHover());
        }
        final int ink = enabled ? (glyph == CommandGlyphs.PLUS ? skin.accent() : skin.text()) : skin.dim();
        glyph.draw(g, cx + 3, top + (h - glyph.height()) / 2, ink);
        int tx = cx + 3 + glyph.width() + 3;
        if (!label.isEmpty()) {
            Draw.text(g, font, label, tx, top + (h - 8) / 2, enabled ? skin.text() : skin.dim());
            tx += font.width(label) + 3;
        }
        if (menu) {
            CommandGlyphs.DOWN.draw(g, tx, top + (h - CommandGlyphs.DOWN.height()) / 2,
                    enabled ? skin.text() : skin.dim());
        }
        commandSpans.add(new CommandSpan(cx, cx + w, enabled, action));
        return cx + w + 1;
    }

    /* The thin rule between groups of commands on Frames 11's bar. */
    /* How wide one command of Frames 11's bar is drawn: its picture, its words when it has them, its menu's chevron. */
    private static int commandWidth(final Font font, final CommandGlyphs glyph, final String label,
                                    final boolean menu) {
        int w = glyph.width() + 6;
        if (!label.isEmpty()) {
            w += font.width(label) + 3;
        }
        if (menu) {
            w += CommandGlyphs.DOWN.width() + 3;
        }
        return w;
    }

    private int elevenRule(final GuiGraphics g, final int cx, final int top, final int h) {
        g.fill(cx + 2, top + 3, cx + 3, top + h - 3, skin.edge());
        return cx + 6;
    }

    /* A click on Frames 11's command bar: the command under it runs. False when the click is not on the bar. */
    private boolean commandClicked(final double mx, final double my) {
        final int top = lastY + FilesLayout.commandY(bar());
        if (my < top || my >= top + FilesLayout.COMMAND_H) {
            return false;
        }
        for (final CommandSpan span : commandSpans) {
            if (mx >= span.left() && mx < span.right()) {
                if (span.enabled()) {
                    lastCommandLeft = span.left();
                    span.action().run();
                }
                return true;
            }
        }
        return true;
    }

    /* Sort's menu: by name, type or size, each lit while it is the order; then up or down. */
    private List<ContextMenu.Item> sortItems() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        final TextKey[] by = {FileDialogTexts.NAME_COLUMN, FileDialogTexts.TYPE_COLUMN, FileDialogTexts.SIZE_COLUMN};
        for (int i = 0; i < by.length; i++) {
            final int column = i;
            out.add(marked(by[i], columns.sortColumn() == i, () -> {
                columns.setSort(column, columns.ascending());
                applyFilterAndSort();
            }));
        }
        out.add(ContextMenu.Item.separator());
        out.add(marked(FilesTexts.ASCENDING, columns.ascending(), () -> {
            columns.setSort(columns.sortColumn(), true);
            applyFilterAndSort();
        }));
        out.add(marked(FilesTexts.DESCENDING, !columns.ascending(), () -> {
            columns.setSort(columns.sortColumn(), false);
            applyFilterAndSort();
        }));
        return out;
    }

    /* View's menu: the two layouts this explorer draws, the one in use marked. */
    private List<ContextMenu.Item> viewItems() {
        return List.of(
                marked(FilesTexts.LARGE_ICONS, iconView, () -> showIcons(true)),
                marked(FilesTexts.DETAILS, !iconView, () -> showIcons(false)));
    }

    /* Filter's menu: everything, the folders alone or the files alone. */
    private List<ContextMenu.Item> filterItems() {
        final TextKey[] kinds = {FilesTexts.FILTER_ALL, FilesTexts.FILTER_FOLDERS, FilesTexts.FILTER_FILES};
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (int i = 0; i < kinds.length; i++) {
            final int kind = i;
            out.add(marked(kinds[i], kindFilter == i, () -> {
                kindFilter = kind;
                applyFilterAndSort();
            }));
        }
        return out;
    }

    /* See more: what is chosen opened, its properties, and the folder opened in the machine's terminal. */
    private List<ContextMenu.Item> moreItems(@Nullable final Row sel) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(item(FilesTexts.OPEN, sel != null, () -> open(sel)));
        out.add(item(FilesTexts.PROPERTIES, sel != null, () -> openProperties(sel)));
        if (!DesktopScreen.terminalName().isEmpty()) {
            out.add(new ContextMenu.Item(GameText.resolve(FilesTexts.OPEN_IN.with(DesktopScreen.terminalName())),
                    !atHome(), this::openInTerminal));
        }
        return out;
    }

    /* A menu entry ticked while it is the choice in force. */
    private static ContextMenu.Item marked(final TextKey name, final boolean on, final Runnable does) {
        return ContextMenu.Item.ticked(GameText.resolve(name), "", on, true, does);
    }

    /**
     * Frames 10's ribbon tabs over the address row, kept folded the way it came: File in the accent, then Home and
     * View, the one dropped down drawn joined to its body. File is there only when it has something to offer.
     */
    private void drawRibbonTabs(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                                final int mouseX, final int mouseY) {
        g.fill(x, y + FilesLayout.RIBBON_TABS_H - 1, x + width, y + FilesLayout.RIBBON_TABS_H, skin.edge());
        ribbonTabs.clear();
        int tx = x + 2;
        for (final TextKey tab : visibleRibbonTabs()) {
            final String label = GameText.resolve(tab);
            final int w = font.width(label) + 12;
            final boolean file = tab == FilesTexts.FILE_TAB;
            final boolean open = tab == ribbonTab;
            final boolean over = mouseX >= tx && mouseX < tx + w && mouseY >= y
                    && mouseY < y + FilesLayout.RIBBON_TABS_H;
            if (file) {
                g.fill(tx, y, tx + w, y + FilesLayout.RIBBON_TABS_H - 1, skin.accent());
            } else if (open) {
                g.fill(tx, y + 1, tx + w, y + FilesLayout.RIBBON_TABS_H, skin.panelBg());
                Draw.outline(g, tx, y + 1, w, FilesLayout.RIBBON_TABS_H, skin.edge());
            } else if (over) {
                g.fill(tx, y + 1, tx + w, y + FilesLayout.RIBBON_TABS_H - 1, skin.listHover());
            }
            Draw.text(g, font, label, tx + 6, y + 2, file ? PALETTE.get().ghostInk() : skin.text());
            ribbonTabs.add(new RibbonTabSpan(tab, tx, tx + w));
            tx += w;
        }
    }

    /**
     * The tabs the ribbon shows: File only on a machine with a terminal for it to open, then This PC's Computer, or a
     * folder's Home and, where a folder of the disk can be shared, Share; View last.
     */
    private List<TextKey> visibleRibbonTabs() {
        final List<TextKey> tabs = new ArrayList<>();
        if (!DesktopScreen.terminalName().isEmpty()) {
            tabs.add(FilesTexts.FILE_TAB);
        }
        if (dir.equals(ExplorerHome.COMPUTER)) {
            tabs.add(FilesTexts.COMPUTER_TAB);
        } else {
            tabs.add(FilesTexts.HOME_TAB);
            tabs.add(FilesTexts.SHARE_TAB);
        }
        tabs.add(FilesTexts.VIEW_TAB);
        return tabs;
    }

    /* Gives the folder to the network, to read or to read and write, as the share setting does. */
    private void share(final String folder, final String mode) {
        PacketDistributor.sendToServer(new SetSettingPayload(host, "share", folder + " " + mode));
    }

    /* Whether the folder shown is one of the disk's that the network can be given: not a drive's root, nor a place. */
    private boolean sharable() {
        return !dir.isEmpty() && !atHome() && onSystemDisk() && !onNetwork();
    }

    /** The dropped-down tab: its commands in their groups, a caption under each and a rule between them. */
    private void drawRibbonBody(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width) {
        final int top = y + FilesLayout.ribbonBodyY();
        final int bottom = top + FilesLayout.RIBBON_BODY_H;
        g.fill(x, top, x + width, bottom, skin.panelBg());
        g.fill(x, bottom, x + width, bottom + 1, skin.edge());
        ribbonBody.render(g, ctx);
        int index = 0;
        for (final RibbonGroup group : ribbonGroups) {
            int gx = Integer.MAX_VALUE;
            int right = 0;
            for (int i = 0; i < group.commands().size(); i++) {
                final Button button = ribbonButtons.get(index++);
                gx = Math.min(gx, button.x());
                right = Math.max(right, button.right());
            }
            final String caption = GameText.resolve(group.caption());
            final int captionW = Texts.smallWidth(ctx.font(), caption);
            final int gw = Math.max(right - gx, captionW);
            Texts.small(g, ctx.font(), caption, gx + (gw - captionW) / 2, bottom - FilesLayout.RIBBON_CAPTION_H,
                    skin.dim());
            g.fill(gx + gw + 3, top + 3, gx + gw + 4, bottom - 3, skin.edge());
        }
    }

    /**
     * Places the dropped-down tab's commands: each group's in columns of two, stacked the way the ribbon stacked its
     * small commands, each column as wide as its longest words, a group at least as wide as its caption.
     */
    private void layoutRibbonBody(final Font font, final int x, final int y) {
        int bx = x + 4;
        final int top = y + FilesLayout.ribbonBodyY() + 3;
        int index = 0;
        for (final RibbonGroup group : ribbonGroups) {
            final int start = bx;
            final List<RibbonCommand> commands = group.commands();
            for (int column = 0; column * 2 < commands.size(); column++) {
                final int first = column * 2;
                final int last = Math.min(commands.size(), first + 2);
                int columnW = 0;
                for (int i = first; i < last; i++) {
                    columnW = Math.max(columnW, Texts.smallWidth(font, GameText.resolve(commands.get(i).label())) + 6);
                }
                for (int i = first; i < last; i++) {
                    ribbonButtons.get(index++).setBounds(bx, top + (i - first) * (FilesLayout.RIBBON_BUTTON_H + 1),
                            columnW, FilesLayout.RIBBON_BUTTON_H);
                }
                bx += columnW + 1;
            }
            bx = Math.max(bx, start + Texts.smallWidth(font, GameText.resolve(group.caption()))) + 8;
        }
    }

    /** Drops a tab down, or folds it back up when it is the one already down. */
    private void toggleRibbonTab(final TextKey tab) {
        if (tab == FilesTexts.FILE_TAB) {
            closeRibbon();
            final RibbonTabSpan span = ribbonSpan(tab);
            openContext(List.of(new ContextMenu.Item(GameText.resolve(FilesTexts.OPEN_IN.with(
                    DesktopScreen.terminalName())), true, this::openInTerminal)),
                    span == null ? lastX + 2 : span.left(), lastY + FilesLayout.RIBBON_TABS_H);
            return;
        }
        if (tab == ribbonTab) {
            closeRibbon();
            return;
        }
        ribbonTab = tab;
        ribbonGroups = ribbonGroupsFor(tab);
        ribbonBody.clear();
        ribbonButtons.clear();
        for (final RibbonGroup group : ribbonGroups) {
            for (final RibbonCommand command : group.commands()) {
                final Button button = new Button(GameText.resolve(command.label()), () -> {
                    closeRibbon();
                    command.action().run();
                }).setPrimary(command.on()).setLabelScale(Texts.SMALL);
                button.setEnabled(command.enabled());
                ribbonButtons.add(ribbonBody.add(button));
            }
        }
    }

    private void closeRibbon() {
        ribbonTab = null;
        ribbonGroups = List.of();
        ribbonBody.clear();
        ribbonButtons.clear();
    }

    @Nullable
    private RibbonTabSpan ribbonSpan(final TextKey tab) {
        for (final RibbonTabSpan span : ribbonTabs) {
            if (span.label() == tab) {
                return span;
            }
        }
        return null;
    }

    /**
     * What a tab holds, read from the selection and the folder when it drops down. Home: the clipboard, organizing,
     * a new folder and opening. View: the two layouts this explorer draws, the one in use lit.
     */
    private List<RibbonGroup> ribbonGroupsFor(final TextKey tab) {
        if (tab == FilesTexts.VIEW_TAB) {
            return List.of(new RibbonGroup(FilesTexts.LAYOUT, List.of(
                    new RibbonCommand(FilesTexts.LARGE_ICONS, !atHome(), iconView, () -> showIcons(true)),
                    new RibbonCommand(FilesTexts.DETAILS, !atHome(), !iconView, () -> showIcons(false)))));
        }
        if (tab == FilesTexts.COMPUTER_TAB) {
            // This PC's: open or rename the drive chosen on it, and the system's own pages.
            final String chosen = homeChosen;
            final int volume = volumeIndexOf(chosen);
            return List.of(
                    new RibbonGroup(FilesTexts.LOCATION, List.of(
                            new RibbonCommand(FilesTexts.OPEN, !chosen.isEmpty(), false, () -> go(chosen)),
                            new RibbonCommand(FilesTexts.RENAME, volume >= 0, false,
                                    () -> startVolumeRename(volume)))),
                    new RibbonGroup(FilesTexts.SYSTEM_GROUP, List.of(
                            new RibbonCommand(FilesTexts.OPEN_SETTINGS, true, false,
                                    () -> DesktopScreen.requestOpen("settings")),
                            new RibbonCommand(FilesTexts.UNINSTALL, true, false,
                                    () -> ActiveDesktop.openSettingsPage(SettingsApp.PAGE_PROGRAMS)),
                            new RibbonCommand(FilesTexts.SYSTEM_PROPERTIES, true, false,
                                    () -> ActiveDesktop.openSettingsPage(SettingsApp.PAGE_SYSTEM)))));
        }
        if (tab == FilesTexts.SHARE_TAB) {
            // The folder shown, given to the network to read, or to read and change, as Settings' Network page does.
            final String folder = dir;
            final boolean can = sharable();
            return List.of(new RibbonGroup(FilesTexts.SHARE_WITH, List.of(
                    new RibbonCommand(FilesTexts.SHARE_READ, can, false, () -> share(folder, "read")),
                    new RibbonCommand(FilesTexts.SHARE_WRITE, can, false, () -> share(folder, "write")),
                    new RibbonCommand(FilesTexts.ADVANCED_SHARING, true, false,
                            () -> ActiveDesktop.openSettingsPage(SettingsApp.PAGE_NETWORK)))));
        }
        final Row sel = selectedFileRow();
        final boolean ro = readOnlyVolume();
        final boolean locked = sel != null && sel.file() != null && sel.file().readOnly();
        final boolean editable = sel != null && !ro && !locked;
        // A system's own file can be deleted, not moved, copied or renamed: it is generated, not stored.
        final boolean system = sel != null && sel.file() != null && sel.file().system();
        return List.of(
                new RibbonGroup(FilesTexts.CLIPBOARD, List.of(
                        new RibbonCommand(FilesTexts.CUT, editable && !system, false, () -> cut(sel)),
                        new RibbonCommand(FilesTexts.COPY, sel != null && !locked && !system, false, () -> copy(sel)),
                        new RibbonCommand(FilesTexts.PASTE, !clipboard.isEmpty() && !ro, false, this::paste))),
                new RibbonGroup(FilesTexts.ORGANIZE, List.of(
                        new RibbonCommand(FilesTexts.DELETE, editable, false, this::deleteSelected),
                        new RibbonCommand(FilesTexts.RENAME, editable && !system, false,
                                () -> startRenameAt(selected)))),
                new RibbonGroup(FilesTexts.NEW, List.of(
                        new RibbonCommand(FilesTexts.NEW_FOLDER_COMMAND, !ro, false, this::newFolder))),
                new RibbonGroup(FilesTexts.OPEN, List.of(
                        new RibbonCommand(sel != null && opensAsProgram(sel) ? FilesTexts.RUN : FilesTexts.OPEN,
                                sel != null, false, () -> open(sel)),
                        new RibbonCommand(FilesTexts.PROPERTIES, sel != null, false, () -> openProperties(sel)))));
    }

    /* Does {@code action} with the selected file or folder, and nothing when none is selected. */
    private void onSelected(final Consumer<Row> action) {
        final Row sel = selectedFileRow();
        if (sel != null) {
            action.accept(sel);
        }
    }

    /** The selected row when it is a file or a folder, or null. */
    @Nullable
    private Row selectedFileRow() {
        return selected >= 0 && selected < rows.size() && rows.get(selected).file() != null ? rows.get(selected)
                : null;
    }

    private boolean opensAsProgram(final Row r) {
        return isSetup(r) || r.kind() == Kind.FILE && r.file() != null && isProgram(r.file());
    }

    private void showIcons(final boolean icons) {
        // Quince OS X's icon and list views leave the columns, and Nemo's leave its compact view.
        columnView = false;
        if (compactView) {
            compactView = false;
            iconGrid.setCellSize(iconCellW, iconCellH);
            iconGrid.setScroll(0);
        }
        if (iconView != icons) {
            toggleView();
        }
    }

    /*
     * Nemo's compact view: the grid's cells become short rows, a small picture with the name beside it, as many to a
     * row as the window holds.
     */
    private void showCompact() {
        columnView = false;
        iconView = true;
        compactView = true;
        iconGrid.setCellSize(COMPACT_CELL_W, COMPACT_CELL_H);
        fileList.setScroll(0);
        iconGrid.setScroll(0);
    }

    /** Deletes what is selected, the sweep included, the way the right-button menu's Delete does. */
    private void deleteSelected() {
        ctxRow = selected;
        deleteContextRow();
    }

    /** Frames 7's Organize: the selection's own menu, or the folder's with nothing selected, under the button. */
    private void openOrganize() {
        final Row sel = selectedFileRow();
        ctxRow = sel == null ? -1 : selected;
        openContext(buildContext(sel), organizeButton.x(), organizeButton.bottom());
    }

    /** What the command bar's Open says: Run on a setup or a program. */
    private String openLabel() {
        final Row sel = selectedFileRow();
        return GameText.resolve(sel != null && opensAsProgram(sel) ? FilesTexts.RUN : FilesTexts.OPEN);
    }

    private void openSelected() {
        final Row sel = selectedFileRow();
        if (sel != null) {
            open(sel);
        }
    }

    /** Whether Frames 7's command bar is shown, for a test. */
    public boolean commandBarShown() {
        return organizeButton.visible();
    }

    /** The middle of the command bar's Organize, Open or New folder, by what it says, or null. */
    @Nullable
    public int[] commandPoint(final String label) {
        for (final Button button : List.of(organizeButton, openButton, newFolderButton)) {
            if (button.visible() && button.label().equals(label)) {
                return new int[] {button.x() + button.width() / 2, button.y() + button.height() / 2};
            }
        }
        return null;
    }

    /** The middle of the ribbon tab of that name, or null when the ribbon has none such. */
    @Nullable
    public int[] ribbonTabPoint(final String label) {
        for (final RibbonTabSpan span : ribbonTabs) {
            if (GameText.resolve(span.label()).equals(label)) {
                return new int[] {(span.left() + span.right()) / 2, lastY + FilesLayout.RIBBON_TABS_H / 2};
            }
        }
        return null;
    }

    /** What the dropped-down tab offers, or nothing when every tab is folded. */
    public List<String> ribbonLabels() {
        final List<String> out = new ArrayList<>();
        for (final Button button : ribbonButtons) {
            out.add(button.label());
        }
        return out;
    }

    /** The middle of the dropped-down tab's command of that name, or null. */
    @Nullable
    public int[] ribbonCommandPoint(final String label) {
        for (final Button button : ribbonButtons) {
            if (button.label().equals(label)) {
                return new int[] {button.x() + button.width() / 2, button.y() + button.height() / 2};
            }
        }
        return null;
    }

    /**
     * The throbber this file manager wears at the right end of its toolbar, by the period it belongs to: Frames 95's
     * and XP's marks, Konqueror's gear, Nautilus's ring of dots. A file manager of any other look has none.
     */
    @Nullable
    private String throbberSet() {
        return switch (skin.form()) {
            case BEVEL -> "frames_95";
            case LUNA -> "frames_xp";
            case KDE2 -> "kde2";
            case GNOME1 -> "gnome1";
            default -> null;
        };
    }

    /* A search that found nothing here says so in the middle of the empty list. */
    private void drawNothingFound(final GuiGraphics g, final Font font) {
        if (!rows.isEmpty() || search.query().isEmpty() || !fileList.visible() && !iconGrid.visible()) {
            return;
        }
        final String said = Texts.clip(font, GameText.resolve(FilesTexts.NOTHING_FOUND), fileList.width() - 8);
        Draw.text(g, font, said, fileList.x() + (fileList.width() - font.width(said)) / 2, fileList.y() + 14,
                skin.dim());
    }

    /* The throbber, still at its first picture, turning while a place is slow to answer. */
    private void drawThrobber(final GuiGraphics g, final int x, final int y, final int width) {
        final String set = throbberSet();
        if (set == null) {
            return;
        }
        // The pictures the strip holds, which the system's own rhythm steps through.
        final int frames = "gnome1".equals(set) ? 8 : 12;
        final MotionSpec spec = MotionScope.spec(MotionKinds.BUSY);
        final int frame = throbbing() && !MotionClock.reduced()
                ? Math.min(frames - 1, Rhythm.frame(spec, MotionClock.now() - awaitingSince)) : 0;
        final int side = FilesLayout.THROBBER;
        final ResourceLocation strip =
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/throbber/" + set + ".png");
        Draw.blended(() -> g.blit(strip, x + FilesLayout.throbberX(width), y + FilesLayout.throbberY(), frame * side,
                0, side, side, frames * side, side));
    }

    /** Places every component from the content rectangle; the same layout the next click is read against. */
    private void layout(final int x, final int y, final int width, final int height, final Font font) {
        if (seeker != null) {
            layoutSeeker(x, y, width, height);
            return;
        }
        final FilesLayout.Bar bar = bar();
        final int ny = y + FilesLayout.navY(bar);
        backButton.setBounds(x + FilesLayout.navX(0), ny, FilesLayout.NAV_W, FilesLayout.NAV_H);
        backButton.setEnabled(!back.isEmpty());
        forwardButton.setBounds(x + FilesLayout.navX(1), ny, FilesLayout.NAV_W, FilesLayout.NAV_H);
        forwardButton.setEnabled(!forward.isEmpty());
        upButton.setBounds(x + FilesLayout.navX(2), ny, FilesLayout.NAV_W, FilesLayout.NAV_H);
        upButton.setEnabled(explorer() ? !atHome() : !dir.isEmpty());
        final boolean throbber = throbberSet() != null;
        address.setBounds(x + FilesLayout.addressX(), ny, FilesLayout.addressW(width, throbber), FilesLayout.NAV_H);
        addressEdit.setBounds(x + FilesLayout.addressX(), ny, FilesLayout.addressW(width, throbber),
                FilesLayout.NAV_H);
        search.setBounds(x + FilesLayout.searchX(width, throbber), ny, FilesLayout.SEARCH_W, FilesLayout.NAV_H);
        viewButton.setBounds(x + FilesLayout.viewX(width, throbber), ny, FilesLayout.NAV_W, FilesLayout.NAV_H);
        layoutCommandBar(x, y, font, bar);
        if (ribbonTab != null) {
            layoutRibbonBody(font, x, y);
        }
        layoutClassicToolbar(x, y, width, font, bar);
        layoutDolphinToolbar(x, y, width, font, bar);
        if (!bar.toolbar() || bar == FilesLayout.Bar.MENU_PANES) {
            for (final UiComponent part : List.of(backButton, forwardButton, upButton, address, addressEdit, search,
                    viewButton, searchToggleButton, foldersButton, viewsButton, goButton, placesButton)) {
                part.setVisible(false);
            }
        }
        layoutNinetyFiveToolbar(x, y, font, bar);
        layoutPathBar(x, y, width, font, bar);
        layoutTenBar(x, y, width, bar);

        treeList.setBounds(x, y + FilesLayout.treeY(bar), FilesLayout.TREE_W,
                FilesLayout.treeH(height, bar) - bottomPaneH());
        // Frames XP's task pane stands where the tree is while Folders is off; a window of one pane has neither.
        treeList.setVisible((menuStrip == null || foldersShown || style == PanelStyle.CINNAMON) && !onePane());

        final int lx = onePane() ? x : x + FilesLayout.listX();
        final int lw = onePane() ? listWidth : FilesLayout.listW(listWidth);
        columns.setBounds(lx, y + FilesLayout.colsY(bar), lw, FilesLayout.COLS_H);
        columns.setColumnX(lx + 4 + FilesLayout.ICON_W + 3, x + FilesLayout.typeColX(listWidth, typeColW, sizeColW),
                x + FilesLayout.sizeColX(listWidth, sizeColW));

        placeList(lx, y + FilesLayout.listY(bar), lw, FilesLayout.listH(height, bar) - bottomPaneH());
        // GNOME Files' Connect to Server, along the foot of Other Locations.
        final boolean connecting = dir.equals(ExplorerHome.OTHER_KEY);
        connectField.setVisible(connecting);
        connectButton.setVisible(connecting);
        if (connecting) {
            final int cy = y + FilesLayout.listY(bar) + FilesLayout.listH(height, bar) - bottomPaneH()
                    - CONNECT_ROW_H + 2;
            final int labelW = font.width(GameText.resolve(ExplorerHome.CONNECT_TO_SERVER)) + 8;
            final int buttonW = font.width(connectButton.label()) + 10;
            connectButton.setBounds(lx + lw - buttonW - 2, cy, buttonW, FilesLayout.NAV_H);
            connectField.setBounds(lx + labelW, cy, Math.max(20, lw - labelW - buttonW - 6), FilesLayout.NAV_H);
        }
        if (atHome()) {
            columns.setVisible(false);
            fileList.setVisible(false);
            iconGrid.setVisible(false);
        } else {
            // The headings name the list's columns; a grid of icons has none, so none stand over it.
            columns.setVisible(!iconView);
        }
        layoutRenameFields(listWidth);

        final int sy = y + FilesLayout.statusY(height) + 2;
        /*
         * The two parts share the bar by what each says, the left one as wide as its words and the right one taking
         * the rest, so a drive's free space and capacity are read whole beside "1 object(s) selected".
         */
        final int leftW = Math.min(width / 2 - 3, font.width(statusLeftText()) + 8);
        statusLeft.setBounds(x + 3, sy, leftW, 8);
        // Short of File Explorer's two view keys, which stand at the bar's right end.
        final int keysW = viewKeysOnBar() ? VIEW_KEY_W * 2 + 6 : 0;
        statusRight.setBounds(x + 3 + leftW + 4, sy, Math.max(0, width - leftW - 13 - keysW), 8);
        // GNOME's Files has no status bar: what is chosen floats in the view's corner instead; nor an up button.
        final boolean gnome = style == PanelStyle.GNOME;
        statusLeft.setVisible(!gnome);
        statusRight.setVisible(!gnome);
        if (gnome) {
            upButton.setVisible(false);
        }
    }

    /** The list's well: the rows, or the icons in as many columns and rows as it holds. */
    private void placeList(final int lx, final int listY, final int lw, final int listH) {
        fileList.setBounds(lx, listY, lw, listH);
        fileList.setVisible(!iconView);
        final int cols = Math.max(1, (lw - 4) / iconGrid.cellWidth());
        final int gridRows = Math.max(1, (listH - 2) / iconGrid.cellHeight());
        iconGrid.setColumns(cols).setVisibleRows(gridRows).setTotalRows((rows.size() + cols - 1) / cols)
                .setCellCount(rows.size()).place(lx + 2, listY + 2);
        iconGrid.setVisible(iconView);
    }

    /**
     * The Seeker's pieces: on Quince OS X back, forward and the views over the sidebar and the list, the list's
     * headings while it shows rows; on the classic systems the list alone, under the figures.
     */
    private void layoutSeeker(final int x, final int y, final int width, final int height) {
        final SeekerLayout.Form form = seekerForm();
        if (form == SeekerLayout.Form.X) {
            final int by = y + SeekerLayout.buttonY();
            backButton.setBounds(x + SeekerLayout.buttonX(0), by, SeekerLayout.BUTTON_W, SeekerLayout.BUTTON_H);
            backButton.setEnabled(!back.isEmpty());
            forwardButton.setBounds(x + SeekerLayout.buttonX(1), by, SeekerLayout.BUTTON_W, SeekerLayout.BUTTON_H);
            forwardButton.setEnabled(!forward.isEmpty());
            iconsButton.setBounds(x + SeekerLayout.viewX(0), by, SeekerLayout.VIEW_W, SeekerLayout.BUTTON_H);
            iconsButton.setPrimary(iconView && !columnView);
            listButton.setBounds(x + SeekerLayout.viewX(1), by, SeekerLayout.VIEW_W, SeekerLayout.BUTTON_H);
            listButton.setPrimary(!iconView && !columnView);
            columnsButton.setBounds(x + SeekerLayout.viewX(2), by, SeekerLayout.VIEW_W + 4, SeekerLayout.BUTTON_H);
            columnsButton.setPrimary(columnView);
            actionButton.setBounds(x + SeekerLayout.viewX(2) + SeekerLayout.VIEW_W + 4 + SeekerLayout.VIEWS_GAP, by,
                    SeekerLayout.VIEW_W * 2, SeekerLayout.BUTTON_H);
            treeList.setBounds(x, y + SeekerLayout.listY(form), form.sidebar(), SeekerLayout.listH(form, height));
        }
        final int lx = x + SeekerLayout.listX(form);
        // The Seeker's scroll bar stands down the list's right edge, its grow box at the foot of it.
        final int lw = SeekerLayout.listW(form, width) - SCROLL_W;
        final int listY = y + SeekerLayout.listY(form);
        final int listH = SeekerLayout.listH(form, height);
        seekerBar = new int[] {lx + lw, listY, SCROLL_W, listH};
        columnArea = new int[] {lx, listY, lw + SCROLL_W, listH};
        if (columnView) {
            // The columns take the list's room: no headings, no list, no grid.
            seekerBar = new int[] {0, 0, 0, 0};
            columns.setVisible(false);
            fileList.setVisible(false);
            iconGrid.setVisible(false);
            ensureColumns();
            layoutRenameFields(width);
            return;
        }
        columns.setVisible(!iconView);
        if (iconView) {
            placeList(lx, listY, lw, listH);
        } else {
            columns.setBounds(lx, listY, lw, FilesLayout.COLS_H);
            columns.setColumnX(lx + 4 + FilesLayout.ICON_W + 3, x + FilesLayout.typeColX(width, typeColW, sizeColW),
                    x + FilesLayout.sizeColX(width, sizeColW));
            placeList(lx, listY + FilesLayout.COLS_H, lw, listH - FilesLayout.COLS_H);
        }
        layoutRenameFields(width);
    }

    /*
     * Quince OS X's columns for the folder open: the one above the one above it, the one above it, and it, each a
     * column listing its folder with the next one on the way lit.
     */
    private void ensureColumns() {
        if (columnsFor.equals(dir) && !columnPanes.isEmpty()) {
            return;
        }
        columnsFor = dir;
        columnPanes.clear();
        final List<String> chain = new ArrayList<>();
        String at = dir;
        chain.add(0, at);
        while (!at.isEmpty() && chain.size() < COLUMNS) {
            at = parentOf(at);
            chain.add(0, at);
        }
        for (int i = 0; i < chain.size(); i++) {
            final SplitPane pane = new SplitPane(host, chain.get(i), this::go);
            if (i + 1 < chain.size()) {
                pane.mark(chain.get(i + 1));
            }
            columnPanes.add(pane);
        }
    }

    /* The columns drawn side by side over the list's room. */
    private void drawColumns(final GuiGraphics g, final Font font) {
        if (!columnView || columnPanes.isEmpty()) {
            return;
        }
        final int w = columnArea[2] / COLUMNS;
        for (int i = 0; i < columnPanes.size(); i++) {
            columnPanes.get(i).draw(g, font, skin, columnArea[0] + i * w, columnArea[1], w - 1, columnArea[3],
                    iconSet());
        }
    }

    /* Quince OS X's action menu: a new folder, what is chosen opened, its information, and the trash. */
    private void openActions() {
        final Row sel = selectedFileRow();
        final boolean ro = readOnlyVolume() || onNetwork();
        openContext(List.of(
                item(FilesTexts.NEW_FOLDER_COMMAND, !ro, this::newFolder),
                item(FilesTexts.OPEN, sel != null, () -> open(sel)),
                item(FilesTexts.GET_INFO, sel != null, () -> openProperties(sel)),
                item(FilesTexts.MOVE_TO_TRASH, sel != null && !ro, this::deleteSelected)),
                actionButton.x(), actionButton.bottom());
    }

    /** The shape of the Seeker this explorer is: the Quince System's, Quince OS 9's, or Quince OS X's and after. */
    private SeekerLayout.Form seekerForm() {
        if (seeker == QuinceLook.ONE_BIT) {
            return SeekerLayout.Form.CLASSIC;
        }
        return seeker == QuinceLook.PLATINUM ? SeekerLayout.Form.PLATINUM : SeekerLayout.Form.X;
    }

    /**
     * Frames 7's command bar: Organize first, then Open while a file or folder is selected, then New folder, each as
     * wide as its words. Hidden on every other system.
     */
    private void layoutCommandBar(final int x, final int y, final Font font, final FilesLayout.Bar bar) {
        // Frames 7's buttons; Frames 11 draws its own command bar.
        final boolean command = bar == FilesLayout.Bar.COMMAND && style != PanelStyle.FRAMES_11;
        // Frames 7's bar is the place's own: Computer's commands there, a folder's Open, Share with and New folder.
        final boolean computer = command && dir.equals(ExplorerHome.COMPUTER);
        final boolean folder = command && !atHome();
        organizeButton.setVisible(command);
        openButton.setVisible(folder && selectedFileRow() != null);
        shareWithButton.setVisible(folder && sharable());
        newFolderButton.setVisible(folder);
        systemPropertiesButton.setVisible(computer);
        uninstallButton.setVisible(computer);
        mapDriveButton.setVisible(computer);
        overflowButton.setVisible(false);
        overflowed.clear();
        if (!command) {
            return;
        }
        final int cy = y + FilesLayout.commandY(bar);
        final int overflowW = font.width(overflowButton.label()) + 10;
        final int right = x + contentW - 3;
        int cx = x + 3;
        for (final Button button : List.of(organizeButton, openButton, shareWithButton, newFolderButton,
                systemPropertiesButton, uninstallButton, mapDriveButton)) {
            if (!button.visible()) {
                continue;
            }
            final int w = font.width(button.label()) + 10;
            // What does not fit waits behind >>, as the real bar folds its last commands away in a narrow window.
            if (!overflowed.isEmpty() || cx + w > right - overflowW - 2) {
                button.setVisible(false);
                overflowed.add(button);
                continue;
            }
            button.setBounds(cx, cy, w, FilesLayout.COMMAND_BUTTON_H);
            cx += w + 2;
        }
        if (!overflowed.isEmpty()) {
            overflowButton.setVisible(true);
            overflowButton.setBounds(right - overflowW, cy, overflowW, FilesLayout.COMMAND_BUTTON_H);
        }
        newFolderButton.setEnabled(!readOnlyVolume());
    }

    /*
     * Frames XP's and 95's toolbar: back, forward and up where they always are, then Search, Folders and Views; the
     * address under it as a field of its own with Go at its end. The trail, the view toggle and, until Search is
     * pressed, the search box are not theirs.
     */
    private void layoutClassicToolbar(final int x, final int y, final int width, final Font font,
                                      final FilesLayout.Bar bar) {
        final boolean classic = bar == FilesLayout.Bar.MENU;
        for (final Button button : List.of(searchToggleButton, foldersButton, viewsButton, goButton)) {
            button.setVisible(classic);
        }
        // Frames 95 had no Search on its Explorer's toolbar, nor a task pane for Folders to give way to.
        searchToggleButton.setVisible(classic && style == PanelStyle.FRAMES_XP);
        foldersButton.setVisible(classic && style == PanelStyle.FRAMES_XP);
        if (!classic) {
            return;
        }
        address.setVisible(false);
        viewButton.setVisible(false);
        search.setVisible(searching);
        // CDE's File Manager has no toolbar of buttons: its iconic path stands in that row, its View is a menu.
        final boolean cde = style == PanelStyle.CDE;
        if (cde) {
            for (final Button button : List.of(backButton, forwardButton, upButton, viewsButton, goButton)) {
                button.setVisible(false);
            }
        }
        final int ny = y + FilesLayout.navY(bar);
        int bx = x + FilesLayout.addressX() + 2;
        if (style == PanelStyle.FRAMES_XP) {
            bx = layoutXpToolbar(x + 2, ny, font);
        } else {
            for (final Button button : List.of(searchToggleButton, foldersButton, viewsButton)) {
                if (button.visible()) {
                    final int w = font.width(button.label()) + 8;
                    button.setBounds(bx, ny, w, FilesLayout.NAV_H);
                    bx += w + 2;
                }
            }
        }
        searchToggleButton.setPrimary(searching);
        foldersButton.setPrimary(foldersShown);
        if (searching) {
            search.setBounds(Math.max(bx + 2, x + width - FilesLayout.SEARCH_W - 2), ny, FilesLayout.SEARCH_W,
                    FilesLayout.NAV_H);
        }
        // The address row: its label, the path as a field always there to type over, and Go.
        final int ay = y + FilesLayout.addressRowY(bar) + (FilesLayout.ADDRESS_ROW_H - 1 - FilesLayout.NAV_H) / 2;
        final int labelW = font.width(GameText.resolve(cde ? FilesTexts.CURRENT_FOLDER : FilesTexts.ADDRESS)) + 6;
        final boolean xp = style == PanelStyle.FRAMES_XP;
        final int goW = cde ? 0 : xp ? XpToolbar.namedWidth(font, goButton.label()) : font.width(goButton.label()) + 10;
        // Frames XP's address ends in the caret of the places it can be set to, inside the field's frame.
        final int caretW = xp ? FilesLayout.NAV_H : 0;
        addressEdit.setVisible(true);
        addressEdit.setBounds(x + labelW, ay, width - labelW - goW - caretW - 4, FilesLayout.NAV_H);
        placesButton.setVisible(xp);
        placesButton.setBounds(x + width - goW - caretW - 3, ay, caretW, FilesLayout.NAV_H);
        goButton.setBounds(x + width - goW - 2, ay, goW, FilesLayout.NAV_H);
        if (!addressEdit.isFocused()) {
            addressEdit.set(typedPath());
        }
    }

    /*
     * Frames XP's toolbar from its left: Back, Forward and Up, a rule, Search and Folders, a rule, Views, each as wide
     * as its picture and name; answers where the room after them starts.
     */
    private int layoutXpToolbar(final int left, final int ny, final Font font) {
        int tx = left;
        final int[] widths = {XpToolbar.backWidth(font, GameText.resolve(FilesTexts.BACK_BUTTON)),
            XpToolbar.forwardWidth(), XpToolbar.upWidth(), XpToolbar.namedWidth(font, searchToggleButton.label()),
            XpToolbar.namedWidth(font, foldersButton.label()), XpToolbar.viewsWidth()};
        final List<Button> buttons = List.of(backButton, forwardButton, upButton, searchToggleButton, foldersButton,
                viewsButton);
        for (int i = 0; i < buttons.size(); i++) {
            // A rule stands before Search and before Views, with room on both sides of it.
            tx += i == 3 || i == 5 ? 7 : 0;
            buttons.get(i).setVisible(true);
            buttons.get(i).setBounds(tx, ny, widths[i], FilesLayout.NAV_H);
            tx += widths[i] + 1;
        }
        return tx + 2;
    }

    /*
     * The bar of GNOME's Files, Nemo and Dolphin, a button of a picture each: back and forward, Nemo's up, Dolphin's
     * view modes, then the path; at the right end the search, GNOME's grid-or-list switch and menu, Nemo's view modes,
     * Dolphin's Split and menu. The search box comes out beside them while searching.
     */
    private void layoutPathBar(final int x, final int y, final int width, final Font font, final FilesLayout.Bar bar) {
        if (!pathBarStyle()) {
            menuButton.setVisible(false);
            return;
        }
        final boolean gnome = style == PanelStyle.GNOME;
        final boolean nemo = style == PanelStyle.CINNAMON;
        final boolean dolphin = style == PanelStyle.KDE;
        final int ny = y + FilesLayout.navY(bar);
        final int bw = PathBarFaces.BUTTON_W;
        final int h = FilesLayout.NAV_H;
        int lx = x + 2;
        final List<Button> left = new ArrayList<>(List.of(backButton, forwardButton));
        if (nemo) {
            left.add(upButton);
        }
        upButton.setVisible(nemo);
        for (final Button button : left) {
            button.setVisible(true);
            button.setBounds(lx, ny, bw, h);
            lx += bw + 1;
        }
        lx += 4;
        iconsButton.setVisible(nemo || dolphin);
        listButton.setVisible(nemo || dolphin);
        viewButton.setVisible(gnome);
        if (dolphin) {
            iconsButton.setBounds(lx, ny, bw, h);
            listButton.setBounds(lx + bw + 1, ny, bw, h);
            lx += (bw + 1) * 2 + 4;
        }
        menuButton.setVisible(gnome || dolphin);
        searchToggleButton.setVisible(true);
        compactButton.setVisible(nemo);
        final List<Button> right = gnome ? List.of(searchToggleButton, viewButton, menuButton)
                : nemo ? List.of(searchToggleButton, iconsButton, listButton, compactButton)
                : List.of(searchToggleButton, menuButton);
        int rx = x + width - 2;
        for (int i = right.size() - 1; i >= 0; i--) {
            rx -= bw;
            right.get(i).setBounds(rx, ny, bw, h);
            rx -= 1;
        }
        if (dolphin) {
            final int splitW = font.width(splitButton.label()) + 10;
            rx -= splitW + 3;
            splitButton.setBounds(rx, ny, splitW, h);
            splitButton.setPrimary(split != null);
        }
        search.setVisible(searching);
        if (searching) {
            rx -= FilesLayout.SEARCH_W + 3;
            search.setBounds(rx, ny, FilesLayout.SEARCH_W, h);
        }
        address.setVisible(!addressEdit.visible());
        address.setBounds(lx, ny, Math.max(20, rx - 4 - lx), h);
        addressEdit.setBounds(lx, ny, Math.max(20, rx - 4 - lx), h);
    }

    /* GNOME's and Dolphin's menu: what the open folder can take, and seeing it again. */
    private void openPathBarMenu() {
        final boolean ro = readOnlyVolume() || atHome() || onNetwork();
        openContext(List.of(
                item(FilesTexts.NEW_FOLDER_COMMAND, !ro, this::newFolder),
                item(FilesTexts.PASTE, !clipboard.isEmpty() && !ro, this::paste),
                item(FilesTexts.SELECT_ALL, !atHome(), this::selectAll),
                ContextMenu.Item.separator(),
                item(FilesTexts.REFRESH, true, this::refresh)), menuButton.x(), menuButton.y() + menuButton.height());
    }

    /*
     * Frames 95's Explorer toolbar: the place box, then its buttons in their groups, a gap between two groups; a
     * button that can do nothing right then is greyed. Hidden everywhere else.
     */
    private void layoutNinetyFiveToolbar(final int x, final int y, final Font font, final FilesLayout.Bar bar) {
        final boolean shown = bar == FilesLayout.Bar.MENU_PANES;
        placeBox.setVisible(shown);
        for (final Button button : ninetyFiveButtons) {
            button.setVisible(shown);
        }
        if (!shown) {
            return;
        }
        final int ny = y + FilesLayout.navY(bar);
        placeBox.setBounds(x + 2, ny, Frames95Toolbar.PLACE_W, FilesLayout.NAV_H);
        int bx = x + 2 + Frames95Toolbar.PLACE_W + Frames95Toolbar.GROUP_GAP + 2;
        for (int i = 0; i < ninetyFiveButtons.size(); i++) {
            bx += NINETY_FIVE_GROUPS.contains(i) ? Frames95Toolbar.GROUP_GAP : 0;
            ninetyFiveButtons.get(i).setBounds(bx, ny, Frames95Toolbar.BUTTON_W, FilesLayout.NAV_H);
            bx += Frames95Toolbar.BUTTON_W;
        }
        final boolean chosen = selectedFileRow() != null;
        final boolean writable = !readOnlyVolume() && !atHome() && !onNetwork();
        ninetyFiveButtons.get(0).setEnabled(!atHome());
        ninetyFiveButtons.get(1).setEnabled(chosen && writable);
        ninetyFiveButtons.get(2).setEnabled(chosen);
        ninetyFiveButtons.get(3).setEnabled(writable && !clipboard.isEmpty());
        // The explorer keeps no history of what it did, so there is nothing for Undo to take back.
        ninetyFiveButtons.get(4).setEnabled(false);
        ninetyFiveButtons.get(5).setEnabled(chosen && writable);
        ninetyFiveButtons.get(6).setEnabled(chosen);
    }

    /*
     * File Explorer's bar: back, forward and the caret of the recent places, up; the address with the place's picture,
     * its caret and refresh at its end; the search box. The ribbon's help stands at the end of its tabs.
     */
    private void layoutTenBar(final int x, final int y, final int width, final FilesLayout.Bar bar) {
        final boolean ten = style == PanelStyle.FRAMES_10 && seeker == null && bar == FilesLayout.Bar.RIBBON;
        for (final Button button : List.of(historyButton, addressCaret, refreshButton, helpButton)) {
            button.setVisible(ten);
        }
        if (!ten) {
            return;
        }
        final int ny = y + FilesLayout.navY(bar);
        final int h = FilesLayout.NAV_H;
        backButton.setBounds(x + 2, ny, FilesLayout.NAV_W, h);
        forwardButton.setBounds(x + 2 + FilesLayout.NAV_W + 1, ny, FilesLayout.NAV_W, h);
        historyButton.setBounds(x + 2 + (FilesLayout.NAV_W + 1) * 2, ny, 7, h);
        historyButton.setEnabled(!back.isEmpty() || !forward.isEmpty());
        upButton.setBounds(x + 2 + (FilesLayout.NAV_W + 1) * 2 + 8, ny, FilesLayout.NAV_W, h);
        final int ax = upButton.x() + FilesLayout.NAV_W + 3;
        // The views are switched from the status bar's keys: the search box ends the bar.
        viewButton.setVisible(false);
        search.setBounds(x + width - FilesLayout.SEARCH_W - 2, ny, FilesLayout.SEARCH_W, h);
        final int searchX = search.visible() ? search.x() : x + width - 2;
        final int aw = Math.max(30, searchX - 3 - ax);
        address.setBounds(ax, ny, aw - h * 2, h);
        addressEdit.setBounds(ax, ny, aw - h * 2, h);
        addressCaret.setBounds(ax + aw - h * 2, ny, h, h);
        refreshButton.setBounds(ax + aw - h, ny, h, h);
        helpButton.setBounds(x + width - 12, y + 1, 10, FilesLayout.RIBBON_TABS_H - 2);
    }

    /* The places gone through lately, the newest first, each going there again when chosen. */
    private void openHistory() {
        final List<ContextMenu.Item> items = new ArrayList<>();
        final List<String> seen = new ArrayList<>();
        for (int i = back.size() - 1; i >= 0 && seen.size() < HISTORY_SHOWN; i--) {
            final String place = back.get(i);
            if (!seen.contains(place) && !place.equals(dir)) {
                seen.add(place);
                items.add(new ContextMenu.Item(nameOfPlace(place), true, () -> go(place)));
            }
        }
        if (!items.isEmpty()) {
            openContext(items, historyButton.x(), historyButton.y() + historyButton.height());
        }
    }

    /* What a place gone through is called in the history's list: the explorer's own by name, a folder by its own. */
    private String nameOfPlace(final String place) {
        if (place.equals(ExplorerHome.QUICK) || place.equals(ExplorerHome.COMPUTER)
                || place.equals(ExplorerHome.LIBRARIES_KEY)) {
            return placeNameOf(place);
        }
        if (place.isEmpty()) {
            return onDrive(systemDiskName(), letterOf(""));
        }
        return place.equals(NET_ROOT) ? GameText.resolve(FilesTexts.NETWORK) : baseName(place);
    }

    /* The address's picture: This PC's, Quick access's star, or a folder's. */
    private void drawAddressIcon(final GuiGraphics g, final int ix, final int iy) {
        final String set = iconSet();
        final ResourceLocation picture = dir.equals(ExplorerHome.COMPUTER)
                ? SkinSprites.find("program", "this_pc", "frames_10", set)
                : SkinSprites.find("file", dir.equals(ExplorerHome.QUICK) ? "home" : "folder", "folder", set);
        SkinSprites.draw(g, picture, ix, iy, XpToolbar.ICON, XpToolbar.ICON, FileIcons.SIZE);
    }

    /* The address caret's list: the places the tree lists, the one shown ticked, each going there when chosen. */
    private void openPlaces() {
        final List<ContextMenu.Item> items = new ArrayList<>();
        for (final TreeItem place : classicTree()) {
            final String target = place.target();
            final String label = (target.equals(dir) ? "> " : "  ") + place.label();
            items.add(new ContextMenu.Item(label, true, () -> go(target)));
        }
        openContext(items, addressEdit.x(), addressEdit.y() + addressEdit.height());
    }

    /*
     * Frames XP's and 95's menu bar: File, Edit, View, then Favorites on Frames XP, Tools and Help, each read when it
     * drops so it offers what can be done right then.
     */
    private List<MenuStrip.Menu> classicMenus() {
        final List<MenuStrip.Menu> out = new ArrayList<>();
        out.add(new MenuStrip.Menu(FilesTexts.MENU_FILE, this::fileMenu));
        out.add(new MenuStrip.Menu(FilesTexts.MENU_EDIT, this::editMenu));
        out.add(new MenuStrip.Menu(FilesTexts.MENU_VIEW, this::viewMenu));
        if (style == PanelStyle.FRAMES_XP) {
            out.add(new MenuStrip.Menu(FilesTexts.MENU_FAVORITES, this::favoritesMenu));
        }
        // Frames 95's My Computer has no Tools: File, Edit, View and Help, as its window of big icons had.
        out.add(new MenuStrip.Menu(FilesTexts.MENU_TOOLS, this::toolsMenu,
                () -> !(style == PanelStyle.FRAMES_95 && onePane())));
        out.add(new MenuStrip.Menu(FilesTexts.MENU_HELP, () -> List.of(item(FilesTexts.ABOUT_SYSTEM, true,
                this::openSystemProperties))));
        return out;
    }

    /*
     * CDE's File Manager's menu bar: File, with going about and the floppy and the CD-ROM; Selected, for what is
     * chosen; View; and Help.
     */
    private List<MenuStrip.Menu> cdeMenus() {
        return List.of(
                new MenuStrip.Menu(FilesTexts.MENU_FILE, this::cdeFileMenu),
                new MenuStrip.Menu(FilesTexts.MENU_SELECTED, this::cdeSelectedMenu),
                new MenuStrip.Menu(FilesTexts.MENU_VIEW, () -> {
                    final List<ContextMenu.Item> out = new ArrayList<>(viewItems());
                    out.add(ContextMenu.Item.separator());
                    out.add(marked(FilesTexts.SHOW_HIDDEN, showHidden, () -> {
                        showHidden = !showHidden;
                        applyFilterAndSort();
                    }));
                    out.add(item(FilesTexts.REFRESH, true, this::refresh));
                    return out;
                }),
                new MenuStrip.Menu(FilesTexts.MENU_HELP, () -> List.of(item(FilesTexts.ABOUT_SYSTEM, true,
                        () -> DesktopScreen.requestOpen("jsc:this_pc")))));
    }

    private List<ContextMenu.Item> cdeFileMenu() {
        final boolean ro = readOnlyVolume() || onNetwork();
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(item(FilesTexts.NEW_FOLDER_DOTS, !ro, this::newFolder));
        out.add(ContextMenu.Item.submenu(GameText.resolve(FilesTexts.NEW_FILE_DOTS), newItems(ro)));
        out.add(ContextMenu.Item.separator());
        out.add(item(FilesTexts.GO_HOME, true, () -> go(unixTree().homePath())));
        out.add(item(FilesTexts.GO_UP, !dir.isEmpty(), this::goUp));
        out.add(item(FilesTexts.GO_TO, true, this::startAddressEdit));
        out.add(ContextMenu.Item.separator());
        if (!DesktopScreen.terminalName().isEmpty()) {
            out.add(item(FilesTexts.OPEN_TERMINAL, true, this::openInTerminal));
            out.add(ContextMenu.Item.separator());
        }
        out.add(item(FilesTexts.OPEN_FLOPPY, driveOf("floppy_drive") != null,
                () -> go(driveOf("floppy_drive"))));
        out.add(item(FilesTexts.OPEN_CDROM, opticalDrive() != null, () -> go(opticalDrive())));
        out.add(ContextMenu.Item.separator());
        out.add(item(FilesTexts.CLOSE, true, () -> closeAsked = true));
        return out;
    }

    private List<ContextMenu.Item> cdeSelectedMenu() {
        final Row sel = selectedFileRow();
        final boolean ro = readOnlyVolume() || onNetwork();
        final boolean editable = sel != null && !ro && sel.file() != null && !sel.file().readOnly();
        return List.of(
                item(FilesTexts.OPEN, sel != null, () -> open(sel)),
                item(FilesTexts.RENAME, editable && !sel.file().system(), () -> startRenameAt(selected)),
                item(FilesTexts.COPY, sel != null, () -> copy(sel)),
                item(FilesTexts.CUT, editable, () -> cut(sel)),
                item(FilesTexts.PASTE, !clipboard.isEmpty() && !ro, this::paste),
                ContextMenu.Item.separator(),
                item(FilesTexts.PUT_IN_TRASH, editable, this::deleteSelected),
                item(FilesTexts.PROPERTIES, sel != null, () -> openProperties(sel)));
    }

    /* The key of the first drive of that kind the machine has, or null with none. */
    @Nullable
    private String driveOf(final String icon) {
        for (final DiskFilesPayload.WireVolume v : volumes) {
            if (v.icon().equals(icon)) {
                return v.key();
            }
        }
        return null;
    }

    /* The key of the machine's first optical drive, a CD, DVD or Blu-ray one, or null with none. */
    @Nullable
    private String opticalDrive() {
        for (final String kind : List.of("cd_drive", "dvd_drive", "blu_ray_drive")) {
            final String key = driveOf(kind);
            if (key != null) {
                return key;
            }
        }
        return null;
    }

    @Override
    public boolean wantsToClose() {
        return closeAsked;
    }

    /*
     * CDE's iconic path, in the toolbar's row: a folder for each step from the root, its name beside it, the open one
     * pressed in. A click on a step goes there.
     */
    private void drawIconicPath(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        iconicSpans.clear();
        iconicTargets.clear();
        final List<String> names = new ArrayList<>();
        names.add("/");
        iconicTargets.add("");
        String acc = "";
        for (final String seg : (onMedia() ? "" : dir).split("/")) {
            if (!seg.isEmpty()) {
                acc = acc.isEmpty() ? seg : acc + "/" + seg;
                names.add(seg);
                iconicTargets.add(acc);
            }
        }
        int sx = x + 3;
        for (int i = 0; i < names.size(); i++) {
            final String name = Texts.clip(font, names.get(i), width / 4);
            final int w = ICONIC_ICON + 3 + font.width(name) + 6;
            if (sx + w > x + width - 2) {
                break;
            }
            if (i == names.size() - 1) {
                g.fill(sx, y + 1, sx + w, y + FilesLayout.TOOL_H - 1, skin.listSelect());
                Draw.outline(g, sx, y + 1, w, FilesLayout.TOOL_H - 2, skin.edge());
            }
            g.pose().pushPose();
            g.pose().translate(sx + 2, y + (FilesLayout.TOOL_H - ICONIC_ICON) / 2F, 0);
            g.pose().scale(ICONIC_ICON / (float) FileIcons.SIZE, ICONIC_ICON / (float) FileIcons.SIZE, 1F);
            FileIcons.draw(g, 0, 0, FileIcons.Kind.FOLDER, iconSet());
            g.pose().popPose();
            Draw.text(g, font, name, sx + ICONIC_ICON + 5, y + (FilesLayout.TOOL_H - 8) / 2, skin.text());
            iconicSpans.add(new int[] {sx, sx + w});
            sx += w + 3;
        }
    }

    /* A click on CDE's iconic path goes to the step under it; false when the click is not on the path's row. */
    private boolean iconicClicked(final double mx, final double my) {
        final int top = lastY + FilesLayout.toolY(bar());
        if (my < top || my >= top + FilesLayout.TOOL_H) {
            return false;
        }
        for (int i = 0; i < iconicSpans.size(); i++) {
            if (mx >= iconicSpans.get(i)[0] && mx < iconicSpans.get(i)[1]) {
                go(iconicTargets.get(i));
                return true;
            }
        }
        return true;
    }

    /* Nemo's menu bar: File, Edit and View as the classic one's, then Go to its places, and Help. */
    private List<MenuStrip.Menu> nemoMenus() {
        return List.of(
                new MenuStrip.Menu(FilesTexts.MENU_FILE, this::fileMenu),
                new MenuStrip.Menu(FilesTexts.MENU_EDIT, this::editMenu),
                new MenuStrip.Menu(FilesTexts.MENU_VIEW, this::viewMenu),
                new MenuStrip.Menu(FilesTexts.MENU_GO, () -> List.of(
                        item(FileDialogTexts.HOME, true, () -> go(unixTree().homePath())),
                        item(ExplorerHome.COMPUTER_PLACE, true, () -> go(ExplorerHome.COMPUTER)),
                        item(FilesTexts.RECENT, true, () -> go(RECENT_KEY)),
                        item(FilesTexts.NETWORK, true, () -> go(NET_ROOT)))),
                new MenuStrip.Menu(FilesTexts.MENU_HELP, () -> List.of(item(FilesTexts.ABOUT_SYSTEM, true,
                        () -> DesktopScreen.requestOpen("jsc:this_pc")))));
    }

    /*
     * Nemo's sidebar: My Computer (the home and its folders, Recent, the File System with a bar of how full it is, the
     * trash), Devices (every drive with its own bar) and Network.
     */
    private List<TreeItem> nemoSidebar() {
        final UnixTree tree = unixTree();
        final List<TreeItem> out = new ArrayList<>();
        out.add(new TreeItem(GameText.resolve(ExplorerHome.MY_COMPUTER), "", true, false, -1));
        out.add(new TreeItem(GameText.resolve(FileDialogTexts.HOME), tree.homePath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DESKTOP), tree.desktopPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DOCUMENTS), tree.documentsPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_MUSIC), tree.musicPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_PICTURES), tree.picturesPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_VIDEOS), tree.homePath() + "/Videos", false, false,
                -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DOWNLOADS), tree.homePath() + "/Downloads", false,
                false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.RECENT), RECENT_KEY, false, false, -1));
        for (int i = 0; i < volumes.size(); i++) {
            if (volumes.get(i).key().isEmpty()) {
                // The system disk, which Nemo calls the File System, sits among the home's places with its bar.
                out.add(new TreeItem(GameText.resolve(FilesTexts.FILE_SYSTEM), "", false, false, i));
            }
        }
        out.add(new TreeItem(trashName(), TRASH_PLACE, false, false, -1));
        // The folder the machine's programs are written in, bookmarked as a player's Nemo would have it.
        out.add(new TreeItem(GameText.resolve(FilesTexts.BOOKMARKS), "", true, false, -1));
        out.add(new TreeItem(CodeWorkspace.HOME, CodeWorkspace.HOME, false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.DEVICES), "", true, false, -1));
        for (int i = 0; i < volumes.size(); i++) {
            final DiskFilesPayload.WireVolume v = volumes.get(i);
            if (!v.key().isEmpty() && !v.key().equals(NET_ROOT)) {
                out.add(new TreeItem(GameText.resolve(v.label()), v.key(), false, v.removable(), i));
            }
        }
        out.add(new TreeItem(GameText.resolve(FilesTexts.NETWORK), "", true, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.NETWORK), NET_ROOT, false, false, -1));
        return out;
    }

    private List<ContextMenu.Item> fileMenu() {
        final Row sel = selectedFileRow();
        final boolean ro = readOnlyVolume() || atHome() || onNetwork();
        final boolean editable = sel != null && !ro && sel.file() != null && !sel.file().readOnly();
        return List.of(
                ContextMenu.Item.submenu(GameText.resolve(FilesTexts.NEW), newItems(ro)),
                ContextMenu.Item.separator(),
                item(FilesTexts.DELETE, editable, this::deleteSelected),
                item(FilesTexts.RENAME, editable && !sel.file().system(), () -> startRenameAt(selected)),
                item(FilesTexts.PROPERTIES, sel != null, () -> openProperties(sel)));
    }

    private List<ContextMenu.Item> editMenu() {
        final Row sel = selectedFileRow();
        final boolean ro = readOnlyVolume() || atHome() || onNetwork();
        final boolean locked = sel != null && sel.file() != null && (sel.file().readOnly() || sel.file().system());
        return List.of(
                item(FilesTexts.CUT, sel != null && !ro && !locked, () -> cut(sel)),
                item(FilesTexts.COPY, sel != null && !locked, () -> copy(sel)),
                item(FilesTexts.PASTE, !clipboard.isEmpty() && !ro, this::paste),
                ContextMenu.Item.separator(),
                item(FilesTexts.SELECT_ALL, !atHome(), this::selectAll));
    }

    private List<ContextMenu.Item> viewMenu() {
        final List<ContextMenu.Item> out = new ArrayList<>(viewItems());
        out.add(ContextMenu.Item.separator());
        if (style == PanelStyle.FRAMES_XP) {
            out.add(marked(FilesTexts.FOLDERS_BUTTON, foldersShown, () -> foldersShown = !foldersShown));
        }
        out.add(item(FilesTexts.REFRESH, true, this::refresh));
        return out;
    }

    private List<ContextMenu.Item> favoritesMenu() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final ExplorerHome.Folder folder : personFolders()) {
            out.add(new ContextMenu.Item(folder.name(), true, () -> go(folder.path())));
        }
        return out;
    }

    private List<ContextMenu.Item> toolsMenu() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(item(FilesTexts.MAP_DRIVE, true, () -> go(NET_ROOT)));
        if (!DesktopScreen.terminalName().isEmpty()) {
            out.add(new ContextMenu.Item(GameText.resolve(FilesTexts.OPEN_IN.with(DesktopScreen.terminalName())),
                    !atHome(), this::openInTerminal));
        }
        return out;
    }

    /* Frames XP's and 95's System Properties, where those systems kept the machine's facts. */
    private void openSystemProperties() {
        DesktopScreen.requestOpen("jsc:system_properties");
    }

    /*
     * A click on Frames XP's or 95's own pieces: a menu title drops its menu, and while the tree is put away a link on
     * the task pane runs. False when the click is on none of them.
     */
    private boolean classicClicked(final double mx, final double my, final int button) {
        if (menuStrip == null || button != 0) {
            return false;
        }
        final MenuStrip.Menu menu = menuStrip.at(mx, my);
        if (menu != null) {
            openContext(menu.items().get(), menuStrip.leftOf(menu), menuStrip.bottom());
            return true;
        }
        if (menuStrip.contains(my)) {
            return true;
        }
        if (style == PanelStyle.CDE && iconicClicked(mx, my)) {
            return true;
        }
        if (!foldersShown && style == PanelStyle.FRAMES_XP && mx >= treeList.x() && mx < treeList.right()
                && my >= treeList.y() && my < treeList.bottom()) {
            taskPane.click(mx, my);
            return true;
        }
        return false;
    }

    /*
     * Frames XP's task pane for the place shown: My Computer's System Tasks, or a folder's File and Folder Tasks for
     * what is chosen in it; then Other Places to go to; then Details of what is chosen, a drive with its free space.
     */
    private List<TaskPane.Box> taskBoxes() {
        final List<TaskPane.Box> boxes = new ArrayList<>();
        final List<TaskPane.Link> others = new ArrayList<>();
        final List<String> details = new ArrayList<>();
        if (dir.equals(ExplorerHome.COMPUTER)) {
            boxes.add(new TaskPane.Box(GameText.resolve(FilesTexts.SYSTEM_TASKS), List.of(
                    link(FilesTexts.VIEW_SYSTEM_INFO, this::openSystemProperties),
                    link(FilesTexts.ADD_REMOVE, () -> ActiveDesktop.openSettingsPage(SettingsApp.PAGE_PROGRAMS)),
                    link(FilesTexts.CHANGE_SETTING, () -> DesktopScreen.requestOpen("jsc:settings"))), List.of()));
            others.add(link(FilesTexts.NETWORK_PLACES, () -> go(NET_ROOT)));
            others.add(link(FilesTexts.MY_DOCUMENTS, () -> go(framesTree().documents())));
            others.add(link(FilesTexts.SHARED_DOCUMENTS, () -> go(framesTree().shared())));
            others.add(link(FilesTexts.CONTROL_PANEL, () -> DesktopScreen.requestOpen("jsc:settings")));
            final int volume = volumeIndexOf(homeChosen);
            if (volume >= 0) {
                final DiskFilesPayload.WireVolume v = volumes.get(volume);
                details.add(onDrive(GameText.resolve(v.label()), letterOf(v.key())));
                details.add(GameText.resolve(FilesTexts.kindOf(v)));
                if (v.totalMb() > 0L) {
                    details.add(GameText.resolve(FilesTexts.FREE_SPACE.with(DiskSpec.sizeLabel(v.freeMb()))));
                    details.add(GameText.resolve(FilesTexts.TOTAL_SIZE.with(DiskSpec.sizeLabel(v.totalMb()))));
                }
            } else {
                details.add(computerPlace());
                details.add(GameText.resolve(FilesTexts.SYSTEM_FOLDER));
            }
        } else {
            final Row sel = selectedFileRow();
            final boolean ro = readOnlyVolume() || atHome() || onNetwork();
            final List<TaskPane.Link> tasks = new ArrayList<>();
            if (sel != null && sel.file() != null) {
                final boolean editable = !ro && !sel.file().readOnly() && !sel.file().system();
                if (editable) {
                    tasks.add(link(FilesTexts.RENAME_THIS, () -> startRenameAt(selected)));
                    tasks.add(link(FilesTexts.MOVE_THIS, () -> cut(sel)));
                }
                tasks.add(link(FilesTexts.COPY_THIS, () -> copy(sel)));
                if (!ro && !sel.file().readOnly()) {
                    tasks.add(link(FilesTexts.DELETE_THIS, this::deleteSelected));
                }
                details.add(sel.name());
                details.add(sel.type());
                if (!sel.size().isEmpty()) {
                    details.add(sel.size());
                }
            } else {
                if (!ro) {
                    tasks.add(link(FilesTexts.MAKE_FOLDER, this::newFolder));
                }
                if (sharable()) {
                    tasks.add(link(FilesTexts.SHARE_THIS, () -> share(dir, "read")));
                }
                details.add(placeName());
                details.add(GameText.resolve(FileDialogTexts.FOLDER));
            }
            // A disc that can only be read has nothing to do to it until one of its files is chosen.
            if (!tasks.isEmpty()) {
                boxes.add(new TaskPane.Box(GameText.resolve(FilesTexts.FILE_TASKS), tasks, List.of()));
            }
            if (!dir.isEmpty() && !atHome()) {
                others.add(link(FilesTexts.UP_PLACE, this::goUp));
            }
            others.add(link(FilesTexts.FOLDER_DESKTOP, () -> go(framesTree().desktop())));
            others.add(new TaskPane.Link(computerPlace(), () -> go(ExplorerHome.COMPUTER)));
            others.add(link(FilesTexts.NETWORK_PLACES, () -> go(NET_ROOT)));
        }
        boxes.add(new TaskPane.Box(GameText.resolve(FilesTexts.OTHER_PLACES), others, List.of()));
        boxes.add(new TaskPane.Box(GameText.resolve(FilesTexts.DETAILS), List.of(), details));
        return boxes;
    }

    private static TaskPane.Link link(final TextKey label, final Runnable action) {
        return new TaskPane.Link(GameText.resolve(label), action);
    }

    /*
     * Dolphin's toolbar: back and forward, the view modes where up is elsewhere, the trail of folders, then Split
     * before the search box at the right end.
     */
    private void layoutDolphinToolbar(final int x, final int y, final int width, final Font font,
                                      final FilesLayout.Bar bar) {
        // Nemo keeps up beside back and forward, then the same view modes, and has no Split.
        final boolean dolphin = style == PanelStyle.KDE && seeker == null;
        final boolean nemo = style == PanelStyle.CINNAMON && seeker == null;
        splitButton.setVisible(dolphin);
        if (!dolphin && !nemo) {
            return;
        }
        final int ny = y + FilesLayout.navY(bar);
        upButton.setVisible(nemo);
        viewButton.setVisible(false);
        iconsButton.setVisible(true);
        listButton.setVisible(true);
        final int firstView = nemo ? 3 : 2;
        iconsButton.setBounds(x + FilesLayout.navX(firstView), ny, FilesLayout.NAV_W, FilesLayout.NAV_H);
        iconsButton.setPrimary(iconView && !compactView);
        listButton.setBounds(x + FilesLayout.navX(firstView + 1), ny, FilesLayout.NAV_W, FilesLayout.NAV_H);
        listButton.setPrimary(!iconView);
        // Nemo has a third view, the compact one, after the other two.
        compactButton.setVisible(nemo);
        compactButton.setBounds(x + FilesLayout.navX(firstView + 2), ny, FilesLayout.NAV_W, FilesLayout.NAV_H);
        compactButton.setPrimary(compactView);
        final int views = nemo ? 3 : 2;
        final int searchX = x + width - FilesLayout.SEARCH_W - 2;
        search.setBounds(searchX, ny, FilesLayout.SEARCH_W, FilesLayout.NAV_H);
        int trailEnd = searchX - 2;
        if (dolphin) {
            final int splitW = font.width(splitButton.label()) + 10;
            splitButton.setBounds(searchX - splitW - 2, ny, splitW, FilesLayout.NAV_H);
            splitButton.setPrimary(split != null);
            trailEnd = searchX - splitW - 4;
        }
        final int trailX = x + FilesLayout.navX(firstView + views) + 1;
        final int trailW = Math.max(20, trailEnd - trailX);
        address.setBounds(trailX, ny, trailW, FilesLayout.NAV_H);
        addressEdit.setBounds(trailX, ny, trailW, FilesLayout.NAV_H);
    }

    /*
     * GNOME Files' Connect to Server: goes to the network place the address names, written as an address
     * (jsc://host/share) or as a share's path (\\host\share).
     */
    private void connectTo(final String typed) {
        String address = typed.trim().replace('\\', '/');
        if (address.startsWith("jsc://")) {
            address = address.substring("jsc://".length());
        }
        while (address.startsWith("/")) {
            address = address.substring(1);
        }
        while (address.endsWith("/")) {
            address = address.substring(0, address.length() - 1);
        }
        if (!address.isEmpty()) {
            connectField.set("");
            go(NET_ROOT + address);
        }
    }

    /* Dolphin's Split: a second view beside the first, on the same folder to begin with, or closed again. */
    private void toggleSplit() {
        split = split == null ? new SplitPane(host, atHome() ? "" : dir) : null;
    }

    /** Brings the search box out for a window a search opened, looking for {@code words}, more of them to be typed. */
    void startSearching(final String words) {
        searching = true;
        search.set(words);
        root.focus(search);
    }

    /* Frames XP's Search: the search box comes out on the toolbar, or goes back with its filter cleared. */
    private void toggleSearch() {
        searching = !searching;
        if (!searching) {
            search.reset();
            applyFilterAndSort();
        } else {
            root.focus(search);
        }
    }

    /* Frames XP's and 95's Views: the layouts this explorer draws, the one in use marked. */
    private void openViews() {
        openContext(viewItems(), viewsButton.x(), viewsButton.bottom());
    }

    /* Frames 7's >>: the commands the bar had no room for, as a menu. */
    private void openOverflow() {
        final List<ContextMenu.Item> items = new ArrayList<>();
        for (final Button button : overflowed) {
            items.add(new ContextMenu.Item(button.label(), button.enabled(), button::press));
        }
        openContext(items, overflowButton.x(), overflowButton.bottom());
    }

    /* Frames 7's Share with: the folder shown, given to the network to read, or to read and change. */
    private void openShareWith() {
        final String folder = dir;
        openContext(List.of(
                item(FilesTexts.SHARE_READ, sharable(), () -> share(folder, "read")),
                item(FilesTexts.SHARE_WRITE, sharable(), () -> share(folder, "write")),
                item(FilesTexts.ADVANCED_SHARING, true,
                        () -> ActiveDesktop.openSettingsPage(SettingsApp.PAGE_NETWORK))),
                shareWithButton.x(), shareWithButton.bottom());
    }

    /** Puts the inline rename fields over the rows they edit, hidden while their row is out of view. */
    private void layoutRenameFields(final int width) {
        renameField.setVisible(false);
        if (renaming >= 0 && renaming < rows.size()) {
            if (iconView) {
                final int[] c = iconGrid.cellRect(renaming);
                if (c != null) {
                    // Over the name: at the cell's foot, or right under the picture in the Seeker's cells.
                    if (tiles()) {
                        // Over a tile's name, beside its picture.
                        renameField.setBounds(c[0] + FileIcons.SIZE + 3, c[1], c[2] - FileIcons.SIZE - 3,
                                FilesLayout.ROW_H);
                    } else {
                        final int fieldY = face != null ? c[1] + face.nameTop() : seeker == null ? c[1] + c[3] - 12
                                : c[1] + SEEKER_ICON_DY + FileIcons.SIZE;
                        renameField.setBounds(c[0], fieldY, c[2], FilesLayout.ROW_H);
                    }
                    renameField.setVisible(true);
                }
            } else if (renaming >= fileList.scroll() && renaming < fileList.scroll() + fileList.visibleRows()) {
                final int[] r = fileList.rowRect(renaming);
                final int nameX = r[0] + 3 + FilesLayout.ICON_W + 3;
                renameField.setBounds(nameX - 3, r[1], FilesLayout.nameMaxW(width, typeColW, sizeColW) + 6,
                        FilesLayout.ROW_H);
                renameField.setVisible(true);
            }
        }
        volumeField.setVisible(false);
        if (volRenaming >= 0 && volRenaming < volumes.size()) {
            final int row = treeRowOfVolume(volRenaming);
            if (row >= treeList.scroll() && row < treeList.scroll() + treeList.visibleRows()) {
                final int[] r = treeList.rowRect(row);
                final boolean removable = volumes.get(volRenaming).removable();
                final int fx = r[0] + FilesLayout.ICON_W;
                volumeField.setBounds(fx, r[1], r[0] + r[2] - fx - (removable ? 10 : 1), FilesLayout.ROW_H);
                volumeField.setVisible(true);
            }
        }
    }

    private void renderTreeRow(final GuiGraphics g, final UiContext ctx, final TreeItem item, final int index,
                               final int x, final int y, final int w, final int h, final boolean hovered,
                               final boolean selectedRow) {
        if (seeker != null) {
            renderSidebarRow(g, ctx.font(), item, x, y, w, h);
            return;
        }
        if (face != null) {
            face.place(face.pen(g, ctx.font(), null, ctx.mouseX(), ctx.mouseY()), placeOf(item), x, y, w, h,
                    hovered);
            return;
        }
        if (item.section()) {
            Draw.text(g, ctx.font(), item.label().toUpperCase(Locale.ROOT), x + 3, y + FilesLayout.TEXT_DY,
                    ctx.skin().dim());
            return;
        }
        final boolean cur = item.target().isEmpty() ? (dir.isEmpty() && isVolumeItem(item))
                : isVolumeItem(item) ? isCurrentVolume(item.target()) : dir.equals(item.target());
        ctx.skin().listRow(g, x, y, w, h, hovered, cur);
        if (explorer()) {
            renderExplorerRow(g, ctx, item, x, y, w, cur);
            return;
        }
        if (item.target().equals(TRASH_PLACE)) {
            final DesktopState desktop = DesktopScreen.current();
            final boolean full = desktop != null && desktop.trashFull();
            ProgramIcons.draw(g, x + 2, y, FilesLayout.ICON_W, FilesLayout.ROW_H,
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, full ? "trash_full" : "trash"), iconSet());
        } else {
            FileIcons.draw(g, x + 2, y, item.target().equals(STORAGE_PLACE) ? FileIcons.Kind.DAT
                    : (isVolumeItem(item) ? (item.removable() ? FileIcons.Kind.BIN : FileIcons.Kind.HOME)
                    : FileIcons.Kind.FOLDER), iconSet());
        }
        if (!(isVolumeItem(item) && item.volumeIndex() == volRenaming)) {
            final int maxW = w + 2 - (FilesLayout.ICON_W + 8) - (item.removable() ? 8 : 0);
            Draw.text(g, ctx.font(), Texts.clip(ctx.font(), item.label(), maxW), x + 5 + FilesLayout.ICON_W,
                    y + FilesLayout.TEXT_DY, ctx.skin().listRowText(cur));
        }
        if ((style == PanelStyle.KDE || style == PanelStyle.CINNAMON) && isVolumeItem(item)) {
            // Dolphin's Devices and Nemo's: how full each drive is, in a thin bar under its name.
            final DiskFilesPayload.WireVolume v = volumes.get(item.volumeIndex());
            if (v.totalMb() > 0L) {
                final int bx = x + 5 + FilesLayout.ICON_W;
                final int bw = w - FilesLayout.ICON_W - 8 - (item.removable() ? 8 : 0);
                g.fill(bx, y + h - 3, bx + bw, y + h - 1, skin.edge());
                g.fill(bx, y + h - 3, bx + (int) (bw * (v.totalMb() - v.freeMb()) / v.totalMb()), y + h - 1,
                        skin.accent());
            }
        }
        if (item.removable()) {
            // The eject control at the row's right edge: a tray glyph, in the middle of the row.
            final int ex = x + w - 8;
            final int ey = y + FilesLayout.TEXT_DY + 1;
            final int c = cur ? ctx.skin().listRowText(true) : ctx.skin().dim();
            g.fill(ex + 2, ey, ex + 4, ey + 1, c);
            g.fill(ex + 1, ey + 1, ex + 5, ey + 2, c);
            g.fill(ex, ey + 2, ex + 6, ey + 3, c);
            g.fill(ex, ey + 4, ex + 6, ey + 5, c);
        }
    }

    /*
     * One row of the Frames' navigation pane: a place at the left with its chevron, what sits under it a step in, each
     * with its picture (a person's folder with its mark, a drive as the kind of drive it is) and an eject control on a
     * removable one.
     */
    private void renderExplorerRow(final GuiGraphics g, final UiContext ctx, final TreeItem item, final int x,
                                   final int y, final int w, final boolean cur) {
        // Frames 11 sets every row at the left but the drives under This PC; Frames 10 steps in what a place holds.
        final boolean eleven = homeForm() == ExplorerHome.Form.ELEVEN;
        final boolean place = placeRow(item);
        final boolean left = place || eleven && !isVolumeItem(item);
        final int ix = x + TREE_CHEVRON_W + (left ? 0 : TREE_STEP);
        // An open place's chevron points down; what is in it, which opens too, has its own pointing right before it.
        final int cy = y + FilesLayout.ROW_H / 2;
        if (place && !(eleven && item.target().equals(ExplorerHome.QUICK))) {
            for (int row = 0; row < 3; row++) {
                g.fill(x + 2 + row, cy - 1 + row, x + 7 - row, cy + row, ctx.skin().dim());
            }
        } else if (!place && (isVolumeItem(item) || personFolderHolding(item.target()) != null)) {
            final int cx = ix - 5;
            for (int col = 0; col < 3; col++) {
                g.fill(cx + col, cy - 2 + col, cx + col + 1, cy + 3 - col, ctx.skin().dim());
            }
        }
        final int iy = y + (FilesLayout.ROW_H - FilesLayout.ICON_W) / 2;
        if (isVolumeItem(item)) {
            ExplorerMarks.drawDrive(g, ix, iy, volumes.get(item.volumeIndex()).icon());
        } else if (item.target().equals(NET_ROOT) || item.target().equals(ExplorerHome.COMPUTER)) {
            ExplorerMarks.drawDrive(g, ix, iy, item.target().equals(NET_ROOT)
                    ? DiskFilesPayload.WireVolume.NETWORK_ICON : DiskFilesPayload.WireVolume.SYSTEM);
        } else if (item.target().equals(ExplorerHome.QUICK)) {
            FileIcons.draw(g, ix, iy, FileIcons.Kind.HOME, iconSet());
        } else if (eleven && item.label().equals(GameText.resolve(ExplorerHome.GALLERY))) {
            // Frames 11's Gallery is the pictures shown by themselves, marked as a picture rather than a folder.
            FileIcons.draw(g, ix, iy, FileIcons.Kind.IMAGE, iconSet());
        } else {
            FolderMark.draw(g, ix, iy, markOf(item.target()), new ExplorerHome.IconSet(iconSet()));
        }
        if (!(isVolumeItem(item) && item.volumeIndex() == volRenaming)) {
            final int textX = ix + FilesLayout.ICON_W + 2;
            final int maxW = x + w - textX - (item.removable() ? 9 : 1);
            Draw.text(g, ctx.font(), Texts.clip(ctx.font(), item.label(), maxW), textX, y + FilesLayout.TEXT_DY,
                    ctx.skin().listRowText(cur));
        }
        if (item.removable()) {
            final int ex = x + w - 8;
            final int ey = y + FilesLayout.TEXT_DY + 1;
            final int c = cur ? ctx.skin().listRowText(true) : ctx.skin().dim();
            g.fill(ex + 2, ey, ex + 4, ey + 1, c);
            g.fill(ex + 1, ey + 1, ex + 5, ey + 2, c);
            g.fill(ex, ey + 2, ex + 6, ey + 3, c);
            g.fill(ex, ey + 4, ex + 6, ey + 5, c);
        }
    }

    /* The mark on a folder's picture: one of a person's folders shows what it keeps, the Storage its own page. */
    private FolderMark markOf(final String path) {
        if (path.equals(STORAGE_PLACE)) {
            return FolderMark.STORAGE;
        }
        for (final ExplorerHome.Folder folder : personFolders()) {
            if (folder.path().equals(path)) {
                return folder.mark();
            }
        }
        return FolderMark.PLAIN;
    }

    /**
     * One row of the Seeker's sidebar: a heading in its grey, or a disk or a folder with its picture at half size, lit
     * while it is the one open.
     */
    private void renderSidebarRow(final GuiGraphics g, final Font font, final TreeItem item, final int x, final int y,
                                  final int w, final int h) {
        final QuinceLook.Colours c = seeker.colours();
        final int ty = y + (h - font.lineHeight) / 2 + 1;
        if (item.section()) {
            Draw.text(g, font, item.label(), x + SIDEBAR_HEADING_X, ty, c.heading());
            return;
        }
        final boolean open = dir.equals(item.target());
        if (open) {
            g.fill(x, y, x + w, y + h, c.select());
        }
        if (!item.target().equals(NET_ROOT)) {
            final FileIcons.Kind kind = isVolumeItem(item) ? (item.removable() ? FileIcons.Kind.BIN
                    : FileIcons.Kind.HOME) : FileIcons.Kind.FOLDER;
            g.pose().pushPose();
            g.pose().translate(x + SIDEBAR_ICON_X, y + (h - FileIcons.SIZE / 2) / 2, 0);
            g.pose().scale(0.5F, 0.5F, 1F);
            FileIcons.draw(g, 0, 0, kind, iconSet());
            g.pose().popPose();
        }
        Draw.text(g, font, Texts.clip(font, item.label(), w - SIDEBAR_TEXT_X - (item.removable() ? 12 : 2)),
                x + SIDEBAR_TEXT_X, ty, open ? c.selectInk() : c.ink());
        if (item.removable()) {
            // A device that can be taken out has its eject at the row's right end, as Quince OS X's sidebar had.
            final int ex = x + w - 9;
            final int ey = y + (h - 5) / 2;
            final int ink = open ? c.selectInk() : c.dim();
            g.fill(ex + 2, ey, ex + 4, ey + 1, ink);
            g.fill(ex + 1, ey + 1, ex + 5, ey + 2, ink);
            g.fill(ex, ey + 2, ex + 6, ey + 3, ink);
            g.fill(ex, ey + 4, ex + 6, ey + 5, ink);
        }
    }

    /** Where the machine's Frames edition keeps a person's things: its desktop, documents, music and the rest. */
    private FramesTree framesTree() {
        return framesTreeAt(host);
    }

    /* The Frames tree of the machine at {@code host}: its edition's, or the modern one when it cannot be read. */
    private static FramesTree framesTreeAt(final IHostAddress host) {
        return ClientHosts.at(host) instanceof IOsHost machine
                ? FramesTree.of(machine.installedOs()) : FramesTree.MODERN;
    }

    /** The look the pictures are drawn in: the desktop's own set, or this window's skin's when no desktop is open. */
    private String iconSet() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null ? skin.iconSet() : desktop.icons();
    }

    /** Whether {@code key} is the volume currently being browsed (system disk = any non-media path). */
    private boolean isCurrentVolume(final String key) {
        if (key.isEmpty()) {
            return !dir.startsWith("media:") && !onNetwork();
        }
        if (key.equals(NET_ROOT)) {
            return onNetwork();
        }
        return dir.equals(key) || dir.startsWith(key + "/");
    }

    private void renderFileRow(final GuiGraphics g, final UiContext ctx, final Row r, final int index, final int x,
                               final int y, final int w, final int h, final boolean hovered, final boolean selectedRow) {
        final boolean sel = isSelected(index);
        ctx.skin().listRow(g, x, y, w, h, hovered && index != renaming, sel);
        if (index == dropTarget) {
            Draw.outline(g, x, y, w, h, PALETTE.get().dropTarget());
        }
        // The Seeker's list sets each folder's triangle before it, and what an open folder holds a step in.
        final int indent = triangles() ? TRIANGLE_W * (r.depth() + 1) : 0;
        if (triangles() && r.kind() == Kind.DIR && r.file() != null) {
            drawTriangle(g, x + 1 + TRIANGLE_W * r.depth(), y + (h - 5) / 2, opened.contains(r.file().path()),
                    sel ? ctx.skin().listRowText(true) : ctx.skin().text());
        }
        drawPicture(g, x + 2 + indent, y, r);
        final boolean ro = r.file() != null && r.file().readOnly();
        final int nameColor = sel ? ctx.skin().listRowText(true) : (ro ? ctx.skin().dim() : ctx.skin().text());
        final int subColor = sel ? ctx.skin().listRowText(true) : ctx.skin().dim();
        final int textY = y + FilesLayout.TEXT_DY;
        if (index != renaming) {
            Draw.text(g, ctx.font(), Texts.clip(ctx.font(), r.name(), FilesLayout.nameMaxW(listWidth, typeColW,
                    sizeColW) - indent), x + 3 + FilesLayout.ICON_W + 3 + indent, textY, nameColor);
        }
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), r.type(), typeColW - 4),
                lastX + FilesLayout.typeColX(listWidth, typeColW, sizeColW), textY, subColor);
        Draw.text(g, ctx.font(), r.size(), lastX + listWidth - 4 - ctx.font().width(r.size()), textY, subColor);
    }

    private void renderIconCell(final GuiGraphics g, final UiContext ctx, final int index, final int cx, final int cy,
                                final int w, final int h, final boolean hovered) {
        if (index >= rows.size()) {
            return;
        }
        final Row r = rows.get(index);
        if (compactView) {
            renderCompactCell(g, ctx, index, r, cx, cy, w);
            return;
        }
        if (tiles()) {
            renderTile(g, ctx, index, r, cx, cy, w, h);
            return;
        }
        if (face != null) {
            renderFaceCell(face, g, ctx, index, r, cx, cy, hovered);
            return;
        }
        // The Seeker's icons stand lower in their roomier cells, each name right under its picture.
        final int iconY = cy + (seeker == null ? 2 : SEEKER_ICON_DY);
        // The big grids of the Linux file managers draw the picture at twice its size.
        final int scale = pathBarStyle() ? 2 : 1;
        g.pose().pushPose();
        g.pose().translate(cx + w / 2F - FileIcons.SIZE * scale / 2F, iconY, 0);
        g.pose().scale(scale, scale, 1F);
        drawPicture(g, 0, 0, r);
        g.pose().popPose();
        if (index != renaming) {
            final String label = Texts.clip(ctx.font(), r.name(), w - 4);
            final int labelY = seeker == null ? cy + h - 9 : iconY + FileIcons.SIZE + 2;
            Draw.text(g, ctx.font(), label, cx + (w - ctx.font().width(label)) / 2, labelY,
                    ctx.skin().listRowText(isSelected(index)));
        }
    }

    /* One row of Nemo's compact view: the small picture, the name beside it, lit while chosen. */
    private void renderCompactCell(final GuiGraphics g, final UiContext ctx, final int index, final Row r,
                                   final int cx, final int cy, final int w) {
        final boolean chosen = isSelected(index);
        final String label = Texts.clip(ctx.font(), r.name(), w - FileIcons.SIZE - 6);
        if (chosen) {
            g.fill(cx, cy, cx + FileIcons.SIZE + 4 + ctx.font().width(label), cy + COMPACT_CELL_H - 1,
                    skin.listSelect());
        }
        g.pose().pushPose();
        g.pose().translate(cx + 1, cy + 1, 0);
        g.pose().scale(COMPACT_ICON, COMPACT_ICON, 1F);
        if (r.item() != null) {
            DesktopItems.item(g, r.item(), 0, 0);
        } else {
            FileIcons.draw(g, 0, 0, r.icon(), iconSet());
        }
        g.pose().popPose();
        if (index != renaming) {
            Draw.text(g, ctx.font(), label, cx + (int) (FileIcons.SIZE * COMPACT_ICON) + 4, cy + 2,
                    ctx.skin().listRowText(chosen));
        }
    }

    /* Whether the icon view is Frames XP's Tiles: the picture at the left, the name and the kind beside it. */
    private boolean tiles() {
        return style == PanelStyle.FRAMES_XP && seeker == null;
    }

    /* One of Frames XP's Tiles: the picture, the name, and under it the kind and the size. */
    private void renderTile(final GuiGraphics g, final UiContext ctx, final int index, final Row r, final int cx,
                            final int cy, final int w, final int h) {
        final int iconY = cy + (h - FileIcons.SIZE) / 2;
        drawPicture(g, cx + 2, iconY, r);
        final int textX = cx + FileIcons.SIZE + 5;
        final int room = w - FileIcons.SIZE - 7;
        if (index != renaming) {
            final String name = Texts.clip(ctx.font(), r.name(), room);
            if (isSelected(index)) {
                g.fill(textX - 1, cy + 2, textX + ctx.font().width(name) + 1, cy + 11, skin.listSelect());
            }
            Draw.text(g, ctx.font(), name, textX, cy + 3, ctx.skin().listRowText(isSelected(index)));
        }
        final String kind = r.size().isEmpty() ? r.type() : r.type() + ", " + r.size();
        Texts.small(g, ctx.font(), Texts.clip(ctx.font(), kind, room), textX, cy + 13, ctx.skin().dim());
    }

    /** How many things the window shows, in words: "6 items". */
    private Text itemsText() {
        final int items = counted();
        return (items == 1 ? FileDialogTexts.ONE_ITEM : FileDialogTexts.ITEMS).with(items);
    }

    private String statusLeftText() {
        // CDE's message line: how many items, and how many dot files it keeps out of sight.
        if (style == PanelStyle.CDE && seeker == null) {
            return GameText.resolve(FilesTexts.CDE_ITEMS.with(counted(), hidden));
        }
        // Frames 10 and 11 say how many items there are, then how many of them are chosen, as their status bars do.
        if (seeker == null && (homeForm() == ExplorerHome.Form.TEN || homeForm() == ExplorerHome.Form.ELEVEN)) {
            final int items = atHome() ? homeHits.size() : counted();
            final int chosen = atHome() ? (homeChosen.isEmpty() ? 0 : 1)
                    : bandRows.size() > 1 ? bandRows.size() : (selected >= 0 ? 1 : 0);
            final Text count = (items == 1 ? FileDialogTexts.ONE_ITEM : FileDialogTexts.ITEMS).with(items);
            return GameText.resolve(chosen == 0 ? count : (chosen == 1 ? FilesTexts.ONE_SELECTED
                    : FilesTexts.MANY_SELECTED).with(count, chosen));
        }
        // Frames 95 counts objects: how many are chosen while some are, how many there are while none is.
        if (style == PanelStyle.FRAMES_95 && seeker == null) {
            final int chosen = atHome() ? (homeChosen.isEmpty() ? 0 : 1)
                    : bandRows.size() > 1 ? bandRows.size() : (selected >= 0 ? 1 : 0);
            return GameText.resolve(chosen > 0 ? FilesTexts.OBJECTS_SELECTED.with(chosen)
                    : FilesTexts.OBJECTS.with(atHome() ? homeHits.size() : counted()));
        }
        if (atHome()) {
            // This PC counts its folders, drives and network places; Quick access its folders and recent files.
            final int items = homeHits.size();
            final Text count = (items == 1 ? FileDialogTexts.ONE_ITEM : FileDialogTexts.ITEMS).with(items);
            return GameText.resolve(homeChosen.isEmpty() ? count : FilesTexts.WITH_SELECTED.with(count, 1));
        }
        final int selectedCount = bandRows.size() > 1 ? bandRows.size() : (selected >= 0 ? 1 : 0);
        Text left = itemsText();
        if (selectedCount > 0) {
            left = FilesTexts.WITH_SELECTED.with(left, selectedCount);
            if (selectedCount == 1 && selected >= 0 && selected < rows.size()) {
                left = FilesTexts.WITH_NAME.with(left, rows.get(selected).name());
            }
        }
        return GameText.resolve(left);
    }

    /* Whether the views are switched from the status bar's right end, as Frames 10's and 11's File Explorer does. */
    private boolean viewKeysOnBar() {
        return explorer() && (homeForm() == ExplorerHome.Form.TEN || homeForm() == ExplorerHome.Form.ELEVEN);
    }

    private String statusRightText() {
        // Dolphin's status bar ends in its free-space bar instead.
        if (style == PanelStyle.KDE && seeker == null) {
            return "";
        }
        // Nemo's says the free space of the disk the folder is on.
        if (style == PanelStyle.CINNAMON && !onNetwork() && !onMedia() && diskMb > 0L) {
            return GameText.resolve(FilesTexts.ITEMS_FREE.with(DiskSpec.sizeLabel(freeMb)));
        }
        // CDE's says how much of the disk under the folder is available.
        if (style == PanelStyle.CDE && seeker == null && !onNetwork() && !onMedia() && diskMb > 0L) {
            return GameText.resolve(FilesTexts.CDE_AVAILABLE.with(typedPath(), DiskSpec.sizeLabel(freeMb),
                    DiskSpec.sizeLabel(diskMb)));
        }
        if (atHome()) {
            // Frames 95's My Computer says a chosen drive's free space and capacity on its status bar.
            final int volume = volumeIndexOf(homeChosen);
            if (homeForm() == ExplorerHome.Form.NINETY_FIVE && volume >= 0 && volumes.get(volume).totalMb() > 0L) {
                final DiskFilesPayload.WireVolume v = volumes.get(volume);
                return GameText.resolve(FilesTexts.FREE_AND_CAPACITY.with(DiskSpec.sizeLabel(v.freeMb()),
                        DiskSpec.sizeLabel(v.totalMb())));
            }
            return "";
        }
        if (readOnlyVolume()) {
            return GameText.resolve(FilesTexts.READ_ONLY_MEDIUM);
        }
        long used = 0L;
        for (final Row r : rows) {
            if (r.kind() == Kind.FILE && r.file() != null) {
                used += r.file().weight();
            }
        }
        // Frames 95 says what the folder's files take and what is free on the disk under it.
        if (style == PanelStyle.FRAMES_95 && seeker == null && diskMb > 0L && !onNetwork()) {
            return GameText.resolve(FilesTexts.DISK_FREE.with(GameText.resolve(FileDialogTexts.SIZE.with(used)),
                    DiskSpec.sizeLabel(freeMb)));
        }
        // The folders shown are not weighed, so a place of folders alone has no figure of its own to give.
        return used == 0L ? "" : GameText.resolve(FilesTexts.USED.with(used));
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mouseX, final int mouseY) {
        if (properties.isOpen()) {
            properties.renderIn(g, new UiContext(skin, font, mouseX, mouseY, 0f), x, y, width, height);
        }
        format.render(g, font, x, y, width, height, mouseX, mouseY);
        emptyDrive.render(g, font, skin, x, y, width, height, mouseX, mouseY);
    }

    private void layoutProperties(final Popup p) {
        int ly = p.contentTop();
        for (int i = 0; i < PROPERTY_ROWS; i++) {
            propertyKeys[i].setBounds(p.x() + 4, ly, 38, 8);
            propertyValues[i].setBounds(p.x() + 44, ly, p.width() - 48, 8);
            ly += 10;
        }
        propertiesClose.setBounds(p.right() - 40, p.bottom() - 15, 36, 11);
    }

    private String propertyText(final int line, final int column) {
        return line < propertyLines.size() ? propertyLines.get(line)[column] : "";
    }

    private void openProperties(final Row r) {
        final List<String[]> out = new ArrayList<>();
        out.add(new String[] {GameText.resolve(FileDialogTexts.NAME_COLUMN), r.name()});
        out.add(new String[] {GameText.resolve(FileDialogTexts.TYPE_COLUMN), r.type()});
        if (r.file() != null) {
            out.add(new String[] {GameText.resolve(FileDialogTexts.SIZE_COLUMN), GameText.resolve(
                    r.file().projectsItem() ? FileDialogTexts.ITEMS.with(r.file().count())
                            : FileDialogTexts.SIZE.with(r.file().weight()))});
            out.add(new String[] {GameText.resolve(FilesTexts.WHERE), displayPath(parentOf(r.file().path()))});
            out.add(new String[] {GameText.resolve(FilesTexts.ACCESS),
                    GameText.resolve(r.file().readOnly() ? FilesTexts.READ_ONLY : FilesTexts.READ_WRITE)});
        }
        propertyLines = out;
        properties.open();
        properties.placeIn(lastX, lastY, contentW, contentH);
    }

    // input

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        // An open context menu takes the click first, wherever it lands; then the Format and properties dialogs.
        if (context.isOpen()) {
            context.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (format.click(mouseX, mouseY)) {
            return;
        }
        if (emptyDrive.isOpen()) {
            if (emptyDrive.click(mouseX, mouseY) == EmptyDriveDialog.Answer.AGAIN) {
                emptyDriveAgain();
            }
            return;
        }
        if (properties.isOpen()) {
            properties.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (face != null && button == 0 && !overField(mouseX, mouseY) && face.press(mouseX, mouseY)) {
            return;
        }
        final int[] up = enclosing;
        if (button == 0 && up != null && mouseX >= up[0] && mouseX < up[0] + up[2] && mouseY >= up[1]
                && mouseY < up[1] + up[3]) {
            goUp();
            return;
        }
        // The status bar's view keys: the left one the details list, the right one the large icons.
        final int[] keys = viewToggles;
        if (button == 0 && keys != null && mouseX >= keys[0] && mouseX < keys[0] + keys[2] && mouseY >= keys[1]
                && mouseY < keys[1] + keys[3]) {
            showIcons(mouseX >= keys[0] + VIEW_KEY_W);
            return;
        }
        if (style == PanelStyle.FRAMES_11 && face == null && seeker == null && button == 0
                && commandClicked(mouseX, mouseY)) {
            return;
        }
        if (menuStrip != null && classicClicked(mouseX, mouseY, button)) {
            return;
        }
        if (button == 0 && seekerBarClicked(mouseX, mouseY)) {
            return;
        }
        if (columnView && button == 0) {
            for (final SplitPane pane : columnPanes) {
                if (pane.contains(mouseX, mouseY)) {
                    pane.click(mouseX, mouseY);
                    return;
                }
            }
        }
        if (split != null && split.contains(mouseX, mouseY)) {
            if (button == 0) {
                split.click(mouseX, mouseY);
            }
            return;
        }
        /*
         * The ribbon: a click on a tab drops it down or folds it; a click on the dropped-down body is its commands'
         * alone; a click anywhere else folds it and goes on to whatever it landed on, as the folded ribbon behaved.
         */
        if (bar() == FilesLayout.Bar.RIBBON) {
            if (mouseY >= lastY && mouseY < lastY + FilesLayout.RIBBON_TABS_H) {
                for (final RibbonTabSpan span : ribbonTabs) {
                    if (mouseX >= span.left() && mouseX < span.right() && button == 0) {
                        toggleRibbonTab(span.label());
                        return;
                    }
                }
                closeRibbon();
                return;
            }
            if (ribbonTab != null) {
                final int top = lastY + FilesLayout.ribbonBodyY();
                if (mouseY >= top && mouseY < top + FilesLayout.RIBBON_BODY_H) {
                    ribbonBody.mouseClicked(mouseX, mouseY, button);
                    return;
                }
                closeRibbon();
            }
        }
        clickX = mouseX;
        clickY = mouseY;
        /*
         * A click on the address bar past its last crumb turns the trail into text. It is answered
         * here rather than by the trail itself, because the panel would then move the keyboard to
         * whatever was clicked and take it straight back off the field.
         */
        if (!editingAddress() && address.visible() && address.contains(mouseX, mouseY)
                && address.crumbAt(mouseX) == null && button == 0) {
            startAddressEdit();
            return;
        }
        // A classic toolbar's address is a field always shown; the first click into it selects the whole path, as XP's.
        if (bar() == FilesLayout.Bar.MENU && button == 0 && addressEdit.visible() && !addressEdit.isFocused()
                && addressEdit.contains(mouseX, mouseY)) {
            root.focus(addressEdit);
            addressEdit.selectAll();
            return;
        }
        if (atHome() && homeClicked(mouseX, mouseY, button)) {
            return;
        }
        if (!root.mouseClicked(mouseX, mouseY, button) && iconView && inListWell(mouseX, mouseY)) {
            // The icon view reports no click past its last tile; the rest of the well is the list's empty space.
            rowClicked(-1, button, mouseX, mouseY);
        }
    }

    /* Whether the point is on the path being typed, which stands over a face's own bar. */
    private boolean overField(final double mx, final double my) {
        return addressEdit.visible() && addressEdit.contains(mx, my);
    }

    /*
     * A click on This PC or Quick access: a folder, a drive or a file is chosen, and opened by a second click soon
     * after, the way a double-click opens one; a right click on a drive offers to rename it. False when the click is
     * not on the drawn place at all, so the rest of the window has it.
     */
    private boolean homeClicked(final double mx, final double my, final int button) {
        if (mx < homeWell[0] || mx >= homeWell[0] + homeWell[2] || my < homeWell[1]
                || my >= homeWell[1] + homeWell[3] || homeBar.visible() && homeBar.contains(mx, my)) {
            return false;
        }
        for (final ExplorerHome.Hit hit : homeHits) {
            if (!hit.contains(mx, my)) {
                continue;
            }
            if (hit.target().startsWith(ExplorerHome.EJECT)) {
                eject(hit.target().substring(ExplorerHome.EJECT.length()));
                return true;
            }
            final long now = System.currentTimeMillis();
            final boolean again = hit.target().equals(homeChosen) && now - homeClickAt < DOUBLE_CLICK_MS;
            homeChosen = hit.target();
            homeClickAt = now;
            if (button == 1) {
                final int volume = volumeIndexOf(hit.target());
                if (volume >= 0) {
                    openContext(volumeItems(volume), mx, my);
                }
            } else if (again) {
                if (hit.file()) {
                    ExplorerHome.opened(host, hit.target());
                    DesktopScreen.requestOpenFile(hit.target());
                } else if (hit.target().equals(ExplorerHome.CONTROL_PANEL_KEY)) {
                    DesktopScreen.requestOpen("jsc:settings");
                } else {
                    go(hit.target());
                }
            }
            return true;
        }
        homeChosen = "";
        return true;
    }

    /*
     * A drive's own menu, as Explorer gives it: open it here or in a window of its own, put a disc out of its drive,
     * rename a volume that can be written to (never a pressed disc), and its properties.
     */
    private List<ContextMenu.Item> volumeItems(final int volume) {
        final DiskFilesPayload.WireVolume v = volumes.get(volume);
        final boolean pressed = v.removable() && v.freeMb() <= 0L;
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(item(FilesTexts.OPEN, true, () -> go(v.key())));
        out.add(item(FilesTexts.OPEN_NEW_WINDOW, true, () -> DesktopScreen.requestOpenFiles(v.key())));
        out.add(ContextMenu.Item.separator());
        if (v.removable()) {
            out.add(item(FilesTexts.EJECT, true, () -> eject(v.key())));
        }
        // A fixed drive formats in the Frames' own dialog; a disc in a drive is put out, never formatted here.
        if (!v.removable() && !v.letter().isEmpty()) {
            out.add(item(FilesTexts.FORMAT, true, () -> format.open(v.letter(), GameText.resolve(v.label()),
                    style == PanelStyle.FRAMES_XP || style == PanelStyle.FRAMES_95)));
        }
        out.add(item(FilesTexts.RENAME, !pressed, () -> startVolumeRename(volume)));
        out.add(ContextMenu.Item.separator());
        out.add(item(FilesTexts.PROPERTIES, true, () -> openVolumeProperties(v)));
        return out;
    }

    /* A drive's properties: its name, what kind of drive it is, and what of it is used and free. */
    private void openVolumeProperties(final DiskFilesPayload.WireVolume v) {
        final long total = Math.max(0L, v.totalMb());
        final long free = Math.min(total, Math.max(0L, v.freeMb()));
        final List<String[]> out = new ArrayList<>();
        final String name = GameText.resolve(v.label()) + (v.letter().isEmpty() ? "" : " (" + v.letter() + ":)");
        out.add(new String[] {GameText.resolve(FileDialogTexts.NAME_COLUMN), name});
        out.add(new String[] {GameText.resolve(FileDialogTexts.TYPE_COLUMN),
                GameText.resolve(FilesTexts.kindOf(v))});
        out.add(new String[] {GameText.resolve(FilesTexts.USED_SPACE), DiskSpec.sizeLabel(total - free)});
        out.add(new String[] {GameText.resolve(FilesTexts.FREE_SPACE_LABEL), DiskSpec.sizeLabel(free)});
        out.add(new String[] {GameText.resolve(FilesTexts.CAPACITY), DiskSpec.sizeLabel(total)});
        propertyLines = out;
        properties.open();
        properties.placeIn(lastX, lastY, contentW, contentH);
    }

    /* The index among the listed volumes of the one with that key, or -1. */
    private int volumeIndexOf(final String key) {
        for (int i = 0; i < volumes.size(); i++) {
            if (volumes.get(i).key().equals(key)) {
                return i;
            }
        }
        return -1;
    }

    /** Whether the point is in the list's well: the area the rows or the tiles are shown in. */
    private boolean inListWell(final double mx, final double my) {
        return mx >= fileList.x() && my >= fileList.y() && my < fileList.bottom();
    }

    private void treeClicked(final int index, final int button, final double mx, final double my) {
        final List<TreeItem> items = tree();
        if (index < 0 || index >= items.size() || items.get(index).section()) {
            return;
        }
        final TreeItem item = items.get(index);
        if (item.target().equals(TRASH_PLACE)) {
            final DesktopState desktop = DesktopScreen.current();
            if (button == 0 && desktop != null) {
                desktop.openTrash();
            }
            return;
        }
        if (button == 1) {
            if (isVolumeItem(item) && item.volumeIndex() >= 0 && item.volumeIndex() < volumes.size()) {
                openContext(volumeItems(item.volumeIndex()), mx, my);
            }
            return;
        }
        if (item.removable() && mx >= treeList.right() - 11) {
            eject(item.target());
        } else {
            go(item.target());
        }
    }

    /** A click on row {@code index} of the list or the icon view, or on their empty space (-1). */
    private void rowClicked(final int index, final int button, final double mx, final double my) {
        final boolean onRow = index >= 0 && index < rows.size();
        if (button == 1) {
            /*
             * Right-click: select the row under the cursor and open the context menu there. A sweep
             * survives only when the menu is opened on one of the rows it selected.
             */
            if (!onRow || !bandRows.contains(index)) {
                bandRows.clear();
            }
            selected = onRow ? index : -1;
            ctxRow = onRow ? index : -1;
            openContext(buildContext(onRow ? rows.get(index) : null), mx, my);
            return;
        }
        if (!onRow) {
            selected = -1;
            bandRows.clear();
            /*
             * Pressing empty space in the list starts a sweep, in the coordinates the row hit test uses,
             * so the band lines up with what it selects.
             */
            if (!iconView) {
                bandActive = true;
                bandStartX = mx;
                bandStartY = my;
                bandX = mx;
                bandY = my;
            }
            return;
        }
        // A click on a folder's triangle in the Seeker's list opens it in place, or shuts it.
        final Row clicked = rows.get(index);
        if (button == 0 && triangles() && clicked.kind() == Kind.DIR
                && mx < fileList.x() + 2 + TRIANGLE_W * (clicked.depth() + 1)
                && mx >= fileList.x() + 1 + TRIANGLE_W * clicked.depth()) {
            toggleOpened(clicked);
            return;
        }
        if (button == 0 && Screen.hasShiftDown() && selected >= 0 && selected < rows.size()) {
            // Shift+click takes the run from the row clicked last to this one, as every file manager does.
            bandRows.clear();
            for (int i = Math.min(selected, index); i <= Math.max(selected, index); i++) {
                if (rows.get(i).kind() == Kind.FILE || rows.get(i).kind() == Kind.DIR) {
                    bandRows.add(i);
                }
            }
            return;
        }
        if (button == 0 && Screen.hasControlDown()) {
            // Ctrl+click puts the row into the selection, or takes it out.
            if (bandRows.isEmpty() && selected >= 0) {
                bandRows.add(selected);
            }
            if (bandRows.remove(index)) {
                selected = bandRows.isEmpty() ? -1 : bandRows.iterator().next();
            } else {
                bandRows.add(index);
                selected = index;
            }
            return;
        }
        bandRows.clear(); // a plain click on a row replaces whatever a sweep had selected
        final long now = System.currentTimeMillis();
        final boolean doubleClick = index == lastClickRow && (now - lastClickAt) < DOUBLE_CLICK_MS;
        lastClickRow = index;
        lastClickAt = now;
        selected = index;
        // Arm a potential drag of a real file or folder; the drag starts once the mouse moves.
        final Row r = rows.get(index);
        dragRow = (r.kind() == Kind.FILE || r.kind() == Kind.DIR) ? index : -1;
        dragging = false;
        if (doubleClick) {
            open(r);
        }
    }

    private void openContext(final List<ContextMenu.Item> items, final double mx, final double my) {
        context.open(items, (int) mx, (int) my, lastX, lastY, contentW, contentH);
    }

    /** Brings the desktop's terminal up with its prompt in this folder. */
    private void openInTerminal() {
        ActiveDesktop.requestTypeAtTerminal(List.of("cd \"" + promptFolder() + "\""));
    }

    /** The folder's path the way a prompt takes it: as the address bar writes it, without the trailing separator. */
    private String promptFolder() {
        final String typed = typedPath();
        final boolean root = typed.length() <= 3;
        return !root && (typed.endsWith("\\") || typed.endsWith("/")) ? typed.substring(0, typed.length() - 1) : typed;
    }

    /** Opens the folder's own menu, as the right button on an empty part of it does; for a test. */
    public void openBackgroundMenu() {
        openContext(buildContext(null), lastX + 60, lastY + 60);
    }

    /** Whether the right-button menu is up. */
    public boolean contextOpen() {
        return context.isOpen();
    }

    /** The labels of the right-button menu, so a test can read what it offers. */
    public List<String> contextLabels() {
        final List<String> out = new ArrayList<>();
        for (final ContextMenu.Item entry : context.items()) {
            out.add(entry.words());
        }
        return out;
    }

    /** The middle of what goes by {@code id} on the bars of a later desktop's, or null while it is not drawn. */
    @Nullable
    public int[] barPoint(final String id) {
        return face == null ? null : face.point(id);
    }

    /** Whether what is in the pictures listed has come, on a system that shows it. */
    public boolean picturesShown() {
        return rows.stream().filter(row -> row.file() != null && PICTURES.contains(row.file().ext()))
                .allMatch(row -> pictureIn(row) != null);
    }

    /** The middle of the listed row so named, or null when nothing listed has that name or it is scrolled away. */
    @Nullable
    public int[] rowPoint(final String name) {
        // In icons or tiles the entry is a cell of the grid, where a click on it lands.
        if (iconView) {
            for (int i = 0; i < rows.size(); i++) {
                if (rows.get(i).name().equals(name)) {
                    return iconGrid.cellRect(i) == null ? null : iconGrid.cellCenter(i);
                }
            }
            return null;
        }
        for (int i = fileList.scroll(); i < rows.size() && i < fileList.scroll() + fileList.visibleRows(); i++) {
            if (rows.get(i).name().equals(name)) {
                final int[] r = fileList.rowRect(i);
                return new int[] {r[0] + 20, r[1] + r[3] / 2};
            }
        }
        return null;
    }

    /** The middle of the menu's entry with that label, or null. */
    public int[] contextPoint(final String label) {
        final int index = contextLabels().indexOf(label);
        return index < 0 ? null : context.itemCenter(index);
    }

    /** The middle of the entry with that label in the menu open beside the right-button one, or null. */
    @Nullable
    public int[] submenuPoint(final String label) {
        final ContextMenu beside = context.openSubmenu();
        if (beside == null) {
            return null;
        }
        final List<ContextMenu.Item> entries = beside.items();
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).words().equals(label)) {
                return beside.itemCenter(i);
            }
        }
        return null;
    }

    /** What the New entry offers: a folder first, then a file of every kind the machine can create. */
    private List<ContextMenu.Item> newItems(final boolean readOnly) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(item(FilesTexts.NEW_FOLDER, !readOnly, this::newFolder));
        out.add(ContextMenu.Item.separator());
        for (final FileType type : FileOpeners.creatable()) {
            out.add(new ContextMenu.Item(GameText.resolve(FilesTexts.NEW_OF_TYPE.with(typeLabel(type),
                    type.extension())), !readOnly, () -> newFile(type)));
        }
        return out;
    }

    /* An entry of the right-button menu, in the player's language. */
    private static ContextMenu.Item item(final TextKey label, final boolean enabled, final Runnable action) {
        return MenuPictures.put(new ContextMenu.Item(GameText.resolve(label), enabled, action), label);
    }

    /* A path without the slash a folder's ends with, but for the root's own. */
    private static String withoutEnd(final String path) {
        return path.length() > 3 && (path.endsWith("\\") || path.endsWith("/"))
                ? path.substring(0, path.length() - 1) : path;
    }

    /* The address bar as text */

    private final TextField addressEdit;
    /** The name of a row whose properties are to open once the listing has it, or null. */
    @Nullable
    private String pendingProperties;

    /** Turns the trail into a path that can be typed over. */
    private void startAddressEdit() {
        addressEdit.set(typedPath());
        addressEdit.setVisible(true);
        address.setVisible(false);
        root.focus(addressEdit);
        // The whole path is selected on the way in, so Ctrl+C copies it and typing replaces it.
        addressEdit.selectAll();
    }

    private void stopAddressEdit() {
        addressEdit.setVisible(false);
        address.setVisible(true);
    }

    /** The folder the explorer is on, the way a person types it: {@code C:\progs\}, {@code D:\support\}, or {@code /progs/} on Linux. */
    private String typedPath() {
        // A place the explorer draws itself, which is no path on a disk, is written by its name.
        if (atHome() || dir.equals(STORAGE_PLACE)) {
            return placeName();
        }
        if (onNetwork()) {
            final String body = dir.substring(NET_ROOT.length());
            return linux() ? "/net/" + body + (body.isEmpty() ? "" : "/")
                    : "\\\\" + body.replace('/', '\\') + (body.isEmpty() ? "" : "\\");
        }
        if (linux()) {
            return "/" + (onMedia() ? mediaRest() : dir) + (dir.isEmpty() ? "" : "/");
        }
        if (onMedia()) {
            final String rootKey = mediaRoot();
            final String letter = letterOf(rootKey);
            final String rest = mediaRest();
            return (letter.isEmpty() ? "D:" : letter) + "\\" + rest.replace('/', '\\') + (rest.isEmpty() ? "" : "\\");
        }
        return "C:\\" + dir.replace('/', '\\') + (dir.isEmpty() ? "" : "\\");
    }

    /** The part of a media path after the reader's key. */
    private String mediaRest() {
        final int slash = dir.indexOf('/');
        return slash >= 0 ? dir.substring(slash + 1) : "";
    }

    /** Goes where the typed path says, reading a drive letter as the volume it names. */
    private void goTyped(final String typed) {
        stopAddressEdit();
        // The explorer's own places go by their names, as the address bar writes them.
        for (final String place : List.of(ExplorerHome.COMPUTER, ExplorerHome.QUICK, ExplorerHome.LIBRARIES_KEY)) {
            if (explorer() && typed.trim().equalsIgnoreCase(placeNameOf(place))) {
                go(place);
                return;
            }
        }
        String path = typed.trim().replace('\\', '/');
        String rootKey = "";
        if (path.length() >= 2 && path.charAt(1) == ':') {
            final String letter = path.substring(0, 2).toUpperCase(Locale.ROOT);
            path = path.substring(2);
            if (!letter.equals("C:")) {
                boolean found = false;
                for (final DiskFilesPayload.WireVolume v : volumes) {
                    if (letterOf(v.key()).equalsIgnoreCase(letter)) {
                        rootKey = v.key();
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    return;
                }
            }
        }
        while (path.startsWith("/")) {
            path = path.substring(1);
        }
        while (path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        final String target = rootKey.isEmpty() ? path : (path.isEmpty() ? rootKey : rootKey + "/" + path);
        go(target);
    }

    /** Shows the folder as the details list, under its column headings, as View > Details does. */
    public void showDetails() {
        showIcons(false);
    }

    /** How wide the Type column is, which a test reads back after dragging its edge. */
    public int typeColumnWidth() {
        return typeColW;
    }

    /** A desktop-local point on the left edge of column {@code index} of the headings, where a drag takes hold. */
    public int[] columnEdgePoint(final int index) {
        return new int[] {columns.columnX(index) - 1, columns.y() + columns.height() / 2};
    }

    /** Whether the address bar is being typed into. */
    public boolean editingAddress() {
        // A classic toolbar's address is a field always shown: it is being typed in while it has the keyboard.
        return bar() == FilesLayout.Bar.MENU ? addressEdit.isFocused() : addressEdit.visible();
    }

    /** Escape closes the menu, the Properties window or the address being typed before it means anything to the desktop. */
    @Override
    public boolean wantsEscape() {
        return context.isOpen() || properties.isOpen() || format.isOpen() || emptyDrive.isOpen() || editingAddress()
                || ribbonTab != null;
    }

    /**
     * A point on the address bar past its last crumb, where a click turns the trail into text; on a classic toolbar,
     * whose address is a field always shown, the middle of the field.
     */
    public int[] addressEditPoint() {
        if (bar() == FilesLayout.Bar.MENU) {
            return new int[] {addressEdit.x() + addressEdit.width() / 2, addressEdit.y() + addressEdit.height() / 2};
        }
        return new int[] {address.right() - 4, address.y() + address.height() / 2};
    }

    /** Opens the Properties window for the row called {@code name} as soon as the listing holds it. */
    public void showPropertiesFor(final String name) {
        pendingProperties = name;
    }

    private void openPendingProperties() {
        if (pendingProperties == null) {
            return;
        }
        for (final Row row : rows) {
            if (row.name().equals(pendingProperties) && (row.kind() == Kind.FILE || row.kind() == Kind.DIR)) {
                pendingProperties = null;
                openProperties(row);
                return;
            }
        }
    }

    /**
     * The folder the desktop's icons live in on the machine at {@code host}.
     *
     * <p>Asked of the system that machine runs and not of the desktop it wears, because the same desktop sits
     * on systems that keep their people in different places: CDE's is under /home on FreeBSD and under /usr on
     * UNIX. A machine that cannot be reached answers with the common Unix home, or with Frames' own folder on
     * a Frames desktop.
     */
    static String desktopDirAt(final IHostAddress host, final boolean frames) {
        if (frames) {
            return framesTreeAt(host).desktop();
        }
        if (ClientHosts.at(host) instanceof IOsHost machine) {
            final OsDef system = machine.installedOs();
            if (system != null) {
                return SystemLayout.desktopDirFor(system, OsRegistry.kernelOf(system));
            }
        }
        return SystemLayout.POSIX_DESKTOP_DIR;
    }

    /* Chooses every file and folder listed, as Ctrl+A and Edit's Select All do. */
    private void selectAll() {
        bandRows.clear();
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).kind() == Kind.FILE || rows.get(i).kind() == Kind.DIR) {
                bandRows.add(i);
            }
        }
        // One of them is the row a copy or a cut is taken from: they take the whole selection with it.
        selected = bandRows.isEmpty() ? selected : bandRows.iterator().next();
    }

    /** The context menu for {@code target} (a row, or {@code null} for empty space), greyed where the volume forbids. */
    private List<ContextMenu.Item> buildContext(@Nullable final Row target) {
        // The Network place lists computers, and a computer its shares: nothing is made in either, only in a share.
        final boolean ro = readOnlyVolume() || onNetwork() && netDepth(dir) < 1;
        final List<ContextMenu.Item> items = new ArrayList<>();
        if (twelve() && !onNetwork() && !atHome() && asksAutopilot() && (target == null || target.file() != null)) {
            // Frames 12's first of all: Autopilot, asked what it is.
            items.add(item(target != null && target.kind() == Kind.FILE ? FilesTexts.ASK_ABOUT_FILE
                    : FilesTexts.ASK_ABOUT_FOLDER, true, () -> askAbout(target == null ? dir : target.file().path(),
                    target == null ? placeName() : target.name())).with(AutopilotMenu.ASK));
            items.add(ContextMenu.Item.separator());
        }
        if (target != null && target.file() != null) {
            final boolean dat = target.file().projectsItem();
            final boolean setup = isSetup(target);
            final boolean program = target.kind() == Kind.FILE && isProgram(target.file());
            // What opening does comes first, as it does everywhere; the player's own items stand under it.
            items.add(item(setup || program ? FilesTexts.RUN : FilesTexts.OPEN, true, () -> open(target)));
            addMediaItems(items, target);
            if (target.kind() == Kind.FILE && !dat && !setup) {
                /*
                 * One entry per program on this machine that can open the kind, so a player picks the one they
                 * want rather than getting whichever the desktop would have chosen, and a last one asks which
                 * program should open files like it for good.
                 */
                final String path = target.file().path();
                final List<String> installed = ActiveDesktop.installedProgramIds();
                final List<ContextMenu.Item> openWith = new ArrayList<>();
                for (final String programId : FileOpeners.named(path, installed)) {
                    openWith.add(MenuPictures.put(new ContextMenu.Item(ActiveDesktop.openerName(programId), true,
                            () -> ActiveDesktop.requestOpenFileWith(programId, path)),
                            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, programId)));
                }
                if (!FileOpeners.choices(path, installed).isEmpty()) {
                    if (!openWith.isEmpty()) {
                        openWith.add(ContextMenu.Item.separator());
                    }
                    openWith.add(item(FilesTexts.CHOOSE_ANOTHER, true,
                            () -> ActiveDesktop.requestChooseOpener(path)));
                }
                if (!openWith.isEmpty()) {
                    items.add(MenuPictures.put(ContextMenu.Item.submenu(GameText.resolve(FilesTexts.OPEN_WITH),
                            openWith), FilesTexts.OPEN_WITH));
                }
            }
            addArchiveItems(items, target, ro);
            final boolean locked = target.file().readOnly();
            // A system's own file is generated, not stored: it can be deleted, not moved, copied or renamed.
            final boolean fixed = locked || target.file().system();
            items.add(ContextMenu.Item.separator());
            items.add(item(FilesTexts.CUT, !ro && !fixed, () -> cut(target)));
            items.add(item(FilesTexts.COPY, !fixed, () -> copy(target)));
            items.add(item(FilesTexts.PASTE, !clipboard.isEmpty() && !ro, this::paste));
            if (homeForm() == ExplorerHome.Form.ELEVEN && explorer()) {
                items.add(item(FilesTexts.COPY_AS_PATH, true, () -> Minecraft.getInstance().keyboardHandler
                        .setClipboard("\"" + withoutEnd(displayPath(target.file().path())) + "\"")));
            }
            items.add(ContextMenu.Item.separator());
            // GNOME Files stars a file or a folder, which Starred in its sidebar then lists.
            if (style == PanelStyle.GNOME) {
                final String path = target.file().path();
                final boolean starred = ExplorerHome.isStarred(host, path);
                items.add(item(starred ? FilesTexts.UNSTAR : FilesTexts.STAR, true,
                        () -> ExplorerHome.star(host, path, !starred, target.kind() == Kind.DIR)));
            }
            items.add(item(FilesTexts.RENAME, !ro && !fixed, () -> startRenameAt(rows.indexOf(target))));
            items.add(item(FilesTexts.DELETE, !ro && !locked, this::deleteContextRow));
            items.add(ContextMenu.Item.separator());
            items.add(item(FilesTexts.PROPERTIES, true, () -> openProperties(target)));
        } else if (target != null) {
            items.add(item(FilesTexts.OPEN, true, () -> open(target)));
            items.add(ContextMenu.Item.separator());
        } else {
            items.add(item(FilesTexts.PASTE, !clipboard.isEmpty() && !ro, this::paste));
            items.add(MenuPictures.put(ContextMenu.Item.submenu(GameText.resolve(FilesTexts.NEW), newItems(ro)),
                    FilesTexts.NEW));
            /*
             * The prompt where the window is, without typing the path over: the desktop's own terminal
             * comes up in this folder. And the folder's path for whatever else needs it.
             */
            final String terminal = DesktopScreen.terminalName();
            if (!terminal.isEmpty()) {
                items.add(MenuPictures.put(new ContextMenu.Item(GameText.resolve(FilesTexts.OPEN_IN.with(terminal)),
                        true, this::openInTerminal), FilesTexts.OPEN_IN));
            }
            items.add(ContextMenu.Item.separator());
            if (onMedia()) {
                items.add(item(FilesTexts.EJECT, true, () -> eject(mediaRoot())));
            }
        }
        items.add(item(FilesTexts.REFRESH, true, () -> request(dir)));
        return items;
    }

    /**
     * What the Media Player offers on a folder: Play, which plays its pictures as a sequence and its songs through the
     * computer's player, and Add to the player's list, under the name this desktop calls the player
     * (computers/docs/design/programs.md). Nothing on a desktop without one.
     */
    private void addMediaItems(final List<ContextMenu.Item> items, final Row target) {
        if (target.kind() != Kind.DIR || target.file() == null || !ActiveDesktop.launches(MediaPlayerApp.PROGRAM)) {
            return;
        }
        final String path = target.file().path();
        final String player = ActiveDesktop.windowName(MediaPlayerApp.PROGRAM);
        items.add(item(FilesTexts.PLAY, true,
                () -> ActiveDesktop.requestOpenFileWith(Programs.MEDIA_PLAYER.getPath(), path)));
        items.add(new ContextMenu.Item(GameText.resolve(FilesTexts.ADD_TO_LIST.with(player)), true,
                () -> ActiveDesktop.requestOpenFileWith(Programs.MEDIA_PLAYER.getPath(), MediaPlayerApp.ADD + path)));
        items.add(ContextMenu.Item.separator());
    }

    /**
     * What the archiver offers on the thing under the cursor, when the machine has it installed.
     *
     * <p>This is where compressing belongs. A player who wants a folder packed away reaches for the right
     * button on the folder, not for a program they then have to find the folder again inside; and an
     * archive they have just been handed is unpacked the same way. Nothing is offered at all on a machine
     * without the archiver, because the menu should not name a program that is not there.
     */
    private void addArchiveItems(final List<ContextMenu.Item> items, final Row target, final boolean ro) {
        if (!ActiveDesktop.installedProgramIds().contains(ARCHIVER) || target.file() == null
                || target.file().projectsItem()) {
            return;
        }
        final String path = target.file().path();
        items.add(ContextMenu.Item.separator());
        if (Archive.EXTENSION.equalsIgnoreCase(target.file().ext())) {
            items.add(item(FilesTexts.EXTRACT_HERE, !ro, () -> extractHere(path)));
            return;
        }
        items.add(new ContextMenu.Item(GameText.resolve(FilesTexts.COMPRESS_TO.with(
                Archive.leaf(archiveNameFor(path)))), !ro, () -> compress(path)));
    }

    /** The archive a thing is packed into: its own name with the archive's extension, beside it. */
    private static String archiveNameFor(final String path) {
        final String leaf = Archive.leaf(path);
        final int dot = leaf.lastIndexOf('.');
        final String stem = dot > 0 ? leaf.substring(0, dot) : leaf;
        final int slash = path.lastIndexOf('/');
        final String folder = slash > 0 ? path.substring(0, slash + 1) : "";
        return folder + stem + "." + Archive.EXTENSION;
    }

    private void compress(final String path) {
        CodeFileReplies.expectSaved(this);
        PacketDistributor.sendToServer(new ArchiveFilesPayload(
                host, archiveNameFor(path), List.of(path), false));
    }

    private void extractHere(final String path) {
        CodeFileReplies.expectSaved(this);
        final int slash = path.lastIndexOf('/');
        PacketDistributor.sendToServer(new ExtractArchivePayload(
                host, path, "", slash > 0 ? path.substring(0, slash) : ""));
    }

    @Override
    public void onSaved(final boolean ok, final Text message) {
        // The folder has changed under the window either way, so it is read again before anything else.
        request(dir);
        ActiveDesktop.raise(host, ok ? "67ark" : GameText.resolve(FilesTexts.COULD_NOT), GameText.resolve(message),
                "");
    }

    /**
     * Whether this is something the machine can run.
     *
     * <p>Asked of the languages the machines know rather than of a list of extensions here, so opening a
     * file written in a language an addon brought does the same thing as opening one of ours.
     */
    private static boolean isProgram(final DiskFilesPayload.WireFile f) {
        final String extension = f.ext().toLowerCase(Locale.ROOT);
        // A program built to an .exe or an .app runs on a double-click, as a listing does.
        if (MachineListing.claims(extension) || MachineListing.EXECUTABLE.equals(extension)
                || MachineListing.APPLICATION.equals(extension)) {
            return true;
        }
        final var runner = JsComputersApi.languages().runnerOf(extension);
        // A source file can be run too, but opening one means reading it, so it is not offered as "Run".
        return runner != null && !runner.sourceExtensions().contains(extension);
    }

    private boolean isSetup(final Row r) {
        return r.kind() == Kind.FILE && r.file() != null && r.file().path().startsWith("media:")
                && InstallerLayout.isSetup(r.file().path());
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (context.isOpen()) {
            return;
        }
        if (properties.isOpen()) {
            properties.mouseDragged(mouseX, mouseY, button);
            return;
        }
        // A column edge being dragged keeps the mouse even once it has left the headings' row.
        if (columns.dragging()) {
            columns.mouseDragged(mouseX, mouseY, button);
            return;
        }
        if (root.mouseDragged(mouseX, mouseY, button)) {
            return;
        }
        if (bandActive) {
            bandX = mouseX;
            bandY = mouseY;
            updateBandSelection();
            return;
        }
        if (renaming >= 0 || dragRow < 0) {
            return;
        }
        dragging = true;
        dragMx = mouseX;
        dragMy = mouseY;
    }

    /** The band's rectangle, {x, y, w, h}, which stops at the list's edges however far past them the pointer goes. */
    private int[] bandRect() {
        final int left = fileList.x();
        final int top = fileList.y();
        final int fromX = Math.clamp((int) Math.min(bandStartX, bandX), left, fileList.right());
        final int toX = Math.clamp((int) Math.max(bandStartX, bandX), left, fileList.right());
        final int fromY = Math.clamp((int) Math.min(bandStartY, bandY), top, fileList.bottom());
        final int toY = Math.clamp((int) Math.max(bandStartY, bandY), top, fileList.bottom());
        return new int[] {fromX, fromY, toX - fromX, toY - fromY};
    }

    /** Selects every visible row the band's vertical span crosses. */
    private void updateBandSelection() {
        bandRows.clear();
        if (iconView) {
            return;
        }
        final int[] r = bandRect();
        /*
         * Only rows actually on screen are candidates. Sweeping past the bottom of the list must not
         * reach rows scrolled out of view: they would be deleted without ever having looked selected.
         */
        final int first = fileList.scroll();
        final int last = Math.min(rows.size(), first + fileList.visibleRows());
        for (int i = first; i < last; i++) {
            final int rowTop = fileList.rowRect(i)[1];
            if (rowTop >= r[1] + r[3]) {
                break; // past the band; the rows below cannot intersect it either
            }
            if (rowTop + FilesLayout.ROW_H > r[1]) {
                bandRows.add(i);
            }
        }
        // The first swept is the one picked, so Delete, Ctrl+C and the toolbar act on the sweep as on any selection;
        // the way up is picked only when it is all there is, as the toolbar has nothing to do to it.
        selected = bandRows.isEmpty() ? -1 : bandRows.iterator().next();
        for (final int row : bandRows) {
            if (rows.get(row).file() != null) {
                selected = row;
                break;
            }
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (properties.isOpen()) {
            properties.mouseReleased(mouseX, mouseY, button);
            return;
        }
        root.mouseReleased(mouseX, mouseY, button);
        if (bandActive) {
            // Letting go ends the sweep; what it crossed stays selected.
            bandActive = false;
            return;
        }
        if (dragging && dragRow >= 0 && dragRow < rows.size() && onTrashPlace(mouseX, mouseY)) {
            // Dropped on the trash in the tree: deleted, as Delete on its menu would.
            final Row src = rows.get(dragRow);
            if (src.file() != null && src.file().readOnly()) {
                lockedError(src);
            } else if (src.file() != null && src.file().system()) {
                DeskTrash.deleteSystem(host, List.of(src.file().path()), systemName());
            } else if (src.file() != null) {
                DeskTrash.delete(host, List.of(src.file().path()));
            }
        } else if (dragging && dragRow >= 0 && dragRow < rows.size()) {
            final Row src = rows.get(dragRow);
            // Where did the drag land: a removable-drive destination (left tree or a media row), or a folder?
            final String mediaDest = mediaDropTarget(mouseX, mouseY);
            // Dropped on Dolphin's second view: into the folder it is on, or the folder row it landed on.
            final String destDir = split != null && split.contains(mouseX, mouseY) ? split.dropDir(mouseY)
                    : folderDropTarget(mouseX, mouseY);

            final boolean srcIsDat = src.file() != null && src.file().projectsItem();
            if (srcIsDat) {
                if (mediaDest != null) {
                    /*
                     * The one sanctioned .dat action: drop onto a removable medium fires a conservative item
                     * transfer (the stored item leaves the computer and appears on the medium), not a file move.
                     */
                    if (monitorPos != null) {
                        PacketDistributor.sendToServer(new MediumTransferPayload(host, monitorPos, src.file().path(), mediaDest));
                        FilesApps.diskChanged();
                    }
                } else if (destDir != null) {
                    // Reorganising a .dat into a normal folder by hand is forbidden; surface the error dialog.
                    ActiveDesktop.showDatLockedError();
                }
            } else if (src.file() != null && src.file().readOnly()) {
                // An installer's projected file cannot leave its medium, nor a system's folder its place.
                lockedError(src);
            } else if (mediaDest != null && src.file() != null) {
                // A file dropped on a removable drive is copied onto it, as dragging to another drive copies.
                PacketDistributor.sendToServer(new CopyFilePayload(host, src.file().path(), mediaDest));
                FilesApps.diskChanged();
            } else if (destDir != null && src.file() != null) {
                // A real, non-projection entry moves into a real folder as before.
                PacketDistributor.sendToServer(new MoveFilePayload(host, src.file().path(), destDir));
                FilesApps.diskChanged();
            }
        }
        dragging = false;
        dragRow = -1;
    }

    /**
     * The destination directory for a cross-window drop landing on this explorer window, or {@code null}
     * when the drop is not a valid target (the left drive tree, a removable-drive volume, or a folder shown
     * as a media drive). A drop onto a real subfolder targets that subfolder; a drop anywhere else in the
     * file list targets the folder currently open. A media volume is excluded here: a desktop file cannot be
     * dropped onto a removable drive through this path (that is the sanctioned medium-transfer flow only).
     */
    @Nullable
    public String crossWindowDropDir(final DesktopWindow window, final double mouseX, final double mouseY) {
        if (mouseX < fileList.x()) {
            return null;
        }
        if (dir.startsWith("media:") || onNetwork()) {
            return null;
        }
        final int row = rowIndexAt(mouseX, mouseY);
        if (row >= 0 && row < rows.size()) {
            final Row t = rows.get(row);
            if (t.kind() == Kind.DIR && t.file() != null && !t.file().path().startsWith("media:")) {
                return t.file().path();
            }
            if (t.kind() == Kind.UP) {
                return parentOf(dir);
            }
        }
        return dir;
    }

    /** Whether the point is on the trash's place in the tree. */
    private boolean onTrashPlace(final double mx, final double my) {
        if (!treeList.contains(mx, my)) {
            return false;
        }
        final int index = treeList.rowAt(mx, my);
        final List<TreeItem> items = tree();
        return index >= 0 && index < items.size() && items.get(index).target().equals(TRASH_PLACE);
    }

    /** The row of the list or the tile of the icon view under the point, whichever is shown, or -1. */
    private int rowIndexAt(final double mx, final double my) {
        return iconView ? iconGrid.cellAt(mx, my) : fileList.rowAt(mx, my);
    }

    /** The folder row (or the up row) under the point that a dragged row could drop into, or -1. */
    private int folderRowAt(final double mx, final double my) {
        final int index = rowIndexAt(mx, my);
        if (index < 0 || index == dragRow) {
            return -1;
        }
        final Kind k = rows.get(index).kind();
        return k == Kind.DIR || k == Kind.UP ? index : -1;
    }

    /**
     * The removable-medium volume key under the drop point, or {@code null}. A medium is a target either as a
     * drive row in the file list ({@code media:} path) or as a row in the left drive tree.
     */
    @Nullable
    private String mediaDropTarget(final double mouseX, final double mouseY) {
        if (treeList.contains(mouseX, mouseY)) {
            final int index = treeList.rowAt(mouseX, mouseY);
            final List<TreeItem> items = tree();
            if (index >= 0 && index < items.size() && items.get(index).removable()) {
                return items.get(index).target();
            }
            return null;
        }
        final int row = rowIndexAt(mouseX, mouseY);
        if (row >= 0 && row != dragRow) {
            final Row t = rows.get(row);
            if (t.kind() == Kind.DIR && t.file() != null && t.file().path().startsWith("media:")) {
                return t.file().path();
            }
        }
        return null;
    }

    /** The real folder directory under the drop point, or {@code null} (used for ordinary file/folder moves). */
    @Nullable
    private String folderDropTarget(final double mouseX, final double mouseY) {
        final int target = folderRowAt(mouseX, mouseY);
        if (target < 0) {
            return null;
        }
        final Row t = rows.get(target);
        if (t.kind() == Kind.DIR && t.file() != null && !t.file().path().startsWith("media:")
                && !t.file().path().startsWith(NET_ROOT)) {
            return t.file().path();
        }
        if (t.kind() == Kind.UP && !onNetwork()) {
            return parentOf(dir);
        }
        return null;
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (properties.isOpen()) {
            return true;
        }
        if (root.mouseScrolled(lastMouseX, lastMouseY, delta)) {
            return true;
        }
        if (split != null && split.contains(lastMouseX, lastMouseY)) {
            split.scrolled(delta);
            return true;
        }
        // The wheel anywhere else in the window moves the listing.
        final int step = delta > 0 ? -1 : 1;
        if (atHome()) {
            homeScroll = Math.max(0, Math.min(homeMost, homeScroll + step));
        } else if (iconView) {
            iconGrid.scrollBy(step);
        } else {
            fileList.setScroll(fileList.scroll() + step);
        }
        return true;
    }

    // actions

    /** The name of the entry selected, or empty when none is. */
    public String selectedName() {
        return selected >= 0 && selected < rows.size() ? rows.get(selected).name() : "";
    }

    /** Goes where {@code typed} leads, as a path typed into the address bar and Enter take the explorer. */
    public void goToAddress(final String typed) {
        goTyped(typed);
    }

    /** Opens the entry called {@code name} the way a double click on it does; false when it is not listed. */
    public boolean open(final String name) {
        for (final Row r : rows) {
            if (r.name().equals(name)) {
                open(r);
                return true;
            }
        }
        return false;
    }

    /**
     * Opens a row: a program's bundle (Quince's Applications/X.app) starts its program, as a double-click on one does
     * on a Mac; any other folder navigates; an installer's setup runs; a text file opens in the Editor.
     */
    private void open(final Row r) {
        switch (r.kind()) {
            case STORAGE -> go(STORAGE_PLACE);
            case UP -> goUp();
            case DIR -> {
                if (r.file() == null) {
                    return;
                }
                final String name = FsPaths.fileName(r.file().path());
                if (name.endsWith(APP_BUNDLE) && name.length() > APP_BUNDLE.length()) {
                    DesktopScreen.requestOpen(name.substring(0, name.length() - APP_BUNDLE.length()));
                } else {
                    go(r.file().path());
                }
            }
            case FILE -> {
                if (r.file() == null) {
                    return;
                }
                final String program = classicProgram(r);
                if (program != null) {
                    DesktopScreen.requestOpen(program);
                } else if (isSetup(r)) {
                    runSetup(r.file().path());
                } else if (!r.file().projectsItem()) {
                    /*
                     * Which program opens a kind of file is the desktop's one answer, so the explorer
                     * asks it rather than keeping a second opinion that would disagree with a
                     * double-click on the desktop.
                     */
                    ExplorerHome.opened(host, r.file().path());
                    DesktopScreen.requestOpenFile(r.file().path());
                }
            }
        }
    }

    /*
     * The window key of the program a file of a classic Quince system's disk is, or null for any other file. Those
     * systems keep a program as one file with no ending, named as their desktop calls it, where Quince OS X keeps a
     * bundle: opened as a document, it found no program that reads it, and the ones in no menu could not be started.
     */
    @Nullable
    private String classicProgram(final Row r) {
        if (seeker == null || !seeker.classic() || r.file() == null || !r.file().ext().isEmpty()
                || r.file().projectsItem()) {
            return null;
        }
        final ProgramSpec spec = programNamed(FsPaths.fileName(r.file().path()));
        return spec == null ? null : WindowKeys.of(spec.id());
    }

    /* The program with a window this desktop calls {@code name}, or null. */
    @Nullable
    private ProgramSpec programNamed(final String name) {
        for (final ProgramSpec spec : OsRegistry.programs()) {
            // One with a service behind its window is a program with a window too.
            if ((spec.kind() == ProgramKind.APP || spec.kind() == ProgramKind.HYBRID) && (chrome == null
                    ? spec.displayName()
                    : chrome.launcherLabel(spec).text().english()).equals(name)) {
                return spec;
            }
        }
        return null;
    }

    /*
     * The program a row of the Seeker is, for its picture: a classic system's one file, or Quince OS X's bundle, whose
     * name goes without its ending. Found once a listing, as every program there is would be asked on every frame.
     */
    @Nullable
    private ResourceLocation programOf(final Row r) {
        if (seeker == null || r.file() == null || r.file().projectsItem()) {
            return null;
        }
        final String name = FsPaths.fileName(r.file().path());
        final boolean bundle = r.kind() == Kind.DIR && name.endsWith(APP_BUNDLE);
        final boolean classic = r.kind() == Kind.FILE && seeker.classic() && r.file().ext().isEmpty();
        if (!bundle && !classic) {
            return null;
        }
        return programsHere.computeIfAbsent(name, named -> Optional.ofNullable(programNamed(
                bundle ? named.substring(0, named.length() - APP_BUNDLE.length()) : named)).map(ProgramSpec::id))
                .orElse(null);
    }

    /* A row's picture: the item of a slot of the Storage, a program's own, or its kind's. */
    private void drawPicture(final GuiGraphics g, final int x, final int y, final Row r) {
        if (r.item() != null) {
            DesktopItems.item(g, r.item(), x, y);
            return;
        }
        final ResourceLocation program = programOf(r);
        if (program != null) {
            ProgramIcons.draw(g, x, y, FileIcons.SIZE, FileIcons.SIZE, program, iconSet());
        } else {
            FileIcons.draw(g, x, y, r.icon(), iconSet());
        }
    }

    /**
     * Runs the setup program on an installer medium: the same install This PC's button does. The volume is named
     * whole, as a drive on the computer's own front stands at the computer, and a packed position may be negative.
     */
    private void runSetup(final String path) {
        final MediaVolume volume = MediaVolume.parse(path);
        if (volume != null) {
            PacketDistributor.sendToServer(new InstallFromMediaPayload(host, volume.readerPos(), volume.bay()));
            ActiveDesktop.refreshActive();
        }
    }

    private void eject(final String volumeKey) {
        final MediaVolume volume = MediaVolume.parse(volumeKey);
        if (volume != null) {
            PacketDistributor.sendToServer(EjectMediaPayload.of(host, volume));
            if (isCurrentVolume(volumeKey)) {
                go("");
            } else {
                request(dir);
            }
        }
    }

    private void cut(final Row r) {
        clipboard.cut(takeable(r));
        CopiedThings.files(host, takeable(r));
    }

    private void copy(final Row r) {
        clipboard.copy(takeable(r));
        CopiedThings.files(host, takeable(r));
    }

    /**
     * The paths an action can take from the rows it applies to. A read-only entry is a projection of what
     * the computer holds rather than a file, so there is nothing to move and it is left where it is.
     */
    private List<String> takeable(final Row r) {
        final List<String> out = new ArrayList<>();
        for (final Row s : selection(r)) {
            if (s.file() != null && !s.file().readOnly()) {
                out.add(s.file().path());
            }
        }
        return out;
    }

    /** The rows an action applies to: the sweep when the target is in it, else the target alone. */
    private List<Row> selection(final Row target) {
        final int idx = rows.indexOf(target);
        if (bandRows.size() > 1 && bandRows.contains(idx)) {
            final List<Row> out = new ArrayList<>();
            for (final int i : bandRows) {
                if (i >= 0 && i < rows.size()) {
                    out.add(rows.get(i));
                }
            }
            return out;
        }
        return List.of(target);
    }

    private void paste() {
        if (readOnlyVolume()) {
            return;
        }
        clipboard.pasteInto(host, dir, names());
    }

    private void startRenameAt(final int index) {
        if (index < 0 || index >= rows.size()) {
            return;
        }
        final Row r = rows.get(index);
        if (r.file() == null) {
            return; // navigation row
        }
        if (r.file().readOnly()) {
            lockedError(r); // a projection cannot be renamed by hand
            return;
        }
        renaming = index;
        renamePath = r.file().path();
        /*
         * The whole name is edited, extension included. The extension is what decides which program
         * opens a file, so keeping it out of reach made a text file that should have been a program
         * into one that could only be deleted and made again.
         */
        renameField.set(r.name());
        // It opens with the name selected and its extension left out, which is the part that usually changes.
        final int dot = r.name().lastIndexOf('.');
        renameField.selectFirst(dot > 0 ? dot : r.name().length());
        root.focus(renameField);
    }

    /** The rename field committing: the new name, whole. */
    private void commitRename(final String name) {
        final String oldPath = renamePath;
        if (oldPath == null || name.trim().isEmpty()) {
            return;
        }
        final int slash = oldPath.lastIndexOf('/');
        final String prefix = slash >= 0 ? oldPath.substring(0, slash + 1) : "";
        final String newPath = prefix + name.trim();
        if (!newPath.equals(oldPath)) {
            PacketDistributor.sendToServer(new RenameFilePayload(host, oldPath, newPath));
            FilesApps.diskChanged();
        }
    }

    private void endRename() {
        renaming = -1;
        renamePath = null;
        renameField.setVisible(false);
    }

    private void deleteContextRow() {
        /*
         * A sweep that selected several rows deletes all of them: selecting many and then acting on
         * one would make the selection a lie.
         */
        if (bandRows.size() > 1 && bandRows.contains(ctxRow)) {
            Row locked = null;
            final List<String> doomed = new ArrayList<>();
            final List<String> system = new ArrayList<>();
            for (final int index : bandRows) {
                if (index < 0 || index >= rows.size()) {
                    continue;
                }
                final Row r = rows.get(index);
                if (r.file() == null) {
                    continue;
                }
                if (r.file().readOnly()) {
                    locked = locked == null ? r : locked; // a projection in the sweep is skipped, not silently lost
                    continue;
                }
                (r.file().system() ? system : doomed).add(r.file().path());
            }
            if (locked != null) {
                lockedError(locked);
            }
            bandRows.clear();
            DeskTrash.delete(host, doomed);
            DeskTrash.deleteSystem(host, system, systemName());
            return;
        }
        if (ctxRow < 0 || ctxRow >= rows.size()) {
            return;
        }
        final Row r = rows.get(ctxRow);
        if (r.file() == null) {
            return;
        }
        if (r.file().readOnly()) {
            lockedError(r);
            return;
        }
        // A file the system or a program generates goes for good, once the player is warned, as a system warned.
        if (r.file().system()) {
            DeskTrash.deleteSystem(host, List.of(r.file().path()), systemName());
            return;
        }
        // Into the trash from the system disk; for good, once asked, from a medium or a share.
        DeskTrash.delete(host, List.of(r.file().path()));
    }

    /* What the system the explorer runs on is called, as its warning about its own files names it. */
    private static String systemName() {
        final DesktopState shown = DesktopScreen.current();
        return shown == null ? "" : shown.systemFamilyName();
    }

    /**
     * The right refusal for a projected entry: a stored item points at the Network Interactor, a folder the system
     * lays out says it is the system's, and an installer's file points at setup.
     */
    private static void lockedError(final Row r) {
        if (r.file() != null && r.file().projectsItem()) {
            ActiveDesktop.showDatLockedError();
        } else if (r.file() != null && r.file().system()) {
            ActiveDesktop.showSystemFolderLockedError();
        } else {
            ActiveDesktop.showInstallerLockedError();
        }
    }

    /**
     * Makes an empty file of that kind, and puts the cursor in its name.
     *
     * <p>The kind is chosen before the file exists, because the extension decides which program opens
     * it, and a file made as text and renamed afterwards is a rename the player should not have had to do.
     */
    public void newFile(final FileType type) {
        final String name = uniqueName(GameText.resolve(DesktopTexts.NEW_FILE), "." + type.extension());
        pendingRename = name;
        FileSaves.sendUnheard(host, join(dir, name), "");
        FilesApps.diskChanged();
    }

    private void newFolder() {
        final String name = uniqueName(GameText.resolve(DesktopTexts.NEW_FOLDER), "");
        pendingRename = name;
        PacketDistributor.sendToServer(new MkdirPayload(host, join(dir, name)));
        FilesApps.diskChanged();
    }

    private void startVolumeRename(final int index) {
        if (index < 0 || index >= volumes.size()) {
            return;
        }
        volRenaming = index;
        volumeField.set(GameText.resolve(volumes.get(index).label()));
        root.focus(volumeField);
    }

    private void commitVolumeRename(final String label) {
        if (volRenaming >= 0 && volRenaming < volumes.size()) {
            PacketDistributor.sendToServer(new RenameVolumePayload(host, volumes.get(volRenaming).key(), label.trim()));
            FilesApps.diskChanged();
        }
    }

    private void endVolumeRename() {
        volRenaming = -1;
        volumeField.setVisible(false);
    }

    // keyboard

    @Override
    public boolean takesTyping() {
        return format.isOpen() || IDesktopApp.typingIn(properties.isOpen() ? properties : root);
    }

    @Override
    public boolean charTyped(final char c) {
        if (format.charTyped(c)) {
            return true;
        }
        if (properties.isOpen()) {
            return properties.charTyped(c);
        }
        return root.charTyped(c) || !takesTyping() && !context.isOpen() && c > ' ' && pickTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (context.isOpen()) {
            return context.keyPressed(key, scanCode, modifiers);
        }
        if (format.keyPressed(key, modifiers)) {
            return true;
        }
        if (emptyDrive.isOpen()) {
            if (emptyDrive.keyPressed(key) == EmptyDriveDialog.Answer.AGAIN) {
                emptyDriveAgain();
            }
            return true;
        }
        if (properties.isOpen()) {
            return properties.keyPressed(key, scanCode, modifiers);
        }
        if (ribbonTab != null && key == GLFW.GLFW_KEY_ESCAPE) {
            closeRibbon();
            return true;
        }
        // These are the window's though something is being typed in it, as in every explorer.
        if (windowKey(key, modifiers)) {
            return true;
        }
        if (root.keyPressed(key, scanCode, modifiers)) {
            return true; // a field being typed in
        }
        final boolean ctrl = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        switch (key) {
            case GLFW.GLFW_KEY_BACKSPACE -> goUp();
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                if (selected >= 0 && selected < rows.size()) {
                    open(rows.get(selected));
                }
            }
            case GLFW.GLFW_KEY_UP -> moveSelection(iconView ? -iconGrid.columns() : -1);
            case GLFW.GLFW_KEY_DOWN -> moveSelection(iconView ? iconGrid.columns() : 1);
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_RIGHT -> {
                if (!iconView || (modifiers & GLFW.GLFW_MOD_ALT) != 0) {
                    return false;
                }
                moveSelection(key == GLFW.GLFW_KEY_LEFT ? -1 : 1);
            }
            case GLFW.GLFW_KEY_HOME -> select(0);
            case GLFW.GLFW_KEY_END -> select(rows.size() - 1);
            case GLFW.GLFW_KEY_PAGE_UP -> moveSelection(-page());
            case GLFW.GLFW_KEY_PAGE_DOWN -> moveSelection(page());
            case GLFW.GLFW_KEY_DELETE -> {
                if (selected >= 0) {
                    ctxRow = selected;
                    deleteContextRow();
                }
            }
            case GLFW.GLFW_KEY_F2 -> startRenameAt(selected);
            case GLFW.GLFW_KEY_C -> {
                if (ctrl && selected >= 0 && selected < rows.size()) {
                    copy(rows.get(selected));
                } else {
                    return false;
                }
            }
            case GLFW.GLFW_KEY_X -> {
                if (ctrl && selected >= 0 && selected < rows.size() && !readOnlyVolume()) {
                    cut(rows.get(selected));
                } else {
                    return false;
                }
            }
            case GLFW.GLFW_KEY_V -> {
                if (ctrl) {
                    paste();
                } else {
                    return false;
                }
            }
            case GLFW.GLFW_KEY_A -> {
                if (ctrl) {
                    selectAll();
                } else {
                    return false;
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /* The keys that are the window's whatever has the keyboard in it: whether the key was one of them. */
    private boolean windowKey(final int key, final int modifiers) {
        if (key == GLFW.GLFW_KEY_F5) {
            refresh();
            return true;
        }
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) == 0) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_N -> {
                if ((modifiers & GLFW.GLFW_MOD_SHIFT) == 0) {
                    DesktopScreen.requestOpenFiles(dir);
                } else if (!readOnlyVolume() && !atHome() && !onNetwork()) {
                    newFolder();
                }
            }
            case GLFW.GLFW_KEY_F -> {
                stopTypingAddress();
                searching = true;
                root.focus(search);
            }
            case GLFW.GLFW_KEY_L -> startAddressEdit();
            default -> {
                return false;
            }
        }
        return true;
    }

    /* The trail back in place of a path being typed, where the bar has one and the other takes its place. */
    private void stopTypingAddress() {
        if (bar() != FilesLayout.Bar.MENU && addressEdit.visible()) {
            stopAddressEdit();
        }
    }

    /* A step up or down that would leave the icons stays where it is, as it does in every one of them. */
    private void moveSelection(final int delta) {
        final int to = Math.max(selected, 0) + delta;
        if (selected < 0) {
            select(0);
        } else if (!iconView || Math.abs(delta) == 1 || to >= 0 && to < rows.size()) {
            select(to);
        }
    }

    /* How many rows, or how many icons in as many rows of them, the window shows at once. */
    private int page() {
        return iconView ? Math.max(1, iconGrid.visibleRows()) * iconGrid.columns()
                : Math.max(1, fileList.visibleRows() - 1);
    }

    /* Picks the next file whose name begins with what has been typed, going round, as every explorer does. */
    private boolean pickTyped(final char c) {
        final long now = Util.getMillis();
        final String so = now - typedAt > TYPED_TOGETHER_MS ? "" : typedName;
        typedAt = now;
        // The same letter again goes to the next name that begins with it.
        final String letter = String.valueOf(c).toLowerCase(Locale.ROOT);
        typedName = so.equals(letter) ? so : so + letter;
        final int from = typedName.length() == 1 ? selected + 1 : Math.max(selected, 0);
        for (int i = 0; i < rows.size(); i++) {
            final int at = Math.floorMod(from + i, rows.size());
            if (rows.get(at).name().toLowerCase(Locale.ROOT).startsWith(typedName)) {
                select(at);
                return true;
            }
        }
        return false;
    }

    /* Picks the file at {@code index}, the nearest there is, and brings it into view. */
    private void select(final int index) {
        if (rows.isEmpty()) {
            return;
        }
        selected = Math.max(0, Math.min(rows.size() - 1, index));
        bandRows.clear();
        if (iconView) {
            final int row = selected / iconGrid.columns();
            if (row < iconGrid.scroll()) {
                iconGrid.setScroll(row);
            } else if (row >= iconGrid.scroll() + iconGrid.visibleRows()) {
                iconGrid.setScroll(row - iconGrid.visibleRows() + 1);
            }
            return;
        }
        if (selected < fileList.scroll()) {
            fileList.setScroll(selected);
        } else if (selected >= fileList.scroll() + fileList.visibleRows()) {
            fileList.setScroll(selected - fileList.visibleRows() + 1);
        }
    }

    /** Returns a name not already present in the current listing, suffixing " (n)" before the extension. */
    private String uniqueName(final String base, final String ext) {
        if (!nameExists(base + ext)) {
            return base + ext;
        }
        int n = 2;
        while (nameExists(base + " (" + n + ")" + ext)) {
            n++;
        }
        return base + " (" + n + ")" + ext;
    }

    private boolean nameExists(final String name) {
        for (final Row r : allRows) {
            if ((r.kind() == Kind.FILE || r.kind() == Kind.DIR) && r.name().equals(name)) {
                return true;
            }
        }
        return false;
    }

    // icons and helpers

    /** What to call a listing, a file of a language the machines know, or a plain description when they know none. */
    private static String languageLabel(final String ext) {
        final String lower = ext.toLowerCase(Locale.ROOT);
        if (MachineListing.claims(lower)) {
            return GameText.resolve(MachineListing.LABEL);
        }
        final var language = JsComputersApi.languages().byExtension(lower);
        if (language != null) {
            return GameText.resolve((language.sourceExtensions().contains(lower) ? FilesTexts.SOURCE
                    : FilesTexts.PROGRAM).with(language.displayName()));
        }
        return GameText.resolve(lower.isEmpty() ? FilesTexts.FILE.text()
                : FilesTexts.EXTENSION_FILE.with(lower.toUpperCase(Locale.ROOT)));
    }


    /**
     * The path as the system writes it: {@code C:\dir\} on the disk and the drive's label on media on a Frames, and
     * {@code /dir/} from the root on a Unix, which has no drive letters.
     */
    private String displayPath(final String dir) {
        if (linux()) {
            final int slash = dir.indexOf('/');
            final String rest = dir.startsWith(NET_ROOT) ? "net/" + dir.substring(NET_ROOT.length())
                    : dir.startsWith("media:") ? (slash < 0 ? "" : dir.substring(slash + 1)) : dir;
            return "/" + rest + (rest.isEmpty() ? "" : "/");
        }
        if (dir.startsWith(NET_ROOT)) {
            final String body = dir.substring(NET_ROOT.length());
            return "\\\\" + body.replace('/', '\\') + (body.isEmpty() ? "" : "\\");
        }
        if (dir.startsWith("media:")) {
            final int slash = dir.indexOf('/');
            final String sub = slash < 0 ? "" : dir.substring(slash + 1).replace('/', '\\') + "\\";
            return volumeLabel(slash < 0 ? dir : dir.substring(0, slash)) + "\\" + sub;
        }
        return "C:\\" + (dir.isEmpty() ? "" : dir.replace('/', '\\') + "\\");
    }

    /* What this desktop calls its trash. */
    private String trashName() {
        return GameText.resolve(style == null ? DeskTrash.titleTextHere() : TrashApp.kindOf(style).titleText());
    }

    /*
     * Everything placed round a later desktop's bars: they are drawn by its face, so of the old ones only the fields
     * stand, the search in a strip of its own over the files and the path where the face keeps it.
     */
    private void layoutFace(final FilesFace on, final int x, final int y, final int width, final int height,
                            final Font font) {
        for (final UiComponent part : List.of(backButton, forwardButton, upButton, address, viewButton, iconsButton,
                listButton, compactButton, searchToggleButton, menuButton, splitButton, statusLeft, statusRight)) {
            part.setVisible(false);
        }
        treeList.setVisible(true);
        treeList.setBounds(x, y + on.sideTop(), on.sideW(), height - on.sideTop() - on.foot());
        final int lx = x + on.sideW() + 1;
        final int lw = listWidth - on.sideW() - 1;
        final int[] path = on.pathField(width);
        final boolean overFiles = path[1] >= on.top();
        addressEdit.setBounds(x + path[0], y + path[1], path[2], path[3]);
        int top = y + on.top();
        final int[] find = on.searchField(width);
        search.setVisible(find == null ? searching : !addressEdit.visible());
        if (find != null) {
            search.setBounds(x + find[0], y + find[1], find[2], find[3]);
        } else if (searching) {
            search.setBounds(lx + (lw - Math.min(150, lw - 8)) / 2, top + 2, Math.min(150, lw - 8),
                    FilesLayout.NAV_H);
        }
        if (find == null && searching || overFiles && addressEdit.visible()) {
            top += FACE_STRIP_H;
        }
        faceTop = top - y;
        columns.setVisible(!iconView && !atHome());
        if (!iconView) {
            columns.setBounds(lx, top, lw, FilesLayout.COLS_H);
            columns.setColumnX(lx + 4 + FilesLayout.ICON_W + 3,
                    x + FilesLayout.typeColX(listWidth, typeColW, sizeColW),
                    x + FilesLayout.sizeColX(listWidth, sizeColW));
            top += FilesLayout.COLS_H;
        }
        final int listH = y + height - on.foot() - top;
        placeList(lx, top, lw, listH);
        if (iconView && !compactView) {
            final int cols = Math.max(1, (lw - on.cellsX()) / iconGrid.cellWidth());
            iconGrid.setColumns(cols).setVisibleRows(Math.max(1, (listH - on.cellsY()) / iconGrid.cellHeight()))
                    .setTotalRows((rows.size() + cols - 1) / cols).setCellCount(rows.size())
                    .place(lx + on.cellsX(), top + on.cellsY());
        }
        final boolean connecting = dir.equals(ExplorerHome.OTHER_KEY);
        connectField.setVisible(connecting);
        connectButton.setVisible(connecting);
        if (connecting) {
            final int cy = y + height - on.foot() - CONNECT_ROW_H + 2;
            final int labelW = font.width(GameText.resolve(ExplorerHome.CONNECT_TO_SERVER)) + 8;
            final int buttonW = font.width(connectButton.label()) + 10;
            connectButton.setBounds(lx + lw - buttonW - 2, cy, buttonW, FilesLayout.NAV_H);
            connectField.setBounds(lx + labelW, cy, Math.max(20, lw - labelW - buttonW - 6), FilesLayout.NAV_H);
        }
        if (atHome()) {
            fileList.setVisible(false);
            iconGrid.setVisible(false);
        }
        layoutRenameFields(listWidth);
    }

    /* The face's bars and grounds, its menus over them, and what stands beside the files. */
    private void drawFace(final FilesFace on, final GuiGraphics g, final Font font, final int x, final int y,
                          final int width, final int height, final int mouseX, final int mouseY) {
        on.render(g, font, x, y, width, height, mouseX, mouseY);
        if (menuStrip != null) {
            menuStrip.draw(g, font, skin, x + 3, y, width - 3, NemoFiles.MENUS_H, mouseX, mouseY);
        }
        final int lx = x + on.sideW() + 1;
        final int top = y + faceTop;
        if (faceTop > on.top()) {
            g.fill(lx, top - 1, x + listWidth, top, skin.edge());
        }
        drawPlace(g, font, lx, top, listWidth - on.sideW() - 1, height - faceTop - on.foot());
        if (listWidth < width) {
            if (split != null) {
                split.draw(g, font, skin, x + listWidth + 1, y + on.top(), width - listWidth - 1,
                        height - on.top() - on.foot(), iconSet());
            } else if (on.asideW() > 0) {
                on.drawAside(on.pen(g, font, null, mouseX, mouseY), x + listWidth, y + on.top(), width - listWidth,
                        height - on.top() - on.foot());
            } else {
                drawDetailsPane(g, font, x + listWidth, y + on.top(), width - listWidth,
                        height - on.top() - on.foot());
            }
        }
    }

    /* One cell of a face's icons: its picture and its name where the face puts them. */
    private void renderFaceCell(final FilesFace on, final GuiGraphics g, final UiContext ctx, final int index,
                                final Row r, final int cx, final int cy, final boolean hovered) {
        final ShellPen pen = on.pen(g, ctx.font(), null, ctx.mouseX(), ctx.mouseY());
        final FilesFace.Cell cell = on.cell(pen, cx, cy, iconGrid.cellWidth(), iconGrid.cellHeight(), hovered,
                isSelected(index));
        final float[] box = on.pictureBox(iconGrid.cellWidth());
        final FilePeeks.Peek held = box == null ? null : pictureIn(r);
        if (held != null && held.picture() != null) {
            pen.rect(cx + box[0], cy + box[1], box[2], box[3], skin.fieldBg());
            held.draw(g, cx + box[0], cy + box[1], box[2], box[3]);
            pen.frame(cx + box[0], cy + box[1], box[2], box[3], skin.edge(), ShellPen.THIN);
        } else {
            drawScaled(g, r, cell.pictureX(), cell.pictureY(), cell.side());
        }
        if (index == dropTarget) {
            Draw.outline(g, cx, cy, iconGrid.cellWidth(), iconGrid.cellHeight(), PALETTE.get().dropTarget());
        }
        if (index != renaming) {
            pen.textMid(pen.cut(r.name(), cell.room(), ShellPen.SMALL), cell.middle(), cell.nameY(), cell.ink(),
                    ShellPen.SMALL);
        }
    }

    /* A row's icon as large as asked, its corner at a point that need not be whole. */
    private void drawScaled(final GuiGraphics g, final Row r, final float x, final float y, final float side) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(side / FileIcons.SIZE, side / FileIcons.SIZE, 1F);
        drawPicture(g, 0, 0, r);
        g.pose().popPose();
    }

    /* What is in a file that is a picture, once it was read; null for any other, and for those of another machine. */
    @Nullable
    private FilePeeks.Peek pictureIn(final Row r) {
        return r.kind() == Kind.FILE && r.file() != null && !onNetwork()
                && PICTURES.contains(r.file().ext().toLowerCase(Locale.ROOT)) ? peeks.of(r.file().path(),
                        r.file().weight()) : null;
    }

    /* What Frames 12's pane beside the files says: of the one thing chosen, or of the folder. */
    private IFilesWindow.About aboutHere() {
        final boolean says = asksAutopilot();
        final Row r = bandRows.size() > 1 ? null : selectedFileRow();
        if (r == null) {
            if (says && (toldOf != rows || toldCount != rows.size())) {
                toldOf = rows;
                toldCount = rows.size();
                told = GameText.resolve(FileWords.folder(rows.stream().filter(row -> row.file() != null)
                        .map(Row::name).toList()));
            }
            final boolean disk = dir.isEmpty() || onMedia() && dir.equals(mediaRoot());
            return new IFilesWindow.About(placeName(), GameText.resolve(bandRows.size() > 1
                    ? FilesTexts.SELECTED_MANY.with(bandRows.size()) : itemsText()),
                    says && bandRows.size() < 2 ? told : "", null,
                    (g, x, y, side) -> new ShellPen(g, null, null, 0, 0).icon(ResourceLocation.fromNamespaceAndPath(
                            JsComputers.MODID, disk ? "disks" : "files"), iconSet(), x, y, side));
        }
        final boolean file = r.kind() == Kind.FILE && !r.file().projectsItem() && !onNetwork();
        final FilePeeks.Peek held = file ? peeks.of(r.file().path(), r.file().weight()) : null;
        return new IFilesWindow.About(r.name(), r.size().isEmpty() ? r.type() : r.size() + ", " + r.type(),
                says && held != null ? GameText.resolve(held.words()) : "", held,
                (g, x, y, side) -> drawScaled(g, r, x, y, side));
    }

    /* Whether Autopilot is on this machine to be asked of its files. */
    private static boolean asksAutopilot() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop != null && FramesAutopilot.on(desktop);
    }

    /* Asks Autopilot what that file or folder is, in its own pane. */
    private static void askAbout(final String path, final String name) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            FramesAutopilot.askAbout(desktop, path, name);
        }
    }

    /* A row of the list of places as a face draws one. */
    private FilesFace.Place placeOf(final TreeItem item) {
        if (twelve()) {
            return twelvePlace(item);
        }
        if (item.section()) {
            return new FilesFace.Place(item.label().isEmpty() ? FilesFace.Kind.GAP : FilesFace.Kind.HEADING,
                    item.label(), false, false, -1);
        }
        final String target = item.target();
        final UnixTree tree = unixTree();
        final boolean volume = isVolumeItem(item);
        final boolean here = target.isEmpty() ? dir.isEmpty() && volume
                : volume ? isCurrentVolume(target) : dir.equals(target);
        float used = -1;
        if (volume && item.volumeIndex() >= 0 && item.volumeIndex() < volumes.size()) {
            final DiskFilesPayload.WireVolume v = volumes.get(item.volumeIndex());
            used = v.totalMb() <= 0L ? -1 : (v.totalMb() - v.freeMb()) / (float) v.totalMb();
        }
        final DesktopState desktop = DesktopScreen.current();
        final FilesFace.Kind kind = volume ? FilesFace.Kind.DRIVE
                : target.equals(TRASH_PLACE) ? desktop != null && desktop.trashFull() ? FilesFace.Kind.FULL_TRASH
                        : FilesFace.Kind.TRASH
                : target.equals(RECENT_KEY) ? FilesFace.Kind.RECENT
                : target.equals(STARRED_KEY) ? FilesFace.Kind.STARRED
                : target.equals(NET_ROOT) || target.equals(STORAGE_PLACE) || target.equals(ExplorerHome.OTHER_KEY)
                        ? FilesFace.Kind.NETWORK
                : target.equals(tree.homePath()) ? FilesFace.Kind.HOME
                : target.equals(tree.picturesPath()) ? FilesFace.Kind.PICTURES
                : target.equals(tree.musicPath()) ? FilesFace.Kind.MUSIC
                : target.endsWith("/Downloads") ? FilesFace.Kind.DOWNLOADS : FilesFace.Kind.FOLDER;
        return new FilesFace.Place(kind, item.label(), here, item.removable(), used);
    }

    /* Droidix's rail: what was opened lately, the folders of the home, the drives, the network and the trash. */
    private List<TreeItem> droidixRail() {
        final UnixTree tree = unixTree();
        final List<TreeItem> out = new ArrayList<>();
        out.add(new TreeItem(GameText.resolve(FilesTexts.RECENT), RECENT_KEY, false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DOCUMENTS), tree.documentsPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_PICTURES), tree.picturesPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_MUSIC), tree.musicPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DOWNLOADS), tree.homePath() + "/Downloads", false,
                false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.FOLDER_DESKTOP), tree.desktopPath(), false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.NETWORK), NET_ROOT, false, false, -1));
        out.add(new TreeItem(GameText.resolve(FilesTexts.STORAGE), STORAGE_PLACE, false, false, -1));
        for (int i = 0; i < volumes.size(); i++) {
            final DiskFilesPayload.WireVolume v = volumes.get(i);
            if (!v.key().equals(NET_ROOT)) {
                out.add(new TreeItem(GameText.resolve(v.label()), v.key(), false, v.removable(), i));
            }
        }
        out.add(new TreeItem(trashName(), TRASH_PLACE, false, false, -1));
        return out;
    }

    /** The last path segment (after the final {@code /}), or the whole path when it has no slash. */
    private static String baseName(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 && slash < path.length() - 1 ? path.substring(slash + 1) : path;
    }

    /** The parent directory of {@code dir} (everything before the final {@code /}), or {@code ""} at the root. */
    private static String parentOf(final String dir) {
        return DrivePaths.parentOf(dir);
    }

    /** Joins a directory and a child name; the root ({@code ""}) yields the bare name. */
    private static String join(final String dir, final String name) {
        return dir.isEmpty() ? name : dir + "/" + name;
    }

    /** What a face's bars read of this window, and what they do to it. */
    private final class Bars implements IFilesWindow {

        @Override
        public String place() {
            return placeName();
        }

        @Override
        public String path() {
            final String typed = typedPath();
            return typed.length() > 1 && typed.endsWith("/") ? typed.substring(0, typed.length() - 1) : typed;
        }

        @Override
        public List<Step> road() {
            final List<Step> out = new ArrayList<>();
            for (final Breadcrumbs.Crumb crumb : crumbs()) {
                out.add(new Step(crumb.label(), crumb.target()));
            }
            return out;
        }

        @Override
        public boolean canGoBack() {
            return !back.isEmpty();
        }

        @Override
        public boolean canGoForward() {
            return !forward.isEmpty();
        }

        @Override
        public void goBack() {
            FilesApp.this.goBack();
        }

        @Override
        public void goForward() {
            FilesApp.this.goForward();
        }

        @Override
        public void goUp() {
            FilesApp.this.goUp();
        }

        @Override
        public void goHome() {
            FilesApp.this.go(unixTree().homePath());
        }

        @Override
        public void go(final String folder) {
            FilesApp.this.go(folder);
        }

        @Override
        public void search() {
            toggleSearch();
        }

        @Override
        public boolean searching() {
            return searching;
        }

        @Override
        public void showIcons(final boolean icons) {
            FilesApp.this.showIcons(icons);
        }

        @Override
        public boolean icons() {
            return iconView;
        }

        @Override
        public void openMenu(final int x, final int y) {
            final boolean ro = readOnlyVolume() || atHome() || onNetwork();
            final List<ContextMenu.Item> items = new ArrayList<>(List.of(
                    item(FilesTexts.NEW_FOLDER_COMMAND, !ro, FilesApp.this::newFolder),
                    item(FilesTexts.PASTE, !clipboard.isEmpty() && !ro, FilesApp.this::paste),
                    item(FilesTexts.SELECT_ALL, !atHome(), FilesApp.this::selectAll),
                    ContextMenu.Item.separator()));
            items.addAll(viewItems());
            if (style == PanelStyle.KDE) {
                items.add(ContextMenu.Item.separator());
                items.add(item(FilesTexts.SPLIT, true, FilesApp.this::toggleSplit));
                items.add(item(FilesTexts.INFORMATION, true, () -> information = !information));
            }
            items.add(ContextMenu.Item.separator());
            items.add(item(FilesTexts.REFRESH, true, FilesApp.this::refresh));
            openContext(items, x, y);
        }

        @Override
        public void openRoad(final int x, final int y) {
            final List<ContextMenu.Item> items = new ArrayList<>();
            for (final Step step : this.road()) {
                items.add(new ContextMenu.Item(step.name(), true, () -> FilesApp.this.go(step.target())));
            }
            openContext(items, x, y);
        }

        @Override
        public void openNew(final int x, final int y) {
            openContext(newItems(readOnlyVolume() || atHome() || onNetwork()), x, y);
        }

        @Override
        public void openSort(final int x, final int y) {
            final List<ContextMenu.Item> items = new ArrayList<>(sortItems());
            items.add(ContextMenu.Item.separator());
            items.addAll(filterItems());
            openContext(items, x, y);
        }

        @Override
        public void openView(final int x, final int y) {
            final List<ContextMenu.Item> items = new ArrayList<>(viewItems());
            items.add(marked(FilesTexts.DETAILS_PANE, !asideAway, () -> asideAway = !asideAway));
            items.add(ContextMenu.Item.separator());
            items.add(item(FilesTexts.BACK_BUTTON, this.canGoBack(), this::goBack));
            items.add(item(FilesTexts.FORWARD, this.canGoForward(), this::goForward));
            items.add(item(FilesTexts.GO_UP, true, this::goUp));
            items.add(ContextMenu.Item.separator());
            items.add(item(FilesTexts.REFRESH, true, FilesApp.this::refresh));
            openContext(items, x, y);
        }

        @Override
        public boolean typingPath() {
            return addressEdit.visible();
        }

        @Override
        public boolean autopilot() {
            return asksAutopilot();
        }

        @Override
        public void ask() {
            final Row r = bandRows.size() > 1 ? null : selectedFileRow();
            askAbout(r == null ? dir : r.file().path(), r == null ? placeName() : r.name());
        }

        @Override
        public About about() {
            return aboutHere();
        }

        @Override
        public void typePath() {
            startAddressEdit();
        }

        @Override
        public String items() {
            return GameText.resolve(atHome() ? (homeHits.size() == 1 ? FileDialogTexts.ONE_ITEM
                    : FileDialogTexts.ITEMS).with(homeHits.size()) : itemsText());
        }

        @Override
        public String chosen() {
            if (atHome()) {
                return "";
            }
            final int count = bandRows.size() > 1 ? bandRows.size() : selected >= 0 && selected < rows.size() ? 1 : 0;
            if (count == 0) {
                return "";
            }
            if (count > 1) {
                return GameText.resolve(FilesTexts.SELECTED_MANY.with(count));
            }
            final Row row = rows.get(selected);
            final String named = GameText.resolve(FilesTexts.SELECTED_ONE.with(row.name()));
            return row.size().isEmpty() ? named : named + ", " + row.size();
        }

        @Override
        public String free() {
            return onNetwork() || onMedia() || diskMb <= 0L ? ""
                    : GameText.resolve(FilesTexts.ROOM_LEFT.with(DiskSpec.sizeLabel(freeMb)));
        }
    }

    /** The explorer's colours, as the palette above names them. */
    private record Colours(int dropTarget, int bandFill, int bandEdge, int propertiesDim, int ghost, int ghostInk,
                           int commandTop, int commandBottom) {
    }
}
