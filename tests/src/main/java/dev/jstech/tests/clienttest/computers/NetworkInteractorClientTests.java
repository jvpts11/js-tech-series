/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.NetworkInteractorApp;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.MultiStagePattern;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.client.developer.ScreenGestures;
import dev.jstech.core.client.gui.component.DrawnComponents;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.TestMachines;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.CraftingRig;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Client tests for the Network Interactor's improvements as the player meets them: the mod and category
 * filters and the remembered view, the keyboard on the grid with the favourites it stars, the grips that
 * reshape the window, the details panel saying what makes an item, and the craft popup offering the recipes
 * that make an item side by side and saying what differs.
 */
public final class NetworkInteractorClientTests {

    private NetworkInteractorClientTests() {
    }

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 40;
    /** Long enough for a cold start's POST to play out on the monitor before the desktop shows. */
    private static final int BOOT_WAIT = 400;

    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos CRAFTING_COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation FRAMES_XP =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp");
    private static final String NETWORK_LAUNCHER = "Network";
    private static final String IRON_ID = "item|minecraft:iron_ingot";
    /** The band's first hotbar cell, after its three rows of the main inventory, and half a cell. */
    private static final int HOTBAR_BAND_CELL = 27;
    private static final int CELL_HALF = 9;
    /** The Favourites tab, last of the seven: Status, Local, Network, Federated, Crafting, Operations, Favourites. */
    private static final int FAVOURITES_TAB = 6;
    /* An order big enough to be still running while the test clicks its detail. */
    private static final int BIG_ORDER = 64;
    /* A point inside a maximized window's left edge, where the desktop's first column of icons stands under it. */
    private static final int ICON_CORNER = 20;

