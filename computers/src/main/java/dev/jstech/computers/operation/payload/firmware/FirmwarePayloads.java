/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.firmware;

import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.BY_HAND;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.EMPTY_DRIVE;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.ERA_OR_NEWER;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.FOR_PROCESSORS;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.HTTP_BOOT;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.INSTALLER;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.JUMPSTART_ON;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.LIVE;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.LIVE_MINIMAL;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.MIRROR_ON;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.NEEDS_ERA;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.NETWORK;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.NETWORK_PXE;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.NOT_ALLOWED;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.NOT_ITS_PROCESSOR;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.NO_DISK;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.NO_JUMPSTART;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.NO_MEDIUM;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.NO_ROOM;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.NO_SYSTEM;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.RECOVERY_NOT_SERVED;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.RECOVERY_NO_DISK;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.RECOVERY_NO_MIRROR;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.SECURITY_REFUSES;
import static dev.jstech.computers.operation.payload.firmware.FirmwareTexts.UNKNOWN_SYSTEM;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.block.IBootMenuScreenOpener;
import dev.jstech.computers.block.IInstallDoneScreenOpener;
import dev.jstech.computers.block.IInstallProgressScreenOpener;
import dev.jstech.computers.block.IPostScreenOpener;
import dev.jstech.computers.block.ISystemBootScreenOpener;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.client.BootSequenceScreen;
import dev.jstech.computers.client.FirmwareScreen;
import dev.jstech.computers.client.InstallerScreen;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.OpenInstallDonePayload;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.IsaSpec;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.hardware.X86Level;
import dev.jstech.computers.operation.payload.OpenPostPayload;
import dev.jstech.computers.operation.payload.OpenBootMenuPayload;
import dev.jstech.computers.operation.payload.OpenSystemBootPayload;
import dev.jstech.computers.operation.payload.OsInstallProgressPayload;
import dev.jstech.computers.operation.payload.PostCompletePayload;
import dev.jstech.computers.operation.payload.RequestFirmwarePayload;
import dev.jstech.computers.operation.payload.RequestFirmwareStatePayload;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.InstallMode;
import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsGating;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.QuinceStart;
import dev.jstech.computers.os.SolderedParts;
import dev.jstech.computers.os.boot.BootRunner;
import dev.jstech.computers.os.boot.SystemIntegrity;
import dev.jstech.computers.os.defrag.DefragRunner;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.install.JumpStart;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.os.install.OsInstallRunner;
import dev.jstech.computers.os.install.SetupTiming;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.LiveMedium;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.os.nix.NixActivation;
import dev.jstech.computers.os.nix.NixGenerations;
import dev.jstech.computers.os.rescue.RescueStick;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The firmware's payloads: the state and actions of the setup, the power-on self-test, and installing a system from
 * a media reader.
 */
public final class FirmwarePayloads {

    /** What an install asks for when it does not care which drive the medium is in. */
    public static final long ANY_READER = -1L;

