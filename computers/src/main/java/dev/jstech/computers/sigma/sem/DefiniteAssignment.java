/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.sem;

import dev.jstech.computers.sigma.SigmaError;
import dev.jstech.computers.sigma.ast.IExpr;
import dev.jstech.computers.sigma.ast.IStmt;
import dev.jstech.computers.sigma.ast.Operator;
import java.util.List;
import java.util.Set;

/**
 * Whether a parameter the method fills in has been given a value by every way out of the method.
 *
 * <p>A parameter written with {@code out} is the method's promise to the caller, and a promise kept on one path
 * and not another is not kept. So this follows the ways control can leave rather than the order the lines were
 * written in: both halves of a branch have to give the value for the branch to have given it, a loop that may
 * not run at all cannot be counted on for anything, and every {@code return} is a way out and is checked where
 * it stands.
 *
 * <p>It asks one question about statements and one about expressions, and neither is about types, so nothing
 * here resolves anything. What it does need is the way the checker reports, rather than the diagnostics
 * directly: a message raised while the checker is looking ahead has to be taken back, and that is the thing
 * the reporter it is given knows and this does not.
 */
final class DefiniteAssignment {

    private final IReporter reporter;
    /** The labels of the body being checked that start a region that may be switched off. */
    private Set<String> switchable = Set.of();

    DefiniteAssignment(final IReporter reporter) {
        this.reporter = reporter;
    }

    /** Says which labels of the body being checked start a region that may be switched off. */
    void regions(final Set<String> labels) {
        this.switchable = Set.copyOf(labels);
    }

    Set<String> regions() {
        return this.switchable;
    }

    /** How the checker says something, so a look-ahead can still be taken back. */
    interface IReporter {
        void report(int line, int column, SigmaError error, Object... arguments);
    }

    /** Whether {@code name} is certainly given a value by the time control leaves {@code statement}. */
    boolean assignedBy(final IStmt statement, final String name, final boolean assigned) {
        return switch (statement) {
            case IStmt.Block block -> this.run(block.statements(), name, assigned);
            // A label is a way in, which what came before it does not cover.
            case IStmt.Labeled labeled -> {
                final boolean inside = this.assignedBy(labeled.statement(), name, false);
                yield !this.switchable.contains(labeled.label()) && inside;
            }
            // Control never goes on past a goto; where it lands is checked where the label stands.
            case IStmt.Goto ignored -> true;
            case IStmt.ComeFrom ignored -> false;
            case IStmt.ExprStmt expression -> assigned || writesTo(expression.expression(), name);
            case IStmt.LocalDecl local -> assigned || writesTo(local.initializer(), name);
            case IStmt.Return give -> {
                if (!assigned && !writesTo(give.value(), name)) {
                    this.reporter.report(give.line(), give.column(), SigmaError.OUT_NOT_ASSIGNED, name);
                }
                yield true;
            }
            case IStmt.If branch -> {
                // What the condition gives is given on both ways out of it: if (stock.TryGet(item, out count)) ...
                final boolean asked = assigned || writesTo(branch.condition(), name);
                final boolean then = this.assignedBy(branch.then(), name, asked);
                final boolean otherwise = branch.otherwise() == null
                        ? asked : this.assignedBy(branch.otherwise(), name, asked);
                yield then && otherwise;
            }
            case IStmt.DoWhile loop -> this.assignedBy(loop.body(), name, assigned);
            case IStmt.Lock lock -> this.assignedBy(lock.body(), name, assigned);
            case IStmt.Unsafe unsafe -> this.assignedBy(unsafe.body(), name, assigned);
            // An exception thrown goes on nowhere here, so it owes the caller nothing.
            case IStmt.Throw ignored -> true;
            /*
             * A try gives the value when what it protects gives it and so does every catch, since control may leave by
             * any of them; or when its finally does, which runs whichever way it is left.
             */
            case IStmt.Try guarded -> {
                boolean every = this.assignedBy(guarded.body(), name, assigned);
                for (final IStmt.Catch one : guarded.catches()) {
                    every &= this.assignedBy(one.body(), name, assigned);
                }
                yield every || guarded.cleanup() != null && this.assignedBy(guarded.cleanup(), name, assigned);
            }
            case IStmt.While loop -> this.aside(loop.body(), name, assigned || writesTo(loop.condition(), name));
            case IStmt.For loop -> this.aside(loop.body(), name, assigned);
            case IStmt.ForEach loop -> this.aside(loop.body(), name, assigned);
            case IStmt.Switch choice -> {
                final boolean before = assigned || writesTo(choice.value(), name);
                /*
                 * A switch gives the value when one of its sections is sure to run, which takes a default, and every
                 * section has given it by its end. Otherwise it is only as given as it was before the switch, and a
                 * way out inside a section is still checked either way.
                 */
                boolean everySection = choice.sections().stream().anyMatch(IStmt.SwitchSection::fallback);
                for (final IStmt.SwitchSection section : choice.sections()) {
                    boolean now = before;
                    for (final IStmt inner : section.statements()) {
                        now = this.assignedBy(inner, name, now);
                    }
                    everySection &= now;
                }
                yield before || everySection;
            }
            default -> assigned;
        };
    }

