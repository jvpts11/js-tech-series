/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The ready-made websites found in the world on their era's media (computers/docs/design/internet.md): a personal
 * homepage with a ground of stars, a hit counter and a guestbook (Vintage), a portal and a bulletin board (Legacy), a
 * blog and a wiki (Transition), a shop, a status dashboard, a mirror's front page and the TOP500 (Standard on). Each is
 * a Blazar site of its own pages with the look of its time, put on a server by its Setup with sample content to edit,
 * or none. The first three look as they do by the tags of their day, and the rest by a style sheet. What the visitors
 * of the homepage, the portal, the board, the blog and the wiki write is kept in files beside the site, and is there
 * when it starts again.
 *
 * <p>Pure: its files come with the mod, and it is no part of the game.
 */
public enum ReadySite {

    HOMEPAGE("steves-home-page", "SteveHome", "Home", HardwareEra.VINTAGE, true, List.of(2),
            List.of("Index", "Base", "Minecarts", "Links", "Guestbook"),
            List.of("stars.pix", "rainbow.pix", "construction.pix", "me.pix")),
    PORTAL("overworld-portal", "OverworldPortal", "Portal", HardwareEra.LEGACY, true, List.of(9, 6),
            List.of("Index", "Top", "News", "Weather", "Stock"),
            List.of("top.pix", "blue.pix", "red.pix", "sky.pix", "green.pix", "grey.pix", "air.pix", "night.pix",
                    "story.pix")),
    BOARD("miners-board", "MinersBoard", "Board", HardwareEra.LEGACY, true, List.of(5, 5),
            List.of("Index", "Top", "Forum", "Thread", "Members", "Faq"),
            List.of("banner.pix", "row.pix", "folder.pix", "folder_new.pix", "face_steve.pix", "face_alex.pix",
                    "face_nova.pix")),
    BLOG("mining-log", "MiningLog", "Blog", HardwareEra.TRANSITION, true, List.of(4),
            List.of("Index", "Top", "Side", "Post", "About", "Archive"),
            List.of(ReadySite.STYLE, "dusk.pix", "mine.pix", "me.pix")),
    WIKI("blockwiki", "BlockWiki", "Wiki", HardwareEra.TRANSITION, true, List.of(5),
            List.of("Index", "Side", "Article", "Page", "Edit", "Discussion", "History", "All"),
            List.of(ReadySite.STYLE, "paper.pix")),
    SUPPLY("overworld-supply", "OverworldSupply", "Supply", HardwareEra.STANDARD, false, List.of(),
            List.of("Index", "Cart"), List.of(ReadySite.STYLE, "mine.pix")),
    STATUS("factory-status", "FactoryStatus", "Status", HardwareEra.STANDARD, false, List.of(),
            List.of("Index", "Side", "Table", "Machines", "Work", "Stock", "Alerts"), List.of(ReadySite.STYLE)),
    MIRROR_PAGE("mirror-front-page", "MirrorFrontPage", "Mirror", HardwareEra.STANDARD, false, List.of(),
            List.of("Index"), List.of(ReadySite.STYLE)),
    TOP500("top500-list", "Top500List", "Top500Site", HardwareEra.STANDARD, false, List.of(),
            List.of("Index", "Top", "Green", "About"), List.of(ReadySite.STYLE, "machines.pix"));

    private final String pack;
    private final String space;
    private final String data;
    private final Era era;
    private final boolean written;
    private final List<Integer> sampleCounts;
    private final List<String> pages;
    private final List<String> served;

