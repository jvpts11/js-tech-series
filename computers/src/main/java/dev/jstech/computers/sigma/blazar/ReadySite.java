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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The ready-made websites found in the world on their era's media (computers/docs/design/internet.md): a personal
 * homepage with animated pictures, a hit counter and a guestbook (Vintage), a portal and a bulletin board (Legacy), a
 * blog and a wiki (Transition), a shop, a status dashboard and a mirror's front page (Standard on). Each is a Blazar
 * site of its own pages, put on a server by its Setup with sample content to edit, or none.
 *
 * <p>Pure: no part of the game.
 */
public enum ReadySite {

    HOMEPAGE("ores-homepage", "OresHome", "Home", HardwareEra.VINTAGE),
    PORTAL("ores-portal", "OresPortal", "Portal", HardwareEra.LEGACY),
    BOARD("ores-board", "OresBoard", "Board", HardwareEra.LEGACY),
    BLOG("ores-blog", "OresBlog", "Blog", HardwareEra.TRANSITION),
    WIKI("ores-wiki", "OresWiki", "Wiki", HardwareEra.TRANSITION),
    SUPPLY("ores-supply", "OresSupply", "Supply", HardwareEra.STANDARD),
    STATUS("ores-status", "OresStatus", "Status", HardwareEra.STANDARD),
    MIRROR_PAGE("ores-mirror-page", "OresMirror", "Mirror", HardwareEra.STANDARD),
    TOP500("ores-top500", "OresTop500", "Top500Site", HardwareEra.STANDARD);

    private final String pack;
    private final String space;
    private final String data;
    private final Era era;

    /* The sample content each site comes with, written into its data's Fill. */
    private static final List<String> GUESTBOOK = List.of("Alex wrote: Great pictures! Visit my page too.",
            "Sam wrote: Found you through the Miners Board. Nice counter!");
    private static final List<String> NEWS = List.of("The east mine opened its third level.",
            "A new smeltery came up beside the river.", "The rail line now reaches the northern camp.",
            "Iron prices fell after a rich vein was found.", "The library put its maps on the network.",
            "Night shifts start at the copper quarry.", "The harbour finished its second dock.",
            "A storm closed the mountain pass for a day.", "The council voted for a new bridge.",
            "Redstone lights now line the main road.", "The farm co-op sold out of wheat.",
            "Mining contest: the winner dug for six hours.");
    private static final List<String> LINKS = List.of("http://board/", "http://wiki/", "http://shop/",
            "http://status/", "http://mirror/", "http://weather/", "http://library/", "http://rail/");
    private static final List<String> FORUMS = List.of("Mining", "Trading", "Off topic");
    private static final List<String> MEMBERS = List.of("steve", "alex", "sam", "deepminer", "railfan");
    private static final List<String> POSTS = List.of("Third level reached", "Why copper goes green",
            "A week at the northern camp");
    private static final List<String> WIKI_PAGES = List.of("Main Page", "Ores", "Smelting", "Rail network");
    /* The most threads a board takes, and the most posts or comments a site keeps, the oldest going first. */
    private static final int MOST_THREADS = 200;
    private static final int MOST_POSTS = 500;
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

