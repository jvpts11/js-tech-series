/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.api.machine.ComputerBehaviour;
import dev.jstech.computers.api.machine.ComputerMemory;
import dev.jstech.computers.api.machine.Computers;
import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.machine.IComputerFiles;
import dev.jstech.computers.api.machine.IPrompt;
import dev.jstech.computers.api.machine.PaintPicture;
import dev.jstech.computers.api.web.IWebReply;
import dev.jstech.computers.api.web.WebAnswer;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.BehavingComputerBlockEntity;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.monitor.VideoMemory;
import dev.jstech.computers.operation.payload.DesktopBalloonPayload;
import dev.jstech.computers.operation.payload.desktop.DesktopListings;
import dev.jstech.computers.operation.payload.program.ProgramPrompt;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.MachineMemory;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.os.WrittenPaths;
import dev.jstech.computers.os.fs.PixImage;
import dev.jstech.computers.os.install.SetupGate;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.cli.DosPath;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A machine as another mod sees it (computers/docs/design/api.md): the public face over the host every screen and
 * payload of this mod works with. It holds nothing of its own, so each question is answered by the machine as it is.
 */
public final class OpenComputer implements IComputer {

    private final IOsHost host;
    private final IComputerTerminalHost terminal;
    private final BlockEntity block;

    private OpenComputer(final IOsHost host, final IComputerTerminalHost terminal, final BlockEntity block) {
        this.host = host;
        this.terminal = terminal;
        this.block = block;
    }

    /**
     * The computer {@code block} is, on the server; empty for anything else. In a rack it is the server its screen is
     * on now, and it stays that one: whoever keeps it goes on with the same server after the screen is turned.
     */
    public static Optional<IComputer> of(@Nullable final BlockEntity block) {
        if (block instanceof AbstractServerHostBlockEntity rack) {
            final int shown = rack.soleComputerSlot();
            return shown < 0 ? Optional.empty() : of(rack.unitHost(shown));
        }
        return block instanceof IOsHost host ? of(host) : Optional.empty();
    }

    /** The computer of that id at {@code block}, whichever server its screen is on; empty when it is not there. */
    public static Optional<IComputer> of(@Nullable final BlockEntity block, final NodeUuid node) {
        if (block instanceof AbstractServerHostBlockEntity rack) {
            return rack.computerSlots().stream().map(rack::unitHost).filter(unit -> node.equals(unit.nodeUuid()))
                    .findFirst().flatMap(OpenComputer::of);
        }
        return of(block).filter(computer -> computer.node().filter(node::equals).isPresent());
    }

    /** That host as a computer: a machine of its own, or a server's row of its rack. */
    public static Optional<IComputer> of(final IOsHost host) {
        final BlockEntity block = host.block();
        return block instanceof IComputerTerminalHost terminal && block.getLevel() instanceof ServerLevel
                ? Optional.of(new OpenComputer(host, terminal, block)) : Optional.empty();
    }

    @Override
    public IHostAddress address() {
        return host.hostAddress();
    }

    @Override
    public ServerLevel level() {
        // Only a machine in a server's level is ever made one of these.
        return (ServerLevel) block.getLevel();
    }

    @Override
    public String name() {
        return host.nodeUuid() == null ? host.customName()
                : NetworkEvents.machineName(host.customName(), host.machine(), host.nodeUuid());
    }

    @Override
    public Optional<NodeUuid> node() {
        return Optional.ofNullable(host.nodeUuid());
    }

    @Override
    public HostScope machine() {
        return host.machine();
    }

    @Override
    public Optional<Era> era() {
        return Optional.ofNullable(host.installedEra());
    }

    @Override
    public boolean running() {
        return !block.isRemoved() && host.isRunning();
    }

    @Override
    public boolean ready() {
        return running() && host.hasOs() && !host.needsPost() && !host.booting() && !host.goingDown()
                && !host.haltedAtPost() && !host.atStartupChoices() && !host.atBootMenu() && host.crashPage() == null;
    }

    @Override
    public Optional<OsDef> system() {
        return Optional.ofNullable(host.installedOs());
    }

    @Override
    public List<ResourceLocation> programs() {
        final List<ResourceLocation> found = new ArrayList<>();
        for (final ProgramSpec program : OsRegistry.programs()) {
            if (holds(program)) {
                found.add(program.id());
            }
        }
        return List.copyOf(found);
    }

    @Override
    public boolean hasProgram(final ResourceLocation program) {
        final ProgramSpec spec = OsRegistry.getProgram(program);
        return spec != null && holds(spec);
    }

    @Override
    public Optional<Text> install(final ResourceLocation program) {
        return setUp(program, false);
    }

    @Override
    public Optional<Text> remove(final ResourceLocation program) {
        return setUp(program, true);
    }

