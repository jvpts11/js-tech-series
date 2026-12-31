/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.system;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The types of the language's library and of the machine a program runs on, declared once: what the compiler lets a
 * program write and what an editor offers.
 *
 * <p>Only declarations live here, with nothing of the runtime or the world in them, so the compiler and the editors
 * read them with no machine anywhere; what answers each call is bound to it elsewhere. The language's own core (text,
 * the two collections, the delegates and the entry point) is declared by the compiler itself.
 */
public final class SystemApi {

    private static final String IO = "System.IO";
    /** The namespace of the third version's work on text: building it, matching it, and reading what it holds. */
    public static final String TEXT = "System.Text";
    private static final String UTILS = "System.Utils";
    private static final String EXECUTION = "System.Execution";
    private static final String THREADING = "System.Threading";
    private static final String MACHINE = "System.Machine";
    private static final String NETWORK = "System.Network";
    /** The namespaces of the other mods a program reaches, each only with its mod installed. */
    public static final String EXTERNAL_CREATE = "External.Create";
    public static final String EXTERNAL_CC = "External.ComputerCraft";
    public static final String EXTERNAL_AE2 = "External.AE2";
    public static final String EXTERNAL_RS = "External.RefinedStorage";
    /** The namespace of the third version's flying of J's Core's moving structures. */
    public static final String NAVIGATION = "System.Navigation";
    /** The namespace of the third version's Teracoin: the wallets, the chain, the miner and the pools. */
    public static final String TERACOIN = "System.Teracoin";
    /** The namespace an operating system or a desktop a player writes is made with. */
    public static final String OS = "System.OS";
    /** The namespace the parts of a system of the player's own reach the machine's hardware through, in the new Σ. */
    public static final String KERNEL = "Kernel";
    /** The namespace of the phone library an app is made with, and of what a telephone answers it. */
    public static final String PHONE = "Phone";
    /** The eras a system names, by the words a program writes them with. */
    public static final List<String> ERAS = List.of("Vintage", "Legacy", "Transition", "Standard", "Advanced", "Exa");
    /** The instruction sets a system names, by the words a program writes them with. */
    public static final List<String> ISAS = List.of("IA16", "IA32", "X86_64", "M68K", "PowerPC", "ARM64", "ARM32",
            "ARMv9", "SPARCv7", "SPARCv8", "SPARCv9", "IA64");
    /** The keys of a keyboard that write nothing, by the words a system names them with, and the code each sends. */
    public static final List<KeyName> KEYS = List.of(new KeyName("Space", 32), new KeyName("Escape", 256),
            new KeyName("Enter", 257), new KeyName("Tab", 258), new KeyName("Backspace", 259),
            new KeyName("Insert", 260), new KeyName("Delete", 261), new KeyName("Right", 262),
            new KeyName("Left", 263), new KeyName("Down", 264), new KeyName("Up", 265), new KeyName("PageUp", 266),
            new KeyName("PageDown", 267), new KeyName("Home", 268), new KeyName("End", 269), new KeyName("F1", 290),
            new KeyName("F2", 291), new KeyName("F3", 292), new KeyName("F4", 293), new KeyName("F5", 294),
            new KeyName("F6", 295), new KeyName("F7", 296), new KeyName("F8", 297), new KeyName("F9", 298),
            new KeyName("F10", 299), new KeyName("F11", 300), new KeyName("F12", 301));
    /** The colours ConsoleColor names, in C#'s order, and what the glass calls each. */
    public static final List<ColourName> COLOURS = List.of(new ColourName("Black", "black"),
            new ColourName("DarkBlue", "blue"), new ColourName("DarkGreen", "green"), new ColourName("DarkCyan", "cyan"),
            new ColourName("DarkRed", "red"), new ColourName("DarkMagenta", "magenta"),
            new ColourName("DarkYellow", "brown"), new ColourName("Gray", "lightgray"),
            new ColourName("DarkGray", "darkgray"), new ColourName("Blue", "lightblue"),
            new ColourName("Green", "lightgreen"), new ColourName("Cyan", "lightcyan"),
            new ColourName("Red", "lightred"), new ColourName("Magenta", "lightmagenta"),
            new ColourName("Yellow", "yellow"), new ColourName("White", "white"));
    /** What a system's OnOutOfMemory answers to refuse the memory asked for, and to go down instead. */
    public static final int MEMORY_REFUSE = -1;
    public static final int MEMORY_GO_DOWN = 0;
    private static final String OPERATIONS = "System.Operations";
    private static final String UI = "System.UI";
    private static final String SOUND = "System.Sound";

    private static final String VOID = "void";
    /** An address that says nothing of what lies there, which the calls of raw memory take and give. */
    private static final String VOID_POINTER = "void*";
    /** The new Σ's text: the address of characters in memory, ended by a zero. */
    private static final String CHAR_POINTER = "char*";
    private static final String INT = "int";
    private static final String LONG = "long";
    private static final String FLOAT = "float";
    private static final String DOUBLE = "double";
    private static final String BOOL = "bool";
    private static final String STRING = "string";
    private static final String OBJECT = "object";
    private static final String STRINGS = "List<string>";
    private static final String ROWS = "List<Map<string, object>>";
    private static final String PARAMETERS = "Map<string, object>";
    private static final String IQL_CONNECTION = "IqlConnection";
    private static final String WIDGET = "Widget";
    /** Whether a widget's words are in letters all as wide as each other, as a terminal's are. */
    private static final String MONOSPACED = "Monospaced";
    /** A file a program opened, named as C names it. */
    private static final String OPEN_FILE = "FILE";
    private static final String STRING_BUILDER = "StringBuilder";
    private static final String JSON_VALUE = "JsonValue";
    private static final String HTTP = "Http";
    private static final String HTTP_SERVER = "HttpServer";
    private static final String HTTP_REQUEST = "HttpRequest";
    private static final String HTTP_RESPONSE = "HttpResponse";
    private static final String HTTP_HANDLER = "Action<HttpRequest>";
    /** The rows of a table of text, each a list of its fields. */
    private static final String TABLE_OF_TEXT = "List<List<string>>";
    /** What a pattern costs: nothing beyond its call but the characters of the text it reads, a block at a time. */
    private static final CallCost PATTERN = CallCost.perBlock(0, SigmaCosts.READ_PER_BLOCK);

    /* What Scan can read into, which has to match what the reader of a typed or stored line can produce. */
    private static final List<String> SCAN_KINDS = List.of(INT, LONG, DOUBLE, STRING, "char");

    /* Writing a file and closing one it was opened to write cost the same, a block at a time. */
    private static final CallCost FILE_WRITE = CallCost.perBlock(SigmaCosts.WRITE, SigmaCosts.WRITE_PER_BLOCK);

    /*
     * The members whose value never changes, "Owner.Name": the eras and instruction sets a system names, and the calls
     * that declare its kernel. A property written with an arrow may hold only values made of these and of what is
     * written out. Filled while the types below are declared, so it comes before them.
     */
    private static final Set<String> KNOWN = new HashSet<>();

    private static final List<TypeSpec> TYPES = List.of(math(), convert(), console(), consoleColor(), program(),
            process(), processMessage(), thread(), gpu(), time(), calendar(), stopwatch(), random(), openFile(),
            file(), fileEvent(), path(), directory(), stringBuilder(), regex(), json(), jsonValue(), csv(), hash(),
            base64(), uri(), cpuInfo(), diskInfo(), osInfo(), processInfo(), computer(), supplyInfo(), upsInfo(),
            power(), thermal(), wireless(), diskHealth(), settings(), sensorReading(), sensors(), radioInfo(),
            heardSignal(), signals(), holdingInfo(), serverInfo(), stockInfo(), network(), stockEvent(),
            networkEvent(), eventLog(), channel(), channelMessage(), port(), connection(),
            portMessage(), datagram(), http(), httpServer(), httpRequest(), httpResponse(), navigation(), wallet(),
            chain(),
            miner(), pool(), subscription(), remoteComputer(),
            iqlResult(), iql(), iqlConnection(), workStat(), mainframe(), top500Entry(), supercomputers(), askResult(),
            operationInfo(), operations(),
            ccComputer(),
            ccPeripheral(), gatewayMessage(), gateway(), widget(), window(), box("Row"), box("Column"), label(),
            button(), textBox(), checkBox(), progressBar(), listBox(), canvas(), messageBox(), textArea(),
            ranged("NumberBox"), ranged("Slider"), choices("RadioGroup"), choices("ComboBox"), tabView(),
            groupBox(), scrollView(), table(), treeView(), menuBar(), toolBar(), contextMenu(), statusBar(), image(),
            chart(), textGrid(),
            logView(), fileDialog("OpenFileDialog"), fileDialog("SaveFileDialog"), itemSlot(), itemPicker(),
            operationView(), componentAction(), genericComponent(), sound(), speaker(), bus(), busItem(), redstone(),
            rotation(), scanner(), train(), uplink(), present(EXTERNAL_CREATE, "Create"),
            present(EXTERNAL_CC, "ComputerCraft"),
            storageNetwork(EXTERNAL_AE2, "MeNetwork", "MeStack", "CraftJob", true),
            storedStack(EXTERNAL_AE2, "MeStack"), meCpu(), craftJob(EXTERNAL_AE2, "CraftJob"),
            storageNetwork(EXTERNAL_RS, "RsNetwork", "RsStack", "RsCraftJob", false),
            storedStack(EXTERNAL_RS, "RsStack"), craftJob(EXTERNAL_RS, "RsCraftJob"),
            craftInterface(), craftRouter(), era(), isa(), kernel(), inputEvent(), keys(), screen(), input(),
            processes(), disk(), memory(), services(), device(), drivers(), boot(), panic(), desktop(), hardware(),
            handset(), veinInfo(), photoInfo());

    private static final Map<String, TypeSpec> BY_TYPE = new HashMap<>();
    /** Every way of writing a call, under its owner and name, so a lookup does not walk the whole system. */
    private static final Map<String, List<IMemberSpec>> BY_NAME = new HashMap<>();

    static {
        for (final TypeSpec type : TYPES) {
            BY_TYPE.put(type.name(), type);
            for (final IMemberSpec member : type.members()) {
                BY_NAME.computeIfAbsent(type.name() + "." + member.id().name(), key -> new ArrayList<>()).add(member);
            }
        }
        BY_NAME.replaceAll((key, ways) -> List.copyOf(ways));
    }

    private SystemApi() {
    }

    /** Every type, in the order it was declared. */
    public static List<TypeSpec> types() {
        return TYPES;
    }

    /** The type of that name, or null when the system declares none. */
    public static TypeSpec type(final String name) {
        return BY_TYPE.get(name);
    }

    /** Every way of writing the call {@code owner.name}, in the order they were declared; empty when there is none. */
    public static List<IMemberSpec> members(final String owner, final String name) {
        return BY_NAME.getOrDefault(owner + "." + name, List.of());
    }

    /**
     * Whether {@code owner.name} is a value that never changes, or a call that makes one from such values: what a
     * property written with an arrow may be made of.
     */
    public static boolean isKnown(final String owner, final String name) {
        return KNOWN.contains(owner + "." + name);
    }

    /** The call {@code owner.name} that takes exactly {@code parameters}, or null when the system has no such call. */
    public static IMemberSpec member(final String owner, final String name, final List<String> parameters) {
        for (final IMemberSpec member : members(owner, name)) {
            if (member.id().parameters().equals(parameters)) {
                return member;
            }
        }
        return null;
    }

    private static TypeSpec math() {
        final Members math = new Members("Math");
        math.pure(INT, "Abs", INT);
        math.pure(DOUBLE, "Abs", DOUBLE);
        math.pure(INT, "Min", INT, INT);
        math.pure(DOUBLE, "Min", DOUBLE, DOUBLE);
        math.pure(INT, "Max", INT, INT);
        math.pure(DOUBLE, "Max", DOUBLE, DOUBLE);
        math.pure(INT, "Clamp", INT, INT, INT);
        math.pure(DOUBLE, "Clamp", DOUBLE, DOUBLE, DOUBLE);
        math.pure(DOUBLE, "Floor", DOUBLE);
        math.pure(DOUBLE, "Ceil", DOUBLE);
        math.pure(DOUBLE, "Round", DOUBLE);
        math.pure(DOUBLE, "Sqrt", DOUBLE);
        math.pure(DOUBLE, "Pow", DOUBLE, DOUBLE);
        // Angles are in radians, as every language of these has them.
        for (final String one : List.of("Sin", "Cos", "Tan", "Asin", "Acos", "Atan", "Exp", "Log", "Log10")) {
            math.pure(DOUBLE, one, DOUBLE);
        }
        math.pure(DOUBLE, "Atan2", DOUBLE, DOUBLE);
        math.knownOnType(DOUBLE, "PI");
        math.knownOnType(DOUBLE, "E");
        return new TypeSpec(UTILS, "Math", math.members);
    }

    private static TypeSpec convert() {
        final Members convert = new Members("Convert");
        convert.pure(INT, "ToInt", STRING);
        convert.pure(LONG, "ToLong", STRING);
        convert.pure(FLOAT, "ToFloat", STRING);
        convert.pure(DOUBLE, "ToDouble", STRING);
        convert.pure(BOOL, "ToBool", STRING);
        convert.pure(STRING, "ToString", OBJECT);
        // The second version's: a whole number in any base from 2 to 36, and text read with a value to fall back on.
        convert.pure(STRING, "ToString", INT, INT);
        convert.pure(INT, "ToInt", STRING, INT);
        /*
         * The Try forms answer whether the text was a value and hand the value out sideways, for a program that would
         * rather ask again than stop on a line somebody mistyped.
         */
        convert.pure(BOOL, "TryInt", STRING, "out " + INT);
        convert.pure(BOOL, "TryLong", STRING, "out " + LONG);
        convert.pure(BOOL, "TryDouble", STRING, "out " + DOUBLE);
        convert.pure(BOOL, "TryBool", STRING, "out " + BOOL);
        return new TypeSpec(UTILS, "Convert", convert.members);
    }

    private static TypeSpec console() {
        final Members console = new Members("Console");
        console.onType(VOID, "Print", MemberKind.PROCESS, CallCost.FREE, STRING);
        console.onType(VOID, "Print", MemberKind.PROCESS, CallCost.FREE, "char");
        console.onType(VOID, "PrintLine", MemberKind.PROCESS, CallCost.FREE, STRING);
        console.onType(VOID, "Clear", MemberKind.PROCESS, CallCost.FREE);
        /*
         * Reading waits: a program that asks for a line stops until one is typed at the terminal it is in front of.
         * HasLine asks without waiting, for a program that has other things to do meanwhile.
         */
        console.onType(STRING, "ReadLine", MemberKind.PROCESS, CallCost.FREE);
        console.onType(BOOL, "HasLine", MemberKind.PROCESS, CallCost.FREE);
        /*
         * Less than a line, as the second version reads it: the next character typed, the line break at its end
         * included, as C's getchar; and the next value typed, of the kind of the variable it goes into, as C's scanf,
         * answering 1 when there was one and 0 when what was typed was not one. What is left of the line waits.
         */
        console.onType(INT, "Read", MemberKind.PROCESS, CallCost.FREE);
        for (final String kind : SCAN_KINDS) {
            console.onType(INT, "Scan", MemberKind.PROCESS, CallCost.FREE, "out " + kind);
        }
        /*
         * The same wait, with the line read as a value: a program asking for a number gets one, and a line that is
         * not one stops the program with the text it could not read, as Convert would.
         */
        console.onType(INT, "ReadInt", MemberKind.PROCESS, CallCost.FREE);
        console.onType(LONG, "ReadLong", MemberKind.PROCESS, CallCost.FREE);
        console.onType(DOUBLE, "ReadDouble", MemberKind.PROCESS, CallCost.FREE);
        console.onType(BOOL, "ReadBool", MemberKind.PROCESS, CallCost.FREE);
        /*
         * A key at a time, as it is pressed: a letter by its own code, any other by the number Keys has for it. Asking
         * for one is what has the terminal send them instead of making up a line.
         */
        console.onType(INT, "ReadKey", MemberKind.PROCESS, CallCost.FREE);
        console.onType(BOOL, "HasKey", MemberKind.PROCESS, CallCost.FREE);
        console.valueOnType(BOOL, "KeyAvailable", MemberKind.PROCESS, CallCost.FREE);
        /*
         * The glass as a grid of letters the program writes where it likes: the first of these calls gives the program
         * the glass whole until it ends. GotoXY, TextColor and TextBackground are the same as the old consoles had
         * them, counted from one and coloured by number.
         */
        console.onType(VOID, "SetCursorPosition", MemberKind.PROCESS, CallCost.FREE, INT, INT);
        console.valueOnType(INT, "CursorLeft", MemberKind.PROCESS, CallCost.FREE);
        console.valueOnType(INT, "CursorTop", MemberKind.PROCESS, CallCost.FREE);
        console.valueOnType(INT, "WindowWidth", MemberKind.PROCESS, CallCost.FREE);
        console.valueOnType(INT, "WindowHeight", MemberKind.PROCESS, CallCost.FREE);
        console.setOnType(BOOL, "CursorVisible");
        console.setOnType(STRING, "ForegroundColor");
        console.setOnType(STRING, "BackgroundColor");
        console.onType(VOID, "ResetColor", MemberKind.PROCESS, CallCost.FREE);
        console.onType(VOID, "GotoXY", MemberKind.PROCESS, CallCost.FREE, INT, INT);
        console.onType(VOID, "TextColor", MemberKind.PROCESS, CallCost.FREE, INT);
        console.onType(VOID, "TextBackground", MemberKind.PROCESS, CallCost.FREE, INT);
        return new TypeSpec(IO, "Console", console.members);
    }

