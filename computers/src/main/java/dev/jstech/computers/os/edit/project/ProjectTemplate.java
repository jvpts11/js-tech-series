/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.edit.project;

import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.portable.app.AppFacts;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.blazar.BlazarBuild;
import dev.jstech.computers.sigma.lex.TokenKind;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.jetbrains.annotations.Nullable;

/**
 * What a new project starts as: the shapes a program can have, each with the code that shape begins
 * with, so a player picks one and has something that already builds.
 *
 * <p>Every shape comes in both of the languages the mod ships, Σ# and the smaller Σ, because a studio on a modern
 * machine is where anybody would rather write either of them: the language being an old one is no reason to be
 * handed an empty file and left to it. A language an addon brings shows up in the studio's list with no shapes,
 * until it registers its own. A shape's title and description are read in the player's language; its code, and the
 * words the filters match, are not.
 */
@TextHolder
public enum ProjectTemplate {

    CONSOLE_APP(TextKey.of("jsc.project.console_app", "Console App"), ProjectFile.Kind.CONSOLE,
            TextKey.of("jsc.project.console_app.description",
                    "A program with a Main that runs at the terminal it was started from, prints as it goes, "
                            + "and is gone when it returns."),
            TextKey.of("jsc.project.kind.console", "Console")),
    DESKTOP_APP(TextKey.of("jsc.project.desktop_app", "Desktop App"), ProjectFile.Kind.DESKTOP,
            TextKey.of("jsc.project.desktop_app.description",
                    "A program with its own window, buttons and lists, started from the Start menu or the desktop."),
            TextKey.of("jsc.project.kind.desktop", "Desktop")),
    SCRIPT(TextKey.of("jsc.project.script", "Script"), ProjectFile.Kind.SCRIPT,
            TextKey.of("jsc.project.script.description",
                    "A program that stays up: set up once, called every tick, told when it is stopped. "
                            + "For watching the network and reacting to it."),
            TextKey.of("jsc.project.kind.script", "Script")),
    SERVICE(TextKey.of("jsc.project.service", "Service"), ProjectFile.Kind.SERVICE,
            TextKey.of("jsc.project.service.description",
                    "Runs in the background from boot, with no window; started and stopped from Services."),
            TextKey.of("jsc.project.kind.service", "Service")),
    CLASS_LIBRARY(TextKey.of("jsc.project.class_library", "Class Library"), ProjectFile.Kind.LIBRARY,
            TextKey.of("jsc.project.class_library.description",
                    "Classes shared by other projects. Has no entry point of its own and compiles into theirs."),
            TextKey.of("jsc.project.kind.library", "Library")),
    BLAZAR_WEB_APP(TextKey.of("jsc.project.blazar_web_app", "Blazar Web App"), ProjectFile.Kind.WEB_APP,
            TextKey.of("jsc.project.blazar_web_app.description",
                    "A site this computer serves, made of Σ# components."),
            TextKey.of("jsc.project.kind.web", "Web")),
    BLAZAR_COMPONENT_LIBRARY(TextKey.of("jsc.project.blazar_component_library", "Blazar Component Library"),
            ProjectFile.Kind.LIBRARY,
            TextKey.of("jsc.project.blazar_component_library.description",
                    "Components shared by Blazar sites."),
            CLASS_LIBRARY.kindWord),
    HTTP_SERVICE(TextKey.of("jsc.project.http_service", "HTTP Service"), ProjectFile.Kind.SERVICE,
            TextKey.of("jsc.project.http_service.description",
                    "Answers requests on a port of this computer, with a route for each path. For what other programs "
                            + "and other networks ask."),
            BLAZAR_WEB_APP.kindWord),
    GAME(TextKey.of("jsc.project.game", "Game"), ProjectFile.Kind.DESKTOP,
            TextKey.of("jsc.project.game.description",
                    "A window that draws itself many times a second, with something moving to click and a sound when "
                            + "you hit it."),
            TextKey.of("jsc.project.kind.game", "Game")),
    PHONE_APP(TextKey.of("jsc.project.phone_app", "Phone App"), ProjectFile.Kind.PHONE_APP,
            TextKey.of("jsc.project.phone_app.description",
                    "An app for telephones and tablets, tried here in an emulator, sent to a device over the Wi-Fi, "
                            + "and published to its family's store."),
            TextKey.of("jsc.project.kind.mobile", "Mobile")),
    PACKAGE(TextKey.of("jsc.project.package", "Package"), ProjectFile.Kind.PACKAGE,
            TextKey.of("jsc.project.package.description",
                    "Wraps other projects into one package that the package manager installs, with its icon and "
                            + "shortcuts."),
            TextKey.of("jsc.project.kind.package", "Package")),
    OPERATING_SYSTEM(TextKey.of("jsc.project.operating_system", "Operating System"), ProjectFile.Kind.SYSTEM,
            TextKey.of("jsc.project.operating_system.description",
                    "A system of your own: builds its system image and the files that install it."),
            TextKey.of("jsc.project.kind.system", "System")),
    EMPTY_PROJECT(TextKey.of("jsc.project.empty_project", "Empty Project"), ProjectFile.Kind.EMPTY,
            TextKey.of("jsc.project.empty_project.description",
                    "A project with no files in it. For starting from nothing."),
            null);

