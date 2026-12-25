/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.autodeck.AutodeckFace;
import dev.jstech.computers.block.CaseStyle;
import dev.jstech.computers.bus.BusAbilities;
import dev.jstech.computers.gui.CdeBackdrop;
import dev.jstech.computers.gui.CdeScheme;
import dev.jstech.computers.gui.ChromoAge;
import dev.jstech.computers.gui.EffectsPages;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.gui.help.HelpForm;
import dev.jstech.computers.hardware.CaseCooling;
import dev.jstech.computers.hardware.FloorServer;
import dev.jstech.computers.hardware.FloorServers;
import dev.jstech.computers.hardware.HouseWorkstation;
import dev.jstech.computers.hardware.HouseWorkstations;
import dev.jstech.computers.os.boot.BootMenu;
import dev.jstech.computers.os.defrag.DefragLook;
import dev.jstech.computers.printer.PrintLayout;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.io.File;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * An aggressive, cross-cutting audit of every screen layout in the mod. Per-screen tests check one screen;
 * this one sweeps them all and is hard to slip past: a layout that overlaps, spills out of its frame, hides
 * an invisible (zero-sized) solid, or, for a fixed-size screen, outgrows the on-screen budget fails here.
 * It also reflects over the layout package and fails if a new layout factory is added without an audit case,
 * so coverage can never silently regress (the way the NMS out-of-frame bug slipped through).
 */
class LayoutAuditTest {

    /** A fixed-size GUI must fit a usable screen: width up to ~360px, height up to ~256px (the project's
     *  honest ceiling, since beyond it the game's auto GUI scale starts clipping the panel). */
    private static final int SCREEN_W_BUDGET = 360;
    private static final int SCREEN_H_BUDGET = 256;
    private static final int WIDE_TOWER_H_BUDGET = 258;

    /** Layout classes that produce a {@link GuiLayout} and are exercised by {@link #cases()}. */
    private static final Set<String> COVERED = Set.of(
            "BusLayout", "ClusterManagementComputerLayout", "CraftingComputerLayout", "IsmsLayout",
            "ComputerTerminalLayout", "ServerRouterLayout", "NetworkInteractorLayout",
            "CraftingInterfaceLayout", "PatternEncoderLayout", "ServerRackLayout", "FilesLayout", "SeekerLayout",
            "ThisPcLayout", "ImmersionTankLayout", "QuantumComputerLayout",
            "PatternStudioLayout", "NetworkGatewayLayout", "OpenWithLayout", "LoaderMenuLayout",
            "CdeFrontPanelLayout", "CdeWindowIconLayout", "CdeExitLayout", "CdeAppManagerLayout",
            "CdeStyleLayout", "WorkstationInfoLayout", "WorkstationDevicesLayout", "TrashLayout", "HelpViewerLayout", "SpeakerLayout",
            "RedstoneInterfaceLayout", "DeviceManagerLayout", "InfoCenterLayout", "PowerStripLayout",
            "RotationalInterfaceLayout", "RotationalScannerLayout", "StationMonitorLayout", "LogisticsUplinkLayout",
            "VolumePopupLayout", "SoundfoundryLayout", "SoundfoundryShareLayout", "SoundfoundryStandardLayout",
            "PersonalComputerLayout", "WorkstationComputerLayout", "HouseWorkstationLayout", "MainframeLayout",
            "WanGatewayLayout",
            "ServerAssemblyLayout", "KvmChannelLayout", "FloorServerLayout",
            "SystemBootLayout", "CrashLayout", "DiskCheckLayout", "DefragLayout", "DiskToolLayout",
            "SectionDiagnosticsLayout",
            "BorderLinkLayout",
            "CommandPromptLayout",
            "OsInstallLayout",
            "InstallerLayout",
            "BootSequenceLayout", "QuinceStartLayout", "FirmwareLayout", "SettingsLayout", "StudioPropertiesLayout",
            "NetworkServicesLayout", "NetworkWirelessLayout", "NetworkLinksLayout", "NetworkEventLogLayout",
            "NetworkAddressingLayout", "RenameComputerLayout", "FramesFirewallLayout", "FramesServicesLayout",
            "MmcLayout", "DialUpLayout", "CachyHelloLayout",
            "WifiPopupLayout",
            "PrinterLayout", "DockLayout",
            "PrintedPaperLayout", "ScannerLayout", "ExtendedCdDriveLayout",
            "WorkshopLayout", "UpdateWindowLayout", "NextgreStudioLayout", "ProphetConsoleLayout",
            "NeuralManagerLayout", "IsmsDatabaseLayout", "ProphetDeveloperLayout", "AutodeckLayout",
            "EffectsPageLayout", "TransitionPanelLayout", "WorkbenchLayout",
            "SoftwareManagerLayout", "UpdateManagerLayout", "NetBootLayout", "PlayerPagesLayout",
            "PlayerPanelLayout", "SettingsProgramsLayout", "MiningComputerLayout", "AsicLayout",
            "Printer3DLayout", "CryptoShopTerminalLayout",
            "BrowserLayout", "PostieLayout", "SiteSetupLayout", "StudioInstallLayout", "MirrorServerLayout",
            "SoftwareSourcesLayout", "RemoteBarLayout", "RdcLayout", "RemoteLockLayout", "RemoteTabLayout",
            "KrdcLayout", "ConnectionsLayout", "RemotePromptLayout", "PcElsewhereLayout", "TeamPeekerLayout",
            "ClusterSectionsLayout", "WeatherLayout", "SeismicViewerLayout", "SeismicStationLayout",
            "RescueLayout", "StartScreenLayout", "UpsLayout", "ChromoPagesLayout", "ChromoShellLayout",
            "ChromoAboutLayout");

    /**
     * One layout worth auditing, with the budget it is measured against.
     *
     * <p>Most screens are panels over the game and are held to what a panel may take. A screen that is a
     * monitor's whole glass is measured against the glass instead, because that is what it is drawn on and
     * what every other thing a monitor shows already fills.
     */
    private record AuditCase(String label, GuiLayout layout, boolean fixedSize, int widthBudget,
                             int heightBudget) {

        AuditCase(final String label, final GuiLayout layout, final boolean fixedSize) {
            this(label, layout, fixedSize, SCREEN_W_BUDGET, SCREEN_H_BUDGET);
        }

        /*
         * The Workstation Computer's wide tower: two rows, seven slots and four disks under a case's two bays take two
         * pixels past a panel's ceiling, still inside the 270 a 1080p screen shows at the automatic GUI scale.
         */
        static AuditCase wideTower(final String label, final GuiLayout layout) {
            return new AuditCase(label, layout, true, SCREEN_W_BUDGET, WIDE_TOWER_H_BUDGET);
        }

        static AuditCase onTheGlass(final String label, final GuiLayout layout) {
            return new AuditCase(label, layout, true, MonitorGlass.WIDTH, MonitorGlass.HEIGHT);
        }

        /* Drawn on a desktop: held to the desktop as big as the glass shows it at {@code scalePercent}. */
        static AuditCase onTheDesktop(final String label, final GuiLayout layout, final int scalePercent) {
            return new AuditCase(label, layout, true, MonitorGlass.WIDTH * 100 / scalePercent,
                    MonitorGlass.HEIGHT * 100 / scalePercent);
        }
    }

