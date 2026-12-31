/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.sem;

import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaVersions;
import dev.jstech.computers.sigma.parse.CParser;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The calls written with no type in front of them, the way the languages of the old machines wrote theirs:
 * {@code printf}, and the old names for what the library already does.
 *
 * <p>One table, and everything that has to know them reads it: the checker, the editors that offer them, the
 * strip under an editor's list that prices them, and the manual that lists them. Each says its name, the ways it
 * is written, what it is written down as, the languages that have it and the version it came in.
 *
 * <p>None of them is anything new while a program runs. Each comes down to a call the library already has, the
 * one a player would have written the long way, and the listing is the one the long way gives, to the byte. A
 * method or a variable of the program's own under the same name is the program's, and is what gets called.
 */
public final class BareFunctions {

    /**
     * How a call of one of them comes down to the long way of writing it.
     *
     * <p>The long way is always a single call or a single value of the library, which is what lets a listing come
     * out the same: nothing is added around it, and the values the player wrote are handed over as they were.
     */
    public enum Shape {
        /** The library's own call, handed the same values: {@code puts(s)} is {@code Console.PrintLine(s)}. */
        SAME_VALUES,
        /** A call on the first value, handed the rest: {@code strstr(h, n)} is {@code h.IndexOf(n)}. */
        ON_THE_FIRST,
        /** A call on the first value, handed one fixed value: {@code rewind(f)} is {@code f.Seek(0)}. */
        ON_THE_FIRST_FIXED,
        /**
         * A call on the last value, handed the ones before it, as C puts the file last: {@code fputs(s, f)} is
         * {@code f.Write(s)}.
         */
        ON_THE_LAST,
        /** A value read off the first: {@code strlen(s)} is {@code s.Length}. */
        READ_OFF_THE_FIRST,
        /**
         * The library's own call, handed the same values and then one fixed value: {@code rand()} is
         * {@code Random.Next(32768)}, and {@code atoi(s)} is {@code Convert.ToInt(s, 0)}.
         */
        FIXED_VALUE,
        /** A format read while the program is compiled, its text handed to the console: {@code printf}. */
        PRINTED,
        /** The same format, with the text as the value instead of printed: {@code sprintf}. */
        FORMATTED,
        /**
         * A format of one hole read while the program is compiled, and the library's read of one value into the
         * variable handed with it: {@code scanf("%d", out n)} is {@code Console.Scan(out n)}.
         */
        SCANNED,
        /**
         * A format read while the program is compiled, its text written to the file handed first:
         * {@code fprintf(f, "%d\n", n)} is {@code f.Write(} the text {@code )}.
         */
        FILE_PRINTED,
        /** scanf's one value, read from the file handed first: {@code fscanf(f, "%d", out n)} is {@code f.Scan(out n)}. */
        FILE_SCANNED,
        /** The text handed second, given to the variable handed first: {@code strcpy(out d, s)} is {@code d = s}. */
        COPIED_INTO,
        /**
         * The text handed second, joined onto what the variable handed first holds: {@code strcat(ref d, s)} is
         * {@code d = d + s}.
         */
        JOINED_ONTO,
        /**
         * The new Σ's sprintf: the format read while the program is compiled, as printf's, and the text it comes to
         * written into the characters handed first: {@code sprintf(buf, "%d", n)} is
         * {@code Memory.WriteText(buf,} the text {@code )}.
         */
        FORMATTED_INTO,
        /**
         * The network's stock written into an array of the player's own struct, by the names of its fields:
         * {@code bus_items(list, 64)} fills each one's {@code name} and {@code amount}.
         */
        STOCK_INTO
    }

    /**
     * One way of writing a call of it, as the manual and the editors show it.
     *
     * @param takes the values it takes, in order, each its type and its name ({@code "int n"}); {@code "..."}
     *              closes a list that goes on
     * @param gives the type of what it gives back
     */
    public record Form(List<String> takes, String gives) {

        public Form {
            takes = List.copyOf(takes);
        }

        /** The types of the values it takes, in order, leaving out a list that goes on and the out of a place. */
        public List<String> types() {
            final List<String> types = new ArrayList<>(this.takes.size());
            for (final String value : this.takes) {
                if (!MORE.equals(value)) {
                    final String type = value.startsWith(OUT) ? value.substring(OUT.length()) : value;
                    types.add(type.substring(0, type.indexOf(' ')));
                }
            }
            return types;
        }

