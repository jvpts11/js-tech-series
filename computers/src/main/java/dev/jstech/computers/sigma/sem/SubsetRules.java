/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.sem;

import dev.jstech.computers.sigma.DiagnosticBag;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaError;
import dev.jstech.computers.sigma.ast.CompilationUnit;
import dev.jstech.computers.sigma.ast.IDecl;
import dev.jstech.computers.sigma.ast.IExpr;
import dev.jstech.computers.sigma.ast.INode;
import dev.jstech.computers.sigma.ast.IStmt;
import dev.jstech.computers.sigma.ast.TypeRef;
import dev.jstech.computers.sigma.lower.Lowerer;
import dev.jstech.computers.vm.system.SystemApi;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * What the subset does not have, reported where it was written.
 *
 * <p>Every message names the thing and then says what to write instead, because there is a way to write all of
 * it: an interface is a class whose methods are virtual, a record is a struct, a foreach is a for over the
 * array's length. A subset without those answers would be a list of refusals rather than a language.
 *
 * <p>The walk is over the tree rather than over the symbols, so a construct is reported at the place it was
 * typed and one that never resolved is still reported. The switches over the tree's own kinds are exhaustive on
 * purpose: these hierarchies are sealed, so a node type added later stops this file compiling until somebody has
 * decided whether the subset has it.
 */
@TextHolder
public final class SubsetRules {

    /** The types the subset's library does not carry, whatever a program tries to name them for. */
    private static final Set<String> ABSENT_TYPES = Set.of("List", "Map", "Thread");

    /**
     * What each type of the subset's library offers, which is a fraction of what the same type offers the full
     * language. The rest of a type is not hidden so much as absent: these machines had no floating point worth
     * rounding, no second process to message and no list to hand anybody.
     */
    private static final Map<String, Set<String>> LIBRARY = Map.ofEntries(
            Map.entry("Console", Set.of("Print", "PrintLine", "Clear", "ReadLine", "ReadInt", "ReadBool", "Read",
                    "Scan", "ReadKey", "HasKey", "GotoXY", "TextColor", "TextBackground", "ResetColor")),
            Map.entry("File", Set.of("Exists", "Read", "Write", "Append", "Delete", "Open", "Move")),
            // A file opened as C's fopen opens one, which the smaller language's own stdio works on.
            Map.entry("FILE", Set.of("Close", "ReadLine", "Read", "Scan", "Write", "Seek", "Position", "AtEnd")),
            Map.entry("Program", Set.of("Name", "Args", "Exit")),
            Map.entry("Math", Set.of("Abs", "Min", "Max", "Floor", "Ceil", "Sqrt", "Pow", "Sin", "Cos", "Tan", "Asin",
                    "Acos", "Atan", "Atan2", "Exp", "Log", "Log10")),
            Map.entry("Convert", Set.of("ToInt", "ToDouble", "ToBool", "ToString")),
            Map.entry("Time", Set.of("Tick", "Day")),
            Map.entry("Computer", Set.of("Name", "RamMb", "Online")),
            Map.entry("Script", Set.of("OnInit", "OnTick", "OnDestroy")),
            Map.entry("Sound", Set.of("Beep", "Tones", "Play", "Stop")),
            Map.entry("Speaker", Set.of("Named", "Name", "Play")),
            // A bus of the network, set as its window sets it: what bus() comes down to, and every setting.
            Map.entry("Bus", Set.of("Named", "Name", "On", "Off", "Continuous", "OnDemand", "ReadWrite", "ReadOnly",
                    "WriteOnly", "Only", "AllBut", "Tag", "Keep", "Max", "Priority", "Fuzzy", "WhenStock",
                    "WhenStockTag", "Between", "After", "Item")),
            Map.entry("BusItem", Set.of("Bus", "Item", "Keep", "Max")),
            // A Redstone Interface of the machine: what redstone() comes down to, its two modes and its strength.
            Map.entry("Redstone", Set.of("Named", "Name", "In", "Out", "Level")),
            // The crafting network's parts: what craftInterface() and craftRouter() come down to, and their settings.
            Map.entry("CraftInterface", Set.of("Named", "Name", "Exclusive", "MaxJobs", "Pause", "Resume", "Route")),
            Map.entry("CraftRouter", Set.of("Named", "Name", "Only", "AllBut", "Any", "Tag", "Fuzzy")),
            // What rand and srand come down to, and nothing past them: a whole number drawn, and a start chosen.
            Map.entry("Random", Set.of("Next", "Seed")),
            /*
             * The calls of a player's system that take and give plain values (computers/docs/design/player-systems.md):
             * what hands over a list or a process is the full language's, which has those to hold them in.
             */
            Map.entry("Boot", Set.of("Line", "Logo", "Progress", "Done")),
            Map.entry("Panic", Set.of("Halt", "Page", "Colours", "RebootAfter")),
            Map.entry("Screen", Set.of("Write", "WriteLine", "Clear", "Cursor", "Colours", "Columns", "Rows")),
            Map.entry("Processes", Set.of("Stop", "SetPriority", "Yield")),
            Map.entry("Disk", Set.of("FreeMb", "SizeMb")),
            Map.entry("Keys", SystemApi.KEYS.stream().map(SystemApi.KeyName::name).collect(Collectors.toSet())),
            Map.entry("Memory", Set.of("TotalMb", "FreeMb", "HeldBy", "Refuse", "GoDown")),
            Map.entry("Services", Set.of("Register", "Start", "Stop", "Status")),
            Map.entry("Drivers", Set.of("Has")),
            Map.entry("Desktop", Set.of("Start", "Stop", "Current")));

