/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.MessengerSessions;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * {@code msgsvc}: what this server's Messenger Service keeps, at its prompt. Its accounts, with a new password for
 * whoever lost theirs; its rooms; and the conversations, listed by size and deleted, never read. A conversation deleted
 * leaves every Messenger, without a word to anybody (computers/docs/design/programs.md).
 */
@TextHolder
public final class MsgsvcCommand implements ICliCommand {

    /** The command's own word, which is also what the Messenger Service is run by. */
    public static final String NAME = "msgsvc";
    /** The Messenger Service's package, as a machine lists what it has installed. */
    public static final String SERVICE = "jsc:messenger_service";
    private static final TextKey SUMMARY = TextKey.of("jsc.cli.msgsvc.summary",
            "the accounts, rooms and conversations of this server's Messenger Service");
    private static final TextKey HELP_ACCOUNTS = TextKey.of("jsc.cli.msgsvc.help.accounts",
            "who has an account, and who is here");
    private static final TextKey HELP_ROOMS = TextKey.of("jsc.cli.msgsvc.help.rooms", "the rooms and who owns them");
    private static final TextKey HELP_PASSWD = TextKey.of("jsc.cli.msgsvc.help.passwd",
            "give an account a new password");
    private static final TextKey HELP_LIST = TextKey.of("jsc.cli.msgsvc.help.list",
            "the conversations this server keeps");
    private static final TextKey HELP_DELETE = TextKey.of("jsc.cli.msgsvc.help.delete", "delete conversation N");
    private static final TextKey HELP_DELETE_ALL = TextKey.of("jsc.cli.msgsvc.help.delete_all",
            "delete every conversation");
    private static final TextKey HELP_STATUS = TextKey.of("jsc.cli.msgsvc.help.status",
            "the service, its disk and its memory");
    private static final TextKey CONVERSATION = TextKey.of("jsc.cli.msgsvc.head.conversation", "CONVERSATION");
    private static final TextKey LINES = TextKey.of("jsc.cli.msgsvc.head.lines", "LINES");
    private static final TextKey SIZE = TextKey.of("jsc.cli.msgsvc.head.size", "SIZE");
    private static final TextKey LAST_SAID = TextKey.of("jsc.cli.msgsvc.head.last_said", "LAST SAID");
    private static final TextKey ADDRESS = TextKey.of("jsc.cli.msgsvc.head.address", "ADDRESS");
    private static final TextKey STATE = TextKey.of("jsc.cli.msgsvc.head.state", "STATE");
    private static final TextKey FRIENDS = TextKey.of("jsc.cli.msgsvc.head.friends", "FRIENDS");
    private static final TextKey LAST_HERE = TextKey.of("jsc.cli.msgsvc.head.last_here", "LAST HERE");
    private static final TextKey ROOM = TextKey.of("jsc.cli.msgsvc.head.room", "ROOM");
    private static final TextKey REACH = TextKey.of("jsc.cli.msgsvc.head.reach", "OPEN TO");
    private static final TextKey PEOPLE = TextKey.of("jsc.cli.msgsvc.head.people", "PEOPLE");
    private static final TextKey OWNER = TextKey.of("jsc.cli.msgsvc.head.owner", "OWNER");
    private static final TextKey NOW = TextKey.of("jsc.cli.msgsvc.now", "now, %s");
    private static final TextKey NEVER = TextKey.of("jsc.cli.msgsvc.never", "never");
    private static final TextKey WANTS = TextKey.of("jsc.cli.msgsvc.wants", "password asked");
    private static final TextKey SAID_AT = TextKey.of("jsc.cli.msgsvc.said_at", "Day %s, %s");
    private static final TextKey NONE_KEPT = TextKey.of("jsc.cli.msgsvc.none_kept",
            "This server keeps no conversations.");
    private static final TextKey NO_ACCOUNTS = TextKey.of("jsc.cli.msgsvc.no_accounts", "Nobody has an account here.");
    private static final TextKey NO_ROOMS = TextKey.of("jsc.cli.msgsvc.no_rooms", "There are no rooms here.");
    private static final TextKey DELETED = TextKey.of("jsc.cli.msgsvc.deleted",
            "Deleted \"%s\": %s lines, %s freed. It leaves every Messenger.");
    private static final TextKey DELETED_ONE = TextKey.of("jsc.cli.msgsvc.deleted_one",
            "Deleted \"%s\": 1 line, %s freed. It leaves every Messenger.");
    private static final TextKey DELETED_ALL = TextKey.of("jsc.cli.msgsvc.deleted_all",
            "Deleted %s conversations: %s lines, %s freed. They leave every Messenger.");
    private static final TextKey NO_SUCH = TextKey.of("jsc.cli.msgsvc.no_such",
            "No conversation %s: msgsvc list numbers them.");
    private static final TextKey NO_ONE = TextKey.of("jsc.cli.msgsvc.no_one",
            "Nobody here has the address %s: msgsvc accounts lists them.");
    private static final TextKey CHANGED = TextKey.of("jsc.cli.msgsvc.changed",
            "%s signs in with the new password from now on.");
    private static final TextKey NOT_HERE = TextKey.of("jsc.cli.msgsvc.not_here",
            "This server runs no Messenger Service.");
    private static final TextKey STATUS_RUNNING = TextKey.of("jsc.cli.msgsvc.status.running",
            "Messenger Service on %s: running");
    private static final TextKey STATUS_STOPPED = TextKey.of("jsc.cli.msgsvc.status.stopped",
            "Messenger Service on %s: stopped");
    private static final TextKey STATUS_ACCOUNTS = TextKey.of("jsc.cli.msgsvc.status.accounts", "Accounts");
    private static final TextKey STATUS_KEPT = TextKey.of("jsc.cli.msgsvc.status.kept", "Conversations");
    private static final TextKey STATUS_DISK = TextKey.of("jsc.cli.msgsvc.status.disk", "On the disk");
    private static final TextKey STATUS_MEMORY = TextKey.of("jsc.cli.msgsvc.status.memory", "In memory");
    private static final TextKey STATUS_OPEN = TextKey.of("jsc.cli.msgsvc.status.open", "Messengers open");
    private static final TextKey STATUS_COUNT = TextKey.of("jsc.cli.msgsvc.status.count", "%s, %s lines");
    private static final TextKey STATUS_HERE = TextKey.of("jsc.cli.msgsvc.status.here", "%s, %s here now");
    /* Where each column of the list begins, the numbers lined up against the end of theirs. */
    private static final int NAME_AT = 3;
    private static final int LINES_AT = 25;
    private static final int LINES_WIDTH = 7;
    private static final int SIZE_WIDTH = 10;
    private static final int SAID_AT_COLUMN = 45;
    /* The same of the accounts and of the rooms, which share theirs. */
    private static final int SECOND_AT = 32;
    private static final int THIRD_AT = 44;
    private static final int FOURTH_AT = 54;
    private static final int HELP_AT = 34;
    private static final long MEGABYTE = 1024L * 1024L;
    private static final String ALL = "--all";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.SOFTWARE;
    }

    @Override
    public Text summary() {
        return SUMMARY.text();
    }

    /** Nothing but the words it takes, which are typed as they are in every language. */
    @Override
    public Text usage() {
        return Text.literal("accounts|rooms|passwd ADDRESS PASSWORD|list|delete N|delete --all|status");
    }

    @Override
    public Offered next(final WordAt at) {
        return at.following("accounts | rooms | passwd <address> <password> | list | delete <number> | delete --all"
                + " | status");
    }

    /** On the server that runs the service, which is the one machine whose disk keeps it all. */
    @Override
    public CommandScope scope() {
        return CommandScope.everywhere().onHost(HostScope.SERVER).fromPackage(SERVICE);
    }

    @Override
    public void run(final CliContext ctx) {
        final IKeptConversations kept = ctx.computer().keptConversations();
        if (kept == null) {
            ctx.out().error(NOT_HERE);
            return;
        }
        switch (ctx.arg(0).toLowerCase(Locale.ROOT)) {
            case "accounts" -> accounts(ctx, kept);
            case "rooms" -> rooms(ctx, kept);
            case "passwd" -> passwd(ctx, kept, ctx.arg(1), ctx.arg(2));
            case "list" -> list(ctx, kept);
            case "delete" -> delete(ctx, kept, ctx.arg(1));
            case "status" -> status(ctx, kept);
            default -> help(ctx);
        }
    }

    private static void accounts(final CliContext ctx, final IKeptConversations kept) {
        final MessengerBook book = kept.book();
        if (book.accounts().isEmpty()) {
            ctx.out().dim(NO_ACCOUNTS);
            return;
        }
        final Set<String> here = book.sessions().people(kept.now());
        ctx.out().line(CliLine.of(CliSpan.of(ADDRESS, CliStyle.HEADER), CliSpan.pad(SECOND_AT),
                CliSpan.of(STATE, CliStyle.HEADER), CliSpan.pad(THIRD_AT), CliSpan.of(FRIENDS, CliStyle.HEADER),
                CliSpan.pad(FOURTH_AT), CliSpan.of(LAST_HERE, CliStyle.HEADER)));
        for (final MessengerAccount account : book.accounts()) {
            final boolean in = here.contains(account.address());
            final Text last = account.asksPassword() ? WANTS.text()
                    : in ? NOW.with(book.sessions().placeOf(account.address(), kept.now()))
                    : account.lastAt() <= 0L ? NEVER.text() : saidAt(kept.clockAt(account.lastAt()));
            ctx.out().line(CliLine.of(CliSpan.plain(MessengerAddress.at(account.address(), kept.domain())),
                    CliSpan.pad(SECOND_AT), CliSpan.of((in ? account.mood() : Mood.OFF).label(), CliStyle.PLAIN),
                    CliSpan.pad(THIRD_AT), CliSpan.plain(String.valueOf(account.friends().size())),
                    CliSpan.pad(FOURTH_AT), CliSpan.plain(last)));
        }
    }

    private static void rooms(final CliContext ctx, final IKeptConversations kept) {
        final MessengerBook book = kept.book();
        if (book.rooms().isEmpty()) {
            ctx.out().dim(NO_ROOMS);
            return;
        }
        ctx.out().line(CliLine.of(CliSpan.of(ROOM, CliStyle.HEADER), CliSpan.pad(SECOND_AT),
                CliSpan.of(REACH, CliStyle.HEADER), CliSpan.pad(THIRD_AT), CliSpan.of(PEOPLE, CliStyle.HEADER),
                CliSpan.pad(FOURTH_AT), CliSpan.of(OWNER, CliStyle.HEADER)));
        for (final MessengerRoom room : book.rooms()) {
            final String owner = room.people().entrySet().stream()
                    .filter(one -> one.getValue() == MessengerRoom.Role.OWNER).map(one -> book.nameAt(one.getKey()))
                    .findFirst().orElse("");
            ctx.out().line(CliLine.of(CliSpan.plain(room.name()), CliSpan.pad(SECOND_AT),
                    CliSpan.of(room.reach().label(), CliStyle.PLAIN), CliSpan.pad(THIRD_AT),
                    CliSpan.plain(String.valueOf(room.people().size())), CliSpan.pad(FOURTH_AT),
                    CliSpan.plain(owner)));
        }
    }

    private static void passwd(final CliContext ctx, final IKeptConversations kept, final String typed,
                               final String password) {
        if (typed.isEmpty() || password.isEmpty()) {
            ctx.out().error(CliTexts.USAGE.with(NAME, Text.literal("passwd ADDRESS PASSWORD")));
            return;
        }
        final MessengerAccount account = kept.book().find(MessengerAddress.bare(typed));
        if (account == null) {
            ctx.out().error(NO_ONE.with(typed));
            return;
        }
        account.lock(MessengerAddress.lock(account.address(), password));
        account.remembered().clear();
        kept.changed();
        ctx.out().ok(CHANGED.with(account.name()));
    }

    private static void list(final CliContext ctx, final IKeptConversations kept) {
        final List<MessengerLog.Conversation> conversations = kept.book().log().conversations();
        if (conversations.isEmpty()) {
            ctx.out().dim(NONE_KEPT);
            return;
        }
        ctx.out().line(CliLine.of(new CliSpan("#", CliStyle.HEADER), CliSpan.pad(NAME_AT),
                CliSpan.of(CONVERSATION, CliStyle.HEADER), CliSpan.pad(LINES_AT + 2),
                CliSpan.of(LINES, CliStyle.HEADER),
                CliSpan.pad(LINES_AT + LINES_WIDTH + SIZE_WIDTH - 4), CliSpan.of(SIZE, CliStyle.HEADER),
                CliSpan.pad(SAID_AT_COLUMN), CliSpan.of(LAST_SAID, CliStyle.HEADER)));
        int number = 1;
        for (final MessengerLog.Conversation conversation : conversations) {
            ctx.out().line(CliLine.of(CliSpan.plain(String.valueOf(number)), CliSpan.pad(NAME_AT),
                    CliSpan.plain(kept.book().nameOf(conversation.room())), CliSpan.pad(LINES_AT),
                    CliSpan.plain(CliText.padLeft(String.valueOf(conversation.lines()), LINES_WIDTH)
                            + CliText.padLeft(size(conversation.bytes()), SIZE_WIDTH)),
                    CliSpan.pad(SAID_AT_COLUMN), CliSpan.plain(saidAt(kept.clockAt(conversation.lastAt())))));
            number++;
        }
    }

    private static void delete(final CliContext ctx, final IKeptConversations kept, final String which) {
        final MessengerLog log = kept.book().log();
        if (ALL.equals(which)) {
            final List<MessengerLog.Conversation> gone = log.deleteAll();
            int lines = 0;
            long bytes = 0L;
            for (final MessengerLog.Conversation conversation : gone) {
                lines += conversation.lines();
                bytes += conversation.bytes();
            }
            kept.changed();
            ctx.out().ok(DELETED_ALL.with(gone.size(), lines, size(bytes)));
            return;
        }
        if (which.isEmpty()) {
            ctx.out().error(CliTexts.USAGE.with(NAME, Text.literal("delete N|delete " + ALL)));
            return;
        }
        final List<MessengerLog.Conversation> conversations = log.conversations();
        final int index = numberOf(which);
        if (index < 1 || index > conversations.size()) {
            ctx.out().error(NO_SUCH.with(which));
            return;
        }
        final MessengerLog.Conversation gone = conversations.get(index - 1);
        final String name = kept.book().nameOf(gone.room());
        log.delete(gone.room());
        kept.changed();
        ctx.out().ok(gone.lines() == 1 ? DELETED_ONE.with(name, size(gone.bytes()))
                : DELETED.with(name, gone.lines(), size(gone.bytes())));
    }

    private static void status(final CliContext ctx, final IKeptConversations kept) {
        final MessengerBook book = kept.book();
        final MessengerSessions sessions = book.sessions();
        ctx.out().line((kept.running() ? STATUS_RUNNING : STATUS_STOPPED).with(kept.host()));
        ctx.out().row(STATUS_ACCOUNTS.text(), STATUS_HERE.with(book.accounts().size(),
                sessions.people(kept.now()).size()));
        ctx.out().row(STATUS_KEPT.text(), STATUS_COUNT.with(book.log().conversations().size(), book.log().size()));
        ctx.out().row(STATUS_DISK, size(book.bytes()));
        ctx.out().row(STATUS_MEMORY, size(sessions.ramMb(kept.now()) * MEGABYTE));
        ctx.out().row(STATUS_OPEN, String.valueOf(sessions.here(kept.now()).size()));
    }

    private static void help(final CliContext ctx) {
        helpLine(ctx, NAME + " accounts", HELP_ACCOUNTS);
        helpLine(ctx, NAME + " rooms", HELP_ROOMS);
        helpLine(ctx, NAME + " passwd ADDRESS PASSWORD", HELP_PASSWD);
        helpLine(ctx, NAME + " list", HELP_LIST);
        helpLine(ctx, NAME + " delete N", HELP_DELETE);
        helpLine(ctx, NAME + " delete " + ALL, HELP_DELETE_ALL);
        helpLine(ctx, NAME + " status", HELP_STATUS);
    }

    private static void helpLine(final CliContext ctx, final String typed, final TextKey what) {
        ctx.out().line(CliLine.of(CliSpan.plain(typed), CliSpan.pad(HELP_AT), CliSpan.of(what, CliStyle.PLAIN)));
    }

    /* A moment by the world's clock. */
    private static Text saidAt(final long clock) {
        return SAID_AT.with(GameCalendar.day(clock), String.format(Locale.ROOT, "%02d:%02d",
                GameCalendar.hourOf(clock), GameCalendar.minuteOf(clock)));
    }

    private static String size(final long bytes) {
        return MessengerLog.sizeText(bytes);
    }

    private static int numberOf(final String typed) {
        try {
            return Integer.parseInt(typed.trim());
        } catch (final NumberFormatException notANumber) {
            return -1;
        }
    }
}
