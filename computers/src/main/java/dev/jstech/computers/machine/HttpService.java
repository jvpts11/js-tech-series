/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.internet.CertificateBook;
import dev.jstech.computers.internet.HttpHeaders;
import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.internet.NetworkCertificates;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.internet.PortRoutes;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A machine's programs calling and answering HTTP (computers/docs/design/internet.md): a call goes the way
 * {@link PortRoutes} finds to the computer its URL names, through the firewalls and the gateways, and over HTTPS only
 * to a server whose certificate an authority this machine trusts issued for that name, as curl checks it. What travels
 * is carried by {@link HttpTraffic}.
 */
@TextHolder
public final class HttpService {

    private final IOsHost machine;
    private final BlockEntity block;
    private final ServerLevel level;

    private static final TextKey BAD_URL = TextKey.of("jsc.http.bad_url",
            "URL rejected: Malformed input to a URL function");
    private static final TextKey UNRESOLVED = TextKey.of("jsc.http.unresolved", "Could not resolve host: %s");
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
     * Sends {@code method} of {@code url} for the program numbered {@code program}, whose answer comes back later; 0
     * when the machine is on no network.
     */
    public long request(final int program, final String method, final String url, final String body,
                        final List<String> headers, final boolean verify) {
        final NetworkStanding here = NetworkStanding.of(this.machine, this.block, this.level);
        if (here == null) {
            return 0L;
        }
        final Optional<HttpUrl> parsed = HttpUrl.parse(url);
        if (parsed.isEmpty()) {
            return HttpTraffic.request(this.level.getServer(), here.programs(), program, null, 0, 1, method, "/",
                    headers, body, "", url, false, BAD_URL.english());
        }
        final HttpUrl to = parsed.get();
        final PortRoutes.Found found = here.route(this.level, to.host(), to.port(), PortProtocol.TCP);
        final PortRoutes.Route route = found.route();
        final MachinePrograms there = route == null ? null : PortService.programsOf(route.host());
        final List<String> sent = HttpHeaders.withHost(headers, to.hostHeader(), body);
        return HttpTraffic.request(this.level.getServer(), here.programs(), program, there, found.portOr(to.port()),
                found.ticks(), method, to.target(), sent, body, found.from(), to.host(), to.secure(),
                refusalOf(found, to, verify, here.network()));
    }

    /** Sends the answer the program numbered {@code program} gives to the request {@code id}; false when it cannot. */
    public boolean respond(final long id, final int program, final int status, final List<String> headers,
                           final String body) {
        final MachinePrograms programs = this.machine.programs();
        return programs != null && HttpTraffic.respond(this.level.getServer(), id, programs, program, status,
                HttpHeaders.withLength(headers, body), body);
    }

    /*
     * Why the call goes nowhere, in curl's words, or nothing: a name nobody answers to, no way there, or, over HTTPS
     * when the caller checks, a server this machine does not trust for that name.
     */
    private String refusalOf(final PortRoutes.Found found, final HttpUrl to, final boolean verify,
                             final NetworkUuid own) {
        final PortRoutes.Route route = found.route();
        if (route == null) {
            return found.unknown() ? UNRESOLVED.with(to.host()).english() : found.refusalText();
        }
        return to.secure() && verify ? this.trustProblem(route.network(), to.host(), own) : "";
    }

    /*
     * Why a server of {@code serverNetwork} answering {@code name} is not to be trusted by this machine, or nothing:
     * its certificate must be valid for the name, and issued by this machine's own network's authority or one its
     * trust store holds.
     */
    private String trustProblem(final NetworkUuid serverNetwork, final String name, final NetworkUuid own) {
        final CertificateBook.Verdict verdict = NetworkCertificates.check(this.level.getServer(), serverNetwork,
                name);
        if (verdict != CertificateBook.Verdict.VALID) {
            return PROBLEMS.get(verdict).with(name).english();
        }
        final ComputerConsoleState console = this.machine.console();
        final boolean trusted = serverNetwork.equals(own)
                || console != null && console.trustsAuthority(serverNetwork.value().toString());
        return trusted ? "" : UNTRUSTED.english();
    }
}