    /*
     * What the subset does not have, and what to write instead, in pairs: the first fills "Sigma has no %s", the
     * second the advice after it. A construct named by its keyword or a type by its name is not here, since those
     * are code and read the same in every language.
     */
    private static final TextKey LIBRARY_NAMED = TextKey.of("jsc.sigma.subset_rules.library", "'%s' library");
    /** What to write instead of a name Σ's library has not, which is also refused where a name is looked up. */
    static final TextKey LIBRARY_INSTEAD = TextKey.of("jsc.sigma.subset_rules.library_instead",
            "everything Sigma has is in %s");
    private static final TextKey LIBRARY_MEMBERS = TextKey.of("jsc.sigma.subset_rules.library_members",
            "Sigma's %s has %s");
    private static final TextKey INTERFACES = TextKey.of("jsc.sigma.subset_rules.interfaces", "interfaces");
    private static final TextKey INTERFACES_INSTEAD = TextKey.of("jsc.sigma.subset_rules.interfaces_instead",
            "write a class whose methods are virtual and stand on it instead");
    private static final TextKey RECORDS = TextKey.of("jsc.sigma.subset_rules.records", "records");
    private static final TextKey RECORDS_INSTEAD = TextKey.of("jsc.sigma.subset_rules.records_instead",
            "write a struct with the same fields");
    private static final TextKey ABSTRACT_CLASSES = TextKey.of("jsc.sigma.subset_rules.abstract_classes",
            "abstract classes");
    private static final TextKey ABSTRACT_CLASSES_INSTEAD = TextKey.of(
            "jsc.sigma.subset_rules.abstract_classes_instead",
            "write a class with virtual methods that do nothing, and stand on that");
    private static final TextKey EVENTS = TextKey.of("jsc.sigma.subset_rules.events", "events");
    private static final TextKey EVENTS_INSTEAD = TextKey.of("jsc.sigma.subset_rules.events_instead",
            "keep the object that wants telling and call a method on it");
    private static final TextKey PROPERTIES = TextKey.of("jsc.sigma.subset_rules.properties", "properties");
    private static final TextKey PROPERTIES_INSTEAD = TextKey.of("jsc.sigma.subset_rules.properties_instead",
            "write a field, or a method that gives the value back");
    private static final TextKey ABSTRACT_METHODS = TextKey.of("jsc.sigma.subset_rules.abstract_methods",
            "abstract methods");
    private static final TextKey ABSTRACT_METHODS_INSTEAD = TextKey.of(
            "jsc.sigma.subset_rules.abstract_methods_instead", "give it a body that does nothing and write virtual");
    private static final TextKey TYPE_ARGUMENTS = TextKey.of("jsc.sigma.subset_rules.type_arguments",
            "types with arguments in angle brackets");
    private static final TextKey TYPE_ARGUMENTS_INSTEAD = TextKey.of("jsc.sigma.subset_rules.type_arguments_instead",
            "write an array, or a type of your own that holds exactly what you need");
    private static final TextKey LIST_INSTEAD = TextKey.of("jsc.sigma.subset_rules.list_instead",
            "use an array, and a count of your own beside it");
    private static final TextKey MAP_INSTEAD = TextKey.of("jsc.sigma.subset_rules.map_instead",
            "use two arrays, or walk one array looking for the key");
    private static final TextKey THREAD_INSTEAD = TextKey.of("jsc.sigma.subset_rules.thread_instead",
            "these machines run one thing at a time");
    private static final TextKey VAR_INSTEAD = TextKey.of("jsc.sigma.subset_rules.var_instead",
            "write the type out");
    private static final TextKey FOREACH_INSTEAD = TextKey.of("jsc.sigma.subset_rules.foreach_instead",
            "write a for over the array's Length");
    private static final TextKey LOCK_INSTEAD = TextKey.of("jsc.sigma.subset_rules.lock_instead",
            "these machines run one thing at a time, so nothing is being raced for");
    private static final TextKey LAMBDAS = TextKey.of("jsc.sigma.subset_rules.lambdas", "lambdas");
    private static final TextKey LAMBDAS_INSTEAD = TextKey.of("jsc.sigma.subset_rules.lambdas_instead",
            "write a method and call it, since there is nothing here that takes code as a value");
    private static final TextKey INTERPOLATION = TextKey.of("jsc.sigma.subset_rules.interpolation",
            "strings with holes in them");
    private static final TextKey INTERPOLATION_INSTEAD = TextKey.of("jsc.sigma.subset_rules.interpolation_instead",
            "add the pieces together with +");
    private static final TextKey GOTO_CASE_INSTEAD = TextKey.of("jsc.sigma.subset_rules.goto_case_instead",
            "put a label of your own before the case's statements, and goto that");
    private static final TextKey SEALED_INSTEAD = TextKey.of("jsc.sigma.subset_rules.sealed_instead",
            "leave the word out");
    private static final TextKey STATIC_CLASSES = TextKey.of("jsc.sigma.subset_rules.static_classes",
            "static classes");
    private static final TextKey STATIC_CLASSES_INSTEAD = TextKey.of("jsc.sigma.subset_rules.static_classes_instead",
            "write a class whose members are all static, and never make one");
    private static final TextKey PARAMS_INSTEAD = TextKey.of("jsc.sigma.subset_rules.params_instead",
            "take an array, and make one where you call");
    private static final TextKey LOCAL_FUNCTIONS = TextKey.of("jsc.sigma.subset_rules.local_functions",
            "local functions");
    private static final TextKey LOCAL_FUNCTIONS_INSTEAD = TextKey.of(
            "jsc.sigma.subset_rules.local_functions_instead", "write a method of the class beside this one");
    private static final TextKey TUPLES = TextKey.of("jsc.sigma.subset_rules.tuples", "tuples");
    private static final TextKey EXCEPTIONS = TextKey.of("jsc.sigma.subset_rules.exceptions", "exceptions");
    private static final TextKey EXCEPTIONS_INSTEAD = TextKey.of("jsc.sigma.subset_rules.exceptions_instead",
            "give back a code that says what went wrong, and test it where you call");
    private static final TextKey EXTENSION_METHODS = TextKey.of("jsc.sigma.subset_rules.extension_methods",
            "extension methods");
    private static final TextKey EXTENSION_METHODS_INSTEAD = TextKey.of(
            "jsc.sigma.subset_rules.extension_methods_instead", "write a static method and hand it the value");
    private static final TextKey OPERATORS = TextKey.of("jsc.sigma.subset_rules.operators",
            "operators of your own types");
    private static final TextKey OPERATORS_INSTEAD = TextKey.of("jsc.sigma.subset_rules.operators_instead",
            "write a static method with a name, and call it");
    private static final TextKey INDEXERS = TextKey.of("jsc.sigma.subset_rules.indexers", "indexers");
    private static final TextKey INDEXERS_INSTEAD = TextKey.of("jsc.sigma.subset_rules.indexers_instead",
            "write a method that takes the key, and one that takes the key and the value");
    private static final TextKey TUPLES_INSTEAD = TextKey.of("jsc.sigma.subset_rules.tuples_instead",
            "write a struct with a field for each value");
    /** What to write instead of nameof, which is refused where a call is checked: a method may be called nameof. */
    static final TextKey NAMEOF_INSTEAD = TextKey.of("jsc.sigma.subset_rules.nameof_instead",
            "write the name in quotes");
    private static final TextKey UNSAFE_INSTEAD = TextKey.of("jsc.sigma.subset_rules.unsafe_instead",
            "Sigma is unsafe throughout, as C was, so leave the word out");

