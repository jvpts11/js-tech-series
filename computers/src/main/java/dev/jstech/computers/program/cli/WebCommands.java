/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.internet.RootCertificates;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SolarixFamily;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Optional;

/**
 * The web at the prompt (computers/docs/design/internet.md): {@code curl} and {@code wget}, which are programs of their
 * own as on any machine and call with Σ#'s Http, and the tools that add another network's certificate authority to the
 * system's trust store: Linux's {@code update-ca-certificates}, Frames' {@code certutil} and FreeBSD's {@code certctl}.
 */
@TextHolder
final class WebCommands {

    private static final TextKey CURL_SUMMARY = TextKey.of("jsc.cli.web.curl.summary",
            "call a URL in any method and print the answer");
    private static final TextKey CURL_USAGE = TextKey.of("jsc.cli.web.curl.usage",
            "[-X method] [-d data] [-H header]... [-i] [-I] [-k] [-o file] url");
    private static final TextKey CURL_ABOUT = TextKey.of("jsc.cli.web.curl.about", "Calls a URL over HTTP or HTTPS"
            + " and prints its body: -X names the method, -d sends a body (and makes it a POST), -H adds a header, -i"
            + " prints the status and headers first, -I asks for them alone, -o saves the body to a file, and -k takes"
            + " an HTTPS server's certificate whoever issued it. It is a program of its own, and holds the terminal"
            + " until the answer comes.");
    private static final TextKey WGET_SUMMARY = TextKey.of("jsc.cli.web.wget.summary", "save what a URL answers");
    /* Frames 10's place in its family, the first Frames with curl. */
    private static final int CURL_FRAMES = 4;
    private static final TextKey WGET_USAGE = TextKey.of("jsc.cli.web.wget.usage",
            "[-O file] [-q] [--no-check-certificate] url");
    private static final TextKey WGET_ABOUT = TextKey.of("jsc.cli.web.wget.about", "Fetches a URL and saves what it"
            + " answers to a file named after the last part of its path, or index.html, or the one -O names.");

    private WebCommands() {
    }

    /*
     * curl came with the systems by their real dates: the Linux distributions and the BSDs' packages always, Windows
     * from Windows 10 on (Frames 10), Solaris from Solaris 11; HP-UX never shipped it. wget is GNU's, so Linux's and
     * the packages of FreeBSD and NetBSD.
     */
    static List<ICliCommand> all() {
        return List.of(new Tool("curl", CURL_SUMMARY, CURL_USAGE, CURL_ABOUT,
                        CommandScope.on(Platform.LINUX, Platform.FREEBSD, Platform.NETBSD, Platform.OPENBSD)),
                new Tool("curl", CURL_SUMMARY, CURL_USAGE, CURL_ABOUT,
                        CommandScope.on(Platform.FRAMES).fromEdition(CURL_FRAMES)),
                new Tool("curl", CURL_SUMMARY, CURL_USAGE, CURL_ABOUT,
                        CommandScope.on(Platform.SOLARIX).fromEdition(SolarixFamily.SOLARIX_11)),
                new Tool("wget", WGET_SUMMARY, WGET_USAGE, WGET_ABOUT,
                        CommandScope.on(Platform.LINUX, Platform.FREEBSD, Platform.NETBSD)),
                new UpdateCaCertificates(), new Certutil(), new Certctl());
    }

    /** A tool that is a program of its own, started in front of the terminal with what it was typed with. */
    @TextHolder
    static final class Tool implements ICliCommand {

        private final String name;
        private final TextKey summary;
        private final TextKey usage;
        private final TextKey about;
        private final CommandScope scope;

        Tool(final String name, final TextKey summary, final TextKey usage, final TextKey about,
             final CommandScope scope) {
            this.name = name;
            this.summary = summary;
            this.usage = usage;
            this.about = about;
            this.scope = scope;
        }

        @Override public String name() {
            return this.name;
        }

        @Override public CommandScope scope() {
            return this.scope;
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public Text summary() {
            return this.summary.text();
        }

        @Override public Text usage() {
            return this.usage.text();
        }

        @Override public List<Text> description() {
            return List.of(this.about.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer.OpResult started = ctx.computer().startTool(this.name, ctx.args());
            if (!started.ok()) {
                ctx.out().error(started.message());
            }
        }
    }

    /** Linux's {@code update-ca-certificates}: trusts every root certificate put in the local folder. */
    @TextHolder
    static final class UpdateCaCertificates implements ICliCommand {

        static final String FOLDER = "/usr/local/share/ca-certificates/";
        private static final TextKey SUMMARY = TextKey.of("jsc.cli.web.update_ca.summary",
                "trust the certificate authorities put in /usr/local/share/ca-certificates");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.web.update_ca.about", "Adds every root certificate"
                + " (.crt) in /usr/local/share/ca-certificates to the system's trust store, so HTTPS to that network's"
                + " servers is trusted. Its own network's authority is trusted already.");
        private static final TextKey UPDATING = TextKey.of("jsc.cli.web.update_ca.updating",
                "Updating certificates in /etc/ssl/certs...");
        private static final TextKey ADDED = TextKey.of("jsc.cli.web.update_ca.added", "%s added, 0 removed; done.");
        private static final TextKey HOOKS = TextKey.of("jsc.cli.web.update_ca.hooks",
                "Running hooks in /etc/ca-certificates/update.d...");
        private static final TextKey DONE = TextKey.of("jsc.cli.web.update_ca.done", "done.");

        @Override public String name() {
            return "update-ca-certificates";
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliComputer c = ctx.computer();
            int added = 0;
            final ICliComputer.FsResult listed = c.listDisk(FOLDER);
            if (listed.ok() && listed.entries() != null) {
                for (final ICliComputer.FsEntry entry : listed.entries()) {
                    if (entry.isDir() || !entry.name().endsWith(RootCertificates.SUFFIX)) {
                        continue;
                    }
                    final Optional<RootCertificates.Root> root = read(c, FOLDER + entry.name());
                    if (root.isPresent() && c.trustAuthority(root.get().network())) {
                        added++;
                    }
                }
            }
            ctx.out().line(UPDATING);
            ctx.out().line(ADDED.with(added));
            ctx.out().line(HOOKS);
            ctx.out().line(DONE);
        }
    }