    private final TextKey title;
    private final ProjectFile.Kind kind;
    private final TextKey description;
    /* The word the kind filter matches, in English, and shows in the player's language; none for no kind. */
    private final @Nullable TextKey kindWord;

    /* The platforms a program of a computer runs on, and those an app of a telephone does. */
    private static final List<String> COMPUTERS = List.of("Frames", "Linux");
    private static final List<String> TELEPHONES = List.of("Droidix", "qOS", "Frames Pocket");
    /** The platforms the templates here run on, for the filter. */
    public static final List<String> PLATFORMS = Stream.concat(COMPUTERS.stream(), TELEPHONES.stream()).toList();

    /* What the list adds under a shape in the smaller language, which runs where the full one does not. */
    private static final TextKey RUNS_EVERYWHERE = TextKey.of("jsc.project.runs_everywhere",
            "%s Runs on every machine, the earliest included.");
    private static final TextKey CONSOLE_APP_SIGMA = TextKey.of("jsc.project.console_app.description_sigma",
            "A program that starts at its int main, runs at the terminal it was started from, prints as it goes, "
                    + "and is gone when main returns.");
    private static final TextKey DESKTOP_APP_SIGMA = TextKey.of("jsc.project.desktop_app.description_sigma",
            "Starts at its int main and prints at a terminal, as a console app does: this language draws no windows.");
    /* The types a script's starter stands on, in the smaller language and in the full one. */
    private static final Set<String> SCRIPT_BASES = Set.of("Script", "IScript");
    /* Where a Blazar Web App's first page, its entry and a library's first component go. */
    private static final String BLAZAR_FIRST_PAGE = "Pages/Index.blz";
    private static final String BLAZAR_ENTRY = "Site.sgs";
    private static final String BLAZAR_STYLE = "Site.css";
    /* How a new site looks, and where its player begins from. */
    private static final String FIRST_STYLE = """
            body {
                margin: 0;
                background: #f5f5f7;
                color: #1d1d1f;
            }
            .bar {
                background: #1d1d1f;
                color: #ffffff;
                padding: 10px 16px;
                font-size: 18px;
            }
            .card {
                background: #ffffff;
                border: 1px solid #e2e2e7;
                margin: 16px;
                padding: 14px 16px;
            }
            .card h1 {
                font-size: 22px;
                margin: 0 0 8px 0;
            }
            .buy {
                background: #0071e3;
                color: #ffffff;
                border: 1px solid #0071e3;
                padding: 6px 14px;
            }
            """;
    private static final String BLAZAR_FIRST_COMPONENT = "Components/Counter.blz";
    /* The page an app of a telephone opens on. */
    private static final String PHONE_FIRST_PAGE = "MainPage.sgs";

    ProjectTemplate(final TextKey title, final ProjectFile.Kind kind, final TextKey description,
                    final @Nullable TextKey kindWord) {
        this.title = title;
        this.kind = kind;
        this.description = description;
        this.kindWord = kindWord;
    }

    /**
     * One line of the studio's list: a shape, in one of the languages it comes in.
     *
     * @param template the shape of program
     * @param language the language it starts written in
     */
    public record Offer(ProjectTemplate template, LanguageLevel language) {

