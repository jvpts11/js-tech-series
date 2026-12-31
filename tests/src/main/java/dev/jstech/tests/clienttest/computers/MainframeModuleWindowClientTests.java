/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.backup.TapeContents;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PowerModuleBlockEntity;
import dev.jstech.computers.client.module.MainframeModuleScreen;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.TapeItem;
import dev.jstech.computers.mainframe.IMainframeModule;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleBlock;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.mainframe.TapeModuleBlockEntity;
import dev.jstech.computers.menu.MainframeModuleMenu;
import dev.jstech.computers.os.media.IDriveFront;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.EraKit;
import dev.jstech.tests.testkit.computers.EraParts;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The windows of a Mainframe's modules as the player sees them: every kind of the Exa's, one after the other by the row
 * under each, and an older one's I/O Module and a Storage Module docked on nothing.
 */
public final class MainframeModuleWindowClientTests {

    private static final BlockPos MAINFRAME = new BlockPos(8, 2, 8);
    private static final Direction FACING = Direction.SOUTH;
    private static final int SETTLE = 8;
    private static final int SCREEN_WAIT = 60;
    private static final int RUNS_WITHIN = 120;
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");
    private static final List<String> JOBS = List.of("Monday", "Tuesday", "Wednesday", "Thursday", "Friday",
            "The museum");

    private MainframeModuleWindowClientTests() {
    }

    @ClientTest(timeoutTicks = 1_600)
    public static void exaModules_openOneFromTheOther(final ClientTestContext ctx) {
        ctx.thenGive(0).thenServer(0, level -> {
            mainframe(ctx, level, EraKit.EXA);
            module(ctx, level, MainframeStyle.EXA, MainframeSide.LEFT, 1, MainframeModuleKind.IO);
            storage(ctx, level);
            cards(ctx, level);
            module(ctx, level, MainframeStyle.EXA, MainframeSide.RIGHT, 1, MainframeModuleKind.POWER);
            tapes(ctx, level);
            memory(ctx, level);
            module(ctx, level, MainframeStyle.EXA, MainframeSide.RIGHT, 4, MainframeModuleKind.COOLING);
        })
                .thenTeleport(SETTLE, MAINFRAME.south(3), Direction.NORTH)
                .thenWaitUntilServer(level -> level.getBlockEntity(ctx.abs(MAINFRAME))
                        instanceof MainframeBlockEntity mainframe && mainframe.isRunning(), RUNS_WITHIN,
                        "the Mainframe to run", level -> "still off")
                .thenRightClick(SETTLE, at(MainframeSide.LEFT, 2))
                .thenAwaitScreen(MainframeModuleScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE, "module-storage")
                .then(0, () -> press(ctx, MainframeModuleMenu.BUTTON_LEFT + 3))
                .thenWaitUntil(() -> shows(ctx, MainframeModuleKind.CARD_EXPANSION), SCREEN_WAIT, "the cards")
                .thenScreenshot(SETTLE, "module-cards")
                .then(0, () -> press(ctx, MainframeModuleMenu.BUTTON_COVER))
                .thenScreenshot(SETTLE, "module-cards-covered")
                .then(0, () -> press(ctx, MainframeModuleMenu.BUTTON_RIGHT + 1))
                .thenWaitUntil(() -> shows(ctx, MainframeModuleKind.POWER), SCREEN_WAIT, "the power")
                .thenScreenshot(SETTLE, "module-power")
                .then(0, () -> press(ctx, MainframeModuleMenu.BUTTON_RIGHT + 2))
                .thenWaitUntil(() -> shows(ctx, MainframeModuleKind.TAPE_LIBRARY), SCREEN_WAIT, "the tapes")
                .thenScreenshot(SETTLE, "module-tape")
                .then(0, () -> press(ctx, MainframeModuleMenu.BUTTON_RIGHT + 3))
                .thenWaitUntil(() -> shows(ctx, MainframeModuleKind.MEMORY_EXPANSION), SCREEN_WAIT, "the memory")
                .thenScreenshot(SETTLE, "module-memory")
                .then(0, () -> press(ctx, MainframeModuleMenu.BUTTON_RIGHT + 4))
                .thenWaitUntil(() -> shows(ctx, MainframeModuleKind.COOLING), SCREEN_WAIT, "the cooling")
                .thenScreenshot(SETTLE, "module-cooling");
    }

