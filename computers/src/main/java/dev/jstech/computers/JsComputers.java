/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import com.mojang.logging.LogUtils;
import dev.jstech.computers.advancement.MachineOperators;
import dev.jstech.computers.advancement.PendingAwards;
import dev.jstech.computers.advancement.ProgramTravels;
import dev.jstech.computers.api.ComputersRegisterEvent;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.chain.BoardJigs;
import dev.jstech.computers.chain.BoardParts;
import dev.jstech.computers.chain.ChainBenches;
import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.ChainDeposits;
import dev.jstech.computers.chain.ChainMaterials;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.ChipClasses;
import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.computers.chain.ExaParts;
import dev.jstech.computers.chain.MouldedParts;
import dev.jstech.computers.chain.machine.ArcTubeTooltip;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.chain.machine.MaskTooltip;
import dev.jstech.computers.chain.machine.WaferTooltip;
import dev.jstech.computers.audio.MusicImports;
import dev.jstech.computers.audio.VinylUploads;
import dev.jstech.computers.backup.BackupSchedule;
import dev.jstech.computers.benchmark.BenchBoard;
import dev.jstech.computers.block.BroughtDevices;
import dev.jstech.computers.block.SmallComputerBlock;
import dev.jstech.computers.block.part.ComputingParts;
import dev.jstech.computers.audio.catalog.SoundfoundryCatalog;
import dev.jstech.computers.audio.catalog.SoundfoundryCommand;
import dev.jstech.computers.catalogue.CatalogueOrders;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.contraption.ContraptionBook;
import dev.jstech.computers.crafting.BenchRecipes;
import dev.jstech.computers.crafting.MachineTimes;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.database.VectorIndexes;
import dev.jstech.computers.datagen.JscDataGenerators;
import dev.jstech.computers.dialup.DialUpCalls;
import dev.jstech.computers.dialup.TelephoneDirectory;
import dev.jstech.computers.eventlog.NetworkProgress;
import dev.jstech.computers.eventlog.NetworkWorldEvents;
import dev.jstech.computers.guide.ComputersGuide;
import dev.jstech.computers.hardware.HardwareKinds;
import dev.jstech.computers.integration.ae2.Ae2Computers;
import dev.jstech.computers.integration.create.CreateComputers;
import dev.jstech.computers.integration.jei.payload.JeiPayloads;
import dev.jstech.computers.integration.refined.RefinedComputers;
import dev.jstech.computers.internet.Addresses;
import dev.jstech.computers.internet.DomainConflicts;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.internet.FormerDomains;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkCertificates;
import dev.jstech.computers.internet.PortForwards;
import dev.jstech.computers.internet.SharedNames;
import dev.jstech.computers.item.PartTooltips;
import dev.jstech.computers.knot.KnotService;
import dev.jstech.computers.machine.BlazarLanguage;
import dev.jstech.computers.machine.DiscCopies;
import dev.jstech.computers.mirror.MirrorJobs;
import dev.jstech.computers.mirror.MirrorSite;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.supercomputer.SupercomputerNumbers;
import dev.jstech.computers.supercomputer.SupercomputerUses;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.computers.neural.AiSlop;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.remote.ShellSessions;
import dev.jstech.computers.remote.TeamPeekerNags;
import dev.jstech.computers.shop.ShopTerminals;
import dev.jstech.computers.souk.SoukService;
import dev.jstech.computers.souk.SoukTerminals;
import dev.jstech.computers.souk.SoukTicks;
import dev.jstech.computers.teracoin.EtheraMining;
import dev.jstech.computers.teracoin.TeracoinCommand;
import dev.jstech.computers.teracoin.TeracoinMining;
import dev.jstech.computers.machine.FileCopyJobs;
import dev.jstech.computers.machine.HarborSites;
import dev.jstech.computers.machine.NetworkLenders;
import dev.jstech.computers.machine.NetworkListening;
import dev.jstech.computers.machine.HttpTraffic;
import dev.jstech.computers.machine.PortTraffic;
import dev.jstech.computers.machine.MachineListing;
import dev.jstech.computers.machine.SigmaLanguage;
import dev.jstech.computers.machine.StatementItemNames;
import dev.jstech.computers.notebook.NotebookCords;
import dev.jstech.computers.notebook.NotebookMachines;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.InTransit;
import dev.jstech.computers.operation.payload.ComputingPayloads;
import dev.jstech.computers.operation.payload.PatternStudioPayloads;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.operation.payload.crafting.CraftingPayloads;
import dev.jstech.computers.operation.payload.program.DebugPayloads;
import dev.jstech.computers.operation.payload.update.UpdatePayloads;
import dev.jstech.computers.operation.payload.workshop.WorkshopPayloads;
import dev.jstech.computers.paradox.PlanLoaders;
import dev.jstech.computers.plant.CoolingPlant;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.computers.plant.ImmersionFluids;
import dev.jstech.computers.os.OsBootstrap;
import dev.jstech.computers.os.OsMotions;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ComponentKinds;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.SharedWindows;
import dev.jstech.computers.portable.PortableDocking;
import dev.jstech.computers.portable.app.AppRuns;
import dev.jstech.computers.glasses.Glasses;
import dev.jstech.computers.portable.app.AppShelf;
import dev.jstech.computers.portable.PortableEvents;
import dev.jstech.computers.portable.PortableMirrors;
import dev.jstech.computers.program.iql.query.QueryEvaluator;
import dev.jstech.computers.quantum.QuantumNetwork;
import dev.jstech.computers.rack.NetworkCabinets;
import dev.jstech.computers.storage.StorageVolumes;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.program.cli.man.CommandGuidePages;
import dev.jstech.computers.registry.ComputerRegistry;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.registry.OwnComputers;
import dev.jstech.computers.registry.OwnHardware;
import dev.jstech.computers.scan.ScanKeeper;
import dev.jstech.computers.scripting.ScriptedHardware;
import dev.jstech.computers.trace.IsmsTraces;
import dev.jstech.computers.wan.IciLinks;
import dev.jstech.core.audio.media.MediaKeepers;
import dev.jstech.core.jstechseries.operation.RegisterOperationTypesEvent;
import dev.jstech.core.jstechseries.peripheral.PeripheralCableType;
import dev.jstech.core.jstechseries.peripheral.PeripheralWorlds;
import dev.jstech.core.state.CoreStates;
import java.util.concurrent.atomic.AtomicBoolean;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import org.slf4j.Logger;

