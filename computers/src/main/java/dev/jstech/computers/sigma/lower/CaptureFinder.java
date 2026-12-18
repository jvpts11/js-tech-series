/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.lower;

import dev.jstech.computers.sigma.DiagnosticBag;
import dev.jstech.computers.sigma.SigmaError;
import dev.jstech.computers.sigma.ast.IDecl;
import dev.jstech.computers.sigma.ast.IExpr;
import dev.jstech.computers.sigma.ast.INode;
import dev.jstech.computers.sigma.ast.IStmt;
import dev.jstech.computers.sigma.sem.IBinding;
import dev.jstech.computers.sigma.sem.SemanticModel;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Works out what a method's lambdas keep hold of.
 *
 * <p>A lambda outlives the call it was written in, so a variable it uses cannot stay in that call's slot. The
 * variables any lambda of a method reaches for have to live somewhere of their own, shared by the method and
 * all of its lambdas, because two lambdas of the same method that use the same variable must see each other's
 * writes.
 *
 * <p>This is a question about the tree, which is why it is answered here rather than while anything is being
 * written down. The walk also records how deep inside loops each variable was declared, because that is what
 * says whether a variable outlives the lambda that keeps it: one declared inside a loop is a different
 * variable on every turn, and a single shared place could not be all of them.
 */
@TextHolder
final class CaptureFinder {

    private final SemanticModel model;
    private final DiagnosticBag diagnostics;

    /* The two ways of keeping a variable that are not built yet, as the message names them. */
    private static final TextKey NESTED_LAMBDA = TextKey.of("jsc.sigma.capture_finder.nested_lambda",
            "a lambda inside another one that keeps its variable");
    private static final TextKey LOOP_VARIABLE = TextKey.of("jsc.sigma.capture_finder.loop_variable",
            "a lambda that keeps a variable a loop declares");

    CaptureFinder(final SemanticModel model, final DiagnosticBag diagnostics) {
        this.model = model;
        this.diagnostics = diagnostics;
    }

    /** What a method's lambdas keep, or nothing when it has no lambda that keeps anything. */
    Captures forMethod(final List<IDecl.Parameter> parameters, final IStmt.Block body, final INode at) {
        final Found method = new Found();
        for (final IDecl.Parameter parameter : parameters) {
            keep(method.declared, this.model.declaredAt(parameter), 0);
        }
        this.walk(body, 0, method);
        if (method.lambdas.isEmpty()) {
            return null;
        }
        final Map<IBinding.Variable, String> fields = new LinkedHashMap<>();
        boolean holdsThis = false;
        /*
         * What each lambda declares itself: its parameters and its locals. A variable declared inside a lambda is a
         * new one on every call of it, as one a loop declares is on every turn, so a lambda inside it that keeps it
         * could not share a single place of the method's.
         */
        final List<Found> insides = new ArrayList<>();
        final Set<IBinding.Variable> ofLambdas = Collections.newSetFromMap(new IdentityHashMap<>());
        for (final IExpr.Lambda lambda : method.lambdas) {
            final Found inside = this.inside(lambda);
            insides.add(inside);
            ofLambdas.addAll(inside.declared.keySet());
        }
        for (final Found inside : insides) {
            holdsThis = holdsThis || inside.thisToo;
            for (final IBinding.Variable variable : inside.used) {
                final Integer depth = method.declared.get(variable);
                if (depth == null || ofLambdas.contains(variable)) {
                    this.cannotYet(at, NESTED_LAMBDA);
                    return null;
                }
                if (depth > 0) {
                    this.cannotYet(at, LOOP_VARIABLE);
                    return null;
                }
                // One whose address was taken lives in the call's raw memory, which the lambda would outlive.
                if (this.model.isInMemory(variable)) {
                    this.diagnostics.error(at.line(), at.column(), SigmaError.ADDRESS_KEPT, variable.name());
                    return null;
                }
                if (!fields.containsKey(variable)) {
                    fields.put(variable, fieldName(fields, variable.name()));
                }
            }
        }
        if (fields.isEmpty()) {
            return null;
        }
        return new Captures(fields, holdsThis);
    }

