/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.engine.EngineSwap;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.gui.layout.NetworkServicesLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.ActiveOperationsPayload;
import dev.jstech.computers.operation.payload.CancelOperationPayload;
import dev.jstech.computers.operation.payload.NetworkEventsPayload;
import dev.jstech.computers.operation.payload.NetworkManagerPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import dev.jstech.computers.operation.payload.NetworkServicesPayload;
import dev.jstech.computers.operation.payload.NetworkServicePayload;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.OperationsLogPayload;
import dev.jstech.computers.operation.payload.RequestNetworkManagerPayload;
import dev.jstech.computers.operation.payload.RequestNetworkPulsePayload;
import dev.jstech.computers.operation.payload.RequestNiOperationsPayload;
import dev.jstech.computers.operation.payload.network.NetworkAddressingPayload;
import dev.jstech.computers.operation.payload.network.NetworkWirelessPayload;
import dev.jstech.computers.operation.payload.network.RenameNetworkPayload;
import dev.jstech.computers.operation.payload.network.RenameRefusedPayload;
import dev.jstech.computers.wireless.WirelessStandard;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.component.WaitBar;
import dev.jstech.core.client.machine.MachineArt;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Network Manager, the Mainframe's own program: the whole network in one window. A rail at its side leads to its
 * places: whether the network is well, its machines, its maps, the Operations on their queues, the services, the log,
 * the figures, the addresses and names, the Wi-Fi and the hardware it all adds up to. Each system lists the places in
 * its own way ({@link NetManagerRail}).
 *
 * <p>What the pages show is asked of the Mainframe while the window is open: how the machines are once a second, and
 * the rest as a page needs it. A window drawn on a monitor's face in the world shows what was last said.
 */
public final class NetworkManagerApp implements IDesktopApp, INetManager {

    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private final NetManagerModel model;
    private final TaskHits hits = new TaskHits();
    private final Map<NetPage, INetPage> pages = new EnumMap<>(NetPage.class);
    private final NetManagerRail rail = new NetManagerRail(this::go);
    private final NetMapPage map;
    private final NetLogPage log;
    private final NetHardwarePage hardware;
    private final NetWirelessPage wireless;
    /* The engine that plans the network's work, and the addresses: pages of components of their own. */
    private final NetworkServicesView engine;
    private final NetworkAddressingView addressing;
    private final Panel root = new Panel();
    private final Label loading;
    private final WaitBar waiting;
    private final Button backToServices;
    private final OperationDetail detail;
    private final PrintDialog printDialog;
    private final Popup renamePopup;
    private final Label renameLabel;
    private final TextField renameField;
    private final Button renameOk;
    private final Button renameCancel;
    private final Every pulseRefresh = Every.startingNow(PULSE_MS);
    private final Every networkRefresh = new Every(NETWORK_MS);
    private final Every operationsRefresh = new Every(PULSE_MS);
    private OsSkin skin = OsSkin.fallback();
    private NetPage page = NetPage.OVERVIEW;
    private boolean engineShown;
    /* Why the name last asked for was refused, shown in the dialog in place of its hint; null when it was not. */
    @Nullable
    private Text renameRefusal;
    private int hintX;
    private int hintY;
    /* The machine a holographic monitor shows part by part, by node id, or null for the Map. */
    @Nullable
    private String holoParts;
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;
    private int lastMouseX;
    private int lastMouseY;
    private long faceAskedAt;
    @Nullable
    private NetworkServicesPayload servicesTaken;
    /* Showing a manual's example, which asks the Mainframe nothing. */
    private boolean example;

    /** The window's title in English, which is also the key a test opens it by. */
    public static final String TITLE = NetworkManagerAppTexts.TITLE.english();
    /** The manager's own id, whose name on the desktop its printouts say they came from. */
    private static final String PROGRAM = "jsc:network_manager";
    /* The program a machine's desktop is reached with. */
    private static final String REMOTE = "jsc:remote_desktop_connection";
    /* How much of the page is left behind an operation's own pane, in 255ths. */
    private static final int BEHIND_THE_DETAIL = 0xB0;
    private static final long PULSE_MS = 1_000L;
    private static final long NETWORK_MS = 2_000L;
    private static final int DEFAULT_W = 484;
    private static final int DEFAULT_H = 286;
    private static final int LEAST_W = 300;
    private static final int LEAST_H = 170;
    private static final int WAIT_W = 100;
    private static final int RENAME_W = 200;
    private static final int RENAME_H = 114;
    /* Where the rename dialog's hint begins under its title, and the air round its buttons. */
    private static final int HINT_TOP = 28;
    private static final int HINT_AIR = 10;
    private static final int DIALOG_BUTTON_W = 50;
    private static final int DIALOG_BUTTON_H = 11;
    /** The page shown, by its name, and the machine shown part by part, in what the window says of itself. */
    public static final String PAGE_FIELD = "page";
    public static final String PARTS_FIELD = "parts";
    /* The network a manual's picture shows, its short id, its name and its Wi-Fi's password. */
    private static final String EXAMPLE_ID = "4f2a";
    private static final String EXAMPLE_NETWORK = "Workshop";
    private static final String EXAMPLE_PASSWORD = "tin-roof-7";
    /* How many Mainframes' answers are kept: more than a player ever has in sight. */
    private static final int KEPT = 64;

