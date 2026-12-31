/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.MachineServices;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.os.FirmwareSettings;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.SharedGlass;
import dev.jstech.computers.os.boot.BootSequence;
import dev.jstech.computers.os.boot.DiskCheck;
import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.computers.os.crash.CrashPage;
import dev.jstech.computers.os.crash.CrashPages;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.OsInstallJob;
import dev.jstech.computers.os.player.SystemRun;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.operation.MemoryCopies;
import dev.jstech.computers.rack.NeverstopFacts;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.jstechseries.peripheral.PeripheralCableType;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.function.Supplier;

/**
 * One machine in a rack (or a Floor Server, which holds one at row 0), addressed as a host of its own. A rack answers
 * machine questions for the unit its monitor's channel is showing; this view pins every such call to {@code row}
 * instead, so a caller that must reach a specific node (the Cluster Manager putting a system on all of them) does
 * not have to touch the KVM. Stateless: it holds nothing but the block holding the machine and the row, and every
 * call runs through that block's own code path.
 */
public record RackUnitHost(AbstractServerHostBlockEntity rack, int row) implements IOsHost {

    @Override
    public boolean isRunning() {
        return rack.asUnit(row, rack::isRunning);
    }

    @Override
    public boolean firmwareMissing() {
        return rack.asUnit(row, rack::firmwareMissing);
    }

    @Override
    public HostScope machine() {
        return rack.asUnit(row, rack::machine);
    }

    @Override
    public void setPowered(final boolean on) {
        rack.asUnit(row, () -> {
            rack.setPowered(on);
            return null;
        });
    }

    @Override
    public void serviceUninstalled(final ResourceLocation program) {
        rack.serviceUninstalled(row, program);
    }

    @Override
    public int serviceLoadMb(final ProgramSpec service) {
        return rack.asUnit(row, () -> rack.serviceLoadMb(service));
    }

    @Override
    public boolean needsPost() {
        return rack.asUnit(row, rack::needsPost);
    }

    @Override
    public boolean haltedAtPost() {
        return rack.asUnit(row, rack::haltedAtPost);
    }

    @Override
    public void resumeFromHalt() {
        rack.asUnit(row, () -> {
            rack.resumeFromHalt();
            return null;
        });
    }

    @Override
    public boolean atFirmware() {
        return rack.asUnit(row, rack::atFirmware);
    }

    @Override
    public void standAtFirmware() {
        rack.asUnit(row, () -> {
            rack.standAtFirmware();
            return null;
        });
    }

    @Override
    public void bootPastFirmware() {
        rack.asUnit(row, () -> {
            rack.bootPastFirmware();
            return null;
        });
    }

    @Override
    @Nullable
    public SharedGlass glass(final MonitorSessionMenu.Phase screen) {
        return rack.asUnit(row, () -> rack.glass(screen));
    }

    @Override
    public FirmwareSettings firmwareSettings() {
        return rack.asUnit(row, rack::firmwareSettings);
    }

    @Override
    public void setFirmwareSettings(final FirmwareSettings settings) {
        rack.asUnit(row, () -> {
            rack.setFirmwareSettings(settings);
            return null;
        });
    }

    @Override
    public void setNeedsPost(final boolean value) {
        rack.asUnit(row, () -> {
            rack.setNeedsPost(value);
            return null;
        });
    }

    @Override
    public int pendingInstallSlot() {
        return rack.asUnit(row, rack::pendingInstallSlot);
    }

    @Override
    public void setPendingInstallSlot(final int slot) {
        rack.asUnit(row, () -> {
            rack.setPendingInstallSlot(slot);
            return null;
        });
    }

    @Override
    public boolean keepsInstalls() {
        return true;
    }

    @Override
    @Nullable
    public OsInstallJob installing() {
        return rack.asUnit(row, rack::installing);
    }

    @Override
    public void setInstalling(@Nullable final OsInstallJob job) {
        rack.asUnit(row, () -> {
            rack.setInstalling(job);
            return null;
        });
    }

    @Override
    @Nullable
    public InstallerFlow installer() {
        return rack.asUnit(row, rack::installer);
    }

    @Override
    public void setInstaller(@Nullable final InstallerFlow flow) {
        rack.asUnit(row, () -> {
            rack.setInstaller(flow);
            return null;
        });
    }

    @Override
    public boolean onScreen() {
        return rack.asUnit(row, rack::onScreen);
    }

    @Override
    public int postRemaining() {
        return rack.asUnit(row, rack::postRemaining);
    }

    @Override
    public boolean atBootMenu() {
        return rack.asUnit(row, rack::atBootMenu);
    }

    @Override
    public int menuRemaining() {
        return rack.asUnit(row, rack::menuRemaining);
    }

    @Override
    public void holdBootMenu() {
        rack.asUnit(row, () -> {
            rack.holdBootMenu();
            return null;
        });
    }

