/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.edit;

import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaVersions;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.sigma.ast.CompilationUnit;
import dev.jstech.computers.sigma.ast.IDecl;
import dev.jstech.computers.sigma.sem.BareFunctions;
import dev.jstech.computers.sigma.sem.BuiltIns;
import dev.jstech.computers.sigma.sem.IBinding;
import dev.jstech.computers.sigma.sem.IMemberSymbol;
import dev.jstech.computers.sigma.sem.ITypeSymbol;
import dev.jstech.computers.sigma.sem.NamedType;
import dev.jstech.computers.sigma.sem.SemanticModel;
import dev.jstech.computers.sigma.sem.SubsetRules;
import dev.jstech.computers.vm.system.IMemberSpec;
import dev.jstech.computers.vm.system.PropertySpec;
import dev.jstech.computers.vm.system.SystemApi;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * What an editor may offer after a name and a dot, or for a name being typed on its own.
 *
 * <p>The answers come from the same model the checker built: the types the language brings, the types
 * the program declares, the members of each, and the variables the checker met on its way through the
 * bodies. What is being reached into is worked out from where the caret is: a local or a parameter
 * declared above it in the same method, a field of the type around it, {@code this}, {@code base}, a
 * type named for its static side, or a chain of those read one member at a time.
 */
@TextHolder
public final class SigmaCompletions {

    /** What a candidate is, which is what an editor draws its little mark from. */
    public enum Sort { METHOD, PROPERTY, FIELD, EVENT, TYPE, VARIABLE }

    /**
     * One candidate.
     *
     * @param label     what to insert, and what to list it under
     * @param signature the whole shape, with what it takes and what it gives back, in English for the one line
     *                  that is words rather than code
     * @param sort      what kind of member it is
     * @param owner     the type that declares it, for the line under the list
     */
    public record Item(String label, String signature, Sort sort, String owner) {

        /**
         * What the list shows for it, in the reader's words. A signature is code and reads the same in every
         * language; the star that opens a whole namespace is the one line that says something in words.
         */
        public Text shown() {
            return ALL.equals(this.label) ? EVERYTHING_IN.with(this.owner) : Text.literal(this.signature);
        }
    }

    /**
     * Where the caret is, as the answers need it: the type around it and the variables in reach.
     *
     * @param enclosing the type the caret is inside, or null when it is outside every type
     * @param variables the parameters and locals declared above the caret in the method around it
     */
    public record Scope(NamedType enclosing, List<IBinding.Variable> variables) {

        public Scope {
            variables = List.copyOf(variables);
        }

        /** Nowhere in particular: no type around, nothing in reach. */
        public static final Scope NONE = new Scope(null, List.of());

        /** The variable called {@code name} in reach, the one declared last when there are two, or null. */
        public IBinding.Variable variable(final String name) {
            for (int i = this.variables.size() - 1; i >= 0; i--) {
                if (this.variables.get(i).name().equals(name)) {
                    return this.variables.get(i);
                }
            }
            return null;
        }
    }

    /**
     * What a receiver turned out to be.
     *
     * @param type       the type reached
     * @param staticSide whether it was reached as a type, so only what belongs to the type is offered
     */
    public record Target(ITypeSymbol type, boolean staticSide) {
    }

    /** What a candidate's owner reads as when it is one of the program's own types. */
    private static final String OWN = "this program";

    /** What the line under a namespace says it is. */
    private static final String NAMESPACE = "namespace";

    /** What the calls written with no type in front of them are listed under, which is the language itself. */
    private static final String LANGUAGE = "the language";
    /** What the new Σ's own calls written with no type in front of them are listed under. */
    private static final String C_LANGUAGE = "the language, as C";

    /** What a using writes to bring in everything a namespace holds. */
    private static final String ALL = "*";

    /** The one value an array has of its own. */
    private static final String ARRAY_LENGTH = "Length";

    /** The line the star is listed with, naming the namespace it opens. */
    private static final TextKey EVERYTHING_IN = TextKey.of("jsc.sigma.completions.everything_in",
            "* : everything in %s");

    /* What a call costs a program, as the strip under the list says it. */
    private static final TextKey COSTS = TextKey.of("jsc.sigma.completions.costs", "costs %s");
    private static final TextKey COSTS_READ_WRITE = TextKey.of("jsc.sigma.completions.costs_read_write",
            "costs %s to read and %s to write");

    private SigmaCompletions() {
    }