    private static final ProgramWindows<NetworkManagerApp> WINDOWS = new ProgramWindows<>();
    /*
     * The Mainframes' last answers, by Mainframe: a window drawn on a monitor's face in the world shows its own's,
     * kept between two, rather than an empty window until somebody opens the screen.
     */
    private static final Map<IHostAddress, NetworkManagerPayload> SNAPSHOTS = kept();
    private static final Map<IHostAddress, NetworkPulsePayload> PULSES = kept();
    private static final Map<IHostAddress, NetworkServicesPayload> SERVICES = kept();

    public NetworkManagerApp(final IHostAddress host, final IHostAddress monitorPos) {
        this.host = host;
        this.monitorPos = monitorPos;
        this.model = new NetManagerModel(host);
        this.printDialog = new PrintDialog(host, this);
        this.map = new NetMapPage(this.model, this);
        this.log = new NetLogPage(this.model, this, this, this.printDialog,
                () -> ActiveDesktop.windowName(PROGRAM));
        this.hardware = new NetHardwarePage(this.model);
        this.wireless = new NetWirelessPage(host);
        this.engine = new NetworkServicesView(host);
        this.addressing = new NetworkAddressingView(host, this.root::focus);
        this.pages.put(NetPage.OVERVIEW, new NetOverviewPage(this.model, this));
        this.pages.put(NetPage.DEVICES, new NetDevicesPage(this.model, this));
        this.pages.put(NetPage.MAP, this.map);
        this.pages.put(NetPage.OPERATIONS, new NetOperationsPage(this.model, this));
        this.pages.put(NetPage.SERVICES, new NetServicesPage(this.model, this, () -> this.showEngine(true),
                this.engine::hasState));
        this.pages.put(NetPage.LOG, this.log);
        this.pages.put(NetPage.STATS, new NetStatsPage(this.model));
        this.pages.put(NetPage.ADDRESSING, new NetAddressesPage(this.model, this.addressing));
        this.pages.put(NetPage.WIRELESS, this.wireless);
        this.pages.put(NetPage.HARDWARE, this.hardware);
        this.loading = this.root.add(new Label(GameText.resolve(NetworkManagerTexts.LOADING), Label.Tone.DIM));
        this.waiting = this.root.add(new WaitBar());
        this.root.add(this.engine.component());
        this.root.add(this.addressing.component());
        this.root.add(this.wireless.component());
        this.backToServices = this.root.add(new Button(GameText.resolve(NetManagerTexts.BACK_TO_ALL),
                () -> this.showEngine(false)));
        this.detail = new OperationDetail(host, monitorPos, this.model::running,
                MachineArt.alpha(NetManagerPalette.get().card(), BEHIND_THE_DETAIL));
        this.renamePopup = new RenamePopup().setLayouter(this::layoutRename);
        this.renameLabel = this.renamePopup.add(new Label(GameText.resolve(NetworkManagerTexts.RENAME_LABEL)));
        this.renameField = this.renamePopup.add(new TextField(NetworkNames.MOST));
        this.renameOk = this.renamePopup.add(new Button(GameText.resolve(NetworkManagerTexts.OK), this::applyRename)
                .setPrimary(true));
        this.renameCancel = this.renamePopup.add(new Button(GameText.resolve(NetworkManagerTexts.CANCEL),
                this.renamePopup::close));
        WINDOWS.ask(host, this, new RequestNetworkManagerPayload(host));
        this.requestOperations();
    }

    // what the server says

    /** Hands a network snapshot to the windows of its Mainframe, and keeps it for the faces showing one. */
    public static void accept(final NetworkManagerPayload payload) {
        SNAPSHOTS.put(payload.hostPos(), payload);
        WINDOWS.each(payload.hostPos(), window -> window.model.accept(payload));
    }

    /** Hands how the network and its machines are to the windows of its Mainframe, and keeps it for the faces. */
    public static void acceptPulse(final NetworkPulsePayload payload) {
        PULSES.put(payload.hostPos(), payload);
        WINDOWS.each(payload.hostPos(), window -> window.model.accept(payload));
    }

    /** Hands what the engine's page shows to the windows of that Mainframe, and keeps it for the faces. */
    public static void acceptServices(final NetworkServicesPayload payload) {
        SERVICES.put(payload.hostPos(), payload);
        WINDOWS.each(payload.hostPos(), window -> {
            window.engine.accept(payload);
            window.servicesTaken = payload;
        });
    }

    /** Tells {@code model} what its computer was last told of the network, where that is news to it. */
    static void feed(final NetManagerModel model) {
        final NetworkManagerPayload network = SNAPSHOTS.get(model.host());
        if (network != null && network != model.network()) {
            model.accept(network);
        }
        final NetworkPulsePayload pulse = PULSES.get(model.host());
        if (pulse != null && pulse != model.pulse()) {
            model.accept(pulse);
        }
    }

