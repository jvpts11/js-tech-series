/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

/**
 * A request about the network's Operations and the upkeep of its storage, read apart from the item verbs because each
 * is worded its own way (computers/docs/design/operations.md): an Operation's life ({@link IqlLifecycle}), MIGRATE
 * ({@link IqlMigrate}), SCRUB ({@link IqlScrub}), RESTORE ({@link IqlRestore}), EXPORT ({@link IqlExport}), CHECK CRAFT
 * ({@link IqlCheckCraft}), a composed Operation ({@link IqlComposed}) and TELL ({@link IqlTell}). Pure: no part of the
 * game.
 */
public sealed interface IIqlRequest permits IqlLifecycle, IqlMigrate, IqlScrub, IqlRestore, IqlExport, IqlCheckCraft,
        IqlComposed, IqlTell {

    /**
     * Reads {@code input} as one of these requests, or null when it is none of them.
     *
     * @throws IqlError when it is one of them worded wrong, with what was expected
     */
    static IIqlRequest read(final String input) {
        if (IqlComposed.isComposed(input)) {
            return IqlComposed.parse(input);
        }
        final IqlCursor words = new IqlCursor(IqlLexer.lex(input));
        if (IqlLifecycle.isLifecycle(words)) {
            return IqlLifecycle.parse(words);
        }
        if (words.isWord(0, "MIGRATE")) {
            return IqlMigrate.parse(words);
        }
        if (words.isWord(0, "SCRUB")) {
            return IqlScrub.parse(words);
        }
        if (words.isWord(0, "RESTORE")) {
            return IqlRestore.parse(words);
        }
        if (words.isWord(0, "EXPORT")) {
            return IqlExport.parse(words);
        }
        if (words.isWord(0, "CHECK") && words.isWord(1, "CRAFT")) {
            return IqlCheckCraft.parse(words);
        }
        if (words.isWord(0, IqlTell.KEYWORD)) {
            return IqlTell.parse(words);
        }
        return null;
    }
}