        /** Whether the value at {@code index} is a place the call fills in, handed with out. */
        public boolean outward(final int index) {
            return this.takes.get(index).startsWith(OUT);
        }

        /** The name of the value at {@code index}, which a message about that value calls it by. */
        public String nameOf(final int index) {
            final String value = this.takes.get(index);
            return value.substring(value.lastIndexOf(' ') + 1);
        }

        /** The form written out under {@code name}: {@code abs(int n) : int}. */
        public String written(final String name) {
            return name + "(" + String.join(", ", this.takes) + ") : " + this.gives;
        }
    }

    /**
     * One of them.
     *
     * @param name      what it is called, which is how a program writes it
     * @param forms     the ways it is written, each checked as a version of one method
     * @param shape     how a call of it comes down to the long way
     * @param owner     the type of the library the long way is on
     * @param member    the call or the value of that type the long way names
     * @param fixed     the value the long way is handed, for {@link Shape#FIXED_VALUE}, and nothing otherwise
     * @param since     the version of the language it came in
     * @param languages the languages that have it
     */
    public record Function(String name, List<Form> forms, Shape shape, String owner, String member, int fixed,
                           int since, Set<LanguageLevel> languages) {

        public Function {
            forms = List.copyOf(forms);
            languages = Set.copyOf(languages);
        }

        /** Whether a program in {@code level} can call it at all, whatever version it is held to. */
        public boolean in(final LanguageLevel level) {
            return this.languages.contains(level);
        }
    }

    /** What closes a list of values that goes on. */
    public static final String MORE = "...";
    /** What a place the call fills in is written with. */
    private static final String OUT = "out ";
    /** Where the long way of a formatting call lives, which is text joined up and nothing called. */
    private static final String JOINED_TEXT = "string";
    /** The type the character tests and changes are asked of. */
    private static final String CHARACTER = "char";
    /** A file a program opened, which the calls on files are made on. */
    private static final String FILE = "FILE";
    /** The file a call on files is handed. */
    private static final String FILE_VALUE = "FILE f";
    /** What an old program's rand gives back is under this, as it was on the machines it comes from. */
    private static final int RAND_LIMIT = 32768;
    private static final Set<LanguageLevel> BOTH = Set.of(LanguageLevel.SIGMA, LanguageLevel.SIGMA_SHARP);
    /** The version the old names came in; printf came with the languages themselves. */
    private static final int OLD_NAMES = 2;
    /** The version pointers came in, and C's calls of raw memory with them. */
    private static final int POINTERS = 3;
    /** The version the namespaces of the other mods came in, and the names that find a block of theirs. */
    private static final int EXTERNALS = 3;
    /** What the calls of raw memory hand back: an address that says nothing of what lies there. */
    private static final String VOID_POINTER = "void*";

    private static final Map<String, Function> TABLE = new LinkedHashMap<>();
    /** The new Σ's own, by name, each in place of the shared one of that name. */
    private static final Map<String, Function> C_TABLE = new LinkedHashMap<>();
    /** The new Σ's text: characters in memory up to a zero. */
    private static final String CHAR_POINTER = "char*";