    private final DiagnosticBag diagnostics;

    /** The names of the types the program declares itself, which are the program's own whatever they are called. */
    private final Set<String> ownTypes = new HashSet<>();

    public SubsetRules(final DiagnosticBag diagnostics) {
        this.diagnostics = diagnostics;
    }

    /** Whether the smaller language's library has a type of that name. */
    public static boolean hasType(final String name) {
        return LIBRARY.containsKey(name);
    }

    /**
     * Whether the smaller language's version of that type has that member, which is what an editor asks before
     * it offers one: a list that offered what the compiler then refuses would be worse than no list.
     */
    public static boolean hasMember(final String type, final String member) {
        final Set<String> offered = LIBRARY.get(type);
        return offered != null && offered.contains(member);
    }

    /** Reports everything in {@code units} that {@code level} does not have. */
    public void check(final List<CompilationUnit> units, final LanguageLevel level) {
        if (level.full()) {
            return;
        }
        this.ownTypes.clear();
        for (final CompilationUnit unit : units) {
            unit.types().forEach(this::collectOwnTypes);
        }
        for (final CompilationUnit unit : units) {
            this.diagnostics.setFile(unit.file());
            for (final CompilationUnit.Using using : unit.usings()) {
                /*
                 * One namespace, and it is the only one. A program's own namespaces are its own business; what
                 * it may not do is reach into the full language's library, because the machines this language is
                 * for never had most of it.
                 */
                final String reached = using.name();
                if (reached.equals("System") || reached.startsWith("System.")) {
                    this.diagnostics.error(using.line(), using.column(), SigmaError.NOT_IN_THE_SUBSET,
                            LIBRARY_NAMED.with(reached), LIBRARY_INSTEAD.with(BuiltIns.SUBSET_LIBRARY));
                }
            }
            for (final IDecl.ITypeDecl type : unit.types()) {
                this.type(type);
            }
        }
    }

