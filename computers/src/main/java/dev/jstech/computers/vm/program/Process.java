/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.computers.vm.listing.AsmMethod;
import dev.jstech.computers.vm.listing.Instruction;
import dev.jstech.computers.vm.listing.Shape;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.computers.vm.system.SigmaCosts;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * One running program.
 *
 * <p>A process runs in slices. It is given a budget of instructions, spends what it can, and stops
 * where it stands with everything it needs to carry on next time: its frames, its stack and where it
 * was in each of them. That is what lets a loop that would take a minute span a minute of ticks
 * without the game waiting on it, and it is why nothing here ever blocks.
 *
 * <p>A process can have more than one thread. Each is a stack of calls of its own over the one heap,
 * and a slice is dealt out between them a few instructions at a time, so nothing ever runs at the same
 * instant and yet two things get on side by side. A thread waits, when it waits, by being left out of
 * the deal until what it waits for has come: a line typed, a tick, another thread's end, an object's
 * lock.
 *
 * <p>Nothing it does reaches outside itself except through the console it writes to and the host it
 * asks the time of, so a whole program can be run and read back with no world around it.
 */
@TextHolder
public final class Process {

    /** Where a process is up to. A snapshot writes it by its name. */
    public enum State implements IStableName {
        /** It has instructions left to run. */
        RUNNING("running"),
        /** It is waiting for something outside it and will not spend budget until that settles. */
        PARKED("parked"),
        /** It ran to the end. */
        FINISHED("finished"),
        /** It stopped on a mistake. */
        HALTED("halted");

        private final String serializedName;

        State(final String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }

    /** The most instructions one thread runs before another of the same process has its turn. */
    public static final int SLICE = 64;
    /**
     * What a watch on a file watches stands under: these words, then the file's path. No item of the network has a
     * name with a space in it, so the two kinds of watch never meet.
     */
    public static final String WATCHED_FILE = "@file ";

    /** What starting a thread costs beyond the call itself: a stack of its own is not a small thing. */
    private static final int START_COST = SigmaCosts.THREAD_START;
    /** Where a program that runs at a terminal starts. */
    private static final String MAIN = "Main";
    /* The number of the thread a question the machine asks runs on, which no thread a program starts is given. */
    private static final int ANSWERING = 0;
    /** How long an HTTP call waits for its answer before it gives up: 30 seconds, as curl's usual wait. */
    public static final int HTTP_TIMEOUT_TICKS = 600;
    private static final int MS_PER_TICK = 50;
    /** The machine's close of a file a program opened, which a program that ends with one open is given. */
    private static final MemberId CLOSE_FILE = new MemberId(OpenFile.TYPE, "Close", List.of());
    /** Text, as a listing names its type. */
    private static final String TEXT = "string";
    /*
     * The type that answers a Blazar site's requests, built into every site with the rest of Blazar's runtime. What a
     * request makes is that runtime's and not the page's, whose author never sees most of it, so the runtime lets go
     * of it (computers/docs/design/internet.md); every other program frees what it makes by its own word.
     */
    private static final String SITE_HOST = "Blazar.Host";
    /* They are looked for once a site took a quarter of the room it had, and a sixteenth of all of it at the least. */
    private static final int SHARE_OF_ROOM = 4;
    private static final int SHARE_OF_ALL = 16;

    private static final TextKey FAULT = TextKey.of("jsc.vm.process.fault",
            "the runtime could not carry this out (%s)");
    private static final TextKey NO_PROCESS = TextKey.of("jsc.vm.process.no_process", "there is no process here");
    private static final TextKey NOTHING_TO_RUN = TextKey.of("jsc.vm.process.nothing_to_run", "%s has no %s to run");
    private static final TextKey NO_DESKTOP = TextKey.of("jsc.vm.process.no_desktop",
            "this computer has no desktop to open a window on");
    private static final TextKey NO_THREAD_BODY = TextKey.of("jsc.vm.process.no_thread_body",
            "there is no body to run on the thread");
    private static final TextKey NO_THREAD_METHOD = TextKey.of("jsc.vm.process.no_thread_method",
            "there is no %s to run on the thread");
    private static final TextKey NO_THREAD = TextKey.of("jsc.vm.process.no_thread", "there is no thread here");
    private static final TextKey NO_CARD = TextKey.of("jsc.vm.process.no_card",
            "this machine has no graphics card that computes (ask Gpu.Available first)");
    private static final TextKey TOO_MANY_THREADS = TextKey.of("jsc.vm.process.too_many_threads",
            "a program has at most %s threads at once");
    private static final TextKey NO_WATCH_HANDLER = TextKey.of("jsc.vm.process.no_watch_handler",
            "there is no handler to call for %s");
    private static final TextKey TOO_MANY_WATCHED = TextKey.of("jsc.vm.process.too_many_watched",
            "a program watches at most %s things at once");
    /*
     * The things a program may watch at once: a watch costs nothing to set, and the machine looks each thing up on
     * every tick, so the count is what bounds that work.
     */
    private static final int MOST_WATCHED = 64;

    private final ProgramImage program;
    private final Heap heap;
    /** The blocks of raw memory the program reaches through pointers, held on the heap. */
    private final RawMemory memory;
    /** What the program has written to its console, within the limits of what the console keeps. */
    private final ProgramConsole console = new ProgramConsole();
    /** The program's own random numbers. */
    private final ProgramRandom random = new ProgramRandom();
    /** What the instruction being carried out costs beyond itself, charged to the turn once it is done. */
    private int owed;
    /** The dots it drew on its canvases since it was last asked, which the machine's graphics card draws. */
    private long drawn;
    /** The process's threads, whose turn it is, and which of the waiting ones may run again. */
    private final ThreadScheduler scheduler = new ThreadScheduler();
    private final ProgramThread main = this.scheduler.main();
    private ProgramThread current = this.main;
    /** Whether a thread can be given instructions, asked of every thread once a round. */
    private final Predicate<ProgramThread> canRun = this::runnable;
    /** What waking the threads asks of the world: the tick, the locks, the machine's programs, the typed lines. */
    private final ThreadScheduler.IWorld world = new ThreadScheduler.IWorld() {
        @Override
        public long now() {
            return Process.this.host.tick();
        }

        @Override
        public boolean locked(final Object target) {
            return Process.this.locks.held(target);
        }

        @Override
        public boolean running(final int program, final String host) {
            return Process.this.host.programRunning(program, host);
        }

        @Override
        public boolean typed() {
            return Process.this.input.has();
        }

        @Override
        public boolean pressed() {
            return Process.this.glass.waiting();
        }
    };
    /** The locks the threads hold, and the threads waiting for each. */
    private final MonitorTable locks = new MonitorTable();
    /**
     * The regions INTERCAL's abstain has switched off, each by its method and its label: the process's, so every
     * thread sees the same, and a call of the method later finds its region as it was left.
     */
    private final Set<String> switchedOff = new LinkedHashSet<>();
    private final CallbackQueue waiting = new CallbackQueue();
    /** An object's fields and the fields each type keeps for itself. */
    private final FieldAccess fieldAccess;
    /** Calls to the program's methods, to the system and through delegates, and coming back from them. */
    private final CallDispatch calls;
    /** The program's objects, arrays and struct copies. */
    private final ObjectMaking objects;
    /** What each instruction does, carried out on the thread whose turn it is. */
    private final InstructionExecutor executor;
    /** Exceptions thrown, caught and unwound through the finally blocks they leave. */
    private final Unwinder unwinder;
    /** What the world says to the program, turned into calls waiting their turn. */
    private final ProgramEvents events;
    /** What arrives at the program's ports, turned into calls the same way. */
    private final PortEvents portEvents;
    /** The HTTP requests that arrive at the ports it serves, turned into calls of their routes' handlers. */
    private final HttpEvents httpEvents;
    private Values.Obj script;
    private final ProgramIdentity identity = new ProgramIdentity();
    /** The machine around the program, told once when the program has ended for good. */
    private final IHost host;
    /** The calls and values the program reaches in the world, bound once to what the host answers them with. */
    private final WorldCalls worldCalls;
    /** Whether the host has been told the program ended, so it is told once. */
    private boolean told;
    /** Why the last call of the library that answered no did so, which a program in the new Σ reads back. */
    private String lastError = "";
    /** Whether a thread gave up its turn since the machine last asked, which a cooperative system waits for. */
    private boolean gaveUpTurn;
    /** What the machine's graphics card is worth to a program in a tick, as the machine last said; 0 for none. */
    private int cardWorth;
    /** Whether one of its threads is running instructions now, when it cannot be asked anything. */
    private boolean running;
    /** Who the program tells when something is said to it, and the Gateway it chose to reach through. */
    private final ProgramListeners listeners = new ProgramListeners();
    /** The ports the program has open and the connections it holds. */
    private final ProgramPorts ports = new ProgramPorts();
    /** The ports it serves HTTP on, with their routes, and the calls its threads wait on. */
    private final ProgramHttp http = new ProgramHttp();
    /** The debugger attached to the program, or null for a program that is not being debugged, as almost none is. */
    private Debugger debugger;
    private Values.Obj self;
    /* How much a site holds when what its requests left behind is next let go of; never, for any other program. */
    private long tidyAt = Long.MAX_VALUE;
    /** The windows this program has open on the machine's desktop, and the numbers its windows and widgets get. */
    private final ProgramWindows windows;

