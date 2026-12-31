/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.client.monitor.MonitorPictureCache;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.MachinePorts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.monitor.IMonitorPicture;
import dev.jstech.computers.monitor.IScreen;
import dev.jstech.computers.monitor.MonitorPicturePayload;
import dev.jstech.computers.monitor.MonitorPictures;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.live.LiveFeed;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.BlockDrops;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A Mainframe's Console Module (computers/docs/design/computers.md): a monitor over a keyboard drawer, the Mainframe's
 * own screen. It shows the Mainframe's picture once the console cable joins its video input to the I/O Module beside it
 * and the Mainframe has a video output for it: each console takes one of the Mainframe's outputs in its rows' order, so
 * two consoles want two. Without the cable or an output it says "No signal". Used with an empty hand, the player sits
 * down at it as at a monitor; with a peripheral cable, the cable goes in at its video input.
 */
@TextHolder
public class ConsoleModuleBlockEntity extends AbstractMainframeModuleBlockEntity
        implements IScreen, ConsoleJumper.IJumpered {

    /* The side the console cable leaves it by, by its id; -1 for none. */
    private final IntField jumper = fields().integer("Jumper", -1).save().toClient();
    /* The length of cable the jumper was made of, when it was put in from here. */
    private final FieldItemHandler jumperCable = fields().items("JumperCable", 1).save();
    /* What it shows, as a {@link Signal}'s id, worked out on the server and sent to the players. */
    private final IntField signal = fields().integer("Signal", Signal.NO_CABLE.id()).toClient();
    private final LiveFeed<IMonitorPicture> face = new LiveFeed<>();
    @Nullable
    private IHostAddress remoteSession;

    public static final TextKey NO_SIGNAL_CABLE = TextKey.of("jsc.mainframe_module.console.no_cable",
            "No signal: join the console's video input to the I/O Module beside it with a peripheral cable.");
    public static final TextKey NO_SIGNAL_OUTPUT = TextKey.of("jsc.mainframe_module.console.no_output",
            "No signal: the Mainframe has no free video output for this console - install a graphics card.");
    public static final TextKey NO_SIGNAL_OFF = TextKey.of("jsc.mainframe_module.console.off",
            "No signal: the Mainframe is switched off.");
    public static final TextKey NOT_DOCKED = TextKey.of("jsc.mainframe_module.not_docked",
            "This module is docked on no Mainframe of its style.");
    /* How often it tells the players near it what it shows, in ticks, as an all-in-one does. */
    private static final int FACE_INTERVAL = 10;

    public ConsoleModuleBlockEntity(final BlockPos pos, final BlockState state) {
        super(MainframeModules.CONSOLE_BE.get(), pos, state);
    }

    /** Its server tick: what it shows, and its picture told to the players near it. */
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final ConsoleModuleBlockEntity console) {
        if (level instanceof ServerLevel server) {
            console.tick(server);
        }
    }

    /** What it shows: the Mainframe's picture, or why it has none. */
    public Signal signal() {
        return Signal.byId(signal.get());
    }

    @Override
    public boolean lit() {
        return signal() == Signal.SHOWN;
    }

    @Override
    @Nullable
    public IHostAddress shownMachine() {
        final AbstractModularCabinetBlockEntity mainframe = mainframe();
        if (!lit() || mainframe == null) {
            return null;
        }
        return remoteSession != null ? remoteSession : mainframe.hostAddress();
    }

    @Override
    public boolean shows(final IHostAddress machine) {
        final AbstractModularCabinetBlockEntity mainframe = mainframe();
        return lit() && mainframe != null && (mainframe.hostAddress().equals(machine)
                || machine.equals(remoteSession));
    }

    @Override
    public void setRemoteSession(@Nullable final IHostAddress machine) {
        this.remoteSession = machine;
    }

    @Override
    @Nullable
    public MainframeSide jumper() {
        return jumper.get() < 0 ? null : MainframeSide.byId(jumper.get());
    }

    @Override
    public void setJumper(@Nullable final MainframeSide side) {
        jumper.set(side == null ? -1 : side.id());
        setChanged();
        fields().syncToClients();
    }

    @Override
    public void keepCable(final ItemStack cable) {
        jumperCable.setStackInSlot(0, cable);
    }

    @Override
    public ItemStack jumperCable() {
        return jumperCable.extractItem(0, jumperCable.getStackInSlot(0).getCount(), false);
    }

    /**
     * Used with a peripheral cable, the console cable goes in; with an empty hand while sneaking it comes out; with an
     * empty hand the player sits down at it, or is told why it has no signal.
     */
    @Override
    public ItemInteractionResult used(final ItemStack held, final BlockPos clicked, final Player player,
                                      final InteractionHand hand, final BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) {
            return ItemInteractionResult.SUCCESS;
        }
        if (ConsoleJumper.isCable(held) || held.isEmpty() && player.isShiftKeyDown()) {
            return ConsoleJumper.use(server, this, held, player);
        }
        if (!held.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        final Text why = player instanceof ServerPlayer serverPlayer ? sitDown(serverPlayer, server) : null;
        if (why != null) {
            player.displayClientMessage(GameText.component(why), true);
        }
        return ItemInteractionResult.SUCCESS;
    }

    /** Sits {@code player} down at its screen; why not when it shows nothing, or null once they sit. */
    @Nullable
    public Text sitDown(final ServerPlayer player, final ServerLevel server) {
        final AbstractModularCabinetBlockEntity mainframe = mainframe();
        if (mainframe == null) {
            return NOT_DOCKED.text();
        }
        if (signal() != Signal.SHOWN) {
            return signal().why().text();
        }
        MonitorBlock.sitDown(player, server, this, mainframe.hostAddress());
        return null;
    }

    @Override
    public void spill(final ServerLevel level) {
        BlockDrops.spill(level, getBlockPos(), jumperCable);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && level.isClientSide()) {
            MonitorPictureCache.forget(getBlockPos());
        }
    }

    /* What it shows now, sent when it changed; its picture told to the players near it, as an all-in-one's is. */
    private void tick(final ServerLevel level) {
        final Signal now = signalNow(level);
        if (now.id() != signal.get()) {
            signal.set(now.id());
            fields().syncToClients();
        }
        if (level.getGameTime() % FACE_INTERVAL == Math.floorMod(getBlockPos().asLong(), FACE_INTERVAL)) {
            face.tick(level, getBlockPos(), () -> MonitorPictures.describe(level, this),
                    (player, picture) -> PacketDistributor.sendToPlayer(player,
                            new MonitorPicturePayload(getBlockPos(), picture)));
        }
    }

    /* The cable to an I/O Module beside it, a Mainframe that runs, and an output of it for this console. */
    private Signal signalNow(final ServerLevel level) {
        final AbstractModularCabinetBlockEntity mainframe = mainframe();
        if (mainframe == null || ConsoleJumper.partner(level, this) == null) {
            return Signal.NO_CABLE;
        }
        final ComputerBuild build = mainframe.currentBuild();
        final List<ConsoleModuleBlockEntity> consoles = mainframe.modules().of(ConsoleModuleBlockEntity.class);
        if (build == null || consoles.indexOf(this) >= MachinePorts.videoOutputs(build)) {
            return Signal.NO_OUTPUT;
        }
        return mainframe.isRunning() ? Signal.SHOWN : Signal.OFF;
    }

    /** What a console shows: the Mainframe's picture, or why it has none, with the id the players' copies carry. */
    public enum Signal implements IStableId {

        SHOWN(0, NO_SIGNAL_OFF),
        NO_CABLE(1, NO_SIGNAL_CABLE),
        NO_OUTPUT(2, NO_SIGNAL_OUTPUT),
        OFF(3, NO_SIGNAL_OFF);

        private final int id;
        private final TextKey why;

        private static final StableIds<Signal> IDS = StableIds.of(Signal.class);

        Signal(final int id, final TextKey why) {
            this.id = id;
            this.why = why;
        }

        /** The signal whose id is {@code id}; no cable for a number none has. */
        public static Signal byId(final int id) {
            return IDS.byId(id, NO_CABLE);
        }

        @Override
        public int id() {
            return id;
        }

        /** What a player using the console is told while it shows this. */
        public TextKey why() {
            return why;
        }
    }
}
