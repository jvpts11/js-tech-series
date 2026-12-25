/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.devices;

import dev.jstech.computers.block.DataLinkNames;
import dev.jstech.computers.blockentity.INamedDevice;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CoolerSpec;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.MachinePorts;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.NetworkCardSpec;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.PsuTexts;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.hardware.SoundCardSpec;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.hardware.WorkshopCardSpec;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.media.IMediaDrive;
import dev.jstech.computers.os.media.MachineMedia;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.peripheral.IPeripheralHub;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.util.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Reads a machine's {@link DeviceMap} off it as it stands: its parts by name from the items seated in it, and its
 * ports with what its peripheral cables link to each. A port takes its linked devices in the order they were linked,
 * which is the order that decides who keeps a port when there are fewer ports than devices.
 */
public final class DeviceMaps {

    /* How much of the processor's rise over the surroundings a graphics card runs at: it runs a little cooler. */
    private static final double GPU_SHARE = 0.875;

    private DeviceMaps() {
    }

    /** The map of {@code computer}, read in {@code level}; an empty one for a machine not built from parts. */
    public static DeviceMap of(final ServerLevel level, final IOsHost computer) {
        final ComputerBuild build = computer.currentBuild();
        final Era era = build == null ? HardwareEra.STANDARD : build.motherboard().era();
        Text board = Text.EMPTY;
        final List<Text> processors = new ArrayList<>();
        final List<Text> memory = new ArrayList<>();
        final List<Text> disks = new ArrayList<>();
        final List<GpuCard> gpus = new ArrayList<>();
        final List<Text> soundCards = new ArrayList<>();
        final List<Text> network = new ArrayList<>();
        final List<Text> cards = new ArrayList<>();
        final List<String> cardIcons = new ArrayList<>();
        final List<DeviceMap.PowerSupply> power = new ArrayList<>();
        final List<DeviceMap.Noted> cooling = new ArrayList<>();
        network.add(DeviceMap.boardNetwork(DataLinkNames.access(era).text()));
        for (final ItemStack part : computer.hardwareStacks()) {
            final Text name = GameText.of(part.getHoverName());
            final HardwareRegistry.Part seated = HardwareRegistry.part(part.getItem());
            switch (seated == null ? null : seated.spec()) {
                case MotherboardSpec ignored -> board = name;
                case CpuSpec ignored -> processors.add(name);
                case RamSpec ignored -> memory.add(name);
                case DiskSpec ignored -> disks.add(name);
                case GpuSpec gpu -> gpus.add(new GpuCard(name, MachinePorts.videoOutputs(gpu.era())));
                case SoundCardSpec ignored -> soundCards.add(name);
                case NetworkCardSpec ignored -> network.add(name);
                // A personal-use card wears its own picture, under the id of its item.
                case WorkshopCardSpec card -> addCard(cards, cardIcons, name, card.card().id());
                // Any other card, an add-on's among them, is listed as a card.
                case IExpansionCardSpec ignored -> addCard(cards, cardIcons, name, DeviceMap.CARD_ICON);
                // A supply is told by its wear, marked once it needs attention.
                case PsuSpec psu -> {
                    final PsuCondition condition = PsuConditions.of(part);
                    power.add(new DeviceMap.PowerSupply(name, PsuTexts.note(psu, condition),
                            condition.failed(psu) || condition.degraded(psu)));
                }
                // A cooler is told by its name; the case fans together, by how many turn.
                case CoolerSpec ignored -> cooling.add(new DeviceMap.Noted(name, Text.EMPTY));
                case null, default -> {
                }
            }
        }
        final List<DeviceMap.Noted> batteries = batteries(computer);
        final DeviceMap.Cooling cooled = cooling(computer.thermal(), cooling);
        if (build == null) {
            return new DeviceMap(Installers.hostName(computer), board, processors, memory, disks, List.of(),
                    List.of(), family(era), List.of(), network, cards, cardIcons, power, batteries, cooled);
        }
        final Linked linked = new Linked(level, computer);
        return new DeviceMap(Installers.hostName(computer), board, processors, memory, disks,
                video(build, gpus, linked), audio(build, soundCards, linked), family(era), devicePorts(era, linked),
                network, cards, cardIcons, power, batteries, cooled);
    }

    /* The battery of the UPS that carries the machine, told by where its power comes from and how full it is. */
    private static List<DeviceMap.Noted> batteries(final IOsHost computer) {
        final UpsReading ups = computer.upsReading();
        if (!ups.present()) {
            return List.of();
        }
        final Text note = switch (ups.mode()) {
            case ON_BATTERY -> ups.minutesLeft() > 0L ? DeviceMap.UPS_ON_BATTERY_LASTS.with(ups.percent(),
                    ups.minutesLeft()) : DeviceMap.UPS_ON_BATTERY.with(ups.percent());
            case BYPASS -> DeviceMap.UPS_BYPASS.with(ups.percent());
            case ON_LINE, NONE -> DeviceMap.UPS_ON_LINE.with(ups.percent());
        };
        final Text name = computer.upsName().isEmpty() ? DeviceMap.UPS.text() : DeviceMap.UPS_NAMED.with(
                computer.upsName());
        return List.of(new DeviceMap.Noted(name, note));
    }

