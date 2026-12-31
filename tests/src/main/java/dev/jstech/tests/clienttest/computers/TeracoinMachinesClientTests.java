/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaProcessors;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.block.AsicBlock;
import dev.jstech.computers.block.MiningComputerBlock;
import dev.jstech.computers.blockentity.AsicBlockEntity;
import dev.jstech.computers.blockentity.MiningComputerBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.Printer3DBlockEntity;
import dev.jstech.computers.client.AsicScreen;
import dev.jstech.computers.client.MiningComputerScreen;
import dev.jstech.computers.client.Printer3DScreen;
import dev.jstech.computers.gui.layout.AsicLayout;
import dev.jstech.computers.gui.layout.Printer3DLayout;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.menu.MiningComputerMenu;
import dev.jstech.computers.teracoin.FoundBlock;
import dev.jstech.computers.teracoin.TeracoinAddress;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestComputerEnergy;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicReference;
import java.util.random.RandomGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import org.lwjgl.glfw.GLFW;

/**
 * Teracoin's machines in their own windows (computers/docs/design/teracoin.md), each as its mock shows it: the Forge
 * S1 and A2 ASICs mining alone to a wallet's address, a mining rig of each age with its board, memory, supply and
 * disk and cards on its risers, and the two 3D printers printing a wallet's order of diamonds.
 */