    /**
     * Those candidates as the language a file is written in has them.
     *
     * <p>The full language has all of them. The smaller one reaches a single namespace holding a handful of
     * types with a handful of members each, so everything else goes: a list that offered what the compiler then
     * refuses would teach a player to distrust it. What the program itself declares always stays, and a type
     * of the library is listed under the one namespace this language knows it by.
     */
    public static List<Item> within(final LanguageLevel level, final List<Item> candidates) {
        return within(level, SigmaVersions.NEWEST, candidates);
    }

    /**
     * The same, held to {@code version} of the language as well: a type of the library that came in a later version
     * is not offered, nor what it has, nor a call written with no type in front of it that came later, since the
     * compiler would refuse all of them. What the program declares stays.
     */
    public static List<Item> within(final LanguageLevel level, final int version, final List<Item> candidates) {
        final List<Item> held = new ArrayList<>(candidates.size());
        for (final Item item : candidates) {
            final boolean ownOrVariable = item.sort() == Sort.VARIABLE || OWN.equals(item.owner());
            if (ownOrVariable || since(level, item) <= version) {
                held.add(item);
            }
        }
        return atLevel(level, held);
    }

    /** The version of {@code level} a candidate of the language came in, or never when that language lacks it. */
    private static int since(final LanguageLevel level, final Item item) {
        final BareFunctions.Function bare = bareFunction(item);
        if (bare != null) {
            // A shared one the new Σ has its own of is never offered there; its own is.
            final boolean replaced = LANGUAGE.equals(item.owner()) && level == LanguageLevel.SIGMA
                    && BareFunctions.ownOf(item.label()) != null;
            return bare.in(level) && !replaced ? bare.since() : Integer.MAX_VALUE;
        }
        if (item.sort() == Sort.TYPE) {
            return SigmaVersions.sinceType(level, item.label());
        }
        return SigmaVersions.sinceMember(level, item.owner(), item.label(), takenBy(item.signature()));
    }

    /**
     * The call written with no type in front of it that a candidate is, or null when it is not one: the new Σ's own
     * for a candidate listed as Σ's, and the one the languages share otherwise.
     */
    private static BareFunctions.Function bareFunction(final Item item) {
        if (C_LANGUAGE.equals(item.owner())) {
            return BareFunctions.ownOf(item.label());
        }
        return LANGUAGE.equals(item.owner()) ? BareFunctions.named(item.label()) : null;
    }

    private static List<Item> atLevel(final LanguageLevel level, final List<Item> candidates) {
        if (level.full()) {
            return candidates;
        }
        final List<Item> out = new ArrayList<>(candidates.size());
        for (final Item item : candidates) {
            if (item.sort() == Sort.VARIABLE || OWN.equals(item.owner()) || ALL.equals(item.label())) {
                out.add(item);
            } else if (item.sort() == Sort.TYPE && item.signature().endsWith(" : " + NAMESPACE)) {
                if (BuiltIns.SUBSET_LIBRARY.equals(item.label())) {
                    out.add(item);
                }
            } else if (item.sort() == Sort.TYPE) {
                if (SubsetRules.hasType(item.label())) {
                    out.add(new Item(item.label(), item.signature(), item.sort(), BuiltIns.SUBSET_LIBRARY));
                }
            } else if (!SubsetRules.hasType(item.owner()) || SubsetRules.hasMember(item.owner(), item.label())) {
                // A member of the program's own types, or one of the library's that this language kept.
                out.add(item);
            }
        }
        return out;
    }

    /**
     * Where the caret is in {@code file}, as {@link #scopeAt(SemanticModel, CompilationUnit, String, int)} says, with
     * the variables held to the blocks they were declared in: one whose block closed above the caret is out of reach,
     * and its name is whatever else the program calls so.
     */
    public static Scope scopeAt(final SemanticModel model, final CompilationUnit unit, final SourceFile file,
                                final int line) {
        final Scope found = scopeAt(model, unit, file.name(), line);
        if (found.variables().isEmpty()) {
            return found;
        }
        final VariableReach reach = new VariableReach(file);
        final Set<IBinding.Variable> gone = Collections.newSetFromMap(new IdentityHashMap<>());
        for (final SemanticModel.DeclaredVariable declared : model.variables()) {
            if (declared.file().equals(file.name()) && declared.line() <= line
                    && reach.lastLine(declared.site()) < line) {
                gone.add(declared.variable());
            }
        }
        return new Scope(found.enclosing(), found.variables().stream().filter(v -> !gone.contains(v)).toList());
    }

