/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import com.mojang.logging.LogUtils;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.IsaFit;
import dev.jstech.computers.os.EraMemory;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.player.SystemRun;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.LineRun;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.sigma.SigmaVersions;
import dev.jstech.computers.vm.program.HttpDelivery;
import dev.jstech.computers.vm.program.IProgramParent;
import dev.jstech.computers.vm.program.InputSent;
import dev.jstech.computers.vm.program.ProgramEntry;
import dev.jstech.computers.vm.program.ProgramImage;
import dev.jstech.computers.vm.program.ProgramPriority;
import dev.jstech.computers.vm.program.ProgramTable;
import dev.jstech.computers.vm.program.SettledOperation;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.api.language.ExecutionBalance;
import dev.jstech.computers.api.language.ILanguageProcess;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraTable;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.LongText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.ObjIntConsumer;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * The programs one computer is running, in whatever languages are registered.
 *
 * <p>A program is called once when it starts, once per tick after that if it is the sort that stays up,
 * and once more when it is stopped. It is never waited on: each tick the machine hands out the
 * instructions its processor is worth and every program spends its share and stops where it stands, so
 * one that loops forever costs the same tick as one that does nothing.
 *
 * <p>Nothing here knows any language. The programs are kept in a {@link ProgramTable}, and what a program was started
 * from is kept beside it: a listing, which the machine runs itself, or what a language runs, handed back to the
 * language that runs its extension. So a program that came back after a reload is the program that was running even
 * if the file has been deleted or edited since.
 */
@TextHolder
public final class MachinePrograms {

    /** What a program gets on the oldest machines when it did not ask for a size of its own. */
    public static final int DEFAULT_HEAP_MB = 1;
    /* What it gets by the machine's age: a runtime takes its share of the memory there is, which grew with time. */
    private static final EraTable<Integer> HEAPS = EraTable.of(DEFAULT_HEAP_MB)
            .from(HardwareEra.TRANSITION, 4)
            .from(HardwareEra.STANDARD, 8)
            .from(HardwareEra.ADVANCED, 16)
            .from(HardwareEra.EXA, 32);
    /* How many fallen programs are kept to be told of: one started over and over that falls each time fills no list. */
    private static final int MOST_FALLS = 16;

    /** What starting a file nothing installed runs says, whoever asked to start it. */
    static final TextKey NOTHING_RUNS =
            TextKey.of("jsc.service.programs.nothing_runs", "%s: nothing installed runs a .%s");

    private static final TextKey DOES_NOT_COMPILE =
            TextKey.of("jsc.service.programs.does_not_compile", "%s does not compile");
    private static final TextKey AND_MORE = TextKey.of("jsc.service.programs.and_more", "%s (and %s more)");
    private static final TextKey NOT_A_LISTING = TextKey.of("jsc.service.programs.not_a_listing", "this is not a %s");
    private static final TextKey CANNOT_RUN =
            TextKey.of("jsc.service.programs.cannot_run", "this is not something %s can run");
    private static final TextKey STARTED_AS = TextKey.of("jsc.service.programs.started_as", "%s started as %s");
    private static final TextKey NOT_BROUGHT_BACK = TextKey.of("jsc.service.programs.not_brought_back",
            "the programs that were running could not be brought back from the save");
    private static final TextKey A_SYSTEM = TextKey.of("jsc.service.programs.a_system",
            "%s is an operating system: install it, and the machine boots it");
    private static final TextKey NOT_A_SYSTEM = TextKey.of("jsc.service.programs.not_a_system",
            "%s holds no operating system this machine runs");

    /** The process an operating system a player wrote runs as: the machine's process 1. */
    public static final int SYSTEM_PID = 1;

    /** The most a program may ask for, because a script is not what a machine's memory is for. */
    public static final int MAX_HEAP_MB = 64;

    /**
     * The first number a program is given. The numbers below are the system's own: its first process and its
     * services, as a process list shows them, so a program a player starts is numbered after everything the system
     * started for itself and one number never names two things.
     */
    public static final int FIRST_PID = 1000;

    /**
     * What every farewell on one machine may spend between them in one tick: the programs stopped in a tick share
     * it, and a program that has not finished its farewell by the end of its share is stopped anyway.
     */
    static final int FAREWELL_PER_TICK = 4096;

    /** Who is waiting on a machine with no world to ask: nobody that can be found. */
    private static final Predicate<IProgramParent.Remote> NO_WORLD = parent -> false;

    /* How many of the latest endings are kept for the services to read. */
    private static final int ENDINGS_KEPT = 32;

    private static final Logger LOGGER = LogUtils.getLogger();

    /**
     * What came of asking for a program to start: its number, or why it did not.
     *
     * @param said what the machine says about it, to be put in the reader's language
     */
    public record Started(int id, Text said) {

        public boolean ok() {
            return this.id > 0;
        }

        /** What was said, in the English the machine keeps it in. */
        public String message() {
            return this.said.english();
        }

        static Started failed(final Text why) {
            return new Started(0, why);
        }
    }

    /**
     * A program that fell with nothing in front of any terminal.
     *
     * @param name       the file it was started from
     * @param why        what stopped it
     * @param atTerminal whether it was started at a terminal, where it says so itself; no other has to hear of it
     */
    public record Fall(String name, Text why, boolean atTerminal) {
    }

    /**
     * How a program in a container ended.
     *
     * @param code    the code it gave, or the one a system gives a program it killed or one that fell
     * @param written the lines it wrote
     */
    public record BoxEnding(int code, List<Text> written) {

        public BoxEnding {
            written = List.copyOf(written);
        }
    }

    /* The terminal a program in the background was started at, and how much of what it printed that one has shown. */
    private record Shown(int terminal, long written) {
    }

    private final ProgramTable<IMachineRuntime> table = new ProgramTable<>(FIRST_PID);
    private final TerminalFocus focus = new TerminalFocus(this.table, this::stop);
    private final ProgramTicker ticker = new ProgramTicker(this.table, this.focus, this::ended);
    /** How the machine tells a program on another machine that one it started here has ended. */
    private final ObjIntConsumer<IProgramParent.Remote> remoteEnded;
    /** Whether the machine has left the world. */
    private final BooleanSupplier away;
    /** What the machine has to tell its terminal the next time it is used, such as programs a save left out. */
    private final List<Text> notices = new ArrayList<>();
    /*
     * The programs started at a terminal that did not take it, a script for one, by number, with that terminal and how
     * much of what each printed it has shown: what they print comes out there, as a background job's lines do at the
     * terminal it was started from, closed or not, for as long as they run.
     */
    private final Map<Integer, Shown> background = new LinkedHashMap<>();
    /* The programs in a container, by number, each with the disk and the ports it sees as the machine's. */
    private final Map<Integer, ProgramBox> boxes = new LinkedHashMap<>();
    /* How each program in a container ended, by number, until its engine is told. */
    private final Map<Integer, BoxEnding> boxEndings = new LinkedHashMap<>();
    /*
     * How the latest programs to end ended, by number, failed or not, for the services started as them to be told; the
     * oldest go past the few kept, so programs nobody asks about leave nothing behind.
     */
    private final Map<Integer, Boolean> endings = new LinkedHashMap<>(ENDINGS_KEPT, 0.75f, false) {
        @Override
        protected boolean removeEldestEntry(final Map.Entry<Integer, Boolean> eldest) {
            return size() > ENDINGS_KEPT;
        }
    };
    /* The program being stopped as one that fell, while it is told it ended; 0 for none. */
    private int fellNow;
    /* The programs that fell with nobody at a terminal of theirs, since the machine last told of them. */
    private final List<Fall> falls = new ArrayList<>();

