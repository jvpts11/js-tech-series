/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.WanFixtures.farGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.farMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.farRack;
import static dev.jstech.tests.testkit.computers.WanFixtures.line;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearGateway;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearMainframe;
import static dev.jstech.tests.testkit.computers.WanFixtures.nearRack;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.MessengerSessions;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.messenger.Parcel;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.operation.payload.social.MessengerActions;
import dev.jstech.computers.operation.payload.social.MessengerCaller;
import dev.jstech.computers.operation.payload.social.MessengerPlace;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.rack.ServerConsoles;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestPhones;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * The Messenger with accounts as its players use it (computers/docs/design/programs.md): signing in and making an
 * account, the friends and whoever is kept out, a file on its way, what a service from before the accounts becomes,
 * who keeps the server, and two networks whose people are friends. The rules alone are covered by plain JUnit.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MessengerGameTests {

    private static final String ARENA = "empty";
    private static final String WAN = "wan";
    private static final String DESK = "desk";
    private static final String OTHER_DESK = "other-desk";
    private static final String THIRD_DESK = "third-desk";

    /* The network, whoever joined it for the test, and what they do on it. */
    private record Base(GameTestHelper helper, TestPhones.Base network, List<ServerPlayer> players) {

        MessengerPlace place() {
            final MessengerPlace place = MessengerPlace.on(helper.getLevel(), network.mainframe().networkUuid());
            helper.assertTrue(place != null, "the Messenger Service is up");
            return place;
        }

        MessengerBook book() {
            return place().book();
        }

        ServerPlayer player(final String name) {
            final ServerPlayer player = GameTestPlayers.connected(helper, name);
            players.add(player);
            return player;
        }

        void act(final ServerPlayer player, final String machine, @Nullable final IOsHost computer,
                 final MessengerAct act, final String room, final String... words) {
            MessengerActions.act(caller(place(), player, machine, computer), act, room, Arrays.asList(words));
        }

        MessengerStatePayload seen(final ServerPlayer player, final String machine) {
            return MessengerActions.seenAt(place(), seat(player, machine), player.getGameProfile().getName());
        }

        /* Everybody the test logged in leaves, whatever came of it. */
        void leave() {
            players.forEach(GameTestPlayers::leave);
            players.clear();
        }
    }

    private MessengerGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void door_makesAnAccountAndAsksItsPasswordAnywhereElse(final GameTestHelper helper) {
        final Base base = base(helper);
        helper.startSequence()
                .thenWaitUntil(() -> up(base))
                .thenExecute(() -> running(base, () -> {
                    final ServerPlayer kai = base.player("KaiDoor");
                    base.act(kai, DESK, null, MessengerAct.LOOK, "");
                    helper.assertTrue(base.seen(kai, DESK).me().isEmpty(), "a stranger is at the door");
                    final String lock = MessengerAddress.lock("kai", "torches");
                    base.act(kai, DESK, null, MessengerAct.MAKE, "", "kai", "Kai", "item:minecraft:cake", lock, "busy");
                    final MessengerStatePayload.Me me = base.seen(kai, DESK).me().orElse(null);
                    helper.assertTrue(me != null && me.address().equals("kai") && me.mood() == Mood.BUSY
                            && me.locked(), "made, and in at once: " + me);
                    helper.assertTrue(base.seen(kai, DESK).room(MessengerLog.LOBBY) != null,
                            "in the room everybody is in");
                    // Another computer does not know them.
                    base.act(kai, OTHER_DESK, null, MessengerAct.LOOK, "");
                    helper.assertTrue(base.seen(kai, OTHER_DESK).me().isEmpty(), "another computer asks who they are");
                    base.act(kai, OTHER_DESK, null, MessengerAct.SIGN_IN, "", "kai",
                            MessengerAddress.lock("kai", "wrong"), "yes", "no", "free");
                    helper.assertTrue(base.seen(kai, OTHER_DESK).me().isEmpty(), "a wrong password lets nobody in");
                    final String domain = base.place().domain();
                    base.act(kai, OTHER_DESK, null, MessengerAct.SIGN_IN, "", "kai@" + domain, lock, "yes", "no",
                            "free");
                    helper.assertTrue(base.seen(kai, OTHER_DESK).me().isPresent(),
                            "the right one does, by the whole address");
                    base.act(kai, OTHER_DESK, null, MessengerAct.CLOSE, "");
                    base.act(kai, OTHER_DESK, null, MessengerAct.LOOK, "");
                    helper.assertValueEqual(base.seen(kai, OTHER_DESK).door().address(), "kai@" + domain,
                            "who is remembered there");
                    // The first one signs in by itself: closed and opened again, they are in.
                    base.act(kai, DESK, null, MessengerAct.CLOSE, "");
                    base.act(kai, DESK, null, MessengerAct.LOOK, "");
                    helper.assertTrue(base.seen(kai, DESK).me().isPresent(), "signed in by itself");
                    base.act(kai, DESK, null, MessengerAct.SIGN_OUT, "");
                    helper.assertTrue(base.seen(kai, DESK).me().isEmpty(), "and out when they ask");
                }))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void openService_asksForNothing(final GameTestHelper helper) {
        final Base base = base(helper);
        helper.startSequence()
                .thenWaitUntil(() -> up(base))
                .thenExecute(() -> running(base, () -> {
                    base.book().rules(base.book().rules().withOpen(true));
                    final ServerPlayer kai = base.player("KaiOpen");
                    final ServerPlayer mira = base.player("MiraOpen");
                    base.act(kai, DESK, null, MessengerAct.LOOK, "");
                    base.act(mira, OTHER_DESK, null, MessengerAct.LOOK, "");
                    final MessengerStatePayload seen = base.seen(kai, DESK);
                    helper.assertValueEqual(seen.me().orElseThrow().name(), "KaiOpen", "in by their own name");
                    helper.assertTrue(seen.person("miraopen") != null && seen.person("miraopen").here(),
                            "everybody there is somebody to talk to");
                }))
                .thenSucceed();
    }

    /* Looking for somebody who asks to be a friend finds them alone, not the friends both have as well. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void find_answersWithWhoeverGoesByTheWords(final GameTestHelper helper) {
        final Base base = base(helper);
        helper.startSequence()
                .thenWaitUntil(() -> up(base))
                .thenExecute(() -> running(base, () -> {
                    final ServerPlayer kai = base.player("KaiFinds");
                    final ServerPlayer mira = base.player("MiraFinds");
                    final ServerPlayer rosa = base.player("RosaFinds");
                    base.act(kai, DESK, null, MessengerAct.MAKE, "", "kai", "Kai", "", "", "free");
                    base.act(mira, OTHER_DESK, null, MessengerAct.MAKE, "", "mira", "Mira", "", "", "free");
                    base.act(rosa, THIRD_DESK, null, MessengerAct.MAKE, "", "rosa", "Rosa", "", "", "free");
                    base.act(mira, OTHER_DESK, null, MessengerAct.ASK, "", "kai", "");
                    base.act(kai, DESK, null, MessengerAct.ACCEPT, "", "mira");
                    base.act(mira, OTHER_DESK, null, MessengerAct.ASK, "", "rosa", "");
                    base.act(rosa, THIRD_DESK, null, MessengerAct.ACCEPT, "", "mira");
                    base.act(rosa, THIRD_DESK, null, MessengerAct.ASK, "", "kai", "");
                    helper.assertValueEqual(MessengerActions.foundBy(base.place(), "kai", "rosa").people().stream()
                            .map(MessengerStatePayload.Person::name).toList(), List.of("Rosa"), "found by rosa");
                }))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void friends_askTalkAndKeepOut(final GameTestHelper helper) {
        final Base base = base(helper);
        helper.startSequence()
                .thenWaitUntil(() -> up(base))
                .thenExecute(() -> running(base, () -> {
                    final ServerPlayer kai = base.player("KaiFriend");
                    final ServerPlayer eve = base.player("EveFriend");
                    base.act(kai, DESK, null, MessengerAct.MAKE, "", "kai", "Kai", "", "", "free");
                    base.act(eve, OTHER_DESK, null, MessengerAct.MAKE, "", "eve", "Eve", "", "", "free");
                    base.act(eve, OTHER_DESK, null, MessengerAct.ASK, "", "kai", "I sell discs");
                    final MessengerStatePayload.Person asks = base.seen(kai, DESK).person("eve");
                    helper.assertTrue(asks != null && asks.tie() == Tie.ASKS && asks.words().equals("I sell discs"),
                            "the ask comes with its words: " + asks);
                    base.act(kai, DESK, null, MessengerAct.ACCEPT, "", "eve");
                    helper.assertTrue(base.seen(eve, OTHER_DESK).person("kai").tie() == Tie.FRIENDS,
                            "friends both ways");
                    final String room = MessengerLog.privateRoom("kai", "eve");
                    base.act(eve, OTHER_DESK, null, MessengerAct.SAY, room, "hello", "0");
                    helper.assertValueEqual(unread(base.seen(kai, DESK), room), 1, "waiting to be read");
                    base.act(kai, DESK, null, MessengerAct.LOOK, "", room);
                    helper.assertValueEqual(base.seen(kai, DESK).open(room).lines().size(), 1, "open before them");
                    helper.assertValueEqual(unread(base.seen(kai, DESK), room), 0, "read");
                    base.act(eve, OTHER_DESK, null, MessengerAct.WRITING, room);
                    helper.assertTrue(base.seen(kai, DESK).open(room).writing().contains("eve"), "seen writing");
                    base.act(kai, DESK, null, MessengerAct.BLOCK, "", "eve");
                    base.act(eve, OTHER_DESK, null, MessengerAct.SAY, room, "are you there", "0");
                    helper.assertValueEqual(base.seen(kai, DESK).open(room).lines().size(), 1, "kept out, not heard");
                    base.act(eve, OTHER_DESK, null, MessengerAct.LOOK, "", room);
                    final MessengerStatePayload theirs = base.seen(eve, OTHER_DESK);
                    helper.assertValueEqual(theirs.open(room).lines().size(), 2, "they see what they wrote");
                    helper.assertTrue(theirs.person("kai").tie() == Tie.FRIENDS && !theirs.person("kai").here(),
                            "and that the other is not here, nothing more");
                }))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void file_waitsOnTheServersDiskUntilItIsTaken(final GameTestHelper helper) {
        final Base base = base(helper);
        final PersonalComputerBlockEntity desk = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(TestPhones.COMPUTER);
        final String room = MessengerLog.privateRoom("kai", "mira");
        final ServerPlayer[] who = new ServerPlayer[2];
        helper.startSequence()
                .thenWaitUntil(() -> up(base))
                .thenWaitUntil(() -> helper.assertTrue(desk.isRunning() && base.network().mainframe().networkUuid()
                        .equals(desk.networkUuid()), "the computer is on the network"))
                .thenExecute(() -> {
                    who[0] = base.player("KaiFile");
                    who[1] = base.player("MiraFile");
                    base.act(who[0], DESK, desk, MessengerAct.MAKE, "", "kai", "Kai", "", "", "free");
                    base.act(who[1], OTHER_DESK, server(base), MessengerAct.MAKE, "", "mira", "Mira", "", "", "free");
                    final FileService files = desk.services().files();
                    helper.assertTrue(files.write("C:/rails.txt", "64 of them, and the powered ones"),
                            "a file to send");
                    base.act(who[0], DESK, desk, MessengerAct.SEND, room, "C:/rails.txt", "no");
                    final MessengerLine line = base.book().log().last(room, "mira");
                    helper.assertTrue(line != null && line.parcel() != null
                            && line.parcel().state() == Parcel.State.COMING, "on its way: " + line);
                    helper.assertTrue(server(base).services().files().exists(line.parcel().kept()),
                            "its room taken on the server's disk");
                    base.act(who[1], OTHER_DESK, server(base), MessengerAct.TAKE, room, String.valueOf(line.id()));
                    helper.assertTrue(base.book().log().last(room, "mira").parcel().state() == Parcel.State.COMING,
                            "not to be taken before it has come");
                })
                .thenIdle(30)
                .thenExecute(() -> {
                    try {
                        final MessengerLine line = base.book().log().last(room, "mira");
                        final String kept = line.parcel().kept();
                        base.act(who[1], OTHER_DESK, server(base), MessengerAct.TAKE, room, String.valueOf(line.id()));
                        helper.assertTrue(base.book().log().last(room, "mira").parcel().state() == Parcel.State.TAKEN,
                                "taken");
                        helper.assertFalse(server(base).services().files().exists(kept),
                                "off the service's own folder");
                        final OsDef system = server(base).installedOs();
                        final String downloads = "C:/"
                                + SystemLayout.downloadsDirFor(system, OsRegistry.kernelOf(system));
                        helper.assertTrue(server(base).services().files().exists(downloads + "/rails.txt"),
                                "in the Downloads of the computer it was taken on: " + downloads + " has "
                                        + server(base).services().files().list(downloads));
                    } finally {
                        base.leave();
                    }
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void oldService_becomesOneWithTheAccountsOfWhoeverSpoke(final GameTestHelper helper) {
        final Base base = base(helper);
        helper.startSequence()
                .thenWaitUntil(() -> up(base))
                .thenExecute(() -> running(base, () -> {
                    final ServerRackBlockEntity rack = base.network().rack();
                    rack.flushServices(0);
                    final ItemStack server = rack.getServers().extractItem(0, 1, false);
                    final CompoundTag saved = ServerConsoles.of(server);
                    saved.remove("Messenger");
                    final ListTag log = new ListTag();
                    log.add(old(MessengerLog.LOBBY, "Ada", "the smelter stalled", false));
                    log.add(old(MessengerLog.privateRoom("Ada", "Grace"), "Grace", "on it", false));
                    log.add(old(MessengerLog.privateRoom("Ada", "Grace"), "Ada", "", true));
                    saved.put("MessengerLog", log);
                    ServerConsoles.write(server, saved);
                    rack.getServers().setStackInSlot(0, server);
                    final MessengerBook book = rack.messengerAt(0);
                    helper.assertValueEqual(book.log().size(), 3, "every line stays");
                    helper.assertTrue(book.find("ada") != null && book.find("ada").name().equals("Ada")
                            && book.find("ada").tieWith("grace") == Tie.FRIENDS, "whoever spoke has an account");
                    helper.assertTrue(book.room(MessengerLog.LOBBY).reach() == MessengerRoom.Reach.OPEN,
                            "what everybody was in is an open room");
                    // Saved in the new way from now on, and read back the same.
                    rack.flushServices(0);
                    final ItemStack again = rack.getServers().extractItem(0, 1, false);
                    rack.getServers().setStackInSlot(0, again);
                    helper.assertTrue(rack.messengerAt(0).find("grace") != null && rack.messengerAt(0).log().size() == 3
                            && rack.messengerAt(0).carriedOver(), "and comes back the same");
                }))
                .thenWaitUntil(() -> up(base))
                .thenExecute(() -> running(base, () -> {
                    final ServerPlayer linus = base.player("Linus");
                    base.act(linus, DESK, null, MessengerAct.LOOK, "");
                    helper.assertTrue(base.seen(linus, DESK).me().isPresent(), "nobody there is sent to the door");
                }))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void keeper_changesPasswordsOnlyAtTheServerItself(final GameTestHelper helper) {
        final Base base = base(helper);
        helper.startSequence()
                .thenWaitUntil(() -> up(base))
                .thenExecute(() -> running(base, () -> {
                    final ServerPlayer kai = base.player("KaiKeeper");
                    final String lock = MessengerAddress.lock("kai", "torches");
                    base.act(kai, DESK, null, MessengerAct.MAKE, "", "kai", "Kai", "", lock, "free");
                    final String other = MessengerAddress.lock("kai", "lanterns");
                    base.act(kai, DESK, null, MessengerAct.DESK_LOCK, "", "kai", other);
                    helper.assertValueEqual(base.book().find("kai").lock(), lock, "from a computer of the network, no");
                    final String server = base.place().host().id();
                    base.act(kai, server, server(base), MessengerAct.DESK_LOCK, "", "kai", other);
                    helper.assertValueEqual(base.book().find("kai").lock(), other, "at the server, yes");
                    base.act(kai, server, server(base), MessengerAct.DESK_RULE, "", "federated", "no");
                    helper.assertFalse(base.book().rules().federated(), "and how it is run");
                    base.act(kai, server, server(base), MessengerAct.DESK_DELETE_ACCOUNT, "", "kai");
                    helper.assertTrue(base.book().find("kai") == null, "and who has an account");
                }))
                .thenSucceed();
    }

    @GameTest(template = WAN, timeoutTicks = 800)
    public static void farFriends_talkEachOnTheirOwnService(final GameTestHelper helper) {
        final MainframeBlockEntity near = nearMainframe(helper);
        nearGateway(helper);
        final ServerRackBlockEntity nearRack = nearRack(helper);
        final MainframeBlockEntity far = farMainframe(helper);
        farGateway(helper);
        final ServerRackBlockEntity farRack = farRack(helper);
        line(helper);
        serve(nearRack);
        serve(farRack);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    final MessengerPlace here = MessengerPlace.on(helper.getLevel(), near.networkUuid());
                    final NetworkUuid there = far.networkUuid();
                    helper.assertTrue(here != null && there != null && here.far(there.asString()) != null,
                            "two services on two networks that trust each other");
                })
                .thenExecute(() -> {
                    final MessengerPlace here = MessengerPlace.on(helper.getLevel(), near.networkUuid());
                    final MessengerPlace there = here.far(far.networkUuid().asString());
                    final ServerPlayer kai = GameTestPlayers.connected(helper, "KaiFar");
                    final ServerPlayer rosa = GameTestPlayers.connected(helper, "RosaFar");
                    try {
                        act(here, kai, MessengerAct.MAKE, "", "kai", "Kai", "", "", "free");
                        act(there, rosa, MessengerAct.MAKE, "", "rosa", "Rosa", "", "", "free");
                        act(here, kai, MessengerAct.ASK, "", "rosa@" + there.domain(), "for the discs");
                        final String kaiThere = "kai@" + here.home();
                        final String rosaHere = "rosa@" + there.home();
                        final MessengerStatePayload.Person asks = seen(there, rosa).person(kaiThere);
                        helper.assertTrue(asks != null && asks.tie() == Tie.ASKS
                                        && asks.shown().equals("kai@" + here.domain()) && !asks.network().isEmpty(),
                                "asked from the other network, by its domain: " + asks);
                        act(there, rosa, MessengerAct.ACCEPT, "", kaiThere);
                        helper.assertTrue(seen(here, kai).person(rosaHere).here(), "friends, and seen here");
                        final String roomHere = MessengerLog.privateRoom("kai", rosaHere);
                        act(here, kai, MessengerAct.SAY, roomHere, "3 discs left?", "0");
                        final MessengerLine heard = there.book().log().last(MessengerLog.privateRoom("rosa", kaiThere),
                                "rosa");
                        helper.assertTrue(heard != null && heard.text().equals("3 discs left?")
                                && heard.from().equals(kaiThere), "said on both services: " + heard);
                        // A room wide open is entered from the other network, and kept where it was made.
                        act(there, rosa, MessengerAct.MAKE_ROOM, "", "Trading post", "", "wide");
                        final String key = "#1@" + there.home();
                        act(here, kai, MessengerAct.ENTER, key);
                        act(here, kai, MessengerAct.SAY, key, "hello from over there", "0");
                        helper.assertValueEqual(there.book().log().last("#1", "rosa").text(), "hello from over there",
                                "said in the room of the other network");
                        helper.assertTrue(seen(here, kai).room(key) != null, "and listed among one's own");
                        // With the rule off, neither reaches the other.
                        there.book().rules(there.book().rules().withFederated(false));
                        act(here, kai, MessengerAct.SAY, roomHere, "gone?", "0");
                        helper.assertTrue(there.book().log().last(MessengerLog.privateRoom("rosa", kaiThere), "rosa")
                                .text().equals("3 discs left?"), "nothing comes through");
                        final MessengerStatePayload.Person gone = seen(here, kai).person(rosaHere);
                        helper.assertTrue(gone != null && gone.name().equals("Rosa") && !gone.here(),
                                "known by the name last seen, and not here: " + gone);
                    } finally {
                        GameTestPlayers.leave(kai);
                        GameTestPlayers.leave(rosa);
                    }
                })
                .thenSucceed();
    }

    private static Base base(final GameTestHelper helper) {
        final TestPhones.Base network = TestPhones.network(helper);
        serve(network.rack());
        return new Base(helper, network, new ArrayList<>());
    }

    private static void serve(final ServerRackBlockEntity rack) {
        rack.unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath("jsc", "debian"));
        rack.consoleOf(0).install(Programs.MESSENGER_SERVICE.toString());
    }

    private static void up(final Base base) {
        final NetworkUuid network = base.network().mainframe().networkUuid();
        base.helper().assertTrue(network != null && MessengerPlace.on(base.helper().getLevel(), network) != null,
                "the network and its Messenger Service are up");
    }

    /* Whatever comes of {@code steps}, whoever joined for them leaves. */
    private static void running(final Base base, final Runnable steps) {
        try {
            steps.run();
        } finally {
            base.leave();
        }
    }

    private static IOsHost server(final Base base) {
        return base.network().rack().unitHost(0);
    }

    private static MessengerSessions.Seat seat(final ServerPlayer player, final String machine) {
        return new MessengerSessions.Seat(player.getUUID(), machine);
    }

    private static MessengerCaller caller(final MessengerPlace place, final ServerPlayer player, final String machine,
                                          @Nullable final IOsHost computer) {
        return new MessengerCaller(player, player.serverLevel(), place, seat(player, machine), machine, computer, null,
                machine.equals(place.host().id()));
    }

    private static void act(final MessengerPlace place, final ServerPlayer player, final MessengerAct act,
                            final String room, final String... words) {
        MessengerActions.act(caller(place, player, DESK, null), act, room, Arrays.asList(words));
    }

    private static MessengerStatePayload seen(final MessengerPlace place, final ServerPlayer player) {
        return MessengerActions.seenAt(place, seat(player, DESK), player.getGameProfile().getName());
    }

    private static int unread(final MessengerStatePayload seen, final String room) {
        return seen.talks().stream().filter(talk -> talk.room().equals(room)).findFirst().orElseThrow().unread();
    }

    /* A line as it was saved before there were accounts. */
    private static CompoundTag old(final String room, final String from, final String text, final boolean nudge) {
        final CompoundTag out = new CompoundTag();
        out.putString("Room", room);
        out.putString("From", from);
        out.putString("Text", text);
        out.putLong("At", 100L);
        if (nudge) {
            out.putBoolean("Nudge", true);
        }
        return out;
    }
}