    /**
     * Where the caret is in {@code file}: the type whose declaration spans line {@code line}, the
     * innermost when one is nested in another, and the variables the checker declared in the member
     * around that line, above it.
     *
     * <p>A declaration knows only where it starts, so a type or a member runs until the next one starts,
     * which is where the closing brace has to be anyway.
     */
    public static Scope scopeAt(final SemanticModel model, final CompilationUnit unit, final String file,
                                final int line) {
        if (model == null || unit == null) {
            return Scope.NONE;
        }
        CompilationUnit.Declared top = null;
        for (final CompilationUnit.Declared declared : unit.declared()) {
            if (declared.type().line() <= line) {
                top = declared;
            }
        }
        if (top == null) {
            return Scope.NONE;
        }
        IDecl.ITypeDecl around = top.type();
        /*
         * The type is found by its whole name, as it was declared under, so a nested Tree.Node is never taken for a
         * Node declared beside Tree, nor for another type's nested Node.
         */
        String qualified = top.namespace().isEmpty() ? around.name() : top.namespace() + "." + around.name();
        int memberStart = around.line();
        while (true) {
            final IDecl.IMemberDecl member = around instanceof IDecl.ClassDecl made
                    ? spanning(made.members(), line) : null;
            if (member == null) {
                break;
            }
            memberStart = member.line();
            if (!(member instanceof IDecl.TypeMember nested)) {
                break;
            }
            around = nested.type();
            qualified = qualified + "." + around.name();
        }
        final NamedType exact = model.declaredType(qualified);
        final NamedType enclosing = exact != null ? exact : model.declaredType(around.name());
        final List<IBinding.Variable> variables = new ArrayList<>();
        for (final SemanticModel.DeclaredVariable declared : model.variables()) {
            if (declared.file().equals(file) && declared.line() >= memberStart && declared.line() <= line) {
                variables.add(declared.variable());
            }
        }
        return new Scope(enclosing, variables);
    }

    /** The last declaration that starts on or before {@code line}, or null when none has yet. */
    private static <T extends IDecl> T spanning(final List<T> declarations, final int line) {
        T found = null;
        for (final T declaration : declarations) {
            if (declaration.line() <= line) {
                found = declaration;
            }
        }
        return found;
    }

    /**
     * What {@code chain} reaches, read from {@code scope}: the first name is a variable in reach, a
     * member of the type around the caret, {@code this}, {@code base} or a type; every name after it
     * is a member of what came before. Null when a link means nothing.
     */
    public static Target resolve(final BuiltIns builtIns, final SemanticModel model, final Scope scope,
                                 final List<String> chain) {
        if (chain.isEmpty()) {
            return null;
        }
        Target at = first(builtIns, model, scope, chain.getFirst());
        for (int i = 1; at != null && i < chain.size(); i++) {
            at = through(builtIns, model, at, chain.get(i));
        }
        return at;
    }

    private static Target first(final BuiltIns builtIns, final SemanticModel model, final Scope scope,
                                final String name) {
        final IBinding.Variable variable = scope.variable(name);
        if (variable != null) {
            return new Target(variable.type(), false);
        }
        if (scope.enclosing() != null) {
            if (name.equals("this")) {
                return new Target(scope.enclosing(), false);
            }
            if (name.equals("base")) {
                return scope.enclosing().base() == null ? null : new Target(scope.enclosing().base(), false);
            }
            final Target member = memberOf(scope.enclosing(), name);
            if (member != null) {
                return member;
            }
        }
        final NamedType type = type(builtIns, model, name);
        return type == null ? null : new Target(type, true);
    }

    /** What {@code name} is on {@code from}: a member's type, or a type nested inside it. */
    private static Target through(final BuiltIns builtIns, final SemanticModel model, final Target from,
                                  final String name) {
        final NamedType named = named(from.type());
        if (named == null) {
            return null;
        }
        final Target member = memberOf(named, name);
        if (member != null) {
            return member;
        }
        final NamedType nested = model == null ? null : model.declaredType(named.qualifiedName() + "." + name);
        return nested != null ? new Target(nested, true) : null;
    }

    /** The type of the field, property or event called {@code name} on {@code type}, or null. */
    private static Target memberOf(final NamedType type, final String name) {
        for (final IMemberSymbol member : type.allMembers()) {
            if (!member.name().equals(name)) {
                continue;
            }
            final ITypeSymbol held = switch (member) {
                case IMemberSymbol.FieldSymbol field -> field.type();
                case IMemberSymbol.PropertySymbol property -> property.type();
                case IMemberSymbol.EventSymbol event -> event.delegateType();
                default -> null;
            };
            if (held != null) {
                return new Target(held, false);
            }
        }
        return null;
    }