    /** The sixteen colours of a console by the names C# has for them, each the text its two colours are set to. */
    private static TypeSpec consoleColor() {
        final Members colour = new Members("ConsoleColor");
        for (final ColourName one : COLOURS) {
            colour.knownOnType(STRING, one.name());
        }
        return new TypeSpec(IO, "ConsoleColor", colour.members);
    }

    /**
     * The program itself, as a thing it can speak about. A program that says what it is called is listed by that name
     * on the machine's process list; one that does not is listed by the runtime. What a program says about itself
     * costs nothing; starting another one is dear, since a whole process is made.
     */
    private static TypeSpec program() {
        final Members program = new Members("Program");
        program.onType(VOID, "SetName", MemberKind.PROCESS, CallCost.FREE, STRING);
        program.valueOnType(STRING, "Name", MemberKind.PROCESS, CallCost.FREE);
        program.valueOnType(STRINGS, "Args", MemberKind.PROCESS, CallCost.FREE);
        program.onType(VOID, "Exit", MemberKind.PROCESS, CallCost.FREE, INT);
        // Why the last call of the library that answered no did so: how the new Σ, with no exceptions, learns why.
        program.onType(STRING, "LastError", MemberKind.PROCESS, CallCost.FREE);
        program.valueOnType(LONG, "DroppedEvents", MemberKind.PROCESS, CallCost.FREE);
        program.onType("Process", "Start", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        program.onType("Process", "Start", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRINGS);
        program.onType("Process", "Start", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRINGS,
                STRING);
        program.valueOnType("Process", "Current", MemberKind.PROCESS, CallCost.FREE);
        /*
         * A line at this machine's own prompt, run to the end, and what it printed. It is the same thing a remote
         * computer is asked for, asked of the machine the program is standing on instead, and priced as a program
         * started and waited for.
         */
        program.onType(STRINGS, "Shell", MemberKind.WORLD, CallCost.perRow(SigmaCosts.SUBMIT), STRING);
        program.onType(VOID, "OnMessage", MemberKind.PROCESS, CallCost.FREE, "Action<ProcessMessage>");
        return new TypeSpec(EXECUTION, "Program", program.members);
    }

    /**
     * Another program on the same machine, as the one that started it holds it: a number, a name, and the machine's
     * word on how it is getting on. Reading its output or its exit code is asking the machine, which is why they cost
     * what a look at the machine costs.
     */
    private static TypeSpec process() {
        final Members process = new Members("Process");
        process.valueOnObject(INT, "Id", MemberKind.PROCESS, CallCost.FREE);
        process.valueOnObject(STRING, "Name", MemberKind.PROCESS, CallCost.FREE);
        process.valueOnObject(STRING, "Host", MemberKind.PROCESS, CallCost.FREE);
        process.valueOnObject(BOOL, "Running", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        process.valueOnObject(INT, "ExitCode", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        process.onObject(VOID, "Wait", MemberKind.PROCESS, CallCost.FREE);
        process.onObject(BOOL, "Wait", MemberKind.PROCESS, CallCost.FREE, LONG);
        process.onObject(VOID, "Kill", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK));
        process.onObject(STRINGS, "Output", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ));
        process.onType(BOOL, "Send", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), INT, STRING);
        return new TypeSpec(EXECUTION, "Process", process.members);
    }

    /** A line another program sent this one: who sent it, what it said, and when. */
    private static TypeSpec processMessage() {
        final Members message = new Members("ProcessMessage");
        message.recordValue(INT, "From");
        message.recordValue(STRING, "Text");
        message.recordValue(LONG, "Tick");
        return new TypeSpec(EXECUTION, "ProcessMessage", message.members);
    }

    /**
     * More than one thing at once inside one program.
     *
     * <p>A thread runs a body of its own beside the rest of the program, taking turns with it a few instructions at a
     * time, over the same memory. Nothing runs at the same instant, so a single expression is never torn; a run of
     * them can be, which is what {@code lock} is for.
     */
    private static TypeSpec thread() {
        final Members thread = new Members("Thread");
        thread.onType("Thread", "Start", MemberKind.PROCESS, CallCost.of(SigmaCosts.THREAD_START), "Action");
        thread.valueOnType("Thread", "Current", MemberKind.PROCESS, CallCost.FREE);
        thread.onType(VOID, "Sleep", MemberKind.PROCESS, CallCost.FREE, LONG);
        thread.onType(VOID, "Yield", MemberKind.PROCESS, CallCost.FREE);
        thread.valueOnObject(INT, "Id", MemberKind.PROCESS, CallCost.FREE);
        thread.valueOnObject(BOOL, "Running", MemberKind.PROCESS, CallCost.FREE);
        thread.onObject(VOID, "Join", MemberKind.PROCESS, CallCost.FREE);
        thread.onObject(BOOL, "Join", MemberKind.PROCESS, CallCost.FREE, LONG);
        thread.onObject(VOID, "Stop", MemberKind.PROCESS, CallCost.FREE);
        return new TypeSpec(THREADING, "Thread", thread.members);
    }