    @Override
    public void leaveBootMenu() {
        rack.asUnit(row, () -> {
            rack.leaveBootMenu();
            return null;
        });
    }

    @Override
    public void restartFromBootMenu() {
        rack.asUnit(row, () -> {
            rack.restartFromBootMenu();
            return null;
        });
    }

    @Override
    public boolean booting() {
        return rack.asUnit(row, rack::booting);
    }

    @Override
    public int bootRemaining() {
        return rack.asUnit(row, rack::bootRemaining);
    }

    @Override
    public int bootTotal() {
        return rack.asUnit(row, rack::bootTotal);
    }

    @Override
    public BootSequence bootSequence() {
        return rack.asUnit(row, rack::bootSequence);
    }

    @Override
    public DiskCheck diskCheck() {
        return rack.asUnit(row, rack::diskCheck);
    }

    @Override
    public boolean goingDown() {
        return rack.asUnit(row, rack::goingDown);
    }

    @Override
    public int downTotal() {
        return rack.asUnit(row, rack::downTotal);
    }

    @Override
    public int downRemaining() {
        return rack.asUnit(row, rack::downRemaining);
    }

    @Override
    public void systemCameUp() {
        rack.asUnit(row, () -> {
            rack.systemCameUp();
            return null;
        });
    }

    @Override
    @Nullable
    public CrashPage crashPage() {
        return rack.asUnit(row, rack::crashPage);
    }

    @Override
    public int crashRemaining() {
        return rack.asUnit(row, rack::crashRemaining);
    }

    @Override
    public boolean crashHeld() {
        return rack.asUnit(row, rack::crashHeld);
    }

    @Override
    public boolean crashEndsDark() {
        return rack.asUnit(row, rack::crashEndsDark);
    }

    @Override
    public void crashKey() {
        rack.asUnit(row, () -> {
            rack.crashKey();
            return null;
        });
    }

    @Override
    public boolean crash(final CrashCause cause, final CrashPages.Moment moment) {
        return rack.asUnit(row, () -> rack.crash(cause, moment));
    }

    @Override
    public boolean memoryShort(final String program, final int needMb) {
        return rack.asUnit(row, () -> rack.memoryShort(program, needMb));
    }

    @Override
    public boolean killsForMemory() {
        return rack.asUnit(row, rack::killsForMemory);
    }

    @Override
    public boolean askingForMemory() {
        return rack.asUnit(row, rack::askingForMemory);
    }

    @Override
    public void forceQuit(final List<String> tokens) {
        rack.asUnit(row, () -> {
            rack.forceQuit(tokens);
            return null;
        });
    }

    @Override
    public void weighMemory() {
        rack.asUnit(row, () -> {
            rack.weighMemory();
            return null;
        });
    }

    @Override
    public List<String> memoryLog() {
        return rack.asUnit(row, rack::memoryLog);
    }

    @Override
    @Nullable
    public MachinePrograms programs() {
        return rack.asUnit(row, rack::programs);
    }

    @Override
    @Nullable
    public MachineServices services() {
        return rack.asUnit(row, rack::services);
    }

    @Override
    @Nullable
    public SystemRun systemRun() {
        return rack.asUnit(row, rack::systemRun);
    }

    @Override
    public boolean runsPlayerSystems() {
        return true;
    }

    @Override
    public Optional<NeverstopFacts> neverstop() {
        return rack.neverstopFacts(row);
    }

    /*
     * NonStop OS runs on Pakard's Neverstop server alone, and that server runs nothing else, as the real pair was sold
     * (computers/docs/design/servers-and-racks.md).
     */
    @Override
    public boolean runsSystem(final OsDef os) {
        final RackChassis chassis = ServerItem.chassisOf(rack.getServers().getStackInSlot(row));
        final boolean neverstop = chassis != null && chassis.neverstop();
        if (neverstop != (os.platform() == Platform.NONSTOP)) {
            return false;
        }
        return IOsHost.super.runsSystem(os);
    }

    @Override
    public BlockEntity block() {
        return rack;
    }

    @Override
    public <T> T asItself(final Supplier<T> body) {
        return rack.asUnit(row, body);
    }

    @Override
    public <T> T asGuest(final GuestKey guest, final Supplier<T> body) {
        return rack.asUnit(row, () -> rack.asGuest(guest, body));
    }

    @Override
    public boolean openGuestConsole(final GuestKey guest, final ServerPlayer viewer, final int window,
                                    final IHostAddress at) {
        return rack.asUnit(row, () -> rack.openGuestConsole(guest, viewer, window, at));
    }

    @Override
    public int guestMemoryMb() {
        return rack.asUnit(row, rack::guestMemoryMb);
    }