    /*
     * The horizontal grip, the window's corner out, the vertical grip, the corner back in over the widened grid and,
     * maximized, the vertical grip again, each dragged slowly the way a hand drags them, a step a tick, with the
     * player's own items in the band: at every step the items sit on the cells the program draws, never where they
     * were. Drawing the right edge back in folds the grid's extra columns away and slides the band with them, the
     * case where the items once stood for a frame where their cells had been.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void grips_draggedSlowlyKeepTheItemsOnTheirCells(final ClientTestContext ctx) {
        final int[] from = new int[2];
        final int[] widened = new int[2];
        ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity cc = world.placeRunningCraftingComputer(CRAFTING_COMPUTER);
                    TestWorldBuilder.installDesktop(cc, FRAMES_XP, Programs.CRAFTING_MANAGER);
                    cc.togglePower();
                    cc.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenGive(1, new ItemStack(Items.IRON_INGOT, 16), new ItemStack(Items.OAK_LOG, 8),
                        new ItemStack(Items.REDSTONE, 32), new ItemStack(Items.DIAMOND, 3))
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(2, () -> launch(ctx))
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(4, () -> pressAt(ctx, from, point(ctx, interactor(ctx).horizontalGripCenter())));
        dragSlowly(ctx, from, 0, 6, "the horizontal grip");
        ctx.thenScreenshot(1, "grip-folded")
                .then(1, () -> pressAt(ctx, from, corner(ctx)));
        dragSlowly(ctx, from, 12, 5, "the window's corner out");
        ctx.thenScreenshot(1, "window-resized")
                .then(4, () -> pressAt(ctx, from, point(ctx, interactor(ctx).verticalGripCenter())));
        dragSlowly(ctx, from, 6, 0, "the vertical grip");
        ctx.thenScreenshot(1, "grid-widened-in-window")
                .then(1, () -> {
                    System.arraycopy(hotbarCell(ctx), 0, widened, 0, 2);
                    pressAt(ctx, from, corner(ctx));
                });
        dragSlowly(ctx, from, -12, 0, "the window's corner back in");
        ctx.thenScreenshot(1, "window-narrowed")
                .then(1, () -> ctx.assertTrue(hotbarCell(ctx)[0] < widened[0], "drawing the right edge back in"
                        + " folds the grid's extra columns away and slides the band left; the first hotbar cell was at"
                        + " x " + widened[0] + " and is at x " + hotbarCell(ctx)[0]))
                .then(1, () -> ctx.screen(DesktopScreen.class).windowFor(NETWORK_LAUNCHER).toggleMaximize())
                .then(4, () -> pressAt(ctx, from, point(ctx, interactor(ctx).verticalGripCenter())));
        dragSlowly(ctx, from, 6, 0, "the vertical grip");
        ctx.thenScreenshot(1, "grid-widened")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                // Escape drops a selection first, so a second one may be needed to leave the screen.
                .then(2, () -> {
                    if (ctx.mc().screen != null) {
                        ctx.key(GLFW.GLFW_KEY_ESCAPE);
                    }
                })
                .thenAwaitNoScreen(SCREEN_WAIT)
                // The items go, so the tests after this one start with an empty inventory.
                .thenServer(0, level -> ctx.serverPlayer().getInventory().clearContent());
    }

    /**
     * A water bucket taken up from the band and left-clicked onto the network's grid hands over its water and comes
     * back empty, as a right click does: a left click stored the bucket itself, water and all, as an item.
     */
    @ClientTest(timeoutTicks = 1800)
    public static void interactor_aLeftClickedBucketHandsOverItsWater(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), FRAMES_XP, Programs.CRAFTING_MANAGER);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                    net.seed(Items.COBBLESTONE, 4);
                })
                .thenServer(0, level -> {
                    ctx.serverPlayer().getInventory().clearContent();
                    ctx.serverPlayer().getInventory().setItem(0, new ItemStack(Items.WATER_BUCKET));
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(2, () -> launch(ctx))
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).networkTabCenter())))
                .thenWaitUntil(() -> interactor(ctx).listedNames().contains("Cobblestone"), SCREEN_WAIT,
                        "the network grid to list the stone")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).inventoryBandSlotCenter(HOTBAR_BAND_CELL))))
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).gridFirstCellCenter())))
                .thenWaitUntilServer(level -> NetworkStorage.of(level, mainframe(ctx, level).networkUuid())
                                .count(StorageKey.of(new FluidStack(Fluids.WATER, 1))) == FluidType.BUCKET_VOLUME,
                        SCREEN_WAIT, "the bucket's water to go into the network",
                        level -> "water=" + NetworkStorage.of(level, mainframe(ctx, level).networkUuid())
                                .count(StorageKey.of(new FluidStack(Fluids.WATER, 1))))
                .thenServer(2, level -> {
                    ctx.assertTrue(NetworkStorage.of(level, mainframe(ctx, level).networkUuid())
                                    .count(StorageKey.of(Items.WATER_BUCKET)) == 0,
                            "the bucket itself is not stored");
                    ctx.assertTrue(ctx.serverPlayer().containerMenu.getCarried().is(Items.BUCKET)
                                    || ctx.serverPlayer().getInventory().countItem(Items.BUCKET) == 1,
                            "the empty bucket comes back");
                })
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(2, () -> {
                    if (ctx.mc().screen != null) {
                        ctx.key(GLFW.GLFW_KEY_ESCAPE);
                    }
                })
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenServer(0, level -> {
                    ctx.serverPlayer().containerMenu.setCarried(ItemStack.EMPTY);
                    ctx.serverPlayer().getInventory().clearContent();
                });
    }

    /**
     * The grid narrows by the mod that made the item and by its category, on top of the search; the
     * horizontal grip folds the inventory's top rows away; and all of it comes back with the window after
     * the screen was closed and the monitor opened again.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void interactor_filtersByModAndCategoryAndRemembersTheView(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), FRAMES_XP, Programs.CRAFTING_MANAGER);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                    net.seed(Items.RAW_IRON, 32);
                    net.seed(Items.IRON_INGOT, 8);
                    net.seed(Items.OAK_LOG, 16);
                    net.seed(ComputingModule.ETHERNET_CABLE.asItem(), 4);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(2, () -> launch(ctx))
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).networkTabCenter())))
                .thenWaitUntil(() -> interactor(ctx).listedNames().contains("Iron Ingot"), SCREEN_WAIT,
                        "the network grid to list the seeded ingots")
                .then(1, () -> ctx.assertTrue(interactor(ctx).listedNames().size() == 4,
                        "four kinds seeded; got " + interactor(ctx).listedNames()))
                // The mod filter: only J's Computers' cable is not Minecraft's.
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).modFilterCenter())))
                .then(1, () -> ctx.assertTrue(interactor(ctx).filterMenuOpen()
                                && interactor(ctx).filterMenuLabels().contains("Jsc")
                                && interactor(ctx).filterMenuLabels().contains("Minecraft"),
                        "the mod drop-down lists the mods in view; got " + interactor(ctx).filterMenuLabels()))
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).filterMenuPoint("Jsc"))))
                .then(1, () -> ctx.assertTrue(interactor(ctx).modFilter().equals("jsc")
                                && interactor(ctx).listedNames().size() == 1
                                && interactor(ctx).listedNames().get(0).contains("Cable"),
                        "the mod filter must leave the cable alone; got " + interactor(ctx).listedNames()))
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).modFilterCenter())))
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).filterMenuPoint("Any mod"))))
                .then(1, () -> ctx.assertTrue(interactor(ctx).modFilter().isEmpty() && interactor(ctx).listedNames().size() == 4,
                        "clearing the mod filter brings everything back; got " + interactor(ctx).listedNames()))
                // The category filter: the ingot is the one ingot; raw iron is a raw material, the log a block.
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).categoryFilterCenter())))
                .then(1, () -> ctx.assertTrue(interactor(ctx).filterMenuLabels().contains("Ingots")
                                && interactor(ctx).filterMenuLabels().contains("Raw materials"),
                        "the category drop-down lists the categories in view; got " + interactor(ctx).filterMenuLabels()))
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).filterMenuPoint("Ingots"))))
                .then(1, () -> ctx.assertTrue(interactor(ctx).listedNames().equals(List.of("Iron Ingot")),
                        "the category filter must leave the ingot alone; got " + interactor(ctx).listedNames()))
                // The search stacks on the filters.
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).searchFieldCenter())))
                .then(1, () -> ctx.type("iron"))
                .then(1, () -> ctx.assertTrue(interactor(ctx).searchText().equals("iron")
                                && interactor(ctx).listedNames().equals(List.of("Iron Ingot")),
                        "the search and the category filter stack; got " + interactor(ctx).listedNames()))
                // An agent's Backspace and its typing, through the gestures its tools make, edit the search alike.
                .then(1, () -> ScreenGestures.key(ctx.mc().screen, GLFW.GLFW_KEY_BACKSPACE))
                .then(1, () -> ctx.assertTrue(interactor(ctx).searchText().equals("iro"),
                        "the agent's Backspace reaches the search; got " + interactor(ctx).searchText()))
                .then(1, () -> ScreenGestures.type(ctx.mc().screen, 'n'))
                .then(1, () -> ctx.assertTrue(interactor(ctx).searchText().equals("iron"),
                        "and its typing; got " + interactor(ctx).searchText()))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).categoryFilterCenter())))
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).filterMenuPoint("Any category"))))
                .then(1, () -> ctx.assertTrue(interactor(ctx).listedNames().equals(List.of("Iron Ingot", "Raw Iron")),
                        "the search alone lists both irons; got " + interactor(ctx).listedNames()))
                // The horizontal grip folds the inventory down to two rows and the grid grows.
                .then(1, () -> {
                    final NetworkInteractorApp app = interactor(ctx);
                    final int[] grip = app.horizontalGripCenter();
                    ctx.dragDesktop(point(ctx, grip), point(ctx, new int[] {grip[0], grip[1] + 2 * 18}));
                })
                .then(2, () -> ctx.assertTrue(interactor(ctx).inventoryRowsShown() == 2,
                        "dragging the grip two rows down folds two rows away; got " + interactor(ctx).inventoryRowsShown()))
                // A wide window has room for more grid columns: the vertical grip gives them.
                .then(1, () -> ctx.screen(DesktopScreen.class).windowFor(NETWORK_LAUNCHER).toggleMaximize())
                .then(2, () -> {
                    final NetworkInteractorApp app = interactor(ctx);
                    final int[] grip = app.verticalGripCenter();
                    ctx.dragDesktop(point(ctx, grip), point(ctx, new int[] {grip[0] + 2 * 18, grip[1]}));
                })
                .then(2, () -> ctx.assertTrue(interactor(ctx).gridColumns() == 11,
                        "dragging the grip two cells right gives the grid two columns; got " + interactor(ctx).gridColumns()))
                .thenScreenshot(2, "filters-and-grips")
                // Close the screen and open the monitor again: the view comes back as it was.
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                // Escape drops a selection first, so a second one may be needed to leave the screen.
                .then(2, () -> {
                    if (ctx.mc().screen != null) {
                        ctx.key(GLFW.GLFW_KEY_ESCAPE);
                    }
                })
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window to come back")
                .then(2, () -> ctx.assertTrue(interactor(ctx).searchText().equals("iron")
                                && interactor(ctx).inventoryRowsShown() == 2
                                && interactor(ctx).gridColumns() == 11
                                && interactor(ctx).activeTab() == 2,
                        "the search, the grips and the tab must come back; search=" + interactor(ctx).searchText()
                                + " rows=" + interactor(ctx).inventoryRowsShown() + " cols=" + interactor(ctx).gridColumns()
                                + " tab=" + interactor(ctx).activeTab()))
                // Another tab picked starts with an empty search: the words typed on this one are not for it.
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).craftingTabCenter())))
                .then(2, () -> ctx.assertTrue(interactor(ctx).searchText().isEmpty(),
                        "the Crafting tab starts with an empty search; got " + interactor(ctx).searchText()))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                // Escape drops a selection first, so a second one may be needed to leave the screen.
                .then(2, () -> {
                    if (ctx.mc().screen != null) {
                        ctx.key(GLFW.GLFW_KEY_ESCAPE);
                    }
                })
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /**
     * The keyboard walks the grid: the arrows move the dotted cell, F stars the item (the machine keeps the
     * star, and the Favourites tab shows it), Enter opens the request dialog, and the slash puts the keyboard
     * in the search. The details panel follows the keyboard's cell and says what makes the item.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void interactor_keyboardWalksTheGridAndStarsFavourites(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), FRAMES_XP, Programs.CRAFTING_MANAGER);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                    CraftingRig.direct(world, net.cc(), TestMachines.KILN.get());
                    net.seed(Items.COAL, 12);
                    net.seed(Items.IRON_INGOT, 8);
                    net.seed(Items.RAW_IRON, 32);
                })
                .thenServer(SETTLE + 2, level -> {
                    final TestWorldBuilder world = TestWorldBuilder.at(level, ctx.origin());
                    final CraftingComputerBlockEntity cc = world.blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class);
                    ctx.assertTrue(cc.loadMachineRecipe(NetworkRecipe.ofProcessing(
                            smelt(Items.RAW_IRON, Items.IRON_INGOT, 200).withName("Blast", ""))) != null,
                            "the smelting recipe goes into the kiln's interface");
                    ctx.assertTrue(cc.loadPattern(new CraftingPattern(grid(Items.IRON_INGOT), new ItemStack(Items.IRON_NUGGET, 9))),
                            "the nugget pattern loads into the ROM");
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(2, () -> launch(ctx))
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).networkTabCenter())))
                // The search is remembered from the last window on this client: empty it the way a player would.
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).searchFieldCenter())))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_BACKSPACE))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenWaitUntil(() -> interactor(ctx).listedNames().equals(List.of("Coal", "Iron Ingot", "Raw Iron")), SCREEN_WAIT,
                        "the network grid to list the three kinds by name",
                        () -> "search=" + interactor(ctx).searchText() + " listed=" + interactor(ctx).listedNames())
                .then(1, () -> ctx.assertTrue(!interactor(ctx).keyboardHint().isEmpty(), "the hint line says what the keys do"))
                .then(1, () -> ctx.assertTrue(interactor(ctx).gridCaption().equals("NETWORK STORAGE")
                                && interactor(ctx).storageCapacity() > 0
                                && interactor(ctx).storageUsed() > 0,
                        "the well is captioned and the status bar has a gauge to draw; caption=" + interactor(ctx).gridCaption()
                                + " capacity=" + interactor(ctx).storageCapacity() + " used=" + interactor(ctx).storageUsed()))
                // Right, Right: the keyboard lands on the coal, then the ingot.
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_RIGHT))
                .then(1, () -> ctx.assertTrue(interactor(ctx).keyCell() == 0,
                        "the first arrow puts the keyboard on the first cell; got " + interactor(ctx).keyCell()))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_RIGHT))
                .then(1, () -> ctx.assertTrue(interactor(ctx).keyCell() == 1 && interactor(ctx).detailsName().equals("Iron Ingot"),
                        "the keyboard's cell is the ingot and the details follow it; cell=" + interactor(ctx).keyCell()
                                + " details=" + interactor(ctx).detailsName()))
                .thenWaitUntil(() -> !interactor(ctx).detailsMadeBy().isEmpty(), SCREEN_WAIT,
                        "the details panel to learn what makes the ingot")
                // A machine recipe names no machine: the interface that holds it knows which one it feeds.
                .then(1, () -> ctx.assertTrue(interactor(ctx).detailsMadeBy().get(0).equals("Blast · processing")
                                && interactor(ctx).detailsUsedIn().contains("Iron Nugget"),
                        "made by the furnace recipe, used in the nugget pattern; madeBy=" + interactor(ctx).detailsMadeBy()
                                + " usedIn=" + interactor(ctx).detailsUsedIn()))
                // Control, Shift and F star it: at once in the window, and on the machine.
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_F, GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SHIFT))
                .then(1, () -> ctx.assertTrue(interactor(ctx).favouriteIds().contains(IRON_ID),
                        "Control+Shift+F stars the keyboard's item; got " + interactor(ctx).favouriteIds()))
                .thenWaitUntilServer(level -> TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class)
                                .console().settings().isFavourite(IRON_ID),
                        SCREEN_WAIT, "the machine to keep the star",
                        level -> "favourites=" + TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class).console().settings().favourites())
                .thenScreenshot(2, "starred")
                // The Favourites tab lists the starred ingot alone; Enter there opens its request dialog.
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).favouritesTabCenter())))
                .then(2, () -> ctx.assertTrue(interactor(ctx).activeTab() == FAVOURITES_TAB
                                && interactor(ctx).listedNames().equals(List.of("Iron Ingot")),
                        "the Favourites tab lists the star; tab=" + interactor(ctx).activeTab() + " got " + interactor(ctx).listedNames()))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .then(1, () -> ctx.assertTrue(interactor(ctx).isRequestPopupOpen(), "Enter on the starred item opens the request dialog"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(1, () -> ctx.assertTrue(!interactor(ctx).isRequestPopupOpen(), "Escape closes the dialog"))
                // The star button in the details takes the star off again.
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_RIGHT))
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).detailsStarCenter())))
                .then(1, () -> ctx.assertTrue(!interactor(ctx).favouriteIds().contains(IRON_ID),
                        "the star button unstars the item; got " + interactor(ctx).favouriteIds()))
                // The slash puts the keyboard in the search; Escape puts it back on the grid.
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).networkTabCenter())))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_SLASH))
                .then(1, () -> ctx.type("coal"))
                .then(1, () -> ctx.assertTrue(interactor(ctx).searchText().equals("coal")
                                && interactor(ctx).listedNames().equals(List.of("Coal")),
                        "typing after the slash searches; got " + interactor(ctx).searchText() + " " + interactor(ctx).listedNames()))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_RIGHT))
                .then(1, () -> ctx.assertTrue(interactor(ctx).keyCell() == 0 && interactor(ctx).searchText().equals("coal"),
                        "Escape leaves the search as typed and the arrows drive the grid again; cell=" + interactor(ctx).keyCell()
                                + " search=" + interactor(ctx).searchText()))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                // Escape drops a selection first, so a second one may be needed to leave the screen.
                .then(2, () -> {
                    if (ctx.mc().screen != null) {
                        ctx.key(GLFW.GLFW_KEY_ESCAPE);
                    }
                })
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /**
     * A click selects an item and a double click opens it; a drag across the grid, Shift with the arrows and
     * Control+A select several, and Enter asks for them all in one dialog that sends one request per item. On
     * the Operations tab the vertical grip drags instead of picking a row.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void interactor_selectsSeveralItemsAndRequestsThemTogether(final ClientTestContext ctx) {
        final int[] columnsBefore = new int[1];
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), FRAMES_XP, Programs.CRAFTING_MANAGER);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                    CraftingRig.direct(world, net.cc(), TestMachines.KILN.get());
                    net.seed(Items.COAL, 12);
                    net.seed(Items.IRON_INGOT, 8);
                    net.seed(Items.RAW_IRON, 32);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(2, () -> launch(ctx))
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).networkTabCenter())));
        clearSearch(ctx)
                .thenWaitUntil(() -> interactor(ctx).listedNames().equals(List.of("Coal", "Iron Ingot", "Raw Iron")), SCREEN_WAIT,
                        "the network grid to list the three kinds by name",
                        () -> "search=" + interactor(ctx).searchText() + " listed=" + interactor(ctx).listedNames())
                // One click selects; nothing opens.
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).gridCellCenter(0))))
                .then(2, () -> ctx.assertTrue(interactor(ctx).selectedNames().equals(List.of("Coal"))
                                && !interactor(ctx).isRequestPopupOpen() && interactor(ctx).keyCell() == 0,
                        "a click selects the coal and opens nothing; selected=" + interactor(ctx).selectedNames()
                                + " popup=" + interactor(ctx).isRequestPopupOpen()))
                // A drag across the three cells takes them all (well past the double-click time of the click before).
                .then(8, () -> ctx.dragDesktop(point(ctx, interactor(ctx).gridCellCenter(0)), point(ctx, interactor(ctx).gridCellCenter(2))))
                .then(1, () -> ctx.assertTrue(interactor(ctx).selectedNames().equals(List.of("Coal", "Iron Ingot", "Raw Iron")),
                        "the rubber band selects every cell it crosses; got " + interactor(ctx).selectedNames()))
                // Shift with an arrow reshapes the selection from where it started; Control+A takes everything.
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_LEFT, GLFW.GLFW_MOD_SHIFT))
                .then(1, () -> ctx.assertTrue(interactor(ctx).selectedNames().equals(List.of("Coal", "Iron Ingot")),
                        "Shift+Left keeps the first two; got " + interactor(ctx).selectedNames()))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL))
                .then(1, () -> ctx.assertTrue(interactor(ctx).selectedNames().size() == 3,
                        "Control+A selects all three; got " + interactor(ctx).selectedNames()))
                // A click on the grid's empty part drops the selection (the sixth cell holds nothing).
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).gridCellCenter(5))))
                .then(1, () -> ctx.assertTrue(interactor(ctx).selectedNames().isEmpty(),
                        "a click on empty grid drops the selection; got " + interactor(ctx).selectedNames()))
                // Control and Tab go to the tab after this one, and with Shift back to it.
                .then(1, () -> {
                    final int from = interactor(ctx).activeTab();
                    ctx.key(GLFW.GLFW_KEY_TAB, GLFW.GLFW_MOD_CONTROL);
                    ctx.assertTrue(interactor(ctx).activeTab() == from + 1, "Control+Tab goes to the next tab");
                    ctx.key(GLFW.GLFW_KEY_TAB, GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_SHIFT);
                    ctx.assertTrue(interactor(ctx).activeTab() == from, "Control+Shift+Tab goes back to it");
                })
                .thenWaitUntil(() -> interactor(ctx).listedNames().size() == 3, SCREEN_WAIT, "the grid again")
                // A double click opens the item's request dialog.
                .then(1, () -> {
                    ctx.clickDesktop(point(ctx, interactor(ctx).gridCellCenter(0)));
                    ctx.clickDesktop(point(ctx, interactor(ctx).gridCellCenter(0)));
                })
                .then(1, () -> ctx.assertTrue(interactor(ctx).isRequestPopupOpen()
                                && interactor(ctx).requestPopupTitle().equals("Coal"),
                        "a double click opens the coal's request dialog; title=" + interactor(ctx).requestPopupTitle()))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                // Two selected and Enter: one dialog for both, one request each.
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).gridCellCenter(1))))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_MOD_SHIFT))
                .then(1, () -> ctx.assertTrue(interactor(ctx).selectedNames().equals(List.of("Iron Ingot", "Raw Iron")),
                        "Shift+Right extends from the ingot to the raw iron; got " + interactor(ctx).selectedNames()))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .then(1, () -> ctx.assertTrue(interactor(ctx).isRequestPopupOpen()
                                && interactor(ctx).requestPopupTitle().equals("Request 2 items"),
                        "Enter opens one dialog for the selection; title=" + interactor(ctx).requestPopupTitle()))
                .thenScreenshot(2, "request-two")
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).requestPopupSubmitCenter())))
                .then(1, () -> ctx.assertTrue(!interactor(ctx).isRequestPopupOpen(), "Request closes the dialog"))
                .thenWaitUntilServer(level -> {
                            final var local = TestWorldBuilder.at(level, ctx.origin())
                                    .blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class).localStore().view();
                            return local.getOrDefault(StorageKey.of(Items.IRON_INGOT), 0L) > 0
                                    && local.getOrDefault(StorageKey.of(Items.RAW_IRON), 0L) > 0
                                    && local.getOrDefault(StorageKey.of(Items.COAL), 0L) == 0;
                        }, SCREEN_WAIT, "both items to reach this computer's local storage",
                        level -> "local=" + TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class).localStore().view())
                // The Operations tab: the vertical grip drags; it never picks the row under it.
                .then(1, () -> ctx.screen(DesktopScreen.class).windowFor(NETWORK_LAUNCHER).toggleMaximize())
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).operationsTabCenter())))
                .then(2, () -> {
                    final NetworkInteractorApp app = interactor(ctx);
                    // The grip's place is remembered from the last window on this client, so count from where it is.
                    columnsBefore[0] = app.gridColumns();
                    final int[] grip = app.verticalGripCenter();
                    ctx.dragDesktop(point(ctx, grip), point(ctx, new int[] {grip[0] + 2 * 18, grip[1]}));
                })
                .then(2, () -> ctx.assertTrue(interactor(ctx).selectedOperation() == -1
                                && interactor(ctx).gridColumns() == columnsBefore[0] + 2,
                        "the grip drags on the Operations tab and picks no row; row=" + interactor(ctx).selectedOperation()
                                + " cols=" + interactor(ctx).gridColumns() + " before=" + columnsBefore[0]))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                // Escape drops a selection first, so a second one may be needed to leave the screen.
                .then(2, () -> {
                    if (ctx.mc().screen != null) {
                        ctx.key(GLFW.GLFW_KEY_ESCAPE);
                    }
                })
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /**
     * An ingot the network makes two ways: the craft popup lists both recipes as cards, plans with the one
     * picked, says what the other would do differently, reads the short rows in red with what covers them, and
     * the machine remembers the pick for the next time.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void craftPopup_offersBothRecipesAndPlansWithThePicked(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), FRAMES_XP, Programs.CRAFTING_MANAGER);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                    CraftingRig.direct(world, net.cc(), TestMachines.KILN.get());
                    net.seed(Items.RAW_IRON, 32);
                })
                .thenServer(SETTLE + 2, level -> {
                    final TestWorldBuilder world = TestWorldBuilder.at(level, ctx.origin());
                    final CraftingComputerBlockEntity cc = world.blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class);
                    ctx.assertTrue(cc.loadMachineRecipe(NetworkRecipe.ofProcessing(
                            smelt(Items.RAW_IRON, Items.IRON_INGOT, 200).withName("Blast", ""))) != null,
                            "the smelting recipe goes into the kiln's interface");
                    // The other way needs coal too, and the network has none.
                    final ProcessingPattern coalSmelt = new ProcessingPattern(
                            List.of(new ProcessingPattern.ProcessingInput(StorageKey.of(Items.RAW_IRON), 1L),
                                    new ProcessingPattern.ProcessingInput(StorageKey.of(Items.COAL), 1L)),
                            List.of(new ProcessingPattern.ProcessingOutput(StorageKey.of(Items.IRON_INGOT), 1L, 100)),
                            100);
                    final MultiStagePattern line = new MultiStagePattern(
                            List.of(MultiStagePattern.Stage.proc(coalSmelt))).withName("Iron line", "");
                    ctx.assertTrue(cc.loadMachineRecipe(NetworkRecipe.ofMultiStage(line)) != null,
                            "the pipeline goes into the interface");
                })
                // Waited for rather than read after a fixed delay: a loaded server can run behind the client's ticks.
                .thenWaitUntilServer(level -> TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(MAINFRAME, MainframeBlockEntity.class).recipesFor(StorageKey.of(Items.IRON_INGOT)).size() == 2,
                        BOOT_WAIT, "the Mainframe to list both recipes for the ingot",
                        level -> "recipes=" + TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(MAINFRAME, MainframeBlockEntity.class).recipesFor(StorageKey.of(Items.IRON_INGOT)).size())
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(2, () -> launch(ctx))
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).craftingTabCenter())))
                .thenWaitUntil(() -> interactor(ctx).craftableNames().contains("Blast"), SCREEN_WAIT,
                        "the Crafting tab to list the ingot by its first recipe's name")
                .then(1, () -> ctx.assertTrue(interactor(ctx).gridCaption().equals("CRAFTABLE"),
                        "the Crafting tab's well is captioned CRAFTABLE; got " + interactor(ctx).gridCaption()))
                .then(1, () -> openCraft(ctx, "Blast"))
                .thenWaitUntil(() -> interactor(ctx).craftPopupOptionLabels().size() == 2, SCREEN_WAIT,
                        "the plan to come back with both recipes")
                .then(1, () -> ctx.assertTrue(interactor(ctx).craftPopupOptionLabels().equals(List.of("Blast", "Iron line"))
                                && interactor(ctx).craftPopupChosen() == 0
                                && interactor(ctx).craftPopupFeasible()
                                && interactor(ctx).craftPopupPlanRows().equals(List.of("Raw Iron 1/1")),
                        "the first recipe is planned first; options=" + interactor(ctx).craftPopupOptionLabels()
                                + " chosen=" + interactor(ctx).craftPopupChosen() + " rows=" + interactor(ctx).craftPopupPlanRows()))
                .thenScreenshot(2, "two-recipes")
                // Picking the other card plans with it: the coal it needs is short, and nothing makes it.
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).craftPopupCardCenter(1))))
                .thenWaitUntil(() -> interactor(ctx).craftPopupChosen() == 1 && !interactor(ctx).craftPopupFeasible(),
                        SCREEN_WAIT, "the plan to be redone with the pipeline")
                .then(1, () -> ctx.assertTrue(interactor(ctx).craftPopupPlanLabel().endsWith("with Iron line")
                                && interactor(ctx).craftPopupPlanRows().equals(List.of("Raw Iron 1/1", "Coal 0/1!"))
                                && interactor(ctx).craftPopupCoverLines().equals(List.of("Missing 1 Coal · nothing on the network makes it")),
                        "the pipeline's plan reads the coal in red; label=" + interactor(ctx).craftPopupPlanLabel()
                                + " rows=" + interactor(ctx).craftPopupPlanRows() + " cover=" + interactor(ctx).craftPopupCoverLines()))
                .then(1, () -> ctx.assertTrue(interactor(ctx).craftPopupDifferences().equals(
                                "Iron line against Blast: also takes Coal · 5 s faster for 1 · 1 Coal short, and nothing on the network makes it"),
                        "the strip says what differs; got " + interactor(ctx).craftPopupDifferences()))
                .thenScreenshot(2, "pipeline-picked")
                .thenWaitUntilServer(level -> TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class)
                                .console().settings().recipeChoice(IRON_ID) == 1,
                        SCREEN_WAIT, "the machine to remember the pick",
                        level -> "choice=" + TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class).console().settings().recipeChoice(IRON_ID))
                // Closed and opened again, the popup comes back on the recipe picked.
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(1, () -> ctx.assertTrue(!interactor(ctx).isCraftPopupOpen(), "Escape closes the craft popup"))
                .then(1, () -> openCraft(ctx, "Blast"))
                .thenWaitUntil(() -> interactor(ctx).craftPopupOptionLabels().size() == 2, SCREEN_WAIT, "the plan to come back")
                .then(1, () -> ctx.assertTrue(interactor(ctx).craftPopupChosen() == 1,
                        "the popup opens on the recipe picked last; got " + interactor(ctx).craftPopupChosen()))
                // Left walks back to the furnace recipe, and the craft submits it.
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_LEFT))
                .thenWaitUntil(() -> interactor(ctx).craftPopupChosen() == 0 && interactor(ctx).craftPopupFeasible(),
                        SCREEN_WAIT, "Left to pick the furnace recipe again")
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).craftPopupSubmitCenter())))
                .then(1, () -> ctx.assertTrue(!interactor(ctx).isCraftPopupOpen(), "submitting closes the popup"))
                .thenWaitUntilServer(level -> !TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(MAINFRAME, MainframeBlockEntity.class).activeOperationRecords().isEmpty()
                                || !TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(MAINFRAME, MainframeBlockEntity.class).recentOperations().isEmpty(),
                        SCREEN_WAIT, "the request to create an operation on the Mainframe",
                        level -> "active=" + TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(MAINFRAME, MainframeBlockEntity.class).activeOperationRecords())
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                // Escape drops a selection first, so a second one may be needed to leave the screen.
                .then(2, () -> {
                    if (ctx.mc().screen != null) {
                        ctx.key(GLFW.GLFW_KEY_ESCAPE);
                    }
                })
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /**
     * A live order's detail on the Operations tab has Pause and Cancel side by side: paused, its row says it is held
     * and Pause becomes Resume; cancelled, it is dropped. The list shows the order alone, its kiln step in its detail.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void operations_pauseAndCancelAnOrderFromItsDetail(final ClientTestContext ctx) {
        final UUID[] order = new UUID[1];
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), FRAMES_XP, Programs.CRAFTING_MANAGER);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                    CraftingRig.direct(world, net.cc(), TestMachines.KILN.get());
                    net.seed(Items.COBBLESTONE, BIG_ORDER);
                })
                .thenServer(SETTLE + 2, level -> ctx.assertTrue(TestWorldBuilder.at(level, ctx.origin())
                        .blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class).loadMachineRecipe(
                                NetworkRecipe.ofProcessing(CraftingRig.pattern(Items.COBBLESTONE, Items.STONE, 200)))
                        != null, "the kiln's recipe goes into its interface"))
                .thenWaitUntilServer(level -> !mainframeAt(ctx, level).recipesFor(StorageKey.of(Items.STONE)).isEmpty(),
                        BOOT_WAIT, "the Mainframe to know the kiln's recipe", level -> "none yet")
                .thenServer(SETTLE, level -> {
                    final var craft = mainframeAt(ctx, level).submitNetworkCraft(StorageKey.of(Items.STONE),
                            BIG_ORDER, false, "test");
                    ctx.assertTrue(craft != null, "the order is planned");
                    order[0] = craft.operationId();
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(2, () -> launch(ctx))
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(1, () -> ctx.screen(DesktopScreen.class).windowFor(NETWORK_LAUNCHER).toggleMaximize())
                .then(2, () -> {
                    // The desktop's icons under a window do not light under the pointer: the window stands over them.
                    final DesktopWindow window = ctx.screen(DesktopScreen.class).windowFor(NETWORK_LAUNCHER);
                    ctx.assertTrue(ctx.screen(DesktopScreen.class).windowOverDesktopAt(window.x() + ICON_CORNER,
                            window.y() + window.height() / 2), "the window stands over the desktop's icons");
                })
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).operationsTabCenter())))
                .thenWaitUntil(() -> interactor(ctx).operationRowWord(0).equals("run"), SCREEN_WAIT * 4,
                        "the order to run in the list")
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).operationRowCenter(0))))
                .thenWaitUntil(() -> interactor(ctx).operationButtonsShown(), SCREEN_WAIT,
                        "Pause and Cancel in the order's detail")
                // An agent reading the screen sees the program's buttons, each where it stands on the screen.
                .then(0, () -> DrawnComponents.keep(true))
                .then(SETTLE, () -> {
                    final int[] pause = point(ctx, interactor(ctx).operationPauseCenter());
                    final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
                    final double x = desktop.desktopX() + pause[0] * desktop.desktopScale();
                    final double y = desktop.desktopY() + pause[1] * desktop.desktopScale();
                    final boolean seen = DrawnComponents.lastFrame().stream().anyMatch(drawn -> drawn.component()
                            .pressLabel().map(label -> label.getString().equals("Pause")).orElse(false)
                            && x >= drawn.x() && x < drawn.x()
                            + drawn.width() && y >= drawn.y() && y < drawn.y() + drawn.height());
                    DrawnComponents.keep(false);
                    ctx.assertTrue(seen, "the Pause the agent reads stands where it is drawn");
                })
                // The advancements the build earned would stand over the detail in the pictures.
                .then(1, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(4, "ops-order-detail")
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).operationPauseCenter())))
                .thenWaitUntil(() -> interactor(ctx).operationRowWord(0).equals("hold")
                                && interactor(ctx).operationPauseLabel().equals("Resume"), SCREEN_WAIT * 4,
                        "the order to read as held, Pause as Resume")
                .thenWaitUntilServer(level -> findLive(ctx, level, order[0]).hold() == OperationRecord.HOLD_PAUSED,
                        SCREEN_WAIT, "the order paused on the Mainframe", level -> "not paused")
                .thenScreenshot(4, "ops-order-paused")
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).operationCancelCenter())))
                .thenWaitUntilServer(level -> mainframeAt(ctx, level).recentOperations().stream().anyMatch(
                                record -> record.id().equals(order[0])
                                        && record.status() == OperationRecord.STATUS_DISCARDED), SCREEN_WAIT * 4,
                        "the cancelled order logged as dropped", level -> "recent="
                                + mainframeAt(ctx, level).recentOperations())
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(2, () -> {
                    if (ctx.mc().screen != null) {
                        ctx.key(GLFW.GLFW_KEY_ESCAPE);
                    }
                })
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /**
     * A settled Operation that did not go through whole has Retry in its detail: a DROP refused with NOWAIT, its items
     * held, runs again from there once they are let go, as RETRY OPERATION would run it.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void operations_retryRunsAFailedOneAgainFromItsDetail(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    TestWorldBuilder.installDesktop(net.cc(), FRAMES_XP, Programs.CRAFTING_MANAGER);
                    net.cc().togglePower();
                    net.cc().togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                    net.seed(Items.COBBLESTONE, BIG_ORDER);
                })
                .thenServer(SETTLE * 4, level -> {
                    final MainframeBlockEntity mainframe = mainframeAt(ctx, level);
                    ctx.assertTrue(NetworkFixtures.runIql(mainframe, new ServerCliComputer(mainframe, level),
                            "LOCK 64 cobblestone").ok(), "everything is held");
                    NetworkFixtures.runIql(mainframe, new ServerCliComputer(mainframe, level),
                            "DROP 10 cobblestone NOWAIT");
                })
                .thenWaitUntilServer(level -> mainframeAt(ctx, level).recentOperations().stream().anyMatch(record ->
                                record.type() == OperationRecord.TYPE_DROP
                                        && record.status() == OperationRecord.STATUS_FAILED), SCREEN_WAIT * 4,
                        "the DROP refused", level -> "recent=" + mainframeAt(ctx, level).recentOperations())
                .thenServer(SETTLE, level -> {
                    final MainframeBlockEntity mainframe = mainframeAt(ctx, level);
                    ctx.assertTrue(NetworkFixtures.runIql(mainframe, new ServerCliComputer(mainframe, level),
                            "UNLOCK cobblestone").ok(), "the hold is let go");
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(2, () -> launch(ctx))
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(1, () -> ctx.screen(DesktopScreen.class).windowFor(NETWORK_LAUNCHER).toggleMaximize())
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).operationsTabCenter())))
                .thenWaitUntil(() -> interactor(ctx).operationRowOfType(OperationRecord.TYPE_DROP) >= 0,
                        SCREEN_WAIT * 4, "the refused DROP in the list")
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).operationRowCenter(
                        interactor(ctx).operationRowOfType(OperationRecord.TYPE_DROP)))))
                .thenWaitUntil(() -> interactor(ctx).operationRetryShown(), SCREEN_WAIT, "Retry in its detail")
                .then(1, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(4, "ops-retry-detail")
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).operationRetryCenter())))
                .thenWaitUntilServer(level -> mainframeAt(ctx, level).networkIndex()
                                .grossAvailable(StorageKey.of(Items.COBBLESTONE), null) == BIG_ORDER - 10,
                        SCREEN_WAIT * 4, "the DROP run again drops its 10", level -> "left="
                                + mainframeAt(ctx, level).networkIndex().grossAvailable(
                                StorageKey.of(Items.COBBLESTONE), null))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(2, () -> {
                    if (ctx.mc().screen != null) {
                        ctx.key(GLFW.GLFW_KEY_ESCAPE);
                    }
                })
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /* The Mainframe of the test's network. */
    private static MainframeBlockEntity mainframeAt(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(MAINFRAME, MainframeBlockEntity.class);
    }

    /* The live record of the Operation {@code id}, or one held for nothing while it is not live. */
    private static OperationRecord findLive(final ClientTestContext ctx, final ServerLevel level, final UUID id) {
        return mainframeAt(ctx, level).activeOperationRecords().stream().filter(record -> record.id().equals(id))
                .findFirst().orElse(new OperationRecord(id, OperationRecord.TYPE_CRAFT, StorageKey.of(Items.STONE),
                        0, 0, OperationRecord.STATUS_PENDING, OperationPriority.DEFAULT, List.of(), List.of()));
    }

    /**
     * A computer on no network still hands over what it holds itself: the Local tab lists its own disks' items,
     * and To Inventory in the storage dialog puts them in the player's inventory. The dialog leaves the pointer
     * drawn over it.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void interactor_withdrawsLocalStorageWithNoNetwork(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity cc = world.placeRunningCraftingComputer(CRAFTING_COMPUTER);
                    TestWorldBuilder.installDesktop(cc, FRAMES_XP, Programs.CRAFTING_MANAGER);
                    cc.togglePower();
                    cc.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST);
                    cc.localStore().insert(StorageKey.of(Items.IRON_INGOT), 8L);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .then(1, () -> ctx.mc().player.getInventory().clearContent())
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .then(2, () -> launch(ctx))
                .thenWaitUntil(() -> interactor(ctx) != null, SCREEN_WAIT, "the Network Interactor window")
                .then(2, () -> ctx.clickDesktop(point(ctx, interactor(ctx).localTabCenter())));
        clearSearch(ctx)
                .thenWaitUntil(() -> interactor(ctx).listedNames().equals(List.of("Iron Ingot")), SCREEN_WAIT,
                        "the Local tab to list the computer's own ingots",
                        () -> "tab=" + interactor(ctx).activeTab() + " listed=" + interactor(ctx).listedNames())
                .then(1, () -> {
                    ctx.clickDesktop(point(ctx, interactor(ctx).gridCellCenter(0)));
                    ctx.clickDesktop(point(ctx, interactor(ctx).gridCellCenter(0)));
                })
                .then(1, () -> ctx.assertTrue(interactor(ctx).isRequestPopupOpen(),
                        "a double click opens the storage dialog"))
                .then(1, () -> ctx.pointAtDesktop(point(ctx, interactor(ctx).requestPopupSubmitCenter())))
                .thenScreenshot(2, "storage-dialog-pointer")
                .then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).requestPopupSubmitCenter())))
                .thenWaitUntil(() -> ctx.mc().player.getInventory().countItem(Items.IRON_INGOT) == 8, SCREEN_WAIT,
                        "the eight ingots to reach the inventory with no network",
                        () -> "inventory=" + ctx.mc().player.getInventory().countItem(Items.IRON_INGOT))
                .thenWaitUntilServer(level -> TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class).localStore().view()
                                .getOrDefault(StorageKey.of(Items.IRON_INGOT), 0L) == 0L,
                        SCREEN_WAIT, "the computer's own storage to give them up",
                        level -> "local=" + TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(CRAFTING_COMPUTER, CraftingComputerBlockEntity.class).localStore().view())
                // A chest is drawn by its block entity's renderer rather than a baked model; it sits beside a furnace.
                .thenServer(0, level -> {
                    ctx.serverPlayer().getInventory().setItem(12, new ItemStack(Items.CHEST));
                    ctx.serverPlayer().getInventory().setItem(13, new ItemStack(Items.FURNACE));
                    ctx.give(1, new ItemStack(Items.CHEST));
                })
                .thenWaitUntil(() -> ctx.mc().player.getInventory().countItem(Items.CHEST) == 2, SCREEN_WAIT,
                        "the chests to reach the client's inventory")
                .then(1, () -> ctx.pointAtDesktop(point(ctx, interactor(ctx).gridCellCenter(0))))
                .thenScreenshot(2, "inventory-chest")
                .then(1, () -> ctx.pointAtDesktop(point(ctx, interactor(ctx).inventoryBandSlotCenter(3))))
                .thenScreenshot(2, "inventory-chest-hovered")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                // Escape drops a selection first, so a second one may be needed to leave the screen.
                .then(2, () -> {
                    if (ctx.mc().screen != null) {
                        ctx.key(GLFW.GLFW_KEY_ESCAPE);
                    }
                })
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    // helpers

    private static void launch(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        ctx.click(desktop.startButtonX(), desktop.startButtonY());
        final int item = desktop.launcherLabels().indexOf(NETWORK_LAUNCHER);
        ctx.assertTrue(item >= 0, "the Start menu must list " + NETWORK_LAUNCHER + "; got " + desktop.launcherLabels());
        ctx.click(desktop.startMenuItemX(item), desktop.startMenuItemY(item));
    }

    private static void openCraft(final ClientTestContext ctx, final String title) {
        final NetworkInteractorApp app = interactor(ctx);
        final int index = app.craftableNames().indexOf(title);
        ctx.assertTrue(index >= 0, "the Crafting tab must list " + title + "; got " + app.craftableNames());
        // A click selects the craftable; a second one right after opens it.
        ctx.clickDesktop(point(ctx, app.craftableCellCenter(index)));
        ctx.clickDesktop(point(ctx, app.craftableCellCenter(index)));
    }

    /** Empties the remembered search the way a player would, so the grid lists everything. */
    private static ClientTestContext clearSearch(final ClientTestContext ctx) {
        return ctx.then(1, () -> ctx.clickDesktop(point(ctx, interactor(ctx).searchFieldCenter())))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_BACKSPACE))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE));
    }

    private static MainframeBlockEntity mainframe(final ClientTestContext ctx, final ServerLevel level) {
        return TestWorldBuilder.at(level, ctx.origin()).blockEntity(MAINFRAME, MainframeBlockEntity.class);
    }

    private static NetworkInteractorApp interactor(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, NETWORK_LAUNCHER, NetworkInteractorApp.class);
    }

    /** Converts a Network Interactor content-local point into desktop coordinates. */
    /* The game's screen coordinates of a point of the desktop. */
    private static double[] onScreen(final ClientTestContext ctx, final int[] desktopPoint) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        final double s = desktop.desktopScale();
        return new double[] {desktop.desktopX() + desktopPoint[0] * s + 0.5,
                desktop.desktopY() + desktopPoint[1] * s + 0.5};
    }

    /* The left button pressed at a desktop point and held, the point kept as where the drag starts from. */
    private static void pressAt(final ClientTestContext ctx, final int[] from, final int[] desktopPoint) {
        from[0] = desktopPoint[0];
        from[1] = desktopPoint[1];
        final double[] at = onScreen(ctx, desktopPoint);
        ctx.pointAt(at[0], at[1]);
        ctx.screen(DesktopScreen.class).mouseClicked(at[0], at[1], 0);
    }

    /*
     * The held button moved six steps of (dx, dy) from where it was pressed, a step a tick, then let go. Right after
     * each step, before any frame is drawn, the slots are laid again the way the top of the next frame lays them, and
     * where the first hotbar slot stood then is held against the cell the program drew in the frames that followed:
     * slots laid by a size the program kept from the frame before the step would, for that frame, put the items where
     * their cells had been.
     */
    private static void dragSlowly(final ClientTestContext ctx, final int[] from, final int dx, final int dy,
                                   final String what) {
        final int[] laid = new int[2];
        for (int step = 1; step <= 6; step++) {
            final int s = step;
            ctx.then(1, () -> {
                        drag(ctx, new int[] {from[0] + dx * s, from[1] + dy * s});
                        layBeforeAFrame(ctx, laid);
                    })
                    .then(1, () -> ctx.assertTrue(laid[0] == hotbarCell(ctx)[0] && laid[1] == hotbarCell(ctx)[1],
                            "dragging " + what + ", the slots laid before the next frame stand on the cells that frame"
                                    + " draws; the first hotbar slot was laid at " + laid[0] + "," + laid[1]
                                    + " and its cell is at " + hotbarCell(ctx)[0] + "," + hotbarCell(ctx)[1]))
                    .then(0, () -> ctx.assertTrue(onTheirCells(ctx), "dragging " + what + ", the items sit on their"
                            + " cells; " + bandSnapshot(ctx)));
        }
        ctx.then(1, () -> release(ctx, new int[] {from[0] + dx * 6, from[1] + dy * 6}))
                .then(1, () -> ctx.assertTrue(onTheirCells(ctx), "let go of " + what + ", the items sit on their"
                        + " cells; " + bandSnapshot(ctx)));
    }

    /*
     * Lays the slots again at once, with no frame drawn since the last input, and keeps where the first hotbar slot
     * stood. A screen tick lays them through the same code the top of every frame runs.
     */
    private static void layBeforeAFrame(final ClientTestContext ctx, final int[] laid) {
        ctx.screen(DesktopScreen.class).tick();
        final Slot slot = firstHotbarSlot(ctx);
        laid[0] = slot == null ? Integer.MIN_VALUE : slot.x;
        laid[1] = slot == null ? Integer.MIN_VALUE : slot.y;
    }

    /* Whether the first hotbar slot stands on the band's first hotbar cell as the program draws it. */
    private static boolean onTheirCells(final ClientTestContext ctx) {
        final int[] cell = hotbarCell(ctx);
        final Slot slot = firstHotbarSlot(ctx);
        return slot != null && slot.x == cell[0] && slot.y == cell[1];
    }

    /* The live slot of the player's first hotbar cell, or null when the band is off. */
    private static Slot firstHotbarSlot(final ClientTestContext ctx) {
        for (final Slot slot : ctx.screen(DesktopScreen.class).getMenu().slots) {
            if (slot.isActive() && slot.container == ctx.player().getInventory() && slot.getContainerSlot() == 0) {
                return slot;
            }
        }
        return null;
    }

    /* The desktop point of the Network Interactor window's bottom-right corner, where it is resized from. */
    private static int[] corner(final ClientTestContext ctx) {
        final DesktopWindow window = ctx.screen(DesktopScreen.class).windowFor(NETWORK_LAUNCHER);
        return new int[] {window.x() + window.width() - 1, window.y() + window.height() - 1};
    }

    /* The desktop point of the top-left of the band's first hotbar cell, as the program draws it. */
    private static int[] hotbarCell(final ClientTestContext ctx) {
        final int[] centre = point(ctx, interactor(ctx).inventoryBandSlotCenter(HOTBAR_BAND_CELL));
        return new int[] {centre[0] - CELL_HALF, centre[1] - CELL_HALF};
    }

    /* The held button moved there, as one frame of a hand's drag. */
    private static void drag(final ClientTestContext ctx, final int[] desktopPoint) {
        final double[] at = onScreen(ctx, desktopPoint);
        ctx.pointAt(at[0], at[1]);
        ctx.screen(DesktopScreen.class).mouseDragged(at[0], at[1], 0, 0, 0);
    }

    /* The held button let go there. */
    private static void release(final ClientTestContext ctx, final int[] desktopPoint) {
        final double[] at = onScreen(ctx, desktopPoint);
        ctx.pointAt(at[0], at[1]);
        ctx.screen(DesktopScreen.class).mouseReleased(at[0], at[1], 0);
    }

    /* Where each slot holding an item stands, and the rows the band shows. */
    private static String bandSnapshot(final ClientTestContext ctx) {
        final StringBuilder out = new StringBuilder("rows=" + interactor(ctx).inventoryRowsShown());
        for (final Slot slot : ctx.screen(DesktopScreen.class).getMenu().slots) {
            if (slot.isActive() && slot.hasItem()) {
                out.append(' ').append(slot.getContainerSlot()).append('@').append(slot.x).append(',').append(slot.y);
            }
        }
        return out.toString();
    }

    private static int[] point(final ClientTestContext ctx, final int[] local) {
        final DesktopWindow window = ctx.screen(DesktopScreen.class).windowFor(NETWORK_LAUNCHER);
        if (window == null) {
            throw new ClientTestFailure("the " + NETWORK_LAUNCHER + " window is gone");
        }
        if (local == null) {
            throw new ClientTestFailure("no such control on the " + NETWORK_LAUNCHER + " window");
        }
        return DesktopSteps.contentPoint(window, local);
    }

    private static ProcessingPattern smelt(final Item in, final Item out, final int ticks) {
        return new ProcessingPattern(
                List.of(new ProcessingPattern.ProcessingInput(StorageKey.of(in), 1L)),
                List.of(new ProcessingPattern.ProcessingOutput(StorageKey.of(out), 1L, 100)),
                ticks);
    }

    private static List<ItemStack> grid(final Item first) {
        final List<ItemStack> grid = new ArrayList<>();
        grid.add(new ItemStack(first));
        for (int i = 1; i < 9; i++) {
            grid.add(ItemStack.EMPTY);
        }
        return grid;
    }
}