    private FirmwarePayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        /*
         * The firmware boot manager: state request/reply, boot/install/boot-order actions, restart into setup.
         * The setup, the installer and the self-test are the monitor's own sessions, so each answers to the screen
         * gate, in the phases whose screens send it.
         */
        ComputerAccess.accept(registrar, RequestFirmwareStatePayload.TYPE, RequestFirmwareStatePayload.STREAM_CODEC,
                ComputerAccess.screen(RequestFirmwareStatePayload::hostPos, MonitorSessionMenu.Phase.POST,
                        MonitorSessionMenu.Phase.FIRMWARE, MonitorSessionMenu.Phase.INSTALLER),
                FirmwarePayloads::handleRequestFirmwareState);
        registrar.playToClient(FirmwareStatePayload.TYPE, FirmwareStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> {
                    /*
                     * One answer, three readers: the setup page that lists the parts, the self-test that reads
                     * them out as it finds them, and the installer that checks them before it will begin.
                     */
                    FirmwareScreen.accept(payload);
                    BootSequenceScreen.accept(payload);
                    InstallerScreen.accept(payload);
                }));
        // A folder of a disk, which Open Firmware's prompt lists.
        registrar.playToClient(FirmwareListingPayload.TYPE, FirmwareListingPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> FirmwareScreen.acceptListing(payload)));
        ComputerAccess.accept(registrar, FirmwareActionPayload.TYPE, FirmwareActionPayload.STREAM_CODEC,
                ComputerAccess.screenAt(FirmwareActionPayload::hostPos, FirmwareActionPayload::monitorPos,
                        MonitorSessionMenu.Phase.POST, MonitorSessionMenu.Phase.BOOT_MENU,
                        MonitorSessionMenu.Phase.FIRMWARE, MonitorSessionMenu.Phase.INSTALL_PROGRESS),
                FirmwarePayloads::handleFirmwareAction);
        // Setup is asked for from a running system's settings as well as from the copy's last page.
        ComputerAccess.accept(registrar, RequestFirmwarePayload.TYPE, RequestFirmwarePayload.STREAM_CODEC,
                ComputerAccess.anyOf(
                        ComputerAccess.machineAt(RequestFirmwarePayload::hostPos, RequestFirmwarePayload::monitorPos),
                        ComputerAccess.screenAt(RequestFirmwarePayload::hostPos, RequestFirmwarePayload::monitorPos,
                                MonitorSessionMenu.Phase.INSTALL_PROGRESS)),
                FirmwarePayloads::handleRequestFirmware);
        registrar.playToClient(RecoveryAnswerPayload.TYPE, RecoveryAnswerPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> BootSequenceScreen.accept(payload)));
        /*
         * The power-on self-test: the server asks the monitor to play what is left of it. The machine ends it
         * itself and boots whoever is watching; the client only speaks up when DEL asks for the setup.
         */
        registrar.playToClient(OpenPostPayload.TYPE, OpenPostPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) ->
                        IPostScreenOpener.Holder.open(
                                payload.host(), payload.monitorPos(),
                                FirmwareKind.byId(payload.firmwareKind()),
                                payload.name(), payload.remainingTicks(), payload.halted(),
                                GameText.resolve(payload.complaint()), payload.quince(), payload.damaged())));
        // A finished installer still waiting for its reboot: the monitor comes back to that prompt.
        registrar.playToClient(OpenInstallDonePayload.TYPE, OpenInstallDonePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) ->
                        IInstallDoneScreenOpener.Holder.open(
                                payload.host(), payload.monitorPos(),
                                FirmwareKind.byId(payload.firmwareKind()),
                                payload.osName(), GameText.resolve(payload.targetLabel()), payload.targetSlot(),
                                GameText.resolve(payload.failure()))));
        // The boot manager: the monitor joins the machine where it stands, with what is left of its wait.
        registrar.playToClient(OpenBootMenuPayload.TYPE, OpenBootMenuPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) ->
                        IBootMenuScreenOpener.Holder.open(
                                payload.hostPos(), payload.monitorPos(), payload.menu(),
                                payload.remainingTicks())));
        // The system coming up: the monitor joins it where the machine has got to.
        registrar.playToClient(OpenSystemBootPayload.TYPE, OpenSystemBootPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) ->
                        ISystemBootScreenOpener.Holder.open(
                                payload.hostPos(), payload.monitorPos(), payload.sequence(),
                                payload.remainingTicks(), payload.totalTicks(), payload.endsDark(),
                                payload.splash(), payload.who(), payload.check())));
        // A copy already under way: the monitor shows where the machine has got to, not a fresh one.
        registrar.playToClient(OsInstallProgressPayload.TYPE, OsInstallProgressPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) ->
                        IInstallProgressScreenOpener.Holder.open(
                                payload.hostPos(), payload.monitorPos(),
                                FirmwareKind.byId(payload.firmwareKind()),
                                payload.osName(), GameText.resolve(payload.targetLabel()), payload.ticksLeft(),
                                payload.ticksTotal())));
        ComputerAccess.accept(registrar, PostCompletePayload.TYPE, PostCompletePayload.STREAM_CODEC,
                ComputerAccess.screenAt(PostCompletePayload::hostPos, PostCompletePayload::monitorPos,
                        MonitorSessionMenu.Phase.POST),
                FirmwarePayloads::handlePostComplete);
        // quinceOS's recovery, chosen at the start-up options of the very screen the machine starts on.
        ComputerAccess.accept(registrar, RecoveryPayload.TYPE, RecoveryPayload.STREAM_CODEC,
                ComputerAccess.screenAt(RecoveryPayload::hostPos, RecoveryPayload::monitorPos,
                        MonitorSessionMenu.Phase.POST),
                FirmwarePayloads::handleRecovery);
    }

    private static void handleRequestFirmwareState(final RequestFirmwareStatePayload payload, final ServerPlayer player,
                                                   final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost computer) {
            PacketDistributor.sendToPlayer(player, buildFirmwareState(level, computer, payload.hostPos()));
        }
    }

    /**
     * Everything the boot manager lists for {@code computer}: disks, linked media, boot order, hardware.
     *
     * <p>Public because it is the one answer to "what is in this machine", and three screens draw from it: the
     * self-test reading its parts out, the setup listing them, and the installer checking them. Anything that
     * wants to know what a machine would say about itself asks here rather than working it out again.
     */
    public static FirmwareStatePayload buildFirmwareState(final ServerLevel level,
                                                  final IOsHost computer, final IHostAddress pos) {
        final Era era = computer.displayEra() != null ? computer.displayEra() : HardwareEra.STANDARD;
        final List<FirmwareStatePayload.Entry> entries = new ArrayList<>();
        for (int i = 0; i < computer.diskSlots(); i++) {
            final ItemStack disk = computer.diskInSlot(i);
            final DiskSpec spec = HardwareRegistry.disk(disk);
            if (spec == null) {
                continue;
            }
            /*
             * A line for the system on each partition that carries one, so the one-time boot menu offers every system
             * of a disk (computers/docs/design/storage-devices.md), and one line for a disk that carries none.
             */
            boolean listed = false;
            for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
                final ResourceLocation osId = OsDisks.systemOn(volume.stack());
                final OsDef os = osId == null ? null : OsRegistry.getOs(osId);
                if (os == null) {
                    continue;
                }
                listed = true;
                // A system built for another processor is shown for what it is, and offered as nothing to start.
                final boolean runs = computer.runsSystem(os);
                final boolean starts = runs && computer.firmwareStarts(os);
                entries.add(new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_DISK, i, os.id().toString(),
                        Text.literal(os.displayName()), GameText.of(disk.getHoverName()),
                        DiskSpec.sizeLabel(spec.capacityMb()), starts ? Text.EMPTY : !runs
                                ? FOR_PROCESSORS.with(processorsOf(os)) : SECURITY_REFUSES.text(),
                        starts, -1, MediaVolume.MEDIUM,
                        volume.stack() == disk ? 0 : volume.partition().number()));
            }
            if (!listed) {
                entries.add(new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_DISK, i, "", NO_SYSTEM.text(),
                        GameText.of(disk.getHoverName()), DiskSpec.sizeLabel(spec.capacityMb()), Text.EMPTY, false,
                        -1));
            }
        }
        /*
         * The drives a machine can start a system from: its readers and the drives and ports on its own front, a
         * dock's docked disks being no installers. Each is named by its reader and the volume of it the medium is on.
         */
        for (final IMediaDrive reader : MachineMedia.of(computer, level).drives()) {
            if (reader.volume().docked()) {
                continue;
            }
            final long endpoint = reader.volume().readerPos();
            final int bay = reader.volume().bay();
            final Text drive = reader.type().driveName();
            final ItemStack media = reader.medium();
            if (media.isEmpty()) {
                entries.add(new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_MEDIA, endpoint, "",
                        EMPTY_DRIVE.text(), drive, "", Text.EMPTY, false, -1, bay));
                continue;
            }
            // The Rescue Stick starts its own system, which installs nothing, on a machine of its era or newer.
            if (RescueStick.holds(reader)) {
                final boolean starts = RescueStick.startsOn(computer);
                entries.add(new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_MEDIA, endpoint,
                        RescueStick.ID.toString(), LIVE.with(RescueStick.NAME), drive, "",
                        starts ? Text.EMPTY : ERA_OR_NEWER.with(RescueStick.MIN_ERA.text()), starts,
                        InstallMode.LIVE_MANUAL.id(), bay));
                continue;
            }
            final OsDef os = reader.installs(MediaKind.OS_INSTALL) ? OsRegistry.getOs(reader.payload()) : null;
            if (os == null) {
                entries.add(new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_MEDIA, endpoint, "",
                        GameText.of(media.getHoverName()), drive, "", Text.EMPTY, false, -1, bay));
                continue;
            }
            final boolean byHand = LiveMedium.byHand(media);
            final boolean eraOk = OsGating.canInstall(os.platform(), os.minEra(), era);
            final boolean processorOk = computer.runsSystem(os);
            final Text refused = !eraOk ? ERA_OR_NEWER.with(os.minEra().text())
                    : !processorOk ? FOR_PROCESSORS.with(processorsOf(os))
                    : !computer.firmwareStarts(os) ? SECURITY_REFUSES.text() : Text.EMPTY;
            entries.add(new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_MEDIA, endpoint,
                    os.id().toString(),
                    byHand ? LIVE_MINIMAL.with(os.displayName())
                            : (os.installMode() == InstallMode.GUIDED ? INSTALLER : LIVE).with(os.displayName()),
                    drive, "", refused, refused.isEmpty(),
                    (byHand ? InstallMode.LIVE_MANUAL : os.installMode()).id(), bay));
        }
        return new FirmwareStatePayload(pos, EraCodecs.placeOf(era), machineOf(level, computer, pos),
                computer.bootDiskSlot(),
                computer.defaultInstallSlot(), entries, raidInfoOf(level, computer), psuOf(computer),
                thermalOf(computer), networkEntry(level, computer, era), tuningOf(computer),
                FirmwareHouses.stateOf(computer));
    }

    /* What the processors are set to and what they were sold as; null for a machine that is not tuned. */
    @Nullable
    private static FirmwareStatePayload.Tuning tuningOf(final IOsHost computer) {
        if (!(computer instanceof AbstractSmallComputerBlockEntity small) || !small.tunes()) {
            return null;
        }
        int mhz = 0;
        int watts = 0;
        Era made = null;
        for (final ItemStack part : computer.hardwareStacks()) {
            final CpuSpec cpu = HardwareRegistry.cpu(part);
            if (cpu != null) {
                mhz = Math.max(mhz, cpu.freqMhz());
                watts += cpu.tdpWatts();
                made = made == null ? cpu.era() : made;
            }
        }
        final ItemStack cooler = small.cpuCooler();
        return mhz == 0 ? null : new FirmwareStatePayload.Tuning(small.overclock().clock(),
                small.overclock().millivolts(), small.unlocked(), mhz, watts, small.nitrogen(),
                small.overclockFailed(), small.cheapestProcessor(),
                cooler.isEmpty() ? Text.EMPTY : GameText.of(cooler.getHoverName()), small.cpuCoolingWatts(),
                small.keptOverclock(), EraCodecs.placeOf(made),
                Math.max(0, small.partsWatts() - small.overclock().watts(watts)));
    }

    /*
     * The network boot's entry, always there from the Legacy on (but on the Quince chip, whose recovery brings a system
     * from the network itself): it names the Mirror when one answers, and says so when it is chosen with none. No
     * Vintage board boots from the network but Sun's, whose firmware did from the first, and there it is a JumpStart
     * server that answers.
     */
    @Nullable
    private static FirmwareStatePayload.Entry networkEntry(final ServerLevel level, final IOsHost computer,
                                                            final Era era) {
        final FirmwareKind kind = FirmwareKind.forEra(era);
        final QuinceStart quince = computer.quinceStart();
        if (quince == QuinceStart.ROM || quince == QuinceStart.CHIP) {
            return null;
        }
        if (kind == FirmwareKind.CLI_BIOS) {
            return !JumpStart.bootsNet(computer) ? null
                    : new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_NETWORK, 0, "",
                            JumpStart.serverFor(level, computer).map(served -> JUMPSTART_ON.with(served.server()))
                                    .orElseGet(NO_JUMPSTART::text),
                            NETWORK.text(), "", Text.EMPTY, true, -1);
        }
        final String mirror = NetworkBoot.mirror(level, computer);
        return new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_NETWORK, 0, "",
                (kind == FirmwareKind.UEFI ? HTTP_BOOT : NETWORK_PXE).text(),
                mirror.isEmpty() ? NETWORK.text() : MIRROR_ON.with(mirror), "", Text.EMPTY, true, -1);
    }

    /* The processor's temperature and the case fans the firmware reads, and the last trip; null for none. */
    @Nullable
    private static FirmwareStatePayload.Thermal thermalOf(final IOsHost computer) {
        final ThermalState thermal = computer.thermal();
        return thermal.known() ? new FirmwareStatePayload.Thermal(thermal.celsius(), thermal.fans(),
                thermal.fanSeats(), thermal.lastTrip()) : null;
    }

    /* The power supply among the machine's parts, with the wear the self-test warns of; null for none. */
    @Nullable
    private static FirmwareStatePayload.Psu psuOf(final IOsHost computer) {
        for (final ItemStack part : computer.hardwareStacks()) {
            final FirmwareStatePayload.Psu psu = FirmwareStatePayload.psuOf(part);
            if (psu != null) {
                return psu;
            }
        }
        return null;
    }

    /**
     * What the firmware found when it powered the machine on, read off the parts rather than off the block.
     *
     * <p>A self-test reads out what is in the machine, so it has to be asked of the machine: the processor by its
     * own model with its cores and its instruction set, the memory counted over the modules, the board, the video
     * card, and the monitors that are really linked rather than a "connected" that was always true.
     */
    /*
     * The machine as its firmware reads it: a desk computer's own parts, or the parts of the server a rack's monitor
     * shows, which its firmware is the firmware of.
     */
    private static FirmwareStatePayload.Machine machineOf(final ServerLevel level, final IOsHost computer,
                                                          final IHostAddress pos) {
        final ComputerBuild build = computer.currentBuild();
        if (!(computer instanceof AbstractComputerBlockEntity) && build == null) {
            return FirmwareStatePayload.Machine.NONE;
        }
        final Era era = computer.displayEra();
        final CpuSpec cpu = build == null || build.cpus().isEmpty() ? null : build.cpus().getFirst();
        Text cpuName = Text.EMPTY;
        Text boardName = Text.EMPTY;
        Text gpuName = Text.EMPTY;
        Text ramName = Text.EMPTY;
        int gpuMb = 0;
        int gpus = 0;
        for (final ItemStack part : computer.hardwareStacks()) {
            if (part.isEmpty()) {
                continue;
            }
            // A part is named by its item, which each player reads in their own language.
            if (HardwareRegistry.cpu(part) != null && cpuName.isEmpty()) {
                cpuName = GameText.of(part.getHoverName());
            } else if (HardwareRegistry.board(part) != null) {
                boardName = GameText.of(part.getHoverName());
            } else if (HardwareRegistry.gpu(part) != null) {
                gpus++;
                if (gpuName.isEmpty()) {
                    gpuName = GameText.of(part.getHoverName());
                    gpuMb = HardwareRegistry.gpu(part).vramMb();
                }
            } else if (HardwareRegistry.ram(part) != null && ramName.isEmpty()) {
                ramName = GameText.of(part.getHoverName());
            }
        }
        // What is soldered in it is no item, and is named by the machine: a notebook's board, processor and graphics.
        final SolderedParts soldered = computer.solderedParts();
        cpuName = cpuName.isEmpty() ? soldered.processor() : cpuName;
        boardName = boardName.isEmpty() ? soldered.board() : boardName;
        gpuName = gpuName.isEmpty() ? soldered.graphics() : gpuName;
        // The monitors linked, each on a video output, against the outputs the machine's cards give it.
        final int monitors = computer.portsInUse(PortKind.VIDEO);
        final int ramSlots = computer instanceof AbstractComputerBlockEntity machine ? machine.boardRamSlots()
                : computer instanceof AbstractServerHostBlockEntity rack ? rack.boardRamSlots()
                : build == null ? 0 : build.motherboard().ramSlots();
        // What the player called it is theirs; what kind of machine it is, the game names.
        final Text name = computer.customName().isEmpty()
                ? GameText.of(Hosts.nameOf(level, pos)) : Text.literal(computer.customName());
        final X86Level x86 = cpu == null ? null : X86Level.of(cpu);
        /*
         * Several processors are told as several, and the cores counted are all of theirs, which the system will have;
         * several graphics cards the same way.
         */
        final Text processors = FirmwareStatePayload.Machine.several(build == null ? 0 : build.cpus().size(), cpuName);
        final Text graphics = FirmwareStatePayload.Machine.several(gpus, gpuName);
        final int cores = build == null ? 0 : build.cpus().stream().mapToInt(CpuSpec::cores).sum();
        return new FirmwareStatePayload.Machine(name, processors, cores,
                cpu == null ? 0 : cpu.freqMhz(),
                cpu == null ? "" : cpu.isa().name(), cpu == null ? 0 : cpu.isa().bits(),
                x86 == null ? "" : x86.shown(),
                boardName, (int) Math.min(Integer.MAX_VALUE, computer.ramTotalMb()),
                build == null ? 0 : build.rams().size(), ramSlots, ramName, graphics, monitors,
                computer.ports(PortKind.VIDEO), era == null ? Text.EMPTY : era.text(), gpuMb,
                cpu == null ? 0 : cpu.npuTops());
    }

    /**
     * What the firmware's storage page shows: the controller in this machine's bay, the array it
     * runs, and what each mode would give. Only a server has one, in a rack or a Floor Server, since a desk
     * computer's firmware simply has no storage page.
     */
    private static FirmwareStatePayload.RaidInfo raidInfoOf(
            final ServerLevel level, final IOsHost computer) {
        if (!(computer instanceof IServerHost holder)) {
            return FirmwareStatePayload.RaidInfo.ABSENT;
        }
        final int slot = holder.soleComputerSlot();
        if (slot < 0 || !holder.hasRaidController(slot)) {
            return FirmwareStatePayload.RaidInfo.ABSENT;
        }
        final List<Long> sizes = new ArrayList<>();
        for (final ItemStack drive : holder.claimedDriveStacks(slot)) {
            final DiskSpec disk = HardwareRegistry.disk(drive);
            if (disk != null) {
                sizes.add(disk.capacityItems());
            }
        }
        final List<Long> capacities = new ArrayList<>(RaidMode.values().length);
        for (final var mode : RaidMode.values()) {
            // NONE presents the drives as they are; the others present the array they would form.
            capacities.add(mode == RaidMode.NONE
                    ? sizes.stream().mapToLong(Long::longValue).sum()
                    : mode.usableCapacity(sizes));
        }
        return new FirmwareStatePayload.RaidInfo(true, holder.raidModeOf(slot).id(),
                holder.raidMemberCount(slot), sizes.size(), capacities);
    }

    /* The clock and the voltage an action about the processors carries. */
    private static Overclock settingsOf(final FirmwareActionPayload payload) {
        return new Overclock((int) Math.clamp(payload.ref(), Overclock.LEAST_CLOCK, Overclock.MOST_UNLOCKED),
                payload.target());
    }

    private static void handleFirmwareAction(final FirmwareActionPayload payload, final ServerPlayer player,
                                             final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost computer)) {
            return;
        }
        // Whatever the player picked, a machine waiting at its start-up choices has had its answer.
        computer.leaveStartupChoices();
        if (FirmwareHouses.handle(payload, player, level, computer)) {
            return;
        }
        switch (payload.action()) {
            case FirmwareActionPayload.ACTION_BOOT_DISK -> {
                computer.setBootDiskSlot((int) payload.ref());
                computer.setPendingInstallSlot(IOsHost.NO_PENDING_INSTALL); // the reboot the installer asked for
                if (computer.hasOs()) {
                    /*
                     * Booting a disk from the firmware is a restart, so it replays POST like any
                     * other. Handing straight over to the system skipped the self-test the machine
                     * has to run, and left the session fixed on whatever it was before.
                     */
                    startOver(computer);
                    MonitorBlock.openPost(
                            player, level, payload.monitorPos(), payload.hostPos());
                    return;
                }
            }
            case FirmwareActionPayload.ACTION_HOLD_BOOT_MENU -> {
                if (computer instanceof AbstractComputerBlockEntity machine) {
                    machine.holdBootMenu();
                }
                return;
            }
            case FirmwareActionPayload.ACTION_HOLD_POST -> {
                if (computer instanceof AbstractComputerBlockEntity machine) {
                    machine.holdPost();
                }
                return;
            }
            case FirmwareActionPayload.ACTION_OVERCLOCK -> {
                if (computer instanceof AbstractSmallComputerBlockEntity small && small.tunes()) {
                    small.overclock(settingsOf(payload));
                    // Leaving the setup with changes starts the machine over, as a real one does.
                    computer.setNeedsPost(true);
                    MonitorBlock.openPost(player, level, payload.monitorPos(), payload.hostPos());
                    return;
                }
            }
            case FirmwareActionPayload.ACTION_KEEP_PROFILE -> {
                if (computer instanceof AbstractSmallComputerBlockEntity small) {
                    small.keepOverclock(settingsOf(payload));
                }
            }
            case FirmwareActionPayload.ACTION_RELEASE_POST -> {
                if (computer instanceof AbstractComputerBlockEntity machine) {
                    machine.releasePost();
                }
                return;
            }
            case FirmwareActionPayload.ACTION_OPEN_SETUP -> {
                // Leaving the menu for the setup: the machine is no longer on its way anywhere until it is told.
                if (computer instanceof AbstractComputerBlockEntity machine) {
                    machine.holdBootMenu();
                }
                MonitorBlock.openFirmware(
                        player, level, payload.monitorPos(), payload.hostPos());
                return;
            }
            case FirmwareActionPayload.ACTION_RESTART_FROM_MENU -> {
                // Only a machine standing at its boot manager has one to restart from; anything else is ignored.
                if (computer.atBootMenu()) {
                    computer.restartFromBootMenu();
                    MonitorBlock.openPost(player, level, payload.monitorPos(), payload.hostPos());
                }
                return;
            }
            case FirmwareActionPayload.ACTION_BOOT_ONCE -> {
                /*
                 * The one-time menu: boot that disk now and leave the saved order where it is. The machine has
                 * already tested itself, so this hands straight over rather than starting again.
                 */
                computer.setPendingInstallSlot(IOsHost.NO_PENDING_INSTALL);
                if (computer instanceof AbstractComputerBlockEntity machine) {
                    /*
                     * The choice arrives as the disk and the system it names, so nothing here has to rebuild a
                     * list and hope it comes out in the order the player was looking at. Two menus send this
                     * and they list different things; a position meant a different thing in each of them.
                     */
                    // Picking one of the systems that share a disk, rather than one disk over another.
                    if (systemsOnDisk(machine.diskInSlot((int) payload.ref())) >= 2) {
                        JscEvents.award(player, JscEvents.DUAL_BOOT);
                    }
                    // The target is the partition the system is on, which the disk opens for this boot.
                    machine.setBootOnce((int) payload.ref(), Math.max(0, payload.target()),
                            ResourceLocation.tryParse(NixGenerations.systemOf(payload.osId())));
                    // A NixOS generation chosen at systemd-boot puts the machine back to that generation's packages.
                    final int generation = NixGenerations.generationOf(payload.osId());
                    if (generation > 0 && NixActivation.start(machine, level, generation)) {
                        machine.setChanged();
                    }
                    // The self-test held for this choice from its one-time menu goes on now that it is made.
                    machine.releasePost();
                    /*
                     * Chosen at the boot manager, the system still has to come up: the machine leaves the menu and
                     * starts loading, and puts the player in front of that. Chosen anywhere else there is nothing
                     * left to load, so it hands straight over.
                     */
                    if (machine.atBootMenu()) {
                        machine.leaveBootMenu();
                        return;
                    }
                }
                MonitorBlock.openBootTarget(
                        player, level, payload.monitorPos(), payload.hostPos());
                return;
            }
            case FirmwareActionPayload.ACTION_SET_BOOT -> computer.setBootDiskSlot((int) payload.ref());
            case FirmwareActionPayload.ACTION_KEEP_GENERATION -> {
                final int kept = NixGenerations.generationOf(payload.osId());
                final ItemStack disk = computer.diskInSlot((int) payload.ref());
                if (NixGenerations.find(NixGenerations.on(disk), kept) != null) {
                    NixGenerations.startBy(disk, kept);
                    computer.setChanged();
                }
                return;
            }
            case FirmwareActionPayload.ACTION_RAID_MODE -> {
                final var mode = RaidMode.find((int) payload.ref());
                if (computer instanceof IServerHost holder && mode != null) {
                    holder.setRaidMode(holder.soleComputerSlot(), mode);
                }
            }
            case FirmwareActionPayload.ACTION_FORMAT -> {
                final boolean heldSystem = !OsDisks.systemsOn(computer.diskInSlot((int) payload.ref())).ids()
                        .isEmpty();
                if (computer.formatDisk((int) payload.ref()) && heldSystem) {
                    JscEvents.award(player, JscEvents.SYSTEM_ERASED);
                }
            }
            case FirmwareActionPayload.ACTION_INSTALL -> {
                /*
                 * The setup does not run an installation; it restarts the machine into one. A computer put
                 * a system on a disk by booting the medium that carries it, so the firmware's part is to say
                 * what this machine starts from next and then start it: the self-test runs again, and what
                 * comes up after it is the installer rather than the setup the player pressed the button on.
                 *
                 * The order matters. Asking for the self-test first clears whatever the machine was holding,
                 * which is what a restart does; the installation is set up after that, so it survives into
                 * the machine the self-test hands over to.
                 */
                startOver(computer);
                final Text failure = beginInstall(level, computer, payload.ref(), payload.bay(), payload.target());
                if (failure != null) {
                    // Refused before a minute of copying: say so instead of restarting into nothing.
                    final Era era = computer.displayEra();
                    final int kind = FirmwareKind
                            .forEra(era != null ? era : HardwareEra.STANDARD).id();
                    final int slot = payload.target();
                    computer.setNeedsPost(false);
                    PacketDistributor.sendToPlayer(player, new OpenInstallDonePayload(payload.hostPos(),
                            payload.monitorPos(), kind, "", OsInstallRunner.targetLabel(slot), slot, failure));
                    MonitorBlock.openSession(player, level, payload.monitorPos(), payload.hostPos(), computer,
                            MonitorSessionMenu.Phase.INSTALL_PROGRESS);
                    return;
                }
                MonitorBlock.openSession(player, level, payload.monitorPos(), payload.hostPos());
            }
            case FirmwareActionPayload.ACTION_BOOT_MEDIA -> {
                // A choice from the self-test's one-time menu lets the test it held go on.
                if (computer instanceof AbstractComputerBlockEntity machine) {
                    machine.releasePost();
                }
                // The reader comes from the player's screen, so it is only one of the machine's own drives.
                final IMediaDrive reader = MachineMedia.of(computer, level)
                        .find(new MediaVolume(payload.ref(), payload.bay()));
                /*
                 * Whatever the machine is doing now, which on a machine that keeps its installations is the
                 * installer it just began rather than the boot target it had before.
                 */
                if (reader != null && startFrom(level, computer, reader, payload.target(), true)) {
                    MonitorBlock.openSession(player, level, payload.monitorPos(), payload.hostPos());
                    return;
                }
            }
            default -> {
            }
        }
        PacketDistributor.sendToPlayer(player, buildFirmwareState(level, computer, payload.hostPos()));
    }

    /**
     * Starts the machine from the first medium in its drives that it can start from, as a firmware that found no
     * system on its disks goes on to the next device of its order. Asked as a self-test ends, so nothing restarts:
     * the test that just ran is the one the medium starts after.
     *
     * @return whether a medium was started
     */
    public static boolean startFromFirstMedium(final ServerLevel level, final IOsHost computer) {
        for (final IMediaDrive reader : MachineMedia.of(computer, level).drives()) {
            if (!reader.volume().docked() && startFrom(level, computer, reader, -1, false)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Starts the machine from the medium in {@code volume}, one of its own drives, as if chosen in its setup: the
     * machine restarts into it, coming on for it when it was off.
     *
     * @return whether it did: not for a medium that is no longer there, or one it cannot start from
     */
    public static boolean restartFrom(final ServerLevel level, final IOsHost computer, final MediaVolume volume) {
        final IMediaDrive reader = MachineMedia.of(computer, level).find(volume);
        if (reader == null) {
            return false;
        }
        if (!computer.isRunning()) {
            computer.setPowered(true);
        }
        if (computer instanceof AbstractComputerBlockEntity machine) {
            machine.releasePost();
        }
        return computer.isRunning() && startFrom(level, computer, reader, -1, true);
    }

    /*
     * Restarts the machine into what it was just told to start: a firmware set to stop at its own prompt does not stop
     * this time.
     */
    private static void startOver(final IOsHost computer) {
        computer.setNeedsPost(true);
        computer.bootPastFirmware();
    }

    /*
     * Starts the machine from the medium in {@code reader}: the Rescue Stick's own system, a live desktop, a medium's
     * shell for a system installed by hand, or a guided installer onto the disk in {@code targetSlot}. Chosen in the
     * setup the machine restarts into it, through its self-test; found by a self-test that is ending it does not.
     */
    private static boolean startFrom(final ServerLevel level, final IOsHost computer, final IMediaDrive reader,
                                     final int targetSlot, final boolean restart) {
        /*
         * The Rescue Stick: the machine starts from it as from a live medium, and comes up at the stick's own menu
         * rather than its system.
         */
        if (RescueStick.holds(reader) && RescueStick.startsOn(computer) && computer.console() != null) {
            if (restart) {
                startOver(computer);
            }
            computer.console().startRescue();
            computer.setChanged();
            return true;
        }
        if (!reader.installs(MediaKind.OS_INSTALL)) {
            return false;
        }
        final OsDef os = OsRegistry.getOs(reader.payload());
        /*
         * Which distribution's medium this is, asked of the medium rather than worked out from the one name that is
         * not the other. A system that is installed by hand and is neither of these two has no by-hand sequence
         * written for it, so it is installed the guided way rather than dropped into a shell that would answer none
         * of its commands.
         */
        final LiveInstallState.Distro distro = LiveMedium.distroOf(os == null ? null : os.id());
        final Era hostEra = computer.installedEra() != null ? computer.installedEra() : HardwareEra.STANDARD;
        final boolean runs = os != null && OsGating.canInstall(os.platform(), os.minEra(), hostEra)
                && computer.runsSystem(os) && computer.firmwareStarts(os);
        /*
         * A medium that starts a live desktop (Linux Mint's) starts the machine into that desktop, off a disk in its
         * memory; its installer is a window there. A host that keeps no live session installs it the guided way
         * instead.
         */
        final boolean byHand = LiveMedium.byHand(reader.medium());
        if (runs && !byHand && os.installerStyle().bootsLive() && computer.startLiveSession(os.id())) {
            if (restart) {
                startOver(computer);
            } else {
                // The self-test that asked has settled its session already: the live system is settled now.
                computer.settleLiveSession();
                computer.setBootedDesktopId(BootRunner.desktopAtBoot(computer));
            }
            computer.setChanged();
            return true;
        }
        if (runs && distro != null && (byHand || os.installMode() != InstallMode.GUIDED)
                && computer.console() != null) {
            /*
             * A live medium: the machine starts from it, and the medium's shell is what comes up after the
             * self-test, exactly as starting from an installer does.
             */
            if (restart) {
                startOver(computer);
            }
            computer.console().startLiveInstall(distro);
            computer.setChanged();
            return true;
        }
        // A host that writes a system the moment it is asked is never asked by a self-test, only by its player.
        if (!restart && !computer.keepsInstalls()) {
            return false;
        }
        final int target = targetSlot >= 0 ? targetSlot : computer.defaultInstallSlot();
        final MediaVolume volume = reader.volume();
        if (beginInstall(level, computer, volume.readerPos(), volume.bay(), target) != null) {
            return false;
        }
        /*
         * A machine that keeps its installations is only copying now, and the installer lets the player pick
         * another disk or quit, so the boot disk is set when the install finishes. Only a host that wrote the
         * system on the spot boots from the target.
         */
        if (!computer.keepsInstalls()) {
            computer.setBootDiskSlot(target);
        }
        return true;
    }

    /**
     * Installs the OS from the medium in the reader at {@code readerPos} (or from any linked installer medium
     * when {@code -1}) onto disk slot {@code targetSlot} ({@code -1} = the default target). Unlike the legacy
     * no-OS path this allows a second system beside an installed one (dual boot). Returns whether the install
     * started: on a machine that keeps its installations the copy is only queued, and finishes later.
     */
    public static boolean installOsFromReader(final ServerLevel level, final IOsHost computer,
                                              final long readerPos, final int targetSlot) {
        return beginInstall(level, computer, readerPos, targetSlot) == null;
    }


    /**
     * Starts putting the system in a linked drive onto a disk, telling why it did not start: {@code null} once
     * the machine is copying, otherwise a sentence for the player.
     *
     * <p>Everything a machine can refuse for is asked here, before a minute of copying: a system newer than the
     * machine's era, a live medium that installs by hand, no room on the disk. What happens after that belongs
     * to the machine, and {@link OsInstallRunner} carries it.
     */
    @Nullable
    public static Text beginInstall(final ServerLevel level, final IOsHost computer,
                                    final long readerPos, final int targetSlot) {
        return beginInstall(level, computer, readerPos, MediaVolume.MEDIUM, targetSlot);
    }

    /**
     * The same, from the medium on the volume {@code readerPos} and {@code bay} name: a reader's own medium, or a
     * drive or a port on the computer's own front, which all stand at the computer and are told apart by the bay.
     */
    @Nullable
    public static Text beginInstall(final ServerLevel level, final IOsHost computer,
                                    final long readerPos, final int bay, final int targetSlot) {
        final Era hostEra = computer.installedEra() != null ? computer.installedEra() : HardwareEra.STANDARD;
        Text failure = null;
        for (final IMediaDrive reader : MachineMedia.of(computer, level).drives()) {
            final MediaVolume volume = reader.volume();
            /*
             * -1 is the word for "any drive with an installer in it"; anything else names one drive by its packed
             * position. Asking whether that position is positive is not the same question: a drive west or north
             * of the world's origin packs into a negative long, so on those bases naming a drive was read as
             * naming none of them, and the machine installed from whichever it found first.
             */
            final boolean named = readerPos == ANY_READER
                    || volume.readerPos() == readerPos && volume.bay() == bay;
            if (!named || !reader.installs(MediaKind.OS_INSTALL)) {
                continue;
            }
            final OsDef def = OsRegistry.getOs(reader.payload());
            if (def == null) {
                failure = UNKNOWN_SYSTEM.text();
                continue;
            }
            final Text refused = refusal(computer, def, hostEra);
            if (refused != null) {
                failure = refused;
                continue;
            }
            /*
             * How fast this machine copies, from the parts it is made of rather than from its generation: the
             * medium it reads and the processor that unpacks it here, and the disk it writes to added by the
             * installer once the player has chosen one. A machine of an age used to take exactly as long as
             * every other machine of that age, so nothing a player put in it ever showed.
             */
            final double baseRate = SetupTiming.installRate(reader.format(), 1,
                    computer.cpuCores(), computer.maxCpuMhz());
            return copy(level, computer, def, baseRate, volume.readerPos(), volume.bay(), targetSlot);
        }
        return failure != null ? failure : NO_MEDIUM.text();
    }

    /**
     * Why this machine cannot be given {@code def} by its installer, or null when it can: a system newer than the
     * machine, one built for another processor, or one that is put on the disk by hand.
     */
    @Nullable
    public static Text refusal(final IOsHost computer, final OsDef def, final Era hostEra) {
        if (!OsGating.canInstall(def.platform(), def.minEra(), hostEra)) {
            return NEEDS_ERA.with(def.displayName(), def.minEra().text(), hostEra.text());
        }
        final ComputerBuild build = computer.currentBuild();
        if (!computer.runsSystem(def) && build != null) {
            return NOT_ITS_PROCESSOR.with(def.displayName(), processorsOf(def), build.isa().name());
        }
        if (!computer.firmwareStarts(def)) {
            return NOT_ALLOWED.with(def.displayName());
        }
        /*
         * A live/source medium (Arch, Gentoo) never one-click installs: it must be BOOTED and the
         * system put on the disk by hand through its shell. Only guided installers land here.
         */
        if (def.installMode() != InstallMode.GUIDED) {
            return BY_HAND.with(def.displayName());
        }
        return null;
    }

    /**
     * Starts copying {@code def}, read at {@code baseRate} megabytes a second from the volume {@code readerPos} and
     * {@code bay} name, or from no drive at all with {@link OsInstallJob#NO_READER} when the network brings it. Answers
     * why it did not start, or null once the machine is copying.
     */
    @Nullable
    public static Text copy(final ServerLevel level, final IOsHost computer, final OsDef def, final double baseRate,
                            final long readerPos, final int bay, final int targetSlot) {
        final Text noRoom = computer.defaultInstallSlot() < 0
                ? NO_DISK.with(def.displayName())
                : NO_ROOM.with(def.displayName(), def.footprintMb());
        /*
         * A machine that holds a copy of its own takes as long over it as the system is big and the medium
         * is slow, and goes on with it whether or not anybody is watching. A host with nowhere to keep the
         * work writes the system there and then, the way every machine used to.
         */
        if (!computer.keepsInstalls()) {
            if (computer.installOs(def.id(), targetSlot)) {
                computer.setPendingInstallSlot(targetSlot);
                return null;
            }
            return noRoom;
        }
        /*
         * Room is no longer asked once and for all here: the installer offers the disks and the player
         * chooses one, and a disk that is full can be erased on the way. What still stops it before it
         * starts is a machine with no disk at all, which has nothing to offer.
         */
        final InstallerFlow flow = Installers.beginning(computer, level, def, baseRate,
                readerPos != OsInstallJob.NO_READER);
        if (flow.disks().isEmpty()) {
            return noRoom;
        }
        flow.select(targetSlot);
        flow.readFrom(new MediaVolume(readerPos, bay));
        computer.setInstaller(flow);
        computer.setInstalling(new OsInstallJob(def.id().toString(),
                flow.targetSlot(), readerPos, bay, flow.ticksTotal(), flow.ticksTotal()));
        return null;
    }

    private static void handleRequestFirmware(final RequestFirmwarePayload payload, final ServerPlayer player,
                                              final ServerLevel level) {
        if (Hosts.at(level, payload.hostPos()) instanceof IOsHost) {
            // Leave whatever screen the request came from (the desktop or the terminal) and enter setup.
            player.closeContainer();
            MonitorBlock.openFirmware(
                    player, level, payload.monitorPos(), payload.hostPos());
        }
    }

    /**
     * quinceOS's recovery: Reinstall puts a fresh copy of the system on the disk it runs from, brought over the
     * network rather than read from a medium, through the system's own installer; First Aid checks and repairs that
     * disk as Disk Utility does.
     */
    private static void handleRecovery(final RecoveryPayload payload, final ServerPlayer player,
                                       final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost machine) || !machine.isRunning()) {
            return;
        }
        final OsDef system = machine.installedOs();
        // Both work on the disk the system runs from, never on the first disk a new install would take.
        final int slot = machine.systemDiskSlot();
        if (system == null || system.platform() != Platform.QUINCE || slot < 0) {
            final Text answer = payload.action() == RecoveryPayload.FIRST_AID ? RECOVERY_NO_DISK.text()
                    : quinceFromTheNetwork(level, machine);
            if (answer != null) {
                PacketDistributor.sendToPlayer(player, new RecoveryAnswerPayload(payload.hostPos(), answer));
                return;
            }
            JscEvents.award(player, JscEvents.NETWORK_BOOT);
            // Whatever the machine restarts into is what the monitor shows next.
            MonitorBlock.openSession(player, level, payload.monitorPos(), payload.hostPos());
            return;
        }
        if (payload.action() == RecoveryPayload.FIRST_AID) {
            DefragRunner.begin(machine, level, slot);
            return;
        }
        if (!machine.keepsInstalls()) {
            return;
        }
        final double rate = SetupTiming.installRate(MediaFormat.USB, 1, machine.cpuCores(), machine.maxCpuMhz());
        final InstallerFlow flow = Installers.beginning(machine, level, system, rate);
        if (flow.disks().isEmpty()) {
            return;
        }
        flow.select(slot);
        flow.readFrom(new MediaVolume(OsInstallJob.NO_READER, 0));
        machine.leaveStartupChoices();
        machine.setInstaller(flow);
        machine.setInstalling(new OsInstallJob(system.id().toString(), flow.targetSlot(), OsInstallJob.NO_READER, 0,
                flow.ticksTotal(), flow.ticksTotal()));
        OsInstallRunner.show(level, machine, payload.hostPos(), flow);
    }

    /*
     * A Quince with no system of Quince's on it, whose recovery installs the newest one the network's Mirror serves
     * it, as the real one brings it over the Internet. Answers why it could not, or null once it is on its way.
     */
    @Nullable
    private static Text quinceFromTheNetwork(final ServerLevel level, final IOsHost machine) {
        final NetworkBoot.Listing listing = NetworkBoot.listing(level, machine);
        if (listing == null) {
            return RECOVERY_NO_MIRROR.text();
        }
        OsDef newest = null;
        for (final OsDef each : OsRegistry.oses()) {
            if (each.platform() == Platform.QUINCE && listing.serves(each.id().toString())
                    && (newest == null || each.familyRank() > newest.familyRank())) {
                newest = each;
            }
        }
        return newest == null ? RECOVERY_NOT_SERVED.text() : NetworkBoot.boot(level, machine, newest.id().toString());
    }

    private static void handlePostComplete(final PostCompletePayload payload, final ServerPlayer player,
                                           final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost computer)) {
            return;
        }
        if (!computer.isRunning()) {
            return; // powered off mid-POST: the screen just stays dark
        }
        computer.leaveStartupChoices();
        /*
         * A system that is on the disk and cannot start is never gone on to: no key makes a kernel that is not
         * there run. The machine stays at its failure, or reaches it when its test ends, and the one place a key
         * leads is the setup, where another disk or a medium can be chosen.
         */
        if (computer.hasOs() && !SystemIntegrity.check(computer).whole() && !computer.hasBootableMedium()) {
            MonitorBlock.openFirmware(player, level, payload.monitorPos(), payload.hostPos());
            return;
        }
        // The Russet 128K has no setup a key could lead to: it goes on asking for a disk until it is given one.
        if (computer.firmwareHouse() == FirmwareHouse.QUINCE_ROM && (payload.enterSetup() || computer.haltedAtPost())) {
            return;
        }
        final boolean stood = computer.haltedAtPost();
        computer.setNeedsPost(false);
        /*
         * A key at a failed self-test is what ends the standing about. Until it is pressed the machine is
         * still at its failure and every monitor opened on it shows that; after it, the machine goes on to
         * whatever it can still be asked for, which with nothing on any disk is its setup.
         */
        computer.resumeFromHalt();
        /*
         * POST is the moment the machine decides what it is running. Fixing it here is what makes a
         * freshly installed (or removed) desktop package wait for a restart instead of appearing the
         * next time the monitor is opened.
         */
        computer.setBootedDesktopId(BootRunner.desktopAtBoot(computer));
        if (payload.enterSetup() || stood && computer.firmwareHouse().hasSetup()) {
            MonitorBlock.openFirmware(
                    player, level, payload.monitorPos(), payload.hostPos());
        } else {
            MonitorBlock.openBootTarget(
                    player, level, payload.monitorPos(), payload.hostPos());
        }
    }

    /** The processors a system is built for, as a person reads them: "PowerPC / x86-64". */
    private static String processorsOf(final OsDef os) {
        final List<String> names = new ArrayList<>();
        for (final String id : os.builtFor()) {
            names.add(Isas.byId(id).map(IsaSpec::name).orElse(id));
        }
        return String.join(" / ", names);
    }

    /* How many systems a disk carries, on every partition of it. */
    private static int systemsOnDisk(final ItemStack disk) {
        int count = 0;
        for (final DiskPartitions.Volume volume : DiskPartitions.volumes(disk)) {
            count += OsDisks.systemsOn(volume.stack()).ids().size();
        }
        return count;
    }
}
