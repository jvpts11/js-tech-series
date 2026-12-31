/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.courier.Courier;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.HarborSaid;
import dev.jstech.computers.os.harbor.OwnImage;
import dev.jstech.computers.os.helm.Helmsman;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.os.sunray.SunRayRegistry;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.Hypervisor;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What the command line asks of a server's virtual machines: how they stand against the host, and the hypervisor's
 * verbs on one of them. A machine that runs no hypervisor answers with nothing and refuses every verb.
 */
public interface ICliVirtual {

    /**
     * The host and its guests as the hypervisor's own status command shows them.
     *
     * @param hypervisor      the hypervisor's name
     * @param host            the host's name
     * @param hostCores       every core of the host
     * @param hostMb          the host's memory
     * @param keptCores       what the host keeps of its cores
     * @param keptMb          what the host keeps of its memory
     * @param freeCores       the cores left to give
     * @param freeMb          the memory left to give
     * @param overheadPercent what each guest pays of its own processors to run
     * @param guests          the guests, in the order they were made
     */
    record VmView(String hypervisor, String host, int hostCores, int hostMb, int keptCores, int keptMb, int freeCores,
                  int freeMb, int overheadPercent, List<GuestRow> guests) {

        public VmView {
            guests = List.copyOf(guests);
        }
    }

    /**
     * A guest as the lists show it.
     *
     * @param guest      the guest
     * @param systemName the system it runs, as a person reads it ("PK-UX 11i v2")
     * @param osType     its family, as hpvmstatus's OS Type column says it ("PK-UX", "LINUX")
     */
    record GuestRow(GuestVm guest, String systemName, String osType) {
    }

    /** The verbs a hypervisor answers to. */
    enum VmVerb {
        CREATE, START, STOP, REMOVE, RESIZE
    }

    /** The hypervisor the machine runs, or null for one that runs none: what its commands are offered by. */
    @Nullable
    default Hypervisor hypervisor() {
        return null;
    }

    /** The server's virtual machines, or null for a machine that runs no hypervisor. */
    @Nullable
    default VmView virtualMachines() {
        return null;
    }

    /**
     * Does {@code verb} on the guest {@code name}: {@code system} names the system a new guest runs, by its id or
     * a word ("linux", "pk-ux"), and {@code vcpus} and {@code mb} what it is given.
     */
    default ICliComputer.OpResult virtual(final VmVerb verb, final String name, final String system, final int vcpus,
                                          final int mb) {
        return ICliComputer.OpResult.fail(VirtualWords.NONE.text());
    }

    /** A Solarix server's zones, the global zone not among them; none on another machine. */
    default List<ZoneDef> zones() {
        return List.of();
    }

    /** Does {@code verb} on the zone {@code name}: {@code shares} and {@code capMb} size it, 0 and -1 for unchanged. */
    default ICliComputer.OpResult zone(final Zones.Verb verb, final String name, final int shares, final int capMb) {
        return ICliComputer.OpResult.fail(VirtualWords.NONE.text());
    }

    /** The verbs Harborer's engine answers to. */
    enum HarborVerb {
        RUN, START, STOP, REMOVE
    }

    /** What Harborer does with the images a player builds; {@code ENSURE} pulls one the machine has not. */
    enum HarborImageVerb {
        BUILD, PUSH, PULL, ENSURE, REMOVE
    }

    /** Harborer's containers on this machine, none on one that keeps none. */
    default List<Container> containers() {
        return List.of();
    }

    /** What the program of {@code container} holds of the machine's memory now, in megabytes. */
    default int containerMb(final Container container) {
        return 0;
    }

    /** The last {@code most} lines {@code container} wrote. */
    default List<String> containerLog(final Container container, final int most) {
        return List.of();
    }

    /** The images players built that this machine has. */
    default List<OwnImage> harborImages() {
        return List.of();
    }

    /** The port the program of {@code image} listens on, published on a free one of the machine's; empty for none. */
    default String harborPorts(final String image) {
        return "";
    }

    /** Does {@code verb} on the image {@code ref}, a build from the Harborfile in {@code folder}. */
    default HarborSaid harborImage(final HarborImageVerb verb, final String ref, final String folder) {
        return HarborSaid.no(VirtualWords.NONE.text());
    }

    /**
     * Does {@code verb} on the container {@code name}: a run makes it of {@code image}, held to {@code mb} and
     * publishing {@code ports}.
     */
    default ICliComputer.OpResult harbor(final HarborVerb verb, final String name, final String image, final int mb,
                                         final String ports) {
        return ICliComputer.OpResult.fail(VirtualWords.NONE.text());
    }

    /** The Helmsman cluster this machine keeps as its control plane, {@link Helmsman.View#NONE} for none. */
    default Helmsman.View helmView() {
        return Helmsman.View.NONE;
    }

    /** Does {@code verb} on the cluster: {@code name} the node or deployment, {@code image} and {@code replicas}. */
    default ICliComputer.OpResult helm(final Helmsman.Verb verb, final String name, final String image,
                                       final int replicas) {
        return ICliComputer.OpResult.fail(VirtualWords.NONE.text());
    }

    /** The md arrays this Linux machine keeps, as they stand now. */
    default List<MdArrays.View> mdArrays() {
        return List.of();
    }

    /** mdadm's work: {@code verb} create, add or stop on the array {@code name}, with {@code devices}. */
    default ICliComputer.OpResult md(final String verb, final String name, final List<String> devices) {
        return ICliComputer.OpResult.fail(VirtualWords.NONE.text());
    }

    /**
     * Runs a Courier playbook over an inventory, both given by name and words, from this machine; null on a machine
     * that cannot.
     */
    @Nullable
    default Courier.Run courier(final String playbook, final String playbookText, final String inventory,
                                final String inventoryText) {
        return null;
    }

    /** The game tick now, which a container's age is counted from. */
    default long gameTime() {
        return 0L;
    }

    /** The Sun Ray units that spoke to this machine as their server, none on a machine that serves none. */
    default List<SunRayRegistry.Unit> sunRayUnits() {
        return List.of();
    }

    /** The sessions this machine keeps for Sun Ray cards. */
    default List<SunRayRegistry.Session> sunRaySessions() {
        return List.of();
    }

    /** The words the machine with no hypervisor answers with. */
    @TextHolder
    final class VirtualWords {

        public static final TextKey NONE = TextKey.of("jsc.cli.virtual.none",
                "This machine cannot run virtual machines.");
        /** A guest the line named that the server does not hold. */
        public static final TextKey NO_SUCH = TextKey.of("jsc.cli.virtual.no_such",
                "There is no virtual machine named %s.");

        private VirtualWords() {
        }
    }
}
