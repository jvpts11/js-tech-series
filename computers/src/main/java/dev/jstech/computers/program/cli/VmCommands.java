/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.Hypervisor;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The hypervisors' own commands (computers/docs/design/virtual-machines.md): PK-UX's Integrity VM
 * ({@code hpvmstatus}, {@code hpvmcreate}, {@code hpvmstart}, {@code hpvmstop}, {@code hpvmmodify}, {@code hpvmremove},
 * {@code hpvmconsole}), the SPARC T's Logical Domains ({@code ldm}) and Linux's KVM ({@code virsh},
 * {@code virt-install}). Each asks the same work of the server through {@link ICliVirtual}, so a guest made at one
 * prompt is the one the manager shows.
 */
@TextHolder
final class VmCommands {

    private static final TextKey HPVMSTATUS_SUMMARY = TextKey.of("jsc.cli.vm.hpvmstatus.summary",
            "the virtual machines and what the host keeps and gives");
    private static final TextKey HPVM_ABOUT = TextKey.of("jsc.cli.vm.hpvm.about",
            "Integrity VM splits a PK-UX server into virtual machines. Each guest is given its cores and memory while"
                    + " it runs, and nobody else has them; the host keeps a core and 1.5 GB, and each guest pays 8"
                    + " percent of its processors to run.");
    private static final TextKey HPVMCREATE_SUMMARY = TextKey.of("jsc.cli.vm.hpvmcreate.summary",
            "make a virtual machine");
    private static final TextKey HPVMCREATE_USAGE = TextKey.of("jsc.cli.vm.hpvmcreate.usage",
            "-P <name> [-O <system>] [-c <cores>] [-r <memory>]");
    private static final TextKey HPVMSTART_SUMMARY = TextKey.of("jsc.cli.vm.hpvmstart.summary",
            "start a virtual machine");
    private static final TextKey HPVMSTOP_SUMMARY = TextKey.of("jsc.cli.vm.hpvmstop.summary",
            "stop a virtual machine");
    private static final TextKey HPVMREMOVE_SUMMARY = TextKey.of("jsc.cli.vm.hpvmremove.summary",
            "remove a stopped virtual machine");
    private static final TextKey HPVMMODIFY_SUMMARY = TextKey.of("jsc.cli.vm.hpvmmodify.summary",
            "change a stopped virtual machine's cores and memory");
    private static final TextKey HPVMMODIFY_USAGE = TextKey.of("jsc.cli.vm.hpvmmodify.usage",
            "-P <name> [-c <cores>] [-r <memory>]");
    private static final TextKey HPVMCONSOLE_SUMMARY = TextKey.of("jsc.cli.vm.hpvmconsole.summary",
            "a guest's console, in a window");
    private static final TextKey GUEST_USAGE = TextKey.of("jsc.cli.vm.guest_usage", "-P <name>");
    private static final TextKey LDM_SUMMARY = TextKey.of("jsc.cli.vm.ldm.summary",
            "the server's logical domains");
    private static final TextKey LDM_USAGE = TextKey.of("jsc.cli.vm.ldm.usage",
            "list | add-domain <name> | set-vcpu <n> <name> | set-memory <size> <name> | bind <name> | start <name>"
                    + " | stop <name> | remove-domain <name> | list-devices -a cpu");
    private static final TextKey LDM_ABOUT = TextKey.of("jsc.cli.vm.ldm.about",
            "Logical Domains splits a SPARC T server into logical servers, each with its own threads, memory and"
                    + " system. The control domain, primary, keeps an eighth of the threads and 4 GB; the firmware does"
                    + " the splitting, so a domain pays almost nothing to run.");
    private static final TextKey LDM_FREE = TextKey.of("jsc.cli.vm.ldm.free",
            "Free: %s of %s threads. The control domain keeps %s and %sG.");
    private static final TextKey VIRSH_SUMMARY = TextKey.of("jsc.cli.vm.virsh.summary", "the KVM guests");
    private static final TextKey VIRSH_USAGE = TextKey.of("jsc.cli.vm.virsh.usage",
            "list [--all] | start <name> | shutdown <name> | undefine <name> | setvcpus <name> <n> --config"
                    + " | setmem <name> <size> --config | console <name>");
    private static final TextKey VIRSH_ABOUT = TextKey.of("jsc.cli.vm.virsh.about",
            "KVM runs each guest as a QEMU process on the Linux host. The host keeps a core and 1 GB, and each guest"
                    + " pays 6 percent of its processors to run.");
    private static final TextKey VIRT_INSTALL_SUMMARY = TextKey.of("jsc.cli.vm.virt_install.summary",
            "make a KVM guest");
    private static final TextKey VIRT_INSTALL_USAGE = TextKey.of("jsc.cli.vm.virt_install.usage",
            "--name <name> [--vcpus <n>] [--memory <MB>] [--os-variant <system>]");
    private static final TextKey VIRSH_EXAMPLE = TextKey.of("jsc.cli.vm.virsh.example",
            "every guest, the ones shut off too");
    private static final TextKey VIRT_INSTALL_EXAMPLE = TextKey.of("jsc.cli.vm.virt_install.example",
            "a Debian guest named web, with a core and 1 GB");
    private static final TextKey HOST_LINE = TextKey.of("jsc.cli.vm.host_line",
            "Host: %s cores, %s MB.  The host keeps %s cores and %s MB.");
    private static final TextKey GIVEN_LINE = TextKey.of("jsc.cli.vm.given_line",
            "Given to guests: %s cores, %s MB (each guest pays %s %% to run).");
    private static final TextKey FREE_LINE = TextKey.of("jsc.cli.vm.free_line", "Free for guests: %s cores, %s MB.");
    private static final TextKey CONSOLE_OPENED = TextKey.of("jsc.cli.vm.console_opened",
            "The console of %s opens in a window. Ctrl-B gives the keyboard back.");
    private static final TextKey USAGE = TextKey.of("jsc.cli.vm.usage", "usage: %s %s");
    private static final TextKey BAD_SIZE = TextKey.of("jsc.cli.vm.bad_size", "%s: not a size or a count: %s");
    /* What a new guest is given when the line names nothing. */
    private static final int DEFAULT_VCPUS = 1;
    private static final int DEFAULT_MB = 2_048;
    private static final int MB_PER_GB = 1_024;
    /** The program a guest's console opens in. */
    static final String CONSOLE_PROGRAM = "vm_console";