    static {
        add(new Function("printf", List.of(form("void", "string format", MORE)), Shape.PRINTED, "Console", "Print",
                0, SigmaVersions.FIRST, BOTH));
        add(new Function("sprintf", List.of(form("string", "string format", MORE)), Shape.FORMATTED, JOINED_TEXT,
                "", 0, OLD_NAMES, BOTH));
        same("puts", "Console", "PrintLine", form("void", "string text"));
        same("putchar", "Console", "Print", form("void", "char c"));
        same("gets", "Console", "ReadLine", form("string"));
        same("getchar", "Console", "Read", form("int"));
        add(new Function("scanf", List.of(form("int", "string format", MORE)), Shape.SCANNED, "Console", "Scan", 0,
                OLD_NAMES, BOTH));
        same("exit", "Program", "Exit", form("void", "int status"));
        same("abs", "Math", "Abs", form("int", "int n"), form("double", "double x"));
        same("sqrt", "Math", "Sqrt", form("double", "double x"));
        same("pow", "Math", "Pow", form("double", "double x", "double y"));
        same("floor", "Math", "Floor", form("double", "double x"));
        same("ceil", "Math", "Ceil", form("double", "double x"));
        for (final String[] one : new String[][] {{"sin", "Sin"}, {"cos", "Cos"}, {"tan", "Tan"}, {"asin", "Asin"},
                {"acos", "Acos"}, {"atan", "Atan"}, {"exp", "Exp"}, {"log", "Log"}, {"log10", "Log10"}}) {
            same(one[0], "Math", one[1], form("double", "double x"));
        }
        same("atan2", "Math", "Atan2", form("double", "double y", "double x"));
        // The console of conio.h: a key as it is pressed, and the glass as a grid counted from one.
        same("getch", "Console", "ReadKey", form("int"));
        same("kbhit", "Console", "HasKey", form("bool"));
        same("clrscr", "Console", "Clear", form("void"));
        same("gotoxy", "Console", "GotoXY", form("void", "int x", "int y"));
        same("textcolor", "Console", "TextColor", form("void", "int color"));
        same("textbackground", "Console", "TextBackground", form("void", "int color"));
        same("min", "Math", "Min", form("int", "int a", "int b"), form("double", "double a", "double b"));
        same("max", "Math", "Max", form("int", "int a", "int b"), form("double", "double a", "double b"));
        // Text that is not a number is 0, as it was: the value handed to fall back on.
        add(new Function("atoi", List.of(form("int", "string text")), Shape.FIXED_VALUE, "Convert", "ToInt", 0,
                OLD_NAMES, BOTH));
        same("atof", "Convert", "ToDouble", form("double", "string text"));
        same("itoa", "Convert", "ToString", form("string", "int value"), form("string", "int value", "int base"));
        same("srand", "Random", "Seed", form("void", "long seed"));
        add(new Function("rand", List.of(form("int")), Shape.FIXED_VALUE, "Random", "Next", RAND_LIMIT,
                OLD_NAMES, BOTH));
        add(new Function("strlen", List.of(form("int", "string text")), Shape.READ_OFF_THE_FIRST, "string",
                "Length", 0, OLD_NAMES, BOTH));
        add(new Function("strstr", List.of(form("int", "string haystack", "string needle")), Shape.ON_THE_FIRST,
                "string", "IndexOf", 0, OLD_NAMES, BOTH));
        same("strcmp", "string", "Compare", form("int", "string a", "string b"));
        // Files, as C's stdio works them, each one call on the file the program opened or on File.
        same("fopen", "File", "Open", form(FILE, "string path", "string mode"));
        first("fclose", "Close", form("void", FILE_VALUE));
        last("fgets", "ReadLine", form("bool", "out string line", FILE_VALUE));
        last("fputs", "Write", form("void", "string text", FILE_VALUE));
        add(new Function("fprintf", List.of(form("void", FILE_VALUE, "string format", MORE)), Shape.FILE_PRINTED,
                FILE, "Write", 0, OLD_NAMES, BOTH));
        add(new Function("fscanf", List.of(form("int", FILE_VALUE, "string format", MORE)), Shape.FILE_SCANNED,
                FILE, "Scan", 0, OLD_NAMES, BOTH));
        first("fgetc", "Read", form("int", FILE_VALUE));
        last("fputc", "Write", form("void", "char c", FILE_VALUE));
        add(new Function("feof", List.of(form("bool", FILE_VALUE)), Shape.READ_OFF_THE_FIRST, FILE, "AtEnd", 0,
                OLD_NAMES, BOTH));
        add(new Function("rewind", List.of(form("void", FILE_VALUE)), Shape.ON_THE_FIRST_FIXED, FILE, "Seek", 0,
                OLD_NAMES, BOTH));
        first("fseek", "Seek", form("void", FILE_VALUE, "int position"));
        add(new Function("ftell", List.of(form("int", FILE_VALUE)), Shape.READ_OFF_THE_FIRST, FILE, "Position", 0,
                OLD_NAMES, BOTH));
        same("remove", "File", "Delete", form("bool", "string path"));
        same("rename", "File", "Move", form("bool", "string from", "string to"));
        // In C's order, the place first: out for one that is only written, ref for one that is read first.
        add(new Function("strcpy", List.of(form("string", "out string dest", "string src")), Shape.COPIED_INTO,
                JOINED_TEXT, "", 0, OLD_NAMES, BOTH));
        add(new Function("strcat", List.of(form("string", "ref string dest", "string src")), Shape.JOINED_ONTO,
                JOINED_TEXT, "", 0, OLD_NAMES, BOTH));
        same("toupper", CHARACTER, "ToUpper", form("char", "char c"));
        same("tolower", CHARACTER, "ToLower", form("char", "char c"));
        same("isdigit", CHARACTER, "IsDigit", form("bool", "char c"));
        same("isalpha", CHARACTER, "IsLetter", form("bool", "char c"));
        same("isspace", CHARACTER, "IsWhiteSpace", form("bool", "char c"));
        // A bus of the network by its name, as its window and the IQL name it.
        same("bus", "Bus", "Named", form("Bus", "string name"));
        // A Redstone Interface of the machine by the name it answers to, as its window and the IQL name it.
        same("redstone", "Redstone", "Named", form("Redstone", "string name"));
        // The blocks for Create: a Rotational Interface and Scanner and a watched train of the machine, an uplink of
        // its network, each by the name it answers to.
        forCreate("rotation", "Rotation");
        forCreate("scanner", "Scanner");
        forCreate("train", "Train");
        forCreate("uplink", "Uplink");
        // A Crafting Interface and a Crafting Input Router of the crafting network, by the names their windows give.
        same("craftInterface", "CraftInterface", "Named", form("CraftInterface", "string name"));
        same("craftRouter", "CraftRouter", "Named", form("CraftRouter", "string name"));
        // Raw memory under C's names, each the call of Memory it always was, its values in C's order.
        memory("malloc", "Alloc", form(VOID_POINTER, "long size"));
        memory("calloc", "AllocZeroed", form(VOID_POINTER, "long count", "long size"));
        memory("realloc", "Resize", form(VOID_POINTER, "void* block", "long size"));
        memory("free", "Free", form("void", "void* block"));
        memory("memcpy", "Copy", form("void", "void* dest", "void* src", "long size"));
        memory("memset", "Fill", form("void", "void* block", "int value", "long size"));
        memory("memcmp", "Compare", form("int", "void* a", "void* b", "long size"));
        // The new Σ's text, characters in memory: the calls that write it write there (computers/docs/SIGMA.md).
        sigma("strcpy", "TextCopy", Shape.SAME_VALUES, form(CHAR_POINTER, "char* dest", "char* src"));
        sigma("strncpy", "TextCopyN", Shape.SAME_VALUES, form(CHAR_POINTER, "char* dest", "char* src", "int n"));
        sigma("strcat", "TextJoin", Shape.SAME_VALUES, form(CHAR_POINTER, "char* dest", "char* src"));
        sigma("strlen", "TextLength", Shape.SAME_VALUES, form("int", "char* s"));
        sigma("strstr", "TextFind", Shape.SAME_VALUES, form(CHAR_POINTER, "char* haystack", "char* needle"));
        sigma("sprintf", "WriteText", Shape.FORMATTED_INTO, form("int", "char* dest", "string format", MORE));
        sigma("bus_items", "PutStock", Shape.STOCK_INTO, form("int", "void* list", "int most"));
        sigma("fgets", "ReadLineInto", Shape.SAME_VALUES, form(CHAR_POINTER, "char* s", "int n", FILE_VALUE));
        sigma(CParser.COPY_TEXT, "CopyText", Shape.SAME_VALUES,
                form("void", "char* into", "string text", "long room"));
        // Why the last call of the library that answered no did so, as C's strerror(errno) says it.
        C_TABLE.put("last_error", new Function("last_error", List.of(form("string")), Shape.SAME_VALUES, "Program",
                "LastError", 0, SigmaVersions.FIRST, Set.of(LanguageLevel.SIGMA)));
        // The machine's hardware, which the parts of a system of the player's own reach with use kernel.
        kernel("inb", "In", form("int", "int port"));
        kernel("outb", "Out", form("void", "int port", "int value"));
        kernel("tty_push", "TtyPush", form("void", "char c"));
        kernel("mem_kb", "MemoryKb", form("long"));
        kernel("disk_mb", "DiskMb", form("long"));
        kernel("disk_label", "DiskLabel", form("string"));
        kernel("net_name", "NetName", form("string"));
        kernel("task_count", "TaskCount", form("int"));
        kernel("task_pid", "TaskPid", form("int", "int i"));
        kernel("spawn", "Spawn", form("int", "string path"));
        kernel("focus", "Focus", form("void", "int pid"));
        kernel("sys", "Syscall", form("int", "int n", "int a", "int b", "int c"));
        kernel("boot_progress", "BootProgress", form("void", "int percent"));
        kernel("boot_done", "BootDone", form("void"));
    }