    @Override
    @Nullable
    public String guestRoot() {
        return rack.asUnit(row, rack::guestRoot);
    }

    @Override
    public boolean shownOnItsMonitors() {
        return rack.shownRow() == row;
    }

    @Override
    public boolean serviceEnded(final ResourceLocation service) {
        return rack.asUnit(row, () -> rack.serviceEnded(service));
    }

    @Override
    public void endService(final ResourceLocation service) {
        rack.asUnit(row, () -> {
            rack.endService(service);
            return null;
        });
    }

    @Override
    public void startService(final ResourceLocation service) {
        rack.asUnit(row, () -> {
            rack.startService(service);
            return null;
        });
    }

    @Override
    @Nullable
    public ComputerBuild currentBuild() {
        return rack.asUnit(row, rack::currentBuild);
    }

    @Override
    public List<ItemStack> hardwareStacks() {
        return rack.asUnit(row, rack::hardwareStacks);
    }

    @Override
    public boolean hasBootableMedium() {
        return rack.asUnit(row, rack::hasBootableMedium);
    }

    @Override
    public void markChanged() {
        rack.setChanged();
    }

    @Override
    public void markUnsaved() {
        if (rack.getLevel() != null) {
            rack.getLevel().blockEntityChanged(rack.getBlockPos());
        }
    }

    @Override
    @Nullable
    public ResourceLocation bootedDesktopId() {
        return rack.asUnit(row, rack::bootedDesktopId);
    }

    @Override
    public void setBootedDesktopId(@Nullable final ResourceLocation id) {
        rack.asUnit(row, () -> {
            rack.setBootedDesktopId(id);
            return null;
        });
    }

    @Override
    public List<OpenWindow> openWindows() {
        return rack.asUnit(row, rack::openWindows);
    }

    @Override
    public void setOpenWindows(final List<OpenWindow> windows) {
        rack.asUnit(row, () -> {
            rack.setOpenWindows(windows);
            return null;
        });
    }

    @Override
    public int desktopWorkspace() {
        return rack.asUnit(row, rack::desktopWorkspace);
    }

    @Override
    public void setDesktopWorkspace(final int workspace) {
        rack.asUnit(row, () -> {
            rack.setDesktopWorkspace(workspace);
            return null;
        });
    }

    @Override
    public long ramBuffer() {
        return rack.asUnit(row, rack::ramBuffer);
    }

    /* Its own memory and what the rack's CXL pools lend it, as the rack counts them for its row. */
    @Override
    public int ramTotalMb() {
        return rack.asUnit(row, rack::ramTotalMb);
    }

    @Override
    public int maxCpuMhz() {
        return rack.asUnit(row, rack::maxCpuMhz);
    }

    @Override
    public int totalVramMb() {
        return rack.asUnit(row, rack::totalVramMb);
    }

    @Override
    public long systemDiskFreeMb() {
        return rack.asUnit(row, rack::systemDiskFreeMb);
    }

    @Override
    public int diskSlots() {
        return rack.asUnit(row, rack::diskSlots);
    }

    @Override
    public ItemStack diskInSlot(final int slot) {
        return rack.asUnit(row, () -> rack.diskInSlot(slot));
    }

    @Override
    public ItemStack systemDisk() {
        return rack.asUnit(row, rack::systemDisk);
    }

    @Override
    public int bootDiskSlot() {
        return rack.asUnit(row, rack::bootDiskSlot);
    }

    @Override
    public void setBootDiskSlot(final int slot) {
        rack.asUnit(row, () -> {
            rack.setBootDiskSlot(slot);
            return null;
        });
    }

    @Override
    public int defaultInstallSlot() {
        return rack.asUnit(row, rack::defaultInstallSlot);
    }

    @Override
    public boolean formatDisk(final int slot) {
        return rack.asUnit(row, () -> rack.formatDisk(slot));
    }

    @Override
    public boolean installOs(final ResourceLocation osId, final int preferredSlot) {
        return rack.asUnit(row, () -> rack.installOs(osId, preferredSlot));
    }

    @Override
    public boolean installOs(final ResourceLocation osId) {
        return rack.asUnit(row, () -> rack.installOs(osId));
    }

    @Override
    public boolean hasOs() {
        return rack.asUnit(row, rack::hasOs);
    }

    @Override
    @Nullable
    public ResourceLocation installedOsId() {
        return rack.asUnit(row, rack::installedOsId);
    }

    @Override
    @Nullable
    public OsDef installedOs() {
        return rack.asUnit(row, rack::installedOs);
    }

    @Override
    @Nullable
    public ResourceLocation installedDesktopId() {
        return rack.asUnit(row, rack::installedDesktopId);
    }

    @Override
    @Nullable
    public ResourceLocation installedSpaceId() {
        return rack.asUnit(row, rack::installedSpaceId);
    }

