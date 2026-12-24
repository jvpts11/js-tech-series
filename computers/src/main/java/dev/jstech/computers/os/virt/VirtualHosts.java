/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.virt;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A server's virtual machines, as its hypervisor keeps them (computers/docs/design/virtual-machines.md): which
 * hypervisor a machine has, by its system and its processor, and the work of making, starting, stopping, resizing
 * and removing a guest, each refused with the hypervisor's reason when the server cannot give what it asks.
 */
@TextHolder
public final class VirtualHosts {

    /** What a command on a guest came to: whether it was done, and what to say. */
    public record Result(boolean ok, Text message) {
    }

    /* The hypervisor of each system that has one: PK-UX's Integrity VM, Solarix's domains, Linux's KVM. */
    private static final Map<Platform, Hypervisor> BY_PLATFORM = new EnumMap<>(Map.of(
            Platform.PK_UX, Hypervisor.INTEGRITY_VM,
            Platform.SOLARIX, Hypervisor.LOGICAL_DOMAINS,
            Platform.LINUX, Hypervisor.KVM));
    /* The SPARC T line, whose firmware splits the server into domains; older SPARCs have no domains. */
    private static final Set<String> SPARC_T = Set.of("niagara", "niagara_2", "s3", "s3_plus", "s4", "s5");
    /* The most guests one server holds, as the hypervisors' own tables number them. */
    private static final int MOST_GUESTS = 16;
    /* The family words a guest's system can be named by: Linux is Debian, the host's own family its own system. */
    private static final Map<String, String> FAMILY_SYSTEMS = Map.of("linux", "jsc:debian", "pk_ux", "",
            "hpux", "", "solarix", "", "solaris", "");

    private static final TextKey NO_HYPERVISOR = TextKey.of("jsc.virt.no_hypervisor",
            "This machine cannot run virtual machines.");
    private static final TextKey BAD_NAME = TextKey.of("jsc.virt.bad_name",
            "%s is not a name a virtual machine can have: letters, digits, - and _, up to 24.");
    private static final TextKey EXISTS = TextKey.of("jsc.virt.exists", "A virtual machine named %s exists already.");
    private static final TextKey NO_SUCH = TextKey.of("jsc.virt.no_such", "There is no virtual machine named %s.");
    private static final TextKey TOO_MANY = TextKey.of("jsc.virt.too_many",
            "This server holds %s virtual machines, the most it can.");
    private static final TextKey CREATED = TextKey.of("jsc.virt.created",
            "Virtual machine %s created: %s cores, %s MB.");
    private static final TextKey STARTED = TextKey.of("jsc.virt.started", "Virtual machine %s started.");
    private static final TextKey STOPPED = TextKey.of("jsc.virt.stopped", "Virtual machine %s stopped.");
    private static final TextKey REMOVED = TextKey.of("jsc.virt.removed", "Virtual machine %s removed.");
    private static final TextKey RESIZED = TextKey.of("jsc.virt.resized",
            "Virtual machine %s now has %s cores and %s MB.");
    private static final TextKey ALREADY_ON = TextKey.of("jsc.virt.already_on", "%s is running already.");
    private static final TextKey ALREADY_OFF = TextKey.of("jsc.virt.already_off", "%s is not running.");
    private static final TextKey STOP_FIRST = TextKey.of("jsc.virt.stop_first", "Stop %s first.");
    private static final TextKey SHORT_CORES = TextKey.of("jsc.virt.short_cores",
            "%s asks %s cores and %s are free: the host keeps %s and the running guests have the rest.");
    private static final TextKey SHORT_MEMORY = TextKey.of("jsc.virt.short_memory",
            "%s asks %s MB and %s MB are free: the host keeps %s MB and the running guests have the rest.");
    private static final TextKey NO_SYSTEM = TextKey.of("jsc.virt.no_system",
            "A virtual machine needs a system for this hypervisor; %s is not one this machine can install.");

    private VirtualHosts() {
    }

    /**
     * The hypervisor this machine runs, by its system and its processor, if it runs one. A guest runs none: only the
     * machine itself gives its guests a computer, an address and a share of what it has, so one made inside a guest
     * would be said to run and be nowhere.
     */
    public static Optional<Hypervisor> hypervisorOf(final IOsHost machine) {
        final OsDef system = machine.installedOs();
        if (system == null || machine.guestRoot() != null) {
            return Optional.empty();
        }
        final Hypervisor hypervisor = BY_PLATFORM.get(system.platform());
        if (hypervisor == Hypervisor.LOGICAL_DOMAINS && !sparcT(machine.currentBuild())) {
            return Optional.empty();
        }
        // KVM needs the processors' virtualisation, which x86 and ARM gained with the Transition's machines.
        if (hypervisor == Hypervisor.KVM && (machine.installedEra() == null
                || !machine.installedEra().isAtLeast(HardwareEra.TRANSITION))) {
            return Optional.empty();
        }
        return Optional.ofNullable(hypervisor);
    }

