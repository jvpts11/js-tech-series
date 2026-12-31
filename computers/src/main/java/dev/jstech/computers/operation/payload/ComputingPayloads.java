/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.catalogue.CatalogueOrderPayload;
import dev.jstech.computers.operation.payload.automation.AutomationPayloads;
import dev.jstech.computers.operation.payload.cluster.ClusterManagerPayloads;
import dev.jstech.computers.operation.payload.crafting.CraftManagerPayloads;
import dev.jstech.computers.operation.payload.crafting.CraftPlannerPayloads;
import dev.jstech.computers.operation.payload.crafting.CraftingPayloads;
import dev.jstech.computers.operation.payload.desktop.DesktopPayloads;
import dev.jstech.computers.operation.payload.desktop.DevicePayloads;
import dev.jstech.computers.operation.payload.desktop.GamePayloads;
import dev.jstech.computers.operation.payload.desktop.FirewallPayloads;
import dev.jstech.computers.operation.payload.desktop.MachineAddressPayloads;
import dev.jstech.computers.operation.payload.desktop.JournalPayloads;
import dev.jstech.computers.operation.payload.desktop.ServicesPayloads;
import dev.jstech.computers.operation.payload.desktop.ThisPcPayloads;
import dev.jstech.computers.operation.payload.desktop.WelcomePayloads;
import dev.jstech.computers.operation.payload.desktop.HelpPayloads;
import dev.jstech.computers.operation.payload.desktop.WorkstationInfoPayloads;
import dev.jstech.computers.operation.payload.files.ArchivePayloads;
import dev.jstech.computers.operation.payload.files.FileEditPayloads;
import dev.jstech.computers.operation.payload.lithography.LithographyPayloads;
import dev.jstech.computers.operation.payload.neural.NeuralPayloads;
import dev.jstech.computers.operation.payload.paradox.ParadoxPayloads;
import dev.jstech.computers.operation.payload.sheet.SheetPayloads;
import dev.jstech.computers.operation.payload.music.SoundfoundryCoverPayloads;
import dev.jstech.computers.operation.payload.music.SoundfoundryPagePayloads;
import dev.jstech.computers.operation.payload.music.SoundfoundryPayloads;
import dev.jstech.computers.operation.payload.disccopy.DiscCopyPayloads;
import dev.jstech.computers.operation.payload.vinyl.VinylPayloads;
import dev.jstech.computers.operation.payload.music.SoundfoundrySharePayloads;
import dev.jstech.computers.operation.payload.social.SocialPayloads;
import dev.jstech.computers.operation.payload.teracoin.AsicAddressPayload;
import dev.jstech.computers.operation.payload.teracoin.MiningPanelPayloads;
import dev.jstech.computers.operation.payload.shop.ShopManagerPayloads;
import dev.jstech.computers.operation.payload.knot.KnotHubPayloads;
import dev.jstech.computers.operation.payload.souk.SoukPayloads;
import dev.jstech.computers.operation.payload.teracoin.StakingPanelPayloads;
import dev.jstech.computers.operation.payload.teracoin.WalletPayloads;
import dev.jstech.computers.operation.payload.backup.BackupPayloads;
import dev.jstech.computers.operation.payload.media.MediaPayloads;
import dev.jstech.computers.operation.payload.files.FilePayloads;
import dev.jstech.computers.operation.payload.files.FileTransferPayloads;
import dev.jstech.computers.operation.payload.files.TrashPayloads;
import dev.jstech.computers.operation.payload.crash.CrashPayloads;
import dev.jstech.computers.operation.payload.program.StorePayloads;
import dev.jstech.computers.operation.payload.program.StudioPhones;
import dev.jstech.computers.operation.payload.program.UpdatePayloads;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.operation.payload.firmware.NetBootPayloads;
import dev.jstech.computers.operation.payload.firmware.RescuePayloads;
import dev.jstech.computers.client.NotebookMirrors;
import dev.jstech.computers.client.os.PlayerPages;
import dev.jstech.computers.notebook.NotebookMirrorPayload;
import dev.jstech.computers.operation.payload.desktop.PlayerScreenPayloads;
import dev.jstech.computers.os.player.PlayerBoot;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.os.player.PlayerSystemsPayload;
import dev.jstech.computers.operation.payload.benchmark.BenchPayloads;
import dev.jstech.computers.operation.payload.contraption.ContraptionPayloads;
import dev.jstech.computers.operation.payload.firmware.InstallerPayloads;
import dev.jstech.computers.operation.payload.gateway.GatewayManagerPayloads;
import dev.jstech.computers.operation.payload.interactor.ItemInfoPayloads;
import dev.jstech.computers.operation.payload.interactor.ItemStandingPayloads;
import dev.jstech.computers.operation.payload.interactor.NetworkInteractorPayloads;
import dev.jstech.computers.operation.payload.iql.IqlPayloads;
import dev.jstech.computers.operation.payload.machine.MachinePayloads;
import dev.jstech.computers.operation.payload.network.BrowsePayloads;
import dev.jstech.computers.operation.payload.network.SiteInstallPayloads;
import dev.jstech.computers.operation.payload.network.SiteSetupPayloads;
import dev.jstech.computers.operation.payload.network.MirrorPayloads;
import dev.jstech.computers.operation.payload.network.RemotePayloads;
import dev.jstech.computers.operation.payload.network.ComputerWifiPayloads;
import dev.jstech.computers.operation.payload.network.DialUpPayloads;
import dev.jstech.computers.operation.payload.network.NetworkAddressingPayloads;
import dev.jstech.computers.operation.payload.network.NetworkEventPayloads;
import dev.jstech.computers.operation.payload.network.NetworkMapPayloads;
import dev.jstech.computers.operation.payload.network.NetworkPulsePayloads;
import dev.jstech.computers.operation.payload.network.NetworkPayloads;
import dev.jstech.computers.operation.payload.network.NetworkServicesPayloads;
import dev.jstech.computers.operation.payload.network.NetworkWirelessPayloads;
import dev.jstech.computers.operation.payload.nextgre.NextgrePayloads;
import dev.jstech.computers.operation.payload.prophet.ProphetPayloads;
import dev.jstech.computers.operation.payload.autodeck.AutodeckPayloads;
import dev.jstech.computers.operation.payload.supercomputer.SupercomputerAppPayloads;
import dev.jstech.computers.operation.payload.operations.OperationsPayloads;
import dev.jstech.computers.glasses.Glasses;
import dev.jstech.computers.operation.payload.portable.PortablePayloads;
import dev.jstech.computers.operation.payload.printer.PrintPayloads;
import dev.jstech.computers.operation.payload.program.ConsolePayloads;
import dev.jstech.computers.operation.payload.program.DebugPayloads;
import dev.jstech.computers.operation.payload.program.DesktopShellPayloads;
import dev.jstech.computers.operation.payload.program.LineChoicePayloads;
import dev.jstech.computers.operation.payload.program.ProgramPayloads;
import dev.jstech.computers.operation.payload.terminal.TerminalLocalPayloads;
import dev.jstech.computers.operation.payload.terminal.TerminalPayloads;
import dev.jstech.computers.operation.payload.wan.WanPayloads;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Hands the payload registrar to each feature class, which registers the payloads it handles beside their
 * handlers, so the gate on a payload a client sends is read in the same place as the code it protects.
 */