    /**
     * The same few lines over very many cells, on the machine's graphics card: a function handed the number of its
     * cell, called for every one of them out of what the card can do and not the processor. What runs there only
     * computes, over the program's own memory; what the machine, the network and the screen answer is asked outside.
     */
    private static TypeSpec gpu() {
        final Members gpu = new Members("Gpu");
        gpu.valueOnType(BOOL, "Available", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        gpu.valueOnType(STRING, "Name", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        gpu.valueOnType(STRING, "Api", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        gpu.valueOnType(INT, "Cores", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        gpu.onType(VOID, "Run", MemberKind.PROCESS, CallCost.of(SigmaCosts.THREAD_START), INT, "Action<int>");
        gpu.onType("Thread", "Start", MemberKind.PROCESS, CallCost.of(SigmaCosts.THREAD_START), INT, "Action<int>");
        return new TypeSpec(THREADING, "Gpu", gpu.members);
    }

    /**
     * The world's clock, which the program's own process reads from its machine for nothing, and the one sum on it that
     * needs no machine at all.
     */
    private static TypeSpec time() {
        final Members time = new Members("Time");
        time.valueOnType(LONG, "Tick", MemberKind.PROCESS, CallCost.FREE);
        time.valueOnType(LONG, "DayTime", MemberKind.PROCESS, CallCost.FREE);
        time.valueOnType(LONG, "Day", MemberKind.PROCESS, CallCost.FREE);
        time.pure(LONG, "Ticks", INT);
        return new TypeSpec(UTILS, "Time", time.members);
    }

    /**
     * The world's calendar, as J's Core reads it where the machine stands: the hour and minute the clock shows, the
     * day, the week and the day of the week, the season and its day, and the year, each counted from nought.
     */
    private static TypeSpec calendar() {
        final Members calendar = new Members("Calendar");
        for (final String reading : List.of("Hour", "Minute", "DayOfWeek", "DayOfSeason")) {
            calendar.valueOnType(INT, reading, MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        }
        for (final String reading : List.of("Day", "Week", "Year")) {
            calendar.valueOnType(LONG, reading, MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        }
        calendar.valueOnType(STRING, "Season", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        return new TypeSpec(UTILS, "Calendar", calendar.members);
    }

    /**
     * A stretch of the program's own running, timed from Start: the ticks gone by and the credits the program spent
     * since, which it reads of itself for nothing.
     */
    private static TypeSpec stopwatch() {
        final Members watch = new Members("Stopwatch");
        watch.onType("Stopwatch", "Start", MemberKind.PROCESS, CallCost.FREE);
        watch.valueOnObject(LONG, "Ticks", MemberKind.PROCESS, CallCost.FREE);
        watch.valueOnObject(LONG, "Credits", MemberKind.PROCESS, CallCost.FREE);
        watch.onObject("Stopwatch", "Restart", MemberKind.PROCESS, CallCost.FREE);
        return new TypeSpec(UTILS, "Stopwatch", watch.members);
    }

    /** Chance, drawn from the program's own sequence, which a program may start again from a number of its choosing. */
    private static TypeSpec random() {
        final Members random = new Members("Random");
        random.onType(INT, "Next", MemberKind.PROCESS, CallCost.FREE, INT);
        random.onType(DOUBLE, "NextDouble", MemberKind.PROCESS, CallCost.FREE);
        random.onType(VOID, "Seed", MemberKind.PROCESS, CallCost.FREE, LONG);
        return new TypeSpec(UTILS, "Random", random.members);
    }

    /**
     * The machine's own drives, reached with the paths the shell uses.
     *
     * <p>Writing can fail without the program being wrong: a disk fills up. So the writes answer whether they happened
     * rather than stopping the program, and reading something that is not there is asked for with the try form. Asking
     * whether something is there is cheap; reading costs a read, and writing twice that, because a write is a thing the
     * machine cannot take back. Both grow with how much they move, a block at a time, so a large file costs more than a
     * small one.
     */
    private static TypeSpec file() {
        final Members file = new Members("File");
        final CallCost read = CallCost.perBlock(SigmaCosts.READ, SigmaCosts.READ_PER_BLOCK);
        file.onType(BOOL, "Exists", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), STRING);
        file.onType(STRING, "Read", MemberKind.WORLD, read, STRING);
        file.onType(BOOL, "TryRead", MemberKind.WORLD, read, STRING, "out " + STRING);
        file.onType(BOOL, "Write", MemberKind.WORLD, FILE_WRITE, STRING, STRING);
        file.onType(BOOL, "Append", MemberKind.WORLD, FILE_WRITE, STRING, STRING);
        file.onType(BOOL, "Delete", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING);
        file.onType(BOOL, "MkDir", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING);
        file.onType(STRINGS, "List", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ), STRING);
        /*
         * The second version's: a file opened to be worked on a piece at a time, as C's fopen opens one, which costs
         * the read of what it holds; and a file moved or renamed, as C's rename does.
         */
        file.onType(OPEN_FILE, "Open", MemberKind.WORLD, read, STRING, STRING);
        file.onType(BOOL, "Move", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING, STRING);
        /*
         * The third version's: a file's size and the tick it last changed, each a glance at what the disk keeps of
         * it, and being told when it changes, which costs nothing to ask, as a watch on the network does not.
         */
        file.onType(LONG, "Size", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        file.onType(LONG, "Changed", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        file.onType("Subscription", "Watch", MemberKind.PROCESS, CallCost.FREE, STRING, "Action<FileEvent>");
        return new TypeSpec(IO, "File", file.members);
    }

    /**
     * Paths written as the system writes them, taken apart and put together: the language's own, with nothing of the
     * machine, so a path is split the same on any system by the separators it was written with.
     */
    private static TypeSpec path() {
        final Members path = new Members("Path");
        path.pure(STRING, "Combine", STRING, STRING);
        path.pure(STRING, "FileName", STRING);
        path.pure(STRING, "Extension", STRING);
        path.pure(STRING, "Folder", STRING);
        return new TypeSpec(IO, "Path", path.members);
    }

    /** The machine's folders: whether one is there, making and removing one, and what one holds. */
    private static TypeSpec directory() {
        final Members directory = new Members("Directory");
        directory.onType(BOOL, "Exists", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), STRING);
        directory.onType(BOOL, "Make", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING);
        directory.onType(BOOL, "Delete", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING);
        directory.onType(STRINGS, "Files", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ), STRING);
        directory.onType(STRINGS, "Folders", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ), STRING);
        return new TypeSpec(IO, "Directory", directory.members);
    }

    /*
     * System.Text (computers/docs/design/sigma.md): building a text a piece at a time, matching it with a pattern,
     * and reading the tables, trees and codes texts carry. All of it is the program's own work, which costs what its
     * instructions cost, except a pattern, which is priced by how much of the text it reads.
     */

    private static TypeSpec stringBuilder() {
        final Members builder = new Members(STRING_BUILDER);
        builder.made();
        builder.pureOnObject(STRING_BUILDER, "Append", STRING);
        builder.pureOnObject(STRING_BUILDER, "AppendLine", STRING);
        builder.pureOnObject(STRING_BUILDER, "Clear");
        builder.pureOnObject(STRING, "ToString");
        builder.valueOnObject(INT, "Length", MemberKind.PROCESS, CallCost.FREE);
        return new TypeSpec(TEXT, STRING_BUILDER, builder.members);
    }

    /** A pattern over a text, priced by the characters it reads, which a pattern can read many times over. */
    private static TypeSpec regex() {
        final Members regex = new Members("Regex");
        regex.onType(BOOL, "IsMatch", MemberKind.PROCESS, PATTERN, STRING, STRING);
        regex.onType(STRINGS, "Match", MemberKind.PROCESS, PATTERN, STRING, STRING);
        regex.onType(STRINGS, "Matches", MemberKind.PROCESS, PATTERN, STRING, STRING);
        regex.onType(STRING, "Replace", MemberKind.PROCESS, PATTERN, STRING, STRING, STRING);
        regex.onType(STRINGS, "Split", MemberKind.PROCESS, PATTERN, STRING, STRING);
        return new TypeSpec(TEXT, "Regex", regex.members);
    }

    /** JSON read into a tree of values, each read with its indexer: {@code doc["items"][0]["name"]}. */
    private static TypeSpec json() {
        final Members json = new Members("Json");
        json.pure(JSON_VALUE, "Parse", STRING);
        // Any value written as JSON: a list as an array, an object's fields as an object, text quoted.
        json.pure(STRING, "Stringify", OBJECT);
        return new TypeSpec(TEXT, "Json", json.members);
    }

    private static TypeSpec jsonValue() {
        final Members value = new Members(JSON_VALUE);
        value.pureOnObject(JSON_VALUE, "Get", STRING);
        value.pureOnObject(JSON_VALUE, "At", INT);
        value.pureOnObject(BOOL, "Has", STRING);
        value.pureOnObject(STRINGS, "Keys");
        value.pureOnObject(STRING, "AsString");
        value.pureOnObject(DOUBLE, "AsNumber");
        value.pureOnObject(BOOL, "AsBool");
        value.valueOnObject(STRING, "Kind", MemberKind.PROCESS, CallCost.FREE);
        value.valueOnObject(INT, "Count", MemberKind.PROCESS, CallCost.FREE);
        return new TypeSpec(TEXT, JSON_VALUE, value.members);
    }

    /** CSV read into rows of fields, and rows written back out, quoted where a field needs it. */
    private static TypeSpec csv() {
        final Members csv = new Members("Csv");
        csv.pure(TABLE_OF_TEXT, "Parse", STRING);
        csv.pure(STRING, "Write", TABLE_OF_TEXT);
        return new TypeSpec(TEXT, "Csv", csv.members);
    }

    /** A text's fingerprint: SHA-256 written in hexadecimal, and CRC-32 as a number. */
    private static TypeSpec hash() {
        final Members hash = new Members("Hash");
        hash.pure(STRING, "Sha256", STRING);
        hash.pure(LONG, "Crc32", STRING);
        return new TypeSpec(TEXT, "Hash", hash.members);
    }

    /** A text written in Base64 and read back, by its bytes in UTF-8. */
    private static TypeSpec base64() {
        final Members base64 = new Members("Base64");
        base64.pure(STRING, "Encode", STRING);
        base64.pure(STRING, "Decode", STRING);
        return new TypeSpec(TEXT, "Base64", base64.members);
    }

    /** A text percent-coded for a URL or a form and read back, by its bytes in UTF-8, as browsers send it. */
    private static TypeSpec uri() {
        final Members uri = new Members("Uri");
        uri.pure(STRING, "EscapeDataString", STRING);
        uri.pure(STRING, "UnescapeDataString", STRING);
        return new TypeSpec(TEXT, "Uri", uri.members);
    }

    /** A watched file that changed: its path, and the tick it changed in now and before, -1 for a file not there. */
    private static TypeSpec fileEvent() {
        final Members event = new Members("FileEvent");
        event.recordValue(STRING, "Path");
        event.recordValue(LONG, "Changed");
        event.recordValue(LONG, "Previous");
        return new TypeSpec(IO, "FileEvent", event.members);
    }

    /**
     * A file a program opened, as C's FILE is: what it holds, kept with the program while it works on it a line, a
     * value or a character at a time, and where it is up to in it, counted in characters. Working on it is the
     * program's own and costs nothing; what was written reaches the disk when the file is closed, which costs the
     * write, or when the program ends with it still open.
     */
    private static TypeSpec openFile() {
        final Members open = new Members(OPEN_FILE);
        open.onObject(VOID, "Close", MemberKind.WORLD, FILE_WRITE);
        open.onObject(BOOL, "ReadLine", MemberKind.PROCESS, CallCost.FREE, "out " + STRING);
        open.onObject(INT, "Read", MemberKind.PROCESS, CallCost.FREE);
        for (final String kind : SCAN_KINDS) {
            open.onObject(INT, "Scan", MemberKind.PROCESS, CallCost.FREE, "out " + kind);
        }
        open.onObject(VOID, "Write", MemberKind.PROCESS, CallCost.FREE, STRING);
        open.onObject(VOID, "Write", MemberKind.PROCESS, CallCost.FREE, "char");
        open.onObject(VOID, "Seek", MemberKind.PROCESS, CallCost.FREE, INT);
        open.valueOnObject(INT, "Position", MemberKind.PROCESS, CallCost.FREE);
        open.valueOnObject(BOOL, "AtEnd", MemberKind.PROCESS, CallCost.FREE);
        return new TypeSpec(IO, OPEN_FILE, open.members);
    }

    /*
     * The little records the machine answers with. They are pictures taken when they were asked for, not live views: a
     * program holds what it was told, and asks again when it wants to know again.
     */

    private static TypeSpec cpuInfo() {
        final Members cpu = new Members("CpuInfo");
        cpu.recordValue(INT, "Mhz");
        cpu.recordValue(INT, "Cores");
        cpu.recordValue(STRING, "Era");
        cpu.recordValue(STRING, "Architecture");
        return new TypeSpec(MACHINE, "CpuInfo", cpu.members);
    }

    private static TypeSpec diskInfo() {
        final Members disk = new Members("DiskInfo");
        disk.recordValue(STRING, "Mount");
        disk.recordValue(LONG, "UsedMb");
        disk.recordValue(LONG, "CapacityMb");
        return new TypeSpec(MACHINE, "DiskInfo", disk.members);
    }

    private static TypeSpec osInfo() {
        final Members os = new Members("OsInfo");
        os.recordValue(STRING, "Id");
        os.recordValue(STRING, "Name");
        return new TypeSpec(MACHINE, "OsInfo", os.members);
    }

    private static TypeSpec processInfo() {
        final Members process = new Members("ProcessInfo");
        process.recordValue(INT, "Id");
        process.recordValue(STRING, "Name");
        process.recordValue(STRING, "State");
        process.recordValue(LONG, "HeldBytes");
        return new TypeSpec(MACHINE, "ProcessInfo", process.members);
    }

    /**
     * The machine the program is running on. What it is costs a glance; what it holds has to be gathered, because the
     * answer is a list the machine has to walk to build.
     */
    private static TypeSpec computer() {
        final Members computer = new Members("Computer");
        computer.valueOnType(STRING, "Name", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        computer.valueOnType("CpuInfo", "Cpu", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        computer.valueOnType("OsInfo", "Os", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        computer.valueOnType(INT, "RamMb", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        computer.valueOnType(INT, "FreeRamMb", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        computer.valueOnType(BOOL, "Online", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        computer.onType("List<DiskInfo>", "Disks", MemberKind.WORLD, CallCost.of(SigmaCosts.GATHER));
        computer.onType(STRINGS, "Programs", MemberKind.WORLD, CallCost.of(SigmaCosts.GATHER));
        computer.onType("List<ProcessInfo>", "Processes", MemberKind.WORLD, CallCost.of(SigmaCosts.GATHER));
        return new TypeSpec(MACHINE, "Computer", computer.members);
    }

    /*
     * How the machine is fed, how hot it runs and how it reaches its network by air, each a glance at what it already
     * knows of itself (computers/docs/design/power.md, temperature.md, wireless.md).
     */

    private static TypeSpec supplyInfo() {
        final Members supply = new Members("SupplyInfo");
        supply.recordValue(STRING, "Name");
        supply.recordValue(INT, "RatingWatts");
        supply.recordValue(INT, "Units");
        supply.recordValue(INT, "UnitsFailed");
        supply.recordValue(BOOL, "Degraded");
        supply.recordValue(BOOL, "Failed");
        return new TypeSpec(MACHINE, "SupplyInfo", supply.members);
    }

    private static TypeSpec upsInfo() {
        final Members ups = new Members("UpsInfo");
        ups.recordValue(STRING, "Name");
        ups.recordValue(BOOL, "OnBattery");
        ups.recordValue(BOOL, "Bypass");
        ups.recordValue(INT, "ChargePercent");
        ups.recordValue(LONG, "MinutesLeft");
        return new TypeSpec(MACHINE, "UpsInfo", ups.members);
    }

    /** What the machine takes from the line now, the supply that feeds it, and the UPS that carries it, or null. */
    private static TypeSpec power() {
        final Members power = new Members("Power");
        power.valueOnType(INT, "DrawWatts", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        power.valueOnType("SupplyInfo", "Supply", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        power.valueOnType("UpsInfo", "Ups", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        return new TypeSpec(MACHINE, "Power", power.members);
    }

    /** The machine's heat: how hot it is, what its parts make and its cooling takes, and the clock it is left. */
    private static TypeSpec thermal() {
        final Members thermal = new Members("Thermal");
        thermal.valueOnType(BOOL, "Known", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        for (final String reading : List.of("Celsius", "AmbientCelsius", "HeatWatts", "BudgetWatts", "ClockPercent",
                "LastTripCelsius")) {
            thermal.valueOnType(INT, reading, MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        }
        thermal.valueOnType(BOOL, "Throttled", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        return new TypeSpec(MACHINE, "Thermal", thermal.members);
    }

    /** How the machine is on its network by Wi-Fi: its card, the access point it joined and how fast it carries. */
    private static TypeSpec wireless() {
        final Members wireless = new Members("Wireless");
        wireless.valueOnType(BOOL, "Joined", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        wireless.valueOnType(STRING, "AccessPoint", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        wireless.valueOnType(STRING, "Standard", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        wireless.valueOnType(INT, "Speed", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        wireless.valueOnType(INT, "Signal", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        return new TypeSpec(MACHINE, "Wireless", wireless.members);
    }

    /**
     * The health of the machine's drives, each as its Defrag reads it: one by its letter, or null when no disk is
     * there, and every one, which the machine walks its drives to gather.
     */
    private static TypeSpec diskHealth() {
        final Members disk = new Members("DiskHealth");
        disk.onType("DiskHealth", "Of", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        disk.onType("List<DiskHealth>", "All", MemberKind.WORLD, CallCost.of(SigmaCosts.GATHER));
        disk.recordValue(STRING, "Drive");
        disk.recordValue(BOOL, "Dead");
        disk.recordValue(INT, "DamagePercent");
        disk.recordValue(INT, "BadSectorsPercent");
        disk.recordValue(LONG, "CorruptedItems");
        disk.recordValue(LONG, "LastDefragTick");
        return new TypeSpec(MACHINE, "DiskHealth", disk.members);
    }

    /**
     * The program's own settings, kept under its name in the file its system keeps them in: Frames' registry, an INI
     * file, ~/.config or /etc, the Library's Preferences. Reading one reads that file; changing one writes it.
     */
    private static TypeSpec settings() {
        final Members settings = new Members("Settings");
        settings.onType(STRING, "Get", MemberKind.WORLD, CallCost.of(SigmaCosts.READ), STRING, STRING);
        settings.onType(BOOL, "Set", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING, STRING);
        settings.onType(BOOL, "Remove", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING);
        settings.onType(STRINGS, "Names", MemberKind.WORLD, CallCost.of(SigmaCosts.READ));
        settings.valueOnType(STRING, "Path", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        return new TypeSpec(MACHINE, "Settings", settings.members);
    }

    /**
     * J's Core's sensors joined to the machine: each stands in front of the lens of a Redstone Interface linked to it,
     * and is read by that interface's name; null for a name no interface answers to, none for one facing no sensor.
     */
    private static TypeSpec sensors() {
        final Members sensors = new Members("Sensors");
        sensors.onType("List<SensorReading>", "Read", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        sensors.onType(STRINGS, "Names", MemberKind.WORLD, CallCost.of(SigmaCosts.GATHER));
        return new TypeSpec(MACHINE, "Sensors", sensors.members);
    }

    private static TypeSpec sensorReading() {
        final Members reading = new Members("SensorReading");
        reading.recordValue(STRING, "Name");
        reading.recordValue(DOUBLE, "Value");
        reading.recordValue(DOUBLE, "Least");
        reading.recordValue(DOUBLE, "Most");
        reading.recordValue(STRING, "Unit");
        return new TypeSpec(MACHINE, "SensorReading", reading.members);
    }

    /**
     * J's Core's signals by frequency: a radio in front of the lens of a linked Redstone Interface, read by that
     * interface's name, a transmitter sent through by setting the interface to emit, and every frequency heard where
     * the machine stands.
     */
    private static TypeSpec signals() {
        final Members signals = new Members("Signals");
        signals.onType("RadioInfo", "Radio", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        signals.onType(BOOL, "Send", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING, INT);
        signals.onType("List<HeardSignal>", "Heard", MemberKind.WORLD, CallCost.of(SigmaCosts.GATHER));
        return new TypeSpec(MACHINE, "Signals", signals.members);
    }

    private static TypeSpec radioInfo() {
        final Members radio = new Members("RadioInfo");
        radio.recordValue(STRING, "Role");
        radio.recordValue(STRING, "Band");
        radio.recordValue(INT, "Frequency");
        radio.recordValue(INT, "Value");
        radio.recordValue(BOOL, "Clash");
        return new TypeSpec(MACHINE, "RadioInfo", radio.members);
    }

    private static TypeSpec heardSignal() {
        final Members heard = new Members("HeardSignal");
        heard.recordValue(STRING, "Band");
        heard.recordValue(INT, "Frequency");
        heard.recordValue(INT, "Bars");
        heard.recordValue(INT, "Value");
        heard.recordValue(BOOL, "Clash");
        heard.recordValue(BOOL, "Relayed");
        return new TypeSpec(MACHINE, "HeardSignal", heard.members);
    }

    private static TypeSpec holdingInfo() {
        final Members holding = new Members("HoldingInfo");
        holding.recordValue(STRING, "Server");
        holding.recordValue(LONG, "Quantity");
        return new TypeSpec(NETWORK, "HoldingInfo", holding.members);
    }

    /** One thing the network holds and how many of it there are, across all its servers. */
    private static TypeSpec stockInfo() {
        final Members stock = new Members("StockInfo");
        stock.recordValue(STRING, "Item");
        stock.recordValue(LONG, "Amount");
        // The item's id, which a picture of it and a request for it name it by: two things can share a name.
        stock.recordValue(STRING, "Id");
        return new TypeSpec(NETWORK, "StockInfo", stock.members);
    }

    private static TypeSpec serverInfo() {
        final Members server = new Members("ServerInfo");
        server.recordValue(STRING, "Name");
        server.recordValue(LONG, "Stored");
        server.recordValue(LONG, "Capacity");
        return new TypeSpec(NETWORK, "ServerInfo", server.members);
    }

    /**
     * The data network the machine is on.
     *
     * <p>{@code Online} and {@code Current} answer on any machine, because whether there is a network is a fair
     * question anywhere. Everything else needs one, and says so if there is none. Whether there is one is a glance;
     * what is on it is a read, and a read that brings back rows is priced by how many.
     */
    private static TypeSpec network() {
        final Members network = new Members("Network");
        network.valueOnType(BOOL, "Online", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK));
        network.valueOnType(STRING, "Current", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK));
        network.valueOnType(LONG, "Capacity", MemberKind.WORLD, CallCost.of(SigmaCosts.READ));
        network.valueOnType(LONG, "Used", MemberKind.WORLD, CallCost.of(SigmaCosts.READ));
        network.onType(LONG, "Total", MemberKind.WORLD, CallCost.of(SigmaCosts.READ), STRING);
        network.onType(STRINGS, "Types", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ));
        network.onType("List<HoldingInfo>", "Find", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ), STRING);
        network.onType("List<ServerInfo>", "Servers", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ));
        // Everything the network holds, each thing and how many of it: what the new Σ's bus_items reads.
        network.onType("List<StockInfo>", "Stock", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ));
        /*
         * Being told beats asking. A program that wants to know when the iron runs low says so once and is called when
         * it happens, instead of asking every tick for the rest of the world's life. The program keeps what it asked to
         * be told about, and asking costs nothing, and is meant to.
         */
        network.onType("Subscription", "Watch", MemberKind.PROCESS, CallCost.FREE, STRING, "Action<StockEvent>");
        network.onType("Subscription", "WatchBelow", MemberKind.PROCESS, CallCost.FREE, STRING, LONG,
                "Action<StockEvent>");
        network.onType("Subscription", "WatchAbove", MemberKind.PROCESS, CallCost.FREE, STRING, LONG,
                "Action<StockEvent>");
        network.onType("List<RemoteComputer>", "Computers", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ));
        network.onType("RemoteComputer", "Computer", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), STRING);
        /*
         * Sending what the network keeps to a network it is federated with: the network's name, then the thing and how
         * many, or everything. It is an ask, as the Operations calls are, and answers whether it was taken and why not.
         */
        network.onType("AskResult", "SendTo", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRING, LONG);
        network.onType("AskResult", "SendAllTo", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        /*
         * Each entry written to the network's event log, as it is written: a UPS on battery, a power supply that
         * degraded, a conflict. Listening costs nothing, as watching does; the handler runs out of the program's
         * credits.
         */
        network.onType(VOID, "OnEvent", MemberKind.PROCESS, CallCost.FREE, "Action<NetworkEvent>");
        return new TypeSpec(NETWORK, "Network", network.members);
    }

    /** An entry of the network's event log: how serious it is, the machine it is about, what it says, and when. */
    private static TypeSpec networkEvent() {
        final Members event = new Members("NetworkEvent");
        event.recordValue(STRING, "Level");
        event.recordValue(STRING, "Machine");
        event.recordValue(STRING, "Text");
        event.recordValue(LONG, "Tick");
        return new TypeSpec(NETWORK, "NetworkEvent", event.members);
    }

    /** A program's own entry in the network's event log, which every program listening to the log hears. */
    private static TypeSpec eventLog() {
        final Members log = new Members("EventLog");
        log.onType(VOID, "Write", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING, STRING);
        return new TypeSpec(NETWORK, "EventLog", log.members);
    }

    /**
     * Named ports between the programs of different computers: a program hears a channel for nothing, and sending on
     * one asks the network to carry a copy of the value, a tick for every hop, which is work for the whole base.
     */
    private static TypeSpec channel() {
        final Members channel = new Members("Channel");
        channel.onType(VOID, "Listen", MemberKind.PROCESS, CallCost.FREE, STRING, "Action<ChannelMessage>");
        channel.onType(VOID, "Close", MemberKind.PROCESS, CallCost.FREE, STRING);
        channel.onType(VOID, "Send", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, OBJECT);
        return new TypeSpec(NETWORK, "Channel", channel.members);
    }

    private static TypeSpec channelMessage() {
        final Members message = new Members("ChannelMessage");
        message.recordValue(STRING, "Channel");
        message.recordValue(STRING, "From");
        message.recordValue(OBJECT, "Value");
        message.recordValue(LONG, "Tick");
        return new TypeSpec(NETWORK, "ChannelMessage", message.members);
    }

    /**
     * A program's ports (computers/docs/design/internet.md): one it listens on for connections, or is bound to for
     * single messages, is opened for nothing, as a channel is heard; connecting to a port and sending a single message
     * ask the network to carry something, a tick for every hop, as sending on a channel does.
     */
    private static TypeSpec port() {
        final Members port = new Members("Port");
        port.onType(VOID, "Listen", MemberKind.PROCESS, CallCost.FREE, INT, "Action<Connection>");
        port.onType(VOID, "Bind", MemberKind.PROCESS, CallCost.FREE, INT, "Action<Datagram>");
        port.onType(VOID, "Close", MemberKind.PROCESS, CallCost.FREE, INT);
        port.onType(VOID, "Connect", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, INT,
                "Action<Connection>");
        port.onType(VOID, "SendTo", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, INT, OBJECT);
        return new TypeSpec(NETWORK, "Port", port.members);
    }

    /** A connection both ways between two programs: sending on it asks the network to carry a copy of the value. */
    private static TypeSpec connection() {
        final String self = "Connection";
        final Members connection = new Members(self);
        connection.onObject(VOID, "Send", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), OBJECT);
        connection.onObject(VOID, "Close", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT));
        connection.onObject(VOID, "OnReceive", MemberKind.PROCESS, CallCost.FREE, "Action<PortMessage>");
        connection.onObject(VOID, "OnClose", MemberKind.PROCESS, CallCost.FREE, "Action<Connection>");
        connection.valueOnObject(STRING, "Remote", MemberKind.PROCESS, CallCost.FREE);
        connection.valueOnObject(INT, "RemotePort", MemberKind.PROCESS, CallCost.FREE);
        connection.valueOnObject(INT, "LocalPort", MemberKind.PROCESS, CallCost.FREE);
        connection.valueOnObject(BOOL, "Open", MemberKind.PROCESS, CallCost.FREE);
        connection.valueOnObject(STRING, "Error", MemberKind.PROCESS, CallCost.FREE);
        return new TypeSpec(NETWORK, self, connection.members);
    }

    /**
     * HTTP (computers/docs/design/internet.md): a server program serves a port with routes, and a client calls a URL in
     * every method. A call waits for its answer in its own thread, never holding the machine's tick.
     */
    private static TypeSpec http() {
        final Members http = new Members(HTTP);
        http.onType(HTTP_SERVER, "Serve", MemberKind.PROCESS, CallCost.FREE, INT);
        http.onType(HTTP_SERVER, "ServeSecure", MemberKind.PROCESS, CallCost.FREE, INT);
        final CallCost call = CallCost.of(SigmaCosts.SUBMIT);
        http.onType(HTTP_RESPONSE, "Get", MemberKind.PROCESS, call, STRING);
        http.onType(HTTP_RESPONSE, "Post", MemberKind.PROCESS, call, STRING, STRING);
        http.onType(HTTP_RESPONSE, "Put", MemberKind.PROCESS, call, STRING, STRING);
        http.onType(HTTP_RESPONSE, "Patch", MemberKind.PROCESS, call, STRING, STRING);
        http.onType(HTTP_RESPONSE, "Delete", MemberKind.PROCESS, call, STRING);
        http.onType(HTTP_RESPONSE, "Head", MemberKind.PROCESS, call, STRING);
        http.onType(HTTP_RESPONSE, "Options", MemberKind.PROCESS, call, STRING);
        http.onType(HTTP_RESPONSE, "Send", MemberKind.PROCESS, call, STRING, STRING, STRING, STRINGS, BOOL);
        return new TypeSpec(NETWORK, HTTP, http.members);
    }

    /** A port a program serves HTTP on, its routes each a method and a path with its handler. */
    private static TypeSpec httpServer() {
        final Members server = new Members(HTTP_SERVER);
        for (final String method : List.of("Get", "Post", "Put", "Patch", "Delete", "Head", "Options")) {
            server.onObject(VOID, method, MemberKind.PROCESS, CallCost.FREE, STRING, HTTP_HANDLER);
        }
        server.onObject(VOID, "Route", MemberKind.PROCESS, CallCost.FREE, STRING, STRING, HTTP_HANDLER);
        server.onObject(VOID, "Stop", MemberKind.PROCESS, CallCost.FREE);
        server.recordValue(INT, "Port");
        server.recordValue(BOOL, "Secure");
        return new TypeSpec(NETWORK, HTTP_SERVER, server.members);
    }

    /** A request a server was sent: what it asks, and the answer its handler gives with Respond. */
    private static TypeSpec httpRequest() {
        final Members request = new Members(HTTP_REQUEST);
        request.recordValue(STRING, "Method");
        request.recordValue(STRING, "Path");
        request.recordValue(STRING, "Query");
        request.recordValue(STRING, "Body");
        request.recordValue(STRING, "Remote");
        request.recordValue(STRINGS, "Headers");
        request.onObject(STRING, "Param", MemberKind.PROCESS, CallCost.FREE, STRING);
        request.onObject(STRING, "QueryValue", MemberKind.PROCESS, CallCost.FREE, STRING);
        request.onObject(STRING, "HeaderValue", MemberKind.PROCESS, CallCost.FREE, STRING);
        request.onObject(VOID, "SetHeader", MemberKind.PROCESS, CallCost.FREE, STRING, STRING);
        request.onObject(VOID, "Respond", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), INT, STRING);
        return new TypeSpec(NETWORK, HTTP_REQUEST, request.members);
    }

    /** The answer to a call: its status, its body and headers, or why there was none. */
    private static TypeSpec httpResponse() {
        final Members response = new Members(HTTP_RESPONSE);
        response.recordValue(INT, "Status");
        response.recordValue(STRING, "Body");
        response.recordValue(STRINGS, "Headers");
        response.recordValue(BOOL, "Ok");
        response.recordValue(STRING, "Error");
        response.onObject(STRING, "HeaderValue", MemberKind.PROCESS, CallCost.FREE, STRING);
        return new TypeSpec(NETWORK, HTTP_RESPONSE, response.members);
    }

    /** A value that arrived on a connection, with the connection it came on, so a handler can answer on it. */
    private static TypeSpec portMessage() {
        final Members message = new Members("PortMessage");
        message.recordValue("Connection", "Connection");
        message.recordValue(OBJECT, "Value");
        message.recordValue(LONG, "Tick");
        return new TypeSpec(NETWORK, "PortMessage", message.members);
    }

    private static TypeSpec datagram() {
        final Members datagram = new Members("Datagram");
        datagram.recordValue(STRING, "From");
        datagram.recordValue(INT, "FromPort");
        datagram.recordValue(INT, "Port");
        datagram.recordValue(OBJECT, "Value");
        datagram.recordValue(LONG, "Tick");
        return new TypeSpec(NETWORK, "Datagram", datagram.members);
    }

    /**
     * The moving structure the machine stands on, flown by J's Core's autopilot: the readings a flight sensor gives
     * where the machine stands, each a glance, and the autopilot told to go to a place, hold a height, follow a route
     * of points written three numbers each, dock to another structure's clamp, or let go. Each command is written to
     * the autopilot, and costs what a write does.
     */
    private static TypeSpec navigation() {
        final Members navigation = new Members("Navigation");
        final CallCost glance = CallCost.of(SigmaCosts.GLANCE);
        navigation.valueOnType(BOOL, "Aboard", MemberKind.WORLD, glance);
        navigation.valueOnType(BOOL, "Piloted", MemberKind.WORLD, glance);
        for (final String reading : List.of("X", "Z", "Altitude", "Pressure", "Speed", "Climb", "Pitch", "Roll",
                "Heading", "AboveGround", "ClearAhead")) {
            navigation.valueOnType(DOUBLE, reading, MemberKind.WORLD, glance);
        }
        final CallCost command = CallCost.of(SigmaCosts.WRITE);
        navigation.onType(BOOL, "GoTo", MemberKind.WORLD, command, DOUBLE, DOUBLE, DOUBLE, DOUBLE);
        navigation.onType(BOOL, "HoldAltitude", MemberKind.WORLD, command, DOUBLE, DOUBLE);
        navigation.onType(BOOL, "FollowRoute", MemberKind.WORLD, command, "List<double>", DOUBLE, BOOL);
        navigation.onType(BOOL, "Dock", MemberKind.WORLD, command, DOUBLE, DOUBLE, DOUBLE, DOUBLE);
        navigation.onType(BOOL, "Release", MemberKind.WORLD, command);
        return new TypeSpec(NAVIGATION, "Navigation", navigation.members);
    }

    /*
     * Teracoin (computers/docs/design/teracoin.md): the chain every wallet is on, the wallets in the machine's files,
     * the machine's own miner and its network's pools. Amounts are whole hundred-millionths of a TRC, as the chain
     * keeps them.
     */

    /** A wallet, by the file that holds it: any address's balance, the address a file holds, and a send. */
    private static TypeSpec wallet() {
        final Members wallet = new Members("Wallet");
        wallet.onType(LONG, "Balance", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), STRING);
        wallet.onType(STRING, "Address", MemberKind.WORLD, CallCost.of(SigmaCosts.READ), STRING);
        wallet.onType(BOOL, "Send", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRING, LONG, STRING);
        return new TypeSpec(TERACOIN, "Wallet", wallet.members);
    }

    /** The chain: how many blocks it has, how hard the next one is to find, and what finding it pays. */
    private static TypeSpec chain() {
        final Members chain = new Members("Chain");
        chain.valueOnType(INT, "Height", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK));
        chain.valueOnType(LONG, "Difficulty", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK));
        chain.valueOnType(LONG, "Reward", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK));
        return new TypeSpec(TERACOIN, "Chain", chain.members);
    }

    /**
     * The machine's own miner, read and set as its miner command does: what it is doing, how fast it hashes, the pool
     * it mines for and the address it pays; started in the background and stopped, pointed at a pool, or set to mine
     * alone. What a program sets is kept with the machine.
     */
    private static TypeSpec miner() {
        final Members miner = new Members("Miner");
        final CallCost glance = CallCost.of(SigmaCosts.GLANCE);
        miner.valueOnType(BOOL, "Installed", MemberKind.WORLD, glance);
        miner.valueOnType(STRING, "Status", MemberKind.WORLD, glance);
        miner.valueOnType(LONG, "Hashrate", MemberKind.WORLD, glance);
        miner.valueOnType(STRING, "Pool", MemberKind.WORLD, glance);
        miner.valueOnType(STRING, "Address", MemberKind.WORLD, glance);
        miner.valueOnType(BOOL, "Background", MemberKind.WORLD, glance);
        final CallCost set = CallCost.of(SigmaCosts.WRITE);
        miner.onType(VOID, "SetAddress", MemberKind.WORLD, set, STRING);
        miner.onType(VOID, "UsePool", MemberKind.WORLD, set, STRING);
        miner.onType(VOID, "MineAlone", MemberKind.WORLD, set);
        miner.onType(BOOL, "Start", MemberKind.WORLD, set);
        miner.onType(VOID, "Stop", MemberKind.WORLD, set);
        return new TypeSpec(TERACOIN, "Miner", miner.members);
    }

    /**
     * A Mining Pool of the machine's network, by its name or its server's, the network's first for an empty name: a
     * picture taken when it was asked for, or null when there is no such pool.
     */
    private static TypeSpec pool() {
        final Members pool = new Members("Pool");
        pool.onType(STRINGS, "Names", MemberKind.WORLD, CallCost.of(SigmaCosts.GATHER));
        pool.onType("Pool", "Of", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), STRING);
        pool.recordValue(STRING, "Name");
        pool.recordValue(STRING, "Host");
        pool.recordValue(INT, "FeePermille");
        pool.recordValue(LONG, "Hashrate");
        pool.recordValue(INT, "Members");
        pool.recordValue(INT, "Found");
        return new TypeSpec(TERACOIN, "Pool", pool.members);
    }

    private static TypeSpec stockEvent() {
        final Members event = new Members("StockEvent");
        event.recordValue(STRING, "Item");
        event.recordValue(LONG, "Total");
        event.recordValue(LONG, "Previous");
        return new TypeSpec(NETWORK, "StockEvent", event.members);
    }

    private static TypeSpec subscription() {
        final Members subscription = new Members("Subscription");
        subscription.recordValue(INT, "Id");
        subscription.recordValue(STRING, "Item");
        return new TypeSpec(NETWORK, "Subscription", subscription.members);
    }

    /**
     * Another computer on the network, and what a program may do on it: start a program there (a handle like a local
     * one comes back), run a line at its prompt, send a line to a program of its. The other machine says whether it
     * takes any of that. What it is costs nothing once it is in hand; starting a program there or running a line at
     * its prompt is work for that machine and priced like a submission; a line sent to it is a touch; its process list
     * is a list.
     */
    private static TypeSpec remoteComputer() {
        final Members remote = new Members("RemoteComputer");
        remote.recordValue(STRING, "Host");
        remote.recordValue(STRING, "Name");
        remote.recordValue(STRING, "Type");
        remote.recordValue(STRING, "Os");
        remote.recordValue(BOOL, "Online");
        remote.onObject("Process", "Start", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        remote.onObject("Process", "Start", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRINGS);
        remote.onObject("Process", "Start", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRINGS,
                STRING);
        remote.onObject(STRINGS, "Shell", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        remote.onObject(BOOL, "Send", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), INT, STRING);
        remote.onObject("List<Process>", "Processes", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ));
        return new TypeSpec(NETWORK, "RemoteComputer", remote.members);
    }

    private static TypeSpec iqlResult() {
        final Members result = new Members("IqlResult");
        result.recordValue(BOOL, "Ok");
        result.recordValue(STRING, "Message");
        result.recordValue(ROWS, "Rows");
        return new TypeSpec(NETWORK, "IqlResult", result.members);
    }

    /**
     * The network's own language, from a program: a statement goes to the Mainframe's engine as it would from the
     * prompt, and what it answers comes back as rows a program can walk. Every statement is work for the Mainframe,
     * and rows are rows.
     */
    private static TypeSpec iql() {
        final Members iql = new Members("Iql");
        iql.onType("IqlResult", "Run", MemberKind.WORLD, CallCost.perRow(SigmaCosts.WRITE), STRING);
        iql.onType(ROWS, "Query", MemberKind.WORLD, CallCost.perRow(SigmaCosts.WRITE), STRING);
        iql.onType("IqlResult", "Exec", MemberKind.WORLD, CallCost.perRow(SigmaCosts.WRITE), STRING);
        iql.onType("IqlResult", "Exec", MemberKind.WORLD, CallCost.perRow(SigmaCosts.WRITE), STRING, STRINGS);
        iql.onType("IqlResult", "RunFile", MemberKind.WORLD, CallCost.perRow(SigmaCosts.WRITE), STRING);
        iql.onType(IQL_CONNECTION, "Connect", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), STRING);
        return new TypeSpec(NETWORK, "Iql", iql.members);
    }

    /**
     * A connection to one of the network's databases, opened with a connection string: its statements run in that
     * database, their {@code @parameters} given as values, never as words of the statement.
     */
    private static TypeSpec iqlConnection() {
        final Members connection = new Members(IQL_CONNECTION);
        connection.recordValue(STRING, "Server");
        connection.recordValue(STRING, "Database");
        connection.recordValue(STRING, "User");
        connection.onObject("IqlResult", "Run", MemberKind.WORLD, CallCost.perRow(SigmaCosts.WRITE), STRING);
        connection.onObject("IqlResult", "Run", MemberKind.WORLD, CallCost.perRow(SigmaCosts.WRITE), STRING,
                PARAMETERS);
        connection.onObject(ROWS, "Query", MemberKind.WORLD, CallCost.perRow(SigmaCosts.WRITE), STRING);
        connection.onObject(ROWS, "Query", MemberKind.WORLD, CallCost.perRow(SigmaCosts.WRITE), STRING, PARAMETERS);
        connection.onObject("IqlResult", "Exec", MemberKind.WORLD, CallCost.perRow(SigmaCosts.WRITE), STRING);
        connection.onObject("IqlResult", "Exec", MemberKind.WORLD, CallCost.perRow(SigmaCosts.WRITE), STRING,
                PARAMETERS);
        return new TypeSpec(NETWORK, IQL_CONNECTION, connection.members);
    }

    private static TypeSpec workStat() {
        final Members stat = new Members("WorkStat");
        stat.recordValue(STRING, "Type");
        stat.recordValue(INT, "Count");
        stat.recordValue(INT, "AverageWait");
        stat.recordValue(INT, "AverageRun");
        stat.recordValue(INT, "ShortfallPercent");
        stat.recordValue(LONG, "Moved");
        return new TypeSpec(NETWORK, "WorkStat", stat.members);
    }

    /**
     * The machine that orchestrates the network, and what it remembers of the work it has done.
     *
     * <p>A kind of work the network has not done reads as zeroes, so a script can add up and compare without first
     * asking whether there is anything to add up. What it has done is a list, and a list is priced by its length.
     */
    private static TypeSpec mainframe() {
        final Members mainframe = new Members("Mainframe");
        mainframe.valueOnType(BOOL, "Online", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK));
        mainframe.valueOnType(INT, "PeakToday", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK));
        mainframe.onType("WorkStat", "Stats", MemberKind.WORLD, CallCost.of(SigmaCosts.READ), STRING);
        mainframe.onType("List<WorkStat>", "Work", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ));
        return new TypeSpec(NETWORK, "Mainframe", mainframe.members);
    }

    /** A line of the server's TOP500 list: its rank, the system and whose it is, its size, its era and its speed. */
    private static TypeSpec top500Entry() {
        final Members entry = new Members("Top500Entry");
        entry.recordValue(INT, "Rank");
        entry.recordValue(STRING, "System");
        entry.recordValue(STRING, "Owner");
        entry.recordValue(STRING, "Network");
        entry.recordValue(INT, "Nodes");
        entry.recordValue(STRING, "Era");
        entry.recordValue(STRING, "Rmax");
        entry.recordValue(STRING, "Power");
        return new TypeSpec(NETWORK, "Top500Entry", entry.members);
    }

    /**
     * The server's supercomputers as a program reads them: the TOP500 list, ranked by LINPACK, priced by its length;
     * and today's weather as the network's forecast sees it, in words, a glance at the network.
     */
    private static TypeSpec supercomputers() {
        final Members supercomputers = new Members("Supercomputers");
        supercomputers.onType("List<Top500Entry>", "Top500", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ));
        supercomputers.onType(STRING, "WeatherToday", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK));
        return new TypeSpec(NETWORK, "Supercomputers", supercomputers.members);
    }

    private static TypeSpec askResult() {
        final Members asked = new Members("AskResult");
        asked.recordValue(BOOL, "Ok");
        asked.recordValue(STRING, "Message");
        // The short id of the Operation an ask set going, which OnSettled waits on; empty when it set none going.
        asked.recordValue(STRING, "Id");
        return new TypeSpec(OPERATIONS, "AskResult", asked.members);
    }

    private static TypeSpec operationInfo() {
        final Members operation = new Members("OperationInfo");
        operation.recordValue(STRING, "Id");
        operation.recordValue(STRING, "Type");
        operation.recordValue(STRING, "Item");
        operation.recordValue(LONG, "Moved");
        operation.recordValue(LONG, "Requested");
        operation.recordValue(STRING, "Status");
        operation.recordValue(STRING, "Priority");
        /*
         * What the operations log keeps of one beside, for a program that keeps a log of its own: why it fell short,
         * the ticks it waited and ran, the tick it settled at (-1 while it runs) and who asked for it.
         */
        operation.recordValue(STRING, "Cause");
        operation.recordValue(LONG, "Waited");
        operation.recordValue(LONG, "Ran");
        operation.recordValue(LONG, "Settled");
        operation.recordValue(STRING, "By");
        return new TypeSpec(OPERATIONS, "OperationInfo", operation.members);
    }

    /**
     * Asking the network to move things.
     *
     * <p>Asking can fail without the program being wrong: there may be no Mainframe running, or nothing that crafts
     * the thing. So an ask answers whether it was taken and why not, and a script carries on and tries something else
     * rather than stopping. Asking the network to move or make something is work for the whole base.
     */
    private static TypeSpec operations() {
        final Members operations = new Members("Operations");
        operations.onType("AskResult", "Pull", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, LONG);
        operations.onType("AskResult", "Push", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, LONG);
        operations.onType("AskResult", "Craft", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, LONG);
        operations.onType("AskResult", "Cancel", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        /*
         * Moving one up the queue is asked for, not written into the record a program was handed: what it holds is a
         * picture of how things were, and painting over a picture changes nothing.
         */
        operations.onType("AskResult", "Reprioritise", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING,
                STRING);
        // The item, the action as the network's language writes it after SET, and how many.
        operations.onType("AskResult", "Update", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRING,
                LONG);
        /*
         * The AI's asks (computers/docs/design/ai.md), each as its statement writes it: SAMPLE an amount of an item
         * into a dataset's path, TRAIN a model on a dataset, INFER an amount of an item, LOAD a model on a machine,
         * UNLOAD it from one.
         */
        operations.onType("AskResult", "Sample", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, LONG,
                STRING);
        operations.onType("AskResult", "Train", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRING);
        operations.onType("AskResult", "Infer", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, LONG);
        operations.onType("AskResult", "Load", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRING);
        operations.onType("AskResult", "Unload", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRING);
        /*
         * Between networks, held items and an Operation's life (computers/docs/design/operations.md): SEND to a
         * federated network and RECEIVE from one (an empty name is the first that has it), each the network's name,
         * the item and how many; a LOCK with its name, and UNLOCK by name or item; PAUSE, RESUME and RETRY by an
         * Operation's Id; and a composed Operation written as its statement is.
         */
        operations.onType("AskResult", "Send", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRING,
                LONG);
        operations.onType("AskResult", "Receive", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRING,
                LONG);
        operations.onType("AskResult", "Lock", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, LONG,
                STRING);
        operations.onType("AskResult", "Unlock", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        operations.onType("AskResult", "Pause", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        operations.onType("AskResult", "Resume", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        operations.onType("AskResult", "Retry", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        operations.onType("AskResult", "Compose", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        operations.onType("OperationInfo", "Get", MemberKind.WORLD, CallCost.of(SigmaCosts.READ), STRING);
        operations.onType("List<OperationInfo>", "List", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ));
        /*
         * Told when an Operation of the network settles, done or not: any of them, or the one an ask set going, by
         * the Id it answered with ("tell me when this craft is done"). Listening costs nothing, as watching does.
         */
        operations.onType(VOID, "OnSettled", MemberKind.PROCESS, CallCost.FREE, "Action<OperationInfo>");
        operations.onType(VOID, "OnSettled", MemberKind.PROCESS, CallCost.FREE, STRING, "Action<OperationInfo>");
        return new TypeSpec(OPERATIONS, "Operations", operations.members);
    }

    private static TypeSpec ccComputer() {
        final Members computer = new Members("CcComputer");
        computer.recordValue(LONG, "Id");
        computer.recordValue(STRING, "Name");
        computer.recordValue(STRING, "Label");
        computer.recordValue(BOOL, "Online");
        return new TypeSpec(EXTERNAL_CC, "CcComputer", computer.members);
    }

    private static TypeSpec ccPeripheral() {
        final Members device = new Members("CcPeripheral");
        device.recordValue(STRING, "Name");
        device.recordValue(STRING, "Type");
        device.recordValue(STRINGS, "Methods");
        return new TypeSpec(EXTERNAL_CC, "CcPeripheral", device.members);
    }

    private static TypeSpec gatewayMessage() {
        final Members message = new Members("GatewayMessage");
        message.recordValue(LONG, "From");
        message.recordValue(STRING, "Text");
        message.recordValue(LONG, "Tick");
        return new TypeSpec(EXTERNAL_CC, "GatewayMessage", message.members);
    }

    /**
     * The Gateways this machine has, and through them the ComputerCraft computers and devices on the wire.
     *
     * <p>{@code Online} answers anywhere, because whether there is a Gateway at all is a fair question on any machine.
     * Everything else needs one, and a machine with none says so rather than pretending. Reaching across to another
     * mod's computer is the dearest thing a program can do short of asking the network for work, and the prices say
     * so.
     */
    private static TypeSpec gateway() {
        final Members gateway = new Members("Gateway");
        gateway.valueOnType(BOOL, "Online", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        gateway.valueOnType(STRING, "Current", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        gateway.onType(STRINGS, "Names", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        gateway.onType(BOOL, "Select", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        gateway.onType("List<CcComputer>", "Computers", MemberKind.WORLD, CallCost.perRow(SigmaCosts.GATHER));
        gateway.onType("List<CcPeripheral>", "Peripherals", MemberKind.WORLD, CallCost.perRow(SigmaCosts.GATHER));
        /*
         * A call takes whatever that peripheral's method takes, which is a different number of things for every one of
         * them, so there is a way of writing it for each count rather than one that takes a list the program has to
         * build first. Each thing handed over adds to what the call costs.
         */
        final int call = SigmaCosts.CALL_ACROSS;
        final int each = SigmaCosts.PER_ARGUMENT_ACROSS;
        gateway.onType(OBJECT, "Call", MemberKind.WORLD, CallCost.of(call), STRING, STRING);
        gateway.onType(OBJECT, "Call", MemberKind.WORLD, CallCost.of(call + each), STRING, STRING, OBJECT);
        gateway.onType(OBJECT, "Call", MemberKind.WORLD, CallCost.of(call + 2 * each), STRING, STRING, OBJECT, OBJECT);
        gateway.onType(OBJECT, "Call", MemberKind.WORLD, CallCost.of(call + 3 * each), STRING, STRING, OBJECT, OBJECT,
                OBJECT);
        gateway.onType(BOOL, "TurnOn", MemberKind.WORLD, CallCost.of(SigmaCosts.SEND_ACROSS), LONG);
        gateway.onType(BOOL, "Shutdown", MemberKind.WORLD, CallCost.of(SigmaCosts.SEND_ACROSS), LONG);
        gateway.onType(BOOL, "Reboot", MemberKind.WORLD, CallCost.of(SigmaCosts.SEND_ACROSS), LONG);
        gateway.onType(BOOL, "Send", MemberKind.WORLD, CallCost.of(SigmaCosts.SEND_ACROSS), LONG, STRING);
        gateway.onType(VOID, "OnMessage", MemberKind.PROCESS, CallCost.FREE, "Action<GatewayMessage>");
        return new TypeSpec(EXTERNAL_CC, "Gateway", gateway.members);
    }

    /*
     * The windows a program can open on the desktop of the machine it runs on. A widget asks for the size it needs and
     * the machine's own system draws it, so the same program looks like whichever system it is running under. Rows and
     * columns share out the room; a weight of one or more takes a share of what is left over, and nothing else takes
     * any.
     *
     * All of it is the program's own. Making a widget and reading one cost nothing; changing what a window shows costs
     * a draw, since the machine has to draw it again for whoever is looking. Opening a window is dearer: it goes on the
     * machine's desktop and its taskbar, and it outlives the tick that asked for it.
     */

    /** What every widget has: whether it shows, whether it answers, and a size of its own if it wants one. */
    private static TypeSpec widget() {
        final Members widget = new Members(WIDGET);
        widget.drawnValue(BOOL, "Visible");
        widget.drawnValue(BOOL, "Enabled");
        widget.drawnValue(INT, "Width");
        widget.drawnValue(INT, "Height");
        return new TypeSpec(UI, WIDGET, widget.members);
    }

    private static TypeSpec window() {
        final Members window = new Members("Window");
        window.made(STRING, INT, INT);
        window.drawnValue(STRING, "Title");
        window.drawnValue(WIDGET, "Content");
        window.valueOnObject(BOOL, "Open", MemberKind.PROCESS, CallCost.FREE);
        window.onObject(VOID, "Show", MemberKind.PROCESS, CallCost.of(SigmaCosts.WRITE));
        window.drawn("Close");
        // A widget put exactly where the program says, for one that lays itself out.
        window.drawn("Add", WIDGET, INT, INT, INT, INT);
        window.told("OnClose");
        // The screen it opens on may have less room than it asked for, and whoever is at it may pull it to another size.
        window.valueOnObject(INT, "RoomWidth", MemberKind.PROCESS, CallCost.FREE);
        window.valueOnObject(INT, "RoomHeight", MemberKind.PROCESS, CallCost.FREE);
        window.told("OnResize");
        /*
         * A key pressed while no box of the window has the keyboard, handed over as a letter's own code or as the
         * number any other key has in Keys; IsDown says whether one is held down now.
         */
        window.onObject(VOID, "OnKey", MemberKind.PROCESS, CallCost.FREE, "Action<int>");
        window.onObject(BOOL, "IsDown", MemberKind.PROCESS, CallCost.FREE, INT);
        return new TypeSpec(UI, "Window", window.members);
    }

    /** A row or a column, which shares out its room among the widgets put in it. */
    private static TypeSpec box(final String name) {
        final Members box = new Members(name);
        box.made();
        box.drawn("Add", WIDGET);
        box.drawn("Add", WIDGET, INT);
        box.drawnValue(INT, "Spacing");
        box.drawn("Clear");
        return new TypeSpec(UI, name, WIDGET, box.members);
    }

    private static TypeSpec label() {
        final Members label = new Members("Label");
        label.made();
        label.made(STRING);
        label.drawnValue(STRING, "Text");
        label.drawnValue(BOOL, MONOSPACED);
        return new TypeSpec(UI, "Label", WIDGET, label.members);
    }

    private static TypeSpec button() {
        final Members button = new Members("Button");
        button.made();
        button.made(STRING);
        button.drawnValue(STRING, "Text");
        button.told("OnClick");
        return new TypeSpec(UI, "Button", WIDGET, button.members);
    }

    private static TypeSpec textBox() {
        final Members textBox = new Members("TextBox");
        textBox.made();
        textBox.made(STRING);
        textBox.drawnValue(STRING, "Text");
        textBox.told("OnChange");
        textBox.told("OnSubmit");
        textBox.told("OnFocus");
        return new TypeSpec(UI, "TextBox", WIDGET, textBox.members);
    }

    private static TypeSpec checkBox() {
        final Members checkBox = new Members("CheckBox");
        checkBox.made();
        checkBox.made(STRING);
        checkBox.made(STRING, BOOL);
        checkBox.drawnValue(STRING, "Text");
        checkBox.drawnValue(BOOL, "Checked");
        checkBox.told("OnToggle");
        return new TypeSpec(UI, "CheckBox", WIDGET, checkBox.members);
    }

    private static TypeSpec progressBar() {
        final Members progress = new Members("ProgressBar");
        progress.made();
        progress.made(INT, INT);
        progress.drawnValue(INT, "Value");
        progress.drawnValue(INT, "Least");
        progress.drawnValue(INT, "Most");
        return new TypeSpec(UI, "ProgressBar", WIDGET, progress.members);
    }

    private static TypeSpec listBox() {
        final Members listBox = new Members("ListBox");
        listBox.made();
        listBox.drawn("Add", STRING);
        listBox.drawn("Add", STRING, STRING);
        listBox.drawn("Clear");
        listBox.valueOnObject(INT, "Count", MemberKind.PROCESS, CallCost.FREE);
        listBox.drawnValue(INT, "Selected");
        listBox.told("OnSelect");
        return new TypeSpec(UI, "ListBox", WIDGET, listBox.members);
    }

    private static TypeSpec canvas() {
        final Members canvas = new Members("Canvas");
        canvas.made();
        canvas.made(INT, INT);
        canvas.drawn("Clear", INT);
        canvas.drawn("FillRect", INT, INT, INT, INT, INT);
        canvas.drawn("DrawLine", INT, INT, INT, INT, INT);
        canvas.drawn("DrawText", STRING, INT, INT, INT);
        canvas.drawn("SetPixel", INT, INT, INT);
        // What was drawn since the last one is shown whole, and the program goes on at the next tick.
        canvas.onObject(VOID, "Present", MemberKind.PROCESS, CallCost.FREE);
        canvas.drawnValue(BOOL, MONOSPACED);
        canvas.valueOnObject(INT, "ClickX", MemberKind.PROCESS, CallCost.FREE);
        canvas.valueOnObject(INT, "ClickY", MemberKind.PROCESS, CallCost.FREE);
        canvas.told("OnClick");
        return new TypeSpec(UI, "Canvas", WIDGET, canvas.members);
    }

    /** A window the machine makes for a program with nothing but a title and a line to show. */
    private static TypeSpec messageBox() {
        final Members messageBox = new Members("MessageBox");
        messageBox.onType(VOID, "Show", MemberKind.PROCESS, CallCost.of(SigmaCosts.WRITE), STRING, STRING);
        return new TypeSpec(UI, "MessageBox", messageBox.members);
    }

    /*
     * The widgets the second version brought. A machine with only its terminal draws them in letters, but a picture,
     * a chart, an item and a component that draws itself have no letters to be drawn in, and making one there stops
     * the program saying so.
     */

    /** A box of several lines, which tells its handler at every change as a one-line box does. */
    private static TypeSpec textArea() {
        final Members area = new Members("TextArea");
        area.made();
        area.made(STRING);
        area.drawnValue(STRING, "Text");
        area.drawnValue(BOOL, MONOSPACED);
        area.told("OnChange");
        area.told("OnFocus");
        return new TypeSpec(UI, "TextArea", WIDGET, area.members);
    }

    /** A number box or a slider: a whole number between a least and a most, moved a step at a time. */
    private static TypeSpec ranged(final String name) {
        final Members ranged = new Members(name);
        ranged.made();
        ranged.made(INT, INT);
        ranged.drawnValue(INT, "Value");
        ranged.drawnValue(INT, "Least");
        ranged.drawnValue(INT, "Most");
        ranged.drawnValue(INT, "Step");
        ranged.told("OnChange");
        return new TypeSpec(UI, name, WIDGET, ranged.members);
    }

    /** A radio group or a combo box: choices added one by one, the picked one counted from one, none being zero. */
    private static TypeSpec choices(final String name) {
        final Members choices = new Members(name);
        choices.made();
        choices.drawn("Add", STRING);
        choices.drawn("Clear");
        choices.valueOnObject(INT, "Count", MemberKind.PROCESS, CallCost.FREE);
        choices.drawnValue(INT, "Selected");
        if ("RadioGroup".equals(name)) {
            choices.drawnValue(BOOL, "Across");
        }
        choices.told("OnSelect");
        return new TypeSpec(UI, name, WIDGET, choices.members);
    }

    /** Pages behind tabs, each a widget under the title of its tab; the first one added is the one showing. */
    private static TypeSpec tabView() {
        final Members tabs = new Members("TabView");
        tabs.made();
        tabs.drawn("Add", STRING, WIDGET);
        tabs.drawn("Clear");
        tabs.valueOnObject(INT, "Count", MemberKind.PROCESS, CallCost.FREE);
        tabs.drawnValue(INT, "Selected");
        tabs.told("OnSelect");
        return new TypeSpec(UI, "TabView", WIDGET, tabs.members);
    }

    /** A frame with a caption round one widget. */
    private static TypeSpec groupBox() {
        final Members group = new Members("GroupBox");
        group.made();
        group.made(STRING);
        group.drawnValue(STRING, "Text");
        group.drawnValue(WIDGET, "Content");
        return new TypeSpec(UI, "GroupBox", WIDGET, group.members);
    }

    /** A widget taller than the room it is given, scrolled by the player. */
    private static TypeSpec scrollView() {
        final Members scroll = new Members("ScrollView");
        scroll.made();
        scroll.drawnValue(WIDGET, "Content");
        return new TypeSpec(UI, "ScrollView", WIDGET, scroll.members);
    }

    /** Rows under column headers; a row is given its cells one text each or as a list. */
    private static TypeSpec table() {
        final Members table = new Members("Table");
        table.made();
        table.drawn("AddColumn", STRING);
        table.drawn("AddRow", STRINGS);
        table.drawn("AddRow", STRING);
        table.drawn("AddRow", STRING, STRING);
        table.drawn("AddRow", STRING, STRING, STRING);
        table.drawn("AddRow", STRING, STRING, STRING, STRING);
        // A row with an item's picture before its cells: the item's id, then the cells.
        table.drawn("AddItemRow", STRING, STRING);
        table.drawn("AddItemRow", STRING, STRING, STRING);
        table.drawn("AddItemRow", STRING, STRING, STRING, STRING);
        table.drawn("Clear");
        // Its columns go and its rows with them, for a table that shows another answer than the last.
        table.drawn("ClearColumns");
        table.onObject(STRING, "Cell", MemberKind.PROCESS, CallCost.FREE, INT, INT);
        table.valueOnObject(INT, "Count", MemberKind.PROCESS, CallCost.FREE);
        table.drawnValue(INT, "Selected");
        table.told("OnSelect");
        return new TypeSpec(UI, "Table", WIDGET, table.members);
    }

    /** Nodes under nodes; adding one hands back its number, which is what a node is hung from. */
    private static TypeSpec treeView() {
        final Members tree = new Members("TreeView");
        tree.made();
        tree.onObject(INT, "Add", MemberKind.PROCESS, CallCost.of(SigmaCosts.DRAW), STRING);
        tree.onObject(INT, "Add", MemberKind.PROCESS, CallCost.of(SigmaCosts.DRAW), STRING, INT);
        tree.drawn("Clear");
        tree.onObject(STRING, "NodeText", MemberKind.PROCESS, CallCost.FREE, INT);
        tree.valueOnObject(INT, "Count", MemberKind.PROCESS, CallCost.FREE);
        tree.drawnValue(INT, "Selected");
        tree.told("OnSelect");
        return new TypeSpec(UI, "TreeView", WIDGET, tree.members);
    }

    /** The menus along the top of a window, each entry added under the menu it belongs to. */
    private static TypeSpec menuBar() {
        final Members bar = new Members("MenuBar");
        bar.made();
        bar.drawn("Add", STRING, STRING);
        bar.drawn("Clear");
        bar.valueOnObject(STRING, "Picked", MemberKind.PROCESS, CallCost.FREE);
        bar.valueOnObject(STRING, "PickedMenu", MemberKind.PROCESS, CallCost.FREE);
        bar.told("OnPick");
        return new TypeSpec(UI, "MenuBar", WIDGET, bar.members);
    }

    /**
     * A row of buttons along a window, each a picture with its words: Add takes the picture's name (refresh, export,
     * new, open, save, delete, cut, copy, paste, search, settings) and the words; OnPick tells which was pressed.
     */
    private static TypeSpec toolBar() {
        final Members bar = new Members("ToolBar");
        bar.made();
        bar.drawn("Add", STRING, STRING);
        bar.drawn("Clear");
        bar.valueOnObject(STRING, "Picked", MemberKind.PROCESS, CallCost.FREE);
        bar.told("OnPick");
        return new TypeSpec(UI, "ToolBar", WIDGET, bar.members);
    }

    /** The menu a widget opens when it is clicked with the other button, made for that widget. */
    private static TypeSpec contextMenu() {
        final Members menu = new Members("ContextMenu");
        menu.made(WIDGET);
        menu.drawn("Add", STRING);
        menu.drawn("Clear");
        menu.valueOnObject(STRING, "Picked", MemberKind.PROCESS, CallCost.FREE);
        menu.told("OnPick");
        return new TypeSpec(UI, "ContextMenu", WIDGET, menu.members);
    }

    /** The bar along the bottom of a window: a line, and a few sections at its right. */
    private static TypeSpec statusBar() {
        final Members bar = new Members("StatusBar");
        bar.made();
        bar.made(STRING);
        bar.drawnValue(STRING, "Text");
        bar.drawn("Add", STRING);
        bar.drawn("Clear");
        return new TypeSpec(UI, "StatusBar", WIDGET, bar.members);
    }

    /** A picture read from the machine's disk, a Pix image as the paint program saves them. */
    private static TypeSpec image() {
        final Members image = new Members("Image");
        image.made();
        image.made(STRING);
        image.drawnValue(STRING, "Path");
        return new TypeSpec(UI, "Image", WIDGET, image.members);
    }

    /** A line drawn through the numbers added to it, the newest at the right, between a least and a most. */
    private static TypeSpec chart() {
        final Members chart = new Members("Chart");
        chart.made();
        chart.made(INT, INT);
        chart.drawnValue(STRING, "Text");
        chart.drawnValue(INT, "Least");
        chart.drawnValue(INT, "Most");
        chart.drawn("Add", DOUBLE);
        chart.drawn("Clear");
        chart.valueOnObject(INT, "Count", MemberKind.PROCESS, CallCost.FREE);
        return new TypeSpec(UI, "Chart", WIDGET, chart.members);
    }

    /** Lines one under another, the newest at the bottom, a line saying WARN or ERROR picked out as such. */
    private static TypeSpec logView() {
        final Members log = new Members("LogView");
        log.made();
        log.drawn("Add", STRING);
        log.drawn("Clear");
        log.valueOnObject(INT, "Count", MemberKind.PROCESS, CallCost.FREE);
        log.drawnValue(BOOL, MONOSPACED);
        return new TypeSpec(UI, "LogView", WIDGET, log.members);
    }

    /**
     * A sheet of letters all as wide as each other, each in one of a canvas's sixteen colours on another: a game, a
     * map or a chart drawn in letters. A call writes a run of them at the price of a draw, however long it is, and only
     * the rows that changed go to whoever is looking.
     */
    private static TypeSpec textGrid() {
        final Members grid = new Members("TextGrid");
        grid.made(INT, INT);
        grid.drawn("Put", INT, INT, STRING, INT);
        grid.drawn("Put", INT, INT, STRING, INT, INT);
        grid.drawn("Fill", INT, INT, INT, INT, INT);
        grid.drawn("Clear", INT);
        grid.drawn("Scroll", INT);
        grid.onObject(VOID, "Present", MemberKind.PROCESS, CallCost.FREE);
        grid.valueOnObject(INT, "Columns", MemberKind.PROCESS, CallCost.FREE);
        grid.valueOnObject(INT, "Rows", MemberKind.PROCESS, CallCost.FREE);
        grid.valueOnObject(INT, "ClickX", MemberKind.PROCESS, CallCost.FREE);
        grid.valueOnObject(INT, "ClickY", MemberKind.PROCESS, CallCost.FREE);
        grid.told("OnClick");
        return new TypeSpec(UI, "TextGrid", WIDGET, grid.members);
    }

    /** The system's own dialog for picking a file to open, or a place and a name to save one under. */
    private static TypeSpec fileDialog(final String name) {
        final Members dialog = new Members(name);
        dialog.made();
        dialog.made(STRING);
        dialog.drawnValue(STRING, "Title");
        dialog.drawnValue(STRING, "Path");
        dialog.drawnValue(STRING, "Filter");
        if ("SaveFileDialog".equals(name)) {
            dialog.drawnValue(STRING, "Name");
        }
        dialog.onObject(VOID, "Show", MemberKind.PROCESS, CallCost.of(SigmaCosts.WRITE), "Window");
        dialog.told("OnChoose");
        dialog.told("OnCancel");
        return new TypeSpec(UI, name, WIDGET, dialog.members);
    }

    /** One slot holding an item, shown as the game shows it, by the item's id and how many. */
    private static TypeSpec itemSlot() {
        final Members slot = new Members("ItemSlot");
        slot.made();
        slot.made(STRING);
        slot.made(STRING, INT);
        slot.drawnValue(STRING, "Item");
        slot.drawnValue(INT, "Amount");
        slot.told("OnClick");
        return new TypeSpec(UI, "ItemSlot", WIDGET, slot.members);
    }

    /** A grid of items with a search line above it, the player picking one. */
    private static TypeSpec itemPicker() {
        final Members picker = new Members("ItemPicker");
        picker.made();
        picker.drawn("Add", STRING);
        picker.drawn("Clear");
        picker.valueOnObject(INT, "Count", MemberKind.PROCESS, CallCost.FREE);
        picker.drawnValue(INT, "Selected");
        picker.valueOnObject(STRING, "Picked", MemberKind.PROCESS, CallCost.FREE);
        picker.told("OnSelect");
        return new TypeSpec(UI, "ItemPicker", WIDGET, picker.members);
    }

    /** One operation of the network as it stands: what was asked, how it stands, how far it has gone and where. */
    private static TypeSpec operationView() {
        final Members view = new Members("OperationView");
        view.made();
        view.drawn("Show", "OperationInfo");
        view.drawnValue(STRING, "Text");
        view.drawnValue(STRING, "State");
        view.drawnValue(LONG, "Done");
        view.drawnValue(LONG, "Total");
        view.drawnValue(STRING, "Computer");
        return new TypeSpec(UI, "OperationView", WIDGET, view.members);
    }

    private static TypeSpec componentAction() {
        final Members action = new Members("ComponentAction");
        action.recordValue(STRING, "Name");
        action.recordValue(OBJECT, "Value");
        return new TypeSpec(UI, "ComponentAction", action.members);
    }

    /**
     * A component of a kind a mod adds, named by its id: it holds any value the program hands it, as a copy, and
     * tells the program what a player did to it as a name and a value. Handing it a value costs a draw and more for
     * every kilobyte of it, since every viewer of the window is sent it.
     */
    private static TypeSpec genericComponent() {
        final Members component = new Members("GenericComponent");
        component.made(STRING);
        component.valueOnObject(STRING, "Kind", MemberKind.PROCESS, CallCost.FREE);
        component.dataValue(OBJECT, "Data");
        component.onObject(VOID, "OnAction", MemberKind.PROCESS, CallCost.FREE, "Action<ComponentAction>");
        return new TypeSpec(UI, "GenericComponent", WIDGET, component.members);
    }

    /**
     * The machine's sound. A beep comes out of the speaker inside the case and cuts the one before it off; a tune plays
     * through the sound card in the card's own voice, a note of a chord to each of its voices, or from the case on a
     * machine with none; a recording from the machine's disks comes out of its monitors and speakers as its system
     * says. Everything takes voices of the hardware, and a sound that finds none free takes the oldest sound's.
     *
     * <p>A tune is written as notes one after another, each by its name or its pitch in hertz, or R for a rest, several
     * played together joined by a plus, each lasting as many milliseconds as written after a colon:
     * {@code "C4:250 E4 G4 C4+E4+G4:500"}. A tune that holds something that is no note stops the program, naming it.
     * Playing makes the machine read the song from its disk, which is why it costs a read.
     */
    private static TypeSpec sound() {
        final Members sound = new Members("Sound");
        sound.onType(VOID, "Beep", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), INT, INT);
        sound.onType(BOOL, "Tones", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        sound.onType(BOOL, "Play", MemberKind.WORLD, CallCost.of(SigmaCosts.READ), STRING);
        sound.onType(VOID, "Stop", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        return new TypeSpec(SOUND, "Sound", sound.members);
    }

    /**
     * One of the speakers linked to the machine, found by the name its owner gave it, or null when none is called so. A
     * recording played on it comes out of it alone, whatever the system chose to play through.
     */
    private static TypeSpec speaker() {
        final Members speaker = new Members("Speaker");
        speaker.onType("Speaker", "Named", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        speaker.recordValue(STRING, "Name");
        speaker.onObject(BOOL, "Play", MemberKind.WORLD, CallCost.of(SigmaCosts.READ), STRING);
        return new TypeSpec(SOUND, "Speaker", speaker.members);
    }

    /**
     * One of the Redstone Interfaces linked to the machine, found by the name it answers to, or null when none does.
     * {@code In()} makes it read and {@code Out(n)} makes it emit {@code n}, from 0 to 15, each marked on it with the
     * program that set it and handing it back; {@code Level()} is the strength it reads while it reads and emits while
     * it emits, and 0 while nothing powers it: {@code redstone("Gate").Out(15);}.
     */
    private static TypeSpec redstone() {
        final Members redstone = new Members("Redstone");
        redstone.onType("Redstone", "Named", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        redstone.recordValue(STRING, "Name");
        redstone.onObject("Redstone", "In", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        redstone.onObject("Redstone", "Out", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), INT);
        redstone.onObject(INT, "Level", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        return new TypeSpec(MACHINE, "Redstone", redstone.members);
    }

    /**
     * One of the Rotational Interfaces linked to the machine, a block for Create, found by the name it answers to, or
     * null when none does. {@code Drive(rpm, su)} turns its shaft at {@code rpm} giving {@code su} of stress capacity,
     * and {@code Read()} makes it read; each hands it back. {@code Speed} is the speed its shaft turns at, in RPM;
     * {@code Stress} and {@code Capacity} the stress its network carries and the capacity it has, in su; and
     * {@code Overstressed} whether it is overstressed: {@code rotation("North lift").Drive(64, 2048);}.
     */
    private static TypeSpec rotation() {
        final Members rotation = new Members("Rotation");
        final CallCost glance = CallCost.of(SigmaCosts.GLANCE);
        rotation.onType("Rotation", "Named", MemberKind.WORLD, glance, STRING);
        rotation.recordValue(STRING, "Name");
        rotation.onObject("Rotation", "Drive", MemberKind.WORLD, glance, INT, LONG);
        rotation.onObject("Rotation", "Read", MemberKind.WORLD, glance);
        rotation.valueOnObject(INT, "Speed", MemberKind.WORLD, glance);
        rotation.valueOnObject(LONG, "Stress", MemberKind.WORLD, glance);
        rotation.valueOnObject(LONG, "Capacity", MemberKind.WORLD, glance);
        rotation.valueOnObject(BOOL, "Overstressed", MemberKind.WORLD, glance);
        return new TypeSpec(EXTERNAL_CREATE, "Rotation", rotation.members);
    }

    /**
     * One of the Rotational Scanners linked to the machine, found by its name, or null: what it last read of the
     * kinetic network it stands in. {@code Blocks} is how many blocks the network has, {@code Speed} the speed of its
     * shaft, {@code Stress} and {@code Capacity} the network's, and {@code Overstressed} whether it is:
     * {@code scanner("Mill").Stress}.
     */
    private static TypeSpec scanner() {
        final Members scanner = new Members("Scanner");
        final CallCost glance = CallCost.of(SigmaCosts.GLANCE);
        scanner.onType("Scanner", "Named", MemberKind.WORLD, glance, STRING);
        scanner.recordValue(STRING, "Name");
        scanner.valueOnObject(INT, "Blocks", MemberKind.WORLD, glance);
        scanner.valueOnObject(INT, "Speed", MemberKind.WORLD, glance);
        scanner.valueOnObject(LONG, "Stress", MemberKind.WORLD, glance);
        scanner.valueOnObject(LONG, "Capacity", MemberKind.WORLD, glance);
        scanner.valueOnObject(BOOL, "Overstressed", MemberKind.WORLD, glance);
        return new TypeSpec(EXTERNAL_CREATE, "Scanner", scanner.members);
    }

    /**
     * A train of Create's that a Station Monitor linked to the machine watches, found by its name, or null.
     * {@code Hold()} keeps it at its platform and {@code Release()} lets it go, each handing it back;
     * {@code Send()} sends it on now, and {@code Destination(entry, station)} points the journey of its schedule's
     * entry, counted from 1, at another station, each saying whether it did. {@code AtPlatform}, {@code Held},
     * {@code Eta} (seconds until it arrives, -1 when unknown) and {@code Carriages} read it:
     * {@code train("Ore Express").Hold();}.
     */
    private static TypeSpec train() {
        final Members train = new Members("Train");
        final CallCost glance = CallCost.of(SigmaCosts.GLANCE);
        train.onType("Train", "Named", MemberKind.WORLD, glance, STRING);
        train.recordValue(STRING, "Name");
        train.onObject("Train", "Hold", MemberKind.WORLD, glance);
        train.onObject("Train", "Release", MemberKind.WORLD, glance);
        train.onObject(BOOL, "Send", MemberKind.WORLD, glance);
        train.onObject(BOOL, "Destination", MemberKind.WORLD, glance, INT, STRING);
        train.valueOnObject(BOOL, "AtPlatform", MemberKind.WORLD, glance);
        train.valueOnObject(BOOL, "Held", MemberKind.WORLD, glance);
        train.valueOnObject(INT, "Eta", MemberKind.WORLD, glance);
        train.valueOnObject(INT, "Carriages", MemberKind.WORLD, glance);
        return new TypeSpec(EXTERNAL_CREATE, "Train", train.members);
    }

    /**
     * A Logistics Uplink of the machine's network, found by its name, or null: the door to Create's logistics network.
     * {@code Order(item, amount)} orders from Create, packed for its Packager's address, saying whether it went out;
     * {@code Keep(n)} sets how many of each it keeps, handing it back; {@code Stock(item)} is how many Create holds:
     * {@code uplink("Depot uplink").Order("copper_ingot", 64);}.
     */
    private static TypeSpec uplink() {
        final Members uplink = new Members("Uplink");
        final CallCost glance = CallCost.of(SigmaCosts.GLANCE);
        uplink.onType("Uplink", "Named", MemberKind.WORLD, glance, STRING);
        uplink.recordValue(STRING, "Name");
        uplink.onObject(BOOL, "Order", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING, LONG);
        uplink.onObject("Uplink", "Keep", MemberKind.WORLD, glance, LONG);
        uplink.onObject(LONG, "Stock", MemberKind.WORLD, glance, STRING);
        return new TypeSpec(EXTERNAL_CREATE, "Uplink", uplink.members);
    }

    /**
     * Whether another mod is installed, for each namespace of {@code External}: {@code Create.Present},
     * {@code ComputerCraft.Present}, {@code MeNetwork.Present}, {@code RsNetwork.Present}. A program asks before it
     * reaches for the mod, since a call into one that is not installed stops it, saying so.
     */
    private static TypeSpec present(final String namespace, final String type) {
        final Members mod = new Members(type);
        mod.valueOnType(BOOL, "Present", MemberKind.WORLD, CallCost.FREE);
        return new TypeSpec(namespace, type, mod.members);
    }

    /**
     * Another mod's storage network the machine's network reaches through the Network Bridge nearest it, found with
     * {@code Nearest()} or null: Applied Energistics 2's ME system ({@code MeNetwork}) or Refined Storage's
     * ({@code RsNetwork}). {@code Count(item)} is how many it holds, {@code Items()} everything it holds,
     * {@code Craft(item, n)} asks it to craft, what it makes coming to our network, {@code Insert} and
     * {@code Extract} move items from our network into it and back, {@code Energy} is what it has stored, and an ME
     * system's {@code CraftingCpus()} its crafting processors: {@code MeNetwork.Nearest().Craft("torch", 64);}.
     */
    private static TypeSpec storageNetwork(final String namespace, final String type, final String stack,
                                           final String job, final boolean cpus) {
        final Members grid = new Members(type);
        final CallCost glance = CallCost.of(SigmaCosts.GLANCE_NETWORK);
        grid.valueOnType(BOOL, "Present", MemberKind.WORLD, CallCost.FREE);
        grid.onType(type, "Nearest", MemberKind.WORLD, glance);
        grid.onObject(LONG, "Count", MemberKind.WORLD, glance, STRING);
        grid.onObject("List<" + stack + ">", "Items", MemberKind.WORLD, glance);
        grid.onObject(job, "Craft", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING, INT);
        grid.onObject(INT, "Insert", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING, INT);
        grid.onObject(INT, "Extract", MemberKind.WORLD, CallCost.of(SigmaCosts.WRITE), STRING, INT);
        grid.valueOnObject(DOUBLE, "Energy", MemberKind.WORLD, glance);
        if (cpus) {
            grid.onObject("List<MeCpu>", "CraftingCpus", MemberKind.WORLD, glance);
        }
        return new TypeSpec(namespace, type, grid.members);
    }

    /** One kind of item another mod's storage network holds, and how many. */
    private static TypeSpec storedStack(final String namespace, final String type) {
        final Members stack = new Members(type);
        stack.recordValue(STRING, "Item");
        stack.recordValue(LONG, "Amount");
        return new TypeSpec(namespace, type, stack.members);
    }

    /** One of an ME system's crafting processors: its name, whether it is busy, and its storage in bytes. */
    private static TypeSpec meCpu() {
        final Members cpu = new Members("MeCpu");
        cpu.recordValue(STRING, "Name");
        cpu.recordValue(BOOL, "Busy");
        cpu.recordValue(LONG, "Bytes");
        return new TypeSpec(EXTERNAL_AE2, "MeCpu", cpu.members);
    }

    /**
     * A craft asked of another mod's storage network: what was asked and how many, then, read as it goes, whether it is
     * {@code Done}, how many it has {@code Brought} to our network so far, and why it failed, when it did.
     */
    private static TypeSpec craftJob(final String namespace, final String type) {
        final Members job = new Members(type);
        final CallCost glance = CallCost.of(SigmaCosts.GLANCE);
        job.recordValue(LONG, "Id");
        job.recordValue(STRING, "Item");
        job.recordValue(LONG, "Amount");
        job.valueOnObject(BOOL, "Done", MemberKind.WORLD, glance);
        job.valueOnObject(LONG, "Brought", MemberKind.WORLD, glance);
        job.valueOnObject(STRING, "Failure", MemberKind.WORLD, glance);
        return new TypeSpec(namespace, type, job.members);
    }

    /**
     * A bus of the machine's network, found by the name its owner gave it, or null when none is called so. Each setting
     * is set as its window sets it, refused where the bus's era cannot be set to it, and marked on the bus with the
     * program that set it; each hands the bus back, so they are written one after another:
     * {@code bus("Ore in").Keep(16).Max(64);}. A filter of several items is one text, the items parted by commas.
     */
    private static TypeSpec bus() {
        final Members bus = new Members("Bus");
        bus.onType("Bus", "Named", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), STRING);
        bus.recordValue(STRING, "Name");
        final CallCost set = CallCost.of(SigmaCosts.GLANCE_NETWORK);
        for (final String toggle : List.of("On", "Off", "Continuous", "OnDemand", "ReadWrite", "ReadOnly",
                "WriteOnly")) {
            bus.onObject("Bus", toggle, MemberKind.WORLD, set);
        }
        for (final String listed : List.of("Only", "AllBut", "Tag")) {
            bus.onObject("Bus", listed, MemberKind.WORLD, set, STRING);
        }
        for (final String count : List.of("Keep", "Max", "Priority")) {
            bus.onObject("Bus", count, MemberKind.WORLD, set, INT);
        }
        bus.onObject("Bus", "Fuzzy", MemberKind.WORLD, set, BOOL);
        bus.onObject("Bus", "WhenStock", MemberKind.WORLD, set, STRING, INT);
        bus.onObject("Bus", "WhenStockTag", MemberKind.WORLD, set, STRING, INT);
        bus.onObject("Bus", "Between", MemberKind.WORLD, set, INT, INT);
        bus.onObject("Bus", "After", MemberKind.WORLD, set, "Bus");
        bus.onObject("BusItem", "Item", MemberKind.WORLD, set, STRING);
        return new TypeSpec(NETWORK, "Bus", bus.members);
    }

    /** One item a Transition bus lists, whose own keep and max are set as the bus's are. */
    private static TypeSpec busItem() {
        final Members item = new Members("BusItem");
        item.recordValue(STRING, "Bus");
        item.recordValue(STRING, "Item");
        item.onObject("BusItem", "Keep", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), INT);
        item.onObject("BusItem", "Max", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), INT);
        return new TypeSpec(NETWORK, "BusItem", item.members);
    }

    /**
     * A Crafting Interface of the machine's crafting network, found by the name its window gives it, or null when none
     * is called so. Each setting is set as its window sets it, marked on it with the program that set it, and hands it
     * back: {@code craftInterface("Kiln A").Exclusive(true).MaxJobs(4);}. {@code Route} sends one input of a pattern it
     * holds through one router of its own cable, named by the pattern and the input; a null router routes that input by
     * the routers' filters again.
     */
    private static TypeSpec craftInterface() {
        final Members part = new Members("CraftInterface");
        part.onType("CraftInterface", "Named", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), STRING);
        part.recordValue(STRING, "Name");
        final CallCost set = CallCost.of(SigmaCosts.GLANCE_NETWORK);
        part.onObject("CraftInterface", "Exclusive", MemberKind.WORLD, set, BOOL);
        part.onObject("CraftInterface", "MaxJobs", MemberKind.WORLD, set, INT);
        part.onObject("CraftInterface", "Pause", MemberKind.WORLD, set);
        part.onObject("CraftInterface", "Resume", MemberKind.WORLD, set);
        part.onObject("CraftInterface", "Route", MemberKind.WORLD, set, STRING, STRING, "CraftRouter");
        return new TypeSpec(NETWORK, "CraftInterface", part.members);
    }

    /**
     * A Crafting Input Router of the machine's crafting network, by its name, or null: its filter set as a bus's is,
     * which decides the inputs it carries, an empty one taking anything: {@code craftRouter("North").Only("gravel");}.
     */
    private static TypeSpec craftRouter() {
        final Members router = new Members("CraftRouter");
        router.onType("CraftRouter", "Named", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE_NETWORK), STRING);
        router.recordValue(STRING, "Name");
        final CallCost set = CallCost.of(SigmaCosts.GLANCE_NETWORK);
        for (final String listed : List.of("Only", "AllBut", "Tag")) {
            router.onObject("CraftRouter", listed, MemberKind.WORLD, set, STRING);
        }
        router.onObject("CraftRouter", "Any", MemberKind.WORLD, set);
        router.onObject("CraftRouter", "Fuzzy", MemberKind.WORLD, set, BOOL);
        return new TypeSpec(NETWORK, "CraftRouter", router.members);
    }

    /*
     * System.OS (computers/docs/design/player-systems.md): what an operating system a player writes declares itself
     * with and runs on. The work the machine does for it, drawing, files and windows, costs it nothing more than the
     * call; what it starts costs what any program pays.
     */

    private static TypeSpec era() {
        final Members era = new Members("Era");
        for (final String name : ERAS) {
            era.knownOnType("Era", name);
        }
        era.recordValue(STRING, "Name");
        return new TypeSpec(OS, "Era", era.members);
    }

    private static TypeSpec isa() {
        final Members isa = new Members("Isa");
        for (final String name : ISAS) {
            isa.knownOnType("Isa", name);
        }
        isa.recordValue(STRING, "Name");
        return new TypeSpec(OS, "Isa", isa.members);
    }

    /*
     * The kernel a system stands on: one of the mod's, by its name, or one of its own, each policy chosen. The drivers
     * are named in one text, "text, graphics, sound", since a list written out is not a value the compiler knows.
     */
    private static TypeSpec kernel() {
        final Members kernel = new Members("Kernel");
        kernel.knownCall(true, "Kernel", "Of", STRING);
        kernel.knownCall(true, "Kernel", "Own");
        kernel.knownCall(false, "Kernel", "Scheduler", STRING);
        kernel.knownCall(false, "Kernel", "Scheduler", STRING, INT);
        kernel.knownCall(false, "Kernel", "FileSystem", STRING);
        kernel.knownCall(false, "Kernel", "Drivers", STRING);
        kernel.knownCall(false, "Kernel", "MemoryRule", STRING);
        kernel.knownCall(false, "Kernel", "Shell", STRING);
        kernel.recordValue(STRING, "Name");
        return new TypeSpec(OS, "Kernel", kernel.members);
    }

    /** The names of the keys that write nothing, each the code an event of the input carries. */
    private static TypeSpec keys() {
        final Members keys = new Members("Keys");
        for (final KeyName key : KEYS) {
            keys.knownOnType(INT, key.name());
        }
        return new TypeSpec(OS, "Keys", keys.members);
    }

    /** A key, a character, the mouse moving or a click, as it comes from the monitor to the system. */
    private static TypeSpec inputEvent() {
        final Members event = new Members("InputEvent");
        event.recordValue(STRING, "Kind");
        event.recordValue(INT, "Key");
        event.recordValue(STRING, "Char");
        event.recordValue(INT, "X");
        event.recordValue(INT, "Y");
        event.recordValue(INT, "Button");
        return new TypeSpec(OS, "InputEvent", event.members);
    }

    /** The monitor's text screen, which a system with no desktop and a shell of its own writes on. */
    private static TypeSpec screen() {
        final Members screen = new Members("Screen");
        screen.onType(VOID, "Write", MemberKind.WORLD, CallCost.FREE, STRING);
        screen.onType(VOID, "WriteLine", MemberKind.WORLD, CallCost.FREE, STRING);
        screen.onType(VOID, "Clear", MemberKind.WORLD, CallCost.FREE);
        screen.onType(VOID, "Cursor", MemberKind.WORLD, CallCost.FREE, INT, INT);
        screen.onType(VOID, "Colours", MemberKind.WORLD, CallCost.FREE, STRING, STRING);
        screen.valueOnType(INT, "Columns", MemberKind.WORLD, CallCost.FREE);
        screen.valueOnType(INT, "Rows", MemberKind.WORLD, CallCost.FREE);
        return new TypeSpec(OS, "Screen", screen.members);
    }

    /** The keyboard and the mouse: the events come to the system's OnInput, and Focus hands them to a program. */
    private static TypeSpec input() {
        final Members input = new Members("Input");
        input.onType(VOID, "Focus", MemberKind.WORLD, CallCost.FREE, "Process");
        return new TypeSpec(OS, "Input", input.members);
    }

    private static TypeSpec processes() {
        final Members processes = new Members("Processes");
        processes.onType("Process", "Start", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        processes.onType("Process", "Start", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING, STRINGS);
        processes.onType(VOID, "Stop", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), INT, STRING);
        processes.onType("List<ProcessInfo>", "List", MemberKind.WORLD, CallCost.of(SigmaCosts.GATHER));
        processes.onType(VOID, "SetPriority", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), INT, STRING);
        processes.onType(VOID, "Yield", MemberKind.PROCESS, CallCost.FREE);
        processes.valueOnType("Process", "Current", MemberKind.PROCESS, CallCost.FREE);
        return new TypeSpec(OS, "Processes", processes.members);
    }

    /** The disk the system is on, beyond what File reads and writes: its room, and the other disks it mounts. */
    private static TypeSpec disk() {
        final Members disk = new Members("Disk");
        disk.valueOnType(LONG, "FreeMb", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        disk.valueOnType(LONG, "SizeMb", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        disk.onType(STRINGS, "Mounted", MemberKind.WORLD, CallCost.of(SigmaCosts.GATHER));
        return new TypeSpec(OS, "Disk", disk.members);
    }

    /** What the machine's memory holds and has free, and the answers a system gives when it runs out. */
    private static TypeSpec memory() {
        final Members memory = new Members("Memory");
        memory.valueOnType(INT, "TotalMb", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        memory.valueOnType(INT, "FreeMb", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE));
        memory.onType(INT, "HeldBy", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), INT);
        memory.onType(STRINGS, "Ledger", MemberKind.WORLD, CallCost.of(SigmaCosts.GATHER));
        memory.knownOnType(INT, "Refuse");
        memory.knownOnType(INT, "GoDown");
        /*
         * The program's own raw memory, which pointers reach (computers/docs/design/sigma.md): taking a block and
         * giving it back cost what new and dispose cost, and moving, setting and comparing bytes cost by how many there
         * are. The values go in C's order, so malloc, memcpy and the rest are these calls under their old names.
         */
        memory.onType(VOID_POINTER, "Alloc", MemberKind.PROCESS, CallCost.FREE, LONG);
        memory.onType(VOID_POINTER, "AllocZeroed", MemberKind.PROCESS, CallCost.FREE, LONG, LONG);
        memory.onType(VOID_POINTER, "Resize", MemberKind.PROCESS, CallCost.FREE, VOID_POINTER, LONG);
        memory.onType(VOID, "Free", MemberKind.PROCESS, CallCost.FREE, VOID_POINTER);
        memory.onType(VOID, "Copy", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, VOID_POINTER, VOID_POINTER, LONG);
        memory.onType(VOID, "Fill", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, VOID_POINTER, INT, LONG);
        memory.onType(INT, "Compare", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, VOID_POINTER, VOID_POINTER, LONG);
        /*
         * Text and characters in memory, which is all the new Σ has for text (computers/docs/SIGMA.md): text put in
         * memory with its zero after it, characters read up to their zero, and text copied into an array of them.
         */
        memory.onType(CHAR_POINTER, "PutText", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, STRING);
        memory.onType(STRING, "ReadText", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, CHAR_POINTER);
        memory.onType(VOID, "CopyText", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, CHAR_POINTER, STRING, LONG);
        // C's own calls on characters in memory, which write into them: strcpy, strncpy and strcat.
        memory.onType(CHAR_POINTER, "TextCopy", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, CHAR_POINTER,
                CHAR_POINTER);
        memory.onType(CHAR_POINTER, "TextCopyN", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, CHAR_POINTER,
                CHAR_POINTER, INT);
        memory.onType(CHAR_POINTER, "TextJoin", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, CHAR_POINTER,
                CHAR_POINTER);
        memory.onType(INT, "TextLength", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, CHAR_POINTER);
        memory.onType(CHAR_POINTER, "TextFind", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, CHAR_POINTER,
                CHAR_POINTER);
        memory.onType(INT, "WriteText", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, CHAR_POINTER, STRING);
        // C's fgets: the next line of a file the program opened, written into its characters.
        memory.onType(CHAR_POINTER, "ReadLineInto", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, CHAR_POINTER, INT,
                "FILE");
        /*
         * The rows of the network's stock written into an array of the player's own struct: where each row starts,
         * where its name lies and how many characters it holds, where its amount lies and how wide it is. The
         * compiler works those out from the struct; bus_items is how a program writes it.
         */
        memory.onType(INT, "PutStock", MemberKind.PROCESS, SigmaCosts.RAW_BYTES, VOID_POINTER, INT, INT, INT, INT,
                INT, INT, "List<StockInfo>");
        return new TypeSpec(OS, "Memory", memory.members);
    }

    /** Programs run as services, up while the system is: the registered ones come up at boot, in order. */
    private static TypeSpec services() {
        final Members services = new Members("Services");
        services.onType(VOID, "Register", MemberKind.WORLD, CallCost.FREE, STRING, STRING);
        services.onType(BOOL, "Start", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        services.onType(BOOL, "Stop", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        services.onType(STRING, "Status", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        return new TypeSpec(OS, "Services", services.members);
    }

    private static TypeSpec device() {
        final Members device = new Members("Device");
        device.recordValue(STRING, "Name");
        device.recordValue(STRING, "Class");
        return new TypeSpec(OS, "Device", device.members);
    }

    /** The devices the machine has, and whether the system drives each class of them. */
    private static TypeSpec drivers() {
        final Members drivers = new Members("Drivers");
        drivers.onType("List<Device>", "Devices", MemberKind.WORLD, CallCost.of(SigmaCosts.GATHER));
        drivers.onType(BOOL, "Has", MemberKind.WORLD, CallCost.of(SigmaCosts.GLANCE), STRING);
        return new TypeSpec(OS, "Drivers", drivers.members);
    }

    /** What the screen shows while the system comes up. */
    private static TypeSpec boot() {
        final Members boot = new Members("Boot");
        boot.onType(VOID, "Line", MemberKind.WORLD, CallCost.FREE, STRING);
        boot.onType(VOID, "Logo", MemberKind.WORLD, CallCost.FREE, STRING);
        boot.onType(VOID, "Progress", MemberKind.WORLD, CallCost.FREE, INT);
        boot.onType(VOID, "Done", MemberKind.WORLD, CallCost.FREE);
        return new TypeSpec(OS, "Boot", boot.members);
    }

    /** Bringing the machine down on a crash page with the system's own message, and what that page looks like. */
    private static TypeSpec panic() {
        final Members panic = new Members("Panic");
        panic.onType(VOID, "Halt", MemberKind.WORLD, CallCost.FREE, STRING);
        panic.onType(VOID, "Page", MemberKind.WORLD, CallCost.FREE, STRING);
        panic.onType(VOID, "Colours", MemberKind.WORLD, CallCost.FREE, STRING, STRING);
        panic.onType(VOID, "RebootAfter", MemberKind.WORLD, CallCost.FREE, INT);
        return new TypeSpec(OS, "Panic", panic.members);
    }

    /** The desktop the system starts: one of the mod's desktop packages, or a player's. */
    private static TypeSpec desktop() {
        final Members desktop = new Members("Desktop");
        desktop.onType(VOID, "Start", MemberKind.WORLD, CallCost.FREE, STRING);
        desktop.onType(VOID, "Stop", MemberKind.WORLD, CallCost.FREE);
        desktop.valueOnType(STRING, "Current", MemberKind.WORLD, CallCost.FREE);
        return new TypeSpec(OS, "Desktop", desktop.members);
    }

    /**
     * The machine's hardware, as the parts of a system of the player's own reach it from the new Σ with
     * {@code use kernel;} (computers/docs/design/player-systems.md): its ports, the line typed at its keyboard, what
     * it has of memory, disk and network, the programs it runs, and the system's own calls into its kernel.
     */
    private static TypeSpec hardware() {
        final Members hardware = new Members("Hardware");
        hardware.onType(INT, "In", MemberKind.WORLD, CallCost.FREE, INT);
        hardware.onType(VOID, "Out", MemberKind.WORLD, CallCost.FREE, INT, INT);
        hardware.onType(VOID, "TtyPush", MemberKind.WORLD, CallCost.FREE, "char");
        hardware.onType(LONG, "MemoryKb", MemberKind.WORLD, CallCost.FREE);
        hardware.onType(LONG, "DiskMb", MemberKind.WORLD, CallCost.FREE);
        hardware.onType(STRING, "DiskLabel", MemberKind.WORLD, CallCost.FREE);
        hardware.onType(STRING, "NetName", MemberKind.WORLD, CallCost.FREE);
        hardware.onType(INT, "TaskCount", MemberKind.WORLD, CallCost.FREE);
        hardware.onType(INT, "TaskPid", MemberKind.WORLD, CallCost.FREE, INT);
        hardware.onType(INT, "Spawn", MemberKind.WORLD, CallCost.of(SigmaCosts.SUBMIT), STRING);
        hardware.onType(VOID, "Focus", MemberKind.WORLD, CallCost.FREE, INT);
        hardware.onType(INT, "Syscall", MemberKind.WORLD, CallCost.FREE, INT, INT, INT, INT);
        hardware.onType(VOID, "BootProgress", MemberKind.WORLD, CallCost.FREE, INT);
        hardware.onType(VOID, "BootDone", MemberKind.WORLD, CallCost.FREE);
        return new TypeSpec(KERNEL, "Hardware", hardware.members);
    }

    /**
     * What a telephone answers the app a player wrote that runs on it, which the phone library is written on: what its
     * player lets the app do, asked the first time, where it is, the veins around, its camera, its notifications, what
     * the app keeps on it, and what it is itself. A computer answers for one in Virtual Studio's emulator.
     */
    private static TypeSpec handset() {
        final Members handset = new Members("Handset");
        final CallCost glance = CallCost.of(SigmaCosts.GLANCE);
        final CallCost write = CallCost.of(SigmaCosts.WRITE);
        // What was said to that: 0 while nobody has said, 1 for yes, 2 for no.
        handset.onType(INT, "Ask", MemberKind.WORLD, glance, STRING);
        for (final String whole : List.of("X", "Y", "Z", "Battery", "Width", "Height")) {
            handset.valueOnType(INT, whole, MemberKind.WORLD, glance);
        }
        for (final String said : List.of("Dimension", "Biome", "Model", "System", "Owner")) {
            handset.valueOnType(STRING, said, MemberKind.WORLD, glance);
        }
        for (final String whether : List.of("Dark", "Online", "Shown", "CameraOpen")) {
            handset.valueOnType(BOOL, whether, MemberKind.WORLD, glance);
        }
        handset.onType("List<VeinInfo>", "Veins", MemberKind.WORLD, CallCost.perRow(SigmaCosts.READ), INT);
        handset.onType(BOOL, "OpenCamera", MemberKind.WORLD, write);
        handset.onType("PhotoInfo", "Photo", MemberKind.WORLD, glance);
        handset.onType(BOOL, "Notify", MemberKind.WORLD, write, STRING, STRING);
        handset.onType(BOOL, "Keep", MemberKind.WORLD, write, STRING, STRING);
        handset.onType(STRING, "Kept", MemberKind.WORLD, glance, STRING);
        handset.onType(BOOL, "Forget", MemberKind.WORLD, write, STRING);
        handset.onType(STRINGS, "KeptKeys", MemberKind.WORLD, CallCost.perRow(SigmaCosts.GLANCE));
        handset.onType(VOID, "Background", MemberKind.WORLD, glance, BOOL);
        // The app's window is its screen from now on.
        handset.onType(VOID, "Screen", MemberKind.WORLD, glance, "Window");
        handset.onType(VOID, "Close", MemberKind.WORLD, glance);
        return new TypeSpec(PHONE, "Handset", handset.members);
    }

    private static TypeSpec veinInfo() {
        final Members vein = new Members("VeinInfo");
        vein.recordValue(STRING, "Ore");
        vein.recordValue(INT, "Distance");
        vein.recordValue(STRING, "Direction");
        vein.recordValue(INT, "Strength");
        return new TypeSpec(PHONE, "VeinInfo", vein.members);
    }

    private static TypeSpec photoInfo() {
        final Members photo = new Members("PhotoInfo");
        photo.recordValue(INT, "Number");
        photo.recordValue(INT, "Width");
        photo.recordValue(INT, "Height");
        return new TypeSpec(PHONE, "PhotoInfo", photo.members);
    }

    /** Gathers the members of one type, in the order they are declared. */
    private static final class Members {

        private final String owner;
        private final List<IMemberSpec> members = new ArrayList<>();

        Members(final String owner) {
            this.owner = owner;
        }

        /** A method called on the type that the language answers with nothing but what it hands over. */
        void pure(final String returns, final String name, final String... parameters) {
            this.onType(returns, name, MemberKind.PURE, CallCost.FREE, parameters);
        }

        /** A method called on the type. */
        void onType(final String returns, final String name, final MemberKind kind, final CallCost cost,
                    final String... parameters) {
            this.members.add(new MethodSpec(this.id(name, parameters), returns, true, kind, cost));
        }

        /** A method called on an object of the type. */
        void onObject(final String returns, final String name, final MemberKind kind, final CallCost cost,
                      final String... parameters) {
            this.members.add(new MethodSpec(this.id(name, parameters), returns, false, kind, cost));
        }

        /** A method called on an object of the type that the language answers with nothing but what it holds. */
        void pureOnObject(final String returns, final String name, final String... parameters) {
            this.onObject(returns, name, MemberKind.PURE, CallCost.FREE, parameters);
        }

        /** A value read from the type. */
        void valueOnType(final String type, final String name, final MemberKind kind, final CallCost cost) {
            this.members.add(new PropertySpec(this.id(name), type, true, false, kind, cost, CallCost.FREE));
        }

        /** A value of the type a program both reads and sets, for nothing. */
        void setOnType(final String type, final String name) {
            this.members.add(new PropertySpec(this.id(name), type, true, true, MemberKind.PROCESS, CallCost.FREE,
                    CallCost.FREE));
        }

        /** A value read from the type that never changes, one the compiler knows: an era, an instruction set. */
        void knownOnType(final String type, final String name) {
            this.valueOnType(type, name, MemberKind.PROCESS, CallCost.FREE);
            KNOWN.add(this.owner + "." + name);
        }

        /** A call that makes a value the compiler knows out of values it knows, as a system declares its kernel. */
        void knownCall(final boolean onType, final String returns, final String name, final String... parameters) {
            this.members.add(new MethodSpec(this.id(name, parameters), returns, onType, MemberKind.PROCESS,
                    CallCost.FREE));
            KNOWN.add(this.owner + "." + name);
        }

        /** A value read from an object of the type. */
        void valueOnObject(final String type, final String name, final MemberKind kind, final CallCost cost) {
            this.members.add(new PropertySpec(this.id(name), type, false, false, kind, cost, CallCost.FREE));
        }

        /** A value on a record the program was handed, which it reads from its own copy for nothing. */
        void recordValue(final String type, final String name) {
            this.valueOnObject(type, name, MemberKind.PROCESS, CallCost.FREE);
        }

        /** A value on a widget, read for nothing and written at the price of drawing the widget again. */
        void drawnValue(final String type, final String name) {
            this.members.add(new PropertySpec(this.id(name), type, false, true, MemberKind.PROCESS, CallCost.FREE,
                    CallCost.of(SigmaCosts.DRAW)));
        }

        /** A value a generic component holds, written at a draw and more for every started block of it. */
        void dataValue(final String type, final String name) {
            this.members.add(new PropertySpec(this.id(name), type, false, true, MemberKind.PROCESS, CallCost.FREE,
                    SigmaCosts.DRAW_DATA));
        }

        /** A call on a widget, which changes what it shows and so costs drawing it again. */
        void drawn(final String name, final String... parameters) {
            this.onObject(VOID, name, MemberKind.PROCESS, CallCost.of(SigmaCosts.DRAW), parameters);
        }

        /** A way of making one of these, which is the program's own and costs nothing. */
        void made(final String... parameters) {
            this.members.add(new ConstructorSpec(this.id(ConstructorSpec.NAME, parameters), MemberKind.PROCESS,
                    CallCost.FREE));
        }

        /** Something a widget is told, which a program hears by joining a handler, a write on the widget. */
        void told(final String name) {
            this.members.add(new EventSpec(this.id(name), "Action", false, MemberKind.PROCESS,
                    CallCost.of(SigmaCosts.DRAW)));
        }

        private MemberId id(final String name, final String... parameters) {
            return new MemberId(this.owner, name, List.of(parameters));
        }
    }

    /** A key by the word a program names it with, and the code the keyboard sends for it. */
    public record KeyName(String name, int code) {
    }

    /** A colour of a console by the word a program names it with, and the text the glass has for it. */
    public record ColourName(String name, String colour) {
    }
}