    /** Programs with no machine around them, where nothing on another machine can be told anything. */
    public MachinePrograms() {
        this((parent, program) -> {
        });
    }

    /**
     * @param remoteEnded how the machine tells a program on another machine that one it started here has ended, given
     *                    that program and the number of the one that ended
     */
    public MachinePrograms(final ObjIntConsumer<IProgramParent.Remote> remoteEnded) {
        this(remoteEnded, () -> false);
    }

    /**
     * @param remoteEnded how the machine tells a program on another machine that one it started here has ended
     * @param away        whether the machine has left the world, broken or with the piece of world it stood in
     */
    public MachinePrograms(final ObjIntConsumer<IProgramParent.Remote> remoteEnded, final BooleanSupplier away) {
        this.remoteEnded = remoteEnded;
        this.away = away;
    }

    /**
     * Whether the machine these run on is out of the world: its piece of world was put away with its programs saved,
     * which come back as others, so whatever still holds these talks to nobody.
     */
    public boolean gone() {
        return this.away.getAsBoolean();
    }

    /** The memory a program gets on a machine as old as {@code era} when neither it nor its caller asks for a size. */
    public static int defaultHeapMb(@Nullable final Era era) {
        return era == null ? DEFAULT_HEAP_MB : HEAPS.get(era);
    }

    /**
     * The programs that fell since this was last asked, with why, each told once: those in front of a terminal, which
     * says it there, and those another program waits on are not among them.
     */
    public List<Fall> takeFalls() {
        if (this.falls.isEmpty()) {
            return List.of();
        }
        final List<Fall> taken = List.copyOf(this.falls);
        this.falls.clear();
        return taken;
    }