public final class ComputingPayloads {

    private ComputingPayloads() {
    }

    /** Hands the mod's bus the payloads, once, from the mod's constructor. */
    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterPayloadHandlersEvent.class, ComputingPayloads::register);
    }

    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1");
        ProgramPayloads.register(registrar);
        ConsolePayloads.register(registrar);
        DebugPayloads.register(registrar);
        StudioPhones.register(registrar);
        DesktopShellPayloads.register(registrar);
        LineChoicePayloads.register(registrar);
        FilePayloads.register(registrar);
        FileEditPayloads.register(registrar);
        ArchivePayloads.register(registrar);
        SheetPayloads.register(registrar);
        SocialPayloads.register(registrar);
        BackupPayloads.register(registrar);
        WalletPayloads.register(registrar);
        MiningPanelPayloads.register(registrar);
        StakingPanelPayloads.register(registrar);
        SoukPayloads.register(registrar);
        KnotHubPayloads.register(registrar);
        CatalogueOrderPayload.register(registrar);
        ShopManagerPayloads.register(registrar);
        LithographyPayloads.register(registrar);
        NeuralPayloads.register(registrar);
        AsicAddressPayload.register(registrar);
        MediaPayloads.register(registrar);
        SoundfoundryPayloads.register(registrar);
        VinylPayloads.register(registrar);
        DiscCopyPayloads.register(registrar);
        SoundfoundrySharePayloads.register(registrar);
        SoundfoundryPagePayloads.register(registrar);
        SoundfoundryCoverPayloads.register(registrar);
        FileTransferPayloads.register(registrar);
        TrashPayloads.register(registrar);
        DesktopPayloads.register(registrar);
        ThisPcPayloads.register(registrar);
        WelcomePayloads.register(registrar);
        WorkstationInfoPayloads.register(registrar);
        DevicePayloads.register(registrar);
        HelpPayloads.register(registrar);
        GamePayloads.register(registrar);
        IqlPayloads.register(registrar);
        NextgrePayloads.register(registrar);
        ProphetPayloads.register(registrar);
        AutodeckPayloads.register(registrar);
        SupercomputerAppPayloads.register(registrar);
        TerminalPayloads.register(registrar);
        TerminalLocalPayloads.register(registrar);
        NetworkInteractorPayloads.register(registrar);
        ItemInfoPayloads.register(registrar);
        ItemStandingPayloads.register(registrar);
        ContraptionPayloads.register(registrar);
        BenchPayloads.register(registrar);
        OperationsPayloads.register(registrar);
        CraftingPayloads.register(registrar);
        CraftPlannerPayloads.register(registrar);
        CraftManagerPayloads.register(registrar);
        ParadoxPayloads.register(registrar);
        NetworkPayloads.register(registrar);
        NetworkMapPayloads.register(registrar);
        NetworkPulsePayloads.register(registrar);
        NetworkServicesPayloads.register(registrar);
        NetworkWirelessPayloads.register(registrar);
        NetworkAddressingPayloads.register(registrar);
        MachineAddressPayloads.register(registrar);
        FirewallPayloads.register(registrar);
        ServicesPayloads.register(registrar);
        JournalPayloads.register(registrar);
        DialUpPayloads.register(registrar);
        BrowsePayloads.register(registrar);
        SiteInstallPayloads.register(registrar);
        SiteSetupPayloads.register(registrar);
        MirrorPayloads.register(registrar);
        RemotePayloads.register(registrar);
        ComputerWifiPayloads.register(registrar);
        NetworkEventPayloads.register(registrar);
        MachinePayloads.register(registrar);
        FirmwarePayloads.register(registrar);
        NetBootPayloads.register(registrar);
        RescuePayloads.register(registrar);
        // The systems and desktops the world's players built, which every lookup of a system falls back to.
        registrar.playToClient(PlayerSystemsPayload.TYPE, PlayerSystemsPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PlayerSystems.know(payload)));
        PlayerScreenPayloads.register(registrar);
        // What a notebook its player carries is now, which its desktop on the client reads.
        registrar.playToClient(NotebookMirrorPayload.TYPE, NotebookMirrorPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> NotebookMirrors.accept(payload, player)));
        // A player's system coming up: the picture its own calls set, for the monitor to draw.
        registrar.playToClient(PlayerBoot.TYPE, PlayerBoot.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> PlayerPages.accept(payload)));
        CrashPayloads.register(registrar);
        StorePayloads.register(registrar);
        UpdatePayloads.register(registrar);
        InstallerPayloads.register(registrar);
        AutomationPayloads.register(registrar);
        ClusterManagerPayloads.register(registrar);
        GatewayManagerPayloads.register(registrar);
        WanPayloads.register(registrar);
        PrintPayloads.register(registrar);
        PortablePayloads.register(registrar);
        Glasses.register(registrar);
    }
}