    /** The number the next widget this program makes is known by. */
    long nextWidgetId() {
        return this.windows.nextWidgetId();
    }

    Heap heap0() {
        return this.heap;
    }

    /** The raw memory the program reaches through pointers. */
    RawMemory memory() {
        return this.memory;
    }

    ProgramConsole console0() {
        return this.console;
    }

    ProgramRandom random() {
        return this.random;
    }

    /** The machine around the program, which the process reads the world's clock from. */
    IHost host() {
        return this.host;
    }

    ProgramThread current() {
        return this.current;
    }

    List<ProgramThread> threads0() {
        return this.scheduler.threads();
    }

    ProgramThread mainThread() {
        return this.main;
    }

    ThreadScheduler scheduler() {
        return this.scheduler;
    }

    MonitorTable locks() {
        return this.locks;
    }

    CallbackQueue callbacks() {
        return this.waiting;
    }

    FieldAccess fieldAccess() {
        return this.fieldAccess;
    }

    /** The regions switched off, for writing the process down and putting it back. */
    Set<String> switchedOff() {
        return this.switchedOff;
    }

    ProgramWatches watches() {
        return this.watches;
    }

    ProgramListeners listeners() {
        return this.listeners;
    }

    ProgramPorts ports() {
        return this.ports;
    }

    ProgramHttp http() {
        return this.http;
    }

    ProgramWindows windows0() {
        return this.windows;
    }

    ProgramIdentity identity() {
        return this.identity;
    }

    ProgramInput input() {
        return this.input;
    }

    ProgramEvents events() {
        return this.events;
    }

    /** What the program holds itself by, or null while it never asked for it. */
    Values.Obj ownToken() {
        return this.self;
    }

    /** Puts back the object the script runs on, for a process read out of a save. */
    void restoreScript(final Values.Obj restored) {
        this.script = restored;
    }

    Values.Obj staticsOf(final String owner) {
        return this.fieldAccess.statics(owner);
    }

    /** Charges the instruction being carried out that much more, for what it asks beyond itself. */
    void charge(final int more) {
        this.owed += Math.max(0, more);
    }

    /** Counts that many dots drawn on one of its canvases. */
    void drew(final long dots) {
        this.drawn += Math.max(0L, dots);
    }

    /** How many dots it drew on its canvases since this was last asked. */
    public long takeDrawn() {
        final long since = this.drawn;
        this.drawn = 0L;
        return since;
    }

    /** The calls and values the program reaches in the world. */
    WorldCalls worldCalls() {
        return this.worldCalls;
    }

    public Process(final ProgramImage program, final long heapBytes, final IHost host) {
        this(program, heapBytes, host, true);
    }

    Process(final ProgramImage program, final long heapBytes, final IHost host, final boolean fresh) {
        this.program = program;
        this.host = host;
        this.worldCalls = new WorldCalls(this, program, host);
        this.heap = new Heap(heapBytes);
        this.memory = new RawMemory(this.heap);
        this.windows = new ProgramWindows(this.heap);
        this.fieldAccess = new FieldAccess(this, this.heap, program);
        this.calls = new CallDispatch(this, this.heap, program);
        this.objects = new ObjectMaking(this, this.heap, program, this.calls);
        this.unwinder = new Unwinder(this, program, this.heap);
        this.executor = new InstructionExecutor(program, this.heap, this.scheduler, this.locks, this.fieldAccess,
                this.calls, this.objects, this.switchedOff, this.unwinder, this.memory);
        this.events = new ProgramEvents(this);
        this.portEvents = new PortEvents(this, this.events);
        this.httpEvents = new HttpEvents(this, this.events);
        if (program.type(SITE_HOST) != null) {
            this.tidyAgain();
        }
        if (!fresh) {
            return;
        }
        /*
         * Putting the starting values in a type's own fields is the program's work like any other, so
         * it waits its turn and is paid for out of the budget rather than run on the spot.
         */
        for (final TypeImage type : program.types()) {
            if (type.setUp() != null) {
                this.waiting.add(new Frame(type.setUp(), null), 0);
            }
        }
    }

    /**
     * Where the process is up to.
     *
     * <p>It is read off the threads rather than kept: finished when the main thread has nothing left to
     * do, whatever the others are at (a program that stays up is asked again next tick, and one that
     * runs at a terminal is over); parked when everything with work to do is waiting; running otherwise.
     */
    public State state() {
        if (this.identity.halted()) {
            return State.HALTED;
        }
        if (this.main.frames.isEmpty() && this.waiting.isEmpty()) {
            return State.FINISHED;
        }
        for (final ProgramThread thread : this.scheduler.threads()) {
            if (this.runnable(thread)) {
                return State.RUNNING;
            }
        }
        return State.PARKED;
    }

    /** The program it is running, for reading it back after it has been written down. */
    public ProgramImage program() {
        return this.program;
    }

    /** What it was told when it stopped, or nothing while it is still going. */
    public Text message() {
        return this.identity.message();
    }

    /** What it has written to its own console, in English, as a program reads it back. */
    public List<String> console() {
        return this.console.lines();
    }

    /** The same lines as a terminal shows them, with what the runtime said in its player's words. */
    public List<Text> consoleText() {
        return this.console.texts();
    }

    /** How many lines it has written since it started, the ones no longer kept included. */
    public long written() {
        return this.console.written();
    }

    /** What it has printed since its last line ended, which stands before what is typed when it asks. */
    public String openLine() {
        return this.console.open();
    }

    /** What it is holding, to the byte. */
    public Heap heap() {
        return this.heap;
    }

    /** How many instructions it has run since it started. */
    public long spent() {
        return this.identity.spent();
    }

    /** Attaches a debugger to the program, or gives the one already attached. */
    public Debugger debug() {
        if (this.debugger == null) {
            this.debugger = new Debugger(this);
        }
        return this.debugger;
    }

    /** The debugger attached to the program, or null when it is not being debugged. */
    public Debugger debugger() {
        return this.debugger;
    }

    /** How many threads it has, the main one counted. */
    public int threads() {
        return this.scheduler.threads().size();
    }

    /** What the program was started with, as its {@code Program.Args} reads them. */
    public void setArgs(final List<String> arguments) {
        this.identity.startWith(arguments);
    }

    public List<String> args() {
        return this.identity.args();
    }

    /** Tells the process the number the machine lists it under, which is what it calls itself by. */
    public void identify(final int id) {
        this.identity.identify(id);
    }

    public int machineId() {
        return this.identity.machineId();
    }

    // the Gateways to ComputerCraft

    /** Which Gateway this program's calls go through; empty for whichever the machine lists first. */
    public String gatewayName() {
        return this.listeners.gateway();
    }

    /** Remembers the Gateway the program chose, which it keeps across a reload like anything else. */
    public void chooseGateway(final String name) {
        this.listeners.chooseGateway(name);
    }

    // why the library last said no

    /** Remembers why a call of the library answered no, as C's errno remembers it. */
    public void failed(final String why) {
        this.lastError = why == null ? "" : why;
    }

    /** Why the last call of the library that answered no did so, or empty when none has. */
    public String lastError() {
        return this.lastError;
    }

    /** Who to tell when a ComputerCraft computer says something; null takes the listener away. */
    public void hearGateway(final Values.DelegateValue handler) {
        this.listeners.hearGateway(handler);
    }

    /** Who to tell when another program sends this one a line; null takes the listener away. */
    void hearMessages(final Values.DelegateValue handler) {
        this.listeners.hearMessages(handler);
    }

    /**
     * Who to tell when an Operation of the network settles: any of them, or with {@code operation} the one with that
     * short id, once. The machine is told the program waits on its network, so it is told what happens there.
     */
    void hearSettled(final String operation, final Values.DelegateValue handler) {
        if (operation == null) {
            this.listeners.hearSettled(handler);
        } else {
            this.listeners.hearSettled(operation, handler);
        }
        this.tellHostListening();
    }

