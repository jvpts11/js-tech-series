/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.block.FloorServerBlock;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.blockentity.PowerShown;
import dev.jstech.computers.gui.layout.ServerAssemblyLayout;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.item.ServerDrivesHandler;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.operation.payload.RenameServerPayload;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuOpening;
import dev.jstech.core.menu.MenuValidity;
import dev.jstech.core.menu.PlayerSlots;
import dev.jstech.core.menu.SlotGroup;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Menu for assembling a Server: hardware slots (board, CPU, RAM, GPU, PSU) over a Server item's hardware, plus the
 * player inventory. The server is the one in the player's hand, or the one a Floor Server holds, which its writes
 * reach in place and the Floor Server is told of.
 */
public class ServerAssemblyMenu extends CoreMenu {

    private static final int HARDWARE_SLOTS = ServerHardwareHandler.SLOTS;

    /* The server assembled, wherever it is held, and what is told when it changes. */
    private final Supplier<ItemStack> server;
    private final Runnable changed;
    private final ServerHardwareHandler hw;
    /* The drives it carries in its item, a slot for each of its own bays; none for a Floor Server's server. */
    private final ServerDrivesHandler drives;
    private final int driveBays;

    public ServerAssemblyMenu(final int containerId, final Inventory playerInventory,
                              final InteractionHand hand) {
        this(containerId, playerInventory, () -> playerInventory.player.getItemInHand(hand), () -> { },
                player -> player == playerInventory.player
                        && playerInventory.player.getItemInHand(hand).getItem() instanceof ServerItem);
    }

    /** The assembly of the server {@code floor} holds, which stays in the Floor Server as it is changed. */
    public ServerAssemblyMenu(final int containerId, final Inventory playerInventory,
                              final FloorServerBlockEntity floor) {
        this(containerId, playerInventory,
                () -> floor.getServers().getStackInSlot(FloorServerBlockEntity.SERVER_ROW), floor::serverChanged,
                MenuValidity.block(floor.getLevel(), floor.getBlockPos(), FloorServerBlock.class));
    }

    /*
     * The player's game's copy of a Floor Server's assembly: the server it was sent with the window, as the Floor
     * Server's own server is never sent to it otherwise; the window's slots write into it as they are told.
     */
    private ServerAssemblyMenu(final int containerId, final Inventory playerInventory,
                               final FloorServerBlockEntity floor, final ItemStack sent) {
        this(containerId, playerInventory, () -> sent, () -> { },
                MenuValidity.block(floor.getLevel(), floor.getBlockPos(), FloorServerBlock.class));
    }

    private ServerAssemblyMenu(final int containerId, final Inventory playerInventory,
                               final Supplier<ItemStack> server, final Runnable changed,
                               final Predicate<Player> valid) {
        super(ComputingMenus.SERVER_ASSEMBLY_MENU.get(), containerId, playerInventory, valid);
        this.server = server;
        this.changed = changed;
        this.hw = new ServerHardwareHandler(server, changed);
        this.drives = new ServerDrivesHandler(server, changed);
        this.driveBays = drives.getSlots();

        final RackChassis held = ServerItem.chassisOf(server.get());
        final GuiLayout layout = ServerAssemblyLayout.layout(driveBays, held != null && held.isAiServer());
        final List<Slot> hardwareSlots = new ArrayList<>();
        hardwareSlots.add(slot(hw, ServerHardwareHandler.MOBO, layout.slotAt("mobo")));
        hardwareSlots.add(slot(hw, ServerHardwareHandler.PSU, layout.slotAt("psu")));
        for (int i = 0; i < ServerHardwareHandler.CPU; i++) {
            final GuiLayout.SlotPosition at = layout.slotAt("cpu_" + i);
            hardwareSlots.add(new BoardSlot(hw, ServerHardwareHandler.CPU_START + i, at.x(), at.y(), i,
                    this::boardCpuSlots));
        }
        for (int i = 0; i < ServerHardwareHandler.RAM; i++) {
            final GuiLayout.SlotPosition at = layout.slotAt("ram_" + i);
            hardwareSlots.add(new BoardSlot(hw, ServerHardwareHandler.RAM_START + i, at.x(), at.y(), i,
                    this::boardRamSlots));
        }
        // The expansion slots, and on an AI Server the two more seats of its GPU baseboard after them.
        final int[] cardSlots = ServerHardwareHandler.cardSlots(held);
        for (int i = 0; i < cardSlots.length; i++) {
            final GuiLayout.SlotPosition at = layout.slotAt("gpu_" + i);
            hardwareSlots.add(new BoardSlot(hw, cardSlots[i], at.x(), at.y(), i, this::boardGpuSlots));
        }
        // Its drives after its parts, so the parts' slots keep their places in the menu.
        for (int i = 0; i < driveBays; i++) {
            hardwareSlots.add(slot(drives, i, layout.slotAt("disk_" + i)));
        }
        final SlotGroup hardware = slots(hardwareSlots.toArray(Slot[]::new));

        final PlayerSlots player = playerInventory(playerInventory, layout.playerInventoryAt());
        shiftClick(hardware, player.all());
        shiftClick(player.all(), hardware);
    }

