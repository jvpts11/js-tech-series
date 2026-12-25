/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.engine.EngineSwap;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.block.DataLinkNames;
import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.database.IndexWeight;
import dev.jstech.computers.gui.layout.NetworkEventLogLayout;
import dev.jstech.computers.gui.layout.NetworkLinksLayout;
import dev.jstech.computers.gui.layout.NetworkServicesLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.NetworkStatistics;
import dev.jstech.computers.operation.payload.ActiveOperationsPayload;
import dev.jstech.computers.operation.payload.CancelOperationPayload;
import dev.jstech.computers.operation.payload.NetworkEventsPayload;
import dev.jstech.computers.operation.payload.NetworkManagerPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NetworkServicesPayload;
import dev.jstech.computers.operation.payload.NodeLink;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.OperationsLogPayload;
import dev.jstech.computers.operation.payload.RequestNetworkEventsPayload;
import dev.jstech.computers.operation.payload.RequestNetworkManagerPayload;
import dev.jstech.computers.operation.payload.RequestNiOperationsPayload;
import dev.jstech.computers.operation.payload.SetOperationPriorityPayload;
import dev.jstech.computers.operation.payload.network.NetworkAddressingPayload;
import dev.jstech.computers.operation.payload.network.NetworkWirelessPayload;
import dev.jstech.computers.operation.payload.network.RenameNetworkPayload;
import dev.jstech.computers.operation.payload.network.RenameRefusedPayload;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.printer.PrintLayout;
import dev.jstech.computers.program.OperationPalette;
import dev.jstech.computers.wireless.WirelessStandard;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ColumnHeader;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Dropdown;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.ScrollBar;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.component.WaitBar;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.gui.layout.DesktopZ;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.Collections;
import java.util.LinkedHashMap;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * The Network Manager desktop app, exclusive to the Mainframe (the node that holds the network index).
 * It is a windowed task manager for the whole data network, with nine tabs: Devices (every node),
 * Processes (live Operations), Hardware (the network's compute and storage totals), Map (the topology),
 * Log (the recent Operations feed), Stats (the last game hour, day or 7 days by type, the day's peak and the
 * capacity used over 2 game hours), Services (the engine that plans the network's work and the other software the
 * Mainframe runs for it), Wireless (the network's Wi-Fi and its access points) and Addressing (the names and the
 * addresses of its machines). Nodes carry the computer's name and specs; a Map node shows a full tooltip on hover,
 * and a logged Operation opens a detail dialog with its sub-operations.
 *
 * <p>The tabs, the tables, the hardware readout, the scrollbars and the detail dialog are components; the
 * map is a canvas of its own, since its nodes are dragged, panned and zoomed rather than listed.
 */
@PaletteHolder
public final class NetworkManagerApp implements IDesktopApp {

    /** The window's title in English, which is also the key a test opens it by. */
    public static final String TITLE = NetworkManagerAppTexts.TITLE.english();

    /** How wide the bar for the wait for the network runs at most. */
    private static final int WAIT_W = 100;
    /* The network a manual's picture shows, its short id, its name and its Wi-Fi's password. */
    private static final String EXAMPLE_ID = "4f2a";
    private static final String EXAMPLE_NETWORK = "Workshop";
    private static final String EXAMPLE_PASSWORD = "tin-roof-7";
    private static final int TAB_DEVICES = 0;
    private static final int TAB_ADDRESSING = 1;
    private static final int TAB_PROCESSES = 2;
    private static final int TAB_HARDWARE = 3;
    private static final int TAB_MAP = 4;
    /* The window's state on the Map, and on a machine's parts, for a holographic monitor's volume. */
    private static final String HOLO_MAP = "map";
    private static final String HOLO_PARTS = "parts:";
    private static final int TAB_LOG = 5;
    private static final int TAB_STATS = 6;
    private static final int TAB_SERVICES = 7;
    private static final int TAB_WIRELESS = 8;
    private static final int STAT_ROW_H = 12;
    private static final long STATS_REFRESH_MS = 2_000L;
    /* The Stats tab's period buttons at their widest, and the least height its graph keeps. */
    private static final int STATS_PERIOD_W = 180;
    private static final int STATS_GRAPH_MIN_H = 24;

    private static final long OPS_REFRESH_MS = 1_000L;
    private static final int DEV_ROW_H = 12;
    private static final int LOG_ROW_H = 12;
    /* The Operations view's columns: the id and what it was after the time, the status and who asked at the right. */
    private static final int LOG_ID_X = 34;
    private static final int LOG_WHAT_X = 72;
    private static final int LOG_STATUS_W = 74;
    private static final int LOG_BY_W = 62;
    private static final int LOG_ID_CHARS = 4;
    /* The kinds the type filter offers, in the order the prompt lists them. */
    private static final byte[] LOG_TYPES = {OperationRecord.TYPE_SELECT, OperationRecord.TYPE_INSERT,
        OperationRecord.TYPE_UPDATE, OperationRecord.TYPE_DELETE, OperationRecord.TYPE_MOVE,
        OperationRecord.TYPE_CRAFT, OperationRecord.TYPE_COMPOSED, OperationRecord.TYPE_RUN,
        OperationRecord.TYPE_SEND, OperationRecord.TYPE_RECEIVE, OperationRecord.TYPE_FETCH, OperationRecord.TYPE_STORE,
        OperationRecord.TYPE_LOCK, OperationRecord.TYPE_UNLOCK,
        OperationRecord.TYPE_SAMPLE, OperationRecord.TYPE_TRAIN, OperationRecord.TYPE_INFER, OperationRecord.TYPE_LOAD,
        OperationRecord.TYPE_OPTIMIZE, OperationRecord.TYPE_CRACK,
        OperationRecord.TYPE_ANALYZE, OperationRecord.TYPE_REINDEX, OperationRecord.TYPE_VACUUM,
        OperationRecord.TYPE_MIGRATE, OperationRecord.TYPE_SCRUB, OperationRecord.TYPE_BACKUP,
        OperationRecord.TYPE_RESTORE, OperationRecord.TYPE_EXPORT, OperationRecord.TYPE_DROP};
    /** The width of the Print button under the log. */
    private static final int PRINT_W = 40;
    /** The manager's own id, whose name on the desktop its printouts say they came from. */
    private static final String PROGRAM = "jsc:network_manager";
    private static final int HW_ROW_H = 12;
    private static final int BAR_W = 3;
    private static final int DETAIL_W = 240;
    private static final int DETAIL_H = 150;
    /* The Rename network dialog, and the button that opens it at the end of the network's line. */
    private static final int RENAME_W = 200;
    private static final int RENAME_H = 96;
    private static final int RENAME_BUTTON_W = 52;
    private static final int RENAME_BUTTON_H = 11;
    private static final int DIALOG_BUTTON_W = 50;

    /** Each kind of machine's colour on the map, the states' colours, and the hover card's: app/network_manager. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/network_manager",
            new Colours(0xFF3A6AE0, 0xFF12A26F, 0xFF7B52C9, 0xFF1C9C9C, 0xFFD98A3A, 0xFFC94FB0, 0xFFA9B23C,
                    0xFF2EA043, 0xFFE0A020, 0xFFD1495B, 0xFF9FB4E6, 0xB0000000, 0xF00E0E12, 0xFFFFFFFF,
                    0xFFB7BCCB, 0x33E0A020, 0x664A90E2));

    private static final double MAP_ZOOM_MIN = 0.4;
    private static final double MAP_ZOOM_MAX = 2.5;
    /* The Index view's switch over the map, and the side panel its frames are told in. */
    private static final int INDEX_BUTTON_W = 44;
    private static final int INDEX_BUTTON_H = 12;
    private static final int INDEX_SIDE_W = 150;
    private static final int INDEX_ROW_H = 10;
    private static final int INDEX_VALUE_X = 52;
    private static final int MS_PER_TICK = 50;
    private static final int LETTER_A = 'a';

    private record NodeRect(int x, int y, int w, int h, NetworkNodeInfo node) {
        boolean contains(final double mx, final double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    /**
     * One line of the hardware readout: what it counts, and the count read live from the snapshot; a heading over the
     * lines after it when it has no count.
     */
    private record HardwareRow(TextKey key, @Nullable Supplier<String> value) {
    }

    /** One line of the detail dialog: what the stage or the source was, and how much went through it. */
    private record DetailRow(String left, String right, int color) {
    }

    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private NetworkManagerPayload data;
    private List<OperationRecord> activeOps = List.of();
    private List<OperationRecord> logNewestFirst = List.of();
    /* The Operations view's filters: the type (0 for every type), who asked (empty for anyone), the period. */
    private int logType;
    private String logBy = "";
    private int logPeriod = RequestNetworkEventsPayload.PERIOD_DAY;
    /* Who asked for the Operations in the log, as the machine filter offers them. */
    private List<String> logAskers = List.of();
    /** Whether the Log tab shows the network's events rather than its Operations. */
    private boolean showingEvents;
    private int tab;
    private final Every operationsRefresh = new Every(OPS_REFRESH_MS);
    private final Every statsRefresh = new Every(STATS_REFRESH_MS);
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;
    private int lastMouseX;
    private int lastMouseY;
    @Nullable
    private Font lastFont;
    @Nullable
    private OperationRecord detailOp;
    private List<DetailRow> detailRows = List.of();
    /* The node whose lost link the line under the Devices list tells, and where that line is; none when all are up. */
    @Nullable
    private NetworkNodeInfo lostShown;
    private int footerX;
    private int footerY;
    private int footerW;

    /*
     * Per-node drag offsets on the Map (kept only for this session, keyed by the node's short id), so the
     * player can pull crowded nodes apart. A node with no entry sits at its computed ring position.
     */
    private final Map<String, int[]> nodeOffsets = new HashMap<>();
    @Nullable
    private String draggingNode;
    private boolean panning;
    private double lastDragX;
    private double lastDragY;
    // Map view transform: pan (middle-drag) and zoom (wheel), so a large network can be explored.
    private int mapPanX;
    private int mapPanY;
    private double mapZoom = 1.0;
    private final List<NodeRect> mapNodes = new ArrayList<>();
    // The map's Index view: how the index lies on the frames, and the frame whose part the side panel tells.
    private boolean indexView;
    private String indexPicked = "";

    private static final ProgramWindows<NetworkManagerApp> WINDOWS = new ProgramWindows<>();
    /*
     * The Mainframes' last answers, by Mainframe: a window drawn on a monitor's face in the world shows its own's,
     * kept between two, rather than an empty window until somebody opens the screen.
     */
    private static final Map<IHostAddress, NetworkManagerPayload> SNAPSHOTS = kept();
    private static final Map<IHostAddress, NetworkServicesPayload> SERVICES = kept();
    /* How many Mainframes' answers are kept: more than a player ever has in sight. */
    private static final int KEPT = 64;
    /* When this window last asked from a monitor's face, and the services answer it last took. */
    private long faceAskedAt;
    /* Showing a manual's example, which asks the Mainframe nothing. */
    private boolean example;
    @Nullable
    private NetworkServicesPayload servicesTaken;

    // components
    private final Panel root = new Panel();
    private final TabStrip tabs;
    private final Label loadingLabel;
    /** The bar for the wait until the network answers, under the line that says it is loading. */
    private final WaitBar waiting;
    private final Label netLabel;
    /* The network's name, at the head of its line, and the button that names it. */
    private final Label nameLabel;
    private final Button renameButton;
    private final Button indexButton;
    private final ColumnHeader devColumns;
    /* The column names when the list is too narrow for the TYPE column. */
    private final ColumnHeader devColumnsNarrow;
    private final ListView<NetworkNodeInfo> devList;
    private final ProcessList processes;
    private final List<HardwareRow> hardwareRows = new ArrayList<>();
    private final ListView<HardwareRow> hwList;
    private final ScrollBar hwBar;
    private final MapCanvas map;
    /* The Map as the network's drawing: icons, rings, cables with traffic, groups; the Index view keeps the canvas. */
    private final NetworkMapView netMap;
    /* The machine a holographic monitor shows part by part, by node id, or null for the Map. */
    private @Nullable String holoParts;
    /* The Log tab's switch between the Operations and the network's events. */
    private final TabStrip logSwitch;
    private final NetworkEventLogView events;
    private final Label noLogLabel;
    private final ListView<OperationRecord> logList;
    private final Dropdown logTypeFilter;
    private Dropdown logByFilter;
    private final Dropdown logPeriodFilter;
    private final ColumnHeader logColumns;
    private final Label logCount;
    private final Button logPrint;
    private final PrintDialog printDialog;
    private final ScrollBar logBar;
    private final TabStrip statsPeriod;
    private final Label peakLabel;
    private final Label graphHeading;
    private final Label graphFrom;
    private final Label graphNow;
    /* The hours the Stats tab looks back: one, a day's or a week's. */
    private int statsHours = NetworkStatistics.HOUR;
    /* Where the capacity graph was laid out, for drawing it over the components. */
    private int graphX;
    private int graphY;
    private int graphW;
    private int graphH;
    private final Label noStatsLabel;
    private final ColumnHeader statsColumns;
    private final ListView<NetworkManagerPayload.TypeStat> statsList;
    private final Popup detailPopup;
    /* The Rename network dialog: what it asks, the name typed, OK and Cancel, and where its hint is drawn. */
    private final Popup renamePopup;
    private final Label renameLabel;
    private final TextField renameField;
    private final Button renameOk;
    private final Button renameCancel;
    private int hintX;
    private int hintY;
    private int hintW;
    /* Why the name last asked for was refused, shown in the dialog in place of its hint; null when it was not. */
    @Nullable
    private Text renameRefusal;
    private final Label detailType;
    private final Label detailName;
    private final Label detailAmount;
    private final Label detailSection;
    private final Label detailTiming;
    private final ListView<DetailRow> detailList;
    private final Button detailClose;
    private final Label detailPrioLabel;
    private final Button detailPrioDown;
    private final Label detailPrioValue;
    private final Button detailPrioUp;
    private final Button detailCancel;
    private final NetworkServicesView services;
    private final NetworkWirelessView wireless;
    private final NetworkAddressingView addressing;

    public NetworkManagerApp(final IHostAddress host, final IHostAddress monitorPos) {
        this.host = host;
        this.monitorPos = monitorPos;

        tabs = root.add(new TabStrip(words(NetworkManagerTexts.DEVICES, NetworkAddressingTexts.TAB,
                NetworkManagerTexts.PROCESSES, NetworkManagerTexts.HARDWARE, NetworkManagerTexts.MAP,
                NetworkManagerTexts.LOG, NetworkManagerTexts.STATS, NetworkServicesTexts.TAB, NetworkWirelessTexts.TAB))
                .fitToLabels(14).setOnSelect(this::selectTab));
        services = new NetworkServicesView(host);
        root.add(services.component());
        wireless = new NetworkWirelessView(host);
        root.add(wireless.component());
        addressing = new NetworkAddressingView(host);
        root.add(addressing.component());
        loadingLabel = root.add(new Label(GameText.resolve(NetworkManagerTexts.LOADING), Label.Tone.DIM));
        waiting = root.add(new WaitBar());
        nameLabel = root.add(new Label(this::networkName));
        netLabel = root.add(new Label(this::networkText, Label.Tone.DIM));
        renameButton = root.add(new Button(GameText.resolve(NetworkManagerTexts.RENAME), this::openRename));

        devColumns = root.add(new ColumnHeader(words(NetworkManagerTexts.NODE_COLUMN, NetworkManagerTexts.TYPE_COLUMN,
                NetworkLinkTexts.LINK_COLUMN, NetworkManagerTexts.STATUS_COLUMN, NetworkManagerTexts.UPTIME_COLUMN))
                .setSortable(false));
        devColumnsNarrow = root.add(new ColumnHeader(words(NetworkManagerTexts.NODE_COLUMN,
                NetworkLinkTexts.LINK_COLUMN, NetworkManagerTexts.STATUS_COLUMN, NetworkManagerTexts.UPTIME_COLUMN))
                .setSortable(false));
        devList = root.add(new ListView<NetworkNodeInfo>(this::nodes, DEV_ROW_H, this::renderDeviceRow));

        processes = root.add(new ProcessList().setOnPick(this::processPicked));

        hardwareRows.add(new HardwareRow(NetworkManagerTexts.ORCHESTRATION,
                () -> GameText.resolve(NetworkManagerTexts.PER_TICK.with(JsTechTheme.fmt(hardware().capacity())))));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.QUEUES, () -> String.valueOf(hardware().queues())));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.RAM_BUFFER, () -> GameText.resolve(
                NetworkManagerTexts.ITEM_EQUIVALENTS.with(JsTechTheme.fmt(hardware().ramBuffer())))));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.NETWORK_STORAGE, () -> GameText.resolve(
                NetworkManagerTexts.ITEMS.with(JsTechTheme.fmt(hardware().storageItems())))));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.NODES, null));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.MAINFRAMES,
                () -> countKind(NetworkNodeInfo.KIND_MAINFRAME)));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.SERVERS, () -> countKind(NetworkNodeInfo.KIND_SERVER)));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.SUBFRAMES,
                () -> countKind(NetworkNodeInfo.KIND_SUBFRAME)));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.SUPERCOMPUTERS,
                () -> countKind(NetworkNodeInfo.KIND_SUPERCOMPUTER)));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.SUPERCOMPUTER_NODES,
                () -> countKind(NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE)));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.CRAFTING_COMPUTERS,
                () -> countKind(NetworkNodeInfo.KIND_CRAFTING)));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.PERSONAL_COMPUTERS,
                () -> countKind(NetworkNodeInfo.KIND_PC)));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.CLUSTER_MANAGERS,
                () -> countKind(NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT)));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.ACCESS_POINTS,
                () -> countKind(NetworkNodeInfo.KIND_ACCESS_POINT)));
        hardwareRows.add(new HardwareRow(NetworkManagerTexts.PORTABLES, () -> countKind(NetworkNodeInfo.KIND_PDA,
                NetworkNodeInfo.KIND_SMARTPHONE, NetworkNodeInfo.KIND_TABLET)));
        hardwareRows.add(new HardwareRow(NetworkLinkTexts.LINKS, null));
        hardwareRows.add(new HardwareRow(NetworkLinkTexts.OPTICAL_LINKS, () -> GameText.resolve(
                NetworkLinkTexts.OPTICAL_VALUE.with(hardware().opticalUp() + hardware().opticalDown(),
                        hardware().opticalUp(), hardware().opticalDown()))));
        hardwareRows.add(new HardwareRow(NetworkLinkTexts.BACKBONE_ROW,
                () -> NetworkLinkDrawing.hardwareValue(hardware().backbone(), "")));
        hardwareRows.add(new HardwareRow(NetworkLinkTexts.SLOWEST,
                () -> NetworkLinkDrawing.hardwareValue(hardware().slowest(), hardware().slowestNode())));
        hwList = root.add(new ListView<HardwareRow>(() -> hardwareRows, HW_ROW_H, this::renderHardwareRow));
        hwBar = root.add(new ScrollBar(() -> Math.max(0, hardwareRows.size() - hwList.visibleRows()), hwList::scroll,
                v -> hwList.setScroll(v)));

        map = root.add(new MapCanvas());
        netMap = root.add(new NetworkMapView(new MapSource()));
        indexButton = root.add(new Button(GameText.resolve(NetworkManagerTexts.INDEX_VIEW), this::toggleIndexView));

        noLogLabel = root.add(new Label(GameText.resolve(NetworkManagerTexts.NO_LOG), Label.Tone.DIM));
        logList = root.add(new ListView<OperationRecord>(this::logRows, LOG_ROW_H, this::renderLogRow)
                .setOnClick(this::logClicked));
        logBar = root.add(new ScrollBar(() -> Math.max(0, logRows().size() - logList.visibleRows()), logList::scroll,
                v -> logList.setScroll(v)));
        // The Operations view's filters, as the events' have them: which kind, who asked, and how far back.
        final List<Supplier<String>> types = new ArrayList<>();
        types.add(() -> GameText.resolve(NetworkManagerTexts.ALL_TYPES));
        for (final byte type : LOG_TYPES) {
            types.add(() -> OperationPalette.labelFor(type));
        }
        logTypeFilter = root.add(new Dropdown(types, () -> logType, this::chooseLogType, shown -> shown));
        logByFilter = root.add(askerDropdown());
        logPeriodFilter = root.add(new Dropdown(List.of(word(NetworkEventLogTexts.LAST_HOUR),
                word(NetworkEventLogTexts.LAST_DAY), word(NetworkEventLogTexts.LAST_WEEK),
                word(NetworkEventLogTexts.ALL_KEPT)), () -> logPeriod, this::chooseLogPeriod, shown -> shown));
        logColumns = root.add(new ColumnHeader(words(NetworkEventLogTexts.TIME, NetworkManagerTexts.LOG_ID,
                NetworkManagerTexts.LOG_WHAT, NetworkManagerTexts.STATUS_COLUMN, NetworkManagerTexts.LOG_BY))
                .setSortable(false));
        logCount = root.add(new Label(this::logCountText, Label.Tone.DIM));
        printDialog = new PrintDialog(host, this);
        logPrint = root.add(new Button(GameText.resolve(PrintTexts.PRINT), this::printLog));
        logSwitch = root.add(new TabStrip(words(NetworkEventLogTexts.OPERATIONS, NetworkEventLogTexts.EVENTS))
                .fitToLabels(10).setOnSelect(this::selectLogView));
        events = new NetworkEventLogView(host, this, printDialog, () -> ActiveDesktop.windowName(PROGRAM));
        root.add(events.component());

        // The periods, named as the event log names them.
        statsPeriod = root.add(new TabStrip(words(NetworkEventLogTexts.LAST_HOUR, NetworkEventLogTexts.LAST_DAY,
                NetworkEventLogTexts.LAST_WEEK)).fitToLabels(10).setOnSelect(this::selectStatsPeriod));
        peakLabel = root.add(new Label(this::peakText, Label.Tone.DIM));
        graphHeading = root.add(new Label(GameText.resolve(NetworkManagerTexts.CAPACITY_GRAPH), Label.Tone.DIM));
        graphFrom = root.add(new Label(GameText.resolve(NetworkManagerTexts.GRAPH_FROM), Label.Tone.DIM));
        graphNow = root.add(new Label(GameText.resolve(NetworkManagerTexts.GRAPH_NOW), Label.Tone.DIM)
                .setAlign(Label.Align.RIGHT));
        noStatsLabel = root.add(new Label(GameText.resolve(NetworkManagerTexts.NO_STATS), Label.Tone.DIM));
        statsColumns = root.add(new ColumnHeader(words(NetworkManagerTexts.TYPE_COLUMN,
                NetworkManagerTexts.OPS_PER_HOUR, NetworkManagerTexts.WAIT, NetworkManagerTexts.RUN,
                NetworkManagerTexts.FAIL)).setSortable(false));
        statsList = root.add(new ListView<NetworkManagerPayload.TypeStat>(this::statRows, STAT_ROW_H, this::renderStatRow));

        renamePopup = new RenamePopup().setLayouter(this::layoutRename);
        renameLabel = renamePopup.add(new Label(GameText.resolve(NetworkManagerTexts.RENAME_LABEL)));
        renameField = renamePopup.add(new TextField(NetworkNames.MOST));
        renameOk = renamePopup.add(new Button(GameText.resolve(NetworkManagerTexts.OK), this::applyRename)
                .setPrimary(true));
        renameCancel = renamePopup.add(new Button(GameText.resolve(NetworkManagerTexts.CANCEL), renamePopup::close));

        detailPopup = new Popup("", DETAIL_W, DETAIL_H).setDim(colours().detailDim())
                .setLayouter(this::layoutDetail);
        detailType = detailPopup.add(new Label(() -> detailOp == null ? "" : OperationPalette.labelFor(detailOp.type()))
                .setColor(() -> detailOp == null ? 0 : OperationPalette.colorFor(detailOp.type())));
        detailName = detailPopup.add(new Label(() -> detailOp == null ? "" : detailOp.name().getString()));
        detailAmount = detailPopup.add(new Label(this::detailAmountText)
                .setColor(() -> detailOp == null ? 0 : statusColor(detailOp.status())));
        detailSection = detailPopup.add(new Label(this::detailSectionText, Label.Tone.DIM)
                .setColor(() -> detailOp != null && detailOp.cause().isPresent() ? colours().bad() : 0));
        detailTiming = detailPopup.add(new Label(this::detailTimingText, Label.Tone.DIM).setAlign(Label.Align.RIGHT));
        detailList = detailPopup.add(new ListView<DetailRow>(() -> detailRows, 10, this::renderDetailRow));
        detailClose = detailPopup.add(new Button(GameText.resolve(NetworkManagerTexts.CLOSE), detailPopup::close));
        // A live Operation can be re-prioritised from its detail; a logged one only shows the level it ran at.
        detailPrioLabel = detailPopup.add(new Label(GameText.resolve(NetworkManagerTexts.PRIORITY), Label.Tone.DIM));
        detailPrioDown = detailPopup.add(new Button("<", () -> stepDetailPriority(-1)));
        detailPrioValue = detailPopup.add(new Label(() -> detailOp == null ? ""
                : GameText.resolve(detailOp.priority().text())).setAlign(Label.Align.CENTER));
        detailPrioUp = detailPopup.add(new Button(">", () -> stepDetailPriority(1)));
        detailCancel = detailPopup.add(new Button(GameText.resolve(NetworkManagerTexts.CANCEL), this::cancelDetail));

        WINDOWS.ask(host, this, new RequestNetworkManagerPayload(host));
        requestOps();
    }

    /** Hands a network snapshot to the windows of its Mainframe, and keeps it for the faces showing one. */
    public static void accept(final NetworkManagerPayload payload) {
        SNAPSHOTS.put(payload.hostPos(), payload);
        WINDOWS.each(payload.hostPos(), window -> window.data = payload);
    }

    /** Hands what the Services tab shows to the windows of that Mainframe, and keeps it for the faces. */
    public static void acceptServices(final NetworkServicesPayload payload) {
        SERVICES.put(payload.hostPos(), payload);
        WINDOWS.each(payload.hostPos(), window -> {
            window.services.accept(payload);
            window.servicesTaken = payload;
        });
    }

    /** Forgets every Mainframe's answers, as a world is left. */
    public static void forget() {
        SNAPSHOTS.clear();
        SERVICES.clear();
    }

    /** Hands what the Wireless tab shows to the windows of its Mainframe. */
    public static void acceptWireless(final NetworkWirelessPayload payload) {
        WINDOWS.each(payload.hostPos(), window -> window.wireless.accept(payload));
    }

    /** Opens the Rename network dialog again on a name the server refused, in the window that asked for it. */
    public static void acceptRenameRefused(final RenameRefusedPayload payload) {
        final NetworkManagerApp window = WINDOWS.asker(payload.hostPos());
        if (window != null) {
            window.reopenRename(payload.name(), payload.reason());
        }
    }

    /** Hands what the Addressing tab shows to the windows of its Mainframe. */
    public static void acceptAddressing(final NetworkAddressingPayload payload) {
        WINDOWS.each(payload.hostPos(), window -> window.addressing.accept(payload));
    }

    /** Whether the Addressing tab has heard from the Mainframe; for tests. */
    public boolean addressingReady() {
        return addressing.hasState();
    }

    /** How many computers the Addressing tab lists; for tests. */
    public int addressingRows() {
        return addressing.rows();
    }

    /** Shows the Addressing tab's DNS page, or its Addresses page; for tests. */
    public void addressingPage(final boolean dns) {
        addressing.page(dns);
    }

    /** Shows the Addressing tab's Port forwarding page; for tests. */
    public void addressingPorts() {
        addressing.showPorts();
    }

    /** The port forwarding rules the Addressing tab shows, each as "name outside protocol inside on"; for tests. */
    public List<String> forwardingRules() {
        final NetworkAddressingPayload data = addressing.data();
        if (data == null) {
            return List.of();
        }
        final List<String> out = new ArrayList<>();
        for (final NetworkAddressingPayload.Rule rule : data.rules()) {
            out.add(rule.name() + " " + rule.outside() + " " + rule.protocol() + " " + rule.inside() + ":"
                    + rule.insidePort() + " " + rule.on());
        }
        return out;
    }

    /** Why the last thing done on the Addressing tab was refused, empty when it was not; for tests. */
    public String addressingNotice() {
        return GameText.resolve(addressing.notice());
    }

    /**
     * The centre of a button or field of the Port forwarding page ({@code add}, {@code name}, {@code outside},
     * {@code inside}, {@code insidePort}, {@code protocol}, {@code ok}, {@code remove}), or null while it is hidden.
     */
    @Nullable
    public int[] portsPartCenter(final String part) {
        final UiComponent found = addressing.ports().part(part);
        return found == null || !found.visible() ? null : found.center();
    }

    /** The centre of the Port forwarding page's rule {@code index}, from the last frame drawn; for tests. */
    public int[] forwardingRulePoint(final int index) {
        return addressing.rulePoint(index);
    }

    /** What the window's line says after the network's name; for tests. */
    public String networkLine() {
        return networkText();
    }

    /** Shows the Addressing tab's Certificates page; for tests. */
    public void addressingCertificates() {
        addressing.showCertificates();
    }

    /** The certificates the Certificates page lists, each as "name expires state"; for tests. */
    public List<String> certificates() {
        final NetworkAddressingPayload data = addressing.data();
        if (data == null) {
            return List.of();
        }
        final List<String> out = new ArrayList<>();
        for (final NetworkAddressingPayload.Cert cert : data.certificates()) {
            out.add(cert.forName() + " " + cert.expires() + " " + cert.state());
        }
        return out;
    }

    /** The name of the network's certificate authority, empty while it runs none; for tests. */
    public String certificateAuthority() {
        final NetworkAddressingPayload data = addressing.data();
        return data == null ? "" : data.authority().name();
    }

    /**
     * The centre of a button, field or choice of the Certificates page or its dialogs ({@code authority},
     * {@code issue}, {@code renew}, {@code revoke}, {@code for}, {@code also}, {@code issueOk}, {@code picker},
     * {@code setUp}), or null while it is hidden.
     */
    @Nullable
    public int[] certificatesPartCenter(final String part) {
        final UiComponent found = addressing.certificates().part(part);
        return found == null || !found.visible() ? null : found.center();
    }

    /** The centre of length {@code index} of the Issue dialog: 90 days, 365 days, no limit; for tests. */
    public int[] certificateValidityPoint(final int index) {
        return addressing.certificates().validityPoint(index);
    }

    /** The names the Set up dialog's list offers; for tests. */
    public List<String> certificateServers() {
        return addressing.certificates().serverNames();
    }

    /** The centre of the server called {@code name} in the Set up dialog's open list, or null; for tests. */
    @Nullable
    public int[] certificateServerPoint(final String name) {
        return addressing.certificates().pickerRow(name);
    }

    /** The centre of the Certificates page's certificate {@code index}, from the last frame drawn; for tests. */
    public int[] certificatePoint(final int index) {
        return addressing.certificatePoint(index);
    }
    /** Where the Wireless tab's {@code "name"} field, {@code "password"} field or {@code "apply"} stands; for tests. */
    public int[] wirelessPoint(final String what) {
        return wireless.point(what);
    }

    /** Whether the Wireless tab has heard from the Mainframe; for tests. */
    public boolean wirelessReady() {
        return wireless.hasState();
    }

    /**
     * {@code wireless}: the Wireless tab of a network whose Wi-Fi asks its password, with three access points, one of
     * an older era and one with nobody on it, as a manual pictures it.
     */
    @Override
    public void showExample(final String example) {
        if (!"wireless".equals(example) && !"services".equals(example)) {
            return;
        }
        this.example = true;
        data = new NetworkManagerPayload(host, EXAMPLE_ID, EXAMPLE_NETWORK, List.of(),
                NetworkManagerPayload.Hardware.EMPTY, NetworkManagerPayload.Statistics.EMPTY);
        if ("services".equals(example)) {
            // {@code services}: the Services tab, the IQL Server planning the network's work on its Mainframe.
            tab = TAB_SERVICES;
            services.accept(ServicesExample.of(host));
            return;
        }
        tab = TAB_WIRELESS;
        wireless.accept(new NetworkWirelessPayload(host, EXAMPLE_NETWORK, EXAMPLE_PASSWORD, true, List.of(
                examplePoint("AP-7f3a", new BlockPos(118, 74, -36), WirelessStandard.STANDARD, 3),
                examplePoint("AP-c21e", new BlockPos(96, 74, -22), WirelessStandard.STANDARD, 1),
                examplePoint("AP-90bd", new BlockPos(147, 71, -45), WirelessStandard.TRANSITION, 0))));
    }

    /** Whether the Services tab has heard from the Mainframe; for tests. */
    public boolean servicesReady() {
        return services.hasState();
    }

    /** The state of the engine on the Services tab's card, one of {@link NetworkServicesPayload}'s; for tests. */
    public byte servicesEngineState() {
        return services.engineState();
    }

    /** The step a replacement of the engine is on, or {@code null}; for tests. */
    @Nullable
    public EngineSwap.Step servicesReplacementStep() {
        return services.replacementStep();
    }

    public boolean servicesChooserOpen() {
        return services.chooserOpen();
    }

    public boolean servicesProgressOpen() {
        return services.progressOpen();
    }

    /**
     * The centre of a tab by its name ({@code devices}, {@code addressing}, {@code processes}, {@code hardware},
     * {@code map}, {@code log}, {@code stats}, {@code wireless}, {@code services}); for tests.
     */
    public int[] tabPoint(final String which) {
        return tabs.tabCenter(tabIndex(which));
    }

    /**
     * Opens a tab and brings it into the strip's view, as choosing it does: the tabs scroll when they are too many for
     * the window, as a Frames tab control's do, so a tab past the arrows is reached through them; for tests.
     */
    public void revealTab(final String which) {
        final int index = tabIndex(which);
        tabs.setSelected(index);
        selectTab(index);
    }

    private static int tabIndex(final String which) {
        return switch (which) {
            case "processes" -> TAB_PROCESSES;
            case "hardware" -> TAB_HARDWARE;
            case "map" -> TAB_MAP;
            case "log" -> TAB_LOG;
            case "stats" -> TAB_STATS;
            case "wireless" -> TAB_WIRELESS;
            case "services" -> TAB_SERVICES;
            case "addressing" -> TAB_ADDRESSING;
            default -> TAB_DEVICES;
        };
    }

    /** The Operations in flight the Processes tab lists now; for tests. */
    public List<OperationRecord> processesShown() {
        return processes.operations();
    }

    /** The middle of the Processes tab's row {@code index}; for tests. */
    public int[] processRowPoint(final int index) {
        return processes.rowCenter(index);
    }

    /** Whether an Operation's detail is open; for tests. */
    public boolean detailOpen() {
        return detailPopup.isOpen();
    }

    /** The centre of the detail's Cancel, shown for an Operation still in flight; for tests. */
    public int[] detailCancelPoint() {
        return detailCancel.center();
    }

    /** The Operations the Log tab lists now through its filters, newest first; for tests. */
    public List<OperationRecord> logShown() {
        return logRows();
    }

    /** The nodes as the window has them, with their links; for tests. */
    public List<NetworkNodeInfo> nodesShown() {
        return nodes();
    }

    /** The centre of a node's box on the Map as last drawn, by its short id, or null; for tests. */
    @Nullable
    public int[] mapNodePoint(final String id) {
        for (final NodeRect r : mapNodes) {
            if (r.node().id().equals(id)) {
                return new int[] {r.x() + r.w() / 2, r.y() + r.h() / 2};
            }
        }
        return null;
    }

    /** The centre of one of the card's buttons ({@code stop}, {@code start}, {@code replace}); for tests. */
    public int[] servicesButtonPoint(final String which) {
        return services.buttonPoint(which);
    }

    /** The centre of the dialog's line for an engine, by its package; for tests. */
    public int[] servicesOptionPoint(final String program) {
        return services.optionPoint(program);
    }

    /** The centre of the dialog's Replace or Start button; for tests. */
    public int[] servicesConfirmPoint() {
        return services.confirmPoint();
    }

    /** Hands the live in-flight Operations (and craft-slot capacity) to the windows of that Mainframe. */
    public static void acceptActiveOps(final ActiveOperationsPayload payload) {
        WINDOWS.each(payload.host(), window -> {
            window.activeOps = payload.operations();
            window.processes.show(payload.operations(), payload.scSlotsUsed(), payload.scSlotsTotal());
            window.refreshLiveDetail();
        });
    }

    /** Keeps an open detail of a live Operation current with the latest snapshot (progress, status, level). */
    private void refreshLiveDetail() {
        if (detailOp == null || !detailOp.hasId() || !detailPopup.isOpen()) {
            return;
        }
        for (final OperationRecord op : activeOps) {
            if (op.id().equals(detailOp.id())) {
                showDetail(op);
                return;
            }
        }
    }

    /**
     * Hands what the network's event log shows to the window that asked: an answer may say only that nothing changed
     * since what that window has, which says nothing to another.
     */
    public static void acceptEvents(final NetworkEventsPayload payload) {
        final NetworkManagerApp window = WINDOWS.asker(payload.hostPos());
        if (window != null) {
            window.events.accept(payload);
        }
    }

    /** The network's events the Log tab shows now, newest first; for tests. */
    public List<NetworkEventsPayload.Row> eventRows() {
        return events.rows();
    }

    /** Whether the server has answered what the event log shows; for tests. */
    public boolean eventsAnswered() {
        return events.answered();
    }

    /** The centre of the Log tab's switch to the Operations or to the events; for tests. */
    public int[] logViewPoint(final boolean showEvents) {
        return logSwitch.tabCenter(showEvents ? 1 : 0);
    }

    /** The centre of the events' Export; for tests. */
    public int[] exportPoint() {
        return events.exportPoint();
    }

    /** Shows only the events of {@code level}, or every level for null; for tests. */
    public void showEventLevel(@Nullable final EventLevel level) {
        events.showLevel(level);
    }

    /** The events as Export writes them; for tests. */
    public String exportText() {
        return events.exportText();
    }

    /** The system's file dialog the events' Export opens; for tests. */
    public FileDialog exportDialog() {
        return events.exportDialog();
    }

    /** Where the events were last exported to, or null before any; for tests. */
    @Nullable
    public String exportedPath() {
        return events.exportedPath();
    }

    /** Hands the recent Operations log to its windows; it arrives newest-first, as the Mainframe keeps it. */
    public static void acceptOpsLog(final OperationsLogPayload payload) {
        WINDOWS.each(payload.host(), window -> {
            window.logNewestFirst = payload.operations();
            window.refreshAskers();
        });
    }

    /*
     * The machine filter offers whoever asked for an Operation in the log; rebuilt only when that changes, and never
     * while its list is open, which would shut it under the player's pointer: the next log after it closes does it.
     */
    private void refreshAskers() {
        if (logByFilter.isOpen()) {
            return;
        }
        final List<String> askers = new ArrayList<>();
        for (final OperationRecord op : logNewestFirst) {
            final String asker = askerOf(op);
            if (!asker.isEmpty() && !askers.contains(asker)) {
                askers.add(asker);
            }
        }
        Collections.sort(askers);
        if (!askers.equals(logAskers)) {
            logAskers = List.copyOf(askers);
            root.remove(logByFilter);
            logByFilter = root.add(askerDropdown());
            // An asker gone from the log is no filter: the list goes back to everyone, as its label reads.
            if (!logBy.isEmpty() && !logAskers.contains(logBy)) {
                logBy = "";
                logList.setScroll(0);
            }
        }
    }

    private void requestOps() {
        PacketDistributor.sendToServer(new RequestNiOperationsPayload(host, monitorPos));
    }

    /*
     * On a monitor's face in the world: what the Mainframe last said of its network and its services, asked again now
     * and then from near enough; a manual's example stays as it was made.
     */
    private void showOnFace() {
        if (example) {
            return;
        }
        final NetworkManagerPayload last = SNAPSHOTS.get(host);
        if (last != null) {
            data = last;
        }
        final NetworkServicesPayload served = SERVICES.get(host);
        if (served != null && served != servicesTaken) {
            services.accept(served);
            servicesTaken = served;
        }
        if (FaceReach.due(host, faceAskedAt, Util.getMillis(), 0L)) {
            faceAskedAt = Util.getMillis();
            PacketDistributor.sendToServer(new RequestNetworkManagerPayload(host));
            services.request();
        }
    }

    /* A map of the last answers by Mainframe, letting go of the one least lately read past {@link #KEPT}. */
    private static <V> Map<IHostAddress, V> kept() {
        return HostMemory.ofLatest(KEPT, gone -> {
        });
    }

    @Override
    public void onRestored() {
        WINDOWS.ask(host, this, new RequestNetworkManagerPayload(host));
        requestOps();
    }

    @Override
    public String title() {
        return GameText.resolve(NetworkManagerAppTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return NetworkServicesLayout.DEFAULT_W;
    }

    @Override
    public int defaultHeight() {
        return NetworkServicesLayout.DEFAULT_H;
    }

    @Override
    public int minWidth() {
        return NetworkServicesLayout.MIN_W;
    }

    @Override
    public int minHeight() {
        return 150;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    // state readers

    private List<NetworkNodeInfo> nodes() {
        return data == null ? List.of() : data.nodes();
    }

    /* The map's Index view on or off, its switch lit while it is on. */
    private void toggleIndexView() {
        indexView = !indexView;
        indexButton.setPrimary(indexView);
    }

    /* The frames the index lies on, by their node as the map names it. */
    private Map<String, NetworkManagerPayload.IndexFrame> indexFrames() {
        final Map<String, NetworkManagerPayload.IndexFrame> out = new LinkedHashMap<>();
        if (data != null) {
            for (final NetworkManagerPayload.IndexFrame frame : data.index()) {
                out.put(frame.node(), frame);
            }
        }
        return out;
    }

    /* The frame the side panel tells: the one picked on the map, else the first Subframe. */
    private NetworkManagerPayload.IndexFrame pickedFrame(final Map<String, NetworkManagerPayload.IndexFrame> frames) {
        final NetworkManagerPayload.IndexFrame picked = frames.get(indexPicked);
        if (picked != null) {
            return picked;
        }
        for (final NetworkManagerPayload.IndexFrame frame : frames.values()) {
            if (frame.hopTicks() > 0) {
                return frame;
            }
        }
        return frames.values().iterator().next();
    }

    /* A frame's name as the map shows its node. */
    private String frameName(final NetworkManagerPayload.IndexFrame frame) {
        for (final NetworkNodeInfo node : nodes()) {
            if (node.id().equals(frame.node())) {
                return node.displayName();
            }
        }
        return frame.node();
    }

    /* The hop of the slowest cable among the frames: the one the panel warns of. */
    private int slowestHop() {
        int slowest = 0;
        for (final NetworkManagerPayload.IndexFrame frame : indexFrames().values()) {
            slowest = Math.max(slowest, frame.hopTicks());
        }
        return Math.max(slowest, IndexWeight.SLOW_HOP);
    }

    private static String linkName(final NetworkManagerPayload.IndexFrame frame) {
        final DataLink link = DataLink.byName(frame.link());
        return GameText.resolve(link == null ? NetworkManagerTexts.INDEX_CABLE : DataLinkNames.of(link));
    }

    private static String letter(final int index) {
        return String.valueOf((char) (LETTER_A + Math.max(0, Math.min(25, index))));
    }

    private static String bytes(final long value) {
        return UnitFormatter.forCurrentLocale().compact(value, Unit.BYTES);
    }

    private NetworkManagerPayload.Hardware hardware() {
        return data == null ? NetworkManagerPayload.Hardware.EMPTY : data.hardware();
    }

    private NetworkManagerPayload.Statistics statistics() {
        return data == null ? NetworkManagerPayload.Statistics.EMPTY : data.statistics();
    }

    private List<NetworkManagerPayload.TypeStat> statRows() {
        return statistics().of(statsHours);
    }

    private void selectStatsPeriod(final int index) {
        statsHours = index == 0 ? NetworkStatistics.HOUR : index == 1 ? NetworkStatistics.DAY : NetworkStatistics.WEEK;
        statsList.setScroll(0);
    }

    /* The day's peak and the time of day it was reached, as the desktop's clock tells it. */
    private String peakText() {
        final NetworkManagerPayload.Statistics stats = statistics();
        if (stats.peakToday() <= 0) {
            return GameText.resolve(NetworkManagerTexts.NO_PEAK);
        }
        final Minecraft mc = Minecraft.getInstance();
        final long dayTime = mc.level == null ? 0L
                : mc.level.getDayTime() - (mc.level.getGameTime() - stats.peakAt());
        return GameText.resolve(NetworkManagerTexts.PEAK_TODAY.with(stats.peakToday(),
                String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(dayTime), GameCalendar.minuteOf(dayTime))));
    }

    /* Ticks as seconds, with a tenth below ten: "0.2 s", "24 s". */
    private static String secondsLabel(final long ticks) {
        final double seconds = ticks / 20.0;
        return GameText.resolve(NetworkManagerTexts.STAT_SECONDS.with(seconds >= 10.0
                ? Long.toString(Math.round(seconds)) : String.format(Locale.ROOT, "%.1f", seconds)));
    }

    /* How many an hour, with a tenth below ten: "412", "0.5". */
    private String perHourLabel(final int count) {
        final double perHour = (double) count / statsHours;
        return perHour >= 10.0 || perHour == Math.rint(perHour) ? JsTechTheme.fmt(Math.round(perHour))
                : String.format(Locale.ROOT, "%.1f", perHour);
    }

    /** Ticks as a short duration: whole seconds past a minute's worth, else ticks. */
    private static String ticksLabel(final long ticks) {
        return GameText.resolve(ticks >= 1200 ? NetworkManagerTexts.SECONDS.with(ticks / 20)
                : NetworkManagerTexts.TICKS.with(ticks));
    }

    /* The rest of the network's line: its id and how many nodes, after its name where it has one. */
    private String networkText() {
        if (data == null) {
            return "";
        }
        // The Wireless tab counts the network's access points; every other tab its nodes.
        final boolean points = tab == TAB_WIRELESS;
        final int count = points ? wireless.points() : data.nodes().size() - lostCount();
        // The Certificates page names the server its authority runs on instead.
        final String certificates = tab == TAB_ADDRESSING && !data.networkName().isEmpty()
                ? addressing.headerLine(data.networkId()) : "";
        if (!certificates.isEmpty()) {
            return certificates;
        }
        if (!data.networkName().isEmpty()) {
            return GameText.resolve((points ? NetworkWirelessTexts.NAMED_LINE : NetworkManagerTexts.NAMED_LINE)
                    .with(data.networkId(), count));
        }
        return GameText.resolve((points ? NetworkWirelessTexts.NETWORK_LINE : NetworkManagerTexts.NETWORK_LINE)
                .with(data.networkId().isEmpty() ? NetworkManagerTexts.NO_NETWORK.text()
                        : Text.literal(data.networkId()), count));
    }

    /* The name its players gave the network, at the head of its line; empty for none. */
    private String networkName() {
        return data == null ? "" : data.networkName();
    }

    /* Opens the Rename network dialog with the network's name in it, all of it selected to be typed over. */
    private void openRename() {
        if (data == null || data.networkId().isEmpty()) {
            return;
        }
        renameRefusal = null;
        renameField.set(data.networkName());
        renamePopup.open();
        renamePopup.placeIn(lastX, lastY, lastW, lastH);
        renamePopup.focus(renameField);
        renameField.selectAll();
    }

    /* Opens the dialog again on the name the server refused, saying why, for another to be typed. */
    private void reopenRename(final String name, final Text reason) {
        renameRefusal = reason;
        renameField.set(name);
        renamePopup.open();
        renamePopup.placeIn(lastX, lastY, lastW, lastH);
        renamePopup.focus(renameField);
        renameField.selectAll();
    }

    /* Names the network as typed; an empty name takes its name away. */
    private void applyRename() {
        WINDOWS.ask(host, this, new RenameNetworkPayload(host, NetworkNames.clean(renameField.edit())));
        renamePopup.close();
    }

    private void layoutRename(final Popup p) {
        final int cy = p.contentTop();
        renameLabel.setBounds(p.x() + 6, cy + 2, p.width() - 12, 8);
        renameField.setBounds(p.x() + 6, cy + 12, p.width() - 12, 12);
        hintX = p.x() + 6;
        hintY = cy + 28;
        hintW = p.width() - 12;
        final int by = p.bottom() - RENAME_BUTTON_H - 5;
        renameCancel.setBounds(p.right() - 6 - DIALOG_BUTTON_W, by, DIALOG_BUTTON_W, RENAME_BUTTON_H);
        renameOk.setBounds(p.right() - 6 - DIALOG_BUTTON_W * 2 - 4, by, DIALOG_BUTTON_W, RENAME_BUTTON_H);
    }

    /* The dialog's hint, wrapped to its width, under the name typed; why a name was refused in its place. */
    private void renderRenameHint(final GuiGraphics g, final Font font) {
        int lineY = hintY;
        final boolean refused = renameRefusal != null;
        final String said = refused ? GameText.resolve(renameRefusal)
                : GameText.resolve(NetworkManagerTexts.RENAME_HINT);
        for (final FormattedText line : font.getSplitter().splitLines(said, hintW, Style.EMPTY)) {
            Draw.text(g, font, line.getString(), hintX, lineY, refused ? PALETTE.get().bad() : skin.dim(),
                    skin.windowBg());
            lineY += font.lineHeight;
        }
    }

    /** The Rename network dialog: Enter names the network, as OK does. */
    private final class RenamePopup extends Popup {

        RenamePopup() {
            super(GameText.resolve(NetworkManagerTexts.RENAME_TITLE), RENAME_W, RENAME_H);
        }

        @Override
        public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                applyRename();
                return true;
            }
            return super.keyPressed(key, scanCode, modifiers);
        }
    }

    /* The words for those keys, in the player's language. */
    private static List<String> words(final TextKey... keys) {
        final List<String> out = new ArrayList<>(keys.length);
        for (final TextKey key : keys) {
            out.add(GameText.resolve(key));
        }
        return out;
    }

    private static Supplier<String> word(final TextKey key) {
        return () -> GameText.resolve(key);
    }

    /*
     * How long a machine has been up, in days and hours of the game: "2d 04h", the days alone when that is too wide
     * for its column; two dashes for one that is not up.
     */
    private static String uptimeLabel(final Font font, final long ticks) {
        if (ticks <= 0L) {
            return "--";
        }
        final long hours = ticks / GameCalendar.HOUR_TICKS;
        final String full = GameText.resolve(NetworkManagerTexts.UPTIME.with(hours / 24L,
                String.format(Locale.ROOT, "%02d", hours % 24L)));
        return font.width(full) <= NetworkLinksLayout.UPTIME_W ? full
                : GameText.resolve(NetworkManagerTexts.UPTIME_DAYS.with(hours / 24L));
    }

    /* The Operations the log shows through its filters, newest first; one written before the log kept the time only
     * under All kept. */
    private List<OperationRecord> logRows() {
        final Minecraft mc = Minecraft.getInstance();
        final long now = mc.level == null ? 0L : mc.level.getGameTime();
        final long reach = RequestNetworkEventsPayload.ticksOf((byte) logPeriod);
        final List<OperationRecord> out = new ArrayList<>();
        for (final OperationRecord op : logNewestFirst) {
            final boolean typeFits = logType == 0 || op.type() == LOG_TYPES[logType - 1];
            final boolean askerFits = logBy.isEmpty() || logBy.equals(askerOf(op));
            final boolean timeFits = logPeriod == RequestNetworkEventsPayload.PERIOD_ALL
                    || op.settledAt() != 0L && now - op.settledAt() <= reach;
            if (typeFits && askerFits && timeFits) {
                out.add(op);
            }
        }
        return out;
    }

    /* Who asked for an Operation: the name its asker gave, or the machine another mod's Operation ran on. */
    private static String askerOf(final OperationRecord op) {
        return op.by().isEmpty() ? op.machine() : op.by();
    }

    private void chooseLogType(final int index) {
        logType = index;
        logList.setScroll(0);
    }

    private void chooseLogPeriod(final int index) {
        logPeriod = index;
        logList.setScroll(0);
    }

    private Dropdown askerDropdown() {
        final List<Supplier<String>> options = new ArrayList<>();
        options.add(word(NetworkEventLogTexts.ALL_MACHINES));
        for (final String asker : logAskers) {
            options.add(() -> asker);
        }
        return new Dropdown(options, () -> logBy.isEmpty() ? 0 : logAskers.indexOf(logBy) + 1, index -> {
            logBy = index <= 0 || index > logAskers.size() ? "" : logAskers.get(index - 1);
            logList.setScroll(0);
        }, shown -> shown);
    }

    /* How many the filters show, and over which period. */
    private String logCountText() {
        final int count = logRows().size();
        final Text period = (logPeriod == RequestNetworkEventsPayload.PERIOD_HOUR ? NetworkManagerTexts.IN_LAST_HOUR
                : logPeriod == RequestNetworkEventsPayload.PERIOD_DAY ? NetworkManagerTexts.IN_LAST_DAY
                : logPeriod == RequestNetworkEventsPayload.PERIOD_WEEK ? NetworkManagerTexts.IN_LAST_WEEK
                : NetworkManagerTexts.IN_LOG).text();
        return GameText.resolve(count == 1 ? NetworkManagerTexts.LOG_ONE.with(period)
                : NetworkManagerTexts.LOG_MANY.with(JsTechTheme.fmt(count), period));
    }

    /* When an Operation was written down: the time today, the day before that, nothing for one not stamped. */
    private static String logTimeOf(final OperationRecord op) {
        if (op.settledAt() == 0L) {
            return "--";
        }
        final Minecraft mc = Minecraft.getInstance();
        final long today = mc.level == null ? -1L : GameCalendar.day(mc.level.getDayTime());
        final long day = GameCalendar.day(op.settledDayTime());
        return day == today ? String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(op.settledDayTime()),
                GameCalendar.minuteOf(op.settledDayTime())) : GameText.resolve(NetworkEventLogTexts.DAY.with(day));
    }

    /* An Operation's short id, as the log names it: "#4f3a"; none for an instant one. */
    private static String logIdOf(final OperationRecord op) {
        return op.hasId() ? "#" + op.id().toString().substring(0, LOG_ID_CHARS) : "--";
    }

    /* The first node that lost its link, which the line under the Devices list tells of, or none. */
    @Nullable
    private NetworkNodeInfo firstLost() {
        for (final NetworkNodeInfo node : nodes()) {
            if (!node.link().up()) {
                return node;
            }
        }
        return null;
    }

    /*
     * The node the line under the Devices list tells of: the first that lost its link; with none lost, the node picked
     * when it is on Wi-Fi, whose speed the line explains.
     */
    @Nullable
    private NetworkNodeInfo footerNode() {
        final NetworkNodeInfo lost = firstLost();
        if (lost != null) {
            return lost;
        }
        final int picked = devList.selected();
        final List<NetworkNodeInfo> shown = nodes();
        return picked >= 0 && picked < shown.size() && shown.get(picked).link().wifi() != null ? shown.get(picked)
                : null;
    }

    private int lostCount() {
        int lost = 0;
        for (final NetworkNodeInfo node : nodes()) {
            if (!node.link().up()) {
                lost++;
            }
        }
        return lost;
    }

    /* The Mainframe's era, which a link of an earlier era's cable is drawn against in dashes; none before it is known. */
    @Nullable
    private Era networkEra() {
        for (final NetworkNodeInfo node : nodes()) {
            if (node.kind() == NetworkNodeInfo.KIND_MAINFRAME && node.link().dataLink() != null) {
                return node.link().dataLink().era();
            }
        }
        return null;
    }

    /* The nodes of a kind on the network; one that lost its link is not on it. */
    /* How many nodes of any of those kinds are on the network with their link up. */
    private String countKind(final int... kinds) {
        int n = 0;
        for (final NetworkNodeInfo node : nodes()) {
            for (final int kind : kinds) {
                if (node.kind() == kind && node.link().up()) {
                    n++;
                }
            }
        }
        return String.valueOf(n);
    }

    /* Whether a node of {@code kind} is a portable: a PDA, a smartphone or a tablet. */
    private static boolean isPortable(final int kind) {
        return kind == NetworkNodeInfo.KIND_PDA || kind == NetworkNodeInfo.KIND_SMARTPHONE
                || kind == NetworkNodeInfo.KIND_TABLET;
    }

    /**
     * The window's state, as a monitor in the world reads it: on the Map, {@code map}; on a machine's parts,
     * {@code parts:} and the machine's node id, which a holographic monitor draws as a volume; else nothing.
     */
    @Override
    public String saveState() {
        if (tab != TAB_MAP) {
            return "";
        }
        return holoParts == null ? HOLO_MAP : HOLO_PARTS + holoParts;
    }

    @Override
    public void restoreState(final String state) {
        if (state.startsWith(HOLO_MAP) || state.startsWith(HOLO_PARTS)) {
            selectTab(TAB_MAP);
            holoParts = state.startsWith(HOLO_PARTS) ? state.substring(HOLO_PARTS.length()) : null;
        }
    }

    /** The machines the Network Manager of {@code host} was last told of, for a holographic monitor's volume. */
    public static List<NetworkNodeInfo> nodesOf(final IHostAddress host) {
        final NetworkManagerPayload snapshot = SNAPSHOTS.get(host);
        return snapshot == null ? List.of() : snapshot.nodes();
    }

    /** Shows the machine {@code id} part by part on a holographic monitor, or the Map again for null. */
    public void showParts(@Nullable final String id) {
        holoParts = id;
    }

    private void selectTab(final int target) {
        tab = target;
        holoParts = null;
        detailPopup.close();
        services.closeDialogs();
        if (target == TAB_PROCESSES || target == TAB_LOG) {
            requestOps();
        }
        if (target == TAB_STATS) {
            PacketDistributor.sendToServer(new RequestNetworkManagerPayload(host));
        }
        if (target == TAB_SERVICES) {
            services.request();
        }
        if (target == TAB_WIRELESS) {
            wireless.request();
        }
        if (target == TAB_ADDRESSING) {
            addressing.request();
        }
        if (target == TAB_LOG && showingEvents) {
            events.request();
        }
    }

    private void selectLogView(final int view) {
        showingEvents = view == 1;
        detailPopup.close();
        if (showingEvents) {
            events.request();
        } else {
            requestOps();
        }
    }

    // rendering

    /** Until the network answers, the program can do nothing, which the pointer shows. */
    @Override
    public boolean waiting() {
        return data == null;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        lastFont = font;
        final boolean asks = !OffscreenDesktop.drawingFace();
        if (!asks) {
            showOnFace();
        }
        if (asks && (tab == TAB_PROCESSES || tab == TAB_LOG) && operationsRefresh.due()) {
            requestOps();
        }
        if (asks && tab == TAB_STATS && statsRefresh.due()) {
            PacketDistributor.sendToServer(new RequestNetworkManagerPayload(host));
        }
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        g.fill(x, y, x + width, y + height, skin.windowBg());
        layout(x, y, width, height);
        // The Services tab sits where every tab's content does: under the tabs and the network's line.
        services.layout(x + 6, y + 34, width - NetworkServicesLayout.WINDOW_PAD, height - 38,
                data != null && tab == TAB_SERVICES, skin, font);
        wireless.layout(x + 6, y + 34, width - NetworkServicesLayout.WINDOW_PAD, height - 38,
                data != null && tab == TAB_WIRELESS, skin, font);
        addressing.layout(x + 6, y + 34, width - NetworkServicesLayout.WINDOW_PAD, height - 38,
                data != null && tab == TAB_ADDRESSING, skin, font);
        root.render(g, ctx);
        if (graphW > 0) {
            renderCapacityGraph(g);
        }
        if (devList.visible()) {
            // Column separators, so each column reads as its own lane.
            final ColumnHeader columns = devColumns.visible() ? devColumns : devColumnsNarrow;
            final int bottom = devList.y() + Math.min(nodes().size(), devList.visibleRows()) * DEV_ROW_H;
            for (int i = 1; i < (columns == devColumns ? 5 : 4); i++) {
                final int sx = columns.columnX(i) - 4;
                g.fill(sx, columns.y(), sx + 1, bottom, skin.edge());
            }
            if (lostShown != null) {
                renderLostLine(g, font, lostShown);
            }
        }
    }

    /* The line under the Devices list: why the first node that lost its link lost it, and how many more did. */
    private void renderLostLine(final GuiGraphics g, final Font font, final NetworkNodeInfo lost) {
        final int h = NetworkLinksLayout.FOOTER_H;
        g.fill(footerX, footerY, footerX + footerW, footerY + h, skin.fieldBg());
        Draw.outline(g, footerX, footerY, footerW, h, NetworkLinkDrawing.fibre());
        NetworkLinkDrawing.cardSquare(g, footerX + 4, footerY + 5);
        String why = NetworkLinkDrawing.reason(lost);
        final int more = lostCount() - 1;
        if (more > 0) {
            why = why + "  " + GameText.resolve(NetworkLinkTexts.MORE.with(more));
        }
        final int textX = footerX + 4 + NetworkLinksLayout.CARD_ROOM;
        int lineY = footerY + 3;
        int lines = 0;
        for (final FormattedText line : font.getSplitter().splitLines(why, footerW - (textX - footerX) - 4,
                Style.EMPTY)) {
            if (lines++ == NetworkLinksLayout.FOOTER_LINES) {
                break;
            }
            Draw.text(g, font, line.getString(), textX, lineY, skin.text(), skin.fieldBg());
            lineY += NetworkLinksLayout.LINE_H;
        }
    }

    private void renderHardwareRow(final GuiGraphics g, final UiContext ctx, final HardwareRow row, final int index,
                                   final int x, final int y, final int w, final int h, final boolean hovered,
                                   final boolean selected) {
        final Font font = ctx.font();
        if (row.value() == null) {
            // A heading, and a rule under it, split one group of counts from the next.
            Draw.text(g, font, GameText.resolve(row.key()), x + 2, y + 2, ctx.skin().dim());
            g.fill(x + 2, y + h - 2, x + w - 2, y + h - 1, ctx.skin().edge());
            return;
        }
        final String value = Texts.clip(font, row.value().get(), w * 2 / 3);
        final int valueW = font.width(value);
        Draw.text(g, font, Texts.clip(font, GameText.resolve(row.key()), w - valueW - 10), x + 2, y + 2,
                ctx.skin().text());
        Draw.text(g, font, value, x + w - 2 - valueW, y + 2, ctx.skin().text());
    }

    /** Places the tab's components from the content rectangle; the other tabs' components are hidden. */
    private void layout(final int x, final int y, final int width, final int height) {
        tabs.setBounds(x + 2, y + 2, width - 4, 15);
        tabs.setSelected(tab);
        final int px = x + 6;
        final int py = y + 22;
        final int pw = width - 12;
        final int ph = height - 26;
        final boolean ready = data != null;
        loadingLabel.setVisible(!ready);
        loadingLabel.setBounds(px, py + 4, pw, 8);
        waiting.setVisible(!ready);
        waiting.setBounds(px, py + 15, Math.min(pw, WAIT_W), 7);
        // The network's name heads its line, the rest of it after; Rename... at its end, for a network to name.
        final int nameW = lastFont == null || networkName().isEmpty() ? 0 : skin.textWidth(lastFont, networkName());
        final boolean nameable = ready && !data.networkId().isEmpty();
        nameLabel.setVisible(ready && nameW > 0);
        nameLabel.setBounds(px, py, Math.min(nameW, pw), 8);
        renameButton.setVisible(nameable);
        renameButton.setBounds(px + pw - RENAME_BUTTON_W, py - 2, RENAME_BUTTON_W, RENAME_BUTTON_H);
        netLabel.setVisible(ready);
        netLabel.setBounds(px + nameW, py, Math.max(0, pw - nameW - (nameable ? RENAME_BUTTON_W + 4 : 0)), 8);
        final int top = py + 12;
        final int h = ph - 12;

        final boolean devices = ready && tab == TAB_DEVICES;
        final boolean wide = NetworkLinksLayout.showsType(pw);
        devColumns.setVisible(devices && wide);
        devColumnsNarrow.setVisible(devices && !wide);
        devList.setVisible(devices);
        lostShown = devices ? footerNode() : null;
        if (devices) {
            devColumns.setBounds(px, top - 1, pw, 12);
            devColumns.setColumnX(px + NetworkLinksLayout.NAME_X, px + NetworkLinksLayout.typeX(pw),
                    px + NetworkLinksLayout.linkX(pw), px + NetworkLinksLayout.statusX(pw),
                    px + NetworkLinksLayout.uptimeX(pw));
            devColumnsNarrow.setBounds(px, top - 1, pw, 12);
            devColumnsNarrow.setColumnX(px + NetworkLinksLayout.NAME_X, px + NetworkLinksLayout.linkX(pw),
                    px + NetworkLinksLayout.statusX(pw), px + NetworkLinksLayout.uptimeX(pw));
            devList.setBounds(px, top + 11, pw,
                    Math.max(DEV_ROW_H, NetworkLinksLayout.listH(h + 1, lostShown != null)));
            footerX = px;
            footerY = top - 1 + NetworkLinksLayout.footerY(h + 1);
            footerW = pw;
        }

        final boolean processesShown = ready && tab == TAB_PROCESSES;
        processes.setVisible(processesShown);
        if (processesShown) {
            processes.place(px, top, pw, h);
        }

        final boolean hardware = ready && tab == TAB_HARDWARE;
        hwList.setVisible(hardware);
        hwBar.setVisible(hardware && hardwareRows.size() > hwList.visibleRows());
        if (hardware) {
            hwList.setBounds(px, top, pw - BAR_W - 2, Math.max(HW_ROW_H, h));
            hwBar.setBounds(px + pw - BAR_W, top, BAR_W, hwList.visibleRows() * HW_ROW_H);
        }

        // The Index view's switch over the map, which then gives the frames' parts of the index a side panel.
        final boolean mapTab = ready && tab == TAB_MAP;
        indexButton.setVisible(mapTab);
        indexButton.setBounds(px, top, INDEX_BUTTON_W, INDEX_BUTTON_H);
        map.setVisible(mapTab && indexView);
        map.setBounds(px, top + INDEX_BUTTON_H + 2, pw, h - INDEX_BUTTON_H - 2);
        netMap.setVisible(mapTab && !indexView);
        netMap.setBounds(px, top + INDEX_BUTTON_H + 2, pw, h - INDEX_BUTTON_H - 2);

        // The Log tab switches between the Operations and the network's events along its top.
        final boolean logTab = ready && tab == TAB_LOG;
        logSwitch.setVisible(logTab);
        logSwitch.setSelected(showingEvents ? 1 : 0);
        logSwitch.setBounds(px, top, NetworkEventLogLayout.SWITCH_W, NetworkEventLogLayout.SWITCH_H);
        events.layout(px, top, pw, h, logTab && showingEvents);
        final boolean log = logTab && !showingEvents;
        final List<OperationRecord> shownOps = log ? logRows() : List.of();
        for (final UiComponent part : List.of(logTypeFilter, logByFilter, logPeriodFilter, logColumns, logCount)) {
            part.setVisible(log);
        }
        noLogLabel.setVisible(log && shownOps.isEmpty());
        noLogLabel.setText(GameText.resolve(logNewestFirst.isEmpty() ? NetworkManagerTexts.NO_LOG
                : NetworkManagerTexts.NONE_IN_PERIOD));
        logList.setVisible(log && !shownOps.isEmpty());
        logBar.setVisible(logList.visible() && shownOps.size() > logList.visibleRows());
        // The log prints from a button under it, as a list a program keeps has its Print beside it.
        logPrint.setVisible(log && !shownOps.isEmpty());
        if (log) {
            final int filterY = top + NetworkEventLogLayout.FILTER_Y;
            logTypeFilter.setBounds(px, filterY, NetworkEventLogLayout.LEVEL_FILTER_W, NetworkEventLogLayout.FILTER_H);
            logByFilter.setBounds(px + NetworkEventLogLayout.machineFilterX(), filterY,
                    NetworkEventLogLayout.MACHINE_FILTER_W, NetworkEventLogLayout.FILTER_H);
            logPeriodFilter.setBounds(px + NetworkEventLogLayout.periodFilterX(), filterY,
                    NetworkEventLogLayout.PERIOD_FILTER_W, NetworkEventLogLayout.FILTER_H);
            logColumns.setBounds(px, top + NetworkEventLogLayout.HEADER_Y, pw - BAR_W, NetworkEventLogLayout.HEADER_H);
            logColumns.setColumnX(px + 2, px + LOG_ID_X, px + LOG_WHAT_X, px + logStatusX(pw), px + logByX(pw));
            final int listY = top + NetworkEventLogLayout.LIST_Y;
            noLogLabel.setBounds(px + 2, listY + 2, pw, 8);
            logList.setBounds(px, listY, pw - BAR_W, NetworkEventLogLayout.listH(h));
            logBar.setBounds(px + pw - BAR_W, listY, BAR_W, logList.visibleRows() * LOG_ROW_H);
            final int footY = top + NetworkEventLogLayout.footY(h);
            logCount.setBounds(px + 2, footY + 2, pw - PRINT_W - 8, 8);
            logPrint.setBounds(px + pw - PRINT_W, footY, PRINT_W, 11);
        }

        final boolean stats = ready && tab == TAB_STATS;
        for (final UiComponent part : List.of(statsPeriod, peakLabel, graphHeading, graphFrom, graphNow)) {
            part.setVisible(stats);
        }
        noStatsLabel.setVisible(stats && statRows().isEmpty());
        statsColumns.setVisible(stats && !statRows().isEmpty());
        statsList.setVisible(stats && !statRows().isEmpty());
        graphW = stats ? pw : 0;
        if (stats) {
            statsPeriod.setSelected(statsHours == NetworkStatistics.HOUR ? 0 : statsHours == NetworkStatistics.DAY
                    ? 1 : 2);
            statsPeriod.setBounds(px, top, Math.min(pw, STATS_PERIOD_W), 12);
            noStatsLabel.setBounds(px + 2, top + 18, pw, 8);
            statsColumns.setBounds(px, top + 15, pw, 12);
            // Five lanes: the type takes the left third, the four figures share the rest, right-aligned.
            final int lane = (pw - pw / 3) / 4;
            final int figuresX = px + pw / 3;
            statsColumns.setColumnX(px + 4, figuresX, figuresX + lane, figuresX + 2 * lane, figuresX + 3 * lane);
            // Under the table, from the bottom up: the graph's ends, the graph, its heading and the day's peak.
            final int axisY = top + h - 8;
            graphH = Math.max(STATS_GRAPH_MIN_H, h / 3);
            graphY = axisY - 2 - graphH;
            graphX = px;
            graphFrom.setBounds(px, axisY, pw / 2, 8);
            graphNow.setBounds(px + pw / 2, axisY, pw / 2, 8);
            graphHeading.setBounds(px + 2, graphY - 10, pw - 2, 8);
            peakLabel.setBounds(px + 2, graphY - 22, pw - 2, 8);
            statsList.setBounds(px, top + 27, pw, Math.max(STAT_ROW_H, graphY - 25 - (top + 27)));
        }
    }

    /* The capacity used over the last 2 game hours, oldest at the left, as a filled line over the graph's ground. */
    private void renderCapacityGraph(final GuiGraphics g) {
        g.fill(graphX, graphY, graphX + graphW, graphY + graphH, skin.fieldBg());
        Draw.outline(g, graphX, graphY, graphW, graphH, skin.edge());
        final byte[] samples = statistics().graph();
        if (samples.length < 2) {
            return;
        }
        final int inner = graphH - 2;
        int lastY = -1;
        for (int px = 1; px < graphW - 1; px++) {
            final int sample = samples[Math.min(samples.length - 1, (px - 1) * samples.length / (graphW - 2))];
            final int top = graphY + 1 + inner - Math.max(0, Math.min(inner, sample * inner / 100));
            g.fill(graphX + px, top, graphX + px + 1, graphY + graphH - 1, colours().graphFill());
            final int from = lastY < 0 ? top : Math.min(lastY, top);
            final int to = lastY < 0 ? top : Math.max(lastY, top);
            g.fill(graphX + px, from, graphX + px + 1, to + 1, skin.accent());
            lastY = top;
        }
    }

    private void renderStatRow(final GuiGraphics g, final UiContext ctx, final NetworkManagerPayload.TypeStat stat,
                               final int index, final int x, final int y, final int w, final int h,
                               final boolean hovered, final boolean selected) {
        final Font font = ctx.font();
        ctx.skin().listRow(g, x, y, w, h, hovered, false);
        final byte type = stat.type();
        Draw.text(g, font, OperationPalette.labelFor(type), statsColumns.columnX(0), y + 2,
                OperationPalette.colorFor(type));
        final String[] figures = {
                perHourLabel(stat.count()),
                secondsLabel(stat.averageWait()),
                secondsLabel(stat.averageRun()),
                JsTechTheme.fmt(stat.failed())};
        for (int i = 0; i < figures.length; i++) {
            // Each figure sits right-aligned in its lane, so the columns read as a table.
            final int laneRight = i == figures.length - 1 ? x + w - 4 : statsColumns.columnX(i + 2) - 6;
            final int color = i == 3 && stat.failed() > 0 ? colours().bad() : ctx.skin().text();
            Draw.text(g, font, figures[i], laneRight - font.width(figures[i]), y + 2, color);
        }
    }

    private void renderDeviceRow(final GuiGraphics g, final UiContext ctx, final NetworkNodeInfo n, final int index,
                                 final int x, final int y, final int w, final int h, final boolean hovered,
                                 final boolean selected) {
        final Font font = ctx.font();
        final NodeLink link = n.link();
        ctx.skin().listRow(g, x, y, w, h, hovered, false);
        if (!link.up()) {
            // A node that lost its link stands out from the list, and the line under the list says why.
            g.fill(x, y, x + w, y + h, colours().lostRow());
        }
        g.fill(x + 2, y + 4, x + 6, y + 8, kindColor(n.kind()));
        final int nameX = x + NetworkLinksLayout.NAME_X;
        final boolean named = !n.name().isEmpty();
        final String nm = named ? n.name() : GameText.resolve(NetworkManagerTexts.UNNAMED);
        // The short id follows the name where both fit; a name that needs the room keeps it.
        final int room = NetworkLinksLayout.nameW(w);
        final boolean withId = font.width(nm) + 4 + font.width(n.id()) <= room;
        final String nmClipped = Texts.clip(font, nm, withId ? room - font.width(n.id()) - 4 : room);
        Draw.text(g, font, nmClipped, nameX, y + 2, named ? ctx.skin().text() : ctx.skin().dim());
        if (withId) {
            Draw.text(g, font, n.id(), nameX + font.width(nmClipped) + 4, y + 2, ctx.skin().dim());
        }
        if (NetworkLinksLayout.showsType(w)) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(n.kindLabel()), NetworkLinksLayout.TYPE_W),
                    x + NetworkLinksLayout.typeX(w), y + 2, ctx.skin().dim());
        }
        final int linkX = x + NetworkLinksLayout.linkX(w);
        if (link.optical()) {
            NetworkLinkDrawing.cardSquare(g, linkX, y + 4);
        }
        Draw.text(g, font, Texts.clip(font, NetworkLinkDrawing.words(link),
                NetworkLinksLayout.LINK_W - NetworkLinksLayout.CARD_ROOM), linkX + NetworkLinksLayout.CARD_ROOM, y + 2,
                NetworkLinkDrawing.wordsColour(link));
        final String status = GameText.resolve(!link.up() ? NetworkLinkTexts.NO_LINK
                : n.online() ? NetworkManagerTexts.ONLINE : NetworkManagerTexts.OFFLINE);
        // The uptime in days and hours of the game, or two dashes for a machine that is not up.
        Draw.text(g, font, uptimeLabel(font, link.up() ? n.upTicks() : 0L), x + NetworkLinksLayout.uptimeX(w), y + 2,
                ctx.skin().text());
        Draw.text(g, font, Texts.clip(font, status, NetworkLinksLayout.STATUS_W), x + NetworkLinksLayout.statusX(w),
                y + 2,
                !link.up() ? colours().warn() : n.online() ? colours().good() : ctx.skin().dim());
    }

    private void renderLogRow(final GuiGraphics g, final UiContext ctx, final OperationRecord op, final int index,
                              final int x, final int y, final int w, final int h, final boolean hovered,
                              final boolean selected) {
        final Font font = ctx.font();
        ctx.skin().listRow(g, x, y, w, h, hovered, false);
        // The time, the id, what it was (its kind in its colour, then its subject), its status and who asked.
        final int statusX = x + logStatusX(w + BAR_W);
        final int byX = x + logByX(w + BAR_W);
        Draw.text(g, font, logTimeOf(op), x + 2, y + 2, ctx.skin().dim());
        Draw.text(g, font, logIdOf(op), x + LOG_ID_X, y + 2, ctx.skin().dim());
        final String type = OperationPalette.labelFor(op.type());
        Draw.text(g, font, type, x + LOG_WHAT_X, y + 2, OperationPalette.colorFor(op.type()));
        final int nameX = x + LOG_WHAT_X + font.width(type) + 4;
        Draw.text(g, font, Texts.clip(font, op.name().getString(), statusX - nameX - 4), nameX, y + 2,
                ctx.skin().text());
        Draw.text(g, font, Texts.clip(font, statusLabel(op.status()), byX - statusX - 4), statusX, y + 2,
                statusColor(op.status()));
        Draw.text(g, font, Texts.clip(font, askerOf(op), x + w - byX), byX, y + 2, ctx.skin().text());
    }

    /* Where the status column starts in a tab {@code w} wide: before who asked, at the right. */
    private static int logStatusX(final int w) {
        return logByX(w) - LOG_STATUS_W;
    }

    /* Where who asked starts in a tab {@code w} wide. */
    private static int logByX(final int w) {
        return w - BAR_W - LOG_BY_W;
    }

    /* The log as it is shown, through its filters, one Operation a line, to the machine's printer. */
    private void printLog() {
        final List<List<String>> table = new ArrayList<>();
        for (final OperationRecord op : logRows()) {
            table.add(List.of(logTimeOf(op), logIdOf(op), OperationPalette.labelFor(op.type()), op.name().getString(),
                    statusLabel(op.status()), askerOf(op)));
        }
        printDialog.show(PrintDialog.Document.text(GameText.resolve(NetworkManagerTexts.LOG_TITLE),
                ActiveDesktop.windowName(PROGRAM), PrintLayout.table(table, false)));
    }

    private void logClicked(final int index, final int button, final double mx, final double my) {
        final List<OperationRecord> shown = logRows();
        if (button != 0 || index < 0 || index >= shown.size()) {
            return;
        }
        openDetail(shown.get(index));
    }

    private void processPicked(final OperationRecord operation, final int button) {
        if (button == 0) {
            openDetail(operation);
        }
    }

    /** Whether the detail shows an Operation still in flight (its level can be changed). */
    private boolean detailIsLive() {
        if (detailOp == null || !detailOp.hasId()) {
            return false;
        }
        for (final OperationRecord op : activeOps) {
            if (op.id().equals(detailOp.id())) {
                return true;
            }
        }
        return false;
    }

    private void stepDetailPriority(final int direction) {
        if (!detailIsLive()) {
            return;
        }
        final OperationPriority next = direction > 0 ? detailOp.priority().raise() : detailOp.priority().lower();
        if (next == detailOp.priority()) {
            return;
        }
        /*
         * Show the new level at once; the server's next live snapshot confirms it (or reverts it if the
         * Operation settled in the meantime).
         */
        detailOp = detailOp.withPriority(next);
        PacketDistributor.sendToServer(new SetOperationPriorityPayload(host, monitorPos, detailOp.id(), next));
    }

    /** Stops the Operation the detail shows; the next snapshot lists it in the log as DISCARDED. */
    private void cancelDetail() {
        if (!detailIsLive()) {
            return;
        }
        PacketDistributor.sendToServer(new CancelOperationPayload(host, monitorPos, detailOp.id()));
        detailPopup.close();
    }

    // the map

    /**
     * The topology as a canvas: the Mainframe at the centre, the other nodes ringed around it, each a click
     * target that can be dragged apart from its neighbours; the middle button pans and the wheel zooms.
     */
    private final class MapCanvas extends UiComponent {

        @Override
        public void render(final GuiGraphics g, final UiContext ctx) {
            mapNodes.clear();
            final Font font = ctx.font();
            final int x = x();
            final int y = y();
            final int w = width();
            final int h = height();
            g.fill(x, y, x + w, y + h, ctx.skin().fieldBg());
            Draw.outline(g, x, y, w, h, ctx.skin().edge());
            Draw.text(g, font, GameText.resolve(NetworkManagerTexts.MAP_HINT), x + 4, y + h - 10, ctx.skin().dim());
            final List<NetworkNodeInfo> nodes = nodes();
            int mainframe = -1;
            for (int i = 0; i < nodes.size(); i++) {
                if (nodes.get(i).kind() == NetworkNodeInfo.KIND_MAINFRAME) {
                    mainframe = i;
                    break;
                }
            }
            /*
             * The Mainframe sits at the centre of the room the legend leaves; the rest ring around it, wider than tall
             * as the map is. Adjacent nodes alternate between two radii so labels don't collide, the ring spread
             * scales with the zoom, and pan plus per-node drag offsets (both in screen pixels) let the player explore
             * and arrange a large network.
             */
            final Era era = networkEra();
            final NetworkLinkDrawing.Legend legend = NetworkLinkDrawing.legend(font, nodes, era);
            // The Index view gives its side panel the right of the map, where the legend would go.
            final Map<String, NetworkManagerPayload.IndexFrame> frames = indexView ? indexFrames() : Map.of();
            final int room = indexView ? w - INDEX_SIDE_W - 4 : w - (legend.width() > 0 ? legend.width() + 4 : 0);
            final int vcx = x + room / 2;
            final int vcy = y + h / 2 - 4;
            final int radiusX = Math.max(28, room / 2 - 40);
            final int radiusY = Math.max(20, h / 2 - 22);
            int mcx = vcx + mapPanX;
            int mcy = vcy + mapPanY;
            if (mainframe >= 0) {
                final int[] off = nodeOffsets.get(nodes.get(mainframe).id());
                if (off != null) {
                    mcx += off[0];
                    mcy += off[1];
                }
            }
            final int others = nodes.size() - (mainframe >= 0 ? 1 : 0);
            final int[][] at = new int[nodes.size()][];
            int placed = 0;
            for (int i = 0; i < nodes.size(); i++) {
                if (i == mainframe) {
                    continue;
                }
                final NetworkNodeInfo n = nodes.get(i);
                final double a = others > 0 ? (2 * Math.PI * placed / others) - Math.PI / 2 : 0;
                final int inset = (placed % 2) * 14;
                int nx = vcx + mapPanX + (int) ((radiusX - inset) * Math.cos(a) * mapZoom);
                int ny = vcy + mapPanY + (int) ((radiusY - inset / 2) * Math.sin(a) * mapZoom);
                final int[] off = nodeOffsets.get(n.id());
                if (off != null) {
                    nx += off[0];
                    ny += off[1];
                }
                at[i] = new int[] {nx, ny};
                placed++;
            }
            final Map<Long, int[]> routers = routersBetween(nodes, at, mcx, mcy);
            for (int i = 0; i < nodes.size(); i++) {
                if (at[i] != null) {
                    linkTo(g, font, ctx, mcx, mcy, at[i][0], at[i][1], nodes.get(i).link(), routers, era);
                }
            }
            for (final Map.Entry<Long, int[]> router : routers.entrySet()) {
                NetworkLinkDrawing.router(g, router.getValue()[0], router.getValue()[1], ctx.skin().fieldBg());
            }
            for (int i = 0; i < nodes.size(); i++) {
                final NetworkManagerPayload.IndexFrame frame = frames.get(nodes.get(i).id());
                if (at[i] != null && frame != null && frame.hopTicks() > 0) {
                    hop(g, font, ctx, mcx, mcy, at[i][0], at[i][1], frame);
                }
            }
            for (int i = 0; i < nodes.size(); i++) {
                if (at[i] != null) {
                    node(g, font, ctx, at[i][0], at[i][1], nodes.get(i));
                    indexPart(g, font, ctx, at[i][0], at[i][1], frames.get(nodes.get(i).id()));
                }
            }
            if (mainframe >= 0) {
                node(g, font, ctx, mcx, mcy, nodes.get(mainframe));
                indexPart(g, font, ctx, mcx, mcy, frames.get(nodes.get(mainframe).id()));
            }
            if (indexView) {
                indexPanel(g, font, ctx, x + w - INDEX_SIDE_W, y + 4, INDEX_SIDE_W - 4, frames);
            } else {
                NetworkLinkDrawing.drawLegend(g, font, legend, x + w - 4, y + 4, ctx.skin().windowBg(),
                        ctx.skin().text(), ctx.skin().dim());
            }
        }

        /* What a lookup on a Subframe's part pays, on its link from the Mainframe: the hop and the cable. */
        private void hop(final GuiGraphics g, final Font font, final UiContext ctx, final int mcx, final int mcy,
                         final int nx, final int ny, final NetworkManagerPayload.IndexFrame frame) {
            final String words = GameText.resolve(NetworkManagerTexts.INDEX_HOP.with(frame.hopTicks() * MS_PER_TICK,
                    linkName(frame)));
            final int ink = frame.hopTicks() >= slowestHop() ? colours().warn() : ctx.skin().text();
            final int wx = (mcx + nx) / 2 - font.width(words) / 2;
            final int wy = (mcy + ny) / 2 - 4;
            g.fill(wx - 2, wy - 1, wx + font.width(words) + 2, wy + 9, ctx.skin().fieldBg());
            Draw.text(g, font, words, wx, wy, ink, ctx.skin().fieldBg());
        }

        /* Under a frame's box, the part of the index it holds: its letters and its rows. */
        private void indexPart(final GuiGraphics g, final Font font, final UiContext ctx, final int cx, final int cy,
                               @Nullable final NetworkManagerPayload.IndexFrame frame) {
            if (frame == null) {
                return;
            }
            final String words = GameText.resolve(NetworkManagerTexts.INDEX_PART.with(letter(frame.first()),
                    letter(frame.last()), JsTechTheme.fmt(frame.rows())));
            Draw.text(g, font, words, cx - font.width(words) / 2, cy + 9, ctx.skin().dim(), ctx.skin().fieldBg());
        }

        /*
         * The side panel: the frame picked (a Subframe's by default) with its part, rows, memory, cores, link and the
         * lookups that land on it; then how the index lies, and each frame whose link is the slowest named.
         */
        private void indexPanel(final GuiGraphics g, final Font font, final UiContext ctx, final int x, final int y,
                                final int w, final Map<String, NetworkManagerPayload.IndexFrame> frames) {
            final int ground = ctx.skin().fieldBg();
            if (frames.size() <= 1) {
                paragraph(g, font, GameText.resolve(NetworkManagerTexts.INDEX_ALONE), x, y, w, ctx.skin().dim(),
                        ground);
                return;
            }
            final NetworkManagerPayload.IndexFrame picked = pickedFrame(frames);
            int line = y;
            Draw.text(g, font, Texts.clip(font, frameName(picked), w), x, line, ctx.skin().text(), ground);
            line += INDEX_ROW_H + 2;
            final boolean own = picked.hopTicks() <= 0;
            line = fact(g, font, ctx, x, line, w, NetworkManagerTexts.INDEX_FACT_PART,
                    NetworkManagerTexts.INDEX_KINDS.with(letter(picked.first()), letter(picked.last())));
            line = fact(g, font, ctx, x, line, w, NetworkManagerTexts.INDEX_ROWS,
                    Text.literal(JsTechTheme.fmt(picked.rows())));
            line = fact(g, font, ctx, x, line, w, NetworkManagerTexts.INDEX_MEMORY,
                    NetworkManagerTexts.INDEX_MEMORY_OF.with(bytes(picked.used()), bytes(picked.capacity())));
            line = fact(g, font, ctx, x, line, w, NetworkManagerTexts.INDEX_CPU, (own
                    ? NetworkManagerTexts.INDEX_OWN_CORES : NetworkManagerTexts.INDEX_ADDS_CORES).with(picked.cores()));
            line = fact(g, font, ctx, x, line, w, NetworkManagerTexts.INDEX_LINK, own
                    ? NetworkManagerTexts.INDEX_OWN.text()
                    : NetworkManagerTexts.INDEX_LINK_HOP.with(linkName(picked), picked.hopTicks() * MS_PER_TICK));
            line = fact(g, font, ctx, x, line, w, NetworkManagerTexts.INDEX_LOOKUPS,
                    NetworkManagerTexts.INDEX_SHARE.with(picked.share() / 10));
            line += 4;
            g.fill(x, line - 2, x + w, line - 1, ctx.skin().edge());
            Draw.text(g, font, Texts.clip(font, GameText.resolve(NetworkManagerTexts.INDEX_ON_FRAMES.with(
                    frames.size())), w), x, line, ctx.skin().text(), ground);
            line = paragraph(g, font, GameText.resolve(NetworkManagerTexts.INDEX_EXPLAIN), x, line + INDEX_ROW_H, w,
                    ctx.skin().dim(), ground) + 4;
            for (final NetworkManagerPayload.IndexFrame frame : frames.values()) {
                if (frame.hopTicks() > 0 && frame.hopTicks() >= slowestHop()) {
                    line = paragraph(g, font, GameText.resolve(NetworkManagerTexts.INDEX_SLOW.with(frameName(frame),
                            linkName(frame), frame.hopTicks() * MS_PER_TICK)), x, line, w, colours().warn(), ground);
                }
            }
        }

        private int fact(final GuiGraphics g, final Font font, final UiContext ctx, final int x, final int y,
                         final int w, final TextKey label, final Text value) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(label), INDEX_VALUE_X - 3), x, y, ctx.skin().dim(),
                    ctx.skin().fieldBg());
            Draw.text(g, font, Texts.clip(font, GameText.resolve(value), w - INDEX_VALUE_X), x + INDEX_VALUE_X, y,
                    ctx.skin().text(), ctx.skin().fieldBg());
            return y + INDEX_ROW_H;
        }

        private int paragraph(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                              final int w, final int ink, final int ground) {
            int line = y;
            for (final String part : TextTable.wrap(text, w, font::width)) {
                Draw.text(g, font, part, x, line, ink, ground);
                line += INDEX_ROW_H;
            }
            return line;
        }

        /*
         * Where each optical router the nodes' fibre goes through is drawn: halfway from the Mainframe to the middle
         * of the nodes behind it, so the fibre runs meet there and turn, as they do in the world.
         */
        private Map<Long, int[]> routersBetween(final List<NetworkNodeInfo> nodes, final int[][] at, final int mcx,
                                                final int mcy) {
            final Map<Long, int[]> sums = new LinkedHashMap<>();
            for (int i = 0; i < nodes.size(); i++) {
                final long router = nodes.get(i).link().router();
                if (at[i] != null && router != NodeLink.NO_PLACE) {
                    final int[] sum = sums.computeIfAbsent(router, k -> new int[3]);
                    sum[0] += at[i][0];
                    sum[1] += at[i][1];
                    sum[2]++;
                }
            }
            final Map<Long, int[]> routers = new LinkedHashMap<>();
            for (final Map.Entry<Long, int[]> sum : sums.entrySet()) {
                final int[] s = sum.getValue();
                routers.put(sum.getKey(), new int[] {mcx + (s[0] / s[2] - mcx) / 2, mcy + (s[1] / s[2] - mcy) / 2});
            }
            return routers;
        }

        /*
         * A node's link from the Mainframe, through its optical router when its fibre goes through one, drawn by its
         * line, with its speed on it; a link down red and dashed, with where its fibre bends.
         */
        private void linkTo(final GuiGraphics g, final Font font, final UiContext ctx, final int mcx, final int mcy,
                            final int nx, final int ny, final NodeLink link, final Map<Long, int[]> routers,
                            @Nullable final Era era) {
            final NetworkLinkDrawing.Style style = link.up() && link.dataLink() == null
                    ? new NetworkLinkDrawing.Style(colours().link(), 1, false) : NetworkLinkDrawing.style(link, era);
            final int[] router = routers.get(link.router());
            int fromX = mcx;
            int fromY = mcy;
            if (router != null) {
                NetworkLinkDrawing.draw(g, mcx, mcy, router[0], router[1], style);
                fromX = router[0];
                fromY = router[1];
            }
            NetworkLinkDrawing.draw(g, fromX, fromY, nx, ny, style);
            final DataLink cable = link.dataLink();
            final String words = !link.up() ? GameText.resolve(NetworkLinkTexts.MAP_DOWN) : cable == null ? ""
                    : GameText.resolve(NetworkManagerTexts.PER_TICK.with(JsTechTheme.fmt(cable.throughput())));
            if (words.isEmpty()) {
                return;
            }
            /*
             * The words go on the link's horizontal leg when they fit along it, else beside its vertical leg when that
             * is long enough; where neither has room they are left out, as the Devices tab and the card tell them too.
             */
            final int ground = ctx.skin().fieldBg();
            if (Math.abs(nx - fromX) >= font.width(words) + 6) {
                final int wordsX = (fromX + nx) / 2 - font.width(words) / 2;
                Draw.text(g, font, words, wordsX, fromY - 10, style.colour(), ground);
                final String bends = link.reason() == NodeLink.REASON_BENDS ? GameText.resolve(
                        NetworkLinkTexts.MAP_BENDS.with(NetworkLinkDrawing.place(link.where()))) : "";
                if (!bends.isEmpty() && Math.abs(nx - fromX) >= font.width(bends) + 6) {
                    Draw.text(g, font, bends, (fromX + nx) / 2 - font.width(bends) / 2, fromY + 3, style.colour(),
                            ground);
                }
            } else if (Math.abs(ny - fromY) >= 16) {
                Draw.text(g, font, words, nx + 3, (fromY + ny) / 2 - 4, style.colour(), ground);
            }
        }

        private void node(final GuiGraphics g, final Font font, final UiContext ctx, final int cx, final int cy,
                          final NetworkNodeInfo n) {
            final String label = n.displayName();
            final int tw = font.width(label) + 8;
            final int nx = cx - tw / 2;
            final int ny = cy - 6;
            g.fill(nx, ny, nx + tw, ny + 13, ctx.skin().windowBg());
            Draw.outline(g, nx, ny, tw, 13, kindColor(n.kind()));
            Draw.text(g, font, label, nx + 4, ny + 3, ctx.skin().text());
            if (n.link().optical()) {
                // The square of a fibre port, on the box's corner.
                NetworkLinkDrawing.cardSquare(g, nx + tw - 3, ny - 1);
            }
            if (n.nameConflict()) {
                // A hostname another computer holds too: a red ring round the box, and the conflict named under it.
                Draw.outline(g, nx - 2, ny - 2, tw + 4, 17, colours().bad());
                final String conflict = GameText.resolve(NetworkAddressingTexts.NAME_CONFLICT);
                Draw.text(g, font, conflict, cx - font.width(conflict) / 2, ny + 16, colours().bad());
            }
            mapNodes.add(new NodeRect(nx, ny, tw, 13, n));
        }

        @Override
        public boolean mouseClicked(final double mx, final double my, final int button) {
            lastDragX = mx;
            lastDragY = my;
            if (button == 2) {
                panning = true;
                return true;
            }
            if (button != 0) {
                return false;
            }
            // Pressing a node arms a drag so the player can pull crowded nodes apart; the Index view picks it too.
            for (final NodeRect r : mapNodes) {
                if (r.contains(mx, my)) {
                    draggingNode = r.node().id();
                    if (indexView) {
                        indexPicked = r.node().id();
                    }
                    break;
                }
            }
            return true;
        }

        @Override
        public boolean mouseDragged(final double mx, final double my, final int button) {
            if (panning) {
                mapPanX += (int) Math.round(mx - lastDragX);
                mapPanY += (int) Math.round(my - lastDragY);
            } else if (draggingNode != null) {
                final int[] off = nodeOffsets.computeIfAbsent(draggingNode, k -> new int[2]);
                off[0] += (int) Math.round(mx - lastDragX);
                off[1] += (int) Math.round(my - lastDragY);
            } else {
                return false;
            }
            lastDragX = mx;
            lastDragY = my;
            return true;
        }

        @Override
        public boolean mouseReleased(final double mx, final double my, final int button) {
            panning = false;
            draggingNode = null;
            return true;
        }

        @Override
        public boolean mouseScrolled(final double mx, final double my, final double delta) {
            final double factor = delta > 0 ? 1.1 : 1.0 / 1.1;
            mapZoom = Math.max(MAP_ZOOM_MIN, Math.min(MAP_ZOOM_MAX, mapZoom * factor));
            return true;
        }
    }

    /* What the Map draws from: this window's computer, nodes and network, and where it drew each machine. */
    private final class MapSource implements NetworkMapView.IMapSource {

        @Override
        public IHostAddress host() {
            return host;
        }

        @Override
        public List<NetworkNodeInfo> nodes() {
            return NetworkManagerApp.this.nodes();
        }

        /** The network by the name its players gave it, else by its id, as the window's head line names it. */
        @Override
        public String networkName() {
            final String named = NetworkManagerApp.this.networkName();
            return !named.isEmpty() || data == null ? named : data.networkId();
        }

        @Override
        public Era era() {
            return networkEra();
        }

        @Override
        public void clearDrawn() {
            mapNodes.clear();
        }

        @Override
        public void nodeDrawn(final int x, final int y, final int w, final int h, final NetworkNodeInfo node) {
            mapNodes.add(new NodeRect(x, y, w, h, node));
        }

        @Override
        public void showParts(@Nullable final String id) {
            NetworkManagerApp.this.showParts(id);
        }

        @Override
        public @Nullable String partsShown() {
            return holoParts;
        }
    }

    @Override
    public void renderTooltip(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY) {
        if (tab == TAB_LOG && showingEvents) {
            events.renderTooltip(g, font, skin, mouseX, mouseY, x, y, width, height);
            return;
        }
        if (tab != TAB_MAP || detailPopup.isOpen()) {
            return;
        }
        for (final NodeRect r : mapNodes) {
            if (r.contains(mouseX, mouseY)) {
                drawNodeTooltip(g, font, r.node(), mouseX, mouseY, x, y, width, height);
                return;
            }
        }
    }

    private void drawNodeTooltip(final GuiGraphics g, final Font font, final NetworkNodeInfo n,
                                 final int mouseX, final int mouseY, final int cx, final int cy,
                                 final int cw, final int ch) {
        final List<String> lines = new ArrayList<>();
        lines.add(n.name().isEmpty() ? GameText.resolve(NetworkManagerTexts.UNNAMED) : n.name());
        lines.add(GameText.resolve(NetworkManagerTexts.KIND_AND_STATE.with(n.kindLabel(),
                n.online() ? NetworkManagerTexts.ONLINE : NetworkManagerTexts.OFFLINE)));
        if (n.kind() == NetworkNodeInfo.KIND_ACCESS_POINT) {
            // An access point tells its Wi-Fi, which its detail names: the standard, its reach and speed.
            final WirelessStandard standard = WirelessStandard.byName(n.detail());
            lines.add(standard.accessPointName());
            lines.add(GameText.resolve(NetworkManagerTexts.REACH_AND_SPEED.with(standard.reachBlocks(),
                    standard.itemsPerTick())));
        }
        final PortableModel portable = isPortable(n.kind()) ? PortableModel.byName(n.detail()) : null;
        if (portable != null) {
            // A portable names the device it is, which its detail carries.
            lines.add(PortableItems.item(portable).getDescription().getString());
        }
        if (n.cpuMhz() > 0) {
            lines.add(GameText.resolve(n.vramMb() > 0
                    ? NetworkManagerTexts.CPU_AND_VRAM.with(cpuClock(n.cpuMhz()), JsTechTheme.fmt(n.vramMb()))
                    : NetworkManagerTexts.CPU.with(cpuClock(n.cpuMhz()))));
        }
        if (!n.osLabel().isEmpty()) {
            lines.add(GameText.resolve(NetworkManagerTexts.OS.with(n.osLabel())));
        }
        if (n.storageTotalMb() > 0) {
            lines.add(GameText.resolve(NetworkManagerTexts.STORAGE_OF.with(JsTechTheme.fmt(n.storageFreeMb()),
                    JsTechTheme.fmt(n.storageTotalMb()))));
        } else if (n.storageFreeMb() > 0) {
            lines.add(GameText.resolve(NetworkManagerTexts.STORAGE_FREE.with(JsTechTheme.fmt(n.storageFreeMb()))));
        }
        if (n.publicPermille() >= 0) {
            lines.add(GameText.resolve(NetworkManagerTexts.PRIVATE.with(100 - n.publicPermille() / 10)));
        }
        lines.add(GameText.resolve(NetworkManagerTexts.ID.with(n.id())));
        // How the node is linked to the network, under a heading of its own.
        final int network = lines.size();
        lines.addAll(NetworkLinkDrawing.cardLines(n.link()));

        int tw = 0;
        for (final String l : lines) {
            tw = Math.max(tw, font.width(l));
        }
        final int boxW = tw + 8;
        final int boxH = lines.size() * 10 + 4 + (lines.size() > network ? 2 : 0);
        int bx = mouseX + 10;
        int by = mouseY + 6;
        bx = Math.min(bx, cx + cw - boxW - 1);
        by = Math.min(by, cy + ch - boxH - 1);
        bx = Math.max(bx, cx);
        by = Math.max(by, cy);
        /*
         * The tooltip pass runs at the base pose; without lifting to the tooltip depth the box would draw
         * behind the window body and never be seen.
         */
        g.pose().pushPose();
        g.pose().translate(0, 0, DesktopZ.TOOLTIP);
        g.fill(bx, by, bx + boxW, by + boxH, colours().card());
        Draw.outline(g, bx, by, boxW, boxH, kindColor(n.kind()));
        int ly = by + 3;
        for (int i = 0; i < lines.size(); i++) {
            if (i >= network) {
                break;
            }
            final int color = i == 0 ? colours().cardTitle() : (i == 1 ? kindColor(n.kind()) : colours().cardText());
            Draw.text(g, font, lines.get(i), bx + 4, ly, color);
            ly += 10;
        }
        for (int i = network; i < lines.size(); i++) {
            if (i == network) {
                g.fill(bx + 4, ly - 1, bx + boxW - 4, ly, colours().cardText());
            }
            final boolean card = i == network + 1 && n.link().optical();
            final int color = i == network ? colours().cardTitle() : card ? NetworkLinkDrawing.fibre()
                    : colours().cardText();
            Draw.text(g, font, lines.get(i), bx + 4, ly + 1, color, colours().card());
            ly += 10;
        }
        g.pose().popPose();
    }

    // the detail dialog (a logged Operation and its sub-operations)

    private void openDetail(final OperationRecord op) {
        showDetail(op);
        detailList.setScroll(0);
        detailPopup.open();
        detailPopup.placeIn(lastX, lastY, lastW, lastH);
    }

    /** Points the detail at {@code op} and rebuilds its rows, leaving the dialog's scroll and place alone. */
    private void showDetail(final OperationRecord op) {
        detailOp = op;
        final List<DetailRow> rows = new ArrayList<>();
        if (op.ofAnotherMod()) {
            // Another mod's work lists the machine it went to and what was asked of it, in place of where items went.
            rows.add(new DetailRow(op.machine(), "", skin.text()));
            rows.add(new DetailRow(op.asked().isEmpty() ? GameText.resolve(NetworkManagerTexts.NOTHING_ASKED)
                    : op.asked(), "", skin.dim()));
        } else if (!op.subs().isEmpty()) {
            for (final OperationRecord.SubRow s : op.subs()) {
                rows.add(new DetailRow(OperationPalette.rowText(s), s.moved() + "/" + s.planned(),
                        subStateColor(s.state())));
            }
        } else {
            for (final OperationRecord.MoveRow m : op.moves()) {
                rows.add(new DetailRow(m.from() + " -> " + m.to(), JsTechTheme.fmt(m.qty()), skin.dim()));
            }
        }
        detailRows = rows;
    }

    private String detailAmountText() {
        if (detailOp == null) {
            return "";
        }
        if (detailOp.ofAnotherMod()) {
            return statusLabel(detailOp.status());
        }
        final Text requested = detailOp.requested() >= 1_000_000_000L ? NetworkManagerTexts.ALL.text()
                : Text.literal(JsTechTheme.fmt(detailOp.requested()));
        return GameText.resolve(NetworkManagerTexts.AMOUNT.with(JsTechTheme.fmt(detailOp.moved()), requested,
                statusLabel(detailOp.status())));
    }

    /** How long the Operation waited and ran, on the section row's right; blank before its first tick. */
    private String detailTimingText() {
        if (detailOp == null || detailOp.waitedTicks() + detailOp.ranTicks() == 0) {
            return "";
        }
        return GameText.resolve(NetworkManagerTexts.TIMING.with(ticksLabel(detailOp.waitedTicks()),
                ticksLabel(detailOp.ranTicks())));
    }

    /*
     * Why it failed comes first where there is a reason, because that is the one thing somebody who opened a
     * failed Operation came to find out. The headings below it are for a row that has parts to list.
     */
    private String detailSectionText() {
        if (detailOp == null) {
            return "";
        }
        final Optional<Component> why = detailOp.failureText();
        if (why.isPresent()) {
            return why.get().getString();
        }
        return GameText.resolve(detailOp.ofAnotherMod() ? NetworkManagerTexts.MACHINE_AND_ASKED
                : !detailOp.subs().isEmpty() ? NetworkManagerTexts.STAGES
                : !detailOp.moves().isEmpty() ? NetworkManagerTexts.SOURCES : NetworkManagerTexts.NO_SUB_OPERATIONS);
    }

    private void layoutDetail(final Popup p) {
        final int typeW = lastFont == null ? 30 : lastFont.width(detailType.text());
        detailType.setBounds(p.x() + 6, p.y() + 6, typeW, 8);
        detailName.setBounds(p.x() + 6 + typeW + 4, p.y() + 6, p.width() - 16 - typeW, 8);
        // The level sits at the right end of the amount row: a label, then < value > for a live Operation.
        final boolean live = detailIsLive();
        final int prioRight = p.right() - 6;
        final int prioW = live ? 12 + 34 + 12 : 34;
        final int prioLabelW = lastFont == null ? 40 : lastFont.width(detailPrioLabel.text()) + 4;
        detailAmount.setBounds(p.x() + 6, p.y() + 18, p.width() - 12 - prioW - prioLabelW - 4, 8);
        detailPrioLabel.setBounds(prioRight - prioW - prioLabelW, p.y() + 18, prioLabelW, 8);
        detailPrioDown.setBounds(prioRight - prioW, p.y() + 16, 12, 11);
        detailPrioValue.setBounds(prioRight - (live ? 46 : 34), p.y() + 18, 34, 8);
        detailPrioUp.setBounds(prioRight - 12, p.y() + 16, 12, 11);
        detailPrioDown.setVisible(live);
        detailPrioUp.setVisible(live);
        detailSection.setBounds(p.x() + 6, p.y() + 34, p.width() / 2, 8);
        detailTiming.setBounds(p.x() + p.width() / 2, p.y() + 34, p.width() / 2 - 6, 8);
        detailList.setBounds(p.x() + 8, p.y() + 45, p.width() - 14, Math.max(10, p.height() - 45 - 24));
        final int cw = (lastFont == null ? 30 : lastFont.width(detailClose.label())) + 12;
        detailClose.setBounds(p.right() - cw - 4, p.bottom() - 15, cw, 13);
        final int xw = (lastFont == null ? 36 : lastFont.width(detailCancel.label())) + 12;
        detailCancel.setBounds(p.x() + 6, p.bottom() - 15, xw, 13);
        detailCancel.setVisible(live);
    }

    private void renderDetailRow(final GuiGraphics g, final UiContext ctx, final DetailRow row, final int index,
                                 final int x, final int y, final int w, final int h, final boolean hovered,
                                 final boolean selected) {
        final Font font = ctx.font();
        final int rightW = font.width(row.right());
        Draw.text(g, font, Texts.clip(font, row.left(), w - rightW - 6), x, y, ctx.skin().text());
        Draw.text(g, font, row.right(), x + w - rightW, y, row.color());
    }

    @Override
    public boolean modalActive() {
        return renamePopup.isOpen() || detailPopup.isOpen() || services.modalOpen() || addressingDialog() != null;
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y,
                            final int width, final int height, final int mouseX, final int mouseY) {
        if (renamePopup.isOpen()) {
            renamePopup.renderIn(g, new UiContext(skin, font, mouseX, mouseY, 0f), x, y, width, height);
            renderRenameHint(g, font);
            return;
        }
        if (!detailPopup.isOpen()) {
            if (services.modalOpen()) {
                services.renderModal(g, new UiContext(skin, font, mouseX, mouseY, 0f), x, y, width, height);
            } else if (addressingDialog() != null) {
                addressing.renderModal(g, new UiContext(skin, font, mouseX, mouseY, 0f), x, y, width, height);
            }
            return;
        }
        detailPopup.renderIn(g, new UiContext(skin, font, mouseX, mouseY, 0f), x, y, width, height);
        // The rule between the header and the stages.
        g.fill(detailPopup.x() + 6, detailPopup.y() + 30, detailPopup.right() - 6, detailPopup.y() + 31, skin.edge());
    }

    private int subStateColor(final byte state) {
        return switch (state) {
            case OperationRecord.SubRow.SUB_COMPLETED, OperationRecord.SubRow.SUB_STREAMING -> colours().good();
            case OperationRecord.SubRow.SUB_READING -> colours().warn();
            case OperationRecord.SubRow.SUB_FAILED -> colours().bad();
            default -> skin.dim();
        };
    }

    private static String cpuClock(final int mhz) {
        return mhz >= 1000 ? String.format(Locale.ROOT, "%.2f GHz", mhz / 1000.0) : mhz + " MHz";
    }

    private static String statusLabel(final byte status) {
        return ProcessList.statusLabel(status);
    }

    private int statusColor(final byte status) {
        return ProcessList.statusColour(status, skin);
    }

    private static int kindColor(final int kind) {
        return switch (kind) {
            case NetworkNodeInfo.KIND_SERVER, NetworkNodeInfo.KIND_WAN_GATEWAY -> colours().server();
            case NetworkNodeInfo.KIND_SUBFRAME -> colours().subframe();
            case NetworkNodeInfo.KIND_PC -> colours().personalComputer();
            case NetworkNodeInfo.KIND_CRAFTING -> colours().crafting();
            case NetworkNodeInfo.KIND_SUPERCOMPUTER, NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE ->
                    colours().supercomputer();
            case NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT -> colours().clusterManagement();
            default -> colours().mainframe();
        };
    }

    // input

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final Popup dialog = openDialog();
        if (dialog != null) {
            dialog.mouseClicked(mouseX, mouseY, button);
            return;
        }
        root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final Popup dialog = openDialog();
        if (dialog != null) {
            dialog.mouseDragged(mouseX, mouseY, button);
        } else {
            root.mouseDragged(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final Popup dialog = openDialog();
        if (dialog != null) {
            dialog.mouseReleased(mouseX, mouseY, button);
        } else {
            root.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        final Popup dialog = openDialog();
        if (dialog != null) {
            return dialog.mouseScrolled(lastMouseX, lastMouseY, delta);
        }
        if (root.mouseScrolled(lastMouseX, lastMouseY, delta)) {
            return true;
        }
        // The wheel anywhere in the window moves the tab's list.
        final int step = delta > 0 ? -1 : 1;
        if (tab == TAB_LOG) {
            if (showingEvents) {
                events.scroll(step);
            } else {
                logList.setScroll(logList.scroll() + step);
            }
            return true;
        }
        if (tab == TAB_PROCESSES) {
            processes.scrollBy(step);
            return true;
        }
        if (tab == TAB_HARDWARE) {
            hwList.setScroll(hwList.scroll() + step);
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        final Popup dialog = openDialog();
        if (dialog != null) {
            return dialog.keyPressed(key, scanCode, modifiers);
        }
        return typingTab() && root.keyPressed(key, scanCode, modifiers);
    }

    /*
     * The network's name is typed in the Rename network dialog, the Wi-Fi's name and password in the Wireless tab's
     * fields, and addresses, hostnames, domains and names in the Addressing tab's, while their tab shows: a field of a
     * tab that is hidden keeps the keyboard but must not take what is typed.
     */
    @Override
    public boolean takesTyping() {
        if (renamePopup.isOpen() || addressingDialog() != null) {
            return true;
        }
        return openDialog() == null && typingTab() && IDesktopApp.typingIn(root);
    }

    @Override
    public boolean charTyped(final char c) {
        if (renamePopup.isOpen()) {
            return renamePopup.charTyped(c);
        }
        final Popup typedIn = addressingDialog();
        if (typedIn != null) {
            return typedIn.charTyped(c);
        }
        return openDialog() == null && typingTab() && root.charTyped(c);
    }

    /* The dialog open over the Addressing tab, a certificate's to issue or an authority's to set up; null for none. */
    @Nullable
    private Popup addressingDialog() {
        return tab == TAB_ADDRESSING ? addressing.openDialog() : null;
    }

    /* Whether the tab showing has fields of its own to type in. */
    private boolean typingTab() {
        return tab == TAB_WIRELESS || tab == TAB_ADDRESSING;
    }

    /**
     * The dialog that takes the window's clicks and keys while it is open: the Rename network dialog, an Operation's
     * detail, a service's, or a certificate's.
     */
    @Nullable
    private Popup openDialog() {
        if (renamePopup.isOpen()) {
            return renamePopup;
        }
        if (detailPopup.isOpen()) {
            return detailPopup;
        }
        final Popup service = services.openDialog();
        return service != null ? service : addressingDialog();
    }

    private static Colours colours() {
        return PALETTE.get();
    }

    /* An access point of the example network: its name, where it stands, its standard, and how many are on it. */
    private static NetworkWirelessPayload.Point examplePoint(final String name, final BlockPos pos,
                                                             final WirelessStandard standard, final int devices) {
        return new NetworkWirelessPayload.Point(name, pos, EraCodecs.placeOf(standard.era()), standard.reachBlocks(),
                devices, true);
    }

    /**
     * The Network Manager's colours: each kind of machine on the map, what is fine, what wants the eye and what is
     * wrong, a link between machines, what dims the window behind a machine's details, the card a hovered
     * machine shows with its title and its lines, and the tint over the row of a node that lost its link.
     */
    private record Colours(int mainframe, int server, int subframe, int personalComputer, int crafting,
                           int supercomputer, int clusterManagement, int good, int warn, int bad, int link,
                           int detailDim, int card, int cardTitle, int cardText, int lostRow, int graphFill) {
    }
}
