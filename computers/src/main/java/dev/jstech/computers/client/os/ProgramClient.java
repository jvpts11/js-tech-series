/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.web.BrowserApp;
import dev.jstech.computers.client.os.web.BrowserKind;
import dev.jstech.computers.sigma.blazar.ReadySite;
import dev.jstech.computers.gui.help.HelpForm;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.LiveInstallPayload;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.text.GameText;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The client-side half of a program: how its id maps to the desktop window it opens. The
 * platform-independent descriptor ({@code os.ProgramSpec}) lives in common; this registry supplies the
 * one thing that cannot, a factory that builds the {@link IDesktopApp} on the client. Together they are
 * the whole per-program wiring, so a new program is a common {@code ProgramSpec} plus one entry here,
 * and the launcher rail, taskbar and This PC all resolve the window through this one lookup instead of a
 * hardcoded {@code switch}.
 *
 * <p>This is the mod's own wiring, not a way in: an add-on registers its program's window through the API's
 * {@code DesktopApps}, which lands here with the program wrapped in a window the desktop knows how to hold.
 */
public final class ProgramClient {

    /** Builds a program's window from the desktop context (the host computer, its screen, and the OS id). */
    @FunctionalInterface
    public interface IDesktopAppFactory {
        IDesktopApp create(IHostAddress host, IHostAddress monitorPos, ResourceLocation osId);
    }

    private static final Map<ResourceLocation, IDesktopAppFactory> FACTORIES = new LinkedHashMap<>();

    static {
        registerBuiltins();
    }

    private ProgramClient() {
    }

    /** Registers the window factory for {@code id}; a second one for the same program replaces the first. */
    public static synchronized void register(final ResourceLocation id, final IDesktopAppFactory factory) {
        FACTORIES.put(id, factory);
    }

    /** The window factory for {@code id}, or {@code null} when the program opens no desktop window. */
    public static IDesktopAppFactory factory(final ResourceLocation id) {
        return FACTORIES.get(id);
    }

    /** Whether {@code id} opens a desktop window (i.e. has a registered factory). */
    public static boolean hasWindow(final ResourceLocation id) {
        return FACTORIES.containsKey(id);
    }

    /**
     * What the program {@code id} is called in the player's language, which is what its window calls itself when it
     * has nothing more particular to say; the id's path when no such program is registered.
     */
    public static String nameOf(final ResourceLocation id) {
        final ProgramSpec spec = OsRegistry.getProgram(id);
        return spec == null ? id.getPath() : GameText.resolve(spec.name());
    }

    /** The same for one of this mod's own programs, by the path of its id. */
    public static String nameOf(final String path) {
        return nameOf(rl(path));
    }

