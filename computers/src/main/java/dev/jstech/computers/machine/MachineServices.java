/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import com.mojang.logging.LogUtils;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.vm.program.IHost;
import dev.jstech.computers.vm.program.IWorldFunction;
import dev.jstech.computers.vm.program.ProgramMilestone;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * What the programs on a machine reach through it, kept with the machine so a call finds it ready. It is the host
 * those programs run on: their clock is the machine's world, and their calls to the world are answered with what it
 * keeps.
 *
 * <p>Each thing is kept with what it was made from and made again only when that has changed, which costs less to
 * check than to make. Nothing has to tell it the machine changed: a machine read out of a save and then placed in a
 * world, or put in another one, is noticed the next time a program asks. The clock asks the machine for its world
 * every time for the same reason.
 */
public final class MachineServices implements IHost {

    /** The length of a Minecraft day in ticks. */
    static final long DAY = 24_000L;

    private static final Logger LOGGER = LogUtils.getLogger();

    private final IOsHost machine;
    /** The same machine as a block, which is where it stands in the world. */
    private final BlockEntity block;
    /** The programs these services are for: a rack's block is many machines, each with programs of its own. */
    private final MachinePrograms served;

    /**
     * The world the shell and the services over it were made for; null until one is first asked for, and while the
     * machine is in none.
     */
    @Nullable
    private Level shellLevel;

    @Nullable
    private ServerCliComputer shell;

    @Nullable
    private FileService files;

    @Nullable
    private ComputerInfoService computer;
    @Nullable
    private MachineStateService state;
    @Nullable
    private ProgramSettingsService settings;
    @Nullable
    private NetworkMessagingService messaging;
    @Nullable
    private PortService ports;
    @Nullable
    private HttpService http;
    @Nullable
    private NavigationService navigation;
    @Nullable
    private TeracoinService teracoin;

    @Nullable
    private NetworkReadService network;

    @Nullable
    private MainframeStatsService mainframe;

    @Nullable
    private SupercomputerService supercomputers;

    @Nullable
    private OperationsService operations;

    @Nullable
    private IqlService iql;

    @Nullable
    private PackageService packages;

    @Nullable
    private InstallService installs;

    @Nullable
    private MachineConfigService config;

    @Nullable
    private ProgramService programs;

    @Nullable
    private RemoteComputerService remotes;

    @Nullable
    private GatewayBridgeService gateways;

    @Nullable
    private SoundService sound;

    @Nullable
    private BusService buses;

    @Nullable
    private RedstoneService redstone;

    @Nullable
    private DeviceService devices;

    @Nullable
    private EmulatedHandset handset;

    @Nullable
    private CraftingService crafting;

    @Nullable
    private PlayerSystemService system;

    /**
     * The services of {@code machine}, which {@code served} reach it through: a computer, or one server in a rack. A
     * rack answers for whichever of its servers is being addressed, so each server keeps services of its own, and its
     * programs are run with the rack addressing that server.
     */
    public <M extends BlockEntity & IOsHost> MachineServices(final M machine, final MachinePrograms served) {
        this.machine = machine;
        this.block = machine;
        this.served = served;
    }

    /* What a program did, as the advancement it earns whoever works this machine. */
    @Override
    public void reached(final ProgramMilestone milestone) {
        switch (milestone) {
            case STACK_OVERFLOW -> JscEvents.awardOperator(this.block, JscEvents.SIGMA_HALTED, JscEvents.HALT_STACK);
            case DIVIDE_BY_ZERO -> JscEvents.awardOperator(this.block, JscEvents.SIGMA_HALTED, JscEvents.HALT_DIVIDE);
            case THREAD_STARTED -> JscEvents.awardOperator(this.block, JscEvents.SIGMA_THREAD);
            case WINDOW_OPENED -> JscEvents.awardOperator(this.block, JscEvents.SIGMA_WINDOW);
            case WATCH_FIRED -> JscEvents.awardOperator(this.block, JscEvents.SIGMA_WATCH);
        }
    }