    /** Whether any of the programs has run without stopping for at least {@code ticks} by the game tick {@code now}. */
    public boolean anyUpFor(final long now, final long ticks) {
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            if (one.upFor(now, ticks)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Every program the machine lists, in the order they started, as screens read them: a list of its own, built
     * when asked, whose programs cannot be reached through it.
     */
    public List<ProgramView> view() {
        final List<ProgramView> listed = new ArrayList<>(this.table.running().size());
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            listed.add(new ProgramView(one));
        }
        return listed;
    }

    /** The program of that number, or null. */
    public ProgramEntry<IMachineRuntime> byId(final int id) {
        return this.table.byId(id);
    }

    /**
     * Takes a number for something running here that is not one of these programs (a window a desktop opened), from
     * the same count, so a number a kernel prints for it never names a program too.
     */
    public int takePid() {
        return this.table.takeId();
    }

    /** Whether anything is running at all, which is what lets a machine skip the work entirely. */
    public boolean isEmpty() {
        return this.table.isEmpty();
    }

    /**
     * Charges the machine for work done on its behalf outside its programs (a Gateway answering a
     * ComputerCraft computer, say): the next tick's programs get that much less, and a debt larger than
     * one tick's worth carries over, so a hammered bridge slows this machine and nothing else.
     */
    public void owe(final int credits) {
        this.ticker.owe(credits);
    }

    /** What the machine still owes for work done outside its programs. */
    public int owed() {
        return this.ticker.owed();
    }

    /** The megabytes every running program is holding between them. */
    public int heapMb() {
        return this.table.heapMb();
    }

    /** The program the terminal being spoken for is holding, or 0; see {@link TerminalFocus}. */
    public int held() {
        return this.focus.held();
    }

    /** The terminals of the machine the program of that number stands in front of. */
    public List<Integer> frontedBy(final int id) {
        return this.focus.holding(id);
    }

    /** The terminals of the machine with a program in front of them. */
    public List<Integer> frontTerminals() {
        return this.focus.terminals();
    }

    /** The terminals of the machine something of these prints at: a program in front of one, or in its background. */
    public Set<Integer> terminals() {
        final Set<Integer> out = new LinkedHashSet<>(this.focus.terminals());
        this.background.values().forEach(shown -> out.add(shown.terminal()));
        return out;
    }

    /** Says the terminal is now waiting on that program. */
    public void hold(final int id) {
        this.focus.hold(id);
    }

    /** Hands a line typed at the terminal to the program it is holding; false when it holds none. */
    public boolean offerInput(final String line) {
        return this.focus.offerInput(line);
    }

    /** Hands a key pressed at the terminal to the program it is holding. */
    public void offerKey(final int key) {
        this.focus.offerKey(key);
    }

    /**
     * Whether a program is still going: running, or parked until something it waits for, or a script that has
     * finished its turn and is asked again next tick. A program that returned or halted is not, even while it stays
     * listed for its terminal or its parent to read.
     */
    public static boolean running(final ILanguageProcess process) {
        final ILanguageProcess.State state = process.state();
        return state == ILanguageProcess.State.RUNNING || state == ILanguageProcess.State.PARKED
                || (state == ILanguageProcess.State.FINISHED && process.isService());
    }

    /**
     * How a program's state reads to a person: a program stopped on a read is waiting for input, and a script between
     * its turns is parked, since it is asked again next tick and is not over.
     */
    public static String stateOf(final ILanguageProcess process) {
        if (process.waitingForInput()) {
            return "input";
        }
        final boolean betweenTurns = process.state() == ILanguageProcess.State.FINISHED && process.isService();
        return (betweenTurns ? ILanguageProcess.State.PARKED : process.state()).name().toLowerCase(Locale.ROOT);
    }

    /**
     * What a running program holds of its machine's memory besides its heap: its code, its stack and the kernel's books
     * on it, as a real process holds, by the machine's era; nothing on the earliest machines, whose systems ran a
     * program in what memory there was. A program started over and over (a fork bomb) fills the memory with it, which a
     * Frames machine goes down for and a Unix kernel ends processes for.
     */
    public static int processMb(@Nullable final Era era) {
        return era != null && era.isAtLeast(HardwareEra.TRANSITION) ? EraMemory.scaled(1, era) : 0;
    }

    /**
     * Whether a machine runs files with that extension: its own listings, the files a language runs, and the source
     * of a language that only compiles, which the machine compiles on the way in.
     */
    public static boolean runs(final String extension) {
        return MachineListing.claims(extension) || JsComputersApi.languages().runnerOf(extension) != null
                || compilerOnly(extension) != null;
    }

    /** The language that only compiles and is written in files with that extension, or null. */
    @Nullable
    /* The instruction set of the machine's processor, or nothing for a host that is not a computer with one. */
    private static String isaOf(final BlockEntity machine) {
        final ComputerBuild build = machine instanceof IOsHost host ? host.currentBuild() : null;
        return build == null || build.isa() == null ? "" : build.isa().id();
    }

    private static IProgrammingLanguage compilerOnly(final String extension) {
        final IProgrammingLanguage language = JsComputersApi.languages().sourceOf(extension);
        return language != null && language.binaryExtensions().isEmpty() ? language : null;
    }

    /** What runs a program a language started or brought back, keeping what it writes in the view it was given. */
    private static IMachineRuntime runtimeOf(final ILanguageProcess process, final HostedView view,
                                             final IProgrammingLanguage language) {
        return process instanceof IMachineRuntime runtime ? runtime : new HostedRuntime(process, view, language);
    }

    /** What the machine has to tell its terminal, oldest first; each is handed over once. */
    public List<Text> drainNotices() {
        if (this.notices.isEmpty()) {
            return List.of();
        }
        final List<Text> told = List.copyOf(this.notices);
        this.notices.clear();
        return told;
    }

    /** Lets the terminal go, clearing the program away if it had already finished. */
    public void release() {
        this.focus.release();
    }

    /** Has {@code typed} write down what the program in front prints from here on, and how it ends. */
    public void follow(final LineRun typed) {
        this.focus.setRun(typed);
    }

    /** Whether the program in front is the one {@code typed} follows. */
    public boolean followedBy(final LineRun typed) {
        return this.focus.run() == typed;
    }

    /** The line that follows the program in front, which is then followed no more; null when none does. */
    @Nullable
    public LineRun unfollow() {
        final LineRun typed = this.focus.run();
        this.focus.setRun(null);
        return typed;
    }

    /** That the program in front printed {@code lines}, for whoever follows it. */
    public void heard(final List<WireLine> lines) {
        final LineRun typed = this.focus.run();
        if (typed != null) {
            typed.lines(lines);
        }
    }

    /** The shell that started the program in front gives the prompt that comes back when it returns. */
    public void holdPrompt(final CliLine prompt) {
        this.focus.setPrompt(prompt);
    }

    /** That prompt, or null when no shell gave one. */
    @Nullable
    public CliLine heldPrompt() {
        return this.focus.prompt();
    }

    /** What the held program has printed since this was last asked, and never the same line twice. */
    public List<Text> unseen() {
        return this.focus.unseen();
    }

    /**
     * The share of the machine's processors the program of that number has used about the last second, from nothing
     * to all, by the instructions it spent: what a task manager shows beside it. Nothing for one not running.
     */
    public double cpuShare(final int id) {
        return this.ticker.shownShare(id);
    }

    /** The dots the program of that number drew on its canvases about the last second, which a graphics card draws. */
    public double dotsASecond(final int id) {
        return this.ticker.dotsASecond(id);
    }

    /** Says what the machine's graphics card is worth to its programs in a tick, in instructions; 0 for none. */
    public void cardWorth(final int instructions) {
        this.ticker.cardWorth(instructions);
    }

    /** The share of the machine's graphics card the program of that number computed with about the last second. */
    public double cardShare(final int id) {
        return this.ticker.cardShare(id);
    }

    /** The share of it all the machine's programs computed with together. */
    public double cardShare() {
        return this.ticker.cardShare();
    }

    /** The dots every program of the machine drew together about the last second. */
    public double dotsASecond() {
        return this.ticker.dotsASecond();
    }

    /**
     * Says the program of that number was started at the terminal without taking it: what it prints comes out at the
     * terminal, while the prompt stays the player's.
     */
    public void printsAtTerminal(final int id) {
        // From its first line: what it printed as it started is what it printed at this terminal too.
        this.background.put(id, new Shown(AtTerminal.now(), 0L));
    }

    /**
     * What the programs running in the background at the terminal have printed since this was last asked, oldest
     * program first, and never the same line twice. One that has ended is let go of once its last lines are read.
     */
    public List<Text> backgroundUnseen() {
        if (this.background.isEmpty()) {
            return List.of();
        }
        final int terminal = AtTerminal.now();
        final List<Text> fresh = new ArrayList<>();
        final Iterator<Map.Entry<Integer, Shown>> each = this.background.entrySet().iterator();
        while (each.hasNext()) {
            final Map.Entry<Integer, Shown> shown = each.next();
            if (shown.getValue().terminal() != terminal) {
                continue;
            }
            final ProgramEntry<IMachineRuntime> one = this.table.byId(shown.getKey());
            if (one == null) {
                each.remove();
                continue;
            }
            final List<Text> kept = one.process().consoleText();
            final long written = one.process().written();
            final int lines = (int) Math.min(written - shown.getValue().written(), kept.size());
            shown.setValue(new Shown(terminal, written));
            if (lines > 0) {
                fresh.addAll(kept.subList(kept.size() - lines, kept.size()));
            }
            if (!running(one.process())) {
                each.remove();
            }
        }
        return fresh;
    }

    /**
     * Starts a program from the text it was compiled to.
     *
     * <p>Which language runs it follows from what the file is called, so a machine runs whatever is
     * registered without knowing any of them by name.
     */
    public Started start(final String name, final String binary, final int heapMb,
                         final BlockEntity machine) {
        return this.start(name, binary, heapMb, machine, List.of(), IProgramParent.NONE, ProgramPriority.MEDIUM);
    }

    /**
     * The same, started by another program, here or on another machine, with what it was given and how urgently.
     * One started by a program keeps what it leaves (its output and its exit code) for as long as that program is
     * there to read it.
     *
     * @param args     what the program's {@code Program.Args} will read
     * @param parent   the program that started it, or none for one started at the prompt
     * @param priority how urgently it runs; a low one is passed over every other round of the tick
     */
    public Started start(final String name, final String binary, final int heapMb,
                         final BlockEntity machine, final List<String> args, final IProgramParent parent,
                         final ProgramPriority priority) {
        final int dot = name.lastIndexOf('.');
        final String extension = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        // A built program (an .exe, an .app, or a Unix's bare name) is the listing under the name its system runs.
        final boolean listing = MachineListing.claims(extension)
                || MachineListing.mayBeBuilt(extension) && MachineListing.isListing(binary);
        final IProgrammingLanguage runner = listing ? null : JsComputersApi.languages().runnerOf(extension);
        final IProgrammingLanguage compiler = listing || runner != null ? null : compilerOnly(extension);
        if (!listing && runner == null && compiler == null) {
            return Started.failed(NOTHING_RUNS.with(name, extension));
        }
        /*
         * A file of source is compiled here, on the way in, under the file's own name so the program's errors quote
         * it: a language that only compiles gives back a listing the machine runs itself, and one that runs its own
         * source gives back what it runs. What the machine keeps is what came out.
         */
        final IProgrammingLanguage writtenIn = compiler != null ? compiler
                : runner != null && runner.sourceExtensions().contains(extension) ? runner : null;
        String runnable = binary;
        if (writtenIn != null) {
            final List<IProgrammingLanguage.SourceText> sources = new ArrayList<>();
            sources.add(new IProgrammingLanguage.SourceText(name, binary));
            // Built for the machine's own processor, so source written for it runs on a PowerPC or a 68k as well.
            final String isa = isaOf(machine);
            // The machine's era is a symbol the source's directives can ask about, as its processor is.
            final Era era = machine instanceof IOsHost host ? host.installedEra() : null;
            final IProgrammingLanguage.CompileResult built = writtenIn.compile(sources,
                    new IProgrammingLanguage.CompileOptions(isa, IProgrammingLanguage.CompileOptions.NEWEST,
                            era == null ? List.of() : List.of(SigmaVersions.symbolOf(era.id()))));
            if (!built.ok()) {
                final List<IProgrammingLanguage.Complaint> complaints = built.complaints();
                if (complaints.isEmpty()) {
                    return Started.failed(DOES_NOT_COMPILE.with(name));
                }
                // The compiler's own line is quoted as it said it; how many more there are is the machine's to say.
                final Text first = complaints.getFirst().text();
                return Started.failed(complaints.size() > 1 ? AND_MORE.with(first, complaints.size() - 1) : first);
            }
            runnable = built.binary();
        }
        final int room = Math.clamp(heapMb <= 0 ? defaultHeapMb(machine instanceof IOsHost host ? host.displayEra()
                : null) : heapMb, 1, MAX_HEAP_MB);
        final long heapBytes = (long) room * 1024 * 1024;
        final List<String> given = args == null ? List.of() : args;
        final IMachineRuntime process;
        if (runner == null && MachineListing.holdsSystem(runnable)) {
            return Started.failed(A_SYSTEM.with(name));
        }
        if (runner == null) {
            process = MachineListing.start(runnable, heapBytes, machine, given);
            if (process == null) {
                // A listing that says what is wrong with it is worth more than being told it is not one.
                final var problem = MachineListing.firstProblem(runnable, machine);
                return Started.failed(CliTexts.SAID_BY.with(name, problem == null
                        ? NOT_A_LISTING.with(MachineListing.LABEL) : problem.text()));
            }
        } else {
            final HostedView view = new HostedView(machine, heapBytes);
            final ILanguageProcess started = runner.start(runnable, view, given);
            if (started == null) {
                return Started.failed(CliTexts.SAID_BY.with(name, CANNOT_RUN.with(runner.displayName())));
            }
            process = runtimeOf(started, view, runner);
        }
        final int id = this.table.takeId();
        process.identify(id);
        final long now = machine.getLevel() == null ? ProgramEntry.STARTED_UNKNOWN : machine.getLevel().getGameTime();
        this.table.add(new ProgramEntry<>(id, name, runnable, room, process, parent, args, priority, now));
        return new Started(id, STARTED_AS.with(name, id));
    }

    /**
     * Boots an operating system a player wrote from its listing (computers/docs/design/player-systems.md): it runs as
     * the machine's process 1, holding up to {@code heapMb} of memory, and is told the machine is coming up. One that
     * was running is stopped first.
     */
    public Started boot(final String name, final String listing, final int heapMb, final BlockEntity machine) {
        final int room = Math.max(1, heapMb);
        final SigmaProgram system = MachineListing.boot(listing, (long) room * 1024 * 1024, machine);
        if (system == null) {
            return Started.failed(NOT_A_SYSTEM.with(name));
        }
        this.stop(SYSTEM_PID);
        system.identify(SYSTEM_PID);
        final long now = machine.getLevel() == null ? ProgramEntry.STARTED_UNKNOWN : machine.getLevel().getGameTime();
        this.table.add(new ProgramEntry<>(SYSTEM_PID, name, listing, room, system, IProgramParent.NONE, List.of(),
                ProgramPriority.MEDIUM, now));
        return new Started(SYSTEM_PID, STARTED_AS.with(name, SYSTEM_PID));
    }

    /** Gives the program of that number another priority; false when there is none of that number here. */
    public boolean setPriority(final int id, final ProgramPriority priority) {
        final ProgramEntry<IMachineRuntime> one = this.table.byId(id);
        if (one == null) {
            return false;
        }
        this.table.add(new ProgramEntry<>(one.id(), one.file(), one.binary(), one.heapMb(), one.process(),
                one.parent(), one.args(), priority, one.startedAt()));
        return true;
    }

    /** The operating system a player wrote running here as process 1, or null when none is. */
    @Nullable
    SigmaProgram system() {
        final ProgramEntry<IMachineRuntime> one = this.byId(SYSTEM_PID);
        return one != null && one.process() instanceof SigmaProgram system ? system : null;
    }

    /** Hands the system a player wrote what came from the monitor; false when none runs or it was not taken. */
    public boolean deliverSystemInput(final InputSent sent) {
        final SigmaProgram system = this.system();
        return system != null && system.deliverInput(sent);
    }

    /**
     * Hands a key from the monitor to a kernel the player wrote: its codes, down and up, put at its keyboard's port
     * one after another, each followed by the kernel's {@code OnKey}. False when the system is no such kernel, so the
     * key goes the way a system written with ISystem takes it.
     */
    public boolean deliverKernelKey(final SystemRun run, final InputSent sent) {
        final SigmaProgram system = this.system();
        if (system == null || !system.answers(KernelHooks.ON_KEY, 0)) {
            return false;
        }
        for (final int code : KernelHooks.codesOf(sent)) {
            if (run.pushKey(code)) {
                system.deliverKey();
            }
        }
        return true;
    }

    /** Whether the system running here is a kernel the player wrote in the new Σ. */
    public boolean runsKernel() {
        final SigmaProgram system = this.system();
        return system != null && system.answers(KernelHooks.ON_SLICE, 1);
    }

    /**
     * Hands every program listening what a ComputerCraft computer said through a Gateway; how many heard
     * it. A machine where nobody is listening simply drops it, which is what a message nobody wants is.
     */
    public int deliverGatewayMessage(final int from, final String text, final long tick) {
        int heard = 0;
        // Hearing a message only queues a call, so the table cannot change under this walk.
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            if (one.process().deliverGatewayMessage(from, text, tick)) {
                heard++;
            }
        }
        return heard;
    }

