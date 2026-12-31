/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.sigma.blazar.BlazarRuntime;
import dev.jstech.computers.sigma.blazar.SiteWeight;
import dev.jstech.computers.vm.program.HttpDelivery;
import dev.jstech.computers.vm.program.HttpRoutes;
import dev.jstech.computers.vm.program.ProgramEntry;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

/**
 * The Blazar sites the machines serve, and what each weighs (computers/docs/design/internet.md): a program becomes one
 * when its answers give a browser a Blazar session, and from then on every browser on it holds a session, every page
 * it renders is kept a while, and past its memory limit the next browser is answered 503. A site's figures show in its
 * service's status, in the task managers and on its own status page, which only its network's addresses see.
 */
@TextHolder
public final class BlazarSites {

    static final TextKey STAMPED = TextKey.of("jsc.blazar.journal.stamped", "Day %s %s %s");
    static final TextKey SERVED = TextKey.of("jsc.blazar.journal.served", "%s %s %s %s ms (Sigma# page %s ms)");
    static final TextKey FULL = TextKey.of("jsc.blazar.journal.full", "503 to %s: sessions full (%s of %s)");
    static final TextKey FULL_BODY = TextKey.of("jsc.blazar.full_body",
            "503 Service Unavailable: every session this site's memory holds is taken.");
    static final TextKey STATUS = TextKey.of("jsc.blazar.status", "%s sessions, %s pages cached, %s requests/s");
    static final TextKey PAGE_TITLE = TextKey.of("jsc.blazar.page.title", "Blazar status: %s");
    static final TextKey PAGE_UP = TextKey.of("jsc.blazar.page.up", "Up %s minutes.");
    static final TextKey PAGE_OWN = TextKey.of("jsc.blazar.page.own",
            "Only the network's own addresses see this page.");
    static final TextKey PAGE_MEMORY = TextKey.of("jsc.blazar.page.memory", "Memory: %s of %s MB");
    static final TextKey PAGE_BASE = TextKey.of("jsc.blazar.page.base", "Base %s MB");
    static final TextKey PAGE_PAGES = TextKey.of("jsc.blazar.page.pages", "Cached pages %s MB (%s pages)");
    static final TextKey PAGE_SESSIONS_MB = TextKey.of("jsc.blazar.page.sessions_mb", "Sessions %s MB (%s x %s MB)");
    static final TextKey PAGE_SESSIONS = TextKey.of("jsc.blazar.page.sessions", "Sessions");
    static final TextKey PAGE_NOW = TextKey.of("jsc.blazar.page.now", "Now: %s of %s");
    static final TextKey PAGE_MOST = TextKey.of("jsc.blazar.page.most", "Most today: %s, at %s");
    static final TextKey PAGE_REFUSED = TextKey.of("jsc.blazar.page.refused", "503s today: %s");
    static final TextKey PAGE_PROCESSOR = TextKey.of("jsc.blazar.page.processor", "Processor");
    static final TextKey PAGE_REQUESTS = TextKey.of("jsc.blazar.page.requests", "Requests: %s a second");
    static final TextKey PAGE_BY_REQUEST = TextKey.of("jsc.blazar.page.by_request", "By request: %s%%");
    static final TextKey PAGE_BY_PAGE = TextKey.of("jsc.blazar.page.by_page", "By Sigma# page: %s%%");
    static final TextKey PAGE_NOTE = TextKey.of("jsc.blazar.page.note",
            "Each browser on a page keeps a session here while it stays; a session is let go a minute after its "
                    + "browser leaves. Raise the limit in the service's settings, or give the site a bigger server.");

