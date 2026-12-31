/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

/**
 * Makes one machine of its .nix files: {@code configuration.nix} and those it imports are read, every option is
 * looked up, each value held against what the option takes, and what two things cannot both have is found out. The
 * first thing wrong ends it, and then nothing of the configuration is made: a machine is what its files say, or it
 * stays what it was.
 */
@TextHolder
public final class NixEvaluator {

    private final NixOptions options;
    private final Function<String, String> files;
    private final String account;
    private final Map<String, NixSetting> set = new LinkedHashMap<>();
    private final Set<String> read = new LinkedHashSet<>();
    private final Set<String> idle = new LinkedHashSet<>();
    private final Map<Integer, NixFault.Other> ports = new LinkedHashMap<>();

    /** The file a machine is declared in. */
    public static final String MAIN = "configuration.nix";
    private static final String HARBORER = "harborer";
    private static final int MOST_PORT = 65_535;
    /* What a machine may be called: a letter or a digit, then up to fourteen more of those or hyphens. */
    private static final String A_NAME = "[A-Za-z0-9][A-Za-z0-9-]{0,14}";
    private static final String DATABASE_NAME = "[A-Za-z_][A-Za-z0-9_]{0,31}";

    private static final TextKey NO_OPTION = TextKey.of("jsc.nix.no_option", "The option `%s' does not exist.");
    private static final TextKey WRONG_KIND =
            TextKey.of("jsc.nix.wrong_kind", "A definition for option `%s' is not of type `%s'.");
    private static final TextKey NO_FILE = TextKey.of("jsc.nix.no_file", "path '/etc/nixos/%s' does not exist");
    private static final TextKey NO_PACKAGE = TextKey.of("jsc.nix.no_package", "undefined variable '%s'");
    private static final TextKey CONFLICT =
            TextKey.of("jsc.nix.conflict", "The option `%s' has conflicting definition values:");
    private static final TextKey PORT_TWICE =
            TextKey.of("jsc.nix.port_twice", "the port %s is asked for twice, and one thing can have it:");
    private static final TextKey NO_VALUE = TextKey.of("jsc.nix.no_value",
            "The option `%s' was accessed but has no value defined.");
    private static final TextKey ONE_ACCOUNT =
            TextKey.of("jsc.nix.one_account", "The user `%s' is nobody here: this computer has one account, %s.");
    private static final TextKey A_HOST_NAME =
            TextKey.of("jsc.nix.a_host_name", "a name of letters, digits and hyphens");
    private static final TextKey A_DATABASE_NAME = TextKey.of("jsc.nix.a_database_name", "list of database names");
    private static final TextKey PORT_PAIRS =
            TextKey.of("jsc.nix.port_pairs", "list of ports, each as \"80\" or \"80:8080\"");

    private NixEvaluator(final NixOptions options, final Function<String, String> files, final String account) {
        this.options = options;
        this.files = files;
        this.account = account;
    }

    /** What came of a configuration: the machine it makes, or what is wrong with it. */
    public record Result(@Nullable NixConfig config, @Nullable NixFault fault) {
    }

    /**
     * Reads a machine's configuration whole.
     *
     * @param files   what each file of {@code /etc/nixos} says by its name, null for one that is not there
     * @param account the name of the machine's one account
     */
    public static Result evaluate(final NixOptions options, final Function<String, String> files,
                                  final String account) {
        final NixEvaluator evaluator = new NixEvaluator(options, files, account);
        try {
            evaluator.file(MAIN, new NixSpot(MAIN, 1, 1, 1));
            return new Result(evaluator.config(), null);
        } catch (final Wrong wrong) {
            return new Result(null, wrong.fault);
        }
    }