    ReadySite(final String pack, final String space, final String data, final Era era) {
        this.pack = pack;
        this.space = space;
        this.data = data;
        this.era = era;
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
     * The site's files, by their paths in its folder: its pages, its data and its entry, the data filled with the
     * sample content when {@code sample}.
     */
    public Map<String, String> files(final boolean sample) {
        final Map<String, String> out = new LinkedHashMap<>();
        out.put("Site.sgs", TEMPLATE.formatted(space, data, sample));
        out.put("Data.sgs", dataSource());
        pages().forEach((name, page) -> out.put("Pages/" + name + ".blz", "@using " + space + "\n" + page));
        return out;
    }

    /** How much sample content it comes with, by kind, for the Setup's done page. */
    public List<Integer> sampleCounts() {
        return switch (this) {
            case HOMEPAGE -> List.of(GUESTBOOK.size());
            case PORTAL -> List.of(NEWS.size(), LINKS.size());
            case BOARD -> List.of(FORUMS.size(), MEMBERS.size());
            case BLOG -> List.of(POSTS.size());
            case WIKI -> List.of(WIKI_PAGES.size());
            case SUPPLY, STATUS, MIRROR_PAGE, TOP500 -> List.of();
        };
    }

    /* The data every page of the site reads and writes, shared by all its browsers, and its sample content. */
    private String dataSource() {
        final StringBuilder fill = new StringBuilder();
        final String fields = switch (this) {
            case HOMEPAGE -> {
                adds(fill, "Entries", GUESTBOOK);
                yield "    public static int Hits = 0;\n    public static List<string> Entries = new List<string>();\n";
            }
            case PORTAL -> {
                adds(fill, "News", NEWS);
                adds(fill, "Links", LINKS);
                yield "    public static List<string> News = new List<string>();\n"
                        + "    public static List<string> Links = new List<string>();\n";
            }
            case BOARD -> {
                adds(fill, "Forums", FORUMS);
                adds(fill, "Members", MEMBERS);
                fill.append("        Start(0, \"Who reached level three first?\", \"steve: I did, on Tuesday.\");\n")
                        .append("        Start(1, \"Selling copper, 64 a stack\", \"alex: Ask at the harbour.\");\n");
                yield "    public static List<string> Forums = new List<string>();\n"
                        + "    public static List<string> Members = new List<string>();\n"
                        + "    public static List<string> Threads = new List<string>();\n"
                        + "    public static List<int> ThreadForum = new List<int>();\n"
                        + "    public static List<string> Posts = new List<string>();\n"
                        + "    public static List<int> PostThread = new List<int>();\n"
                        + "    public static void Start(int forum, string title, string first) {\n"
                        + "        if (Threads.Count >= " + MOST_THREADS + ") { return; }\n"
                        + "        Threads.Add(Read.Short(title, 80));\n        ThreadForum.Add(forum);\n"
                        + "        Reply(Threads.Count - 1, first);\n    }\n"
                        + "    public static void Reply(int thread, string text) {\n"
                        + "        Posts.Add(Read.Short(text, 500));\n        PostThread.Add(thread);\n"
                        + "        if (Posts.Count > " + MOST_POSTS + ") {\n"
                        + "            Posts.RemoveAt(0);\n            PostThread.RemoveAt(0);\n        }\n    }\n"
                        + "    public static List<int> ThreadsOf(int forum) {\n"
                        + "        List<int> found = new List<int>();\n"
                        + "        for (int i = 0; i < Threads.Count; i++) {\n"
                        + "            if (ThreadForum.Get(i) == forum) { found.Add(i); }\n        }\n"
                        + "        return found;\n    }\n"
                        + "    public static List<string> PostsOf(int thread) {\n"
                        + "        List<string> found = new List<string>();\n"
                        + "        for (int i = 0; i < Posts.Count; i++) {\n"
                        + "            if (PostThread.Get(i) == thread) { found.Add(Posts.Get(i)); }\n        }\n"
                        + "        return found;\n    }\n";
            }
            case BLOG -> {
                adds(fill, "Titles", POSTS);
                fill.append("        Bodies.Add(\"We broke through to the third level at noon.\");\n")
                        .append("        Bodies.Add(\"Copper turns green as the air works on it, slowly.\");\n")
                        .append("        Bodies.Add(\"Seven days of cold mornings and good ore.\");\n");
                yield "    public static List<string> Titles = new List<string>();\n"
                        + "    public static List<string> Bodies = new List<string>();\n"
                        + "    public static List<string> Comments = new List<string>();\n"
                        + "    public static List<int> CommentPost = new List<int>();\n"
                        + "    public static void Say(int post, string text) {\n"
                        + "        Comments.Add(Read.Short(text, 500));\n        CommentPost.Add(post);\n"
                        + "        if (Comments.Count > " + MOST_POSTS + ") {\n"
                        + "            Comments.RemoveAt(0);\n            CommentPost.RemoveAt(0);\n        }\n    }\n"
                        + "    public static List<string> CommentsOf(int post) {\n"
                        + "        List<string> found = new List<string>();\n"
                        + "        for (int i = 0; i < Comments.Count; i++) {\n"
                        + "            if (CommentPost.Get(i) == post) { found.Add(Comments.Get(i)); }\n        }\n"
                        + "        return found;\n    }\n";
            }
            case WIKI -> {
                adds(fill, "Titles", WIKI_PAGES);
                fill.append("        Texts.Add(\"Welcome to OresWiki, the network's own encyclopedia.\");\n")
                        .append("        Texts.Add(\"Ores are found below the surface and smelted into metal.\");\n")
                        .append("        Texts.Add(\"Smelting takes ore and fuel and gives ingots.\");\n")
                        .append("        Texts.Add(\"The rail network joins the mines to the harbour.\");\n");
                yield "    public static List<string> Titles = new List<string>();\n"
                        + "    public static List<string> Texts = new List<string>();\n"
                        + "    public static List<string> History = new List<string>();\n"
                        + "    public static List<string> Talk = new List<string>();\n";
            }
            case SUPPLY -> "    public static List<string> Orders = new List<string>();\n";
            case STATUS, TOP500 -> "    public static int Views = 0;\n";
            case MIRROR_PAGE -> """
                        public static string Root() {
                            if (Directory.Exists("/srv/mirror")) { return "/srv/mirror"; }
                            return "C:\\\\Mirror";
                        }
                        public static string Sep() {
                            if (Root() == "/srv/mirror") { return "/"; }
                            return "\\\\";
                        }
                        public static List<string> Folders() {
                            List<string> found = new List<string>();
                            if (!Directory.Exists(Root())) { return found; }
                            foreach (string folder in Directory.Folders(Root())) {
                                if (folder == "ppa") {
                                    foreach (string player in Directory.Folders(Root() + Sep() + "ppa")) {
                                        found.Add("ppa" + Sep() + player);
                                    }
                                } else {
                                    found.Add(folder);
                                }
                            }
                            return found;
                        }
                        public static int Count(string folder) {
                            string path = Root() + Sep() + folder + Sep() + "Packages";
                            if (!File.Exists(path)) { return 0; }
                            int count = 0;
                            foreach (string line in File.Read(path).Split('\\n')) {
                                if (line.Trim() != "") { count++; }
                            }
                            return count;
                        }
                    """;
        };
        return "using System.*; using System.IO.*; using System.Collections.*; using Blazar.*;\n\nnamespace " + space
                + ";\n\nclass "
                + data + " {\n"
                + fields + "    public static bool Filled = false;\n"
                + "    public static void Fill(bool sample) {\n        if (Filled) { return; }\n"
                + "        Filled = true;\n        if (!sample) { return; }\n" + fill + "    }\n}\n";
    }

    /* The site's pages, by name, each a component with its address. */
    private Map<String, String> pages() {
        return switch (this) {
            case HOMEPAGE -> Map.of("Index", """
                    @page "/"
                    <title>Steve's Home Page</title>
                    <h1>Welcome to Steve's Home Page!</h1>
                    <p><img src="item:minecraft:clock" alt="Clock"> <img src="item:minecraft:compass" alt="Compass">
                    <img src="item:minecraft:clock" alt="Clock"></p>
                    <p>You are visitor number @Home.Hits since the server came up.</p>
                    <h2>Guestbook</h2>
                    <ul>@foreach (string entry in Home.Entries) {<li>@entry</li>}</ul>
                    <p>Your name: <input @bind="name"> Your words: <input @bind="words"></p>
                    <button @onclick="Sign">Sign the guestbook</button>
                    @code {
                        string name = "";
                        string words = "";
                        public override void OnInitialized() { Home.Hits++; }
                        void Sign() {
                            if (name != "" && words != "") {
                                Read.Keep(Home.Entries, name + " wrote: " + words, 200);
                                words = "";
                            }
                        }
                    }
                    """);
            case PORTAL -> Map.of("Index", """
                    @page "/"
                    <title>Ores Portal</title>
                    <h1>Ores Portal</h1>
                    <p>Weather today: @Supercomputers.WeatherToday()</p>
                    <p><input @bind="query"> <button @onclick="Search">Search</button></p>
                    @if (searched != "") {
                        <h2>Found for @searched</h2>
                        <ul>@foreach (string item in Portal.News) {
                        @if (item.ToLower().Contains(searched.ToLower())) {<li>@item</li>}
                        }</ul>
                    }
                    <h2>News</h2>
                    <ul>@foreach (string item in Portal.News) {<li>@item</li>}</ul>
                    <h2>Links</h2>
                    <ul>@foreach (string link in Portal.Links) {<li><a href="@link">@link</a></li>}</ul>
                    @code {
                        string query = "";
                        string searched = "";
                        void Search() { searched = query; }
                    }
                    """);
            case BOARD -> Map.of("Index", """
                    @page "/"
                    <title>Miners Board</title>
                    <h1>Miners Board</h1>
                    <h2>Forums</h2>
                    <ul>@foreach (int f in Indexes(Board.Forums.Count)) {
                    <li><a href="/forum?f=@f">@Board.Forums.Get(f)</a></li>
                    }</ul>
                    <p>Members: @Board.Members.Count</p>
                    @code {
                        List<int> Indexes(int count) {
                            List<int> all = new List<int>();
                            for (int i = 0; i < count; i++) { all.Add(i); }
                            return all;
                        }
                    }
                    """, "Forum", """
                    @page "/forum"
                    <title>Miners Board</title>
                    <h1>@Read.At(Board.Forums, Forum())</h1>
                    <ul>@foreach (int t in Board.ThreadsOf(Forum())) {
                    <li><a href="/thread?t=@t">@Board.Threads.Get(t)</a></li>
                    }</ul>
                    <p>New thread: <input @bind="title"> <input @bind="first"></p>
                    <button @onclick="Start">Post</button>
                    <p><a href="/">All forums</a></p>
                    @code {
                        string title = "";
                        string first = "";
                        int Forum() { return Read.Place(Param("f"), Board.Forums.Count); }
                        void Start() {
                            if (Forum() >= 0 && title != "" && first != "") {
                                Board.Start(Forum(), title, first);
                                title = "";
                                first = "";
                            }
                        }
                    }
                    """, "Thread", """
                    @page "/thread"
                    <title>Miners Board</title>
                    <h1>@Read.At(Board.Threads, Thread())</h1>
                    <ul>@foreach (string post in Board.PostsOf(Thread())) {<li>@post</li>}</ul>
                    <p>Reply: <input @bind="reply"></p>
                    <button @onclick="Send">Reply</button>
                    @code {
                        string reply = "";
                        int Thread() { return Read.Place(Param("t"), Board.Threads.Count); }
                        void Send() {
                            if (Thread() >= 0 && reply != "") {
                                Board.Reply(Thread(), reply);
                                reply = "";
                            }
                        }
                    }
                    """);
            case BLOG -> Map.of("Index", """
                    @page "/"
                    <title>Mining Log</title>
                    <h1>Mining Log</h1>
                    <ul>@foreach (int p in Indexes(Blog.Titles.Count)) {
                    <li><a href="/post?p=@p">@Blog.Titles.Get(p)</a></li>
                    }</ul>
                    <h2>Archives</h2>
                    <p>@Blog.Titles.Count posts this year.</p>
                    @code {
                        List<int> Indexes(int count) {
                            List<int> all = new List<int>();
                            for (int i = count - 1; i >= 0; i--) { all.Add(i); }
                            return all;
                        }
                    }
                    """, "Post", """
                    @page "/post"
                    <title>Mining Log</title>
                    <h1>@Read.At(Blog.Titles, Post())</h1>
                    <p>@Read.At(Blog.Bodies, Post())</p>
                    <h2>Comments</h2>
                    <ul>@foreach (string comment in Blog.CommentsOf(Post())) {<li>@comment</li>}</ul>
                    <p><input @bind="comment"> <button @onclick="Say">Comment</button></p>
                    <p><a href="/">All posts</a></p>
                    @code {
                        string comment = "";
                        int Post() { return Read.Place(Param("p"), Blog.Titles.Count); }
                        void Say() {
                            if (Post() >= 0 && comment != "") {
                                Blog.Say(Post(), comment);
                                comment = "";
                            }
                        }
                    }
                    """);
            case WIKI -> Map.of("Index", """
                    @page "/"
                    <title>OresWiki</title>
                    <h1>OresWiki</h1>
                    <ul>@foreach (int p in Indexes(Wiki.Titles.Count)) {
                    <li><a href="/page?p=@p">@Wiki.Titles.Get(p)</a></li>
                    }</ul>
                    <p><a href="/history">Recent changes</a></p>
                    @code {
                        List<int> Indexes(int count) {
                            List<int> all = new List<int>();
                            for (int i = 0; i < count; i++) { all.Add(i); }
                            return all;
                        }
                    }
                    """, "Page", """
                    @page "/page"
                    <title>OresWiki</title>
                    <h1>@Read.At(Wiki.Titles, Number())</h1>
                    <p>@Read.At(Wiki.Texts, Number())</p>
                    <p>Edit: <input @bind="text"> <button @onclick="Save">Save</button></p>
                    <h2>Talk</h2>
                    <ul>@foreach (string said in Wiki.Talk) {<li>@said</li>}</ul>
                    <p><input @bind="talk"> <button @onclick="Say">Add to the talk page</button></p>
                    @code {
                        string text = "";
                        string talk = "";
                        int Number() { return Read.Place(Param("p"), Wiki.Titles.Count); }
                        void Save() {
                            if (Number() >= 0 && text != "") {
                                Wiki.Texts.Set(Number(), Read.Short(text, 4000));
                                Read.Keep(Wiki.History, Wiki.Titles.Get(Number()) + " edited", 200);
                                text = "";
                            }
                        }
                        void Say() {
                            if (Number() >= 0 && talk != "") {
                                Read.Keep(Wiki.Talk, Wiki.Titles.Get(Number()) + ": " + talk, 200);
                                talk = "";
                            }
                        }
                    }
                    """, "History", """
                    @page "/history"
                    <title>OresWiki</title>
                    <h1>Recent changes</h1>
                    <ul>@foreach (string change in Wiki.History) {<li>@change</li>}</ul>
                    <p><a href="/">Main page</a></p>
                    """);
            case SUPPLY -> Map.of("Index", """
                    @page "/"
                    <title>Ores Supply</title>
                    <h1>Ores Supply</h1>
                    <p>Prices and stock straight from the network. Orders run as Operations.</p>
                    <ul>@foreach (StockInfo row in Network.Stock()) {
                    <li><img src="item:@row.Item" alt="@row.Item"> @row.Item, @row.Amount
                    <button @onclick="() => Order(row.Item)">Order 16</button></li>
                    }</ul>
                    <p>@said</p>
                    <h2>Orders</h2>
                    <ul>@foreach (string order in Supply.Orders) {<li>@order</li>}</ul>
                    @code {
                        string said = "";
                        void Order(string item) {
                            AskResult asked = Operations.Pull(item, 16);
                            if (asked.Ok) {
                                Read.Keep(Supply.Orders, "16 " + item + ", Operation " + asked.Id, 200);
                                said = "Ordered 16 " + item + ".";
                            } else {
                                said = asked.Message;
                            }
                        }
                    }
                    """);
            case STATUS -> Map.of("Index", """
                    @page "/"
                    <title>Factory Status</title>
                    <h1>Factory Status</h1>
                    <h2>Machines</h2>
                    <table><tr><th>Name</th><th>Type</th><th>System</th><th>Up</th></tr>
                    @foreach (RemoteComputer pc in Network.Computers()) {
                    <tr><td>@pc.Name</td><td>@pc.Type</td><td>@pc.Os</td><td>@pc.Online</td></tr>
                    }
                    </table>
                    <h2>Operations</h2>
                    <table><tr><th>Type</th><th>Item</th><th>Moved</th><th>Status</th></tr>
                    @foreach (OperationInfo op in Operations.List()) {
                    <tr><td>@op.Type</td><td>@op.Item</td><td>@op.Moved of @op.Requested</td><td>@op.Status</td></tr>
                    }
                    </table>
                    """);
            case MIRROR_PAGE -> Map.of("Index", """
                    @page "/"
                    <title>Mirror</title>
                    <h1>The network's Mirror</h1>
                    <p>What this mirror serves to the network's computers, read from its folders
                    as you load the page:</p>
                    <table><tr><th>Repository</th><th>Packages</th></tr>
                    @foreach (string folder in Mirror.Folders()) {
                    <tr><td>@folder</td><td>@Mirror.Count(folder)</td></tr>
                    }
                    </table>
                    @if (Mirror.Folders().Count == 0) {<p>This mirror holds nothing yet.</p>}
                    """);
            case TOP500 -> Map.of("Index", """
                    @page "/"
                    <title>TOP500</title>
                    <h1>TOP500</h1>
                    <p>the supercomputers of the server, by LINPACK</p>
                    <table><tr><th>Rank</th><th>System</th><th>Owner</th><th>Network</th><th>Nodes</th><th>Era</th>
                    <th>Rmax</th><th>Power</th></tr>
                    @foreach (Top500Entry e in Supercomputers.Top500()) {
                    <tr><td>@e.Rank</td><td>@e.System</td><td>@e.Owner</td><td>@e.Network</td><td>@e.Nodes</td>
                    <td>@e.Era</td><td>@e.Rmax</td><td>@e.Power</td></tr>
                    }
                    </table>
                    @if (Supercomputers.Top500().Count == 0) {<p>No supercomputer has run LINPACK yet.</p>}
                    <p>A supercomputer enters by running LINPACK (an HPL job in the Slurry queue);
                    the list ranks it by its Rmax. First place makes the advancement "Number One".</p>
                    """);
        };
    }

    private static void adds(final StringBuilder fill, final String list, final List<String> values) {
        for (final String value : values) {
            fill.append("        ").append(list).append(".Add(").append(BlazarTranspiler.literal(value)).append(");\n");
        }
    }
}
