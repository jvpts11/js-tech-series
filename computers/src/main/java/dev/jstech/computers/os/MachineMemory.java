/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.machine.BlazarSites;
import dev.jstech.computers.machine.BroughtWork;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.monitor.VideoMemory;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.Hypervisor;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.jstechseries.tier.Era;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * What a machine's memory holds: the running system's own share, the desktop package it booted, the services it is
 * running, the programs it is running and the windows it has open, each weighed under the installed system.
 *
 * <p>Worked out from the machine each time it is asked, since every one of those can change between two questions,
 * and a ledger kept up to date by hand is a ledger that drifts.
 */
public final class MachineMemory {

    /** The process the hot copies of a network's locks kept IN MEMORY show as. */
    public static final String LOCK_COPIES = "lockcache";
    /** What a window no program owns (a system's welcome) holds on a Legacy machine: a tool the system ships. */
    private static final int OWNERLESS_WINDOW_MB = 16;
    /** The memory a DOS reaches without its memory manager: the first megabyte, no more. */
    private static final int CONVENTIONAL_MB = 1;

    private MachineMemory() {
    }

    /**
     * The memory that machine has for what runs on it, in megabytes: its own, or, while it answers as one of its
     * guests, what that guest was given (computers/docs/design/virtual-machines.md).
     */
    public static int totalMb(final IOsHost host) {
        final int given = host.guestMemoryMb();
        return given > 0 ? Math.min(host.ramTotalMb(), given) : host.ramTotalMb();
    }

    /** That machine's ledger. A machine that is off or has no system holds nothing. */
    public static RamLedger ledgerOf(final IOsHost host) {
        if (host.guestRoot() != null) {
            return guestLedgerOf(host);
        }
        // Behind the memory, the swap its system keeps (computers/docs/design/hardware.md).
        final MachineSwap.Swap swap = MachineSwap.of(host);
        // MC-DOS without its memory manager reaches only the memory below the first megabyte.
        final int total = host.lacks(SystemTree.Role.MEMORY) ? Math.min(host.ramTotalMb(), CONVENTIONAL_MB)
                : host.ramTotalMb();
        final RamLedger ledger = new RamLedger(total, swap.sizeMb(), swap.speedPercent());
        final OsDef os = host.installedOs();
        if (os == null || !host.isRunning()) {
            return ledger;
        }
        ledger.add(os.displayName(), os.ramMb(), RamLedger.Kind.SYSTEM);
        // Every program holds what it holds on a machine of this one's era.
        final Era era = host.displayEra();
        final ComputerConsoleState console = host.console();
        final ResourceLocation desktopId = host.bootedDesktopId();
        final DesktopEnvironmentDef desktop = desktopId != null ? OsRegistry.getDesktop(desktopId) : null;
        if (desktopId != null && !desktopId.equals(os.id())) {
            // A desktop package on a Linux system; a Frames desktop is the system itself and is counted above.
            final ProgramSpec pack = OsRegistry.getProgram(desktopId);
            if (pack != null) {
                ledger.add(desktop != null ? desktop.displayName() : pack.displayName(),
                        pack.ramMbOn(era, builtHere(console, pack)), RamLedger.Kind.DESKTOP);
            }
        }
        addServicesAndPrograms(host, ledger, era);
        if (host instanceof BlockEntity be && be.getLevel() instanceof ServerLevel level) {
            // What it runs for the devices linked to it, each a process of its own.
            for (final RamLedger.Entry work : host.hostedWork(level.getGameTime())) {
                ledger.add(work.name(), work.mb(), RamLedger.Kind.PROCESS);
            }
        }
        BroughtWork.weigh(host, ledger);
        // The hot copies its network's locks keep here, 4 MB an item: a rack's servers are no block of their own.
        final int copies = host.lockCopiesMb();
        if (copies > 0) {
            ledger.add(LOCK_COPIES, copies, RamLedger.Kind.PROCESS);
        }
        if (host instanceof BlockEntity be && be.getLevel() instanceof ServerLevel level) {
            // Its virtual machines: the hypervisor's own share while any runs, and each running guest's memory.
            addGuests(host, ledger);
            // Graphics on the processor's die borrow the system's memory for what they show.
            ledger.add("graphics", VideoMemory.sharedHeldMb(level, host), RamLedger.Kind.GRAPHICS);
        }
        final List<OpenWindow> windows = host.openWindows();
        final List<Integer> weights = classic(os)
                ? classicBlocks(console, era, keysOf(windows), host.ramTotalMb() - ledger.usedMb())
                : null;
        for (int at = 0; at < windows.size(); at++) {
            final OpenWindow window = windows.get(at);
            ledger.add(window.key(), weights != null ? weights.get(at)
                    : windowRamMb(window.key(), era, spec -> builtHere(console, spec)),
                    RamLedger.Kind.WINDOW, numberOf(console, windows, at), window.key());
        }
        return ledger;
    }

