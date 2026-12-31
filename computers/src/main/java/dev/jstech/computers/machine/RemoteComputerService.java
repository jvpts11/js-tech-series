/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.ClusterManagementComputerBlockEntity;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.MiningComputerBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetTools;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.PortRoutes;
import dev.jstech.computers.operation.payload.program.DesktopShellPayloads;
import dev.jstech.computers.operation.payload.program.SshProgram;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.cli.SecureRun;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.rack.SeatedComputers;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.remote.ShellSessions;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.vm.program.IProgramParent;
import dev.jstech.computers.vm.program.ProgramPriority;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The other computers of a machine's network, as what runs on the machine reaches them.
 *
 * <p>A program there can be started, a line run at that computer's prompt, a line sent to one of its programs, and its
 * programs listed. Everything runs on the other computer, out of its own budget and under its own name; whether it
 * takes any of this at all is the other computer's to say.
 */
@TextHolder
public final class RemoteComputerService {

    private final IComputerTerminalHost terminal;
    private final ServerLevel level;

    private static final TextKey NO_SESSION =
            TextKey.of("jsc.service.remote.no_session", "this terminal keeps no session");
    private static final TextKey NO_TERMINAL = TextKey.of("jsc.service.remote.no_terminal",
            "%s: takes the whole screen, and a line run over ssh has none: open a session first");
    private static final TextKey GONE =
            TextKey.of("jsc.service.remote.gone", "Connection to %s closed by remote host.");
    private static final TextKey HOST_NOT_FOUND =
            TextKey.of("jsc.service.remote.host_not_found", "%s: host not found on this network");
    private static final TextKey NOT_RESOLVED = TextKey.of("jsc.service.remote.not_resolved",
            "Could not resolve hostname %s: Name or service not known");
    private static final TextKey AMBIGUOUS = TextKey.of("jsc.service.remote.ambiguous",
            "%s matches %s machines (%s) - use the host name or node id");
    private static final TextKey POWERED_OFF =
            TextKey.of("jsc.service.remote.powered_off", "connect to host %s: machine is powered off");
    private static final TextKey REFUSED = TextKey.of("jsc.service.remote.refused",
            "connect to host %s port 22: Connection refused");
    private static final TextKey TIMED_OUT = TextKey.of("jsc.service.remote.timed_out",
            "connect to host %s port 22: Connection timed out");
    private static final TextKey CONNECTED =
            TextKey.of("jsc.service.remote.connected", "Connected to %s. Type exit to return.");
    private static final TextKey NOT_CONNECTED = TextKey.of("jsc.service.remote.not_connected",
            "not connected - close the window to leave this terminal");
    private static final TextKey CLOSED = TextKey.of("jsc.service.remote.closed", "Connection closed.");
    private static final TextKey ZONE_CONNECTED = TextKey.of("jsc.service.remote.zone_connected",
            "[Connected to zone '%s' pts/1] Type exit to return.");
    private static final TextKey NO_SUCH_ZONE = TextKey.of("jsc.service.remote.no_such_zone", "zone '%s' unknown");
    private static final TextKey ZONE_NOT_RUNNING = TextKey.of("jsc.service.remote.zone_not_running",
            "login allowed only to running zones (%s is '%s')");

    /** The commands that open and close a session, whose names its messages begin with. */
    private static final String SSH = "ssh";
    private static final String ZLOGIN = "zlogin";
    /** The share a remote session's drives are seen under: a Frames' Disk C, and a Unix's homes. */
    public static final String SESSION_DRIVE_DOS = "C";
    public static final String SESSION_DRIVE_UNIX = "home";
    private static final String EXIT = "exit";
    /* The ports a computer's firewall lets a remote shell and its shared folders through by: Frames' and a Unix's. */
    private static final int SSH_PORT = 22;
    private static final int SMB_PORT = 445;
    private static final int NFS_PORT = 2_049;