    private void collectOwnTypes(final IDecl.ITypeDecl declaration) {
        this.ownTypes.add(declaration.name());
        if (declaration instanceof IDecl.ClassDecl klass) {
            for (final IDecl.IMemberDecl member : klass.members()) {
                if (member instanceof IDecl.TypeMember nested) {
                    this.collectOwnTypes(nested.type());
                }
            }
        }
    }

    private void type(final IDecl.ITypeDecl declaration) {
        switch (declaration) {
            case IDecl.InterfaceDecl face -> this.refuse(face, INTERFACES.text(), INTERFACES_INSTEAD);
            // The new Σ has a kind of function only as C names one, with typedef, which is all its reader makes.
            case IDecl.DelegateDecl delegate -> {
                for (final IDecl.Parameter parameter : delegate.parameters()) {
                    this.typeRef(parameter.type());
                }
            }
            case IDecl.EnumDecl numbers -> {
                // An enum is a name for a number, which those machines had; what each number is written as is code.
                for (final IDecl.EnumConstant constant : numbers.constants()) {
                    this.expression(constant.value());
                }
            }
            case IDecl.ClassDecl klass -> this.classDecl(klass);
        }
    }

    private void classDecl(final IDecl.ClassDecl klass) {
        if (klass.flavour() == IDecl.ClassDecl.Flavour.RECORD) {
            this.refuse(klass, RECORDS.text(), RECORDS_INSTEAD);
            return;
        }
        if (klass.modifiers().contains(IDecl.Modifier.ABSTRACT)) {
            this.refuse(klass, ABSTRACT_CLASSES.text(), ABSTRACT_CLASSES_INSTEAD);
        }
        if (klass.modifiers().contains(IDecl.Modifier.STATIC)) {
            this.refuse(klass, STATIC_CLASSES.text(), STATIC_CLASSES_INSTEAD);
        }
        this.sealed(klass);
        for (final IDecl.IMemberDecl member : klass.members()) {
            this.member(member);
        }
    }

