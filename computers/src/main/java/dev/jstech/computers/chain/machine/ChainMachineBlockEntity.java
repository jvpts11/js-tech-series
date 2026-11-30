/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import com.mojang.serialization.Codec;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.audio.ChainSounds;
import dev.jstech.computers.chain.machine.ChainMachines.Worked;
import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.core.blockentity.FieldFluidTank;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.machine.FacePicture;
import dev.jstech.core.machine.FaceSlot;
import dev.jstech.core.machine.MachineEnergy;
import dev.jstech.core.machine.MachineSounds;
import dev.jstech.core.machine.MachineStructure;
import dev.jstech.core.machine.ProcessingInput;
import dev.jstech.core.machine.ProcessingMachineBlockEntity;
import dev.jstech.core.machine.ProcessingRecipe;
import dev.jstech.core.machine.UpgradeEffect;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.matter.MatterTank;
import dev.jstech.core.multiblock.MultiblockPattern;
import dev.jstech.core.multiblock.MultiblockPatterns;
import dev.jstech.core.multiblock.PatternById;
import dev.jstech.core.multiblock.PortKind;
import dev.jstech.core.multiblock.PortProducts;
import dev.jstech.core.multiblock.ShapeMatch;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import org.jetbrains.annotations.Nullable;

/**
 * A chain machine at work (computers/docs/design/survival.md): the terminal of one machine, a processing machine of
 * J's Core that works its recipes once its shape stands whole round it, drawing its watts at low voltage (the Coke
 * Oven draws nothing). While its shape stands, its entries draw nothing and its formed model draws the whole machine;
 * what it is working on is kept for the players' games, which draw the machine showing it. A Lithography Station from
 * the Legacy on works only linked to a computer of the era before ({@link LithoLink}).
 */
public class ChainMachineBlockEntity extends ProcessingMachineBlockEntity {

    private final ChainMachine machine;
    /* What it works on now, by id: what goes in, what comes out, the liquids and gases it takes. */
    private final ValueField<List<ResourceLocation>> takes;
    private final ValueField<List<ResourceLocation>> makes;
    private final ValueField<List<ResourceLocation>> flows;
    /* The tools its input slots hold, by id, worked or not: a mask left in a station's slot shows on its model. */
    private final ValueField<List<ResourceLocation>> tools;
    /* The entries it told to draw nothing while its shape stands, by position; kept with it, so a shape that came
     * apart while it was away still lets them draw again. */
    private final ValueField<List<Long>> flagged;
    /* The pipe markings on its ports bound to one product, worked out at each check of its shape, for its renderer. */
    private final ValueField<List<PortMark>> marks;
    private final LithoLink link;
    /* Whether its shape stood at the last check, so its forming is told the advancements once. */
    private boolean stood;
    /*
     * Its bound ports (ChainMachines.products and ChainMachines.roles), worked out for the structure they stand in:
     * each port bound to products and its products; each port bound by role, its role (0 for A) and whether it takes
     * liquid; and the liquids and the gases the recipe it works takes, in the recipe's order, which its role ports
     * take while it works.
     */
    private @Nullable ShapeMatch.Formed boundFor;
    private Map<Long, Set<ResourceLocation>> bound = Map.of();
    private Map<Long, RolePort> roles = Map.of();
    private List<ResourceLocation> roleLiquids = List.of();
    private List<ResourceLocation> roleGases = List.of();

    /* Its store holds this many seconds of its draw, and takes twice a tick's draw at once. */
    private static final long STORE_SECONDS = 4;

    public ChainMachineBlockEntity(final ChainMachine machine, final BlockPos pos, final BlockState state) {
        super(ChainMachines.typeOf(machine), pos, state, machine.layout(),
                MachineEnergy.of(JsEnergy.ENERGY, JsEnergy.LOW, Math.max(1L, machine.watts() * STORE_SECONDS),
                        Math.max(1L, machine.joulesATick() * 2)), machine.joulesATick());
        this.machine = machine;
        this.takes = fields().value("Takes", ResourceLocation.CODEC.listOf(), List.<ResourceLocation>of()).toClient();
        this.makes = fields().value("Makes", ResourceLocation.CODEC.listOf(), List.<ResourceLocation>of()).toClient();
        this.flows = fields().value("Flows", ResourceLocation.CODEC.listOf(), List.<ResourceLocation>of()).toClient();
        this.tools = fields().value("Tools", ResourceLocation.CODEC.listOf(), List.<ResourceLocation>of()).toClient();
        getInventory().onChange(slot -> {
            if (machine.layout().isInput(slot)) {
                readTools();
            }
        });
        this.flagged = fields().value("Flagged", Codec.LONG.listOf(), List.<Long>of()).save();
        this.marks = fields().value("Marks", PortMark.CODEC.listOf(), List.<PortMark>of()).toClient();
        this.link = new LithoLink(machine);
        fields().mirror(ChainFormedBlock.FORMED, this::formed);
        fields().whenBroken((level, at) -> unflag(level));
        formsWith(MachineStructure.of(new PatternById(machine.patternId())).merges());
    }

