/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.edit;

import dev.jstech.computers.sigma.DiagnosticBag;
import dev.jstech.computers.sigma.SigmaVersions;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.sigma.ast.IDecl;
import dev.jstech.computers.sigma.ast.INode;
import dev.jstech.computers.sigma.lex.Lexer;
import dev.jstech.computers.sigma.lex.Token;
import dev.jstech.computers.sigma.lex.TokenKind;
import java.util.List;

/**
 * How far down a file each of its variables is in reach.
 *
 * <p>A declaration knows only where it starts, and a name declared in a block that closed since may mean something
 * else where the caret is: a field, or nothing. So the end is read from the braces themselves: a local is in reach
 * until its block closes, and what the head of a method, a loop, a catch or a lambda declares until its body does. The
 * file is read as it stands, half written: a brace nobody closed yet leaves what is in it in reach to the end.
 */
final class VariableReach {

    private final List<Token> tokens;

    VariableReach(final SourceFile file) {
        // With the symbols the check of a file being typed defines, so both read the same lines of an #if.
        this.tokens = new Lexer(file, new DiagnosticBag(file.name()), SigmaVersions.defined(SigmaVersions.NEWEST))
                .tokenize();
    }

    /** The last line the variable declared at {@code site} is in reach on, or the largest there is with no end. */
    int lastLine(final INode site) {
        final int at = this.indexOf(site.line(), site.column());
        if (at >= this.tokens.size()) {
            return Integer.MAX_VALUE;
        }
        // A foreach and a catch are pointed at by their own word, and what they declare is in the parentheses after it.
        if (this.is(at, TokenKind.FOREACH) || this.is(at, TokenKind.CATCH)) {
            return this.lineOf(this.bodyEnd(this.afterHead(at + 2)));
        }
        return this.lineOf(site instanceof IDecl.Parameter || this.inALoopsHead(at)
                ? this.bodyEnd(this.afterHead(at)) : this.closing(at));
    }

    /* The first token at or after that place. */
    private int indexOf(final int line, final int column) {
        for (int i = 0; i < this.tokens.size(); i++) {
            final Token token = this.tokens.get(i);
            if (token.line() > line || token.line() == line && token.column() >= column) {
                return i;
            }
        }
        return this.tokens.size();
    }

    /* Whether the token {@code at} is between the parentheses of a for or a catch. */
    private boolean inALoopsHead(final int at) {
        int depth = 0;
        for (int i = at - 1; i > 0; i--) {
            if (this.is(i, TokenKind.RIGHT_PAREN)) {
                depth++;
            } else if (this.is(i, TokenKind.LEFT_PAREN)) {
                if (depth == 0) {
                    return this.is(i - 1, TokenKind.FOR) || this.is(i - 1, TokenKind.CATCH);
                }
                depth--;
            } else if (this.is(i, TokenKind.SEMICOLON) || this.is(i, TokenKind.LEFT_BRACE)
                    || this.is(i, TokenKind.RIGHT_BRACE)) {
                return false;
            }
        }
        return false;
    }

    /* Where the body after a head begins, from inside its parentheses: past the one closing them, or an arrow. */
    private int afterHead(final int from) {
        int depth = 0;
        for (int i = from; i < this.tokens.size(); i++) {
            if (this.opens(i)) {
                depth++;
            } else if (this.closes(i)) {
                if (depth == 0) {
                    return this.is(i + 1, TokenKind.ARROW) ? i + 2 : i + 1;
                }
                depth--;
            } else if (depth == 0 && this.is(i, TokenKind.ARROW)) {
                return i + 1;
            }
        }
        return this.tokens.size();
    }

    /*
     * Where a body ends, a braced one at its last brace (an if's else going with it) and any other at the end of its
     * one statement or expression.
     */
    private int bodyEnd(final int from) {
        int depth = 0;
        for (int i = from; i < this.tokens.size(); i++) {
            if (this.is(i, TokenKind.LEFT_BRACE)) {
                i = this.closing(i + 1);
                if (depth == 0 && !this.is(i + 1, TokenKind.ELSE)) {
                    return i;
                }
            } else if (this.opens(i)) {
                depth++;
            } else if (this.closes(i)) {
                if (depth == 0) {
                    return i;
                }
                depth--;
            } else if (depth == 0 && (this.is(i, TokenKind.SEMICOLON) || this.is(i, TokenKind.COMMA))) {
                return i;
            }
        }
        return this.tokens.size();
    }

    /* The brace closing the block the token {@code from} is in. */
    private int closing(final int from) {
        int depth = 0;
        for (int i = from; i < this.tokens.size(); i++) {
            if (this.is(i, TokenKind.LEFT_BRACE)) {
                depth++;
            } else if (this.is(i, TokenKind.RIGHT_BRACE)) {
                if (depth == 0) {
                    return i;
                }
                depth--;
            }
        }
        return this.tokens.size();
    }

    private boolean opens(final int at) {
        return this.is(at, TokenKind.LEFT_PAREN) || this.is(at, TokenKind.LEFT_BRACKET)
                || this.is(at, TokenKind.LEFT_BRACE);
    }

    private boolean closes(final int at) {
        return this.is(at, TokenKind.RIGHT_PAREN) || this.is(at, TokenKind.RIGHT_BRACKET)
                || this.is(at, TokenKind.RIGHT_BRACE);
    }

    private boolean is(final int at, final TokenKind kind) {
        return at >= 0 && at < this.tokens.size() && this.tokens.get(at).is(kind);
    }

    private int lineOf(final int at) {
        return at < this.tokens.size() ? this.tokens.get(at).line() : Integer.MAX_VALUE;
    }
}
