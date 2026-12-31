/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.block.IEraChassisBlock;
import dev.jstech.computers.block.MiningComputerStructure;
import dev.jstech.computers.block.MiningComputerTexts;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.hardware.CaseParts;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.ComputerDef;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.PsuTexts;
import dev.jstech.computers.hardware.RigPower;
import dev.jstech.computers.item.MiningRiserItem;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.portable.AlertKind;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StoreSink;
import dev.jstech.computers.teracoin.TeracoinHashrate;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.audio.LoopRequest;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.FieldItemHandler;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.BlockDrops;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * The Mining Computer (computers/docs/design/teracoin.md): a computer with no case, an open frame holding its mining
 * board flat on the deck, the supply and the disk beside it, and its graphics cards standing on risers along the rail
 * above. The board, the processor, the memory, the supply, the disk and the risers go in at its assembly screen; the
 * cards are seated on the risers in the world, the rig switched off, each riser carrying a card of its own era or an
 * older one.
 *
 * <p>Its cards sit on risers, which carry each card on one lane, so a card mines at its whole power whatever slot it
 * hangs from ({@link TeracoinHashrate}). It is cooled by the air it stands in, so it has no cooler and no fan seats.
 */
public class MiningComputerBlockEntity extends AbstractSmallComputerBlockEntity
        implements IComputerTerminalHost, IAssemblyComputer {

    /* The risers put in at the assembly screen, one for each of the board's x1 slots, the n-th carrying card n. */
    private final FieldItemHandler risers = fields().items("Risers", MOST_RISERS).save().toClient().slotLimit(1)
            .accepts(this::takesRiser);
    /*
     * The supplies beside the first, which has the slot every computer has: with them the rig takes four. They wear,
     * fail and are swapped one by one.
     */
    private final FieldItemHandler supplies = fields().items("Supplies", RigPower.PLACES - 1).save().toClient()
            .slotLimit(1).accepts((place, stack) -> isValidForSlot(PSU_SLOT, stack)).onChange(place -> partsMoved())
            .onLoad(this::markBuildDirty);
    /*
     * The places whose supplies the cards are shared among, a bit each: those that were in as the rig was switched on,
     * and those put in since. One taken out of a running rig stays among them, so its cards go dark rather than land
     * on the others, until the rig is switched off. Nothing in a rig saved before it took more than one.
     */
    private final IntField wired = fields().integer("WiredSupplies", 0).save();
    /* How the supplies share the work, as every player who sees the rig knows it. */
    private final ValueField<RigPower> sharing = fields().value("Sharing", SHARING, RigPower.NONE).toClient();
    private final PsuWearing.Clock[] supplyClocks = {new PsuWearing.Clock(), new PsuWearing.Clock(),
        new PsuWearing.Clock()};
    /* The same as the last build was worked out with. */
    private RigPower power = RigPower.NONE;
    /* MINE AT START: when the rig starts, its miner goes to work in the background with the settings it last had. */
    private final BoolField mineAtStart = fields().flag("MineAtStart", false).save().toMenu();
    /* Whether its cards' fans are heard: whether it mines, worked out on the server and sent to the client. */
    private final BoolField fans = fields().flag("Fans", false).toClient();
    /* Values the assembly menu shows: worked out on the server, received by the client while the menu is open. */
    private final DerivedInt assemblyRunning = fields().derived("AssemblyRunning", this::isRunning).toMenu();
    private final DerivedInt assemblyBuildValid = fields().derived("AssemblyBuildValid", this::buildValid).toMenu();
    private final DerivedInt assemblyCapacity = fields().derived("AssemblyCapacity",
            () -> (int) Math.min(Integer.MAX_VALUE, capacity())).toMenu();
    private final DerivedInt assemblyRamBuffer = fields().derived("AssemblyRamBuffer",
            () -> (int) Math.min(Integer.MAX_VALUE, ramBuffer())).toMenu();
    private final DerivedInt assemblyAutoStart = fields().derived("AssemblyAutoStart", this::isAutoStart).toMenu();
    private final DerivedInt assemblyOnNetwork = fields().derived("AssemblyOnNetwork",
            () -> networkUuid() != null).toMenu();
    private final DerivedInt assemblyHashrate = fields().derived("AssemblyHashrate",
            () -> (int) Math.min(Integer.MAX_VALUE, hashrate())).toMenu();
    private final DerivedInt assemblyMining = fields().derived("AssemblyMining", this::mining).toMenu();
    /* Whether it ran on the tick before: the tick it starts is when MINE AT START sets its miner going. */
    private boolean ranBefore;

    // Slot layout, kept public so the menu, the screen and the renderer address slots by name.
    public static final int MOTHERBOARD_SLOT = 0;
    public static final int CPU_SLOT = 1;
    public static final int RAM_SLOTS_START = 2;
    public static final int RAM_SLOTS = 2;
    public static final int CARD_SLOTS_START = 4;
    public static final int CARD_SLOTS = 8;
    public static final int PSU_SLOT = 12;
    public static final int DISK_SLOT = 13;
    /** The most risers a rig carries: the Advanced's eight. */
    public static final int MOST_RISERS = 8;
    /** What a rig's frame counts, whatever its era: one processor, two modules, eight cards, one disk, no bay. */
    public static final CaseParts PARTS = new CaseParts(1, RAM_SLOTS, CARD_SLOTS, 1, 0, 0);
    private static final Codec<RigPower> SHARING = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.listOf().fieldOf("feeders").forGetter(RigPower::feeders),
            Codec.INT.listOf().fieldOf("loads").forGetter(RigPower::loads),
            Codec.INT.listOf().fieldOf("tops").forGetter(RigPower::tops),
            Codec.INT.fieldOf("working").forGetter(RigPower::working)
    ).apply(i, RigPower::new));

    public MiningComputerBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.MINING_COMPUTER_BE.get(), pos, state);
    }

    /** What a Mining Computer of {@code era} is: its era's mining board in an open frame cooled by the air. */
    public static ComputerDef computer(final Era era) {
        return new ComputerDef(era, Set.of(FormFactor.MNG), HostScope.MINING_COMPUTER, PARTS);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final MiningComputerBlockEntity be) {
        if (level instanceof ServerLevel serverLevel) {
            be.tickNode(serverLevel);
            be.tickStart();
            be.tickSupplies(serverLevel);
        }
    }

    /** The supplies beside the first, by place from the second on; the first is in {@link #PSU_SLOT}. */
    public FieldItemHandler supplies() {
        return supplies;
    }

    /** The supply in {@code place}, from 0 for the first; empty for none. The server's to ask. */
    public ItemStack supply(final int place) {
        return place == 0 ? psuStack() : place < 0 || place >= RigPower.PLACES ? ItemStack.EMPTY
                : supplies.getStackInSlot(place - 1);
    }

    /** The supply in {@code place} as every player who sees the rig knows it, on either side: its item, or null. */
    public @Nullable ResourceLocation supplyPart(final int place) {
        if (place == 0) {
            return installedPart(PSU_SLOT);
        }
        final ItemStack supply = supply(place);
        return supply.isEmpty() ? null : BuiltInRegistries.ITEM.getKey(supply.getItem());
    }

    /** How the supplies share the work, as every player who sees the rig knows it, on either side. */
    public RigPower sharing() {
        return sharing.get();
    }

    /** The risers, the n-th carrying card n. */
    public FieldItemHandler risers() {
        return risers;
    }

    /** The era of the rig's frame: the board it takes, its risers, and how many of them. */
    public Era rigEra() {
        return getBlockState().getBlock() instanceof IEraChassisBlock chassis ? chassis.chassisEra()
                : HardwareEra.STANDARD;
    }

    /** How many risers the rig carries: four, six or eight, as its era's frame has room for. */
    public int riserCount() {
        return MiningComputerStructure.risers(rigEra());
    }

    /** Whether riser {@code index} is in. */
    public boolean hasRiser(final int index) {
        return index >= 0 && index < riserCount() && !risers.getStackInSlot(index).isEmpty();
    }

    /** The card standing on riser {@code index}, or nothing. */
    public ItemStack cardOn(final int index) {
        return index < 0 || index >= CARD_SLOTS ? ItemStack.EMPTY
                : getHardware().getStackInSlot(CARD_SLOTS_START + index);
    }

    /**
     * The card standing on riser {@code index} as every player who sees the rig knows it, on either side: its item, or
     * null for none.
     */
    @Nullable
    public ResourceLocation cardPart(final int index) {
        return index < 0 || index >= CARD_SLOTS ? null : installedPart(CARD_SLOTS_START + index);
    }

    /** Whether every riser the rig carries is in, with a card standing on it. */
    public boolean everyRiserHoldsACard() {
        for (int i = 0; i < riserCount(); i++) {
            if (!hasRiser(i) || cardOn(i).isEmpty()) {
                return false;
            }
        }
        return riserCount() > 0;
    }

    /** How many cards stand on the risers, on either side. */
    public int seatedCards() {
        int seated = 0;
        for (int i = 0; i < riserCount(); i++) {
            seated += cardPart(i) == null ? 0 : 1;
        }
        return seated;
    }

    /** Whether the rig is switched off, the only way its cards are seated or taken off. */
    public boolean switchedOff() {
        return !isManualOn() && !isRunning();
    }

    /**
     * Why {@code card} cannot stand on riser {@code index} now, or null when it can: the rig must be off, the riser
     * in and free, and the card a graphics card the riser carries, of its era or an older one, that the board takes.
     */
    @Nullable
    public TextKey seatRefusal(final int index, final ItemStack card) {
        if (!switchedOff()) {
            return MiningComputerTexts.SWITCH_OFF_FIRST;
        }
        if (!hasRiser(index)) {
            return MiningComputerTexts.NO_RISER;
        }
        if (!cardOn(index).isEmpty()) {
            return MiningComputerTexts.RISER_TAKEN;
        }
        if (!(HardwareRegistry.card(card) instanceof GpuSpec gpu)) {
            return MiningComputerTexts.ONLY_GRAPHICS_CARDS;
        }
        if (!(risers.getStackInSlot(index).getItem() instanceof MiningRiserItem riser) || !riser.carries(gpu.era())) {
            return MiningComputerTexts.TOO_NEW_FOR_RISER;
        }
        return isValidForSlot(CARD_SLOTS_START + index, card) ? null : MiningComputerTexts.BOARD_REFUSES;
    }

    /** Seats one of {@code card} on riser {@code index}, taking it from the stack; whether it went on. */
    public boolean seat(final int index, final ItemStack card) {
        if (seatRefusal(index, card) != null) {
            return false;
        }
        getHardware().setStackInSlot(CARD_SLOTS_START + index, card.split(1));
        return true;
    }

    /** Takes the card off riser {@code index}, the rig off; nothing when it carries none or the rig runs. */
    public ItemStack unseat(final int index) {
        if (!switchedOff() || cardOn(index).isEmpty()) {
            return ItemStack.EMPTY;
        }
        final ItemStack card = cardOn(index).copy();
        getHardware().setStackInSlot(CARD_SLOTS_START + index, ItemStack.EMPTY);
        return card;
    }

    /**
     * Lets fall, as the rig breaks, what it carries on its risers, the risers themselves and the supplies beside the
     * first: the cards were seated in the world and come off it there; the rest goes with the rig's item.
     */
    public void spillRigging(final ServerLevel level, final BlockPos at) {
        for (int i = 0; i < CARD_SLOTS; i++) {
            final ItemStack card = cardOn(i);
            if (!card.isEmpty()) {
                getHardware().setStackInSlot(CARD_SLOTS_START + i, ItemStack.EMPTY);
                BlockDrops.drop(level, at, card);
            }
        }
        for (int i = 0; i < MOST_RISERS; i++) {
            final ItemStack riser = risers.getStackInSlot(i);
            if (!riser.isEmpty()) {
                risers.setStackInSlot(i, ItemStack.EMPTY);
                BlockDrops.drop(level, at, riser);
            }
        }
        for (int i = 0; i < supplies.getSlots(); i++) {
            final ItemStack supply = supplies.getStackInSlot(i);
            if (!supply.isEmpty()) {
                supplies.setStackInSlot(i, ItemStack.EMPTY);
                BlockDrops.drop(level, at, supply);
            }
        }
    }

    /** Whether MINE AT START is on. */
    public boolean mineAtStart() {
        return mineAtStart.get();
    }

    /** Throws MINE AT START. */
    public void toggleMineAtStart() {
        mineAtStart.set(!mineAtStart.get());
    }

    /** What its build hashes a second, its cards on their risers. */
    public long hashrate() {
        final ComputerBuild build = currentBuild();
        return build == null ? 0L : TeracoinHashrate.of(build, true);
    }

    /** The hashrate the open assembly screen shows. */
    public long assemblyHashrate() {
        return assemblyHashrate.getAsInt();
    }

    /** Whether the rig mines, as every player who sees it knows it, on either side. */
    public boolean visualMining() {
        return fans.get();
    }

    /** Whether the open assembly screen shows the rig mining: running, its miner at work. */
    public boolean assemblyMining() {
        return assemblyMining.isSet();
    }

    /* Its cards hang from risers, a lane each: none is cut by the slot it hangs from. */
    @Override
    public boolean cardsOnRisers() {
        return true;
    }

    /* An open frame has no front: no USB port and no bay. */
    @Override
    public int casePorts() {
        return 0;
    }

    /* Its cards are seated in the world on the risers; only a graphics card a riser in place carries goes there. */
    @Override
    public boolean isValidForSlot(final int slot, final ItemStack stack) {
        if (slot >= CARD_SLOTS_START && slot < CARD_SLOTS_START + CARD_SLOTS) {
            final int index = slot - CARD_SLOTS_START;
            if (!(HardwareRegistry.card(stack) instanceof GpuSpec gpu) || !hasRiser(index)
                    || !(risers.getStackInSlot(index).getItem() instanceof MiningRiserItem riser)
                    || !riser.carries(gpu.era())) {
                return false;
            }
        }
        return super.isValidForSlot(slot, stack);
    }

    /** Every block of the rig, the origin among them: one, or two side by side. */
    @Override
    public List<BlockPos> bodyBlocks() {
        final BlockState state = getBlockState();
        if (!state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            return List.of(worldPosition);
        }
        return MiningComputerStructure.allPositions(worldPosition,
                state.getValue(HorizontalDirectionalBlock.FACING), rigEra());
    }

    /** The whole rig is one connection surface: a peripheral cable may meet it on either of its blocks. */
    @Override
    public Set<Long> occupiedPositions(final long ownerPos) {
        final Set<Long> positions = new HashSet<>();
        for (final BlockPos block : bodyBlocks()) {
            positions.add(block.asLong());
        }
        return positions;
    }

    /** The whole rig: the renderer draws it from this block alone. */
    public AABB renderBox() {
        AABB box = new AABB(worldPosition);
        for (final BlockPos block : bodyBlocks()) {
            box = box.minmax(new AABB(block));
        }
        return box;
    }

    /** The facing of the rig: where its front, the cards' brackets, looks. */
    public Direction facing() {
        final BlockState state = getBlockState();
        return state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
    }

    // Network node: on its network it is a computer addressed as a PC is.

    @Override
    protected void registerNode(final NetworkSystem system, final NetworkUuid network) {
        system.registerPersonalComputer(new NetworkSystem.PersonalComputerNode(
                nodeUuid(), network, capacity(), worldPosition.asLong()));
    }

    @Override
    protected void unregisterNode(final NetworkSystem system, final NetworkUuid network) {
        system.unregisterPersonalComputer(network, nodeUuid());
    }

    // Local storage: what its disk holds.

    @Override
    public LocalStore localStore() {
        return new LocalStore(storeDisks(), this::setChanged);
    }

    @Override
    public int usableStorageSlots() {
        return 0;
    }

    @Override
    public long localStorageUsed() {
        return localStore().used();
    }

    @Override
    public long localStorageCapacity() {
        final ComputerBuild build = currentBuild();
        return build == null ? 0L : Math.max(0L, build.totalStorageItems() - reservedByOs());
    }

    @Override
    public IDataSink localStorage() {
        return new StoreSink(localStore());
    }

    // IComputerTerminalHost: read-only monitoring (the rest is inherited from the base)

    @Override
    public boolean computerRunning() {
        return isRunning();
    }

    @Override
    public boolean computerBuildValid() {
        return buildValid();
    }

    @Override
    public int networkLinkState() {
        return networkUuid() != null ? 1 : 0;
    }

    @Override
    public long orchestrationCapacity() {
        return capacity();
    }

    @Override
    public int computerQueues() {
        return isRunning() ? 1 : 0;
    }

    @Override
    public long computerRamBuffer() {
        return ramBuffer();
    }

    @Override
    public boolean isMainframeHost() {
        return false;
    }

    @Override
    public int networkServerCount() {
        if (networkUuid() != null && level instanceof ServerLevel serverLevel) {
            return NetworkSystem.get(serverLevel).serversOf(networkUuid()).size();
        }
        return 0;
    }

    // The values the assembly menu shows.

    @Override
    public boolean assemblyRunning() {
        return assemblyRunning.isSet();
    }

    @Override
    public boolean assemblyBuildValid() {
        return assemblyBuildValid.isSet();
    }

    @Override
    public long assemblyCapacity() {
        return assemblyCapacity.getAsInt();
    }

    @Override
    public long assemblyRamBuffer() {
        return assemblyRamBuffer.getAsInt();
    }

    @Override
    public boolean assemblyAutoStart() {
        return assemblyAutoStart.isSet();
    }

    @Override
    public boolean assemblyOnNetwork() {
        return assemblyOnNetwork.isSet();
    }

    /** Its cards' fans on their open frame, heard while it mines. */
    @Override
    public List<LoopRequest> machineLoops() {
        return fans.get() ? List.of(LoopRequest.of(ComputingSounds.MINING_RIG_FANS)) : List.of();
    }

    /*
     * Its cards are shared among its supplies: one whose supply is out, has failed or is asked for more than it gives
     * is not there for the rig, which hashes and draws without it. A rig whose first supply cannot hold what it feeds
     * is judged by that supply alone, and does not start.
     */
    @Override
    ComputerBuild fed(final ComputerBuild build) {
        final List<Integer> cards = new ArrayList<>(Collections.nCopies(riserCount(), 0));
        int board = build.powerDraw();
        for (int i = 0; i < build.pcieCards().size(); i++) {
            final int riser = build.cardSeats().get(i);
            final int watts = build.pcieCards().get(i).tdpWatts();
            if (riser < cards.size()) {
                cards.set(riser, watts);
                board -= watts;
            }
        }
        final List<PsuSpec> giving = new ArrayList<>(RigPower.PLACES);
        for (int place = 0; place < RigPower.PLACES; place++) {
            final ItemStack supply = supply(place);
            giving.add(PsuConditions.failed(supply) ? null : HardwareRegistry.psu(supply));
        }
        power = RigPower.of(board, cards, giving, wired.get() == 0 ? suppliesIn() : wired.get());
        final PsuSpec together = power.together(giving);
        final PsuSpec from = together == null ? build.psu() : together;
        return build.fedBy(power.works(0) ? power::feeds : riser -> power.feeder(riser) == 0, from);
    }

    /* The first supply feeds the board and its own cards alone. */
    @Override
    int supplyLoad(final ComputerBuild build) {
        return power.loads().getFirst();
    }

    /* A supply put into a running rig joins those the cards are shared among; one taken out stays among them. */
    @Override
    void hardwareChanged() {
        final int in = suppliesIn();
        wired.set(ranBefore ? wired.get() | in : in);
        super.hardwareChanged();
    }

    /* A supply beside the first went in or came out, a part of the machine as any other. */
    private void partsMoved() {
        if (level != null && !level.isClientSide()) {
            markBuildDirty();
            hardwareChanged();
        }
    }

    /* The places with a supply in, a bit each. */
    private int suppliesIn() {
        int out = 0;
        for (int place = 0; place < RigPower.PLACES; place++) {
            out |= supply(place).isEmpty() ? 0 : 1 << place;
        }
        return out;
    }

    /*
     * The supplies beside the first wear as it does, each by what it gives; one that fails turns off the cards it
     * feeds. A rig switched off shares its cards among whatever supplies are in it. Then what the players see is told.
     */
    private void tickSupplies(final ServerLevel level) {
        final boolean running = isRunning();
        final int in = suppliesIn();
        if (!running && wired.get() != in) {
            wired.set(in);
            markBuildDirty();
        }
        for (int place = 1; place < RigPower.PLACES; place++) {
            final ItemStack supply = supply(place);
            final long ticks = supplyClocks[place - 1].due(level.getGameTime(), running && power.works(place)
                    && power.loads().get(place) > 0);
            final PsuWearing.Outcome worn = ticks <= 0L ? null
                    : PsuWearing.wear(supply, power.loads().get(place), ticks, false, level.random);
            if (worn == null) {
                continue;
            }
            markDirtyOnly();
            final String name = supply.getHoverName().getString();
            if (worn.failedNow()) {
                partsMoved();
                logAlert(level, EventLevel.ERROR, AlertKind.POWER, PsuTexts.LOG_ONE_OF_MANY_FAILED.with(place + 1,
                        name));
                JscEvents.awardOperator(this, JscEvents.PSU_FAILED);
            } else {
                supplyWarns(level, worn, name);
            }
        }
        sharing.set(currentBuild() == null ? RigPower.NONE : power);
    }

    /* A riser of the rig's own era, in one of the slots its frame has room for. */
    private boolean takesRiser(final int slot, final ItemStack stack) {
        return slot < riserCount() && stack.getItem() instanceof MiningRiserItem riser && riser.era() == rigEra();
    }

    /* The rig started this tick with MINE AT START on: its miner goes to work in the background. */
    private void tickStart() {
        fans.set(mining());
        final boolean running = isRunning();
        if (running && !ranBefore && mineAtStart.get()) {
            final ComputerConsoleState console = console();
            if (console != null) {
                console.miner().setBackground(true);
                // Saved with the rig, so a world closed and opened again finds the miner still at work.
                setChanged();
            }
        }
        ranBefore = running;
    }

    /* Running with its miner at work. */
    private boolean mining() {
        final ComputerConsoleState console = console();
        return isRunning() && console != null && console.miner().hashrate() > 0L
                && console.miner().running(level == null ? 0L : level.getGameTime());
    }
}