/**
 * Main mod entry point for J's Computers.
 */
@Mod(JsComputers.MODID)
public class JsComputers {

    public static final String MODID = "jsc";

    public static final Logger LOGGER = LogUtils.getLogger();

    /* Whether the register event went out: a data run would otherwise post it at setup and at gathering. */
    private static final AtomicBoolean REGISTRIES_OPENED = new AtomicBoolean();

    public JsComputers(IEventBus modEventBus, ModContainer modContainer) {
        LOGGER.info("J's Computers {} loaded.", modContainer.getModInfo().getVersion());

        // The settings of the machines themselves, beside the series' balance file rather than inside it.
        ComputersServerConfig.register(modEventBus, modContainer);
        // The permission nodes of its actions, before the game gathers every mod's.
        ComputersPermissions.declare();

        /*
         * What this mod adds to the Core is added at the moment the Core opens for it, and by the same event
         * an addon would use. Nothing here reaches into the Core's registries on its own, so the way in is
         * the way that is tried every time the game starts rather than a path only addons take.
         */
        modEventBus.addListener(RegisterOperationTypesEvent.class,
                event -> ComputingOperations.register(event.operations()));

        /*
         * The same, the other way round: this mod opens its own registries once, its languages among them,
         * and closes them when the loading is done, so that what a world can install does not change under
         * somebody playing it. Its own languages go in through the same event an addon's do.
         */
        modEventBus.addListener(ComputersRegisterEvent.class, JsComputers::addLanguages);
        // Its own parts too: an item it makes is a part because the event says so, as an addon's is.
        modEventBus.addListener(ComputersRegisterEvent.class, OwnHardware::declare);
        // And its own computers and servers, which a block or an item of it is because the event says so.
        modEventBus.addListener(ComputersRegisterEvent.class, OwnComputers::declare);
        // Then what a modpack's startup scripts declared, kept since they ran.
        modEventBus.addListener(ComputersRegisterEvent.class, ScriptedHardware::declare);
        // The small computers of every mod share one block entity, joined to it once every block is in.
        modEventBus.addListener(BlockEntityTypeAddBlocksEvent.class, SmallComputerBlock::joinTheirEntity);
        modEventBus.addListener(BlockEntityTypeAddBlocksEvent.class, BroughtDevices::joinTheirEntities);
        modEventBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(JsComputers::openRegistries));
        /*
         * A data run builds the mod without setting it up, and what it writes (the manuals' pages of parts, the
         * advancements of each era) reads the registries; they open there before anything is written.
         */
        modEventBus.addListener(EventPriority.HIGHEST, GatherDataEvent.class, event -> openRegistries());
        // The programs' runtime finds the mods' kinds of component through the list kept outside it.
        ComponentKinds.install();
        modEventBus.addListener(FMLLoadCompleteEvent.class, event -> event.enqueueWork(() -> {
            OsRegistry.freeze();
            ComponentKinds.freeze();
            JsComputersApi.languages().freeze();
            HardwareKinds.close();
            HostScope.close();
            HardwareRegistry.freeze();
            ComputerRegistry.freeze();
            // Every system and every mod's commands are known now, so each command's page in the manuals is too.
            CommandGuidePages.register();
        }));

