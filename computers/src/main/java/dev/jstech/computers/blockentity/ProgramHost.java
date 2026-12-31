/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.gateway.GatewayManager;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.machine.CardComputing;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.MachineServices;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.machine.NetworkMessagingService;
import dev.jstech.computers.machine.NetworkReadService;
import dev.jstech.computers.machine.PlayerSystemBoot;
import dev.jstech.computers.machine.ServerTickDeadline;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.vm.program.IProgramParent;
import dev.jstech.computers.vm.program.Process;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.DoubleSupplier;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;

/**
 * The programs a machine is running and what they reach through it.
 *
 * <p>They live with the machine rather than with its system disk: they are what it is doing, not what it
 * has installed. A computer keeps one; a rack keeps one for each server in it, and runs it with the rack
 * addressing that server, so every server runs its own programs as a computer does.
 */
@TextHolder
final class ProgramHost {

    private final IOsHost machine;
    /** The same machine as a block, which is where it stands in the world. */
    private final BlockEntity block;
    private final MachinePrograms programs;
    /** How hard the machine works, its programs' share told each tick and anything else's beside it. */
    private final ComputerLoad load = new ComputerLoad();
    /** What the programs on this machine reach through it, kept here so a call finds it ready. */
    private final MachineServices services;
    /** The share of the machine's processors these programs run on: all of them, or a guest's virtual ones. */
    private final DoubleSupplier share;
    /** What the network holds of an item, as the programs' tick asks it; made once, not on every tick. */
    private final ToLongFunction<String> stockLookup = this::networkStock;
    /** Whether a program on another machine still waits, as the programs' tick asks it; made once, not per tick. */
    private final Predicate<IProgramParent.Remote> parentWaiting = this::remoteParentWaiting;
    /*
     * Whether a Gateway of this machine may have something waiting. It starts true, so a machine that loads after
     * a Gateway was spoken to still looks once; a Gateway sets it again whenever it is spoken to.
     */
    private boolean gatewayMail = true;

    /* Seven game days of a program never stopping, looked for once a minute rather than every tick. */
    private static final long FIVE_NINES_TICKS = 7L * 24_000L;
    private static final long UPTIME_CHECK_TICKS = 1_200L;
    private static final TextKey FELL = TextKey.of("jsc.program_host.fell", "%s stopped: %s");

    <M extends BlockEntity & IOsHost> ProgramHost(final M machine) {
        this(machine, () -> 1.0);
    }

    /** The programs a guest of {@code machine} runs, on {@code share} of the machine's processors. */
    <M extends BlockEntity & IOsHost> ProgramHost(final M machine, final DoubleSupplier share) {
        this.machine = machine;
        this.block = machine;
        this.programs = new MachinePrograms(this::tellRemoteParent, this.block::isRemoved);
        this.services = new MachineServices(machine, this.programs);
        this.share = share;
    }

    MachinePrograms programs() {
        return this.programs;
    }

    /** How hard the machine works. */
    ComputerLoad load() {
        return this.load;
    }

    MachineServices services() {
        return this.services;
    }

    /**
     * How much of that the network holds, for the programs watching it; for a watched file, the tick it last changed.
     *
     * <p>Off a network, everything reads as none: a watch on a machine with no cable simply never goes
     * off, which is the truthful answer and not an error.
     */
    long networkStock(final String item) {
        if (item.startsWith(Process.WATCHED_FILE)) {
            // A watched file reads as the tick it last changed in, -1 while it is not there.
            final FileService files = this.services.files();
            return files == null ? -1L : files.changedAt(item.substring(Process.WATCHED_FILE.length()));
        }
        final NetworkReadService network = this.services.network();
        return network == null ? 0L : network.stock(item);
    }

    /**
     * The prompt this machine's shell would show in shell window {@code session}, 0 for its own prompt, a run at a
     * time, in the colours the shell gives it: in the folder that window stands in.
     */
    CliLine shellPromptLine(final int session) {
        if (this.machine instanceof IComputerTerminalHost host
                && this.block.getLevel() instanceof ServerLevel server) {
            final ServerCliComputer shell = new ServerCliComputer(host, server);
            shell.useSession(session);
            return SshTerminal.standing(host, server, shell);
        }
        return CliLine.plain("");
    }

    /**
     * How many instructions this machine's processors are worth in one tick.
     *
     * <p>A machine with no build is worth nothing, which is the honest answer for one whose parts have
     * been taken out from under a running program.
     */
    int credits() {
        final ComputerBuild build = this.machine.currentBuild();
        if (build == null) {
            return 0;
        }
        long coreMegahertz = 0;
        for (final CpuSpec cpu : build.cpus()) {
            coreMegahertz += (long) cpu.cores() * cpu.freqMhz();
        }
        // A machine its heat slows runs its processors at that share of their clock; a guest has its own share of them.
        return MachinePrograms.creditsFor((long) (coreMegahertz * this.machine.heatClock() * this.share.getAsDouble()));
    }