    /*
     * What kind of computer a machine is. The list of machines travels on as words (to the prompt's host list and
     * to a Gateway's caller), so there these are handed over in English, the machine's language.
     */
    private static final TextKey TYPE_MAINFRAME = TextKey.of("jsc.service.remote.type.mainframe", "Mainframe");
    private static final TextKey TYPE_COMPUTER = TextKey.of("jsc.service.remote.type.computer", "Computer");
    private static final TextKey TYPE_CRAFTING =
            TextKey.of("jsc.service.remote.type.crafting", "Crafting Computer");
    private static final TextKey TYPE_PERSONAL =
            TextKey.of("jsc.service.remote.type.personal", "Personal Computer");
    private static final TextKey TYPE_CLUSTER =
            TextKey.of("jsc.service.remote.type.cluster", "Cluster Management Computer");
    private static final TextKey TYPE_WAN_GATEWAY =
            TextKey.of("jsc.service.remote.type.wan_gateway", "WAN Gateway Computer");
    private static final TextKey TYPE_MINING = TextKey.of("jsc.service.remote.type.mining", "Mining Computer");
    private static final TextKey TYPE_SERVER = TextKey.of("jsc.service.remote.type.server", "Server");

    public RemoteComputerService(final IComputerTerminalHost terminal, final ServerLevel level) {
        this.terminal = terminal;
        this.level = level;
    }

    /**
     * Whether {@code machine} lets the other computers of its network work on it, which is the setting that has its
     * remote services listen ({@code config remote off} stops them all): a remote shell, a playbook, Remote Control.
     * A machine that keeps no settings has nothing to refuse with.
     */
    public static boolean letsOthersIn(final IComputerTerminalHost machine) {
        return machine.console() == null || machine.console().settings().remoteAllowed();
    }

    /**
     * Every other computer of this network, by host name, as it is now: each machine, each server of a rack or a
     * cabinet on its own whichever of them its monitor shows, and each running guest of either. The asking computer
     * is left out, since you cannot reach the terminal you are already sitting at; the other servers of its own rack
     * are not.
     *
     * <p>What is asked of one is asked through {@link NetworkHosts.Host#osHost()} or a shell of its own, so a server
     * answers for its own disks and programs.
     */
    public Map<String, NetworkHosts.Host> computers() {
        final Map<String, NetworkHosts.Host> out = new LinkedHashMap<>();
        final NetworkUuid network = this.terminal.networkUuid();
        if (network == null) {
            return out;
        }
        for (final NetworkHosts.Host host : HostIndex.hostsOf(this.level, network)) {
            if (!isSelf(host) && host.block() instanceof IComputerTerminalHost) {
                // A duplicate host name keeps the first computer found, the way a name collision would.
                out.putIfAbsent(host.hostname(), host);
            }
        }
        return out;
    }

    /**
     * The same as the blocks they stand in, by the name each block answers to: a rack once, under the server its
     * monitor shows, and none of the servers beside the asking one. For what only a block matters to; anything asked
     * of a computer itself goes through {@link #computers()}.
     */
    public Map<String, BlockEntity> machines() {
        final Map<String, BlockEntity> out = new LinkedHashMap<>();
        final NetworkUuid network = this.terminal.networkUuid();
        if (network == null) {
            return out;
        }
        final BlockEntity self = (BlockEntity) this.terminal;
        for (final BlockEntity candidate : on(this.level, network)) {
            if (candidate == self || !(candidate instanceof IComputerTerminalHost host)) {
                continue;
            }
            // A duplicate host name keeps the first machine found, the way a name collision would.
            out.putIfAbsent(host.hostname(), candidate);
        }
        return out;
    }

    /**
     * Every loaded machine of {@code network} that answers by a hostname: its Mainframe, its personal computers and
     * mining rigs, and the blocks holding its servers, each once, with no name set aside even when two share one (which
     * is how the network's DNS sees a name conflict).
     */
    public static List<BlockEntity> on(final ServerLevel level, final NetworkUuid network) {
        return gather(level, network, null);
    }

