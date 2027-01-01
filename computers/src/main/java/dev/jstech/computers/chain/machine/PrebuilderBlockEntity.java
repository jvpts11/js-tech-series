/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.computers.client.PrebuilderSounds;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.core.machine.ProcessingInput;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Prebuilder and the Large Prebuilder at work (computers/docs/design/survival.md): each takes a computer's empty
 * case and its parts through its inlet and puts them together by the rules of the computer's own assembly window, in
 * ten seconds and a little more than half a second a part, a small computer's four cables among them; what leaves its
 * outlet is the computer with its parts inside, its board's firmware and its disk's system as they came, never
 * started. The two differ only in what they build ({@link IKit}). Parts that do not go together it leaves where they
 * are, saying why. The computer it is building, and how far, is kept for the players' games, which draw it going
 * together.
 */
public final class PrebuilderBlockEntity extends ChainMachineBlockEntity implements IJobMachine {

    private final IKit kit;
    private final ValueField<ItemStack> building;
    private final DerivedInt shown;
    private final DerivedInt ticks;
    /* The inputs last worked out and what they made, so a kit is put together once and not every tick. */
    private List<ItemStack> lastInputs = List.of();
    private Optional<Processing> lastWork = Optional.empty();
    private Text lastRefusal = Text.EMPTY;

    /** Its inputs: one case and as many parts as the kit of a computer it builds holds. */
    public static final int INPUTS = 17;
    /** The input its window shows apart, under CASE: the case it builds in; the others take the parts. */
    public static final int CASE_SLOT = INPUTS - 1;
    /* How far through its work it is, in thousandths, as the players' games draw it. */
    private static final int WHOLE = 1_000;

    public PrebuilderBlockEntity(final ChainMachine machine, final BlockPos pos, final BlockState state,
                                 final IKit kit) {
        super(machine, pos, state);
        this.kit = kit;
        this.building = fields().value("Building", ItemStack.OPTIONAL_CODEC, ItemStack.EMPTY).toClient();
        this.shown = fields().derived("Shown", () -> getMaxProgress() <= 0 ? 0
                : (int) ((long) getProgress() * WHOLE / getMaxProgress())).toClient();
        this.ticks = fields().derived("Ticks", () -> Math.max(0, getMaxProgress())).toClient();
        getInventory().stackLimit((slot, stack) -> slot < CASE_SLOT
                ? Math.min(kit.slotHolds(), stack.getMaxStackSize()) : stack.getMaxStackSize());
    }

    /** The one of the computers of one block and of the rack servers. */
    public static PrebuilderBlockEntity small(final ChainMachine machine, final BlockPos pos, final BlockState state) {
        return new PrebuilderBlockEntity(machine, pos, state, ComputerKit.KIT);
    }

    /** The one of the cabinets: the Mainframes, the Subframes, the WAN Gateways, the Floor Servers, the modules. */
    public static PrebuilderBlockEntity large(final ChainMachine machine, final BlockPos pos, final BlockState state) {
        return new PrebuilderBlockEntity(machine, pos, state, LargeKit.KIT);
    }

    /** The computer it is putting together, as it will come out; empty while it builds nothing. */
    public ItemStack building() {
        return building.get();
    }

    /** How far through the computer it is, from 0 to 1, as its players see it. */
    @Override
    public float done() {
        return shown.getAsInt() / (float) WHOLE;
    }

    @Override
    public ItemStack subject() {
        return building.get();
    }

    @Override
    public int ticks() {
        return ticks.getAsInt();
    }

    /* On the player's game it is heard as it is drawn at work, its press, its arms and its parts. */
    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && level.isClientSide()) {
            PrebuilderSounds.track(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && level.isClientSide()) {
            PrebuilderSounds.untrack(this);
        }
    }

    /* Each thing where its window shows it, by hand and by pipe: the case in its own slot, the parts in the others. */
    @Override
    protected boolean goesIn(final int slot, final ItemStack stack) {
        return slot == CASE_SLOT ? kit.isCase(stack) : ComputerKit.isPart(stack);
    }

    /*
     * The case and every other part in its inputs, put together; the parts it cannot put together, why. A case an
     * older world left among the parts is still found there.
     */
    @Override
    protected Optional<Processing> process(final Level level, final ProcessingInput input) {
        if (!sameStacks(lastInputs, input.items())) {
            lastInputs = input.items().stream().map(ItemStack::copy).toList();
            workOut(input.items());
        }
        note(lastRefusal);
        lastWork.ifPresent(work -> {
            if (!ItemStack.matches(building.get(), work.outputs().getFirst())) {
                building.set(work.outputs().getFirst());
            }
        });
        return lastWork;
    }

    /* Idle, it shows nothing being built; with nothing given it says nothing more. */
    @Override
    protected void settled(final ServerLevel level, final MachineStatus status) {
        super.settled(level, status);
        if (status != MachineStatus.WORKING && !building.get().isEmpty()) {
            building.set(ItemStack.EMPTY);
        }
        if (inputsEmpty()) {
            note(Text.EMPTY);
        }
    }

    private void workOut(final List<ItemStack> items) {
        int caseAt = kit.isCase(items.get(CASE_SLOT)) ? CASE_SLOT : -1;
        for (int i = 0; i < items.size() && caseAt < 0; i++) {
            if (kit.isCase(items.get(i))) {
                caseAt = i;
            }
        }
        final List<Integer> from = new ArrayList<>();
        final List<ItemStack> parts = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            if (i != caseAt && !items.get(i).isEmpty() && !kit.isCase(items.get(i))) {
                from.add(i);
                parts.add(items.get(i));
            }
        }
        lastWork = Optional.empty();
        lastRefusal = caseAt < 0 && !parts.isEmpty() ? kit.notACase().text() : Text.EMPTY;
        if (caseAt < 0 || parts.isEmpty()) {
            return;
        }
        final ComputerKit.Built built = kit.assemble(items.get(caseAt), parts);
        lastRefusal = built.said();
        if (built.built()) {
            // Only what went in is taken: what is over stays in its slot for the next computer.
            final List<Take> takes = new ArrayList<>();
            for (int i = 0; i < parts.size(); i++) {
                if (built.used().get(i) > 0) {
                    takes.add(new Take(from.get(i), built.used().get(i)));
                }
            }
            takes.add(new Take(caseAt, 1));
            lastWork = Optional.of(new Processing(takes, List.of(), List.of(built.computer()), List.of(),
                    kit.ticks(items.get(caseAt), built.parts()), 0));
        }
    }

    private boolean inputsEmpty() {
        for (int slot = 0; slot < INPUTS; slot++) {
            if (!getInventory().getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
