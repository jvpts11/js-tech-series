/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.parse;

import dev.jstech.computers.sigma.ast.IExpr;
import dev.jstech.computers.sigma.ast.IStmt;
import dev.jstech.computers.sigma.ast.Operator;
import dev.jstech.computers.sigma.ast.TypeRef;
import dev.jstech.computers.sigma.lex.TokenKind;
import java.util.ArrayList;
import java.util.List;

/**
 * One name of a C declaration in the new Σ and what follows it: {@code char name[32] = "silo"}, {@code int counts[] =
 * { 1, 2, 3 }}, {@code syscall_fn table[32] = { [SYS_EXIT] = sys_exit }}. An array's length may be left for its value
 * to give: the text's letters and the zero after them, or the last place the braces fill.
 *
 * @param type     the type of the value, or of each element of an array
 * @param name     what is declared
 * @param array    whether brackets followed the name
 * @param length   the length written in the brackets, or null when the value gives it
 * @param value    the value after the equals sign, or null
 * @param items    the values in braces, or null when there were none
 * @param constant whether it was written const
 */
record CDeclarator(TypeRef type, String name, boolean array, IExpr length, IExpr value, List<Item> items,
                   boolean constant, int line, int column) {

    /** One value in braces, at the place written in brackets before it, or at the one after the last when none was. */
    record Item(IExpr place, IExpr value) {
    }

    /** The array's length: the one written, or the one its value gives; null when neither says. */
    IExpr lengthOrCounted() {
        if (this.length != null) {
            return this.length;
        }
        if (this.value instanceof IExpr.Literal text && text.kind() == TokenKind.STRING_LITERAL) {
            return number(String.valueOf(text.value()).length() + 1);
        }
        if (this.items == null) {
            return null;
        }
        int next = 0;
        int most = 0;
        for (final Item item : this.items) {
            if (item.place() != null) {
                if (!(item.place() instanceof IExpr.Literal at && at.value() instanceof Integer placed)) {
                    // A place named by a constant: only a length written in the brackets says how long it is.
                    return null;
                }
                next = placed;
            }
            next++;
            most = Math.max(most, next);
        }
        return number(most);
    }

    /** What is written into the array once it is made: the text and its zero, or each value at its place. */
    List<IStmt> writes() {
        final List<IStmt> out = new ArrayList<>();
        final IExpr.Name self = new IExpr.Name(this.name, this.line, this.column);
        if (this.value instanceof IExpr.Literal text && text.kind() == TokenKind.STRING_LITERAL) {
            out.add(new IStmt.ExprStmt(new IExpr.Call(new IExpr.Name(CParser.COPY_TEXT, this.line, this.column),
                    List.of(self, text, this.lengthOrCounted()), this.line, this.column), this.line, this.column));
        }
        if (this.items != null) {
            int next = 0;
            for (final Item item : this.items) {
                final IExpr place = item.place() != null ? item.place() : number(next);
                if (item.place() instanceof IExpr.Literal at && at.value() instanceof Integer placed) {
                    next = placed;
                }
                out.add(new IStmt.ExprStmt(new IExpr.Assign(new IExpr.Index(self, place, this.line, this.column),
                        Operator.ASSIGN, item.value(), this.line, this.column), this.line, this.column));
                next++;
            }
        }
        return out;
    }

    private IExpr number(final int value) {
        return new IExpr.Literal(TokenKind.INT_LITERAL, value, this.line, this.column);
    }
}