    /**
     * Every loaded computer of {@code network} that holds an address and a hostname
     * (computers/docs/design/internet.md): those {@link #on} lists, and beside them the Crafting Computers, the Cluster
     * Management Computer, the WAN Gateway Computers and the Subframes, which run a system too. What the network's DNS,
     * its addresses and its name conflicts are made of.
     */
    public static List<BlockEntity> addressed(final ServerLevel level, final NetworkUuid network) {
        final List<BlockEntity> managers = new ArrayList<>();
        final List<BlockEntity> out = gather(level, network, managers);
        for (final NetworkSystem.CraftingComputerNode cc : NetworkSystem.get(level).craftingComputersOf(network)) {
            final BlockEntity be = Loaded.blockEntity(level, BlockPos.of(cc.pos()));
            if (be instanceof CraftingComputerBlockEntity) {
                out.add(be);
            }
        }
        out.addAll(managers);
        // A Subframe runs a system and stands on the network as any computer does, whatever it lends to its Mainframe.
        out.addAll(NetworkLenders.on(network));
        return out;
    }

    /** Every machine another computer could reach, with what each is and whether it is on. */
    public List<ICliComputer.RemoteHost> hosts() {
        final List<ICliComputer.RemoteHost> hosts = new ArrayList<>();
        final NetworkUuid network = this.terminal.networkUuid();
        this.computers().forEach((hostname, host) -> {
            final OsDef os = host.osHost().map(IOsHost::installedOs).orElse(null);
            hosts.add(new ICliComputer.RemoteHost(hostname, nameOf(host), nodeIdOf(host),
                    os == null ? "" : os.displayName(), typeOf(host.block()).english(), host.running(),
                    host.address(this.level, network).ipv4().toString()));
        });
        return hosts;
    }

    /**
     * The computers a typed name picks out, by host name. A host name, the name its owner gave it and the head of its
     * node id all address a computer; a system name works too, but only while it picks out exactly one, since two
     * Debian servers make "debian" ambiguous, and saying so is more useful than guessing.
     */
    public Map<String, NetworkHosts.Host> computersNamed(final String wanted) {
        final String needle = wanted == null ? "" : wanted.trim().toLowerCase(Locale.ROOT);
        final Map<String, NetworkHosts.Host> matches = new LinkedHashMap<>();
        final NetworkUuid network = this.terminal.networkUuid();
        if (needle.isEmpty() || network == null) {
            return matches;
        }
        this.computers().forEach((hostname, host) -> {
            final OsDef os = host.osHost().map(IOsHost::installedOs).orElse(null);
            // Its full name and its address pick it out too, as they would for a real ssh.
            final boolean hit = hostname.equalsIgnoreCase(needle)
                    || nameOf(host).equalsIgnoreCase(needle)
                    || nodeIdOf(host).equalsIgnoreCase(needle)
                    || host.fqdn(this.level, network).equalsIgnoreCase(needle)
                    || host.address(this.level, network).ipv4().toString().equals(needle)
                    || (os != null && (os.displayName().equalsIgnoreCase(needle)
                            || os.id().getPath().equalsIgnoreCase(needle)));
            if (hit) {
                matches.put(hostname, host);
            }
        });
        return matches;
    }

    /** The blocks the computers a typed name picks out stand in, by host name: see {@link #computersNamed}. */
    public Map<String, BlockEntity> matching(final String wanted) {
        final Map<String, BlockEntity> blocks = new LinkedHashMap<>();
        this.computersNamed(wanted).forEach((hostname, host) -> blocks.put(hostname, host.block()));
        return blocks;
    }

    /** The one computer of the network that name picks out; null when none or several do. */
    @Nullable
    public NetworkHosts.Host computer(final String name) {
        final Map<String, NetworkHosts.Host> matches = this.computersNamed(name);
        return matches.size() == 1 ? matches.values().iterator().next() : null;
    }

    /**
     * Does {@code work} at the shell of {@code host}, one of {@link #computers()}, run as that computer; null when it
     * has no shell, and when the work answers nothing.
     */
    @Nullable
    public <T> T within(final NetworkHosts.Host host, final Function<ServerCliComputer, T> work) {
        return host.inShell(this.level, work).orElse(null);
    }