    /* One of the kernel library's, a call of the machine's hardware. */
    private static void kernel(final String name, final String member, final Form form) {
        C_TABLE.put(name, new Function(name, List.of(form), Shape.SAME_VALUES, "Hardware", member, 0,
                SigmaVersions.FIRST, Set.of(LanguageLevel.SIGMA)));
    }

    private BareFunctions() {
    }

    /** The one of them called {@code name}, or null when none is. */
    public static Function named(final String name) {
        return TABLE.get(name);
    }

    /** Every one of them, in the order the manual lists them. */
    public static List<Function> all() {
        return List.copyOf(TABLE.values());
    }

    /** Those whose names begin with {@code prefix}, ignoring case, in the order the manual lists them. */
    public static List<Function> startingWith(final String prefix) {
        final List<Function> found = new ArrayList<>();
        for (final Function function : TABLE.values()) {
            if (function.name().regionMatches(true, 0, prefix, 0, prefix.length())) {
                found.add(function);
            }
        }
        return found;
    }

    private static void same(final String name, final String owner, final String member, final Form... forms) {
        add(new Function(name, List.of(forms), Shape.SAME_VALUES, owner, member, 0, OLD_NAMES, BOTH));
    }

    /** One that finds a block for Create by its name, which came with the types those blocks are. */
    private static void forCreate(final String name, final String type) {
        add(new Function(name, List.of(form(type, "string name")), Shape.SAME_VALUES, type, "Named", 0, EXTERNALS,
                BOTH));
    }

