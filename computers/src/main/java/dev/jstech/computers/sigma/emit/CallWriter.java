/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.emit;

import dev.jstech.computers.sigma.ast.IDecl;
import dev.jstech.computers.sigma.ast.IExpr;
import dev.jstech.computers.sigma.ast.INode;
import dev.jstech.computers.sigma.sem.IBinding;
import dev.jstech.computers.sigma.sem.IMemberSymbol;
import dev.jstech.computers.sigma.sem.ITypeSymbol;
import dev.jstech.computers.sigma.sem.NamedType;
import dev.jstech.computers.vm.listing.AsmMethod;
import dev.jstech.computers.vm.listing.IOperand;
import dev.jstech.computers.vm.listing.Opcode;
import java.util.List;

/**
 * Writes down one thing calling another.
 *
 * <p>Three shapes of the language are the same act underneath: calling a method, making an object, and a
 * constructor handing over to another constructor. Each of them puts whatever the call belongs to on the
 * stack, then the values it takes, then names what is being called. They are together because that order
 * is the thing that has to be right, and having written it once there is one place to be right in.
 *
 * <p>What a method fills in comes back the same way, which is why putting those answers away lives here
 * too rather than with whoever asked for the call.
 */
final class CallWriter {

    private final Emitter emitter;
    private final MethodBody body;
    private final ExpressionWriter values;
    /** A list searched or sorted with a function, which is written out rather than called. */
    private final ListLambdas lambdas;

    CallWriter(final Emitter emitter, final MethodBody body, final ExpressionWriter values) {
        this.emitter = emitter;
        this.body = body;
        this.values = values;
        this.lambdas = new ListLambdas(emitter, body, values);
    }

    /** How a method is named where it is called: what it belongs to, its name, what it takes and gives. */
    static IOperand.Method methodRef(final IMemberSymbol.MethodSymbol method) {
        return new IOperand.Method(method.owner().qualifiedName(), method.name(),
                Emitter.writtenParameters(method), method.returnType().describe());
    }

    void call(final IExpr.Call expression) {
        final IMemberSymbol resolved = this.emitter.model.callOf(expression);
        if (!(resolved instanceof IMemberSymbol.MethodSymbol method)) {
            return;
        }
        final IExpr callee = expression.callee();
        final boolean throughDelegate = "Invoke".equals(method.name())
                && method.owner().kind() == NamedType.Kind.DELEGATE;
        if (!throughDelegate && !method.isStatic() && callee instanceof IExpr.Member member
                && this.emitter.model.inRawMemory(member.target())) {
            this.callOnMemory(member.target(), expression, method);
            return;
        }
        if (!throughDelegate && callee instanceof IExpr.Member member && this.lambdas.writes(method)) {
            this.lambdas.write(member.target(), expression.arguments().getFirst(), method);
            return;
        }
        if (throughDelegate) {
            this.values.value(callee, null);
        } else if (!method.isStatic()) {
            if (callee instanceof IExpr.Member member) {
                this.values.receiver(member.target());
            } else {
                this.body.pushThis();
            }
        }
        this.arguments(expression.arguments(), method, expression);
        // Through base, the method above is called even where the object's own type overrides it.
        final boolean throughBase = !throughDelegate && !method.isStatic()
                && callee instanceof IExpr.Member member && member.target() instanceof IExpr.Base;
        this.body.emit(throughDelegate ? Opcode.CALLVIRT : throughBase ? Opcode.CALLBASE : Opcode.CALL,
                methodRef(method));
        this.storeOutward(expression.arguments(), method);
    }

    /*
     * A method of a struct lying in raw memory, as C# calls one through a pointer: the struct is read out, the method
     * runs on what was read, and whatever it changed is written back where the struct lies.
     */
    private void callOnMemory(final IExpr target, final IExpr.Call expression,
                              final IMemberSymbol.MethodSymbol method) {
        final ITypeSymbol type = this.emitter.model.typeOf(target);
        final int address = this.body.hidden();
        final int copy = this.body.hidden();
        this.values.address(target);
        this.body.emit(Opcode.STLOC, new IOperand.Slot(address));
        this.body.emit(Opcode.LDLOC, new IOperand.Slot(address));
        this.emitter.raw.read(type, this.body, this.body::emit);
        this.body.emit(Opcode.STLOC, new IOperand.Slot(copy));
        this.body.emit(Opcode.LDLOC, new IOperand.Slot(copy));
        this.arguments(expression.arguments(), method, expression);
        this.body.emit(Opcode.CALL, methodRef(method));
        this.body.emit(Opcode.LDLOC, new IOperand.Slot(address));
        this.body.emit(Opcode.LDLOC, new IOperand.Slot(copy));
        this.emitter.raw.write(type, this.body, this.body::emit);
        this.storeOutward(expression.arguments(), method);
    }

    /** Making an object, which is calling a constructor and being left with what it made. */
    void created(final IExpr.New expression) {
        final IMemberSymbol chosen = this.emitter.model.callOf(expression);
        final IMemberSymbol.MethodSymbol constructor = chosen instanceof IMemberSymbol.MethodSymbol method
                ? method : null;
        this.arguments(expression.arguments(), constructor, expression);
        final ITypeSymbol type = this.emitter.model.typeOf(expression);
        this.body.emit(Opcode.NEWOBJ, new IOperand.Constructor(type == null ? "object" : type.describe(),
                constructor == null ? List.of() : Emitter.writtenParameters(constructor)));
    }

