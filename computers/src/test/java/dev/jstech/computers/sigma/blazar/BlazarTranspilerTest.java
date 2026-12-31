/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BlazarTranspilerTest {

    @Test
    void translate_readsThePageAndItsCode() {
        final BlazarTranspiler.Translation read = BlazarTranspiler.translate("Counter.blz", """
                @page "/counter"
                <h1>Count: @count</h1>
                <button @onclick="Add">Add</button>
                @code {
                    int count = 0;
                    void Add() { count++; }
                }
                """);
        assertTrue(read.problems().isEmpty(), read.problems().toString());
        assertEquals("CounterPage", read.className());
        assertEquals("/counter", read.path());
        assertTrue(read.source().contains("class CounterPage : Component"), read.source());
        assertTrue(read.source().contains("w.Text(\"\" + (count));"), read.source());
        assertTrue(read.source().contains("w.On(() => { Add(); })"), read.source());
        assertTrue(read.source().contains("int count = 0;"), read.source());
    }

    @Test
    void translate_writesIfElseAndALoopInPlace() {
        final BlazarTranspiler.Translation read = BlazarTranspiler.translate("Stock.blz", """
                @page "/stock"
                @if (Network.Online) {
                    <ul>@foreach (var row in Network.Stock()) {<li>@row.Item: @row.Amount</li>}</ul>
                } else {
                    <p>Offline.</p>
                }
                """);
        assertTrue(read.problems().isEmpty(), read.problems().toString());
        assertTrue(read.source().contains("if (Network.Online) {"), read.source());
        assertTrue(read.source().contains("foreach (var row in Network.Stock()) {"), read.source());
        assertTrue(read.source().contains("else {"), read.source());
        assertTrue(read.source().contains("w.Text(\"\" + (row.Amount));"), read.source());
    }

    @Test
    void translate_makesATypedLoopsBodyAMethodItsClicksKeep() {
        final BlazarTranspiler.Translation read = BlazarTranspiler.translate("Orders.blz", """
                @page "/orders"
                @foreach (StockInfo row in Network.Stock()) {
                    <button @onclick="() => Order(row.Item)">Order @row.Item</button>
                }
                @code {
                    void Order(string item) { }
                }
                """);
        assertTrue(read.problems().isEmpty(), read.problems().toString());
        assertTrue(read.source().contains("foreach (StockInfo row in Network.Stock()) { Row0(w, row); }"),
                read.source());
        assertTrue(read.source().contains("void Row0(Writer w, StockInfo row) {"), read.source());
        assertTrue(read.source().contains("w.On(() => { Order(row.Item); })"), read.source());
    }

    @Test
    void translate_refusesAClickThatKeepsAVarLoopsRow() {
        final BlazarTranspiler.Translation read = BlazarTranspiler.translate("Bad.blz", """
                @page "/bad"
                @foreach (var row in Network.Stock()) {
                    <button @onclick="() => Order(row.Item)">Order</button>
                }
                """);
        assertEquals("BLZ003", read.problems().getFirst().code());
    }

    @Test
    void translate_bindsAFieldByItsType() {
        final BlazarTranspiler.Translation read = BlazarTranspiler.translate("Form.blz", """
                @page "/form"
                <input @bind="name"> <input @bind="amount">
                @code {
                    string name = "";
                    int amount = 1;
                }
                """);
        assertTrue(read.problems().isEmpty(), read.problems().toString());
        assertTrue(read.source().contains("w.Bind(v => { name = v; })"), read.source());
        assertTrue(read.source().contains("w.Bind(v => { amount = Read.Int(v); })"), read.source());
    }

    @Test
    void translate_keepsAnAddressAndADoubledAtAsText() {
        final BlazarTranspiler.Translation read = BlazarTranspiler.translate("Mail.blz", """
                @page "/mail"
                <p>Write to admin@iron.net, or @@works.</p>
                """);
        assertTrue(read.problems().isEmpty(), read.problems().toString());
        assertTrue(read.source().contains("admin@iron.net, or @works."), read.source());
        assertFalse(read.source().contains("w.Text(\"\" + (works"), read.source());
    }

    @Test
    void translate_saysWhenABlockIsNeverClosed() {
        final BlazarTranspiler.Translation read = BlazarTranspiler.translate("Open.blz", """
                @page "/open"
                @if (true) {
                    <p>Never closed.</p>
                """);
        assertEquals("BLZ002", read.problems().getFirst().code());
    }

    @Test
    void translate_saysWhenAnExpressionIsNeverClosed() {
        for (final String open : new String[] {"<p>Total: @(count</p>", "sad :@(", "<p>@Name(count</p>",
                "<img alt=\"@(count\">"}) {
            // An editor reads the page at every key, so half an expression is read like any other text.
            assertDoesNotThrow(() -> BlazarTranspiler.translate("Open.blz", "@page \"/open\"\n" + open), open);
        }
        assertEquals("BLZ001", BlazarTranspiler.translate("Open.blz", "@page \"/open\"\n<p>@(count</p>").problems()
                .getFirst().code());
    }

    @Test
    void translate_rendersAComponentWhoseAttributeHoldsAnArrow() {
        final BlazarTranspiler.Translation read = BlazarTranspiler.translate("Index.blz", """
                @page "/"
                <Gauge Full="@(count > 10)" />
                <Row OnPick="@(x => Pick(x))">
                @code { int count = 0; void Pick(string x) { } }
                """);
        assertTrue(read.problems().isEmpty(), read.problems().toString());
        assertTrue(read.source().contains("_child0.Full = (count > 10);"), read.source());
        assertTrue(read.source().contains("_child1.OnPick = (x => Pick(x));"), read.source());
    }

    @Test
    void className_followsTheFileName() {
        assertEquals("IndexPage", BlazarTranspiler.className("Pages/index.blz"));
        assertEquals("_404Page", BlazarTranspiler.className("404.blz"));
    }
}
