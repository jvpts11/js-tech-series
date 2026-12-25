/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.IWatchedConsole;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.monitor.IScreen;
import dev.jstech.computers.notebook.NotebookCarry;
import dev.jstech.computers.operation.payload.MachineAtPayload;
import dev.jstech.computers.os.ConsoleIdentity;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellKind;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuValidity;
import dev.jstech.core.text.TextBounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * A slotless menu for the Command Prompt. It holds no inventory (the console is driven entirely by command
 * payloads) but being a real menu lets the server validate that the player has this prompt open for this
 * host before running a typed line, exactly as the graphical terminal does.
 */
public class CommandPromptMenu extends CoreMenu implements IMonitorMenu {

    private final IHostAddress screen;
    private final IHostAddress host;
    @Nullable
    private final Era era;
    /*
     * Who the console says it is: the shell, the host name, the system and what it runs on, so the client can
     * draw the login banner and the initial prompt before the first server round-trip.
     */
    private final ConsoleIdentity console;
    /**
     * Which run of the machine this terminal belongs to.
     *
     * <p>What a terminal has printed belongs to the run that printed it, and the screen keeps its lines
     * between openings so walking away from one and coming back finds what was there. A restart ends the run,
     * and the lines from before it are not the new system's.
     */
    private final long session;
    /** The machine's display scale in percent, 0 for the default, which its text is drawn at as its desktop is. */
    private final int scalePercent;
    /* What the player picks up while the prompt stands, which a menu with no slots would not tell. */
    private final ShownInventory shownInventory;

    /** The longest a shell's or a family's name travels at, and the longest a machine's or a system's does. */
    private static final int SHORT_NAME = 16;
    private static final int LONG_NAME = 48;
    /** How far a prompt's screen reaches, at the monitor showing it or, with none, at the machine itself. */
    private static final double REACH = 8.0;

    public CommandPromptMenu(final int containerId, final Inventory playerInventory,
                             final IHostAddress screen, final IHostAddress host,
                             @Nullable final Era era, final ConsoleIdentity console, final long session,
                             final int scalePercent) {
        this(ComputingMenus.COMMAND_PROMPT_MENU.get(), containerId, playerInventory, screen, host,
                era, console, session, scalePercent);
    }

    /**
     * Base constructor for the per-platform terminal menus (the MC-DOS terminal and the Unix TTY carry the
     * same data but open their own screens, so each gets its own menu type over this shared plumbing).
     */
    protected CommandPromptMenu(final MenuType<?> type, final int containerId,
                                final Inventory playerInventory, final IHostAddress screen,
                                final IHostAddress host, @Nullable final Era era, final ConsoleIdentity console,
                                final long session, final int scalePercent) {
        super(type, containerId, playerInventory, validity(playerInventory.player.level(), screen, host));
        this.screen = screen;
        this.host = host;
        this.era = era;
        this.console = console == null ? ConsoleIdentity.NONE : console;
        this.session = session;
        this.scalePercent = scalePercent;
        this.shownInventory = new ShownInventory(playerInventory.player);
        MachineAtPayload.tell(playerInventory.player, host);
        IWatchedConsole.opened(playerInventory.player, host);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        this.shownInventory.tell();
    }

    @Override
    public void removed(final Player player) {
        super.removed(player);
        IWatchedConsole.closed(player, host);
    }

    public static CommandPromptMenu fromNetwork(final int containerId, final Inventory playerInventory,
                                                final RegistryFriendlyByteBuf buf) {
        final OpenData data = readOpenBuffer(buf);
        return new CommandPromptMenu(containerId, playerInventory, data.monitor(), data.host(), data.era(),
                data.console(), data.session(), data.scalePercent());
    }

    /** The shared open-buffer contents, so each terminal menu's {@code fromNetwork} reads them the same way. */
    protected record OpenData(IHostAddress monitor, IHostAddress host, @Nullable Era era, ConsoleIdentity console,
                              long session, int scalePercent) {
    }

    protected static OpenData readOpenBuffer(final RegistryFriendlyByteBuf buf) {
        final IHostAddress monitor = IHostAddress.STREAM_CODEC.decode(buf);
        final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
        final Era era = EraCodecs.orNone(buf.readVarInt());
        final String shell = buf.readUtf(SHORT_NAME);
        final boolean live = buf.readBoolean();
        final String hostname = buf.readUtf(LONG_NAME);
        final String osLabel = buf.readUtf(LONG_NAME);
        final String platform = buf.readUtf(SHORT_NAME);
        final int bits = buf.readVarInt();
        final boolean manual = buf.readBoolean();
        final ConsoleIdentity console = ConsoleIdentity.ofWire(shell, live, hostname, osLabel, platform, bits, manual,
                buf.readUtf(SHORT_NAME));
        final long session = buf.readVarLong();
        return new OpenData(monitor, host, era, console, session, buf.readVarInt());
    }