    /** The machine it runs. */
    public ChainMachine machine() {
        return machine;
    }

    /** What its screen says under what an empty item inlet takes, where its machine has a note of its own. */
    @Override
    public Optional<Text> inletNote() {
        return ChainInletNotes.of(machine.id()).map(TextKey::text);
    }

    /** Whether its shape stands whole round it. */
    public boolean formed() {
        final MachineStructure structure = structure();
        return structure != null && structure.formed();
    }

    /** What goes in to what it works on now, by item id; empty before it ever worked. */
    public List<ResourceLocation> takes() {
        return takes.get();
    }

    /** What comes out of what it works on now, by item id. */
    public List<ResourceLocation> makes() {
        return makes.get();
    }

    /** The liquids and gases what it works on now takes, by the liquid's or the material's id. */
    public List<ResourceLocation> flows() {
        return flows.get();
    }

    /** The tools its input slots hold now, by item id, whether it works or not: a mask, a mould. */
    public List<ResourceLocation> tools() {
        return tools.get();
    }

    /* Its tools read again once it stands in a level, for one loaded from before they were kept. */
    @Override
    public void onLoad() {
        super.onLoad();
        readTools();
    }

    /**
     * The products the port at {@code part} lets through, as its tag names them: a port bound to products
     * (ChainMachines.products) its own always; a port bound by role (ChainMachines.roles) the recipe's input of its
     * role while it works one, anything while it is idle, so a recipe that takes others can start.
     */
    @Override
    public Set<ResourceLocation> portProducts(final BlockPos part) {
        final MachineStructure structure = structure();
        final Optional<ShapeMatch.Formed> formed = structure == null ? Optional.empty() : structure.structure();
        if (formed.isEmpty()) {
            return Set.of();
        }
        if (formed.get() != boundFor) {
            bind(formed.get());
        }
        final long at = part.asLong();
        final Set<ResourceLocation> fixed = bound.get(at);
        if (fixed != null) {
            return fixed;
        }
        final RolePort role = roles.get(at);
        if (role == null || !running()) {
            return Set.of();
        }
        final List<ResourceLocation> inputs = role.liquid() ? roleLiquids : roleGases;
        return role.role() < inputs.size() ? Set.of(inputs.get(role.role())) : Set.of();
    }

    /* Its slots where its own face's ports are (ChainFaces), or where the standard face shows them. */
    @Override
    public List<FaceSlot> mainSlots() {
        final List<FaceSlot> own = ChainFaces.slots(machine);
        return own.isEmpty() ? super.mainSlots() : own;
    }

    /* The row of bins its own face has under the window, the Packaging Line's sorted chips. */
    @Override
    public Optional<FacePicture.Tray> tray() {
        return ChainFaces.of(machine).flatMap(FacePicture::tray);
    }

    /* Every machine but the Coke Oven, unless the server lets the computers and the machines run free. */
    @Override
    public boolean takesEnergy() {
        return machine.takesEnergy() && ComputersServerConfig.drawEnergy();
    }

    /* Its running loop while it works, as the chain's sounds give it; silent for a machine given none. */
    @Override
    protected MachineSounds sounds() {
        return ChainSounds.work(machine.id()).map(work -> new MachineSounds(null, work, null))
                .orElse(MachineSounds.SILENT);
    }

    /* Its upgrades are real parts, as J's Industrial's are: what they gain adds up, what they save multiplies. */
    @Override
    protected UpgradeEffect combineUpgrades(final List<UpgradeEffect.Counted> each) {
        return UpgradeEffect.addGains(each);
    }

    /*
     * What its inputs make by its kinds of recipe, the first kind that makes anything, at that kind's draw when its
     * recipe says none; a station needs its computer.
     */
    @Override
    protected Optional<Processing> process(final Level level, final ProcessingInput input) {
        for (final Worked worked : ChainMachines.workedBy(machine)) {
            final Optional<Processing> found = byKind(level, worked.kind(), input);
            if (found.isPresent()) {
                final Processing drawn = found.get().energyPerTick() == 0 && worked.joulesATick() > 0
                        ? found.get().withEnergyPerTick(worked.joulesATick()) : found.get();
                return run(level, input, drawn, worked.era());
            }
        }
        return Optional.empty();
    }