    /**
     * The one computer of the network that host name picks out, as its own shell; null when none or several do, and
     * for a server its rack does not show or a guest, which are reached through {@link #computer} alone.
     */
    @Nullable
    public ServerCliComputer find(final String host) {
        final NetworkHosts.Host found = this.computer(host);
        if (found == null || found.guest() != null
                || found.block() instanceof IServerHost rack && rack.shownRow() != found.slot()) {
            return null;
        }
        return new ServerCliComputer((IComputerTerminalHost) found.block(), this.level);
    }

    /**
     * Opens a session on another machine: from here on the window's commands run there until it is closed.
     *
     * <p>Being on the same network is what grants access, past the firewall at each end; on a federated one it is that
     * network's leave to call its computers. Authentication arrives with the security module.
     */
    public ICliComputer.OpResult connect(final String hostname) {
        final ComputerConsoleState console = this.terminal.console();
        if (console == null) {
            return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with(SSH, NO_SESSION));
        }
        final Reached reached = this.reachable(hostname);
        if (reached.session() == null) {
            return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with(SSH, reached.refusal()));
        }
        final SshTerminal.Session session = reached.session();
        console.setSshTarget(((BlockEntity) session.terminal()).getBlockPos().asLong(), session.slot(),
                session.guest(), reached.across());
        // The far computer lists the session from the moment it lets it in, before anything is typed in it.
        ShellSessions.seen(this.terminal);
        this.freshFar();
        this.loggedIn(session);
        return ICliComputer.OpResult.ok(CONNECTED.with(hostname));
    }

    /**
     * Runs one line on the computer {@code hostname} names, in a login of its own there that ends with it; a session
     * open at this terminal, on that computer or another, is left as it was. A program the line starts goes on there,
     * and this terminal has it in front; one that wants the whole screen has none to draw on.
     *
     * @param width how many columns this terminal has
     */
    public SecureRun run(final String hostname, final String line, final int width) {
        final Reached reached = this.reachable(hostname);
        if (reached.session() == null) {
            return SecureRun.refused(CliTexts.SAID_BY.with(SSH, reached.refusal()));
        }
        final SshTerminal.Session met = reached.session();
        // A terminal there apart from the one a session of this same computer would have.
        final SshTerminal.Session login = new SshTerminal.Session(met.terminal(), met.slot(), met.guest(),
                Objects.hash(SSH, AtTerminal.now(), ((BlockEntity) this.terminal).getBlockPos().asLong()) | 1);
        SshTerminal.freshAt(login);
        final ServerCliComputer far = login.shell(this.level);
        final int before = SshProgram.inFront(login, far);
        final CliShell.Response ran = login.run(() -> CliCommands.shellFor(far, width).run(line, far));
        final int status = login.run(far::exitStatus);
        final List<CliLine> lines = new ArrayList<>(ran.lines());
        if (ran.handOver() != null && !CliShell.HandOver.CLOSE.equals(ran.handOver().editor())) {
            lines.add(new CliLine(NO_TERMINAL.with(line), CliStyle.ERROR));
        }
        final ITtyProcess left = ran.started() != null ? ran.started() : SshProgram.startedBy(login, far, before);
        if (far.rebootRequested() || far.firmwareRebootRequested()) {
            DesktopShellPayloads.startOver(login, this.level.getGameTime());
            lines.add(new CliLine(GONE.with(hostname), CliStyle.DIM));
        } else if (left == null) {
            SshTerminal.freshAt(login);
        }
        return new SecureRun(lines, left, status);
    }

    /**
     * What a remote shell from this computer to the one {@code hostname} names reaches, or why it reaches nothing: a
     * computer of its network by any of its names, or one of a federated network by its full name or its address.
     */
    public Reached reachable(final String hostname) {
        // Any computer of the network by its hostname: a machine, one server of a rack, or a guest inside either.
        final NetworkUuid network = this.terminal.networkUuid();
        NetworkHosts.Host host = network == null ? null
                : HostIndex.hostnameOf(this.level, network, hostname.trim()).orElse(null);
        if (host == null || !(host.block() instanceof IComputerTerminalHost)) {
            final Map<String, NetworkHosts.Host> matches = this.computersNamed(hostname);
            if (matches.isEmpty()) {
                return this.across(hostname.trim());
            }
            if (matches.size() > 1) {
                return Reached.refused(AMBIGUOUS.with(hostname, matches.size(), String.join(", ", matches.keySet())));
            }
            host = matches.values().iterator().next();
        }
        final SshTerminal.Session session = new SshTerminal.Session((IComputerTerminalHost) host.block(),
                host.slot(), host.guest());
        // A computer reaches itself whatever its firewall says, as its loopback always lets through.
        final boolean kept = session.alive() && !isSelf(host) && !firewallsLet(host, SSH_PORT);
        return kept ? Reached.refused(TIMED_OUT.with(hostname)) : answering(session, null, hostname);
    }

    /* The far computer writes down who came in, as its ssh server does. */
    private void loggedIn(final SshTerminal.Session session) {
        final String from = this.terminal.hostname();
        session.run(() -> {
            if (session.terminal() instanceof IOsHost far) {
                MachineJournals.login(far, from);
            }
            return null;
        });
    }

    /* The far end of the session open here has a clean terminal for it, as a login begins and as it ends. */
    private void freshFar() {
        final SshTerminal.Session reached = SshTerminal.reached(this.terminal, this.level);
        if (reached != null) {
            SshTerminal.freshAt(reached);
        }
    }

    /*
     * The computer {@code target} names on a federated network, found as a packet to its port 22 would be: that
     * network has to let this one call its computers, and its gateway to send the port on where IPv6 does not reach.
     */
    private Reached across(final String target) {
        final NetworkHosts.Host self = NetTools.self(this.terminal).flatMap(NetTools::hostOf).orElse(null);
        final NetworkUuid network = this.terminal.networkUuid();
        if (self == null || network == null) {
            return Reached.refused(HOST_NOT_FOUND.with(target));
        }
        final PortRoutes.Found found = PortRoutes.route(this.level, network, self, false, target, SSH_PORT,
                PortProtocol.TCP);
        if (found.route() == null) {
            // No such name anywhere is one thing, and a computer this one is not let at another: each says which.
            return Reached.refused(!found.unknown() && found.refusal() != null ? found.refusal()
                    : (target.indexOf('.') < 0 ? HOST_NOT_FOUND : NOT_RESOLVED).with(target));
        }
        final PortRoutes.Route route = found.route();
        if (!(route.host().block() instanceof IComputerTerminalHost there)) {
            return Reached.refused(REFUSED.with(target));
        }
        return answering(new SshTerminal.Session(there, route.host().slot(), route.host().guest()),
                route.network().equals(network) ? null : route.network(), target);
    }

    /* {@code session}, or why the computer it would reach does not answer: it is off, or lets nobody in. */
    private static Reached answering(final SshTerminal.Session session, @Nullable final NetworkUuid across,
                                     final String hostname) {
        if (!session.alive()) {
            return Reached.refused(POWERED_OFF.with(hostname));
        }
        return session.letIn() ? new Reached(session, across, null) : Reached.refused(REFUSED.with(hostname));
    }

    /**
     * What came of looking for a computer to open a shell on.
     *
     * @param session what the shell reaches, null when it reaches nothing
     * @param across  the federated network the computer is on, null for one of this computer's own
     * @param refusal why it reaches nothing, null when it does
     */
    public record Reached(@Nullable SshTerminal.Session session, @Nullable NetworkUuid across,
                          @Nullable Text refusal) {

        static Reached refused(final Text why) {
            return new Reached(null, null, why);
        }
    }

    /**
     * {@code host}, one of {@link #computers()}, as a remote shell from this computer reaches it, for what works other
     * computers over one with nobody typing, as a playbook does; null when it is off, a firewall between keeps the
     * shell out, or it lets nobody in.
     */
    @Nullable
    public SshTerminal.Session reach(final NetworkHosts.Host host) {
        if (!(host.block() instanceof IComputerTerminalHost there) || !firewallsLet(host, SSH_PORT)) {
            return null;
        }
        final SshTerminal.Session reached = new SshTerminal.Session(there, host.slot(), host.guest());
        return reached.alive() && reached.letIn() ? reached : null;
    }

    /**
     * Opens a shell inside this machine's running zone {@code name}: from here on the window's commands run in the zone
     * until it is closed, as Solaris' zlogin does.
     */
    public ICliComputer.OpResult zoneLogin(final String name) {
        final ComputerConsoleState console = this.terminal.console();
        if (console == null || !(this.terminal instanceof IOsHost machine)) {
            return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with(ZLOGIN, NO_SESSION));
        }
        final ZoneDef zone = Zones.find(Zones.of(machine), name.trim());
        if (zone == null) {
            return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with(ZLOGIN, NO_SUCH_ZONE.with(name.trim())));
        }
        if (zone.state() != ZoneDef.State.RUNNING) {
            return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with(ZLOGIN, ZONE_NOT_RUNNING.with(zone.name(),
                    zone.state().serializedName())));
        }
        // A server in a rack logs into its own zone: the session keeps which server of the rack it is.
        final int slot = this.terminal instanceof IServerHost rack ? rack.soleComputerSlot() : -1;
        console.setSshTarget(((BlockEntity) this.terminal).getBlockPos().asLong(), slot, GuestKey.zone(zone.number()));
        this.freshFar();
        return ICliComputer.OpResult.ok(ZONE_CONNECTED.with(zone.name()));
    }

    /** Closes the session and returns to the local machine; fails when there is none open. */
    public ICliComputer.OpResult disconnect() {
        final ComputerConsoleState console = this.terminal.console();
        if (console == null || console.sshTarget() == null) {
            return ICliComputer.OpResult.fail(CliTexts.SAID_BY.with(EXIT, NOT_CONNECTED));
        }
        this.freshFar();
        console.setSshTarget(null);
        return ICliComputer.OpResult.ok(CLOSED);
    }

    /**
     * The name of the machine this session is connected to, or {@code ""} when there is none.
     *
     * <p>The machine at the other end names itself, so nothing is built here to ask it.
     */
    public String session() {
        final SshTerminal.Session reached = SshTerminal.reached(this.terminal, this.level);
        return reached == null ? "" : reached.hostname();
    }

    /**
     * Every folder the other running computers of the network share, by host name; one whose firewall keeps its
     * shares from this computer is not among them, as a real one's are not seen.
     *
     * <p>Each computer answers for itself, both whether it is on and what it shares, so walking the network builds
     * nothing at all.
     */
    public List<ICliComputer.NetworkShare> networkShares() {
        final List<ICliComputer.NetworkShare> out = new ArrayList<>();
        this.computers().forEach((hostname, host) -> {
            if (!host.running()) {
                return;
            }
            final List<ICliComputer.ShareInfo> shares = host.osHost().map(machine -> machine.asItself(() ->
                    MachineConfigService.sharesOf((IComputerTerminalHost) host.block()))).orElse(List.of());
            if (shares.isEmpty() || !this.sharesReach(host)) {
                return;
            }
            for (final ICliComputer.ShareInfo share : shares) {
                out.add(new ICliComputer.NetworkShare(hostname, share));
            }
        });
        out.addAll(sessionDrives());
        return out;
    }

    /*
     * The disks of the computers a remote session with drives on comes from, and of the one a File transfer from
     * here reaches, which this computer sees as shares for as long as the session lasts
     * (computers/docs/design/programs.md): Disk C of a Frames as C, a Unix's homes as home, read and written.
     */
    private List<ICliComputer.NetworkShare> sessionDrives() {
        if (!(this.terminal instanceof AbstractComputerBlockEntity self)) {
            return List.of();
        }
        final List<ICliComputer.NetworkShare> out = new ArrayList<>();
        for (final IHostAddress seen : RemoteSessions.disksSeenBy(Hosts.addressOf(self))) {
            if (Hosts.at(this.level, seen) instanceof IComputerTerminalHost other && other.computerRunning()) {
                final boolean dos = new ServerCliComputer(other, this.level).shellFamily() == ShellFamily.DOS;
                out.add(new ICliComputer.NetworkShare(other.hostname(), dos
                        ? new ICliComputer.ShareInfo(SESSION_DRIVE_DOS, "C:\\", true)
                        : new ICliComputer.ShareInfo(SESSION_DRIVE_UNIX, "/home", true)));
            }
        }
        return out;
    }

    /** Where a path on another machine of the network leads, followed on that machine's own shell. */
    public NetworkPathResolver paths() {
        return new NetworkPathResolver(this.level, this::computersNamed, this::networkShares, this::sharesReach,
                this.terminal.hostname());
    }

    /**
     * The asking program as the other computer will know it, so that what it starts there is kept for it to read;
     * none for a caller that is not a numbered program on a computer of the network.
     */
    public IProgramParent parentOf(final int callerId) {
        return callerId > 0 && this.terminal instanceof AbstractComputerBlockEntity machine
                && machine.nodeUuid() != null
                ? new IProgramParent.Remote(machine.getBlockPos().asLong(), machine.nodeUuid().value(), callerId)
                : IProgramParent.NONE;
    }

    /** What kind of computer a machine is, in the words the terminal shows. */
    public static Text typeOf(final Object machine) {
        if (machine instanceof MainframeBlockEntity) {
            return TYPE_MAINFRAME.text();
        }
        if (machine instanceof CraftingComputerBlockEntity) {
            return TYPE_CRAFTING.text();
        }
        if (machine instanceof PersonalComputerBlockEntity) {
            return TYPE_PERSONAL.text();
        }
        if (machine instanceof ClusterManagementComputerBlockEntity) {
            return TYPE_CLUSTER.text();
        }
        if (machine instanceof WanGatewayBlockEntity) {
            return TYPE_WAN_GATEWAY.text();
        }
        if (machine instanceof MiningComputerBlockEntity) {
            return TYPE_MINING.text();
        }
        // What a rack holds is reached through the rack, which answers for the server addressed.
        if (machine instanceof AbstractServerHostBlockEntity) {
            return TYPE_SERVER.text();
        }
        return TYPE_COMPUTER.text();
    }

    /*
     * The Mainframe, the personal computers and mining rigs, the blocks holding servers and those holding a
     * supercomputer's nodes, in that order; with {@code managers}, the Cluster Management Computers and the WAN Gateway
     * Computers met among the personal ones go there, from the same pass.
     */
    private static List<BlockEntity> gather(final ServerLevel level, final NetworkUuid network,
                                            @Nullable final List<BlockEntity> managers) {
        final NetworkSystem system = NetworkSystem.get(level);
        final List<BlockEntity> candidates = new ArrayList<>();
        system.mainframePositionOf(network)
                .map(pos -> Loaded.blockEntity(level, BlockPos.of(pos)))
                .filter(MainframeBlockEntity.class::isInstance)
                .ifPresent(candidates::add);
        // The personal computers, and the mining rigs, which have no screen and are reached from here or a panel.
        for (final NetworkSystem.PersonalComputerNode pc : system.personalComputersOf(network)) {
            final BlockEntity be = Loaded.blockEntity(level, BlockPos.of(pc.pos()));
            if (be instanceof PersonalComputerBlockEntity || be instanceof MiningComputerBlockEntity) {
                candidates.add(be);
            } else if (managers != null && (be instanceof ClusterManagementComputerBlockEntity
                    || be instanceof WanGatewayBlockEntity)) {
                managers.add(be);
            }
        }
        // A rack holds many machines; where each block holding some stands is collected first, to look it up once.
        final Set<Long> holderPositions = new LinkedHashSet<>();
        for (final SeatedComputers.Seat seat : SeatedComputers.on(system, network)) {
            holderPositions.add(seat.holder());
        }
        for (final long holderPos : holderPositions) {
            final BlockEntity holder = Loaded.blockEntity(level, BlockPos.of(holderPos));
            if (holder instanceof IServerHost) {
                candidates.add(holder);
            }
        }
        return candidates;
    }

    /*
     * Whether {@code host} is the asking computer: its block, its server of it when it is a rack, its guest if one.
     * Asked from inside a guest, the machine that runs it answers as that guest, so it is none but the asker either.
     */
    private boolean isSelf(final NetworkHosts.Host host) {
        final int slot = this.terminal instanceof IServerHost rack ? rack.soleComputerSlot() : -1;
        if (host.block() != this.terminal || host.slot() != slot) {
            return false;
        }
        final boolean asGuest = this.terminal instanceof IOsHost machine && machine.guestRoot() != null;
        return host.guest() == null || asGuest && host.hostname().equals(this.terminal.hostname());
    }

    /* Whether a connection to {@code host} on {@code port} gets past this computer's firewall and through its own. */
    private boolean firewallsLet(final NetworkHosts.Host host, final int port) {
        final ComputerConsoleState own = this.terminal.console();
        // A guest is a computer of its own on the network, so it is its own system's firewall that is asked.
        final Firewall theirs = host.osHost().map(IOsHost::console).map(ComputerConsoleState::firewall)
                .orElse(Firewall.OPEN);
        return (own == null || own.firewall().allows(Firewall.Direction.OUT, PortProtocol.TCP, port, true))
                && theirs.allows(Firewall.Direction.IN, PortProtocol.TCP, port, true);
    }

    /* Whether the folders {@code host} shares are reached from here: over the port its system shares them by. */
    private boolean sharesReach(final NetworkHosts.Host host) {
        final boolean unix = host.osHost().map(ServerCliComputer::shellFamilyOf).orElse(ShellFamily.DOS)
                == ShellFamily.POSIX;
        return firewallsLet(host, unix ? NFS_PORT : SMB_PORT);
    }

    /* The name a computer's owner gave it, or what it is a guest of; empty when it has none. */
    private static String nameOf(final NetworkHosts.Host host) {
        return host.guest() != null ? host.description() : host.osHost().map(IOsHost::customName).orElse("");
    }

    /* The short form of a computer's node id, or the dashes one with no node yet shows. */
    private static String nodeIdOf(final NetworkHosts.Host host) {
        return host.node() == null ? "------" : ShortId.of(host.node().asString());
    }

    /**
     * Starts a compiled program from the other computer's disks, on that computer; null when it runs no programs. A
     * server in a rack runs it as any computer does, its rack answering for the server the call is made as.
     */
    @Nullable
    public ProgramLauncher.Launch start(final ServerCliComputer remote, final String path, final List<String> arguments,
                                        final IProgramParent parent, final ProgramPriority priority) {
        final BlockEntity block = remote.machine();
        return block instanceof IOsHost machine
                ? ProgramLauncher.launch(block, machine, path, remote::readFile, arguments, parent, priority, 0) : null;
    }

    /** Runs one line at the other computer's prompt and hands back what it printed. */
    public List<String> shell(final ServerCliComputer remote, final String command) {
        return ProgramService.run(remote, command);
    }

    /** Sends a line to a program on the other computer; false when it has no such program or no room for it. */
    public boolean send(final ServerCliComputer remote, final int from, final int to, final String text) {
        final long tick = remote.machine().getLevel() == null ? 0L : remote.machine().getLevel().getGameTime();
        final MachinePrograms programs = remote.machine() instanceof IOsHost machine ? machine.programs() : null;
        return programs != null && programs.send(from, to, text, tick);
    }

    /** The programs the other computer is running. */
    public List<ProgramView> processes(final ServerCliComputer remote) {
        final MachinePrograms programs = remote.machine() instanceof IOsHost machine ? machine.programs() : null;
        return programs == null ? List.of() : programs.view();
    }
}
