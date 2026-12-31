/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.BuiltInSites;
import dev.jstech.computers.vm.program.HttpDelivery;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Mirror Server's web pages (computers/docs/design/internet.md): a listing of each repository it holds at the
 * address a sources list names it by, {@code http://pool/debian}, and of all of them at its root, as a mirror's web
 * server shows its folders. A site another service of the same computer keeps shares the port with it: the
 * repositories' paths are the mirror's, and the root is that site's.
 */
public final class MirrorSite {

    private static final String HTML = "Content-Type: text/html";
    private static final String PLAIN = "Content-Type: text/plain";

    private MirrorSite() {
    }

    /** Lets the mirrors answer their repositories' paths, once, from the mod's constructor, before any other site. */
    public static void listen() {
        BuiltInSites.register(MirrorSite::repository);
    }

    /** Lets them answer their root, once, after every service that keeps a site of its own there. */
    public static void listenAtTheRoot() {
        BuiltInSites.register(MirrorSite::root);
    }

    @Nullable
    private static HttpDelivery repository(final ServerLevel level, final NetworkHosts.Host host, final int port,
                                           final String method, final String target, final List<String> headers,
                                           final String body) {
        final String[] parts = pathOf(target).split("/");
        if (parts.length < 2 || !answers(host, port)) {
            return null;
        }
        final Map<MirrorRepository, Map<String, MirrorIndex.Entry>> held = heldOn(level, host);
        for (final Map.Entry<MirrorRepository, Map<String, MirrorIndex.Entry>> one : held.entrySet()) {
            if (!one.getKey().id().equals(parts[1].toLowerCase(Locale.ROOT))) {
                continue;
            }
            if (parts.length == 2) {
                return new HttpDelivery(200, List.of(HTML), page(one.getKey(), one.getValue()));
            }
            return parts.length == 3 && MirrorIndex.FILE.equals(parts[2])
                    ? new HttpDelivery(200, List.of(PLAIN), MirrorIndex.write(one.getValue().values()))
                    : new HttpDelivery(404, List.of(HTML), "<html><head><title>404 Not Found</title></head><body>"
                            + "<h1>Not Found</h1><p>This mirror has no " + escape(pathOf(target))
                            + ".</p></body></html>");
        }
        return null;
    }

    @Nullable
    private static HttpDelivery root(final ServerLevel level, final NetworkHosts.Host host, final int port,
                                     final String method, final String target, final List<String> headers,
                                     final String body) {
        if (!"/".equals(pathOf(target)) || !answers(host, port)) {
            return null;
        }
        final StringBuilder html = head("/").append("<table><tr><th>Name</th><th>Packages</th></tr>");
        heldOn(level, host).forEach((repository, held) -> html.append("<tr><td><a href=\"").append(repository.path())
                .append("\">").append(escape(repository.id())).append("/</a></td><td>").append(held.size())
                .append("</td></tr>"));
        return new HttpDelivery(200, List.of(HTML), html.append("</table></body></html>").toString());
    }

    private static boolean answers(final NetworkHosts.Host host, final int port) {
        return port == HttpUrl.HTTP_PORT && host.osHost().filter(MirrorServers::serves).isPresent();
    }

    private static Map<MirrorRepository, Map<String, MirrorIndex.Entry>> heldOn(final ServerLevel level,
                                                                               final NetworkHosts.Host host) {
        return host.inShell(level, MirrorDisk::holdings).orElseGet(Map::of);
    }

    /* A target's path alone: no question after it, and no slash at its end but the root's own. */
    private static String pathOf(final String target) {
        final int question = target.indexOf('?');
        final String path = question < 0 ? target : target.substring(0, question);
        return path.length() > 1 && path.endsWith("/") ? path.substring(0, path.length() - 1)
                : path.isEmpty() ? "/" : path;
    }

    private static String page(final MirrorRepository repository, final Map<String, MirrorIndex.Entry> held) {
        final StringBuilder html = head(repository.path()).append("<p>").append(escape(repository.name()))
                .append(", <a href=\"/").append(repository.id()).append('/').append(MirrorIndex.FILE).append("\">")
                .append(MirrorIndex.FILE)
                .append("</a></p><table><tr><th>Name</th><th>Version</th><th>Size</th><th>Section</th></tr>");
        for (final MirrorIndex.Entry entry : held.values()) {
            html.append("<tr><td>").append(escape(entry.name())).append("</td><td>").append(escape(entry.version()))
                    .append("</td><td>").append(entry.sizeMb()).append(" MB</td><td>")
                    .append(escape(entry.section())).append("</td></tr>");
        }
        return html.append("</table></body></html>").toString();
    }

    private static StringBuilder head(final String path) {
        return new StringBuilder("<html><head><title>Index of ").append(escape(path))
                .append("</title></head><body><h1>Index of ").append(escape(path)).append("</h1>");
    }

    private static String escape(final String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