    /** Who to tell of each entry written to the network's event log; null takes the listener away. */
    void hearNetworkEvents(final Values.DelegateValue handler) {
        this.listeners.hearEvents(handler);
        this.tellHostListening();
    }

    /** Who to tell of what is sent on the channel {@code name}; null stops hearing it. */
    void hearChannel(final String name, final Values.DelegateValue handler) {
        this.listeners.hearChannel(name, handler);
        this.tellHostListening();
    }

    /** Hands the program a value sent on a channel it hears; false when it did not hear it. */
    public boolean deliverChannel(final String channel, final String from, final String value, final long tick) {
        return this.events.deliverChannel(channel, from, value, tick);
    }

    /** Whether the program waits on its network: an Operation settling, its event log, a channel or a port. */
    public boolean listensToNetwork() {
        return !this.identity.over()
                && (this.listeners.listensToNetwork() || this.ports.any() || this.http.any());
    }

    /**
     * Begins serving HTTP on {@code port}, over HTTPS when {@code secure}, with no routes yet; false when another
     * program of the machine has the port open already.
     */
    boolean serveHttp(final int port, final boolean secure) {
        if (!this.http.serves(port) && this.host.portTaken(port, false, this.machineId())) {
            return false;
        }
        this.http.serve(port, secure);
        this.tellHostListening();
        return true;
    }

    /** Stops serving HTTP on {@code port}. */
    void stopHttp(final int port) {
        this.http.stop(port);
    }

    /** Hands the program an HTTP request sent to a port it serves, or says how its server answers it at once. */
    public HttpDelivery deliverHttpRequest(final int port, final long id, final String method, final String target,
                                           final List<String> headers, final String body, final String remote,
                                           final boolean secure) {
        return this.httpEvents.deliver(port, id, method, target, headers, body, remote, secure);
    }

    /**
     * Hands the thread that called the answer to its request {@code id}: a status, a body and headers, or why there was
     * none. False when no thread waits on it any more, as one that gave up does not.
     */
    public boolean deliverHttpReply(final long id, final int status, final String body, final List<String> headers,
                                    final String error) {
        if (!this.http.reply(id, new ProgramHttp.Reply(status, body, headers, error))) {
            return false;
        }
        this.scheduler.replied(id);
        return true;
    }

    /**
     * Whether an HTTP call has to wait: the first time it is asked it sends the request through the machine and waits
     * for the answer, for 30 seconds at most; asked again once the thread wakes, it goes on to read the answer.
     */
    boolean httpWaits(final Frame frame, final String method, final int count, final int line) {
        final int thread = this.current.id;
        final Long request = this.http.waitingOn(thread);
        if (request != null) {
            final boolean gaveUp = this.current.takeGaveUp();
            if (this.http.replied(request) || gaveUp) {
                return false;
            }
            this.scheduler.await(this.current, new IWait.Reply(request, this.host.tick() + HTTP_TIMEOUT_TICKS));
            return true;
        }
        // Send names its method first; every other call is named for its method and takes the URL first.
        final List<Object> given = frame.stack.subList(frame.stack.size() - count, frame.stack.size());
        final int first = method == null ? 1 : 0;
        final String verb = method == null ? HttpRoutes.method(String.valueOf(given.get(0))) : method;
        final String url = String.valueOf(given.get(first));
        final String body = count > first + 1 ? String.valueOf(given.get(first + 1)) : "";
        final List<String> headers = method == null ? HttpObjects.texts(given.get(3)) : List.of();
        // A bool is written as a one or a zero, so the language's own truth reads it.
        final boolean verify = method != null || ValueSemantics.truth(given.get(4));
        final long sent = this.host.sendHttp(this.machineId(), verb, url, body, headers, verify);
        if (sent <= 0) {
            // A machine on no network sends nothing: the call answers at once that it could not.
            final long none = -thread;
            this.http.waitFor(thread, none);
            this.http.reply(none, new ProgramHttp.Reply(0, "", List.of(), HttpObjects.NO_NETWORK.english()));
            return false;
        }
        this.http.waitFor(thread, sent);
        this.scheduler.await(this.current, new IWait.Reply(sent, this.host.tick() + HTTP_TIMEOUT_TICKS));
        return true;
    }

    /** The answer the calling thread waited for, as the program reads it; why there was none when none came. */
    Values.Obj httpAnswer(final int line) {
        final ProgramHttp.Reply reply = this.http.take(this.current.id);
        return HttpObjects.response(this.heap, reply != null ? reply : new ProgramHttp.Reply(0, "", List.of(),
                HttpObjects.TIMED_OUT.with(HTTP_TIMEOUT_TICKS * MS_PER_TICK).english()), line);
    }

    /**
     * Who to tell of a connection made to {@code port}, or of a single message sent to it; null closes the port. False
     * when another program of the machine has the port open already.
     */
    boolean openPort(final int port, final boolean datagrams, final Values.DelegateValue handler) {
        if (handler != null && this.host.portTaken(port, datagrams, this.machineId())) {
            return false;
        }
        if (datagrams) {
            this.ports.bind(port, handler);
        } else {
            this.ports.listen(port, handler);
        }
        this.tellHostListening();
        return true;
    }

    /** Who to tell of what arrives on the connection the program holds as {@code connection}; false when closed. */
    boolean onReceive(final Values.Obj connection, final Values.DelegateValue handler) {
        return this.ports.onReceive(PortObjects.id(connection), handler);
    }

    /** Who to tell when the connection the program holds as {@code connection} ends; false when it is closed. */
    boolean onClose(final Values.Obj connection, final Values.DelegateValue handler) {
        return this.ports.onClose(PortObjects.id(connection), handler);
    }

    /** Whether the connection the program holds as {@code connection} is open now. */
    public boolean connectionOpen(final Values.Obj connection) {
        return Boolean.TRUE.equals(connection.get(PortObjects.OPEN)) && this.ports.held(PortObjects.id(connection))
                != null;
    }

    /**
     * Whether the program has {@code port} open, for connections or for single messages. One that stopped on a
     * mistake or ended itself has none, however long it stays listed: it answers nothing any more, so whoever calls
     * its port is refused, as by a port nobody has, and another program, or the same one run again, may open it.
     */
    public boolean holdsPort(final int port, final boolean datagrams) {
        return !this.identity.over()
                && (this.ports.holds(port, datagrams) || !datagrams && this.http.serves(port));
    }

    /** The ids of every connection the program holds or is opening, which its machine ends with it. */
    public List<Long> connectionIds() {
        return this.ports.connectionIds();
    }

    /** The ports the program has open, for connections or, with {@code datagrams}, for single messages. */
    public List<Integer> openPorts(final boolean datagrams) {
        if (this.identity.over()) {
            return List.of();
        }
        if (datagrams) {
            return List.copyOf(this.ports.bound().keySet());
        }
        // The ports it serves HTTP on are ports it listens on, as a web server's are.
        final List<Integer> out = new ArrayList<>(this.ports.listening().keySet());
        for (final int served : this.http.ports()) {
            if (!out.contains(served)) {
                out.add(served);
            }
        }
        return List.copyOf(out);
    }

    /**
     * Hands the program a connection made to a port it listens on; false when it listens on none such or has no room
     * for the call.
     */
    public boolean deliverConnection(final int port, final long id, final String remote, final int remotePort) {
        return this.portEvents.deliverConnection(port, id, remote, remotePort);
    }

    /**
     * Tells the program the connection {@code id} it asked for opened, or why it did not; false when nobody waits on
     * it.
     */
    public boolean deliverOpened(final long id, final String remote, final int remotePort, final int localPort,
                                 final String refusal) {
        return this.portEvents.deliverOpened(id, remote, remotePort, localPort, refusal);
    }

    /** Hands the program a value that arrived on the connection {@code id}; false when it was not heard. */
    public boolean deliverReceived(final long id, final String value, final long tick) {
        return this.portEvents.deliverReceived(id, value, tick);
    }

    /** Tells the program the connection {@code id} ended at the other end; false when it held none such. */
    public boolean deliverClosed(final long id) {
        return this.portEvents.deliverClosed(id);
    }

    /** Hands the program a single message sent to a port it is bound to; false when it was not heard. */
    public boolean deliverDatagram(final int port, final String from, final int fromPort, final String value,
                                   final long tick) {
        return this.portEvents.deliverDatagram(port, from, fromPort, value, tick);
    }

