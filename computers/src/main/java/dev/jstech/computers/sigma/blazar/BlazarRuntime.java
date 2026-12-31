/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

/**
 * Blazar's runtime (computers/docs/design/internet.md), written in Sigma# and built with every site, as a library a
 * site stands on: a page's base, the writer it renders through, the host that serves the pages on a port, a session
 * for every browser by its cookie, and the form a click sends back read and applied before the page renders again.
 * The browser runs no script, so the whole page is one form and a click sends it.
 *
 * <p>Pure: no part of the game.
 */
public final class BlazarRuntime {

    /**
     * How long a browser's session lasts after its last request, in ticks: a minute. The runtime lets a session and its
     * pages go after it, and the server's account of a site's sessions keeps them as long, so the two agree.
     */
    public static final int SESSION_TICKS = 1200;
    /** The runtime's file, as the compiler names it in what it says. */
    public static final String FILE = "Blazar.Runtime.sgs";

    /** The runtime's source. */
    public static final String SOURCE = BlazarTranspiler.USINGS + """

            namespace Blazar;

            delegate void Setter(string value);

            abstract class Component {
                public Writer Last;
                public string Query = "";
                public abstract void Render(Writer w);
                public virtual void OnInitialized() { }
                public string Param(string name) {
                    foreach (string pair in Query.Split('&')) {
                        int equals = pair.IndexOf("=");
                        if (equals > 0 && Url.Decode(pair.Substring(0, equals)) == name) {
                            return Url.Decode(pair.Substring(equals + 1));
                        }
                    }
                    return "";
                }
            }

            class Writer {
                StringBuilder page = new StringBuilder();
                List<Action> clicks = new List<Action>();
                List<Setter> inputs = new List<Setter>();
                public void Raw(string piece) { page.Append(piece); }
                public void Text(string piece) { page.Append(Html.Escape(piece)); }
                public int On(Action click) { clicks.Add(click); return clicks.Count - 1; }
                public int Bind(Setter input) { inputs.Add(input); return inputs.Count - 1; }
                public void Fire(int id) {
                    if (id >= 0 && id < clicks.Count) {
                        Action click = clicks.Get(id);
                        click();
                    }
                }
                public void Apply(int id, string value) {
                    if (id >= 0 && id < inputs.Count) {
                        Setter input = inputs.Get(id);
                        input(value);
                    }
                }
                public int Length() { return page.Length; }
                public string Done() { return page.ToString(); }
            }

            class Html {
                public static string Escape(string piece) {
                    return piece.Replace("&", "&amp;").Replace("<", "&lt;").Replace(">", "&gt;")
                        .Replace("\\"", "&quot;");
                }
            }

            class Url {
                public static string Decode(string piece) {
                    return Uri.UnescapeDataString(piece.Replace("+", " "));
                }
            }

            class Read {
                public static int Int(string piece) {
                    return (int) Long(piece);
                }
                public static int Place(string piece, int count) {
                    long at = Long(piece);
                    if (at < 0 || at >= count) {
                        return -1;
                    }
                    return (int) at;
                }
                public static string At(List<string> lines, int place) {
                    if (place < 0 || place >= lines.Count) {
                        return "Nothing here";
                    }
                    return lines.Get(place);
                }
                public static string Short(string piece, int most) {
                    if (piece.Length > most) {
                        return piece.Substring(0, most);
                    }
                    return piece;
                }
                public static void Keep(List<string> lines, string line, int most) {
                    lines.Add(Short(line, 500));
                    while (lines.Count > most) {
                        lines.RemoveAt(0);
                    }
                }
                public static long Long(string piece) {
                    string digits = "0123456789";
                    string t = piece.Trim();
                    long value = 0;
                    int i = 0;
                    bool negative = false;
                    if (t.StartsWith("-")) {
                        negative = true;
                        i = 1;
                    }
                    while (i < t.Length) {
                        int d = digits.IndexOf(t.Substring(i, 1));
                        if (d < 0) {
                            break;
                        }
                        value = value * 10 + d;
                        i++;
                    }
                    if (negative) {
                        return 0 - value;
                    }
                    return value;
                }
            }

            class Form {
                Map<string, string> values = new Map<string, string>();
                List<string> names = new List<string>();
                public Form(string body) {
                    foreach (string pair in body.Split('&')) {
                        int equals = pair.IndexOf("=");
                        string name = pair;
                        string value = "";
                        if (equals >= 0) {
                            name = pair.Substring(0, equals);
                            value = pair.Substring(equals + 1);
                        }
                        name = Url.Decode(name);
                        if (!values.ContainsKey(name)) {
                            names.Add(name);
                        }
                        values.Put(name, Url.Decode(value));
                    }
                }
                public List<string> Names() { return names; }
                public string Value(string name) {
                    if (values.ContainsKey(name)) {
                        return values.Get(name);
                    }
                    return "";
                }
            }

            class Cookies {
                public static string Read(string header, string name) {
                    foreach (string part in header.Split(';')) {
                        string one = part.Trim();
                        if (one.StartsWith(name + "=")) {
                            return one.Substring(name.Length + 1);
                        }
                    }
                    return "";
                }
            }

            class Host {
                int port;
                bool secure;
                HttpServer server;
                Map<string, Component> pages = new Map<string, Component>();
                Map<string, long> seen = new Map<string, long>();
                int sessions = 0;
                long swept = 0;

                public Host(int port, bool secure) {
                    this.port = port;
                    this.secure = secure;
                }

                public static Host Listening(List<string> args, int port) {
                    bool https = false;
                    int i = 0;
                    while (i < args.Count) {
                        string one = args.Get(i);
                        if (one == "--https") {
                            https = true;
                            if (port == 80) {
                                port = 443;
                            }
                        }
                        if (one == "--port" && i + 1 < args.Count) {
                            port = Read.Int(args.Get(i + 1));
                            i++;
                        }
                        i++;
                    }
                    return new Host(port, https);
                }

                public void Start() {
                    if (secure) {
                        server = Http.ServeSecure(port);
                    } else {
                        server = Http.Serve(port);
                    }
                    List<string> paths = Pages.Paths();
                    foreach (string path in paths) {
                        server.Get(path, request => Serve(request));
                        server.Post(path, request => Serve(request));
                    }
                    List<string> files = Served.Paths();
                    foreach (string file in files) {
                        server.Get(file, request => Send(request));
                    }
                }

                void Send(HttpRequest request) {
                    request.SetHeader("Content-Type", Served.Type(request.Path));
                    request.Respond(200, Served.Text(request.Path));
                }

                public void Stop() {
                    if (server != null) {
                        server.Stop();
                    }
                }

                public int Sessions() { return seen.Keys().Count; }

                void Serve(HttpRequest request) {
                    try {
                        Answer(request);
                    } catch (Exception failed) {
                        Console.PrintLine("500 " + request.Path + ": " + failed.Message);
                        request.SetHeader("Content-Type", "text/html");
                        request.Respond(500, "<h1>500 Internal Server Error</h1>");
                    }
                }

                void Answer(HttpRequest request) {
                    long now = Time.Tick;
                    Forget(now);
                    string cookie = "blazar" + port;
                    string session = Cookies.Read(request.HeaderValue("Cookie"), cookie);
                    if (session == "" || !seen.ContainsKey(session)) {
                        sessions++;
                        session = "s" + sessions + "x" + Random.Next(1000000000);
                    }
                    seen.Put(session, now);
                    string key = session + " " + request.Path;
                    Component page = null;
                    if (pages.ContainsKey(key)) {
                        page = pages.Get(key);
                    }
                    if (page == null || page.Query != request.Query) {
                        page = Pages.Make(request.Path);
                        page.Query = request.Query;
                        page.OnInitialized();
                        pages.Put(key, page);
                    }
                    if (request.Method == "POST" && page.Last != null) {
                        Form form = new Form(request.Body);
                        foreach (string name in form.Names()) {
                            if (name.StartsWith("_b")) {
                                page.Last.Apply(Read.Int(name.Substring(2)), form.Value(name));
                            }
                        }
                        foreach (string name in form.Names()) {
                            if (name.StartsWith("_e")) {
                                page.Last.Fire(Read.Int(name.Substring(2)));
                            }
                        }
                    }
                    Writer w = new Writer();
                    string action = request.Path;
                    if (request.Query != "") {
                        action = action + "?" + request.Query;
                    }
                    w.Raw("<form method=\\"post\\" action=\\"" + Html.Escape(action) + "\\">");
                    page.Render(w);
                    w.Raw("</form>");
                    page.Last = w;
                    request.SetHeader("Content-Type", "text/html");
                    request.SetHeader("Set-Cookie", cookie + "=" + session + "; Path=/; HttpOnly");
                    request.Respond(200, w.Done());
                }

                void Forget(long now) {
                    if (now - swept < 20) {
                        return;
                    }
                    swept = now;
                    foreach (string session in seen.Keys()) {
                        if (now - seen.Get(session) > {SESSION_TICKS}) {
                            seen.Remove(session);
                            foreach (string key in pages.Keys()) {
                                if (key.StartsWith(session + " ")) {
                                    pages.Remove(key);
                                }
                            }
                        }
                    }
                }
            }
            """.replace("{SESSION_TICKS}", Integer.toString(BlazarRuntime.SESSION_TICKS));

    private BlazarRuntime() {
    }

    /**
     * The cookie a site on {@code port} keeps a browser's session under, as the runtime names it: for its port, so two
     * sites on one computer, which never share a port, never read each other's sessions.
     */
    public static String cookieFor(final int port) {
        return "blazar" + port;
    }
}