    /**
     * Runs whatever programs the machine has, or stops them all if it is no longer up, and says whether they
     * ran at all: a machine that ran nothing has nothing new to tell anyone watching it.
     *
     * <p>A computer that has been switched off is not running programs, so they are told so and given their
     * chance to say goodbye rather than being left frozen for whenever it comes back on.
     */
    boolean tick() {
        // A machine running nothing still pays down what a Gateway spent on its behalf, tick by tick.
        if (this.programs.isEmpty() && this.programs.owed() == 0) {
            return false;
        }
        if (!this.machine.isRunning()) {
            this.programs.stopAll();
            this.machine.setChanged();
            return false;
        }
        // A system asking the player what to force quit for want of memory holds every program where it is meanwhile.
        if (this.machine.askingForMemory()) {
            return false;
        }
        /*
         * The server's clock, not this machine's worth, is what bounds the tick: a machine the server has
         * no time for this tick runs nothing and is first next tick.
         */
        final Level level = this.block.getLevel();
        final long deadline = level instanceof ServerLevel server
                ? ServerTickDeadline.shared().claim(server, this.block.getBlockPos())
                : Long.MAX_VALUE;
        final int credits = credits();
        this.programs.cardWorth(CardComputing.worth(this.machine.currentBuild(), this.machine.heatClock()));
        final int spent = this.programs.tick(credits, deadline, this.stockLookup, this.parentWaiting,
                PlayerSystemBoot.policy(this.machine));
        if (credits > 0) {
            this.load.report(spent / (double) credits);
        }
        if (level != null && level.getGameTime() % UPTIME_CHECK_TICKS == 0
                && this.programs.anyUpFor(level.getGameTime(), FIVE_NINES_TICKS)) {
            JscEvents.awardOperator(this.block, JscEvents.SIGMA_UPTIME);
        }
        return true;
    }

    /**
     * What the machine's terminals say of the programs that fell with nobody watching them since this was last asked.
     * One started at a terminal says it there and at no other, since the rest belong to whoever else types at them.
     * Each is written to the network's event log too, where the Event Viewer keeps it.
     */
    List<WireLine> falls() {
        final List<MachinePrograms.Fall> fallen = this.programs.takeFalls();
        if (fallen.isEmpty()) {
            return List.of();
        }
        final NetworkMessagingService messaging = this.services.messaging();
        final List<WireLine> lines = new ArrayList<>(fallen.size());
        for (final MachinePrograms.Fall fall : fallen) {
            final Text said = FELL.with(fall.name(), fall.why());
            if (!fall.atTerminal()) {
                lines.add(WireLine.of(new CliLine(said, CliStyle.ERROR)));
            }
            if (messaging != null) {
                messaging.log(EventLevel.ERROR, said.english());
            }
        }
        return lines;
    }

    /**
     * Hands the programs on this machine whatever the ComputerCraft computers said through its Gateways.
     *
     * <p>A message waits on the Gateway until this tick and no longer: whoever is listening hears it now,
     * and a machine where no program listens simply lets it go.
     */
    void hearGateways() {
        // Nothing was said to a Gateway of this machine since the last look, so there is nothing to find.
        if (!this.gatewayMail) {
            return;
        }
        this.gatewayMail = false;
        if (!(this.block.getLevel() instanceof ServerLevel server)) {
            return;
        }
        for (final NetworkGatewayBlockEntity gateway : GatewayManager.gatewaysOf(server, this.block)) {
            for (final NetworkGatewayBlockEntity.Message said : gateway.takeMessages()) {
                this.programs.deliverGatewayMessage(said.from(), said.text(), said.tick());
            }
        }
    }

    /** Says a Gateway linked to this machine has something waiting for its programs. */
    void gatewayMailWaits() {
        this.gatewayMail = true;
    }

    void save(final CompoundTag tag) {
        // What a Gateway spent on this machine's behalf is owed with or without a program running, as the tick has it.
        if (this.programs.isEmpty() && this.programs.owed() == 0) {
            return;
        }
        final CompoundTag sigma = new CompoundTag();
        this.programs.save(sigma);
        tag.put("Σ#", sigma);
    }

    void load(final CompoundTag tag) {
        if (tag.contains("Σ#")) {
            this.programs.load(tag.getCompound("Σ#"), this.block);
        }
    }

    /**
     * Whether the program on another machine that started one of this machine's programs is still there
     * to read what it left.
     *
     * <p>It is only asked about a program that has finished and was started from elsewhere, so an ordinary
     * tick never looks. A machine whose chunk is not loaded is not known to be gone: its programs come back
     * with it, so what was started for them is kept until it can be asked.
     */
    private boolean remoteParentWaiting(final IProgramParent.Remote parent) {
        if (!(this.block.getLevel() instanceof ServerLevel server)) {
            return false;
        }
        final BlockPos where = BlockPos.of(parent.machine());
        if (!server.isLoaded(where)) {
            return true;
        }
        return server.getBlockEntity(where) instanceof AbstractComputerBlockEntity machine
                && machine.nodeUuid() != null && parent.node().equals(machine.nodeUuid().value())
                && machine.programs().byId(parent.program()) != null;
    }

    /**
     * Tells the program on another machine that started one of this machine's programs that it has ended, so a
     * wait on it runs again at once. A machine that is not loaded is not told: its programs look again when they
     * come back.
     */
    private void tellRemoteParent(final IProgramParent.Remote parent, final int child) {
        if (!(this.block.getLevel() instanceof ServerLevel server)) {
            return;
        }
        final BlockPos where = BlockPos.of(parent.machine());
        if (server.isLoaded(where) && server.getBlockEntity(where) instanceof AbstractComputerBlockEntity machine
                && machine.nodeUuid() != null && parent.node().equals(machine.nodeUuid().value())) {
            machine.programs().tellEnded(parent.program(), child);
        }
    }
}