    private VmCommands() {
    }

    /** The commands, in the order help lists them. */
    static List<ICliCommand> all() {
        return List.of(new HpvmStatus(), new Hpvm("hpvmcreate", HPVMCREATE_SUMMARY, HPVMCREATE_USAGE,
                ICliVirtual.VmVerb.CREATE), new Hpvm("hpvmstart", HPVMSTART_SUMMARY, GUEST_USAGE,
                ICliVirtual.VmVerb.START), new Hpvm("hpvmstop", HPVMSTOP_SUMMARY, GUEST_USAGE,
                ICliVirtual.VmVerb.STOP), new Hpvm("hpvmremove", HPVMREMOVE_SUMMARY, GUEST_USAGE,
                ICliVirtual.VmVerb.REMOVE), new Hpvm("hpvmmodify", HPVMMODIFY_SUMMARY, HPVMMODIFY_USAGE,
                ICliVirtual.VmVerb.RESIZE), new HpvmConsole(), new Ldm(), new Virsh(), new VirtInstall());
    }

    /** A size as the hypervisors take it: "4G", "2048M", or megabytes bare; -1 for one that is none. */
    static int megabytes(final String typed) {
        final String t = typed.trim().toUpperCase(Locale.ROOT);
        try {
            if (t.endsWith("G") || t.endsWith("GB")) {
                return Math.multiplyExact(Integer.parseInt(t.replace("GB", "").replace("G", "")), MB_PER_GB);
            }
            return Integer.parseInt(t.replace("MB", "").replace("M", ""));
        } catch (final NumberFormatException | ArithmeticException e) {
            // Words, or more gigabytes than a size holds, are no size: never a small one wrapped round.
            return -1;
        }
    }

    /*
     * A count or a size typed to {@code command}, its fallback when none was, -1 after printing why it is none: a word
     * that is no size is never taken for the smallest one.
     */
    private static int sizeOr(final CliContext ctx, final String command, final String typed, final int fallback,
                              final boolean memory) {
        if (typed.isEmpty()) {
            return fallback;
        }
        final int value = memory ? megabytes(typed) : megabytes(typed + "M");
        if (value <= 0) {
            ctx.out().error(BAD_SIZE.with(command, typed));
            return -1;
        }
        return value;
    }