    /** Hands the program an Operation of its network that settled; false when it was not heard. */
    public boolean deliverSettled(final SettledOperation operation) {
        return this.events.deliverSettled(operation);
    }

    /** Hands the program an entry written to its network's event log; false when it was not heard. */
    public boolean deliverNetworkEvent(final String level, final String machine, final String text,
                                       final long tick) {
        return this.events.deliverNetworkEvent(level, machine, text, tick);
    }

    /** Tells the machine the program waits on its network, when it does, so what happens there reaches it. */
    void tellHostListening() {
        if (this.listeners.listensToNetwork()) {
            this.host.listensToNetwork();
        }
    }

    /** Hands the program what a ComputerCraft computer said through a Gateway; false when it was not heard. */
    public boolean deliverGatewayMessage(final int from, final String text, final long tick) {
        return this.events.deliverGatewayMessage(from, text, tick);
    }

    /** Tells the process that another program has ended, so whatever of it waits on that program runs again. */
    public void programEnded(final int program) {
        this.scheduler.programEnded(program);
    }

    /** Whether the program ended itself with {@code Program.Exit}. */
    public boolean exited() {
        return this.identity.exited();
    }

    /** How the program ended: what it said with {@code Program.Exit}, one for a halt, zero otherwise. */
    public int exitCode() {
        return this.identity.exitCode();
    }

    /** Hands the process a line from another program; false when the program is over or has no room for it. */
    public boolean deliverMessage(final int from, final String text, final long tick) {
        return this.events.deliverMessage(from, text, tick);
    }

    /** Ends the program where it stands with that code: every thread stops and nothing is asked again. */
    void exit(final int code) {
        this.identity.exit(code);
        this.clearFrames(this.main);
        this.waiting.clear();
        for (final ProgramThread other : List.copyOf(this.scheduler.threads())) {
            if (other != this.main) {
                this.end(other);
            }
        }
    }

    /** What the program holds itself by: its number on the machine and its name, made on first use. */
    Values.Obj selfToken(final int line) {
        if (this.self == null) {
            final Values.Obj token = new Values.Obj("Process");
            token.set("Id", this.identity.machineId());
            token.set("Name", this.text(this.identity.name(), line));
            token.set("Host", this.text("", line));
            this.heap.allocate(token, Heap.HEADER + 3L * Heap.REFERENCE, line);
            this.self = token;
        }
        return this.self;
    }

    /** The arguments as the array a {@code Main(string[] args)} is handed, the program's to hold like anything else. */
    private Values.Arr argsArray() {
        final List<String> args = this.identity.args();
        final Values.Arr made = new Values.Arr(TEXT, args.size());
        for (int i = 0; i < args.size(); i++) {
            made.set(i, this.text(args.get(i), 0), 0);
        }
        this.heap.allocate(made, Heap.HEADER + (long) Heap.sizeOf(TEXT) * args.size(), 0);
        return made;
    }

    /** A fresh list of the arguments, the program's to hold and to free like anything else. */
    Values.ListValue argsList(final int line) {
        final Values.ListValue made = new Values.ListValue();
        for (final String arg : this.identity.args()) {
            made.items().add(this.text(arg, line));
        }
        this.heap.allocate(made, made.bytes(), line);
        return made;
    }

    private Integer processId(final Object token, final int line) {
        return this.tokenId(token, line, NO_PROCESS);
    }

    /** The machine a process handle points at: what its {@code Host} says, or this one when it says nothing. */
    static String processHost(final Object token) {
        return token instanceof Values.Obj object && object.get("Host") instanceof String host ? host : "";
    }

    /**
     * Whether a wait for another program has to go on, setting up what wakes it when that program ends, the way a join
     * waits for a thread.
     *
     * <p>Nothing is taken off the stack until the wait is over, so asking it again is the same as asking it once. It
     * does not wait for a program that has ended, nor once its time has run out or when it was given none.
     */
    boolean waitForWaits(final Frame frame, final int count, final int line) {
        final Object token = handleBelow(frame, count);
        final Integer id = this.processId(token, line);
        final String host = processHost(token);
        final boolean over = !this.host.programRunning(id, host);
        final long ticks = count == 1 ? Numbers.toLong(frame.peek()) : 0L;
        // Read before the test, so it is forgotten whenever the call answers, as it always was.
        final boolean gaveUp = this.current.takeGaveUp();
        if (over || gaveUp || (count == 1 && ticks <= 0)) {
            return false;
        }
        this.scheduler.await(this.current, new IWait.Child(id, host, this.deadline(ticks)));
        return true;
    }

    /** Whether the program a wait asked about has ended, which is what a wait given time answers. */
    boolean waitForOver(final Object token, final int line) {
        return !this.host.programRunning(this.processId(token, line), processHost(token));
    }

    /**
     * Makes an instance of a class the program declares.
     *
     * <p>The object comes back at once and its constructor waits its turn, so making one costs the
     * budget like everything else and a constructor that never ends cannot hold up the tick.
     */
    public Values.Obj create(final String type) {
        final Object made = this.objects.instance(type, List.of(), 0);
        if (!(made instanceof Values.Obj object)) {
            return null;
        }
        if (this.script == null) {
            this.script = object;
        }
        return object;
    }

    /**
     * The script this process is running, which is the first object it was asked to make.
     *
     * <p>Whatever runs the process needs it back to call the script again on the next tick, and needs it
     * back after a reload as well, so it is remembered here rather than by the caller.
     */
    public Values.Obj script() {
        return this.script;
    }

    /** Whether this is a program that runs at a terminal or one that stays up. */
    public Shape shape() {
        return this.program.shape();
    }

    /**
     * Puts a call on a type itself in the queue, for a program that starts at a static method and so
     * never has an instance of anything to be called on.
     */
    public void beginStatic(final String owner, final String method) {
        final MethodImage found = this.program.method(owner, method, List.of());
        if (found == null) {
            this.halt(new Halt(Halt.Reason.NO_SUCH_MEMBER, 0, NOTHING_TO_RUN.with(owner, method)));
            return;
        }
        this.waiting.add(new Frame(found, null), 0);
    }

    /**
     * Puts the start of a program that runs at a terminal in the queue: its {@code Main} that takes nothing, or, when
     * it has none, the one handed the program's arguments as an array of text.
     */
    public void beginMain(final String owner) {
        final MethodImage bare = this.program.method(owner, MAIN, List.of());
        final MethodImage handed = bare != null ? null : this.program.method(owner, MAIN, List.of(TEXT + "[]"));
        if (bare == null && handed == null) {
            this.halt(new Halt(Halt.Reason.NO_SUCH_MEMBER, 0, NOTHING_TO_RUN.with(owner, MAIN)));
            return;
        }
        final Frame frame = new Frame(bare != null ? bare : handed, null);
        if (handed != null) {
            try {
                frame.slots[0] = this.argsArray();
            } catch (final Halt noRoom) {
                this.halt(noRoom);
                return;
            }
        }
        this.waiting.add(frame, 0);
    }

    /**
     * Whether a method is the Main a program that runs at a terminal started at, whose answer, when it gives one,
     * is the code the program ends with.
     */
    boolean isMain(final MethodImage method) {
        return this.program.shape() == Shape.CONSOLE && method.isStatic() && MAIN.equals(method.name())
                && method.owner().equals(this.program.entryPoint());
    }

    /** Takes what the program's Main gave back as the code it ends with, unless it already ended itself with one. */
    void mainGave(final int code) {
        this.identity.gave(code);
    }

    /**
     * Whether the program can be given another turn of that method right now.
     *
     * <p>It cannot while one is already queued and has not had its chance, while the thread those turns
     * run on is still busy with an earlier turn or a handler, and while that thread is waiting for
     * something: a line to be typed, a lock, an answer from the other side of a Gateway. A tick that
     * comes while a program works or waits is missed, rather than piling up to be run the moment it is
     * free, which is neither what a tick means nor something the machine can afford in one go.
     */
    public boolean readyForTurn(final String method) {
        return !this.main.waiting() && this.main.frames.isEmpty() && !this.waiting.holds(method);
    }

    /**
     * Whether that object's type has the method, taking nothing. A script in Sigma overrides only what it needs of
     * Script, and what it leaves alone is Script's own, which does nothing: there is nothing to call for it.
     */
    public boolean declares(final Values.Obj self, final String method) {
        return this.program.method(self.type(), method, List.of()) != null;
    }