    /*
     * A run of statements, one after the next. A write made while the name is ignored vanishes, so it gives nothing;
     * and a region that may be switched off may be passed over to the end of the run, so nothing in it counts after.
     */
    private boolean run(final List<IStmt> statements, final String name, final boolean assigned) {
        boolean now = assigned;
        boolean ignoring = false;
        boolean passable = false;
        for (final IStmt inner : statements) {
            if (inner instanceof IStmt.Ignore place && place.place() instanceof IExpr.Name named
                    && named.identifier().equals(name)) {
                ignoring = !place.remember();
            }
            if (inner instanceof IStmt.Labeled labeled && this.switchable.contains(labeled.label())) {
                passable = true;
            }
            final boolean after = this.assignedBy(inner, name, now);
            now = ignoring ? now : after;
        }
        return !passable && now;
    }

    /*
     * A body that may not run at all cannot be counted on to have given the value, but a way out
     * inside it still has to be checked.
     */
    private boolean aside(final IStmt body, final String name, final boolean assigned) {
        this.assignedBy(body, name, assigned);
        return assigned;
    }

    /*
     * Whether evaluating this expression gives the name a value: an assignment to it, or handing it
     * to a method as the place to fill in. A lambda's body does not count, because it runs later.
     */
    static boolean writesTo(final IExpr expression, final String name) {
        return switch (expression) {
            case null -> false;
            case IExpr.Assign assign -> (assign.operator() == Operator.ASSIGN && takes(assign.target(), name))
                    || writesTo(assign.target(), name) || writesTo(assign.value(), name);
            // A tuple's values may write; a place it is taken apart into is written by the assignment around it.
            case IExpr.Tuple tuple -> tuple.elements().stream().anyMatch(element -> writesTo(element, name));
            // A place handed with ref is read before it is written, so it has to have been given a value already.
            case IExpr.OutArgument outward -> !outward.ref() && outward.name().equals(name);
            // The right side of && and || may not run at all, so what it writes is not given for certain.
            case IExpr.Binary binary -> writesTo(binary.left(), name)
                    || binary.operator() != Operator.AND && binary.operator() != Operator.OR
                    && writesTo(binary.right(), name);
            case IExpr.Unary unary -> writesTo(unary.operand(), name);
            case IExpr.Conditional conditional -> writesTo(conditional.condition(), name)
                    || writesTo(conditional.whenTrue(), name) && writesTo(conditional.whenFalse(), name);
            case IExpr.Call call -> writesTo(call.callee(), name)
                    || call.arguments().stream().anyMatch(argument -> writesTo(argument, name));
            case IExpr.Member member -> writesTo(member.target(), name);
            case IExpr.Index index -> writesTo(index.target(), name) || writesTo(index.index(), name);
            case IExpr.New created -> created.arguments().stream()
                    .anyMatch(argument -> writesTo(argument, name));
            case IExpr.NewArray created -> writesTo(created.length(), name);
            case IExpr.StackAlloc created -> writesTo(created.length(), name);
            case IExpr.Cast cast -> writesTo(cast.value(), name);
            case IExpr.TypeTest test -> writesTo(test.value(), name);
            default -> false;
        };
    }

    /* Whether an assignment to that target gives the name a value: the name itself, or a tuple it is taken into. */
    private static boolean takes(final IExpr target, final String name) {
        return target instanceof IExpr.Name named && named.identifier().equals(name)
                || target instanceof IExpr.Tuple places && places.elements().stream()
                .anyMatch(place -> takes(place, name));
    }
}
