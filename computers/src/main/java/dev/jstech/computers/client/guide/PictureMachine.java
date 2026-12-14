/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.guide;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.peripheral.PeripheralCableType;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.OptionalLong;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

/**
 * The computer a manual's pictures of a system's screens are drawn for: a machine of an era, with a board, a processor,
 * memory and a disk of that era, on a network, the systems asked for installed on its disk as an install lays them
 * down. The code that writes a real machine's boot log, boot menu or installer reads this one the same way, so the
 * pictures say what the screens say. It runs nothing and keeps nothing: what would change it changes nothing.
 */
final class PictureMachine implements IOsHost {

    private final Era era;
    private final OsDef system;
    private final String name;
    private final ItemStack[] disks;
    private final ComputerBuild build;
    private final int ramMb;
    private final boolean installed;
    /* The session of a machine just set up: its settings as they come, its name the one the picture gives it. */
    private final ComputerConsoleState console = new ComputerConsoleState();

    /* Two disks, as an example machine of any era has room for: the system's, and a second one for another. */
    private static final int DISKS = 2;
    /* The identities of the network the machine stands on, which only have to be there. */
    private static final NetworkUuid NETWORK = new NetworkUuid(new UUID(0L, 1L));
    private static final NodeUuid NODE = new NodeUuid(new UUID(0L, 2L));

    /**
     * A machine of {@code era} named {@code name}, running {@code system}, with {@code beside} installed too, each on
     * the disk an install would choose for it; {@code system} is not on its disks yet while {@code installed} is false,
     * as on a machine whose installer is running.
     */
    PictureMachine(final Era era, final OsDef system, final List<OsDef> beside, final String name,
                   final boolean installed) {
        this.era = era;
        this.system = system;
        this.name = name;
        this.installed = installed;
        this.console.setComputerName(name);
        final Parts parts = Parts.of(era);
        this.disks = new ItemStack[DISKS];
        Arrays.fill(this.disks, ItemStack.EMPTY);
        for (int slot = 0; slot < DISKS; slot++) {
            this.disks[slot] = new ItemStack(parts.disk().get());
        }
        final List<OsDef> systems = new ArrayList<>(beside);
        if (installed) {
            systems.add(system);
        }
        for (final OsDef os : systems) {
            OsDisks.installOs(DISKS, slot -> this.disks[slot], (stack, slot) -> this.disks[slot] = stack, os.id(),
                    -1);
        }
        final ItemStack ram = new ItemStack(parts.ram().get());
        final List<RamSpec> rams = new ArrayList<>();
        for (int module = 0; module < parts.ramModules(); module++) {
            rams.add(HardwareRegistry.ram(ram));
        }
        final List<DiskSpec> diskSpecs = new ArrayList<>();
        for (final ItemStack disk : this.disks) {
            diskSpecs.add(HardwareRegistry.disk(disk));
        }
        final MotherboardSpec board = HardwareRegistry.board(new ItemStack(parts.board().get()));
        final CpuSpec cpu = HardwareRegistry.cpu(new ItemStack(parts.cpu().get()));
        final PsuSpec psu = HardwareRegistry.psu(new ItemStack(parts.psu().get()));
        this.build = new ComputerBuild(board, List.of(cpu), List.of(), rams, psu, diskSpecs);
        this.ramMb = parts.ramMb();
    }

    /** How much memory the example machine of an era has, in megabytes. */
    static int ramMbOf(final Era era) {
        return Parts.of(era).ramMb();
    }

    @Override
    public boolean isRunning() {
        return true;
    }

    @Override
    public void setPowered(final boolean on) {
        // A picture's machine is always on.
    }

    @Override
    @Nullable
    public ResourceLocation bootedDesktopId() {
        return null;
    }

    @Override
    public void setBootedDesktopId(@Nullable final ResourceLocation id) {
        // Nothing it shows changes.
    }

    @Override
    public List<OpenWindow> openWindows() {
        return List.of();
    }

    @Override
    public void setOpenWindows(final List<OpenWindow> windows) {
        // Nothing it shows changes.
    }

    @Override
    public long ramBuffer() {
        return this.ramMb / RamLedger.MB_PER_BUFFER_ITEM;
    }

    @Override
    public int ramTotalMb() {
        return this.ramMb;
    }

    @Override
    public int maxCpuMhz() {
        return this.build.cpus().getFirst().freqMhz();
    }

    @Override
    public int totalVramMb() {
        return 0;
    }

    @Override
    public long systemDiskFreeMb() {
        final DiskSpec spec = HardwareRegistry.disk(this.disks[0]);
        return spec == null ? 0L : spec.capacityMb() - this.system.footprintMb();
    }

    @Override
    public int diskSlots() {
        return DISKS;
    }

    @Override
    public ItemStack diskInSlot(final int slot) {
        return slot >= 0 && slot < DISKS ? this.disks[slot] : ItemStack.EMPTY;
    }

    @Override
    public ItemStack systemDisk() {
        return OsDisks.systemDisk(DISKS, this::diskInSlot, -1);
    }

    @Override
    public int bootDiskSlot() {
        return -1;
    }

    @Override
    public void setBootDiskSlot(final int slot) {
        // Nothing it shows changes.
    }

    @Override
    public boolean formatDisk(final int slot) {
        return false;
    }

