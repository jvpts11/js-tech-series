/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The phone library's own source, written in Σ#, which a program that says {@code using Phone.*;} is built with
 * (computers/docs/design/sigma.md): the pages an app is made of and the screen each builds, the free canvas, the
 * location, the veins around, the camera, the notifications and the app's own storage.
 *
 * <p>It stands on the windows and the widgets every program has, one window to an app, so what an app shows is kept,
 * sent and answered as any program's is; a telephone draws those widgets in its own system's look. What only a
 * telephone can answer goes through {@code Handset}, the one type of it the library is written on.
 */
public final class PhonePrelude {

    /** The file the library's source is built as, which its messages name. */
    public static final String FILE = "phone_library.sgs";
    /** The namespace a program brings in to be an app. */
    public static final String NAMESPACE = "Phone";

    /* A line that brings the library in, a class that is a page, and the namespace a file is written in. */
    private static final Pattern USES_PHONE = Pattern.compile("(?m)^\\s*using\\s+Phone(\\.\\*)?\\s*;");
    private static final Pattern PAGE = Pattern.compile("\\bclass\\s+([A-Za-z_][A-Za-z0-9_]*)\\s*:\\s*"
            + "(?:Phone\\s*\\.\\s*)?Page\\b");
    private static final Pattern IN_NAMESPACE = Pattern.compile("(?m)^\\s*namespace\\s+([A-Za-z_][A-Za-z0-9_.]*)");
    /* The page an app opens on, when it has one of that name; else the first it writes. */
    private static final String MAIN_PAGE = "MainPage";
    private static final String SOURCE = """
            using System.*;
            using System.Collections.*;
            using System.Threading.*;
            using System.Utils.*;

            namespace Phone;

            /* A page of an app: Build says what its screen shows, and is asked again by Rebuild. */
            public class Page {
                public virtual void Build(Screen s) { }
                public virtual void OnOpen() { }
                public virtual void OnClose() { }
                public virtual void OnTick() { }

                public void Rebuild() { App.Show(this); }
                public void Open(Page next) { App.Open(next); }
                public void Back() { App.Back(); }
            }

            /* The app itself: its pages, one over the other, and what it does once in a while. */
            public static class App {
                static System.UI.Window window = null;
                static List<Page> pages = new List<Page>();
                static List<Screen> screens = new List<Screen>();
                static List<Timer> timers = new List<Timer>();
                static Action behind = null;

                public static void Open(Page page) {
                    if (window == null) {
                        window = new System.UI.Window("", 240, 360);
                        window.OnClose += Closed;
                        Handset.Screen(window);
                        window.Show();
                    }
                    pages.Add(page);
                    screens.Add(new Screen(window));
                    page.OnOpen();
                    Show(page);
                }

                public static void Show(Page page) {
                    int top = pages.Count - 1;
                    if (top < 0 || pages[top] != page) return;
                    Screen s = screens[top];
                    s.Begin();
                    page.Build(s);
                    if (pages.Count - 1 == top && pages[top] == page) s.End();
                }

                public static void Back() {
                    int top = pages.Count - 1;
                    if (top < 0) return;
                    Page gone = pages[top];
                    pages.RemoveAt(top);
                    screens.RemoveAt(top);
                    gone.OnClose();
                    if (pages.Count == 0) {
                        window.Close();
                        Handset.Close();
                        return;
                    }
                    Show(pages[pages.Count - 1]);
                }

                public static void Close() { Handset.Close(); }

                /* Does what is given every so many ticks while the app is open. */
                public static void Every(long ticks, Action what) { timers.Add(new Timer(ticks, what)); }

                /* Does what is given now and then while the app is closed, as the telephone lets it. */
                public static void InBackground(Action what) {
                    behind = what;
                    Handset.Background(what != null);
                }

                static void Closed() {
                    if (pages.Count > 1) window.Show();
                    Back();
                }

                internal static void Tick() {
                    if (!Handset.Shown) {
                        if (behind != null) behind();
                        return;
                    }
                    foreach (Timer timer in timers) timer.Pass();
                    if (pages.Count > 0) pages[pages.Count - 1].OnTick();
                }
            }

            class Timer {
                long every;
                long left;
                Action what;

                public Timer(long ticks, Action does) {
                    every = ticks < 1 ? 1 : ticks;
                    left = every;
                    what = does;
                }

                public void Pass() {
                    left = left - 1;
                    if (left > 0) return;
                    left = every;
                    what();
                }
            }

            /* What a page shows, part under part, from its top. */
            public class Screen {
                System.UI.Window window;
                System.UI.Column all;
                System.UI.Column into;
                Rows rows;
                Map<string, FieldPart> fields = new Map<string, FieldPart>();
                List<Canvas> canvases = new List<Canvas>();
                int drawn;

                internal Screen(System.UI.Window shown) { window = shown; }

                internal void Begin() {
                    all = new System.UI.Column();
                    into = all;
                    rows = null;
                    drawn = 0;
                }

                internal void End() { window.Content = all; }

                public void Title(string title) { window.Title = title; }

                public void Text(string text) { Put(new System.UI.Label(text)); }

                /* What follows goes under this heading. */
                public void Section(string heading) {
                    System.UI.GroupBox box = new System.UI.GroupBox(heading);
                    System.UI.Column inside = new System.UI.Column();
                    box.Content = inside;
                    into = all;
                    Put(box);
                    into = inside;
                }

                public void Row(string name) { Row(name, "", null); }
                public void Row(string name, string value) { Row(name, value, null); }
                public void Row(string name, Action tapped) { Row(name, "", tapped); }

                public void Row(string name, string value, Action tapped) {
                    if (rows == null) {
                        Rows made = new Rows();
                        Put(made.List);
                        rows = made;
                    }
                    rows.Add(name, value, tapped);
                }

                public void Button(string label, Action pressed) {
                    System.UI.Button made = new System.UI.Button(label);
                    made.OnClick += pressed;
                    Put(made);
                }

                public void Field(string label, string value, Action<string> changed) {
                    FieldPart part;
                    if (!fields.TryGet(label, out part)) {
                        part = new FieldPart(value);
                        fields.Put(label, part);
                    }
                    part.Set(value, changed);
                    Put(new System.UI.Label(label));
                    Put(part.Box);
                }

                public void Toggle(string label, bool on, Action<bool> changed) {
                    Put(new TogglePart(label, on, changed).Box);
                }

                public void Slider(string label, int least, int most, int value, Action<int> changed) {
                    Put(new System.UI.Label(label));
                    Put(new SliderPart(least, most, value, changed).Bar);
                }

                /* One of several, the one picked counted from nought. */
                public void Choice(List<string> options, int picked, Action<int> changed) {
                    Put(new ChoicePart(options, picked, changed).Group);
                }

                public void Meter(int value, int most) {
                    System.UI.ProgressBar bar = new System.UI.ProgressBar(0, most);
                    bar.Value = value;
                    Put(bar);
                }

                /* A picture the app came with, by its file's name. */
                public void Image(string file) { Put(new System.UI.Image(file)); }

                /* A picture its camera took. */
                public void Photo(Photo taken) {
                    if (taken != null) Put(new System.UI.Image("photo:" + taken.Number));
                }

                public void Item(string id, int amount) {
                    System.UI.ItemSlot slot = new System.UI.ItemSlot(id);
                    slot.Amount = amount;
                    Put(slot);
                }

                public void Chart(List<double> points) {
                    System.UI.Chart chart = new System.UI.Chart();
                    foreach (double point in points) chart.Add(point);
                    Put(chart);
                }

                /* A canvas to draw on freely, the same one each time the page is built again. */
                public Canvas Canvas(int width, int height) { return Canvas(width, height, null); }

                public Canvas Canvas(int width, int height, Action<Touch> touched) {
                    if (drawn == canvases.Count) canvases.Add(new Canvas(width, height));
                    Canvas canvas = canvases[drawn];
                    drawn = drawn + 1;
                    canvas.Hears(touched);
                    Put(canvas.Board);
                    return canvas;
                }

                void Put(System.UI.Widget part) {
                    rows = null;
                    into.Add(part);
                }
            }

            class Rows {
                public System.UI.ListBox List = new System.UI.ListBox();
                List<Action> taps = new List<Action>();

                public Rows() { List.OnSelect += Picked; }

                public void Add(string name, string value, Action tapped) {
                    List.Add(name, value);
                    taps.Add(tapped);
                }

                void Picked() {
                    int at = List.Selected - 1;
                    if (at < 0 || at >= taps.Count) return;
                    List.Selected = 0;
                    Action tapped = taps[at];
                    if (tapped != null) tapped();
                }
            }

            class FieldPart {
                public System.UI.TextBox Box;
                Action<string> told;

                public FieldPart(string value) {
                    Box = new System.UI.TextBox(value);
                    Box.OnChange += Changed;
                }

                public void Set(string value, Action<string> changed) {
                    told = changed;
                    if (Box.Text != value) Box.Text = value;
                }

                void Changed() { if (told != null) told(Box.Text); }
            }

            class TogglePart {
                public System.UI.CheckBox Box;
                Action<bool> told;

                public TogglePart(string label, bool on, Action<bool> changed) {
                    Box = new System.UI.CheckBox(label, on);
                    told = changed;
                    Box.OnToggle += Changed;
                }

                void Changed() { if (told != null) told(Box.Checked); }
            }

            class SliderPart {
                public System.UI.Slider Bar;
                Action<int> told;

                public SliderPart(int least, int most, int value, Action<int> changed) {
                    Bar = new System.UI.Slider(least, most);
                    Bar.Value = value;
                    told = changed;
                    Bar.OnChange += Changed;
                }

                void Changed() { if (told != null) told(Bar.Value); }
            }

            class ChoicePart {
                public System.UI.RadioGroup Group = new System.UI.RadioGroup();
                Action<int> told;

                public ChoicePart(List<string> options, int picked, Action<int> changed) {
                    foreach (string option in options) Group.Add(option);
                    Group.Across = false;
                    Group.Selected = picked + 1;
                    told = changed;
                    Group.OnSelect += Changed;
                }

                void Changed() { if (told != null) told(Group.Selected - 1); }
            }

            /* A picture drawn stroke by stroke, for a game or a gauge, and the places touched on it. */
            public class Canvas {
                internal System.UI.Canvas Board;
                public int Width;
                public int Height;
                Action<Touch> told;

                internal Canvas(int width, int height) {
                    Width = width;
                    Height = height;
                    Board = new System.UI.Canvas(width, height);
                    Board.OnClick += Touched;
                }

                public void Clear(int colour) { Board.Clear(colour); }
                public void Rect(int x, int y, int width, int height, int colour) {
                    Board.FillRect(x, y, width, height, colour);
                }
                public void Line(int x, int y, int toX, int toY, int colour) {
                    Board.DrawLine(x, y, toX, toY, colour);
                }
                public void Text(string text, int x, int y, int colour) { Board.DrawText(text, x, y, colour); }
                public void Dot(int x, int y, int colour) { Board.SetPixel(x, y, colour); }

                internal void Hears(Action<Touch> touched) { told = touched; }

                void Touched() { if (told != null) told(new Touch(Board.ClickX, Board.ClickY)); }
            }

            public class Touch {
                public int X;
                public int Y;

                public Touch(int x, int y) { X = x; Y = y; }
            }

            /* What a person lets the app do, asked the first time and kept in the telephone's settings. */
            static class Permission {
                public static bool Ask(string what) {
                    int said = Handset.Ask(what);
                    while (said == 0) {
                        Thread.Sleep(2);
                        said = Handset.Ask(what);
                    }
                    return said == 1;
                }
            }

            /* Somewhere in the world. */
            public class Place {
                public int X;
                public int Y;
                public int Z;
                public string Dimension;
                public string Biome;

                public Place(int x, int y, int z, string dimension, string biome) {
                    X = x;
                    Y = y;
                    Z = z;
                    Dimension = dimension;
                    Biome = biome;
                }

                public int DistanceTo(Place other) {
                    double x = X - other.X;
                    double y = Y - other.Y;
                    double z = Z - other.Z;
                    return (int) Math.Round(Math.Sqrt(x * x + y * y + z * z));
                }
            }

            public static class Location {
                /* Where the telephone is, or null when it may not say. */
                public static Place Ask() {
                    if (!Permission.Ask("location")) return null;
                    return new Place(Handset.X, Handset.Y, Handset.Z, Handset.Dimension, Handset.Biome);
                }
            }

            /* A vein of ore the telephone feels: which, how far, which way and how strong. */
            public class Vein {
                public string Ore;
                public int Distance;
                public string Direction;
                public int Strength;

                public Vein(string ore, int distance, string direction, int strength) {
                    Ore = ore;
                    Distance = distance;
                    Direction = direction;
                    Strength = strength;
                }
            }

            public static class Veins {
                public static List<Vein> Around(Place here, int range) {
                    List<Vein> found = new List<Vein>();
                    if (here == null) return found;
                    foreach (VeinInfo one in Handset.Veins(range)) {
                        found.Add(new Vein(one.Ore, one.Distance, one.Direction, one.Strength));
                    }
                    return found;
                }
            }

            /* A picture the camera took, kept in the gallery. */
            public class Photo {
                public int Number;
                public int Width;
                public int Height;

                public Photo(int number, int width, int height) {
                    Number = number;
                    Width = width;
                    Height = height;
                }
            }

            public static class Camera {
                /* Opens the camera and waits for a picture: null when none was taken, or the app may not. */
                public static Photo Take() {
                    if (!Permission.Ask("camera") || !Handset.OpenCamera()) return null;
                    while (Handset.CameraOpen) Thread.Sleep(2);
                    PhotoInfo taken = Handset.Photo();
                    return taken == null ? null : new Photo(taken.Number, taken.Width, taken.Height);
                }
            }

            public static class Notifications {
                /* Says something among the telephone's notifications; false when the app may not. */
                public static bool Send(string title, string text) {
                    return Permission.Ask("notifications") && Handset.Notify(title, text);
                }
            }

            /* What the app keeps on the telephone, by name, until it is uninstalled. */
            public static class Storage {
                public static string Get(string key, string otherwise) {
                    string kept = Handset.Kept(key);
                    return kept == null ? otherwise : kept;
                }

                public static int GetInt(string key, int otherwise) {
                    int value = 0;
                    string kept = Handset.Kept(key);
                    if (kept == null || !Convert.TryInt(kept, out value)) return otherwise;
                    return value;
                }

                public static bool Set(string key, string value) { return Handset.Keep(key, value); }
                public static bool SetInt(string key, int value) { return Handset.Keep(key, "" + value); }
                public static bool Remove(string key) { return Handset.Forget(key); }
                public static List<string> Keys() { return Handset.KeptKeys(); }
            }

            /* The telephone the app is on. */
            public static class Device {
                public static string Model() { return Handset.Model; }
                public static string System() { return Handset.System; }
                public static string Owner() { return Handset.Owner; }
                public static int Battery() { return Handset.Battery; }
                public static bool Dark() { return Handset.Dark; }
                public static bool Online() { return Handset.Online; }
                public static int Width() { return Handset.Width; }
                public static int Height() { return Handset.Height; }
            }
            """;
    /* What the telephone starts: the app, at its main page. */
    private static final String LAUNCHER = """

            class Launcher : IScript {
                public void OnInit() { App.Open(new %s()); }
                public void OnTick() { App.Tick(); }
                public void OnDestroy() { }
            }
            """;