        // The mod's chapter of the manuals and its own Guide to Operations, with the manual's item.
        ComputersGuide.declare();
        // What the own chain uses of J's Core's catalogue, and the veins its ores lie in.
        ChainMaterials.declare();
        // The cold and the hot water of the datacenter's cooling loops.
        CoolingWater.declare();
        // The oil and the two-phase fluid the immersion tank's servers stand in.
        ImmersionFluids.declare();
        CoolingPlant.declare();
        ChainDeposits.declare();
        ChainParts.declare();
        ExaParts.declare();
        // What an INFER's misses come out as.
        AiSlop.declare();
        ChainChips.declare();
        ChipWafers.declare();
        BoardParts.declare();
        MouldedParts.declare();
        BoardJigs.declare();
        ChainBenches.declare();
        // The chain's machines: their blocks before they form, then each machine and what it is made of.
        ChainMachineBlocks.declare(modEventBus);
        ChainMachines.declare();
        ComputingModule.register(modEventBus);
        // A block of the Core's own that takes the peripheral cable (the Structure Projector) links through our cables.
        PeripheralWorlds.register(PeripheralCableType.COMPUTING, PeripheralLinks.COMPUTING);
        // The buses mounted on cables, registered with the Core's parts.
        ComputingParts.register(modEventBus);
        MachineOperators.register(modEventBus);
        ProgramTravels.register(modEventBus);
        // What each player earned while away, kept with the world until they join.
        CoreStates.register(PendingAwards.WAITING);
        // Every network's addresses: the server is every network's ISP, each Mainframe its DHCP server.
        CoreStates.register(Addresses.BOOKS);
        CoreStates.register(Domains.DOMAINS);
        CoreStates.register(FormerDomains.FORMER);
        CoreStates.register(PortForwards.RULES);
        CoreStates.register(NetworkCertificates.BOOKS);
        // The changes to timed backups the Automation Engines out of reach are still to be told.
        CoreStates.register(BackupSchedule.OWED);
        // The world's telephone directory: every modem's number and where it was last put in.
        CoreStates.register(TelephoneDirectory.DIRECTORY);
        // Where each network's interdimensional gateway stands, for gateways in other dimensions to dial.
        CoreStates.register(IciLinks.PLACES);
        // What each network calls its contraptions, what their panels hold and the rules they keep.
        CoreStates.register(ContraptionBook.STATE);
        // How long the machines of each network take, and the plans that load the new ones by themselves.
        MachineTimes.register();
        PlanLoaders.register();
        // The scores players sent the server from their benchmarks.
        BenchBoard.listen();
        // Songs players bring from their own computers, kept on a computer's disk.
        MusicImports.register();
        // The sound of a disc a Vinyl RW Drive records, brought from the recording player's game.
        VinylUploads.register();
        // The catalogue's songs stay on the server however long nobody plays them.
        MediaKeepers.register(SoundfoundryCatalog::media);
        // How each desktop moves, declared before the data generation writes it and the packs replace it.
        OsMotions.declare();