    @Override
    public long tick() {
        final Level level = this.block.getLevel();
        return level == null ? 0 : level.getGameTime();
    }

    @Override
    public long dayTime() {
        final Level level = this.block.getLevel();
        return level == null ? 0 : level.getDayTime() % DAY;
    }

    @Override
    public long day() {
        final Level level = this.block.getLevel();
        return level == null ? 0 : level.getDayTime() / DAY;
    }

    /**
     * The calls the machine answers with one of these services, bound to them; a call on a service the machine cannot
     * reach stops the program when it is made.
     */
    @Override
    public IWorldFunction bind(final MemberId id) {
        final MachineCalls.Binding<?> binding = MachineCalls.find(id);
        return binding == null ? null : binding.on(this);
    }

    /**
     * Whether the machine boots to a desktop; one in no world, or no person could sit at, has none to open on. A server
     * in a rack has none for its programs either: its rack shows its desktop, but sends no program's windows to it.
     */
    @Override
    public boolean hasDesktop() {
        final ComputerInfoService info = this.computer();
        return this.block instanceof AbstractComputerBlockEntity && info != null && info.hasDesktop();
    }

    /** Whether the machine boots to its terminal alone, and so draws a program's windows there in text. */
    @Override
    public boolean textMode() {
        final ComputerInfoService info = this.computer();
        return this.block instanceof AbstractComputerBlockEntity && info != null && info.textMode();
    }

    /** What the system the machine runs stops a program with that read or wrote outside its memory. */
    @Override
    public Text accessViolation(final Text plain) {
        return CrashWords.of(this.machine.installedOs(), plain);
    }

    /** A program here waits on the network: the machine is put among those told what happens on theirs. */
    @Override
    public void listensToNetwork() {
        NetworkListening.wants(this.block, this.served);
    }

    /** Whether another program of this machine has the port open, which a program cannot then take. */
    @Override
    public boolean portTaken(final int port, final boolean datagrams, final int program) {
        final MachinePrograms programs = this.machine.programs();
        return programs != null && programs.portTaken(port, datagrams, program);
    }

    @Override
    public long sendHttp(final int program, final String method, final String url, final String body,
                         final List<String> headers, final boolean verify) {
        final HttpService service = this.http();
        return service == null ? 0L : service.request(program, method, url, body, headers, verify);
    }

    /** Whether this server's settings let a program use components that reach outside the game. */
    @Override
    public boolean outsideComponents() {
        return ComputersServerConfig.outsideComponents();
    }

    /** Whether a program this machine, or a computer of its network, lists under that number is still going. */
    @Override
    public boolean programRunning(final int program, final String host) {
        final ProgramService running = this.programs();
        return running != null && running.running(program, host);
    }

    @Override
    public void fault(final String process, final int line, final Throwable cause) {
        LOGGER.error("Σ# program '{}' on the machine at {} failed inside the runtime at instruction {}",
                process, this.block.getBlockPos(), line, cause);
    }

    @Override
    public void programEnded(final int program) {
        final MachinePrograms programs = this.machine.programs();
        if (programs != null) {
            programs.ended(program);
        }
    }

    /**
     * The machine as its shell sees it, which is how its programs reach its drives and its network.
     *
     * <p>The shell holds nothing of the world but the world itself, so one serves every call while the machine stays
     * there. What a command sets on a shell, a reboot asked for or the terminal window it speaks for, is never set on
     * this one: programs run no commands on their own machine, and the prompt makes a shell of its own.
     *
     * @return null when the machine is not one a person could sit at, or is in no world yet
     */
    @Nullable
    public ServerCliComputer shell() {
        this.follow();
        return this.shell;
    }

