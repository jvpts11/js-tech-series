/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.MediaDevices;
import dev.jstech.computers.QuantumDevices;
import dev.jstech.computers.SeismicDevices;
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.WearableItems;
import dev.jstech.computers.chain.ChainBenches;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.catalogue.SoftwareCatalogueItem;
import dev.jstech.computers.client.catalogue.CapsuleShow;
import dev.jstech.computers.client.catalogue.CatalogueScreen;
import dev.jstech.computers.client.chain.ChainEmitters;
import dev.jstech.computers.client.chain.ChainFaceScreens;
import dev.jstech.computers.client.chain.ChainMachineItemRenderer;
import dev.jstech.computers.client.chain.ChainMachineRenderer;
import dev.jstech.computers.client.chain.ChainRecipePages;
import dev.jstech.computers.client.chain.ChainRigs;
import dev.jstech.computers.client.chain.PortMarkPainter;
import dev.jstech.computers.client.portable.CameraAim;
import dev.jstech.computers.client.portable.CameraShots;
import dev.jstech.computers.client.portable.PortableApps;
import dev.jstech.computers.client.portable.PortableItemRenderer;
import dev.jstech.computers.client.portable.PortableScreen;
import dev.jstech.computers.client.portable.PortableViews;
import dev.jstech.computers.plant.CoolingPlant;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.block.IBootMenuScreenOpener;
import dev.jstech.computers.block.IFirmwareScreenOpener;
import dev.jstech.computers.block.IInstallDoneScreenOpener;
import dev.jstech.computers.block.IInstallProgressScreenOpener;
import dev.jstech.computers.block.IInstallerScreenOpener;
import dev.jstech.computers.block.IKvmScreenOpener;
import dev.jstech.computers.block.IPostScreenOpener;
import dev.jstech.computers.block.ICrashScreenOpener;
import dev.jstech.computers.block.ISystemBootScreenOpener;
import dev.jstech.computers.api.client.IOperatingSpaceScreen;
import dev.jstech.computers.api.client.OperatingSpaceScreens;
import dev.jstech.computers.client.audio.SoundfoundryCoverArt;
import dev.jstech.computers.client.audio.SoundfoundryPages;
import dev.jstech.computers.client.audio.SoundfoundryShares;
import dev.jstech.computers.client.audio.SoundfoundryStates;
import dev.jstech.computers.client.bus.ExportBusScreen;
import dev.jstech.computers.client.module.MainframeModuleScreen;
import dev.jstech.computers.client.monitor.HoloWords;
import dev.jstech.computers.client.monitor.MonitorPictureCache;
import dev.jstech.computers.client.monitor.MonitorScreenRenderer;
import dev.jstech.computers.client.printer.PrintedPaperFrames;
import dev.jstech.computers.client.printer.PrintedPaperScreen;
import dev.jstech.computers.client.printer.PrintedPictureTextures;
import dev.jstech.computers.monitor.IMonitorPictureSink;
import dev.jstech.computers.notebook.NotebookMachines;
import dev.jstech.computers.operation.payload.program.IDebugStateSink;
import dev.jstech.computers.operation.payload.program.IStudioPhonesSink;
import dev.jstech.computers.printer.IPrintedPaperReader;
import dev.jstech.computers.client.bus.ExternalStorageBusScreen;
import dev.jstech.computers.client.bus.ImportBusScreen;
import dev.jstech.computers.client.bus.LogisticsUplinkScreen;
import dev.jstech.computers.client.bus.CraftingInterfaceScreen;
import dev.jstech.computers.client.bus.CraftingRouterScreen;
import dev.jstech.computers.client.bus.ReceivingBusScreen;
import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.ContinuityHandoff;
import dev.jstech.computers.client.os.DesktopPhoto;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.NetworkCraftables;
import dev.jstech.computers.client.os.SigmaImages;
import dev.jstech.computers.client.os.StudioDebug;
import dev.jstech.computers.client.os.VirtualStudioApp;
import dev.jstech.computers.client.term.PromptCompletion;
import dev.jstech.computers.item.CabinetBlockItem;
import dev.jstech.computers.item.SeismicMapItem;
import dev.jstech.computers.menu.CommandPromptMenu;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.menu.MainframeMenu;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.client.model.kit.KitArmorModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderItemInFrameEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client-only wiring for the Computing module: binds each computer menu to its screen, registers the data-cable renderer that draws mounted bus parts, and makes the standalone funnel part models available to the model manager.
 */