    /** The members of {@code target} whose names begin with {@code prefix}. */
    public static List<Item> members(final Target target, final String prefix) {
        if (target.type() instanceof ITypeSymbol.ArrayType array && !target.staticSide()) {
            // An array answers to how many places it has and to nothing else.
            final boolean wanted = ARRAY_LENGTH.toLowerCase(Locale.ROOT)
                    .startsWith(prefix == null ? "" : prefix.toLowerCase(Locale.ROOT));
            return wanted ? List.of(new Item(ARRAY_LENGTH, ARRAY_LENGTH + " : int", Sort.PROPERTY, array.describe()))
                    : List.of();
        }
        final NamedType type = named(target.type());
        return type == null ? List.of() : membersOf(type, prefix, target.staticSide());
    }

    /**
     * The members of the type called {@code receiver} whose names begin with {@code prefix}.
     *
     * <p>{@code staticSide} tells the two halves of a type apart: a name written straight into the
     * source, as in {@code Network.}, can only reach what belongs to the type, while a variable of that
     * type reaches the rest. Matching ignores case, because a player who typed {@code net} is looking
     * for {@code Network} and telling them otherwise helps nobody.
     */
    public static List<Item> members(final BuiltIns builtIns, final SemanticModel model,
                                     final String receiver, final String prefix, final boolean staticSide) {
        final NamedType type = type(builtIns, model, receiver);
        return type == null ? List.of() : membersOf(type, prefix, staticSide);
    }

    private static List<Item> membersOf(final NamedType type, final String prefix, final boolean staticSide) {
        final String wanted = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        return memberItems(type, wanted, new LinkedHashSet<>(), staticSide);
    }

    /**
     * The members of {@code type} that start with {@code wanted} (already lower case), sorted by name and
     * then signature. A null {@code staticSide} keeps both halves; {@code seen} carries the name and
     * signature pairs already offered, so a member reached twice is listed once.
     */
    private static List<Item> memberItems(final NamedType type, final String wanted, final Set<String> seen,
                                          final Boolean staticSide) {
        final List<Item> items = new ArrayList<>();
        for (final IMemberSymbol member : type.allMembers()) {
            if (member instanceof IMemberSymbol.ConstructorSymbol
                    || staticSide != null && member.isStatic() != staticSide) {
                continue;
            }
            final String name = member.name();
            if (!name.toLowerCase(Locale.ROOT).startsWith(wanted) || !seen.add(name + signatureOf(member))) {
                continue;
            }
            items.add(new Item(name, signatureOf(member), sortOf(member), member.owner().name()));
        }
        items.sort(Comparator.comparing(Item::label).thenComparing(Item::signature));
        return items;
    }

    /**
     * What a name standing on its own could be: the variables in reach, the members of the type around
     * the caret, and the types the program and the language have, in that order, each sorted by name.
     */
    public static List<Item> names(final BuiltIns builtIns, final SemanticModel model, final Scope scope,
                                   final String prefix) {
        final String wanted = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        final Set<String> seen = new LinkedHashSet<>();
        final List<Item> items = new ArrayList<>();
        final List<Item> variables = new ArrayList<>();
        for (int i = scope.variables().size() - 1; i >= 0; i--) {
            final IBinding.Variable variable = scope.variables().get(i);
            if (variable.name().toLowerCase(Locale.ROOT).startsWith(wanted) && seen.add(variable.name())) {
                variables.add(new Item(variable.name(), variable.name() + " : " + variable.type().describe(),
                        Sort.VARIABLE, variable.parameter() ? "parameter" : "local"));
            }
        }
        variables.sort(Comparator.comparing(Item::label));
        items.addAll(variables);
        if (scope.enclosing() != null) {
            items.addAll(memberItems(scope.enclosing(), wanted, seen, null));
        }
        // The calls written with no type in front of them, each unless the program has its own by that name above.
        if (!wanted.isEmpty()) {
            for (final BareFunctions.Function function : BareFunctions.startingWith(wanted)) {
                if (items.stream().anyMatch(item -> item.label().equals(function.name()))) {
                    continue;
                }
                for (final BareFunctions.Form form : function.forms()) {
                    items.add(new Item(function.name(), form.written(function.name()), Sort.METHOD, LANGUAGE));
                }
            }
            for (final BareFunctions.Function function : BareFunctions.ownStartingWith(wanted)) {
                for (final BareFunctions.Form form : function.forms()) {
                    items.add(new Item(function.name(), form.written(function.name()), Sort.METHOD, C_LANGUAGE));
                }
            }
        }
        items.addAll(types(builtIns, model, prefix));
        return items;
    }