    /**
     * The machine's drives, reached through the shell's own door.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public FileService files() {
        this.follow();
        return this.files;
    }

    /**
     * What the machine is and what it holds, as what runs on it reads it.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public ComputerInfoService computer() {
        this.follow();
        return this.computer;
    }

    /**
     * The machine's own readings, its power, its heat and its Wi-Fi, as what runs on it reads them.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public MachineStateService state() {
        this.follow();
        return this.state;
    }

    /**
     * Its programs' own settings, kept the way its system keeps them.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public ProgramSettingsService settings() {
        this.follow();
        return this.settings;
    }

    /**
     * What its programs say on the network: the event log, and the channels.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public NetworkMessagingService messaging() {
        this.follow();
        return this.messaging;
    }

    /**
     * The machine's programs talking through ports: connecting to another computer's port and sending single messages.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public PortService ports() {
        this.follow();
        return this.ports;
    }

    /** HTTP as the machine's programs call and answer it (computers/docs/design/internet.md); null while off. */
    @Nullable
    public HttpService http() {
        this.follow();
        return this.http;
    }

    /**
     * The moving structure the machine stands on, as its programs fly it.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public NavigationService navigation() {
        this.follow();
        return this.navigation;
    }

    /**
     * Teracoin: the chain, the wallets in the machine's files, its miner and its network's pools.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public TeracoinService teracoin() {
        this.follow();
        return this.teracoin;
    }

    /**
     * The data network the machine is on, as what runs on it reads it.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public NetworkReadService network() {
        this.follow();
        return this.network;
    }

    /**
     * The Mainframe of the machine's network, and what it remembers of the work it has done.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public MainframeStatsService mainframe() {
        this.follow();
        return this.mainframe;
    }

    /**
     * The server's supercomputers as a program reads them: the TOP500 list, and today's weather in words.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public SupercomputerService supercomputers() {
        this.follow();
        return this.supercomputers;
    }

    /**
     * Asking the machine's network to move and make things.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public OperationsService operations() {
        this.follow();
        return this.operations;
    }

    /**
     * The network's own language, run on its Mainframe.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public IqlService iql() {
        this.follow();
        return this.iql;
    }

    /**
     * The packages the machine installs over its network's Mirror, and the Mirror itself.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public PackageService packages() {
        this.follow();
        return this.packages;
    }

    /**
     * What the machine keeps about itself: its name, its look, and the folders it shares.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public MachineConfigService config() {
        this.follow();
        return this.config;
    }

    /**
     * What is installed on the machine, and the installing itself.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public InstallService installs() {
        this.follow();
        return this.installs;
    }

    /**
     * The programs on the machine, and what another program started on a computer of its network.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public ProgramService programs() {
        this.follow();
        return this.programs;
    }

    /**
     * The other computers of the machine's network.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public RemoteComputerService remotes() {
        this.follow();
        return this.remotes;
    }

    /**
     * The Gateways linked to the machine, through which its programs reach the ComputerCraft side.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public GatewayBridgeService gateways() {
        this.follow();
        return this.gateways;
    }

    /**
     * The machine's sound, through which its programs beep, play tunes and play recordings.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public SoundService sound() {
        this.follow();
        return this.sound;
    }

    /**
     * The buses of the machine's network, which its programs find by name and set.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public BusService buses() {
        this.follow();
        return this.buses;
    }

    /**
     * The Redstone Interfaces linked to the machine, which its programs find by name, read and set.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public RedstoneService redstone() {
        this.follow();
        return this.redstone;
    }

    /**
     * J's Computers' blocks for other mods the machine reaches: its Rotational Interfaces and Scanners, the trains its
     * Station Monitors watch, its network's Logistics Uplinks.
     *
     * @return null when the machine has no shell, or is no computer
     */
    @Nullable
    public DeviceService devices() {
        this.follow();
        return this.devices;
    }

    /**
     * The Crafting Interfaces and Crafting Input Routers of the machine's crafting network, which its programs find by
     * name and set.
     *
     * @return null when the machine has no shell
     */
    @Nullable
    public CraftingService crafting() {
        this.follow();
        return this.crafting;
    }

