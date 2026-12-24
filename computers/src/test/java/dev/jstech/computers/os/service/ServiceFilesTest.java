/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ServiceFilesTest {

    private static final String UNIT = """
            [Unit]
            Description=Blazar site: ores-status
            After=network.target

            [Service]
            ExecStart=/usr/local/bin/ores-status --port 80
            Restart=on-failure
            RestartSec=5

            [Install]
            WantedBy=multi-user.target
            """;

    private static final String RC_SCRIPT = """
            #!/bin/sh
            # PROVIDE: ores_board
            . /etc/rc.subr
            name="ores_board"
            rcvar="${name}_enable"
            desc="Ores board"
            command="/usr/local/bin/ores_board"
            command_args="--port 80"
            load_rc_config $name
            run_rc_command "$1"
            """;

    @Test
    void systemd_readsTheDescriptionProgramRestartAndInstallSection() {
        final ServiceFiles.Read read = ServiceFiles.systemd("ores-status", UNIT);

        assertTrue(read.ok());
        assertTrue(read.installable());
        final ServiceUnit unit = read.unit();
        assertEquals("Blazar site: ores-status", unit.description());
        assertEquals("/usr/local/bin/ores-status", unit.path());
        assertEquals(List.of("--port", "80"), unit.args());
        assertEquals(ServiceUnit.Restart.ON_FAILURE, unit.restart());
        assertEquals(100, unit.restartTicks());
        assertEquals(ServiceUnit.Startup.MANUAL, unit.startup());
    }

    @Test
    void systemd_withNoExecStartOrARelativeProgram_isRefused() {
        assertEquals(ServiceFiles.Problem.NO_PROGRAM, ServiceFiles.systemd("x", "[Service]\nRestart=always\n")
                .problem());
        assertEquals(ServiceFiles.Problem.NOT_ABSOLUTE, ServiceFiles.systemd("x", "[Service]\nExecStart=x.sx\n")
                .problem());
        assertEquals(ServiceFiles.Problem.BAD_NAME, ServiceFiles.systemd("bad name", UNIT).problem());
    }

    @Test
    void systemd_dropsTheExecStartPrefixesAndWaitsAHundredMillisecondsByDefault() {
        final ServiceUnit unit = ServiceFiles.systemd("x", "[Service]\nExecStart=-/srv/x.sx\nRestart=always\n")
                .unit();

        assertEquals("/srv/x.sx", unit.path());
        assertEquals(ServiceUnit.Restart.ALWAYS, unit.restart());
        assertEquals(ServiceFiles.SYSTEMD_RESTART_TICKS, unit.restartTicks());
        assertFalse(ServiceFiles.systemd("x", "[Service]\nExecStart=/srv/x.sx\n").installable());
    }

    @Test
    void ticksOf_readsSystemdTimeSpans() {
        assertEquals(2, ServiceFiles.ticksOf("100ms", 0));
        assertEquals(100, ServiceFiles.ticksOf("5s", 0));
        assertEquals(1200, ServiceFiles.ticksOf("1min", 0));
        assertEquals(7, ServiceFiles.ticksOf("soon", 7));
    }

    @Test
    void rcScript_readsTheCommandItsWordsAndDescription() {
        final ServiceUnit unit = ServiceFiles.rcScript("ores_board", RC_SCRIPT).unit();

        assertEquals("Ores board", unit.description());
        assertEquals("/usr/local/bin/ores_board", unit.path());
        assertEquals(List.of("--port", "80"), unit.args());
        assertEquals(ServiceUnit.Restart.NO, unit.restart());
    }

    @Test
    void rcScript_throughDaemonWithR_startsTheProgramAgainAfterASecond() {
        final String script = RC_SCRIPT.replace("command=\"/usr/local/bin/ores_board\"", "command=\"/usr/sbin/daemon\"")
                .replace("command_args=\"--port 80\"",
                        "command_args=\"-r -P /var/run/${name}.pid /usr/local/bin/ores_board --port 80\"");

        final ServiceUnit unit = ServiceFiles.rcScript("ores_board", script).unit();

        assertEquals("/usr/local/bin/ores_board", unit.path());
        assertEquals(List.of("--port", "80"), unit.args());
        assertEquals(ServiceUnit.Restart.ON_FAILURE, unit.restart());
        assertEquals(ServiceFiles.DAEMON_RESTART_TICKS, unit.restartTicks());
    }

    @Test
    void rcScript_readsOpenBsdsDaemonLine() {
        final ServiceUnit unit = ServiceFiles.rcScript("board", "daemon=\"/usr/local/bin/board\"\n"
                + "daemon_flags=\"-p 80\"\n").unit();

        assertEquals("/usr/local/bin/board", unit.path());
        assertEquals(List.of("-p", "80"), unit.args());
    }

    @Test
    void openRcScript_readsTheCommandAndStartsAgainOnlyWhatItsSupervisorWatches() {
        final String script = "#!/sbin/openrc-run\ndescription=\"Ores board\"\n"
                + "command=\"/usr/local/bin/ores_board\"\ncommand_args=\"--port 80\"\n";

        final ServiceUnit once = ServiceFiles.openRcScript("ores-board", script, 1_024).unit();
        assertEquals("Ores board", once.description());
        assertEquals("/usr/local/bin/ores_board", once.path());
        assertEquals(List.of("--port", "80"), once.args());
        assertEquals(ServiceUnit.Restart.NO, once.restart());

        final ServiceUnit watched = ServiceFiles.openRcScript("ores-board", script
                + "supervisor=\"supervise-daemon\"\nrespawn_delay=5\nrc_cgroup_settings=\"memory.max 25%\"\n", 1_024)
                .unit();
        assertEquals(ServiceUnit.Restart.ALWAYS, watched.restart());
        assertEquals(100, watched.restartTicks());
        assertEquals(256, watched.memoryMaxMb());
    }

    @Test
    void openRcScript_isReadBackAsTheServiceItWasWrittenFor() {
        for (final ServiceUnit.Restart restart : List.of(ServiceUnit.Restart.NO, ServiceUnit.Restart.ALWAYS)) {
            final ServiceUnit unit = new ServiceUnit("web", "Blazar site: web", "/usr/local/bin/web",
                    List.of("--port", "80"), restart, 1, ServiceUnit.Startup.MANUAL, 96);

            assertEquals(unit, ServiceFiles.openRcScript("web", ServiceFiles.openRcScript(unit), 1_024).unit());
        }
    }

    @Test
    void openRcScript_withNoCommandOrARelativeOne_isRefused() {
        assertEquals(ServiceFiles.Problem.NO_PROGRAM, ServiceFiles.openRcScript("x", "#!/sbin/openrc-run\n", 64)
                .problem());
        assertEquals(ServiceFiles.Problem.NOT_ABSOLUTE, ServiceFiles.openRcScript("x", "command=\"x.sx\"\n", 64)
                .problem());
    }

    @Test
    void rcEnabled_readsEachBsdsLineAndTheLastOneWins() {
        assertTrue(ServiceFiles.rcEnabled("ores_board_enable=\"YES\"\n", "ores_board", ServiceFiles.RcStyle.FREEBSD));
        assertFalse(ServiceFiles.rcEnabled("ores_board_enable=\"YES\"\nores_board_enable=\"NO\"\n", "ores_board",
                ServiceFiles.RcStyle.FREEBSD));
        assertTrue(ServiceFiles.rcEnabled("board=YES\n", "board", ServiceFiles.RcStyle.NETBSD));
        assertTrue(ServiceFiles.rcEnabled("pkg_scripts=postgresql board\n", "board", ServiceFiles.RcStyle.OPENBSD));
        assertFalse(ServiceFiles.rcEnabled("pkg_scripts=postgresql\n", "board", ServiceFiles.RcStyle.OPENBSD));
    }

    @Test
    void withRcLine_putsTheLineInPlaceOfTheOldOneOrAtTheEnd() {
        final String conf = "hostname=\"board\"\nores_board_enable=\"NO\"\npf_enable=\"YES\"\n";

        assertEquals("hostname=\"board\"\nores_board_enable=\"YES\"\npf_enable=\"YES\"\n",
                ServiceFiles.withRcLine(conf, "ores_board", ServiceFiles.RcStyle.FREEBSD, true));
        assertEquals("hostname=\"board\"\nboard=YES\n",
                ServiceFiles.withRcLine("hostname=\"board\"\n", "board", ServiceFiles.RcStyle.NETBSD, true));
    }

    @Test
    void withPkgScript_addsAndTakesTheScriptOut() {
        final String on = ServiceFiles.withPkgScript("pkg_scripts=postgresql\n", "board", true);

        assertEquals("pkg_scripts=postgresql board\n", on);
        assertEquals("pkg_scripts=postgresql\n", ServiceFiles.withPkgScript(on, "board", false));
    }

    @Test
    void scCreate_readsTheProgramStartTypeAndDisplayName() {
        final ServiceFiles.Read read = ServiceFiles.scCreate("shop", List.of("binPath=",
                "C:\\Services\\shop.exe --port 80", "start=", "auto", "DisplayName=", "Shop site"));

        final ServiceUnit unit = read.unit();
        assertEquals("C:\\Services\\shop.exe", unit.path());
        assertEquals(List.of("--port", "80"), unit.args());
        assertEquals(ServiceUnit.Startup.AUTOMATIC, unit.startup());
        assertEquals("Shop site", unit.description());
        assertEquals(ServiceUnit.Restart.ON_FAILURE, unit.restart());
    }

    @Test
    void scCreate_withNoFullPath_isRefused() {
        assertEquals(ServiceFiles.Problem.NOT_ABSOLUTE, ServiceFiles.scCreate("shop", List.of("binPath=shop.exe"))
                .problem());
        assertEquals(ServiceFiles.Problem.NO_PROGRAM, ServiceFiles.scCreate("shop", List.of("start=", "auto"))
                .problem());
    }

    @Test
    void scRestartTicks_readsTheFirstActionsWait() {
        assertEquals(1200, ServiceFiles.scRestartTicks("restart/60000"));
        assertEquals(20, ServiceFiles.scRestartTicks("restart/1000/restart/1000"));
        assertEquals(-1, ServiceFiles.scRestartTicks("none"));
    }

    @Test
    void words_keepsAQuotedRunTogether() {
        assertEquals(List.of("C:\\Program Files\\Shop\\shop.exe", "-p", "80"),
                ServiceFiles.words("\"C:\\Program Files\\Shop\\shop.exe\" -p 80"));
    }

    @Test
    void megabytesOf_readsMemoryMaxAsSystemdWritesIt() {
        assertEquals(512, ServiceFiles.megabytesOf("512M"));
        assertEquals(2048, ServiceFiles.megabytesOf("2G"));
        assertEquals(1, ServiceFiles.megabytesOf("1048576"));
        assertEquals(0, ServiceFiles.megabytesOf("infinity"));
    }

    @Test
    void systemd_takesTheUnitsMemoryLimit() {
        final ServiceFiles.Read read = ServiceFiles.systemd("shop", "[Service]\nExecStart=/srv/shop/shop\n"
                + "MemoryMax=256M\n");
        assertEquals(256, read.unit().memoryMaxMb());
    }
}