    @ClientTest(timeoutTicks = 1_200)
    public static void transitionModules_showTheTrayAndTheLooseOne(final ClientTestContext ctx) {
        ctx.thenGive(0).thenServer(0, level -> {
            mainframe(ctx, level, EraKit.TRANSITION);
            final IoModuleBlockEntity io = (IoModuleBlockEntity) module(ctx, level, MainframeStyle.TRANSITION,
                    MainframeSide.LEFT, 1, MainframeModuleKind.IO);
            io.tray(0).press(level, io.at());
            final ItemStack disc = new ItemStack(ComputingModule.DVD_ROM.get());
            MediaItem.setKind(disc, MediaKind.OS_INSTALL);
            MediaItem.setPayload(disc, DEBIAN);
            io.insert(0, disc);
            io.insert(IDriveFront.portSlot(0), new ItemStack(ComputingModule.USB_FLASH_DRIVE.get()));
            for (int place = 2; place <= MainframeModuleStructure.MOST_A_SIDE + 1; place++) {
                final PartsModuleBlockEntity storage = (PartsModuleBlockEntity) module(ctx, level,
                        MainframeStyle.TRANSITION, MainframeSide.LEFT, place, MainframeModuleKind.STORAGE);
                storage.setPart(0, new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.TB_2)));
                storage.setPart(1, new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.TB_2)));
            }
            module(ctx, level, MainframeStyle.TRANSITION, MainframeSide.RIGHT, 1, MainframeModuleKind.POWER);
        })
                .thenTeleport(SETTLE, MAINFRAME.south(3), Direction.NORTH)
                .thenServer(SETTLE, level -> open(ctx, level, at(MainframeSide.LEFT, 1)))
                .thenAwaitScreen(MainframeModuleScreen.class, SCREEN_WAIT)
                .thenScreenshot(SETTLE, "module-io-tray-out")
                .then(0, () -> press(ctx, MainframeModuleMenu.BUTTON_TRAY))
                .thenScreenshot(SETTLE, "module-io-tray-in")
                .thenTeleport(SETTLE, at(MainframeSide.LEFT, 5).south(2), Direction.NORTH)
                .thenServer(SETTLE, level -> open(ctx, level, at(MainframeSide.LEFT, 5)))
                .thenWaitUntil(() -> shows(ctx, MainframeModuleKind.STORAGE), SCREEN_WAIT, "the loose module")
                .thenScreenshot(SETTLE, "module-loose");
    }

    @ClientTest(timeoutTicks = 1_600)
    public static void olderModules_wearTheirAgesSkins(final ClientTestContext ctx) {
        skins(ctx, EraKit.VINTAGE, MainframeStyle.VINTAGE, "vintage", 0);
        skins(ctx, EraKit.LEGACY, MainframeStyle.LEGACY, "legacy", 1);
        skins(ctx, EraKit.STANDARD, MainframeStyle.STANDARD, "standard", 2);
        skins(ctx, EraKit.ADVANCED, MainframeStyle.ADVANCED, "advanced", 3);
    }

    /* The Storage, Power and Tape modules of a style with no Mainframe by them, each opened in turn. */
    private static void skins(final ClientTestContext ctx, final EraKit kit, final MainframeStyle style,
                              final String name, final int row) {
        final List<MainframeModuleKind> kinds = List.of(MainframeModuleKind.STORAGE, MainframeModuleKind.POWER,
                MainframeModuleKind.TAPE_LIBRARY, MainframeModuleKind.IO);
        for (int i = 0; i < kinds.size(); i++) {
            final MainframeModuleKind kind = kinds.get(i);
            final BlockPos at = new BlockPos(2 + i * 3, 2, 2 + row * 4);
            ctx.thenGive(0).thenServer(0, level -> {
                final BlockEntity made = raise(ctx, level, style, at, kind);
                if (made instanceof PartsModuleBlockEntity parts) {
                    parts.setPart(0, new ItemStack(EraParts.diskFor(kit.era())));
                }
            })
                    .thenTeleport(SETTLE, at.south(1), Direction.NORTH)
                    .thenServer(SETTLE, level -> open(ctx, level, at))
                    .thenWaitUntil(() -> shows(ctx, kind), SCREEN_WAIT, name + "'s " + kind)
                    .thenScreenshot(SETTLE, "module-" + name + "-" + kind.path());
        }
    }

    private static void storage(final ClientTestContext ctx, final ServerLevel level) {
        final PartsModuleBlockEntity storage = (PartsModuleBlockEntity) module(ctx, level, MainframeStyle.EXA,
                MainframeSide.LEFT, 2, MainframeModuleKind.STORAGE);
        for (int bay = 0; bay < 4; bay++) {
            storage.setPart(bay, new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_4)));
        }
    }

    private static void cards(final ClientTestContext ctx, final ServerLevel level) {
        final PartsModuleBlockEntity cards = (PartsModuleBlockEntity) module(ctx, level, MainframeStyle.EXA,
                MainframeSide.LEFT, 3, MainframeModuleKind.CARD_EXPANSION);
        cards.setPart(0, new ItemStack(HardwareItems.GPU_TESSERA_H100.get()));
        cards.setPart(1, new ItemStack(ComputingModule.OPTICAL_NETWORK_CARD.get()));
        cards.turnCover(level);
    }

    private static void memory(final ClientTestContext ctx, final ServerLevel level) {
        final PartsModuleBlockEntity memory = (PartsModuleBlockEntity) module(ctx, level, MainframeStyle.EXA,
                MainframeSide.RIGHT, 3, MainframeModuleKind.MEMORY_EXPANSION);
        for (int bank = 0; bank < 10; bank++) {
            memory.setPart(bank, new ItemStack(ExaModules.RAM_DDR6_262144_RDIMM.get()));
        }
    }

    private static void tapes(final ClientTestContext ctx, final ServerLevel level) {
        final TapeModuleBlockEntity library = (TapeModuleBlockEntity) module(ctx, level, MainframeStyle.EXA,
                MainframeSide.RIGHT, 2, MainframeModuleKind.TAPE_LIBRARY);
        for (int slot = 0; slot < 8; slot++) {
            final ItemStack tape = new ItemStack(ComputingModule.LTO10_TAPE.get());
            if (slot < JOBS.size()) {
                final long room = ((TapeItem) tape.getItem()).format().capacityItems();
                TapeItem.setContents(tape, TapeItem.contents(tape).written(new TapeContents.Spot(UUID.randomUUID(), 0L,
                        room * (92 - slot * 12) / 100, JOBS.get(slot), 0L, 1L, 1, 1)));
            }
            library.tapes().setStackInSlot(slot, tape);
        }
    }

    private static void mainframe(final ClientTestContext ctx, final ServerLevel level, final EraKit kit) {
        final BlockPos at = ctx.abs(MAINFRAME);
        final BlockState state = kit.mainframe().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, FACING);
        level.setBlockAndUpdate(at, state);
        state.getBlock().setPlacedBy(level, at, state, null, ItemStack.EMPTY);
        if (!(level.getBlockEntity(at) instanceof MainframeBlockEntity mainframe)) {
            throw new ClientTestFailure("no Mainframe at " + at);
        }
        final ItemStackHandler slots = mainframe.getInventory();
        final ItemStack board = new ItemStack(kit.mainframeBoard());
        slots.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT, board);
        slots.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START, new ItemStack(EraParts.cpuFor(board.getItem())));
        slots.setStackInSlot(MainframeBlockEntity.COOLER_SLOTS_START, new ItemStack(EraParts.coolerFor(kit.era())));
        slots.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START, new ItemStack(EraParts.ramFor(board.getItem())));
        slots.setStackInSlot(MainframeBlockEntity.PSU_SLOT, new ItemStack(EraParts.psuFor(kit.era())));
        slots.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START, new ItemStack(EraParts.diskFor(kit.era())));
        mainframe.installOs(EraKit.NETWORK_OS);
        mainframe.togglePower();
    }

    /* The window of the module at {@code where}, open for the player as an empty hand on it opens it. */
    private static void open(final ClientTestContext ctx, final ServerLevel level, final BlockPos where) {
        if (!(level.getBlockEntity(ctx.abs(where)) instanceof IMainframeModule module)
                || !MainframeModuleMenu.open(level.players().getFirst(), module)) {
            throw new ClientTestFailure("no window opens at " + ctx.abs(where));
        }
    }

    private static void press(final ClientTestContext ctx, final int button) {
        Objects.requireNonNull(ctx.mc().gameMode, "no game mode")
                .handleInventoryButtonClick(ctx.screen(MainframeModuleScreen.class).getMenu().containerId, button);
    }

    /* Whether the window open is of a module of that kind, and has been told of it. */
    private static boolean shows(final ClientTestContext ctx, final MainframeModuleKind kind) {
        final MainframeModuleScreen open = ctx.openScreen(MainframeModuleScreen.class);
        return open != null && open.getMenu().module().kind() == kind
                && !open.getMenu().readings().facts().isEmpty();
    }

    private static BlockPos at(final MainframeSide side, final int place) {
        return MainframeModuleStructure.place(MAINFRAME, FACING, side, place);
    }

    private static BlockEntity module(final ClientTestContext ctx, final ServerLevel level, final MainframeStyle style,
                                      final MainframeSide side, final int place, final MainframeModuleKind kind) {
        return raise(ctx, level, style, at(side, place), kind);
    }

    /* The module raised whole, facing the player. */
    private static BlockEntity raise(final ClientTestContext ctx, final ServerLevel level, final MainframeStyle style,
                                     final BlockPos where, final MainframeModuleKind kind) {
        final MainframeModuleBlock block = Objects.requireNonNull(MainframeModules.block(kind, style),
                "no " + kind + " module of " + style);
        final BlockPos at = ctx.abs(where);
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, FACING);
        level.setBlockAndUpdate(at, state);
        block.setPlacedBy(level, at, state, null, ItemStack.EMPTY);
        final BlockEntity made = Objects.requireNonNull(level.getBlockEntity(at), "no module at " + at);
        if (made instanceof PowerModuleBlockEntity power) {
            power.setCharge(power.rating().batteryJoules() * 61 / 100);
        }
        return made;
    }
}