        /** Every shape in every language, the full language first since it is what most projects are. */
        public static List<Offer> all() {
            final List<Offer> out = new ArrayList<>();
            for (final LanguageLevel language : List.of(LanguageLevel.SIGMA_SHARP, LanguageLevel.SIGMA)) {
                for (final ProjectTemplate template : values()) {
                    /*
                     * A Blazar site is written in Sigma# and HTML, and phones, HTTP and windows are Sigma#'s alone, so
                     * each is offered once, among Sigma#'s.
                     */
                    if (!template.sharpOnly() || language.full()) {
                        out.add(new Offer(template, language));
                    }
                }
            }
            return out;
        }

        public Text title() {
            return this.template.title();
        }

        /**
         * What the list says under the title, which for the smaller language says where it runs. A console program in
         * Σ starts at int main, not at a Main, and says so; a desktop one has no window, which Σ cannot draw.
         */
        public Text description() {
            if (this.language.full()) {
                return this.template.description();
            }
            return RUNS_EVERYWHERE.with(switch (this.template) {
                case CONSOLE_APP -> CONSOLE_APP_SIGMA.text();
                case DESKTOP_APP -> DESKTOP_APP_SIGMA.text();
                default -> this.template.description();
            });
        }

        /** The words the filters match: the language, the platforms, and the kind. */
        public List<String> tags() {
            return this.template.tags(this.language);
        }

        /** The same words as the list shows them, the kind in the player's language. */
        public List<Text> shownTags() {
            return this.template.shownTags(this.language);
        }

        /** The kind as the list shows it, or empty for a shape of no kind. */
        public Text kindText() {
            return this.template.kindWord == null ? Text.EMPTY : this.template.kindWord.text();
        }

        public ProjectFile project(final String projectName) {
            return this.template.project(projectName, this.language);
        }

        public String firstSource(final String projectName) {
            return this.template.firstSource(projectName, this.language);
        }

        public String source(final String projectName) {
            return this.template.source(projectName, this.language);
        }

        public Map<String, String> moreFiles(final String projectName) {
            return this.template.moreFiles(projectName, this.language);
        }
    }

    public Text title() {
        return this.title.text();
    }

    public ProjectFile.Kind kind() {
        return this.kind;
    }

    public Text description() {
        return this.description.text();
    }

    /** The words the filters match: the language, the platforms, and the kind. */
    public List<String> tags(final LanguageLevel language) {
        final List<String> out = new ArrayList<>();
        out.add(language.mark());
        out.addAll(platforms());
        // A Blazar library is a web project too, and is found under Web as the site is.
        if (this == BLAZAR_COMPONENT_LIBRARY) {
            out.add(BLAZAR_WEB_APP.kindWord.english());
        }
        if (this.kindWord != null) {
            out.add(this.kindWord.english());
        }
        return out;
    }

    /** The same words as the list shows them: the language and the platforms are names, the kind a word. */
    public List<Text> shownTags(final LanguageLevel language) {
        final List<Text> out = new ArrayList<>();
        out.add(Text.literal(language.mark()));
        for (final String platform : platforms()) {
            out.add(Text.literal(platform));
        }
        if (this == BLAZAR_COMPONENT_LIBRARY) {
            out.add(BLAZAR_WEB_APP.kindWord.text());
        }
        if (this.kindWord != null) {
            out.add(this.kindWord.text());
        }
        return out;
    }

    /** Whether the template's kind is the one asked for, or anything when nothing was. */
    public boolean isKind(final String kindFilter) {
        return kindFilter == null || kindFilter.isEmpty()
                || this.kindWord != null && this.kindWord.english().equals(kindFilter);
    }

    /** The shape a project of that kind was made from, the Empty Project for a kind no shape makes. */
    public static ProjectTemplate of(final ProjectFile.Kind kind) {
        for (final ProjectTemplate template : values()) {
            if (template.kind == kind) {
                return template;
            }
        }
        return EMPTY_PROJECT;
    }

    /** The kinds the filter steps through, each once, in the order the templates are listed. */
    public static List<TextKey> kindWords() {
        final List<TextKey> out = new ArrayList<>();
        for (final ProjectTemplate template : values()) {
            if (template.kindWord != null && !out.contains(template.kindWord)) {
                out.add(template.kindWord);
            }
        }
        return out;
    }

