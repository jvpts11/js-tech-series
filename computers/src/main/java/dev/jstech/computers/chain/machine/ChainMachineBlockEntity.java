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
import dev.jstech.computers.neural.CastModels;
import dev.jstech.core.blockentity.FieldFluidTank;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.energy.EnergyStore;
import dev.jstech.core.inventory.ProductFluidHandler;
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
import dev.jstech.core.matter.IMatterHandler;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.matter.MatterTank;
import dev.jstech.core.matter.ProductMatterHandler;
import dev.jstech.core.multiblock.MultiblockPattern;
import dev.jstech.core.multiblock.MultiblockPatterns;
import dev.jstech.core.multiblock.PatternById;
import dev.jstech.core.multiblock.PortKind;
import dev.jstech.core.multiblock.PortProducts;
import dev.jstech.core.multiblock.ShapeMatch;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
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
    /* What it works on now, by id: the items in and out, the liquids in and out, and the gases out. */
    private final ValueField<List<ResourceLocation>> takes;
    private final ValueField<List<ResourceLocation>> makes;
    private final ValueField<List<ResourceLocation>> flows;
    private final ValueField<List<ResourceLocation>> pours;
    private final ValueField<List<ResourceLocation>> vents;
    /* The tools its input slots hold, by id, worked or not: a mask left in a station's slot shows on its model. */
    private final ValueField<List<ResourceLocation>> tools;
    /* The entries it told to draw nothing while its shape stands. */
    private final FormedEntries entries;
    /* The pipe markings on its ports bound to one product, worked out at each check of its shape, for its renderer. */
    private final ValueField<List<PortMark>> marks;
    private final LithoLink link;
    /* Whether its shape stood at the last check, so its forming is told the advancements once. */
    private boolean stood;
    /*
     * Its bound ports, worked out for the structure they stand in: each port bound to products (ChainMachines.products)
     * and its products, and those bound by role (ChainMachines.roles).
     */
    private @Nullable ShapeMatch.Formed boundFor;
    private Map<Long, Set<ResourceLocation>> bound = Map.of();
    private final RolePorts roles = new RolePorts(this);
    /*
     * Set on a machine built since its model shows the face of every port of it; nothing on one of an older world, and
     * where that one's ports once open on every side stand (ChainMachines.openOnce).
     */
    private final ValueField<Boolean> facedPorts;
    private Set<Long> openPorts = Set.of();
    /* The liquids and the gases its recipes take, by id, and the game's recipes they were read from. */
    private Set<ResourceLocation> takenLiquids = Set.of();
    private Set<ResourceLocation> takenGases = Set.of();
    private @Nullable RecipeManager takenFrom;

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
        this.pours = fields().value("Pours", ResourceLocation.CODEC.listOf(), List.<ResourceLocation>of()).toClient();
        this.vents = fields().value("Vents", ResourceLocation.CODEC.listOf(), List.<ResourceLocation>of()).toClient();
        this.tools = fields().value("Tools", ResourceLocation.CODEC.listOf(), List.<ResourceLocation>of()).toClient();
        getInventory().onChange(slot -> {
            if (machine.layout().isInput(slot)) {
                readTools();
            }
        });
        this.entries = new FormedEntries(this);
        this.marks = fields().value("Marks", PortMark.CODEC.listOf(), List.<PortMark>of()).toClient();
        this.link = new LithoLink(machine);
        this.facedPorts = fields().<Boolean>nullable("FacedPorts", Codec.BOOL).save().toClient();
        this.facedPorts.set(true);
        fields().mirror(ChainFormedBlock.FORMED, this::formed);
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

    /** What comes out of what it works on now, by item id. */
    public List<ResourceLocation> makes() {
        return makes.get();
    }

    /** The tools its input slots hold now, by item id, whether it works or not: a mask, a mould. */
    public List<ResourceLocation> tools() {
        return tools.get();
    }

    /** What its model and its screen show of what it works on, or worked on last. */
    public ShownWork shown() {
        return new ShownWork(takes.get(), makes.get(), flows.get(), pours.get(), vents.get(), tools.get());
    }

    /*
     * Its tools read again once it stands in a level, for one loaded from before they were kept, and a gas an inlet
     * let in that it can do nothing with let go.
     */
    @Override
    public void onLoad() {
        super.onLoad();
        readTools();
        ventStrays();
    }

    /**
     * The products the port at {@code part} lets through, as its tag names them: a port bound to products
     * (ChainMachines.products) its own always; an inlet bound by role (ChainMachines.roles) what the recipe takes from
     * its tank while it works one, anything while it is idle, so a recipe that takes others can start.
     */
    @Override
    public Set<ResourceLocation> portProducts(final BlockPos part) {
        final Optional<ShapeMatch.Formed> formed = standing();
        if (formed.isEmpty()) {
            return Set.of();
        }
        final long at = part.asLong();
        final Set<ResourceLocation> fixed = bound.get(at);
        if (fixed != null) {
            return fixed;
        }
        final OptionalInt role = roles.at(at);
        final PortKind kind = formed.get().ports().get(at);
        return role.isEmpty() || kind == null ? Set.of() : roles.products(kind, role.getAsInt());
    }

    /**
     * Where its model draws each port, as every machine's; and on one of an older world, on every side of the ports
     * that were open on all of them then, so what was joined there goes on working.
     */
    @Override
    public boolean portMeets(final BlockPos part, final @Nullable Direction side) {
        return super.portMeets(part, side)
                || facedPorts.get() == null && standing().isPresent() && openPorts.contains(part.asLong());
    }

    /**
     * The input tank the liquid inlet at {@code inlet} gives back from to an empty bucket held to it: one that holds
     * what the inlet takes, or what no recipe of the machine's takes, and that no work in progress has claimed. An
     * inlet bound by role gives back from any, the tank of its own role first. None when nothing is to be given back.
     */
    public Optional<FieldFluidTank> givesBack(final BlockPos inlet) {
        final Set<ResourceLocation> products = portProducts(inlet);
        final OptionalInt role = roles.at(inlet.asLong());
        readTaken();
        final int tanks = layout().inputTanks();
        for (int i = 0; i < tanks; i++) {
            final FieldFluidTank tank = inputTank((role.orElse(0) + i) % tanks);
            if (tank.getFluid().isEmpty()) {
                continue;
            }
            final ResourceLocation held = BuiltInRegistries.FLUID.getKey(tank.getFluid().getFluid());
            final boolean its = role.isPresent() || products.isEmpty() || products.contains(held)
                    || !takenLiquids.contains(held);
            if (its && !claimed(held)) {
                return Optional.of(tank);
            }
        }
        return Optional.empty();
    }

    /*
     * An inlet takes only what some recipe of its machine takes: a line that carries two gases filled an empty tank
     * with the one no recipe uses, and since an inlet gives a line nothing back, the machine never worked again.
     */
    @Override
    public @Nullable IFluidHandler fluidPort(final PortKind kind, final BlockPos part,
                                             final @Nullable Direction side) {
        final IFluidHandler port = super.fluidPort(kind, part, side);
        final OptionalInt role = roles.at(part.asLong());
        if (port != null && role.isPresent()) {
            return roles.liquid(kind, role.getAsInt());
        }
        if (port == null || !kind.input()) {
            return port;
        }
        readTaken();
        return takenLiquids.isEmpty() ? port : new ProductFluidHandler(port, takenLiquids);
    }

    /* The same of its gases. */
    @Override
    public @Nullable IMatterHandler matterPort(final PortKind kind, final BlockPos part,
                                               final @Nullable Direction side) {
        final IMatterHandler port = super.matterPort(kind, part, side);
        final OptionalInt role = roles.at(part.asLong());
        if (port == null || !kind.input()) {
            return port;
        }
        if (role.isPresent()) {
            return roles.gasInlet(role.getAsInt());
        }
        readTaken();
        return takenGases.isEmpty() ? port : new ProductMatterHandler(port, takenGases);
    }

    /* Whether some recipe of its takes {@code liquid}; any does while its recipes take none or are not known yet. */
    boolean takesLiquid(final ResourceLocation liquid) {
        readTaken();
        return takenLiquids.isEmpty() || takenLiquids.contains(liquid);
    }

    /* The same of {@code gas}. */
    boolean takesGas(final ResourceLocation gas) {
        readTaken();
        return takenGases.isEmpty() || takenGases.contains(gas);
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

    /* No smoke of every machine's: what it gives off as it works is its model's own. */
    @Override
    public void animate(final Level level, final BlockPos pos, final RandomSource random) {
    }

    /* One whose liquid outlets are A and B gives the work's first liquid by A and its second by B, never mixed. */
    @Override
    protected boolean liquidsApart() {
        return ChainMachines.roles(machine).stream().anyMatch(letter ->
                ChainMachineBlocks.PORTS.get(machine.legend().get(letter)) == PortKind.FLUID_OUTPUT);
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
                return run(level, input, casting(drawn, input), worked.era());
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
            entries.letGo(level);
            marks.set(List.of());
            return;
        }
        marks.set(marksOf(formed.get()));
        if (!stood) {
            stood = true;
            JscEvents.awardOperator(this, JscEvents.CHAIN_FORMED, ChainMachines.familyOf(machine));
        }
        entries.hide(level, formed.get());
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
            roles.takes(allowed);
            takesEnough(allowed);
        });
        return linked;
    }

    /**
     * Moves {@code tool}, just made on the blank in input {@code blank}, from the output it came out of into that
     * input, where the machine works through it. The blanks left of a stack go out the way the tool came, for a bus
     * or a hand to take: with them in its place the tool stayed in the output, and nothing more could come out.
     */
    protected void setInPlace(final int blank, final Item tool) {
        final int slot = layout().laneInput(0, blank);
        for (int i = 0; i < layout().outputs(); i++) {
            final int out = layout().laneOutput(0, i);
            final ItemStack made = getInventory().getStackInSlot(out);
            if (!made.is(tool)) {
                continue;
            }
            final ItemStack left = getInventory().getStackInSlot(slot);
            if (left.isEmpty()) {
                getInventory().setStackInSlot(slot, getInventory().extractItem(out, 1, false));
            } else if (made.getCount() == 1) {
                getInventory().setStackInSlot(slot, made);
                getInventory().setStackInSlot(out, left);
            }
            return;
        }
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

    /* The same work, its Tallas things carrying the model cast in what it takes, when it takes any that holds one. */
    private static Processing casting(final Processing work, final ProcessingInput input) {
        final List<ItemStack> made = CastModels.carried(input.items(), work.outputs());
        return made == work.outputs() ? work : new Processing(work.takes(), work.fluidTakes(), made,
                work.fluidOutputs(), work.ticks(), work.energyPerTick(), work.matterTakes(), work.matterOutputs(),
                work.byproducts(), work.catalysts());
    }

    /*
     * Has its power entry take, and its store hold, two ticks of what {@code work} draws with its upgrades: a wafer's
     * step draws up to eight times the machine's own watts, and an entry sized for those alone had it crawl on any
     * line. What it takes only ever grows; an upgrade put in or out sizes it anew, and the next tick of work again.
     */
    private void takesEnough(final Processing work) {
        final EnergyStore store = takesEnergy() ? power().portStore() : null;
        if (store == null) {
            return;
        }
        final UpgradeEffect effect = effect();
        final long each = work.energyPerTick() > 0 ? work.energyPerTick() : machine.joulesATick();
        final long enough = effect.energyPerTick(each) * effect.recipesAtOnce() * 2;
        if (store.maxReceive() < enough) {
            store.setMaxReceive(enough);
        }
        if (store.capacity() < enough) {
            store.setCapacity(enough);
        }
    }

    /* Whether work in progress takes {@code liquid}: begun and out of energy, it still needs what it began on. */
    private boolean claimed(final ResourceLocation liquid) {
        boolean working = running();
        for (int lane = 0; lane < layout().lanes() && !working; lane++) {
            working = progress(lane) > 0;
        }
        return working && flows.get().contains(liquid);
    }

    /* Reads which liquids and gases its recipes take, once for each time the game's recipes load. */
    private void readTaken() {
        final RecipeManager recipes = level == null ? null : level.getRecipeManager();
        if (recipes == null || recipes == takenFrom) {
            return;
        }
        takenFrom = recipes;
        final Set<ResourceLocation> liquids = new HashSet<>();
        final Set<ResourceLocation> gases = new HashSet<>();
        for (final Worked worked : ChainMachines.workedBy(machine)) {
            for (final RecipeHolder<ProcessingRecipe> holder : recipes.getAllRecipesFor(worked.kind().type())) {
                for (final SizedFluidIngredient liquid : holder.value().fluidInputs()) {
                    for (final FluidStack each : liquid.getFluids()) {
                        liquids.add(BuiltInRegistries.FLUID.getKey(each.getFluid()));
                    }
                }
                holder.value().matterInputs().forEach(gas -> gases.add(gas.material().id()));
            }
        }
        takenLiquids = Set.copyOf(liquids);
        takenGases = Set.copyOf(gases);
    }

    /*
     * Lets a gas none of its recipes takes out of its input tanks, one an inlet took before it was choosy: the tank
     * takes no other while it holds it, and no inlet gives it back, so the machine would stand for good.
     */
    private void ventStrays() {
        if (level == null || level.isClientSide()) {
            return;
        }
        readTaken();
        if (takenGases.isEmpty()) {
            return;
        }
        for (final MatterTank tank : matter().inputs(MatterState.GAS)) {
            tank.held().filter(held -> !takenGases.contains(held.material().id()))
                    .ifPresent(held -> tank.extract(held.material(), held.amount(), false));
        }
    }

    /* Keeps what the work takes and makes, for the players' games, only when the work changed. */
    private void shows(final ProcessingInput input, final Processing work) {
        final List<ResourceLocation> in = new ArrayList<>();
        for (final Take take : work.takes()) {
            if (take.index() < input.items().size() && !input.items().get(take.index()).isEmpty()) {
                in.add(BuiltInRegistries.ITEM.getKey(input.items().get(take.index()).getItem()));
            }
        }
        // What it only needs, a mould or a phototool, comes after what it uses up, as its recipe names them.
        for (final int slot : work.catalysts()) {
            if (slot < input.items().size() && !input.items().get(slot).isEmpty()) {
                in.add(BuiltInRegistries.ITEM.getKey(input.items().get(slot).getItem()));
            }
        }
        final List<ResourceLocation> fluids = new ArrayList<>();
        for (final Take take : work.fluidTakes()) {
            final FieldFluidTank tank = inputTank(take.index());
            if (!tank.getFluid().isEmpty()) {
                fluids.add(BuiltInRegistries.FLUID.getKey(tank.getFluid().getFluid()));
            }
        }
        keep(takes, in);
        keep(makes, work.outputs().stream().map(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem())).toList());
        keep(flows, fluids);
        keep(pours, work.fluidOutputs().stream().map(stack -> BuiltInRegistries.FLUID.getKey(stack.getFluid()))
                .toList());
        keep(vents, work.matterOutputs().stream().map(stack -> stack.material().id()).toList());
    }

    private static void keep(final ValueField<List<ResourceLocation>> field, final List<ResourceLocation> now) {
        if (!now.equals(field.get())) {
            field.set(now);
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
            final ResourceLocation marked = port.getValue().iterator().next();
            final BlockPos at = BlockPos.of(port.getKey());
            // Marked on the sides out of the machine the port is drawn on, the same that alone meet a pipe.
            for (final Direction face : Direction.Plane.HORIZONTAL) {
                if (!parts.contains(at.relative(face).asLong()) && portMeets(at, face)) {
                    out.add(new PortMark(port.getKey(), face, marked, kind.input()));
                }
            }
        }
        return List.copyOf(out);
    }

    /** The pipe markings on its ports bound to one product, on both sides. */
    public List<PortMark> marks() {
        return marks.get();
    }

    /* The structure it stands in now, its bound ports worked out for it; none while its shape is not whole. */
    private Optional<ShapeMatch.Formed> standing() {
        final MachineStructure structure = structure();
        final Optional<ShapeMatch.Formed> formed = structure == null ? Optional.empty() : structure.structure();
        if (formed.isPresent() && formed.get() != boundFor) {
            bind(formed.get());
        }
        return formed;
    }

    /* Works out where its bound ports stand in {@code formed}, the structure it stands in now. */
    private void bind(final ShapeMatch.Formed formed) {
        boundFor = formed;
        final Optional<MultiblockPattern> pattern = MultiblockPatterns.get(machine.patternId());
        if (pattern.isEmpty()) {
            bound = Map.of();
            openPorts = Set.of();
            roles.unbind();
            return;
        }
        bound = ChainMachines.products(machine).places(pattern.get(), formed);
        openPorts = ChainMachines.openOnce(machine).stream().flatMap(letter ->
                PortProducts.inReadingOrder(pattern.get(), formed, letter).stream()).collect(Collectors.toSet());
        roles.bind(pattern.get(), formed);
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
}
