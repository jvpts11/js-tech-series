/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.block.CaseFrontClicks;
import dev.jstech.computers.block.DeviceFront;
import dev.jstech.computers.blockentity.FrontMachine;
import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.hardware.PartFitting;
import dev.jstech.computers.item.ColdkeyItem;
import dev.jstech.computers.os.media.CaddyRide;
import dev.jstech.computers.os.media.DiscTray;
import dev.jstech.computers.os.media.EjectButton;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.FrontMoves;
import dev.jstech.computers.os.media.IDriveFront;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.registry.ItemSecrets;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.util.BlockDrops;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * A Mainframe's I/O Module (computers/docs/design/computers.md): the era's two drive bays with their trays, its USB
 * ports and the peripheral port, built of the small computers' case-front parts and used as on a PC. An optical drive's
 * eject button opens and closes its tray, a disc goes on an open tray and comes off it with the hand empty while
 * sneaking; a hot-swap bay takes a disk, which the Mainframe uses as its own; a stick plugs into a port and comes out
 * the same way. Its Mainframe's system reads its discs and sticks as drives of its own. The console cable runs from its
 * peripheral port to the Console Module beside it.
 */
public class IoModuleBlockEntity extends AbstractMainframeModuleBlockEntity
        implements IModuleDisks, IDriveFront, ConsoleJumper.IJumpered {

    /* A Coldkey in a port is seen there by everybody near, and its key told to none of them. */
    private final FieldItemHandler media = fields().items("Media", SLOTS).save().toClient(ItemSecrets::shown)
            .slotLimit(1).accepts(this::accepts).onChange(this::moved).onLoad(this::settle);
    private final DiscTray[] trays = new DiscTray[BAYS];
    /* What goes in and out of the slots, heard and told to the Mainframe's system. */
    private final FrontMoves moves = new FrontMoves(this, SLOTS);
    /* Which bays' parts the Mainframe is working, one bit a bay, worked out on the server and told to the client. */
    private final DerivedInt working = fields().derived("BayReading", this::workingNow).toClient();
    /* On the client, each hot-swap bay's caddy, drawn riding in and out with its disk. */
    private final CaddyRide caddies = new CaddyRide(this);
    /* The side the console cable leaves it by, by its ordinal; -1 for none. */
    private final IntField jumper = fields().integer("Jumper", -1).save().toClient();
    /* The length of cable the jumper was made of, when it was put in from here. */
    private final FieldItemHandler jumperCable = fields().items("JumperCable", 1).save();
    /* Whether the module is being broken, when what it holds leaves without the sound of an eject. */
    private boolean breaking;

    /** The most USB ports one has. */
    public static final int PORTS = 4;
    /* Its bays' slots, then its ports'. */
    private static final int SLOTS = BAYS + PORTS;
    /*
     * Each style's two bays as its era's cases hold them, and its USB ports, the house styles as the era they stand
     * in; the Advanced's cases have no bay, so its module keeps the Standard's hot-swap caddies.
     */
    private static final Map<MainframeStyle, Front> FRONTS = fronts();

    public IoModuleBlockEntity(final BlockPos pos, final BlockState state) {
        super(MainframeModules.IO_BE.get(), pos, state);
        for (int bay = 0; bay < BAYS; bay++) {
            trays[bay] = new DiscTray(fields(), "Bay" + bay);
        }
    }

    /**
     * The I/O Module whose front the block at {@code pos} carries, its origin or the block over it, or none for any
     * other block, a module's back blocks among them.
     */
    @Nullable
    public static IoModuleBlockEntity frontAt(final BlockGetter level, final BlockPos pos) {
        final BlockEntity found = level.getBlockEntity(pos);
        if (found instanceof IoModuleBlockEntity module) {
            return module;
        }
        final BlockPos origin = found instanceof MainframeModulePartBlockEntity part ? part.originPos() : null;
        return origin != null && pos.equals(origin.above())
                && level.getBlockEntity(origin) instanceof IoModuleBlockEntity module ? module : null;
    }

    /** Where each part of its front lies. */
    public IoModuleLayout layout() {
        return IoModuleLayout.of(style());
    }

    /** The block its front is counted from: its upper front one, whose top left is the front's. */
    public BlockPos top() {
        return getBlockPos().above();
    }

    /**
     * Where the look from {@code eye} through {@code hit}, on the block of its front at {@code clicked}, meets the
     * plane {@code depth} sixty-fourths behind its face, as its {@link #layout} counts; null when the look landed on
     * another face or on a part standing out of it.
     */
    @Nullable
    public double[] point(final BlockPos clicked, final BlockHitResult hit, final Vec3 eye, final int depth) {
        final double[] at = DeviceFront.point(facing(), clicked, hit, eye, depth);
        return at == null || clicked.equals(top()) ? at : new double[] {at[0], at[1] + EjectButton.FRONT};
    }

    /** The boxes of the sticks and the open trays standing out of it, in the block its front is counted from. */
    public List<AABB> standingBoxes() {
        return CaseFrontClicks.boxes(CaseFrontClicks.standing(this, layout()), layout(), facing());
    }

    @Override
    public int bays() {
        return BAYS;
    }

    @Override
    public int ports() {
        return FRONTS.get(style()).ports();
    }

    /** The drive in bay {@code bay}, or none for an empty bay. */
    @Override
    @Nullable
    public BayDriveSpec.Kind kind(final int bay) {
        return bay >= 0 && bay < BAYS ? FRONTS.get(style()).bays()[bay] : null;
    }

    @Override
    public DiscTray tray(final int bay) {
        return trays[bay];
    }

    @Override
    public boolean reading(final int bay) {
        final BayDriveSpec.Kind kind = kind(bay);
        return kind != null && kind.reads() != null && works(bay);
    }

    /**
     * Whether its Mainframe is working the part in bay {@code bay}, a drive whose disc it installs from or the disk it
     * runs on, as the bay's lamp shows by blinking. Both sides answer alike.
     */
    public boolean works(final int bay) {
        return (working.getAsInt() & (1 << bay)) != 0;
    }

    /** Its hot-swap bays' caddies, as the client draws them. */
    public CaddyRide caddies() {
        return caddies;
    }

    /** What lies in slot {@code slot}: a bay's disc or disk, then a port's stick. */
    @Override
    public ItemStack held(final int slot) {
        return media.getStackInSlot(slot);
    }

    /**
     * What goes in slot {@code slot}: a disc its drive reads, a disk of its era in a hot-swap bay, a USB flash drive or
     * a Vaultis Coldkey in a port.
     */
    @Override
    public boolean accepts(final int slot, final ItemStack stack) {
        if (slot >= BAYS) {
            return slot - BAYS < ports() && (stack.getItem() instanceof FormattedMediaItem stick
                    && stick.format() == MediaFormat.USB || stack.getItem() instanceof ColdkeyItem);
        }
        final BayDriveSpec.Kind kind = kind(slot);
        if (kind == BayDriveSpec.Kind.HOT_SWAP) {
            final AbstractModularCabinetBlockEntity mainframe = mainframe();
            return mainframe != null ? mainframe.acceptsDisk(stack) : HardwareRegistry.disk(stack) != null
                    && PartFitting.diskFits(HardwareRegistry.disk(stack), style().era());
        }
        return kind != null && stack.getItem() instanceof FormattedMediaItem disc && disc.format().onTray()
                && kind.reads().accepts(disc.format());
    }

    @Override
    public ItemStack insert(final int slot, final ItemStack stack) {
        return media.insertItem(slot, stack, false);
    }

    /** Its slots, as its window holds them. */
    public IItemHandlerModifiable slots() {
        return media;
    }

    /**
     * Whether slot {@code slot} is shut to a hand now: a drive with its tray in, or one its Mainframe is reading. A
     * disk in a hot-swap bay and a stick in a port come out at any time, as on the module itself.
     */
    public boolean shut(final int slot) {
        final BayDriveSpec.Kind kind = kind(slot);
        return kind != null && kind.reads() != null && (!tray(slot).isOpen() || reading(slot));
    }

    /** What slot {@code slot} holds is about to come out by its window: a disk goes with all its system wrote on it. */
    public void partLeaves(final int slot) {
        if (kind(slot) == BayDriveSpec.Kind.HOT_SWAP) {
            settleDisks();
            diskLeaves(held(slot));
        }
    }

    @Override
    public ItemStack take(final int slot) {
        final ItemStack out = held(slot);
        if (!out.isEmpty()) {
            if (kind(slot) == BayDriveSpec.Kind.HOT_SWAP) {
                diskLeaves(out);
            }
            media.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return out;
    }

    @Override
    public void settleDisks() {
        final AbstractModularCabinetBlockEntity mainframe = mainframe();
        if (mainframe != null) {
            mainframe.setChanged();
        }
    }

    @Override
    @Nullable
    public Level level() {
        return level;
    }

    @Override
    public BlockPos at() {
        return getBlockPos();
    }

    @Override
    public int diskBays() {
        int bays = 0;
        for (int bay = 0; bay < BAYS; bay++) {
            bays += kind(bay) == BayDriveSpec.Kind.HOT_SWAP ? 1 : 0;
        }
        return bays;
    }

    @Override
    public ItemStack disk(final int bay) {
        final int slot = hotSwapSlot(bay);
        return slot < 0 ? ItemStack.EMPTY : held(slot);
    }

    @Override
    public void putDisk(final int bay, final ItemStack disk) {
        final int slot = hotSwapSlot(bay);
        if (slot >= 0) {
            media.setStackInSlot(slot, disk);
        }
    }

    @Override
    public void disksWritten() {
        setChanged();
    }

    /** Used as on a PC: the stick, the open tray, the button, the bay or the port the player's look lands on. */
    @Override
    public ItemInteractionResult used(final ItemStack held, final BlockPos clicked, final Player player,
                                      final InteractionHand hand, final BlockHitResult hit) {
        // Only its two front blocks have a front to press: its origin and the block over it.
        if (level == null || !clicked.equals(getBlockPos()) && !clicked.equals(top())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        final List<CaseFrontClicks.StandingPart> parts = CaseFrontClicks.standing(this, layout());
        final int part = clicked.equals(top()) ? DeviceFront.partAt(CaseFrontClicks.boxes(parts, layout(), facing()),
                clicked, hit.getLocation()) : -1;
        if (part >= 0) {
            CaseFrontClicks.clickStanding(this, parts.get(part), held, player);
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        final double[] at = point(clicked, hit, player.getEyePosition(), 0);
        if (at == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (layout().peripheral().contains(at[0], at[1])) {
            return level instanceof ServerLevel server ? ConsoleJumper.use(server, this, held, player)
                    : ItemInteractionResult.SUCCESS;
        }
        final double[] ahead = point(clicked, hit, player.getEyePosition(), -CaseFrontClicks.TRAY_REACH);
        return CaseFrontClicks.click(this, layout(), at, ahead, held, player)
                ? ItemInteractionResult.sidedSuccess(level.isClientSide())
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void spill(final ServerLevel server) {
        for (int bay = 0; bay < diskBays(); bay++) {
            diskLeaves(disk(bay));
        }
        breaking = true;
        BlockDrops.spill(server, getBlockPos(), media);
        BlockDrops.spill(server, getBlockPos(), jumperCable);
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
        partsChanged();
    }

    @Override
    public void keepCable(final ItemStack cable) {
        jumperCable.setStackInSlot(0, cable);
    }

    @Override
    public ItemStack jumperCable() {
        return jumperCable.extractItem(0, jumperCable.getStackInSlot(0).getCount(), false);
    }

    @Override
    protected void beforeClientUpdate() {
        super.beforeClientUpdate();
        caddies.beforeClientUpdate();
    }

    @Override
    protected void afterClientUpdate() {
        super.afterClientUpdate();
        caddies.afterClientUpdate();
    }

    /*
     * Slot {@code slot} changed: a disk, a disc or a stick that came or went, and the Mainframe sees its drives and
     * its disks again; a disk its system only wrote to in place is the same disk, and nothing came or went.
     */
    private void moved(final int slot) {
        final ServerLevel server = !breaking && level instanceof ServerLevel in ? in : null;
        final FrontMoves.Move move = moves.changed(slot, server);
        if (server == null) {
            return;
        }
        setChanged();
        fields().syncToClients();
        final AbstractModularCabinetBlockEntity mainframe = mainframe();
        if (mainframe == null) {
            return;
        }
        if (move != null && move.disk()) {
            // A disk in or out is a part put in or taken out, as on the assembly screen.
            mainframe.moduleHardwareChanged();
        } else {
            mainframe.moduleMediaChanged();
        }
        if (move != null) {
            FrontMachine.deviceMoved(mainframe, server, move.in());
        }
    }

    private void settle() {
        moves.settle();
    }

    /* Which bays' parts its Mainframe is working now, one bit a bay; an empty front asks nobody. */
    private int workingNow() {
        boolean any = false;
        for (int bay = 0; bay < BAYS; bay++) {
            any |= !held(bay).isEmpty();
        }
        final AbstractModularCabinetBlockEntity mainframe = any ? mainframe() : null;
        return mainframe == null ? 0 : FrontMachine.working(mainframe, this);
    }

    /* The slot of the {@code bay}th hot-swap bay, or -1. */
    private int hotSwapSlot(final int bay) {
        int seen = 0;
        for (int slot = 0; slot < BAYS; slot++) {
            if (kind(slot) == BayDriveSpec.Kind.HOT_SWAP && seen++ == bay) {
                return slot;
            }
        }
        return -1;
    }

    private static Map<MainframeStyle, Front> fronts() {
        final Front vintage = new Front(new BayDriveSpec.Kind[] {BayDriveSpec.Kind.CD, null}, 0);
        final Front legacy = new Front(new BayDriveSpec.Kind[] {BayDriveSpec.Kind.CD, BayDriveSpec.Kind.DVD}, 2);
        final Front transition = new Front(new BayDriveSpec.Kind[] {BayDriveSpec.Kind.DVD, BayDriveSpec.Kind.CD},
                PORTS);
        final Front standard = new Front(new BayDriveSpec.Kind[] {BayDriveSpec.Kind.BLU_RAY,
            BayDriveSpec.Kind.HOT_SWAP}, PORTS);
        final Front advanced = new Front(new BayDriveSpec.Kind[] {BayDriveSpec.Kind.HOT_SWAP,
            BayDriveSpec.Kind.HOT_SWAP}, PORTS);
        final Map<MainframeStyle, Front> out = new EnumMap<>(MainframeStyle.class);
        out.put(MainframeStyle.VINTAGE, vintage);
        out.put(MainframeStyle.STARFLARE, vintage);
        out.put(MainframeStyle.LEGACY, legacy);
        out.put(MainframeStyle.HYPERDOME, legacy);
        out.put(MainframeStyle.TRANSITION, transition);
        out.put(MainframeStyle.HYPERDOME_2, transition);
        out.put(MainframeStyle.STANDARD, standard);
        out.put(MainframeStyle.EXA, standard);
        out.put(MainframeStyle.ADVANCED, advanced);
        return out;
    }

    /* A style's front: the drive in each of its two bays, none for an empty one, and its USB ports. */
    private record Front(BayDriveSpec.Kind[] bays, int ports) {
    }
}