    /**
     * Whether a name can be a project's name. The starter source uses it as a namespace, a class name and the text
     * of a string literal, so it has to be an identifier: letters, digits and underscores, not starting with a digit,
     * and no reserved word, which a source would not take as a name. Nor the name of the type a script's starter
     * stands on: its class would stand on itself, which no build takes.
     */
    public static boolean isValidProjectName(final String name) {
        if (name == null || name.isEmpty() || !isIdentifierStart(name.charAt(0)) || TokenKind.keyword(name) != null
                || SCRIPT_BASES.contains(name)) {
            return false;
        }
        for (int i = 1; i < name.length(); i++) {
            final char c = name.charAt(i);
            if (!isIdentifierStart(c) && (c < '0' || c > '9')) {
                return false;
            }
        }
        return true;
    }

    private static boolean isIdentifierStart(final char c) {
        return c == '_' || c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z';
    }

    /** The platforms what it builds runs on. */
    public List<String> platforms() {
        return this == PHONE_APP ? TELEPHONES : COMPUTERS;
    }

    /** Whether this shape is a Blazar project, its pages written in components. */
    public boolean blazar() {
        return this == BLAZAR_WEB_APP || this == BLAZAR_COMPONENT_LIBRARY;
    }

    /** Whether the smaller language has nothing to write this shape with. */
    public boolean sharpOnly() {
        return this.blazar() || this == PHONE_APP || this == HTTP_SERVICE || this == GAME;
    }

    /**
     * The part of Virtual Studio this shape comes in ({@link ProgramParts}): a studio set up without it does not offer
     * the shape. The Empty Project is the studio's own and comes with it.
     */
    public String workload() {
        return switch (this) {
            case CONSOLE_APP, DESKTOP_APP, SERVICE, CLASS_LIBRARY, PACKAGE, OPERATING_SYSTEM -> ProgramParts.SIGMA;
            case SCRIPT -> ProgramParts.JOBS;
            case BLAZAR_WEB_APP, BLAZAR_COMPONENT_LIBRARY -> ProgramParts.BLAZAR;
            case HTTP_SERVICE -> ProgramParts.HTTP;
            case PHONE_APP -> ProgramParts.PHONES;
            case GAME -> ProgramParts.GAMES;
            case EMPTY_PROJECT -> "";
        };
    }

    /** The name of the first source a project of this template starts with, or empty for none. */
    public String firstSource(final String projectName, final LanguageLevel language) {
        if (this.inParts(language)) {
            return SystemPartsTemplate.FIRST;
        }
        if (this == BLAZAR_WEB_APP) {
            return BLAZAR_FIRST_PAGE;
        }
        if (this == BLAZAR_COMPONENT_LIBRARY) {
            return BLAZAR_FIRST_COMPONENT;
        }
        if (this == PHONE_APP) {
            return PHONE_FIRST_PAGE;
        }
        return this == EMPTY_PROJECT || this == PACKAGE ? "" : projectName + "." + language.sourceExtension();
    }

    /**
     * The project file a new project of this template starts as, built for the oldest machine its language
     * runs on, so that a Σ project is one a Vintage computer can run until somebody decides otherwise.
     */
    public ProjectFile project(final String projectName, final LanguageLevel language) {
        final String first = firstSource(projectName, language);
        final List<String> sources = new ArrayList<>();
        if (!first.isEmpty()) {
            sources.add(first);
        }
        // A system written in Σ lists every source of its parts.
        for (final String path : this.moreFiles(projectName, language).keySet()) {
            if (LanguageLevel.ofSource(path) != null || this.blazar() && BlazarBuild.isServed(path)) {
                sources.add(path);
            }
        }
        // A Blazar project names Blazar, which reads its components and hands the site to Sigma#.
        final String languageId = this.blazar() ? BlazarBuild.LANGUAGE : language.id();
        return new ProjectFile(projectName, this.kind, languageId, sources, List.of(),
                this.kind.buildsAProgram() ? ProjectFile.defaultEntry(projectName) : "",
                Isas.oldestFor(language).id());
    }

    /**
     * The code the first source starts with: a program of the shape that already builds, named after
     * the project so the type is not a name the language has taken.
     */
    public String source(final String projectName, final LanguageLevel language) {
        if (this.inParts(language)) {
            return SystemPartsTemplate.files(projectName).get(SystemPartsTemplate.FIRST);
        }
        return language.full() ? sharpSource(projectName) : sigmaSource(projectName);
    }