    /* Gives the guest {@code guest} the processors and the memory a line asked for, once both read as such. */
    private static void resize(final CliContext ctx, final String guest, final int cores, final int mb) {
        if (cores > 0 && mb > 0) {
            report(ctx, ctx.computer().virtual(ICliVirtual.VmVerb.RESIZE, guest, "", cores, mb));
        }
    }

    /* The value after {@code flag} on the line, or {@code fallback}. */
    private static String option(final List<String> args, final String flag, final String fallback) {
        final int at = args.indexOf(flag);
        return at >= 0 && at + 1 < args.size() ? args.get(at + 1) : fallback;
    }

    /* A guest's memory as the lists show it: whole gigabytes as "4 GB", the rest in megabytes. */
    private static String memory(final int mb) {
        return mb % MB_PER_GB == 0 ? mb / MB_PER_GB + " GB" : mb + " MB";
    }

    /* The view, or the refusal printed when there is none. */
    private static ICliVirtual.VmView view(final CliContext ctx) {
        final ICliVirtual.VmView view = ctx.computer().virtualMachines();
        if (view == null) {
            ctx.out().error(ICliVirtual.VirtualWords.NONE.text());
        }
        return view;
    }

    /* The guests there are, by name, for a word that names one. */
    private static Offered guests(final WordAt at) {
        final ICliVirtual.VmView view = at.computer().virtualMachines();
        return view == null ? Offered.NOTHING
                : Offered.words(view.guests().stream().map(row -> row.guest().name()).toList());
    }

    /* Prints what a verb came to. */
    private static void report(final CliContext ctx, final ICliComputer.OpResult done) {
        if (done.ok()) {
            ctx.out().line(done.message());
        } else {
            ctx.out().error(done.message());
        }
    }