    /**
     * What belongs on a {@code using} line: the namespaces, and the types inside the one being reached
     * into, since a using may name either.
     *
     * <p>{@code using } offers the roots, {@code using System.} what is under System and the types it
     * holds, and a star is offered beside them because opening a whole namespace is what most usings
     * are for.
     *
     * @param under what has been written before the name, namespaces joined with dots, or empty
     */
    public static List<Item> namespaces(final BuiltIns builtIns, final SemanticModel model,
                                        final String under, final String prefix) {
        final String wanted = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        final String inside = under == null ? "" : under;
        final Set<String> seen = new LinkedHashSet<>();
        final List<Item> items = new ArrayList<>();
        if (!inside.isEmpty() && ALL.startsWith(wanted)) {
            items.add(new Item(ALL, EVERYTHING_IN.with(inside).english(), Sort.TYPE, inside));
        }
        for (final String namespace : builtIns.namespaces()) {
            final String rest = inside.isEmpty() ? namespace
                    : namespace.startsWith(inside + ".") ? namespace.substring(inside.length() + 1) : "";
            final int dot = rest.indexOf('.');
            final String head = dot < 0 ? rest : rest.substring(0, dot);
            if (!head.isEmpty() && head.toLowerCase(Locale.ROOT).startsWith(wanted) && seen.add(head)) {
                items.add(new Item(head, head + " : " + NAMESPACE, Sort.TYPE,
                        inside.isEmpty() ? NAMESPACE : inside));
            }
        }
        items.sort(Comparator.comparing(Item::label));
        if (!inside.isEmpty()) {
            for (final Item type : typesIn(builtIns, model, inside, wanted)) {
                if (seen.add(type.label())) {
                    items.add(type);
                }
            }
        }
        return items;
    }

    /**
     * The types declared directly in {@code namespace}, which is all a using can name there: a using
     * resolves a type by its full name, so one from another namespace would be accepted by the list and
     * then rejected by the compiler.
     */
    private static List<Item> typesIn(final BuiltIns builtIns, final SemanticModel model, final String namespace,
                                      final String wanted) {
        final Set<String> seen = new LinkedHashSet<>();
        final List<Item> items = new ArrayList<>();
        for (final NamedType type : declared(model)) {
            if (type.namespace().equals(namespace)) {
                offer(items, seen, type, wanted, OWN);
            }
        }
        if (builtIns != null) {
            for (final NamedType type : builtIns.all()) {
                // The subset's library holds types that the full language keeps under other namespaces.
                if (type.namespace().equals(namespace)
                        || BuiltIns.SUBSET_LIBRARY.equals(namespace)
                        && builtIns.qualified(BuiltIns.SUBSET_LIBRARY + "." + type.name(), -1) == type) {
                    offer(items, seen, type, wanted, namespace);
                }
            }
        }
        items.sort(Comparator.comparing(Item::label));
        return items;
    }

    /**
     * The types whose names begin with {@code prefix}: the language's, and the ones the program
     * declares, with the program's own first when a name is in both.
     */
    public static List<Item> types(final BuiltIns builtIns, final SemanticModel model, final String prefix) {
        final String wanted = prefix == null ? "" : prefix.toLowerCase(Locale.ROOT);
        final Set<String> seen = new LinkedHashSet<>();
        final List<Item> items = new ArrayList<>();
        for (final NamedType type : declared(model)) {
            offer(items, seen, type, wanted, OWN);
        }
        if (builtIns != null) {
            for (final NamedType type : builtIns.all()) {
                offer(items, seen, type, wanted, type.namespace().isEmpty() ? "Σ#" : type.namespace());
            }
        }
        items.sort(Comparator.comparing(Item::label));
        return items;
    }

    /** The type of that name: the program's own before the language's, since a program may shadow one. */
    private static NamedType type(final BuiltIns builtIns, final SemanticModel model, final String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        final NamedType own = model == null ? null : model.declaredType(name);
        if (own != null) {
            return own;
        }
        return builtIns == null ? null : builtIns.type(name, 0);
    }