    /** Frames' {@code certutil -addstore Root file}: trusts the root certificate in a file. */
    @TextHolder
    static final class Certutil implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.web.certutil.summary",
                "add a root certificate to the trusted store");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.web.certutil.about", "With -addstore Root and a"
                + " root certificate file, adds that network's certificate authority to Trusted Root Certification"
                + " Authorities, so HTTPS to its servers is trusted.");
        private static final TextKey STORE = TextKey.of("jsc.cli.web.certutil.store",
                "Root \"Trusted Root Certification Authorities\"");
        private static final TextKey MATCHES = TextKey.of("jsc.cli.web.certutil.matches",
                "Signature matches Public Key");
        private static final TextKey ADDED = TextKey.of("jsc.cli.web.certutil.added",
                "Certificate \"%s\" added to store.");
        private static final TextKey THERE = TextKey.of("jsc.cli.web.certutil.there",
                "Certificate \"%s\" already in store.");
        private static final TextKey DONE = TextKey.of("jsc.cli.web.certutil.done",
                "CertUtil: -addstore command completed successfully.");
        private static final TextKey NO_FILE = TextKey.of("jsc.cli.web.certutil.no_file",
                "CertUtil: -addstore command FAILED: 0x80070002 (WIN32: 2 ERROR_FILE_NOT_FOUND)");
        private static final TextKey BAD_FILE = TextKey.of("jsc.cli.web.certutil.bad_file",
                "CertUtil: -addstore command FAILED: 0x80092002 (-2146885630 CRYPT_E_BAD_ENCODE)");

        @Override public String name() {
            return "certutil";
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FRAMES);
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("-addstore Root file");
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            if (ctx.argCount() != 3 || !"-addstore".equalsIgnoreCase(ctx.arg(0))
                    || !"root".equalsIgnoreCase(ctx.arg(1))) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final ICliComputer c = ctx.computer();
            final ICliComputer.FsResult file = c.readFile(ctx.arg(2));
            if (!file.ok()) {
                ctx.out().error(NO_FILE);
                return;
            }
            final Optional<RootCertificates.Root> root = RootCertificates.read(file.message().english());
            if (root.isEmpty()) {
                ctx.out().error(BAD_FILE);
                return;
            }
            ctx.out().line(STORE);
            ctx.out().line(MATCHES);
            ctx.out().line((c.trustAuthority(root.get().network()) ? ADDED : THERE).with(root.get().name()));
            ctx.out().line(DONE);
        }
    }

    /** FreeBSD's {@code certctl trust file}: trusts the root certificate in a file. */
    @TextHolder
    static final class Certctl implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.web.certctl.summary",
                "trust a root certificate");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.web.certctl.about", "certctl trust and a root"
                + " certificate file adds that network's certificate authority to the system's trust store.");
        private static final TextKey NOT_A_CERTIFICATE = TextKey.of("jsc.cli.web.certctl.not_a_certificate",
                "certctl: %s is not a certificate");
        private static final TextKey REHASH_EXAMPLE = TextKey.of("jsc.cli.web.certctl.rehash_example",
                "reads the trust store again");
        private static final TextKey TRUST_EXAMPLE = TextKey.of("jsc.cli.web.certctl.trust_example",
                "trusts the authority whose root certificate another network exported");

        @Override public String name() {
            return "certctl";
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FREEBSD);
        }

        @Override public CommandGroup group() {
            return CommandGroup.NETWORK;
        }

        @Override public Text summary() {
            return SUMMARY.text();
        }

        @Override public Text usage() {
            return Text.literal("trust file | rehash");
        }

        @Override public List<Example> examples() {
            return List.of(new Example("certctl rehash", REHASH_EXAMPLE),
                    new Example("certctl trust /root/ores-network.crt", TRUST_EXAMPLE));
        }

        @Override public List<Text> description() {
            return List.of(ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            if (ctx.argCount() == 1 && "rehash".equals(ctx.arg(0))) {
                return;
            }
            if (ctx.argCount() != 2 || !"trust".equals(ctx.arg(0))) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            final Optional<RootCertificates.Root> root = read(ctx.computer(), ctx.arg(1));
            if (root.isEmpty()) {
                ctx.out().error(NOT_A_CERTIFICATE.with(ctx.arg(1)));
                return;
            }
            ctx.computer().trustAuthority(root.get().network());
        }
    }

    private static Optional<RootCertificates.Root> read(final ICliComputer computer, final String path) {
        final ICliComputer.FsResult file = computer.readFile(PosixPath.typed(computer, path));
        return file.ok() ? RootCertificates.read(file.message().english()) : Optional.empty();
    }
}