    private void sealed(final IDecl declaration) {
        if (declaration.modifiers().contains(IDecl.Modifier.SEALED)) {
            this.refuse(declaration, Text.literal(IDecl.Modifier.SEALED.text()), SEALED_INSTEAD);
        }
        if (declaration.modifiers().contains(IDecl.Modifier.UNSAFE)) {
            this.refuse(declaration, Text.literal(IDecl.Modifier.UNSAFE.text()), UNSAFE_INSTEAD);
        }
    }

    /* The types a parameter list writes, and a params among them. */
    private void parameters(final List<IDecl.Parameter> parameters) {
        for (final IDecl.Parameter parameter : parameters) {
            this.typeRef(parameter.type());
            if (parameter.many()) {
                this.refuse(parameter, Text.literal("params"), PARAMS_INSTEAD);
            }
            if (parameter.receiver()) {
                this.refuse(parameter, EXTENSION_METHODS.text(), EXTENSION_METHODS_INSTEAD);
            }
        }
    }

    private void member(final IDecl.IMemberDecl member) {
        if (!(member instanceof IDecl.TypeMember)) {
            this.sealed(member);
        }
        switch (member) {
            case IDecl.EventDecl event -> this.refuse(event, EVENTS.text(), EVENTS_INSTEAD);
            case IDecl.PropertyDecl property -> this.refuse(property, PROPERTIES.text(), PROPERTIES_INSTEAD);
            case IDecl.FieldDecl field -> {
                this.typeRef(field.type());
                this.expression(field.initializer());
            }
            case IDecl.MethodDecl method -> this.method(method);
            case IDecl.ConstructorDecl constructor -> {
                this.parameters(constructor.parameters());
                if (constructor.chained() != null) {
                    this.arguments(constructor.chained().arguments());
                }
                this.block(constructor.body());
            }
            case IDecl.TypeMember nested -> this.type(nested.type());
        }
    }

    private void method(final IDecl.MethodDecl method) {
        if (method.modifiers().contains(IDecl.Modifier.ABSTRACT)) {
            this.refuse(method, ABSTRACT_METHODS.text(), ABSTRACT_METHODS_INSTEAD);
        }
        if (method.modifiers().contains(IDecl.Modifier.OPERATOR)) {
            this.refuse(method, OPERATORS.text(), OPERATORS_INSTEAD);
        }
        if (method.modifiers().contains(IDecl.Modifier.INDEXER)) {
            this.refuse(method, INDEXERS.text(), INDEXERS_INSTEAD);
        }
        this.typeRef(method.returnType());
        this.parameters(method.parameters());
        this.block(method.body());
    }

    /** A type written anywhere: the absent ones, and any that was given arguments, since there are no generics. */
    private void typeRef(final TypeRef type) {
        if (type == null) {
            return;
        }
        if (type.isTuple()) {
            this.refuse(type, TUPLES.text(), TUPLES_INSTEAD);
            return;
        }
        // A pointer is C's, and what it points at is what is asked about.
        if (type.isPointer()) {
            this.typeRef(type.arguments().getFirst());
            return;
        }
        if (!type.arguments().isEmpty()) {
            this.refuse(type, TYPE_ARGUMENTS.text(), TYPE_ARGUMENTS_INSTEAD);
        } else if (ABSENT_TYPES.contains(type.name())) {
            this.refuse(type, Text.literal("'" + type.name() + "'"), switch (type.name()) {
                case "List" -> LIST_INSTEAD;
                case "Map" -> MAP_INSTEAD;
                default -> THREAD_INSTEAD;
            });
        } else if ("var".equals(type.name())) {
            this.refuse(type, Text.literal("var"), VAR_INSTEAD);
        }
        for (final TypeRef argument : type.arguments()) {
            this.typeRef(argument);
        }
    }

    private void block(final IStmt.Block block) {
        if (block != null) {
            for (final IStmt statement : block.statements()) {
                this.statement(statement);
            }
        }
    }