    /** Puts a call on that object in the queue, to be run by the slices that follow. */
    public void begin(final Values.Obj self, final String method) {
        final MethodImage found = this.program.method(self.type(), method, List.of());
        if (found == null) {
            this.halt(new Halt(Halt.Reason.NO_SUCH_MEMBER, 0, NOTHING_TO_RUN.with(self.type(), method)));
            return;
        }
        this.waiting.add(new Frame(found, self), 0);
    }

    /**
     * Puts a call on that object ahead of everything waiting, for a script being stopped: its farewell has
     * the little time left to itself before any handler still queued.
     */
    public void beginFirst(final Values.Obj self, final String method) {
        final MethodImage found = this.program.method(self.type(), method, List.of());
        if (found == null) {
            this.halt(new Halt(Halt.Reason.NO_SUCH_MEMBER, 0, NOTHING_TO_RUN.with(self.type(), method)));
            return;
        }
        this.waiting.addFirst(new Frame(found, self), 0);
    }

    /**
     * Runs that method on that object at once, on a thread of its own, for at most {@code budget} instructions, and
     * gives back what it returned: for a question the machine asks the system it runs and waits on, as which program
     * runs next (computers/docs/design/player-systems.md). One that does not return in time, or waits on something,
     * answers nothing and is ended; one that faults halts the program, as any fault does.
     */
    public Answer answer(final Values.Obj target, final String method, final List<Object> arguments,
                         final int budget) {
        final MethodImage found = this.methodTaking(target, method, arguments.size());
        /*
         * A program in the middle of its own instructions cannot be asked anything until it stops, nor one whose types
         * have not yet been given their starting values: what it would answer with is not there yet.
         */
        if (found == null || budget <= 0 || this.identity.halted() || this.running || this.settingUp()
                || (this.debugger != null && this.debugger.paused())) {
            return Answer.NONE;
        }
        // A thread kept out of the program's own, so its threads' turns and numbers never see it.
        final ProgramThread thread = new ProgramThread(ANSWERING);
        final Frame frame = new Frame(found, target);
        CallDispatch.fill(frame, arguments);
        frame.asked = true;
        thread.frames.push(frame);
        final ProgramThread before = this.current;
        final int used;
        try {
            used = this.run(thread, budget);
        } finally {
            if (!thread.frames.isEmpty()) {
                this.end(thread);
            }
            this.current = before;
        }
        return frame.answered ? new Answer(true, frame.answer, used) : new Answer(false, null, used);
    }

    /** Whether that object's type has a method of that name taking that many arguments, for a question to ask it. */
    public boolean answers(final Values.Obj target, final String method, final int arguments) {
        return this.methodTaking(target, method, arguments) != null;
    }

    /** Whether one of its threads is running instructions now, so it cannot be asked anything until it stops. */
    public boolean busy() {
        return this.running;
    }

    /** Whether a thread gave up its turn since the last time this was asked; asking forgets it. */
    public boolean takeGaveUpTurn() {
        final boolean gave = this.gaveUpTurn;
        this.gaveUpTurn = false;
        return gave;
    }

    /**
     * Runs up to {@code budget} instructions and says how many it used.
     *
     * <p>The budget is dealt out between the threads that can run, in turns of a slice each, so that
     * none of them finishes a tick's worth before another has begun. It stops early when nothing is
     * left that can run: the program finished, halted, or every thread is waiting. Whatever it did not
     * use is left, because a process that has nothing to do should not be charged for the tick.
     */
    public int step(final int budget) {
        int used = 0;
        if (this.debugger != null && this.debugger.paused()) {
            return 0;
        }
        try {
            this.wake();
            while (used < budget && !this.identity.halted()) {
                final List<ProgramThread> ready = this.scheduler.ready(this.canRun);
                if (ready.isEmpty()) {
                    break;
                }
                final int slice = Math.max(1, Math.min(SLICE, (budget - used) / ready.size()));
                final int first = this.scheduler.firstTurn(ready.size());
                int moved = 0;
                for (int k = 0; k < ready.size() && used < budget && !this.identity.halted(); k++) {
                    final int ran = this.run(ready.get((first + k) % ready.size()),
                            Math.min(slice, budget - used));
                    used += ran;
                    moved += ran;
                }
                this.scheduler.turned(first);
                if (moved == 0) {
                    break;
                }
            }
            /*
             * The last window was shut and the program has had its say about it: a program whose windows
             * are gone has nothing left to be looked at, and ends.
             */
            if (this.waiting.isEmpty() && this.windows.endsNow()) {
                this.exit(0);
            }
        } catch (final Halt halt) {
            this.halt(halt);
        } catch (final RuntimeException | StackOverflowError fault) {
            // What goes wrong between instructions (waking a thread, asking the machine) ends here too.
            this.halt(this.fault(fault, 0));
        }
        if (!this.told && this.endedForGood()) {
            // A program that ends leaves no line half written: what it had open is a line of its own.
            this.glass.handBack(this.console);
            this.console.close();
            this.closeOpenFiles();
            this.told = true;
            this.host.programEnded(this.machineId());
        }
        return used;
    }

    /**
     * Whether the program is over for good: halted, exited, or a program that runs at a terminal whose main thread has
     * returned with nothing left waiting. A script between its turns is not; it is asked again next tick.
     */
    private boolean endedForGood() {
        return this.identity.over() || (this.program.shape() != Shape.SCRIPT && this.main.frames.isEmpty()
                && this.waiting.isEmpty());
    }

    /* A thread with no call in progress has another where the main one has one waiting, or the card a cell left. */
    private boolean goesOn(final ProgramThread thread) {
        return thread.card != null ? this.nextCell(thread) : thread == this.main && this.take();
    }

    /** Whether a thread can be given the processor's instructions right now; what runs on the card has the card's. */
    private boolean runnable(final ProgramThread thread) {
        if (thread.waiting() || thread.card != null) {
            return false;
        }
        return !thread.frames.isEmpty() || (thread == this.main && !this.waiting.isEmpty());
    }

    /** Runs one thread for up to {@code allowance} instructions, or until it stops on its own. */
    private int run(final ProgramThread thread, final int allowance) {
        this.current = thread;
        thread.yielded = false;
        this.running = true;
        int used = 0;
        try {
            while (used < allowance && !this.identity.halted() && !thread.waiting() && !thread.yielded) {
                if (thread.frames.isEmpty() && !this.goesOn(thread)) {
                    break;
                }
                // A program being debugged stops before the line it was told to stop at, and spends nothing stopped.
                if (this.debugger != null && this.debugger.stops(thread)) {
                    break;
                }
                final Instruction about = this.debugger == null ? null : about(thread);
                used++;
                try {
                    this.executor.one(thread);
                } catch (final Halt halt) {
                    // A program that carries exceptions is thrown one in the halt's place, which it may catch.
                    if (!this.unwinder.caught(thread, halt)) {
                        this.halt(halt);
                    }
                } catch (final RuntimeException | StackOverflowError fault) {
                    // The runtime calls itself for a value inside a value: one too deep ends the program, not the game.
                    final Frame top = thread.frames.peek();
                    this.halt(this.fault(fault, top == null ? 0 : top.at));
                }
                /*
                 * Reaching into the machine costs more than moving a number about, and the difference is
                 * charged to this tick rather than hidden, so a program that talks to the world all the time
                 * gets through less of itself than one that does its own arithmetic.
                 */
                this.owed += this.heap.takeWork();
                if (this.debugger != null) {
                    this.debugger.charged(about, this.owed);
                }
                used += this.owed;
                this.owed = 0;
                if (thread.frames.isEmpty() && (thread.card == null || !thread.card.more())) {
                    this.ended(thread);
                }
            }
        } finally {
            /*
             * Counted once a turn rather than once an instruction: nothing reads the count in the middle of a
             * turn, and writing it to another object after every instruction is a measurable share of what an
             * instruction costs.
             */
            this.identity.spend(used);
            this.running = false;
        }
        return used;
    }

    /**
     * A failure of the runtime itself, made into the end of the one process it happened in.
     *
     * <p>A program cannot make the runtime throw by being wrong: every mistake it can make is checked and
     * halts with a message of its own. What arrives here is a fault of the machine, or of a listing
     * written by hand that no compiler would produce. Either way the server's tick is no place for it, so
     * the process stops and says so, and the machine is told so it can write down what is needed to find
     * the fault.
     */
    private Halt fault(final Throwable cause, final int line) {
        this.host.fault(this.name(), line, cause);
        return new Halt(Halt.Reason.FAULT, line, FAULT.with(cause.getClass().getSimpleName()));
    }

    /* The instruction a thread is about to carry out, which a debugger puts what it costs down to; null at the end. */
    private static Instruction about(final ProgramThread thread) {
        final Frame top = thread.frames.peek();
        return top == null || top.at < 0 || top.at >= top.method.length() ? null : top.method.instruction(top.at);
    }