public final class TeracoinMachinesClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    /* Long enough for a machine's window to be told how it runs and to draw it. */
    private static final int SHOWN = 40;
    private static final int MINING_WAIT = 400;
    private static final BlockPos MACHINE = new BlockPos(5, 2, 2);
    /* The player stands south of the machine, which faces them. */
    private static final BlockPos PLAYER = new BlockPos(5, 2, 5);
    /* The computer the printer links to, beside it. */
    private static final BlockPos COMPUTER = MACHINE.east();
    /* How the player is turned to look at a rig from beside its front and beside its back, and how far down. */
    private static final float WATCH_FRONT = 146F;
    private static final float WATCH_BACK = -34F;
    private static final float WATCH_DOWN = 22F;
    private static final int COPIES = 12;
    private static final RandomGenerator RANDOM = new SplittableRandom();

    private TeracoinMachinesClientTests() {
    }

    @ClientTest(timeoutTicks = 1200)
    public static void asic_forgeS1_minesAloneToItsAddress(final ClientTestContext ctx) {
        asic(ctx, ComputingModule.ASIC_FORGE_S1, "asic-forge-s1");
    }

    @ClientTest(timeoutTicks = 1200)
    public static void asic_forgeA2_minesAloneToItsAddress(final ClientTestContext ctx) {
        asic(ctx, ComputingModule.ASIC_FORGE_A2, "asic-forge-a2");
    }

    @ClientTest(timeoutTicks = 900)
    public static void rig_transition_showsItsCardsOnItsRisers(final ClientTestContext ctx) {
        rig(ctx, new Rig(ComputingModule.MINING_COMPUTER_TRANSITION, HardwareItems.MOTHERBOARD_MNG_TRANSITION,
                HardwareItems.CPU_INTEGRA_PENTIX_D_805, HardwareItems.RAM_DDR2_1024, HardwareItems.PSU_500B, 2,
                HardwareItems.MINING_RISER_TRANSITION, List.of(HardwareItems.GPU_VERTEX_8800_GT,
                HardwareItems.GPU_RADIANCE_HD_5870)), "rig-transition");
    }

    @ClientTest(timeoutTicks = 900)
    public static void rig_standard_showsItsCardsOnItsRisers(final ClientTestContext ctx) {
        rig(ctx, new Rig(ComputingModule.MINING_COMPUTER_STANDARD, HardwareItems.MOTHERBOARD_MNG_STANDARD,
                HardwareItems.CPU_INTEGRA_PENTIX_G3258, HardwareItems.RAM_DDR3_4096, HardwareItems.PSU_850G, 3,
                HardwareItems.MINING_RISER_STANDARD, List.of(HardwareItems.GPU_VERTEX_GTX_1080,
                HardwareItems.GPU_VERTEX_GTX_1060)), "rig-standard");
    }

    @ClientTest(timeoutTicks = 900)
    public static void rig_advanced_showsItsCardsOnItsRisers(final ClientTestContext ctx) {
        rig(ctx, new Rig(ComputingModule.MINING_COMPUTER_ADVANCED, HardwareItems.MOTHERBOARD_MNG_ADVANCED,
                HardwareItems.CPU_INTEGRA_PENTIX_G4560, HardwareItems.RAM_DDR4_8192, HardwareItems.PSU_1200P, 4,
                HardwareItems.MINING_RISER_ADVANCED, List.of(HardwareItems.GPU_RADIANCE_RX_6900_XT,
                HardwareItems.GPU_VERTEX_RTX_3080)), "rig-advanced");
    }

    @ClientTest(timeoutTicks = 900)
    public static void rig_exa_showsItsCardsOnItsRisers(final ClientTestContext ctx) {
        rig(ctx, new Rig(ComputingModule.MINING_COMPUTER_EXA, HardwareItems.MOTHERBOARD_MNG_EXA,
                ExaProcessors.CPU_INTEGRA_CENTRO_ULTRA_C5_4650K, HardwareItems.RAM_DDR5_32768,
                HardwareItems.PSU_1600P, 4,
                HardwareItems.MINING_RISER_EXA, List.of(HardwareItems.GPU_VERTEX_RTX_5090,
                HardwareItems.GPU_RADIANCE_RX_9070_XT)), "rig-exa");
    }

    @ClientTest(timeoutTicks = 1500)
    public static void printer3d_prosa_printsAWalletsOrder(final ClientTestContext ctx) {
        printer(ctx, ComputingModule.PROSA_I3_MK3, "printer3d-prosa");
    }

    @ClientTest(timeoutTicks = 1500)
    public static void printer3d_rattan_printsAWalletsOrder(final ClientTestContext ctx) {
        printer(ctx, ComputingModule.RATTAN_LAB_X1, "printer3d-rattan");
    }

    /* An ASIC facing the player, paying a new wallet's address alone and fed its watts, its window open. */
    private static void asic(final ClientTestContext ctx, final BlockEntry<AsicBlock> block, final String label) {
        ctx.afterTest(TestComputerEnergy::letGo);
        final AtomicReference<String> other = new AtomicReference<>("");
        // An empty inventory under the window, as its mock draws it; another test may have left something in it.
        ctx.thenServer(0, level -> ctx.serverPlayer().getInventory().clearContent())
                .thenBuild(0, world -> world.setBlock(MACHINE, block.get().defaultBlockState()
                        .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH)))
                .thenServer(SETTLE, level -> {
                    final AsicBlockEntity asic = asicAt(ctx, level);
                    asic.setAddress(TeracoinState.of(level.getServer()).chain().createWallet(RANDOM).address());
                    asic.setAlone();
                    TestComputerEnergy.keepFed(asic.energyPort());
                })
                .thenWaitUntilServer(level -> asicAt(ctx, level).mining(), MINING_WAIT, "the ASIC to mine on its watts",
                        level -> "status=" + asicAt(ctx, level).status())
                .thenTeleport(SETTLE, PLAYER, Direction.NORTH)
                .thenRightClick(SETTLE, MACHINE)
                .thenAwaitScreen(AsicScreen.class, SCREEN_WAIT)
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SHOWN, label)
                // Another wallet's address typed over the first, and SET.
                .thenServer(0, level -> other.set(TeracoinState.of(level.getServer()).chain().createWallet(RANDOM)
                        .address()))
                .then(SETTLE, () -> {
                    ctx.clickGui(AsicLayout.ADDRESS_X + AsicLayout.ADDRESS_W / 2,
                            AsicLayout.ADDRESS_Y + AsicLayout.ADDRESS_H / 2);
                    // The game's own field reads Ctrl from the keyboard itself, so it is emptied a letter at a time.
                    ctx.key(GLFW.GLFW_KEY_END);
                    for (int letter = 0; letter < TeracoinAddress.LENGTH; letter++) {
                        ctx.key(GLFW.GLFW_KEY_BACKSPACE);
                    }
                    ctx.type(other.get());
                })
                .then(SETTLE, () -> ctx.clickGui(AsicLayout.SET_X + AsicLayout.SET_W / 2,
                        AsicLayout.BUTTON_Y + AsicLayout.BUTTON_H / 2))
                .thenWaitUntilServer(level -> asicAt(ctx, level).address().equals(other.get()), SCREEN_WAIT,
                        "SET to pay the address typed", level -> "address=" + asicAt(ctx, level).address())
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /*
     * A rig of one age with its board, memory, supplies and disk, every riser in with a card on it, running: its
     * window with every supply giving and with one of them out, and the rig itself from its front and from its back.
     */
    private static void rig(final ClientTestContext ctx, final Rig parts, final String label) {
        // An empty inventory under the window, as its mock draws it; another test may have left something in it.
        ctx.thenServer(0, level -> ctx.serverPlayer().getInventory().clearContent())
                .thenBuild(0, world -> {
                    world.setBlock(MACHINE, parts.block().get().defaultBlockState()
                            .setValue(MiningComputerBlock.FACING, Direction.SOUTH));
                    final MiningComputerBlockEntity rig = world.blockEntity(MACHINE, MiningComputerBlockEntity.class);
                    rig.getHardware().setStackInSlot(MiningComputerBlockEntity.MOTHERBOARD_SLOT, stack(parts.board()));
                    rig.getHardware().setStackInSlot(MiningComputerBlockEntity.CPU_SLOT, stack(parts.cpu()));
                    rig.getHardware().setStackInSlot(MiningComputerBlockEntity.RAM_SLOTS_START, stack(parts.ram()));
                    rig.getHardware().setStackInSlot(MiningComputerBlockEntity.RAM_SLOTS_START + 1,
                            stack(parts.ram()));
                    rig.getHardware().setStackInSlot(MiningComputerBlockEntity.PSU_SLOT, stack(parts.psu()));
                    rig.getHardware().setStackInSlot(MiningComputerBlockEntity.DISK_SLOT,
                            new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
                    for (int place = 1; place < parts.supplies(); place++) {
                        rig.supplies().setStackInSlot(place - 1, stack(parts.psu()));
                    }
                    for (int i = 0; i < rig.riserCount(); i++) {
                        rig.risers().setStackInSlot(i, stack(parts.riser()));
                        final ItemStack card = stack(parts.cards().get(i % parts.cards().size()));
                        final TextKey refused = rig.seatRefusal(i, card);
                        if (refused != null) {
                            throw new IllegalStateException("the card is refused riser " + i + ": "
                                    + GameText.resolve(refused));
                        }
                        rig.seat(i, card);
                    }
                    rig.togglePower();
                })
                .thenWaitUntilServer(level -> rigAt(ctx, level).isRunning() && rigAt(ctx, level).seatedCards()
                        == rigAt(ctx, level).riserCount(), SCREEN_WAIT, "the rig to run with a card on every riser",
                        level -> {
                            final MiningComputerBlockEntity rig = rigAt(ctx, level);
                            return "risers=" + rig.riserCount() + " riser0=" + rig.hasRiser(0) + " card0="
                                    + rig.cardOn(0) + " valid=" + rig.buildValid() + " power=" + rig.sharing();
                        })
                .thenTeleport(SETTLE, PLAYER, Direction.NORTH)
                .thenWaitUntil(() -> ctx.mc().level.getBlockEntity(ctx.abs(MACHINE)) instanceof
                                MiningComputerBlockEntity rig && rig.visualRunning(), SCREEN_WAIT,
                        "the client to see the rig run")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenServer(0, level -> look(ctx, level, MACHINE.offset(2, 0, 3), WATCH_FRONT))
                .thenScreenshot(SHOWN, label + "-front")
                .thenServer(0, level -> look(ctx, level, MACHINE.offset(-2, 0, -3), WATCH_BACK))
                .thenScreenshot(SHOWN, label + "-back")
                .thenTeleport(SETTLE, PLAYER, Direction.NORTH)
                .thenServer(SETTLE, level -> MiningComputerBlock.open(ctx.serverPlayer(), ctx.abs(MACHINE),
                        (MiningComputerBlockEntity) level.getBlockEntity(ctx.abs(MACHINE))))
                .thenAwaitScreen(MiningComputerScreen.class, SCREEN_WAIT)
                // The screen's slots fill the client's copy of the rig; its cards, on no slot, must stay on it.
                .thenWaitUntil(() -> menu(ctx).cardsFed() == menu(ctx).riserCount(), SCREEN_WAIT,
                        "the screen to show every card with its watts", () -> "it shows " + menu(ctx).cardsFed()
                                + " of " + menu(ctx).riserCount() + ", " + menu(ctx).power())
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SHOWN, label)
                .thenServer(0, level -> rigAt(ctx, level).supplies().setStackInSlot(parts.supplies() - 2,
                        ItemStack.EMPTY))
                .thenWaitUntil(() -> menu(ctx).silentSupply() == parts.supplies() - 1, SCREEN_WAIT,
                        "the screen to tell which supply gives nothing", () -> "it tells of "
                                + menu(ctx).silentSupply())
                .thenScreenshot(SHOWN, label + "-supply-out")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT)
                .thenServer(0, level -> look(ctx, level, MACHINE.offset(2, 0, 3), WATCH_FRONT))
                .thenScreenshot(SHOWN, label + "-front-supply-out");
    }

    private static MiningComputerMenu menu(final ClientTestContext ctx) {
        return ctx.screen(MiningComputerScreen.class).getMenu();
    }

    /* Stands the player at {@code from}, looking down at the machine. */
    private static void look(final ClientTestContext ctx, final ServerLevel level, final BlockPos from,
                             final float turned) {
        final BlockPos at = ctx.abs(from);
        ctx.serverPlayer().teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, turned, WATCH_DOWN);
    }

    /*
     * A 3D printer facing the player beside a running computer whose wallet has the TRC for twelve diamonds, the
     * order sent from that wallet and its window open as it prints.
     */
    private static void printer(final ClientTestContext ctx, final BlockEntry<? extends Block> block,
                                final String label) {
        // An empty inventory under the window, as its mock draws it; another test may have left something in it.
        ctx.thenServer(0, level -> ctx.serverPlayer().getInventory().clearContent())
                .thenBuild(0, world -> {
                    world.placeRunningPersonalComputer(COMPUTER);
                    world.setBlock(MACHINE, block.get().defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
                })
                .thenWaitUntilServer(level -> pcAt(ctx, level).enabledEndpoints().contains(ctx.abs(MACHINE).asLong()),
                        SCREEN_WAIT, "the 3D printer to link to the computer beside it", level -> "")
                .thenServer(SETTLE, level -> {
                    final PersonalComputerBlockEntity pc = pcAt(ctx, level);
                    final TeracoinState state = TeracoinState.of(level.getServer());
                    final TeracoinChain.Keys keys = state.chain().createWallet(RANDOM);
                    final String path = WalletFiles.write(pc.services().files(), WalletFiles.folder(pc), "main",
                            keys, (char) 0);
                    state.chain().creditAlone(new FoundBlock(state.chain().height(), level.getGameTime(), 0L,
                            Trc.of(1_000), 1L, "test", "test", keys.address(), "", false));
                    state.setDirty();
                    printerAt(ctx, level).submit(Items.DIAMOND, COPIES, pc.getBlockPos(), path);
                })
                .thenWaitUntilServer(level -> printerAt(ctx, level).phase() == Printer3DBlockEntity.PRINTING,
                        MINING_WAIT, "the 3D printer to start printing", level -> "phase=" + printerAt(ctx, level)
                                .phase())
                .thenTeleport(SETTLE, PLAYER, Direction.NORTH)
                .thenRightClick(SETTLE, MACHINE)
                .thenAwaitScreen(Printer3DScreen.class, SCREEN_WAIT)
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SHOWN, label)
                .then(SETTLE, () -> ctx.clickGui(Printer3DLayout.PAUSE_X + Printer3DLayout.KEY_W / 2,
                        Printer3DLayout.KEYS_Y + Printer3DLayout.KEY_H / 2))
                .thenWaitUntilServer(level -> printerAt(ctx, level).paused(), SCREEN_WAIT,
                        "Pause to hold the 3D printer", level -> "phase=" + printerAt(ctx, level).phase())
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    private static AsicBlockEntity asicAt(final ClientTestContext ctx, final ServerLevel level) {
        return (AsicBlockEntity) level.getBlockEntity(ctx.abs(MACHINE));
    }

    private static MiningComputerBlockEntity rigAt(final ClientTestContext ctx, final ServerLevel level) {
        return (MiningComputerBlockEntity) level.getBlockEntity(ctx.abs(MACHINE));
    }

    private static Printer3DBlockEntity printerAt(final ClientTestContext ctx, final ServerLevel level) {
        return (Printer3DBlockEntity) level.getBlockEntity(ctx.abs(MACHINE));
    }

    private static PersonalComputerBlockEntity pcAt(final ClientTestContext ctx, final ServerLevel level) {
        return (PersonalComputerBlockEntity) level.getBlockEntity(ctx.abs(COMPUTER));
    }

    private static ItemStack stack(final DeferredItem<? extends Item> item) {
        return new ItemStack(item.get());
    }

    /* The parts of a rig of one age. */
    private record Rig(BlockEntry<MiningComputerBlock> block, DeferredItem<Item> board, DeferredItem<Item> cpu,
                       DeferredItem<Item> ram, DeferredItem<Item> psu, int supplies,
                       DeferredItem<? extends Item> riser, List<DeferredItem<Item>> cards) {
    }
}