    /*
     * The coolers, then the case fans by how many turn of the seats there are, and how hot the processors run and the
     * graphics cards, which run a little cooler than the processor over the same surroundings.
     */
    private static DeviceMap.Cooling cooling(final ThermalState thermal, final List<DeviceMap.Noted> coolers) {
        if (!thermal.known()) {
            return DeviceMap.Cooling.NONE;
        }
        final List<DeviceMap.Noted> parts = new ArrayList<>(coolers);
        if (thermal.fanSeats() > 0) {
            parts.add(new DeviceMap.Noted(DeviceMap.CASE_FANS.text(),
                    DeviceMap.OF.with(thermal.fans(), thermal.fanSeats())));
        }
        final int video = (int) Math.round(thermal.ambient() + GPU_SHARE * (thermal.celsius() - thermal.ambient()));
        return new DeviceMap.Cooling(parts, DeviceMap.DEGREES.with(thermal.celsius()), DeviceMap.DEGREES.with(video));
    }

    /** A graphics card as the device list needs it: its name and how many video outputs its generation carries. */
    private record GpuCard(Text name, int outputs) {
    }

    /** The kind of device port a board of {@code era} has. */
    public static DeviceMap.PortFamily family(final Era era) {
        if (era == HardwareEra.VINTAGE) {
            return DeviceMap.PortFamily.SERIAL_PARALLEL;
        }
        return era.isAtMost(HardwareEra.TRANSITION) ? DeviceMap.PortFamily.USB : DeviceMap.PortFamily.USB3;
    }

    /*
     * The graphics cards in their slots' order, after the board's own outputs: a server board's console output, and
     * the output of the graphics its processor carries on the die. The monitors in turn.
     */
    private static void addCard(final List<Text> cards, final List<String> icons, final Text name, final String icon) {
        cards.add(name);
        icons.add(icon);
    }

    private static List<DeviceMap.VideoCard> video(final ComputerBuild build, final List<GpuCard> gpus,
                                                   final Linked linked) {
        final List<DeviceMap.VideoCard> out = new ArrayList<>();
        final Deque<Long> monitors = linked.ofKind(PortKind.VIDEO);
        if (build.motherboard().hasOwnVideo()) {
            out.add(new DeviceMap.VideoCard(DeviceMap.boardConsole(), outputs(1, monitors, linked)));
        }
        for (final CpuSpec cpu : build.cpus()) {
            if (cpu.hasIntegratedGraphics()) {
                out.add(new DeviceMap.VideoCard(Text.literal(cpu.design().graphics().model()),
                        outputs(1, monitors, linked)));
                break;
            }
        }
        for (final GpuCard gpu : gpus) {
            out.add(new DeviceMap.VideoCard(gpu.name(), outputs(gpu.outputs(), monitors, linked)));
        }
        return out;
    }

