/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.registry;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.integration.create.LogisticsUplinkMenu;
import dev.jstech.computers.integration.create.RotationalInterfaceMenu;
import dev.jstech.computers.integration.create.RotationalScannerMenu;
import dev.jstech.computers.integration.create.StationMonitorMenu;
import dev.jstech.computers.menu.ClusterManagementComputerMenu;
import dev.jstech.computers.menu.CommandPromptMenu;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.menu.CraftingComputerMenu;
import dev.jstech.computers.menu.CraftingInterfaceMenu;
import dev.jstech.computers.menu.CraftingRouterMenu;
import dev.jstech.computers.menu.ExternalStorageBusMenu;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.menu.DockStationMenu;
import dev.jstech.computers.menu.DosTerminalMenu;
import dev.jstech.computers.menu.ExportBusMenu;
import dev.jstech.computers.menu.FloorServerMenu;
import dev.jstech.computers.menu.ImportBusMenu;
import dev.jstech.computers.menu.LinuxTtyMenu;
import dev.jstech.computers.menu.AsicMenu;
import dev.jstech.computers.menu.CryptoShopTerminalMenu;
import dev.jstech.computers.menu.SeismicStationMenu;
import dev.jstech.computers.menu.MainframeMenu;
import dev.jstech.computers.menu.MainframeModuleMenu;
import dev.jstech.computers.menu.MiningComputerMenu;
import dev.jstech.computers.menu.Printer3DMenu;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.menu.NetTerminalMenu;
import dev.jstech.computers.menu.NetworkGatewayMenu;
import dev.jstech.computers.menu.ExtendedCdDriveMenu;
import dev.jstech.computers.menu.NotebookChargerMenu;
import dev.jstech.computers.menu.NotebookDockMenu;
import dev.jstech.computers.menu.NotebookMenu;
import dev.jstech.computers.menu.PatternEncoderMenu;
import dev.jstech.computers.menu.PersonalComputerMenu;
import dev.jstech.computers.menu.PrinterMenu;
import dev.jstech.computers.menu.QuantumComputerMenu;
import dev.jstech.computers.menu.ReceivingBusMenu;
import dev.jstech.computers.menu.RedstoneInterfaceMenu;
import dev.jstech.computers.menu.ScannerMenu;
import dev.jstech.computers.menu.ImmersionTankMenu;
import dev.jstech.computers.menu.ServerAssemblyMenu;
import dev.jstech.computers.menu.ServerRackMenu;
import dev.jstech.computers.menu.ServerRouterMenu;
import dev.jstech.computers.menu.SpeakerMenu;
import dev.jstech.computers.menu.UpsMenu;
import dev.jstech.computers.menu.WanGatewayMenu;
import dev.jstech.computers.menu.WorkbenchMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.IContainerFactory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The menus the mod opens: the machines', the buses', and the sessions a monitor shows.
 */
