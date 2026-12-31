/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.cluster.ClusterAlerts;
import dev.jstech.computers.internet.CertificateBook;
import dev.jstech.computers.internet.HttpHeaders;
import dev.jstech.computers.internet.HttpRefusal;
import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.internet.NetworkCertificates;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.PortRoutes;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.vm.program.HttpDelivery;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * A machine's programs calling and answering HTTP (computers/docs/design/internet.md): a call goes the way
 * {@link PortRoutes} finds to the computer its URL names, through the firewalls and the gateways, and over HTTPS only
 * to a server whose certificate an authority this machine trusts issued for that name, as curl checks it. What travels
 * is carried by {@link HttpTraffic}.
 */
@TextHolder
public final class HttpService implements IHttpRequester {

    private final IOsHost machine;
    private final BlockEntity block;
    private final ServerLevel level;

    private static final TextKey BAD_URL = TextKey.of("jsc.http.bad_url",
            "URL rejected: Malformed input to a URL function");
    private static final TextKey UNRESOLVED = TextKey.of("jsc.http.unresolved", "Could not resolve host: %s");
    private static final TextKey NO_NETWORK = TextKey.of("jsc.http.no_network",
            "Could not connect: this computer is on no network");
    private static final TextKey SELF_SIGNED = TextKey.of("jsc.http.self_signed",
            "SSL certificate problem: self-signed certificate");
    private static final TextKey NO_NAME = TextKey.of("jsc.http.no_name",
            "SSL: no alternative certificate subject name matches target host name '%s'");
    private static final TextKey EXPIRED = TextKey.of("jsc.http.expired",
            "SSL certificate problem: certificate has expired");
    private static final TextKey REVOKED = TextKey.of("jsc.http.revoked",
            "SSL certificate problem: certificate revoked");
    private static final TextKey UNTRUSTED = TextKey.of("jsc.http.untrusted",
            "SSL certificate problem: unable to get local issuer certificate");
    /* What curl says of a certificate an authority did not issue rightly, by what the check found. */
    private static final Map<CertificateBook.Verdict, TextKey> PROBLEMS = Map.of(
            CertificateBook.Verdict.SELF_SIGNED, SELF_SIGNED, CertificateBook.Verdict.NO_NAME, NO_NAME,
            CertificateBook.Verdict.EXPIRED, EXPIRED, CertificateBook.Verdict.REVOKED, REVOKED);

    HttpService(final IOsHost machine, final BlockEntity block, final ServerLevel level) {
        this.machine = machine;
        this.block = block;
        this.level = level;
    }

    /**
     * What a device with no programs of its own asks through, a portable on {@code network} that stands there as
     * {@code self}, on Wi-Fi; it trusts only its own network's authority, having no store to add others to.
     */
    public static IHttpRequester forDevice(final ServerLevel level, final NetworkUuid network,
                                           final NetworkHosts.Host self) {
        return (receiver, method, url, body, headers, verify) -> send(level, new Caller(network, self, true, null,
                authority -> false), 0, receiver, method, url, body, headers, verify);
    }

    /**
     * Sends {@code method} of {@code url} for the program numbered {@code program}, whose answer comes back later; 0
     * when the machine is on no network.
     */
    public long request(final int program, final String method, final String url, final String body,
                        final List<String> headers, final boolean verify) {
        final Caller caller = caller();
        return caller == null ? 0L : send(level, caller, program, null, method, url, body, headers, verify);
    }

    /**
     * Sends {@code method} of {@code url} for a window of the machine (a browser, Postie), whose {@code receiver} is
     * told what comes back; told at once when the machine is on no network.
     */
    @Override
    public void requestFor(final HttpAnswer.IReceiver receiver, final String method, final String url,
                           final String body, final List<String> headers, final boolean verify) {
        final Caller caller = caller();
        if (caller == null) {
            receiver.take(HttpAnswer.refused(HttpRefusal.NO_NETWORK, NO_NETWORK.english()));
            return;
        }
        send(level, caller, 0, receiver, method, url, body, headers, verify);
    }

    /** Sends the answer the program numbered {@code program} gives to the request {@code id}; false when it cannot. */
    public boolean respond(final long id, final int program, final int status, final List<String> headers,
                           final String body) {
        final MachinePrograms programs = this.machine.programs();
        return programs != null && HttpTraffic.respond(this.level.getServer(), id, programs, program, status,
                HttpHeaders.withLength(headers, body), body);
    }

    /* The machine as a caller; null when it is on no network. */
    @Nullable
    private Caller caller() {
        final NetworkStanding here = NetworkStanding.of(this.machine, this.block, this.level);
        if (here == null) {
            return null;
        }
        final ComputerConsoleState console = this.machine.console();
        return new Caller(here.network(), here.self(), here.wireless(), here.programs(),
                authority -> console != null && console.trustsAuthority(authority));
    }