    /** Where the sites' files are in the mod's own, a folder each. */
    private static final String FOLDER = "/data/jsc/jstech/sites/";
    private static final String STYLE = "Site.css";
    /* How a site whose visitors write in it keeps what they write: built with it, and there for its owner to read. */
    private static final String STORE = """
            using System.*;
            using System.IO.*;
            using System.Collections.*;
            using System.Utils.*;
            using Blazar.*;

            namespace %s;

            // What visitors write, kept in files beside the site, so it is there when the site starts again.
            class Store {
                static string folder = "";
                static Map<string, int> parts = new Map<string, int>();

                // Begins to keep in that folder; true when an earlier run of the site kept something there.
                public static bool Open(string at) {
                    folder = at;
                    if (folder == "") { return false; }
                    if (File.Exists(Place("began"))) { return true; }
                    Directory.Make(folder);
                    Put("began", "What the visitors of this site write is kept in this folder.");
                    return false;
                }

                static string Place(string name) {
                    return Path.Combine(folder, name + ".txt");
                }

                // Keeps one text in a file of its own, in place of what the file held.
                public static void Put(string name, string text) {
                    if (folder != "" && !File.Write(Place(name), text)) {
                        Console.PrintLine("Could not keep " + name + ": the disk took no more.");
                    }
                }

                // The text kept under that name, empty when there is none.
                public static string Take(string name) {
                    if (folder == "" || !File.Exists(Place(name))) { return ""; }
                    return File.Read(Place(name));
                }

                // Adds a line to a list. A file holds so much: a full one is followed by another, and the last two
                // of them are kept.
                public static void Add(string name, string line) {
                    if (folder == "") { return; }
                    string kept = line.Replace("\\n", " ") + "\\n";
                    int part = 0;
                    if (parts.ContainsKey(name)) { part = parts.Get(name); }
                    if (File.Append(Place(name + part), kept)) { return; }
                    if (!File.Append(Place(name + (part + 1)), kept)) {
                        Console.PrintLine("Could not keep " + name + ": the disk took no more.");
                        return;
                    }
                    parts.Put(name, part + 1);
                    if (part > 0) { File.Delete(Place(name + (part - 1))); }
                }

                // The lines kept of a list, the oldest first.
                public static List<string> Lines(string name) {
                    List<string> lines = new List<string>();
                    if (folder == "") { return lines; }
                    int last = 0;
                    foreach (string file in Directory.Files(folder)) {
                        if (file.StartsWith(name)) {
                            last = Math.Max(last, Read.Int(file.Substring(name.Length)));
                        }
                    }
                    parts.Put(name, last);
                    for (int part = Math.Max(0, last - 1); part <= last; part++) {
                        foreach (string line in Take(name + part).Split('\\n')) {
                            if (line != "") { lines.Add(line); }
                        }
                    }
                    return lines;
                }
            }
            """;
    private static final String TEMPLATE = """
            using System.*;
            using System.Execution.*;
            using Blazar.*;

            namespace %s;

            class Site : IScript {
                Host host;
                public void OnInit() {
                    %s.Fill(%s);
                    host = Host.Listening(Program.Args, 80);
                    host.Start();
                }
                public void OnTick() { }
                public void OnDestroy() {
                    host.Stop();
                }
            }
            """;

    ReadySite(final String pack, final String space, final String data, final Era era, final boolean written,
              final List<Integer> sampleCounts, final List<String> pages, final List<String> served) {
        this.pack = pack;
        this.space = space;
        this.data = data;
        this.era = era;
        this.written = written;
        this.sampleCounts = sampleCounts;
        this.pages = pages;
        this.served = served;
    }

    /** The package its medium carries, and the folder and service it is set up as. */
    public String pack() {
        return pack;
    }

    /** The era of the medium it is found on. */
    public Era era() {
        return era;
    }

    /** The program its medium installs, as the registry names it. */
    public String program() {
        return pack.replace('-', '_');
    }

    /** The site whose medium installs the program of {@code path}, if a site's does. */
    public static Optional<ReadySite> ofProgram(final String path) {
        for (final ReadySite site : values()) {
            if (site.program().equals(path)) {
                return Optional.of(site);
            }
        }
        return Optional.empty();
    }

    /**
     * The site's files, by their paths in its folder: its pages, its style and its pictures, its data and its entry,
     * the data filled with the sample content when {@code sample}. Nothing its visitors write outlives a run of it.
     */
    public Map<String, String> files(final boolean sample) {
        return files(sample, "");
    }

    /**
     * The same files, what its visitors write kept in the folder {@code kept} of the server, written as the server
     * writes a path; there when the site starts again, in place of the sample content it began with.
     */
    public Map<String, String> files(final boolean sample, final String kept) {
        final Map<String, String> out = new LinkedHashMap<>();
        out.put("Site.sgs", TEMPLATE.formatted(space, data, written ? sample + ", " + BlazarTranspiler.literal(kept)
                : String.valueOf(sample)));
        out.put("Data.sgs", file("Data.sgs"));
        if (written) {
            out.put("Store.sgs", STORE.formatted(space));
        }
        for (final String page : pages) {
            final String path = "Pages/" + page + "." + BlazarBuild.EXTENSION;
            out.put(path, file(path));
        }
        served.forEach(name -> out.put(name, file(name)));
        return out;
    }

    /** How much sample content it comes with, by kind, for the Setup's done page. */
    public List<Integer> sampleCounts() {
        return sampleCounts;
    }

    /* One of the site's files, as the mod brings it. */
    private String file(final String name) {
        final String path = FOLDER + pack + "/" + name;
        try (InputStream in = ReadySite.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("the mod has no file " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r", "");
        } catch (final IOException unread) {
            throw new UncheckedIOException("reading " + path, unread);
        }
    }
}
