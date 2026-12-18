/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

/**
 * How a browser draws a page (computers/docs/design/internet.md): the grey ground and blue links of the Vintage, the
 * white of the modern ones; its headings' sizes; its fields and tables. Each browser's chrome gives its own.
 *
 * @param ground    the page's ground
 * @param ink       its text
 * @param dim       a quieter text, an alt text, a field's hint
 * @param link      a link
 * @param heading   a heading's text
 * @param fieldFace a field's face
 * @param fieldEdge a field's edge
 * @param button    a button's face
 * @param rule      a rule's line and a table's edges
 * @param header    a table's heading row
 * @param h1        the first heading's size, the body's being 1
 * @param h2        the second's
 */
public record PageStyle(int ground, int ink, int dim, int link, int heading, int fieldFace, int fieldEdge, int button,
                        int rule, int header, float h1, float h2) {

    /** The size text of that heading level is drawn at. */
    public float scale(final int level) {
        return switch (level) {
            case 1 -> h1;
            case 2 -> h2;
            default -> 1.0f;
        };
    }
}
