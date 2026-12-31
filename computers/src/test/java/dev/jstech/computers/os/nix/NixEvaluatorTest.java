/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.cli.CliLine;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

final class NixEvaluatorTest {

    private static final String WHOLE = """
            # The whole computer, in one file.
            { config, pkgs, ... }:
            {
              networking.hostName = "studio";
              networking.firewall.allowedTCPPorts = [ 80 22 ];
              services.desktopManager.plasma6.enable = true;
              services.openssh.enable = true;
              services.nextgreiql = {
                enable = true;
                databases = [ "quarry" "shop" ];
              };
              users.users.player = {
                isNormalUser = true;
                extraGroups = [ "wheel" "harborer" ];
              };
              environment.systemPackages = with pkgs; [ vim knot ];
              time.timeZone = "Europe/Lisbon";
              system.stateVersion = "25.11";
            }
            """;

    @Test
    void evaluate_makesTheMachineTheFileSays() {
        final NixConfig config = config(WHOLE);
        assertEquals("studio", config.hostName());
        assertEquals(List.of("plasma6"), config.desktops().stream().map(INixShelf.Entry::name).toList());
        assertEquals(List.of("quarry", "shop"), config.services().getFirst().databases());
        assertTrue(config.ssh() && !config.cron());
        assertEquals(Boolean.TRUE, config.firewall());
        assertEquals(List.of(22, 80), config.tcp());
        assertEquals(List.of("wheel", "harborer"), config.people().getFirst().groups());
        assertEquals(List.of("vim", "knot"), config.programs().stream().map(INixShelf.Entry::name).toList());
        assertEquals(List.of("time.timeZone"), config.idle());
    }

    @Test
    void evaluate_pointsAtAnOptionThereIsNotAndSaysWhatWasMeant() {
        final NixFault fault = fault("""
                {
                  # The desktop
                  services.desktopManager.plasma7.enable = true;
                }
                """);
        assertEquals("The option `services.desktopManager.plasma7' does not exist.", fault.says().english());
        assertEquals(new NixSpot(NixEvaluator.MAIN, 3, 3, "services.desktopManager.plasma7".length()), fault.at());
        assertEquals(List.of("services.desktopManager.plasma6", "gnome", "cinnamon"), fault.meant());
    }

    @Test
    void evaluate_pointsAtTheNameOfTheBracesAnUnknownOptionIsIn() {
        final NixFault fault = fault("{\n  services.nextgriql = {\n    enable = true;\n  };\n}\n");
        assertEquals(2, fault.at().line());
        assertEquals(List.of("services.nextgreiql"), fault.meant());
    }

    @Test
    void evaluate_refusesAProgramThereIsNot() {
        final NixFault fault = fault("{ environment.systemPackages = with pkgs; [ vim nosuchthing ]; }");
        assertEquals("undefined variable 'nosuchthing'", fault.says().english());
        assertEquals(49, fault.at().column());
        assertEquals("nosuchthing".length(), fault.at().length());
        assertEquals(List.of("knot"), fault("{ environment.systemPackages = [ pkgs.knt ]; }").meant());
    }

    @Test
    void evaluate_refusesAValueOfAnotherKind() {
        final NixFault fault = fault("{ networking.hostName = 22; }");
        assertEquals("A definition for option `networking.hostName' is not of type `string'.", fault.says().english());
        assertEquals(25, fault.at().column());
        assertNotNull(fault("{ networking.hostName = \"no spaces\"; }"));
        assertNotNull(fault("{ networking.firewall.allowedTCPPorts = [ 70000 ]; }"));
    }

    @Test
    void evaluate_letsOneThingHaveAPort() {
        final NixFault fault = fault("""
                {
                  services.opensouk.enable = true;
                  services.harborer.enable = true;
                  services.harborer.containers.museum = {
                    image = "webserver";
                    ports = [ "80:8080" ];
                  };
                }
                """);
        assertEquals("the port 80 is asked for twice, and one thing can have it:", fault.says().english());
        assertEquals(List.of("services.opensouk", "services.harborer.containers.museum"),
                fault.also().stream().map(NixFault.Other::name).toList());
        assertEquals(List.of(2, 6), fault.also().stream().map(other -> other.at().line()).toList());
    }

    @Test
    void evaluate_saysWhatCouldNotBeRead() {
        final NixFault open = fault("{\n  networking.hostName = \"studio\"\n}\n");
        assertEquals("syntax error, unexpected '}', expecting ';'", open.says().english());
        assertEquals(3, open.at().line());
        assertEquals("attribute 'networking.hostName' already defined at line 1",
                fault("{ networking.hostName = \"a\"; networking.hostName = \"b\"; }").says().english());
        assertEquals("syntax error, unexpected end of file, expecting '\"'",
                fault("{ networking.hostName = \"studio; }").says().english());
        assertEquals("syntax error, unexpected end of file, expecting a name", fault("{").says().english());
    }