    /** hpvmstatus: the guests, and with -s what the host keeps and gives. */
    static final class HpvmStatus implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.PK_UX);
        }

        @Override public String name() {
            return "hpvmstatus";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return HPVMSTATUS_SUMMARY.text();
        }

        @Override public List<Text> description() {
            return List.of(HPVM_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliVirtual.VmView view = view(ctx);
            if (view == null) {
                return;
            }
            if (ctx.args().contains("-s")) {
                int givenCores = 0;
                int givenMb = 0;
                for (final ICliVirtual.GuestRow row : view.guests()) {
                    if (row.guest().running()) {
                        givenCores += row.guest().vcpus();
                        givenMb += row.guest().memoryMb();
                    }
                }
                ctx.out().line(HOST_LINE.with(view.hostCores(), view.hostMb(), view.keptCores(), view.keptMb()));
                ctx.out().line(GIVEN_LINE.with(givenCores, givenMb, view.overheadPercent()));
                ctx.out().line(FREE_LINE.with(view.freeCores(), view.freeMb()));
                return;
            }
            ctx.out().line("[Virtual Machines]");
            ctx.out().line("Virtual Machine Name VM #  OS Type State     #VCPUs #Devs #Nets Memory");
            ctx.out().line("==================== ===== ======= ========= ====== ===== ===== =======");
            for (final ICliVirtual.GuestRow row : view.guests()) {
                final GuestVm g = row.guest();
                ctx.out().line(String.format(Locale.ROOT, "%-20s %5d %-7s %-9s %6d %5d %5d %7s", g.name(),
                        g.number(), row.osType(), g.running() ? "On (OS)" : "Off", g.vcpus(), 2, 1,
                        memory(g.memoryMb())));
            }
        }
    }

    /** One Integrity VM verb on a guest named with -P. */
    static final class Hpvm implements ICliCommand {

        private final String name;
        private final TextKey summary;
        private final TextKey usage;
        private final ICliVirtual.VmVerb verb;

        Hpvm(final String name, final TextKey summary, final TextKey usage, final ICliVirtual.VmVerb verb) {
            this.name = name;
            this.summary = summary;
            this.usage = usage;
            this.verb = verb;
        }

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.PK_UX);
        }

        @Override public String name() {
            return name;
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return summary.text();
        }

        @Override public Text usage() {
            return usage.text();
        }

        /* A new guest's name is the player's to make up; every other verb names one there is. */
        @Override public Offered next(final WordAt at) {
            return at.following(usage.text().english(), options(), Map.of("name",
                    verb == ICliVirtual.VmVerb.CREATE ? there -> Offered.NOTHING : VmCommands::guests));
        }

        @Override public List<Text> description() {
            return List.of(HPVM_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = ctx.args();
            final String guest = option(args, "-P", "");
            if (guest.isEmpty()) {
                ctx.out().error(USAGE.with(name, usage.text()));
                return;
            }
            final ICliVirtual.VmView view = ctx.computer().virtualMachines();
            GuestVm known = null;
            if (view != null) {
                for (final ICliVirtual.GuestRow row : view.guests()) {
                    if (row.guest().name().equals(guest)) {
                        known = row.guest();
                    }
                }
            }
            final int cores = sizeOr(ctx, name, option(args, "-c", ""), known == null ? DEFAULT_VCPUS : known.vcpus(),
                    false);
            final int mb = sizeOr(ctx, name, option(args, "-r", ""), known == null ? DEFAULT_MB : known.memoryMb(),
                    true);
            if (cores < 0 || mb < 0) {
                return;
            }
            report(ctx, ctx.computer().virtual(verb, guest, option(args, "-O", ""), cores, mb));
        }
    }

    /** hpvmconsole: a guest's console in a window of the host's desktop. */
    static final class HpvmConsole implements ICliCommand, CliShell.IOpensWindow {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.PK_UX);
        }

        @Override public String name() {
            return "hpvmconsole";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return HPVMCONSOLE_SUMMARY.text();
        }

        @Override public Text usage() {
            return GUEST_USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("-P <guest>", Map.of("guest", VmCommands::guests));
        }

        @Override public void run(final CliContext ctx) {
            final String guest = option(ctx.args(), "-P", "");
            if (guest.isEmpty()) {
                ctx.out().error(USAGE.with(name(), GUEST_USAGE.text()));
            } else if (known(ctx.computer(), guest)) {
                ctx.out().line(CONSOLE_OPENED.with(guest));
            } else {
                ctx.out().error(ICliVirtual.VirtualWords.NO_SUCH.with(guest));
            }
        }

        @Override public String programOf(final ICliComputer computer) {
            return null;
        }

        @Override public String programOf(final ICliComputer computer, final List<String> args) {
            final String guest = option(args, "-P", "");
            return known(computer, guest) ? CONSOLE_PROGRAM + "/" + guest : null;
        }
    }

    /** ldm: the SPARC T's logical domains, one subcommand at a time. */
    static final class Ldm implements ICliCommand {

        /* Each subcommand's verb on the domain named last. */
        private static final Map<String, ICliVirtual.VmVerb> VERBS = Map.of("add-domain", ICliVirtual.VmVerb.CREATE,
                "start", ICliVirtual.VmVerb.START, "start-domain", ICliVirtual.VmVerb.START,
                "stop", ICliVirtual.VmVerb.STOP, "stop-domain", ICliVirtual.VmVerb.STOP,
                "remove-domain", ICliVirtual.VmVerb.REMOVE, "rm-dom", ICliVirtual.VmVerb.REMOVE);

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.SOLARIX);
        }

        /* Only a SPARC T's firmware splits it into domains: Solarix on any other machine has no ldm. */
        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && computer.hypervisor() == Hypervisor.LOGICAL_DOMAINS;
        }

        @Override public String name() {
            return "ldm";
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return LDM_SUMMARY.text();
        }

        @Override public Text usage() {
            return LDM_USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following("list | add-domain <new> | set-vcpu <n> <guest> | set-memory <size> <guest> | bind"
                    + " <guest> | start <guest> | stop <guest> | remove-domain <guest> | list-devices -a cpu",
                    Map.of("guest", VmCommands::guests));
        }

        @Override public List<Text> description() {
            return List.of(LDM_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliVirtual.VmView view = view(ctx);
            if (view == null) {
                return;
            }
            final List<String> args = ctx.args();
            final String sub = args.isEmpty() ? "list" : args.getFirst();
            if (sub.equals("list") || sub.equals("ls")) {
                list(ctx, view);
                return;
            }
            if (sub.equals("list-devices")) {
                ctx.out().line(LDM_FREE.with(view.freeCores(), view.hostCores(), view.keptCores(),
                        view.keptMb() / MB_PER_GB));
                return;
            }
            if (sub.equals("bind") || sub.equals("bind-domain")) {
                return;
            }
            final String domain = args.size() > 1 ? args.getLast() : "";
            if (domain.isEmpty()) {
                ctx.out().error(USAGE.with(name(), LDM_USAGE.text()));
                return;
            }
            final GuestVm known = find(view, domain);
            final int cores = known == null ? DEFAULT_VCPUS : known.vcpus();
            final int mb = known == null ? DEFAULT_MB : known.memoryMb();
            // A domain is born with a thread and some memory of its own, so what is added first is what it is to have.
            if ((sub.equals("set-vcpu") || sub.equals("add-vcpu")) && args.size() > 2) {
                resize(ctx, domain, sizeOr(ctx, name(), args.get(1), cores, false), mb);
            } else if ((sub.equals("set-memory") || sub.equals("add-memory")) && args.size() > 2) {
                resize(ctx, domain, cores, sizeOr(ctx, name(), args.get(1), mb, true));
            } else if (VERBS.containsKey(sub)) {
                report(ctx, ctx.computer().virtual(VERBS.get(sub), domain, "", cores, mb));
            } else {
                ctx.out().error(USAGE.with(name(), LDM_USAGE.text()));
            }
        }

        private static void list(final CliContext ctx, final ICliVirtual.VmView view) {
            ctx.out().line("NAME        STATE    FLAGS   CONS  VCPU  MEMORY  UTIL  UPTIME");
            ctx.out().line(String.format(Locale.ROOT, "%-11s %-8s %-7s %-5s %4d  %5dG  %4s  %s", "primary", "active",
                    "-n-cv-", "UART", view.keptCores(), view.keptMb() / MB_PER_GB, "2.1%", "-"));
            int console = 5_000;
            for (final ICliVirtual.GuestRow row : view.guests()) {
                final GuestVm g = row.guest();
                ctx.out().line(String.format(Locale.ROOT, "%-11s %-8s %-7s %-5s %4d  %6s  %4s", g.name(),
                        g.running() ? "active" : "inactive", g.running() ? "-n----" : "------",
                        g.running() ? String.valueOf(console) : "", g.vcpus(), memory(g.memoryMb()).replace(" GB", "G")
                                .replace(" MB", "M"), g.running() ? "-" : ""));
                console++;
            }
        }
    }

    /** virsh: the KVM guests, one subcommand at a time. */
    static final class Virsh implements ICliCommand, CliShell.IOpensWindow {

        private static final Map<String, ICliVirtual.VmVerb> VERBS = Map.of("start", ICliVirtual.VmVerb.START,
                "shutdown", ICliVirtual.VmVerb.STOP, "destroy", ICliVirtual.VmVerb.STOP,
                "undefine", ICliVirtual.VmVerb.REMOVE);

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        /* KVM needs the processors' virtualisation: Linux on an older machine has no libvirt to ask. */
        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && computer.hypervisor() == Hypervisor.KVM;
        }

        @Override public String name() {
            return "virsh";
        }

        @Override public List<Example> examples() {
            return List.of(new Example("virsh list --all", VIRSH_EXAMPLE.text()));
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return VIRSH_SUMMARY.text();
        }

        @Override public Text usage() {
            return VIRSH_USAGE.text();
        }

        @Override public Offered next(final WordAt at) {
            return at.following(usage().english(), options(), Map.of("name", VmCommands::guests));
        }

        @Override public List<Text> description() {
            return List.of(VIRSH_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final ICliVirtual.VmView view = view(ctx);
            if (view == null) {
                return;
            }
            final List<String> args = new ArrayList<>(ctx.args());
            args.remove("--config");
            final String sub = args.isEmpty() ? "list" : args.getFirst();
            if (sub.equals("list")) {
                final boolean all = args.contains("--all");
                ctx.out().line(" Id   Name           State");
                ctx.out().line("-------------------------------");
                int id = 1;
                for (final ICliVirtual.GuestRow row : view.guests()) {
                    final GuestVm g = row.guest();
                    if (g.running() || all) {
                        ctx.out().line(String.format(Locale.ROOT, " %-4s %-14s %s", g.running() ? id++ : "-",
                                g.name(), g.running() ? "running" : "shut off"));
                    }
                }
                return;
            }
            final String domain = args.size() > 1 ? args.get(1) : "";
            if (domain.isEmpty()) {
                ctx.out().error(USAGE.with(name(), VIRSH_USAGE.text()));
                return;
            }
            final GuestVm known = find(view, domain);
            final int cores = known == null ? DEFAULT_VCPUS : known.vcpus();
            final int mb = known == null ? DEFAULT_MB : known.memoryMb();
            if (sub.equals("console")) {
                if (known == null) {
                    ctx.out().error(ICliVirtual.VirtualWords.NO_SUCH.with(domain));
                } else {
                    ctx.out().line(CONSOLE_OPENED.with(domain));
                }
            } else if (sub.equals("setvcpus") && args.size() > 2) {
                resize(ctx, domain, sizeOr(ctx, name(), args.get(2), cores, false), mb);
            } else if (sub.equals("setmem") && args.size() > 2) {
                resize(ctx, domain, cores, sizeOr(ctx, name(), args.get(2), mb, true));
            } else if (VERBS.containsKey(sub)) {
                report(ctx, ctx.computer().virtual(VERBS.get(sub), domain, "", cores, mb));
            } else {
                ctx.out().error(USAGE.with(name(), VIRSH_USAGE.text()));
            }
        }

        @Override public String programOf(final ICliComputer computer) {
            return null;
        }

        @Override public String programOf(final ICliComputer computer, final List<String> args) {
            if (args.size() < 2 || !args.getFirst().equals("console")) {
                return null;
            }
            return known(computer, args.get(1)) ? CONSOLE_PROGRAM + "/" + args.get(1) : null;
        }
    }

    /** virt-install: a new KVM guest, its system named as the variant. */
    static final class VirtInstall implements ICliCommand {

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.LINUX);
        }

        @Override public boolean available(final ICliComputer computer) {
            return ICliCommand.super.available(computer) && computer.hypervisor() == Hypervisor.KVM;
        }

        @Override public String name() {
            return "virt-install";
        }

        @Override public List<Example> examples() {
            return List.of(new Example("virt-install --name web --vcpus 1 --memory 1024 --os-variant debian",
                    VIRT_INSTALL_EXAMPLE.text()));
        }

        @Override public CommandGroup group() {
            return CommandGroup.MACHINE;
        }

        @Override public Text summary() {
            return VIRT_INSTALL_SUMMARY.text();
        }

        @Override public Text usage() {
            return VIRT_INSTALL_USAGE.text();
        }

        @Override public List<Text> description() {
            return List.of(VIRSH_ABOUT.text());
        }

        @Override public void run(final CliContext ctx) {
            final List<String> args = ctx.args();
            final String guest = option(args, "--name", "");
            if (guest.isEmpty()) {
                ctx.out().error(USAGE.with(name(), VIRT_INSTALL_USAGE.text()));
                return;
            }
            final int cores = sizeOr(ctx, name(), option(args, "--vcpus", ""), DEFAULT_VCPUS, false);
            final int mb = sizeOr(ctx, name(), option(args, "--memory", ""), DEFAULT_MB, true);
            if (cores < 0 || mb < 0) {
                return;
            }
            report(ctx, ctx.computer().virtual(ICliVirtual.VmVerb.CREATE, guest, option(args, "--os-variant", "linux"),
                    cores, mb));
        }
    }

    /* Whether the machine holds a guest named {@code guest}. */
    private static boolean known(final ICliComputer computer, final String guest) {
        final ICliVirtual.VmView view = computer.virtualMachines();
        return view != null && find(view, guest) != null;
    }

    private static GuestVm find(final ICliVirtual.VmView view, final String name) {
        for (final ICliVirtual.GuestRow row : view.guests()) {
            if (row.guest().name().equals(name)) {
                return row.guest();
            }
        }
        return null;
    }
}