    /* What a site whose program cannot be found is called on its status page. */
    private static final String UNNAMED = "blazar";
    /** The address of a site's own status page. */
    public static final String STATUS_PATH = "/_blazar";
    /** What a browser is answered while every session a site's memory holds is taken. */
    static final int UNAVAILABLE = 503;
    private static final Map<Key, Site> SITES = new HashMap<>();
    private static final Map<Owner, Integer> LIMITS = new HashMap<>();
    /*
     * A session is let go a minute after its browser's last request, as the runtime lets it go, and a cached page a
     * minute after it was rendered.
     */
    private static final int KEPT_TICKS = BlazarRuntime.SESSION_TICKS;
    private static final int REQUEST_WINDOW = 200;
    private static final int TICKS_A_SECOND = 20;
    private static final int MS_A_TICK = 50;
    private static final int MOST_LINES = 8;
    private static final long TICKS_A_DAY = 24_000L;
    private static final long MINUTES_FROM = 360L;
    private static final String HTML = "Content-Type: text/html";
    private static final String TEXT = "Content-Type: text/plain";
    /* A request's own share of a processor, and a page's for every megabyte its session holds, a second apiece. */
    private static final double REQUEST_PERCENT = 0.35;
    private static final double PAGE_PERCENT = 0.1;

    private BlazarSites() {
    }

    /**
     * What a site answers by itself before its program sees the request: its status page, to the network's own
     * addresses, or a 503 to a browser with no session when every session its memory holds is taken; null to hand
     * the request to the program.
     */
    @Nullable
    public static HttpDelivery before(final MinecraftServer server, final MachinePrograms there, final int port,
                                      final String target, final List<String> headers, final String remote,
                                      final boolean own) {
        final Site site = SITES.get(new Key(there, port));
        if (site == null) {
            return null;
        }
        final int now = server.getTickCount();
        site.prune(now);
        if (STATUS_PATH.equals(HttpRoutes.pathOf(target))) {
            return own ? new HttpDelivery(200, List.of(HTML), site.page(server, now))
                    : new HttpDelivery(404, List.of(TEXT), "404 Not Found");
        }
        final String session = cookie(HttpRoutes.headerValue(headers, "Cookie"), port);
        if (site.sessions.containsKey(session)) {
            site.sessions.put(session, now);
            return null;
        }
        final int capacity = site.weight().capacity(site.limitMb());
        return site.sessions.size() >= capacity ? site.full(server, remote, capacity) : null;
    }

    /**
     * The program {@code program} answered {@code target} on {@code port} to {@code remote}: a site keeps the session
     * its answer gives and the page it rendered, and its journal the request; a program that gives a Blazar session
     * becomes a site. Browsers that asked together all found room as they arrived, none of them holding a session yet,
     * so the room is counted again as each is given its own.
     *
     * @return the 503 to send in place of the program's answer when its new session finds no room left; null for none
     */
    @Nullable
    public static HttpDelivery answered(final MinecraftServer server, final MachinePrograms there, final int program,
                                        final int port, final String method, final String target, final int status,
                                        final List<String> headers, final int tookTicks, final String remote) {
        final Key key = new Key(there, port);
        final String given = cookie(setCookie(headers), port);
        Site site = SITES.get(key);
        if (site == null && given.isEmpty()) {
            return null;
        }
        final int now = server.getTickCount();
        if (site == null) {
            site = new Site(there, now);
            SITES.put(key, site);
        }
        site.program = program;
        if (!given.isEmpty() && !site.sessions.containsKey(given)) {
            site.prune(now);
            final int capacity = site.weight().capacity(site.limitMb());
            if (site.sessions.size() >= capacity) {
                return site.full(server, remote, capacity);
            }
        }
        if (!given.isEmpty()) {
            site.sessions.put(given, now);
        }
        if (status == 200) {
            site.pages.remove(target);
            site.pages.put(target, now);
        }
        site.prune(now);
        site.requests.addLast(now);
        site.mostToday(server);
        final int pageMs = Math.max(1, tookTicks * MS_A_TICK);
        site.log(server, SERVED.with(method, HttpRoutes.pathOf(target), status, pageMs + 1, pageMs));
        return null;
    }

    /** Program {@code program} of {@code programs} ended: its sites go with it. */
    public static void ended(final MachinePrograms programs, final int program) {
        SITES.entrySet().removeIf(one -> one.getKey().programs() == programs && one.getValue().program == program);
        LIMITS.remove(new Owner(programs, program));
    }

    /** Lets go the sites of the machines that left the world with them running: they come back as other programs. */
    static void dropGone() {
        if (!SITES.isEmpty() || !LIMITS.isEmpty()) {
            SITES.keySet().removeIf(key -> key.programs().gone());
            LIMITS.keySet().removeIf(owner -> owner.programs().gone());
        }
    }

