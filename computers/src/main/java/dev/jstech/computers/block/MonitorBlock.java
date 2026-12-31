/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.PeripheralLinks;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.advancement.JscTriggers;
import dev.jstech.computers.advancement.MachineOperators;
import dev.jstech.computers.audio.SoundHardwareTexts;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.item.HardwareTooltip;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.menu.CommandPromptMenu;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.menu.DosTerminalMenu;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.menu.LinuxTtyMenu;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.menu.NetTerminalMenu;
import dev.jstech.computers.monitor.IScreen;
import dev.jstech.computers.monitor.SessionOpenings;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.computers.operation.payload.OpenComputerUiPayload;
import dev.jstech.computers.operation.payload.OpenInstallerPayload;
import dev.jstech.computers.operation.payload.OpenKvmPayload;
import dev.jstech.computers.machine.PlayerSystemBoot;
import dev.jstech.computers.operation.payload.desktop.DesktopListings;
import dev.jstech.computers.operation.payload.desktop.GreeterPayload;
import dev.jstech.computers.operation.payload.firmware.RescuePayloads;
import dev.jstech.computers.portable.Continuity;
import dev.jstech.computers.operation.payload.desktop.PlayerScreenPayloads;
import dev.jstech.computers.os.ConsoleIdentity;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.player.PlayerBoot;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.QuinceStart;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.os.boot.BootController;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.content.BlockBuilder;
import dev.jstech.core.content.Device;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.content.DeviceBlock;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ModContent;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwner;
import dev.jstech.core.jstechseries.peripheral.PortKind;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A monitor: a peripheral that shows the computer it is linked to, against it or along a peripheral cable.
 *
 * <p>Which monitor it is ({@link MonitorKind}) gives its era, its looks and the tube its picture goes through. Its face
 * shows live what the machine shows; its power button, a real part standing out of the bezel, switches the monitor
 * itself on and off, the machine running on either way; a click anywhere else opens the screen. Flat panels side by
 * side join into one screen ({@link MonitorPanel}).
 */
public class MonitorBlock extends DeviceBlock implements IFaceConnector, IEraChassisBlock {

    private final MonitorKind kind;