    /**
     * A thread whose last call has returned.
     *
     * <p>Any thread but the main one is simply over. When the main thread of a program that runs at a
     * terminal returns, the program is over, and it takes its threads with it; a program that stays up
     * keeps its threads between ticks, since its main thread returns every tick by design.
     */
    private void ended(final ProgramThread thread) {
        if (thread != this.main) {
            this.end(thread);
            return;
        }
        if (this.waiting.isEmpty() && this.program.shape() != Shape.SCRIPT) {
            for (final ProgramThread other : List.copyOf(this.scheduler.threads())) {
                if (other != this.main) {
                    this.end(other);
                }
            }
        }
    }

    /** Lets every thread whose wait is over run again. */
    private void wake() {
        this.scheduler.wake(this.world);
    }

    /**
     * Waits for a line to be typed, spending nothing until it comes.
     *
     * <p>Nothing here blocks a thread: a thread that is waiting simply stops being given budget, and
     * the rest of the program carries on without it.
     */
    public void park() {
        this.scheduler.await(this.current, IWait.INPUT);
    }

    /** Lets every thread waiting on a typed line have budget again. */
    public void resume() {
        this.scheduler.wakeReaders();
    }

    /** The lines typed at the terminal this process is in front of, waiting for the program to read them. */
    private final ProgramInput input = new ProgramInput();
    /* The keys it reads one at a time, and the glass of the terminal while it draws on that by itself. */
    private final ProgramGlass glass = new ProgramGlass();

    /** The keys the program reads and the glass it draws on, for whoever shows its terminal. */
    public ProgramGlass glass() {
        return this.glass;
    }

    /** The glass of the terminal, the program's own from now on. */
    SystemScreen takeGlass() {
        return this.glass.takeOver(this.console);
    }

    /** Prints what the program says: among its lines, or where the cursor is on a glass of its own. */
    void print(final String text) {
        if (this.glass.drawing()) {
            this.glass.print(text);
        } else {
            this.console.print(text);
        }
    }

    /** Empties what the program printed, or its own glass. */
    void clearConsole() {
        if (this.glass.drawing()) {
            this.glass.clear();
        } else {
            this.console.clear();
        }
    }

    /** Waits for a key to be pressed, spending nothing until it is. */
    void parkForKey() {
        this.scheduler.await(this.current, IWait.KEY);
    }

    /**
     * Hands the process a key pressed at the terminal it is in front of, a letter by its own code. A thread stopped on
     * the read of a key carries on with it, and one reading a line on a glass of the program's own once Enter ends it.
     */
    public void offerKey(final int key) {
        final String line = this.glass.pressed(key, this.waitingForInput());
        if (line != null) {
            this.offerShownInput(line);
        } else {
            this.scheduler.wakeKeyReaders();
        }
    }

    /**
     * Hands the process a typed line; a thread stopped on a read carries on with it.
     *
     * <p>The line is written into the console as it is typed, the way a terminal echoes it: onto the open line, so
     * the question the program left open and the answer to it are one line, and a line typed ahead of any question
     * stands on its own.
     */
    public void offerInput(final String line) {
        this.print((line == null ? "" : line) + "\n");
        offerShownInput(line);
    }

    /**
     * Hands the process a line a terminal already showed as it was typed, as a kernel's tty does: the program reads it
     * as it reads any line, and it is not written into the console a second time.
     */
    public void offerShownInput(final String line) {
        this.input.offer(line);
        if (this.waitingForInput()) {
            this.resume();
        }
    }

    /**
     * Whether the process is stopped on a read: a thread waiting for a typed line, which is how a read that finds
     * nothing typed waits. The wait is written down with each thread, so a process put away mid-read and brought
     * back is still seen to be waiting.
     */
    public boolean waitingForInput() {
        return this.scheduler.anyReader();
    }

    /**
     * Names the program, as its own call to {@code Program.SetName} does; blank means no name. The object the program
     * holds itself by takes the new name too, since {@code Program.Current} hands back that same object every time.
     */
    void setName(final String value, final int line) {
        this.identity.rename(value);
        if (this.self != null) {
            // The name it had was the runtime's own text, let go as it is replaced: renames would fill the heap.
            final Object was = this.self.get("Name");
            this.self.set("Name", this.text(this.identity.name(), line));
            if (was instanceof String) {
                this.heap.release(was);
            }
        }
    }

    /** The name the program gave itself, or empty when it gave none. */
    public String name() {
        return this.identity.name();
    }

    /** The next line typed, or an empty string when none has been. */
    String takeInput() {
        return this.input.take();
    }

    /** Whether a typed line is waiting to be read. */
    boolean hasInput() {
        return this.input.has();
    }

    /** The next character typed, the end of its line included; the rest of the line waits for the next read. */
    char takeChar() {
        return this.input.takeChar();
    }

    /**
     * The next value typed, of {@code kind} (int, long, double, string or char), read off what is left of the line;
     * what follows it waits for the next read. Null when what was typed was not one.
     */
    Object scan(final String kind, final int line) {
        final ScanReading.Read read = ScanReading.of(kind, this.input.takeRest());
        this.input.putBack(read.rest());
        return read.value() instanceof String text ? this.text(text, line) : read.value();
    }

    /**
     * Puts a handler in the queue, to run on the main thread when it next has nothing else to do; false when the event
     * found no room and was dropped.
     */
    public boolean post(final Values.DelegateValue handler, final List<Object> arguments) {
        return this.events.post(handler, arguments);
    }

    /**
     * Hands an operating system a player wrote what came from the monitor, queued for its {@code OnInput}; false when
     * it was not taken.
     */
    public boolean deliverInput(final InputSent sent) {
        return this.events.deliverInput(sent);
    }

    /** Tells a kernel the player wrote that a code waits at its keyboard's port; false when it was not taken. */
    public boolean deliverKey() {
        return this.events.deliverKey();
    }

    /** How many calls are still waiting their turn, handlers among them. */
    public int waiting() {
        return this.waiting.size();
    }

    /** How many clicks and watch alerts found no room among the calls waiting and were let go. */
    long droppedEvents() {
        return this.waiting.dropped();
    }

    // windows

    /**
     * Opens a window on the machine's desktop, or on its terminal when the machine draws its windows in text.
     *
     * <p>A machine with neither has nowhere to put it and says so, which is the whole of what a
     * program needs to be told: a window is a thing a system with a screen has.
     */
    void openWindow(final Values.Obj window, final int line) {
        if (!this.host.hasDesktop() && !this.host.textMode()) {
            throw new Halt(Halt.Reason.NO_SUCH_MEMBER, line, NO_DESKTOP.text());
        }
        this.windows.open(window, line);
        this.host.reached(ProgramMilestone.WINDOW_OPENED);
    }

    /** Passes on to the host something the program did that is worth more than what it prints. */
    void reached(final ProgramMilestone milestone) {
        this.host.reached(milestone);
    }

    /** Closes a window, which takes it off the desktop; closing one that is not open is nothing at all. */
    void closeWindow(final Values.Obj window) {
        this.windows.close(window);
    }

    /** The windows this program has open, in the order it opened them. */
    public List<Values.Obj> windows() {
        return this.windows.all();
    }

    /** Why an error stopped the program, whose windows stand until somebody shuts them; empty for any other. */
    public Text fallen() {
        return this.identity.halted() ? this.identity.message() : Text.EMPTY;
    }

    /** The window of that number, or null when the program has no such window open. */
    public Values.Obj windowOf(final long id) {
        return this.windows.of(id);
    }

    /** Tells the program what a player did to one of its widgets; false when no part of the program heard it. */
    public boolean deliverUiEvent(final long window, final long widget, final String kind,
                                  final List<Object> values) {
        return this.events.deliverUiEvent(window, widget, kind, values);
    }

    // threads

    /** The thread of that number, or null once it is over. */
    private ProgramThread thread(final Object id) {
        return this.scheduler.thread(id);
    }

    /**
     * What the program holds a thread by, made the first time it is asked for.
     *
     * <p>{@code Running} is kept true to life on the object itself, so reading it is reading a field
     * like any other and costs what that costs.
     */
    Values.Obj tokenFor(final ProgramThread thread, final int line) {
        if (thread.token == null) {
            final Values.Obj token = new Values.Obj("Thread");
            token.set("Id", thread.id);
            token.set("Running", true);
            this.heap.allocate(token, Heap.HEADER + 2L * Heap.REFERENCE, line);
            thread.token = token;
        }
        return thread.token;
    }

