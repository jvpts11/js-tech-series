/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import com.mojang.serialization.Codec;
import dev.jstech.computers.advancement.HardwareMilestones;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.ProcessingInput;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A machine a wafer goes through on its way to chips (computers/docs/design/survival.md, "How a chip is made"): the
 * Lithography Stations, the Plasma Etcher, the Ion Implanter, the Deposition Chamber and the Packaging Line. Each step
 * is one of its recipes, from one of a chip's wafers to the next ({@link ChipWafers}), a station's mask the recipe's
 * tool, never used up. A station from the Legacy on writes the mask its computer's lithography program picked on the
 * Mask Blank it holds ({@link MaskWriting}) while it exposes no wafer, and sets the mask where its blank was; the
 * Vintage station writes the mask picked on its Masks tab by itself, with no computer.
 */
public class WaferMachineBlockEntity extends ChainMachineBlockEntity {

    /* The mask the lithography program or the Masks tab asked for, kept till it is written; none when none was. */
    private final ValueField<Item> writes;
    /*
     * The model file a Tallas die's mask set is written from, carried by the mask it writes (computers/docs/design/
     * ai.md); empty for any other mask.
     */
    private final ValueField<String> casts;
    /* The Masks tab's family, rows and pick, on the Vintage station. */
    private final HandPicks picks;
    /* Whether it holds a Mask Blank, as the Masks tab shows it. */
    private final DerivedInt holdsBlank;
    /* The mask it is writing, while the work it works is that. */
    private MaskWriting.@Nullable Writing writing;

    /* The slot the Mask Blank goes in on the Vintage station, at its main face's mask port, shown on its Masks tab. */
    private static final int MASK_SLOT = 1;

    public WaferMachineBlockEntity(final ChainMachine machine, final BlockPos pos, final BlockState state) {
        super(machine, pos, state);
        this.writes = fields().nullable("Writes", BuiltInRegistries.ITEM.byNameCodec()).save().toClient();
        this.casts = fields().value("Casts", Codec.STRING, "").save();
        this.picks = new HandPicks(fields());
        this.holdsBlank = fields().derived("HoldsBlank", () -> MaskWriting.blankIn(inputs()) >= 0).toClient();
    }

    /** Its Masks tab's family, rows and pick. */
    public HandPicks picks() {
        return picks;
    }

    /** Whether it holds a Mask Blank to write a mask on. */
    public boolean holdsBlank() {
        return holdsBlank.getAsInt() == 1;
    }

    /** Whether it writes masks by itself, from a Masks tab of its own: the Vintage station. */
    public boolean writesByHand() {
        return !MaskWriting.byHand(machine()).isEmpty();
    }

    /** The Vintage station's Masks tab, after the five every machine has; none for any other. */
    @Override
    public int ownTabs() {
        return writesByHand() ? 1 : 0;
    }

    /** The Masks tab's buttons: its family, its rows, and Write, which writes the mask picked. */
    @Override
    public void pressed(final int button) {
        final List<List<MaskWriting.Offer>> masks = MaskWriting.byHand(machine());
        if (picks.press(button, masks) || button != HandPicks.ACT) {
            return;
        }
        picks.chosen(masks).ifPresent(mask -> picks.refused(MaskWriting.write(this, HardwareEra.VINTAGE,
                mask.mask())));
    }

    /* The Mask Blank's slot shows on the Masks tab too, where the main face has it. */
    @Override
    public boolean showsOnOwnTabs(final int slot) {
        return slot == MASK_SLOT && writesByHand();
    }

    /** Whether it is exposing a wafer, part of the way through it. */
    public boolean exposing() {
        return getProgress() > 0 && exposed().isPresent();
    }

    /** The wafer it exposes, as it will leave; none when it exposes none. */
    public Optional<ChipWafers.Stage> exposure() {
        return exposing() ? exposed() : Optional.empty();
    }

    /** The mask it is to write on the blank it holds, or null when none was asked for. */
    public @Nullable Item writes() {
        return writes.get();
    }

    /** What its input slots hold, the first first. */
    public List<ItemStack> inputs() {
        final List<ItemStack> out = new ArrayList<>();
        for (int i = 0; i < layout().inputs(); i++) {
            out.add(getInventory().getStackInSlot(layout().laneInput(0, i)));
        }
        return out;
    }

    /* A station is listed for the computers that look for theirs while it is in the world. */
    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide() && machine().linked()) {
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

    /** Has it write {@code mask} on the blank it holds, as soon as it may ({@link MaskWriting#write}). */
    void write(final Item mask) {
        writes.set(mask);
        casts.set("");
    }

    /** Has it write {@code mask} from the model file {@code model}, which the mask then carries. */
    void write(final Item mask, final String model) {
        writes.set(mask);
        casts.set(model);
    }

    /* Its recipes, a wafer's step among them; with none to work, the mask asked for when its blank is held. */
    @Override
    protected Optional<Processing> process(final Level level, final ProcessingInput input) {
        final Optional<Processing> recipe = super.process(level, input);
        if (recipe.isPresent()) {
            writing = null;
            return recipe;
        }
        writing = MaskWriting.work(machine(), input, writes.get()).orElse(null);
        return writing == null ? Optional.empty() : run(level, input, writing.work(), writing.era());
    }

    /*
     * A station's wafer exposed is told the advancements by its era, and a mask it wrote as a mask; a mask written goes
     * where its blank was, to expose through, and nothing more is written till the program asks again.
     */
    @Override
    protected void madeThings(final int count, final long gameTime) {
        super.madeThings(count, gameTime);
        if (!ChainMachines.LITHOGRAPHY.equals(ChainMachines.familyOf(machine()))) {
            return;
        }
        if (writing != null) {
            setInPlace(writing);
            writes.set(null);
            writing = null;
            JscEvents.awardOperator(this, JscEvents.MASK_WRITTEN);
            return;
        }
        final Optional<ChipWafers.Stage> exposed = exposed();
        if (exposed.isPresent()) {
            JscEvents.awardOperator(this, JscEvents.LAYER_EXPOSED,
                    HardwareMilestones.eraDetail(exposed.get().wafers().era()));
        } else if (makes().stream().anyMatch(made -> made.getPath().startsWith("mask_"))) {
            JscEvents.awardOperator(this, JscEvents.MASK_WRITTEN);
        }
    }

    /* The exposed wafer what it works on now makes, if it makes one. */
    private Optional<ChipWafers.Stage> exposed() {
        return makes().stream().map(made -> ChipWafers.stageOf(BuiltInRegistries.ITEM.get(made)))
                .flatMap(Optional::stream).filter(stage -> stage.step() == ChipWafers.Step.EXPOSED).findFirst();
    }

    /* The mask {@code written} made, moved from its outputs to the slot its blank stood in once that is empty. */
    private void setInPlace(final MaskWriting.Writing written) {
        final int slot = layout().laneInput(0, written.slot());
        if (!getInventory().getStackInSlot(slot).isEmpty()) {
            return;
        }
        for (int i = 0; i < layout().outputs(); i++) {
            final int out = layout().laneOutput(0, i);
            if (getInventory().getStackInSlot(out).is(written.mask())) {
                final ItemStack mask = getInventory().extractItem(out, 1, false);
                // A Tallas die's mask set carries the model its weights were written from.
                if (!casts.get().isEmpty()) {
                    mask.set(ComputingComponents.CAST_MODEL.get(), casts.get());
                    casts.set("");
                }
                getInventory().setStackInSlot(slot, mask);
                return;
            }
        }
    }
}
