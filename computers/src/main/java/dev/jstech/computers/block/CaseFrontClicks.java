/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.hardware.FrontArea;
import dev.jstech.computers.hardware.IFrontLayout;
import dev.jstech.computers.os.media.DiscTray;
import dev.jstech.computers.os.media.EjectButton;
import dev.jstech.computers.os.media.FormattedMediaItem;
import dev.jstech.computers.os.media.IDriveFront;
import dev.jstech.computers.os.media.MediaDriveType;
import dev.jstech.computers.os.media.MediaReaderBlock;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * A click on the drives and the ports of a front, a small computer's past its power button or a Mainframe's I/O
 * Module's: the eject button of the drive in each bay, which opens and closes its tray as an external drive's does; the
 * disc laid on an open tray with a click and lifted off it with a sneak-click; a USB flash drive plugged into a port
 * with a click and pulled out with a sneak-click; and a disk slid into the hot-swap bay with a click and taken out with
 * a click of an empty hand, with the machine on or off.
 *
 * <p>Each answers only where it would do something, so a click anywhere else on the front is still the machine's own: a
 * case's assembly screen, or with a sneak its side panel. What is refused says why, as the external drives do.
 */
@TextHolder
public final class CaseFrontClicks {

    /**
     * How far in front of the face an open tray reaches, in sixty-fourths, halfway along: a look at the tray standing
     * out is followed to there, so a click on the tray finds its bay from above or from the side as well as head on.
     */
    public static final int TRAY_REACH = 8;

    private static final TextKey PORT_TAKEN = TextKey.of("jsc.case_front.port_taken",
            "The port already holds a stick - sneak-click to pull it out.");
    private static final TextKey BAY_TAKEN = TextKey.of("jsc.case_front.bay_taken",
            "The bay already holds a disk - click it with an empty hand to take it out.");
    private static final TextKey NEEDS_DRIVE = TextKey.of("jsc.case_front.needs_drive",
            "No drive of this case reads %s: put a %s against the computer, or on its peripheral cable.");
    private static final TextKey DISK_REFUSED = TextKey.of("jsc.case_front.disk_refused",
            "This computer does not take that disk.");

    private CaseFrontClicks() {
    }

