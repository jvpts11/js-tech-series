/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.computers.block.AbstractSmallComputerBlock;
import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.PartRefusals;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.hardware.CaseFanSpec;
import dev.jstech.computers.hardware.CoolerSpec;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.item.BayDriveItem;
import dev.jstech.computers.item.GpuBridgeItem;
import dev.jstech.computers.item.ServerDrivesHandler;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Unit;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * A computer's case and its parts put together by the rules of the computer's own assembly window, as the Prebuilder
 * puts them together (computers/docs/design/survival.md): the board first, then each part in the first seat that
 * takes it, the processors before their coolers, the widest cards before the narrower and the coolers before the fans.
 * Of a kind of part there is more of than the computer has room for, what is over stays out, for the next computer; a
 * kind of part no seat takes at all refuses the whole kit, saying why, as the assembly window says it. It builds every
 * computer that is one block, and every rack server; what comes out carries its parts inside.
 */
@TextHolder
public final class ComputerKit {

    /** What the Prebuilder builds, as its machine asks. */
    public static final IKit KIT = new IKit() {
        @Override
        public boolean isCase(final ItemStack stack) {
            return ComputerKit.isCase(stack);
        }

        @Override
        public Built assemble(final ItemStack theCase, final List<ItemStack> parts) {
            return ComputerKit.assemble(theCase, parts);
        }

        @Override
        public TextKey notACase() {
            return NOT_A_CASE;
        }

        @Override
        public int slotHolds() {
            return Item.ABSOLUTE_MAX_STACK_SIZE;
        }

        /* A computer's cables are brought by the arms as its parts are; a rack server's board has none to bring. */
        @Override
        public int ticks(final ItemStack theCase, final int parts) {
            return IN_AND_OUT + PART_TICKS * (parts + (theCase.getItem() instanceof ServerItem ? 0 : CABLES));
        }
    };
    /** What it says when none of what it was given is a case it builds in. */
    public static final TextKey NOT_A_CASE = TextKey.of("jsc.prebuilder.not_a_case",
            "No empty computer case among its parts: it builds Personal, Crafting and Cluster Management Computers"
                    + " and rack servers");
    /** What it says of a part no seat of the case takes, when the case names no rule. */
    public static final TextKey NO_PLACE = TextKey.of("jsc.prebuilder.no_place", "No place in the case for %s");
    /** What it says of a part there is more of than the computer has room for. */
    public static final TextKey LEFT_OVER = TextKey.of("jsc.prebuilder.left_over",
            "No more room in this one for %s: it stays for the next");
    /* How long an arm's trip with a part or a cable holds the next one back, in ticks, and a computer's cables. */
    private static final int PART_TICKS = 13;
    private static final int CABLES = 4;
    /* The order parts go in, each kind's place in it: the board first, the fans last. */
    private static final List<Class<?>> ORDER = List.of(MotherboardSpec.class, CpuSpec.class, CoolerSpec.class,
            RamSpec.class, IExpansionCardSpec.class, PsuSpec.class, DiskSpec.class, BayDriveSpec.class,
            CaseFanSpec.class);

    private ComputerKit() {
    }

    /** Whether {@code stack} is an empty case it builds in: a one-block computer's, or a rack server's. */
    public static boolean isCase(final ItemStack stack) {
        if (stack.getItem() instanceof ServerItem) {
            return !ServerItem.hardware(stack).nonEmptyItems().iterator().hasNext();
        }
        // A notebook is no case: it comes with its parts, and its machine is kept by its identity, not in its item.
        return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof AbstractSmallComputerBlock<?>
                && !(item.getBlock() instanceof NotebookBlock)
                && !stack.has(ComputingComponents.ASSEMBLED_HARDWARE.get());
    }

    /** Whether {@code stack} is something that goes in a computer: a part, a drive of its bays, a cards' bridge. */
    public static boolean isPart(final ItemStack stack) {
        return HardwareRegistry.part(stack.getItem()) != null || stack.getItem() instanceof BayDriveItem
                || stack.getItem() instanceof GpuBridgeItem;
    }

    /**
     * {@code theCase}, an empty case, with {@code parts} in their seats, as many of each as it has room for, or why
     * they do not go in.
     */
    public static Built assemble(final ItemStack theCase, final List<ItemStack> parts) {
        if (theCase.getItem() instanceof ServerItem) {
            return server(theCase.copyWithCount(1), parts);
        }
        if (!(theCase.getItem() instanceof BlockItem item)
                || !(item.getBlock() instanceof AbstractSmallComputerBlock<?> block)) {
            return Built.refused(NOT_A_CASE.text());
        }
        // The rules are the computer's own: a computer that stands nowhere is put together and asked.
        final BlockEntity entity = block.newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
        if (!(entity instanceof AbstractSmallComputerBlockEntity computer)) {
            return Built.refused(NOT_A_CASE.text());
        }
        final Seated seated = seat(computer.getHardware(), parts, computer::isValidForSlot, computer::refusal);
        if (seated.refused()) {
            return Built.refused(seated.said());
        }
        // The case itself, so a name it was given stays on it.
        final ItemStack built = theCase.copyWithCount(1);
        built.applyComponents(computer.collectComponents());
        built.set(ComputingComponents.NEVER_STARTED.get(), Unit.INSTANCE);
        return new Built(built, seated.said(), seated.used());
    }

