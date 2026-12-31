/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet.web;

import dev.jstech.computers.internet.web.css.CssSelector;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.jetbrains.annotations.Nullable;

/** What a page's tree is made of: its elements and the words between them. */
sealed interface PageNode permits PageNode.Element, PageNode.Words {

    /** Words, with their spaces as written. */
    record Words(String text) implements PageNode {
    }

    /** An element of the page with what stands in it. */
    final class Element implements PageNode, CssSelector.IStyled {

        private final HtmlTag tag;
        private final Set<String> classes;
        private final int form;
        private final int depth;
        private final List<PageNode> inside = new ArrayList<>();
        private int place = 1;
        private int elements;
        @Nullable
        private Element around;

        /** The element {@code tag} opens inside the form numbered {@code form}, -1 for none. */
        Element(final HtmlTag tag, final int form, final int depth) {
            this.tag = tag;
            this.form = form;
            this.depth = depth;
            this.classes = Arrays.stream(tag.attribute("class").strip().split("\\s+")).filter(one -> !one.isEmpty())
                    .collect(Collectors.toUnmodifiableSet());
        }

        void add(final PageNode node) {
            if (node instanceof Element element) {
                element.around = this;
                element.place = ++elements;
            }
            inside.add(node);
        }

        @Override
        public String tag() {
            return tag.name();
        }

        @Override
        public String id() {
            return tag.attribute("id");
        }

        @Override
        public Set<String> classes() {
            return classes;
        }

        @Override
        public int place() {
            return place;
        }

        @Override
        @Nullable
        public Element around() {
            return around;
        }

        int form() {
            return form;
        }

        int depth() {
            return depth;
        }

        List<PageNode> inside() {
            return inside;
        }

        Map<String, String> attributes() {
            return tag.attributes();
        }

        String attribute(final String name) {
            return tag.attribute(name);
        }

        boolean has(final String name) {
            return tag.has(name);
        }

        /** The words in it, whatever stands round them, any run of white space one space. */
        String words() {
            return text().replaceAll("\\s+", " ").strip();
        }

        /** The words in it with their spaces and their lines as written. */
        String text() {
            final StringBuilder out = new StringBuilder();
            gather(out);
            return out.toString();
        }

        private void gather(final StringBuilder out) {
            for (final PageNode node : inside) {
                switch (node) {
                    case Words words -> out.append(words.text());
                    case Element element -> element.gather(out);
                }
            }
        }
    }
}
