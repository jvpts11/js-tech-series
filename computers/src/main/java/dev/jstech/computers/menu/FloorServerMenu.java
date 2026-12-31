/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.computers.block.FloorServerBlock;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.gui.layout.FloorServerLayout;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.ExpansionCardKind;
import dev.jstech.computers.hardware.FloorServer;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.item.StorageCards;
import dev.jstech.computers.machine.StartRefusal;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.computers.rack.ServerConsoles;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.audio.Audio;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuOpening;
import dev.jstech.core.menu.MenuValidity;
import dev.jstech.core.menu.PlayerSlots;
import dev.jstech.core.menu.SlotGroup;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * The Floor Server's window: the drive bays of its front, its power switch and the button that opens its server's
 * assembly, over the server it holds. The server is in a slot of its own that the window never shows, so the player's
 * game is told of it as of any slot; it never leaves the Floor Server.
 */
@TextHolder
public class FloorServerMenu extends CoreMenu {

    private final FloorServerBlockEntity floor;

    /** The button that switches the server on and off, as the rack's PWR does. */
    public static final int POWER = 0;
    /** The button that opens the server's assembly. */
    public static final int ASSEMBLY = 1;
    /** Why the assembly does not open: the server is working. */
    public static final TextKey SWITCH_OFF_FIRST = TextKey.of("jsc.floor_server.switch_off_first",
            "Switch the server off before opening it");
    private static final TextKey ASSEMBLY_TITLE = TextKey.of("menu.jsc.floor_server_assembly", "Server Assembly");

    public FloorServerMenu(final int containerId, final Inventory playerInventory, final FloorServerBlockEntity be) {
        super(ComputingMenus.FLOOR_SERVER_MENU.get(), containerId, playerInventory,
                MenuValidity.block(be.getLevel(), be.getBlockPos(), FloorServerBlock.class));
        this.floor = be;
        final FloorServer model = be.model();
        final GuiLayout layout = FloorServerLayout.layout(model.trayRows(), model.trayColumns());
        final GuiLayout.SlotPosition icon = layout.slotAt("icon");
        slots(new HeldServerSlot(be.getServers(), icon.x(), icon.y()));
        final IItemHandler front = be.getFrontSlots();
        final Slot[] bays = new Slot[model.drives()];
        for (int i = 0; i < bays.length; i++) {
            final GuiLayout.SlotPosition at = layout.slotAt(FloorServerLayout.bay(i));
            bays[i] = new SlotItemHandler(front, i, at.x(), at.y());
        }
        final SlotGroup bayGroup = slots(bays);
        final PlayerSlots player = playerInventory(playerInventory, layout.playerInventoryAt());
        shiftClick(bayGroup, player.all());
        shiftClick(player.all(), bayGroup);
        data(be.fields().menuData());
        button(POWER, this::switchPower);
        button(ASSEMBLY, this::openAssembly);
    }

    public static FloorServerMenu fromNetwork(final int containerId, final Inventory playerInventory,
                                              final RegistryFriendlyByteBuf buf) {
        return new FloorServerMenu(containerId, playerInventory,
                MenuOpening.blockEntity(playerInventory, buf, FloorServerBlockEntity.class));
    }

    /** A double click gathers the disks the player carries, never the ones in the server's trays. */
    @Override
    public boolean canTakeItemForPickAll(final ItemStack stack, final Slot slot) {
        return slot.container instanceof Inventory && super.canTakeItemForPickAll(stack, slot);
    }

    /** Which of the Floor Servers this is: its era, its title and the trays of its front. */
    public FloorServer model() {
        return floor.model();
    }

    public BlockPos floorPos() {
        return floor.getBlockPos();
    }

    /** The Floor Server's own item, which its window shows as the server's picture. */
    public Item blockItem() {
        return floor.getBlockState().getBlock().asItem();
    }

    /** The server the Floor Server holds, as the window was last told of it. */
    public ItemStack server() {
        return slots.get(0).getItem();
    }

    /** Whether its server's bay is switched on. */
    public boolean powerOn() {
        return (floor.bayPowerShown() & 1 << FloorServerBlockEntity.SERVER_ROW) != 0;
    }

    /**
     * Whether its server is working: whole, and switched on. One with parts still to go in, as every new one is, does
     * nothing whatever its switch says, and opens to take them.
     */
    public boolean working() {
        final ComputerBuild build = ServerItem.build(server());
        return powerOn() && build != null && build.isPowered();
    }

    public boolean networkLinked() {
        return floor.linkedShown();
    }

    /** How many of its bays hold a drive. */
    public int drives() {
        int drives = 0;
        for (int i = 0; i < model().drives(); i++) {
            drives += bayStack(i).isEmpty() ? 0 : 1;
        }
        return drives;
    }

    /**
     * The disk the server boots from, counted among its bays from 0, or -1 when none carries a system: the one its
     * firmware was told to boot when that one carries a system, else the first that does.
     */
    public int bootDisk() {
        final List<ItemStack> bays = new ArrayList<>();
        for (int i = 0; i < model().drives(); i++) {
            bays.add(bayStack(i));
        }
        return OsDisks.systemDiskSlot(bays.size(), bays::get, ServerConsoles.bootDisk(server()));
    }

    /** The system the server boots, or null when none of its disks carries one. */
    @Nullable
    public OsDef system() {
        final int disk = bootDisk();
        if (disk < 0) {
            return null;
        }
        final ResourceLocation id = OsDisks.systemOn(bayStack(disk));
        return id == null ? null : OsRegistry.getOs(id);
    }

    /** The array its RAID controller runs, or none without one. */
    public RaidMode raidMode() {
        return StorageCards.raidMode(ServerItem.card(server(), ExpansionCardKind.RAID_CONTROLLER));
    }

    /* The drive in bay {@code index}, as the window was last told of it. */
    private ItemStack bayStack(final int index) {
        return slots.get(1 + index).getItem();
    }

    /* The bay's switch, which is the server's power button, pressed by the player. */
    private void switchPower(final Player player) {
        if (floor.getLevel() instanceof ServerLevel level) {
            Audio.at(level, floor.getBlockPos(), ComputingSounds.POWER_BUTTON);
            StartRefusal.tell(player, floor.startRefusal(FloorServerBlockEntity.SERVER_ROW));
            floor.toggleBayPower(FloorServerBlockEntity.SERVER_ROW);
        }
    }

    /* Its server's assembly, over the server it holds: only switched off, as a server is opened only out of power. */
    private void openAssembly(final Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (working()) {
            serverPlayer.displayClientMessage(GameText.component(SWITCH_OFF_FIRST), true);
            return;
        }
        /*
         * A server not whole yet has its switch on and nothing running: opening it leaves the switch off, so it does not
         * start with its case open the moment its last part goes in.
         */
        floor.setBayPower(FloorServerBlockEntity.SERVER_ROW, false);
        final FloorServerBlockEntity held = floor;
        serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new ServerAssemblyMenu(id, inventory,
                held), GameText.component(ASSEMBLY_TITLE)), buf -> ServerAssemblyMenu.writeFloor(buf, held));
    }

    /** The server's own slot: never shown, never taken from or put in, there only so the window knows the server. */
    private static final class HeldServerSlot extends SlotItemHandler {

        HeldServerSlot(final IItemHandler handler, final int x, final int y) {
            super(handler, FloorServerBlockEntity.SERVER_ROW, x, y);
        }

        @Override
        public boolean isActive() {
            return false;
        }

        @Override
        public boolean mayPickup(final Player player) {
            return false;
        }

        @Override
        public boolean mayPlace(final ItemStack stack) {
            return false;
        }
    }
}
