/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.backup.TapeDrive;
import dev.jstech.computers.block.WanGatewayBlock;
import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.gui.layout.ModuleWindowLayout;
import dev.jstech.computers.mainframe.ConsoleModuleBlockEntity;
import dev.jstech.computers.mainframe.IMainframeModule;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleChain;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.mainframe.TapeModuleBlockEntity;
import dev.jstech.computers.mainframe.window.IoReadings;
import dev.jstech.computers.mainframe.window.ModuleReader;
import dev.jstech.computers.mainframe.window.ModuleReadings;
import dev.jstech.computers.mainframe.window.ModuleRow;
import dev.jstech.computers.mainframe.window.ModuleSlots;
import dev.jstech.computers.mainframe.window.ModuleWindowTexts;
import dev.jstech.computers.mainframe.window.TapeReadings;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.plant.CoolingModuleBlockEntity;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuOpening;
import dev.jstech.core.menu.MenuValidity;
import dev.jstech.core.menu.PlayerSlots;
import dev.jstech.core.menu.SlotGroup;
import dev.jstech.core.menu.SyncedValue;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * The menu of a Mainframe's module, whatever its kind: the places of its parts where its picture shows them, the
 * player's inventory, what the module says of itself and the Mainframe's rows, both worked out on the server; and its
 * buttons, which open the other modules of the rows and the Mainframe, and work the cover, the trays and the start.
 */
public final class MainframeModuleMenu extends CoreMenu {

    private final BlockEntity entity;
    private final IMainframeModule module;
    /* On the server alone. */
    @Nullable
    private final ModuleReader reader;
    private final SyncedValue<ModuleReadings> readings;
    private final SyncedValue<ModuleRow> row;
    private final int parts;

    /** The Card Expansion Module's cover, off or back on. */
    public static final int BUTTON_COVER = 1;
    /** The I/O Module starts its Mainframe from the system in it. */
    public static final int BUTTON_BOOT = 2;
    /** The Cooling Module's switch, redstone, fuse and battery, on the window every machine has. */
    public static final int BUTTON_CONTROLS = 3;
    /** The Mainframe the row runs from. */
    public static final int BUTTON_MAINFRAME = 4;
    /** The tray of bay {@code BUTTON_TRAY + bay}. */
    public static final int BUTTON_TRAY = 5;
    /** The module at a place of the left row, from {@code BUTTON_LEFT + 1}, or of the right one. */
    public static final int BUTTON_LEFT = 10;
    public static final int BUTTON_RIGHT = 20;
    /* How far past the player's reach the others of a row are still opened from here: a row is five blocks long. */
    private static final double REACH_MARGIN = 6.0;

    public MainframeModuleMenu(final int containerId, final Inventory inventory, final BlockEntity entity) {
        super(ComputingMenus.MAINFRAME_MODULE_MENU.get(), containerId, inventory, MenuValidity.blockEntity(entity));
        if (!(entity instanceof IMainframeModule standing)) {
            throw new IllegalStateException("No Mainframe module stands at " + entity.getBlockPos());
        }
        this.entity = entity;
        this.module = standing;
        this.reader = entity.getLevel() instanceof ServerLevel level
                ? new ModuleReader(level, standing, this::getCarried) : null;
        final MainframeModuleKind kind = standing.kind();
        final SlotGroup partGroup = slots(this.partSlots(kind).toArray(Slot[]::new));
        this.parts = partGroup.end();
        final PlayerSlots player = playerInventory(inventory, ModuleWindowLayout.layout(kind).playerInventoryAt());
        shiftClick(partGroup, player.all());
        shiftClick(player.main(), partGroup, player.hotbar());
        shiftClick(player.hotbar(), partGroup, player.main());
        this.readings = synced("readings", ModuleReadings.STREAM_CODEC, ModuleReadings.NONE, () -> this.reader.read());
        this.row = synced("row", ModuleRow.STREAM_CODEC, ModuleRow.NOWHERE, () -> this.reader.row());
        this.declareButtons();
    }

    public static MainframeModuleMenu fromNetwork(final int containerId, final Inventory inventory,
                                                  final RegistryFriendlyByteBuf buf) {
        return new MainframeModuleMenu(containerId, inventory,
                MenuOpening.blockEntity(inventory, buf, BlockEntity.class));
    }

