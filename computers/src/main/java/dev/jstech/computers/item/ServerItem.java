/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.ExpansionCardKind;
import dev.jstech.computers.hardware.ExpansionSlotGroup;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.menu.ServerAssemblyMenu;
import dev.jstech.computers.rack.IMountableRackUnit;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.registry.ComputerRegistry;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * A Server: a complete computer in item form. Since the racks rework the item carries no drives, and a
 * server's disks live in the rack's front-panel hotswap slots (its chassis decides how many it cables),
 * so storage moves with the bay, never with this item.
 *
 * <p>What chassis a server is built in is its entry's in the computers registry, so a mod bringing a server of its
 * own registers this item and declares the chassis beside it.
 */
@TextHolder
public class ServerItem extends Item
        implements IMountableRackUnit {

    /* The longest name a server keeps, as every computer's. */
    private static final int MOST_NAME = 32;
    /* The seat of a card that has none. */
    private static final int IDLE = -1;
    private static final TextKey TOOLTIP = TextKey.of("item.jsc.server.tooltip", "Operates only inside a Server Rack");
    private static final TextKey NODE_TOOLTIP = TextKey.of("item.jsc.supercomputer_node.tooltip",
            "A full computer: assemble it, seat a Phi, wire it with High Compute Cable");
    private static final TextKey ASSEMBLY = TextKey.of("menu.jsc.server_assembly", "Server Assembly");
    private static final TextKey BAYS =
            TextKey.of("item.jsc.server.bays", "%sU - %s drive bays in the rack");
    private static final TextKey FLOOR_TOOLTIP = TextKey.of("item.jsc.server.floor_tooltip",
            "A Floor Server's own server: it is built in its Floor Server and no rack seats it");
    private static final TextKey FLOOR_BAYS = TextKey.of("item.jsc.server.floor_bays",
            "%s drive bays in its Floor Server's front");
    private static final TextKey NODE = TextKey.of("item.jsc.server.node", "Node %s");
    private static final TextKey NEVERSTOP = TextKey.of("item.jsc.server.neverstop",
            "Neverstop: two of them in one rack run as one, in step");
    private static final TextKey NONSTOP_SYSTEM = TextKey.of("item.jsc.server.nonstop_system",
            "System: NonStop OS");
    private static final TextKey CARRIED_DRIVES = TextKey.of("item.jsc.server.carried_drives",
            "%s drives inside, back into its bays when mounted");

    public ServerItem(final Properties properties) {
        super(properties.stacksTo(1));
    }

    /** The rack units its chassis spends: one for a server never declared, which a rack still seats. */
    @Override
    public int heightU() {
        final RackChassis chassis = chassis();
        return chassis == null ? 1 : chassis.heightU();
    }

    @Override
    public int driveSlots() {
        final RackChassis chassis = chassis();
        return chassis == null ? 0 : chassis.driveSlots();
    }

    /** What it is to the rack: an AI Server's one front slot is its media slot, every other server's are drive bays. */
    @Override
    public RackLayout.Role rackRole() {
        final RackChassis chassis = chassis();
        return chassis != null && chassis.isAiServer() ? RackLayout.Role.AI_SERVER : RackLayout.Role.COMPUTER;
    }

    /** The physical chassis of this server type, its rack-unit height and front-slot budgets; null if undeclared. */
    @Nullable
    public RackChassis chassis() {
        return ComputerRegistry.chassis(this);
    }

    /** The chassis of a stack, or null when the stack is not a server. */
    @Nullable
    public static RackChassis chassisOf(final ItemStack stack) {
        return stack.getItem() instanceof ServerItem ? ComputerRegistry.chassis(stack.getItem()) : null;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            final Level level, final Player player,
            final InteractionHand hand) {
        // Reopen the assembly GUI so the player can change this Server's build.
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new ServerAssemblyMenu(id, inv, hand),
                    GameText.component(ASSEMBLY)),
                    buf -> ServerAssemblyMenu.writeHand(buf, hand));
        }
        return InteractionResultHolder.sidedSuccess(
                player.getItemInHand(hand), level.isClientSide());
    }

    /**
     * The drive bays a server cables of its own: as many as its chassis takes, within the five bays each of its rack
     * units has at the front. Its drives go in these, in its rack's front or in its assembly, and travel with it.
     */
    public static int ownBays(final RackChassis chassis) {
        return chassis.rackType() == RackChassis.RackType.FLOOR ? 0
                : Math.min(chassis.driveSlots(), chassis.heightU() * RackLayout.SLOTS_PER_U);
    }

    public static ItemContainerContents hardware(final ItemStack stack) {
        return stack.getOrDefault(ComputingComponents.SERVER_HARDWARE.get(), ItemContainerContents.EMPTY);
    }

    /** A copy of the first card of {@code kind} seated in the server in {@code stack}, or an empty stack. */
    public static ItemStack card(final ItemStack stack, final ExpansionCardKind kind) {
        for (final ItemStack part : hardware(stack).nonEmptyItems()) {
            if (isCardOf(part, kind)) {
                return part.copy();
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * Puts {@code card} in the place of the first card of {@code kind} seated in the server in {@code stack}, so what
     * is kept on a card (a RAID controller's array) is written back into the server: false when it holds no such card.
     */
    public static boolean replaceCard(final ItemStack stack, final ExpansionCardKind kind, final ItemStack card) {
        final ItemContainerContents current = hardware(stack);
        final NonNullList<ItemStack> parts = NonNullList.withSize(ServerHardwareHandler.SLOTS, ItemStack.EMPTY);
        int found = -1;
        for (int slot = 0; slot < ServerHardwareHandler.SLOTS && slot < current.getSlots(); slot++) {
            final ItemStack part = current.getStackInSlot(slot).copy();
            parts.set(slot, part);
            if (found < 0 && isCardOf(part, kind)) {
                found = slot;
            }
        }
        if (found < 0) {
            return false;
        }
        parts.set(found, card.copy());
        stack.set(ComputingComponents.SERVER_HARDWARE.get(), ItemContainerContents.fromItems(parts));
        return true;
    }

    /** A copy of the motherboard seated in the server in {@code stack}, which carries its firmware; empty for none. */
    public static ItemStack board(final ItemStack stack) {
        final ItemContainerContents parts = hardware(stack);
        return ServerHardwareHandler.MOBO < parts.getSlots()
                ? parts.getStackInSlot(ServerHardwareHandler.MOBO).copy() : ItemStack.EMPTY;
    }

    /** Puts {@code board} in the server in {@code stack} in the place of its motherboard, its firmware written. */
    public static void replaceBoard(final ItemStack stack, final ItemStack board) {
        final ItemContainerContents current = hardware(stack);
        final NonNullList<ItemStack> parts = NonNullList.withSize(ServerHardwareHandler.SLOTS, ItemStack.EMPTY);
        for (int slot = 0; slot < ServerHardwareHandler.SLOTS && slot < current.getSlots(); slot++) {
            parts.set(slot, current.getStackInSlot(slot).copy());
        }
        parts.set(ServerHardwareHandler.MOBO, board.copy());
        stack.set(ComputingComponents.SERVER_HARDWARE.get(), ItemContainerContents.fromItems(parts));
    }

    /** A copy of the power supply seated in the server in {@code stack}, which carries its wear; empty for none. */
    public static ItemStack psu(final ItemStack stack) {
        final ItemContainerContents parts = hardware(stack);
        return ServerHardwareHandler.PSU < parts.getSlots() ? parts.getStackInSlot(ServerHardwareHandler.PSU).copy()
                : ItemStack.EMPTY;
    }

    /** Puts {@code psu} in the server in {@code stack} in the place of its supply, as its wear has changed. */
    public static void replacePsu(final ItemStack stack, final ItemStack psu) {
        final ItemContainerContents current = hardware(stack);
        final NonNullList<ItemStack> parts = NonNullList.withSize(ServerHardwareHandler.SLOTS, ItemStack.EMPTY);
        for (int slot = 0; slot < ServerHardwareHandler.SLOTS && slot < current.getSlots(); slot++) {
            parts.set(slot, current.getStackInSlot(slot).copy());
        }
        parts.set(ServerHardwareHandler.PSU, psu.copy());
        stack.set(ComputingComponents.SERVER_HARDWARE.get(), ItemContainerContents.fromItems(parts));
    }

    @Nullable
    public static UUID nodeUuid(final ItemStack stack) {
        return stack.get(ComputingComponents.SERVER_NODE_UUID.get());
    }

    public static String customName(final ItemStack stack) {
        return stack.getOrDefault(ComputingComponents.COMPUTER_NAME.get(), "");
    }

    /** Names the server, as long a name as any computer's, which every window and wire carries whole. */
    public static void setCustomName(final ItemStack stack, final String name) {
        final String trimmed = name.strip();
        if (trimmed.isEmpty()) {
            stack.remove(ComputingComponents.COMPUTER_NAME.get());
        } else {
            stack.set(ComputingComponents.COMPUTER_NAME.get(), trimmed.length() > MOST_NAME
                    ? trimmed.substring(0, MOST_NAME) : trimmed);
        }
    }

    /** What the server in {@code stack} adds up to, an AI Server's cards on its baseboard; null without a board. */
    @Nullable
    public static ComputerBuild build(final ItemStack stack) {
        final RackChassis chassis = chassisOf(stack);
        return buildFrom(hardware(stack).nonEmptyItems(), chassis != null && chassis.isAiServer());
    }

    /**
     * The build those parts make, null without a board and a supply. A card no free slot of the board takes is left
     * out of it ({@link #idleCards}), so a server filled for a board of other slots still runs with those that fit;
     * with a {@code baseboard}, an AI Server's, every card is on it, whatever slots the board has.
     */
    @Nullable
    public static ComputerBuild buildFrom(final Iterable<ItemStack> parts, final boolean baseboard) {
        MotherboardSpec board = null;
        PsuSpec psu = null;
        final List<CpuSpec> cpus = new ArrayList<>();
        final List<RamSpec> rams = new ArrayList<>();
        final List<IExpansionCardSpec> pcieCards = new ArrayList<>();
        final List<DiskSpec> disks = new ArrayList<>();
        for (final ItemStack part : parts) {
            final HardwareRegistry.Part found = HardwareRegistry.part(part.getItem());
            switch (found == null ? null : found.spec()) {
                case MotherboardSpec spec -> board = spec;
                case PsuSpec spec -> psu = spec;
                case CpuSpec spec -> cpus.add(spec);
                case RamSpec spec -> rams.add(spec);
                case IExpansionCardSpec spec -> pcieCards.add(spec);
                case DiskSpec spec -> disks.add(spec);
                case null, default -> {
                    // Anything that is no part takes no place in the build.
                }
            }
        }
        if (board == null || psu == null) {
            return null;
        }
        if (baseboard) {
            return new ComputerBuild(board, cpus, pcieCards, rams, psu, disks).onBaseboard();
        }
        final int[] seats = seatsByFit(board, pcieCards);
        final List<IExpansionCardSpec> seated = new ArrayList<>();
        final List<Integer> seatedAt = new ArrayList<>();
        for (int card = 0; card < seats.length; card++) {
            if (seats[card] != IDLE) {
                seated.add(pcieCards.get(card));
                seatedAt.add(seats[card]);
            }
        }
        return new ComputerBuild(board, cpus, seated, rams, psu, disks, List.of(), seatedAt);
    }

    /**
     * The cards among those parts that do nothing, no free slot of the board taking them: they stay in the server and
     * can be taken out of it. None without a board, where cards are only put by.
     */
    public static List<ItemStack> idleCards(final Iterable<ItemStack> parts) {
        MotherboardSpec board = null;
        final List<ItemStack> cards = new ArrayList<>();
        final List<IExpansionCardSpec> specs = new ArrayList<>();
        for (final ItemStack part : parts) {
            final HardwareRegistry.Part found = HardwareRegistry.part(part.getItem());
            if (found != null && found.spec() instanceof MotherboardSpec spec) {
                board = spec;
            } else if (found != null && found.spec() instanceof IExpansionCardSpec spec) {
                cards.add(part);
                specs.add(spec);
            }
        }
        if (board == null || cards.isEmpty()) {
            return List.of();
        }
        final int[] seats = seatsByFit(board, specs);
        final List<ItemStack> idle = new ArrayList<>();
        for (int card = 0; card < seats.length; card++) {
            if (seats[card] == IDLE) {
                idle.add(cards.get(card));
            }
        }
        return idle;
    }

    /* Whether {@code part} is a card of {@code kind}. */
    private static boolean isCardOf(final ItemStack part, final ExpansionCardKind kind) {
        final IExpansionCardSpec card = HardwareRegistry.card(part);
        return card != null && card.kind() == kind;
    }

    /*
     * The board slot each card sits in, in the cards' order. A server's expansion seats are not its board's slots laid
     * out one by one, so each card sits in the board's first free slot that takes it, the widest first so a narrow card
     * never holds the only slot a wide one fits: a card of the board's older bus finds the older slots at its end. Past
     * the board's slots are a GPU baseboard's; a card with neither to sit in is IDLE, never a reason not to start.
     */
    private static int[] seatsByFit(final MotherboardSpec board, final List<IExpansionCardSpec> cards) {
        final boolean[] taken = new boolean[Math.max(board.pcieSlots(), cards.size())];
        final int[] seats = new int[cards.size()];
        final List<Integer> widestFirst = IntStream.range(0, cards.size()).boxed()
                .sorted(Comparator.comparingInt((Integer card) -> cards.get(card).width().lanes()).reversed())
                .toList();
        for (final int card : widestFirst) {
            seats[card] = firstFreeSeat(board, taken, cards.get(card));
            if (seats[card] != IDLE) {
                taken[seats[card]] = true;
            }
        }
        return seats;
    }

    /* The first free slot of {@code board} that takes {@code card}, else the first free seat past them, else IDLE. */
    private static int firstFreeSeat(final MotherboardSpec board, final boolean[] taken,
                                     final IExpansionCardSpec card) {
        for (int seat = 0; seat < taken.length; seat++) {
            if (taken[seat]) {
                continue;
            }
            final ExpansionSlotGroup group = board.slotAt(seat);
            if (group == null || group.takes(card)) {
                return seat;
            }
        }
        return IDLE;
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context,
                                final List<Component> tooltip, final TooltipFlag flag) {
        final RackChassis chassis = chassis();
        if (chassis == null) {
            return;
        }
        final boolean floor = chassis.rackType() == RackChassis.RackType.FLOOR;
        tooltip.add(GameText.component(floor ? FLOOR_TOOLTIP : chassis.isSupercomputerNode() ? NODE_TOOLTIP : TOOLTIP)
                .withStyle(ChatFormatting.GRAY));
        HardwareTooltip.appendEra(tooltip, chassis.era());
        if (chassis.neverstop()) {
            tooltip.add(GameText.component(NEVERSTOP).withStyle(ChatFormatting.GRAY));
            tooltip.add(GameText.component(NONSTOP_SYSTEM).withStyle(ChatFormatting.GOLD));
        }
        // Its drives sit in the bays of the block holding it, and travel inside this item when it is pulled out.
        tooltip.add(GameText.component(floor ? FLOOR_BAYS.with(chassis.driveSlots())
                : BAYS.with(chassis.heightU(), chassis.driveSlots())).withStyle(ChatFormatting.DARK_GRAY));
        final ItemContainerContents drives = stack.get(ComputingComponents.SERVER_DRIVES.get());
        if (drives != null) {
            int count = 0;
            for (final ItemStack ignored : drives.nonEmptyItems()) {
                count++;
            }
            tooltip.add(GameText.component(CARRIED_DRIVES.with(count)).withStyle(ChatFormatting.DARK_GRAY));
        }
        final UUID uuid = nodeUuid(stack);
        if (uuid != null) {
            tooltip.add(GameText.component(NODE.with(uuid.toString().substring(0, 8)))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