    private void statement(final IStmt statement) {
        switch (statement) {
            case IStmt.ForEach each -> {
                this.refuse(each, Text.literal("foreach"), FOREACH_INSTEAD);
                this.expression(each.source());
                this.statement(each.body());
            }
            case IStmt.Lock held -> {
                this.refuse(held, Text.literal("lock"), LOCK_INSTEAD);
                this.expression(held.target());
                this.statement(held.body());
            }
            case IStmt.Unsafe unsafe -> {
                this.refuse(unsafe, Text.literal(IDecl.Modifier.UNSAFE.text()), UNSAFE_INSTEAD);
                this.block(unsafe.body());
            }
            case IStmt.Block block -> this.block(block);
            case IStmt.If branch -> {
                this.expression(branch.condition());
                this.statement(branch.then());
                this.statement(branch.otherwise());
            }
            case IStmt.While loop -> {
                this.expression(loop.condition());
                this.statement(loop.body());
            }
            case IStmt.DoWhile loop -> {
                this.expression(loop.condition());
                this.statement(loop.body());
            }
            case IStmt.For loop -> {
                for (final IStmt first : loop.initializers()) {
                    this.statement(first);
                }
                this.expression(loop.condition());
                this.arguments(loop.updates());
                this.statement(loop.body());
            }
            case IStmt.Switch chosen -> {
                this.expression(chosen.value());
                for (final IStmt.SwitchSection section : chosen.sections()) {
                    for (final IExpr label : section.labels()) {
                        this.expression(label);
                    }
                    for (final IStmt inside : section.statements()) {
                        this.statement(inside);
                    }
                }
            }
            case IStmt.LocalDecl local -> {
                this.typeRef(local.type());
                this.expression(local.initializer());
            }
            case IStmt.ExprStmt expression -> this.expression(expression.expression());
            case IStmt.Return given -> this.expression(given.value());
            case IStmt.Dispose thrown -> this.expression(thrown.target());
            case IStmt.Labeled labeled -> this.statement(labeled.statement());
            // C's goto reaches a label, and only a label: a switch's cases are C#'s.
            case IStmt.Goto jump when jump.target() != IStmt.Goto.Target.LABEL -> this.refuse(jump,
                    Text.literal(jump.target() == IStmt.Goto.Target.CASE ? "goto case" : "goto default"),
                    GOTO_CASE_INSTEAD);
            case IStmt.Ignore place -> this.expression(place.place());
            case IStmt.Deconstruct taken -> {
                this.refuse(taken, TUPLES.text(), TUPLES_INSTEAD);
                this.expression(taken.value());
            }
            // Sigma never has exceptions, in any version: a call that can fail answers instead.
            case IStmt.Try guarded -> {
                this.refuse(guarded, EXCEPTIONS.text(), EXCEPTIONS_INSTEAD);
                this.block(guarded.body());
                for (final IStmt.Catch one : guarded.catches()) {
                    this.block(one.body());
                }
                this.block(guarded.cleanup());
            }
            case IStmt.Throw thrown -> {
                this.refuse(thrown, EXCEPTIONS.text(), EXCEPTIONS_INSTEAD);
                this.expression(thrown.value());
            }
            case IStmt.LocalFunction function -> {
                this.refuse(function, LOCAL_FUNCTIONS.text(), LOCAL_FUNCTIONS_INSTEAD);
                this.typeRef(function.returnType());
                this.parameters(function.body().parameters());
                this.expression(function.body().body());
                this.block(function.body().block());
            }
            case IStmt.Break ignored -> { }
            case IStmt.Continue ignored -> { }
            case IStmt.Empty ignored -> { }
            case null -> { }
            default -> { } // a switch's sections are walked by the switch itself, above
        }
    }