    /** Starts a thread on the body a delegate holds, and hands back what the program holds it by. */
    Values.Obj spawn(final Object body, final int line) {
        final Frame first = this.bodyOf(body, line);
        final ProgramThread made = this.scheduler.start();
        this.host.reached(ProgramMilestone.THREAD_STARTED);
        made.frames.push(first);
        this.charge(START_COST);
        return this.tokenFor(made, line);
    }

    /* The first call of a thread that runs what a delegate holds, once there is room for one more thread. */
    private Frame bodyOf(final Object body, final int line) {
        if (!(body instanceof Values.DelegateValue delegate) || delegate.chain().isEmpty()) {
            throw new Halt(Halt.Reason.NO_OBJECT, line, NO_THREAD_BODY.text());
        }
        final Values.Bound bound = delegate.chain().getFirst();
        final MethodImage method = this.program.method(bound.owner(), bound.method(), bound.parameters());
        if (method == null || !method.hasCode()) {
            throw new Halt(Halt.Reason.NO_SUCH_MEMBER, line, NO_THREAD_METHOD.with(bound.method()));
        }
        if (this.scheduler.threads().size() >= CallDispatch.MOST_THREADS) {
            throw new Halt(Halt.Reason.REFUSED, line, TOO_MANY_THREADS.with(CallDispatch.MOST_THREADS));
        }
        return new Frame(method, bound.target());
    }

    // the graphics card

    /** What the machine's graphics card is worth to its programs in a tick, in instructions; 0 for none it computes on. */
    public void cardWorth(final int instructions) {
        this.cardWorth = instructions;
    }

    /** Whether something of the program runs on the graphics card, or waits its turn there. */
    public boolean onCard() {
        for (final ProgramThread thread : this.scheduler.threads()) {
            if (thread.card != null) {
                return !this.identity.over();
            }
        }
        return false;
    }

    /** Puts what a delegate holds to work on the card over that many cells, and hands back the thread it does it on. */
    Values.Obj startOnCard(final Object cells, final Object body, final int line) {
        // Asked for the checks alone: every cell makes a call of its own.
        this.bodyOf(body, line);
        if (this.cardWorth <= 0) {
            throw new Halt(Halt.Reason.REFUSED, line, NO_CARD.text());
        }
        final ProgramThread made = this.scheduler.start();
        made.card = new CardWork((Values.DelegateValue) body, Math.max(0, Numbers.toInt(cells)), 0);
        this.charge(START_COST);
        return this.tokenFor(made, line);
    }

    /**
     * Whether a {@code Gpu.Run} is still to wait: the first time it puts the card to work, and from then on it waits
     * for that to end.
     */
    boolean cardWaits(final Frame frame, final int count, final int line) {
        final ProgramThread mine = this.current;
        if (mine.runs == 0) {
            final Values.Obj token = this.startOnCard(frame.peek(1), frame.peek(), line);
            mine.runs = this.threadId(token, line);
        }
        if (this.thread(mine.runs) == null) {
            mine.runs = 0;
            return false;
        }
        this.scheduler.await(mine, new IWait.Join(mine.runs, 0L));
        return true;
    }

    /**
     * Runs what the program has on the card for up to {@code budget} instructions, which are the card's and no
     * processor's, and says how many it used.
     */
    public int stepCard(final int budget) {
        if (budget <= 0 || this.identity.over() || this.debugger != null && this.debugger.paused()) {
            return 0;
        }
        final List<ProgramThread> working = new ArrayList<>();
        for (final ProgramThread thread : this.scheduler.threads()) {
            if (thread.card != null && !thread.waiting()) {
                working.add(thread);
            }
        }
        int used = 0;
        try {
            for (final ProgramThread thread : working) {
                used += this.run(thread, Math.max(1, budget / working.size()));
                if (thread.frames.isEmpty() && !thread.card.more()) {
                    this.end(thread);
                }
            }
        } catch (final Halt halt) {
            this.halt(halt);
        } catch (final RuntimeException | StackOverflowError fault) {
            this.halt(this.fault(fault, 0));
        }
        return used;
    }

    /* Begins the call for the next cell of what a thread computes on the card; false once every cell had its own. */
    private boolean nextCell(final ProgramThread thread) {
        final CardWork card = thread.card;
        if (!card.more()) {
            return false;
        }
        final Values.Bound bound = card.work.chain().getFirst();
        final Frame frame = new Frame(this.program.method(bound.owner(), bound.method(), bound.parameters()),
                bound.target());
        CallDispatch.fill(frame, List.of(card.next++));
        thread.frames.push(frame);
        return true;
    }

    /** Ends a thread other than the main one: it lets go of what it locked and wakes whoever joined it. */
    private void end(final ProgramThread thread) {
        this.clearFrames(thread);
        thread.wait = IWait.NONE;
        if (thread.token != null) {
            thread.token.set("Running", false);
        }
        this.scheduler.remove(thread);
        this.locks.releaseAll(thread.id);
    }

    /** Puts the running thread to sleep for that many ticks; asking for none is asking for nothing. */
    void sleep(final long ticks) {
        if (ticks > 0) {
            final long now = this.host.tick();
            // A sum that wrapped negative would wake the sleeper at once, so a huge sleep stops at the largest tick.
            final long until = ticks > Long.MAX_VALUE - now ? Long.MAX_VALUE : now + ticks;
            this.scheduler.await(this.current, new IWait.Sleep(until));
        }
    }

    /**
     * Gives up the rest of the running thread's turn, so another thread has one sooner; on a cooperative system it
     * gives the machine to the next program as well.
     */
    void yieldTurn() {
        this.current.yielded = true;
        this.gaveUpTurn = true;
    }

    /** Stops the thread a program holds: stopping the main one ends the program's run, another one simply ends. */
    void stop(final Object token, final int line) {
        final ProgramThread target = this.thread(this.threadId(token, line));
        if (target == this.main) {
            this.clearFrames(this.main);
            this.waiting.clear();
            this.ended(this.main);
        } else if (target != null) {
            this.end(target);
        }
    }

    private Integer threadId(final Object token, final int line) {
        return this.tokenId(token, line, NO_THREAD);
    }

    /* The number a process or thread handle carries, or a halt saying what was not a handle. */
    private Integer tokenId(final Object token, final int line, final TextKey missing) {
        if (this.heap.alive(token, line) instanceof Values.Obj object && object.get("Id") instanceof Integer id) {
            return id;
        }
        throw new Halt(Halt.Reason.NO_OBJECT, line, missing.text());
    }

    /* The handle a wait was called on, which sits under the time given when there is one; null when it is missing. */
    private static Object handleBelow(final Frame frame, final int count) {
        return frame.stack.size() > count ? frame.stack.get(frame.stack.size() - 1 - count) : null;
    }

    /* The tick a wait of that many ticks runs out at; 0 when none was given, which means no deadline. */
    private long deadline(final long ticks) {
        return ticks > 0 ? this.host.tick() + ticks : 0L;
    }

    /**
     * Whether a join has to wait for another thread to end, setting up what wakes it when it does.
     *
     * <p>Nothing is taken off the stack until the wait is over, so the call can be asked again once the thread has
     * ended or the time given has run out, and asking it again is the same as asking it once. It does not wait for a
     * thread that is over or is the one asking, nor once its time has run out or when it was given none.
     */
    boolean joinWaits(final Frame frame, final int count, final int line) {
        final Object token = handleBelow(frame, count);
        final ProgramThread target = this.thread(this.threadId(token, line));
        final long ticks = count == 1 ? Numbers.toLong(frame.peek()) : 0L;
        // Read before the test, so it is forgotten whenever the call answers, as it always was.
        final boolean gaveUp = this.current.takeGaveUp();
        if (target == null || target == this.current || gaveUp || (count == 1 && ticks <= 0)) {
            return false;
        }
        this.scheduler.await(this.current, new IWait.Join(target.id, this.deadline(ticks)));
        return true;
    }

    /** Whether the thread a join asked about is over or is the one asking, which is what a join given time answers. */
    boolean joinOver(final Object token, final int line) {
        final ProgramThread target = this.thread(this.threadId(token, line));
        return target == null || target == this.current;
    }

    // watching the world

    /** What a watch is waiting for. A snapshot writes it by its name. */
    public enum Watching implements IStableName {
        /** Any change at all in what the network holds of that thing. */
        CHANGE("change"),
        /** The moment it falls to or below a number, and not again until it has gone back above. */
        BELOW("below"),
        /** The moment it rises to or above a number, and not again until it has gone back below. */
        ABOVE("above");

