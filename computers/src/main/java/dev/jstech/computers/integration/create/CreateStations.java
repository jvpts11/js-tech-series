/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.display.GlobalTrainDisplayData.TrainDeparturePrediction;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.schedule.Schedule;
import com.simibubi.create.content.trains.schedule.ScheduleEntry;
import com.simibubi.create.content.trains.schedule.ScheduleItem;
import com.simibubi.create.content.trains.schedule.ScheduleRuntime;
import com.simibubi.create.content.trains.schedule.condition.ScheduleWaitCondition;
import com.simibubi.create.content.trains.schedule.destination.DestinationInstruction;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.regex.PatternSyntaxException;

/**
 * Create's trains as a Station Monitor reads and steers them: the trains that stop at its station, found by their
 * schedules; a train held at the platform by pausing its schedule while it waits there, as Create's own completed
 * schedules pause; a train sent on by its waiting being done; a journey of a schedule pointed at another station; and a
 * schedule opened in Create's own editor, which edits the schedule item in a player's hand, so the train's schedule is
 * put in that empty hand as a marked item and taken back, with what was changed, as the editor closes.
 */
final class CreateStations implements IStations {

    /* The mark on a schedule item that holds a train's schedule while its editor is open. */
    private static final String EDITING = "JscEditsTrain";
    /* Create's schedule item. */
    private static final ResourceLocation SCHEDULE = ResourceLocation.fromNamespaceAndPath("create", "schedule");
    /*
     * How long after the editor closes its schedule is taken back: the edit it sends comes after it closes, so the
     * item is read once the edit has surely arrived.
     */
    private static final int TAKE_BACK_AFTER = 20;
    /* How many kinds of thing a train's cargo names. */
    private static final int NAMED = 3;

    /* The players with a train's schedule open in Create's editor, and when each closed it, or -1 while it is open. */
    private final Map<UUID, Editing> editing = new HashMap<>();