    /**
     * The files a new project starts with beside its first source, by their paths inside its folder: a system
     * written in Σ is built of parts, each in a folder of its own (computers/docs/design/player-systems.md).
     */
    public Map<String, String> moreFiles(final String projectName, final LanguageLevel language) {
        if (this == BLAZAR_WEB_APP) {
            // The site's entry, which serves it on the port it is given as a service, or on 80, and how it looks.
            final Map<String, String> site = new LinkedHashMap<>();
            site.put(BLAZAR_ENTRY, BlazarBuild.TEMPLATE_ENTRY.formatted(projectName));
            site.put(BLAZAR_STYLE, FIRST_STYLE);
            return site;
        }
        if (this == PHONE_APP) {
            // What the app says it is: its title, its version, its icon.
            return Map.of(AppFacts.FILE, AppFacts.fresh(projectName, "").write());
        }
        if (!this.inParts(language)) {
            return Map.of();
        }
        final Map<String, String> files = new LinkedHashMap<>(SystemPartsTemplate.files(projectName));
        files.remove(SystemPartsTemplate.FIRST);
        return files;
    }

    /* Whether a project of this template is a system built of parts: one written in Σ. */
    private boolean inParts(final LanguageLevel language) {
        return this == OPERATING_SYSTEM && language == LanguageLevel.SIGMA;
    }

    private String sharpSource(final String projectName) {
        return switch (this) {
            case CONSOLE_APP -> """
                    using System.IO.*;

                    namespace %s;

                    class %s {
                        static void Main() {
                            Console.PrintLine("Hello from %s");
                        }
                    }
                    """.formatted(projectName, projectName, projectName);
            case DESKTOP_APP -> """
                    using System.*;
                    using System.UI.*;

                    namespace %s;

                    class %s : IScript {
                        public void OnInit() {
                            Window window = new Window("%s", 200, 120);
                            Column column = new Column();
                            column.Add(new Label("Hello from %s"));
                            window.Content = column;
                            window.Show();
                        }

                        public void OnTick() {
                        }

                        public void OnDestroy() {
                        }
                    }
                    """.formatted(projectName, projectName, projectName, projectName);
            case SERVICE -> """
                    using System.*;
                    using System.IO.*;

                    namespace %s;

                    class %s : IScript {
                        public void OnInit() {
                            Console.PrintLine("%s is running");
                        }

                        public void OnTick() {
                        }

                        public void OnDestroy() {
                        }
                    }
                    """.formatted(projectName, projectName, projectName);
            case OPERATING_SYSTEM -> """
                    using System.OS.*;

                    namespace %s;

                    class %s : ISystem {
                        public string Name => "%s";
                        public string Version => "1.0";
                        public string Author => "";
                        public Era Era => Era.Standard;
                        public Isa Isa => Isa.X86_64;
                        public int MemoryMb => 64;
                        public Kernel Kernel => Kernel.Of("linux");

                        public void OnBoot() {
                            Boot.Line("Starting %s...");
                            Boot.Done();
                        }

                        public void OnTick() {
                        }

                        public void OnInput(InputEvent e) {
                        }

                        public void OnShutdown() {
                        }
                    }
                    """.formatted(projectName, projectName, projectName, projectName);
            case SCRIPT -> """
                    using System.*;
                    using System.IO.*;

                    namespace %s;

                    class %s : IScript {
                        public void OnInit() {
                            Console.PrintLine("%s is up");
                        }

                        public void OnTick() {
                        }

                        public void OnDestroy() {
                        }
                    }
                    """.formatted(projectName, projectName, projectName);
            case CLASS_LIBRARY -> """
                    namespace %s;

                    public class %s {
                        public static int Answer() {
                            return 42;
                        }
                    }
                    """.formatted(projectName, projectName);
            case BLAZAR_WEB_APP -> """
                    @page "/"
                    <title>%s</title>
                    <link rel="stylesheet" href="/Site.css">
                    <div class="bar">%s</div>
                    <div class="card">
                        <h1>Welcome</h1>
                        <p>The network holds @Network.Stock().Count kinds of item.</p>
                        <p>Visits: @visits</p>
                        <button class="buy" @onclick="Visit">Visit</button>
                    </div>
                    @code {
                        int visits = 0;
                        void Visit() { visits++; }
                    }
                    """.formatted(projectName, projectName);
            case BLAZAR_COMPONENT_LIBRARY -> """
                    <p>Count: @Start</p>
                    <button @onclick="Up">Up</button>
                    @code {
                        public int Start = 0;
                        void Up() { Start++; }
                    }
                    """;
            case PHONE_APP -> """
                    using Phone.*;

                    namespace %s;

                    class MainPage : Page {
                        int taps = 0;

                        override void Build(Screen s) {
                            s.Title("%s");
                            s.Row("Taps", taps + "");
                            s.Button("Tap me", Tap);
                        }

                        void Tap() {
                            taps++;
                            Rebuild();
                        }
                    }
                    """.formatted(projectName, projectName);
            case HTTP_SERVICE -> """
                    using System.*;
                    using System.IO.*;
                    using System.Network.*;

                    namespace %s;

                    class %s : IScript {
                        HttpServer server;

                        public void OnInit() {
                            // Any browser of the network opens http://<this computer>:8080/hello/you
                            server = Http.Serve(8080);
                            server.Get("/hello/{name}", Hello);
                            Console.PrintLine("%s answers on port 8080");
                        }

                        void Hello(HttpRequest request) {
                            request.Respond(200, "Hello, " + request.Param("name"));
                        }

                        public void OnTick() {
                        }

                        public void OnDestroy() {
                        }
                    }
                    """.formatted(projectName, projectName, projectName);
            case GAME -> """
                    using System.*;
                    using System.UI.*;

                    namespace %s;

                    class %s : IScript {
                        Canvas field = new Canvas(200, 120);
                        int x = 20;
                        int y = 40;
                        int stepX = 3;
                        int stepY = 2;
                        int points = 0;

                        public void OnInit() {
                            field.OnClick += Hit;
                            Window window = new Window("%s", 220, 150);
                            window.Content = field;
                            window.Show();
                        }

                        // Click the ball before it gets away.
                        void Hit() {
                            if (field.ClickX >= x - 2 && field.ClickX < x + 12 && field.ClickY >= y - 2
                                    && field.ClickY < y + 12) {
                                points++;
                                Sound.Beep(880, 60);
                            }
                        }

                        public void OnTick() {
                            x = x + stepX;
                            y = y + stepY;
                            if (x < 0 || x > 190) { stepX = 0 - stepX; }
                            if (y < 14 || y > 110) { stepY = 0 - stepY; }
                            field.Clear(15);
                            field.DrawText("Hits: " + points, 4, 4, 0);
                            field.FillRect(x, y, 10, 10, 5);
                        }

                        public void OnDestroy() {
                        }
                    }
                    """.formatted(projectName, projectName, projectName);
            case EMPTY_PROJECT, PACKAGE -> "";
        };
    }