    /** Forgets every Mainframe's answers, as a world is left. */
    public static void forget() {
        SNAPSHOTS.clear();
        PULSES.clear();
        SERVICES.clear();
    }

    /** Hands what the Wireless page shows to the windows of its Mainframe. */
    public static void acceptWireless(final NetworkWirelessPayload payload) {
        WINDOWS.each(payload.hostPos(), window -> window.wireless.accept(payload));
    }

    /** Hands what the Addressing page shows to the windows of its Mainframe. */
    public static void acceptAddressing(final NetworkAddressingPayload payload) {
        WINDOWS.each(payload.hostPos(), window -> window.addressing.accept(payload));
    }

    /** Opens the Rename network dialog again on a name the server refused, in the window that asked for it. */
    public static void acceptRenameRefused(final RenameRefusedPayload payload) {
        final NetworkManagerApp window = WINDOWS.asker(payload.hostPos());
        if (window != null) {
            window.openRename(payload.name(), payload.reason());
        }
    }

    /** Hands the live in-flight Operations (and craft-slot capacity) to the windows of that Mainframe. */
    public static void acceptActiveOps(final ActiveOperationsPayload payload) {
        WINDOWS.each(payload.host(), window -> {
            window.model.running(payload.operations());
            window.hardware.crafts(payload.scSlotsUsed(), payload.scSlotsTotal());
            window.detail.refresh();
        });
    }

    /** Hands the recent Operations log to its windows; it arrives newest-first, as the Mainframe keeps it. */
    public static void acceptOpsLog(final OperationsLogPayload payload) {
        WINDOWS.each(payload.host(), window -> window.model.logged(payload.operations()));
    }

    /**
     * Hands what the network's event log shows to the window that asked: an answer may say only that nothing changed
     * since what that window has, which says nothing to another.
     */
    public static void acceptEvents(final NetworkEventsPayload payload) {
        final NetworkManagerApp window = WINDOWS.asker(payload.hostPos());
        if (window != null) {
            window.log.accept(payload);
        }
    }

    /** The machines the Network Manager of {@code host} was last told of, for a holographic monitor's volume. */
    public static List<NetworkNodeInfo> nodesOf(final IHostAddress host) {
        final NetworkManagerPayload snapshot = SNAPSHOTS.get(host);
        return snapshot == null ? List.of() : snapshot.nodes();
    }

    // what the pages ask of the window

    @Override
    public void go(final NetPage to) {
        final INetPage left = this.pages.get(this.page);
        if (left != null && left.search() != null) {
            left.search().leave();
        }
        this.page = to;
        this.holoParts = null;
        this.detail.popup().close();
        this.engine.closeDialogs();
        this.engineShown = false;
        switch (to) {
            case OPERATIONS, LOG, OVERVIEW -> this.requestOperations();
            case STATS -> PacketDistributor.sendToServer(new RequestNetworkManagerPayload(this.host));
            case SERVICES -> this.engine.request();
            case WIRELESS -> this.wireless.request();
            case ADDRESSING -> this.addressing.request();
            default -> {
            }
        }
        if (to == NetPage.LOG) {
            WINDOWS.asks(this.host, this);
            this.log.request();
        }
    }

    @Override
    public void showCertificates() {
        this.go(NetPage.ADDRESSING);
        this.addressing.show(NetworkAddressingView.Part.CERTIFICATES);
    }

    @Override
    public void rename() {
        if (this.model.network() != null && !this.model.network().networkId().isEmpty()) {
            this.openRename(this.model.network().networkName(), null);
        }
    }

    @Override
    public void detail(final OperationRecord operation) {
        this.detail.open(operation, this.lastX, this.lastY, this.lastW, this.lastH);
    }

    @Override
    public void cancel(final OperationRecord operation) {
        PacketDistributor.sendToServer(new CancelOperationPayload(this.host, this.monitorPos, operation.id()));
    }

    @Override
    public void connect(final String id) {
        final NetManagerModel.Machine machine = this.model.machine(id);
        if (machine != null) {
            ActiveDesktop.openApp(REMOTE, new RdcApp(this.host).reaching(machine.hostname().isEmpty()
                    ? machine.address() : machine.hostname()));
        }
    }

    @Override
    public void renameMachine(final String id) {
        this.address(id);
        this.addressing.editName();
    }

    @Override
    public void onTheMap(final String id) {
        this.go(NetPage.MAP);
        this.map.showOnFloor(id);
    }

    @Override
    public void address(final String id) {
        this.go(NetPage.ADDRESSING);
        this.addressing.pick(id);
    }

    @Override
    public void service(final String id, final String program, final boolean run) {
        // A network has one engine: starting another takes the work from the first, which is asked before.
        if (run && this.engine.takesOver(program)) {
            this.showEngine(true);
            this.engine.askTakeOver(program);
            return;
        }
        PacketDistributor.sendToServer(new NetworkServicePayload(this.host, id, program, run));
    }