    /*
     * The ledger of the guest that machine is answering as: the guest's own system, services, programs and containers
     * against the memory it was given, or against its machine's when nothing holds it. Its machine's windows, devices
     * and swap are none of its own. A guest is given less than its system asks for on a desk often enough, as servers'
     * images are made for, so its system never holds more than half of what the guest has.
     */
    private static RamLedger guestLedgerOf(final IOsHost host) {
        final RamLedger ledger = new RamLedger(totalMb(host));
        final OsDef os = host.installedOs();
        if (os == null || !host.isRunning()) {
            return ledger;
        }
        ledger.add(os.displayName(), Math.max(1, Math.min(os.ramMb(), ledger.totalMb() / 2)), RamLedger.Kind.SYSTEM);
        addServicesAndPrograms(host, ledger, host.displayEra());
        addContainers(host, ledger);
        return ledger;
    }

    /* The services that machine is running and its programs, each with what it holds on a machine of {@code era}. */
    private static void addServicesAndPrograms(final IOsHost host, final RamLedger ledger, @Nullable final Era era) {
        final ComputerConsoleState console = host.console();
        if (console != null) {
            for (final ProgramSpec spec : OsRegistry.programs()) {
                /*
                 * By the whole id, which is how every install path writes it down. Asking by the path alone
                 * matched nothing, so no service ever weighed anything here and none of them was listed as
                 * running, whatever the player had installed.
                 */
                /*
                 * What the machine came with (a Mainframe's engine) is there with no package written down, and
                 * weighs what it holds whenever it runs all the same. It is the machine's, never a guest's.
                 */
                if (spec.kind().runsInBackground()
                        && (console.isInstalled(spec.id().toString())
                                || host.guestRoot() == null && host.cameWith(spec))
                        && host.serviceRunning(spec)) {
                    ledger.add(spec.displayName(), spec.ramMbOn(era, builtHere(console, spec))
                            + host.serviceLoadMb(spec), RamLedger.Kind.SERVICE, spec.id().toString());
                }
            }
        }
        final MachinePrograms scripts = host.programs();
        if (scripts != null) {
            // Each holds its heap and what a process of this era takes besides (MachinePrograms.processMb).
            final int perProcess = MachinePrograms.processMb(era);
            for (final var one : scripts.view()) {
                // A Blazar site holds its base, its cached pages and its browsers' sessions instead.
                ledger.add(one.name(), BlazarSites.memoryMb(scripts, one.id(), one.heapMb() + perProcess),
                        one.heldBytes(), RamLedger.Kind.PROCESS, one.id());
            }
        }
    }

    /*
     * The number the window at {@code at} goes by on the machine, which a process list gives its program: the same for
     * as long as the machine runs, whatever else opens and closes. Two windows of one program are told apart by which
     * was opened first.
     */
    private static int numberOf(@Nullable final ComputerConsoleState console, final List<OpenWindow> windows,
                                final int at) {
        if (console == null) {
            return at;
        }
        final OpenWindow window = windows.get(at);
        int before = 0;
        for (int i = 0; i < windows.size(); i++) {
            final OpenWindow other = windows.get(i);
            if (i != at && other.key().equals(window.key())
                    && (other.opened() < window.opened() || other.opened() == window.opened() && i < at)) {
                before++;
            }
        }
        return console.windowNumber(window.key(), before);
    }

    /**
     * The block each window holds on a classic Quince system, in the order they opened: the partition its program's
     * Get Info set, or the one its maker suggests, as {@link QuincePartitions} weighs them in {@code freeMb}.
     */
    public static List<Integer> classicBlocks(@Nullable final ComputerConsoleState console, @Nullable final Era era,
                                              final List<String> keys, final int freeMb) {
        final List<QuincePartitions.Partition> blocks = new ArrayList<>(keys.size());
        for (final String key : keys) {
            blocks.add(partitionOf(console == null ? Map.of() : console.settings().partitions(), key,
                    windowRamMb(key, era, spec -> builtHere(console, spec))));
        }
        return QuincePartitions.weigh(blocks, freeMb);
    }

    /** The block a window's program opens in: what its Get Info set, or the size its maker suggests. */
    public static QuincePartitions.Partition partitionOf(final Map<String, QuincePartitions.Partition> set,
                                                         final String key, final int suggestedMb) {
        final ProgramSpec spec = WindowKeys.program(key);
        final QuincePartitions.Partition chosen = spec == null ? null : set.get(spec.id().getPath());
        return chosen != null ? chosen : QuincePartitions.Partition.suggested(suggestedMb);
    }

    /** Whether that system opens its programs in fixed blocks of memory, as Quince's classic systems do. */
    public static boolean classic(@Nullable final OsDef os) {
        return os != null && os.platform() == Platform.QUINCE && QuinceFamily.classic(os.familyRank());
    }

