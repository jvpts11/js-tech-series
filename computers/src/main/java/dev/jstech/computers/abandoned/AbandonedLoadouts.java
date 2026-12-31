/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.abandoned;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.ExpansionSlotGroup;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.MachinePorts;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.os.BoardFirmware;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The machines of each era as an abandoned building holds them, their boards with their firmware written. A computer
 * is the one its mock draws in the case (the board, the processor and the memory) with the supply, the disk, the
 * cooler and a graphics card of its era (none of these processors has graphics of its own, and a desktop board shows
 * no picture without a card), and the system its working machines run; one that drives more screens than a card has
 * outputs holds as many cards as they take. A rack's server and a Mainframe have their era's board, and on it the parts
 * a player picks from the era's catalogue: the strongest processor of the board's socket and era, the largest memory
 * it takes, the strongest supply of the era, and the plainest graphics card of the era it takes, since not every
 * server board drives a screen by itself and a player uses every machine through one. A rack holds its era's supply
 * unit at its foot and its switch at its top.
 */
public final class AbandonedLoadouts {

    private static final Map<Era, Loadout> LOADOUTS = Map.of(
            HardwareEra.VINTAGE, new Loadout(List.of("motherboard_babyat_vintage", "cpu_integra_486dx2", "ram_simm_16",
                    "ram_simm_16", "psu_200", "disk_vaultis_trench_100m", "stock_cooler_vintage", "gpu_vga_256"),
                    "mc_dos", "motherboard_eeb_vintage", "motherboard_mtx_vintage", "vintage_", null),
            HardwareEra.LEGACY, new Loadout(List.of("motherboard_atx_legacy_478", "cpu_integra_pentix_4_2_4c",
                    "ram_ddr_512", "ram_ddr_512", "psu_350", "disk_vaultis_link_ide_40g", "stock_cooler_legacy",
                    "gpu_vertex_fx_5200"), "frames_xp", "motherboard_eatx_legacy_604", "motherboard_mtx_legacy",
                    "legacy_", null),
            HardwareEra.TRANSITION, new Loadout(List.of("motherboard_atx_transition_775",
                    "cpu_integra_centro_2_duo_e6600", "ram_ddr2_2048", "ram_ddr2_2048", "psu_500b", "disk_hdd_500g",
                    "stock_cooler_transition", "gpu_vertex_8600_gt"), "frames_7", "motherboard_eeb_t_1366",
                    "motherboard_mtx_t", "transition_", "motherboard_eatx_transition_1366"),
            HardwareEra.STANDARD, new Loadout(List.of("motherboard_atx_standard_1155", "cpu_integra_centro_c7_2600k",
                    "ram_ddr3_8192", "ram_ddr3_8192", "psu_650g", "disk_ssd_500g", "stock_cooler_standard",
                    "gpu_vertex_gtx_550_ti"), "frames_10", "motherboard_eeb_s_2011", "motherboard_mtx_s_2011", "",
                    "motherboard_eatx_standard_2011"),
            HardwareEra.ADVANCED, new Loadout(List.of("motherboard_atx_advanced_1700", "cpu_integra_centro_c9_12900k",
                    "ram_ddr5_16384", "ram_ddr5_16384", "psu_850g", "disk_nvme_1t", "stock_cooler_advanced",
                    "gpu_vertex_rtx_3060"), "frames_11", "motherboard_eeb_a_sp3", "motherboard_mtx_a_sp3",
                    "advanced_", "motherboard_eatx_advanced_2066"),
            HardwareEra.EXA, new Loadout(List.of("motherboard_atx_exa_1954", "cpu_integra_centro_ultra_c7_4870k",
                    "ram_ddr5_49152", "ram_ddr5_49152", "psu_1600t", "disk_nvme_16t", "stock_cooler_exa",
                    "gpu_vertex_rtx_6060"), "frames_12", "motherboard_eeb_exa_dual_sp7",
                    "motherboard_mtx_exa_quad_sp7", "exa_", "motherboard_eatx_exa_str5"));
    /* The accelerator left on an AI Server's baseboard, by era, and how many of them. */
    private static final Map<Era, String> ACCELERATORS = Map.of(HardwareEra.STANDARD, "gpu_tessera_k40",
            HardwareEra.ADVANCED, "gpu_tessera_a100", HardwareEra.EXA, "gpu_tessera_r200");
    private static final int ACCELERATORS_LEFT = 2;
    /* The tape of each era that has Tape Libraries. */
    private static final Map<Era, String> TAPES = Map.of(HardwareEra.LEGACY, "dlt_tape", HardwareEra.TRANSITION,
            "lto3_tape", HardwareEra.STANDARD, "lto6_tape", HardwareEra.ADVANCED, "lto9_tape", HardwareEra.EXA,
            "lto10_tape");
    /* No machine but an AI Rack's shelf takes a supply past this. */
    private static final int MOST_SUPPLY_WATTS = 3_000;
    /** The system every Mainframe runs its network with. */
    private static final ResourceLocation NETWORK_SYSTEM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "mc_net");
    /* Where the disk and the cooler come in a computer's parts. */
    private static final int DISK = 5;
    private static final int COOLER = 6;
    /*
     * What a player seats on each board, picked once: a big building fills hundreds of machines as it is laid, and the
     * catalogue they are picked from does not change while the game runs.
     */
    private static final Map<Item, List<Item>> SEATED = new ConcurrentHashMap<>();
    private static final Map<Item, Item> PLAINEST_CARD = new ConcurrentHashMap<>();

    private AbandonedLoadouts() {
    }

    /** The parts of {@code era}'s computer, one stack each, in the order a player seats them. */
    public static List<ItemStack> parts(final Era era) {
        final List<ItemStack> out = new ArrayList<>();
        for (final String path : loadout(era).parts()) {
            out.add(flashed(new ItemStack(item(path))));
        }
        return out;
    }

    /**
     * The parts of {@code era}'s computer as {@link #parts(Era)} gives them, with as many of its graphics card as it
     * takes to drive {@code screens} screens, and as its board has slots for: an AGP board has one AGP slot.
     */
    public static List<ItemStack> parts(final Era era, final int screens) {
        final List<ItemStack> out = parts(era);
        final ItemStack card = deskCard(era, out);
        final GpuSpec gpu = HardwareRegistry.gpu(card);
        final int needed = cardsFor(era, screens);
        final int room = slotsTaking(out, gpu);
        if (needsWorkstation(era, screens)) {
            return workstation(era, needed);
        }
        for (int cards = 1; cards < needed && cards < room; cards++) {
            out.add(card.copy());
        }
        return out;
    }

    /**
     * Whether {@code era}'s operations desk driving {@code screens} screens needs more cards than a desk board has
     * slots for, so it stands on the era's workstation board, in a Workstation Computer, as such desks did.
     */
    public static boolean needsWorkstation(final Era era, final int screens) {
        final List<ItemStack> desk = parts(era);
        return loadout(era).workstationBoard() != null
                && cardsFor(era, screens) > slotsTaking(desk, HardwareRegistry.gpu(deskCard(era, desk)));
    }

    /** Whether {@code part} sits on the board, and goes with it: everything but the supply and the disk. */
    public static boolean onBoard(final ItemStack part) {
        return HardwareRegistry.psu(part) == null && HardwareRegistry.disk(part) == null;
    }

    /** The system {@code era}'s working machines run. */
    public static ResourceLocation system(final Era era) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, loadout(era).system());
    }

    /** The system a Mainframe of any era runs its network with. */
    public static ResourceLocation networkSystem() {
        return NETWORK_SYSTEM;
    }

    /** {@code era}'s disk, the one its computers hold. */
    public static ItemStack disk(final Era era) {
        return new ItemStack(item(loadout(era).parts().get(DISK)));
    }

    /**
     * The parts of {@code era}'s rack server: its board first, then the processor, the memory, the supply and the
     * graphics card.
     */
    public static List<ItemStack> serverParts(final Era era) {
        return withCard(item(loadout(era).serverBoard()), era);
    }

    /**
     * The parts of {@code era}'s Mainframe: its board first, then the processor, the memory, the supply, the
     * graphics card and the cooler over the processor. A cabinet has no air of its own over its sockets as a rack
     * has for its servers: with no cooler its processor heats until the machine stops, and the network with it. The
     * cooler is the one the era's processors come with, as a desk's is: the cabinet takes away what is past it.
     */
    public static List<ItemStack> mainframeParts(final Era era) {
        final List<ItemStack> out = withCard(item(loadout(era).mainframeBoard()), era);
        out.add(new ItemStack(item(loadout(era).parts().get(COOLER))));
        return out;
    }

    /**
     * The parts of {@code era}'s AI Server: its board first, then the processor, the memory, the supply and the
     * accelerators whoever left did not take.
     */
    public static List<ItemStack> aiServerParts(final Era era) {
        final List<ItemStack> out = new ArrayList<>(onBoard(item(loadout(era).serverBoard()), era));
        for (int i = 0; i < ACCELERATORS_LEFT; i++) {
            out.add(accelerator(era));
        }
        return out;
    }

    /** The accelerator {@code era}'s abandoned AI Servers hold: the Standard's before it. */
    public static ItemStack accelerator(final Era era) {
        return new ItemStack(item(ACCELERATORS.getOrDefault(era, ACCELERATORS.get(HardwareEra.STANDARD))));
    }

    /** {@code era}'s 1U server, still empty. */
    public static ItemStack server(final Era era) {
        return unit(era, "server");
    }

    /** {@code era}'s storage server, still empty. */
    public static ItemStack storageServer(final Era era) {
        return unit(era, "storage_server");
    }

    /** {@code era}'s rack unit whose id, after its era's prefix, is {@code path}. */
    public static ItemStack unit(final Era era, final String path) {
        return new ItemStack(item(loadout(era).prefix() + path));
    }

    /** {@code era}'s tape, the one its Tape Libraries take; none in an era with no Tape Library. */
    public static ItemStack tape(final Era era) {
        final String tape = TAPES.get(era);
        return tape == null ? ItemStack.EMPTY : new ItemStack(item(tape));
    }

    /** {@code era}'s supercomputer node, still empty; the Advanced's from the Advanced on, the Standard's before. */
    public static ItemStack node(final Era era) {
        return new ItemStack(item(HardwareEra.withParts(era) == HardwareEra.ADVANCED ? "advanced_supercomputer_node"
                : "supercomputer_node"));
    }

    /** One of the mod's items by its id's path. */
    public static ItemStack named(final String path) {
        return new ItemStack(item(path));
    }

    /**
     * The parts of {@code era}'s Mining Computer: its mining board first, then the processor, the memory and the
     * supply a player picks for it from the era's catalogue.
     */
    public static List<ItemStack> rigParts(final Era era) {
        return onBoard(item("motherboard_mng_" + HardwareEra.withParts(era).path()), era);
    }

    /** {@code era}'s mining riser, one in each of a rig's x1 slots. */
    public static ItemStack riser(final Era era) {
        return new ItemStack(item("mining_riser_" + HardwareEra.withParts(era).path()));
    }

    /** The graphics card {@code era}'s abandoned rigs mine with, as the mining farm draws them. */
    public static ItemStack rigCard(final Era era) {
        return new ItemStack(item(HardwareEra.withParts(era) == HardwareEra.ADVANCED ? "gpu_vertex_rtx_3060"
                : "gpu_radiance_rx_480"));
    }

    /** {@code era}'s rack supply unit, which stands at a rack's foot. */
    public static ItemStack rackUps(final Era era) {
        return unit(era, "rack_ups");
    }

    /** {@code era}'s KVM switch, which stands at a rack's top. */
    public static ItemStack kvmSwitch(final Era era) {
        return unit(era, "kvm_switch");
    }

    /* A board and what a player seats on it, picked from the parts of its era. */
    private static List<ItemStack> onBoard(final Item board, final Era era) {
        final List<ItemStack> out = new ArrayList<>();
        out.add(flashed(new ItemStack(board)));
        SEATED.computeIfAbsent(board, key -> seated(key, era)).forEach(part -> out.add(new ItemStack(part)));
        return List.copyOf(out);
    }

    /* The processor, the memory and the supply a player picks for {@code board} from the parts of its era. */
    private static List<Item> seated(final Item board, final Era era) {
        final MotherboardSpec spec = HardwareRegistry.board(new ItemStack(board));
        if (spec == null) {
            throw new IllegalStateException(BuiltInRegistries.ITEM.getKey(board) + " is no board");
        }
        final Item cpu = best(item -> HardwareRegistry.cpu(new ItemStack(item)) instanceof CpuSpec c && !c.alien()
                && c.socket().equals(spec.socket()) && c.era() == spec.era(),
                item -> (long) cpu(item).cores() * cpu(item).freqMhz());
        final Item ram = best(item -> HardwareRegistry.ram(new ItemStack(item)) instanceof RamSpec r
                && spec.acceptedRam().contains(r.generation()) && r.era() == spec.era(),
                item -> ram(item).bufferItems());
        final Item psu = best(item -> HardwareRegistry.psu(new ItemStack(item)) instanceof PsuSpec supply
                && supply.wattage() <= MOST_SUPPLY_WATTS
                && HardwareRegistry.part(item) instanceof HardwareRegistry.Part part && part.era() == era,
                item -> psu(item).wattage());
        return List.of(cpu, ram, psu);
    }

    /* A server-class board and what a player seats on it, with the plainest graphics card of its era it takes. */
    private static List<ItemStack> withCard(final Item board, final Era era) {
        final List<ItemStack> out = new ArrayList<>(onBoard(board, era));
        out.add(new ItemStack(PLAINEST_CARD.computeIfAbsent(board, AbandonedLoadouts::plainestCard)));
        return out;
    }

    /* The plainest graphics card of {@code board}'s era it takes: the one that draws the least. */
    private static Item plainestCard(final Item board) {
        final MotherboardSpec spec = Objects.requireNonNull(HardwareRegistry.board(new ItemStack(board)));
        return best(item -> HardwareRegistry.gpu(new ItemStack(item)) instanceof GpuSpec gpu
                && gpu.era() == spec.era() && spec.takes(gpu), item -> -gpu(item).tdpWatts());
    }

    /* A board with its firmware written, as the machine that held it ran on it: anything else as it is. */
    private static ItemStack flashed(final ItemStack part) {
        return HardwareRegistry.board(part) != null && BoardFirmware.blank(part) ? BoardFirmware.written(part) : part;
    }

    /*
     * An operations room's computer that drives more screens than a desk board has slots for their cards: the era's
     * workstation board, as such desks had, with what a player seats on it, the desk's disk and cooler, and
     * {@code cards} of the plainest graphics card of the era its video slot takes. The disk keeps its place in the
     * list.
     */
    private static List<ItemStack> workstation(final Era era, final int cards) {
        final Item board = item(Objects.requireNonNull(loadout(era).workstationBoard()));
        final MotherboardSpec spec = Objects.requireNonNull(HardwareRegistry.board(new ItemStack(board)));
        final List<ItemStack> seated = onBoard(board, era);
        final List<ItemStack> desk = parts(era);
        final List<ItemStack> out = new ArrayList<>(List.of(seated.get(0), seated.get(1), seated.get(2),
                seated.get(2).copy(), seated.get(3), desk.get(DISK), desk.get(COOLER)));
        final ExpansionSlotGroup video = Objects.requireNonNull(spec.slotAt(0));
        final Item gpu = best(item -> HardwareRegistry.gpu(new ItemStack(item)) instanceof GpuSpec spare
                && spare.era() == spec.era() && video.takes(spare), item -> -gpu(item).tdpWatts());
        for (int card = 0; card < cards; card++) {
            out.add(new ItemStack(gpu));
        }
        return out;
    }

    /* The graphics card of {@code era}'s desk computer among its {@code parts}. */
    private static ItemStack deskCard(final Era era, final List<ItemStack> parts) {
        return parts.stream().filter(part -> HardwareRegistry.gpu(part) != null).findFirst()
                .orElseThrow(() -> new IllegalStateException("no graphics card in the " + era.path() + " computer"));
    }

    /* How many of {@code era}'s desk graphics cards drive {@code screens} screens, one at the least. */
    private static int cardsFor(final Era era, final int screens) {
        final GpuSpec gpu = HardwareRegistry.gpu(deskCard(era, parts(era)));
        return Math.max(1, Math.ceilDiv(screens, MachinePorts.videoOutputs(gpu.era())));
    }

    /* How many of the slots of the board among {@code parts} take {@code card}; one when there is no board. */
    private static int slotsTaking(final List<ItemStack> parts, final IExpansionCardSpec card) {
        final MotherboardSpec board = parts.stream().map(HardwareRegistry::board).filter(Objects::nonNull)
                .findFirst().orElse(null);
        if (board == null) {
            return 1;
        }
        int room = 0;
        for (final ExpansionSlotGroup group : board.slotGroups()) {
            if (group.takes(card)) {
                room += group.count();
            }
        }
        return room;
    }

    private static Item best(final Predicate<Item> fits, final ToLongFunction<Item> score) {
        return HardwareRegistry.parts().stream().filter(fits)
                .sorted(Comparator.comparing(item -> BuiltInRegistries.ITEM.getKey(item).toString()))
                .max(Comparator.comparingLong(score))
                .orElseThrow(() -> new IllegalStateException("no part of an abandoned building's machine fits"));
    }

    private static CpuSpec cpu(final Item item) {
        return HardwareRegistry.cpu(new ItemStack(item));
    }

    private static GpuSpec gpu(final Item item) {
        return HardwareRegistry.gpu(new ItemStack(item));
    }

    private static RamSpec ram(final Item item) {
        return HardwareRegistry.ram(new ItemStack(item));
    }

    private static PsuSpec psu(final Item item) {
        return HardwareRegistry.psu(new ItemStack(item));
    }

    private static Loadout loadout(final Era era) {
        final Loadout own = LOADOUTS.get(era);
        final Loadout found = own != null ? own : LOADOUTS.get(HardwareEra.withParts(era));
        if (found == null) {
            throw new IllegalArgumentException("no abandoned computer of the " + era.path());
        }
        return found;
    }

    private static Item item(final String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path));
    }

    /*
     * An era's machines: its computer's parts by item and its system; its rack server's and its Mainframe's boards;
     * the prefix its rack units and server are named with; and the workstation board of a desk that drives more
     * screens than its board has slots for, or null in an era whose desks drive no more.
     */
    private record Loadout(List<String> parts, String system, String serverBoard, String mainframeBoard,
                           String prefix, @Nullable String workstationBoard) {
    }
}