    /* Reads one file and the ones it imports; what two files both set is joined where it is a list. */
    private void file(final String name, final NixSpot asked) {
        if (!this.read.add(name)) {
            return;
        }
        final String text = this.files.apply(name);
        if (text == null) {
            throw new Wrong(new NixFault(NO_FILE.with(name), asked));
        }
        final NixFile file = NixReader.read(name, text);
        if (file.fault() != null) {
            throw new Wrong(file.fault());
        }
        for (final NixSetting setting : file.settings()) {
            this.setting(setting, file);
        }
        for (final NixSetting setting : file.settings()) {
            if (setting.option().equals(NixOptions.IMPORTS)) {
                for (final INixValue.Item item : this.list(setting)) {
                    if (!(item.value() instanceof INixValue.File path)) {
                        throw this.wrongKind(setting, NixOptions.Kind.FILE_LIST.shown());
                    }
                    this.file(path.path().replaceFirst("^(\\./|/etc/nixos/)", ""), item.at());
                }
            }
        }
    }

    private void setting(final NixSetting setting, final NixFile file) {
        final NixOptions.Option option = this.options.find(setting.option());
        if (option == null) {
            // A set with nothing in it asks for nothing, whatever it was the beginning of.
            if (setting.value() instanceof INixValue.Nothing) {
                return;
            }
            final String unknown = this.options.unknownPart(setting.option());
            final NixSpot at = file.nameOf(unknown, setting);
            throw new Wrong(new NixFault(NO_OPTION.with(unknown), at.length() > unknown.length()
                    ? at.first(unknown.length()) : at, this.options.meant(unknown)));
        }
        this.check(setting, option.kind());
        if (option.weight() == NixOptions.Weight.SETS_NOTHING) {
            this.idle.add(setting.option());
        }
        final NixSetting before = this.set.get(setting.option());
        if (before == null) {
            this.set.put(setting.option(), setting);
        } else if (before.value() instanceof INixValue.Items one && setting.value() instanceof INixValue.Items two) {
            final List<INixValue.Item> both = new ArrayList<>(one.items());
            both.addAll(two.items());
            this.set.put(setting.option(), new NixSetting(setting.option(), new INixValue.Items(both), before.at(),
                    before.given()));
        } else if (!before.value().equals(setting.value())) {
            throw new Wrong(new NixFault(CONFLICT.with(setting.option()), setting.at(), List.of(),
                    List.of(new NixFault.Other(setting.option(), before.at()),
                            new NixFault.Other(setting.option(), setting.at()))));
        }
    }

    /* Whether what an option is given is what it takes. */
    private void check(final NixSetting setting, final NixOptions.Kind kind) {
        final INixValue value = setting.value();
        final boolean good = switch (kind) {
            case FLAG -> value instanceof INixValue.Flag;
            case WORDS -> value instanceof INixValue.Words
                    // A person's shell is a package, and it is as idle as the rest of them.
                    || value instanceof INixValue.Named && setting.option().startsWith(NixOptions.USERS);
            case NUMBER -> value instanceof INixValue.Whole;
            case PORT_LIST -> value instanceof INixValue.Items list && list.items().stream().allMatch(item ->
                    item.value() instanceof INixValue.Whole port && port.number() > 0 && port.number() <= MOST_PORT);
            case WORD_LIST -> value instanceof INixValue.Items list
                    && list.items().stream().allMatch(item -> item.value() instanceof INixValue.Words);
            case PACKAGE_LIST -> value instanceof INixValue.Items list
                    && list.items().stream().allMatch(item -> item.value() instanceof INixValue.Named);
            case FILE_LIST -> value instanceof INixValue.Items;
            case ANYTHING -> true;
        };
        if (!good) {
            throw this.wrongKind(setting, kind.shown());
        }
    }