    private void expression(final IExpr expression) {
        switch (expression) {
            case IExpr.Lambda lambda -> {
                this.refuse(lambda, LAMBDAS.text(), LAMBDAS_INSTEAD);
                this.expression(lambda.body());
                this.block(lambda.block());
            }
            case IExpr.Unary unary -> this.expression(unary.operand());
            case IExpr.Binary binary -> {
                this.expression(binary.left());
                this.expression(binary.right());
            }
            case IExpr.Assign assign -> {
                this.expression(assign.target());
                this.expression(assign.value());
            }
            case IExpr.Conditional chosen -> {
                this.expression(chosen.condition());
                this.expression(chosen.whenTrue());
                this.expression(chosen.whenFalse());
            }
            case IExpr.Call call -> {
                this.expression(call.callee());
                this.arguments(call.arguments());
            }
            case IExpr.Member member -> {
                this.libraryMember(member, true);
                this.inChain(member.target());
            }
            case IExpr.Index index -> {
                this.expression(index.target());
                this.expression(index.index());
            }
            case IExpr.New made -> {
                this.typeRef(made.type());
                this.arguments(made.arguments());
            }
            case IExpr.NewArray made -> {
                this.typeRef(made.elementType());
                this.expression(made.length());
            }
            case IExpr.Cast cast -> {
                this.typeRef(cast.type());
                this.expression(cast.value());
            }
            case IExpr.TypeTest test -> {
                this.typeRef(test.type());
                this.expression(test.value());
            }
            case IExpr.OutArgument out -> this.typeRef(out.type());
            case IExpr.Interpolation written -> {
                this.refuse(written, INTERPOLATION.text(), INTERPOLATION_INSTEAD);
                for (final IExpr hole : Lowerer.holesOf(written)) {
                    this.expression(hole);
                }
            }
            case IExpr.Tuple tuple -> {
                this.refuse(tuple, TUPLES.text(), TUPLES_INSTEAD);
                this.arguments(tuple.elements());
            }
            // The new Σ's reader makes a local array's room this way; one written by hand it refuses itself.
            case IExpr.StackAlloc made -> {
                this.typeRef(made.elementType());
                this.expression(made.length());
            }
            case IExpr.SizeOf sized -> this.typeRef(sized.type());
            case IExpr.Literal ignored -> { }
            case IExpr.Name ignored -> { }
            case IExpr.This ignored -> { }
            case IExpr.Base ignored -> { }
            case null -> { }
        }
    }

    private void arguments(final List<IExpr> arguments) {
        if (arguments != null) {
            for (final IExpr argument : arguments) {
                this.expression(argument);
            }
        }
    }

    /**
     * A member of one of the library's types that the subset's smaller version of it does not have.
     *
     * <p>Read off the name as it was written, because these are all static and a program reaches them by writing
     * the type: {@code Console.ReadLong} and nothing else. That is also the limit of it, and it is the right
     * limit here, since the checker proper reports anything this misses as a member that is simply not there.
     */
    private void libraryMember(final IExpr.Member member, final boolean outermost) {
        /*
         * Written out in full, a name walks past the refused using: System.Utils.Random.Next() never asks for a
         * using at all. It is caught at the root of the chain, where the namespace is still a name of its own.
         */
        if (root(member) instanceof IExpr.Name first && "System".equals(first.identifier())) {
            // Once per chain: the inner links of the same chain share the root and would repeat the report.
            if (outermost) {
                this.refuse(first, LIBRARY_NAMED.with("System"), LIBRARY_INSTEAD.with(BuiltIns.SUBSET_LIBRARY));
            }
            return;
        }
        // A type the program declares is its own, even when it is called Time or Random.
        if (!(member.target() instanceof IExpr.Name owner) || this.ownTypes.contains(owner.identifier())) {
            return;
        }
        final Set<String> offered = LIBRARY.get(owner.identifier());
        if (offered != null && !offered.contains(member.name())) {
            this.refuse(member, Text.literal("'" + owner.identifier() + "." + member.name() + "'"),
                    LIBRARY_MEMBERS.with(owner.identifier(), String.join(", ", new TreeSet<>(offered))));
        }
    }

    /** Walks what a member access is reached through, checking each link of a written-out chain but its root once. */
    private void inChain(final IExpr target) {
        if (target instanceof IExpr.Member inner) {
            this.libraryMember(inner, false);
            this.inChain(inner.target());
        } else {
            this.expression(target);
        }
    }

    /** The leftmost thing of a chain of members, which for a written-out name is the namespace it starts with. */
    private static IExpr root(final IExpr expression) {
        IExpr at = expression;
        while (at instanceof IExpr.Member member) {
            at = member.target();
        }
        return at;
    }

    private void refuse(final INode where, final Text what, final TextKey instead) {
        this.refuse(where, what, instead.text());
    }

    /** Reports {@code what} as missing from the subset: a phrase to translate, or code marked as data. */
    private void refuse(final INode where, final Text what, final Text instead) {
        this.diagnostics.error(where.line(), where.column(), SigmaError.NOT_IN_THE_SUBSET, what, instead);
    }
}
