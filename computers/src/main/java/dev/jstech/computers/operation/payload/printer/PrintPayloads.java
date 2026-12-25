/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.printer;

import dev.jstech.computers.blockentity.PrinterBlockEntity;
import dev.jstech.computers.client.os.PrintReplies;
import dev.jstech.computers.guide.ComputersBooks;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.PixImage;
import dev.jstech.computers.printer.LargeScalePrinterBlockEntity;
import dev.jstech.computers.printer.LargeScalePrinters;
import dev.jstech.computers.printer.PrintedDocument;
import dev.jstech.computers.printer.Printers;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Printing from a computer's programs: a Print dialog asks for the printers it can use, and a program sends a
 * document, which the server lays out and puts in the chosen printer's queue, answering what became of it.
 */
public final class PrintPayloads {

    private PrintPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, RequestPrintersPayload.TYPE, RequestPrintersPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestPrintersPayload::hostPos), PrintPayloads::handleRequestPrinters);
        registrar.playToClient(PrintersPayload.TYPE, PrintersPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(PrintPayloads::handlePrinters));
        ComputerAccess.accept(registrar, PrintPayload.TYPE, PrintPayload.STREAM_CODEC,
                ComputerAccess.machine(PrintPayload::hostPos), PrintPayloads::handlePrint);
        registrar.playToClient(PrintedPayload.TYPE, PrintedPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(PrintPayloads::handlePrinted));
        ComputerAccess.accept(registrar, PrintManualPayload.TYPE, PrintManualPayload.STREAM_CODEC,
                ComputerAccess.machine(PrintManualPayload::hostPos), PrintPayloads::handlePrintManual);
        ComputerAccess.accept(registrar, PrinterActionPayload.TYPE, PrinterActionPayload.STREAM_CODEC,
                ComputerAccess.machine(PrinterActionPayload::hostPos), PrintPayloads::handlePrinterAction);
    }

    /* A system's book from its help, on the machine's first Large Scale Printer; what became of it, either way. */
    private static void handlePrintManual(final PrintManualPayload payload, final ServerPlayer player,
                                          final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost host)) {
            return;
        }
        final LargeScalePrinters.Answer answer = ComputersBooks.ofManual(payload.manual())
                .map(book -> LargeScalePrinters.printManual(LargeScalePrinters.of(level, host).stream().findFirst()
                                .orElse(null), book.getId(), new ItemStack(book.get()).getHoverName().getString(), 1,
                        Printers.machineName(host), player.getGameProfile().getName()))
                .orElse(new LargeScalePrinters.Answer(false, LargeScalePrinters.NOT_PRINTABLE.text()));
        PacketDistributor.sendToPlayer(player, new PrintedPayload(payload.hostPos(), answer.ok(), answer.message()));
    }

    private static void handleRequestPrinters(final RequestPrintersPayload payload, final ServerPlayer player,
                                              final ServerLevel level) {
        sendPrinters(player, level, payload.hostPos());
    }

    /* The machine's printers as they stand, to the player asking: after a list asked for, and after each action. */
    private static void sendPrinters(final ServerPlayer player, final ServerLevel level, final IHostAddress at) {
        final List<PrintersPayload.Row> rows = new ArrayList<>();
        String machine = "";
        if (Hosts.at(level, at) instanceof IOsHost host) {
            machine = Printers.machineName(host);
            final long chosen = host.console() == null ? 0L : host.console().settings().defaultPrinter();
            for (final PrinterBlockEntity printer : Printers.of(level, host)) {
                if (rows.size() >= PrintersPayload.MAX_PRINTERS) {
                    break;
                }
                // It reaches the machine by its peripheral cable, which the dialog names in its player's language.
                final long pos = printer.getBlockPos().asLong();
                rows.add(new PrintersPayload.Row(pos, printer.model().serializedName(), Printers.status(printer), "",
                        printer.paperCount(), printer.paused(), printer.jobs().size(), pos == chosen));
            }
            // The Large Scale Printers on its cable, after its printers: they print books, and only books.
            for (final LargeScalePrinterBlockEntity printer : LargeScalePrinters.of(level, host)) {
                if (rows.size() >= PrintersPayload.MAX_PRINTERS) {
                    break;
                }
                // Its port is the peripheral cable, which the dialog names in its player's language.
                final long pos = printer.getBlockPos().asLong();
                rows.add(new PrintersPayload.Row(pos, LargeScalePrinters.MODEL, LargeScalePrinters.status(printer),
                        "", printer.paperCount(), printer.paused(), printer.jobs().size(), pos == chosen));
            }
        }
        PacketDistributor.sendToPlayer(player, new PrintersPayload(at, machine, rows));
    }

    /* A Printers folder's command on one printer: pause it, empty its queue, or make it the default. */
    private static void handlePrinterAction(final PrinterActionPayload payload, final ServerPlayer player,
                                            final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost host)) {
            return;
        }
        final PrinterBlockEntity printer = Printers.at(level, host, payload.printer());
        // The folder lists the Large Scale Printers too, and what is done to one there is done to it as to a printer.
        final LargeScalePrinterBlockEntity books = printer != null ? null
                : LargeScalePrinters.at(level, host, payload.printer());
        switch (payload.action()) {
            case PrinterActionPayload.ACTION_PAUSE -> {
                if (printer != null) {
                    printer.togglePaused();
                } else if (books != null) {
                    books.togglePaused();
                }
            }
            case PrinterActionPayload.ACTION_PURGE -> {
                if (printer != null) {
                    for (final PrinterBlockEntity.PrintJob job : List.copyOf(printer.jobs())) {
                        printer.cancel(job.id());
                    }
                } else if (books != null) {
                    books.purge();
                }
            }
            case PrinterActionPayload.ACTION_DEFAULT -> {
                if (host.console() != null) {
                    host.console().settings().setDefaultPrinter(payload.printer());
                    host.setChanged();
                }
            }
            default -> {
                // Nothing else is asked of a printer here.
            }
        }
        sendPrinters(player, level, payload.hostPos());
    }

    private static void handlePrint(final PrintPayload payload, final ServerPlayer player, final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IOsHost host)) {
            return;
        }
        // A book goes to a Large Scale Printer as the book its file holds, never as pages.
        final LargeScalePrinterBlockEntity books = LargeScalePrinters.at(level, host, payload.printer());
        if (books != null) {
            final LargeScalePrinters.Answer answer = LargeScalePrinters.print(books, payload.title(), payload.text(),
                    payload.copies(), Printers.machineName(host), player.getGameProfile().getName());
            PacketDistributor.sendToPlayer(player, new PrintedPayload(payload.hostPos(), answer.ok(),
                    answer.message()));
            return;
        }
        // A scanned map comes with its file and its picture: the printer copies the map itself onto an empty map.
        if (!payload.picture().isEmpty() && !payload.text().isEmpty()
                && FileType.ofPath(payload.title()) == FileType.MAP) {
            final Printers.Result map = Printers.printMap(level, Printers.at(level, host, payload.printer()),
                    payload.title(), Printers.machineName(host), payload.program(), payload.text(), payload.copies(),
                    player.getGameProfile().getName());
            PacketDistributor.sendToPlayer(player, new PrintedPayload(payload.hostPos(), map.ok(), map.message()));
            return;
        }
        // The picture is kept on the printed sheet as it came, so what does not read as a picture is not printed.
        if (!payload.picture().isEmpty() && PixImage.decode(payload.picture()) == null) {
            PacketDistributor.sendToPlayer(player, new PrintedPayload(payload.hostPos(), false,
                    Printers.NOTHING.text()));
            return;
        }
        final String machine = Printers.machineName(host);
        final PrintedDocument document = payload.picture().isEmpty()
                ? Printers.text(payload.title(), machine, payload.program(), payload.text(), payload.landscape(),
                        payload.fromPage(), payload.toPage())
                : PrintedDocument.picture(payload.title(), machine, payload.program(), payload.picture(),
                        payload.pictureName());
        final Printers.Result result = Printers.print(level, Printers.at(level, host, payload.printer()), document,
                payload.copies(), player.getGameProfile().getName());
        PacketDistributor.sendToPlayer(player, new PrintedPayload(payload.hostPos(), result.ok(), result.message()));
    }

    private static void handlePrinters(final PrintersPayload payload, final Player player) {
        PrintReplies.acceptPrinters(payload);
    }

    private static void handlePrinted(final PrintedPayload payload, final Player player) {
        PrintReplies.acceptPrinted(payload);
    }
}