        private static final StableNames<Watching> NAMES = StableNames.of(Watching.class);

        private final String serializedName;

        Watching(final String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String serializedName() {
            return serializedName;
        }

        /**
         * The watch a snapshot names.
         *
         * @throws IllegalArgumentException for a name no watch declares, which only a damaged snapshot holds
         */
        static Watching named(final String name) {
            final Watching found = NAMES.find(name);
            if (found == null) {
                throw new IllegalArgumentException("no watch is named '" + name + "'");
            }
            return found;
        }
    }

    private final ProgramWatches watches = new ProgramWatches();

    /**
     * Asks to be told when what the network holds of something changes.
     *
     * <p>The program is handed a token. Disposing it stops the watch, which is the same gesture that
     * frees anything else, so there is nothing new to learn: what a program stops holding, it stops
     * paying for, and here it also stops being woken by.
     */
    public Values.Obj watch(final String item, final Watching kind, final long threshold,
                            final Values.DelegateValue handler, final int line) {
        if (handler == null || handler.chain().isEmpty()) {
            throw new Halt(Halt.Reason.NO_OBJECT, line, NO_WATCH_HANDLER.with(item));
        }
        if (this.watches.all().size() >= MOST_WATCHED) {
            throw new Halt(Halt.Reason.REFUSED, line, TOO_MANY_WATCHED.with(MOST_WATCHED));
        }
        final Values.Obj token = new Values.Obj("Subscription");
        token.set("Id", this.watches.nextId());
        token.set("Item", item.startsWith(WATCHED_FILE) ? item.substring(WATCHED_FILE.length()) : item);
        this.heap.allocate(token, Heap.HEADER + 2L * Heap.REFERENCE, line);
        this.watches.add(item, kind, threshold, handler, token);
        return token;
    }

    /**
     * Everything this process is watching, so whatever has the world can look each up once and no more,
     * however many watches are waiting on the same thing.
     */
    public List<String> watching() {
        return this.watches.watching();
    }

    /**
     * Hands in what the world now holds, and queues a call for every watch that was waiting for it.
     *
     * <p>A watch whose token the program has thrown away is dropped here rather than fired: stopping is
     * the program's to decide, and it decided. A call that finds no room among the calls waiting is
     * dropped and counted; the watch already holds the new number, so the next one to fire reads it.
     */
    public void deliver(final Map<String, Long> totals) {
        this.events.deliver(totals);
    }

    /** The program's method of that name bound to {@code self}, as a handler, or null when its type has none. */
    public Values.DelegateValue handlerFor(final Values.Obj self, final String name) {
        return this.events.handlerFor(self, name);
    }

    /*
     * Lets go of what a site's answered requests left behind: the writer a page was rendered through, the form read,
     * and every text put together on the way. It is done between two calls, when nothing of the program is half way,
     * and only once enough was taken since the last time, so its cost stays a share of what the requests themselves
     * cost; the program is charged for going through what it reaches.
     */
    private void tidy() {
        if (this.heap.used() < this.tidyAt) {
            return;
        }
        final Set<Object> reached = HeapReach.of(this);
        this.heap.keepOnly(reached);
        this.charge(reached.size() / Heap.LOOKS_AN_INSTRUCTION);
        this.tidyAgain();
    }

    private void tidyAgain() {
        this.tidyAt = this.heap.used() + Math.max(this.heap.budget() / SHARE_OF_ALL, this.heap.free() / SHARE_OF_ROOM);
    }

    // Starts the next call that was waiting on the main thread, if there is one and it has nothing else to do.
    private boolean take() {
        this.tidy();
        final Frame next = this.waiting.poll();
        if (next == null) {
            return false;
        }
        this.main.frames.push(next);
        return true;
    }

    /**
     * Stops the program for an exception nothing caught: it says what it was, as a halt does, and then the calls it was
     * thrown through.
     */
    void uncaught(final Text said, final List<Text> trace) {
        this.halt(new Halt(Halt.Reason.UNCAUGHT, 0, said));
        for (final Text call : trace) {
            this.console.write(call);
        }
    }

    /**
     * Unwinds every thread of a program being stopped politely, by sigma stop, the task manager or a kill with TERM:
     * the finally blocks each is inside run, and nothing else does. False, and nothing done, for a program that does
     * not carry exceptions, which has no finally block to run.
     */
    public boolean stopping() {
        if (this.identity.halted() || !this.unwinder.carried()) {
            return false;
        }
        boolean any = false;
        for (final ProgramThread thread : this.scheduler.threads()) {
            this.current = thread;
            this.unwinder.stop(thread);
            any |= !thread.frames.isEmpty();
        }
        return any;
    }

    void halt(final Halt halt) {
        // A program that cannot catch a read outside its memory dies with its system's own words for it.
        final Text said = halt.reason() == Halt.Reason.ACCESS_VIOLATION
                ? this.host.accessViolation(halt.text()) : halt.text();
        this.identity.halt(said);
        // Whoever has a window of it before them is shown that nothing answers there any more.
        this.windows.all().forEach(UiWidgets::touch);
        this.glass.handBack(this.console);
        this.console.close();
        this.console.write(said);
        if (halt.reason() == Halt.Reason.STACK_DEPTH) {
            this.host.reached(ProgramMilestone.STACK_OVERFLOW);
        } else if (halt.reason() == Halt.Reason.DIVIDE_BY_ZERO) {
            this.host.reached(ProgramMilestone.DIVIDE_BY_ZERO);
        }
        for (final ProgramThread thread : this.scheduler.threads()) {
            this.clearFrames(thread);
        }
        this.locks.clear();
    }

    /** Ends every call a thread has in progress, letting go of the blocks their stackalloc made. */
    private void clearFrames(final ProgramThread thread) {
        for (final Frame frame : thread.frames) {
            frame.releaseBlocks(this.memory);
        }
        thread.frames.clear();
    }

    // putting it away and back

    /**
     * Writes the whole process down: what it can still reach of what it has allocated, what each thread was doing,
     * and where each of its calls had got to.
     *
     * <p>Two names for one object come back as two names for one object, because everything the program can still
     * reach, and anything freed that something written still reaches, is written under a number and every reference
     * is written as that number. What it holds and can reach no more is counted, line by line, and not written.
     */
    public Snapshot save() {
        return ProcessSnapshotWriter.write(this);
    }

    /** Reads a process back out of what {@link #save()} wrote, ready to carry on where it stopped. */
    public static Process restore(final ProgramImage program, final Snapshot shot, final IHost host) {
        return ProcessSnapshotReader.read(program, shot, host);
    }

    /**
     * Closes the files the program left open when it ends, as C closes them at a program's exit: what was written to
     * them reaches the disk. Nothing is charged, since the program is over; a file that cannot be written says why on
     * the console, where the program's last words are.
     */
    private void closeOpenFiles() {
        final IWorldFunction close = this.host.bind(CLOSE_FILE);
        if (close == null) {
            return;
        }
        // Of its files alone: a program that never freed what it made ends without all of that being gone through.
        for (final Values.Obj file : List.copyOf(this.heap.files())) {
            if (OpenFile.isOpen(file)) {
                try {
                    close.call(bytes -> { }, file, new Object[0], 0);
                } catch (final Halt notWritten) {
                    this.console.write(notWritten.text());
                }
            }
        }
    }

    // odds and ends

    String text(final String value, final int line) {
        return this.heap.text(value, line);
    }

    /* Whether a type's starting values are still to be put in, waiting their turn or part way through on the main. */
    private boolean settingUp() {
        if (this.waiting.holds(AsmMethod.TYPE_SET_UP)) {
            return true;
        }
        for (final Frame frame : this.main.frames) {
            if (AsmMethod.TYPE_SET_UP.equals(frame.method.name())) {
                return true;
            }
        }
        return false;
    }

    /* The method of that name on that object's type taking that many arguments, or null: events go by name. */
    private MethodImage methodTaking(final Values.Obj target, final String name, final int arguments) {
        final TypeImage type = this.program.type(target.type());
        if (type == null) {
            return null;
        }
        for (final MethodImage method : type.methods().values()) {
            if (method.name().equals(name) && method.parameters().size() == arguments) {
                return method;
            }
        }
        return null;
    }

    /**
     * What a question the machine asked came to.
     *
     * @param given whether the method returned in time
     * @param value what it returned, or null for no answer
     * @param used  the instructions it took
     */
    public record Answer(boolean given, Object value, int used) {

        /** No answer, and nothing spent: the method is not there, or the program is down. */
        public static final Answer NONE = new Answer(false, null, 0);
    }
}
