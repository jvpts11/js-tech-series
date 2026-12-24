/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.computers.chain.ChainChips;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.machine.ProcessingInput;
import dev.jstech.core.machine.UpgradeEffect;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The Injection Moulder's terminal: it moulds the plastic bodies of its recipes in the mould each job lends it, and,
 * while it moulds nothing, cuts the mould its computer's lithography program picked on the Mould Blank it holds
 * ({@link MouldCutting}), setting the mould where its blank was. A Vintage tool it cuts by itself, picked on its
 * Pantograph tab, with no computer.
 */
public final class MoulderBlockEntity extends ChainMachineBlockEntity {

    /* The mould the lithography program or the Pantograph tab asked for, kept till it is cut; none when none was. */
    private final ValueField<Item> cuts;
    /* The Pantograph tab's family, rows and pick. */
    private final HandPicks picks;
    /* Whether it holds a Mould Blank, as the Pantograph tab shows it. */
    private final DerivedInt holdsBlank;
    /* The mould it is cutting, while the work it works is that. */
    private MouldCutting.@Nullable Cutting cutting;

    /* The slot the Mould Blank goes in, at the main face's mould port, which the Pantograph tab shows too. */
    private static final int MOULD_SLOT = 0;
    /* The slot its granulate goes in. */
    private static final int MATERIAL_SLOT = 1;

    public MoulderBlockEntity(final ChainMachine machine, final BlockPos pos, final BlockState state) {
        super(machine, pos, state);
        this.cuts = fields().nullable("Cuts", BuiltInRegistries.ITEM.byNameCodec()).save().toClient();
        this.picks = new HandPicks(fields());
        this.holdsBlank = fields().derived("HoldsBlank", () -> MouldCutting.blankIn(inputs()) >= 0).toClient();
    }

    /** Its Pantograph tab's family, rows and pick. */
    public HandPicks picks() {
        return picks;
    }

    /** Whether it holds a Mould Blank to cut a mould on. */
    public boolean holdsBlank() {
        return holdsBlank.getAsInt() == 1;
    }

    /** Its Pantograph tab, after the five every machine has. */
    @Override
    public int ownTabs() {
        return 1;
    }

    /** The Pantograph tab's buttons: its family, its rows, and Cut, which cuts the Vintage tool picked. */
    @Override
    public void pressed(final int button) {
        final List<List<MouldCutting.Offer>> tools = MouldCutting.byHand();
        if (picks.press(button, tools) || button != HandPicks.ACT) {
            return;
        }
        picks.chosen(tools).ifPresent(tool -> picks.refused(MouldCutting.cut(this, tool.mould())));
    }

    /* The Mould Blank's slot shows on the Pantograph tab too, where the main face has it. */
    @Override
    public boolean showsOnOwnTabs(final int slot) {
        return slot == MOULD_SLOT;
    }

    /** The mould it is to cut on the blank it holds, or null when none was asked for. */
    public @Nullable Item cuts() {
        return cuts.get();
    }

    /** Whether it is cutting a mould, part of the way through it. */
    public boolean cutting() {
        return cutting != null && getProgress() > 0;
    }

    /** Whether it is moulding a part, part of the way through it. */
    public boolean moulding() {
        return cutting == null && getProgress() > 0;
    }

    /** What its input slots hold, the first first. */
    public List<ItemStack> inputs() {
        final List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < layout().inputs(); i++) {
            out.add(getInventory().getStackInSlot(layout().laneInput(0, i)));
        }
        return out;
    }

    /* A moulder is listed for the computers that look for theirs while it is in the world. */
    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide()) {
            LithoStations.loaded(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide()) {
            LithoStations.gone(this);
        }
    }

    /** Has it cut {@code mould} on the blank it holds, as soon as it may ({@link MouldCutting#cut}). */
    void cut(final Item mould) {
        cuts.set(mould);
    }

    /*
     * A mould, a die, a jig or the blank one is cut on goes only where its window says MOULD. The material goes in the
     * other input, and in the mould's only once that one holds another material, for a pack's recipe of two.
     */
    @Override
    protected boolean goesIn(final int slot, final ItemStack stack) {
        final boolean mould = MouldCutting.isTool(stack.getItem()) || stack.is(ChainChips.MOULD_BLANK.get());
        if (slot != MOULD_SLOT) {
            return !mould;
        }
        final ItemStack material = getInventory().getStackInSlot(MATERIAL_SLOT);
        return mould || !material.isEmpty() && !ItemStack.isSameItemSameComponents(material, stack);
    }

    /* The mould asked for when its blank is there and its computer runs; its recipes otherwise. */
    @Override
    protected Optional<Processing> process(final Level level, final ProcessingInput input) {
        cutting = level instanceof ServerLevel server ? MouldCutting.work(server, this, input, cuts.get()).orElse(null)
                : null;
        if (cutting != null) {
            return run(level, input, cutting.work(), null);
        }
        return super.process(level, input);
    }

    /* A mould cut stands where its blank stood, and nothing more is cut till the program asks again. */
    @Override
    protected void madeThings(final int count, final long gameTime) {
        super.madeThings(count, gameTime);
        if (cutting != null) {
            setInPlace(cutting.slot(), cutting.mould());
            cuts.set(null);
            cutting = null;
        }
    }

    /*
     * A mould is asked for once and cut once, however many parts its upgrades mould side by side and whatever they add
     * to what it makes: a second one would stand in the only output, and no part could come out after it.
     */
    @Override
    protected UpgradeEffect effect() {
        return cutting == null ? super.effect() : super.effect().withParallel(0).withYield(1.0);
    }
}