    /* A tool its recipes keep in the machine and never use up, as a mould stays in a moulder while it works. */
    @Override
    public boolean usesAsTool(final ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return false;
        }
        for (final Worked worked : ChainMachines.workedBy(machine)) {
            for (final RecipeHolder<ProcessingRecipe> holder : level.getRecipeManager()
                    .getAllRecipesFor(worked.kind().type())) {
                for (final SizedIngredient catalyst : holder.value().catalysts()) {
                    if (catalyst.ingredient().test(stack)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /* Its shape was checked again: its entries draw nothing while it stands, and themselves again once apart. */
    @Override
    protected void structureChecked(final ServerLevel level) {
        final Optional<ShapeMatch.Formed> formed = formed() ? structure().structure() : Optional.empty();
        if (formed.isEmpty()) {
            stood = false;
            unflag(level);
            marks.set(List.of());
            return;
        }
        marks.set(marksOf(formed.get()));
        if (!stood) {
            stood = true;
            JscEvents.awardOperator(this, JscEvents.CHAIN_FORMED, ChainMachines.familyOf(machine));
        }
        final List<Long> told = new ArrayList<>();
        for (final long at : formed.get().parts()) {
            final BlockPos pos = BlockPos.of(at);
            final BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ChainFormedBlock) {
                told.add(at);
                if (!state.getValue(ChainFormedBlock.FORMED)) {
                    level.setBlock(pos, state.setValue(ChainFormedBlock.FORMED, true), Block.UPDATE_ALL);
                }
            }
        }
        flagged.set(List.copyOf(told));
    }

    /* What it made is told the advancements, which count each machine's first. */
    @Override
    protected void madeThings(final int count, final long gameTime) {
        super.madeThings(count, gameTime);
        JscEvents.awardOperator(this, JscEvents.CHAIN_MADE, ChainMachines.familyOf(machine));
    }

    /*
     * {@code work} on {@code input} if the machine may run it, a station of {@code era} only linked to its computer,
     * what it takes and makes then kept for the players' games.
     */
    protected Optional<Processing> run(final Level level, final ProcessingInput input, final Processing work,
                                       @Nullable final Era era) {
        final Optional<Processing> linked = link.allows(level, this, work, era);
        linked.ifPresent(allowed -> {
            shows(input, allowed);
            takesByRole(allowed);
        });
        return linked;
    }

    /** Whether {@code a} and {@code b} hold the same stacks, place for place, counts and components alike. */
    protected static boolean sameStacks(final List<ItemStack> a, final List<ItemStack> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            if (!ItemStack.matches(a.get(i), b.get(i))) {
                return false;
            }
        }
        return true;
    }

    /* Keeps what the work takes and makes, for the players' games, only when the work changed. */
    private void shows(final ProcessingInput input, final Processing work) {
        final List<ResourceLocation> in = new ArrayList<>();
        for (final Take take : work.takes()) {
            if (take.index() < input.items().size() && !input.items().get(take.index()).isEmpty()) {
                in.add(BuiltInRegistries.ITEM.getKey(input.items().get(take.index()).getItem()));
            }
        }
        final List<ResourceLocation> out = work.outputs().stream()
                .map(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem())).toList();
        final List<ResourceLocation> fluids = new ArrayList<>();
        for (final Take take : work.fluidTakes()) {
            final FieldFluidTank tank = inputTank(take.index());
            if (!tank.getFluid().isEmpty()) {
                fluids.add(BuiltInRegistries.FLUID.getKey(tank.getFluid().getFluid()));
            }
        }
        for (final MatterTank tank : matter().inputs(MatterState.GAS)) {
            for (int i = 0; i < tank.tanks(); i++) {
                tank.stack(i).ifPresent(stack -> fluids.add(stack.material().id()));
            }
        }
        if (!in.equals(takes.get())) {
            takes.set(in);
        }
        if (!out.equals(makes.get())) {
            makes.set(out);
        }
        if (!fluids.equals(flows.get())) {
            flows.set(fluids);
        }
    }

    /*
     * The pipe markings of {@code formed}'s ports bound to one product, on each face of them out of the machine, where
     * a pipe meets them; a port bound to several products, or by role, names none of its own.
     */
    private List<PortMark> marksOf(final ShapeMatch.Formed formed) {
        if (formed != boundFor) {
            bind(formed);
        }
        final Set<Long> parts = new HashSet<>(formed.parts());
        final List<PortMark> out = new ArrayList<>();
        for (final Map.Entry<Long, Set<ResourceLocation>> port : bound.entrySet()) {
            final PortKind kind = formed.ports().get(port.getKey());
            if (port.getValue().size() != 1 || kind == null) {
                continue;
            }
            final BlockPos at = BlockPos.of(port.getKey());
            // Marked on the sides out of the machine the port is drawn on, the same that alone meet a pipe.
            for (final Direction face : Direction.Plane.HORIZONTAL) {
                if (!parts.contains(at.relative(face).asLong()) && portMeets(at, face)) {
                    out.add(new PortMark(port.getKey(), face, port.getValue().iterator().next(), kind.input()));
                }
            }
        }
        return List.copyOf(out);
    }

    /** The pipe markings on its ports bound to one product, on both sides. */
    public List<PortMark> marks() {
        return marks.get();
    }

    /* Works out where its bound ports stand in {@code formed}, the structure it stands in now. */
    private void bind(final ShapeMatch.Formed formed) {
        boundFor = formed;
        final Optional<MultiblockPattern> pattern = MultiblockPatterns.get(machine.patternId());
        if (pattern.isEmpty()) {
            bound = Map.of();
            roles = Map.of();
            return;
        }
        bound = ChainMachines.products(machine).places(pattern.get(), formed);
        final Map<Long, RolePort> byRole = new HashMap<>();
        for (final char letter : ChainMachines.roles(machine)) {
            final boolean liquid = ChainMachineBlocks.PORTS.get(machine.legend().get(letter)) == PortKind.FLUID_INPUT;
            final List<Long> places = PortProducts.inReadingOrder(pattern.get(), formed, letter);
            for (int k = 0; k < places.size(); k++) {
                byRole.put(places.get(k), new RolePort(k, liquid));
            }
        }
        roles = Map.copyOf(byRole);
    }

    /* Reads which tools its input slots hold, on the server, for its model to show them; its slots change rarely. */
    private void readTools() {
        if (level == null || level.isClientSide()) {
            return;
        }
        final List<ResourceLocation> held = new ArrayList<>();
        for (int slot = 0; slot < getInventory().getSlots(); slot++) {
            final ItemStack stack = getInventory().getStackInSlot(slot);
            if (machine.layout().isInput(slot) && !stack.isEmpty() && usesAsTool(stack)) {
                held.add(BuiltInRegistries.ITEM.getKey(stack.getItem()));
            }
        }
        if (!held.equals(tools.get())) {
            tools.set(held);
        }
    }

    /* Keeps the liquids and the gases {@code work} takes, in its recipe's order, for its ports bound by role. */
    private void takesByRole(final Processing work) {
        if (ChainMachines.roles(machine).isEmpty()) {
            return;
        }
        final List<ResourceLocation> liquids = new ArrayList<>();
        for (final Take take : work.fluidTakes()) {
            final FieldFluidTank tank = inputTank(take.index());
            if (!tank.getFluid().isEmpty()) {
                liquids.add(BuiltInRegistries.FLUID.getKey(tank.getFluid().getFluid()));
            }
        }
        final List<Optional<MatterStack>> held = new ArrayList<>();
        for (final MatterTank tank : matter().inputs(MatterState.GAS)) {
            for (int i = 0; i < tank.tanks(); i++) {
                held.add(tank.stack(i));
            }
        }
        final List<ResourceLocation> gases = new ArrayList<>();
        for (final Take take : work.matterTakes()) {
            if (take.index() < held.size()) {
                held.get(take.index()).ifPresent(stack -> gases.add(stack.material().id()));
            }
        }
        roleLiquids = List.copyOf(liquids);
        roleGases = List.copyOf(gases);
    }

    private void unflag(final Level level) {
        for (final long at : flagged.get()) {
            final BlockPos pos = BlockPos.of(at);
            final BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ChainFormedBlock && state.getValue(ChainFormedBlock.FORMED)) {
                level.setBlock(pos, state.setValue(ChainFormedBlock.FORMED, false), Block.UPDATE_ALL);
            }
        }
        flagged.set(List.of());
    }

    /* A port bound by role: its role, 0 for A, and whether it takes liquid rather than gas. */
    private record RolePort(int role, boolean liquid) {
    }
}
