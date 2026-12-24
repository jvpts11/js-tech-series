/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import dev.jstech.computers.vm.listing.IOperand;
import dev.jstech.computers.vm.listing.Instruction;
import dev.jstech.computers.vm.listing.Opcode;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Set;

/**
 * Carrying out a program's instructions: the next one of the thread whose turn it is, and what each one does.
 *
 * <p>Each family of instructions goes straight to the part that knows it (fields, calls, objects and arrays, type
 * checks) as a plain call on a field. There is no object per opcode and nothing virtual between the switch and the
 * work, because one call more per instruction is a share of what an instruction costs that shows.
 */
@TextHolder
final class InstructionExecutor {

    /** What two values being the same means, which needs the program's own types to tell a struct from a class. */
    private final ValueSemantics values;
    /** What a cast and a type test make of a value. */
    private final TypeChecks types;
    private final Heap heap;
    private final ThreadScheduler scheduler;
    private final MonitorTable locks;
    private final FieldAccess fieldAccess;
    private final CallDispatch calls;
    private final ObjectMaking objects;
    /** The regions INTERCAL's abstain has switched off, the process's own, by method and label. */
    private final Set<String> switchedOff;
    /** Exceptions thrown and the protected stretches they and the ways out of them leave. */
    private final Unwinder unwinder;
    /** The raw memory pointers read and write. */
    private final RawMemory memory;

    private static final TextKey NO_NETWORK = TextKey.of("jsc.vm.instruction_executor.no_network",
            "this computer is not on a network");
    private static final TextKey NOT_LOCKED = TextKey.of("jsc.vm.instruction_executor.not_locked",
            "this thread is letting go of a lock it does not hold");

    InstructionExecutor(final ProgramImage program, final Heap heap, final ThreadScheduler scheduler,
                        final MonitorTable locks, final FieldAccess fieldAccess, final CallDispatch calls,
                        final ObjectMaking objects, final Set<String> switchedOff, final Unwinder unwinder,
                        final RawMemory memory) {
        this.values = new ValueSemantics(program, heap);
        this.types = new TypeChecks(program);
        this.heap = heap;
        this.scheduler = scheduler;
        this.locks = locks;
        this.fieldAccess = fieldAccess;
        this.calls = calls;
        this.objects = objects;
        this.switchedOff = switchedOff;
        this.unwinder = unwinder;
        this.memory = memory;
    }

    /** Runs the next instruction of the thread's top frame, or leaves a method that has run off its end. */
    void one(final ProgramThread thread) {
        final Frame frame = thread.frames.peek();
        if (frame.at >= frame.method.length()) {
            this.calls.leave(frame, null);
            return;
        }
        final Instruction instruction = frame.method.instruction(frame.at);
        frame.at++;
        this.run(thread, frame, instruction, frame.at);
    }