    /**
     * What the machine does for the operating system a player wrote that runs on it (computers/docs/design/
     * player-systems.md): made once, since it keeps nothing of its own beyond the machine it serves.
     */
    public PlayerSystemService system() {
        if (this.system == null) {
            this.system = new PlayerSystemService(this.machine, this);
        }
        return this.system;
    }

    /**
     * The telephone the machine stands in for when it runs an app, as Virtual Studio's emulator shows it.
     *
     * @return null when the machine is no computer, or is in no world yet
     */
    @Nullable
    public EmulatedHandset handset() {
        this.follow();
        return this.handset;
    }

    /** Makes the shell and what goes through it again when the machine is in another world than before. */
    private void follow() {
        final Level level = this.block.getLevel();
        if (level == this.shellLevel) {
            return;
        }
        this.shellLevel = level;
        if (this.block instanceof IComputerTerminalHost terminal && level instanceof ServerLevel server) {
            this.shell = new ServerCliComputer(terminal, server);
            // The other machines come first: the drives follow a network path through them.
            this.remotes = new RemoteComputerService(terminal, server);
            this.files = new FileService(this.block, server, this.remotes.paths(), this.shell::currentLocation);
            this.computer = new ComputerInfoService(this.block, this.machine, this.shell);
            this.state = new MachineStateService(this.machine, terminal, this.block, server);
            this.settings = new ProgramSettingsService(this.machine, this.files);
            this.messaging = new NetworkMessagingService(this.machine, this.block, server);
            this.ports = new PortService(this.machine, this.block, server);
            this.http = new HttpService(this.machine, this.block, server);
            this.navigation = new NavigationService(this.block, server);
            this.teracoin = new TeracoinService(this.machine, server, this.block.getBlockPos(), this.files);
            // Operations first: the network hands their rows back when a query asks for them.
            this.operations = new OperationsService(terminal, server, this.shell);
            this.network = new NetworkReadService(terminal, server, this.shell, this.operations);
            this.mainframe = new MainframeStatsService(terminal, server);
            this.supercomputers = new SupercomputerService(terminal, server);
            this.iql = new IqlService(terminal, server, this.files, this.operations, this.network);
            // The packages come after the language: the Mirror's list of services carries the engine's row.
            this.packages = new PackageService(terminal, server, this.files, this.iql);
            this.installs = new InstallService(terminal, server, this.packages);
            this.config = new MachineConfigService(terminal, server, this.files);
            this.programs = new ProgramService(this.block, this.machine, terminal, server, this.files, this.remotes);
            this.buses = new BusService(terminal, server);
            this.crafting = new CraftingService(terminal, server);
            /*
             * The Gateways, the Redstone Interfaces and the sound a program plays are served for a computer only. A
             * server in a rack is served none of them, so a call on one stops its program, as it does on any machine
             * that cannot reach what was called.
             */
            if (this.block instanceof AbstractComputerBlockEntity computer) {
                this.gateways = new GatewayBridgeService(computer, server);
                this.sound = new SoundService(computer, server);
                this.redstone = new RedstoneService(computer, server);
                this.devices = new DeviceService(computer, server);
                this.handset = new EmulatedHandset(server, computer.getBlockPos(), this.network::online);
            } else {
                this.gateways = null;
                this.sound = null;
                this.redstone = null;
                this.devices = null;
                this.handset = null;
            }
        } else {
            this.shell = null;
            this.files = null;
            this.computer = null;
            this.state = null;
            this.settings = null;
            this.messaging = null;
            this.ports = null;
            this.http = null;
            this.navigation = null;
            this.teracoin = null;
            this.network = null;
            this.mainframe = null;
            this.supercomputers = null;
            this.operations = null;
            this.iql = null;
            this.packages = null;
            this.installs = null;
            this.config = null;
            this.programs = null;
            this.remotes = null;
            this.gateways = null;
            this.sound = null;
            this.buses = null;
            this.redstone = null;
            this.devices = null;
            this.handset = null;
            this.crafting = null;
        }
    }
}