    /**
     * Starts answering for the monitors, and takes back every schedule lent to a hand once its editor closed, thrown
     * or dropped on a death too.
     */
    CreateStations() {
        NeoForge.EVENT_BUS.addListener(PlayerContainerEvent.Close.class, this::closed);
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, this::tick);
        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, this::dropped);
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                forget(player.getInventory());
            }
        });
    }

    @Override
    public StationReport report(final ServerLevel level, final BlockPos station) {
        final GlobalStation stop = stationAt(level, station);
        if (stop == null) {
            return StationReport.EMPTY;
        }
        final List<StationReport.Train> trains = new ArrayList<>();
        for (final Train train : Create.RAILWAYS.trains.values()) {
            if (train.graph != null && !train.derailed && stopsAt(train, stop)) {
                trains.add(train(level, train, stop));
            }
        }
        trains.sort(StationReport.ORDER);
        return new StationReport(stop.name, List.copyOf(trains.subList(0,
                Math.min(trains.size(), StationReport.MOST_TRAINS))));
    }

    @Override
    public boolean pause(final ServerLevel level, final BlockPos station, final UUID id, final boolean paused) {
        final Train train = Create.RAILWAYS.trains.get(id);
        if (train == null) {
            return false;
        }
        if (!paused) {
            train.runtime.paused = false;
            return true;
        }
        final GlobalStation stop = stationAt(level, station);
        if (stop == null || train.getCurrentStation() != stop
                || train.runtime.state != ScheduleRuntime.State.POST_TRANSIT) {
            return false;
        }
        train.runtime.paused = true;
        return true;
    }

    @Override
    public boolean send(final ServerLevel level, final BlockPos station, final UUID id) {
        final Train train = Create.RAILWAYS.trains.get(id);
        final GlobalStation stop = stationAt(level, station);
        if (train == null || stop == null || train.getCurrentStation() != stop) {
            return false;
        }
        final ScheduleRuntime runtime = train.runtime;
        final Schedule schedule = runtime.getSchedule();
        runtime.paused = false;
        if (schedule == null || runtime.state != ScheduleRuntime.State.POST_TRANSIT
                || runtime.currentEntry >= schedule.entries.size()) {
            return false;
        }
        // A column of conditions whose progress reaches its end is done: the schedule moves on at its next tick.
        final List<List<ScheduleWaitCondition>> conditions = schedule.entries.get(runtime.currentEntry).conditions;
        if (!conditions.isEmpty() && !runtime.conditionProgress.isEmpty()) {
            runtime.conditionProgress.set(0, conditions.get(0).size());
        }
        return true;
    }

    @Override
    public boolean setDestination(final ServerLevel level, final UUID id, final int entry, final String station) {
        final Train train = Create.RAILWAYS.trains.get(id);
        final Schedule schedule = train == null ? null : train.runtime.getSchedule();
        if (schedule == null || entry < 0 || entry >= schedule.entries.size()
                || !(schedule.entries.get(entry).instruction instanceof DestinationInstruction destination)) {
            return false;
        }
        destination.getData().putString("Text", station);
        return true;
    }

    @Override
    public boolean edit(final ServerPlayer player, final UUID id) {
        final Train train = Create.RAILWAYS.trains.get(id);
        final Schedule schedule = train == null ? null : train.runtime.getSchedule();
        if (schedule == null || !player.getMainHandItem().isEmpty() || editing.containsKey(player.getUUID())) {
            return false;
        }
        final Item item = scheduleItem();
        if (!(item instanceof MenuProvider editor)) {
            return false;
        }
        final ItemStack held = new ItemStack(item);
        held.set(AllDataComponents.TRAIN_SCHEDULE, schedule.write(player.registryAccess()));
        CustomData.update(DataComponents.CUSTOM_DATA, held, tag -> tag.putUUID(EDITING, id));
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        /*
         * Opening the editor closes the monitor's own window first, so which window is the editor is known only once
         * it stands open: noted before, the monitor's close was taken for the editor's.
         */
        final OptionalInt opened = player.openMenu(editor, buf -> ItemStack.STREAM_CODEC.encode(buf, held));
        if (opened.isEmpty()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            return false;
        }
        editing.put(player.getUUID(), new Editing(id, opened.getAsInt(), -1));
        return true;
    }

    /* Create's schedule item, by its id: its registry entry is a class of a library Create keeps to itself. */
    private static Item scheduleItem() {
        return BuiltInRegistries.ITEM.get(SCHEDULE);
    }

    /* Whether the station named {@code name} is one a journey to {@code filter}, Create's pattern, goes to. */
    private static boolean matches(final String filter, final String name) {
        try {
            return name.matches(filter);
        } catch (final PatternSyntaxException broken) {
            return false;
        }
    }

    private static @Nullable GlobalStation stationAt(final ServerLevel level, final BlockPos station) {
        return level.isLoaded(station) && level.getBlockEntity(station) instanceof StationBlockEntity block
                ? block.getStation() : null;
    }

    /* A train stops at a station when it stands there, is bound for it, or its schedule names it. */
    private static boolean stopsAt(final Train train, final GlobalStation stop) {
        if (train.getCurrentStation() == stop || train.navigation.destination == stop) {
            return true;
        }
        final Schedule schedule = train.runtime.getSchedule();
        if (schedule == null) {
            return false;
        }
        for (final ScheduleEntry entry : schedule.entries) {
            if (entry.instruction instanceof DestinationInstruction destination
                    && matches(destination.getFilterForRegex(), stop.name)) {
                return true;
            }
        }
        return false;
    }

    private static StationReport.Train train(final ServerLevel level, final Train train, final GlobalStation stop) {
        final boolean atPlatform = train.getCurrentStation() == stop;
        final ScheduleRuntime runtime = train.runtime;
        final Map<String, Long> items = new LinkedHashMap<>();
        final Map<String, Long> fluids = new LinkedHashMap<>();
        final int[] passengers = {0};
        for (final Carriage carriage : train.carriages) {
            final IItemHandler held = carriage.storage.getMountedItems();
            for (int slot = 0; held != null && slot < held.getSlots(); slot++) {
                final ItemStack stack = held.getStackInSlot(slot);
                if (!stack.isEmpty()) {
                    items.merge(stack.getHoverName().getString(), (long) stack.getCount(), Long::sum);
                }
            }
            final IFluidHandler tanks = carriage.storage.getFluids();
            for (int tank = 0; tanks != null && tank < tanks.getTanks(); tank++) {
                if (!tanks.getFluidInTank(tank).isEmpty()) {
                    fluids.merge(tanks.getFluidInTank(tank).getHoverName().getString(),
                            (long) tanks.getFluidInTank(tank).getAmount(), Long::sum);
                }
            }
            carriage.forEachPresentEntity(entity -> passengers[0] += entity.getPassengers().size());
        }
        final String waiting = atPlatform && runtime.getSchedule() != null
                && runtime.state == ScheduleRuntime.State.POST_TRANSIT
                ? runtime.getWaitingStatus(level).getString() : "";
        return new StationReport.Train(train.id, train.name.getString(), atPlatform,
                train.navigation.destination == null ? "" : train.navigation.destination.name,
                atPlatform ? 0 : eta(train, stop), train.carriages.size(),
                items.values().stream().mapToLong(Long::longValue).sum(),
                fluids.values().stream().mapToLong(Long::longValue).sum(), cargo(items, fluids), passengers[0],
                false, waiting, steps(runtime));
    }

    /* When the train arrives at the station, in ticks, as Create's departure boards foresee it; -1 when unknown. */
    private static int eta(final Train train, final GlobalStation stop) {
        if (train.runtime.getSchedule() == null || train.runtime.paused) {
            return -1;
        }
        int soonest = -1;
        for (final TrainDeparturePrediction prediction : train.runtime.submitPredictions()) {
            if (stop.name.equals(prediction.destination) && prediction.ticks >= 0
                    && (soonest < 0 || prediction.ticks < soonest)) {
                soonest = prediction.ticks;
            }
        }
        return soonest;
    }

    /* Its schedule as Create's editor shows its cards: each entry's journey, then what it waits for there. */
    private static List<StationReport.Step> steps(final ScheduleRuntime runtime) {
        final Schedule schedule = runtime.getSchedule();
        final List<StationReport.Step> steps = new ArrayList<>();
        if (schedule == null) {
            return steps;
        }
        final boolean waiting = runtime.state == ScheduleRuntime.State.POST_TRANSIT;
        for (int i = 0; i < schedule.entries.size() && steps.size() < StationReport.MOST_STEPS; i++) {
            final ScheduleEntry entry = schedule.entries.get(i);
            final boolean here = i == runtime.currentEntry;
            final boolean past = i < runtime.currentEntry;
            steps.add(new StationReport.Step(i, entry.instruction instanceof DestinationInstruction,
                    entry.instruction.getSummary().getSecond().getString(), here && !waiting, past));
            if (entry.instruction.supportsConditions() && !entry.conditions.isEmpty()
                    && steps.size() < StationReport.MOST_STEPS) {
                steps.add(new StationReport.Step(i, false, conditions(entry.conditions), here && waiting, past));
            }
        }
        return steps;
    }

    /* What an entry waits for: each column's conditions joined, the columns as alternatives. */
    private static String conditions(final List<List<ScheduleWaitCondition>> columns) {
        final List<String> either = new ArrayList<>();
        for (final List<ScheduleWaitCondition> column : columns) {
            final List<String> all = new ArrayList<>();
            for (final ScheduleWaitCondition condition : column) {
                all.add(condition.getSummary().getSecond().getString());
            }
            either.add(String.join(" and ", all));
        }
        return String.join(" or ", either);
    }

    /* A train's cargo, the most of each kind first: "1,728 Iron Ore, 8,000 mB Lava". */
    private static String cargo(final Map<String, Long> items, final Map<String, Long> fluids) {
        final List<String> parts = new ArrayList<>();
        items.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(NAMED).forEach(entry -> parts.add(String.format(Locale.ROOT, "%,d %s",
                        entry.getValue(), entry.getKey())));
        fluids.entrySet().stream().sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder()))
                .limit(NAMED).forEach(entry -> parts.add(String.format(Locale.ROOT, "%,d mB %s",
                        entry.getValue(), entry.getKey())));
        return String.join(", ", parts);
    }

    private void closed(final PlayerContainerEvent.Close event) {
        final Editing open = editing.get(event.getEntity().getUUID());
        if (open != null && open.closedAt() < 0 && open.window() == event.getContainer().containerId
                && event.getEntity() instanceof ServerPlayer player) {
            editing.put(player.getUUID(), new Editing(open.train(), open.window(),
                    player.serverLevel().getGameTime()));
        }
    }

    /*
     * The schedule an editor lent is never a thing of the world's: thrown, or dropped on a death, before it was taken
     * back, what was changed in it goes to its train and the item is gone.
     */
    private void dropped(final EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ItemEntity entity)
                || !marked(entity.getItem(), null)) {
            return;
        }
        event.setCanceled(true);
        for (final Editing open : editing.values()) {
            if (open.closedAt() >= 0 && marked(entity.getItem(), open.train())) {
                give(event.getLevel().registryAccess(), entity.getItem(), open.train());
                return;
            }
        }
    }

    /*
     * Takes back the schedule of each editor closed long enough ago for its edit to have come, or sooner when its
     * player moves it out of their hand, before it gets into a chest.
     */
    private void tick(final ServerTickEvent.Post event) {
        if (editing.isEmpty()) {
            return;
        }
        final Iterator<Map.Entry<UUID, Editing>> each = editing.entrySet().iterator();
        while (each.hasNext()) {
            final Map.Entry<UUID, Editing> entry = each.next();
            final ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                each.remove();
                continue;
            }
            final Editing open = entry.getValue();
            if (open.closedAt() >= 0 && (player.serverLevel().getGameTime() - open.closedAt() >= TAKE_BACK_AFTER
                    || !marked(player.getMainHandItem(), open.train()))) {
                takeBack(player, open.train());
                each.remove();
            }
        }
    }

    /*
     * The edited schedule back to its train, and the item it travelled in taken from wherever its player put it: their
     * inventory, the cursor, or a slot of the window they have open.
     */
    private static void takeBack(final ServerPlayer player, final UUID id) {
        final Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            final ItemStack stack = inventory.getItem(slot);
            if (marked(stack, id)) {
                give(player.registryAccess(), stack, id);
                inventory.setItem(slot, ItemStack.EMPTY);
            }
        }
        final AbstractContainerMenu window = player.containerMenu;
        if (marked(window.getCarried(), id)) {
            give(player.registryAccess(), window.getCarried(), id);
            window.setCarried(ItemStack.EMPTY);
        }
        for (final Slot slot : window.slots) {
            if (marked(slot.getItem(), id)) {
                give(player.registryAccess(), slot.getItem(), id);
                slot.set(ItemStack.EMPTY);
            }
        }
    }

    /* The schedule {@code stack} holds, as it was edited, given to the train {@code id}. */
    private static void give(final HolderLookup.Provider registries, final ItemStack stack, final UUID id) {
        final Schedule edited = ScheduleItem.getSchedule(registries, stack);
        final Train train = Create.RAILWAYS.trains.get(id);
        if (edited != null && train != null && !edited.entries.isEmpty()) {
            edited.savedProgress = Math.min(train.runtime.currentEntry, edited.entries.size() - 1);
            train.runtime.setSchedule(edited, train.runtime.isAutoSchedule);
        }
    }

    /* A schedule left in a player's inventory by an editor the game stopped before it closed is taken away. */
    private static void forget(final Inventory inventory) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (marked(inventory.getItem(slot), null)) {
                inventory.setItem(slot, ItemStack.EMPTY);
            }
        }
    }

    /* Whether {@code stack} is a schedule carrying a train's for its editor, of {@code id} or of any train. */
    private static boolean marked(final ItemStack stack, @Nullable final UUID id) {
        if (!stack.is(scheduleItem())) {
            return false;
        }
        final CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.hasUUID(EDITING) && (id == null || id.equals(tag.getUUID(EDITING)));
    }

    /**
     * A train's schedule open in a player's editor.
     *
     * @param train    the train
     * @param window   the editor's window, by the number the player's game knows it by
     * @param closedAt the game time it closed at, or -1 while it is open
     */
    private record Editing(UUID train, int window, long closedAt) {
    }
}