    /** Everything the session holds before the player opens a window: the system, its desktop, its services. */
    public static int reservedMb(final IOsHost host) {
        final RamLedger ledger = host.ramLedger();
        return ledger.usedMb() - ledger.usedMb(RamLedger.Kind.WINDOW);
    }

    /**
     * The leading windows of {@code windows} that fit beside everything else that machine holds, in order; the
     * first past the budget and everything after it are dropped, so the oldest windows survive.
     */
    public static List<OpenWindow> withinBudget(final IOsHost host, final List<OpenWindow> windows) {
        if (host.installedOs() == null) {
            return windows;
        }
        final Era era = host.displayEra();
        final ComputerConsoleState console = host.console();
        final int budget = host.ramTotalMb() - host.ramReservedMb();
        if (classic(host.installedOs())) {
            // A classic system's blocks are what was free when each opened, so every window fits until one gets nothing.
            final List<Integer> blocks = classicBlocks(console, era, keysOf(windows), budget);
            final List<OpenWindow> kept = new ArrayList<>();
            for (int at = 0; at < windows.size() && blocks.get(at) > 0; at++) {
                kept.add(windows.get(at));
            }
            return kept;
        }
        return RamLedger.withinBudget(windows,
                window -> windowRamMb(window.key(), era, spec -> builtHere(console, spec)), budget);
    }

    /* The memory a server's virtual machines take: the hypervisor's share while any runs, each running guest's own. */
    private static void addGuests(final IOsHost host, final RamLedger ledger) {
        /*
         * A Solarix server's running zones each hold their services' memory and their programs', which run in the
         * server's own memory: a zone has a ceiling at most, never memory set aside for it.
         */
        for (final ZoneDef zone : Zones.of(host)) {
            if (zone.state() == ZoneDef.State.RUNNING) {
                ledger.add("zsched:" + zone.name(), ZoneDef.RUNNING_MB
                        + host.asGuest(GuestKey.zone(zone.number()), () -> heldInGuest(host)),
                        RamLedger.Kind.PROCESS, HeldGuests.zone(zone.name()));
            }
        }
        addContainers(host, ledger);
        final Hypervisor hypervisor = VirtualHosts.hypervisorOf(host).orElse(null);
        if (hypervisor == null) {
            return;
        }
        boolean any = false;
        for (final GuestVm guest : VirtualHosts.guests(host)) {
            if (guest.running()) {
                ledger.add(hypervisor.process() + ":" + guest.name(), guest.memoryMb(), RamLedger.Kind.PROCESS,
                        HeldGuests.guest(guest.name()));
                any = true;
            }
        }
        if (any) {
            ledger.add(hypervisor.shown(), hypervisor.keptMb(), RamLedger.Kind.PROCESS);
        }
    }

    /* What the services and programs of the guest that machine is answering as hold; nothing when it is none. */
    private static int heldInGuest(final IOsHost host) {
        if (host.guestRoot() == null) {
            return 0;
        }
        final RamLedger held = new RamLedger(host.ramTotalMb());
        addServicesAndPrograms(host, held, host.displayEra());
        return held.usedMb();
    }

    /* Harborer's running containers each hold their program's memory, and the engine its own. */
    private static void addContainers(final IOsHost host, final RamLedger ledger) {
        boolean engine = false;
        for (final Container container : Harbor.containers(host)) {
            if (container.running()) {
                ledger.add(Harbor.SHIM + ":" + container.name(), Harbor.engineMb(host, container),
                        RamLedger.Kind.PROCESS, HeldGuests.container(container.name()));
                engine = true;
            }
        }
        if (engine) {
            ledger.add(Harbor.ENGINE, Harbor.ENGINE_MB, RamLedger.Kind.PROCESS);
        }
    }

    private static List<String> keysOf(final List<OpenWindow> windows) {
        final List<String> keys = new ArrayList<>(windows.size());
        for (final OpenWindow window : windows) {
            keys.add(window.key());
        }
        return keys;
    }

    /**
     * The megabytes a window opened under {@code key} holds on a machine of {@code era}: the weight there of the
     * program the key names ({@link WindowKeys}); a window no program owns weighs what a tool that ships with the
     * system does.
     *
     * @param builtHere which programs the machine built from source, which hold a little less
     */
    public static int windowRamMb(final String key, @Nullable final Era era,
                                  final Predicate<ProgramSpec> builtHere) {
        final ProgramSpec spec = WindowKeys.program(key);
        return spec != null ? spec.ramMbOn(era, builtHere.test(spec)) : EraMemory.scaled(OWNERLESS_WINDOW_MB, era);
    }

    /** Whether the machine whose console that is built that program from source; nothing is, with no console. */
    private static boolean builtHere(@Nullable final ComputerConsoleState console, final ProgramSpec spec) {
        return console != null && console.builtFromSource(spec.id().toString());
    }
}