    /** Where {@code part} comes in the order parts go in: the board first, the fans last, anything else after. */
    public static int rank(final ItemStack part) {
        final HardwareRegistry.Part found = HardwareRegistry.part(part.getItem());
        if (found != null) {
            for (int i = 0; i < ORDER.size(); i++) {
                if (ORDER.get(i).isInstance(found.spec())) {
                    return i;
                }
            }
        }
        return ORDER.size();
    }

    /* A rack server put together: its parts on its board, and its drives in the bays of its own, as its window has. */
    private static Built server(final ItemStack server, final List<ItemStack> parts) {
        final ServerHardwareHandler hardware = new ServerHardwareHandler(server);
        final ServerDrivesHandler drives = new ServerDrivesHandler(() -> server, () -> { });
        final int bays = ServerHardwareHandler.SLOTS;
        final Seated seated = seat(new CombinedInvWrapper(hardware, drives), parts,
                (slot, part) -> slot < bays ? hardware.isItemValid(slot, part) : drives.isItemValid(slot - bays, part),
                (slot, part) -> slot < bays ? hardware.refusal(slot, part) : HardwareRegistry.disk(part) != null
                        ? PartRefusals.DISK_TOO_NEW : PartRefusals.NOT_THIS_SLOT);
        return seated.refused() ? Built.refused(seated.said()) : new Built(server, seated.said(), seated.used());
    }

    /*
     * Each of {@code parts}, in the order they go in, in the first empty seat {@code fits} takes it. One no seat takes
     * is over when a part of its kind is in already; the first of its kind refuses the kit, for the rule the first
     * seat that names one says.
     */
    static Seated seat(final IItemHandlerModifiable seats, final List<ItemStack> parts,
                       final BiPredicate<Integer, ItemStack> fits,
                       final BiFunction<Integer, ItemStack, TextKey> refusal) {
        final List<Integer> order = new ArrayList<>();
        for (int i = 0; i < parts.size(); i++) {
            order.add(i);
        }
        // The widest cards first: a narrow one given before them took the wide slot, the only one a wide card goes in.
        order.sort(Comparator.<Integer>comparingInt(i -> rank(parts.get(i)))
                .thenComparingInt(i -> -lanes(parts.get(i))));
        final Integer[] used = new Integer[parts.size()];
        Arrays.fill(used, 0);
        final Set<Object> kindsIn = new HashSet<>();
        Text said = Text.EMPTY;
        for (final int from : order) {
            final ItemStack part = parts.get(from).copyWithCount(1);
            int left = parts.get(from).getCount();
            TextKey why = null;
            for (int slot = 0; slot < seats.getSlots() && left > 0; slot++) {
                if (!seats.getStackInSlot(slot).isEmpty()) {
                    continue;
                }
                if (fits.test(slot, part)) {
                    seats.setStackInSlot(slot, part.copy());
                    kindsIn.add(kind(part));
                    used[from]++;
                    left--;
                } else if (why == null) {
                    final TextKey refused = refusal.apply(slot, part);
                    why = refused == PartRefusals.NOT_THIS_SLOT ? null : refused;
                }
            }
            if (left == 0) {
                continue;
            }
            if (!kindsIn.contains(kind(part))) {
                return new Seated(true, why != null ? why.text()
                        : NO_PLACE.with(GameText.of(part.getHoverName())), List.of());
            }
            if (said.isEmpty()) {
                said = LEFT_OVER.with(GameText.of(part.getHoverName()));
            }
        }
        return new Seated(false, said, List.of(used));
    }

    /* How many lanes wide {@code part} is, when it is an expansion card; 0 for any other part. */
    private static int lanes(final ItemStack part) {
        final IExpansionCardSpec card = HardwareRegistry.card(part);
        return card == null ? 0 : card.width().lanes();
    }

    /* What {@code part} is one of, a second of which may be one too many: a sound card is no graphics card. */
    private static Object kind(final ItemStack part) {
        final HardwareRegistry.Part found = HardwareRegistry.part(part.getItem());
        if (found == null) {
            return part.getItem().getClass();
        }
        return found.spec() instanceof IExpansionCardSpec card ? card.kind() : found.kind();
    }

    /**
     * What putting a kit together came to: the computer with its parts inside, or why it was refused.
     *
     * @param computer the computer built; empty when it was refused
     * @param said     why it was refused, or what is over; empty when everything went in
     * @param used     how many of each of the parts given went in, in the order they were given; empty when refused
     */
    public record Built(ItemStack computer, Text said, List<Integer> used) {

        static Built refused(final Text why) {
            return new Built(ItemStack.EMPTY, why, List.of());
        }

        /** Whether the kit went together. */
        public boolean built() {
            return !computer.isEmpty();
        }

        /** How many parts went in. */
        public int parts() {
            return used.stream().mapToInt(Integer::intValue).sum();
        }
    }

    /* What seating the parts came to: whether one refused the kit, what is said of it or of what is over, and how
       many of each went in. */
    record Seated(boolean refused, Text said, List<Integer> used) {
    }
}