    private static void registerBuiltins() {
        // Built-in Frames apps.
        register(rl("network"), (host, mon, os) -> new NetworkInteractorApp(host, mon));
        // Quince calls it About This Computer, and it is its own window: the memory, or the machine in brief.
        // The Frames' System Properties, where those systems kept the machine's facts, each Frames' own tabs.
        register(rl("system_properties"), (host, mon, os) -> new SystemPropertiesApp(host, mon, os,
                onStyle(os, PanelStyle.FRAMES_XP) ? SystemPropertiesApp.Look.XP
                        : onStyle(os, PanelStyle.FRAMES_7) || onStyle(os, PanelStyle.FRAMES_10)
                        || onStyle(os, PanelStyle.FRAMES_11) ? SystemPropertiesApp.Look.MODERN
                        : SystemPropertiesApp.Look.NINETY_FIVE));
        // On the Frames This PC is the explorer's own place; the machine's facts are on Settings' System page.
        register(rl("this_pc"), (host, mon, os) -> QuinceLook.of(os, null) != null ? new QuinceAboutApp(host, os)
                : onFrames(os) ? new FilesApp(host, os.getPath(), ExplorerHome.COMPUTER, mon)
                : new ThisPcApp(host, os));
        // CDE's settings are its Style Manager, which the approved desktop keeps to what CDE itself offered.
        register(rl("settings"), (host, mon, os) -> onCde(os) ? new StyleManagerApp()
                : new SettingsApp(host, mon, os));
        // Quince's own programs (computers/docs/design/quince.md).
        register(rl("preview"), (host, mon, os) -> new PreviewApp(host));
        register(rl("qtunes"), (host, mon, os) -> new QTunesApp(host));
        register(rl("system_profiler"), (host, mon, os) -> new QuinceSystemProfilerApp(host, os));
        register(rl("quince_store"), (host, mon, os) -> new QuinceStoreApp(host, os));
        register(rl("droidix_store"), (host, mon, os) -> new DroidixStoreApp(host));
        register(rl("droidix_network"), (host, mon, os) -> new DroidixNetworkApp(host));
        // The browsers of the eras, one engine under each one's chrome (computers/docs/design/internet.md).
        for (final BrowserKind browser : BrowserKind.values()) {
            register(rl(browser.program()), (host, mon, os) -> new BrowserApp(host, browser));
        }
        register(rl("postie"), (host, mon, os) -> new PostieApp(host));
        register(rl("mirror_server"), (host, mon, os) -> new MirrorServerApp(host));
        register(rl("software_sources"), (host, mon, os) -> new SoftwareSourcesApp(host));
        register(rl("remote_desktop_connection"), (host, mon, os) -> new RdcApp(host));
        // The other systems' ways to another computer's screen, each showing the session in its own window.
        register(rl("pc_elsewhere"), (host, mon, os) -> new PcElsewhereApp(host));
        register(rl("connections"), (host, mon, os) -> new ConnectionsApp(host));
        register(rl("krdc"), (host, mon, os) -> new KrdcApp(host));
        register(rl("vnc_viewer"), (host, mon, os) -> new VncViewerApp(host));
        register(rl("screen_sharing"), (host, mon, os) -> new ScreenSharingApp(host));
        register(rl("teampeeker"), (host, mon, os) -> new TeamPeekerApp(host));
        // The ready-made websites: each one's Setup puts it on the server it runs on.
        for (final ReadySite site : ReadySite.values()) {
            register(rl(site.program()), (host, mon, os) -> new SiteSetupApp(host, site));
        }
        register(rl("server_admin"), (host, mon, os) -> new ServerAdminApp(host, os));
        // What the two Frames servers open on.
        register(rl("manage_your_server"), (host, mon, os) -> new ServerTasksApp(host, ServerTasksApp.Page.MANAGE));
        register(rl("initial_configuration"), (host, mon, os) -> new ServerTasksApp(host,
                ServerTasksApp.Page.INITIAL));
        // Linux Mint's own programs (computers/docs/design/operating-systems.md).
        register(rl("software_manager"), (host, mon, os) -> new SoftwareManagerApp(host));
        register(rl("update_manager"), (host, mon, os) -> new UpdateManagerApp(host));
        // The live desktop's Install Linux Mint opens no window of its own: the installer comes up over the session.
        register(rl("live_installer"), (host, mon, os) -> {
            PacketDistributor.sendToServer(new LiveInstallPayload(mon, host));
            return null;
        });
        // So does ChromoOS Flex's, on the desktop it is tried on.
        register(rl("chromo_installer"), (host, mon, os) -> {
            PacketDistributor.sendToServer(new LiveInstallPayload(mon, host));
            return null;
        });
        // CachyOS's welcome, which its first start opens.
        register(rl("cachyos_hello"), (host, mon, os) -> new CachyHelloApp(host));
        register(rl("calamares"), (host, mon, os) -> {
            PacketDistributor.sendToServer(new LiveInstallPayload(mon, host));
            return null;
        });
        register(rl("workstation_info"), (host, mon, os) -> new WorkstationInfoApp(host));
        // Its Devices dialog, which Devices... opens and which comes back with the session.
        register(rl("workstation_info/devices"), (host, mon, os) -> new WorkstationDevicesApp(host));
        // Help, in the form the desktop it opens on had it; Frames 95's topic window is a second window of its own.
        register(rl("help_viewer"), (host, mon, os) -> new HelpViewerApp(host, HelpViewerApp.formOf(os)));
        register(rl("help_viewer/topic"), (host, mon, os) -> new HelpViewerApp(host, HelpForm.FRAMES_95_TOPIC));
        // Frames 10's and 11's File Explorer open on their own home: Quick access, and Home.
        register(rl("files"), (host, mon, os) -> new FilesApp(host, os.getPath(),
                onStyle(os, PanelStyle.FRAMES_10) || onStyle(os, PanelStyle.FRAMES_11) ? ExplorerHome.QUICK : "",
                mon));
        register(rl("editor"), (host, mon, os) -> new EditorApp(host, os));
        register(rl("command_prompt"), (host, mon, os) -> new ShellApp(host, os));
        register(rl("megashell"), (host, mon, os) -> ShellApp.megashell(host, os));
        register(rl("printers"), (host, mon, os) -> new PrintersFolderApp(host));
        register(rl("dial_up_networking"), (host, mon, os) -> new DialUpNetworkingApp(host));
        register(rl("weather"), (host, mon, os) -> new WeatherApp(host));
        register(rl("seismic_viewer"), (host, mon, os) -> new SeismicViewerApp(host));
        register(rl("integrity_vm_manager"), (host, mon, os) -> new IntegrityVmManagerApp(host));
        register(rl("vm_console"), (host, mon, os) -> new VmConsoleApp(host));
        register(rl("chime"), (host, mon, os) -> new ChimeApp(host));
        register(rl("stellaroffice"), (host, mon, os) -> new StellarOfficeApp(host));
        register(rl("zfs_admin"), (host, mon, os) -> new ZfsAdminApp(host));
        register(rl("container_manager"), (host, mon, os) -> new ContainerManagerApp(host));
        register(rl("smc"), (host, mon, os) -> new SmcSharesApp(host));
        register(rl("sun_ray_admin"), (host, mon, os) -> new SunRayAdminApp(host));
        register(rl("ignis_ux"), (host, mon, os) -> new IgnisUxApp(host));
        register(rl("glanceplus"), (host, mon, os) -> new GlancePlusApp(host));
        register(rl("sam"), (host, mon, os) -> new SamApp(host));
        register(rl("overview"), (host, mon, os) -> new OverViewApp(host));
        register(rl("serviceward"), (host, mon, os) -> new ServicewardApp(host));
        register(rl("your_phone"), (host, mon, os) -> new YourPhoneApp(host, mon));
        register(rl("hyperdeck"), (host, mon, os) -> new HyperDeckApp(host));
        register(rl("quartzpress"), (host, mon, os) -> new QuartzPressApp(host));
        register(rl("harborer_desktop"), (host, mon, os) -> new HarborerDesktopApp(host));
        register(rl("helmsman_dashboard"), (host, mon, os) -> new HelmsmanDashboardApp(host));
        register(rl("framer"), FramerConfigApp::new);
        register(rl("courier_tower"), (host, mon, os) -> new CourierTowerApp(host));
        register(rl("beacon"), (host, mon, os) -> new BeaconApp(host));
        // GNOME's, Plasma's and Quince's are each their own; every other desktop has the plain one.
        register(rl("system_monitor"), (host, mon, os) -> {
            final IDesktopApp own = UnixMonitorApp.of(host, os, false);
            return own == null ? new SystemMonitorApp(host) : own;
        });
        register(rl("calculator"), (host, mon, os) -> new CalculatorApp());
        register(rl("network_manager"), (host, mon, os) -> new NetworkManagerApp(host, mon));
        // Each Frames' own, and the system monitor of every other desktop.
        register(rl("task_manager"), (host, mon, os) -> FramesTaskManagerApp.of(host, os));
        register(rl("device_manager"), (host, mon, os) -> new DeviceManagerApp(host, os));
        // The Frames' Defrag, in the form of the edition it opens on.
        register(rl("defrag"), (host, mon, os) -> new DefragApp(host, os));
        // Frames' Disk Management, XP's or that of 7 to 11.
        register(rl("disk_management"), (host, mon, os) -> new DiskManagementApp(host, os));
        register(rl("frames_firewall"), (host, mon, os) -> new FramesFirewallApp(host));
        register(rl("frames_services"), (host, mon, os) -> new FramesServicesApp(host));
        register(rl("event_viewer"), (host, mon, os) -> new EventViewerApp(host));
        register(rl("quince_console"), (host, mon, os) -> new QuinceConsoleApp(host));
        // Installable programs.
        register(rl("isms"), (host, mon, os) -> new IsmsApp(host, mon));
        // Its Profiler, which Tools opens in a window of its own and which comes back with the session.
        register(rl("isms/profiler"), (host, mon, os) -> new IsmsProfilerApp(host, mon));
        register(rl("nextgre_studio"), (host, mon, os) -> new NextgreStudioApp(host, mon));
        register(rl("youriql_workbench"), (host, mon, os) -> new YourIqlWorkbenchApp(host, mon));
        register(rl("visual_paradox"), (host, mon, os) -> new ParadoxApp(host, mon));
        register(rl("contraption_manager"), (host, mon, os) -> new ContraptionManagerApp(host, mon));
        register(rl("nerdbench"), (host, mon, os) -> new NerdbenchApp(host));
        register(rl("threedmarc"), (host, mon, os) -> new ThreeDMarcApp(host));
        register(rl("prophet_console"), (host, mon, os) -> new ProphetConsoleApp(host, mon));
        register(rl("prophet_developer"), (host, mon, os) -> new ProphetDeveloperApp(host, mon));
        register(rl("autodeck"), AutodeckApp::new);
        register(rl("crafting_manager"), (host, mon, os) -> new CraftingManagerApp(host));
        register(rl("pattern_studio"), (host, mon, os) -> new PatternStudioApp(host, mon));
        register(rl("workshop"), (host, mon, os) -> new WorkshopApp(host, mon));
        register(rl("cluster_manager"), (host, mon, os) -> new ClusterManagerApp(host));
        register(rl("gateway_manager"), (host, mon, os) -> new GatewayManagerApp(host));
        // The WAN Gateway Computer's own service, a window on the Frames and an operating space on MC-NET.
        register(rl("borderlink"), (host, mon, os) -> new BorderLinkApp(host, os));
        register(rl("minesweeper"), (host, mon, os) -> new MinesweeperApp(host));
        register(rl("solitaire"), (host, mon, os) -> new SolitaireApp());
        register(rl("snake"), (host, mon, os) -> new SnakeApp());
        register(rl("kubiki"), (host, mon, os) -> new KubikiApp(host));
        register(rl("ark"), (host, mon, os) -> new ArchiverApp(host));
        register(rl("paint"), (host, mon, os) -> new PaintApp(host));
        // A streaming player on the Standard era's desktops, the Legacy one's on the desktops before them.
        register(rl("soundfoundry"), (host, mon, os) -> SoundfoundryStandardApp.onStandardDesktop()
                ? new SoundfoundryStandardApp(host) : new SoundfoundryApp(host));
        // Soundfoundry's second window, which its NET button opens and which comes back with the session.
        register(rl("soundfoundry/share"), (host, mon, os) -> new SoundfoundryShareApp(host));
        register(rl("exceed"), (host, mon, os) -> new ExceedApp(host, mon));
        // On the older desktops each conversation is a window of its own, which comes back with the session too.
        register(rl("messenger"), MessengerApp::new);
        register(rl("messenger/talk"), MessengerTalkApp::new);
        register(rl("messenger_service"), (host, mon, os) -> new MessengerServiceApp(host, mon));
        register(rl("crypto_wallet"), (host, mon, os) -> new CryptoWalletApp(host));
        register(rl("mining_panel"), (host, mon, os) -> new MiningPanelApp(host));
        register(rl("staking_panel"), (host, mon, os) -> new StakingPanelApp(host));
        register(rl("shop_manager"), (host, mon, os) -> new ShopManagerApp(host));
        register(rl("lithography"), (host, mon, os) -> new LithographyApp(host));
        register(rl("knot"), (host, mon, os) -> new KnotApp(host, mon));
        register(rl("backup_console"), (host, mon, os) -> new BackupConsoleApp(host, mon));
        register(rl("easy_disc_creator"), (host, mon, os) -> new EasyDiscCreatorApp(host));
        register(rl("media_player"), (host, mon, os) -> new MediaPlayerApp(host, mon, os));
        register(rl("storage_insights"), (host, mon, os) -> new StorageInsightsApp(host, mon));
        register(rl("craft_planner"), (host, mon, os) -> new CraftPlannerApp(host, mon));
        register(rl("automation_manager"), (host, mon, os) -> new AutomationManagerApp(host, mon));
        // The Neural Manager draws its classic face on the older desktops and its rich one on the newer.
        register(rl("neural_manager"), NeuralManagerApp::new);
        register(rl("remote_control"), (host, mon, os) -> new RemoteControlApp(host, mon));
        register(rl("virtual_studio"), (host, mon, os) -> new VirtualStudioApp(host));
        register(rl("virtual_studio_code"), (host, mon, os) -> new VirtualStudioCodeApp(host));
        register(rl("exposure"), (host, mon, os) -> new ExposureApp(host));
        // Linux's disk tool: the KDE Partition Manager on KDE Plasma, GNOME's Disks everywhere else.
        register(rl("disks"), (host, mon, os) -> os.getPath().startsWith("kde_plasma")
                ? new PartitionManagerApp(host) : new GnomeDisksApp(host));
    }

    private static ResourceLocation rl(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /** Whether a program is being opened on CDE, whatever system CDE stands on. */
    private static boolean onCde(final ResourceLocation desktopId) {
        final DesktopEnvironmentDef desktop = desktopId == null ? null : OsRegistry.getDesktop(desktopId);
        return desktop != null && desktop.panelStyle() == PanelStyle.CDE;
    }

    /* Whether the desktop draws its panel in that style. */
    private static boolean onStyle(final ResourceLocation desktopId, final PanelStyle style) {
        final DesktopEnvironmentDef desktop = desktopId == null ? null : OsRegistry.getDesktop(desktopId);
        return desktop != null && desktop.panelStyle() == style;
    }

    /* Whether the desktop is one of the Frames', whose This PC is a place in the File Explorer. */
    private static boolean onFrames(final ResourceLocation desktopId) {
        final DesktopEnvironmentDef desktop = desktopId == null ? null : OsRegistry.getDesktop(desktopId);
        return desktop != null && !desktop.panelStyle().unixLike();
    }
}
