/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.CryptoShopTerminalBlock;
import dev.jstech.computers.blockentity.CryptoShopTerminalBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HttpRefusal;
import dev.jstech.computers.machine.FileCopyJobs;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.machine.HttpAnswer;
import dev.jstech.computers.machine.IHttpRequester;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.ArchiveFilesPayload;
import dev.jstech.computers.operation.payload.ExtractArchivePayload;
import dev.jstech.computers.operation.payload.FileSavedPayload;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.desktop.DesktopListings;
import dev.jstech.computers.operation.payload.files.ArchivePayloads;
import dev.jstech.computers.operation.payload.files.FileTransferPayloads;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.operation.payload.network.BrowsePayloads;
import dev.jstech.computers.operation.payload.network.RemoteSessionWatch;
import dev.jstech.computers.operation.payload.program.DesktopShellPayloads;
import dev.jstech.computers.operation.payload.shop.ShopManagerPayload;
import dev.jstech.computers.operation.payload.shop.ShopManagerPayloads;
import dev.jstech.computers.operation.payload.teracoin.WalletPayloads;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.remote.RemoteAccess;
import dev.jstech.computers.remote.RemoteConnect;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.shop.ShopBook;
import dev.jstech.computers.shop.ShopsState;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a window asks its computer for lands where it was asked and loses nothing on the way: a built program copied,
 * replaced and archived stays the program it is; a folder is never copied into itself; an archive never takes another
 * file's place unasked; a reboot over ssh takes the far computer down and not this one; a login that answers with a
 * redirect is remembered; a remote session ends when it is no longer let in; a rack switched to another server takes
 * nobody's windows along; and a shop's listings follow a terminal renamed.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PayloadActionsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final FilesystemKind TREE = FilesystemKind.HIERARCHICAL;
    private static final ResourceLocation FRAMES_XP = ResourceLocation.fromNamespaceAndPath("jsc", "frames_xp");
    private static final BlockPos PC = new BlockPos(2, 2, 2);
    private static final BlockPos DRIVE = new BlockPos(3, 2, 2);
    private static final BlockPos RACK = new BlockPos(2, 2, 2);
    /* The kiosk stands south of the network's Ethernet cable, its back to it. */
    private static final BlockPos KIOSK = new BlockPos(4, 2, 3);
    /* The rows of a rack's two servers, the KVM Switch between them. */
    private static final int FIRST = 0;
    private static final int SECOND = 2;
    private static final String PROGRAM = "prog.exe";
    /* What a build writes under a program's name: its listing, which opens with this word. */
    private static final String OURS = ".asm ours";
    private static final String THEIRS = ".asm theirs";
    private static final SplittableRandom RANDOM = new SplittableRandom(77);

    private PayloadActionsGameTests() {
    }

    /** A built program copied beside itself and onto a floppy arrives in both places as the program it is. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void copy_ofABuiltProgramArrivesAsTheProgramItIs(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        write(helper, computer.systemDisk(), PROGRAM, FileType.ASM, OURS);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.enabledEndpoints().contains(drive(helper)),
                        "the floppy drive links to the computer"))
                .thenExecute(() -> {
                    FileTransferPayloads.copy(helper.getLevel(), player(helper), computer.hostAddress(), PROGRAM, "");
                    FileTransferPayloads.copy(helper.getLevel(), player(helper), computer.hostAddress(), PROGRAM,
                            floppyPath(helper));
                })
                .thenWaitUntil(() -> helper.assertTrue(settled(helper, computer), "the copies settle"))
                .thenExecute(() -> {
                    holds(helper, computer.systemDisk(), "prog - Copy.exe", OURS);
                    holds(helper, floppy(helper), PROGRAM, OURS);
                })
                .thenSucceed();
    }

    /** A program cut from a floppy and pasted over the disk's own of that name takes its place, and nothing is lost. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void move_ofABuiltProgramOverAnotherTakesItsPlace(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        write(helper, computer.systemDisk(), PROGRAM, FileType.ASM, OURS);
        write(helper, floppy(helper), PROGRAM, FileType.ASM, THEIRS);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.enabledEndpoints().contains(drive(helper)),
                        "the floppy drive links to the computer"))
                .thenExecute(() -> FileTransferPayloads.move(helper.getLevel(), player(helper),
                        computer.hostAddress(), floppyPath(helper) + "/" + PROGRAM, "", true))
                .thenWaitUntil(() -> helper.assertTrue(settled(helper, computer), "the move settles"))
                .thenExecute(() -> {
                    holds(helper, computer.systemDisk(), PROGRAM, THEIRS);
                    helper.assertTrue(!DiskFilesystem.exists(floppy(helper), PROGRAM), "and it left the floppy");
                })
                .thenSucceed();
    }

    /** A replacing move that cannot go through leaves both ends as they were: a folder gives way to no file. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void move_thatCannotReplaceLeavesBothEndsAsTheyWere(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        write(helper, computer.systemDisk(), "notes/kept.txt", FileType.TXT, "kept");
        write(helper, floppy(helper), "notes", FileType.OTHER, "a file");
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(computer.enabledEndpoints().contains(drive(helper)),
                        "the floppy drive links to the computer"))
                .thenExecute(() -> FileTransferPayloads.move(helper.getLevel(), player(helper),
                        computer.hostAddress(), floppyPath(helper) + "/notes", "", true))
                .thenWaitUntil(() -> helper.assertTrue(settled(helper, computer), "the move settles"))
                .thenExecute(() -> {
                    holds(helper, computer.systemDisk(), "notes/kept.txt", "kept");
                    holds(helper, floppy(helper), "notes", "a file");
                })
                .thenSucceed();
    }

    /** A folder pasted into itself, or into one inside it, is refused, and nothing is made. */
    @GameTest(template = ARENA)
    public static void copy_ofAFolderIntoItselfMakesNothing(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        final ItemStack disk = computer.systemDisk();
        write(helper, disk, "a/b/deep.txt", FileType.TXT, "deep");
        FileTransferPayloads.copy(helper.getLevel(), player(helper), computer.hostAddress(), "a", "a");
        FileTransferPayloads.copy(helper.getLevel(), player(helper), computer.hostAddress(), "a", "a/b");
        helper.assertTrue(settled(helper, computer), "no copy is under way");
        helper.assertTrue(DiskFilesystem.listDirs(disk, "a", TREE).equals(List.of("a/b"))
                && DiskFilesystem.listDirs(disk, "a/b", TREE).isEmpty(), "and the folder is as it was; got "
                + DiskFilesystem.listDirs(disk, "a", TREE));
        helper.succeed();
    }

    /** A folder moved over one of its name takes its place whole; one holding what is moved never gives way to it. */
    @GameTest(template = ARENA)
    public static void move_ofAFolderReplacesTheOneOfItsName(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        final ItemStack disk = computer.systemDisk();
        write(helper, disk, "a/new.txt", FileType.TXT, "new");
        write(helper, disk, "b/a/old.txt", FileType.TXT, "old");
        FileTransferPayloads.move(helper.getLevel(), player(helper), computer.hostAddress(), "a", "b", true);
        holds(helper, disk, "b/a/new.txt", "new");
        helper.assertTrue(!DiskFilesystem.exists(disk, "b/a/old.txt"), "the folder replaced went");
        helper.assertTrue(!DiskFilesystem.isFolder(disk, "a"), "and the one moved left where it was");
        write(helper, disk, "c/c/inside.txt", FileType.TXT, "inside");
        FileTransferPayloads.move(helper.getLevel(), player(helper), computer.hostAddress(), "c/c", "", true);
        holds(helper, disk, "c/c/inside.txt", "inside");
        helper.succeed();
    }

    /** A program archived with its original removed comes out again as the program it was. */
    @GameTest(template = ARENA)
    public static void archive_ofABuiltProgramGivesItBack(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        final ItemStack disk = computer.systemDisk();
        write(helper, disk, PROGRAM, FileType.ASM, OURS);
        final FileSavedPayload packed = ArchivePayloads.pack(new ArchiveFilesPayload(computer.hostAddress(),
                "prog.ark", List.of(PROGRAM), true), helper.getLevel());
        helper.assertTrue(packed.ok() && !DiskFilesystem.exists(disk, PROGRAM),
                "the program is packed and its original removed; said " + packed.message().english());
        final FileSavedPayload out = ArchivePayloads.takeOut(new ExtractArchivePayload(computer.hostAddress(),
                "prog.ark", "", ""), helper.getLevel());
        helper.assertTrue(out.ok(), "it comes out; said " + out.message().english());
        holds(helper, disk, PROGRAM, OURS);
        helper.succeed();
    }

    /** An archive made beside one of its name takes a name of its own; only a player who was asked replaces one. */
    @GameTest(template = ARENA)
    public static void archive_takesNoOtherFilesPlaceUnasked(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = withFloppy(helper);
        final ItemStack disk = computer.systemDisk();
        write(helper, disk, "notes.txt", FileType.TXT, "first");
        final ArchiveFilesPayload compress = new ArchiveFilesPayload(computer.hostAddress(), "notes.ark",
                List.of("notes.txt"), false);
        helper.assertTrue(ArchivePayloads.pack(compress, helper.getLevel()).ok(), "the first is made");
        final String first = DiskFilesystem.read(disk, "notes.ark").orElse("");
        write(helper, disk, "notes.txt", FileType.TXT, "second");
        helper.assertTrue(ArchivePayloads.pack(compress, helper.getLevel()).ok(), "so is the second");
        helper.assertTrue(first.equals(DiskFilesystem.read(disk, "notes.ark").orElse(""))
                && DiskFilesystem.exists(disk, "notes (2).ark"), "under a name of its own, the first untouched");
        helper.assertTrue(ArchivePayloads.pack(new ArchiveFilesPayload(computer.hostAddress(), "notes.ark",
                List.of("notes.txt"), false, true), helper.getLevel()).ok(), "asked and told to, it replaces");
        helper.assertTrue(!first.equals(DiskFilesystem.read(disk, "notes.ark").orElse(""))
                && !DiskFilesystem.exists(disk, "notes (3).ark"), "the one of that name");
        helper.succeed();
    }

    /** A reboot typed into an ssh session starts the far computer over, ends the session, and leaves this one be. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void reboot_overSshTakesTheFarComputerDownAndNotThisOne(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final PersonalComputerBlockEntity local = pair.local();
                    final PersonalComputerBlockEntity far = pair.far();
                    local.setNeedsPost(false);
                    far.setNeedsPost(false);
                    final ServerCliComputer here = new ServerCliComputer(local, helper.getLevel());
                    helper.assertTrue(here.sshConnect(far.hostname()).ok(), "ssh connects to the other computer");
                    final SshTerminal.Session session = SshTerminal.targetOf(local, helper.getLevel(), "reboot");
                    helper.assertTrue(session != null && session.terminal() == far, "the line goes to it");
                    final ServerCliComputer there = new ServerCliComputer(session.terminal(), helper.getLevel());
                    final List<WireLine> said = new ArrayList<>();
                    helper.assertTrue(!DesktopShellPayloads.restartFarEnd(here, session, there, helper.getLevel(),
                            said) && said.isEmpty(), "a line that asks for no reboot restarts nothing");
                    there.requestReboot();
                    helper.assertTrue(DesktopShellPayloads.restartFarEnd(here, session, there, helper.getLevel(),
                            said), "the reboot is carried out");
                    helper.assertTrue(far.goingDown() || far.needsPost(), "the far computer goes down");
                    helper.assertTrue(!local.goingDown() && !local.needsPost(), "this one does not");
                    helper.assertTrue(local.console().sshTarget() == null && said.size() == 1,
                            "and the session closes, saying so");
                })
                .thenSucceed();
    }

    /** The cookie a redirect sets goes with the request it leads to and to the browser with the page. */
    @GameTest(template = ARENA)
    public static void visit_keepsTheCookieOfALoginThatRedirects(final GameTestHelper helper) {
        final List<List<String>> asked = new ArrayList<>();
        final IHttpRequester site = (receiver, method, url, body, headers, verify) -> {
            asked.add(headers);
            receiver.take(url.endsWith("/login")
                    ? new HttpAnswer(303, List.of("Set-Cookie: sid=42; HttpOnly", "Location: /home"), "",
                            HttpRefusal.NONE, "")
                    : new HttpAnswer(200, List.of("Content-Type: text/html"), "<p>home</p>", HttpRefusal.NONE, ""));
        };
        final List<BrowsePayload> pages = new ArrayList<>();
        BrowsePayloads.visit(site, helper.getLevel().getServer(), new BrowsePayload.Fetch(IHostAddress.NOWHERE, 1,
                "POST", "http://shop.ores.com/login", "name=steve",
                List.of("Content-Type: application/x-www-form-urlencoded", "Cookie: theme=dark"), true), pages::add);
        helper.assertTrue(pages.size() == 1 && pages.getFirst().url().endsWith("/home"), "the page comes");
        helper.assertTrue(asked.size() == 2 && asked.get(1).equals(List.of("Cookie: theme=dark; sid=42")),
                "the second request carries both cookies and no word of the first one's body; got " + asked);
        helper.assertTrue(pages.getFirst().headers().contains("Set-Cookie: sid=42; HttpOnly"),
                "and the browser is given the new one to keep; got " + pages.getFirst().headers());
        helper.succeed();
    }

    /** A session in a window ends as soon as the far computer's owner stops letting its player in. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void remoteSession_endsWhenItsPlayerIsNoLongerLetIn(final GameTestHelper helper) {
        final Pair pair = pair(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerPlayer steve = GameTestPlayers.connected(helper, "remote_steve");
                    final IHostAddress far = Hosts.addressOf(pair.far());
                    helper.assertTrue(RemoteConnect.setAccess(helper.getLevel(), pair.far(),
                            new RemoteAccess(true, List.of(), true)), "the far computer lets anybody in");
                    final RemoteConnect.Outcome on = RemoteConnect.connect(helper.getLevel(), steve, pair.local(),
                            Hosts.addressOf(pair.local()), pair.far().hostname(), RemoteProtocol.VNC, true);
                    helper.assertTrue(on.refusal() == null, "the session starts; refused with " + on.refusal());
                    helper.assertTrue(RemoteSessionWatch.goesOn(steve), "and goes on while nothing changes");
                    RemoteConnect.setAccess(helper.getLevel(), pair.far(),
                            new RemoteAccess(true, List.of("alex"), true));
                    RemoteSessionWatch.accessChanged(helper.getLevel(), far);
                    helper.assertTrue(!RemoteSessions.allows(steve, far) && !RemoteSessionWatch.goesOn(steve),
                            "off the list of who may, its player is off the computer");
                    GameTestPlayers.leave(steve);
                })
                .thenSucceed();
    }

    /** The KVM Switch turned to another server closes the desktops on the one shown, whose last word is still its. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void kvm_turnedToAnotherServerClosesTheDesktopsOfTheOneShown(final GameTestHelper helper) {
        helper.setBlock(RACK, ComputingModule.SERVER_RACK.get());
        if (!(helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no server rack at " + RACK);
        }
        rack.getServers().setStackInSlot(FIRST, ServerStacks.defaultServer());
        rack.getServers().setStackInSlot(FIRST + 1, new ItemStack(ComputingModule.KVM_SWITCH.get()));
        rack.getServers().setStackInSlot(SECOND, ServerStacks.defaultServer());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertValueEqual(rack.shownRow(), FIRST, "the rack shows its first server");
                    final IHostAddress address = Hosts.addressOf(rack);
                    final ServerPlayer working = GameTestPlayers.connected(helper, "kvm_working");
                    final ServerPlayer picking = GameTestPlayers.connected(helper, "kvm_picking");
                    working.containerMenu = new DesktopMenu(1, working.getInventory(), address, address, FRAMES_XP,
                            "Rack", 8192, 0);
                    ScreenSessions.closeOthers(helper.getLevel(), address, picking);
                    helper.assertTrue(working.containerMenu == working.inventoryMenu, "the desktop on it closes");
                    rack.setActiveChannel(SECOND);
                    helper.assertValueEqual(ScreenSessions.closedRow(working, address), FIRST,
                            "and the windows it says it leaves open are the first server's");
                    GameTestPlayers.leave(working);
                    GameTestPlayers.leave(picking);
                })
                .thenSucceed();
    }

    /** A desktop left open on a rack whose last server was pulled out is answered, not thrown off the game. */
    @GameTest(template = ARENA)
    public static void desktopListing_ofARackWithNoServerIsEmpty(final GameTestHelper helper) {
        helper.setBlock(RACK, ComputingModule.SERVER_RACK.get());
        if (!(helper.getBlockEntity(RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no server rack at " + RACK);
        }
        final ServerPlayer left = GameTestPlayers.connected(helper, "rack_left");
        helper.assertTrue(rack.console() == null, "a rack with no server has no console");
        DesktopListings.tell(left, rack);
        GameTestPlayers.leave(left);
        helper.succeed();
    }

    /** A listing on one terminal stays on it when the terminal is renamed, and a full shop says that it is full. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void shopManager_listingsFollowATerminalRenamed(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final CryptoShopTerminalBlockEntity terminal = kiosk(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(terminal.network() != null, "the kiosk is on the network"))
                .thenExecute(() -> {
                    helper.assertValueEqual(ask(helper, network, ShopManagerPayload.ADD_SELL,
                            List.of("5", CryptoShopTerminalBlockEntity.FIRST_NAME), Items.EMERALD.getDefaultInstance())
                            .note(), ShopManagerPayload.NOTE_DONE, "the emerald is listed on that terminal");
                    final ShopManagerPayload.State renamed = ask(helper, network, ShopManagerPayload.RENAME,
                            List.of(CryptoShopTerminalBlockEntity.FIRST_NAME, "Lobby"), ItemStack.EMPTY);
                    helper.assertValueEqual(renamed.sells().getFirst().terminals(), "lobby",
                            "renamed, the listing is on it still");
                    final ShopBook book = ShopsState.of(helper.getLevel().getServer())
                            .book(terminal.network().asString());
                    helper.assertTrue(book.on(terminal.terminalName(), false).size() == 1
                                    && book.on(CryptoShopTerminalBlockEntity.FIRST_NAME, false).isEmpty(),
                            "and on no other that takes its old name");
                    for (int i = book.sells().size(); i < ShopBook.MOST_OFFERS; i++) {
                        book.offer(false, "filler" + i, 1L, Set.of());
                    }
                    helper.assertValueEqual(ask(helper, network, ShopManagerPayload.ADD_SELL, List.of("5", ""),
                            Items.DIAMOND.getDefaultInstance()).note(), ShopManagerPayload.NOTE_FULL,
                            "a listing past the most says the shop is full");
                })
                .thenSucceed();
    }

    /** Every copy of a wallet comes to the same Ethera address, one that was away when the first was switched too. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void wallet_copiesShareOneEtheraAddress(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(PC);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final TeracoinState state = TeracoinState.of(helper.getLevel().getServer());
                    final FileService files = computer.services().files();
                    final TeracoinChain.Keys keys = state.chain().createWallet(RANDOM);
                    final String folder = WalletFiles.folder(computer);
                    final String main = WalletFiles.write(files, folder, "main", keys, (char) 0);
                    final String copy = WalletFiles.write(files, folder, "copy", keys, (char) 0);
                    final String address = etheraOf(helper, computer, files, main);
                    helper.assertTrue(address.startsWith("eta1q"), "the wallet gets its Ethera address; got "
                            + address);
                    helper.assertValueEqual(WalletFiles.read(files, copy).orElseThrow().etaAddress(), address,
                            "and the copy in sight is given it too");
                    helper.assertTrue(files.delete(main) && files.delete(copy), "both are lost with their disk");
                    final String backup = WalletFiles.write(files, folder, "backup", keys, (char) 0);
                    helper.assertValueEqual(etheraOf(helper, computer, files, backup), address,
                            "a copy made before the switch comes to the same address");
                    final WalletFiles.Wallet read = WalletFiles.read(files, backup).orElseThrow();
                    helper.assertTrue(state.ethera().owns(read.etaAddress(), read.etaKey()),
                            "with the key that spends from it");
                })
                .thenSucceed();
    }

    /* The Ethera address of the wallet at {@code path}, once shown on Ethera. */
    private static String etheraOf(final GameTestHelper helper, final PersonalComputerBlockEntity computer,
                                   final FileService files, final String path) {
        return WalletPayloads.state(helper.getLevel(), computer.hostAddress(), computer, files, path, 0, Coin.ETA)
                .current().address();
    }

    private static ShopManagerPayload.State ask(final GameTestHelper helper,
                                                final TestWorldBuilder.CraftingNetwork network, final int action,
                                                final List<String> args, final ItemStack item) {
        final ShopManagerPayload.State state = ShopManagerPayloads.answer(new ShopManagerPayload.Ask(
                network.cc().hostAddress(), action, args,
                item.isEmpty() ? Optional.empty() : Optional.of(StorageKey.of(item))), helper.getLevel());
        helper.assertTrue(state != null && state.linked(), "the shop answers");
        return state;
    }

    /* A kiosk south of the Ethernet cable, its back to it, both its blocks. */
    private static CryptoShopTerminalBlockEntity kiosk(final GameTestHelper helper) {
        final BlockState lower = ComputingModule.CRYPTO_SHOP_TERMINAL.get().defaultBlockState()
                .setValue(CryptoShopTerminalBlock.FACING, Direction.SOUTH)
                .setValue(CryptoShopTerminalBlock.HALF, DoubleBlockHalf.LOWER);
        helper.setBlock(KIOSK, lower);
        helper.setBlock(KIOSK.above(), lower.setValue(CryptoShopTerminalBlock.HALF, DoubleBlockHalf.UPPER));
        return (CryptoShopTerminalBlockEntity) helper.getBlockEntity(KIOSK);
    }

    /* Two computers on one network, a Mainframe at its head. */
    private static Pair pair(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        TestCables.lay(helper, new BlockPos(4, 2, 3), ComputingModule.ETHERNET_CABLE);
        return new Pair(world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), FRAMES_XP),
                world.placeRunningPersonalComputer(new BlockPos(5, 2, 3), FRAMES_XP));
    }

    /* A running computer with a floppy drive against it and a floppy in the drive. */
    private static PersonalComputerBlockEntity withFloppy(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final PersonalComputerBlockEntity computer = world.placeRunningPersonalComputer(PC);
        world.setBlock(DRIVE, ComputingModule.FLOPPY_DRIVE.get());
        world.blockEntity(DRIVE, MediaReaderBlockEntity.class).mediaSlot()
                .setStackInSlot(0, new ItemStack(ComputingModule.FLOPPY_DISK.get()));
        return computer;
    }

    private static ItemStack floppy(final GameTestHelper helper) {
        return ((MediaReaderBlockEntity) helper.getBlockEntity(DRIVE)).mediaSlot().getStackInSlot(0);
    }

    private static long drive(final GameTestHelper helper) {
        return helper.absolutePos(DRIVE).asLong();
    }

    /* The floppy as the explorer names it. */
    private static String floppyPath(final GameTestHelper helper) {
        return "media:" + drive(helper);
    }

    private static boolean settled(final GameTestHelper helper, final PersonalComputerBlockEntity computer) {
        return FileCopyJobs.runningOn(helper.getLevel(), computer.hostAddress()) == 0;
    }

    private static void write(final GameTestHelper helper, final ItemStack volume, final String path,
                              final FileType type, final String content) {
        final DiskFilesystem.WriteResult wrote = DiskFilesystem.write(volume, path, type, content, Long.MAX_VALUE,
                TREE);
        helper.assertTrue(wrote == DiskFilesystem.WriteResult.OK, path + " is written; " + wrote);
    }

    /* The volume holds that content at that path, stored as a kind that is a file's own. */
    private static void holds(final GameTestHelper helper, final ItemStack volume, final String path,
                              final String content) {
        final StoredFile file = DiskFilesystem.stored(volume, path).orElse(null);
        helper.assertTrue(file != null && content.equals(file.content()) && !file.type().virtualProjection(),
                path + " holds what it should; got " + file);
    }

    private static ServerPlayer player(final GameTestHelper helper) {
        return FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "copier"));
    }

    /* The computer a test acts at, and another of its network. */
    private record Pair(PersonalComputerBlockEntity local, PersonalComputerBlockEntity far) {
    }
}
