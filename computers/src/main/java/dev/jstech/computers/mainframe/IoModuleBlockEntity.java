/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.block.DeviceFront;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.hardware.PartFitting;
import dev.jstech.computers.os.media.DiscTray;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.text.GameText;
import dev.jstech.core.util.BlockDrops;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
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
        implements IModuleDisks, ConsoleJumper.IJumpered {

    private final FieldItemHandler media = fields().items("Media", SLOTS).save().toClient().slotLimit(1)
            .accepts(this::accepts).onChange(slot -> moved());
    private final DiscTray[] trays = new DiscTray[BAYS];
    /* The side the console cable leaves it by, by its ordinal; -1 for none. */
    private final IntField jumper = fields().integer("Jumper", -1).save().toClient();
    /* The length of cable the jumper was made of, when it was put in from here. */
    private final FieldItemHandler jumperCable = fields().items("JumperCable", 1).save();

    /** Its two bays, top first. */
    public static final int BAYS = 2;
    /** The most USB ports one has. */
    public static final int PORTS = 4;
    /* Its bays' slots, then its ports'. */
    private static final int SLOTS = BAYS + PORTS;
    /*
     * Each style's two bays as its era's cases hold them, and its USB ports, the house styles as the era they stand
     * in; the Advanced's cases have no bay, so its module keeps the Standard's hot-swap caddies.
     */
    private static final Map<MainframeStyle, Front> FRONTS = fronts();
    /* Its front, in model pixels: across from its left as it is seen, up from its foot. */
    private static final double FRONT_LEFT = 2.0;
    private static final double FRONT_RIGHT = 14.0;
    private static final double[] BAY_TOP = {25.5, 21.0};
    private static final double BAY_HEIGHT = 2.6;
    private static final double USB_BOTTOM = 14.5;
    private static final double USB_TOP = 17.0;
    private static final double PORT_PITCH = 3.0;
    private static final double PERIPHERAL_LEFT = 10.5;
    private static final double PERIPHERAL_RIGHT = 13.5;
    private static final double PERIPHERAL_BOTTOM = 10.5;
    private static final double PERIPHERAL_TOP = 12.3;
    /* Sixty-fourths of a block in a model pixel. */
    private static final double SIXTY_FOURTHS = 4.0;
    private static final double BLOCK_PIXELS = 16.0;

    public IoModuleBlockEntity(final BlockPos pos, final BlockState state) {
        super(MainframeModules.IO_BE.get(), pos, state);
        for (int bay = 0; bay < BAYS; bay++) {
            trays[bay] = new DiscTray(fields(), "Bay" + bay);
        }
    }

    /** The drive in bay {@code bay}, or none for an empty bay. */
    @Nullable
    public BayDriveSpec.Kind kind(final int bay) {
        return bay >= 0 && bay < BAYS ? FRONTS.get(style()).bays()[bay] : null;
    }

    /** How many USB ports it has. */
    public int ports() {
        return FRONTS.get(style()).ports();
    }

    /** The tray of bay {@code bay}. */
    public DiscTray tray(final int bay) {
        return trays[bay];
    }

    /** What lies in slot {@code slot}: a bay's disc or disk, then a port's stick. */
    public ItemStack held(final int slot) {
        return media.getStackInSlot(slot);
    }

    /** The disc the drive in bay {@code bay} reads: one on its tray with the tray in; nothing otherwise. */
    public ItemStack readable(final int bay) {
        final BayDriveSpec.Kind kind = kind(bay);
        final ItemStack disc = held(bay);
        return kind != null && kind.reads() != null && trays[bay].reads(disc) ? disc : ItemStack.EMPTY;
    }

    /** The stick in port {@code port}, or nothing. */
    public ItemStack stick(final int port) {
        return port >= 0 && port < ports() ? held(BAYS + port) : ItemStack.EMPTY;
    }

    /** The slot of port {@code port}. */
    public static int portSlot(final int port) {
        return BAYS + port;
    }

    /**
     * What a screen's eject does with slot {@code slot}: an optical drive opens its tray, the disc waiting on it; a
     * stick is handed to the player.
     */
    public void eject(final int slot, final ServerLevel level, final ServerPlayer player) {
        if (slot < BAYS) {
            if (!trays[slot].isOpen()) {
                trays[slot].press(level, getBlockPos());
            }
            return;
        }
        give(player, media.extractItem(slot, 1, false));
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

    /** Used as on a PC: the bay, the port or the peripheral port the player's look lands on. */
    @Override
    public ItemInteractionResult used(final ItemStack held, final BlockPos clicked, final Player player,
                                      final InteractionHand hand, final BlockHitResult hit) {
        final int height = clicked.getY() - getBlockPos().getY();
        // Only its two front blocks have a front to press: its origin and the block over it.
        final boolean front = clicked.equals(getBlockPos()) || clicked.equals(getBlockPos().above());
        final double[] at = front ? DeviceFront.point(facing(), clicked, hit, player.getEyePosition(), 0) : null;
        if (at == null || !(level instanceof ServerLevel server)) {
            return at == null ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : ItemInteractionResult.SUCCESS;
        }
        final double across = at[0] / SIXTY_FOURTHS;
        final double up = (height + 1) * BLOCK_PIXELS - at[1] / SIXTY_FOURTHS;
        if (within(across, up, PERIPHERAL_LEFT, PERIPHERAL_RIGHT, PERIPHERAL_BOTTOM, PERIPHERAL_TOP)) {
            return ConsoleJumper.use(server, this, held, player);
        }
        for (int bay = 0; bay < BAYS; bay++) {
            if (kind(bay) != null && within(across, up, FRONT_LEFT, FRONT_RIGHT, BAY_TOP[bay] - BAY_HEIGHT,
                    BAY_TOP[bay])) {
                return bay(server, bay, held, player);
            }
        }
        if (up >= USB_BOTTOM && up <= USB_TOP && across >= FRONT_LEFT) {
            final int port = (int) ((across - FRONT_LEFT) / PORT_PITCH);
            if (port < ports()) {
                return port(server, port, held, player);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void spill(final ServerLevel level) {
        BlockDrops.spill(level, getBlockPos(), media);
        BlockDrops.spill(level, getBlockPos(), jumperCable);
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

    /* What goes in slot {@code slot}: a disc its drive reads, a disk of its era in a hot-swap bay, a port's stick. */
    private boolean accepts(final int slot, final ItemStack stack) {
        if (slot >= BAYS) {
            return slot - BAYS < ports() && stack.getItem() instanceof FormattedMediaItem stick
                    && stick.format() == MediaFormat.USB;
        }
        final BayDriveSpec.Kind kind = kind(slot);
        if (kind == BayDriveSpec.Kind.HOT_SWAP) {
            final MainframeBlockEntity mainframe = mainframe();
            return mainframe != null ? mainframe.acceptsDisk(stack) : HardwareRegistry.disk(stack) != null
                    && PartFitting.diskFits(HardwareRegistry.disk(stack), style().era());
        }
        return kind != null && stack.getItem() instanceof FormattedMediaItem disc && disc.format().onTray()
                && kind.reads().accepts(disc.format());
    }

    /* A disc, a disk or a stick went in or out: the Mainframe sees its drives and disks again. */
    private void moved() {
        partsChanged();
        fields().syncToClients();
    }

    /* The bay's eject button, its tray, or its caddy. */
    private ItemInteractionResult bay(final ServerLevel server, final int bay, final ItemStack held,
                                      final Player player) {
        if (kind(bay) == BayDriveSpec.Kind.HOT_SWAP) {
            return swap(server, bay, held, player);
        }
        final DiscTray tray = trays[bay];
        if (!held.isEmpty() && accepts(bay, held)) {
            if (!tray.isOpen()) {
                player.displayClientMessage(GameText.component(DiscTray.CLOSED), true);
            } else if (held(bay).isEmpty()) {
                putIn(server, bay, held, player);
            }
            return ItemInteractionResult.SUCCESS;
        }
        if (held.isEmpty() && player.isShiftKeyDown() && tray.isOpen() && !held(bay).isEmpty()) {
            give(player, media.extractItem(bay, 1, false));
            return ItemInteractionResult.SUCCESS;
        }
        tray.press(server, getBlockPos());
        fields().syncToClients();
        return ItemInteractionResult.SUCCESS;
    }

    /* A hot-swap bay: a disk slides in with the disk in the hand, out with the hand empty while sneaking. */
    private ItemInteractionResult swap(final ServerLevel server, final int bay, final ItemStack held,
                                       final Player player) {
        if (held.isEmpty() && player.isShiftKeyDown() && !held(bay).isEmpty()) {
            give(player, media.extractItem(bay, 1, false));
            Audio.at(server, getBlockPos(), ComputingSounds.RACK_SLIDE_OUT);
        } else if (!held.isEmpty() && held(bay).isEmpty() && accepts(bay, held)) {
            putIn(server, bay, held, player);
        }
        return ItemInteractionResult.SUCCESS;
    }

    /* A port: a stick plugs in with the stick in the hand, comes out with the hand empty while sneaking. */
    private ItemInteractionResult port(final ServerLevel server, final int port, final ItemStack held,
                                       final Player player) {
        final int slot = portSlot(port);
        if (held.isEmpty() && player.isShiftKeyDown() && !held(slot).isEmpty()) {
            give(player, media.extractItem(slot, 1, false));
        } else if (!held.isEmpty() && held(slot).isEmpty() && accepts(slot, held)) {
            putIn(server, slot, held, player);
        }
        return ItemInteractionResult.SUCCESS;
    }

    private void putIn(final ServerLevel server, final int slot, final ItemStack held, final Player player) {
        media.setStackInSlot(slot, held.copyWithCount(1));
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        Audio.at(server, getBlockPos(), ComputingSounds.RACK_SLIDE_IN);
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

    private static boolean within(final double across, final double up, final double left, final double right,
                                  final double bottom, final double top) {
        return across >= left && across <= right && up >= bottom && up <= top;
    }

    private static void give(final Player player, final ItemStack out) {
        if (!out.isEmpty() && !player.addItem(out)) {
            player.drop(out, false);
        }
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