    /** Every layout, at the sizes/states worth auditing (worst cases for the parametrized ones). */
    private static List<AuditCase> cases() {
        final List<AuditCase> c = new ArrayList<>();
        // Each era's window of each kind of bus, and the rows its Configure tab scrolls, laid out flat at their most.
        for (final BusLayout.Window window : BusLayout.Window.values()) {
            for (final Era era : HardwareEra.SERIES) {
                final BusAbilities can = BusLayout.abilities(era, window);
                c.add(new AuditCase("BusLayout(" + window + " " + era + ")", BusLayout.frame(can, window), true));
                c.add(new AuditCase("BusLayout.rows(" + window + " " + era + ")",
                        BusLayout.content(BusLayout.Shape.most(can, window)), false));
            }
        }
        c.add(new AuditCase("SoundfoundryLayout", SoundfoundryLayout.layout(), true));
        c.add(new AuditCase("UpsLayout", UpsLayout.layout(), true));
        // The Workshop: a desktop window at the smallest it allows, and each station alone in its area.
        c.add(new AuditCase("WorkshopLayout", WorkshopLayout.layout(WorkshopLayout.MIN_W,
                WorkshopLayout.minContentHeight()), false));
        final int station = WorkshopLayout.stationWidth(WorkshopLayout.MIN_W);
        c.add(new AuditCase("WorkshopLayout.crafting", WorkshopLayout.crafting(station), false));
        c.add(new AuditCase("WorkshopLayout.furnace", WorkshopLayout.furnace(station), false));
        c.add(new AuditCase("WorkshopLayout.enchanting", WorkshopLayout.enchanting(station), false));
        c.add(new AuditCase("WorkshopLayout.anvil", WorkshopLayout.anvil(station), false));
        // The Network Interactor's Update window, and each of its tabs alone in the panel.
        c.add(new AuditCase("UpdateWindowLayout", UpdateWindowLayout.layout(), true));
        c.add(new AuditCase("UpdateWindowLayout.enchant", UpdateWindowLayout.enchant(), true));
        c.add(new AuditCase("UpdateWindowLayout.repair", UpdateWindowLayout.repair(), true));
        c.add(new AuditCase("UpdateWindowLayout.smelt", UpdateWindowLayout.smelt(), true));
        // Virtual Studio's Properties at the most it holds: every instruction set and every version beside Default.
        c.add(new AuditCase("StudioPropertiesLayout", StudioPropertiesLayout.layout(5, 4), true));
        // A window on the desktop, not a panel over the game: held to its own frame, not to the panel budget.
        c.add(new AuditCase("SoundfoundryShareLayout", SoundfoundryShareLayout.layout(
                List.of("SEARCH", "DOWNLOADS (999)", "SHARED (9999)"), s -> s.length() * 6), false));
        c.add(new AuditCase("SoundfoundryShareLayout.list", SoundfoundryShareLayout.listLayout(
                List.of("SEARCH", "DOWNLOADS (999)", "SHARED (9999)"), s -> s.length() * 6), false));
        // A desktop window drawn at any size it is given: the smallest it allows, the one it opens at, a whole desktop.
        for (final int[] size : new int[][] {{SoundfoundryStandardLayout.MIN_W, SoundfoundryStandardLayout.MIN_H},
                {SoundfoundryStandardLayout.DEFAULT_W, SoundfoundryStandardLayout.DEFAULT_H}, {960, 540}}) {
            final String at = "(" + size[0] + "x" + size[1] + ")";
            c.add(new AuditCase("SoundfoundryStandardLayout" + at,
                    SoundfoundryStandardLayout.layout(size[0], size[1]), false));
            c.add(new AuditCase("SoundfoundryStandardLayout.album" + at,
                    SoundfoundryStandardLayout.albumLayout(size[0], size[1]), false));
            c.add(new AuditCase("SoundfoundryStandardLayout.local" + at,
                    SoundfoundryStandardLayout.localLayout(size[0], size[1], true), false));
        }
        // A Crafting Interface's window for every era's pattern count, its frame and its rows at their most.
        for (final int capacity : new int[] {3, 6, 8, 9, 12}) {
            final CraftingInterfaceLayout.Shape most = CraftingInterfaceLayout.Shape.most(capacity);
            c.add(new AuditCase("CraftingInterfaceLayout(" + capacity + ")", CraftingInterfaceLayout.frame(most),
                    true));
            c.add(new AuditCase("CraftingInterfaceLayout.rows(" + capacity + ")",
                    CraftingInterfaceLayout.content(most), false));
        }
        c.add(new AuditCase("PatternEncoderLayout", PatternEncoderLayout.layout(), true));
        c.add(new AuditCase("NetworkGatewayLayout", NetworkGatewayLayout.layout(), true));
        c.add(new AuditCase("OpenWithLayout", OpenWithLayout.layout(), true));
        /*
         * The three towers wear their era's case, whose bays and supply stand differently in each era, in each style it
         * comes in, whose fan seats stand differently again: the board's face and the cooling face.
         */
        for (final Era era : HardwareEra.SERIES) {
            for (final CaseStyle style : CaseStyle.values()) {
                final CaseCooling cooling = style.cooling(era);
                final String at = "(" + era + ", " + style + ")";
                c.add(new AuditCase("ClusterManagementComputerLayout" + at,
                        ClusterManagementComputerLayout.layout(era, cooling), true));
                c.add(new AuditCase("ClusterManagementComputerLayout.cooling" + at,
                        ClusterManagementComputerLayout.geometry(era, cooling).coolingLayout(), true));
                c.add(new AuditCase("CraftingComputerLayout" + at, CraftingComputerLayout.layout(era, cooling),
                        true));
                c.add(new AuditCase("CraftingComputerLayout.cooling" + at,
                        CraftingComputerLayout.geometry(era, cooling).coolingLayout(), true));
                c.add(new AuditCase("PersonalComputerLayout" + at, PersonalComputerLayout.layout(era, cooling),
                        true));
                c.add(new AuditCase("PersonalComputerLayout.cooling" + at,
                        PersonalComputerLayout.geometry(era, cooling).coolingLayout(), true));
            }
            // The Workstation Computer's one case each era.
            final CaseCooling sole = CaseStyle.SOLE.cooling(era);
            c.add(AuditCase.wideTower("WorkstationComputerLayout(" + era + ")",
                    WorkstationComputerLayout.layout(era, sole)));
            c.add(AuditCase.wideTower("WorkstationComputerLayout.cooling(" + era + ")",
                    WorkstationComputerLayout.geometry(era, sole).coolingLayout()));
        }
        // Sun's and Pakard's workstations, each its own board's seats in the wide tower's width.
        for (final HouseWorkstation machine : HouseWorkstations.ALL) {
            c.add(AuditCase.wideTower("HouseWorkstationLayout(" + machine.model() + ")",
                    HouseWorkstationLayout.layout(machine)));
            c.add(AuditCase.wideTower("HouseWorkstationLayout.cooling(" + machine.model() + ")",
                    HouseWorkstationLayout.geometry(machine).coolingLayout()));
        }
        // The Floor Servers' windows, each its front's trays, rows by columns.
        for (final FloorServer model : FloorServers.ALL) {
            c.add(new AuditCase("FloorServerLayout(" + model.model() + ")",
                    FloorServerLayout.layout(model.trayRows(), model.trayColumns()), true));
        }
        c.add(new AuditCase("MainframeLayout", MainframeLayout.layout(), true));
        c.add(new AuditCase("MainframeLayout.cooling", MainframeLayout.coolingLayout(), true));
        c.add(new AuditCase("WanGatewayLayout", WanGatewayLayout.layout(), true));
        c.add(new AuditCase("WanGatewayLayout.cooling", WanGatewayLayout.coolingLayout(), true));
        c.add(new AuditCase("ServerAssemblyLayout", ServerAssemblyLayout.layout(), true));
        // The Mining Computer of each era: four, six and eight risers on its rail.
        for (final Era era : List.of(HardwareEra.TRANSITION, HardwareEra.STANDARD, HardwareEra.ADVANCED)) {
            c.add(new AuditCase("MiningComputerLayout(" + era + ")", MiningComputerLayout.layout(era), true));
        }
        // An ASIC's window at the most hashboards a model has.
        c.add(new AuditCase("AsicLayout", AsicLayout.layout(AsicLayout.MOST_BOARDS), true));
        // A 3D printer's window: the job, the queue at its longest, the output and the inventory.
        c.add(new AuditCase("Printer3DLayout", Printer3DLayout.layout(), true));
        // The KVM channel bar grows a row per channel; audit an empty bar and the most a switch reports.
        c.add(new AuditCase("KvmChannelLayout(0)", KvmChannelLayout.layout(0), true));
        c.add(new AuditCase("KvmChannelLayout(most)", KvmChannelLayout.layout(KvmChannelLayout.MOST_CHANNELS), true));
        c.add(AuditCase.onTheGlass("SystemBootLayout", SystemBootLayout.layout()));
        // The newer Frames' crash page with its code at the size the line it carries makes, and Frames 95's title.
        c.add(AuditCase.onTheGlass("CrashLayout(stop code)", CrashLayout.layout(29)));
        c.add(AuditCase.onTheGlass("CrashLayout(Frames 95)", CrashLayout.frames95(60)));
        // Frames 95's ScanDisk after a sudden shutdown, its words over the list of areas and the bar.
        c.add(AuditCase.onTheGlass("DiskCheckLayout", DiskCheckLayout.layout()));
        // The Frames' Defrag windows, each edition's at its own size.
        for (final DefragLook look : DefragLook.values()) {
            if (look.window()) {
                c.add(new AuditCase("DefragLayout(" + look.serializedName() + ")", DefragLayout.layout(look), true));
            }
        }
        // The desktops' disk tools: Disk Management, the KDE Partition Manager and GNOME Disks.
        for (final DiskToolLayout.Tool tool : DiskToolLayout.Tool.values()) {
            c.add(new AuditCase("DiskToolLayout(" + tool.name() + ")", DiskToolLayout.layout(tool), true));
        }
        // Nouvell BorderLink's window on the Frames desktops, with Frames 7's status bar and without.
        c.add(new AuditCase("BorderLinkLayout", BorderLinkLayout.layout(false), true));
        c.add(new AuditCase("BorderLinkLayout(status bar)", BorderLinkLayout.layout(true), true));
        // The same with an Interdimensional Communication Interface's port picked, its Link to row added.
        c.add(new AuditCase("BorderLinkLayout(ICI)", BorderLinkLayout.layout(false, true), true));
        c.add(new AuditCase("BorderLinkLayout(ICI, status bar)", BorderLinkLayout.layout(true, true), true));
        // A section's Diagnostics tab in the Cluster Manager, at the window's own size and at its least.
        c.add(new AuditCase("SectionDiagnosticsLayout(default)", SectionDiagnosticsLayout.layout(
                SectionDiagnosticsLayout.DEFAULT_W, SectionDiagnosticsLayout.DEFAULT_H, 4), false));
        c.add(new AuditCase("SectionDiagnosticsLayout(least)", SectionDiagnosticsLayout.layout(
                SectionDiagnosticsLayout.MIN_W, SectionDiagnosticsLayout.MIN_H, 4), false));
        /*
         * The Command Prompt window is resizable, so audit it at the full glass size and at a compact one
         * that still leaves the console panel and the input strip room to draw; a bare terminal (MC-DOS, the
         * Linux TTY, MC-NET with nothing installed) draws no chrome and is always the empty layout.
         */
        c.add(AuditCase.onTheGlass("CommandPromptLayout(384x256)", CommandPromptLayout.layout(384, 256, false)));
        final int compactW = MonitorGlass.width(320);
        final int compactH = MonitorGlass.height(240);
        c.add(new AuditCase("CommandPromptLayout(" + compactW + "x" + compactH + ")",
                CommandPromptLayout.layout(compactW, compactH, false), false));
        c.add(new AuditCase("CommandPromptLayout(bare)", CommandPromptLayout.layout(384, 256, true), false));
        // The OS install dialog never shows two of its three bodies together, so each is its own case.
        c.add(new AuditCase("OsInstallLayout(working)", OsInstallLayout.workingLayout(), true));
        c.add(new AuditCase("OsInstallLayout(done)", OsInstallLayout.doneLayout(), true));
        c.add(new AuditCase("OsInstallLayout(failed)",
                OsInstallLayout.failedLayout(OsInstallLayout.mostFailureLines()), true));
        c.add(AuditCase.onTheGlass("InstallerLayout", InstallerLayout.layout()));
        /*
         * bsdinstall's own dialog, at its longest English heading and button word ("System Configuration",
         * "Install"), padded a few letters longer to stand in for a translation running longer still, so this
         * does not have to spell one out to be held to it.
         */
        c.add(AuditCase.onTheGlass("InstallerLayout.bsdDialog",
                InstallerLayout.bsdDialogLayout("System Configuration....", "Install....")));
        // The no-boot dialog takes the bar's place and is drawn over the title, so it is audited on its own.
        c.add(AuditCase.onTheGlass("BootSequenceLayout", BootSequenceLayout.layout()));
        c.add(AuditCase.onTheGlass("BootSequenceLayout.noBoot",
                BootSequenceLayout.noBootLayout(BootSequenceLayout.MOST_LISTED_DEVICES)));
        // Quince's firmware draws one of its pictures at a time, the face's or the fruit's, the chooser or the page.
        c.add(AuditCase.onTheGlass("QuinceStartLayout.face", QuinceStartLayout.faceLayout()));
        c.add(AuditCase.onTheGlass("QuinceStartLayout.fruit", QuinceStartLayout.fruitLayout()));
        c.add(AuditCase.onTheGlass("QuinceStartLayout.chooser", QuinceStartLayout.chooserLayout()));
        c.add(AuditCase.onTheGlass("QuinceStartLayout.openFirmware", QuinceStartLayout.openFirmwareLayout()));
        // The start screens the systems have of their own: each picture, and the boxes and strips drawn over them.
        c.add(AuditCase.onTheGlass("StartScreenLayout.welcome", StartScreenLayout.welcome()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.platinum", StartScreenLayout.platinum()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.platinumScreen", StartScreenLayout.platinumScreen()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.pulp", StartScreenLayout.pulp()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.login", StartScreenLayout.login()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.glassLogin", StartScreenLayout.glassLogin()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.strip", StartScreenLayout.strip()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.droidix", StartScreenLayout.droidix()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.banner", StartScreenLayout.banner()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.card", StartScreenLayout.card()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.frames12Mark", StartScreenLayout.frames12Mark()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.frames12SignIn", StartScreenLayout.frames12SignIn()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.chromo", StartScreenLayout.chromo()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.chromoRepair", StartScreenLayout.chromoRepair()));
        c.add(AuditCase.onTheGlass("StartScreenLayout.chromoSignIn", StartScreenLayout.chromoSignIn()));
        // ChromoOS's pages over the whole glass, what each age's shell raises over its desktop, and its About page.
        c.add(AuditCase.onTheGlass("ChromoPagesLayout.firstPage", ChromoPagesLayout.firstPage()));
        c.add(AuditCase.onTheGlass("ChromoPagesLayout.choice", ChromoPagesLayout.choice()));
        c.add(AuditCase.onTheGlass("ChromoPagesLayout.copyPage", ChromoPagesLayout.copyPage()));
        c.add(AuditCase.onTheGlass("ChromoPagesLayout.ask", ChromoPagesLayout.ask()));
        c.add(AuditCase.onTheGlass("ChromoPagesLayout.recovery", ChromoPagesLayout.recovery()));
        for (final ChromoAge age : ChromoAge.values()) {
            c.add(AuditCase.onTheDesktop("ChromoShellLayout.launcher(" + age + ")", ChromoShellLayout.launcher(age),
                    100));
        }
        for (final boolean battery : new boolean[] {false, true}) {
            c.add(AuditCase.onTheDesktop("ChromoShellLayout.panel(" + battery + ")", ChromoShellLayout.panel(battery),
                    100));
        }
        for (final int w : new int[] {ChromoAboutLayout.LEAST_W, 165}) {
            c.add(new AuditCase("ChromoAboutLayout.rows(" + w + ")", ChromoAboutLayout.rows(w), false));
            c.add(new AuditCase("ChromoAboutLayout.question(" + w + ")", ChromoAboutLayout.question(w), false));
        }
        // Each age's firmware setup, and the pages of it that are laid out apart.
        c.add(AuditCase.onTheGlass("FirmwareLayout(vintage)", FirmwareLayout.vintage()));
        c.add(AuditCase.onTheGlass("FirmwareLayout(legacyMenu)", FirmwareLayout.legacyMenu()));
        c.add(AuditCase.onTheGlass("FirmwareLayout(legacyPage)", FirmwareLayout.legacyPage()));
        c.add(AuditCase.onTheGlass("FirmwareLayout(transition)", FirmwareLayout.transition()));
        c.add(AuditCase.onTheGlass("FirmwareLayout(standardEasy)", FirmwareLayout.standardEasy()));
        c.add(AuditCase.onTheGlass("FirmwareLayout(standardTuning)", FirmwareLayout.standardTuning()));
        c.add(AuditCase.onTheGlass("FirmwareLayout(advancedEasy)", FirmwareLayout.advancedEasy()));
        c.add(AuditCase.onTheGlass("FirmwareLayout(advancedTuning)", FirmwareLayout.advancedTuning()));
        c.add(AuditCase.onTheGlass("FirmwareLayout(exaStart)", FirmwareLayout.exaStart()));
        c.add(AuditCase.onTheGlass("FirmwareLayout(exaTuning)", FirmwareLayout.exaTuning()));
        c.add(AuditCase.onTheGlass("NetBootLayout(agent)", NetBootLayout.agent()));
        c.add(AuditCase.onTheGlass("PlayerPagesLayout(boot)", PlayerPagesLayout.boot()));
        c.add(AuditCase.onTheGlass("PlayerPagesLayout(panic)", PlayerPagesLayout.panic()));
        // A player's desktop is as wide as its glass; the smallest one, with the panel along the top and the foot.
        c.add(AuditCase.onTheGlass("PlayerPanelLayout(top)", PlayerPanelLayout.layout(320, 200, 24, true, 8, 16, 8)));
        c.add(AuditCase.onTheGlass("PlayerPanelLayout(foot)",
                PlayerPanelLayout.layout(320, 200, 24, false, 8, 16, 8)));
        // Settings > Programs in its narrowest window, every program with an update under it.
        c.add(AuditCase.onTheGlass("SettingsProgramsLayout", SettingsProgramsLayout.layout(143, 48, 96,
                new boolean[] {true, true, true, true, true, true, true, true, true}, 42, 34, 132)));
        c.add(AuditCase.onTheGlass("CachyHelloLayout", CachyHelloLayout.layout()));
        // The studio is a resizable window: its smallest, its default and a large size, then its dialogs.
        c.add(new AuditCase("IsmsLayout(min)", IsmsLayout.layout(IsmsLayout.MIN_W, IsmsLayout.MIN_H,
                IsmsLayout.EXPLORER_W, IsmsLayout.defaultEditorH(IsmsLayout.MIN_H)), false));
        c.add(new AuditCase("IsmsLayout", IsmsLayout.layout(), false));
        c.add(new AuditCase("IsmsLayout(large)", IsmsLayout.layout(600, 340, 400, 400), false));
        c.add(new AuditCase("IsmsLayout.confirm", IsmsLayout.confirm(), true));
        c.add(new AuditCase("IsmsLayout.template", IsmsLayout.template(IsmsLayout.MOST_TEMPLATE_ROWS + 2), true));
        c.add(new AuditCase("IsmsLayout.options", IsmsLayout.options(), true));
        c.add(new AuditCase("IsmsLayout.indexMaintenance", IsmsLayout.indexMaintenance(), true));
        c.add(new AuditCase("IsmsLayout.note", IsmsLayout.note(), true));
        c.add(new AuditCase("IsmsLayout.profiler", IsmsLayout.profiler(IsmsLayout.PROFILER_MIN_W,
                IsmsLayout.PROFILER_MIN_H), false));
        // The Nextgre Planner Studio is a resizable window: its smallest, its default and a large size.
        c.add(new AuditCase("NextgreStudioLayout(min)", NextgreStudioLayout.layout(NextgreStudioLayout.MIN_W,
                NextgreStudioLayout.MIN_H), false));
        c.add(new AuditCase("NextgreStudioLayout", NextgreStudioLayout.layout(), false));
        c.add(new AuditCase("NextgreStudioLayout(large)", NextgreStudioLayout.layout(640, 400), false));
        // The Prophet Reactive Console is a resizable window too.
        c.add(new AuditCase("ProphetConsoleLayout(min)", ProphetConsoleLayout.layout(ProphetConsoleLayout.MIN_W,
                ProphetConsoleLayout.MIN_H), false));
        c.add(new AuditCase("ProphetConsoleLayout", ProphetConsoleLayout.layout(), false));
        c.add(new AuditCase("ProphetConsoleLayout(large)", ProphetConsoleLayout.layout(640, 420), false));
        // The Neural Manager's two faces and its dialogs, at their smallest and as they open.
        c.add(new AuditCase("NeuralManagerLayout", NeuralManagerLayout.layout(NeuralManagerLayout.DEFAULT_W,
                NeuralManagerLayout.DEFAULT_H), false));
        c.add(new AuditCase("NeuralManagerLayout(min)", NeuralManagerLayout.layout(NeuralManagerLayout.MIN_W,
                NeuralManagerLayout.MIN_H), false));
        c.add(new AuditCase("NeuralManagerLayout(classic)", NeuralManagerLayout.classic(
                NeuralManagerLayout.CLASSIC_MIN_W, NeuralManagerLayout.CLASSIC_MIN_H), false));
        c.add(new AuditCase("NeuralManagerLayout(dialog)", NeuralManagerLayout.dialog(NeuralManagerLayout.MIN_W,
                NeuralManagerLayout.MIN_H, 7), false));
        // The studio's database dialogs at their worst: the most servers and files, at the studio's smallest width.
        c.add(new AuditCase("IsmsDatabaseLayout.newDatabase", IsmsDatabaseLayout.newDatabase(IsmsLayout.MIN_W,
                IsmsDatabaseLayout.MOST_SERVERS, IsmsDatabaseLayout.MOST_FILES), true));
        c.add(new AuditCase("IsmsDatabaseLayout.properties", IsmsDatabaseLayout.properties(IsmsLayout.MIN_W,
                IsmsDatabaseLayout.MOST_FILES), true));
        // Prophet IQL Developer is a resizable window, with a worksheet and a Data Guard page inside it.
        c.add(new AuditCase("ProphetDeveloperLayout(min)", ProphetDeveloperLayout.layout(
                ProphetDeveloperLayout.MIN_W, ProphetDeveloperLayout.MIN_H), false));
        c.add(new AuditCase("ProphetDeveloperLayout", ProphetDeveloperLayout.layout(), false));
        c.add(new AuditCase("ProphetDeveloperLayout(large)", ProphetDeveloperLayout.layout(640, 400), false));
        c.add(new AuditCase("ProphetDeveloperLayout.worksheet", ProphetDeveloperLayout.worksheet(
                ProphetDeveloperLayout.MIN_W, ProphetDeveloperLayout.MIN_H), false));
        c.add(new AuditCase("ProphetDeveloperLayout.vector", ProphetDeveloperLayout.vector(
                ProphetDeveloperLayout.MIN_W, ProphetDeveloperLayout.MIN_H), false));
        c.add(new AuditCase("ProphetDeveloperLayout.guard", ProphetDeveloperLayout.guard(
                ProphetDeveloperLayout.MIN_W, ProphetDeveloperLayout.MIN_H), false));
        for (final AutodeckFace face : AutodeckFace.values()) {
            c.add(new AuditCase("AutodeckLayout." + face + "(min)", AutodeckLayout.layout(face, AutodeckLayout.MIN_W,
                    AutodeckLayout.MIN_H), false));
            c.add(new AuditCase("AutodeckLayout." + face, AutodeckLayout.layout(face, AutodeckLayout.DEFAULT_W,
                    AutodeckLayout.DEFAULT_H), false));
        }
        c.add(new AuditCase("AutodeckLayout", AutodeckLayout.layout(), false));
        c.add(new AuditCase("ServerRackLayout", ServerRackLayout.layout(), true));
        c.add(new AuditCase("ServerRackLayout(equipment)", ServerRackLayout.equipmentLayout(), true));
        c.add(new AuditCase("ImmersionTankLayout", ImmersionTankLayout.layout(), true));
        c.add(new AuditCase("QuantumComputerLayout", QuantumComputerLayout.layout(), true));
        c.add(AuditCase.onTheGlass("ComputerTerminalLayout", ComputerTerminalLayout.layout()));
        /*
         * The explorer and This PC are resizable desktop windows: audit the smallest, the default and a
         * maximised size, plus the row and grid geometry that depend on the width alone.
         */
        for (final int[] size : new int[][]{
                {dev.jstech.computers.gui.layout.FilesLayout.MIN_W,
                        dev.jstech.computers.gui.layout.FilesLayout.MIN_H},
                {dev.jstech.computers.gui.layout.FilesLayout.DEFAULT_W,
                        dev.jstech.computers.gui.layout.FilesLayout.DEFAULT_H},
                {420, 300}}) {
            c.add(new AuditCase("FilesLayout(" + size[0] + "x" + size[1] + ")",
                    dev.jstech.computers.gui.layout.FilesLayout.layout(size[0], size[1]), false));
            c.add(new AuditCase("FilesLayout.columns(" + size[0] + ")",
                    dev.jstech.computers.gui.layout.FilesLayout.columns(size[0]), false));
            // The same window as Quince's Seeker, in each of the shapes its systems gave it.
            for (final SeekerLayout.Form form : SeekerLayout.Form.values()) {
                c.add(new AuditCase("SeekerLayout." + form + "(" + size[0] + "x" + size[1] + ")",
                        SeekerLayout.layout(form, size[0], size[1]), false));
            }
        }
        for (final int[] size : new int[][]{
                {dev.jstech.computers.gui.layout.ThisPcLayout.MIN_W,
                        dev.jstech.computers.gui.layout.ThisPcLayout.MIN_H},
                {dev.jstech.computers.gui.layout.ThisPcLayout.DEFAULT_W,
                        dev.jstech.computers.gui.layout.ThisPcLayout.DEFAULT_H},
                {420, 300}}) {
            c.add(new AuditCase("ThisPcLayout(" + size[0] + "x" + size[1] + ")",
                    dev.jstech.computers.gui.layout.ThisPcLayout.layout(size[0], size[1]), false));
            for (int buttons = 0; buttons <= 3; buttons++) {
                c.add(new AuditCase("ThisPcLayout.driveRow(" + size[0] + "," + buttons + ")",
                        dev.jstech.computers.gui.layout.ThisPcLayout.driveRow(size[0], buttons), false));
            }
            c.add(new AuditCase("ThisPcLayout.programGrid(" + size[0] + ")",
                    dev.jstech.computers.gui.layout.ThisPcLayout.programGrid(size[0], 7), false));
        }
        // This PC's About-style page on KDE, GNOME and Cinnamon: fixed size, one layout each.
        c.add(new AuditCase("ThisPcLayout.KdeAbout", ThisPcLayout.KdeAbout.layout(), true));
        c.add(new AuditCase("ThisPcLayout.GnomeAbout", ThisPcLayout.GnomeAbout.layout(), true));
        c.add(new AuditCase("ThisPcLayout.CinnamonAbout", ThisPcLayout.CinnamonAbout.layout(), true));
        // KDE's Info Center: the list of pages beside its "Devices by port" page.
        c.add(new AuditCase("InfoCenterLayout", InfoCenterLayout.layout(), true));
        // The power strip beside an opened monitor screen's frame: Power over Restart.
        c.add(new AuditCase("PowerStripLayout", PowerStripLayout.layout(), true));
        // A printer's window: the tray, the job and its page, the queue, the output, the buttons, the inventory.
        c.add(new AuditCase("PrinterLayout", PrinterLayout.layout(), true));
        // The Crypto Shop Terminal's window: its header, the list, the basket, the tray, the stick, the inventory.
        c.add(new AuditCase("CryptoShopTerminalLayout", CryptoShopTerminalLayout.layout(), true));
        // The Dock Station's window: each tray and the port with what it holds, the note, the inventory.
        c.add(new AuditCase("DockLayout", DockLayout.layout(), true));
        // A scanner's window: the glass and what it makes, where it saves, the page it reads, the inventory.
        c.add(new AuditCase("ScannerLayout", ScannerLayout.layout(), true));
        // The Extended CD Drive's window: the reading tray, the seven writing trays, the buttons, the inventory.
        c.add(new AuditCase("ExtendedCdDriveLayout", ExtendedCdDriveLayout.layout(), true));
        // Soundfoundry's vinyl plate on its Legacy and Transition looks, under the player.
        c.add(new AuditCase("SoundfoundryLayout.vinyl", SoundfoundryLayout.vinylLayout(), true));
        // An Electronics Workbench's window: its plate, nine trays, the groove to the part, its strip, the inventory.
        c.add(new AuditCase("WorkbenchLayout", WorkbenchLayout.layout(), true));
        // A printed sheet being read, the widest: a fanfold page on its side, which the screen scales to fit.
        c.add(new AuditCase("PrintedPaperLayout", PrintedPaperLayout.layout(PrintedPaperLayout.landscape(true),
                PrintLayout.LANDSCAPE_COLUMNS, PrintLayout.LANDSCAPE_LINES), false));
        /*
         * The Personalize page scrolls rather than being held to a budget, so it is audited for being clean
         * (no overlaps, nothing spilling past its own content height) at the worst case: the flat skin (every
         * row this page draws) at the narrowest window with every wallpaper offered, and the plain bevel skin
         * (the fewest rows) with none of the extra wallpapers offered.
         */
        c.add(new AuditCase("SettingsLayout(flat, min width, most wallpapers)",
                SettingsLayout.layout(135, 10, true, true), false));
        c.add(new AuditCase("SettingsLayout(bevel, one wallpaper)",
                SettingsLayout.layout(135, 1, false, false), false));
        // Each system's effects page in the Settings window's page area, at its smallest and as it opens, every
        // row's words wrapped onto the most lines they may take.
        for (final EffectsPages.Page page : EffectsPages.ALL) {
            for (final int[] area : new int[][] {{135, 126}, {161, 190}}) {
                c.add(new AuditCase("EffectsPageLayout(" + page.title().key() + " " + area[0] + "x" + area[1] + ")",
                        EffectsPageLayout.layout(page, area[0], area[1], row -> EffectsPageLayout.MOST_LINES,
                                page.title().english().length()),
                        false));
            }
        }
        // KDE 4's and GNOME 2's panels across the desktop as the glass draws it, at three quarters of its size.
        c.add(new AuditCase("TransitionPanelLayout.kde4", TransitionPanelLayout.kde4(512, 402), false));
        c.add(new AuditCase("TransitionPanelLayout.gnome2Foot", TransitionPanelLayout.gnome2Foot(512), false));
        c.add(new AuditCase("TransitionPanelLayout.gnome2Top",
                TransitionPanelLayout.gnome2Top(512, 60, 40, 40, 2, 220), false));
        c.add(new AuditCase("SpeakerLayout", SpeakerLayout.layout(), true));
        c.add(new AuditCase("RedstoneInterfaceLayout", RedstoneInterfaceLayout.layout(), true));
        c.add(new AuditCase("RotationalInterfaceLayout", RotationalInterfaceLayout.layout(), true));
        c.add(new AuditCase("RotationalScannerLayout", RotationalScannerLayout.layout(), true));
        c.add(new AuditCase("StationMonitorLayout", StationMonitorLayout.layout(), true));
        for (int tab = 0; tab < LogisticsUplinkLayout.TAB_W.length; tab++) {
            c.add(new AuditCase("LogisticsUplinkLayout(tab " + tab + ")", LogisticsUplinkLayout.layout(tab), true));
        }
        c.add(new AuditCase("DeviceManagerLayout(Frames 95)", DeviceManagerLayout.frames95(), true));
        c.add(new AuditCase("DeviceManagerLayout(Frames XP)", DeviceManagerLayout.framesXp(), true));
        c.add(new AuditCase("DeviceManagerLayout(Frames 11)", DeviceManagerLayout.frames11(), true));
        c.add(new AuditCase("DeviceManagerLayout(Properties)", DeviceManagerLayout.properties(), true));
        // Every volume control a panel opens, open and folded, with the English words at six pixels a letter.
        final VolumePopupLayout.Labels volumeWords = new VolumePopupLayout.Labels("Audio Volume", "Mute output",
                "Sound output", List.of("Monitor", "Speakers", "Monitor and speakers"), "Desk left, Desk right",
                "Configure Audio Devices...");
        for (final VolumePopupLayout.Look look : VolumePopupLayout.Look.values()) {
            for (final boolean open : new boolean[] {true, false}) {
                c.add(new AuditCase("VolumePopupLayout(" + look + (open ? ", open)" : ", folded)"),
                        VolumePopupLayout.of(look, open, volumeWords, s -> s.length() * 6).toGuiLayout(), true));
            }
        }
        // The Server Router tiles one section per output face; audit every count up to the maximum.
        for (int s = 0; s <= ServerRouterLayout.MAX_SECTIONS; s++) {
            c.add(new AuditCase("ServerRouterLayout(" + s + ")", ServerRouterLayout.layout(s), true));
        }
        /*
         * The Network Interactor is a resizable desktop window, so audit a spread of content sizes. Not
         * screen-budgeted: the window itself is clamped to the screen elsewhere; here we only require that
         * whatever size it resolves to is internally clean.
         */
        final int minW = NetworkInteractorLayout.minContentWidth();
        c.add(new AuditCase("NetworkInteractorLayout(default)", NetworkInteractorLayout.toGuiLayout(330, 226), false));
        c.add(new AuditCase("NetworkInteractorLayout(min)", NetworkInteractorLayout.toGuiLayout(minW, 150), false));
        c.add(new AuditCase("NetworkInteractorLayout(wide)", NetworkInteractorLayout.toGuiLayout(520, 360), false));
        /*
         * The Pattern Studio is a resizable desktop window too: the content a standard monitor's window gives
         * it (194), a maximized one (210) and one too short for the inventory band, which then folds away.
         */
        for (final int h : new int[]{194, 210, dev.jstech.computers.gui.layout.PatternStudioLayout
                .minContentHeight() - 1}) {
            c.add(new AuditCase("PatternStudioLayout(" + h + ")",
                    dev.jstech.computers.gui.layout.PatternStudioLayout.layout(322, h), false));
        }
        /*
         * A boot loader is drawn on the monitor's glass, which is one size for everything a machine shows and
         * wider than the budget a panel is held to, so it is audited for being clean and not for fitting one.
         */
        for (final int entries : new int[]{2, 3, BootMenu.MOST_ENTRIES}) {
            c.add(new AuditCase("LoaderMenuLayout(" + entries + ")", LoaderMenuLayout.layout(entries), false));
        }
        // CDE's Front Panel stands on the desktop, which is the glass or larger when it is drawn smaller.
        for (final int[] desktop : new int[][]{{384, 256}, {512, 341}}) {
            c.add(new AuditCase("CdeFrontPanelLayout(" + desktop[0] + ")",
                    CdeFrontPanelLayout.layout(desktop[0], desktop[1]), false));
            // Its window icons, with more of them than one row of the workspace holds.
            c.add(new AuditCase("CdeWindowIconLayout(" + desktop[0] + ")",
                    CdeWindowIconLayout.layout(CdeWindowIconLayout.perRow(desktop[0]) + 2, desktop[0],
                            desktop[1] - CdeFrontPanelLayout.BAND_H), false));
            c.add(new AuditCase("CdeExitLayout(" + desktop[0] + ")",
                    CdeExitLayout.layout(desktop[0], desktop[1]), false));
        }
        // CDE's Application Manager: the window of the four groups, and a group that fills two rows.
        c.add(new AuditCase("CdeAppManagerLayout(groups)", CdeAppManagerLayout.layout(4, false, 284, 62), true));
        c.add(new AuditCase("CdeAppManagerLayout(group)", CdeAppManagerLayout.layout(8, true, 292, 128), true));
        // CDE's Style Manager: the strip of pages, and each page with everything it lists.
        c.add(new AuditCase("CdeStyleLayout(strip)", CdeStyleLayout.stripLayout(3), true));
        c.add(new AuditCase("CdeStyleLayout(audio)", CdeStyleLayout.audioLayout(), true));
        c.add(new AuditCase("CdeStyleLayout(color)", CdeStyleLayout.colorLayout(CdeScheme.ALL.size()), true));
        c.add(new AuditCase("CdeStyleLayout(backdrop)",
                CdeStyleLayout.backdropLayout(CdeBackdrop.values().length), true));
        // Linux Mint's Software Manager on each of its pages, and its Update Manager with its toolbar's widest words.
        c.add(new AuditCase("SoftwareManagerLayout(front)", SoftwareManagerLayout.front(), true));
        c.add(new AuditCase("SoftwareManagerLayout(page)", SoftwareManagerLayout.page(), true));
        c.add(new AuditCase("SoftwareManagerLayout(list)", SoftwareManagerLayout.list(), true));
        c.add(new AuditCase("UpdateManagerLayout", UpdateManagerLayout.layout(new int[] {36, 72, 54, 90}), true));
        c.add(new AuditCase("WorkstationInfoLayout", WorkstationInfoLayout.layout(), true));
        c.add(new AuditCase("WorkstationDevicesLayout", WorkstationDevicesLayout.layout(), true));
        // Help in every form a desktop gives it.
        for (final HelpForm form : HelpForm.values()) {
            c.add(new AuditCase("HelpViewerLayout(" + form + ")", HelpViewerLayout.layout(form),
                    true));
        }
        // The Network Manager's Services tab scrolls, so it is held to being clean at its widest and its narrowest.
        c.add(new AuditCase("NetworkServicesLayout(default)", NetworkServicesLayout.layout(
                NetworkServicesLayout.DEFAULT_CONTENT_W, 16, 32, 2, new int[] {84, 44, 72}, 64), false));
        c.add(new AuditCase("NetworkServicesLayout(narrowest)", NetworkServicesLayout.layout(
                NetworkServicesLayout.MIN_CONTENT_W, 3, 2, 2, new int[] {84, 44, 72}, 64), false));
        // Every system's Wi-Fi picker, on its desktop at the size the system draws it: none listed, the most, a row
        // opened and the password asked in it.
        for (final WifiPopupLayout.Look look : WifiPopupLayout.Look.values()) {
            final int scale = look == WifiPopupLayout.Look.AIRPORT_CLASSIC || look == WifiPopupLayout.Look.MENU_EXTRA
                    || look == WifiPopupLayout.Look.QUINCEOS ? ComputerSettings.QUINCE_SCALE
                    : ComputerSettings.DEFAULT_SCALE;
            for (final int networks : new int[] {0, WifiPopupLayout.MOST_SHOWN}) {
                c.add(AuditCase.onTheDesktop("WifiPopupLayout(" + look + ", " + networks + ")",
                        WifiPopupLayout.list(look, networks, -1, false).toGuiLayout(), scale));
            }
            c.add(AuditCase.onTheDesktop("WifiPopupLayout(" + look + ", opened)",
                    WifiPopupLayout.list(look, WifiPopupLayout.MOST_SHOWN, 0, false).toGuiLayout(), scale));
            c.add(AuditCase.onTheDesktop("WifiPopupLayout(" + look + ", keying)",
                    WifiPopupLayout.list(look, WifiPopupLayout.MOST_SHOWN, 0, true).toGuiLayout(), scale));
            if (!look.inlineKey()) {
                c.add(AuditCase.onTheDesktop("WifiPopupLayout(" + look + ", dialog)",
                        WifiPopupLayout.dialog(look).toGuiLayout(), scale));
            }
        }
        c.add(AuditCase.onTheDesktop("WifiPopupLayout(system menu)", WifiPopupLayout.systemMenu().toGuiLayout(),
                ComputerSettings.DEFAULT_SCALE));
        c.add(new AuditCase("NetworkWirelessLayout(default)", NetworkWirelessLayout.layout(
                NetworkServicesLayout.DEFAULT_CONTENT_W, 64, 56, 130), false));
        c.add(new AuditCase("NetworkWirelessLayout(narrowest)", NetworkWirelessLayout.layout(
                NetworkServicesLayout.MIN_CONTENT_W, 3, 56, 130), false));
        c.add(new AuditCase("NetworkAddressingLayout(addresses, default)", NetworkAddressingLayout.addresses(
                NetworkServicesLayout.DEFAULT_CONTENT_W - NetworkAddressingLayout.PAGE_X, 128,
                new int[] {66, 50, 58}), false));
        c.add(new AuditCase("NetworkAddressingLayout(addresses, narrowest)", NetworkAddressingLayout.addresses(
                NetworkServicesLayout.MIN_CONTENT_W - NetworkAddressingLayout.PAGE_X, 2, new int[] {66, 50, 58}),
                false));
        c.add(new AuditCase("NetworkAddressingLayout(dns, every name)", NetworkAddressingLayout.dns(
                NetworkServicesLayout.DEFAULT_CONTENT_W - NetworkAddressingLayout.PAGE_X, 17, true, true, 64), false));
        c.add(new AuditCase("NetworkAddressingLayout(dns, narrowest)", NetworkAddressingLayout.dns(
                NetworkServicesLayout.MIN_CONTENT_W - NetworkAddressingLayout.PAGE_X, 1, false, false, 0), false));
        c.add(new AuditCase("NetworkAddressingLayout(ports, every rule)", NetworkAddressingLayout.ports(
                NetworkServicesLayout.DEFAULT_CONTENT_W - NetworkAddressingLayout.PAGE_X, 32, true), false));
        c.add(new AuditCase("NetworkAddressingLayout(ports, narrowest)", NetworkAddressingLayout.ports(
                NetworkServicesLayout.MIN_CONTENT_W - NetworkAddressingLayout.PAGE_X, 0, false), false));
        c.add(new AuditCase("NetworkAddressingLayout(certificates, every one)", NetworkAddressingLayout.certificates(
                NetworkServicesLayout.DEFAULT_CONTENT_W - NetworkAddressingLayout.PAGE_X, 64), false));
        c.add(new AuditCase("NetworkAddressingLayout(certificates, narrowest)", NetworkAddressingLayout.certificates(
                NetworkServicesLayout.MIN_CONTENT_W - NetworkAddressingLayout.PAGE_X, 0), false));
        c.add(new AuditCase("NetworkAddressingLayout(issue dialog)", NetworkAddressingLayout.issueDialog(), false));
        c.add(new AuditCase("NetworkAddressingLayout(setup dialog)", NetworkAddressingLayout.setupDialog(), false));
        c.add(new AuditCase("DialUpLayout(window, every connection)", DialUpLayout.window(DialUpLayout.DEFAULT_W,
                DialUpLayout.DEFAULT_H, 17), false));
        c.add(new AuditCase("DialUpLayout(window, smallest)", DialUpLayout.window(DialUpLayout.MIN_W,
                DialUpLayout.MIN_H, 1), false));
        c.add(new AuditCase("DialUpLayout(connect to)", DialUpLayout.connectTo(), false));
        c.add(new AuditCase("DialUpLayout(connected)", DialUpLayout.connected(), false));
        c.add(new AuditCase("DialUpLayout(server)", DialUpLayout.server(), false));
        c.add(new AuditCase("DialUpLayout(password)", DialUpLayout.password(), false));
        c.add(new AuditCase("RenameComputerLayout", RenameComputerLayout.layout(), false));
        c.add(new AuditCase("FramesFirewallLayout(default, picked)", FramesFirewallLayout.layout(
                FramesFirewallLayout.DEFAULT_W, FramesFirewallLayout.DEFAULT_H, true), false));
        c.add(new AuditCase("FramesFirewallLayout(smallest)", FramesFirewallLayout.layout(FramesFirewallLayout.MIN_W,
                FramesFirewallLayout.MIN_H, true), false));
        c.add(new AuditCase("FramesFirewallLayout(dialog)", FramesFirewallLayout.dialog(), false));
        c.add(new AuditCase("FramesServicesLayout(default)", FramesServicesLayout.layout(FramesServicesLayout.DEFAULT_W,
                FramesServicesLayout.DEFAULT_H), false));
        c.add(new AuditCase("FramesServicesLayout(smallest)", FramesServicesLayout.layout(FramesServicesLayout.MIN_W,
                FramesServicesLayout.MIN_H), false));
        c.add(new AuditCase("FramesServicesLayout(dialog)", FramesServicesLayout.dialog(), false));
        c.add(new AuditCase("MmcLayout(picked)", MmcLayout.layout(FramesFirewallLayout.DEFAULT_W,
                FramesFirewallLayout.DEFAULT_H, FramesFirewallLayout.TREE_W, FramesFirewallLayout.ACTIONS_W, 4, 6, 3),
                false));
        c.add(new AuditCase("NetworkLinksLayout(default)", NetworkLinksLayout.devices(
                NetworkServicesLayout.DEFAULT_W - NetworkServicesLayout.WINDOW_PAD, NetworkServicesLayout.DEFAULT_H - 38,
                true), false));
        c.add(new AuditCase("NetworkLinksLayout(narrowest)", NetworkLinksLayout.devices(
                NetworkServicesLayout.MIN_W - NetworkServicesLayout.WINDOW_PAD, 150 - 38, true), false));
        c.add(new AuditCase("NetworkEventLogLayout(default)", NetworkEventLogLayout.events(
                NetworkServicesLayout.DEFAULT_W - NetworkServicesLayout.WINDOW_PAD,
                NetworkServicesLayout.DEFAULT_H - 38), false));
        c.add(new AuditCase("NetworkEventLogLayout(narrowest)", NetworkEventLogLayout.events(
                NetworkServicesLayout.MIN_W - NetworkServicesLayout.WINDOW_PAD, 150 - 38), false));
        // The trash window in each of its three looks, at its smallest and at its first size.
        for (final int[] size : new int[][]{
                {TrashLayout.MIN_W - TrashLayout.FRAME_W, TrashLayout.MIN_H - TrashLayout.FRAME_H},
                {TrashLayout.DEFAULT_W - TrashLayout.FRAME_W, TrashLayout.DEFAULT_H - TrashLayout.FRAME_H}}) {
            c.add(new AuditCase("TrashLayout.frames(" + size[0] + ")", TrashLayout.framesLayout(size[0], size[1]),
                    false));
            c.add(new AuditCase("TrashLayout.linux(" + size[0] + ")", TrashLayout.linuxLayout(size[0], size[1]),
                    false));
            c.add(new AuditCase("TrashLayout.cde(" + size[0] + ")", TrashLayout.cdeLayout(size[0], size[1]),
                    false));
        }
        // The web: each browser's chrome, Postie, a ready-made site's Setup and Virtual Studio's Install.
        for (final BrowserLayout.Look look : BrowserLayout.Look.values()) {
            c.add(new AuditCase("BrowserLayout(" + look + ")", BrowserLayout.check(BrowserLayout.of(look, 512, 320,
                    words -> words.length() * 6), 512, 320), false));
        }
        c.add(new AuditCase("PostieLayout(smallest)", PostieLayout.layout(PostieLayout.MIN_WIDTH,
                PostieLayout.MIN_HEIGHT), false));
        c.add(new AuditCase("SiteSetupLayout(first)", SiteSetupLayout.first(), false));
        c.add(new AuditCase("SiteSetupLayout(last)", SiteSetupLayout.last(), false));
        c.add(new AuditCase("StudioInstallLayout", StudioInstallLayout.layout(), false));
        // The Mirror: its server's window, every row and a popup open, and Software Sources.
        c.add(new AuditCase("MirrorServerLayout(open)", MirrorServerLayout.layout(MirrorServerLayout.LOW, 14, true),
                false));
        c.add(new AuditCase("MirrorServerLayout(closed)", MirrorServerLayout.layout(MirrorServerLayout.HEIGHT, 14,
                false), false));
        c.add(new AuditCase("SoftwareSourcesLayout", SoftwareSourcesLayout.layout(), false));
        // The remote control: the bar, Remote Desktop Connection, the far monitor's lock, the Remote tab, the viewers.
        c.add(new AuditCase("RemoteBarLayout(narrowest)", RemoteBarLayout.layout(RemoteBarLayout.MIN_WIDTH), false));
        c.add(new AuditCase("RdcLayout", RdcLayout.layout(), false));
        for (int tab = 0; tab < RdcLayout.TABS - 1; tab++) {
            c.add(new AuditCase("RdcLayout(options " + tab + ")", RdcLayout.optionsLayout(tab), false));
        }
        c.add(new AuditCase("RdcLayout(dialog)", RdcLayout.dialogLayout(), false));
        c.add(new AuditCase("RescueLayout(boot)", RescueLayout.bootLayout(), false));
        c.add(new AuditCase("RescueLayout(tools)", RescueLayout.toolsLayout(), false));
        c.add(new AuditCase("RemoteLockLayout(smallest)", RemoteLockLayout.layout(RemoteLockLayout.MIN_WIDTH,
                RemoteLockLayout.MIN_HEIGHT), false));
        c.add(new AuditCase("RemoteTabLayout(smallest)", RemoteTabLayout.layout(RemoteTabLayout.MIN_WIDTH,
                RemoteTabLayout.MIN_HEIGHT), false));
        c.add(new AuditCase("KrdcLayout(smallest)", KrdcLayout.layout(KrdcLayout.MIN_WIDTH, KrdcLayout.MIN_HEIGHT),
                false));
        c.add(new AuditCase("ConnectionsLayout(list)", ConnectionsLayout.listLayout(ConnectionsLayout.MIN_WIDTH,
                ConnectionsLayout.MIN_HEIGHT), false));
        c.add(new AuditCase("ConnectionsLayout(session)", ConnectionsLayout.sessionLayout(
                ConnectionsLayout.MIN_WIDTH, ConnectionsLayout.MIN_HEIGHT), false));
        c.add(new AuditCase("RemotePromptLayout(smallest)", RemotePromptLayout.promptLayout(
                RemotePromptLayout.MIN_WIDTH, RemotePromptLayout.MIN_HEIGHT), false));
        c.add(new AuditCase("RemotePromptLayout(menu)", RemotePromptLayout.menuLayout(), false));
        c.add(new AuditCase("PcElsewhereLayout", PcElsewhereLayout.layout(), false));
        c.add(new AuditCase("TeamPeekerLayout", TeamPeekerLayout.layout(), false));
        c.add(new AuditCase("TeamPeekerLayout(dialog)", TeamPeekerLayout.dialogLayout(), false));
        c.add(new AuditCase("TeamPeekerLayout(licence)", TeamPeekerLayout.licenceLayout(), false));
        c.add(new AuditCase("TeamPeekerLayout(files)", TeamPeekerLayout.filesLayout(), false));
        final int cw = ClusterSectionsLayout.WIDTH;
        final int ch = ClusterSectionsLayout.HEIGHT;
        c.add(new AuditCase("ClusterSectionsLayout(jobs)", ClusterSectionsLayout.jobs(cw, ch), false));
        c.add(new AuditCase("ClusterSectionsLayout(inventory)", ClusterSectionsLayout.inventory(cw, ch), false));
        c.add(new AuditCase("ClusterSectionsLayout(images)", ClusterSectionsLayout.images(cw, ch), false));
        c.add(new AuditCase("ClusterSectionsLayout(monitoring)", ClusterSectionsLayout.monitoring(cw, ch), false));
        c.add(new AuditCase("WeatherLayout", WeatherLayout.forecast(WeatherLayout.WIDTH, WeatherLayout.HEIGHT),
                false));
        final int sw = SeismicViewerLayout.WIDTH;
        final int sh = SeismicViewerLayout.HEIGHT;
        c.add(new AuditCase("SeismicViewerLayout(volume)", SeismicViewerLayout.volume(sw, sh), false));
        c.add(new AuditCase("SeismicViewerLayout(slices)", SeismicViewerLayout.slices(sw, sh), false));
        c.add(new AuditCase("SeismicViewerLayout(open)", SeismicViewerLayout.open(sw, sh), false));
        c.add(new AuditCase("SeismicStationLayout", SeismicStationLayout.layout(), false));
        return c;
    }

    @Test
    void noLayoutHasOverlappingSolids() {
        for (final AuditCase c : cases()) {
            assertTrue(c.layout().overlaps().isEmpty(),
                    c.label() + " has overlapping solid elements: " + c.layout().overlaps());
        }
    }

    @Test
    void noLayoutSpillsOutOfItsFrame() {
        for (final AuditCase c : cases()) {
            assertTrue(c.layout().outOfBounds().isEmpty(),
                    c.label() + " has elements drawn out of frame: " + c.layout().outOfBounds());
        }
    }

    @Test
    void noLayoutHasInvisibleSolids() {
        for (final AuditCase c : cases()) {
            assertTrue(c.layout().zeroSizedSolids().isEmpty(),
                    c.label() + " has zero-sized (invisible) solid elements: " + c.layout().zeroSizedSolids());
        }
    }

    @Test
    void fixedSizeLayoutsFitTheScreenBudget() {
        for (final AuditCase c : cases()) {
            if (!c.fixedSize()) {
                continue;
            }
            assertTrue(c.layout().width() <= c.widthBudget(),
                    c.label() + " width " + c.layout().width() + " exceeds the " + c.widthBudget() + "px budget");
            assertTrue(c.layout().height() <= c.heightBudget(),
                    c.label() + " height " + c.layout().height() + " exceeds the " + c.heightBudget() + "px budget");
        }
    }

    @Test
    void everyLayoutFactoryHasAnAuditCase() throws Exception {
        /*
         * Reflection guard: any class in the layout package that produces a GuiLayout must be covered by
         * cases() above. A new screen layout added without an audit case fails here, so coverage cannot regress.
         */
        final List<Class<?>> classes = layoutClasses();
        assertFalse(classes.isEmpty(), "no *Layout classes found on the classpath, the scan path is wrong");
        for (final Class<?> cls : classes) {
            final boolean producesLayout = Arrays.stream(cls.getDeclaredMethods())
                    .anyMatch(m -> Modifier.isStatic(m.getModifiers()) && Modifier.isPublic(m.getModifiers())
                            && m.getReturnType() == GuiLayout.class);
            if (producesLayout) {
                assertTrue(COVERED.contains(cls.getSimpleName()),
                        cls.getSimpleName() + " produces a GuiLayout but has no audit case in LayoutAuditTest"
                                + ", add it to cases() and COVERED");
            }
        }
    }

    /** Loads every {@code *Layout} class in the computing layout package from the compiled-classes directory.
     *  Anchored on a known layout class's code source (the {@code build/classes/java/main} root under Gradle),
     *  which is more robust than a context-classloader resource lookup. */
    private static List<Class<?>> layoutClasses() throws Exception {
        final String pkg = "dev.jstech.computers.gui.layout";
        final URL loc = BusLayout.class.getProtectionDomain().getCodeSource().getLocation();
        final File classesRoot = new File(loc.toURI());
        final File dir = new File(classesRoot, pkg.replace('.', '/'));
        final List<Class<?>> out = new ArrayList<>();
        final File[] files = dir.listFiles((d, name) -> name.endsWith("Layout.class") && !name.contains("$"));
        if (files == null) {
            return out;
        }
        for (final File f : files) {
            final String simple = f.getName().substring(0, f.getName().length() - ".class".length());
            out.add(Class.forName(pkg + "." + simple));
        }
        return out;
    }
}
