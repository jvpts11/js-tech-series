/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaGraphics;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.CommandPromptScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.NeuralKeys;
import dev.jstech.computers.client.os.NeuralManagerApp;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.neural.Hx1Cards;
import dev.jstech.computers.operation.payload.neural.NeuralStatePayload;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Neural Manager (computers/docs/design/ai.md) on a desktop of each face: on Frames 10 the rich one, a sidebar of
 * pages each drawn in turn; on Frames XP the classic one; and on MC-DOS, which has no desktop, the text screen that
 * takes the glass. A network with no models says so on all of them.
 */
public final class NeuralManagerClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 400;
    /* Its pages on a computer with no neural processor, which has no This PC page; and that page's place. */
    private static final int PAGES = 5;
    private static final int THIS_PC = 5;

    private static final BlockPos MACHINE = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation MC_DOS = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mc_dos");

    private NeuralManagerClientTests() {
    }

    /**
     * MC-DOS has no desktop: typed at its prompt, the Neural Manager takes the glass in the sixteen colours, its title
     * and its box of models drawn, and F10 gives the prompt back.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void neuralManager_onMcDosTakesTheGlassAsItsTextScreen(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.setBlock(MACHINE, ComputingModule.VINTAGE_PERSONAL_COMPUTER.get());
                    final PersonalComputerBlockEntity computer =
                            world.blockEntity(MACHINE, PersonalComputerBlockEntity.class);
                    buildVintage(computer);
                    computer.installOs(MC_DOS);
                    computer.console().install(Programs.NEURAL_MANAGER.toString());
                    computer.togglePower();
                    world.placeMonitor(MONITOR, Direction.EAST, ComputingModule.CGA_MONITOR.get());
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(CommandPromptScreen.class, BOOT_WAIT)
                .then(SETTLE, () -> ctx.type("neuralmgr"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> shows(ctx, "NEURAL MANAGER") && shows(ctx, "MODELS"), SCREEN_WAIT,
                        "the Neural Manager to take the glass with its box of models")
                .thenAssert(0, () -> tui(ctx) != null, "it is the Neural Manager's own keys that hold the glass")
                .thenScreenshot(2, "neural-manager-dos")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_F10))
                .thenWaitUntil(() -> tui(ctx) == null, SCREEN_WAIT, "F10 to give the prompt back");
    }

    /** Frames 10 draws the rich face, and each of its pages draws in turn with no model on the network. */
    @ClientTest(timeoutTicks = 1800)
    public static void neuralManager_onFrames10DrawsEveryPageOfItsRichFace(final ClientTestContext ctx) {
        open(ctx, "frames_10")
                .then(0, () -> ctx.assertTrue(manager(ctx).rich(), "Frames 10 wears the rich face"))
                .then(0, () -> ctx.assertTrue(manager(ctx).modelNames().isEmpty(),
                        "a network with no models lists none; got " + manager(ctx).modelNames()));
        for (int page = 0; page < PAGES; page++) {
            final int shown = page;
            ctx.then(SETTLE, () -> manager(ctx).showPage(shown))
                    .then(SETTLE, () -> ctx.assertTrue(manager(ctx).page() == shown, "page " + shown + " shows"))
                    .thenScreenshot(SETTLE, "neural-manager-page-" + shown);
        }
    }

    /** Frames XP draws the classic face: a tree of the models and the network's state, in the period's look. */
    @ClientTest(timeoutTicks = 1600)
    public static void neuralManager_onFramesXpDrawsItsClassicFace(final ClientTestContext ctx) {
        open(ctx, "frames_xp")
                .then(0, () -> ctx.assertTrue(!manager(ctx).rich(), "Frames XP wears the classic face"))
                .thenScreenshot(SETTLE, "neural-manager-classic");
    }

    /**
     * A computer that runs models gets the This PC page: a Tallas HX1 cast with a model, and a model loaded in its own
     * memory, each listed with what it runs on.
     */
    @ClientTest(timeoutTicks = 2000)
    public static void neuralManager_showsThisPcForAComputerThatRunsModels(final ClientTestContext ctx) {
        final ModelFile inMemory = stoneModel("in-memory");
        // The network's computer is an Exa one here: a Tallas HX1 is an Exa card, which an older board takes none of.
        open(ctx, world -> {
            world.buildCraftingNetwork();
            AiFixtures.exaComputer(world, MACHINE, Hx1Cards.cast(new ItemStack(ExaGraphics.TALLAS_HX1.get()),
                    stoneModel("on-card")), Programs.NEURAL_MANAGER);
        })
                .thenServer(SETTLE, level -> {
                    if (!(level.getBlockEntity(ctx.abs(MACHINE)) instanceof PersonalComputerBlockEntity computer)) {
                        throw new IllegalStateException("no computer at " + MACHINE);
                    }
                    AiFixtures.load(level, computer.networkUuid(), computer.nodeUuid(), inMemory,
                            new Offload(0L, inMemory.bytes()));
                })
                .thenWaitUntil(() -> manager(ctx).state().pc().hx1().equals("on-card")
                                && manager(ctx).state().pc().running().stream()
                                .anyMatch(run -> run.on() == NeuralStatePayload.RunRow.ON_NPU), SCREEN_WAIT,
                        "the Neural Manager to hear of the card's model and the one in memory")
                .then(SETTLE, () -> manager(ctx).showPage(THIS_PC))
                .then(SETTLE, () -> ctx.assertTrue(manager(ctx).page() == THIS_PC, "the This PC page shows"))
                .thenScreenshot(SETTLE, "neural-manager-this-pc");
    }

    /* A crafting network whose computer runs {@code os} with a monitor, the Neural Manager open on its desktop. */
    private static ClientTestContext open(final ClientTestContext ctx, final String os) {
        return open(ctx, world -> {
            final TestWorldBuilder.CraftingNetwork wired = world.buildCraftingNetwork();
            wired.cc().installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, os));
            wired.cc().console().install(Programs.NEURAL_MANAGER.toString());
        });
    }

    /* The world {@code build} makes, a monitor on its computer, and the Neural Manager open on the desktop. */
    private static ClientTestContext open(final ClientTestContext ctx, final Consumer<TestWorldBuilder> build) {
        return ctx.thenBuild(0, world -> {
                    build.accept(world);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(NeuralManagerApp.TITLE),
                        SCREEN_WAIT, "the desktop to list the Neural Manager")
                .then(SETTLE, () -> DesktopScreen.requestOpen(NeuralManagerApp.TITLE))
                .thenWaitUntil(() -> manager(ctx) != null && manager(ctx).hasState(), SCREEN_WAIT,
                        "the Neural Manager to hear from the network");
    }

    /* The Neural Manager's keys while they hold the glass, or null, so a wait polls instead of failing. */
    @Nullable
    private static NeuralKeys tui(final ClientTestContext ctx) {
        final CommandPromptScreen<?> prompt = ctx.openScreen(CommandPromptScreen.class);
        return prompt != null && prompt.editorKeys() instanceof NeuralKeys keys ? keys : null;
    }

    private static boolean shows(final ClientTestContext ctx, final String words) {
        final CommandPromptScreen<?> prompt = ctx.openScreen(CommandPromptScreen.class);
        final TextScreen screen = prompt == null ? null : prompt.editorScreen();
        return screen != null && screen.text().contains(words);
    }

    /* A trained model that knows cobblestone. */
    private static ModelFile stoneModel(final String name) {
        return AiFixtures.trained(name, Architecture.MLP, 1_000_000L,
                DatasetFile.ofItems("minecraft:cobblestone", 1_024L, 0L, ""));
    }

    /* A Vintage computer that boots MC-DOS: a 486, four megabytes, VGA and a disk. */
    private static void buildVintage(final PersonalComputerBlockEntity computer) {
        final ItemStackHandler hardware = computer.getHardware();
        hardware.setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_BABYAT_VINTAGE.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_486SX.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_SIMM_4.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT, new ItemStack(HardwareItems.PSU_300.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.GPU_SLOTS_START,
                new ItemStack(HardwareItems.GPU_VGA_256.get()));
        hardware.setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
    }

    @Nullable
    private static NeuralManagerApp manager(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        if (desktop == null) {
            return null;
        }
        final DesktopWindow window = desktop.windowFor(NeuralManagerApp.TITLE);
        return window != null && window.app() instanceof NeuralManagerApp app ? app : null;
    }
}