    // the program

    @Override
    public void onRestored() {
        WINDOWS.ask(this.host, this, new RequestNetworkManagerPayload(this.host));
        this.requestOperations();
    }

    @Override
    public String title() {
        return GameText.resolve(NetworkManagerAppTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return DEFAULT_W;
    }

    @Override
    public int defaultHeight() {
        return DEFAULT_H;
    }

    @Override
    public int minWidth() {
        return LEAST_W;
    }

    @Override
    public int minHeight() {
        return LEAST_H;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    /** Until the network answers, the program can do nothing, which the pointer shows. */
    @Override
    public boolean waiting() {
        return this.model.network() == null;
    }

    /**
     * The page, the machine picked and what was put in every page. A holographic monitor in the world goes by the page
     * and by whose parts are looked at, which it draws as a volume.
     */
    @Override
    public void shares(final SharedFields fields) {
        fields.one(PAGE_FIELD, () -> this.page, this::go, NetPage.values())
                .on("engine", () -> this.engineShown, this::showEngine)
                .text(PARTS_FIELD, () -> this.holoParts, told -> this.holoParts = told.isEmpty() ? null : told)
                .text("machine", this.model::picked, this.model::pick);
        this.pages.forEach((which, page) -> {
            final String name = which.name().toLowerCase(Locale.ROOT);
            page.shares(fields, name + '_');
            if (page.search() != null) {
                fields.text(name, page.search()::words, page.search()::show);
            }
        });
        fields.dialog("rename", this.renamePopup).panel("parts_of_it", this.root);
    }

    /** Shows the machine {@code id} part by part on a holographic monitor, or no longer for null. */
    @Override
    public void showParts(@Nullable final String id) {
        this.holoParts = id;
    }

    @Override
    @Nullable
    public String partsShown() {
        return this.holoParts;
    }

    /**
     * {@code wireless}: the Wi-Fi of a network that asks its password, with three access points, one of an older era
     * and one with nobody on it, as a manual pictures it. {@code services}: the engine that plans the network's work.
     */
    @Override
    public void showExample(final String shown) {
        if (!"wireless".equals(shown) && !"services".equals(shown)) {
            return;
        }
        this.example = true;
        this.model.accept(new NetworkManagerPayload(this.host, EXAMPLE_ID, EXAMPLE_NETWORK, List.of(),
                NetworkManagerPayload.Hardware.EMPTY, NetworkManagerPayload.Statistics.EMPTY));
        if ("services".equals(shown)) {
            this.page = NetPage.SERVICES;
            this.engineShown = true;
            this.engine.accept(ServicesExample.of(this.host));
            return;
        }
        this.page = NetPage.WIRELESS;
        this.wireless.accept(new NetworkWirelessPayload(this.host, EXAMPLE_NETWORK, EXAMPLE_PASSWORD, true, List.of(
                examplePoint("AP-7f3a", new BlockPos(118, 74, -36), WirelessStandard.STANDARD, 2),
                examplePoint("AP-c21e", new BlockPos(96, 74, -22), WirelessStandard.STANDARD, 1),
                examplePoint("AP-90bd", new BlockPos(147, 71, -45), WirelessStandard.TRANSITION, 0)), List.of(
                exampleDevice("Alex (Nebula S10)", NetworkNodeInfo.KIND_SMARTPHONE, "AP-7f3a", 6, 82),
                exampleDevice("Sam (qPhone X)", NetworkNodeInfo.KIND_SMARTPHONE, "AP-7f3a", 21, 40),
                exampleDevice("workbench", NetworkNodeInfo.KIND_PC, "AP-c21e", 9, -1))));
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.lastX = x;
        this.lastY = y;
        this.lastW = width;
        this.lastH = height;
        this.lastMouseX = mouseX;
        this.lastMouseY = mouseY;
        this.keepFresh();
        this.hits.clear();
        final PagePen pen = new PagePen(g, font, this.skin, this.hits, mouseX, mouseY);
        g.fill(x, y, x + width, y + height, pen.page());
        final boolean ready = this.model.network() != null;
        final int railW = NetManagerRail.widthIn(width);
        final int px = x + railW;
        final int pw = width - railW;
        this.rail.render(pen, x, y, railW, height, this.page, ready ? this.model.networkName() : "",
                this.model.era(), PagePen.say(NetManagerTexts.MACHINES.of(this.model.machines().size())));
        this.loading.setVisible(!ready);
        this.loading.setBounds(px + 8, y + 8, pw - 16, 8);
        this.waiting.setVisible(!ready);
        this.waiting.setBounds(px + 8, y + 19, Math.min(pw - 16, WAIT_W), 7);
        final boolean engineNow = ready && this.page == NetPage.SERVICES && this.engineShown;
        final boolean addresses = ready && this.page == NetPage.ADDRESSING;
        this.backToServices.setVisible(engineNow);
        final int backW = font.width(this.backToServices.label()) + 12;
        this.backToServices.setBounds(px + 6, y + 5, backW, 12);
        this.engine.layout(px + 6, y + 21, pw - NetworkServicesLayout.WINDOW_PAD, height - 25, engineNow, this.skin,
                font);
        this.addressing.layout(px, y, pw, height, addresses, this.skin, font);
        this.wireless.shown(ready && this.page == NetPage.WIRELESS);
        final INetPage shown = this.pages.get(this.page);
        if (ready && shown != null && !engineNow) {
            Draw.pushScissor(g, px, y, px + pw, y + height);
            try {
                shown.render(pen, px, y, pw, height);
            } finally {
                Draw.popScissor(g);
            }
        }
        this.root.render(g, new UiContext(this.skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    public void renderTooltip(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY) {
        // What a machine on the Map is, its page draws beside the pointer itself.
    }

    @Override
    public boolean modalActive() {
        return this.openDialog() != null;
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mouseX, final int mouseY) {
        final UiContext ctx = new UiContext(this.skin, font, mouseX, mouseY, 0f);
        if (this.renamePopup.isOpen()) {
            this.renamePopup.renderIn(g, ctx, x, y, width, height);
            this.renderRenameHint(g, font);
        } else if (this.detail.isOpen()) {
            this.detail.render(g, ctx, this.skin, x, y, width, height);
        } else if (this.engine.modalOpen()) {
            this.engine.renderModal(g, ctx, x, y, width, height);
        } else if (this.addressingDialog() != null) {
            this.addressing.renderModal(g, ctx, x, y, width, height);
        }
    }

    // input

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final Popup dialog = this.openDialog();
        if (dialog != null) {
            dialog.mouseClicked(mouseX, mouseY, button);
            return;
        }
        final SearchBox search = this.search();
        if (search != null) {
            search.leave();
        }
        if (this.root.mouseClicked(mouseX, mouseY, button) || this.hits.press(mouseX, mouseY, button)) {
            return;
        }
        if (this.page == NetPage.MAP && mouseX >= this.lastX + NetManagerRail.widthIn(this.lastW)) {
            this.map.grab(mouseX, mouseY);
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final Popup dialog = this.openDialog();
        if (dialog != null) {
            dialog.mouseDragged(mouseX, mouseY, button);
        } else if (this.page != NetPage.MAP || !this.map.drag(mouseX, mouseY)) {
            this.root.mouseDragged(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.map.letGo();
        final Popup dialog = this.openDialog();
        if (dialog != null) {
            dialog.mouseReleased(mouseX, mouseY, button);
        } else {
            this.root.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        final Popup dialog = this.openDialog();
        if (dialog != null) {
            return dialog.mouseScrolled(this.lastMouseX, this.lastMouseY, delta);
        }
        if (this.root.mouseScrolled(this.lastMouseX, this.lastMouseY, delta)) {
            return true;
        }
        final INetPage shown = this.pages.get(this.page);
        return shown != null && !this.engineShown && shown.scrolled(delta > 0 ? 1 : -1);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        final Popup dialog = this.openDialog();
        if (dialog != null) {
            return dialog.keyPressed(key, scanCode, modifiers);
        }
        final SearchBox search = this.search();
        return search != null && search.keyPressed(key, modifiers)
                || this.typingPage() && this.root.keyPressed(key, scanCode, modifiers);
    }

    /*
     * The network's name is typed in the Rename network dialog, the Wi-Fi's name and password in their fields, and
     * addresses, hostnames, domains and names in the Addressing page's, while their page shows: a field of a page that
     * is hidden keeps the keyboard but must not take what is typed.
     */
    @Override
    public boolean takesTyping() {
        if (this.renamePopup.isOpen() || this.addressingDialog() != null) {
            return true;
        }
        final SearchBox search = this.search();
        return this.openDialog() == null && (search != null && search.typing()
                || this.typingPage() && IDesktopApp.typingIn(this.root));
    }

    @Override
    public boolean charTyped(final char c) {
        if (this.renamePopup.isOpen()) {
            return this.renamePopup.charTyped(c);
        }
        final Popup typedIn = this.addressingDialog();
        if (typedIn != null) {
            return typedIn.charTyped(c);
        }
        if (this.openDialog() != null) {
            return false;
        }
        final SearchBox search = this.search();
        return search != null && search.charTyped(c) || this.typingPage() && this.root.charTyped(c);
    }

    // for tests

    /** Whether the Addressing page has heard from the Mainframe; for tests. */
    public boolean addressingReady() {
        return this.addressing.hasState();
    }

    /** How many computers the Addressing page lists; for tests. */
    public int addressingRows() {
        return this.addressing.rows();
    }

    /** Shows the Addressing page's DNS part, or its Addresses; for tests. */
    public void addressingPage(final boolean dns) {
        this.addressing.show(dns ? NetworkAddressingView.Part.DNS : NetworkAddressingView.Part.ADDRESSES);
    }

    /** Shows the Addressing page's Port forwarding; for tests. */
    public void addressingPorts() {
        this.addressing.show(NetworkAddressingView.Part.PORTS);
    }

    /** The port forwarding rules shown, each as "name outside protocol inside on"; for tests. */
    public List<String> forwardingRules() {
        final NetworkAddressingPayload data = this.addressing.data();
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

    /** Why the last thing done on the Addressing page was refused, empty when it was not; for tests. */
    public String addressingNotice() {
        return GameText.resolve(this.addressing.notice());
    }

    /**
     * The centre of a button or field of the Port forwarding page ({@code add}, {@code name}, {@code outside},
     * {@code inside}, {@code insidePort}, {@code protocol}, {@code ok}, {@code remove}), or null while it is hidden.
     */
    @Nullable
    public int[] portsPartCenter(final String part) {
        final UiComponent found = this.addressing.ports().part(part);
        return found == null || !found.visible() ? null : found.center();
    }

    /** The centre of the Port forwarding page's rule {@code index}, from the last frame drawn; for tests. */
    public int[] forwardingRulePoint(final int index) {
        return this.addressing.rulePoint(index);
    }

    /** The network's name as the rail heads its places with it, or what the Certificates page says of it; for tests. */
    public String networkLine() {
        final String said = this.page == NetPage.ADDRESSING && this.model.network() != null
                ? this.addressing.headerLine(this.model.network().networkId()) : "";
        return said.isEmpty() ? this.model.networkName() : said;
    }

    /** Shows the Addressing page's Certificates; for tests. */
    public void addressingCertificates() {
        this.addressing.show(NetworkAddressingView.Part.CERTIFICATES);
    }

    /** The certificates the Certificates page lists, each as "name expires state"; for tests. */
    public List<String> certificates() {
        final NetworkAddressingPayload data = this.addressing.data();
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
        final NetworkAddressingPayload data = this.addressing.data();
        return data == null ? "" : data.authority().name();
    }

    /**
     * The centre of a button, field or choice of the Certificates page or its dialogs ({@code authority},
     * {@code issue}, {@code renew}, {@code revoke}, {@code for}, {@code also}, {@code issueOk}, {@code picker},
     * {@code setUp}), or null while it is hidden.
     */
    @Nullable
    public int[] certificatesPartCenter(final String part) {
        final UiComponent found = this.addressing.certificates().part(part);
        return found == null || !found.visible() ? null : found.center();
    }

    /** The centre of length {@code index} of the Issue dialog: 90 days, 365 days, no limit; for tests. */
    public int[] certificateValidityPoint(final int index) {
        return this.addressing.certificates().validityPoint(index);
    }

    /** The names the Set up dialog's list offers; for tests. */
    public List<String> certificateServers() {
        return this.addressing.certificates().serverNames();
    }

    /** The centre of the server called {@code name} in the Set up dialog's open list, or null; for tests. */
    @Nullable
    public int[] certificateServerPoint(final String name) {
        return this.addressing.certificates().pickerRow(name);
    }

    /** The centre of the Certificates page's certificate {@code index}, from the last frame drawn; for tests. */
    public int[] certificatePoint(final int index) {
        return this.addressing.certificatePoint(index);
    }

    /** Where the Wi-Fi's {@code "name"} field, {@code "password"} field or {@code "apply"} stands; for tests. */
    public int[] wirelessPoint(final String what) {
        return this.wireless.point(what);
    }

    /** Whether the Wireless page has heard from the Mainframe; for tests. */
    public boolean wirelessReady() {
        return this.wireless.hasState();
    }

    /** Whether the page of the network's engine has heard from the Mainframe; for tests. */
    public boolean servicesReady() {
        return this.engine.hasState();
    }

    /** Shows the engine that plans the network's work, or every service again. */
    public void showEngine(final boolean shown) {
        this.engineShown = shown;
        if (shown) {
            this.engine.request();
        }
    }

    /** The state of the engine on its card, one of {@link NetworkServicesPayload}'s; for tests. */
    public byte servicesEngineState() {
        return this.engine.engineState();
    }

    /** The step a replacement of the engine is on, or {@code null}; for tests. */
    @Nullable
    public EngineSwap.Step servicesReplacementStep() {
        return this.engine.replacementStep();
    }

    public boolean servicesChooserOpen() {
        return this.engine.chooserOpen();
    }

    public boolean servicesProgressOpen() {
        return this.engine.progressOpen();
    }

    /** The centre of one of the engine's buttons ({@code stop}, {@code start}, {@code replace}); for tests. */
    public int[] servicesButtonPoint(final String which) {
        return this.engine.buttonPoint(which);
    }

    /** The centre of the dialog's line for an engine, by its package; for tests. */
    public int[] servicesOptionPoint(final String program) {
        return this.engine.optionPoint(program);
    }

    /** The centre of the dialog's Replace or Start button; for tests. */
    public int[] servicesConfirmPoint() {
        return this.engine.confirmPoint();
    }

    /**
     * The centre of a place in the rail by its name ({@code overview}, {@code devices}, {@code map}, {@code processes},
     * {@code services}, {@code log}, {@code stats}, {@code addressing}, {@code wireless}, {@code hardware}); for tests.
     */
    public int[] tabPoint(final String which) {
        return this.pointOf("page." + which);
    }

    /** Opens the place of that name; for tests. */
    public void revealTab(final String which) {
        final NetPage found = NetPage.byId(which);
        this.go(found == null ? NetPage.DEVICES : found);
    }

    /** The middle of whatever the page drew last under {@code id}, or the window's corner for nothing; for tests. */
    public int[] pointOf(final String id) {
        final int[] at = this.hits.centre(id);
        return at == null ? new int[] {this.lastX, this.lastY} : at;
    }

    /** The Operations in flight the window knows of; for tests. */
    public List<OperationRecord> processesShown() {
        return this.model.running();
    }

    /** The middle of the Operations page's row {@code index}; for tests. */
    public int[] processRowPoint(final int index) {
        return this.pointOf("operation." + index);
    }

    /** Whether an Operation's detail is open; for tests. */
    public boolean detailOpen() {
        return this.detail.isOpen();
    }

    /** The centre of the detail's Cancel, shown for an Operation still in flight; for tests. */
    public int[] detailCancelPoint() {
        return this.detail.cancelPoint();
    }

    /** The Operations the Log lists, newest first; for tests. */
    public List<OperationRecord> logShown() {
        return this.log.operations();
    }

    /** The nodes as the window has them, with their links; for tests. */
    public List<NetworkNodeInfo> nodesShown() {
        return this.model.machines().stream().map(NetManagerModel.Machine::node).toList();
    }

    /** The middle of a machine on the Map as last drawn, by its short id, or null; for tests. */
    @Nullable
    public int[] mapNodePoint(final String id) {
        return this.map.pointOf(id);
    }

    /** The network's events the Log shows now, newest first; for tests. */
    public List<NetworkEventsPayload.Row> eventRows() {
        return this.log.shown();
    }

    /** Whether the server has answered what the event log holds; for tests. */
    public boolean eventsAnswered() {
        return this.log.answered();
    }

    /** The centre of the Log's switch to the events, or to the Operations that are over; for tests. */
    public int[] logViewPoint(final boolean showEvents) {
        return this.pointOf(showEvents ? "log.events" : "log.operations");
    }

    /** The centre of the Log's Save as; for tests. */
    public int[] exportPoint() {
        return this.pointOf("export");
    }

    /** Shows only the events of {@code level}, or every level for null; for tests. */
    public void showEventLevel(@Nullable final EventLevel level) {
        this.log.showLevel(level);
    }

    /** The Log as it is saved; for tests. */
    public String exportText() {
        return this.log.exportText();
    }

    /** The system's file dialog the Log's Save as opens; for tests. */
    public FileDialog exportDialog() {
        return this.log.exportDialog();
    }

    /** Where the Log was last saved to, or null before any; for tests. */
    @Nullable
    public String exportedPath() {
        return this.log.exportedPath();
    }

    /*
     * Asks again for what the page shows: how the machines are once a second, the Operations with them where they are
     * told, and the network itself every other second. On a monitor's face, what was last said stands in for it.
     */
    private void keepFresh() {
        if (this.example) {
            return;
        }
        if (OffscreenDesktop.drawingFace()) {
            this.showOnFace();
            return;
        }
        if (this.pulseRefresh.due()) {
            PacketDistributor.sendToServer(new RequestNetworkPulsePayload(this.host, this.model.picked()));
        }
        if (this.networkRefresh.due()) {
            PacketDistributor.sendToServer(new RequestNetworkManagerPayload(this.host));
        }
        if (this.operationsRefresh.due() && (this.page == NetPage.OVERVIEW || this.page == NetPage.OPERATIONS
                || this.page == NetPage.LOG || this.page == NetPage.STATS || this.page == NetPage.HARDWARE
                || this.page == NetPage.MAP)) {
            this.requestOperations();
        }
    }

    private void showOnFace() {
        final NetworkManagerPayload last = SNAPSHOTS.get(this.host);
        if (last != null && last != this.model.network()) {
            this.model.accept(last);
        }
        final NetworkPulsePayload pulse = PULSES.get(this.host);
        if (pulse != null && pulse != this.model.pulse()) {
            this.model.accept(pulse);
        }
        final NetworkServicesPayload served = SERVICES.get(this.host);
        if (served != null && served != this.servicesTaken) {
            this.engine.accept(served);
            this.servicesTaken = served;
        }
        if (FaceReach.due(this.host, this.faceAskedAt, Util.getMillis(), 0L)) {
            this.faceAskedAt = Util.getMillis();
            PacketDistributor.sendToServer(new RequestNetworkManagerPayload(this.host));
            PacketDistributor.sendToServer(new RequestNetworkPulsePayload(this.host, ""));
            this.engine.request();
        }
    }

    private void requestOperations() {
        PacketDistributor.sendToServer(new RequestNiOperationsPayload(this.host, this.monitorPos));
    }

    @Nullable
    private SearchBox search() {
        final INetPage shown = this.pages.get(this.page);
        return shown == null || this.engineShown ? null : shown.search();
    }

    /* The dialog open over the Addressing page, a certificate's to issue or an authority's to set up; null for none. */
    @Nullable
    private Popup addressingDialog() {
        return this.page == NetPage.ADDRESSING ? this.addressing.openDialog() : null;
    }

    private boolean typingPage() {
        return this.page == NetPage.WIRELESS || this.page == NetPage.ADDRESSING;
    }

    /* The dialog that takes the window's clicks and keys while it is open, or null. */
    @Nullable
    private Popup openDialog() {
        if (this.renamePopup.isOpen()) {
            return this.renamePopup;
        }
        if (this.detail.isOpen()) {
            return this.detail.popup();
        }
        final Popup service = this.engine.openDialog();
        return service != null ? service : this.addressingDialog();
    }

    /* Opens the Rename network dialog on {@code name}, all of it selected to be typed over, saying why it is back. */
    private void openRename(final String name, @Nullable final Text refused) {
        this.renameRefusal = refused;
        this.renameField.set(name);
        // As tall as what it says takes, its title and its buttons round that.
        this.renamePopup.setPreferredSize(RENAME_W, this.renamePopup.contentTop() - this.renamePopup.y() + HINT_TOP
                + this.renameHint(Minecraft.getInstance().font).size() * Minecraft.getInstance().font.lineHeight
                + DIALOG_BUTTON_H + HINT_AIR);
        this.renamePopup.open();
        this.renamePopup.placeIn(this.lastX, this.lastY, this.lastW, this.lastH);
        this.renamePopup.focus(this.renameField);
        this.renameField.selectAll();
    }

    /* Names the network as typed; an empty name takes its name away. */
    private void applyRename() {
        WINDOWS.ask(this.host, this, new RenameNetworkPayload(this.host,
                NetworkNames.clean(this.renameField.edit())));
        this.renamePopup.close();
    }

    private void layoutRename(final Popup p) {
        final int top = p.contentTop();
        this.renameLabel.setBounds(p.x() + 6, top + 2, p.width() - 12, 8);
        this.renameField.setBounds(p.x() + 6, top + 12, p.width() - 12, 12);
        this.hintX = p.x() + 6;
        this.hintY = top + HINT_TOP;
        final int by = p.bottom() - DIALOG_BUTTON_H - 5;
        this.renameCancel.setBounds(p.right() - 6 - DIALOG_BUTTON_W, by, DIALOG_BUTTON_W, DIALOG_BUTTON_H);
        this.renameOk.setBounds(p.right() - 10 - DIALOG_BUTTON_W * 2, by, DIALOG_BUTTON_W, DIALOG_BUTTON_H);
    }

    /* The dialog's hint, wrapped to its width, under the name typed; why a name was refused in its place. */
    private void renderRenameHint(final GuiGraphics g, final Font font) {
        int lineY = this.hintY;
        final int ink = this.renameRefusal != null ? NetManagerPalette.get().bad() : this.skin.dim();
        for (final FormattedText line : this.renameHint(font)) {
            Draw.text(g, font, line.getString(), this.hintX, lineY, ink, this.skin.windowBg());
            lineY += font.lineHeight;
        }
    }

    private List<FormattedText> renameHint(final Font font) {
        return font.getSplitter().splitLines(GameText.resolve(this.renameRefusal != null ? this.renameRefusal
                : NetworkManagerTexts.RENAME_HINT.text()), RENAME_W - 12, Style.EMPTY);
    }

    private static NetworkWirelessPayload.Point examplePoint(final String name, final BlockPos pos,
                                                             final WirelessStandard standard, final int devices) {
        return new NetworkWirelessPayload.Point(name, pos, EraCodecs.placeOf(standard.era()), standard.reachBlocks(),
                devices, true);
    }

    private static NetworkWirelessPayload.Device exampleDevice(final String name, final int kind, final String point,
                                                               final int blocks, final int battery) {
        return new NetworkWirelessPayload.Device(name, kind, HardwareEra.STANDARD.id(), point, blocks,
                (int) WirelessStandard.STANDARD.itemsPerTick(), battery);
    }

    /* A map of the last answers by Mainframe, letting go of the one least lately read past {@link #KEPT}. */
    private static <V> Map<IHostAddress, V> kept() {
        return HostMemory.ofLatest(KEPT, gone -> {
        });
    }

    /** The Rename network dialog: Enter names the network, as OK does. */
    private final class RenamePopup extends Popup {

        RenamePopup() {
            super(GameText.resolve(NetworkManagerTexts.RENAME_TITLE), RENAME_W, RENAME_H);
        }

        @Override
        public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                NetworkManagerApp.this.applyRename();
                return true;
            }
            return super.keyPressed(key, scanCode, modifiers);
        }
    }
}