    private NixConfig config() {
        final String name = this.words(NixOptions.HOST_NAME);
        if (!name.isEmpty() && !name.matches(A_NAME)) {
            throw this.wrongKind(this.set.get(NixOptions.HOST_NAME), A_HOST_NAME.text());
        }
        final List<INixShelf.Entry> desktops = new ArrayList<>();
        for (final INixShelf.Entry desktop : this.options.shelf().desktops()) {
            if (this.on(NixOptions.DESKTOP + desktop.name() + NixOptions.ENABLE)
                    || this.on(NixOptions.OLD_DESKTOP + desktop.name() + NixOptions.ENABLE)) {
                desktops.add(desktop);
            }
        }
        final List<NixConfig.Service> services = this.services();
        final List<NixConfig.Person> people = new ArrayList<>();
        final Map<String, INixShelf.Entry> programs = new LinkedHashMap<>();
        this.packages(NixOptions.PACKAGES, programs);
        for (final Map.Entry<String, NixSetting> each : this.set.entrySet()) {
            this.somebody(each.getKey(), each.getValue(), people, programs);
            if (each.getKey().startsWith(NixOptions.PROGRAMS) && each.getKey().endsWith(NixOptions.ENABLE)
                    && !this.idle.contains(each.getKey()) && this.on(each.getKey())) {
                final INixShelf.Entry program = this.options.shelf().program(
                        NixOptions.named(each.getKey(), NixOptions.PROGRAMS, NixOptions.ENABLE));
                programs.putIfAbsent(program.id(), program);
            }
        }
        final NixSetting firewall = this.set.get(NixOptions.FIREWALL);
        final List<Integer> tcp = this.ports(NixOptions.TCP_PORTS);
        final List<Integer> udp = this.ports(NixOptions.UDP_PORTS);
        final Boolean on = firewall != null ? Boolean.valueOf(this.on(NixOptions.FIREWALL))
                : tcp.isEmpty() && udp.isEmpty() ? null : Boolean.TRUE;
        return new NixConfig(name, desktops, services, this.on(NixOptions.SSH), this.on(NixOptions.CRON), on, tcp, udp,
                people, List.copyOf(programs.values()), List.copyOf(this.idle), this.set.size());
    }

    private List<NixConfig.Service> services() {
        final List<NixConfig.Service> out = new ArrayList<>();
        for (final INixShelf.Entry service : this.options.shelf().services()) {
            final String option = NixOptions.SERVICES + service.name();
            final List<NixConfig.Container> containers =
                    service.name().equals(HARBORER) ? this.containers() : List.of();
            if (!this.on(option + NixOptions.ENABLE)) {
                continue;
            }
            if (service.port() > 0) {
                this.takes(service.port(), option, this.set.get(option + NixOptions.ENABLE).at());
            }
            for (final NixConfig.Container container : containers) {
                this.takesPorts(container);
            }
            final List<String> databases = service.engine() ? this.wordList(option + NixOptions.DATABASES) : List.of();
            if (!databases.stream().allMatch(name -> name.matches(DATABASE_NAME))) {
                throw this.wrongKind(this.set.get(option + NixOptions.DATABASES), A_DATABASE_NAME.text());
            }
            out.add(new NixConfig.Service(service, databases, containers));
        }
        return out;
    }

    private List<NixConfig.Container> containers() {
        final Map<String, NixSetting> names = new LinkedHashMap<>();
        for (final Map.Entry<String, NixSetting> each : this.set.entrySet()) {
            for (final String end : List.of(NixOptions.IMAGE, NixOptions.PORTS)) {
                if (each.getKey().startsWith(NixOptions.CONTAINERS) && each.getKey().endsWith(end)) {
                    names.putIfAbsent(NixOptions.named(each.getKey(), NixOptions.CONTAINERS, end), each.getValue());
                }
            }
        }
        final List<NixConfig.Container> out = new ArrayList<>();
        names.forEach((name, first) -> {
            final String image = this.words(NixOptions.CONTAINERS + name + NixOptions.IMAGE);
            if (image.isEmpty()) {
                throw new Wrong(new NixFault(NO_VALUE.with(NixOptions.CONTAINERS + name + NixOptions.IMAGE),
                        first.at()));
            }
            final String ports = NixOptions.CONTAINERS + name + NixOptions.PORTS;
            final List<String> pairs = this.wordList(ports);
            if (!pairs.stream().allMatch(pair -> pair.matches("[0-9]{1,5}(:[0-9]{1,5})?"))) {
                throw this.wrongKind(this.set.get(ports), PORT_PAIRS.text());
            }
            out.add(new NixConfig.Container(name, image, pairs));
        });
        return out;
    }