    /** Holds the site program {@code program} serves to {@code limitMb} of memory, as its service sets it. */
    public static void limit(final MachinePrograms programs, final int program, final int limitMb) {
        LIMITS.put(new Owner(programs, program), limitMb);
    }

    /** What program {@code program} holds as a site, or {@code plainMb} when it is none: the larger. */
    public static int memoryMb(final MachinePrograms programs, final int program, final int plainMb) {
        final Weight weight = weight(programs, program);
        return weight == null ? plainMb : Math.max(plainMb, weight.usedMb());
    }

    /** What the site program {@code program} serves weighs this moment; null when it serves none. */
    @Nullable
    public static Weight weight(final MachinePrograms programs, final int program) {
        for (final Map.Entry<Key, Site> one : SITES.entrySet()) {
            if (one.getKey().programs() == programs && one.getValue().program == program) {
                return one.getValue().figures();
            }
        }
        return null;
    }

    /** Lets every site go, as the server stops. */
    public static void clear() {
        SITES.clear();
        LIMITS.clear();
    }

    /**
     * What a site weighs: its base, its cached pages and its sessions, each in megabytes, how many sessions it holds
     * and may hold under its limit, its service's status line and the last lines of its journal.
     */
    public record Weight(int baseMb, int pagesMb, int pages, int sessionsMb, int sessions, double sessionMb,
                         int capacity, int limitMb, Text status, List<Text> journal) {

        /** What it holds in all. */
        public int usedMb() {
            return baseMb + pagesMb + sessionsMb;
        }
    }

    /* A site: a machine's programs and the port it is served on. */
    private record Key(MachinePrograms programs, int port) {
    }

    /* A program of a machine's programs. */
    private record Owner(MachinePrograms programs, int program) {
    }

    /* What a site holds and has done: its sessions and pages by when they were last met, its requests, its day. */
    private static final class Site {

        private final MachinePrograms programs;
        private final int since;
        private final Map<String, Integer> sessions = new HashMap<>();
        private final Map<String, Integer> pages = new LinkedHashMap<>();
        private final Deque<Integer> requests = new ArrayDeque<>();
        private final Deque<Text> journal = new ArrayDeque<>();
        private int program;
        private int refusedToday;
        private int mostToday;
        private String mostAt = "";
        private long day = -1L;

        Site(final MachinePrograms programs, final int since) {
            this.programs = programs;
            this.since = since;
        }

        SiteWeight weight() {
            final ProgramEntry<IMachineRuntime> entry = programs.byId(program);
            return SiteWeight.of(entry == null ? 0L : entry.binary().length());
        }

        int limitMb() {
            return LIMITS.getOrDefault(new Owner(programs, program), SiteWeight.DEFAULT_LIMIT_MB);
        }

        /* Lets go the sessions and pages a minute old, the requests out of the window, and pages past the limit. */
        void prune(final int now) {
            sessions.values().removeIf(seen -> now - seen > KEPT_TICKS);
            pages.values().removeIf(made -> now - made > KEPT_TICKS);
            while (!requests.isEmpty() && now - requests.peekFirst() > REQUEST_WINDOW) {
                requests.pollFirst();
            }
            final SiteWeight weight = weight();
            final Iterator<String> oldest = pages.keySet().iterator();
            while (oldest.hasNext() && weight.usedMb(sessions.size(), pages.size()) > limitMb()) {
                oldest.next();
                oldest.remove();
            }
        }

        /* Turns {@code remote}'s browser away, every session of the {@code capacity} there is room for being taken. */
        HttpDelivery full(final MinecraftServer server, final String remote, final int capacity) {
            refusedToday++;
            log(server, FULL.with(remote, sessions.size(), capacity));
            return new HttpDelivery(UNAVAILABLE, List.of(TEXT), FULL_BODY.english());
        }

        int perSecond() {
            return requests.size() * TICKS_A_SECOND / REQUEST_WINDOW;
        }

        void mostToday(final MinecraftServer server) {
            final long time = server.overworld().getDayTime();
            if (time / TICKS_A_DAY != day) {
                day = time / TICKS_A_DAY;
                mostToday = 0;
                refusedToday = 0;
            }
            if (sessions.size() > mostToday) {
                mostToday = sessions.size();
                mostAt = clock(time);
            }
        }