    /** The named type behind a type as the checker knows it: a collection's own, an array's none. */
    private static NamedType named(final ITypeSymbol type) {
        return switch (type) {
            case NamedType named -> named;
            case ITypeSymbol.GenericType generic -> generic.definition();
            case null, default -> null;
        };
    }

    private static List<NamedType> declared(final SemanticModel model) {
        return model == null ? List.of() : model.declaredTypes();
    }

    private static void offer(final List<Item> items, final Set<String> seen, final NamedType type,
                              final String wanted, final String owner) {
        if (type == null || !type.name().toLowerCase(Locale.ROOT).startsWith(wanted) || !seen.add(type.name())) {
            return;
        }
        items.add(new Item(type.name(), type.describe(), Sort.TYPE, owner));
    }

    private static Sort sortOf(final IMemberSymbol member) {
        return switch (member) {
            case IMemberSymbol.MethodSymbol ignored -> Sort.METHOD;
            case IMemberSymbol.PropertySymbol ignored -> Sort.PROPERTY;
            case IMemberSymbol.FieldSymbol ignored -> Sort.FIELD;
            case IMemberSymbol.EventSymbol ignored -> Sort.EVENT;
            case IMemberSymbol.ConstructorSymbol ignored -> Sort.METHOD;
        };
    }

    /** The member written the way the popup shows it, with what it takes and what it gives back. */
    private static String signatureOf(final IMemberSymbol member) {
        return switch (member) {
            case IMemberSymbol.MethodSymbol method -> {
                final StringBuilder text = new StringBuilder(method.name()).append('(');
                for (int i = 0; i < method.parameters().size(); i++) {
                    final IMemberSymbol.ParameterSymbol parameter = method.parameters().get(i);
                    text.append(i > 0 ? ", " : "")
                            .append(parameter.outward() ? "out " : "")
                            .append(parameter.type().describe());
                }
                yield text.append(')').append(" : ").append(method.returnType().describe()).toString();
            }
            case IMemberSymbol.PropertySymbol property ->
                    property.name() + " : " + property.type().describe();
            case IMemberSymbol.FieldSymbol field ->
                    field.name() + " : " + field.type().describe();
            case IMemberSymbol.EventSymbol event ->
                    event.name() + " : " + event.delegateType().describe();
            case IMemberSymbol.ConstructorSymbol constructor -> constructor.name() + "()";
        };
    }

    /**
     * What the call an item names costs a program, the way the strip under the list says it, or null when the
     * item is not a call of the library or the machine.
     *
     * <p>A call written several ways may cost something different each way, as a call across a Gateway does for
     * every thing it hands over, so the price is the one for the way this item writes it. A call written with no
     * type in front of it costs what the library's call it stands for costs.
     */
    public static Text costOf(final Item item) {
        final BareFunctions.Function bare = bareFunction(item);
        final List<IMemberSpec> ways = bare == null ? SystemApi.members(item.owner(), item.label())
                : SystemApi.members(bare.owner(), bare.member());
        IMemberSpec chosen = ways.size() == 1 ? ways.getFirst() : null;
        final String taken = bare == null ? takenBy(item.signature()) : typesOnly(takenBy(item.signature()));
        for (int i = 0; chosen == null && i < ways.size(); i++) {
            if (String.join(", ", ways.get(i).id().parameters()).equals(taken)) {
                chosen = ways.get(i);
            }
        }
        if (chosen == null) {
            return null;
        }
        return chosen instanceof PropertySpec value && value.writable()
                ? COSTS_READ_WRITE.with(value.cost().text(), value.writeCost().text())
                : COSTS.with(chosen.cost().text());
    }

    /** What a signature says its member takes: the text between its brackets, or nothing for a value. */
    private static String takenBy(final String signature) {
        final int open = signature.indexOf('(');
        final int close = signature.lastIndexOf(')');
        return open < 0 || close < open ? "" : signature.substring(open + 1, close);
    }

    /**
     * What a call written with no type in front of it takes, with the names of the values left out, since it names
     * them the way the manuals of its day did: {@code int a, int b} is {@code int, int}.
     */
    private static String typesOnly(final String taken) {
        if (taken.isEmpty()) {
            return taken;
        }
        final List<String> types = new ArrayList<>();
        for (final String value : taken.split(", ")) {
            final int space = value.indexOf(' ');
            types.add(space < 0 ? value : value.substring(0, space));
        }
        return String.join(", ", types);
    }
}