    /** One that is a call on the file handed first. */
    private static void first(final String name, final String member, final Form form) {
        add(new Function(name, List.of(form), Shape.ON_THE_FIRST, FILE, member, 0, OLD_NAMES, BOTH));
    }

    /** One that is a call on the file handed last. */
    private static void last(final String name, final String member, final Form form) {
        add(new Function(name, List.of(form), Shape.ON_THE_LAST, FILE, member, 0, OLD_NAMES, BOTH));
    }

    /** One of the calls of raw memory, which came with pointers. */
    private static void memory(final String name, final String member, final Form form) {
        add(new Function(name, List.of(form), Shape.SAME_VALUES, "Memory", member, 0, POINTERS, BOTH));
    }

    /*
     * One the new Σ has its own way, in place of the one of that name the old Σ and Σ# share: text in the new Σ is
     * characters in memory, so a call that writes text writes it there.
     */
    private static void sigma(final String name, final String member, final Shape shape, final Form form) {
        C_TABLE.put(name, new Function(name, List.of(form), shape, "Memory", member, 0, SigmaVersions.FIRST,
                Set.of(LanguageLevel.SIGMA)));
    }

    private static void add(final Function function) {
        TABLE.put(function.name(), function);
    }

    /**
     * The one of them called {@code name} in that language: the new Σ's own where it has one, else the one the
     * languages share; null when none is.
     */
    public static Function named(final String name, final LanguageLevel level) {
        final Function own = level == LanguageLevel.SIGMA ? C_TABLE.get(name) : null;
        return own != null ? own : TABLE.get(name);
    }

    /** The new Σ's own one called {@code name}, or null when it has none of its own. */
    public static Function ownOf(final String name) {
        return C_TABLE.get(name);
    }

    /**
     * The new Σ's own ones whose names begin with {@code prefix}, ignoring case, leaving out those only the compiler
     * writes.
     */
    public static List<Function> ownStartingWith(final String prefix) {
        final List<Function> found = new ArrayList<>();
        for (final Function function : C_TABLE.values()) {
            if (!function.name().startsWith("__")
                    && function.name().regionMatches(true, 0, prefix, 0, prefix.length())) {
                found.add(function);
            }
        }
        return found;
    }

    private static Form form(final String gives, final String... takes) {
        return new Form(List.of(takes), gives);
    }
}