    /**
     * Writes the open buffer the client reconstructs from: the two positions, the host era's id (-1 if none), who
     * the console says it is (nothing at all for a DOS-family OS), its run, and the display scale its text is drawn at.
     */
    public static void writeOpenBuffer(final RegistryFriendlyByteBuf buf, final IHostAddress screen,
                                       final IHostAddress host, @Nullable final Era era,
                                       final ConsoleIdentity console, final long session, final int scalePercent) {
        IHostAddress.STREAM_CODEC.encode(buf, screen);
        IHostAddress.STREAM_CODEC.encode(buf, host);
        buf.writeVarInt(EraCodecs.placeOf(era));
        // Cut to what the wire takes rather than refused by it: a machine may be named at any length.
        buf.writeUtf(console.shellName(), SHORT_NAME);
        buf.writeBoolean(console.live());
        buf.writeUtf(TextBounds.clip(console.hostname(), LONG_NAME), LONG_NAME);
        buf.writeUtf(TextBounds.clip(console.osLabel(), LONG_NAME), LONG_NAME);
        buf.writeUtf(console.platformName(), SHORT_NAME);
        buf.writeVarInt(console.bits());
        buf.writeBoolean(console.manual());
        buf.writeUtf(TextBounds.clip(console.distro(), SHORT_NAME), SHORT_NAME);
        buf.writeVarLong(session);
        buf.writeVarInt(scalePercent);
    }

    /** Which run of the machine this terminal belongs to, so its lines are not another run's. */
    public long session() {
        return this.session;
    }

    /** The machine's display scale in percent, 0 for the default: the size its text is drawn at, as its desktop's. */
    public int scalePercent() {
        return this.scalePercent;
    }

    /** Who the console says it is, whole, for what greets and prompts from it. */
    public ConsoleIdentity console() {
        return this.console;
    }

    /** Whether the host's system is met at a Unix prompt, so the terminal wears a login banner and its prompt. */
    public boolean posixShell() {
        return this.console.posix();
    }

    /** The installed shell ({@code bash}, {@code zsh}, {@code sh}), or null for a DOS-family OS. */
    @Nullable
    public ShellKind shell() {
        return this.console.shell();
    }

    /** The POSIX host name, or {@code ""} for a DOS-family OS. */
    public String hostname() {
        return this.console.hostname();
    }

    /** The family of the host's system, or null when it has none. */
    @Nullable
    public Platform platform() {
        return this.console.platform();
    }

    /** The installed OS display name, or {@code ""} when unknown. */
    public String osLabel() {
        return this.console.osLabel();
    }

    @Override
    public IHostAddress screenAddress() {
        return screen;
    }

    @Override
    public IHostAddress hostAddress() {
        return host;
    }

    /** The host computer's board-derived hardware era, captured when the prompt was opened; {@code null} for none. */
    @Nullable
    public Era hardwareEra() {
        return era;
    }

    // No slots: the console is driven only by command payloads, so there is nothing here to shift-click.
    @Override
    public ItemStack quickMoveStack(final Player player, final int index) {
        return ItemStack.EMPTY;
    }

    /**
     * Valid while the host is still a running terminal host with a system to run, and the player can still see
     * it: at the monitor showing it (the player sits at the MONITOR, not at the machine, so a remote session
     * over a screen keeps working however far the machine itself is), or, for a prompt opened with no monitor
     * block behind it (the firmware's own), at the machine itself.
     */
    private static Predicate<Player> validity(final Level level, final IHostAddress screen,
                                              final IHostAddress host) {
        final Predicate<Player> hostAlive = player -> Hosts.at(level, host) instanceof IComputerTerminalHost
                && sessionAlive(level, host);
        final Predicate<Player> reachable = switch (screen) {
            case IHostAddress.Block block -> player -> level.getBlockEntity(block.pos()) instanceof IScreen glass
                    ? glass.shows(host) && MenuValidity.near(level, block.pos(), REACH).test(player)
                    : host.blockPos() != null && MenuValidity.near(level, host.blockPos(), REACH).test(player);
            case IHostAddress.Notebook notebook -> player -> NotebookCarry.holds(player, notebook.id());
        };
        return hostAlive.and(reachable);
    }

    /**
     * The console dies with its machine: powering the computer off, pulling the system disk, or ejecting a
     * live installer's medium closes the terminal on the next tick (the monitor then shows the firmware,
     * or nothing, on its next use).
     */
    static boolean sessionAlive(final Level level, final IHostAddress host) {
        if (Hosts.at(level, host) instanceof AbstractComputerBlockEntity computer) {
            return computer.isRunning() && computer.validateOsSession();
        }
        return true;
    }
}