        void log(final MinecraftServer server, final Text line) {
            final long time = server.overworld().getDayTime();
            journal.addLast(STAMPED.with(time / TICKS_A_DAY, clock(time), line));
            while (journal.size() > MOST_LINES) {
                journal.pollFirst();
            }
        }

        Weight figures() {
            final SiteWeight weight = weight();
            final int limit = limitMb();
            return new Weight(weight.baseMb(), weight.pagesMb(pages.size()), pages.size(),
                    weight.sessionsMb(sessions.size()), sessions.size(), weight.sessionMb(), weight.capacity(limit),
                    limit, STATUS.with(sessions.size(), pages.size(), perSecond()), List.copyOf(journal));
        }

        /* The status page, as Apache's server-status is: its memory, its sessions and its processor time. */
        String page(final MinecraftServer server, final int now) {
            final Weight w = figures();
            final ProgramEntry<IMachineRuntime> entry = programs.byId(program);
            final String name = entry == null ? UNNAMED : entry.file();
            final int perSecond = perSecond();
            final List<String> lines = new ArrayList<>();
            lines.add("<title>" + PAGE_TITLE.with(name).english() + "</title>");
            lines.add("<h1>" + PAGE_TITLE.with(name).english() + "</h1>");
            lines.add("<p>" + PAGE_UP.with((now - since) / (TICKS_A_SECOND * 60)).english() + " "
                    + PAGE_OWN.english() + "</p>");
            lines.add("<h2>" + PAGE_MEMORY.with(w.usedMb(), w.limitMb()).english() + "</h2><ul>");
            lines.add("<li>" + PAGE_BASE.with(w.baseMb()).english() + "</li>");
            lines.add("<li>" + PAGE_PAGES.with(w.pagesMb(), w.pages()).english() + "</li>");
            lines.add("<li>" + PAGE_SESSIONS_MB.with(w.sessionsMb(), w.sessions(), w.sessionMb()).english()
                    + "</li></ul>");
            lines.add("<h2>" + PAGE_SESSIONS.english() + "</h2><ul>");
            lines.add("<li>" + PAGE_NOW.with(w.sessions(), w.capacity()).english() + "</li>");
            lines.add("<li>" + PAGE_MOST.with(mostToday, mostAt).english() + "</li>");
            lines.add("<li>" + PAGE_REFUSED.with(refusedToday).english() + "</li></ul>");
            lines.add("<h2>" + PAGE_PROCESSOR.english() + "</h2><ul>");
            lines.add("<li>" + PAGE_REQUESTS.with(perSecond).english() + "</li>");
            lines.add("<li>" + PAGE_BY_REQUEST.with(percent(perSecond * REQUEST_PERCENT)).english() + "</li>");
            lines.add("<li>" + PAGE_BY_PAGE.with(percent(perSecond * w.sessionMb() * PAGE_PERCENT)).english()
                    + "</li></ul>");
            lines.add("<p>" + PAGE_NOTE.english() + "</p>");
            return String.join("\n", lines);
        }
    }

    /* The session a cookie header names for the site on {@code port}, or empty. */
    private static String cookie(final String header, final int port) {
        final String name = BlazarRuntime.cookieFor(port) + "=";
        for (final String part : header.split(";")) {
            final String one = part.trim();
            if (one.startsWith(name)) {
                return one.substring(name.length());
            }
        }
        return "";
    }

    /* The cookie an answer sets, as its Set-Cookie header gives it before its attributes. */
    private static String setCookie(final List<String> headers) {
        return HttpRoutes.headerValue(headers, "Set-Cookie").split(";", 2)[0];
    }

    private static String percent(final double value) {
        return String.format(Locale.ROOT, "%.0f", Math.min(100.0, value));
    }

    private static String clock(final long dayTime) {
        final long minutes = (dayTime % TICKS_A_DAY) * 60L / 1000L + MINUTES_FROM;
        return String.format(Locale.ROOT, "%02d:%02d", minutes / 60L % 24L, minutes % 60L);
    }
}