    /** What the machine's guests take of it, under {@code hypervisor}. */
    public static VmLedger ledger(final IOsHost machine, final Hypervisor hypervisor) {
        return VmLedger.of(hypervisor, machine.cpuCores(), machine.ramTotalMb(), guests(machine));
    }

    /** The guests the machine holds, none for one with no console. */
    public static List<GuestVm> guests(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        return console == null ? List.of() : console.settings().guests();
    }

    /** Whether {@code machine}'s guest {@code key}, a virtual machine or a zone, is running now. */
    public static boolean runs(final IOsHost machine, final GuestKey key) {
        if (key.zone()) {
            for (final ZoneDef zone : Zones.of(machine)) {
                if (zone.number() == key.number()) {
                    return zone.state() == ZoneDef.State.RUNNING;
                }
            }
            return false;
        }
        for (final GuestVm guest : guests(machine)) {
            if (guest.number() == key.number()) {
                return guest.running();
            }
        }
        return false;
    }

    /** Makes a guest named {@code name} running {@code systemId}, given {@code vcpus} and {@code mb} once started. */
    public static Result create(final IOsHost machine, final String name, final String systemId, final int vcpus,
                                final int mb) {
        final Hypervisor hypervisor = hypervisorOf(machine).orElse(null);
        final ComputerSettings settings = settings(machine);
        if (hypervisor == null || settings == null) {
            return fail(NO_HYPERVISOR.text());
        }
        if (!GuestVm.validName(name)) {
            return fail(BAD_NAME.with(name));
        }
        final List<GuestVm> guests = new ArrayList<>(settings.guests());
        if (find(guests, name) != null) {
            return fail(EXISTS.with(name));
        }
        if (guests.size() >= MOST_GUESTS) {
            return fail(TOO_MANY.with(MOST_GUESTS));
        }
        if (hypervisor.full() && systemId.isBlank()) {
            return fail(NO_SYSTEM.with(name));
        }
        int number = 1;
        for (final GuestVm guest : guests) {
            number = Math.max(number, guest.number() + 1);
        }
        guests.add(new GuestVm(name, number, systemId, vcpus, mb, false, 0L));
        settings.setGuests(guests);
        machine.setChanged();
        return ok(CREATED.with(name, Math.max(1, vcpus), Math.max(1, mb)));
    }

    /** Starts the guest {@code name} at tick {@code now}, when the server has what it asks free. */
    public static Result start(final IOsHost machine, final String name, final long now) {
        final Hypervisor hypervisor = hypervisorOf(machine).orElse(null);
        final ComputerSettings settings = settings(machine);
        if (hypervisor == null || settings == null) {
            return fail(NO_HYPERVISOR.text());
        }
        final List<GuestVm> guests = new ArrayList<>(settings.guests());
        final GuestVm guest = find(guests, name);
        if (guest == null) {
            return fail(NO_SUCH.with(name));
        }
        if (guest.running()) {
            return fail(ALREADY_ON.with(name));
        }
        final VmLedger ledger = VmLedger.of(hypervisor, machine.cpuCores(), machine.ramTotalMb(), guests);
        final Optional<VmLedger.Shortfall> short1 = ledger.shortfall(guest);
        if (short1.isPresent()) {
            return fail(short1.get() == VmLedger.Shortfall.CORES
                    ? SHORT_CORES.with(name, guest.vcpus(), ledger.freeCores(), ledger.keptCores())
                    : SHORT_MEMORY.with(name, guest.memoryMb(), ledger.freeMb(), ledger.keptMb()));
        }
        // What the machine's own system, programs and containers hold is not the guests' to have either.
        final int free = machine.ramLedger().promisableMb() - machine.ramLedger().usedMb()
                - (ledger.givenMb() > 0 ? 0 : ledger.keptMb());
        if (guest.memoryMb() > free) {
            return fail(SHORT_MEMORY.with(name, guest.memoryMb(), Math.max(0, free), ledger.keptMb()));
        }
        guests.set(guests.indexOf(guest), guest.started(now));
        settings.setGuests(guests);
        machine.setChanged();
        return ok(STARTED.with(name));
    }

