/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.internet.Certificate;
import dev.jstech.computers.internet.NetworkCertificates;
import dev.jstech.computers.internet.RootCertificates;
import dev.jstech.computers.machine.IMachineRuntime;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.vm.program.HttpDelivery;
import dev.jstech.computers.vm.program.ProgramEntry;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TerminalAt;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * HTTP between programs (computers/docs/design/internet.md): a server's routes answer a client on another computer in
 * every method, a path with no route is 404 and a method a path does not take 405; HTTPS goes through only to a server
 * whose certificate the network's authority issued for the name asked, or with the check turned off; and a server's
 * routes come back with it from a save.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class HttpGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    private static final ResourceLocation FRAMES_10 = ResourceLocation.fromNamespaceAndPath("jsc", "frames_10");
    private static final ResourceLocation FREEBSD = ResourceLocation.fromNamespaceAndPath("jsc", "freebsd");
    /** The namespaces a program brings in, on one line so its source keeps its line numbers. */
    private static final String PRELUDE = "using System.*; using System.IO.*; using System.Collections.*; "
            + "using System.Network.*; namespace Tests; ";
    private static final String SHOP = """
            class Shop : IScript {
                public void OnInit() {
                    HttpServer server = Http.Serve(8080);
                    server.Get("/items/{id}", Item);
                    server.Post("/items", Made);
                    HttpServer secure = Http.ServeSecure(8443);
                    secure.Get("/", Item);
                }
                static void Item(HttpRequest request) {
                    request.SetHeader("Content-Type", "application/json");
                    request.Respond(200, "{\\"id\\":\\"" + request.Param("id") + "\\",\\"q\\":\\""
                            + request.QueryValue("q") + "\\"}");
                }
                static void Made(HttpRequest request) {
                    request.Respond(201, "made " + request.Body + " for " + request.HeaderValue("Host"));
                }
                public void OnTick() { }
                public void OnDestroy() { }
            }
            """;

    private HttpGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void http_routesAnswerAClientOnAnotherComputerInEveryMethod(final GameTestHelper helper) {
        final Rig rig = rig(helper);
        final int[] client = new int[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    start(helper, rig.server(), SHOP);
                    final String at = "http://" + rig.server().hostname() + ":8080";
                    client[0] = start(helper, rig.mainframe(), """
                            class Client : IScript {
                                public void OnInit() {
                                    HttpResponse a = Http.Get("%1$s/items/7?q=iron");
                                    Console.PrintLine("get " + a.Status + " " + a.Body + " "
                                            + a.HeaderValue("Content-Type"));
                                    HttpResponse b = Http.Post("%1$s/items", "ingots");
                                    Console.PrintLine("post " + b.Status + " " + b.Body);
                                    Console.PrintLine("missing " + Http.Get("%1$s/nothing").Status);
                                    HttpResponse d = Http.Delete("%1$s/items/7");
                                    Console.PrintLine("delete " + d.Status + " " + d.HeaderValue("Allow"));
                                    Console.PrintLine("refused " + Http.Get("http://%2$s:9999/").Error);
                                    Console.PrintLine("done");
                                }
                                public void OnTick() { }
                                public void OnDestroy() { }
                            }
                            """.formatted(at, rig.server().hostname()));
                })
                .thenWaitUntil(() -> helper.assertTrue(said(rig.mainframe(), client[0]).contains("done"),
                        "the client makes its calls in turn; it said " + said(rig.mainframe(), client[0])))
                .thenExecute(() -> {
                    final List<String> lines = said(rig.mainframe(), client[0]);
                    helper.assertTrue(lines.contains("get 200 {\"id\":\"7\",\"q\":\"iron\"} application/json"),
                            "GET reaches its route with its parameter, its query and the header set; got " + lines);
                    helper.assertTrue(lines.contains("post 201 made ingots for " + rig.server().hostname() + ":8080"),
                            "POST carries its body, and the request names the computer it is for; got " + lines);
                    helper.assertTrue(lines.contains("missing 404"), "a path with no route is 404; got " + lines);
                    helper.assertTrue(lines.contains("delete 405 GET"),
                            "a method the path does not take is 405, with what it takes; got " + lines);
                    helper.assertTrue(lines.stream().anyMatch(l -> l.startsWith("refused Failed to connect")),
                            "a port nothing serves is refused; got " + lines);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void https_goesThroughOnlyWithACertificateTheNetworksAuthorityIssued(final GameTestHelper helper) {
        final Rig rig = rig(helper);
        final int[] clients = new int[2];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    start(helper, rig.server(), SHOP);
                    clients[0] = start(helper, rig.mainframe(), secureClient(rig.server().hostname()));
                })
                .thenWaitUntil(() -> helper.assertTrue(said(rig.mainframe(), clients[0]).contains("done"),
                        "the first client finishes; it said " + said(rig.mainframe(), clients[0])))
                .thenExecute(() -> {
                    final List<String> lines = said(rig.mainframe(), clients[0]);
                    helper.assertTrue(lines.contains("checked 0 SSL certificate problem: self-signed certificate"),
                            "with no authority, the server's certificate is its own and is refused; got " + lines);
                    helper.assertTrue(lines.contains("unchecked 200"), "with the check off it goes through; got "
                            + lines);
                    helper.assertTrue(lines.contains("plain 400"), "plain HTTP to the HTTPS port is 400; got " + lines);
                    // The network sets up its authority on the server and issues the server a certificate.
                    final MinecraftServer server = helper.getLevel().getServer();
                    helper.assertTrue(NetworkCertificates.setUp(server, rig.server().networkUuid(), "Ores",
                            rig.server().nodeUuid().value().toString(), rig.server().hostname()).isEmpty(),
                            "the authority is set up");
                    helper.assertTrue(NetworkCertificates.issue(server, rig.server().networkUuid(),
                            rig.server().hostname(), "", Certificate.Validity.DAYS_90).isEmpty(),
                            "and the certificate issued");
                    clients[1] = start(helper, rig.mainframe(), secureClient(rig.server().hostname()));
                })
                .thenWaitUntil(() -> helper.assertTrue(said(rig.mainframe(), clients[1]).contains("done"),
                        "the second client finishes; it said " + said(rig.mainframe(), clients[1])))
                .thenExecute(() -> helper.assertTrue(said(rig.mainframe(), clients[1]).contains("checked 200 "),
                        "a computer of the same network trusts its own authority; got "
                                + said(rig.mainframe(), clients[1])))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void httpServer_routesComeBackFromASave(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(2, 2, 2), UBUNTU);
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    start(helper, pc, SHOP);
                    pc.programs().tick(100000);
                    final CompoundTag saved = new CompoundTag();
                    pc.programs().save(saved);
                    final MachinePrograms read = new MachinePrograms();
                    read.load(saved, pc);
                    helper.assertTrue(read.openPorts().stream().anyMatch(p -> p.port() == 8080)
                                    && read.openPorts().stream().anyMatch(p -> p.port() == 8443),
                            "the ports it served come back; got " + read.openPorts());
                    final HttpDelivery item = read.deliverHttpRequest(8080, 1L, "GET", "/items/3", List.of(), "",
                            "10.0.0.2", false).delivery();
                    helper.assertValueEqual(item.status(), HttpDelivery.HANDED, "a route comes back with its handler");
                    final HttpDelivery none = read.deliverHttpRequest(8080, 2L, "GET", "/nope", List.of(), "",
                            "10.0.0.2", false).delivery();
                    helper.assertValueEqual(none.status(), 404, "and a path with none is still 404");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void curl_isAProgramThatPrintsTheAnswerWithItsHeaders(final GameTestHelper helper) {
        final Rig rig = rig(helper);
        final List<String> printed = new ArrayList<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    start(helper, rig.server(), SHOP);
                    new TerminalAt(rig.server(), helper.getLevel()).type("curl -i http://" + rig.server().hostname()
                            + ":8080/items/5?q=gold");
                })
                .thenWaitUntil(() -> helper.assertTrue(printed(rig.server(), printed).contains(
                        "{\"id\":\"5\",\"q\":\"gold\"}"), "curl prints the body; it printed " + printed))
                .thenExecute(() -> helper.assertTrue(printed.contains("HTTP/1.1 200 OK")
                                && printed.contains("Content-Type: application/json"),
                        "-i prints the status and headers first; got " + printed))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void wget_refusesAServerItCannotVerifyAndTheTrustStoreTakesAnotherAuthority(
            final GameTestHelper helper) {
        final Rig rig = rig(helper);
        final PersonalComputerBlockEntity desk = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(5, 2, 5), UBUNTU);
        final String other = "6f1b2c3d-0000-4000-8000-000000000042";
        final List<String> printed = new ArrayList<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    start(helper, rig.server(), SHOP);
                    new TerminalAt(rig.server(), helper.getLevel()).type("wget https://" + rig.server().hostname()
                            + ":8443/");
                })
                .thenWaitUntil(() -> helper.assertTrue(printed(rig.server(), printed).stream().anyMatch(l -> l.contains(
                        "Self-signed certificate encountered")), "wget will not save from a server it cannot verify;"
                        + " it printed " + printed))
                .thenExecute(() -> {
                    final ServerCliComputer cli = new ServerCliComputer(desk, helper.getLevel());
                    cli.writeFile("/usr/local/share/ca-certificates/far.crt", RootCertificates.text(other,
                            "Far Network Root CA"));
                    final String updated = new TerminalAt(desk, helper.getLevel()).type("update-ca-certificates");
                    helper.assertTrue(updated.contains("1 added, 0 removed; done."),
                            "update-ca-certificates takes the root certificate in; got " + updated);
                    helper.assertTrue(desk.console().trustsAuthority(other),
                            "and the system trusts that network's authority from then on");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void certutil_addsARootCertificateToTheTrustedStoreOnce(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(2, 2, 2), FRAMES_10);
        final String other = "6f1b2c3d-0000-4000-8000-000000000043";
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    new ServerCliComputer(pc, helper.getLevel()).writeFile("C:\\ores.crt",
                            RootCertificates.text(other, "Ores Network Root CA"));
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    final String added = term.type("certutil -addstore Root C:\\ores.crt");
                    helper.assertTrue(added.contains("Certificate \"Ores Network Root CA\" added to store.")
                            && added.contains("-addstore command completed successfully."), "got " + added);
                    helper.assertTrue(term.type("certutil -addstore Root C:\\ores.crt").contains("already in store"),
                            "a second time it is there already");
                    helper.assertTrue(pc.console().trustsAuthority(other), "the store trusts it");
                })
                .thenSucceed();
    }

    /** FreeBSD's certctl trust takes another network's root certificate into the store, and refuses another file. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void certctl_trustsARootCertificateAndRefusesAFileThatIsNone(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(new BlockPos(2, 2, 2), FREEBSD);
        final String other = "6f1b2c3d-0000-4000-8000-000000000044";
        helper.startSequence()
                .thenExecuteAfter(2, () -> {
                    final ServerCliComputer cli = new ServerCliComputer(pc, helper.getLevel());
                    cli.writeFile("/root/ores-network.crt", RootCertificates.text(other, "Ores Network Root CA"));
                    cli.writeFile("/root/notes.txt", "not a certificate");
                    final TerminalAt term = new TerminalAt(pc, helper.getLevel());
                    helper.assertTrue(term.type("certctl rehash").isBlank(), "rehash reads the store again quietly");
                    final String refused = term.type("certctl trust /root/notes.txt");
                    helper.assertTrue(refused.contains("is not a certificate") && !pc.console().trustsAuthority(other),
                            "a file that is no certificate is refused; got " + refused);
                    term.type("certctl trust /root/ores-network.crt");
                    helper.assertTrue(pc.console().trustsAuthority(other), "the store trusts the authority");
                })
                .thenSucceed();
    }

    // helpers

    /*
     * What the terminal's glass shows, which the machine's feed writes what the program in front prints on, kept in
     * {@code printed} for the step after.
     */
    private static List<String> printed(final AbstractComputerBlockEntity computer, final List<String> printed) {
        printed.clear();
        for (final WireLine line : computer.console().glass()) {
            printed.add(line.text());
        }
        return printed;
    }

    /* A client that calls the HTTPS port checked, unchecked, and in plain HTTP. */
    private static String secureClient(final String server) {
        return """
                class Secure : IScript {
                    public void OnInit() {
                        HttpResponse checked = Http.Get("https://%1$s:8443/");
                        Console.PrintLine("checked " + checked.Status + " " + checked.Error);
                        HttpResponse unchecked = Http.Send("GET", "https://%1$s:8443/", "", new List<string>(), false);
                        Console.PrintLine("unchecked " + unchecked.Status);
                        Console.PrintLine("plain " + Http.Get("http://%1$s:8443/").Status);
                        Console.PrintLine("done");
                    }
                    public void OnTick() { }
                    public void OnDestroy() { }
                }
                """.formatted(server);
    }

    /** A Mainframe and an Ubuntu computer on its network. */
    private record Rig(MainframeBlockEntity mainframe, PersonalComputerBlockEntity server) {
    }

    private static Rig rig(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        return new Rig(mainframe, world.placeRunningPersonalComputer(new BlockPos(5, 2, 2), UBUNTU));
    }

    private static int start(final GameTestHelper helper, final AbstractComputerBlockEntity computer,
                             final String source) {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("Script.sgs",
                PRELUDE + source)));
        helper.assertTrue(built.ok(), "the script compiles: " + String.join("\n", built.lines()));
        final MachinePrograms.Started started = computer.programs().start("script.asm", built.assembly(), 1,
                computer);
        helper.assertTrue(started.ok(), "the program starts: " + started.message());
        return started.id();
    }

    private static List<String> said(final AbstractComputerBlockEntity computer, final int program) {
        final ProgramEntry<IMachineRuntime> one = computer.programs().byId(program);
        return one == null ? List.of() : one.process().console();
    }
}