    @Override
    public boolean validateOsSession() {
        return rack.asUnit(row, rack::validateOsSession);
    }

    @Override
    public ComputerConsoleState console() {
        return rack.asUnit(row, rack::console);
    }

    @Override
    public NodeUuid nodeUuid() {
        return rack.asUnit(row, rack::nodeUuid);
    }

    @Override
    @Nullable
    public NetworkUuid networkUuid() {
        return rack.asUnit(row, rack::networkUuid);
    }

    @Override
    public int lockCopiesMb() {
        return rack.getLevel() instanceof ServerLevel level ? MemoryCopies.mbOn(level, networkUuid(), nodeUuid()) : 0;
    }

    @Override
    public boolean networkAttached() {
        // The rack answers for its units on both sides, so a mounted server's desktop reads its own link.
        return rack.asUnit(row, rack::networkAttached);
    }

    /** The rack's UPS, which carries every machine in it. */
    @Override
    public UpsReading upsReading() {
        return rack.upsReading();
    }

    @Override
    public Text upsName() {
        return rack.upsName();
    }

    @Override
    public ItemStack psuStack() {
        return rack.asUnit(row, rack::psuStack);
    }

    /** The cabinet's heat, which every machine in it shares: a server has no cooling of its own. */
    @Override
    public double heatClock() {
        return rack.heatClock();
    }

    @Override
    public ThermalState thermal() {
        return rack.thermal();
    }

    @Override
    public String customName() {
        return rack.asUnit(row, rack::customName);
    }

    @Override
    public void setCustomName(final String name) {
        rack.asUnit(row, () -> {
            rack.setCustomName(name);
            return null;
        });
    }

    @Override
    public int installedCpus() {
        return rack.asUnit(row, rack::installedCpus);
    }

    @Override
    public List<ItemStack> diskStacks() {
        return rack.asUnit(row, rack::diskStacks);
    }

    @Override
    public long systemDiskFreeWeight() {
        return rack.asUnit(row, rack::systemDiskFreeWeight);
    }

    @Override
    public long reservedByOs() {
        return rack.asUnit(row, rack::reservedByOs);
    }

    @Override
    public long upTicks(final long now) {
        return rack.upTicks(row, now);
    }

    @Override
    public void setChanged() {
        rack.setChanged();
    }

    /* What the server in this bay stores changed: the network's index reads the bay again. */
    @Override
    public void storageChanged() {
        rack.markStorageChanged(row);
        rack.setChanged();
    }

    @Override
    @Nullable
    public Era installedEra() {
        return rack.asUnit(row, rack::installedEra);
    }

    @Override
    @Nullable
    public Era displayEra() {
        return rack.asUnit(row, rack::displayEra);
    }

    @Override
    @Nullable
    public PatternWorkbench studio() {
        return rack.asUnit(row, rack::studio);
    }

    // Peripheral links belong to the rack as a whole: every unit shares the cabinet's readers and monitors.

    @Override
    public PeripheralCableType cableType() {
        return rack.cableType();
    }

    @Override
    public List<Long> linkedEndpoints() {
        return rack.linkedEndpoints();
    }

    @Override
    public List<Long> enabledEndpoints() {
        return rack.enabledEndpoints();
    }

    @Override
    public PortKind kindOf(final long endpointPos) {
        return rack.kindOf(endpointPos);
    }

    @Override
    public boolean isDisabled(final long endpointPos) {
        return rack.isDisabled(endpointPos);
    }

    @Override
    public boolean setDisabled(final long endpointPos, final boolean disabled) {
        return rack.setDisabled(endpointPos, disabled);
    }

    @Override
    public int ports(final PortKind kind) {
        return rack.asUnit(row, () -> rack.ports(kind));
    }

    @Override
    public int portsInUse(final PortKind kind) {
        return rack.portsInUse(kind);
    }

    @Override
    public boolean holdsPort(final long endpointPos) {
        return rack.holdsPort(endpointPos);
    }

    @Override
    public void onEndpointLinked(final long endpointPos, final PortKind kind) {
        rack.onEndpointLinked(endpointPos, kind);
    }

    @Override
    public void onEndpointLinkedThrough(final long endpointPos, final PortKind kind, final long hubPos) {
        rack.onEndpointLinkedThrough(endpointPos, kind, hubPos);
    }

    @Override
    public int portsInUseThrough(final long hubPos) {
        return rack.portsInUseThrough(hubPos);
    }

    @Override
    public OptionalLong hubOf(final long endpointPos) {
        return rack.hubOf(endpointPos);
    }

    @Override
    public void onEndpointUnlinked(final long endpointPos) {
        rack.onEndpointUnlinked(endpointPos);
    }

    @Override
    public Set<Long> occupiedPositions(final long ownerPos) {
        return rack.occupiedPositions(ownerPos);
    }
}