    /*
     * The same shapes in the smaller language, written as C (computers/docs/SIGMA.md): functions at the top of the
     * file, the library brought in with use, and a program that stays up writing on_init and on_tick, which the
     * machine calls. It prints the way the languages of those machines printed, with printf and a line break written
     * into the format.
     */
    private String sigmaSource(final String projectName) {
        return switch (this) {
            case CONSOLE_APP, DESKTOP_APP -> """
                    use standard;

                    int main(void) {
                        printf("Hello from %s\\n");
                        return 0;
                    }
                    """.formatted(projectName);
            case SCRIPT -> """
                    use standard;

                    void on_init(void) {
                        printf("%s is up\\n");
                    }

                    void on_tick(void) {
                    }
                    """.formatted(projectName);
            case SERVICE -> """
                    use standard;

                    void on_init(void) {
                        printf("%s is running\\n");
                    }

                    void on_tick(void) {
                    }
                    """.formatted(projectName);
            case OPERATING_SYSTEM -> """
                    use standard;

                    int main(void) {
                        Boot.Line("Starting %s...");
                        Boot.Done();
                        return 0;
                    }
                    """.formatted(projectName);
            case CLASS_LIBRARY -> """
                    int answer(void) {
                        return 42;
                    }
                    """;
            // Those of Sigma# alone are never offered in the smaller language.
            case EMPTY_PROJECT, PACKAGE, BLAZAR_WEB_APP, BLAZAR_COMPONENT_LIBRARY, PHONE_APP, HTTP_SERVICE,
                    GAME -> "";
        };
    }
}
