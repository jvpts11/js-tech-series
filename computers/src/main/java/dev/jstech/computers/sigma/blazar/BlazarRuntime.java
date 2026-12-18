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
                static string hex = "0123456789ABCDEF";
                static string shown = " !\\"#$%&'()*+,-./0123456789:;<=>?@" + "ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\\\]^_`"
                    + "abcdefghijklmnopqrstuvwxyz{|}~";
                public static string Decode(string piece) {
                    StringBuilder decoded = new StringBuilder();
                    int i = 0;
                    while (i < piece.Length) {
                        string c = piece.Substring(i, 1);
                        if (c == "+") {
                            decoded.Append(" ");
                            i++;
                        } else if (c == "%" && i + 2 < piece.Length + 1) {
                            int high = hex.IndexOf(piece.Substring(i + 1, 1).ToUpper());
                            int low = hex.IndexOf(piece.Substring(i + 2, 1).ToUpper());
                            int code = high * 16 + low;
                            if (high >= 0 && low >= 0 && code >= 32 && code <= 126) {
                                decoded.Append(shown.Substring(code - 32, 1));
                            } else {
                                decoded.Append("?");
                            }
                            i = i + 3;
                        } else {
                            decoded.Append(c);
                            i++;
                        }
                    }
                    return decoded.ToString();
                }
            }

            class Read {
                public static int Int(string piece) {
                    return (int) Long(piece);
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
                int sessions = 0;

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
                }

                public void Stop() {
                    if (server != null) {
                        server.Stop();
                    }
                }

                public int Sessions() { return sessions; }

                void Serve(HttpRequest request) {
                    string session = Cookies.Read(request.HeaderValue("Cookie"), "blazar");
                    bool fresh = session == "";
                    if (fresh) {
                        sessions++;
                        session = "s" + sessions;
                    }
                    string key = session + " " + request.Path;
                    Component page = null;
                    if (pages.ContainsKey(key)) {
                        page = pages.Get(key);
                    } else {
                        page = Pages.Make(request.Path);
                        page.OnInitialized();
                        pages.Put(key, page);
                    }
                    page.Query = request.Query;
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
                    if (fresh) {
                        request.SetHeader("Set-Cookie", "blazar=" + session + "; Path=/");
                    }
                    request.Respond(200, w.Done());
                }
            }
            """;

    private BlazarRuntime() {
    }
}