    /** Carries out one instruction of {@code frame}; {@code line} is where the frame already stands, one past it. */
    void run(final ProgramThread thread, final Frame frame, final Instruction instruction, final int line) {
        switch (instruction.opcode()) {
            case LDC_I4 -> frame.push(((IOperand.I4) instruction.operand()).value());
            case LDC_I8 -> frame.push(((IOperand.I8) instruction.operand()).value());
            case LDC_R4 -> frame.push(((IOperand.R4) instruction.operand()).value());
            case LDC_R8 -> frame.push(((IOperand.R8) instruction.operand()).value());
            case LDNULL -> frame.push(null);
            case LDSTR -> frame.push(this.heap.text(((IOperand.Text) instruction.operand()).value(), line));
            case LDTHIS -> frame.push(frame.self);
            case LDLOC -> frame.push(frame.slots[((IOperand.Slot) instruction.operand()).index()]);
            case STLOC -> frame.store(((IOperand.Slot) instruction.operand()).index(), frame.pop());
            case POP -> frame.pop();
            case COPY -> frame.push(this.objects.copyOf(frame.pop(), line));
            case DUP -> frame.push(frame.peek());
            case LDFLD -> this.fieldAccess.load(frame, frame.method.value(line - 1), line);
            case STFLD -> this.fieldAccess.store(frame, frame.method.value(line - 1), line);
            case LDSFLD -> this.fieldAccess.loadStatic(frame, frame.method.value(line - 1), line);
            case STSFLD -> this.fieldAccess.storeStatic(frame, frame.method.value(line - 1), line);
            case ADD, SUB, MUL, DIV, REM, AND, OR, XOR, SHL, SHR ->
                    this.arithmetic(frame, instruction.opcode(), line);
            case NEG -> frame.push(Numbers.negate(frame.pop()));
            case NOT -> frame.push(Numbers.complement(frame.pop()));
            case CONV_I4 -> frame.push(Numbers.toInt(frame.pop()));
            case CONV_I8 -> frame.push(Numbers.toLong(frame.pop()));
            case CONV_R4 -> frame.push(Numbers.toFloat(frame.pop()));
            case CONV_R8 -> frame.push(Numbers.toDouble(frame.pop()));
            case CEQ, CLT, CGT -> this.compare(frame, instruction.opcode(), line);
            case BR -> frame.at = frame.method.jump(line - 1);
            case BRTRUE -> this.jumpIf(frame, line, ValueSemantics.truth(frame.pop()));
            case BRFALSE -> this.jumpIf(frame, line, !ValueSemantics.truth(frame.pop()));
            case BEQ, BNE, BLT, BLE, BGT, BGE -> this.jumpCompare(frame, instruction.opcode(), line);
            case NEWOBJ -> this.objects.newObject(frame, frame.method.creation(line - 1), line);
            case NEWARR -> this.objects.newArray(frame, (IOperand.Type) instruction.operand(), line);
            case LDELEM -> this.objects.loadElement(frame, line);
            case STELEM -> this.objects.storeElement(frame, line);
            case LDLEN -> frame.push(this.objects.array(frame.pop(), line).length());
            case DISPOSE -> this.heap.dispose(frame.pop());
            case MONITOR_ENTER -> this.enterMonitor(thread, frame, line);
            case MONITOR_EXIT -> this.exitMonitor(thread, frame, line);
            case CASTCLASS -> frame.push(this.types.cast(frame.pop(),
                    ((IOperand.Type) instruction.operand()).name().value(), line));
            case ISINST -> frame.push(this.types.isInstance(frame.pop(),
                    ((IOperand.Type) instruction.operand()).name().value()));
            case LDFN -> this.calls.handler(frame, (IOperand.Method) instruction.operand(), line);
            case CALL, CALLVIRT -> this.calls.call(frame, frame.method.call(line - 1),
                    instruction.opcode() == Opcode.CALLVIRT, line);
            case CALLBASE -> this.calls.callBase(frame, frame.method.call(line - 1), line);
            case SYS -> throw new Halt(Halt.Reason.NO_NETWORK, line, NO_NETWORK.text());
            case RET -> this.calls.leave(frame, frame.method.gives() ? frame.pop() : null);
            case ABSTAIN -> this.switchedOff.add(frame.method.region(line - 1));
            case REINSTATE -> this.switchedOff.remove(frame.method.region(line - 1));
            case BRABST -> this.jumpIf(frame, line, this.switchedOff.contains(frame.method.region(line - 1)));
            case IGNORE_LOC, REMEMBER_LOC -> frame.ignore(((IOperand.Slot) instruction.operand()).index(),
                    instruction.opcode() == Opcode.IGNORE_LOC);
            case IGNORE_FLD, REMEMBER_FLD -> this.fieldAccess.ignore(frame.pop(),
                    (IOperand.Field) instruction.operand(), instruction.opcode() == Opcode.IGNORE_FLD, line);
            case IGNORE_SFLD, REMEMBER_SFLD -> this.fieldAccess.ignoreStatic((IOperand.Field) instruction.operand(),
                    instruction.opcode() == Opcode.IGNORE_SFLD);
            case THROW, RETHROW -> this.unwinder.raise(thread, frame.pop(), instruction.opcode() == Opcode.THROW, line);
            case LEAVE -> this.unwinder.leave(frame, line - 1, frame.method.jump(line - 1));
            case ENDFINALLY -> this.unwinder.endFinally(thread, frame);
            case LDIND_U1, LDIND_U2, LDIND_I4, LDIND_I8, LDIND_R4, LDIND_R8 ->
                    frame.push(this.memory.read(Numbers.toLong(frame.pop()), width(instruction.opcode()), line));
            case STIND_I1, STIND_I2, STIND_I4, STIND_I8, STIND_R4, STIND_R8 -> this.writeThrough(frame,
                    width(instruction.opcode()), line);
            case LOCALLOC -> frame.push(frame.stackBlock(this.memory, Numbers.toLong(frame.pop()), line));
            default -> { }
        }
    }