    /** Whether any program here waits on the network: an Operation settling, or its event log. */
    public boolean listensToNetwork() {
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            if (one.process().listensToNetwork()) {
                return true;
            }
        }
        return false;
    }

    /** Tells every program here that waits on it that an Operation of the network settled. */
    public void deliverSettled(final SettledOperation operation) {
        // Hearing it only queues a call, so the table cannot change under this walk.
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            one.process().deliverSettled(operation);
        }
    }

    /** Tells every program here that waits on it that an entry was written to the network's event log. */
    public void deliverNetworkEvent(final String level, final String machine, final String text, final long tick) {
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            one.process().deliverNetworkEvent(level, machine, text, tick);
        }
    }

    /** Hands every program of the machine that hears {@code channel} the value sent on it. */
    public void deliverChannel(final String channel, final String from, final String value, final long tick) {
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            one.process().deliverChannel(channel, from, value, tick);
        }
    }

    /**
     * Whether a program here other than the one numbered {@code program} has {@code port} open, for connections or for
     * single messages (computers/docs/design/internet.md).
     */
    public boolean portTaken(final int port, final boolean datagrams, final int program) {
        final ProgramBox box = this.boxes.get(program);
        // One in a container has every port of it to itself: only the one it is published on is the machine's.
        final int outside = box == null ? port : box.outside(port);
        return outside != ProgramBox.UNPUBLISHED && holderOf(outside, datagrams, program) != null;
    }

    /** Puts the program numbered {@code program} in a container, which it stays in until it ends. */
    public void box(final int program, final ProgramBox box) {
        this.boxes.put(program, box);
    }

    /** Whether any program here runs in a container, or ended in one with its engine not told yet. */
    public boolean boxed() {
        return !this.boxes.isEmpty() || !this.boxEndings.isEmpty();
    }

    /** How the program numbered {@code program} ended in its container, said once; null when it has not. */
    @Nullable
    public BoxEnding takeBoxEnding(final int program) {
        return this.boxEndings.remove(program);
    }

    /** The file of the machine that the program numbered {@code program} means by {@code path}. */
    public String pathFor(final int program, final String path) {
        final ProgramBox box = this.boxes.get(program);
        return box == null ? path : box.path(path);
    }

    /**
     * Hands the connection {@code id} made to {@code port} to the program listening there, giving its number, or 0
     * when no program here listens on it, which refuses the connection.
     */
    public int acceptConnection(final int port, final long id, final String remote, final int remotePort) {
        final ProgramEntry<IMachineRuntime> holder = holderOf(port, false, 0);
        return holder != null && holder.process().deliverConnection(this.portOf(holder, port), id, remote, remotePort)
                ? holder.id() : 0;
    }

    /**
     * What came of an HTTP request sent to a port here: the number of the program that has the port open, 0 for none,
     * and what its server did with it.
     */
    public record HttpHanded(int program, HttpDelivery delivery) {
    }

    /** Hands an HTTP request sent to {@code port} to the program serving it (computers/docs/design/internet.md). */
    public HttpHanded deliverHttpRequest(final int port, final long id, final String method, final String target,
                                         final List<String> headers, final String body, final String remote,
                                         final boolean secure) {
        final ProgramEntry<IMachineRuntime> holder = holderOf(port, false, 0);
        if (holder == null) {
            return new HttpHanded(0, new HttpDelivery(HttpDelivery.NOT_SERVED, List.of(), ""));
        }
        return new HttpHanded(holder.id(), holder.process().deliverHttpRequest(this.portOf(holder, port), id, method,
                target, headers, body, remote, secure));
    }

    /** Hands the program numbered {@code program} the answer to its HTTP request; false when it no longer waits. */
    public boolean deliverHttpReply(final int program, final long id, final int status, final String body,
                                    final List<String> headers, final String error) {
        final IMachineRuntime caller = this.runningProgram(program);
        return caller != null && caller.deliverHttpReply(id, status, body, headers, error);
    }

    /** Hands a single message sent to {@code port} to the program bound there; false when none is. */
    public boolean deliverDatagram(final int port, final String from, final int fromPort, final String value,
                                   final long tick) {
        final ProgramEntry<IMachineRuntime> holder = holderOf(port, true, 0);
        return holder != null
                && holder.process().deliverDatagram(this.portOf(holder, port), from, fromPort, value, tick);
    }

    /* The running program that has {@code port} open, for connections or single messages, other than {@code except}. */
    @Nullable
    private ProgramEntry<IMachineRuntime> holderOf(final int port, final boolean datagrams, final int except) {
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            // One that fell is still listed, and answers nobody: its port is as shut as the port of one that is gone.
            if (one.id() != except && running(one.process())
                    && one.process().holdsPort(this.portOf(one, port), datagrams)) {
                return one;
            }
        }
        return null;
    }

    /* The port of its own that {@code one} has behind the machine's port {@code port}: another, in a container. */
    private int portOf(final ProgramEntry<IMachineRuntime> one, final int port) {
        final ProgramBox box = this.boxes.get(one.id());
        return box == null ? port : box.behind(port);
    }

    /**
     * A port a program here has open, as {@code netstat} lists it.
     *
     * @param program   the number of the program
     * @param name      the program's name
     * @param datagrams whether it takes single messages rather than connections
     * @param port      the port
     */
    public record OpenPort(int program, String name, boolean datagrams, int port) {
    }

    /** Every port the running programs here have open, connections' first, each program's in the order it opened. */
    public List<OpenPort> openPorts() {
        final List<OpenPort> out = new ArrayList<>();
        for (final boolean datagrams : new boolean[] {false, true}) {
            for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
                if (!running(one.process())) {
                    continue;
                }
                final ProgramBox box = this.boxes.get(one.id());
                for (final int port : one.process().openPorts(datagrams)) {
                    // A container's port that nobody published is open to nothing outside it.
                    final int outside = box == null ? port : box.outside(port);
                    if (outside != ProgramBox.UNPUBLISHED) {
                        out.add(new OpenPort(one.id(), one.process().name(), datagrams, outside));
                    }
                }
            }
        }
        return out;
    }

    /** The running program numbered {@code program}, which a connection of its is delivered to; null when gone. */
    @Nullable
    public IMachineRuntime runningProgram(final int program) {
        final ProgramEntry<IMachineRuntime> one = this.byId(program);
        return one != null && running(one.process()) ? one.process() : null;
    }

    /** The windows a program has open on the machine's desktop; empty for one that has none. */
    public List<Values.Obj> windowsOf(final int id) {
        final ProgramEntry<IMachineRuntime> one = this.byId(id);
        return one == null ? List.of() : one.process().windows();
    }

    /** Hands over every window the machine's programs have open, with the number of the program that owns it. */
    public void eachWindow(final ObjIntConsumer<Values.Obj> each) {
        // Reading a window changes nothing in the table, so the table is walked without a copy.
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            for (final Values.Obj window : one.process().windows()) {
                each.accept(window, one.id());
            }
        }
    }

    /**
     * Hands a program what a player did to one of its widgets; false when there is no such program, no
     * such window, or nothing there that answers.
     */
    public boolean deliverUiEvent(final int id, final long window, final long widget, final String kind,
                                  final List<Object> values) {
        final ProgramEntry<IMachineRuntime> one = this.byId(id);
        return one != null && one.process().deliverUiEvent(window, widget, kind, values);
    }

    /**
     * Hands a line from one program to another on this machine.
     *
     * <p>True when the other program is there to take it, whether or not it does anything with it; a
     * program that has returned or stopped, or was never here, is not there even while it stays listed for its
     * terminal or its parent to read, and one with too many calls already waiting cannot take it.
     */
    public boolean send(final int from, final int to, final String text, final long tick) {
        final ProgramEntry<IMachineRuntime> target = this.byId(to);
        return target != null && running(target.process()) && target.process().deliverMessage(from, text, tick);
    }

    /**
     * Tells whoever may be waiting on a program that it has ended: every other program on this machine, and the program
     * on another machine that started it. A wait on a program of the same number elsewhere wakes too, and asks again.
     */
    void ended(final int id) {
        final ProgramEntry<IMachineRuntime> one = this.table.byId(id);
        // Its connections end with it, and the programs at their other ends are told.
        if (one != null) {
            PortTraffic.ended(this, id, one.process().connectionIds());
            // The requests it was serving are reset under their callers, and its own calls go with it.
            HttpTraffic.ended(this, id);
            /*
             * One halted by an error, killed at once or for memory, or that gave a code other than zero failed, as
             * systemd counts a service's end; one stopped with its farewell, as SIGTERM stops one, ended well.
             */
            final boolean halted = one.process().state() == ILanguageProcess.State.HALTED;
            this.endings.put(id, id == this.fellNow || halted || one.process().exitCode() != 0);
            if (this.boxes.remove(id) != null) {
                final int gave = one.process().exitCode();
                this.boxEndings.put(id, new BoxEnding(id == this.fellNow ? KILLED : gave != 0 ? gave : halted ? 1 : 0,
                        one.process().consoleText()));
            }
            // One in front of a terminal says there why it stopped, and one another program waits on says it to that.
            if (halted && !this.focus.holds(id) && one.parent() instanceof IProgramParent.None
                    && this.falls.size() < MOST_FALLS) {
                this.falls.add(new Fall(one.file(), one.process().message(), this.background.containsKey(id)));
            }
        }
        // Being told only wakes a wait, so the table cannot change under this walk.
        for (final ProgramEntry<IMachineRuntime> other : this.table.running()) {
            if (other.id() != id) {
                other.process().programEnded(id);
            }
        }
        if (one != null && one.parent() instanceof IProgramParent.Remote remote) {
            this.remoteEnded.accept(remote, id);
        }
    }

    /**
     * Whether program {@code id} failed when it ended, said once: true for one halted by an error, killed at once or
     * for memory, or ending with a code other than zero; null when it has not ended, or ended too long ago to be
     * remembered.
     */
    @Nullable
    public Boolean takeEnding(final int id) {
        return this.endings.remove(id);
    }

    /** Tells one program here that a program it started on another machine has ended; nothing when it is gone. */
    public void tellEnded(final int program, final int ended) {
        final ProgramEntry<IMachineRuntime> one = this.byId(program);
        if (one != null) {
            one.process().programEnded(ended);
        }
    }

    /**
     * Stops a program, letting it say goodbye first.
     *
     * <p>The farewell is paid for out of the machine's farewell budget for the tick rather than its programs'
     * credits, because a machine that is being taken apart cannot be asked to wait several ticks for it; a program
     * stopped once that budget is spent is stopped without one.
     */
    public boolean stop(final int id) {
        return this.stop(id, true);
    }

    /**
     * Stops a program, with its farewell or at once: what kill -9 does gives none, as SIGKILL gives none, so neither
     * its finally blocks nor its goodbye run.
     */
    public boolean stop(final int id, final boolean farewell) {
        return this.stop(id, farewell, !farewell);
    }

    /**
     * Stops a program the machine ended for want of memory, as a kernel's out-of-memory killer ends one: with its
     * farewell, but counted as a program that fell, so a service it was is started again as its unit says.
     */
    public boolean stopFallen(final int id) {
        return this.stop(id, true, true);
    }

    /* Stops a program; one that fell (killed at once, or for memory) ends as a failure, as systemd counts it. */
    private boolean stop(final int id, final boolean farewell, final boolean fell) {
        final ProgramEntry<IMachineRuntime> one = this.byId(id);
        if (one == null) {
            return false;
        }
        if (farewell) {
            this.ticker.farewell(one.process());
        }
        this.fellNow = fell ? id : 0;
        this.ended(id);
        this.fellNow = 0;
        this.table.remove(id);
        this.focus.forget(id);
        return true;
    }

    /** Stops everything, as a machine being turned off or broken does, sharing a tick's farewell budget evenly. */
    public void stopAll() {
        final List<ProgramEntry<IMachineRuntime>> all = this.table.all();
        final int share = this.ticker.farewellShare(all.size());
        for (final ProgramEntry<IMachineRuntime> one : all) {
            this.ticker.farewell(one.process(), share);
            // Everything here is going, so only a program on another machine that started one of these is told.
            if (one.parent() instanceof IProgramParent.Remote remote) {
                this.remoteEnded.accept(remote, one.id());
            }
            PortTraffic.ended(this, one.id(), one.process().connectionIds());
            HttpTraffic.ended(this, one.id());
            this.table.remove(one.id());
            this.focus.forget(one.id());
        }
        this.boxes.clear();
        this.boxEndings.clear();
    }

    /**
     * Paces each program by the part of it in swap (computers/docs/design/hardware.md): {@code percents} gives the
     * share of its speed each runs at by its number, and one not named runs at its own.
     */
    public void slowBySwap(final Map<Integer, Integer> percents) {
        for (final ProgramEntry<IMachineRuntime> entry : this.table.all()) {
            entry.process().slowedTo(percents.getOrDefault(entry.id(), IsaFit.FULL_SPEED));
        }
    }

    /** Gives the machine's instructions out and runs them, with all the time in the world. */
    public void tick(final int credits) {
        this.tick(credits, Long.MAX_VALUE, null);
    }

    /** The same, with a way to look up what the network holds and still no deadline. */
    public void tick(final int credits, final ToLongFunction<String> stock) {
        this.tick(credits, Long.MAX_VALUE, stock);
    }

    /** The same, bounded by the clock, on a machine with no world to find other machines in. */
    public void tick(final int credits, final long deadline, final ToLongFunction<String> stock) {
        this.tick(credits, deadline, stock, NO_WORLD);
    }

    /**
     * The same, bounded by the clock, with a way to look up what the network holds and a way to ask
     * whether a program on another machine is still waiting on one started here.
     *
     * <p>Everything being watched is looked up once, however many programs are watching it, and the
     * answers are handed to each of them. A machine watching nothing pays nothing for the ability.
     *
     * <p>Every program that is still going gets the same share of the tick, dealt in turns so none
     * finishes its share before another has begun, and the tick ends early when the deadline passes,
     * with the program that went without first in line next time. A program that stays up and has
     * finished what it was asked to do is asked again, which is what makes it stay up.
     *
     * @param credits  how many instructions the machine's processors are worth this tick
     * @param deadline when the tick must end, on {@link System#nanoTime()}; one already passed runs
     *                 nothing, and one far in the future never interrupts
     * @param stock    what the network holds of an item, or null on a machine that cannot ask
     * @param waiting  whether the program on another machine that started one here is still there; only
     *                 ever asked about a program that has finished
     */
    public void tick(final int credits, final long deadline, final ToLongFunction<String> stock,
                     final Predicate<IProgramParent.Remote> waiting) {
        this.tick(credits, deadline, stock, waiting, SchedulePolicy.MOD);
    }

    /**
     * The same, with the credits handed out as {@code policy} says: as the mod's systems do, or as the kernel of a
     * player's system says (computers/docs/design/player-systems.md). Returns the instructions the tick spent, of
     * {@code credits}: how hard the machine worked.
     */
    public int tick(final int credits, final long deadline, final ToLongFunction<String> stock,
                    final Predicate<IProgramParent.Remote> waiting, final SchedulePolicy policy) {
        return this.ticker.tick(credits, deadline, stock, waiting, policy);
    }

    // across a reload

    /**
     * The form a machine's programs are written in. A save in any other form is not read and never converted: the
     * programs in it are left out, and the machine says so.
     */
    private static final int FORMAT = 1;

    private static final String FORMAT_KEY = "format";
    private static final String LISTINGS = "listings";
    private static final String CHECKSUM = "checksum";
    private static final String TEXT = "text";
    private static final String LISTING = "listing";
    private static final String HOSTED = "hosted";
    private static final String LANGUAGE = "language";
    private static final String VERSION = "version";
    private static final String PROGRAMS = "programs";
    private static final String NEXT = "next";
    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String BINARY = "binary";
    private static final String HEAP = "heap";
    private static final String STATE = "state";
    private static final String PARENT = "parent";
    private static final String REMOTE_PARENT = "remoteParent";
    private static final String MACHINE = "machine";
    private static final String NODE = "node";
    private static final String ARGS = "args";
    private static final String PRIORITY = "priority";
    private static final String STARTED = "started";
    private static final String BACKGROUND = "background";
    private static final String TERMINAL = "terminal";
    private static final String BOX = "box";
    private static final String BOX_ROOT = "root";
    private static final String BOX_FOLDER = "folder";
    private static final String BOX_PORT = "port:";
    /* The code of a program killed at once, or for memory: what a shell shows for SIGKILL. */
    private static final int KILLED = 137;

    /**
     * Writes every running program down.
     *
     * <p>A listing is written once however many programs run it, and each of them names it by its checksum. A program
     * of another language is written inside an envelope naming that language and the version of what it wrote.
     */
    public void save(final CompoundTag tag) {
        final ListTag written = new ListTag();
        final Map<String, String> listings = new LinkedHashMap<>();
        for (final ProgramEntry<IMachineRuntime> one : this.table.running()) {
            // A program a debugger holds is the debugger's, and is gone with it when the world is put away.
            if (one.process().debugged()) {
                continue;
            }
            final CompoundTag each = new CompoundTag();
            each.putInt(ID, one.id());
            each.putString(NAME, one.file());
            final IProgrammingLanguage language = one.process().language();
            if (language == null) {
                final String checksum = ProgramImage.checksumOf(one.binary());
                listings.putIfAbsent(checksum, one.binary());
                each.putString(LISTING, checksum);
            } else {
                final CompoundTag envelope = new CompoundTag();
                envelope.putString(LANGUAGE, language.id().toString());
                envelope.putInt(VERSION, language.stateVersion());
                LongText.put(envelope, BINARY, one.binary());
                each.put(HOSTED, envelope);
            }
            each.putInt(HEAP, one.heapMb());
            each.putInt(PARENT, one.parent() instanceof IProgramParent.Local local ? local.program() : 0);
            if (one.parent() instanceof IProgramParent.Remote remote) {
                final CompoundTag from = new CompoundTag();
                from.putLong(MACHINE, remote.machine());
                from.putUUID(NODE, remote.node());
                from.putInt(ID, remote.program());
                each.put(REMOTE_PARENT, from);
            }
            final ListTag args = new ListTag();
            for (final String arg : one.args()) {
                args.add(StringTag.valueOf(arg));
            }
            each.put(ARGS, args);
            each.putString(PRIORITY, one.priority().serializedName());
            each.putLong(STARTED, one.startedAt());
            final Shown shown = this.background.get(one.id());
            if (shown != null) {
                each.putBoolean(BACKGROUND, true);
                if (shown.terminal() != AtTerminal.PROMPT) {
                    each.putInt(TERMINAL, shown.terminal());
                }
            }
            final ProgramBox box = this.boxes.get(one.id());
            if (box != null) {
                final CompoundTag around = new CompoundTag();
                around.putString(BOX_ROOT, box.root());
                around.putString(BOX_FOLDER, box.workdir());
                box.published().forEach((outside, inside) -> around.putInt(BOX_PORT + outside, inside));
                each.put(BOX, around);
            }
            final CompoundTag state = new CompoundTag();
            one.process().save(state);
            each.put(STATE, state);
            written.add(each);
        }
        final ListTag kept = new ListTag();
        for (final Map.Entry<String, String> listing : listings.entrySet()) {
            final CompoundTag each = new CompoundTag();
            each.putString(CHECKSUM, listing.getKey());
            LongText.put(each, TEXT, listing.getValue());
            kept.add(each);
        }
        tag.putInt(FORMAT_KEY, FORMAT);
        tag.put(LISTINGS, kept);
        tag.put(PROGRAMS, written);
        tag.putInt(NEXT, this.table.nextId());
        this.focus.save(tag);
        this.ticker.save(tag);
    }

    /**
     * Takes over the programs {@code checkpoint} saved of another machine, beside this one's own, each carrying on from
     * where the checkpoint caught it: what a Neverstop partner does when its primary goes down. Each is given a number
     * of this machine's, since the one it had there may be taken here, and one started by a program of the fallen
     * machine has its parent forgotten, as that program is now here under another number; how many were taken.
     */
    public int absorb(final CompoundTag checkpoint, final BlockEntity machine) {
        final MachinePrograms caught = new MachinePrograms(this.remoteEnded);
        caught.load(checkpoint, machine);
        int taken = 0;
        for (final ProgramEntry<IMachineRuntime> entry : caught.table.all()) {
            final int id = this.table.takeId();
            entry.process().identify(id);
            this.table.add(new ProgramEntry<>(id, entry.file(), entry.binary(), entry.heapMb(), entry.process(),
                    entry.parent() instanceof IProgramParent.Local ? IProgramParent.NONE : entry.parent(),
                    entry.args(), entry.priority(), entry.startedAt()));
            taken++;
        }
        return taken;
    }

    /**
     * Reads them back, each one carrying on from where it stopped.
     *
     * <p>A save in another form, or one naming a listing it does not hold, brings nothing back: every program in it is
     * left out, with a line in the log and a notice for the machine's terminal. A program whose language is not
     * installed, or whose language does not take what it wrote, is left out alone.
     */
    public void load(final CompoundTag tag, final BlockEntity machine) {
        this.background.clear();
        this.boxes.clear();
        this.boxEndings.clear();
        final ListTag written = tag.getList(PROGRAMS, Tag.TAG_COMPOUND);
        final Map<String, String> listings = tag.getInt(FORMAT_KEY) == FORMAT ? listingsOf(tag) : null;
        if (listings == null || !namesOnlyWhatItHolds(written, listings)) {
            this.discard(machine);
            return;
        }
        this.table.restart(tag.getInt(NEXT));
        this.focus.load(tag);
        this.ticker.load(tag);
        for (int i = 0; i < written.size(); i++) {
            final CompoundTag each = written.getCompound(i);
            final String name = each.getString(NAME);
            final String binary;
            final IMachineRuntime process;
            if (each.contains(HOSTED, Tag.TAG_COMPOUND)) {
                final CompoundTag envelope = each.getCompound(HOSTED);
                binary = LongText.get(envelope, BINARY);
                process = restoreHosted(name, envelope, each.getCompound(STATE), each.getInt(HEAP), machine);
            } else {
                binary = listings.get(each.getString(LISTING));
                process = MachineListing.restore(binary, each.getCompound(STATE), machine);
            }
            if (process != null) {
                final List<String> args = new ArrayList<>();
                final ListTag given = each.getList(ARGS, Tag.TAG_STRING);
                for (int j = 0; j < given.size(); j++) {
                    args.add(given.getString(j));
                }
                process.identify(each.getInt(ID));
                this.table.add(new ProgramEntry<>(each.getInt(ID), name, binary,
                        each.getInt(HEAP), process, parentOf(each), args,
                        ProgramPriority.named(each.getString(PRIORITY)),
                        each.contains(STARTED) ? each.getLong(STARTED) : ProgramEntry.STARTED_UNKNOWN));
                // Still printing at the terminal; what it printed before the save has been shown already.
                if (each.getBoolean(BACKGROUND)) {
                    this.background.put(each.getInt(ID), new Shown(each.getInt(TERMINAL), process.written()));
                }
                if (each.contains(BOX, Tag.TAG_COMPOUND)) {
                    this.boxes.put(each.getInt(ID), boxOf(each.getCompound(BOX)));
                }
            }
        }
        // The program the terminal held may not have come back, and the terminal cannot stay pointed at nothing.
        this.focus.letGoOfMissing();
    }

    private static ProgramBox boxOf(final CompoundTag around) {
        final Map<Integer, Integer> published = new LinkedHashMap<>();
        for (final String key : around.getAllKeys()) {
            if (key.startsWith(BOX_PORT)) {
                published.put(Integer.parseInt(key.substring(BOX_PORT.length())), around.getInt(key));
            }
        }
        return new ProgramBox(around.getString(BOX_ROOT), around.getString(BOX_FOLDER), published);
    }

    /** The listings a save holds, by checksum, or null when one of them is not the text its checksum names. */
    @Nullable
    private static Map<String, String> listingsOf(final CompoundTag tag) {
        final ListTag kept = tag.getList(LISTINGS, Tag.TAG_COMPOUND);
        final Map<String, String> listings = new LinkedHashMap<>();
        for (int i = 0; i < kept.size(); i++) {
            final CompoundTag each = kept.getCompound(i);
            final String text = LongText.get(each, TEXT);
            if (!ProgramImage.checksumOf(text).equals(each.getString(CHECKSUM))) {
                return null;
            }
            listings.put(each.getString(CHECKSUM), text);
        }
        return listings;
    }

    /** Whether every program in a save names a listing the save holds, or sits in an envelope naming its language. */
    private static boolean namesOnlyWhatItHolds(final ListTag written, final Map<String, String> listings) {
        for (int i = 0; i < written.size(); i++) {
            final CompoundTag each = written.getCompound(i);
            final boolean hosted = each.contains(HOSTED, Tag.TAG_COMPOUND)
                    && !each.getCompound(HOSTED).getString(LANGUAGE).isBlank();
            if (!hosted && !listings.containsKey(each.getString(LISTING))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Brings a program of another language back out of its envelope, or null when that language is not installed or
     * does not take what the program wrote; either way the log says which program was left out.
     */
    @Nullable
    private static IMachineRuntime restoreHosted(final String name, final CompoundTag envelope, final CompoundTag state,
                                                 final int heapMb, final BlockEntity machine) {
        final String named = envelope.getString(LANGUAGE);
        final ResourceLocation id = ResourceLocation.tryParse(named);
        final IProgrammingLanguage language = id == null ? null : JsComputersApi.languages().get(id);
        if (language == null) {
            LOGGER.warn("The program '{}' on the machine at {} was left out: no language called {} is installed", name,
                    where(machine), named);
            return null;
        }
        final HostedView view = new HostedView(machine, (long) Math.clamp(heapMb, 1, MAX_HEAP_MB) * 1024 * 1024);
        final ILanguageProcess restored =
                language.restore(LongText.get(envelope, BINARY), state, envelope.getInt(VERSION), view);
        if (restored == null) {
            LOGGER.warn("The program '{}' on the machine at {} was left out: {} did not bring it back", name,
                    where(machine), named);
            return null;
        }
        return runtimeOf(restored, view, language);
    }

    /**
     * Forgets all a save held of the machine's programs, as a machine does with a save it cannot read: nothing written
     * in another form is guessed at. The log says so, and so does the machine's terminal the next time it is used.
     */
    private void discard(@Nullable final BlockEntity machine) {
        this.table.restart(0);
        this.focus.load(new CompoundTag());
        this.ticker.load(new CompoundTag());
        LOGGER.warn("The programs saved on the machine at {} were left out: the save is not in a form this version "
                + "reads", where(machine));
        this.notices.add(NOT_BROUGHT_BACK.text());
    }

    /** Where a machine is, for the log. */
    private static Object where(@Nullable final BlockEntity machine) {
        return machine == null ? "no place" : machine.getBlockPos();
    }

    /** The program that started this one: on another machine, on this one, or none. */
    private static IProgramParent parentOf(final CompoundTag each) {
        if (each.contains(REMOTE_PARENT, Tag.TAG_COMPOUND)) {
            final CompoundTag from = each.getCompound(REMOTE_PARENT);
            if (from.hasUUID(NODE)) {
                return new IProgramParent.Remote(from.getLong(MACHINE), from.getUUID(NODE), from.getInt(ID));
            }
        }
        final int local = each.getInt(PARENT);
        return local > 0 ? new IProgramParent.Local(local) : IProgramParent.NONE;
    }

    // what the machine is worth

    /**
     * What a machine's processors are worth in a tick, given their cores times their megahertz added up.
     *
     * <p>It follows the clock with no ceiling, so a faster machine really does get through more of a
     * program in the same second, however fast it is; an old machine still moves. What keeps a machine
     * from taking the server's tick with it is not a cap on these but the clock the tick is run against
     * (see {@link ServerTickDeadline}).
     */
    public static int creditsFor(final long coreMegahertz) {
        if (coreMegahertz <= 0) {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE,
                Math.max(coreMegahertz / ExecutionBalance.MEGAHERTZ_PER_INSTRUCTION,
                        ExecutionBalance.LEAST_INSTRUCTIONS_PER_TICK));
    }
}