    /** Stops the guest {@code name}, which gives back what it was given. */
    public static Result stop(final IOsHost machine, final String name) {
        final ComputerSettings settings = settings(machine);
        if (hypervisorOf(machine).isEmpty() || settings == null) {
            return fail(NO_HYPERVISOR.text());
        }
        final List<GuestVm> guests = new ArrayList<>(settings.guests());
        final GuestVm guest = find(guests, name);
        if (guest == null) {
            return fail(NO_SUCH.with(name));
        }
        if (!guest.running()) {
            return fail(ALREADY_OFF.with(name));
        }
        guests.set(guests.indexOf(guest), guest.stopped());
        settings.setGuests(guests);
        machine.setChanged();
        return ok(STOPPED.with(name));
    }

    /** Removes the guest {@code name}, which has to be stopped. */
    public static Result remove(final IOsHost machine, final String name) {
        final ComputerSettings settings = settings(machine);
        if (hypervisorOf(machine).isEmpty() || settings == null) {
            return fail(NO_HYPERVISOR.text());
        }
        final List<GuestVm> guests = new ArrayList<>(settings.guests());
        final GuestVm guest = find(guests, name);
        if (guest == null) {
            return fail(NO_SUCH.with(name));
        }
        if (guest.running()) {
            return fail(STOP_FIRST.with(name));
        }
        guests.remove(guest);
        settings.setGuests(guests);
        machine.setChanged();
        return ok(REMOVED.with(name));
    }

    /** Gives the guest {@code name} {@code vcpus} cores and {@code mb}, which has to be stopped. */
    public static Result resize(final IOsHost machine, final String name, final int vcpus, final int mb) {
        final ComputerSettings settings = settings(machine);
        if (hypervisorOf(machine).isEmpty() || settings == null) {
            return fail(NO_HYPERVISOR.text());
        }
        final List<GuestVm> guests = new ArrayList<>(settings.guests());
        final GuestVm guest = find(guests, name);
        if (guest == null) {
            return fail(NO_SUCH.with(name));
        }
        if (guest.running()) {
            return fail(STOP_FIRST.with(name));
        }
        final GuestVm resized = guest.resized(vcpus, mb);
        guests.set(guests.indexOf(guest), resized);
        settings.setGuests(guests);
        machine.setChanged();
        return ok(RESIZED.with(name, resized.vcpus(), resized.memoryMb()));
    }

    /** Every guest stopped, as when the server itself starts: a guest runs only while its host does. */
    public static void stopAll(final IOsHost machine) {
        final ComputerSettings settings = settings(machine);
        if (settings == null || settings.guests().isEmpty()) {
            return;
        }
        final List<GuestVm> stopped = new ArrayList<>();
        for (final GuestVm guest : settings.guests()) {
            stopped.add(guest.running() ? guest.stopped() : guest);
        }
        settings.setGuests(stopped);
    }

    /**
     * The system a new guest runs, from what the command named: an id this game knows, a family word ("linux" for
     * Debian, "pk-ux" or "solarix" for the host's own), or nothing for the host's own system.
     */
    public static String systemFor(final IOsHost machine, final String named) {
        final OsDef own = machine.installedOs();
        final String ownId = own == null ? "" : own.id().toString();
        if (named == null || named.isBlank()) {
            return ownId;
        }
        final String word = named.toLowerCase(Locale.ROOT).replace("-", "_");
        final String family = FAMILY_SYSTEMS.get(word);
        if (family != null) {
            return family.isEmpty() ? ownId : family;
        }
        final ResourceLocation id = ResourceLocation.tryParse(word.contains(":") ? word : "jsc:" + word);
        return id != null && OsRegistry.getOs(id) != null ? id.toString() : ownId;
    }

    /** The guest named {@code name} among {@code guests}, or null. */
    @Nullable
    public static GuestVm find(final List<GuestVm> guests, final String name) {
        for (final GuestVm guest : guests) {
            if (guest.name().equals(name)) {
                return guest;
            }
        }
        return null;
    }

    @Nullable
    private static ComputerSettings settings(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        return console == null ? null : console.settings();
    }

    private static boolean sparcT(@Nullable final ComputerBuild build) {
        if (build == null) {
            return false;
        }
        for (final CpuSpec cpu : build.cpus()) {
            if (cpu.design() != null && SPARC_T.contains(cpu.design().arch().id())) {
                return true;
            }
        }
        return false;
    }

    private static Result ok(final Text message) {
        return new Result(true, message);
    }

    private static Result fail(final Text message) {
        return new Result(false, message);
    }
}