    /* The request on its way, for a program or a window. */
    private static long send(final ServerLevel level, final Caller caller, final int program,
                             @Nullable final HttpAnswer.IReceiver receiver, final String method, final String url,
                             final String body, final List<String> headers, final boolean verify) {
        final Optional<HttpUrl> parsed = HttpUrl.parse(url);
        if (parsed.isEmpty()) {
            return HttpTraffic.request(level.getServer(), caller.programs(), program, receiver, null, 0, 1, method,
                    "/", headers, body, "", url, false, false, BAD_URL.english(), HttpRefusal.BAD_URL);
        }
        final HttpUrl to = parsed.get();
        final PortRoutes.Found found = PortRoutes.route(level, caller.network(), caller.self(), caller.wireless(),
                to.host(), to.port(), PortProtocol.TCP);
        if (found.unknown() && WebSearch.named(to.host())) {
            return searched(level, caller, program, receiver, method, to);
        }
        final PortRoutes.Route route = found.route();
        final MachinePrograms there = route == null ? null : PortService.programsOf(route.host());
        final List<String> sent = HttpHeaders.withHost(headers, to.hostHeader(), body);
        final Refusal refusal = refusalOf(level, caller, found, to, verify);
        final boolean own = route != null && route.network().equals(caller.network());
        final int port = found.portOr(to.port());
        // A service with a site of its own answers on a port none of the server's programs holds.
        if (route != null && there != null && refusal.kind() == HttpRefusal.NONE
                && !there.portTaken(port, false, 0)) {
            final HttpDelivery built = BuiltInSites.answer(level, route.host(), port, method, to.target(), sent,
                    body);
            if (built != null) {
                met(level, route, own, false);
                return HttpTraffic.answered(level.getServer(), caller.programs(), program, receiver, found.ticks(),
                        method, to.host(), port, built.status(), HttpHeaders.withLength(built.headers(),
                                built.body()), built.body());
            }
        }
        final long id = HttpTraffic.request(level.getServer(), caller.programs(), program, receiver, there,
                found.portOr(to.port()), found.ticks(), method, to.target(), sent, body, found.from(), to.host(),
                to.secure(), own, refusal.text(), refusal.kind());
        if (route != null) {
            HttpTraffic.whenMet(id, full -> met(level, route, own, full));
        }
        return id;
    }

    /*
     * A request to the search engine, which is on no machine: a window's page comes once the sites it asks have said
     * what they are, and a program, which needs its request's number now, gets what is known of them already.
     */
    private static long searched(final ServerLevel level, final Caller caller, final int program,
                                 @Nullable final HttpAnswer.IReceiver receiver, final String method,
                                 final HttpUrl to) {
        final WebSearch.IAsk ask = (url, taker) -> send(level, caller, 0, taker, "GET", url, "", List.of(), false);
        if (receiver == null) {
            return delivered(level, caller, program, null, method, to,
                    WebSearch.atOnce(level, caller.network(), to, ask));
        }
        WebSearch.answer(level, caller.network(), to, ask,
                page -> delivered(level, caller, program, receiver, method, to, page));
        return 0L;
    }

    private static long delivered(final ServerLevel level, final Caller caller, final int program,
                                  @Nullable final HttpAnswer.IReceiver receiver, final String method,
                                  final HttpUrl to, final HttpDelivery page) {
        return HttpTraffic.answered(level.getServer(), caller.programs(), program, receiver, 1, method, to.host(),
                to.port(), page.status(), page.headers(), page.body());
    }

    /*
     * Tells the network the request went to how it was met there, for its Cluster Manager's alerts: a site with no room
     * for the browser, or a caller of another network answered.
     */
    private static void met(final ServerLevel level, final PortRoutes.Route route, final boolean own,
                            final boolean full) {
        if (full) {
            ClusterAlerts.siteFull(level, route.network(), route.host(), route.port(), route.from());
        } else if (!own) {
            ClusterAlerts.calledIn(level, route.network(), route.host(), route.port(), route.from());
        }
    }

    /*
     * Why the call goes nowhere, in curl's words, or nothing: a name nobody answers to, no way there, or, over HTTPS
     * when the caller checks, a server the caller does not trust for that name.
     */
    private static Refusal refusalOf(final ServerLevel level, final Caller caller, final PortRoutes.Found found,
                                     final HttpUrl to, final boolean verify) {
        final PortRoutes.Route route = found.route();
        if (route == null) {
            return found.unknown() ? new Refusal(UNRESOLVED.with(to.host()).english(), HttpRefusal.NO_HOST)
                    : new Refusal(found.refusalText(), found.refusalKind());
        }
        return to.secure() && verify ? trustProblem(level, caller, route.network(), to.host()) : Refusal.NONE;
    }

    /*
     * Why a server of {@code serverNetwork} answering {@code name} is not to be trusted by the caller, or nothing: its
     * certificate must be valid for the name, and issued by the caller's own network's authority or one it trusts.
     */
    private static Refusal trustProblem(final ServerLevel level, final Caller caller, final NetworkUuid serverNetwork,
                                        final String name) {
        final CertificateBook.Verdict verdict = NetworkCertificates.check(level.getServer(), serverNetwork, name);
        if (verdict != CertificateBook.Verdict.VALID) {
            return new Refusal(PROBLEMS.get(verdict).with(name).english(), HttpRefusal.of(verdict));
        }
        final boolean trusted = serverNetwork.equals(caller.network())
                || caller.trusts().test(serverNetwork.value().toString());
        return trusted ? Refusal.NONE : new Refusal(UNTRUSTED.english(), HttpRefusal.CERT_UNTRUSTED);
    }

    /*
     * Who calls: its network, itself as the network knows it, whether on Wi-Fi, its programs (none for a portable),
     * and which other networks' authorities it trusts, by id.
     */
    private record Caller(NetworkUuid network, NetworkHosts.Host self, boolean wireless,
                          @Nullable MachinePrograms programs, Predicate<String> trusts) {
    }

    /* Why a request goes nowhere: in curl's words for a program, by its kind for a window. */
    private record Refusal(String text, HttpRefusal kind) {

        private static final Refusal NONE = new Refusal("", HttpRefusal.NONE);
    }
}