    /**
     * Refuses, as not built yet, a lambda in a field's starting value that keeps a variable of a lambda around it. A
     * starting value is in no method, so no closure would hold that variable, and the inner lambda would read a slot
     * of its own nothing was ever put in.
     */
    void checkInitializer(final IExpr initializer, final INode at) {
        if (initializer == null) {
            return;
        }
        final Found start = new Found();
        this.walk(initializer, 0, start);
        for (final IExpr.Lambda lambda : start.lambdas) {
            if (!this.inside(lambda).used.isEmpty()) {
                this.cannotYet(at, NESTED_LAMBDA);
                return;
            }
        }
    }

    /*
     * The field a captured variable is kept in: its own name, or, when another captured local of the method has it,
     * as two in sibling blocks may, its name after a number, which no name in a source can start with.
     */
    private static String fieldName(final Map<IBinding.Variable, String> fields, final String name) {
        String field = name;
        for (int n = 2; fields.containsValue(field); n++) {
            field = n + name;
        }
        return field;
    }

    private static void keep(final Map<IBinding.Variable, Integer> into, final IBinding.Variable variable,
                             final int depth) {
        if (variable != null) {
            into.putIfAbsent(variable, depth);
        }
    }

    private void cannotYet(final INode at, final TextKey what) {
        this.diagnostics.error(at.line(), at.column(), SigmaError.NOT_YET_BUILT, what);
    }

    /** What a lambda uses from outside itself, and whether it reaches the object it was written in. */
    private Found inside(final IExpr.Lambda lambda) {
        final Found found = new Found();
        for (final IDecl.Parameter parameter : lambda.parameters()) {
            keep(found.declared, this.model.declaredAt(parameter), 0);
        }
        this.walk(lambda.block(), 0, found);
        this.walk(lambda.body(), 0, found);
        found.used.removeAll(found.declared.keySet());
        return found;
    }

    /*
     * One walk serves both questions: how deep inside loops each variable was declared, and what each
     * lambda reaches for. The depth is what says whether a variable outlives the lambda that keeps it.
     */
    private void walk(final IStmt statement, final int depth, final Found found) {
        switch (statement) {
            case null -> { }
            case IStmt.Block block -> block.statements().forEach(inner -> this.walk(inner, depth, found));
            case IStmt.LocalDecl local -> {
                keep(found.declared, this.model.declaredAt(local), depth);
                this.walk(local.initializer(), depth, found);
            }
            case IStmt.ExprStmt expression -> this.walk(expression.expression(), depth, found);
            case IStmt.If branch -> {
                this.walk(branch.condition(), depth, found);
                this.walk(branch.then(), depth, found);
                this.walk(branch.otherwise(), depth, found);
            }
            case IStmt.While loop -> {
                this.walk(loop.condition(), depth, found);
                this.walk(loop.body(), depth + 1, found);
            }
            case IStmt.DoWhile loop -> {
                this.walk(loop.body(), depth + 1, found);
                this.walk(loop.condition(), depth, found);
            }
            case IStmt.For loop -> {
                loop.initializers().forEach(inner -> this.walk(inner, depth + 1, found));
                this.walk(loop.condition(), depth + 1, found);
                loop.updates().forEach(update -> this.walk(update, depth + 1, found));
                this.walk(loop.body(), depth + 1, found);
            }
            case IStmt.ForEach loop -> {
                keep(found.declared, this.model.declaredAt(loop), depth + 1);
                this.walk(loop.source(), depth, found);
                this.walk(loop.body(), depth + 1, found);
            }
            case IStmt.Switch choice -> {
                this.walk(choice.value(), depth, found);
                for (final IStmt.SwitchSection section : choice.sections()) {
                    section.labels().forEach(label -> this.walk(label, depth, found));
                    section.statements().forEach(inner -> this.walk(inner, depth, found));
                }
            }
            case IStmt.Return give -> this.walk(give.value(), depth, found);
            case IStmt.Dispose dispose -> this.walk(dispose.target(), depth, found);
            // A lock's body runs once each time it is entered, as a block does; it is no loop.
            case IStmt.Lock lock -> {
                this.walk(lock.target(), depth, found);
                this.walk(lock.body(), depth, found);
            }
            case IStmt.Unsafe unsafe -> this.walk(unsafe.body(), depth, found);
            case IStmt.Labeled labeled -> this.walk(labeled.statement(), depth, found);
            case IStmt.Goto jump -> this.walk(jump.caseValue(), depth, found);
            case IStmt.Ignore place -> this.walk(place.place(), depth, found);
            // A local function is a variable holding its lambda, which keeps what it reads as any lambda does.
            case IStmt.LocalFunction function -> {
                keep(found.declared, this.model.declaredAt(function), depth);
                this.walk(function.body(), depth, found);
            }
            case IStmt.Deconstruct taken -> {
                taken.names().forEach(name -> keep(found.declared, this.model.declaredAt(name), depth));
                this.walk(taken.value(), depth, found);
            }
            case IStmt.Try guarded -> {
                this.walk(guarded.body(), depth, found);
                for (final IStmt.Catch one : guarded.catches()) {
                    keep(found.declared, this.model.declaredAt(one), depth);
                    this.walk(one.body(), depth, found);
                }
                this.walk(guarded.cleanup(), depth, found);
            }
            case IStmt.Throw thrown -> this.walk(thrown.value(), depth, found);
            default -> { }
        }
    }