        // What the mod answers on the buses, each part declared here rather than finding its own way in.
        OsBootstrap.listen(modEventBus);
        ComputingCapabilities.listen(modEventBus);
        ComputingPayloads.listen(modEventBus);
        PatternStudioPayloads.listen(modEventBus);
        UpdatePayloads.listen(modEventBus);
        WorkshopPayloads.listen(modEventBus);
        JeiPayloads.listen(modEventBus);
        // Create, behind its guard: computers on its contraptions and its kinetic networks read and set.
        CreateComputers.bootstrap(modEventBus);
        // AE2 and Refined Storage, each behind its guard: their networks and ours joined at an interface block.
        Ae2Computers.bootstrap(modEventBus);
        RefinedComputers.bootstrap(modEventBus);
        JscDataGenerators.listen(modEventBus);
        MachineOperators.listen();
        PendingAwards.listen();
        SoundfoundryCatalog.listen();
        ScanKeeper.listen();
        SoundfoundryCommand.listen();
        FileCopyJobs.listen();
        DiscCopies.listen();
        InTransit.listen();
        SharedNames.listen();
        DomainConflicts.listen();
        HostIndex.listen();
        BackupSchedule.listen();
        TeracoinMining.listen();
        EtheraMining.listen();
        // A server's own sites are asked in this order: a mirror's repositories, its containers, OpenSouk, then the
        // mirror's root.
        MirrorSite.listen();
        HarborSites.listen();
        SoukService.listen();
        KnotService.listen();
        MirrorSite.listenAtTheRoot();
        SoukTicks.listen();
        SoukTerminals.findWith(ShopTerminals::names);
        TeracoinCommand.listen();
        DebugPayloads.listen();
        NetworkListening.listen();
        NetworkCabinets.listen();
        NetworkLenders.listen();
        PortTraffic.listen();
        HttpTraffic.listen();
        DialUpCalls.listen();
        MirrorJobs.listen();
        // The software catalogue's orders, let go of over their players as each is due.
        CatalogueOrders.listen();
        // The supercomputers' job queue and the kinds of work it runs.
        Slurry.listen();
        SupercomputerUses.declare();
        QuantumNetwork.listen();
        SupercomputerNumbers.listen();
        // The AI: the synthetic items followed through the stores, and the models being made and loaded.
        SyntheticFlow.listen();
        VectorIndexes.listen();
        NeuralWork.listen();
        RowRunner.listen();
        // A query reads an item by the name the game shows it by too: WHERE item = 'Oak Planks'.
        QueryEvaluator.nameItemsBy(new StatementItemNames());
        RemoteSessions.listen();
        ShellSessions.listen();
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> SharedWindows.clear());
        TeamPeekerNags.listen();
        CraftingPayloads.listen();
        BenchRecipes.listen();
        // What the disks hold is written every few seconds while it changes, as the game writes the chunks around them.
        StorageVolumes.listen();
        ScreenSessions.listen();
        IsmsTraces.listen();
        NetworkWorldEvents.listen();
        NetworkProgress.listen();
        // The portables' watched items, lost devices and camera pictures.
        PortableEvents.listen();
        // The notebooks' machines: carried, put away, handed over, let go; and the chargers' cords held.
        NotebookMachines.listen();
        NotebookCords.listen();
        // Who uses the portable standing in a dock.
        PortableDocking.listen();
        // And who uses one from a computer's Your phone.
        PortableMirrors.listen();
        // The apps made by players: those running on the portables, and what the stores last read.
        AppRuns.listen();
        AppShelf.listen();
        Glasses.listen();
        PlayerSystems.listen();
        // A part's tooltip, whichever mod's item it is, on both sides: a server's own checks read it too.
        NeoForge.EVENT_BUS.addListener(PartTooltips::onTooltip);
        NeoForge.EVENT_BUS.addListener(WaferTooltip::onTooltip);
        NeoForge.EVENT_BUS.addListener(MaskTooltip::onTooltip);
        NeoForge.EVENT_BUS.addListener(ArcTubeTooltip::onTooltip);
        NeoForge.EVENT_BUS.addListener(ChipClasses::onTooltip);
    }

    /**
     * The mod's own languages, at the one moment the registry is open.
     *
     * <p>Sigma Sharp and Sigma are languages like any other as far as the machines are concerned: they go in the
     * same registry an addon would use, and can be taken out of it by one. The full language goes in first, so it
     * is the one a list of languages opens on. What they compile to is not their own: the machines run listings
     * themselves, so that extension is kept back from every language first.
     */
    private static void addLanguages(final ComputersRegisterEvent event) {
        event.languages().reserve(MachineListing.EXTENSION);
        event.languages().register(SigmaLanguage.SIGMA_SHARP);
        event.languages().register(SigmaLanguage.SIGMA);
        event.languages().register(BlazarLanguage.INSTANCE);
    }

    /* Opens the registries for every mod, once: the register event, on the main thread. */
    private static void openRegistries() {
        if (REGISTRIES_OPENED.compareAndSet(false, true)) {
            ModLoader.postEvent(new ComputersRegisterEvent());
        }
    }
}
