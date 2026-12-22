/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.client.QuantumComputerScreen;
import dev.jstech.computers.client.os.CryptoWalletApp;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.client.os.ShellApp;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.quantum.IQuantumWork;
import dev.jstech.computers.quantum.QuantumProblem;
import dev.jstech.computers.quantum.QuantumStatus;
import dev.jstech.computers.teracoin.LedgerEntry;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.AiFixtures;
import dev.jstech.tests.testkit.computers.QuantumSite;
import java.util.List;
import java.util.SplittableRandom;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The quantum computer as a player sees it (computers/docs/design/quantum.md): its console while it solves something
 * and while it cools down, the machine merged into one round its chandelier, front and back, Quizkit at the prompt of
 * an Exa computer on its network, and how the Crypto Wallet shows which keys it could find.
 */
public final class QuantumComputerClientTests {

    private static final int SETTLE = 6;
    private static final int WAIT = 400;
    private static final int BOOT_WAIT = 1_200;
    private static final String PROMPT = "jsc:command_prompt";
    private static final String WALLET = "jsc:crypto_wallet";
    private static final int WALLETS_TAB = 6;
    /* A client's arena has its floor a block higher than a GameTest's: what is looked at stands on it. */
    private static final int GROUND = 1;
    /* The thirds of the view looked at, and how many pixels the chandelier and a lamp are at least. */
    private static final int TOP = 0;
    private static final int MIDDLE = 1;
    private static final int CHANDELIER = 400;
    private static final int LAMP = 40;
    private static final int CHANNEL = 0xFF;
    /* The Exa computer on the network, beside its Ethernet cable, and the monitor on its case's side. */
    private static final BlockPos DESK = new BlockPos(5, 2, 3);
    private static final BlockPos ROUTER_SIDE = new BlockPos(4, 2, 3);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 3);
    private static final BlockPos AT_THE_MONITOR = new BlockPos(8, 2, 3);
    private static final SplittableRandom RANDOM = new SplittableRandom();

    private QuantumComputerClientTests() {
    }

    @ClientTest(timeoutTicks = 1_600)
    public static void console_showsItsStagesAndWhatItIsOn(final ClientTestContext ctx) {
        standing(ctx, GROUND, 1.0, QuantumStatus.ONLINE)
                .thenServer(0, level -> {
                    final QuantumComputerBlockEntity computer = QuantumSite.at(level, ctx.origin().above(GROUND));
                    computer.hand(asking(QuantumProblem.Kind.CRAFT_PLAN, 18));
                    computer.hand(asking(QuantumProblem.Kind.ROUTES, 12));
                    computer.hand(asking(QuantumProblem.Kind.SCHEDULE, 9));
                });
        console(ctx)
                .thenAssert(SETTLE, () -> ctx.openScreen(QuantumComputerScreen.class) != null,
                        "the console opens and stays")
                .thenScreenshot(0, "quantum-console-running")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(WAIT);
    }

    @ClientTest(timeoutTicks = 1_600)
    public static void console_showsHowFarDownItIs(final ClientTestContext ctx) {
        standing(ctx, GROUND, 0.46, QuantumStatus.COOLING)
                .thenServer(0, level -> {
                    final QuantumComputerBlockEntity computer = QuantumSite.at(level, ctx.origin().above(GROUND));
                    computer.hand(asking(QuantumProblem.Kind.CRAFT_PLAN, 18));
                    computer.hand(asking(QuantumProblem.Kind.WALLET_KEY, 1));
                });
        console(ctx)
                .thenScreenshot(SETTLE, "quantum-console-cooling")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenAwaitNoScreen(WAIT);
    }

    @ClientTest(timeoutTicks = 1_600)
    public static void machine_isDrawnWholeRoundItsChandelier(final ClientTestContext ctx) {
        ctx.afterTest(() -> ctx.mc().options.hideGui = false);
        // The machine's middle, two blocks over its foot, which either view looks at.
        final BlockPos middle = QuantumSite.CONSOLE.offset(0, GROUND + 1, -1);
        standing(ctx, GROUND, 1.0, QuantumStatus.ONLINE)
                .thenServer(0, level -> QuantumSite.at(level, ctx.origin().above(GROUND))
                        .hand(asking(QuantumProblem.Kind.CRAFT_PLAN, 21)))
                .thenTeleport(SETTLE, QuantumSite.CONSOLE.offset(1, GROUND, 4), Direction.NORTH)
                .then(SETTLE, () -> {
                    ctx.mc().options.hideGui = true;
                    ctx.lookAt(Vec3.atBottomCenterOf(ctx.abs(middle)).add(0, 0.8, 0));
                })
                .thenScreenshot(SETTLE, "quantum-front")
                .thenAssert(0, () -> painted(ctx, MIDDLE, Paint.GOLD) >= CHANDELIER,
                        "the gold chandelier shows through the glass")
                .thenAssert(0, () -> painted(ctx, MIDDLE, Paint.VIOLET) >= LAMP, "its processor's window is lit violet")
                .thenAssert(0, () -> painted(ctx, TOP, Paint.CYAN) >= LAMP, "the line along its cap is cyan, ready")
                .thenServer(0, level -> {
                    final QuantumComputerBlockEntity computer = QuantumSite.at(level, ctx.origin().above(GROUND));
                    computer.togglePower();
                    computer.takeModule();
                })
                .thenWaitUntilServer(level -> QuantumSite.at(level, ctx.origin().above(GROUND)).shown()
                        == QuantumStatus.OFF, WAIT, "it to be off", level -> "it is not")
                .thenScreenshot(SETTLE, "quantum-empty")
                .thenAssert(0, () -> painted(ctx, MIDDLE, Paint.VIOLET) == 0 && painted(ctx, TOP, Paint.CYAN) == 0,
                        "with no processor and switched off, neither its window nor its line is drawn")
                .thenTeleport(SETTLE, QuantumSite.POWER.offset(-3, GROUND, -4), Direction.SOUTH)
                .then(SETTLE, () -> ctx.lookAt(Vec3.atBottomCenterOf(ctx.abs(middle)).add(0, 0.8, 0)))
                .thenScreenshot(SETTLE, "quantum-back");
    }

    @ClientTest(timeoutTicks = 4_000)
    public static void quizkit_listsTheNetworksQuantumComputers(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            world.buildCraftingNetwork();
            world.setBlock(QuantumSite.CABLE, ComputingModule.HBW_CABLE);
        });
        standing(ctx, 0, 1.0, QuantumStatus.ONLINE);
        final TeracoinChain.Keys[] spent = new TeracoinChain.Keys[1];
        desk(ctx, PROMPT, Programs.QUIZKIT.toString(), level -> spent[0] = spent(level))
                .thenWaitUntil(() -> app(ctx, PROMPT) instanceof ShellApp, WAIT, "the Command Prompt to open")
                .then(2 * SETTLE, () -> ((ShellApp) app(ctx, PROMPT)).typeLines(List.of("quizkit backends",
                        "quizkit jobs", "quizkit shor " + spent[0].address())))
                .thenWaitUntil(() -> app(ctx, PROMPT) instanceof ShellApp shell
                        && shell.scrollbackText().contains("It takes 2,330 logical qubits"), WAIT,
                        "Quizkit to answer all three")
                .thenScreenshot(SETTLE, "quizkit-prompt");
    }

    @ClientTest(timeoutTicks = 4_000)
    public static void cryptoWallet_saysWhichKeysAreExposed(final ClientTestContext ctx) {
        desk(ctx, WALLET, Programs.CRYPTO_WALLET.toString(), level -> {
            final PersonalComputerBlockEntity desk = desk(ctx, level);
            final TeracoinChain chain = TeracoinState.of(level.getServer()).chain();
            final String folder = WalletFiles.folder(desk);
            WalletFiles.write(desk.services().files(), folder, "savings", chain.createWallet(RANDOM), (char) 0);
            WalletFiles.write(desk.services().files(), folder, "everyday", spent(level), (char) 0);
            WalletFiles.write(desk.services().files(), folder, "new", chain.createWallet(RANDOM, true), (char) 0);
        })
                .thenWaitUntil(() -> app(ctx, WALLET) instanceof CryptoWalletApp wallet && wallet.hasState(), WAIT,
                        "the wallet to hear from its computer")
                .then(SETTLE, () -> ((CryptoWalletApp) app(ctx, WALLET)).showTab(WALLETS_TAB))
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(SETTLE, "wallet-keys")
                .then(0, () -> ((CryptoWalletApp) app(ctx, WALLET)).openNew())
                .thenScreenshot(SETTLE, "wallet-new-ml-dsa");
    }

    /*
     * A formed quantum computer with a Starling, {@code up} blocks over the arena's own height, given all it needs,
     * {@code cold} of the way down.
     */
    private static ClientTestContext standing(final ClientTestContext ctx, final int up, final double cold,
                                              final QuantumStatus wanted) {
        final Supplier<BlockPos> at = () -> ctx.origin().above(up);
        return ctx.thenServer(0, level -> QuantumSite.raise(level, at.get(), ExaModules.QPU_STARLING.get()))
                .thenWaitUntilServer(level -> QuantumSite.at(level, at.get()).formed(), WAIT,
                        "the quantum computer to form", level -> "it stands unformed")
                .thenServer(0, level -> QuantumSite.provide(level, at.get(), cold))
                // A second without energy as it is switched on would have it calibrated again.
                .thenServer(20, level -> QuantumSite.provide(level, at.get(), cold))
                .thenWaitUntilServer(level -> QuantumSite.at(level, at.get()).shown() == wanted, WAIT,
                        "it to show " + wanted, level -> "it shows " + QuantumSite.at(level, at.get()).shown());
    }

    /* How many pixels are {@code paint} in the {@code band}th third of the view from the top, in its middle column. */
    private static int painted(final ClientTestContext ctx, final int band, final Paint paint) {
        final int width = ctx.mc().getWindow().getGuiScaledWidth();
        final int height = ctx.mc().getWindow().getGuiScaledHeight();
        int found = 0;
        try (NativeImage view = ctx.capture(width / 3, band * height / 3, width / 3, height / 3)) {
            for (int y = 0; y < view.getHeight(); y++) {
                for (int x = 0; x < view.getWidth(); x++) {
                    final int pixel = view.getPixelRGBA(x, y);
                    if (paint.is(pixel & CHANNEL, pixel >> 8 & CHANNEL, pixel >> 16 & CHANNEL)) {
                        found++;
                    }
                }
            }
        }
        return found;
    }

    private static ClientTestContext console(final ClientTestContext ctx) {
        return ctx.thenGive(0)
                .thenTeleport(SETTLE, QuantumSite.CONSOLE.offset(0, GROUND, 2), Direction.NORTH)
                .thenRightClick(SETTLE, QuantumSite.CONSOLE.above(GROUND))
                .thenAwaitScreen(QuantumComputerScreen.class, WAIT);
    }

    /* An Exa computer running Frames 12 with {@code installed}, what {@code before} does, and {@code program} open. */
    private static ClientTestContext desk(final ClientTestContext ctx, final String program, final String installed,
                                          final Consumer<ServerLevel> before) {
        return ctx.thenBuild(0, world -> {
                    world.setBlock(ROUTER_SIDE, ComputingModule.ETHERNET_CABLE);
                    AiFixtures.exaComputer(world, DESK, ItemStack.EMPTY).console().install(installed);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenServer(SETTLE, before)
                .thenTeleport(SETTLE, AT_THE_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(program))
                .thenWaitUntil(() -> app(ctx, program) != null, WAIT, program + " to open")
                .then(SETTLE, () -> window(ctx, program).setMaximized(true));
    }

    private static PersonalComputerBlockEntity desk(final ClientTestContext ctx, final ServerLevel level) {
        if (level.getBlockEntity(ctx.abs(DESK)) instanceof PersonalComputerBlockEntity desk) {
            return desk;
        }
        throw new IllegalStateException("no computer at " + DESK);
    }

    /* A wallet that was paid 50 TRC and spent some. */
    private static TeracoinChain.Keys spent(final ServerLevel level) {
        final TeracoinChain chain = TeracoinState.of(level.getServer()).chain();
        final TeracoinChain.Keys keys = chain.createWallet(RANDOM);
        chain.creditStaking(keys.address(), Trc.of(50), LedgerEntry.Kind.REWARD, "", 0L, 0L);
        chain.pay(keys.address(), keys.key(), Trc.of(8), "minecraft:emerald", 0L, 0L);
        return keys;
    }

    @Nullable
    private static IDesktopApp app(final ClientTestContext ctx, final String program) {
        final DesktopWindow window = window(ctx, program);
        return window == null ? null : window.app();
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx, final String program) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        return desktop == null ? null : desktop.windowFor(program);
    }

    /* Somebody waiting for a problem's answer, who does nothing with it. */
    private static IQuantumWork asking(final QuantumProblem.Kind kind, final int choices) {
        final QuantumProblem problem = new QuantumProblem(kind, choices);
        return new IQuantumWork() {
            @Override
            public QuantumProblem problem() {
                return problem;
            }

            @Override
            public void solved(final QuantumComputerBlockEntity by) {
                // Nobody waits for it here.
            }
        };
    }

    /* The colours the machine is told by, wherever the light falls on it. */
    private enum Paint {
        GOLD, VIOLET, CYAN;

        /* How far apart two of a colour's three parts are at least for it to be that colour. */
        private static final int APART = 50;
        private static final int A_LITTLE = 25;

        private boolean is(final int red, final int green, final int blue) {
            return switch (this) {
                case GOLD -> red > green && green > blue && red - blue > APART;
                case VIOLET -> blue > red && red > green && blue - green > A_LITTLE;
                case CYAN -> green - red > APART && Math.abs(blue - green) < APART;
            };
        }
    }
}