    @Override
    public boolean hasOs() {
        return this.installed;
    }

    @Override
    public ResourceLocation installedOsId() {
        return this.system.id();
    }

    @Override
    public OsDef installedOs() {
        return this.system;
    }

    @Override
    @Nullable
    public ResourceLocation installedDesktopId() {
        return null;
    }

    @Override
    @Nullable
    public ResourceLocation installedSpaceId() {
        return null;
    }

    @Override
    public boolean validateOsSession() {
        return true;
    }

    @Override
    public ComputerConsoleState console() {
        return this.console;
    }

    @Override
    public NodeUuid nodeUuid() {
        return NODE;
    }

    @Override
    public NetworkUuid networkUuid() {
        return NETWORK;
    }

    @Override
    public String customName() {
        return this.name;
    }

    @Override
    public void setCustomName(final String name) {
        // Nothing it shows changes.
    }

    @Override
    public int installedCpus() {
        return 1;
    }

    @Override
    public List<ItemStack> diskStacks() {
        return List.of(this.disks);
    }

    @Override
    public long systemDiskFreeWeight() {
        return OsDisks.systemDiskFreeWeight(this.systemDisk());
    }

    @Override
    public long reservedByOs() {
        return 0L;
    }

    @Override
    public void setChanged() {
        // Nothing it shows changes.
    }

    @Override
    public Era installedEra() {
        return this.era;
    }

    @Override
    public Era displayEra() {
        return this.era;
    }

    @Override
    public ComputerBuild currentBuild() {
        return this.build;
    }

    @Override
    public PeripheralCableType cableType() {
        return PeripheralCableType.COMPUTING;
    }

    @Override
    public List<Long> linkedEndpoints() {
        return List.of();
    }

    @Override
    public int ports(final PortKind kind) {
        return 0;
    }

    @Override
    public int portsInUse(final PortKind kind) {
        return 0;
    }

    @Override
    public boolean holdsPort(final long endpoint) {
        return false;
    }

    @Override
    public void onEndpointLinked(final long endpoint, final PortKind kind) {
        // A picture's machine has nothing plugged into it.
    }

    @Override
    public void onEndpointLinkedThrough(final long endpoint, final PortKind kind, final long hub) {
        // A picture's machine has nothing plugged into it.
    }

    @Override
    public int portsInUseThrough(final long hub) {
        return 0;
    }

    @Override
    public OptionalLong hubOf(final long endpoint) {
        return OptionalLong.empty();
    }

    @Override
    public void onEndpointUnlinked(final long endpoint) {
        // A picture's machine has nothing plugged into it.
    }

    @Override
    public boolean needsPost() {
        return false;
    }

    @Override
    public void setNeedsPost(final boolean needs) {
        // Nothing it shows changes.
    }

    @Override
    public int pendingInstallSlot() {
        return -1;
    }

    @Override
    public void setPendingInstallSlot(final int slot) {
        // Nothing it shows changes.
    }

    @Override
    public int defaultInstallSlot() {
        return OsDisks.defaultInstallSlot(DISKS, this::diskInSlot);
    }

    @Override
    public boolean installOs(final ResourceLocation osId, final int slot) {
        return false;
    }

    @Override
    public boolean installOs(final ResourceLocation osId) {
        return false;
    }

    /** The parts an example machine of an era is built of: its board, processor, memory, power supply and disks. */
    private record Parts(Supplier<? extends ItemLike> board, Supplier<? extends ItemLike> cpu,
                         Supplier<? extends ItemLike> ram, int ramModules, int ramMb,
                         Supplier<? extends ItemLike> psu, Supplier<? extends ItemLike> disk) {

        static Parts of(final Era era) {
            if (era == HardwareEra.VINTAGE) {
                return new Parts(HardwareItems.MOTHERBOARD_BABYAT_VINTAGE, HardwareItems.CPU_INTEGRA_486DX2,
                        HardwareItems.RAM_SIMM_4, 2, 8, HardwareItems.PSU_200, HardwareItems.DISK_TRENCH_20M);
            }
            if (era == HardwareEra.LEGACY) {
                return new Parts(HardwareItems.MOTHERBOARD_ATX_LEGACY_LGA775, HardwareItems.CPU_INTEGRA_PENTIX_4_540,
                        HardwareItems.RAM_DDR_512, 2, 1024, HardwareItems.PSU_350, HardwareItems.DISK_LINK_IDE_40G);
            }
            if (era == HardwareEra.TRANSITION) {
                // A processor of its own age, on the same board: the Legacy's is 32-bit, and Frames 7 needs x86-64.
                return new Parts(HardwareItems.MOTHERBOARD_ATX_LEGACY_LGA775,
                        HardwareItems.CPU_INTEGRA_CENTRO_2_DUO_E6600, HardwareItems.RAM_DDR2_1024, 2, 2048,
                        HardwareItems.PSU_350, HardwareItems.DISK_LINK_IDE_40G);
            }
            return new Parts(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150,
                    HardwareItems.CPU_INTEGRA_CENTRO_C5_4690K, ComputingModule.RAM_DDR3_8192, 2, 16384,
                    ComputingModule.PSU_650G, () -> ComputingModule.disk(StorageTier.SSD, DiskSize.TB_1));
        }
    }
}