    private MotherboardSpec boardSpec() {
        return HardwareRegistry.board(hw.getStackInSlot(ServerHardwareHandler.MOBO));
    }

    /** Why {@code stack} stays out of {@code slot}, when it is one of the server's part slots; nothing otherwise. */
    public List<Component> refusal(final Slot slot, final ItemStack stack) {
        return PartSlots.refusal(slot, hw, stack, hw::refusal, true);
    }

    /** The drive bays the server has of its own, which its screen lays out; none for a Floor Server's server. */
    public int driveBays() {
        return driveBays;
    }

    /** How many of its own bays hold a drive. */
    public int drivesIn() {
        int count = 0;
        for (int i = 0; i < driveBays; i++) {
            if (!drives.getStackInSlot(i).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    /** The chassis of the server assembled, which its screen is titled by. */
    public RackChassis chassis() {
        final var chassis = ServerItem.chassisOf(server.get());
        return chassis != null ? chassis : RackChassis.SERVER;
    }

    public int boardCpuSlots() {
        // The chassis caps the sockets the board offers: the lower of the two wins.
        final MotherboardSpec spec = boardSpec();
        return spec == null ? 0
                : Math.min(Math.min(ServerHardwareHandler.CPU, spec.cpuSlots()), chassis().maxCpus());
    }

    public int boardRamSlots() {
        final MotherboardSpec spec = boardSpec();
        return spec == null ? 0
                : Math.min(Math.min(ServerHardwareHandler.RAM, spec.ramSlots()), chassis().computer().parts().memory());
    }

    public int boardGpuSlots() {
        final MotherboardSpec spec = boardSpec();
        if (spec == null) {
            return 0;
        }
        // An AI Server's cards sit on its GPU baseboard, which has its eight seats whatever slots the board has.
        if (aiServer()) {
            return RackChassis.AI_BASEBOARD_CARDS;
        }
        return Math.min(Math.min(ServerHardwareHandler.GPU, spec.pcieSlots()), chassis().maxPcie());
    }

    /** Whether the server being built is an AI Server, its cards on a GPU baseboard. */
    public boolean aiServer() {
        final RackChassis chassis = chassis();
        return chassis != null && chassis.isAiServer();
    }

    /** What the player's game is sent to open the assembly of the server in {@code hand}. */
    public static void writeHand(final RegistryFriendlyByteBuf buf, final InteractionHand hand) {
        buf.writeBoolean(false);
        buf.writeEnum(hand);
    }

    /** What the player's game is sent to open the assembly of the server {@code floor} holds: where, and the server. */
    public static void writeFloor(final RegistryFriendlyByteBuf buf, final FloorServerBlockEntity floor) {
        buf.writeBoolean(true);
        buf.writeBlockPos(floor.getBlockPos());
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf,
                floor.getServers().getStackInSlot(FloorServerBlockEntity.SERVER_ROW));
    }

    public static ServerAssemblyMenu fromNetwork(final int containerId, final Inventory playerInventory,
                                                 final RegistryFriendlyByteBuf buf) {
        if (!buf.readBoolean()) {
            return new ServerAssemblyMenu(containerId, playerInventory, buf.readEnum(InteractionHand.class));
        }
        final FloorServerBlockEntity floor = MenuOpening.blockEntity(playerInventory, buf,
                FloorServerBlockEntity.class);
        return new ServerAssemblyMenu(containerId, playerInventory, floor,
                ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
    }

    /** What the server's power will draw in its bay: its parts, its supply, the line; it runs on its rack's energy. */
    public PowerShown powerShown() {
        return PowerShown.of(currentBuild(), true);
    }

    /** The supply in its slot, for the DRAW readout to name. */
    public ItemStack psu() {
        return slots.get(1).getItem();
    }

    @Nullable
    public ComputerBuild currentBuild() {
        final List<ItemStack> parts = new ArrayList<>(HARDWARE_SLOTS);
        for (int i = 0; i < HARDWARE_SLOTS; i++) {
            parts.add(slots.get(i).getItem());
        }
        return ServerItem.buildFrom(parts);
    }

    /**
     * The era the server's screen is drawn in: its chassis's, as a computer's screen takes its case's, so an
     * Advanced server reads as Advanced before a board goes in, whatever board it holds.
     */
    @Nullable
    public Era hardwareEra() {
        return chassis().era();
    }

    @Nullable
    public UUID nodeUuid() {
        return ServerItem.nodeUuid(server.get());
    }

    public String serverName() {
        return ServerItem.customName(server.get());
    }

    public void setServerName(final String name) {
        final String capped = name.strip();
        ServerItem.setCustomName(server.get(),
                capped.length() > RenameServerPayload.MAX_LEN
                        ? capped.substring(0,
                            RenameServerPayload.MAX_LEN)
                        : capped);
        changed.run();
        broadcastChanges();
    }
}