public final class ComputingClientSetup {

    /** The operating space the mod itself brings, which is what MC-NET ships with. */
    private static final ResourceLocation INTERACTOR =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "interactor");

    private ComputingClientSetup() {
    }

    /** Hands the buses what this answers, once, from the mod's client constructor. */
    public static void listen(final IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, ComputingClientSetup::onLoggingOut);
        NeoForge.EVENT_BUS.addListener(RenderItemInFrameEvent.class, ComputingClientSetup::onRenderItemInFrame);
        // The portables' cameras take the world as it is drawn, before the hand and the HUD.
        CameraShots.listen();
        CameraAim.listen(modBus);
        // A program asked to look at the desktop takes its picture once the frame is drawn.
        DesktopPhoto.listen();
        // The names over a hologram are written once all that stands behind them is drawn.
        HoloWords.listen();
        // The chain's machines: what each gives off while it works, and letting it go.
        ChainEmitters.listen(modBus);
        ChainRigs.listen(modBus);
        ChainMachineRenderer.listen();
        PrebuilderSounds.listen();
        ChainFaceScreens.listen(modBus);
        ChainRecipePages.listen(modBus);
        modBus.addListener(RegisterMenuScreensEvent.class, ComputingClientSetup::registerScreens);
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, ComputingClientSetup::registerRenderers);
        // The capsule an order of the software catalogue comes down in, and its fire.
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, CapsuleShow::registerRenderer);
        CapsuleShow.listen();
        modBus.addListener(RegisterClientExtensionsEvent.class, ComputingClientSetup::registerItemRenderers);
        // A notebook battery's second bar, its charge over its wear.
        modBus.addListener(RegisterItemDecorationsEvent.class, NotebookBatteryBars::onRegister);
    }

    public static void onLoggingOut(final ClientPlayerNetworkEvent.LoggingOut event) {
        // The desktop's per-machine caches belong to the world being left.
        ActiveDesktop.forgetClientState();
        CommandPromptScreen.forgetClientState();
        PromptCompletion.forgetClientState();
        SoundfoundryStates.clear();
        SoundfoundryShares.clear();
        SoundfoundryPages.clear();
        SoundfoundryCoverArt.clear();
        PrintedPictureTextures.forgetAll();
        SigmaImages.clear();
        PortableViews.clear();
        PortableApps.clear();
        ContinuityHandoff.clear();
        NetworkCraftables.clear();
        NotebookMachines.clearClient();
        // Last of all, whatever is kept by machine and no line above let go of, and which machine stood where.
        MachineAt.leftTheWorld();
    }

    /** A printed picture in an item frame shows on it, as a map does. */
    public static void onRenderItemInFrame(final RenderItemInFrameEvent event) {
        PrintedPaperFrames.onRenderItemInFrame(event);
    }

    public static void registerScreens(final RegisterMenuScreensEvent event) {
        // Wire the client-side firmware screen opener so blocks can open it without importing Minecraft.
        IFirmwareScreenOpener.Holder.set((pos, monitorPos, kind, house, name) -> FirmwareScreen.expect(kind, house));
        IDebugStateSink.Holder.set(StudioDebug::deliver);
        IStudioPhonesSink.Holder.set(VirtualStudioApp::deliver);
        SeismicMapItem.reader(map -> Minecraft.getInstance().setScreen(new SeismicMapScreen(map)));
        SoftwareCatalogueItem.reader(() -> Minecraft.getInstance().setScreen(new CatalogueScreen()));
        IPostScreenOpener.Holder.set((pos, monitorPos, kind, name, remaining, halted, complaint, quince, damaged) ->
                BootSequenceScreen.expect(kind, name, remaining, halted, complaint, quince, damaged));
        IInstallDoneScreenOpener.Holder.set(
                (pos, monitorPos, kind, osName, targetLabel, targetSlot, failure) -> {
                    if (failure.isEmpty()) {
                        OsInstallScreen.expectDone(kind, osName, targetLabel, targetSlot);
                    } else {
                        OsInstallScreen.expectFailed(kind, osName, targetLabel, failure);
                    }
                    OsInstallScreen.refreshOpen(pos);
                });
        /*
         * Written down first, always, and then given to the screen already showing it. Both, and in that order:
         * an installer on screen takes the new page in place, so a page that changes under the player does not
         * throw away what they were in the middle of typing, and the copy kept here is what the screen is built
         * from if it is ever built again. Only handing it to the open screen left that copy at whatever page had
         * arrived last with the screen shut, so a rebuild put the player back on it.
         */
        IInstallerScreenOpener.Holder.set(payload -> {
            InstallerScreen.expect(payload);
            if (Minecraft.getInstance().screen instanceof InstallerScreen open
                    && open.isFor(payload.hostPos())) {
                open.accept(payload);
            }
        });
        IBootMenuScreenOpener.Holder.set(
                (pos, monitorPos, menu, remaining) -> BootMenuScreen.expect(menu, remaining));
        /*
         * What is on the glass arrives before the session that shows it, so these hand the content over and
         * the menu opening is what puts the screen up.
         */
        ISystemBootScreenOpener.Holder.set(
                (pos, monitorPos, sequence, remaining, total, endsDark, splash, who, check) ->
                        SystemBootScreen.expect(sequence, remaining, total, endsDark, splash, who, check));
        ICrashScreenOpener.Holder.set(CrashScreen::expect);
        // A portable used is held up in the middle of the view.
        Portables.useOpener(hand -> {
            final Minecraft game = Minecraft.getInstance();
            if (game.player != null && game.player.getItemInHand(hand).getItem() instanceof PortableItem item) {
                game.setScreen(new PortableScreen(hand, item.model()));
            }
        });
        // One its server keeps held up with no screen of it up here is told it was put down.
        Portables.useHeldUpCheck(PortableScreen::putDownIfLeft);
        // One standing in its dock is used where it stands, still charging.
        Portables.useDockOpener(dock -> {
            final PortableScreen docked = PortableScreen.docked(dock);
            if (docked != null) {
                Minecraft.getInstance().setScreen(docked);
            }
        });
        IInstallProgressScreenOpener.Holder.set(
                (pos, monitorPos, kind, osName, targetLabel, ticksLeft, ticksTotal) -> {
                    OsInstallScreen.expectWorking(kind, osName, targetLabel, ticksLeft, ticksTotal);
                    OsInstallScreen.refreshOpen(pos);
                });
        IKvmScreenOpener.Holder.set(KvmChannelScreen::expect);
        IMonitorPictureSink.Holder.set(MonitorPictureCache::accept);
        IPrintedPaperReader.Holder.set(PrintedPaperScreen::open);

        /*
         * Every session on a monitor that is not a system shares one menu, so which screen it opens is read
         * off the phase it carries rather than off a menu type of its own.
         */
        event.register(ComputingMenus.MONITOR_SESSION_MENU.get(),
                (final MonitorSessionMenu menu, final Inventory inv, final Component title) ->
                        switch (menu.phase()) {
                            case POST -> new BootSequenceScreen(menu, inv, title);
                            case INSTALL_PROGRESS -> new OsInstallScreen(menu, inv, title);
                            case FIRMWARE -> new FirmwareScreen(menu, inv, title);
                            case INSTALLER -> new InstallerScreen(menu, inv, title);
                            case BOOT_MENU -> new BootMenuScreen(menu, inv, title);
                            case KVM -> new KvmChannelScreen(menu, inv, title);
                            case SYSTEM_CRASH -> new CrashScreen(menu, inv, title);
                            case PLAYER_SCREEN -> new PlayerTextScreen(menu, inv, title);
                            case RESCUE -> new RescueScreen(menu, inv, title);
                            default -> new SystemBootScreen(menu, inv, title);
                        });
        event.register(ComputingMenus.DESKTOP_MENU.get(), DesktopScreen::new);
        event.<MainframeMenu, MainframeScreen>register(ComputingMenus.MAINFRAME_MENU.get(), (menu, inv, title) ->
                menu.madeToLend() ? new SubframeScreen(menu, inv, title) : new MainframeScreen(menu, inv, title));
        event.register(ComputingMenus.WAN_GATEWAY_MENU.get(), WanGatewayScreen::new);
        event.register(ComputingMenus.MINING_COMPUTER_MENU.get(), MiningComputerScreen::new);
        event.register(ComputingMenus.ASIC_MENU.get(), AsicScreen::new);
        event.register(ComputingMenus.CRYPTO_SHOP_TERMINAL_MENU.get(), CryptoShopTerminalScreen::new);
        event.register(ComputingMenus.SEISMIC_STATION_MENU.get(), SeismicStationScreen::new);
        event.register(ComputingMenus.PRINTER_3D_MENU.get(), Printer3DScreen::new);
        event.register(ComputingMenus.PERSONAL_COMPUTER_MENU.get(), PersonalComputerScreen::new);
        event.register(ComputingMenus.NOTEBOOK_MENU.get(), NotebookScreen::new);
        event.register(ComputingMenus.NOTEBOOK_DOCK_MENU.get(), NotebookDockScreen::new);
        event.register(ComputingMenus.NOTEBOOK_CHARGER_MENU.get(), NotebookChargerScreen::new);
        event.register(ComputingMenus.UPS_MENU.get(), UpsScreen::new);
        event.register(ComputingMenus.CRAFTING_COMPUTER_MENU.get(), CraftingComputerScreen::new);
        event.register(ComputingMenus.CLUSTER_MANAGEMENT_COMPUTER_MENU.get(), ClusterManagementComputerScreen::new);
        event.register(ComputingMenus.PATTERN_ENCODER_MENU.get(), PatternEncoderScreen::new);
        event.register(ComputingMenus.PRINTER_MENU.get(), PrinterScreen::new);
        event.register(ComputingMenus.SCANNER_MENU.get(), ScannerScreen::new);
        event.register(ComputingMenus.EXTENDED_CD_DRIVE_MENU.get(), ExtendedCdDriveScreen::new);
        event.register(ComputingMenus.WORKBENCH_MENU.get(), WorkbenchScreen::new);
        event.register(ComputingMenus.DOCK_STATION_MENU.get(), DockStationScreen::new);
        event.register(ComputingMenus.NETWORK_GATEWAY_MENU.get(), NetworkGatewayScreen::new);
        event.register(ComputingMenus.COMMAND_PROMPT_MENU.get(),
                (final CommandPromptMenu menu,
                 final Inventory inv,
                 final Component title) -> new CommandPromptScreen<>(menu, inv, title));
        event.register(ComputingMenus.DOS_TERMINAL_MENU.get(), DosTerminalScreen::new);
        event.register(ComputingMenus.LINUX_TTY_MENU.get(), LinuxTtyScreen::new);
        event.register(ComputingMenus.NET_TERMINAL_MENU.get(), NetTerminalScreen::new);
        event.register(ComputingMenus.SERVER_RACK_MENU.get(), ServerRackScreen::new);
        event.register(ComputingMenus.IMMERSION_TANK_MENU.get(), ImmersionTankScreen::new);
        event.register(ComputingMenus.MAINFRAME_MODULE_MENU.get(), MainframeModuleScreen::new);
        event.register(ComputingMenus.QUANTUM_COMPUTER_MENU.get(), QuantumComputerScreen::new);
        event.register(ComputingMenus.SERVER_ROUTER_MENU.get(), ServerRouterScreen::new);
        event.register(ComputingMenus.SPEAKER_MENU.get(), SpeakerScreen::new);
        event.register(ComputingMenus.REDSTONE_INTERFACE_MENU.get(), RedstoneInterfaceScreen::new);
        event.register(ComputingMenus.SERVER_ASSEMBLY_MENU.get(), ServerAssemblyScreen::new);
        event.register(ComputingMenus.FLOOR_SERVER_MENU.get(), FloorServerScreen::new);
        // The screens of the blocks for Create: none of them names Create's classes.
        event.register(ComputingMenus.ROTATIONAL_INTERFACE_MENU.get(), RotationalInterfaceScreen::new);
        event.register(ComputingMenus.ROTATIONAL_SCANNER_MENU.get(), RotationalScannerScreen::new);
        event.register(ComputingMenus.STATION_MONITOR_MENU.get(), StationMonitorScreen::new);
        event.register(ComputingMenus.LOGISTICS_UPLINK_MENU.get(), LogisticsUplinkScreen::new);
        /*
         * The one place an operating space is chosen. The mod's own is registered through the same door an
         * addon uses, so it is the API's first client rather than a special case behind it; a machine whose
         * space nobody draws falls back to the Interactor, never to a blank screen.
         */
        OperatingSpaceScreens.register(INTERACTOR, (space, inv, title) ->
                new ComputerTerminalScreen(((TerminalSpaceOpening) space).terminal(), inv, title));
        // BorderLink's space is the same glass with its own headings: the gateway's ports, its log and the prompt.
        OperatingSpaceScreens.register(Programs.BORDERLINK, (space, inv, title) ->
                new ComputerTerminalScreen(((TerminalSpaceOpening) space).terminal(), inv, title));
        event.register(ComputingMenus.COMPUTER_TERMINAL_MENU.get(), ComputingClientSetup::spaceScreen);
        event.register(ComputingMenus.EXPORT_BUS_MENU.get(), ExportBusScreen::new);
        event.register(ComputingMenus.IMPORT_BUS_MENU.get(), ImportBusScreen::new);
        event.register(ComputingMenus.EXTERNAL_STORAGE_BUS_MENU.get(), ExternalStorageBusScreen::new);
        event.register(ComputingMenus.CRAFTING_ROUTER_MENU.get(), CraftingRouterScreen::new);
        event.register(ComputingMenus.RECEIVING_BUS_MENU.get(), ReceivingBusScreen::new);
        event.register(ComputingMenus.CRAFTING_INTERFACE_MENU.get(), CraftingInterfaceScreen::new);
    }

    public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        // Every rack cabinet (server, per era, and supercomputer) is one model on its origin.
        event.registerBlockEntityRenderer(ComputingModule.SERVER_RACK_BE.get(), RackRenderer::create);
        event.registerBlockEntityRenderer(ComputingModule.IMMERSION_TANK_BE.get(), ImmersionTankRenderer::create);
        event.registerBlockEntityRenderer(QuantumDevices.COMPUTER_BE.get(), QuantumComputerRenderer::create);
        // The Mainframe is the same idea: one cabinet per era, drawn from the origin block.
        event.registerBlockEntityRenderer(ComputingModule.MAINFRAME_BE.get(), CabinetRenderer::mainframe);
        event.registerBlockEntityRenderer(ComputingModule.SUBFRAME_BE.get(), SubframeRenderer::create);
        // Its modules, each kind's block entity drawn as the module of its style.
        event.registerBlockEntityRenderer(MainframeModules.PARTS_BE.get(), MainframeModuleRenderer::create);
        event.registerBlockEntityRenderer(MainframeModules.TAPE_BE.get(), MainframeModuleRenderer::create);
        event.registerBlockEntityRenderer(MainframeModules.POWER_BE.get(), MainframeModuleRenderer::create);
        event.registerBlockEntityRenderer(MainframeModules.IO_BE.get(), MainframeModuleRenderer::create);
        event.registerBlockEntityRenderer(MainframeModules.CONSOLE_BE.get(), MainframeModuleRenderer::create);
        event.registerBlockEntityRenderer(MainframeModules.COOLING_BE.get(), MainframeModuleRenderer::create);
        event.registerBlockEntityRenderer(MainframeModules.BROUGHT_BE.get(), MainframeModuleRenderer::create);
        // And the WAN Gateway Computer, a block wider, with its line modules.
        event.registerBlockEntityRenderer(ComputingModule.WAN_GATEWAY_BE.get(), WanGatewayRenderer::create);
        // The CDU, a rack's cabinet with pumps in its bay, drawn whole from its origin too.
        event.registerBlockEntityRenderer(CoolingPlant.CDU_BE.get(), CduRenderer::create);
        // The Portable Computational Interface's connector, out of its face to meet another's; with Create only.
        if (IntegrationBlocks.PCI_BE != null) {
            event.registerBlockEntityRenderer(IntegrationBlocks.PCI_BE.get(),
                    PortableComputationalInterfaceRenderer::new);
        }
        // The Mining Computers: each era's open frame, the parts in it, the cards standing on its risers.
        event.registerBlockEntityRenderer(ComputingModule.MINING_COMPUTER_BE.get(), RigRenderer::create);
        // The Floor Servers: each model lying with its top cover off, its fans turning while its server runs.
        event.registerBlockEntityRenderer(ComputingModule.FLOOR_SERVER_BE.get(), FloorServerRenderer::create);
        // Blockwright's ASICs: each model's chassis, its fans turning while it mines.
        event.registerBlockEntityRenderer(ComputingModule.ASIC_BE.get(), AsicRenderer::create);
        // The 3D printers: each model's frame, its parts moving as it prints, and the item rising on its bed.
        event.registerBlockEntityRenderer(ComputingModule.PRINTER_3D_BE.get(), Printer3DRenderer::create);
        // The Pattern Encoder: one burner body per era, with its bay and lamps.
        event.registerBlockEntityRenderer(ComputingModule.PATTERN_ENCODER_BE.get(), PatternEncoderRenderer::create);
        event.registerBlockEntityRenderer(ComputingModule.PRINTER_BE.get(), PrinterRenderer::create);
        event.registerBlockEntityRenderer(MediaDevices.SCANNER_BE.get(), ScannerRenderer::create);
        event.registerBlockEntityRenderer(MediaDevices.VINYL_DRIVE_BE.get(), VinylDriveRenderer::create);
        event.registerBlockEntityRenderer(MediaDevices.EXTENDED_CD_DRIVE_BE.get(), ExtendedCdDriveRenderer::create);
        // The Seismic Survey Station: the rig two blocks long, its mass striking and its beacon turning as it records.
        event.registerBlockEntityRenderer(SeismicDevices.SEISMIC_STATION_BE.get(), SeismicStationRenderer::create);
        event.registerBlockEntityRenderer(ComputingModule.DOCK_STATION_BE.get(), DockStationRenderer::create);
        // The floppy, CD and DVD drives the same way.
        event.registerBlockEntityRenderer(ComputingModule.MEDIA_READER_BE.get(), MediaDriveRenderer::create);
        event.registerBlockEntityRenderer(ComputingModule.CRYPTO_SHOP_TERMINAL_BE.get(),
                CryptoShopTerminalRenderer::create);
        // The Redstone Interfaces: the sensor of each era, its lens and mode lamps showing what it does.
        event.registerBlockEntityRenderer(ComputingModule.REDSTONE_INTERFACE_BE.get(),
                RedstoneInterfaceRenderer::create);
        // The MF PowerGuards: the UPS of each era, its lamps showing whether the line or the battery carries the load.
        event.registerBlockEntityRenderer(ComputingModule.UPS_BE.get(), UpsRenderer::create);
        event.registerBlockEntityRenderer(ComputingModule.ACCESS_POINT_BE.get(), AccessPointRenderer::create);
        // The Mobile Device Charging Docks: each era's, with the portable standing in it.
        event.registerBlockEntityRenderer(PortableItems.CHARGING_DOCK_BE.get(), ChargingDockRenderer::create);
        // The notebooks on a desk: lid open or asleep, the live picture on their glass.
        event.registerBlockEntityRenderer(Notebooks.NOTEBOOK_BE.get(), NotebookRenderer::create);
        event.registerBlockEntityRenderer(Notebooks.DOCK_BE.get(), NotebookDockRenderer::create);
        event.registerBlockEntityRenderer(Notebooks.CHARGER_BE.get(), NotebookChargerRenderer::create);
        // The Electronics Workbenches: each era's, its socket and cord shown where its energy line comes in.
        event.registerBlockEntityRenderer(ChainBenches.BENCH_BE.get(), WorkbenchRenderer::create);
        for (final ChainMachine machine : ChainMachines.all()) {
            event.registerBlockEntityRenderer(ChainMachines.typeOf(machine), context -> chainRenderer(machine));
        }
        // The small computers: each machine's case, by its age and the case it comes in.
        event.registerBlockEntityRenderer(ComputingModule.PERSONAL_COMPUTER_BE.get(), ComputerRenderer::create);
        event.registerBlockEntityRenderer(ComputingModule.SMALL_COMPUTER_BE.get(), ComputerRenderer::create);
        event.registerBlockEntityRenderer(ComputingModule.CRAFTING_COMPUTER_BE.get(), ComputerRenderer::create);
        event.registerBlockEntityRenderer(ComputingModule.CLUSTER_MANAGEMENT_COMPUTER_BE.get(),
                ComputerRenderer::create);
        // The monitors: what the machine shows, live on the glass, and a big screen drawn whole.
        event.registerBlockEntityRenderer(ComputingModule.MONITOR_BE.get(), MonitorScreenRenderer::new);
    }

    /**
     * The item of every cabinet shows the cabinet, drawn with the same model the world shows; a portable in a hand
     * shows its own model, its screen lit.
     */
    public static void registerItemRenderers(final RegisterClientExtensionsEvent event) {
        final IClientItemExtensions cabinets = CabinetItemRenderer.extensions();
        final IClientItemExtensions portables = PortableItemRenderer.extensions();
        // The augmented reality glasses are drawn on the wearer's head, and on the Advanced dock, by their own model.
        event.registerItem(KitArmorModel.of(WearableItems.AR_GLASSES_MODEL.id()).extensions(),
                WearableItems.AR_GLASSES.get());
        // A Seismic Map shows its picture in the hand and in a frame, as the game's map does.
        event.registerItem(SeismicMapItemRenderer.extensions(), SeismicDevices.SEISMIC_MAP.get());
        // A Vaultis Coldkey shows its screen in the hand: its address and the balance it last saw.
        event.registerItem(ColdkeyItemRenderer.extensions(), ComputingModule.VAULTIS_COLDKEY.get());
        for (final Item item : BuiltInRegistries.ITEM) {
            if (item instanceof CabinetBlockItem) {
                event.registerItem(cabinets, item);
            } else if (item instanceof PortableItem) {
                event.registerItem(portables, item);
            }
        }
        // Each chain machine's own terminal shows the formed machine, the recipe viewers' picture of it.
        for (final ChainMachine machine : ChainMachines.all()) {
            event.registerItem(ChainMachineItemRenderer.extensions(ChainMachines.modelOf(machine)),
                    ChainMachines.terminalOf(machine).get().asItem());
        }
        // The CDU's item shows the CDU, in a slot, a hand and the recipe viewers alike.
        event.registerItem(ChainMachineItemRenderer.extensions(CoolingPlant.CDU_MODEL), CoolingPlant.CDU.get()
                .asItem());
    }

    /*
     * The screen of a machine's operating space: the one its space registered, handed the opening behind the API's
     * narrow face, or the Interactor's when nobody draws that space. A space builds its screen on the menu the opening
     * hands it, so whatever type it says, the screen is this menu's.
     */
    @SuppressWarnings("unchecked")
    private static AbstractContainerScreen<ComputerTerminalMenu> spaceScreen(final ComputerTerminalMenu menu,
                                                                             final Inventory inv,
                                                                             final Component title) {
        final IOperatingSpaceScreen space = OperatingSpaceScreens.get(menu.spaceId());
        final AbstractContainerScreen<?> screen = space == null ? null
                : space.open(new TerminalSpaceOpening(menu), inv, title);
        return screen != null ? (AbstractContainerScreen<ComputerTerminalMenu>) screen
                : new ComputerTerminalScreen(menu, inv, title);
    }

    /*
     * A chain machine's renderer, drawing the pipe markings of its ports bound to one product: the Prebuilder's and
     * the Preinstaller's move with the work they are given.
     */
    private static BlockEntityRenderer<ChainMachineBlockEntity> chainRenderer(final ChainMachine machine) {
        return PortMarkPainter.marked(switch (machine.id()) {
            case "prebuilder", "large_prebuilder" -> PrebuilderRenderer.create(machine);
            case "preinstaller" -> PreinstallerRenderer.create(machine);
            case "large_preinstaller" -> LargePreinstallerRenderer.create(machine);
            default -> ChainMachineRenderer.create(machine);
        });
    }
}