    /** Opens the window of {@code module} for {@code player}, when its kind has one. */
    public static boolean open(final ServerPlayer player, final IMainframeModule module) {
        if (!ModuleReader.hasWindow(module.kind()) || !(module instanceof BlockEntity entity)) {
            return false;
        }
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new MainframeModuleMenu(id, inventory, entity),
                entity.getBlockState().getBlock().getName()), buf -> buf.writeBlockPos(entity.getBlockPos()));
        return true;
    }

    /* A click may put a part in or take one out, which the window says at once rather than at its next reading. */
    @Override
    public void clicked(final int slotId, final int button, final ClickType clickType, final Player player) {
        super.clicked(slotId, button, clickType, player);
        this.changed();
    }

    @Override
    public ItemStack quickMoveStack(final Player player, final int index) {
        final ItemStack moved = super.quickMoveStack(player, index);
        this.changed();
        return moved;
    }

    /** The module. */
    public IMainframeModule module() {
        return this.module;
    }

    /** What it says of itself, as last told. */
    public ModuleReadings readings() {
        return this.readings.get();
    }

    /** The Mainframe's rows, as last told. */
    public ModuleRow row() {
        return this.row.get();
    }

    /** How many places of its own come before the player's slots. */
    public int parts() {
        return this.parts;
    }

    /* The module's places, each where its picture shows it. */
    private List<Slot> partSlots(final MainframeModuleKind kind) {
        final List<GuiLayout.SlotPosition> at = ModuleWindowLayout.parts(kind);
        final List<Slot> out = new ArrayList<>();
        switch (this.module) {
            case PartsModuleBlockEntity held -> {
                final ModuleSlots places = new ModuleSlots(held.slots(), n -> held.coverOn(), held::partLeaves);
                for (int n = 0; n < held.places(); n++) {
                    out.add(slot(places, n, at.get(n)));
                }
            }
            case TapeModuleBlockEntity library -> {
                // The tape in the drive stays until its work is done.
                final ModuleSlots places = new ModuleSlots(library.tapes(), n -> n == this.inTheDrive(library),
                        n -> {
                        });
                for (int n = 0; n < library.tapes().getSlots(); n++) {
                    out.add(slot(places, n, at.get(n)));
                }
            }
            case IoModuleBlockEntity front -> {
                final ModuleSlots places = new ModuleSlots(front.slots(), front::shut, front::partLeaves);
                for (int n = 0; n < IoModuleBlockEntity.BAYS + front.ports(); n++) {
                    if (n >= IoModuleBlockEntity.BAYS || front.kind(n) != null) {
                        out.add(new TraySlot(places, n, at.get(n)));
                    }
                }
            }
            default -> {
            }
        }
        return out;
    }

    /* The shelf of the tape in the drive, or -1: the drive's own on the server, as last told on the player's side. */
    private int inTheDrive(final TapeModuleBlockEntity library) {
        if (onClient()) {
            return this.readings().figures().isEmpty() ? -1 : this.readings().figure(TapeReadings.IN_DRIVE);
        }
        final TapeDrive drive = library.tapeDrive(0);
        return drive.busy() ? drive.tape() : -1;
    }

    private void declareButtons() {
        button(BUTTON_MAINFRAME, this::openMainframe);
        for (int place = 1; place <= MainframeModuleStructure.MOST_A_SIDE; place++) {
            final int at = place;
            button(BUTTON_LEFT + place, player -> this.openNeighbour(player, MainframeSide.LEFT, at));
            button(BUTTON_RIGHT + place, player -> this.openNeighbour(player, MainframeSide.RIGHT, at));
        }
        switch (this.module) {
            case PartsModuleBlockEntity held -> button(BUTTON_COVER, player -> {
                if (player.level() instanceof ServerLevel level) {
                    held.turnCover(level);
                    this.changed();
                }
            });
            case IoModuleBlockEntity front -> {
                for (int bay = 0; bay < IoModuleBlockEntity.BAYS; bay++) {
                    final int at = bay;
                    button(BUTTON_TRAY + bay, player -> this.pressTray(front, at));
                }
                button(BUTTON_BOOT, player -> this.boot(front));
            }
            case CoolingModuleBlockEntity cooling -> button(BUTTON_CONTROLS, player -> {
                if (player instanceof ServerPlayer serverPlayer) {
                    cooling.openControls(serverPlayer);
                }
            });
            default -> {
            }
        }
    }

    private void pressTray(final IoModuleBlockEntity front, final int bay) {
        if (front.kind(bay) == null || front.kind(bay).reads() == null || !(front.level() instanceof ServerLevel in)) {
            return;
        }
        if (front.reading(bay)) {
            this.say(ModuleWindowTexts.BEING_READ.text());
            return;
        }
        front.tray(bay).press(in, front.at());
        this.changed();
    }

    /* The system's disc, its tray slid in for it, or its stick: the Mainframe restarts into it. */
    private void boot(final IoModuleBlockEntity front) {
        final int slot = IoReadings.startsFrom(front);
        final AbstractModularCabinetBlockEntity mainframe = front.mainframe();
        if (slot < 0 || mainframe == null || !(front.level() instanceof ServerLevel in)) {
            return;
        }
        if (slot < IoModuleBlockEntity.BAYS && front.tray(slot).isOpen()) {
            front.tray(slot).press(in, front.at());
        }
        if (!FirmwarePayloads.restartFrom(in, mainframe, front.volume(slot))) {
            this.say(ModuleWindowTexts.WILL_NOT.text());
        }
        this.changed();
    }

    private void openMainframe(final Player player) {
        final MainframeModuleChain.Standing at = this.standing();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        if (at == null) {
            this.say(ModuleWindowTexts.NO_MAINFRAME.text());
        } else if (this.reaches(player, at.mainframe().getBlockPos())) {
            final AbstractModularCabinetBlockEntity cabinet = at.mainframe();
            if (cabinet instanceof WanGatewayBlockEntity gateway) {
                WanGatewayBlock.open(serverPlayer, gateway.getBlockPos(), gateway);
            } else if (cabinet instanceof MainframeBlockEntity mainframe) {
                serverPlayer.openMenu(new SimpleMenuProvider((id, inventory, p) -> new MainframeMenu(id, inventory,
                        mainframe), mainframe.getBlockState().getBlock().getName()),
                        buf -> buf.writeBlockPos(mainframe.getBlockPos()));
            }
        }
    }

    /* Another module of the rows, on its own window; the Console sits the player down at its screen. */
    private void openNeighbour(final Player player, final MainframeSide side, final int place) {
        final MainframeModuleChain.Standing at = this.standing();
        if (at == null || !(player instanceof ServerPlayer serverPlayer)
                || !(this.entity.getLevel() instanceof ServerLevel level)) {
            return;
        }
        final List<IMainframeModule> along = MainframeModuleChain.row(level, at.mainframe(), side);
        final IMainframeModule there = place <= along.size() ? along.get(place - 1) : null;
        if (there == null || there == this.module || !this.reaches(player, there.origin())) {
            return;
        }
        if (there instanceof ConsoleModuleBlockEntity console) {
            final Text why = console.sitDown(serverPlayer, level);
            if (why != null) {
                this.say(why);
            }
        } else {
            open(serverPlayer, there);
        }
    }

    @Nullable
    private MainframeModuleChain.Standing standing() {
        return this.entity.getLevel() == null ? null
                : MainframeModuleChain.standingOf(this.entity.getLevel(), this.module);
    }

    /* Whether the player's hand reaches {@code pos} from where they stand, saying so when it does not. */
    private boolean reaches(final Player player, final BlockPos pos) {
        final boolean near = player.canInteractWithBlock(pos, REACH_MARGIN);
        if (!near) {
            this.say(ModuleWindowTexts.TOO_FAR.text());
        }
        return near;
    }

    private void say(final Text what) {
        if (this.reader != null) {
            this.reader.say(what);
        }
    }

    private void changed() {
        if (this.reader != null) {
            this.reader.changed();
        }
    }

    /* A place on the I/O Module's front, there to click only while it is not shut: a disc lies on a tray that is out. */
    private static final class TraySlot extends SlotItemHandler {

        private final ModuleSlots places;

        TraySlot(final ModuleSlots places, final int index, final GuiLayout.SlotPosition at) {
            super(places, index, at.x(), at.y());
            this.places = places;
        }

        @Override
        public boolean isActive() {
            return !this.places.shut().test(this.getSlotIndex());
        }
    }
}