    @Test
    void evaluate_readsTheFilesItImportsAndJoinsTheirLists() {
        final Map<String, String> files = Map.of(NixEvaluator.MAIN,
                "{ imports = [ ./desk.nix ]; environment.systemPackages = [ pkgs.vim ]; }", "desk.nix",
                "{ pkgs, ... }: { environment.systemPackages = with pkgs; [ knot ]; services.cron.enable = true; }");
        final NixConfig config = NixEvaluator.evaluate(options(), files::get, "player").config();
        assertNotNull(config);
        assertTrue(config.cron());
        assertEquals(2, config.programs().size());
        assertEquals("path '/etc/nixos/gone.nix' does not exist",
                fault("{ imports = [ ./gone.nix ]; }").says().english());
    }

    @Test
    void evaluate_hasOneAccount() {
        assertEquals("The user `dev' is nobody here: this computer has one account, player.",
                fault("{ users.users.dev.isNormalUser = true; }").says().english());
    }

    @Test
    void evaluate_readsWhatTheToolsWrite() {
        final String written = NixWriter.configuration(new NixWriter.Start("nixos", "gnome", true, true, List.of(),
                "player", List.of("vim")), List.of("gnome", "plasma6", "cinnamon"), "25.11");
        final String hardware = NixWriter.hardware(new NixWriter.Hardware(List.of("nvme", "xhci_pci"), List.of("kvm"),
                "x86_64-linux", List.of(new NixWriter.Mounted("/", "/dev/nvme0n1p2", "ext4"),
                new NixWriter.Mounted("/boot", "/dev/nvme0n1p1", "vfat"))));
        final NixEvaluator.Result result = NixEvaluator.evaluate(options(),
                Map.of(NixEvaluator.MAIN, written, NixWriter.HARDWARE, hardware)::get, "player");
        assertNull(result.fault(), () -> String.valueOf(result.fault()));
        assertTrue(result.config().ssh() && result.config().cron());
        assertEquals(List.of(), result.config().idle());
    }

    @Test
    void wrong_showsTheLineBetweenTheOnesRoundIt() {
        final String text = "{\n  # The desktop\n  services.desktopManager.plasma7.enable = true;\n\n}\n";
        final List<String> said = NixVoices.wrong(fault(text), file -> text).stream().map(CliLine::text).toList();
        assertEquals("error: The option `services.desktopManager.plasma7' does not exist.", said.get(0));
        assertEquals("       at /etc/nixos/configuration.nix:3:3:", said.get(2));
        assertEquals("         3|   services.desktopManager.plasma7.enable = true;", said.get(5));
        assertEquals("          |   ^" + "~".repeat(30), said.get(6));
        assertEquals("       Did you mean services.desktopManager.plasma6, gnome or cinnamon?", said.get(9));
    }

    @Test
    void goingOn_endsANameAPieceAtATime() {
        assertEquals(List.of("services.openssh.enable"), options().goingOn("services.openssh."));
        assertTrue(options().goingOn("services.").contains("services.openssh."));
        assertTrue(options().goingOn("users.").contains("users.users."));
    }

    private static NixConfig config(final String text) {
        final NixEvaluator.Result result = NixEvaluator.evaluate(options(), Map.of(NixEvaluator.MAIN, text)::get,
                "player");
        assertNull(result.fault(), () -> String.valueOf(result.fault()));
        return result.config();
    }

    private static NixFault fault(final String text) {
        final NixFault fault = NixEvaluator.evaluate(options(), Map.of(NixEvaluator.MAIN, text)::get, "player").fault();
        assertNotNull(fault);
        return fault;
    }

    private static NixOptions options() {
        return new NixOptions(new Shelf());
    }

    /* A Mirror with a few things of each kind. */
    private static final class Shelf implements INixShelf {

        private static Entry entry(final String name, final String id, final int port, final boolean engine) {
            return new Entry(name, "jsc:" + id, "1.0", port, engine);
        }

        @Override
        public List<Entry> desktops() {
            return List.of(entry("gnome", "gnome", 0, false), entry("plasma6", "kde_plasma", 0, false),
                    entry("cinnamon", "cinnamon", 0, false));
        }

        @Override
        public List<Entry> services() {
            return List.of(entry("harborer", "harborer", 0, false), entry("nextgreiql", "nextgreiql", 0, true),
                    entry("opensouk", "opensouk", 80, false));
        }

        @Override
        public Entry program(final String name) {
            return this.programs().contains(name) ? entry(name, name, 0, false) : null;
        }

        @Override
        public List<String> programs() {
            return List.of("vim", "knot", "framer");
        }
    }
}