public final class ComputingMenus {

    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, JsComputers.MODID);

    // The buses on a cable

    public static final DeferredHolder<MenuType<?>, MenuType<ExportBusMenu>> EXPORT_BUS_MENU =
            menu("export_bus", ExportBusMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<ImportBusMenu>> IMPORT_BUS_MENU =
            menu("import_bus", ImportBusMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<ExternalStorageBusMenu>> EXTERNAL_STORAGE_BUS_MENU =
            menu("external_storage_bus", ExternalStorageBusMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<CraftingRouterMenu>> CRAFTING_ROUTER_MENU =
            menu("crafting_input_router", CraftingRouterMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<ReceivingBusMenu>> RECEIVING_BUS_MENU =
            menu("receiving_bus", ReceivingBusMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<CraftingInterfaceMenu>> CRAFTING_INTERFACE_MENU =
            menu("crafting_interface", CraftingInterfaceMenu::fromNetwork);

    // The machines

    public static final DeferredHolder<MenuType<?>, MenuType<ServerRackMenu>> SERVER_RACK_MENU =
            menu("server_rack", ServerRackMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<ServerAssemblyMenu>> SERVER_ASSEMBLY_MENU =
            menu("server_assembly", ServerAssemblyMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<ImmersionTankMenu>> IMMERSION_TANK_MENU =
            menu("immersion_tank", ImmersionTankMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<QuantumComputerMenu>> QUANTUM_COMPUTER_MENU =
            menu("quantum_computer", QuantumComputerMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<MainframeModuleMenu>> MAINFRAME_MODULE_MENU =
            menu("mainframe_module", MainframeModuleMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<FloorServerMenu>> FLOOR_SERVER_MENU =
            menu("floor_server", FloorServerMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<PatternEncoderMenu>> PATTERN_ENCODER_MENU =
            menu("pattern_encoder", PatternEncoderMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<PrinterMenu>> PRINTER_MENU =
            menu("printer", PrinterMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<ScannerMenu>> SCANNER_MENU =
            menu("scanner", ScannerMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<ExtendedCdDriveMenu>> EXTENDED_CD_DRIVE_MENU =
            menu("extended_cd_drive", ExtendedCdDriveMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<DockStationMenu>> DOCK_STATION_MENU =
            menu("dock_station", DockStationMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<NetworkGatewayMenu>> NETWORK_GATEWAY_MENU =
            menu("network_gateway", NetworkGatewayMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<MainframeMenu>> MAINFRAME_MENU =
            menu("mainframe", MainframeMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<WanGatewayMenu>> WAN_GATEWAY_MENU =
            menu("wan_gateway", WanGatewayMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<MiningComputerMenu>> MINING_COMPUTER_MENU =
            menu("mining_computer", MiningComputerMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<AsicMenu>> ASIC_MENU =
            menu("asic", AsicMenu::fromNetwork);
    public static final DeferredHolder<MenuType<?>, MenuType<CryptoShopTerminalMenu>> CRYPTO_SHOP_TERMINAL_MENU =
            menu("crypto_shop_terminal", CryptoShopTerminalMenu::fromNetwork);
    public static final DeferredHolder<MenuType<?>, MenuType<SeismicStationMenu>> SEISMIC_STATION_MENU =
            menu("seismic_survey_station", SeismicStationMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<Printer3DMenu>> PRINTER_3D_MENU =
            menu("printer_3d", Printer3DMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<PersonalComputerMenu>> PERSONAL_COMPUTER_MENU =
            menu("personal_computer", PersonalComputerMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<NotebookMenu>> NOTEBOOK_MENU =
            menu("notebook", NotebookMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<NotebookDockMenu>> NOTEBOOK_DOCK_MENU =
            menu("notebook_dock", NotebookDockMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<NotebookChargerMenu>> NOTEBOOK_CHARGER_MENU =
            menu("notebook_charger", NotebookChargerMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<UpsMenu>> UPS_MENU = menu("ups", UpsMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<CraftingComputerMenu>> CRAFTING_COMPUTER_MENU =
            menu("crafting_computer", CraftingComputerMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<ClusterManagementComputerMenu>>
            CLUSTER_MANAGEMENT_COMPUTER_MENU =
            menu("cluster_management_computer", ClusterManagementComputerMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<ServerRouterMenu>> SERVER_ROUTER_MENU =
            menu("server_router", ServerRouterMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<SpeakerMenu>> SPEAKER_MENU =
            menu("speaker", SpeakerMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<RedstoneInterfaceMenu>> REDSTONE_INTERFACE_MENU =
            menu("redstone_interface", RedstoneInterfaceMenu::fromNetwork);

    // The blocks for Create

    public static final DeferredHolder<MenuType<?>, MenuType<RotationalInterfaceMenu>> ROTATIONAL_INTERFACE_MENU =
            menu("rotational_interface", RotationalInterfaceMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<RotationalScannerMenu>> ROTATIONAL_SCANNER_MENU =
            menu("rotational_scanner", RotationalScannerMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<StationMonitorMenu>> STATION_MONITOR_MENU =
            menu("station_monitor", StationMonitorMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<LogisticsUplinkMenu>> LOGISTICS_UPLINK_MENU =
            menu("logistics_uplink", LogisticsUplinkMenu::fromNetwork);

    // What a monitor shows

    public static final DeferredHolder<MenuType<?>, MenuType<ComputerTerminalMenu>> COMPUTER_TERMINAL_MENU =
            menu("computer_terminal", ComputerTerminalMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<CommandPromptMenu>> COMMAND_PROMPT_MENU =
            menu("command_prompt", CommandPromptMenu::fromNetwork);

    /*
     * Every session on a monitor that is not a system: the self-test, the boot manager, the firmware setup,
     * a system coming up, an installer, and the rack's channel switch. One menu with a phase rather than one
     * per screen, because they carry exactly the same thing and differ only in what is drawn on the glass.
     */
    public static final DeferredHolder<MenuType<?>, MenuType<MonitorSessionMenu>> MONITOR_SESSION_MENU =
            menu("monitor_session", MonitorSessionMenu::fromNetwork);

    /*
     * Each terminal platform opens its own screen. They carry the same data and differ in how the machine
     * greets and where it stands, so no system is ever met in another's voice.
     */
    public static final DeferredHolder<MenuType<?>, MenuType<DosTerminalMenu>> DOS_TERMINAL_MENU =
            menu("dos_terminal", DosTerminalMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<LinuxTtyMenu>> LINUX_TTY_MENU =
            menu("linux_tty", LinuxTtyMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<NetTerminalMenu>> NET_TERMINAL_MENU =
            menu("net_terminal", NetTerminalMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<DesktopMenu>> DESKTOP_MENU =
            menu("desktop", DesktopMenu::fromNetwork);

    public static final DeferredHolder<MenuType<?>, MenuType<WorkbenchMenu>> WORKBENCH_MENU =
            menu("electronics_workbench", WorkbenchMenu::new);

    private ComputingMenus() {
    }

    public static void register(final IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }

    /** A menu opened with extra data from the server, read by the factory given. */
    private static <M extends AbstractContainerMenu> DeferredHolder<MenuType<?>, MenuType<M>> menu(
            final String id, final IContainerFactory<M> factory) {
        return MENUS.register(id, () -> IMenuTypeExtension.create(factory));
    }
}