    public static final MapCodec<MonitorBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            MonitorKind.CODEC.fieldOf("kind").forGetter(MonitorBlock::kind),
            propertiesCodec()).apply(instance, (kind, properties) -> new MonitorBlock(properties, kind)));

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** Whether this monitor shows its power button: every one but the monitors of a big screen past its corner. */
    public static final BooleanProperty BUTTON = BooleanProperty.create("button");
    /** Whether that button is lower than on a monitor alone: on a wide screen's corner, whose glass goes lower. */
    public static final BooleanProperty LOW = BooleanProperty.create("low");
    /** Whether the monitor's own switch is on, which lights its lamp even with no picture to show. */
    public static final BooleanProperty ON = BooleanProperty.create("on");

    /** The monitor's block entity, ticking to keep its link and to light its screen. */
    private static final Device<MonitorBlockEntity> DEVICE =
            Device.of(() -> ComputingModule.MONITOR_BE.get()).ticks(MonitorBlockEntity::serverTick);
    /* The Holographic Monitor's plinth: six sixteenths tall, its picture in the air above it. */
    private static final VoxelShape PLINTH = Block.box(0, 0, 0, 16, 6, 16);
    private static final ResourceLocation NETBSD = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "netbsd");

    public MonitorBlock(final Properties properties, final MonitorKind kind) {
        super(properties, DEVICE);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(BUTTON, true).setValue(LOW, false)
                .setValue(ON, true));
    }

    /**
     * Starts the block {@code id} of the monitor {@code kind} in {@code content}, its front toward the player who
     * placed it, drawn from the models by hand {@code monitor/<drawnAs>} of the mod the content is of: with the power
     * button standing out of the bezel, lit while it shows its computer, and left off on the monitors of a big screen
     * past its corner. Switched on with no picture, a monitor from the Legacy on sleeps with its lamp amber, and a
     * Vintage one keeps it lit. Its mod names it and shelves it.
     */
    public static BlockBuilder<MonitorBlock> declared(final ModContent content, final String id,
                                                      final MonitorKind kind, final String drawnAs) {
        final String model = "monitor/" + drawnAs;
        return content.block(id, properties -> new MonitorBlock(properties, kind))
                .properties(properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(1.0F)
                        .sound(SoundType.METAL).noOcclusion())
                .look(IBlockLook.facingByState(state -> {
                    final String drawn = kind.lowers() && state.getValue(LOW) ? model + "_low" : model;
                    return new IBlockModel.Handmade(kind.flat() && !state.getValue(BUTTON) ? model + "_bare"
                            : state.getValue(LIT) ? drawn + "_on"
                            : !state.getValue(ON) ? drawn
                            : kind.sleeps() ? drawn + "_sleep" : drawn + "_on");
                }).frontAgainstFacing())
                .item().itemLook(IItemLook.parent("block/" + model));
    }

    @Override
    protected MapCodec<? extends MonitorBlock> codec() {
        return CODEC;
    }

    /** Which monitor this is. */
    public MonitorKind kind() {
        return kind;
    }

    /** The hardware era this monitor belongs to. */
    public Era era() {
        return kind.era();
    }

    @Override
    public Era chassisEra() {
        return era();
    }

    /** The video port in the middle of its back, which takes every era's peripheral cable. */
    @Override
    public FacePorts ports() {
        return PeripheralSockets.behindScreen();
    }

    /** A whole block, but for the Holographic Monitor's low plinth, whose picture is light in the air. */
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos,
                                  final CollisionContext context) {
        return kind.hologram() ? PLINTH : super.getShape(state, level, pos, context);
    }

    /** What its tube shows, whether it joins others into a big screen, that its computer's sound comes out of it. */
    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context,
                                final List<Component> tooltip, final TooltipFlag flag) {
        tooltip.add(GameText.component(MonitorTexts.tubeOf(kind)).withStyle(ChatFormatting.GRAY));
        if (kind.flat()) {
            tooltip.add(GameText.component(MonitorTexts.JOINS.with(PanelShape.MAX_WIDTH, PanelShape.MAX_HEIGHT))
                    .withStyle(ChatFormatting.GRAY));
        }
        if (kind.touch()) {
            tooltip.add(GameText.component(MonitorTexts.TOUCH).withStyle(ChatFormatting.GRAY));
        }
        if (kind.hologram()) {
            tooltip.add(GameText.component(MonitorTexts.HOLOGRAM_WIDEN.with(MonitorBlockEntity.WIDEST_HOLOGRAM))
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(GameText.component(MonitorTexts.HOLOGRAM_COST).withStyle(ChatFormatting.GRAY));
        }
        SoundHardwareTexts.appendMonitor(tooltip);
        HardwareTooltip.appendEra(tooltip, era());
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT, BUTTON, LOW, ON);
    }

    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        // A Monitor is meant to be looked AT, so the screen faces the player who places it. It comes switched on.
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(LIT, false)
                .setValue(BUTTON, true)
                .setValue(ON, true);
    }

    /**
     * Where on its front a click landed, in sixty-fourths from the front's top left as it is seen, or null when it
     * landed on another face.
     */
    @Nullable
    public static double[] frontPoint(final BlockState state, final BlockPos pos, final BlockHitResult hit) {
        final Direction facing = state.getValue(FACING);
        if (hit.getDirection() != facing.getOpposite()) {
            return null;
        }
        final double lx = hit.getLocation().x - pos.getX();
        final double ly = hit.getLocation().y - pos.getY();
        final double lz = hit.getLocation().z - pos.getZ();
        final Direction right = facing.getClockWise();
        final double across = switch (right) {
            case EAST -> lx;
            case WEST -> 1.0 - lx;
            case SOUTH -> lz;
            default -> 1.0 - lz;
        };
        return new double[] {across * MonitorKind.FRONT, (1.0 - ly) * MonitorKind.FRONT};
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof MonitorBlockEntity clicked)) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        /*
         * A big screen is one monitor: whichever of its monitors is clicked, the screen is the one its link runs
         * through, and the button is the corner's.
         */
        final MonitorBlockEntity monitor = clicked.screen();
        if (kind.hologram() && player.isShiftKeyDown()) {
            // Sneaking at the plinth widens its projection a block at a time, back to one past the widest.
            if (level instanceof ServerLevel) {
                player.displayClientMessage(GameText.component(MonitorTexts.HOLOGRAM_WIDTH.with(
                        monitor.widenHologram())), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        final double[] at = frontPoint(state, pos, hit);
        if (at != null && state.getValue(BUTTON) && kind.onButton(at[0], at[1], state.getValue(LOW))) {
            if (level instanceof ServerLevel server) {
                monitor.switchPower(server);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return openScreen(level, monitor.getBlockPos(), player, monitor);
    }

    /**
     * A touch on the glass of the touch monitor at {@code pos} by a player whose game holds no screen of it yet, on the
     * server: the screen it is part of answers as a click on its glass would, opening what its machine shows, and the
     * player's game keeps that screen on the glass rather than over the game.
     */
    public static void touched(final ServerPlayer player, final ServerLevel level, final BlockPos pos) {
        if (!(level.getBlockState(pos).getBlock() instanceof MonitorBlock block) || !block.kind().touch()
                || !(level.getBlockEntity(pos) instanceof MonitorBlockEntity clicked)
                || !mayTouch(player, level, pos)) {
            return;
        }
        final MonitorBlockEntity monitor = clicked.screen();
        block.openScreen(level, monitor.getBlockPos(), player, monitor);
    }

    /*
     * Whether {@code player} may use the block at {@code pos}, asked of everything that has a say in a click, a claim
     * round it as much as an owner: a touch comes on its own, and never goes through the game's own click.
     */
    private static boolean mayTouch(final ServerPlayer player, final ServerLevel level, final BlockPos pos) {
        if (player.isSpectator() || !level.mayInteract(player, pos)) {
            return false;
        }
        final Direction front = level.getBlockState(pos).getValue(FACING);
        final PlayerInteractEvent.RightClickBlock asked = CommonHooks.onRightClickBlock(player,
                InteractionHand.MAIN_HAND, pos, new BlockHitResult(Vec3.atCenterOf(pos), front, pos, false));
        return !asked.isCanceled() && !asked.getUseBlock().isFalse();
    }

    /**
     * The monitor-use entry point: a powered-off computer shows nothing (no boot, no firmware, the screen
     * has no signal); a freshly powered-on or rebooting one plays the power-on self-test first (DEL during
     * it enters the firmware setup); otherwise the boot target opens directly.
     */
    public static void bootOrPost(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                  final IHostAddress owner) {
        /*
         * A rack holding several machines has to be told which one the monitor means: that is what
         * the KVM Switch is for. Without one the screen cannot address a bay at all.
         */
        if (Hosts.at(level, owner) instanceof ServerRackBlockEntity rack) {
            final List<Integer> computers = rack.computerSlots();
            if (computers.isEmpty()) {
                player.displayClientMessage(GameText.component(MonitorTexts.RACK_EMPTY), true);
                return;
            }
            if (computers.size() > 1) {
                if (!rack.hasKvmSwitch()) {
                    player.displayClientMessage(GameText.component(MonitorTexts.NEEDS_KVM), true);
                    return;
                }
                openKvmChannels(player, rack, monitorPos);
                return;
            }
        }
        openSession(player, level, monitorPos, owner);
    }

    /**
     * Starts the session of the machine the KVM switch is currently showing. Called after the player
     * picks a channel, so it skips the channel bar it just came from.
     */
    public static void openSelectedChannel(final ServerPlayer player, final Level level,
                                           final IHostAddress monitorPos, final IHostAddress rackPos) {
        openSession(player, level, monitorPos, rackPos);
    }

    /** What the monitor shows when a session on this machine is opened. */
    public enum Entry {
        /** The machine is off: the screen has no signal. */
        NO_POWER,
        /** A fresh power-up or a restart: the power-on self-test first. */
        POST,
        /** The machine stands at its maker's firmware, a prompt or a menu no PC ever had, until told what to do. */
        FIRMWARE,
        /** The machine is copying a system onto a disk: the screen joins it where it has got to. */
        INSTALLING,
        /** The machine is standing at its boot manager, waiting to be told what to start. */
        BOOT_MENU,
        /** The self-test is done and the system is coming up: the screen joins that instead. */
        BOOTING,
        /** A guided installer has written the system and still waits for the reboot that boots it. */
        INSTALLER,
        /** The system is closing down before the machine starts over: the screen joins that. */
        GOING_DOWN,
        /** The system crashed and its page is on the glass: the screen joins it where it stands. */
        CRASHED,
        /** Hand over to whatever the boot target is (firmware, shell, desktop). */
        BOOT
    }

    /**
     * Decides the entry for a session on {@code computer}. A finished installer keeps the machine
     * until it restarts, exactly like a real one: closing the monitor is not a reboot. If the system
     * it installed is no longer on that disk (formatted, pulled), there is nothing to reboot into and
     * the pending install is dropped.
     */
    public static Entry entryFor(final IOsHost computer) {
        return entryFor(computer, true);
    }

    /**
     * Whether {@code computer} is one of Quince's standing at a hardware fault: switched on with a board and a supply
     * whose parts make no computer, which its board's self-test shows as the Sad Quince (computers/docs/design/
     * quince.md). Any other machine so built only beeps, and its screen stays dark.
     */
    public static boolean standsAtFault(final IOsHost computer) {
        return computer.quinceStart() != QuinceStart.NONE && computer.hardwareFault() != null;
    }

    /**
     * What {@link #entryFor(IOsHost)} answers, settling nothing when {@code settle} is false: an installer or a pending
     * install whose system is gone is passed over without being dropped, which is how the monitor's face in the world
     * asks, since looking at a machine from across the room must not change what happens when somebody sits down at it.
     */
    public static Entry entryFor(final IOsHost computer, final boolean settle) {
        /*
         * Before the power: a part taken out from under a running system leaves no computer at once, and the red
         * page it went down on still stands its time on the glass before the monitor goes dark.
         */
        if (computer.crashPage() != null) {
            return Entry.CRASHED;
        }
        // A machine of Quince's switched on with parts that make no computer stands at the Sad Quince.
        if (standsAtFault(computer)) {
            return Entry.POST;
        }
        if (!computer.isRunning()) {
            return Entry.NO_POWER;
        }
        /*
         * Both of these are the self-test's screen: one is a machine in the middle of it, the other is a
         * machine standing at the end of one that found nothing to boot. The second used to be invisible to
         * anybody who was not already watching, so opening the monitor on such a machine fell through to its
         * setup with no word about why it had not booted.
         */
        if (computer.atFirmware() || computer.haltedAtPost() && computer.firmwareHouse().standsAtSetup()) {
            return Entry.FIRMWARE;
        }
        if (computer.needsPost() || computer.haltedAtPost()) {
            return Entry.POST;
        }
        /*
         * A machine closing down is doing exactly one thing, and it comes before everything below: without
         * this, looking away during a restart and looking back put the player on the desktop of a system that
         * was in the middle of being closed.
         */
        if (computer.goingDown()) {
            return Entry.GOING_DOWN;
        }
        if (computer.installing() != null) {
            return Entry.INSTALLING;
        }
        /*
         * An installer holds the machine from its first page to the restart that ends it, so the last page
         * still counts as being in one even with nothing left to copy. It only holds it while what it wrote
         * is still there, though: a disk formatted or pulled between the install and the restart leaves
         * nothing to restart into, and the machine goes back to whatever it would boot.
         */
        final InstallerFlow installer = computer.installer();
        if (installer != null) {
            final int wrote = installer.targetSlot();
            final boolean systemStillThere = wrote < 0 ? computer.hasOs()
                    : OsDisks.hasSystem(computer.diskInSlot(wrote));
            if (systemStillThere) {
                return Entry.INSTALLING;
            }
            if (settle) {
                computer.setInstaller(null);
            }
        }
        if (computer.atBootMenu()) {
            return Entry.BOOT_MENU;
        }
        if (computer.booting()) {
            return Entry.BOOTING;
        }
        final int slot = computer.pendingInstallSlot();
        if (slot != IOsHost.NO_PENDING_INSTALL) {
            final boolean systemStillThere = slot < 0 ? computer.hasOs()
                    : OsDisks.hasSystem(computer.diskInSlot(slot));
            if (systemStillThere) {
                return Entry.INSTALLER;
            }
            if (settle) {
                computer.setPendingInstallSlot(IOsHost.NO_PENDING_INSTALL);
            }
        }
        return Entry.BOOT;
    }

    public static void openSession(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                    final IHostAddress owner) {
        if (Hosts.at(level, owner) instanceof IOsHost computer) {
            // A hand at the screen of a machine that stands by wakes it, with everything as it was left.
            if (computer.standingBy()) {
                computer.wake();
            }
            switch (entryFor(computer)) {
                case NO_POWER -> {
                    player.displayClientMessage(GameText.component(stoppedLine(computer)), true);
                    return;
                }
                case POST -> {
                    openPost(player, level, monitorPos, owner);
                    return;
                }
                case FIRMWARE -> {
                    openFirmwareUi(player, level, monitorPos, owner, Hosts.at(level, owner));
                    return;
                }
                case INSTALLING -> {
                    openInstallProgress(player, level, monitorPos, owner, computer);
                    return;
                }
                case BOOT_MENU -> {
                    openBootMenu(player, level, monitorPos, owner, computer);
                    return;
                }
                case BOOTING -> {
                    openSystemBoot(player, level, monitorPos, owner, computer);
                    return;
                }
                case GOING_DOWN -> {
                    openSystemDown(player, level, monitorPos, owner, computer);
                    return;
                }
                case CRASHED -> {
                    openCrash(player, level, monitorPos, owner, computer);
                    return;
                }
                case INSTALLER -> {
                    openInstallerPrompt(player, level, monitorPos, owner, computer);
                    return;
                }
                default -> {
                }
            }
        }
        openBootTarget(player, level, monitorPos, owner);
    }

    /** Sends the client the boot manager this machine is standing at, with what is left of its wait. */
    public static void openBootMenu(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                    final IHostAddress owner, final IOsHost computer) {
        PacketDistributor.sendToPlayer(player, SessionOpenings.bootMenu(monitorPos, owner, computer));
        openSession(player, level, monitorPos, owner, computer, MonitorSessionMenu.Phase.BOOT_MENU);
    }

    /**
     * Sends the client the system this machine is bringing up, at the point the machine has reached.
     *
     * <p>What is on the glass goes first and the session that shows it second, in that order, so the screen
     * is built with the machine's own lines already in hand rather than blank for a tick.
     */
    public static void openSystemBoot(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                      final IHostAddress owner, final IOsHost computer) {
        // A player's system comes up on a page of its own, which the monitor is handed as it stands now.
        PacketDistributor.sendToPlayer(player, PlayerSystemBoot.isPlayers(computer) && computer.installedOs() != null
                ? PlayerSystemBoot.pictureOf(owner, computer.installedOs(), computer.systemRun())
                : PlayerBoot.none(owner));
        PacketDistributor.sendToPlayer(player, SessionOpenings.systemBoot(monitorPos, owner, computer));
        openSession(player, level, monitorPos, owner, computer, MonitorSessionMenu.Phase.SYSTEM_BOOT);
    }

    /**
     * Sends the client the system this machine is closing down, at the point it has reached.
     *
     * <p>The same screen as a system coming up and for the same reason: the machine is the one keeping the
     * time, so a monitor opened half way through a restart or a shut-down joins the goodbye where it is rather than
     * starting it over or missing it. After a restart the self-test follows it; after a shut-down the screen ends
     * dark.
     */
    public static void openSystemDown(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                      final IHostAddress owner, final IOsHost computer) {
        PacketDistributor.sendToPlayer(player, SessionOpenings.systemDown(monitorPos, owner, computer));
        openSession(player, level, monitorPos, owner, computer, MonitorSessionMenu.Phase.SYSTEM_BOOT);
    }

    /**
     * Sends the client the page this machine's system crashed onto, at the point it has reached, and puts it up.
     *
     * <p>The machine keeps the time here too, so a monitor opened half way through joins the page where it stands;
     * a player already on it is sent the page again, which is how a key that stopped the reboot shows on the glass.
     */
    public static void openCrash(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                 final IHostAddress owner, final IOsHost computer) {
        final CustomPacketPayload page = SessionOpenings.crash(monitorPos, owner, computer);
        if (page == null) {
            return;
        }
        PacketDistributor.sendToPlayer(player, page);
        openSession(player, level, monitorPos, owner, computer, MonitorSessionMenu.Phase.SYSTEM_CRASH);
    }

    /**
     * Opens one of a monitor's sessions: the self-test, the boot manager, a system coming up, the firmware
     * setup, an installer, or a rack's channel switch.
     *
     * <p>All of them are one menu with a phase, so the server is told when a player closes one and stops
     * counting them as watching. That is what stopped an installer's next page turning up in front of
     * somebody who had walked away from the machine.
     *
     * <p>A player already in that session on that machine is left where they are. Opening a menu tears the
     * screen down and builds it again, so doing it for every page of an installer threw away the page that had
     * just arrived and put the one before it back: what a player saw was a Next that did nothing.
     */
    public static void openSession(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                    final IHostAddress owner, final IOsHost computer,
                                    final MonitorSessionMenu.Phase phase) {
        if (MonitorSessionMenu.isShowing(player, owner, phase)) {
            return;
        }
        final Era era = computer.displayEra();
        // The machine's own name: these screens write their own headings, so nothing draws this one.
        final Component title = Hosts.nameOf(level, owner);
        player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> new MonitorSessionMenu(id, inv, monitorPos, owner, era, phase), title),
                buf -> MonitorSessionMenu.writeOpenBuffer(buf, monitorPos, owner, era, phase));
    }

    /** Sends the client the copy this machine is in the middle of, at the point the machine has reached. */
    private static void openInstallProgress(final ServerPlayer player, final Level level,
                                            final IHostAddress monitorPos, final IHostAddress owner,
                                            final IOsHost computer) {
        /*
         * The installer is the machine's, so a monitor opened halfway through is put on the page the machine has
         * reached, with the work it has already done behind it.
         */
        final CustomPacketPayload opening = SessionOpenings.installProgress(monitorPos, owner, computer);
        if (opening == null) {
            return;
        }
        PacketDistributor.sendToPlayer(player, opening);
        openSession(player, level, monitorPos, owner, computer, opening instanceof OpenInstallerPayload
                ? MonitorSessionMenu.Phase.INSTALLER : MonitorSessionMenu.Phase.INSTALL_PROGRESS);
    }

    /** Sends the client the finished installer's reboot prompt for the system it just put on the disk. */
    private static void openInstallerPrompt(final ServerPlayer player, final Level level,
                                            final IHostAddress monitorPos, final IHostAddress owner,
                                            final IOsHost computer) {
        PacketDistributor.sendToPlayer(player, SessionOpenings.installDone(monitorPos, owner, computer));
        openSession(player, level, monitorPos, owner, computer, MonitorSessionMenu.Phase.INSTALL_PROGRESS);
    }

    /** Sends the client the switch's channel bar: every machine this rack can put on the monitor. */
    public static void openKvmChannels(
            final ServerPlayer player,
            final ServerRackBlockEntity rack,
            final IHostAddress monitorPos) {
        tellKvmChannels(player, rack, monitorPos);
        openSession(player, rack.getLevel(), monitorPos, rack.hostAddress(), rack,
                MonitorSessionMenu.Phase.KVM);
    }

    /** Tells a client whose channel bar is up how the rack's machines stand now. */
    public static void tellKvmChannels(final ServerPlayer player, final ServerRackBlockEntity rack,
                                       final IHostAddress monitorPos) {
        final List<OpenKvmPayload.Channel> channels = new ArrayList<>();
        for (final int slot : rack.computerSlots()) {
            final ItemStack stack = rack.getServers().getStackInSlot(slot);
            // The machine's own name, as its desktop and the Cluster Manager show it.
            final String custom = rack.unitName(slot);
            channels.add(new OpenKvmPayload.Channel(slot,
                    custom.isEmpty() ? MonitorTexts.KVM_BAY.with(slot + 1) : Text.literal(custom),
                    rack.bayPowerOn(slot)
                            && ServerItem.build(stack) != null));
        }
        PacketDistributor.sendToPlayer(player,
                new OpenKvmPayload(
                        rack.hostAddress(), monitorPos, rack.activeChannel(), channels));
    }

    /** Sends the client the era-styled power-on self-test for the host computer on this monitor. */
    public static void openPost(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                final IHostAddress owner) {
        final BlockEntity ownerBe = Hosts.at(level, owner);
        PacketDistributor.sendToPlayer(player, SessionOpenings.post(level, monitorPos, owner,
                ownerBe instanceof IOsHost host ? host : null));
        if (ownerBe instanceof IOsHost machine) {
            openSession(player, level, monitorPos, owner, machine, MonitorSessionMenu.Phase.POST);
        }
    }

    /**
     * Boots the computer at {@code owner} on the monitor at {@code monitorPos}: opens the UI its boot target
     * calls for (firmware when there is no system, else the installed OS's desktop / terminal / network GUI).
     * Also used by the firmware boot manager after the player picks a boot entry.
     */
    public static void openBootTarget(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                      final IHostAddress owner) {
        final BlockEntity ownerBe = Hosts.at(level, owner);
        /*
         * A powered-off computer opens nothing, whichever path asked for the boot (monitor use, a firmware
         * action, a reboot): the screen simply has no signal until the machine is switched on.
         */
        if (ownerBe instanceof IOsHost gate) {
            if (!gate.isRunning()) {
                player.displayClientMessage(GameText.component(stoppedLine(gate)), true);
                return;
            }
            /*
             * Drop a live-install session whose medium was pulled out, so the boot below falls back to
             * the firmware (or the disk system) instead of resurrecting the installer shell.
             */
            gate.validateOsSession();
        }
        final BootController.BootTarget target = BootController.targetForComputer(ownerBe);
        switch (target) {
            case FIRMWARE -> openFirmwareUi(player, level, monitorPos, owner, ownerBe);
            case FULL_DESKTOP -> openDesktopUi(player, level, monitorPos, owner, ownerBe);
            case TERMINAL_ONLY -> openCommandPrompt(player, level, monitorPos, owner);
            /*
             * What a network machine opens is the space installed on it, not what the system is capable of.
             * Take the space off and the machine is a prompt, exactly as a Linux with its desktop removed is
             * a TTY; put another on and that one draws instead.
             */
            case NETWORK_GUI -> {
                if (ownerBe instanceof IOsHost machine && machine.installedSpaceId() != null) {
                    openTerminal(player, level, monitorPos, owner);
                } else {
                    openCommandPrompt(player, level, monitorPos, owner);
                }
            }
            // The Rescue Stick: its boot menu and tools, with the machine's disks as they stand.
            case RESCUE -> {
                if (ownerBe instanceof IOsHost machine) {
                    PacketDistributor.sendToPlayer(player, RescuePayloads.stateOf(owner, machine));
                    openSession(player, level, monitorPos, owner, machine, MonitorSessionMenu.Phase.RESCUE);
                }
            }
            // A player's system with a shell of its own: its own screen, as it stands now.
            case SYSTEM_SCREEN -> {
                if (ownerBe instanceof IOsHost machine && machine.systemRun() != null) {
                    PacketDistributor.sendToPlayer(player, PlayerScreenPayloads.screenOf(owner, machine.systemRun()));
                    openSession(player, level, monitorPos, owner, machine, MonitorSessionMenu.Phase.PLAYER_SCREEN);
                }
            }
        }
        /*
         * The first time an installed system comes up in front of somebody, and only then. The mark lives on the
         * disk with the system, so erasing it and installing again is a first boot again; before the mark existed
         * this fired on every single boot, which made "first boot" mean nothing at all.
         */
        if (target != BootController.BootTarget.FIRMWARE
                && ownerBe instanceof IOsHost c && c.installedOsId() != null
                && (c.console() == null || c.console().liveInstall() == null)
                && !c.systemWelcome().seen()) {
            c.setSystemWelcome(c.systemWelcome().met());
            JscTriggers.OS_FIRST_BOOT.get()
                    .trigger(player, c.installedOsId());
        }
        if (target != BootController.BootTarget.FIRMWARE && ownerBe instanceof IOsHost c && c.installedOs() != null) {
            // A family counted whichever of its releases came up: any Solarix, any PK-UX.
            JscEvents.award(player, JscEvents.FAMILY_BOOTED, c.installedOs().platform().serializedName());
            // Of course it runs NetBSD: every kind of processor it comes up on counts toward the five.
            if (NETBSD.equals(c.installedOsId()) && !c.processorIsa().isEmpty()) {
                JscEvents.award(player, JscEvents.NETBSD_BOOTED, KernelNames.netBsdFamily(c.processorIsa()));
            }
        }
    }

    /**
     * Opens the firmware setup on the monitor regardless of an installed OS (a restart into setup). At a maker's own
     * firmware the machine then stands, whatever it was running ended as by a restart, and starts nothing until it is
     * told what; a machine whose firmware has no setup at all only starts over.
     */
    public static void openFirmware(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                    final IHostAddress owner) {
        final BlockEntity ownerBe = Hosts.at(level, owner);
        if (ownerBe instanceof IOsHost machine && machine.firmwareHouse().own()
                && entryFor(machine, false) != Entry.FIRMWARE) {
            machine.setNeedsPost(true);
            if (!machine.firmwareHouse().hasSetup()) {
                openPost(player, level, monitorPos, owner);
                return;
            }
            machine.setNeedsPost(false);
            machine.standAtFirmware();
        }
        JscEvents.award(player, JscEvents.FIRMWARE_SETUP);
        openFirmwareUi(player, level, monitorPos, owner, ownerBe);
    }

    /** Sends the client the era-correct firmware setup screen for the host computer. */
    private static void openFirmwareUi(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                       final IHostAddress owner, final BlockEntity ownerBe) {
        PacketDistributor.sendToPlayer(player, SessionOpenings.firmware(level, monitorPos, owner,
                ownerBe instanceof IOsHost host ? host : null));
        if (ownerBe instanceof IOsHost machine) {
            openSession(player, level, monitorPos, owner, machine, MonitorSessionMenu.Phase.FIRMWARE);
        }
    }

    /** Opens the desktop shell (a real container menu) for the host's installed FULL_DESKTOP OS. */
    private static void openDesktopUi(final ServerPlayer player, final Level level, final IHostAddress monitorPos,
                                      final IHostAddress owner, final BlockEntity ownerBe) {
        if (ownerBe instanceof IOsHost c && c.installedOsId() != null) {
            final String name = Hosts.nameOf(level, owner).getString();
            final ResourceLocation osId = c.installedOsId();
            final Component title = Hosts.nameOf(level, owner);
            /*
             * What the machine may promise, its RAM and the swap behind it (computers/docs/design/hardware.md), and
             * what its system, desktop and services already hold: the desktop weighs the windows it opens against
             * the rest, and a Frames warns once nine tenths of it is promised.
             */
            final int ramTotalMb = c.ramLedger().promisableMb();
            final int ramReservedMb = c.ramReservedMb();
            /*
             * The desktop environment: the OS's bundled one (Frames) or the Linux package installed.
             * The desktop this session booted, not whatever is on disk right now: a package installed
             * since the machine came up belongs to the next boot.
             */
            final ResourceLocation desktopId =
                    c.bootedDesktopId() != null ? c.bootedDesktopId() : osId;
            // The machine's era, which says what each window it opens holds.
            final Era era = c.displayEra();
            player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new DesktopMenu(
                            id, inv, monitorPos, owner, osId, desktopId, name, ramTotalMb, ramReservedMb, era),
                    title),
                    buf -> DesktopMenu.writeOpenBuffer(
                            buf, monitorPos, owner, osId, desktopId, name, ramTotalMb, ramReservedMb, era,
                            DesktopWindowsPayload.of(owner, c.openWindows(), c.desktopWorkspace()),
                            c.console() == null ? 0 : DesktopListings.scaleOf(c, c.console().settings())));
            // A Linux system with more than one desktop greets first, until it is logged in through this start.
            final GreeterPayload greeter = GreeterPayload.dueAt(c, owner, name);
            if (greeter != null) {
                PacketDistributor.sendToPlayer(player, greeter);
            }
            // A qPhone in the player's pocket hands a quinceOS computer its open note and its music by Continuity.
            if (level instanceof ServerLevel serverLevel) {
                Continuity.sat(player, serverLevel, owner, c);
            }
        }
    }

    /** Opens the Command Prompt (the sole shell of a terminal-only OS) on this monitor for its host. */
    private static void openCommandPrompt(final ServerPlayer player, final Level level,
                                          final IHostAddress monitorPos, final IHostAddress owner) {
        if (Hosts.at(level, owner) instanceof IOsHost host) {
            final Era era = host.displayEra();
            final Component title = Hosts.nameOf(level, owner);
            /*
             * A system met at a Unix prompt gets a login banner and a prompt in its shell's shape: tell the
             * client which shell, host name and system it is, and what that system runs on, so it can draw
             * them before the first command round-trip.
             */
            final OsDef os = host.installedOs();
            final LiveInstallState live =
                    host.console() == null ? null : host.console().liveInstall();
            final boolean posix = ServerCliComputer.shellFamilyOf(host)
                    == ShellFamily.POSIX;
            final ConsoleIdentity console;
            if (live != null) {
                // A booted live medium: a root shell on the installer, named after the medium.
                console = new ConsoleIdentity(null, true, live.hostname(),
                        live.distro().shown() + " live",
                        Platform.LINUX, host.processorBits(), true);
            } else {
                final ServerCliComputer facade = posix
                        && host instanceof IComputerTerminalHost terminalHost
                        && level instanceof ServerLevel serverLevel
                        ? new ServerCliComputer(terminalHost, serverLevel) : null;
                // Every family has a machine's name for the line that says which machine this is, DOS's too.
                console = new ConsoleIdentity(posix && os != null ? os.shell() : null, false,
                        host instanceof IComputerTerminalHost named ? named.hostname() : "",
                        os == null ? "" : os.displayName(), os == null ? null : os.platform(),
                        host.processorBits(), facade == null || facade.hasManual(),
                        os == null ? "" : os.id().getPath());
            }
            /*
             * Each platform gets its own console screen: the Linux TTY (installed distributions and live
             * media), the MC-DOS terminal and the network system's, never each other's.
             */
            final boolean tty = posix || live != null;
            // Frames 95 restarted in MC-DOS mode is at MC-DOS's own prompt.
            final boolean dos = !tty && os != null && (os.platform() == Platform.MC_DOS
                    || host.console() != null && host.console().dosMode());
            final boolean net = !tty && os != null
                    && os.platform() == Platform.MC_NET;
            // Which run of the machine this terminal belongs to, so it does not come up showing another's lines.
            final long session = host.console() == null ? 0L : host.console().session();
            // The machine's display scale, which its text is drawn at as its desktop is.
            final int scale = host.console() == null ? 0 : host.console().settings().guiScale();
            player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> tty
                            ? new LinuxTtyMenu(id, inv, monitorPos, owner, era, console, session, scale)
                            : dos
                                    ? new DosTerminalMenu(id, inv, monitorPos, owner, era, console, session, scale)
                                    : net
                                            ? new NetTerminalMenu(id, inv, monitorPos, owner, era, console, session,
                                                    scale)
                                            : new CommandPromptMenu(id, inv, monitorPos, owner, era, console,
                                                    session, scale),
                    title),
                    buf -> CommandPromptMenu.writeOpenBuffer(buf, monitorPos, owner, era, console, session, scale));
        }
    }

    private static void openTerminal(final ServerPlayer player, final Level level,
                                     final IHostAddress monitorPos, final IHostAddress owner) {
        final BlockEntity ownerBe = Hosts.at(level, owner);
        if (ownerBe instanceof IComputerTerminalHost host) {
            final Component title = Hosts.nameOf(level, owner);
            /*
             * Reopen on the tab the player last used here (persisted on the Monitor), unless it is not there any
             * more. Settled here, once, so the menu the server keeps and the one the client is told to build agree.
             */
            final int lastTab = monitorPos.blockPos() != null
                    && level.getBlockEntity(monitorPos.blockPos()) instanceof MonitorBlockEntity monitor
                    ? monitor.lastTab() : ComputerTerminalMenu.TAB_NETWORK;
            final int initialTab = level instanceof ServerLevel server
                    ? ComputerTerminalMenu.openingTab(host, server, lastTab) : lastTab;
            /*
             * Which space is drawing goes with the window, because the console that knows it never leaves
             * the server. A machine that is not a network machine at all sends none and gets the terminal
             * the mod has always drawn here, which is what every desktop's Network Interactor is.
             */
            final ResourceLocation spaceId = ownerBe instanceof IOsHost machine
                    ? machine.installedSpaceId() : null;
            /*
             * What the system calls itself goes with the window too, because the prompt inside the space
             * greets with it and the client cannot read a disk it is not holding.
             */
            final OsDef running = ownerBe instanceof IOsHost machine ? machine.installedOs() : null;
            final String systemName = running == null ? "" : running.displayName();
            // And the machine's id, which its Local header shows by its title and the client cannot work out.
            final String machineId = host.machineId();
            player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new ComputerTerminalMenu(id, inv, host, owner, monitorPos, initialTab,
                            spaceId, systemName, machineId),
                    title),
                    buf -> ComputerTerminalMenu.writeOpenBuffer(buf, monitorPos, owner, initialTab, spaceId,
                            systemName, machineId));
        }
    }

    private InteractionResult openScreen(final Level level, final BlockPos pos, final Player player,
                                         final MonitorBlockEntity monitor) {
        // A monitor switched off shows nothing, whatever is behind it, and says so rather than staying silent.
        if (!level.isClientSide() && !monitor.switchedOn()) {
            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(GameText.component(MonitorTexts.OFF), true);
            }
            return InteractionResult.SUCCESS;
        }
        final BlockPos ownerAt = monitor.ownerPos();
        if (ownerAt == null) {
            /*
             * Explain WHY the screen is dark instead of a generic "not linked", so a missing GPU
             * (the most common cause) or a full host is obvious rather than silent.
             */
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                serverPlayer.displayClientMessage(diagnoseUnlinked(level, pos), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        /*
         * The monitor mirrors the linked computer's OS: the screen depends on the installed OS, not on
         * the monitor. The desktop, terminal and network GUI are all server-opened container menus; the
         * firmware setup is a client-only screen the server requests via OpenComputerUiPayload; with no
         * OS the screen stays dark with a hint.
         */
        if (level.isClientSide()) {
            // The server (which alone knows the installed OS) decides and opens the right screen.
            return InteractionResult.SUCCESS;
        }
        if (player instanceof ServerPlayer serverPlayer) {
            // A monitor its computer disabled is dark to it, and opens none of its screens.
            if (Loaded.blockEntity(level, ownerAt) instanceof IPeripheralOwner linkedTo
                    && linkedTo.isDisabled(pos.asLong())) {
                serverPlayer.displayClientMessage(GameText.component(MonitorTexts.DISABLED), true);
                return InteractionResult.SUCCESS;
            }
            // A monitor its computer's video memory has no room for stays dark, and says why.
            if (monitor.starved()) {
                serverPlayer.displayClientMessage(GameText.component(MonitorTexts.NO_VRAM.with(
                        VramLedger.label(monitor.starvedNeedKb()), VramLedger.label(monitor.starvedFreeKb()))), true);
                return InteractionResult.SUCCESS;
            }
            sitDown(serverPlayer, level, monitor, Hosts.addressAt(level, ownerAt));
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Sits a player down at {@code screen}, a monitor or a computer's own glass, in front of {@code owner}, its own
     * machine: what a click on the screen does once it has something to show.
     */
    public static void sitDown(final ServerPlayer player, final Level level, final IScreen screen,
                               final IHostAddress owner) {
        final IHostAddress at = screen.screenAddress();
        /*
         * One screen, one keyboard: whoever is at it keeps it. Asked before anything else, because what follows ends
         * the remote session the screen holds and opens a session over the one being read.
         */
        final Player using = IMonitorMenu.userOf(player.serverLevel().players(), at, player);
        if (using != null) {
            player.displayClientMessage(GameText.component(
                    MonitorTexts.IN_USE.with(using.getGameProfile().getName())), true);
            return;
        }
        // Using the screen directly always means "show me MY machine": any remote session it was holding ends here.
        screen.setRemoteSession(null);
        MachineOperators.note(Hosts.at(level, owner), player);
        bootOrPost(player, level, at, owner);
    }

    private static Component diagnoseUnlinked(final Level level, final BlockPos monitorPos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return GameText.component(MonitorTexts.UNLINKED);
        }
        final OptionalLong host =
                PeripheralLinks.discoverOwner(serverLevel, monitorPos.asLong());
        if (host.isEmpty()) {
            return GameText.component(MonitorTexts.NO_COMPUTER);
        }
        if (Loaded.blockEntity(serverLevel, BlockPos.of(host.getAsLong())) instanceof IPeripheralOwner owner) {
            if (owner instanceof AbstractModularCabinetBlockEntity cabinet && cabinet.seenOnItsConsole()) {
                return GameText.component(MonitorTexts.SEEN_ON_ITS_CONSOLE.with(
                        GameText.of(cabinet.getBlockState().getBlock().getName())));
            }
            final int outputs = owner.ports(PortKind.VIDEO);
            if (outputs <= 0) {
                return GameText.component(MonitorTexts.NO_GPU);
            }
            if (owner.portsInUse(PortKind.VIDEO) >= outputs) {
                return GameText.component(MonitorTexts.AT_CAPACITY);
            }
        }
        return GameText.component(MonitorTexts.UNLINKED);
    }

    /*
     * Why a stopped machine shows nothing: powered off, switched on with parts that do not make a computer, which only
     * beeps, or with a board that has no firmware, which only turns its fans; telling those apart keeps a player who
     * did press the switch from thinking it did not take.
     */
    private static TextKey stoppedLine(final IOsHost computer) {
        if (computer instanceof AbstractComputerBlockEntity machine && machine.poweredUp()
                && machine.firmwareMissing()) {
            return MonitorTexts.NO_FIRMWARE;
        }
        return computer instanceof AbstractComputerBlockEntity machine && machine.isManualOn()
                ? MonitorTexts.BUILD_INCOMPLETE : MonitorTexts.NO_POWER;
    }
}