    /**
     * Works the part of the front the click landed on, if any part answers it: on the server it acts, on both sides
     * it says whether the click was the part's.
     *
     * @param at    where the click landed on the front, in sixty-fourths from its top left as seen
     * @param ahead where the same look crossed the plane an open tray stands out to, or null when it did not
     * @param held  what the hand holds, empty for a sneak-click, which only an empty hand makes
     * @return whether a part of the front took the click
     */
    public static boolean click(final IDriveFront front, final IFrontLayout layout, final double[] at,
                                @Nullable final double[] ahead, final ItemStack held, final Player player) {
        final int bays = Math.min(front.bays(), layout.bays().size());
        // The eject buttons answer whatever the hand holds, as a real one does.
        for (int bay = 0; bay < bays; bay++) {
            final BayDriveSpec.Kind kind = front.kind(bay);
            final EjectButton button = kind == null ? null : layout.ejectButton(bay, kind);
            if (button != null && button.pressedAt(at[0], at[1])) {
                pressEject(front, bay, player);
                return true;
            }
        }
        final int ports = Math.min(front.ports(), layout.ports().size());
        for (int port = 0; port < ports; port++) {
            if (layout.ports().get(port).contains(at[0], at[1]) && port(front, port, held, player)) {
                return true;
            }
        }
        for (int bay = 0; bay < bays; bay++) {
            final FrontArea area = layout.bays().get(bay);
            final boolean onTray = front.tray(bay).isOpen() && ahead != null && area.contains(ahead[0], ahead[1]);
            if ((area.contains(at[0], at[1]) || onTray) && bay(front, bay, held, player)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Whether what the hand holds is a medium no part of the front took: a floppy pushed at the mouth of a case that
     * has no drive behind it did nothing and said nothing. The player is told what reads it and where that goes.
     */
    public static boolean needsDrive(final ItemStack held, final Player player) {
        if (!(held.getItem() instanceof FormattedMediaItem medium)) {
            return false;
        }
        for (final MediaDriveType drive : MediaDriveType.values()) {
            if (drive.accepts(medium.format())) {
                tell(player, NEEDS_DRIVE.with(GameText.of(held.getHoverName()), drive.inSentence()));
                return true;
            }
        }
        return false;
    }

    /**
     * Works a part standing out of the front, which a look landed on out of the block: a stick in a port is worked as
     * its port, an open tray as the drive in its bay, and an open tray pushed with an empty hand slides back in, as a
     * real one does. The part takes the click whatever came of it, so a click on it never opens the case behind.
     */
    public static void clickStanding(final IDriveFront front, final StandingPart part, final ItemStack held,
                                     final Player player) {
        if (part.stick()) {
            port(front, part.index(), held, player);
            return;
        }
        final BayDriveSpec.Kind kind = front.kind(part.index());
        if (kind == null || kind == BayDriveSpec.Kind.HOT_SWAP) {
            return;
        }
        if (held.isEmpty() && !player.isShiftKeyDown()) {
            pressEject(front, part.index(), player);
        } else {
            drive(front, part.index(), kind, held, player);
        }
    }

    /**
     * What stands out of the front now: a stick in each port that holds one, and the tray of each open drive. A front
     * with nothing out allocates nothing, since this is asked every frame a look passes near.
     */
    public static List<StandingPart> standing(final IDriveFront front, final IFrontLayout layout) {
        List<StandingPart> out = List.of();
        final int ports = Math.min(front.ports(), layout.ports().size());
        for (int port = 0; port < ports; port++) {
            if (!front.stick(port).isEmpty()) {
                out = added(out, new StandingPart(true, port));
            }
        }
        final int bays = Math.min(front.bays(), layout.bays().size());
        for (int bay = 0; bay < bays; bay++) {
            final BayDriveSpec.Kind kind = front.kind(bay);
            if (kind != null && kind != BayDriveSpec.Kind.HOT_SWAP && front.tray(bay).isOpen()) {
                out = added(out, new StandingPart(false, bay));
            }
        }
        return out;
    }

    /**
     * Each part standing out of a front facing {@code facing} as the box it fills, measured in the block the front's
     * top left is counted from.
     */
    public static List<AABB> boxes(final List<StandingPart> parts, final IFrontLayout layout,
                                   final Direction facing) {
        if (parts.isEmpty()) {
            return List.of();
        }
        final List<AABB> boxes = new ArrayList<>(parts.size());
        for (final StandingPart part : parts) {
            boxes.add(part.stick()
                    ? DeviceFront.box(layout.stick(part.index()), -IFrontLayout.STICK_OUT, 0, facing)
                    : DeviceFront.box(layout.tray(part.index()), -IFrontLayout.TRAY_OUT, 0, facing));
        }
        return boxes;
    }

    /* The eject button of the drive in a bay: its tray rides out or back in, unless its machine is reading its disc. */
    private static void pressEject(final IDriveFront front, final int bay, final Player player) {
        final Level level = front.level();
        if (level == null || level.isClientSide()) {
            return;
        }
        if (front.reading(bay)) {
            tell(player, MediaReaderBlock.READING_WAIT.text());
            return;
        }
        front.tray(bay).press(level, front.at());
    }

    /* A port: a stick in the hand plugs in, a sneak-click pulls out the one plugged in. */
    private static boolean port(final IDriveFront front, final int port, final ItemStack held, final Player player) {
        final int slot = IDriveFront.portSlot(port);
        if (player.isShiftKeyDown()) {
            if (front.stick(port).isEmpty()) {
                return false;
            }
            takeOut(front, slot, player);
            return true;
        }
        if (!front.accepts(slot, held)) {
            return false;
        }
        if (!front.stick(port).isEmpty()) {
            tell(player, PORT_TAKEN.text());
            return true;
        }
        insert(front, slot, held);
        return true;
    }

    /* A bay: what the part in it does with what the hand holds, or with a sneak-click. */
    private static boolean bay(final IDriveFront front, final int bay, final ItemStack held, final Player player) {
        final BayDriveSpec.Kind kind = front.kind(bay);
        if (kind == null) {
            return false;
        }
        return kind == BayDriveSpec.Kind.HOT_SWAP ? hotSwap(front, bay, held, player)
                : drive(front, bay, kind, held, player);
    }

    /*
     * The hot-swap bay: a click with a disk the computer takes slides it in, and a click with an empty hand, sneaking
     * or not, takes the one in it out. An empty hand on an empty bay does nothing: the bay is not the case's door.
     */
    private static boolean hotSwap(final IDriveFront front, final int bay, final ItemStack held,
                                   final Player player) {
        if (held.isEmpty()) {
            if (!front.held(bay).isEmpty()) {
                // What the system wrote is on the disk before it leaves, as when it comes out on the assembly screen.
                if (isServer(front)) {
                    front.settleDisks();
                }
                takeOut(front, bay, player);
            }
            return true;
        }
        if (!DriveVolumes.isDisk(held)) {
            return false;
        }
        if (!front.held(bay).isEmpty()) {
            tell(player, BAY_TAKEN.text());
        } else if (!front.accepts(bay, held)) {
            tell(player, DISK_REFUSED.text());
        } else {
            insert(front, bay, held);
        }
        return true;
    }

    /* An internal optical drive: a disc goes on its open tray and comes off it, as on an external drive. */
    private static boolean drive(final IDriveFront front, final int bay, final BayDriveSpec.Kind kind,
                                 final ItemStack held, final Player player) {
        final DiscTray tray = front.tray(bay);
        if (player.isShiftKeyDown()) {
            if (front.held(bay).isEmpty()) {
                return false;
            }
            if (!tray.isOpen()) {
                tell(player, DiscTray.CLOSED.text());
            } else {
                takeOut(front, bay, player);
            }
            return true;
        }
        if (!(held.getItem() instanceof FormattedMediaItem disc) || !disc.format().onTray()) {
            return false;
        }
        // A refused disc says why: a silent click looks like a broken block.
        if (!front.accepts(bay, held)) {
            tell(player, MediaReaderBlock.CANNOT_READ.with(kind.reads().inSentence()));
        } else if (!tray.isOpen()) {
            tell(player, DiscTray.CLOSED.text());
        } else if (!front.held(bay).isEmpty()) {
            tell(player, MediaReaderBlock.ALREADY_HOLDS.text());
        } else {
            insert(front, bay, held);
        }
        return true;
    }

    /* One of what the hand holds goes in, on the server, which tells the hand of it. */
    private static void insert(final IDriveFront front, final int slot, final ItemStack held) {
        if (isServer(front) && front.insert(slot, held.copyWithCount(1)).isEmpty()) {
            held.shrink(1);
        }
    }

    /*
     * What a slot holds comes out, on the server, which tells the front of it: to the player, or falling by the machine
     * when the player has no room.
     */
    private static void takeOut(final IDriveFront front, final int slot, final Player player) {
        final Level level = front.level();
        if (level == null || level.isClientSide()) {
            return;
        }
        final ItemStack out = front.take(slot);
        if (out.isEmpty() || player.addItem(out)) {
            return;
        }
        final BlockPos at = front.at();
        Containers.dropItemStack(level, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, out);
    }

    /* A line on the action bar, sent by the server. */
    private static void tell(final Player player, final Text text) {
        if (!player.level().isClientSide()) {
            player.displayClientMessage(GameText.component(text), true);
        }
    }

    private static boolean isServer(final IDriveFront front) {
        final Level level = front.level();
        return level != null && !level.isClientSide();
    }

    /* A list with one more, made only once something stands out. */
    private static List<StandingPart> added(final List<StandingPart> list, final StandingPart part) {
        final List<StandingPart> out = list.isEmpty() ? new ArrayList<>(2) : list;
        out.add(part);
        return out;
    }

    /**
     * A part standing out of a front: a stick in a port, or a drive's open tray.
     *
     * @param stick whether it is a stick in a port, rather than a tray
     * @param index the port the stick is in, or the bay the tray slides out of
     */
    public record StandingPart(boolean stick, int index) {
    }
}