    private PhonePrelude() {
    }

    /**
     * The sources, with the phone library's own beside them when one of them brings it in, and what starts the app at
     * its main page when one of them writes a page.
     */
    public static List<SourceFile> with(final List<SourceFile> sources) {
        boolean wanted = false;
        for (final SourceFile source : sources) {
            if (FILE.equals(source.name())) {
                return sources;
            }
            wanted |= LanguageLevel.ofSource(source.name()) != LanguageLevel.SIGMA
                    && USES_PHONE.matcher(source.text()).find();
        }
        if (!wanted) {
            return sources;
        }
        final String page = mainPage(sources);
        final List<SourceFile> out = new ArrayList<>(sources);
        out.add(new SourceFile(FILE, page.isEmpty() ? SOURCE : SOURCE + LAUNCHER.formatted(page)));
        return out;
    }

    /** The page the app among {@code sources} opens on, its namespace in front, or empty when none writes a page. */
    public static String mainPage(final List<SourceFile> sources) {
        String first = "";
        for (final SourceFile source : sources) {
            final Matcher page = PAGE.matcher(source.text());
            final Matcher namespace = IN_NAMESPACE.matcher(source.text());
            final String prefix = namespace.find() ? namespace.group(1) + "." : "";
            while (page.find()) {
                if (MAIN_PAGE.equals(page.group(1))) {
                    return prefix + page.group(1);
                }
                if (first.isEmpty()) {
                    first = prefix + page.group(1);
                }
            }
        }
        return first;
    }

    /** The library's source, as an app is built with it. */
    public static String source() {
        return SOURCE;
    }
}