    private void walk(final IExpr expression, final int depth, final Found found) {
        switch (expression) {
            case null -> { }
            // A const read is written as its value, so there is nothing of the variable for a lambda to take along.
            case IExpr.Name name when this.model.loweredOf(name) != null -> { }
            case IExpr.Name name -> {
                final IBinding binding = this.model.bindingOf(name);
                if (binding instanceof IBinding.Variable variable) {
                    found.used.add(variable);
                } else if (binding instanceof IBinding.Member member && !member.member().isStatic()) {
                    found.thisToo = true;
                }
            }
            case IExpr.This ignored -> found.thisToo = true;
            case IExpr.Base ignored -> found.thisToo = true;
            case IExpr.OutArgument outward -> {
                if (outward.type() != null) {
                    keep(found.declared, this.model.declaredAt(outward), depth);
                }
                if (this.model.bindingOf(outward) instanceof IBinding.Variable variable) {
                    found.used.add(variable);
                }
            }
            case IExpr.Binary binary -> {
                this.walk(binary.left(), depth, found);
                this.walk(binary.right(), depth, found);
            }
            case IExpr.Unary unary -> this.walk(unary.operand(), depth, found);
            case IExpr.Assign assign -> {
                this.walk(assign.target(), depth, found);
                this.walk(assign.value(), depth, found);
            }
            case IExpr.Conditional conditional -> {
                this.walk(conditional.condition(), depth, found);
                this.walk(conditional.whenTrue(), depth, found);
                this.walk(conditional.whenFalse(), depth, found);
            }
            // A nameof is the text of a name, which reads nothing of what it names.
            case IExpr.Call call when this.model.loweredOf(call) instanceof IExpr.Literal -> { }
            case IExpr.Call call -> {
                this.walk(call.callee(), depth, found);
                call.arguments().forEach(argument -> this.walk(argument, depth, found));
            }
            case IExpr.Member member -> this.walk(member.target(), depth, found);
            case IExpr.Index index -> {
                this.walk(index.target(), depth, found);
                this.walk(index.index(), depth, found);
            }
            case IExpr.New created -> created.arguments()
                    .forEach(argument -> this.walk(argument, depth, found));
            case IExpr.NewArray created -> this.walk(created.length(), depth, found);
            case IExpr.StackAlloc created -> this.walk(created.length(), depth, found);
            case IExpr.Cast cast -> this.walk(cast.value(), depth, found);
            case IExpr.TypeTest test -> this.walk(test.value(), depth, found);
            case IExpr.Lambda inner -> {
                found.lambdas.add(inner);
                inner.parameters().forEach(parameter ->
                        keep(found.declared, this.model.declaredAt(parameter), depth));
                this.walk(inner.block(), depth, found);
                this.walk(inner.body(), depth, found);
            }
            case IExpr.Tuple tuple -> tuple.elements().forEach(element -> this.walk(element, depth, found));
            // What a string's holes read is read like any other expression, a lambda written in one included.
            case IExpr.Interpolation written -> Lowerer.holesOf(written).forEach(hole -> this.walk(hole, depth, found));
            default -> { }
        }
    }

    /** What one walk of a method found. */
    private static final class Found {
        private final List<IExpr.Lambda> lambdas = new ArrayList<>();
        private final Map<IBinding.Variable, Integer> declared = new IdentityHashMap<>();
        private final Set<IBinding.Variable> used = Collections.newSetFromMap(new IdentityHashMap<>());
        private boolean thisToo;
    }
}