    private static List<DeviceMap.Port> outputs(final int count, final Deque<Long> monitors, final Linked linked) {
        final List<DeviceMap.Port> out = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            final Long monitor = monitors.pollFirst();
            out.add(monitor == null ? DeviceMap.Port.free(DeviceMap.outputName(i))
                    : new DeviceMap.Port(DeviceMap.outputName(i), List.of(linked.device(monitor))));
        }
        return out;
    }

    /* The board's own sound from the Transition on, then the sound card; each output drives a pair of speakers. */
    private static List<DeviceMap.AudioSource> audio(final ComputerBuild build, final List<Text> soundCards,
                                                     final Linked linked) {
        final List<Text> sources = new ArrayList<>();
        if (build.motherboard().hasOnBoardAudio()) {
            sources.add(DeviceMap.boardAudio());
        }
        sources.addAll(soundCards);
        final Deque<Long> speakers = linked.ofKind(PortKind.AUDIO);
        final List<DeviceMap.AudioSource> out = new ArrayList<>();
        for (final Text source : sources) {
            final List<DeviceMap.Device> pair = new ArrayList<>(MachinePorts.SPEAKERS_PER_AUDIO_OUTPUT);
            while (pair.size() < MachinePorts.SPEAKERS_PER_AUDIO_OUTPUT && !speakers.isEmpty()) {
                pair.add(linked.device(speakers.pollFirst()));
            }
            out.add(new DeviceMap.AudioSource(source, List.of(new DeviceMap.Port(source, pair))));
        }
        return out;
    }

    /* The board's device ports, each with the device linked to it, and on a hub the hub's own ports in turn. */
    private static List<DeviceMap.Port> devicePorts(final Era era, final Linked linked) {
        final DeviceMap.PortFamily family = family(era);
        final Deque<Long> onBoard = linked.onPortsOf(null);
        final int count = MachinePorts.devicePorts(era);
        final List<DeviceMap.Port> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            final Long device = onBoard.pollFirst();
            out.add(device == null ? DeviceMap.Port.free(family.portName(i))
                    : new DeviceMap.Port(family.portName(i), List.of(linked.device(device))));
        }
        out.addAll(linked.sticks());
        return out;
    }

    /* What the machine's cables link, read once: each link's kind, its hub and whether it is disabled. */
    private static final class Linked {

        private final ServerLevel level;
        private final IOsHost computer;
        private final List<Long> order;

        private static final String STICK_ICON = "usb_stick";
        /** How deep a chain of hubs is drawn, as deep as the links themselves allow. */
        private static final int MAX_HUB_DEPTH = 16;

        Linked(final ServerLevel level, final IOsHost computer) {
            this.level = level;
            this.computer = computer;
            this.order = computer.linkedEndpoints();
        }

        /* The linked devices taking a port of {@code kind} on the machine itself, in the order they were linked. */
        Deque<Long> ofKind(final PortKind kind) {
            final Deque<Long> out = new ArrayDeque<>();
            for (final long pos : order) {
                if (computer.kindOf(pos) == kind && computer.hubOf(pos).isEmpty()) {
                    out.add(pos);
                }
            }
            return out;
        }

        /* The linked devices on the device ports of the hub at {@code hub}, or of the board itself for null. */
        Deque<Long> onPortsOf(final Long hub) {
            final Deque<Long> out = new ArrayDeque<>();
            for (final long pos : order) {
                if (computer.kindOf(pos) != PortKind.DEVICE) {
                    continue;
                }
                final boolean onIt = hub == null ? computer.hubOf(pos).isEmpty()
                        : computer.hubOf(pos).isPresent() && computer.hubOf(pos).getAsLong() == hub;
                if (onIt) {
                    out.add(pos);
                }
            }
            return out;
        }

        DeviceMap.Device device(final long pos) {
            return deviceWithPorts(pos, 0);
        }

        /* The ports on the case's front, or on a Mainframe's I/O Modules, that hold a stick, each with its stick. */
        List<DeviceMap.Port> sticks() {
            final List<DeviceMap.Port> out = new ArrayList<>();
            for (final IMediaDrive drive : MachineMedia.of(computer, level).drives()) {
                if ((drive instanceof IMediaDrive.OnFront || drive instanceof IMediaDrive.OnModule)
                        && drive.format() == MediaFormat.USB) {
                    out.add(new DeviceMap.Port(DeviceMap.frontPortName(out.size() + 1), List.of(new DeviceMap.Device(
                            STICK_ICON, GameText.of(drive.medium().getHoverName()), DeviceRows.NO_DEVICE, false,
                            List.of()))));
                }
            }
            return out;
        }

        /*
         * The device at {@code pos}; a hub with its ports and what hangs from them, to a bounded depth. One whose chunk
         * is away is named as a device the machine cannot see now.
         */
        private DeviceMap.Device deviceWithPorts(final long pos, final int depth) {
            final BlockEntity be = Loaded.blockEntity(level, BlockPos.of(pos));
            final boolean disabled = computer.isDisabled(pos);
            if (be == null) {
                return new DeviceMap.Device("", DeviceMap.unknown(), pos, disabled, List.of());
            }
            final String icon = DeviceMap.iconOf(BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock())
                    .getPath());
            final Text kind = GameText.of(be.getBlockState().getBlock().getName());
            if (be instanceof IPeripheralHub hub && depth < MAX_HUB_DEPTH) {
                final Deque<Long> hanging = onPortsOf(pos);
                final List<DeviceMap.Port> ports = new ArrayList<>(hub.hubPorts());
                for (int i = 1; i <= hub.hubPorts(); i++) {
                    final Long device = hanging.pollFirst();
                    ports.add(device == null ? DeviceMap.Port.free(DeviceMap.hubPortName(i))
                            : new DeviceMap.Port(DeviceMap.hubPortName(i),
                                    List.of(deviceWithPorts(device, depth + 1))));
                }
                return new DeviceMap.Device(icon, DeviceMap.hubName(kind, hub.hubPorts()), pos, disabled, ports);
            }
            return new DeviceMap.Device(icon, DeviceMap.named(kind, givenName(be)), pos, disabled, List.of());
        }

        /* The name a player gave the device, for the kinds that take one. */
        private static String givenName(final BlockEntity be) {
            return be instanceof INamedDevice named ? named.name() : "";
        }
    }
}