    /** A constructor handing over to another one: of its own class, or of the class it is built on. */
    void chained(final NamedType type, final IDecl.ConstructorCall call) {
        final NamedType target = call.base() ? type.base() : type;
        if (target == null) {
            return;
        }
        this.body.emit(Opcode.LDTHIS);
        // The checker chose by argument types; counting arguments alone would bind the first overload of that size.
        final IMemberSymbol.MethodSymbol chosen =
                this.emitter.model.callOf(call) instanceof IMemberSymbol.MethodSymbol picked
                        ? picked : constructorOf(target, call.arguments().size());
        this.arguments(call.arguments(), chosen, call);
        this.body.emit(Opcode.CALL, new IOperand.Method(target.qualifiedName(), AsmMethod.CONSTRUCTOR,
                chosen == null ? List.of() : Emitter.writtenParameters(chosen), "void"));
    }

    /**
     * The values a call takes, in order, leaving out the ones it is going to fill in itself. A call that hands its
     * params array over as values written one by one has the array made from them, last.
     */
    private void arguments(final List<IExpr> arguments, final IMemberSymbol.MethodSymbol method, final INode at) {
        final boolean expanded = method != null && this.emitter.model.expanded(at);
        final int fixed = expanded ? method.parameters().size() - 1 : arguments.size();
        for (int i = 0; i < fixed; i++) {
            final IMemberSymbol.ParameterSymbol parameter = method == null
                    || i >= method.parameters().size() ? null : method.parameters().get(i);
            if (parameter != null && parameter.outward()) {
                continue;
            }
            this.values.copied(arguments.get(i), parameter == null ? null : parameter.type());
        }
        if (expanded) {
            this.array(arguments.subList(fixed, arguments.size()), method.parameters().getLast());
        }
    }

    /** A params array made from the values handed over: as long as there are values, each in its place in order. */
    private void array(final List<IExpr> values, final IMemberSymbol.ParameterSymbol parameter) {
        final ITypeSymbol element = parameter.type() instanceof ITypeSymbol.ArrayType array
                ? array.element() : parameter.type();
        this.body.emit(Opcode.LDC_I4, new IOperand.I4(values.size()));
        this.body.emit(Opcode.NEWARR, new IOperand.Type(element.describe()));
        for (int i = 0; i < values.size(); i++) {
            this.body.emit(Opcode.DUP);
            this.body.emit(Opcode.LDC_I4, new IOperand.I4(i));
            this.values.copied(values.get(i), element);
            this.body.emit(Opcode.STELEM);
        }
    }

    /*
     * What a method fills in comes back on the stack after its answer, the last one on top, so
     * they are put away from the last to the first.
     */
    private void storeOutward(final List<IExpr> arguments, final IMemberSymbol.MethodSymbol method) {
        for (int i = arguments.size() - 1; i >= 0; i--) {
            if (i >= method.parameters().size() || !method.parameters().get(i).outward()) {
                continue;
            }
            final IBinding binding = this.emitter.model.bindingOf(arguments.get(i));
            if (binding instanceof IBinding.Variable variable && this.emitter.model.isInMemory(variable)) {
                this.values.storeInMemory(variable);
            } else if (binding instanceof IBinding.Variable variable && this.body.kept(variable)) {
                final int held = this.body.hidden();
                this.body.emit(Opcode.STLOC, new IOperand.Slot(held));
                this.body.pushClosure();
                this.body.emit(Opcode.LDLOC, new IOperand.Slot(held));
                this.body.storeKept(variable);
            } else if (binding instanceof IBinding.Variable variable) {
                this.body.emit(Opcode.STLOC, new IOperand.Slot(this.body.slot(variable)));
            } else if (binding instanceof IBinding.Member member
                    && member.member() instanceof IMemberSymbol.FieldSymbol field) {
                if (!field.isStatic()) {
                    // The store wants the object beneath the value, and an out target is always the bare name of a
                    // field of the current object, so the value is put away while this is pushed under it.
                    final int held = this.body.hidden();
                    this.body.emit(Opcode.STLOC, new IOperand.Slot(held));
                    this.body.pushThis();
                    this.body.emit(Opcode.LDLOC, new IOperand.Slot(held));
                }
                this.body.emit(field.isStatic() ? Opcode.STSFLD : Opcode.STFLD,
                        new IOperand.Field(field.isStatic() ? field.owner().qualifiedName()
                                : this.body.ownerOf(field), field.name()));
            } else {
                this.body.emit(Opcode.POP);
            }
        }
    }

    /** The constructor of that class taking that many values, as a method the assembly can name. */
    private static IMemberSymbol.MethodSymbol constructorOf(final NamedType target, final int count) {
        for (final IMemberSymbol member : target.members()) {
            if (member instanceof IMemberSymbol.ConstructorSymbol constructor
                    && constructor.parameters().size() == count) {
                return new IMemberSymbol.MethodSymbol(target, AsmMethod.CONSTRUCTOR,
                        ITypeSymbol.Primitive.VOID, constructor.parameters(), constructor.modifiers());
            }
        }
        return null;
    }
}