    /** Writes the value on top of the stack into raw memory, at the address beneath it. */
    private void writeThrough(final Frame frame, final RawMemory.Width width, final int line) {
        final Object value = frame.pop();
        this.memory.write(Numbers.toLong(frame.pop()), width, value, line);
    }

    /** How wide a read or a write through a pointer is, by its instruction. */
    private static RawMemory.Width width(final Opcode opcode) {
        return switch (opcode) {
            case LDIND_U1, STIND_I1 -> RawMemory.Width.BYTE;
            case LDIND_U2, STIND_I2 -> RawMemory.Width.CHAR;
            case LDIND_I4, STIND_I4 -> RawMemory.Width.INT;
            case LDIND_R4, STIND_R4 -> RawMemory.Width.FLOAT;
            case LDIND_R8, STIND_R8 -> RawMemory.Width.DOUBLE;
            default -> RawMemory.Width.LONG;
        };
    }

    /** Branches when {@code go}; {@code line} is where the frame already stands, one past the branch. */
    private void jumpIf(final Frame frame, final int line, final boolean go) {
        if (go) {
            frame.at = frame.method.jump(line - 1);
        }
    }

    private void jumpCompare(final Frame frame, final Opcode opcode, final int line) {
        final Object right = frame.pop();
        final Object left = frame.pop();
        final boolean go = switch (opcode) {
            case BEQ -> this.values.same(left, right, line);
            case BNE -> !this.values.same(left, right, line);
            case BLT -> Numbers.less(left, right);
            case BLE -> Numbers.atMost(left, right);
            case BGT -> Numbers.greater(left, right);
            default -> Numbers.atLeast(left, right);
        };
        this.jumpIf(frame, line, go);
    }

    private void compare(final Frame frame, final Opcode opcode, final int line) {
        final Object right = frame.pop();
        final Object left = frame.pop();
        frame.push(switch (opcode) {
            case CEQ -> this.values.same(left, right, line);
            case CLT -> Numbers.less(left, right);
            default -> Numbers.greater(left, right);
        });
    }

    private void arithmetic(final Frame frame, final Opcode opcode, final int line) {
        final Object right = frame.pop();
        final Object left = frame.pop();
        frame.push(Numbers.apply(opcode, left, right, line));
    }

    /**
     * Takes the lock of the object on top of the stack.
     *
     * <p>A thread that already holds it takes it once more, and has to let go as many times. One that finds it held
     * by another leaves the object where it is and waits, to ask again when it is free.
     */
    private void enterMonitor(final ProgramThread thread, final Frame frame, final int line) {
        final Object target = this.heap.alive(frame.peek(), line);
        if (this.locks.enter(thread, target)) {
            frame.pop();
            return;
        }
        frame.at--;
        this.scheduler.await(thread, new IWait.Lock(target));
    }

    private void exitMonitor(final ProgramThread thread, final Frame frame, final int line) {
        final Object target = this.heap.alive(frame.pop(), line);
        if (!this.locks.exit(thread, target)) {
            throw new Halt(Halt.Reason.NOT_LOCKED, line, NOT_LOCKED.text());
        }
    }
}