    private void takesPorts(final NixConfig.Container container) {
        final String option = NixOptions.CONTAINERS + container.name();
        for (final String pair : container.ports()) {
            this.takes(Integer.parseInt(pair.split(":")[0]), option, this.set.get(option + NixOptions.PORTS).at());
        }
    }

    /* One thing alone listens at a port; the second to ask for it is where the configuration cannot be. */
    private void takes(final int port, final String who, final NixSpot at) {
        final NixFault.Other me = new NixFault.Other(who, at);
        final NixFault.Other other = this.ports.putIfAbsent(port, me);
        if (other != null) {
            // Told in the order they are written, whichever was looked at first.
            final boolean after = other.at().file().equals(at.file()) && other.at().line() > at.line();
            throw new Wrong(new NixFault(PORT_TWICE.with(port), at, List.of(),
                    after ? List.of(me, other) : List.of(other, me)));
        }
    }

    private void somebody(final String option, final NixSetting setting, final List<NixConfig.Person> people,
                          final Map<String, INixShelf.Entry> programs) {
        if (!option.startsWith(NixOptions.USERS)) {
            return;
        }
        final int dot = option.indexOf('.', NixOptions.USERS.length());
        final String name = dot < 0 ? "" : option.substring(NixOptions.USERS.length(), dot);
        if (!name.equals(this.account)) {
            throw new Wrong(new NixFault(ONE_ACCOUNT.with(name, this.account), setting.at()));
        }
        if (option.endsWith(NixOptions.THEIR_PACKAGES)) {
            this.packages(option, programs);
        }
        final String of = NixOptions.USERS + name;
        if (people.isEmpty() && this.on(of + NixOptions.NORMAL_USER)) {
            people.add(new NixConfig.Person(name, this.wordList(of + NixOptions.GROUPS)));
        }
    }

    private void packages(final String option, final Map<String, INixShelf.Entry> into) {
        final NixSetting setting = this.set.get(option);
        if (setting == null) {
            return;
        }
        for (final INixValue.Item item : this.list(setting)) {
            final String name = ((INixValue.Named) item.value()).name();
            final INixShelf.Entry program = this.options.shelf().program(name);
            if (program == null) {
                throw new Wrong(new NixFault(NO_PACKAGE.with(name), item.at(), this.options.programsLike(name)));
            }
            into.putIfAbsent(program.id(), program);
        }
    }

    private boolean on(final String option) {
        final NixSetting setting = this.set.get(option);
        return setting != null && setting.value() instanceof INixValue.Flag flag && flag.on();
    }

    private String words(final String option) {
        final NixSetting setting = this.set.get(option);
        return setting != null && setting.value() instanceof INixValue.Words words ? words.text().strip() : "";
    }

    private List<String> wordList(final String option) {
        final NixSetting setting = this.set.get(option);
        final List<String> out = new ArrayList<>();
        if (setting != null) {
            this.list(setting).forEach(item -> out.add(((INixValue.Words) item.value()).text()));
        }
        return out;
    }

    private List<Integer> ports(final String option) {
        final NixSetting setting = this.set.get(option);
        return setting == null ? List.of() : this.list(setting).stream()
                .map(item -> (int) ((INixValue.Whole) item.value()).number()).distinct().sorted().toList();
    }

    private List<INixValue.Item> list(final NixSetting setting) {
        return setting.value() instanceof INixValue.Items list ? list.items() : List.of();
    }

    private Wrong wrongKind(final NixSetting setting, final Object kind) {
        final Text wants = kind instanceof Text text ? text : Text.literal(String.valueOf(kind));
        return new Wrong(new NixFault(WRONG_KIND.with(setting.option(), wants), setting.given()));
    }

    /* Ends the evaluation at the first thing wrong; it is caught by the one that began it. */
    private static final class Wrong extends RuntimeException {

        private static final long serialVersionUID = 1L;

        private final transient NixFault fault;

        Wrong(final NixFault fault) {
            super(null, null, false, false);
            this.fault = fault;
        }
    }
}