    @Override
    public ComputerMemory memory() {
        return host.asItself(() -> {
            final RamLedger ram = MachineMemory.ledgerOf(host);
            final VramLedger video = VideoMemory.of(level(), host).ledger();
            return new ComputerMemory(ram.totalMb(), Math.max(0, ram.freeMb()), inMb(video.totalKb()),
                    Math.max(0, inMb(video.freeKb())));
        });
    }

    @Override
    public List<IExpansionCardSpec> cards() {
        final ComputerBuild build = host.currentBuild();
        return build == null ? List.of() : List.copyOf(build.pcieCards());
    }

    @Override
    public <B extends ComputerBehaviour> Optional<B> behaviour(final Class<B> kind) {
        return host instanceof BehavingComputerBlockEntity own && kind.isInstance(own.behaviour())
                ? Optional.of(kind.cast(own.behaviour())) : Optional.empty();
    }

    @Override
    public Optional<NetworkUuid> network() {
        return Optional.ofNullable(host.networkUuid());
    }

    @Override
    public Optional<String> hostname() {
        return Optional.ofNullable(host.asItself(() -> NetworkStanding.of(host, block, level())))
                .map(here -> here.self().fqdn(level(), here.network()));
    }

    @Override
    public void ask(final String method, final String url, final List<String> headers, final String body,
                    final IWebReply reply) {
        host.asItself(() -> {
            new HttpService(host, block, level()).requestFor(answer -> {
                if (answer.answered()) {
                    reply.answered(new WebAnswer(answer.status(), answer.headers(), answer.body()));
                } else {
                    reply.refused(Text.literal(answer.error()));
                }
            }, method, url, body, headers, true);
            return null;
        });
    }

    @Override
    public IComputerFiles files() {
        return new OpenFiles(host, terminal, level());
    }

    @Override
    public IPrompt prompt(final ResourceLocation owner, @Nullable final ServerPlayer player) {
        return new ProgramPrompt(host, terminal, level(), owner, player, player == null ? null : player.getUUID());
    }

    @Override
    public IPrompt promptFor(final ResourceLocation owner, final UUID acting) {
        return new ProgramPrompt(host, terminal, level(), owner, null, acting);
    }

    @Override
    public boolean remoteAllowed() {
        return host.console() != null && host.console().settings().remoteAllowed();
    }

    @Override
    public List<ServerPlayer> players() {
        final IHostAddress at = address();
        return level().getServer().getPlayerList().getPlayers().stream()
                .filter(player -> Computers.isAt(player, at)).toList();
    }

    @Override
    public void announce(final Text from, final Text title, final Text body, @Nullable final ResourceLocation opens) {
        final DesktopBalloonPayload notice = new DesktopBalloonPayload(address(), title, body,
                opens == null ? "" : opens.toString(), DesktopBalloonPayload.NO_BATTERY, 0L, from, Text.EMPTY);
        players().forEach(player -> PacketDistributor.sendToPlayer(player, notice));
    }

    @Override
    public boolean hangWallpaper(final String path) {
        final DosPath.Location at = WrittenPaths.located(host.installedOs(), path);
        // A desktop reads its wallpaper from the system disk alone.
        if (host.console() == null || !WrittenPaths.onSystemDisk(at)
                || PaintPicture.read(files().read(path).content()).isEmpty()) {
            return false;
        }
        host.console().desktop().setWallpaper(PixImage.AS_WALLPAPER + at.storagePath());
        block.setChanged();
        players().forEach(player -> DesktopListings.tell(player, host));
        return true;
    }

    /** The host behind {@code computer}, for this mod's own code that is handed one. */
    public static IOsHost hostOf(final IComputer computer) {
        if (computer instanceof OpenComputer open) {
            return open.host;
        }
        throw new IllegalArgumentException("not a computer of this mod: " + computer);
    }

    /* Begins the setup that puts a program on the machine, or takes it off; why not, when it does not begin. */
    private Optional<Text> setUp(final ResourceLocation program, final boolean removing) {
        final ProgramSpec spec = OsRegistry.getProgram(program);
        final OsDef system = host.installedOs();
        if (spec == null || system == null || !ready()) {
            return Optional.of(SetupGate.CANNOT_HOLD.text());
        }
        return host.asItself(() -> SetupRunner.begin(host, level(), address(), spec, null, removing,
                system.packageManager()));
    }

    private boolean holds(final ProgramSpec program) {
        final ComputerConsoleState console = host.console();
        final OsDef os = host.installedOs();
        return os != null && (program.preinstalled() && program.platforms().contains(os.platform())
                || console != null && console.isInstalled(program.id().toString()));
    }

    private static int inMb(final long kb) {
        return (int) Math.min(Integer.MAX_VALUE, kb / VramLedger.KB_PER_MB);
    }
}
